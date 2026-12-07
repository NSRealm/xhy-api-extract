# `/process/oaApply` — 流程管理 > OA申请

- **`pageId`**：`process__oaApply` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/process/oaApply/oaApply.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3918-L3926`

## 一、页面概览

「OA申请」页（/process/oaApply）位于「流程管理 -> OA申请」，是协会成员按后端下发的 OA 模板填写并提交审批单据的表单页；路由在静态路由表中声明 meta.hidden: true，但菜单显隐仍由 permission.js 第 42–44 行按后端 res.path 动态重算。页面完全由 query 的 templateId / title / applyId 驱动：created 中依次加载 OA 模板列表、申请详情（或用户最近一次申请）、最后按模板绑定的流程取节点列表，再用共享组件 form-list 渲染表单；底部按钮按流程状态分别显示「再次申请」「提 交」「重新提交」「撤 销」，对应 POST /admin/oa/apply/submit、/reSubmit、/cancel，顶部「申请记录」唤起共享弹窗 oa-my-record-dialog 切换历史申请，「审核记录」唤起 process-log-vis 查看审批日志，「返 回」跳转 /dashboard/home。

## 二、四层权限与入口约束

- **访问入口**：静态路由声明 meta.hidden: true 且无 meta.adminPerm，通常不出现在左侧菜单；真实入口是工作台首页（/dashboard/home）「我的申请」卡片里的可申请模板：dashboard.vue 的 onMyApplyClick 在 Number(item.processType) === 2 && item.bizRefId 时 $router.push({ path: '/process/oaApply', query: { templateId: item.bizRefId, title: item.title } })，上游只传 templateId 与 title、不传 applyId（applyId 仅由本页加载详情/最近申请后经 $router.replace 回写）；已登录管理员也可在地址栏直接访问，此时若缺 templateId 会提示「缺少申请模板」并跳回 /dashboard/home。
- **URL 参数**：templateId=OA 模板 ID（必需，用于匹配模板列表中的记录并决定表单 formId）；title=页面标题（可选，覆盖默认标题「OA申请」；模板返回 title 时仍以 query.title 优先）；applyId=申请记录 ID（可选；为空或详情加载失败时改用用户 + 模板取最近一次申请；仅当原 query 带 applyId 且详情未加载成功时，initPage 才用 $router.replace 把 query.applyId 改写为实际加载到的申请 ID（没取到则删除该参数）；从「申请记录」弹窗切换记录成功后也会回写）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/oaApply`） · 静态隐藏：`True`
- 静态路由表声明了 meta.hidden: true（staticHidden: true），但该路由没有 meta.adminPerm
- 该隐藏标记会被 permission.js 第 42–44 行按后端 res.path 重算覆盖：child.meta.hidden = !checkPathExistence(role, '/process', '/process/oaApply')——后端返回该菜单路径时左侧菜单仍显示，未返回时隐藏
- 重算结果只影响左侧导航展示，不影响路由注册与 URL 直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内，进入前须通过登录态校验，未登录时重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 状态提示条 el-alert 按 v-if="processStatusText" 渲染，但 processStatusText 各分支都返回非空文案（新建/驳回重填/已提交等），实际该提示条常驻显示；颜色由 statusAlertType 决定（新建/info、processStatus 1/success、-1/error、-2/info、其余 warning）
- 审批流程卡片仅在 showProcessPanel 为真时显示：newApplyMode 时为 nodeList.length > 0，否则为 nodeList.length > 0 || !!(applyId && record.processId)
- 节点链仅在 nodeList.length 非空时渲染（v-if="nodeList.length"），相邻节点间除最后一个外插入右箭头（v-if="index !== nodeList.length - 1"），当前节点由 isCurrentProcessNode(item.id) 高亮
- 流程元信息区仅在 applyId && !newApplyMode 时渲染，其中「流程状态 / 当前节点 / 当前处理 / 提交时间 / 申请人」分别按 record.processStatusShow / currentProcessNodeName / currentProcessHandler / record.createTime / record.applyUserName 非空显示
- 表单组件 form-list 仅在 formId 非空时渲染（v-if="formId"），:key="formRenderKey" 用于强制重建，:disabled="!canEdit" 控制只读，:record-id="newApplyMode ? '' : applyId"、:answers-list="formAnswers"
- 底部按钮区整体受 showFormFooter 控制（showApplyAgainBtn || canSubmit || canReSubmit || canCancel）；「再次申请」v-if="showApplyAgainBtn"（isProcessEnded && !newApplyMode）、「提 交」v-if="canSubmit"（(newApplyMode || !applyId) && formId）、「重新提交」v-if="canReSubmit"（!newApplyMode && applyId && canEdit && isRejectRefill）、「撤 销」v-if="canCancel"（!newApplyMode && applyId && Number(record.processStatus) === 0）
- 退回原因条与重填提示分别按 v-if="rejectReason"、v-if="showRejectRefillHint"（isRejectRefill && !onlyViewMode && hasProcessEditPermission）显示
- 「审核记录」按钮仅在 record.processId 非空时显示（v-if="record.processId"），位于 showProcessPanel 成立的审批流程卡片内

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 7 条 xhy-api 后端接口（/admin/process/form/list、/admin/process/getNodesByTemplateId、/admin/oa/apply/getLastApply、/admin/oa/apply/applyDetail、/admin/oa/apply/submit、/admin/oa/apply/reSubmit、/admin/oa/apply/cancel），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 立即调用 this.initPage()） → initPage 先解构 this.$route.query 得到 templateId / title / applyId；若 templateId 为空则 this.$message.warning('缺少申请模板') 并调用 goBack() 跳转 /dashboard/home 后 return；否则写入 this.templateId、this.pageTitle = title || 'OA申请'，把 pageLoading 置 true 后进入串行加载链。；结果：缺少模板参数时页面直接退出到首页；参数齐备时进入 try 块按 await 串行加载（模板 -> 详情/最近申请 -> 节点），finally 中复位 pageLoading = false。 （证据：`src/views/process/oaApply/oaApply.vue#L297-L299`, `src/views/process/oaApply/oaApply.vue#L335-L363`, `src/views/process/oaApply/oaApply.vue#L308-L310`）
2. **[created]** 条件：无条件（initPage 中第一个 await，前一步未提前退出时执行） → await this.loadTemplate() 调用 GET /admin/process/form/list，参数为 { shId: this.$getShId(), page: 1, limit: 500 }，在返回的 res.data?.list || [] 中用 String(item.id) === String(this.templateId) 查找当前模板。（覆盖 `callId`: process__oaApply__c001__getApprovalList）；结果：找到模板则写入 this.template、this.formId = String(template.formId || '')，并在 template.title 非空时令 this.pageTitle = this.$route.query.title || template.title；formId 非空时 form-list 随即挂载。res.errno !== 0 仅提示 res.errmsg 后 return，未匹配到模板则提示「OA模板不存在或已下线」并 goBack() 跳 /dashboard/home。 （证据：`src/views/process/oaApply/oaApply.vue#L364-L386`, `src/views/process/oaApply/oaApply.vue#L374`）
3. **[created]** 条件：仅在 $route.query.applyId 非空时（前一步 await loadTemplate 完成后执行） → await this.loadApplyDetail(applyId) 调用 GET /admin/oa/apply/applyDetail，参数 { shId: this.$getShId(), id: applyId }；成功且 res.data.id 存在时调用 applyRecord(res.data) 回填 record / applyId / formId / formAnswers，并 formRenderKey += 1 重建表单。（覆盖 `callId`: process__oaApply__c003__getOaApplyDetail）；结果：方法返回 true 时 detailLoaded 为真，跳过最近申请回查；res.errno !== 0 时提示 res.errmsg || '获取申请详情失败' 并返回 false，data 为空或无 id 亦返回 false，使流程落到下一步的 getLastApply 兜底。 （证据：`src/views/process/oaApply/oaApply.vue#L406-L423`, `src/views/process/oaApply/oaApply.vue#L348-L350`）
4. **[created]** 条件：仅在 detailLoaded 为 false 时（即未传 applyId，或详情加载失败） → await this.tryLoadLastApply()：方法内先用 getApplyUserId() 取 userId，若 !userId || !this.templateId 直接 return；否则 GET /admin/oa/apply/getLastApply，参数 { shId: this.$getShId(), userId, templateId: this.templateId }，取 res.data 且 data.id 存在时调用 applyRecord(data)。随后若原 query 带 applyId，则再执行 updateRouteApplyId(this.applyId) 用 $router.replace 把 query.applyId 改写为当前实际加载的申请 ID。（覆盖 `callId`: process__oaApply__c002__getOaLastApply）；结果：命中最近一次申请时页面直接进入查看态（applyRecord 令 newApplyMode = false 并重建表单）；无 userId / 无模板 / 接口 errno !== 0 / data.id 为空时保持新建态。userId 取自 $getAdminId()，并仅在 window.xhyIframeSource === 'consoleH5' 时改用 localStorage.getItem('minaConsoleIframeUserId')。 （证据：`src/views/process/oaApply/oaApply.vue#L387-L405`, `src/views/process/oaApply/oaApply.vue#L301-L307`, `src/views/process/oaApply/oaApply.vue#L326-L334`）
5. **[created]** 条件：仅在 this.template.processTemplateId 非空时（前一步 await 完成后执行） → await this.loadProcessNodes() 调用 GET /admin/process/getNodesByTemplateId，参数 { shId: this.$getShId(), templateId: this.template.processTemplateId }（注意传的是模板绑定的流程 ID，而非 templateId）。（覆盖 `callId`: process__oaApply__c004__getNodesByTemplateId）；结果：res.errno === 0 时把 res.data || [] 写入 nodeList，驱动审批流程卡片的节点链与当前节点高亮；errno !== 0 时不赋值，nodeList 保持空数组。 （证据：`src/views/process/oaApply/oaApply.vue#L435-L443`, `src/views/process/oaApply/oaApply.vue#L357-L359`）

## 四、用户核心交互流

### 打开我的申请记录弹窗（`flow_open_my_records`）
- **触发入口**：`申请记录` / `@click="openMyRecordDialog"`（`src/views/process/oaApply/oaApply.vue#L6`）
- **前置条件**：initPage 成功执行后 this.templateId 已由 query 写入；openMyRecordDialog 内对 this.templateId 的判空只是防御分支（为空时提示「缺少申请模板」并直接 return，弹窗不打开），且 initPage 在 templateId 缺失时本就会 goBack() 离开页面
  1. 条件：无条件 → openMyRecordDialog 先判 this.templateId，为空则 this.$message.warning('缺少申请模板') 后 return；否则调用 this.$refs.myRecordDialog.open() 打开共享弹窗组件 oa-my-record-dialog。该组件以 :template-id="templateId"、:current-apply-id="applyId"、:user-id="getApplyUserId()" 初始化，并监听 @select="switchToRecord"。 → 结果：弹出当前模板下该用户的 OA 申请记录列表；列表数据由组件内部通过 src/api/oaApply.js#getOaApplyList 获取，组件内部实现未在本页切片展开。 （`src/views/process/oaApply/oaApply.vue#L6`, `src/views/process/oaApply/oaApply.vue#L116-L121`, `src/views/process/oaApply/oaApply.vue#L320-L325`）

### 从申请记录切换查看某次申请（`flow_switch_record`）
- **触发入口**：`申请记录列表行选中（组件 select 事件）` / `@select="switchToRecord"`（`src/views/process/oaApply/oaApply.vue#L121`）
- **前置条件**：row 与 row.id 均非空（否则方法直接 return）；所选记录与当前 applyId 不同，或页面处于 newApplyMode（相同时只关闭弹窗不重新加载）
  1. 条件：仅在 row.id 与当前 applyId 不同或处于新建模式时 → switchToRecord 置 pageLoading = true 后调用 loadApplyDetail(row.id)（GET /admin/oa/apply/applyDetail，参数 shId + id）；加载成功后调用 updateRouteApplyId(row.id) 用 $router.replace 把 query.applyId 改写为新记录 ID；finally 中复位 pageLoading 并执行 this.$refs.myRecordDialog.close() 关闭弹窗。（`callId`: process__oaApply__c003__getOaApplyDetail） → 结果：页面 record / applyId / formId / formAnswers 被新记录覆盖，applyRecord 内 formRenderKey += 1 强制重建 form-list，地址栏 query.applyId 与当前查看记录保持一致。 （`src/views/process/oaApply/oaApply.vue#L452-L470`, `src/views/process/oaApply/oaApply.vue#L424-L434`）

### 查看审批日志（`flow_show_process_log`）
- **触发入口**：`审核记录` / `@click="showProcessLog"`（`src/views/process/oaApply/oaApply.vue#L27-L32`）
- **前置条件**：审批流程卡片可见（showProcessPanel 为真）；record.processId 非空（模板 v-if="record.processId" 控制按钮显示，方法内再次判空）
  1. 条件：仅在 this.record.processId 非空时 → showProcessLog 调用共享组件 this.$refs.processLogVis.showProcessLog(this.record.processId)，把当前流程实例 ID 交给 process-log-vis 打开审核日志视图。 → 结果：弹出该流程实例的审批日志；组件内部另含导出 Word 能力（src/api/process.js#exportProcessLog2Doc），实现细节未在本页切片展开。 （`src/views/process/oaApply/oaApply.vue#L24-L33`, `src/views/process/oaApply/oaApply.vue#L114`, `src/views/process/oaApply/oaApply.vue#L311-L316`）

### 填写并提交 OA 申请（`flow_submit_apply`）
- **触发入口**：`提 交` / `@click="handleSubmit"`（`src/views/process/oaApply/oaApply.vue#L94-L101`）
- **前置条件**：按钮可见条件 canSubmit：((newApplyMode || !applyId) && formId)；form-list 已挂载（formId 非空）且表单校验通过（FormUtils.getFormValidationResult 返回值 !== -1）；需在 $confirm('您确定要提交申请吗？', '提示', {confirmButtonText: '确定', cancelButtonText: '返回', type: 'warning'}) 中点击「确定」
  1. 条件：无条件（handleSubmit 入口先收集并校验表单） → handleSubmit 先 await this.collectFormAnswers()：取 this.$refs.oaFormRef，ref 不存在直接返回 -1，否则返回 FormUtils.getFormValidationResult(formRef)；answers === -1 时直接 return，不弹确认框、不发包。 → 结果：校验通过得到 answers 数组进入二次确认环节；校验失败则本次提交终止。 （`src/views/process/oaApply/oaApply.vue#L471-L477`, `src/views/process/oaApply/oaApply.vue#L493-L497`）
  2. 条件：仅在确认框点击「确定」时（点击「返回」进入 catch 直接 return） → 先置 saving = true，再 POST /admin/oa/apply/submit，请求体由 buildSubmitParams(answers) 组装：{ shId: this.$getShId(), userId: this.getApplyUserId(), processFormId: Number(this.templateId), formAnswers: { answers, subjectType: 18, shId: this.$getShId(), userId, subjectId: this.templateId } }。（`callId`: process__oaApply__c005__submitOaApply） → 结果：res.errno !== 0 时提示 res.errmsg || '提交失败' 并 return；成功则提示「提交成功，请耐心等待审核」、newApplyMode 置 false，并进入下一步回查最近一次申请。 （`src/views/process/oaApply/oaApply.vue#L478-L513`）
  3. 条件：仅在提交成功后（handleSubmit 内 await tryLoadLastApply()） → 再次调用 tryLoadLastApply() → GET /admin/oa/apply/getLastApply（参数 shId、userId、templateId）取回刚提交的申请并 applyRecord 回填，使页面从新建态切到查看态。（`callId`: process__oaApply__c002__getOaLastApply） → 结果：展示刚提交单据的流程状态与节点信息；finally 中 saving 复位，两个提交按钮的 :loading 结束。 （`src/views/process/oaApply/oaApply.vue#L514-L519`, `src/views/process/oaApply/oaApply.vue#L387-L405`）

### 驳回后重新提交申请（`flow_resubmit_apply`）
- **触发入口**：`重新提交` / `@click="handleReSubmit"`（`src/views/process/oaApply/oaApply.vue#L102-L109`）
- **前置条件**：按钮可见条件 canReSubmit：(!newApplyMode && applyId && canEdit && isRejectRefill)；表单校验通过（answers !== -1），且 isRejectRefill 要求 Number(record.processStatus) === -1 && record.processUserBo.nodeType === 'start'；需在 $confirm('您确定要重新提交申请吗？', '提示', {...}) 中点击「确定」
  1. 条件：仅在表单校验通过且确认框点击「确定」后 → handleReSubmit 先 await collectFormAnswers()（answers === -1 直接 return），再 await $confirm 二次确认；确认后置 saving = true，用 params = this.buildSubmitParams(answers) 追加 params.applyId = Number(this.applyId)，然后 POST /admin/oa/apply/reSubmit。（`callId`: process__oaApply__c006__reSubmitOaApply） → 结果：res.errno !== 0 时提示 res.errmsg || '提交失败' 并 return；成功则提示「重新提交成功」并 await tryLoadLastApply()（覆盖 process__oaApply__c002__getOaLastApply）刷新记录与流程状态，finally 复位 saving。 （`src/views/process/oaApply/oaApply.vue#L521-L549`）

### 撤销待审的 OA 申请（`flow_cancel_apply`）
- **触发入口**：`撤 销` / `@click="handleCancel"`（`src/views/process/oaApply/oaApply.vue#L110`）
- **前置条件**：按钮可见条件 canCancel：(!newApplyMode && applyId && Number(record.processStatus) === 0)；需在 $confirm('确定撤销该申请吗？', '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'}) 中点击「确定」
  1. 条件：仅在确认框点击「确定」后（取消进入 catch 直接 return） → handleCancel 先 await $confirm 二次确认，确认后调用 POST /admin/oa/apply/cancel，参数 { formApplyId: this.applyId, userId: this.getApplyUserId() }。（`callId`: process__oaApply__c007__cancelOaApply） → 结果：res.errno !== 0 时提示 res.errmsg || '撤销失败' 并 return；成功则提示「撤销成功」并 await tryLoadLastApply()（覆盖 process__oaApply__c002__getOaLastApply）重新加载记录，使撤销后的流程状态即时可见。 （`src/views/process/oaApply/oaApply.vue#L550-L570`）

### 在已结束的申请上再次申请（`flow_start_new_apply`）
- **触发入口**：`再次申请` / `@click="startNewApply"`（`src/views/process/oaApply/oaApply.vue#L88-L93`）
- **前置条件**：按钮可见条件 showApplyAgainBtn：isProcessEnded && !newApplyMode（即 applyId 非空且 Number(record.processStatus) !== 0）
  1. 条件：无条件 → startNewApply 依次执行：newApplyMode = true、applyId = ''、record = {}、formAnswers = []、formRenderKey += 1（强制重建 form-list），最后调用 updateRouteApplyId() 且不传参，用 $router.replace({ query }) 删除 query.applyId。 → 结果：页面切回空白新建态：状态提示条变为「当前为新建申请，填写后可提交」，功能按钮从「再次申请」切换为「提 交」，地址栏不再携带 applyId。 （`src/views/process/oaApply/oaApply.vue#L444-L451`, `src/views/process/oaApply/oaApply.vue#L202-L208`, `src/views/process/oaApply/oaApply.vue#L326-L334`）

### 返回首页（`flow_go_back_home`）
- **触发入口**：`返 回` / `@click="goBack"`（`src/views/process/oaApply/oaApply.vue#L7`）
  1. 条件：无条件 → goBack 执行 this.$router.push({ path: '/dashboard/home' }) 跳转到工作台首页 constant__dashboard__home；缺少 templateId 或模板不存在时 initPage / loadTemplate 也会自动调用同一方法退出。 → 结果：离开 OA 申请页进入首页，不携带任何 query 参数。 （`src/views/process/oaApply/oaApply.vue#L7`, `src/views/process/oaApply/oaApply.vue#L308-L310`, `src/views/process/oaApply/oaApply.vue#L337-L341`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__oaApply__c001__getApprovalList` | loadTemplate | `GET /admin/process/form/list` | `19992e93f5815ad23cd852bd0f7655727da9f0a4b8bd45525f855793d7b5989b` | - | `src/views/process/oaApply/oaApply.vue#L365-L369` |
| `process__oaApply__c002__getOaLastApply` | tryLoadLastApply | `GET /admin/oa/apply/getLastApply` | `0269ce74550957640e3129553d5ad73325cca2e7d23246d7a916379430d77d17` | if (!userId \|\| !this.templateId) { return; } | `src/views/process/oaApply/oaApply.vue#L392-L396` |
| `process__oaApply__c003__getOaApplyDetail` | 初始化/加载 | `GET /admin/oa/apply/applyDetail` | `64a51552b64016eb54cb36070914c7b05468432170f9629c7840bc0829bd5ab3` | if (!applyId) { return false; } | `src/views/process/oaApply/oaApply.vue#L410-L413` |
| `process__oaApply__c004__getNodesByTemplateId` | loadProcessNodes | `GET /admin/process/getNodesByTemplateId` | `1ef0f882a5bf1819e8439bee140c5f97fb8646cf9acad59a9855ec51bcf2dc6c` | - | `src/views/process/oaApply/oaApply.vue#L436-L439` |
| `process__oaApply__c005__submitOaApply` | 提 交 | `POST /admin/oa/apply/submit` | `db37cdee6b3e7d551fb4334e8e253a26575ed5f6950d4abea06984b681c5feb6` | if (answers === -1) { return; } | `src/views/process/oaApply/oaApply.vue#L509` |
| `process__oaApply__c006__reSubmitOaApply` | 重新提交 | `POST /admin/oa/apply/reSubmit` | `6534d79a65fcba787ec4045355ffa987b40d86ca8649df349f98887f88bd8bab` | if (answers === -1) { return; } | `src/views/process/oaApply/oaApply.vue#L539` |
| `process__oaApply__c007__cancelOaApply` | 撤 销 | `POST /admin/oa/apply/cancel` | `9b12aa3a9ed9e9771453274d9b99ad9e863a3c058ffaae759fe3486e1d6f1979` | - | `src/views/process/oaApply/oaApply.vue#L560-L563` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__oaApply__c001__getApprovalList` | `data.list` | `list` | 是 | - | `src/views/process/oaApply/oaApply.vue#L374` |
| `process__oaApply__c002__getOaLastApply` | `data.id` | `id` | 是 | - | `src/views/process/oaApply/oaApply.vue#L401` |
| `process__oaApply__c003__getOaApplyDetail` | `data.id` | `id` | 是 | - | `src/views/process/oaApply/oaApply.vue#L418` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__process__oaMyRecordDialog`（`src/components/process/oaMyRecordDialog.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `constant__dashboard__home`（参数：无，`src/views/process/oaApply/oaApply.vue#L309`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__formList`：formId 非空时挂载共享表单组件 form-list（ref oaFormRef），以 :key="formRenderKey" 重建、:disabled="!canEdit" 控制只读，承担申请单的填写与校验取值。（`src/views/process/oaApply/oaApply.vue#L76-L85`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：页面常驻挂载 process-log-vis（ref processLogVis），由「审核记录」按 record.processId 触发 showProcessLog 打开审批日志。（`src/views/process/oaApply/oaApply.vue#L114`, `src/views/process/oaApply/oaApply.vue#L311-L316`）
- **[shared_component_open]** `comp__components__process__oaMyRecordDialog`：页面常驻挂载 oa-my-record-dialog（ref myRecordDialog），由「申请记录」调用 open() 打开、选中行后用 close() 关闭。（`src/views/process/oaApply/oaApply.vue#L116-L121`, `src/views/process/oaApply/oaApply.vue#L320-L325`）
- **[route_navigation]** `$router.replace(query.applyId)`：updateRouteApplyId 用 $router.replace 在当前路由 /process/oaApply 上回写或删除 query.applyId，使地址栏与当前查看的申请保持一致（不产生新历史记录）。（`src/views/process/oaApply/oaApply.vue#L326-L334`）
- **[route_navigation]** `constant__dashboard__home (/dashboard/home)`：goBack 通过 this.$router.push({ path: '/dashboard/home' }) 跳转首页；缺少 templateId、模板不存在时也会自动触发。（`src/views/process/oaApply/oaApply.vue#L308-L310`, `src/views/process/oaApply/oaApply.vue#L337-L341`）
- **[api_mutation]** `/admin/oa/apply/submit`：提交 OA 申请单的写操作，成功后切回查看态并回查最近一次申请。（`src/views/process/oaApply/oaApply.vue#L509-L516`）
- **[api_mutation]** `/admin/oa/apply/reSubmit`：驳回重填后重新提交的写操作，请求体在提交参数基础上追加 applyId。（`src/views/process/oaApply/oaApply.vue#L537-L545`）
- **[api_mutation]** `/admin/oa/apply/cancel`：撤销待审申请的写操作，请求体为 formApplyId + userId。（`src/views/process/oaApply/oaApply.vue#L560-L569`）

- **边界/异常**：$route.query.templateId 为空 → initPage 提示「缺少申请模板」并调用 goBack() 跳转 /dashboard/home 后 return，四个页面加载接口（c001–c004：form/list、applyDetail、getLastApply、getNodesByTemplateId）均不发起。（`src/views/process/oaApply/oaApply.vue#L336-L341`）
- **边界/异常**：/admin/process/form/list 返回的列表中找不到 id 等于 templateId 的模板 → loadTemplate 提示「OA模板不存在或已下线」并 goBack() 跳首页；但该 return 只退出 loadTemplate、initPage 并不中断：原 query 带 applyId 时仍会 await loadApplyDetail，detailLoaded 为 false（或未传 applyId）时再 await tryLoadLastApply，命中记录会 applyRecord 覆盖 record/applyId/formId；原 query 带 applyId 时随后还会调用 updateRouteApplyId()。由于页面已跳走，这些后续请求与状态写入不影响首页展示。（`src/views/process/oaApply/oaApply.vue#L375-L382`）
- **边界/异常**：tryLoadLastApply 时 getApplyUserId() 返回空，或 this.templateId 为空 → if (!userId || !this.templateId) { return; } 直接返回，跳过 GET /admin/oa/apply/getLastApply。（`src/views/process/oaApply/oaApply.vue#L388-L391`）
- **边界/异常**：loadApplyDetail 的接口 res.errno !== 0，或 res.data / res.data.id 为空 → errno 非 0 时提示 res.errmsg || '获取申请详情失败' 并返回 false；data 缺失亦返回 false，initPage 因此回落到 tryLoadLastApply 兜底。（`src/views/process/oaApply/oaApply.vue#L414-L422`）
- **边界/异常**：提交或重新提交时表单校验返回 -1（this.$refs.oaFormRef 不存在或校验不通过） → handleSubmit / handleReSubmit 在 answers === -1 处直接 return，不弹二次确认框、不发起提交请求。（`src/views/process/oaApply/oaApply.vue#L494-L497`, `src/views/process/oaApply/oaApply.vue#L522-L525`）
- **边界/异常**：二次确认框被取消（$confirm Promise reject） → catch (e) { return; } 直接退出，提交、重新提交、撤销三个写接口均不发包，saving / 页面状态不变。（`src/views/process/oaApply/oaApply.vue#L498-L506`, `src/views/process/oaApply/oaApply.vue#L526-L534`, `src/views/process/oaApply/oaApply.vue#L551-L559`）
- **边界/异常**：提交 / 重新提交 / 撤销接口返回 res.errno !== 0 → 分别提示 res.errmsg || '提交失败'、res.errmsg || '提交失败'、res.errmsg || '撤销失败' 并 return，不执行后续的 tryLoadLastApply 刷新。（`src/views/process/oaApply/oaApply.vue#L510-L513`, `src/views/process/oaApply/oaApply.vue#L540-L543`, `src/views/process/oaApply/oaApply.vue#L564-L567`）
- **边界/异常**：点击「申请记录」时 this.templateId 为空（防御分支） → openMyRecordDialog 提示「缺少申请模板」后直接 return，myRecordDialog 不会被 open()，申请记录弹窗不出现；但 initPage 在 templateId 缺失时会先 this.$message.warning + goBack() 离开页面，页面正常渲染时 templateId 已写入，正常 UI 下该分支不可达，属防御性死分支。（`src/views/process/oaApply/oaApply.vue#L320-L325`, `src/views/process/oaApply/oaApply.vue#L336-L341`）
- **边界/异常**：在申请记录弹窗中选中的正是当前已加载记录且非新建模式 → switchToRecord 只执行 this.$refs.myRecordDialog.close() 后返回，不重复请求申请详情。（`src/views/process/oaApply/oaApply.vue#L452-L459`）
- **边界/异常**：点击「审核记录」但 record.processId 为空 → 按模板 v-if="record.processId" 该按钮不渲染；即便触发，showProcessLog 也会在 if (!this.record.processId) return 处中断，不调用 process-log-vis。（`src/views/process/oaApply/oaApply.vue#L27-L32`, `src/views/process/oaApply/oaApply.vue#L311-L316`）
- **边界/异常**：任一接口发生网络异常或 HTTP 非 2xx（http.get/http.json 只在网络/HTTP 失败时 reject；业务 errno !== 0 仍正常 resolve 并走各方法的 errno 分支） → 本页没有页面级 catch：created 直接调用 this.initPage() 且未 await/catch，initPage 的 try/finally 只复位 pageLoading，rejection 继续向上成为未处理的 Promise 拒绝；handleSubmit / handleReSubmit 的 finally 会复位 saving 后继续抛出（失败时「提交成功」提示不会出现）；handleCancel 没有 try/finally，撤销请求 reject 直接成为未处理拒绝；switchToRecord 的 finally 会复位 pageLoading 并关闭弹窗，rejection 同样未捕获。（`src/views/process/oaApply/oaApply.vue#L297-L299`, `src/views/process/oaApply/oaApply.vue#L335-L363`, `src/views/process/oaApply/oaApply.vue#L493-L520`, `src/views/process/oaApply/oaApply.vue#L550-L570`, `src/views/process/oaApply/oaApply.vue#L452-L470`, `src/plugins/axios.js#L325-L351`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：表单填写、字段校验与取值封装在共享组件 form-list（src/components/xhyForm/formList.vue，conditional，内部 19 个接口，含 getPhoneArea、regionList、showMemberInfo、userFields、companyFields 等）中，其内部逻辑未在本页切片展开；本页通过 FormUtils.getFormValidationResult(formRef) 间接取 answers。（`src/views/process/oaApply/oaApply.vue#L76-L85`, `src/views/process/oaApply/oaApply.vue#L471-L477`）
- **[conditional_shared_component]**（`refId=None`）：申请记录弹窗 oa-my-record-dialog 的列表查询与分页由组件内部接口 src/api/oaApply.js#getOaApplyList 完成，组件内部实现与列表字段未在本页切片展开。（`src/views/process/oaApply/oaApply.vue#L116-L121`）
- **[conditional_shared_component]**（`refId=None`）：审批日志视图 process-log-vis 的渲染与导出（src/api/process.js#exportProcessLog2Doc）在组件内部实现，本页只传入 record.processId。（`src/views/process/oaApply/oaApply.vue#L114`, `src/views/process/oaApply/oaApply.vue#L311-L316`）
- **[runtime_dependent]**（`refId=None`）：getApplyUserId() 取值依赖运行时全局标记 window.xhyIframeSource：仅在等于 'consoleH5' 时改用 localStorage.getItem('minaConsoleIframeUserId')，否则用 $getAdminId()；该 userId 直接决定 getLastApply 的查询主体以及提交/重新提交/撤销请求中的 userId 与 processUserBo 匹配结果。（`src/views/process/oaApply/oaApply.vue#L301-L307`, `src/views/process/oaApply/oaApply.vue#L478-L492`）
