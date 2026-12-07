"""Phase 2: Strict 6-gate verifier for frontend page behavior narratives (03-frontend-behavior-narrative.schema.json).

Hard gates enforced (any failure blocks merge under --strict):
  1. Draft 2020-12 offline jschon schema validation
  2. Source file & line-range existence check for every evidence span in console-main/console
  3. Per-callId strict coverage: ALL resolved calls MUST appear in lifecycleInit/userFlows coveredCallIds;
     ONLY calls bound to exemptible diagnostics (SLICE_TRUNCATED / UNRESOLVED_DYNAMIC_URL / PARSE_PARTIAL)
     may be exempted via matching uncertainties[].refId + kind (kind='other' NEVER exempts any callId!)
  4. Outbound navigation, non-candidate shared component coverage, and redirect deterministic_auto check
  5. Mandatory structured uncertainties[].refId linkage for SLICE_TRUNCATED / UNRESOLVED_DYNAMIC_URL /
     DYNAMIC_URL_PARTIAL / UNTRACEABLE_RESPONSE_TRANSFORM diagnostics
  6. Sequential step order (1..N) and 4-layer permission hard-conflict checks
"""
import argparse
import json
from pathlib import Path
import re
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
WORKSPACE_ROOT = FRONTEND_ROOT.parent
CONSOLE_ROOT = WORKSPACE_ROOT / "console-main" / "console"
DOCS_DIR = FRONTEND_ROOT / "docs"
OUT_DIR = FRONTEND_ROOT / "out"
CONTRACTS_DIR = OUT_DIR / "pages" / "contracts"
NARRATIVES_DIR = OUT_DIR / "pages" / "narratives"
BUNDLES_DIR = OUT_DIR / "llm-bundles" / "pages"
ROUTER_IR_PATH = OUT_DIR / "ir" / "router.json"
GT_PATH = FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json"

sys.path.insert(0, str(FRONTEND_ROOT / "scripts"))
from schema_validator import offline_validator, read_json  # noqa: E402

EVIDENCE_RE = re.compile(r"^([^#]+)#L(\d+)(?:-L?(\d+))?$")

# Only these diagnostics may exempt an uncovered callId (NEVER kind="other"!)
EXEMPTIBLE_CALL_DIAGS = {
    "SLICE_TRUNCATED": "slice_truncated",
    "UNRESOLVED_DYNAMIC_URL": "unresolved_dynamic_url",
    "PARSE_PARTIAL": "parse_partial",
}

# Diagnostics that MUST be declared in narrative.uncertainties with matching refId
MANDATORY_UNCERTAINTY_DIAGS = {
    "SLICE_TRUNCATED": "slice_truncated",
    "UNRESOLVED_DYNAMIC_URL": "unresolved_dynamic_url",
    "DYNAMIC_URL_PARTIAL": "dynamic_url_partial",
    "UNTRACEABLE_RESPONSE_TRANSFORM": "untraceable_response_transform",
}


class LineCountCache:
    def __init__(self, root: Path):
        self.root = root
        self._cache: dict[str, int | None] = {}

    def get_total_lines(self, rel_file: str) -> int | None:
        if rel_file not in self._cache:
            p = self.root / rel_file
            if not p.is_file():
                self._cache[rel_file] = None
            else:
                self._cache[rel_file] = len(p.read_text(encoding="utf-8", errors="replace").splitlines())
        return self._cache[rel_file]


def collect_all_evidence(obj, out: list[str]) -> None:
    if isinstance(obj, dict):
        for k, v in obj.items():
            if k == "evidence" and isinstance(v, list):
                for item in v:
                    if isinstance(item, str):
                        out.append(item)
            else:
                collect_all_evidence(v, out)
    elif isinstance(obj, list):
        for item in obj:
            collect_all_evidence(item, out)


def verify_single_narrative(
    page_id: str,
    narrative: dict,
    contract: dict,
    bundle: dict | None,
    schema_validator,
    line_cache: LineCountCache,
) -> dict:
    errors: list[str] = []
    condition_conflicts: list[str] = []

    # Gate 1: Draft 2020-12 schema validation
    sres = schema_validator(narrative)
    if not sres.valid:
        errors.append(f"SCHEMA_INVALID: {sres.output('basic')}")
        return {
            "pageId": page_id,
            "passed": False,
            "errors": errors,
            "conditionConflicts": condition_conflicts,
            "stepCoveredCount": 0,
            "exemptedCount": 0,
            "exemptedCallIds": [],
            "missingCallIds": [c["callId"] for c in contract.get("apiCalls", [])],
        }

    if narrative["pageId"] != page_id:
        errors.append(f"PAGE_ID_MISMATCH: narrative.pageId={narrative['pageId']} != {page_id}")
    if narrative["routeKind"] != contract["route"]["routeKind"]:
        errors.append(f"ROUTE_KIND_MISMATCH: narrative={narrative['routeKind']} != contract={contract['route']['routeKind']}")

    # Gate 2: Source file & line-range existence for EVERY evidence span
    ev_spans: list[str] = []
    collect_all_evidence(narrative, ev_spans)
    for span in ev_spans:
        m = EVIDENCE_RE.match(span)
        if not m:
            errors.append(f"INVALID_EVIDENCE_SYNTAX: {span}")
            continue
        rel_file, start_s, end_s = m.group(1), int(m.group(2)), int(m.group(3) or m.group(2))
        total = line_cache.get_total_lines(rel_file)
        if total is None:
            errors.append(f"EVIDENCE_FILE_NOT_FOUND: {span}")
        elif start_s < 1 or start_s > end_s or end_s > total:
            errors.append(f"EVIDENCE_LINE_OUT_OF_RANGE: {span} (file has {total} lines)")

    # Combine diagnostics from contract and bundle (for SLICE_TRUNCATED!)
    all_diags = list(contract.get("diagnostics") or [])
    seen_diag_ids = {d["diagnosticId"] for d in all_diags}
    if bundle:
        for d in bundle.get("diagnostics") or []:
            if d["diagnosticId"] not in seen_diag_ids:
                all_diags.append(d)
                seen_diag_ids.add(d["diagnosticId"])

    # Gate 3: Strict per-callId coverage & bounded diagnostic-only exemption
    valid_call_ids = {c["callId"] for c in contract.get("apiCalls") or []}
    step_covered: set[str] = set()
    for step in narrative["lifecycleInit"]:
        step_covered.update(step["coveredCallIds"])
    for flow in narrative["userFlows"]:
        for step in flow["steps"]:
            step_covered.update(step["coveredCallIds"])

    fabricated = sorted(step_covered - valid_call_ids)
    if fabricated:
        errors.append(f"FABRICATED_CALL_IDS: {fabricated}")

    # Build eligible callId -> required uncertainty kind map
    # ONLY diagnostics explicitly bound to a specific relatedCallId may exempt THAT callId!
    # Page-level SLICE_TRUNCATED (relatedCallId=None) MUST be declared via Gate 5, NEVER grants blanket call exemption!
    eligible_exemptions: dict[str, set[str]] = {}
    for d in all_diags:
        if d["code"] in EXEMPTIBLE_CALL_DIAGS and d.get("relatedCallId"):
            eligible_exemptions.setdefault(d["relatedCallId"], set()).add(EXEMPTIBLE_CALL_DIAGS[d["code"]])

    exempted_call_ids: set[str] = set()
    for u in narrative["uncertainties"]:
        ref_id = u.get("refId")
        u_kind = u.get("kind")
        # kind='other' NEVER exempts any callId!
        if ref_id in valid_call_ids and u_kind != "other":
            allowed_kinds = eligible_exemptions.get(ref_id, set())
            if u_kind in allowed_kinds:
                exempted_call_ids.add(ref_id)

    missing_call_ids = sorted(valid_call_ids - step_covered - exempted_call_ids)
    if missing_call_ids:
        errors.append(f"MISSING_CALL_IDS: {missing_call_ids}")

    # Gate 4: Outbound navigation, non-candidate shared component coverage, and redirect rule
    if contract["route"]["routeKind"] == "redirect":
        if narrative["generationMode"] != "deterministic_auto":
            errors.append("REDIRECT_MUST_BE_DETERMINISTIC_AUTO")
        redir_target = contract["route"]["redirectTarget"]
        narr_blob = json.dumps(narrative, ensure_ascii=False)
        if redir_target and redir_target not in narr_blob:
            errors.append(f"REDIRECT_TARGET_MISSING: {redir_target}")

    all_targets: set[str] = set()
    for s in narrative["lifecycleInit"]:
        all_targets.update(s["targets"])
    for f in narrative["userFlows"]:
        for s in f["steps"]:
            all_targets.update(s["targets"])
    for se in narrative["sideEffects"]:
        all_targets.add(se["target"])
    targets_text = " ".join(all_targets) + " " + narrative["summary"]

    for ref in contract["componentClosure"]["sharedComponentsReferenced"]:
        # Candidate (registered_only) components are optional; confirmed/conditional MUST be mentioned
        if ref["impactCertainty"] == "candidate":
            continue
        cid = ref["componentId"]
        tag = ref["tagName"]
        if cid not in targets_text and tag not in targets_text:
            errors.append(f"MISSING_SHARED_COMPONENT_REF: {cid} ({tag})")

    for gd in contract["componentClosure"]["globalDrawersInvoked"]:
        cid = gd["componentId"]
        if cid not in targets_text and gd["drawerType"] not in targets_text:
            errors.append(f"MISSING_GLOBAL_DRAWER_REF: {cid} ({gd['drawerType']})")

    action_and_se_text = " ".join(
        [s.get("action", "") + " " + " ".join(s.get("targets", [])) + " " + s.get("outcome", "") for s in narrative["lifecycleInit"]]
        + [
            f.get("name", "") + " " + f.get("trigger", {}).get("uiLabel", "") + " " + f.get("trigger", {}).get("eventOrHandler", "")
            + " " + " ".join(s.get("action", "") + " " + " ".join(s.get("targets", [])) + " " + s.get("outcome", "") for s in f["steps"])
            for f in narrative["userFlows"]
        ]
        + [se.get("target", "") + " " + se.get("detail", "") for se in narrative["sideEffects"]]
    )

    for nav in contract["outboundNavigations"]:
        tgt_pid = nav.get("targetPageId")
        tgt_raw = nav.get("targetRaw")
        method = nav.get("method")
        if tgt_pid and tgt_pid not in targets_text and (not tgt_raw or tgt_raw not in targets_text):
            errors.append(f"MISSING_OUTBOUND_NAVIGATION: {tgt_pid} ({tgt_raw})")
        elif not tgt_pid and method == "go":
            tgt_s = str(tgt_raw or "")
            trig_m = nav.get("triggerMethod") or ""
            edge_text = " ".join(
                ec.get("condition", "") + " " + ec.get("result", "")
                for ec in narrative.get("edgeCasesAndErrors", [])
            )
            documented_dead = bool(
                trig_m
                and trig_m in edge_text
                and any(k in edge_text for k in ("不可达", "未绑定", "死代码", "无入口", "无按钮"))
            )
            covered_go = (
                documented_dead
                or (tgt_s and f"go({tgt_s})" in action_and_se_text)
                or (tgt_s and tgt_s in all_targets)
                or ("router.go" in action_and_se_text)
                or (tgt_s == "-1" and any(k in action_and_se_text for k in ("返回", "回退", "上一页")))
            )
            if not covered_go:
                errors.append(f"MISSING_OUTBOUND_NAVIGATION: go({tgt_raw}) (trigger={trig_m})")

    # Gate 5: Mandatory structured uncertainties[].refId linkage for key diagnostics
    uncert_pairs = {(u.get("refId"), u.get("kind")) for u in narrative["uncertainties"]}
    for d in all_diags:
        code = d["code"]
        if code not in MANDATORY_UNCERTAINTY_DIAGS:
            continue
        req_kind = MANDATORY_UNCERTAINTY_DIAGS[code]
        did = d["diagnosticId"]
        rcid = d.get("relatedCallId")
        matched = (did, req_kind) in uncert_pairs or (rcid is not None and (rcid, req_kind) in uncert_pairs)
        if not matched:
            errors.append(f"MISSING_DIAGNOSTIC_UNCERTAINTY: {did} (code={code}, relatedCallId={rcid})")

    # Gate 6: Sequential step order & 4-layer permission hard-conflict checks
    if narrative["lifecycleInit"]:
        orders = [s["order"] for s in narrative["lifecycleInit"]]
        if orders != list(range(1, len(orders) + 1)):
            errors.append(f"NON_SEQUENTIAL_LIFECYCLE_ORDER: {orders}")
    for flow in narrative["userFlows"]:
        orders = [s["order"] for s in flow["steps"]]
        if orders != list(range(1, len(orders) + 1)):
            errors.append(f"NON_SEQUENTIAL_FLOW_ORDER ({flow['flowId']}): {orders}")

    rg = contract["visibilityAndPermissions"]["routeAccessGuard"]
    route_rules_text = " ".join(narrative["entryAndVisibility"]["routeAccessRules"])
    menu_rules_text = " ".join(narrative["entryAndVisibility"]["menuVisibilityRules"])

    if rg["isWhiteList"] and re.search(r"(?<!不)(?<!无需)(?<!免)(?:必须登录|需已登录|未登录跳转)", route_rules_text):
        condition_conflicts.append("CONFLICT_WHITELIST_CLAIMS_LOGIN_REQUIRED")
    if (not rg["blocksDirectUrlByBackendMenu"]) and rg["adminPermGuardLevel"] is None:
        combined_perm_text = route_rules_text + " " + menu_rules_text
        if re.search(r"(?<!不按 )(?<!不按)(?<!不)(?<!并未)(?<!不会)(?:res\.path\s*拦截\s*URL|菜单权限拦截\s*URL\s*直达|禁止\s*URL\s*直达)", combined_perm_text):
            condition_conflicts.append("CONFLICT_MENU_HIDDEN_CLAIMED_AS_URL_BLOCK")
    if rg["adminPermGuardLevel"] is not None:
        if re.search(r"(?:所有管理员无限制|无需管理员级别|任意管理员可直达)", route_rules_text):
            condition_conflicts.append("CONFLICT_ADMIN_PERM_CLAIMED_UNRESTRICTED")

    errors.extend(condition_conflicts)

    return {
        "pageId": page_id,
        "passed": len(errors) == 0,
        "errors": errors,
        "conditionConflicts": condition_conflicts,
        "stepCoveredCount": len(step_covered & valid_call_ids),
        "exemptedCount": len(exempted_call_ids),
        "exemptedCallIds": sorted(exempted_call_ids),
        "missingCallIds": missing_call_ids,
    }


def resolve_target_page_ids(
    scope: str | None,
    shard_path: Path | None,
    router_ir_path: Path = ROUTER_IR_PATH,
) -> list[str]:
    if shard_path is not None:
        shard = read_json(shard_path)
        return list(shard["pageIds"])
    # Derive expected route universe independently from router IR + locked Golden-30 GT,
    # NEVER from existing files in contracts/ (so missing contract+narrative pairs cannot shrink scope!)
    router_ir = read_json(router_ir_path)
    routes = router_ir["routes"]
    if scope == "all":
        return sorted(r["pageId"] for r in routes)
    gt = read_json(GT_PATH)
    golden_ids = {p["pageId"] for p in gt["pages"]}
    if scope == "golden30":
        return sorted(golden_ids)
    if scope == "phase2":
        canary_ids = {p["pageId"] for p in gt["pages"] if p["group"] == "canary-10"}
        return sorted(
            r["pageId"]
            for r in routes
            if r["menuDomain"] in ("activitySet", "user") or r["pageId"] in canary_ids
        )
    return sorted(r["pageId"] for r in routes)


def main():
    ap = argparse.ArgumentParser(description="Strict 6-gate verifier for frontend page behavior narratives")
    ap.add_argument("--scope", choices=["all", "phase2", "golden30"], default="phase2")
    ap.add_argument("--shard", type=Path, default=None, help="Verify exact pageIds from a shard manifest JSON")
    ap.add_argument("--exact-shard", action="store_true", help="Fail if extra narrative files exist outside shard")
    ap.add_argument("--staging", type=Path, default=None, help="Read narratives from a staging directory instead of out/pages/narratives")
    ap.add_argument("--contracts-dir", type=Path, default=CONTRACTS_DIR, help="Directory containing page contract JSONs")
    ap.add_argument("--router-ir", type=Path, default=ROUTER_IR_PATH, help="Path to router.json IR defining the expected route universe")
    ap.add_argument("--strict", action="store_true")
    ap.add_argument("--quiet", action="store_true")
    ap.add_argument("--report", type=Path, default=None)
    args = ap.parse_args()

    narr_dir = args.staging or NARRATIVES_DIR
    contracts_dir = args.contracts_dir
    target_pids = resolve_target_page_ids(args.scope, args.shard, args.router_ir)
    target_set = set(target_pids)

    line_cache = LineCountCache(CONSOLE_ROOT)
    results = []
    missing_files = []
    missing_contracts = []
    extra_files = []

    if args.exact_shard and narr_dir.is_dir():
        for p in sorted(narr_dir.glob("*.json")):
            if p.stem not in target_set:
                extra_files.append(p.stem)

    with offline_validator() as compile_schema:
        v_narr = compile_schema(read_json(DOCS_DIR / "03-frontend-behavior-narrative.schema.json"))

        for pid in target_pids:
            cp = contracts_dir / f"{pid}.json"
            contract_exists = cp.is_file()
            if not contract_exists:
                missing_contracts.append(pid)

            np = narr_dir / f"{pid}.json"
            # When verifying a staging dir (without --exact-shard), ONLY deterministic_auto narratives may fall back to live dir!
            # LLM narratives in a shard MUST exist in staging — never silently borrow live LLM files!
            if not np.is_file() and args.staging is not None and not args.exact_shard:
                live_np = NARRATIVES_DIR / f"{pid}.json"
                if live_np.is_file():
                    try:
                        if read_json(live_np).get("generationMode") == "deterministic_auto":
                            np = live_np
                    except Exception:
                        pass
            if not np.is_file():
                missing_files.append(pid)
                continue
            if not contract_exists:
                continue
            contract = read_json(cp)
            bp = BUNDLES_DIR / f"{pid}.json"
            bundle = read_json(bp) if bp.is_file() else None
            narrative = read_json(np)
            res = verify_single_narrative(pid, narrative, contract, bundle, v_narr, line_cache)
            results.append(res)

    passed_cnt = sum(1 for r in results if r["passed"])
    failed_list = [r for r in results if not r["passed"]]
    conflict_cnt = sum(len(r["conditionConflicts"]) for r in results)
    total_step_covered = sum(r["stepCoveredCount"] for r in results)
    total_exempted = sum(r["exemptedCount"] for r in results)

    summary = {
        "expected": len(target_pids),
        "checked": len(results),
        "passed": passed_cnt,
        "failed": len(failed_list),
        "missing": len(missing_files),
        "missingContracts": len(missing_contracts),
        "extra": len(extra_files),
        "conditionConflicts": conflict_cnt,
        "totalStepCoveredCalls": total_step_covered,
        "totalExemptedCalls": total_exempted,
        "missingPageIds": missing_files[:30],
        "missingContractPageIds": missing_contracts[:30],
        "extraPageIds": extra_files[:30],
        "failures": failed_list[:30],
    }

    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")

    if not args.quiet:
        print(json.dumps(summary, ensure_ascii=False, indent=2))
    else:
        print(
            f"expected={summary['expected']} checked={summary['checked']} passed={summary['passed']} failed={summary['failed']} "
            f"missing={summary['missing']} missing_contracts={summary['missingContracts']} extra={summary['extra']} "
            f"condition_conflicts={summary['conditionConflicts']} step_covered={total_step_covered} exempted={total_exempted}"
        )

    if args.strict and (
        summary["failed"] > 0
        or summary["missing"] > 0
        or summary["missingContracts"] > 0
        or summary["extra"] > 0
        or summary["conditionConflicts"] > 0
    ):
        sys.exit(1)


if __name__ == "__main__":
    main()
