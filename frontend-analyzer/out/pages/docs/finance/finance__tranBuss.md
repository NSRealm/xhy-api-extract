# `/finance/tranBuss` — 财务管理 > 对公转账

- **`pageId`**：`finance__tranBuss` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/finance/tranBuss.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2577-L2584`

## 一、页面概览

「对公转账」页（/finance/tranBuss）位于「财务管理 -> 对公转账」，用于查询、复核、导出协会线下对公转账的离线支付记录。左侧菜单显隐由后端 res.path 在运行时重算，路由层只按登录态拦截，不按后端菜单路径限制地址栏直达，也没有 adminPerm 级别限制。首屏 created 读取 $route.query.status / messageId 后调用 getList 拉取 /admin/pay_notify/offlinePayRecords；页内核心能力是批量与单条快捷复核（batchAuditOfflinePay）、通知用户上传支付凭证（noPayOrderInform）、导出（exportOfflinePays）、删除（delete）与行内备注（updateNote），并挂载 chose-matter、xhy-table、sign-up-user-names、custom-table-column、corporate-review-vis、order-detail 等共享组件。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「财务管理 -> 对公转账」进入 /finance/tranBuss；另有两条真实站内入口：①首页仪表盘「待办事项」的「对公审核」待办卡片（仅在无分会 / 未绑定分会的 noBranchTodos 分支中、且 checkPathExistence(rolePath, '/finance', '/finance/tranBuss') 为真时渲染，点击 goRouter('/finance/tranBuss?status=0') 带 status=0 进入）；②站内消息中心的消息类型 65（当前管理员有 $perm('tranBuss.audit') 时）点击后跳转 /finance/tranBuss，携带 messageId、messageOpenAt 与 status=0，页面走消息入口分支（openMessageList 先把分页、支付方式、支付状态、关键字、会员名、凭证、日期区间与事项全部重置，再进入 getList）。
- **URL 参数**：status=支付状态筛选值（created 中仅当 status === '0' 时把 searchPayStatusValue 与 query.payStatus 都置为 '0'，即「待复核」）；messageId=消息 ID（与 query.status === '0' 同时存在时触发 openMessageList 消息入口分支）；messageOpenAt=消息打开时间戳（watch '$route.query.messageOpenAt' 变化时，若 messageId 存在且 status === '0' 则再次执行 openMessageList）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/tranBuss`） · 静态隐藏：`False`
- 静态路由表未声明 meta.hidden，也未声明 meta.adminPerm（staticHidden: false，adminPermLevel 为 null）
- 左侧菜单显隐由 permission.js 的 getAddRoute 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端下发了 /finance/tranBuss 时左侧菜单显示，未下发时隐藏
- hardcodedHiddenOverrides 为空，路由也不在 permission.js 的硬编码隐藏名单内，菜单显隐完全由后端下发的菜单数据决定

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList 数组内：第 158 行 whiteList.includes(to.path) 对该路径不成立，会继续执行后续校验
- 进入前须通过登录态校验：第 160–168 行要求 getShId() / getAdminId() / getAuthorization() 均有值，任一缺失时重定向到 /login
- 登录后动态路由由 addRouter 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达（第 170–178 行）；本路由没有 meta.adminPerm，因此不按后端菜单路径限制地址栏直达

### 2.3 页内控件门控（`uiElementGuards`）
- 批量复核下拉整体受 v-if="$perm('tranBuss.audit')" 控制，且下拉与「确认到账 / 驳回修改 / 终止」三个子项都 :disabled="reviewActionBusy"（reviewActionBusy = quickAuditBusy || reviewOpen || !!this.$refs.corporateReview?.reviewSubmitting）；该下拉与批量「通知上传凭证」都在 xhy-table 的 #batch 插槽内，批量条仅在已选行数 > 0 时渲染（xhy-table 的 computed showBatch = selectedRows.length && $slots.batch）
- 行内「状态」列复核下拉的显示条件为 v-if="$perm('tranBuss.audit') && (scope.row.payStatus === 0 || scope.row.payStatus === -3 || scope.row.payStatus === -4)"；其中「驳回修改」项 :disabled="reviewActionBusy || scope.row.payStatus === -4"，「终止」项 :disabled="reviewActionBusy || scope.row.payStatus === -3"
- 「处理」按钮需 v-if="scope.row.payStatus===0||scope.row.payStatus===-3||scope.row.payStatus===-4" 且带 v-perm="'tranBuss.audit'" 并 :disabled="reviewActionBusy"
- 「删除」按钮需同时满足 v-perm="'tranBuss.delete'" 与 v-if="scope.row.payResult === '未到账'"
- 「状态」列整体受 v-if="displayColumnProps.includes('payResult')" 控制；「支付凭证」列内有凭证时展示 el-image 预览，无凭证且 query.payType!==7 时展示「通知上传凭证」图标
- 「单位名称」列在 hideCompanyName 为真（matterObj.orderType && matterObj.orderType < 8）时从 displayColumnProps 中剔除；会员名搜索框仅 v-if="matterObj.orderType === 1" 时渲染
- 高级筛选面板整体 v-show="showAdvancedSearch"，「筛选」按钮带 :class="{ active: showAdvancedSearch }"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 条 xhy-api 接口（/admin/pay_notify/offlinePayRecords、/admin/pay_notify/exportOfflinePays、/admin/pay_notify/delete、/admin/pay_notify/updateNote、/admin/pay_notify/noPayOrderInform、/admin/pay_notify/batchAuditOfflinePay）均匹配到受保护的后端路由，需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId，并对 get/post/json 请求计算 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 先于页面自身 created 执行：以 this.$route.fullPath 作为 key 从 Vuex state.pageCommonState 取回缓存对象，逐键判断组件自身是否含该属性后覆盖回 data；本页在 beforeDestroy 时按 needSetDataKeyMixin 声明的 searchPayStatusValue / matterObj / timePickArr / query 写回缓存。；结果：上次离开本页时的筛选条件、支付状态、付款事项与分页页码被还原；随后页面 created 仍会按 $route.query 覆盖支付状态，消息入口场景以 URL 参数为准。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/common/pageStateMixin.js#L22-L28`, `src/views/finance/tranBuss.vue#L366`）
2. **[created]** 条件：无条件 → 声明 needSetDataKeyMixin = ['searchPayStatusValue','matterObj','timePickArr','query']；若缓存中 Number(this.matterObj.orderType) === 7（下拉已去掉「入会申请」）则把 matterObj.orderType 回退为 1 并清空 query.memberName；随后从 this.$route.query 取 status，仅当 status === '0' 时把 searchPayStatusValue 与 query.payStatus 都置为 '0'。；结果：筛选条件与 URL 参数对齐，为下一步组包准备 matterObj / query / timePickArr（由 setDateParams 合并）。 （证据：`src/views/finance/tranBuss.vue#L365-L372`, `src/views/finance/tranBuss.vue#L374-L378`, `src/views/finance/tranBuss.vue#L555-L566`）
3. **[created]** 条件：仅在 this.$route.query.messageId && this.$route.query.status === '0' 成立时先执行 openMessageList()（把 page 置 1、payType 置 3、payStatus 置 '0'、清空 keyword / memberName / payOrder / timePickArr / matterObj / multipleSelection）再进入 getList()；条件不成立时直接 getList() → 调用 getList()：用 setDateParams() 组装的 query（shId、page、size、payType、payStatus、keyword、subjectId、orderType、startTime、endTime；payOrder === '' 时删除该键，orderType !== 1 时删除 memberName）调用 offlinePayRecords 拉取列表，同时用 ++this.messageListRequest 记录本次请求序号。（覆盖 `callId`: finance__tranBuss__c005__offlinePayRecords）；结果：取回 res.data.list 与 res.data.total：count 置为 total，逐行补 index = (page-1)*size+index+1，把 payTicket 按逗号拆分并去掉 ? 之后的部分生成 payTicketList 供凭证列预览；请求序号与 messageListRequest 不一致的过期响应被丢弃。 （证据：`src/views/finance/tranBuss.vue#L379-L380`, `src/views/finance/tranBuss.vue#L391-L403`, `src/views/finance/tranBuss.vue#L594-L617`）
4. **[mounted]** 条件：无条件 → tableMixins 的 mounted 把 scrollTopMixin 加入 needSetDataKeyMixin，列表滚动位置随页面缓存；getList 成功后调用 tableScrollMixin({tableRef: this.$refs.Table}) 把记录下来的 scrollTop 写回 xhy-table 的 bodyWrapper（取不到时退化为 #app）。；结果：列表请求完成后自动还原上次的纵向滚动位置；首次进入时 scrollTopMixin 为 0，无可见影响。 （证据：`src/common/mixins/tableMixins.js#L17-L21`, `src/common/mixins/tableMixins.js#L49-L55`, `src/views/finance/tranBuss.vue#L615`）

## 四、用户核心交互流

### 筛选条件变更后重新查询对公转账记录（`flow_filter_query`）
- **触发入口**：`筛选区（支付状态下拉 / 支付方式下拉 / 凭证下拉 / 日期区间 / 关键字输入 / chose-matter 事项选择器）` / `@change="searchPayStatusChange"、@change="searchPayTypeChange"、@change="_search"、@input="_search"、chose-matter 的 @selectSubject / @clearSelectSubject / @changeOrderType`（`src/views/finance/tranBuss.vue#L8-L18`, `src/views/finance/tranBuss.vue#L21-L25`, `src/views/finance/tranBuss.vue#L42-L70`）
- **前置条件**：支付方式下拉与凭证下拉位于 v-show="showAdvancedSearch" 的高级筛选面板内，需先点「筛选」展开；会员名搜索框仅 v-if="matterObj.orderType === 1"（会费缴纳类别）时渲染
  1. 条件：用户切换「支付状态」下拉（选项：全部 / 待复核 / 已到账 / 未到账 / 已驳回） → searchPayStatusChange(val)：把 val 写入 this.query.payStatus 后直接调用 getList()，不重置当前页码 query.page。 → 结果：按新的支付状态重查当前页，count 与 financeList 刷新。 （`src/views/finance/tranBuss.vue#L14-L18`, `src/views/finance/tranBuss.vue#L627-L630`）
  2. 条件：用户在高级面板切换「支付方式」下拉（对公转账=3 / 现场支付=7） → searchPayTypeChange(val)：把 val 写入 this.query.payType 后 getList()。 → 结果：按支付方式重查；query.payType === 7 时行内不再渲染「通知上传凭证」图标。 （`src/views/finance/tranBuss.vue#L42-L45`, `src/views/finance/tranBuss.vue#L633-L636`, `src/views/finance/tranBuss.vue#L158`）
  3. 条件：用户修改「凭证」下拉、日期区间选择器或关键字输入框 → 三者都绑定 _search（debounce 500ms 的函数）：防抖窗口结束后执行 query.page = 1 并 getList()。 → 结果：回到第 1 页按新条件查询；凭证下拉取空串时 setDateParams 会 delete params.payOrder。 （`src/views/finance/tranBuss.vue#L50-L70`, `src/views/finance/tranBuss.vue#L569-L572`, `src/views/finance/tranBuss.vue#L564`）
  4. 条件：用户在 chose-matter 中选择或清除付款事项、或切换付款类型 → selectSubject(item) 写 matterObj.subjectId；clearSelectSubject() 同时清空 subjectId 与 subjectName；@changeOrderType="clearSelectSubject" 在切换付款类型时清空已选事项；两者最后都调用 _search()。 → 结果：按 subjectId / orderType 过滤后重查；orderType < 8 时「单位名称」列同时被 displayColumnProps 剔除。 （`src/views/finance/tranBuss.vue#L8-L9`, `src/views/finance/tranBuss.vue#L515-L524`, `src/views/finance/tranBuss.vue#L292-L305`）

### 展开或收起高级筛选面板（`flow_toggle_advanced_search`）
- **触发入口**：`筛选` / `@click="toggleAdvancedSearch"`（`src/views/finance/tranBuss.vue#L27-L30`）
  1. 条件：无条件 → toggleAdvancedSearch()：this.showAdvancedSearch = !this.showAdvancedSearch，切换高级筛选面板的 v-show 与按钮的 active 样式。 → 结果：高级筛选面板（支付方式 / 凭证 / 日期区间 / 会员名）显隐切换，本身不发起任何请求。 （`src/views/finance/tranBuss.vue#L38`, `src/views/finance/tranBuss.vue#L405-L407`）

### 自定义列表显示列与列排序（`flow_column_config`）
- **触发入口**：`「操作」列表头的列配置入口` / `@updateTableColumns="updateTableColumns"`（`src/views/finance/tranBuss.vue#L225-L231`）
- **前置条件**：custom-table-column 以 :list-type="17" :sub-type="0" hide-only 形态挂在「操作」列表头
  1. 条件：无条件 → updateTableColumns(columns)：先把 this.columnList 置空强制列重建，$nextTick 中再赋新列数组、把 columnReady 置 true，并调用 this.$refs.Table.updateTableLayout()。 → 结果：表格按新列配置与顺序重建；columnReady 变为 true 后「导出」才会放行。 （`src/views/finance/tranBuss.vue#L229`, `src/views/finance/tranBuss.vue#L526-L536`）

### 批量快捷复核（确认到账 / 驳回修改 / 终止）（`flow_batch_audit`）
- **触发入口**：`批量复核 ▾（确认到账 / 驳回修改 / 终止）` / `@command="payStatus => handleQuickAudit(payStatus, multipleSelection, true)"`（`src/views/finance/tranBuss.vue#L83-L94`）
- **前置条件**：下拉整体受 v-if="$perm('tranBuss.audit')" 控制，无该权限时不渲染；下拉与三个子项都 :disabled="reviewActionBusy"，复核进行中或审核弹窗打开时不可再点；需先在表格勾选记录：xhy-table 的 @selection-change="handleSelectionChange" 把选中行写入 multipleSelection
  1. 条件：无条件（进入 handleQuickAudit 后先做守卫） → handleQuickAudit(payStatus, rows, isBatch=true)：this.reviewActionBusy 为真或 !this.$perm('tranBuss.audit') 时直接 return；actionName 由 {1:'确认到账','-3':'终止','-4':'驳回修改'} 映射，取不到即 return；rows 为空提示「请先选择要复核的记录」；批量分支只保留 row.payStatus === 0 的行，过滤后为空提示「所选记录均非待复核状态，已全部过滤，无可复核的记录」，超过 100 笔提示「每次最多复核100笔，请重新选择」。 → 结果：得到待复核记录集合 reviewRows 与被过滤笔数 skippedCount（用于提示文案），未通过校验时不发请求。 （`src/views/finance/tranBuss.vue#L83-L94`, `src/views/finance/tranBuss.vue#L428-L430`, `src/views/finance/tranBuss.vue#L437-L449`）
  2. 条件：仅在 reviewRows 校验通过后 → payStatus === -4 时用 $prompt 收集提示备注（inputType=textarea，inputValidator 限制不超过 100 字），取消或关闭时 catch 到 'cancel'/'close' 直接 return；其他状态用 $confirm 二次确认（payStatus === 1 时文案追加「确认后不可修改，请谨慎操作！」）。 → 结果：用户确认后才继续组包；取消/关闭不产生任何写请求。 （`src/views/finance/tranBuss.vue#L457-L477`）
  3. 条件：无条件 → 组装 {shId: this.$getShId(), notifyIds: reviewRows.map(row => row.id).join(','), payStatus}，payStatus === -4 时追加 tips，然后调用 batchAuditOfflinePay。（`callId`: finance__tranBuss__c002__batchAuditOfflinePay） → 结果：errno !== 0 时 $message.warning(res.errmsg)；成功时按 res.data.successCount / failCount 提示「复核完成：成功X笔，失败Y笔」，failCount 非 0 时再用 $alert 逐条展示 failMessages（把「订单 <id>：」前缀替换为「姓名｜手机号｜付款事项：」）。 （`src/views/finance/tranBuss.vue#L479-L485`, `src/views/finance/tranBuss.vue#L486-L504`）
  4. 条件：仅在复核接口返回 errno === 0（成功或部分失败的结果提示之后） → 成功路径在结果提示后调用 this.getList() 刷新列表；finally 中把 quickAuditBusy 复位为 false。接口返回 errno !== 0 时第 3 步已 warning 并提前 return，不会刷新列表；异常被 catch 时提示「复核请求未完成，请刷新列表确认结果后再操作」（同样不刷新，finally 复位）。 → 结果：列表与总数按最新复核结果刷新，批量按钮恢复可用。 （`src/views/finance/tranBuss.vue#L505-L511`, `src/views/finance/tranBuss.vue#L486`）

### 单条快捷复核（行内状态下拉）（`flow_single_audit`）
- **触发入口**：`状态列的下拉标签（{{ scope.row.payResult }} ▾：确认到账 / 驳回修改 / 终止）` / `@command="payStatus => handleQuickAudit(payStatus, [scope.row])"`（`src/views/finance/tranBuss.vue#L199-L224`）
- **前置条件**：v-if="$perm('tranBuss.audit') && (scope.row.payStatus === 0 || scope.row.payStatus === -3 || scope.row.payStatus === -4)" 不成立时，该列回落为纯文本状态展示；「驳回修改」项 :disabled="reviewActionBusy || scope.row.payStatus === -4"，「终止」项 :disabled="reviewActionBusy || scope.row.payStatus === -3"；状态列整体仅在 displayColumnProps.includes('payResult') 时渲染
  1. 条件：无条件 → handleQuickAudit(payStatus, [scope.row])：单条分支的过滤条件为 row.payStatus === 0 || ((row.payStatus === -3 || row.payStatus === -4) && row.payStatus !== payStatus)，即对当前状态自身对应的动作会被过滤掉。 → 结果：过滤后为空时提示 `当前状态不支持${actionName}，请刷新列表后重试`，不发请求。 （`src/views/finance/tranBuss.vue#L202-L214`, `src/views/finance/tranBuss.vue#L442-L448`）
  2. 条件：无条件 → 与批量复核共用同一段确认与提交逻辑：payStatus === -4 走 $prompt 收集 tips，其余走 $confirm；确认后调用 batchAuditOfflinePay 并按结果提示，errno === 0 时最后 getList() 刷新列表（errno !== 0 只 warning 并提前 return，不刷新）。（`callId`: finance__tranBuss__c002__batchAuditOfflinePay） → 结果：单笔记录完成复核；errno === 0 时列表与总数刷新，errno !== 0 时只提示 res.errmsg、不刷新列表。 （`src/views/finance/tranBuss.vue#L457-L485`, `src/views/finance/tranBuss.vue#L505-L511`, `src/views/finance/tranBuss.vue#L486`）

### 通知用户上传支付凭证（`flow_notify_upload_ticket`）
- **触发入口**：`「通知上传凭证」（批量操作区的 span / 支付凭证列的空态图标）` / `批量：@click="notifyUploadPayTicket()"；单行：@click.stop="notifyUploadPayTicket(row)"`（`src/views/finance/tranBuss.vue#L95-L100`, `src/views/finance/tranBuss.vue#L150-L162`）
- **前置条件**：批量入口位于 xhy-table 的 #batch 插槽，不传参时使用已勾选的 multipleSelection；行内图标仅在 row.payTicketList 为空（v-else 分支）且 query.payType!==7 时渲染
  1. 条件：无条件 → await this.$confirm('确定要发送通知提醒上传凭证吗？','提示',{type:'warning'})，取消时 Promise 抛错直接中断。 → 结果：只有用户点确认才会继续发送通知。 （`src/views/finance/tranBuss.vue#L418-L419`）
  2. 条件：无条件 → ids = row ? (row.id || '') : this.multipleSelection.map(v => v.id).join(',')，随后调用 noPayOrderInform({notifyIds: ids})。（`callId`: finance__tranBuss__c001__noPayOrderInform） → 结果：按 res.errno === 0 选择 success 或 warning 展示 res.errmsg，并立即 getList() 刷新列表。 （`src/views/finance/tranBuss.vue#L420-L424`）

### 导出当前筛选下的对公转账记录（`flow_export`）
- **触发入口**：`导出` / `@click="exportFee"`（`src/views/finance/tranBuss.vue#L33-L35`）
- **前置条件**：this.columnReady 为 true（列配置已由 custom-table-column 回传）；displayColumnProps 非空（至少勾选一列）；二次确认 $confirm('您确定要导出当前的记录吗？','提示',{type:'warning'})
  1. 条件：仅在 this.columnReady 为假时 → 提示「列配置加载中」并 return，不发起导出请求。 → 结果：列配置未就绪时导出被拦截。 （`src/views/finance/tranBuss.vue#L537-L541`）
  2. 条件：仅在 this.displayColumnProps.length === 0 时 → 提示「请至少勾选一列」并 return。 → 结果：没有任何可见列时不允许导出。 （`src/views/finance/tranBuss.vue#L542-L545`）
  3. 条件：无条件 → await $confirm 后以 setDateParams() 的查询参数（含 subjectId / orderType / startTime / endTime）调用 exportOfflinePays。（`callId`: finance__tranBuss__c003__exportOfflinePays） → 结果：errno !== 0 时提示 res.errmsg；成功且 res.data 有值时执行 window.location.href = res.data，由浏览器直接下载导出文件。 （`src/views/finance/tranBuss.vue#L546-L553`）

### 删除未到账的对公转账记录（`flow_delete_row`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/views/finance/tranBuss.vue#L235`）
- **前置条件**：v-perm="'tranBuss.delete'" 且 v-if="scope.row.payResult === '未到账'"，只有未到账记录出现该按钮；$confirm('确认删除此条记录吗？删除后不可恢复！请谨慎操作！','提示',{...}) 二次确认
  1. 条件：无条件 → 确认后直接 this.$http.post('/pay_notify/delete', {shId: this.$getShId(), id: row.id})（页内直接调用 http，未封装到 api 模块）。（`callId`: finance__tranBuss__c004__delete） → 结果：errno === 0 时提示「删除成功！」，用 delUpdatePage({oldPage: this.query.page, data: this.financeList}) 修正页码后 getList()；否则提示 res.errmsg。 （`src/views/finance/tranBuss.vue#L574-L593`）

### 行内编辑对账备注（`flow_edit_note`）
- **触发入口**：`「备注」列的编辑图标（el-popover trigger="click"）` / `@hide="saveNote(scope)" 与 @after-enter="note = scope.row.note"`（`src/views/finance/tranBuss.vue#L175-L196`）
- **前置条件**：备注列仅在列配置包含 note 时渲染（v-else-if="prop === 'note'" 分支）；保存时机是 popover 隐藏时（@hide），没有独立的保存按钮
  1. 条件：无条件 → popover 展示时 @after-enter 把 this.note 预置为当前行 note；隐藏时调用 saveNote({row, $index})，若 !row.id 或 this.note === row.note 则只清空 this.note 后 return。 → 结果：空 id 或备注未变更的行不会发请求。 （`src/views/finance/tranBuss.vue#L177-L179`, `src/views/finance/tranBuss.vue#L653-L661`）
  2. 条件：无条件 → 调用 updateNote({id: row.id, note: this.note, shId: this.$getShId()})。（`callId`: finance__tranBuss__c006__updateNote） → 结果：errno !== 0 时提示 res.errmsg；成功则把 this.note 回写 row.note、splice 回 financeList、提示「备注已修改」并清空 this.note。 （`src/views/finance/tranBuss.vue#L662-L672`）

### 查看付款金额对应的订单详情抽屉（`flow_open_order_detail`）
- **触发入口**：`「付款金额」列的金额文本` / `@click="payDetail(row)"`（`src/views/finance/tranBuss.vue#L143-L148`）
- **前置条件**：「付款金额」列仅在列配置包含 totalFee 时渲染；存在退款金额时行内同时展示「（退 xx 元）」
  1. 条件：无条件 → payDetail(row)：this.$refs.orderDetail?.openDrawer({...row, orderFee: subtract(String(row.totalFee||0), String(row.refundFee||0)), orderPayTicket: row.payTicket || ''})。 → 结果：打开订单详情抽屉，并把列表已带的支付凭证直接带入，省掉一次详情查询。 （`src/views/finance/tranBuss.vue#L408-L415`, `src/views/finance/tranBuss.vue#L249`）

### 打开支付人 / 会员身份抽屉（`flow_open_user_or_member_drawer`）
- **触发入口**：`「支付人」列（{{username}} / {{mobile}}）与「会员身份」列（{{jobName}}）` / `@click="drawerOpen({type:'toUser',idObj:{userId: userId}})" / @click="drawerOpen({type:'toMember',idObj:{memberId: memberId}})"`（`src/views/finance/tranBuss.vue#L113-L123`, `src/views/finance/tranBuss.vue#L131-L139`）
- **前置条件**：单元格在 id 非空时才带 xhy-link-o 可点击样式（:class="{'xhy-link-o':!isIdEmpty(userId)}"）；drawerOpen 来自全局 Vue.mixin(commonMixins)，其 refs 指向模板里的 user-drawer / member-drawer
  1. 条件：无条件 → drawerOpen({type, idObj})：先按 type 对 idObj.userId / idObj.memberId 做 isIdEmpty 判空，$nextTick 中调用 this.$refs.userDrawer.openDrawer(idObj) 或 this.$refs.memberDrawer.openDrawer(idObj)。 → 结果：对应抽屉打开并展示该用户 / 会员信息；id 为空时静默不打开，refs 未挂载时只 console.warn 提示。 （`src/views/finance/tranBuss.vue#L250-L251`, `src/common/mixins/commonMixins.js#L38-L59`）

### 打开审核处理弹窗（`flow_handle_review`）
- **触发入口**：`处理` / `@click="handleReview(scope.row)"`（`src/views/finance/tranBuss.vue#L232-L236`）
- **前置条件**：v-if="scope.row.payStatus===0||scope.row.payStatus===-3||scope.row.payStatus===-4"；v-perm="'tranBuss.audit'" 且 :disabled="reviewActionBusy"
  1. 条件：仅在 this.reviewActionBusy 为假时（方法首行 if (this.reviewActionBusy) return） → handleReview(row)：把 this.reviewOpen 置 true，并调用 this.$refs.corporateReview.openReview({id: row.pyId, companyName: row.companyName, title: row.title, rowData: row})。 → 结果：打开审核可视化弹窗；弹窗关闭时 @cancelVis="onReviewClosed" 把 reviewOpen 复位 false 并 getList() 刷新列表。 （`src/views/finance/tranBuss.vue#L638-L651`, `src/views/finance/tranBuss.vue#L247`）

### 分页与每页条数切换（`flow_pagination`）
- **触发入口**：`底部分页器（total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" @current-change="handleCurrentChange"`（`src/views/finance/tranBuss.vue#L241-L245`）
- **前置条件**：分页器 :total 绑定 count（后端返回的总数），:page-sizes 使用全局 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]）
  1. 条件：无条件 → handleSizeChange(size) 写 query.limit 后 getList()；handleCurrentChange(page) 写 query.page 后 getList()。 → 结果：按新的页码 / 每页条数重新拉取列表；行序号按 index = (page-1)*size+index+1 重算，但 data 中的 query.size 恒为 10（源码没有任何对 query.size 的赋值点），handleSizeChange 只写 query.limit，因此切换每页条数后请求会同时带 size=10 与新的 limit，行序号仍按 size=10 计算。 （`src/views/finance/tranBuss.vue#L618-L625`, `src/views/finance/tranBuss.vue#L608`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__tranBuss__c001__noPayOrderInform` | 通知上传凭证 | `POST /admin/pay_notify/noPayOrderInform` | `9c3ab90af1bd4f5a0d09af6d5b3d7a8a065615f0c31ee1acf6c587688cb8be29` | - | `src/views/finance/tranBuss.vue#L422` |
| `finance__tranBuss__c002__batchAuditOfflinePay` | handleQuickAudit | `POST /admin/pay_notify/batchAuditOfflinePay` | `972bfb6a6b2aaf1dbae77ebd5e6304b6e98cb984d5054ea101e38ab64713e2c2` | if (!reviewRows.length) { return this.$message.warning(isBatch ? '所选记录均非待复核状态，已全部过滤，无可复核的记录' : `当前状态不支持${action ; if (reviewRows.length > 100) return this.$message.warning('每次最多... | `src/views/finance/tranBuss.vue#L485` |
| `finance__tranBuss__c003__exportOfflinePays` | 导出 | `GET /admin/pay_notify/exportOfflinePays` | `b2a7e56c2287c1def3e1ef51737f6658ec396bc89190feacc0c2e1b4b1662790` | if (!this.columnReady) { this.$message.warning('列配置加载中'); return; } ; if (!this.displayColumnProps.length) { this.$message.warning('请至少勾选一列'); return; } | `src/views/finance/tranBuss.vue#L549` |
| `finance__tranBuss__c004__delete` | 删除 | `POST /admin/pay_notify/delete` | `da21bcb095d99733a53facc4845b085e80c25cb87ba2545fc5e5b9fe738fe67a` | - | `src/views/finance/tranBuss.vue#L580-L583` |
| `finance__tranBuss__c005__offlinePayRecords` | 初始化/加载 | `GET /admin/pay_notify/offlinePayRecords` | `6a90d1ff61112e5a225d3e985d89f5a68471c13c610832a15d37204f8e281076` | - | `src/views/finance/tranBuss.vue#L601` |
| `finance__tranBuss__c006__updateNote` | saveNote | `POST /admin/pay_notify/updateNote` | `a3bcec1c16ffb099fc8cf984c83ca1c7f6cc0eb39482b7873c52aecfc46e23fd` | if (!row.id) { this.note = ''; return; } ; if (this.note === row.note) { this.note = ''; return; } | `src/views/finance/tranBuss.vue#L662-L666` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__tranBuss__c005__offlinePayRecords` | `data.list` | `list` | 是 | - | `src/views/finance/tranBuss.vue#L605` |
| `finance__tranBuss__c005__offlinePayRecords` | `data.total` | `total` | 是 | - | `src/views/finance/tranBuss.vue#L606` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__choseMatter`（`src/components/util/choseMatter.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__xhySignUp__signUpUserNames`（`src/components/xhySignUp/signUpUserNames.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__vis__corporateReviewVis`（`src/components/vis/corporateReviewVis.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__orderDetail`（`src/components/xhyDrawer/orderDetail.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表容器组件：承接 #batch 批量操作插槽与 #column 列插槽，@selection-change 回写 multipleSelection；父组件在 updateTableColumns 与列表滚动还原时分别调用其 updateTableLayout、读取其 bodyWrapper（取不到时退化为 #app）。（`src/views/finance/tranBuss.vue#L79-L80`, `src/views/finance/tranBuss.vue#L526-L536`, `src/common/mixins/tableMixins.js#L49-L55`）
- **[shared_component_open]** `comp__components__util__choseMatter`：付款事项选择器：以 :hiddenOrderTypes="[7]" 屏蔽已下线的「入会申请」，通过 @selectSubject / @clearSelectSubject / @changeOrderType 与父组件交互，内部自带 lastSignInfos 接口。（`src/views/finance/tranBuss.vue#L8-L9`, `src/views/finance/tranBuss.vue#L515-L524`）
- **[shared_component_open]** `comp__components__xhySignUp__signUpUserNames`：「被支付对象」列在 v-if="paySubject" 成立时以 title="被支付对象" 渲染多个支付对象名称。（`src/views/finance/tranBuss.vue#L124-L128`）
- **[shared_component_open]** `comp__components__table__CustomTableColumn`：「操作」列表头的列配置器（:list-type="17" :sub-type="0" hide-only），回传列数组后触发 updateTableColumns 重建列，内部自带 updateListColumns 接口。（`src/views/finance/tranBuss.vue#L225-L231`）
- **[shared_component_open]** `comp__components__vis__corporateReviewVis`：「处理」按钮打开的审核可视化弹窗（openReview），关闭时以 @cancelVis 通知父组件刷新列表。（`src/views/finance/tranBuss.vue#L247`, `src/views/finance/tranBuss.vue#L638-L651`）
- **[shared_component_open]** `comp__components__xhyDrawer__orderDetail`：「付款金额」点击后打开的订单详情抽屉（openDrawer），抽屉内部另有 signUpPartRefund / getPayNotifyDetail / payByAdmin / modifyTotalFee 四个支付相关接口。（`src/views/finance/tranBuss.vue#L249`, `src/views/finance/tranBuss.vue#L408-L415`）
- **[vuex_write]** `Vuex:pageCommonState.<$route.fullPath>`：页面销毁前 pageStateMixin.beforeDestroy 按 needSetDataKeyMixin 收集 searchPayStatusValue / matterObj / timePickArr / query / scrollTopMixin，commit('PAGE_COMMON_STATE', [this.$route.fullPath, {...旧值, ...新值}])。（`src/common/pageStateMixin.js#L22-L39`, `src/views/finance/tranBuss.vue#L366`）
- **[file_export]** `/admin/pay_notify/exportOfflinePays`：导出接口返回的 res.data 是文件地址，exportFee 直接赋值 window.location.href 触发浏览器下载，不经 Blob 或前端二次组装。（`src/views/finance/tranBuss.vue#L549-L552`）

- **边界/异常**：handleQuickAudit 的入参无法通过守卫（reviewActionBusy 为真、无 $perm('tranBuss.audit')、actionName 映射不到、rows 为空） → 直接 return；rows 为空时提示「请先选择要复核的记录」，其余情况静默不操作。（`src/views/finance/tranBuss.vue#L437-L441`）
- **边界/异常**：批量复核所选记录中没有 payStatus === 0 的行，或单条复核的行状态与所选动作相同 → reviewRows 为空：批量提示「所选记录均非待复核状态，已全部过滤，无可复核的记录」，单条提示「当前状态不支持<动作名>，请刷新列表后重试」，均不发请求。（`src/views/finance/tranBuss.vue#L442-L448`）
- **边界/异常**：待复核记录超过 100 笔 → 提示「每次最多复核100笔，请重新选择」并中止本次复核，不调用 batchAuditOfflinePay。（`src/views/finance/tranBuss.vue#L449`）
- **边界/异常**：batchAuditOfflinePay 返回 res.errno !== 0，或返回成功但 res.data.failCount 非 0 → errno 非 0 时只提示 res.errmsg 并提前 return，不调用 getList() 刷新；返回成功但 failCount 非 0 时用 $alert 弹窗逐条列出 failMessages，并把「订单 <id>：」前缀替换为「姓名｜手机号｜付款事项：」以便识别，提示后再调用 getList() 刷新。（`src/views/finance/tranBuss.vue#L486-L504`）
- **边界/异常**：复核请求抛异常（网络错误、用户取消后 catch 抛出的异常） → console.error('快捷复核失败:', error) 后提示「复核请求未完成，请刷新列表确认结果后再操作」；用户取消时（catch 到 'cancel'/'close'）静默 return，不提示。（`src/views/finance/tranBuss.vue#L474-L477`, `src/views/finance/tranBuss.vue#L506-L511`）
- **边界/异常**：删除成功后当前页只剩被删的那条记录且不是第 1 页 → delUpdatePage 在 data.length <= 1 && oldPage > 1 时返回 oldPage - 1，列表请求随之回到上一页，避免停在空页。（`src/views/finance/tranBuss.vue#L586`, `src/common/mixins/commonMixins.js#L67-L73`）
- **边界/异常**：备注 popover 隐藏时该行没有 id，或输入内容与原备注一致 → 只把 this.note 清空后 return，不调用 updateNote，也不会出现「备注已修改」提示。（`src/views/finance/tranBuss.vue#L653-L661`）
- **边界/异常**：列表请求发生竞态（快速连续触发 _search / 翻页 / 复核后刷新） → getList 用 const request = ++this.messageListRequest 记录序号，回调里若 request !== this.messageListRequest 直接 return，只采用最后一次请求的响应。（`src/views/finance/tranBuss.vue#L595`, `src/views/finance/tranBuss.vue#L601-L602`）
- **边界/异常**：从消息通知再次进入同一路由（$route.query.messageOpenAt 变化）且 messageId 存在、status === '0' → watch '$route.query.messageOpenAt' 再次执行 openMessageList()，把全部筛选条件重置为默认值后重新 getList()，不依赖 created 是否已执行过。（`src/views/finance/tranBuss.vue#L383-L387`, `src/views/finance/tranBuss.vue#L391-L403`）
- **边界/异常**：页面状态缓存里保存的 matterObj.orderType 为 7（历史遗留的「入会申请」） → created 中把 orderType 回退为 1 并清空 query.memberName，避免下拉已无该选项时仍按入会申请过滤。（`src/views/finance/tranBuss.vue#L369-L372`）
- **边界/异常**：列配置尚未回传（columnReady 为 false）或所有列都被取消勾选 → 点「导出」分别提示「列配置加载中」/「请至少勾选一列」并中止，不发起导出请求。（`src/views/finance/tranBuss.vue#L537-L545`）
- **边界/异常**：列表数据刷新后（翻页、筛选、复核 / 通知 / 删除后的 getList） → xhy-table 的 data watcher 在每次 data 变化时调用 this.$refs.Table.clearSelection()（src/components/xhyTable/xhyTable.vue#L58-L61），el-table 随后触发的 selection-change 把父页 multipleSelection 置空，批量条（showBatch 依赖 selectedRows.length）随之隐藏；模板首列虽写了 reserve-selection，但显式清空会连带清掉保留选择，跨页 / 刷新保留勾选并不成立，批量操作需重新勾选。（`src/components/xhyTable/xhyTable.vue#L58-L61`, `src/components/xhyTable/xhyTable.vue#L42-L44`, `src/views/finance/tranBuss.vue#L104`, `src/views/finance/tranBuss.vue#L428-L430`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：order-detail（4 个内部接口 signUpPartRefund / getPayNotifyDetail / payByAdmin / modifyTotalFee）、corporate-review-vis（3 个内部接口 updateOfflinePay / payNotifyReject / getPayNotifyDetail）、chose-matter（lastSignInfos）、custom-table-column（updateListColumns）的内部交互未在本页入口切片中展开，仅覆盖父组件如何唤起与回传。（`src/views/finance/tranBuss.vue#L247-L251`, `src/views/finance/tranBuss.vue#L8-L9`, `src/views/finance/tranBuss.vue#L408-L415`, `src/views/finance/tranBuss.vue#L638-L651`）
- **[conditional_shared_component]**（`refId=None`）：member-drawer / user-drawer 由全局 Vue.mixin(commonMixins) 注册并经 drawerOpen 打开，其内部接口未计入本页 apiCalls，也无法从本页判断抽屉内的可见性规则。（`src/common/mixins/commonMixins.js#L38-L59`, `src/main.js#L63`, `src/views/finance/tranBuss.vue#L250-L251`）
- **[runtime_dependent]**（`refId=None`）：可配置的业务列集合由 custom-table-column 回传的 columnList 决定（displayColumnProps 再按 show / prop / hideCompanyName 过滤），因此「状态」「备注」等业务列的可见性取决于该协会已保存的列配置，静态源码无法确定最终列集合；但选择列、序号列与「操作」列（含列配置入口与处理 / 删除按钮，源码无 v-if）在模板中静态声明、不受列配置控制，始终渲染。（`src/views/finance/tranBuss.vue#L296-L305`, `src/views/finance/tranBuss.vue#L526-L536`, `src/views/finance/tranBuss.vue#L104-L105`, `src/views/finance/tranBuss.vue#L225-L237`）
