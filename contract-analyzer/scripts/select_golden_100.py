"""从七个微服务中分层抽取 100 个黄金验收接口（80 main + 20 holdout），
确保覆盖：7 首批试点、Map/SQL、DTO/校验、权限/白名单、异常、AOP(@Idempotent/@AdminPerm/@RoleLimit/@DesensitizationData/@AdminOperateLog)、
事务(@Transactional)、异步/事件/Redis、Feign 跨服务、Multipart/Binary/Text/ANY/别名/占位符、复杂长闭包。

注意：选样脚本只输出待标注的「源码入口坐标（service, file, classFqn, methodName, line, routeId）」与分层标签，
不向后续独立标注器泄露任何抽取器产物字段。

输出：benchmark/golden-100/manifest.json
"""
import hashlib
import json
from collections import Counter
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
CONTRACTS = BASE / "out" / "contracts"
OUT_DIR = BASE / "benchmark" / "golden-100"

# 每服务配额（总计 100）
QUOTAS = {
    "xhy-es": 3,                 # 100% (3/3)
    "xhy-resource-service": 6,   # 67% (6/9)
    "xhy-open-api": 10,          # 19% (10/54)
    "xhy-info-service": 14,      # 5.5% (14/253)
    "xhy-declare-service": 16,   # 6.3% (16/255)
    "xhy-super-admin": 14,       # 6.1% (14/229)
    "xhy-api": 37,               # 1.1% (37/3383)
}
assert sum(QUOTAS.values()) == 100

# 必须纳入的 7 个首批典型样例（8 条路由里各取 1 条代表，积分别名取 activeList）
MUST_INCLUDE = [
    ("xhy-declare-service", "93c5e7d6b4e6db8a"),  # markLeader
    ("xhy-declare-service", "3a4d4bcba0165bb3"),  # expertStat (EP-11)
    ("xhy-api", "0345ad1e7d285d10"),              # WxUserPointController#getPointActiveList (alias + wx_user_openid + Map + fail 456)
    ("xhy-api", "f94e346f9945c4a1"),              # AdminImportController#offerPreview (multipart + defaultValue)
    ("xhy-super-admin", "b376fbf540d97663"),      # SuperAdminOrderController#exportServiceOrderItems (binary xlsx)
    ("xhy-super-admin", "759f327f73db7158"),      # SuperXinChaChaEventController#eventCallback (text/plain)
    ("xhy-info-service", "8f51aa044e0d8fef"),     # AdminHomeSlideController#getArticleOrNewsList (conditional Feign)
    ("xhy-declare-service", "e9e42a4a58972ebf"),  # getDeclareRecords (deep closure)
]


def tag_route(doc: dict) -> list:
    tags = []
    r = doc["route"]
    h = doc["handler"]
    bc = doc["behaviorClosure"]
    params = (doc.get("request") or {}).get("parameters") or []
    cc_ids = {c["ruleId"] for c in doc.get("crosscutting") or []}
    resps = doc.get("responses") or []

    if r["methods"] == ["ANY"]:
        tags.append("any_method")
    if r.get("placeholders"):
        tags.append("placeholder")
    if any(p["in"] == "body" for p in params):
        tags.append("dto_body")
    if any(p.get("validated") for p in params):
        tags.append("dto_validated")
    if any(p["in"] == "multipart" for p in params):
        tags.append("multipart")
    if any(p["in"] == "context" for p in params):
        tags.append("context_inject")
    if any(p["in"] == "header" for p in params):
        tags.append("header_param")
    if any(x.get("bodyKind") == "binary" for x in resps):
        tags.append("binary_resp")
    if any(x.get("bodyKind") == "text" for x in resps):
        tags.append("text_resp")
    if "Map<" in (h.get("declaredReturnType") or "") or any(
        isinstance((x.get("bodySchema") or {}).get("properties", {}).get("data"), dict)
        and (x["bodySchema"]["properties"]["data"].get("additionalProperties") is True)
        for x in resps
    ):
        tags.append("map_resp")
    if any(d.get("xmlEvidence") for d in bc.get("dbOps") or []):
        tags.append("mybatis_xml")
    if bc.get("tablesWritten"):
        tags.append("db_write")
    if bc.get("tablesRead"):
        tags.append("db_read")
    if bc.get("outboundFeign"):
        tags.append("feign_out")
    if doc.get("feignCallers"):
        tags.append("feign_in")
    if bc.get("businessThrows"):
        tags.append("biz_throw")
    if any(t["annotation"] == "Transactional" for t in bc.get("transactions") or []):
        tags.append("transactional")
    if any(t["annotation"] == "Async" for t in bc.get("transactions") or []) or bc.get("eventsAndInfra"):
        tags.append("async_or_infra")
    if "aop.idempotent" in cc_ids:
        tags.append("aop_idempotent")
    if "aop.admin-perm" in cc_ids:
        tags.append("aop_admin_perm")
    if "aop.role-limit" in cc_ids:
        tags.append("aop_role_limit")
    if "masking.desensitization-data" in cc_ids:
        tags.append("aop_desensitize")
    if "aop.admin-operate-log" in cc_ids or "aop.op-log" in cc_ids or "aop.audit-record" in cc_ids:
        tags.append("aop_audit")
    if "tenant.body-sh-id-rewrite" in cc_ids:
        tags.append("body_shid_rewrite")
    if doc["authLevel"] == "public_ignore_path":
        tags.append("auth_public")
    if doc["authLevel"] == "mina_public_readonly":
        tags.append("auth_readonly")
    if bc.get("truncated"):
        tags.append("truncated_closure")
    return sorted(set(tags))


def stable_hash(s: str) -> str:
    return hashlib.sha256(s.encode("utf-8")).hexdigest()


def select_all():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    selected = []
    selected_keys = set()
    used_controllers = Counter()
    global_tag_counts = Counter()

    # 按服务加载全部路由候选
    all_by_svc = {}
    for svc in QUOTAS:
        idx = json.loads((CONTRACTS / svc / "index.json").read_text(encoding="utf-8"))
        items = []
        for row in idx["routes"]:
            doc = json.loads((CONTRACTS / svc / "routes" / f"{row['routeId']}.json").read_text(encoding="utf-8"))
            items.append((row["routeId"], doc, tag_route(doc)))
        all_by_svc[svc] = items

    def add_item(svc, rid, doc, tags, pinned=False):
        key = (svc, rid)
        if key in selected_keys:
            return False
        selected_keys.add(key)
        ctrl = doc["handler"]["classFqn"]
        used_controllers[(svc, ctrl)] += 1
        for t in tags:
            global_tag_counts[t] += 1
        selected.append({
            "service": svc,
            "routeId": rid,
            "routeSha256": doc["routeSha256"],
            "pinned": pinned,
            "strata": tags,
            "complexity": doc["behaviorClosure"]["complexity"],
            # 仅暴露源码定位坐标供独立标注器读取原始源码
            "sourceEntry": {
                "file": doc["handler"]["file"],
                "classFqn": doc["handler"]["classFqn"],
                "methodName": doc["handler"]["methodName"],
                "startLine": doc["handler"]["startLine"],
                "endLine": doc["handler"]["endLine"],
                "nameLine": doc["handler"]["nameLine"],
            },
            # 路由路径仅作目标标识（避免同名重载/别名路由歧义）
            "targetHint": {
                "methods": doc["route"]["methods"],
                "declaredPath": doc["route"]["declaredPath"],
            },
        })
        return True

    # 1) 先放入必选 8 条典型样例
    by_pair = {(svc, rid): (doc, tags) for svc, lst in all_by_svc.items() for rid, doc, tags in lst}
    for svc, rid in MUST_INCLUDE:
        doc, tags = by_pair[(svc, rid)]
        add_item(svc, rid, doc, tags, pinned=True)

    # 2) 按服务贪心补足配额：优先覆盖稀缺维度标签 + 分散不同 Controller + 混合复杂度
    rare_priority = [
        "aop_admin_perm", "aop_role_limit", "auth_readonly", "any_method", "binary_resp",
        "text_resp", "multipart", "aop_desensitize", "aop_audit", "body_shid_rewrite",
        "truncated_closure", "feign_out", "feign_in", "transactional", "async_or_infra",
        "dto_validated", "aop_idempotent", "mybatis_xml", "map_resp", "placeholder",
        "db_write", "auth_public", "header_param",
    ]

    for svc, quota in QUOTAS.items():
        current = sum(1 for x in selected if x["service"] == svc)
        candidates = all_by_svc[svc]
        while current < quota:
            best = None
            best_score = -1e9
            for rid, doc, tags in candidates:
                if (svc, rid) in selected_keys:
                    continue
                ctrl = doc["handler"]["classFqn"]
                # 稀缺标签加分（当前全局覆盖越少越优先）
                score = 0.0
                for t in tags:
                    if t in rare_priority:
                        score += 10.0 / (1.0 + global_tag_counts[t])
                    else:
                        score += 1.0 / (1.0 + global_tag_counts[t])
                # 鼓励覆盖不同 Controller
                score -= used_controllers[(svc, ctrl)] * 6.0
                # 兼顾一定比例 SIMPLE_CRUD / TRIVIAL，不要全挑 COMPLEX
                comp = doc["behaviorClosure"]["complexity"]
                if comp in ("SIMPLE_CRUD", "TRIVIAL") and current >= quota * 0.7:
                    score += 2.5
                # 确定性微小扰动打破平局
                tie = int(stable_hash(f"{svc}:{rid}")[:8], 16) / 1e12
                score += tie
                if score > best_score:
                    best_score = score
                    best = (rid, doc, tags)
            if not best:
                break
            add_item(svc, best[0], best[1], best[2], pinned=False)
            current += 1

    # 3) 确定性编号 G-001 ~ G-100，并按服务分层划分 20 条独立留出集（holdout，不选 pinned 样本）
    selected.sort(key=lambda x: (x["service"], x["sourceEntry"]["classFqn"], x["sourceEntry"]["nameLine"], x["routeId"]))
    holdout_targets = {"xhy-es": 0, "xhy-resource-service": 1, "xhy-open-api": 2, "xhy-info-service": 3,
                       "xhy-declare-service": 3, "xhy-super-admin": 3, "xhy-api": 8}
    assert sum(holdout_targets.values()) == 20

    holdout_picked = Counter()
    for item in selected:
        item["split"] = "main"
    # 按哈希确定性挑选非 pinned 样本进入 holdout
    for svc, hq in holdout_targets.items():
        pool = [x for x in selected if x["service"] == svc and not x["pinned"]]
        pool.sort(key=lambda x: stable_hash("holdout:" + x["routeId"]))
        for x in pool[:hq]:
            x["split"] = "holdout"
            holdout_picked[svc] += 1

    for i, item in enumerate(selected, 1):
        item["goldenId"] = f"G-{i:03d}"

    svc_counts = Counter(x["service"] for x in selected)
    split_counts = Counter(x["split"] for x in selected)
    comp_counts = Counter(x["complexity"] for x in selected)
    tag_summary = dict(sorted(global_tag_counts.items(), key=lambda kv: (-kv[1], kv[0])))

    manifest = {
        "schema": "golden-100-manifest/0.1",
        "total": len(selected),
        "byService": dict(svc_counts),
        "bySplit": dict(split_counts),
        "byComplexity": dict(comp_counts),
        "strataCoverage": tag_summary,
        "endpoints": selected,
    }
    (OUT_DIR / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("Selected:", len(selected), "byService:", dict(svc_counts), "bySplit:", dict(split_counts))
    print("Strata coverage:", json.dumps(tag_summary, ensure_ascii=False))


if __name__ == "__main__":
    select_all()
