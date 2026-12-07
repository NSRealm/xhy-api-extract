# `/activitySet/contributeList` — 活动管理 > 作品投稿

- **`pageId`**：`activitySet__contributeList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/contribute/contributeList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2251-L2258`

## 一、页面概览

该页面为「活动管理 / 作品投稿」（`/activitySet/contributeList`）列表包装页，左侧菜单显隐由后端 `res.path` 控制，路由直达仅要求已登录态且不按 `res.path` 拦截。组件本身无直接后端接口调用与独立交互逻辑，仅向共享组件 `questionList` 传入固定配置 `pageType = { type: 6, title: '投稿' }`，由 `questionList` 承载作品投稿表单的查询、发布、删除、复制、生成二维码/短链接及首页轮播投放等全部业务流程。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 作品投稿」（`/activitySet/contributeList`），当后端菜单 `res.path` 包含 `/activitySet/contributeList` 时在左侧导航可见，点击进入。
- **URL 参数**：本包装页面未直接读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/contributeList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/contributeList` 决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；全局 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 包装页模板无独立按钮或显隐判断，列表内所有操作按钮与状态列显隐均由共享组件 `questionList` 依据 `pageType.type === 6` 内部控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `questionList`，传入 `pageType: { type: 6, title: '投稿' }`。；结果：由 `questionList` 以投稿类型（`type=6`）初始化并接管列表查询及所有后续操作。 （证据：`src/views/activity/contribute/contributeList.vue#L1-L22`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__activity__question__questionList`（`src/views/activity/question/questionList.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__activity__question__questionList`：直接渲染共享列表组件 `questionList`（`type=6, title='投稿'`），列表请求、增删改及跳转均在其内部执行。（`src/views/activity/contribute/contributeList.vue#L1-L2`）

- **边界/异常**：页面作为纯透传包装组件未定义错误边界或加载兜底 → 列表异常提示、空态及重试均完全依赖内部共享组件 `questionList` 与全局 Axios 响应拦截器处理。（`src/views/activity/contribute/contributeList.vue#L1-L31`）

## 八、待核实项与不确定性

- 无显式不确定项。
