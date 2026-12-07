# `/activitySet/regionRank` — 活动管理 > 每日答题地区排名

- **`pageId`**：`activitySet__regionRank` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/dailyQuestion/regionRank.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2390-L2397`

## 一、页面概览

该页面为「活动管理 / 每日答题地区排名」统计展示与导出页（`/activitySet/regionRank`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅校验登录态且无超管级别拦截。首屏依据 `query.id` 调用 `GET /admin/dailyAnswer/regionRank` 拉取各地区参与人数、新增人数、答题次数、总分与准确率统计表，支持按日期范围筛选及多列前端排序，并可通过「导出」调用 `GET /admin/dailyAnswer/exportRegionRank` 直接下载统计文件或点击「返回」回退上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 每日答题地区排名」（`/activitySet/regionRank`），当后端 `res.path` 包含该路径时在左侧导航可见，通常由每日答题管理列表页携带 `?id=<答题活动ID>` 跳转进入。
- **URL 参数**：`query.id`：目标每日答题考试 ID（作为 `examinationId` 传给后端统计与导出接口）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/regionRank`） · 静态隐藏：`False`
- 静态路由未配置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/regionRank` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫与 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面顶部始终展示统计时段日期范围选择器、「导出」与「返回」按钮，表格内「人数」「新增人数」「答题次数」「答题总分」与「准确率」（使用自定义 `sortByPrecision`）均开启前端排序，无按钮级权限或条件显隐门禁。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 2 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（`pageStateMixin.created` 先于组件 `created` 执行） → 以 `this.$route.fullPath` 为键，从 Vuex `state.pageCommonState` 恢复已缓存字段（本页注册 `needSetDataKeyMixin = ['page', 'size']`，但表格未渲染分页器）；销毁时在 `beforeDestroy` 写回 `PAGE_COMMON_STATE`。；结果：保持 `page`/`size` 状态与 Vuex 同步。 （证据：`src/common/pageStateMixin.js#L10-L28`, `src/views/activity/dailyQuestion/regionRank.vue#L49`, `src/views/activity/dailyQuestion/regionRank.vue#L62`）
2. **[created]** 条件：无条件 → 读取 `this.$route.query.id` 赋值给 `id`，并调用 `getList()` 发起 `regionRank({ shId, examinationId: this.id })`（默认 `dateRange=null` 不传起止时间，统计全部时段）。（覆盖 `callId`: activitySet__regionRank__c001__regionRank）；结果：若 `errno !== 0` 则弹出警告；成功时为每条地区数据补齐序号 `index` 及空值兜底 0（`increaseUser`、`score`、`partakeNum`、`accountUser`），渲染地区排行表格。 （证据：`src/views/activity/dailyQuestion/regionRank.vue#L61-L95`）

## 四、用户核心交互流

### 按统计时段筛选地区排名（`filter_region_rank_by_date`）
- **触发入口**：`统计时段日期范围选择器` / `@change="getList"`（`src/views/activity/dailyQuestion/regionRank.vue#L7-L18`）
  1. 条件：选择或清空日期区间时（`dateRange.length === 2` 时附带 `startTime` 与 `endTime`，否则统计全部） → 调用 `getList()` 重新请求 `regionRank` 拉取指定时间段内的地区统计排行。（`callId`: activitySet__regionRank__c001__regionRank） → 结果：刷新表格各地区人数、新增人数、答题次数、总分与准确率展示。 （`src/views/activity/dailyQuestion/regionRank.vue#L71-L95`）

### 导出每日答题地区排名文件（`export_region_rank`）
- **触发入口**：`导出` / `@click="handleExport"`（`src/views/activity/dailyQuestion/regionRank.vue#L20`）
- **前置条件**：需通过 `$confirm('您确定要导出地区排行吗？', '导出')` 二次确认。
  1. 条件：用户确认导出提示后 → 开启全屏 loading（文案「文件导出中...」），携带 `shId`、`examinationId` 及已选的 `startTime`/`endTime` 调用 `exportRegionRank`。（`callId`: activitySet__regionRank__c002__exportRegionRank） → 结果：在 `finally` 中关闭 loading；`errno !== 0` 时弹出警告，成功时直接将 `window.location.href` 指向 `res.data` 触发浏览器文件下载。 （`src/views/activity/dailyQuestion/regionRank.vue#L96-L123`）

### 关闭标签页并返回上级页面（`return_parent_page`）
- **触发入口**：`返回` / `@click="returnParentPage"`（`src/views/activity/dailyQuestion/regionRank.vue#L21`）
  1. 条件：无条件 → 执行 `returnParentPage()`，调用 `this.$closeTagView()` 关闭当前页签并执行 `this.$router.go(-1)`。 → 结果：返回进入本页前的每日答题上游页面。 （`src/views/activity/dailyQuestion/regionRank.vue#L124-L127`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__regionRank__c001__regionRank` | 不选则统计全部 | `GET /admin/dailyAnswer/regionRank` | `bf796cd695f09f8dbef0072051011ca048723121b9f29781fa2fa5bc2aba07e2` | - | `src/views/activity/dailyQuestion/regionRank.vue#L80` |
| `activitySet__regionRank__c002__exportRegionRank` | 导出 | `GET /admin/dailyAnswer/exportRegionRank` | `98ec25eba811a03aef602a7fdd1d8097a4e6a46250b405e2798438553f8420c2` | - | `src/views/activity/dailyQuestion/regionRank.vue#L114` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/dailyQuestion/regionRank.vue#L126`）

## 七、副作用与异常边界

- **[file_export]** `GET /admin/dailyAnswer/exportRegionRank`：请求后端生成地区排名导出文件并通过 `window.location.href = res.data` 触发浏览器下载。（`src/views/activity/dailyQuestion/regionRank.vue#L114-L121`）
- **[route_navigation]** `$router.go(-1)`：点击「返回」关闭当前标签页并回退上一路由。（`src/views/activity/dailyQuestion/regionRank.vue#L124-L127`）
- **[vuex_write]** `PAGE_COMMON_STATE`：页面销毁时由 `pageStateMixin` 将 `page`、`size` 写入 Vuex `pageCommonState[$route.fullPath]`。（`src/common/pageStateMixin.js#L22-L39`, `src/views/activity/dailyQuestion/regionRank.vue#L62`）

- **边界/异常**：接口返回字段 `precision` 为字符串或空值时按准确率列排序 → `sortByPrecision(a, b)` 直接执行 `a.precision - b.precision` 数值相减排序；数值列 `accountUser`/`increaseUser`/`partakeNum`/`score` 已在加载时将假值兜底为 0。（`src/views/activity/dailyQuestion/regionRank.vue#L32-L36`, `src/views/activity/dailyQuestion/regionRank.vue#L68-L70`, `src/views/activity/dailyQuestion/regionRank.vue#L84-L91`）
- **边界/异常**：导出接口成功但 `res.data` 为空或非法地址 → `handleExport` 未对 `res.data` 做判空保护，直接执行 `window.location.href = res.data`。（`src/views/activity/dailyQuestion/regionRank.vue#L114-L119`）

## 八、待核实项与不确定性

- 无显式不确定项。
