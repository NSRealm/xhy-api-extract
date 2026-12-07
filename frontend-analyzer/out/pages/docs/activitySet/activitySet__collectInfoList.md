# `/activitySet/collectInfoList` — 活动管理 > 信息收集

- **`pageId`**：`activitySet__collectInfoList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/collectInfo/collectInfoList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2234-L2241`

## 一、页面概览

该页面为「活动管理 / 信息收集」列表路由包装页（`/activitySet/collectInfoList`），静态路由未隐藏且左侧导航显隐受后端 `res.path` 控制，路由守卫 `beforeEach` 仅要求已登录态且不按 `res.path` 拦截 URL 直达。页面自身不发起直接接口请求、不读取路由参数或存储状态，仅通过 `<questionList :pageType="{ type: 4, title: '收集' }">` 挂载共享列表组件 `comp__views__activity__question__questionList`，复用问卷/收集/上报通用管理能力。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 信息收集」（`/activitySet/collectInfoList`），当后端返回的菜单路径包含 `/activitySet/collectInfoList` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/collectInfoList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/collectInfoList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 本包装页模板内无独立按钮权限或条件渲染守卫，具体按钮显隐、操作权限与列表筛选均由共享组件 `questionList` 根据 `:pageType="{ type: 4, title: '收集' }"` 内部控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染共享组件 `questionList`（`comp__views__activity__question__questionList`），传入固定配置对象 `pageType = { type: 4, title: '收集' }`，由子组件接管信息收集列表拉取与管理。；结果：页面呈现信息收集列表界面，列表查询、发布、删除、复制、生成小程序码与短链接等接口调用均由 `src/views/activity/question/questionList.vue` 内部执行。 （证据：`src/views/activity/collectInfo/collectInfoList.vue#L1-L3`, `src/views/activity/collectInfo/collectInfoList.vue#L6-L22`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__activity__question__questionList`（`src/views/activity/question/questionList.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__activity__question__questionList`：页面直接挂载 `<questionList :pageType="{ type: 4, title: '收集' }"></questionList>`，将信息收集的全部列表管理与跳转交互委托给该共享组件。（`src/views/activity/collectInfo/collectInfoList.vue#L1-L3`, `src/views/activity/collectInfo/collectInfoList.vue#L11-L21`）

- **边界/异常**：需要定位信息收集列表请求、发布/删除接口或跳转答案列表逻辑 → 本页面仅作为薄包装层传入 `pageType = { type: 4, title: '收集' }`，实际逻辑与异常处理均位于共享组件 `src/views/activity/question/questionList.vue` 中。（`src/views/activity/collectInfo/collectInfoList.vue#L1-L31`）

## 八、待核实项与不确定性

- 无显式不确定项。
