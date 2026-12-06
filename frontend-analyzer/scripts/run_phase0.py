"""Run Phase 0 deterministic AST extractors (router, api modules, full Vue 2.7 smoke parse)."""
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
EXTRACTOR_SRC = ROOT / "extractor" / "src"
OUT_IR = ROOT / "out" / "ir"


def run_node(script_name: str, out_file: Path) -> None:
    cmd = ["node", str(EXTRACTOR_SRC / script_name), str(out_file)]
    print(f"[phase0] running: {' '.join(cmd)}")
    proc = subprocess.run(cmd, check=False)
    if proc.returncode != 0:
        sys.exit(proc.returncode)


def main() -> None:
    OUT_IR.mkdir(parents=True, exist_ok=True)
    run_node("parse_router.js", OUT_IR / "router.json")
    run_node("parse_api_modules.js", OUT_IR / "api-modules.json")
    run_node("parse_all_smoke.js", OUT_IR / "phase0-smoke.json")
    print("[phase0] all extractors completed successfully.")


if __name__ == "__main__":
    main()
