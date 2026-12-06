#!/usr/bin/env python
"""构建 xhy-api 行为说明生成流水线的工作包（digest + batch plan + verifier manifest）。

输入：out/llm-bundles/shards/<key>.json 或 out/llm-bundles/canary-l2-30/manifest.json
输出：
  out/pipeline/packs/<packKey>/<handlerRouteId>.md          单接口上下文摘要（供 LLM 阅读）
  out/pipeline/batches/<packKey>/<batchId>.json             批次任务计划（供 agent 读取）
  out/pipeline/batches/<packKey>/<batchId>.manifest.json    供 verify_narratives.py --shard 使用
  out/pipeline/batches/<packKey>/index.json                 批次总索引（供 workflow 编排读取）
"""
import argparse
import json
import re
from collections import OrderedDict
from pathlib import Path

BASE = Path(__file__).resolve().parents[3]  # contract-analyzer
WORKSPACE = BASE.parent
CODE_SLICE_BUDGET = 12000


def rel(path: Path) -> str:
    """Path relative to workspace root, forward slashes."""
    try:
        return path.resolve().relative_to(WORKSPACE.resolve()).as_posix()
    except ValueError:
        return path.as_posix()


def load_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def md_cell(value) -> str:
    if value is None:
        return ""
    if isinstance(value, (dict, list)):
        value = json.dumps(value, ensure_ascii=False)
    text = str(value).replace("\n", " ").replace("|", "\\|").strip()
    return text


def evidence_text(evs) -> str:
    if not evs:
        return ""
    if isinstance(evs, str):
        evs = [evs]
    return "、".join(f"`{e}`" for e in evs)


def build_digest(bundle: dict, row: dict) -> str:
    sf = bundle.get("staticFacts") or {}
    route = bundle.get("route") or {}
    handler = bundle.get("handler") or {}
    lines = []
    add = lines.append

    rid = bundle.get("routeId") or row.get("routeId")
    svc = row.get("service") or bundle.get("service")
    add(f"# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）")
    add("")
    add(f"- handlerKey: `{svc}::{rid}`")
    add(f"- routeId: `{rid}`")
    add(f"- service: `{svc}`")
    add(f"- complexity: `{sf.get('complexity') or row.get('complexity')}`")
    add(f"- methods: {', '.join(route.get('methods') or row.get('methods') or [])}")
    add(f"- declaredPath: `{route.get('declaredPath') or row.get('path')}`")
    add(f"- resolvedPath: `{route.get('resolvedPath') or ''}`")
    add(f"- controller: `{row.get('controller') or ''}`")
    add(f"- handlerSignature: `{handler.get('signature') or row.get('handlerSignature') or ''}`")
    add(f"- handlerFile: `{handler.get('file') or ''}`")
    add(f"- handlerSummary: {md_cell(handler.get('summary'))}")
    if handler.get("doc"):
        add(f"- handlerDoc: {md_cell(handler.get('doc'))}")
    add(f"- authLevel: `{bundle.get('authLevel') or ''}`")
    add(f"- authEvidence: {evidence_text(bundle.get('authEvidence'))}")
    kc = bundle.get("keyCrosscutting") or []
    if kc:
        add("- keyCrosscutting:")
        for item in kc:
            ev = "、".join(f"`{e}`" for e in (item.get("evidence") or []))
            add(f"  - [{item.get('ruleId')}] {md_cell(item.get('title'))}；evidence: {ev}")
    add("")

    params = bundle.get("requestParams") or []
    add("## requestParams")
    if params:
        add("| wireName | in | javaType | clientRequired | defaultValue | contextKey |")
        add("| --- | --- | --- | --- | --- | --- |")
        for p in params:
            add("| " + " | ".join(md_cell(x) for x in (
                p.get("wireName"), p.get("in"), p.get("javaType"),
                p.get("clientRequired"), p.get("defaultValue"), p.get("contextKey"))) + " |")
    else:
        add("（无显式入参）")
    add("")

    add("## responses（已知返回/异常映射分支）")
    responses = bundle.get("responses") or []
    if responses:
        add("| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |")
        add("| --- | --- | --- | --- | --- | --- | --- |")
        for i, r in enumerate(responses, 1):
            add("| " + " | ".join(md_cell(x) for x in (
                i, r.get("trigger"), r.get("httpStatus"), r.get("businessCode"),
                r.get("bodyKind"), r.get("mediaType"), r.get("description"))) + " |")
        ev_rows = []
        for i, r in enumerate(responses, 1):
            if r.get("evidence"):
                ev_rows.append(f"  - responses[{i}].evidence: " + evidence_text(r.get("evidence")))
        if ev_rows:
            add("证据：")
            lines.extend(ev_rows)
    else:
        add("（无映射信息）")
    add("")

    add("## staticFacts（硬约束事实，不得裁剪）")
    add(f"- tablesRead: {', '.join(sf.get('tablesRead') or []) or '（空）'}")
    add(f"- tablesWritten: {', '.join(sf.get('tablesWritten') or []) or '（空）'}")
    db_ops = sf.get("dbOps") or []
    feign = sf.get("outboundFeign") or []
    throws = sf.get("businessThrows") or []
    add("")
    add("### dbOps（数据库读写操作）")
    if db_ops:
        for i, d in enumerate(db_ops, 1):
            parts = [f"#{i}", f"kind={d.get('kind')}", f"sqlOp={d.get('sqlOp')}",
                     f"table={d.get('table')}", f"operation={d.get('operation')}"]
            if d.get("branch"):
                parts.append(f"branch={d.get('branch')}")
            if d.get("callSite"):
                parts.append(f"callSite={d.get('callSite')}")
            if d.get("xmlEvidence"):
                parts.append(f"xmlEvidence={d.get('xmlEvidence')}")
            if d.get("via"):
                parts.append(f"via={d.get('via')}")
            if d.get("dynamicTags"):
                parts.append(f"dynamicTags={'/'.join(map(str, d['dynamicTags']))}")
            add("- " + " | ".join(parts))
    else:
        add("（无数据库操作）")
    add("")
    add("### outboundFeign（跨服务 Feign 调用）")
    if feign:
        for i, f in enumerate(feign, 1):
            parts = [f"#{i}", f"client={f.get('clientFqn')}", f"method={f.get('clientMethod')}",
                     f"targetApp={f.get('targetApp')}", f"path={f.get('path')}"]
            if f.get("branch"):
                parts.append(f"branch={f.get('branch')}")
            if f.get("callSite"):
                parts.append(f"callSite={f.get('callSite')}")
            add("- " + " | ".join(parts))
    else:
        add("（无跨服务 Feign 调用）")
    add("")
    add("### businessThrows（业务异常/错误分支）")
    if throws:
        for i, t in enumerate(throws, 1):
            parts = [f"#{i}", f"type={t.get('exceptionType')}", f"via={t.get('via')}"]
            if t.get("businessCode") is not None:
                parts.append(f"code={t.get('businessCode')}")
            if t.get("httpStatus") is not None:
                parts.append(f"status={t.get('httpStatus')}")
            if t.get("branch"):
                parts.append(f"branch={t.get('branch')}")
            if t.get("snippet"):
                parts.append(f"snippet={t.get('snippet')}")
            if t.get("evidence"):
                parts.append(f"ev={t.get('evidence')}")
            add("- " + " | ".join(parts))
    else:
        add("（无业务异常）")
    tx = sf.get("transactions") or []
    add("")
    add("### transactions（事务边界）")
    if tx:
        for i, t in enumerate(tx, 1):
            add(f"- tx#{i} " + " | ".join(f"{k}={v}" for k, v in t.items() if v is not None))
    else:
        add("（无事务）")
    ev_infra = sf.get("eventsAndInfra") or []
    add("")
    add("### eventsAndInfra（事件/基础设施副作用）")
    if ev_infra:
        for i, e in enumerate(ev_infra, 1):
            add(f"- ev#{i} " + " | ".join(f"{k}={v}" for k, v in e.items() if v is not None))
    else:
        add("（无事件/基础设施副作用）")
    diags = sf.get("diagnostics") or []
    if diags:
        add("")
        add("### diagnostics")
        for d in diags:
            add("- " + " | ".join(f"{k}={v}" for k, v in d.items()))

    # ---- 校验清单（仅保留高价值硬红线，避免与上方事实重复） ----
    add("")
    add("## 必须满足的校验清单（核验器硬红线）")
    add("")
    add("### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind=\"db_write\" 条目，target/detail 原样含完整表名）")
    write_ops = [d for d in db_ops if (d.get("kind") or "").lower() in ("write", "delete")]
    if sf.get("tablesWritten"):
        for d in write_ops:
            branch = f"；branch={d.get('branch')}" if d.get("branch") else ""
            add(f"- 表 {d.get('table')} ← operation={d.get('operation')} callSite={d.get('callSite')}{branch}")
    else:
        add("- （tablesWritten 为空，无需 db_write 条目）")
    add("")
    add("### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind=\"outbound_feign\" 条目，target 含 `客户端短名.方法名 (/完整路径)`）")
    if feign:
        for f in feign:
            short = (f.get("clientFqn") or "").rsplit(".", 1)[-1]
            method = (f.get("clientMethod") or "").split("(", 1)[0]
            add(f"- {short}.{method} path={f.get('path')} app={f.get('targetApp')} "
                f"callSite={f.get('callSite')}" + (f" branch={f.get('branch')}" if f.get("branch") else ""))
    else:
        add("- （无 Feign，无需 outbound_feign 条目）")
    add("")
    add("### C. 条件锚点（重要）")
    branch_count = sum(1 for x in list(db_ops) + list(feign) if x.get("branch"))
    add(f"- 本接口共 {branch_count} 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。")
    add("- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。")
    add("- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。")
    add("")
    codes = sorted({r.get("businessCode") for r in responses
                    if isinstance(r.get("businessCode"), int)} |
                   {t.get("businessCode") for t in throws if isinstance(t.get("businessCode"), int)})
    add("### D. 已知业务错误码")
    add(f"- {', '.join(str(c) for c in codes) if codes else '（无）'}")
    add("")
    add("## 源码切片（带行号，最多累计约 12000 字符代码）")
    used = 0
    for i, s in enumerate(bundle.get("sourceSlices") or [], 1):
        header = (f"### [{i}] role={s.get('role')} depth={s.get('depth')} "
                  f"class={s.get('classFqn')} sig={s.get('sig')} "
                  f"file={s.get('file')}#L{s.get('startLine')}-L{s.get('endLine')} "
                  f"incomingBranch={s.get('incomingBranch')}")
        add("")
        add(header)
        code = s.get("code") or ""
        if used + len(code) <= CODE_SLICE_BUDGET:
            used += len(code)
            add("```java")
            add(code.rstrip())
            add("```")
        else:
            add("（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）")
    add("")
    return "\n".join(lines)


def collect_handlers(rows, bundle_root: Path):
    """按 handlerSignature 去重，保留别名。返回 [(sig, [rows...], bundle dict)]。"""
    groups = OrderedDict()
    for row in rows:
        bundle = load_json(BASE / row["bundlePath"])
        sig = bundle["handler"]["signature"]
        groups.setdefault(sig, {"rows": [], "bundle": bundle})
        groups[sig]["rows"].append(row)
    out = []
    for sig, g in groups.items():
        rep = g["rows"][0]
        out.append((sig, g["rows"], g["bundle"], rep))
    # 维持与分片清单一致（控制器、路径、routeId）顺序
    out.sort(key=lambda x: (x[3].get("controller") or "", x[3].get("path") or "", x[3]["routeId"]))
    return out


def narrative_rel(staging_root_rel: str, service: str, route_id: str) -> str:
    return f"{staging_root_rel}/{service}/narratives/{route_id}.json"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--pack-key", required=True, help="工作包 key，如 canary / S01 / S01-r1")
    ap.add_argument("--source", required=True, help="分片或清单 JSON 路径（相对 contract-analyzer 或绝对）")
    ap.add_argument("--staging-root", help="行为说明根目录（相对 workspace），默认 canary->out/canary-eval/deepseek，其他->out/staging/<packBase>")
    ap.add_argument("--repair-report", help="上一轮 verify_narratives.py 报告 json；给出时仅重建失败路由的修复批次")
    ap.add_argument("--routes-per-batch", type=int, default=6)
    ap.add_argument("--max-pack-chars", type=int, default=120000)
    ap.add_argument("--max-items-per-batch", type=int, default=6)
    ap.add_argument("--out-dir", default="out/pipeline")
    args = ap.parse_args()

    source = Path(args.source)
    if not source.is_absolute():
        source = BASE / args.source
    rows = load_json(source)
    if isinstance(rows, dict):
        rows = rows.get("routes") or rows.get("items") or rows.get("endpoints") or []
    base_key = args.pack_key.split("-r", 1)[0]
    if args.staging_root:
        staging_rel = args.staging_root.rstrip("/")
    elif base_key == "canary":
        staging_rel = "contract-analyzer/out/canary-eval/deepseek"
    else:
        staging_rel = f"contract-analyzer/out/staging/{base_key}"
    staging_rel = staging_rel if staging_rel.startswith("contract-analyzer") else f"contract-analyzer/{staging_rel}"

    out_dir = BASE / args.out_dir / "batches" / args.pack_key
    pack_dir = BASE / args.out_dir / "packs" / args.pack_key
    report_dir = BASE / args.out_dir / "reports" / args.pack_key
    out_dir.mkdir(parents=True, exist_ok=True)
    pack_dir.mkdir(parents=True, exist_ok=True)
    report_dir.mkdir(parents=True, exist_ok=True)

    repair_errors = {}
    if args.repair_report:
        report = load_json(Path(args.repair_report))
        for item in report.get("items") or []:
            if not item.get("passed"):
                repair_errors[item["routeId"]] = item.get("errors") or ["(no error detail)"]

    # 只保留需要处理的路由
    if repair_errors:
        rows = [r for r in rows if r["routeId"] in repair_errors]
        if not rows:
            print("Repair report has no failed routes; nothing to build.")
            return

    handlers = collect_handlers(rows, BASE)
    if repair_errors:
        for row_list in (h[1] for h in handlers):
            for row in row_list:
                if row["routeId"] not in repair_errors:
                    raise SystemExit(f"internal: unexpected non-failed route {row['routeId']}")

    # 生成 digest
    digest_info = []
    for sig, handler_rows, bundle, rep in handlers:
        digest = build_digest(bundle, rep)
        digest_path = pack_dir / f"{rep['routeId']}.md"
        digest_path.write_text(digest, encoding="utf-8", newline="\n")
        aliases = [r["routeId"] for r in handler_rows]
        digest_info.append({
            "handlerKey": f"{rep['service']}::{rep['routeId']}",
            "sig": sig,
            "routeIds": aliases,
            "repRow": rep,
            "digestPath": digest_path,
            "digestChars": len(digest),
        })

    # 贪心分批：同控制器优先、控制单批接口数与总字符数
    batches = []
    cur = []
    cur_chars = 0
    for info in digest_info:
        est = info["digestChars"]
        if cur and (len(cur) >= args.max_items_per_batch or cur_chars + est > args.max_pack_chars):
            batches.append(cur)
            cur = []
            cur_chars = 0
        cur.append(info)
        cur_chars += est
    if cur:
        batches.append(cur)

    index_batches = []
    for bi, batch in enumerate(batches, 1):
        batch_id = f"{args.pack_key}-b{bi:04d}"
        items = []
        manifest = []
        for info in batch:
            rep = info["repRow"]
            narrative_paths = [narrative_rel(staging_rel, rep["service"], rid) for rid in info["routeIds"]]
            item = {
                "routeId": rep["routeId"],
                "aliases": [rid for rid in info["routeIds"] if rid != rep["routeId"]],
                "handlerKey": info["handlerKey"],
                "digestPath": rel(info["digestPath"]),
                "narrativePaths": narrative_paths,
                "complexity": rep.get("complexity") or "",
                "path": rep.get("path") or "",
                "controller": rep.get("controller") or "",
            }
            if rep["routeId"] in repair_errors:
                item["previousErrors"] = repair_errors[rep["routeId"]]
            items.append(item)
            for rid in info["routeIds"]:
                manifest.append({"service": rep["service"], "routeId": rid})
        plan = {
            "batchId": batch_id,
            "packKey": args.pack_key,
            "service": batch[0]["repRow"]["service"],
            "stagingRoot": staging_rel,
            "narrativesRoot": staging_rel,
            "batchManifest": rel(out_dir / f"{batch_id}.manifest.json"),
            "verifyReport": rel(report_dir / f"{batch_id}.verify.json"),
            "itemCount": len(items),
            "items": items,
        }
        plan_path = out_dir / f"{batch_id}.json"
        plan_path.write_text(json.dumps(plan, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        (out_dir / f"{batch_id}.manifest.json").write_text(
            json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        index_batches.append({
            "batchId": batch_id,
            "plan": rel(plan_path),
            "itemCount": len(items),
            "routeCount": len(manifest),
            "digestChars": sum(i["digestChars"] for i in batch),
        })

    all_route_ids = [rid for h in handlers for rid in h[1][0:1]]
    index = {
        "packKey": args.pack_key,
        "baseKey": base_key,
        "source": rel(source),
        "stagingRoot": staging_rel,
        "service": rows[0]["service"] if rows else "xhy-api",
        "routeCount": sum(len(h[1]) for h in handlers),
        "uniqueHandlers": len(handlers),
        "batchCount": len(batches),
        "totalDigestChars": sum(i["digestChars"] for i in digest_info),
        "batches": index_batches,
    }
    (out_dir / "index.json").write_text(json.dumps(index, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({k: v for k, v in index.items() if k != "batches"}, ensure_ascii=False, indent=2))
    print(f"built {len(batches)} batches -> {rel(out_dir)}")
    sizes = [b.get("digestChars") for b in index_batches]
    if sizes:
        print(f"batch digest chars: avg={sum(sizes)//len(sizes)} max={max(sizes)}")


if __name__ == "__main__":
    main()
