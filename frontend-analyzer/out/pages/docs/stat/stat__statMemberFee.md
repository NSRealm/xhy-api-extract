# `/stat/statMemberFee` — 统计报表 > 会费统计

- **`pageId`**：`stat__statMemberFee` · **菜单域**：`stat` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/stat/statMemberFee.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L4045-L4052`

## 一、页面概览

「会费统计」页（/stat/statMemberFee）位于「统计报表 -> 会费统计」，以三张 echarts 饼图卡片（按会员等级缴费金额/人数、已缴费统计、收缴率统计）加「按年统计 / 按届统计」双页签表格为主体，汇总应缴/实缴/待缴总额并按年或按届分页列出会员缴费明细。左侧菜单显隐由后端 res.path 动态重算，但不影响已登录管理员通过 URL 直达，也无 meta.adminPerm 级别限制。首屏 created 组装分会下拉并请求 /admin/home/memberShipStatusList 与 /admin/home/statMemberFee，mounted 再拉取 /admin/stat/statMemberFeeByJob 会员等级并初始化三张图表；按届页签切换时用 /admin/chamberSession/list 取历届届次，按届明细走 /admin/stat/getPayListByDuration 与 /admin/stat/getFeeInfoByDuration。明细行可「详情」弹窗查看某会员缴费记录（/admin/stat/getPayListByMemberId），待缴行可通过 MANDATORY 共享组件 payment-record-form 补录缴费，「导出」按当前页签提交导出任务后跳转 constant__dashboard__exportTaskList，按届页签无历届数据时会引导跳转 user__sessionSet。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「统计报表 -> 会费统计」（父路由 /stat，component: Home）进入 /stat/statMemberFee；也可由已登录管理员直接在地址栏访问该 URL。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/stat/statMemberFee`） · 静态隐藏：`False`
- 路由声明在 asyncRouterMap 的 /stat 父路由下（path 'statMemberFee'、meta.title「会费统计」），未设置静态隐藏（staticHidden: false）、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏覆盖名单内
- 左侧导航菜单显隐由 permission.js 的 getAddRoute 在 ChamberDetail 返回后重算 child.meta.hidden：第 42–44 行未配置 adminPerm 时取 !checkPathExistence(role, '/stat', '/stat/statMemberFee')，即后端返回的菜单里存在该路径时左侧菜单显示、未返回时隐藏；该计算只决定菜单展示，不改动路由注册与 URL 直达能力

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 登录白名单数组（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，缺少 shId / adminId / Authorization 时 beforeEach 统一重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达，本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 页签由 el-radio-group v-model="tab" @input="clickTabList" 控制（tab 初始值 1）：「按年统计」label=1、「按届统计」label=2；底部两个表格容器分别由 v-show="tab === 1" 与 v-show="tab === 2" 控制显隐
- 分支机构下拉 placeholder「请选择分支机构(默认本会)」（clearable filterable），选项由 this.branchList = [{branchId: '', branchName: '全部'}, {branchId: 0, branchName: this.chamberDisplayName}] 再拼接 branchListMixin.filter(item => item.branchType !== 3) 生成；会员等级下拉 placeholder「请选择会员等级」，选项来自 memberLevelList
- `<template v-if="tab === 1">` 区块才渲染：缴费年份 el-date-picker、应缴/实缴/待缴三项总额、姓名或单位名称搜索框、缴费状态下拉（已缴 :value="true" / 待缴 :value="false"）；`<template v-if="tab === 2">` 区块才渲染：届数下拉（pastTimeList，placeholder「请选择」）、届次跨度文案 timeStartWithEnd 与三项总额；另有独立的 `el-input v-if="tab === 2"` 搜索框与按年页签的搜索框共用 v-model keyCodes
- 按年表格「会员」列按模板解构 {memberType,username,companyName} 双分支渲染（memberType === 1 显示 username「(companyName)」、memberType === 2 显示 companyName「(username)」）；「状态」列按 scope.row.payed ? '已缴' : '待缴' 渲染（待缴文字为红色），且仅在 `!scope.row.payed` 时显示 el-tooltip（content「添加缴费」）包裹的加号按钮 @click.stop="openPaymentRecord(scope.row)"
- 按届表格操作列固定渲染「详情」按钮 @click.stop="userDetails(scope.row)"；分页 :page-sizes="pageSizeArrayMixin"（全局混入 commonMixins 默认 [10, 20, 50, 100]）、:current-page.sync="page"、:page-size.sync="size"，@size-change="handleSizeChange" @current-change="handleCurrentChange"
- 「会员缴费详情」弹窗（:visible.sync="dialogVisible"、width 30%、center）内表格展示缴费时间 / 缴费金额，底部「关 闭」按钮 @click="dialogVisible = false"
- 共享组件 payment-record-form 仅在 `v-if="paymentRecordVisible"` 时挂载，透传 :visible.sync、:pre-selected-member-id="paymentMemberId"、:member-search-params="paymentMemberSearchParams"，并监听 @success="handlePaymentRecordSuccess"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 12 处前端调用点全部命中后端契约（对应 9 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 组装分支机构下拉：this.branchList 先置为 [{branchId: '', branchName: '全部'}、{branchId: 0, branchName: this.chamberDisplayName}]（chamberDisplayName 来自 mapGetters），再 push(...this.branchListMixin.filter(item => item.branchType !== 3))；随后调用 this.statMemberFee()（tab 初始值 1，走 `if (this.tab === 1)` 分支即 searchByYear()）。；结果：分会筛选项就绪（含「全部」、本会名称与各非 3 类分会），并触发首屏按年统计查询链路。 （证据：`src/views/stat/statMemberFee.vue#L302-L304`, `src/views/stat/statMemberFee.vue#L371-L383`, `src/views/stat/statMemberFee.vue#L591-L593`）
2. **[created]** 条件：仅在 this.tab === 1（data 中 tab 默认 1，故首屏必走该分支） → searchByYear() 组装 { shId, keyword: this.keyCodes, payed: this.payStatus, year: this.payYear（默认当前系统年份）, page: this.page（1）, size: this.size（10）, branchId: this.branchId }，filterJobId 非空时追加 jobId；先置 tableLoading = true，再请求 /admin/home/memberShipStatusList（getMemberShipStatusList）。（覆盖 `callId`: stat__statMemberFee__c010__getMemberShipStatusList）；结果：成功时 payYearList = res.data.list || []、tableLoading = false、count = res.data.total，按年表格出数；res.errno !== 0 时 $message.warning(res.errmsg) 后提前 return（该分支未复位 tableLoading）。 （证据：`src/views/stat/statMemberFee.vue#L820-L838`）
3. **[created]** 条件：无条件（紧随上一步同步发起：两个请求之间无 await 阻塞，异步并发完成） → searchByYear() 末尾调用 statTotalFeeByYear()：组装 { shId, year: this.payYear, branchId }，filterJobId 非空时追加 jobId，请求 /admin/home/statMemberFee（statTotalFee）。（覆盖 `callId`: stat__statMemberFee__c006__statTotalFee）；结果：成功时回填 totalFee / hasPayedFee / noPayedFee 三项总额（展示于 tab === 1 区块的「应缴总额 / 实缴总额 / 待缴总额」）；该方法未做 errno 判断，直接解包 res.data。 （证据：`src/views/stat/statMemberFee.vue#L839`, `src/views/stat/statMemberFee.vue#L631-L644`, `src/views/stat/statMemberFee.vue#L115-L119`）
4. **[mounted]** 条件：无条件 → statMemberData() 以 await 请求 /admin/stat/statMemberFeeByJob（statMemberFeeByJob，仅传 shId），并把返回值直接赋给 this.memberLevelList（会员等级下拉与第一张饼图等级下拉共用）。（覆盖 `callId`: stat__statMemberFee__c001__statMemberFeeByJob）；结果：memberLevelList 就绪，供「请选择会员等级」下拉与图表等级下拉渲染；statMemberFeeByJob 走 http.resFn，已在 api 层解包 data 并在 errno !== 0 时统一 warning + reject，而 statMemberData 未 try/catch，失败时 await 抛错、memberLevelList 保持 []（未捕获 rejection）。 （证据：`src/views/stat/statMemberFee.vue#L385-L388`, `src/views/stat/statMemberFee.vue#L405-L410`）
5. **[mounted]** 条件：无条件（initChart 内按源码顺序 L418→L419→L420 同步发起 changeJobChart / changeAllJobChart / changeAllFeeChart，三者之间无 await 阻塞、异步并发完成） → initChart() 先用 echarts.init 创建 jobChart / allJobChart / allFeeChart 三个实例（分别挂到 #jobChart / #allJobChart / #allFeeChart），再依次调用 changeJobChart()、changeAllJobChart()、changeAllFeeChart()：前两者各自请求 /admin/stat/statMemberFeeByJob（入参 shId + year: jobChartYear / allJobChartYear），第三者请求 /admin/home/statMemberFee（入参 shId + year: allFeeYear）。（覆盖 `callId`: stat__statMemberFee__c002__statMemberFeeByJob, stat__statMemberFee__c003__statMemberFeeByJob, stat__statMemberFee__c004__statTotalFee）；结果：三张饼图分别渲染「按会员等级的已缴/待缴金额或人数」「各等级已缴金额或人数降序排行」「已缴总额/待缴总额」；getJobChartList 在返回列表非空且 jobChartJobId 未命中时会用 list[0].jobId 回填当前等级。 （证据：`src/views/stat/statMemberFee.vue#L413-L421`, `src/views/stat/statMemberFee.vue#L422-L438`, `src/views/stat/statMemberFee.vue#L441-L490`）

## 四、用户核心交互流

### 调整三张统计图表的年份、会员等级与金额/人数口径（`flow_change_chart_filter`）
- **触发入口**：`图表卡片内的年份选择、「金额/人数」单选按钮、会员等级下拉` / `@change='changeJobChart'（第一张卡片年份、会员等级、金额/人数）、@change="changeAllJobChart"（第二张卡片年份、金额/人数）、@change="changeAllFeeChart"（第三张卡片年份）`（`src/views/stat/statMemberFee.vue#L7-L28`, `src/views/stat/statMemberFee.vue#L35-L51`, `src/views/stat/statMemberFee.vue#L58-L67`）
- **前置条件**：三个图表实例由 mounted -> initChart 创建（jobChart / allJobChart / allFeeChart），DOM 容器 #jobChart / #allJobChart / #allFeeChart 必须已渲染；jobChartYear / allJobChartYear / allFeeYear 默认均为当前系统年份字符串，jobChartType / allJobChartType 默认 'fee'
  1. 条件：仅在第一张卡片（按会员等级）的年份、会员等级或「金额/人数」任一变化时 → changeJobChart() await getJobChartList()：请求 /admin/stat/statMemberFeeByJob（{ shId, year: this.jobChartYear }），返回列表非空时按 jobChartJobId 命中等级（未命中则回填 list[0].jobId 并取 list[0]），再用 item[jobChartType === 'fee' ? 'hasPayedFee' : 'hasPayedMemberCount'] 与对应的 noPayedFee / noPayedMemberCount 组成「已缴 / 待缴」两项，经 getChartOption(list, '缴费统计') 后 jobChart.setOption(option, true) 覆盖重绘。（`callId`: stat__statMemberFee__c002__statMemberFeeByJob） → 结果：第一张饼图按新年份或新会员等级或金额/人数口径重绘；列表为空时 getJobChartList 返回空数组，图表以空数据渲染。 （`src/views/stat/statMemberFee.vue#L422-L426`, `src/views/stat/statMemberFee.vue#L441-L463`）
  2. 条件：仅在第二张卡片（已缴费统计）的年份或「金额/人数」变化时 → changeAllJobChart() await getAllJobChartList()：请求 /admin/stat/statMemberFeeByJob（{ shId, year: this.allJobChartYear }），把每个等级映射为 { name: item.jobName, value: item[allJobChartType === 'fee' ? 'hasPayedFee' : 'hasPayedMemberCount'] } 并按 value 降序 sort 后交给 getChartOption。（`callId`: stat__statMemberFee__c003__statMemberFeeByJob） → 结果：第二张饼图按金额或人数降序展示各等级已缴情况；列表为空时返回空数组，图表以空数据渲染。 （`src/views/stat/statMemberFee.vue#L428-L432`, `src/views/stat/statMemberFee.vue#L464-L476`）
  3. 条件：仅在第三张卡片（收缴率统计）的年份变化时 → changeAllFeeChart() await getAllFeeChartList()：请求 /admin/home/statMemberFee（{ shId, year: this.allFeeYear }），取 res.data.hasPayedFee / res.data.noPayedFee 组成「已缴总额 / 待缴总额」两项。（`callId`: stat__statMemberFee__c004__statTotalFee） → 结果：第三张饼图刷新为新年份的已缴/待缴总额占比；该方法无空值分支，res.data 缺失时读取字段会抛错。 （`src/views/stat/statMemberFee.vue#L434-L438`, `src/views/stat/statMemberFee.vue#L477-L490`）

### 切换「按年统计 / 按届统计」页签并加载历届数据（`flow_switch_tab_and_session`）
- **触发入口**：`按年统计 / 按届统计` / `@input="clickTabList"`（`src/views/stat/statMemberFee.vue#L78-L81`）
- **前置条件**：el-radio-button 的 label 分别为 1 与 2，点击「按届统计」时事件值为 2；tab 默认 1，首次进入页面不触发本流程（资料由 created 的按年链路加载）
  1. 条件：无条件 → clickTabList(e) 先把 this.keyCodes 清空、this.page 置 1。 → 结果：切换页签时仅清空搜索词 keyCodes 并把 page 复位为 1；size、payStatus、branchId、filterJobId、sessionNum 等状态不重置，会跨页签保留。 （`src/views/stat/statMemberFee.vue#L741-L743`）
  2. 条件：仅在 e === 2（切到「按届统计」）时 → 请求 /admin/chamberSession/list（chamberSession，入参 shId）；res.errno === 0 时以 res.data.list 初始化 pastTimeList，并把每项 startTime / endTime 用 split(' ')[0] 截断为日期、追加 label = `第${v.sessionNum}届`，最后 filter 掉 startTime 或 endTime 为空的项。（`callId`: stat__statMemberFee__c008__chamberSession） → 结果：届数下拉（pastTimeList）与届次标签就绪；res.errno !== 0 时无 else 分支，pastTimeList 保持原值且不提示。 （`src/views/stat/statMemberFee.vue#L744-L754`）
  3. 条件：仅在 e === 2 且 `res.list.length >= 1`（判断用的是未经过滤的 res.list 长度）成立时 → 取 this.pastTimeList[res.list.length - 1]（过滤后数组的最后一项）作为默认届数，写入 this.sessionNum 与 this.timeStartWithEnd = item.startTime + ' 至 ' + item.endTime；随后 `if (!item) return` 对空值兜底。 → 结果：默认定位到最近一届并在届数下拉右侧显示「起 至 止」跨度文案。 （`src/views/stat/statMemberFee.vue#L755-L760`）
  4. 条件：仅在 e === 2 且 res.list 为空（`res.list.length >= 1` 不成立）时 → this.$confirm('暂无历届信息，请先去设置历届时间', '历届设置提醒', { type: 'warning' })，用户确认（then）后执行 this.$router.push({ path: '/user/sessionSet' })。 → 结果：引导管理员先到「届次设置」页维护历届时间；用户取消则停留在本页不跳转。 （`src/views/stat/statMemberFee.vue#L761-L767`）
  5. 条件：仅在 e === 2 且 chamberSession 的 Promise 链执行到第二个 then 时 → 调用 this.statMemberFee()；因 tab 已为 2，走 `else if (this.tab === 2)` 分支：按 pastTimeList 中 sessionNum 命中的项取 startTime / endTime，请求 /admin/stat/getPayListByDuration（getPayListByDuration，入参 shId、startYear、endYear、page、size、keyword: this.keyCodes、branchId，filterJobId 非空时追加 jobId）。（`callId`: stat__statMemberFee__c005__getPayListByDuration） → 结果：res.errno === 0 时把 res.list 中 arrears < 0 的项就地修正为 0 后写入 periodTableData，并把 res.total 写入 count；非 0 时 $message.warning(res.errmsg)。 （`src/views/stat/statMemberFee.vue#L769-L771`, `src/views/stat/statMemberFee.vue#L591-L620`）
  6. 条件：无条件（紧随上一步同步发起，两个请求之间无 await 阻塞） → 以 { shId, startYear, endYear, branchId }（filterJobId 非空时追加 jobId）调用 statTotalFeeByDuration(param)，请求 /admin/stat/getFeeInfoByDuration（getFeeInfoByDuration）。（`callId`: stat__statMemberFee__c007__getFeeInfoByDuration） → 结果：回填按届页签区块的应缴/实缴/待缴总额（totalFee / hasPayedFee / noPayedFee）。 （`src/views/stat/statMemberFee.vue#L621-L629`, `src/views/stat/statMemberFee.vue#L645-L652`, `src/views/stat/statMemberFee.vue#L138-L142`）
  7. 条件：仅在 e !== 2（切回「按年统计」）时 → 直接调用 this.statMemberFee()，走 `if (this.tab === 1)` 分支即 searchByYear()，重新请求 /admin/home/memberShipStatusList 与 /admin/home/statMemberFee。（`callId`: stat__statMemberFee__c010__getMemberShipStatusList, stat__statMemberFee__c006__statTotalFee） → 结果：按年页签表格、三项总额与分页总数恢复为按年口径。 （`src/views/stat/statMemberFee.vue#L772-L774`, `src/views/stat/statMemberFee.vue#L591-L593`, `src/views/stat/statMemberFee.vue#L820-L840`）

### 按届统计下切换届数刷新明细与总额（`flow_session_select`）
- **触发入口**：`届数下拉（placeholder「请选择」）` / `@change='selectChange'`（`src/views/stat/statMemberFee.vue#L131-L136`）
- **前置条件**：仅在 tab === 2 的 template 区块内渲染；选项来自 clickTabList 加载的 pastTimeList（sessionNum → label「第 N 届」）
  1. 条件：仅在 pastTimeList 中能 find 到 sessionNum === val 的项时 → selectChange(val) 用 item.startTime.replace(/-/g, '/') + '至' + item.endTime.replace(/-/g, '/') 更新 this.timeStartWithEnd（与 clickTabList 中「startTime 至 endTime」的空格格式不同，此处斜杠替换且「至」两侧无空格）。 → 结果：届次跨度文案切换为该届区间；未命中时保持原文案、不报错。 （`src/views/stat/statMemberFee.vue#L815-L817`）
  2. 条件：无条件 → selectChange 继续调用 this.statMemberFee()，tab === 2 分支按新 sessionNum 对应届次组装入参并请求 /admin/stat/getPayListByDuration。（`callId`: stat__statMemberFee__c005__getPayListByDuration） → 结果：按届明细表格（periodTableData）与 count 切换为所选届的数据。 （`src/views/stat/statMemberFee.vue#L818`, `src/views/stat/statMemberFee.vue#L591-L620`）
  3. 条件：无条件（紧随上一步同步发起，无 await 阻塞） → 继续调用 statTotalFeeByDuration(param) 请求 /admin/stat/getFeeInfoByDuration 刷新三项总额。（`callId`: stat__statMemberFee__c007__getFeeInfoByDuration） → 结果：应缴/实缴/待缴总额按新届区间刷新。 （`src/views/stat/statMemberFee.vue#L621-L629`, `src/views/stat/statMemberFee.vue#L645-L652`）

### 按年统计下的年份 / 缴费状态 / 关键词 / 分会 / 等级筛选与分页（`flow_filter_year`）
- **触发入口**：`选择年份、请选择缴费状态、请输入姓名或者单位名称搜索、请选择分支机构(默认本会)、请选择会员等级、分页器` / `@change='searchByYear'（年份与缴费状态）、@input="search"（600ms 防抖）、@change="changeBranch"、@change="changeFilterJob"、@size-change="handleSizeChange"、@current-change="handleCurrentChange"`（`src/views/stat/statMemberFee.vue#L84-L102`, `src/views/stat/statMemberFee.vue#L104-L128`, `src/views/stat/statMemberFee.vue#L236-L241`）
- **前置条件**：缴费年份与缴费状态下拉仅在 `v-if="tab === 1"` 区块内渲染；搜索框 @input 绑定 debounce(..., 600)；handleSizeChange 会先把 page 复位为 1；changeBranch / changeFilterJob / search 同样先置 page = 1
  1. 条件：无条件（任一筛选或分页触发） → 统一进入 statMemberFee() -> searchByYear() 链路：以 { shId, keyword: this.keyCodes, payed: this.payStatus, year: this.payYear, page, size, branchId }（filterJobId 非空时追加 jobId）重新请求 /admin/home/memberShipStatusList。（`callId`: stat__statMemberFee__c010__getMemberShipStatusList） → 结果：payYearList 与 count 按新筛选条件更新；handleCurrentChange(val) 直接以 val 作为 page 查询，其余触发器把 page 置 1 后再查询。 （`src/views/stat/statMemberFee.vue#L801-L840`, `src/views/stat/statMemberFee.vue#L856-L864`）
  2. 条件：无条件（紧随上一步同步发起，无 await 阻塞） → searchByYear() 末尾再次调用 statTotalFeeByYear()，以 { shId, year: this.payYear, branchId }（filterJobId 非空时追加 jobId）请求 /admin/home/statMemberFee。（`callId`: stat__statMemberFee__c006__statTotalFee） → 结果：应缴/实缴/待缴三项总额随筛选条件同步刷新。 （`src/views/stat/statMemberFee.vue#L839`, `src/views/stat/statMemberFee.vue#L631-L644`）

### 对待缴会员打开缴费登记共享组件补录缴费（`flow_open_payment_record`）
- **触发入口**：`添加缴费（状态列圆形加号图标按钮）` / `@click.stop="openPaymentRecord(scope.row)"`（`src/views/stat/statMemberFee.vue#L183-L191`）
- **前置条件**：仅在按年表格（容器 v-show="tab === 1"）中可见；仅对待缴行渲染：el-tooltip 的 v-if="!scope.row.payed" 成立；行数据必须带 memberId，否则 openPaymentRecord 首行 `if (!row.memberId) return;` 直接返回、组件不打开
  1. 条件：仅在 row.memberId 有值时 → openPaymentRecord(row) 把 paymentMemberId = String(row.memberId)、paymentMemberSearchParams = this.branchId === '' ? {} : { branchId: this.branchId }，随后 paymentRecordVisible = true 挂载共享组件 payment-record-form（透传 :pre-selected-member-id 与 :member-search-params）。 → 结果：弹出缴费登记组件并按当前会员预选、按当前分会带入搜索参数（未选分会时传空对象）。 （`src/views/stat/statMemberFee.vue#L842-L847`, `src/views/stat/statMemberFee.vue#L268-L274`）
  2. 条件：仅在共享组件内部缴费登记成功并 $emit('success') 后 → handlePaymentRecordSuccess() 依次调用 statMemberFee()（此时 tab === 1，走 searchByYear）、changeJobChart()、changeAllJobChart()、changeAllFeeChart()，即重新请求 /admin/home/memberShipStatusList 与 /admin/home/statMemberFee，并刷新三张饼图的 /admin/stat/statMemberFeeByJob 与 /admin/home/statMemberFee 数据。（`callId`: stat__statMemberFee__c010__getMemberShipStatusList, stat__statMemberFee__c006__statTotalFee, stat__statMemberFee__c002__statMemberFeeByJob, stat__statMemberFee__c003__statMemberFeeByJob, stat__statMemberFee__c004__statTotalFee） → 结果：缴费录入成功后表格、三项总额与三张统计图同步刷新为新数据。 （`src/views/stat/statMemberFee.vue#L849-L854`, `src/components/util/paymentRecordForm.vue#L500`）

### 查看某会员的缴费记录详情弹窗（`flow_user_details`）
- **触发入口**：`详情` / `@click.stop="userDetails(scope.row)"`（`src/views/stat/statMemberFee.vue#L227-L233`）
- **前置条件**：位于按届表格（容器 v-show="tab === 2"）的操作列；已通过 clickTabList 加载 pastTimeList 并定位到当前 sessionNum 对应届次
  1. 条件：无条件 → userDetails(e) 先把 e.jobName 与 Number(e.memberType) === 1 ? e.username : e.companyName 写入 userDetailObj，再从 pastTimeList 找到 sessionNum 命中的项取 startTime / endTime，请求 /admin/stat/getPayListByMemberId（getPayListByMemberId，入参 startYear、endYear、shId、memberId）。（`callId`: stat__statMemberFee__c009__getPayListByMemberId） → 结果：res.errno === 0 时 userPayList = res.data 并置 dialogVisible = true，弹出「会员缴费详情」弹窗（表格列：序号、缴费时间、缴费金额）。 （`src/views/stat/statMemberFee.vue#L778-L794`, `src/views/stat/statMemberFee.vue#L242-L261`）
  2. 条件：仅在 res.errno !== 0 时 → this.$message.warning(res.errmsg)，不置 dialogVisible。 → 结果：不打开弹窗，用户停留在列表页并看到后端错误信息。 （`src/views/stat/statMemberFee.vue#L795-L797`）
  3. 条件：仅在弹窗内点击「关 闭」时 → @click="dialogVisible = false" 关闭弹窗（:visible.sync 双向同步，无额外请求）。 → 结果：弹窗关闭，列表数据与分页状态保持不变。 （`src/views/stat/statMemberFee.vue#L263-L265`）

### 按当前页签导出会费缴纳统计并跳转导出任务列表（`flow_export`）
- **触发入口**：`导出` / `@click="clickExport"`（`src/views/stat/statMemberFee.vue#L150`）
- **前置条件**：按年页签（tab === 1）导出会费缴纳统计；按届页签（tab === 2）必须先能按 sessionNum 在 pastTimeList 中命中届次
  1. 条件：仅在 tab === 1 时 → 组装 params { shId, keyword: this.keyCodes, branchId }，再补 year = this.payYear、payed = this.payStatus、exportTitle = `会费缴纳统计_${this.payYear}年`。 → 结果：按年导出参数带上当前年份、缴费状态与自定义导出标题。 （`src/views/stat/statMemberFee.vue#L868-L877`）
  2. 条件：仅在 tab === 2 且 pastTimeList 中按 sessionNum 找不到命中项时 → this.$message.warning('请先选择届数') 并 return，中止导出。 → 结果：不发起导出请求，用户被提示先选择届数。 （`src/views/stat/statMemberFee.vue#L879-L880`）
  3. 条件：仅在 tab === 2 且命中届次时 → 追加 startYear = item.startTime、endYear = item.endTime、sessionNum = this.sessionNum、exportTitle = `会费缴纳统计_第${this.sessionNum}届`。 → 结果：按届导出参数带上该届起止年份、届数与自定义导出标题。 （`src/views/stat/statMemberFee.vue#L878-L885`）
  4. 条件：无条件（前置通过后） → filterJobId 为真时追加 jobId，再用 Object.keys(params).forEach 剔除值为 '' / null / undefined 的键（源码注释说明空字符串会被后端按参数类型解析失败，而 false 表示「待缴」需保留）；随后按 isYear 选择 exportMemberShipStatusList 或 exportPayListByDuration 提交导出任务。（`callId`: stat__statMemberFee__c011__exportMemberShipStatusList, stat__statMemberFee__c012__exportPayListByDuration） → 结果：形成干净的查询参数并提交异步导出任务（这两个导出接口未纳入本页契约 apiCalls，故不绑定 callId）。 （`src/views/stat/statMemberFee.vue#L886-L892`）
  5. 条件：无条件（导出接口回调） → res.errno !== 0 时 this.$message.warning(res.errmsg) 后 return；成功时 this.$message.success('导出任务已创建，请到导出列表查看') 并 this.$router.push({ path: '/dashboard/exportTaskList', query: {} }) 跳转导出任务列表页（constant__dashboard__exportTaskList）。 → 结果：导出任务创建成功后离开本页进入导出任务列表下载文件；失败仅提示不跳转。 （`src/views/stat/statMemberFee.vue#L892-L896`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `stat__statMemberFee__c001__statMemberFeeByJob` | statMemberData | `GET /admin/stat/statMemberFeeByJob` | `796ab4707cd0b89c5156dafb7aee0d5d165214775dc397f470272b1db4b5a758` | - | `src/views/stat/statMemberFee.vue#L406-L408` |
| `stat__statMemberFee__c002__statMemberFeeByJob` | getJobChartList | `GET /admin/stat/statMemberFeeByJob` | `796ab4707cd0b89c5156dafb7aee0d5d165214775dc397f470272b1db4b5a758` | - | `src/views/stat/statMemberFee.vue#L442-L445` |
| `stat__statMemberFee__c003__statMemberFeeByJob` | getAllJobChartList | `GET /admin/stat/statMemberFeeByJob` | `796ab4707cd0b89c5156dafb7aee0d5d165214775dc397f470272b1db4b5a758` | - | `src/views/stat/statMemberFee.vue#L465-L468` |
| `stat__statMemberFee__c004__statTotalFee` | getAllFeeChartList | `GET /admin/home/statMemberFee` | `222992a2a8edbe49f3c60d4e791e364e855bb0b43096032ae01fe0729bdb96a3` | - | `src/views/stat/statMemberFee.vue#L478-L481` |
| `stat__statMemberFee__c005__getPayListByDuration` | statMemberFee | `GET /admin/stat/getPayListByDuration` | `d4d4f149f15a538d8609974524ff90ad85b7d8a69f70b2e24e902e3a01541958` | else of if (this.tab === 1) ; if (this.tab === 2) | `src/views/stat/statMemberFee.vue#L608` |
| `stat__statMemberFee__c006__statTotalFee` | statTotalFeeByYear | `GET /admin/home/statMemberFee` | `222992a2a8edbe49f3c60d4e791e364e855bb0b43096032ae01fe0729bdb96a3` | - | `src/views/stat/statMemberFee.vue#L638` |
| `stat__statMemberFee__c007__getFeeInfoByDuration` | statTotalFeeByDuration | `GET /admin/stat/getFeeInfoByDuration` | `d8979a73a4334cbc1a2ebff59d757e1c4451afc00d88786d7b76e787872f41bf` | - | `src/views/stat/statMemberFee.vue#L646` |
| `stat__statMemberFee__c008__chamberSession` | clickTabList | `GET /admin/chamberSession/list` | `e281e5fb2fb07f988413097caf77a42a8f7b912faaeec70e6271ed27d83e0374` | if (e === 2) | `src/views/stat/statMemberFee.vue#L745` |
| `stat__statMemberFee__c009__getPayListByMemberId` | 详情 | `GET /admin/stat/getPayListByMemberId` | `80e7b098cbb7ba6838c0eb50ca84f59085e9bffb37c36ffbab2cdba85969b02a` | - | `src/views/stat/statMemberFee.vue#L790` |
| `stat__statMemberFee__c010__getMemberShipStatusList` | 选择年份 | `GET /admin/home/memberShipStatusList` | `7db128c637ce61d2347d3da84cafc10fadf8fba6c3b3d733c5a86993a2f2e476` | - | `src/views/stat/statMemberFee.vue#L833` |
| `stat__statMemberFee__c011__exportMemberShipStatusList` | 导出 | `POST /admin/stat/exportMemberShipStatusList` | `b018dffd6acef585fbc2249e6c99162bb6ba147ececf1e173c5259e36551d3ea` | if (isYear) | `src/views/stat/statMemberFee.vue#L892` |
| `stat__statMemberFee__c012__exportPayListByDuration` | 导出 | `POST /admin/stat/exportPayListByDuration` | `aa87496ca74b66419629896d3452928b8d4a3fbb286617ce69072a93e6c5fecb` | else of if (isYear) | `src/views/stat/statMemberFee.vue#L892` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `stat__statMemberFee__c004__statTotalFee` | `data.hasPayedFee` | `hasPayedFee` | 是 | - | `src/views/stat/statMemberFee.vue#L485` |
| `stat__statMemberFee__c004__statTotalFee` | `data.noPayedFee` | `noPayedFee` | 是 | - | `src/views/stat/statMemberFee.vue#L488` |
| `stat__statMemberFee__c005__getPayListByDuration` | `data.list.map` | `list.map` | 是 | - | `src/views/stat/statMemberFee.vue#L613` |
| `stat__statMemberFee__c005__getPayListByDuration` | `data.total` | `total` | 是 | - | `src/views/stat/statMemberFee.vue#L618` |
| `stat__statMemberFee__c006__statTotalFee` | `data.totalFee` | `totalFee` | 是 | - | `src/views/stat/statMemberFee.vue#L640` |
| `stat__statMemberFee__c006__statTotalFee` | `data.hasPayedFee` | `hasPayedFee` | 是 | - | `src/views/stat/statMemberFee.vue#L641` |
| `stat__statMemberFee__c006__statTotalFee` | `data.noPayedFee` | `noPayedFee` | 是 | - | `src/views/stat/statMemberFee.vue#L642` |
| `stat__statMemberFee__c007__getFeeInfoByDuration` | `data.totalFee` | `totalFee` | 是 | - | `src/views/stat/statMemberFee.vue#L648` |
| `stat__statMemberFee__c007__getFeeInfoByDuration` | `data.hasPayedFee` | `hasPayedFee` | 是 | - | `src/views/stat/statMemberFee.vue#L649` |
| `stat__statMemberFee__c007__getFeeInfoByDuration` | `data.noPayedFee` | `noPayedFee` | 是 | - | `src/views/stat/statMemberFee.vue#L650` |
| `stat__statMemberFee__c008__chamberSession` | `data.list` | `list` | 是 | - | `src/views/stat/statMemberFee.vue#L748` |
| `stat__statMemberFee__c008__chamberSession` | `data.list.length` | `list.length` | 是 | - | `src/views/stat/statMemberFee.vue#L755` |
| `stat__statMemberFee__c008__chamberSession` | `data.list.length` | `list.length` | 是 | - | `src/views/stat/statMemberFee.vue#L756` |
| `stat__statMemberFee__c010__getMemberShipStatusList` | `data.list` | `list` | 是 | - | `src/views/stat/statMemberFee.vue#L835` |
| `stat__statMemberFee__c010__getMemberShipStatusList` | `data.total` | `total` | 是 | - | `src/views/stat/statMemberFee.vue#L837` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__paymentRecordForm`（`src/components/util/paymentRecordForm.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__sessionSet`（参数：无，`src/views/stat/statMemberFee.vue#L765`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/stat/statMemberFee.vue#L895`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__paymentRecordForm（payment-record-form）`：待缴行点击「添加缴费」后 paymentRecordVisible = true，按 v-if 挂载共享缴费登记组件，透传 pre-selected-member-id 与 member-search-params；组件内部登记成功 $emit('success') 后触发父页全量刷新。（`src/views/stat/statMemberFee.vue#L268-L274`, `src/views/stat/statMemberFee.vue#L842-L854`, `src/components/util/paymentRecordForm.vue#L169-L185`）
- **[route_navigation]** `user__sessionSet（/user/sessionSet）`：切到「按届统计」且 /admin/chamberSession/list 返回的历届列表为空时，$confirm 提示「暂无历届信息，请先去设置历届时间」，确认后 this.$router.push 跳转届次设置页。（`src/views/stat/statMemberFee.vue#L761-L767`）
- **[route_navigation]** `constant__dashboard__exportTaskList（/dashboard/exportTaskList）`：导出任务创建成功（res.errno === 0）并提示「导出任务已创建，请到导出列表查看」后，this.$router.push 跳转导出任务列表页下载文件。（`src/views/stat/statMemberFee.vue#L892-L896`）

- **边界/异常**：按届统计下 pastTimeList 过滤后为空（所有届次的 startTime / endTime 均为空） → 代码用未经过滤的 res.list.length >= 1 判断默认届数，随后取 this.pastTimeList[res.list.length - 1] 得到 undefined，`if (!item) return` 结束当前 then：sessionNum 保持初始空字符串，也不会走「暂无历届信息」的 $confirm 引导分支；但 return 不会终止 Promise 链，第二个 then 仍执行 statMemberFee()，按届分支因 pastTimeList 为空读取 item.startTime 抛错（未捕获 rejection），按届表格与总额均不加载。（`src/views/stat/statMemberFee.vue#L749-L760`）
- **边界/异常**：/admin/chamberSession/list 返回的 data 缺少 list 字段 → `this.pastTimeList = res.list || []` 兜底成功，但紧接着 `if (res.list.length >= 1)` 直接读取 res.list.length 会抛 TypeError；该 Promise 链没有 catch 兜底，第二个 then（触发 statMemberFee 加载按届表格）不会执行，按届页签停留在空表格。（`src/views/stat/statMemberFee.vue#L747-L771`）
- **边界/异常**：/admin/chamberSession/list 返回 res.errno !== 0 → clickTabList 内只有 `if (res.errno === 0)` 分支、无 else 提示，pastTimeList 保持原值；第二个 then 仍执行 statMemberFee()，按届分支中 this.pastTimeList.find(...) 返回 undefined 后读取 item.startTime 抛错，按届表格与总额均不加载。（`src/views/stat/statMemberFee.vue#L745-L771`, `src/views/stat/statMemberFee.vue#L592-L600`）
- **边界/异常**：按年统计下 /admin/home/memberShipStatusList 返回 errno !== 0 → $message.warning(res.errmsg) 后 return，payYearList 与 count 不更新，且该分支没有复位 tableLoading，表格加载态会一直保持。（`src/views/stat/statMemberFee.vue#L832-L838`）
- **边界/异常**：按届统计下 /admin/stat/getPayListByDuration 返回 errno !== 0 → $message.warning(res.errmsg) 并 return，periodTableData 与 count 保留上一次数据；紧随其后的 statTotalFeeByDuration 不受影响，三项总额仍会刷新。（`src/views/stat/statMemberFee.vue#L608-L628`）
- **边界/异常**：getPayListByDuration 返回项中存在 arrears < 0 → 入库展示前被就地修正：res.list.map 内 `if (item.arrears < 0) item.arrears = 0`，表格不出现负数待缴金额，但修正会改写接口返回对象本身。（`src/views/stat/statMemberFee.vue#L613-L617`）
- **边界/异常**：点击待缴行的「添加缴费」但该行缺少 memberId → openPaymentRecord 首行 `if (!row.memberId) return;` 直接返回，paymentMemberId / paymentMemberSearchParams 不更新、paymentRecordVisible 不置 true，缴费组件不挂载。（`src/views/stat/statMemberFee.vue#L842-L846`）
- **边界/异常**：按届表格点击「详情」时 pastTimeList 中找不到当前 sessionNum 对应项 → userDetails 内 `let item = this.pastTimeList.find(v => v.sessionNum === this.sessionNum)` 为 undefined，紧接着读取 item.startTime 抛 TypeError，/admin/stat/getPayListByMemberId 请求不会发出（源码未做空值保护）。（`src/views/stat/statMemberFee.vue#L781-L790`）
- **边界/异常**：statTotalFeeByYear / statTotalFeeByDuration 的接口返回异常或 data 为空 → 这两个方法都不判断 res.errno，直接 `res = res.data` 后读取 totalFee / hasPayedFee / noPayedFee；res.data 缺失时读取字段抛错，三项总额保留上一次数值或初始 0。（`src/views/stat/statMemberFee.vue#L638-L651`）
- **边界/异常**：脚本中的 changeShowType()（L587-L589）与 drawChart()（L654-L738） → 模板与其它方法均未调用这两个方法（全文件仅存在定义与 drawChart 内部对 this.xRepeatData / payData / unPayData 的引用），属没有入口、不可达的死代码；本页图表全部由 changeJobChart / changeAllJobChart / changeAllFeeChart 三个方法重绘。（`src/views/stat/statMemberFee.vue#L587-L589`, `src/views/stat/statMemberFee.vue#L654-L660`）
- **边界/异常**：任一请求发生网络/HTTP 层异常（axios 响应拦截器 reject） → 页面所有 .then / await 调用链都没有 catch：异常时 .then 回调不执行，await 抛出的 rejection 在 initChart、模板 @change、mounted 等未 await 的调用点无人接收（未捕获 rejection），图表、列表与三项总额保持原状；注意业务码 errno !== 0 不会让 http.get 请求 reject，要由 .then 内各自的 errno 判断处理，而 statMemberFeeByJob 走 http.resFn，业务失败时已先统一 warning 再 reject。（`src/views/stat/statMemberFee.vue#L405-L410`, `src/views/stat/statMemberFee.vue#L422-L438`, `src/views/stat/statMemberFee.vue#L608-L620`, `src/views/stat/statMemberFee.vue#L833-L839`, `src/views/stat/statMemberFee.vue#L892-L896`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 payment-record-form（src/components/util/paymentRecordForm.vue，含 getMemberUsers / getMembershipPaymentOptions / payAdd 等内部接口调用）仅在 paymentRecordVisible 为 true 时按 v-if 挂载；其内部表单校验、支付方式选择与成功回调细节未在本页入口切片内展开，本页只负责透传预选会员与分会搜索参数并监听 success。（`src/views/stat/statMemberFee.vue#L268-L274`, `src/components/util/paymentRecordForm.vue#L169-L185`, `src/components/util/paymentRecordForm.vue#L500`）
- **[runtime_dependent]**（`refId=None`）：同一模块的接口返回包装不一致：statMemberFeeByJob 的返回被直接当作数组使用（this.memberLevelList = res || []、list.length / list.find / list.map），而 statTotalFee 与 getFeeInfoByDuration 被当作 { data: {...} } 解包（res = res.data 后读 totalFee / hasPayedFee / noPayedFee）；空返回或异常报文下的具体表现依赖后端实际响应结构。（`src/views/stat/statMemberFee.vue#L405-L410`, `src/views/stat/statMemberFee.vue#L441-L451`, `src/views/stat/statMemberFee.vue#L477-L490`）
