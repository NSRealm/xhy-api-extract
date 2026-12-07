"""Phase 3: Standalone UTF-8 semantic auditor for staged or live page behavior narratives.

Replaces inline PowerShell 5.1 piping (which corrupts UTF-8 Chinese regexes under GBK code pages)
and performs clause- & route-aware semantic checks:
  1. MENU_FIXED_HIDDEN (ERROR): asyncRouterMap route with backend res.path control falsely claimed 固定隐藏.
  2. LOGIN_INVERTED (ERROR): non-whitelist login-required route falsely claiming login-free / whitelist access
     (clause-aware: explicitly contrasting a sibling whitelisted path such as /subFormList on /form/subFormList
     is ALLOWED and does NOT trigger a false positive).
  3. EMPTY_BACKEND_AUTH / BACKEND_AUTH_INVERTED / UNEXPECTED_BACKEND_AUTH (ERROR): negation-aware Layer 4 checks.
  4. MISSING_REQUIRED_USER_FLOW (ERROR): explicitly interactive 0-API pages (column__pluginList,
     constant__memberDashboardNew) leaving userFlows empty.
  5. ZERO_FLOWS_WITH_UI_TRIGGERS (WARNING): any other page with template UI triggers yet userFlows == [].
"""
import argparse
import json
from pathlib import Path
import re
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
OUT_DIR = FRONTEND_ROOT / "out"
CONTRACTS_DIR = OUT_DIR / "pages" / "contracts"
NARRATIVES_DIR = OUT_DIR / "pages" / "narratives"

KNOWN_WHITELIST_PATHS = (
    "/subFormList",
    "/printf",
    "/certAutoForNode",
    "/member-view-iframe",
    "/audit-user-iframe",
)

# 0-API pages verified in source to contain real interactive UI flows that MUST NOT be left as userFlows: []
REQUIRED_INTERACTIVE_ZERO_API_PAGES = {
    "column__pluginList": ("goPlugin", "场馆信息", "openWin"),
    "constant__memberDashboardNew": ("fullToggle", "screenfull", "全屏"),
}

LOGIN_FREE_CLAIM_RE = re.compile(
    r"(?<!不在\s)(?<!不在)(?<!非)(?<!不是)(?<!不属)(?<!不属于)"
    r"(?:命中\s*`?whiteList`?|属于\s*`?whiteList`?|(?:可|支持|允许|直接)?免登录(?!白名单|结论|规则)|无需登录|不需要登录|允许未登录(?:直接)?访问)",
    re.I,
)

PURE_TOKEN_INVERTED_RE = re.compile(
    r"(?:无需|不需要|不需|免|不校验|不验证|跳过)\s*(?:任何)?(?:Bearer\s*)?(?:Token|令牌|登录态|身份|鉴权|认证)"
    r"|(?:无需|不需要|不需|不校验|不验证|跳过)\s*(?:任何)?(?:接口)?(?:鉴权|认证|校验)"
    r"|(?:允许|支持)?匿名(?:访问|调用)"
    r"|(?:全部|所有|均)?(?:免鉴权|无鉴权|免登录放行)"
    r"|(?<!非)(?<!不属)(?<!不含)(?<!不在)(?:allowlist|白名单(?:放行|访问))",
    re.I,
)

MIXED_ALL_ANON_RE = re.compile(
    r"(?:所有|全部|均)(?:接口|路由)?[^。；\n]{0,16}(?:允许匿名|无需\s*(?:Bearer\s*)?(?:Token|令牌|鉴权)|不需要\s*(?:Bearer\s*)?(?:Token|令牌|鉴权)|免鉴权|无鉴权|全部为\s*`?allowlist`?)",
    re.I,
)

ALLOWLIST_ALL_TOKEN_RE = re.compile(
    r"(?:所有|全部|均)(?:接口|路由)?[^。；\n]{0,16}(?:必须|需|要求|受)[^。；\n]{0,16}(?:Token|Bearer|AuthenticationFilter|TokenAuthenticationManager)(?:鉴权|校验|保护)",
    re.I,
)


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def _clause_claims_current_route_login_free(clause: str, current_full_path: str) -> bool:
    """Return True if a sentence/clause claims the CURRENT route is login-free or whitelisted.

    If a sub-clause explicitly attributes login-free/whitelist status ONLY to a DIFFERENT known whitelist path
    (e.g., on /form/subFormList: '同名路由 /subFormList 属于白名单，无需登录'), return False.
    """
    if not LOGIN_FREE_CLAIM_RE.search(clause):
        return False

    # Check comma- and contrastive-conjunction-level sub-clauses so both
    # "本页须登录，白名单 /subFormList 无需登录" and "/form/subFormList 必须登录而 /subFormList 无需登录"
    # are evaluated on the specific sub-clause containing the login-free phrase.
    sub_clauses = [
        s.strip()
        for s in re.split(r"[，,]|(?:但是|不过|相反|而(?!且)|但(?!是))", clause)
        if s.strip()
    ]
    for idx, sub in enumerate(sub_clauses):
        if not LOGIN_FREE_CLAIM_RE.search(sub):
            continue
        # Look at this sub-clause plus immediately preceding sub-clause (for subject like "白名单 /subFormList，无需登录")
        window = (sub_clauses[idx - 1] + "，" + sub) if idx > 0 else sub
        # Strip current_full_path first so /subFormList doesn't falsely match inside /form/subFormList
        stripped_sub = sub.replace(current_full_path, "") if current_full_path else sub
        stripped_win = window.replace(current_full_path, "") if current_full_path else window

        # Does the sub-clause explicitly bind current route or "本页/当前页/均/都" to login-free?
        mentions_self_in_sub = bool(
            (current_full_path and current_full_path in sub)
            or any(tok in sub for tok in ("本页", "本路由", "当前页", "当前路由", "均", "都", "同样"))
        )
        mentions_self_conjunction_in_win = bool(
            current_full_path
            and current_full_path in window
            and any(tok in window for tok in ("均", "都", "同样", "以及", "与", "和"))
            and not any(neg in window for neg in ("须登录", "需登录", "必须登录", "登录态", "不在", "非白名单"))
        )
        if mentions_self_in_sub or mentions_self_conjunction_in_win:
            return True

        # Otherwise, if this sub-clause (or its subject in the previous sub-clause) refers to a DIFFERENT
        # known whitelist path (e.g. /subFormList), treat it as a valid contrast rather than an inversion.
        other_wl = any(
            (wp != current_full_path) and (wp in stripped_sub or wp in stripped_win)
            for wp in KNOWN_WHITELIST_PATHS
        )
        if not other_wl:
            return True

    return False


def audit_single_narrative(contract: dict, narrative: dict) -> tuple[list[dict], list[dict]]:
    """Return (errors, warnings) for one page narrative."""
    pid = contract["pageId"]
    errors: list[dict] = []
    warnings: list[dict] = []

    ev = narrative.get("entryAndVisibility") or {}
    mv = contract["visibilityAndPermissions"]["menuVisibility"]
    rg = contract["visibilityAndPermissions"]["routeAccessGuard"]
    ba = contract["visibilityAndPermissions"]["backendAuthRef"]
    full_path = contract["route"]["fullPath"]
    route_kind = contract["route"]["routeKind"]

    mv_blob = " ".join(ev.get("menuVisibilityRules") or [])
    rg_rules = ev.get("routeAccessRules") or []
    ba_text = (ev.get("backendAuthSummary") or "").strip()

    # 1. Menu visibility: asyncRouterMap with res.path control cannot be claimed 固定隐藏
    if mv.get("controlledByBackendMenuPath") and not mv.get("hardcodedHiddenOverrides") and route_kind != "redirect":
        if "固定隐藏" in mv_blob:
            errors.append({"pageId": pid, "code": "MENU_FIXED_HIDDEN", "detail": "asyncRouterMap res.path-controlled route falsely claimed 固定隐藏"})

    # 2. Route access guard: clause- & route-aware login-inversion check
    if (not rg["isWhiteList"]) and rg["requiresLogin"]:
        for rule in rg_rules:
            for clause in re.split(r"[。；;\n]+", rule):
                clause = clause.strip()
                if clause and _clause_claims_current_route_login_free(clause, full_path):
                    errors.append({"pageId": pid, "code": "LOGIN_INVERTED", "detail": f"non-whitelist route falsely claims login-free/whitelist: {clause}"})
                    break

    # 3. Backend auth summary (negation-aware)
    if ba["matchedBackendRouteCount"] > 0:
        if len(ba_text) < 8:
            errors.append({"pageId": pid, "code": "EMPTY_BACKEND_AUTH", "detail": "backendAuthSummary is empty despite matched backend routes"})
        else:
            levels = ba.get("authLevelsObserved") or []
            needs_token = any("TokenAuthenticationManager" in lv or "AuthenticationFilter" in lv for lv in levels)
            needs_allow = any(lv == "allowlist" for lv in levels)
            if needs_token and not needs_allow and PURE_TOKEN_INVERTED_RE.search(ba_text):
                errors.append({"pageId": pid, "code": "BACKEND_AUTH_INVERTED", "detail": "Token-protected route falsely claims anonymous/no-token/allowlist"})
            elif needs_token and needs_allow and MIXED_ALL_ANON_RE.search(ba_text):
                errors.append({"pageId": pid, "code": "BACKEND_AUTH_INVERTED", "detail": "Mixed-auth route falsely claims all APIs are anonymous/no-token"})
            elif needs_allow and not needs_token and ALLOWLIST_ALL_TOKEN_RE.search(ba_text):
                errors.append({"pageId": pid, "code": "BACKEND_AUTH_INVERTED", "detail": "Allowlist-only route falsely claims all APIs require Token auth"})
    else:
        if ba_text and not any(k in ba_text for k in ("无", "不直接", "0", "委托", "共享组件", "重定向")):
            errors.append({"pageId": pid, "code": "UNEXPECTED_BACKEND_AUTH", "detail": f"Unexpected backendAuthSummary on 0-API route: {ba_text[:80]}"})

    # 4. Interactive 0-API / UI-trigger flow checks
    flows = narrative.get("userFlows") or []
    if pid in REQUIRED_INTERACTIVE_ZERO_API_PAGES:
        if not flows:
            errors.append({
                "pageId": pid,
                "code": "MISSING_REQUIRED_USER_FLOW",
                "detail": f"Interactive page {pid} MUST document its click flow ({REQUIRED_INTERACTIVE_ZERO_API_PAGES[pid]}), userFlows cannot be []",
            })
        else:
            flow_blob = json.dumps(flows, ensure_ascii=False)
            if not any(kw in flow_blob for kw in REQUIRED_INTERACTIVE_ZERO_API_PAGES[pid]):
                errors.append({
                    "pageId": pid,
                    "code": "MISSING_REQUIRED_USER_FLOW",
                    "detail": f"userFlows of {pid} missing expected interactive handler/label {REQUIRED_INTERACTIVE_ZERO_API_PAGES[pid]}",
                })
    else:
        triggers = (contract.get("uiSemantics") or {}).get("triggers") or []
        if triggers and not flows and route_kind == "page":
            warnings.append({
                "pageId": pid,
                "code": "ZERO_FLOWS_WITH_UI_TRIGGERS",
                "detail": f"Page has {len(triggers)} template UI trigger(s) but userFlows is [] — verify manually whether interactive",
            })

    return errors, warnings


def audit_directory(
    staging_dir: Path,
    shard_path: Path | None = None,
    contracts_dir: Path = CONTRACTS_DIR,
) -> dict:
    if shard_path is not None:
        pids = list(read_json(shard_path)["pageIds"])
    else:
        pids = sorted(p.stem for p in staging_dir.glob("*.json"))

    all_errors: list[dict] = []
    all_warnings: list[dict] = []
    missing_files: list[str] = []
    checked = 0

    for pid in pids:
        np = staging_dir / f"{pid}.json"
        cp = contracts_dir / f"{pid}.json"
        if not np.is_file():
            missing_files.append(pid)
            continue
        if not cp.is_file():
            all_errors.append({"pageId": pid, "code": "MISSING_CONTRACT", "detail": str(cp)})
            continue
        errs, warns = audit_single_narrative(read_json(cp), read_json(np))
        all_errors.extend(errs)
        all_warnings.extend(warns)
        checked += 1

    return {
        "checked": checked,
        "missing": len(missing_files),
        "errorCount": len(all_errors),
        "warningCount": len(all_warnings),
        "missingPageIds": missing_files,
        "errors": all_errors,
        "warnings": all_warnings,
    }


def main():
    ap = argparse.ArgumentParser(description="UTF-8 semantic auditor for Phase 3 staged/live narratives")
    ap.add_argument("--staging", type=Path, required=True, help="Directory of narrative JSONs to audit")
    ap.add_argument("--shard", type=Path, default=None, help="Optional shard JSON to scope audited pageIds")
    ap.add_argument("--contracts-dir", type=Path, default=CONTRACTS_DIR)
    ap.add_argument("--strict", action="store_true", help="Exit non-zero if any error or missing file is found")
    args = ap.parse_args()

    res = audit_directory(args.staging, shard_path=args.shard, contracts_dir=args.contracts_dir)
    print(json.dumps(res, ensure_ascii=False, indent=2))
    if args.strict and (res["errorCount"] > 0 or res["missing"] > 0):
        sys.exit(1)


if __name__ == "__main__":
    main()
