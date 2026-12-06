# `xhy-api` 剩余 3,345 条路由分布式 LLM 行为说明生成指南

> **适用对象**：接收分片任务并执行 `xhy-api` 接口行为说明生成的外部大模型、API 批处理脚本或多 Agent Worker。  
> **工作区根目录**：`e:\CodeToSummary\contract-analyzer`（只读业务源码位于 `e:\CodeToSummary\xhy-5.11\xhy`）  
> **当前基线**：7 个微服务共 4,186 条路由已完成静态契约与确定性行为闭包；6 个中小型服务（803/803）与 `xhy-api` 38 条（含 Golden-100 全量 37 条）已完成行为说明并通过 100% 严格核验（`841/841 PASS, 0 condition_conflicts`）。本文指导如何先用 **30 接口准入试跑包（Canary L2-30）** 评估候选外部模型，再将剩余 **3,345 条** `xhy-api` 路由按 10 个互斥分片分发执行并严格验收回收。

---

## 一、剩余任务全景与分片方案

### 1.1 规模与复杂度分布（全量 `4,186/4,186` 交付口径）

- **待生成路由**：**3,345 条**（对应 **3,344 个**唯一处理方法，仅 1 对路径别名可复用同一份说明）
- **按复杂度分级**：

| 复杂度 | 待生成数 | 建议优先级 | 说明 |
| --- | ---: | --- | --- |
| `COMPLEX` | **2,160** | **P0（优先）** | 含多表读写 / 事务 / 跨服务 Feign / >6 个闭包方法，静态模板难以表达条件流，最需要高能力模型生成 |
| `BRANCHED` | **498** | **P0（优先）** | 含条件分支、业务异常抛出或条件写库/远调（`COMPLEX + BRANCHED = 2,658` 条） |
| `SIMPLE_CRUD` | **595** | **P1（次优先）** | 1–2 张表简单增删改查，可由通过 Canary 试跑的轻量模型高速批跑 |
| `TRIVIAL` | **92** | **P2（全量必做，可延后至最后一批）** | 纯常量/无 DB/无 Feign 极简接口；若交付目标为 `4,186/4,186` 全量核验闭环，则**必须生成**（不可跳过），仅建议排在最后一批由轻量模型快速补齐 |
| **合计** | **3,345** | | |

### 1.2 推荐分片规划（10 个互斥分片，互不冲突写盘）

按 `declaredPath` 前缀 + 控制器类名首字母区间切分，保证每片独立、同控制器聚在同一分片内（减少上下文切换、方便多模型并行执行）。10 个分片合计精确覆盖全部 **3,345 条**待生成路由（含 92 条 `TRIVIAL`）：

| 分片编号 | 分片范围（过滤条件） | 精确路由数 | 建议批数（6~8 路由/批） |
| --- | --- | ---: | ---: |
| `S01` | `declaredPath` 以 `/server/` 开头（内部 Feign 提供方） | 196 | ~28 批 |
| `S02` | `declaredPath` 以 `/pcWeb/`、`/qr/`、`/wechatWork/` 开头 | 147 | ~22 批 |
| `S03` | `declaredPath` 以 `/minaAdmin/` 开头 | 206 | ~30 批 |
| `S04` | `declaredPath` 以 `/mms/` 开头 | 333 | ~48 批 |
| `S05` | `declaredPath` 以 `/${minaCp.name}/` 开头，控制器类名 `A–M` | 454 | ~65 批 |
| `S06` | `declaredPath` 以 `/${minaCp.name}/` 开头，控制器类名 `N–Z` | 294 | ~42 批 |
| `S07` | `declaredPath` 以 `/admin/` 开头，控制器类名 `AdminA–AdminD` | 472 | ~68 批 |
| `S08` | `declaredPath` 以 `/admin/` 开头，控制器类名 `AdminE–AdminL` | 355 | ~51 批 |
| `S09` | `declaredPath` 以 `/admin/` 开头，控制器类名 `AdminM–AdminR` | 530 | ~76 批 |
| `S10` | `declaredPath` 以 `/admin/` 开头，控制器类名 `AdminS–AdminZ` 及其他 | 358 | ~52 批 |

> **关键原则**：所有外部模型严格按分片领任务，建议先输出到隔离暂存目录（如 `out/staging/S01/xhy-api/narratives/<routeId>.json`），经 `--shard --exact-shard --strict` 验收通过后再合并到 `out/contracts/xhy-api/narratives/<routeId>.json`；严禁修改 `xhy-5.11/xhy` 源码、`out/contracts/*/routes/*.json` 或 `out/http-contracts/`。

---

## 二、准备输入数据包（Bundle `llm-behavior-bundle/0.2`）

外部模型**不需要自己检索整个 Java 仓库**！本仓打包脚本已将每条路由的契约摘要、带精确源码位置的横切规则与全局错误码映射、静态确定性行为事实（DB 读写表/XML/Feign/异常/事务）以及**带精确行号的 Java 源码切片**打包为自包含 JSON（`bundleSchema: "llm-behavior-bundle/0.2"`）。

### 2.1 一键导出数据包、Canary-30 准入试跑包与 S01~S10 分片清单

在 `e:\CodeToSummary\contract-analyzer` 目录下执行（Windows PowerShell 5.1）：

```powershell
# 1) 全量打包 xhy-api（3,383 份）并同步导出 30 接口 / 54 条 L2 断言的外部模型准入试跑包（out/llm-bundles/canary-l2-30/）
python scripts/prepare_llm_slices.py --service xhy-api --canary-l2

# 2) 生成剔除已完成 38 条后的 10 个互斥分片清单 -> out/llm-bundles/shards/S01.json ~ S10.json
@'
import json
from collections import defaultdict
from pathlib import Path

BASE = Path(r"e:\CodeToSummary\contract-analyzer")
MANIFEST = json.loads((BASE / "out/llm-bundles/manifest.json").read_text(encoding="utf-8"))
DONE = {p.stem for p in (BASE / "out/contracts/xhy-api/narratives").glob("*.json")}
SHARD_DIR = BASE / "out/llm-bundles/shards"
SHARD_DIR.mkdir(parents=True, exist_ok=True)

def pick_shard(path: str, ctrl_simple: str) -> str:
    if path.startswith("/server/"): return "S01"
    if path.startswith(("/pcWeb/", "/qr/", "/wechatWork/")): return "S02"
    if path.startswith("/minaAdmin/"): return "S03"
    if path.startswith("/mms/"): return "S04"
    if path.startswith("/${minaCp.name}/"):
        rest_wx = ctrl_simple[2:] if ctrl_simple.startswith("Wx") else ctrl_simple
        ch = (rest_wx[0:1] or "Z").upper()
        return "S05" if ch <= "M" else "S06"
    rest = ctrl_simple[5:] if ctrl_simple.startswith("Admin") else ctrl_simple
    ch = (rest[0:1] or "Z").upper()
    if ch <= "D": return "S07"
    if ch <= "L": return "S08"
    if ch <= "R": return "S09"
    return "S10"

shards = defaultdict(list)
for item in MANIFEST:
    if item["service"] != "xhy-api" or item["routeId"] in DONE:
        continue
    b = json.loads(Path(item["bundlePath"]).read_text(encoding="utf-8"))
    ctrl = b["handler"]["signature"].split("#", 1)[0].rsplit(".", 1)[-1]
    sid = pick_shard(item["path"], ctrl)
    item["controller"] = ctrl
    item["handlerSignature"] = b["handler"]["signature"]
    shards[sid].append(item)

for sid, rows in sorted(shards.items()):
    rows.sort(key=lambda x: (x["controller"], x["path"], x["routeId"]))
    (SHARD_DIR / f"{sid}.json").write_text(json.dumps(rows, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"{sid}: {len(rows)} routes -> {SHARD_DIR / (sid + '.json')}")
'@ | python -
```

> 若计划按复杂度分层派发（例如强模型先跑 `COMPLEX + BRANCHED`，轻量模型再跑 `SIMPLE_CRUD + TRIVIAL`），只需读取 `S01.json ~ S10.json` 中每条记录的 `complexity` 字段过滤即可，**不要重新切分破坏分片全集**；每片最终汇总时仍应包含该分片全部路由（含 `TRIVIAL`）。

### 2.2 单个输入 Bundle（`0.2`）的可引用事实字段说明

每个 `out/llm-bundles/<service>/<routeId>.json` 均为**经静态分析与规则库验证的合法事实源**，模型在撰写行为说明与 `evidence` 时，以下字段**全部允许并鼓励直接引用**：

- `route` / `handler`：HTTP 方法、`declaredPath`、`resolvedPath`、处理方法签名、控制器文件路径与注释摘要。
- `authLevel` & `authEvidence`：访问边界（如 `admin_required`、`mina_member_or_compat_anonymous`、`public_ignore_path`）以及对应的安全链配置源码行（如 `SecurityConfig.java#L66-L85`）。
- `keyCrosscutting[]`：命中的鉴权、签名、限流、幂等、租户注入、参数解析、脱敏等横切规则，**每条均附带经核验的 `evidence` 源码位置**（来自 [rules-merged.json](file:///e:/CodeToSummary/contract-analyzer/out/rules-merged.json)）。
- `requestParams[]`：每个入参的 `wireName`、`in`、`javaType`、`clientRequired`、`defaultValue`、`contextKey`。
- `responses[]`：已知返回与异常映射分支（`trigger`、`httpStatus`、`businessCode`、`bodyKind`、`mediaType`、`description`），**并已注入全局异常处理器与返回码定义的精确 `evidence`**（如 `GlobeExceptionHandler.java#L73-L76`、`ResponseUtil.java#L83-L85` 等，核验器已放行，不会产生闭包外警告）。
- `staticFacts`（**硬约束事实来源**）：
  - `tablesRead` / `tablesWritten`：静态闭包已证实的全部物理读表与写库表（已去反引号归一化）。
  - `dbOps[]`：每条数据库操作含 `kind`、`sqlOp`、`table`、`operation`、**`branch`**（非空代表条件执行！）、`callSite`、`xmlEvidence`。
  - `outboundFeign[]`：每条跨服务调用含 `clientFqn`、`clientMethod`、`targetApp`、`path`、**`branch`**、`callSite`。
  - `businessThrows[]` / `transactions[]` / `eventsAndInfra[]` / `diagnostics[]`。
- `sourceSlices[]`：最多前 24 个核心调用链方法的精确带行号源码（`file`, `startLine`, `endLine`, `incomingBranch`, `code`）。

### 2.3 组批与 Token 控制建议（适配各类模型）

- **按 `handlerSignature` 去重**：若两条别名路由共享同一个 `handlerSignature`，只调一次模型，把结果分别写入两个 `<routeId>.json`。
- **同控制器打包**：将同一 Controller 的 **5–8 个接口**（推荐 5 个，长上下文模型可至 8 个）拼入一次请求，总输入 JSON 体积控制在 **≤ 100–120 KB**（约 25k–35k tokens）。
- **单接口切片截断保护**：拼接前对每个 Bundle 做轻量裁剪——累加 `sourceSlices[i].code` 字符数超过 **12,000 字符**时，后续 slice 保留元数据（`role/classFqn/sig/file/startLine/endLine/incomingBranch`）去掉 `code`，但 **`authLevel`、`authEvidence`、`keyCrosscutting`、`requestParams`、`responses`、`staticFacts` 绝对不可裁剪**。
- **弱模型 / 小上下文模型降级**：若使用输出 token 较小的模型（如 max_output ≤ 4K），将 `routesPerRequest` 降为 **1–2 个/次**，避免 JSON 被截断。

---

## 三、标准 Prompt（直接复制使用）

> **说明**：下方 Prompt 已与 `llm-behavior-bundle/0.2` 及 [10-behavior-narrative.schema.json](file:///e:/CodeToSummary/contract-analyzer/docs/10-behavior-narrative.schema.json) 完全对齐。**不同外部模型对指令遵循与条件推理能力差异很大**，分发大规模分片前必须先按 **第五节（Canary L2-30 准入试跑）** 实测该目标模型本身的得分，切勿用原仓既有样本的历史分数代替外部模型评估。

### 3.1 批量模式 System Prompt（每次 1~8 个接口）

```text
你是 Java Spring Boot 接口行为说明专家。下面会提供 1~8 个接口的上下文包（bundleSchema: llm-behavior-bundle/0.2），每个接口带有唯一的 handlerKey（格式 "<service>::<routeId>"）。
请为【每一个】接口输出严格依据输入数据包的结构化中文行为说明，放到 results 数组中（数量与输入 handlerKey 一一对应，绝不可遗漏任何一个 handlerKey）。

硬性约束（不遵守会导致自动核验失败并打回重跑）：
1. 【零幻觉与合法事实来源】
   - 仅允许依据输入包中提供的 `route`、`handler`、`authLevel`、`authEvidence`、`keyCrosscutting`、`requestParams`、`responses`、`staticFacts` 和 `sourceSlices` 陈述行为，禁止猜测或脑补。
   - 若描述权限/横切规则或全局错误码（如 443/445/426/447/401/534），请直接引用 `authEvidence`、`keyCrosscutting[].evidence`、`responses[].evidence` 中提供的全局规则与异常处理源码行，并结合控制器/参数行一同列出，确保结论与证据严格对应。
   - 静态无法判定的部分（如动态 SQL、外部配置、被截断未展开的下层方法、反射/策略分发、底层中间件细节）必须写入 `uncertainties`。
2. 【精确源码证据】
   - 每条 `evidence` 必须严格采用 "相对仓库路径#L起始行-L结束行" 或 "相对仓库路径#L行号"（匹配正则 `^[^#]+#L\d+(-L?\d+)?$`）。
   - 文件路径和行号必须【原样复制】自当前接口自身的 `sourceSlices`、`staticFacts`、`authEvidence`、`keyCrosscutting[].evidence` 或 `responses[].evidence`（严禁把 A 接口的文件/行号串写到 B 接口，严禁凭记忆手拼模块名，尤其注意 `xhy-biz/xhy-db-kernel` 不要误写成 `xhy-biz/xhy-biz-kernel`，`xhy-biz/xhy-biz-member` 不要误写成 `xhy-biz/xhy-biz-chamber`）。
   - 结束行号必须 >= 起始行号，且不能超出文件总行数。
3. 【副作用零遗漏（强约束 sideEffects 数组）】
   - 若 `staticFacts.tablesWritten` 非空，其中列出的【每一张表名】都必须在该接口的 `steps` 和 `sideEffects`（`kind="db_write"`）中按完整表名原样出现，严禁省略、清空或误标为 `redis`/`db_read` 等非写库类型。
   - 若 `staticFacts.outboundFeign` 非空，其中列出的【每一条 Feign 调用】都必须在该接口的 `steps` 和 `sideEffects`（`kind="outbound_feign"`）中逐条出现，且同一条目必须写明“客户端短名+方法名”（如 `UserClient.findById`）或“完整调用路径”（如 `/server/user/findById`），并标注触发条件。
4. 【步骤粒度、顺序编号与触发条件（L1/L2 核心要求）】
   - `steps` 必须按实际执行顺序从 `1` 开始连续编号（`order: 1, 2, 3, ...`），每步必须完整包含 `order`、`condition`、`action`、`targets`、`outcome`、`evidence` 6 个字段，缺一不可。
   - 若存在先后执行的不同关键操作（如：前置读库/校验 -> 写库、先删后插、先写库 -> Feign/事件调用、或不同业务分支下的独立动作），请拆分为独立编号的连续 step，不要把多个不同操作合并进同一个 step。
   - 前置校验通过后必然执行、不依赖特定业务分支的操作，`condition` 请以“无条件”开头明确标出（如 `"无条件（前置校验通过后执行）"`）。
   - 仅在特定 if/switch 分支触发的操作（尤其是 `staticFacts.dbOps` 或 `staticFacts.outboundFeign` 中带有非空 `branch` 字段的条目），`condition` 必须明确标注“仅在 ... 时触发”并原样保留源码分支条件关键表达式，【严禁】将带 `branch` 的条件写库或条件 Feign 的 `condition` 写成“无条件”“始终”“无前置条件”等字样。
5. 【严格 Schema 与输出格式】
   - 每个接口对象必须严格符合 `docs/10-behavior-narrative.schema.json`（顶层仅允许 `summary`、`steps`、`sideEffects`、`edgeCasesAndErrors`、`uncertainties` 5 个键，批量包装中的 `handlerKey` 仅用于外层路由映射，落盘前须剥离）。
   - 所有描述使用简洁准确的中文，严格输出合法 JSON，不要输出 Markdown 代码块以外的多余闲聊文字。
```

### 3.2 单接口模式调整说明

若外部模型每次只跑 **1 个接口**：
- 去掉外层 `{"results": [...]}` 与 `handlerKey`，直接输出下方第四节的单接口 JSON 对象即可。

---

## 四、输出 JSON Schema 与标杆样例

### 4.1 落盘规范

- **正式文件路径**：`e:\CodeToSummary\contract-analyzer\out\contracts\xhy-api\narratives\<routeId>.json`
- **隔离验收路径（推荐）**：
  - 准入试跑：`out/canary-eval/<model>/<service>/narratives/<routeId>.json`
  - 分片暂存：`out/staging/<Sxx>/xhy-api/narratives/<routeId>.json`（验收通过后再拷贝至 `out/contracts/xhy-api/narratives/`）
- **编码格式**：UTF-8（无 BOM），`ensure_ascii=False`，标准 JSON（写盘前必须剥离 `handlerKey` 等临时字段）。
- **断点续跑**：仅对生产分片（`S01`–`S10`）跳过目标目录已有文件；**执行 Canary L2-30 准入试跑时必须写入全新的隔离目录，严禁复用 `out/contracts/` 已有说明文件**。

### 4.2 单接口输出 JSON Schema（权威文件）

权威 Draft 2020-12 Schema 文件已固化于 **[docs/10-behavior-narrative.schema.json](file:///e:/CodeToSummary/contract-analyzer/docs/10-behavior-narrative.schema.json)**，并由 `scripts/verify_narratives.py` 强制全量校验（`additionalProperties: false`，所有必填字段、非空约束、`evidence` 正则均直接生效）：

- 顶层必填且仅允许 5 键：`summary`（非空 string）、`steps`（非空 array）、`sideEffects`（array）、`edgeCasesAndErrors`（array）、`uncertainties`（string array）。
- `steps[i]` 必填且仅允许 6 键：`order`（`>=1` 整数且必须从 `1` 连续编号）、`condition`、`action`、`targets`（string array）、`outcome`、`evidence`（非空 `file#Lx[-Ly]` 数组）。
- `sideEffects[i]` 必填且仅允许 4 键：`kind`、`target`、`detail`、`evidence`（非空 `file#Lx[-Ly]` 数组）。
- `edgeCasesAndErrors[i]` 必填且仅允许 3 键：`condition`、`result`、`evidence`（非空 `file#Lx[-Ly]` 数组）。

### 4.3 已通过核验的 `xhy-api` 标杆样例（节选）

对应文件：[out/contracts/xhy-api/narratives/0345ad1e7d285d10.json](file:///e:/CodeToSummary/contract-analyzer/out/contracts/xhy-api/narratives/0345ad1e7d285d10.json)（`GET /${minaCp.name}/wx/point/activeList`），注意 443/445 错误分支同时引用了控制器参数行（证明参数必填/类型）与 `GlobeExceptionHandler.java` / `ResponseUtil.java`（证明映射至 443/445）：

```json
{
  "summary": "会员端只读接口 GET /mina/wx/point/activeList（别名 userScoreList）查询用户有效积分汇总与明细列表，受请求签名与会员端认证/老租户兼容匿名保护。先按 openId 查 zp_login 校验登录态，未登录返回 456，通过后分页查询 xhy_point 与 xhy_point_rule_new 并汇总有效积分返回。无写库与跨服务 Feign 副作用。",
  "steps": [
    {
      "order": 1,
      "condition": "无条件（参数绑定与签名/认证拦截器通过后执行）",
      "action": "接收查询参数 shId、wx_user_openid、page、limit 及可选 year，调用 loginService.getByOpenId(shId, openId) 查询表 zp_login",
      "targets": ["LoginServiceImpl#getByOpenId", "zp_login"],
      "outcome": "获取匹配的 ZpLogin 记录或 null",
      "evidence": [
        "xhy-api/src/main/java/com/shy/wx/controller/WxUserPointController.java#L38-L40",
        "xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L90-L96"
      ]
    },
    {
      "order": 2,
      "condition": "仅在 login == null || login.getUserId() == 0 成立时触发",
      "action": "直接调用 ResponseUtil.fail(456, \"请先登录！\") 提前返回",
      "targets": ["ResponseUtil.fail"],
      "outcome": "返回 HTTP 200、业务码 456（\"请先登录！\"）",
      "evidence": ["xhy-api/src/main/java/com/shy/wx/controller/WxUserPointController.java#L41-L43"]
    },
    {
      "order": 3,
      "condition": "仅在 login != null && login.getUserId() != 0 成立时触发",
      "action": "调用 userPointService.getPointListByUId 分页查询表 xhy_point 与 xhy_point_rule_new 并统计有效积分总额，最后通过 ResponseUtil.ok(map) 返回",
      "targets": ["UserPointServiceImpl#getPointListByUId", "xhy_point", "xhy_point_rule_new"],
      "outcome": "返回 HTTP 200、业务码 0 及包含积分汇总与列表的 Map",
      "evidence": [
        "xhy-api/src/main/java/com/shy/wx/controller/WxUserPointController.java#L45-L47",
        "xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L196-L222"
      ]
    }
  ],
  "sideEffects": [],
  "edgeCasesAndErrors": [
    {
      "condition": "缺少必填查询参数 shId、wx_user_openid、page 或 limit",
      "result": "Spring MVC 抛出 MissingServletRequestParameterException，由 GlobeExceptionHandler 调用 ResponseUtil.badArgument() 返回 HTTP 200、业务码 443",
      "evidence": [
        "xhy-api/src/main/java/com/shy/wx/controller/WxUserPointController.java#L38-L39",
        "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76",
        "xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85"
      ]
    },
    {
      "condition": "login == null || login.getUserId() == 0",
      "result": "返回 HTTP 200、业务码 456（\"请先登录！\"）",
      "evidence": ["xhy-api/src/main/java/com/shy/wx/controller/WxUserPointController.java#L40-L43"]
    }
  ],
  "uncertainties": [
    "XhyPointMapper.xml 中包含 <if> 动态 SQL 条件，具体拼接分支需结合运行时入参确认。"
  ]
}
```

---

## 五、分发前准入试跑（Canary L2-30）与自动核验 6 条硬红线

### 5.1 外部模型准入试跑（Canary L2-30 Gate，派发 `S01`–`S10` 前必做）

**为什么必须单独做准入试跑？**  
此前报告中的 L2 召回率（全库 30 接口 / 54 条断言 74.1%；其中 `xhy-api` 仅占 7 接口 / 11 条断言）全部测自**已有 841 份说明**，若在生产派发时跳过已有文件，则外部模型（如 DeepSeek 等）新生成的 3,345 份说明**永远不会进入原有 Golden L2 评测**，即使新模型质量退化也无法被发现。

因此，任何外部模型在领取 `S01`–`S10` 之前，必须先用已导出的 **[out/llm-bundles/canary-l2-30/manifest.json](file:///e:/CodeToSummary/contract-analyzer/out/llm-bundles/canary-l2-30/manifest.json)**（覆盖 5 个服务、30 个代表性接口、54 条源码级条件与顺序断言）把产物生成到**独立隔离目录**（例如 `out/canary-eval/deepseek/`），再执行以下两条门禁命令：

```powershell
# 1) 结构、证据、sideEffects、条件冲突与 30/30 完整度硬核验
python scripts/verify_narratives.py `
  --shard out/llm-bundles/canary-l2-30/manifest.json `
  --exact-shard `
  --narratives-root out/canary-eval/deepseek `
  --strict

# 2) L2 行为条件与执行顺序准入评测（隔离目录，不覆盖 out/contracts/）
python scripts/evaluate_golden_behavior.py `
  --narratives-root out/canary-eval/deepseek `
  --json-out out/canary-eval/deepseek/l2-eval.json `
  --min-precision 1.0 `
  --min-recall 0.70 `
  --max-incorrect 0 `
  --strict
```

**准入放行标准**（两条命令退出码均为 `0`）：
- `verify_narratives.py`：`checked=30 passed=30 failed=0 missing=0 extra=0 condition_conflicts=0`（首轮允许有少量格式错经 1 轮修复清零，但首轮通过率建议 ≥ 90%）。
- `evaluate_golden_behavior.py`：`incorrect == 0`、`precision == 100%`、`recall >= 70%`（且条件与顺序均无反转/误判）。未达标则先调优 Prompt/批量大小或更换模型，**达标后再大规模派发 `S01`–`S10`**。

### 5.2 自动核验的 6 条硬红线与高频踩坑清单

所有回收的 JSON 都会经过加固后的 [verify_narratives.py](file:///e:/CodeToSummary/contract-analyzer/scripts/verify_narratives.py) 强制核验，**任意一条不通过即判定 `FAIL`**：

| 红线 | 校验器精确规则 | 历史高频踩坑与避坑方式 |
| --- | --- | --- |
| **1. 严格 JSON Schema** | 通过离线 Draft 2020-12 校验器全量校验 [10-behavior-narrative.schema.json](file:///e:/CodeToSummary/contract-analyzer/docs/10-behavior-narrative.schema.json)（`additionalProperties: false`），并校验 `steps[i].order` 从 `1` 连续递增 | 严禁遗漏 `order`/`condition`/`targets`/`outcome`，严禁保留临时键 `handlerKey`，无内容数组必须写 `[]` |
| **2. 证据真实且不越界** | 匹配正则 `^([^#]+)#L(\d+)(?:-L?(\d+))?$`；文件真实存在于 `xhy-5.11/xhy`；`1 <= start <= end <= 总行数`；静态闭包文件及 `rules-merged.json` 全局规则文件均免警告放行 | **第一大高频错误**：手拼路径把 `xhy-biz/xhy-db-kernel/` 错写成 `xhy-biz/xhy-biz-kernel/`，或把 `xhy-biz/xhy-biz-member/` 写成 `xhy-biz-chamber/`；或手误写成 `#L313-L37`。**务必原样复制输入 Bundle 中的 `file` 和 `evidence`！** |
| **3. 写库表强约束 `sideEffects`（含 `kind` 与完整表名）** | `behaviorClosure.tablesWritten` 中每张表名必须在 **`narrative["sideEffects"]` 的 `db_write` 类条目中按完整标识符边界命中**（`xhy_practitioner` 不会被 `xhy_practitioner_apply` 子串放行；仅写在 `steps`/`summary`、清空 `sideEffects` 或误标为 `redis`/`db_read` 均判 `FAIL`） | 深层切片未展示源码的表也在 `staticFacts.tablesWritten` 中——必须在 `sideEffects` 补齐 `kind="db_write"` 条目（可在 `uncertainties` 注明具体源码在切片外） |
| **4. Feign 远调强约束 `sideEffects`（含 `kind` 与逐条组合/完整路径）** | `behaviorClosure.outboundFeign` 中每条调用必须在**同一条 `outbound_feign` 类条目**的 `target`/`detail` 中命中**完整调用路径**（按路径边界）或**同时命中客户端短名与方法名**（同客户端另一方法无法代为放行） | 统一逐条写入 `sideEffects`（`kind="outbound_feign"`，`target` 写 `ClientShort.methodName (/full/path)`） |
| **5. L1 条件一致性** | 若某写库/Feign 在 `staticFacts` 中带非空 `branch`（如 `L246 if (isLeader)`），而 `steps[i]` 的 `evidence` 覆盖该 `callSite` 且提及该表/Feign，则 `steps[i].condition` **严禁**整句匹配 `无条件 / 始终 / 总是 / 无前置条件 / unconditional / always / none` | 带 `branch` 的操作必须写清条件（如 `仅在 L246 if (isLeader) 成立时`）；无分支的才写 `无条件（前置校验通过后执行）` |
| **6. 分片路由集合完全一致** | `--shard Sxx.json` 强制校验该分片 100% 的 `routeId` 均已落盘（缺任意 1 条即 `missing > 0` 报错）；在隔离暂存目录配合 `--exact-shard` 时扫描目录内全部 `.json` 文件（含不存在于契约库的非法 `routeId` 或其他服务目录文件），出现任意分片外多余文件即 `extra > 0` 报错 | 彻底杜绝只扫已有文件或忽略未知文件名导致的“漏跑/脏文件假通过” |

---

## 六、每片回收、验收、修复与全量渲染 SOP

每完成一个分片（建议先产出到隔离目录 `out/staging/S01/xhy-api/narratives/<routeId>.json`，验收通过后再合入 `out/contracts/xhy-api/narratives/`），按下面 4 步闭环（Windows PowerShell 5.1）：

### Step 1：单片严格验收（隔离暂存目录，校验路由 ID 完全一致 + Schema + `sideEffects`）

```powershell
# 示例：验收 S01 暂存产物（检查 196/196 完整且无多余文件、全过 Schema 与反幻觉规则）
python scripts/verify_narratives.py `
  --shard out/llm-bundles/shards/S01.json `
  --exact-shard `
  --narratives-root out/staging/S01 `
  --strict `
  --quiet
```

验收输出 `checked=196 passed=196 failed=0 missing=0 extra=0 condition_conflicts=0` 后，将其安全合入正式目录：

```powershell
Copy-Item -Path out/staging/S01/xhy-api/narratives/*.json -Destination out/contracts/xhy-api/narratives/ -Force
```

> 若外部 Worker 直接写盘到 `out/contracts/xhy-api/narratives/`，则去掉 `--exact-shard` 与 `--narratives-root` 执行单片验收：  
> `python scripts/verify_narratives.py --shard out/llm-bundles/shards/S01.json --strict --quiet`

### Step 2：若检出少量 `FAIL`，自动提取失败清单定向修复

```powershell
@'
import json
from pathlib import Path
BASE = Path(r"e:\CodeToSummary\contract-analyzer")
# 若验收隔离暂存目录，请改为 BASE / "out/staging/S01/narrative-verification.json"
nv = json.loads((BASE / "out/contracts/narrative-verification.json").read_text(encoding="utf-8"))
fails = [x for x in nv["items"] if not x["passed"]]
print(f"Failed count: {len(fails)}")
repair = {x["routeId"]: x["errors"] for x in fails}
out = BASE / "out/llm-bundles/repair-queue.json"
out.write_text(json.dumps(repair, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print("Wrote repair queue ->", out)
'@ | python -
```

将 `repair-queue.json` 中的 `routeId` 及对应 `errors`（放入输入包的 `previousVerificationErrorsToFix` 字段）打回模型重跑 1 轮，再重跑 Step 1 直到 `failed=0 missing=0 condition_conflicts=0`。

### Step 3：统计 10 个分片总回收进度与随机人工/强模型抽检

```powershell
@'
import json
from pathlib import Path
BASE = Path(r"e:\CodeToSummary\contract-analyzer")
done = {p.stem for p in (BASE / "out/contracts/xhy-api/narratives").glob("*.json")}
for sf in sorted((BASE / "out/llm-bundles/shards").glob("S*.json")):
    rows = json.loads(sf.read_text(encoding="utf-8"))
    hit = sum(1 for r in rows if r["routeId"] in done)
    print(f"{sf.stem}: {hit:4d} / {len(rows):4d} ({hit/len(rows)*100:5.1f}%)")
print(f"xhy-api total narratives on disk: {len(done)} / 3383")
'@ | python -
```

> **质量抽检建议**：每回收完 2–3 个分片，随机抽取 5–10 条 `COMPLEX` 路由人工或由高能力模型对照原始源码复核，防止出现“通过静态正则但业务语义含糊/漏写关键边界”的软退化。

### Step 4：全量核验、Markdown 重渲染与最终验收门禁

当 10 个分片（含 92 条 `TRIVIAL`）全部回收合流后，执行最终全量闭环：

```powershell
# 1) 全量校验 10 个分片（确保 3,345 条无一缺失）+ 全库 7 服务 4,186 条严格核验
python scripts/verify_narratives.py `
  --shard out/llm-bundles/shards/S01.json --shard out/llm-bundles/shards/S02.json `
  --shard out/llm-bundles/shards/S03.json --shard out/llm-bundles/shards/S04.json `
  --shard out/llm-bundles/shards/S05.json --shard out/llm-bundles/shards/S06.json `
  --shard out/llm-bundles/shards/S07.json --shard out/llm-bundles/shards/S08.json `
  --shard out/llm-bundles/shards/S09.json --shard out/llm-bundles/shards/S10.json `
  --strict --quiet

python scripts/verify_narratives.py --strict --quiet

# 2) 重新渲染全部 4,186 份逐路由 Markdown、7 份服务 CATALOG.md 与总索引 README.md
python scripts/render_docs.py

# 3) 全套自动化回归门禁（确认零回退）
python benchmark/verify_pilots.py
python benchmark/test_narrative_conditions.py
python benchmark/test_verify_narratives.py
python benchmark/test_golden_behavior.py
python scripts/evaluate_golden_100.py
python scripts/export_http_contracts.py --check
```

全部命令退出码为 `0` 且 `verify_narratives.py --strict` 输出 `checked=4186 passed=4186 failed=0 missing=0 extra=0 condition_conflicts=0`，即标志 **xhy-5.11 全量 4,186 条接口调用契约与行为说明圆满闭环、可正式冻结 v1**。
