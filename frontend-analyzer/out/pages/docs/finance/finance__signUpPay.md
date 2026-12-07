# `/finance/signUpPay` — 财务管理 > 服务订单

- **`pageId`**：`finance__signUpPay` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/finance/signUpPay.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2604-L2611`

## 一、页面概览

「服务订单」页（/finance/signUpPay）位于「财务管理 -> 服务订单」，是协会全部缴费订单（会费、活动/培训/考试/展会报名、补考、活动现场收款等 orderType 枚举）的检索、开票与退款操作台。左侧菜单显隐由后端 res.path 动态重算，本路由不在白名单、进入须有登录态，但无 meta.adminPerm 级别限制，也不按后端菜单路径拦截 URL 直达。首屏 created 先解析 $route.query 的活动/看板筛选，再按 localStorage.autoInvoice 条件拉取电子发票服务商配置，随后同步发起订单列表与管理员列表请求；表格由共享组件 xhy-table 承载，单行开票、退款、发货、红冲、现场缴费等操作全部委托共享组件 sign-up-order-operate 执行。跨页提供「服务费用」「支付流水」「发票流水」「微信支付对账」四个财务子页跳转与当前搜索结果导出。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「财务管理 -> 服务订单」进入 /finance/signUpPay；活动列表页（chamberActivity）行内「报名订单」按钮（v-if="row.needSign || row.needRegistration"）会 push 本页并带 query {orderType: 3, subjectId: row.id, subjectName: row.title}，活动看板的「活动现场收款订单」按钮会 push 本页并带 query {orderType: 15, subjectId: activity.id, subjectName: activity.title}（applyRouteQueryFilters 解析 orderType、subjectId、subjectName、boardPayPreset）；已登录管理员亦可直接通过 URL 访问。
- **URL 参数**：orderType=订单类别，Number 化后写入 this.orderType（applyRouteQueryFilters）；subjectId=报名事项 ID，写入 this.subjectId 并清空 subjectType；subjectName=报名事项名称，写入 this.subjectName；boardPayPreset=活动看板预设筛选：success 置 payStatus=1、cancel 置 payStatus=-1、invoiced 置 payStatus=1 且 invoiceStatus=1、toInvoice 置 payStatus=1 且 invoiceStatus=0（后两者同时把 showAdvancedSearch 置为 true 展开高级搜索）；该键由本页代码解析，当前源码中未见其它页面向本路由传 boardPayPreset 的跳转（活动看板自身的支付/开票预设查询走 activityBoardPayOrderDialog 内部的 /admin/activity/board/payOrders 接口）；orderType 与 subjectId 同时存在时置 isFromActivityList=true，隐藏「服务费用/支付流水/发票流水/微信支付对账」四个跳转项以及「管理员」「分支机构」「选择日期」「支付选项」等筛选项（「会员搜索」框由 [1, 7].includes(orderType) 控制，不受 isFromActivityList 影响）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/signUpPay`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中静态声明（path: signUpPay，meta.title「服务订单」），未设 hidden、未配置 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内（staticHidden: false）
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端返回的 res.path 重算：菜单项未声明 meta.adminPerm 时 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，后端下发 /finance/signUpPay 时「财务管理 -> 服务订单」显示，未下发时隐藏（只影响左侧导航显隐）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/subFormList、/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe）内，进入前须具备登录态：白名单判断不命中后，permission.js 校验 getShId()、getAdminId()、getAuthorization()，任一缺失即 next({path:'/login'})
- 登录后由 loadChamberRoutes → addRouter 全量 addRoutes 注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（级别不足才 replace 到 /dashboard/home）；本路由未配置 meta.adminPerm，因此不会因管理员级别被拦截，也不会因后端菜单路径而无法直达

### 2.3 页内控件门控（`uiElementGuards`）
- 类别/事项自动补全输入框 :disabled="isSubjectSearchDisabled"，其中 isSubjectSearchDisabled = isFromActivityList || (orderType !== '' && SIGN_UP_TYPE_BY_ORDER_TYPE[orderType] === undefined)
- 「筛选」按钮的 active 样式与高级搜索面板 v-show="showAdvancedSearch" 联动；高级面板内各筛选项另有独立 v-if
- 「服务费用」「支付流水」「发票流水」「微信支付对账」四个下拉项与「管理员：」「选择日期：」区块均受 v-if="!isFromActivityList" 控制；「导出」始终显示
- 分支机构筛选项 v-if="!branchIdMixin && haveBranch && !isFromActivityList"
- 会员搜索框 v-if="[1, 7].includes(orderType)"，placeholder 按 orderType === 1 ? '搜索缴费会员' : '搜索入会会员' 切换
- 签到状态筛选 v-if="subjectId && canFilterCheckStatus"（canFilterCheckStatus：orderType 为空或属于 [3,5,6]，且 subjectType 为空或属于 [1,2,3]）
- 支付选项筛选 v-if="!isFromActivityList && subjectId"
- 批量操作区：template v-if="isAutoInvoiceOrderType" 内展示「批量开票」与（v-if="canBatchSyncInvoiceStatus" 的）「同步发票状态」，否则 v-else 展示「批量修改发票状态」；isAutoInvoiceOrderType = autoInvoice && ![1, 7].includes(orderType)；整块批量操作区位于 xhy-table 的 #batch 插槽，xhy-table 的 showBatch = selectedRows.length > 0，未勾选任何行时整块批量区（含三个批量按钮）不渲染
- 勾选列 selectable 限定为 row.totalFee !== 0 && row.payStatus === 1 && row.refundStatus !== 2
- 行内按钮：「现场缴费」v-if="scope.row.payStatus === -2 && scope.row.payType === 7"；「退款」v-if="scope.row.refundStatus === 2 || canCollectRefund(scope.row)" 且 v-perm="'signUpPay.refund'"；「拒绝退款」v-if="scope.row.refundStatus === 2" 且 v-perm="'signUpPay.refuseRefund'"
- 「开票」v-if="scope.row.totalFee !== 0 && scope.row.payStatus === 1 && [0, -1, -2, -3].includes(scope.row.invoiceStatus)"；「修改发票」为同样前两个条件且 scope.row.invoiceStatus === 1；「发货/已发货」v-if="scope.row.addressId"；「红冲」v-if="autoInvoice && ![1,7].includes(scope.row.orderType) && scope.row.invoiceStatus === 1"
- 开票通知图标渲染条件为 scope.row.invoiceDownloadUrl && scope.row.invoiceId 且 scope.row.id，图标颜色按 scope.row.notified 区分

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：12 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 12 条 xhy-api 后端接口契约（订单列表、导出、批量开票、批量改发票状态、同步发票状态、修改备注、电子发票配置与免密跳转地址、管理员列表、事项与票种下拉），均需经 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId，并附加 sign=md5(genSignStr(data)+timeStamp+secret) 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → 局部混入 pageStateMixin 的 created 先于组件 created 执行：以 this.$route.fullPath 为 key 读取 Vuex state.pageCommonState[currentRouteName]，对其中每个键值，若组件自身存在同名属性则用缓存值覆盖（空值用 ?? 回落到当前默认值）。；结果：若上次离开本页时缓存过筛选/分页字段（needSetDataKeyMixin 声明的 page、size、orderType、payStatus、invoiceStatus、subjectName、subjectId、subjectType、keyword、adminId、orderStatus、branchId、timePickArr、memberName、checkStatus、invoiceTo、invoiceKeyword、paySubjectName 共 18 个键），首屏先按缓存恢复这些值；后续组件 created 只在命中 $route.query 时覆盖 orderType/subjectId/subjectName（带 subjectId 时把 subjectType 清空）/payStatus/invoiceStatus，并总会用 branchIdMixin 覆盖 branchId、在签到控件不可见时清空 checkStatus，其余恢复值（page/size 等）保留，直接用于首屏 requestList。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/finance/signUpPay.vue#L684-L685`）
2. **[created]** 条件：无条件 → 声明 needSetDataKeyMixin 缓存键清单（含 subjectType 与 subjectId 一起恢复，刻意不含 feeId：票种选项按事项实时拉取、不随状态恢复，避免恢复后下拉只剩一串 id、列表却被这个看不见的条件筛窄），随后调用 applyRouteQueryFilters() 读取 this.$route.query 的 orderType、subjectId、subjectName、boardPayPreset：orderType 与 subjectId 同时存在时置 isFromActivityList=true，按预设写入 payStatus / invoiceStatus 并可能展开高级搜索；最后若 canFilterCheckStatus 为 false 则清空残留 checkStatus。；结果：页面首屏的类目/事项/支付/开票筛选条件被活动列表或活动看板带来的 query 预设，界面隐藏项不会以不可见条件筛空列表。 （证据：`src/views/finance/signUpPay.vue#L681-L694`, `src/views/finance/signUpPay.vue#L726-L762`）
3. **[created]** 条件：仅在 localStorage.autoInvoice === 'true' 时（否则 getEleInvoiceInfo 首行 if (!this.autoInvoice) return; 直接返回，不发请求） → 先由 localStorage.autoInvoice 还原 this.autoInvoice，再调用 getEleInvoiceInfo()，以 {shId: this.$getShId()} 请求 /admin/eleInvoice/eleInvoiceInfo，errno === 0 时把 res.data.thirdType 写入 this.eleInvoiceThirdType。（覆盖 `callId`: finance__signUpPay__c001__getCommonData）；结果：确定电子发票服务商（1-票税通、2-航天诺诺），驱动 isAutoInvoiceOrderType / canBatchAutoInvoice / canBatchSyncInvoiceStatus 三个计算属性与批量开票区、红冲按钮的显隐。 （证据：`src/views/finance/signUpPay.vue#L696-L698`, `src/views/finance/signUpPay.vue#L819-L831`）
4. **[created]** 条件：仅当上一步 /admin/eleInvoice/eleInvoiceInfo 返回 errno === 0 且 Number(this.eleInvoiceThirdType) === 1（票税通）时，在 getEleInvoiceInfo 内调用（未 await，属并发发起） → 调用 fetchNoPasswordRedirectUrl()（此处未 await，getEleInvoiceInfo 不会等待其完成），以 {shId: this.$getShId()} 请求 /admin/eleInvoice/getRedirectUrl，errno === 0 时把 res.data 写入 this.noPasswordRedirectUrl（票税通免密登录地址）。（覆盖 `callId`: finance__signUpPay__c002__noPasswordRedirect）；结果：预先取得票税通免密登录地址，供批量开票遇到 errno === 346（票税通未登录）时由 redirectPst 直接 window.open 使用。 （证据：`src/views/finance/signUpPay.vue#L825-L840`）
5. **[created]** 条件：无条件 → 调用 getBranchList() 以 branchListMixin 组装分支机构下拉（首项 {branchId:'', branchName:'全部'}、次项 {branchId:0, branchName: chamberDisplayName}，再过滤 branchType !== 3 的分会），并把 this.branchId 置为 this.branchIdMixin || ''。；结果：分支机构筛选下拉就绪；存在分会身份时默认携带 branchIdMixin 作为列表的 branchId 条件。 （证据：`src/views/finance/signUpPay.vue#L699-L700`, `src/views/finance/signUpPay.vue#L1006-L1018`, `src/common/mixin.js#L25-L26`）
6. **[created]** 条件：无条件（与第 3、7 步同步发起，源码无 await 阻塞，各请求异步并发完成） → 调用 requestList()：以 shId、page、size 加 orderType、payStatus、invoiceStatus、subjectId、keyword、adminId、orderStatus、feeId、payType、outTradeNo、checkStatus、invoiceTo、invoiceKeyword、paySubjectName（均用 `||` / `?? null` 归一为空值），branchId !== '' 时附带 branchId、sortBy 非空时附带 sortBy/sortType、setDateParams 注入 startTime/endTime、[1, 7].includes(orderType) 时附带 memberName，向 /admin/pay_notify/orderList 按 this.page/this.size 取当前页数据（首次进入为第 1 页 10 条；若命中 pageStateMixin 从 Vuex 恢复的 page/size，则按恢复的页码与每页条数请求）。（覆盖 `callId`: finance__signUpPay__c007__orderList）；结果：写入 this.list、this.total、this.payCount、this.totalFee、this.refundFee 并把 tableLoading 置 false；订单数/实付金额/退款金额三个统计卡片与表格首次渲染完成。 （证据：`src/views/finance/signUpPay.vue#L701`, `src/views/finance/signUpPay.vue#L1060-L1113`）
7. **[created]** 条件：无条件（与第 3、6 步同步发起，源码无 await 阻塞，异步并发完成） → 调用 getAdminList()，以 {shId: this.$getShId()} 请求 /admin/chamber_admin/adminList，取 res.data 后按 item.isAdmin * 1 < 3 过滤，写入 this.allocateAdminList。（覆盖 `callId`: finance__signUpPay__c008__getUserAdminList）；结果：「管理员：」下拉获得可分配的、级别小于 3 的管理员选项（该筛选项本身受 !isFromActivityList 控制才显示）。 （证据：`src/views/finance/signUpPay.vue#L702`, `src/views/finance/signUpPay.vue#L1145-L1152`）
8. **[created]** 条件：无条件 → 把 this.shId 置为 this.$getShId()（data 中 shId 初值为空字符串，仅用于本地状态，各请求仍自行以 $getShId() 取协会 ID）。；结果：组件内部持有当前协会 ID 副本，created 初始化流程结束。 （证据：`src/views/finance/signUpPay.vue#L704`）
9. **[mounted]** 条件：无条件 → 绑定 window.onresize = () => this.changeTableHeight()，并立即调用一次 changeTableHeight()：按 document.documentElement.clientHeight - 320 计算 tableHeight，在 $nextTick 中调用 this.$refs.Table?.doLayout()。；结果：表格高度贴合视口，窗口尺寸变化时自动重算并触发 xhy-table 的 doLayout 重新布局。 （证据：`src/views/finance/signUpPay.vue#L716-L719`, `src/views/finance/signUpPay.vue#L811-L818`）

## 四、用户核心交互流

### 展开/收起高级筛选面板（`flow_toggle_advanced_search`）
- **触发入口**：`筛选` / `@click="toggleAdvancedSearch"`（`src/views/finance/signUpPay.vue#L51-L54`）
  1. 条件：无条件 → 把 this.showAdvancedSearch 取反，控制高级搜索面板 v-show="showAdvancedSearch"，按钮同时切换 active 样式。 → 结果：面板展开后可见支付方式、发票状态、管理员、分支机构、选择日期、订单号、发票类型、发票信息、被支付对象、会员、签到状态、支付选项等筛选项（各项另有独立 v-if 约束）。 （`src/views/finance/signUpPay.vue#L51-L54`, `src/views/finance/signUpPay.vue#L76`, `src/views/finance/signUpPay.vue#L764-L767`）

### 按筛选条件重查订单列表（`flow_query_by_filters`）
- **触发入口**：`支付状态 / 支付方式 / 发票状态 / 管理员 / 分支机构 / 选择日期 / 订单号 / 发票类型 / 发票信息 / 被支付对象 / 会员 / 签到状态 / 支付选项 等筛选项` / `@change="_search"、@input="_inputSearch"（800ms 防抖）、@change="handleChangeBranch"`（`src/views/finance/signUpPay.vue#L43-L47`, `src/views/finance/signUpPay.vue#L110-L115`, `src/views/finance/signUpPay.vue#L1139-L1143`）
- **前置条件**：高级搜索内的筛选项须先点击「筛选」展开面板（v-show="showAdvancedSearch"）；管理员、选择日期等项还须满足 v-if="!isFromActivityList"；签到状态须 subjectId && canFilterCheckStatus；支付选项须 !isFromActivityList && subjectId；分支机构须 !branchIdMixin && haveBranch && !isFromActivityList；会员搜索框须 [1, 7].includes(orderType)（与 isFromActivityList 无关）
  1. 条件：仅在类别下拉变更时（_search('orderType')） → 先清空 subjectId、subjectName、subjectType、checkStatus、feeId 与 signUpFeeListOption，避免事项级条件残留；再 page = 1 并调用 requestList()。（`callId`: finance__signUpPay__c007__orderList） → 结果：换类别后事项与事项级筛选条件一并失效，列表按新类别从第 1 页重查。 （`src/views/finance/signUpPay.vue#L25-L29`, `src/views/finance/signUpPay.vue#L1123-L1137`）
  2. 条件：无条件（其余筛选项统一走 _search / _inputSearch） → page 置 1 后调用 requestList()；文本类筛选项（支付人关键字、订单号、发票信息、被支付对象、会员）先经 800ms debounce 再重查。（`callId`: finance__signUpPay__c007__orderList） → 结果：列表、total、payCount、totalFee、refundFee 与表格 loading 状态按新条件整体刷新；若返回空列表且 page !== 1 会自动回退一页重查。 （`src/views/finance/signUpPay.vue#L1123-L1143`, `src/views/finance/signUpPay.vue#L1060-L1113`）
  3. 条件：仅在分支机构下拉变更时（@change="handleChangeBranch"） → 写入 this.branchId = val，page 置 1 并调用 requestList()。（`callId`: finance__signUpPay__c007__orderList） → 结果：列表按所选分会过滤（branchId !== '' 时 requestList 才附带 branchId 参数）。 （`src/views/finance/signUpPay.vue#L108-L115`, `src/views/finance/signUpPay.vue#L1019-L1023`, `src/views/finance/signUpPay.vue#L1080`）

### 重置全部筛选条件（`flow_reset_search`）
- **触发入口**：`重置` / `@click="resetSearch"`（`src/views/finance/signUpPay.vue#L59`）
  1. 条件：无条件（isFromActivityList 为真时保留 orderType、subjectId、subjectName 三个活动上下文） → 清空 orderType/subjectId/subjectType/subjectName（活动入口除外）、outTradeNo、payType、payStatus、invoiceStatus、adminId、branchId、invoiceTo、invoiceKeyword、timePickArr、keyword、memberName、paySubjectName、checkStatus、feeId，page 置 1 后调用 requestList()。（`callId`: finance__signUpPay__c007__orderList） → 结果：筛选区回到默认值，列表重新拉取全量数据；从活动列表进入时仍锁定原活动/类别。 （`src/views/finance/signUpPay.vue#L769-L794`）

### 类别/事项自动补全、选中事项并联动支付选项（`flow_subject_autocomplete`）
- **触发入口**：`类别/事项 自动补全（输入名称 / 选中事项 / 点击清空）` / `:fetch-suggestions="searchSubjectName"、@select="selectSubject"、@clear="clearSelectSubject"`（`src/views/finance/signUpPay.vue#L23-L30`）
- **前置条件**：输入框未被禁用：isSubjectSearchDisabled 为 false，即非活动列表入口且 orderType 为空或属于 SIGN_UP_TYPE_BY_ORDER_TYPE 的 3/5/6/9/11/13
  1. 条件：仅在 this.orderType === '' 或 SIGN_UP_TYPE_BY_ORDER_TYPE[orderType] !== undefined 时（否则 getLastSignInfos 直接 return []） → 输入触发 fetch-suggestions → searchSubjectName(title, cb) → getLastSignInfos(title)，以 {shId, type: SIGN_UP_TYPE_BY_ORDER_TYPE[orderType] ?? null, title: title || null, branId: this.branchId || 0} 请求 /admin/signUp/lastSignInfos。（`callId`: finance__signUpPay__c010__lastSignInfos） → 结果：候选项映射为 {value: item.title} 并在首位插入「全部事项」（id 0）后回调给自动补全下拉。 （`src/views/finance/signUpPay.vue#L1248-L1269`）
  2. 条件：仅在用户选中某个事项时（@select="selectSubject"） → subjectId = item.subjectId、subjectType = item.type；若事项类型非空且不在 [1,2,3] 内清空 checkStatus；清空 feeId 后调用 _search() 重查列表，再调用 getFeeListOption(item.id) 以 {shId, suId: id} 请求 /admin/signUp/feeList。（`callId`: finance__signUpPay__c007__orderList, finance__signUpPay__c011__signUpFeeList） → 结果：列表按所选事项重查；「支付选项」下拉刷新为该事项的票种，errno !== 0 时 warning res.errmsg。 （`src/views/finance/signUpPay.vue#L1271-L1287`, `src/views/finance/signUpPay.vue#L1297-L1305`）
  3. 条件：仅在点击清空时（@clear="clearSelectSubject"） → 失焦当前元素并清空 subjectId、subjectType、feeId、checkStatus，然后调用 _search()。（`callId`: finance__signUpPay__c007__orderList） → 结果：恢复不限定事项的列表；隐藏的签到状态与支付选项条件一并清理。 （`src/views/finance/signUpPay.vue#L1288-L1296`）

### 「更多功能」下拉：导出与四个财务子页跳转（`flow_more_commands`）
- **触发入口**：`更多功能（导出 / 服务费用 / 支付流水 / 发票流水 / 微信支付对账）` / `@command="handleMoreCommand"`（`src/views/finance/signUpPay.vue#L61-L72`）
- **前置条件**：「服务费用」「支付流水」「发票流水」「微信支付对账」四项均受 v-if="!isFromActivityList" 控制，仅非活动列表入口可见；「导出」始终可见
  1. 条件：仅在 command === 'export' 时 → exportSignUpPay()：先校验 this.columnReady（否则 warning「列配置加载中」）与 displayColumnProps 非空（否则 warning「请至少勾选一列」），$confirm 二次确认后带当前全部筛选参数（含 branchId、sortBy/sortType、startTime/endTime、memberName）调用 /admin/pay_notify/exportOrderList；期间显示全屏 loading「正在导出订单，请稍候…」。（`callId`: finance__signUpPay__c009__exportOrderList） → 结果：errno === 0 且 res.data 有值时把 window.location.href 指向后端返回的文件地址触发下载；finally 关闭 loading，其他 errno 只 warning res.errmsg。 （`src/views/finance/signUpPay.vue#L796-L809`, `src/views/finance/signUpPay.vue#L1188-L1246`）
  2. 条件：仅在 command === 'fee' 时 → goFeeList()：this.$router.push({path: '/finance/orderService'}) 跳转服务费用页。 → 结果：离开服务订单页进入「服务费用」列表。 （`src/views/finance/signUpPay.vue#L1171-L1176`）
  3. 条件：仅在 command === 'flow' 时 → goWxPayRecord()：this.$router.push({path: '/finance/wxRecord'}) 跳转支付流水页。 → 结果：进入「支付流水」页查看微信/在线支付流水。 （`src/views/finance/signUpPay.vue#L1153-L1158`）
  4. 条件：仅在 command === 'wxReconcile' 时 → goWxPayReconcile()：this.$router.push({path: '/finance/wxPayReconcileList'}) 跳转微信支付对账页。 → 结果：进入微信支付对账列表。 （`src/views/finance/signUpPay.vue#L1159-L1164`）
  5. 条件：仅在 command === 'invoiceFlow' 时 → goInvoiceOperateLog()：this.$router.push({path: '/finance/invoiceOperateLog'}) 跳转发票流水页。 → 结果：进入「发票流水」页核对开票/红冲操作记录。 （`src/views/finance/signUpPay.vue#L1165-L1170`）

### 批量把所选订单的发票状态改为已开票（`flow_batch_change_invoice_status`）
- **触发入口**：`批量修改发票状态` / `@click="batchChangeStatus"`（`src/views/finance/signUpPay.vue#L201`）
- **前置条件**：该按钮位于 template 的 v-else 分支，仅在 !isAutoInvoiceOrderType 时渲染；整块批量操作区位于 xhy-table 的 #batch 插槽，还须先在表格勾选至少一行（xhy-table 的 showBatch = selectedRows.length > 0）才会出现；方法内 `if (!this.multipleSelection.length)` 的 warning「请先选择需要批量已开票的记录！」是防御性死分支：未勾选时批量区不渲染、按钮不可见，正常操作不会触发
  1. 条件：仅在已勾选记录时 → 过滤掉 Number(item.invoiceStatus) === 2（开票中）的行，若过滤后为空则 warning「所选订单均在开票中，请稍后刷新或先同步发票状态！」并中止，否则把剩余行 id 拼成 notifyIds。 → 结果：得到可安全批量置为已开票的订单 id 串。 （`src/views/finance/signUpPay.vue#L864-L870`）
  2. 条件：仅在用户于 $confirm「确定要批量改变开票状态为已开票吗？请注意：状态修改后无法再次修改！」中点击确定时 → 以 {shId: this.$getShId(), notifyIds} POST /admin/pay_notify/batchInvoice。（`callId`: finance__signUpPay__c003__batchInvoice） → 结果：按 res.errno === 0 ? success : warning 提示 res.errmsg，errno === 0 时再调用 requestList() 刷新列表。 （`src/views/finance/signUpPay.vue#L871-L878`）

### 批量开票（含开票设备选择与票税通登录引导）（`flow_batch_auto_invoice`）
- **触发入口**：`批量开票` / `@click="batchAutoInvoiceClick"`（`src/views/finance/signUpPay.vue#L198`）
- **前置条件**：按钮位于 template v-if="isAutoInvoiceOrderType" 内；方法内再校验 canBatchAutoInvoice（autoInvoice && ![1,7].includes(orderType) && [1,2].includes(Number(eleInvoiceThirdType))），不满足时 warning「当前开票配置不支持批量开票！」；按钮同样位于 xhy-table 的 #batch 插槽，未勾选任何行时不可见；方法内空勾选 warning「请先选择需要批量自动开票的记录！」是防御性死分支：未勾选时批量区不渲染，按钮不可见
  1. 条件：仅在已勾选记录时 → 过滤掉 Number(item.invoiceStatus) 为 1（已开票）或 2（开票中）的行，若为空则 warning「所选订单均已开票或正在开票中，无需批量开票！」，否则拼出 notifyIds。 → 结果：得到真正需要开票的订单 id 串。 （`src/views/finance/signUpPay.vue#L883-L890`）
  2. 条件：仅在 Number(this.eleInvoiceThirdType) === 1（票税通）时 → ensureBatchJAppid()：以 {shId} 请求 /admin/eleInvoice/getAppIdList；errno !== 0 则 warning 并返回 null；设备不超过 1 台时直接取 list[0]?.jappId || ''；多台时把列表写入 jAppidOption、以 xhyStorage.get('jAppid') 命中项为默认选中，打开「选择开票设备」对话框并返回一个由确认/取消 resolve 的 Promise。（`callId`: finance__signUpPay__c005__getAppIdList） → 结果：得到本次批量开票使用的开票设备 appId；取消（返回 null）时批量开票流程在下一步直接中止。 （`src/views/finance/signUpPay.vue#L891-L895`, `src/views/finance/signUpPay.vue#L924-L948`, `src/views/finance/signUpPay.vue#L418-L432`）
  3. 条件：仅在「选择开票设备」弹窗中点击「确 定」（confirmBatchJAppid）且 batchJAppid 非空时 → 把所选设备 xhyStorage.set('jAppid', this.batchJAppid) 持久化，关闭弹窗并 resolve(this.batchJAppid)。 → 结果：设备选择被记住，作为下次多设备弹窗的默认选中项，同时回传给批量开票流程。 （`src/views/finance/signUpPay.vue#L949-L957`）
  4. 条件：仅在用户点击「取 消」或关闭「选择开票设备」弹窗时（onBatchJAppidCancel） → 关闭弹窗并以 resolve(null) 结束等待，batchAutoInvoiceClick 中 appid === null 时直接 return。 → 结果：批量开票中止，不发起任何写请求。 （`src/views/finance/signUpPay.vue#L958-L964`, `src/views/finance/signUpPay.vue#L892-L894`）
  5. 条件：仅在用户于 $confirm「确定要批量开票吗？确定后后台将自动开票（此过程无法实时更新开票状态，请稍后手动刷新）」中点击确定时 → 组装 {shId, notifyIds}，并在 Number(eleInvoiceThirdType) === 1 && this.batchJAppid 时附加 appId；显示全屏 loading「正在提交批量开票…」后 POST /admin/pay_notify/batchAutoInvoice。（`callId`: finance__signUpPay__c004__batchAutoInvoice） → 结果：errno === 0 时提示「操作成功，请稍后手动刷新查看结果」并 requestList()；errno === 346 转下一步票税通引导；其他 errno 只 warning res.errmsg；finally 关闭 loading。 （`src/views/finance/signUpPay.vue#L896-L922`）
  6. 条件：仅在 batchAutoInvoice 返回 errno === 346（票税通未登录）时 → showPstRedirectTip(res.errmsg)：若 this.noPasswordRedirectUrl 仍为空则先调 fetchNoPasswordRedirectUrl() 复用 /admin/eleInvoice/getRedirectUrl 取地址，再 $confirm「前往票税通 / 关闭」，确认后 redirectPst() 用 window.open 打开该免密登录地址。 → 结果：新窗口打开票税通免密登录；若地址为空则 warning「暂无法跳转票税通，请稍后重试」，批量开票流程结束。 （`src/views/finance/signUpPay.vue#L848-L862`, `src/views/finance/signUpPay.vue#L913-L915`）

### 从第三方同步所选订单的发票状态（`flow_batch_sync_invoice_status`）
- **触发入口**：`同步发票状态` / `@click="batchSyncInvoiceStatusClick"`（`src/views/finance/signUpPay.vue#L199`）
- **前置条件**：按钮额外受 v-if="canBatchSyncInvoiceStatus" 控制：isAutoInvoiceOrderType && [1, 2].includes(Number(eleInvoiceThirdType)) && Number(eleInvoiceThirdType) === 1；方法内再校验一次，不满足时 warning「当前开票服务商不支持同步发票状态！」；按钮同样位于 xhy-table 的 #batch 插槽，未勾选任何行时不可见；方法内空勾选 warning「请先选择需要同步发票状态的记录！」是防御性死分支：未勾选时批量区不渲染，按钮不可见
  1. 条件：仅在用户于 $confirm「确定从第三方同步所选订单的开票状态吗？」中点击确定时 → 以 {shId: this.$getShId(), notifyIds} POST /admin/pay_notify/invoice/syncInvoiceData，期间显示全屏 loading「正在同步发票状态…」。（`callId`: finance__signUpPay__c006__batchSyncInvoiceData） → 结果：errno !== 0 时 warning（res.errmsg 或「同步失败」）；否则用 data.successCount / failCount / failMessages 拼出「同步完成：x 条成功，y 条失败。」并 $alert 失败明细，随后 requestList() 刷新；finally 关闭 loading。 （`src/views/finance/signUpPay.vue#L965-L1001`）

### 编辑订单备注（`flow_edit_order_note`）
- **触发入口**：`订单备注 列的备注气泡（点击正文或编辑图标）` / `el-popover @after-enter="note = scope.row.note"、@hide="saveNote(scope)"`（`src/views/finance/signUpPay.vue#L299-L323`）
- **前置条件**：备注输入框 maxlength=20、show-word-limit、v-model.trim，行内展示当前 scope.row.note
  1. 条件：无条件（气泡弹出动画结束触发） → 把当前行 note 写入 this.note 作为编辑初值。 → 结果：输入框回显原备注内容，用户可就地编辑。 （`src/views/finance/signUpPay.vue#L301-L311`）
  2. 条件：仅在气泡关闭（@hide）且 row.id 存在、this.note !== row.note 时（row.id 为空或备注未改动时直接清空 this.note 返回，不发请求） → 以 {id: row.id, note: this.note, shId} POST /admin/pay_notify/updateNote。（`callId`: finance__signUpPay__c012__updateNote） → 结果：errno === 0 时把 row.note 更新为新值、以 list.splice(index, 1, row) 做局部更新并提示「备注已修改」；否则 warning res.errmsg。 （`src/views/finance/signUpPay.vue#L1319-L1339`）

### 表格行内操作（现场缴费/退款/拒绝退款/开票/修改发票/发货/红冲/支付选项详情/开票通知）（`flow_row_operations`）
- **触发入口**：`操作列各按钮与「支付选项」列金额链接、开票状态列的消息图标` / `@click="clickLivePay(scope.row)" / refund / refundReject / getInvoiceDetail / sendClick / redPunch / payDetail(row) / dialogShow(scope.row)`（`src/views/finance/signUpPay.vue#L387-L403`, `src/views/finance/signUpPay.vue#L258-L267`, `src/views/finance/signUpPay.vue#L336-L339`）
- **前置条件**：各按钮均有独立显隐条件，例如「退款」需 scope.row.refundStatus === 2 || canCollectRefund(scope.row)（现场收款 orderType === 15 且 payStatus === 1 且 refundStatus 不在 [3,5]）并具备 signUpPay.refund 权限；「开票」仅 scope.row.totalFee !== 0 && scope.row.payStatus === 1 && [0, -1, -2, -3].includes(scope.row.invoiceStatus)；「红冲」还需 autoInvoice && ![1,7].includes(scope.row.orderType)
  1. 条件：无条件 → 所有行内操作统一通过 this.$refs.orderOperate?.方法(row) 委托共享组件 sign-up-order-operate 执行（dialogShow 开票通知、clickLivePay 现场缴费、sendClick 发货、refund、refundReject、redPunch、getInvoiceDetail 开票/修改发票、payDetail 支付选项明细）。 → 结果：具体弹窗、二次确认与后端调用在共享组件内部完成（该组件内含 adminPayLive、getShipAddress、updateExpressNo、refundApply、refundReject、redPunch、invoiceNotify，以及 invoiceDetail/getDetailByPayId、saveInvoiceRecord/updateInvoiceRecord、markNotRequire、getAppIdList、getFormConfig 等 12 个调用点，读查询与写操作都有），本页只负责入口与权限/状态判定。 （`src/views/finance/signUpPay.vue#L416`, `src/views/finance/signUpPay.vue#L1025-L1058`）
  2. 条件：仅在子组件抛出 refresh 事件时（@refresh="requestList"） → 重新调用 requestList() 拉取当前页订单。（`callId`: finance__signUpPay__c007__orderList） → 结果：开票、退款、发货等操作的结果回写到列表与统计卡片。 （`src/views/finance/signUpPay.vue#L416`）

### 自定义表格列显隐/顺序（`flow_column_config`）
- **触发入口**：`「操作」列头右侧的列配置图标` / `@updateTableColumns="updateTableColumns"`（`src/views/finance/signUpPay.vue#L378-L383`）
- **前置条件**：custom-table-column 以 hide-only、:list-type="18"、:sub-type="0" 挂载，仅提供隐藏/显示与排序后的列集合
  1. 条件：无条件 → 接收列配置数组后先清空 this.columnList，在 $nextTick 中重新赋值（强制 el-table 列组件重建），再调用 this.$refs.Table.updateTableLayout()；列配置的持久化由 custom-table-column 内部（src/api/activity.js#updateListColumns）完成。 → 结果：表格列即时按新配置重建并重算布局；因 columnReady 变为 true，后续「导出」才被允许。 （`src/views/finance/signUpPay.vue#L378-L383`, `src/views/finance/signUpPay.vue#L1177-L1187`）

### 表格排序与分页（`flow_sort_and_page`）
- **触发入口**：`表头排序（序号/支付时间/类别/事项名称/支付人/支付选项/支付方式/支付结果）与底部分页` / `@sort-change="sortChange"、@current-change="requestList"、@size-change="_search"`（`src/views/finance/signUpPay.vue#L193-L194`, `src/views/finance/signUpPay.vue#L410-L414`）
  1. 条件：仅在 order 非空且 prop === 'companyName' 时启用服务端排序，否则清空排序条件 → sortBy = 'companyName'、sortType = order === 'ascending' ? 'asc' : 'desc'（其余情况 sortBy/sortType 置空）后调用 _search()。（`callId`: finance__signUpPay__c007__orderList） → 结果：requestList 中 sortBy 非空时携带 sortBy/sortType，列表按支付人单位名称服务端排序后重查。 （`src/views/finance/signUpPay.vue#L1307-L1317`, `src/views/finance/signUpPay.vue#L1081-L1084`）
  2. 条件：无条件 → 翻页触发 @current-change 直接调用 requestList()；每页条数变更触发 @size-change 走 _search()（page 置 1 后重查）。（`callId`: finance__signUpPay__c007__orderList） → 结果：page/size 进入请求参数，列表与统计随页码刷新。 （`src/views/finance/signUpPay.vue#L410-L414`, `src/views/finance/signUpPay.vue#L1060-L1113`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__signUpPay__c001__getCommonData` | getEleInvoiceInfo | `GET /admin/eleInvoice/eleInvoiceInfo` | `b08fbe5d0ae8befdfe9127bcf26952634e51b5aa89e159481aba7b8e3b828088` | if (!this.autoInvoice) return; | `src/views/finance/signUpPay.vue#L822` |
| `finance__signUpPay__c002__noPasswordRedirect` | fetchNoPasswordRedirectUrl | `GET /admin/eleInvoice/getRedirectUrl` | `8a2c8937998340901ddb0775f25690ac3a0d95fd2403e4c49add87cee50464ab` | - | `src/views/finance/signUpPay.vue#L834` |
| `finance__signUpPay__c003__batchInvoice` | 批量修改发票状态 | `POST /admin/pay_notify/batchInvoice` | `018759d09402adc7cba5d3766b3cc86a5e3830957dfc8b14237a8653f8cdc1d9` | if (!targets.length) return this.$message.warning('所选订单均在开票中，请稍后刷新或先同步发票状态！') | `src/views/finance/signUpPay.vue#L873-L876` |
| `finance__signUpPay__c004__batchAutoInvoice` | 批量开票 | `POST /admin/pay_notify/batchAutoInvoice` | `e79f201a1ed8024223ca8c2fbff6baf686ac30e9176494c6d4cd59571774b297` | - | `src/views/finance/signUpPay.vue#L912` |
| `finance__signUpPay__c005__getAppIdList` | ensureBatchJAppid | `GET /admin/eleInvoice/getAppIdList` | `86c7f3532d7b4d769cf48a9b9a4ab61e10c3be434fe7e3c34a6d890afd631382` | - | `src/views/finance/signUpPay.vue#L927` |
| `finance__signUpPay__c006__batchSyncInvoiceData` | 同步发票状态 | `POST /admin/pay_notify/invoice/syncInvoiceData` | `a796ae5fb7bcb486e5d577862ee3680cd07846a027d8d03b6f9a779a95cfe291` | if (!this.multipleSelection.length) return this.$message.warning('请先选择需要同步发票状态的记录！') | `src/views/finance/signUpPay.vue#L978-L981` |
| `finance__signUpPay__c007__orderList` | requestList | `POST /admin/pay_notify/orderList` | `5b3117f1230b5380b415a64981bcab938f2541cc88dce0ef3c9601f445428a90` | - | `src/views/finance/signUpPay.vue#L1090` |
| `finance__signUpPay__c008__getUserAdminList` | getAdminList | `GET /admin/chamber_admin/adminList` | `d09b491399c73a760aa2880867b48e8d03d41c85fff3c914d6cab92c46d61963` | - | `src/views/finance/signUpPay.vue#L1147` |
| `finance__signUpPay__c009__exportOrderList` | exportSignUpPay | `POST /admin/pay_notify/exportOrderList` | `9591598096cc5bc68c9f145476ad0fb0d99ee509feacd850100a13a6c6f6597f` | - | `src/views/finance/signUpPay.vue#L1236` |
| `finance__signUpPay__c010__lastSignInfos` | getLastSignInfos | `GET /admin/signUp/lastSignInfos` | `eced35fe19882f2049d979f7af392ddcdf4d97f99bd976a8db63337e2bc0c150` | if (this.orderType !== '' && signUpType === undefined) return []; | `src/views/finance/signUpPay.vue#L1258-L1263` |
| `finance__signUpPay__c011__signUpFeeList` | getFeeListOption | `GET /admin/signUp/feeList` | `2653fe5efaf15a2b1a4270f0bccb8d182b973c894a9dc152725148c54eeea562` | - | `src/views/finance/signUpPay.vue#L1299-L1302` |
| `finance__signUpPay__c012__updateNote` | saveNote | `POST /admin/pay_notify/updateNote` | `a3bcec1c16ffb099fc8cf984c83ca1c7f6cc0eb39482b7873c52aecfc46e23fd` | if (!row.id) { this.note = ''; return; } ; if (this.note === row.note) { this.note = ''; return; } | `src/views/finance/signUpPay.vue#L1328-L1332` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__signUpPay__c001__getCommonData` | `data.thirdType` | `thirdType` | 是 | - | `src/views/finance/signUpPay.vue#L824` |
| `finance__signUpPay__c006__batchSyncInvoiceData` | `data.successCount` | `successCount` | 是 | - | `src/views/finance/signUpPay.vue#L987` |
| `finance__signUpPay__c006__batchSyncInvoiceData` | `data.failCount` | `failCount` | 是 | - | `src/views/finance/signUpPay.vue#L988` |
| `finance__signUpPay__c006__batchSyncInvoiceData` | `data.failMessages` | `failMessages` | 是 | - | `src/views/finance/signUpPay.vue#L989` |
| `finance__signUpPay__c007__orderList` | `data.list` | `list` | 是 | - | `src/views/finance/signUpPay.vue#L1094` |
| `finance__signUpPay__c007__orderList` | `data.total` | `total` | 是 | - | `src/views/finance/signUpPay.vue#L1108` |
| `finance__signUpPay__c007__orderList` | `data.payCount` | `payCount` | 是 | - | `src/views/finance/signUpPay.vue#L1109` |
| `finance__signUpPay__c007__orderList` | `data.totalFee` | `totalFee` | 是 | - | `src/views/finance/signUpPay.vue#L1110` |
| `finance__signUpPay__c007__orderList` | `data.refundFee` | `refundFee` | 是 | - | `src/views/finance/signUpPay.vue#L1111` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__xhySignUp__signUpUserNames`（`src/components/xhySignUp/signUpUserNames.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__finance__signUpOrderOperate`（`src/components/finance/signUpOrderOperate.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `window_open` → `this.noPasswordRedirectUrl`（参数：无，`src/views/finance/signUpPay.vue#L843`）
  - `push` → `finance__wxRecord`（参数：无，`src/views/finance/signUpPay.vue#L1155-L1157`）
  - `push` → `finance__wxPayReconcileList`（参数：无，`src/views/finance/signUpPay.vue#L1161-L1163`）
  - `push` → `finance__invoiceOperateLog`（参数：无，`src/views/finance/signUpPay.vue#L1167-L1169`）
  - `push` → `finance__orderService`（参数：无，`src/views/finance/signUpPay.vue#L1173-L1175`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面表格主体由共享组件 xhy-table 承载（ref="Table"），负责勾选（@selection-change）、排序（@sort-change）、批量化模板插槽与列布局；父组件通过 $refs.Table.doLayout() / updateTableLayout() 触发布局重算。（`src/views/finance/signUpPay.vue#L193-L194`, `src/views/finance/signUpPay.vue#L408`, `src/views/finance/signUpPay.vue#L816`, `src/views/finance/signUpPay.vue#L1185`）
- **[shared_component_open]** `comp__components__finance__signUpOrderOperate`：以 ref="orderOperate" 挂载 sign-up-order-operate，承担开票通知、现场缴费、发货、退款、拒绝退款、红冲、开票/修改发票、支付选项明细等单行操作的弹窗与写接口；组件内含 12 个调用点（adminPayLive、invoiceNotify、getShipAddress、updateExpressNo、refundApply、refundReject、redPunchApi、invoiceDetail/getDetailByPayId、saveInvoiceRecord/updateInvoiceRecord、markNotRequire、getAppIdList 等读查询与写操作），并在自身 created 时即调用 getFormConfig 拉开票表单配置（随页面挂载发起，属组件内部接口），操作完成后通过 @refresh 通知本页刷新列表。（`src/views/finance/signUpPay.vue#L416`, `src/views/finance/signUpPay.vue#L1025-L1058`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：「操作」列头挂载 custom-table-column（hide-only、list-type=18、sub-type=0），提供列显隐/顺序配置；组件 created（页面挂载时执行）先调 getListColumns 拉列配置，用户保存时由内部 src/api/activity.js#updateListColumns 持久化，变更结果通过 @updateTableColumns 回传本页。（`src/views/finance/signUpPay.vue#L378-L383`, `src/views/finance/signUpPay.vue#L1177-L1187`）
- **[shared_component_open]** `comp__components__xhySignUp__signUpUserNames`：「被支付对象」列在 paySubject 非空时挂载 sign-up-user-names 渲染多姓名标签，标题按入口切换（活动列表入口下 orderType === 15 显示「付款人」，否则「参会者」；普通入口显示「被支付对象」）。（`src/views/finance/signUpPay.vue#L242-L247`）
- **[storage_write]** `xhyStorage:jAppid`：批量开票多设备时，用户确认的开票设备以 xhyStorage.set('jAppid', this.batchJAppid) 持久化；下次打开「选择开票设备」弹窗时用 xhyStorage.get('jAppid') 命中项作为默认选中（缓存不命中则取第一台）。（`src/views/finance/signUpPay.vue#L938-L939`, `src/views/finance/signUpPay.vue#L951`）
- **[file_export]** `/admin/pay_notify/exportOrderList`：「更多功能 → 导出」由后端生成文件：拿到 res.data 文件地址后执行 window.location.href = res.data 触发浏览器下载，全屏 loading 在 finally 中关闭。（`src/views/finance/signUpPay.vue#L1236-L1242`）
- **[external_link]** `票税通免密登录地址 this.noPasswordRedirectUrl`：批量开票返回 errno === 346 时，redirectPst() 通过 window.open(this.noPasswordRedirectUrl) 新开窗口跳转票税通免密登录页；地址为空则只提示「暂无法跳转票税通，请稍后重试」。该方法是页内逻辑调用（模板中无直接绑定）。（`src/views/finance/signUpPay.vue#L841-L847`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：局部混入 pageStateMixin 在 beforeDestroy 用 needSetDataKeyMixin 收集 18 个筛选/分页字段，以 created 时记录的 this.currentRouteName（即进入时的 $route.fullPath）为 key，commit('PAGE_COMMON_STATE', [this.currentRouteName, {...旧值, ...新值}]) 写入 Vuex，供下次进入时由 created 还原；同实例内 query 变更（beforeRouteUpdate）后离开时，写入 key 仍是进入时的 fullPath。（`src/common/pageStateMixin.js#L22-L39`, `src/views/finance/signUpPay.vue#L684-L685`）

- **边界/异常**：进入本路由时 getShId()、getAdminId()、getAuthorization() 任一为空（未登录或会话失效） → permission.js 的 beforeEach 在白名单判断之后直接 next({path: '/login'})，页面不渲染，也不发起本页任何接口请求。（`src/permission.js#L158-L168`）
- **边界/异常**：localStorage.autoInvoice 不是 'true'（协会未开通自动开票） → getEleInvoiceInfo 首行 if (!this.autoInvoice) return; 直接返回，不请求 /admin/eleInvoice/eleInvoiceInfo 与 /admin/eleInvoice/getRedirectUrl；isAutoInvoiceOrderType 为 false，批量区走「批量修改发票状态」分支，「批量开票」「同步发票状态」「红冲」均不渲染。（`src/views/finance/signUpPay.vue#L697-L698`, `src/views/finance/signUpPay.vue#L819-L820`, `src/views/finance/signUpPay.vue#L507-L509`, `src/views/finance/signUpPay.vue#L197-L203`, `src/views/finance/signUpPay.vue#L403`）
- **边界/异常**：电子发票服务商不是票税通（Number(eleInvoiceThirdType) !== 1，如 2-航天诺诺） → created 链不再请求 getRedirectUrl；canBatchSyncInvoiceStatus 为 false 隐藏「同步发票状态」；批量开票不附加 appId，也不弹「选择开票设备」对话框。（`src/views/finance/signUpPay.vue#L825-L827`, `src/views/finance/signUpPay.vue#L510-L515`, `src/views/finance/signUpPay.vue#L891-L895`, `src/views/finance/signUpPay.vue#L902-L904`）
- **边界/异常**：/admin/pay_notify/orderList 返回空列表且当前 page !== 1 → requestList 把 page 减 1 后递归调用 requestList()，自动回退一页重查（避免导出/筛选后停留在越界空页）。（`src/views/finance/signUpPay.vue#L1096-L1100`）
- **边界/异常**：/admin/pay_notify/orderList 返回 errno !== 0 → 仅 this.$message.warning(res.errmsg) 并提前 return，list/total/统计卡片保持上一次的值，tableLoading 不会被置 false（若首屏第一次请求就失败，表格会一直停留在 loading 状态）。（`src/views/finance/signUpPay.vue#L1090-L1092`）
- **边界/异常**：点击「更多功能 → 导出」时 this.columnReady 为 false，或 displayColumnProps 为空 → 分别 warning「列配置加载中」「请至少勾选一列」并 return，不发起 /admin/pay_notify/exportOrderList 请求。（`src/views/finance/signUpPay.vue#L1191-L1198`）
- **边界/异常**：批量开票时 /admin/eleInvoice/getAppIdList 返回 errno !== 0 或抛异常 → errno !== 0 时 warning res.errmsg 并 return null；catch 分支 console.error 后 return null；两种情况下 ensureBatchJAppid 均返回 null，batchAutoInvoiceClick 中 appid === null 直接 return，不发起批量开票请求。（`src/views/finance/signUpPay.vue#L924-L948`, `src/views/finance/signUpPay.vue#L892-L894`）
- **边界/异常**：同一组件实例内仅 query 变化（如手动修改地址栏 query，to.name 仍为 signUpPay） → beforeRouteUpdate 先 next() 放行，若 to.name === 'signUpPay' 则用 to.query 重新 applyRouteQueryFilters、page 置 1 并再次 requestList()，不会重建组件。（`src/views/finance/signUpPay.vue#L707-L714`）
- **边界/异常**：订单备注气泡关闭时 row.id 为空，或 this.note 与 row.note 相同 → saveNote 只把 this.note 清空后 return，不调用 /admin/pay_notify/updateNote（静默跳过，不提示）。（`src/views/finance/signUpPay.vue#L1319-L1327`）
- **边界/异常**：批量开票返回 errno === 346 但 this.noPasswordRedirectUrl 仍为空（created 阶段未取到地址或服务商切换） → showPstRedirectTip 先补调 fetchNoPasswordRedirectUrl()；若仍为空，redirectPst() 走 else 分支 warning「暂无法跳转票税通，请稍后重试」，不打开新窗口。（`src/views/finance/signUpPay.vue#L848-L862`）
- **边界/异常**：在批量改发票状态 / 批量开票 / 同步发票状态的 $confirm 上点「取消」，或 orderList、saveNote、lastSignInfos 等请求在网络/HTTP 层失败（axios 拦截器先弹「后台不能连接…」再 reject） → batchChangeStatus 全程没有 catch；batchAutoInvoiceClick / batchSyncInvoiceStatusClick 只对接口段 try/finally、没有 catch；requestList / saveNote 只在 .then 里处理 errno，getLastSignInfos 用 await 也不包 try/catch：$confirm 取消会抛未捕获 rejection；请求 reject 时回调不执行、产生未捕获 rejection。批量开票/同步的 loading 在 finally 中关闭不会锁屏，而 requestList 首屏失败时 tableLoading 会停在 true。（`src/views/finance/signUpPay.vue#L865-L878`, `src/views/finance/signUpPay.vue#L881-L922`, `src/views/finance/signUpPay.vue#L966-L1001`, `src/views/finance/signUpPay.vue#L1060-L1113`, `src/views/finance/signUpPay.vue#L1139-L1143`, `src/views/finance/signUpPay.vue#L1319-L1339`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：单行操作（开票通知、现场缴费、发货、退款、拒绝退款、红冲、修改发票、支付选项明细）的弹窗内容、表单校验与 12 个后端调用点（含 getFormConfig、getAppIdList、invoiceDetail 等读查询与开票/退款/发货等写操作，组件 created 即先发 getFormConfig）全部封装在共享组件 sign-up-order-operate 内，本页仅看到委托入口与其 @refresh 回传，组件内部流程未在入口切片展开。（`src/views/finance/signUpPay.vue#L416`, `src/views/finance/signUpPay.vue#L1025-L1058`）
- **[conditional_shared_component]**（`refId=None`）：xhy-table 的勾选/排序/列布局内部实现与 custom-table-column 的列配置持久化接口（src/api/activity.js#updateListColumns）不在本页切片内，本页只观察到 ref 方法调用（doLayout / updateTableLayout）与 @updateTableColumns 事件契约。（`src/views/finance/signUpPay.vue#L193-L194`, `src/views/finance/signUpPay.vue#L378-L383`, `src/views/finance/signUpPay.vue#L1177-L1187`）
- **[runtime_dependent]**（`refId=None`）：首屏是否请求 /admin/eleInvoice/eleInvoiceInfo、是否继续请求 /admin/eleInvoice/getRedirectUrl，取决于运行环境的浏览器 localStorage.autoInvoice 与后端返回的 data.thirdType，静态阅读无法确定具体分支走向。（`src/views/finance/signUpPay.vue#L696-L698`, `src/views/finance/signUpPay.vue#L819-L827`）
- **[parse_partial]**（`refId=None`）：页面契约的 route.queryParamsRead 为空，但源码 created 中 applyRouteQueryFilters 实际读取 this.$route.query 的 orderType、subjectId、subjectName、boardPayPreset 四个键，契约对该页 query 读取的提取不完整。（`src/views/finance/signUpPay.vue#L726-L762`）
