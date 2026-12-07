# `/activitySet/activityEditChess` — 活动管理 > 棋类赛事

- **`pageId`**：`activitySet__activityEditChess` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/activityEditChess.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1909-L1917`

## 一、页面概览

该页面为「活动管理 / 棋类赛事」活动编辑包装页（`/activitySet/activityEditChess`），左侧菜单在静态路由与 `permission.js` 硬编码列表中均被强制隐藏，但路由守卫不拦截已登录管理员 URL 直达。页面自身无直接接口调用或本地交互逻辑，仅挂载共享组件 `chamberActivityEdit`（`comp__views__activity__activityList__chamberActivityEdit`）并传入固定属性 `:activityCategoryType="5"`，由该共享组件承担棋类赛事的新建、编辑、表单校验与后端数据提交。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 棋类赛事」（`/activitySet/activityEditChess`），默认不在左侧导航栏显示，通常由上游活动列表页跳转或通过 URL 直达进入。
- **URL 参数**：包装页组件自身未直接读取路由 `query` 或 `params` 参数（如编辑态活动 `id` 等参数由内嵌共享组件 `chamberActivityEdit` 内部读取）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityEditChess`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，并经 `getAddRoute` 按后端返回的 `res.path` 进行菜单匹配处理。
- `permission.js` 对 `/activitySet` 子路由中的 `hiddenPaths`（包含 `'activityEditChess'`）执行硬编码覆盖 `child.meta.hidden = true`，因此无论后端菜单是否返回该路径，左侧导航栏均不展示此项。
- 未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录将重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫与 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 或 `meta.hidden` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 包装页模板仅渲染单个 `<chamberActivityEdit :activityCategoryType="5">` 组件，页面级无额外按钮权限或条件显隐规则（具体表单区块与操作按钮显隐由共享组件 `chamberActivityEdit` 内部按 `activityCategoryType === 5` 等条件控制）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `chamberActivityEdit`，透传固定属性 `:activityCategoryType="5"` 以指定当前为棋类赛事活动编辑模式。；结果：页面完全交由 `chamberActivityEdit` 执行棋类赛事活动初始化、表单渲染及后续增删改查交互。 （证据：`src/views/activity/activityList/activityEditChess.vue#L1-L3`, `src/views/activity/activityList/activityEditChess.vue#L6-L13`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__activity__activityList__chamberActivityEdit`（`src/views/activity/activityList/chamberActivityEdit.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__activity__activityList__chamberActivityEdit`：页面加载即内嵌渲染共享活动编辑组件 `chamberActivityEdit` 并传入 `activityCategoryType=5`，所有接口读写与跳转均由该组件完成。（`src/views/activity/activityList/activityEditChess.vue#L1-L3`）

- **边界/异常**：后端菜单权限 `res.path` 中包含 `/activitySet/activityEditChess` → `permission.js` 的 `hiddenPaths` 硬编码覆盖仍会将其 `meta.hidden` 置为 `true`，不会在左侧菜单露出，但仍支持业务跳转与 URL 直达。（`src/permission.js#L105-L111`）

## 八、待核实项与不确定性

- 无显式不确定项。
