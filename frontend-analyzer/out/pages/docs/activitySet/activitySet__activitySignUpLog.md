# `/activitySet/activitySignUpLog` — 活动管理 > 报名日志

- **`pageId`**：`activitySet__activitySignUpLog` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/activity/activityList/sign/activitySignUpLog.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1979-L1987`

## 一、页面概览

该页面为「活动管理 / 报名日志」只读列表页（`/activitySet/activitySignUpLog`），静态配置了 `meta.hidden: true` 隐藏于左侧菜单，路由守卫不按 `res.path` 拦截 URL 直达，仅校验登录态。进入页面后读取路由 query 参数 `title`（当前活动名称）与 `id`（活动 ID），调用 `GET /admin/activity_user/listIntendedUser` 分页展示意向访问/报名日志（会员身份、联系电话、姓名、单位名称、单位职务、首次/最后访问时间与访问次数），支持分页浏览及点击「返回」退回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 报名日志」（`/activitySet/activitySignUpLog`），静态隐藏于左侧导航栏，由上游活动列表/报名管理页携带 `?id=<活动ID>&title=<活动标题>` 跳转进入。
- **URL 参数**：`query.title`：当前活动名称，直接展示在页面顶部标题栏。；`query.id`：当前活动 ID，作为 `activityId` 传给 `getActivityLog` 接口查询报名日志。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activitySignUpLog`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，不展示在左侧导航栏；其路径 `/activitySet/activitySignUpLog` 仍受 `getAddRoute` 后端 `res.path` 菜单树匹配规则管辖。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面内无额外按钮权限指令、功能开关或条件渲染门禁；原筛选下拉框及状态列在模板中已注释停用。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 1 个后端接口位于 `xhy-api` 服务，经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `this.$route.query` 读取 `title` 与 `id`，随后调用 `getSignUpLog()`，携带 Vuex `this.$store.state.shId`、`page=1`、`limit=10`、`activityId` 请求 `getActivityLog` 拉取活动意向报名日志。（覆盖 `callId`: activitySet__activitySignUpLog__c001__getActivityLog）；结果：当 `res.errno === 0` 时，更新 `tableData = res.data.list || {}` 与 `count = res.data.count || 0` 并渲染表格。 （证据：`src/views/activity/activityList/sign/activitySignUpLog.vue#L52-L75`）

## 四、用户核心交互流

### 分页查询活动报名日志（`paginate_signup_log`）
- **触发入口**：`底部分页器` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/activity/activityList/sign/activitySignUpLog.vue#L28-L32`）
  1. 条件：切换页码或每页条数时 → 更新 `page` 或 `size` 并调用 `getSignUpLog()` 发起 `getActivityLog` 分页查询（注：`handleSizeChange` 中写为 `this.pager = 1` 而非 `this.page = 1`）。（`callId`: activitySet__activitySignUpLog__c001__getActivityLog） → 结果：刷新表格日志记录与总条数 `count`。 （`src/views/activity/activityList/sign/activitySignUpLog.vue#L59-L75`, `src/views/activity/activityList/sign/activitySignUpLog.vue#L81-L90`）

### 点击返回退回上一页（`return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/activity/activityList/sign/activitySignUpLog.vue#L14`）
  1. 条件：无条件 → 执行 `returnBack()`，调用 `this.$closeTagView()` 关闭当前页签并执行 `this.$router.go(-1)` 返回上一路由。 → 结果：关闭当前标签页并回到来源页面。 （`src/views/activity/activityList/sign/activitySignUpLog.vue#L77-L80`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activitySignUpLog__c001__getActivityLog` | getSignUpLog | `GET /admin/activity_user/listIntendedUser` | `bd0904364c897a0604ee11b312fa657e270d8111462f98c3a76a00c452db5ad7` | - | `src/views/activity/activityList/sign/activitySignUpLog.vue#L66` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__activitySignUpLog__c001__getActivityLog` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/sign/activitySignUpLog.vue#L70` |
| `activitySet__activitySignUpLog__c001__getActivityLog` | `data.count` | `count` | 是 | - | `src/views/activity/activityList/sign/activitySignUpLog.vue#L71` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/activityList/sign/activitySignUpLog.vue#L79`）

## 七、副作用与异常边界

- **[route_navigation]** `router.go(-1)`：点击右上角「返回」关闭当前 TagView 并后退一级浏览器路由历史。（`src/views/activity/activityList/sign/activitySignUpLog.vue#L77-L80`）

- **边界/异常**：`handleSizeChange` 修改每页条数时当前 `page > 1` → 源码第 83 行误将页码重置写为 `this.pager = 1`（实际响应式字段为 `this.page`），切换每页条数时不会将页码归 1，可能导致请求越界空页。（`src/views/activity/activityList/sign/activitySignUpLog.vue#L47-L49`, `src/views/activity/activityList/sign/activitySignUpLog.vue#L81-L85`）
- **边界/异常**：接口返回 `res.data.list` 为空或未定义 → 第 70 行兜底赋值写为 `this.tableData = res.list || {}`（空对象而非空数组），可能引发 `el-table` 的 `:data` 类型校验警告；此外当 `res.errno !== 0` 时未做弹窗提示。（`src/views/activity/activityList/sign/activitySignUpLog.vue#L67-L73`）

## 八、待核实项与不确定性

- 无显式不确定项。
