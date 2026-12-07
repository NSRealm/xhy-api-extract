# `/activitySet/dailyQuestion` — 活动管理 > 每日答题

- **`pageId`**：`activitySet__dailyQuestion` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/dailyQuestion/questionList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2369-L2376`

## 一、页面概览

该页面为「活动管理 / 每日答题」（`/activitySet/dailyQuestion`）任务列表页，左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且不按 `res.path` 拦截。首屏复用 `pageStateMixin` 恢复分页状态并调用 `GET /admin/dailyAnswer/list` 加载答题任务列表；支持上下线状态切换（`POST /admin/dailyAnswer/updatePublishStatus`）、删除任务（`POST /admin/dailyAnswer/deleteExamination`）、按需生成二维码（`GET /admin/dailyAnswer/getSignUpCode`）与小程序短链接（`GET /admin/sms/getShortLink`）并复制到剪贴板，同时可跳转至新建/编辑任务、个人排名、地区排名与题目统计子页面。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 每日答题」（`/activitySet/dailyQuestion`），当后端菜单 `res.path` 包含 `/activitySet/dailyQuestion` 时在左侧导航可见，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/dailyQuestion`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/dailyQuestion` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；全局 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 表格「二维码」列：当 `v-if="scope.row.signUpCode"` 成立时展示可预览缩略图；否则渲染刷新图标按钮触发二维码拉取。
- 表格「状态」列：当 `v-if="scope.row.publishStatus"` 为真时显示青绿色「已上线」（点击触发下线）；`v-else` 显示橙色「已下线」（点击触发上线）。
- 顶部状态筛选下拉在源码中已注释未启用，仅展示总数量与「添加答题任务」按钮。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 5 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求经全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → `pageStateMixin` 在 `created` 中以 `this.$route.fullPath` 为键，从 Vuex `state.pageCommonState` 恢复已缓存的页面状态字段；随后本页声明 `needSetDataKeyMixin = ['page', 'size']`（离开时在 `beforeDestroy` 持久化回 Vuex）。；结果：从子页面返回时保持上次停留的 `page` 与 `size`。 （证据：`src/common/pageStateMixin.js#L10-L28`, `src/views/activity/dailyQuestion/questionList.vue#L102`, `src/views/activity/dailyQuestion/questionList.vue#L120-L122`）
2. **[created]** 条件：无条件 → 调用 `getList()`，携带 `page`、`size`、`shId` 与 `publishStatus` 请求每日答题任务分页列表。（覆盖 `callId`: activitySet__dailyQuestion__c001__dailyAnswerList）；结果：返回 `errno === 0` 时更新表格 `list` 与总条数 `total`，否则弹出 warning 提示。 （证据：`src/views/activity/dailyQuestion/questionList.vue#L123`, `src/views/activity/dailyQuestion/questionList.vue#L126-L141`）

## 四、用户核心交互流

### 分页切换与调整每页条数（`paginate_daily_question_list`）
- **触发入口**：`底部分页器` / `@current-change="getList" / @size-change="refreshList"`（`src/views/activity/dailyQuestion/questionList.vue#L72-L74`）
- **前置条件**：列表已初始化展示分页器。
  1. 条件：翻页或修改每页条数时 → 修改每页条数时 `refreshList()` 先将 `page` 重置为 1；随后调用 `getList()` 请求最新页数据。（`callId`: activitySet__dailyQuestion__c001__dailyAnswerList） → 结果：更新表格行与序号展示。 （`src/views/activity/dailyQuestion/questionList.vue#L126-L141`, `src/views/activity/dailyQuestion/questionList.vue#L223-L226`）

### 切换每日答题任务上线/下线状态（`toggle_publish_status`）
- **触发入口**：`已上线 / 已下线` / `@click.stop="publish(scope.row, scope.$index, false)" / @click.stop="publish(scope.row, scope.$index, true)"`（`src/views/activity/dailyQuestion/questionList.vue#L43-L54`）
- **前置条件**：点击「已上线」触发下线确认，点击「已下线」触发上线确认；需在 `$confirm` 中确认操作。
  1. 条件：在 `$confirm` 二次确认通过后 → 调用 `updatePublishStatus` 提交 `shId`、`examinationId: row.id` 与目标布尔值 `publishStatus`。（`callId`: activitySet__dailyQuestion__c002__updatePublishStatus） → 结果：弹出成功或警告提示；返回 `errno === 0` 时局部更新该行 `row.publishStatus` 并触发列表响应式替换。 （`src/views/activity/dailyQuestion/questionList.vue#L143-L161`）

### 删除每日答题任务（`delete_daily_question_task`）
- **触发入口**：`删除` / `@click.stop="del(scope.row, scope.$index)"`（`src/views/activity/dailyQuestion/questionList.vue#L66`）
- **前置条件**：需通过 `$confirm('确认删除此答题任务吗？')` 二次确认。
  1. 条件：确认删除后 → 调用 `deleteExamination` 提交 `examinationId: row.id` 删除该答题任务。（`callId`: activitySet__dailyQuestion__c003__deleteExamination） → 结果：展示提示；若删除成功，调用 `delUpdatePage` 校正页码。 （`src/views/activity/dailyQuestion/questionList.vue#L163-L171`）
  2. 条件：仅在 `deleteExamination` 返回 `errno === 0` 时 → 调用 `getList()` 刷新任务列表。（`callId`: activitySet__dailyQuestion__c001__dailyAnswerList） → 结果：表格移除已删除任务并更新总数。 （`src/views/activity/dailyQuestion/questionList.vue#L170-L173`）

### 生成并展示答题任务小程序二维码（`fetch_signup_qrcode`）
- **触发入口**：`二维码列刷新图标` / `@click="getSignUpCode(scope.row)"`（`src/views/activity/dailyQuestion/questionList.vue#L35-L37`）
- **前置条件**：目标行当前无 `signUpCode` 且 `row.id` 非空。
  1. 条件：仅在 `row.id` 存在时 → 调用 `getDailyAnswerSignUpCode` 提交 `shId` 与 `examinationId: row.id` 获取二维码图片地址。（`callId`: activitySet__dailyQuestion__c004__getDailyAnswerSignUpCode） → 结果：成功时写入 `row.signUpCode` 并通过 `list.splice` 刷新该行展示可放大预览的二维码图片。 （`src/views/activity/dailyQuestion/questionList.vue#L228-L237`）

### 生成小程序短链接并复制到剪贴板（`generate_and_copy_short_link`）
- **触发入口**：`短链接 / 弹窗内短链接文本` / `@click.stop="clickShorLink(scope.row)" / @click="copyToClipboard(shortLinkObj.shortLinkUrl)"`（`src/views/activity/dailyQuestion/questionList.vue#L65`, `src/views/activity/dailyQuestion/questionList.vue#L76-L85`）
- **前置条件**：目标任务 `row.id`（或已有 `shortLinkObj.id`）非空。
  1. 条件：仅在 `id` 非空时 → 调用 `getShortLink`，传入 `shId`、`pagePath: 'package-daily/pages/dailyDetail/dailyDetail'` 与 `query: 'id=<id>'`。（`callId`: activitySet__dailyQuestion__c005__getShortLink） → 结果：返回 `errno === 0` 时写入 `shortLinkObj.shortLinkUrl` 与标题并打开短链接弹窗；否则提示 warning。 （`src/views/activity/dailyQuestion/questionList.vue#L249-L269`）
  2. 条件：在短链接弹窗中点击链接文本时 → 执行 `copyToClipboard(shortLinkObj.shortLinkUrl)` 创建临时 `textarea` 调用 `document.execCommand('copy')` 复制链接。 → 结果：链接写入剪贴板并弹出「链接已复制到剪贴板」成功提示。 （`src/views/activity/dailyQuestion/questionList.vue#L83`, `src/views/activity/dailyQuestion/questionList.vue#L239-L247`）

### 跳转新建/编辑答题任务及排名统计子页（`navigate_to_task_edit_and_statistics`）
- **触发入口**：`添加答题任务 / 编辑 / 个人排名 / 地区排名 / 题目统计` / `@click="add()" / @click.stop="update(scope.row)" / @click.stop="goUserRank(scope.row)" / @click.stop="goRegionRank(scope.row)" / @click.stop="goQuestionStat(scope.row)"`（`src/views/activity/dailyQuestion/questionList.vue#L13`, `src/views/activity/dailyQuestion/questionList.vue#L61-L64`）
- **前置条件**：编辑与统计跳转依赖当前行 `scope.row.id`。
  1. 条件：点击「添加答题任务」或行内「编辑」按钮时 → 调用 `$router.push` 跳转至 `/activitySet/questionAdd`（编辑时携带 `query.id = row.id`，新建时不带参数）。 → 结果：进入每日答题任务新增或编辑页。 （`src/views/activity/dailyQuestion/questionList.vue#L208-L221`）
  2. 条件：点击行内「个人排名」「地区排名」或「题目统计」按钮时 → 分别携带 `query.id = row.id` 跳转至 `/activitySet/userRank`、`/activitySet/regionRank` 或 `/activitySet/questionStat`。 → 结果：进入对应的排名榜单或题目作答统计详情页。 （`src/views/activity/dailyQuestion/questionList.vue#L177-L204`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__dailyQuestion__c001__dailyAnswerList` | 初始化/加载 | `GET /admin/dailyAnswer/list` | `db9743f45b926347a800a49b5bda6851b9e2e4758b126f570efb9f50232d9db3` | - | `src/views/activity/dailyQuestion/questionList.vue#L133` |
| `activitySet__dailyQuestion__c002__updatePublishStatus` | 已上线 | `POST /admin/dailyAnswer/updatePublishStatus` | `0324e80774c83bf2a151cbc7a8cdde361ff59b3b863600cba0b03f637736d4b5` | - | `src/views/activity/dailyQuestion/questionList.vue#L149-L153` |
| `activitySet__dailyQuestion__c003__deleteExamination` | 删除 | `POST /admin/dailyAnswer/deleteExamination` | `b7a5c6a50937a86343421dd5c25c6c1cf1eb7acde78cbcdf607244ba539ed513` | - | `src/views/activity/dailyQuestion/questionList.vue#L168` |
| `activitySet__dailyQuestion__c004__getDailyAnswerSignUpCode` | div | `GET /admin/dailyAnswer/getSignUpCode` | `6e67b13fbf8021ae0734df2b1c06ad065d5593a85af9bcb56c794d585824dacc` | if (!row.id) return; | `src/views/activity/dailyQuestion/questionList.vue#L230` |
| `activitySet__dailyQuestion__c005__getShortLink` | 短链接 | `GET /admin/sms/getShortLink` | `a7353e1a607247881daeaf7d327f12df71930fbe8cffd9b878733b88d3628032` | if (!id) return | `src/views/activity/dailyQuestion/questionList.vue#L257-L261` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__dailyQuestion__c001__dailyAnswerList` | `data.list` | `list` | 是 | - | `src/views/activity/dailyQuestion/questionList.vue#L137` |
| `activitySet__dailyQuestion__c001__dailyAnswerList` | `data.total` | `total` | 是 | - | `src/views/activity/dailyQuestion/questionList.vue#L138` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `activitySet__userRank`（参数：id，`src/views/activity/dailyQuestion/questionList.vue#L178-L183`）
  - `push` → `activitySet__regionRank`（参数：id，`src/views/activity/dailyQuestion/questionList.vue#L188-L193`）
  - `push` → `activitySet__questionStat`（参数：id，`src/views/activity/dailyQuestion/questionList.vue#L198-L203`）
  - `push` → `activitySet__questionAdd`（参数：id，`src/views/activity/dailyQuestion/questionList.vue#L209-L214`）
  - `push` → `activitySet__questionAdd`（参数：无，`src/views/activity/dailyQuestion/questionList.vue#L218-L220`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/dailyAnswer/updatePublishStatus`：确认后变更每日答题任务的上下线状态。（`src/views/activity/dailyQuestion/questionList.vue#L149-L153`）
- **[api_mutation]** `POST /admin/dailyAnswer/deleteExamination`：确认后删除指定每日答题任务。（`src/views/activity/dailyQuestion/questionList.vue#L168`）
- **[clipboard]** `document.execCommand('copy')`：点击短链接弹窗中的链接地址后写入系统剪贴板。（`src/views/activity/dailyQuestion/questionList.vue#L239-L247`）
- **[vuex_write]** `PAGE_COMMON_STATE`：页面销毁时通过 `pageStateMixin` 将 `page`、`size` 写入 Vuex `pageCommonState` 以便返回恢复。（`src/views/activity/dailyQuestion/questionList.vue#L121`, `src/common/pageStateMixin.js#L22-L39`）
- **[route_navigation]** `activitySet__questionAdd`：新建或编辑每日答题任务时跳转 `/activitySet/questionAdd`。（`src/views/activity/dailyQuestion/questionList.vue#L209-L220`）
- **[route_navigation]** `activitySet__userRank`：点击「个人排名」跳转 `/activitySet/userRank` 并传递 `id`。（`src/views/activity/dailyQuestion/questionList.vue#L178-L183`）
- **[route_navigation]** `activitySet__regionRank`：点击「地区排名」跳转 `/activitySet/regionRank` 并传递 `id`。（`src/views/activity/dailyQuestion/questionList.vue#L188-L193`）
- **[route_navigation]** `activitySet__questionStat`：点击「题目统计」跳转 `/activitySet/questionStat` 并传递 `id`。（`src/views/activity/dailyQuestion/questionList.vue#L198-L203`）

- **边界/异常**：用户取消上下线或删除确认弹窗 → `publish` 与 `del` 中 `$confirm` Promise 被 reject（未显式 `.catch`），不会发起状态更新或删除请求。（`src/views/activity/dailyQuestion/questionList.vue#L146-L160`, `src/views/activity/dailyQuestion/questionList.vue#L164-L168`）
- **边界/异常**：行记录缺少 `id` 时点击刷新二维码或短链接 → `getSignUpCode` 与 `clickShorLink` 分别通过 `if (!row.id) return` 与 `if (!id) return` 直接中止，不触发接口请求。（`src/views/activity/dailyQuestion/questionList.vue#L229`, `src/views/activity/dailyQuestion/questionList.vue#L251`）
- **边界/异常**：删除当前页最后一条记录 → `delUpdatePage({oldPage: this.page, data: this.list})` 会自动回退页码，避免重新拉取空页。（`src/views/activity/dailyQuestion/questionList.vue#L170-L173`）

## 八、待核实项与不确定性

- 无显式不确定项。
