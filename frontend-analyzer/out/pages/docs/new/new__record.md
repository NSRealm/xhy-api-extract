# `/new/record` — 信息发布 > 文章发布记录

- **`pageId`**：`new__record` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/news/record.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L772-L779`

## 一、页面概览

「文章发布记录」页（/new/record）位于「信息发布 -> 文章发布记录」，用于按文章标题与时间区间检索已发布文章的发布记录并导出明细。页面在 created 中调用 _search() → getRecordList() 请求 GET /admin/infoApp/article/getArticleRecordList 渲染表格与「发布数量」；「导出」按钮 exportList() 先校验搜索条件，再请求 GET /admin/infoApp/article/exportArticleRecord，成功后把后端返回的下载地址赋给 window.location.href 触发 Excel 下载。「分类标签」按钮执行 $router.push({ path: '/new/tag' }) 进入分类标签页。左侧菜单显隐由 permission.js 按后端 res.path 重算，路由准入只校验登录态；两条接口均需 Bearer Token，页面不使用任何共享组件或全局抽屉。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 文章发布记录」进入 /new/record；「新闻动态」列表页（/new/NewsEvents）顶部「更多功能」下拉中的「文章发布记录」项（无 v-if 门槛）经 moreFunClick 的 case 6 调 newsPublishRecord()，执行 $router.push({ path: '/new/record' }) 且不带 query / params；已登录管理员也可通过 URL 直接打开。本页不读取 $route.query 与 $route.params，出站只由「分类标签」按钮单向跳往 /new/tag。
- **URL 参数**：本页不读取 $route.query 与 $route.params（route.queryParamsRead / routeParamsRead 均为空），page（默认 1）、size（默认 10）、title、searchType（默认 1）、year、month、startTime、endTime 全部由组件 data 与页面控件维护。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/record`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中声明，未设置 staticHidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，因此静态声明不构成最终显隐结论。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：本路由没有 adminPerm，于是按后端返回的 res.path 是否包含 /new/record 决定——后端菜单下发该路径时左侧显示「信息发布 -> 文章发布记录」，未下发时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 免登录白名单内（isWhiteList: false）且 requiresLogin 为真：permission.js 第 160–168 行检查 getShId() / getAdminId() / getAuthorization()，任一为空即 next({ path: '/login' })，未登录无法进入。
- 登录后 router.addRoutes 全量注册 asyncRouterMap 动态路由，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 adminPerm、无 proRouter 物理裁剪，已登录管理员可直接通过 URL 打开，菜单路径只作用于第一层显隐。

### 2.3 页内控件门控（`uiElementGuards`）
- 「更多搜索」面板默认收起，显隐由 showMoreSearch 控制：面板高度为 `height: ${ showMoreSearch ? 60 : 0 }px`，阴影为 `0 1px 12px ${ showMoreSearch ? 2 : 0 }px`。
- 年月搜索区仅在 searchType === 1 时渲染（v-if="searchType === 1"）；起止时间区仅在 searchType === 2 时渲染（v-if="searchType === 2"）。
- 「自然月」月份选择器在未选择年份时禁用（:disabled="!year"），且 _search() 内先执行 `if (!this.year) this.month = '';`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 2 条接口契约（GET /admin/infoApp/article/getArticleRecordList 与 GET /admin/infoApp/article/exportArticleRecord）均命中 xhy-info-service 后端路由，需经 Spring Security AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId，并附加 MD5 签名（sign + signTimeStamp）与 X-CONSOLE-VERSION 头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 内直接调用 this._search()） → created 调用 this._search()：_search 先执行 `if (!this.year) this.month = '';` 并把 page 重置为 1，随后同步调用 getRecordList()；getRecordList 组装 shId=this.$getShId()、page、size，title 非空时附加 title，再按 searchType 分支拼接条件（searchType === 1 取 year / month；searchType === 2 先校验 endTime < startTime，再取 startTime / endTime），最后 await getArticleRecordList(params)。（覆盖 `callId`: new__record__c001__getArticleRecordList）；结果：请求返回后先判 errno（非 0 时 $message.warning(res.errmsg) 中止），成功时列表取 res.data.list 并为每行补 index = (page - 1) * size + index + 1，total 取 res.data.total 驱动顶部「发布数量」与分页器。 （证据：`src/views/publish/news/record.vue#L110-L119`, `src/views/publish/news/record.vue#L120-L153`, `src/views/publish/news/record.vue#L141`, `src/views/publish/news/record.vue#L145-L152`）

## 四、用户核心交互流

### 按文章标题与时间条件检索发布记录（`flow_search`）
- **触发入口**：`请输入文章标题 / 选择年份 / 自然月 / 选择开始日期 / 选择结束日期` / `@input="_search"（标题输入框）；@change="_search"（年份、自然月、开始日期、结束日期）`（`src/views/publish/news/record.vue#L7-L10`, `src/views/publish/news/record.vue#L34-L56`）
- **前置条件**：任一筛选项变更即触发 _search，页面没有独立的「查询」按钮；结束日期早于开始日期时本次查询会被拦截并清空起止时间
  1. 条件：无条件（标题输入或任一日期控件变更即触发） → 变更事件直接调用 _search()：先清空无年份时的 month、把 page 置 1，再调用 getRecordList() 按当前 searchType 重新组装参数并请求列表（与首屏同一调用点，已由 lifecycleInit 覆盖）。 → 结果：表格与「发布数量」刷新为命中条件的记录；searchType === 2 且 endTime < startTime 时清空起止时间并提示「开始时间要求小于结束时间！」，本次不发请求。 （`src/views/publish/news/record.vue#L115-L119`, `src/views/publish/news/record.vue#L128-L139`）

### 展开或收起更多搜索面板（`flow_toggle_more_search`）
- **触发入口**：`更多搜索` / `@click="toggleMoreSearch"`（`src/views/publish/news/record.vue#L14-L16`）
  1. 条件：无条件 → toggleMoreSearch() 执行 this.showMoreSearch = !this.showMoreSearch，只切换面板显隐，不发起任何请求。 → 结果：面板高度在 60px 与 0px 之间切换，箭头图标在 el-icon-arrow-up 与 el-icon-arrow-down 之间切换。 （`src/views/publish/news/record.vue#L21-L24`, `src/views/publish/news/record.vue#L196-L198`）

### 切换年月搜索与起止时间搜索模式（`flow_change_search_type`）
- **触发入口**：`分类搜索（年月搜索 / 起止时间）` / `@change="changeSearchType"`（`src/views/publish/news/record.vue#L27-L31`）
  1. 条件：无条件 → changeSearchType(type) 依次清空 year、month、startTime、endTime，再把 searchType 置为 type；方法内不调用 _search / getRecordList。 → 结果：搜索区在年月模式与起止时间模式之间切换，已选时间被清空，列表保持切换前的数据，需用户重新选择时间才会重查。 （`src/views/publish/news/record.vue#L208-L214`）

### 重置时间筛选条件并重新查询（`flow_reset_search`）
- **触发入口**：`重置` / `@click="resetMoreSearch"`（`src/views/publish/news/record.vue#L59-L61`）
  1. 条件：无条件 → resetMoreSearch() 依次清空 year、month、startTime、endTime，随后调用 _search()（page 置 1 并重新请求列表）。 → 结果：时间条件被清空，回到第 1 页的默认列表；标题关键字与 searchType 不受影响。 （`src/views/publish/news/record.vue#L200-L206`）

### 跳转文章分类标签页（`flow_go_news_tag`）
- **触发入口**：`分类标签` / `@click="goNewsTag"`（`src/views/publish/news/record.vue#L17`）
  1. 条件：无条件 → goNewsTag() 执行 this.$router.push({ path: '/new/tag' })，跳转到「文章分类标签」页。 → 结果：离开文章发布记录页，进入 /new/tag 分类标签管理页。 （`src/views/publish/news/record.vue#L154-L159`）

### 按当前搜索条件导出发布记录（`flow_export`）
- **触发入口**：`导出` / `@click="exportList"`（`src/views/publish/news/record.vue#L64`）
- **前置条件**：searchType === 1 时必须已选年份与月份，否则提示「请精确到月份！」；searchType === 2 时必须已选开始与结束时间，否则提示「请选择起止时间！」
  1. 条件：无条件（点击即执行前置校验） → exportList() 组装 shId=this.$getShId()，按 searchType 分支写入 year / month 或 startTime / endTime（searchType 既不等于 1 也不等于 2 时提示「请选择搜索条件！」并返回），title 非空时附加 title，随后 await exportArticleRecord(params)。（`callId`: new__record__c002__exportArticleRecord） → 结果：res.errno !== 0 时提示 res.errmsg；成功时执行 `window.location.href = res.data`，以整页跳转方式下载后端生成的导出文件。 （`src/views/publish/news/record.vue#L160-L184`）

### 翻页或切换每页条数重新加载发布记录（`flow_pagination`）
- **触发入口**：`分页器（layout: total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/publish/news/record.vue#L79-L83`）
- **前置条件**：首次列表请求已返回并驱动 :total
  1. 条件：仅在切换每页条数时（@size-change） → handleSizeChange(val) 设置 this.size = val 并把 this.page 重置为 1，再调用 getRecordList()。 → 结果：页码回到第 1 页并按新的 size 重新请求，序号列按新的 (page - 1) * size + index + 1 重算。 （`src/views/publish/news/record.vue#L186-L190`）
  2. 条件：仅在翻页时（@current-change） → handleCurrentChange() 直接调用 getRecordList()，沿用 :current-page.sync="page" 已更新的页码（与首屏同一调用点，已由 lifecycleInit 覆盖）。 → 结果：按新页码替换表格数据与 total，表格不保留上一页内容。 （`src/views/publish/news/record.vue#L192-L194`, `src/views/publish/news/record.vue#L79-L83`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__record__c001__getArticleRecordList` | getRecordList | `GET /admin/infoApp/article/getArticleRecordList` | `797c0582c0af98dabd78a7c05cd545f1ba21e45ab1d634d36bef4bea6ebbd736` | - | `src/views/publish/news/record.vue#L141` |
| `new__record__c002__exportArticleRecord` | 导出 | `GET /admin/infoApp/article/exportArticleRecord` | `d11950502cfcdc4a49792a0ab57866b584eb156a0e093fc532eccfaba15c88f4` | - | `src/views/publish/news/record.vue#L181` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__record__c001__getArticleRecordList` | `data.list` | `list` | 是 | - | `src/views/publish/news/record.vue#L145` |
| `new__record__c001__getArticleRecordList` | `data.total` | `total` | 是 | - | `src/views/publish/news/record.vue#L152` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `new__tag`（参数：无，`src/views/publish/news/record.vue#L156-L158`）

## 七、副作用与异常边界

- **[file_export]** `window.location.href（导出接口返回的 res.data 下载地址）`：exportArticleRecord 成功返回后直接把 res.data 赋给 window.location.href，由浏览器按后端给出的地址下载导出文件；前端不做 blob 封装，也没有二次确认或进度展示。（`src/views/publish/news/record.vue#L181-L183`）
- **[route_navigation]** `new__tag (/new/tag)`：「分类标签」按钮 goNewsTag() 通过 this.$router.push({ path: '/new/tag' }) 跳转文章分类标签页。（`src/views/publish/news/record.vue#L155-L159`）

- **边界/异常**：searchType === 2 且 endTime < startTime → getRecordList 用字符串比较 `this.endTime < this.startTime` 判定后清空 startTime 与 endTime，并 `return this.$message.warning('开始时间要求小于结束时间！')`，本次不发起列表请求。（`src/views/publish/news/record.vue#L131-L136`）
- **边界/异常**：GET /admin/infoApp/article/getArticleRecordList 返回 errno !== 0 → `if (res.errno !== 0) return this.$message.warning(res.errmsg)`，list 与 total 不更新，表格保持上一次结果（首屏时为空表）。（`src/views/publish/news/record.vue#L141-L142`）
- **边界/异常**：响应缺少 data.list 或 data.total → `let list = res?.data?.list || []` 以空数组渲染表格，`this.total = res?.data?.total || 0` 兜底为 0，「发布数量」显示 0。（`src/views/publish/news/record.vue#L145-L152`）
- **边界/异常**：searchType === 1 但 year 或 month 为空时点击「导出」 → exportList 提前 `return this.$message.warning("请精确到月份！")`，不调用导出接口。（`src/views/publish/news/record.vue#L168-L171`）
- **边界/异常**：searchType === 2 但 startTime 或 endTime 为空时点击「导出」 → 提示「请选择起止时间！」并中止，不调用导出接口。（`src/views/publish/news/record.vue#L172-L175`）
- **边界/异常**：searchType 既不是 1 也不是 2（如被外部改写 data） → exportList 走 else 分支提示「请选择搜索条件！」并返回；列表侧此时不会附加任何时间参数。（`src/views/publish/news/record.vue#L176-L178`, `src/views/publish/news/record.vue#L128-L139`）
- **边界/异常**：切换「分类搜索」类型后未再选择任何时间 → changeSearchType 只清空 year / month / startTime / endTime 与 searchType，不调用 _search，列表仍为切换前的结果，不会自动重查。（`src/views/publish/news/record.vue#L208-L214`）
- **边界/异常**：导出接口返回 errno !== 0 → 提示 res.errmsg 后中止，不执行 window.location.href 跳转，用户停留在当前页。（`src/views/publish/news/record.vue#L181-L183`）
- **边界/异常**：HTTP / 网络层失败（非业务 errno）导致 getArticleRecordList 或 exportArticleRecord 的 Promise reject → axios 响应拦截器先统一提示「后台不能连接，请检查网络或联系协会易系统管理员」（needLogoutErrno 中的 401/556 则走 handleSessionExpiration 的登录过期处理）后该请求以 rejection 结束；getRecordList 与 exportList 的 await 都没有 try/catch，_search / handleSizeChange / handleCurrentChange 也直接调用 getRecordList 而未 await / catch，因此失败时 this.list / this.total（或导出跳转）不更新，并产生未捕获的 Promise rejection；页面本身没有 loading 状态需要复位。（`src/plugins/axios.js#L78-L79`, `src/plugins/axios.js#L172-L196`, `src/views/publish/news/record.vue#L115-L119`, `src/views/publish/news/record.vue#L141`, `src/views/publish/news/record.vue#L181`, `src/views/publish/news/record.vue#L186-L194`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：导出行为完全依赖后端返回的 res.data 绝对地址（可能是临时签名 URL 或 CDN 地址），前端只做 window.location.href 整页跳转，文件生成内容与有效期由后端导出任务决定；跳转会离开当前 SPA 路由。（`src/views/publish/news/record.vue#L181-L183`）
- **[other]**（`refId=None`）：页面不写 Vuex / localStorage（shId 由全局 $getShId() 从 localStorage 只读后随请求上送）、没有定时轮询或事件总线订阅，导出的实际执行进度在前端不可观测；表格数据只在 created、筛选变更、重置、切换每页条数与翻页时刷新。（`src/views/publish/news/record.vue#L110-L119`, `src/views/publish/news/record.vue#L186-L206`, `src/common/index.js#L43-L55`）
