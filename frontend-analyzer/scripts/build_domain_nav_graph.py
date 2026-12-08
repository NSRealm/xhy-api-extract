"""W4b: Build deterministic per-domain navigation graphs and INDEX.md for all 21+ menu domains."""
from collections import defaultdict
import json
from pathlib import Path

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
OUT_DIR = FRONTEND_ROOT / "out"
PAGES_CONTRACTS_DIR = OUT_DIR / "pages" / "contracts"
DOMAINS_DIR = OUT_DIR / "domains"


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def write_json(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")


def main():
    contracts = [read_json(p) for p in sorted(PAGES_CONTRACTS_DIR.glob("*.json"))]
    by_domain = defaultdict(list)
    by_page_id = {}
    in_degree = defaultdict(int)
    out_edges_by_domain = defaultdict(list)

    for c in contracts:
        by_domain[c["menuDomain"]].append(c)
        by_page_id[c["pageId"]] = c

    for c in contracts:
        dom = c["menuDomain"]
        for nav in c["outboundNavigations"]:
            tgt = nav.get("targetPageId")
            if tgt:
                in_degree[tgt] += 1
            out_edges_by_domain[dom].append({
                "fromPageId": c["pageId"],
                "fromPath": c["route"]["fullPath"],
                "toPageId": tgt,
                "toRaw": nav["targetRaw"],
                "toDomain": by_page_id[tgt]["menuDomain"] if tgt in by_page_id else None,
                "method": nav["method"],
                "queryKeysPassed": nav["queryKeysPassed"],
                "triggerMethod": nav["triggerMethod"],
                "evidence": nav["evidence"],
            })

    DOMAINS_DIR.mkdir(parents=True, exist_ok=True)
    readme_rows = []

    for dom, items in sorted(by_domain.items()):
        items.sort(key=lambda x: x["route"]["fullPath"])
        edges = out_edges_by_domain[dom]
        nodes = []
        for c in items:
            nodes.append({
                "pageId": c["pageId"],
                "routeKind": c["route"]["routeKind"],
                "fullPath": c["route"]["fullPath"],
                "menuTrail": c["route"]["menuTrail"],
                "componentFile": c["route"]["componentFile"],
                "redirectTarget": c["route"]["redirectTarget"],
                "complexity": c["complexity"],
                "apiCallCount": len(c["apiCalls"]),
                "sharedComponentCount": len(c["componentClosure"]["sharedComponentsReferenced"]),
                "inDegree": in_degree[c["pageId"]],
                "outDegree": len(c["outboundNavigations"]),
            })

        dom_dir = DOMAINS_DIR / dom
        write_json(dom_dir / "nav-graph.json", {
            "schemaVersion": "frontend-domain-nav-graph/0.1",
            "menuDomain": dom,
            "counts": {
                "routes": len(nodes),
                "pages": sum(1 for n in nodes if n["routeKind"] == "page"),
                "layouts": sum(1 for n in nodes if n["routeKind"] == "layout"),
                "redirects": sum(1 for n in nodes if n["routeKind"] == "redirect"),
                "navigationEdges": len(edges),
                "resolvedNavigationEdges": sum(1 for e in edges if e["toPageId"] is not None),
            },
            "nodes": nodes,
            "edges": edges,
        })

        md = [
            f"# 菜单域索引与确定性导航图：`{dom}`",
            "",
            f"- 路由总数：**{len(nodes)}**（page={sum(1 for n in nodes if n['routeKind']=='page')} / layout={sum(1 for n in nodes if n['routeKind']=='layout')} / redirect={sum(1 for n in nodes if n['routeKind']=='redirect')}）",
            f"- 跨页跳转边：**{len(edges)}**（已解析目标路由：{sum(1 for e in edges if e['toPageId'] is not None)}）",
            "",
            "## 路由清单",
            "",
            "| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |",
            "| --- | --- | --- | --- | --- | ---: | ---: | ---: |",
        ]
        for n in nodes:
            title = " > ".join(n["menuTrail"]) if n["menuTrail"] else "-"
            md.append(f"| `{n['pageId']}` | `{n['routeKind']}` | `{n['fullPath']}` | {title} | `{n['complexity']}` | {n['apiCallCount']} | {n['sharedComponentCount']} | {n['inDegree']}/{n['outDegree']} |")
        (dom_dir / "INDEX.md").write_text("\n".join(md) + "\n", encoding="utf-8")

        readme_rows.append((
            dom,
            len(nodes),
            sum(1 for n in nodes if n["routeKind"] == "page"),
            sum(1 for n in nodes if n["routeKind"] == "redirect"),
            sum(n["apiCallCount"] for n in nodes),
            len(edges),
        ))

    readme = [
        "# `console-main` 一级菜单域索引总览",
        "",
        f"共 **{len(readme_rows)}** 个菜单域（21 个 `asyncRouterMap` 一级域 + `constant`），总计 **{len(contracts)}** 条路由。",
        "",
        "| 菜单域 | 路由总数 | 实体页 | 重定向 | 页面直接 API 调用 | 跳转边数 | 索引 | 跨页旅程 |",
        "| --- | ---: | ---: | ---: | ---: | ---: | --- | --- |",
    ]
    for dom, tot, pgs, reds, apis, edg in readme_rows:
        j_link = f"[{dom}/JOURNEYS.md]({dom}/JOURNEYS.md)" if (DOMAINS_DIR / dom / "JOURNEYS.md").is_file() else "-"
        readme.append(f"| `{dom}` | {tot} | {pgs} | {reds} | {apis} | {edg} | [{dom}/INDEX.md]({dom}/INDEX.md) | {j_link} |")
    (DOMAINS_DIR / "README.md").write_text("\n".join(readme) + "\n", encoding="utf-8")
    print(f"[W4b] Built nav graphs for {len(readme_rows)} domains ({len(contracts)} routes).")


if __name__ == "__main__":
    main()
