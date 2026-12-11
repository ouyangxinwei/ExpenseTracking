#!/usr/bin/env python3
"""Validate ExpenseTracking JSON Schema contracts and their declared examples."""

from __future__ import annotations

import json
import sys
from pathlib import Path
from typing import Any

from jsonschema import Draft202012Validator, FormatChecker
from jsonschema.exceptions import SchemaError, ValidationError

ROOT = Path(__file__).resolve().parents[2]
CONTRACTS_DIR = ROOT / "docs" / "contracts"
META_SCHEMA_ID = "https://json-schema.org/draft/2020-12/schema"


def iter_schema_examples(schema: dict[str, Any]) -> list[Any]:
    examples = schema.get("examples", [])
    if not isinstance(examples, list):
        raise ValueError("'examples' must be an array when present")
    return examples


def main() -> int:
    schema_files = sorted(CONTRACTS_DIR.rglob("*.schema.json"))
    if not schema_files:
        print(f"ERROR: no JSON Schema files found under {CONTRACTS_DIR}", file=sys.stderr)
        return 1

    errors: list[str] = []
    seen_ids: dict[str, Path] = {}
    format_checker = FormatChecker()

    for schema_path in schema_files:
        relative_path = schema_path.relative_to(ROOT)
        try:
            schema = json.loads(schema_path.read_text(encoding="utf-8"))
            if not isinstance(schema, dict):
                raise ValueError("schema root must be a JSON object")
            if schema.get("$schema") != META_SCHEMA_ID:
                raise ValueError(f"$schema must be {META_SCHEMA_ID}")

            schema_id = schema.get("$id")
            if not isinstance(schema_id, str) or not schema_id:
                raise ValueError("$id is required")
            if schema_id in seen_ids:
                raise ValueError(
                    f"duplicate $id also used by {seen_ids[schema_id].relative_to(ROOT)}"
                )
            seen_ids[schema_id] = schema_path

            Draft202012Validator.check_schema(schema)
            validator = Draft202012Validator(schema, format_checker=format_checker)

            for index, example in enumerate(iter_schema_examples(schema), start=1):
                try:
                    validator.validate(example)
                except ValidationError as exc:
                    errors.append(
                        f"{relative_path}: example #{index} is invalid: {exc.message}"
                    )

            print(f"OK  {relative_path}")
        except (OSError, json.JSONDecodeError, SchemaError, ValueError) as exc:
            errors.append(f"{relative_path}: {exc}")

    if errors:
        print("\nContract validation failed:", file=sys.stderr)
        for error in errors:
            print(f"- {error}", file=sys.stderr)
        return 1

    print(
        f"Validated {len(schema_files)} JSON Schema files "
        "against Draft 2020-12; format checks are enabled."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
