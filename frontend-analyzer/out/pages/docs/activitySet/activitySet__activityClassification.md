# `/activitySet/activityClassification` — 活动管理 > 活动分类管理

- **`pageId`**：`activitySet__activityClassification` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityClassification/activityClassification.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1809-L1817`

## 一、页面概览

该页面为「活动管理 / 活动分类管理」路由包装页（`/activitySet/activityClassification`），静态路由配置 `meta.hidden: true` 并受后端菜单 `res.path` 控制左侧导航显隐，而路由守卫仅要求已登录态且不按 `res.path` 拦截 URL 直达。页面自身不发起任何直接接口请求，也不读取路由参数或维护本地状态，仅在模板中挂载共享标签管理组件 `<Tag :type="16">`（`comp__components__tagComponents__Tag`），由该共享组件承载活动分类的查询、新增、编辑与状态切换能力。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 活动分类管理」（`/activitySet/activityClassification`），静态配置 `meta.hidden: true`，通常由活动管理相关入口或后端下发菜单路径进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityClassification`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，并由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/activityClassification` 动态控制左侧导航菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 本包装页模板内无独立按钮权限或条件渲染守卫，所有交互与展示由子组件 `Tag`（`:type="16"`）内部控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `Tag`（`comp__components__tagComponents__Tag`），向其传入固定属性 `:type="16"`（活动分类业务类型），将分类管理初始化与数据加载委托给该共享组件。；结果：页面展示活动分类管理表格与操作界面，实际接口调用由 `src/components/tagComponents/Tag.vue` 内部完成。 （证据：`src/views/activity/activityClassification/activityClassification.vue#L1-L3`, `src/views/activity/activityClassification/activityClassification.vue#L6-L15`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：页面直接挂载 `<Tag :type="16"></Tag>`，由共享组件内部执行活动分类展示、状态变更及二维码刷新等相关接口操作。（`src/views/activity/activityClassification/activityClassification.vue#L1-L3`, `src/views/activity/activityClassification/activityClassification.vue#L6-L12`）

- **边界/异常**：需要排查活动分类接口请求、按钮权限或异常处理逻辑 → 本页面仅作为薄包装层传入 `:type="16"`，具体请求与错误处理均位于共享组件 `src/components/tagComponents/Tag.vue` 中。（`src/views/activity/activityClassification/activityClassification.vue#L1-L17`）

## 八、待核实项与不确定性

- 无显式不确定项。
