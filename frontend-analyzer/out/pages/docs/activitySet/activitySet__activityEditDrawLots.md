# `/activitySet/activityEditDrawLots` — 活动管理 > 抽签活动

- **`pageId`**：`activitySet__activityEditDrawLots` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/activityEditDrawLots.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1872-L1880`

## 一、页面概览

该页面为「活动管理 / 抽签活动」（`/activitySet/activityEditDrawLots`）薄包装页，静态路由声明 `meta.hidden: true` 且 `permission.js` 亦硬编码将其隐藏，左侧菜单不展示，但 URL 直达仅校验登录态且不按 `res.path` 拦截。页面本身无直接后端接口调用、无路由参数读取与本地状态，全部抽签活动创建、编辑与保存能力均通过挂载共享组件 `chamberActivityEdit` 并传入 `:activityCategoryType="3"` 完成。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 抽签活动」（`/activitySet/activityEditDrawLots`），因静态 `meta.hidden: true` 及 `permission.js` 硬编码隐藏不会在左侧导航展示，由活动列表页选择新建或编辑抽签活动时跳转进入。
- **URL 参数**：本包装组件本身未直接读取路由 `query` 或 `params` 参数（具体活动 ID、审核或编辑模式等参数由内部挂载的共享组件 `chamberActivityEdit` 读取处理）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityEditDrawLots`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，并且 `src/permission.js` 的 `hiddenPaths.includes('activityEditDrawLots')` 会再次强制将 `child.meta.hidden` 置为 `true`，左侧菜单始终不显示该项。
- 未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；`beforeEach` 路由守卫不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 包装页模板无独立按钮或显隐条件，页面内所有表单区块与操作按钮的权限/显隐均由共享组件 `chamberActivityEdit` 按 `activityCategoryType=3`（抽签活动）控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `chamberActivityEdit`，固定传入 `:activityCategoryType="3"` 标识当前为抽签活动编辑模式。；结果：由 `chamberActivityEdit` 接管路由参数解析、活动详情拉取及抽签活动表单初始化。 （证据：`src/views/activity/activityList/activityEditDrawLots.vue#L1-L16`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__activity__activityList__chamberActivityEdit`（`src/views/activity/activityList/chamberActivityEdit.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__activity__activityList__chamberActivityEdit`：页面直接渲染 `chamberActivityEdit` 并传入 `activityCategoryType=3`，所有接口读写与导航均在共享组件内部发生。（`src/views/activity/activityList/activityEditDrawLots.vue#L3`）

- **边界/异常**：直接访问 `/activitySet/activityEditDrawLots` 且未携带编辑所需的活动 query 参数 → 包装页不做前置参数校验，直接交由 `chamberActivityEdit` 按新建抽签活动或默认分支逻辑处理。（`src/views/activity/activityList/activityEditDrawLots.vue#L1-L16`）

## 八、待核实项与不确定性

- 无显式不确定项。
