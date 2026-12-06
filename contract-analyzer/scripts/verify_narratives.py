"""LLM 行为说明反幻觉交叉核验器。

对行为说明 JSON（默认 out/contracts/<service>/narratives/<routeId>.json，或通过 --narratives-root 指定的隔离目录）执行确定性核验：
  1. JSON Schema 严格校验：严格满足 docs/10-behavior-narrative.schema.json（Draft 2020-12，禁额外字段、强制 steps[i].order/condition/action/targets/outcome/evidence、sideEffects/edgeCasesAndErrors 结构、steps.order 从 1 连续编号）
  2. 源码证据真实性：每条 file#Lx[-Ly] 必须指向 xhy-5.11/xhy 内真实文件且行号不越界
  3. 写库无遗漏（强约束 sideEffects）：behaviorClosure.tablesWritten 中的每张表都必须列在 sideEffects 中
  4. 远调无遗漏（强约束 sideEffects）：behaviorClosure.outboundFeign 中的每个跨服务目标都必须列在 sideEffects 中
  5. 条件一致性：可按源码和目标定位的条件写库或 Feign 调用，不得在对应步骤中宣称无条件执行
  6. 分片/清单完整性（--shard / --exact-shard）：核验返回的 routeId 与分片清单完全一致，杜绝漏跑、少写或额外脏文件
"""
import argparse
import atexit
import hashlib
import json
import re
import shutil
import sys
import tempfile
import zipfile
from collections import defaultdict
from pathlib import Path
from unicodedata import normalize

from offline_schema import WHEELS, offline_validator

BASE = Path(__file__).resolve().parent.parent
REPO = BASE.parent / "xhy-5.11" / "xhy"
CONTRACTS = BASE / "out" / "contracts"
RULES_MERGED = BASE / "out" / "rules-merged.json"
NARRATIVE_SCHEMA_PATH = BASE / "docs" / "10-behavior-narrative.schema.json"

EV_RE = re.compile(r"^([^#]+)#L(\d+)(?:-L?(\d+))?$")
SPAN_FIND_RE = re.compile(r"([A-Za-z0-9_./-]+\.[A-Za-z0-9]+)#L(\d+)(?:-L?(\d+))?")
UNCONDITIONAL = re.compile(
    r"(?:(?:该步骤|此步骤)?(?:无条件(?:地)?|始终|总是)"
    r"(?:执行|触发|调用|进行|写入|更新|删除|发送|运行)?(?:该(?:操作|步骤|调用|请求))?"
    r"|无(?:前置条件|触发条件|任何条件)?|unconditional(?: execution|ly(?: executed| called| triggered)?)?"
    r"|always(?: (?:runs?|executes?|executed|calls?|called|triggers?|triggered))?"
    r"|none|no (?:pre)?conditions?)[。.!！]?",
    re.IGNORECASE,
)
DB_WRITE = re.compile(r"写入|写表|写库|落表|落库|改写|修改|更新|插入|批量写|删除|保存|持久化"
                      r"|\b(?:insert|update|delete|save|write)\b",
                      re.IGNORECASE)
DB_WRITE_KIND_RE = re.compile(
    r"^(?:(?:db|database)[_-]?(?:write|insert|update|delete)|database)$",
    re.IGNORECASE,
)
FEIGN_KIND_RE = re.compile(
    r"^(?:outbound[_-]?)?(?:feign|rpc)(?:[_-]?(?:call|read|write|rpc))?$|^outbound[_-]?http(?:[_-]?call)?$",
    re.IGNORECASE,
)
CALL_NAME = re.compile(r"[\w$.]+\.([a-zA-Z_$][\w$]*)\s*\(")
CONDITION_CONFLICT = "条件冲突"
_LINE_COUNT_CACHE = {}
_RULE_FILES_CACHE = None
_DEFAULT_SCHEMA_VALIDATOR = None


def _get_default_schema_validator():
    """Lazily compile docs/10-behavior-narrative.schema.json once for standalone verify_one() calls."""
    global _DEFAULT_SCHEMA_VALIDATOR
    if _DEFAULT_SCHEMA_VALIDATOR is not None:
        return _DEFAULT_SCHEMA_VALIDATOR
    directory = tempfile.mkdtemp(prefix="xhy-narrative-schema-")
    atexit.register(shutil.rmtree, directory, True)
    for name, digest in WHEELS.items():
        wheel = BASE / "benchmark" / "vendor" / name
        if hashlib.sha256(wheel.read_bytes()).hexdigest() != digest:
            raise ValueError(f"Wheel checksum mismatch: {name}")
        with zipfile.ZipFile(wheel) as archive:
            archive.extractall(directory)
    if directory not in sys.path:
        sys.path.insert(0, directory)
    from jschon import JSON, JSONSchema, create_catalog
    catalog = create_catalog("2020-12")
    schema = json.loads(NARRATIVE_SCHEMA_PATH.read_text(encoding="utf-8"))
    compiled = JSONSchema(schema, catalog=catalog)
    meta = compiled.validate()
    if not meta.valid:
        raise ValueError(f"Invalid narrative schema: {meta.output('basic')}")
    _DEFAULT_SCHEMA_VALIDATOR = lambda value: compiled.evaluate(JSON(value))
    return _DEFAULT_SCHEMA_VALIDATOR


def format_schema_errors(result) -> list:
    if result.valid:
        return []
    out = result.output("basic")
    msgs = []
    seen = set()
    for err in out.get("errors") or []:
        loc = err.get("instanceLocation") or "/"
        kw = err.get("keywordLocation") or ""
        detail = err.get("error")
        if detail is None:
            continue
        msg = f"Schema 校验失败 ({loc}): {detail}"
        if msg not in seen:
            seen.add(msg)
            msgs.append(msg)
    if not msgs:
        msgs.append(f"Schema 校验失败: {out}")
    return msgs


def load_global_rule_files() -> set:
    """Collect verified Java/XML source file paths referenced by out/rules-merged.json."""
    global _RULE_FILES_CACHE
    if _RULE_FILES_CACHE is not None:
        return _RULE_FILES_CACHE
    files = {
        "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java",
        "xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java",
    }
    if RULES_MERGED.is_file():
        rules = json.loads(RULES_MERGED.read_text(encoding="utf-8"))
        for rule in rules:
            reg = rule.get("registration") or ""
            for m in SPAN_FIND_RE.finditer(reg):
                files.add(m.group(1))
            for ev in rule.get("evidence") or []:
                if isinstance(ev, str):
                    files.add(ev.split("#", 1)[0].strip())
    _RULE_FILES_CACHE = files
    return files


def file_line_count(rel_file: str):
    if rel_file not in _LINE_COUNT_CACHE:
        p = (REPO / rel_file).resolve()
        if not p.is_file() or REPO.resolve() not in p.parents:
            _LINE_COUNT_CACHE[rel_file] = None
        else:
            _LINE_COUNT_CACHE[rel_file] = len(p.read_text(encoding="utf-8-sig", errors="replace").splitlines())
    return _LINE_COUNT_CACHE[rel_file]


def collect_evidences(obj, acc: list):
    if isinstance(obj, dict):
        for k, v in obj.items():
            if k == "evidence":
                if isinstance(v, list):
                    acc.extend(v)
                elif isinstance(v, str):
                    acc.append(v)
            else:
                collect_evidences(v, acc)
    elif isinstance(obj, list):
        for x in obj:
            collect_evidences(x, acc)


def evidence_span(value):
    match = EV_RE.fullmatch(value.strip()) if isinstance(value, str) else None
    if match:
        file, start, end = match.groups()
        return file, int(start), int(end or start)
    return None


def mentions(text, target, identifier_chars=r"a-zA-Z0-9_$"):
    return bool(target and re.search(
        rf"(?<![{identifier_chars}]){re.escape(target)}(?![{identifier_chars}])", text, re.IGNORECASE))


def condition_conflicts(closure, steps):
    """Match an explicit unconditional claim to a conditional source call."""
    operations = []
    for effect in closure.get("dbOps") or []:
        if effect.get("kind") in ("write", "delete"):
            table = effect.get("table", "").strip("`\"")
            name = CALL_NAME.match(effect.get("operation") or "")
            operations.append(("写库", table, name[1] if name else "", effect))
    for effect in closure.get("outboundFeign") or []:
        client = effect["clientFqn"].rsplit(".", 1)[-1]
        name = effect["clientMethod"].split("(", 1)[0]
        operations.append(("Feign", effect["path"], f"{client}.{name}", effect))
    if not any(effect.get("branch") for _, _, _, effect in operations):
        return []

    errors = []
    for i, step in enumerate(steps):
        if not isinstance(step, dict):
            continue
        claim = step.get("condition")
        if not isinstance(claim, str) or not UNCONDITIONAL.fullmatch(normalize("NFKC", claim).strip()):
            continue
        refs = step.get("evidence")
        spans = [span for ref in (refs if isinstance(refs, list) else [refs])
                 if (span := evidence_span(ref)) and 1 <= span[1] <= span[2]]
        if not spans:
            continue
        action = str(step.get("action") or "")
        targets = step.get("targets")
        names = targets if isinstance(targets, list) else [targets]
        text = " ".join([action, *(value for value in names if isinstance(value, str))])
        matches = defaultdict(list)

        def overlaps(location):
            return bool(location and any(file == location[0] and start <= location[2] and location[1] <= end
                                         for file, start, end in spans))

        for kind, target, name, effect in operations:
            call = evidence_span(effect.get("callSite"))
            if not call:
                continue
            direct = overlaps(call)
            if not direct and not (kind == "写库" and overlaps(evidence_span(effect.get("xmlEvidence")))):
                continue
            key = label = target
            if kind == "写库":
                explicit = mentions(action, name)
                if target in ("", "<unknown>") or not mentions(text, target):
                    continue
                if not explicit and not DB_WRITE.search(action):
                    continue
            else:
                explicit = mentions(text, name) or mentions(text, name.replace(".", "#"))
                path_mentioned = mentions(text, target, r"a-zA-Z0-9_./{}-")
                if not explicit and not path_mentioned:
                    continue
                key = target if path_mentioned else name
                label = f"{name} {target}"
            matches[(kind, key.casefold())].append(((direct, explicit), label, effect))

        for (kind, _), group in matches.items():
            best = max(rank for rank, _, _ in group)
            candidates = [record for record in group if record[0] == best]
            # Require a specific call site, including when multiple calls describe the same target.
            sites = {effect["callSite"] for _, _, effect in candidates}
            if len(sites) != 1 or any(not effect.get("branch") for _, _, effect in candidates):
                continue
            for _, label, effect in candidates:
                errors.append(f"{CONDITION_CONFLICT}: steps[{i}].condition={claim!r}，"
                              f"{kind} {label} 在 {effect['callSite']} 受 {effect['branch']} 控制。")
    return list(dict.fromkeys(errors))


def verify_one(contract: dict, narrative: dict, *, schema_validator=None, global_rule_files=None):
    errors = []
    warnings = []

    # 0) Draft 2020-12 JSON Schema 严格校验（docs/10-behavior-narrative.schema.json）
    validator = schema_validator or _get_default_schema_validator()
    schema_errs = format_schema_errors(validator(narrative))
    errors.extend(schema_errs)

    steps = narrative.get("steps") if isinstance(narrative, dict) else None
    if isinstance(steps, list) and steps:
        orders = [st.get("order") for st in steps if isinstance(st, dict)]
        if len(orders) == len(steps) and all(type(o) is int for o in orders):
            expected_orders = list(range(1, len(steps) + 1))
            if orders != expected_orders:
                errors.append(f"steps.order 必须从 1 连续编号，实际为 {orders}")

    # 1) 校验全部源码证据真实存在且行号有效
    evs = []
    collect_evidences(narrative, evs)
    if not evs:
        errors.append("行为说明中未包含任何源码证据引用")

    bc = contract["behaviorClosure"]
    # 合法静态证据文件 = 全闭包文件 + sourceSlices + staticFacts 中出现的源码文件 + handler 文件 + 全局规则文件
    known_static_files = set(bc.get("closureFiles") or [])
    known_static_files.update(s["file"] for s in bc.get("sourceSlices") or [])
    if (contract.get("handler") or {}).get("file"):
        known_static_files.add(contract["handler"]["file"])
    for d in bc.get("dbOps") or []:
        if d.get("callSite"):
            known_static_files.add(d["callSite"].split("#", 1)[0])
        if d.get("xmlEvidence"):
            known_static_files.add(d["xmlEvidence"].split("#", 1)[0])
    for t in bc.get("businessThrows") or []:
        if t.get("evidence"):
            known_static_files.add(t["evidence"].split("#", 1)[0])
    for f in bc.get("outboundFeign") or []:
        if f.get("callSite"):
            known_static_files.add(f["callSite"].split("#", 1)[0])
    for e in bc.get("eventsAndInfra") or []:
        if e.get("evidence"):
            known_static_files.add(e["evidence"].split("#", 1)[0])
    for tx in bc.get("transactions") or []:
        if tx.get("evidence"):
            known_static_files.add(tx["evidence"].split("#", 1)[0])

    rule_files = global_rule_files if global_rule_files is not None else load_global_rule_files()
    if known_static_files:
        known_static_files.update(rule_files)

    for ev in evs:
        if not isinstance(ev, str):
            errors.append(f"非法证据格式: {ev}")
            continue
        span = evidence_span(ev)
        if not span:
            errors.append(f"证据格式不符合 file#Lx[-Ly]: {ev}")
            continue
        rel_f, sl, el = span
        total = file_line_count(rel_f)
        if total is None:
            errors.append(f"证据文件不存在或越界: {ev}")
        elif sl < 1 or el < sl or el > total:
            errors.append(f"证据行号越界（文件共 {total} 行）: {ev}")
        elif (
            known_static_files
            and rel_f not in known_static_files
            and not rel_f.endswith(".xml")
            and not rel_f.endswith(".properties")
            and not rel_f.startswith("xhy-common/src/main/java/com/shy/common/util/")
        ):
            warnings.append(f"证据文件不在静态闭包中（请复核）: {ev}")

    # 2) sideEffects 按 kind + 完整标识符/路径逐条强制覆盖核对：
    #    - 写库表：必须在 db_write 类条目的 target/detail 中按完整词边界命中（避免 xhy_practitioner 被 xhy_practitioner_apply 误命中）
    #    - Feign：必须在同一条 outbound_feign 类条目的 target/detail 中命中完整路径（按路径边界）或同时命中客户端短名+方法名
    side_effects = narrative.get("sideEffects") if isinstance(narrative, dict) else None
    se_list = [item for item in side_effects if isinstance(item, dict)] if isinstance(side_effects, list) else []
    db_write_texts = [
        " ".join(str(item.get(k) or "") for k in ("target", "detail"))
        for item in se_list
        if isinstance(item.get("kind"), str) and DB_WRITE_KIND_RE.fullmatch(item["kind"].strip())
    ]
    feign_texts = [
        " ".join(str(item.get(k) or "") for k in ("target", "detail"))
        for item in se_list
        if isinstance(item.get("kind"), str) and FEIGN_KIND_RE.fullmatch(item["kind"].strip())
    ]
    for tbl in bc.get("tablesWritten") or []:
        if tbl != "<unknown>" and not any(mentions(text, tbl) for text in db_write_texts):
            errors.append(f"sideEffects 遗漏静态已证实的写库表（须在 db_write 类条目中完整提及表名）: {tbl}")

    for fe in bc.get("outboundFeign") or []:
        short_client = fe["clientFqn"].rsplit(".", 1)[-1]
        mname = fe["clientMethod"].split("(", 1)[0]
        path = fe["path"]
        matched = any(
            mentions(text, path, r"a-zA-Z0-9_./{}-")
            or (mentions(text, short_client) and mentions(text, mname))
            for text in feign_texts
        )
        if not matched:
            errors.append(
                f"sideEffects 遗漏静态已证实的 Feign 跨服务调用（须在同条 outbound_feign 条目中写明客户端短名+方法名或完整路径）: "
                f"{short_client}.{mname} ({fe['targetApp']} {path})"
            )

    if isinstance(steps, list):
        errors.extend(condition_conflicts(bc, steps))
    errors.extend(exception_mapping_errors(narrative))
    return errors, warnings


def exception_mapping_errors(narrative: dict) -> list:
    """Catch deterministic GlobeExceptionHandler branch/code mismatches in steps and edgeCasesAndErrors."""
    errors = []
    if not isinstance(narrative, dict):
        return errors

    bind_with_445_re = re.compile(
        r"(?:\b445\b[^。；\n]{0,40}\b(?:BindException|MethodArgumentNotValidException)\b"
        r"|(?:TypeMismatch|MethodArgumentTypeMismatchException)\s*[/、或]\s*BindException"
        r"|\bBindException\s*[/、或]\s*(?:TypeMismatch|MethodArgumentTypeMismatchException))",
        re.IGNORECASE,
    )
    zh_val_445_re = re.compile(
        r"(?:@Valid(?:ated)?(?:\([^)]*\))?[^。；\n]{0,20}(?:校验|绑定)"
        r"|(?:未通过|不通过)\s*@Valid(?:ated)?(?:\([^)]*\))?"
        r"|(?:请求体|表单|字段约束)[^。；，\n]{0,24}(?:校验(?:失败|未通过|不通过)|绑定(?:失败|/校验失败)))",
        re.IGNORECASE,
    )

    def check_item(loc: str, txt: str, evs: list):
        has_bind = bool(re.search(r"\b(?:BindException|MethodArgumentNotValidException)\b", txt))
        has_445 = bool(re.search(r"\b445\b", txt))
        has_443 = bool(re.search(r"\b443\b", txt))
        # 1) BindException / MethodArgumentNotValidException 映射为 445（含与 443 并列但把 BindException 归到 445 的混写）
        if has_bind and has_445 and (not has_443 or bind_with_445_re.search(txt)):
            errors.append(
                f"异常业务码错误: {loc} 将 BindException/MethodArgumentNotValidException 归入 445"
                "（GlobeExceptionHandler#L62-L66 实际返回 443，445 仅对应 MethodArgumentTypeMismatchException）"
            )
        # 2) 中文“@Validated/请求体/表单 校验或绑定失败”映射到 445（排除控制器显式调用 ResponseUtil.badArgumentValue 的场景）
        elif (
            zh_val_445_re.search(txt)
            and has_445
            and not has_443
            and "badArgumentValue" not in txt
        ):
            errors.append(
                f"异常业务码错误: {loc} 将请求体/表单/@Validated 校验或绑定失败写为 445"
                "（GlobeExceptionHandler#L62-L66 实际返回 443）"
            )
        # 3) MissingServletRequestParameterException 由 GlobeExceptionHandler#L73-L76 处理，不得仅引用 #L62-L66
        if (
            re.search(r"\bMissingServletRequestParameterException\b", txt)
            and not has_bind
        ):
            has_62 = False
            has_73 = False
            for ev in evs:
                sp = evidence_span(ev)
                if sp and sp[0].endswith("GlobeExceptionHandler.java"):
                    if sp[1] <= 66 and sp[2] >= 62 and sp[2] < 73:
                        has_62 = True
                    if sp[1] <= 76 and sp[2] >= 73:
                        has_73 = True
            if has_62 and not has_73:
                errors.append(
                    f"异常源码证据错位: {loc} 描述 MissingServletRequestParameterException，"
                    "却仅引用 BindException 分支 GlobeExceptionHandler.java#L62-L66（应引用 #L73-L76）"
                )

    for i, st in enumerate(narrative.get("steps") or []):
        if isinstance(st, dict):
            txt = " ".join(str(st.get(k) or "") for k in ("condition", "action", "outcome"))
            evs = [e for e in (st.get("evidence") or []) if isinstance(e, str)]
            check_item(f"steps[{i}]", txt, evs)
    for i, ee in enumerate(narrative.get("edgeCasesAndErrors") or []):
        if isinstance(ee, dict):
            txt = f"{ee.get('condition') or ''} {ee.get('result') or ''}"
            evs = [e for e in (ee.get("evidence") or []) if isinstance(e, str)]
            check_item(f"edgeCasesAndErrors[{i}]", txt, evs)
    return errors


def resolve_narrative_file(narratives_root: Path, svc: str, rid: str) -> Path:
    """Resolve narrative path under standard or staging directory layouts."""
    candidates = [
        narratives_root / svc / "narratives" / f"{rid}.json",
        narratives_root / svc / f"{rid}.json",
        narratives_root / f"{rid}.json",
    ]
    for p in candidates:
        if p.is_file():
            return p
    return candidates[0]


def load_shard_entries(shard_paths: list) -> list:
    """Load expected (service, routeId) pairs from shard or manifest JSON files."""
    entries = []
    seen = set()
    for sp in shard_paths:
        data = json.loads(Path(sp).read_text(encoding="utf-8"))
        rows = data if isinstance(data, list) else data.get("routes") or data.get("items") or []
        for row in rows:
            svc = row["service"]
            rid = row["routeId"]
            key = (svc, rid)
            if key not in seen:
                seen.add(key)
                entries.append(key)
    return entries


def discover_narrative_files(narratives_root: Path, svcs: list) -> dict:
    """Map (service, routeId) -> Path for existing narrative files under narratives_root."""
    found = {}
    for svc in svcs:
        for base_dir in (narratives_root / svc / "narratives", narratives_root / svc):
            if not base_dir.is_dir():
                continue
            for nf in sorted(base_dir.glob("*.json")):
                if nf.name in ("index.json", "manifest.json", "narrative-verification.json"):
                    continue
                if (CONTRACTS / svc / "routes" / f"{nf.stem}.json").is_file():
                    found.setdefault((svc, nf.stem), nf)
    # Also support flat directory layout (<narratives_root>/<routeId>.json) when narratives_root != CONTRACTS
    if narratives_root != CONTRACTS and narratives_root.is_dir():
        for nf in sorted(narratives_root.glob("*.json")):
            if nf.name in ("index.json", "manifest.json", "narrative-verification.json"):
                continue
            for svc in svcs:
                if (CONTRACTS / svc / "routes" / f"{nf.stem}.json").is_file():
                    found.setdefault((svc, nf.stem), nf)
                    break
    return found


ROOT_META_JSON = {"index.json", "manifest.json", "narrative-verification.json", "l2-eval.json"}


def discover_all_candidate_files(narratives_root: Path, report_path: Path) -> list:
    """Discover all JSON narrative candidate files under narratives_root for --exact-shard,
    including unknown/non-contract routeIds and unexpected service directories."""
    if not narratives_root.is_dir():
        return []
    report_resolved = report_path.resolve()
    root_resolved = narratives_root.resolve()
    found = []
    if root_resolved == CONTRACTS.resolve():
        for svc_dir in sorted(p for p in CONTRACTS.iterdir() if p.is_dir()):
            ndir = svc_dir / "narratives"
            if not ndir.is_dir():
                continue
            for nf in sorted(ndir.glob("*.json")):
                if nf.resolve() == report_resolved:
                    continue
                found.append(nf)
    else:
        for nf in sorted(narratives_root.rglob("*.json")):
            resolved = nf.resolve()
            if resolved == report_resolved:
                continue
            if nf.parent.resolve() == root_resolved and nf.name in ROOT_META_JSON:
                continue
            found.append(nf)
    return found


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--service", help="仅核验指定服务")
    ap.add_argument("--shard", action="append", help="分片/清单 JSON 路径（可重复），强制校验清单中 100% routeId 均已落盘并通过核验")
    ap.add_argument("--exact-shard", action="store_true", help="配合 --shard 使用：额外禁止 narratives-root 中出现分片清单之外的任何多余 JSON 文件（含不存在于契约库的 routeId）")
    ap.add_argument("--narratives-root", help="自定义行为说明根目录（默认 out/contracts；用于隔离试跑或独立分片验收）")
    ap.add_argument("--report-out", help="自定义核验报告 JSON 输出路径")
    ap.add_argument("--strict", action="store_true", help="有任意错误（含缺失/多余分片路由）时返回非 0 退出码")
    ap.add_argument("--quiet", action="store_true", help="仅输出失败项与汇总统计")
    args = ap.parse_args()

    narratives_root = Path(args.narratives_root).resolve() if args.narratives_root else CONTRACTS
    if args.report_out:
        report_path = Path(args.report_out)
    elif args.narratives_root:
        report_path = narratives_root / "narrative-verification.json"
    else:
        report_path = CONTRACTS / "narrative-verification.json"

    all_svcs = sorted(p.name for p in CONTRACTS.iterdir() if p.is_dir())
    svcs = [args.service] if args.service else all_svcs

    schema = json.loads(NARRATIVE_SCHEMA_PATH.read_text(encoding="utf-8"))
    global_rule_files = load_global_rule_files()

    checked = passed = failed = missing = extra = 0
    conflict_routes = conflicts = 0
    report = []
    extra_entries = []

    with offline_validator() as compile_schema:
        schema_validator = compile_schema(schema)

        if args.shard:
            expected_entries = load_shard_entries(args.shard)
            if args.service:
                expected_entries = [(s, r) for s, r in expected_entries if s == args.service]
            expected_paths = set()

            for svc, rid in expected_entries:
                cpath = CONTRACTS / svc / "routes" / f"{rid}.json"
                if not cpath.is_file():
                    checked += 1
                    failed += 1
                    errs = [f"分片中的路由契约不存在: {svc}/{rid}"]
                    print(f"[FAIL] {svc}/{rid}: {errs}")
                    report.append({"service": svc, "routeId": rid, "path": "", "passed": False, "errors": errs, "warnings": []})
                    continue
                contract = json.loads(cpath.read_text(encoding="utf-8"))
                nf = resolve_narrative_file(narratives_root, svc, rid)
                checked += 1
                if not nf.is_file():
                    missing += 1
                    failed += 1
                    errs = [f"缺失分片路由的行为说明文件: {nf}"]
                    print(f"[FAIL] {svc}/{rid} ({contract['route']['declaredPath']}): {errs}")
                    report.append({
                        "service": svc, "routeId": rid, "path": contract["route"]["declaredPath"],
                        "passed": False, "errors": errs, "warnings": [],
                    })
                    continue
                expected_paths.add(nf.resolve())
                try:
                    narrative = json.loads(nf.read_text(encoding="utf-8"))
                except Exception as exc:
                    failed += 1
                    errs = [f"JSON 解析失败: {exc}"]
                    print(f"[FAIL] {svc}/{rid} ({contract['route']['declaredPath']}): {errs}")
                    report.append({
                        "service": svc, "routeId": rid, "path": contract["route"]["declaredPath"],
                        "passed": False, "errors": errs, "warnings": [],
                    })
                    continue
                errs, warns = verify_one(
                    contract, narrative,
                    schema_validator=schema_validator,
                    global_rule_files=global_rule_files,
                )
                route_conflicts = sum(error.startswith(CONDITION_CONFLICT + ":") for error in errs)
                conflicts += route_conflicts
                conflict_routes += bool(route_conflicts)
                if errs:
                    failed += 1
                    print(f"[FAIL] {svc}/{rid} ({contract['route']['declaredPath']}): {errs}")
                else:
                    passed += 1
                    if not args.quiet:
                        print(f"[PASS] {svc}/{rid} ({contract['route']['declaredPath']})" + (f" warnings={warns}" if warns else ""))
                report.append({
                    "service": svc, "routeId": rid, "path": contract["route"]["declaredPath"],
                    "passed": not errs, "errors": errs, "warnings": warns,
                })

            if args.exact_shard:
                for nf in discover_all_candidate_files(narratives_root, report_path):
                    if nf.resolve() not in expected_paths:
                        extra += 1
                        failed += 1
                        rel = str(nf.resolve().relative_to(narratives_root.resolve()))
                        err_msg = f"存在分片清单之外的多余 JSON 文件: {nf}"
                        extra_entries.append({"relativePath": rel, "routeId": nf.stem, "file": str(nf), "error": err_msg})
                        print(f"[FAIL] EXTRA {rel}: {err_msg}")
        else:
            existing_map = discover_narrative_files(narratives_root, svcs)
            for (svc, rid), nf in sorted(existing_map.items()):
                cpath = CONTRACTS / svc / "routes" / f"{rid}.json"
                if not cpath.is_file():
                    continue
                checked += 1
                contract = json.loads(cpath.read_text(encoding="utf-8"))
                try:
                    narrative = json.loads(nf.read_text(encoding="utf-8"))
                except Exception as exc:
                    failed += 1
                    errs = [f"JSON 解析失败: {exc}"]
                    print(f"[FAIL] {svc}/{rid} ({contract['route']['declaredPath']}): {errs}")
                    report.append({
                        "service": svc, "routeId": rid, "path": contract["route"]["declaredPath"],
                        "passed": False, "errors": errs, "warnings": [],
                    })
                    continue
                errs, warns = verify_one(
                    contract, narrative,
                    schema_validator=schema_validator,
                    global_rule_files=global_rule_files,
                )
                route_conflicts = sum(error.startswith(CONDITION_CONFLICT + ":") for error in errs)
                conflicts += route_conflicts
                conflict_routes += bool(route_conflicts)
                if errs:
                    failed += 1
                    print(f"[FAIL] {svc}/{rid} ({contract['route']['declaredPath']}): {errs}")
                else:
                    passed += 1
                    if not args.quiet:
                        print(f"[PASS] {svc}/{rid} ({contract['route']['declaredPath']})" + (f" warnings={warns}" if warns else ""))
                report.append({
                    "service": svc, "routeId": rid, "path": contract["route"]["declaredPath"],
                    "passed": not errs, "errors": errs, "warnings": warns,
                })

    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(json.dumps({
        "checked": checked,
        "passed": passed,
        "failed": failed,
        "missing": missing,
        "extra": extra,
        "conditionConflicts": conflicts,
        "routesWithConditionConflicts": conflict_routes,
        "extraItems": extra_entries,
        "items": report,
    }, ensure_ascii=False, indent=2), encoding="utf-8")
    print(
        f"Narrative verification: checked={checked} passed={passed} failed={failed} "
        f"missing={missing} extra={extra} "
        f"condition_conflicts={conflicts} routes_with_conflicts={conflict_routes}"
    )
    if args.strict and failed > 0:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
