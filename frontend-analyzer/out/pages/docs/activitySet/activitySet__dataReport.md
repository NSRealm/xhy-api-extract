# `/activitySet/dataReport` — 活动管理 > 数据上报

- **`pageId`**：`activitySet__dataReport` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/dataReport/dataReport.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2242-L2249`

## 一、页面概览

该页面为「活动管理 / 数据上报」列表包装页（`/activitySet/dataReport`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且不按 `res.path` 拦截。页面自身不含直接后端接口调用或独立表格逻辑，仅挂载共享列表组件 `questionList`（`comp__views__activity__question__questionList`）并传入固定配置 `pageType: { type: 7, title: '数据上报' }`，将数据上报项目的列表查询、发布、复制、删除、二维码/短链分享及跳转流转全部委托给该共享组件处理。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 数据上报」（`/activitySet/dataReport`），当后端返回的菜单路径包含 `/activitySet/dataReport` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本包装页面未直接读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/dataReport`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/dataReport` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 包装页本身无独立按钮、权限指令或条件渲染门禁，无条件渲染 `<questionList :pageType="pageType"></questionList>`；实际业务操作按钮的显隐与禁用均由共享组件 `questionList` 依据 `pageType.type === 7` 控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `questionList`（`comp__views__activity__question__questionList`），传入 `pageType: { type: 7, title: '数据上报' }`。；结果：以「数据上报」（`type: 7`）模式加载并展示问卷/上报管理列表界面，后续接口拉取、筛选、发布、复制、删除与小程序码生成均在 `questionList` 内完成。 （证据：`src/views/activity/dataReport/dataReport.vue#L1-L31`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__activity__question__questionList`（`src/views/activity/question/questionList.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__activity__question__questionList`：无条件挂载 `questionList` 并传入 `pageType: { type: 7, title: '数据上报' }`，将全部列表查询、写操作与页面跳转委托给该共享组件。（`src/views/activity/dataReport/dataReport.vue#L1-L22`）

- **边界/异常**：入口包装页自身未实现任何参数校验、接口请求或异常处理 → 列表加载失败、空数据状态或操作异常均完全由共享组件 `questionList` 内部逻辑处理。（`src/views/activity/dataReport/dataReport.vue#L1-L31`）

## 八、待核实项与不确定性

- 无显式不确定项。
