# `/activitySet/questionStat` — 活动管理 > 每日答题题目统计

- **`pageId`**：`activitySet__questionStat` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/dailyQuestion/questionStat.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2397-L2404`

## 一、页面概览

该页面为「活动管理 / 每日答题题目统计」页面（`/activitySet/questionStat`），静态路由未隐藏且左侧导航显隐受后端 `res.path` 控制，路由守卫 `beforeEach` 仅要求已登录态且不按 `res.path` 拦截 URL 直达。首屏读取 `query.id` 作为 `examinationId` 调用 `GET /admin/dailyAnswer/questionStat` 展示各题型的抽中次数、答对次数与准确率（支持前端按数值排序），并提供按日期区间重新统计、确认后调用 `GET /admin/dailyAnswer/exportQuestionStat` 导出统计表格及关闭页签返回上一页功能。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 每日答题题目统计」（`/activitySet/questionStat`），静态未隐藏，可通过后端下发菜单路径进入或由每日答题管理列表携带 `query.id` 跳转进入。
- **URL 参数**：`query.id`：每日答题活动/试卷 ID，写入 `this.id`，作为 `examinationId` 传入题目统计查询与导出接口。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/questionStat`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/questionStat` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面内无按钮权限指令或条件渲染分支；「准确率」列绑定自定义数值排序方法 `:sort-method="sortByPrecision"` 并拼接 `%` 展示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均归属 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` + `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 `this.$route.query.id` 赋值 `this.id`，随后调用 `getList()` 传入 `shId` 与 `examinationId: this.id`（未选日期范围时不传 `startTime`/`endTime`）请求 `questionStat` 拉取题目统计全量列表。（覆盖 `callId`: activitySet__questionStat__c001__questionStat）；结果：若 `res.errno === 0`，将每条数据的 `answerTimes`、`rightTimes`、`precision` 补齐默认值 `0` 后渲染至表格；失败时警告提示 `res.errmsg`。 （证据：`src/views/activity/dailyQuestion/questionStat.vue#L54-L80`）

## 四、用户核心交互流

### 按统计时段筛选题目统计数据（`filter_question_stat_by_date`）
- **触发入口**：`统计时段日期范围选择器` / `@change="getList"`（`src/views/activity/dailyQuestion/questionStat.vue#L7-L18`）
- **前置条件**：日期范围可清空（不选时统计全部时段）。
  1. 条件：选择或清空日期范围时 → 调用 `getList()`，当 `dateRange && dateRange.length === 2` 时附带 `startTime: dateRange[0]` 与 `endTime: dateRange[1]` 请求 `questionStat`。（`callId`: activitySet__questionStat__c001__questionStat） → 结果：刷新表格中的抽中次数、答对次数与准确率统计数据。 （`src/views/activity/dailyQuestion/questionStat.vue#L62-L80`）

### 确认并导出每日答题题目统计文件（`export_question_stat`）
- **触发入口**：`导出` / `@click="handleExport"`（`src/views/activity/dailyQuestion/questionStat.vue#L20`）
- **前置条件**：需通过二次确认弹窗「您确定要导出题目统计吗？」。
  1. 条件：用户在 `$confirm` 弹窗点击确认后 → 展示全屏 loading，传入 `shId`、`examinationId: this.id` 及当前已选 `startTime`/`endTime` 调用 `exportQuestionStat`。（`callId`: activitySet__questionStat__c002__exportQuestionStat） → 结果：若 `res.errno === 0`，设置 `window.location.href = res.data` 下载导出文件；失败时弹出警告；`finally` 中关闭 loading。 （`src/views/activity/dailyQuestion/questionStat.vue#L81-L108`）

### 关闭页签并返回上一页（`return_parent_page`）
- **触发入口**：`返回` / `@click="returnParentPage"`（`src/views/activity/dailyQuestion/questionStat.vue#L21`）
- **前置条件**：无特殊前置条件。
  1. 条件：无条件 → 执行 `returnParentPage()`，调用 `this.$closeTagView()` 关闭当前页签并调用 `this.$router.go(-1)` 返回上一页。 → 结果：退出题目统计页并返回上游每日答题列表。 （`src/views/activity/dailyQuestion/questionStat.vue#L109-L112`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__questionStat__c001__questionStat` | 不选则统计全部 | `GET /admin/dailyAnswer/questionStat` | `db87f2071ec7d9d1c57091a7fe8c732c26964d577ea03be90302e7f11cbcbbdf` | - | `src/views/activity/dailyQuestion/questionStat.vue#L71` |
| `activitySet__questionStat__c002__exportQuestionStat` | 导出 | `GET /admin/dailyAnswer/exportQuestionStat` | `623dd01f7a9ba99169b20008d2c5430d54200a52e0ad5ee6c5de96527f8dec1e` | - | `src/views/activity/dailyQuestion/questionStat.vue#L99` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/dailyQuestion/questionStat.vue#L111`）

## 七、副作用与异常边界

- **[file_export]** `GET /admin/dailyAnswer/exportQuestionStat`：点击「导出」并确认后请求后端导出题目统计文件并通过 `window.location.href = res.data` 触发下载。（`src/views/activity/dailyQuestion/questionStat.vue#L99-L106`）
- **[route_navigation]** `history:-1`：点击「返回」按钮关闭页签并回退浏览器路由历史。（`src/views/activity/dailyQuestion/questionStat.vue#L109-L112`）

- **边界/异常**：URL 缺少 `query.id` 时直接访问页面 → `created()` 未判空即以 `examinationId: undefined` 调用 `questionStat`，列表与导出均依赖后端对缺参的容错响应。（`src/views/activity/dailyQuestion/questionStat.vue#L54-L71`）
- **边界/异常**：混入 `pageStateMixin` 但未声明 `needSetDataKeyMixin` → 离开页面时 `beforeDestroy` 仅向 Vuex 写入空对象 `{}`，当前选中的 `dateRange` 不会被缓存恢复。（`src/views/activity/dailyQuestion/questionStat.vue#L45-L53`, `src/common/pageStateMixin.js#L22-L28`）

## 八、待核实项与不确定性

- 无显式不确定项。
