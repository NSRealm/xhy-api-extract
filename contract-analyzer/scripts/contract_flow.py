"""Prove selected effect ordering from simple source blocks and bound call sites."""

import re
from dataclasses import dataclass
from functools import reduce


BRANCH = re.compile(r"\s*if\s*\((.+)\)\s*\{\s*")
QUOTED_OR_COMMENT = re.compile(r'''"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|//.*''')
UNSUPPORTED = re.compile(r"^(?:else|for|while|do|switch|try|catch|finally|throw|return|break|continue|synchronized|assert)\b")


@dataclass(frozen=True)
class Guard:
    line: int
    expression: str
    outcome: bool
    parents: tuple

    def opposite(self):
        return Guard(self.line, self.expression, not self.outcome, self.parents)


def block_paths(lines, method):
    """Enumerate paths for brace-delimited ifs and straight-line statements.

    Decline unsupported syntax, several statements on one line, and large
    path sets. An empty proof leaves the static facts available as partial.
    """
    start, end = method["nameLine"], method["endLine"]
    if not 1 <= start < end <= len(lines):
        return None
    header = QUOTED_OR_COMMENT.sub("", lines[start - 1]).rstrip()
    if not header.endswith("{") or header.count("{") != 1:
        return None
    scopes = {}
    entries = []
    for number in range(start + 1, end + 1):
        line = lines[number - 1]
        mask = QUOTED_OR_COMMENT.sub(lambda m: " " * len(m[0]), line)
        if mask.strip():
            entries.append((number, line, mask))

    def parse(index, parents):
        nodes = []
        while index < len(entries):
            number, line, mask = entries[index]
            if mask.strip() == "}":
                return nodes, index + 1
            branch = BRANCH.fullmatch(mask)
            if branch:
                guard = Guard(number, line[branch.start(1):branch.end(1)].strip(), True, parents)
                children, index = parse(index + 1, parents + (guard,))
                nodes.append((guard, children))
                continue
            mode = mask.lstrip().split(None, 1)[0]
            if mode == "return;":
                mode = "return"
            if UNSUPPORTED.match(mask.strip()) and mode not in ("throw", "return"):
                raise ValueError("Unsupported Java statement")
            lo = number
            statement = mask.strip()
            while not statement.endswith(";"):
                index += 1
                if index >= len(entries) or re.search(r"[{};]", statement):
                    raise ValueError("Unsupported Java block")
                number, _, part = entries[index]
                statement += " " + part.strip()
            if statement.count(";") != 1 or re.search(r"[{}?]|->|&&|\|\||/\*", statement):
                raise ValueError("Unsupported Java statement expression")
            for at in range(lo, number + 1):
                scopes[at] = parents
            nodes.append((tuple(range(lo, number + 1)), mode if mode in ("throw", "return") else None))
            index += 1
        raise ValueError("Incomplete Java block")

    def walk(nodes, paths):
        for token, tail in nodes:
            advanced = []
            for trace, terminal in paths:
                if terminal:
                    advanced.append((trace, terminal))
                elif isinstance(token, Guard):
                    advanced.extend(walk(tail, [(trace + (token,), None)]))
                    advanced.append((trace + (token.opposite(),), None))
                else:
                    advanced.append((trace + token, tail))
                if len(advanced) > 32:
                    raise ValueError("Too many paths")
            paths = advanced
        return paths

    try:
        nodes, pos = parse(0, ())
        if pos == len(entries):
            return walk(nodes, [((), None)]), scopes
    except (ValueError, RecursionError):
        pass
    return None


def expression_at(line, snippet):
    """Recover the exact spelling of a one-line bound call."""
    code = line.strip().removeprefix("return ").removesuffix(";")
    if " = " in code:
        code = code.split(" = ", 1)[1]
    if re.sub(r"\s+", "", code) == re.sub(r"\s+", "", snippet):
        return code
    return None


def prove_effects(doc, graph, source, effects, origins, evidence):
    """Enrich effects backed by source and exact local call signatures.

    The top-level service call may be inlined when it has a unique binding.
    A nested read is represented at the calling statement only after following
    an unambiguous chain that reaches the read on every normal return.
    """
    classes, implementations = graph.get("classes", {}), graph.get("implIndex", {})
    handler = doc["handler"]
    root = (handler["classFqn"], handler["signature"].partition("#")[2])
    flows = {}
    anchors = {}

    def method(key):
        cls = classes.get(key[0], {})
        return cls.get("file"), cls.get("methods", {}).get(key[1])

    def flow(key):
        if key not in flows:
            file, declaration = method(key)
            class_annotations = classes.get(key[0], {}).get("annotations", [])
            method_annotations = declaration.get("annotations", []) if declaration else []
            asynchronous = "Async" in class_annotations or any(ann["name"] == "Async" for ann in method_annotations)
            flows[key] = block_paths(source.lines(file), declaration) if declaration and not asynchronous else None
        return flows[key]

    def target(call):
        owner, signature = call.get("receiverType") or call.get("owner"), call["sig"]
        cls = classes.get(owner, {})
        if cls.get("isInterface"):
            candidates = [name for name in implementations.get(owner, ()) if name in classes]
            if len(candidates) != 1:
                return None
            owner = candidates[0]
        key = (owner, signature)
        return key if method(key)[1] else None

    def normal_lines(paths):
        normal = [set(trace) for trace, terminal in paths if terminal != "throw"]
        return set.intersection(*normal) if normal else set()

    def prefixes(paths, line):
        return [trace[:trace.index(line)] for trace, _ in paths if line in trace]

    def as_guard(item, file):
        return {"expression": item.expression, "outcome": item.outcome, "evidence": evidence(file, item.line)}

    def nested_reads(key, remaining):
        proven = flow(key)
        if not proven:
            return set()
        file, declaration = method(key)
        visited = normal_lines(proven[0])
        result = {index for index, (origin, line) in enumerate(origins)
                  if origin == file and line in visited and effects[index]["kind"] == "read"}
        if remaining:
            for call in declaration.get("calls", []):
                if call["line"] in visited and (callee := target(call)) and callee != key:
                    result.update(nested_reads(callee, remaining - 1))
        return result

    def use(key, *, project_reads=False):
        proven = flow(key)
        if not proven:
            return {}
        paths, scopes = proven
        file, declaration = method(key)
        positions = {index: line for index, (origin, line) in enumerate(origins)
                     if origin == file and line in scopes and index not in anchors}
        if project_reads and positions:
            for call in declaration.get("calls", []):
                callee = target(call)
                if not callee or call["line"] not in scopes or call["line"] in positions.values():
                    continue
                reads = nested_reads(callee, 2)
                if len(reads) == 1:
                    index = next(iter(reads))
                    exact = expression_at(source.lines(file)[call["line"] - 1], call["snippet"])
                    if exact and index not in positions and index not in anchors:
                        positions[index] = call["line"]
                        effects[index]["operation"] = exact
                        effects[index]["evidence"] = list(dict.fromkeys(
                            evidence(file, call["line"]) + effects[index]["evidence"]))

        for index, line in positions.items():
            before = prefixes(paths, line)
            if not before:
                continue
            effect = effects[index]
            sets = [set(trace) for trace in before]
            common = set.intersection(*sets)
            tested = dict.fromkeys(item for trace in before for item in trace if isinstance(item, Guard))
            effect["guards"] = [as_guard(item, file) for item in tested if item in common]
            for item in tested:
                if item in common or not item.parents:
                    continue
                possible = [trace for trace in sets if not any(parent.opposite() in trace for parent in item.parents)]
                if possible and all(item in trace for trace in possible):
                    effect["guards"].append({**as_guard(item, file),
                                             "appliesWhen": [as_guard(parent, file) for parent in item.parents]})
            for prior, prior_line in positions.items():
                if prior_line in common:
                    effect["mustFollow"].append(prior)
                    continue
                parents = scopes[prior_line]
                if parents and any(prior_line in trace for trace in sets) and all(
                    (prior_line in trace and all(parent in trace for parent in parents))
                    or (prior_line not in trace and any(parent.opposite() in trace for parent in parents))
                    for trace in sets
                ):
                    effect["conditionalFollow"].append({"effect": prior, "guards": [as_guard(p, file) for p in parents]})
            argument = re.fullmatch(r"[\w.]+\((\w+)\)", effect["operation"])
            if effect["kind"] == "write" and argument and line - 1 in common:
                setter = re.fullmatch(r"\s*" + re.escape(argument[1]) + r"\.set\w+\(.*\);\s*",
                                      source.lines(file)[line - 2])
                if setter:
                    effect["evidence"] = list(dict.fromkeys(effect["evidence"] + evidence(file, line - 1, line)))
            anchors[index] = (file, line)
            effect["execution"] = "sync"
        return positions

    controller = flow(root)
    if not controller:
        return anchors
    root_positions = use(root)
    root_file, declaration = method(root)
    calls = [(call, target(call)) for call in declaration.get("calls", [])]
    for call, callee in calls:
        if not callee or callee == root or sum(other == callee for _, other in calls) != 1:
            continue
        if not any(file == method(callee)[0] for file, _ in origins):
            continue
        positions = use(callee, project_reads=True)
        if not positions:
            continue
        completed = normal_lines(flow(callee)[0])
        for index, line in root_positions.items():
            before = prefixes(controller[0], line)
            if effects[index]["kind"] == "return" and before and all(call["line"] in trace for trace in before):
                effects[index]["mustFollow"].extend(prior for prior, at in positions.items() if at in completed)
                effects[index]["evidence"] = list(dict.fromkeys(
                    effects[index]["evidence"] + evidence(root_file, call["line"])))
    return anchors
