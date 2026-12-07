# `/set/minaStyle` — 设置管理 > 界面设置

- **`pageId`**：`set__minaStyle` · **菜单域**：`set` · **路由类型**：`redirect` · **复杂度**：`TRIVIAL`
- **入口组件**：`无（纯重定向）` · **重定向目标**：`() => ({path: '/set/CocSet', query: {tab: 'minaStyle'}})`
- **生成方式**：`deterministic_auto` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3695-L3704`

## 一、页面概览

纯重定向路由 `/set/minaStyle`（所属域 `set`），访问后由 Vue Router 自动重定向至 `() => ({path: '/set/CocSet', query: {tab: 'minaStyle'}})`，无独立页面组件与用户交互。

## 二、四层权限与入口约束

- **访问入口**：路由 `/set/minaStyle`（设置管理 > 界面设置） → 重定向至 `() => ({path: '/set/CocSet', query: {tab: 'minaStyle'}})`
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/minaStyle`） · 静态隐藏：`True`
- meta.hidden=true，默认不在左侧菜单栏展示
- 左侧菜单显隐受后端 res.path 中 `/set/minaStyle` 控制（仅影响菜单可见性，不拦截 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 需已登录（存在 shId、adminId 与 Authorization），否则跳转 /login

### 2.3 页内控件门控（`uiElementGuards`）
- 无显著页内权限/版本门控。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[route_redirect]** 条件：无条件 → 触发路由重定向至 () => ({path: '/set/CocSet', query: {tab: 'minaStyle'}})；结果：浏览器导航到 () => ({path: '/set/CocSet', query: {tab: 'minaStyle'}}) （证据：`src/router/index.js#L3695-L3704`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `route_redirect` → `() => ({path: '/set/CocSet', query: {tab: 'minaStyle'}})`（参数：无，`src/router/index.js#L3695-L3704`）

## 七、副作用与异常边界

- **[route_navigation]** `() => ({path: '/set/CocSet', query: {tab: 'minaStyle'}})`：Vue Router 声明式重定向（/set/minaStyle -> () => ({path: '/set/CocSet', query: {tab: 'minaStyle'}})）（`src/router/index.js#L3695-L3704`）

## 八、待核实项与不确定性

- 无显式不确定项。
