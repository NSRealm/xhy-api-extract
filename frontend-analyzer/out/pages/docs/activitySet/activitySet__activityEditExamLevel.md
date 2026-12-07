# `/activitySet/activityEditExamLevel` — 活动管理 > 考级活动

- **`pageId`**：`activitySet__activityEditExamLevel` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/activityEditExamLevel.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1881-L1889`

## 一、页面概览

该页面为「活动管理 / 考级活动」编辑路由包装页（`/activitySet/activityEditExamLevel`），不仅在静态路由配置 `meta.hidden: true`，还在 `permission.js` 的 `hiddenPaths` 硬编码隐藏列表中被强制隐藏于左侧菜单；但路由守卫 `beforeEach` 不按 `res.path` 或 `hiddenPaths` 拦截 URL 直达，已登录管理员可直接访问。页面自身不发起直接接口调用，仅挂载共享编辑组件 `<chamberActivityEdit :activityCategoryType="2">`（`comp__views__activity__activityList__chamberActivityEdit`），以考级活动类别复用活动编辑完整能力。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 考级活动」（`/activitySet/activityEditExamLevel`），因静态 `meta.hidden: true` 且命中 `permission.js` 的 `hiddenPaths` 硬编码隐藏，不在左侧导航栏显示，通常由业务列表跳转或 URL 直达进入。
- **URL 参数**：本包装页自身未直接读取路由 `query` 或 `params` 参数（如携带编辑 ID 等参数，由子组件 `chamberActivityEdit` 内部读取）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityEditExamLevel`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，并参与 `getAddRoute` 基于后端 `res.path`（`/activitySet/activityEditExamLevel`）的菜单显隐计算。
- 命中 `permission.js` 硬编码隐藏覆盖：`hiddenPaths.includes('activityEditExamLevel') -> child.meta.hidden = true`，强制从左侧菜单隐藏。
- 未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 或 `hiddenPaths` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 本包装页模板内无独立按钮权限或条件渲染守卫，所有表单与操作区显隐逻辑由共享组件 `chamberActivityEdit`（`:activityCategoryType="2"`）内部控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `chamberActivityEdit`（`comp__views__activity__activityList__chamberActivityEdit`），传入固定属性 `:activityCategoryType="2"`（标识考级活动类别），由其接管表单初始化与数据拉取。；结果：页面呈现考级活动编辑界面，具体接口调用（含分类、报名设置、议程、样式配置等）均由 `src/views/activity/activityList/chamberActivityEdit.vue` 内部执行。 （证据：`src/views/activity/activityList/activityEditExamLevel.vue#L1-L5`, `src/views/activity/activityList/activityEditExamLevel.vue#L7-L16`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__activity__activityList__chamberActivityEdit`（`src/views/activity/activityList/chamberActivityEdit.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__activity__activityList__chamberActivityEdit`：页面直接挂载 `<chamberActivityEdit :activityCategoryType="2"></chamberActivityEdit>`，将考级活动的新增、编辑与保存交互全部委托给该共享组件。（`src/views/activity/activityList/activityEditExamLevel.vue#L1-L5`, `src/views/activity/activityList/activityEditExamLevel.vue#L8-L14`）

- **边界/异常**：排查考级活动表单校验、保存提交或路由参数解析行为 → 本组件仅为薄包装层，仅固定传递 `:activityCategoryType="2"`，所有业务逻辑与接口异常处理均位于 `src/views/activity/activityList/chamberActivityEdit.vue`。（`src/views/activity/activityList/activityEditExamLevel.vue#L1-L16`）

## 八、待核实项与不确定性

- 无显式不确定项。
