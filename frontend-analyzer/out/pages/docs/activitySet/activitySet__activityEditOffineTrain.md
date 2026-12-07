# `/activitySet/activityEditOffineTrain` — 活动管理 > 线下培训

- **`pageId`**：`activitySet__activityEditOffineTrain` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/activityEditOffineTrain.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1890-L1898`

## 一、页面概览

该页面为「活动管理 / 线下培训」活动编辑包装页（`/activitySet/activityEditOffineTrain`），静态路由与 `permission.js` 硬编码列表均将其在左侧导航中隐藏，但路由守卫不阻止已登录管理员 URL 直达。页面自身不发起任何后端接口请求，仅在模板中挂载共享组件 `chamberActivityEdit`（`comp__views__activity__activityList__chamberActivityEdit`）并传入固定属性 `:activityCategoryType="6"`，将线下培训活动的详情加载、表单编辑与保存逻辑全部委托给该共享组件。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 线下培训」（`/activitySet/activityEditOffineTrain`），默认在左侧菜单隐藏，由上游活动列表页跳转或 URL 直达进入。
- **URL 参数**：包装页组件自身未读取路由 `query` 或 `params` 参数（编辑态活动 ID 等参数由内嵌共享组件 `chamberActivityEdit` 内部读取）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityEditOffineTrain`） · 静态隐藏：`True`
- 静态路由已配置 `meta.hidden: true`，并经 `getAddRoute` 按后端 `res.path` 进行菜单处理。
- `permission.js` 对 `/activitySet` 下 `hiddenPaths`（包含 `'activityEditOffineTrain'`）强制执行 `child.meta.hidden = true`，确保左侧导航栏始终隐藏该菜单项。
- 未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 或 `meta.hidden` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 包装页模板仅包含 `<div><chamberActivityEdit :activityCategoryType="6"></chamberActivityEdit></div>`，无额外页面级显隐或禁用控制（具体表单与操作权限由 `chamberActivityEdit` 内部按 `activityCategoryType === 6` 控制）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `chamberActivityEdit`，传入固定属性 `:activityCategoryType="6"` 以启用线下培训活动编辑模式。；结果：由 `chamberActivityEdit` 接管线下培训活动的数据初始化、表单配置及提交保存流程。 （证据：`src/views/activity/activityList/activityEditOffineTrain.vue#L1-L5`, `src/views/activity/activityList/activityEditOffineTrain.vue#L8-L15`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__activity__activityList__chamberActivityEdit`（`src/views/activity/activityList/chamberActivityEdit.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__activity__activityList__chamberActivityEdit`：页面加载后即渲染共享组件 `chamberActivityEdit` 并传入 `activityCategoryType=6`，业务数据读写与页面跳转均在子组件内执行。（`src/views/activity/activityList/activityEditOffineTrain.vue#L2-L4`）

- **边界/异常**：后端菜单权限 `res.path` 中包含 `/activitySet/activityEditOffineTrain` → `permission.js` 的 `hiddenPaths` 硬编码覆盖仍会将其 `meta.hidden` 置为 `true`，左侧菜单不展示，但业务跳转与 URL 直达不受影响。（`src/permission.js#L105-L111`）

## 八、待核实项与不确定性

- 无显式不确定项。
