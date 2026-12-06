"""组装七个微服务的路由清单、入参/出参线格式契约（含递归泛型与 Jackson 规则）、FeignClient 调用边和对账报告。

输入：out/facts/<service>.json（由 RouteFactExtractor route-facts/0.2 生成）
输出：
  out/routes/<service>/index.json
  out/routes/<service>/routes.json
  out/routes/feign-edges.json
  out/routes/reconciliation.json
  out/routes/reconciliation.md
"""
import hashlib
import json
import re
from collections import Counter, defaultdict
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
FACTS_DIR = BASE / "out" / "facts"
OUT_DIR = BASE / "out" / "routes"

SERVICES = [
    ("xhy-api", "xhy-api", 8090),
    ("xhy-super-admin", "xhy-super-admin", 8088),
    ("xhy-declare-service", "xhy-declare", 8093),
    ("xhy-info-service", "xhy-info-service", 8096),
    ("xhy-open-api", "xhy-open-api", 8092),
    ("xhy-resource-service", "xhy-resource", 8095),
    ("xhy-es", "xhy-es", 8094),
]
APP_TO_MODULE = {app: mod for mod, app, _ in SERVICES}
APP_TO_MODULE.update({mod: mod for mod, _, _ in SERVICES})

PLACEHOLDER_VALUES = {
    ("xhy-info-service", "application.prefix"): {
        "value": "infoApp",
        "source": "local",
        "evidence": "xhy-info-service/src/main/resources/bootstrap.properties#L2",
    },
    ("*", "minaCp.name"): {
        "value": "mina",
        "source": "external-nacos-inferred",
        "evidence": "xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java + xhy-gateway/src/main/resources/application.yml",
    },
}

MAPPING_TO_METHOD = {
    "GetMapping": ["GET"],
    "PostMapping": ["POST"],
    "PutMapping": ["PUT"],
    "DeleteMapping": ["DELETE"],
    "PatchMapping": ["PATCH"],
    "RequestMapping": None,
}

CONTEXT_PARAM_ANNS = {
    "RequestShId": "tenant.shId",
    "RequestUser": "auth.user",
    "LoginInfo": "auth.loginInfo",
    "DomainMapping": "pcWeb.domainShId",
}

FRAMEWORK_PARAM_TYPES = {
    "javax.servlet.http.HttpServletRequest",
    "javax.servlet.http.HttpServletResponse",
    "javax.servlet.http.HttpSession",
    "javax.servlet.ServletRequest",
    "javax.servlet.ServletResponse",
    "org.springframework.web.multipart.MultipartHttpServletRequest",
    "org.springframework.validation.BindingResult",
    "org.springframework.validation.Errors",
    "org.springframework.ui.Model",
    "org.springframework.ui.ModelMap",
    "org.springframework.web.servlet.ModelAndView",
    "org.springframework.web.context.request.WebRequest",
    "org.springframework.web.context.request.NativeWebRequest",
    "java.security.Principal",
    "org.springframework.security.core.Authentication",
    "org.springframework.http.HttpEntity",
    "java.io.InputStream",
    "java.io.OutputStream",
    "java.io.Reader",
    "java.io.Writer",
    "java.util.Locale",
}

MULTIPART_TYPES = {
    "org.springframework.web.multipart.MultipartFile",
    "[Lorg.springframework.web.multipart.MultipartFile;",
    "javax.servlet.http.Part",
}

PRIMITIVE_TYPES = {"int", "long", "boolean", "double", "float", "short", "byte", "char", "I", "J", "Z", "D", "F", "S", "B", "C"}

SIMPLE_TYPES = PRIMITIVE_TYPES | {
    "java.lang.String", "java.lang.Integer", "java.lang.Long", "java.lang.Boolean",
    "java.lang.Double", "java.lang.Float", "java.lang.Short", "java.lang.Byte",
    "java.lang.Character", "java.math.BigDecimal", "java.math.BigInteger",
    "java.util.Date", "java.time.LocalDate", "java.time.LocalDateTime", "java.time.LocalTime",
    "java.lang.Object", "java.lang.Number",
}

CONTAINER_ERASURES = {
    "java.util.List", "java.util.ArrayList", "java.util.LinkedList",
    "java.util.Set", "java.util.HashSet", "java.util.LinkedHashSet",
    "java.util.Collection", "java.lang.Iterable",
}

MAP_ERASURES = {
    "java.util.Map", "java.util.HashMap", "java.util.LinkedHashMap", "java.util.TreeMap",
    "com.alibaba.fastjson.JSONObject", "com.alibaba.fastjson2.JSONObject",
}

DEFAULT_NONE = "\n\t\t\n\t\t\n\ue000\ue001\ue002\n\t\t\t\t\n"

# ResponseUtil / ApiResult 常见工厂的确定性业务码表
KNOWN_FACTORIES = {
    ("ResponseUtil", "ok()"): (0, "成功", False),
    ("ResponseUtil", "ok(java.lang.Object)"): (0, "成功", True),
    ("ResponseUtil", "ok(java.lang.String,java.lang.Object)"): (0, None, True),
    ("ResponseUtil", "fail()"): (-1, "错误", False),
    ("ResponseUtil", "fail(int,java.lang.String)"): (None, None, False),
    ("ResponseUtil", "fail(int,java.lang.String,java.lang.Long)"): (None, None, False),
    ("ResponseUtil", "fail(int,java.lang.Object)"): (None, None, True),
    ("ResponseUtil", "functionLevelUp()"): (555, "功能升级改造中，敬请期待！", False),
    ("ResponseUtil", "unauthorized()"): (401, "登录过期！", False),
    ("ResponseUtil", "unauthorized(java.lang.String)"): (401, None, False),
    ("ResponseUtil", "unauthorized(java.lang.String,java.lang.Long)"): (401, None, False),
    ("ResponseUtil", "badArgument()"): (443, "参数不对", False),
    ("ResponseUtil", "badRequest()"): (423, "请求错误", False),
    ("ResponseUtil", "badArgumentValue()"): (445, "参数值不对", False),
    ("ResponseUtil", "badArgumentValue(long)"): (445, "参数值不对", False),
    ("ResponseUtil", "noResource()"): (426, "无访问权限！", False),
    ("ResponseUtil", "unlogin()"): (556, "请先登录！", False),
    ("ResponseUtil", "serious()"): (502, "系统内部错误", False),
    ("ResponseUtil", "unsupport()"): (533, "暂不支持！", False),
    ("ApiResult", "ok()"): (0, "成功", False),
    ("ApiResult", "ok(java.lang.Object)"): (0, "成功", True),
    ("ApiResult", "ok(java.lang.Integer,java.lang.String,java.lang.Object)"): (0, None, True),
    ("ApiResult", "fail()"): (-1, "错误", False),
    ("ApiResult", "fail(java.lang.Integer,java.lang.String)"): (None, None, False),
    ("ApiResult", "fail(java.lang.Integer,java.lang.String,java.lang.Object)"): (None, None, True),
    ("ApiResult", "checkFail()"): (102, "账号未审核通过", False),
    ("ApiResult", "unauthorized(java.lang.String)"): (401, None, False),
    ("ApiResult", "badArgument()"): (443, "参数不对", False),
    ("ApiResult", "badArgumentValue()"): (445, "参数值不对", False),
    ("ApiResult", "noResource()"): (426, "无访问权限！", False),
    ("ApiResult", "unLogin()"): (556, "请先登录！", False),
    ("ApiResult", "serious()"): (502, "系统内部错误", False),
    ("ApiResult", "unSupport()"): (533, "暂不支持！", False),
    ("ApiResult", "reLogin()"): (556, "未找到登录信息，请重新登录", False),
}


def as_list(v):
    if v is None:
        return []
    return v if isinstance(v, list) else [v]


def clean_str_list(v):
    out = []
    for x in as_list(v):
        if isinstance(x, str):
            out.append(x)
        elif isinstance(x, dict) and "enum" in x:
            out.append(x["enum"].split(".")[-1])
        else:
            out.append(str(x))
    return out


def combine_paths(cpath: str, mpath: str) -> str:
    c = (cpath or "").strip()
    m = (mpath or "").strip()
    if not c and not m:
        return "/"
    if not c:
        p = m
    elif not m:
        p = c
    else:
        p = c.rstrip("/") + "/" + m.lstrip("/")
    p = re.sub(r"/{2,}", "/", p)
    if not p.startswith("/"):
        p = "/" + p
    return p


def resolve_placeholders(service: str, path: str):
    used = []
    def repl(m):
        expr = m.group(1)
        if ":" in expr:
            key, default_val = expr.split(":", 1)
        else:
            key, default_val = expr, None
        info = PLACEHOLDER_VALUES.get((service, key)) or PLACEHOLDER_VALUES.get(("*", key))
        if info:
            used.append({"placeholder": m.group(0), "key": key, **info})
            return info["value"]
        if default_val is not None:
            used.append({"placeholder": m.group(0), "key": key, "value": default_val, "source": "inline-default"})
            return default_val
        used.append({"placeholder": m.group(0), "key": key, "value": None, "source": "unresolved"})
        return m.group(0)
    resolved = re.sub(r"\$\{([^}]+)\}", repl, path)
    resolved = re.sub(r"/{2,}", "/", resolved)
    return resolved, used


def make_route_id(module, methods, path_template, params, headers, consumes, produces):
    key = [
        module,
        sorted(set(methods)),
        path_template,
        sorted(set(params)),
        sorted(set(headers)),
        sorted(set(consumes)),
        sorted(set(produces)),
    ]
    raw = json.dumps(key, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    digest = hashlib.sha256(raw).hexdigest()
    return digest[:16], digest


def extract_mapping_attrs(ann):
    vals = ann.get("values") or {}
    paths = clean_str_list(vals.get("path") or vals.get("value"))
    if not paths:
        paths = [""]
    fixed = MAPPING_TO_METHOD.get(ann["name"])
    if fixed is not None:
        methods = list(fixed)
    else:
        methods = clean_str_list(vals.get("method"))
        if not methods:
            methods = ["ANY"]
    return {
        "paths": paths,
        "methods": sorted(set(methods)),
        "params": clean_str_list(vals.get("params")),
        "headers": clean_str_list(vals.get("headers")),
        "consumes": clean_str_list(vals.get("consumes")),
        "produces": clean_str_list(vals.get("produces")),
    }


def first_ann(anns, *names):
    for a in anns:
        if a["name"] in names:
            return a
    return None


def is_simple_or_array(erasure: str) -> bool:
    if not erasure:
        return True
    if erasure in SIMPLE_TYPES:
        return True
    if erasure.startswith("["):
        inner = erasure.lstrip("[")
        if inner.startswith("L") and inner.endswith(";"):
            inner = inner[1:-1]
        return inner in SIMPLE_TYPES
    return False


# ------------------------------------------------------------------ Jackson 线格式与递归泛型展开

def resolve_tref(tref: dict, type_env: dict) -> dict:
    """将泛型变量（如 T）代入当前调用点绑定的实际类型。"""
    if not isinstance(tref, dict):
        return {}
    if tref.get("typeVariable") and tref.get("erasure") in type_env:
        return type_env[tref["erasure"]]
    if "args" in tref:
        new_args = [resolve_tref(a, type_env) for a in tref["args"]]
        if new_args != tref["args"]:
            return {**tref, "args": new_args}
    return tref


def scalar_wire_schema(erasure: str, prop_name: str = None, anns: list = None, nullable: bool = True, for_response: bool = True):
    """按项目实际 Jackson 配置（LongToJsonConfig + CustomLongSerializer）映射标量线上 JSON Schema。"""
    anns = anns or []
    is_prim = erasure in PRIMITIVE_TYPES
    allow_null = nullable and not is_prim

    def wrap(base_type, extra=None):
        s = {"type": [base_type, "null"] if allow_null else base_type}
        if extra:
            s.update(extra)
        return s

    # CustomLongSerializer: total 字段保持数值，其他 Long/long 响应序列化为字符串
    if erasure in ("java.lang.Long", "long", "J"):
        if for_response:
            if prop_name == "total":
                return wrap("integer", {"x-javaType": erasure})
            return wrap("string", {"x-javaType": erasure, "x-jacksonRule": "CustomLongSerializer"})
        return wrap("integer", {"format": "int64"})

    if erasure in ("java.lang.Integer", "int", "I", "java.lang.Short", "short", "S", "java.lang.Byte", "byte", "B", "java.math.BigInteger"):
        return wrap("integer")
    if erasure in ("java.lang.Double", "double", "D", "java.lang.Float", "float", "F", "java.math.BigDecimal", "java.lang.Number"):
        return wrap("number")
    if erasure in ("java.lang.Boolean", "boolean", "Z"):
        return wrap("boolean")
    if erasure in ("java.lang.String", "java.lang.Character", "char", "C"):
        return wrap("string")
    if erasure in ("java.util.Date", "java.time.LocalDateTime", "java.sql.Timestamp"):
        jf = first_ann(anns, "JsonFormat")
        pat = (jf.get("values") or {}).get("pattern") if jf else "yyyy-MM-dd HH:mm:ss"
        return wrap("string", {"format": "date-time", "x-pattern": pat})
    if erasure == "java.time.LocalDate":
        jf = first_ann(anns, "JsonFormat")
        pat = (jf.get("values") or {}).get("pattern") if jf else "yyyy-MM-dd"
        return wrap("string", {"format": "date", "x-pattern": pat})
    if erasure == "java.time.LocalTime":
        return wrap("string", {"format": "time"})
    if erasure == "java.lang.Object":
        return {}
    return None


def getter_prop_name(method_name: str):
    if method_name.startswith("get") and len(method_name) > 3:
        p = method_name[3:]
    elif method_name.startswith("is") and len(method_name) > 2:
        p = method_name[2:]
    else:
        return None
    if len(p) >= 2 and p[0].isupper() and p[1].isupper():
        return p
    return p[0].lower() + p[1:]


def collect_object_props(erasure: str, targs: list, types_catalog: dict, for_response: bool):
    """沿继承链收集对象的 Jackson 有效属性（合并父类、字段、getter，应用 @JsonIgnore / @JsonProperty）。"""
    tinfo = types_catalog.get(erasure)
    if not tinfo:
        return {}

    tparams = tinfo.get("typeParameters") or []
    env = {}
    for idx, tp in enumerate(tparams):
        if idx < len(targs):
            env[tp] = targs[idx]

    props = {}
    # 1) 先收集父类属性（递归向上）
    sup = tinfo.get("superclass")
    if sup and sup.get("erasure") in types_catalog:
        sup_resolved = resolve_tref(sup, env)
        sup_props = collect_object_props(sup_resolved["erasure"], sup_resolved.get("args") or [], types_catalog, for_response)
        props.update(sup_props)

    ignored = set()
    renamed = {}
    getters_by_prop = {}
    for acc in tinfo.get("accessors", []):
        if acc.get("kind") != "getter":
            continue
        pname = getter_prop_name(acc["name"])
        if not pname:
            continue
        getters_by_prop[pname] = acc
        for a in acc.get("annotations", []):
            if a["name"] in ("JsonIgnore", "JSONField"):
                vals = a.get("values") or {}
                if a["name"] == "JsonIgnore" and vals.get("value", True) is not False:
                    ignored.add(pname)
                elif a["name"] == "JSONField" and vals.get("serialize") is False:
                    ignored.add(pname)
            if a["name"] == "JsonProperty" and (a.get("values") or {}).get("value"):
                renamed[pname] = a["values"]["value"]

    # 如果子类用 @JsonIgnore 覆盖了父类属性（如 XhyPage.@JsonIgnore getRecords），移除父类属性
    for ig in ignored:
        props.pop(ig, None)

    has_lombok_getter = any(a["name"] in ("Data", "Getter", "Value") for a in tinfo.get("annotations", []))
    is_binary = bool(tinfo.get("binary"))

    # 2) 本类字段
    field_names_seen = set()
    for f in tinfo.get("fields", []):
        fname = f["name"]
        field_names_seen.add(fname)
        fanns = f.get("annotations", [])
        if any(a["name"] == "JsonIgnore" and (a.get("values") or {}).get("value", True) is not False for a in fanns):
            ignored.add(fname)
            props.pop(fname, None)
            continue
        if fname in ignored:
            continue
        # 二进制父类只收有 public getter 或 public 字段的属性（避免 Jackson 忽略私有内部字段）
        if is_binary and fname not in getters_by_prop and "public" not in (f.get("modifiers") or ""):
            continue
        jp = first_ann(fanns, "JsonProperty", "JSONField")
        wname = ((jp.get("values") or {}).get("value") or (jp.get("values") or {}).get("name")) if jp else None
        wname = wname or renamed.get(fname) or fname
        ft = resolve_tref(f.get("type") or {}, env)
        props[wname] = {
            "javaName": fname,
            "typeRef": ft,
            "annotations": fanns,
            "doc": f.get("doc"),
            "initializer": f.get("initializer"),
            "line": f.get("line"),
        }

    # 3) 仅通过显式 getter 暴露的计算/别名属性（如 XhyPage.getList()、Page.getPages()）
    if for_response:
        for pname, acc in getters_by_prop.items():
            if pname in ignored:
                continue
            wname = renamed.get(pname) or pname
            if wname in props:
                # 若字段已存在但 getter 有更精确的返回类型（或无 Lombok），保留字段元数据即可
                continue
            # 排除 getClass 等非属性方法
            if pname in ("class", "declaringClass"):
                continue
            gt = resolve_tref(acc.get("type") or {}, env)
            props[wname] = {
                "javaName": pname,
                "typeRef": gt,
                "annotations": acc.get("annotations", []),
                "doc": None,
                "initializer": None,
                "line": acc.get("line"),
                "fromGetter": acc["name"],
            }
    return props


def build_wire_schema(tref: dict, types_catalog: dict, for_response: bool = True, depth: int = 0, seen=None, prop_name: str = None, anns: list = None):
    """将任意递归 Java 类型（含泛型实参）转换为 JSON Schema Draft 2020-12 兼容的线上格式。"""
    if seen is None:
        seen = frozenset()
    if not isinstance(tref, dict):
        return {}
    er = tref.get("erasure") or ""
    targs = tref.get("args") or []

    # 标量
    sc = scalar_wire_schema(er, prop_name=prop_name, anns=anns, nullable=True, for_response=for_response)
    if sc is not None:
        return sc

    # 数组
    if tref.get("isArray") or er.startswith("["):
        if er in ("[B", "byte[]"):
            return {"type": "string", "contentEncoding": "base64", "x-javaType": "byte[]"}
        elem = tref.get("elementType")
        if elem:
            return {"type": "array", "items": build_wire_schema(elem, types_catalog, for_response, depth + 1, seen)}
        return {"type": "array"}

    # 集合
    if er in CONTAINER_ERASURES:
        if targs:
            return {"type": "array", "items": build_wire_schema(targs[0], types_catalog, for_response, depth + 1, seen)}
        return {"type": "array"}

    # Map / JSONObject
    if er in MAP_ERASURES:
        return {"type": "object", "additionalProperties": True}

    # 项目/二进制类型
    tinfo = types_catalog.get(er)
    if not tinfo:
        return {"x-javaType": tref.get("qualified") or er}

    if tinfo.get("kind") == "enum":
        consts = [c["name"] for c in tinfo.get("constants", [])]
        s = {"type": ["string", "null"], "x-javaType": er}
        if consts:
            s["enum"] = consts + [None]
        return s

    if er in seen or depth >= 5:
        return {"type": ["object", "null"], "x-ref": er}

    next_seen = seen | {er}
    props = collect_object_props(er, targs, types_catalog, for_response=for_response)
    json_props = {}
    for wname, meta in props.items():
        ft = meta["typeRef"]
        # 如果字段有默认值初始化（如 reviewedCount = 0），则非空整数
        f_anns = meta.get("annotations") or []
        f_schema = build_wire_schema(ft, types_catalog, for_response, depth + 1, next_seen, prop_name=wname, anns=f_anns)
        if meta.get("initializer") is not None and isinstance(f_schema.get("type"), list) and "null" in f_schema["type"]:
            non_null = [t for t in f_schema["type"] if t != "null"]
            if len(non_null) == 1:
                f_schema = {**f_schema, "type": non_null[0]}
        if meta.get("doc"):
            f_schema = {**f_schema, "description": meta["doc"]}
        json_props[wname] = f_schema

    res = {
        "type": "object",
        "properties": json_props,
    }
    if not tinfo.get("binary"):
        res["x-javaType"] = tref.get("qualified") or er
    return res


def expand_type_fields(erasure: str, types_catalog: dict, depth=0, seen=None):
    """递归展开请求 DTO/Entity 字段（含父类字段、校验注解、Jackson 注解与注释）。"""
    if seen is None:
        seen = set()
    if not erasure or erasure not in types_catalog:
        return None
    tinfo = types_catalog[erasure]
    if tinfo.get("kind") == "enum":
        return {
            "kind": "enum",
            "type": erasure,
            "constants": [c["name"] for c in tinfo.get("constants", [])],
            "doc": tinfo.get("doc"),
        }
    if erasure in seen or depth > 4:
        return {"$ref": erasure}
    seen = seen | {erasure}

    fields_map = {}
    sup = tinfo.get("superclass")
    if sup and sup.get("erasure") in types_catalog:
        parent_schema = expand_type_fields(sup["erasure"], types_catalog, depth + 1, seen)
        if parent_schema and "fields" in parent_schema:
            for f in parent_schema["fields"]:
                fields_map[f["name"]] = f

    ignored = set()
    renamed = {}
    for acc in tinfo.get("accessors", []):
        if acc.get("kind") != "getter":
            continue
        prop = getter_prop_name(acc["name"])
        if not prop:
            continue
        for a in acc.get("annotations", []):
            if a["name"] == "JsonIgnore" and (a.get("values") or {}).get("value", True) is not False:
                ignored.add(prop)
            if a["name"] == "JsonProperty" and (a.get("values") or {}).get("value"):
                renamed[prop] = a["values"]["value"]

    for ig in ignored:
        fields_map.pop(ig, None)

    for f in tinfo.get("fields", []):
        fname = f["name"]
        fanns = f.get("annotations", [])
        if any(a["name"] == "JsonIgnore" and (a.get("values") or {}).get("value", True) is not False for a in fanns):
            ignored.add(fname)
            fields_map.pop(fname, None)
            continue
        if fname in ignored:
            continue
        jp = first_ann(fanns, "JsonProperty", "JSONField")
        wire_name = ((jp.get("values") or {}).get("value") or (jp.get("values") or {}).get("name")) if jp else None
        wire_name = wire_name or renamed.get(fname) or fname

        validations = []
        required = False
        for a in fanns:
            if a["name"] in ("NotNull", "NotBlank", "NotEmpty"):
                required = True
                validations.append({"rule": a["name"], **{k: v for k, v in (a.get("values") or {}).items() if k in ("message", "groups")}})
            elif a["name"] in ("Size", "Length", "Min", "Max", "DecimalMin", "DecimalMax", "Pattern", "Email", "Range", "Digits"):
                validations.append({"rule": a["name"], **(a.get("values") or {})})

        schema_ann = first_ann(fanns, "Schema", "ApiModelProperty")
        desc = None
        if schema_ann:
            sv = schema_ann.get("values") or {}
            desc = sv.get("description") or sv.get("value")
            if sv.get("required") is True:
                required = True
        if not desc:
            desc = f.get("doc")

        ft = f.get("type", {})
        fer = ft.get("erasure", "")
        entry = {
            "name": wire_name,
            "javaName": fname,
            "type": ft.get("qualified") or ft.get("raw"),
            "erasure": fer,
            "required": required,
            "doc": desc,
            "validations": validations,
            "line": f.get("line"),
        }
        if fer in types_catalog and depth < 4:
            entry["nested"] = expand_type_fields(fer, types_catalog, depth + 1, seen)
        elif fer in CONTAINER_ERASURES:
            args = ft.get("args") or []
            if args and args[0].get("erasure") in types_catalog and depth < 4:
                entry["itemType"] = expand_type_fields(args[0]["erasure"], types_catalog, depth + 1, seen)
        fields_map[wire_name] = entry

    return {
        "kind": "object",
        "type": erasure,
        "file": tinfo.get("file"),
        "doc": tinfo.get("doc"),
        "fields": list(fields_map.values()),
    }


def classify_param(p, methods, types_catalog):
    anns = p.get("annotations", [])
    ptype = p.get("type", {})
    erasure = ptype.get("erasure") or ""
    qualified = ptype.get("qualified") or ptype.get("raw") or ""
    is_write_capable = any(m in ("POST", "PUT", "PATCH", "ANY") for m in methods)

    sw_p = first_ann(anns, "Parameter", "ApiParam")
    sw_desc = None
    if sw_p:
        sv = sw_p.get("values") or {}
        sw_desc = sv.get("description") or sv.get("value")

    base = {
        "javaName": p["name"],
        "wireName": p["name"],
        "javaType": qualified,
        "erasure": erasure,
        "annotations": [{"name": a["name"], "fqn": a.get("fqn"), "values": a.get("values", {})} for a in anns],
        "doc": sw_desc,
        "line": p.get("line"),
    }

    for ann_name, ctx_key in CONTEXT_PARAM_ANNS.items():
        a = first_ann(anns, ann_name)
        if a:
            vals = a.get("values") or {}
            return {
                **base,
                "in": "context",
                "contextKey": ctx_key,
                "clientRequired": False,
                "contextRequired": vals.get("required", True),
            }

    if erasure == "org.springframework.data.domain.Pageable":
        return {
            **base,
            "in": "query",
            "wireName": "page,size,sort",
            "clientRequired": False,
            "frameworkExpanded": ["page", "size", "sort"],
        }

    if erasure in FRAMEWORK_PARAM_TYPES:
        return {**base, "in": "framework", "clientRequired": False}

    pv = first_ann(anns, "PathVariable")
    if pv:
        v = pv.get("values") or {}
        return {
            **base,
            "in": "path",
            "wireName": v.get("name") or v.get("value") or p["name"],
            "clientRequired": v.get("required", True),
        }

    rh = first_ann(anns, "RequestHeader")
    if rh:
        v = rh.get("values") or {}
        dv = v.get("defaultValue")
        has_dv = dv is not None and dv != DEFAULT_NONE
        return {
            **base,
            "in": "header",
            "wireName": v.get("name") or v.get("value") or p["name"],
            "clientRequired": False if has_dv else v.get("required", True),
            "defaultValue": dv if has_dv else None,
        }

    cv = first_ann(anns, "CookieValue")
    if cv:
        v = cv.get("values") or {}
        dv = v.get("defaultValue")
        has_dv = dv is not None and dv != DEFAULT_NONE
        return {
            **base,
            "in": "cookie",
            "wireName": v.get("name") or v.get("value") or p["name"],
            "clientRequired": False if has_dv else v.get("required", True),
            "defaultValue": dv if has_dv else None,
        }

    rb = first_ann(anns, "RequestBody")
    if rb:
        v = rb.get("values") or {}
        validated = first_ann(anns, "Validated", "Valid") is not None
        schema = None
        if erasure in types_catalog:
            schema = expand_type_fields(erasure, types_catalog)
        elif erasure in CONTAINER_ERASURES:
            targs = ptype.get("args") or []
            if targs and targs[0].get("erasure") in types_catalog:
                schema = {"kind": "array", "items": expand_type_fields(targs[0]["erasure"], types_catalog)}
        return {
            **base,
            "in": "body",
            "clientRequired": v.get("required", True),
            "validated": validated,
            "schema": schema,
        }

    rp_part = first_ann(anns, "RequestPart")
    if rp_part or erasure in MULTIPART_TYPES or "MultipartFile" in qualified:
        v = ((rp_part or first_ann(anns, "RequestParam") or {}).get("values")) or {}
        return {
            **base,
            "in": "multipart",
            "wireName": v.get("name") or v.get("value") or p["name"],
            "clientRequired": v.get("required", True if rp_part or first_ann(anns, "RequestParam") else False),
        }

    rp = first_ann(anns, "RequestParam")
    if rp:
        v = rp.get("values") or {}
        dv = v.get("defaultValue")
        has_dv = dv is not None and dv != DEFAULT_NONE
        return {
            **base,
            "in": "queryOrForm" if is_write_capable else "query",
            "wireName": v.get("name") or v.get("value") or p["name"],
            "clientRequired": False if has_dv else v.get("required", True),
            "defaultValue": dv if has_dv else None,
        }

    if is_simple_or_array(erasure) or erasure in CONTAINER_ERASURES or erasure in MAP_ERASURES:
        is_prim = erasure in PRIMITIVE_TYPES
        return {
            **base,
            "in": "queryOrForm" if is_write_capable else "query",
            "clientRequired": is_prim,
            "implicitBinding": True,
        }
    return {
        **base,
        "in": "modelAttribute",
        "clientRequired": False,
        "implicitBinding": True,
        "schema": expand_type_fields(erasure, types_catalog) if erasure in types_catalog else None,
    }


def extract_response_headers(m):
    headers = {}
    media_type = None
    for op in m.get("responseHeaderOps") or []:
        mn = op.get("method")
        args = op.get("args") or []
        if mn in ("setContentType", "contentType") and args:
            expr = args[0].get("expr") or ""
            m_pm = re.search(r'"([^"]+)"', expr)
            if m_pm:
                media_type = m_pm.group(1)
            elif "APPLICATION_OCTET_STREAM" in expr:
                media_type = "application/octet-stream"
            elif "TEXT_PLAIN" in expr:
                media_type = "text/plain"
            elif "APPLICATION_PDF" in expr:
                media_type = "application/pdf"
        elif mn in ("setContentDispositionFormData", "setContentDisposition"):
            headers["Content-Disposition"] = {"type": "string", "x-expr": ", ".join(a.get("expr", "") for a in args)}
        elif mn == "setContentLength":
            headers["Content-Length"] = {"type": "integer"}
        elif mn in ("setHeader", "addHeader") and len(args) >= 1:
            hn = args[0].get("literal") or args[0].get("expr")
            if hn:
                headers[str(hn)] = {"type": "string"}
    return media_type, headers


def build_envelope_schema(owner: str, sig: str, args: list, types_catalog: dict, map_keys: list):
    """为 ResponseUtil / ApiResult 的某一次返回调用构造准确 JSON bodySchema。"""
    errno, errmsg, has_data = KNOWN_FACTORIES.get((owner, sig), (None, None, len(args) > 0))
    data_tref = None

    if owner == "ResponseUtil":
        if sig == "ok(java.lang.Object)" and len(args) == 1:
            data_tref = args[0].get("type")
        elif sig == "ok(java.lang.String,java.lang.Object)" and len(args) == 2:
            errmsg = args[0].get("literal")
            data_tref = args[1].get("type")
        elif sig in ("fail(int,java.lang.String)", "fail(int,java.lang.String,java.lang.Long)") and len(args) >= 2:
            if isinstance(args[0].get("literal"), int):
                errno = args[0]["literal"]
            if isinstance(args[1].get("literal"), str):
                errmsg = args[1]["literal"]
        elif sig == "fail(int,java.lang.Object)" and len(args) == 2:
            if isinstance(args[0].get("literal"), int):
                errno = args[0]["literal"]
            data_tref = args[1].get("type")
            has_data = True
        elif sig.startswith("unauthorized(") and len(args) >= 1 and isinstance(args[0].get("literal"), str):
            errmsg = args[0]["literal"]
    elif owner == "ApiResult":
        if sig == "ok(java.lang.Object)" and len(args) == 1:
            data_tref = args[0].get("type")
        elif sig == "ok(java.lang.Integer,java.lang.String,java.lang.Object)" and len(args) == 3:
            if isinstance(args[0].get("literal"), int):
                errno = args[0]["literal"]
            if isinstance(args[1].get("literal"), str):
                errmsg = args[1]["literal"]
            data_tref = args[2].get("type")
        elif sig in ("fail(java.lang.Integer,java.lang.String)", "fail(java.lang.Integer,java.lang.String,java.lang.Object)") and len(args) >= 2:
            if isinstance(args[0].get("literal"), int):
                errno = args[0]["literal"]
            if isinstance(args[1].get("literal"), str):
                errmsg = args[1]["literal"]
            if len(args) == 3:
                data_tref = args[2].get("type")
                has_data = True

    props = {}
    req = []
    props["errno"] = {"const": errno} if errno is not None else {"type": "integer"}
    req.append("errno")

    if owner == "ResponseUtil" and sig == "fail(int,java.lang.Object)":
        # ResponseUtil.fail(int, Object) 不含 errmsg，只有 errno 和 data
        pass
    else:
        props["errmsg"] = {"const": errmsg} if errmsg is not None else {"type": "string"}
        req.append("errmsg")

    if has_data:
        if data_tref:
            ds = build_wire_schema(data_tref, types_catalog, for_response=True)
            if ds.get("type") == "object" and ds.get("additionalProperties") and map_keys:
                ds["x-observedMapKeys"] = map_keys
            props["data"] = ds
        else:
            props["data"] = {}
        req.append("data")
    elif owner == "ApiResult":
        # ApiResult 是 POJO，data 字段存在且为 null
        props["data"] = {"type": "null"}

    return errno, {
        "type": "object",
        "properties": props,
        "required": sorted(req),
        "additionalProperties": False,
    }


def build_responses(m, eff_produces, types_catalog):
    """从声明返回类型、方法体 return 语句、ResponseUtil/ApiResult 重载与 ResponseEntity/text/plain 构建响应分支列表。"""
    rt = m.get("returnType") or {}
    er = rt.get("erasure") or ""
    returns = m.get("returns") or []
    calls = m.get("calls") or []
    map_keys = m.get("mapPutKeys") or []
    writes_raw = any(
        (c.get("owner") in ("javax.servlet.http.HttpServletResponse", "javax.servlet.ServletResponse"))
        and c.get("name") in ("getOutputStream", "getWriter")
        for c in calls
    )
    hdr_media, hdrs = extract_response_headers(m)

    responses = []
    seen_keys = set()

    def add_resp(entry):
        sig_key = (
            entry.get("trigger"),
            entry.get("httpStatus"),
            entry.get("businessCode"),
            entry.get("bodyKind"),
            entry.get("mediaType"),
            json.dumps(entry.get("bodySchema"), sort_keys=True, ensure_ascii=False) if entry.get("bodySchema") is not None else None,
        )
        if sig_key in seen_keys:
            return
        seen_keys.add(sig_key)
        responses.append(entry)

    # 1) ResponseEntity（如 Excel/文件下载或 text/plain 回调）
    if er == "org.springframework.http.ResponseEntity" or any(r.get("isResponseEntity") for r in returns):
        body_tref = (rt.get("args") or [None])[0]
        if not body_tref:
            for r in returns:
                if r.get("entityBodyType"):
                    body_tref = r["entityBodyType"]
                    break
        body_er = (body_tref or {}).get("erasure") or ""
        is_binary = body_er in ("[B", "byte[]", "org.springframework.core.io.Resource", "org.springframework.core.io.InputStreamResource")
        is_text = body_er == "java.lang.String" or any("text/" in p for p in eff_produces) or (hdr_media or "").startswith("text/")
        media = hdr_media or (eff_produces[0] if eff_produces else ("application/octet-stream" if is_binary else ("text/plain" if is_text else "application/json")))
        body_kind = "binary" if is_binary else ("text" if is_text else "json")
        add_resp({
            "trigger": "return",
            "httpStatus": 200,
            "businessCode": None,
            "mediaType": media,
            "bodyKind": body_kind,
            "bodySchema": None if is_binary else ({"type": "string"} if is_text else build_wire_schema(body_tref or {}, types_catalog, for_response=True)),
            "headers": hdrs,
            "lines": [r["line"] for r in returns],
        })
        return responses, writes_raw

    # 2) String 返回值（含声明为 Object 但所有 return 分支实际均为 java.lang.String，如支付宝/微信纯文本回调）
    # Spring @RestController 按运行期返回值类型走 StringHttpMessageConverter 输出 text/plain，除非 produces 显式为 json
    produces_json = any("json" in p.lower() for p in eff_produces)
    all_string_returns = (
        er == "java.lang.Object"
        and bool(returns)
        and all(
            not r.get("wrapper")
            and not r.get("ternaryBranches")
            and (r.get("resolvedType") or {}).get("erasure") == "java.lang.String"
            for r in returns
        )
    )
    if (er == "java.lang.String" or all_string_returns) and not produces_json:
        lits = []
        for r in returns:
            for lv in r.get("literalValues") or []:
                if isinstance(lv, str) and lv not in lits:
                    lits.append(lv)
        schema = {"type": "string"}
        if lits:
            schema["enum"] = lits
        add_resp({
            "trigger": "return",
            "httpStatus": 200,
            "businessCode": None,
            "mediaType": eff_produces[0] if eff_produces else "text/plain",
            "bodyKind": "text",
            "bodySchema": schema,
            "headers": hdrs,
            "lines": [r["line"] for r in returns],
        })
        return responses, writes_raw

    # 3) void + 直接写 HttpServletResponse（兼容 JDT 二进制擦除名 "V"）
    if er in ("void", "V"):
        add_resp({
            "trigger": "return",
            "httpStatus": 200,
            "businessCode": None,
            "mediaType": hdr_media or ("application/octet-stream" if writes_raw else None),
            "bodyKind": "binary" if writes_raw else "empty",
            "bodySchema": None,
            "headers": hdrs,
            "lines": [m.get("nameLine")],
        })
        return responses, writes_raw

    # 4) 显式 ApiResult<T> 声明返回类型：优先用声明泛型精确展开，同时保留方法体中的 fail 分支
    if er == "com.shy.common.entity.ApiResult":
        schema = build_wire_schema(rt, types_catalog, for_response=True)
        # 补齐成功态 const
        props = schema.get("properties") or {}
        props["errno"] = {"const": 0}
        props["errmsg"] = {"const": "成功"}
        schema["properties"] = props
        add_resp({
            "trigger": "return",
            "httpStatus": 200,
            "businessCode": 0,
            "mediaType": "application/json",
            "bodyKind": "json",
            "bodySchema": schema,
            "headers": hdrs,
            "lines": [r["line"] for r in returns if (r.get("wrapper") or {}).get("method") == "ok"] or [m.get("nameLine")],
        })
        for r in returns:
            w = r.get("wrapper")
            if w and w.get("method") != "ok":
                code, bschema = build_envelope_schema(w["owner"], w["sig"], w.get("args") or [], types_catalog, map_keys)
                add_resp({
                    "trigger": "return",
                    "httpStatus": 200,
                    "businessCode": code,
                    "mediaType": "application/json",
                    "bodyKind": "json",
                    "bodySchema": bschema,
                    "headers": hdrs,
                    "lines": [r["line"]],
                })
        return responses, writes_raw

    # 5) 方法体内逐条 return（覆盖 ResponseUtil.ok/fail、ApiResult.ok/fail、三元分支等）
    handled_wrapper = False
    for r in returns:
        candidates = []
        if r.get("wrapper"):
            candidates.append((r["line"], r["wrapper"]))
        for br in r.get("ternaryBranches") or []:
            if br.get("wrapper"):
                candidates.append((r["line"], br["wrapper"]))
        for ln, w in candidates:
            handled_wrapper = True
            code, bschema = build_envelope_schema(w["owner"], w["sig"], w.get("args") or [], types_catalog, map_keys)
            add_resp({
                "trigger": "return",
                "httpStatus": 200,
                "businessCode": code,
                "mediaType": "application/json",
                "bodyKind": "json",
                "bodySchema": bschema,
                "headers": hdrs,
                "lines": [ln],
            })

    if handled_wrapper:
        return responses, writes_raw

    # 6) 其他直接返回（DTO / List<T> / Map / 原始类型 / Object 透传）
    schema = build_wire_schema(rt, types_catalog, for_response=True)
    if schema.get("type") == "object" and schema.get("additionalProperties") and map_keys:
        schema["x-observedMapKeys"] = map_keys
    add_resp({
        "trigger": "return",
        "httpStatus": 200,
        "businessCode": None,
        "mediaType": eff_produces[0] if eff_produces else "application/json",
        "bodyKind": "json",
        "bodySchema": schema,
        "headers": hdrs,
        "lines": [r["line"] for r in returns] or [m.get("nameLine")],
    })
    return responses, writes_raw


def summarize_response_hints(m, eff_produces, types_catalog):
    rt = m.get("returnType", {})
    calls = m.get("calls") or []
    resp_calls = []
    for c in calls:
        owner = c.get("owner") or ""
        if owner in ("com.shy.common.util.ResponseUtil", "com.shy.common.entity.ApiResult"):
            resp_calls.append({"owner": owner.split(".")[-1], "sig": c.get("sig"), "line": c.get("line")})
    responses, writes_raw = build_responses(m, eff_produces, types_catalog)
    return {
        "declaredReturnType": rt.get("qualified") or rt.get("raw"),
        "erasure": rt.get("erasure"),
        "status": rt.get("status"),
        "directWrapperCalls": resp_calls,
        "writesHttpServletResponse": writes_raw,
    }, responses


def normalize_for_feign(path: str) -> str:
    p = re.sub(r"\{[^}]+\}", "{*}", path)
    return p.rstrip("/") or "/"


def build_all():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    all_routes_by_module = {}
    all_feigns = {}
    reconciliation = {
        "services": [],
        "totals": {},
        "collisions": [],
        "anyMethodRoutes": [],
        "placeholderSummary": Counter(),
        "nonMvcProtocols": [
            {
                "protocol": "websocket",
                "service": "xhy-api",
                "endpoint": "/websocket/{shId}/{activityId}",
                "class": "com.shy.admin.dao.WebsocketDao",
                "evidence": "xhy-api/src/main/java/com/shy/admin/dao/WebsocketDao.java#L21",
                "note": "WebSocketConfig 中 ServerEndpointExporter 已注释，注册可达性待确认",
            }
        ],
    }

    tot_ctrl = tot_methods = tot_routes = tot_any = tot_ph = 0

    for mod, app_name, port in SERVICES:
        data = json.loads((FACTS_DIR / f"{mod}.json").read_text(encoding="utf-8"))
        types_catalog = data.get("types", {})
        ctrls = [e for e in data["entries"] if e["kind"] == "controller"]
        for e in data["entries"]:
            if e["kind"] == "feign" and e["fqn"] not in all_feigns:
                all_feigns[e["fqn"]] = e

        routes = []
        seen_declared = defaultdict(list)
        seen_resolved = defaultdict(list)
        svc_methods = svc_any = svc_ph = 0

        for c in ctrls:
            c_mappings = [a for a in c["annotations"] if a["name"] in MAPPING_TO_METHOD]
            c_attrs = [extract_mapping_attrs(a) for a in c_mappings] if c_mappings else [
                {"paths": [""], "methods": [], "params": [], "headers": [], "consumes": [], "produces": []}
            ]
            sw_tag = first_ann(c["annotations"], "Tag", "Api")
            tag_name = None
            if sw_tag:
                tv = sw_tag.get("values") or {}
                tag_name = tv.get("name") or (tv.get("tags")[0] if isinstance(tv.get("tags"), list) and tv.get("tags") else None) or tv.get("value")

            for m in c["methods"]:
                m_mappings = [a for a in m["annotations"] if a["name"] in MAPPING_TO_METHOD]
                if not m_mappings:
                    continue
                svc_methods += 1
                sw_op = first_ann(m["annotations"], "Operation", "ApiOperation")
                op_summary = None
                if sw_op:
                    ov = sw_op.get("values") or {}
                    op_summary = ov.get("summary") or ov.get("value")

                for mm in m_mappings:
                    ma = extract_mapping_attrs(mm)
                    if ma["methods"] == ["ANY"]:
                        svc_any += 1
                    for ca in c_attrs:
                        eff_methods = ma["methods"]
                        if eff_methods == ["ANY"] and ca["methods"] and ca["methods"] != ["ANY"]:
                            eff_methods = ca["methods"]
                        eff_params = sorted(set(ca["params"] + ma["params"]))
                        eff_headers = sorted(set(ca["headers"] + ma["headers"]))
                        eff_consumes = sorted(set(ca["consumes"] + ma["consumes"]))
                        eff_produces = sorted(set(ca["produces"] + ma["produces"]))
                        for cp in ca["paths"]:
                            for mp in ma["paths"]:
                                decl_path = combine_paths(cp, mp)
                                res_path, phs = resolve_placeholders(mod, decl_path)
                                if phs:
                                    svc_ph += 1
                                    for ph in phs:
                                        reconciliation["placeholderSummary"][f"{mod}:{ph['placeholder']}->{ph['value']}({ph['source']})"] += 1
                                rid, full_sha = make_route_id(mod, eff_methods, decl_path, eff_params, eff_headers, eff_consumes, eff_produces)
                                classified_params = [classify_param(p, eff_methods, types_catalog) for p in m["params"]]
                                resp_skel, responses = summarize_response_hints(m, eff_produces, types_catalog)

                                rec = {
                                    "routeId": rid,
                                    "routeSha256": full_sha,
                                    "service": mod,
                                    "applicationName": app_name,
                                    "port": port,
                                    "route": {
                                        "methods": eff_methods,
                                        "declaredPath": decl_path,
                                        "pathTemplate": decl_path,
                                        "resolvedPath": res_path,
                                        "placeholders": phs,
                                        "params": eff_params,
                                        "headers": eff_headers,
                                        "consumes": eff_consumes,
                                        "produces": eff_produces,
                                    },
                                    "handler": {
                                        "classFqn": c["fqn"],
                                        "package": c["fqn"].rsplit(".", 1)[0] if "." in c["fqn"] else "",
                                        "methodName": m["name"],
                                        "signature": m["signature"],
                                        "fullSignature": f"{c['fqn']}#{m['signature']}",
                                        "declaredReturnType": resp_skel["declaredReturnType"],
                                        "file": c["file"],
                                        "startLine": m["line"],
                                        "endLine": m["endLine"],
                                        "nameLine": m["nameLine"],
                                        "tag": tag_name,
                                        "summary": op_summary,
                                        "doc": m.get("doc"),
                                        "classAnnotations": [{"name": a["name"], "fqn": a.get("fqn"), "values": a.get("values", {})} for a in c["annotations"]],
                                        "methodAnnotations": [{"name": a["name"], "fqn": a.get("fqn"), "values": a.get("values", {})} for a in m["annotations"]],
                                    },
                                    "request": {
                                        "parameters": classified_params,
                                    },
                                    "responseSkeleton": resp_skel,
                                    "responses": responses,
                                    "crosscutting": [],
                                    "feignCallers": [],
                                }
                                routes.append(rec)
                                dk = (tuple(eff_methods), decl_path, tuple(eff_params), tuple(eff_headers))
                                rk = (tuple(eff_methods), res_path, tuple(eff_params), tuple(eff_headers))
                                seen_declared[dk].append(rec)
                                seen_resolved[rk].append(rec)
                                if eff_methods == ["ANY"]:
                                    reconciliation["anyMethodRoutes"].append({
                                        "service": mod, "routeId": rid, "path": decl_path,
                                        "handler": f"{c['fqn']}#{m['name']}", "file": f"{c['file']}#L{m['nameLine']}",
                                    })

        svc_collisions = 0
        for rk, group in seen_resolved.items():
            if len(group) > 1:
                svc_collisions += 1
                reconciliation["collisions"].append({
                    "service": mod,
                    "methods": list(rk[0]),
                    "resolvedPath": rk[1],
                    "candidates": [
                        {"routeId": r["routeId"], "declaredPath": r["route"]["declaredPath"],
                         "handler": r["handler"]["fullSignature"],
                         "file": f"{r['handler']['file']}#L{r['handler']['nameLine']}"}
                        for r in group
                    ],
                })

        all_routes_by_module[mod] = routes
        tot_ctrl += len(ctrls)
        tot_methods += svc_methods
        tot_routes += len(routes)
        tot_any += svc_any
        tot_ph += svc_ph

        reconciliation["services"].append({
            "module": mod,
            "applicationName": app_name,
            "port": port,
            "controllers": len(ctrls),
            "mappedMethods": svc_methods,
            "routeEntries": len(routes),
            "anyMethodRoutes": svc_any,
            "placeholderRoutes": svc_ph,
            "collisions": svc_collisions,
            "unlocatedTypes": len(data.get("unlocatedTypes", [])),
            "diagnostics": len(data.get("diagnostics", [])),
        })

    # 匹配 FeignClient 到服务端路由
    route_lookup = defaultdict(list)
    for mod, routes in all_routes_by_module.items():
        for r in routes:
            np = normalize_for_feign(r["route"]["resolvedPath"])
            route_lookup[(mod, np)].append(r)

    feign_edges = []
    feign_stats = Counter()
    for fqn, fc in sorted(all_feigns.items()):
        fa = first_ann(fc["annotations"], "FeignClient")
        fv = (fa or {}).get("values") or {}
        target_app = fv.get("value") or fv.get("name") or ""
        target_url = fv.get("url")
        base_path = fv.get("path") or ""
        target_mod = APP_TO_MODULE.get(target_app)

        for m in fc["methods"]:
            mms = [a for a in m["annotations"] if a["name"] in MAPPING_TO_METHOD]
            if not mms:
                continue
            for mm in mms:
                ma = extract_mapping_attrs(mm)
                for mp in ma["paths"]:
                    full_path = combine_paths(base_path, mp)
                    norm_path = normalize_for_feign(full_path)
                    edge = {
                        "clientFqn": fqn,
                        "clientMethod": m["signature"],
                        "clientFile": f"{fc['file']}#L{m['nameLine']}",
                        "targetApp": target_app,
                        "targetModule": target_mod,
                        "targetUrl": target_url,
                        "methods": ma["methods"],
                        "path": full_path,
                    }
                    if target_url:
                        edge["matchStatus"] = "EXTERNAL_URL"
                        feign_stats["EXTERNAL_URL"] += 1
                    elif not target_mod:
                        edge["matchStatus"] = "UNKNOWN_SERVICE"
                        feign_stats["UNKNOWN_SERVICE"] += 1
                    else:
                        cands = route_lookup.get((target_mod, norm_path), [])
                        matched = [
                            r for r in cands
                            if r["route"]["methods"] == ["ANY"]
                            or ma["methods"] == ["ANY"]
                            or bool(set(r["route"]["methods"]) & set(ma["methods"]))
                        ]
                        if len(matched) == 1:
                            edge["matchStatus"] = "MATCHED"
                            edge["providerRouteId"] = matched[0]["routeId"]
                            edge["providerHandler"] = matched[0]["handler"]["fullSignature"]
                            edge["providerFile"] = f"{matched[0]['handler']['file']}#L{matched[0]['handler']['nameLine']}"
                            matched[0]["feignCallers"].append({
                                "clientFqn": fqn,
                                "clientMethod": m["signature"],
                                "clientFile": edge["clientFile"],
                            })
                            feign_stats["MATCHED"] += 1
                        elif len(matched) > 1:
                            edge["matchStatus"] = "AMBIGUOUS"
                            edge["candidates"] = [r["routeId"] for r in matched]
                            feign_stats["AMBIGUOUS"] += 1
                        else:
                            edge["matchStatus"] = "UNMATCHED"
                            feign_stats["UNMATCHED"] += 1
                    feign_edges.append(edge)

    for mod, app_name, port in SERVICES:
        routes = all_routes_by_module[mod]
        sdir = OUT_DIR / mod
        sdir.mkdir(parents=True, exist_ok=True)
        index = {
            "service": mod,
            "applicationName": app_name,
            "port": port,
            "routeCount": len(routes),
            "routes": [
                {
                    "routeId": r["routeId"],
                    "methods": r["route"]["methods"],
                    "declaredPath": r["route"]["declaredPath"],
                    "resolvedPath": r["route"]["resolvedPath"],
                    "handler": f"{r['handler']['classFqn']}#{r['handler']['methodName']}",
                    "file": f"{r['handler']['file']}#L{r['handler']['nameLine']}",
                    "summary": r["handler"]["summary"],
                    "isFeignProvider": bool(r["feignCallers"]),
                }
                for r in routes
            ],
        }
        (sdir / "index.json").write_text(json.dumps(index, ensure_ascii=False, indent=2), encoding="utf-8")
        (sdir / "routes.json").write_text(json.dumps(routes, ensure_ascii=False, indent=2), encoding="utf-8")

    (OUT_DIR / "feign-edges.json").write_text(
        json.dumps({"clientCount": len(all_feigns), "edgeCount": len(feign_edges), "stats": dict(feign_stats), "edges": feign_edges}, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )

    reconciliation["totals"] = {
        "controllers": tot_ctrl,
        "mappedMethods": tot_methods,
        "routeEntries": tot_routes,
        "anyMethodRoutes": tot_any,
        "placeholderRoutes": tot_ph,
        "collisions": len(reconciliation["collisions"]),
        "feignClients": len(all_feigns),
        "feignMethods": len(feign_edges),
        "feignMatchStats": dict(feign_stats),
    }
    reconciliation["placeholderSummary"] = dict(reconciliation["placeholderSummary"])
    (OUT_DIR / "reconciliation.json").write_text(json.dumps(reconciliation, ensure_ascii=False, indent=2), encoding="utf-8")

    lines = [
        "# 七微服务路由清单对账报告",
        "",
        "| 源码模块 | 本地服务名 | 端口 | Controller | 映射方法 | 路由条目 | ANY 动词 | 含占位符 | 路由冲突 |",
        "| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ]
    for s in reconciliation["services"]:
        lines.append(
            f"| {s['module']} | {s['applicationName']} | {s['port']} | {s['controllers']} | {s['mappedMethods']} | "
            f"{s['routeEntries']} | {s['anyMethodRoutes']} | {s['placeholderRoutes']} | {s['collisions']} |"
        )
    t = reconciliation["totals"]
    lines.append(
        f"| **合计** | | | **{t['controllers']}** | **{t['mappedMethods']}** | **{t['routeEntries']}** | "
        f"**{t['anyMethodRoutes']}** | **{t['placeholderRoutes']}** | **{t['collisions']}** |"
    )
    lines += ["", "## 占位符解析明细", ""]
    for k, v in sorted(reconciliation["placeholderSummary"].items()):
        lines.append(f"- `{k}`：{v} 条")
    lines += [
        "", "## FeignClient 调用边匹配", "",
        f"- FeignClient 接口数：{t['feignClients']}，声明方法数：{t['feignMethods']}",
        f"- 匹配统计：`{json.dumps(t['feignMatchStats'], ensure_ascii=False)}`",
    ]
    unmatched = [e for e in feign_edges if e["matchStatus"] not in ("MATCHED", "EXTERNAL_URL")]
    if unmatched:
        lines.append("")
        lines.append("### 未唯一匹配的 Feign 方法")
        for u in unmatched:
            lines.append(f"- [{u['matchStatus']}] `{u['clientFqn'].split('.')[-1]}.{u['clientMethod']}` -> `{u['targetApp']}` `{','.join(u['methods'])} {u['path']}` (`{u['clientFile']}`)")
    (OUT_DIR / "reconciliation.md").write_text("\n".join(lines) + "\n", encoding="utf-8")

    print("Reconciliation totals:", json.dumps(t, ensure_ascii=False))
    print("Unmatched/ambiguous Feign:", len(unmatched))


if __name__ == "__main__":
    build_all()
