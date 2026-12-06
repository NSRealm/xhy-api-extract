import json
from pathlib import Path

BASE = Path(__file__).resolve().parents[1] if "__file__" in globals() else Path.cwd()
if (BASE / "contract-analyzer").is_dir():
    BASE /= "contract-analyzer"
REPO = BASE.parent / "xhy-5.11" / "xhy"
MANIFEST = BASE / "benchmark" / "golden-100" / "manifest.json"
GT_DIR = BASE / "benchmark" / "golden-100" / "ground-truth"
GT_DIR.mkdir(parents=True, exist_ok=True)

ITEM_SCHEMA = {
    "type": "object",
    "required": ["goldenId", "route", "inputs", "responses", "effects", "evidenceSpans", "notes"],
    "properties": {
        "goldenId": {"type": "string"},
        "route": {
            "type": "object",
            "required": ["methods", "declaredPath", "hasPlaceholder"],
            "properties": {
                "methods": {"type": "array", "items": {"type": "string"}},
                "declaredPath": {"type": "string"},
                "hasPlaceholder": {"type": "boolean"},
            },
        },
        "inputs": {
            "type": "array",
            "items": {
                "type": "object",
                "required": ["wireName", "in", "clientRequired"],
                "properties": {
                    "wireName": {"type": "string"},
                    "in": {
                        "type": "string",
                        "enum": ["path", "query", "queryOrForm", "header", "cookie", "multipart", "body", "context", "modelAttribute"],
                    },
                    "clientRequired": {"type": "boolean"},
                    "defaultValue": {"type": ["string", "null"]},
                },
            },
        },
        "responses": {
            "type": "object",
            "required": ["primaryBodyKind", "expectedBusinessCodes", "successHasData"],
            "properties": {
                "primaryBodyKind": {"type": "string", "enum": ["json", "binary", "text", "empty"]},
                "expectedBusinessCodes": {"type": "array", "items": {"type": "integer"}},
                "successHasData": {"type": "string", "enum": ["yes", "no", "unknown"]},
            },
        },
        "effects": {
            "type": "object",
            "required": ["tablesRead", "tablesWritten", "outboundFeign", "hasTransaction", "hasBizThrow", "keyAnnotations"],
            "properties": {
                "tablesRead": {"type": "array", "items": {"type": "string"}},
                "tablesWritten": {"type": "array", "items": {"type": "string"}},
                "outboundFeign": {"type": "array", "items": {"type": "string"}},
                "hasTransaction": {"type": "boolean"},
                "hasBizThrow": {"type": "boolean"},
                "keyAnnotations": {"type": "array", "items": {"type": "string"}},
            },
        },
        "evidenceSpans": {
            "type": "array",
            "minItems": 1,
            "items": {
                "type": "object",
                "required": ["role", "file", "line"],
                "properties": {
                    "role": {"type": "string", "enum": ["controller", "read", "write", "feign", "throw", "tx"]},
                    "file": {"type": "string"},
                    "line": {"type": "integer"},
                },
            },
        },
        "notes": {"type": "string"},
    },
}

BATCH_SCHEMA = {
    "type": "object",
    "required": ["annotations"],
    "properties": {
        "annotations": {
            "type": "array",
            "minItems": 1,
            "items": ITEM_SCHEMA,
        }
    },
}

PROMPT_PREFIX = f"""你是独立的代码审计与基准标注专家。你的任务是**只阅读原始 Java 与 MyBatis XML 源码（根目录：{REPO}）**，为下面给出的 Spring Boot HTTP 接口制作独立的黄金基准标注（Ground Truth）。

严格隔离规则（必须遵守）：
- **禁止**读取 `{BASE / "out"}`、`{BASE / "reports"}`、`{BASE / "benchmark"}` 下的任何文件！你必须独立追踪 `{REPO}` 下的 Controller、Service/ServiceImpl、DAO/Mapper、Entity（`@TableName`/`@Table`）和 `*Mapper.xml` 来确认事实。
- 可以并发 read_file 提高效率，但每个接口都要实实在在读过 Controller 方法及核心下游 Service/DAO 源码再标注，不可猜测。

标注口径规范：
1. `route`:
   - `methods`: 合并类与方法映射，如 `["GET"]`、`["POST"]`；未限定 HTTP 动词的 `@RequestMapping` 写 `["ANY"]`。
   - `declaredPath`: 类路径与方法路径合并后的规范化声明模板（以 `/` 开头、无多余双斜杠、**保留 `${{...}}` 占位符原文**）；若控制器方法有多个路径别名，以 `targetHint.declaredPath` 指定的那个为准。
   - `hasPlaceholder`: `declaredPath` 是否包含 `${{...}}`。
2. `inputs`: 列出方法上除纯 Servlet/Spring 框架对象（`HttpServletRequest`/`HttpServletResponse`/`BindingResult`/`Model` 等）之外的全部参数：
   - `@RequestShId` / `@RequestUser` / `@LoginInfo` / `@DomainMapping` -> `in="context"`, `clientRequired=false`, `wireName` 为 Java 参数名。
   - `Pageable` -> `in="query"`, `wireName="page,size,sort"`, `clientRequired=false`。
   - `@PathVariable` -> `in="path"`, `wireName` 取注解 `name/value` 或参数名, `clientRequired` 取注解 `required`（默认 true）。
   - `@RequestHeader` -> `in="header"`；`@CookieValue` -> `in="cookie"`。
   - `@RequestPart` 或 `MultipartFile` -> `in="multipart"`，`clientRequired` 默认 true（若无注解且未标 required 则 false）。
   - `@RequestBody` -> `in="body"`, `wireName` 取 Java 参数名, `clientRequired` 取注解 `required`（默认 true）。
   - `@RequestParam` -> GET/DELETE 为 `"query"`，POST/PUT/PATCH/ANY 为 `"queryOrForm"`；`wireName` 取注解 `name/value` 或参数名；有 `defaultValue` 时 `clientRequired=false` 并填 `defaultValue`，否则取 `required`（默认 true）。
   - 无注解的标量/集合/Map -> GET/DELETE 为 `"query"`，POST/PUT/PATCH/ANY 为 `"queryOrForm"`，`clientRequired` 仅 Java 基本类型（`int/long/boolean` 等）为 true，引用类型为 false。
   - 无注解的复杂业务 DTO/POJO -> `in="modelAttribute"`, `clientRequired=false`。
3. `responses`:
   - `primaryBodyKind`: 返回 `ResponseEntity<byte[]>` 或写 `HttpServletResponse.getOutputStream` 为 `"binary"`；`produces=text/plain` 或回调返回纯字符串字面量为 `"text"`；返回 `void` 且不写流为 `"empty"`；其余 JSON 信封/DTO 为 `"json"`。
   - `expectedBusinessCodes`: 从源码可证实的业务码集合（例如 `ResponseUtil.ok` / `ApiResult.ok` -> `0`，`ResponseUtil.fail(456, ...)` -> `456`，`ValidateException` / `AssertUtils.error` -> `447`，`@RequestShId(required=true)` / `NoAuthorityException` -> `426`，有必填 query/path 参数 -> `443`，有非 String 的 query/path 参数 -> `445`）。
   - `successHasData`: 正常成功返回体是否含 `data` 字段：`ResponseUtil.ok()` 为 `"no"`，`ResponseUtil.ok(x)` / `ApiResult.ok(...)` 为 `"yes"`，非 JSON 或无法确定为 `"unknown"`。
4. `effects`: 沿调用链追踪 Controller -> ServiceImpl -> DAO/Mapper/XML -> Entity：
   - `tablesRead`: 实际读取的物理表名列表（去掉反引号，如 `"xhy_project_expert_group_user"`）。
   - `tablesWritten`: 实际写入/更新/删除的物理表名列表（去掉反引号）。
   - `outboundFeign`: 调用到的 `@FeignClient` 方法列表，格式 `"ClientSimpleName.methodName"`（如 `"ApiClient.getByCategorySnForHomeSlide"`）。
   - `hasTransaction`: Controller 或下游被调方法上是否有 `@Transactional`。
   - `hasBizThrow`: Controller 或下游被调方法内是否有显式 `throw` 或 `AssertUtils.error` / `isTrue` / `notNull`。
   - `keyAnnotations`: Controller 类或方法上存在的横切注解名子集（仅从 `["Idempotent", "AdminPerm", "RoleLimit", "DesensitizationData", "AdminOperateLog", "OpLogAnnotation", "AuditOperate", "NeedSecCheck", "ApiDeprecated"]` 选）。
5. `evidenceSpans`: 至少包含 `role="controller"` 的入口行号；若有写库、读库、Feign、抛异常、事务，各补充 1~2 个真实观察到的 `file`（相对 `xhy-5.11/xhy`）与 `line`（1-based 整数行号）。

通过 finish 工具返回包含全部待标注 `goldenId` 的 JSON。
"""

a = args or {}
overwrite = bool(a.get("overwrite", False))
per_agent = int(a.get("perAgent", 4))
concurrency = int(a.get("concurrency", 9))
only_ids = set(a.get("goldenIds") or [])

manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
todo = []
for ep in manifest["endpoints"]:
    gid = ep["goldenId"]
    if only_ids and gid not in only_ids:
        continue
    out_p = GT_DIR / f"{gid}.json"
    if out_p.is_file() and not overwrite and gid not in only_ids:
        continue
    todo.append({
        "goldenId": gid,
        "service": ep["service"],
        "routeId": ep["routeId"],
        "sourceEntry": ep["sourceEntry"],
        "targetHint": ep["targetHint"],
    })

batches = [todo[i : i + per_agent] for i in range(0, len(todo), per_agent)]
log(f"Golden-100 independent annotation: {len(todo)} todo -> {len(batches)} batches (perAgent={per_agent}, concurrency={concurrency}).")

phase("独立源码标注（100 黄金接口）")
saved_total = 0
missing_ids = []


async def run_batch(idx: int, items: list):
    ids_str = f"{items[0]['goldenId']}~{items[-1]['goldenId']}"
    prompt = (
        PROMPT_PREFIX
        + f"\n\n本批待独立标注接口（共 {len(items)} 个，请全部输出到 annotations 数组）：\n"
        + json.dumps(items, ensure_ascii=False, indent=2)
    )
    last_err = None
    for attempt in range(2):
        try:
            res = await agent(
                prompt=prompt if attempt == 0 else prompt + f"\n\n注意：上次失败（{last_err}），请补全全部 {len(items)} 个 goldenId。",
                schema=BATCH_SCHEMA,
                role=f"独立标注:{ids_str}" if attempt == 0 else f"独立标注:{ids_str}[重试]",
                type_name="research",
                model="flash",
            )
            by_id = {x["goldenId"]: x for x in (res.get("annotations") or []) if isinstance(x, dict) and "goldenId" in x}
            saved = 0
            miss = []
            for it in items:
                gid = it["goldenId"]
                ann = by_id.get(gid)
                if not ann:
                    miss.append(gid)
                    continue
                ann["service"] = it["service"]
                ann["routeId"] = it["routeId"]
                (GT_DIR / f"{gid}.json").write_text(json.dumps(ann, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
                saved += 1
            return {"saved": saved, "missing": miss, "error": None, "quotaHit": False}
        except Exception as e:
            last_err = str(e)
            if "429" in last_err or "RESOURCE_EXHAUSTED" in last_err or "quota" in last_err.lower():
                return {"saved": 0, "missing": [x["goldenId"] for x in items], "error": last_err, "quotaHit": True}
    return {"saved": 0, "missing": [x["goldenId"] for x in items], "error": last_err, "quotaHit": False}


quota_hit = False
for w in range(0, len(batches), concurrency):
    wave = list(enumerate(batches[w : w + concurrency], start=w))
    wres = await parallel(wave, lambda p: run_batch(p[0], p[1]))
    wsaved = sum(r["saved"] for r in wres)
    saved_total += wsaved
    for r in wres:
        if r["missing"]:
            missing_ids.extend(r["missing"])
        if r["error"]:
            log(f"Batch error: {r['error']}")
        if r.get("quotaHit"):
            quota_hit = True
    log(f"Wave {w // concurrency + 1}: saved {wsaved} (cumulative={saved_total}, missing={len(missing_ids)})")
    if quota_hit:
        log("Quota hit; stopping cleanly with prior annotations checkpointed.")
        break

print(json.dumps({"savedTotal": saved_total, "missingCount": len(missing_ids), "missingIds": missing_ids}, ensure_ascii=False, indent=2))
