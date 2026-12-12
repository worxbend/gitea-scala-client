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
    (root / "core/src/io/worxbend/gitea4s/model").mkdir(parents=True, exist_ok=True)
    endpoints = root / "client/src/io/worxbend/gitea4s/http/GiteaEndpoints.scala"
    endpoints.parent.mkdir(parents=True, exist_ok=True)
    endpoints.write_text(endpoints_source, encoding="utf-8")


def assert_no_core_files_written(test_case: unittest.TestCase, root: Path) -> None:
    test_case.assertEqual([p for p in (root / "core").rglob("*") if p.is_file()], [])
    test_case.assertFalse((root / "core/src/io/worxbend/gitea4s/model/contract").exists())
    test_case.assertFalse((root / "core/test").exists())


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

            assert_no_core_files_written(self, root)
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
                assert_no_core_files_written(self, root)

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

    def test_doc_comment_filters_empty_paragraphs(self) -> None:
        self.assertEqual(gen.doc_comment("First.\n\n\n\nSecond.", 0), "/** First.\n  *\n  * Second.\n  */\n")
        self.assertEqual(gen.doc_comment("\n\nFirst.\n\n   \n\n", 2), "  /** First. */\n")
        self.assertEqual(gen.doc_comment("   \n\n\t", 0), "/**  */\n")
        self.assertEqual(gen.doc_comment("   \n\n\t", 118), f"{' ' * 118}/**  */\n")
        self.assertEqual(
            gen.doc_comment("", 0, ("@param x first param", "@param y second param")),
            "/** @param x first param\n  * @param y second param\n  */\n",
        )
        self.assertEqual(
            gen.doc_comment("   \n\t", 2, ("@param x first param",)),
            "  /** @param x first param\n    */\n",
        )
        self.assertEqual(gen.doc_comment("", 0, ("   \t ",)), "/**  */\n")

    def test_property_doc_strips_whitespace_only_descriptions(self) -> None:
        self.assertEqual(gen.property_doc({"description": "   \n\t  "}), "")
        self.assertEqual(gen.property_doc({"description": "  first\nline  "}), "first line")
        self.assertEqual(
            gen.property_doc({"description": "   \n ", "enum": ["a", "b"]}),
            "Allowed values: `a`, `b`.",
        )

        ctx = make_context(
            definitions={
                "Item": {
                    "type": "object",
                    "description": "Item model",
                    "properties": {
                        "blank_field": {"type": "string", "description": "   \n\t "},
                        "real_field": {"type": "string", "description": "  real\n\tdoc  "},
                    },
                }
            }
        )
        rendered = gen.model_doc(ctx, "Item", ctx.definitions["Item"])
        self.assertNotIn("@param blankField", rendered)
        self.assertIn("@param realField real doc", rendered)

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

        for reserved in sorted(gen.CASE_CLASS_MEMBERS | set(gen.IMPORTED_TYPES)):
            with self.subTest(reserved_field=reserved):
                schema = {"type": "object", "properties": {reserved: {"type": "string"}}}
                with self.assertRaisesRegex(ValueError, "field identifiers clash"):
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
            "GiteaRequests", "GeneratedEndpoints", "GiteaResponseMapper",
            "GiteaRequest", "GiteaConfig", "GiteaRequestExecutor",
        ):
            with self.subTest(reserved=reserved):
                op = make_operation("shadowOp", parameters=[{"name": reserved, "in": "query", "type": "string"}])
                with self.assertRaisesRegex(ValueError, "parameter identifiers clash"):
                    gen.check_argument_names(op)

    def test_check_operation_identifiers_rejects_reserved_members_and_collisions(self) -> None:
        for reserved in ("config", "executor", "all", "toString", "hashCode", "equals", "to_string", "hash-code"):
            with self.subTest(operation_id=reserved):
                ctx = make_context(paths={"/items": {"get": make_operation(reserved)}})
                with patch.object(gen, "RUNNER_TOKEN_COMPANIONS", {}):
                    with self.assertRaisesRegex(ValueError, "generated operation identifiers clash globally"):
                        gen.check_operation_identifiers(ctx)

        dup_ctx = make_context(
            paths={
                "/a": {"get": make_operation("list_items")},
                "/b": {"get": make_operation("listItems")},
            }
        )
        with patch.object(gen, "RUNNER_TOKEN_COMPANIONS", {}):
            with self.assertRaisesRegex(ValueError, "generated operation identifiers clash globally"):
                gen.check_operation_identifiers(dup_ctx)

        ok_ctx = make_context(paths={"/items": {"get": make_operation("listItems")}})
        with patch.object(gen, "RUNNER_TOKEN_COMPANIONS", {}):
            gen.check_operation_identifiers(ok_ctx)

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

        bad_non_2xx_schema_op = make_operation(
            "badNon2xxSchemaRef",
            responses={
                "200": {"$ref": "#/responses/okResp"},
                "404": {"description": "err", "schema": {"$ref": "#/definitions/MissingError"}},
            },
        )
        with self.assertRaisesRegex(ValueError, "no definition for \\$ref #/definitions/MissingError"):
            gen.check_operation(ctx, "/items", "GET", bad_non_2xx_schema_op)

        bad_overridden_2xx_op = make_operation(
            "overriddenOp",
            responses={
                "200": {"description": "ok", "schema": {"$ref": "#/definitions/MissingOverridden"}},
            },
        )
        with patch.dict(
            gen.OPERATION_OVERRIDES,
            {"overriddenOp": {"result": ("Unit", "GiteaResponseMapper.decodeNoContent")}},
            clear=True,
        ):
            with self.assertRaisesRegex(ValueError, "no definition for \\$ref #/definitions/MissingOverridden"):
                gen.check_operation(ctx, "/items", "GET", bad_overridden_2xx_op)

        nested_untyped_schemas = (
            ("nested_properties", {"properties": {"owner": {"$ref": "#/definitions/MissingNested"}}}),
            ("nested_additional", {"additionalProperties": {"$ref": "#/definitions/MissingNested"}}),
            ("nested_items", {"items": {"$ref": "#/definitions/MissingNested"}}),
        )
        for label, schema in nested_untyped_schemas:
            with self.subTest(schema=label):
                with self.assertRaisesRegex(ValueError, "no definition for \\$ref #/definitions/MissingNested"):
                    gen.check_schema_refs(ctx, schema)
        gen.check_schema_refs(ctx, {"properties": {"owner": {"$ref": "#/definitions/User"}}})

    def test_generate_wire_tests_ignores_chunk_and_backend_stub_in_strings(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            op = make_operation(
                "stringMentionOp",
                responses={
                    "200": {
                        "description": "ok",
                        "schema": {"type": "string", "enum": ["Chunk BackendStub fixture[String]"]},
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
            self.assertNotIn("private def fixture", source)
            self.assertNotIn("import io.worxbend.gitea4s.error.GiteaError", source)
            self.assertNotIn("import io.worxbend.gitea4s.model.contract", source)
            self.assertNotIn("import zio.json.*", source)
            self.assertIn("import GeneratedWireSupport.*", source)
            self.assertIn("import sttp.client4.*", source)
            support_file = root / "client/test/src/io/worxbend/gitea4s/http/contract/GeneratedWireSupport.scala"
            self.assertTrue(support_file.is_file())
            support_source = support_file.read_text(encoding="utf-8")
            self.assertIn("private[contract] object GeneratedWireSupport:", support_source)
            for member in ("errorBody", "def decodeAt", "def decodedFailure", "def mappedFailure", "def fixture"):
                self.assertIn(member, support_source)

    def test_sample_argument_handles_number_and_typed_array_items(self) -> None:
        self.assertEqual(
            gen.sample_argument("numOp", {"name": "weight", "in": "query", "type": "number"}),
            ("3.5", ["3.5"]),
        )
        self.assertEqual(
            gen.sample_argument("numSchemaOp", {"name": "weight", "in": "query", "schema": {"type": "number"}}),
            ("3.5", ["3.5"]),
        )
        cases = [
            ("string", {"type": "string"}, 'List("example")', ["example"]),
            ("int32", {"type": "integer"}, "List(11)", ["11"]),
            ("int64", {"type": "integer", "format": "int64"}, "List(11L)", ["11"]),
            ("number", {"type": "number"}, "List(3.5)", ["3.5"]),
            ("boolean", {"type": "boolean"}, "List(true)", ["true"]),
            (
                "date-time",
                {"type": "string", "format": "date-time"},
                f'List(java.time.Instant.parse("{gen.SAMPLE_INSTANT}"))',
                [gen.SAMPLE_INSTANT],
            ),
            ("empty-items", {}, 'List("example")', ["example"]),
        ]
        for label, items, expected_literal, expected_wire in cases:
            with self.subTest(items=label):
                param = {"name": "values", "in": "query", "type": "array", "items": items}
                self.assertEqual(gen.sample_argument("arrOp", param), (expected_literal, expected_wire))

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

    def test_packed_handles_empty_items_beyond_max_line(self) -> None:
        self.assertEqual(gen.packed("Set", [], gen.MAX_LINE), "Set()")
        self.assertEqual(gen.packed("VeryLongCollectionHead", [], 105), "VeryLongCollectionHead()")
        self.assertEqual(
            gen.packed("Set", ['"alpha"', '"beta"'], gen.MAX_LINE - 5),
            f'Set(\n{" " * (gen.MAX_LINE - 3)}"alpha",\n{" " * (gen.MAX_LINE - 3)}"beta"\n{" " * (gen.MAX_LINE - 5)})',
        )

    def test_secret_value_and_secret_fixture_handle_non_primitive_sensitive_model_fields(self) -> None:
        ctx = make_context(
            definitions={
                "SecretToken": {"type": "string"},
                "SecretRecord": {
                    "type": "object",
                    "properties": {"password": {"type": "string"}},
                },
                "ParentWithRef": {
                    "type": "object",
                    "properties": {
                        "token_ref": {"$ref": "#/definitions/SecretToken"},
                        "tokens": {"type": "array", "items": {"type": "string"}},
                        "raw_obj": {"type": "object"},
                        "nested_map": {"type": "object", "additionalProperties": {"$ref": "#/definitions/SecretRecord"}},
                        "plain_map": {"type": "object", "additionalProperties": {"type": "string"}},
                    },
                },
                "BadSecretField": {
                    "type": "object",
                    "properties": {"count": {"type": "integer"}, "expires": {"type": "string", "format": "date-time"}},
                },
            }
        )
        with (
            patch.object(gen, "SENSITIVE_FIELD_NAMES", {"password"}),
            patch.object(
                gen,
                "SENSITIVE_MODEL_FIELDS",
                {
                    ("ParentWithRef", "token_ref"),
                    ("ParentWithRef", "tokens"),
                    ("ParentWithRef", "raw_obj"),
                    ("ParentWithRef", "nested_map"),
                    ("ParentWithRef", "plain_map"),
                },
            ),
        ):
            fixture = gen.secret_fixture(ctx, "ParentWithRef", ctx.definitions["ParentWithRef"])
            self.assertEqual(
                fixture,
                {
                    "token_ref": gen.REDACTION_SENTINEL,
                    "tokens": [gen.REDACTION_SENTINEL],
                    "raw_obj": {"example": gen.REDACTION_SENTINEL},
                    "nested_map": {"secret": {"password": gen.REDACTION_SENTINEL}},
                    "plain_map": {"secret": gen.REDACTION_SENTINEL},
                },
            )

        for field in ("count", "expires"):
            with self.subTest(field=field):
                with (
                    patch.object(gen, "SENSITIVE_FIELD_NAMES", set()),
                    patch.object(gen, "SENSITIVE_MODEL_FIELDS", {("BadSecretField", field)}),
                ):
                    with self.assertRaisesRegex(ValueError, "cannot build secret fixture"):
                        gen.secret_fixture(ctx, "BadSecretField", ctx.definitions["BadSecretField"])

    def test_wire_emitters_escape_uri_and_accept_with_scala_literal(self) -> None:
        uri = 'https://gitea.example/root/api/v1/items/"quoted"\\path'
        op = make_operation("getSpecial", responses={"200": {"description": "ok", "schema": {"type": "string"}}})

        binary_rendered = gen.binary_wire_case(op, "val built = GeneratedCatalogRequests.getSpecial(config)", uri)
        self.assertIn(f"request.uri.copy(querySegments = Nil).toString == {gen.scala_literal(uri)}", binary_rendered)

        special_accept = 'application/vnd.test+json; q="1"\\x'
        with (
            patch.dict(gen.OPERATION_OVERRIDES, {"getSpecial": {"expected_accept": special_accept}}, clear=True),
            patch.object(gen, "expected_uri", return_value=uri),
        ):
            ctx = make_context(paths={"/items": {"get": op}})
            wire_rendered = gen.wire_case(ctx, "/items", "GET", op)
        self.assertIn(f"request.uri.copy(querySegments = Nil).toString == {gen.scala_literal(uri)}", wire_rendered)
        self.assertIn(f'request.header("Accept").contains({gen.scala_literal(special_accept)})', wire_rendered)

    def _assert_run_fails_before_writing(
        self,
        spec: dict,
        message_pattern: str,
        extra_patches: dict[str, object] | None = None,
    ) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            write_minimal_workspace(root, spec)
            sentinel = root / "docs/keep.txt"
            sentinel.parent.mkdir(parents=True, exist_ok=True)
            sentinel.write_text("unchanged", encoding="utf-8")
            ctx = gen.ContractContext.load(root)
            patches: dict[str, object] = {
                "SENSITIVE_FIELD_NAMES": set(),
                "SENSITIVE_MODEL_FIELDS": {("RunnerRegistrationToken", "token")},
                "NOT_SENSITIVE_FIELDS": {},
                "SENSITIVE_ALIAS_MODELS": set(),
                "QUERY_ENUMS": {},
                "OPERATION_OVERRIDES": {},
                "RUNNER_TOKEN_COMPANIONS": {},
                "EXCEPTIONAL_OPERATIONS": {},
                "CLIENT_NAMESPACES": {"Catalog"},
                "EXPECTED_GENERATED_OPERATIONS": 1,
                **(extra_patches or {}),
            }
            with patch.multiple(gen, **patches):
                with self.assertRaisesRegex(ValueError, message_pattern):
                    gen.run(ctx)

            self.assertEqual(sentinel.read_text(encoding="utf-8"), "unchanged")
            assert_no_core_files_written(self, root)
            self.assertFalse((root / "docs/contract-operations.md").exists())
            self.assertFalse((root / "docs/contract-models.md").exists())

    def test_validate_rejects_bad_operation_overrides_keys_and_types_before_writing(self) -> None:
        bad_overrides = [
            ("unknown", {"getCatalog": {"unknown_key": True}}, "unknown OPERATION_OVERRIDES keys"),
            ("result", {"getCatalog": {"result": ("String",)}}, "override 'result' must be"),
            ("accept", {"getCatalog": {"accept": 123}}, "override 'accept' must be str"),
            ("expected_accept", {"getCatalog": {"expected_accept": 123}}, "override 'expected_accept' must be str"),
            ("fixture", {"getCatalog": {"fixture": 123}}, "override 'fixture' must be str"),
            ("expected", {"getCatalog": {"expected": 123}}, "override 'expected' must be str"),
            ("binary", {"getCatalog": {"binary": "yes"}}, "override 'binary' must be bool"),
            ("raw_body", {"getCatalog": {"raw_body": "yes"}}, "override 'raw_body' must be bool"),
        ]
        for label, overrides, pattern in bad_overrides:
            with self.subTest(override=label):
                self._assert_run_fails_before_writing(
                    minimal_valid_spec(),
                    pattern,
                    {"OPERATION_OVERRIDES": overrides},
                )

    def test_validate_rejects_unsupported_sensitive_non_record_before_writing(self) -> None:
        for bad_name, bad_schema in (
            ("SecretInt", {"type": "integer"}),
            ("SecretInstant", {"type": "string", "format": "date-time"}),
        ):
            with self.subTest(definition=bad_name):
                spec = minimal_valid_spec()
                spec["definitions"][bad_name] = bad_schema
                self._assert_run_fails_before_writing(
                    spec,
                    "cannot build secret fixture",
                    {"SENSITIVE_ALIAS_MODELS": {bad_name}},
                )

    def test_validate_rejects_missing_and_non_record_legacy_models_before_writing(self) -> None:
        missing_spec = minimal_valid_spec()
        del missing_spec["definitions"]["PRBranchInfo"]
        self._assert_run_fails_before_writing(missing_spec, "missing legacy contract models.*PRBranchInfo")

        non_record_spec = minimal_valid_spec()
        non_record_spec["definitions"]["Team"] = {"type": "string"}
        self._assert_run_fails_before_writing(non_record_spec, "legacy contract models must be record schemas.*Team")

    def test_validate_rejects_undefined_required_fields_before_writing(self) -> None:
        spec = minimal_valid_spec()
        spec["definitions"]["BrokenRequired"] = {
            "type": "object",
            "required": ["missingField"],
            "properties": {"id": {"type": "integer"}},
        }
        self._assert_run_fails_before_writing(spec, "BrokenRequired: required fields not declared in properties")

    def test_read_handwritten_operation_ids_ignores_scala_comments_and_preserves_strings(self) -> None:
        scala_source = '''
package io.worxbend.gitea4s.http

object GiteaEndpoints:
  // val skippedLineNamed = GiteaEndpoint(operationId = "lineNamedOp")
  // val skippedLinePos = GiteaEndpoint("GET", "/line", "linePosOp", Nil, "ok")
  /*
    val skippedBlockNamed = GiteaEndpoint(operationId = "blockNamedOp")
    val skippedBlockPos = GiteaEndpoint("POST", "/block", "blockPosOp", Nil, "ok")
    /* nested block comment still ignored: operationId = "nestedBlockOp" */
    GiteaEndpoint("DELETE", "/nested", "nestedBlockPosOp", Nil, "ok")
  */
  val activePos: GiteaEndpoint = GiteaEndpoint("GET", "/repos/{owner}/a//b", "activePosOp", Nil, "ok") // operationId = "trailingCommentOp"
  val activeNamed: GiteaEndpoint = GiteaEndpoint(
    method = "POST",
    path = "/items",
    operationId = /* inline comment */ "activeNamedOp",
    parameters = Nil,
    response = "ok"
  )
  val activeCopy: GiteaEndpoint = activeNamed.copy(method = "DELETE", operationId = "activeCopyOp")
  val quoteChar: Char = '"'
  val singleQuotedWithEscapes: String = "escaped \\" // still in string /* not comment */"
  val tripleQuotedWithMarkers: String = """
    /* not an unclosed block comment
    // not a line comment
  """
  val afterStrings: GiteaEndpoint = GiteaEndpoint("PUT", "/after", "afterStringsOp", Nil, "ok")
'''
        with tempfile.TemporaryDirectory() as tmp:
            endpoints_file = Path(tmp) / "GiteaEndpoints.scala"
            endpoints_file.write_text(scala_source, encoding="utf-8")
            self.assertEqual(
                gen.read_handwritten_operation_ids(endpoints_file),
                frozenset({"activePosOp", "activeNamedOp", "activeCopyOp", "afterStringsOp"}),
            )

    def test_validate_precomputes_model_and_legacy_fixtures_before_writing(self) -> None:
        spec = minimal_valid_spec()
        spec["definitions"]["PlainRecord"] = {"type": "object", "properties": {"id": {"type": "integer"}}}
        real_model_fixture = gen.model_fixture

        def bad_plain_fixture(ctx: gen.ContractContext, name: str) -> gen.JsonValue:
            return "not-an-object" if name == "PlainRecord" else real_model_fixture(ctx, name)

        with patch.object(gen, "model_fixture", side_effect=bad_plain_fixture):
            self._assert_run_fails_before_writing(spec, "PlainRecord: record fixture must be a JSON object")

        def bad_legacy_fixture(ctx: gen.ContractContext, name: str) -> gen.JsonValue:
            return ["not-an-object"] if name == "User" else real_model_fixture(ctx, name)

        with patch.object(gen, "model_fixture", side_effect=bad_legacy_fixture):
            self._assert_run_fails_before_writing(minimal_valid_spec(), "User: record fixture must be a JSON object")

    def test_validate_checks_exceptional_operations_before_writing(self) -> None:
        form_data_op = {
            "operationId": "uploadItem",
            "parameters": [
                {"name": "id", "in": "path", "required": True, "type": "integer"},
                {"name": "attachment", "in": "formData", "required": True, "type": "file"},
            ],
            "responses": {"201": {"description": "created", "schema": {"$ref": "#/definitions/User"}}},
        }
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            spec = minimal_valid_spec()
            spec["paths"]["/items/{id}/assets"] = {"post": form_data_op}
            write_minimal_workspace(root, spec)
            api_file = root / "client/src/io/worxbend/gitea4s/api/CatalogApi.scala"
            api_file.parent.mkdir(parents=True, exist_ok=True)
            api_file.write_text("trait CatalogApi extends CatalogOperations:\n  def uploadItem(id: Int): Unit = ()\n", encoding="utf-8")
            ctx = gen.ContractContext.load(root)
            with patch.multiple(
                gen,
                SENSITIVE_FIELD_NAMES=set(),
                SENSITIVE_MODEL_FIELDS={("RunnerRegistrationToken", "token")},
                NOT_SENSITIVE_FIELDS={},
                SENSITIVE_ALIAS_MODELS=set(),
                QUERY_ENUMS={},
                OPERATION_OVERRIDES={},
                RUNNER_TOKEN_COMPANIONS={},
                EXCEPTIONAL_OPERATIONS={"uploadItem": "uploadItem(id: Int): Unit"},
                CLIENT_NAMESPACES={"Catalog"},
                EXPECTED_GENERATED_OPERATIONS=1,
            ):
                gen.validate(ctx)

        exceptional_patch = {
            "EXCEPTIONAL_OPERATIONS": {"uploadItem": "uploadItem(): Unit"},
            "EXPECTED_GENERATED_OPERATIONS": 1,
        }
        bad_cases = [
            (
                "bad_method",
                {"/items": {"get": make_operation("getCatalog", responses={"204": {"description": "ok"}})},
                 "/items/assets": {"head": make_operation("uploadItem", responses={"201": {"description": "ok"}})}},
                {},
                "unsupported HTTP method HEAD",
            ),
            (
                "broken_param_ref",
                {"/items": {"get": make_operation("getCatalog", responses={"204": {"description": "ok"}})},
                 "/items/assets": {"post": make_operation(
                     "uploadItem",
                     parameters=[{"name": "body", "in": "body", "schema": {"$ref": "#/definitions/MissingParam"}}],
                     responses={"201": {"description": "ok"}},
                 )}},
                {},
                "no definition for \\$ref #/definitions/MissingParam",
            ),
            (
                "broken_response_ref",
                {"/items": {"get": make_operation("getCatalog", responses={"204": {"description": "ok"}})},
                 "/items/assets": {"post": make_operation("uploadItem", responses={"404": {"$ref": "#/responses/missingResp"}})}},
                {},
                "no 2xx success response declared",
            ),
            (
                "broken_2xx_response_ref",
                {"/items": {"get": make_operation("getCatalog", responses={"204": {"description": "ok"}})},
                 "/items/assets": {"post": make_operation("uploadItem", responses={"201": {"$ref": "#/responses/missingResp"}})}},
                {},
                "no shared response for \\$ref #/responses/missingResp",
            ),
            (
                "broken_response_schema_ref",
                {"/items": {"get": make_operation("getCatalog", responses={"204": {"description": "ok"}})},
                 "/items/assets": {"post": make_operation("uploadItem", responses={"201": {"$ref": "#/responses/badSchema"}})}},
                {"badSchema": {"description": "bad", "schema": {"$ref": "#/definitions/MissingModel"}}},
                "no definition for \\$ref #/definitions/MissingModel",
            ),
            (
                "no_2xx",
                {"/items": {"get": make_operation("getCatalog", responses={"204": {"description": "ok"}})},
                 "/items/assets": {"post": make_operation("uploadItem", responses={"404": {"description": "missing"}})}},
                {},
                "uploadItem: no 2xx success response declared",
            ),
        ]
        for label, paths, responses, pattern in bad_cases:
            with self.subTest(case=label):
                spec = minimal_valid_spec()
                spec["paths"] = paths
                spec["responses"] = responses
                self._assert_run_fails_before_writing(spec, pattern, exceptional_patch)

    def test_check_operation_validates_consumes_and_produces_media_contracts(self) -> None:
        body_param = [{"name": "body", "in": "body", "schema": {"type": "string"}}]
        for bad_consumes in (["text/plain"], ["application/json", "text/plain"], ["application/xml"]):
            with self.subTest(consumes=bad_consumes):
                op = make_operation("getCatalog", parameters=body_param, responses={"200": {"description": "ok"}})
                op["consumes"] = bad_consumes
                self._assert_run_fails_before_writing(minimal_valid_spec(op), "requires raw_body=True")

        raw_op = make_operation("getCatalog", parameters=body_param, responses={"200": {"description": "ok"}})
        raw_op["consumes"] = ["text/plain"]
        ctx_raw = make_context(paths={"/catalog": {"post": raw_op}})
        with patch.dict(gen.OPERATION_OVERRIDES, {"getCatalog": {"raw_body": True}}, clear=True):
            gen.check_operation(ctx_raw, "/catalog", "POST", raw_op)

        no_body_op = make_operation("getCatalog", responses={"204": {"description": "ok"}})
        no_body_op["consumes"] = ["text/plain"]
        with patch.dict(gen.OPERATION_OVERRIDES, {}, clear=True):
            gen.check_operation(make_context(paths={"/catalog": {"get": no_body_op}}), "/catalog", "GET", no_body_op)

        for bad_produces in (["application/json", "text/plain"], ["application/xml"]):
            with self.subTest(produces=bad_produces):
                op = make_operation("getCatalog", responses={"200": {"description": "ok", "schema": {"type": "string"}}})
                op["produces"] = bad_produces
                self._assert_run_fails_before_writing(
                    minimal_valid_spec(op), "requires an `accept` or `binary=True` override"
                )

        for good_produces in (["text/html"], ["text/plain"]):
            with self.subTest(produces=good_produces):
                op = make_operation("getCatalog", responses={"200": {"description": "ok", "schema": {"type": "string"}}})
                op["produces"] = good_produces
                with patch.dict(gen.OPERATION_OVERRIDES, {}, clear=True):
                    gen.check_operation(make_context(paths={"/catalog": {"get": op}}), "/catalog", "GET", op)

        multi_produces = make_operation("getCatalog", responses={"200": {"description": "ok", "schema": {"type": "string"}}})
        multi_produces["produces"] = ["application/json", "text/plain"]
        ctx_multi = make_context(paths={"/catalog": {"get": multi_produces}})
        for override in ({"accept": "Accept.TextPlain"}, {"binary": True}):
            with self.subTest(override=override):
                with patch.dict(gen.OPERATION_OVERRIDES, {"getCatalog": override}, clear=True):
                    gen.check_operation(ctx_multi, "/catalog", "GET", multi_produces)

    def test_read_handwritten_model_names_requires_dir_and_strips_comments(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            missing_dir = Path(tmp) / "missing-models"
            with self.assertRaisesRegex(ValueError, "handwritten models directory does not exist"):
                gen.read_handwritten_model_names(missing_dir)

            models_dir = Path(tmp) / "models"
            models_dir.mkdir()
            (models_dir / "Models.scala").write_text(
                '''
package io.worxbend.gitea4s.model

// case class CommentedOut(id: Long)
/*
final case class BlockCommented(id: Long)
/* sealed trait NestedCommented */
*/
object Helpers:
  val url = "https://example.com /* not a comment"
  val blockText = """
    // still inside string literal
    /* also inside string literal */
  """

final case class RealModel(id: Long)
sealed trait RealTrait
enum RealEnum:
  case One
''',
                encoding="utf-8",
            )
            self.assertEqual(
                gen.read_handwritten_model_names(models_dir),
                frozenset({"RealModel", "RealTrait", "RealEnum"}),
            )

    def test_extending_api_and_check_exceptional_signatures_ignore_comments_and_preserve_strings(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            api_dir = root / "client/src/io/worxbend/gitea4s/api"
            api_dir.mkdir(parents=True)
            api_file = api_dir / "CatalogApi.scala"
            ctx = make_context(root=root, paths={"/items": {"post": make_operation("uploadItem")}})

            api_file.write_text(
                '''
// trait CatalogApi extends CatalogOperations
/*
  /* nested: trait CatalogApi extends CatalogOperations */
  def uploadItem(id: Long): Unit = ()
*/
trait CatalogApi:
  // def uploadItem(id: Long): Unit
  val note: String = "keeps /* closed */"
''',
                encoding="utf-8",
            )
            self.assertIsNone(gen.extending_api(ctx, "Catalog"))
            with patch.dict(gen.EXCEPTIONAL_OPERATIONS, {"uploadItem": "uploadItem(id: Long): Unit"}, clear=True):
                with self.assertRaisesRegex(ValueError, "declares no `def uploadItem\\(`"):
                    gen.check_exceptional_signatures(ctx)

            api_file.write_text(
                '''
object Docs:
  val hint: String = "https://example.com /* unclosed in string"
  val multi: String = """
    // not a line comment
    /* not a block comment
  """
trait CatalogApi extends CatalogOperations:
  def uploadItem(id: Long): Unit = ()
''',
                encoding="utf-8",
            )
            self.assertEqual(gen.extending_api(ctx, "Catalog"), "CatalogApi")
            with patch.dict(gen.EXCEPTIONAL_OPERATIONS, {"uploadItem": "uploadItem(id: Long): Unit"}, clear=True):
                gen.check_exceptional_signatures(ctx)

    def test_unit_decoder_and_runner_token_overrides_avoid_single_status_sets(self) -> None:
        self.assertEqual(gen.unit_decoder([204]), "GiteaResponseMapper.decodeNoContent")
        self.assertEqual(
            gen.unit_decoder([200]),
            "response => GiteaResponseMapper.decodeUnitAt(response, StatusCode.Ok)",
        )
        self.assertEqual(
            gen.unit_decoder([201]),
            "response => GiteaResponseMapper.decodeUnitAt(response, StatusCode.Created)",
        )
        self.assertEqual(
            gen.unit_decoder([201, 204]),
            "response => GiteaResponseMapper.decodeUnitAt(response, Set(StatusCode.Created, StatusCode.NoContent))",
        )
        for op_id in (
            "adminCreateRunnerRegistrationToken",
            "orgCreateRunnerRegistrationToken",
            "repoCreateRunnerRegistrationToken",
            "userCreateRunnerRegistrationToken",
        ):
            self.assertEqual(
                gen.OPERATION_OVERRIDES[op_id]["result"],
                ("Unit", "response => GiteaResponseMapper.decodeUnitAt(response, StatusCode.Ok)"),
            )

    def test_query_parameter_ignores_non_query_parameters(self) -> None:
        path_param = {"name": "state", "in": "path", "required": True, "type": "string"}
        query_param = {"name": "state", "in": "query", "type": "string", "enum": ["open", "closed"]}
        body_param = {"name": "payload", "in": "body", "schema": {"type": "string"}}
        op = make_operation("listStateItems", parameters=[path_param, body_param, query_param])
        ctx = make_context(paths={"/items/{state}": {"get": op}})

        self.assertIs(gen.query_parameter(ctx, "listStateItems", "state"), query_param)
        with self.assertRaises(KeyError):
            gen.query_parameter(ctx, "listStateItems", "payload")

    def test_generate_wire_tests_and_check_generated_dirs_use_wire_support(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            spec = minimal_valid_spec(
                make_operation(
                    "createCatalogItem",
                    parameters=[{"name": "body", "in": "body", "schema": {"type": "string"}}],
                    responses={"201": {"description": "created"}},
                )
            )
            write_minimal_workspace(root, spec)
            ctx = gen.ContractContext.load(root)
            with patch.multiple(
                gen,
                SENSITIVE_FIELD_NAMES=set(),
                SENSITIVE_MODEL_FIELDS={("RunnerRegistrationToken", "token")},
                NOT_SENSITIVE_FIELDS={},
                SENSITIVE_ALIAS_MODELS=set(),
                QUERY_ENUMS={},
                OPERATION_OVERRIDES={},
                RUNNER_TOKEN_COMPANIONS={},
                EXCEPTIONAL_OPERATIONS={},
                CLIENT_NAMESPACES={"Catalog"},
                EXPECTED_GENERATED_OPERATIONS=1,
            ):
                gen.run(ctx)
                gen.check_generated_dirs(ctx)
                extra = ctx.wire_spec_dir / "GeneratedExtra.scala"
                extra.write_text("object GeneratedExtra\n", encoding="utf-8")
                with self.assertRaisesRegex(ValueError, "GeneratedExtra.scala"):
                    gen.check_generated_dirs(ctx)

            wire_source = (ctx.wire_spec_dir / "GeneratedWire00Spec.scala").read_text(encoding="utf-8")
            self.assertIn("import GeneratedWireSupport.*", wire_source)
            self.assertNotIn("private val errorBody", wire_source)
            self.assertNotIn("private def decodeAt", wire_source)
            self.assertNotIn("import sttp.client4.*", wire_source)

    def test_generate_model_tests_unifies_round_trip_wrapping_within_max_line(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            spec = minimal_valid_spec()
            ctx = gen.ContractContext.from_spec(spec, root=root)
            gen.generate_model_tests(ctx)

            legacy_source = (root / "core/test/src/io/worxbend/gitea4s/model/ExistingContractModelsSpec.scala").read_text(
                encoding="utf-8"
            )
            generated_source = (
                root / "core/test/src/io/worxbend/gitea4s/model/contract/GeneratedModelsSpec.scala"
            ).read_text(encoding="utf-8")
            self.assertIn("decoded.flatMap(value => value.toJson.fromJson[User]) == decoded", legacy_source)
            self.assertIn("decoded.flatMap(value => value.toJson.fromJson[User]) == decoded", generated_source)
            for line in legacy_source.splitlines():
                if not line.lstrip().startswith("val json = "):
                    self.assertLessEqual(len(line), gen.MAX_LINE, f"line exceeds MAX_LINE: {line}")

    def test_operation_notes_and_doc_lines_cover_summaries_notes_and_exceptional_ops(self) -> None:
        ctx = make_context(
            definitions={"Item": {"type": "object", "properties": {"id": {"type": "integer"}}}},
            paths={
                "/items/{id}": {
                    "get": make_operation(
                        "getOptionalItem",
                        summary="Fetch an item.",
                        responses={
                            "200": {"description": "ok", "schema": {"$ref": "#/definitions/Item"}},
                            "204": {"description": "empty"},
                        },
                    )
                },
                "/check": {
                    "get": make_operation(
                        "checkFlag",
                        summary="Check flag",
                        responses={"204": {"description": "yes"}, "404": {"description": "no"}},
                    )
                },
                "/repos/{owner}/{repo}/actions/artifacts/{artifact_id}/zip": {
                    "get": make_operation(
                        "downloadArtifact",
                        summary="Download artifact",
                        parameters=[
                            {"name": "owner", "in": "path", "required": True, "type": "string"},
                            {"name": "repo", "in": "path", "required": True, "type": "string"},
                            {"name": "artifact_id", "in": "path", "required": True, "type": "string"},
                        ],
                        responses={"302": {"description": "redirect"}},
                    )
                },
            },
        )
        optional_lines = gen.operation_doc_lines(ctx, "/items/{id}", "GET", ctx.spec_operation("getOptionalItem"))
        self.assertIn(
            "Fetch an item. `None` when the server answers 204 with no body; `Some` for 200.",
            optional_lines,
        )

        check_lines = gen.operation_doc_lines(ctx, "/check", "GET", ctx.spec_operation("checkFlag"))
        self.assertIn(
            "Check flag. Succeeds with `()` on 204 and fails with `GiteaError.NotFound` on 404.",
            check_lines,
        )

        download_lines = gen.operation_doc_lines(
            ctx,
            "/repos/{owner}/{repo}/actions/artifacts/{artifact_id}/zip",
            "GET",
            ctx.spec_operation("downloadArtifact"),
        )
        self.assertIn(
            "Download artifact. Buffers the full binary body in memory. Follows redirects without forwarding "
            "`Authorization`; when `GiteaConfig.otp` is set, redirects are not followed and a 3xx fails with "
            "`GiteaError.ServerError`.",
            download_lines,
        )

    def test_operation_scaladoc_and_request_method_document_route_notes_and_config(self) -> None:
        op = make_operation(
            "checkFlag",
            summary="Check flag",
            parameters=[{"name": "owner", "in": "path", "required": True, "type": "string", "description": "repo owner"}],
            responses={"204": {"description": "yes"}, "404": {"description": "no"}},
        )
        ctx = make_context(paths={"/check/{owner}": {"get": op}})

        trait_doc = gen.scaladoc(ctx, "GET", "/check/{owner}", op)
        self.assertEqual(gen.operation_scaladoc(ctx, ("GET", "/check/{owner}"), op), trait_doc)
        self.assertNotIn("@param config", trait_doc)
        self.assertIn("@param owner repo owner", trait_doc)

        rendered_request = gen.request_method(ctx, "/check/{owner}", "GET", op)
        self.assertIn("Check flag. `GET /check/{owner}`.", rendered_request)
        self.assertIn("Succeeds with `()` on 204 and fails with `GiteaError.NotFound` on 404.", rendered_request)
        self.assertIn(f"@param config {gen.CONFIG_PARAM_DOC}", rendered_request)
        self.assertIn("@param owner repo owner", rendered_request)
        self.assertLess(
            rendered_request.index("@param config"),
            rendered_request.index("@param owner"),
        )


if __name__ == "__main__":
    unittest.main()
