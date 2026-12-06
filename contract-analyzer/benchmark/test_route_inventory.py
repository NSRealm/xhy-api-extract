"""Verify the published 5.11 inventory against its source snapshot and independent counts."""
import argparse
import hashlib
import json
import re
import sqlite3
from contextlib import closing
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def load(path):
    return json.loads(path.read_text(encoding="utf-8"))


def check(ok, message):
    if not ok:
        raise ValueError(message)


def declared_path(prefix, suffix):
    if prefix and suffix:
        suffix = prefix.rstrip("/") + "/" + suffix.lstrip("/")
    return "/" + (suffix or prefix).lstrip("/")


def run(args):
    latest = load(args.output / "latest.json")
    manifest_file = args.output / latest["manifest"]
    folder = manifest_file.parent
    manifest = load(manifest_file)
    baseline = load(ROOT / "benchmark/routes-5.11.json")
    check(manifest["snapshot"] == latest["snapshot"] == folder.name, "Snapshot identity mismatch")
    check(set(manifest["services"]) == set(baseline["services"]), "Service set changed")
    lines = {}

    def excerpt(span):
        path = args.source / span["file"]
        if path not in lines:
            lines[path] = path.read_text(encoding="utf-8-sig").splitlines()
        a, b = span["startLine"], span["endLine"]
        check(1 <= a <= b <= len(lines[path]), f"Source line outside snapshot: {span}")
        selected = [s.encode("utf-16-le") for s in lines[path][a-1:b]]
        first, last = span["startCol"], span["endCol"]
        check(1 <= first <= len(selected[0]) // 2 and 1 <= last <= len(selected[-1]) // 2
              and (a < b or first <= last), f"Source column outside snapshot: {span}")
        selected[-1] = selected[-1][:last*2]
        selected[0] = selected[0][(first-1)*2:]
        return "\n".join(s.decode("utf-16-le") for s in selected)

    db_uri = (folder / "facts.sqlite").resolve().as_uri() + "?mode=ro"
    with closing(sqlite3.connect(db_uri, uri=True)) as db:
        check(db.execute("PRAGMA integrity_check").fetchone()[0] == "ok", "SQLite integrity")
        check(dict(db.execute("SELECT name,value FROM metadata")) ==
              {"snapshot": latest["snapshot"], "irVersion": manifest["irVersion"]}, "IR metadata mismatch")
        units = {owner: json.loads(payload)["sha256"] for owner, payload in
                 db.execute("SELECT owner,payload_json FROM fact WHERE kind='unit'")}
        for filename, expected in units.items():
            actual = hashlib.sha256((args.source / filename).read_bytes()).hexdigest()
            check(actual == expected, f"Source digest changed: {filename}")
        raw = {ident: (module, owner, json.loads(span), json.loads(payload))
               for ident, module, owner, span, payload in db.execute(
                   "SELECT id,module,owner,span_json,payload_json FROM fact WHERE kind='mapping'")}
        controllers = dict(db.execute("SELECT module,count(DISTINCT owner) FROM fact WHERE kind='controller' GROUP BY module"))
    all_paths = {}
    checked = set()
    covered = set()
    expected_paths = {(ident, declared_path(prefix, suffix))
                      for ident, (_, _, _, data) in raw.items()
                      for prefix in data["classMapping"]["paths"] for suffix in data["methodMapping"]["paths"]}
    any_methods = set()
    templated = locally_known = 0
    for module, counts in baseline["services"].items():
        service = manifest["services"][module]
        index = load(folder / service["index"])
        routes = index["routes"]
        check(index["module"] == module and index["applicationName"] == service["applicationName"], f"Index owner: {module}")
        check([controllers[module], len({r["handlerDeclaration"] for r in routes}), len(routes)] == counts, f"Baseline: {module}")
        check(not service["conflicts"] and not service["localConflicts"], f"New conflict: {module}")
        for row in routes:
            path, methods, cond = row["pathTemplate"], row["methods"], row["conditions"]
            key = [module, methods, path, cond["params"], cond["headers"], cond["consumes"], cond["produces"]]
            route_id = hashlib.sha256(json.dumps(key, separators=(",", ":"), ensure_ascii=False).encode()).hexdigest()
            check(route_id == row["routeId"] and route_id not in checked, f"Route identity: {path}")
            checked.add(route_id)
            ident = row["mappingFactId"]
            mod, owner, span, data = raw[ident]
            check(mod == module and row["handlerDeclaration"] == owner and row["methodEvidence"] == span
                  and row["classEvidence"] == data["typeSpan"], f"Foreign key: {path}")
            covered.add((ident, path))
            expected_methods = sorted(set(data["classMapping"]["methods"]) | set(data["methodMapping"]["methods"])) or "ANY"
            check(expected_methods == methods, f"HTTP method set: {path}")
            check(excerpt(span).startswith("@") and "Mapping" in excerpt(span), f"Missing method annotation: {span}")
            check(bool(excerpt(row["classEvidence"]).strip()), f"Missing controller evidence: {path}")
            if methods == "ANY":
                any_methods.add((module, owner))
            if "${" in path:
                templated += 1
                locally_known += row["localPath"] is not None
                preview = path
                for key, binding in row["bindings"].items():
                    if binding["value"] is None:
                        preview = None
                        break
                    if "evidence" in binding:
                        check(re.split(r"\s*=\s*", excerpt(binding["evidence"]).strip(), maxsplit=1) == [key, binding["value"]],
                              f"Bootstrap binding: {key}")
                    preview = preview.replace("${" + key + "}", binding["value"])
                check(preview == row["localPath"], f"Local path preview: {path}")
            all_paths[(module, path)] = row
    check(len(checked) == baseline["paths"] and len(any_methods) == baseline["anyMethods"]
          and templated == baseline["placeholderPaths"], "Cross-service totals")
    check(covered == expected_paths, "Published aliases and raw mapping facts differ")
    point = "/${minaCp.name}/wx/point/"
    aliases = [all_paths["xhy-api", point + suffix] for suffix in ("activeList", "userScoreList")]
    check(aliases[0]["mappingFactId"] == aliases[1]["mappingFactId"] and all(r["localPath"] is None for r in aliases), "Path aliases")
    leader = all_paths["xhy-declare-service", "/admin/declaration/expert/markLeader"]
    check(leader["methods"] == ["GET"] and "#markLeader(" in leader["handlerDeclaration"], "markLeader route")
    callback = all_paths["xhy-super-admin", "/superAdmin/xinchacha/eventCallback"]
    check(callback["methods"] == ["POST"] and callback["conditions"]["produces"] == ["text/plain"], "Callback media condition")
    sockets = [c for c in load(folder / "candidates.json") if c["category"] == "websocket"]
    check(len(sockets) == 1 and "@ServerEndpoint" in excerpt(sockets[0]["span"]), "WebSocket evidence")
    check(manifest["diagnosticCount"] == 0 and load(folder / "diagnostics.json") == [], "Discovery issues require review")
    print(f"PASS: {len(units)} source digests, {len(checked)} route IDs and source references, "
          f"{len(any_methods)} ANY methods, {templated} templated paths ({locally_known} local expansions), 1 WebSocket")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, default=ROOT.parent / "xhy-5.11/xhy")
    parser.add_argument("--output", type=Path, default=ROOT / "reports/route-inventory")
    run(parser.parse_args())
