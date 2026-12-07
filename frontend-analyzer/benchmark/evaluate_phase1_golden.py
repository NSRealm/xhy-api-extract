"""W5: Evaluate Phase 1 deterministic extraction & backend v1 reconciliation on locked Golden-30 GT.

Publishes Call-site Recall, routeId Precision/Recall, Unresolved Rate, and 4-layer Permission Accuracy
separately for Pilot-20, Cross-Domain Canary-10, and Golden-30 combined.
Missing contract files ALWAYS count in the denominator and fail --strict immediately.
"""
import argparse
from collections import Counter
import json
from pathlib import Path
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
GT_PATH = FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json"
DEFAULT_CONTRACTS_DIR = FRONTEND_ROOT / "out" / "pages" / "contracts"
DEFAULT_LINKS_PATH = FRONTEND_ROOT / "out" / "api-index" / "frontend-backend-links.json"
REPORTS_DIR = FRONTEND_ROOT / "out" / "reports"


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def write_json(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")


def call_key_from_contract(call: dict):
    ev0 = call["evidence"][0]
    f_part, l_part = ev0.split("#L", 1)
    line_no = int(l_part.split("-")[0])
    return (f_part, line_no, call["apiExportRef"] or call["normalizedPath"])


def call_key_from_gt(cs: dict):
    return (cs["file"], cs["line"], cs["apiExportRef"] or cs["normalizedPath"])


def check_four_layer_permissions(contract: dict, gt: dict) -> list:
    issues = []
    if contract["route"]["routeKind"] != gt["routeKind"]:
        issues.append(f"routeKind={contract['route']['routeKind']} != {gt['routeKind']}")
    if contract["route"]["redirectTarget"] != gt["expectedRedirectTarget"]:
        issues.append(f"redirectTarget={contract['route']['redirectTarget']} != {gt['expectedRedirectTarget']}")

    vp = contract["visibilityAndPermissions"]
    mv = vp["menuVisibility"]
    rg = vp["routeAccessGuard"]
    ug = vp["uiElementGuards"]
    ba = vp["backendAuthRef"]
    ep = gt["expectedPermissions"]

    # Layer 1: menuVisibility
    exp_mv = ep["menuVisibility"]
    if mv["controlledByBackendMenuPath"] != exp_mv["controlledByBackendMenuPath"]:
        issues.append("menuVisibility.controlledByBackendMenuPath mismatch")
    if mv["staticHidden"] != exp_mv["staticHidden"]:
        issues.append("menuVisibility.staticHidden mismatch")
    if (len(mv["hardcodedHiddenOverrides"]) > 0) != exp_mv["hasHardcodedHiddenOverride"]:
        issues.append("menuVisibility.hasHardcodedHiddenOverride mismatch")

    # Layer 2: routeAccessGuard
    exp_rg = ep["routeAccessGuard"]
    if rg["requiresLogin"] != exp_rg["requiresLogin"]:
        issues.append("routeAccessGuard.requiresLogin mismatch")
    if rg["isWhiteList"] != exp_rg["isWhiteList"]:
        issues.append("routeAccessGuard.isWhiteList mismatch")
    if rg["blocksDirectUrlByBackendMenu"] != exp_rg["blocksDirectUrlByBackendMenu"]:
        issues.append("routeAccessGuard.blocksDirectUrlByBackendMenu mismatch")
    if rg["adminPermGuardLevel"] != exp_rg["adminPermGuardLevel"]:
        issues.append("routeAccessGuard.adminPermGuardLevel mismatch")

    # Layer 3: uiElementGuards — verify exact bound operation scope, expression, evidence span, and trigger!
    all_ui_guards = [
        g
        for bucket in ("productLevelGates", "branchGates", "featureFlags", "inlineTemplateGuards")
        for g in ug.get(bucket, [])
    ]
    triggers = (contract.get("uiSemantics") or {}).get("triggers") or []
    for req in ep["uiElementGuards"].get("requiredGuards", []):
        scope_sub = req["scopeSubstring"]
        expr_sub = req["exprSubstring"]
        ev_sub = req["evidenceSubstring"]
        matched_guard = any(
            scope_sub in (g.get("scope") or "")
            and expr_sub in (g.get("expression") or "")
            and any(ev_sub in ev for ev in (g.get("evidence") or []))
            for g in all_ui_guards
        )
        if not matched_guard:
            issues.append(f"uiElementGuards missing bound guard(scope~={scope_sub}, expr~={expr_sub}, ev~={ev_sub})")
        trig_lbl = req.get("triggerLabel")
        if trig_lbl:
            matched_trig = any(
                trig_lbl in (t.get("label") or "")
                and expr_sub in (t.get("guardExpr") or "")
                and any(ev_sub in ev for ev in (t.get("evidence") or []))
                for t in triggers
            )
            if not matched_trig:
                issues.append(f"triggers missing guarded button(label~={trig_lbl}, expr~={expr_sub}, ev~={ev_sub})")

    # Layer 4: backendAuthRef — verify non-empty authLevelsObserved, expected auth levels, and valid routeId evidence!
    exp_ba = ep["backendAuthRef"]
    exp_has_auth = exp_ba["expectMatchedRoutes"]
    if (ba["matchedBackendRouteCount"] > 0) != exp_has_auth:
        issues.append(f"backendAuthRef.matchedBackendRouteCount={ba['matchedBackendRouteCount']} vs expectMatchedRoutes={exp_has_auth}")
    if exp_has_auth:
        obs_levels = set(ba.get("authLevelsObserved") or [])
        ba_ev = ba.get("evidence") or []
        if not obs_levels:
            issues.append("backendAuthRef.authLevelsObserved is empty")
        if not ba_ev:
            issues.append("backendAuthRef.evidence is empty")
        for req_lvl in exp_ba.get("requiredAuthLevels", []):
            if req_lvl not in obs_levels:
                issues.append(f"backendAuthRef.authLevelsObserved missing '{req_lvl}'")
        matched_rids = {rid for c in contract.get("apiCalls", []) for rid in c["backendMatch"]["routeIds"]}
        if ba_ev and not all(ev in matched_rids for ev in ba_ev):
            issues.append("backendAuthRef.evidence contains routeId not matched in apiCalls")

    return issues


def evaluate_group(gt_pages: list, contracts_dir: Path, page_to_backend: dict) -> dict:
    missing_contracts = 0
    expected_sites = 0
    matched_sites = 0
    perm_checks = 0
    perm_passed = 0
    merged_checks = 0
    merged_passed = 0

    expected_pairs = set()
    predicted_pairs = set()

    non_external_calls = 0
    unresolved_calls = 0
    unresolved_breakdown = Counter()
    mismatches = []

    for gt in gt_pages:
        pid = gt["pageId"]

        # ALWAYS accumulate denominators FIRST so missing contracts can never inflate recall/precision!
        perm_checks += 1
        for cs in gt["expectedCallSites"]:
            expected_sites += 1
            k = call_key_from_gt(cs)
            for rid in cs["expectedRouteIds"]:
                expected_pairs.add((pid, k, rid))
        exp_merged = gt.get("expectedMergedApiExports") or []
        merged_checks += len(exp_merged)

        contract_path = contracts_dir / f"{pid}.json"
        if not contract_path.is_file():
            missing_contracts += 1
            mismatches.append({"pageId": pid, "issue": "MISSING_CONTRACT"})
            continue

        c = read_json(contract_path)

        # 4-layer permission & route kind verification
        perm_issues = check_four_layer_permissions(c, gt)
        if not perm_issues:
            perm_passed += 1
        else:
            mismatches.append({"pageId": pid, "issue": "FOUR_LAYER_PERMISSION_MISMATCH", "details": perm_issues})

        # Check upward-merged API exports (e.g. activityEditLive -> chamberActivityEdit)
        if exp_merged:
            merged_refs = {e.get("apiExportRef") for e in page_to_backend.get(pid, [])}
            for ref in exp_merged:
                if ref in merged_refs:
                    merged_passed += 1
                else:
                    mismatches.append({"pageId": pid, "issue": "MISSING_MERGED_API_EDGE", "apiExportRef": ref})

        pred_by_key = {}
        for call in c["apiCalls"]:
            k = call_key_from_contract(call)
            pred_by_key[k] = call
            st = call["backendMatch"]["status"]
            if st != "EXTERNAL":
                non_external_calls += 1
                if st in ("UNMATCHED_FRONTEND_ONLY", "UNRESOLVED_DYNAMIC_URL"):
                    unresolved_calls += 1
                    unresolved_breakdown[st] += 1
            else:
                unresolved_breakdown["EXTERNAL"] += 1
            for rid in call["backendMatch"]["routeIds"]:
                predicted_pairs.add((pid, k, rid))

        for cs in gt["expectedCallSites"]:
            k = call_key_from_gt(cs)
            if k in pred_by_key:
                matched_sites += 1
            else:
                mismatches.append({"pageId": pid, "issue": "MISSED_CALL_SITE", "callKey": list(k)})

    tp = len(expected_pairs & predicted_pairs)
    fp = len(predicted_pairs - expected_pairs)
    fn = len(expected_pairs - predicted_pairs)

    callsite_recall = (matched_sites / expected_sites) if expected_sites else (0.0 if missing_contracts else 1.0)
    route_precision = (tp / (tp + fp)) if (tp + fp) else (0.0 if (expected_pairs or missing_contracts) else 1.0)
    route_recall = (tp / (tp + fn)) if (tp + fn) else (0.0 if missing_contracts else 1.0)
    unresolved_rate = (unresolved_calls / non_external_calls) if non_external_calls else 0.0
    perm_acc = (perm_passed / perm_checks) if perm_checks else 0.0
    merged_recall = (merged_passed / merged_checks) if merged_checks else 1.0

    return {
        "pages": len(gt_pages),
        "missingContracts": missing_contracts,
        "fourLayerPermissionAccuracy": round(perm_acc, 4),
        "mergedApiEdgeRecall": round(merged_recall, 4),
        "callSiteRecall": round(callsite_recall, 4),
        "expectedCallSites": expected_sites,
        "matchedCallSites": matched_sites,
        "routeIdPrecision": round(route_precision, 4),
        "routeIdRecall": round(route_recall, 4),
        "routeIdTP": tp,
        "routeIdFP": fp,
        "routeIdFN": fn,
        "nonExternalCalls": non_external_calls,
        "unresolvedCalls": unresolved_calls,
        "unresolvedRate": round(unresolved_rate, 4),
        "unresolvedBreakdown": dict(sorted(unresolved_breakdown.items())),
        "mismatches": mismatches,
    }


def main():
    ap = argparse.ArgumentParser(description="Evaluate Phase 1 Golden-30 deterministic ground truth")
    ap.add_argument("--strict", action="store_true", help="Exit non-zero if any Phase 1 threshold or required contract is missed")
    ap.add_argument("--contracts-dir", type=Path, default=DEFAULT_CONTRACTS_DIR)
    ap.add_argument("--links-path", type=Path, default=DEFAULT_LINKS_PATH)
    ap.add_argument("--no-write-report", action="store_true", help="Skip overwriting out/reports/phase1-golden-eval.* (for tests)")
    args = ap.parse_args()

    gt_doc = read_json(GT_PATH)
    all_pages = gt_doc["pages"]
    pilot_pages = [p for p in all_pages if p["group"] == "pilot-20"]
    canary_pages = [p for p in all_pages if p["group"] == "canary-10"]
    page_to_backend = read_json(args.links_path)["pageToBackend"] if args.links_path.is_file() else {}

    report = {
        "schemaVersion": "frontend-phase1-golden-eval/0.2",
        "gtSchemaVersion": gt_doc["schemaVersion"],
        "thresholds": {
            "missingContractsMax": 0,
            "callSiteRecallMin": 0.95,
            "routeIdPrecisionMin": 0.98,
            "routeIdRecallMin": 0.90,
            "fourLayerPermissionAccuracyMin": 1.0,
            "mergedApiEdgeRecallMin": 1.0,
        },
        "pilot20": evaluate_group(pilot_pages, args.contracts_dir, page_to_backend),
        "canary10": evaluate_group(canary_pages, args.contracts_dir, page_to_backend),
        "combined30": evaluate_group(all_pages, args.contracts_dir, page_to_backend),
    }

    c = report["combined30"]
    passed = (
        c["missingContracts"] == 0
        and c["callSiteRecall"] >= 0.95
        and c["routeIdPrecision"] >= 0.98
        and c["routeIdRecall"] >= 0.90
        and c["fourLayerPermissionAccuracy"] == 1.0
        and c["mergedApiEdgeRecall"] == 1.0
    )
    report["passed"] = passed

    if not args.no_write_report:
        write_json(REPORTS_DIR / "phase1-golden-eval.json", report)
        md = [
            "# Phase 1 Golden-30 确定性对账三元组与四层权限评测报告",
            "",
            f"- **综合结论**：{'**PASS**' if passed else '**FAIL**'}",
            f"- **门禁门槛**：缺页 = 0 · Call-site Recall ≥ 95% · `routeId` Precision ≥ 98% · `routeId` Recall ≥ 90% · 四层权限 100% · 复用组件影响面召回 100%",
            "",
            "| 分组 | 页面数 | 缺页数 | 调用点召回率 | `routeId` 精确率 | `routeId` 召回率 | 未解析率 | 四层权限准确率 | 复用影响面召回 |",
            "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
        ]
        for label, key in [("Pilot-20 (`activitySet` + `user`)", "pilot20"), ("Canary-10 (跨域固定回归)", "canary10"), ("**Golden-30 合计**", "combined30")]:
            g = report[key]
            md.append(
                f"| {label} | {g['pages']} | {g['missingContracts']} | {g['callSiteRecall']*100:.2f}% ({g['matchedCallSites']}/{g['expectedCallSites']}) | "
                f"{g['routeIdPrecision']*100:.2f}% | {g['routeIdRecall']*100:.2f}% | "
                f"{g['unresolvedRate']*100:.2f}% ({g['unresolvedCalls']}/{g['nonExternalCalls']}) | "
                f"{g['fourLayerPermissionAccuracy']*100:.2f}% | {g['mergedApiEdgeRecall']*100:.2f}% |"
            )
        md.extend([
            "",
            "## 未解析调用归因明细（Golden-30 合计）",
            "",
            f"`{json.dumps(c['unresolvedBreakdown'], ensure_ascii=False)}`",
        ])
        (REPORTS_DIR / "phase1-golden-eval.md").write_text("\n".join(md) + "\n", encoding="utf-8")

    print(json.dumps({
        "passed": passed,
        "pilot20": {k: report["pilot20"][k] for k in ("missingContracts", "callSiteRecall", "routeIdPrecision", "routeIdRecall", "unresolvedRate", "fourLayerPermissionAccuracy", "mergedApiEdgeRecall")},
        "canary10": {k: report["canary10"][k] for k in ("missingContracts", "callSiteRecall", "routeIdPrecision", "routeIdRecall", "unresolvedRate", "fourLayerPermissionAccuracy", "mergedApiEdgeRecall")},
        "combined30": {k: c[k] for k in ("missingContracts", "callSiteRecall", "routeIdPrecision", "routeIdRecall", "unresolvedRate", "fourLayerPermissionAccuracy", "mergedApiEdgeRecall", "unresolvedBreakdown")},
    }, ensure_ascii=False, indent=2))

    if args.strict and not passed:
        sys.exit(1)


if __name__ == "__main__":
    main()
