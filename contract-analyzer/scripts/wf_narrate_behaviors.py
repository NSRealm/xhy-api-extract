import json
from collections import defaultdict
from pathlib import Path

BASE = Path(__file__).resolve().parents[1] if "__file__" in globals() else Path.cwd()
if (BASE / "contract-analyzer").is_dir():
    BASE /= "contract-analyzer"
MANIFEST_PATH = BASE / "out" / "llm-bundles" / "manifest.json"
CONTRACTS = BASE / "out" / "contracts"

NARRATIVE_ITEM_SCHEMA = {
    "type": "object",
    "required": ["handlerKey", "summary", "steps", "sideEffects", "edgeCasesAndErrors", "uncertainties"],
    "additionalProperties": False,
    "properties": {
        "handlerKey": {"type": "string", "minLength": 1},
        "summary": {"type": "string", "minLength": 1},
        "steps": {
            "type": "array",
            "minItems": 1,
            "items": {
                "type": "object",
                "required": ["order", "condition", "action", "targets", "outcome", "evidence"],
                "additionalProperties": False,
                "properties": {
                    "order": {"type": "integer", "minimum": 1},
                    "condition": {"type": "string", "minLength": 1},
                    "action": {"type": "string", "minLength": 1},
                    "targets": {"type": "array", "items": {"type": "string", "minLength": 1}},
                    "outcome": {"type": "string", "minLength": 1},
                    "evidence": {
                        "type": "array",
                        "minItems": 1,
                        "items": {"type": "string", "pattern": r"^[^#]+#L\d+(-L?\d+)?$"},
                    },
                },
            },
        },
        "sideEffects": {
            "type": "array",
            "items": {
                "type": "object",
                "required": ["kind", "target", "detail", "evidence"],
                "additionalProperties": False,
                "properties": {
                    "kind": {"type": "string", "minLength": 1},
                    "target": {"type": "string", "minLength": 1},
                    "detail": {"type": "string", "minLength": 1},
                    "evidence": {
                        "type": "array",
                        "minItems": 1,
                        "items": {"type": "string", "pattern": r"^[^#]+#L\d+(-L?\d+)?$"},
                    },
                },
            },
        },
        "edgeCasesAndErrors": {
            "type": "array",
            "items": {
                "type": "object",
                "required": ["condition", "result", "evidence"],
                "additionalProperties": False,
                "properties": {
                    "condition": {"type": "string", "minLength": 1},
                    "result": {"type": "string", "minLength": 1},
                    "evidence": {
                        "type": "array",
                        "minItems": 1,
                        "items": {"type": "string", "pattern": r"^[^#]+#L\d+(-L?\d+)?$"},
                    },
                },
            },
        },
        "uncertainties": {"type": "array", "items": {"type": "string", "minLength": 1}},
    },
}

BATCH_SCHEMA = {
    "type": "object",
    "required": ["results"],
    "properties": {
        "results": {
            "type": "array",
            "minItems": 1,
            "items": NARRATIVE_ITEM_SCHEMA,
        }
    },
}

SYSTEM_INSTRUCTIONS = """你是 Java Spring Boot 接口行为说明专家。下面会一次性提供 1~8 个接口的上下文包（bundleSchema: llm-behavior-bundle/0.2），每个接口带有唯一的 handlerKey（格式 "<service>::<routeId>"）。
请为【每一个】接口输出严格依据输入数据包的结构化中文行为说明，放到 results 数组中（数量与输入 handlerKey 一一对应，绝不可遗漏任何一个 handlerKey）。

硬性约束（不遵守会导致自动核验失败并打回重跑）：
1. 【零幻觉与合法事实来源】
   - 仅允许依据输入包中提供的 route、handler、authLevel、authEvidence、keyCrosscutting、requestParams、responses、staticFacts 和 sourceSlices 陈述行为，禁止猜测或脑补。
   - 若描述权限/横切规则或全局错误码（如 443/445/426/447/401/534），请直接引用 authEvidence、keyCrosscutting[].evidence、responses[].evidence 中提供的全局规则与异常处理源码行，并结合控制器/参数行一同列出，确保结论与证据严格对应。
   - 静态无法判定的部分（如动态 SQL、外部配置、被截断未展开的下层方法、反射/策略分发、底层中间件细节）必须写入 uncertainties。
2. 【精确源码证据】
   - 每条 evidence 必须严格采用 "相对仓库路径#L起始行-L结束行" 或 "相对仓库路径#L行号"（匹配正则 ^[^#]+#L\\d+(-L?\\d+)?$）。
   - 文件路径和行号必须【原样复制】自当前接口自身的 sourceSlices、staticFacts、authEvidence、keyCrosscutting[].evidence 或 responses[].evidence（严禁把 A 接口的文件/行号串写到 B 接口，严禁凭记忆手拼模块名，尤其注意 xhy-biz/xhy-db-kernel 不要误写成 xhy-biz/xhy-biz-kernel，xhy-biz/xhy-biz-member 不要误写成 xhy-biz/xhy-biz-chamber）。
   - 结束行号必须 >= 起始行号，且不能超出文件总行数。
3. 【副作用零遗漏（强约束 sideEffects 数组及 kind 类型）】
   - 若 staticFacts.tablesWritten 非空，其中列出的【每一张表名】都必须在该接口的 steps 和 sideEffects（kind 须为 "db_write"）中按完整表名原样出现，严禁省略、清空或误标为 redis/cache 等非写库类型。
   - 若 staticFacts.outboundFeign 非空，其中列出的【每一条 Feign 调用】都必须在该接口的 steps 和 sideEffects（kind 须为 "outbound_feign"）中逐条列出，且同一条目必须写明“客户端短名+方法名”（如 UserClient.findById）或“完整路径”（如 /server/user/findById），并标注触发条件。
4. 【步骤粒度、顺序编号与触发条件（L1/L2 核心要求）】
   - steps 必须按实际执行顺序从 1 连续编号（order: 1, 2, 3, ...），每步必须完整包含 order、condition、action、targets、outcome、evidence 6 个字段，缺一不可。
   - 若存在先后执行的不同关键操作（如：前置读库/校验 -> 写库、先删后插、先写库 -> Feign/事件调用、或不同业务分支下的独立动作），请拆分为独立编号的连续 step，不要把多个不同操作合并进同一个 step。
   - 前置校验通过后必然执行、不依赖特定业务分支的操作，condition 请以“无条件”开头明确标出（如 "无条件（前置校验通过后执行）"）。
   - 仅在特定 if/switch 分支触发的操作（尤其是 staticFacts.dbOps 或 outboundFeign 中带有非空 branch 字段的条目），condition 必须明确标注“仅在 ... 时触发”并原样保留源码分支条件关键表达式，严禁将带 branch 的条件写库或条件 Feign 的 condition 写成“无条件”“始终”“无前置条件”等字样。
5. 直接通过 finish 工具返回合法 JSON，无需读写任何文件或执行任何命令。
"""


def compact_bundle(bundle: dict, max_slice_chars: int = 12000) -> dict:
    """控制单个接口包大小，避免批量拼接超长，同时保留所有关键源码切片和静态事实。"""
    b = dict(bundle)
    slices = []
    used = 0
    for sl in bundle.get("sourceSlices") or []:
        code = sl.get("code") or ""
        if used + len(code) > max_slice_chars and slices:
            slices.append({k: v for k, v in sl.items() if k != "code"})
            continue
        used += len(code)
        slices.append(sl)
    b["sourceSlices"] = slices
    return b


a = args or {}
target_services = set(a.get("services") or [])
target_route_ids = set(a.get("routeIds") or [])
repair_errors = a.get("repairErrors") or {}
overwrite = bool(a.get("overwrite", False))
routes_per_agent = int(a.get("routesPerAgent", 8))
max_batch_bytes = int(a.get("maxBatchBytes", 120000))
concurrency = int(a.get("concurrency", 10))

manifest = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))

# 按 (service, handler.signature) 去重，同时按控制器排序，让同控制器的接口分到同一 agent 提升上下文一致性
groups = defaultdict(list)
for item in manifest:
    svc = item["service"]
    rid = item["routeId"]
    if target_services and svc not in target_services:
        continue
    if target_route_ids and rid not in target_route_ids:
        continue
    npath = BASE / item["narrativePath"]
    if npath.is_file() and not overwrite and rid not in target_route_ids:
        continue
    bundle = json.loads((BASE / item["bundlePath"]).read_text(encoding="utf-8"))
    sig = bundle["handler"]["signature"]
    hkey = f"{svc}::{rid}"
    groups[(svc, sig)].append((item, bundle, hkey))

# 按 (service, classFqn, methodName) 排序后分组打包
ordered_handlers = sorted(
    groups.items(),
    key=lambda kv: (kv[0][0], kv[0][1]),
)

# 切成每个 agent 负责 routes_per_agent 个 handler（且不超过单批 55KB）
agent_batches = []
cur_batch = []
cur_size = 0
cur_svc = None

for (svc, sig), members in ordered_handlers:
    rep_item, rep_bundle, rep_hkey = members[0]
    cb = compact_bundle(rep_bundle)
    cb["handlerKey"] = rep_hkey
    if rep_item["routeId"] in repair_errors:
        cb["previousVerificationErrorsToFix"] = repair_errors[rep_item["routeId"]]
    est_size = len(json.dumps(cb, ensure_ascii=False))
    if cur_batch and (
        len(cur_batch) >= routes_per_agent
        or cur_size + est_size > max_batch_bytes
        or (cur_svc is not None and cur_svc != svc)
    ):
        agent_batches.append((cur_svc, cur_batch))
        cur_batch = []
        cur_size = 0
    cur_svc = svc
    cur_batch.append(((svc, sig), members, cb))
    cur_size += est_size

if cur_batch:
    agent_batches.append((cur_svc, cur_batch))

log(f"Selected {len(ordered_handlers)} unique handlers -> {len(agent_batches)} agent batches (routesPerAgent<={routes_per_agent}, concurrency={concurrency}).")

phase("LLM 行为说明分批并行生成")
total_written = 0
failed_handlers = []


async def run_one_batch(batch_idx: int, svc: str, batch_items: list):
    payload = [x[2] for x in batch_items]
    expected_keys = {x[2]["handlerKey"]: x[1] for x in batch_items}
    first_short = batch_items[0][0][1].split("#")[-1].split("(")[0]
    role_name = f"行为批{batch_idx+1}:{svc}({len(batch_items)}个,{first_short}...)"
    prompt = (
        SYSTEM_INSTRUCTIONS
        + f"\n\n本批共 {len(payload)} 个接口（请确保 results 数组包含全部 {len(payload)} 个 handlerKey）：\n"
        + json.dumps(payload, ensure_ascii=False)
    )

    last_err = None
    for attempt in range(2):
        try:
            res = await agent(
                prompt=prompt if attempt == 0 else prompt + f"\n\n注意：上次调用失败（{last_err}），请务必返回完整有效的 JSON 且覆盖全部 handlerKey。",
                schema=BATCH_SCHEMA,
                role=role_name if attempt == 0 else role_name + "[重试]",
                type_name="research",
                model="flash",
            )
            by_key = {item["handlerKey"]: item for item in (res.get("results") or []) if isinstance(item, dict) and "handlerKey" in item}
            saved = 0
            missing = []
            for hk, members in expected_keys.items():
                nar = by_key.get(hk)
                if not nar:
                    missing.append(hk)
                    continue
                clean_nar = {k: v for k, v in nar.items() if k != "handlerKey"}
                for item, _, _ in members:
                    npath = BASE / item["narrativePath"]
                    npath.parent.mkdir(parents=True, exist_ok=True)
                    npath.write_text(json.dumps(clean_nar, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
                    saved += 1
            return {"saved": saved, "missing": missing, "error": None}
        except Exception as e:
            last_err = str(e)
            if "429" in last_err or "RESOURCE_EXHAUSTED" in last_err or "quota" in last_err.lower():
                return {"saved": 0, "missing": list(expected_keys.keys()), "error": last_err, "quotaHit": True}
    return {"saved": 0, "missing": list(expected_keys.keys()), "error": last_err, "quotaHit": False}


quota_stopped = False
for wave_start in range(0, len(agent_batches), concurrency):
    wave = list(enumerate(agent_batches[wave_start : wave_start + concurrency], start=wave_start))
    wave_res = await parallel(wave, lambda pair: run_one_batch(pair[0], pair[1][0], pair[1][1]))
    wave_saved = sum(r["saved"] for r in wave_res)
    total_written += wave_saved
    for r in wave_res:
        if r["missing"]:
            failed_handlers.extend(r["missing"])
        if r["error"]:
            log(f"Batch error: {r['error']}")
        if r.get("quotaHit"):
            quota_stopped = True
    log(f"Wave {wave_start // concurrency + 1}: saved {wave_saved} routes (cumulative={total_written}, missing={len(failed_handlers)})")
    if quota_stopped:
        log("Quota limit reached; stopping cleanly with all prior routes checkpointed.")
        break

print(json.dumps({
    "totalWritten": total_written,
    "failedCount": len(failed_handlers),
    "failedHandlers": failed_handlers[:50],
}, ensure_ascii=False, indent=2))
