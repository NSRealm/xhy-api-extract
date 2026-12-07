# `/user` — 会员管理

- **`pageId`**：`user` · **菜单域**：`user` · **路由类型**：`layout` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/Home.vue` · **重定向目标**：`/user/MemberList`
- **生成方式**：`deterministic_auto` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1089-L1623`

## 一、页面概览

共享业务布局路由 `/user`（菜单分组「会员管理」），挂载共享布局组件 `comp__views__Home`（`src/views/Home.vue`，含 5 处接口调用与 24 个触发器） 承载全局导航、身份切换与子路由渲染；具体布局交互与接口行为见对应共享组件契约卡，直接访问父路径时默认重定向至 `/user/MemberList`。

## 二、四层权限与入口约束

- **访问入口**：路由 `/user`（会员管理） → 重定向至 `/user/MemberList`
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user`） · 静态隐藏：`False`
- 左侧菜单显隐受后端 res.path 中 `/user` 控制（仅影响菜单可见性，不拦截 URL 直达）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 需已登录（存在 shId、adminId 与 Authorization），否则跳转 /login

### 2.3 页内控件门控（`uiElementGuards`）
- 无显著页内权限/版本门控。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 挂载共享布局组件 comp__views__Home（src/views/Home.vue，含 5 处接口调用与 24 个交互触发器）；结果：渲染后台公共导航壳层与业务布局能力（详见共享组件契约卡） （证据：`src/router/index.js#L1089-L1623`）
2. **[route_redirect]** 条件：直接访问父级路径时 → 默认重定向至子路由 /user/MemberList；结果：进入默认子路由 /user/MemberList （证据：`src/router/index.js#L1089-L1623`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__Home`（`src/views/Home.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `route_redirect` → `user__MemberList`（参数：无，`src/router/index.js#L1089-L1623`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__Home`：复用共享业务布局组件 src/views/Home.vue（5 处接口调用 / 24 个触发器）（`src/router/index.js#L1089-L1623`）
- **[route_navigation]** `/user/MemberList`：父布局默认重定向至 /user/MemberList（`src/router/index.js#L1089-L1623`）

## 八、待核实项与不确定性

- 无显式不确定项。
