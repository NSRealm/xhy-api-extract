# `console-main` 前端契约与行为说明：分阶段实施与试点验收计划（v0.2 修订版）

> **配套文档**：
> - 总架构与前后端对齐：[00-architecture-and-alignment.md](00-architecture-and-alignment.md)
> - 路由确定性契约 Schema：[01-frontend-page-contract.schema.json](01-frontend-page-contract.schema.json)
> - 共享业务组件契约卡 Schema：[02-frontend-shared-component-contract.schema.json](02-frontend-shared-component-contract.schema.json)
> - 事件驱动行为说明 Schema：[03-frontend-behavior-narrative.schema.json](03-frontend-behavior-narrative.schema.json)

---

## 一、分阶段实施路线图（Phase 0 ~ Phase 4）

### Phase 0：脚手架初始化与 Vue 2.7 AST 解析 PoC（1~2 天）
- **目标**：验证纯静态 Node AST 提取器能在 Windows 下零侵入解析 `console-main/console` 全部 `.vue` 与 `.js`。
- **关键动作**：
  1. 在 `frontend-analyzer/extractor/` 初始化独立 `package.json`，按 `console-main/console/package-lock.json:17354` 锁定基线安装 **`@vue/compiler-sfc@2.7.16`**、`@babel/parser`、`@babel/traverse`（不再使用过时的 `vue-template-compiler@2.6`）。
  2. 完成 `parse_router.js` 与 `parse_api_modules.js` 原型，验证：
     - `src/router/index.js` 全部路由条目、菜单层级、`routeKind`（`page / layout / redirect`）、`redirectTarget` 与动态 `import()` 解析率 **100%**；
     - `src/api/*.js` 86 个文件导出、URL 表达式、`requestConfig` 覆写（如 `baseURL: config.inner_root_url`）、HTTP 方法与 Content-Type 解析率 **≥ 99%**；
     - 847 个 `.vue` 与 184 个 `.js` 全量 AST 解析 0 `PARSE_ERROR`。
  3. 固化 `rules/frontend-crosscutting-rules.json` 与 `rules/response-transform-mappings.json`（首版纳入 `flattenActivityDetailVo` 声明式映射与转换条件）。
- **退出门禁**：847 `.vue` + 184 `.js` 零崩溃解析；路由（含 13 处 `redirect`）与 API（含 4 处 `inner_root_url` 覆写与 `VUE_APP_QR_URL` 受管基址）模块单元测试全过。

### Phase 1：全量确定性提取 + 锁定后端 v1 双向对账 + Golden-30 确定性真值锁定（2~3 天）
- **目标**：**零 LLM 成本**产出全量确定性契约、带条件与变体的双向影响面索引、契约漂移报告、可溯源消费响应字段与 UI 枚举字典，并在退出门禁前完成 Golden-30 具体 `pageId` 清单与确定性对账真值锁定。
- **关键动作**：
  1. 实现 `parse_sfc.js` + `build_dependency_graph.js`：
     - 为每个页面/组件内每一处 API 调用分配独立 `callId`（同一接口在初始化与弹窗等不同入口调用各自拥有独立 `callId`），记录 `invokedFrom.triggerLabel` 与局部 `invocationGuard`；
     - 提取四层分离权限（`menuVisibility`、`routeAccessGuard`、`uiElementGuards`，对账后补齐 `backendAuthRef`）；
     - 穿透 `RequestCacheDecorator`、`http.resFn`、全局 `commonMixins.drawerOpen` 与 41 处直调 `$http`/`axios`；
     - 对消费响应字段按 `traceableToRaw` 区分原始路径与未溯源视图字段。
  2. 实现 `reconcile_backend_v1.py`：
     - 默认读取 `../contract-analyzer/out/RELEASE-v1.json` 锁定的 `snapshot`（`58a58908...`），校验 `manifest.json` 及 7 个服务 `index.json` SHA-256（可选 `--verify-backend-deep` 复核 4,186 单路由文件）；记录 `console-main` 源码版本/内容哈希；
     - 按 `effectiveRequest`（覆盖 `VUE_APP_ROOT_URL`、`VUE_APP_QR_URL`、`VUE_APP_RESOURCE_URL`、`config.inner_root_url`、`config.cert_auto_for_node_java_base` 受管基址映射）匹配后端路由；重点验收 `Login.vue` 的 `getQrV2Ticket`（静态 `/qr/v2/ticket`）与 `qrV2Status`（动态模板 `/qr/v2/status/{ticket}`）以及 `certAutoForNode.vue` 的 `/server/cert/*`；
     - 对有限后缀分支（如 `agenda_move` + `Up/Down`）输出逐变体 `resolvedVariants`；
     - 向上归并共享组件 API 边时，保留页面触发器、`viaComponent` 链、`invocationGuard` 与 `confirmed / conditional / candidate` 确定性等级；
     - 仅将 `traceableToRaw: true` 的消费字段汇总至 `out/consumer-fields/consumer-response-fields.json`；4 个零页面调用的 `ByInnerUrl` 导出纳入 API 模块单测与死接口审计报告。
  3. 实现 `build_page_contracts.py` 与 `build_domain_nav_graph.py`：
     - 生成全量 ~450 份路由契约（`redirect` 与纯容器 `layout` 同步自动生成 `deterministic_auto` 行为说明）、~204+ 共享组件契约卡、以及 21+ 个一级菜单域导航图。
  4. **在退出门禁前锁定 `benchmark/golden-30/deterministic-gt.json`**：固化 30 个具体 `pageId` 清单及其确定性真值（调用点列表、预期后端 `routeId`、四层权限事实），支撑下方三元组门禁评测（L2 行为/条件断言留至 Phase 2 补充，不阻塞 Phase 1）。
- **退出门禁**：
  - 100% 契约 JSON 通过离线 `jschon` Draft 2020-12 校验；
  - `Login.vue` 的 `POST /qr/v2/ticket`、`POST /qr/v2/status/{ticket}` 与 `certAutoForNode.vue` 的 `/server/cert/*` 对账全部命中冻结 `xhy-api` 对应 `routeId`；
  - 在已锁定的 Golden-30 确定性真值上分别公布三项指标（不再仅看单维“匹配率”）：
    - **API 调用点召回率（Call-site Recall） ≥ 95%**
    - **`routeId` 对账精确率（Precision） ≥ 98%**、**召回率（Recall） ≥ 90%**（严格衡量误匹配）
    - **未解析率（Unresolved Rate）** 如实披露并逐项归因（`UNRESOLVED_DYNAMIC_URL` / `UNMATCHED_FRONTEND_ONLY` / `EXTERNAL`）。

### Phase 2：试点业务域 + 跨域 Canary + 严门禁闭环（2~3 天）
- **目标**：保证**生成范围与验收范围 1:1 严格一致**，在试点与固定跨域回归样本上打通 LLM 行为说明与严门禁。
- **Phase 2 明确生成范围**：
  1. **`/activitySet`（活动管理）**全量路由（含实体页与 `defaultSignForm` 等重定向条目）；
  2. **`/user`（会员管理）**全量路由；
  3. **10 页 Cross-Domain Canary 固定回归样本**（均须为 `router/index.js` 中真实注册的路由，确保 Golden-30 全部位于 Phase 2 生成范围内）。
- **关键动作**：
  1. 在 Phase 1 已锁定的 30 个 `pageId` 上补齐 **L2 条件与交互顺序行为断言**（`benchmark/golden-30/l2-assertions.json`）。
  2. 实现 `prepare_llm_bundles.py`（`frontend-llm-bundle/0.1`，附带每条 `apiCalls` 的 `callId`、`invocationGuard`、`diagnosticId`、四层权限摘要、压缩 `<template>` 交互骨架与带精确行号的 `<script>` 切片）。
  3. 实现 `verify_frontend_narratives.py --strict`（见第三节 6 类硬校验）与负例回归单测（含「两处 `activityDetail` 塞进 `uncertainties` + 零步骤」反例）。
  4. 跑通 Phase 2 全量生成 → 严核验 → `render_frontend_docs.py` 渲染 → Golden-30 评测与误差闭环。
- **退出门禁**：
  - Phase 2 生成范围内（`activitySet` + `user` + Canary-10）`verify_frontend_narratives.py --strict` **100% PASS（0 failed / 0 missing callId / 0 invalid line ref）**；
  - Golden-30（Pilot-20 与 Canary-10 分开公布 + 合并总分）：
    - 逐 `callId` 行为覆盖召回 **≥ 95%**；
    - 四层权限作用域准确率 **≥ 95%**（0 例把“菜单隐藏”误判为“禁止 URL 直达”）；
    - L2 条件与交互顺序断言精确率 **≥ 98%**（0 严重幻觉）、召回率 **≥ 85%**。

### Phase 3：全量分片扩跑（剩余 20 域 284 页路由行为说明）（2~4 天）
- 按业务域内聚与复杂度均衡切分为 **10 个互斥分片（`F01 ~ F10`）** 及 37 个子分片并行生成（详见 [06-phase3-execution-guide.md](06-phase3-execution-guide.md)）；`redirect` 与共享 `Home.vue` 壳 `layout`（共 33 条）已由 Phase 1 确定性生成，无需进 LLM 队列。
- 先写隔离暂存区 `out/staging/<shard>/`，通过 `verify_frontend_narratives.py --exact-shard --strict` 与 `audit_phase3_shard.py --strict` 后，经幂等合入脚本 `merge_phase3_shard.py` 合入 `out/pages/narratives/`。
- **共享组件范围口径（方案 A）**：全量 272 张共享业务组件契约卡（`out/components/*.json`）已在 Phase 1 完成 100% 确定性提取与 `jschon` 强校验；为防止 Phase 3 范围膨胀，共享组件卡的可选 LLM `behaviorSummary` 明确延期至 **Phase 4 按需补充（优先 Top-51 `apiCalls >= 5` 核心共享组件）**，不作为 Phase 3 阻塞门禁。
- **退出门禁**：全量 458 条路由行为说明 **100% 严格核验通过**，渲染全量 458 篇逐页 Markdown 与 22 域 `CATALOG.md`，通过 `scripts/verify_phase3_exit.py` 一键终审（含 `console-main` 源码 SHA-256 密码学只读复核）。

### Phase 4：前端 v1 冻结 + 共享组件核心摘要（按需）+ 二期跨页旅程与 RAG 联合评测
- 冻结产出 `out/RELEASE-fe-v1.json`（含 SHA-256、`console-main` 源码快照指纹、锁定的后端 `RELEASE-v1.json` snapshot）与 `docs/07-release-fe-v1-freeze.md`。
- 按需为 Top-51 核心共享业务组件（`apiCalls >= 5`）补充经证据校验的 `behaviorSummary`。
- 二期基于已验证的逐页文档与 `nav-graph.json`，为 Top-6 核心业务域（活动、会员、财务/发票、申报、培训/证书、系统设置）生成 LLM 跨页旅程文档，并与后端 v1 语料开展端到端 RAG 联合检索回归评测。

---

## 二、Golden-30 分层基准集设计（生成范围 = 验收范围）

明确拆分为 **Pilot-20（域内试点）** + **Cross-Domain Canary-10（跨域回归）**，Phase 2 两者同时生成、分组计分：

| 分组 | 分层类别 | 样本数 | 覆盖要点（均锚定真实代码模式） |
| --- | --- | ---: | --- |
| **Pilot-20**（`activitySet` + `user`） | 超复杂编辑/VO 转换页 | 5 | 活动编辑（`detailV3` + `flattenActivityDetailVo`）、多 Tab/弹窗折叠、COS 上传 |
| **Pilot-20**（`activitySet` + `user`） | 同接口多调用点 & 共享条件组件页 | 5 | `activitySignList.vue`（初始化 + 通行证两次调 `activityDetail`）、引用 `activityAgenda.vue`（有/无 `aId` 分支 + `Up/Down` 变体） |
| **Pilot-20**（`activitySet` + `user`） | 高频列表 Mixin + 全局抽屉 + 权限门控页 | 7 | `tableMixins` / `requestDataMixins`、`memberDrawer`、`$memberTypeExist` / `$hasOverseas` / `branchId` |
| **Pilot-20**（`activitySet` + `user`） | 纯重定向 & 隐藏编辑路由 | 3 | `/activitySet/defaultSignForm`（`routeKind=redirect`）、`permission.js` 硬编码隐藏子路由 |
| **Canary-10**（跨域固定回归） | 白名单 / iframe / 扫码登录入口页 | 4 | `/login`（验收 `VUE_APP_QR_URL` 静态 `/qr/v2/ticket` 与动态 `/qr/v2/status/{ticket}`）、`/subFormList`（替换未注册路由 `/printf`，同步覆盖 `router/index.js:267` 与 `L314` 同名路由边界）、`/member-view-iframe`、`/audit-user-iframe`（含 `consoleH5` token） |
| **Canary-10**（跨域固定回归） | `/server` 内部直连与非 `src/api` 直调页 | 2 | `/certAutoForNode`（验证 `${config.cert_auto_for_node_java_base}/server/cert/*` 三条直连路由，4 个零调用 `ByInnerUrl` 覆写归入 API 模块单测与死接口审计）；另选 1 个含页面直调 `$http` 或 `resource_url` 的域外页 |
| **Canary-10**（跨域固定回归） | 只读统计 / 看板 / `adminPerm` 直达拦截页 | 4 | `/dashboard/home`、`/memberDashboard`、`stat/*`（允许 `userFlows: []`）、含 `meta.adminPerm` 拦截的设置页 |
| **合计** | | **30** | **Phase 1 退出前**锁定 30 个具体 `pageId` + 确定性真值；**Phase 2** 补齐每页 2~4 条 L2 行为断言 |

---

## 三、严门禁核验规范（`scripts/verify_frontend_narratives.py --strict`）与防过度设计边界

明确职责分工：**静态严门禁只负责结构完整、已解析 `callId` 必进步骤覆盖、引用行号真实存在与硬逻辑不冲突**；**语义与分支条件准确性由 Golden-30 断言验证**。

### 6 类硬校验规则（任一项失败即阻断合入）
1. **Draft 2020-12 Schema 强校验**：通过离线 `jschon` 严格校验 `03-frontend-behavior-narrative.schema.json`。
2. **源码行号存在性校验**：校验所有 `evidence`（`file#Lx-Ly`）的文件真实存在于 `console-main/console` 且 `1 <= start <= end <= totalLines`（防编造文件或越界行号）。
3. **逐 `callId` 严格覆盖与有限豁免校验**：
   - 令 `stepCoveredIds = union(lifecycleInit[].coveredCallIds, userFlows[].steps[].coveredCallIds)`；
   - **已解析调用零豁免**：凡契约中未挂可豁免诊断码的 `apiCalls[].callId`（已解析调用），**必须**出现在 `stepCoveredIds` 中；将其放入 `uncertainties` **不计入**覆盖，且 `kind: "other"` 绝不可用于豁免任何 `callId`；
   - **有限诊断豁免并单列统计**：仅契约中明确绑定 `SLICE_TRUNCATED`、`UNRESOLVED_DYNAMIC_URL` 或 `PARSE_PARTIAL` 诊断的 `callId`，才允许经 `uncertainties[].refId`（且 `kind` 与诊断匹配）豁免；校验器报告必须分别公布 `stepCoveredCount`、`exemptedCount`（含 `exemptedCallIds` 明细）与 `missingCount`；
   - **严禁虚构 ID**：`coveredCallIds` 中严禁出现契约里不存在的 `callId`；同一接口在不同入口的调用（如 `activitySignList.vue` 初始化与通行证弹窗两处 `activityDetail`）拥有不同 `callId`，缺一不可；
   - **必测反例**：在 `benchmark/tests/` 中固化零步骤反例——将 `activitySignList.vue` 两处已解析的 `activityDetail` `callId` 全放入 `kind: "other"` 的 `uncertainties` 并留空 `lifecycleInit: []`、`userFlows: []`，核验器必须判定 **FAIL**。
4. **跨页跳转与共享组件引用覆盖校验**：`outboundNavigations` 与 `sharedComponentsReferenced / globalDrawersInvoked` 必须在行为步骤或 `sideEffects` 中有明确交代；`routeKind === "redirect"` 必须为 `generationMode === "deterministic_auto"` 且交代 `redirectTarget`。
5. **结构化不确定性逐项绑定校验**：`pageContract.diagnostics` 中凡含 `SLICE_TRUNCATED`、`UNRESOLVED_DYNAMIC_URL`、`DYNAMIC_URL_PARTIAL`、`UNTRACEABLE_RESPONSE_TRANSFORM` 的条目，必须在 `narrative.uncertainties` 中存在对应 `refId`（绑定 `diagnosticId` 或 `callId`）与合法 `evidence`。
6. **四层权限与序号硬冲突校验**：
   - `order` 在 `lifecycleInit` 与每个 `userFlows[].steps` 内严格从 `1` 连续递增；
   - 禁止出现：`isWhiteList: true` 却宣称“必须登录访问”；`blocksDirectUrlByBackendMenu: false` 且无 `adminPermGuardLevel` 却把 `res.path` 菜单隐藏写成“拦截 URL 直达”；存在 `adminPermGuardLevel` 却宣称“所有管理员可直达”。

### 明确划定的 3 条防过度设计红线（实施阶段严格遵守）
1. **消费响应字段不做通用 JS 符号别名引擎**：全仓 API 层 VO 转换仅 `flattenActivityDetailVo` 1 处，走“直连自动提取 + 声明式映射表 + 未纳管转换标 `traceableToRaw: false` 排除出接口覆盖”。
2. **共享组件不做跨组件 props 响应式值求解**：向上归并影响面时保留组件内局部 `invocationGuard` 与变体明细，静态不可判定父页入参时标 `conditional` / `candidate`。
3. **静态门禁不做 JS 路径条件定理证明器**：严门禁守住 `callId` 覆盖、行号有效与硬冲突，复杂条件流准确性交由 Golden-30 人工断言回归保障。
