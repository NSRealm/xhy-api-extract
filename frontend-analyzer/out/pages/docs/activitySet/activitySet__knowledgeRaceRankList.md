# `/activitySet/knowledgeRaceRankList` — 活动管理 > 竞赛排名

- **`pageId`**：`activitySet__knowledgeRaceRankList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2362-L2369`

## 一、页面概览

该页面为「活动管理 / 竞赛排名」榜单管理页（`/activitySet/knowledgeRaceRankList`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且无超管级别拦截。首屏结合 `pageStateMixin` 恢复分页状态，依据 `query.id` 并发拉取竞赛排名分页列表（`GET /admin/knowledgeRace/getKnowledgeRaceRankList`）和比赛轮次下拉列表（`GET /admin/knowledgeRace/getRaceExamList`）；支持按比赛轮次筛选与分页查询、在「全部」轮次视角下删除单条竞赛成绩（`POST /admin/knowledgeRace/deleteRaceResult`），以及发起异步导出（`GET /admin/knowledgeRace/exportRankList`）并跳转至导出任务列表页（`/dashboard/exportTaskList`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 竞赛排名」（`/activitySet/knowledgeRaceRankList`），当后端 `res.path` 包含该路径时在左侧菜单可见，通常由知识竞赛列表页携带 `?id=<竞赛ID>&title=<竞赛标题>` 跳转进入。
- **URL 参数**：`query.id`：目标知识竞赛 ID（赋值给 `id`，作为 `raceId` 传给后端）；缺少 `id` 时 `getList()` 直接返回不请求排名数据。；`query.title`：竞赛标题（赋值给 `title`），在导出排名时作为 `exportTitle` 传给后端。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/knowledgeRaceRankList`） · 静态隐藏：`False`
- 静态路由未配置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/knowledgeRaceRankList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫与 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 表格「操作」列及其中的「删除」按钮仅在 `v-if="!examinationId"`（即未选择特定比赛轮次、处于「全部」总榜视图）时渲染；一旦选择具体比赛轮次，`examinationId` 非空则隐藏整列操作区。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 4 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（`pageStateMixin.created` 先于组件 `created` 执行） → 以 `this.$route.fullPath` 为键，从 Vuex `state.pageCommonState` 恢复上次缓存的 `page` 与 `size` 字段；页面销毁时在 `beforeDestroy` 中通过 `PAGE_COMMON_STATE` 回写缓存。；结果：从详情或导出页返回同一竞赛排名路由时自动保持分页状态。 （证据：`src/common/pageStateMixin.js#L10-L28`, `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L52`, `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L72`）
2. **[created]** 条件：读取 `$route.query` 后：仅在 `this.id` 非空时调用 `getKnowledgeRaceRankList`；无条件调用 `getRaceExamListData()` → 设置 `needSetDataKeyMixin = ['page', 'size']` 并读取 `id`、`title`，随后调用 `getList()` 拉取知识竞赛排名分页列表，同时调用 `getRaceExamListData()`（`page=1, size=1000`）拉取比赛轮次列表。（覆盖 `callId`: activitySet__knowledgeRaceRankList__c004__getKnowledgeRaceRankList, activitySet__knowledgeRaceRankList__c002__getRaceExamList）；结果：填充排名表格 `list` 与总人数 `total`，并在 `raceExamList` 头部插入 `{ examinationId: '', title: '全部' }` 作为轮次下拉选项。 （证据：`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L71-L79`, `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L97-L109`, `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L121-L138`）

## 四、用户核心交互流

### 按比赛轮次筛选与分页查询竞赛排名（`filter_and_paginate_rank_list`）
- **触发入口**：`比赛轮次下拉选择框 / 底部分页器` / `@change="selectRaceExam" / @current-change="getList" / @size-change="refreshList"`（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L9-L12`, `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L39-L41`）
- **前置条件**：`this.id`（竞赛 ID）非空。
  1. 条件：修改每页条数（`refreshList`）时先重置 `page = 1`；切换轮次（`selectRaceExam`）或翻页时保留当前 `page` → 调用 `getList()`，携带 `page`、`size`、`shId`、`raceId: this.id` 与 `examinationId` 请求 `getKnowledgeRaceRankList`。（`callId`: activitySet__knowledgeRaceRankList__c004__getKnowledgeRaceRankList） → 结果：刷新排名列表 `list` 与总人数 `total`，且选择具体轮次后同步隐藏「操作」列。 （`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L118-L143`）

### 导出当前筛选条件下的竞赛排名并跳转导出任务列表（`export_rank_list`）
- **触发入口**：`导出` / `@click="exportRaceRank()"`（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L16`）
- **前置条件**：需通过 `$confirm('您确定要导出当前搜索的知识竞赛结果排名吗？')` 二次确认。
  1. 条件：用户确认导出提示后 → 调用 `exportRankList({ shId, raceId: this.id, examinationId: this.examinationId, exportTitle: this.title })` 提交后台导出任务。（`callId`: activitySet__knowledgeRaceRankList__c001__exportRankList） → 结果：若 `res.errno !== 0` 则弹出警告中止；成功时继续执行路由跳转。 （`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L82-L91`）
  2. 条件：仅在 `exportRankList` 返回 `res.errno === 0` 时 → 调用 `this.$router.push({ path: '/dashboard/exportTaskList', query: {} })` 跳转至导出任务列表页。 → 结果：页面跳转至「导出任务列表」，供管理员查看进度并下载生成的排名文件。 （`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L92-L95`）

### 删除单条竞赛排名记录（`delete_race_result`）
- **触发入口**：`删除` / `@click="delRes(scope.row)"`（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L32-L36`）
- **前置条件**：当前未按单轮次筛选（`!examinationId`），操作列可见。；需通过 `$confirm` 危险删除二次确认。
  1. 条件：用户确认删除弹窗后 → 调用 `deleteRaceResult({ id: row.id })` 删除目标竞赛成绩记录。（`callId`: activitySet__knowledgeRaceRankList__c003__deleteRaceResult） → 结果：按 `res.errno === 0` 展示成功或警告提示。 （`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L112-L116`）
  2. 条件：仅在 `deleteRaceResult` 返回 `res.errno === 0` 时 → 重新调用 `getList()` 刷新竞赛排名列表。（`callId`: activitySet__knowledgeRaceRankList__c004__getKnowledgeRaceRankList） → 结果：列表与排名人数同步更新。 （`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L116`）

### 关闭标签页并返回上一页（`return_previous_page`）
- **触发入口**：`返回` / `@click="returnBack()"`（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L17`）
  1. 条件：无条件 → 执行来自 `src/common/mixin.js` 的 `returnBack()`，关闭当前页签并执行 `this.$router.go(-1)`。 → 结果：返回上一路由并在组件销毁时持久化分页状态至 Vuex。 （`src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__knowledgeRaceRankList__c001__exportRankList` | 导出 | `GET /admin/knowledgeRace/exportRankList` | `1706fc4e8ad45afb7b0468732e009e1085e1f264ddbef08994b89520c3e1194a` | - | `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L85-L90` |
| `activitySet__knowledgeRaceRankList__c002__getRaceExamList` | getRaceExamListData | `GET /admin/knowledgeRace/getRaceExamList` | `960c9869cef171a05cd6f99d6e112a96ca2b467472b98fb09087292b1ed385fc` | - | `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L98-L103` |
| `activitySet__knowledgeRaceRankList__c003__deleteRaceResult` | 删除 | `POST /admin/knowledgeRace/deleteRaceResult` | `757e56bd217405dbbe6db93482ae3082d0ab0fb4ab679b24cc65b886944356e5` | - | `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L114` |
| `activitySet__knowledgeRaceRankList__c004__getKnowledgeRaceRankList` | 初始化/加载 | `GET /admin/knowledgeRace/getKnowledgeRaceRankList` | `4ad7f7a860079f130f16e72ba480d283fcfaeab20e58e5f646538c7ec9d4fd51` | if (!this.id) return; | `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L130` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__knowledgeRaceRankList__c004__getKnowledgeRaceRankList` | `data.list` | `list` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L134` |
| `activitySet__knowledgeRaceRankList__c004__getKnowledgeRaceRankList` | `data.total` | `total` | 是 | - | `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L135` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L92-L95`）

## 七、副作用与异常边界

- **[file_export]** `GET /admin/knowledgeRace/exportRankList`：提交知识竞赛排名异步导出任务。（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L85-L90`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：导出任务创建成功后跳转至 `/dashboard/exportTaskList` 查看与下载导出文件。（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L92-L95`）
- **[api_mutation]** `POST /admin/knowledgeRace/deleteRaceResult`：删除单条知识竞赛成绩记录。（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L114-L116`）
- **[vuex_write]** `PAGE_COMMON_STATE`：页面销毁时由 `pageStateMixin` 将 `page`、`size` 写入 Vuex `pageCommonState[$route.fullPath]`。（`src/common/pageStateMixin.js#L22-L39`, `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L72`）
- **[route_navigation]** `$router.go(-1)`：点击「返回」时关闭当前页签并回退历史栈。（`src/common/mixin.js#L423-L426`）

- **边界/异常**：在非第 1 页切换比赛轮次下拉框 → `selectRaceExam()` 直接调用 `getList()` 而未重置 `page = 1`，当目标轮次总条数少于当前页偏移时可能出现空白页。（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L118-L120`）
- **边界/异常**：URL 缺少 `query.id` → `getList()` 因 `if (!this.id) return;` 不发排名查询请求，但 `getRaceExamListData()` 仍会携带 `raceId: ''` 请求比赛轮次接口。（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L74-L78`, `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L98-L103`, `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L122`）
- **边界/异常**：在「导出」或「删除」二次确认弹窗中点击取消 → `exportRaceRank()` 与 `delRes()` 未使用 `try/catch` 捕获 `await this.$confirm(...)` 的 cancel rejection，会中止操作并在控制台产生未捕获 rejection（不触发后端请求）。（`src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L83`, `src/views/activity/knowledgeRace/knowledgeRaceRankList.vue#L113`）

## 八、待核实项与不确定性

- 无显式不确定项。
