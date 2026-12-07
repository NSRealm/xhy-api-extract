"""Phase 3: Fail-fast end-to-end exit gate runner and completeness/read-only verifier.

Replaces error-prone multi-line PowerShell blocks by halting immediately on any non-zero exit code and checking:
  1. Full 458/458 strict narrative verification (--scope all --strict)
  2. Full Markdown rendering (render_frontend_docs.py)
  3. Exact per-pageId presence of all 458 contracts, 458 narratives, 458 page Markdown docs,
     and all 22 domain CATALOG.md files + top-level README.md against out/ir/router.json
  4. All unit tests (test_phase0, test_phase1, test_phase2_verifier, test_phase3_ops)
  5. Golden-30 strict evaluators (Phase 1 deterministic + Phase 2 L2 & 4-layer permissions)
  6. Cryptographic read-only proof on console-main (via reconcile_backend_v1.compute_frontend_source_hash)
     and git status cleanliness on contract-analyzer/
"""
import argparse
import json
from pathlib import Path
import subprocess
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
WORKSPACE_ROOT = FRONTEND_ROOT.parent
OUT_DIR = FRONTEND_ROOT / "out"
ROUTER_IR_PATH = OUT_DIR / "ir" / "router.json"
CONTRACTS_DIR = OUT_DIR / "pages" / "contracts"
NARRATIVES_DIR = OUT_DIR / "pages" / "narratives"
DOCS_DIR = OUT_DIR / "pages" / "docs"
RECON_PATH = OUT_DIR / "api-index" / "reconciliation.json"

sys.path.insert(0, str(FRONTEND_ROOT / "scripts"))
from reconcile_backend_v1 import compute_frontend_source_hash  # noqa: E402


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def verify_rendered_completeness(
    router_ir_path: Path = ROUTER_IR_PATH,
    contracts_dir: Path = CONTRACTS_DIR,
    narratives_dir: Path = NARRATIVES_DIR,
    docs_dir: Path = DOCS_DIR,
) -> dict:
    router_ir = read_json(router_ir_path)
    routes = router_ir["routes"]
    expected_domains = sorted({r["menuDomain"] for r in routes})

    missing_contracts = []
    missing_narratives = []
    missing_docs = []
    for r in routes:
        pid = r["pageId"]
        dom = r["menuDomain"]
        if not (contracts_dir / f"{pid}.json").is_file():
            missing_contracts.append(pid)
        if not (narratives_dir / f"{pid}.json").is_file():
            missing_narratives.append(pid)
        if not (docs_dir / dom / f"{pid}.md").is_file():
            missing_docs.append(f"{dom}/{pid}.md")

    missing_catalogs = [
        f"{dom}/CATALOG.md"
        for dom in expected_domains
        if not (docs_dir / dom / "CATALOG.md").is_file()
    ]
    missing_readme = not (docs_dir / "README.md").is_file()

    ok = not (missing_contracts or missing_narratives or missing_docs or missing_catalogs or missing_readme)
    return {
        "passed": ok,
        "expectedRoutes": len(routes),
        "expectedDomains": len(expected_domains),
        "missingContracts": missing_contracts[:30],
        "missingNarratives": missing_narratives[:30],
        "missingDocs": missing_docs[:30],
        "missingCatalogs": missing_catalogs,
        "missingReadme": missing_readme,
    }


def verify_readonly_sources(recon_path: Path = RECON_PATH) -> dict:
    recon = read_json(recon_path)
    expected_hash = recon["sourceSnapshot"]["frontendCommitOrHash"]
    actual_hash = compute_frontend_source_hash()
    frontend_ok = actual_hash == expected_hash

    proc = subprocess.run(
        ["git", "-c", f"safe.directory={WORKSPACE_ROOT.as_posix()}", "-C", str(WORKSPACE_ROOT), "status", "--short", "--", "contract-analyzer"],
        capture_output=True,
        text=True,
        check=False,
    )
    backend_changes = [ln for ln in proc.stdout.splitlines() if ln.strip()]
    backend_ok = proc.returncode == 0 and len(backend_changes) == 0

    return {
        "passed": frontend_ok and backend_ok,
        "frontendHashExpected": expected_hash,
        "frontendHashActual": actual_hash,
        "frontendUnchanged": frontend_ok,
        "backendGitClean": backend_ok,
        "backendChanges": backend_changes,
    }


def run_step(label: str, cmd: list[str]) -> None:
    print(f"[phase3-exit] STEP: {label}")
    proc = subprocess.run(cmd, cwd=str(FRONTEND_ROOT), check=False)
    if proc.returncode != 0:
        print(f"[phase3-exit] FAILED ({proc.returncode}): {label}", file=sys.stderr)
        sys.exit(proc.returncode)


def main():
    ap = argparse.ArgumentParser(description="Fail-fast Phase 3 exit gate runner")
    ap.add_argument("--check-readonly-only", action="store_true", help="Only verify console-main SHA-256 & contract-analyzer git cleanliness")
    args = ap.parse_args()

    if args.check_readonly_only:
        ro = verify_readonly_sources()
        print(json.dumps(ro, ensure_ascii=False, indent=2))
        if not ro["passed"]:
            sys.exit(1)
        return

    # 1. Full 458/458 strict narrative verification
    run_step("Verify all 458 narratives (--scope all --strict)", [
        sys.executable, "scripts/verify_frontend_narratives.py",
        "--scope", "all", "--strict", "--report", "out/reports/phase3-all-verification.json",
    ])
    # 2. Full Markdown rendering
    run_step("Render all 458 Markdown docs & 22 domain CATALOGs", [
        sys.executable, "scripts/render_frontend_docs.py",
    ])
    # 3. Exact per-pageId completeness assertion
    comp = verify_rendered_completeness()
    print("[phase3-exit] Completeness:", json.dumps(comp, ensure_ascii=False))
    if not comp["passed"]:
        sys.exit(1)
    # 4. Unit tests
    for tfile in (
        "benchmark/tests/test_phase0.py",
        "benchmark/tests/test_phase1.py",
        "benchmark/tests/test_phase2_verifier.py",
        "benchmark/tests/test_phase3_ops.py",
    ):
        run_step(f"Unit test {tfile}", [sys.executable, tfile])
    # 5. Golden-30 strict evaluators
    run_step("Golden-30 Phase 1 strict eval", [sys.executable, "benchmark/evaluate_phase1_golden.py", "--strict"])
    run_step("Golden-30 Phase 2 L2 + 4-layer strict eval", [sys.executable, "benchmark/evaluate_phase2_l2.py", "--strict"])
    # 6. Cryptographic read-only source proof
    ro = verify_readonly_sources()
    print("[phase3-exit] Read-only check:", json.dumps(ro, ensure_ascii=False))
    if not ro["passed"]:
        sys.exit(1)

    print("[phase3-exit] ALL PHASE 3 EXIT GATES PASSED (458/458).")


if __name__ == "__main__":
    main()
