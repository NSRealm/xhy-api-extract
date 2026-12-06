"""Discover Spring MVC declarations in the active Maven reactor and publish a snapshot."""
import argparse
import hashlib
import json
import os
import re
import shutil
import sqlite3
import subprocess
import tempfile
import zipfile
from collections import Counter, defaultdict
from pathlib import Path
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[1]
VERSION = "0.2.1"
CONDITIONS = ("params", "headers", "consumes", "produces")
PLACEHOLDER = re.compile(r"\$\{([^{}:]+)(?::([^{}]*))?\}")


def canonical(value):
    return json.dumps(value, ensure_ascii=False, sort_keys=True, separators=(",", ":"))


def digest(value):
    return hashlib.sha256(canonical(value).encode("utf-8")).hexdigest()


def dump(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def reactor(source):
    visited = {}

    def visit(folder):
        name = folder.relative_to(source).as_posix()
        if name in visited:
            return
        pom = (folder / "pom.xml").read_bytes()
        visited[name] = hashlib.sha256(pom).hexdigest()
        xml = ElementTree.fromstring(pom)
        for child in xml.findall("./{*}modules/{*}module"):
            visit((folder / child.text.strip()).resolve())

    visit(source)
    return visited


def build_jar():
    mvn = shutil.which("mvn")
    bundled = ROOT / ".tools/apache-maven-3.9.9/bin" / ("mvn.cmd" if os.name == "nt" else "mvn")
    command = [str(bundled) if bundled.exists() else mvn or "mvn", "-q"]
    cache = ROOT / ".m2-spike"
    if cache.is_dir():
        command.extend(["-o", f"-Dmaven.repo.local={cache}"])
    subprocess.run(command + ["-f", str(ROOT / "route-discovery/pom.xml"), "package"], check=True)
    return ROOT / f"route-discovery/target/route-discovery-{VERSION}.jar"


def init_store(db):
    db.executescript("""
        CREATE TABLE fact(id TEXT PRIMARY KEY, module TEXT NOT NULL, kind TEXT NOT NULL,
            owner TEXT NOT NULL, span_json TEXT NOT NULL, payload_json TEXT NOT NULL, service_context TEXT);
        CREATE INDEX fact_lookup ON fact(kind,module,service_context,owner);
        CREATE TABLE metadata(name TEXT PRIMARY KEY, value TEXT NOT NULL);
    """)


def insert(db, fact):
    if fact["irVersion"] != VERSION:
        raise ValueError(f"Unexpected IR version: {fact['irVersion']}")
    db.execute("INSERT OR IGNORE INTO fact VALUES(?,?,?,?,?,?,?)",
               (digest(fact), fact["module"], fact["kind"], fact["owner"],
                canonical(fact["span"]), canonical(fact["payload"]), fact["serviceContext"]))


def facts(db, kind):
    query = "SELECT id,module,owner,span_json,payload_json FROM fact WHERE kind=? ORDER BY module,owner,id"
    for ident, module, owner, span, payload in db.execute(query, (kind,)):
        yield ident, module, owner, json.loads(span), json.loads(payload)


def config_facts(source, modules, db):
    # Only properties consumed by route templates or service identity enter the fact database.
    keys = {"spring.application.name"}
    for _, _, _, _, payload in facts(db, "mapping"):
        for level in ("classMapping", "methodMapping"):
            for path in payload[level]["paths"]:
                keys.update(match[0] for match in PLACEHOLDER.findall(path))
    for module in modules:
        path = source / module / "src/main/resources/bootstrap.properties"
        if not path.is_file():
            continue
        for i, line in enumerate(path.read_text(encoding="utf-8-sig").splitlines(), 1):
            key, sep, value = line.strip().partition("=")
            if sep and key.strip() in keys:
                span = {"file": path.relative_to(source).as_posix(), "startLine": i, "endLine": i,
                        "startCol": 1, "endCol": max(1, len(line.encode("utf-16-le")) // 2)}
                insert(db, {"irVersion": VERSION, "kind": "config", "module": module, "serviceContext": module, "owner": key.strip(),
                            "span": span, "payload": {"key": key.strip(), "value": value.strip(), "source": "bootstrap.properties"}})


def join_path(prefix, suffix):
    if not suffix:
        path = prefix
    elif not prefix:
        path = suffix
    else:
        path = prefix.rstrip("/") + "/" + suffix.lstrip("/")
    return path if path.startswith("/") else "/" + path


def resolve_template(template, config):
    bindings = {}

    def substitute(match):
        key, default = match.groups()
        local = config.get(key)
        value = local["value"] if local else default
        bindings[key] = local or {"value": value, "source": "placeholder-default" if default is not None else "external-or-missing"}
        return value if value is not None else match.group()

    path = PLACEHOLDER.sub(substitute, template)
    return bindings, None if "${" in path else path


def route_key(module, methods, path, conditions):
    return [module, methods, path, *(conditions[k] for k in CONDITIONS)]


def inventory(db, service_config):
    entries = defaultdict(list)
    issues = []
    for ident, module, owner, span, payload in facts(db, "mapping"):
        parent, method = payload["classMapping"], payload["methodMapping"]
        issue = {"severity": "error", "factId": ident, "module": module, "span": span}
        if module not in service_config:
            issues.append({**issue, "code": "UNASSIGNED_SERVICE"})
            continue
        unresolved = parent["unresolved"] + method["unresolved"]
        if unresolved:
            issues.append({**issue, "code": "UNRESOLVED_MAPPING_ATTRIBUTE", "attributes": unresolved})
            if any(a["attribute"] not in ("value", "path") for a in unresolved):
                continue
        # Spring derives media expressions from these headers. Keep unsupported combinations explicit.
        if any(re.match(r"^!?(?:accept|content-type)(?:!?=|$)", h, re.I) for h in parent["headers"] + method["headers"]):
            issues.append({**issue, "code": "MEDIA_HEADER_CONDITION"})
            continue
        methods = sorted(set(parent["methods"] + method["methods"])) or "ANY"
        conditions = {k: sorted(set(method[k] or parent[k])) if k in ("consumes", "produces")
                      else sorted(set(parent[k] + method[k])) for k in CONDITIONS}
        for prefix in sorted(set(parent["paths"])):
            for suffix in sorted(set(method["paths"])):
                # AntPathMatcher combines wildcard prefixes specially. Preserve candidates for review.
                if suffix and "*" in prefix:
                    issues.append({**issue, "code": "PATTERN_COMBINE"})
                    continue
                path = join_path(prefix, suffix)
                bindings, local_path = resolve_template(path, service_config[module])
                entries[module].append({"routeId": digest(route_key(module, methods, path, conditions)),
                    "methods": methods, "pathTemplate": path, "conditions": conditions, "bindings": bindings,
                    "localPath": local_path, "handlerDeclaration": owner, "mappingFactId": ident,
                    "classEvidence": payload["typeSpan"], "methodEvidence": span})
    return entries, issues


def collisions(rows, module, local=False):
    groups = defaultdict(set)
    for row in rows:
        key = row["localPath"] if local else row["pathTemplate"]
        if key is not None:
            groups[digest(route_key(module, row["methods"], key, row["conditions"]))].add((row["routeId"], row["mappingFactId"]))
    return [{"key": k, "candidates": sorted(values)} for k, values in sorted(groups.items()) if len(values) > 1]


def publish_files(db, stage, poms, jar):
    configs = defaultdict(dict)
    for _, module, key, span, data in sorted(facts(db, "config"), key=lambda f: f[3]["startLine"]):
        configs[module][key] = {"value": data["value"], "source": data["source"], "evidence": span}
    services = {m: cfg for m, cfg in configs.items() if "spring.application.name" in cfg}
    if not services:
        raise ValueError("No active service has a spring.application.name in bootstrap.properties")
    rows, issues = inventory(db, services)
    report = {}
    for module, config in sorted(services.items()):
        items = sorted(rows[module], key=lambda r: (r["pathTemplate"], canonical(r["methods"]), r["routeId"], r["mappingFactId"]))
        # Several aliases on one declaration can expand to the same path. Keep different handlers as candidates.
        unique = {(r["routeId"], r["mappingFactId"]): r for r in items}
        items = list(unique.values())
        count = db.execute("SELECT count(DISTINCT owner) FROM fact WHERE module=? AND kind=?", (module, "controller")).fetchone()[0]
        mapped = db.execute("SELECT count(DISTINCT owner) FROM fact WHERE module=? AND kind='mapping'", (module,)).fetchone()[0]
        data = {"applicationName": config["spring.application.name"]["value"], "controllers": count, "methods": mapped,
                "paths": len(items), "anyMethods": len({r["handlerDeclaration"] for r in items if r["methods"] == "ANY"}),
                "placeholderPaths": sum("${" in r["pathTemplate"] for r in items),
                "unresolvedLocalPaths": sum(r["localPath"] is None for r in items)}
        index = f"services/{module}.json"
        dump(stage / index, {"module": module, "applicationName": data["applicationName"], "routes": items})
        report[module] = {**data, "index": index, "conflicts": collisions(items, module), "localConflicts": collisions(items, module, True)}
    candidates = [{"module": m, "owner": owner, "span": s, **p} for _, m, owner, s, p in facts(db, "registration")]
    diagnostics = [{"module": m, "owner": owner, "span": s, **p} for _, m, owner, s, p in facts(db, "diagnostic")]
    dump(stage / "candidates.json", candidates)
    dump(stage / "diagnostics.json", diagnostics + issues)
    # Hash uncompressed engine classes, independent of Maven's ZIP timestamps.
    with zipfile.ZipFile(jar) as archive:
        engine = {n: hashlib.sha256(archive.read(n)).hexdigest() for n in sorted(archive.namelist())
                  if n.startswith("com/codetosummary/routes/") and n.endswith(".class")}
    inputs = [ROOT / "route-discovery/pom.xml", ROOT / "docs/08-source-fact.schema.json", Path(__file__)]
    fingerprint = digest([VERSION, poms, engine, [hashlib.sha256(f.read_bytes()).hexdigest() for f in inputs],
                          [r[0] for r in db.execute("SELECT id FROM fact ORDER BY id")]])
    db.executemany("INSERT INTO metadata VALUES(?,?)", [("irVersion", VERSION), ("snapshot", fingerprint)])
    totals = {k: sum(s[k] for s in report.values()) for k in
              ("controllers", "methods", "paths", "anyMethods", "placeholderPaths", "unresolvedLocalPaths")}
    counts = dict(db.execute("SELECT kind,count(*) FROM fact GROUP BY kind ORDER BY kind"))
    manifest = {"snapshot": fingerprint, "irVersion": VERSION, "scope": "direct Spring MVC declarations in the active reactor",
                "engine": "Eclipse JDT 3.30.0, Java 8 source", "modulesScanned": sorted(poms), "factCounts": counts,
                "totals": totals, "services": report, "candidateCounts": dict(Counter(c["category"] for c in candidates)),
                "diagnosticCount": len(diagnostics) + len(issues)}
    dump(stage / "manifest.json", manifest)
    return manifest


def compare(manifest, baseline):
    expected = json.loads(baseline.read_text(encoding="utf-8"))
    actual = {k: manifest["totals"][k] for k in expected if k != "services"}
    actual["services"] = {k: [v["controllers"], v["methods"], v["paths"]] for k, v in manifest["services"].items()}
    if actual != expected:
        raise ValueError("Baseline differs:\n" + json.dumps({"expected": expected, "actual": actual}, indent=2))


def route_ids(snapshot):
    manifest = json.loads((snapshot / "manifest.json").read_text(encoding="utf-8"))
    result = set()
    for service in manifest["services"].values():
        rows = json.loads((snapshot / service["index"]).read_text(encoding="utf-8"))["routes"]
        result.update(row["routeId"] for row in rows)
    return result


def run(args):
    source, output = args.source.resolve(), args.output.resolve()
    poms = reactor(source)
    jar = args.jar.resolve() if args.jar else build_jar()
    output.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix=".build-", dir=output) as temp:
        work = Path(temp)
        stage = work / "snapshot"
        stage.mkdir()
        raw = work / "facts.ndjson"
        modules = sorted(m for m in poms if (source / m / "src/main/java").is_dir())
        with raw.open("wb") as stream:
            subprocess.run(["java", "-Xmx1g", "-jar", str(jar), str(source), *modules], stdout=stream, check=True)
        db = sqlite3.connect(stage / "facts.sqlite")
        try:
            with db:
                init_store(db)
                with raw.open(encoding="utf-8") as stream:
                    for line in stream:
                        insert(db, json.loads(line))
                config_facts(source, poms, db)
                manifest = publish_files(db, stage, poms, jar)
                if args.check_baseline:
                    compare(manifest, ROOT / "benchmark/routes-5.11.json")
        finally:
            db.close()
        dest = output / "snapshots" / manifest["snapshot"]
        dest.parent.mkdir(exist_ok=True)
        try:
            stage.rename(dest)
        except OSError:
            if not dest.is_dir() or (dest / "manifest.json").read_bytes() != (stage / "manifest.json").read_bytes():
                raise
        latest = {"snapshot": manifest["snapshot"], "manifest": f"snapshots/{dest.name}/manifest.json"}
        current = output / "latest.json"
        previous = json.loads(current.read_text(encoding="utf-8")) if current.exists() else {}
        if previous.get("snapshot") == dest.name:
            print(f"Verified existing snapshot: {dest / 'manifest.json'}")
            return
        latest["previousSnapshot"] = previous.get("snapshot")
        if previous:
            before = route_ids(output / "snapshots" / previous["snapshot"])
            after = route_ids(dest)
            latest["addedRouteIds"] = sorted(after - before)
            latest["removedRouteIds"] = sorted(before - after)
        dump(work / "latest.json", latest)
        os.replace(work / "latest.json", output / "latest.json")
        print(canonical(manifest["totals"]))
        print(f"{dest / 'manifest.json'} (diagnostics={manifest['diagnosticCount']})")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, default=ROOT.parent / "xhy-5.11/xhy")
    parser.add_argument("--output", type=Path, default=ROOT / "reports/route-inventory")
    parser.add_argument("--jar", type=Path, help="Use a prebuilt route-discovery jar")
    parser.add_argument("--check-baseline", action="store_true", help="Require an exact match with the independent 5.11 counts")
    run(parser.parse_args())
