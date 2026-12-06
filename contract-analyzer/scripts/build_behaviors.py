"""基于 routes-enriched.json + callgraph/<service>.json + mybatis-xml-index.json + feign-edges.json，
为全量 4,186 条路由构建确定性行为闭包（调用链、DB 读写表、Feign 远调、业务异常映射、事务/事件/Redis、源码切片）
并输出规范化的逐路由 JSON 契约。

输出：
  out/contracts/<service>/index.json
  out/contracts/<service>/routes/<routeId>.json
  out/contracts/summary.json
  out/contracts/summary.md
"""
import json
import re
from collections import Counter, defaultdict, deque
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
REPO = BASE.parent / "xhy-5.11" / "xhy"
ROUTES_DIR = BASE / "out" / "routes"
CG_DIR = BASE / "out" / "callgraph"
OUT_DIR = BASE / "out" / "contracts"
RULES_MERGED = BASE / "out" / "rules-merged.json"

SERVICES = [
    "xhy-api", "xhy-super-admin", "xhy-declare-service", "xhy-info-service",
    "xhy-open-api", "xhy-resource-service", "xhy-es",
]

# MyBatis-Plus / tk.mybatis / 常见 DAO 方法名 -> read / write 判定
WRITE_PREFIXES = (
    "save", "insert", "add", "create", "update", "modify", "edit", "set", "mark",
    "remove", "delete", "del", "batchInsert", "batchUpdate", "batchDelete", "upsert",
    "lambdaUpdate", "incr", "decr", "logicDelete", "clear", "reset",
)
READ_PREFIXES = (
    "get", "select", "find", "query", "list", "page", "count", "exists", "check",
    "lambdaQuery", "search", "stat", "sum", "fetch", "load", "read", "by",
)

# 已知异常类型 -> GlobeExceptionHandler 业务码映射
EXCEPTION_CODE_MAP = {
    "cn.hutool.core.exceptions.ValidateException": (447, "业务校验失败（errmsg 取异常消息）"),
    "com.shy.common.exception.NoAuthorityException": (426, "无访问权限！"),
    "com.shy.common.exception.UnauthorizedException": (401, "登录过期或未认证"),
    "com.shy.common.exception.IllegalRequestException": (423, "非法请求"),
    "com.shy.common.exception.UnLoginException": (556, "请先登录！"),
    "com.shy.common.exception.ServiceException": (447, "业务异常"),
    "com.shy.common.exception.BusinessException": (447, "业务异常"),
    "com.shy.common.exception.CustomException": (None, "自定义错误码业务异常"),
    "java.lang.IllegalArgumentException": (445, "参数值不对"),
}


def classify_dao_op(method_name: str):
    low = method_name.lower()
    for p in WRITE_PREFIXES:
        if low.startswith(p.lower()):
            return "write"
    for p in READ_PREFIXES:
        if low.startswith(p.lower()):
            return "read"
    return None


def classify_auth_level(crosscutting: list) -> str:
    ids = {c["ruleId"] for c in crosscutting}
    if "auth.ignore-path" in ids:
        return "public_ignore_path"
    if "auth.public-read-only" in ids:
        return "mina_public_readonly"
    if "auth.principal-type-superadmin" in ids:
        return "superadmin_required"
    if "auth.principal-type-admin" in ids:
        return "admin_required"
    if "auth.mina-anonymous" in ids:
        return "mina_bearer_or_legacy"
    if "auth.bearer-token" in ids:
        return "bearer_token_required"
    return "unclassified"


def lookup_method(cls_info: dict, sig: str, name: str):
    methods = cls_info.get("methods") or {}
    if sig in methods:
        return sig, methods[sig]
    # 同名唯一匹配兜底（处理泛型擦除差异）
    cands = [(k, v) for k, v in methods.items() if v.get("name") == name]
    if len(cands) == 1:
        return cands[0]
    # 参数个数匹配兜底
    argc = 0 if sig.endswith("()") else sig.count(",") + 1
    by_argc = [(k, v) for k, v in cands if (0 if k.endswith("()") else k.count(",") + 1) == argc]
    if len(by_argc) == 1:
        return by_argc[0]
    return None, None


# 排除无业务语义/无副作用的纯工具类进入调用闭包与切片
SKIP_CLOSURE_OWNERS = {
    "com.shy.common.util.ResponseUtil",
    "com.shy.common.entity.ApiResult",
    "com.shy.common.util.CallerStackUtil",
    "com.shy.common.util.CommonUtil",
    "com.shy.common.util.BatchExecutor",
    "com.shy.common.util.DateUtil",
    "com.shy.common.util.DateUtils",
    "com.shy.common.util.StringUtils",
    "com.shy.common.util.JsonUtils",
    "com.shy.common.util.BeanCopyUtils",
}


def norm_table(name):
    if not name:
        return None
    return str(name).strip().strip("`").strip()

# MyBatis-Plus / tk.mybatis 真正执行 SQL 的接口/基类（排除 QueryWrapper/UpdateWrapper 等条件构造器）
MYBATIS_EXEC_PREFIXES = (
    "com.baomidou.mybatisplus.extension.service.IService",
    "com.baomidou.mybatisplus.extension.service.impl.ServiceImpl",
    "com.baomidou.mybatisplus.core.mapper.BaseMapper",
    "com.baomidou.mybatisplus.extension.conditions.query.",
    "com.baomidou.mybatisplus.extension.conditions.update.",
    "tk.mybatis.mapper.common.",
)
WRAPPER_BUILDER_PREFIXES = (
    "com.baomidou.mybatisplus.core.conditions.",
    "tk.mybatis.mapper.entity.Example",
)


def is_mybatis_exec_owner(owner: str, method_name: str) -> bool:
    if not owner:
        return False
    if any(owner.startswith(p) for p in WRAPPER_BUILDER_PREFIXES):
        return False
    if owner.startswith("com.baomidou.mybatisplus.extension.conditions."):
        # ChainWrapper 只有终端执行方法才算 DB 操作
        return method_name in ("one", "list", "count", "exists", "page", "update", "remove")
    return any(owner.startswith(p) for p in MYBATIS_EXEC_PREFIXES)


_SRC_LINES_CACHE = {}
_FORMAL_PARAMS_CACHE = {}


def _read_repo_lines(rel_file: str) -> list:
    if rel_file not in _SRC_LINES_CACHE:
        p = REPO / rel_file
        _SRC_LINES_CACHE[rel_file] = p.read_text(encoding="utf-8-sig", errors="replace").splitlines() if p.is_file() else []
    return _SRC_LINES_CACHE[rel_file]


def _split_top_level(s: str) -> list:
    parts, buf = [], []
    depth_p = depth_b = depth_a = 0
    in_str = None
    i = 0
    while i < len(s):
        ch = s[i]
        if in_str:
            buf.append(ch)
            if ch == "\\" and i + 1 < len(s):
                i += 1
                buf.append(s[i])
            elif ch == in_str:
                in_str = None
        else:
            if ch in ('"', "'"):
                in_str = ch
                buf.append(ch)
            elif ch == "(":
                depth_p += 1
                buf.append(ch)
            elif ch == ")":
                depth_p = max(0, depth_p - 1)
                buf.append(ch)
            elif ch == "[":
                depth_b += 1
                buf.append(ch)
            elif ch == "]":
                depth_b = max(0, depth_b - 1)
                buf.append(ch)
            elif ch == "<":
                depth_a += 1
                buf.append(ch)
            elif ch == ">":
                depth_a = max(0, depth_a - 1)
                buf.append(ch)
            elif ch == "," and depth_p == 0 and depth_b == 0 and depth_a == 0:
                parts.append("".join(buf).strip())
                buf = []
            else:
                buf.append(ch)
        i += 1
    tail = "".join(buf).strip()
    if tail:
        parts.append(tail)
    return parts


def _extract_call_args(snippet: str, callee_name: str):
    if not snippet or not callee_name:
        return None
    m = re.search(rf"\b{re.escape(callee_name)}\s*\(", snippet)
    if not m:
        return None
    i = m.end()
    depth = 1
    in_str = None
    start = i
    while i < len(snippet) and depth > 0:
        ch = snippet[i]
        if in_str:
            if ch == "\\" and i + 1 < len(snippet):
                i += 2
                continue
            if ch == in_str:
                in_str = None
        else:
            if ch in ('"', "'"):
                in_str = ch
            elif ch == "(":
                depth += 1
            elif ch == ")":
                depth -= 1
                if depth == 0:
                    return _split_top_level(snippet[start:i])
        i += 1
    return None


def _formal_param_names(rel_file: str, start_line: int, method_name: str) -> list:
    key = (rel_file, start_line, method_name)
    if key in _FORMAL_PARAMS_CACHE:
        return _FORMAL_PARAMS_CACHE[key]
    lines = _read_repo_lines(rel_file)
    header = " ".join(lines[max(0, start_line - 1) : min(len(lines), start_line + 15)])
    m = re.search(rf"\b{re.escape(method_name)}\s*\(", header)
    names = []
    if m:
        i = m.end()
        depth = 1
        start = i
        while i < len(header) and depth > 0:
            if header[i] == "(":
                depth += 1
            elif header[i] == ")":
                depth -= 1
                if depth == 0:
                    raw_params = _split_top_level(header[start:i])
                    for rp in raw_params:
                        rp = re.sub(r"@\w+(?:\([^)]*\))?", " ", rp).strip()
                        tokens = re.findall(r"[A-Za-z_$][\w$]*", rp)
                        if tokens:
                            names.append(tokens[-1])
                    break
            i += 1
    _FORMAL_PARAMS_CACHE[key] = names
    return names


def _compute_null_params(call_snippet: str, callee_name: str, callee_file: str, callee_start: int) -> frozenset:
    args = _extract_call_args(call_snippet, callee_name)
    if not args:
        return frozenset()
    formals = _formal_param_names(callee_file, callee_start, callee_name)
    if len(args) != len(formals):
        return frozenset()
    return frozenset(name for arg, name in zip(args, formals) if arg == "null")


def _is_branch_dead_for_null_params(branch: str, null_params: frozenset, rel_file: str, method_start: int, line_no: int) -> bool:
    """Return True only when a direct `if (...)` branch is statically provably false given literal-null arguments
    and those formal parameters are not reassigned before the branch."""
    if not branch or not null_params:
        return False
    m = re.search(r"\bif\s*\((.+)\)\s*$", branch.strip())
    if not m or "else" in branch[: m.start()]:
        return False
    cond = m.group(1).strip()
    # Conservative: bail out if any top-level disjunction `||` exists
    if "||" in cond:
        return False
    lines = _read_repo_lines(rel_file)
    prior_body = "\n".join(lines[max(0, method_start - 1) : max(0, line_no - 1)])
    for conj in (part.strip(" ()") for part in cond.split("&&")):
        var = None
        m1 = re.fullmatch(r"([A-Za-z_$][\w$]*)\s*!=\s*null", conj)
        m2 = re.fullmatch(r"null\s*!=\s*([A-Za-z_$][\w$]*)", conj)
        m3 = re.fullmatch(
            r"(?:Objects\.nonNull|ObjectUtil\.isNotNull|StrUtil\.isNotBlank|StrUtil\.isNotEmpty|"
            r"StringUtils\.isNotBlank|StringUtils\.isNotEmpty|CollUtil\.isNotEmpty|CollectionUtils\.isNotEmpty)"
            r"\s*\(\s*([A-Za-z_$][\w$]*)\s*\)",
            conj,
        )
        if m1:
            var = m1.group(1)
        elif m2:
            var = m2.group(1)
        elif m3:
            var = m3.group(1)
        if var and var in null_params:
            if not re.search(rf"(?<![A-Za-z0-9_$.]){re.escape(var)}\s*=(?!=)", prior_body):
                return True
    return False


def build_route_closure(route: dict, cg: dict, xml_ns: dict, feign_by_key: dict):
    classes = cg.get("classes") or {}
    impl_index = cg.get("implIndex") or {}

    h = route["handler"]
    start_cls = h["classFqn"]
    start_sig = h["signature"]
    start_name = h["methodName"]

    visited = set()
    queue = deque([(start_cls, start_sig, start_name, 0, None, None, frozenset())])

    call_nodes = []
    db_ops = []
    db_seen = set()
    outbound_feign = []
    feign_seen = set()
    business_throws = []
    throw_seen = set()
    transactions = []
    events_infra = []
    diagnostics = []

    MAX_DEPTH = 25
    MAX_METHODS = 300
    MAX_SLICES = 24
    depth_truncated = []
    depth_truncated_seen = set()

    while queue and len(call_nodes) < MAX_METHODS:
        cfqn, csig, cname, depth, incoming_branch, inherited_table, null_params = queue.popleft()
        if cfqn in SKIP_CLOSURE_OWNERS:
            continue
        cls_info = classes.get(cfqn)
        if not cls_info:
            continue

        # 若当前类是接口（且不是 Mapper XML），优先落到具体实现类
        if cls_info.get("isInterface") and cls_info.get("kind") != "mapper":
            impls = [x for x in impl_index.get(cfqn, []) if x in classes]
            if len(impls) == 1:
                cfqn = impls[0]
                cls_info = classes[cfqn]
            elif len(impls) > 1:
                diagnostics.append({
                    "kind": "MULTI_IMPL",
                    "severity": "warning",
                    "interface": cfqn,
                    "method": csig,
                    "candidates": impls,
                })
                for imp in impls[:2]:
                    if (imp, csig, inherited_table, null_params) not in visited:
                        queue.append((imp, csig, cname, depth, incoming_branch, inherited_table, null_params))
                continue

        matched_sig, minfo = lookup_method(cls_info, csig, cname)
        if not minfo:
            continue
        node_key = (cfqn, matched_sig, inherited_table, null_params)
        if node_key in visited:
            continue
        visited.add(node_key)

        eff_self_table = norm_table(cls_info.get("tableName")) or inherited_table
        cfile = cls_info["file"]
        ckind = cls_info.get("kind", "other")
        call_nodes.append({
            "depth": depth,
            "role": ckind,
            "classFqn": cfqn,
            "sig": matched_sig,
            "file": cfile,
            "startLine": minfo["startLine"],
            "endLine": minfo["endLine"],
            "incomingBranch": incoming_branch,
        })

    # 事务 / 异步 / 数据源 / 缓存注解
        for ann in minfo.get("annotations") or []:
            if ann["name"] in ("Transactional", "Async", "DataSource", "Cacheable", "CacheEvict", "CachePut"):
                tx_item = {
                    "annotation": ann["name"],
                    "src": ann.get("src"),
                    "classFqn": cfqn,
                    "method": matched_sig,
                    "evidence": f"{cfile}#L{ann['line']}",
                }
                if ann["name"] == "Transactional" and ann.get("src"):
                    pm = re.search(r"Propagation\.(\w+)", ann["src"])
                    if pm:
                        tx_item["propagation"] = pm.group(1)
                transactions.append(tx_item)

        # 抛异常与 AssertUtils
        for th in minfo.get("throws") or []:
            ex_type = th.get("exceptionType")
            via = th.get("via", "throw")
            if via.startswith("AssertUtils.") and not ex_type:
                ex_type = "cn.hutool.core.exceptions.ValidateException"
            code, desc = EXCEPTION_CODE_MAP.get(ex_type, (None, None))
            tkey = (cfile, th["line"], th.get("snippet"))
            if tkey not in throw_seen:
                throw_seen.add(tkey)
                business_throws.append({
                    "exceptionType": ex_type,
                    "via": via,
                    "snippet": th.get("snippet"),
                    "httpStatus": 200,
                    "businessCode": code,
                    "branch": th.get("branch") or incoming_branch,
                    "evidence": f"{cfile}#L{th['line']}",
                })

        # 事件 / Redis / MQ
        for ev in minfo.get("events") or []:
            events_infra.append({
                "owner": ev.get("owner"),
                "method": ev.get("method"),
                "snippet": ev.get("snippet"),
                "branch": ev.get("branch") or incoming_branch,
                "evidence": f"{cfile}#L{ev['line']}",
            })

        # 遍历本方法内所有调用点
        for call in minfo.get("calls") or []:
            owner = call.get("owner")
            recv = call.get("receiverType")
            callee_sig = call.get("sig") or ""
            callee_name = call.get("name") or ""
            ln = call["line"]
            if null_params and _is_branch_dead_for_null_params(call.get("branch"), null_params, cfile, minfo["startLine"], ln):
                continue
            eff_branch = call.get("branch") or incoming_branch
            call_site = f"{cfile}#L{ln}"

            # 1) Feign 跨服务调用
            fkey = (owner, callee_sig)
            if fkey not in feign_by_key and recv:
                fkey = (recv, callee_sig)
            if fkey in feign_by_key:
                fe = feign_by_key[fkey]
                f_dedup = (fe["clientFqn"], fe["clientMethod"], call_site)
                if f_dedup not in feign_seen:
                    feign_seen.add(f_dedup)
                    outbound_feign.append({
                        "clientFqn": fe["clientFqn"],
                        "clientMethod": fe["clientMethod"],
                        "targetApp": fe["targetApp"],
                        "targetModule": fe.get("targetModule"),
                        "methods": fe["methods"],
                        "path": fe["path"],
                        "matchStatus": fe["matchStatus"],
                        "providerRouteId": fe.get("providerRouteId"),
                        "providerHandler": fe.get("providerHandler"),
                        "branch": eff_branch,
                        "callSite": call_site,
                        "snippet": call.get("snippet"),
                    })
                continue

            # 2) MyBatis XML 精确 SQL 匹配（直接调 Mapper 或 ServiceImpl 调 baseMapper）
            target_cls_fqn = recv if (recv and recv in classes) else owner
            target_cls = classes.get(target_cls_fqn) if target_cls_fqn else None

            # 检查 XML（先查 target_cls_fqn，再查其 mapperType）
            xml_hit = None
            xml_ns_used = None
            for cand_ns in (target_cls_fqn, owner, (target_cls or {}).get("mapperType")):
                if cand_ns and cand_ns in xml_ns and callee_name in xml_ns[cand_ns]:
                    xml_hit = xml_ns[cand_ns][callee_name]
                    xml_ns_used = cand_ns
                    break

            if xml_hit:
                fallback_tbl = norm_table((target_cls or {}).get("tableName"))
                xml_reads = [norm_table(t) for t in (xml_hit.get("readTables") or []) if norm_table(t)]
                xml_writes = [norm_table(t) for t in (xml_hit.get("writeTables") or []) if norm_table(t)]
                xml_evidence = f"{xml_hit['file']}#L{xml_hit['startLine']}-{xml_hit['endLine']}"
                if write_target_issue := xml_hit.get("writeTargetDiagnostic"):
                    diagnostics.append({
                        "kind": "SQL_WRITE_TARGET_UNRESOLVED",
                        "severity": "warning",
                        "reason": write_target_issue,
                        "samples": [{"callSite": call_site}, {"callSite": xml_evidence}],
                    })
                    if not xml_writes:
                        xml_writes = ["<unknown>"]
                elif not xml_reads and not xml_writes:
                    if xml_hit["op"] == "SELECT":
                        xml_reads = [fallback_tbl or "<unknown>"]
                    else:
                        xml_writes = [fallback_tbl or "<unknown>"]
                for op_kind, sql_op_label, tbl_list in (
                    ("write", xml_hit["op"], xml_writes),
                    ("read", "SELECT" if xml_hit["op"] == "SELECT" else f"{xml_hit['op']}_JOIN_READ", xml_reads),
                ):
                    for tbl in tbl_list:
                        dkey = (op_kind, tbl, call_site, callee_name)
                        if dkey not in db_seen:
                            db_seen.add(dkey)
                            db_ops.append({
                                "kind": op_kind,
                                "sqlOp": sql_op_label,
                                "table": tbl,
                                "operation": call.get("snippet"),
                                "branch": eff_branch,
                                "callSite": call_site,
                                "xmlEvidence": xml_evidence,
                                "dynamicTags": xml_hit.get("dynamicTags") or [],
                            })
                continue

            # 3) MyBatis-Plus / tk.mybatis CRUD 调用（通过 IService / BaseMapper / Dao / Mapper 继承方法）
            is_mybatis_owner = is_mybatis_exec_owner(owner, callee_name)
            is_dao_or_mapper = target_cls and target_cls.get("kind") in ("dao", "mapper")
            table_name = norm_table((target_cls or {}).get("tableName"))
            if not table_name and target_cls_fqn:
                for imp in impl_index.get(target_cls_fqn, []):
                    if imp in classes and classes[imp].get("tableName"):
                        table_name = norm_table(classes[imp]["tableName"])
                        break

            if is_mybatis_owner and table_name:
                op_kind = classify_dao_op(callee_name) or "unknown"
                dkey = (op_kind, table_name, call_site, callee_name)
                if dkey not in db_seen:
                    db_seen.add(dkey)
                    db_ops.append({
                        "kind": op_kind,
                        "sqlOp": "SELECT" if op_kind == "read" else ("DML" if op_kind == "write" else "UNKNOWN"),
                        "table": table_name,
                        "operation": call.get("snippet"),
                        "branch": eff_branch,
                        "callSite": call_site,
                        "via": owner.rsplit(".", 1)[-1] + "." + callee_name,
                    })
                continue

            # 如果是对本类（ServiceImpl/DaoImpl 或其泛型基类 XhyBaseDaoImpl）调用 MyBatis-Plus CRUD
            if is_mybatis_owner and not table_name and eff_self_table:
                op_kind = classify_dao_op(callee_name) or "unknown"
                tbl = eff_self_table
                dkey = (op_kind, tbl, call_site, callee_name)
                if dkey not in db_seen:
                    db_seen.add(dkey)
                    db_ops.append({
                        "kind": op_kind,
                        "sqlOp": "SELECT" if op_kind == "read" else ("DML" if op_kind == "write" else "UNKNOWN"),
                        "table": tbl,
                        "operation": call.get("snippet"),
                        "branch": eff_branch,
                        "callSite": call_site,
                        "via": "this." + callee_name,
                    })
                continue

            # 4) 继续向项目内 Service / Dao / Helper 下钻
            if target_cls_fqn and target_cls_fqn in classes and target_cls_fqn not in SKIP_CLOSURE_OWNERS:
                next_targets = [target_cls_fqn]
                if classes[target_cls_fqn].get("isInterface") and target_cls_fqn in impl_index:
                    next_targets = [imp for imp in impl_index[target_cls_fqn] if imp in classes] or [target_cls_fqn]
                pass_table = eff_self_table if (target_cls_fqn == cls_info.get("superclass") or target_cls_fqn == cfqn) else None
                if depth >= MAX_DEPTH:
                    for nt in next_targets[:2]:
                        msig, mhit = lookup_method(classes[nt], callee_sig, callee_name)
                        child_nulls = _compute_null_params(call.get("snippet"), callee_name, classes[nt]["file"], mhit["startLine"]) if mhit else frozenset()
                        if mhit and (nt, msig, pass_table, child_nulls) not in visited:
                            dk = (nt, msig)
                            if dk not in depth_truncated_seen:
                                depth_truncated_seen.add(dk)
                                depth_truncated.append({"target": f"{nt}#{msig}", "callSite": call_site})
                    continue
                pushed = False
                for nt in next_targets[:2]:
                    msig, mhit = lookup_method(classes[nt], callee_sig, callee_name)
                    if mhit:
                        child_nulls = _compute_null_params(call.get("snippet"), callee_name, classes[nt]["file"], mhit["startLine"])
                        if (nt, msig, pass_table, child_nulls) not in visited:
                            queue.append((nt, msig, callee_name, depth + 1, eff_branch, pass_table, child_nulls))
                            pushed = True
                if not pushed and is_dao_or_mapper and table_name:
                    op_kind = classify_dao_op(callee_name) or "unknown"
                    dkey = (op_kind, table_name, call_site, callee_name)
                    if dkey not in db_seen:
                        db_seen.add(dkey)
                        db_ops.append({
                            "kind": op_kind,
                            "sqlOp": "SELECT" if op_kind == "read" else ("DML" if op_kind == "write" else "UNKNOWN"),
                            "table": table_name,
                            "operation": call.get("snippet"),
                            "branch": eff_branch,
                            "callSite": call_site,
                            "via": "dao-method-heuristic",
                        })

    # 显式检查并记录所有截断诊断（严禁静默截断）
    remaining_unvisited = []
    seen_pending = set()
    for p_cfqn, p_csig, p_cname, p_depth, _, p_tbl, p_nulls in queue:
        if p_cfqn in SKIP_CLOSURE_OWNERS:
            continue
        p_cls = classes.get(p_cfqn)
        if not p_cls:
            continue
        if p_cls.get("isInterface") and p_cls.get("kind") != "mapper":
            p_impls = [x for x in impl_index.get(p_cfqn, []) if x in classes]
            if len(p_impls) == 1:
                p_cfqn = p_impls[0]
                p_cls = classes[p_cfqn]
        p_msig, p_minfo = lookup_method(p_cls, p_csig, p_cname)
        if p_minfo and (p_cfqn, p_msig, p_tbl, p_nulls) not in visited and (p_cfqn, p_msig) not in seen_pending:
            seen_pending.add((p_cfqn, p_msig))
            remaining_unvisited.append(f"{p_cfqn}#{p_msig}")

    if remaining_unvisited:
        diagnostics.append({
            "kind": "CLOSURE_TRUNCATED",
            "severity": "warning",
            "limit": MAX_METHODS,
            "pendingMethods": len(remaining_unvisited),
            "samples": remaining_unvisited[:8],
            "reason": f"方法调用闭包达到上限 {MAX_METHODS}，仍有 {len(remaining_unvisited)} 个下游方法未展开，DB/Feign/异常可能不完整。",
        })

    if depth_truncated:
        diagnostics.append({
            "kind": "DEPTH_TRUNCATED",
            "severity": "warning",
            "limit": MAX_DEPTH,
            "skippedCalls": len(depth_truncated),
            "samples": depth_truncated[:8],
            "reason": f"调用深度达到上限 {MAX_DEPTH}，跳过 {len(depth_truncated)} 处更深层调用。",
        })

    if len(call_nodes) > MAX_SLICES:
        diagnostics.append({
            "kind": "SLICE_TRUNCATED",
            "severity": "info",
            "kept": MAX_SLICES,
            "total": len(call_nodes),
            "reason": f"LLM 源码切片仅保留前 {MAX_SLICES}/{len(call_nodes)} 个核心方法（完整 DB/Feign/异常已按全闭包统计）。",
        })

    is_truncated = bool(remaining_unvisited or depth_truncated)
    closure_files = sorted({n["file"] for n in call_nodes})

    tables_read = sorted({d["table"] for d in db_ops if d["kind"] == "read"})
    tables_written = sorted({d["table"] for d in db_ops if d["kind"] == "write"})

    if len(call_nodes) <= 1 and not db_ops and not outbound_feign:
        complexity = "TRIVIAL"
    elif len(call_nodes) > 6 or len(tables_read) + len(tables_written) > 3 or len(outbound_feign) > 1 or len(transactions) > 0:
        complexity = "COMPLEX"
    elif business_throws or outbound_feign or any(d.get("branch") for d in db_ops):
        complexity = "BRANCHED"
    else:
        complexity = "SIMPLE_CRUD"

    return {
        "complexity": complexity,
        "truncated": is_truncated,
        "tablesRead": tables_read,
        "tablesWritten": tables_written,
        "dbOps": db_ops,
        "outboundFeign": outbound_feign,
        "businessThrows": business_throws,
        "transactions": transactions,
        "eventsAndInfra": events_infra,
        "sourceSlices": call_nodes[:MAX_SLICES],
        "closureFiles": closure_files,
        "closureMethodCount": len(call_nodes),
        "diagnostics": diagnostics,
    }


def _controller_catches_all_to_literal(closure: dict) -> bool:
    """Detect controller entrypoints that wrap business logic in catch(Exception|Throwable) returning a literal string (e.g. 'fail')."""
    ctrl_sl = next((s for s in closure.get("sourceSlices") or [] if s.get("role") == "controller"), None)
    if not ctrl_sl or not ctrl_sl.get("file"):
        return False
    p = REPO / ctrl_sl["file"]
    if not p.is_file():
        return False
    lines = p.read_text(encoding="utf-8-sig", errors="replace").splitlines()
    code = "\n".join(lines[max(0, ctrl_sl["startLine"] - 1) : ctrl_sl["endLine"]])
    for m in re.finditer(r"catch\s*\(\s*(?:Exception|Throwable)\b[^)]*\)\s*\{([^}]*)\}", code, re.S):
        body = m.group(1)
        if re.search(r'\breturn\s+"[^"]*"\s*;', body) and "ResponseUtil" not in body and "throw " not in body:
            return True
    return False


def enrich_exception_responses(route: dict, closure: dict):
    """基于入参必填约束 + 闭包内抛出的异常 + 上下文注入，补全 responses[] 中的绑定/异常响应分支。"""
    responses = list(route.get("responses") or [])
    existing_codes = {(r.get("trigger"), r.get("businessCode")) for r in responses}

    params = (route.get("request") or {}).get("parameters") or []
    has_req_param = any(p.get("clientRequired") and p.get("in") in ("query", "queryOrForm", "path", "header") for p in params)
    has_validated_bind = any(
        p.get("in") == "modelAttribute"
        or any(a.get("name") in ("Valid", "Validated") for a in (p.get("annotations") or []))
        for p in params
    )
    has_typed_param = any(p.get("in") in ("query", "queryOrForm", "path") and p.get("erasure") not in ("java.lang.String",) for p in params)
    has_req_ctx = any(p.get("in") == "context" and p.get("contextRequired", True) for p in params)

    if (has_req_param or has_validated_bind) and ("binding", 443) not in existing_codes:
        if has_req_param and has_validated_bind:
            desc_443 = (
                "缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）"
                "或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66）"
            )
        elif has_req_param:
            desc_443 = "缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）"
        else:
            desc_443 = "参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66）"
        responses.append({
            "trigger": "binding",
            "description": desc_443,
            "httpStatus": 200,
            "businessCode": 443,
            "mediaType": "application/json",
            "bodyKind": "json",
            "bodySchema": {
                "type": "object",
                "properties": {"errno": {"const": 443}, "errmsg": {"const": "参数不对"}},
                "required": ["errmsg", "errno"],
                "additionalProperties": False,
            },
        })
        existing_codes.add(("binding", 443))

    if has_typed_param and ("binding", 445) not in existing_codes:
        responses.append({
            "trigger": "binding",
            "description": "参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97）",
            "httpStatus": 200,
            "businessCode": 445,
            "mediaType": "application/json",
            "bodyKind": "json",
            "bodySchema": {
                "type": "object",
                "properties": {"errno": {"const": 445}, "errmsg": {"const": "参数值不对"}},
                "required": ["errmsg", "errno"],
                "additionalProperties": False,
            },
        })
        existing_codes.add(("binding", 445))

    if has_req_ctx and ("exception", 426) not in existing_codes:
        responses.append({
            "trigger": "exception",
            "description": "上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler）",
            "httpStatus": 200,
            "businessCode": 426,
            "mediaType": "application/json",
            "bodyKind": "json",
            "bodySchema": {
                "type": "object",
                "properties": {"errno": {"const": 426}, "errmsg": {"const": "无访问权限！"}},
                "required": ["errmsg", "errno"],
                "additionalProperties": False,
            },
        })
        existing_codes.add(("exception", 426))

    # 若控制器自身用 catch(Exception|Throwable) 兜底返回原始字符串（如支付宝回调返回 "fail"），则不合成 447 全局异常响应
    if _controller_catches_all_to_literal(closure):
        return responses

    # 闭包内实际抛出的业务异常
    throws_by_code = defaultdict(list)
    for th in closure.get("businessThrows") or []:
        code = th.get("businessCode")
        if code is not None:
            throws_by_code[code].append(th)

    for code, items in sorted(throws_by_code.items()):
        if ("exception", code) in existing_codes:
            continue
        responses.append({
            "trigger": "exception",
            "description": f"业务校验/异常抛出（{len(items)} 处）",
            "httpStatus": 200,
            "businessCode": code,
            "mediaType": "application/json",
            "bodyKind": "json",
            "bodySchema": {
                "type": "object",
                "properties": {"errno": {"const": code}, "errmsg": {"type": "string"}},
                "required": ["errmsg", "errno"],
                "additionalProperties": False,
            },
            "sources": [{"evidence": x["evidence"], "snippet": x["snippet"], "branch": x.get("branch")} for x in items[:8]],
        })
        existing_codes.add(("exception", code))

    return responses


def build_all():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    xml_data = json.loads((CG_DIR / "mybatis-xml-index.json").read_text(encoding="utf-8"))
    xml_ns = xml_data.get("namespaces") or {}

    feign_data = json.loads((ROUTES_DIR / "feign-edges.json").read_text(encoding="utf-8"))
    feign_by_key = {}
    for e in feign_data.get("edges") or []:
        feign_by_key[(e["clientFqn"], e["clientMethod"])] = e

    overall_complexity = Counter()
    overall_auth = Counter()
    overall_diag_kinds = Counter()
    svc_summaries = []
    tot_routes = tot_with_db = tot_with_write = tot_with_feign = tot_with_tx = tot_with_throws = tot_truncated = 0

    for svc in SERVICES:
        routes = json.loads((ROUTES_DIR / svc / "routes-enriched.json").read_text(encoding="utf-8"))
        cg = json.loads((CG_DIR / f"{svc}.json").read_text(encoding="utf-8"))

        svc_dir = OUT_DIR / svc
        rdir = svc_dir / "routes"
        rdir.mkdir(parents=True, exist_ok=True)

        idx_rows = []
        c_comp = Counter()
        s_db = s_write = s_feign = s_tx = s_throws = s_trunc = 0

        for r in routes:
            closure = build_route_closure(r, cg, xml_ns, feign_by_key)
            responses = enrich_exception_responses(r, closure)
            auth_level = classify_auth_level(r.get("crosscutting") or [])

            c_comp[closure["complexity"]] += 1
            overall_complexity[closure["complexity"]] += 1
            overall_auth[auth_level] += 1
            for d in closure["diagnostics"]:
                overall_diag_kinds[d["kind"]] += 1
            if closure["truncated"]:
                s_trunc += 1
            if closure["dbOps"]:
                s_db += 1
            if closure["tablesWritten"]:
                s_write += 1
            if closure["outboundFeign"]:
                s_feign += 1
            if closure["transactions"]:
                s_tx += 1
            if closure["businessThrows"]:
                s_throws += 1

            # 写出精简、规范化的单路由契约+行为闭包 JSON
            contract_doc = {
                "contractSchema": "xhy-contract/0.3",
                "routeId": r["routeId"],
                "routeSha256": r["routeSha256"],
                "service": {"module": r["service"], "applicationName": r["applicationName"], "port": r["port"]},
                "route": r["route"],
                "handler": {
                    "signature": r["handler"]["fullSignature"],
                    "classFqn": r["handler"]["classFqn"],
                    "methodName": r["handler"]["methodName"],
                    "declaredReturnType": r["handler"]["declaredReturnType"],
                    "file": r["handler"]["file"],
                    "startLine": r["handler"]["startLine"],
                    "endLine": r["handler"]["endLine"],
                    "nameLine": r["handler"]["nameLine"],
                    "tag": r["handler"]["tag"],
                    "summary": r["handler"]["summary"],
                    "doc": r["handler"]["doc"],
                },
                "authLevel": auth_level,
                "crosscutting": r["crosscutting"],
                "request": r["request"],
                "responses": responses,
                "responseSkeleton": r["responseSkeleton"],
                "feignCallers": r["feignCallers"],
                "behaviorClosure": closure,
            }
            (rdir / f"{r['routeId']}.json").write_text(json.dumps(contract_doc, ensure_ascii=False, indent=2), encoding="utf-8")

            idx_rows.append({
                "routeId": r["routeId"],
                "methods": r["route"]["methods"],
                "declaredPath": r["route"]["declaredPath"],
                "resolvedPath": r["route"]["resolvedPath"],
                "handler": f"{r['handler']['classFqn']}#{r['handler']['methodName']}",
                "file": f"{r['handler']['file']}#L{r['handler']['nameLine']}",
                "summary": r["handler"]["summary"],
                "authLevel": auth_level,
                "complexity": closure["complexity"],
                "truncated": closure["truncated"],
                "diagnosticCount": len(closure["diagnostics"]),
                "tablesRead": closure["tablesRead"],
                "tablesWritten": closure["tablesWritten"],
                "feignTargets": sorted({f"{f['targetApp']}:{f['path']}" for f in closure["outboundFeign"]}),
                "hasTx": bool(closure["transactions"]),
                "isFeignProvider": bool(r["feignCallers"]),
            })

        (svc_dir / "index.json").write_text(json.dumps({
            "service": svc,
            "routeCount": len(idx_rows),
            "truncatedCount": s_trunc,
            "complexityBreakdown": dict(c_comp),
            "routes": idx_rows,
        }, ensure_ascii=False, indent=2), encoding="utf-8")

        tot_routes += len(routes)
        tot_with_db += s_db
        tot_with_write += s_write
        tot_with_feign += s_feign
        tot_with_tx += s_tx
        tot_with_throws += s_throws
        tot_truncated += s_trunc

        svc_summaries.append({
            "service": svc,
            "routes": len(routes),
            "withDbOps": s_db,
            "withWrites": s_write,
            "withOutboundFeign": s_feign,
            "withTx": s_tx,
            "withThrows": s_throws,
            "truncated": s_trunc,
            "complexity": dict(c_comp),
        })
        print(f"[{svc}] routes={len(routes)} db={s_db} writes={s_write} feign={s_feign} tx={s_tx} throws={s_throws} truncated={s_trunc}")

    summary = {
        "totalRoutes": tot_routes,
        "withDbOps": tot_with_db,
        "withWrites": tot_with_write,
        "withOutboundFeign": tot_with_feign,
        "withTx": tot_with_tx,
        "withThrows": tot_with_throws,
        "truncatedRoutes": tot_truncated,
        "diagnosticCounts": dict(overall_diag_kinds),
        "complexityBreakdown": dict(overall_complexity),
        "authBreakdown": dict(overall_auth),
        "services": svc_summaries,
    }
    (OUT_DIR / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")

    lines = [
        "# 七微服务接口契约与行为闭包全量统计",
        "",
        f"- 覆盖路由总数：**{tot_routes}** 条（逐路由 JSON 存于 `out/contracts/<service>/routes/<routeId>.json`）",
        f"- 识别出数据库读写操作的路由：**{tot_with_db}** 条（其中含写库：**{tot_with_write}** 条）",
        f"- 识别出跨服务 Feign 调用的路由：**{tot_with_feign}** 条",
        f"- 识别出显式业务异常/校验抛出的路由：**{tot_with_throws}** 条",
        f"- 识别出事务/异步/数据源/缓存注解的路由：**{tot_with_tx}** 条",
        f"- 触发闭包/深度截断并已显式写入诊断的路由：**{tot_truncated}** 条（诊断分布：`{json.dumps(dict(overall_diag_kinds), ensure_ascii=False)}`）",
        "",
        "## 按服务分布",
        "",
        "| 服务 | 路由数 | 含 DB 读写 | 含写库 | 含 Feign 远调 | 含业务异常 | 含事务/缓存注解 | 截断待关注 |",
        "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ]
    for s in svc_summaries:
        lines.append(
            f"| {s['service']} | {s['routes']} | {s['withDbOps']} | {s['withWrites']} | {s['withOutboundFeign']} | {s['withThrows']} | {s['withTx']} | {s['truncated']} |"
        )
    lines += [
        f"| **合计** | **{tot_routes}** | **{tot_with_db}** | **{tot_with_write}** | **{tot_with_feign}** | **{tot_with_throws}** | **{tot_with_tx}** | **{tot_truncated}** |",
        "",
        "## 复杂度分层（用于模板直出 vs LLM 行为说明分流）",
        "",
        "| 层级 | 路由数 | 建议生成策略 |",
        "| --- | ---: | --- |",
        f"| `TRIVIAL` | {overall_complexity['TRIVIAL']} | 确定性模板直出 |",
        f"| `SIMPLE_CRUD` | {overall_complexity['SIMPLE_CRUD']} | 确定性模板直出（可选轻量润色） |",
        f"| `BRANCHED` | {overall_complexity['BRANCHED']} | 静态事实闭包 + 源码切片 → LLM 生成带证据行号的行为说明 |",
        f"| `COMPLEX` | {overall_complexity['COMPLEX']} | 静态事实闭包 + 源码切片 → LLM 生成带证据行号的行为说明 + 交叉核验 |",
    ]
    (OUT_DIR / "summary.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("Done! Summary written to", OUT_DIR / "summary.md")


if __name__ == "__main__":
    build_all()
