# `/redirect/:path(.*)` — 重定向

- **`pageId`**：`constant__redirect__path__` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/redirect/index.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L175-L178`

## 一、页面概览

纯重定向中转路由（/redirect/:path(.*)，constantRouterMap 下 /redirect 的子路由，无 name、无 meta）。组件只有 12 行：created 中解构 $route.params.path 与 $route.query，立即执行 this.$router.replace({ path: '/' + path, query }) 用 replace 语义跳回真实业务路径并原样保留 query，render 返回空节点 h() 因此不渲染任何 DOM。左侧导航无入口（父级 /redirect 静态 meta.hidden: true）；本路由不在 whiteList 内，未登录会被 beforeEach 重定向到 /login；页面自身不调用任何后端接口，故无直接后端鉴权面。

## 二、四层权限与入口约束

- **访问入口**：地址栏输入 /redirect/<真实路径>；或由页面内刷新逻辑中转：TagsView 标签栏刷新图标 refreshPage 以及 memberView、memberOfferView、questionDetail、recordDetail 等页面都通过 this.$router.replace 把 '/redirect' + 目标路径（当前 fullPath 或其变体，recordDetail 直接用 '/redirect/project/recordDetail' 并附带 id query）作为中转地址，强制重挂载当前页；命中后 created 立刻 replace 到 '/' + path。左侧导航不提供入口（父级 /redirect 静态隐藏）。
- **URL 参数**：params.path=目标业务路径（通配段 :path(.*)，不带前导斜杠，读取后拼成 '/' + path）；query=原样透传给目标路由（const { query } = this.$route 后整包作为 replace 的 query 传入）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 本路由自身未声明 meta（src/router/index.js#L174-L179 的 child 只有 path 与 component），contract.staticHidden=false
- 父级 /redirect 在 constantRouterMap 中静态声明 meta.hidden: true（src/router/index.js#L162-L173），navbar 的 displayedRoutes 先按 !item.meta.hidden 过滤父级（src/components/navbar/index.vue#L55-L58），visibleMenuEntries 也在 parent.meta?.hidden 时跳过整组（src/utils/commonMenu.js#L75-L89），因此左侧导航不展示本路由
- 本路由属于 constantRouterMap（src/router/index.js#L19 声明、src/router/index.js#L276-L283 创建 Router 时静态注册），不参与 permission.js getAddRoute 按后端 res.path 重算 hidden 的逻辑（该逻辑只作用于 asyncRouterMap，src/permission.js#L31-L53）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin=true 且 isWhiteList=false：本路由不在 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']，src/permission.js#L135）内，缺少 shId / adminId / Authorization 时 beforeEach 会重定向至 /login（src/permission.js#L160-L168），重定向动作根本不会执行
- 登录态下常量路由始终已注册（createRouter 时 routes: constantRouterMap），beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（src/permission.js#L170-L178）；本路由无 meta.adminPerm、无 proRouter 裁剪，后端菜单路径只影响左侧菜单显隐，不影响已登录用户命中本路由

### 2.3 页内控件门控（`uiElementGuards`）
- 组件没有 template / 样式，只有 created 与 render: function(h) { return h() }，页面上不渲染任何可见元素，也没有按钮级 v-if / :disabled 守卫（contract.inlineTemplateGuards 为空）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件（命中 /redirect/:path(.*) 即执行） → created 中先 const { params, query } = this.$route 取得通配参数与 query，再 const { path } = params，随后执行 this.$router.replace({ path: '/' + path, query }) 用 replace 覆盖当前历史记录跳到目标业务路径；render 返回 h() 空节点，本次导航不渲染任何元素。；结果：地址被替换为 /<path>?<query>，由目标路由继续渲染；/redirect/... 不留历史栈（replace 语义，浏览器后退不会回到中转页）。 （证据：`src/views/redirect/index.vue#L3-L7`, `src/views/redirect/index.vue#L8-L10`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `replace` → `'/' + path`（参数：无，`src/views/redirect/index.vue#L6`）

## 七、副作用与异常边界

- **[route_navigation]** `'/' + path（$router.replace，目标路径由 URL 通配段 :path(.*) 在运行时解析）`：created 内以 replace 方式跳转到 '/' + path 并把原 query 原样透传；无任何异步依赖，导航在同一次 created 中完成，目标页面之后的行为不在本页范围内。（`src/views/redirect/index.vue#L4-L6`）

- **边界/异常**：通配段解析出的目标路径不在本地已注册路由表中（路径拼写错误，或目标路由已从 router 移除；后端菜单未下发只会把菜单项 hidden 置真，不会注销已注册路由） → replace 到 '/' + path 后 vue-router 无匹配记录，页面不渲染任何组件（项目未配置 404 兜底路由，constantRouterMap 与 asyncRouterMap 中都没有 '*' 通配项），仅地址栏变化。（`src/views/redirect/index.vue#L6-L6`, `src/router/index.js#L19-L274`）
- **边界/异常**：params.path 为空串（例如直接访问 /redirect/：vue-router 的 (.*) 通配可匹配空串，且子路由记录在 pathList 中先于父级 /redirect 被匹配） → '/' + path 得到 '/'，命中 constantRouterMap 根路由的 redirect: '/login'，最终落到 /login 而不会继续停留在中转页。注意直接访问 /redirect（无尾斜杠）不匹配本子路由，只会命中父级 /redirect 记录（component: Home、未声明 redirect），本组件不会挂载、replace 不会执行。（`src/views/redirect/index.vue#L6-L6`, `src/router/index.js#L33-L39`, `src/router/index.js#L162-L180`）
- **边界/异常**：未登录（localStorage 缺 shId / adminId / Authorization）直接访问 /redirect/... → beforeEach 在进入组件前就把导航改写到 /login（src/permission.js#L160-L168），本页 created 与 replace 逻辑不会执行。（`src/permission.js#L160-L168`）
- **边界/异常**：$router.replace 返回的导航 Promise 未被 catch（源码只调用 this.$router.replace 而没有 .catch；replace 目标 '/' + path 与当前 /redirect/<path> 恒不相同，正常不会产生 NavigationDuplicated） → 若这次 replace 导航被后续守卫改写（例如目标路由 meta.adminPerm 不满足时 permission.js 用 next({path: '/dashboard/home', replace: true}) 改道）或被中止，vue-router 3.x 会以 rejected Promise 结束；源码未捕获，只在控制台出现未处理的 Promise rejection，页面无提示。路由级 router.onError 仅处理 Loading chunk failed（src/router/index.js#L292-L301）。（`src/views/redirect/index.vue#L6-L6`, `src/router/index.js#L292-L301`, `src/permission.js#L170-L178`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：重定向目标完全由运行时 URL 的通配段决定（'/' + $route.params.path），静态无法枚举可能的落地页面；本页不校验 path 是否合法，也不做签名/跳转白名单校验。（`src/views/redirect/index.vue#L4-L6`）
- **[other]**（`refId=None`）：本路由 matchedBackendRouteCount=0：页面自身不发起任何后端请求，也没有挂载共享组件或全局抽屉，因此 backendAuthSummary 置 null；它的鉴权面只体现在 permission.js 的登录态前置校验上。（`src/views/redirect/index.vue#L1-L11`, `src/permission.js#L137-L178`）
