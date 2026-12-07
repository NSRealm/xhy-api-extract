# `/user/memberLabel` — 会员管理 > 会员标签

- **`pageId`**：`user__memberLabel` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/label/label.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1603-L1611`

## 一、页面概览

该页面为「会员管理 / 会员标签」纯包装页（`/user/memberLabel`），静态路由配置 `meta.hidden: true` 且受后端 `res.path` 控制左侧菜单显隐，但路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。页面自身不发起任何后端接口请求，也不包含独立交互逻辑，仅向模板直接挂载共享标签管理组件 `comp__components__tagComponents__Tag` 并传入固定参数 `:type="7"`，由该共享组件全权承接会员标签的增删改查与展示切换。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 会员标签」（`/user/memberLabel`），静态路由标记 `meta.hidden: true`，通常由会员管理相关入口跳转或 URL 直达进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/memberLabel`） · 静态隐藏：`True`
- 静态路由已设置 `meta.hidden: true`，且在 `getAddRoute` 中按后端返回的 `res.path` 是否包含 `/user/memberLabel` 计算左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面模板仅渲染单个 `<Tag :type="7"></Tag>`，无页面级按钮、条件显隐或禁用控制；具体标签操作权限与显隐由共享组件 `Tag` 内部控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享标签管理组件 `Tag`（`comp__components__tagComponents__Tag`），传入固定 prop `:type="7"` 表示会员标签业务类型。；结果：由共享组件 `Tag` 按 `type=7` 执行标签列表加载与全部标签管理交互。 （证据：`src/views/member/memberList/label/label.vue#L1-L13`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：页面直接挂载 `<Tag :type="7">`，所有标签增删改查、状态切换与二维码生成等副作用均委托给共享组件 `Tag` 执行。（`src/views/member/memberList/label/label.vue#L1-L3`, `src/views/member/memberList/label/label.vue#L6-L11`）

- **边界/异常**：组件脚本中 `name` 字段声明为 `"trainingTag"` 与路由名 `"memberLabel"` 不一致 → 当前路由未启用 `keepAlive`，不影响首屏渲染，但若后续开启 `keep-alive` 缓存需注意组件 `name` 与路由 `name` 匹配问题。（`src/router/index.js#L1603-L1611`, `src/views/member/memberList/label/label.vue#L8`）

## 八、待核实项与不确定性

- 无显式不确定项。
