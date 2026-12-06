"""Publish and check public HTTP contracts from the route inventory and analysis output."""

import argparse
import hashlib
import json
import re
import tempfile
from collections import Counter
from pathlib import Path

from apply_rules import ant_match
from build_routes import build_wire_schema, classify_param, make_route_id, scalar_wire_schema
from contract_flow import prove_effects
from contract_validation import SourceFiles, relations, require
from offline_schema import offline_validator, read_json


BASE = Path(__file__).resolve().parents[1]
SCHEMA = BASE / "docs/07-http-contract.schema.json"
CONDITIONS = ("params", "headers", "consumes", "produces")
POLICIES = {
    "signature": "signature", "rateLimit": "rateLimit", "authorization": "permissions",
    "idempotent": "idempotency", "audit": "audit", "dataMasking": "desensitization",
}
SECURITY_KEYS = ("authentication", "allowlist", *POLICIES.values())
LOCATION = re.compile(r"(?P<file>[\w./-]+)#L(?P<start>\d+)(?:-L?(?P<end>\d+))?")
MODULE = re.compile(r"[\w-]+")
ROUTE_ID = re.compile(r"[0-9a-f]{64}")
BINARY = {"type": "string", "format": "binary"}


def unique(values):
    return list(dict.fromkeys(values))


def pointer(token):
    return token.replace("~", "~0").replace("/", "~1")


class Evidence:
    def __init__(self, source):
        self.source = source
        self.items = []
        self.index = {}

    def add(self, span):
        key = tuple(sorted(span.items()))
        if key not in self.index:
            self.source.snippet(span)
            self.index[key] = len(self.items)
            self.items.append(span)
        return self.index[key]

    def refs(self, file, start, end=None):
        return [self.add({"file": file, "startLine": start, "endLine": end if end is not None else start})]

    def location(self, value):
        match = LOCATION.fullmatch(value or "")
        if match:
            file, start, end = match.group("file", "start", "end")
            return file, int(start), int(end or start)
        return None

    def refs_at(self, value):
        location = self.location(value)
        return self.refs(*location) if location else []


def normalize_wire(schema, allowed, nested=False):
    """Project analyzer annotations and preserve known subtrees of a wire schema."""
    if not isinstance(schema, dict) or not schema:
        return ({"description": "值结构未解析"} if nested else None), True
    result = {}
    partial = False
    annotations = {"x-javaType", "x-jacksonRule", "x-observedMapKeys", "x-pattern", "x-expr", "contentEncoding"}
    for key, value in schema.items():
        if key not in allowed:
            partial |= key not in annotations
            continue
        if key in ("properties", "$defs"):
            result[key] = {}
            for name, node in value.items():
                result[key][name], missing = normalize_wire(node, allowed, nested=True)
                partial |= missing
        elif key in ("items", "not") or (key == "additionalProperties" and isinstance(value, dict)):
            result[key], missing = normalize_wire(value, allowed, nested=True)
            partial |= missing
        elif key in ("allOf", "anyOf", "oneOf"):
            nodes = [normalize_wire(node, allowed, nested=True) for node in value]
            # Replacing a choice with an unconstrained branch can change its meaning.
            if any(missing for _, missing in nodes):
                return ({"description": "组合值结构未解析"} if nested else None), True
            result[key] = [node for node, _ in nodes]
        elif key == "$ref" and not value.startswith("#/$defs/"):
            return ({"description": "值结构引用未解析"} if nested else None), True
        else:
            result[key] = value
    if schema.get("x-pattern"):
        result.pop("format", None)
        description = result.get("description", "")
        result["description"] = " ".join(filter(None, (description, "Java 格式 " + schema["x-pattern"])))
    if schema.get("contentEncoding") == "base64":
        result["format"] = "byte"
    if not result or set(result) <= {"description", "title", "examples", "default"}:
        partial = True
        if not nested:
            return None, partial
        result.setdefault("description", "值结构未解析")
    return result, partial


class RouteExport:
    def __init__(self, row, document, data):
        self.entry = row
        self.document = document
        self.data = data
        self.module = document["service"]["module"]
        self.handler = document["handler"]
        self.evidence = Evidence(data.source)
        self.route_refs = [self.evidence.add(row[key]) for key in ("classEvidence", "methodEvidence")]
        self.diagnostics = []
        self.hits = {hit["ruleId"]: hit for hit in document["crosscutting"]}
        self.method_refs = self.evidence.refs(self.handler["file"], self.handler["startLine"], self.handler["endLine"])

    def issue(self, code, path, reason, refs=None, severity="error"):
        self.diagnostics.append({"code": code, "pointer": path, "reason": reason,
                                 "evidence": refs or self.route_refs, "severity": severity})

    def route(self):
        bindings = {}
        for key, binding in self.entry["bindings"].items():
            span = binding.get("evidence")
            refs = [self.evidence.add(span)] if span else self.route_refs
            bindings[key] = {"value": binding["value"], "origin": binding["source"], "evidence": refs}
            if binding["value"] is None:
                self.issue("CONFIG_UNRESOLVED", "/route/bindings/" + pointer(key),
                           f"源码快照内没有可核实的 {key} 配置值。", refs)
        return {"methods": self.entry["methods"], "pathTemplate": self.entry["pathTemplate"],
                "conditions": self.entry["conditions"], "bindings": bindings,
                "resolvedPath": self.entry["localPath"], "evidence": self.route_refs}

    def rule_refs(self, name):
        rule = self.data.rules.get(name, {})
        refs = []
        locations = LOCATION.finditer(rule.get("registration") or "")
        values = [match[0] for match in locations] + rule.get("evidence", [])
        for value in values:
            location = self.evidence.location(value)
            if not location or location[0].split("/", 1)[0] not in (self.module, "xhy-common", "xhy-biz"):
                continue
            try:
                refs.extend(self.evidence.refs(*location))
            except (OSError, ValueError):
                # Other rules may cite a file or range unavailable in this snapshot.
                continue
        return unique(refs)

    def policy_rule(self, name, *, requirement=None, **extra):
        rule = self.data.rules[name]
        refs = self.rule_refs(name)
        if not refs:
            return None
        return {"source": rule["component"], "requirement": requirement or rule["effect"]["summary"],
                "guards": [], "evidence": refs, **extra}

    def security(self):
        rules = {key: [] for key in SECURITY_KEYS}
        states = dict.fromkeys(SECURITY_KEYS, "unknown")

        def add(key, state, rule):
            if rule is not None:
                rules[key].append(rule)
                if state == "applies" or states[key] in ("unknown", "not_applicable"):
                    states[key] = state

        local_path = self.entry["localPath"]
        if local_path is not None:
            if "auth.ignore-path" in self.hits:
                add("allowlist", "applies", self.policy_rule("auth.ignore-path", decision="matched"))
                add("authentication", "not_applicable", self.policy_rule("auth.ignore-path"))
            elif "auth.bearer-token" in self.hits:
                add("allowlist", "not_applicable", self.policy_rule(
                    "auth.ignore-path", requirement="声明路径未命中本地安全链忽略规则。", decision="unmatched"))
                conditional = {"auth.mina-anonymous", "auth.public-read-only"} & self.hits.keys()
                add("authentication", "conditional" if conditional else "applies", self.policy_rule("auth.bearer-token"))
                for name in sorted(conditional):
                    add("authentication", "conditional", self.policy_rule(name))

            rate = "ratelimit.global-ip-uri"
            excluding = self.data.rules.get(rate, {}).get("match", {}).get("pathAntExclude", ())
            exemptions = [pattern for pattern in excluding if ant_match(pattern, local_path)]
            if exemptions:
                add("rateLimit", "not_applicable", self.policy_rule(
                    rate, requirement=f"请求路径命中 {'、'.join(exemptions)}，限流过滤器在计数前放行。"))

        for name, hit in self.hits.items():
            kind = POLICIES.get(hit["kind"])
            if not kind or (kind == "audit" and not name.startswith("aop.")):
                continue
            if local_path is None and kind in ("signature", "rateLimit", "permissions"):
                continue
            state = "conditional" if kind in ("signature", "rateLimit") or self.data.rules.get(name, {}).get("runtimeConditions") else "applies"
            if name in self.data.rules:
                add(kind, state, self.policy_rule(name))
        for key, state in states.items():
            if state == "unknown":
                self.issue("POLICY_UNRESOLVED", "/security/" + key, "当前服务的适用范围或匹配条件缺少证据。")
        return {key: {"state": states[key], "rules": policies,
                      "evidence": unique(ref for rule in policies for ref in rule["evidence"]) or self.route_refs}
                for key, policies in rules.items()}

    def wire(self, schema, path, refs):
        value, partial = normalize_wire(schema, self.data.wire_fields)
        if partial:
            self.issue("WIRE_SCHEMA_PARTIAL", path, "当前类型事实仅支持已导出的值结构，部分字段或格式缺少证据。", refs)
        return value

    def request(self, parameters, raw_params, file, media_types, *, at="/request", fallback=None):
        inputs = {}
        for param in parameters:
            kind = param["in"]
            if kind == "framework":
                continue
            name = param["wireName"]
            location = {"multipart": "part", "modelAttribute": "unknown"}.get(kind, kind)
            refs = self.evidence.refs(file, param["line"]) if param.get("line") else fallback or self.method_refs
            required = param.get("clientRequired")
            item = {"in": location, "name": name, "javaType": param["javaType"] or None,
                    "clientRequired": required if type(required) is bool else None, "evidence": refs}
            input_key = f"{location}.{name}"
            suffix = 2
            while input_key in inputs:
                input_key = f"{location}.{name}#{suffix}"
                suffix += 1
            path = f"{at}/inputs/{pointer(input_key)}"
            if location == "context":
                item.update(clientRequired=False, wireSchema=None, source=param["contextKey"],
                            contextRequired=param.get("contextRequired") if type(param.get("contextRequired")) is bool else None)
                for rule in ("param.request-sh-id", "param.request-user", "param.login-info"):
                    matches = self.hits.get(rule, {}).get("details", {}).get("matchedParams", [])
                    if any(match["param"] == param["javaName"] for match in matches):
                        item["evidence"] = unique(item["evidence"] + self.rule_refs(rule))
                if item["contextRequired"] is None:
                    self.issue("CONTEXT_UNRESOLVED", path, "当前参数解析规则无法确认上下文的必填性。", refs)
            else:
                tref = raw_params.get(param["javaName"], {"erasure": param["erasure"], "qualified": param["javaType"]})
                binary = location == "part" and "MultipartFile" in param["javaType"]
                schema = BINARY if binary else scalar_wire_schema(
                    param["erasure"], anns=param["annotations"], nullable=location == "body" or required is not True,
                    for_response=False)
                if schema is None:
                    schema = build_wire_schema(tref, self.data.types, for_response=False, anns=param["annotations"])
                item["wireSchema"] = self.wire(schema, path + "/wireSchema", refs)
                if param.get("defaultValue") is not None:
                    item["default"] = param["defaultValue"]
                if location == "unknown" or required is None or param.get("frameworkExpanded"):
                    self.issue("REQUEST_BINDING_UNRESOLVED", path, "参数展开方式、绑定位置或必填性需要进一步核实。", refs)
            inputs[input_key] = item
        return {"mediaTypes": unique(value for value in media_types if value and not value.startswith("!")), "inputs": inputs}

    def responses(self):
        responses = []
        return_sites = {}
        for raw in self.document["responses"]:
            refs = []
            for line in raw.get("lines", []):
                refs.extend(self.evidence.refs(self.handler["file"], line))
            for branch in raw.get("sources", []):
                refs.extend(self.evidence.refs_at(branch.get("evidence")))
            if raw["trigger"] in ("exception", "binding"):
                refs.extend(self.rule_refs("exception.mvc-and-validation" if raw["trigger"] == "binding" else "exception.global-handler"))
            at = f"/responses/{len(responses)}"
            if not refs:
                self.issue("RESPONSE_EVIDENCE_PARTIAL", at, "响应形状来自类型或框架推导，缺少独立返回分支证据。",
                           self.method_refs)
                refs = self.method_refs
            kind = raw["bodyKind"]
            schema = None if kind == "empty" else self.wire(
                raw.get("bodySchema") or (BINARY if kind == "binary" else None), at + "/bodySchema", refs)
            headers = {}
            for name, shape in (raw.get("headers") or {}).items():
                value = self.wire(shape, at + "/headers/" + pointer(name), refs)
                if value is not None:
                    headers[name] = value
            response = {"trigger": raw["trigger"], "httpStatus": raw.get("httpStatus"), "businessCode": raw.get("businessCode"),
                        "mediaType": raw.get("mediaType"), "bodyKind": kind, "bodySchema": schema, "headers": headers,
                        "guards": [], "evidence": unique(refs)}
            if raw.get("description"):
                response["description"] = raw["description"]
            if response["httpStatus"] is None or (kind != "empty" and response["mediaType"] is None):
                self.issue("RESPONSE_TRANSPORT_UNRESOLVED", at, "HTTP 状态或媒体类型缺少确定的映射。", refs)
            if raw["trigger"] == "return":
                for line in raw.get("lines", []):
                    return_sites.setdefault(line, []).append(len(responses))
            responses.append(response)
        return responses, return_sites

    def behavior(self, responses, return_sites):
        closure = self.document["behaviorClosure"]
        effects, origins, branches = [], [], []

        def put(kind, target, operation, site, *, secondary=None, branch=None, response=None):
            location = self.evidence.location(site)
            if not location:
                self.issue("EFFECT_SOURCE_UNRESOLVED", "/behavior", "发现了缺少可定位调用点的行为。")
                return None
            refs = self.evidence.refs(*location) + self.evidence.refs_at(secondary)
            effect = {"kind": kind, "target": target, "operation": operation,
                      "execution": "unknown", "transaction": "unspecified", "evidence": unique(refs),
                      "guards": [], "mustFollow": [], "conditionalFollow": []}
            if response is not None:
                effect["responseRef"] = response
            origins.append(location[:2])
            branches.append(branch)
            effects.append(effect)
            return effect

        for item in closure["dbOps"]:
            kind = "delete" if item["sqlOp"] == "DELETE" else item["kind"]
            table = item["table"].strip("\u0060\"")
            put(kind if kind in ("read", "write", "delete") else "other", table,
                item.get("operation") or item.get("via") or item["sqlOp"], item["callSite"],
                secondary=item.get("xmlEvidence"), branch=item.get("branch"))
        if any(item.get("dynamicTags") for item in closure["dbOps"]):
            self.issue("DYNAMIC_SQL_PARTIAL", "/behavior", "Mapper 的动态条件需要结合实参继续核实。")
        if any(item["table"] == "<unknown>" for item in closure["dbOps"]):
            self.issue("TABLE_UNRESOLVED", "/behavior", "部分数据库操作缺少表绑定。")
        for item in closure["businessThrows"]:
            if item["via"] != "throw":
                continue
            target = item.get("exceptionType")
            if not target:
                self.issue("EXCEPTION_UNRESOLVED", "/behavior", "存在缺少类型绑定的异常抛出。")
                continue
            operation = item["snippet"]
            literal = re.fullmatch(r'new [\w.]+\(("([^"\\]|\\.)*")\)', operation)
            if literal:
                try:
                    operation = json.loads(literal[1])
                except ValueError:
                    pass
            matches = [index for index, reply in enumerate(responses)
                       if reply["trigger"] == "exception" and reply["businessCode"] == item["businessCode"]
                       and reply["httpStatus"] == item["httpStatus"]]
            put("throw", target, operation, item["evidence"], branch=item.get("branch"),
                response=matches[0] if len(matches) == 1 and item["businessCode"] is not None else None)
        for item in closure["eventsAndInfra"]:
            put("publish" if item["method"] == "publishEvent" else "other", item["owner"], item["snippet"],
                item["evidence"], branch=item.get("branch"))

        file = self.handler["file"]
        lines = self.data.source.lines(file)
        for line, indices in return_sites.items():
            statement = re.fullmatch(r"\s*return\s+(.+?)\s*;\s*", lines[line - 1])
            if statement and len(indices) == 1:
                put("return", statement[1], statement[1], f"{file}#L{line}", response=indices[0])

        outbound_inputs = []
        for item in closure["outboundFeign"]:
            effect = put("remote", item["targetApp"] or item["clientFqn"], item["snippet"] or item["clientMethod"],
                         item["callSite"], branch=item.get("branch"))
            if effect is not None:
                outbound_inputs.append((item, effect))
        anchors = prove_effects(self.document, self.data.graph, self.data.source, effects, origins, self.evidence.refs)

        for index, (effect, (file, line), branch) in enumerate(zip(effects, origins, branches)):
            if index not in anchors and (file, line, branch) in self.data.branches:
                local = re.fullmatch(r"L(\d+) (if|else) !?\((.*)\)", branch)
                if local:
                    at = int(local[1])
                    raw = self.data.source.lines(file)[at - 1]
                    guard = re.match(r"\s*(?:}\s*else\s+)?if\s*\((.+)\)\s*\{", raw)
                    if guard and re.sub(r"\s+", "", guard[1]) == re.sub(r"\s+", "", local[3]):
                        effect["guards"] = [{"expression": guard[1], "outcome": local[2] == "if",
                                             "evidence": self.evidence.refs(file, at)}]
        for index, response in enumerate(responses):
            candidates = [effect["guards"] for effect in effects if effect.get("responseRef") == index]
            if candidates:
                response["guards"] = [guard for guard in candidates[0] if all(guard in other for other in candidates[1:])]
        if not effects or len(anchors) != len(effects):
            self.issue("EFFECT_FLOW_PARTIAL", "/behavior", "部分执行条件、前驱或异步边界缺少可核实的调用路径。")
        if closure.get("transactions"):
            refs = unique(ref for item in closure["transactions"] for ref in self.evidence.refs_at(item.get("evidence")))
            self.issue("TRANSACTION_FLOW_PARTIAL", "/behavior", "已发现事务或基础设施注解，各操作的生效边界待核实。", refs)
        for diagnostic in closure.get("diagnostics", []):
            locations = [item.get("callSite") for item in diagnostic.get("samples", []) if isinstance(item, dict)]
            refs = unique(ref for loc in locations for ref in self.evidence.refs_at(loc))
            code = diagnostic["kind"]
            level = "info" if code == "SLICE_TRUNCATED" else "error"
            self.issue(code, "/behavior", diagnostic.get("reason") or "调用图存在未决目标。", refs, level)
        return effects, [self.outbound(item, effect, i) for i, (item, effect) in enumerate(outbound_inputs)]

    def outbound(self, item, effect, index):
        key = (item["clientFqn"], item["clientMethod"], item["path"], tuple(item["methods"]))
        edge = self.data.edges.get(key, {})
        refs = unique(effect["evidence"] + self.evidence.refs_at(edge.get("clientFile")))
        status = item["matchStatus"]
        short_ids = edge.get("candidates", []) if status == "AMBIGUOUS" else [item.get("providerRouteId")]
        candidates = unique(self.data.ids[ident] for ident in short_ids if ident in self.data.ids)
        match = "unresolved"
        if status == "EXTERNAL_URL" and edge.get("targetUrl"):
            match = "external"
        elif status == "MATCHED" and len(candidates) == 1:
            match = "matched"
        elif status == "AMBIGUOUS" and len(candidates) >= 2:
            match = "ambiguous"
        at = f"/outbound/{index}"
        if match in ("ambiguous", "unresolved"):
            self.issue("FEIGN_TARGET_UNRESOLVED", at + "/match", "客户端声明无法在当前路由快照中唯一匹配。", refs)
        methods = "ANY" if item["methods"] == ["ANY"] else item["methods"]
        client = self.data.entries.get(item["clientFqn"], {})
        method = next((m for m in client.get("methods", []) if m["signature"] == item["clientMethod"]), None)
        request = {"mediaTypes": [], "inputs": {}}
        if method:
            parameters = []
            for param in method["params"]:
                typed = classify_param(param, item["methods"], self.data.types)
                # Feign's explicit RequestParam is a client query parameter.
                if any(ann["name"] == "RequestParam" for ann in param.get("annotations", [])):
                    if typed["in"] == "queryOrForm":
                        typed["in"] = "query"
                elif typed.get("implicitBinding"):
                    typed.update({"in": "unknown", "clientRequired": None})
                parameters.append(typed)
            raw_params = {p["name"]: p["type"] for p in method["params"]}
            request = self.request(parameters, raw_params, client["file"], (), at=at + "/request", fallback=refs)
        else:
            self.issue("FEIGN_REQUEST_UNRESOLVED", at + "/request", "缺少客户端绑定参数的源码事实。", refs)
        self.issue("FEIGN_RESPONSE_UNRESOLVED", at + "/responses", "缺少可证的远端响应及错误分支。", refs)
        return {"target": edge.get("targetUrl") or item["targetApp"] or None, "methods": methods,
                "pathTemplate": item["path"], "match": match, "candidateRouteIds": candidates,
                "request": request, "responses": [], "guards": effect["guards"], "evidence": refs}

    def build(self):
        route = self.route()
        security = self.security()
        handler = self.handler
        method = self.data.methods.get((handler["classFqn"], handler["signature"].partition("#")[2]), {})
        raw = {p["name"]: p["type"] for p in method.get("params", [])}
        request = self.request(self.document["request"]["parameters"], raw, handler["file"],
                               route["conditions"]["consumes"])
        if "tenant.body-sh-id-rewrite" in self.hits:
            self.issue("REQUEST_OVERRIDE_PARTIAL", "/request", "已识别租户字段覆盖规则，各字段的生效条件待核实。",
                       self.rule_refs("tenant.body-sh-id-rewrite"))
        responses, return_sites = self.responses()
        behavior, outbound = self.behavior(responses, return_sites)
        if any(policy["state"] in ("applies", "conditional") for policy in security.values()):
            self.issue("POLICY_RESPONSES_PARTIAL", "/responses", "过滤链、拦截器和切面可能提前返回，各策略的响应覆盖待核实。")
        if not responses:
            self.issue("RESPONSE_UNRESOLVED", "/responses", "未能取得可验证的响应分支。")
        if not handler["declaredReturnType"]:
            self.issue("RETURN_TYPE_UNRESOLVED", "/handler/declaredReturnType", "返回类型缺少完整绑定。")
        status = "PARTIAL" if any(item["severity"] == "error" for item in self.diagnostics) else "RESOLVED"
        return {"contractVersion": self.data.version,
                "service": {"module": self.module, "applicationName": self.document["service"]["applicationName"]},
                "handler": {"signature": handler["signature"], "declaredReturnType": handler["declaredReturnType"] or None},
                "route": route, "request": request, "security": security, "responses": responses, "behavior": behavior,
                "outbound": outbound, "status": status, "diagnostics": self.diagnostics, "evidence": self.evidence.items}


class ExportInputs:
    def __init__(self, inventory, analysis, source, schema):
        self.analysis = analysis
        self.source = source
        self.version = schema["properties"]["contractVersion"]["const"]
        self.wire_fields = schema["$defs"]["wireSchema"]["properties"].keys()
        latest = read_json(inventory / "latest.json")
        self.source_snapshot = latest["snapshot"]
        require(ROUTE_ID.fullmatch(self.source_snapshot), "Invalid source inventory snapshot")
        folder = inventory / "snapshots" / self.source_snapshot
        manifest = read_json(folder / "manifest.json")
        require(manifest["snapshot"] == self.source_snapshot, "Inventory snapshot identity mismatch")
        self.services = {}
        self.ids = {}
        for module in sorted(manifest["services"]):
            require(MODULE.fullmatch(module), f"Invalid inventory service {module}")
            service = read_json(folder / "services" / f"{module}.json")
            routes = {}
            for row in service["routes"]:
                ident = row["routeId"]
                require(ROUTE_ID.fullmatch(ident), f"Invalid inventory route ID {ident}")
                methods = ["ANY"] if row["methods"] == "ANY" else row["methods"]
                short, full = make_route_id(module, methods, row["pathTemplate"],
                                            *(row["conditions"][key] for key in CONDITIONS))
                require(short not in self.ids, f"Conflicting declarations for {module} {row['pathTemplate']}")
                self.ids[short] = ident
                routes[short] = row, full
            self.services[module] = service["applicationName"], routes
        self.route_ids = frozenset(self.ids.values())
        require(len(self.route_ids) == len(self.ids), "Duplicate canonical inventory route ID")

    def load_analysis(self):
        base = self.analysis.parent
        self.rules = {rule["id"]: rule for rule in read_json(base / "rules-merged.json")}
        self.edges = {(edge["clientFqn"], edge["clientMethod"], edge["path"], tuple(edge["methods"])): edge
                      for edge in read_json(base / "routes/feign-edges.json")["edges"]}

    def load_service(self, module):
        base = self.analysis.parent
        facts = read_json(base / "facts" / f"{module}.json")
        self.entries = {entry["fqn"]: entry for entry in facts["entries"]}
        self.methods = {(entry["fqn"], method["signature"]): method for entry in facts["entries"]
                        for method in entry.get("methods", []) + entry.get("inheritedMappedMethods", [])}
        self.types = facts["types"]
        self.graph = read_json(base / "callgraph" / f"{module}.json")
        self.branches = {(cls["file"], fact["line"], fact["branch"])
                         for cls in self.graph["classes"].values() for method in cls["methods"].values()
                         for key in ("calls", "throws", "events") for fact in method.get(key, []) if "branch" in fact}

    def document(self, module, short, row, full, application_name):
        value = read_json(self.analysis / module / "routes" / f"{short}.json")
        require(value["contractSchema"] == "xhy-contract/0.3", f"{short}: unsupported analysis format")
        require(value["routeId"] == short and value["routeSha256"] == full, f"{short}: analyzed route ID mismatch")
        require(value["service"]["module"] == module and value["service"]["applicationName"] == application_name,
                f"{short}: service identity mismatch")
        route = value["route"]
        methods = "ANY" if route["methods"] == ["ANY"] else sorted(route["methods"])
        require(route["pathTemplate"] == row["pathTemplate"] and methods == row["methods"]
                and all(sorted(route[key]) == row["conditions"][key] for key in CONDITIONS),
                f"{short}: analysis and inventory mapping differ")
        handler = value["handler"]
        require(handler["file"] == row["methodEvidence"]["file"]
                and handler["signature"].partition("(")[0] == row["handlerDeclaration"].partition("(")[0]
                and handler["startLine"] <= row["methodEvidence"]["startLine"] <= handler["endLine"],
                f"{short}: analysis and inventory handler differ")
        return value


def json_bytes(data):
    return (json.dumps(data, ensure_ascii=False, indent=2, allow_nan=False) + "\n").encode("utf-8")


def checksum(data):
    return hashlib.sha256(data).hexdigest()


def validate(contract, shape, data, module, application_name, row):
    result = shape(contract)
    if not result.valid:
        errors = result.output("basic")["errors"]
        detail = "; ".join(f"{item['instanceLocation'] or '/'} {item['error']}" for item in errors[:10])
        raise ValueError(f"HTTP Schema: {detail}")
    relations(contract, data.source)
    require(contract["service"] == {"module": module, "applicationName": application_name}, "Exported service differs")
    route = contract["route"]
    require(all(route[key] == row[key] for key in ("methods", "pathTemplate", "conditions"))
            and route["resolvedPath"] == row["localPath"], "Exported mapping differs")
    candidates = {ident for item in contract["outbound"] for ident in item["candidateRouteIds"]}
    require(all(ident in data.route_ids for ident in candidates), "Unpublished Feign candidate route")


def stage_snapshot(stage, data, shape):
    data.load_analysis()
    services, statuses, diagnostics = {}, Counter(), Counter()
    for module, (app_name, routes) in data.services.items():
        data.load_service(module)
        analysis_index = read_json(data.analysis / module / "index.json")["routes"]
        require(len(analysis_index) == len(routes) and {row["routeId"] for row in analysis_index} == routes.keys(),
                f"{module}: analyzed route set differs from inventory")
        index = []
        folder = stage / module
        (folder / "routes").mkdir(parents=True)
        for short, (row, full) in routes.items():
            try:
                original = data.document(module, short, row, full, app_name)
                contract = RouteExport(row, original, data).build()
                validate(contract, shape, data, module, app_name, row)
            except (KeyError, OSError, TypeError, ValueError, IndexError) as exc:
                raise ValueError(f"{module} {row['methods']} {row['pathTemplate']} ({short}): {exc}") from exc
            ident = row["routeId"]
            path = f"routes/{ident}.json"
            payload = json_bytes(contract)
            (folder / path).write_bytes(payload)
            index.append({"routeId": ident, "methods": row["methods"], "pathTemplate": row["pathTemplate"],
                          "status": contract["status"], "file": path, "sha256": checksum(payload)})
            statuses[contract["status"]] += 1
            diagnostics.update(item["code"] for item in contract["diagnostics"])
        payload = json_bytes({"module": module, "applicationName": app_name, "routes": index})
        (folder / "index.json").write_bytes(payload)
        services[module] = {"applicationName": app_name, "routeCount": len(index), "index": f"{module}/index.json",
                            "sha256": checksum(payload)}
        print(f"{module}: {len(index)} contracts validated", flush=True)
    return {"contractVersion": data.version, "sourceInventorySnapshot": data.source_snapshot,
            "routeCount": sum(statuses.values()), "statusCounts": dict(statuses), "diagnosticCounts": dict(diagnostics),
            "services": services}


def verify_snapshot(folder, snapshot, data, shape=None):
    payload = (folder / "manifest.json").read_bytes()
    require(checksum(payload) == snapshot, "Export manifest digest mismatch")
    report = json.loads(payload)
    require(report["contractVersion"] == data.version and report["sourceInventorySnapshot"] == data.source_snapshot,
            "Export references a different schema version or inventory snapshot")
    require(report["services"].keys() == data.services.keys(), "Invalid export service coverage")
    statuses, diagnostics = Counter(), Counter()
    for module, (app_name, routes) in data.services.items():
        entry = report["services"][module]
        index_path = f"{module}/index.json"
        require(entry["index"] == index_path and entry["applicationName"] == app_name, f"{module}: invalid index identity")
        payload = (folder / index_path).read_bytes()
        require(checksum(payload) == entry["sha256"], f"{module}: index digest mismatch")
        index = json.loads(payload)
        require(index["module"] == module and index["applicationName"] == app_name, f"{module}: index identity mismatch")
        by_id = {row["routeId"]: row for row, _ in routes.values()}
        rows = index["routes"]
        require(len(rows) == len(by_id) == entry["routeCount"] and {row["routeId"] for row in rows} == by_id.keys(),
                f"{module}: invalid export route coverage")
        for row in rows:
            ident = row["routeId"]
            expected = by_id[ident]
            path = f"routes/{ident}.json"
            require(row["file"] == path and all(row[k] == expected[k] for k in ("methods", "pathTemplate")),
                    f"{module}/{ident}: route index differs")
            payload = (folder / module / path).read_bytes()
            require(checksum(payload) == row["sha256"], f"{module}/{ident}: route digest mismatch")
            if shape is not None:
                contract = json.loads(payload)
                validate(contract, shape, data, module, app_name, expected)
                require(contract["status"] == row["status"], f"{module}/{ident}: status differs")
                diagnostics.update(item["code"] for item in contract["diagnostics"])
            statuses[row["status"]] += 1
        if shape is not None:
            print(f"{module}: {len(rows)} published contracts verified", flush=True)
    require(report["routeCount"] == sum(statuses.values()) and report["statusCounts"] == dict(statuses),
            "Invalid export status totals")
    if shape is not None:
        require(report["diagnosticCounts"] == dict(diagnostics), "Invalid export diagnostic totals")
    return report


def publish(output, data, shape):
    output = output.resolve()
    snapshots = output / "snapshots"
    snapshots.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix=".http-export-", dir=output) as scratch:
        stage = Path(scratch) / "snapshot"
        report = stage_snapshot(stage, data, shape)
        payload = json_bytes(report)
        snapshot = checksum(payload)
        (stage / "manifest.json").write_bytes(payload)
        destination = snapshots / snapshot
        try:
            stage.rename(destination)
        except FileExistsError:
            # A repeated export or concurrent publisher can produce the same snapshot.
            verify_snapshot(destination, snapshot, data)
        pointer = Path(scratch) / "latest.json"
        pointer.write_bytes(json_bytes({"snapshot": snapshot, "manifest": f"snapshots/{snapshot}/manifest.json"}))
        pointer.replace(output / "latest.json")
    return report


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, default=BASE.parent / "xhy-5.11/xhy")
    parser.add_argument("--inventory", type=Path, default=BASE / "reports/route-inventory")
    parser.add_argument("--analysis", type=Path, default=BASE / "out/contracts")
    parser.add_argument("--output", type=Path, default=BASE / "out/http-contracts")
    parser.add_argument("--check", action="store_true", help="Verify the published snapshot without writing files")
    args = parser.parse_args()
    schema = read_json(SCHEMA)
    data = ExportInputs(args.inventory, args.analysis, SourceFiles(args.source), schema)
    with offline_validator() as compile_schema:
        shape = compile_schema(schema)
        if args.check:
            latest = read_json(args.output / "latest.json")
            snapshot = latest["snapshot"]
            require(ROUTE_ID.fullmatch(snapshot) and latest["manifest"] == f"snapshots/{snapshot}/manifest.json",
                    "Invalid export pointer")
            report = verify_snapshot(args.output / "snapshots" / snapshot, snapshot, data, shape)
        else:
            report = publish(args.output, data, shape)
    print(f"PASS: {report['routeCount']} public HTTP contracts, status {report['statusCounts']}", flush=True)


if __name__ == "__main__":
    main()
