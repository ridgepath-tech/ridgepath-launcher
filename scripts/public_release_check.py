#!/usr/bin/env python3
"""Reject common private or machine-specific content in tracked files."""

from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
BLOCKED_PATH_PARTS = {
    "local.properties",
    "device-audits",
    "personal",
    "screenshots",
}
BLOCKED_SUFFIXES = {".aab", ".apk", ".jks", ".keystore", ".novabackup"}
TEXT_PATTERNS = {
    "Windows user profile path": re.compile(r"[A-Za-z]:\\Users\\[^\\\s]+", re.IGNORECASE),
    "Unix user profile path": re.compile(r"/(?:Users|home)/[^/\s]+", re.IGNORECASE),
    "private key": re.compile(r"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    "GitHub token": re.compile(r"(?:ghp_|github_pat_)[A-Za-z0-9_]{20,}"),
    "Google API key": re.compile(r"AIza[0-9A-Za-z_-]{20,}"),
    "Stripe secret key": re.compile(r"sk_(?:live|test)_[0-9A-Za-z]{12,}"),
    "personal email address": re.compile(r"[A-Z0-9._%+-]+@(?:gmail|outlook|hotmail|yahoo)\.[A-Z]{2,}", re.IGNORECASE),
}


def tracked_files() -> list[Path]:
    result = subprocess.run(
        ["git", "ls-files", "-z"],
        cwd=ROOT,
        check=True,
        capture_output=True,
    )
    return [ROOT / value.decode("utf-8") for value in result.stdout.split(b"\0") if value]


def main() -> int:
    failures: list[str] = []

    for path in tracked_files():
        relative = path.relative_to(ROOT)
        lowered_parts = {part.lower() for part in relative.parts}
        if lowered_parts & BLOCKED_PATH_PARTS or path.suffix.lower() in BLOCKED_SUFFIXES:
            failures.append(f"blocked tracked path: {relative}")
            continue

        content = path.read_bytes()
        if b"\0" in content:
            continue
        text = content.decode("utf-8", errors="replace")
        for label, pattern in TEXT_PATTERNS.items():
            if pattern.search(text):
                failures.append(f"{label}: {relative}")

    if failures:
        print("Public release check failed:", file=sys.stderr)
        for failure in sorted(set(failures)):
            print(f"- {failure}", file=sys.stderr)
        return 1

    print("Public release check passed.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
