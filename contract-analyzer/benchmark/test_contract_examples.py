"""Check the HTTP schema, independent golden assertions and source references offline."""
import argparse
import copy
import hashlib
import json
import sqlite3
import sys
from contextlib import closing
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent
sys.path.insert(0, str(ROOT / "scripts"))
from contract_validation import SourceFiles, linked, relations, require
from offline_schema import offline_validator, read_json


def by(items, **expected):
    matches = [item for item in items if all(item.get(k) == v for k, v in expected.items())]
    require(len(matches) == 1, f"Expected one {expected}, found {len(matches)}")
    return matches[0]


def mark_relations(contract):
    effects, responses = contract["behavior"], contract["responses"]
    write = by(effects, kind="write", target="xhy_project_expert_group_user")
    require(write["operation"] == "expertGroupUserDao.updateById(groupUser)", "Wrong persistence operation")
    member = by(effects, kind="read", operation="expertGroupUserDao.getById(id)")
    leader = by(effects, kind="read", operation="expertGroupUserDao.getLeaderByGroupId(groupUser.getShId(), groupUser.getGroupId())")
    required = linked(effects, write["mustFollow"])
    require(member in required and leader not in required, "Member read is required, leader read is conditional")
    require(any(effects[e["effect"]] == leader and any(g["expression"] == "isLeader" and g["outcome"] for g in e["guards"])
                for e in write["conditionalFollow"]), "Conditional leader edge missing")
    require(any(x["startLine"] == 254 and x["file"].endswith("/ExpertGroupServiceImpl.java")
                for x in linked(contract["evidence"], write["evidence"])), "Write evidence must refer to updateById")
    require(any(e["kind"] == "return" and write in linked(effects, e["mustFollow"])
                and "responseRef" in e and responses[e["responseRef"]]["businessCode"] == 0 for e in effects),
            "Wrong success edge")
    for e in effects:
        if e["kind"] == "throw" and e["target"] == "cn.hutool.core.exceptions.ValidateException":
            require(responses[e["responseRef"]]["businessCode"] == 447, "Wrong handler response")


def mutate(original, path, operation):
    changed = copy.deepcopy(original)
    obj = changed
    for key in path[:-1]:
        obj = by(obj, **key) if isinstance(key, dict) else obj[key]
    if operation is DELETE:
        if isinstance(path[-1], dict):
            obj.remove(by(obj, **path[-1]))
        else:
            del obj[path[-1]]
    else:
        obj[path[-1]] = operation
    return changed


DELETE = object()


def exported_candidates(output):
    current = read_json(output / "latest.json")
    folder = (output / current["manifest"]).parent
    index = read_json(folder / "xhy-declare-service" / "index.json")["routes"]
    for method, case in (("markLeader", "mark-leader"), ("expertStat", "expert-stat")):
        row = by(index, pathTemplate=f"/admin/declaration/expert/{method}")
        yield case, folder / "xhy-declare-service" / row["file"]


def run(args):
    source = SourceFiles(args.source)
    examples = HERE / "contracts"
    mark = read_json(examples / "mark-leader.json")
    stat = read_json(examples / "expert-stat.projection.json")
    with offline_validator() as compile_schema:
        shape = compile_schema(read_json(ROOT / "docs/07-http-contract.schema.json"))
        mark_sem = compile_schema(read_json(examples / "mark-leader.expected.schema.json"))
        stat_sem = compile_schema(read_json(examples / "expert-stat.expected.schema.json"))
        ir = compile_schema(read_json(ROOT / "docs/08-source-fact.schema.json"))

        candidates = list(exported_candidates(args.export)) if args.export else []
        if args.candidate:
            candidates.append((args.case, args.candidate))
        for case, path in candidates:
            candidate = read_json(path)
            if args.export or case == "mark-leader" or "contractVersion" in candidate:
                require(shape(candidate).valid, "Candidate fails the shared HTTP format")
                relations(candidate, source)
            expected = mark_sem if case == "mark-leader" else stat_sem
            require(expected(candidate).valid, f"Candidate fails the {case} semantic oracle")
            if case == "mark-leader":
                mark_relations(candidate)
            print(f"PASS: {case} candidate {path}")

        for check, doc in ((shape, mark), (mark_sem, mark), (stat_sem, stat)):
            result = check(doc)
            require(result.valid, str(result.output("basic"))[:1500] if not result.valid else "")
        relations(mark, source)
        mark_relations(mark)
        ok, invalid = {"businessCode": 0}, {"businessCode": 447}
        write, ret = {"kind": "write"}, {"kind": "return"}
        inputs = ["request", "inputs"]
        node = ["responses", ok, "bodySchema", "properties", "data", "properties"]
        wrong_route = [(["route", "methods"], ["POST"]), (["route", "pathTemplate"], "/wrong")]
        mark_cases = wrong_route + [
            (inputs + ["query.id", "in"], "header"), (inputs + ["query.id", "clientRequired"], False),
            (inputs + ["query.shId"], {**mark["request"]["inputs"]["query.id"], "name": "shId"}),
            (["responses", ok, "bodySchema", "properties", "data"], {"type": "null"}),
            (["responses", invalid, "httpStatus"], 447), (["responses", {"businessCode": 426}, "businessCode"], 200),
            (["behavior", write], DELETE), (["behavior", write, "kind"], "read"), (["behavior", write, "guards"], []),
            (["behavior", ret, "mustFollow"], []), (["behavior", {"operation": "组内只能设置一名组长！"}], DELETE),
            (["evidence", {"startLine": 253, "endLine": 254}, "startLine"], 252),
            (["behavior", write, "mustFollow"], [0, 3]), (["behavior", write, "conditionalFollow", 0, "effect"], 0),
            (["behavior", write, "guards", {"expression": "leader != null && !leader.getId().equals(id)"}, "appliesWhen"], DELETE),
            (["behavior", ret, "responseRef"], 1), (["security", "signature", "state"], "not_applicable"),
            (["security", "rateLimit", "state"], "conditional"),
        ]
        stat_cases = wrong_route + [
            (["handler", "declaredReturnType"], stat["handler"]["declaredReturnType"].replace("DeclareExpertStatDto", "Other")),
            (node + ["records"], {"type": "array"}), (node + ["list"], DELETE),
            (node + ["list", "items", "properties", "userId", "type"], "integer"), (node + ["total", "type"], "string"),
            (node + ["list", "items", "properties", "reviewedCount"], DELETE),
        ]
        for path, value in mark_cases:
            changed = mutate(mark, path, value)
            require(shape(changed).valid, f"Semantic mutation must pass the shared schema: {path}")
            if mark_sem(changed).valid:
                try:
                    relations(changed, source)
                    mark_relations(changed)
                except (ValueError, IndexError, KeyError):
                    continue
                raise ValueError(f"Accepted wrong markLeader fact: {path}")
        for path, value in stat_cases:
            require(not stat_sem(mutate(stat, path, value)).valid, f"Accepted wrong expertStat fact: {path}")

        # Reorder all three arrays and remap their local references, preserving the facts.
        reordered = copy.deepcopy(mark)
        def reverse_refs(node):
            if isinstance(node, dict):
                for k, v in node.items():
                    if k == "evidence": node[k] = [len(mark["evidence"]) - 1 - i for i in v]
                    elif k == "mustFollow": node[k] = [len(mark["behavior"]) - 1 - i for i in v]
                    elif k == "effect": node[k] = len(mark["behavior"]) - 1 - v
                    elif k == "responseRef": node[k] = len(mark["responses"]) - 1 - v
                    else: reverse_refs(v)
            elif isinstance(node, list):
                for v in node: reverse_refs(v)
        reverse_refs({k: v for k, v in reordered.items() if k != "evidence"})
        for k in ("behavior", "responses", "evidence"): reordered[k].reverse()
        by(reordered["responses"], businessCode=0)["bodySchema"]["required"].reverse()
        require(shape(reordered).valid and mark_sem(reordered).valid, "Array order changes result")
        relations(reordered, source)
        mark_relations(reordered)

        incomplete = copy.deepcopy(mark)
        for d in incomplete["diagnostics"]: d["severity"] = "warning"
        require(not shape(incomplete).valid, "A partial contract needs a blocking diagnostic")
        complete = copy.deepcopy(incomplete)
        complete["status"] = "RESOLVED"
        for p in complete["security"].values():
            if p["state"] == "unknown": p["state"] = "not_applicable"
        complete["diagnostics"][0]["severity"] = "info"
        require(shape(complete).valid, "RESOLVED must allow warnings and info")
        require(not shape(mutate(complete, ["diagnostics", 0, "severity"], "error")).valid, "RESOLVED accepted an error")
        format_cases = [
            (["security"], DELETE), (["security", "rateLimit"], DELETE), (["diagnostics", 0, "severity"], DELETE),
            (inputs + ["query.id", "wireSchema"], True), (["responses", ok, "bodySchema"], False),
            (["responses", ok, "bodySchema", "properties", "errno"], True),
            (inputs + ["query.id", "wireSchema"], {"$ref": "https://invalid.example/schema"}),
            (["evidence", 0, "startCol"], 1), (["behavior", write, "after"], [0]),
        ]
        for path, value in format_cases:
            require(not shape(mutate(mark, path, value)).valid, f"Invalid format accepted: {path}")
        if args.facts:
            with closing(sqlite3.connect(args.facts.resolve().as_uri() + "?mode=ro", uri=True)) as db:
                version = db.execute("SELECT value FROM metadata WHERE name='irVersion'").fetchone()[0]
                records = db.execute("SELECT id,module,kind,owner,span_json,payload_json,service_context FROM fact ORDER BY kind,id")
                count = 0
                for ident, module, kind, owner, span, payload, context in records:
                    value = {"irVersion": version, "module": module, "serviceContext": context, "kind": kind, "owner": owner,
                             "span": json.loads(span), "payload": json.loads(payload)}
                    raw = json.dumps(value, ensure_ascii=False, sort_keys=True, separators=(",", ":")).encode("utf-8")
                    require(hashlib.sha256(raw).hexdigest() == ident, f"IR content hash mismatch for {owner}")
                    result = ir(value)
                    require(result.valid, f"Invalid {kind} IR for {owner}")
                    count += 1
                print(f"Validated {count} stored IR facts")
        print(f"PASS: two fixtures, array permutation, {len(mark_cases) + len(stat_cases)} semantic mutations, "
              f"{len(format_cases) + 2} schema rejections, {len(mark['evidence'])} verified source spans")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, default=ROOT.parent / "xhy-5.11/xhy")
    parser.add_argument("--facts", type=Path, help="Also validate every IR fact in a discovery snapshot")
    parser.add_argument("--candidate", type=Path, help="Also validate an independently generated HTTP contract or expertStat projection")
    parser.add_argument("--case", choices=("mark-leader", "expert-stat"), help="Select the golden oracle independently of the candidate")
    parser.add_argument("--export", type=Path, help="Validate both full contracts from the published export directory")
    args = parser.parse_args()
    if bool(args.case) != bool(args.candidate):
        parser.error("--case and --candidate must be used together")
    if args.export and args.candidate:
        parser.error("Use --export or --candidate")
    run(args)
