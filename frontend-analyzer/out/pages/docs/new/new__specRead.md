# `/new/specRead` — 信息发布 > 文件阅读列表

- **`pageId`**：`new__specRead` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/publish/specialFile/specRead.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L724-L731`

## 一、页面概览

「文件阅读列表」页（/new/specRead）挂在「信息发布 -> 文件阅读列表」，是文件库、新闻、视频、供求、课程、活动、产品、会刊 8 类内容的统一阅读明细页。created 中解析 $route.query 的 id / title / type / excludeSignedUp（type 缺省回落到 special 文件库），再调用 GET /admin/views/list 以 subjectId + typeMap 映射出的 type 分页拉取阅读记录；mounted 通过 mixin 把当前页签标题改写为对应 metaTit（如「文件浏览列表」）。仅当 type === 'activity' 时渲染「报名状态」筛选条；点击姓名列经全局 commonMixins 的 drawerOpen 打开 user-drawer 用户抽屉。「返回」先 $closeTagView() 关闭页签再 $router.go(-1) 回退上一页。左侧菜单显隐由 permission.js 按后端 res.path 重算，路由准入只校验登录态，接口需 Bearer Token。

## 二、四层权限与入口约束

- **访问入口**：主要入口是「信息发布 -> 文件库」specialFileList.vue 阅读次数列图标触发的 handle_view，push 到 /new/specRead?id=&title=&type=special；新闻/视频/供求/课程/活动/产品/会刊等其他列表的浏览记录入口会带入各自的 type 值；已登录管理员也可直接通过 URL 打开（不带 type 时按 special 处理）。
- **URL 参数**：id=业务主体 ID，赋给 this.id 并作为列表请求的 subjectId 上送。；title=主体标题，仅用于顶部「typeMap[type].tit：title」文案展示，不参与查询。；type=内容类型键，取值为 new / trainingVideo / special / supply / training / activity / product / journal，缺省 'special'；决定 typeMap 取到的后端 type 与页面标题。；excludeSignedUp=仅活动浏览生效：值为 1 或 '1' 或 true 时把 this.excludeSignedUp 置 1，并在活动列表请求中附加 excludeSignedUp: true。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/specRead`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中声明，未设置 staticHidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，因此静态声明不构成最终显隐结论。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：本路由没有 adminPerm，于是按后端返回的 res.path 是否包含 /new/specRead 决定——后端菜单下发该路径时左侧显示「信息发布 -> 文件阅读列表」，未下发时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 免登录白名单内（isWhiteList: false）且 requiresLogin 为真：permission.js 第 160–168 行检查 getShId() / getAdminId() / getAuthorization()，任一为空即 next({ path: '/login' })，未登录无法进入。
- 登录后 router.addRoutes 全量注册 asyncRouterMap 动态路由，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 adminPerm、无 proRouter 物理裁剪，已登录管理员可直接通过 URL 打开，菜单路径只作用于第一层显隐。

### 2.3 页内控件门控（`uiElementGuards`）
- 「报名状态」筛选条整块仅在 type === 'activity' 时渲染（v-if="type === 'activity'"），选项为 0=全部用户、1=未报名用户。
- 顶部标题取 typeMap[type].tit（special 为「文件名」、activity 为「活动」、new 为「标题」等），阅读人数取 total || 0；「此处未展示访客的阅读记录」以 el-tooltip 信息图标提示。
- 姓名列文本在 !isIdEmpty(scope.row.userId) 时追加 xhy-link-o 链接样式；userId 为空时仍绑定 @click，但 drawerOpen 首行即 return，不会打开抽屉。
- 分页器 :page-sizes 取全局 commonMixins 的 pageSizeArrayMixin（默认 [10, 20, 50, 100]），页签标题由 mounted 的 updateViewsTagTitleMixin 决定。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页仅 1 条接口契约 GET /admin/views/list（xhy-api），需经 Spring Security AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 签名（sign + signTimeStamp）与 X-CONSOLE-VERSION 头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 从 this.$route.query 解构 { id, title, type, excludeSignedUp }：this.id = id || ''、this.title = title || ''、this.type = type || 'special'；再按 `if (this.type === 'activity' && (excludeSignedUp === 1 || excludeSignedUp === '1' || excludeSignedUp === true))` 把 this.excludeSignedUp 置 1（data 中默认 0）。；结果：确定页面的 subjectId、展示标题、typeMap 取到的后端 type 以及活动浏览的报名状态过滤条件；type 非 activity 时不会进入 excludeSignedUp 分支。 （证据：`src/views/publish/specialFile/specRead.vue#L121-L129`）
2. **[created]** 条件：无条件（created 内紧随 query 解析后调用 this.getList()） → getList() 组装 params = { shId: this.$getShId(), subjectId: this.id, page: this.page, size: this.size, type: this.typeMap[this.type].type }，并在 `this.type === 'activity' && this.excludeSignedUp === 1` 成立时追加 excludeSignedUp: true；同步发起（未 await）viewsList(params)，在 .then 内处理结果。（覆盖 `callId`: new__specRead__c001__viewsList）；结果：errno !== 0 时 $message.warning(res.errmsg) 后 return；成功时 this.total = res.data.total || 0 驱动「阅读人数」，this.list = (res.data.list || []).map(补 index = (page - 1) * size + i + 1) 渲染表格。 （证据：`src/views/publish/specialFile/specRead.vue#L131`, `src/views/publish/specialFile/specRead.vue#L146-L168`, `src/views/publish/specialFile/specRead.vue#L158-L166`）
3. **[mounted]** 条件：无条件（mounted 内调用 mixin 方法） → 调用 mixin（src/common/mixin.js）的 updateViewsTagTitleMixin(this.typeMap[this.type].metaTit)，内部执行 this.$store.dispatch('updateViewsTagTitle', { path: this.$route.path, title })，把当前路由的多页签 / 浏览器标题改写为该类型的 metaTit（special → 文件浏览列表、activity → 活动浏览列表）。；结果：页签标题随 type 变化；若 type 不在 typeMap 中，这一行取 .metaTit 会抛错（见边界说明）。 （证据：`src/views/publish/specialFile/specRead.vue#L134-L136`, `src/common/mixin.js#L520-L522`）

## 四、用户核心交互流

### 关闭页签并返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/publish/specialFile/specRead.vue#L17`）
  1. 条件：无条件 → returnBack() 先执行 this.$closeTagView() 关闭当前页签（closeTagView 内部 commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', 当前路由)），再执行 this.$router.go(-1) 回退上一页。 → 结果：当前页签被移除且历史后退一格，回到来源页（如文件库列表 /new/specialFile 或看板）；若本页是浏览器首个历史页面，go(-1) 无可回退记录，仅完成页签关闭。 （`src/views/publish/specialFile/specRead.vue#L169-L172`, `src/common/index.js#L250-L260`）

### 活动浏览按报名状态筛选（全部用户 / 未报名用户）（`flow_activity_signed_up_filter`）
- **触发入口**：`报名状态（请选择 / 全部用户 / 未报名用户）` / `@change="search"`（`src/views/publish/specialFile/specRead.vue#L22-L28`）
- **前置条件**：type === 'activity'，否则该筛选条整块不渲染；选择「未报名用户」(1) 时才会给请求附加 excludeSignedUp: true
  1. 条件：仅在 type === 'activity' 且筛选条已渲染时 → search() 先把 this.page 置 1，再调用 getList()；getList 内 `this.type === 'activity' && this.excludeSignedUp === 1` 成立时才附加 excludeSignedUp: true，选择「全部用户」(0) 则不带该参数。 → 结果：按报名状态重新拉取第 1 页阅读记录，表格与「阅读人数」同步刷新（与首屏同一调用点，已由 lifecycleInit 覆盖）。 （`src/views/publish/specialFile/specRead.vue#L140-L157`）

### 点击姓名打开用户资料抽屉（`flow_open_user_drawer`）
- **触发入口**：`姓名列文本（{{ scope.row.username ? scope.row.username : '' }}）` / `@click="drawerOpen({type:'toUser',idObj:{userId: scope.row.userId}})"`（`src/views/publish/specialFile/specRead.vue#L35-L41`）
- **前置条件**：scope.row.userId 非空（isIdEmpty 判定为假），否则 drawerOpen 直接 return；页面模板已挂载 <user-drawer ref="userDrawer">（第 51 行）
  1. 条件：仅在 scope.row.userId 不为空时生效 → drawerOpen({ type: 'toUser', idObj: { userId } }) 由全局 commonMixins 提供：先按 type 校验 idObj.userId 是否为空，再在 this.$nextTick 后取 this.$refs.userDrawer 并调用其 openDrawer(idObj)；userDrawer.openDrawer 会重置内部状态、置 drawerVis = true 并请求 userCardInfo({ shId, userId })。 → 结果：右侧抽屉展开该用户的资料；userId 为空时既不打开抽屉也不发请求，本页自身不产生任何额外接口调用。 （`src/views/publish/specialFile/specRead.vue#L37-L39`, `src/views/publish/specialFile/specRead.vue#L51`, `src/common/mixins/commonMixins.js#L38-L59`, `src/components/xhyDrawer/userDrawer.vue#L140-L154`）

### 翻页或切换每页条数重新加载阅读记录（`flow_pagination`）
- **触发入口**：`分页器（layout: total, sizes, prev, pager, next）` / `@current-change="getList" / @size-change="search"`（`src/views/publish/specialFile/specRead.vue#L47-L49`）
- **前置条件**：首屏 viewsList 已返回并驱动 :total
  1. 条件：仅在翻页时（@current-change） → 直接调用 getList()，沿用 :current-page.sync="page" 已更新的页码（与首屏同一调用点，已由 lifecycleInit 覆盖）。 → 结果：按新页码替换表格数据与 total，序号列按 (page - 1) * size + i + 1 重算。 （`src/views/publish/specialFile/specRead.vue#L47-L49`, `src/views/publish/specialFile/specRead.vue#L146-L167`）
  2. 条件：仅在切换每页条数时（@size-change） → search() 先把 this.page 置 1，再调用 getList()。 → 结果：页码回到第 1 页并按新的 size 重新请求列表。 （`src/views/publish/specialFile/specRead.vue#L140-L143`, `src/views/publish/specialFile/specRead.vue#L47-L49`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__specRead__c001__viewsList` | 初始化/加载 | `GET /admin/views/list` | `fb822c645b18e77000607ccf21c823a6efd08a6f9579555907b6b0c6e0bfabc5` | - | `src/views/publish/specialFile/specRead.vue#L158` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__specRead__c001__viewsList` | `data.total` | `total` | 是 | - | `src/views/publish/specialFile/specRead.vue#L160` |
| `new__specRead__c001__viewsList` | `data.list` | `list` | 是 | - | `src/views/publish/specialFile/specRead.vue#L162` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/publish/specialFile/specRead.vue#L171`）

## 七、副作用与异常边界

- **[shared_component_open]** `user-drawer (src/components/xhyDrawer/userDrawer.vue)`：姓名列点击经全局 commonMixins 的 drawerOpen 打开用户抽屉，抽屉内部再请求 userCardInfo 加载资料；该请求不属于本页契约 apiCalls。（`src/views/publish/specialFile/specRead.vue#L37-L39`, `src/views/publish/specialFile/specRead.vue#L51`, `src/components/xhyDrawer/userDrawer.vue#L140-L154`）
- **[vuex_write]** `Vuex:updateViewsTagTitle`：mounted 中 updateViewsTagTitleMixin 派发 updateViewsTagTitle，把当前路由的页签标题改写为 typeMap[type].metaTit。（`src/common/mixin.js#L520-L522`, `src/views/publish/specialFile/specRead.vue#L134-L136`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：$closeTagView() 关闭当前页签：closeTagView 内部 commit('SET_NEED_REFRESH', true) 并按 path + name 匹配后 dispatch('delVisitedViews', view)。（`src/common/index.js#L250-L260`, `src/views/publish/specialFile/specRead.vue#L170`）
- **[route_navigation]** `this.$router.go(-1)（回退上一页）`：「返回」按钮 returnBack()：先 $closeTagView() 关闭页签，再 $router.go(-1) 回退到来源页。（`src/views/publish/specialFile/specRead.vue#L17`, `src/views/publish/specialFile/specRead.vue#L169-L172`）

- **边界/异常**：URL query 的 type 不是 typeMap 已声明的 8 个键之一（如手工改成 foo） → this.typeMap[this.type] 为 undefined：模板顶部 `typeMap[type].tit`、mounted 取 .metaTit、getList 取 .type 都会抛 TypeError，页面无法正常渲染与查询；type 只能由上游页面按约定值传入。（`src/views/publish/specialFile/specRead.vue#L5`, `src/views/publish/specialFile/specRead.vue#L77-L118`, `src/views/publish/specialFile/specRead.vue#L135`, `src/views/publish/specialFile/specRead.vue#L152`）
- **边界/异常**：行数据 userId 为空（isIdEmpty 为真） → 姓名不追加 xhy-link-o 链接色，点击时 drawerOpen 在 `if (type === 'toUser' && isIdEmpty(idObj.userId)) return;` 处直接返回，不打开用户抽屉。（`src/views/publish/specialFile/specRead.vue#L37-L39`, `src/common/mixins/commonMixins.js#L38-L41`）
- **边界/异常**：GET /admin/views/list 返回 errno !== 0 → $message.warning(res.errmsg) 后 return，this.list / this.total 保持上一次结果（首屏为空表、阅读人数 0）。（`src/views/publish/specialFile/specRead.vue#L158-L159`）
- **边界/异常**：type 不是 'activity'（如新闻、文件、会刊浏览） → 「报名状态」筛选条不渲染；getList 也不会附加 excludeSignedUp 参数，按后端默认口径返回全部阅读记录。（`src/views/publish/specialFile/specRead.vue#L22-L28`, `src/views/publish/specialFile/specRead.vue#L155-L157`）
- **边界/异常**：URL 上带 excludeSignedUp=1 但 type 不是 activity → created 内 `this.type === 'activity' && ...` 不成立，this.excludeSignedUp 保持默认 0，该参数被忽略。（`src/views/publish/specialFile/specRead.vue#L127-L129`）
- **边界/异常**：本页作为浏览器首个历史页面直接打开后点击「返回」 → $closeTagView() 先移除页签，但 $router.go(-1) 没有上一页可回退，页面停留在原地（不会跳到任何默认路由）。（`src/views/publish/specialFile/specRead.vue#L169-L172`）
- **边界/异常**：HTTP / 网络层失败（非业务 errno）导致 viewsList 的 Promise reject → axios 响应拦截器先统一提示「后台不能连接，请检查网络或联系协会易系统管理员」（needLogoutErrno 中的 401/556 则走 handleSessionExpiration 的登录过期处理）后该请求以 rejection 结束；getList 的 viewsList(params).then 未接 .catch，.then 不执行，this.list / this.total 保持上一次结果（首屏为空表、阅读人数 0），并产生未捕获的 Promise rejection；页面没有 loading 状态需要复位。（`src/plugins/axios.js#L78-L79`, `src/plugins/axios.js#L172-L196`, `src/views/publish/specialFile/specRead.vue#L158-L167`）
- **边界/异常**：响应 errno === 0 但缺少 data 字段 → `this.total = res.data.total || 0` 与 `res.data.list || []` 都直接读取 res.data，缺少 data 时会在 .then 内抛 TypeError，表格与阅读人数不更新；该异常同样没有 .catch 接住，形成未捕获的 Promise rejection。（`src/views/publish/specialFile/specRead.vue#L158-L166`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：user-drawer（src/components/xhyDrawer/userDrawer.vue）内部的 userCardInfo 等详情接口不在本页契约 apiCalls 中，抽屉展开后的数据加载与交互未在本页切片内展开。（`src/views/publish/specialFile/specRead.vue#L51`, `src/components/xhyDrawer/userDrawer.vue#L140-L154`）
- **[other]**（`refId=None`）：「阅读人数」与列表由后端 /admin/views/list 聚合返回，没有定时轮询：页面业务代码不直接读写 Vuex / storage，但局部 mixin（src/common/mixin.js）在 data 中经 getLocal 只读 localStorage 的 branchId / haveBranch、computed 经 mapGetters 只读 branchListMixin / chamberTypeMixin / chamberDisplayName，mounted 的 updateViewsTagTitleMixin 与「返回」的 $closeTagView 会写 tagsView；数据仅在 created、报名状态筛选、翻页与切换每页条数时刷新。（`src/views/publish/specialFile/specRead.vue#L131`, `src/views/publish/specialFile/specRead.vue#L146-L168`, `src/common/mixin.js#L25-L26`, `src/common/mixin.js#L286-L290`, `src/common/index.js#L9-L11`）
