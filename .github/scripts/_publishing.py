"""Shared release coordinate and Mill artifact helpers for publishing scripts."""

from __future__ import annotations

import os
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
ORGANIZATION = "com.worxbend"
ARTIFACTS = {
    "core": "gitea4s-core_3",
    "client": "gitea4s-client_3",
    "backend-zio": "gitea4s-backend-zio_3",
    "backend-okhttp": "gitea4s-backend-okhttp_3",
}
SELECTOR = "{" + ",".join(ARTIFACTS) + "}"
TAG_PATTERN = re.compile(r"v[0-9]+\.[0-9]+\.[0-9]+(?:-[0-9A-Za-z.-]+)?")


def output(*args: str) -> str:
    return subprocess.check_output(args, cwd=ROOT, text=True, timeout=900).strip()


def release_tag() -> str:
    tag = os.environ.get("GITHUB_REF_NAME", "")
    if (
        os.environ.get("GITHUB_REF_TYPE") != "tag"
        or not TAG_PATTERN.fullmatch(tag)
        or tag.endswith("-SNAPSHOT")
    ):
        raise ValueError("select a release tag vX.Y.Z; branches and snapshots cannot be published")
    return tag


def path_from_ref(ref: str) -> Path:
    parts = ref.split(":", 3)
    if len(parts) != 4 or parts[0] != "ref" or not parts[3]:
        raise ValueError(f"unexpected Mill PathRef format: {ref}")
    return Path(parts[3])
