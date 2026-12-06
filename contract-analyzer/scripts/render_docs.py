"""将逐路由契约 JSON（+ 已通过核验的 LLM 行为说明 JSON）渲染为面向调用方的中文 Markdown 文档与导航目录。

输出：
  out/contracts/<service>/docs/<routeId>.md   （每条路由一份完整中文契约与行为说明）
  out/contracts/<service>/CATALOG.md          （服务内按控制器分组的路由索引）
  out/contracts/README.md                     （全量七服务总入口）
"""
import argparse
import json
from collections import defaultdict
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
CONTRACTS = BASE / "out" / "contracts"
RULES_MERGED = BASE / "out" / "rules-merged.json"

SERVICES = [
    "xhy-api", "xhy-super-admin", "xhy-declare-service", "xhy-info-service",
    "xhy-open-api", "xhy-resource-service", "xhy-es",
]

AUTH_LABELS = {
    "public_ignore_path": "白名单免认证（跳过安全链）",
    "mina_public_readonly": "游客只读（匿名可达且免签）",
    "mina_bearer_or_legacy": "会员端 Bearer 令牌（<5.8 老租户兼容匿名）",
    "bearer_token_required": "普通 Bearer 令牌（Redis 会话）",
    "admin_required": "管理员主体（ADMIN 令牌或 isAdmin ≥ 1）",
    "superadmin_required": "超管主体（isAdmin ≥ 2）",
    "unclassified": "未归类",
}


def md_escape(s) -> str:
    if s is None:
        return ""
    return str(s).replace("|", "\\|").replace("\r", "").replace("\n", " ")


def render_dto_fields(schema: dict, prefix: str = "", depth: int = 0) -> list:
    rows = []
    if not isinstance(schema, dict) or depth > 3:
        return rows
    if schema.get("kind") == "array" and isinstance(schema.get("items"), dict):
        return render_dto_fields(schema["items"], prefix + "[]", depth + 1)
    for f in schema.get("fields") or []:
        fname = f"{prefix}.{f['name']}" if prefix else f["name"]
        vals = ", ".join(v["rule"] for v in f.get("validations") or [])
        rows.append((fname, f.get("type") or "", "是" if f.get("required") else "否", vals or "-", f.get("doc") or ""))
        if isinstance(f.get("nested"), dict) and "fields" in f["nested"]:
            rows.extend(render_dto_fields(f["nested"], fname, depth + 1))
        elif isinstance(f.get("itemType"), dict) and "fields" in f["itemType"]:
            rows.extend(render_dto_fields(f["itemType"], fname + "[]", depth + 1))
    return rows


def render_route_md(doc: dict, rules_by_id: dict, narrative: dict = None) -> str:
    r = doc["route"]
    h = doc["handler"]
    svc = doc["service"]
    bc = doc["behaviorClosure"]
    methods_str = "/".join(r["methods"])
    title = h.get("summary") or h["methodName"]

    lines = [
        f"# `{methods_str} {r['resolvedPath']}` — {title}",
        "",
        "## 1. 接口概览",
        "",
        "| 属性 | 值 |",
        "| --- | --- |",
        f"| 服务模块 / 注册名 | `{svc['module']}` (`{svc['applicationName']}`, 端口 `{svc['port']}`) |",
        f"| 路由 ID | `{doc['routeId']}` |",
        f"| 声明路径模板 | `{r['declaredPath']}` |",
        f"| 解析后路径 | `{r['resolvedPath']}` |",
        f"| 访问边界 | {AUTH_LABELS.get(doc['authLevel'], doc['authLevel'])} |",
        f"| 处理方法 | `{h['signature']}` |",
        f"| 声明返回类型 | `{h['declaredReturnType']}` |",
        f"| 源码位置 | `{h['file']}#L{h['startLine']}-L{h['endLine']}` |",
        f"| 行为复杂度 | `{bc['complexity']}`（调用闭包方法数：{bc['closureMethodCount']}{'，⚠️ 已截断' if bc.get('truncated') else ''}） |",
    ]
    if r.get("placeholders"):
        ph_str = "; ".join(f"`{p['placeholder']}` → `{p['value']}` ({p['source']})" for p in r["placeholders"])
        lines.append(f"| 路径占位符 | {ph_str} |")
    if doc.get("feignCallers"):
        callers = ", ".join(f"`{c['clientFqn'].rsplit('.', 1)[-1]}.{c['clientMethod']}`" for c in doc["feignCallers"])
        lines.append(f"| 内部 Feign 调用方 | {callers} |")
    if h.get("doc"):
        lines += ["", f"> Javadoc: {md_escape(h['doc'])}"]

    # 2. 横切策略链
    lines += ["", "## 2. 安全与横切策略链", ""]
    key_cc = [c for c in doc.get("crosscutting") or [] if c["kind"] not in ("exceptionMapping",)]
    if key_cc:
        lines += [
            "| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |",
            "| ---: | --- | --- | --- |",
        ]
        for c in key_cc:
            rule_def = rules_by_id.get(c["ruleId"]) or {}
            summ = (rule_def.get("effect") or {}).get("summary") or c.get("title") or ""
            det = c.get("details")
            extra = ""
            if det:
                if "matchedAnnotations" in det:
                    extra = " 实参: `" + json.dumps(det["matchedAnnotations"], ensure_ascii=False) + "`"
                elif "matchedBodyFields" in det:
                    extra = " 改写字段: `" + ",".join(det["matchedBodyFields"]) + "`"
            lines.append(f"| {c['order']} | `{c['kind']}` | `{c['ruleId']}` | {md_escape(summ + extra)} |")
    else:
        lines.append("无额外横切规则命中。")

    # 3. 请求契约
    lines += ["", "## 3. 请求契约", ""]
    params = (doc.get("request") or {}).get("parameters") or []
    client_params = [p for p in params if p["in"] not in ("context", "framework")]
    ctx_params = [p for p in params if p["in"] == "context"]

    if client_params:
        lines += [
            "### 3.1 调用方入参",
            "",
            "| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |",
            "| --- | --- | --- | --- | --- | --- |",
        ]
        for p in client_params:
            req_s = "是" if p.get("clientRequired") else "否"
            dv = f"`{p['defaultValue']}`" if p.get("defaultValue") is not None else "-"
            lines.append(f"| `{p['in']}` | `{p['wireName']}` | `{md_escape(p['javaType'])}` | {req_s} | {dv} | {md_escape(p.get('doc') or '')} |")
        # 展开 body / modelAttribute DTO 字段
        for p in client_params:
            if p.get("schema"):
                dto_rows = render_dto_fields(p["schema"])
                if dto_rows:
                    lines += [
                        "",
                        f"#### 请求对象展开：`{p['wireName']}` (`{p['erasure']}`)",
                        "",
                        "| 字段 | 类型 | 必填 | 校验注解 | 说明 |",
                        "| --- | --- | --- | --- | --- |",
                    ]
                    for fn, ft, fr, fv, fd in dto_rows[:60]:
                        lines.append(f"| `{fn}` | `{md_escape(ft)}` | {fr} | {md_escape(fv)} | {md_escape(fd)} |")
    else:
        lines.append("调用方无显式业务参数。")

    if ctx_params:
        lines += [
            "",
            "### 3.2 服务端上下文注入（调用方无需传参）",
            "",
            "| 参数名 | 注入来源 | 上下文必填 | Java 类型 |",
            "| --- | --- | --- | --- |",
        ]
        for p in ctx_params:
            lines.append(f"| `{p['javaName']}` | `{p.get('contextKey')}` | {'是' if p.get('contextRequired', True) else '否'} | `{p['javaType']}` |")

    # 4. 响应契约
    lines += ["", "## 4. 响应契约", ""]
    resps = doc.get("responses") or []
    lines += [
        "| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |",
        "| --- | ---: | ---: | --- | --- | --- |",
    ]
    for rp in resps:
        bc_val = rp.get("businessCode")
        bc_str = str(bc_val) if bc_val is not None else "-"
        lines.append(
            f"| `{rp.get('trigger')}` | {rp.get('httpStatus', 200)} | `{bc_str}` | `{rp.get('mediaType') or '-'}` | `{rp.get('bodyKind') or '-'}` | {md_escape(rp.get('description') or '')} |"
        )

    # 展示主成功响应的完整线格式 JSON Schema（含 CustomLongSerializer / @JsonIgnore 生效结果）
    primary_ok = next((x for x in resps if x.get("trigger") == "return"), None)
    if primary_ok:
        if primary_ok.get("headers"):
            lines += ["", "**响应头**：", "```json", json.dumps(primary_ok["headers"], ensure_ascii=False, indent=2), "```"]
        if primary_ok.get("bodySchema"):
            schema_txt = json.dumps(primary_ok["bodySchema"], ensure_ascii=False, indent=2)
            if len(schema_txt) > 6000:
                schema_txt = schema_txt[:6000] + "\n... (schema 已截断，完整结构见同名 JSON)"
            lines += ["", "**主返回体线格式（JSON Schema）**：", "```json", schema_txt, "```"]

    # 5. 接口行为说明
    lines += ["", "## 5. 接口行为说明", ""]
    if narrative:
        lines += [
            f"> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：{narrative.get('summary', '')}",
            "",
            "### 5.1 执行流程与条件分支",
            "",
            "| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |",
            "| ---: | --- | --- | --- | --- | --- |",
        ]
        for idx, st in enumerate(narrative.get("steps") or [], 1):
            tgts = ", ".join(st.get("targets") or []) if isinstance(st.get("targets"), list) else str(st.get("targets") or "-")
            evs = ", ".join(f"`{e}`" for e in (st.get("evidence") or []))
            lines.append(
                f"| {st.get('order', idx)} | {md_escape(st.get('condition') or '无条件')} | {md_escape(st.get('action'))} | {md_escape(tgts)} | {md_escape(st.get('outcome') or '-')} | {evs} |"
            )
        if narrative.get("sideEffects"):
            lines += ["", "### 5.2 副作用汇总", ""]
            for se in narrative["sideEffects"]:
                if isinstance(se, dict):
                    evs = ", ".join(f"`{e}`" for e in (se.get("evidence") or []))
                    lines.append(f"- **{se.get('kind', '副作用')}** `{se.get('target', '')}`：{se.get('detail', '')}（{evs}）")
                else:
                    lines.append(f"- {se}")
        if narrative.get("edgeCasesAndErrors"):
            lines += ["", "### 5.3 边界条件与异常分支", ""]
            for ec in narrative["edgeCasesAndErrors"]:
                if isinstance(ec, dict):
                    evs = ", ".join(f"`{e}`" for e in (ec.get("evidence") or []))
                    lines.append(f"- {ec.get('condition', '')} → {ec.get('result', '')}（{evs}）")
                else:
                    lines.append(f"- {ec}")
        if narrative.get("uncertainties"):
            lines += ["", "### 5.4 静态不可判定 / 待核实项", ""]
            for u in narrative["uncertainties"]:
                lines.append(f"- {u}")
        lines += ["", "### 5.5 静态确定性行为证据表", ""]
    else:
        lines += ["*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*", ""]

    # 静态确定性事实（无论有无 LLM 说明，始终保留供核查）
    if bc["dbOps"]:
        lines += [
            "**数据库读写**：",
            "",
            "| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |",
            "| --- | --- | --- | --- | --- |",
        ]
        for d in bc["dbOps"][:40]:
            ev = f"`{d['callSite']}`" + (f" / XML `{d['xmlEvidence']}`" if d.get("xmlEvidence") else "")
            lines.append(f"| `{d['kind']}` ({d.get('sqlOp')}) | `{d['table']}` | {md_escape(d.get('branch') or '无条件')} | `{md_escape(d.get('operation'))}` | {ev} |")
        lines.append("")
    else:
        lines.append("- 数据库读写：未在静态调用闭包中检测到直接表操作。")

    if bc["outboundFeign"]:
        lines += [
            "**跨服务 Feign 调用**：",
            "",
            "| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |",
            "| --- | --- | --- | --- | --- |",
        ]
        for f in bc["outboundFeign"]:
            lines.append(
                f"| `{f['targetApp']}` | `{'/'.join(f['methods'])} {f['path']}` | `{f['matchStatus']}` | {md_escape(f.get('branch') or '无条件')} | `{f['callSite']}` |"
            )
        lines.append("")

    if bc["businessThrows"]:
        lines += [
            "**业务异常 / 校验抛出**：",
            "",
            "| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |",
            "| --- | ---: | --- | --- | --- |",
        ]
        for t in bc["businessThrows"][:30]:
            lines.append(
                f"| `{t.get('exceptionType') or t.get('via')}` | `{t.get('businessCode') if t.get('businessCode') is not None else '-'}` | {md_escape(t.get('branch') or '-')} | `{md_escape(t.get('snippet'))}` | `{t['evidence']}` |"
            )
        lines.append("")

    if bc["transactions"]:
        tx_str = ", ".join(f"`@{t['annotation']}` (`{t['evidence']}`)" for t in bc["transactions"])
        lines.append(f"- **事务/异步/数据源/缓存**：{tx_str}")
    if bc["eventsAndInfra"]:
        ev_str = "; ".join(f"`{e['method']}` (`{e['evidence']}`)" for e in bc["eventsAndInfra"][:10])
        lines.append(f"- **事件 / Redis / MQ 交互**：{ev_str}")

    if bc.get("diagnostics"):
        lines += ["", "**静态分析诊断与截断提示**：", ""]
        for dg in bc["diagnostics"]:
            sev = dg.get("severity", "warning").upper()
            reason = dg.get("reason") or json.dumps({k: v for k, v in dg.items() if k not in ("kind", "severity")}, ensure_ascii=False)
            lines.append(f"- `[{sev}] {dg['kind']}`：{md_escape(reason)}")

    if bc["sourceSlices"]:
        lines += ["", "**调用链源码切片索引**：", ""]
        for sl in bc["sourceSlices"]:
            br = f"（条件：`{sl['incomingBranch']}`）" if sl.get("incomingBranch") else ""
            lines.append(f"- `[L{sl['depth']} {sl['role']}]` `{sl['classFqn']}#{sl['sig']}` → `{sl['file']}#L{sl['startLine']}-L{sl['endLine']}`{br}")

    return "\n".join(lines) + "\n"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--service", action="append", help="指定服务（默认全部 7 个）")
    ap.add_argument("--route-id", action="append", help="仅渲染指定 routeId")
    args = ap.parse_args()

    rules = json.loads(RULES_MERGED.read_text(encoding="utf-8"))
    rules_by_id = {r["id"]: r for r in rules}

    svcs = args.service or SERVICES
    rid_filter = set(args.route_id) if args.route_id else None

    total_rendered = 0
    total_narrated = 0
    svc_counts = []

    for svc in svcs:
        sdir = CONTRACTS / svc
        rdir = sdir / "routes"
        ndir = sdir / "narratives"
        ddir = sdir / "docs"
        ddir.mkdir(parents=True, exist_ok=True)

        idx = json.loads((sdir / "index.json").read_text(encoding="utf-8"))
        svc_narrated = 0
        by_ctrl = defaultdict(list)

        for row in idx["routes"]:
            rid = row["routeId"]
            if rid_filter and rid not in rid_filter:
                continue
            doc = json.loads((rdir / f"{rid}.json").read_text(encoding="utf-8"))
            npath = ndir / f"{rid}.json"
            narrative = json.loads(npath.read_text(encoding="utf-8")) if npath.is_file() else None
            if narrative:
                svc_narrated += 1
            md = render_route_md(doc, rules_by_id, narrative)
            (ddir / f"{rid}.md").write_text(md, encoding="utf-8")
            total_rendered += 1
            ctrl = doc["handler"]["classFqn"].rsplit(".", 1)[-1]
            by_ctrl[ctrl].append((row, narrative is not None))

        total_narrated += svc_narrated
        svc_counts.append((svc, len(idx["routes"]), svc_narrated))

        if not rid_filter:
            cat_lines = [
                f"# {svc} 接口契约与行为目录",
                "",
                f"- 路由总数：**{len(idx['routes'])}** 条（其中含 LLM 行为说明：**{svc_narrated}** 条）",
                "",
            ]
            for ctrl in sorted(by_ctrl):
                cat_lines += [
                    f"## {ctrl}",
                    "",
                    "| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |",
                    "| --- | --- | --- | --- | --- | --- | --- |",
                ]
                for row, has_llm in by_ctrl[ctrl]:
                    tbls = sorted(set(row["tablesRead"] + row["tablesWritten"]))
                    tbl_s = ", ".join(f"`{t}`" for t in tbls[:3]) + (" ..." if len(tbls) > 3 else "")
                    badge = "✨ LLM" if has_llm else "静态"
                    if row.get("truncated"):
                        badge += " ⚠️截断"
                    cat_lines.append(
                        f"| `{'/'.join(row['methods'])}` | `{row['resolvedPath']}` | {md_escape(row.get('summary') or '')} | `{row['authLevel']}` | `{row['complexity']}` | {tbl_s or '-'} | [{badge}](docs/{row['routeId']}.md) |"
                    )
                cat_lines.append("")
            (sdir / "CATALOG.md").write_text("\n".join(cat_lines), encoding="utf-8")

    if not rid_filter and len(svcs) == len(SERVICES):
        readme = [
            "# xhy-5.11 全量接口调用契约与行为说明总索引",
            "",
            f"- 覆盖七个微服务共 **{total_rendered}** 条 HTTP 路由（含 LLM 行为说明：**{total_narrated}** 条）",
            "- 对外标准 HTTP 契约（`0.2.1`, 通过 `07-http-contract.schema.json` 全量校验）：[../http-contracts/latest.json](../http-contracts/latest.json)",
            "- 统计总览：[summary.md](summary.md) · 横切规则：[../routes/crosscutting-summary.md](../routes/crosscutting-summary.md) · 对账报告：[../routes/reconciliation.md](../routes/reconciliation.md) · 100 黄金接口验收：[../../reports/golden-100/evaluation.md](../../reports/golden-100/evaluation.md)",
            "",
            "| 微服务 | 路由数 | LLM 行为说明数 | 服务目录 |",
            "| --- | ---: | ---: | --- |",
        ]
        for svc, cnt, nar in svc_counts:
            readme.append(f"| `{svc}` | {cnt} | {nar} | [{svc}/CATALOG.md]({svc}/CATALOG.md) |")
        (CONTRACTS / "README.md").write_text("\n".join(readme) + "\n", encoding="utf-8")

    print(f"Rendered {total_rendered} Markdown docs (with {total_narrated} LLM narratives).")


if __name__ == "__main__":
    main()
