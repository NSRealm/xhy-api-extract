# `/activitySet/activityIconList` — 活动管理 > 活动工具栏

- **`pageId`**：`activitySet__activityIconList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/activityIconList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2043-L2051`

## 一、页面概览

该页面为「活动管理 / 活动工具栏」配置页（`/activitySet/activityIconList`），静态配置 `meta.hidden: true` 并受后端 `res.path` 控制左侧菜单显隐，路由直达仅要求已登录态且不按 `res.path` 拦截。首屏从路由 `query.id` 读取活动 ID 并调用 `GET /admin/activity/{*}/detailV3` 获取活动标题（经 `flattenActivityDetailVo` 双轨扁平化转换），请求完成后解除 `loading` 并挂载共享图标配置组件 `<home-icon>`（`comp__views__set__homeIcon__homeIcon`），传入 `subject-id`、`page-title` 与 `icon-type="activity"` 承载活动工具栏维护交互。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 活动工具栏」（`/activitySet/activityIconList`），静态配置 `meta.hidden: true`，通常由活动列表操作入口携带 `query.id` 跳转进入。
- **URL 参数**：`query.id`：目标活动 ID，用于调用活动详情接口 `activityDetail` 并作为 `:subject-id="String(activityId)"` 传入子组件 `home-icon`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityIconList`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，并由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/activityIconList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面外层容器绑定 `v-loading="loading"`（初始为 `true`），共享组件 `<home-icon>` 仅在 `v-if="!loading"`（即首屏 `activityDetail` 请求返回并置 `loading = false` 后）渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用的 1 个后端接口（`GET /admin/activity/{*}/detailV3`）归属 `xhy-api` 服务，经 Spring Security `AuthenticationFilter` + `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `this.$route.query` 提取 `id` 赋值给 `activityId`，携带 `shId` 与路径参数 `id` 调用 `activityDetail` 获取活动详情（响应经 `flattenActivityDetailVo` 处理），读取 `res?.data?.title` 赋值给 `actTitle`，随后将 `loading` 置为 `false`。（覆盖 `callId`: activitySet__activityIconList__c001__activityDetail）；结果：获取活动标题并关闭外层 loading，满足 `v-if="!loading"` 条件从而触发 `<home-icon>` 渲染。 （证据：`src/views/activity/activityList/activityIconList.vue#L28-L36`）
2. **[mounted]** 条件：仅在 `!loading`（即 `activityDetail` 完成后）成立时 → 渲染共享组件 `home-icon`（`comp__views__set__homeIcon__homeIcon`），传入 `:subject-id="String(activityId)"`、`:page-title="actTitle"` 与固定属性 `icon-type="activity"`。；结果：由 `src/views/set/homeIcon/homeIcon.vue` 接管活动工具栏图标的列表展示、新增、编辑与排序等全部交互。 （证据：`src/views/activity/activityList/activityIconList.vue#L2-L4`, `src/views/activity/activityList/activityIconList.vue#L9`, `src/views/activity/activityList/activityIconList.vue#L16-L18`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activityIconList__c001__activityDetail` | 初始化 | `GET /admin/activity/{*}/detailV3` | `675ee4dc9551bc3916c62ba16a89e963407f02b37dcd060eae934284721e76fc` | - | `src/views/activity/activityList/activityIconList.vue#L31-L33` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__activityIconList__c001__activityDetail` | `<untraceable>` | `title` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityList/activityIconList.vue#L34` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__set__homeIcon__homeIcon`（`src/views/set/homeIcon/homeIcon.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__set__homeIcon__homeIcon`：在活动详情加载完成后挂载 `<home-icon icon-type="activity">`，将活动工具栏图标配置的所有增删改查交互委托给该共享组件执行。（`src/views/activity/activityList/activityIconList.vue#L3`, `src/views/activity/activityList/activityIconList.vue#L16-L18`）

- **边界/异常**：URL 缺少 `query.id` 或 `activityDetail` 请求抛出异常 → `created()` 未校验 `id` 为空，且 `await activityDetail(...)` 未包裹 `try/catch/finally`；若请求失败抛出异常，将不会执行 `this.loading = false`，导致页面持续处于 loading 状态且 `<home-icon>` 无法挂载。（`src/views/activity/activityList/activityIconList.vue#L2-L3`, `src/views/activity/activityList/activityIconList.vue#L28-L36`）

## 八、待核实项与不确定性

- **[untraceable_response_transform]**（`refId=activitySet__activityIconList__d001`）：`activityDetail`（`GET /admin/activity/{*}/detailV3`）的响应经 `flattenActivityDetailVo` 双轨展开/重塑（存在 `vo.activity` 时扁平化映射，否则原样透传），导致消费字段 `title` 无法唯一静态追溯至原始响应路径。（`src/views/activity/activityList/activityIconList.vue#L31-L34`）
