"""Hermetic unit tests for tools/generate_contract.py."""

from __future__ import annotations

import importlib
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

import yaml

import generate_contract as gen


def make_operation(
    operation_id: str = "testOp",
    *,
    parameters: list[dict] | None = None,
    responses: dict[str, dict] | None = None,
    summary: str = "Test operation",
) -> dict:
    return {
        "operationId": operation_id,
        "summary": summary,
        "parameters": parameters or [],
        "responses": {"200": {"description": "ok"}} if responses is None else responses,
    }


def make_context(
    *,
    root: Path | None = None,
    definitions: dict[str, dict] | None = None,
    paths: dict[str, dict] | None = None,
    responses: dict[str, dict] | None = None,
    handwritten_model_names: tuple[str, ...] = (),
    handwritten_operation_ids: tuple[str, ...] = (),
) -> gen.ContractContext:
    spec = {
        "definitions": {} if definitions is None else definitions,
        "paths": {} if paths is None else paths,
        "responses": {} if responses is None else responses,
    }
    return gen.ContractContext.from_spec(
        spec,
        root=root or Path("/nonexistent-contract-root"),
        handwritten_model_names=handwritten_model_names,
        handwritten_operation_ids=handwritten_operation_ids,
    )


def minimal_valid_spec(operation: dict | None = None) -> dict:
    op = operation or make_operation("getCatalog", responses={"204": {"description": "empty"}})
    legacy_models = {
        name: {"type": "object", "properties": {"id": {"type": "integer"}}}
        for name in ("User", "Repository", "Issue", "PullRequest", "Comment", "Release", "Team", "PRBranchInfo")
    }
    return {
        "definitions": legacy_models,
        "paths": {"/catalog": {"get": op}},
        "responses": {},
    }


def write_minimal_workspace(root: Path, spec: dict, *, endpoints_source: str = "object GiteaEndpoints\n") -> None:
    (root / gen.SPEC_FILE).write_text(yaml.safe_dump(spec, sort_keys=False), encoding="utf-8")
    endpoints = root / "client/src/io/worxbend/gitea4s/http/GiteaEndpoints.scala"
    endpoints.parent.mkdir(parents=True, exist_ok=True)
    endpoints.write_text(endpoints_source, encoding="utf-8")


class ContractContextAndAtomicityTest(unittest.TestCase):
    def test_import_performs_no_file_io_or_global_spec_loading(self) -> None:
        for attr in ("SPEC", "DEFINITIONS", "HANDWRITTEN_MODEL_NAMES", "OPERATIONS_BY_ID", "ROUTES_BY_ID"):
            self.assertFalse(hasattr(gen, attr), f"unexpected module-level global {attr}")

        with (
            patch.object(Path, "read_text", side_effect=AssertionError("unexpected import-time file read")),
            patch.object(Path, "glob", side_effect=AssertionError("unexpected import-time glob")),
            patch.object(yaml, "safe_load", side_effect=AssertionError("unexpected import-time yaml load")),
        ):
            importlib.reload(gen)

    def test_main_validate_failure_writes_no_files(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            bad_spec = {
                "definitions": {"BadModel": {"type": "object", "properties": {"1bad": {"type": "string"}}}},
                "paths": {
                    "/a": {"get": make_operation("dupOp")},
                    "/b": {"post": make_operation("dupOp")},
                },
                "responses": {},
            }
            write_minimal_workspace(root, bad_spec)

            with self.assertRaisesRegex(ValueError, "duplicate operationIds"):
                gen.main(root)

            self.assertFalse((root / "core").exists())
            self.assertFalse((root / "docs").exists())
            generated_client = [
                p.relative_to(root).as_posix()
                for p in (root / "client").rglob("*")
                if p.is_file()
            ]
            self.assertEqual(generated_client, ["client/src/io/worxbend/gitea4s/http/GiteaEndpoints.scala"])

    def test_run_validate_atomicity_on_late_failure_and_success_in_temp_dir(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            failing_op = make_operation("getCatalog", responses={"404": {"description": "missing"}})
            spec = minimal_valid_spec(failing_op)
            write_minimal_workspace(root, spec)

            sentinel = root / "docs/keep.txt"
            sentinel.parent.mkdir(parents=True, exist_ok=True)
            sentinel.write_text("unchanged", encoding="utf-8")

            ctx = gen.ContractContext.load(root)
            with (
                patch.object(gen, "SENSITIVE_FIELD_NAMES", set()),
                patch.object(gen, "SENSITIVE_MODEL_FIELDS", {("RunnerRegistrationToken", "token")}),
                patch.object(gen, "NOT_SENSITIVE_FIELDS", {}),
                patch.object(gen, "SENSITIVE_ALIAS_MODELS", set()),
                patch.object(gen, "QUERY_ENUMS", {}),
                patch.object(gen, "OPERATION_OVERRIDES", {}),
                patch.object(gen, "RUNNER_TOKEN_COMPANIONS", {}),
                patch.object(gen, "EXCEPTIONAL_OPERATIONS", {}),
                patch.object(gen, "CLIENT_NAMESPACES", {"Catalog"}),
                patch.object(gen, "EXPECTED_GENERATED_OPERATIONS", 1),
            ):
                with self.assertRaisesRegex(ValueError, "no 2xx success response declared"):
                    gen.run(ctx)

                self.assertEqual(sentinel.read_text(encoding="utf-8"), "unchanged")
                self.assertFalse((root / "docs/contract-operations.md").exists())
                self.assertFalse((root / "docs/contract-models.md").exists())
                self.assertFalse((root / "core").exists())

                valid_ctx = gen.ContractContext.from_spec(
                    minimal_valid_spec(),
                    root=root,
                )
                gen.run(valid_ctx)

            self.assertTrue((root / "core/src/io/worxbend/gitea4s/model/contract/RunnerRegistrationToken.scala").is_file())
            self.assertTrue((root / "client/src/io/worxbend/gitea4s/http/GeneratedCatalogRequests.scala").is_file())
            self.assertTrue((root / "docs/contract-operations.md").is_file())
            self.assertTrue((root / "docs/contract-models.md").is_file())


class GenerateContractValidationTest(unittest.TestCase):
    def test_duplicate_operation_ids_rejected(self) -> None:
        duplicate_ops = [
            ("/repos/{owner}/{repo}", "GET", {"operationId": "dupOp"}),
            ("/orgs/{org}/repos", "POST", {"operationId": "dupOp"}),
        ]
        with self.assertRaisesRegex(ValueError, "duplicate operationIds"):
            gen.build_operation_indexes(duplicate_ops)

        dup_spec = {
            "definitions": {},
            "paths": {
                "/repos/{owner}/{repo}": {"get": make_operation("dupOp")},
                "/orgs/{org}/repos": {"post": make_operation("dupOp")},
            },
        }
        with self.assertRaisesRegex(ValueError, "duplicate operationIds"):
            gen.ContractContext.from_spec(dup_spec)

        by_id, routes = gen.build_operation_indexes([
            ("/repos/{owner}/{repo}", "GET", {"operationId": "repoGet"}),
        ])
        self.assertEqual(set(by_id), {"repoGet"})
        self.assertEqual(routes["repoGet"], ("GET", "/repos/{owner}/{repo}"))

    def test_empty_success_responses_and_check_operation(self) -> None:
        operation = {
            "operationId": "missingSuccess",
            "responses": {"404": {"description": "Not found"}},
        }
        self.assertEqual(gen.success_responses(operation), [])
        ctx = make_context(paths={"/items": {"get": operation}})
        with self.assertRaisesRegex(ValueError, "no 2xx success response declared"):
            gen.check_operation(ctx, "/items", "GET", operation)

    def test_stale_operation_overrides_rejected(self) -> None:
        ctx = make_context(
            paths={
                "/items": {"get": make_operation("ownedOp")},
                "/manual": {"get": make_operation("manualOp")},
            },
            handwritten_operation_ids=("manualOp",),
        )
        with patch.dict(gen.OPERATION_OVERRIDES, {"ownedOp": {"raw_body": True}}, clear=True):
            gen.check_operation_overrides(ctx)

        for bad_id in ("nonExistentOperation", "manualOp"):
            with self.subTest(operation_id=bad_id):
                with patch.dict(gen.OPERATION_OVERRIDES, {bad_id: {"raw_body": True}}, clear=True):
                    with self.assertRaisesRegex(ValueError, bad_id):
                        gen.check_operation_overrides(ctx)

    def test_check_redaction_lists(self) -> None:
        definitions = {
            "AuthModel": {
                "type": "object",
                "properties": {
                    "password": {"type": "string"},
                    "sha1": {"type": "string"},
                    "token_last_eight": {"type": "string"},
                },
            },
            "CreateHookOptionConfig": {"type": "object", "additionalProperties": {"type": "string"}},
        }
        ctx = make_context(definitions=definitions)

        with (
            patch.object(gen, "SENSITIVE_FIELD_NAMES", {"password"}),
            patch.object(gen, "SENSITIVE_MODEL_FIELDS", {("AuthModel", "sha1"), ("RunnerRegistrationToken", "token")}),
            patch.object(gen, "NOT_SENSITIVE_FIELDS", {("AuthModel", "token_last_eight"): "display hint"}),
            patch.object(gen, "SENSITIVE_ALIAS_MODELS", {"CreateHookOptionConfig"}),
        ):
            gen.check_redaction_lists(ctx)

            with patch.object(gen, "SENSITIVE_FIELD_NAMES", {"password", "ghost_secret"}):
                with self.assertRaisesRegex(ValueError, "SENSITIVE_FIELD_NAMES"):
                    gen.check_redaction_lists(ctx)

            with patch.object(gen, "SENSITIVE_MODEL_FIELDS", {("AuthModel", "missing_field"), ("RunnerRegistrationToken", "token")}):
                with self.assertRaisesRegex(ValueError, "SENSITIVE_MODEL_FIELDS or NOT_SENSITIVE_FIELDS"):
                    gen.check_redaction_lists(ctx)

            with patch.object(gen, "SENSITIVE_ALIAS_MODELS", {"MissingAlias"}):
                with self.assertRaisesRegex(ValueError, "SENSITIVE_ALIAS_MODELS"):
                    gen.check_redaction_lists(ctx)

        unclassified_ctx = make_context(
            definitions={"LeakModel": {"type": "object", "properties": {"api_token": {"type": "string"}}}}
        )
        with (
            patch.object(gen, "SENSITIVE_FIELD_NAMES", set()),
            patch.object(gen, "SENSITIVE_MODEL_FIELDS", {("RunnerRegistrationToken", "token")}),
            patch.object(gen, "NOT_SENSITIVE_FIELDS", {}),
            patch.object(gen, "SENSITIVE_ALIAS_MODELS", set()),
        ):
            with self.assertRaisesRegex(ValueError, "api_token"):
                gen.check_redaction_lists(unclassified_ctx)

    def test_carries_secrets_handles_cycles_with_and_without_secrets(self) -> None:
        ctx = make_context(
            definitions={
                "SelfNode": {
                    "type": "object",
                    "properties": {"next": {"$ref": "#/definitions/SelfNode"}},
                },
                "CycleA": {
                    "type": "object",
                    "properties": {"b": {"$ref": "#/definitions/CycleB"}},
                },
                "CycleB": {
                    "type": "object",
                    "properties": {"items": {"type": "array", "items": {"$ref": "#/definitions/CycleA"}}},
                },
                "SecretLeaf": {
                    "type": "object",
                    "properties": {"password": {"type": "string"}},
                },
                "SecretCycle": {
                    "type": "object",
                    "properties": {
                        "selfRef": {"$ref": "#/definitions/SecretCycle"},
                        "creds": {"type": "object", "additionalProperties": {"$ref": "#/definitions/SecretLeaf"}},
                    },
                },
            }
        )
        self.assertFalse(gen.carries_secrets(ctx, {"$ref": "#/definitions/SelfNode"}))
        self.assertFalse(gen.carries_secrets(ctx, {"$ref": "#/definitions/CycleA"}))
        self.assertTrue(gen.carries_secrets(ctx, {"$ref": "#/definitions/SecretCycle"}))

    def test_doc_text_collapses_whitespace_and_escapes_comment_delimiters(self) -> None:
        self.assertEqual(gen.doc_text("  hello\n\tworld  "), "hello world")
        self.assertEqual(gen.doc_text("keep /* inside */ safe"), "keep /&#42; inside *&#47; safe")

    def test_camel_name_normalizes_separators(self) -> None:
        self.assertEqual(gen.camel_name("subject-type"), "subjectType")
        self.assertEqual(gen.camel_name("avatar_url"), "avatarUrl")
        self.assertEqual(gen.camel_name("plain"), "plain")
        self.assertEqual(gen.camel_name("foo_bar-baz"), "fooBarBaz")

    def test_required_query_enum_rejected(self) -> None:
        required_param = {
            "name": "type",
            "in": "query",
            "required": True,
            "type": "string",
            "enum": ["gitea", "slack"],
        }
        ctx = make_context(
            paths={"/admin/hooks": {"get": make_operation("adminListHooks", parameters=[required_param])}}
        )
        with patch.dict(gen.QUERY_ENUMS, {("adminListHooks", "type"): "AdminHookType"}, clear=True):
            with self.assertRaisesRegex(ValueError, "required enum query"):
                gen.check_query_enums(ctx)

    def test_invalid_model_and_field_identifiers_rejected(self) -> None:
        ctx = make_context()
        valid_schema = {"type": "object", "properties": {"type": {"type": "string"}}}
        for bad_name in ("", "_", "1User", "User-Model", "class"):
            with self.subTest(definition=bad_name):
                with self.assertRaisesRegex(ValueError, "definition name"):
                    gen.check_model_fields(ctx, bad_name, valid_schema)

        for bad_field in ("", "---", "_", "1field"):
            with self.subTest(field=bad_field):
                schema = {"type": "object", "properties": {bad_field: {"type": "string"}}}
                with self.assertRaisesRegex(ValueError, "valid Scala identifier"):
                    gen.check_model_fields(ctx, "ValidModel", schema)

        gen.check_model_fields(ctx, "ValidModel", valid_schema)

    def test_invalid_argument_identifiers_rejected(self) -> None:
        for bad_param in ("", "---", "_", "1id"):
            with self.subTest(param=bad_param):
                op = {
                    "operationId": "testOp",
                    "parameters": [{"name": bad_param, "in": "query", "type": "string"}],
                }
                with self.assertRaisesRegex(ValueError, "valid Scala identifier"):
                    gen.check_argument_names(op)

        keyword_op = {
            "operationId": "testOp",
            "parameters": [{"name": "type", "in": "query", "type": "string"}],
        }
        gen.check_argument_names(keyword_op)

    def test_typed_override_accessors_and_empty_fixture(self) -> None:
        op = {"operationId": "customOp", "responses": {"200": {"description": "ok", "schema": {"type": "string"}}}}
        ctx = make_context(paths={"/custom": {"get": op}})
        with patch.dict(gen.OPERATION_OVERRIDES, {"customOp": {"fixture": "", "raw_body": True, "result": ("String", "dec")}}):
            self.assertEqual(gen.str_override(op, "fixture"), "")
            self.assertTrue(gen.bool_override(op, "raw_body"))
            self.assertEqual(gen.result_override(op), ("String", "dec"))
            self.assertEqual(gen.success_fixture(ctx, op, [(200, op["responses"]["200"])]), (200, ""))

        with patch.dict(gen.OPERATION_OVERRIDES, {"customOp": {"fixture": 123, "raw_body": "yes", "result": ("String",)}}):
            with self.assertRaisesRegex(ValueError, "must be str"):
                gen.str_override(op, "fixture")
            with self.assertRaisesRegex(ValueError, "must be bool"):
                gen.bool_override(op, "raw_body")
            with self.assertRaisesRegex(ValueError, "must be \\(str, Expr\\)"):
                gen.result_override(op)

    def test_body_type_and_body_assertions_tolerate_missing_nested_keys(self) -> None:
        ctx = make_context()
        self.assertEqual(gen.body_type(ctx, {"type": "array"}), "Chunk[Json]")

        op = {
            "operationId": "rawOp",
            "parameters": [{"name": "body", "in": "body"}],
        }
        with patch.dict(gen.OPERATION_OVERRIDES, {"rawOp": {"raw_body": True}}):
            assertions = gen.body_assertions(ctx, op)
        self.assertEqual(
            assertions,
            [
                'request.header("Content-Type").exists(_.startsWith("text/plain"))',
                'stringBody(request) == "example"',
            ],
        )

    def test_status_assertions_unifies_secondary_2xx_string_fixture(self) -> None:
        op = {
            "operationId": "multiTextOp",
            "responses": {
                "200": {"description": "ok", "schema": {"type": "string"}},
                "201": {"description": "created", "schema": {"type": "string"}},
            },
        }
        ctx = make_context(paths={"/text": {"get": op}})
        with patch.dict(gen.OPERATION_OVERRIDES, {"multiTextOp": {"result": ("String", "dec")}}):
            assertions = gen.status_assertions(ctx, op, 200, {200: {"type": "string"}, 201: {"type": "string"}})
        self.assertIn('decodeAt(built, "example", StatusCode(201)) == Right("example")', assertions)

    def test_expr_rendering_and_query_expr(self) -> None:
        ctx = make_context()
        self.assertEqual(gen.query_expr(ctx, make_operation("noQueryOp")), "Nil")

        single_scalar = make_operation("singleOp", parameters=[{"name": "q", "in": "query", "type": "string"}])
        self.assertEqual(gen.query_expr(ctx, single_scalar), 'q.map(value => ("q", value)).toList')

        op = make_operation(
            "searchOp",
            parameters=[
                {"name": "q", "in": "query", "type": "string"},
                {"name": "limit", "in": "query", "type": "integer"},
            ],
        )
        expr = gen.query_expr(ctx, op)
        self.assertIsInstance(expr, gen.Call)
        self.assertIn(".flatten", gen.render(expr, 4))

        mixed = make_operation(
            "mixedOp",
            parameters=[
                {"name": "q", "in": "query", "type": "string", "required": True},
                {"name": "labels", "in": "query", "type": "array", "collectionFormat": "multi", "items": {"type": "string"}},
                {"name": "page", "in": "query", "type": "integer"},
            ],
        )
        mixed_expr = gen.query_expr(ctx, mixed)
        self.assertIsInstance(mixed_expr, gen.Call)
        self.assertEqual(mixed_expr.head, "List.concat")
        rendered_mixed = gen.render(mixed_expr, 4)
        self.assertIn('Some(("q", q)).toList', rendered_mixed)
        self.assertIn('labels.toList.flatMap(_.map(value => ("labels", value)))', rendered_mixed)
        self.assertIn('page.map(value => ("page", value.toString)).toList', rendered_mixed)

    def test_operation_doc_lines_treats_body_required_and_renders_query_enums(self) -> None:
        ctx = make_context(definitions={"User": {"type": "object", "properties": {"id": {"type": "integer"}}}})
        op = {
            "operationId": "notifyGetRepoList",
            "parameters": [
                {"name": "owner", "in": "path", "required": True, "type": "string", "description": "owner\n\tof   repo"},
                {"name": "body", "in": "body", "schema": {"$ref": "#/definitions/User"}},
                {"name": "subject-type", "in": "query", "type": "array", "items": {"type": "string", "enum": ["issue"]}},
            ],
            "responses": {"200": {"description": "ok"}},
        }
        with patch.dict(gen.QUERY_ENUMS, {("adminListHooks", "type"): "AdminHookType"}):
            scalar_enum_op = {
                "operationId": "adminListHooks",
                "parameters": [{"name": "type", "in": "query", "type": "string", "enum": ["system"]}],
                "responses": {"200": {"description": "ok"}},
            }
            scalar_lines = gen.operation_doc_lines(ctx, "/admin/hooks", "GET", scalar_enum_op)
        lines = gen.operation_doc_lines(ctx, "/repos/{owner}/notifications", "GET", op)
        self.assertIn("- `owner` (path, required, string): owner of repo", lines)
        self.assertIn("- `body` (body, required, `contract.User`)", lines)
        self.assertIn("- `subject-type` (query, optional, list of `contract.NotificationSubjectType`)", lines)
        self.assertIn("- `type` (query, optional, `contract.AdminHookType`)", scalar_lines)

    def test_operation_doc_lines_body_spec_name_companion_and_deprecation_notes(self) -> None:
        ctx = make_context(
            definitions={"CreateOrgOption": {"type": "object", "properties": {"username": {"type": "string"}}}}
        )
        renamed_body_op = {
            "operationId": "adminCreateOrg",
            "deprecated": True,
            "parameters": [
                {"name": "organization", "in": "body", "schema": {"$ref": "#/definitions/CreateOrgOption"}},
            ],
            "responses": {"201": {"description": "created"}},
        }
        renamed_lines = gen.operation_doc_lines(ctx, "/admin/users/{username}/orgs", "POST", renamed_body_op)
        self.assertIn("Deprecated in Gitea's API.", renamed_lines)
        self.assertIn(
            "- `body` (body, required, `contract.CreateOrgOption`, spec name `organization`)",
            renamed_lines,
        )

        token_op = {
            "operationId": "adminCreateRunnerRegistrationToken",
            "parameters": [],
            "responses": {"200": {"description": "ok"}},
        }
        with patch.dict(gen.RUNNER_TOKEN_COMPANIONS, {"adminCreateRunnerRegistrationToken": "adminRunnerRegistrationToken"}):
            token_lines = gen.operation_doc_lines(ctx, "/admin/actions/runners/registration-token", "POST", token_op)
        self.assertIn(
            "Discards the response body; prefer [`adminRunnerRegistrationToken`](#adminrunnerregistrationtoken) to read the token.",
            token_lines,
        )

    def test_model_doc_documents_redaction_for_sensitive_models_with_and_without_description(self) -> None:
        ctx = make_context()
        described_secret = {
            "type": "object",
            "description": "Hook configuration",
            "properties": {"password": {"type": "string"}},
        }
        undescribed_secret = {
            "type": "object",
            "properties": {"password": {"type": "string"}},
        }
        plain_model = {
            "type": "object",
            "description": "Plain model",
            "properties": {"name": {"type": "string"}},
        }
        with patch.object(gen, "SENSITIVE_FIELD_NAMES", {"password"}):
            described_doc = gen.model_doc(ctx, "DescribedSecret", described_secret)
            undescribed_doc = gen.model_doc(ctx, "UndescribedSecret", undescribed_secret)
            plain_doc = gen.model_doc(ctx, "PlainModel", plain_model)

        self.assertIn("Hook configuration", described_doc)
        self.assertEqual(described_doc.count("`DescribedSecret` carries credentials, so its `toString` hides all values."), 1)
        self.assertEqual(undescribed_doc.count("`UndescribedSecret` carries credentials, so its `toString` hides all values."), 1)
        self.assertNotIn("carries credentials", plain_doc)

    def test_render_type_handles_unspecified_object_like_scala_type(self) -> None:
        self.assertEqual(gen.render_type({"type": "object"}), "unspecified JSON value")
        self.assertEqual(gen.render_type({"type": "object", "additionalProperties": False}), "unspecified JSON value")
        self.assertEqual(gen.render_type({"type": "object", "additionalProperties": True}), "map of unspecified JSON value")
        self.assertEqual(gen.render_type({"type": "object", "additionalProperties": {"type": "string"}}), "map of string")
        self.assertEqual(gen.render_type({"type": "object", "properties": {"id": {"type": "integer"}}}), "object")

    def test_binary_wire_case_checks_uri_auth_query_and_bytes_to_error(self) -> None:
        op = {
            "operationId": "downloadArtifact",
            "parameters": [{"name": "raw", "in": "query", "type": "boolean"}],
            "responses": {"200": {"description": "ok"}, "400": {"description": "bad"}, "404": {"description": "missing"}},
        }
        rendered = gen.binary_wire_case(op, 'val built = GeneratedActionsRequests.downloadArtifact(config, Some(true))', "https://gitea.example/root/api/v1/raw")
        self.assertIn('request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/raw"', rendered)
        self.assertIn('request.uri.paramsSeq == Seq(("raw", "true"))', rendered)
        self.assertIn('request.header("Authorization").contains("token secret")', rendered)
        self.assertIn("ResponseStub.adjust(errorBytes, status)", rendered)
        self.assertIn("GiteaResponseMapper.bytesToError", rendered)
        self.assertIn("binaryDecodedFailure(StatusCode(400)) == binaryMappedFailure(StatusCode(400))", rendered)
        self.assertIn("binaryDecodedFailure(StatusCode(404)) == binaryMappedFailure(StatusCode(404))", rendered)

    def test_multiple_body_parameters_rejected(self) -> None:
        op = make_operation(
            "twoBodies",
            parameters=[
                {"name": "first", "in": "body", "schema": {"type": "string"}},
                {"name": "second", "in": "body", "schema": {"type": "string"}},
            ],
        )
        with self.assertRaisesRegex(ValueError, "at most one `in: body` parameter"):
            gen.check_generated_parameters(op)

    def test_reserved_argument_names_shadowing_imported_or_local_names_rejected(self) -> None:
        for reserved in (
            "config", "executor", "contract", "Instant", "Json",
            "Chunk", "IO", "GiteaError", "Accept", "MediaType", "StatusCode", "response",
        ):
            with self.subTest(reserved=reserved):
                op = make_operation("shadowOp", parameters=[{"name": reserved, "in": "query", "type": "string"}])
                with self.assertRaisesRegex(ValueError, "parameter identifiers clash"):
                    gen.check_argument_names(op)

    def test_missing_ref_guards_and_operation_response_ref_validation(self) -> None:
        ctx = make_context(
            definitions={"User": {"type": "object", "properties": {"id": {"type": "integer"}}}},
            responses={"okResp": {"description": "ok"}},
        )
        with self.assertRaisesRegex(ValueError, "no shared response for \\$ref #/responses/missingResp"):
            gen.resolved_response(ctx, {"$ref": "#/responses/missingResp"})
        with self.assertRaisesRegex(ValueError, "no definition for \\$ref #/definitions/MissingModel"):
            gen.sample_value(ctx, {"$ref": "#/definitions/MissingModel"})
        with self.assertRaisesRegex(ValueError, "no definition for \\$ref #/definitions/MissingModel"):
            gen.carries_secrets(ctx, {"$ref": "#/definitions/MissingModel"})

        bad_non_2xx_op = make_operation(
            "badNon2xxRef",
            responses={
                "200": {"$ref": "#/responses/okResp"},
                "404": {"$ref": "#/responses/missingNotFound"},
            },
        )
        with self.assertRaisesRegex(ValueError, "no shared response for \\$ref #/responses/missingNotFound"):
            gen.check_operation(ctx, "/items", "GET", bad_non_2xx_op)

    def test_generate_wire_tests_ignores_chunk_and_backend_stub_in_strings(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            op = make_operation(
                "stringMentionOp",
                responses={
                    "200": {
                        "description": "ok",
                        "schema": {"type": "string", "enum": ["Chunk BackendStub"]},
                    },
                },
            )
            ctx = make_context(root=root, paths={"/items": {"get": op}})
            with patch.object(gen, "RUNNER_TOKEN_COMPANIONS", {}):
                gen.generate_wire_tests(ctx)
            wire_file = root / "client/test/src/io/worxbend/gitea4s/http/contract/GeneratedWire00Spec.scala"
            source = wire_file.read_text(encoding="utf-8")
            self.assertNotIn("import zio.Chunk", source)
            self.assertNotIn("import sttp.client4.testing.{BackendStub, ResponseStub}", source)

    def test_secret_fixture_non_record_shapes(self) -> None:
        ctx = make_context(
            definitions={
                "SecretToken": {"type": "string"},
                "SecretList": {"type": "array", "items": {"type": "string"}},
                "SecretMap": {"type": "object", "additionalProperties": {"type": "string"}},
                "SecretInt": {"type": "integer"},
            }
        )
        self.assertEqual(gen.secret_fixture(ctx, "SecretToken", ctx.definitions["SecretToken"]), gen.REDACTION_SENTINEL)
        self.assertEqual(gen.secret_fixture(ctx, "SecretList", ctx.definitions["SecretList"]), [gen.REDACTION_SENTINEL])
        self.assertEqual(
            gen.secret_fixture(ctx, "SecretMap", ctx.definitions["SecretMap"]),
            {"example": gen.REDACTION_SENTINEL},
        )
        with self.assertRaisesRegex(ValueError, "cannot build secret fixture"):
            gen.secret_fixture(ctx, "SecretInt", ctx.definitions["SecretInt"])


if __name__ == "__main__":
    unittest.main()
