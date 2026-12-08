"""Evaluate exact endpoint ranking against the generated search entries."""
import argparse
import json
from pathlib import Path
import re

from evaluate_phase4_rag import JointBM25Index


ROOT = Path(__file__).resolve().parents[1]
INDEX_PATH = ROOT / "out" / "api-index" / "endpoint-search.json"
QUERIES_PATH = ROOT / "benchmark" / "endpoint-search" / "queries.json"
REQUEST = re.compile(r"(?:(GET|POST|PUT|DELETE|PATCH)\s+)?(/[^\s?]+)", re.IGNORECASE)
ROUTE_ID = re.compile(r"[a-f0-9]{16}(?:[a-f0-9]{48})?")
ACTION_CUES = [
    ("export", re.compile(r"导出|导出来|导成表")),
    ("sync", re.compile(r"同步|补齐")),
    ("save", re.compile(r"保存|存下来")),
    ("read", re.compile(r"查询|查一查|查看|看看|哪些|多少|给我看")),
    ("update", re.compile(r"更新|修改|调整|更换|编辑|改完")),
    ("create", re.compile(r"新增|新建|创建|添加|发起")),
]


def request_key(entry):
    return f"{entry['method']} {entry['path']}"


class EndpointSearch:
    def __init__(self, entries):
        self.entries = entries
        self.index = JointBM25Index()
        for number, entry in enumerate(entries):
            primary_actions = {action["name"] for action in entry["actions"] if action["role"] == "primary"}
            menus = {" ".join(site["menuTrail"]) for site in entry["callSites"] if site["menuTrail"]}
            exports = {
                site["apiExportRef"].rsplit("#", 1)[-1] for site in entry["callSites"] if site["apiExportRef"]
            }
            text = " ".join([
                entry["path"], *entry["aliases"], *sorted(primary_actions), *sorted(menus), *sorted(exports),
            ])
            self.index.add_doc(
                str(number), "endpoint", entry["name"], text,
                {entry["path"], entry["routeId"], entry["routeId"][:16], *exports}, chunk_md=False,
            )
        self.index.finalize()

    def search(self, query, limit=5):
        query = query.strip()
        request = REQUEST.fullmatch(query)
        if request:
            method, path = request.groups()
            return [
                entry for entry in self.entries
                if entry["path"] == path and (method is None or entry["method"] == method.upper())
            ][:limit]
        if ROUTE_ID.fullmatch(query):
            return [entry for entry in self.entries if entry["routeId"].startswith(query)][:limit]
        candidates = self.index.search(query, top_k=max(limit, 50))
        action = next((kind for kind, cue in ACTION_CUES if cue.search(query)), None)
        ranked = []
        for doc_id, score in candidates:
            entry = self.entries[int(doc_id)]
            entry_action = entry.get("searchAction")
            if action and entry_action == action:
                score *= 1.5
            elif action and entry_action and "read" in (action, entry_action):
                score *= 0.75
            ranked.append((entry, score))
        ranked.sort(key=lambda match: -match[1])
        return [entry for entry, _ in ranked[:limit]]


def evaluate(search, cases):
    requests = {request_key(entry) for entry in search.entries}
    results = []
    for case in cases:
        expected = case["expected"]
        route_id = case.get("expectedRouteId")
        distractors = case.get("distractors", [])
        gold_routes = {
            entry["routeId"] for entry in search.entries
            if request_key(entry) == expected and route_id and entry["routeId"].startswith(route_id)
        }
        if (expected and len(gold_routes) != 1) or any(key not in requests or key == expected for key in distractors):
            raise ValueError(f"评测用例引用了无效接口: {case['id']}")
        ranked = search.search(case["query"])
        ranks = [
            rank for rank, entry in enumerate(ranked, start=1)
            if request_key(entry) == expected and entry["routeId"] in gold_routes
        ]
        results.append({
            "id": case["id"], "query": case["query"], "expected": expected, "expectedRouteId": route_id,
            "ranked": [{"request": request_key(entry), "routeId": entry["routeId"]} for entry in ranked],
            "top1": (1 in ranks) if expected else not ranked,
            "top5": bool(ranks) if expected else not ranked,
            "distractors": distractors,
        })
    positives = [result for result in results if result["expected"]]
    negatives = [result for result in results if not result["expected"]]
    return {
        "passed": bool(results) and all(result["top1"] for result in results),
        "queries": len(results),
        "positiveQueries": len(positives),
        "top1Hits": sum(result["top1"] for result in positives),
        "top5Hits": sum(result["top5"] for result in positives),
        "noResultQueries": len(negatives),
        "noResultPassed": sum(result["top1"] for result in negatives),
        "results": results,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--index", type=Path, default=INDEX_PATH)
    parser.add_argument("--query", help="Search a Chinese business phrase, method and path, or routeId")
    parser.add_argument("--report", type=Path)
    parser.add_argument("--strict", action="store_true")
    args = parser.parse_args()
    search = EndpointSearch(json.loads(args.index.read_text(encoding="utf-8"))["entries"])

    if args.query is not None:
        results = search.search(args.query)
        display_fields = ("name", "service", "method", "path", "contentType", "routeId")
        print(json.dumps([{key: entry[key] for key in display_fields} for entry in results],
                         ensure_ascii=False, indent=2))
        return

    cases = json.loads(QUERIES_PATH.read_text(encoding="utf-8"))
    report = evaluate(search, cases)
    if args.report:
        args.report.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({key: value for key, value in report.items() if key != "results"},
                     ensure_ascii=False))
    for result in report["results"]:
        if not result["top1"]:
            print(json.dumps(result, ensure_ascii=False))
    if args.strict and not report["passed"]:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
