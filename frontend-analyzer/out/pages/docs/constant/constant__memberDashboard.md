# `/memberDashboard` — 会员看板

- **`pageId`**：`constant__memberDashboard` · **菜单域**：`constant` · **路由类型**：`layout` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/memberDashboard/index.vue` · **重定向目标**：`/memberDashboard/home`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L58-L87`

## 一、页面概览

会员数据大屏看板布局容器（/memberDashboard），位于 constantRouterMap 且静态隐藏，访问时自动重定向至子路由 /memberDashboard/home，需登录态校验。挂载后基于 1920×1080 设计稿按视口等比缩放，并行请求 getDashboardConfig 与 getMemberOverview 初始化大屏模块显隐与标题总览，并启动每 5 分钟一次的定时刷新循环（重拉会员总览并通过事件总线 member-dashboard-refresh 驱动子图表更新、顺带维持服务端令牌续期）。布局右侧提供首页编辑切换与浏览器全屏切换入口，并通过 provide 向下游子路由暴露大屏实例及 requestDataMixins 静态字典缓存方法。

## 二、四层权限与入口约束

- **访问入口**：位于 constantRouterMap 的独立大屏布局路由 /memberDashboard（默认重定向至 /memberDashboard/home），通常由首页工作台「账户信息 > 会员看板」按钮以新窗口打开进入。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 属于 constantRouterMap 且静态配置 meta.hidden: true，不在控制台左侧导航菜单显示，不受后端 res.path 菜单裁剪控制；但首页「会员看板」入口按钮本身受 rolePath 是否包含 /memberDashboard 或 /dashboard/memberDashboard 控制

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 未列入 whiteList，需已登录（校验 shId、adminId 与 Authorization），未登录跳转 /login
- 无 meta.adminPerm 级别限制，且不按 res.path 拦截 URL 直达；访问 /memberDashboard 时路由配置自动重定向到 /memberDashboard/home

### 2.3 页内控件门控（`uiElementGuards`）
- loading 为 true 时展示 dv-loading 加载动画，initData 完成后在 finally 切为大屏主内容
- 顶部标题与时钟组件 header-block 受 :visible="moduleVisible.header" 控制
- 右下角操作图标栏受 v-if="!isFull" 控制（进入全屏后隐藏）；其中编辑设置图标额外受 v-if="isHomeRoute"（$route.name === 'memberDashboardHome'）控制，仅首页大屏子路由显示

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：布局页直接调用的 getDashboardConfig、getMemberOverview 及混入的 requestDataMixins 静态字典接口（共 6 个后端路由）混合存在 allowlist（如区域字典类公开接口）与 Spring Security AuthenticationFilter + TokenAuthenticationManager 令牌鉴权保护。

## 三、首屏初始化序列

1. **[route_redirect]** 条件：访问根路径 /memberDashboard 时 → 路由表将 /memberDashboard 自动重定向至子路由 /memberDashboard/home（constant__memberDashboard__home），在布局内 <router-view ref="dashboardContent" /> 中渲染会员看板首页；结果：进入会员看板默认首页子视图 （证据：`src/router/index.js#L58-L76`, `src/views/memberDashboard/index.vue#L9`）
2. **[mounted]** 条件：无条件 → 为 document.body 与 document.documentElement 添加 no-scrollbar-gutter 样式类，调用 calcScale() 按 1920×1080 基准计算等比缩放因子并绑定 window.resize 监听；同时折叠子组件 HeaderBlock（header-block）立即刷新时分秒/星期/日期并启动 1 秒间隔 setInterval 实时时钟；结果：大屏容器适配当前窗口尺寸，顶部时钟每秒更新 （证据：`src/views/memberDashboard/index.vue#L97-L101`, `src/views/memberDashboard/index.vue#L119-L123`, `src/views/memberDashboard/components/HeaderBlock.vue#L26-L44`）
3. **[mounted]** 条件：无条件 → 调用 initData() 通过 Promise.all 并行执行 loadConfig() -> getDashboardConfig（GET /admin/dashboard/config，传入 { shId }）与 loadOverview() -> getMemberOverview（GET /admin/dashboard/memberOverview，传入 { shId }）；前者经 applyConfig 更新 moduleVisible 各模块显隐开关，后者更新 memberOverview 并拼装 dashboardTitle（chamberName + '会员看板'），finally 中置 loading = false（覆盖 `callId`: constant__memberDashboard__c005__getDashboardConfig, constant__memberDashboard__c006__getMemberOverview）；结果：完成会员看板配置、标题与会员总览数据加载并结束全屏加载动画，通过 provide(dashboardLayout) 共享给子路由使用 （证据：`src/views/memberDashboard/index.vue#L45-L49`, `src/views/memberDashboard/index.vue#L102`, `src/views/memberDashboard/index.vue#L138-L181`）
4. **[mounted]** 条件：无条件（每 5 分钟周期触发一次，直到 beforeDestroy 清理） → 创建 5 分钟定时刷新器 refreshTimer = setInterval(..., 5 * 60 * 1000)：每次触发调用 loadOverview() 重拉 getMemberOverview（GET /admin/dashboard/memberOverview），并调用 this.$bus.$emit('member-dashboard-refresh') 广播事件通知各子图表组件自行刷新数据，同时保持 /admin 服务端会话令牌续期；在 beforeDestroy 时清理 refreshTimer、HeaderBlock 时钟、resize 监听与滚动条样式类（覆盖 `callId`: constant__memberDashboard__c006__getMemberOverview）；结果：大屏常开场景下每 5 分钟自动更新总览与各图表数据并避免会话过期 （证据：`src/views/memberDashboard/index.vue#L38-L39`, `src/views/memberDashboard/index.vue#L103-L117`, `src/views/memberDashboard/components/HeaderBlock.vue#L30-L32`）

## 四、用户核心交互流

### 切换会员看板首页编辑模式（`flow_toggle_dashboard_edit`）
- **触发入口**：`编辑图标（el-icon-setting）` / `click -> handleEditClick`（`src/views/memberDashboard/index.vue#L15-L19`）
- **前置条件**：当前未处于全屏态（!isFull）；当前激活子路由为看板首页（isHomeRoute，即 $route.name === 'memberDashboardHome'）
  1. 条件：仅在 this.$refs.dashboardContent 存在且暴露 toggleEdit 方法时 → 调用 this.$refs.dashboardContent.toggleEdit() 切换看板首页模块配置/编辑态 → 结果：由首页子路由进入或退出看板编辑模式 （`src/views/memberDashboard/index.vue#L124-L129`）

### 切换大屏浏览器全屏显示（`flow_toggle_fullscreen`）
- **触发入口**：`全屏图标` / `click -> fullToggle`（`src/views/memberDashboard/index.vue#L20-L26`）
- **前置条件**：当前未处于全屏态（!isFull）且浏览器支持 Fullscreen API（screenfull.isEnabled）
  1. 条件：仅在 screenfull.isEnabled 为 true 时 → 注册 screenfull.on('change') 同步 screenfull.isFullscreen 至 isFull，调用 screenfull.toggle() 并翻转本地 isFull 状态 → 结果：页面进入全屏模式并隐藏右下角悬浮操作图标栏；退出全屏时恢复显示 （`src/views/memberDashboard/index.vue#L14`, `src/views/memberDashboard/index.vue#L130-L137`）

### 通过布局实例向子路由按需提供 Vuex 缓存字典数据（`flow_provide_cached_dictionaries`）
- **触发入口**：`子路由组件经 inject('dashboardLayout') 按需调用混入字典方法` / `requestDataMixins -> getFormConfigMixin / getAreaPhoneMixin / getRegionListMixin / getMemberLabelListMixin`（`src/views/memberDashboard/index.vue#L43-L49`, `src/common/mixins/requestDataMixins.js#L27-L86`）
- **前置条件**：子视图或图表组件调用 dashboardLayout 暴露的 requestDataMixins 字典查询方法且对应 Vuex 缓存未命中
  1. 条件：仅在 Vuex requestDataObj.formConfig 未缓存时 → getFormConfigMixin 通过 RequestCacheDecorator(getFormConfig, { cacheTimeSec: 1 }) 调用 GET /admin/chamberConfig/formConfig 并提交 REQUEST_DATA_Obj 写入 Vuex（`callId`: constant__memberDashboard__c001__getFormConfig） → 结果：返回并缓存表单配置字典 （`src/common/mixins/requestDataMixins.js#L27-L37`）
  2. 条件：仅在 Vuex requestDataObj.phoneOptions 未缓存时 → getAreaPhoneMixin 通过 RequestCacheDecorator(getPhoneArea, { cacheTimeSec: 1 }) 调用 GET /admin/region/allAreaMobileCode 并提交 REQUEST_DATA_Obj 写入 Vuex（`callId`: constant__memberDashboard__c002__getPhoneArea） → 结果：返回并缓存国际手机号区号字典 （`src/common/mixins/requestDataMixins.js#L40-L50`）
  3. 条件：仅在 Vuex state.regionList 为空数组时 → getRegionListMixin 通过 RequestCacheDecorator(regionList, { cacheTimeSec: 1 }) 调用 GET /admin/region/regionList，errno === 0 时提交 regionList 写入 Vuex（`callId`: constant__memberDashboard__c003__regionList） → 结果：返回并缓存省市区行政区划字典 （`src/common/mixins/requestDataMixins.js#L53-L67`）
  4. 条件：仅在 Vuex requestDataObj.memberLabelOptions 未缓存时 → getMemberLabelListMixin 通过 RequestCacheDecorator(getTagGroupList, { cacheTimeSec: 1 }) 调用 GET /admin/tag/groupList（page: 1, size: 0, shId），提取 data.list 并提交 REQUEST_DATA_Obj 写入 Vuex（`callId`: constant__memberDashboard__c004__getTagGroupList） → 结果：返回并缓存会员标签分组列表 （`src/common/mixins/requestDataMixins.js#L71-L86`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__memberDashboard__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `constant__memberDashboard__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `constant__memberDashboard__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `constant__memberDashboard__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |
| `constant__memberDashboard__c005__getDashboardConfig` | loadConfig | `GET /admin/dashboard/config` | `c64acd5864...` | - | `src/views/memberDashboard/index.vue#L147` |
| `constant__memberDashboard__c006__getMemberOverview` | loadOverview | `GET /admin/dashboard/memberOverview` | `93580adc55...` | - | `src/views/memberDashboard/index.vue#L172` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `route_redirect` → `constant__memberDashboard__home`（参数：无，`src/router/index.js#L58-L87`）

## 七、副作用与异常边界

- **[route_navigation]** `constant__memberDashboard__home`：访问 /memberDashboard 时路由表自动重定向至子路由 /memberDashboard/home（`src/router/index.js#L58-L76`）
- **[timer_poll]** `refreshTimer (5分钟定时刷新)`：每 5 分钟（DASHBOARD_REFRESH_INTERVAL=300000ms）触发一次 loadOverview() 与事件总线广播，用于刷新大屏数据和保持服务端令牌续期；beforeDestroy 时清除（`src/views/memberDashboard/index.vue#L38-L39`, `src/views/memberDashboard/index.vue#L103-L114`）
- **[timer_poll]** `HeaderBlock.timer (1秒时钟)`：折叠子组件 HeaderBlock 每 1000ms 更新大屏顶部实时时间与星期显示，beforeDestroy 时清除（`src/views/memberDashboard/components/HeaderBlock.vue#L26-L32`）
- **[bus_emit]** `member-dashboard-refresh`：5 分钟定时刷新回调中通过 $bus.$emit('member-dashboard-refresh') 通知各子图表组件自行重拉数据（`src/views/memberDashboard/index.vue#L104-L107`）
- **[vuex_write]** `REQUEST_DATA_Obj / regionList`：当 requestDataMixins 字典方法被调用且未命中缓存时，回填 Vuex 静态字典缓存（`src/common/mixins/requestDataMixins.js#L35`, `src/common/mixins/requestDataMixins.js#L48`, `src/common/mixins/requestDataMixins.js#L61`, `src/common/mixins/requestDataMixins.js#L84`）
- **[other]** `document.body / document.documentElement classList & screenfull`：挂载时添加 no-scrollbar-gutter 隐藏滚动条占位并在销毁时移除；支持通过 screenfull 切换浏览器全屏（`src/views/memberDashboard/index.vue#L98-L99`, `src/views/memberDashboard/index.vue#L115-L116`, `src/views/memberDashboard/index.vue#L130-L137`）

- **边界/异常**：浏览器不支持全屏 API（!screenfull.isEnabled） → fullToggle() 弹出 $message.warning('浏览器不能全屏') 并直接返回（`src/views/memberDashboard/index.vue#L131`）
- **边界/异常**：getDashboardConfig 或 getMemberOverview 请求异常 → 各自 try/catch 捕获异常仅打印 console.warn，不阻塞 Promise.all 结束，initData 的 finally 仍将 loading 置为 false 以免大屏永久卡在加载态（`src/views/memberDashboard/index.vue#L138-L181`）
- **边界/异常**：多次调用 fullToggle() → 每次点击均会调用一次 screenfull.on('change', ...) 注册新回调（未在 beforeDestroy 解绑），反复切换全屏时可能产生重复监听器（`src/views/memberDashboard/index.vue#L130-L137`）

## 八、待核实项与不确定性

- 无显式不确定项。
