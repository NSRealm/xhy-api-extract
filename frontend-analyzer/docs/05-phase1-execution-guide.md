# Phase 1 全量确定性提取与后端 v1 锁定对账 — 模型分发执行指南

> **适用对象**：接手实施 `frontend-analyzer` Phase 1 的外部大模型、编码 Agent 或多 Worker 并行团队。  
> **工作区根目录**：`e:\CodeToSummary\frontend-analyzer`（PowerShell 5.1，Node `v26.14.0`，Python `3.14.5`）  
> **前置基线（Phase 0 已通过 5/5 门禁）**：
> - `out/ir/phase0-smoke.json`：847 `.vue`（含 1 个 `<script setup>`）+ 184 `.js`，`@vue/compiler-sfc@2.7.16` + `@babel/parser` 解析 **`parseErrors = 0`**
> - `out/ir/router.json`：**458 条路由**（`page: 423`, `layout: 25`, `redirect: 10`, `unresolvedPageComponents: 0`, `warnings: 0`）
> - `out/ir/api-modules.json`：**86 文件 / 1,995 函数导出 / 1,988 HTTP 调用（99.65%，0 错）**
> - **权威参考文档**（开工前必读）：
>   - 架构与对齐规则：[00-architecture-and-alignment.md](00-architecture-and-alignment.md)
>   - 路由页面契约 Schema：[01-frontend-page-contract.schema.json](01-frontend-page-contract.schema.json)
>   - 共享业务组件 Schema：[02-frontend-shared-component-contract.schema.json](02-frontend-shared-component-contract.schema.json)
>   - 行为说明 Schema：[03-frontend-behavior-narrative.schema.json](03-frontend-behavior-narrative.schema.json)
>   - 总计划与门禁标准：[04-implementation-and-pilot-plan.md](04-implementation-and-pilot-plan.md)

---

## 一、不可违背的铁律（Hard Guardrails）

1. **严格只读边界**：**严禁修改** `../console-main/console/` 下任何文件，**严禁修改** `../contract-analyzer/` 下任何文件（包括 `latest.json` 与 `RELEASE-v1.json`）。所有新代码与产物必须落在 `e:\CodeToSummary\frontend-analyzer\` 内。
2. **Phase 1 零 LLM 调用**：本阶段全部产物必须由确定性 AST 提取与 Python 对账脚本产出，保证同输入重复执行 100% 字节/结构可复现。
3. **严格遵守 3 条防过度设计红线**：
   - **红线 1（响应字段）**：**不做**通用 JS 对象展开/重命名/多分支别名符号引擎。直连访问（`res.data.x` / `resFn` 解包后 `data.x`）自动提取并标 `traceableToRaw: true`；对已知 API 后处理转换（当前全仓仅 `flattenActivityDetailVo` 1 处）读 `rules/response-transform-mappings.json` 映射；其余未纳管转换标 `traceableToRaw: false` 并排除出接口响应覆盖统计。
   - **红线 2（共享组件）**：**不做**跨组件 props 响应式值求解。向上归并共享组件 API 边时，保留组件内局部 `invocationGuard` 文本与变体明细，静态不可判定父页入参时标 `conditional` / `candidate`。
   - **红线 3（后端哈希校验）**：默认按 `RELEASE-v1.json` 锁定快照校验 `manifest.json` 与 7 个服务 `index.json` 的 SHA-256（秒级完成）；4,186 个单路由文件哈希复核仅通过可选参数 `--verify-backend-deep` 触发。
4. **Windows PowerShell 5.1 规范**：所有脚本默认 UTF-8 读写（`encoding="utf-8"`），路径拼接使用 `pathlib.Path` / POSIX 相对路径（`src/...`），JSON 内所有文件路径与 `evidence` 统一使用正斜杠 `/`。

---

## 二、工作包拆解（W1 ~ W5，支持串行或无冲突并行分发）

Phase 1 按清晰的数据流切分为 **5 个独立工作包**，文件归属互斥，可分派给不同模型/Worker 接力或并行开发：

```text
[Phase 0 IR: router.json, api-modules.json]
        │
        ├─► W1: parse_sfc.js + parse_js_modules.js  ──► out/ir/sfc-facts.json, js-modules.json
        │                                                       │
        └───────────────────────────► W2: build_dependency_graph.js ──► out/ir/dependency-graph.json
                                                                        │
[Backend RELEASE-v1.json + Snapshot] ──► W3: reconcile_backend_v1.py ──► out/api-index/*, out/consumer-fields/*
                                                                        │
                                         W4: build_page_contracts.py + build_domain_nav_graph.py + run_phase1.py
                                             ──► out/pages/contracts/*, out/pages/narratives/(auto), out/components/*, out/domains/*
                                                                        │
                                         W5: benchmark/golden-30/deterministic-gt.json + evaluate_phase1_golden.py + test_phase1.py
```

| 工作包 | 独占写盘文件 | 依赖输入 | 建议角色 |
| :---: | --- | --- | --- |
| **W1** | `extractor/src/parse_sfc.js`<br>`extractor/src/parse_js_modules.js` | `extractor/src/common.js`<br>`extractor/src/parse_api_modules.js` | Node / Vue AST 专家 |
| **W2** | `extractor/src/build_dependency_graph.js` | `out/ir/router.json`, `api-modules.json`, `sfc-facts.json`, `js-modules.json` | 图构建 / 静态分析专家 |
| **W3** | `scripts/reconcile_backend_v1.py` | `out/ir/dependency-graph.json`, `api-modules.json`, `rules/*`, `../contract-analyzer/out/RELEASE-v1.json` | Python 对账 / 契约专家 |
| **W4** | `scripts/build_page_contracts.py`<br>`scripts/build_domain_nav_graph.py`<br>`scripts/run_phase1.py` | W1~W3 产物 + `docs/01~03*.schema.json` + `../contract-analyzer/scripts/offline_schema.py` | Python 管线 / Schema 专家 |
| **W5** | `benchmark/golden-30/deterministic-gt.json`<br>`benchmark/evaluate_phase1_golden.py`<br>`benchmark/tests/test_phase1.py` | `out/ir/router.json` + W3/W4 全量产出 | 测试与评测专家（建议独立模型交叉审验） |

> **并行提示**：W1、W3（先写好后端快照加载与对账核心函数）、W5（先基于源码核定 Golden-30 确定性真值 `deterministic-gt.json`）三者**可以同时启动**；待 W1 产 IR 后 W2 接力，最后 W3/W4/W5 联调验收。

---

## 三、各工作包详细实现规格

### 工作包 W1：全量 SFC 与 JS 模块静态事实提取

**目标文件**：
- `extractor/src/parse_sfc.js` → 输出 `out/ir/sfc-facts.json`（覆盖全部 847 个 `.vue`）
- `extractor/src/parse_js_modules.js` → 输出 `out/ir/js-modules.json`（覆盖 `src/common/**`、`src/store/**`、`src/utils/**`、`src/views/**/constants/*.js` 等非 `api/` 非 `router/` 的 `.js`）

#### W1.1 Vue 2.7 SFC 解析注意事项（必须复用 Phase 0 经验）
- 使用 `@vue/compiler-sfc@2.7.16` 的 `sfc.parse({ source, filename, needMap: false })`；
- 必须沿用 `parse_all_smoke.js` 中的 `VOID_TAG_WARNING_RE` 过滤 Vue 2.7 SFC 分块器对 HTML 空标签（`<img>`/`<br>`/`<input>`/`<source>` 等）的伪告警；
- 调用 `sfc.compileTemplate({ source: descriptor.template.content, filename, isProduction: false })` 获取 `compiled.ast`（Vue 2 模板 AST）；
- **行号换算（关键！）**：`<script>` / `<script setup>` / `<template>` 块在原 `.vue` 文件中存在起始行偏移！必须使用 `descriptor.script.loc.start.line - 1`（或计算 `source.slice(0, block.start).split('\n').length - 1`）作为 `lineOffset` 传给 `common.js` 的 `makeEvidence(relPath, loc, lineOffset)`，确保所有 `file#Lx-Ly` 行号与 `.vue` 原文件 100% 精确对齐；
- 兼容 `src` 下唯一 1 个 `<script setup>` 文件（同时检查 `descriptor.script` 与 `descriptor.scriptSetup`）。

#### W1.2 `<template>` 必须提取的交互语义（忽略纯 CSS/样式）
遍历 `compiled.ast` 节点，提取以下 6 项：
1. **`triggers`**：带 `@click` / `@submit` / `@change` / `@command` / `@confirm` 等事件绑定的元素（重点 `el-button`、`el-dropdown-item`、`el-popconfirm`、带点击事件的文本/图标）：
   - `{ label, event, handler, guardExpr, evidence }`（`label` 提取元素子节点静态文案或 `title`/`content` 属性；`guardExpr` 向上回溯最近 2 层祖先的 `v-if`/`v-show`/`:disabled` 表达式）。
2. **`inlineTemplateGuards`**：含权限/版本/特性/角色关键词（`$hasOverseas`, `$independentBranch`, `$memberTypeExist`, `productLevel`, `branchId`, `adminPerm`, `haveBranch`, `role`, `auth`, `status`）的 `v-if` / `v-show` / `:disabled` 表达式及其绑定元素摘要。
3. **`mountedComponents`**：模板中挂载的非原生、非 `el-*` 组件标签（含 kebab-case ↔ PascalCase 归一化），记录 `{ tagName, refName, propsPassed: [...], eventsBound: [...], guardExpr, evidence }`。
4. **`tableColumnProps`**：`<el-table-column prop="xxx" label="yyy">` 列表（供消费侧响应字段辅助定位）。
5. **`inlineEnums`**：
   - `<el-option label="xxx" :value="1">` / `<el-radio :label="1">xxx</el-radio>` 聚合（按父级 `el-select`/`el-radio-group` 的 `v-model` 作为 `fieldHint`）；
   - 带明显 `status === 1` / `type == 2` 等 `v-if` + 静态中文文本的 `<el-tag>` / `<span>`。
6. **`routerLinks`**：`<router-link :to="...">`（转入 `outboundNavigations`）。

#### W1.3 `<script>` 必须提取的确定性事实
使用 `common.js` 的 `parseJs` + `@babel/traverse` 提取：
1. **`imports`**：解析所有 `import` 到相对仓库路径（调用 `resolveImportPath`），区分：API 导入（`src/api/*.js`）、组件导入（`.vue`）、Mixin 导入、常量/工具导入。
2. **`optionsMeta`**：`name`、`mixins`（解析后的文件路径列表）、`components`（局部注册表 `{ tagOrKey -> resolvedFile }`）、`props`（名称/类型/required/default 摘要）、`emits`（所有 `this.$emit('evt', ...)` 含行号）。
3. **`routeInputs`**：`this.$route.query.xxx`、`this.$route.params.xxx`（含解构 `const { id, type } = this.$route.query`）。
4. **`apiCallSites`**（**核心，必须支持同接口多调用点**）：
   - 为每一处调用生成唯一 `localCallKey`（如 `${methodOrHook}__${apiName}__L${line}`）；
   - 必须识别以下 4 种调用形态：
     - **直接调用导入的 API 函数**：`activityDetail(params, this.id)`；
     - **被 `http.resFn(...)` / `this.$http.resFn(...)` 包裹**：穿透内层调用，置 `unwrappedByResFn: true`；
     - **被 `RequestCacheDecorator(apiFn, ...)` 包裹**：追踪返回值变量并在调用该包装函数时还原为 `apiFn`，置 `cachedByDecorator: true`；
     - **非 `src/api` 直调 HTTP（全仓 41 处）**：复调 `parse_api_modules.js` 导出的 `parseHttpCallFromNode(...)`，标记 `callStyle: "direct_http"`；特别支持 `certAutoForNode.vue` 中的局部 URL 拼接辅助函数（如 `certAutoForNodeApiUrl('/cert/certDetail')` → 解析函数体内 `${config.cert_auto_for_node_java_base}/server${p}`！）。
   - **局部调用守卫（`invocationGuard`）**：检查当前方法体内位于该调用点之前的 `if (...) return ...` 早退语句或直接包裹该调用点的 `if (...)` 条件（最多拼接最近 2 条，限制 ≤ 180 字符；如 `activityAgenda.vue:690` 的 `if (!this.agendaObj.aId) return this.moveActivityWebHandle(path)`）。**遵守红线 2：不做跨文件值求解**。
   - **实参常量收集（`literalArgs`）**：记录传给 API 函数的字符串/数字字面量实参，以及当前方法被 `<template>` 调用时传入的字面量实参（如 `@click="move('Up')"`、`@click="move('Down')"` → 供 W2 展开 `agendaMove(params, type)` 的有限后缀枚举！）。
   - **`requestFieldsPassed`**：若首个参数是对象字面量 `{ shId: ..., activityId: ... }` 或 `const params = { ... }`，提取顶层键名列表（支持一级局部对象变量追溯）。
   - **`responseFieldsConsumed`**：追踪 `const res = await apiFn(...)` / `apiFn(...).then(res => ...)` 之后在同一方法体内对 `res.data.xxx`（或 `resFn` 解包后 `data.xxx`、`res = res.data || {}; res.xxx`）的属性访问链，记录 `{ accessedPath, isAfterApiPostTransform, evidence }`。
5. **`refMethodCalls`**：`this.$refs.xxx.open(...)` / `this.$refs['xxx']?.openTagBox(...)`（提取 `refName`、`methodName`、所在方法、行号）。
6. **`globalDrawerCalls`**：`this.drawerOpen({ type: 'toMember' | 'toUser' | 'toDepart', ... })`（提取 `drawerType` 与行号）。
7. **`outboundNavigations`**：`this.$router.push/replace/resolve/go(...)`、`router.push(...)`、`window.open(...)`，提取 `method`、`targetRaw`（path/name 字符串）、`queryKeysPassed`、`triggerMethod`、行号。
8. **`stateAndStorage`**：`$store.state/getters` + `mapState/mapGetters`（`vuexReads`）；`$store.commit/dispatch` + `mapMutations/mapActions`（`vuexWrites`）；`localStorage`/`sessionStorage`/`getLocal`/`setLocal`/`xhyStorage`（`storageReads`/`storageWrites`）；`$bus.$emit/$on`（`busEmits`/`busListens`）。
9. **`formValidationRules`**：`data()` 中 `rules: { field: [...] }` 字段名与规则摘要（如 `required, message="请输入活动名称"`）。
10. **`externalCapabilities`**：识别 `cosUploadFile`/COS SDK（`cos_upload`）、`file_upload_excel`/导入（`excel_import`）、`file-saver`/导出接口/blob 下载（`file_export`）、`vue-ueditor-wrap`/`wangeditor`（`rich_editor`）、`htmlPdf`/`print`/`window.print`（`print_or_pdf`）、二维码（`qrcode`）、`clipboard`（`clipboard`）、`setInterval`/`setTimeout` 轮询（`timer`）。
11. **`scriptFeatureFlags`**：脚本中读取 `$hasOverseas`、`$independentBranch`、`$memberTypeExist`、`productLevel`、`branchId`、`getCurrentAdminLevel` 的位置与行号。

#### W1.4 `parse_js_modules.js` 输出要点
对 `src/common/**`、`src/store/**`、`src/utils/**` 及 `src/views/**/constants/*.js` 提取：
- Mixin 文件的 `apiCallSites`、`components`、`methods`、`stateAndStorage`（重点：`requestDataMixins.js`、`tableMixins.js`、`pageStateMixin.js`、`voteLaunchMixin.js`、`commonMixins.js`）；
- Store 模块的 `actions` 内调用的 `apiCallSites`（已知 `store` 内有 2 处调接口，如 `ChamberDetail`、`BranchList`）；
- `constants/*.js` 中导出的静态数组/对象枚举表（如 `[{ value: 1, label: '...' }]`），汇总供 UI 枚举字典使用。

---

### 工作包 W2：依赖图、组件归属划分与闭包构建

**目标文件**：`extractor/src/build_dependency_graph.js` → 输出 `out/ir/dependency-graph.json`

#### W2.1 组件归属判定（确定性规则，对应 Doc 00 §4.2）
1. 从 `router.json` 全部 `routeKind === "page"` 的 `componentFile` 出发，递归遍历 `sfc-facts.json` 中的 `mountedComponents` + `components` + `mixinsApplied` + `globalDrawerCalls`（检测循环引用，最大深度设 8，超深记录 `CLOSURE_DEPTH_TRUNCATED`）。
2. 计算每个非路由 `.vue` 组件的被引用页面集合 `referencedByPages`：
   - **独立共享业务组件（生成 `02` Schema 契约卡）** 满足任一条件：
     - 位于 `src/components/**` 且（内部直接/间接有 `apiCallSites` **或** `referencedByPages.length >= 2`）；
     - 属于全局 Mixin 注入组件（`src/components/xhyDrawer/memberDrawer.vue`、`userDrawer.vue`、`departDrawer.vue`）；
     - 位于 `src/views/**` 且非路由入口且 `referencedByPages.length >= 3`。
   - **页面专属子组件（折叠进父 `pageId`）**：位于 `src/views/**`、非路由入口且未命中上述共享条件的子组件/弹窗。其 `apiCallSites`、`uiSemantics`、`outboundNavigations`、`stateAndStorage` 直接折叠进所属 `pageId`，并在每条 `apiCall` 上记录 `viaFoldedSubComponent: "<relFile>"`。
3. **共享组件引用关系保留**：
   - 页面不重复展平共享组件内部细节，而是在 `sharedComponentsReferenced` 记录 `{ componentId, filePath, tagName, refMethodsCalled, impactCertainty, evidence }`；
   - 共享组件契约卡在 `referencedByPages` 记录 `{ pageId, viaGlobalMixin, triggerHint, invocationChain, impactCertainty, evidence }`；
   - `impactCertainty` 判定规则（遵守红线 2）：若页面无条件挂载且组件内调用无 `invocationGuard` → `confirmed`；若挂载带 `v-if`/经事件打开或组件内调用带 `invocationGuard` → `conditional`；若动态组件 `<component :is="...">` 或未知入口 → `candidate`。

#### W2.2 全局唯一 `callId` 分配与有限后缀枚举展开
1. **全局唯一 `callId` 命名规范**：
   - 页面调用点：`f"{pageId}__c{seq:03d}__{shortName}"`（按文件与行号稳定排序，保证多次重跑 ID 完全一致！）；
   - 共享组件调用点：`f"{componentId}__c{seq:03d}__{shortName}"`；
   - 示例：`activitySignList.vue` L1235 与 L2771 两处调用 `activityDetail` 必须产出**两个不同 `callId`**，且 `invokedFrom.methodOrHook` 分别为 `getActivityDetail`（`triggerLabel: "初始化"`）与 `openPassCardDialog`（`triggerLabel: "通行证设置"`）。
2. **有限后缀枚举展开（`suffix_concat`）**：
   - 对 `api-modules.json` 中 5 个 `suffix_concat` 导出（如 `agendaMove(params, type)` -> `/admin/activity/agenda_move{*}`），检查调用点所在文件内调用 `move('Up')` / `move('Down')` 等字面量实参（单文件内向上追 1 层方法调用即可），将已知后缀展开为 `expandedVariants: [{ variantKey: "Up", candidatePath: "/admin/activity/agenda_moveUp" }, { variantKey: "Down", candidatePath: "/admin/activity/agenda_moveDown" }]`；若存在非常量实参调用点，附诊断 `DYNAMIC_URL_PARTIAL`。

---

### 工作包 W3：后端 v1 锁定对账与四大联动资产

**目标文件**：`scripts/reconcile_backend_v1.py`

#### W3.1 后端快照锁定与校验（严禁直接信任 `latest.json`）
已实查后端冻结目录结构（`e:\CodeToSummary\contract-analyzer\out\`）：
1. 读取 `../contract-analyzer/out/RELEASE-v1.json` → 取 `publicHttpContract.snapshot`（当前为 `58a58908db71054092c56811f588a9467e19b57b5fae68db74dc34d9dffc7e02`）与 `release`（`v1.0.0`）。
2. 定位快照目录 `../contract-analyzer/out/http-contracts/snapshots/<snapshot>/`：
   - 计算 `manifest.json` 原始字节的 SHA-256，必须严格等于 `<snapshot>`；
   - 遍历 `manifest["services"]`（7 个微服务：`xhy-api`、`xhy-declare-service`、`xhy-es`、`xhy-info-service`、`xhy-open-api`、`xhy-resource-service`、`xhy-super-admin`），校验每个 `<svc>/index.json` 的 SHA-256 必须等于 `manifest["services"][svc]["sha256"]`；
   - 仅当 CLI 传入 `--verify-backend-deep` 时，额外校验 4,186 个 `<svc>/routes/<routeId>.json` 的 SHA-256（遵守红线 3）。
3. **后端索引精确字段（已实测）**：
   - `<svc>/index.json` 结构：`{ "module": "xhy-api", "applicationName": "xhy-api", "routes": [ { "routeId": "...", "methods": ["GET"], "pathTemplate": "/...", "status": "PARTIAL", "file": "routes/<routeId>.json", "sha256": "..." } ] }`；
   - 按需延迟读取匹配到的单路由 JSON（`<svc>/<entry["file"]>`），读取 `request.mediaTypes`、`request.inputs`（核对必填参）与 `security`（填充 `backendAuthRef`）。
4. **前端源码版本指纹（`frontendCommitOrHash`）**：
   - 计算 `console-main/console/src/**` + `package-lock.json` + `.env.prod` 所有文件相对路径与内容字节的确定性 SHA-256（若为 Git 仓同时记录 commit），写入 `sourceSnapshot.frontendCommitOrHash`（格式 `sha256:<hex>`）。

#### W3.2 路径与方法匹配算法
对每条前端 `apiCall`（含页面直接调用、折叠子组件调用、共享组件调用，以及 86 个 `src/api/*.js` 全量导出）：
1. **外部判定**：`effectiveRequest.baseUrlSource == "explicit_absolute_url"` → `status = "EXTERNAL"`；
2. **动态不可解析**：`normalizedPath is None` → `status = "UNRESOLVED_DYNAMIC_URL"`（并生成 `diagnosticId`）；
3. **精确匹配（`MATCHED_EXACT`）**：忽略末尾斜杠，与后端 `pathTemplate` 完全一致；
4. **模板匹配（`MATCHED_TEMPLATE`）**：将前端 `{*}` 与后端 `{paramName}` 均归一化为段级通配符 `{*}`，要求段数一致且所有静态段完全相等（例如前端 `/qr/v2/status/{*}` 精确命中后端 `POST /qr/v2/status/{ticket}` `fc251572d0ac7e7fe73bc0ac1accf8d0ae4afc78cce7822634acfff2069774eb`；前端 `/admin/activity/{*}/detailV3` 命中后端 `/admin/activity/{id}/detailV3`）；
5. **变体展开匹配（`MATCHED_ENUM_EXPANDED`）**：对 `expandedVariants` 中每个 `candidatePath` 分别执行步骤 3~4，结果写入 `backendMatch.resolvedVariants[]`，并汇总顶层 `routeIds` / `services`；
6. **方法与 Content-Type 漂移检测**：
   - 若路径命中多条后端路由，优先按 `effectiveRequest.httpMethod` 过滤；
   - 若路径命中但方法不匹配，记录匹配路由并附加 `driftFlags: ["METHOD_MISMATCH"]`；
   - 若后端 `request.mediaTypes` 要求 `application/json`（或含 `@RequestBody` body 参数）而前端用 `application/x-www-form-urlencoded`（反之亦然），附加 `CONTENT_TYPE_MISMATCH`；
   - 必填入参核对：比对后端 `request.inputs` 中 `required == true` 且非 header/path 的字段，扣除 `axios.js` 自动注入的 `shId`、`branchId`；仅当 `requestFieldsPassed` 非空且明确静态构造字面量时检查缺参，标记 `REQUIRED_PARAM_MISSING`（避免动态传参误报）；
7. **未匹配**：路径在 7 个后端服务 4,186 条路由中均无命中 → `UNMATCHED_FRONTEND_ONLY`。

#### W3.3 消费侧响应字段溯源（遵守红线 1）
读取 `rules/response-transform-mappings.json`：
- 若 `apiCall.postTransformFn` 为 `null`（直连响应）：每条 `res.data.xxx` 设为 `rawResponsePath = "data.xxx"`, `viewFieldPath = "xxx"`, `traceableToRaw = True`；
- 若命中声明式映射表（如 `flattenActivityDetailVo`）：
  - 命中 `explicitFieldMappings`（如 `registrationBeginsTime`）→ `rawResponsePath = "data.signUpInfo.startTime"`, `transformRef = "activityEditConstants.js#flattenActivityDetailVo"`, `transformCondition = t["condition"]`, `traceableToRaw = True`；
  - 未命中显式映射、属 `spreadSources` 模糊展开（无法确定来自 `activity` 还是 `signUpInfo`）或未纳管的转换函数 → `rawResponsePath = None`, `traceableToRaw = False`（并在需要时记 `UNTRACEABLE_RESPONSE_TRANSFORM` 诊断）；
- **统计隔离**：`out/consumer-fields/consumer-response-fields.json` 按 `backendRouteId` 聚合字段时，**只纳入 `traceableToRaw == True` 且 `rawResponsePath is not None` 的字段**，同时单列 `excludedUntraceableCount` 供审计。

#### W3.4 W3 必须产出的 4 份资产
1. `out/api-index/frontend-backend-links.json`：
   - `sourceSnapshot`（锁定后端版本 + 前端指纹）
   - `pageToBackend`：`{ pageId -> [ { callId, apiExportRef, viaComponent, invocationChain, triggerLabel, invocationGuard, variantKey, backendRouteId, service, matchStatus, matchCertainty } ] }`
   - `backendToFrontend`：`{ backendRouteId -> [ { pageId, menuTrail, componentFile, callId, viaComponent, invocationChain, triggerLabel, invocationGuard, variantKey, matchCertainty, requestFieldsPassed, traceableResponsePaths } ] }`（共享组件的边自动向上归并到所有引用页面，并保留 `viaComponent` + `invocationGuard` + `matchCertainty`！）
2. `out/api-index/reconciliation.json` 与 `out/api-index/reconciliation.md`：
   - 死 API 封装清单（`src/api/*.js` 导出但全仓零引用，包含 4 个 `ByInnerUrl`）；
   - 前端悬空调用（`UNMATCHED_FRONTEND_ONLY`）、未解析动态 URL（`UNRESOLVED_DYNAMIC_URL`）、外部调用（`EXTERNAL`）；
   - 契约漂移清单（`METHOD_MISMATCH`、`CONTENT_TYPE_MISMATCH`、`REQUIRED_PARAM_MISSING`）；
   - 后端 `/admin/*` 未被 `console-main` 覆盖数量统计（信息项）。
3. `out/consumer-fields/consumer-response-fields.json`（按 `backendRouteId` 聚合 `traceableToRaw == True` 的消费字段及引用页面/证据）。
4. `out/consumer-fields/ui-enum-dictionary.json`（汇总 `<template>` 与 `constants/*.js` 抽取的枚举文案字典）。

---

### 工作包 W4：契约组装、重定向自动生成、域导航图与 Schema 强校验

**目标文件**：
- `scripts/build_page_contracts.py`
- `scripts/build_domain_nav_graph.py`
- `scripts/run_phase1.py`（串联 Phase 0 + W1 + W2 + W3 + W4 的一键入口）

#### W4.1 关键产出与离线 `jschon` 强校验
1. **逐路由页面契约**：生成全部 **458 份** `out/pages/contracts/<pageId>.json`，逐份调用 `../contract-analyzer/scripts/offline_schema.py` 的 `offline_validator()` 强校验 `docs/01-frontend-page-contract.schema.json`（失败即报错终止）。
   - 四层权限严格按 `permission.js` 填充：
     - `menuVisibility.controlledByBackendMenuPath`：`asyncRouterMap` 且无 `adminPermLevel` 时为 `true`；
     - `routeAccessGuard.blocksDirectUrlByBackendMenu`：固定 `false`（`addRoutes` 全量注册，`beforeEach` 不按 `res.path` 拦 URL）；
     - `routeAccessGuard.adminPermGuardLevel`：取 `router.json` 的 `inheritedAdminPermLevel`（如 `set__fieldPool` 为 `3`）。
   - 复杂度分级：
     - `redirect` / 纯容器 `layout` / 0 API 且 0 跳转 → `TRIVIAL`；
     - `apiCalls >= 6` 或 `foldedLocalSubComponents >= 3` 或 `outboundNavigations >= 4` → `COMPLEX`；
     - `apiCalls` 2~5 或含共享组件/多权限门控 → `BRANCHED`；
     - 其余 → `SIMPLE_CRUD`。
2. **纯重定向与纯容器布局自动生成行为说明**：
   - 对全部 `routeKind == "redirect"`（10 条，含 `activitySet__defaultSignForm` 与 4 条 `legacyCommonPaths`）及纯容器 `layout`（无自身业务逻辑的 `Home.vue` 壳路由），自动生成 `out/pages/narratives/<pageId>.json`（`generationMode: "deterministic_auto"`, `userFlows: []`），并强校验 `docs/03-frontend-behavior-narrative.schema.json`。
3. **共享业务组件契约卡**：
   - 生成全部共享组件契约 `out/components/<componentId>.json`，强校验 `docs/02-frontend-shared-component-contract.schema.json`，并渲染简洁索引 `out/components/CATALOG.md`。
4. **一级菜单域导航图与总索引**：
   - `build_domain_nav_graph.py` 为 21 个 `asyncRouterMap` 一级域 + `constant` 生成 `out/domains/<domain>/nav-graph.json`（节点=路由、边=`outboundNavigations` 跨页跳转，含入度/出度与外部跳转）和 `out/domains/<domain>/INDEX.md`，汇总 `out/domains/README.md`。

---

### 工作包 W5：Golden-30 确定性真值锁定与 Phase 1 门禁评测

**目标文件**：
- `benchmark/golden-30/deterministic-gt.json`（**必须在 Phase 1 退出前锁定**）
- `benchmark/evaluate_phase1_golden.py`（输出 `out/reports/phase1-golden-eval.json` & `.md`）
- `benchmark/tests/test_phase1.py`

#### W5.1 已核实的 Golden-30 锚点清单（Pilot-20 + Cross-Domain Canary-10）
以下 `pageId` 均已直接从 `out/ir/router.json` 核实真实存在，W5 只需按分组补齐至精确 30 个并人工核对源码写定确定性真值：

- **Pilot-20（全部位于 `activitySet` + `user`，共 20 页）**：
  - 必含锚点（已核实）：
    1. `activitySet__ChamberActivity`（活动列表）
    2. `activitySet__ChamberActivityEdit`（超复杂活动编辑：`detailV3` + `flattenActivityDetailVo` + 共享 `activityAgenda.vue`）
    3. `activitySet__ActivitySignList`（双 `activityDetail` 调用点：L1235 初始化 + L2771 通行证弹窗）
    4. `activitySet__activityAudit`（活动审核）
    5. `activitySet__defaultSignForm`（纯重定向 `redirect -> /activitySet/activitySettingTemplateList`）
    6. `activitySet__activityEditLive`（`permission.js` 硬编码隐藏子路由）
    7. `user__MemberList`（高频列表 Mixin + `memberDrawer` + `$memberTypeExist` / `$hasOverseas` / `branchId`）
    8. `user__MemberAdd`（新增会员表单）
    9. `user__memberView`（会员详情）
    10. `user__JoinReview`（入会审核）
    11. `user__auditMemberChange`（会员变更审核）
  - 其余 9 页从 `activitySet`（总 76 条）与 `user`（总 59 条）按分层均衡补齐（覆盖导入导出、投票 `ActivityVote`、字段设置 `MemberField`、角色 `roleList`、会籍 `MemberNo` 等，确保 20 页全部在两域内）。
- **Cross-Domain Canary-10（全部为 `router/index.js` 真实注册路由，精确 10 页）**：
  1. `constant__login`（`/login` — 必验 `VUE_APP_QR_URL` 静态 `POST /qr/v2/ticket` + 动态 `POST /qr/v2/status/{ticket}`）
  2. `constant__subFormList`（`/subFormList` — 替换不存在路由 `/printf`，白名单入口）
  3. `constant__member__view__iframe`（`/member-view-iframe` — 白名单 + `consoleH5` iframe）
  4. `constant__audit__user__iframe`（`/audit-user-iframe` — 白名单 + `consoleH5` iframe）
  5. `constant__certAutoForNode`（`/certAutoForNode` — 必验 `/server/cert/certDetail`、`genCertQrCode`、`getCertLevelPages` 三条 `/server` 直连路由）
  6. 1 个含非 `src/api` 直调 `$http` 或 `config.resource_url` 的域外页（从 W1 IR 中选取真实存在调用的路由）
  7. `constant__dashboard__home`（`/dashboard/home` — 首页看板）
  8. `constant__memberDashboardNew`（`/memberDashboardNew` — 独立会员看板）
  9. `stat__operations`（`/stat/operations` — 统计只读页）
  10. `set__fieldPool`（`/set/fieldPool` — 全仓唯一 `meta.adminPerm = 3` 路由直达拦截页）

#### W5.2 `deterministic-gt.json` 单页真值结构
每页人工核定源码后记录（Phase 1 不写 L2 行为叙述断言，L2 留至 Phase 2）：
```json
{
  "pageId": "activitySet__ActivitySignList",
  "group": "pilot-20",
  "routeKind": "page",
  "expectedRedirectTarget": null,
  "expectedPermissions": {
    "isWhiteList": false,
    "blocksDirectUrlByBackendMenu": false,
    "adminPermGuardLevel": null
  },
  "expectedCallSites": [
    {
      "file": "src/views/activity/activityList/sign/activitySignList.vue",
      "line": 1235,
      "apiExportRef": "src/api/activity.js#activityDetail",
      "expectedRouteIds": ["<真实后端 routeId>"],
      "expectUnresolved": false
    },
    {
      "file": "src/views/activity/activityList/sign/activitySignList.vue",
      "line": 2771,
      "apiExportRef": "src/api/activity.js#activityDetail",
      "expectedRouteIds": ["<真实后端 routeId>"],
      "expectUnresolved": false
    }
  ]
}
```

#### W5.3 `evaluate_phase1_golden.py` 必须输出的三元组指标
分别公布 **Pilot-20**、**Canary-10** 与 **Golden-30 合计** 的：
1. **API 调用点召回率（Call-site Recall）**：`matchedCallSites / totalExpectedCallSites`（门槛 **≥ 95%**）
2. **`routeId` 对账精确率（Precision）与召回率（Recall）**：在预测出的 `(callSite, routeId)` 集合 vs 真值集合上计算（门槛 **Precision ≥ 98%**、**Recall ≥ 90%**）
3. **未解析率（Unresolved Rate）**：`unresolvedCalls / totalNonExternalCalls` 及按原因分类计数（`UNRESOLVED_DYNAMIC_URL` / `UNMATCHED_FRONTEND_ONLY` / `EXTERNAL`）

---

## 四、Phase 1 验收门禁与一键复验命令

全部工作包合并后，必须在 PowerShell 5.1 中依次执行以下命令且**全部退出码为 0**：

```powershell
# 1) 一键跑通 Phase 0 + Phase 1 全量确定性提取、锁定后端 v1 对账与契约组装
python e:\CodeToSummary\frontend-analyzer\scripts\run_phase1.py

# 2) 复验 Phase 0 回归不退化
python e:\CodeToSummary\frontend-analyzer\benchmark\tests\test_phase0.py

# 3) 执行 Phase 1 全量门禁单测（含 jschon 100% 契约/组件/自动叙述强校验 + 核心样本断言）
python e:\CodeToSummary\frontend-analyzer\benchmark\tests\test_phase1.py

# 4) 执行 Golden-30 确定性真值三元组评测（须满足 Call-site Recall >= 95%, routeId Precision >= 98%, Recall >= 90%）
python e:\CodeToSummary\frontend-analyzer\benchmark\evaluate_phase1_golden.py --strict

# 5) 只读边界复核（确认 console-main 与 contract-analyzer 零新增修改）
git -C e:\CodeToSummary status --short -- console-main contract-analyzer
```

### `test_phase1.py` 必含硬断言清单（缺一不可）
- [ ] 全量 458 份 `out/pages/contracts/*.json` 100% 通过离线 `jschon` 校验 `01-frontend-page-contract.schema.json`；
- [ ] 全量共享组件 `out/components/*.json` 100% 通过离线 `jschon` 校验 `02-frontend-shared-component-contract.schema.json`；
- [ ] 全部 `redirect`（10 条）与纯容器 `layout` 自动生成的 `out/pages/narratives/*.json` 100% 通过 `03-frontend-behavior-narrative.schema.json`；
- [ ] `constant__login`：`getQrV2Ticket` 命中 `POST /qr/v2/ticket`（`f45992b9...`），`qrV2Status` 命中 `POST /qr/v2/status/{ticket}`（`fc251572...`），均非 `EXTERNAL`；
- [ ] `constant__certAutoForNode`：三条 `/server/cert/*` 直连调用全部命中冻结 `xhy-api` 对应 `routeId`；
- [ ] `activitySet__ActivitySignList`：`apiCalls` 中存在 **2 条不同 `callId`** 对应 `activityDetail`（L1235 与 L2771）；
- [ ] 共享组件 `activityAgenda.vue`：`agendaMove` 保留 `invocationGuard`（含 `aId` 条件）与 `resolvedVariants`（`Up` 与 `Down` 两条独立 `routeId`），向上归并到 `backendToFrontend` 时标为 `conditional`；
- [ ] `activitySet__ChamberActivityEdit`（或引用 `activityDetail` 的页面）：`registrationBeginsTime` 溯源至 `rawResponsePath = "data.signUpInfo.startTime"` 且 `traceableToRaw = true`；
- [ ] `set__fieldPool`：`routeAccessGuard.adminPermGuardLevel == 3` 且 `blocksDirectUrlByBackendMenu == false`；
- [ ] `reconciliation.json`：4 个零调用 `ByInnerUrl` 导出出现在死 API 导出清单中；后端快照哈希与 `RELEASE-v1.json` 一致。
