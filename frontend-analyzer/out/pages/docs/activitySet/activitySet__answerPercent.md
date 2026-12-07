# `/activitySet/answerPercent` — 活动管理 > 答案统计

- **`pageId`**：`activitySet__answerPercent` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/question/answerPercent.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2198-L2206`

## 一、页面概览

该页面为「活动管理 / 答案统计」问卷答题统计报告页（`/activitySet/answerPercent`），路由静态配置 `meta.hidden: true` 不直接展示在左侧菜单，路由直达仅要求已登录态且不按 `res.path` 拦截。页面根据 `query.id` 依次拉取问卷详情（`GET /admin/questionnaire/questionnaireDetail`）与表单答题统计（`GET /admin/form/answerStat`），通过折叠本地子组件 `question-stat-item` 递归渲染单选/多选/填空及子表单统计进度，支持调用 `printDom` 打印 A4 报告与返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 答案统计」（`/activitySet/answerPercent`），因 `meta.hidden: true` 不展示在左侧导航菜单，通常由上游问卷管理页面携带 `query.id` 跳转进入。
- **URL 参数**：`id`（query）：问卷 ID，用于调用 `detailList` 获取问卷标题与 `formId`；缺失时 `created` 直接返回，不发起接口请求。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/answerPercent`） · 静态隐藏：`True`
- 静态路由已配置 `meta.hidden: true`，因此默认不在左侧导航菜单展示；同时位于 `asyncRouterMap`，左侧菜单显隐由 `getAddRoute` 结合后端 `res.path`（`/activitySet/answerPercent`）计算。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面主体三态切换：`v-if="loading"` 展示「统计数据加载中...」；`v-else-if="answerList.length"` 展示 `#dashboard` 报告区与底部「打印」按钮；`v-else` 展示「暂无答题统计数据」空状态。
- 子组件 `question-stat-item` 根据题型条件渲染：`v-if="isSubForm"`（`item.questionType === '子表单'`）显示「已填写 {{ item.answerCount || 0 }} 次」；`v-if="hasOptions"`（`!isSubForm && Array.isArray(item.list) && item.list.length > 0`）渲染选项进度条；`v-if="isSubForm && hasSubQuestions"` 递归渲染子题目，`v-else-if="isSubForm && !hasSubQuestions"` 显示「暂无子表单填写数据」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 存在时（`if (!this.id) return`） → 执行 `await this.getDetail()`，携带 `shId` 与 `id` 调用 `detailList` 拉取问卷基础信息。（覆盖 `callId`: activitySet__answerPercent__c001__detailList）；结果：若 `res.errno === 0`，写入 `questionName = res.data.title || ''` 与 `formId = res.data.formId`；非 0 时弹出 `res.errmsg` 警告。 （证据：`src/views/activity/question/answerPercent.vue#L67-L70`, `src/views/activity/question/answerPercent.vue#L88-L97`）
2. **[created]** 条件：仅在 `this.id` 存在且 `getDetail()` 执行完成后 → 开启 `loading = true`，执行 `getPercent()`，携带 `shId`、`formId` 与 `subjectType: 7` 调用 `answerStats` 获取答题统计列表。（覆盖 `callId`: activitySet__answerPercent__c002__answerStats）；结果：成功时写入 `answerList` 并为每题补充从 1 开始的 `index`，交由 `question-stat-item` 递归渲染各题与子表单统计；异常时提示「获取答题统计失败」，最终在 `finally` 中重置 `loading = false`。 （证据：`src/views/activity/question/answerPercent.vue#L19-L26`, `src/views/activity/question/answerPercent.vue#L70-L72`, `src/views/activity/question/answerPercent.vue#L125-L144`）

## 四、用户核心交互流

### 打印问卷答题统计报告（`print_answer_stat_report`）
- **触发入口**：`打印` / `@click="download"`（`src/views/activity/question/answerPercent.vue#L29-L31`）
- **前置条件**：不在加载态且 `answerList.length > 0`（`v-else-if="answerList.length"` 分支已渲染）。
  1. 条件：无条件 → 调用 `printDom`，传入 `parentDom: 'pdfBox'`、标题 `${questionName}(问卷报告)`、`zoom: 1` 及 A4 纸张打印专用 `styleText`。 → 结果：将 `#pdfBox` 内的报告标题、当前计算属性 `printDate` 打印时间及全部题目统计卡片渲染到打印窗口以供打印或另存 PDF。 （`src/views/activity/question/answerPercent.vue#L13-L27`, `src/views/activity/question/answerPercent.vue#L75-L84`, `src/views/activity/question/answerPercent.vue#L99-L124`）

### 关闭标签并返回上一页（`return_to_previous_page`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/activity/question/answerPercent.vue#L7`）
- **前置条件**：页面顶部导航栏已渲染。
  1. 条件：无条件 → 依次调用 `this.$closeTagView()` 关闭当前页签并执行 `this.$router.go(-1)` 回退历史路由。 → 结果：关闭当前标签页并返回来源页面。 （`src/views/activity/question/answerPercent.vue#L146-L149`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__answerPercent__c001__detailList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireDetail` | `c883c0c0575ef23f1ca3bc79e087dcc52dcdbfb34be8ebe36b87a430c7e3199f` | - | `src/views/activity/question/answerPercent.vue#L89-L92` |
| `activitySet__answerPercent__c002__answerStats` | getPercent | `GET /admin/form/answerStat` | `f63c8783ce0a8ad166fbb73ce517b78a73c75db7b9371e95cb01ecd97f60f06d` | - | `src/views/activity/question/answerPercent.vue#L128-L132` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__answerPercent__c001__detailList` | `data.title` | `title` | 是 | - | `src/views/activity/question/answerPercent.vue#L95` |
| `activitySet__answerPercent__c001__detailList` | `data.formId` | `formId` | 是 | - | `src/views/activity/question/answerPercent.vue#L96` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/question/answerPercent.vue#L148`）

## 七、副作用与异常边界

- **[print_or_pdf]** `@/utils/print#printDom`：点击「打印」按钮调用 `printDom` 打印 `#pdfBox` 区域，标题为 `${questionName}(问卷报告)`。（`src/views/activity/question/answerPercent.vue#L45`, `src/views/activity/question/answerPercent.vue#L99-L124`）
- **[route_navigation]** `$router.go(-1)`：点击「返 回」后关闭当前标签页并回退上一级历史记录。（`src/views/activity/question/answerPercent.vue#L146-L149`）

- **边界/异常**：路由缺少 `query.id` → `created()` 在第 69 行直接 `return`，既不拉取问卷详情也不请求答题统计，页面直接落入 `v-else` 显示「暂无答题统计数据」。（`src/views/activity/question/answerPercent.vue#L33-L36`, `src/views/activity/question/answerPercent.vue#L68-L71`）
- **边界/异常**：`detailList` 返回 `res.errno !== 0` → `getDetail()` 弹出 `res.errmsg` 警告后提前返回，`formId` 仍为空字符串，但 `created()` 仍会继续执行 `this.getPercent()` 并以空 `formId` 发起 `answerStats` 请求。（`src/views/activity/question/answerPercent.vue#L70-L71`, `src/views/activity/question/answerPercent.vue#L89-L96`）
- **边界/异常**：`answerStats` 返回业务错误或抛出异常 → `res.errno !== 0` 时弹出 `res.errmsg` 警告；请求抛错时 `catch` 打印错误日志并提示「获取答题统计失败」，`finally` 确保 `loading` 复位为 `false`。（`src/views/activity/question/answerPercent.vue#L133-L143`）

## 八、待核实项与不确定性

- 无显式不确定项。
