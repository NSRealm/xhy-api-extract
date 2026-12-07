"""End-to-end Phase 1 deterministic extraction, backend v1 reconciliation, and contract build runner."""
import argparse
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
EXTRACTOR_SRC = ROOT / "extractor" / "src"
SCRIPTS_DIR = ROOT / "scripts"
OUT_IR = ROOT / "out" / "ir"


def run_cmd(cmd: list) -> None:
    print(f"[phase1] running: {' '.join(cmd)}")
    proc = subprocess.run(cmd, check=False)
    if proc.returncode != 0:
        sys.exit(proc.returncode)


def main() -> None:
    ap = argparse.ArgumentParser(description="Run full Phase 0 + Phase 1 deterministic frontend pipeline")
    ap.add_argument("--verify-backend-deep", action="store_true", help="Also verify SHA-256 of all 4,186 backend route JSONs")
    args = ap.parse_args()

    OUT_IR.mkdir(parents=True, exist_ok=True)
    # Phase 0 base extractors
    run_cmd(["node", str(EXTRACTOR_SRC / "parse_router.js"), str(OUT_IR / "router.json")])
    run_cmd(["node", str(EXTRACTOR_SRC / "parse_api_modules.js"), str(OUT_IR / "api-modules.json")])
    run_cmd(["node", str(EXTRACTOR_SRC / "parse_all_smoke.js"), str(OUT_IR / "phase0-smoke.json")])
    # W1: Full SFC + JS modules AST extraction
    run_cmd(["node", str(EXTRACTOR_SRC / "parse_sfc.js"), str(OUT_IR / "sfc-facts.json")])
    run_cmd(["node", str(EXTRACTOR_SRC / "parse_js_modules.js"), str(OUT_IR / "js-modules.json")])
    # W2: Dependency graph, shared components & deterministic callIds
    run_cmd(["node", str(EXTRACTOR_SRC / "build_dependency_graph.js"), str(OUT_IR / "dependency-graph.json")])
    # W3: Locked backend v1 reconciliation
    w3_cmd = ["python", str(SCRIPTS_DIR / "reconcile_backend_v1.py")]
    if args.verify_backend_deep:
        w3_cmd.append("--verify-backend-deep")
    run_cmd(w3_cmd)
    # W4: Page/component contract assembly (with offline jschon validation) + domain nav graphs
    run_cmd(["python", str(SCRIPTS_DIR / "build_page_contracts.py")])
    run_cmd(["python", str(SCRIPTS_DIR / "build_domain_nav_graph.py")])
    print("[phase1] ALL STEPS COMPLETED SUCCESSFULLY.")


if __name__ == "__main__":
    main()
