"""Score source-annotated conditions and precedence on a subset of Golden-100."""

import argparse
import json
import re
from collections import Counter
from pathlib import Path
from unicodedata import normalize

from contract_validation import SourceFiles, linked, require
from verify_narratives import DB_WRITE, UNCONDITIONAL, evidence_span, mentions, resolve_narrative_file

SCHEMA = "golden-100-behavior-assertions/0.1"
EFFECT_KINDS = {"read", "write", "remote", "publish"}
DB_READ = re.compile(r"读取|查询|查找|查重|重名校验|统计|读表|(?<![检核审排复])查(?=[\s\x60A-Za-z_])"
                     r"|\b(?:query|select|read|count|find)\b", re.I)
JAVA_TOKEN = re.compile(r'"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|[\w$]+|[^\w\s]')
STEP_SEQUENCE = re.compile(r"随后|然后|接着|之后再|再(?!次)")
EXPLICIT_BRANCH = re.compile(r"if\s*\(.+\)\s*(?:分支(?:时|触发)?)?[。.]?", re.I)
BRANCH_INTRO = re.compile(r"若|如果|只有|仅在|仅当|当(?!前)")
INLINE_BRANCH = re.compile(r"(.+?)(?:则|才|时(?:触发)?)\s*(.+)")
SIMPLE_COMPARISON = re.compile(r"([\w.$()]+)\s*(==|!=)\s*(null|true|false)")
COLLECTION_TEST = re.compile(r"CollUtil\.(isEmpty|isNotEmpty)\(([\w.$()]+)\)")


def source_excerpt(source, ref):
    span = evidence_span(ref)
    require(span is not None, f"Invalid behavior evidence: {ref}")
    file, start, end = span
    return source.snippet({"file": file, "startLine": start, "endLine": end})


def validate_guard(guard, source, label):
    expression = guard["expression"]
    token = guard["keyGuardToken"]
    require(type(guard["outcome"]) is bool and token and token in expression, f"{label}: invalid guard")
    actual = JAVA_TOKEN.findall(source_excerpt(source, guard["evidence"]))
    expected = JAVA_TOKEN.findall(expression)
    require(any(actual[i:i + len(expected)] == expected for i in range(len(actual))),
            f"{label}: guard lacks source evidence at {guard['evidence']}")
    for polarity in ("whenTrue", "whenFalse"):
        for pattern in guard.get(polarity, []):
            require(pattern, f"{label}: empty guard pattern")
            re.compile(pattern, re.IGNORECASE)


def load_assertions(file, endpoints, source):
    value = json.loads(file.read_text(encoding="utf-8"))
    require(value["schema"] == SCHEMA, "Unsupported Golden-100 behavior assertion schema")
    routes = {item["goldenId"]: item["routeId"] for item in endpoints}
    cases = value["samples"]
    require(cases, "Missing Golden-100 behavior assertions")
    for gid, case in cases.items():
        require(routes.get(gid) == case["routeId"], f"{gid}: behavior assertion route differs from manifest")
        effects = case["effects"]
        assertions = case["assertions"]
        require(1 <= len(assertions) <= 3, f"{gid}: expected 1 to 3 key assertions")
        for name, effect in effects.items():
            label = f"{gid}/{name}"
            require(effect["kind"] in EFFECT_KINDS and effect["target"] and effect["call"],
                    f"{label}: invalid behavior target")
            snippets = [source_excerpt(source, ref) for ref in effect["evidence"]]
            require(snippets and mentions(snippets[0], effect["call"]), f"{label}: call evidence is missing")
        seen = set()
        for assertion in assertions:
            kind = assertion["type"]
            if kind == "condition":
                refs = (assertion["effect"],)
                conditional = assertion["isConditional"]
                require(type(conditional) is bool and conditional == ("guard" in assertion),
                        f"{gid}: a conditional effect requires a guard")
                if conditional:
                    validate_guard(assertion["guard"], source, gid)
            elif kind == "order":
                refs = (assertion["before"], assertion["after"])
                require(refs[0] != refs[1], f"{gid}: precedence references the same effect twice")
                if "when" in assertion:
                    validate_guard(assertion["when"], source, gid)
                for ref in assertion.get("evidence", []):
                    source_excerpt(source, ref)
            else:
                raise ValueError(f"{gid}: unsupported assertion {kind}")
            key = kind, refs
            require(key not in seen and all(ref in effects for ref in refs),
                    f"{gid}: duplicate assertion or unknown effect {refs}")
            seen.add(key)
    return cases


def overlaps(span, other):
    return span[0] == other[0] and span[1] <= other[2] and other[1] <= span[2]


def static_refs(doc, indices):
    return [(span["file"], span["startLine"], span["endLine"]) for span in linked(doc["evidence"], indices)]


def static_effect_indices(doc, expected):
    locations = [evidence_span(ref) for ref in expected["evidence"]]
    kind, target = expected["kind"], expected["target"]
    candidates = []
    for index, effect in enumerate(doc["behavior"]):
        actual_kind = "write" if effect["kind"] == "delete" else effect["kind"]
        if actual_kind != kind:
            continue
        if kind == "remote" and not mentions(effect["operation"], target.rsplit(".", 1)[-1]):
            continue
        if kind == "publish" and not mentions(effect["operation"], target):
            continue
        if kind in ("read", "write") and effect["target"].strip(' "\x60').casefold() != target.casefold():
            continue
        refs = static_refs(doc, effect["evidence"])
        matching = [i for i, location in enumerate(locations) if any(overlaps(location, ref) for ref in refs)]
        if matching:
            rank = (mentions(effect["operation"], expected["call"]), 0 in matching)
            candidates.append((rank, index))
    if not candidates:
        return []
    best = max(rank for rank, _ in candidates)
    return [index for rank, index in candidates if rank == best]


def guard_outcomes(doc, guards, expected):
    tokenized = JAVA_TOKEN.findall(expected["expression"])
    location = evidence_span(expected["evidence"])
    return {guard["outcome"] for guard in guards
            if not guard.get("appliesWhen")
            and JAVA_TOKEN.findall(guard["expression"]) == tokenized
            and any(overlaps(location, ref) for ref in static_refs(doc, guard["evidence"]))}


def result(status, reason, **observed):
    return {"status": status, "reason": reason, **observed}


def static_condition(doc, index, assertion):
    effect = doc["behavior"][index]
    observed = {"effect": index, "guards": effect["guards"]}
    if assertion["isConditional"]:
        outcomes = guard_outcomes(doc, effect["guards"], assertion["guard"])
        if outcomes:
            correct = outcomes == {assertion["guard"]["outcome"]}
            return result("correct" if correct else "incorrect", "guardMatched" if correct else "wrongGuardOutcome",
                          **observed)
    elif any(not guard.get("appliesWhen") for guard in effect["guards"]):
        return result("incorrect", "unexpectedGuard", **observed)
    complete = not any(d["code"] == "EFFECT_FLOW_PARTIAL" for d in doc["diagnostics"])
    if complete and not effect["guards"] and effect["execution"] != "unknown":
        correct = not assertion["isConditional"]
        return result("correct" if correct else "incorrect", "unconditionalEffect", **observed)
    return result("unproven", "missingGuardProof", **observed)


def predecessors(effects, index):
    visited = set()
    pending = list(effects[index]["mustFollow"])
    while pending:
        parent = pending.pop()
        if parent not in visited:
            visited.add(parent)
            pending.extend(effects[parent]["mustFollow"])
    return visited


def static_order(doc, before, after, assertion):
    effects = doc["behavior"]
    observed = {"beforeEffect": before, "afterEffect": after}
    scope = assertion.get("when")
    if after in predecessors(effects, before):
        return result("incorrect", "reversedOrder", **observed)
    if before in predecessors(effects, after):
        if scope:
            return result("incorrect", "conditionalPredecessorMadeRequired", **observed)
        return result("correct", "requiredPredecessor", **observed)
    if scope:
        for first, second in ((before, after), (after, before)):
            for edge in effects[second]["conditionalFollow"]:
                if edge["effect"] != first or len(edge["guards"]) != 1:
                    continue
                outcomes = guard_outcomes(doc, edge["guards"], scope)
                if outcomes == {scope["outcome"]}:
                    correct = first == before
                    return result("correct" if correct else "incorrect",
                                  "conditionalPredecessor" if correct else "reversedOrder", **observed)
                if outcomes and first == before:
                    return result("incorrect", "wrongPredecessorGuard", **observed)
    return result("unproven", "missingOrderProof", **observed)


def action_match(action, targets, effect):
    text = " ".join([action, *targets])
    specific = [effect["call"], *effect.get("phrases", [])]
    if effect["kind"] in ("remote", "publish"):
        specific.extend((effect["target"], effect["target"].replace(".", "#")))
    if any(mentions(text, name) for name in specific):
        return 2
    if effect["kind"] == "remote":
        client, method = effect["target"].rsplit(".", 1)
        return 2 if mentions(text, client) and mentions(text, method) else 0
    if effect["kind"] in ("read", "write") and mentions(text, effect["target"]):
        verbs = DB_READ if effect["kind"] == "read" else DB_WRITE
        return int(bool(verbs.search(action)))
    return 0


def narrative_steps(narrative, expected):
    locations = [evidence_span(ref) for ref in expected["evidence"]]
    candidates = []
    for index, step in enumerate(narrative.get("steps") or []):
        if not isinstance(step, dict):
            continue
        evidence = step.get("evidence")
        refs = [s for ref in (evidence if isinstance(evidence, list) else [evidence])
                if (s := evidence_span(ref)) and 1 <= s[1] <= s[2]]
        anchored = [i for i, location in enumerate(locations) if any(overlaps(location, ref) for ref in refs)]
        if not anchored:
            continue
        targets = step.get("targets")
        names = [x for x in (targets if isinstance(targets, list) else [targets]) if isinstance(x, str)]
        if isinstance(step.get("condition"), str):
            names.append(step["condition"])
        strength = action_match(str(step.get("action") or ""), names, expected)
        if strength:
            candidates.append(((strength, 0 in anchored), index))
    if not candidates:
        return []
    best = max(rank for rank, _ in candidates)
    return [index for rank, index in candidates if rank == best]


def java_pattern(expression):
    return r"\s*".join(map(re.escape, JAVA_TOKEN.findall(expression)))


def literal_outcomes(text, expression):
    expression = java_pattern(expression)
    outcomes = set()
    if re.fullmatch(expression, text):
        outcomes.add(True)
    if re.fullmatch(rf"!\s*(?:{expression}|\(\s*{expression}\s*\))", text):
        outcomes.add(False)
    for match in re.finditer(rf"(?<![a-zA-Z0-9_$]){expression}(?![a-zA-Z0-9_$])", text):
        prefix, suffix = text[:match.start()], text[match.end():]
        negated = bool(re.search(r"(?:!|不满足|未满足|未命中|除非)\s*\(?\s*$", prefix))
        false_suffix = bool(re.match(r"\s*\)?\s*(?:不成立|为假|(?:==|为|=)\s*false\b)", suffix))
        if negated or false_suffix:
            outcomes.add(negated and false_suffix)
        elif (re.match(r"\s*\)?\s*(?:成立|为真|(?:==|为|=)\s*true\b|时|\([^)]*分支\))", suffix)
              or re.search(r"\bif\s*\(\s*$", prefix) and re.match(r"\s*\)", suffix)):
            outcomes.add(True)
    return outcomes


def text_guard_outcomes(condition, guard):
    text = normalize("NFKC", condition).replace("\x60", "").strip()
    expression = guard["expression"]
    outcomes = literal_outcomes(text, expression)
    if comparison := SIMPLE_COMPARISON.fullmatch(expression):
        subject, operator, value = comparison.groups()
        opposite = "!=" if operator == "==" else "=="
        outcomes.update(not outcome for outcome in literal_outcomes(text, f"{subject} {opposite} {value}"))
    if empty_test := COLLECTION_TEST.fullmatch(expression):
        predicate, subject = empty_test.groups()
        subject = rf"(?<![A-Za-z0-9_$]){java_pattern(subject)}\s*"
        if re.search(subject + r"(?:为\s*)?空", text):
            outcomes.add(predicate == "isEmpty")
        if re.search(subject + r"(?:非空|不为空)", text):
            outcomes.add(predicate == "isNotEmpty")
    for outcome, field in ((True, "whenTrue"), (False, "whenFalse")):
        if any(re.search(pattern, text, re.IGNORECASE) for pattern in guard.get(field, [])):
            outcomes.add(outcome)
    return outcomes


def narrative_condition(step, guard, index, effect):
    claim = step.get("condition")
    observed = {"stepIndex": index, "order": step.get("order"), "condition": claim}
    if not isinstance(claim, str):
        return result("unresolved", "missingCondition", **observed)
    clauses = [part.strip() for part in re.split(r"[;；]", normalize("NFKC", claim))]
    method = effect["call"].rsplit(".", 1)[-1]
    scoped = [clause for clause in clauses if mentions(clause, method)] or clauses
    if all(UNCONDITIONAL.fullmatch(clause) for clause in scoped):
        correct = guard is None
        return result("correct" if correct else "incorrect", "unconditionalClaim", **observed)
    if guard is None and any(EXPLICIT_BRANCH.fullmatch(clause) for clause in scoped):
        return result("incorrect", "unexpectedCondition", **observed)
    if guard is not None:
        outcomes = {outcome for clause in scoped for outcome in text_guard_outcomes(clause, guard)}
        if not outcomes:
            # A step may group several operations. An inline guard counts only for the action it names.
            action = str(step.get("action") or "")
            for clause in re.split(r"[;；。]", action):
                for fragment in BRANCH_INTRO.split(clause)[1:]:
                    branch = INLINE_BRANCH.fullmatch(fragment)
                    if branch and action_match(branch[2], [], effect):
                        found = text_guard_outcomes(branch[1], guard)
                        if found:
                            outcomes.update(found)
                            observed["actionCondition"] = branch[1]
        if len(outcomes) == 1:
            correct = outcomes == {guard["outcome"]}
            return result("correct" if correct else "incorrect",
                          "guardMatched" if correct else "wrongGuardOutcome", **observed)
    return result("unresolved", "guardClaimNotRecognized", **observed)


def narrative_order(steps, before, after, effects, assertion):
    first, second = steps[before], steps[after]
    earlier, later = [effects[assertion[which]] for which in ("before", "after")]
    observed = {"beforeStepIndex": before, "afterStepIndex": after, "orders": [first.get("order"), second.get("order")]}
    if assertion.get("when"):
        scoped = narrative_condition(first, assertion["when"], before, earlier)
        if scoped["status"] != "correct":
            return result(scoped["status"], "predecessorScopeNotEstablished", **observed, scope=scoped)
    a, b = first.get("order"), second.get("order")
    if before != after and type(a) is int and type(b) is int and min(a, b) >= 1 and a != b:
        return result("correct" if a < b else "incorrect", "stepOrder" if a < b else "reversedOrder", **observed)
    if before == after:
        action = str(first.get("action") or "")
        directions = set()
        for boundary in STEP_SEQUENCE.finditer(action):
            left, right = action[:boundary.start()], action[boundary.end():]
            if boundary[0] == "再" and "先" not in left and not left.rstrip().endswith((",", "，", ";", "；")):
                continue
            for direct, x, y in ((True, earlier, later), (False, later, earlier)):
                if action_match(left, [], x) and action_match(right, [], y):
                    directions.add(direct)
        if len(directions) == 1:
            correct = directions == {True}
            return result("correct" if correct else "incorrect", "explicitSequence" if correct else "reversedOrder",
                          **observed)
    return result("unresolved", "missingExplicitOrder", **observed)


def evaluate_case(endpoint, case, doc, narrative):
    effects = case["effects"]
    static = {key: static_effect_indices(doc, effect) for key, effect in effects.items()}
    steps = ({key: narrative_steps(narrative, effect) for key, effect in effects.items()}
             if narrative is not None else {})
    rows = []
    for ordinal, assertion in enumerate(case["assertions"], 1):
        kind = assertion["type"]
        refs = (assertion["effect"],) if kind == "condition" else (assertion["before"], assertion["after"])
        expected = [effects[ref] for ref in refs]
        static_matches = [static[ref] for ref in refs]
        if not all(static_matches):
            http_result = result("unproven", "effectNotFound", candidates=static_matches)
        elif any(len(matches) != 1 for matches in static_matches):
            http_result = result("unproven", "ambiguousEffect", candidates=static_matches)
        elif kind == "condition":
            http_result = static_condition(doc, static_matches[0][0], assertion)
        elif static_matches[0] == static_matches[1]:
            http_result = result("unproven", "sameEffect", candidates=static_matches)
        else:
            http_result = static_order(doc, static_matches[0][0], static_matches[1][0], assertion)

        if narrative is None:
            llm_result = result("missingNarrative", "noNarrativeFile")
        else:
            step_matches = [steps[ref] for ref in refs]
            if not all(step_matches):
                llm_result = result("unresolved", "stepNotFound", candidates=step_matches)
            elif any(len(matches) != 1 for matches in step_matches):
                llm_result = result("unresolved", "ambiguousStep", candidates=step_matches)
            elif kind == "condition":
                index = step_matches[0][0]
                llm_result = narrative_condition(narrative["steps"][index], assertion.get("guard"), index, expected[0])
            else:
                llm_result = narrative_order(narrative["steps"], step_matches[0][0], step_matches[1][0],
                                             effects, assertion)

        rows.append({
            "id": f"{endpoint['goldenId']}.{ordinal}",
            "goldenId": endpoint["goldenId"],
            "service": endpoint["service"],
            "split": endpoint["split"],
            "routeId": endpoint["routeId"],
            "path": endpoint["targetHint"]["declaredPath"],
            "assertion": assertion,
            "effects": {ref: effect for ref, effect in zip(refs, expected)},
            "static": http_result,
            "narrative": llm_result,
        })
    return rows


def scores(rows, layer):
    counts = Counter(row[layer]["status"] for row in rows)
    correct, incorrect, missing = counts["correct"], counts["incorrect"], counts["missingNarrative"]
    judged = correct + incorrect
    total = len(rows)
    available = total - missing
    return {
        "assertions": total,
        "correct": correct,
        "incorrect": incorrect,
        "unresolved": available - judged,
        "missingNarrative": missing,
        "precision": correct / judged if judged else None,
        "coverage": judged / total if total else None,
        "recall": correct / total if total else None,
        "recallWithNarrative": correct / available if layer == "narrative" and available else None,
        "allPassed": total > 0 and correct == total,
        "byReason": dict(Counter(row[layer]["reason"] for row in rows)),
    }


def summarize_group(rows):
    return {
        "sampleCount": len({row["goldenId"] for row in rows}),
        "narrativeCount": len({row["goldenId"] for row in rows if row["narrative"]["status"] != "missingNarrative"}),
        **{layer: {
            "overall": scores(rows, layer),
            **{kind: scores([row for row in rows if row["assertion"]["type"] == kind], layer)
               for kind in ("condition", "order")},
        } for layer in ("static", "narrative")},
    }


def behavior_report(rows):
    return {
        "overall": summarize_group(rows),
        "bySplit": {split: summarize_group([row for row in rows if row["split"] == split])
                    for split in ("main", "holdout")},
        "byService": {service: summarize_group([row for row in rows if row["service"] == service])
                      for service in sorted({row["service"] for row in rows})},
        "assertions": rows,
    }


def evaluate_narratives_dir(narratives_root: Path):
    """Evaluate all 30 Golden L2 endpoints (54 assertions) against narratives in narratives_root."""
    base = Path(__file__).resolve().parent.parent
    gdir = base / "benchmark" / "golden-100"
    contracts = base / "out" / "contracts"
    http_dir = base / "out" / "http-contracts"

    manifest = json.loads((gdir / "manifest.json").read_text(encoding="utf-8"))
    source = SourceFiles(base.parent / "xhy-5.11" / "xhy")
    behavior_cases = load_assertions(gdir / "behavior-assertions.json", manifest["endpoints"], source)

    latest_http = json.loads((http_dir / "latest.json").read_text(encoding="utf-8"))
    http_snap = http_dir / "snapshots" / latest_http["snapshot"]
    http_index_cache = {}
    for svc_dir in (p for p in http_snap.iterdir() if p.is_dir()):
        svc = svc_dir.name
        idx = json.loads((svc_dir / "index.json").read_text(encoding="utf-8"))
        by_sha = {}
        by_key = {}
        for r in idx["routes"]:
            by_sha[r["routeId"]] = r["file"]
            m_norm = tuple(["ANY"] if r["methods"] == "ANY" else sorted(r["methods"]))
            by_key[(m_norm, r["pathTemplate"])] = r["file"]
        http_index_cache[svc] = (by_sha, by_key)

    rows = []
    for ep in manifest["endpoints"]:
        gid = ep["goldenId"]
        if gid not in behavior_cases:
            continue
        svc = ep["service"]
        rid = ep["routeId"]
        sha = ep["routeSha256"]
        internal_doc = json.loads((contracts / svc / "routes" / f"{rid}.json").read_text(encoding="utf-8"))
        by_sha, by_key = http_index_cache[svc]
        rel_http = by_sha.get(sha)
        if not rel_http:
            m_norm = tuple(sorted(internal_doc["route"]["methods"]))
            rel_http = by_key[(m_norm, internal_doc["route"]["declaredPath"])]
        http_doc = json.loads((http_snap / svc / rel_http).read_text(encoding="utf-8"))

        nf = resolve_narrative_file(narratives_root, svc, rid)
        narrative = json.loads(nf.read_text(encoding="utf-8")) if nf.is_file() else None
        rows.extend(evaluate_case(ep, behavior_cases[gid], http_doc, narrative))

    return behavior_report(rows)


def main():
    base = Path(__file__).resolve().parent.parent
    ap = argparse.ArgumentParser(description="独立评测外部模型在 30 接口 / 54 条 Golden L2 行为断言上的条件与顺序表现")
    ap.add_argument("--narratives-root", default=str(base / "out" / "contracts"),
                    help="待测行为说明根目录（默认 out/contracts；外部模型准入试跑请指向隔离目录如 out/canary-eval/deepseek）")
    ap.add_argument("--json-out", help="可选：保存完整评测 JSON 的路径")
    ap.add_argument("--min-precision", type=float, default=1.0, help="准入门禁：最低精确率（默认 1.0）")
    ap.add_argument("--min-recall", type=float, default=0.70, help="准入门禁：最低召回率（默认 0.70）")
    ap.add_argument("--max-incorrect", type=int, default=0, help="准入门禁：最大允许错误断言数（默认 0）")
    ap.add_argument("--strict", action="store_true", help="未达准入门禁或存在缺失说明时返回非 0 退出码")
    args = ap.parse_args()

    nroot = Path(args.narratives_root).resolve()
    rep = evaluate_narratives_dir(nroot)
    if args.json_out:
        out_p = Path(args.json_out)
        out_p.parent.mkdir(parents=True, exist_ok=True)
        out_p.write_text(json.dumps(rep, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    ov = rep["overall"]["narrative"]["overall"]
    cond = rep["overall"]["narrative"]["condition"]
    ord_ = rep["overall"]["narrative"]["order"]
    fmt_p = lambda v: f"{v * 100:.1f}%" if v is not None else "N/A"
    print(f"Canary L2 Eval ({nroot}): samples={rep['overall']['narrativeCount']}/{rep['overall']['sampleCount']}")
    print(
        f"  Overall  : correct={ov['correct']}/{ov['assertions']} incorrect={ov['incorrect']} "
        f"unresolved={ov['unresolved']} missing={ov['missingNarrative']} "
        f"precision={fmt_p(ov['precision'])} recall={fmt_p(ov['recall'])}"
    )
    print(
        f"  Condition: correct={cond['correct']}/{cond['assertions']} incorrect={cond['incorrect']} "
        f"unresolved={cond['unresolved']} precision={fmt_p(cond['precision'])} recall={fmt_p(cond['recall'])}"
    )
    print(
        f"  Order    : correct={ord_['correct']}/{ord_['assertions']} incorrect={ord_['incorrect']} "
        f"unresolved={ord_['unresolved']} precision={fmt_p(ord_['precision'])} recall={fmt_p(ord_['recall'])}"
    )
    print("  By service:")
    for svc, grp in sorted(rep["byService"].items()):
        s = grp["narrative"]["overall"]
        print(
            f"    {svc:22s}: narratives={grp['narrativeCount']:2d}/{grp['sampleCount']:2d} "
            f"correct={s['correct']:2d}/{s['assertions']:2d} incorrect={s['incorrect']} "
            f"precision={fmt_p(s['precision'])} recall={fmt_p(s['recall'])}"
        )

    if args.strict:
        gate_errors = []
        if ov["missingNarrative"] > 0:
            gate_errors.append(f"missingNarrative={ov['missingNarrative']} > 0")
        if ov["incorrect"] > args.max_incorrect:
            gate_errors.append(f"incorrect={ov['incorrect']} > {args.max_incorrect}")
        if ov["precision"] is None or ov["precision"] < args.min_precision:
            gate_errors.append(f"precision={fmt_p(ov['precision'])} < {fmt_p(args.min_precision)}")
        if ov["recall"] is None or ov["recall"] < args.min_recall:
            gate_errors.append(f"recall={fmt_p(ov['recall'])} < {fmt_p(args.min_recall)}")
        if gate_errors:
            print("[GATE FAIL]", "; ".join(gate_errors))
            raise SystemExit(1)
        print("[GATE PASS] All Canary L2 thresholds satisfied.")


if __name__ == "__main__":
    main()
