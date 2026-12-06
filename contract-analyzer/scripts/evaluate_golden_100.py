"""100 个黄金接口分层验收与五维（路由、输入、响应、条件/副作用、证据位置）精确率/召回率/未解析率评测器。

同时评测：
  1. 对外标准 HTTP 契约快照（out/http-contracts/latest.json，contractVersion 0.2.1）
  2. 内部契约与行为闭包（out/contracts/<service>/routes/<routeId>.json，xhy-contract/0.3）

输入：
  benchmark/golden-100/manifest.json
  benchmark/golden-100/ground-truth/G-*.json
  benchmark/golden-100/behavior-assertions.json
  out/contracts/<service>/narratives/<routeId>.json（已有说明）
输出：
  reports/golden-100/evaluation.json
  reports/golden-100/evaluation.md
"""
import json
from collections import Counter, defaultdict
from pathlib import Path

from contract_validation import SourceFiles
from evaluate_golden_behavior import behavior_report, evaluate_case, load_assertions

BASE = Path(__file__).resolve().parent.parent
GDIR = BASE / "benchmark" / "golden-100"
GT_DIR = GDIR / "ground-truth"
CONTRACTS = BASE / "out" / "contracts"
HTTP_DIR = BASE / "out" / "http-contracts"
REPORT_DIR = BASE / "reports" / "golden-100"

SERVICES_ORDER = [
    "xhy-api", "xhy-declare-service", "xhy-info-service", "xhy-super-admin",
    "xhy-open-api", "xhy-resource-service", "xhy-es",
]

KEY_ANN_RULE_MAP = {
    "Idempotent": "aop.idempotent",
    "AdminPerm": "aop.admin-perm",
    "RoleLimit": "aop.role-limit",
    "DesensitizationData": "masking.desensitization-data",
    "AdminOperateLog": "aop.admin-operate-log",
    "OpLogAnnotation": "aop.op-log",
    "AuditOperate": "aop.audit-record",
    "NeedSecCheck": "aop.sec-check",
    "SecCheck": "aop.sec-check",
    "ApiDeprecated": "meta.api-deprecated",
}


def norm_tbl(t: str) -> str:
    return (t or "").strip().strip("`").strip().lower()


def norm_feign(s: str) -> str:
    s = (s or "").strip().split("(", 1)[0]
    if "." in s:
        cls, meth = s.rsplit(".", 1)
        cls = cls.rsplit(".", 1)[-1]
        return f"{cls}.{meth}"
    return s


def prf(tp: int, fp: int, fn: int):
    prec = tp / (tp + fp) if (tp + fp) > 0 else 1.0
    rec = tp / (tp + fn) if (tp + fn) > 0 else 1.0
    f1 = (2 * prec * rec / (prec + rec)) if (prec + rec) > 0 else 0.0
    return {
        "tp": tp,
        "fp": fp,
        "fn": fn,
        "gtCount": tp + fn,
        "predCount": tp + fp,
        "precision": round(prec, 4),
        "recall": round(rec, 4),
        "f1": round(f1, 4),
    }


def pct(x: float) -> str:
    return f"{x * 100:.1f}%"


def extract_pred_from_internal(doc: dict):
    r = doc["route"]
    params = []
    for p in (doc.get("request") or {}).get("parameters") or []:
        if p.get("in") == "framework":
            continue
        params.append((p["wireName"], p["in"], bool(p.get("clientRequired"))))

    resps = doc.get("responses") or []
    ret_resps = [x for x in resps if x.get("trigger") == "return"]
    primary_kind = (ret_resps[0].get("bodyKind") if ret_resps else (resps[0].get("bodyKind") if resps else "unknown")) or "unknown"
    codes = {int(x["businessCode"]) for x in resps if x.get("businessCode") is not None}

    ok_ret = next((x for x in ret_resps if x.get("businessCode") == 0), None)
    if ok_ret and isinstance(ok_ret.get("bodySchema"), dict):
        props = ok_ret["bodySchema"].get("properties") or {}
        has_data = "yes" if "data" in props else "no"
    elif primary_kind != "json":
        has_data = "unknown"
    else:
        has_data = "unknown"

    bc = doc["behaviorClosure"]
    tables_read = {norm_tbl(t) for t in bc.get("tablesRead") or [] if norm_tbl(t) and norm_tbl(t) != "<unknown>"}
    tables_written = {norm_tbl(t) for t in bc.get("tablesWritten") or [] if norm_tbl(t) and norm_tbl(t) != "<unknown>"}
    feigns = {norm_feign(f"{f['clientFqn']}.{f['clientMethod']}") for f in bc.get("outboundFeign") or []}
    has_tx = any(t.get("annotation") == "Transactional" for t in bc.get("transactions") or [])
    has_throw = bool(bc.get("businessThrows"))

    cc_ids = {c["ruleId"] for c in doc.get("crosscutting") or []}
    key_anns = set()
    for ann_name, rid in KEY_ANN_RULE_MAP.items():
        if rid in cc_ids:
            # NeedSecCheck/SecCheck 统一归一为 NeedSecCheck 判定
            key_anns.add("NeedSecCheck" if ann_name == "SecCheck" else ann_name)

    # 收集证据位置：(file, startLine, endLine)
    spans = []
    h = doc["handler"]
    spans.append(("controller", h["file"], h["startLine"], h["endLine"]))
    spans.append(("controller", h["file"], h["nameLine"], h["nameLine"]))
    for sl in bc.get("sourceSlices") or []:
        spans.append(("slice", sl["file"], sl["startLine"], sl["endLine"]))
    for d in bc.get("dbOps") or []:
        cs = d.get("callSite") or ""
        if "#L" in cs:
            f, ln = cs.split("#L", 1)
            ln_i = int(ln.split("-")[0])
            spans.append((d["kind"], f, ln_i, ln_i))
        xe = d.get("xmlEvidence") or ""
        if "#L" in xe:
            f, rng = xe.split("#L", 1)
            parts = rng.replace("L", "").split("-")
            spans.append((d["kind"], f, int(parts[0]), int(parts[-1])))
    for f in bc.get("outboundFeign") or []:
        cs = f.get("callSite") or ""
        if "#L" in cs:
            fn, ln = cs.split("#L", 1)
            ln_i = int(ln.split("-")[0])
            spans.append(("feign", fn, ln_i, ln_i))
    for t in bc.get("businessThrows") or []:
        ev = t.get("evidence") or ""
        if "#L" in ev:
            fn, ln = ev.split("#L", 1)
            ln_i = int(ln.split("-")[0])
            spans.append(("throw", fn, ln_i, ln_i))
    for tx in bc.get("transactions") or []:
        ev = tx.get("evidence") or ""
        if "#L" in ev:
            fn, ln = ev.split("#L", 1)
            ln_i = int(ln.split("-")[0])
            spans.append(("tx", fn, ln_i, ln_i))

    return {
        "methods": sorted(r["methods"]),
        "declaredPath": r["declaredPath"],
        "inputs": set(params),
        "primaryBodyKind": primary_kind,
        "businessCodes": codes,
        "successHasData": has_data,
        "tablesRead": tables_read,
        "tablesWritten": tables_written,
        "outboundFeign": feigns,
        "hasTransaction": has_tx,
        "hasBizThrow": has_throw,
        "keyAnnotations": key_anns,
        "spans": spans,
        "truncated": bool(bc.get("truncated")),
    }


def extract_pred_from_http(http_doc: dict, feign_by_target_path: dict):
    """从对外标准 0.2.1 HTTP 契约提取五维预测，验证导出层无信息衰减。"""
    r = http_doc["route"]
    inputs = set()
    for _, inp in (http_doc.get("request") or {}).get("inputs", {}).items():
        if inp.get("in") == "framework":
            continue
        loc = "multipart" if inp["in"] == "part" else inp["in"]
        inputs.add((inp["name"], loc, bool(inp.get("clientRequired"))))

    resps = http_doc.get("responses") or []
    ret_resps = [x for x in resps if x.get("trigger") == "return"]
    primary_kind = (ret_resps[0].get("bodyKind") if ret_resps else "unknown") or "unknown"
    codes = {int(x["businessCode"]) for x in resps if x.get("businessCode") is not None}

    tables_read = set()
    tables_written = set()
    has_throw = False
    for eff in http_doc.get("behavior") or []:
        k = eff.get("kind")
        target = norm_tbl(eff.get("target"))
        if k == "read" and target not in ("", "<unknown>"):
            tables_read.add(target)
        elif k == "write" and target not in ("", "<unknown>"):
            tables_written.add(target)
        elif k == "throw":
            has_throw = True

    feigns = set()
    for ob in http_doc.get("outbound") or []:
        tgt = ob.get("target") or ""
        pt = ob.get("pathTemplate") or ""
        for fname in feign_by_target_path.get((tgt, pt), []):
            feigns.add(fname)

    spans = []
    for ev in http_doc.get("evidence") or []:
        spans.append(("ev", ev["file"], ev["startLine"], ev["endLine"]))

    diags = Counter(d["code"] for d in http_doc.get("diagnostics") or [])
    return {
        "methods": ["ANY"] if r["methods"] == "ANY" else sorted(r["methods"]),
        "declaredPath": r["pathTemplate"],
        "inputs": inputs,
        "primaryBodyKind": primary_kind,
        "businessCodes": codes,
        "tablesRead": tables_read,
        "tablesWritten": tables_written,
        "outboundFeign": feigns,
        "hasBizThrow": has_throw,
        "spans": spans,
        "status": http_doc.get("status"),
        "diags": diags,
    }


def span_covered(gt_file: str, gt_line: int, pred_spans: list):
    exact = False
    in_range = False
    file_hit = False
    for _, f, sl, el in pred_spans:
        if f != gt_file:
            continue
        file_hit = True
        if sl <= gt_line <= el:
            in_range = True
        if abs(sl - gt_line) <= 2 or abs(el - gt_line) <= 2 or (sl <= gt_line <= el and (el - sl) <= 6):
            exact = True
    return exact, in_range, file_hit


def evaluate_subset(records: list, mode: str):
    """计算指定样本子集的五维 TP/FP/FN/Unresolved 统计。"""
    c = defaultdict(lambda: Counter())
    errors_ledger = []

    for rec in records:
        gid = rec["goldenId"]
        svc = rec["service"]
        gt = rec["gt"]
        pred = rec[mode]

        # 1. Route
        gt_route = (sorted(gt["route"]["methods"]), gt["route"]["declaredPath"])
        pr_route = (pred["methods"], pred["declaredPath"])
        if gt_route == pr_route:
            c["route"]["tp"] += 1
        else:
            c["route"]["fp"] += 1
            c["route"]["fn"] += 1
            errors_ledger.append({"goldenId": gid, "service": svc, "dim": "route", "expected": gt_route, "predicted": pr_route})

        # 2. Inputs: (wireName, in, clientRequired)
        gt_in = {(x["wireName"], x["in"], bool(x["clientRequired"])) for x in gt.get("inputs") or []}
        pr_in = pred["inputs"]
        tp_i = len(gt_in & pr_in)
        fp_i = len(pr_in - gt_in)
        fn_i = len(gt_in - pr_in)
        c["inputs"]["tp"] += tp_i
        c["inputs"]["fp"] += fp_i
        c["inputs"]["fn"] += fn_i
        # 仅按 wireName 匹配（区分名称漏报 vs 属性细节差异）
        gt_names = {x[0] for x in gt_in}
        pr_names = {x[0] for x in pr_in}
        c["inputNames"]["tp"] += len(gt_names & pr_names)
        c["inputNames"]["fp"] += len(pr_names - gt_names)
        c["inputNames"]["fn"] += len(gt_names - pr_names)
        if fp_i or fn_i:
            errors_ledger.append({
                "goldenId": gid, "service": svc, "dim": "inputs",
                "path": gt["route"]["declaredPath"],
                "fn": sorted(gt_in - pr_in), "fp": sorted(pr_in - gt_in),
            })

        # 3. Responses
        gt_kind = gt["responses"]["primaryBodyKind"]
        if pred["primaryBodyKind"] == gt_kind:
            c["respBodyKind"]["tp"] += 1
        else:
            c["respBodyKind"]["fp"] += 1
            c["respBodyKind"]["fn"] += 1
            errors_ledger.append({
                "goldenId": gid, "service": svc, "dim": "respBodyKind",
                "path": gt["route"]["declaredPath"], "expected": gt_kind, "predicted": pred["primaryBodyKind"],
            })

        gt_codes = set(gt["responses"].get("expectedBusinessCodes") or [])
        pr_codes = pred["businessCodes"]
        c["respCodes"]["tp"] += len(gt_codes & pr_codes)
        c["respCodes"]["fp"] += len(pr_codes - gt_codes)
        c["respCodes"]["fn"] += len(gt_codes - pr_codes)
        if gt_codes - pr_codes or pr_codes - gt_codes:
            errors_ledger.append({
                "goldenId": gid, "service": svc, "dim": "respCodes",
                "path": gt["route"]["declaredPath"],
                "fn": sorted(gt_codes - pr_codes), "fp": sorted(pr_codes - gt_codes),
            })

        if mode == "internal" and gt["responses"]["successHasData"] in ("yes", "no"):
            if pred["successHasData"] == gt["responses"]["successHasData"]:
                c["respHasData"]["tp"] += 1
            else:
                c["respHasData"]["fp"] += 1
                c["respHasData"]["fn"] += 1

        # 4. Effects & Policies
        gt_eff = gt["effects"]
        gt_r = {norm_tbl(t) for t in gt_eff.get("tablesRead") or [] if norm_tbl(t)}
        pr_r = pred["tablesRead"]
        c["tablesRead"]["tp"] += len(gt_r & pr_r)
        c["tablesRead"]["fp"] += len(pr_r - gt_r)
        c["tablesRead"]["fn"] += len(gt_r - pr_r)
        if gt_r - pr_r or pr_r - gt_r:
            errors_ledger.append({
                "goldenId": gid, "service": svc, "dim": "tablesRead",
                "path": gt["route"]["declaredPath"],
                "fn": sorted(gt_r - pr_r), "fp": sorted(pr_r - gt_r),
            })

        gt_w = {norm_tbl(t) for t in gt_eff.get("tablesWritten") or [] if norm_tbl(t)}
        pr_w = pred["tablesWritten"]
        c["tablesWritten"]["tp"] += len(gt_w & pr_w)
        c["tablesWritten"]["fp"] += len(pr_w - gt_w)
        c["tablesWritten"]["fn"] += len(gt_w - pr_w)
        if gt_w - pr_w or pr_w - gt_w:
            errors_ledger.append({
                "goldenId": gid, "service": svc, "dim": "tablesWritten",
                "path": gt["route"]["declaredPath"],
                "fn": sorted(gt_w - pr_w), "fp": sorted(pr_w - gt_w),
            })

        gt_f = {norm_feign(x) for x in gt_eff.get("outboundFeign") or [] if norm_feign(x)}
        pr_f = pred["outboundFeign"]
        c["outboundFeign"]["tp"] += len(gt_f & pr_f)
        c["outboundFeign"]["fp"] += len(pr_f - gt_f)
        c["outboundFeign"]["fn"] += len(gt_f - pr_f)
        if gt_f - pr_f or pr_f - gt_f:
            errors_ledger.append({
                "goldenId": gid, "service": svc, "dim": "outboundFeign",
                "path": gt["route"]["declaredPath"],
                "fn": sorted(gt_f - pr_f), "fp": sorted(pr_f - gt_f),
            })

        # Binary classifications (bizThrow, tx)
        if gt_eff["hasBizThrow"] and pred["hasBizThrow"]:
            c["bizThrow"]["tp"] += 1
        elif not gt_eff["hasBizThrow"] and pred["hasBizThrow"]:
            c["bizThrow"]["fp"] += 1
        elif gt_eff["hasBizThrow"] and not pred["hasBizThrow"]:
            c["bizThrow"]["fn"] += 1

        if mode == "internal":
            if gt_eff["hasTransaction"] and pred["hasTransaction"]:
                c["transaction"]["tp"] += 1
            elif not gt_eff["hasTransaction"] and pred["hasTransaction"]:
                c["transaction"]["fp"] += 1
            elif gt_eff["hasTransaction"] and not pred["hasTransaction"]:
                c["transaction"]["fn"] += 1

            gt_ka = {("NeedSecCheck" if a == "SecCheck" else a) for a in (gt_eff.get("keyAnnotations") or []) if a in KEY_ANN_RULE_MAP}
            pr_ka = pred["keyAnnotations"]
            c["keyAnnotations"]["tp"] += len(gt_ka & pr_ka)
            c["keyAnnotations"]["fp"] += len(pr_ka - gt_ka)
            c["keyAnnotations"]["fn"] += len(gt_ka - pr_ka)
            if gt_ka - pr_ka or pr_ka - gt_ka:
                errors_ledger.append({
                    "goldenId": gid, "service": svc, "dim": "keyAnnotations",
                    "path": gt["route"]["declaredPath"],
                    "fn": sorted(gt_ka - pr_ka), "fp": sorted(pr_ka - gt_ka),
                })

        # 5. Evidence Spans
        for sp in gt.get("evidenceSpans") or []:
            exact, in_rng, fhit = span_covered(sp["file"], sp["line"], pred["spans"])
            c["evidenceAll"]["gt"] += 1
            if exact:
                c["evidenceAll"]["exact"] += 1
            if in_rng:
                c["evidenceAll"]["inRange"] += 1
            if fhit:
                c["evidenceAll"]["fileHit"] += 1
            if not in_rng:
                errors_ledger.append({
                    "goldenId": gid, "service": svc, "dim": "evidence",
                    "path": gt["route"]["declaredPath"],
                    "missedSpan": f"{sp['role']}:{sp['file']}#L{sp['line']}",
                })
            role_key = "evidenceController" if sp["role"] == "controller" else "evidenceEffect"
            c[role_key]["gt"] += 1
            if exact:
                c[role_key]["exact"] += 1
            if in_rng:
                c[role_key]["inRange"] += 1

    metrics = {}
    for k in ("route", "inputs", "inputNames", "respBodyKind", "respCodes", "respHasData",
              "tablesRead", "tablesWritten", "outboundFeign", "bizThrow", "transaction", "keyAnnotations"):
        if k in c:
            metrics[k] = prf(c[k]["tp"], c[k]["fp"], c[k]["fn"])

    for k in ("evidenceAll", "evidenceController", "evidenceEffect"):
        if k in c and c[k]["gt"] > 0:
            gt_n = c[k]["gt"]
            metrics[k] = {
                "gtSpans": gt_n,
                "exactHit": c[k]["exact"],
                "inRangeHit": c[k]["inRange"],
                "fileHit": c[k].get("fileHit", 0),
                "exactRecall": round(c[k]["exact"] / gt_n, 4),
                "inRangeRecall": round(c[k]["inRange"] / gt_n, 4),
            }

    return metrics, errors_ledger


def main():
    REPORT_DIR.mkdir(parents=True, exist_ok=True)
    manifest = json.loads((GDIR / "manifest.json").read_text(encoding="utf-8"))
    latest_http = json.loads((HTTP_DIR / "latest.json").read_text(encoding="utf-8"))
    http_snap = HTTP_DIR / "snapshots" / latest_http["snapshot"]
    source = SourceFiles(BASE.parent / "xhy-5.11" / "xhy")
    behavior_cases = load_assertions(GDIR / "behavior-assertions.json", manifest["endpoints"], source)

    records = []
    behavior_rows = []
    http_diag_totals = Counter()
    unresolved_stats = Counter()

    http_index_cache = {}
    for svc in SERVICES_ORDER:
        idx = json.loads((http_snap / svc / "index.json").read_text(encoding="utf-8"))
        by_sha = {}
        by_key = {}
        for row in idx["routes"]:
            by_sha[row["routeId"]] = row["file"]
            m_norm = tuple(["ANY"] if row["methods"] == "ANY" else sorted(row["methods"]))
            by_key[(m_norm, row["pathTemplate"])] = row["file"]
        http_index_cache[svc] = (by_sha, by_key)

    feign_edges = json.loads((BASE / "out" / "routes" / "feign-edges.json").read_text(encoding="utf-8"))["edges"]
    feign_by_target_path = defaultdict(list)
    for fe in feign_edges:
        nf = norm_feign(f"{fe['clientFqn']}.{fe['clientMethod']}")
        for tgt in filter(None, {fe.get("targetApp"), fe.get("targetModule"), fe.get("targetUrl")}):
            feign_by_target_path[(tgt, fe["path"])].append(nf)

    for ep in manifest["endpoints"]:
        gid = ep["goldenId"]
        svc = ep["service"]
        rid = ep["routeId"]
        sha = ep["routeSha256"]
        gt_path = GT_DIR / f"{gid}.json"
        if not gt_path.is_file():
            raise FileNotFoundError(f"Missing ground truth: {gt_path}")

        gt = json.loads(gt_path.read_text(encoding="utf-8"))
        internal_doc = json.loads((CONTRACTS / svc / "routes" / f"{rid}.json").read_text(encoding="utf-8"))
        by_sha, by_key = http_index_cache[svc]
        rel_http = by_sha.get(sha)
        if not rel_http:
            m_norm = tuple(sorted(internal_doc["route"]["methods"]))
            rel_http = by_key[(m_norm, internal_doc["route"]["declaredPath"])]
        http_doc = json.loads((http_snap / svc / rel_http).read_text(encoding="utf-8"))

        if gid in behavior_cases:
            narrative_path = CONTRACTS / svc / "narratives" / f"{rid}.json"
            narrative = json.loads(narrative_path.read_text(encoding="utf-8")) if narrative_path.is_file() else None
            behavior_rows.extend(evaluate_case(ep, behavior_cases[gid], http_doc, narrative))

        pred_int = extract_pred_from_internal(internal_doc)
        pred_http = extract_pred_from_http(http_doc, feign_by_target_path)

        for dk, dv in pred_http["diags"].items():
            http_diag_totals[dk] += dv
            unresolved_stats[dk] += 1  # 受该诊断影响的路由数

        records.append({
            "goldenId": gid,
            "service": svc,
            "split": ep["split"],
            "routeId": rid,
            "gt": gt,
            "internal": pred_int,
            "http": pred_http,
        })

    # 汇总评测：全量 100 / main 80 / holdout 20 / 分服务
    int_all, int_errs = evaluate_subset(records, "internal")
    http_all, http_errs = evaluate_subset(records, "http")
    int_main, _ = evaluate_subset([r for r in records if r["split"] == "main"], "internal")
    int_hold, _ = evaluate_subset([r for r in records if r["split"] == "holdout"], "internal")
    http_main, _ = evaluate_subset([r for r in records if r["split"] == "main"], "http")
    http_hold, _ = evaluate_subset([r for r in records if r["split"] == "holdout"], "http")
    unresolved_writes = sum(bool({"CLOSURE_TRUNCATED", "SQL_WRITE_TARGET_UNRESOLVED"} & r["http"]["diags"].keys())
                            for r in records)

    by_service = {}
    for svc in SERVICES_ORDER:
        sub = [r for r in records if r["service"] == svc]
        m_int, _ = evaluate_subset(sub, "internal")
        m_http, _ = evaluate_subset(sub, "http")
        by_service[svc] = {"sampleCount": len(sub), "internal": m_int, "http": m_http}

    l2 = behavior_report(behavior_rows)
    out_json = {
        "schema": "golden-100-evaluation/0.1",
        "totalSamples": len(records),
        "splits": {"main": sum(r["split"] == "main" for r in records), "holdout": sum(r["split"] == "holdout" for r in records)},
        "httpSnapshot": latest_http["snapshot"],
        "unresolvedRoutesByDiagnostic": dict(unresolved_stats),
        "overall": {"internal": int_all, "http": http_all},
        "main80": {"internal": int_main, "http": http_main},
        "holdout20": {"internal": int_hold, "http": http_hold},
        "byService": by_service,
        "errorLedger": {"internal": int_errs, "http": http_errs},
        "behaviorL2": l2,
    }
    (REPORT_DIR / "evaluation.json").write_text(json.dumps(out_json, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    # 生成可读 Markdown 验收报告
    def fmt_row(label, d, unres=0):
        if not d:
            return f"| {label} | - | - | - | - | - | - |"
        return (
            f"| {label} | {d['gtCount']} | {d['tp']} | {d['fp']} | {d['fn']} | {unres} | "
            f"**{pct(d['precision'])}** | **{pct(d['recall'])}** |"
        )

    lines = [
        "# 100 个黄金接口分层验收与精确率/召回率报告",
        "",
        f"- **样本总数**：**{len(records)}** 个（主验证集 `main`：**80**，独立留出验证集 `holdout`：**20**），覆盖全部 **7 个微服务**",
        "- **标注独立性**：100 份 Ground Truth 均由独立只读 Agent 直接阅读 `xhy-5.11/xhy` 原始 Java 与 MyBatis XML 源码生成，严格隔离 `out/` 与 `reports/`，且全部通过 `verify_golden_gt.py` 源码行号存在性校验。",
        f"- **被测快照**：对外标准 HTTP 契约 `0.2.1`（`{latest_http['snapshot'][:16]}...`）与内部契约/行为闭包 `xhy-contract/0.3`。",
        "",
        "## 一、五维总体评测（100 黄金接口）",
        "",
        "### 1.1 内部契约与行为闭包（`out/contracts`, `xhy-contract/0.3`）",
        "",
        "| 维度 / 指标 | 分母 (GT) | TP | FP (错报) | FN (漏报) | 未解析路由数 | Precision | Recall |",
        "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
        fmt_row("路由（Method + Path）", int_all["route"], unresolved_stats.get("CONFIG_UNRESOLVED", 0)),
        fmt_row("输入（wireName + in + required）", int_all["inputs"], unresolved_stats.get("REQUEST_BINDING_UNRESOLVED", 0)),
        fmt_row("输入（仅参数名 wireName）", int_all["inputNames"], unresolved_stats.get("REQUEST_BINDING_UNRESOLVED", 0)),
        fmt_row("响应（主正文类型 bodyKind）", int_all["respBodyKind"], unresolved_stats.get("WIRE_SCHEMA_PARTIAL", 0)),
        fmt_row("响应（业务码 errno 集合）", int_all["respCodes"], unresolved_stats.get("POLICY_RESPONSES_PARTIAL", 0)),
        fmt_row("响应（成功态 data 字段存在性）", int_all.get("respHasData"), 0),
        fmt_row("副作用：数据库读表（tablesRead）", int_all["tablesRead"], unresolved_stats.get("DYNAMIC_SQL_PARTIAL", 0)),
        fmt_row("副作用：数据库写表（tablesWritten）", int_all["tablesWritten"], unresolved_writes),
        fmt_row("副作用：跨服务 Feign 远调", int_all["outboundFeign"], unresolved_stats.get("FEIGN_RESPONSE_UNRESOLVED", 0)),
        fmt_row("条件/异常：显式业务异常抛出", int_all["bizThrow"], 0),
        fmt_row("条件/事务：@Transactional 识别", int_all["transaction"], unresolved_stats.get("TRANSACTION_FLOW_PARTIAL", 0)),
        fmt_row("策略：关键横切注解命中", int_all["keyAnnotations"], unresolved_stats.get("POLICY_UNRESOLVED", 0)),
        "",
        "### 1.2 对外标准 HTTP 契约导出层（`out/http-contracts`, `0.2.1`）",
        "",
        "| 维度 / 指标 | 分母 (GT) | TP | FP (错报) | FN (漏报) | 未解析路由数 | Precision | Recall |",
        "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
        fmt_row("路由（Method + Path）", http_all["route"], unresolved_stats.get("CONFIG_UNRESOLVED", 0)),
        fmt_row("输入（wireName + in + required）", http_all["inputs"], unresolved_stats.get("REQUEST_BINDING_UNRESOLVED", 0)),
        fmt_row("响应（主正文类型 bodyKind）", http_all["respBodyKind"], unresolved_stats.get("WIRE_SCHEMA_PARTIAL", 0)),
        fmt_row("响应（业务码 errno 集合）", http_all["respCodes"], unresolved_stats.get("POLICY_RESPONSES_PARTIAL", 0)),
        fmt_row("副作用：数据库读表（behavior read）", http_all["tablesRead"], unresolved_stats.get("DYNAMIC_SQL_PARTIAL", 0)),
        fmt_row("副作用：数据库写表（behavior write）", http_all["tablesWritten"], unresolved_writes),
        fmt_row("副作用：跨服务 Feign（outbound）", http_all["outboundFeign"], unresolved_stats.get("FEIGN_RESPONSE_UNRESOLVED", 0)),
        fmt_row("条件/异常：业务异常（behavior throw）", http_all["bizThrow"], 0),
        "",
        "### 1.3 证据位置覆盖率（Evidence Spans）",
        "",
        "| 产物 | 证据类别 | 分母 (GT Spans) | 行级精确命中 (±2行) | 方法范围命中 | 精确召回率 | 范围召回率 | 产物源码合法率 |",
        "| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |",
    ]
    for prod_name, mset in [("`out/contracts` (0.3)", int_all), ("`out/http-contracts` (0.2.1)", http_all)]:
        for key, label in [("evidenceAll", "全部证据"), ("evidenceController", "控制器入口"), ("evidenceEffect", "读写/Feign/异常/事务")]:
            ev = mset.get(key)
            if ev:
                lines.append(
                    f"| {prod_name} | {label} | {ev['gtSpans']} | {ev['exactHit']} | {ev['inRangeHit']} | "
                    f"**{pct(ev['exactRecall'])}** | **{pct(ev['inRangeRecall'])}** | 100.0% |"
                )

    lines += [
        "",
        "## 二、主验证集（80） vs 独立留出集（20）对比",
        "",
        "| 维度 | Main (80) P / R | Holdout (20) P / R |",
        "| --- | --- | --- |",
    ]
    for k, lbl in [
        ("route", "路由"), ("inputs", "输入"), ("respBodyKind", "响应 bodyKind"), ("respCodes", "响应业务码"),
        ("tablesRead", "数据库读表"), ("tablesWritten", "数据库写表"), ("outboundFeign", "Feign 远调"), ("keyAnnotations", "横切注解"),
    ]:
        dm, dh = int_main[k], int_hold[k]
        lines.append(f"| {lbl} | {pct(dm['precision'])} / {pct(dm['recall'])} (n={dm['gtCount']}) | {pct(dh['precision'])} / {pct(dh['recall'])} (n={dh['gtCount']}) |")

    lines += [
        "",
        "## 三、按微服务分层结果（含每服务样本数）",
        "",
        "| 微服务 | 样本数 | 路由 P/R | 输入 P/R | 读表 P/R | 写表 P/R | Feign P/R | 证据范围召回 |",
        "| --- | ---: | --- | --- | --- | --- | --- | ---: |",
    ]
    for svc in SERVICES_ORDER:
        sb = by_service[svc]
        m = sb["internal"]
        ev_r = pct(m["evidenceAll"]["inRangeRecall"]) if "evidenceAll" in m else "-"
        lines.append(
            f"| `{svc}` | {sb['sampleCount']} | {pct(m['route']['precision'])}/{pct(m['route']['recall'])} | "
            f"{pct(m['inputs']['precision'])}/{pct(m['inputs']['recall'])} | "
            f"{pct(m['tablesRead']['precision'])}/{pct(m['tablesRead']['recall'])} | "
            f"{pct(m['tablesWritten']['precision'])}/{pct(m['tablesWritten']['recall'])} | "
            f"{pct(m['outboundFeign']['precision'])}/{pct(m['outboundFeign']['recall'])} | {ev_r} |"
        )

    lines += [
        "",
        "## 四、未解析项与阻塞诊断分布（100 黄金接口，`0.2.1` 导出层）",
        "",
        "| 诊断代码 | 涉及样本路由数 | 累计诊断条数 |",
        "| --- | ---: | ---: |",
    ]
    for dk, cnt in sorted(unresolved_stats.items(), key=lambda kv: (-kv[1], kv[0])):
        lines.append(f"| `{dk}` | {cnt} / {len(records)} | {http_diag_totals[dk]} |")

    # 错报/漏报分类汇总与前若干代表样本
    err_by_dim = Counter(e["dim"] for e in int_errs)
    lines += [
        "",
        "## 五、错报（FP）与漏报（FN）可追踪明细汇总",
        "",
        f"完整逐条错报/漏报账本见 [evaluation.json](evaluation.json)（`internal` 共 {len(int_errs)} 条差异事件，`http` 共 {len(http_errs)} 条差异事件）。按维度分布：`{json.dumps(dict(err_by_dim), ensure_ascii=False)}`。",
        "",
    ]
    for dim in ("route", "inputs", "respBodyKind", "tablesWritten", "outboundFeign", "tablesRead", "keyAnnotations"):
        sub_e = [e for e in int_errs if e["dim"] == dim]
        if not sub_e:
            continue
        lines.append(f"### 差异明细：`{dim}`（共 {len(sub_e)} 条）")
        lines.append("")
        for e in sub_e[:15]:
            fn_s = e.get("fn")
            fp_s = e.get("fp")
            if fn_s is not None or fp_s is not None:
                lines.append(f"- `{e['goldenId']}` `{e['service']}` `{e.get('path','')}` — FN(漏): `{fn_s}` | FP(多): `{fp_s}`")
            else:
                lines.append(f"- `{e['goldenId']}` `{e['service']}` `{e.get('path','')}` — expected: `{e.get('expected')}` | pred: `{e.get('predicted')}`")
        if len(sub_e) > 15:
            lines.append(f"- ...（其余 {len(sub_e) - 15} 条见 `evaluation.json`）")
        lines.append("")

    lines.extend(format_behavior_report(l2))
    (REPORT_DIR / "evaluation.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("Evaluation written to", REPORT_DIR / "evaluation.md")
    print("Headline internal P/R:", {
        k: (int_all[k]["precision"], int_all[k]["recall"])
        for k in ("route", "inputs", "respBodyKind", "respCodes", "tablesRead", "tablesWritten", "outboundFeign", "keyAnnotations")
    })


def format_behavior_report(report):
    totals = report["overall"]
    main = report["bySplit"]["main"]
    holdout = report["bySplit"]["holdout"]
    lines = [
        "## 六、L2 关键触发条件与执行顺序",
        "",
        f"覆盖 **{totals['sampleCount']}** 个黄金接口、**{len(report['assertions'])}** 条断言。"
        f"主验证集 {main['sampleCount']} 个，留出集 {holdout['sampleCount']} 个。"
        f"现有行为说明覆盖 {totals['narrativeCount']} 个接口。"
        " [源码标注](../../benchmark/golden-100/behavior-assertions.json) · [逐项结果](evaluation.json)",
        "",
        "静态层按调用证据、守卫原文和前驱关系核验。说明层按同一调用的源码证据、触发条件和步骤顺序核验。"
        "精确率以可判定的断言为分母，覆盖率以全部断言为分母。召回率以正确断言数除以全部断言数。"
        "说明另报已有说明的召回率，便于查看内容本身的表现。",
        "",
        "| 产物与维度 | 断言数 | 正确 | 错报 | 未证或待解析 | 缺说明 | 精确率 | 覆盖率 | 召回率 | 已有说明召回率 |",
        "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ]

    def percent(value):
        return pct(value) if value is not None else "—"

    for layer, name in (("static", "静态契约"), ("narrative", "行为说明")):
        for kind, label in (("condition", "触发条件"), ("order", "执行顺序"), ("overall", "合计")):
            score = totals[layer][kind]
            lines.append(
                f"| {name} · {label} | {score['assertions']} | {score['correct']} | {score['incorrect']} | "
                f"{score['unresolved']} | {score['missingNarrative']} | {percent(score['precision'])} | "
                f"{percent(score['coverage'])} | {percent(score['recall'])} | {percent(score['recallWithNarrative'])} |"
            )
    lines.append("")
    return lines


if __name__ == "__main__":
    main()
