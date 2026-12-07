# `/user/offerNoRule` — 会员管理 > 任职编号规则

- **`pageId`**：`user__offerNoRule` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberOffer/offerNoRule.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1339-L1347`

## 一、页面概览

该页面为「会员管理 / 任职编号规则」隐藏子页（`/user/offerNoRule`），静态配置 `meta.hidden: true` 不在左侧导航栏展示，路由直达仅要求已登录态且不按后端菜单路径拦截。页面本身为纯包装容器，不直接发起后端接口调用，核心配置能力全部通过挂载共享组件 `no-rule`（`comp__components__noRule__noRule`）并传入 `title="任职编号规则"`、`no-rule-type=8` 与 `display-types=[1, 2, 3, 7]` 实现任职编号生成规则的查询与维护。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 任职编号规则」（`/user/offerNoRule`），静态配置 `meta.hidden: true`，不直接展示在左侧菜单中，由任职管理等相关上游页面跳转进入或通过 URL 直达。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/offerNoRule`） · 静态隐藏：`True`
- 静态路由已显式配置 `meta.hidden: true`，同时受 `getAddRoute` 对后端 `res.path` 的匹配规则管控，默认不在左侧导航菜单中展示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面包装层自身无条件渲染单一子组件 `<no-rule title="任职编号规则" :no-rule-type="8" :display-types="[1, 2, 3, 7]"></no-rule>`，不含额外按钮或条件判断；所有编号规则表单、按钮及权限控制均封装于共享组件 `no-rule` 内部。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享编号规则组件 `no-rule`（`src/components/noRule/noRule.vue`），传递 `title="任职编号规则"`、`:no-rule-type="8"` 以及 `:display-types="[1, 2, 3, 7]"`。；结果：页面交由共享组件 `no-rule` 完成任职编号规则列表、规则详情及关联字典（表单配置、职务、地区、标签分组等）的初始化加载与配置编辑。 （证据：`src/views/member/memberOffer/offerNoRule.vue#L1-L10`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__noRule__noRule`（`src/components/noRule/noRule.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__noRule__noRule`：挂载共享编号规则组件 `no-rule`（`src/components/noRule/noRule.vue`）并传入 `no-rule-type=8`、`display-types=[1, 2, 3, 7]`，由该组件内部承接规则查询、编辑与保存等 15 个后端调用。（`src/views/member/memberOffer/offerNoRule.vue#L1-L10`）

## 八、待核实项与不确定性

- 无显式不确定项。
