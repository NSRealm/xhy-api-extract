# `console-main` 前端契约与行为说明体系架构设计（v0.2 修订版）

> **定位**：与后端 `contract-analyzer`（`xhy-5.11` 4,186 条路由冻结快照 `v1.0.0`）对等的前端静态契约与行为说明分析体系，服务**全链路产品知识库 / RAG** 与 **研发变更影响面分析**。  
> **严格只读边界**：严禁修改 `../console-main/console` 业务源码，严禁修改 `../contract-analyzer/` 下任何后端 `v1.0.0` 冻结产物。

---

## 一、设计目标与已对齐核心决策

| 决策维度 | 最终口径 |
| --- | --- |
| **下游消费方** | 全链路知识库 / RAG（回答“在后台哪个菜单怎么操作、受什么层级权限控制、调哪些接口、字段/枚举含义是什么”）+ 研发影响面分析（回答“改后端某接口会影响哪些前端页面、弹窗、触发入口、条件分支和消费字段”） |
| **核心建模粒度** | **分层图谱 + 路由节点为一等公民**：<br>① 确定性底层：全量 API 封装与直连调用 + 共享业务组件契约卡 + 前端横切规则库；<br>② 行为说明主单元：**~450 条路由记录**，显式区分 `page / layout / redirect`（实体页折叠专属子组件/弹窗；`redirect` 与纯容器 `layout` 自动生成确定性条目，无交互页允许 `userFlows: []`）；<br>③ 跨页流程层：一期由确定性导航图谱自动生成「一级菜单域索引 + 跳转图」，二期对高频业务域做 LLM 跨页旅程编排 |
| **前后端联动深度** | 保持后端 `v1.0.0` 冻结只读，默认从 `../contract-analyzer/out/RELEASE-v1.json` 锁定后端快照并校哈希（不依赖可变指针 `latest.json`）；前端侧产出：① 带触发器、组件链、调用条件与变体明细的双向影响面索引；② 前后端契约漂移与死接口审计报告；③ 可溯源至原始响应路径的**消费侧响应字段资产** |
| **技术范式** | **纯静态确定性 AST 提取 + 受控 LLM 行为说明**：独立 Node.js AST 引擎按 lockfile 基线采用 `@vue/compiler-sfc@2.7.16` + `@babel/parser` 解析 Vue SFC 与 JS 模块 + Python 归一化/对账/切片/严核验管线；动态不可判定项显式绑定 `callId`/`diagnosticId` 写入 `uncertainties` |
| **提取深度** | **交互语义级**：提取路由/菜单、**四层分离权限**（菜单显隐 / 路由准入 / UI 控件门控 / 后端鉴权引用）、触发器文案与 `@` 事件、表单校验、API 最终有效请求与可溯源消费字段、子组件与跳转边、内联枚举字典；忽略纯 CSS 与排版样式 |
| **质量门禁与节奏** | 对齐后端严门禁（Draft 2020-12 离线 `jschon` 校验 + 逐 `callId` 覆盖 + 源码行号存在性校验 + Golden-30 精确率/召回率评测）；先跑通「`activitySet` + `user` 试点域 + 10 页跨域 Canary」闭环验收，再分片扩全量 |
| **工程落位** | 新建同级目录 `e:\CodeToSummary\frontend-analyzer\`，沿用 `docs/ + extractor/ + scripts/ + benchmark/ + out/` 布局，与 `contract-analyzer/` 零污染隔离 |

---

## 二、目标仓库 `console-main/console` 现状盘点

基于静态基线扫描与 `package-lock.json` 核验（2026-12-06）：

| 维度 | 实测规模 | 关键源码位置与特征 |
| --- | ---: | --- |
| 运行时与编译基线 | **Vue `2.7.16`** | `package.json` 声明 `^2.6.14`，但 `package-lock.json:17354` 实际锁定 `vue@2.7.16` 与 `@vue/compiler-sfc@2.7.16`；纯 JS（无 TS）+ Element UI 2.15 + Vuex 3 + Vue Router 3 |
| Vue 单文件组件（`.vue`） | **847** | `src/views/` 550 个、`src/components/` 296 个、`src/App.vue` 1 个 |
| JS 模块（`.js`） | **184** | 含 `src/api`、`src/router`、`src/store`、`src/common`、`src/utils`、`src/plugins` |
| 路由定义 | **~450（含 13 处 `redirect`）** | 单文件 `src/router/index.js`（4,118 行），含 `constantRouterMap` + 21 个一级域的 `asyncRouterMap`；包含纯重定向条目（如 `/activitySet/defaultSignForm`、`legacyCommonPaths`） |
| `src/api/*.js` 封装 | **86 文件 / ~2,002 导出** | 统一经 `@/plugins/axios.js` 发出；含 **4 处** `requestConfig.baseURL` 覆写（`cert.js` 3 处 + `user.js` 1 处）与 **1 处** 业务 VO 后处理转换（`activity.js:20` `flattenActivityDetailVo`） |
| 非 `src/api/` 直调 HTTP | **41 处** | 页面或组件直接调用 `this.$http.*` 或 `axios(...)` |
| 调接口的视图 / 共享组件 | **448 / 204** | `src/views` 中 448 个、`src/components` 中 204 个（68.9%）直接调用后端接口 |
| 跨页路由跳转 / Vuex / Bus | **686 / 244 / 8** | `$router.push/replace/resolve`、5 个 Vuex 模块、`$bus.$emit/$on` |

**21 个 `asyncRouterMap` 一级菜单域**：  
`/form`, `/new`, `/notice`, `/org`, `/user`, `/guest`, `/activitySet`, `/exhibition`, `/settled`, `/finance`, `/column`, `/training`, `/cert`, `/expert`, `/project`, `/database`, `/pc`, `/set`, `/process`, `/stat`, `/info`；另含 `constantRouterMap`（`/login`, `/dashboard`, `/memberDashboard`, `/memberDashboardNew`, `/certAutoForNode` 及 `whiteList` iframe 页面）。

---

## 三、目录架构规划（`e:\CodeToSummary\frontend-analyzer\`）

```text
e:\CodeToSummary\frontend-analyzer\
├─ docs/
│  ├─ 00-architecture-and-alignment.md              # 本文档：总架构与前后端对齐设计
│  ├─ 01-frontend-page-contract.schema.json         # 路由确定性契约 Schema (Draft 2020-12)
│  ├─ 02-frontend-shared-component-contract.schema.json # 共享业务组件契约卡 Schema
│  ├─ 03-frontend-behavior-narrative.schema.json    # 页面事件驱动行为说明 Schema
│  └─ 04-implementation-and-pilot-plan.md           # 分阶段实施、Golden-30 与严门禁计划
├─ extractor/                                       # 独立 Node.js AST 提取引擎（自带 package.json）
│  ├─ package.json                                  # 锁定 @vue/compiler-sfc@2.7.16, @babel/parser, @babel/traverse
│  └─ src/
│     ├─ parse_router.js                            # 解析 router/index.js（page/layout/redirect）与 permission.js
│     ├─ parse_api_modules.js                       # 解析 src/api/*.js 导出、requestConfig 覆写与最终有效请求
│     ├─ parse_sfc.js                               # 解析 847 个 .vue 的 <template> + <script> AST
│     ├─ parse_js_modules.js                        # 解析 mixins/store/utils/constants
│     └─ build_dependency_graph.js                  # 组装组件引用链、局部调用守卫、Mixin 展开与 API 闭包
├─ rules/
│  ├─ frontend-crosscutting-rules.json              # 前端横切规则库（axios/permission/global mixins/env）
│  └─ response-transform-mappings.json              # 声明式 VO 转换映射表（如 flattenActivityDetailVo）
├─ scripts/
│  ├─ extract_all.py                                # 调用 Node extractor 生成全量 IR + 记录源码快照指纹
│  ├─ reconcile_backend_v1.py                       # 锁定 RELEASE-v1.json 快照并校哈希，执行前后端对账
│  ├─ build_page_contracts.py                       # 生成逐路由契约、自动生成 redirect/layout 条目与共享组件卡
│  ├─ build_domain_nav_graph.py                     # 生成一级菜单域索引 + 确定性跨页跳转图 + UI 枚举字典
│  ├─ prepare_llm_bundles.py                        # 打包自包含 frontend-llm-bundle/0.1 与互斥分片清单
│  ├─ verify_frontend_narratives.py                 # 严门禁核验（Schema + 逐 callId + 行号存在 + 结构化不确定性）
│  └─ render_frontend_docs.py                       # 渲染人类与 RAG 可读 Markdown 文档与 CATALOG
├─ benchmark/
│  ├─ golden-30/                                    # Pilot-20 + Cross-Domain Canary-10 真值集与评测脚本
│  └─ tests/                                        # 静态解析、对账精度与核验器单元测试
└─ out/
   ├─ ir/                                           # 原始 AST 抽取 IR
   ├─ api-index/                                    # 双向影响面索引（含条件/链路/变体）+ 契约漂移报告
   ├─ consumer-fields/                              # 可溯源消费响应字段资产 + UI 内联枚举字典
   ├─ components/                                   # 共享业务组件契约卡（JSON + MD）
   ├─ pages/
   │  ├─ contracts/<pageId>.json                    # 逐路由确定性契约
   │  ├─ narratives/<pageId>.json                   # 逐路由行为说明（LLM 或 deterministic_auto）
   │  └─ docs/<domain>/<pageId>.md                  # 逐路由可读/RAG Markdown
   ├─ domains/                                      # 21+ 一级菜单域索引与跨页导航图
   ├─ llm-bundles/                                  # 自包含 LLM 输入切片与互斥分片清单
   └─ RELEASE-fe-v1.json                            # 最终冻结清单（含 SHA-256 与前后端源码快照版本）
```

---

## 四、四层模型、路由类型与权限作用域设计

### 4.1 三类路由记录（消除纯重定向与无交互页建模冲突）

1. **`routeKind: "page"`**：绑定实体 `.vue` 页面组件，`componentFile` 必填；若页面无用户交互（如 `/certAutoForNode`、只读打印/看板页），行为说明允许 `userFlows: []`。
2. **`routeKind: "redirect"`**（如 `router/index.js:2090` 的 `/activitySet/defaultSignForm`、`legacyCommonPaths`）：允许 `componentFile: null` 且必填 `redirectTarget`；由 `build_page_contracts.py` 直接生成确定性契约与行为说明（`generationMode: "deterministic_auto"`，`userFlows: []`），不消耗 LLM token。
3. **`routeKind: "layout"`**：如挂载 `Home.vue` 的一级分组壳路由；若仅承载子路由跳转与布局容器，同样自动生成确定性条目并链接至所属一级菜单域索引。

### 4.2 共享组件归属与带条件的影响面向上归并

1. **归属规则**：
   - `src/views/**` 下仅被 1~2 个同域路由引用的局部子组件/弹窗，折叠进所属 `pageId`；
   - `src/components/**` 中调接口或被 ≥ 2 页复用的业务组件、全局 Mixin 抽屉（`memberDrawer`、`UserDrawer`、`DepartDrawer`）、以及被 ≥ 3 页跨页复用的视图组件，生成独立共享组件契约卡（`02` Schema）。
2. **带调用条件与变体明细的向上归并**（针对 `activityAgenda.vue:685` 等场景）：
   - 共享组件契约卡在每个 `apiCallItem` 上保留：`invocationGuard`（组件内局部前置条件/早退分支摘要，如“仅当 `agendaObj.aId` 非空时请求后端，否则走本地 `moveActivityWebHandle`”）与 `backendMatch.resolvedVariants`（如 `Up -> /admin/activity/agenda_moveUp`、`Down -> /admin/activity/agenda_moveDown` 各自对应独立 `routeId`）；
   - 向上归并到 `backendToFrontend` 影响面索引时，每条边必须保留：`{ pageId, pageTriggerHint, viaComponent, invocationChain, invocationGuard, variantKey, matchCertainty: "confirmed" | "conditional" | "candidate" }`；
   - 凡静态无法判定父页面是否满足组件前置条件（或动态后缀无法完全穷举）的边，一律标为 `conditional` 或 `candidate`。
   - **防过度设计红线 #1**：**不做**跨组件 props 响应式数据流求解（不试图静态证明 A 页面传的 `agendaObj.aId` 一定非空、B 页面一定为空），保留局部守卫文本与 `conditional/candidate` 标注即可。

### 4.3 四层权限作用域模型（严格对齐 `permission.js` 实现）

实查 `src/permission.js` 可见：后端下发 `res.path` 在 `getAddRoute`（L31）中**只用于计算 `child.meta.hidden`**，随后 `router.addRoutes(addRouter)`（L117）全量注册了动态路由，而 `router.beforeEach`（L170-178）**并未按 `res.path` 拦截 URL 直达**，真正做直达拦截的是白名单、登录态与 `meta.adminPerm`。因此必须拆分为四个独立作用域，每层附 `evidence`：

| 作用域 | 控制对象 | 源码来源 | RAG 回答口径要求 |
| --- | --- | --- | --- |
| `menuVisibility` | 左侧菜单栏是否显示 | `permission.js:31` `getAddRoute`、`res.path`、`meta.hidden`、`activitySet` 硬编码隐藏列表 | 仅说明“是否在菜单可见”，**禁止**等价于“禁止访问 URL” |
| `routeAccessGuard` | 路由是否注册与 URL 能否直达 | `permission.js:158-178` `whiteList`、登录态、`to.matched[].meta.adminPerm`、`proRouter` 物理移除 | 明确说明哪些条件会真正拦 URL 并重定向到 `/login` 或 `/dashboard/home` |
| `uiElementGuards` | 页内按钮/Tab/表单区块显隐或禁用 | 模板 `v-if`/`v-show`/`:disabled`、`productLevel`、`branchId`、`$hasOverseas`、`$independentBranch`、`$memberTypeExist` | 精确绑定到具体操作按钮或功能区 |
| `backendAuthRef` | 后端接口实际鉴权与角色校验 | 只读引用后端 `v1.0.0` 契约中的 `security` / `authLevel` | 标明最终数据安全性由后端接口鉴权兜底 |

---

## 五、前后端对账、版本锁定与消费侧字段溯源

### 5.1 输入版本锁定与校验（不依赖可变指针 `latest.json`）

- 后端导出脚本 `contract-analyzer/scripts/export_http_contracts.py:647` 在重跑时会覆写 `latest.json`。
- `reconcile_backend_v1.py` 默认从 `../contract-analyzer/out/RELEASE-v1.json` 读取锁定的 `publicHttpContract.snapshot`（当前 `58a58908db71054092c56811f588a9467e19b57b5fae68db74dc34d9dffc7e02`），启动时校验 `snapshots/<snapshot>/manifest.json` 整体 SHA-256 及 7 个服务 `index.json` 的 SHA-256（可选 `--verify-backend-deep` 参数支持按需全量复核 4,186 个单路由文件哈希，避免日常秒级对账变慢）。
- 前端侧在 `sourceSnapshot` 与最终 `RELEASE-fe-v1.json` 中记录 `console-main` 的 Git commit（或只读源码目录内容哈希）与 `package-lock.json` 关键版本基线。

### 5.2 按最终有效请求对账（支持 `requestConfig.baseURL` 覆写）

对账前必须先按 **Axios 默认配置 + 调用点 `requestConfig` 覆写 + 环境配置（默认以 `.env.prod` + `config.js` prod 映射为基准）** 计算 `effectiveRequest`，再生成 `normalizedPath` 匹配后端：

| 前端调用形式 | `baseUrlSource` | 路径归一化规则 |
| --- | --- | --- |
| `http.get/post/json/upload(url, ...)` 默认 | `default_root_url` | 相对路径拼 `/admin`（来自 `VUE_APP_ROOT_URL`），匹配 `xhy-api` 等 `/admin/**` |
| `` `${process.env.VUE_APP_QR_URL}/...` ``（如 `src/api/login.js` 的 `getQrV2Ticket`、`qrV2Status`） | `env_qr_url` | 按 `.env.prod`（`https://qr.shanghuiyi.com/qr`）解析为内部受管前缀 `/qr`，归一化为 `/qr/v2/ticket`、`/qr/v2/status/{*}` 等，匹配冻结 `xhy-api` 对应路由（**绝不可**按绝对 URL 误归为 `EXTERNAL`） |
| `requestConfig: { baseURL: config.inner_root_url }`（`cert.js:146/154/326`、`user.js:193`） | `config_inner_root_url` | 识别内网直连地址 `http://.../admin`，提取路径前缀 `/admin` 再拼 `url`，并记录 `requestConfigOverrides: ["baseURL"]`（当前 4 处均为零调用 API 导出，于 API 模块单测与死接口审计中验证） |
| `config.resource_url + ...` | `config_resource_url` | 归一化为 `/resource/...` 匹配 `xhy-resource-service` |
| `${config.cert_auto_for_node_java_base}/server/...`（如 `certAutoForNode.vue`） | `config_cert_auto_java_base` | 不含 `/admin`，去除域名保留 `/server/...` 路径，直接匹配冻结 `xhy-api` 的 `/server/cert/certDetail`、`genCertQrCode`、`getCertLevelPages` |
| 非受管外部完整 URL（COS / 135 编辑器 / 第三方微信接口等） | `explicit_absolute_url` | 仅当域名/环境变量不在内部受管基址白名单中时标记 `EXTERNAL`，不参与后端路由对账 |

> **受管基址白名单验收样本**：Phase 1 对账必验 `Login.vue` 的 `getQrV2Ticket`（静态匹配 `POST /qr/v2/ticket`）与 `qrV2Status`（动态模板匹配 `POST /qr/v2/status/{ticket}`），以及 `certAutoForNode.vue` 的 `/server/cert/*` 三条直连调用。

### 5.3 消费侧响应字段溯源与防过度设计边界

针对 `activity.js:20` 调用 `flattenActivityDetailVo`（`activityEditConstants.js:321`）将 `vo.signUpInfo.startTime` 映射为 `registrationBeginsTime` 且在 `!vo.activity` 时透传原对象的情况：

1. **Schema 显式溯源**：每条 `responseFieldsConsumed` 记录 `{ rawResponsePath, viewFieldPath, transformRef, transformCondition, traceableToRaw, source, evidence }`。
2. **覆盖率口径隔离**：汇总 `out/consumer-fields/consumer-response-fields.json` 补齐后端响应字段时，**仅统计 `traceableToRaw === true` 且 `rawResponsePath !== null` 的字段**，杜绝将前端派生/重命名视图字段误算为后端响应字段。
3. **防过度设计红线 #2**：实扫全仓 86 个 `src/api/*.js`，API 层做业务 VO 转换的**仅有 `flattenActivityDetailVo` 1 处**（另 2 处 `.then` 为 `cos.js` 鉴权）。**绝不**开发通用的 JS 解构/对象展开/多分支别名符号分析引擎；对直连访问（`res.data.x` / `resFn` 解包后 `data.x`）自动提取并标 `traceableToRaw: true`，对少数已知 VO 适配器（如 `flattenActivityDetailVo`）维护声明式规则表 `rules/response-transform-mappings.json`（记录字段映射、转换条件与源码行号），其余未纳管的复杂转换统一标 `traceableToRaw: false`。

---

## 六、Vue 2.7 静态分析难点与横切规则库

- **解析器基线**：严格对齐 `package-lock.json:17354`，采用 **`@vue/compiler-sfc@2.7.16`** 解析 `.vue` SFC（兼容 Vue 2.7 新特性与 `<template>` AST），配合 `@babel/parser` + `@babel/traverse` 解析 `<script>` 与 `.js`。
- **关键模式内建支持**：全局 `commonMixins` 抽屉注入、`RequestCacheDecorator` / `http.resFn` 穿透、41 处直调 `$http`/`axios`、`$refs.<name>.<method>()` 组件交互边、`whiteList` 与 `consoleH5` iframe 鉴权切换、超大 `.vue` 文件切片预算与 `SLICE_TRUNCATED` 透出。
- **前端横切规则库（`rules/frontend-crosscutting-rules.json`）**：固化 `FE-HTTP-01~05`（认证头与 iframe token、公共参数 `shId/branchId` 注入、MD5 验签与 `buildJsonSignData`、496/401/556 全局拦截、`resFn` 解包）、`FE-ROUTE-01`（四层权限分离的 `permission.js` 守卫）、`FE-MIXIN-01`（全局 Mixin）、`FE-CACHE-01`（`requestDataMixins` 缓存）。
