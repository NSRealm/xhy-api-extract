"""Phase 2: Evaluate Golden-30 behavior narratives against l2-assertions.json (all 30/30 Golden pages).

Enforces:
  1. Assertion page set matches locked deterministic-gt.json 30/30 (>= 2 assertions per page)
  2. Zero missing Golden-30 narratives
  3. Comparison-operator & forbidden-condition checks (precision / 0 contradictions)
  4. Intra-lifecycle and intra-flow step ordering checks (step_sequence)
"""
import argparse
from collections import Counter
import json
from pathlib import Path
import re
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
GT_PATH = FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json"
L2_PATH = FRONTEND_ROOT / "benchmark" / "golden-30" / "l2-assertions.json"
NARRATIVES_DIR = FRONTEND_ROOT / "out" / "pages" / "narratives"
REPORTS_DIR = FRONTEND_ROOT / "out" / "reports"


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def write_json(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")


def eval_assertion(assertion: dict, narr_dir: Path) -> tuple[bool, bool, str]:
    """Return (passed, is_contradiction, reason)."""
    pid = assertion["pageId"]
    np = narr_dir / f"{pid}.json"
    if not np.is_file():
        return False, False, f"MISSING_NARRATIVE:{pid}"
    n = read_json(np)
    chk = assertion["check"]
    kind = chk["kind"]

    if kind == "call_in_section":
        cid = chk["callId"]
        sec = chk["section"]
        kws = chk.get("textKeywordsAny") or []
        req_cond_re = chk.get("requiredConditionRegex")
        forb_cond_re = chk.get("forbiddenConditionRegex")

        def collect_matching_steps():
            matches = []
            if sec in ("lifecycleInit", "any"):
                for s in n.get("lifecycleInit", []):
                    if cid in s.get("coveredCallIds", []):
                        matches.append(("", s))
            if sec in ("userFlows", "any"):
                for f in n.get("userFlows", []):
                    ftxt = f.get("name", "") + " " + f.get("trigger", {}).get("uiLabel", "") + " " + f.get("trigger", {}).get("eventOrHandler", "") + " " + " ".join(f.get("preconditions", []))
                    for s in f.get("steps", []):
                        if cid in s.get("coveredCallIds", []):
                            matches.append((ftxt, s))
            return matches

        matches = collect_matching_steps()
        if not matches:
            return False, False, f"callId {cid} not matched in section={sec}"

        if forb_cond_re:
            for ftxt, s in matches:
                cblob = ftxt + " " + s.get("condition", "") + " " + s.get("action", "")
                if re.search(forb_cond_re, cblob, re.I):
                    return False, True, f"CONDITION_CONTRADICTION: matched forbiddenConditionRegex '{forb_cond_re}'"

        for ftxt, s in matches:
            blob = ftxt + " " + s.get("action", "") + " " + s.get("condition", "") + " " + s.get("outcome", "")
            kw_ok = (not kws) or any(k.lower() in blob.lower() for k in kws)
            cond_ok = (not req_cond_re) or bool(re.search(req_cond_re, blob, re.I))
            if kw_ok and cond_ok:
                return True, False, "OK"

        if req_cond_re:
            return False, False, f"callId {cid} found but missing requiredConditionRegex '{req_cond_re}'"
        return False, False, f"callId {cid} found but missing keywords {kws}"

    if kind == "user_flow_guard":
        t_kws = chk.get("triggerKeywordsAny") or []
        c_kws = chk.get("conditionKeywordsAny") or []
        tgt_kws = chk.get("targetKeywordsAny") or []
        req_cond_re = chk.get("requiredConditionRegex")
        forb_cond_re = chk.get("forbiddenConditionRegex")

        matched_trigger_flows = []
        for f in n.get("userFlows", []):
            trig_blob = f.get("name", "") + " " + f.get("trigger", {}).get("uiLabel", "") + " " + f.get("trigger", {}).get("eventOrHandler", "")
            if any(k.lower() in trig_blob.lower() for k in t_kws):
                matched_trigger_flows.append(f)

        if not matched_trigger_flows:
            return False, False, f"no userFlow matched trigger={t_kws}"

        for f in matched_trigger_flows:
            cond_blob = " ".join(f.get("preconditions", [])) + " " + " ".join(s.get("condition", "") + " " + s.get("action", "") for s in f.get("steps", []))
            if forb_cond_re and re.search(forb_cond_re, cond_blob, re.I):
                return False, True, f"CONDITION_CONTRADICTION: matched forbiddenConditionRegex '{forb_cond_re}'"

        for f in matched_trigger_flows:
            cond_blob = " ".join(f.get("preconditions", [])) + " " + " ".join(s.get("condition", "") + " " + s.get("action", "") for s in f.get("steps", []))
            tgt_blob = " ".join(" ".join(s.get("targets", [])) + " " + s.get("action", "") + " " + s.get("outcome", "") for s in f.get("steps", []))
            cond_ok = (not c_kws) or any(k.lower() in cond_blob.lower() for k in c_kws)
            re_ok = (not req_cond_re) or bool(re.search(req_cond_re, cond_blob, re.I))
            tgt_ok = (not tgt_kws) or any(k.lower() in tgt_blob.lower() for k in tgt_kws)
            if cond_ok and re_ok and tgt_ok:
                return True, False, "OK"

        return False, False, f"userFlow trigger matched {t_kws} but failed condition/regex/target check"

    if kind == "step_sequence":
        sec = chk["section"]  # lifecycleInit | userFlows
        before_cid = chk.get("beforeCallId")
        after_cid = chk.get("afterCallId")
        before_kw = chk.get("beforeKeyword")
        after_kw = chk.get("afterKeyword")

        def step_matches(s, cid, kw):
            if cid and cid in s.get("coveredCallIds", []):
                return True
            if kw:
                blob = s.get("action", "") + " " + " ".join(s.get("targets", [])) + " " + s.get("outcome", "")
                if kw.lower() in blob.lower():
                    return True
            return False

        containers = []
        if sec == "lifecycleInit":
            containers.append(n.get("lifecycleInit", []))
        elif sec == "userFlows":
            flow_kws = chk.get("flowKeywordsAny") or []
            for f in n.get("userFlows", []):
                fblob = f.get("flowId", "") + " " + f.get("name", "") + " " + f.get("trigger", {}).get("uiLabel", "")
                if (not flow_kws) or any(k.lower() in fblob.lower() for k in flow_kws):
                    containers.append(f.get("steps", []))
        elif sec == "cross_init_before_flow":
            init_ok = any(step_matches(s, before_cid, before_kw) for s in n.get("lifecycleInit", []))
            flow_ok = any(step_matches(s, after_cid, after_kw) for f in n.get("userFlows", []) for s in f.get("steps", []))
            return (True, False, "OK") if (init_ok and flow_ok) else (False, False, f"cross_init_before_flow failed init_ok={init_ok} flow_ok={flow_ok}")

        found_reversed = False
        for steps in containers:
            b_orders = [s["order"] for s in steps if step_matches(s, before_cid, before_kw)]
            a_orders = [s["order"] for s in steps if step_matches(s, after_cid, after_kw)]
            if b_orders and a_orders:
                if min(b_orders) < max(a_orders):
                    return True, False, "OK"
                if min(b_orders) > min(a_orders):
                    found_reversed = True
        if found_reversed:
            return False, True, f"ORDER_CONTRADICTION: before({before_cid or before_kw}) appeared AFTER after({after_cid or after_kw})"
        return False, False, f"step_sequence not matched in {sec}: before={before_cid or before_kw} -> after={after_cid or after_kw}"

    if kind == "permission_rule":
        layer = chk["layer"]
        arr = n.get("entryAndVisibility", {}).get(layer, [])
        blob = " ".join(arr) if isinstance(arr, list) else str(arr or "")
        req_any = chk.get("requiredKeywordsAny") or []
        req_re = chk.get("requiredRegex")
        forb_any = chk.get("forbiddenKeywordsAny") or []
        forb_re = chk.get("forbiddenRegex")
        if forb_any and any(k.lower() in blob.lower() for k in forb_any):
            return False, True, f"PERMISSION_CONTRADICTION: layer {layer} matched forbidden {forb_any}"
        if forb_re and re.search(forb_re, blob, re.I):
            return False, True, f"PERMISSION_CONTRADICTION: layer {layer} matched forbiddenRegex '{forb_re}'"
        if req_any and not any(k.lower() in blob.lower() for k in req_any):
            return False, False, f"layer {layer} missing any of {req_any}"
        if req_re and not re.search(req_re, blob, re.I):
            return False, False, f"layer {layer} missing requiredRegex '{req_re}'"
        return True, False, "OK"

    if kind == "side_effect_or_target":
        kw = chk["targetKeyword"].lower()
        blob = " ".join(
            [se.get("target", "") + " " + se.get("detail", "") for se in n.get("sideEffects", [])]
            + [" ".join(s.get("targets", [])) for s in n.get("lifecycleInit", [])]
            + [" ".join(s.get("targets", [])) for f in n.get("userFlows", []) for s in f.get("steps", [])]
        ).lower()
        return (True, False, "OK") if kw in blob else (False, False, f"targetKeyword '{kw}' not found in targets/sideEffects")

    if kind == "uncertainty_present":
        uk = chk["uncertaintyKind"]
        hit = any(u.get("kind") == uk for u in n.get("uncertainties", []))
        return (True, False, "OK") if hit else (False, False, f"uncertainty kind '{uk}' missing")

    return False, False, f"UNKNOWN_CHECK_KIND:{kind}"


def eval_four_layer_permissions(gt_page: dict, narr_dir: Path) -> dict:
    """Evaluate 4-layer permission narrative accuracy against locked Golden-30 deterministic-gt.json."""
    pid = gt_page["pageId"]
    np = narr_dir / f"{pid}.json"
    if not np.is_file():
        return {
            "pageId": pid,
            "passed": False,
            "passedLayers": 0,
            "totalLayers": 4,
            "menuHiddenAsUrlBlock": False,
            "failures": [f"MISSING_NARRATIVE:{pid}"],
        }
    n = read_json(np)
    ev = n.get("entryAndVisibility") or {}
    ep = gt_page["expectedPermissions"]
    failures: list[str] = []
    menu_hidden_as_url_block = False

    # Layer 1: menuVisibility
    mv = ep["menuVisibility"]
    mv_rules = ev.get("menuVisibilityRules") or []
    mv_blob = " ".join(mv_rules)
    mv_ok = True
    if not mv_rules:
        mv_ok = False
        failures.append("L1_MENU_VISIBILITY: menuVisibilityRules is empty")
    else:
        if mv.get("hasHardcodedHiddenOverride"):
            if not any(k in mv_blob for k in ("hidden", "隐藏", "permission.js", "硬编码")):
                mv_ok = False
                failures.append("L1_MENU_VISIBILITY: missing hardcoded hidden override fact")
        elif mv.get("controlledByBackendMenuPath"):
            if not any(k in mv_blob for k in ("res.path", "后端", "菜单", "hidden", "隐藏")):
                mv_ok = False
                failures.append("L1_MENU_VISIBILITY: missing backend res.path menu visibility fact")
            if "固定隐藏" in mv_blob and gt_page.get("routeKind") != "redirect":
                mv_ok = False
                failures.append("L1_MENU_VISIBILITY: falsely claims 固定隐藏 for res.path-recomputed asyncRouterMap route")
            if re.search(r"(?:不受|不依赖)\s*后端[^。；\n]{0,10}`?res\.path`?", mv_blob):
                mv_ok = False
                failures.append("L1_MENU_VISIBILITY: falsely denies backend res.path menu control")
        else:
            if not any(k in mv_blob for k in ("constantRouterMap", "静态", "不进", "不在", "隐藏", "hidden", "不受", "菜单")):
                mv_ok = False
                failures.append("L1_MENU_VISIBILITY: missing constantRouterMap menu visibility fact")
            if re.search(r"(?<!不)(?<!非)(?:受|由)\s*后端[^。；\n]{0,8}`?res\.path`?\s*(?:匹配|裁剪)?控制", mv_blob):
                mv_ok = False
                failures.append("L1_MENU_VISIBILITY: constantRouterMap route falsely claimed controlled by backend res.path")

    # Layer 2: routeAccessGuard
    rg = ep["routeAccessGuard"]
    rg_rules = ev.get("routeAccessRules") or []
    rg_blob = " ".join(rg_rules)
    rg_ok = True
    if not rg_rules:
        rg_ok = False
        failures.append("L2_ROUTE_ACCESS: routeAccessRules is empty")
    else:
        if rg["isWhiteList"]:
            if not any(k in rg_blob.lower() for k in ("whitelist", "白名单", "免登录")):
                rg_ok = False
                failures.append("L2_ROUTE_ACCESS: whitelist route missing whiteList/免登录 statement")
            if re.search(r"(?<!不)(?<!无需)(?<!免)(?:必须登录|需已登录|未登录跳转)", rg_blob):
                rg_ok = False
                failures.append("L2_ROUTE_ACCESS: whitelist route falsely claims login required")
        elif rg["requiresLogin"]:
            if re.search(r"(?<!不在\s)(?<!不在)(?<!非)(?<!不是)(?<!不属)(?<!不属于)(?:命中\s*`?whiteList`?|属于\s*`?whiteList`?|免登录(?:直接)?(?:放行|访问)|无需登录|不需要登录|允许未登录(?:直接)?访问)", rg_blob, re.I):
                rg_ok = False
                failures.append("L2_ROUTE_ACCESS: auth-protected route falsely claims login-free/whitelist access")
            elif not re.search(r"(?<!免)(?<!无需)(?<!不需要)(?:登录|login)", rg_blob, re.I):
                rg_ok = False
                failures.append("L2_ROUTE_ACCESS: auth-protected route missing login requirement")

        if (not rg["blocksDirectUrlByBackendMenu"]) and rg["adminPermGuardLevel"] is None:
            comb_perm = rg_blob + " " + mv_blob
            if re.search(r"(?<!不按 )(?<!不按)(?<!不)(?<!并未)(?<!不会)(?:res\.path\s*拦截\s*URL|菜单权限拦截\s*URL\s*直达|禁止\s*URL\s*直达)", comb_perm):
                rg_ok = False
                menu_hidden_as_url_block = True
                failures.append("L2_ROUTE_ACCESS: menu hidden falsely claimed as URL direct-access block")

        if rg["adminPermGuardLevel"] is not None:
            lvl = str(rg["adminPermGuardLevel"])
            if not (any(k in rg_blob for k in ("adminPerm", "级别", "超管")) and (lvl in rg_blob or "adminPerm" in rg_blob)):
                rg_ok = False
                failures.append(f"L2_ROUTE_ACCESS: missing adminPerm level {lvl} guard")
            if re.search(r"(?:所有管理员无限制|无需管理员级别|任意管理员可直达)", rg_blob):
                rg_ok = False
                failures.append("L2_ROUTE_ACCESS: adminPerm route falsely claimed unrestricted")

    # Layer 3: uiElementGuards
    ui_rules = ev.get("uiElementRules") or []
    ui_blob = " ".join(ui_rules)
    req_guards = (ep.get("uiElementGuards") or {}).get("requiredGuards") or []
    ui_ok = True
    for g in req_guards:
        expr_sub = g.get("exprSubstring") or ""
        if expr_sub and expr_sub not in ui_blob:
            ui_ok = False
            failures.append(f"L3_UI_GUARD: missing required uiElementGuard expr '{expr_sub}'")

    # Layer 4: backendAuthRef (negation-aware!)
    ba = ep["backendAuthRef"]
    ba_sum = ev.get("backendAuthSummary")
    ba_text = ba_sum.strip() if isinstance(ba_sum, str) else ""
    ba_ok = True
    if ba["expectMatchedRoutes"]:
        if len(ba_text) < 8:
            ba_ok = False
            failures.append("L4_BACKEND_AUTH: backendAuthSummary is empty for route with matched backend APIs")
        elif re.search(r"^(?:无直接后端接口调用|无后端接口|无接口调用)", ba_text):
            ba_ok = False
            failures.append("L4_BACKEND_AUTH: backendAuthSummary claims no backend calls despite matched routes")
        else:
            req_levels = ba.get("requiredAuthLevels") or []
            needs_token = any("TokenAuthenticationManager" in lv or "AuthenticationFilter" in lv for lv in req_levels)
            needs_allow = any(lv == "allowlist" for lv in req_levels)
            if needs_token:
                if not needs_allow:
                    # Pure Token-protected routes: forbid any anonymous / no-token / allowlist claim
                    if re.search(
                        r"(?:无需|不需要|不需|免|不校验|不验证|跳过)\s*(?:任何)?(?:Bearer\s*)?(?:Token|令牌|登录态|身份|鉴权|认证)"
                        r"|(?:无需|不需要|不需|不校验|不验证|跳过)\s*(?:任何)?(?:接口)?(?:鉴权|认证|校验)"
                        r"|(?:允许|支持)?匿名(?:访问|调用)"
                        r"|(?:全部|所有|均)?(?:免鉴权|无鉴权|免登录放行)"
                        r"|(?<!非)(?<!不属)(?<!不含)(?<!不在)(?:allowlist|白名单(?:放行|访问))",
                        ba_text,
                        re.I,
                    ):
                        ba_ok = False
                        failures.append("L4_BACKEND_AUTH: Token-protected route falsely claims anonymous/no-token/allowlist access")
                else:
                    # Mixed allowlist + Token routes: forbid claiming ALL interfaces are anonymous / no-token
                    if re.search(
                        r"(?:所有|全部|均)(?:接口|路由)?[^。；\n]{0,16}(?:允许匿名|无需\s*(?:Bearer\s*)?(?:Token|令牌|鉴权)|不需要\s*(?:Bearer\s*)?(?:Token|令牌|鉴权)|免鉴权|无鉴权|全部为\s*`?allowlist`?)",
                        ba_text,
                        re.I,
                    ):
                        ba_ok = False
                        failures.append("L4_BACKEND_AUTH: mixed auth route falsely claims all APIs are anonymous/no-token")

                if ba_ok and not re.search(
                    r"(?<!无需\s)(?<!无需)(?<!不需要\s)(?<!不需要)(?<!免)(?<!不需)(?:AuthenticationFilter|TokenAuthenticationManager|Bearer\s*Token|Token\s*鉴权|令牌鉴权|登录态\s*(?:Token)?\s*鉴权|鉴权保护|校验\s*Bearer\s*Token)",
                    ba_text,
                    re.I,
                ):
                    ba_ok = False
                    failures.append("L4_BACKEND_AUTH: missing affirmative Token/Spring Security auth summary")

            if needs_allow:
                if (not needs_token) and re.search(
                    r"(?:所有|全部|均)(?:接口|路由)?[^。；\n]{0,16}(?:必须|需|要求|受)[^。；\n]{0,16}(?:Token|Bearer|AuthenticationFilter|TokenAuthenticationManager)(?:鉴权|校验|保护)",
                    ba_text,
                    re.I,
                ):
                    ba_ok = False
                    failures.append("L4_BACKEND_AUTH: allowlist-only route falsely claims Token auth required")
                if ba_ok and not re.search(r"(?<!非)(?<!不在)(?:allowlist|白名单|免鉴权|免用户登录态|匿名|公开)", ba_text, re.I):
                    ba_ok = False
                    failures.append("L4_BACKEND_AUTH: missing allowlist auth summary")
    else:
        if ba_text and not any(k in ba_text for k in ("无", "不直接", "0", "委托", "共享组件", "重定向")):
            ba_ok = False
            failures.append("L4_BACKEND_AUTH: unexpected backendAuthSummary on route without direct backend matches")

    passed_layers = sum(1 for ok in (mv_ok, rg_ok, ui_ok, ba_ok) if ok)
    return {
        "pageId": pid,
        "passed": len(failures) == 0,
        "passedLayers": passed_layers,
        "totalLayers": 4,
        "menuHiddenAsUrlBlock": menu_hidden_as_url_block,
        "failures": failures,
    }


def summarize_permissions(gt_pages: list[dict], narr_dir: Path) -> dict:
    results = [eval_four_layer_permissions(p, narr_dir) for p in gt_pages]
    total_layers = sum(r["totalLayers"] for r in results)
    passed_layers = sum(r["passedLayers"] for r in results)
    passed_pages = sum(1 for r in results if r["passed"])
    menu_url_conflicts = sum(1 for r in results if r["menuHiddenAsUrlBlock"])
    failures = [
        {"pageId": r["pageId"], "failures": r["failures"]}
        for r in results
        if not r["passed"]
    ]
    return {
        "pages": len(results),
        "passedPages": passed_pages,
        "failedPages": len(results) - passed_pages,
        "passedLayers": passed_layers,
        "totalLayers": total_layers,
        "pageAccuracy": round(passed_pages / len(results), 4) if results else 0.0,
        "layerAccuracy": round(passed_layers / total_layers, 4) if total_layers else 0.0,
        "menuHiddenAsUrlBlockCount": menu_url_conflicts,
        "failures": failures,
    }


def main():
    ap = argparse.ArgumentParser(description="Evaluate Phase 2 Golden-30 L2 assertions across ALL 30 locked Golden pages")
    ap.add_argument("--narratives-dir", type=Path, default=NARRATIVES_DIR)
    ap.add_argument("--strict", action="store_true")
    ap.add_argument("--no-write-report", action="store_true")
    args = ap.parse_args()

    gt_doc = read_json(GT_PATH)
    gt_page_ids = {p["pageId"] for p in gt_doc["pages"]}

    doc = read_json(L2_PATH)
    assertions = doc["assertions"]

    # Coverage audit against locked Golden-30 page set!
    counts_by_page = Counter(a["pageId"] for a in assertions)
    uncovered_golden_pages = sorted(gt_page_ids - set(counts_by_page.keys()))
    under_covered_golden_pages = sorted(pid for pid in gt_page_ids if counts_by_page[pid] < 2)
    extra_non_golden_pages = sorted(set(counts_by_page.keys()) - gt_page_ids)
    missing_narratives = sorted(pid for pid in gt_page_ids if not (args.narratives_dir / f"{pid}.json").is_file())

    def summarize(items):
        passed = 0
        contradictions = 0
        failed_details = []
        for a in items:
            ok, is_contra, msg = eval_assertion(a, args.narratives_dir)
            if ok:
                passed += 1
            else:
                if is_contra:
                    contradictions += 1
                failed_details.append({"assertionId": a["assertionId"], "pageId": a["pageId"], "contradiction": is_contra, "reason": msg})
        total = len(items)
        precision = (passed / (passed + contradictions)) if (passed + contradictions) else 0.0
        recall = (passed / total) if total else 0.0
        return {
            "total": total,
            "passed": passed,
            "failed": total - passed,
            "contradictions": contradictions,
            "precision": round(precision, 4),
            "recall": round(recall, 4),
            "failures": failed_details,
        }

    pilot_res = summarize([a for a in assertions if a["group"] == "pilot-20"])
    canary_res = summarize([a for a in assertions if a["group"] == "canary-10"])
    comb_res = summarize(assertions)

    pilot_perm = summarize_permissions([p for p in gt_doc["pages"] if p["group"] == "pilot-20"], args.narratives_dir)
    canary_perm = summarize_permissions([p for p in gt_doc["pages"] if p["group"] == "canary-10"], args.narratives_dir)
    comb_perm = summarize_permissions(gt_doc["pages"], args.narratives_dir)

    overall_pass = (
        len(uncovered_golden_pages) == 0
        and len(under_covered_golden_pages) == 0
        and len(extra_non_golden_pages) == 0
        and len(missing_narratives) == 0
        and comb_res["contradictions"] == 0
        and comb_res["precision"] >= 0.98
        and comb_res["recall"] >= 0.85
        and comb_perm["pageAccuracy"] >= 0.95
        and comb_perm["layerAccuracy"] >= 0.95
        and comb_perm["menuHiddenAsUrlBlockCount"] == 0
    )

    report = {
        "schemaVersion": "frontend-phase2-l2-eval/0.3",
        "passed": overall_pass,
        "thresholds": {
            "precisionMin": 0.98,
            "recallMin": 0.85,
            "maxContradictions": 0,
            "minAssertionsPerGoldenPage": 2,
            "fourLayerPermissionAccuracyMin": 0.95,
            "maxMenuHiddenAsUrlBlock": 0,
        },
        "goldenPageCoverage": {
            "expectedPages": len(gt_page_ids),
            "coveredPages": len(gt_page_ids) - len(uncovered_golden_pages),
            "uncoveredGoldenPages": uncovered_golden_pages,
            "underCoveredGoldenPages": under_covered_golden_pages,
            "extraNonGoldenPages": extra_non_golden_pages,
            "missingNarratives": missing_narratives,
        },
        "fourLayerPermissions": {
            "pilot20": pilot_perm,
            "canary10": canary_perm,
            "combined30": comb_perm,
        },
        "pilot20": pilot_res,
        "canary10": canary_res,
        "combined30": comb_res,
    }

    if not args.no_write_report:
        write_json(REPORTS_DIR / "phase2-l2-eval.json", report)

    print(json.dumps({
        "passed": overall_pass,
        "goldenPageCoverage": {
            "coveredPages": report["goldenPageCoverage"]["coveredPages"],
            "expectedPages": report["goldenPageCoverage"]["expectedPages"],
            "missingNarratives": len(missing_narratives),
            "underCovered": len(under_covered_golden_pages),
        },
        "fourLayerPermissions": {
            "pilot20": {k: pilot_perm[k] for k in ("passedPages", "pages", "pageAccuracy", "layerAccuracy", "menuHiddenAsUrlBlockCount")},
            "canary10": {k: canary_perm[k] for k in ("passedPages", "pages", "pageAccuracy", "layerAccuracy", "menuHiddenAsUrlBlockCount")},
            "combined30": {k: comb_perm[k] for k in ("passedPages", "pages", "pageAccuracy", "layerAccuracy", "menuHiddenAsUrlBlockCount", "failures")},
        },
        "pilot20": {k: pilot_res[k] for k in ("passed", "total", "precision", "recall", "contradictions")},
        "canary10": {k: canary_res[k] for k in ("passed", "total", "precision", "recall", "contradictions")},
        "combined30": {k: comb_res[k] for k in ("passed", "total", "precision", "recall", "contradictions", "failures")},
    }, ensure_ascii=False, indent=2))

    if args.strict and not overall_pass:
        sys.exit(1)


if __name__ == "__main__":
    main()
