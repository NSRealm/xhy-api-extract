# `/process/todoList` — 流程管理 > 我的待办

- **`pageId`**：`process__todoList` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/process/todoList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3892-L3899`

## 一、页面概览

「我的待办」页（/process/todoList）位于「流程管理 -> 我的待办」，是协会管理员集中处理各类审批待办（入会、项目申报、文章、证书、专家、任职、积分、会员变更、从业人员、退会、公文发文等）的工作台。左侧菜单显隐由 permission.js 按后端返回的 res.path 重算 meta.hidden 决定，但已登录管理员可直接用 URL 直达，beforeEach 既不按 res.path 也不按 meta.adminPerm 拦截。首屏按 $route.query.messageId 一分为二：有 messageId 时进入「消息关联 OA 待办」模式（GET /admin/message/{*}/detail 只取这 1 条并自动弹详情），否则按待处理/已处理与申请类型调用 getMyTodoNew / getMyDeal 分页拉取列表；列表操作按 processType 分流到 /user/AuditUser、/project/recordAudit、/new/NewsEventsEdit、/expert/auditExpect、/expert/modifyAudit、/user/auditOffer、/user/auditDepartApply、/process/document/edit、/process/practitionerApplyDetail 等页面，或在页内打开证书审核 cert-audit-dialog、会员变更详情 member-change-apply-detail-content，配合审核记录 process-log-vis 与流程审核 process-form-vis 完成审批，并支持批量通过/拒绝、回退与「OA模板」跳转 /process/approvalList。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「流程管理 -> 我的待办」进入 /process/todoList；也可由消息通知以 `?messageId=<消息ID>&messageOpenAt=<时间戳>` 打开（此时顶部出现「当前显示消息关联的 OA 待办」横幅与「返回待办」按钮），已登录管理员亦可直接在地址栏访问该路由。
- **URL 参数**：messageId=消息 ID（computed messageRouteKey 依赖它，决定是否进入「消息关联待办」模式）；messageOpenAt=消息打开时间戳（与 messageId 拼成 `${messageId}:${messageOpenAt || ''}` 作为 messageRouteKey，使同一条消息再次打开也能触发重载）；processType=申请类型筛选值（created 与 watch 中读取，非 undefined 且非空时 Number 化后写入 this.processType）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/todoList`） · 静态隐藏：`False`
- 路由条目挂在 asyncRouterMap 的 /process 父路由（title「流程管理」）下，静态只声明 path/name/component 与 meta.title「我的待办」，未声明 hidden、也未配置 meta.adminPerm（src/router/index.js#L3892-L3899）
- 运行时由 permission.js 的 getAddRoute 按后端返回的角色菜单 res.path 重算 child.meta.hidden：本路由无 meta.adminPerm，走 L44 的 !checkPathExistence(role,'/process','/process/todoList') 分支——后端下发 /process/todoList 时左侧菜单显示、未下发时隐藏；该判定只影响左侧导航展示，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList 白名单内（该名单仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），缺少 shId/adminId/Authorization 任一登录态时 beforeEach 重定向到 /login
- 登录且动态路由已注册后 beforeEach 直接 next() 放行；本路由无 meta.adminPerm，不做管理员级别拦截，也不按后端菜单路径拦截 URL 直达（菜单路径只用于第一层显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「待处理/已处理」单选、申请类型下拉、「数量：{{total}}」、「筛选」按钮整块仅在 !messageRouteKey 时渲染（v-if="!messageRouteKey"）
- 「OA模板」按钮额外受 v-if="checkPathExistence(rolePath,'/process','/process/formList')" 控制：Vuex getter rolePath 中存在 /process 下的 formList 时才显示
- 筛选区仅在 !messageRouteKey && showFilter 时展开；「申请事项」输入框 :disabled="!canSearchApplySubject"（processType 为空串/null/undefined 时禁用，placeholder 变为「请先选择申请类型」）
- 批量操作条仅在 showCertBatchAudit && multipleSelection.length > 0 时出现，showCertBatchAudit = !messageRouteKey && Number(processType) === 4 && todoType === 'processing'；表格勾选列 :selectable="certAuditSelectableRow" 同样返回 showCertBatchAudit
- 表格列按 processingView（!!messageRouteKey || todoType === 'processing'）切换：待处理显示「流程节点」「状态」，已处理显示「审批节点」「操作状态」「审批意见」
- 操作列按 processingView 分支：待处理显示「审核」「审核记录」；已处理显示「查看详情」（v-if="scope.row.processType !== 2"）与「审核记录」；「回退」按钮 v-if="scope.row.processType !== 10 && scope.row.canRollback"
- 消息模式顶部横幅与「返回待办」按钮 v-if="messageRouteKey"，加载异常文案 messageLoadError 在横幅内展示；分页器 v-if="!messageRouteKey"
- 会员变更申请审核弹窗的「通 过」「驳 回」仅在 !changeApplyDetail.onlyLook 时渲染；积分申请详情弹窗的「审 核」仅在 processingView 为真时渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 11 处前端调用点全部命中后端契约（对应 10 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 钩子先于页面自身 created 执行：以 this.$route.fullPath 作为 key 读取 Vuex pageCommonState，并对 data() 中已存在的字段逐项覆盖（pageStateObj[key] ?? 当前值），涉及 page、limit、todoType、processType、searchForm、showFilter。；结果：同名路由上一次离开时缓存的筛选条件与分页状态被恢复；首次进入时 pageCommonState 无该 key，字段保持默认值（page=1、limit=10、todoType='processing'、showFilter=false）。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/process/todoList.vue#L254`）
2. **[created]** 条件：无条件 → 页面 created 在发包前做了三轮参数规整：① 若 !this.messageRouteKey 则登记 needSetDataKeyMixin = ['page','limit','todoType','processType','searchForm','showFilter']（供 pageStateMixin 的 beforeDestroy 写回 Vuex）；② 读取 $route.query.processType，非 undefined 且非空字符串时执行 this.processType = Number(processType)；③ 若 !this.canSearchApplySubject（processType 为空串/null/undefined）则清空 searchForm.applySubject。；结果：本页的角色从 Vuex 取得（mapGetters:rolePath），processType 与「申请事项」筛选被归一化，不会带着被禁用的申请事项条件发请求。 （证据：`src/views/process/todoList.vue#L386-L388`, `src/views/process/todoList.vue#L418-L428`）
3. **[created]** 条件：仅在 $route.query.messageId 为真时 → await this.loadMessageTodo(true)：先 ++this.messageRequest 自增请求序号并置 loading = true、清空 messageLoadError 与列表，再调用 getUserMessageDetail(messageId) 请求 GET /admin/message/{*}/detail（api 用 http.resFn 封装，直接拿到 data 并解构 {todo, oaDetail, formPages}）；随后做竞态/身份校验（request !== this.messageRequest || authorization !== getAuthorization() || messageId !== this.$route.query.messageId 则丢弃结果）后再写列表；openDetail=true 时置 applyObj=oaDetail、messageFormPages=formPages、detailVis=true，await $nextTick 后二次校验并 await this.$refs.answer.getList({onlyGetAnswer: true, formId: oaDetail.formId, recordId: todo.subjectId}) 让共享组件 answer-vis 拉取该申请的表单答案。（覆盖 `callId`: process__todoList__c001__getUserMessageDetail）；结果：消息模式下列表只呈现该消息关联的 1 条 OA 待办（list=[todo]、total=1），并自动弹出「申请详情」弹窗、回填申请表单答案；todo 为空时写 messageLoadError='该事项已处理或当前身份无处理权限'，请求异常时写 '消息关联待办加载失败，请重新打开消息'。 （证据：`src/views/process/todoList.vue#L429`, `src/views/process/todoList.vue#L434-L466`, `src/api/userMessage.js#L19-L21`）
4. **[created]** 条件：仅在 $route.query.messageId 为空时 → await this.getList()：方法首行再判一次 messageId（有值则转 loadMessageTodo()），随后 ++this.messageRequest、记录 getAuthorization()、置 loading=true；用 `let api = this.todoType === 'processing' ? getMyTodoNew : getMyDeal` 动态选择接口，params = {shId: this.$getShId(), page, limit, processType}，再把 searchForm 中值为非 undefined/null 且 String(val).trim() !== '' 的字段追加（applySubject 仅在 canSearchApplySubject 为真时追加），发起 GET /admin/process/getMyTodoNew 或 /admin/process/getMyDeal。（覆盖 `callId`: process__todoList__c006__getMyDeal, process__todoList__c007__getMyTodoNew）；结果：res.errno !== 0 时 warning 提示 res.errmsg 并 return；否则 total = res.count || 0、list = res.list || []，finally 中当 request === this.messageRequest 时复位 loading = false。 （证据：`src/views/process/todoList.vue#L430`, `src/views/process/todoList.vue#L665-L696`, `src/api/process.js#L152-L162`）

## 四、用户核心交互流

### 从消息关联待办返回普通待办列表（`flow_return_from_message`）
- **触发入口**：`「返回待办」按钮（顶部消息横幅内）` / `@click="clearMessageTarget"`（`src/views/process/todoList.vue#L4`）
- **前置条件**：messageRouteKey 为真（URL 带 messageId），顶部 el-alert 横幅渲染
  1. 条件：无条件 → clearMessageTarget 复制当前 query，delete query.messageId 与 query.messageOpenAt，再执行 this.$router.replace({path: this.$route.path, query}) 在同一个路由上去掉消息参数。 → 结果：URL 上的 messageId / messageOpenAt 被移除，computed messageRouteKey 变为空串。 （`src/views/process/todoList.vue#L467-L472`）
  2. 条件：无条件（messageRouteKey 由真变空触发 watch） → watch messageRouteKey 分支：先 ++messageRequest 使在途消息请求失效，并关闭 detailVis、pointDetail.vis、changeApplyDetail.vis、清空 messageFormPages；因 $route.query.messageId 已不存在，转而读取 $route.query.processType（非 undefined 且非空时 Number 回填）并调用 getList() 拉取常规待办。 → 结果：页面退出消息模式，按已恢复的 page/limit/todoType/processType/searchForm 重新加载列表（loadMessageTodo 期间并未清空这些状态）。 （`src/views/process/todoList.vue#L399-L414`）
  3. 条件：无条件 → v-if="messageRouteKey" 的横幅与「返回待办」按钮消失，v-if="!messageRouteKey" 的顶部「待处理/已处理」、申请类型下拉、数量、筛选与 OA模板 区域，以及分页器重新渲染。 → 结果：回到标准「我的待办」视图。 （`src/views/process/todoList.vue#L3-L33`, `src/views/process/todoList.vue#L137-L141`）

### 切换待处理/已处理与申请类型（`flow_change_todo_type`）
- **触发入口**：`待处理 / 已处理（el-radio-group）与申请类型 el-select` / `@change="changeTodoType"`（`src/views/process/todoList.vue#L9-L16`）
- **前置条件**：仅在 !messageRouteKey（非消息模式）时可见可用
  1. 条件：无条件 → changeTodoType 先判断 !canSearchApplySubject，为真时清空 searchForm.applySubject；随后无条件 page = 1、clearCertBatchSelection()（把 multipleSelection 置空并调用 this.$refs.Table?.clearSelection()），最后 getList()。 → 结果：按新的 todoType/processType 重新加载第 1 页列表，勾选态与「已选 N 项」批量条同时清空。 （`src/views/process/todoList.vue#L533-L540`, `src/views/process/todoList.vue#L550-L553`）
  2. 条件：无条件 → computed processingView 随 todoType 切换（!!messageRouteKey || todoType === 'processing'）：待处理视图显示「流程节点」「状态」列与「审核/审核记录」按钮，已处理视图改为「审批节点」「操作状态」「审批意见」列与「查看详情/审核记录」按钮。 → 结果：表格列与操作入口整体切换。 （`src/views/process/todoList.vue#L106-L130`, `src/views/process/todoList.vue#L383-L385`）

### 展开筛选、查询与重置（`flow_filter_search`）
- **触发入口**：`「筛选」/「查询」/「重置」按钮` / `@click="toggleFilter" / @click="handleFilterSearch" / @click="resetFilter"`（`src/views/process/todoList.vue#L21-L25`, `src/views/process/todoList.vue#L77-L78`）
- **前置条件**：仅在 !messageRouteKey 时可用；筛选表单本身 v-if="!messageRouteKey && showFilter"
  1. 条件：无条件 → toggleFilter 执行 this.showFilter = !this.showFilter，展开/收起筛选区，按钮右侧图标在 el-icon-arrow-up 与 el-icon-arrow-down 间切换。 → 结果：筛选表单（单位名称 / 申请事项 / 审批意见 / 申请人 / 手机号）显示或隐藏。 （`src/views/process/todoList.vue#L21-L25`, `src/views/process/todoList.vue#L33-L81`, `src/views/process/todoList.vue#L474-L476`）
  2. 条件：仅在 searchForm.applySubject 非空且 !canSearchApplySubject 时 → handleFilterSearch 直接 warning「请先选择申请类型后再搜索申请事项」并 return，不重置页码也不发包。 → 结果：搜索被拦截。 （`src/views/process/todoList.vue#L478-L481`）
  3. 条件：无条件（上一拦截条件不成立时） → handleFilterSearch 把 page 置 1 后调用 getList()；getList 会把 searchForm 各字段 trim 后非空的值追加进查询参数。 → 结果：按筛选条件重新加载第 1 页数据并刷新 total。 （`src/views/process/todoList.vue#L478-L484`, `src/views/process/todoList.vue#L678-L684`）
  4. 条件：无条件 → resetFilter 把 searchForm 整体重置为空对象（applyUserCompany / applySubject / remark / applyUserName / applyUserMobile 均为 ''），page = 1 后调用 getList()。 → 结果：清空全部筛选并刷新列表。 （`src/views/process/todoList.vue#L486-L496`）

### 分页浏览待办列表（`flow_pagination`）
- **触发入口**：`el-pagination（total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/process/todoList.vue#L137-L141`）
- **前置条件**：分页器 v-if="!messageRouteKey"，消息模式下不渲染
  1. 条件：无条件 → 翻页时 this.page = val 后 getList()；改变每页条数时 this.limit = val、this.page = 1 后 getList()，均以新的 page/limit 重新请求列表接口。 → 结果：表格与 total 刷新为新一页数据。 （`src/views/process/todoList.vue#L697-L706`）

### 处理待办（待处理视图点「审核」按申请类型分流）（`flow_processing_audit`）
- **触发入口**：`操作列「审核」（待处理视图）` / `@click.stop="handleAudit(scope.row)"`（`src/views/process/todoList.vue#L123`）
- **前置条件**：processingView 为真（todoType === 'processing' 或处于消息模式）；row.subjectId 存在；case 0/1/3/5/8/15/16 分支内另有 if (!query.id) return 兜底，case 2/11/12/13 由 detail / openPractitionerApplyDetail 内部判空，case 4 由共享组件 CertAuditDialog.open 判空
  1. 条件：仅在 $route.query.messageId 存在时 → handleAudit 首行直接 return this.loadMessageTodo(true)，重新拉取消息关联待办并打开详情，不做类型分流。（`callId`: process__todoList__c001__getUserMessageDetail） → 结果：停留在当前消息关联待办的申请详情弹窗。 （`src/views/process/todoList.vue#L833`）
  2. 条件：仅在 processType === 0（入会申请）且 query.id 存在时 → this.$router.push({path: '/user/AuditUser', query: {id: row.subjectId}})。 → 结果：跳转入会申请审核页。 （`src/views/process/todoList.vue#L837-L842`）
  3. 条件：仅在 processType === 1（项目申报）且 query.id 存在时 → 先令 query.hasVerify = ['checkMaterial','expertAudit'].includes(row.nodeType)，再 push('/project/recordAudit')。 → 结果：跳到项目申报审核页，hasVerify 决定是否走材料核验节点。 （`src/views/process/todoList.vue#L843-L848`）
  4. 条件：仅在 processType === 2（oa 流程/请假）时 → 调用 detail(row)：row.subjectId 为空直接 return，否则置 applyObj = {}，await getApplyTodoDetail({shId: this.$getShId(), id: row.subjectId}) 请求 GET /admin/process/form/applyDetail，竞态校验后若 res.errno !== 0 则 $message.warning(res.errmsg) 并 return（不打开弹窗），否则 applyObj = res?.data || {}、detailVis = true，并在 $nextTick 内二次校验后调用 this.$refs.answer.getList({onlyGetAnswer: true, formId, subjectType: 18, recordId: row.subjectId}) 让 answer-vis 拉取申请表单答案。（`callId`: process__todoList__c009__getApplyTodoDetail） → 结果：接口成功时页内打开「申请详情」弹窗并展示该 OA 申请的表单内容；errno !== 0 时只 warning 并保持弹窗关闭。 （`src/views/process/todoList.vue#L737-L754`, `src/views/process/todoList.vue#L849-L852`）
  5. 条件：仅在 processType === 3（文章审核）且 query.id 存在时 → 令 query.audit = '1' 后 push('/new/NewsEventsEdit')。 → 结果：跳转文章编辑页以审核态打开。 （`src/views/process/todoList.vue#L853-L858`）
  6. 条件：仅在 processType === 4（证书审核）时 → 调用 openCertAuditDialog(row)：组装 {…row, auditId: row.auditId, processId: row.id, auditStatus: row.processStatus, processUserBo: row.processUserBo || {}} 并 await this.$refs.certAuditDialog.open(certAuditRow)，由共享组件 cert-audit-dialog 预取审核详情并提供通过/驳回。 → 结果：页内弹出证书审核弹窗（内部命中 /admin/cert/auditDetail 与 /admin/cert/certAudit）。 （`src/views/process/todoList.vue#L653-L663`, `src/views/process/todoList.vue#L859-L862`）
  7. 条件：仅在 processType === 5（专家申请）且 query.id 存在时 → 令 query.applyStatus = 0、query.onlyLook = 0 后 push('/expert/auditExpect')。 → 结果：跳到专家申请审核页（可审核态）。 （`src/views/process/todoList.vue#L863-L869`）
  8. 条件：仅在 processType === 6（专家信息修改）时 → push('/expert/modifyAudit')，不携带 query。 → 结果：跳到专家修改审核页。 （`src/views/process/todoList.vue#L870-L873`）
  9. 条件：仅在 processType === 8（任职申请）且 query.id 存在时 → push({path: '/user/auditOffer', query: {id: row.subjectId}})。 → 结果：跳转任职申请审核页。 （`src/views/process/todoList.vue#L874-L878`）
  10. 条件：仅在 processType === 9（积分申请）时 → 调用 pointDetailClick(row)：await pointApplyInfo({shId: this.$getShId(), applyId: row.subjectId}) 请求 GET /admin/point/applyInfo（resFn 直接返回 data），竞态校验后用 $set 把 applyUserName/content/createTime/eventTime/evidenceList（res.evidence?.split(',') || []）/point 写入 pointDetail 并 pointDetail.vis = true，再对非图片附件异步调用 getFileNameByUrlMixin 取文件名写入 fileNameMap。（`callId`: process__todoList__c008__pointApplyInfo） → 结果：页内打开「积分申请详情」弹窗，展示积分事项、预计加分与证明材料。 （`src/views/process/todoList.vue#L711-L735`, `src/views/process/todoList.vue#L879-L882`）
  11. 条件：仅在 processType === 10（会员变更申请）时 → 调用 changeApplyDetailClick(row)（onlyLook 默认 false）：先置 changeApplyDetail.loading/vis = true、onlyLook = false 并清空 changeApplyAuditRemark，await getChangeApplyDetail({shId: this.$getShId(), applyId: row.subjectId}) 请求 GET /admin/changeApply/detail；errno !== 0 时 warning 提示并关闭弹窗；成功则把 beforeInfoData/afterInfoData/changeType/attachUrl/applyScanResource/processId/createTime 及行上的 applyUserName 写入 changeApplyDetail。（`callId`: process__todoList__c010__getChangeApplyDetail） → 结果：页内打开「会员变更申请审核」弹窗，只读渲染变更前后内容并显示审核意见输入框与「通 过 / 驳 回」。 （`src/views/process/todoList.vue#L911-L952`, `src/views/process/todoList.vue#L883-L886`）
  12. 条件：仅在 processType 为 11 / 12 / 13（从业人员注册登记、离职、变更执业机构）时 → 调用 openPractitionerApplyDetail(row)：row.subjectId 为空直接 return，否则 push({path: '/process/practitionerApplyDetail', query: {applyId: row.subjectId}})。 → 结果：跳到从业人员申请详情页（携带 applyId）。 （`src/views/process/todoList.vue#L756-L762`, `src/views/process/todoList.vue#L887-L892`）
  13. 条件：仅在 processType === 15（退会申请）且 query.id 存在时 → push({path: '/user/auditDepartApply', query: {id: row.subjectId}})。 → 结果：跳转退会申请审核页。 （`src/views/process/todoList.vue#L893-L897`）
  14. 条件：仅在 processType === 16（公文发文）且 query.id 存在时 → 令 query.processId = row.id 后 push({path: '/process/document/edit', query})，审批弹窗在统一查看页内完成。 → 结果：跳转公文发文查看/审批页（id 为公文 subjectId，processId 用于查节点链与审核记录）。 （`src/views/process/todoList.vue#L898-L905`）
  15. 条件：仅在 processType 不匹配上述任何 case（default）时 → switch 走 default 直接 break，既不跳转也不提示。 → 结果：点击「审核」无任何响应。 （`src/views/process/todoList.vue#L906-L908`）

### 查看已处理待办详情（已处理视图点「查看详情」）（`flow_processed_view_detail`）
- **触发入口**：`操作列「查看详情」（已处理视图）` / `@click.stop="checkDetail(scope.row)"`（`src/views/process/todoList.vue#L128`）
- **前置条件**：!processingView（已处理视图）；scope.row.processType !== 2（按钮 v-if）；row.subjectId 非空（方法内 if (!id) return 兜底）
  1. 条件：仅在 processType === 0 时 → push({path: '/user/AuditUser', query: {id, onlyLook: 1}})。 → 结果：以只读方式打开入会申请审核页。 （`src/views/process/todoList.vue#L771-L779`）
  2. 条件：仅在 processType === 1 时 → push({path: '/project/recordAudit?hasVerify=false', query: {id}})。 → 结果：以 hasVerify=false 打开项目申报记录页。 （`src/views/process/todoList.vue#L780-L783`）
  3. 条件：仅在 processType === 3 时 → push({path: '/new/NewsEventsEdit', query: {id, audit: ''}})。 → 结果：以空 audit 标记打开文章编辑页。 （`src/views/process/todoList.vue#L784-L787`）
  4. 条件：仅在 processType === 4 时 → 同「审核」路径调用 openCertAuditDialog(row)，打开共享组件 cert-audit-dialog 展示证书审核记录。 → 结果：页内弹出证书审核弹窗。 （`src/views/process/todoList.vue#L788-L791`）
  5. 条件：仅在 processType === 5 时 → push({path: '/expert/auditExpect', query: {id, applyStatus: 0, onlyLook: 1}})。 → 结果：以只读态打开专家申请审核页。 （`src/views/process/todoList.vue#L792-L795`）
  6. 条件：仅在 processType === 6 时 → push('/expert/modifyAudit')，不携带 query。 → 结果：打开专家修改审核页。 （`src/views/process/todoList.vue#L796-L799`）
  7. 条件：仅在 processType === 8 时 → push({path: '/user/auditOffer', query: {id, onlyLook: 1}})。 → 结果：以只读态打开任职申请页。 （`src/views/process/todoList.vue#L800-L803`）
  8. 条件：仅在 processType === 9 时 → 调用 pointDetailClick(row) 打开积分申请详情弹窗（GET /admin/point/applyInfo）。（`callId`: process__todoList__c008__pointApplyInfo） → 结果：页内展示积分申请详情。 （`src/views/process/todoList.vue#L804-L807`）
  9. 条件：仅在 processType === 10 时 → 调用 changeApplyDetailClick(row, true)：只读打开会员变更申请详情（onlyLook = true 时隐藏「通 过 / 驳 回」与审核意见输入），请求 GET /admin/changeApply/detail。（`callId`: process__todoList__c010__getChangeApplyDetail） → 结果：弹窗以只读方式展示会员变更前后内容。 （`src/views/process/todoList.vue#L808-L811`, `src/views/process/todoList.vue#L212-L224`）
  10. 条件：仅在 processType 为 11 / 12 / 13 时 → 调用 openPractitionerApplyDetail(row) 跳转 /process/practitionerApplyDetail（query.applyId = row.subjectId）。 → 结果：跳到从业人员申请详情页。 （`src/views/process/todoList.vue#L812-L817`）
  11. 条件：仅在 processType === 15 时 → push({path: '/user/auditDepartApply', query: {id, onlyLook: 1}})。 → 结果：以只读态打开退会申请页。 （`src/views/process/todoList.vue#L818-L821`）
  12. 条件：仅在 processType === 16 时 → push({path: '/process/document/edit', query: {id, processId: row.id}})。 → 结果：打开公文发文查看页（携带公文 id 与流程 processId）。 （`src/views/process/todoList.vue#L822-L825`）
  13. 条件：仅在 processType 未匹配任何 case（default）时 → switch 走 default 直接 break，无跳转。 → 结果：点击「查看详情」无响应（OA 类型 2 本身已被 v-if 隐藏按钮）。 （`src/views/process/todoList.vue#L826-L828`）

### 批量通过所选证书待办（`flow_cert_batch_pass`）
- **触发入口**：`「批量通过」按钮（批量操作条内）` / `@click="batchPass"`（`src/views/process/todoList.vue#L85`）
- **前置条件**：showCertBatchAudit 为真：!messageRouteKey && Number(processType) === 4 && todoType === 'processing'；批量操作条 v-if="showCertBatchAudit && multipleSelection.length > 0"；按钮带 v-prevent-re-click 指令防重复点击
  1. 条件：仅在 multipleSelection.length === 0 时 → warning「请先勾选要通过的证书」并 return。 → 结果：不发起请求。 （`src/views/process/todoList.vue#L556`）
  2. 条件：仅在 processIds（勾选行 id 经 filter(Boolean) 后 join(',')）为空时 → warning「所选记录缺少审核信息，无法批量通过」并 return。 → 结果：不发起请求。 （`src/views/process/todoList.vue#L557-L558`）
  3. 条件：无条件 → await this.$confirm('确定要批量通过选中的证书吗？', '提示', {type: 'warning'}) 二次确认；用户取消时 reject 被 catch 捕获并直接 return。 → 结果：未确认则不提交。 （`src/views/process/todoList.vue#L559-L563`）
  4. 条件：仅在二次确认后 → 调用 batchAudit({processIds, auditStatus: 1}) 请求 POST /admin/cert/batchAudit；res.errno === 0 时 success「批量通过成功」、clearCertBatchSelection()、handleCertAuditSuccess()（清空 certAuditRecordMap、清空勾选并 getList()），否则 warning(res.errmsg || '批量通过失败')。（`callId`: process__todoList__c003__batchAudit） → 结果：批量通过成功后批量条消失、勾选清空、列表按当前筛选重新加载。 （`src/views/process/todoList.vue#L564-L571`, `src/views/process/todoList.vue#L611-L615`）

### 批量拒绝所选证书待办（需填写拒绝理由）（`flow_cert_batch_reject`）
- **触发入口**：`「批量拒绝」按钮（批量操作条内）` / `@click="batchReject"`（`src/views/process/todoList.vue#L86`）
- **前置条件**：showCertBatchAudit 为真且 multipleSelection.length > 0；按钮带 v-prevent-re-click 指令
  1. 条件：仅在 multipleSelection.length === 0 时 → warning「请先勾选要拒绝的证书」并 return。 → 结果：不发起请求。 （`src/views/process/todoList.vue#L575`）
  2. 条件：仅在 processIds 为空时 → warning「所选记录缺少审核信息，无法批量拒绝」并 return。 → 结果：不发起请求。 （`src/views/process/todoList.vue#L576-L577`）
  3. 条件：无条件 → await this.$confirm('确定要批量拒绝选中的证书吗？') 后进入 while (!rejectReason.trim()) 循环，逐次 await this.$prompt('请输入拒绝理由', '批量拒绝', {inputType: 'textarea'}) 取 value；仍为空则 warning「拒绝理由不能为空！」再次循环；任一确认框被取消都会 reject 并进入 catch 直接 return。 → 结果：拿到非空的拒绝理由才会继续提交。 （`src/views/process/todoList.vue#L578-L592`）
  4. 条件：仅在确认且有拒绝理由后 → 调用 batchAudit({processIds, auditStatus: -1, rejectReason}) 请求 POST /admin/cert/batchAudit；errno === 0 时 success「批量拒绝成功」、clearCertBatchSelection()、handleCertAuditSuccess()，否则 warning(res.errmsg || '批量拒绝失败')。（`callId`: process__todoList__c004__batchAudit） → 结果：批量拒绝成功并刷新列表。 （`src/views/process/todoList.vue#L593-L600`）

### 回退流程（`flow_rollback_process`）
- **触发入口**：`操作列「回退」按钮` / `@click.stop="rollback(scope.row)"`（`src/views/process/todoList.vue#L132`）
- **前置条件**：scope.row.processType !== 10 && scope.row.canRollback（按钮 v-if）
  1. 条件：无条件 → await this.$confirm('确定回退该流程吗？请谨慎操作！', '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'})；用户取消时 Promise reject 被外层 catch 捕获，只 console.error('操作失败:', error)，不发起接口请求。 → 结果：未确认则流程不变。 （`src/views/process/todoList.vue#L502-L508`, `src/views/process/todoList.vue#L522-L524`）
  2. 条件：仅在二次确认后 → await rollbackProcess({shId: this.$getShId(), processId: row.id, adminId: this.$getAdminId()}) 请求 POST /admin/process/rollback（api 用 resFn 封装，成功时返回 data）。（`callId`: process__todoList__c002__rollbackProcess） → 结果：流程回退到上一节点。 （`src/views/process/todoList.vue#L509-L513`, `src/api/process.js#L345-L347`）
  3. 条件：无条件（回退请求成功后） → 立即弹出成功提示框 this.$confirm('回退成功，可前往待处理对回退记录进行操作！', '提示', {confirmButtonText: '我知道了', showCancelButton: false, showClose: false, type: 'success'})（未 await），并调用 getList() 刷新列表。 → 结果：提示回退成功并刷新当前待办列表。 （`src/views/process/todoList.vue#L515-L521`）

### 查看审核记录（`flow_show_process_log`）
- **触发入口**：`操作列「审核记录」按钮` / `@click.stop="showProcessLog(scope.row.id)"`（`src/views/process/todoList.vue#L124`, `src/views/process/todoList.vue#L129`）
- **前置条件**：row.id 非空（方法内 if (!processId) return 兜底）；待处理与已处理两种视图都提供该按钮
  1. 条件：仅在 processId 非空时 → 调用 this.$refs['processLogVis'].showProcessLog(processId)，由共享组件 process-log-vis 拉取并展示该流程的节点与审批日志（组件内部含 exportProcessLog2Doc 导出能力）。 → 结果：页内打开审核记录视图。 （`src/views/process/todoList.vue#L764-L768`, `src/views/process/todoList.vue#L203`）

### 在「申请详情」弹窗内发起流程审核或返回（`flow_apply_detail_audit`）
- **触发入口**：`「审 核」/「返 回」按钮（申请详情弹窗底部）` / `@click="clickAudit()" / @click="detailVis = false"`（`src/views/process/todoList.vue#L160-L161`）
- **前置条件**：detailVis 为真（弹窗由 loadMessageTodo(openDetail=true) 或 detail(row) 打开）
  1. 条件：仅在 this.applyObj?.processUserBo?.processId 存在时 → clickAudit 调用 this.$refs['processFormVis'].init(this.applyObj?.processUserBo || {})，由共享组件 process-form-vis 打开流程审核弹窗并提交审核。 → 结果：进入自定义审批流程的审核弹窗。 （`src/views/process/todoList.vue#L617-L620`）
  2. 条件：仅在缺少 processUserBo.processId 时 → clickAudit 首行直接 return，点「审 核」无任何反应（该申请未绑定自定义审批流程）。 → 结果：不打开审核弹窗。 （`src/views/process/todoList.vue#L618`）
  3. 条件：无条件 → 点「返 回」把 detailVis 置 false 关闭申请详情弹窗；积分申请详情弹窗内的「关 闭」同理把 pointDetail.vis 置 false。 → 结果：弹窗关闭，列表保留当前筛选与页码。 （`src/views/process/todoList.vue#L161`, `src/views/process/todoList.vue#L198`）

### 流程审核完成后刷新待办（`flow_process_form_finish`）
- **触发入口**：`process-form-vis 组件抛出的 processFormFinishSave 事件` / `@processFormFinishSave="processFormFinishSave"`（`src/views/process/todoList.vue#L202`）
- **前置条件**：共享组件 process-form-vis 内完成审核并回传 status
  1. 条件：仅在 status 为真时 → processFormFinishSave 调用 getList() 重新拉取列表，并把 detailVis 与 pointDetail.vis 置 false 关闭相关弹窗。 → 结果：审核结果落到列表，详情弹窗关闭；status 为假时不做任何处理。 （`src/views/process/todoList.vue#L604-L609`）

### 会员变更申请弹窗内「通过 / 驳回」（`flow_change_apply_audit`）
- **触发入口**：`「通 过」/「驳 回」按钮（会员变更申请审核弹窗底部）` / `@click="handleChangeApplyAudit(1)" / "handleChangeApplyAudit(-1)"`（`src/views/process/todoList.vue#L220-L221`）
- **前置条件**：changeApplyDetail.vis 为真（processType === 10 的分支打开）；!changeApplyDetail.onlyLook（只读态不渲染这两个按钮）；按钮带 v-prevent-re-click 指令
  1. 条件：仅在 auditStatus === -1 且 changeApplyAuditRemark 为空时 → warning「请填写审核意见！」并 return。 → 结果：驳回被拦截，不发起请求。 （`src/views/process/todoList.vue#L956-L958`）
  2. 条件：仅在 changeApplyDetail.processId 为空时 → warning「流程信息异常」并 return。 → 结果：审核被拦截，不发起请求。 （`src/views/process/todoList.vue#L960-L963`）
  3. 条件：无条件（上述校验通过后） → 组装 {shId: this.$getShId(), userId: this.$getAdminId(), auditRemark: changeApplyAuditRemark, auditStatus, processId} 并 await auditProcess(params) 请求 POST /admin/process/audit；随后按 res.errno === 0 用 success 或 warning 弹出 res.errmsg，成功时把 changeApplyDetail.vis 置 false 并调用 getList()。（`callId`: process__todoList__c011__auditProcess） → 结果：会员变更申请审核通过/驳回后弹窗关闭、列表刷新。 （`src/views/process/todoList.vue#L965-L980`, `src/api/process.js#L232-L234`）
  4. 条件：仅在请求抛错时 → catch 中 console.error('审核失败:', error) 并 $message.error('审核操作失败')。 → 结果：弹窗保持打开，列表不刷新。 （`src/views/process/todoList.vue#L981-L984`）

### 点击申请人姓名打开用户详情抽屉（`flow_apply_user_drawer`）
- **触发入口**：`申请人姓名（表格「申请人」列）` / `@click="applyUser && drawerOpen({type:'toUser',idObj:{userId:applyUser}})"`（`src/views/process/todoList.vue#L98`）
- **前置条件**：row.applyUser 非空（为空时该单元格不带 xhy-link-o 样式且点击不触发）
  1. 条件：仅在 applyUser 非空时 → 调用全局 mixin（commonMixins）的 drawerOpen({type:'toUser', idObj:{userId: applyUser}})：先校验 userId 非空，再在 $nextTick 中取 this.$refs.userDrawer 并执行 drawerRef.openDrawer(idObj)。 → 结果：页内滑出用户详情抽屉（模板 L205 的 <user-drawer ref="userDrawer">）。 （`src/views/process/todoList.vue#L98`, `src/views/process/todoList.vue#L205`, `src/common/mixins/commonMixins.js#L38-L59`）

### 跳转 OA 模板列表（`flow_goto_approval_list`）
- **触发入口**：`「OA模板」按钮` / `@click="gotoApprovalList"`（`src/views/process/todoList.vue#L26-L28`）
- **前置条件**：!messageRouteKey（顶部工具条整体 v-if）；checkPathExistence(rolePath,'/process','/process/formList') 为真，即 Vuex getter rolePath 的 /process 子菜单含 formList，否则按钮不渲染
  1. 条件：无条件 → gotoApprovalList 执行 this.$router.push({path: '/process/approvalList'}) 跳转 OA 模板列表页。 → 结果：离开本页进入 /process/approvalList。 （`src/views/process/todoList.vue#L26-L28`, `src/views/process/todoList.vue#L707-L709`）

### 保留的未绑定方法 getCertAuditRowBySubjectId（按 subjectId 预取证书审核记录）（`legacy_unwired_cert_audit_row`）
- **触发入口**：`无模板触发入口（脚本残留方法）` / `methods.getCertAuditRowBySubjectId（模板未绑定）`（`src/views/process/todoList.vue#L622-L651`）
- **前置条件**：本页脚本与模板均无任何调用点（无 @click / 生命周期 / 其他方法引用），属未绑定死代码
  1. 条件：仅在外部手动调用 getCertAuditRowBySubjectId(subjectId) 时 → 先判空 subjectId（为空 return null），命中 this.certAuditRecordMap[subjectId] 缓存则直接返回；否则调用 getAuditList({shId: this.$getShId(), page: 1, size: 2000, auditStatus: ''}) 请求 GET /admin/cert/auditList，errno !== 0 时 warning 并 return null，成功则按 item.subjectId 建索引写入 certAuditRecordMap 并返回该 subjectId 的记录。（`callId`: process__todoList__c005__getAuditList） → 结果：当前模板无入口，正常 UI 交互不会触发；若被调用会一次性拉取 2000 条证书审核记录并在本地建 subjectId 索引。 （`src/views/process/todoList.vue#L622-L651`, `src/api/cert.js#L234-L236`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__todoList__c001__getUserMessageDetail` | loadMessageTodo | `GET /admin/message/{*}/detail` | `d12de489c25901796f35b511d922eee7cd3c8343383d06a8694595542012ba51` | - | `src/views/process/todoList.vue#L444` |
| `process__todoList__c002__rollbackProcess` | 回退 | `POST /admin/process/rollback` | `e407f0ced3e410c54132ced4aff4fd75cd51de27a70bd2d889264ae9df8dc4e6` | - | `src/views/process/todoList.vue#L509-L513` |
| `process__todoList__c003__batchAudit` | 批量通过 | `POST /admin/cert/batchAudit` | `aa45af5e97bc412bff8b0929b765ca39b24939b5ba204b21eee23b0d92ce495b` | if (this.multipleSelection.length === 0) return this.$message.warning('请先勾选要通过的证书'); ; if (!processIds) return this.$message.warning('所选记录缺少审核信息，无法批量通过'); | `src/views/process/todoList.vue#L564` |
| `process__todoList__c004__batchAudit` | 批量拒绝 | `POST /admin/cert/batchAudit` | `aa45af5e97bc412bff8b0929b765ca39b24939b5ba204b21eee23b0d92ce495b` | if (!processIds) return this.$message.warning('所选记录缺少审核信息，无法批量拒绝'); | `src/views/process/todoList.vue#L593` |
| `process__todoList__c005__getAuditList` | getCertAuditRowBySubjectId | `GET /admin/cert/auditList` | `1bf6fab851adcb11e8d7536167eabc21bdfbf00212db0f6924d9f3d5ab50d3cc` | if (!subjectId) { return null; } ; if (this.certAuditRecordMap[subjectId]) { return this.certAuditRecordMap[subjectId]; } | `src/views/process/todoList.vue#L630-L635` |
| `process__todoList__c006__getMyDeal` | 初始化/加载 | `GET /admin/process/getMyDeal` | `a250dacad07fa6fb1dbe1e4c8609bd34e5f31bde40657db7205e0f83468bdd3c` | else of if (this.todoType === 'processing') | `src/views/process/todoList.vue#L687` |
| `process__todoList__c007__getMyTodoNew` | 初始化/加载 | `GET /admin/process/getMyTodoNew` | `2b0878437f6d1055dc5ff402849f9c60f26813e1be86b7bb7d4ef1eaa3bd417d` | if (this.todoType === 'processing') | `src/views/process/todoList.vue#L687` |
| `process__todoList__c008__pointApplyInfo` | pointDetailClick | `GET /admin/point/applyInfo` | `24510810dcf65931ff007c97eda69dc8457296616dea1b83bd83cf2ee8fab945` | - | `src/views/process/todoList.vue#L715-L718` |
| `process__todoList__c009__getApplyTodoDetail` | detail | `GET /admin/process/form/applyDetail` | `0073622d4c4e6fe24b4b4f5fb0bfb8c8aca79e3cd2e19f96009408f35732e3a8` | if(!row.subjectId) return; | `src/views/process/todoList.vue#L742-L745` |
| `process__todoList__c010__getChangeApplyDetail` | changeApplyDetailClick | `GET /admin/changeApply/detail` | `89b62ddd2cc5b76851e5d5a11a3f49414de454255736080fa79f537cd513c83e` | - | `src/views/process/todoList.vue#L921-L924` |
| `process__todoList__c011__auditProcess` | 通 过 | `POST /admin/process/audit` | `ffd617feb679f7cdd2ad4bf7fb23a60ec6dc34c6e1ff786c225c836250d934fc` | if (auditStatus === -1 && !this.changeApplyAuditRemark) { return this.$message.warning('请填写审核意见！'); } ; if (!processId) { return this.$message.warning('流程信息异常'); } | `src/views/process/todoList.vue#L974` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__todoList__c005__getAuditList` | `data.list` | `list` | 是 | - | `src/views/process/todoList.vue#L642` |
| `process__todoList__c006__getMyDeal` | `data.count` | `count` | 是 | - | `src/views/process/todoList.vue#L691` |
| `process__todoList__c006__getMyDeal` | `data.list` | `list` | 是 | - | `src/views/process/todoList.vue#L692` |
| `process__todoList__c007__getMyTodoNew` | `data.count` | `count` | 是 | - | `src/views/process/todoList.vue#L691` |
| `process__todoList__c007__getMyTodoNew` | `data.list` | `list` | 是 | - | `src/views/process/todoList.vue#L692` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__certComponents__CertAuditDialog`（`src/components/certComponents/CertAuditDialog.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberView__memberChangeApplyDetailContent`（`src/components/aboutMember/memberView/memberChangeApplyDetailContent.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `replace` → `this.$route.path`（参数：无，`src/views/process/todoList.vue#L471`）
  - `push` → `process__approvalList`（参数：无，`src/views/process/todoList.vue#L708`）
  - `push` → `process__practitionerApplyDetail`（参数：applyId，`src/views/process/todoList.vue#L758-L761`）
  - `push` → `user__AuditUser`（参数：id, onlyLook，`src/views/process/todoList.vue#L778`）
  - `push` → `project__recordAudit`（参数：id，`src/views/process/todoList.vue#L782`）
  - `push` → `new__NewsEventsEdit`（参数：id, audit，`src/views/process/todoList.vue#L786`）
  - `push` → `expert__auditExpect`（参数：id, applyStatus, onlyLook，`src/views/process/todoList.vue#L794`）
  - `push` → `expert__modifyAudit`（参数：无，`src/views/process/todoList.vue#L798`）
  - `push` → `user__auditOffer`（参数：id, onlyLook，`src/views/process/todoList.vue#L802`）
  - `push` → `user__auditDepartApply`（参数：id, onlyLook，`src/views/process/todoList.vue#L820`）
  - `push` → `process__document__edit`（参数：id, processId，`src/views/process/todoList.vue#L824`）
  - `push` → `user__AuditUser`（参数：id，`src/views/process/todoList.vue#L841`）
  - `push` → `project__recordAudit`（参数：id, hasVerify，`src/views/process/todoList.vue#L847`）
  - `push` → `new__NewsEventsEdit`（参数：id, hasVerify, audit，`src/views/process/todoList.vue#L857`）
  - `push` → `expert__auditExpect`（参数：id, hasVerify, audit, applyStatus, onlyLook，`src/views/process/todoList.vue#L868`）
  - `push` → `expert__modifyAudit`（参数：无，`src/views/process/todoList.vue#L872`）
  - `push` → `user__auditOffer`（参数：id, hasVerify, audit, applyStatus, onlyLook，`src/views/process/todoList.vue#L877`）
  - `push` → `user__auditDepartApply`（参数：id, hasVerify, audit, applyStatus, onlyLook，`src/views/process/todoList.vue#L896`）
  - `push` → `process__document__edit`（参数：id, hasVerify, audit, applyStatus, onlyLook, processId，`src/views/process/todoList.vue#L904`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__answerVis`：「申请详情」弹窗内挂载 answer-vis（:subject-id="applyObj.subjectId"、:subject-type="18"、:supplied-form-pages="messageFormPages"、:key="messageRouteKey"），由父页在 loadMessageTodo / detail 之后调用其 getList({onlyGetAnswer: true, formId, recordId}) 拉取申请表单答案。（`src/views/process/todoList.vue#L157`, `src/views/process/todoList.vue#L458`, `src/views/process/todoList.vue#L752`）
- **[shared_component_open]** `comp__components__declaration__processFormVis`：页面常驻挂载 process-form-vis（:key=`form-${messageRouteKey}`），clickAudit 调用其 init(processUserBo) 打开流程审核弹窗，审核完成后经 @processFormFinishSave 回调刷新列表。（`src/views/process/todoList.vue#L202`, `src/views/process/todoList.vue#L617-L620`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：页面常驻挂载 process-log-vis（:key=`log-${messageRouteKey}`），showProcessLog(processId) 打开审核记录，组件内部另含 exportProcessLog2Doc 导出能力。（`src/views/process/todoList.vue#L203`, `src/views/process/todoList.vue#L764-L768`）
- **[shared_component_open]** `comp__components__certComponents__CertAuditDialog`：页面常驻挂载 cert-audit-dialog（:key=`cert-${messageRouteKey}`、@success="handleCertAuditSuccess"），open(certAuditRow) 打开证书审核弹窗；审核成功回调清空 certAuditRecordMap、清空勾选并刷新列表。（`src/views/process/todoList.vue#L204`, `src/views/process/todoList.vue#L653-L663`, `src/views/process/todoList.vue#L611-L615`）
- **[shared_component_open]** `comp__components__aboutMember__memberView__memberChangeApplyDetailContent`：会员变更申请审核弹窗内以 :detail="changeApplyDetail" 只读渲染变更前后字段内容（changeType === 4 时弹窗宽度改为 900px）。（`src/views/process/todoList.vue#L208-L210`）
- **[route_navigation]** `this.$router.replace({path: this.$route.path, query})`：「返回待办」用 replace 方式去掉 messageId/messageOpenAt 并停留在同一路由，避免把消息态地址写入历史；随后 watch messageRouteKey 重新拉取常规列表。（`src/views/process/todoList.vue#L467-L472`, `src/views/process/todoList.vue#L399-L414`）
- **[route_navigation]** `this.$router.push`：按 processType 分流跳转：/user/AuditUser、/project/recordAudit、/new/NewsEventsEdit、/expert/auditExpect、/expert/modifyAudit、/user/auditOffer、/user/auditDepartApply、/process/document/edit、/process/practitionerApplyDetail，以及「OA模板」跳转 /process/approvalList。（`src/views/process/todoList.vue#L707-L709`, `src/views/process/todoList.vue#L756-L762`, `src/views/process/todoList.vue#L778-L824`, `src/views/process/todoList.vue#L841-L904`）
- **[api_mutation]** `POST /admin/process/rollback`：回退指定流程（shId、processId=row.id、adminId），成功后刷新列表。（`src/views/process/todoList.vue#L509-L521`）
- **[api_mutation]** `POST /admin/cert/batchAudit`：批量通过（auditStatus: 1）或批量拒绝（auditStatus: -1 且携带 rejectReason）所选证书待办。（`src/views/process/todoList.vue#L564-L571`, `src/views/process/todoList.vue#L593-L600`）
- **[api_mutation]** `POST /admin/process/audit`：提交会员变更申请的通过（auditStatus: 1）或驳回（auditStatus: -1，需填写审核意见）结果。（`src/views/process/todoList.vue#L965-L980`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：pageStateMixin 的 beforeDestroy 在离开本页时把 needSetDataKeyMixin（page、limit、todoType、processType、searchForm、showFilter）写入 pageCommonState[当前 $route.fullPath]，下次进入同一地址时恢复。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/process/todoList.vue#L420`）

- **边界/异常**：消息模式（$route.query.messageId）下 GET /admin/message/{*}/detail 返回的 todo 为空 → 把 messageLoadError 置为「该事项已处理或当前身份无处理权限」并 return，列表保持 []、total 保持 0，顶部横幅内展示该提示。（`src/views/process/todoList.vue#L446-L449`）
- **边界/异常**：消息详情请求抛出异常（含 resFn 因 errno !== 0 reject） → catch 中把 messageLoadError 置为「消息关联待办加载失败，请重新打开消息」并 console.error('定位消息待办失败', error)，不会渲染任何待办。（`src/views/process/todoList.vue#L460-L465`, `src/api/userMessage.js#L19-L21`）
- **边界/异常**：请求在途期间发生身份切换或再次切路由（messageRequest 自增 / getAuthorization() 变化 / messageId 变化） → loadMessageTodo、getList、pointDetailClick、detail、changeApplyDetailClick 都会比对 request 与 authorization，不一致时静默丢弃本次响应，不写列表与弹窗数据。（`src/views/process/todoList.vue#L445`, `src/views/process/todoList.vue#L457`, `src/views/process/todoList.vue#L688`, `src/views/process/todoList.vue#L719`, `src/views/process/todoList.vue#L746`, `src/views/process/todoList.vue#L925`）
- **边界/异常**：列表接口返回 errno !== 0 → getList 中 `return this.$message.warning(res.errmsg)` 提前结束，total/list 保持上一次的值，loading 仍由 finally 复位。（`src/views/process/todoList.vue#L686-L695`）
- **边界/异常**：未勾选任何记录就点「批量通过」/「批量拒绝」 → 分别 warning「请先勾选要通过的证书」「请先勾选要拒绝的证书」并 return；即便进入二次确认，取消确认框也会被 catch 捕获后直接 return。（`src/views/process/todoList.vue#L555-L563`, `src/views/process/todoList.vue#L574-L580`）
- **边界/异常**：批量拒绝时拒绝理由为空 → while 循环持续弹出「请输入拒绝理由」textarea 提示框，未填写非空理由时 warning「拒绝理由不能为空！」并再次循环，不会提交空的 rejectReason。（`src/views/process/todoList.vue#L581-L589`）
- **边界/异常**：回退时在确认框点「取消」，或 /admin/process/rollback 失败 → 两种情况都会进入外层 catch，仅 console.error('操作失败:', error)，不会出现「回退成功」提示，也不刷新列表；接口业务失败时 resFn 已统一弹出 warning。（`src/views/process/todoList.vue#L502-L524`, `src/api/process.js#L345-L347`）
- **边界/异常**：会员变更申请点「驳 回」但未填写审核意见，或详情未取到 processId → 分别 warning「请填写审核意见！」与「流程信息异常」并 return，不调用 POST /admin/process/audit。（`src/views/process/todoList.vue#L956-L963`）
- **边界/异常**：会员变更申请详情接口返回 errno !== 0 或抛错 → errno !== 0 时 warning 提示后把 changeApplyDetail.vis 置 false；抛错时额外 $message.error('获取变更申请详情失败') 并关闭弹窗，finally 复位 loading。（`src/views/process/todoList.vue#L927-L951`）
- **边界/异常**：已处理视图里 processType === 2（OA 流程）的行 → 「查看详情」按钮被 v-if="scope.row.processType !== 2" 隐藏；即使被触发，checkDetail 的 switch 也没有 case 2，走 default break 无任何反应。（`src/views/process/todoList.vue#L128`, `src/views/process/todoList.vue#L826-L828`）
- **边界/异常**：勾选证书后切换待处理/已处理或申请类型（触发 changeTodoType） → changeTodoType 会调用 clearCertBatchSelection() 清空 multipleSelection 并执行 this.$refs.Table?.clearSelection()，批量操作条随之隐藏。（`src/views/process/todoList.vue#L533-L540`, `src/views/process/todoList.vue#L550-L553`）
- **边界/异常**：勾选证书后翻页、改每页条数，或在筛选区点「查询」「重置」 → handleCurrentChange / handleSizeChange 与 handleFilterSearch / resetFilter 只改 page、limit 或查询条件后调用 getList()，都不会调用 clearCertBatchSelection()；表格勾选列带 reserve-selection 且 :row-key 在待处理视图取 row.id，按 Element UI reserve-selection 的语义，数据更新后已勾选行仍保留在 multipleSelection 中，showCertBatchAudit 成立时批量操作条可能继续显示。（`src/views/process/todoList.vue#L88-L89`, `src/views/process/todoList.vue#L697-L706`, `src/views/process/todoList.vue#L478-L496`, `src/views/process/todoList.vue#L550-L553`）
- **边界/异常**：方法 getCertAuditRowBySubjectId(subjectId) → 本页模板与脚本均未绑定任何入口，属未绑定死代码（不可达）；其内部 GET /admin/cert/auditList 请求在正常 UI 操作下不会被触发。（`src/views/process/todoList.vue#L622-L651`）
- **边界/异常**：积分详情、OA 申请详情、待办列表、批量审核或证书审核弹窗的请求发生网络异常（或 pointApplyInfo 经 resFn 业务失败） → 这些调用点没有页面级 catch 兜底：pointDetailClick（pointApplyInfo 走 http.resFn，业务失败也会 reject）、detail、getList、openCertAuditDialog、batchPass、batchReject 的 rejection 会继续向调用方抛出且无人接收；其中 getList 的 loading 仍由 finally 复位，axios 网络异常与 resFn 业务失败已分别弹出全局提示，对应弹窗与列表不会更新。（`src/views/process/todoList.vue#L712-L735`, `src/views/process/todoList.vue#L737-L754`, `src/views/process/todoList.vue#L686-L695`, `src/views/process/todoList.vue#L653-L663`, `src/views/process/todoList.vue#L555-L572`, `src/views/process/todoList.vue#L574-L601`, `src/plugins/axios.js#L264-L284`, `src/plugins/axios.js#L177-L197`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：申请表单答案（answer-vis）、流程审核（process-form-vis）、审核记录（process-log-vis）、证书审核（cert-audit-dialog）与会员变更详情（member-change-apply-detail-content）的叶子请求均由共享组件自行发起，不属于本页 9 条 apiCalls 契约；其中 cert-audit-dialog 内部命中 /admin/cert/auditDetail 与 /admin/cert/certAudit，process-form-vis 内部命中 /admin/process/audit，其细节未在本页切片展开。（`src/views/process/todoList.vue#L157`, `src/views/process/todoList.vue#L202-L204`, `src/views/process/todoList.vue#L210`）
- **[other]**（`refId=None`）：证书批量操作的可用性完全依赖 showCertBatchAudit（!messageRouteKey && Number(processType) === 4 && todoType === 'processing'），只有把申请类型筛选到「证书审核」且停留在待处理视图时勾选列才可选；这是业务上的隐藏前置条件，未在后端接口上体现。（`src/views/process/todoList.vue#L390-L392`, `src/views/process/todoList.vue#L546-L548`）
