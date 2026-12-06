"""扫描 xhy-5.11/xhy 中全部 MyBatis Mapper XML，提取 (namespace, statementId) -> SQL 操作类型、涉及表名与源码行范围。

输出：out/callgraph/mybatis-xml-index.json
"""
import json
import re
from pathlib import Path
from xml.etree import ElementTree as ET

BASE = Path(__file__).resolve().parent.parent
REPO = BASE.parent / "xhy-5.11" / "xhy"
OUT = BASE / "out" / "callgraph" / "mybatis-xml-index.json"

STMT_TAGS = {"select": "SELECT", "insert": "INSERT", "update": "UPDATE", "delete": "DELETE"}
DYN_TAGS = {"if", "choose", "when", "otherwise", "foreach", "where", "set", "trim", "bind"}

# 常见 SQL 关键字/伪表过滤
SQL_STOP = {
    "select", "from", "where", "set", "values", "into", "join", "inner", "left", "right",
    "outer", "cross", "on", "as", "and", "or", "not", "null", "dual", "case", "when",
    "then", "else", "end", "union", "all", "distinct", "group", "order", "by", "having",
    "limit", "offset", "exists", "in", "is", "like", "between", "true", "false",
    "current_timestamp", "now", "count", "sum", "max", "min", "avg", "ifnull", "coalesce",
    "concat", "cast", "convert", "year", "month", "day", "date", "interval",
}

WRITE_TABLE_PATTERNS = [
    re.compile(r"\binsert\s+(?:ignore\s+)?into\s+`?([a-zA-Z_][\w$]*(?:\.[a-zA-Z_][\w$]*)?)`?", re.IGNORECASE),
    re.compile(r"\breplace\s+into\s+`?([a-zA-Z_][\w$]*(?:\.[a-zA-Z_][\w$]*)?)`?", re.IGNORECASE),
    re.compile(r"\bupdate\s+(?:ignore\s+)?`?([a-zA-Z_][\w$]*(?:\.[a-zA-Z_][\w$]*)?)`?", re.IGNORECASE),
    re.compile(r"\bdelete\s+(?:[\w$,\s]+?\s+)?from\s+`?([a-zA-Z_][\w$]*(?:\.[a-zA-Z_][\w$]*)?)`?", re.IGNORECASE),
]
READ_TABLE_PATTERNS = [
    re.compile(r"\b(?:from|join)\s+`?([a-zA-Z_][\w$]*(?:\.[a-zA-Z_][\w$]*)?)`?", re.IGNORECASE),
]


SQL_TOKEN = re.compile(
    r"(?P<comment>--(?=\s|$)[^\r\n]*|/\*.*?\*/|#(?!\{)[^\r\n]*)"
    r"|(?P<parameter>[#$]\{[^}]*\})"
    r"""|(?P<literal>'(?:[^'\\]|\\.|'')*'|"(?:[^"\\]|\\.|"")*")"""
    r"|(?P<token>`(?:[^`]|``)*`|[a-zA-Z_][\w$]*|\S)",
    re.DOTALL,
)
IDENTIFIER = re.compile(r"[a-zA-Z_][\w$]*|`(?:[^`]|``)+`")
UPDATE_MODIFIERS = {"low_priority", "ignore"}
ALIAS_STOP = SQL_STOP | {"straight_join", "using", "natural", "full", "partition", "use", "force", "ignore"}


def strip_tag(tag: str) -> str:
    return tag.rsplit("}", 1)[-1] if "}" in tag else tag


def collect_sql_text(elem, sql_fragments: dict, dyn_found: set, depth=0) -> str:
    if depth > 6:
        return ""
    tag = strip_tag(elem.tag)
    if tag in DYN_TAGS:
        dyn_found.add(tag)
    if tag == "include":
        refid = elem.attrib.get("refid")
        if refid and refid in sql_fragments:
            return collect_sql_text(sql_fragments[refid], sql_fragments, dyn_found, depth + 1)
        return ""
    parts = [elem.text or ""]
    if tag == "set" or (tag == "trim" and elem.attrib.get("prefix", "").strip().casefold() == "set"):
        parts.insert(0, "SET")
    for child in elem:
        parts.append(collect_sql_text(child, sql_fragments, dyn_found, depth + 1))
        if child.tail:
            parts.append(child.tail)
    return " ".join(parts)


def _extract_by_patterns(cleaned: str, patterns: list) -> list:
    tables = []
    seen = set()
    for pat in patterns:
        for m in pat.finditer(cleaned):
            raw = m.group(1).strip("`")
            if "." in raw:
                raw = raw.split(".")[-1]
            low = raw.lower()
            if low in SQL_STOP or low == "__param__" or len(raw) < 2:
                continue
            if low not in seen:
                seen.add(low)
                tables.append(raw)
    return tables


def qualified_name(tokens: list, start: int):
    parts = []
    index = start
    while index < len(tokens) and IDENTIFIER.fullmatch(tokens[index]):
        token = tokens[index]
        parts.append(token[1:-1].replace("``", "`") if token.startswith("`") else token)
        index += 1
        if index + 1 >= len(tokens) or tokens[index] != "." or not IDENTIFIER.fullmatch(tokens[index + 1]):
            break
        index += 1
    return tuple(parts), index


def top_level(tokens: list):
    depth = 0
    for index, token in enumerate(tokens):
        if token == ")":
            depth -= 1
        if depth == 0:
            yield index, token.casefold()
        if token == "(":
            depth += 1


def update_read_write_tables(tokens: list):
    """Resolve the base tables of SET's left-hand side columns."""
    outer = list(top_level(tokens))
    set_at = next((index for index, token in outer if token == "set"), len(tokens))
    start = 1
    while start < set_at and tokens[start].casefold() in UPDATE_MODIFIERS:
        start += 1
    table_starts = [start] + [index + 1 for index, token in outer
                              if start <= index < set_at and token in (",", "join", "straight_join")]
    aliases = {}
    reads = {}
    for start in table_starts:
        name, end = qualified_name(tokens, start)
        if not name:
            # A derived table contributes reads through its SELECT below.
            continue
        table = name[-1]
        reads.setdefault(table.casefold(), table)
        alias_at = end + int(end < set_at and tokens[end].casefold() == "as")
        if alias_at < set_at and tokens[alias_at].casefold() not in ALIAS_STOP:
            alias, _ = qualified_name(tokens, alias_at)
            if alias:
                aliases[tuple(part.casefold() for part in alias)] = table
                continue
        aliases[tuple(part.casefold() for part in name)] = table
        aliases[(table.casefold(),)] = table

    # Read dependencies in SELECT subqueries can occur in JOIN, SET or WHERE.
    depth, selects = 0, set()
    for index, token in enumerate(tokens):
        word = token.casefold()
        if word == "(":
            depth += 1
        elif word == ")":
            selects.discard(depth)
            depth -= 1
        elif word == "select":
            selects.add(depth)
        elif word in ("from", "join", "straight_join") and depth in selects:
            name, _ = qualified_name(tokens, index + 1)
            if name:
                reads.setdefault(name[-1].casefold(), name[-1])

    # MyBatis may substitute the column name in a single-table UPDATE.
    if len(table_starts) == 1 and aliases and set_at < len(tokens):
        table = next(iter(aliases.values()))
        return [value for key, value in reads.items() if key != table.casefold()], [table], False

    end = next((index for index, token in outer if index > set_at and token in ("where", "order", "limit")),
               len(tokens))
    commas = [index for index, token in outer if set_at < index < end and token == ","]
    writes = {}
    unresolved = False
    for first, last in zip([set_at + 1] + [index + 1 for index in commas], commas + [end]):
        if first >= last:
            continue
        column, at = qualified_name(tokens, first)
        if not column or at >= last or tokens[at] != "=":
            unresolved = True
            continue
        table = aliases.get(tuple(part.casefold() for part in column[:-1])) if len(column) > 1 else None
        if table:
            writes.setdefault(table.casefold(), table)
        else:
            unresolved = True
    return [table for key, table in reads.items() if key not in writes], list(writes.values()), unresolved or not writes


def extract_read_write_tables(sql: str, op: str, *, unresolved=None):
    if op == "UPDATE":
        tokens = [match["token"] or "?" for match in SQL_TOKEN.finditer(sql) if not match["comment"]]
        separators = [index for index, token in top_level(tokens) if token == ";"]
        statements = [tokens[start + 1:end] for start, end in zip([-1] + separators, separators + [len(tokens)])
                      if start + 1 < end]
        if statements and all(statement[0].casefold() == "update" for statement in statements):
            reads, writes = {}, {}
            for statement in statements:
                sql_reads, sql_writes, missing = update_read_write_tables(statement)
                reads.update((table.casefold(), table) for table in sql_reads)
                writes.update((table.casefold(), table) for table in sql_writes)
                if missing and unresolved is not None:
                    unresolved.append("SET 的目标列无法全部绑定到具体表。")
            return list(reads.values()), list(writes.values())

    cleaned = re.sub(r"--[^\n]*", " ", sql)
    cleaned = re.sub(r"/\*.*?\*/", " ", cleaned, flags=re.DOTALL)
    cleaned = re.sub(r"[#$]\{[^}]+\}", " __param__ ", cleaned)
    if op == "SELECT":
        reads = _extract_by_patterns(cleaned, READ_TABLE_PATTERNS)
        return reads, []
    # 剥离 MySQL ON DUPLICATE KEY UPDATE 子句，避免把列名（如 fail_type = VALUES(fail_type)）误识别为写表名
    cleaned_for_write = re.sub(r"\bon\s+duplicate\s+key\s+update\b.*", " ", cleaned, flags=re.IGNORECASE | re.DOTALL)
    writes = _extract_by_patterns(cleaned_for_write, WRITE_TABLE_PATTERNS)
    write_low = {t.lower() for t in writes}
    reads = [t for t in _extract_by_patterns(cleaned, READ_TABLE_PATTERNS) if t.lower() not in write_low]
    return reads, writes


def locate_statement_lines(lines: list, tag: str, stmt_id: str):
    start_re = re.compile(rf"<{tag}\b[^>]*\bid\s*=\s*['\"]{re.escape(stmt_id)}['\"]")
    end_tok = f"</{tag}>"
    start_line = None
    for idx, line in enumerate(lines, 1):
        if start_line is None and start_re.search(line):
            start_line = idx
            if "/>" in line or end_tok in line:
                return start_line, idx
        elif start_line is not None and end_tok in line:
            return start_line, idx
    return start_line, start_line


def parse_all():
    index = {}
    file_count = 0
    stmt_count = 0
    parse_errors = []

    for xml_path in sorted(REPO.rglob("*.xml")):
        rel = xml_path.relative_to(REPO).as_posix()
        if rel.endswith("pom.xml") or "/target/" in rel:
            continue
        text = xml_path.read_text(encoding="utf-8-sig", errors="ignore")
        if "<mapper" not in text:
            continue
        try:
            root = ET.fromstring(text)
        except ET.ParseError as e:
            parse_errors.append({"file": rel, "error": str(e)})
            continue
        if strip_tag(root.tag) != "mapper":
            continue
        ns = root.attrib.get("namespace")
        if not ns:
            continue
        file_count += 1
        lines = text.splitlines()
        sql_frags = {}
        for child in root:
            if strip_tag(child.tag) == "sql" and child.attrib.get("id"):
                sql_frags[child.attrib["id"]] = child

        ns_map = index.setdefault(ns, {})
        for child in root:
            tag = strip_tag(child.tag)
            if tag not in STMT_TAGS:
                continue
            sid = child.attrib.get("id")
            if not sid:
                continue
            dyn = set()
            sql_text = collect_sql_text(child, sql_frags, dyn)
            unresolved = []
            read_tbls, write_tbls = extract_read_write_tables(sql_text, STMT_TAGS[tag], unresolved=unresolved)
            tables = list(dict.fromkeys(write_tbls + read_tbls))
            sl, el = locate_statement_lines(lines, tag, sid)
            ns_map[sid] = {
                "op": STMT_TAGS[tag],
                "tables": tables,
                "readTables": read_tbls,
                "writeTables": write_tbls,
                "dynamicTags": sorted(dyn),
                "file": rel,
                "startLine": sl,
                "endLine": el,
            }
            if unresolved:
                ns_map[sid]["writeTargetDiagnostic"] = unresolved[0]
            stmt_count += 1

    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({
        "schema": "mybatis-xml-index/0.1",
        "mapperFiles": file_count,
        "statements": stmt_count,
        "parseErrors": parse_errors,
        "namespaces": index,
    }, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Parsed {file_count} mapper XML files, {stmt_count} SQL statements, {len(parse_errors)} errors -> {OUT}")


if __name__ == "__main__":
    parse_all()
