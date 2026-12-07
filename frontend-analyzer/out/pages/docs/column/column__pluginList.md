# `/column/pluginList` — 平台版块 > 行业插件

- **`pageId`**：`column__pluginList` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`TRIVIAL`
- **入口组件**：`src/views/column/pluginList/pluginList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2795-L2803`

## 一、页面概览

「行业插件」页（/column/pluginList，左侧菜单「平台版块 -> 行业插件」）是插件入口卡片页，整页只有一张 el-card 和一个可点击区块「场馆信息」。路由表静态声明了 meta.hidden: true，但左侧菜单最终仍由 permission.js 第 42–44 行按后端返回的菜单路径重算，且本路由要求登录、无 adminPerm，登录管理员可直接通过 URL 访问。页面没有任何后端接口契约（apiCalls 为 0，created 为空实现），唯一交互是点击「场馆信息」执行 goPlugin：从 localStorage 读取当前 token，拼出第三方场馆系统 openApi/oauth/authorize 授权地址，再由 openWin 在新标签页打开。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 行业插件」进入；路由表里该菜单项带 staticHidden，登录管理员也可直接在地址栏访问 /column/pluginList。
- **URL 参数**：无路由 query / params 读取（bundle queryParamsRead=[]），页面不依赖任何入参

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/pluginList`） · 静态隐藏：`True`
- 路由表静态声明了 meta.hidden: true（src/router/index.js#L2795-L2803），未配置 meta.adminPerm
- 左侧菜单最终显隐由 permission.js 第 42–44 行按后端返回的 role 重算：无 meta.adminPerm 时 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，静态 hidden 标记在该分支被重算覆盖——后端返回该菜单路径时菜单项出现、未返回时隐藏；该重算只作用于左侧导航

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 数组内：permission.js 第 158 行先放行 whiteList，随后第 160–168 行在缺少 getShId() / getAdminId() / getAuthorization() 时 next({path: '/login', query}) 重定向，因此本路由必须登录后访问
- 登录后 loadChamberRoutes() 通过 router.addRoutes 把异步路由全量注册；beforeEach 只在第 173–176 行按 to.matched[].meta.adminPerm 做管理员级别拦截，本路由没有 adminPerm，因此不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 整页只有一个可点击区块「场馆信息」（第 5–10 行 div @click="goPlugin"），没有 v-if / :disabled / 权限指令守卫，任何登录管理员点击即执行 goPlugin
- 卡片内不含数据驱动的显隐或禁用逻辑，组件 data 为空对象（第 22–24 行），也不展示场馆开通状态、数量等业务数据

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子为空实现（第 26–27 行），既不发起请求，也不读写 Vuex / localStorage / Storage；组件 data() 返回空对象，模板直接渲染静态卡片。；结果：首屏没有任何网络请求与状态写入，页面立即显示「场馆信息」卡片。 （证据：`src/views/column/pluginList/pluginList.vue#L26-L27`, `src/views/column/pluginList/pluginList.vue#L22-L24`）

## 四、用户核心交互流

### 点击「场馆信息」打开第三方场馆系统授权页（`flow_open_venue_oauth`）
- **触发入口**：`场馆信息` / `@click="goPlugin"`（`src/views/column/pluginList/pluginList.vue#L5-L10`）
- **前置条件**：页面须已登录：处理函数从 localStorage 读取 token，未登录由全局路由守卫重定向 /login；区块无二次确认、无 disabled，点击即打开新标签页
  1. 条件：无条件 → goPlugin() 先调 getAuthorization() 读取 localStorage 键 _XHY_AUTHORIZATION_ 作为 token，再按环境确定 httpUrl：process.env.VUE_APP_NODE_ENV === 'prod' 时为 https://www.shanghuiyi.com/，否则为 https://www.zhipingtech.net/。 → 结果：得到当前登录 token 与站点根地址 httpUrl（两个域名的差异只由环境变量决定）。 （`src/views/column/pluginList/pluginList.vue#L30-L35`, `src/common/index.js#L67-L69`）
  2. 条件：无条件 → 拼接授权地址：${httpUrl}openApi/oauth/authorize 后接 response_type=code、client_id、scope=all、client_secret=<REDACTED_SECRET>（bundle 已脱敏）、token=${token}、redirect_uri=${httpUrl}venue/callback。 → 结果：生成带当前 token 的第三方授权链接；token 以明文出现在 URL query 中，回调地址指向 ${httpUrl}venue/callback。 （`src/views/column/pluginList/pluginList.vue#L36-L38`）
  3. 条件：无条件 → 调用 openWin(url)：动态创建 target="_blank"、id="openWin" 的 a 元素（href=url），插入 body 后 a.click()，再移除该元素。 → 结果：在新标签页打开场馆系统 OAuth 授权页；当前控制台页面不跳转、不关闭。 （`src/views/column/pluginList/pluginList.vue#L40`, `src/common/index.js#L239-L247`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[external_link]** `https://www.shanghuiyi.com/openApi/oauth/authorize（prod）/ https://www.zhipingtech.net/openApi/oauth/authorize（其他环境）`：由 openWin 以新标签页打开第三方场馆系统授权页，授权完成后回跳 ${httpUrl}venue/callback；回调与后续场馆数据交互均不在本项目内。（`src/views/column/pluginList/pluginList.vue#L32-L40`, `src/common/index.js#L239-L247`）
- **[other]** `localStorage:_XHY_AUTHORIZATION_（只读）`：goPlugin 通过 getAuthorization() 读取登录 token 并拼进外链 query，供第三方系统识别当前管理员；本页不写入任何 Storage 键。（`src/views/column/pluginList/pluginList.vue#L31`, `src/common/index.js#L67-L69`）

- **边界/异常**：本页 apiCalls 为 0（契约 matchedBackendRouteCount=0） → 页面不请求任何 /admin 接口、不读写 Vuex，也不展示插件状态或已开通信息；所有业务网络交互都在点击「场馆信息」后发生于外部场馆系统。（`src/views/column/pluginList/pluginList.vue#L26-L27`, `src/views/column/pluginList/pluginList.vue#L30-L41`）
- **边界/异常**：process.env.VUE_APP_NODE_ENV !== 'prod' → httpUrl 取 https://www.zhipingtech.net/，授权页与 redirect_uri（httpUrl + venue/callback）都指向该域名。（`src/views/column/pluginList/pluginList.vue#L33-L38`）
- **边界/异常**：getAuthorization() 返回 null（本地无 token） → 授权 URL 里 token=null，第三方授权页无法凭此识别当前管理员；本页未做本地登录态判断，登录拦截依赖 permission.js 全局守卫。（`src/views/column/pluginList/pluginList.vue#L31`, `src/common/index.js#L67-L69`, `src/permission.js#L158-L168`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：第三方场馆系统（openApi/oauth/authorize → venue/callback）的授权码换取、场馆绑定与后续业务接口都在本项目之外，本页不包含其响应处理与错误分支。（`src/views/column/pluginList/pluginList.vue#L32-L40`）
- **[other]**（`refId=None`）：授权 URL 中直接写死了 client_id / client_secret 等 OAuth 配置（bundle 中 client_secret 已脱敏为 <REDACTED_SECRET>），属前端可见常量，未从环境变量或后端配置读取。（`src/views/column/pluginList/pluginList.vue#L36-L38`）
