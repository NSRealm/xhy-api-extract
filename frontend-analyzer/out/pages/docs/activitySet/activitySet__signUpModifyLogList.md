# `/activitySet/signUpModifyLogList` — 活动管理 > 报名修改日志

- **`pageId`**：`activitySet__signUpModifyLogList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/sign/signUpModifyLogList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1943-L1951`

## 一、页面概览

该页面为「活动管理 / 报名修改日志」列表页（`/activitySet/signUpModifyLogList`，`meta.hidden: true`），左侧菜单默认隐藏，但路由守卫不按 `res.path` 拦截已登录用户的 URL 直达。首屏校验必填参数 `query.suId`（缺失则报错并返回上一页），随后调用 `GET /admin/signUp/signUpModifyLogs` 以卡片形式分页展示报名字段变更日志，支持按报名人搜索、分页浏览与返回上一页；脚本和模板中同时保留了修改详情弹窗及 `GET /admin/modifyLog/logDetailList` 调用逻辑（`editDetail`），但当前卡片模板未绑定点击入口。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的 `/activitySet/signUpModifyLogList`（默认隐藏子页），通常由活动报名管理页携带 `?suId=<报名用户ID>` 跳转进入。
- **URL 参数**：`suId`（query，必填）：报名用户/报名记录 ID，用于查询对应报名修改日志；缺失时弹出错误提示「缺少必要参数」并调用 `returnBack()` 关闭页签返回上一页。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/signUpModifyLogList`） · 静态隐藏：`True`
- 静态路由配置 `meta.hidden: true`，并由 `getAddRoute` 依据后端返回的 `res.path` 决定左侧菜单显隐（默认不在左侧导航栏展示）。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面内搜索输入框、搜索按钮、返回按钮与分页器均无额外 `v-perm` 或条件渲染门禁。
- 卡片中「改前值」与「改后值」经工具函数 `renderValue` 处理后通过 `v-html` 渲染。
- 修改详情弹窗 `<el-dialog :visible.sync="dialogVisible_edit">` 仅在 `dialogVisible_edit` 为 `true` 时显示（默认 `false`）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口（`GET /admin/signUp/signUpModifyLogs`、`GET /admin/modifyLog/logDetailList`）均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.suId` 存在时拉取日志；若 `!this.suId` 则提示错误并回退上一页 → 读取 `suId` 并执行 `getModifyLogs()`，携带 `shId`、`suId`、`page=1`、`size=9` 调用 `signUpModifyLogs` 拉取报名修改日志列表。（覆盖 `callId`: activitySet__signUpModifyLogList__c001__signUpModifyLogs）；结果：将响应中的 `res.modifyLogList` 与 `res.total` 写入 `tableData` 与 `count`，渲染日志卡片列表。 （证据：`src/views/activity/activityList/sign/signUpModifyLogList.vue#L73-L103`）

## 四、用户核心交互流

### 按报名人搜索与分页查询修改日志（`search_and_paginate_modify_logs`）
- **触发入口**：`报名人搜索框 / 搜索按钮 / 清空按钮 / 底部分页器` / `@keyup.enter.native="handleSearch" / @click="handleSearch" / @clear="handleClear" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/activity/activityList/sign/signUpModifyLogList.vue#L8-L9`, `src/views/activity/activityList/sign/signUpModifyLogList.vue#L22-L32`）
- **前置条件**：页面已携带有效 `suId` 进入；搜索、清空与切换每页条数时自动将 `page` 重置为 1。
  1. 条件：触发搜索、清空或分页切换时 → 调用 `getModifyLogs()` 请求 `signUpModifyLogs`（当 `searchUser` 非空时附加 `username` 参数）。（`callId`: activitySet__signUpModifyLogList__c001__signUpModifyLogs） → 结果：刷新日志卡片列表 `tableData` 与总记录数 `count`。 （`src/views/activity/activityList/sign/signUpModifyLogList.vue#L90-L103`, `src/views/activity/activityList/sign/signUpModifyLogList.vue#L116-L128`, `src/views/activity/activityList/sign/signUpModifyLogList.vue#L163-L170`）

### 关闭页签并返回上一页（`return_to_previous_page`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/activity/activityList/sign/signUpModifyLogList.vue#L10`）
- **前置条件**：无额外门禁。
  1. 条件：点击「返回」按钮时 → 依次调用 `this.$closeTagView()` 与 `this.$router.go(-1)`。 → 结果：关闭当前标签页并返回浏览器历史上一页。 （`src/views/activity/activityList/sign/signUpModifyLogList.vue#L108-L111`）

### 弹窗查看单条修改日志详情表（保留逻辑）（`view_modify_log_detail_dialog`）
- **触发入口**：`修改详情表弹窗（editDetail 方法）` / `editDetail(row, index)`（`src/views/activity/activityList/sign/signUpModifyLogList.vue#L34-L45`, `src/views/activity/activityList/sign/signUpModifyLogList.vue#L130-L161`）
- **前置条件**：需通过调用 `editDetail(row, index)` 并传入包含 `row.id` 的日志项触发（当前模板卡片未绑定该点击事件）。
  1. 条件：调用 `editDetail(row, index)` 时 → 调用 `logDetailList({ logId: row.id, shId })` 拉取该条日志的明细字段列表，对每项 `oldValue`、`newValue` 执行 `unescape` 解码并生成序号 `index`，同步标记 `row.readStatus = 1`。（`callId`: activitySet__signUpModifyLogList__c002__logDetailList） → 结果：当 `res.errno === 0` 时写入 `editData` 并打开 `dialogVisible_edit` 详情弹窗；失败或抛异常时弹出警告提示。 （`src/views/activity/activityList/sign/signUpModifyLogList.vue#L130-L161`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__signUpModifyLogList__c001__signUpModifyLogs` | getModifyLogs | `GET /admin/signUp/signUpModifyLogs` | `aa772d358d036166c132ffcc6a92dcd9c26937c5b05ea53b4d26caee38b13fa0` | - | `src/views/activity/activityList/sign/signUpModifyLogList.vue#L99` |
| `activitySet__signUpModifyLogList__c002__logDetailList` | editDetail | `GET /admin/modifyLog/logDetailList` | `787296ca29dce61dab51a9086e92d25a06ae8ccaf8b72b78361893240e73f137` | - | `src/views/activity/activityList/sign/signUpModifyLogList.vue#L132-L135` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/activityList/sign/signUpModifyLogList.vue#L110`）

## 七、副作用与异常边界

- **[route_navigation]** `$router.go(-1)`：缺少 `query.suId` 或点击「返回」按钮时调用 `$closeTagView()` 与 `$router.go(-1)` 回退上一页。（`src/views/activity/activityList/sign/signUpModifyLogList.vue#L77-L81`, `src/views/activity/activityList/sign/signUpModifyLogList.vue#L108-L111`）

- **边界/异常**：URL 缺少必填参数 `query.suId` → `created()` 立即弹出 `this.$message.error('缺少必要参数')` 并执行 `returnBack()` 关闭页签回退，不发起任何接口请求。（`src/views/activity/activityList/sign/signUpModifyLogList.vue#L75-L81`）
- **边界/异常**：模板中保留了修改详情弹窗 `<el-dialog :visible.sync="dialogVisible_edit">` 且脚本定义了 `editDetail(row, index)`，但卡片列表未绑定任何触发事件 → 当前 UI 上无法直接点击打开修改详情弹窗或触发 `logDetailList` 接口，实际日志内容已直接在卡片中平铺展示。（`src/views/activity/activityList/sign/signUpModifyLogList.vue#L13-L21`, `src/views/activity/activityList/sign/signUpModifyLogList.vue#L34-L45`, `src/views/activity/activityList/sign/signUpModifyLogList.vue#L130-L161`）
- **边界/异常**：`getModifyLogs()` 直接读取 `res.modifyLogList` 与 `res.total` 且未对 `await signUpModifyLogs(params)` 加 `try/catch` → 若请求抛出异常，`this.loading` 不会自动复位；同时接口若返回非 0 业务错误码页面未在方法内单独提示。（`src/views/activity/activityList/sign/signUpModifyLogList.vue#L90-L103`）

## 八、待核实项与不确定性

- 无显式不确定项。
