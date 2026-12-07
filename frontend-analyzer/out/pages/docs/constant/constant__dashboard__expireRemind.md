# `/dashboard/expireRemind` — 首页 > 会费预警

- **`pageId`**：`constant__dashboard__expireRemind` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/dashboard/remind/expireRemind.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L131-L139`

## 一、页面概览

「会费预警」页（/dashboard/expireRemind）是「首页」布局（/dashboard，component=Home）下显式隐藏的常量路由，供秘书处按「即将到期 / 逾期 / 查看全部」三档筛查会员缴费状态，并做批量跟进、通知、分配管理员、设置已缴费至、退会等会费催缴运营动作。路由声明 meta.hidden: true 且父级 /dashboard 同为 hidden，左侧导航不展示；但它需要登录，未登录会被 permission.js 重定向到 /login，登录后可直接 URL 直达。首屏并发拉取会费预警列表 /admin/home/expireMembers、管理员 /admin/chamber_admin/adminList、会员等级 /admin/job/listV2 与跟进类型 /admin/memberFollow/type/list，列表主体由共享表格组件 xhy-table 承载，批量跟进弹窗内嵌表单组件 form-list，缴费用 payment-record-form 弹窗；页面还会跳转 user__memberFollowType（跟进类型维护）、notice__msgSend（发通知）、user__memberFollowUserList（跟进记录）并通过 router.go(-1) 返回上一页。

## 二、四层权限与入口约束

- **访问入口**：常量路由表中 /dashboard 首页布局下的子路由，路由自身 meta.hidden: true 且父级 /dashboard 的 meta.hidden / hiddenChildren 同为 true，故后台左侧导航不出现该入口；实际入口有三类：(1) 首页 dashboard 的「会费逾期」待办卡片——无分会/未绑定分会分支走 noBranchTodos（show 条件 checkPathExistence(rolePath,'/homepage','/dashboard/expireRemind')），有分会分支走 hasBranchTodos（仅 branchType === 2 时显示），卡片 @click="goRouter(item.path)" 经 goRouter → this.$router.push({path: '/dashboard/expireRemind'}) 进入；(2) 财务「会费缴纳」页（src/views/finance/payRecord/payRecord.vue）顶部「会费预警」按钮 @click="sendNote" → this.$router.push({path: '/dashboard/expireRemind'}) 进入；(3) 已登录管理员在地址栏直接访问 /dashboard/expireRemind。本页不读取 $route.query / $route.params，也不依赖上游跳转参数。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 该路由在常量路由表中显式声明 meta: { title: '会费预警', hidden: true }（src/router/index.js#L131-L139），属于静态配置的导航隐藏，而非由后端 res.path 动态重算；父路由 /dashboard 亦声明 meta.hidden: true 与 hiddenChildren: true（src/router/index.js#L89-L101），因此后台左侧导航固定不展示该入口
- 该路由不在后端菜单可配置范围内（controlledByBackendMenuPath=false），permission.js 只对动态路由按后端返回路径计算 meta.hidden，本路由的菜单隐藏与后端菜单配置无关；这一隐藏仅作用于导航展示，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单（白名单为 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList，见 src/permission.js#L135）；缺少 shId / adminId / Authorization 任一项时 beforeEach 直接 next({path: '/login'}) 跳转登录页
- 登录后 loadChamberRoutes 全量 addRoutes 注册动态路由，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截；本路由未配置 meta.adminPerm，也无 proRouter 级别的物理路由裁剪，因此不按后端返回的菜单路径拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 管理员下拉「选择管理员(默认全部)」仅在 v-if="branchIdMixin === 0" 时渲染（branchIdMixin 来自页面局部 mixin：src/common/mixin.js 的 data 中 branchIdMixin = getLocal('branchId') * 1，经 mixins: [mixin] 引入本页，并非全局 mixin；绑定分会时该值非 0，故不显示该筛选项）
- 「预警通知 / 逾期通知」按钮用 v-show="expired !== 2 && branchIdMixin === 0" 控制，文案随 expired 变化：expired === 0 时为「预警通知」，否则为「逾期通知」
- 批量操作条「分配管理员」带 v-perm="'expireRemind.assignAdmin'"：全局 buttonPermission 数组不含该 action 时指令把元素 display 置 none（按钮存在但不可见）
- 「即将到期天数」下拉 v-if="expired === 0"（30/60/90 天内到期），「逾期天数」下拉 v-if="expired === 1"（全部逾期 / 30 / 60 / 90 天内），三档 Tab 用 :class="{ 'is-active': expired === 0/1/2 }" 高亮
- 角标仅在有数时渲染：v-if="expireSoonCount > 0" 与 v-if="expireCount > 0"，且超过 99 时显示 '99+'（expireSoonCount > 99 ? '99+' : expireSoonCount）
- 「已缴费至」单元格的日期编辑气泡 v-if="branchType !== '2'"（branchType 取 localStorage.getItem('branchType')），分会类型为 '2' 时退化为只读 showTime 展示，「关 闭 / 确认修改」按钮随之不出现
- 「添加缴费」图标按钮 v-if="canAddPaymentRecord(scope.row.payedTo)"：payedTo 为空返回 true、以 9999 开头返回 false（终身免缴），否则只有今天不早于到期日（nowTime - expiredTime >= 0）才显示
- 「状态」列文字颜色按 :style="`color: ${ isChose(30) ? '#f56c6c' : '#e6a23c' };`" 变化，由 isChose(30) 比较当前 endTime 与 30 天后的日期
- 批量跟进弹窗内嵌的 form-list 仅在 v-if="formId" 时渲染（formId 由选择跟进类型后赋值为对应类型的 formId），payment-record-form 仅在 v-if="paymentRecordVisible" 时渲染
- 表格包装组件 xhy-table 自带 #batch 批量操作插槽与 #column 列插槽；xhy-table 只有在「已选行数 > 0」且传入 #batch 插槽时才渲染批量条（computed showBatch = selectedRows.length && $slots.batch，见 src/components/xhyTable/xhyTable.vue#L4-L7、#L42-L44），批量条上显示「已选N项」+ 五个 span 操作入口，不使用表格内置按钮
- 底部 el-pagination（:current-page.sync="page"、:page-size.sync="size"、:page-sizes="pageSizeArrayMixin" 即 [10,20,50,100]、:total="total"）的 @current-change 与 @size-change 都直接调用 getList()：翻页、改每页条数都会按 this.page / this.size 当前值组参重新请求（不额外把 page 重置为 1），列表刷新后会 clearSelection 清空勾选（expireRemind.vue#L183-L187、L793）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：11 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 12 处前端调用点，其中 11 处命中后端契约（对应 11 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。其余 1 处调用（/admin/cert/process（UNMATCHED_FRONTEND_ONLY））未匹配到后端 v1 契约路由，其服务端鉴权策略暂无法基于后端契约断言。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 this.$store.state.state_expireRemind.page 为真（上次离开本页时 beforeDestroy 已把筛选状态写入 Vuex）时 → created 先读 this.$store.state.state_expireRemind，逐项还原 endTime、page、size、adminId、jobId、keyword、expired（item.expired != null ? item.expired * 1 : 0）、overdueDays、expireSoonDays；若还原后的 expired === 1 则先执行 syncOverdueEndTime()（overdueDays > 0 时把 endTime 回算为 N 天前的日期，否则清空 endTime），随后调用 this.getList() 请求会费预警列表。（覆盖 `callId`: constant__dashboard__expireRemind__c010__getExpireMembers）；结果：页面以用户上次的筛选条件、页码与每页条数直接复现列表，不回到默认「逾期」第一页；getList 回填 list / total 与两个角标计数，成功后调用 this.$refs.multipleTable?.clearSelection() 清空表格勾选。 （证据：`src/views/dashboard/remind/expireRemind.vue#L353-L368`, `src/views/dashboard/remind/expireRemind.vue#L683-L691`, `src/views/dashboard/remind/expireRemind.vue#L770-L799`）
2. **[created]** 条件：仅在无 Vuex 列表缓存（state_expireRemind.page 为空）且 this.expired === 1（data 初始值 expired: 1，首次进入即命中此分支）时 → 调用 applyOverdueFilter(false)：强制 this.expired = 1、因 resetPage=false 不重置 page、执行 syncOverdueEndTime() 计算逾期口径的 endTime，然后调用 this.getList() 请求 /admin/home/expireMembers。（覆盖 `callId`: constant__dashboard__expireRemind__c010__getExpireMembers）；结果：首次进入默认落在「逾期」档并加载逾期会员列表；endTime 由 overdueDays 决定（默认 overdueDays: 0，即 endTime 为空字符串、参数不下发）。 （证据：`src/views/dashboard/remind/expireRemind.vue#L306-L309`, `src/views/dashboard/remind/expireRemind.vue#L369-L371`, `src/views/dashboard/remind/expireRemind.vue#L693-L698`）
3. **[created]** 条件：仅在无 Vuex 列表缓存且 this.expired !== 1 时（data 初始 expired 为 1，默认首屏不会进入，只有把初始值改为 0/2 才可达该分支） → 调用 endTimeDay(this.expired === 0 ? this.expireSoonDays : 0, this.expired)：expired === 1 时转 applyOverdueFilter 提前返回；否则按 当前时间 + day 天 计算 endTime，写入 expired、overdueDays = 0、expireSoonDays、page = 1，最后调用 this.getList()。（覆盖 `callId`: constant__dashboard__expireRemind__c010__getExpireMembers）；结果：按「即将到期 N 天内」或「查看全部」口径生成 endTime 并加载第一页列表。 （证据：`src/views/dashboard/remind/expireRemind.vue#L371-L373`, `src/views/dashboard/remind/expireRemind.vue#L700-L715`）
4. **[created]** 条件：无条件（紧跟 getList 之后、未 await，与下一步同步并发发起，异步各自完成） → 调用 getAdminList()：以 {shId: this.$getShId()} 请求 GET /admin/chamber_admin/adminList，取 res.data || [] 后过滤 item.isAdmin * 1 < 3（排除超管等高层级账号）赋给 allocateAdminList，供列表筛选下拉与「分配管理员」弹窗共用。（覆盖 `callId`: constant__dashboard__expireRemind__c008__getUserAdminList）；结果：管理员下拉与分配管理员弹窗就绪；返回为空时两个下拉均无选项（分配弹窗只剩「不分配」-1 选项）。 （证据：`src/views/dashboard/remind/expireRemind.vue#L374`, `src/views/dashboard/remind/expireRemind.vue#L632-L638`, `src/views/dashboard/remind/expireRemind.vue#L60-L66`）
5. **[created]** 条件：无条件（与 getAdminList 同步发起、未 await；方法内部自身 await 会员等级接口） → 调用 async getJobList()：await memberJobList({shId: this.$getShId(), forbidden: false, type: 1})，errno !== 0 时 warning(res.errmsg) 后 return，成功时 this.jobList = res?.data?.list || []；异常被 try/catch 捕获并 console.error('getJobList failed:', e)。（覆盖 `callId`: constant__dashboard__expireRemind__c009__memberJobList）；结果：「会员等级(默认全部)」下拉获得可选项；接口失败时下拉为空但不阻塞页面其它初始化。 （证据：`src/views/dashboard/remind/expireRemind.vue#L375`, `src/views/dashboard/remind/expireRemind.vue#L640-L648`, `src/views/dashboard/remind/expireRemind.vue#L52-L57`）
6. **[created]** 条件：无条件（created 为 async，最后一行是 await this.getTypeList()；但该 await 不会等待跟进类型接口返回，见 action） → await this.getTypeList()：getTypeList 虽声明为 async，但方法体内只执行 memberFollowTypeList({page: 1, size: 1000, shId: this.$getShId(), isOpen: true}).then(...)，没有 return 也没有 await 这个 Promise，因此外层 await 在微任务后立即完成、并不等待接口返回——实为与 getList / getAdminList / getJobList 并发发起，不是串行门槛；回调里 errno !== 0 时 warning(res.errmsg) 并 return，成功时 this.formTypeList = res.data.list || []。（覆盖 `callId`: constant__dashboard__expireRemind__c001__memberFollowTypeList）；结果：批量跟进弹窗的「类型:」下拉获得启用中的跟进类型清单（一次取 1000 条、isOpen: true 只取启用项）。 （证据：`src/views/dashboard/remind/expireRemind.vue#L377`, `src/views/dashboard/remind/expireRemind.vue#L408-L422`, `src/views/dashboard/remind/expireRemind.vue#L198-L204`）

## 四、用户核心交互流

### 勾选会员行以启用批量操作（`flow_select_members`）
- **触发入口**：`xhy-table 首列复选框（reserve-selection type="selection"）` / `@selection-change="handleSelectionChange"`（`src/views/dashboard/remind/expireRemind.vue#L86`, `src/views/dashboard/remind/expireRemind.vue#L97`）
- **前置条件**：列表已有数据；表格 :row-key="row => row.memberId" 与首列 reserve-selection 名义上为跨页保留勾选而设，但 xhy-table 的 data watcher（src/components/xhyTable/xhyTable.vue#L58-L60）与 getList 成功回调（expireRemind.vue#L793）都会 clearSelection()，因此每次翻页 / 筛选 / 刷新列表后勾选都会被清空、selectMemberIds 归为 []，批量操作需要重新勾选
  1. 条件：无条件 → handleSelectionChange(val) 把选中行写入 multipleSelection；长度大于 0 时遍历取 item.memberId 拼成 selectMemberIds，为空时 selectMemberIds 置 []。 → 结果：勾选前批量操作条整体不渲染（xhy-table showBatch 要求 selectedRows.length > 0），页面上不存在可点击的批量按钮；勾选后批量条出现并显示「已选N项」与「跟进 / 通知 / 分配管理员 / 设置已缴费至 / 退会」五个入口，此时 selectMemberIds 才非空。batchOperation 首行的『请选择批量操作数据！』属防御性兜底，正常 UI 路径不可达。 （`src/views/dashboard/remind/expireRemind.vue#L620-L631`, `src/views/dashboard/remind/expireRemind.vue#L454-L456`, `src/components/xhyTable/xhyTable.vue#L42-L44`）

### 切换「即将到期 / 逾期 / 查看全部」三档会费口径（`flow_switch_expired_tab`）
- **触发入口**：`即将到期 / 逾期 / 查看全部 Tab` / `@click="onExpiredTabChange(0|1|2)"`（`src/views/dashboard/remind/expireRemind.vue#L9-L28`）
- **前置条件**：目标档位与当前 this.expired 不同，否则 onExpiredTabChange 首行 if (val === this.expired) return 直接返回
  1. 条件：仅在 val === 0（即将到期）时 → 调用 endTimeDay(this.expireSoonDays, 0)：endTime 改为当前时间 + expireSoonDays 天，expired = 0、overdueDays = 0、page = 1，然后 getList()。（`callId`: constant__dashboard__expireRemind__c010__getExpireMembers） → 结果：列表切换为「N 天内即将到期」会员，并显示天数下拉框（30/60/90）。 （`src/views/dashboard/remind/expireRemind.vue#L717-L720`, `src/views/dashboard/remind/expireRemind.vue#L700-L715`）
  2. 条件：仅在 val === 1（逾期）时 → 先 this.overdueDays = 0，再 applyOverdueFilter()（默认 resetPage = true，page 重置为 1），syncOverdueEndTime() 后 getList()。（`callId`: constant__dashboard__expireRemind__c010__getExpireMembers） → 结果：列表切换为逾期会员（默认全部逾期），并显示逾期天数下拉框。 （`src/views/dashboard/remind/expireRemind.vue#L721-L723`, `src/views/dashboard/remind/expireRemind.vue#L693-L698`）
  3. 条件：仅在 val 为 2（查看全部）时 → 调用 endTimeDay(0, 2)：expired = 2、endTime 置为今天、overdueDays = 0、page = 1，再 getList()；同时 getExpiredApiParam() 因 expired === 2 返回 undefined，请求不再携带 expired 参数。（`callId`: constant__dashboard__expireRemind__c010__getExpireMembers） → 结果：列表展示不区隔到期/逾期的全量会员；天数下拉与「通知」按钮因 expired === 2 被隐藏。 （`src/views/dashboard/remind/expireRemind.vue#L724-L726`, `src/views/dashboard/remind/expireRemind.vue#L664-L667`, `src/views/dashboard/remind/expireRemind.vue#L69-L72`）

### 调整「N 天内到期 / 逾期 N 天内」天数（`flow_switch_days_range`）
- **触发入口**：`即将到期天数下拉 / 逾期天数下拉` / `@change="onExpireSoonDaysChange"（v-if="expired === 0"）/ @change="onOverdueDaysChange"（v-if="expired === 1"）`（`src/views/dashboard/remind/expireRemind.vue#L32-L48`）
- **前置条件**：「即将到期」档（expired === 0）才能操作 30/60/90 天内到期下拉；「逾期」档（expired === 1）才能操作 全部逾期 / 30 / 60 / 90 天内下拉
  1. 条件：仅在 expired === 0 且触发 onExpireSoonDaysChange(val) 时 → page = 1，expireSoonDays = parseInt(val)，把 endTime 重算为 当前时间 + expireSoonDays 天，再 getList()。（`callId`: constant__dashboard__expireRemind__c010__getExpireMembers） → 结果：列表按新的到期窗口重新查询，第一页展示。 （`src/views/dashboard/remind/expireRemind.vue#L736-L745`）
  2. 条件：仅在 expired === 1 且触发 onOverdueDaysChange(val) 时 → page = 1，overdueDays = !val ? 0 : parseInt(val)，syncOverdueEndTime() 后 getList()（overdueDays 为 0 时把 endTime 清空，即全部逾期）。（`callId`: constant__dashboard__expireRemind__c010__getExpireMembers） → 结果：列表按逾期窗口重新查询；getOverdueStartTime() 在 overdueDays 非 0 时下传 overdueStartTime 参数。 （`src/views/dashboard/remind/expireRemind.vue#L729-L734`, `src/views/dashboard/remind/expireRemind.vue#L675-L681`）

### 按关键字 / 会员等级 / 管理员筛选列表（`flow_search_filter`）
- **触发入口**：`「搜姓名或单位名称」输入框 / 「会员等级(默认全部)」下拉 / 「选择管理员(默认全部)」下拉` / `@input="_search"（关键字）、@change="_search"（会员等级、管理员）`（`src/views/dashboard/remind/expireRemind.vue#L52-L79`）
- **前置条件**：管理员下拉仅当 v-if="branchIdMixin === 0" 成立时才存在；管理员可选项含追加的 {value: -1, label: '未分配'}
  1. 条件：无条件 → _search() 先把 page 重置为 1，再调用 getList()；getList 组装 shId、page、size、keyword，有 endTime 时附 expireTime，始终附 expireSoonEndTime，有 overdueStartTime 时附之，adminId 非空时传 adminId === -1 ? 0 : adminId（-1 转 0 表示未分配），jobId 非空时传 jobId，expired 非 undefined 时传 expired。（`callId`: constant__dashboard__expireRemind__c010__getExpireMembers） → 结果：列表按新条件刷新到第一页；关键字受 maxlength="20" 限制，下拉可 clearable 清空后恢复全部。 （`src/views/dashboard/remind/expireRemind.vue#L813-L816`, `src/views/dashboard/remind/expireRemind.vue#L770-L799`）

### 导出会费预警记录（勾选优先 / 否则按当前搜索）（`flow_export_expire_list`）
- **触发入口**：`导出` / `@click="exportExpireList"`（`src/views/dashboard/remind/expireRemind.vue#L81`）
- **前置条件**：点击后先弹二次确认：已勾选会员时文案为『您确定要导出当前勾选的记录吗？』（标题「导出当前勾选的记录」），未勾选时为『您确定要导出当前搜索的记录吗？』（标题「导出当前搜索的记录」），取消时 await this.$confirm 抛出的 rejection 没有任何 catch 捕获（exportExpireList 本身是 async，模板 @click 也不接 Promise），控制台会出现未处理的 Promise rejection，函数随即终止、不再发起导出请求
  1. 条件：无条件（确认通过后） → 组装 exportParams：shId = this.$getShId()、adminId、keyword、memberIds = this.selectMemberIds.join(',')；jobId 非空时附 jobId；getExpiredApiParam() 非 undefined 时附 expired（expired === 1 传 true、expired === 0 传 false，expired === 2 时方法返回 undefined 故不传）；endTime 非空时附 expireTime。 → 结果：参数覆盖勾选范围、搜索关键字、管理员/等级筛选与到期口径，交给导出接口后台生成文件。 （`src/views/dashboard/remind/expireRemind.vue#L429-L446`, `src/views/dashboard/remind/expireRemind.vue#L664-L667`）
  2. 条件：无条件 → await exportMemberFeeExpireRecord(exportParams) 发起 GET /admin/user/exportMemberFeeExpireRecord；res.errno !== 0 时 warning(res.errmsg) 并 return，成功且有 res.data 时执行 window.location.href = res.data 触发浏览器下载。（`callId`: constant__dashboard__expireRemind__c002__exportMemberFeeExpireRecord） → 结果：浏览器按接口返回的文件地址开始下载导出文件；接口报错时只提示错误文案、不跳转。 （`src/views/dashboard/remind/expireRemind.vue#L447-L451`）

### 打开「批量跟进」弹窗（`flow_open_batch_follow`）
- **触发入口**：`批量操作条「跟进」` / `@click="batchOperation(1)"`（`src/views/dashboard/remind/expireRemind.vue#L89`）
- **前置条件**：至少勾选一条会员记录——批量操作条及其上的「跟进」入口只在 xhy-table 已选行数 > 0 时渲染；batchOperation 首行的『请选择批量操作数据！』为防御性兜底
  1. 条件：无条件（command === 1 分支） → batchOperation(1) 调用 batchAdd()：写入 form.adminId = this.$getAdminId()、form.adminName = localStorage.username、form.publishTime = formatDateTime(new Date())、form.id = ''，然后 this.showVis = true 打开「批量跟进」弹窗。 → 结果：弹窗打开并预填跟进人（当前登录管理员名，disabled 只读）与跟进时间；batchAdd 只重置 form.adminId / form.adminName / form.publishTime / form.id，不重置 form.typeId 与 this.formId——首次打开时类型为空、form-list 不渲染，但此前选过跟进类型后再打开弹窗会保留上次的类型与 formId（form-list 按旧 formId 继续渲染，直到重新选择类型触发 changeTypeId）。 （`src/views/dashboard/remind/expireRemind.vue#L454-L459`, `src/views/dashboard/remind/expireRemind.vue#L513-L520`, `src/views/dashboard/remind/expireRemind.vue#L189-L219`）

### 跳转「跟进类型」维护页新增类型（`flow_jump_follow_type_page`）
- **触发入口**：`「类型:」行右侧「设置」` / `@click="addQuest()"`（`src/views/dashboard/remind/expireRemind.vue#L203`）
- **前置条件**：批量跟进弹窗已打开
  1. 条件：无条件 → addQuest() 执行 this.$router.push({path: '/user/memberFollowType'})，离开当前页去维护跟进类型。 → 结果：路由切换到 /user/memberFollowType；返回本页后需重新打开弹窗，新建的类型在下次 getTypeList（created 时）才会出现在下拉中。 （`src/views/dashboard/remind/expireRemind.vue#L423-L427`, `src/views/dashboard/remind/expireRemind.vue#L408-L422`）

### 选择跟进类型、填写自定义表单并提交批量跟进记录（`flow_choose_type_and_submit_follow`）
- **触发入口**：`「请选择类型」下拉 + 弹窗底部「确 定」` / `@change="changeTypeId" / @click="saveInfo"`（`src/views/dashboard/remind/expireRemind.vue#L199-L202`, `src/views/dashboard/remind/expireRemind.vue#L216`）
- **前置条件**：formTypeList 已由 created 的 getTypeList 加载（一次取 1000 条启用中的跟进类型）；提交时至少勾选一条会员，否则 saveInfo 首行 warning『请选择跟进单位！』；若该类型带自定义表单，form-list 校验不通过（FormUtils.getFormValidationResult 返回 -1）则中止提交
  1. 条件：仅在 changeTypeId 传入的 id 为非空时（if (!id) return） → 按 id 在 formTypeList 中查找类型项，this.formId = item.formId || ''，await this.$nextTick() 后调用 this.$refs.visitVis && this.$refs.visitVis.getConfigList() 让内嵌 form-list 重新拉取该类型的字段配置。 → 结果：弹窗内按所选类型渲染自定义跟进表单（类型无绑定表单时 formId 为空、form-list 不渲染）。 （`src/views/dashboard/remind/expireRemind.vue#L400-L407`, `src/views/dashboard/remind/expireRemind.vue#L210-L212`）
  2. 条件：仅在 formId 非空时额外执行表单校验与答案装配 → 点击「确 定」执行 async saveInfo()：校验 selectMemberIds 非空 → 组装 {shId, ...form, memberIds: selectMemberIds}；formId 存在时用 FormUtils.getFormValidationResult(this.$refs.visitVis) 取答案（返回 -1 直接 return），并补 params.answers = {shId: Number(shId), subjectId: 0, subjectType: 8, answers: from} 与 params.formId；随后调用 memberFollowCreateByMember(JSON.stringify(params)) 提交批量跟进记录（该接口未纳入本页后端契约，故无 callId）。（`callId`: constant__dashboard__expireRemind__c007__memberFollowCreateByMember） → 结果：errno === 0 时提示成功、this.showVis = false 关闭弹窗并 getList() 刷新列表（跟进人/跟进时间列更新）；errno !== 0 时 warning(errmsg) 且弹窗保留。 （`src/views/dashboard/remind/expireRemind.vue#L587-L619`）

### 批量通知已勾选会员（跳转发消息页）（`flow_batch_notify_msg`）
- **触发入口**：`批量操作条「通知」` / `@click="batchOperation(2)"`（`src/views/dashboard/remind/expireRemind.vue#L90`）
- **前置条件**：至少勾选一条会员记录（批量条仅在已选行数 > 0 时渲染）；batchSend 中 if (this.selectMemberIds.length === 0) warning『请选择通知人』并返回，属防御性兜底
  1. 条件：无条件（command === 2 分支且已勾选） → batchOperation(2) 调用 batchSend()：先把 selectMemberIds 写入 sessionStorage 的 expire_remind_batch_send 键，再 this.$router.push({path: '/notice/msgSend', query: {msgType: 5, isBatch: 1}})。 → 结果：路由切换到消息群发页（缴费通知 msgType=5、isBatch=1）；目标页 msgUserList 在 isBatch 时读取 sessionStorage 的 expire_remind_batch_send，按逗号拆成收件人 memberIds 作为发送范围，但缴费通知的批量预填只把标题设为「缴费通知」、正文置空（src/views/notice/msgSend/prefill.js#L92-L97：批量场景不带正文），并不预置短信内容。 （`src/views/dashboard/remind/expireRemind.vue#L579-L586`, `src/components/msgUserList/msgUserList.vue#L238-L249`, `src/views/notice/msgSend/prefill.js#L92-L97`）

### 批量分配跟进管理员（`flow_batch_assign_admin`）
- **触发入口**：`批量操作条「分配管理员」` / `@click="batchOperation(3)"，按钮受 v-perm="'expireRemind.assignAdmin'" 控制`（`src/views/dashboard/remind/expireRemind.vue#L91`）
- **前置条件**：至少勾选一条会员记录；当前协会的 buttonPermission 列表包含 expireRemind.assignAdmin（否则 v-perm 指令把按钮 display 置 none、用户看不到入口）；弹窗内必须先选择管理员，否则 allocateAdminConfirm 首行 if (!this.allocateAdminId) warning『请选择管理员』并返回
  1. 条件：无条件（command === 3 分支） → batchOperation(3) 直接把 this.allocateAdminVis 置 true，打开「分配管理员」弹窗（下拉数据复用初始化时的 allocateAdminList，并追加 {value: -1, label: '不分配'}）。 → 结果：弹窗打开，等待选择管理员或「不分配」。 （`src/views/dashboard/remind/expireRemind.vue#L463-L466`, `src/views/dashboard/remind/expireRemind.vue#L221-L237`）
  2. 条件：仅在已选择管理员且用户确认 $confirm『您确定要将勾选的会员分配给该管理员吗？』后 → allocateAdminConfirm 组装 params = {adminId: this.allocateAdminId === -1 ? 0 : this.allocateAdminId, memberIds: this.selectMemberIds.join(',')}，调用 POST /admin/user/allocateAdmin；errno === 0 时关闭弹窗并 getList() 刷新。（`callId`: constant__dashboard__expireRemind__c004__allocateAdmin） → 结果：勾选会员的跟进人被批量改写为所选管理员（adminId 传 0 表示取消分配），列表刷新后「跟进人」列显示新管理员名或「未分配」。 （`src/views/dashboard/remind/expireRemind.vue#L494-L511`, `src/views/dashboard/remind/expireRemind.vue#L168-L172`）

### 批量设置已缴费至（`flow_batch_set_payed_to`）
- **触发入口**：`批量操作条「设置已缴费至」` / `@click="batchOperation(4)"`（`src/views/dashboard/remind/expireRemind.vue#L92`）
- **前置条件**：至少勾选一条会员记录；弹窗内必须先选择日期，否则 memberPayToTimeConfirm 首行 if (!this.memberPayToTime) warning『请选择已缴费至！』并返回
  1. 条件：无条件（command === 4 分支） → batchOperation(4) 把 this.memberPayToTimeVis 置 true，打开 title 为「已缴费至时间(批量设置)」的日期弹窗（el-date-picker，value-format='yyyy-MM-dd'）。 → 结果：弹窗打开，等待选择日期。 （`src/views/dashboard/remind/expireRemind.vue#L467-L469`, `src/views/dashboard/remind/expireRemind.vue#L239-L251`）
  2. 条件：仅在已选日期时 → memberPayToTimeConfirm 组装 params = {shId: this.$getShId(), memberIds: this.selectMemberIds.join(','), payedTo: this.memberPayToTime}，调用 POST /admin/user/batchUpdatePayedTo；无论成功失败都先 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)，errno === 0 时再关闭弹窗并 getList()。（`callId`: constant__dashboard__expireRemind__c003__batchUpdatePayedTo） → 结果：勾选会员的已缴费至日期被批量改写，列表刷新后「已缴费至」与「状态」列同步变化。 （`src/views/dashboard/remind/expireRemind.vue#L476-L492`）

### 批量会员退会（`flow_batch_depart`）
- **触发入口**：`批量操作条「退会」` / `@click="batchOperation(5)"`（`src/views/dashboard/remind/expireRemind.vue#L93`）
- **前置条件**：至少勾选一条会员记录（batchOperation 首行与 handleBatchDepart 首行均校验 selectMemberIds 非空，后者提示同为『请选择批量操作数据！』）；二次确认『确定会员批量退会！』（确认按钮「确定」/ 取消「取消」）
  1. 条件：无条件（command === 5 分支） → batchOperation(5) 调用 handleBatchDepart()：$confirm 通过后打开全屏 $loading（文案「会员批量退会中...」），把 selectMemberIds 映射为 [{memberId, shId: this.$getShId()}] 数组，调用 POST /admin/user/batchDepart。（`callId`: constant__dashboard__expireRemind__c006__batchDepart） → 结果：请求返回后关闭 loading、$message[errno === 0 ? 'success' : 'warning'](res.errmsg)、getList() 刷新并 this.$refs.multipleTable?.clearSelection() 清空勾选；若用户在 confirm 点取消，则 catch 分支同样刷新列表并清空勾选。 （`src/views/dashboard/remind/expireRemind.vue#L549-L578`, `src/views/dashboard/remind/expireRemind.vue#L470-L473`）

### 单行会员退会（`flow_row_depart`）
- **触发入口**：`行内操作「退会」` / `@click="depart(scope.row)"`（`src/views/dashboard/remind/expireRemind.vue#L177`）
- **前置条件**：二次确认『确定将此会员退会吗』（确认按钮「确定」/ 取消「取消」）
  1. 条件：仅在 confirm 点「确定」后 → depart(row) 打开 lock 全屏 $loading（文案「处理中...」），组装 {memberId: row.memberId, shId: this.$getShId()}，调用 POST /admin/user/depart；回调中 $message[errno === 0 ? 'success' : 'warning'](res.errmsg)、关闭 loading、getList() 刷新（无论 errno 是否 0 都刷新）。（`callId`: constant__dashboard__expireRemind__c005__userDepart） → 结果：该会员被退会，列表刷新后不再出现于会费预警结果中。 （`src/views/dashboard/remind/expireRemind.vue#L522-L547`）

### 按当前档位发起预警/逾期通知（`flow_send_msg_by_tab`）
- **触发入口**：`预警通知 / 逾期通知（文案随 expired 变化）` / `@click="sendMsg()"`（`src/views/dashboard/remind/expireRemind.vue#L69-L72`）
- **前置条件**：按钮用 v-show="expired !== 2 && branchIdMixin === 0" 控制：查看全部档（expired === 2）或已绑定分会（branchIdMixin !== 0）时不显示
  1. 条件：无条件 → sendMsg() 执行 this.$router.push({path: '/notice/msgSend', query: {msgType: this.expired ? 41 : 42}})：即将到期档（expired === 0）传 msgType=42，逾期档（expired === 1）传 msgType=41。 → 结果：路由切换到消息群发页，按档位预置通知类型；不带收件人列表（与批量通知的 isBatch 路径不同）。 （`src/views/dashboard/remind/expireRemind.vue#L657-L662`）

### 查看某会员的跟进记录（`flow_go_user_follow_list`）
- **触发入口**：`行内操作「跟进记录」` / `@click="goUserFollowList(scope.row)"`（`src/views/dashboard/remind/expireRemind.vue#L176`）
- **前置条件**：行数据 memberId 非空，否则 goUserFollowList 首行 if (!row.memberId) return 直接返回
  1. 条件：无条件（memberId 非空） → this.$router.push({path: '/user/memberFollowUserList', query: {type: 2, subjectId: row.memberId}}) 跳转跟进记录列表，type=2 表示按会员维度查询。 → 结果：路由切换到该会员的跟进记录页并按其 memberId 过滤展示历史跟进。 （`src/views/dashboard/remind/expireRemind.vue#L801-L811`）

### 打开会员详情抽屉（`flow_open_member_drawer`）
- **触发入口**：`会员名称（带 xhy-link-o 样式的可点击文本）` / `@click="drawerOpen({type:'toMember',idObj:{memberId: memberId}})"`（`src/views/dashboard/remind/expireRemind.vue#L103-L109`）
- **前置条件**：memberId 非空（全局 commonMixins 的 drawerOpen 对 type === 'toMember' 先做 isIdEmpty(idObj.memberId) 校验）；文本样式 class 也按 !isIdEmpty(memberId) 决定是否加 xhy-link-o
  1. 条件：无条件（memberId 非空） → 经全局 mixin commonMixins.drawerOpen 在 $nextTick 中取 this.$refs.memberDrawer 并调用其 openDrawer({memberId})，打开页面挂载的 <member-drawer ref="memberDrawer"> 会员详情抽屉。 → 结果：会员详情抽屉滑出，展示该会员资料；抽屉内部的数据请求不在本页切片范围内。 （`src/views/dashboard/remind/expireRemind.vue#L259`, `src/common/mixins/commonMixins.js#L38-L58`）

### 行内修改「已缴费至」日期（`flow_edit_payed_to_inline`）
- **触发入口**：`「已缴费至」单元格日期气泡内的「确认修改」/「关 闭」` / `@click="saveTime(scope)" / @click="cancelPopover(scope)"`（`src/views/dashboard/remind/expireRemind.vue#L124-L147`）
- **前置条件**：气泡整体 v-if="branchType !== '2'"（分会类型为 '2' 时不可编辑，只读展示 showTime）；气泡打开时 @after-enter 把 selectTime 初始化为 showTime(scope.row.payedTo, true)（payedTo 以 9999 开头时返回空串，表示终身）
  1. 条件：仅在 selectTime 非空时发起请求；selectTime 为空且与 row.payedTo 不同则 warning『已缴费至时间不能为空』 → saveTime(e) 组装 {memberId: obj.memberId, payedTo: this.selectTime}，调用 POST /admin/user/updatePayedTo；回调中先 if (res.errno !== 0) warning(res.errmsg)，随后无条件执行两件事：obj.payedTo !== this.selectTime 时提示 success『修改已缴费至成功』；无论是否变化都就地改写 this.list[e.$index].payedTo = this.selectTime + ' 00:00:00'，最后调用 cancelPopover(e)。（`callId`: constant__dashboard__expireRemind__c012__updatePayedTo） → 结果：接口失败（errno !== 0）时不会中止或回滚：仍会（obj.payedTo !== selectTime 时）提示 success『修改已缴费至成功』、并把该行 payedTo 本地改写为 this.selectTime + ' 00:00:00'、收起气泡；errno !== 0 只多一条 warning。该流程始终不刷新列表，失败状态要等下一次 getList 才会被服务端数据纠正。 （`src/views/dashboard/remind/expireRemind.vue#L894-L914`）
  2. 条件：无条件（updatePayedTo 回调内无论 errno 是否为 0 都会调用 cancelPopover(e)；直接点「关 闭」也执行同一清理；若请求本身 reject 则回调不执行） → cancelPopover(e) 把 this.selectTime 置空，并通过 this.$refs['popover_' + e.row.memberId].doClose() 关闭对应行的日期气泡。 → 结果：气泡关闭、编辑态日期清空，行内展示回到 showTime(scope.row.payedTo)。 （`src/views/dashboard/remind/expireRemind.vue#L916-L920`, `src/views/dashboard/remind/expireRemind.vue#L133-L134`）

### 为会员添加缴费记录（`flow_open_payment_record`）
- **触发入口**：`「已缴费至」右侧「添加缴费」圆形图标按钮` / `@click.stop="openPaymentRecord(scope.row)"`（`src/views/dashboard/remind/expireRemind.vue#L149-L157`）
- **前置条件**：按钮由 v-if="canAddPaymentRecord(scope.row.payedTo)" 控制：payedTo 为空显示、以 9999 开头（终身）隐藏，否则仅当今天不早于到期日才显示；row.memberId 非空，否则 openPaymentRecord 首行 if (!row.memberId) return
  1. 条件：无条件（memberId 非空） → openPaymentRecord(row) 写入 paymentMemberId = String(row.memberId) 与 paymentMemberSearchParams = this.branchIdMixin ? {branchId: this.branchIdMixin} : {}，并置 paymentRecordVisible = true；随后渲染共享组件 payment-record-form（:visible.sync、:pre-selected-member-id、:member-search-params），@success="handlePaymentRecordSuccess" 时回调 getList() 刷新列表。 → 结果：缴费登记弹窗打开并预选当前会员与分会；登记成功后关闭并刷新会费预警列表（已缴费至、状态随之更新）。 （`src/views/dashboard/remind/expireRemind.vue#L252-L258`, `src/views/dashboard/remind/expireRemind.vue#L751-L768`）

### 关闭页签并返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/dashboard/remind/expireRemind.vue#L82`）
- **前置条件**：本页由上一页（如首页）跳入，浏览器历史中存在上一条记录
  1. 条件：无条件 → returnBack() 先调用全局 $closeTagView() 关闭当前页签视图，再执行 this.$router.go(-1) 返回上一页（浏览器后退一页）。 → 结果：当前路由标签页被关闭并回退到上一页；离开前 beforeDestroy 会把筛选条件写回 Vuex（STATE_expireRemind）。 （`src/views/dashboard/remind/expireRemind.vue#L888-L892`, `src/views/dashboard/remind/expireRemind.vue#L380-L393`）

### 「确认已提醒」遗留方法（模板未绑定、不可达）（`flow_dead_handled`）
- **触发入口**：`无 UI 入口：模板中不存在「已提醒」按钮，也不存在 @click="handled" 绑定` / `handled(row) —— 遗留方法，模板未绑定`（`src/views/dashboard/remind/expireRemind.vue#L873-L886`）
- **前置条件**：当前模板（L1-L262）内没有触发 handled 的任何按钮或事件绑定，该方法属于死代码，正常操作路径上无法触达；下列调用链仅是按源码静态推导的结果
  1. 条件：仅在模板重新绑定该方法且 row.id 非空时（if (!row.id) return） → handled(row) 先 $confirm『确认已提醒了吗？』，确认后调用 process({id: row.id}) 发起 POST /admin/cert/process；回调中 $message[errno === 0 ? 'success' : 'warning'](res.errmsg)，errno === 0 时再 getList() 刷新。（`callId`: constant__dashboard__expireRemind__c011__process） → 结果：若被触发，会把该条记录标记为已提醒并刷新列表；但因模板无入口，该行为在当前版本不可达。 （`src/views/dashboard/remind/expireRemind.vue#L873-L886`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__dashboard__expireRemind__c001__memberFollowTypeList` | getTypeList | `GET /admin/memberFollow/type/list` | `ad40cb3d5fb8c0188219bc8755cebf27b2c4711dcd74d0be1f4a3b9580f7fe33` | - | `src/views/dashboard/remind/expireRemind.vue#L415` |
| `constant__dashboard__expireRemind__c002__exportMemberFeeExpireRecord` | 导出 | `GET /admin/user/exportMemberFeeExpireRecord` | `01a1e4bc8f9ce730d30b5839a3bbfeda4c89eae3bef32f5564dcfc16afd991fb` | - | `src/views/dashboard/remind/expireRemind.vue#L447` |
| `constant__dashboard__expireRemind__c003__batchUpdatePayedTo` | 确 定 | `POST /admin/user/batchUpdatePayedTo` | `25f3e41c277a8ee985a3345d425c1204abdc1ec14382c68e144e035c06d61be6` | if (!this.memberPayToTime) return this.$message.warning('请选择已缴费至！'); | `src/views/dashboard/remind/expireRemind.vue#L485` |
| `constant__dashboard__expireRemind__c004__allocateAdmin` | 确 定 | `POST /admin/user/allocateAdmin` | `4e80401895e9361ac953f215a88bf6538163f8a70c6eeae272c42f6dbac17c12` | if (!this.allocateAdminId) return this.$message.warning('请选择管理员'); | `src/views/dashboard/remind/expireRemind.vue#L503` |
| `constant__dashboard__expireRemind__c005__userDepart` | 退会 | `POST /admin/user/depart` | `a36b022365b70cd94daab0ea30797e7f4ad83016dd222d8e9a8dc8fbf622d2c2` | - | `src/views/dashboard/remind/expireRemind.vue#L539` |
| `constant__dashboard__expireRemind__c006__batchDepart` | handleBatchDepart | `POST /admin/user/batchDepart` | `c3044b42c57333638faea0734454ab48006e3013413f095257424925a03000fd` | if (!this.selectMemberIds.length) return this.$message.warning('请选择批量操作数据！'); | `src/views/dashboard/remind/expireRemind.vue#L568` |
| `constant__dashboard__expireRemind__c007__memberFollowCreateByMember` | 确 定 | `POST /admin/memberFollow/createByMember` | `c895f5fd0faceb00385bf029f5a3868053b3d8d8f81e252176b7ac5092749fc6` | if (this.selectMemberIds.length === 0) { return this.$message.warning('请选择跟进单位！'); } | `src/views/dashboard/remind/expireRemind.vue#L612` |
| `constant__dashboard__expireRemind__c008__getUserAdminList` | getAdminList | `GET /admin/chamber_admin/adminList` | `d09b491399c73a760aa2880867b48e8d03d41c85fff3c914d6cab92c46d61963` | - | `src/views/dashboard/remind/expireRemind.vue#L633` |
| `constant__dashboard__expireRemind__c009__memberJobList` | getJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/dashboard/remind/expireRemind.vue#L642` |
| `constant__dashboard__expireRemind__c010__getExpireMembers` | 初始化/加载 | `GET /admin/home/expireMembers` | `0cfc50b522a6b25ed18e03f6f5717a847c15fe928f5e3657e6fd8054733c4b0c` | - | `src/views/dashboard/remind/expireRemind.vue#L785` |
| `constant__dashboard__expireRemind__c011__process` | handled | `POST /admin/cert/process` | `UNMATCHED_FRONTEND_ONLY` | if (!row.id) return | `src/views/dashboard/remind/expireRemind.vue#L878-L880` |
| `constant__dashboard__expireRemind__c012__updatePayedTo` | 确认修改 | `POST /admin/user/updatePayedTo` | `069f5cd33d18ddbd1c143550c4eca468805bb5dbf441e8a5c4272a287555d30c` | if (this.selectTime) | `src/views/dashboard/remind/expireRemind.vue#L902` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__dashboard__expireRemind__c001__memberFollowTypeList` | `data.list` | `list` | 是 | - | `src/views/dashboard/remind/expireRemind.vue#L419` |
| `constant__dashboard__expireRemind__c009__memberJobList` | `data.list` | `list` | 是 | - | `src/views/dashboard/remind/expireRemind.vue#L644` |
| `constant__dashboard__expireRemind__c010__getExpireMembers` | `data.list` | `list` | 是 | - | `src/views/dashboard/remind/expireRemind.vue#L788` |
| `constant__dashboard__expireRemind__c010__getExpireMembers` | `data.expireCount` | `expireCount` | 是 | - | `src/views/dashboard/remind/expireRemind.vue#L795` |
| `constant__dashboard__expireRemind__c010__getExpireMembers` | `data.expireSoonCount` | `expireSoonCount` | 是 | - | `src/views/dashboard/remind/expireRemind.vue#L796` |
| `constant__dashboard__expireRemind__c010__getExpireMembers` | `data.total` | `total` | 是 | - | `src/views/dashboard/remind/expireRemind.vue#L797` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__util__paymentRecordForm`（`src/components/util/paymentRecordForm.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__memberFollowType`（参数：无，`src/views/dashboard/remind/expireRemind.vue#L424-L426`）
  - `push` → `notice__msgSend`（参数：msgType, isBatch，`src/views/dashboard/remind/expireRemind.vue#L582-L585`）
  - `push` → `notice__msgSend`（参数：msgType，`src/views/dashboard/remind/expireRemind.vue#L658-L661`）
  - `push` → `user__memberFollowUserList`（参数：type, subjectId，`src/views/dashboard/remind/expireRemind.vue#L804-L810`）
  - `go` → `-1`（参数：无，`src/views/dashboard/remind/expireRemind.vue#L891`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体由共享表格组件 xhy-table 承载（ref=multipleTable、:data=list、:row-key=row => row.memberId、@selection-change），并通过 #batch 插槽渲染批量操作条、#column 插槽渲染全部业务列；#batch 批量条仅在已选行数 > 0 时渲染（xhy-table 的 showBatch）。（`src/views/dashboard/remind/expireRemind.vue#L86-L181`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：「批量跟进」弹窗内嵌 form-list（:form-id=formId、ref=visitVis、:disabled=false），仅在 formId 非空时渲染；选择跟进类型后通过 ref 调用其 getConfigList() 加载字段配置。（`src/views/dashboard/remind/expireRemind.vue#L210-L212`, `src/views/dashboard/remind/expireRemind.vue#L400-L407`）
- **[shared_component_open]** `comp__components__util__paymentRecordForm`：点击「添加缴费」按 v-if=paymentRecordVisible 渲染 payment-record-form，传入 pre-selected-member-id 与 member-search-params（含 branchId），登记成功后 @success 触发 getList()。（`src/views/dashboard/remind/expireRemind.vue#L252-L258`, `src/views/dashboard/remind/expireRemind.vue#L759-L768`）
- **[vuex_write]** `Vuex:STATE_expireRemind`：离开页面（beforeDestroy）时把 endTime、page、size、adminId、jobId、keyword、expired、overdueDays、expireSoonDays 提交到 Vuex，供下次进入时恢复列表筛选状态。（`src/views/dashboard/remind/expireRemind.vue#L380-L393`）
- **[storage_write]** `sessionStorage:expire_remind_batch_send`：批量「通知」时把勾选的 memberId 数组写入 sessionStorage 的 expire_remind_batch_send，跳转 msgSend 页后由其读取收件人。（`src/views/dashboard/remind/expireRemind.vue#L579-L585`）
- **[file_export]** `/admin/user/exportMemberFeeExpireRecord`：导出按钮经二次确认后请求导出接口，成功时用 window.location.href = res.data 跳转到后端返回的文件地址触发浏览器下载。（`src/views/dashboard/remind/expireRemind.vue#L429-L451`）
- **[route_navigation]** `notice__msgSend`：批量「通知」（batchSend，query msgType=5&isBatch=1）与顶部「预警通知/逾期通知」（sendMsg，query msgType=41|42）两处都会跳转 /notice/msgSend。（`src/views/dashboard/remind/expireRemind.vue#L579-L586`, `src/views/dashboard/remind/expireRemind.vue#L657-L662`）
- **[route_navigation]** `user__memberFollowType`：批量跟进弹窗「设置」按钮 addQuest 跳转 /user/memberFollowType 维护跟进类型。（`src/views/dashboard/remind/expireRemind.vue#L423-L427`）
- **[route_navigation]** `user__memberFollowUserList`：行内「跟进记录」goUserFollowList 携带 type=2 与 subjectId=memberId 跳转会员跟进记录列表。（`src/views/dashboard/remind/expireRemind.vue#L801-L811`）

- **边界/异常**：未勾选任何会员时（此时批量操作条本身不渲染） → xhy-table 的批量条要求已选行数 > 0 才渲染（showBatch），未勾选时页面上没有可点击的批量按钮；batchOperation 首行的 if (!this.selectMemberIds.length) warning『请选择批量操作数据！』属防御性兜底，正常 UI 路径不可达（不打开任何弹窗、不发起请求）。（`src/views/dashboard/remind/expireRemind.vue#L454-L456`, `src/components/xhyTable/xhyTable.vue#L4-L7`, `src/components/xhyTable/xhyTable.vue#L42-L44`）
- **边界/异常**：批量跟进提交时未勾选会员，或所选类型带自定义表单但表单校验未通过 → 未勾选时 saveInfo 提示『请选择跟进单位！』；有 formId 时 FormUtils.getFormValidationResult 返回 -1 会直接 return，memberFollowCreateByMember 不会被调用。（`src/views/dashboard/remind/expireRemind.vue#L587-L609`）
- **边界/异常**：「设置已缴费至」未选日期，或「分配管理员」未选管理员 → 分别 warning『请选择已缴费至！』/『请选择管理员』并 return，不发起 batchUpdatePayedTo 与 allocateAdmin；分配时选「不分配」会以 adminId: 0 提交（allocateAdminId === -1 ? 0）。（`src/views/dashboard/remind/expireRemind.vue#L476-L495`）
- **边界/异常**：导出接口 /admin/user/exportMemberFeeExpireRecord 返回 errno !== 0 → warning(res.errmsg) 后 return，不执行 window.location.href 跳转，用户停留在当前列表页。（`src/views/dashboard/remind/expireRemind.vue#L447-L451`）
- **边界/异常**：单行退会 depart 的二次确认被取消（confirm reject 进入 catch） → catch 回调里引用了仅在 then 回调内部声明的局部常量 loading，取消时会抛 ReferenceError（而非正常关闭 loading），/admin/user/depart 请求不会发出、列表也不刷新；批量退会 handleBatchDepart 的 catch 则正常执行 getList() 与 clearSelection。（`src/views/dashboard/remind/expireRemind.vue#L522-L547`, `src/views/dashboard/remind/expireRemind.vue#L574-L577`）
- **边界/异常**：/admin/user/depart 或 /admin/user/batchDepart 请求本身 reject（网络异常或接口报错） → 两个方法都没有给 userDepart(...) / batchDepart(...) 挂 catch：请求 reject 时全屏 $loading 不会 close()、列表不刷新，并产生未捕获的 Promise rejection。depart 的 catch 与 handleBatchDepart 的 catch 只接 $confirm 的取消（内层接口 Promise 未 return，不会冒泡到外层 catch），都接不住接口异常。（`src/views/dashboard/remind/expireRemind.vue#L522-L547`, `src/views/dashboard/remind/expireRemind.vue#L549-L578`）
- **边界/异常**：行内修改「已缴费至」时把日期清空后点「确认修改」 → selectTime 为空时走 else 分支：若原值与空值不同则 warning『已缴费至时间不能为空』，不调用 /admin/user/updatePayedTo；成功分支也不会刷新列表，只本地改写该行 payedTo。（`src/views/dashboard/remind/expireRemind.vue#L894-L914`）
- **边界/异常**：handled(row)「确认已提醒」：模板未绑定、无入口、属死代码 → 方法仍保留了 POST /admin/cert/process 调用（前端独有接口，未匹配后端路由），但当前模板 L1-L262 中没有任何按钮或事件绑定指向 handled，用户不可达；同类的 sendNote / changeEndTime / monthChange / handleClick 也均无模板绑定。（`src/views/dashboard/remind/expireRemind.vue#L873-L886`, `src/views/dashboard/remind/expireRemind.vue#L839-L871`）
- **边界/异常**：/admin/home/expireMembers 返回 errno !== 0 → getList 直接 warning(res.errmsg) 并 return，不更新 list / total / 两个角标，页面保留上一次（或空）数据。（`src/views/dashboard/remind/expireRemind.vue#L785-L798`）
- **边界/异常**：会员已缴费至为终身（payedTo 以 9999 开头） → showTime 在只读态返回「终身」、在编辑态返回空串；canAddPaymentRecord 返回 false 隐藏「添加缴费」按钮；状态列 showTimeTip 按日期差给出「今日逾期 / 逾期N天 / N天后到期 / 正常」。（`src/views/dashboard/remind/expireRemind.vue#L818-L837`, `src/views/dashboard/remind/expireRemind.vue#L751-L757`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：xhy-table（#batch / #column 插槽与 reserve-selection 跨页勾选）、form-list（19 个内部接口，选择类型后按 getConfigList 拉字段配置）、payment-record-form（3 个内部接口）的内部实现与请求细节封装在共享组件中，本页只通过 props / ref 方法 / @success 事件对接，未在其入口切片内展开。（`src/views/dashboard/remind/expireRemind.vue#L86-L181`, `src/views/dashboard/remind/expireRemind.vue#L210-L212`, `src/views/dashboard/remind/expireRemind.vue#L252-L258`）
- **[runtime_dependent]**（`refId=None`）：多处分支依赖运行期环境：branchIdMixin 取决于 localStorage 的 branchId（管理员下拉与通知按钮显隐）、branchType 取决于 localStorage 的 branchType（已缴费至气泡是否可编辑）、v-perm 取决于 Vuex chamberInfo.buttonPermission 是否含 expireRemind.assignAdmin 才能看到「分配管理员」，这些都无法从静态源码确定最终可见性。（`src/views/dashboard/remind/expireRemind.vue#L60-L72`, `src/views/dashboard/remind/expireRemind.vue#L124-L134`, `src/views/dashboard/remind/expireRemind.vue#L91`, `src/common/vueUtils.js#L86-L102`）
- **[other]**（`refId=None`）：/admin/cert/process 为前端独有接口（UNMATCHED_FRONTEND_ONLY），后端 v1 契约中未匹配到对应路由。（`src/views/dashboard/remind/expireRemind.vue#L271-L279`, `src/views/dashboard/remind/expireRemind.vue#L611-L618`）
