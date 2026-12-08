"""W4a: Assemble all 458 page contracts, 250 shared component cards, and deterministic auto narratives.

Strictly validates every single generated JSON against Draft 2020-12 Schemas using offline jschon.
"""
import json
import os
from pathlib import Path
import shutil
import sys
import time
import uuid

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
DOCS_DIR = FRONTEND_ROOT / "docs"
OUT_DIR = FRONTEND_ROOT / "out"
OUT_IR = OUT_DIR / "ir"

sys.path.insert(0, str(FRONTEND_ROOT / "scripts"))
from schema_validator import offline_validator, read_json  # noqa: E402


def write_json(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")


def referenced_shared_layout_stats(pg_or_contract: dict, shared_comps: dict) -> tuple[list, int, int]:
    """Return (active_shared_layouts, total_shared_api_calls, total_shared_triggers) for a layout route."""
    active = []
    apis = 0
    trigs = 0
    for ref in pg_or_contract["componentClosure"]["sharedComponentsReferenced"]:
        comp = shared_comps.get(ref["componentId"])
        if not comp:
            continue
        c_apis = len(comp.get("apiCalls") or [])
        c_trigs = len((comp.get("uiSemantics") or {}).get("triggers") or [])
        if c_apis > 0 or c_trigs > 0:
            active.append((ref["componentId"], comp["filePath"], c_apis, c_trigs))
            apis += c_apis
            trigs += c_trigs
    return active, apis, trigs


def compute_complexity(route_kind: str, pg: dict, shared_comps: dict) -> str:
    if route_kind == "redirect":
        return "TRIVIAL"
    api_cnt = len(pg["apiCalls"])
    folded_cnt = len(pg["componentClosure"]["foldedLocalSubComponents"])
    nav_cnt = len(pg["outboundNavigations"])
    shared_cnt = len(pg["componentClosure"]["sharedComponentsReferenced"])
    active_shared, shared_apis, shared_trigs = referenced_shared_layout_stats(pg, shared_comps)

    # Pure layout shell has zero direct logic AND zero business behavior in its shared layout component
    if route_kind == "layout":
        if api_cnt == 0 and folded_cnt == 0 and len(pg["uiSemantics"]["triggers"]) == 0 and shared_apis == 0 and shared_trigs == 0:
            return "TRIVIAL"
        if api_cnt >= 6 or folded_cnt >= 3 or nav_cnt >= 4:
            return "COMPLEX"
        return "BRANCHED"
    if api_cnt == 0 and nav_cnt == 0 and shared_cnt == 0:
        return "TRIVIAL"
    if api_cnt >= 6 or folded_cnt >= 3 or nav_cnt >= 4:
        return "COMPLEX"
    if api_cnt >= 2 or shared_cnt >= 1 or len(pg["inlineTemplateGuards"]) >= 2:
        return "BRANCHED"
    return "SIMPLE_CRUD"


def is_pure_container_layout(contract: dict, shared_comps: dict) -> bool:
    if contract["route"]["routeKind"] != "layout":
        return False
    _, shared_apis, shared_trigs = referenced_shared_layout_stats(contract, shared_comps)
    return (
        len(contract["apiCalls"]) == 0
        and len(contract["componentClosure"]["foldedLocalSubComponents"]) == 0
        and len(contract["uiSemantics"]["triggers"]) == 0
        and shared_apis == 0
        and shared_trigs == 0
    )


def is_shared_shell_layout(contract: dict, shared_comps: dict) -> bool:
    """Layout route with no own direct logic that delegates its UI/APIs to a shared layout card (e.g. Home.vue)."""
    if contract["route"]["routeKind"] != "layout":
        return False
    active_shared, _, _ = referenced_shared_layout_stats(contract, shared_comps)
    return (
        len(contract["apiCalls"]) == 0
        and len(contract["componentClosure"]["foldedLocalSubComponents"]) == 0
        and len(contract["uiSemantics"]["triggers"]) == 0
        and len(active_shared) > 0
    )


def copy_preserved_llm_narratives(existing_narr_dir: Path, stage_narr_dir: Path) -> int:
    """Copy non-auto LLM narratives into the staged directory before atomic directory swap."""
    if not existing_narr_dir.is_dir():
        return 0
    preserved = 0
    for existing in existing_narr_dir.glob("*.json"):
        try:
            doc = read_json(existing)
        except Exception:
            continue
        if doc.get("generationMode") != "deterministic_auto":
            # Existing LLM narrative wins over any staged auto shell of the same pageId
            shutil.copy2(existing, stage_narr_dir / existing.name)
            preserved += 1
    return preserved


def _rename_with_retry(src: Path, dst: Path, retries: int = 5, delay: float = 0.08) -> None:
    for attempt in range(retries):
        try:
            os.rename(src, dst)
            return
        except PermissionError:
            if attempt == retries - 1:
                raise
            time.sleep(delay)


def _apply_dir_in_place_transactional(stage_dir: Path, target_dir: Path, backup_dir: Path, on_before_file=None) -> None:
    """Windows-safe fallback when an external watcher locks directory rename: full pre-backup + full rollback on error."""
    target_dir.mkdir(parents=True, exist_ok=True)
    shutil.copytree(target_dir, backup_dir)
    staged_files = sorted(p for p in stage_dir.iterdir() if p.is_file())
    staged_names = {p.name for p in staged_files}
    try:
        for fidx, src in enumerate(staged_files):
            if on_before_file is not None:
                on_before_file(fidx, src, target_dir / src.name)
            tmp_dst = target_dir / f".{src.name}.tmp"
            shutil.copy2(src, tmp_dst)
            os.replace(tmp_dst, target_dir / src.name)
        for existing in list(target_dir.iterdir()):
            if existing.is_file() and existing.name not in staged_names and not existing.name.endswith(".tmp"):
                existing.unlink()
    except Exception:
        # Clean partial writes & restore every file from backup_dir so target_dir never mixes two batches!
        for p in list(target_dir.iterdir()):
            if p.is_file():
                p.unlink(missing_ok=True)
        for bfile in backup_dir.iterdir():
            if bfile.is_file():
                shutil.copy2(bfile, target_dir / bfile.name)
        raise


def atomic_swap_directories(swaps: list[tuple[Path, Path]], on_before_swap=None, on_before_file=None) -> None:
    """Atomically swap multiple (stage_dir, target_dir) pairs on the same filesystem with full rollback on error."""
    completed: list[tuple[str, Path, Path, Path | None]] = []  # (mode, stage, target, backup_or_none)
    token = f"{os.getpid()}_{uuid.uuid4().hex[:8]}"
    try:
        for idx, (stage_dir, target_dir) in enumerate(swaps):
            if on_before_swap is not None:
                on_before_swap(idx, stage_dir, target_dir)
            target_dir.parent.mkdir(parents=True, exist_ok=True)
            backup_dir = target_dir.parent / f".{target_dir.name}.bak.{token}"
            had_existing = target_dir.exists()
            used_inplace = False

            if had_existing and on_before_file is None:
                try:
                    _rename_with_retry(target_dir, backup_dir)
                    try:
                        _rename_with_retry(stage_dir, target_dir)
                    except Exception:
                        if backup_dir.exists() and not target_dir.exists():
                            _rename_with_retry(backup_dir, target_dir)
                        raise
                except PermissionError:
                    # External watcher holds a handle on target_dir -> fall back to pre-backup transactional publish
                    used_inplace = True
                    _apply_dir_in_place_transactional(stage_dir, target_dir, backup_dir)
            elif had_existing and on_before_file is not None:
                used_inplace = True
                _apply_dir_in_place_transactional(stage_dir, target_dir, backup_dir, on_before_file=on_before_file)
            else:
                backup_dir = None
                _rename_with_retry(stage_dir, target_dir)

            completed.append(("inplace" if used_inplace else "rename", stage_dir, target_dir, backup_dir))
    except Exception:
        # Roll back every previously completed swap in reverse order
        for mode, stage_dir, target_dir, backup_dir in reversed(completed):
            if mode == "rename":
                if target_dir.exists():
                    _rename_with_retry(target_dir, stage_dir)
                if backup_dir is not None and backup_dir.exists():
                    _rename_with_retry(backup_dir, target_dir)
            elif mode == "inplace" and backup_dir is not None and backup_dir.exists():
                for p in list(target_dir.iterdir()):
                    if p.is_file():
                        p.unlink(missing_ok=True)
                for bfile in backup_dir.iterdir():
                    if bfile.is_file():
                        shutil.copy2(bfile, target_dir / bfile.name)
        raise
    else:
        for _, _, _, backup_dir in completed:
            if backup_dir is not None and backup_dir.exists():
                shutil.rmtree(backup_dir, ignore_errors=True)


def compute_status(api_calls: list, diagnostics: list) -> str:
    if any(d["severity"] == "error" for d in diagnostics):
        return "PARSE_ERROR"
    if any(c["backendMatch"]["status"] == "UNRESOLVED_DYNAMIC_URL" for c in api_calls):
        return "PARTIAL"
    if any(c["backendMatch"]["status"] == "UNMATCHED_FRONTEND_ONLY" for c in api_calls):
        return "PARTIAL"
    return "RESOLVED"


def compute_crosscutting_rules(pg: dict) -> list:
    rules = ["FE-ROUTE-01"]
    if pg["apiCalls"]:
        rules.extend(["FE-HTTP-01", "FE-HTTP-02", "FE-HTTP-03", "FE-HTTP-04"])
        if any(c.get("unwrappedByResFn") for c in pg["apiCalls"]):
            rules.append("FE-HTTP-05")
        if any(c.get("cachedByDecorator") for c in pg["apiCalls"]):
            rules.append("FE-CACHE-01")
    if pg["componentClosure"]["globalDrawersInvoked"] or any(m["scope"] == "global_invoked" for m in pg["componentClosure"]["mixinsApplied"]):
        rules.append("FE-MIXIN-01")
    return rules


def build_page_contract(page_id: str, pg: dict, source_snapshot: dict, perm_facts: dict, shared_comps: dict) -> dict:
    r = pg["route"]
    route_kind = r["routeKind"]

    # Partition guards cleanly by category
    product_gates = []
    branch_gates = []
    feature_flags = []
    inline_guards = []
    for g in pg["inlineTemplateGuards"]:
        expr = g["expression"]
        if "productLevel" in expr or "productId" in expr:
            product_gates.append(g)
        elif "branchId" in expr or "haveBranch" in expr or "$independentBranch" in expr:
            branch_gates.append(g)
        elif "$hasOverseas" in expr or "$memberTypeExist" in expr:
            feature_flags.append(g)
        else:
            inline_guards.append(g)
    for sf in pg["scriptFeatureFlags"]:
        expr = sf["expression"]
        if "branchId" in expr or "$independentBranch" in expr:
            branch_gates.append(sf)
        elif "productLevel" in expr:
            product_gates.append(sf)
        else:
            feature_flags.append(sf)

    hardcoded_hidden_overrides = []
    if r.get("hardcodedHiddenByPermissionJs"):
        hardcoded_hidden_overrides.append({
            "expression": f"hiddenPaths.includes('{r['rawPath']}') -> child.meta.hidden = true",
            "scope": "menu_visibility",
            "evidence": [perm_facts.get("activityHardcodedHiddenEvidence") or "src/permission.js#L105-L111"],
        })

    is_async = r["routerMapKind"] == "asyncRouterMap"
    controlled_by_backend_menu = is_async and r["adminPermLevel"] is None
    requires_login = (not r["isWhiteList"]) and (r["fullPath"] != "/login")

    route_guard_ev = ["src/permission.js#L158-L178"]
    if r["isWhiteList"] and perm_facts.get("whiteListEvidence"):
        route_guard_ev.append(perm_facts["whiteListEvidence"])
    menu_vis_ev = list(r["evidence"])
    if is_async:
        menu_vis_ev.append("src/permission.js#L31-L53")

    return {
        "contractVersion": "frontend-page-contract/0.1",
        "pageId": page_id,
        "menuDomain": r["menuDomain"],
        "sourceSnapshot": source_snapshot,
        "route": {
            "routeKind": route_kind,
            "routerMapKind": r["routerMapKind"],
            "fullPath": r["fullPath"],
            "routeName": r["routeName"],
            "menuTrail": r["menuTrail"],
            "componentFile": r["componentFile"],
            "redirectTarget": r["redirectTarget"],
            "hiddenInMenu": r["hiddenInMenu"],
            "keepAlive": r["keepAlive"],
            "isWhiteList": r["isWhiteList"],
            "isIframeEntry": r["isIframeEntry"],
            "queryParamsRead": pg["queryParamsRead"],
            "routeParamsRead": pg["routeParamsRead"],
            "meta": r["meta"],
            "evidence": r["evidence"],
        },
        "visibilityAndPermissions": {
            "menuVisibility": {
                "controlledByBackendMenuPath": controlled_by_backend_menu,
                "backendMenuPath": r["fullPath"] if controlled_by_backend_menu else None,
                "adminPermLevel": r["adminPermLevel"],
                "staticHidden": bool(r["meta"].get("hidden", False)),
                "hardcodedHiddenOverrides": hardcoded_hidden_overrides,
                "evidence": list(dict.fromkeys(menu_vis_ev)),
            },
            "routeAccessGuard": {
                "requiresLogin": requires_login,
                "isWhiteList": r["isWhiteList"],
                "blocksDirectUrlByBackendMenu": False,
                "adminPermGuardLevel": r["inheritedAdminPermLevel"],
                "physicalRoutePruningGates": [],
                "evidence": list(dict.fromkeys(route_guard_ev)),
            },
            "uiElementGuards": {
                "productLevelGates": product_gates,
                "branchGates": branch_gates,
                "featureFlags": feature_flags,
                "inlineTemplateGuards": inline_guards,
            },
            "backendAuthRef": pg["backendAuthRef"],
        },
        "componentClosure": pg["componentClosure"],
        "apiCalls": pg["apiCalls"],
        "stateAndStorage": pg["stateAndStorage"],
        "outboundNavigations": pg["outboundNavigations"],
        "uiSemantics": {
            "triggers": pg["uiSemantics"]["triggers"],
            "formValidationRules": pg["uiSemantics"]["formValidationRules"],
            "inlineEnums": pg["uiSemantics"]["inlineEnums"],
            "externalCapabilities": pg["uiSemantics"]["externalCapabilities"],
        },
        "crosscuttingRuleIds": compute_crosscutting_rules(pg),
        "complexity": compute_complexity(route_kind, pg, shared_comps),
        "status": compute_status(pg["apiCalls"], pg["diagnostics"]),
        "diagnostics": pg["diagnostics"],
        "evidence": r["evidence"],
    }


def build_auto_narrative(contract: dict, shared_comps: dict) -> dict:
    r = contract["route"]
    pid = contract["pageId"]
    kind = r["routeKind"]
    ev = r["evidence"]
    menu_str = " > ".join(r["menuTrail"]) if r["menuTrail"] else r["fullPath"]
    active_shared, shared_apis, shared_trigs = referenced_shared_layout_stats(contract, shared_comps)

    if kind == "redirect":
        target = r["redirectTarget"]
        summary = f"纯重定向路由 `{r['fullPath']}`（所属域 `{contract['menuDomain']}`），访问后由 Vue Router 自动重定向至 `{target}`，无独立页面组件与用户交互。"
        lifecycle = [{
            "order": 1,
            "hook": "route_redirect",
            "condition": "无条件",
            "action": f"触发路由重定向至 {target}",
            "targets": [target],
            "coveredCallIds": [],
            "outcome": f"浏览器导航到 {target}",
            "evidence": ev,
        }]
        side_effects = [{
            "kind": "route_navigation",
            "target": target,
            "detail": f"Vue Router 声明式重定向（{r['fullPath']} -> {target}）",
            "evidence": ev,
        }]
    else:
        target = r["redirectTarget"]
        lifecycle = []
        side_effects = []
        if active_shared:
            comp_desc = "、".join(f"`{cid}`（`{fp}`，含 {a} 处接口调用与 {t} 个触发器）" for cid, fp, a, t in active_shared)
            summary = (
                f"共享业务布局路由 `{r['fullPath']}`（菜单分组「{menu_str}」），挂载共享布局组件 {comp_desc} 承载全局导航、身份切换与子路由渲染；具体布局交互与接口行为见对应共享组件契约卡"
                + (f"，直接访问父路径时默认重定向至 `{target}`。" if target else "。")
            )
            order_no = 1
            for cid, fp, a, t in active_shared:
                lifecycle.append({
                    "order": order_no,
                    "hook": "mounted",
                    "condition": "无条件",
                    "action": f"挂载共享布局组件 {cid}（{fp}，含 {a} 处接口调用与 {t} 个交互触发器）",
                    "targets": [cid],
                    "coveredCallIds": [],
                    "outcome": "渲染后台公共导航壳层与业务布局能力（详见共享组件契约卡）",
                    "evidence": ev,
                })
                order_no += 1
                side_effects.append({
                    "kind": "shared_component_open",
                    "target": cid,
                    "detail": f"复用共享业务布局组件 {fp}（{a} 处接口调用 / {t} 个触发器）",
                    "evidence": ev,
                })
            if target:
                lifecycle.append({
                    "order": order_no,
                    "hook": "route_redirect",
                    "condition": "直接访问父级路径时",
                    "action": f"默认重定向至子路由 {target}",
                    "targets": [target],
                    "coveredCallIds": [],
                    "outcome": f"进入默认子路由 {target}",
                    "evidence": ev,
                })
                side_effects.append({
                    "kind": "route_navigation",
                    "target": target,
                    "detail": f"父布局默认重定向至 {target}",
                    "evidence": ev,
                })
        else:
            summary = (
                f"布局容器路由 `{r['fullPath']}`（菜单分组「{menu_str}」），挂载布局组件 `{r['componentFile']}` 承载子路由渲染"
                + (f"，默认重定向至 `{target}`。" if target else "。")
            )
            if target:
                lifecycle.append({
                    "order": 1,
                    "hook": "route_redirect",
                    "condition": "直接访问父级路径时",
                    "action": f"默认重定向至子路由 {target}",
                    "targets": [target],
                    "coveredCallIds": [],
                    "outcome": f"进入默认子路由 {target}",
                    "evidence": ev,
                })
                side_effects.append({
                    "kind": "route_navigation",
                    "target": target,
                    "detail": f"父布局默认重定向至 {target}",
                    "evidence": ev,
                })

    menu_rules = []
    if contract["visibilityAndPermissions"]["menuVisibility"]["staticHidden"]:
        menu_rules.append("meta.hidden=true，默认不在左侧菜单栏展示")
    if contract["visibilityAndPermissions"]["menuVisibility"]["controlledByBackendMenuPath"]:
        menu_rules.append(f"左侧菜单显隐受后端 res.path 中 `{r['fullPath']}` 控制（仅影响菜单可见性，不拦截 URL 直达）")

    route_rules = []
    if contract["visibilityAndPermissions"]["routeAccessGuard"]["isWhiteList"]:
        route_rules.append("命中 permission.js whiteList，免登录直接放行")
    elif contract["visibilityAndPermissions"]["routeAccessGuard"]["requiresLogin"]:
        route_rules.append("需已登录（存在 shId、adminId 与 Authorization），否则跳转 /login")
    if contract["visibilityAndPermissions"]["routeAccessGuard"]["adminPermGuardLevel"] is not None:
        lvl = contract["visibilityAndPermissions"]["routeAccessGuard"]["adminPermGuardLevel"]
        route_rules.append(f"beforeEach 强制校验管理员级别 >= {lvl}，不足则重定向 /dashboard/home")

    return {
        "narrativeVersion": "frontend-behavior-narrative/0.1",
        "pageId": pid,
        "routeKind": kind,
        "generationMode": "deterministic_auto",
        "summary": summary,
        "entryAndVisibility": {
            "accessPath": f"路由 `{r['fullPath']}`（{menu_str}）" + (f" → 重定向至 `{r['redirectTarget']}`" if r["redirectTarget"] else ""),
            "queryAndParams": [],
            "menuVisibilityRules": menu_rules,
            "routeAccessRules": route_rules,
            "uiElementRules": [],
            "backendAuthSummary": None,
            "evidence": ev,
        },
        "lifecycleInit": lifecycle,
        "userFlows": [],
        "sideEffects": side_effects,
        "edgeCasesAndErrors": [],
        "uncertainties": [],
    }


def build_shared_component_contract(comp: dict, preserved_summary: str | None = None) -> dict:
    return {
        "contractVersion": "frontend-component-contract/0.1",
        "componentId": comp["componentId"],
        "filePath": comp["filePath"],
        "kind": comp["kind"],
        "registrationScope": comp["registrationScope"],
        "publicInterface": comp["publicInterface"],
        "referencedByPages": comp["referencedByPages"],
        "apiCalls": comp["apiCalls"],
        "stateAndStorage": comp["stateAndStorage"],
        "outboundNavigations": comp["outboundNavigations"],
        "uiSemantics": comp["uiSemantics"],
        "behaviorSummary": preserved_summary,
        "status": compute_status(comp["apiCalls"], comp["diagnostics"]),
        "diagnostics": comp["diagnostics"],
        "evidence": comp["evidence"],
    }


def load_existing_component_summaries(existing_comps_dir: Path) -> dict[str, str]:
    """Preserve non-null verified behaviorSummary strings across deterministic contract rebuilds."""
    out: dict[str, str] = {}
    if not existing_comps_dir.is_dir():
        return out
    for p in existing_comps_dir.glob("*.json"):
        try:
            doc = read_json(p)
        except Exception:
            continue
        cid = doc.get("componentId")
        bs = doc.get("behaviorSummary")
        if cid and isinstance(bs, str) and bs.strip():
            out[cid] = bs
    return out


def main():
    reconciled = read_json(OUT_IR / "reconciled.json")
    source_snapshot = reconciled["sourceSnapshot"]
    perm_facts = reconciled["permissionFacts"]
    shared_comps = reconciled["sharedComponents"]

    pages_contracts_dir = OUT_DIR / "pages" / "contracts"
    pages_narratives_dir = OUT_DIR / "pages" / "narratives"
    components_dir = OUT_DIR / "components"

    # Stage on the SAME filesystem as live output dirs so os.replace directory swaps are atomic!
    token = f"{os.getpid()}_{uuid.uuid4().hex[:8]}"
    stage_pages = OUT_DIR / "pages" / f".contracts.stage.{token}"
    stage_narrs = OUT_DIR / "pages" / f".narratives.stage.{token}"
    stage_comps = OUT_DIR / f".components.stage.{token}"
    for d in (stage_pages, stage_narrs, stage_comps):
        d.mkdir(parents=True, exist_ok=True)

    try:
        with offline_validator() as compile_schema:
            v_page = compile_schema(read_json(DOCS_DIR / "01-frontend-page-contract.schema.json"))
            v_comp = compile_schema(read_json(DOCS_DIR / "02-frontend-shared-component-contract.schema.json"))
            v_narr = compile_schema(read_json(DOCS_DIR / "03-frontend-behavior-narrative.schema.json"))

            page_count = 0
            auto_narr_count = 0
            shared_shell_layout_count = 0
            complexity_counts = {}
            for page_id, pg in sorted(reconciled["pages"].items()):
                contract = build_page_contract(page_id, pg, source_snapshot, perm_facts, shared_comps)
                res = v_page(contract)
                if not res.valid:
                    raise ValueError(f"Page contract schema validation failed for {page_id}: {res.output('basic')}")
                write_json(stage_pages / f"{page_id}.json", contract)
                page_count += 1
                c_lvl = contract["complexity"]
                complexity_counts[c_lvl] = complexity_counts.get(c_lvl, 0) + 1

                is_pure = is_pure_container_layout(contract, shared_comps)
                is_shared_shell = is_shared_shell_layout(contract, shared_comps)
                if contract["route"]["routeKind"] == "redirect" or is_pure or is_shared_shell:
                    if is_shared_shell:
                        shared_shell_layout_count += 1
                    narr = build_auto_narrative(contract, shared_comps)
                    nres = v_narr(narr)
                    if not nres.valid:
                        raise ValueError(f"Auto narrative schema validation failed for {page_id}: {nres.output('basic')}")
                    write_json(stage_narrs / f"{page_id}.json", narr)
                    auto_narr_count += 1

            existing_comp_summaries = load_existing_component_summaries(components_dir)
            comp_count = 0
            preserved_comp_summaries = 0
            comp_catalog_rows = []
            for comp_id, comp in sorted(shared_comps.items()):
                prev_bs = existing_comp_summaries.get(comp_id)
                if prev_bs:
                    preserved_comp_summaries += 1
                cc = build_shared_component_contract(comp, preserved_summary=prev_bs)
                res = v_comp(cc)
                if not res.valid:
                    raise ValueError(f"Component contract schema validation failed for {comp_id}: {res.output('basic')}")
                write_json(stage_comps / f"{comp_id}.json", cc)
                comp_count += 1
                comp_catalog_rows.append((comp_id, cc["filePath"], cc["kind"], cc["registrationScope"], len(cc["referencedByPages"]), len(cc["apiCalls"]), cc["behaviorSummary"]))

        comp_catalog_rows.sort(key=lambda x: (-x[4], -x[5], x[0]))
        md = [
            "# 共享业务组件契约目录",
            "",
            f"共 **{comp_count}** 个共享业务组件（全部通过 `02-frontend-shared-component-contract.schema.json` 离线 `jschon` 校验；已补充核心组件行为摘要 **{preserved_comp_summaries}** 个）。",
            "",
            "| `componentId` | 文件路径 | 类型 | 注册方式 | 被引用页数 | API 调用数 | 行为摘要 |",
            "| --- | --- | --- | --- | ---: | ---: | --- |",
        ]
        for cid, fp, kind, scope, rcnt, acnt, bs in comp_catalog_rows:
            bs_cell = bs.replace("\r", " ").replace("\n", " ").replace("|", "\\|") if bs else "-"
            md.append(f"| `{cid}` | `{fp}` | `{kind}` | `{scope}` | {rcnt} | {acnt} | {bs_cell} |")
        (stage_comps / "CATALOG.md").write_text("\n".join(md) + "\n", encoding="utf-8")

        # Preserve any existing non-auto LLM narratives inside stage_narrs BEFORE swapping!
        preserved_llm = copy_preserved_llm_narratives(pages_narratives_dir, stage_narrs)

        # Atomic batch directory swap with automatic full rollback if any swap fails!
        atomic_swap_directories([
            (stage_pages, pages_contracts_dir),
            (stage_comps, components_dir),
            (stage_narrs, pages_narratives_dir),
        ])
    finally:
        for d in (stage_pages, stage_narrs, stage_comps):
            if d.exists():
                shutil.rmtree(d, ignore_errors=True)

    print(json.dumps({
        "pageContractsValidated": page_count,
        "sharedComponentsValidated": comp_count,
        "autoNarrativesValidated": auto_narr_count,
        "sharedShellLayoutsLinked": shared_shell_layout_count,
        "preservedLlmNarratives": preserved_llm,
        "complexityCounts": complexity_counts,
    }, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
