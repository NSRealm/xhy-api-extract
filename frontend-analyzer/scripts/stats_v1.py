#!/usr/bin/env python
"""frontend-analyzer v 产物统计：页面/交互流/接口/权限/枚举/字段覆盖。"""
import json
import re
from collections import Counter, defaultdict
from pathlib import Path

FE = Path(__file__).resolve().parents[1]  # frontend-analyzer
OUT = FE / "out"

contracts = [json.loads(p.read_text(encoding="utf-8")) for p in (OUT / "pages/contracts").glob("*.json")]
narratives = {p.stem: json.loads(p.read_text(encoding="utf-8")) for p in (OUT / "pages/narratives").glob("*.json")}
print("页面契约:", len(contracts), " 行为说明:", len(narratives))

kinds = Counter(c.get("route", {}).get("routeKind") for c in contracts)
comp = Counter(c.get("complexity") for c in contracts)
print("routeKind:", dict(kinds), " complexity:", dict(comp))

# 交互流统计
flows_total = 0
flows_by_page = {}
for pid, n in narratives.items():
    flows = n.get("userFlows") or []
    flows_by_page[pid] = len(flows)
    flows_total += len(flows)
cnt = Counter(flows_by_page.values())
print("交互流: 总条数", flows_total, " 平均", round(flows_total / len(narratives), 2), " 分布(流数->页数):", dict(sorted(cnt.items())))
zero = [pid for pid, v in flows_by_page.items() if v == 0]
print("无交互流页面数:", len(zero), "（多为 deterministic layout/redirect 或只读页）")

# API 调用统计
api_total = 0
api_with_route = 0
api_without_route = 0
pages_with_api = 0
for c in contracts:
    calls = c.get("apiCalls") or []
    api_total += len(calls)
    if calls:
        pages_with_api += 1
    for call in calls:
        if call.get("backendRouteIds") or call.get("routeIds"):
            api_with_route += 1
        else:
            api_without_route += 1
print(f"API 调用点: {api_total}（约 {round(api_total/len(contracts),1)}/页），含后端 routeId 的调用: {api_with_route}，"
      f"未匹配: {api_without_route}；有 API 的页面: {pages_with_api}")
# 权限四层字段
perm_layers = Counter()
for c in contracts:
    v = c.get("visibilityAndPermissions") or {}
    for key in ("menuVisibility", "routeAccessGuard", "uiElementGuards", "backendAuthRef"):
        if key in v or (key == "uiElementGuards" and "uiElementGuards" in v):
            perm_layers[key] += 1
print("四层权限覆盖页数:", dict(perm_layers))

# 共享组件
comps = list((OUT / "components").glob("*.json"))
print("共享组件契约卡:", len(comps))

# consumer fields / 枚举
cf = json.loads((OUT / "consumer-fields/consumer-response-fields.json").read_text(encoding="utf-8"))
print("消费响应字段 counts:", cf.get("counts"))
enum = json.loads((OUT / "consumer-fields/ui-enum-dictionary.json").read_text(encoding="utf-8"))
entries = enum.get("entries") or []
owners = Counter(e.get("ownerType") for e in entries)
print("UI 枚举组:", len(entries), " ownerType:", dict(owners))
per_domain = Counter(e.get("ownerId", "").split("__")[0] for e in entries)
print("枚举按域 top10:", per_domain.most_common(10))

# 域导航边
edges_total = 0
routes_total = 0
for p in (OUT / "domains").glob("*/nav-graph.json"):
    d = json.loads(p.read_text(encoding="utf-8"))
    c = d.get("counts") or {}
    edges_total += c.get("navigationEdges", 0)
    routes_total += c.get("routes", 0)
print("域导航: 域数", len(list((OUT / 'domains').glob('*/nav-graph.json'))),
      " 路由合计", routes_total, " 跨页跳转边合计", edges_total)

# 对账
rec = json.loads((OUT / "api-index/reconciliation.json").read_text(encoding="utf-8"))
print("对账:", json.dumps(rec.get("summary"), ensure_ascii=False))
