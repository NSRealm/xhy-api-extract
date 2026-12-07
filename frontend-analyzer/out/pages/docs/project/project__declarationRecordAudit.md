# `/project/declarationRecordAudit` — 项目评审 > 项目申报审核记录

- **`pageId`**：`project__declarationRecordAudit` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/project/declaration/declarationRecordAudit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3425-L3432`

## 一、页面概览

「项目申报审核记录」页（/project/declarationRecordAudit）位于「项目评审 -> 项目申报审核记录」，按申报记录 ID 展示某条项目申报单的审核/处理流转记录（处理人、时间、环节、状态、意见）。该页是 asyncRouterMap 动态路由，左侧菜单显隐由后端 res.path 匹配重算 meta.hidden 决定，访问须登录且不使用 meta.adminPerm 级别拦截。首屏 created 中先 await 记录概要（GET /admin/declaration/recordDetail）再 await 分页流转记录（GET /admin/declaration/reviewRecord），状态列按 row.status 逐条 v-if 渲染「退回重填/待审核/待评审/专家已审核/拒绝申报」；「返回」按钮先关闭当前标签页再 router.go(-1) 回退上一页。

## 二、四层权限与入口约束

- **访问入口**：左侧菜单「项目评审 -> 项目申报审核记录」直达；业务主入口为「项目评审 -> 项目申报记录」列表页每行的「操作记录」按钮——该行没有 processId 时走 v-else 分支，调用 goDeclarationRecordAudit(row) 执行 $router.push({ path: '/project/declarationRecordAudit', query: { id: row.id } })；综评管理页（/project/finalCommentManagement，路由 meta.title 为「综评管理」）finalCommentManagement.vue 的「操作记录」按钮（第 109-110 行，同样按 row.processId 走 v-if/v-else 分支）也调用同一 goDeclarationRecordAudit(row)（第 633-640 行）执行同路径同参数跳转。
- **URL 参数**：id=申报记录 ID：created 钩子第 82 行读取 this.id = this.$route.query.id，随后作为 recordId 分别传给 recordDetail（概要）与 reviewRecord（流转记录）两个接口

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/declarationRecordAudit`） · 静态隐藏：`False`
- 静态路由表只声明了 path/name/component 与 meta.title（第 3425-3432 行），未设置 meta.hidden，也未设置 meta.adminPerm，因此不进入「写死权限」分支
- 该路由属于 asyncRouterMap，运行时由 permission.js 的 getAddRoute 在第 42-44 行按后端返回的 res.path 重算 child.meta.hidden：checkPathExistence(role, '/project', '/project/declarationRecordAudit') 命中时左侧菜单显示，未命中时隐藏
- 父级菜单 /project（第 3399-3408 行）的 meta.hidden 由「所有子路由是否全部隐藏」推导（第 45-49 行），即子路由全部隐藏时「项目评审」一级菜单才隐藏
- 不在 permission.js 硬编码隐藏名单内（hardcodedHiddenOverrides 为空）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 permission.js 第 135 行的 whiteList（该数组仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），第 158 行的 whiteList.includes(to.path) 对本路由不成立
- 须登录：第 160 行在 !getShId() || !getAdminId() || !getAuthorization() 成立时 next({ path: '/login' })，未取得协会/管理员/令牌三要素无法停留在本页
- 登录后由 loadChamberRoutes 动态注册全部 asyncRouterMap 路由（addRoutes），beforeEach 的第 170-178 行只按登录态与 to.matched[].meta.adminPerm 拦截；本路由未声明 adminPerm，后端菜单路径只参与左侧菜单显隐计算，不参与 URL 直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 状态列是多条互不排斥的独立 v-if，按行值择一渲染：v-if="row.status === -1" 显示红色「退回重填」，v-if="row.status === 0" 显示橙色「待审核」
- 同一状态列继续：v-if="row.status === 1" 显示橙色「待评审」，v-if="row.status === 2" 显示绿色「专家已审核」，v-if="row.status === -2" 显示红色「拒绝申报」；以上五个值均未命中时不渲染任何状态文案
- 表格 v-loading="tableLoading"，但 scripts 中 tableLoading 仅在第 62 行初始化为 false 且再无赋值，请求期间的加载遮罩实际不生效
- 分页器 :page-sizes="pageSizeArrayMixin" 取自全局 mixin（src/common/mixins/commonMixins.js 第 9 行为 [10, 20, 50, 100]），:total 绑定 this.total，:current-page.sync="page"、:page-size.sync="size"
- 表格 :height="tableHeight" 由 changeTableHeight() 按 document.documentElement.clientHeight - 300 计算，并在 window.onresize 时重算
- 「返回」按钮没有 v-if / :disabled 守卫，始终可见可点击

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条后端接口契约：GET /admin/declaration/recordDetail（xhy-declare-service），鉴权等级为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装在发包前自动注入 shId / branchId 并附加 MD5 加签（sign、signTimeStamp）。页面另一处调用 GET /admin/declaration/reviewRecord 在后端 v1 契约中未匹配到路由（前端独有调用点），其鉴权等级未计入 matchedBackendRouteCount（=1）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 第 77-82 行同步执行，不发起任何后端请求） → 同步准备渲染参数：调用 changeTableHeight() 以 document.documentElement.clientHeight - 300 计算 this.tableHeight，并覆盖式注册 window.onresize = () => this.changeTableHeight()；随后读取 this.id = this.$route.query.id 作为后续两个接口的 recordId。；结果：表格初始高度按浏览器可视区算好，this.id 取得 URL 上的申报记录 ID（未携带 query.id 时为 undefined）。 （证据：`src/views/project/declaration/declarationRecordAudit.vue#L77-L82`, `src/views/project/declaration/declarationRecordAudit.vue#L104-L107`）
2. **[created]** 条件：无条件（第 83 行 await 串行，处于下一步骤之前） → await this.getDetailInfo()：调用 getDeclarationRecordDetail 以 query 方式请求 GET /admin/declaration/recordDetail，仅传 recordId = this.id；res.errno !== 0 时执行 this.$message.warning(res.errmsg) 后 return，否则把 res.data?.projectName 与 res.data?.declarer 回填到头部展示字段。（覆盖 `callId`: project__declarationRecordAudit__c001__getDeclarationRecordDetail）；结果：页面顶部渲染「申报人：xxx」「项目名称：xxx」；业务失败（res.errno !== 0）时头部保持空字符串，created 仍继续执行第 84 行的列表加载；但请求在 HTTP 层失败时 http.get 返回的 Promise 会 reject，await 直接抛出，第 84 行 getList 不再发起，且 created 未捕获该 rejection（控制台留下未处理的 Promise 拒绝）。 （证据：`src/views/project/declaration/declarationRecordAudit.vue#L83`, `src/views/project/declaration/declarationRecordAudit.vue#L87-L92`, `src/api/project.js#L82-L84`）
3. **[created]** 条件：仅在 getDetailInfo 正常返回后（第 83 行 await 成功；业务 errno 失败已在方法内 return，仍算正常返回）——第 84 行 await 串行，若第 83 行在 HTTP 层抛出则本步不执行 → await this.getList()：调用 getDeclarationReviewRecord 以 query 方式请求 GET /admin/declaration/reviewRecord，参数为 shId = this.$getShId()（顶层窗口取 localStorage.shId）、recordId = this.id、page = this.page（初始 1）、size = this.size（初始 10）；res.errno !== 0 时 this.$message.warning(res.errmsg)，否则 this.list = res.data || []。（覆盖 `callId`: project__declarationRecordAudit__c002__getDeclarationReviewRecord）；结果：表格渲染该申报记录的处理流转行（v-loading 绑定的 tableLoading 恒为 false，无加载遮罩）；注意本方法只回写 this.list，未回写 this.total，分页器总条数保持初始 0。 （证据：`src/views/project/declaration/declarationRecordAudit.vue#L84`, `src/views/project/declaration/declarationRecordAudit.vue#L94-L103`, `src/api/project.js#L151-L153`, `src/common/index.js#L43-L55`）

## 四、用户核心交互流

### 返回上一页并关闭当前标签页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBark"`（`src/views/project/declaration/declarationRecordAudit.vue#L9`）
- **前置条件**：无前置条件：按钮没有 v-if / :disabled 守卫，始终可点击
  1. 条件：无条件 → 执行 returnBark() 的第一句 this.$closeTagView()：内部从 Vuex tagsView.visitedViews 中按 path + name 匹配当前视图，commit SET_NEED_REFRESH 并 dispatch delVisitedViews 删除该标签页。 → 结果：当前「项目申报审核记录」标签页从顶部标签栏移除，后续回退不会再复现该标签。 （`src/views/project/declaration/declarationRecordAudit.vue#L112-L113`, `src/common/index.js#L250-L260`）
  2. 条件：无条件（紧随 closeTagView 之后同步执行） → 执行 this.$router.go(-1) 返回上一页，走浏览器历史回退，不携带 query/params。 → 结果：回退到跳转来源页（正常链路为「项目申报记录」列表 /project/declarationRecord）；若本页是历史栈首条（外部直达），go(-1) 不产生跳转。 （`src/views/project/declaration/declarationRecordAudit.vue#L114`）

### 分页浏览申报审核流转记录（`flow_browse_pagination`）
- **触发入口**：`分页器页码 / 每页条数选择` / `@current-change="getList"、@size-change="search"`（`src/views/project/declaration/declarationRecordAudit.vue#L40-L43`）
- **前置条件**：created 已完成首次加载（分页器随表格常驻，无 v-if 守卫）
  1. 条件：仅在点击页码触发 @current-change 时 → el-pagination 通过 :current-page.sync 先把 this.page 更新为选中页码，再回调 getList()，以新 page、原 size 重新请求 GET /admin/declaration/reviewRecord（与初始化同一调用点）。（`callId`: project__declarationRecordAudit__c002__getDeclarationReviewRecord） → 结果：表格内容替换为对应页的流转记录；行号列按 (page - 1) * size + 1 + $index 重新编号，但 :total 仍为 0。 （`src/views/project/declaration/declarationRecordAudit.vue#L15-L19`, `src/views/project/declaration/declarationRecordAudit.vue#L40-L43`, `src/views/project/declaration/declarationRecordAudit.vue#L94-L103`）
  2. 条件：仅在切换每页条数触发 @size-change 时 → 触发 debounce(300ms) 包装的 search()：先把 this.page 置为 1，再调用 getList()；this.size 已由 :page-size.sync 同步为所选条数（10/20/50/100）。（`callId`: project__declarationRecordAudit__c002__getDeclarationReviewRecord） → 结果：回到第 1 页并按新的 size 重新取数，避免停留越界页码。 （`src/views/project/declaration/declarationRecordAudit.vue#L40-L43`, `src/views/project/declaration/declarationRecordAudit.vue#L108-L111`, `src/common/index.js#L122-L124`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__declarationRecordAudit__c001__getDeclarationRecordDetail` | getDetailInfo | `GET /admin/declaration/recordDetail` | `4a68e88a60e20c5ad6fb664eb68caf0effe501ad74437dd098d15bb6bfe61121` | - | `src/views/project/declaration/declarationRecordAudit.vue#L88` |
| `project__declarationRecordAudit__c002__getDeclarationReviewRecord` | 初始化/加载 | `GET /admin/declaration/reviewRecord` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/project/declaration/declarationRecordAudit.vue#L95-L100` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__declarationRecordAudit__c001__getDeclarationRecordDetail` | `data.projectName` | `projectName` | 是 | - | `src/views/project/declaration/declarationRecordAudit.vue#L90` |
| `project__declarationRecordAudit__c001__getDeclarationRecordDetail` | `data.declarer` | `declarer` | 是 | - | `src/views/project/declaration/declarationRecordAudit.vue#L91` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/project/declaration/declarationRecordAudit.vue#L114`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：点击「返回」时 $closeTagView() 对 Vuex 做两次写操作：commit SET_NEED_REFRESH 与 dispatch delVisitedViews，删除当前路由对应的标签页。（`src/views/project/declaration/declarationRecordAudit.vue#L112-L113`, `src/common/index.js#L250-L260`）
- **[route_navigation]** `this.$router.go(-1)`：「返回」在关闭标签页后执行历史回退（-1），回到来源页；不写 localStorage、不刷新页面。（`src/views/project/declaration/declarationRecordAudit.vue#L114`）
- **[other]** `window.onresize`：created 中以覆盖赋值方式安装全局 window.onresize 回调用于重算表格高度，组件内未在 beforeDestroy 中解绑或还原原回调（keepAlive=false，路由离开后该回调仍指向已销毁实例的 changeTableHeight）。（`src/views/project/declaration/declarationRecordAudit.vue#L78-L81`）

- **边界/异常**：GET /admin/declaration/recordDetail 返回 res.errno !== 0 → 仅 $message.warning(res.errmsg) 提示并 return，projectName / declarer 保持空字符串，头部显示「申报人：」「项目名称：」空白；created 仍会继续 await this.getList() 加载流转记录列表。若该 errno 为 401/556，全局响应拦截器还会先触发 handleSessionExpiration 清会话并在 1 秒后跳 /login，不会稳定停留在本页。（`src/views/project/declaration/declarationRecordAudit.vue#L83-L84`, `src/views/project/declaration/declarationRecordAudit.vue#L89-L91`, `src/plugins/axios.js#L78-L127`, `src/plugins/axios.js#L160-L174`）
- **边界/异常**：接口在 HTTP 层失败（网络异常/超时/5xx 等） → http.get 返回的 Promise 会 reject：全局响应拦截器对非 401/556 的情形先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，HTTP 状态 401/556 则直接走 handleSessionExpiration 清会话并在 1 秒后跳 /login。记录概要失败时 created 在第 83 行中断、第 84 行列表加载不再发起；列表接口（翻页/改每页条数）失败时表格停留在旧数据。两处 await 均无 try/catch，属于未捕获的 Promise rejection。（`src/plugins/axios.js#L78-L127`, `src/plugins/axios.js#L177-L196`, `src/views/project/declaration/declarationRecordAudit.vue#L83-L84`, `src/views/project/declaration/declarationRecordAudit.vue#L94-L103`）
- **边界/异常**：直接访问 /project/declarationRecordAudit 且 URL 未带 query.id → this.id 为 undefined，两个接口仍以 recordId=undefined 发起；recordDetail 通常返回非 0 errno 弹 warning，reviewRecord 返回空列表，页面头部与表格均无有效数据。（`src/views/project/declaration/declarationRecordAudit.vue#L82`, `src/views/project/declaration/declarationRecordAudit.vue#L88`, `src/views/project/declaration/declarationRecordAudit.vue#L95-L100`）
- **边界/异常**：列表接口返回后需要展示总数 → getList 只写 this.list，未写 this.total（data 中 total 初始为 0 且全文件无其他赋值），:total="total" 恒为 0，分页器显示的总条数为 0，翻页导航缺少真实总数支撑。（`src/views/project/declaration/declarationRecordAudit.vue#L58`, `src/views/project/declaration/declarationRecordAudit.vue#L101-L102`, `src/views/project/declaration/declarationRecordAudit.vue#L40`）
- **边界/异常**：请求进行中期望出现加载遮罩 → v-loading 绑定的 tableLoading 恒为 false（仅第 62 行初始化，无任何赋值语句），请求期间不会出现 loading 遮罩，用户无加载反馈。（`src/views/project/declaration/declarationRecordAudit.vue#L13`, `src/views/project/declaration/declarationRecordAudit.vue#L62`）
- **边界/异常**：行的 step 值不在 stepMap 的 1/2/3 之内 → 「环节」列取 stepMap[row.step]，而 stepMap 仅映射 1 审核材料 / 2 专家评审 / 3 终审；超出范围的 step 渲染为空文本（不报错、不兜底展示原值）。（`src/views/project/declaration/declarationRecordAudit.vue#L22-L26`, `src/views/project/declaration/declarationRecordAudit.vue#L64-L68`）
- **边界/异常**：点击「时间」「状态」两个 sortable 列的表头排序 → 仅依赖 el-table 前端排序（sortable 属性），模板未绑定 sort-change / @sort-change 处理器，不会携带排序参数重新请求后端，跨页排序不生效。（`src/views/project/declaration/declarationRecordAudit.vue#L21`, `src/views/project/declaration/declarationRecordAudit.vue#L27`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：GET /admin/declaration/reviewRecord 在后端 v1 契约中为 UNMATCHED_FRONTEND_ONLY（前端存在唯一调用点、后端未匹配到路由），其真实鉴权等级与返回结构未纳入契约；页面直接以 res.data 作为行数组渲染，无字段级转换，字段语义（username/createTime/step/status/opinion）依赖后端实际返回。（`src/views/project/declaration/declarationRecordAudit.vue#L94-L103`, `src/api/project.js#L151-L153`）
- **[other]**（`refId=None`）：本页通过 mixins: [mixin]（第 54 行）引入 src/common/mixin.js，但页面未使用该 mixin 的任何字段或方法（pickerOptionsToday/Future、branchIdMixin 等均无引用），属统一模板引入；模板中使用的 pageSizeArrayMixin 实际来自全局 Vue.mixin(commonMixins)（src/main.js 第 63 行、commonMixins.js 第 9 行）。（`src/views/project/declaration/declarationRecordAudit.vue#L48-L54`, `src/main.js#L62-L63`, `src/common/mixins/commonMixins.js#L6-L11`）
