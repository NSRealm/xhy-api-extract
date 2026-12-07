# `/user/contactsTag` — 会员管理 > 联络人分类

- **`pageId`**：`user__contactsTag` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/contacts/contactsTag.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1612-L1620`

## 一、页面概览

该页面为「会员管理 / 联络人分类」页面（`/user/contactsTag`），路由静态配置了 `meta.hidden: true` 不在左侧菜单直接展示，路由直达仅要求已登录态且不按后端菜单路径拦截。页面为轻量级包装容器，不直接发起后端 API 请求，核心功能全部通过挂载共享组件 `Tag`（`comp__components__tagComponents__Tag`）并传入 `:type="10"` 实现联络人分类标签的管理。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 联络人分类」（`/user/contactsTag`），路由静态标记 `meta.hidden: true`，不直接展示在左侧导航栏，通常由联络人管理等上游页面跳转进入或通过 URL 直达。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/contactsTag`） · 静态隐藏：`True`
- 静态路由已显式配置 `meta.hidden: true`，且受 `getAddRoute` 对后端 `res.path` 的匹配规则管控，默认不在左侧导航菜单中展示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面包装层自身无条件渲染单一子组件 `<Tag :type="10"></Tag>`，不包含额外的按钮或区块显隐条件；具体 UI 控制与权限交互全部由共享组件 `Tag` 内部处理。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享标签管理组件 `Tag`（`src/components/tagComponents/Tag.vue`），向其传递固定属性 `:type="10"` 以指定联络人分类标签类型。；结果：页面交由共享组件 `Tag` 承接联络人分类标签的数据加载与增删改查管理界面展示。 （证据：`src/views/member/contacts/contactsTag.vue#L1-L13`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：挂载共享标签管理组件 `Tag`（`src/components/tagComponents/Tag.vue`）并固定传入 `type=10`，由该共享组件内部承接标签展示状态切换（`changeIsShowStatus`）及小程序码相关请求。（`src/views/member/contacts/contactsTag.vue#L1-L13`）

## 八、待核实项与不确定性

- 无显式不确定项。
