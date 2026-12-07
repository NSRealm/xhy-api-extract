# `/activitySet/activityEditSports` — 活动管理 > 体育赛事

- **`pageId`**：`activitySet__activityEditSports` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/activityEditSports.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1900-L1908`

## 一、页面概览

该页面为「活动管理 / 体育赛事」活动创建与编辑包装页（`/activitySet/activityEditSports`），路由静态配置了 `meta.hidden: true` 且在 `permission.js` 中硬编码强制隐藏于左侧菜单，但路由守卫不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。页面本身不包含直接后端接口调用或独立表单逻辑，仅挂载共享组件 `chamberActivityEdit`（`comp__views__activity__activityList__chamberActivityEdit`）并传入固定属性 `:activityCategoryType="4"`（体育赛事类别），全部数据加载、表单编辑与保存流转均委托该共享组件完成。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 体育赛事」（`/activitySet/activityEditSports`），不在左侧导航栏展示，通常由上游活动管理列表页或新建体育赛事入口通过路由跳转进入，或由已登录管理员通过 URL 直达。
- **URL 参数**：当前包装组件未直接读取路由 `query` 或 `params` 参数（实际编辑态所需的活动 ID 等参数由内部挂载的共享组件 `chamberActivityEdit` 自行读取）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityEditSports`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，且属于受后端 `res.path` 匹配的动态路由路径 `/activitySet/activityEditSports`。
- `src/permission.js` 第 107 行存在硬编码隐藏覆盖 `hiddenPaths.includes('activityEditSports') -> child.meta.hidden = true`，强制该路由在左侧导航栏保持隐藏（仅影响菜单显隐，不拦截访问）。
- 未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，也不因 `meta.hidden` 或硬编码隐藏列表拦截访问，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 当前包装页面无独立按钮或条件渲染门禁，无条件挂载共享组件 `<chamberActivityEdit :activityCategoryType="4"></chamberActivityEdit>`；页面内部表单项、按钮显隐与权限门禁均由共享组件 `chamberActivityEdit` 内部控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `chamberActivityEdit`（`comp__views__activity__activityList__chamberActivityEdit`），传入固定 props `:activityCategoryType="4"` 以体育赛事模式初始化活动编辑界面。；结果：展示体育赛事活动创建/编辑表单，后续接口请求、表单校验、弹窗交互及保存跳转均由 `chamberActivityEdit` 内部执行。 （证据：`src/views/activity/activityList/activityEditSports.vue#L1-L16`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__activity__activityList__chamberActivityEdit`（`src/views/activity/activityList/chamberActivityEdit.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__activity__activityList__chamberActivityEdit`：页面无条件挂载 `chamberActivityEdit` 并传入 `:activityCategoryType="4"`，将体育赛事活动的全部初始化拉取、编辑交互与保存副作用委托给该共享组件处理。（`src/views/activity/activityList/activityEditSports.vue#L3`, `src/views/activity/activityList/activityEditSports.vue#L8-L14`）

- **边界/异常**：入口组件本身不包含任何参数校验、接口请求或异常处理 → 当缺少编辑参数或后端请求失败时，错误提示与回退行为完全取决于内部挂载的共享组件 `chamberActivityEdit` 的实现。（`src/views/activity/activityList/activityEditSports.vue#L1-L16`）

## 八、待核实项与不确定性

- 无显式不确定项。
