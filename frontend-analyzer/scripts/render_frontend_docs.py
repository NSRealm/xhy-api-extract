"""Phase 2: Render RAG-ready Markdown documentation and per-domain CATALOG.md from verified narratives + contracts."""
import argparse
from collections import defaultdict
import json
from pathlib import Path

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
OUT_DIR = FRONTEND_ROOT / "out"
CONTRACTS_DIR = OUT_DIR / "pages" / "contracts"
NARRATIVES_DIR = OUT_DIR / "pages" / "narratives"
DOCS_OUT_DIR = OUT_DIR / "pages" / "docs"


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def render_page_markdown(contract: dict, narrative: dict) -> str:
    r = contract["route"]
    vp = contract["visibilityAndPermissions"]
    mv = vp["menuVisibility"]
    rg = vp["routeAccessGuard"]
    ug = vp["uiElementGuards"]
    ba = vp["backendAuthRef"]
    menu_str = " > ".join(r["menuTrail"]) if r["menuTrail"] else r["fullPath"]

    lines = [
        f"# `{r['fullPath']}` — {menu_str}",
        "",
        f"- **`pageId`**：`{contract['pageId']}` · **菜单域**：`{contract['menuDomain']}` · **路由类型**：`{r['routeKind']}` · **复杂度**：`{contract['complexity']}`",
        f"- **入口组件**：`{r['componentFile'] or '无（纯重定向）'}`" + (f" · **重定向目标**：`{r['redirectTarget']}`" if r["redirectTarget"] else ""),
        f"- **生成方式**：`{narrative['generationMode']}` · **横切规则**：{', '.join(f'`{x}`' for x in contract['crosscuttingRuleIds'])}",
        f"- **源码证据**：{', '.join(f'`{e}`' for e in r['evidence'])}",
        "",
        "## 一、页面概览",
        "",
        narrative["summary"],
        "",
        "## 二、四层权限与入口约束",
        "",
        f"- **访问入口**：{narrative['entryAndVisibility']['accessPath']}",
        f"- **URL 参数**：{('；'.join(narrative['entryAndVisibility']['queryAndParams']) if narrative['entryAndVisibility']['queryAndParams'] else '无')}",
        "",
        "### 2.1 左侧菜单显隐（`menuVisibility`）",
        f"- 受后端 `res.path` 控制：`{mv['controlledByBackendMenuPath']}`（路径：`{mv['backendMenuPath']}`） · 静态隐藏：`{mv['staticHidden']}`",
    ]
    for item in narrative["entryAndVisibility"]["menuVisibilityRules"]:
        lines.append(f"- {item}")

    lines.extend([
        "",
        "### 2.2 路由准入守卫（`routeAccessGuard`）",
        f"- 需登录：`{rg['requiresLogin']}` · 白名单：`{rg['isWhiteList']}` · 按后端菜单拦 URL 直达：`{rg['blocksDirectUrlByBackendMenu']}` · 管理员级别门槛：`{rg['adminPermGuardLevel']}`",
    ])
    for item in narrative["entryAndVisibility"]["routeAccessRules"]:
        lines.append(f"- {item}")

    lines.extend(["", "### 2.3 页内控件门控（`uiElementGuards`）"])
    if narrative["entryAndVisibility"]["uiElementRules"]:
        for item in narrative["entryAndVisibility"]["uiElementRules"]:
            lines.append(f"- {item}")
    else:
        lines.append("- 无显著页内权限/版本门控。")

    if narrative["entryAndVisibility"]["backendAuthSummary"]:
        auth_summary_text = narrative["entryAndVisibility"]["backendAuthSummary"]
    elif contract["apiCalls"] and ba["matchedBackendRouteCount"] == 0:
        auth_summary_text = f"本页存在 {len(contract['apiCalls'])} 处前端接口调用，但均未匹配到后端契约路由，暂无法基于后端契约断言服务端鉴权策略。"
    else:
        auth_summary_text = "无直接后端接口调用"

    lines.extend([
        "",
        "### 2.4 后端接口鉴权关联（`backendAuthRef`）",
        f"- 命中后端路由数：{ba['matchedBackendRouteCount']} · 观测鉴权级别：{', '.join(f'`{x}`' for x in ba['authLevelsObserved']) or '无'}",
        f"- 说明：{auth_summary_text}",
        "",
        "## 三、首屏初始化序列",
        "",
    ])
    if narrative["lifecycleInit"]:
        for s in narrative["lifecycleInit"]:
            cids = f"（覆盖 `callId`: {', '.join(s['coveredCallIds'])}）" if s["coveredCallIds"] else ""
            lines.append(
                f"{s['order']}. **[{s['hook']}]** 条件：{s['condition']} → {s['action']}{cids}；结果：{s['outcome']} "
                f"（证据：{', '.join(f'`{e}`' for e in s['evidence'])}）"
            )
    else:
        lines.append("无首屏初始化动作。")

    lines.extend(["", "## 四、用户核心交互流", ""])
    if narrative["userFlows"]:
        for flow in narrative["userFlows"]:
            tr = flow["trigger"]
            lines.append(f"### {flow['name']}（`{flow['flowId']}`）")
            lines.append(f"- **触发入口**：`{tr['uiLabel']}` / `{tr['eventOrHandler']}`（{', '.join(f'`{e}`' for e in tr['evidence'])}）")
            if flow["preconditions"]:
                lines.append(f"- **前置条件**：{'；'.join(flow['preconditions'])}")
            for s in flow["steps"]:
                cids = f"（`callId`: {', '.join(s['coveredCallIds'])}）" if s["coveredCallIds"] else ""
                lines.append(
                    f"  {s['order']}. 条件：{s['condition']} → {s['action']}{cids} → 结果：{s['outcome']} "
                    f"（{', '.join(f'`{e}`' for e in s['evidence'])}）"
                )
            lines.append("")
    else:
        lines.append("无独立用户交互流（纯重定向、共享布局壳层或只读页面）。")

    lines.extend(["", "## 五、后端接口调用与消费字段契约", ""])
    if contract["apiCalls"]:
        lines.extend([
            "| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |",
            "| --- | --- | --- | --- | --- | --- |",
        ])
        consumed_rows = []
        def md_cell(val: str) -> str:
            return str(val).replace("\r", " ").replace("\n", " ").replace("|", "\\|")

        for c in contract["apiCalls"]:
            eff = c["effectiveRequest"]
            rids = ", ".join(f"`{rid}`" for rid in c["backendMatch"]["routeIds"]) or f"`{c['backendMatch']['status']}`"
            guard = md_cell(c["invocationGuard"] or "-")
            trig = md_cell(c["invokedFrom"]["triggerLabel"] or c["invokedFrom"]["methodOrHook"])
            path_expr = md_cell(c["normalizedPath"] or c["rawUrlExpr"] or "-")
            lines.append(f"| `{c['callId']}` | {trig} | `{eff['httpMethod']} {path_expr}` | {rids} | {guard} | `{c['evidence'][0]}` |")
            for rf in c.get("responseFieldsConsumed") or []:
                raw_p = f"`{rf['rawResponsePath']}`" if rf.get("rawResponsePath") else "`<untraceable>`"
                view_p = f"`{rf['viewFieldPath']}`" if rf.get("viewFieldPath") else "-"
                traceable = "是" if rf.get("traceableToRaw") else "否"
                tf_ref = f"`{rf['transformRef']}`" if rf.get("transformRef") else "-"
                ev_str = ", ".join(f"`{e}`" for e in (rf.get("evidence") or [])) or "-"
                consumed_rows.append(
                    f"| `{c['callId']}` | {raw_p} | {view_p} | {traceable} | {tf_ref} | {ev_str} |"
                )
        if consumed_rows:
            lines.extend([
                "",
                "### 消费响应字段明细（`responseFieldsConsumed`）",
                "",
                "| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |",
                "| --- | --- | --- | :---: | --- | --- |",
                *consumed_rows,
            ])
    else:
        lines.append("本路由无直接页面级 API 调用。")

    lines.extend(["", "## 六、共享组件与跨页跳转", ""])
    if contract["componentClosure"]["sharedComponentsReferenced"]:
        lines.append("- **引用共享组件**：")
        for ref in contract["componentClosure"]["sharedComponentsReferenced"]:
            lines.append(f"  - `{ref['componentId']}`（`{ref['filePath']}`，确定性：`{ref['impactCertainty']}`）")
    if contract["componentClosure"]["globalDrawersInvoked"]:
        lines.append("- **调用全局抽屉**：" + ", ".join(f"`{g['drawerType']}` -> `{g['componentId']}`" for g in contract["componentClosure"]["globalDrawersInvoked"]))
    if contract["outboundNavigations"]:
        lines.append("- **跨页跳转**：")
        for nav in contract["outboundNavigations"]:
            lines.append(f"  - `{nav['method']}` → `{nav['targetPageId'] or nav['targetRaw']}`（参数：{', '.join(nav['queryKeysPassed']) or '无'}，`{nav['evidence'][0]}`）")

    lines.extend(["", "## 七、副作用与异常边界", ""])
    if narrative["sideEffects"]:
        for se in narrative["sideEffects"]:
            lines.append(f"- **[{se['kind']}]** `{se['target']}`：{se['detail']}（{', '.join(f'`{e}`' for e in se['evidence'])}）")
    else:
        lines.append("- 无显著状态/外部副作用。")

    if narrative["edgeCasesAndErrors"]:
        lines.append("")
        for ec in narrative["edgeCasesAndErrors"]:
            lines.append(f"- **边界/异常**：{ec['condition']} → {ec['result']}（{', '.join(f'`{e}`' for e in ec['evidence'])}）")

    lines.extend(["", "## 八、待核实项与不确定性", ""])
    if narrative["uncertainties"]:
        for u in narrative["uncertainties"]:
            lines.append(f"- **[{u['kind']}]**（`refId={u['refId']}`）：{u['detail']}（{', '.join(f'`{e}`' for e in u['evidence'])}）")
    else:
        lines.append("- 无显式不确定项。")

    return "\n".join(lines) + "\n"


def main():
    ap = argparse.ArgumentParser(description="Render RAG-ready Markdown docs for verified frontend narratives")
    ap.add_argument("--narratives-dir", type=Path, default=NARRATIVES_DIR)
    args = ap.parse_args()

    by_domain = defaultdict(list)
    rendered = 0
    for np in sorted(args.narratives_dir.glob("*.json")):
        pid = np.stem
        cp = CONTRACTS_DIR / f"{pid}.json"
        if not cp.is_file():
            continue
        contract = read_json(cp)
        narrative = read_json(np)
        dom = contract["menuDomain"]
        out_md = DOCS_OUT_DIR / dom / f"{pid}.md"
        out_md.parent.mkdir(parents=True, exist_ok=True)
        out_md.write_text(render_page_markdown(contract, narrative), encoding="utf-8")
        by_domain[dom].append((contract, narrative))
        rendered += 1

    readme_rows = []
    for dom, items in sorted(by_domain.items()):
        cat = [
            f"# 前端页面行为说明目录：`{dom}`",
            "",
            f"已渲染 **{len(items)}** 篇逐路由 Markdown 文档。",
            "",
            "| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |",
            "| --- | --- | --- | --- | --- | ---: | --- |",
        ]
        for c, n in items:
            title = " > ".join(c["route"]["menuTrail"]) if c["route"]["menuTrail"] else "-"
            short_sum = n["summary"].replace("\n", " ")[:70]
            cat.append(
                f"| [{c['pageId']}]({c['pageId']}.md) | `{c['route']['fullPath']}` | {title} | `{c['complexity']}` | `{n['generationMode']}` | {len(c['apiCalls'])} | {short_sum} |"
            )
        (DOCS_OUT_DIR / dom / "CATALOG.md").write_text("\n".join(cat) + "\n", encoding="utf-8")
        readme_rows.append((dom, len(items), sum(1 for _, n in items if n["generationMode"] == "llm")))

    readme = [
        "# `console-main` 前端契约与行为说明文档索引",
        "",
        f"当前已渲染 **{rendered}** 篇逐路由文档（覆盖 **{len(readme_rows)}** 个菜单域）。",
        "",
        "| 菜单域 | 已渲染篇数 | LLM 行为说明数 | 目录 |",
        "| --- | ---: | ---: | --- |",
    ]
    for dom, tot, llm_cnt in readme_rows:
        readme.append(f"| `{dom}` | {tot} | {llm_cnt} | [{dom}/CATALOG.md]({dom}/CATALOG.md) |")
    DOCS_OUT_DIR.mkdir(parents=True, exist_ok=True)
    (DOCS_OUT_DIR / "README.md").write_text("\n".join(readme) + "\n", encoding="utf-8")
    print(f"[render_frontend_docs] Rendered {rendered} markdown docs across {len(readme_rows)} domains.")


if __name__ == "__main__":
    main()
