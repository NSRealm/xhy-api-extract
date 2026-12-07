# Phase 3 全量分片扩跑（剩余 284 页行为说明）— 多模型分发执行指南

> **适用对象**：负责统筹 Phase 3 的调度者（Coordinator）以及接手各个互斥分片（`F01` ~ `F10`）的外部大模型 / 编码 Agent / 并行 Worker。  
> **项目目录**：`frontend-analyzer/`（Windows PowerShell 5.1，Python `3.14+`）  
> **前置基线（Phase 0 / Phase 1 / Phase 2 已全部通过严门禁，且已完成全套回归修复）**：
> - 全量路由契约：**458 份**（`out/pages/contracts/*.json`，100% 通过 Draft 2020-12 离线 `jschon` 校验）
> - 已完成行为说明：**174 / 458（38.0%）**，其中 `deterministic_auto` **33** 份、`llm` **141** 份（覆盖 `activitySet` 76/76、`user` 59/59 及 Canary-10 10/10）
> - 严门禁状态：`test_phase0.py`（5/5）、`test_phase1.py`（19/19）、`test_phase2_verifier.py`（16/16）、`evaluate_phase1_golden.py --strict`（247/247）、`evaluate_phase2_l2.py --strict`（四层权限 30/30 = 100%，L2 断言 62/62 = 100%）全部 PASS
> - **Phase 3 剩余工作量与范围口径（方案 A）**：**284 页**路由行为说明（283 个 `page` + 1 个 `layout`，横跨 20 个菜单域，共 **1,550** 处直接页面级 API 调用）。272 张共享业务组件契约卡已在 Phase 1 完成 100% 确定性提取与 Schema 校验，其可选 LLM `behaviorSummary` 明确延期至 **Phase 4 按需补充（优先 Top-51 `apiCalls >= 5` 核心组件）**，不在本阶段阻塞交付。
> - **权威参考文档**（开工前必读）：
>   - 总架构与四层权限口径：[00-architecture-and-alignment.md](00-architecture-and-alignment.md)
>   - 行为说明 Schema（硬校验依据）：[03-frontend-behavior-narrative.schema.json](03-frontend-behavior-narrative.schema.json)
>   - 实施路线与门禁规范：[04-implementation-and-pilot-plan.md](04-implementation-and-pilot-plan.md)
>   - 标杆行为说明范例（强烈建议 Worker 开工前读 2 篇对齐风格与精度）：
>     - 复杂多 Tab 编辑页：[activitySet__ChamberActivityEdit.json](../out/pages/narratives/activitySet__ChamberActivityEdit.json)
>     - 共享组件委托 + Mixin 最小可达页：[user__MemberField.json](../out/pages/narratives/user__MemberField.json)
>     - 同名双路由权限对照页：[constant__subFormList.json](../out/pages/narratives/constant__subFormList.json)
>     - 含 `router.go(-1)` 与死代码标注页：[user__assessResult.json](../out/pages/narratives/user__assessResult.json)

---

## 一、不可违背的铁律（Hard Guardrails）

1. **严格只读边界**：
   - 严禁修改 `../console-main/console/` 下任何业务源码；
   - 严禁修改 `../contract-analyzer/` 下任何后端冻结产物；
   - Worker 严禁修改 `scripts/`、`extractor/`、`benchmark/`、`rules/`、`out/ir/`、`out/pages/contracts/`、`out/components/` 以及已合入的 174 份 `out/pages/narratives/*.json`。
2. **暂存区隔离写盘（严禁直写正式目录）**：
   - 每个 Worker **只能**向自己的专属隔离暂存目录写入 JSON：`out/staging/<SHARD_ID>/<pageId>.json`（例如 `out/staging/F01/new__NewsEvents.json`）；
   - 严禁跨分片写盘，严禁直接写入 `out/pages/narratives/`；
   - 仅在通过 `verify_frontend_narratives.py --shard ... --staging ... --exact-shard --strict` 且完成抽检后，由调度者统一合入 `out/pages/narratives/`。
3. **禁止敷衍与机械套话**：
   - 严禁写脚本批量把契约字段拼接成空洞模板 JSON（如“执行若干操作覆盖所有接口”）；每页必须基于其 `frontend-llm-bundle/0.1` 源码切片（截断时直读原始 `.vue` 文件）如实梳理首屏初始化、用户事件交互流、真实条件表达式、副作用与异常边界；
   - 严禁虚构 `callId`、虚构源码行号、用 `kind: "other"` 或页级 `SLICE_TRUNCATED` 豁免任何已解析调用点。
4. **脱敏安全与分发模式**：
   - **明文凭据零外发**：`prepare_llm_bundles.py` 已内置保留原始行号的脱敏过滤器（`redact_source_line`），会将源码切片中的硬编码凭据（如 `column__pluginList` 第 37 行的 OAuth `client_secret`）替换为 `<REDACTED_SECRET>` 且行号零偏移；外部模型只读脱敏后的 `out/llm-bundles/pages/*.json`，叙述中严禁回写任何明文凭据；
   - **默认分发模式（本机共享工作区）**：本指南默认多模型/Agent 共享当前本机目录 `d:\CodeToSummary\frontend-analyzer`（同级 `../console-main/console/` 与 `../contract-analyzer/` 就位，本机 Worker 可直接运行全部核验脚本；仅在 `sliceTruncated === true` 的 4 个截断页回查原始只读源码，这 4 页经扫描均无明文凭据）；若确需发往无共享目录的远程环境，远端仅收发脱敏 bundle（与 `03` Schema）及产出 JSON，严格核验（`verify_frontend_narratives.py`）与语义巡检统一由本机调度者回收后执行。
5. **Windows PowerShell 5.1 与 UTF-8 规范**：
   - 所有 JSON 必须为 **UTF-8（无 BOM）**、`indent=2`、`ensure_ascii=False`；
   - 所有运维/巡检/合入/退出终审逻辑均已固化为独立 UTF-8 `.py` 脚本，**严禁**在默认 GBK 代码页的 PowerShell 5.1 中用管道向 `python -` 传递含中文正则的内联脚本；
   - JSON 内所有 `evidence` 统一使用相对 `console-main/console` 的正斜杠路径：`src/...#Lx` 或 `src/...#Lx-Ly`。

---

## 二、调度者前置准备（Step 0：全量脱敏 Bundle 与幂等互斥分片 — ✅ 已就绪）

> **当前状态**：Step 0 已执行完毕，可直接分发给外部模型开跑：
> - 全量脱敏自包含 bundle：**425 个**（`out/llm-bundles/pages/*.json`，全量扫描 **0 明文凭据泄漏**，`column__pluginList` 已保留 74 行原始行号并脱敏为 `client_secret=<REDACTED_SECRET>`；共 5 份 `sliceTruncated`，其中 Phase 3 占 **4 份**：`project__declarationDetail`、`project__expertReviewPage`、`pc__homeSet`、`set__CocSet`）；
> - 10 个主分片与总清单：`out/llm-bundles/shards/phase3/F01.json` ~ `F10.json` 与 `F-all.json`（精确 **284 页**，基于 `router.json` 扣除 Phase 2 与 33 个 `deterministic_auto` 路由冻结推导，**即使已合入部分 Phase 3 分片后重跑依然幂等、零漂移**）；
> - 37 个子分片：`out/llm-bundles/shards/phase3/subshards/*.json`（按各 bundle 实际 `sliceTruncated` 自动派生 4 个单页 `mega` 任务：`F07-mega-1`、`F07-mega-2`、`F08-mega-1`、`F08-mega-2`；经临时目录预检“每页恰好出现一次 + 每父片等于子片无交并集”后原子替换，绝不残留旧子分片）。

如需重跑 Step 0，在 `frontend-analyzer/` 下依次执行两条独立脚本即可：

```powershell
Set-Location 'd:\CodeToSummary\frontend-analyzer'
python scripts/prepare_llm_bundles.py --scope all --max-lines 3500; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
python scripts/prepare_phase3_shards.py; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
```

---

## 三、Phase 3 互斥分片表（`F01 ~ F10`）与模型分级分发策略

全部 284 页已按**业务域内聚 + 复杂度/API 权重均衡**切分为 10 个完全互斥分片，支持最多 10 个 Worker 完全并行、零文件冲突：

| 分片 | 暂存输出目录 | 覆盖菜单域 | 页数 | `COMPLEX` | 直接 API 数 | 源码行数 | 重点高危 / 特殊页 | 推荐模型档位 |
| :---: | :--- | :--- | ---: | ---: | ---: | ---: | :--- | :--- |
| **`F01`** | `out/staging/F01/` | `new`（`new__ChamberAlbum` ~ `new__journalList`） | **25** | 11 | 155 | 13,195 | `new__HomeSlideEdit`（含 **`UNRESOLVED_DYNAMIC_URL`** 诊断）、`new__NewsEvents`（30 API） | 主力强模型 |
| **`F02`** | `out/staging/F02/` | `new`（`new__journalTag` ~ `new__thirdPartyType`） | **24** | 4 | 67 | 6,426 | 全分片最轻，适合**率先跑通链路**或交中档快模型 | 中档模型 / 热身 |
| **`F03`** | `out/staging/F03/` | `column` + `info` | **32** | 9 | 110 | 10,847 | `column__pluginList`（0-API 但**必写**点击「场馆信息」打开外部 OAuth 授权页交互流；bundle 已脱敏 `client_secret`） | 中档 / 主力模型 |
| **`F04`** | `out/staging/F04/` | `guest` + `notice` | **30** | 12 | 136 | 10,747 | `notice__taskDetail`（17 API）、含 `submitMixin.js` 混入页 | 主力强模型 |
| **`F05`** | `out/staging/F05/` | `training` + `cert` | **29** | 12 | 152 | 16,629 | `cert__credentials`（20 API）、`training__trainingUpdate`（16 API） | 主力强模型 |
| **`F06`** | `out/staging/F06/` | `org` + `settled` + `database` | **28** | 16 | 180 | 16,817 | `COMPLEX` 占比最高（16/28），含分会/入驻/资料库编辑流 | 主力强模型 |
| **`F07`** | `out/staging/F07/` | `project` + `exhibition` + `stat` | **30** | 13 | 213 | 18,662 | 含 2 个 **`SLICE_TRUNCATED`** 截断页：`project__expertReviewPage`（30 API，`F07-mega-2`）、`project__declarationDetail`（25 API，`F07-mega-1`）；另含 `project__declarationRecord`（28 API）、`project__expertSignVote`（17 API） | **顶级强模型**（2 个截断页须单页独立会话，其余每批 ≤ 8 页） |
| **`F08`** | `out/staging/F08/` | `set` + `pc` | **23** | 9 | 219 | 26,468 | **全仓最重分片**：含 2 个 **`SLICE_TRUNCATED`** 截断页：`set__CocSet`（**8,643 行 / 74 API**，`F08-mega-2`）、`pc__homeSet`（**7,014 行 / 18 API**，`F08-mega-1`）；另含 `set__homeIcon`（41 API） | **顶级强模型**（2 个截断页须单页独立会话直读原 `.vue`） |
| **`F09`** | `out/staging/F09/` | `expert` + `process` | **30** | 12 | 173 | 14,503 | 专家库与审批流页面 | 主力强模型 |
| **`F10`** | `out/staging/F10/` | `constant` + `finance` + `form` | **33** | 8 | 145 | 19,966 | 4 个关键边界页：`constant__activity`（唯一待生成 **`routeKind=layout`**）、`constant__dashboard__signUpAudit`（**`UNTRACEABLE_RESPONSE_TRANSFORM`**）、`form__subFormList`（**同名非白名单须登录**）、`constant__memberDashboardNew`（0-API 但**必写**点击全屏图标 `fullToggle` 交互流）、`finance__laborInvoice`（20 API） | **顶级强模型** |
| **合计** | `out/staging/F01~F10/` | **20 域** | **284** | **106** | **1,550** | **156,743** | — | — |

> **上下文防衰减建议**：切忌让单个模型在一次对话里连续写满 30 页（后半段极易出现敷衍、漏条件或行号漂移）。请严格按 Step 0 生成的 `subshards/*.json` 分批投喂：**普通页 8~10 页/批次，`set__CocSet` 与 `pc__homeSet` 必须 1 页/独立会话**。每个子分片完成后先跑局部核验，全部子分片归集到 `out/staging/<SHARD_ID>/` 后跑整片 `--exact-shard --strict`。

---

## 四、单页行为说明编写规范与 8 条 Phase 2 避坑红线

每份输出 JSON 必须严格符合 [03-frontend-behavior-narrative.schema.json](03-frontend-behavior-narrative.schema.json)（`narrativeVersion: "frontend-behavior-narrative/0.1"`，`generationMode: "llm"`，`additionalProperties: false`）。

### 4.1 必填顶层字段速查

| 字段 | 编写要求 |
| :--- | :--- |
| `pageId` / `routeKind` | 必须与 bundle 中的 `pageId`、`route.routeKind` 完全一致（特别注意 `constant__activity` 为 `"layout"`，其余 283 页为 `"page"`）。 |
| `summary` | 2~4 句精准中文总结：页面业务定位、菜单显隐与路由准入区分、核心交互能力、主要依赖后端接口/共享组件与跨页流转。 |
| `entryAndVisibility` | 四层分离权限（`accessPath`, `queryAndParams`, `menuVisibilityRules`, `routeAccessRules`, `uiElementRules`, `backendAuthSummary`, `evidence`），严守下方红线 1 & 2。 |
| `lifecycleInit` | 首屏进入（`created`/`mounted`/`activated`/`watch_immediate`/`mixin_hook`）的初始化步骤，`order` 从 `1` 连续递增；无初始化动作可为 `[]`。 |
| `userFlows` | 事件驱动的用户核心交互流（每条流内 `steps[].order` 从 `1` 连续递增）；纯展示/纯容器/无交互页允许为 `[]`。 |
| `sideEffects` | 覆盖关键 Vuex/Storage 写、COS 上传、文件导出、定时器轮询、非 `candidate` 共享组件唤起、全局抽屉（`drawerOpen`）与跨页跳转（含 `go(-1)`）。 |
| `edgeCasesAndErrors` | 记录真实前置校验、空值/异常分支、部分成功提示，以及脚本中存在但模板未绑定的死代码方法。 |
| `uncertainties` | 记录结构化不确定性（含必绑诊断 `refId` 与委托给共享组件未展开的说明）。 |

### 4.2 8 条必须严守的 Phase 2 实战避坑红线（直接决定核验与复审成败）

#### 红线 1：菜单显隐（影响 Phase 3 共 **105 页**！）
- `console-main/console/src/permission.js` 第 42–44 行逻辑为：
  ```js
  child.meta.hidden = child.meta.adminPerm
    ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden
    : !checkPathExistence(role, route[i].path, path);
  ```
- **绝对禁止**：对 `asyncRouterMap` 下 `staticHidden: true`、无 `meta.adminPerm`、且不在 `hardcodedHiddenOverrides` 中的路由，**严禁写成“左侧菜单固定隐藏”**！
- **正确写法**：明确说明「静态路由表声明 `meta.hidden = true`，但未配置 `meta.adminPerm` 且不在 `permission.js` 硬编码隐藏名单内；运行时由 `permission.js` 第 42–44 行按后端返回的 `res.path` 重算 `child.meta.hidden`（后端返回该路径时可在左侧菜单显示，未返回时隐藏）」。
- 只有 `constantRouterMap`、含 `meta.adminPerm` 且 `meta.hidden: true`、或命中 `hardcodedHiddenOverrides` 的路由才是真正的固定隐藏。

#### 红线 2：四层权限正反语义禁止写反
- **禁止混淆菜单与直达**：当 `routeAccessGuard.blocksDirectUrlByBackendMenu === false` 且 `adminPermGuardLevel === null` 时，**绝不能**写成“按 `res.path` 拦截 URL 直达”或“禁止 URL 直达”；
- **禁止写反登录要求**：非白名单且 `requiresLogin: true` 的路由，绝不能出现“无需登录 / 免登录放行 / 允许未登录访问”；
- **`backendAuthSummary` 必须真实匹配 `backendAuthRef`**：
  - 当 `matchedBackendRouteCount > 0` 时，**必填非空**（禁止填 `null` 或“无直接后端接口”），必须如实写明 `authLevelsObserved`（如 `AuthenticationFilter + TokenAuthenticationManager` 校验 Bearer Token；含 `allowlist` 时明确区分哪类接口是 `allowlist`、哪类需 Token；**绝不可**把纯 Token 路由写成“允许匿名访问 / 无需 Token 鉴权”）；
  - 当 `matchedBackendRouteCount === 0` 时（Phase 3 有 **35 个** 0-API 页），`backendAuthSummary` 填 `null`（或在 `summary` / `uncertainties` 中说明实际业务接口由挂载的共享组件发起）。

#### 红线 3：首屏请求顺序与并发语义保真
- `lifecycleInit` 的 `order` 必须严格按照源码 `created()` / `mounted()` 中**实际发起顺序**编写；
- 源码中未加 `await` 连续发起的多个请求，必须注明「按源码顺序同步发起、无 `await` 阻塞、异步并发完成」；有 `await` 串行依赖的，必须严格按前后顺序拆分步骤；
- **严禁虚构未调用的 mixin 请求**进首屏（当前契约已过滤未调用的 `requestDataMixins` 方法，仍须核对源码再写）。

#### 红线 4：分支条件与逻辑运算符逐字保真
- 模板 `v-if` / `v-show` / `:disabled` 与脚本 `if (...)` 中的逻辑或（`||`）、逻辑与（`&&`）、比较运算符（`>= 1`、`=== 3`、`!== 0`）必须与源码一致，**严禁把 `||` 写成“且 / &&”或把 `>= 1` 写成 `> 1`**。

#### 红线 5：逐 `callId` 严格覆盖、零无依据豁免
- 契约 `apiCalls[]` 中所有已解析 `callId` **100% 必须**出现在 `lifecycleInit[].coveredCallIds` 或 `userFlows[].steps[].coveredCallIds`；
- 严禁出现契约里不存在的虚构 `callId`；同一接口在不同方法/弹窗调用拥有不同 `callId`，缺一不可；
- 仅有明确挂在单个 `callId` 上（`relatedCallId != null`）的 `UNRESOLVED_DYNAMIC_URL` / `SLICE_TRUNCATED` / `PARSE_PARTIAL` 诊断，才允许通过匹配的 `uncertainties[].refId` 豁免；`kind: "other"` **永远不能**豁免任何 `callId`。

#### 红线 6：6 个必绑诊断与截断页专项处理
- **页级 `SLICE_TRUNCATED` 截断 4 页（`F07` 2 页 + `F08` 2 页）**：
  - `project__declarationDetail`（`F07-mega-1`，25 API）、`project__expertReviewPage`（`F07-mega-2`，30 API）、`pc__homeSet`（`F08-mega-1`，7,014 行 / 18 API）、`set__CocSet`（`F08-mega-2`，8,643 行 / 74 API）；
  - 这 4 页**必须**在 `uncertainties` 中声明 `refId: "<pageId>__d_slice_truncated"`、`kind: "slice_truncated"`；
  - **页级 `SLICE_TRUNCATED` 绝不豁免任何已解析 `callId`**！Worker 必须直接分段读取 `console-main/console/src/...` 原文件，确保所有 `callId` 全部落入真实交互步骤并附精确行号。
- **契约诊断 2 页**：
  - `constant__dashboard__signUpAudit`（`F10`）：含 `UNTRACEABLE_RESPONSE_TRANSFORM`，必须在 `uncertainties` 中按诊断 `diagnosticId` 或 `relatedCallId` 声明 `kind: "untraceable_response_transform"`；
  - `new__HomeSlideEdit`（`F01`）：含 `UNRESOLVED_DYNAMIC_URL`，必须在 `uncertainties` 中按诊断 `diagnosticId` 或 `relatedCallId` 声明 `kind: "unresolved_dynamic_url"`。

#### 红线 7：跨页跳转、共享组件与 `router.go(-1)`（影响 **69 页**）
- 契约 `componentClosure.sharedComponentsReferenced` 中所有 `impactCertainty !== "candidate"` 的组件，以及所有 `globalDrawersInvoked`，必须在步骤 `targets` 或 `sideEffects` 中出现其 `componentId`（或 `tagName`/`drawerType`）；
- `outboundNavigations` 中所有含 `targetPageId` 的跳转必须在 `targets` 或 `sideEffects` 中覆盖；
- 所有 `method === "go"`（如 `router.go(-1)`）的跳转：**若模板有触发入口**，必须在 `userFlows` 步骤或 `sideEffects` 中覆盖；**若确为模板未绑定的死代码方法**，不要编造假交互流，直接在 `edgeCasesAndErrors` 中写明该方法名及「模板未绑定 / 不可达」。

#### 红线 8：4 个特殊边界页与 0-API 页交互判定规则
- `form__subFormList`（`F10`）：位于 `asyncRouterMap`（`src/router/index.js#L313-L321`），与白名单 `/subFormList`（`constant__subFormList`，`src/router/index.js#L266-L273`）同名且复用 `src/views/form/subFormList.vue`，但**不在 `whiteList` 内、必须登录**；须在 `routeAccessRules` 中明确对照两条完整路径的权限差异！
- `constant__activity`（`F10`）：Phase 3 唯一 `routeKind: "layout"` 页面（4 个 API），`routeKind` 必填 `"layout"`。
- **`column__pluginList`（`F03`）与 `constant__memberDashboardNew`（`F10`）不可留空 `userFlows`（巡检脚本强校验）**：
  - `column__pluginList` 虽无后端接口，但点击「场馆信息」（`@click="goPlugin"`, `pluginList.vue#L5`, `#L30-L41`）会读取 `getAuthorization()` 拼接 OAuth 授权 URL 并调用 `openWin(url)` 打开外部场馆授权页——**必写该点击交互流**（注意：严禁在叙述中出现明文 `client_secret`）；
  - `constant__memberDashboardNew` 首屏 `created()` 调用 `getSrc()` 拼接外部 `ai.goviewlink.com` iframe 地址，`mounted()`/`beforeDestroy()` 增删 `no-scrollbar-gutter` 类，点击全屏图标（`@click="fullToggle"`, `memberDashboard.vue#L5`, `#L38-L46`）调用 `screenfull.toggle()` 切换浏览器全屏（不支持时弹出「浏览器不能全屏」warning）——**必写该全屏交互流**。
- **其余 0-API 页通用规则**：0-API 绝不等价于无交互，编写前必须核对 `<template>` 事件绑定（`@click`/`@change` 等）及契约 `uiSemantics.triggers`，确认确无页内用户交互后才允许 `userFlows: []`。

---

## 五、可直接复制的 Worker 分发提示词模板（Copy-Paste Prompt）

向外部模型 / 子 Agent 分发任务时，直接替换下方 `<SHARD_ID>`、`<SUBSHARD_JSON>`、`<STAGING_DIR>` 即可：

```markdown
你正在执行 `d:\CodeToSummary\frontend-analyzer` 项目的 Phase 3 前端页面行为说明生成任务。

### 你的专属任务范围
- 所属主分片：`<SHARD_ID>`
- 本批次子分片清单：`out/llm-bundles/shards/phase3/subshards/<SUBSHARD_JSON>`
- 你的唯一允许写盘目录：`out/staging/<SHARD_ID>/`（每页写入 `out/staging/<SHARD_ID>/<pageId>.json`，UTF-8 无 BOM，indent=2）

### 严格边界与必读文件
1. **严禁修改** `../console-main/`、`../contract-analyzer/`、`out/pages/contracts/`、`out/pages/narratives/`、`scripts/`、`benchmark/` 下任何文件。
2. 开工前先读取以下参考文档：
   - `docs/03-frontend-behavior-narrative.schema.json`（强校验 Schema）
   - `docs/06-phase3-execution-guide.md` 第四节（8 条避坑红线）
   - 2 篇标杆范例：`out/pages/narratives/activitySet__ChamberActivityEdit.json` 与 `out/pages/narratives/user__MemberField.json`
3. 逐页读取 `out/llm-bundles/pages/<pageId>.json`：
   - 常规未截断页（`sliceTruncated === false`）直接基于脱敏后的 bundle 切片编写，**不要**无故直读原始 `.vue`（防止将已脱敏的硬编码凭据重新读入上下文）；仅当 `sliceTruncated === true` 时，**必须直接分段读取** `../console-main/console/<file>` 原始源码核实真实行号、条件表达式与调用顺序。
   - 每一条 `evidence`（`src/...#Lx-Ly`）必须真实存在于 `../console-main/console/` 且行号不越界。
   - 契约 `apiCalls[]` 中每一条已解析 `callId` 必须进入 `lifecycleInit` 或 `userFlows[].steps[].coveredCallIds`（绝不可用 `kind: "other"` 或页级 `SLICE_TRUNCATED` 豁免）。
   - 对 `asyncRouterMap` 且 `staticHidden: true` 但无 `adminPerm` / 无 `hardcodedHiddenOverrides` 的页面，严禁写“左侧菜单固定隐藏”，须说明由 `permission.js:42-44` 按后端 `res.path` 动态重算。
   - 四层权限正反语义不得写反（纯 Token 路由禁写“匿名/无需 Token”；非白名单需登录路由禁写“免登录”；`blocksDirectUrlByBackendMenu: false` 禁写“禁止 URL 直达”）。
   - `outboundNavigations` 中有 `targetPageId` 的跳转与 `method === "go"` 的返回跳转须在步骤/副作用中覆盖（确属未绑定死代码的在 `edgeCasesAndErrors` 中如实声明方法名及不可达）。

### 自检与交付验收（必须全部退出码 0 才可回报完成）
完成本批次全部 `<pageId>.json` 后，在 `d:\CodeToSummary\frontend-analyzer` 执行：
```powershell
python scripts/verify_frontend_narratives.py --shard out/llm-bundles/shards/phase3/subshards/<SUBSHARD_JSON> --staging out/staging/<SHARD_ID> --strict; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
python scripts/audit_phase3_shard.py --shard out/llm-bundles/shards/phase3/subshards/<SUBSHARD_JSON> --staging out/staging/<SHARD_ID> --strict; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
```
若整片 `<SHARD_ID>` 所有子分片均已落盘至 `out/staging/<SHARD_ID>/`，则执行整片精确核验（含零多余文件与语义巡检）：
```powershell
python scripts/verify_frontend_narratives.py --shard out/llm-bundles/shards/phase3/<SHARD_ID>.json --staging out/staging/<SHARD_ID> --exact-shard --strict; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
python scripts/audit_phase3_shard.py --shard out/llm-bundles/shards/phase3/<SHARD_ID>.json --staging out/staging/<SHARD_ID> --strict; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
```
回报时附上：完成页数、核验与语义巡检输出、`step_covered` 总数、遇到的任何 `SLICE_TRUNCATED`/诊断页或源码异常边界备注。
```

---

## 六、调度者合入流程、质量抽检与 Phase 3 退出门禁

### 6.1 单分片验收与幂等合入（每完成一个分片 `Fxx` 即可独立合入）

1. **机器硬门禁 + UTF-8 语义巡检复跑**（调度者独立复跑，均已固化为独立 `.py` 脚本，无 PowerShell 编码隐患）：
   ```powershell
   Set-Location 'd:\CodeToSummary\frontend-analyzer'
   python scripts/verify_frontend_narratives.py --shard out/llm-bundles/shards/phase3/<SHARD_ID>.json --staging out/staging/<SHARD_ID> --exact-shard --strict; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
   python scripts/audit_phase3_shard.py --shard out/llm-bundles/shards/phase3/<SHARD_ID>.json --staging out/staging/<SHARD_ID> --strict; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
   ```
   - `verify_frontend_narratives.py` 要求：`failed == 0`、`missing == 0`、`missingContracts == 0`、`extra == 0`、`conditionConflicts == 0`；
   - `audit_phase3_shard.py` 自动拦截 `MENU_FIXED_HIDDEN`、按分句与路由上下文识别的 `LOGIN_INVERTED`（放行 `/form/subFormList` 对照 `/subFormList` 的合法写法）、否定感知 `BACKEND_AUTH_INVERTED`、`MISSING_REQUIRED_USER_FLOW`（拦截 `column__pluginList` 与 `constant__memberDashboardNew` 留空 `userFlows`），并对其他有模板触发器却留空 `userFlows` 的页面打印 warning 供人工核实；
   - 并人工抽查每片 **2 页**（1 个 `COMPLEX` 最复杂页 + 1 个含条件门控或诊断页），核对首屏顺序、关键 `v-if`/`if` 逻辑符与 `backendAuthSummary`。

2. **断点可重试、冲突安全的幂等合入**：
   ```powershell
   python scripts/merge_phase3_shard.py --shard out/llm-bundles/shards/phase3/<SHARD_ID>.json --staging out/staging/<SHARD_ID>; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
   ```
   > `merge_phase3_shard.py` 会在写入前先严格核验暂存片并对所有目标文件做全量 SHA-256 预检：若因中途中断已有部分相同哈希文件在正式目录，自动跳过实现断点续合；若发现正式目录存在哈希不同的冲突文件，立即中止且零写入；合入后自动对正式目录复验整片。

### 6.2 Phase 3 全量退出门禁（10 个分片全部合入后一键 fail-fast 终审）

全部 `F01 ~ F10` 合入后，在 `frontend-analyzer/` 下直接运行独立终审脚本（任意一步非 0 立即中止，绝不会吞掉错误码）：

```powershell
Set-Location 'd:\CodeToSummary\frontend-analyzer'
python scripts/verify_phase3_exit.py; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
```

`verify_phase3_exit.py` 按顺序严格执行并校验以下 6 项：
1. `verify_frontend_narratives.py --scope all --strict --report out/reports/phase3-all-verification.json`（全量 **458/458** 严格核验）；
2. `render_frontend_docs.py`（重渲全量 458 篇含完整 64 位 `routeId` 与消费响应字段明细的 Markdown 及 22 域 `CATALOG.md`）；
3. **按 `router.json` 逐 `pageId` 完整性断言**：确认 458 份契约、458 份叙述、458 篇逐页 `.md`、22 份域 `CATALOG.md` 与 `README.md` 全部齐全；
4. 全套 4 份单元测试：`test_phase0.py`、`test_phase1.py`、`test_phase2_verifier.py`、`test_phase3_ops.py` 100% PASS；
5. Golden-30 严门禁：`evaluate_phase1_golden.py --strict` 与 `evaluate_phase2_l2.py --strict` 100% PASS；
6. **密码学只读源复核**：直接调用 `reconcile_backend_v1.compute_frontend_source_hash()` 比对 `out/api-index/reconciliation.json` 中锁定的 `console-main` 源码 SHA-256（解决未跟踪目录 `git status` 无法感知改动的问题），并检查 `contract-analyzer` 的 `git status` 为空。

达成后即可进入 **Phase 4**（冻结 `out/RELEASE-fe-v1.json` + 按需补充 Top-51 核心共享组件 `behaviorSummary` + Top-6 业务域跨页旅程与 RAG 联合评测）。
