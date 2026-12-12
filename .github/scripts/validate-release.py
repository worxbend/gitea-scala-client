#!/usr/bin/env python3
"""Require the selected release tag and every published coordinate to agree."""

import json
import os
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

sys.path.insert(0, str(Path(__file__).resolve().parent))
from _publishing import ARTIFACTS, ORGANIZATION, ROOT, SELECTOR, output, path_from_ref, release_tag


def main() -> None:
    tag = release_tag()
    actual = output("git", "rev-parse", "HEAD")
    tagged = output("git", "rev-parse", f"refs/tags/{tag}^{{commit}}")
    validated = os.environ.get("VALIDATED_SHA", "")
    if actual != tagged or actual != os.environ.get("GITHUB_SHA") or actual != validated:
        raise ValueError("checkout, selected tag, workflow SHA and validated CI commit must agree")
    versions = json.loads(output(str(ROOT / "mill"), "show", f"{SELECTOR}.publishVersion"))
    expected = {f"{module}.publishVersion": tag[1:] for module in ARTIFACTS}
    if versions != expected:
        raise ValueError(f"all library versions must match {tag}: {versions}")
    poms = json.loads(output(str(ROOT / "mill"), "show", f"{SELECTOR}.pom"))
    ns = {"m": "http://maven.apache.org/POM/4.0.0"}
    for module, artifact in ARTIFACTS.items():
        path = path_from_ref(poms[f"{module}.pom"])
        pom = ET.parse(path).getroot()
        coordinates = tuple(
            pom.findtext(f"m:{field}", namespaces=ns)
            for field in ("groupId", "artifactId", "version")
        )
        if coordinates != (ORGANIZATION, artifact, tag[1:]):
            raise ValueError(f"unexpected release coordinates: {coordinates}")
        for dependency in pom.findall("m:dependencies/m:dependency", ns):
            dep_id = dependency.findtext("m:artifactId", namespaces=ns)
            if dep_id in ARTIFACTS.values():
                group = dependency.findtext("m:groupId", namespaces=ns)
                version = dependency.findtext("m:version", namespaces=ns)
                if (group, version) != (ORGANIZATION, tag[1:]):
                    raise ValueError(f"incorrect internal dependency in {artifact}: {dep_id}")
        print(":".join(coordinates), flush=True)


if __name__ == "__main__":
    main()
