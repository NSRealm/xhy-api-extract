# `/finance/PayRecord` — 财务管理 > 会费缴纳

- **`pageId`**：`finance__PayRecord` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/finance/payRecord/payRecord.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`, `FE-MIXIN-01`
- **源码证据**：`src/router/index.js#L2586-L2593`

## 一、页面概览

「会费缴纳」页（/finance/PayRecord）位于「财务管理 -> 会费缴纳」，是协会查看与维护会员会费缴纳记录的复杂业务页：顶部展示已缴纳金额合计，支持按缴费日期/会费日期、姓名或单位或会员编号、会员主体、会员等级、会员标签、分支机构组合筛选，并集成了跳转缴费统计、跳转会费预警、批量操作（会费导入、未缴费导出、已缴费导出按时间/按职务）、行内添加缴费、编辑与删除缴费记录，以及会员/分支机构抽屉和会费订单详情抽屉。左侧菜单显隐由后端 res.path 匹配重算 meta.hidden，本路由须登录且不在 whiteList 内，但不按后端菜单路径拦截 URL 直达。首屏 created 按源码顺序连续发起 GET /admin/memberShip/list、GET /admin/job/listV2、GET /admin/tag/groupList 三个调用（会员标签分组命中 Vuex 缓存时直接返回、不发包；彼此无 await 阻塞、异步并发完成），写操作走 POST /admin/memberShip/update 与 POST /admin/memberShip/delete，两类导出走 GET /admin/memberShip/exportExpiredListNew 与 GET /admin/memberShip/exportRecordList 并 window.open 新窗口下载。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「财务管理 -> 会费缴纳」进入 /finance/PayRecord（routeName=PayRecord，asyncRouterMap 子路由）；也可由已登录管理员直接使用 URL 访问该路由。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/PayRecord`） · 静态隐藏：`False`
- 路由声明在 asyncRouterMap 中，meta 仅含 title: '会费缴纳'，既未声明静态 hidden 隐藏，也未声明 meta.adminPerm
- 左侧菜单显隐由 permission.js getAddRoute 按后端返回的 res.path 是否包含该路径重算 child.meta.hidden（src/permission.js#L42-L44）：后端下发 /finance/PayRecord 时左侧菜单显示，未下发时隐藏；该计算只作用于左侧导航渲染，不参与路由注册与 URL 直达判定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）之内，进入前须通过登录态校验：取不到 shId / adminId / getAuthorization() 时由 beforeEach 重定向到 /login
- 登录后动态路由经由 router.addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 做拦截；本路由未声明 meta.adminPerm，因此无管理级别限制，也不会因后端菜单未下发而拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「统计」入口 div 受 `v-if="!branchIdMixin"` 控制：当前身份绑定到具体分支机构（branchIdMixin 非 0）时整体不渲染（L75-L78）
- 「分支机构」下拉位于高级筛选面板内，同时受 `v-show="showMoreSearch"` 与 `v-if="(!branchIdMixin || isBranchTypeFour) && haveBranch"` 控制：仅当前协会存在分会（haveBranch 为真）且（未绑定分会或为四类分会）时渲染（L96-L105）
- 「会员等级」下拉受 `v-if="jobList.length"` 控制，getJobList 未返回数据时不渲染（L119-L126）
- 行内「添加缴费」图标外层 el-tooltip 受 `v-if="canAddPaymentRecord(row.payedTo)"` 控制：payedTo 为空返回 true；以 9999 开头（终身）返回 false；否则 `nowTime.getTime() - paymentEndTime.getTime() >= 0`（已到期）才显示（L193-L201、L809-L815）
- 「编辑」按钮受 `:disabled="!canEditPayment(scope.row)"` 控制，canEditPayment = `!!row.payId && !(Number(row.refundStatus) > 0 && Number(row.refundStatus) !== 4) && Number(row.payStatus) !== -1`；禁用时由 el-tooltip 展示 editDisabledReason（无关联订单 / 退款中或已退款）（L205-L211、L745-L753）
- 编辑弹窗内「实缴会费」输入受 `:disabled="!user.canEditAmount"` 控制，canEditAmount 要求 originalPayment 非空、payId 存在、无 transactionId、退款状态合法、payStatus !== -1 且 payType === 3（对公转账）（L272-L278、L858）
- 编辑弹窗 el-form 由 `v-if="recordVis"` 控制重渲染；「缴费续至」日期选择器受 `v-if="user.memberFeeTermType !== 'LIFETIME'"` 控制，终身套餐改为只读文本（L224-L262）
- member-import 仅在 `v-if="userPay"` 为真（即命令为 payImport 后置 'payImport'）时挂载；payment-record-form 仅在 `v-if="paymentRecordVisible"` 为真时挂载（L302-L309）
- 会员主体下拉选项由 memberSubjectFilterOptions 计算：`$isMixedMemberType()` 为真时额外插入「全部」(value '')，单一会员类型时不出现「全部」（L455-L462）
- 「缴费起始」「缴费至」两列在终身记录（endTime 以 9999 开头）或年度套餐记录（memberModel === 3 && feeType === 1 && startYear === endYear && endTime.startsWith(endYear+'-12-31')）时由 arraySpanMethod 合并显示（columnIndex 6 返回 [1, 2]，7 返回 [0, 0]）（L178-L204、L581-L598）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 8 条直接关联的 xhy-api 后端接口契约（/admin/memberShip/list、/admin/job/listV2、/admin/tag/groupList、/admin/departUser/detailByMemberId、/admin/memberShip/exportExpiredListNew、/admin/memberShip/exportRecordList、/admin/memberShip/update、/admin/memberShip/delete）均受 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 身份校验保护；全局 Axios 封装在发包前自动注入 shId / branchId 并计算 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 先于组件自身 created 执行） → pageStateMixin.created 以 `this.$route.fullPath` 作为 currentRouteName，读取 Vuex state.pageCommonState 中该 key 的对象，并对组件已声明的同名字段逐个回填（回填范围由 Vuex 缓存中实际存在的键决定，逐个判断组件是否已声明同名字段；本页 created 里的 `needSetDataKeyMixin = ['page','limit','changeBranchId','startYear','endYear','username','memberType']` 只用于 beforeDestroy 时决定写回哪些字段）。；结果：重建上次离开本页时的筛选条件与分页状态，供随后的首屏请求直接复用。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/finance/payRecord/payRecord.vue#L479-L480`）
2. **[created]** 条件：无条件（其中 changeBranchId 预置仅在 `this.branchIdMixin && !this.isBranchTypeFour` 成立时执行） → 组件 created 初始化筛选上下文：若 `this.branchIdMixin && !this.isBranchTypeFour` 则 changeBranchId 预置为当前分会；读 `this.$store.state.pageCommonState[this.currentRouteName]`，当 pageState.selectYear 存在且 pageState.startYear 为空时用缓存的 selectYear 同时覆盖 startYear 与 endYear；若 `$fixedMemberType()` 返回非空则写入 memberType；随后把 `{branchId:'', branchName:'全部'}` 与 `{branchId:0, branchName: chamberDisplayName}` 压入 branchList。；结果：筛选控件（日期类型、年份、会员主体、分支机构）获得初始值，为后面的三个首屏请求准备参数。 （证据：`src/views/finance/payRecord/payRecord.vue#L476-L495`, `src/views/finance/payRecord/payRecord.vue#L396-L397`）
3. **[created]** 条件：无条件 → 调用 this.getRecordList() 发起列表查询：组装 `{shId: getShId(), page: this.page, limit: this.limit, branchId: this.changeBranchId, dateType: this.dateType}`，按需附加 tagIds（memberTagIds 非空时 join(',')）、username、memberType、jobId；先经 setDateParams 校验日期条件，通过后置 `tableLoading = true` 并调用 GET /admin/memberShip/list。该调用未被 await，与后续两个请求按源码顺序同步发起、异步并发完成。（覆盖 `callId`: finance__PayRecord__c006__payNotify）；结果：res.errno === 0 时写入 count、recordList（每条补 index，username 用 unescape 解码）、isMemFeeStatusCount、notMemFeeStatusCount 与 memberFeeSum（顶部「已缴纳金额」，模板对其 toFixed(2) 后过 numberFormat 过滤器）；finally 中复位 tableLoading。 （证据：`src/views/finance/payRecord/payRecord.vue#L496`, `src/views/finance/payRecord/payRecord.vue#L701-L739`, `src/views/finance/payRecord/payRecord.vue#L719`）
4. **[created]** 条件：无条件 → 调用 this.getJobList()：组装 `{shId: this.$getShId(), forbidden: false}`，若 changeBranchId 有值先写入 branchId，再对 `!this.$independentBranch` 强制覆盖 `params.branchId = 0`；await GET /admin/job/listV2 后，`res.errno !== 0` 时 $message.warning(res.errmsg) 并 return，否则 `this.jobList = res?.data?.list || []`。（覆盖 `callId`: finance__PayRecord__c002__memberJobList）；结果：填充「会员等级」下拉数据源，并决定该筛选项是否渲染（`v-if="jobList.length"`）。 （证据：`src/views/finance/payRecord/payRecord.vue#L500`, `src/views/finance/payRecord/payRecord.vue#L528-L536`, `src/views/finance/payRecord/payRecord.vue#L533`）
5. **[created]** 条件：无条件 → 调用 this.getMemberLabelListRequest() → getMemberLabelListMixin()：优先读 Vuex `requestDataObj.memberLabelOptions` 缓存（命中即返回，不发包），未命中则以 `{page:1, size:0, shId: this.$getShId()}` 经 RequestCacheDecorator 调用 GET /admin/tag/groupList，取 `res?.data?.list || []` 后 commit 到 `REQUEST_DATA_Obj.memberLabelOptions`。（覆盖 `callId`: finance__PayRecord__c001__getTagGroupList）；结果：填充「会员标签」下拉的分组选项（按 groupName 分组的 tagName），结果写入 Vuex 供其他页面复用。 （证据：`src/views/finance/payRecord/payRecord.vue#L501`, `src/views/finance/payRecord/payRecord.vue#L524-L526`, `src/common/mixins/requestDataMixins.js#L71-L86`）
6. **[mounted]** 条件：无条件 → changeTableHeight() 以 `document.documentElement.clientHeight - 300` 计算 tableHeight，并在 `$nextTick` 中调用 `this.$refs.Table?.doLayout()`；同时把 `window.onresize` 覆写为再次调用 changeTableHeight。；结果：表格高度随窗口自适应，列宽在 xhy-table 上重新布局。 （证据：`src/views/finance/payRecord/payRecord.vue#L504-L516`）

## 四、用户核心交互流

### 展开或收起高级筛选面板（`flow_toggle_advanced_search`）
- **触发入口**：`筛选` / `@click="toggleMoreSearch"`（`src/views/finance/payRecord/payRecord.vue#L63-L66`）
  1. 条件：无条件 → toggleMoreSearch() 执行 `this.showMoreSearch = !this.showMoreSearch`；面板 `<div v-show="showMoreSearch" class="advanced-search-panel">` 随之显示/隐藏，按钮同时按 `:class="{ active: showMoreSearch }"` 切换高亮。 → 结果：展示或收起分支机构、会员主体、会员等级、会员标签四个高级筛选项（纯前端显隐，不发请求）。 （`src/views/finance/payRecord/payRecord.vue#L63-L66`, `src/views/finance/payRecord/payRecord.vue#L96-L146`, `src/views/finance/payRecord/payRecord.vue#L959-L961`）

### 修改筛选条件后重新查询列表（`flow_filter_and_search`）
- **触发入口**：`缴费日期类型（缴费日期/会费日期）、日期范围、开始年份、结束年份、姓名/单位/会员编号输入框、会员主体、会员等级、会员标签` / `@change="_search"（关键字为 @input="_search"）`（`src/views/finance/payRecord/payRecord.vue#L13-L16`, `src/views/finance/payRecord/payRecord.vue#L109-L143`）
- **前置条件**：日期范围选择器仅 `v-show="dateType === 1"` 时可见；开始/结束年份仅 `v-show="dateType === 2"` 时可见；会员等级下拉仅在 `jobList.length` 非 0 时渲染；会员标签、会员主体与上述会员等级下拉在高级筛选面板内（需先点「筛选」展开面板）；开始/结束年份控件在主筛选区（不在高级筛选面板内），仅受 `v-show="dateType === 2"` 控制，与面板是否展开无关
  1. 条件：无条件（本页 _search 未做防抖，每次变化立即触发） → _search() 先把 page 置 1，再调用 getRecordList()：重新组装 shId/page/limit/branchId/dateType，并按当前 memberTagIds、username、memberType、payJobId 是否非空决定是否附加 tagIds/username/memberType/jobId，随后发起 GET /admin/memberShip/list。 → 结果：列表回到第 1 页并按新条件刷新，count 与 memberFeeSum（顶部已缴纳金额）同步更新。 （`src/views/finance/payRecord/payRecord.vue#L696-L699`, `src/views/finance/payRecord/payRecord.vue#L701-L719`）

### 切换分支机构并刷新会员等级与列表（`flow_change_branch`）
- **触发入口**：`分支机构下拉（请选择）` / `@change="clickChangeBranch"`（`src/views/finance/payRecord/payRecord.vue#L98-L105`）
- **前置条件**：该下拉需先点「筛选」展开面板（`v-show="showMoreSearch"`），且满足 `(!branchIdMixin || isBranchTypeFour) && haveBranch` 才渲染；选项来源为 branchList：先固定「全部」与当前协会名（branchId 0），再追加 branchListMixin 中 `branchType !== 3` 的分会
  1. 条件：仅在 this.$independentBranch 为真（独立分会模式）时 → clickChangeBranch() 先把 payJobId 清空，再调用 getJobList() 以新分支重新请求 GET /admin/job/listV2（params 中 branchId 取 changeBranchId）；`!this.$independentBranch` 时直接跳过本步进入下一步的 _search。（`callId`: finance__PayRecord__c002__memberJobList） → 结果：会员等级下拉按新分支刷新，已选的会员等级被清空，避免跨分支误筛。 （`src/views/finance/payRecord/payRecord.vue#L689-L695`, `src/views/finance/payRecord/payRecord.vue#L528-L536`）
  2. 条件：无条件（两种模式最后都会执行） → _search() 重置 page=1 并调用 getRecordList()，以新的 branchId 请求 GET /admin/memberShip/list。 → 结果：列表按所选分支机构重新查询并回到第 1 页。 （`src/views/finance/payRecord/payRecord.vue#L694`, `src/views/finance/payRecord/payRecord.vue#L696-L699`）

### 批量操作：会费导入、未缴费导出、已缴费导出（按时间/按职务）（`flow_batch_operations`）
- **触发入口**：`批量操作（下拉：会费导入 / 未缴费导出 / 已缴费导出（按时间） / 已缴费导出（按职务））` / `@command="morePage"`（`src/views/finance/payRecord/payRecord.vue#L80-L90`）
- **前置条件**：morePage(path) 按 command 值分派：payImport → 导入；exportNoPay → 未缴费导出；exportByTime → _exportRecordList('timeDesc')；exportByJob → _exportRecordList('jobDesc')
  1. 条件：仅在 command === 'exportNoPay' 时 → morePage 调用 _exportNoPay()：组装 `{shId: this.$getShId(), branchId: this.changeBranchId}`，payJobId 存在时附加 jobId，请求 GET /admin/memberShip/exportExpiredListNew；回调中 `res.errno === 0` 时 `window.open(res.data, '_blank')` 打开后端返回的下载地址，否则 $message.warning(res.errmsg)。（`callId`: finance__PayRecord__c004__exportExpiredListNew） → 结果：未缴费会员名单以新窗口下载；接口失败时只提示错误文案，不跳转。 （`src/views/finance/payRecord/payRecord.vue#L615-L616`, `src/views/finance/payRecord/payRecord.vue#L628-L641`）
  2. 条件：仅在 command === 'exportByTime' 或 'exportByJob' 时 → morePage 调用 _exportRecordList(sort)，sort 分别为 'timeDesc' 与 'jobDesc'：组装 `{shId, branchId, sort, dateType}`，memberTagIds 非空时加 tagIds=join(',')，payJobId 存在时加 jobId，先经 setDateParams(params) 校验日期条件（返回 false 直接 return 不发包），通过后请求 GET /admin/memberShip/exportRecordList；`res.errno === 0` 时 `window.open(res.data, '_blank')`，否则 $message.warning(res.errmsg)。（`callId`: finance__PayRecord__c005__exportRecordList） → 结果：已缴费明细按时间倒序或职务倒序导出，新窗口打开下载地址；年份条件不合法时终止导出并给出提示。 （`src/views/finance/payRecord/payRecord.vue#L617-L620`, `src/views/finance/payRecord/payRecord.vue#L642-L662`, `src/views/finance/payRecord/payRecord.vue#L652-L654`）
  3. 条件：仅在 command === 'payImport' 时 → morePage 先把 `this.userPay = 'payImport'`（触发 `v-if="userPay"` 挂载 member-import），再在 `$nextTick` 中调用 `this.$refs['user-pay-import'].clickImport()` 唤起导入弹窗；导入成功回调 importSuccess() 执行 `this.page = 1; this.getRecordList()`。 → 结果：打开会费导入组件完成批量导入，成功后列表回到第 1 页刷新以展示新记录。 （`src/views/finance/payRecord/payRecord.vue#L302`, `src/views/finance/payRecord/payRecord.vue#L621-L626`, `src/views/finance/payRecord/payRecord.vue#L599-L602`）

### 编辑缴费记录并保存（缴费时间、缴费期间、实缴会费）（`flow_edit_payment`）
- **触发入口**：`编辑` / `@click="update(scope.row)"`（`src/views/finance/payRecord/payRecord.vue#L205-L211`）
- **前置条件**：按钮受 `:disabled="!canEditPayment(scope.row)"` 限制：无关联订单（!row.payId）、退款中或已退款（refundStatus > 0 且 !== 4）、或 payStatus === -1 时禁用；禁用时 el-tooltip 展示 editDisabledReason 的文案；「实缴会费」输入能否编辑取决于 user.canEditAmount
  1. 条件：无条件 → update(row)：置 `tit = '编辑缴费记录'`、`recordId = row.membershipId`，把行数据映射进 user（其中 totalFee 取 `row.originalPayment ?? ''`，canEditAmount 由长布尔表达式计算），记录 editOriginal（createTime/note/payment/startTime/endTime）与 lastStartTime，最后 `recordVis = true` 打开弹窗并渲染 `v-if="recordVis"` 的表单。 → 结果：弹窗展示记录类型、缴费起始/续至、实缴会费、支付方式、修改原因与备注，且只有真正修改的字段会在保存时提交。 （`src/views/finance/payRecord/payRecord.vue#L833-L870`, `src/views/finance/payRecord/payRecord.vue#L224-L231`）
  2. 条件：仅在「缴费起始」被修改（@change 触发）时 → handleStartTimeChange(value)：归一化日期，空值直接返回；更新 lastStartTime 后，若套餐类型不是 YEAR、无上次基准或无续至则返回；否则用 standardEndFor 计算标准期间偏移量并平移续至；平移结果不合法（`parseDate(shifted) <= parseDate(next)`）时清空 `user.endTime` 并提示「缴费续至已清空，请重新选择」。 → 结果：缴费续至按原套餐期间偏差同步平移，避免起止期间错位。 （`src/views/finance/payRecord/payRecord.vue#L256`, `src/views/finance/payRecord/payRecord.vue#L789-L807`）
  3. 条件：仅在点击「确 定」且通过全部前端校验时 → optUpdate()：校验修改原因 trim 后 1~50 字；仅当 createTime/note/payment/期间相对 editOriginal 发生变化时才写入 params（createTime 变更但为空 → 提示；实缴会费须匹配 `/^\d+(\.\d{1,2})?$/` 且不超过 99999999.99；期间变更须起始非空、续至非空且晚于起始、年份小于 9000，终身套餐只提交起始）；随后 $confirm 二次确认，确认后调用 POST /admin/memberShip/update。（`callId`: finance__PayRecord__c007__payUpdate） → 结果：按 res.errno 选择 success / warning 提示 res.errmsg；未通过校验时只提示、不发包、弹窗保持打开。 （`src/views/finance/payRecord/payRecord.vue#L298`, `src/views/finance/payRecord/payRecord.vue#L872-L922`, `src/views/finance/payRecord/payRecord.vue#L914`）
  4. 条件：仅在 payUpdate 返回 res.errno === 0 时 → 关闭弹窗（`recordVis = false`）并调用 getRecordList() 重新请求 GET /admin/memberShip/list，刷新列表与顶部已缴纳金额统计。 → 结果：列表反映最新缴费时间/期间/实缴金额；失败时弹窗保留便于重试。 （`src/views/finance/payRecord/payRecord.vue#L916-L919`）

### 删除一条缴费记录（`flow_delete_payment`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/views/finance/payRecord/payRecord.vue#L212`）
- **前置条件**：先弹 $confirm「确定要删除此记录吗？删除不会回退会员已缴费至、有效期或证书。」（type: error），确认后才发包
  1. 条件：仅在确认框点击确定时 → del(row) 组装 `{shId: getShId(), membershipId: row.membershipId}` 并调用 POST /admin/memberShip/delete，按 res.errno 提示 success / warning(res.errmsg)。（`callId`: finance__PayRecord__c008__payRecordDel） → 结果：删除请求返回并提示结果；errno !== 0 时不改动分页与列表。 （`src/views/finance/payRecord/payRecord.vue#L936-L950`, `src/views/finance/payRecord/payRecord.vue#L942`）
  2. 条件：仅在 payRecordDel 返回 errno === 0 时 → 先用 `delUpdatePage({oldPage: this.page, data: this.recordList})` 计算新页码（当页仅剩 1 条且 oldPage > 1 时页码减 1），再调用 getRecordList() 刷新。 → 结果：列表与分页在删除后回到有数据的页，顶部已缴纳金额同步更新。 （`src/views/finance/payRecord/payRecord.vue#L944-L947`, `src/common/mixins/commonMixins.js#L67-L73`）

### 点击会员姓名/单位名称查看会员或分支机构抽屉（`flow_member_drawer`）
- **触发入口**：`会员主体列的会员姓名（个人）或单位名称（单位）` / `@click="memberDrawerOpen(row)"`（`src/views/finance/payRecord/payRecord.vue#L161-L166`）
- **前置条件**：个人行仅在 `v-if="row.memberType === 1"` 时渲染姓名为链接；单位行仅在 `v-if="row.memberType === 2"` 时渲染单位名称为链接
  1. 条件：仅在 row.memberId 存在时 → memberDrawerOpen(row)：`if (!row.memberId) return`，随后以 `{shId: this.$getShId(), memberId: row.memberId}` 请求 GET /admin/departUser/detailByMemberId，`res.errno !== 0` 时直接 return。（`callId`: finance__PayRecord__c003__departDetailByMemberId） → 结果：拿到该会员对应的分支机构详情 depart，用于决定打开哪个抽屉。 （`src/views/finance/payRecord/payRecord.vue#L537-L544`, `src/views/finance/payRecord/payRecord.vue#L539-L542`）
  2. 条件：仅在返回数据存在 depart.id 时 → 调用全局 drawerOpen({type:'toDepart', idObj:{departId: depart.id, row:{...depart, memberName, companyName, jobName, memberType, branchId}}})，commonMixins 在 $nextTick 中取 ref.departDrawer 执行 openDrawer，并 return。 → 结果：打开分支机构（部门）详情抽屉，同时携带该会员在会费记录中的姓名/单位/职务上下文。 （`src/views/finance/payRecord/payRecord.vue#L545-L560`, `src/common/mixins/commonMixins.js#L38-L58`）
  3. 条件：仅在返回数据没有 depart.id 时 → 退化调用 drawerOpen({type:'toMember', idObj:{memberId: row.memberId}})，由 ref.memberDrawer.openDrawer 打开会员抽屉。 → 结果：无分支机构归属的会员直接打开会员档案抽屉。 （`src/views/finance/payRecord/payRecord.vue#L562-L565`, `src/common/mixins/commonMixins.js#L38-L58`）

### 点击实缴会费查看会费缴纳订单详情（`flow_pay_order_detail`）
- **触发入口**：`实缴会费(元)列金额（可点样式 xhy-link）` / `@click="payDetail(scope.row)"`（`src/views/finance/payRecord/payRecord.vue#L169-L176`）
- **前置条件**：金额可点仅 `v-if="scope.row.payId"` 成立时渲染；无 payId 时渲染为普通文本
  1. 条件：无条件（入口已由 row.payId 控制，函数内仍做二次判空） → payDetail(row)：`if (!row.payId)` 时提示「该记录无关联订单，无法查看详情」并返回；否则调用 `this.$refs.orderDetail?.openDrawer({id: row.payId, title: '会费缴纳', totalFee: row.totalFee, orderType: 1, payType: row.payType})`。 → 结果：打开会费缴纳订单详情抽屉（组件内部含 4 个接口），展示该笔缴费对应的订单明细。 （`src/views/finance/payRecord/payRecord.vue#L568-L579`, `src/views/finance/payRecord/payRecord.vue#L313`, `src/views/finance/payRecord/payRecord.vue#L171-L173`）

### 手工添加一条缴费记录（`flow_add_payment`）
- **触发入口**：`添加缴纳` / `@click="add()"`（`src/views/finance/payRecord/payRecord.vue#L92`）
- **前置条件**：changeBranchId 为 null 时会被前端拦截（提示「请选择分支机构后再添加！」）
  1. 条件：无条件（changeBranchId === null 时提示并终止） → add()：`if (this.changeBranchId === null)` 时 $message.warning('请选择分支机构后再添加！') 并 return；否则清空 paymentMemberId、置 `paymentMemberSearchParams = {branchId: this.changeBranchId}`、`paymentRecordVisible = true`，通过 `v-if="paymentRecordVisible"` 挂载 payment-record-form。 → 结果：打开添加缴费表单，表单按当前分支机构范围检索会员（组件内部含 3 个接口）。 （`src/views/finance/payRecord/payRecord.vue#L952-L957`, `src/views/finance/payRecord/payRecord.vue#L303-L309`）
  2. 条件：仅在 payment-record-form 抛出 success 事件时 → handlePaymentRecordSuccess() 调用 getRecordList() 重新拉取 GET /admin/memberShip/list。 → 结果：新增的缴费记录即时出现在列表中，已缴纳金额统计同步刷新。 （`src/views/finance/payRecord/payRecord.vue#L308`, `src/views/finance/payRecord/payRecord.vue#L824-L826`）

### 从某一行「缴费至」列快捷添加缴费（`flow_add_payment_from_row`）
- **触发入口**：`添加缴费（el-icon-circle-plus-outline 图标，aria-label=添加缴费）` / `@click.stop="openPaymentRecord(row)"`（`src/views/finance/payRecord/payRecord.vue#L193-L201`）
- **前置条件**：外层 el-tooltip 仅在 `canAddPaymentRecord(row.payedTo)` 为真时渲染：payedTo 为空 → true；以 9999 开头（终身）→ false；否则须当前日期不早于 payedTo（`nowTime - paymentEndTime >= 0`）
  1. 条件：无条件（入口已由 canAddPaymentRecord 过滤，函数内再校验 memberId） → openPaymentRecord(row)：`if (!row.memberId) return`；否则置 `paymentMemberId = String(row.memberId)`、清空 paymentMemberSearchParams、`paymentRecordVisible = true` 打开 payment-record-form。 → 结果：打开的表单已预选该行会员，可直接为其续缴会费。 （`src/views/finance/payRecord/payRecord.vue#L817-L822`, `src/views/finance/payRecord/payRecord.vue#L809-L815`）

### 跳转会费缴纳统计页（`flow_go_stat`）
- **触发入口**：`统计` / `@click="goStat"`（`src/views/finance/payRecord/payRecord.vue#L75-L78`）
- **前置条件**：入口 div 仅 `v-if="!branchIdMixin"` 成立（未绑定分支机构）时渲染
  1. 条件：无条件 → goStat() 执行 `this.$router.push({path: '/stat/statMemberFee'})`。 → 结果：离开本页进入「会员会费统计」页 stat__statMemberFee。 （`src/views/finance/payRecord/payRecord.vue#L518-L522`）

### 跳转会费预警页（`flow_fee_warning`）
- **触发入口**：`会费预警` / `@click="sendNote"`（`src/views/finance/payRecord/payRecord.vue#L69-L73`）
  1. 条件：无条件 → sendNote() 执行 `this.$router.push({path: '/dashboard/expireRemind'})`。 → 结果：离开本页进入到期提醒页 constant__dashboard__expireRemind。 （`src/views/finance/payRecord/payRecord.vue#L603-L607`）

### 翻页与修改每页条数（`flow_pagination`）
- **触发入口**：`el-pagination（total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange"、@size-change="_search"`（`src/views/finance/payRecord/payRecord.vue#L218-L222`）
  1. 条件：无条件 → current-change 时 handleCurrentChange(page) 写入 page 后调用 getRecordList()；size-change 时走 _search()（page 重置为 1 再查询）。两者都重新请求 GET /admin/memberShip/list，limit 取 this.limit。 → 结果：列表按新页码/每页条数刷新；每条记录的 index 由前端按 `(page - 1) * limit + 数组下标 + 1` 重新计算后覆盖展示（回到第 1 页时从 1 重新编号）。 （`src/views/finance/payRecord/payRecord.vue#L218-L222`, `src/views/finance/payRecord/payRecord.vue#L828-L831`, `src/views/finance/payRecord/payRecord.vue#L725-L729`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__PayRecord__c001__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078a403b8fce0c37488d0581ee3acbe1df9017b69fbd41ebb97d09bc4` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |
| `finance__PayRecord__c002__memberJobList` | getJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/finance/payRecord/payRecord.vue#L533` |
| `finance__PayRecord__c003__departDetailByMemberId` | {{row.username}} | `GET /admin/departUser/detailByMemberId` | `1fb6eaad98e22aa15636a74ef214e877e7a2b501d508f3fcb4c5c4a4d44da1d4` | if (!row.memberId) return; | `src/views/finance/payRecord/payRecord.vue#L539-L542` |
| `finance__PayRecord__c004__exportExpiredListNew` | _exportNoPay | `GET /admin/memberShip/exportExpiredListNew` | `e4d1c59ffab5de1f5f52441151c26715c4f7ceba93648ed602cbc5ffb4908da8` | - | `src/views/finance/payRecord/payRecord.vue#L634` |
| `finance__PayRecord__c005__exportRecordList` | _exportRecordList | `GET /admin/memberShip/exportRecordList` | `50c1fd3c0d0b1bffcbb0b723631312ae1180f621c77975a1911ff5ba20680729` | if (!this.setDateParams(params)) { return; } | `src/views/finance/payRecord/payRecord.vue#L655` |
| `finance__PayRecord__c006__payNotify` | getRecordList | `GET /admin/memberShip/list` | `cd78e86aa83773a214aa877a581c4c4f7f38d2aec4c42239b28f14660cdcb83e` | if (!this.setDateParams(params)) { return; } | `src/views/finance/payRecord/payRecord.vue#L719` |
| `finance__PayRecord__c007__payUpdate` | 确 定 | `POST /admin/memberShip/update` | `0ed77d2aa83484f5ed71a3fc70e4552abecf6b9f174587e70f0a5ea94063a307` | - | `src/views/finance/payRecord/payRecord.vue#L914` |
| `finance__PayRecord__c008__payRecordDel` | 删除 | `POST /admin/memberShip/delete` | `56e6c444658656206c667f52a0a67c6e92d834a67d696c591ac593abf353dd20` | - | `src/views/finance/payRecord/payRecord.vue#L942` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__PayRecord__c001__getTagGroupList` | `data.list` | `list` | 是 | - | `src/common/mixins/requestDataMixins.js#L82` |
| `finance__PayRecord__c002__memberJobList` | `data.list` | `list` | 是 | - | `src/views/finance/payRecord/payRecord.vue#L535` |
| `finance__PayRecord__c003__departDetailByMemberId` | `data.id` | `id` | 是 | - | `src/views/finance/payRecord/payRecord.vue#L545` |
| `finance__PayRecord__c003__departDetailByMemberId` | `data.id` | `id` | 是 | - | `src/views/finance/payRecord/payRecord.vue#L549` |
| `finance__PayRecord__c006__payNotify` | `data.count` | `count` | 是 | - | `src/views/finance/payRecord/payRecord.vue#L722` |
| `finance__PayRecord__c006__payNotify` | `data.list` | `list` | 是 | - | `src/views/finance/payRecord/payRecord.vue#L724` |
| `finance__PayRecord__c006__payNotify` | `data.isMemFeeStatusCount` | `isMemFeeStatusCount` | 是 | - | `src/views/finance/payRecord/payRecord.vue#L732` |
| `finance__PayRecord__c006__payNotify` | `data.notMemFeeStatusCount` | `notMemFeeStatusCount` | 是 | - | `src/views/finance/payRecord/payRecord.vue#L733` |
| `finance__PayRecord__c006__payNotify` | `data.memberFeeSum` | `memberFeeSum` | 是 | - | `src/views/finance/payRecord/payRecord.vue#L734` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__components__util__paymentRecordForm`（`src/components/util/paymentRecordForm.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__orderDetail`（`src/components/xhyDrawer/orderDetail.vue`，确定性：`conditional`）
- **调用全局抽屉**：`toDepart` -> `comp__components__xhyDrawer__departDrawer`, `toMember` -> `comp__components__xhyDrawer__memberDrawer`
- **跨页跳转**：
  - `push` → `stat__statMemberFee`（参数：无，`src/views/finance/payRecord/payRecord.vue#L519-L521`）
  - `push` → `constant__dashboard__expireRemind`（参数：无，`src/views/finance/payRecord/payRecord.vue#L604-L606`）
  - `window_open` → `res.data`（参数：无，`src/views/finance/payRecord/payRecord.vue#L636`）
  - `window_open` → `res.data`（参数：无，`src/views/finance/payRecord/payRecord.vue#L657`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体使用 xhy-table（:loading=tableLoading、:data=recordList、:max-height=tableHeight、:span-method=arraySpanMethod），通过 #column 插槽提供全部 el-table-column，并承担终身/年度记录的列合并渲染与 doLayout 重排。（`src/views/finance/payRecord/payRecord.vue#L148-L216`, `src/views/finance/payRecord/payRecord.vue#L510-L516`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：仅在 `v-if="userPay"` 为真时挂载（tab 值为 'payImport'），由 morePage('payImport') 在 $nextTick 调用 clickImport() 唤起导入弹窗，成功回调 importSuccess 触发列表刷新；组件内部含 12 个接口。（`src/views/finance/payRecord/payRecord.vue#L302`, `src/views/finance/payRecord/payRecord.vue#L621-L626`）
- **[shared_component_open]** `comp__components__util__paymentRecordForm`：仅在 paymentRecordVisible 为真时挂载，由 add()（清空预选会员、按当前分支机构检索）与 openPaymentRecord(row)（预选该行会员）两种入口打开，success 事件触发 getRecordList 刷新；组件内部含 3 个接口。（`src/views/finance/payRecord/payRecord.vue#L303-L309`, `src/views/finance/payRecord/payRecord.vue#L824-L826`）
- **[shared_component_open]** `comp__components__xhyDrawer__orderDetail`：由 payDetail(row) 通过 this.$refs.orderDetail.openDrawer({id: row.payId, title:'会费缴纳', totalFee, orderType:1, payType}) 打开会费缴纳订单详情抽屉；组件内部含 4 个接口。（`src/views/finance/payRecord/payRecord.vue#L313`, `src/views/finance/payRecord/payRecord.vue#L568-L579`）
- **[shared_component_open]** `comp__components__xhyDrawer__departDrawer（drawerType=toDepart）`：memberDrawerOpen 在 departUser/detailByMemberId 返回 depart.id 时调用全局 drawerOpen({type:'toDepart'})，由 commonMixins 取 ref.departDrawer 执行 openDrawer 打开分支机构抽屉。（`src/views/finance/payRecord/payRecord.vue#L312`, `src/views/finance/payRecord/payRecord.vue#L546-L559`, `src/common/mixins/commonMixins.js#L38-L58`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer（drawerType=toMember）`：无分支机构归属时 memberDrawerOpen 退化调用全局 drawerOpen({type:'toMember', idObj:{memberId}})，由 ref.memberDrawer.openDrawer 打开会员抽屉。（`src/views/finance/payRecord/payRecord.vue#L311`, `src/views/finance/payRecord/payRecord.vue#L562-L565`, `src/common/mixins/commonMixins.js#L38-L58`）
- **[route_navigation]** `stat__statMemberFee（/stat/statMemberFee）`：「统计」按钮 goStat() 执行 this.$router.push({path:'/stat/statMemberFee'}) 跳转会费统计页；该入口仅在 !branchIdMixin 时渲染。（`src/views/finance/payRecord/payRecord.vue#L75-L78`, `src/views/finance/payRecord/payRecord.vue#L518-L522`）
- **[route_navigation]** `constant__dashboard__expireRemind（/dashboard/expireRemind）`：「会费预警」按钮 sendNote() 执行 this.$router.push({path:'/dashboard/expireRemind'}) 跳转到期提醒页。（`src/views/finance/payRecord/payRecord.vue#L69-L73`, `src/views/finance/payRecord/payRecord.vue#L603-L607`）
- **[file_export]** `GET /admin/memberShip/exportExpiredListNew + window.open(res.data)`：未缴费导出：接口返回 errno === 0 时把 res.data（后端生成的下载地址）用 window.open(res.data, '_blank') 在新窗口打开下载。（`src/views/finance/payRecord/payRecord.vue#L628-L641`）
- **[file_export]** `GET /admin/memberShip/exportRecordList + window.open(res.data)`：已缴费导出（按时间 timeDesc / 按职务 jobDesc）：setDateParams 校验通过后请求接口，errno === 0 时 window.open(res.data, '_blank') 新窗口下载。（`src/views/finance/payRecord/payRecord.vue#L642-L662`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.memberLabelOptions`：getMemberLabelListMixin 在 Vuex 未命中 memberLabelOptions 缓存时，把 /admin/tag/groupList 返回的 list 写入 REQUEST_DATA_Obj，实现跨页面复用。（`src/common/mixins/requestDataMixins.js#L71-L86`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：pageStateMixin 在 beforeDestroy 时把 needSetDataKeyMixin 列出的 page/limit/changeBranchId/startYear/endYear/username/memberType 写回 pageCommonState[当前 fullPath]，用于下次进入恢复筛选与分页。（`src/common/pageStateMixin.js#L22-L39`, `src/views/finance/payRecord/payRecord.vue#L479`）

- **边界/异常**：setDateParams 校验失败：dateType === 2 且只填了开始年份或结束年份之一 → 提示「请选择完整的年份范围」并 return false，getRecordList 与 _exportRecordList 都直接 return，不发送任何请求。（`src/views/finance/payRecord/payRecord.vue#L664-L687`）
- **边界/异常**：setDateParams 校验失败：Number(startYear) > Number(endYear) → 提示「结束年份不能早于开始年份」并 return false，列表/导出请求均被终止。（`src/views/finance/payRecord/payRecord.vue#L680-L683`）
- **边界/异常**：dateType === 1 但日期范围未选择（timePickArr 为空） → 解构得到 startTime='' 与 endTime='' 仍返回 true，请求照常发出，即空日期范围视为不加日期过滤。（`src/views/finance/payRecord/payRecord.vue#L665-L670`）
- **边界/异常**：/admin/memberShip/list 返回 res.errno !== 0 → 不进入赋值分支，count/recordList/memberFeeSum 保持不变（页面自身无错误提示分支），仅由 finally 复位 tableLoading；其中 errno 为 401/556 时全局响应拦截器会按 needLogoutErrno 调用 handleSessionExpiration（提示「登录过期，请重新登录！」并在 1 秒后跳 /login），不会稳定停留在本页。（`src/views/finance/payRecord/payRecord.vue#L719-L738`, `src/plugins/axios.js#L160-L175`, `src/plugins/axios.js#L78-L129`）
- **边界/异常**：请求层失败（网络异常，或本页 xhy-api 接口返回 HTTP 非 2xx，且不含 401/556） → 全局 axios 响应拦截器先 ELEMENT.Message 提示「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（src/plugins/axios.js#L177-L196）；本页 payNotify(...).then(...).finally 只复位 tableLoading、不处理 reject，payUpdate / payRecordDel / exportExpiredListNew / exportRecordList 的 .then 也都没有 catch，getJobList / memberDrawerOpen / getMemberLabelListRequest 是 async 且调用处未 await/catch，这些 rejection 均不会被页面捕获（控制台出现未处理的 Promise rejection，页面状态按各分支保持不变）。（`src/plugins/axios.js#L177-L196`, `src/views/finance/payRecord/payRecord.vue#L719-L738`, `src/views/finance/payRecord/payRecord.vue#L914-L920`, `src/views/finance/payRecord/payRecord.vue#L942-L948`, `src/views/finance/payRecord/payRecord.vue#L628-L641`, `src/views/finance/payRecord/payRecord.vue#L642-L662`, `src/views/finance/payRecord/payRecord.vue#L528-L536`, `src/views/finance/payRecord/payRecord.vue#L537-L544`, `src/views/finance/payRecord/payRecord.vue#L524-L526`）
- **边界/异常**：optUpdate 前端校验不通过（修改原因为空或超 50 字） → 提示「修改原因须为1～50字」并 return，不弹二次确认、不发请求。（`src/views/finance/payRecord/payRecord.vue#L873-L874`）
- **边界/异常**：optUpdate 中实缴会费格式非法或超过上限（不匹配 /^\d+(\.\d{1,2})?$/ 或 > 99999999.99） → 提示「实缴会费须为0～99999999.99，最多两位小数」并 return；金额为空时提示「请填写实缴会费」。（`src/views/finance/payRecord/payRecord.vue#L887-L896`）
- **边界/异常**：optUpdate 中缴费期间不合法（缺起始/缺续至/续至 <= 起始/续至年份 >= 9000） → 分别提示「请选择缴费起始日期」「请选择缴费续至日期」「缴费续至须晚于缴费起始」「缴费续至不能设为终身，请选择终身套餐」并 return，不发请求。（`src/views/finance/payRecord/payRecord.vue#L903-L912`）
- **边界/异常**：编辑保存或删除时用户在 $confirm 二次确认弹窗点击取消 → then 回调不被执行，/admin/memberShip/update 与 /admin/memberShip/delete 均不会发出，dom 状态保持不变；由于 $confirm 的 .then 未挂 catch，取消产生的 reject 成为未处理的 Promise rejection（仅控制台可见，页面无提示）。（`src/views/finance/payRecord/payRecord.vue#L913-L921`, `src/views/finance/payRecord/payRecord.vue#L937-L949`）
- **边界/异常**：点击会员姓名但该行 row.memberId 为空 → memberDrawerOpen 首行 `if (!row.memberId) return`，不发 /admin/departUser/detailByMemberId 也不打开任何抽屉。（`src/views/finance/payRecord/payRecord.vue#L538`）
- **边界/异常**：/admin/departUser/detailByMemberId 返回 res.errno !== 0 → 直接 return，既不打开分支机构抽屉也不退化打开会员抽屉，点击无任何反馈。（`src/views/finance/payRecord/payRecord.vue#L543`）
- **边界/异常**：点击实缴会费时 row.payId 为空（模板已渲染为不可点文本） → payDetail 内部仍提示「该记录无关联订单，无法查看详情」并 return，不打开 order-detail。（`src/views/finance/payRecord/payRecord.vue#L568-L571`, `src/views/finance/payRecord/payRecord.vue#L171-L174`）
- **边界/异常**：「添加缴纳」时 this.changeBranchId === null → 提示「请选择分支机构后再添加！」并 return，payment-record-form 不会挂载（注意 data 初始值为 '' 而非 null，因此仅在显式被置 null 的场景命中）。（`src/views/finance/payRecord/payRecord.vue#L952-L953`, `src/views/finance/payRecord/payRecord.vue#L404`）
- **边界/异常**：终身记录（payedTo 以 9999 开头）或缴费至仍未到期 → canAddPaymentRecord 返回 false，「缴费至」列的添加缴费图标不渲染，无法为未到期/终身记录快捷续缴。（`src/views/finance/payRecord/payRecord.vue#L809-L815`, `src/views/finance/payRecord/payRecord.vue#L193-L201`）
- **边界/异常**：缴费起始日期被修改后平移得到不合法续至（平移结果 <= 新起始） → 清空 user.endTime 并提示「缴费续至已清空，请重新选择」，保存时因期间不完整会被 optUpdate 再次拦截。（`src/views/finance/payRecord/payRecord.vue#L801-L805`）
- **边界/异常**：脚本中的 changeType 方法（L609-L612，重置 page 并调用 getRecordList） → 该方法在模板与脚本中均无任何调用点绑定，属未绑定死代码，运行期不可达，不构成用户可触发的交互入口。（`src/views/finance/payRecord/payRecord.vue#L609-L612`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面核心录入与详情能力委托给共享组件：member-import（12 个接口、refMethods=[clickImport]）、payment-record-form（3 个接口）、order-detail（4 个接口）、xhy-table（0 个接口），其内部表单校验、分页与二次确认逻辑未在本页入口切片展开，父页仅通过 @importSuccess / @success / ref.openDrawer 联动。（`src/views/finance/payRecord/payRecord.vue#L302-L313`）
- **[conditional_shared_component]**（`refId=None`）：departDrawer 与 memberDrawer 由全局 commonMixins 注入（不在本页 import 列表内），其内部 openDrawer 的加载、跳转与嵌套抽屉行为未展开；本页仅通过 drawerOpen({type:'toDepart'|'toMember', idObj}) 调用。（`src/common/mixins/commonMixins.js#L1-L86`, `src/views/finance/payRecord/payRecord.vue#L546-L565`）
- **[runtime_dependent]**（`refId=None`）：「会员主体」候选与是否出现「全部」由全局 $memberTypeOptions()、$isMixedMemberType() 运行期返回决定，取决于协会是否为混合会员类型；筛选区「分支机构」是否渲染亦取决于 localStorage 派生的 branchIdMixin / haveBranch 与 $independentBranch，均在运行期才能确定。（`src/views/finance/payRecord/payRecord.vue#L455-L462`, `src/views/finance/payRecord/payRecord.vue#L98-L105`, `src/common/mixin.js#L25-L26`）
