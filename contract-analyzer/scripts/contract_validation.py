"""Source ranges and cross-reference checks for the public HTTP contract."""

from pathlib import Path


def require(condition, message):
    if not condition:
        raise ValueError(message)


class SourceFiles:
    def __init__(self, root):
        self.root = Path(root).resolve()
        self._lines = {}

    def lines(self, file):
        if file not in self._lines:
            path = (self.root / file).resolve()
            require(self.root in path.parents, f"Evidence outside the source root: {file}")
            self._lines[file] = path.read_text(encoding="utf-8-sig").splitlines()
        return self._lines[file]

    def snippet(self, span):
        lines = self.lines(span["file"])
        start, end = span["startLine"], span["endLine"]
        require(1 <= start <= end <= len(lines), f"Invalid evidence lines: {span}")
        selected = lines[start - 1:end]
        if "startCol" in span:
            first, last = span["startCol"], span["endCol"]
            encoded = [line.encode("utf-16-le") for line in selected]
            require(1 <= first <= len(encoded[0]) // 2 and 1 <= last <= len(encoded[-1]) // 2
                    and (start != end or first <= last), f"Invalid evidence columns: {span}")
            encoded[-1] = encoded[-1][:last * 2]
            encoded[0] = encoded[0][(first - 1) * 2:]
            selected = [line.decode("utf-16-le") for line in encoded]
        return "\n".join(selected)


def linked(values, indices):
    require(all(type(i) is int and 0 <= i < len(values) for i in indices), f"Dangling references {indices}")
    return [values[i] for i in indices]


def wire_refs(schema, root):
    if "$ref" in schema:
        value = root
        ref = schema["$ref"]
        require(ref.startswith("#/$defs/"), f"Non-local wire reference {ref}")
        for token in ref[2:].split("/"):
            value = value[token.replace("~1", "/").replace("~0", "~")]
        require(isinstance(value, dict), f"Invalid wire target {ref}")
    for key in ("properties", "$defs"):
        for child in schema.get(key, {}).values():
            wire_refs(child, root)
    for key in ("allOf", "oneOf", "anyOf"):
        for child in schema.get(key, []):
            wire_refs(child, root)
    for key in ("not", "items", "additionalProperties"):
        if isinstance(schema.get(key), dict):
            wire_refs(schema[key], root)


def relations(contract, source):
    snippets = [source.snippet(span) for span in contract["evidence"]]

    def visit(node):
        if isinstance(node, list):
            for item in node:
                visit(item)
        elif isinstance(node, dict):
            for key, value in node.items():
                if key == "evidence":
                    linked(snippets, value)
                elif key == "fieldEvidence":
                    for indices in value.values():
                        linked(snippets, indices)
                elif key in ("wireSchema", "bodySchema"):
                    if value is not None:
                        wire_refs(value, value)
                elif key == "headers" and isinstance(value, dict):
                    for schema in value.values():
                        wire_refs(schema, schema)
                elif key != "default":
                    visit(value)
            if "expression" in node and "outcome" in node:
                require(any(node["expression"] in text for text in linked(snippets, node["evidence"])),
                        f"Guard lacks source evidence: {node['expression']}")

    visit({k: v for k, v in contract.items() if k != "evidence"})
    effects = contract["behavior"]
    predecessors = []
    for index, effect in enumerate(effects):
        must = set(effect["mustFollow"])
        conditional = {edge["effect"] for edge in effect["conditionalFollow"]}
        require(not must.intersection(conditional), "A predecessor cannot be both required and conditional")
        parents = must | conditional
        linked(effects, parents)
        require(index not in parents, "Effect references itself")
        predecessors.append(parents)
        if "responseRef" in effect:
            linked(contract["responses"], [effect["responseRef"]])

    seen = set()

    def check_order(index, path):
        require(index not in path, "Cyclic precedence")
        if index not in seen:
            for parent in predecessors[index]:
                check_order(parent, path | {index})
            seen.add(index)

    for index in range(len(effects)):
        check_order(index, set())
