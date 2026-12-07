# `/dashboard/signUpAudit` — 首页 > 报名审核

- **`pageId`**：`constant__dashboard__signUpAudit` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/dashboard/signUp/signUpAudit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L150-L158`

## 一、页面概览

「报名审核」页（/dashboard/signUpAudit）是「首页 -> 报名审核」下的报名与缴费审核工作台：路由声明在 constantRouterMap 静态路由表且 meta.hidden 为 true，左侧导航不出现，但登录后可由 URL 直达（不在免登录白名单内）。首屏按 $route.query.id 串行拉取活动详情与票种，再请求报名审核列表，列表主体由共享组件 xhy-table 承载；围绕每条报名记录提供单条审核（通过/驳回/忽略）、报名取消审核、取消报名、备注行内编辑、同单位报名人员弹窗、订单支付详情抽屉与渠道来源编辑，并支持批量审核与两份导出。顶部工具栏常驻 for-sign-up 后台代报名组件，「更多功能」下拉可跳转企业码/渠道码页 activitySet__activityGiven 与代金券页 finance__goldCoupons；本页 15 个接口全部为 xhy-api 需 Bearer Token 鉴权的后端契约。

## 二、四层权限与入口约束

- **访问入口**：该路由声明于 constantRouterMap 静态路由表（父级 /dashboard 分组）且自身 meta.hidden=true，左侧导航不展示；站内入口有三类：①首页「待办事项」的「报名审核」卡片（src/views/dashboard/dashboard.vue 第 475 行，位于无分会待办列表 noBranchTodos，仅 !haveBranch || !branchIdMixin 时渲染，卡片 show 由 checkPathExistence(this.rolePath, '/homepage', '/dashboard/signUpAudit') 决定，点击 goRouter → $router.push('/dashboard/signUpAudit')，不带 query）；②活动列表行「管理」popover 内的「报名审核」按钮（chamberActivity.vue 第 331 行 → popupDialog_listAudit 第 1178-1185 行）与报名管理页「更多功能」下拉的「报名审核」命令（activitySignList.vue 第 72 行 → changeMoreOps 的 case 12 第 1911-1918 行），二者均携带 query.id 经 $router.push 进入；③活动看板（由活动列表打开）「待支付 / 待审核」统计卡片经 goSignUpAuditWithStatus 携带 query.id 与 query.auditStatus 进入（activityBoard.vue 第 29-36 行、第 434-455 行）。也可登录后在地址栏直接访问 /dashboard/signUpAudit。
- **URL 参数**：id=事项（活动/培训/考试/展会/继续教育）ID：created 中取自 this.$route.query.id，用于请求 /admin/activity/{*}/detailV3 并回填 activityName 与 suId；auditStatus=初始审核状态：取自 this.$route.query.auditStatus，非空且 Number() 不产生 NaN 时写入 this.auditStatus（data 默认 0 待审核）；为空字符串时置为空串表示「全部」

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`True`
- 路由静态声明于 constantRouterMap（src/router/index.js 第 150-158 行）并设置 meta.hidden: true，属静态路由表内的固定隐藏，左侧导航不渲染「报名审核」入口
- 该路由未配置 meta.adminPerm、不在 permission.js 硬编码隐藏名单内，也不参与后端 res.path 重算 hidden（后端菜单路径只作用于动态路由），因此其导航显隐与后端菜单返回无关

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单内：permission.js 第 135 行的 whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList，因此访问本路由必须先登录，缺少 shId / adminId / authorization 时 beforeEach 重定向到 /login
- 登录后动态路由整体 addRoutes 注册，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由没有 adminPerm 限制，后端菜单路径与权限级别都不限制 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「类别/事项」搜索块与活动名称二者互斥：activityName 非空（已从 query.id 拉到事项标题）时只显示 activityName，否则显示类别下拉（全部/活动/培训/考试/展会/继续教育）与事项名称自动补全（v-if="activityName" / v-else）
- 「票种」筛选下拉仅在 suId 非空时显示（v-if="suId"），选项来自 signUpFeeListOption（已按 item.feeType === 0 过滤，不含附加费用）
- 表格多选列只允许启用审核或启用取消审核的行被勾选：:selectable="row => (row.enableSignAudit || row.enableCancelAudit)"
- 操作列按钮条件：审核/详情文案随 {{ scope.row.enableSignAudit ? '审核' : '详情' }} 切换且始终显示；「对公审核」需 v-if="scope.row.enableOfflineAudit" 且 v-perm="'signUpAudit.corporateAudit'"；「报名取消审核」需 v-if="scope.row.enableCancelAudit" 且 v-perm="'signUpAudit.cancelAudit'"；「取消报名」需 v-if="scope.row.enableCancel" 且 v-perm="'signUpAudit.cancelSignUp'"
- 支付结果列：仅当 scope.row.refundStatus && scope.row.totalFee > 0&& scope.row.refundStatus>1 时以红色渲染 payResult；scope.row.refundTime 非空时额外显示可悬浮查看退款时间的图标
- 状态列：auditStatusStr 为 '待缴费' 或 '待审核' 或 '报名取消待审核' 时以橙色（#E6A23C）显示，其余常规色
- 报名详情弹窗标题与底部按钮随 regReviewObj.enableSignAudit 切换：为真时标题「报名审核」并显示「通 过 / 驳 回 / 忽 略」，否则标题「报名详情」只显示「关闭」
- 提交人、提交人身份与单位名称三个单元格的可点击样式受数据约束：:class="{'xhy-link-o':!isEmpty(userId)}"、:class="{'xhy-link-o':!isEmpty(memberId)}"、单位名称单元格 v-if="scope.row.companyName"
- 详情弹窗内企业码二维码与「申领名额」区块仅在 activityFeeDetailObj.qrCode 非空时显示

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：15 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 15 个接口全部命中 xhy-api 后端契约，鉴权层级为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，即每个请求都必须携带有效 Bearer Token 才能通过校验；全局 Axios 封装自动注入 shId / branchId 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：先无条件解析 query.auditStatus（与 id 无关）；仅当 this.$route.query.id 非空时（源码 `if (id)`）继续请求活动详情，无 id 时直接跳到第 3 步 → created 中先解析 this.$route.query：auditStatus 非空（!== undefined && !== null && !== ''）且 Number() 不产生 NaN 时写入 this.auditStatus，等于空串时置空串；随后 await activityDetail({shId: this.$getShId()}, id) 请求事项详情，res.errno !== 0 时只 $message.warning(res.errmsg) 且不中断，成功则把 res.data.title 写入 activityName、res.data.suId 写入 suId。（覆盖 `callId`: constant__dashboard__signUpAudit__c001__activityDetail）；结果：页面顶部搜索区被活动名称替换，并得到 suId 作为后续票种查询与列表过滤条件；该请求带 await，第 2、3 步在其完成后才继续。 （证据：`src/views/dashboard/signUp/signUpAudit.vue#L539-L559`, `src/views/dashboard/signUp/signUpAudit.vue#L5-L6`）
2. **[created]** 条件：仅在 $route.query.id 非空且上一步返回的 this.suId 非空时（源码 `if (this.suId) { await this.getFeeListOption(this.suId); }`） → await getFeeListOption(this.suId)：调用 signUpFeeList({shId: this.$getShId(), suId: id})，errno !== 0 时 $message.warning 并放弃赋值；成功时把返回数组按 item.feeType === 0 过滤后写入 signUpFeeListOption。（覆盖 `callId`: constant__dashboard__signUpAudit__c013__signUpFeeList）；结果：「票种」筛选下拉得到只含票种（feeType===0）的选项，并因 suId 非空而显示出来。 （证据：`src/views/dashboard/signUp/signUpAudit.vue#L560-L562`, `src/views/dashboard/signUp/signUpAudit.vue#L989-L997`, `src/views/dashboard/signUp/signUpAudit.vue#L29-L35`）
3. **[created]** 条件：无条件（前两步的 await 完成后执行；无 id 时紧随同步代码执行） → 调用 requestList()：以 shId、page、size、auditStatus ?? null、keyword || null、keyType、suId || null、type || null、feeId || null 组装参数请求 signInfoAuditList，先把 loading 置 true；返回后 errno !== 0 只 warning，成功则对 res.data.list 每项补 index、对 username 执行 decodeURI 后写入 list，res.data.total 写入 total，finally 复位 loading。该调用未加 await，是本页首屏最后发起的请求。（覆盖 `callId`: constant__dashboard__signUpAudit__c004__signInfoAuditList）；结果：xhy-table 渲染报名审核列表（「参会人员」列由 sign-up-user-names 按 signUpUsername/registerCount 渲染），total 驱动底部分页；本次请求失败只提示不阻断页面。 （证据：`src/views/dashboard/signUp/signUpAudit.vue#L565-L565`, `src/views/dashboard/signUp/signUpAudit.vue#L668-L705`, `src/views/dashboard/signUp/signUpAudit.vue#L129-L133`）

## 四、用户核心交互流

### 批量审核报名记录（通过 / 驳回 / 忽略）（`flow_batch_audit`）
- **触发入口**：`表格 #batch 插槽内的「审核」批量按钮` / `@click="clickBatchAudit()"`（`src/views/dashboard/signUp/signUpAudit.vue#L70-L74`）
- **前置条件**：批量入口「审核」位于 xhy-table 的 #batch 批量条内，而 xhy-table 的 showBatch = selectedRows.length && $slots.batch：未勾选任何行时该批量条不渲染、页面上没有「审核」按钮；clickBatchAudit 内 `if (!this.multipleSelection.length) return this.$message.warning('请先选择需要审核的记录！')` 因此在正常 UI 下不可达，属防御性分支；只有 enableSignAudit 或 enableCancelAudit 为真的行可被勾选（:selectable="row => (row.enableSignAudit || row.enableCancelAudit)"）；驳回（auditStatus === -1）必须填写审核备注，否则 $alert('请填写驳回备注信息，防止误操作') 阻断
  1. 条件：无条件（已勾选至少一条记录） → clickBatchAudit() 先清空 this.regReviewNote，再把 batchAuditVis 置 true 打开「批量审核」弹窗，弹窗正文为「您确认要批量审核选中的记录吗？请谨慎操作！」 → 结果：弹窗展示审核备注输入框（maxlength 200）与「通过 / 驳回 / 忽略」三个按钮（均带 v-prevent-re-click 防重复点击）。 （`src/views/dashboard/signUp/signUpAudit.vue#L580-L584`, `src/views/dashboard/signUp/signUpAudit.vue#L375-L395`）
  2. 条件：仅在 auditStatus !== -1，或 auditStatus === -1 且 this.regReviewNote 非空时发起；auditStatus === -1 且未填备注时 $alert 阻断且不发请求 → batchAudit(auditStatus) 先把 multipleSelection 中每行的 requestId 用英文逗号拼成 requestIds，再调用 batchAuditRequest({shId: this.$getShId(), requestIds: ids, auditStatus: auditStatus, note: this.regReviewNote})，其中 auditStatus 取 1 通过 / -1 驳回 / 2 忽略。（`callId`: constant__dashboard__signUpAudit__c002__batchAuditRequest） → 结果：errno === 0 时 $message.success('审核成功')、this.$refs.Table?.clearSelection() 清空勾选并 requestList() 刷新列表；否则 $message.warning(res.errmsg)；业务响应 resolve 时无论 errno 都会把 batchAuditVis 置 false（网络层 reject 时 .then 不执行，弹窗保持打开）。 （`src/views/dashboard/signUp/signUpAudit.vue#L585-L609`, `src/views/dashboard/signUp/signUpAudit.vue#L390-L394`）

### 打开报名详情弹窗并单条审核（通过 / 驳回 / 忽略）（`flow_fee_detail_and_review`）
- **触发入口**：`操作列「审核」或「详情」按钮（文案随行数据切换）` / `@click="feeDetail(scope.row)"，按钮文案 {{ scope.row.enableSignAudit ? '审核' : '详情' }}`（`src/views/dashboard/signUp/signUpAudit.vue#L213-L216`）
- **前置条件**：弹窗标题与底部按钮由 regReviewObj.enableSignAudit 决定：为真时标题「报名审核」并显示「通 过 / 驳 回 / 忽 略」，否则标题「报名详情」只显示「关闭」
  1. 条件：无条件 → feeDetail(row) 把当前行暂存到 this.row，await this.getFeeDetail() 取数完成后才把 activityFeeDetailVis 置 true，打开 1100px 宽、center 居中的报名详情弹窗。 → 结果：弹窗头部在 activityFeeDetailObj.qrCode 非空时展示企业码二维码与申领名额（buyNum），并始终显示已报名人数 activityUsers.length || 0。 （`src/views/dashboard/signUp/signUpAudit.vue#L857-L861`, `src/views/dashboard/signUp/signUpAudit.vue#L232-L246`）
  2. 条件：无条件（feeDetail 内部 await 调用） → getFeeDetail() 先用 FormUtils.getFirstFieldList({formId: this.row.formId}) 取得字段列定义并映射为 activityUsersColumn（补 fieldId、fieldType），再 await signUpUserList({requestId: this.row.requestId})；对响应执行 delete res.detail 后把其余字段写入 activityFeeDetailObj、signUpUsers 写入 activityUsers，并把 regReviewObj 指向当前行、regReviewNote 回填 row.note。（`callId`: constant__dashboard__signUpAudit__c010__signUpUserList） → 结果：弹窗内报名人员表格按表单字段动态生成列：username 列固定左侧并标出报名操作人（el-icon-star-on，v-show="row.id === activityFeeDetailObj.registrationUserId"），其余列交由 field-table-column 渲染，右端固定「详情」列提供「编辑」。 （`src/views/dashboard/signUp/signUpAudit.vue#L863-L878`, `src/views/dashboard/signUp/signUpAudit.vue#L247-L274`）
  3. 条件：分别点击「通 过」handleSignReview(1)、「忽 略」handleSignReview(2)、「驳 回」handleSignReview(0) 时 → handleSignReview(1) 直接 submitSignReview(1)；handleSignReview(2) 先 $confirm('确定要忽略吗？')，确认后 submitSignReview(2)；handleSignReview(0) 先校验 `if (!this.regReviewNote && this.regReviewNote !== 0)` 为真则 $alert('请填写驳回备注信息，防止误操作')，否则 $confirm('是否驳回该会员报名？') 后 submitSignReview(-1)。 → 结果：取消确认弹窗（.catch 分支）不发起任何请求；确认后进入提交步骤。 （`src/views/dashboard/signUp/signUpAudit.vue#L886-L909`, `src/views/dashboard/signUp/signUpAudit.vue#L296-L302`）
  4. 条件：无条件（承上一步确认） → submitSignReview(auditStatus) 调用 signUpAudit({auditStatus: auditStatus, note: this.regReviewNote, requestId: this.regReviewObj.requestId})。（`callId`: constant__dashboard__signUpAudit__c012__signUpAudit） → 结果：$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)；成功时 requestList() 刷新列表；随后清空 regReviewObj、regReviewNote 并把 activityFeeDetailVis 置 false 关闭弹窗。 （`src/views/dashboard/signUp/signUpAudit.vue#L951-L965`）

### 取消报名（含退费提示的二次确认）（`flow_cancel_sign_up`）
- **触发入口**：`操作列「取消报名」` / `@click="cancel(scope.row)"`（`src/views/dashboard/signUp/signUpAudit.vue#L219`）
- **前置条件**：按钮仅在该行 enableCancel 为真且管理员拥有 signUpAudit.cancelSignUp 权限点时显示（v-if="scope.row.enableCancel" 与 v-perm="'signUpAudit.cancelSignUp'"）；必须通过 $confirm('确认取消报名吗？请谨慎操作！' + msg, '提示') 二次确认，点「取消」即终止
  1. 条件：无条件 → cancel(row) 先按金额与支付方式拼退费提示：row.totalFee > 0 时，payType === 1 用「此次报名已收取费用，取消后将发起自动退款！」，否则用「此次报名已收取费用，请稍后前往"财务管理->服务订单"进行退款操作！」；随后 `if (row.payStatus !== 1) msg = ''` 在未支付成功时清空该提示。 → 结果：确认框正文为「确认取消报名吗？请谨慎操作！」加上可能存在的退费提示。 （`src/views/dashboard/signUp/signUpAudit.vue#L808-L817`）
  2. 条件：仅在确认框点击「确定」后 → 调用 cancelRequest({requestId: row.requestId})。（`callId`: constant__dashboard__signUpAudit__c008__cancelRequest） → 结果：$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)，成功时 requestList() 刷新列表；点「取消」时 $confirm 的 rejection 被外层 try/catch 捕获，只 console.error、不发起请求；而 cancelRequest(...).then(...) 未 await、无 .catch，网络层失败不会被该 catch 捕获，将产生未处理 rejection。 （`src/views/dashboard/signUp/signUpAudit.vue#L818-L826`）

### 报名取消审核（通过即取消报名、拒绝则驳回取消申请）（`flow_cancel_audit_review`）
- **触发入口**：`操作列「报名取消审核」` / `@click="auditCancel(scope.row)"`（`src/views/dashboard/signUp/signUpAudit.vue#L218`）
- **前置条件**：按钮仅在 enableCancelAudit 为真且拥有 signUpAudit.cancelAudit 权限点时显示；拒绝（handleCancelAudit(0)）前必须填写审核备注，否则 $alert('请填写驳回备注信息，防止误操作')
  1. 条件：无条件 → auditCancel(row) 把 cancelAuditReviewVis 置 true 打开「报名取消审核」弹窗，同时把 cancelAuditReviewObj 指向当前行、cancelAuditReviewNote 回填 row.note。 → 结果：弹窗展示事项名称、报名人员（cancelAuditReviewObj.jobName 非空时追加括号显示）与审核备注输入框（maxlength 200），底部为「通 过 / 拒 绝」。 （`src/views/dashboard/signUp/signUpAudit.vue#L829-L835`, `src/views/dashboard/signUp/signUpAudit.vue#L349-L373`）
  2. 条件：点击「通 过」（handleCancelAudit(1)） → handleCancelAudit(1) 直接复用 cancel(this.cancelAuditReviewObj) 走取消报名流程，并立即调用 resetCancelReview() 清空弹窗状态。（`callId`: constant__dashboard__signUpAudit__c008__cancelRequest） → 结果：确认后取消该条报名并刷新列表；resetCancelReview 把 cancelAuditReviewVis 置 0、清空 cancelAuditReviewObj 与 cancelAuditReviewNote。 （`src/views/dashboard/signUp/signUpAudit.vue#L917-L922`, `src/views/dashboard/signUp/signUpAudit.vue#L911-L915`）
  3. 条件：点击「拒 绝」（handleCancelAudit(0)）且备注非空、$confirm('是否驳回该会员的取消报名操作？') 已确认 → cancelRefuse(this.cancelAuditReviewObj) → cancelRefuse({note: this.cancelAuditReviewNote, requestId: row.requestId})。（`callId`: constant__dashboard__signUpAudit__c011__cancelRefuse） → 结果：$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)；只有列表刷新受成功判断约束——`if (res.errno === 0) this.requestList()`；resetCancelReview() 紧随其后位于同一个 .then 内、不在成功分支里，因此无论驳回取消申请成功还是失败都会把 cancelAuditReviewVis 置 0 并清空 cancelAuditReviewObj / cancelAuditReviewNote，即失败时弹窗同样关闭、备注同样清空。 （`src/views/dashboard/signUp/signUpAudit.vue#L924-L948`, `src/views/dashboard/signUp/signUpAudit.vue#L942-L947`）

### 查看同单位报名人员信息（`flow_company_users_dialog`）
- **触发入口**：`「提交人单位名称」列中的单位名称（表头带「点击单位名称可查看同单位报名人员」提示图标）` / `@click="showCompanyUsers(scope.row)"`（`src/views/dashboard/signUp/signUpAudit.vue#L123-L126`, `src/views/dashboard/signUp/signUpAudit.vue#L611-L634`）
- **前置条件**：仅在 scope.row.companyName 非空时该名称才渲染为可点击链接（v-if="scope.row.companyName"）
  1. 条件：无条件 → showCompanyUsers(row) 把 companyUserObj 指向当前行、companyUsersPage 重置为 1，先调用 getCompanyUsers()，随后把 companyUserVis 置 true 打开「同单位报名人员信息」弹窗。 → 结果：弹窗按第 1 页数据展示，标题区显示单位名称 companyUserObj.companyName 与已报名人数 companyUsersTotal。 （`src/views/dashboard/signUp/signUpAudit.vue#L635-L640`, `src/views/dashboard/signUp/signUpAudit.vue#L305-L311`）
  2. 条件：无条件 → getCompanyUsers() 请求 getSignUsersByCompanyName({suId: companyUserObj.suId, companyName: companyUserObj.companyName || null, page: companyUsersPage, size: companyUsersSize})。（`callId`: constant__dashboard__signUpAudit__c003__getSignUsersByCompanyName） → 结果：errno !== 0 时只 $message.warning 且不更新列表；成功时把 res.data 整体写入 activityFeeDetailObj、res.data.list || {} 写入 companyUsers、res.data.total || 0 写入 companyUsersTotal。 （`src/views/dashboard/signUp/signUpAudit.vue#L642-L656`）
  3. 条件：弹窗底部分页触发 @current-change 或 @size-change 时 → 同一 getCompanyUsers() 以新的 companyUsersPage / companyUsersSize 再次请求（复用同一接口调用点），并展示列表。 → 结果：按页展示同单位报名人员，状态列按 registrationStatus 映射：-1 待审核、0 已取消、1 已通过、2 待付款。 （`src/views/dashboard/signUp/signUpAudit.vue#L339-L343`, `src/views/dashboard/signUp/signUpAudit.vue#L324-L331`）

### 编辑报名人员的报名表单答案（`flow_edit_signup_answer`）
- **触发入口**：`报名详情弹窗与同单位弹窗「详情」列的「编辑」按钮` / `@click="editUserSignUpDetail(scope.row)"`（`src/views/dashboard/signUp/signUpAudit.vue#L269-L273`, `src/views/dashboard/signUp/signUpAudit.vue#L332-L336`）
- **前置条件**：本页以 edit-form 模式挂载 answer-vis，并把 updateSingleFieldAnsSignUp 作为 :editFieldApi 传入，同时用 :disabledFieldPropertys="['mobile']" 锁定手机号字段只读
  1. 条件：无条件 → editUserSignUpDetail(row) 从 activityFeeDetailObj 解构 formId 与 subjectType，调用 this.$refs.answer.getList({userId: row.userId, recordId: row.id, formId, subjectType})。 → 结果：answer-vis 打开答案编辑界面，逐字段按 updateSingleFieldAnsSignUp 提交修改；其内部接口不属于本页 callId 统计范围。 （`src/views/dashboard/signUp/signUpAudit.vue#L397-L397`, `src/views/dashboard/signUp/signUpAudit.vue#L880-L883`, `src/components/xhyForm/answerVis.vue#L89-L104`）

### 按类别 / 事项 / 状态 / 票种 / 关键词筛选报名列表（`flow_search_and_filter`）
- **触发入口**：`顶部筛选区：类别下拉、事项名称自动补全、状态下拉、票种下拉、关键词输入框` / `@change="_search('type')" / @change="_search" / @input="_search" / fetch-suggestions="searchSubjectName" / @select="selectSubject" / @clear="autocompleteBlur"`（`src/views/dashboard/signUp/signUpAudit.vue#L8-L48`）
- **前置条件**：类别下拉、状态下拉（auditStatus）、票种下拉（feeId）与关键词输入框共用同一个 debounce 800ms 的 _search；票种下拉仅在 suId 非空时出现；若 query.id 已解析出 activityName，整块「类别/事项」搜索区被 v-else 隐藏
  1. 条件：用户改变类别 / 状态 / 票种或输入关键词后（debounce 800ms 结束） → _search(type)：当 type === 'type' 时先清空 suId、subjectName、feeId 与 signUpFeeListOption，随后把 page 重置为 1 并调用 requestList()。（`callId`: constant__dashboard__signUpAudit__c004__signInfoAuditList） → 结果：列表按新筛选条件从第 1 页重新拉取并渲染。 （`src/views/dashboard/signUp/signUpAudit.vue#L706-L715`, `src/views/dashboard/signUp/signUpAudit.vue#L10-L48`）
  2. 条件：在「事项名称」输入框输入或获得焦点时（el-autocomplete 的 fetch-suggestions 回调） → searchSubjectName(title, cb) → await getLastSignInfos(title) → lastSignInfos({shId: this.$getShId(), type: this.type || null, title: title || null})；返回数组每项把 value 设为 title，并在头部 unshift({value: '全部事项', id: 0})，同时写入 lastSignInfoListMap[this.type]。（`callId`: constant__dashboard__signUpAudit__c005__lastSignInfos） → 结果：自动补全候选按当前类别展示历史报名事项，首项固定为「全部事项」；异常时 Promise reject，候选为空。 （`src/views/dashboard/signUp/signUpAudit.vue#L717-L739`）
  3. 条件：点击某个事项候选项（@select="selectSubject"） → selectSubject(item) 把 suId 设为 item.id || ''、feeId 清空；suId 非空时调用 getFeeListOption(suId) 重新拉取票种，否则把 signUpFeeListOption 置空；最后调用 _search()。（`callId`: constant__dashboard__signUpAudit__c013__signUpFeeList） → 结果：票种下拉按所选事项刷新并显示（v-if="suId"），列表按 suId 过滤；选中「全部事项」（id 为 0）时 suId 置空、票种下拉随之隐藏，列表改为不限事项重新拉取——但 requestList 入参中只有 suId / feeId 为空（转 null），auditStatus 仍取当前值（默认 0 待审核），keyword、keyType、type 也照旧参与过滤，拉到的是「不限事项但按审核状态等条件过滤」的列表，并非无条件全量。 （`src/views/dashboard/signUp/signUpAudit.vue#L742-L751`, `src/views/dashboard/signUp/signUpAudit.vue#L29-L35`）
  4. 条件：点击自动补全的清除图标（@clear="autocompleteBlur"） → autocompleteBlur() 先 document.activeElement.blur()，再清空 suId、feeId、signUpFeeListOption，并直接调用 requestList()（不重置页码）。 → 结果：回到不限事项的列表，仅在存在 activityName 时不显示搜索区。 （`src/views/dashboard/signUp/signUpAudit.vue#L981-L987`, `src/views/dashboard/signUp/signUpAudit.vue#L8-L9`）

### 通过「更多功能」下拉导出记录或跳转企业码 / 代金券（`flow_more_actions`）
- **触发入口**：`「更多功能」下拉（选项：代金券、企业码/渠道码、导出审核记录、导出报名记录）` / `@command="handleMoreCommand"`（`src/views/dashboard/signUp/signUpAudit.vue#L54-L64`）
- **前置条件**：handleMoreCommand 按 command 字符串分发：exportSignUpList / exportSignUpDetail / gotoActivityGiven / gotoGoldCoupons
  1. 条件：选择「导出审核记录」（command=exportSignUpList）并在 $confirm('您确定要导出当前搜索的审核列表吗？') 中点确定 → exportSignUpList() 以 shId、auditStatus ?? null、keyword || null、suId || null、type || null、feeId || null 请求 exportSignInfoAuditList。（`callId`: constant__dashboard__signUpAudit__c006__exportSignInfoAuditList） → 结果：errno !== 0 时 $message.warning；res.data 有值时执行 window.location.href = res.data 直接下载导出文件；取消确认框则走 catch 不发起请求。 （`src/views/dashboard/signUp/signUpAudit.vue#L764-L783`）
  2. 条件：选择「导出报名记录」（command=exportSignUpDetail）且 suId 非空、$confirm 富文本提示已确认 → exportSignUpDetail() 先做前置校验 `if (!this.suId) return this.$message.warning('请先选择事项！')`，通过后 $confirm（提示只导出报名成功人数、未通过审核或已取消的人员不会被导出），再调用 exportSignUpUserList({shId: this.$getShId(), suId: this.suId || null})。（`callId`: constant__dashboard__signUpAudit__c007__exportSignUpUserList） → 结果：未选事项时只提示且不发请求；errno !== 0 时 warning；res.data 有值时 window.location.href = res.data 下载。 （`src/views/dashboard/signUp/signUpAudit.vue#L785-L806`）
  3. 条件：选择「企业码/渠道码」（command=gotoActivityGiven） → gotoActivityGiven() → this.$router.push({path: '/activitySet/activityGiven', query: this.suId ? {suId: this.suId || ''} : {}})。 → 结果：跳转到企业码/渠道码页面，已选事项时额外携带 suId 查询参数。 （`src/views/dashboard/signUp/signUpAudit.vue#L659-L666`）
  4. 条件：选择「代金券」（command=gotoGoldCoupons） → gotoGoldCoupons() → this.$router.push({path: '/finance/goldCoupons'})。 → 结果：跳转到代金券管理页 finance__goldCoupons，不携带任何查询参数。 （`src/views/dashboard/signUp/signUpAudit.vue#L759-L763`）

### 行内编辑报名记录备注（`flow_inline_note_edit`）
- **触发入口**：`「备注」列文字 + 编辑图标（el-popover trigger=click）` / `@hide="saveNote(scope)"（展开时 @after-enter 执行 note = scope.row.note）`（`src/views/dashboard/signUp/signUpAudit.vue#L188-L212`）
- **前置条件**：弹层内为 el-input type=textarea、maxlength=20、show-word-limit，输入 v-model.trim 绑定 this.note
  1. 条件：无条件 → 点击备注列展开 popover，@after-enter 把 this.note 初始化为该行的 row.note。 → 结果：备注内容可编辑并可实时看到字数限制。 （`src/views/dashboard/signUp/signUpAudit.vue#L190-L200`）
  2. 条件：弹层关闭（@hide）时 → saveNote({row})：先 `if(!row.hasOwnProperty('note')) row.note = ''`；`if (!row.requestId) { this.note = ''; return; }`；`if (this.note === row.note) { this.note = ''; return; }` 内容未变直接返回；否则调用 updateNote({requestId: row.requestId, note: this.note, shId: this.$getShId()})。（`callId`: constant__dashboard__signUpAudit__c014__updateNote） → 结果：errno !== 0 时 $message.warning；成功时 requestList() 刷新列表并 $message.success('备注已修改')。 （`src/views/dashboard/signUp/signUpAudit.vue#L999-L1020`）

### 查看报名支付金额对应的订单详情（`flow_signup_order_detail`）
- **触发入口**：`「支付金额」列金额文字（{{ scope.row.totalFee ? `${scope.row.totalFee.toFixed(2)} 元` : '0元' }}）` / `@click="dialogSignUpOrder(scope.row)"`（`src/views/dashboard/signUp/signUpAudit.vue#L135-L143`）
- **前置条件**：金额单元格始终可点击（.xhy-link-o 样式）；能否打开抽屉取决于 requestOrder 是否成功返回
  1. 条件：无条件 → dialogSignUpOrder(row) 先 await requestOrder({shId: this.$getShId(), requestId: row.requestId})，errno !== 0 时 $message.warning 并终止；成功则从 res.data 解构 refundFee、totalFee、orderFee、payType、groupDiscountOrder、payId。（`callId`: constant__dashboard__signUpAudit__c015__requestOrder） → 结果：取得订单级金额与支付方式；payId 用于在订单详情里定位订单级支付凭证（报名请求 id 定位不到支付单）。 （`src/views/dashboard/signUp/signUpAudit.vue#L1026-L1031`）
  2. 条件：无条件（承上一步成功） → 先 this.$refs.orderDetail.modifyDetailApi(requestUserDetail) 把订单详情取数接口替换为 requestUserDetail，再 await this.$refs.orderDetail?.openDrawer({id: row.requestId, title: row.title, totalFee: String(totalFee) || '', refundFee: String(refundFee) || '', orderFee: String(orderFee) || '', orderType: 3, payType, groupDiscountOrder, payId, isPayPending: [0,-2].includes(row.payStatus) && row.totalFee && row.totalFee > 0})。 → 结果：订单详情抽屉打开（orderType=3 为报名订单）；isPayPending 仅在 payStatus 属于 [0,-2] 且报名有金额时为真。 （`src/views/dashboard/signUp/signUpAudit.vue#L1033-L1045`, `src/views/dashboard/signUp/signUpAudit.vue#L403-L403`）

### 点击提交人与提交人身份查看成员/用户抽屉（`flow_open_member_user_drawer`）
- **触发入口**：`「提交人」列姓名与「提交人身份」列职务文字` / `@click="drawerOpen({type:'toUser',idObj:{userId: userId}})" / @click="drawerOpen({type:'toMember',idObj:{memberId: memberId}})"`（`src/views/dashboard/signUp/signUpAudit.vue#L100-L109`, `src/views/dashboard/signUp/signUpAudit.vue#L111-L122`）
- **前置条件**：两处文字仅在对应 id 非空时才带可点击样式（:class="{'xhy-link-o':!isEmpty(userId)}" 与 !isEmpty(memberId)）；drawerOpen 由全局混入 commonMixins 提供，对空 id 直接 return
  1. 条件：无条件 → drawerOpen({type, idObj}) 先用 isIdEmpty 校验 userId / memberId / departId，为空即返回；否则在 $nextTick 中按 type 取 this.$refs.userDrawer 或 this.$refs.memberDrawer 并调用其 openDrawer(idObj)；ref 未挂载时 console.warn('The Drawer component is not yet mounted.')。 → 结果：右侧抽屉展示该提交人（用户）或成员详情；memberId === '-1' 的行在「提交人」列显示「秘书处」而非姓名。 （`src/views/dashboard/signUp/signUpAudit.vue#L400-L401`, `src/common/mixins/commonMixins.js#L38-L59`）

### 对公审核（线下对公转账复核）（`flow_corporate_audit`）
- **触发入口**：`操作列「对公审核」` / `@click="feeHandleWidthCorporate(scope.row)"`（`src/views/dashboard/signUp/signUpAudit.vue#L217`）
- **前置条件**：仅在 scope.row.enableOfflineAudit 为真且拥有 signUpAudit.corporateAudit 权限点时显示；该行 pyId 为空时不打开任何弹窗（`if(!row.pyId) return;`）
  1. 条件：无条件（pyId 非空） → feeHandleWidthCorporate(row) 调用 this.$refs.corporateReview.openReview({id: row.pyId, companyName: row.companyName, title: row.title})。 → 结果：打开对公复核弹窗；弹窗内的对公复核接口由 corporate-review-vis 自身发起（3 个内部接口）。 （`src/views/dashboard/signUp/signUpAudit.vue#L967-L970`, `src/views/dashboard/signUp/signUpAudit.vue#L398-L398`）
  2. 条件：对公复核弹窗触发 @cancelVis 时 → closeCorporateVis() 调用 requestList() 重新拉取列表。 → 结果：关闭弹窗后按最新审核结果刷新列表。 （`src/views/dashboard/signUp/signUpAudit.vue#L972-L974`, `src/views/dashboard/signUp/signUpAudit.vue#L398-L398`）

### 编辑报名记录的渠道来源（`flow_edit_channel_source`）
- **触发入口**：`「渠道来源」列右侧编辑图标按钮` / `@click="handleEditShare(scope.row)"`（`src/views/dashboard/signUp/signUpAudit.vue#L159-L166`）
- **前置条件**：单元格先展示 scope.row.channelSource（非空时），编辑图标按钮始终显示
  1. 条件：无条件 → handleEditShare(row) 调用 this.$refs.editChannelSource.open({id: row.requestId})。 → 结果：打开渠道来源编辑弹窗（组件以 :sign-up="true" 模式挂载，内部 1 个接口负责保存）。 （`src/views/dashboard/signUp/signUpAudit.vue#L1022-L1024`, `src/views/dashboard/signUp/signUpAudit.vue#L402-L402`）
  2. 条件：渠道来源编辑成功（组件 @success 事件） → 触发 requestList() 重新拉取列表。 → 结果：列表刷新以呈现最新渠道来源。 （`src/views/dashboard/signUp/signUpAudit.vue#L402-L402`）

### 后台代报名（for-sign-up 共享组件）（`flow_admin_for_sign_up`）
- **触发入口**：`顶部 for-sign-up 共享组件的代报名入口` / `@addSignUpCallBack="requestList"（:prop-subject-id="$route.query.id"、:prop-subject-type="$route.query.id ? 1 : 0"）`（`src/views/dashboard/signUp/signUpAudit.vue#L52-L53`）
- **前置条件**：组件常驻于顶部工具栏；prop-subject-id 取自 $route.query.id，带 id 时 prop-subject-type 传 1
  1. 条件：组件内代报名成功后抛出 addSignUpCallBack → 父页面回调 requestList() 重新请求报名列表。 → 结果：新代报名记录出现在列表中；代报名表单与其 13 个内部接口由 for-sign-up 自行发起，不计入本页 callId。 （`src/views/dashboard/signUp/signUpAudit.vue#L52-L53`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返 回」按钮` / `@click="returnBack()"`（`src/views/dashboard/signUp/signUpAudit.vue#L65`）
- **前置条件**：returnBack 来自本页局部混入 src/common/mixin.js（本页 mixins: [mixin]）
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前页签，再 this.$router.go(-1) 回退到上一页。 → 结果：返回进入本页之前的页面（通常是报名事项列表或上一级页签）。 （`src/common/mixin.js#L422-L426`, `src/views/dashboard/signUp/signUpAudit.vue#L65`）

### 遗留未绑定方法 del 的删除报名记录调用（UI 无入口）（`flow_legacy_unwired_delete`）
- **触发入口**：`无按钮（模板未绑定 del）` / `模板无任何事件绑定到 del(row)：操作列只有 feeDetail / feeHandleWidthCorporate / auditCancel / cancel`（`src/views/dashboard/signUp/signUpAudit.vue#L213-L222`）
- **前置条件**：脚本保留了 del(row) 并调用 deleteSignRequest，但模板无入口，正常 UI 流程不可达
  1. 条件：仅在手动调用实例方法时（正常界面不可达） → del(row) 先 $confirm('确认删除此条记录吗？请谨慎操作！') 二次确认，确认后 await deleteSignRequest({shId: this.$getShId(), requestId: row.requestId})。（`callId`: constant__dashboard__signUpAudit__c009__deleteSignRequest） → 结果：$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)，成功时 requestList() 刷新列表；当前 UI 无按钮触发。 （`src/views/dashboard/signUp/signUpAudit.vue#L837-L854`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__dashboard__signUpAudit__c001__activityDetail` | 初始化 | `GET /admin/activity/{*}/detailV3` | `675ee4dc9551bc3916c62ba16a89e963407f02b37dcd060eae934284721e76fc` | if (id) | `src/views/dashboard/signUp/signUpAudit.vue#L552-L554` |
| `constant__dashboard__signUpAudit__c002__batchAuditRequest` | 通过 | `POST /admin/signUp/batchAuditRequest` | `4b6d3d342e52802efc90326f8842a6db89cc6fedcb54ec180bd6fec41cdac8dc` | if (auditStatus === -1 && !this.regReviewNote && this.regReviewNote !== 0) { // 没有填写备注信息 return this.$ | `src/views/dashboard/signUp/signUpAudit.vue#L594-L599` |
| `constant__dashboard__signUpAudit__c003__getSignUsersByCompanyName` | getCompanyUsers | `GET /admin/signUp/getSignUsersByCompanyName` | `dd3d94b794540b8c106f797da43f241a9f682c792484c848ed669a9b8377a9ce` | - | `src/views/dashboard/signUp/signUpAudit.vue#L650` |
| `constant__dashboard__signUpAudit__c004__signInfoAuditList` | requestList | `GET /admin/signUp/requestList` | `8ace48ac53dbaafa01fdabc5456f54f32b645f45042940c971a9cdd507fe0ca1` | - | `src/views/dashboard/signUp/signUpAudit.vue#L683` |
| `constant__dashboard__signUpAudit__c005__lastSignInfos` | getLastSignInfos | `GET /admin/signUp/lastSignInfos` | `eced35fe19882f2049d979f7af392ddcdf4d97f99bd976a8db63337e2bc0c150` | - | `src/views/dashboard/signUp/signUpAudit.vue#L727` |
| `constant__dashboard__signUpAudit__c006__exportSignInfoAuditList` | exportSignUpList | `GET /admin/signUp/exportRequestList` | `bc68c4ee5aab53e6afb84e4a00c0222cdc80c2295d9b4d6bde8f85090a94cdca` | - | `src/views/dashboard/signUp/signUpAudit.vue#L777` |
| `constant__dashboard__signUpAudit__c007__exportSignUpUserList` | exportSignUpDetail | `GET /admin/signUp/exportSignUpUser` | `105b3a3f57bfc7eeca7c2525e0c4777f2436abb4f9e81026c54a44eecd1dc677` | if (!this.suId) return this.$message.warning('请先选择事项！'); | `src/views/dashboard/signUp/signUpAudit.vue#L800` |
| `constant__dashboard__signUpAudit__c008__cancelRequest` | 取消报名 | `POST /admin/signUp/cancelRequest` | `a0e5ccac210cf6c53131a3813ab6ce93d6c934b36a23d332c1cf6630d74f16cd` | - | `src/views/dashboard/signUp/signUpAudit.vue#L818-L820` |
| `constant__dashboard__signUpAudit__c009__deleteSignRequest` | del | `POST /admin/signUp/deleteSignRequest` | `d6fc882bd7c00b16793ab2e2308aedbaf75d1d6f07c10f4448578e019f2bbd19` | - | `src/views/dashboard/signUp/signUpAudit.vue#L845-L848` |
| `constant__dashboard__signUpAudit__c010__signUpUserList` | 初始化/加载 | `GET /admin/signUp/signUpUserList` | `bf109668515a3b61a8f7358d5999e4262c5994773e5b72d32ede966967b1fb06` | - | `src/views/dashboard/signUp/signUpAudit.vue#L867` |
| `constant__dashboard__signUpAudit__c011__cancelRefuse` | cancelRefuse | `POST /admin/signUp/cancelRefuse` | `a45f56cce73cd91c426c9533aa97d0ef83d428231b42d5941532198fd5136c25` | - | `src/views/dashboard/signUp/signUpAudit.vue#L939-L942` |
| `constant__dashboard__signUpAudit__c012__signUpAudit` | submitSignReview | `POST /admin/signUp/auditRequest` | `12ca2ecdabd0a032d84563ce42368963549ef06b8bdc41e00aae1baa6a095edd` | - | `src/views/dashboard/signUp/signUpAudit.vue#L952-L956` |
| `constant__dashboard__signUpAudit__c013__signUpFeeList` | getFeeListOption | `GET /admin/signUp/feeList` | `2653fe5efaf15a2b1a4270f0bccb8d182b973c894a9dc152725148c54eeea562` | - | `src/views/dashboard/signUp/signUpAudit.vue#L991-L994` |
| `constant__dashboard__signUpAudit__c014__updateNote` | saveNote | `POST /admin/signUp/updateNote` | `b372f70bb974226dfe7a52d26b0dd04e623a6d79fbd71d89f95af9ff54a31c2d` | if (!row.requestId) { this.note = ''; return; } ; if (this.note === row.note) { this.note = ''; return; } | `src/views/dashboard/signUp/signUpAudit.vue#L1011-L1015` |
| `constant__dashboard__signUpAudit__c015__requestOrder` | {{ scope.row.totalFee ? `${scope.row.totalFee.toFixed(2)} 元` | `GET /admin/signUp/requestOrder` | `c57fbcf30481270378106d7f1b0b54291e0b38fee4e2f94961ec4184586a8818` | - | `src/views/dashboard/signUp/signUpAudit.vue#L1027` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__dashboard__signUpAudit__c001__activityDetail` | `<untraceable>` | `title` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/dashboard/signUp/signUpAudit.vue#L557` |
| `constant__dashboard__signUpAudit__c001__activityDetail` | `data.signUpInfo.id` | `suId` | 是 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/dashboard/signUp/signUpAudit.vue#L558`, `src/views/activity/activityList/constants/activityEditConstants.js#L327`, `src/views/activity/activityList/constants/activityEditConstants.js#L343` |
| `constant__dashboard__signUpAudit__c003__getSignUsersByCompanyName` | `data.list` | `list` | 是 | - | `src/views/dashboard/signUp/signUpAudit.vue#L653` |
| `constant__dashboard__signUpAudit__c003__getSignUsersByCompanyName` | `data.total` | `total` | 是 | - | `src/views/dashboard/signUp/signUpAudit.vue#L654` |
| `constant__dashboard__signUpAudit__c004__signInfoAuditList` | `data.list` | `list` | 是 | - | `src/views/dashboard/signUp/signUpAudit.vue#L687` |
| `constant__dashboard__signUpAudit__c004__signInfoAuditList` | `data.total` | `total` | 是 | - | `src/views/dashboard/signUp/signUpAudit.vue#L701` |
| `constant__dashboard__signUpAudit__c010__signUpUserList` | `data.detail` | `detail` | 是 | - | `src/views/dashboard/signUp/signUpAudit.vue#L870` |
| `constant__dashboard__signUpAudit__c010__signUpUserList` | `data.signUpUsers` | `signUpUsers` | 是 | - | `src/views/dashboard/signUp/signUpAudit.vue#L873` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhySignUp__forSignUp`（`src/components/xhySignUp/forSignUp.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhySignUp__signUpUserNames`（`src/components/xhySignUp/signUpUserNames.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
  - `comp__components__vis__corporateReviewVis`（`src/components/vis/corporateReviewVis.vue`，确定性：`conditional`）
  - `comp__components__channelSource__editChannelSource`（`src/components/channelSource/editChannelSource.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__orderDetail`（`src/components/xhyDrawer/orderDetail.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__activityGiven`（参数：无，`src/views/dashboard/signUp/signUpAudit.vue#L660-L665`）
  - `push` → `finance__goldCoupons`（参数：无，`src/views/dashboard/signUp/signUpAudit.vue#L760-L762`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/signUp/batchAuditRequest、/admin/signUp/auditRequest、/admin/signUp/cancelRequest、/admin/signUp/cancelRefuse、/admin/signUp/updateNote`：本页 5 个可达写接口分别落地批量审核、单条审核、取消报名、驳回取消申请与备注修改；每次成功后统一调用 requestList() 刷新列表。另有写接口 deleteSignRequest 只在模板无入口的脚本方法 del 中调用（见 flow_legacy_unwired_delete），不计入本组。（`src/views/dashboard/signUp/signUpAudit.vue#L594-L608`, `src/views/dashboard/signUp/signUpAudit.vue#L939-L964`, `src/views/dashboard/signUp/signUpAudit.vue#L1007-L1019`）
- **[route_navigation]** `activitySet__activityGiven（/activitySet/activityGiven）`：「更多功能 -> 企业码/渠道码」调用 gotoActivityGiven 用 $router.push 跳转，已选事项时携带 query.suId。（`src/views/dashboard/signUp/signUpAudit.vue#L659-L666`, `src/views/dashboard/signUp/signUpAudit.vue#L753-L758`）
- **[route_navigation]** `finance__goldCoupons（/finance/goldCoupons）`：「更多功能 -> 代金券」调用 gotoGoldCoupons 用 $router.push 跳转，不携带查询参数。（`src/views/dashboard/signUp/signUpAudit.vue#L759-L763`）
- **[route_navigation]** `src/common/mixin.js#returnBack（this.$router.go(-1)）`：顶部「返 回」按钮先 $closeTagView() 关闭当前页签，再 $router.go(-1) 返回上一页。（`src/common/mixin.js#L422-L426`, `src/views/dashboard/signUp/signUpAudit.vue#L65`）
- **[file_export]** `/admin/signUp/exportRequestList、/admin/signUp/exportSignUpUser`：两个导出接口成功后执行 window.location.href = res.data，由浏览器直接下载服务端生成的导出文件（审核记录 / 报名记录）。（`src/views/dashboard/signUp/signUpAudit.vue#L777-L779`, `src/views/dashboard/signUp/signUpAudit.vue#L800-L802`）
- **[shared_component_open]** `comp__components__xhySignUp__forSignUp`：顶部常驻 for-sign-up 后台代报名组件（:prop-subject-id 取 $route.query.id），承担 13 个内部接口的代报名流程，成功后经 addSignUpCallBack 回调刷新列表。（`src/views/dashboard/signUp/signUpAudit.vue#L52-L53`）
- **[shared_component_open]** `comp__components__xhyDrawer__orderDetail`：点击支付金额后以 modifyDetailApi(requestUserDetail) 替换取数接口并 openDrawer，打开报名订单详情抽屉（4 个内部接口）。（`src/views/dashboard/signUp/signUpAudit.vue#L1033-L1045`, `src/views/dashboard/signUp/signUpAudit.vue#L403-L403`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：以 edit-form 模式挂载 answer-vis，通过 ref.getList 打开报名表单答案编辑，并把 updateSingleFieldAnsSignUp 作为字段更新接口（组件内部 2 个接口）。（`src/views/dashboard/signUp/signUpAudit.vue#L397-L397`, `src/views/dashboard/signUp/signUpAudit.vue#L880-L883`）
- **[shared_component_open]** `comp__components__vis__corporateReviewVis`：「对公审核」经 ref.openReview 打开对公复核弹窗，弹窗 @cancelVis 后回调 requestList 刷新（组件内部 3 个接口）。（`src/views/dashboard/signUp/signUpAudit.vue#L398-L398`, `src/views/dashboard/signUp/signUpAudit.vue#L967-L974`）
- **[shared_component_open]** `comp__components__channelSource__editChannelSource`：渠道来源列编辑经 ref.open({id: row.requestId}) 打开编辑弹窗，@success 后刷新列表（组件内部 1 个接口）。（`src/views/dashboard/signUp/signUpAudit.vue#L402-L402`, `src/views/dashboard/signUp/signUpAudit.vue#L1022-L1024`）

- **边界/异常**：脚本方法 del(row) 在模板中未绑定（操作列只有 feeDetail、feeHandleWidthCorporate、auditCancel、cancel 四个入口） → deleteSignRequest 这条删除报名记录调用属死代码、UI 无入口不可达，正常操作不会触发；仅保留方法体与 $confirm 逻辑。（`src/views/dashboard/signUp/signUpAudit.vue#L213-L222`, `src/views/dashboard/signUp/signUpAudit.vue#L837-L854`）
- **边界/异常**：脚本方法 answerEditGetList() 在模板中未绑定，answer-vis 只 $emit("close") 事件 → 该方法内的 getFeeDetail() 与 requestList() 不会因组件事件被执行，属未绑定死代码；答案编辑保存后列表与详情不会自动刷新。（`src/views/dashboard/signUp/signUpAudit.vue#L976-L979`, `src/views/dashboard/signUp/signUpAudit.vue#L397-L397`, `src/components/xhyForm/answerVis.vue#L152-L152`）
- **边界/异常**：requestList 返回的 list.length === 0 且 this.page !== 1（例如删除、筛掉最后一页数据后） → 先把 page 减 1 再递归调用 requestList() 重查上一页，避免停留在空页。（`src/views/dashboard/signUp/signUpAudit.vue#L689-L693`）
- **边界/异常**：/admin/activity/{*}/detailV3 返回 errno !== 0（如无权限或事项已删除） → 只 $message.warning(res.errmsg) 并跳过赋值，activityName 与 suId 保持为空：顶部仍显示搜索区、不请求 feeList，最后仍会调用 requestList()；该请求中仅有 suId / feeId（以及此时同样为空的 type、keyword）转 null，auditStatus 仍取当前值（默认 0 待审核；query.auditStatus 显式传空串时则为空串），故拿到的是「不限事项但按审核状态等条件过滤」的列表，而非全量。（`src/views/dashboard/signUp/signUpAudit.vue#L551-L565`）
- **边界/异常**：批量审核点「驳回」时未填写审核备注（未勾选场景经 UI 不可达） → 驳回（auditStatus === -1）且 regReviewNote 为空时以 $alert('请填写驳回备注信息，防止误操作') 阻断，不发起 batchAuditRequest；未勾选时 xhy-table 的 #batch 批量条不渲染，clickBatchAudit 内的「请先选择需要审核的记录！」警告无法经界面触发。（`src/views/dashboard/signUp/signUpAudit.vue#L580-L592`）
- **边界/异常**：「导出报名记录」时未选择事项（this.suId 为空） → 直接 $message.warning('请先选择事项！') 并返回，不弹确认框、不发起 exportSignUpUser 请求。（`src/views/dashboard/signUp/signUpAudit.vue#L785-L787`）
- **边界/异常**：导出接口返回 errno !== 0 或 res.data 为空 → errno !== 0 时 $message.warning(res.errmsg)；res.data 为空时不做 window.location.href 跳转，浏览器不会下载文件。（`src/views/dashboard/signUp/signUpAudit.vue#L777-L779`, `src/views/dashboard/signUp/signUpAudit.vue#L800-L802`）
- **边界/异常**：取消报名时该行 payStatus !== 1（未支付成功） → `if (row.payStatus !== 1) msg = ''` 会清空退费相关提示，确认框只剩「确认取消报名吗？请谨慎操作！」。（`src/views/dashboard/signUp/signUpAudit.vue#L808-L816`）
- **边界/异常**：getSignUsersByCompanyName 返回 errno !== 0（同单位人员查询失败） → 只提示 res.errmsg 就返回，companyUsers / companyUsersTotal 保持上一次的值；另外成功分支会把整段 res.data 写入 activityFeeDetailObj（与报名详情弹窗共用同一对象），可能影响详情弹窗里企业码与申领名额的展示。（`src/views/dashboard/signUp/signUpAudit.vue#L650-L655`, `src/views/dashboard/signUp/signUpAudit.vue#L236-L245`）
- **边界/异常**：备注弹层关闭时 this.note === row.note（内容未改）或该行没有 requestId → saveNote 直接清空 this.note 并 return，不调用 updateNote，避免产生无意义的写请求。（`src/views/dashboard/signUp/signUpAudit.vue#L999-L1010`）
- **边界/异常**：任一 http.get/post 在网络/HTTP 层被 axios 拦截器拒绝 → 除 exportSignUpList / exportSignUpDetail（try 内 await，catch 为空即静默吞掉失败提示）与 del（catch 里 console.error）外，其余调用链（requestList、batchAuditRequest、cancelRequest、cancelRefuse、signUpAudit、updateNote、getCompanyUsers、signUpUserList、requestOrder 等）都只有 .then 没有 .catch：网络失败时 .then 内的提示/刷新/关闭弹窗全部不执行并产生未处理 Promise rejection；created 中 await activityDetail / await getFeeListOption 若 reject 会中断 created，末尾 requestList() 不执行、列表保持空白。（`src/views/dashboard/signUp/signUpAudit.vue#L539-L565`, `src/views/dashboard/signUp/signUpAudit.vue#L683-L704`, `src/views/dashboard/signUp/signUpAudit.vue#L764-L806`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[untraceable_response_transform]**（`refId=constant__dashboard__signUpAudit__d001`）：契约诊断 UNTRACEABLE_RESPONSE_TRANSFORM：/admin/activity/{*}/detailV3 的响应经 flattenActivityDetailVo 展开/重塑，部分字段无法唯一追溯到原始响应路径，已被排除出接口字段覆盖统计；本页实际只消费 res.data.title（activityName）与 res.data.suId 两个字段。（`src/views/dashboard/signUp/signUpAudit.vue#L552-L559`）
- **[conditional_shared_component]**（`refId=None`）：for-sign-up（13 个内部接口）、order-detail（4 个）、corporate-review-vis（3 个）、answer-vis（2 个）、edit-channel-source（1 个）的内部交互与接口未展开在本页切片内；本页只通过 refs 与事件回调（addSignUpCallBack / success / cancelVis）唤起并刷新列表。（`src/views/dashboard/signUp/signUpAudit.vue#L397-L403`, `src/views/dashboard/signUp/signUpAudit.vue#L52-L53`）
- **[runtime_dependent]**（`refId=None`）：详情弹窗的表列由 FormUtils.getFirstFieldList({formId}) 按表单引擎运行时数据决定，$getShId() 还会随宿主环境（普通窗口读 localStorage.shId，consoleH5 iframe 读 minaConsoleIframeShId）返回不同值，故列构成与 shId 取决于运行时环境。（`src/views/dashboard/signUp/signUpAudit.vue#L863-L865`, `src/views/dashboard/signUp/signUpAudit.vue#L552-L554`）
