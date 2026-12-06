"""为指定路由（首批样本 / 指定服务 / 复杂度 / Canary L2-30 试跑集）生成紧凑的 LLM 行为说明上下文包。

每个包（bundleSchema: llm-behavior-bundle/0.2）包含：
  1. 接口契约摘要（方法、路径、入参分类、访问边界 authLevel 与 authEvidence、带源码证据的横切规则 keyCrosscutting、带全局异常处理/ResponseUtil 证据的响应分支 responses）
  2. 静态确定性行为事实（DB 读写表与 SQL 证据、Feign 跨服务边、业务异常、事务/事件）
  3. 精确带行号的 Java 源码切片（Controller + 核心 Service/DAO 方法）

输出：
  - 常规模式：out/llm-bundles/<service>/<routeId>.json + out/llm-bundles/manifest.json
  - Canary L2 试跑集（--canary-l2）：out/llm-bundles/canary-l2-30/<service>/<routeId>.json + out/llm-bundles/canary-l2-30/manifest.json
"""
import argparse
import json
import re
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
REPO = BASE.parent / "xhy-5.11" / "xhy"
CONTRACTS = BASE / "out" / "contracts"
BUNDLES = BASE / "out" / "llm-bundles"
RULES_MERGED = BASE / "out" / "rules-merged.json"
GOLDEN_MANIFEST = BASE / "benchmark" / "golden-100" / "manifest.json"
GOLDEN_BEHAVIOR = BASE / "benchmark" / "golden-100" / "behavior-assertions.json"

SERVICES = [
    "xhy-api", "xhy-super-admin", "xhy-declare-service", "xhy-info-service",
    "xhy-open-api", "xhy-resource-service", "xhy-es",
]

PILOT_SPEC = [
    ("xhy-declare-service", "/markLeader"),
    ("xhy-api", "WxUserPointController#getPointActiveList"),
    ("xhy-api", "/offerPreview"),
    ("xhy-super-admin", "SuperAdminOrderController#export"),
    ("xhy-super-admin", "/eventCallback"),
    ("xhy-info-service", "/articleOrNewsList"),
    ("xhy-declare-service", "/expertStat"),
]

SPAN_RE = re.compile(r"([A-Za-z0-9_./-]+\.[A-Za-z0-9]+)#L(\d+)(?:-L?(\d+))?")

GLOBE_EX = "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java"
RESP_UTIL = "xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java"

GLOBAL_RESPONSE_EVIDENCE = {
    ("binding", 443): [
        f"{GLOBE_EX}#L62-L66",
        f"{GLOBE_EX}#L73-L76",
        f"{RESP_UTIL}#L83-L85",
    ],
    ("binding", 445): [
        f"{GLOBE_EX}#L95-L97",
        f"{RESP_UTIL}#L91-L93",
    ],
    ("exception", 426): [
        f"{GLOBE_EX}#L125-L127",
        f"{RESP_UTIL}#L99-L101",
    ],
    ("exception", 447): [
        f"{GLOBE_EX}#L77-L84",
        f"{GLOBE_EX}#L102-L109",
    ],
    ("exception", 401): [
        f"{GLOBE_EX}#L118-L130",
        f"{RESP_UTIL}#L79-L81",
    ],
    ("exception", 449): [
        f"{GLOBE_EX}#L118-L123",
    ],
    ("exception", 534): [
        f"{GLOBE_EX}#L141-L145",
    ],
    ("return", 0): [
        f"{RESP_UTIL}#L7-L20",
    ],
    ("return", 443): [
        f"{RESP_UTIL}#L83-L85",
    ],
    ("return", 445): [
        f"{RESP_UTIL}#L91-L93",
    ],
    ("return", 426): [
        f"{RESP_UTIL}#L99-L101",
    ],
    ("return", 401): [
        f"{RESP_UTIL}#L79-L81",
    ],
}

_FILE_CACHE = {}
_RULE_MAP_CACHE = None


def _read_lines(rel_file: str) -> list:
    if rel_file not in _FILE_CACHE:
        p = REPO / rel_file
        _FILE_CACHE[rel_file] = p.read_text(encoding="utf-8-sig", errors="replace").splitlines() if p.is_file() else []
    return _FILE_CACHE[rel_file]


def _is_valid_span(span: str) -> bool:
    m = SPAN_RE.fullmatch(span.strip())
    if not m:
        return False
    rel_file, s, e = m.group(1), int(m.group(2)), int(m.group(3) or m.group(2))
    lines = _read_lines(rel_file)
    return bool(lines) and 1 <= s <= e <= len(lines)


def _extract_spans(text: str) -> list:
    out = []
    for m in SPAN_RE.finditer(text or ""):
        span = m.group(0)
        if _is_valid_span(span) and span not in out:
            out.append(span)
    return out


def load_rules_map() -> dict:
    global _RULE_MAP_CACHE
    if _RULE_MAP_CACHE is not None:
        return _RULE_MAP_CACHE
    rmap = {}
    if RULES_MERGED.is_file():
        for rule in json.loads(RULES_MERGED.read_text(encoding="utf-8")):
            rmap[rule["id"]] = rule
    _RULE_MAP_CACHE = rmap
    return rmap


def rule_evidence_for_service(rule_id: str, service: str) -> list:
    """Return verified file#Lx[-Ly] evidence spans for a crosscutting rule in the given service.
    Never falls back to another microservice's registration/evidence file."""
    rule = load_rules_map().get(rule_id)
    if not rule:
        return []
    other_svcs = tuple(f"{s}/" for s in SERVICES if s != service)
    reg_spans = _extract_spans(rule.get("registration") or "")
    # Prefer service-specific registration span + shared (non-other-service) registration spans
    picked = []
    for sp in reg_spans:
        f = sp.split("#", 1)[0]
        if f.startswith(f"{service}/") or not f.startswith(other_svcs):
            if sp not in picked:
                picked.append(sp)

    for ev in rule.get("evidence") or []:
        if not isinstance(ev, str):
            continue
        if not _is_valid_span(ev):
            continue
        f = ev.split("#", 1)[0]
        if f.startswith(f"{service}/") or f.startswith("xhy-common/") or f.startswith("xhy-biz/"):
            if ev not in picked:
                picked.append(ev)
        if len(picked) >= 4:
            break
    return picked[:4]


def response_evidence(resp: dict, contract: dict) -> list:
    """Attach verified global exception handler / ResponseUtil / throw evidence spans to a response branch."""
    trigger = resp.get("trigger")
    code = resp.get("businessCode")
    evs = []
    for sp in resp.get("evidence") or []:
        if isinstance(sp, str) and _is_valid_span(sp) and sp not in evs:
            evs.append(sp)

    # Global exception/envelope mappings
    if trigger == "return" and code == 0 and resp.get("bodyKind") != "json":
        base = []
    elif trigger == "binding" and code == 443:
        desc = resp.get("description") or ""
        has_missing = "MissingServletRequestParameterException" in desc
        has_bind = "BindException" in desc or "MethodArgumentNotValidException" in desc
        if has_missing and not has_bind:
            base = [f"{GLOBE_EX}#L73-L76", f"{RESP_UTIL}#L83-L85"]
        elif has_bind and not has_missing:
            base = [f"{GLOBE_EX}#L62-L66", f"{RESP_UTIL}#L83-L85"]
        else:
            base = [f"{GLOBE_EX}#L73-L76", f"{GLOBE_EX}#L62-L66", f"{RESP_UTIL}#L83-L85"]
    else:
        base = GLOBAL_RESPONSE_EVIDENCE.get((trigger, code), [])
    for sp in base:
        if _is_valid_span(sp) and sp not in evs:
            evs.append(sp)

    # For business exception responses, also attach up to 3 direct throw spans from behaviorClosure
    if trigger == "exception":
        bc = contract.get("behaviorClosure") or {}
        for t in bc.get("businessThrows") or []:
            sp = t.get("evidence")
            if isinstance(sp, str) and _is_valid_span(sp) and sp not in evs:
                evs.append(sp)
            if len(evs) >= 5:
                break
    return evs


def read_numbered_slice(rel_file: str, start_line: int, end_line: int, max_lines: int = 120) -> str:
    lines = _read_lines(rel_file)
    if not lines:
        return f"// [文件不存在: {rel_file}]"
    s = max(1, start_line)
    e = min(len(lines), end_line)
    truncated = False
    if e - s + 1 > max_lines:
        e = s + max_lines - 1
        truncated = True
    body = [f"{i:4d}: {lines[i - 1]}" for i in range(s, e + 1)]
    if truncated:
        body.append(f"... (已截断，原范围 L{start_line}-L{end_line})")
    return "\n".join(body)


def build_bundle(contract: dict) -> dict:
    svc = contract["service"]
    svc_module = svc["module"] if isinstance(svc, dict) else str(svc)
    bc = contract["behaviorClosure"]
    slices_out = []
    for sl in bc.get("sourceSlices") or []:
        slices_out.append({
            "role": sl["role"],
            "depth": sl["depth"],
            "classFqn": sl["classFqn"],
            "sig": sl["sig"],
            "file": sl["file"],
            "startLine": sl["startLine"],
            "endLine": sl["endLine"],
            "incomingBranch": sl.get("incomingBranch"),
            "code": read_numbered_slice(sl["file"], sl["startLine"], sl["endLine"]),
        })

    # 压缩横切规则为高价值摘要，并注入来自 out/rules-merged.json 的精确源码证据
    cc_brief = []
    auth_evidence = []
    for c in contract.get("crosscutting") or []:
        if c["kind"] not in (
            "authentication", "authorization", "signature", "rateLimit", "idempotent",
            "tenant", "paramInjection", "bodyRewrite", "audit", "dataMasking",
        ):
            continue
        evs = rule_evidence_for_service(c["ruleId"], svc_module)
        item = {
            "ruleId": c["ruleId"],
            "kind": c["kind"],
            "title": c["title"],
            **({"details": c["details"]} if c.get("details") else {}),
            **({"evidence": evs} if evs else {}),
        }
        cc_brief.append(item)
        if c["kind"] in ("authentication", "authorization"):
            for sp in evs:
                if sp not in auth_evidence:
                    auth_evidence.append(sp)

    responses_out = []
    for r in contract.get("responses") or []:
        r_evs = response_evidence(r, contract)
        responses_out.append({
            "trigger": r.get("trigger"),
            "httpStatus": r.get("httpStatus"),
            "businessCode": r.get("businessCode"),
            "bodyKind": r.get("bodyKind"),
            "mediaType": r.get("mediaType"),
            "description": r.get("description"),
            **({"evidence": r_evs} if r_evs else {}),
        })

    return {
        "bundleSchema": "llm-behavior-bundle/0.2",
        "routeId": contract["routeId"],
        "service": svc,
        "route": {
            "methods": contract["route"]["methods"],
            "declaredPath": contract["route"]["declaredPath"],
            "resolvedPath": contract["route"]["resolvedPath"],
        },
        "handler": {
            "signature": contract["handler"]["signature"],
            "file": contract["handler"]["file"],
            "summary": contract["handler"].get("summary"),
            "doc": contract["handler"].get("doc"),
        },
        "authLevel": contract["authLevel"],
        "authEvidence": auth_evidence,
        "keyCrosscutting": cc_brief,
        "requestParams": [
            {
                "wireName": p["wireName"],
                "javaName": p["javaName"],
                "in": p["in"],
                "javaType": p["javaType"],
                "clientRequired": p.get("clientRequired"),
                "defaultValue": p.get("defaultValue"),
                "contextKey": p.get("contextKey"),
            }
            for p in (contract.get("request") or {}).get("parameters") or []
        ],
        "responses": responses_out,
        "staticFacts": {
            "complexity": bc["complexity"],
            "tablesRead": bc["tablesRead"],
            "tablesWritten": bc["tablesWritten"],
            "dbOps": bc["dbOps"],
            "outboundFeign": bc["outboundFeign"],
            "businessThrows": bc["businessThrows"],
            "transactions": bc["transactions"],
            "eventsAndInfra": bc["eventsAndInfra"],
            "diagnostics": bc.get("diagnostics") or [],
        },
        "sourceSlices": slices_out,
    }


def select_pilot_routes():
    selected = []
    seen = set()
    for svc, substr in PILOT_SPEC:
        idx = json.loads((CONTRACTS / svc / "index.json").read_text(encoding="utf-8"))
        for r in idx["routes"]:
            hay = r["declaredPath"] + " " + r["handler"]
            if substr == "/expertStat" and not r["declaredPath"].endswith("/expertStat"):
                continue
            if substr.lower() in hay.lower():
                key = (svc, r["routeId"])
                if key not in seen:
                    seen.add(key)
                    selected.append(key)
    return selected


def export_canary_l2(out_dir: Path):
    """Export the 30-endpoint L2 behavior-assertion Canary Eval pack into an isolated bundle directory."""
    g_manifest = json.loads(GOLDEN_MANIFEST.read_text(encoding="utf-8"))
    g_behavior = json.loads(GOLDEN_BEHAVIOR.read_text(encoding="utf-8"))
    by_gid = {ep["goldenId"]: ep for ep in g_manifest["endpoints"]}

    out_dir.mkdir(parents=True, exist_ok=True)
    manifest = []
    for gid in sorted(g_behavior["samples"].keys()):
        ep = by_gid[gid]
        svc = ep["service"]
        rid = ep["routeId"]
        sample = g_behavior["samples"][gid]
        contract = json.loads((CONTRACTS / svc / "routes" / f"{rid}.json").read_text(encoding="utf-8"))
        bundle = build_bundle(contract)
        out_path = out_dir / svc / f"{rid}.json"
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_text(json.dumps(bundle, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        ctrl = bundle["handler"]["signature"].split("#", 1)[0].rsplit(".", 1)[-1]
        manifest.append({
            "goldenId": gid,
            "split": ep["split"],
            "assertionCount": len(sample["assertions"]),
            "service": svc,
            "routeId": rid,
            "controller": ctrl,
            "handlerSignature": bundle["handler"]["signature"],
            "methods": bundle["route"]["methods"],
            "path": bundle["route"]["declaredPath"],
            "complexity": bundle["staticFacts"]["complexity"],
            "sliceCount": len(bundle["sourceSlices"]),
            "bundlePath": out_path.relative_to(BASE).as_posix(),
            "suggestedOutputRelPath": f"{svc}/narratives/{rid}.json",
        })

    manifest_path = out_dir / "manifest.json"
    manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    total_assertions = sum(x["assertionCount"] for x in manifest)
    print(f"Prepared Canary L2 pack: {len(manifest)} routes ({total_assertions} L2 assertions) -> {manifest_path}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--pilots", action="store_true", help="仅打包 7 个首批典型样本")
    ap.add_argument("--canary-l2", action="store_true", help="导出 30 接口 / 54 条 L2 断言的外部模型准入试跑包到 out/llm-bundles/canary-l2-30/")
    ap.add_argument("--service", action="append", help="指定服务（可重复）")
    ap.add_argument("--complexity", action="append", choices=["TRIVIAL", "SIMPLE_CRUD", "BRANCHED", "COMPLEX"])
    ap.add_argument("--route-id", action="append", help="指定 routeId（可重复）")
    ap.add_argument("--limit", type=int, default=0, help="最多导出条数（0 表示不限）")
    args = ap.parse_args()

    if args.canary_l2:
        export_canary_l2(BUNDLES / "canary-l2-30")
        if not (args.pilots or args.service or args.complexity or args.route_id):
            return

    targets = []
    if args.pilots:
        targets = select_pilot_routes()
    else:
        svcs = args.service or SERVICES
        comp_set = set(args.complexity) if args.complexity else None
        rid_set = set(args.route_id) if args.route_id else None
        for svc in svcs:
            idx = json.loads((CONTRACTS / svc / "index.json").read_text(encoding="utf-8"))
            for r in idx["routes"]:
                if comp_set and r["complexity"] not in comp_set:
                    continue
                if rid_set and r["routeId"] not in rid_set:
                    continue
                targets.append((svc, r["routeId"]))

    if args.limit > 0:
        targets = targets[: args.limit]

    manifest = []
    for svc, rid in targets:
        contract = json.loads((CONTRACTS / svc / "routes" / f"{rid}.json").read_text(encoding="utf-8"))
        bundle = build_bundle(contract)
        out_path = BUNDLES / svc / f"{rid}.json"
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_text(json.dumps(bundle, ensure_ascii=False, indent=2), encoding="utf-8")
        manifest.append({
            "service": svc,
            "routeId": rid,
            "methods": bundle["route"]["methods"],
            "path": bundle["route"]["declaredPath"],
            "complexity": bundle["staticFacts"]["complexity"],
            "sliceCount": len(bundle["sourceSlices"]),
            "bundlePath": out_path.relative_to(BASE).as_posix(),
            "narrativePath": (CONTRACTS / svc / "narratives" / f"{rid}.json").relative_to(BASE).as_posix(),
        })

    BUNDLES.mkdir(parents=True, exist_ok=True)
    (BUNDLES / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Prepared {len(manifest)} LLM behavior bundles -> {BUNDLES / 'manifest.json'}")


if __name__ == "__main__":
    main()
