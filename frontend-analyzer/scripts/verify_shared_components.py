"""Phase 4: Verify all 272 shared business component contracts & evidence-grounded behaviorSummary for core components (apiCalls >= 5)."""
import argparse
import json
from pathlib import Path
import re
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
CONSOLE_ROOT = FRONTEND_ROOT.parent / "console-main" / "console"
DOCS_DIR = FRONTEND_ROOT / "docs"
OUT_DIR = FRONTEND_ROOT / "out"
COMPS_DIR = OUT_DIR / "components"

sys.path.insert(0, str(FRONTEND_ROOT / "scripts"))
from schema_validator import offline_validator, read_json  # noqa: E402

API_PATH_RE = re.compile(r"/(?:admin|server|resource|qr|api)/[A-Za-z0-9_./{}-]+")


def verify_all_shared_components(
    min_apis_for_summary: int = 5,
    strict: bool = True,
    comps_dir: Path | None = None,
    reconciled_path: Path | None = None,
) -> dict:
    target_comps_dir = comps_dir or COMPS_DIR
    rec_path = reconciled_path or (OUT_DIR / "ir" / "reconciled.json")
    reconciled = read_json(rec_path)
    expected_ids = set((reconciled.get("sharedComponents") or {}).keys())

    comp_files = sorted(target_comps_dir.glob("*.json")) if target_comps_dir.is_dir() else []
    actual_ids = {p.stem for p in comp_files}
    missing_ids = sorted(expected_ids - actual_ids)
    extra_ids = sorted(actual_ids - expected_ids)

    schema = read_json(DOCS_DIR / "02-frontend-shared-component-contract.schema.json")

    total = 0
    core_total = 0
    core_summarized = 0
    schema_errors = []
    summary_errors = []

    with offline_validator() as compile_schema:
        compile_schema(read_json(DOCS_DIR / "01-frontend-page-contract.schema.json"))
        validator = compile_schema(schema)
        for p in comp_files:
            total += 1
            doc = read_json(p)
            cid = doc.get("componentId", p.stem)
            res = validator(doc)
            if not res.valid:
                schema_errors.append({"componentId": cid, "error": str(res.output("basic"))[:300]})
                continue

            api_calls = doc.get("apiCalls") or []
            if len(api_calls) >= min_apis_for_summary:
                core_total += 1
                bs = doc.get("behaviorSummary")
                if not isinstance(bs, str) or not bs.strip():
                    summary_errors.append({"componentId": cid, "code": "MISSING_BEHAVIOR_SUMMARY", "detail": f"apiCalls={len(api_calls)} requires non-null behaviorSummary"})
                    continue
                core_summarized += 1
                if "\n" in bs or "\r" in bs:
                    summary_errors.append({"componentId": cid, "code": "MULTILINE_SUMMARY", "detail": "behaviorSummary must be a single clean paragraph"})
                if len(bs) < 40 or len(bs) > 550:
                    summary_errors.append({"componentId": cid, "code": "LENGTH_OUT_OF_RANGE", "detail": f"len={len(bs)} (expected 40..550)"})

                # Cross-check every cited backend API path against contract apiCalls (prefix/exact match)
                known_paths = set()
                for a in api_calls:
                    np = a.get("normalizedPath") or ""
                    if np:
                        known_paths.add(np)
                        known_paths.add(np.replace("{*}", ""))
                    ru = a.get("rawUrlExpr") or ""
                    if ru:
                        known_paths.add(ru)
                fp = doc.get("filePath") or ""
                src_text = (CONSOLE_ROOT / fp).read_text(encoding="utf-8", errors="ignore") if fp and (CONSOLE_ROOT / fp).is_file() else ""
                for m in API_PATH_RE.finditer(bs):
                    cited = m.group(0).rstrip(".,;:、。）)」`\"'")
                    if cited.endswith("/*") or cited.endswith("/**"):
                        prefix = cited.rstrip("*")
                        if not any(kp.startswith(prefix) for kp in known_paths):
                            summary_errors.append({"componentId": cid, "code": "UNGROUNDED_API_PREFIX", "detail": f"Cited prefix {cited} not in contract apiCalls"})
                    else:
                        # Strip wildcard or check exact / stem / source occurrence
                        bare = re.sub(r"\{[^}]+\}", "{*}", cited)
                        ok = (
                            cited in known_paths
                            or bare in known_paths
                            or any(kp.startswith(cited) or cited.startswith(kp.rstrip("{*}")) and len(kp.rstrip("{*}")) >= 10 for kp in known_paths if kp)
                            or cited in src_text
                        )
                        if not ok:
                            summary_errors.append({"componentId": cid, "code": "UNGROUNDED_API_PATH", "detail": f"Cited API path {cited} not found in contract apiCalls or source"})

    passed = (
        len(missing_ids) == 0
        and len(extra_ids) == 0
        and len(expected_ids) > 0
        and len(schema_errors) == 0
        and len(summary_errors) == 0
    )
    return {
        "passed": passed,
        "expectedComponents": len(expected_ids),
        "totalComponents": total,
        "missingComponentsCount": len(missing_ids),
        "extraComponentsCount": len(extra_ids),
        "missingComponentIds": missing_ids[:40],
        "extraComponentIds": extra_ids[:40],
        "coreThresholdApiCalls": min_apis_for_summary,
        "coreComponentsTotal": core_total,
        "coreComponentsSummarized": core_summarized,
        "schemaErrorCount": len(schema_errors),
        "summaryErrorCount": len(summary_errors),
        "schemaErrors": schema_errors[:20],
        "summaryErrors": summary_errors[:40],
    }


def main():
    ap = argparse.ArgumentParser(description="Verify all shared component contracts and core behaviorSummary coverage")
    ap.add_argument("--min-apis", type=int, default=5, help="Minimum apiCalls count requiring behaviorSummary")
    ap.add_argument("--components-dir", type=Path, default=None, help="Optional components directory to verify")
    ap.add_argument("--strict", action="store_true", help="Exit non-zero on any schema, missing/extra, or summary error")
    ap.add_argument("--report", type=Path, help="Optional JSON report output path")
    args = ap.parse_args()

    res = verify_all_shared_components(min_apis_for_summary=args.min_apis, strict=args.strict, comps_dir=args.components_dir)
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(res, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(res, ensure_ascii=False, indent=2))
    if args.strict and not res["passed"]:
        sys.exit(1)


if __name__ == "__main__":
    main()
