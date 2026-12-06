"""加载 rules/*.yaml，校验规则结构，将横切规则机械地套用到七个微服务的 4,186 条路由上。

输入：
  rules/*.yaml
  out/routes/<service>/routes.json
输出：
  out/rules-merged.json          （合并校验后的规则总表）
  out/routes/<service>/routes-enriched.json  （含每条路由命中的 crosscutting 链与注解实参）
  out/routes/crosscutting-summary.json
  out/routes/crosscutting-summary.md
"""
import json
import re
from collections import Counter, defaultdict
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
RULES_DIR = BASE / "rules"
ROUTES_DIR = BASE / "out" / "routes"
OUT_DIR = BASE / "out"

SERVICES = [
    "xhy-api", "xhy-super-admin", "xhy-declare-service", "xhy-info-service",
    "xhy-open-api", "xhy-resource-service", "xhy-es",
]


def ant_to_regex(pattern: str) -> re.Pattern:
    """实现 Spring AntPathMatcher 的路径匹配语义（含 /**/ 匹配零或多段）。"""
    # 处理特殊前缀 /**/ 和后缀 /**
    p = pattern
    # 逐字符/token 转为正则
    tokens = []
    i = 0
    n = len(p)
    while i < n:
        if p.startswith("/**/", i):
            tokens.append("(?:/|/.+/)")
            i += 4
        elif p.startswith("/**", i) and i + 3 == n:
            tokens.append("(?:/.*)?")
            i += 3
        elif p.startswith("**/", i):
            tokens.append("(?:.+/)?")
            i += 3
        elif p.startswith("**", i):
            tokens.append(".*")
            i += 2
        elif p[i] == "*":
            tokens.append("[^/]*")
            i += 1
        elif p[i] == "?":
            tokens.append("[^/]")
            i += 1
        else:
            tokens.append(re.escape(p[i]))
            i += 1
    return re.compile("^" + "".join(tokens) + "$")


_ANT_CACHE = {}


def ant_match(pattern: str, path: str) -> bool:
    rx = _ANT_CACHE.get(pattern)
    if rx is None:
        rx = ant_to_regex(pattern)
        _ANT_CACHE[pattern] = rx
    return bool(rx.match(path))


def as_list(v):
    if v is None:
        return []
    return v if isinstance(v, list) else [v]


def ann_matches(ann: dict, target: str) -> bool:
    fqn = ann.get("fqn") or ""
    name = ann.get("name") or ""
    if "." in target:
        return fqn == target or name == target.rsplit(".", 1)[-1]
    return name == target


def find_matching_anns(anns: list, targets) -> list:
    tlist = as_list(targets)
    return [a for a in anns if any(ann_matches(a, t) for t in tlist)]


def extract_attr_bindings(matched_anns: list, rule: dict) -> list:
    """结合 rule.annotationAttributes 默认值，返回每条命中注解的有效属性值。"""
    attr_defs = rule.get("annotationAttributes") or []
    defaults = {d["name"]: d.get("default") for d in attr_defs if isinstance(d, dict) and "name" in d}
    out = []
    for a in matched_anns:
        vals = dict(defaults)
        vals.update(a.get("values") or {})
        out.append({"annotation": a.get("fqn") or a.get("name"), "values": vals})
    return out


def body_fields_set(route: dict) -> set:
    names = set()
    for p in route.get("request", {}).get("parameters", []):
        if p.get("in") != "body":
            continue
        schema = p.get("schema")
        if not isinstance(schema, dict):
            continue
        def collect(node):
            if not isinstance(node, dict):
                return
            for f in node.get("fields", []):
                if f.get("javaName"):
                    names.add(f["javaName"])
                if f.get("name"):
                    names.add(f["name"])
            if "items" in node:
                collect(node["items"])
        collect(schema)
    return names


def rule_applies_to_service(rule: dict, service: str) -> bool:
    svcs = rule.get("services")
    if svcs is None or svcs == "all":
        return True
    if isinstance(svcs, str):
        return svcs == service or svcs == "all"
    return "all" in svcs or service in svcs


def match_rule(rule: dict, route: dict, matched_ids: set):
    """返回 (bool_matched, match_details_dict)。"""
    svc = route["service"]
    if not rule_applies_to_service(rule, svc):
        return False, None

    m = rule.get("match") or {}
    if not m:
        return False, None

    path = route["route"]["resolvedPath"]
    methods = route["route"]["methods"]
    handler = route["handler"]
    pkg = handler.get("package") or ""
    c_anns = handler.get("classAnnotations") or []
    m_anns = handler.get("methodAnnotations") or []
    params = route.get("request", {}).get("parameters") or []
    details = {}

    # 依赖其他规则的排除条件
    if "notMatchedBy" in m:
        for dep in as_list(m["notMatchedBy"]):
            if dep in matched_ids:
                return False, None
    if "matchedBy" in m:
        for dep in as_list(m["matchedBy"]):
            if dep not in matched_ids:
                return False, None

    # 路径匹配
    if "pathAnt" in m:
        pats = as_list(m["pathAnt"])
        hit = [p for p in pats if ant_match(p, path)]
        if not hit:
            return False, None
        details["matchedPathAnt"] = hit[0]

    if "pathAntExclude" in m:
        for p in as_list(m["pathAntExclude"]):
            if ant_match(p, path):
                return False, None

    if "uriStartsWith" in m:
        prefixes = as_list(m["uriStartsWith"])
        if not any(path.startswith(px) or (px.endswith("/") and path == px[:-1]) for px in prefixes):
            return False, None

    if "uriContains" in m:
        subs = as_list(m["uriContains"])
        if not any(s in path for s in subs):
            return False, None

    if "uriContainsAny" in m:
        # 外层 OR，内层 AND
        groups = m["uriContainsAny"]
        ok = False
        for g in groups:
            parts = as_list(g)
            if all(part in path for part in parts):
                ok = True
                details["matchedUriGroup"] = parts
                break
        if not ok:
            return False, None

    if "uriContainsExclude" in m:
        for s in as_list(m["uriContainsExclude"]):
            if s in path:
                return False, None

    if "uriContainsExcludeIgnoreCase" in m:
        lp = path.lower()
        for s in as_list(m["uriContainsExcludeIgnoreCase"]):
            if s.lower() in lp:
                return False, None

    # 特例：SignValidInterceptor 的 resource/cos 排除逻辑（含 resource/cos 但不含 authV2 时排除）
    if "uriExcludeUnlessContains" in m:
        for cond in as_list(m["uriExcludeUnlessContains"]):
            if isinstance(cond, dict):
                excl = cond.get("exclude", "")
                unless = cond.get("unless", "")
                if excl and excl in path and (not unless or unless not in path):
                    return False, None

    # HTTP 方法
    if "httpMethods" in m:
        allowed = set(x.upper() for x in as_list(m["httpMethods"]))
        if methods != ["ANY"] and not (set(methods) & allowed):
            return False, None

    # 包前缀
    if "packagePrefix" in m:
        prefixes = [px.rstrip(".") for px in as_list(m["packagePrefix"])]
        if not any(pkg == px or pkg.startswith(px + ".") for px in prefixes):
            return False, None

    # 注解匹配
    if "methodAnnotation" in m:
        hits = find_matching_anns(m_anns, m["methodAnnotation"])
        if not hits:
            return False, None
        details["annotationBindings"] = extract_attr_bindings(hits, rule)

    if "classAnnotation" in m:
        hits = find_matching_anns(c_anns, m["classAnnotation"])
        if not hits:
            return False, None
        details["annotationBindings"] = extract_attr_bindings(hits, rule)

    if "annotationOnMethodOrClass" in m:
        hits = find_matching_anns(m_anns, m["annotationOnMethodOrClass"]) or find_matching_anns(c_anns, m["annotationOnMethodOrClass"])
        if not hits:
            return False, None
        details["annotationBindings"] = extract_attr_bindings(hits, rule)

    if "paramAnnotation" in m and "paramType" in m:
        tlist = set(as_list(m["paramType"]))
        param_hits = []
        for p in params:
            hits = find_matching_anns(p.get("annotations") or [], m["paramAnnotation"])
            if hits and (p.get("erasure") in tlist or p.get("javaType") in tlist):
                param_hits.append({
                    "param": p["javaName"],
                    "javaType": p["javaType"],
                    "bindings": extract_attr_bindings(hits, rule),
                })
        if not param_hits:
            return False, None
        details["matchedParams"] = param_hits
    elif "paramAnnotation" in m:
        param_hits = []
        for p in params:
            hits = find_matching_anns(p.get("annotations") or [], m["paramAnnotation"])
            if hits:
                param_hits.append({
                    "param": p["javaName"],
                    "javaType": p["javaType"],
                    "bindings": extract_attr_bindings(hits, rule),
                })
        if not param_hits:
            return False, None
        details["matchedParams"] = param_hits
    elif "paramType" in m:
        tlist = set(as_list(m["paramType"]))
        thits = [p["javaName"] for p in params if p.get("erasure") in tlist or p.get("javaType") in tlist]
        if not thits:
            return False, None
        details["matchedParamTypes"] = thits

    if "bodyHasField" in m:
        want = set(as_list(m["bodyHasField"]))
        bf = body_fields_set(route)
        hit = sorted(want & bf)
        if not hit:
            return False, None
        details["matchedBodyFields"] = hit

    # 如果只写了 always: true，到此即为 True；如果既没写 always 也没写任何条件，上面已排除
    return True, details


def load_rules():
    import yaml

    rules = []
    seen_ids = set()
    files = sorted(RULES_DIR.glob("*.yaml")) + sorted(RULES_DIR.glob("*.yml"))
    for f in files:
        data = yaml.safe_load(f.read_text(encoding="utf-8"))
        if not isinstance(data, list):
            raise ValueError(f"{f.name}: root must be a YAML list")
        for idx, r in enumerate(data):
            if not isinstance(r, dict) or "id" not in r:
                raise ValueError(f"{f.name}[{idx}]: missing 'id'")
            if r["id"] in seen_ids:
                raise ValueError(f"Duplicate rule id: {r['id']} in {f.name}")
            seen_ids.add(r["id"])
            r["_sourceFile"] = f.name
            rules.append(r)

    # 按依赖拓扑 + order 排序，确保 notMatchedBy / matchedBy 引用到的规则先求值
    by_id = {r["id"]: r for r in rules}
    ordered = []
    visiting, visited = set(), set()

    def visit(rid):
        if rid in visited:
            return
        if rid in visiting:
            raise ValueError(f"Cyclic rule dependency on {rid}")
        visiting.add(rid)
        r = by_id[rid]
        m = r.get("match") or {}
        for dep in as_list(m.get("notMatchedBy")) + as_list(m.get("matchedBy")):
            if dep in by_id:
                visit(dep)
        visiting.remove(rid)
        visited.add(rid)
        ordered.append(r)

    for r in sorted(rules, key=lambda x: (x.get("order", 100), x["id"])):
        visit(r["id"])
    return ordered


def apply_all():
    rules = load_rules()
    print(f"Loaded {len(rules)} rules from {len(set(r['_sourceFile'] for r in rules))} YAML files.")
    (OUT_DIR / "rules-merged.json").write_text(json.dumps(rules, ensure_ascii=False, indent=2), encoding="utf-8")

    rule_hits_total = Counter()
    rule_hits_by_svc = defaultdict(Counter)
    auth_breakdown = Counter()
    total_routes = 0

    for svc in SERVICES:
        rpath = ROUTES_DIR / svc / "routes.json"
        routes = json.loads(rpath.read_text(encoding="utf-8"))
        total_routes += len(routes)

        for route in routes:
            matched_ids = set()
            applied = []
            for r in rules:
                ok, details = match_rule(r, route, matched_ids)
                if ok:
                    matched_ids.add(r["id"])
                    rule_hits_total[r["id"]] += 1
                    rule_hits_by_svc[svc][r["id"]] += 1
                    entry = {
                        "ruleId": r["id"],
                        "kind": r.get("kind"),
                        "title": r.get("title"),
                        "order": r.get("order", 100),
                    }
                    if details:
                        entry["details"] = details
                    applied.append(entry)
            applied.sort(key=lambda x: (x["order"], x["ruleId"]))
            route["crosscutting"] = applied

            # 统计鉴权分类
            if "auth.ignore-path" in matched_ids:
                auth_breakdown["public_ignore_path"] += 1
            elif "auth.public-read-only" in matched_ids:
                auth_breakdown["mina_public_readonly"] += 1
            elif "auth.principal-type-superadmin" in matched_ids:
                auth_breakdown["superadmin_required"] += 1
            elif "auth.principal-type-admin" in matched_ids:
                auth_breakdown["admin_required"] += 1
            elif "auth.mina-anonymous" in matched_ids:
                auth_breakdown["mina_bearer_or_legacy"] += 1
            elif "auth.bearer-token" in matched_ids:
                auth_breakdown["bearer_token_required"] += 1
            else:
                auth_breakdown["unclassified"] += 1

        (ROUTES_DIR / svc / "routes-enriched.json").write_text(
            json.dumps(routes, ensure_ascii=False, indent=2), encoding="utf-8"
        )

    summary = {
        "ruleCount": len(rules),
        "totalRoutes": total_routes,
        "authBreakdown": dict(auth_breakdown),
        "hitsByRule": [
            {
                "id": r["id"],
                "kind": r.get("kind"),
                "title": r.get("title"),
                "sourceFile": r["_sourceFile"],
                "services": r.get("services"),
                "totalHits": rule_hits_total[r["id"]],
                "byService": {s: rule_hits_by_svc[s][r["id"]] for s in SERVICES if rule_hits_by_svc[s][r["id"]]},
            }
            for r in sorted(rules, key=lambda x: (x.get("order", 100), x["id"]))
        ],
    }
    (ROUTES_DIR / "crosscutting-summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")

    # Markdown 汇总报告
    lines = [
        "# 横切规则套用统计报告",
        "",
        f"- 规则总数：**{len(rules)}** 条；覆盖路由总数：**{total_routes}** 条",
        "",
        "## 一、鉴权与访问边界分布（全量 4,186 条路由）",
        "",
        "| 访问级别 | 路由数 | 说明 |",
        "| --- | ---: | --- |",
        f"| 白名单免认证 (`auth.ignore-path`) | {auth_breakdown['public_ignore_path']} | 完全跳过 Spring Security 链（含 `/server/**` 内部接口、回调、登录、`/pcWeb/**`、`/open/**` 等） |",
        f"| 游客只读 (`/mina/**` + `isPublicReadOnly`) | {auth_breakdown['mina_public_readonly']} | 朋友圈单页等匿名可达且免签 |",
        f"| 会员端令牌 (`auth.mina-anonymous`) | {auth_breakdown['mina_bearer_or_legacy']} | 需 Bearer Token（线上版本 < 5.8 老租户兼容匿名） |",
        f"| 普通 Bearer 令牌 (`auth.bearer-token`) | {auth_breakdown['bearer_token_required']} | 需有效 Redis 会话令牌（如 `/mms/**` 等） |",
        f"| 管理员主体 (`auth.principal-type-admin`) | {auth_breakdown['admin_required']} | 需 ADMIN 令牌或 isAdmin ≥ 1（`/admin/**`、`/minaAdmin/**`） |",
        f"| 超管主体 (`auth.principal-type-superadmin`) | {auth_breakdown['superadmin_required']} | 需 isAdmin ≥ 2（`/superAdmin/**`） |",
        f"| 未归类 | {auth_breakdown['unclassified']} | 应为 0 |",
        "",
        "## 二、全部横切规则命中统计",
        "",
        "| 规则 ID | 分类 | 标题 | 生效服务 | 命中路由数 | 来源文件 |",
        "| --- | --- | --- | --- | ---: | --- |",
    ]
    for item in summary["hitsByRule"]:
        svcs_str = "all" if item["services"] == "all" else ",".join(item["services"]) if isinstance(item["services"], list) else str(item["services"])
        lines.append(f"| `{item['id']}` | {item['kind']} | {item['title']} | {svcs_str} | {item['totalHits']} | `{item['sourceFile']}` |")

    (ROUTES_DIR / "crosscutting-summary.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("Auth breakdown:", dict(auth_breakdown))
    print("Top rules:", rule_hits_total.most_common(12))


if __name__ == "__main__":
    apply_all()
