# `/process/document/seal` — 流程管理 > 印章管理

- **`pageId`**：`process__document__seal` · **菜单域**：`process` · **路由类型**：`redirect` · **复杂度**：`TRIVIAL`
- **入口组件**：`无（纯重定向）` · **重定向目标**：`to => ({ path: '/set/CocSet', query: {...to.query, tab: 'seal'} })`
- **生成方式**：`deterministic_auto` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L3998-L4008`

## 一、页面概览

纯重定向路由 `/process/document/seal`（所属域 `process`），访问后由 Vue Router 自动重定向至 `to => ({ path: '/set/CocSet', query: {...to.query, tab: 'seal'} })`，无独立页面组件与用户交互。

## 二、四层权限与入口约束

- **访问入口**：路由 `/process/document/seal`（流程管理 > 印章管理） → 重定向至 `to => ({ path: '/set/CocSet', query: {...to.query, tab: 'seal'} })`
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/document/seal`） · 静态隐藏：`True`
- meta.hidden=true，默认不在左侧菜单栏展示
- 左侧菜单显隐受后端 res.path 中 `/process/document/seal` 控制（仅影响菜单可见性，不拦截 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 需已登录（存在 shId、adminId 与 Authorization），否则跳转 /login

### 2.3 页内控件门控（`uiElementGuards`）
- 无显著页内权限/版本门控。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[route_redirect]** 条件：无条件 → 触发路由重定向至 to => ({ path: '/set/CocSet', query: {...to.query, tab: 'seal'} })；结果：浏览器导航到 to => ({ path: '/set/CocSet', query: {...to.query, tab: 'seal'} }) （证据：`src/router/index.js#L3998-L4008`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `route_redirect` → `to => ({ path: '/set/CocSet', query: {...to.query, tab: 'seal'} })`（参数：无，`src/router/index.js#L3998-L4008`）

## 七、副作用与异常边界

- **[route_navigation]** `to => ({ path: '/set/CocSet', query: {...to.query, tab: 'seal'} })`：Vue Router 声明式重定向（/process/document/seal -> to => ({ path: '/set/CocSet', query: {...to.query, tab: 'seal'} })）（`src/router/index.js#L3998-L4008`）

## 八、待核实项与不确定性

- 无显式不确定项。
