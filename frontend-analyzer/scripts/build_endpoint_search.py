"""Build the API-level search entries from reconciled calls and page narratives."""
import argparse
from collections import defaultdict
import json
from pathlib import Path
import re
from tempfile import NamedTemporaryFile

from reconcile_backend_v1 import BACKEND_ROOT, FRONTEND_ROOT, load_locked_backend_snapshot, read_json


OUT_DIR = FRONTEND_ROOT / "out"
INDEX_PATH = OUT_DIR / "api-index" / "endpoint-search.json"
ANNOTATIONS_PATH = FRONTEND_ROOT / "rules" / "endpoint-search-annotations.json"
REFRESH = re.compile(r"^\s*(?:重新调用|重新拉取|重新查询|重新加载|刷新)")


def actions_by_call(narrative):
    actions = defaultdict(list)
    for step in narrative["lifecycleInit"]:
        for call_id in step["coveredCallIds"]:
            actions[call_id].append({
                "role": "initialization", "name": step["hook"], "step": step["order"],
            })

    for flow in narrative["userFlows"]:
        action_calls = {
            call_id for step in flow["steps"] if not REFRESH.match(step["action"])
            for call_id in step["coveredCallIds"]
        }
        for step in flow["steps"]:
            if REFRESH.match(step["action"]):
                role = "refresh"
            else:
                role = "primary" if len(action_calls) == 1 else "related"
            for call_id in step["coveredCallIds"]:
                actions[call_id].append({
                    "role": role, "name": flow["name"], "flowId": flow["flowId"], "step": step["order"],
                })
    return actions


def matched_route_ids(match):
    if match["driftFlags"]:
        return []
    if match["status"] == "MATCHED_ENUM_EXPANDED":
        return sorted({
            v["routeIds"][0] for v in match["resolvedVariants"]
            if len(v["routeIds"]) == 1 and v["matchCertainty"] != "candidate"
        })
    if (
        match["status"] in ("MATCHED_EXACT", "MATCHED_TEMPLATE")
        and match["matchCertainty"] != "candidate"
        and len(match["routeIds"]) == 1
    ):
        return match["routeIds"]
    return []


def build_index(out_dir=OUT_DIR):
    snapshot = read_json(out_dir / "api-index" / "reconciliation.json")["sourceSnapshot"]
    backend = load_locked_backend_snapshot()
    if snapshot["backendSnapshot"] != backend["snapshot"]:
        raise ValueError("前端对账与后端 HTTP 契约快照不一致")

    titles = {
        row["routeId"][:16]: row["summary"]
        for index in sorted((BACKEND_ROOT / "out" / "contracts").glob("*/index.json"))
        for row in read_json(index)["routes"] if row.get("summary")
    }
    entries = {}
    call_index = defaultdict(set)
    for kind, directory in (
        ("page", out_dir / "pages" / "contracts"), ("component", out_dir / "components"),
    ):
        for file in sorted(directory.glob("*.json")):
            contract = read_json(file)
            actions = actions_by_call(read_json(out_dir / "pages" / "narratives" / file.name)) if kind == "page" else {}
            menu = contract.get("route", {}).get("menuTrail", [])
            for call in contract["apiCalls"]:
                request = call["effectiveRequest"]
                method = request["httpMethod"]
                if method == "UNKNOWN":
                    continue
                call_id = call["callId"]
                for route_id in matched_route_ids(call["backendMatch"]):
                    route = backend["routeMeta"][route_id]
                    if method not in route["methods"] and "ANY" not in route["methods"]:
                        continue
                    path = route["resolvedPath"] or route["pathTemplate"]
                    key = (route_id, method, request["contentType"])
                    if key not in entries:
                        entries[key] = {
                            "routeId": route_id,
                            "service": route["service"],
                            "method": method,
                            "path": path,
                            "contentType": request["contentType"],
                            "name": titles.get(route_id[:16], path),
                            "aliases": [],
                            "actions": [],
                            "callSites": [],
                        }
                    entry = entries[key]
                    call_index[call_id].add(key)
                    entry["actions"].extend(
                        {"ownerId": file.stem, "callId": call_id, **action}
                        for action in actions.get(call_id, [])
                    )
                    entry["callSites"].append({
                        "ownerType": kind,
                        "ownerId": file.stem,
                        "callId": call_id,
                        "menuTrail": menu,
                        "apiExportRef": call["apiExportRef"],
                        "triggerLabel": call["invokedFrom"]["triggerLabel"],
                        "invocationGuard": call["invocationGuard"],
                        "matchCertainty": call["backendMatch"]["matchCertainty"],
                        "requestFieldsPassed": call["requestFieldsPassed"],
                        **({"queryFields": request["queryFields"]} if "queryFields" in request else {}),
                        "evidence": call["evidence"],
                    })

    annotated = set()
    for annotation in read_json(ANNOTATIONS_PATH):
        matches = [
            key for key in call_index[annotation["callId"]]
            if entries[key]["method"] == annotation["method"] and entries[key]["path"] == annotation["path"]
        ]
        if len(matches) != 1 or matches[0] in annotated:
            raise ValueError(f"检索标注须唯一匹配调用和接口: {annotation['callId']}")
        key = matches[0]
        annotated.add(key)
        entries[key].update(
            name=annotation["name"], aliases=annotation["aliases"], searchAction=annotation["action"],
            annotationCallId=annotation["callId"],
        )

    for entry in entries.values():
        if entry["name"] == entry["path"]:
            names = {action["name"] for action in entry["actions"] if action["role"] == "primary"}
            if len(names) == 1:
                entry["name"] = next(iter(names))

    items = sorted(entries.values(), key=lambda e: (e["service"], e["path"], e["method"], e["contentType"], e["routeId"]))
    return {
        "schemaVersion": "frontend-endpoint-search/0.1",
        "sourceSnapshot": snapshot,
        "counts": {
            "entries": len(items),
            "backendRoutes": len({entry["routeId"] for entry in items}),
            "entriesWithPageActions": sum(any(a["role"] == "primary" for a in e["actions"]) for e in items),
            "annotatedEntries": len(annotated),
        },
        "entries": items,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out-dir", type=Path, default=OUT_DIR)
    parser.add_argument("--check", action="store_true", help="Compare the saved index against a fresh build")
    args = parser.parse_args()
    index_path = args.out_dir / "api-index" / INDEX_PATH.name
    index = build_index(args.out_dir)
    if args.check:
        if not index_path.is_file() or read_json(index_path) != index:
            raise SystemExit(f"接口检索条目已过期: {index_path}")
    else:
        with NamedTemporaryFile(dir=index_path.parent, delete=False) as stream:
            draft = Path(stream.name)
        try:
            draft.write_text(json.dumps(index, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")
            draft.replace(index_path)
        finally:
            draft.unlink(missing_ok=True)
    print(json.dumps(index["counts"], ensure_ascii=False))


if __name__ == "__main__":
    main()
