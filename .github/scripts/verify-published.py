#!/usr/bin/env python3
"""Compare all remote release files with the artifacts built for publication."""

import argparse
import base64
import hashlib
import http.client
import json
import os
from pathlib import Path
import sys
import time
import urllib.error
import urllib.request

sys.path.insert(0, str(Path(__file__).resolve().parent))
from _publishing import ARTIFACTS, ORGANIZATION, ROOT, SELECTOR, output, path_from_ref, release_tag

CENTRAL = "https://repo.maven.apache.org/maven2"


def request_headers(repository: str) -> dict[str, str]:
    if repository == CENTRAL:
        return {}
    if repository != "https://maven.pkg.github.com/worxbend/gitea-scala-client":
        raise ValueError("expected the Maven Central or GitHub Packages HTTPS repository")
    credentials = f"{os.environ['GITHUB_PACKAGES_USERNAME']}:{os.environ['GITHUB_PACKAGES_PASSWORD']}"
    return {"Authorization": "Basic " + base64.b64encode(credentials.encode()).decode()}


def artifact_files(data: dict, artifact: str, version: str) -> list[tuple[Path, str]]:
    if data["meta"] != {"group": ORGANIZATION, "id": artifact, "version": version}:
        raise ValueError(f"wrong published coordinates for {artifact}")
    expected = {
        f"{artifact}-{version}{suffix}"
        for suffix in (".pom", ".jar", "-sources.jar", "-javadoc.jar")
    }
    payload = data["payload"]
    if len(payload) != 4 or {name for _, name in payload} != expected:
        raise ValueError(f"{artifact}: expected POM, binary, source and javadoc jars")
    group_path = ORGANIZATION.replace(".", "/")
    return [
        (path_from_ref(ref), f"{group_path}/{artifact}/{version}/{name}")
        for ref, name in payload
    ]


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("repository")
    args = parser.parse_args()
    repository = args.repository.rstrip("/")
    headers = request_headers(repository)
    tag = release_tag()
    version = tag[1:]
    all_artifacts = json.loads(output(str(ROOT / "mill"), "show", f"{SELECTOR}.publishArtifacts"))
    files = []
    for module, artifact in ARTIFACTS.items():
        files.extend(artifact_files(all_artifacts[f"{module}.publishArtifacts"], artifact, version))
    # One shared propagation deadline, not fifteen minutes per missing file.
    deadline = time.monotonic() + (900 if repository == CENTRAL else 120)
    for local, relative in files:
        request = urllib.request.Request(f"{repository}/{relative}")
        for header_name, header_value in headers.items():
            # Unredirected headers are never forwarded across HTTP 3xx redirects,
            # keeping credentials off CDN/blob-storage redirect targets.
            request.add_unredirected_header(header_name, header_value)
        while True:
            try:
                with urllib.request.urlopen(request, timeout=30) as response:
                    downloaded = response.read()
                break
            except urllib.error.HTTPError as error:
                if error.code not in (404, 429, 500, 502, 503, 504) or time.monotonic() >= deadline:
                    raise
                time.sleep(5)
            except (urllib.error.URLError, TimeoutError, http.client.HTTPException):
                if time.monotonic() >= deadline:
                    raise
                time.sleep(5)
        if hashlib.sha256(downloaded).digest() != hashlib.sha256(local.read_bytes()).digest():
            raise ValueError(f"remote release file differs from the built artifact: {relative}")
        print(f"Verified {relative}", flush=True)


if __name__ == "__main__":
    main()
