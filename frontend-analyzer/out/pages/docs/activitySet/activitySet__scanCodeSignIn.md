# `/activitySet/scanCodeSignIn` — 活动管理 > 扫码入场码

- **`pageId`**：`activitySet__scanCodeSignIn` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/activity/activityList/sign/scanCodeSignIn.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2033-L2041`

## 一、页面概览

该页面为「活动管理 / 扫码入场码」扫码核销签到页（`/activitySet/scanCodeSignIn`），静态配置了 `meta.hidden: true` 隐藏于左侧菜单，路由守卫不按 `res.path` 拦截 URL 直达，仅校验登录态。页面面向外接条码/二维码扫描枪设计：挂载后自动聚焦输入框并监听 `visibilitychange` 与 `@blur` 保持输入焦点；扫码枪输入 16 位入场码并回车提交表单时，调用 `POST /admin/activity_user/scanCode` 完成核销，并在页面下方实时回显参会人姓名、会员身份、手机号、单位及职务，或以红字展示失败提示。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 扫码入场码」（`/activitySet/scanCodeSignIn`），静态隐藏于左侧导航栏，通常由活动签到管理入口携带 `?actId=<活动ID>` 跳转进入。
- **URL 参数**：`query.actId`：在 `created()` 第 47 行被解构读取，但源码未将其赋值给 `this.activityId`（`this.activityId` 实际保持空字符串 `''`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/scanCodeSignIn`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，不展示在左侧导航栏；其路径 `/activitySet/scanCodeSignIn` 仍受 `getAddRoute` 后端 `res.path` 菜单树匹配规则管辖。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 红色错误提示区仅在 `errno && errno !== 0` 时渲染。
- 核销成功后的参会人信息卡片（姓名、会员身份、手机号、单位名称、单位职务）仅在 `errno === 0` 时渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 1 个后端接口位于 `xhy-api` 服务，经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 `this.$route.query` 解构读取 `actId`（未写入组件状态 `this.activityId`）。；结果：完成钩子执行，`this.activityId` 仍保持初始值 `''`。 （证据：`src/views/activity/activityList/sign/scanCodeSignIn.vue#L42`, `src/views/activity/activityList/sign/scanCodeSignIn.vue#L46-L48`）
2. **[mounted]** 条件：无条件 → 调用 `this.getFocus()` 聚焦 `refs.ipt` 扫码输入框，并在 `window` 上注册 `visibilitychange` 事件监听以便页面切回前台时自动重新获取焦点（在 `beforeDestroy` 中移除监听）。；结果：扫码输入框保持持续聚焦，随时接收扫描枪键盘模拟输入。 （证据：`src/views/activity/activityList/sign/scanCodeSignIn.vue#L50-L64`, `src/views/activity/activityList/sign/scanCodeSignIn.vue#L85-L87`）

## 四、用户核心交互流

### 扫码枪输入 16 位入场码并提交核销签到（`scan_entry_code_and_checkin`）
- **触发入口**：`扫码输入框表单（回车提交）` / `<form @submit="submit"> / @blur="getFocus"`（`src/views/activity/activityList/sign/scanCodeSignIn.vue#L9-L12`）
- **前置条件**：输入框内容长度必须严格等于 16 位（`this.iptVal.length === 16`），否则清空输入并直接返回。
  1. 条件：仅在 `this.iptVal.length === 16` 成立时（长度不为 16 则将 `iptVal` 清空并返回） → 携带 `scanCode: this.iptVal` 与 `activityId: this.activityId` 调用 `scanCode` 接口执行入场码签到核销。（`callId`: activitySet__scanCodeSignIn__c001__scanCode） → 结果：无论成功或失败均清空 `iptVal`；记录 `this.errno = res.errno * 1`：当 `res.errno === 0` 时将 `res.data` 写入 `errmsgObj` 展示参会人信息，否则将 `res.errmsg` 写入 `errmsg` 红字提示。 （`src/views/activity/activityList/sign/scanCodeSignIn.vue#L15-L24`, `src/views/activity/activityList/sign/scanCodeSignIn.vue#L67-L83`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__scanCodeSignIn__c001__scanCode` | form | `POST /admin/activity_user/scanCode` | `57bce7b40e57c0f7dabf1017b113afb5b4669e6ffc4d1d0037624b7f126da681` | if (this.iptVal.length !== 16) { this.iptVal = '' return } | `src/views/activity/activityList/sign/scanCodeSignIn.vue#L72` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/activity_user/scanCode`：提交 16 位扫码入场码完成活动现场签到核销。（`src/views/activity/activityList/sign/scanCodeSignIn.vue#L72-L82`）
- **[other]** `window.visibilitychange`：组件挂载期间注册全局 `visibilitychange` 监听与输入框 `@blur="getFocus"` 强制维持输入框焦点，`beforeDestroy` 时清理监听。（`src/views/activity/activityList/sign/scanCodeSignIn.vue#L10-L11`, `src/views/activity/activityList/sign/scanCodeSignIn.vue#L50-L64`）

- **边界/异常**：路由传入 `query.actId` 但页面提交扫码请求 → `created()` 仅解构了局部变量 `let {actId} = this.$route.query || {}` 而未赋值给 `this.activityId`，导致 `scanCode` 请求中的 `activityId` 始终传空字符串 `''`。（`src/views/activity/activityList/sign/scanCodeSignIn.vue#L42`, `src/views/activity/activityList/sign/scanCodeSignIn.vue#L46-L48`, `src/views/activity/activityList/sign/scanCodeSignIn.vue#L72`）
- **边界/异常**：扫描结果长度不等于 16 位 → `submit()` 静默清空 `iptVal` 并立即返回，不发起接口请求也不展示错误提示。（`src/views/activity/activityList/sign/scanCodeSignIn.vue#L68-L71`）
- **边界/异常**：原生 `<form @submit="submit">` 未添加 `.prevent` 修饰符且 `submit(e)` 未调用 `e.preventDefault()` → 在输入框按回车触发原生表单提交时，可能引发浏览器默认整页提交刷新行为。（`src/views/activity/activityList/sign/scanCodeSignIn.vue#L9-L12`, `src/views/activity/activityList/sign/scanCodeSignIn.vue#L67-L83`）
- **边界/异常**：`scanCode` 请求网络异常进入 `.catch()` → 仅清空 `this.iptVal`，不更新 `errno`/`errmsg` 状态（网络错误由全局 Axios 拦截器提示）。（`src/views/activity/activityList/sign/scanCodeSignIn.vue#L80-L82`）

## 八、待核实项与不确定性

- 无显式不确定项。
