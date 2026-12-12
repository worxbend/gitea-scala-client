"""Release guards must reject mismatched tags, coordinates and incomplete uploads."""

import base64
import contextlib
import importlib.util
import io
import json
import os
from pathlib import Path
import ssl
import sys
import tempfile
import unittest
from unittest.mock import call, patch
import urllib.error
import urllib.request


def load(name):
    path = Path(__file__).with_name(name + '.py')
    spec = importlib.util.spec_from_file_location(name, path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


publishing = load('_publishing')
release = load('validate-release')
verify = load('verify-published')


class ReleaseGuardTest(unittest.TestCase):
    def setUp(self):
        self.folder = tempfile.TemporaryDirectory()
        self.addCleanup(self.folder.cleanup)
        self.versions = {f'{module}.publishVersion': '1.2.3' for module in release.ARTIFACTS}
        self.poms = {}
        self.paths = []
        dependency = next(iter(release.ARTIFACTS.values()))
        for module, artifact in release.ARTIFACTS.items():
            path = Path(self.folder.name) / f'{artifact}.pom'
            path.write_text(f'''<project xmlns="http://maven.apache.org/POM/4.0.0">
<groupId>com.worxbend</groupId><artifactId>{artifact}</artifactId><version>1.2.3</version>
<dependencies><dependency><groupId>com.worxbend</groupId><artifactId>{dependency}</artifactId>
<version>1.2.3</version></dependency></dependencies></project>''')
            self.paths.append(path)
            self.poms[f'{module}.pom'] = f'ref:v0:hash:{path}'
        self.environment = {'GITHUB_REF_TYPE': 'tag', 'GITHUB_REF_NAME': 'v1.2.3',
                            'GITHUB_SHA': 'commit', 'VALIDATED_SHA': 'commit'}
        self.tagged_commit = 'commit'
        self.env = patch.dict(os.environ, self.environment)
        self.env.start()
        self.addCleanup(self.env.stop)

    def output(self, *args):
        if args[0] == 'git':
            return 'commit' if args[-1] == 'HEAD' else self.tagged_commit
        return json.dumps(self.versions if args[-1].endswith('.publishVersion') else self.poms)

    def run_guard(self):
        with patch.object(release, 'output', side_effect=self.output):
            release.main()

    def test_matching_release(self):
        self.run_guard()

    def test_branch_and_snapshot_rejected(self):
        for changes in ({'GITHUB_REF_TYPE': 'branch'}, {'GITHUB_REF_NAME': 'v1.2.3-SNAPSHOT'},
                        {'GITHUB_REF_NAME': 'v1.2.3;echo'}):
            with self.subTest(changes=changes), patch.dict(os.environ, changes):
                with self.assertRaises(ValueError):
                    self.run_guard()

    def test_validated_and_tag_commits_must_match(self):
        with patch.dict(os.environ, {'VALIDATED_SHA': 'other'}):
            with self.assertRaises(ValueError):
                self.run_guard()
        self.tagged_commit = 'other'
        with self.assertRaises(ValueError):
            self.run_guard()

    def test_one_wrong_module_version_rejected(self):
        self.versions[next(iter(self.versions))] = '9.9.9'
        with self.assertRaises(ValueError):
            self.run_guard()

    def test_github_sha_mismatch_rejected(self):
        for sha in ('other', ''):
            with self.subTest(GITHUB_SHA=sha), patch.dict(os.environ, {'GITHUB_SHA': sha}):
                with self.assertRaises(ValueError):
                    self.run_guard()

    def test_wrong_group_and_internal_dependency_rejected(self):
        original = self.paths[0].read_text()
        for xml in (original.replace('com.worxbend', 'io.worxbend', 1),
                    original.replace('<version>1.2.3</version></dependency>',
                                     '<version>0.0.1</version></dependency>')):
            with self.subTest(xml=xml):
                self.paths[0].write_text(xml)
                with self.assertRaises(ValueError):
                    self.run_guard()

    def test_wrong_pom_artifact_id_and_version_rejected(self):
        original = self.paths[0].read_text()
        first_artifact = next(iter(release.ARTIFACTS.values()))
        for xml in (
            original.replace(f'<artifactId>{first_artifact}</artifactId>', '<artifactId>gitea4s-wrong_3</artifactId>', 1),
            original.replace('<version>1.2.3</version>', '<version>9.9.9</version>', 1),
        ):
            with self.subTest(xml=xml):
                self.paths[0].write_text(xml)
                with self.assertRaises(ValueError):
                    self.run_guard()


GITHUB_PACKAGES = 'https://maven.pkg.github.com/worxbend/gitea-scala-client'


class _FakeResponse:
    def __init__(self, body: bytes):
        self._body = body

    def read(self) -> bytes:
        return self._body

    def __enter__(self):
        return self

    def __exit__(self, *_args):
        return False


class _FailingReadResponse:
    def __init__(self, error: BaseException):
        self._error = error
        self.exited = False

    def read(self) -> bytes:
        raise self._error

    def __enter__(self):
        return self

    def __exit__(self, *_args):
        self.exited = True
        return False


class PublishedArtifactsTest(unittest.TestCase):
    def setUp(self):
        self.folder = tempfile.TemporaryDirectory()
        self.addCleanup(self.folder.cleanup)
        self.artifacts = {}
        self.expected_bytes = {}
        group_path = verify.ORGANIZATION.replace('.', '/')
        for module, artifact in verify.ARTIFACTS.items():
            payload = []
            for suffix in ('.pom', '.jar', '-sources.jar', '-javadoc.jar'):
                name = f'{artifact}-1.2.3{suffix}'
                path = Path(self.folder.name) / name
                content = f'artifact:{name}'.encode()
                path.write_bytes(content)
                payload.append([f'ref:v0:hash:{path}', name])
                self.expected_bytes[f'{group_path}/{artifact}/1.2.3/{name}'] = content
            self.artifacts[f'{module}.publishArtifacts'] = {
                'meta': {'group': verify.ORGANIZATION, 'id': artifact, 'version': '1.2.3'},
                'payload': payload,
            }

    @contextlib.contextmanager
    def _patched_main(self, repository, urlopen_side_effect, monotonic_side_effect, extra_env=None):
        env = {'GITHUB_REF_TYPE': 'tag', 'GITHUB_REF_NAME': 'v1.2.3'}
        if extra_env:
            env.update(extra_env)
        with (
            patch.dict(os.environ, env, clear=True),
            patch.object(sys, 'argv', ['verify-published.py', repository]),
            patch.object(verify, 'output', return_value=json.dumps(self.artifacts)),
            patch('urllib.request.urlopen', side_effect=urlopen_side_effect) as urlopen_mock,
            patch('time.monotonic', side_effect=monotonic_side_effect),
            patch('time.sleep') as sleep_mock,
            contextlib.redirect_stdout(io.StringIO()),
        ):
            yield urlopen_mock, sleep_mock

    def test_requires_all_four_files_and_exact_coordinates(self):
        artifact = next(iter(verify.ARTIFACTS.values()))
        data = {'meta': {'group': 'com.worxbend', 'id': artifact, 'version': '1.2.3'},
                'payload': [[f'ref:v0:hash:/tmp/{suffix}', f'{artifact}-1.2.3{suffix}']
                            for suffix in ('.pom', '.jar', '-sources.jar', '-javadoc.jar')]}
        self.assertEqual(len(verify.artifact_files(data, artifact, '1.2.3')), 4)
        with self.assertRaises(ValueError):
            verify.artifact_files(data, artifact, '9.9.9')
        data['payload'].pop()
        with self.assertRaises(ValueError):
            verify.artifact_files(data, artifact, '1.2.3')

    def test_credentials_restricted_to_own_github_repository(self):
        self.assertEqual(verify.request_headers(verify.CENTRAL), {})
        with self.assertRaises(ValueError):
            verify.request_headers('https://example.com/maven')
        with self.assertRaises(ValueError):
            verify.request_headers('https://maven.pkg.github.com/someone/else')

    def test_github_packages_basic_auth_header_format(self):
        expected_token = base64.b64encode(b'octocat:secret-token').decode()
        with patch.dict(
            os.environ,
            {'GITHUB_PACKAGES_USERNAME': 'octocat', 'GITHUB_PACKAGES_PASSWORD': 'secret-token'},
            clear=True,
        ):
            self.assertEqual(
                verify.request_headers(GITHUB_PACKAGES),
                {'Authorization': f'Basic {expected_token}'},
            )

    def test_missing_or_empty_github_packages_credentials_raise(self):
        cases = (
            {},
            {'GITHUB_PACKAGES_USERNAME': 'octocat'},
            {'GITHUB_PACKAGES_PASSWORD': 'secret-token'},
            {'GITHUB_PACKAGES_USERNAME': '', 'GITHUB_PACKAGES_PASSWORD': 'secret-token'},
            {'GITHUB_PACKAGES_USERNAME': 'octocat', 'GITHUB_PACKAGES_PASSWORD': ''},
        )
        for env in cases:
            with self.subTest(env=env), patch.dict(os.environ, env, clear=True):
                with self.assertRaises(ValueError):
                    verify.request_headers(GITHUB_PACKAGES)

    def test_main_verifies_digests_and_places_auth_in_unredirected_hdrs(self):
        seen_requests = []
        expected_header = 'Basic ' + base64.b64encode(b'octocat:secret-token').decode()

        def fake_urlopen(request, timeout=30):
            self.assertEqual(timeout, 30)
            seen_requests.append(request)
            relative = request.full_url.removeprefix(f'{GITHUB_PACKAGES}/')
            return _FakeResponse(self.expected_bytes[relative])

        with self._patched_main(
            GITHUB_PACKAGES,
            urlopen_side_effect=fake_urlopen,
            monotonic_side_effect=[10.0],
            extra_env={
                'GITHUB_PACKAGES_USERNAME': 'octocat',
                'GITHUB_PACKAGES_PASSWORD': 'secret-token',
            },
        ) as (_, sleep_mock):
            verify.main()
        self.assertEqual(len(seen_requests), len(self.expected_bytes))
        for request in seen_requests:
            self.assertEqual(request.unredirected_hdrs.get('Authorization'), expected_header)
            self.assertNotIn('Authorization', request.headers)
        sleep_mock.assert_not_called()

    def test_main_rejects_sha256_mismatch(self):
        def mismatched_urlopen(request, timeout=30):
            return _FakeResponse(b'corrupted-payload')

        with self._patched_main(
            verify.CENTRAL,
            urlopen_side_effect=mismatched_urlopen,
            monotonic_side_effect=[10.0],
        ):
            with self.assertRaises(ValueError):
                verify.main()

    def test_main_retries_transient_404_and_503_closing_errors_with_clamped_sleep(self):
        fp_404 = io.BytesIO(b'not found')
        fp_503 = io.BytesIO(b'unavailable')
        err_404 = urllib.error.HTTPError(f'{GITHUB_PACKAGES}/x', 404, 'Not Found', {}, fp_404)
        err_503 = urllib.error.HTTPError(f'{GITHUB_PACKAGES}/x', 503, 'Unavailable', {}, fp_503)
        attempts = 0

        def flaky_urlopen(request, timeout=30):
            nonlocal attempts
            attempts += 1
            if attempts == 1:
                raise err_404
            if attempts == 2:
                raise err_503
            relative = request.full_url.removeprefix(f'{GITHUB_PACKAGES}/')
            return _FakeResponse(self.expected_bytes[relative])

        # Deadline is 100.0 + 120.0 = 220.0; second retry at 217.5 clamps sleep to 2.5s.
        with self._patched_main(
            GITHUB_PACKAGES,
            urlopen_side_effect=flaky_urlopen,
            monotonic_side_effect=[100.0, 110.0, 217.5],
            extra_env={
                'GITHUB_PACKAGES_USERNAME': 'octocat',
                'GITHUB_PACKAGES_PASSWORD': 'secret-token',
            },
        ) as (_, sleep_mock):
            verify.main()
        self.assertTrue(fp_404.closed)
        self.assertTrue(fp_503.closed)
        self.assertEqual(sleep_mock.call_args_list, [call(5), call(2.5)])

    def test_main_fails_immediately_on_403(self):
        fp_403 = io.BytesIO(b'denied')
        err_403 = urllib.error.HTTPError(f'{verify.CENTRAL}/x', 403, 'Forbidden', {}, fp_403)
        self.addCleanup(err_403.close)
        with (
            patch.object(err_403, 'close', wraps=err_403.close) as close_mock,
            self._patched_main(
                verify.CENTRAL,
                urlopen_side_effect=[err_403],
                monotonic_side_effect=[100.0],
            ) as (urlopen_mock, sleep_mock),
        ):
            with self.assertRaises(urllib.error.HTTPError) as raised:
                verify.main()
        close_mock.assert_called_once_with()
        self.assertTrue(fp_403.closed)
        self.assertEqual(raised.exception.code, 403)
        self.assertEqual(urlopen_mock.call_count, 1)
        sleep_mock.assert_not_called()

    def test_main_fails_on_deadline_exhaustion_for_http_and_url_errors(self):
        fp_503 = io.BytesIO(b'busy')
        err_503 = urllib.error.HTTPError(f'{verify.CENTRAL}/x', 503, 'Unavailable', {}, fp_503)
        self.addCleanup(err_503.close)
        with (
            patch.object(err_503, 'close', wraps=err_503.close) as close_mock,
            self._patched_main(
                verify.CENTRAL,
                urlopen_side_effect=[err_503],
                monotonic_side_effect=[100.0, 1000.0],
            ) as (urlopen_mock, sleep_mock),
        ):
            with self.assertRaises(urllib.error.HTTPError) as raised:
                verify.main()
        close_mock.assert_called_once_with()
        self.assertTrue(fp_503.closed)
        self.assertEqual(raised.exception.code, 503)
        self.assertEqual(urlopen_mock.call_count, 1)
        sleep_mock.assert_not_called()

        with self._patched_main(
            verify.CENTRAL,
            urlopen_side_effect=[
                urllib.error.URLError('temporary'),
                urllib.error.URLError('still down'),
            ],
            monotonic_side_effect=[100.0, 998.0, 1000.0],
        ) as (urlopen_mock, sleep_mock):
            with self.assertRaises(urllib.error.URLError):
                verify.main()
        self.assertEqual(urlopen_mock.call_count, 2)
        self.assertEqual(sleep_mock.call_args_list, [call(2.0)])

    def test_main_retries_mid_stream_connection_reset_and_ssl_errors(self):
        reset_response = _FailingReadResponse(ConnectionResetError('connection reset'))
        ssl_response = _FailingReadResponse(ssl.SSLError('unexpected eof'))
        attempts = 0

        def flaky_read_urlopen(request, timeout=30):
            nonlocal attempts
            attempts += 1
            if attempts == 1:
                return reset_response
            if attempts == 2:
                return ssl_response
            relative = request.full_url.removeprefix(f'{verify.CENTRAL}/')
            return _FakeResponse(self.expected_bytes[relative])

        # Deadline is 100.0 + 900.0 = 1000.0; second retry at 997.5 clamps sleep to 2.5s.
        with self._patched_main(
            verify.CENTRAL,
            urlopen_side_effect=flaky_read_urlopen,
            monotonic_side_effect=[100.0, 110.0, 997.5],
        ) as (_, sleep_mock):
            verify.main()
        self.assertTrue(reset_response.exited)
        self.assertTrue(ssl_response.exited)
        self.assertEqual(attempts, len(self.expected_bytes) + 2)
        self.assertEqual(sleep_mock.call_args_list, [call(5), call(2.5)])

    def test_main_fails_on_deadline_exhaustion_for_mid_stream_errors(self):
        for error in (ConnectionResetError('connection reset'), ssl.SSLError('unexpected eof')):
            response = _FailingReadResponse(error)
            with self.subTest(error=type(error).__name__):
                with self._patched_main(
                    verify.CENTRAL,
                    urlopen_side_effect=[response],
                    monotonic_side_effect=[100.0, 1000.0],
                ) as (urlopen_mock, sleep_mock):
                    with self.assertRaises(type(error)):
                        verify.main()
                self.assertTrue(response.exited)
                self.assertEqual(urlopen_mock.call_count, 1)
                sleep_mock.assert_not_called()

    def test_main_strips_trailing_slash_from_repository_url(self):
        seen_urls = []

        def fake_urlopen(request, timeout=30):
            self.assertEqual(timeout, 30)
            seen_urls.append(request.full_url)
            relative = request.full_url.removeprefix(f'{GITHUB_PACKAGES}/')
            return _FakeResponse(self.expected_bytes[relative])

        with self._patched_main(
            f'{GITHUB_PACKAGES}/',
            urlopen_side_effect=fake_urlopen,
            monotonic_side_effect=[10.0],
            extra_env={
                'GITHUB_PACKAGES_USERNAME': 'octocat',
                'GITHUB_PACKAGES_PASSWORD': 'secret-token',
            },
        ) as (_, sleep_mock):
            verify.main()
        self.assertEqual(
            seen_urls,
            [f'{GITHUB_PACKAGES}/{relative}' for relative in self.expected_bytes],
        )
        sleep_mock.assert_not_called()

    def test_path_from_ref_rejects_malformed_strings(self):
        self.assertEqual(
            publishing.path_from_ref('ref:v0:hash:/tmp/dir:name/artifact.pom'),
            Path('/tmp/dir:name/artifact.pom'),
        )
        for bad_ref in ('', 'plain/path', 'ref:v0:hash', 'file:v0:hash:/tmp/a.pom', 'ref:v0:hash:'):
            with self.subTest(ref=bad_ref):
                with self.assertRaises(ValueError):
                    publishing.path_from_ref(bad_ref)


if __name__ == '__main__':
    unittest.main()
