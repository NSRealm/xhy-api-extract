"""Process-safe offline Draft 2020-12 jschon loader for frontend-analyzer.

Reads the pinned wheels from ../contract-analyzer/benchmark/vendor/ in strictly read-only mode
and extracts them ONCE per process (cleaned up via atexit), preventing cached sys.modules['jschon']
from pointing to a deleted TemporaryDirectory during multi-module `unittest discover`.
"""
import atexit
from contextlib import contextmanager
import hashlib
import json
from pathlib import Path
import shutil
import sys
import tempfile
import zipfile

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
VENDOR_DIR = FRONTEND_ROOT.parent / "contract-analyzer" / "benchmark" / "vendor"

WHEELS = {
    "jschon-0.11.1-py3-none-any.whl": "2350e8b6747b17358022960f91208bea70de448b914827af3184d30e20500f0f",
    "rfc3986-2.0.0-py2.py3-none-any.whl": "50b1502b60e289cb37883f3dfd34532b8873c7de9f49bb546641ce9cbd256ebd",
}

_EXTRACTED_DIR: Path | None = None


def read_json(path):
    return json.loads(Path(path).read_text(encoding="utf-8-sig"))


def _ensure_wheels_loaded() -> None:
    global _EXTRACTED_DIR
    if _EXTRACTED_DIR is not None and _EXTRACTED_DIR.is_dir():
        return
    tmp = Path(tempfile.mkdtemp(prefix="fe-jschon-"))
    for name, digest in WHEELS.items():
        wheel = VENDOR_DIR / name
        if hashlib.sha256(wheel.read_bytes()).hexdigest() != digest:
            shutil.rmtree(tmp, ignore_errors=True)
            raise ValueError(f"Wheel checksum mismatch: {name}")
        with zipfile.ZipFile(wheel) as archive:
            archive.extractall(tmp)
    _EXTRACTED_DIR = tmp
    sys.path.insert(0, str(tmp))
    atexit.register(lambda d=tmp: shutil.rmtree(d, ignore_errors=True))


@contextmanager
def offline_validator():
    _ensure_wheels_loaded()
    from jschon import JSON, JSONSchema, create_catalog

    catalog = create_catalog("2020-12")

    def compile_schema(schema):
        compiled = JSONSchema(schema, catalog=catalog)
        meta = compiled.validate()
        if not meta.valid:
            raise ValueError(f"Invalid schema: {meta.output('basic')}")
        return lambda value: compiled.evaluate(JSON(value))

    yield compile_schema
