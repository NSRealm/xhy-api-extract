# `/memberDashboardNew` — 会员看板

- **`pageId`**：`constant__memberDashboardNew` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`TRIVIAL`
- **入口组件**：`src/views/memberDashboard/memberDashboard.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L49-L57`

## 一、页面概览

「会员看板」页（/memberDashboardNew）是一个纯展示型的看板容器：路由声明在 constantRouterMap 静态路由表且 meta.hidden 为 true，左侧导航不出现，但登录后可由 URL 直达（不在免登录白名单内）。页面自身没有任何后端接口调用，created 中由 getSrc() 拼出 Goview 图表预览地址（https://ai.goviewlink.com/chart/preview/...，按 process.env.VUE_APP_NODE_ENV === 'prod' 切换图表 ID，并附带 ?shId= 当前协会 ID），以全屏 iframe 呈现图表。右下角悬浮的全屏图标点击后走 fullToggle → screenfull.toggle() 切换浏览器全屏，图标随 isFull 显隐；页面无共享组件、无全局抽屉、无跨页跳转，看板数据由外部 iframe 站点自行渲染。

## 二、四层权限与入口约束

- **访问入口**：该路由是 constantRouterMap 中直接注册的顶层路由（无父路由，src/router/index.js 第 49-57 行）且自身 meta.hidden=true，左侧导航不展示；全项目源码中除路由声明外没有 $router.push 指向 /memberDashboardNew，因此只能由已登录用户在地址栏直接访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 路由静态声明于 constantRouterMap（src/router/index.js 第 49-57 行）并设置 meta.hidden: true，属静态路由表内的固定隐藏，左侧导航不渲染「会员看板」入口
- 该路由没有 meta.adminPerm、不在 permission.js 硬编码隐藏名单内，也不由后端 res.path 重算 meta.hidden（后端菜单路径只作用于动态路由），因此导航显隐与后端菜单返回无关

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单内：permission.js 第 135 行的 whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList，因此访问本路由必须先登录，缺少 shId / adminId / authorization 时 beforeEach 重定向到 /login
- 登录后动态路由整体 addRoutes 注册，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由没有 adminPerm 限制，也不依据后端菜单路径限制直达访问

### 2.3 页内控件门控（`uiElementGuards`）
- iframe 仅在 iframeUrl 非空时渲染（v-if="iframeUrl"），而 created 中的 getSrc() 同步赋值，因此首屏即渲染
- 右下角全屏图标仅在 !isFull 时显示（v-if="!isFull"）；src/views/memberDashboard/memberDashboard.vue 第 7 行的 :class="{ click: isFull }" 绑定在包裹 img 的 div 上而非 img 本身，且该 div 正处在 v-if="!isFull" 分支内、渲染时 isFull 恒为 false，组件第 58-92 行的 <style scoped> 样式块中也没有 .click 规则，属永不生效的死绑定；外层 el-tooltip 文案为「全屏」
- 页面根节点 .fullscreen 以 position: fixed 铺满视口（top/left 0、z-index: 999、overflow hidden），iframe 宽高各 100%

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中调用 getSrc()：先把 iframeUrl 置为 https://ai.goviewlink.com/chart/preview/cm7a4w96a01td5ynfgt0zcu6g，当 process.env.VUE_APP_NODE_ENV === 'prod' 时替换为 https://ai.goviewlink.com/chart/preview/cm7jsiwah03rr5ynfanxkot1z，最后拼接 `?shId=${this.$getShId()}` 赋给 this.iframeUrl。；结果：iframeUrl 非空使模板的 v-if 成立，页面立即以全屏 iframe 载入外部 Goview 图表（URL 带当前协会 shId）；本页自身不发起任何本仓库后端接口请求。 （证据：`src/views/memberDashboard/memberDashboard.vue#L34-L36`, `src/views/memberDashboard/memberDashboard.vue#L47-L53`）
2. **[mounted]** 条件：无条件 → mounted 中给 document.body 与 document.documentElement 追加 no-scrollbar-gutter 类，对应 beforeDestroy 中移除；该类在 src/App.vue 全局样式中的唯一定义是 body.no-scrollbar-gutter, html.no-scrollbar-gutter { scrollbar-gutter: auto }，作用是覆盖全局默认的 body, html { scrollbar-gutter: stable }、取消滚动条预留槽位（不设 overflow: hidden，也不阻止滚动条出现）。；结果：外层页面的 scrollbar-gutter 由 stable 变 auto，不再为滚动条预留槽位；是否真的出现滚动条仍由视口与内容决定，看板铺满视口主要靠根节点 .fullscreen 的 position: fixed + overflow: hidden 与宽高各 100% 的 iframe。路由切走触发 beforeDestroy 时这两个类被移除，预留槽位恢复。 （证据：`src/views/memberDashboard/memberDashboard.vue#L25-L33`, `src/App.vue#L30-L39`）

## 四、用户核心交互流

### 点击右下角图标切换浏览器全屏（`flow_fullscreen_toggle`）
- **触发入口**：`右下角悬浮图标（el-tooltip content="全屏"，图片 Act_ico_004.png）` / `@click="fullToggle"`（`src/views/memberDashboard/memberDashboard.vue#L5-L10`）
- **前置条件**：图标仅在 !isFull 时渲染（v-if="!isFull"），进入全屏后图标被移除、无法再次点击；浏览器必须支持全屏：screenfull.isEnabled 为 false 时执行 return this.$message.warning('浏览器不能全屏') 并终止
  1. 条件：仅在 screenfull.isEnabled 为真时（否则已在 fullToggle 开头的 isEnabled 判断中 warning 返回，不会注册回调） → fullToggle() 先执行 screenfull.on('change', () => { this.isFull = screenfull.isFullscreen }) 注册全屏状态变化回调，让 isFull 与实际全屏状态同步。 → 结果：该匿名回调由浏览器 fullscreenchange 事件异步派发（不在本次 fullToggle 的同步调用栈内），此后每次全屏状态变化（含按 Esc 退出）都会把 isFull 同步为 screenfull.isFullscreen。 （`src/views/memberDashboard/memberDashboard.vue#L38-L43`）
  2. 条件：无条件（紧接着执行） → 调用 screenfull.toggle() 请求浏览器在进入/退出全屏之间切换。 → 结果：浏览器进入全屏（Fullscreen API），外部 iframe 图表随视口铺满整屏。 （`src/views/memberDashboard/memberDashboard.vue#L44-L44`）
  3. 条件：无条件（紧接着执行） → 在 screenfull.toggle() 之后同步执行 this.isFull = !this.isFull，先翻转本地状态，不等 change 回调。 → 结果：isFull 先被同步置为 true，v-if="!isFull" 不成立，右下角全屏图标立即隐藏；随后浏览器派发 fullscreenchange，第 1 步注册的 change 回调异步执行并以 screenfull.isFullscreen 覆盖该值——回调总是最后一次写入，终值恒等于真实全屏状态。若全屏请求被浏览器拒绝、事件不派发，则回调不执行，isFull 停留在 true 而实际未全屏。退出全屏（含按 Esc）时同样是 change 回调把 isFull 置回 false，图标重新出现。 （`src/views/memberDashboard/memberDashboard.vue#L44-L45`, `src/views/memberDashboard/memberDashboard.vue#L5-L10`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[external_link]** `https://ai.goviewlink.com/chart/preview/（Goview 图表预览页）`：页面以全屏 iframe 直接嵌入外部 Goview 图表预览地址，并附带 ?shId= 当前协会 ID；图表内容与数据由该外部站点渲染，本仓库不参与其取数。（`src/views/memberDashboard/memberDashboard.vue#L3-L3`, `src/views/memberDashboard/memberDashboard.vue#L47-L53`）
- **[other]** `document.body / document.documentElement 的 no-scrollbar-gutter 类`：mounted 追加、beforeDestroy 移除该 CSS 类；其唯一作用是覆盖 src/App.vue 全局默认的 scrollbar-gutter: stable——body.no-scrollbar-gutter, html.no-scrollbar-gutter 规则把它改回 auto，即取消滚动条预留槽位；该规则不设 overflow: hidden、不阻止滚动条出现，看板铺满视口靠的是 .fullscreen 的 fixed 定位与 iframe 100% 宽高，而非隐藏滚动条。（`src/views/memberDashboard/memberDashboard.vue#L25-L33`, `src/App.vue#L30-L39`）
- **[other]** `this.isFull（组件本地状态）`：fullToggle 中在取消全屏/进入全屏的 screenfull.toggle()（L44）之后，紧随其后同步执行 this.isFull = !this.isFull（L45），这一步先写入；随后浏览器 fullscreenchange 事件异步派发 userFlows 第 1 步注册的 screenfull.on('change') 匿名回调（L41-L43），以 screenfull.isFullscreen 覆盖该值。写入顺序固定为「同步取反 → 异步回调覆盖」，回调总是最后写、终值恒等于 screenfull.isFullscreen；两次 write 都不落 Vuex / Storage。（`src/views/memberDashboard/memberDashboard.vue#L41-L45`）

- **边界/异常**：浏览器不支持或禁用了 Fullscreen API（screenfull.isEnabled 为 false） → fullToggle 直接 return this.$message.warning('浏览器不能全屏')，不注册监听、不调用 toggle，isFull 保持 false，图标继续显示。（`src/views/memberDashboard/memberDashboard.vue#L38-L39`）
- **边界/异常**：多次点击全屏图标（每次全屏切换后又退出再进入） → 每次进入 fullToggle 都重新 screenfull.on('change', ...) 注册一个匿名监听，而 beforeDestroy 只移除 no-scrollbar-gutter 类、没有 off 解绑，监听器会随点击次数累积并重复执行回调。（`src/views/memberDashboard/memberDashboard.vue#L38-L46`, `src/views/memberDashboard/memberDashboard.vue#L25-L28`）
- **边界/异常**：screenfull.toggle() 与紧邻的 this.isFull = !this.isFull 同步取反，外加 change 回调构成对 isFull 的双写 → 真实时序是 screenfull.toggle()（L44）→ 同步 this.isFull = !this.isFull（L45）→ 浏览器异步派发 fullscreenchange 后，change 回调（L41-L43）按 screenfull.isFullscreen 覆盖；回调总是最后一次写入，终值恒等于 screenfull.isFullscreen，不存在「终值取决于事件触发时序」。isFull 相关的风险只有两个缺口：全屏请求被浏览器拒绝、fullscreenchange 不派发时回调不执行，isFull 停留在 true（实际未全屏）导致图标显隐与真实状态不一致；以及 toggle() 到事件派发之间 isFull 已被同步置 true、而全屏尚未真正生效的极短中间态。另外，screenfull.toggle()（L44）返回的 Promise 既未 await 也未 then/catch 接收，浏览器拒绝全屏请求时该 rejection 无人处理（控制台出现未捕获的 Promise 错误）；页面也只注册了 'change' 回调，没有注册 screenfull 的 'error' 事件兜底。（`src/views/memberDashboard/memberDashboard.vue#L41-L45`）
- **边界/异常**：iframeUrl 停留在初始空串（data 中 iframeUrl: ''）：created 无条件调用 getSrc()（L34-L36），因此「getSrc 未执行」分支不可达；真正可行的触发点是 getSrc 末尾给 this.iframeUrl 赋模板字符串（iframeUrl + "?shId=" + this.$getShId()）时 this.$getShId() 抛错，导致赋值中断、iframeUrl 保持空串 → v-if="iframeUrl" 不成立，iframe 不渲染，页面只剩右下角全屏图标，即空白看板。（`src/views/memberDashboard/memberDashboard.vue#L3-L3`, `src/views/memberDashboard/memberDashboard.vue#L21-L21`, `src/views/memberDashboard/memberDashboard.vue#L34-L36`, `src/views/memberDashboard/memberDashboard.vue#L52-L52`）
- **边界/异常**：构建时 process.env.VUE_APP_NODE_ENV 不等于 'prod'（仓库构建模式为 dev / dep / pre / prod / prodDebug，其中 .env.dev / .env.dep / .env.pre 的 VUE_APP_NODE_ENV 分别设为 dev / dep / pre） → iframeUrl 使用图表 ID cm7a4w96a01td5ynfgt0zcu6g；只有 VUE_APP_NODE_ENV = 'prod' 的构建才切换到 cm7jsiwah03rr5ynfanxkot1z（.env.prod 与 .env.prodDebug 都设为 prod），两套环境看到的是不同图表。（`src/views/memberDashboard/memberDashboard.vue#L47-L52`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：看板数据完全由外部站点 ai.goviewlink.com 的 Goview 图表渲染：本页只把 shId 作为查询参数拼进 iframe URL，图表内部的取数接口与数据来源不在本仓库源码内，无法静态追踪；本页自身 0 个后端接口调用，故无后端契约鉴权摘要。（`src/views/memberDashboard/memberDashboard.vue#L3-L3`, `src/views/memberDashboard/memberDashboard.vue#L47-L53`）
- **[runtime_dependent]**（`refId=None`）：$getShId() 的取值随宿主环境变化（普通窗口读 localStorage 的 shId，consoleH5 iframe 读 minaConsoleIframeShId，其他 iframe 场景返回 null），因此看板实际携带的 shId 取决于运行时环境，静态切片无法确定。（`src/views/memberDashboard/memberDashboard.vue#L52-L52`, `src/common/index.js#L43-L55`）
