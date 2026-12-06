"""Load the pinned Draft 2020-12 implementation and its local metaschemas."""
import hashlib
import json
import sys
import tempfile
import zipfile
from contextlib import contextmanager
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WHEELS = {
    "jschon-0.11.1-py3-none-any.whl": "2350e8b6747b17358022960f91208bea70de448b914827af3184d30e20500f0f",
    "rfc3986-2.0.0-py2.py3-none-any.whl": "50b1502b60e289cb37883f3dfd34532b8873c7de9f49bb546641ce9cbd256ebd",
}


def read_json(path):
    return json.loads(Path(path).read_text(encoding="utf-8-sig"))


@contextmanager
def offline_validator():
    with tempfile.TemporaryDirectory(prefix="xhy-schema-") as directory:
        for name, digest in WHEELS.items():
            wheel = ROOT / "benchmark" / "vendor" / name
            if hashlib.sha256(wheel.read_bytes()).hexdigest() != digest:
                raise ValueError(f"Wheel checksum mismatch: {name}")
            with zipfile.ZipFile(wheel) as archive:
                archive.extractall(directory)
        sys.path.insert(0, directory)
        try:
            from jschon import JSON, JSONSchema, create_catalog
            catalog = create_catalog("2020-12")

            def compile_schema(schema):
                compiled = JSONSchema(schema, catalog=catalog)
                meta = compiled.validate()
                if not meta.valid:
                    raise ValueError(f"Invalid schema: {meta.output('basic')}")
                return lambda value: compiled.evaluate(JSON(value))

            yield compile_schema
        finally:
            sys.path.remove(directory)
