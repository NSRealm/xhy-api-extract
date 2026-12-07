# `/project/recordAudit` — 项目评审 > 申报审核

- **`pageId`**：`project__recordAudit` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/project/declaration/recordAudit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3474-L3481`

## 一、页面概览

「申报审核」页（/project/recordAudit）位于「项目评审 -> 申报审核」，供秘书处/评审人查看单条项目申报记录的流程节点、表单材料、专家评审轮次与审核记录并作出审核结论。左侧菜单显隐由后端下发的 res.path 重算 meta.hidden 决定（只影响导航），已登录用户可通过 URL 直达且本路由无 meta.adminPerm 限制。首屏由 created → init() 串行发起 /admin/declaration/recordDetail、/admin/declaration/detail、/admin/process/getNodesByTemplateId、/admin/declaration/projectType/projectTypes 四个请求完成初始化，随后提供审核通过/退回重填/拒绝申报（/admin/declaration/materialVerify）、编辑申报类型（/admin/declaration/projectType/changeType）、下载申请表（/admin/declaration/getApplyDocByDeclarationRecordId）等操作，并挂载 declaration-form-tabs-container、expertView、process-log-vis、form-list、node-form-files、process-form-vis、fixed-bottom-btn 等共享组件。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「项目评审 -> 申报审核」进入 /project/recordAudit；上游申报记录列表/待办入口以 query 形式携带 id 与 hasVerify 打开本页（页面从 $route.query 读取，不使用 route params）。
- **URL 参数**：id=申报记录 ID（recordId），用于 /admin/declaration/recordDetail 查询与申请表下载；hasVerify='true' 时进入材料审核模式（hasVerify = hasVerify === 'true' || false），底部显示审核通过/退回重填/拒绝申报按钮组，并允许字段级「有问题」勾选

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/recordAudit`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中静态声明，meta 仅含 title: '申报审核'，未声明 hidden 也未声明 adminPerm，且不在 permission.js 的硬编码隐藏名单内
- 左侧导航显隐由 permission.js 第 42–44 行按后端下发的 res.path 重算 child.meta.hidden：后端菜单返回 /project/recordAudit 时左侧显示，未返回时隐藏；该计算只影响左侧菜单展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内：permission.js 第 160–168 行在 shId/adminId/Authorization 任一缺失时 next({path: '/login', query})，进入本页前须通过登录态校验
- 登录后由 loadChamberRoutes → getAddRoute 计算菜单并 router.addRoutes 全量注册动态路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 meta.adminPerm，所以不按后端菜单路径拦截 URL 直达，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 整页根节点与操作区仅在 hasLoaded === true 时渲染（<div v-if="hasLoaded" id="recordAudit">）；内层 <div v-loading="!hasLoaded"> 位于该 v-if 之内，只有 hasLoaded 为真时才会渲染，因此 loading 遮罩实际永不出现（该绑定在运行时恒为假，属无效指令）；首屏请求失败时页面呈现空白而不是载入态
- 「编辑申报类型」图标仅在 showEditProjectTypeBtn 为真时显示：projectTypeList.length > 0 && this.$adminPerm(3)（管理员级别 >= 3）
- 底部按钮区固定在 fixed-bottom-btn：审核通过与退回重填在 hasVerify === true 且 record.status !== -2 时显示；拒绝申报在 hasVerify === true && record.status !== -2 && record.status !== 1 && record.processUserBo?.nodeType !== 'expertAudit' 时显示
- 「询问/回复」按钮在 record.processId && record.processUserBo && ['inquiryAsk', 'inquiryAnswer'].includes(record.processUserBo.nodeType) 时显示，按钮文案为 record.processUserBo.nodeType === 'inquiryAsk' ? '询问' : '回复'
- 「审核」按钮在 record.processId && record.processUserBo && hasCurUser(record.processUserBo.userIds) && !['checkMaterial', 'expertAudit', 'selfComment', 'inviteComment', 'expertComment', 'end', 'inquiryAsk', 'inquiryAnswer'].includes(record.processUserBo.nodeType) 时显示
- 流程节点条：命中当前节点的节点名标红（:style="record.processUserBo && item.id === record.processUserBo.nodeId ? 'color: red;' : ''"），非末节点后渲染右箭头（v-if="index !== nodeList.length - 1"）
- 材料评审弹窗：record.processUserBo && record.processUserBo.formId 为真时渲染 form-list（:form-id、:answers-list="processFormAnswer"），否则渲染绑定 processRejectReason 的意见文本框；node-form-files 随 v-if="processFormVis" 挂载并 :disabled="nodeSaveLoading"；「确 定」按钮 :disabled="nodeFileBusy"、:loading="nodeSaveLoading"
- 表单页签与字段在审核模式下按节点禁用：declaration-form-tabs-container 的 getPageDisabled 在 isAuditMode 为真时要求 pageItem.nodeId 与 currentNodeId 相等，不等则禁用；recordDisabled = !this.$perm('declarationRecord.update') 亦会禁用字段编辑
- 字段级「有问题」标记只在 hasVerify === true 且注入了 materialRejectMarkParent 时出现（edit-form-answer.isMaterialAuditMarkEnabled），且 paramType 为 delimiter/subForm/displayFile/statistics/autoCalc 的字段不显示标记
- 审核理由弹窗、材料评审弹窗、修改申报类型弹窗均 :close-on-click-modal="false"；拒绝申报（outStatus === -2）时弹窗内显示红色警示「注意：拒绝申报确定之后，该申报将结束流程，无法重新提交，请谨慎操作！」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 7 条后端接口契约：xhy-declare-service 的 /admin/declaration/recordDetail、/admin/declaration/detail、/admin/declaration/materialVerify、/admin/declaration/getApplyDocByDeclarationRecordId、/admin/declaration/projectType/projectTypes、/admin/declaration/projectType/changeType 与 xhy-api 的 /admin/process/getNodesByTemplateId，均经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 自动注入 shId / branchId 并附加 MD5 sign 签名头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 钩子直接调用 this.init()，未 await） → init() 先将 hasLoaded 置 false，再从 $route.query 读取 id 与 hasVerify（this.hasVerify = hasVerify === 'true' || false），并 await getDeclarationRecordDetail({recordId: id}) 拉取申报记录的待评对象、流程节点与表单页。（覆盖 `callId`: project__recordAudit__c001__getDeclarationRecordDetail）；结果：写入 record、declarationSubject（Number 转换）、declarationId、userId；errno !== 0 时 $message.warning(res.errmsg) 并 return，整个 init 中断；hasLoaded 保持 false，根节点 v-if="hasLoaded" 不渲染、内层 v-loading="!hasLoaded" 也随之不渲染，页面为空白（不存在 loading 遮罩）。 （证据：`src/views/project/declaration/recordAudit.vue#L299-L301`, `src/views/project/declaration/recordAudit.vue#L311-L323`）
2. **[created]** 条件：仅在第 1 步 errno === 0（未 return）时，await 串行执行 → await getDeclarationDetail({id: this.declarationId}) 拉取申报详情：写入 formId（res?.formId || ''）与 declarationDetail，并按 res?.docTemplates 是否非空设置 shoDocTemplateDownload 与 applyDocTemplates。（覆盖 `callId`: project__recordAudit__c003__getDeclarationDetail）；结果：确定表单 formId 与申请表模板列表；errno !== 0 时仅从 getDeclarationDetail() 内部 warning 并 return（这个 return 不会中断 init），init 仍继续执行 getDeclarationForm/getNodeList/getProjectTypes 并最终置 hasLoaded = true；此时 declarationDetail 保持空对象，getNodeList 会以 undefined 的 declarationDetail.processTemplateId 请求节点，申请表模板下载入口也不会出现。 （证据：`src/views/project/declaration/recordAudit.vue#L324`, `src/views/project/declaration/recordAudit.vue#L401-L412`）
3. **[created]** 条件：无条件（依赖第 1 步返回的 formPages） → await getDeclarationForm(formPages)：调用 FormUtils.handleFormPage(formPages) 把表单页数据转换为 pagesList——转换主体在前端完成，但 paramType 为 selectWithDataSource 且有答案的字段会经 syncAnswerByOption 按答案项并行请求 GET /admin/dataSource/getDataById（api/xhyForm.js#getDataById）回填选项文案；该间接请求不在本页 7 条契约调用点内。；结果：得到 declaration-form-tabs-container 的 :pages-list 数据源，按节点顺序与当前节点重排页签。 （证据：`src/views/project/declaration/recordAudit.vue#L325`, `src/views/project/declaration/recordAudit.vue#L417-L419`, `src/utils/formUtils.js#L301-L349`, `src/api/xhyForm.js#L279-L281`）
4. **[created]** 条件：无条件（依赖第 2 步写入的 declarationDetail.processTemplateId），await 串行执行 → await getNodeList()：调用 /admin/process/getNodesByTemplateId，入参 shId = this.$getShId()、templateId = this.declarationDetail.processTemplateId，结果写入 nodeList = res.data || []。（覆盖 `callId`: project__recordAudit__c002__getNodesByTemplateId）；结果：得到顶部流程节点条数据；接口未做 errno 判断，data 为空时 nodeList 退化为空数组，节点条不渲染节点。 （证据：`src/views/project/declaration/recordAudit.vue#L326`, `src/views/project/declaration/recordAudit.vue#L390-L396`）
5. **[created]** 条件：无条件（getProjectTypes 内部仅在 this.declarationId 为空时提前 return），await 串行执行 → 先把第 1 步响应中的 processUserBo 写入 currentProcessUserBo，再 await getProjectTypes()：调用 /admin/declaration/projectType/projectTypes，入参 shId = this.$getShId()、declareId = this.declarationId，结果写入 projectTypeList = res || []；随后清空 materialRejectFieldMarks，最后置 hasLoaded = true。（覆盖 `callId`: project__recordAudit__c006__projectTypes）；结果：projectTypeList 决定「编辑申报类型」图标是否出现；hasLoaded 置真后整页模板与按钮区渲染完毕。 （证据：`src/views/project/declaration/recordAudit.vue#L328-L336`, `src/views/project/declaration/recordAudit.vue#L641-L652`）

## 四、用户核心交互流

### 审核通过并提交审核结论（`flow_audit_pass`）
- **触发入口**：`审核通过` / `@click="materialVerify(1)"（按钮带 v-prevent-re-click 防重复点击）`（`src/views/project/declaration/recordAudit.vue#L84`, `src/views/project/declaration/recordAudit.vue#L576-L600`）
- **前置条件**：hasVerify === true（$route.query.hasVerify === 'true'）；record.status !== -2（已结束的申报不显示该按钮）；record 已由 init() 加载完成（hasLoaded === true）
  1. 条件：仅在 record.processId && Number(auditStatus) === 1 && hasCurUser(record.processUserBo.userIds) && !isExpertReturn（isExpertReturn 仅在 nodeType === 'expertAudit' && auditStatus === -1 时为真）成立时 → materialVerify(1) 判定走流程表单分支，调用 openMaterialVerifyDialog(1, 'process')：设置 outStatus=1、rejectMessage='请填写通过意见'、清空 nodeFormFile/nodeFileBusy，置 processFormVis=true 打开标题「材料评审」的流程表单弹窗。 → 结果：弹窗内按 record.processUserBo.formId 决定渲染 form-list 还是意见文本框，同时挂载 node-form-files 以填写/上传节点材料。 （`src/views/project/declaration/recordAudit.vue#L479-L498`, `src/views/project/declaration/recordAudit.vue#L576-L588`, `src/views/project/declaration/recordAudit.vue#L126-L154`）
  2. 条件：仅在材料评审弹窗点「确 定」（:disabled="nodeFileBusy"）时 → processFormSave()：nodeFileBusy || nodeSaveLoading 为真则直接 return；$refs.nodeFormFiles.validateBeforeSubmit() 不通过同样中止；随后置 nodeSaveLoading=true，await confirmMaterialVerify(1) 弹出「您确定要批准通过此材料审核吗？」确认框，再 newSave(1) 校验 form-list 答案（FormUtils.getFormValidationResult）并提交审核结论。（`callId`: project__recordAudit__c004__declarationMaterialVerify） → 结果：POST 携带 auditRemark=processRejectReason、auditStatus=1、subjectId=record.id、processId、curNodeId、formId、formFile、shId、userId=$getAdminId() 与 answer；errno === 0 时 success 提示，否则 warning 提示，finally 复位 nodeSaveLoading=false。 （`src/views/project/declaration/recordAudit.vue#L150`, `src/views/project/declaration/recordAudit.vue#L534-L547`, `src/views/project/declaration/recordAudit.vue#L436-L472`, `src/views/project/declaration/recordAudit.vue#L465`）
  3. 条件：仅在 record.processId 为空或当前用户不在 record.processUserBo.userIds 中（isProcessForm 为 false）时 → 不打开流程表单弹窗，直接 await confirmMaterialVerify(1) 后调用 newSave(1)（type 非 notForm）提交 /admin/declaration/materialVerify。（`callId`: project__recordAudit__c004__declarationMaterialVerify） → 结果：无流程节点表单时只需填写通过意见即可提交，成功/失败提示同上。 （`src/views/project/declaration/recordAudit.vue#L581-L596`）
  4. 条件：仅在提交返回 commitRes.errno === 0 时 → 调用 returnParentPage()：$closeTagView() 关闭当前 tag 页签、$router.back(-1) 回退上一页、sessionStorage.clear() 清空会话级存储。 → 结果：审核完成后离开本页，回到上游申报列表。 （`src/views/project/declaration/recordAudit.vue#L465-L471`, `src/views/project/declaration/recordAudit.vue#L424-L428`）

### 退回重填并提交退回理由（`flow_return_refill`）
- **触发入口**：`退回重填` / `@click="materialVerify(-1)"（按钮带 v-prevent-re-click 防重复点击）`（`src/views/project/declaration/recordAudit.vue#L85`, `src/views/project/declaration/recordAudit.vue#L589-L592`）
- **前置条件**：hasVerify === true 且 record.status !== -2；专家审核节点（record.processUserBo.nodeType === 'expertAudit'）的退回固定走理由弹窗，不走流程表单
  1. 条件：仅在 isProcessForm 为真（record.processId && (auditStatus === 1 || auditStatus === -1) && hasCurUser(record.processUserBo.userIds) && !isExpertReturn，此处 auditStatus === -1 且 nodeType !== 'expertAudit'）时 → materialVerify(-1) 判定走流程表单分支，调用 openMaterialVerifyDialog(-1, 'process')：outStatus=-1、rejectMessage='请填写退回意见'、清空 nodeFormFile/nodeFileBusy，打开标题「材料评审」的流程表单弹窗（不是理由弹窗）；弹窗内按 record.processUserBo.formId 渲染 form-list 或绑定 processRejectReason 的退回意见文本框，并挂载 node-form-files。（`callId`: project__recordAudit__c004__declarationMaterialVerify） → 结果：弹窗点「确 定」后进入本页 processFormSave()（nodeFileBusy/nodeSaveLoading 守卫 → node-form-files.validateBeforeSubmit() → nodeSaveLoading=true → confirmMaterialVerify(-1) 弹「您确定要退回此申报吗？」→ newSave(-1)），提交 /admin/declaration/materialVerify 时因 auditSt === -1 会一并带上 materialRejectFieldMarks 快照；成功后 returnParentPage 返回上一页，失败按 errmsg warning 并在 finally 复位 nodeSaveLoading。 （`src/views/project/declaration/recordAudit.vue#L576-L600`, `src/views/project/declaration/recordAudit.vue#L534-L547`, `src/views/project/declaration/recordAudit.vue#L126-L154`, `src/views/project/declaration/recordAudit.vue#L459-L472`）
  2. 条件：仅在 auditStatus === -1 且 isProcessForm 为 false（record.processId 为空、专家审核节点退回，或当前用户不在节点审核人 userIds 中）时 → 调用 openMaterialVerifyDialog(-1, 'material')：outStatus=-1、rejectMessage='请填写退回意见'、弹窗标题「退回理由」，文本框绑定 materialRejectReason。 → 结果：弹出退回理由弹窗（:close-on-click-modal="false"），可先勾选字段级「有问题」标记再提交。 （`src/views/project/declaration/recordAudit.vue#L479-L498`, `src/views/project/declaration/recordAudit.vue#L589-L592`）
  3. 条件：仅在理由弹窗点「确 定」时 → out()：confirmMaterialVerify(-1) 弹出「您确定要退回此申报吗？」确认框，确认后 newSave(-1, 'notForm')；auditRemark 取 materialRejectReason，且当 auditSt === -1 && materialRejectFieldMarks.length 为真时把勾选快照写入 processParams.rejectFieldMarks。（`callId`: project__recordAudit__c004__declarationMaterialVerify） → 结果：提交成功（errno === 0）则 success 提示后关闭页签返回上一页；失败按 errmsg warning 提示；$confirm 取消（e === 'cancel'）时不提交也不关闭弹窗。 （`src/views/project/declaration/recordAudit.vue#L521-L528`, `src/views/project/declaration/recordAudit.vue#L459-L472`）

### 拒绝申报并填写拒绝原因（`flow_reject_declaration`）
- **触发入口**：`拒绝申报` / `@click="materialVerify(-2)"（按钮带 v-prevent-re-click 防重复点击）`（`src/views/project/declaration/recordAudit.vue#L86`）
- **前置条件**：hasVerify === true && record.status !== -2 && record.status !== 1 && record.processUserBo?.nodeType !== 'expertAudit'
  1. 条件：仅在 auditStatus === -2 时 → 调用 openMaterialVerifyDialog(-2, 'material')：outStatus=-2、rejectMessage='请填写拒绝原因'、弹窗标题「拒绝原因」，并在弹窗内显示红色警示「注意：拒绝申报确定之后，该申报将结束流程，无法重新提交，请谨慎操作！」。 → 结果：弹出拒绝原因弹窗，提示该操作不可逆。 （`src/views/project/declaration/recordAudit.vue#L479-L498`, `src/views/project/declaration/recordAudit.vue#L115-L117`）
  2. 条件：仅在弹窗点「确 定」时 → out()：confirmMaterialVerify(-2) 弹出「您确定要拒绝此申报吗？」确认框，确认后 newSave(-2, 'notForm') 提交 materialVerify，auditRemark 取 materialRejectReason。（`callId`: project__recordAudit__c004__declarationMaterialVerify） → 结果：提交成功后关闭页签返回，该申报流程结束；失败仅 warning 提示且停留在本页。 （`src/views/project/declaration/recordAudit.vue#L504-L528`, `src/views/project/declaration/recordAudit.vue#L465`）

### 下载申报表模板文件（`flow_download_apply_doc`）
- **触发入口**：`申请表下载下拉（下拉项文案为模板 docName）` / `declaration-form-tabs-container 内 el-dropdown @command="handleDownloadApplyDoc" → $emit('download-apply-doc', templateId) → 本页 @download-apply-doc="downloadApplyDoc"`（`src/views/project/declaration/recordAudit.vue#L43-L56`, `src/components/declaration/declarationFormTabsContainer.vue#L61-L70`, `src/components/declaration/declarationFormTabsContainer.vue#L477-L479`）
- **前置条件**：shoDocTemplateDownload === true && applyDocTemplates.length > 0（由 /admin/declaration/detail 返回的 docTemplates 决定）；当前的表单页签落在字段渲染分支（#applyDoc 插槽存在）
  1. 条件：无条件 → downloadApplyDoc(templateId)：先 open 全屏 loading「正在下载...」，再 await getApplyDocByDeclarationRecordId({recordId: this.recordDetailId, shId: this.$getShId(), templateId})；成功取到 res.data 后调用 downloadFileMixin({fileUrl, fileName: template?.docName || (declarationDetail?.title || '项目申报') + '申请表', windowOpen: false}) 以 blob + a[download] 触发浏览器下载。（`callId`: project__recordAudit__c005__getApplyDocByDeclarationRecordId） → 结果：errno !== 0 时 warning(res.errmsg)；res.data 为空时 warning('未找到申请表文件')；异常时 error('下载失败')；finally 关闭 loading。 （`src/views/project/declaration/recordAudit.vue#L602-L636`, `src/common/mixin.js#L365-L419`）

### 修改申报记录的申报类型（`flow_edit_project_type`）
- **触发入口**：`编辑申报类型（申报类型旁的铅笔图标）` / `@click="openProjectTypeDialog"`（`src/views/project/declaration/recordAudit.vue#L26-L32`）
- **前置条件**：showEditProjectTypeBtn 为真：projectTypeList.length > 0 && this.$adminPerm(3)；record.projectType 为空时弹窗内不回填初始值
  1. 条件：无条件 → openProjectTypeDialog()：按 record.projectType 在 projectTypeList 中按名称匹配回填 editProjectTypeId（匹配不到置 null），置 projectTypeDialogVis=true 打开「修改申报类型」弹窗，下拉选项来自 projectTypeList。 → 结果：弹窗展示可清空（clearable）的申报类型 el-select。 （`src/views/project/declaration/recordAudit.vue#L657-L666`, `src/views/project/declaration/recordAudit.vue#L159-L189`）
  2. 条件：仅在点击弹窗「确 定」时 → confirmProjectTypeChange()：if (!this.editProjectTypeId) 则 warning('请选择申报类型') 并 return；若所选类型 name === record.projectType 则直接关闭弹窗 return（两种情况都不发包）。 → 结果：前端拦截未选择与未变更两类无效提交。 （`src/views/project/declaration/recordAudit.vue#L679-L691`）
  3. 条件：仅在已选择不同类型且通过 $confirm('修改申报类型可能会影响现有申报/评审信息，请确认是否继续操作？', '提示') 时 → POST /admin/declaration/projectType/changeType，参数 typeId=editProjectTypeId、recordId=this.recordDetailId、userId=this.userId || this.$getAdminId()。（`callId`: project__recordAudit__c007__declarationChangeProjectType） → 结果：errno === 0 时 success(res.errmsg || '修改成功')、关闭弹窗并 await this.init() 重新初始化整页；否则 warning(res.errmsg || '修改失败')，弹窗保留。 （`src/views/project/declaration/recordAudit.vue#L693-L728`, `src/views/project/declaration/recordAudit.vue#L712`）

### 在询问/回复节点打开流程表单弹窗（`flow_inquiry_ask_reply`）
- **触发入口**：`询问 / 回复` / `@click.stop="handleInquiryAsk()"（页底 fixed-bottom-btn 按钮）以及 declaration-form-tabs-container 内「询问」按钮 → $emit('inquiry-ask')`（`src/views/project/declaration/recordAudit.vue#L90-L93`, `src/views/project/declaration/recordAudit.vue#L54-L55`, `src/components/declaration/declarationFormTabsContainer.vue#L111-L118`）
- **前置条件**：record.processId && record.processUserBo && ['inquiryAsk', 'inquiryAnswer'].includes(record.processUserBo.nodeType)（页底按钮显示条件）；record.processUserBo 存在（方法内 if (!this.record?.processUserBo) 时 warning('流程信息不存在') 并返回）
  1. 条件：无条件 → handleInquiryAsk()：this.$refs['processFormVis'].init(record.processUserBo || {}) 打开共享流程表单弹窗；弹窗标题按 nodeType 显示「询问」或「回复」，提交由组件内部调用 /admin/process/auditProcess，成功后 $emit('processFormFinishSave') → 本页 processFormFinishSave() → this.init() 重新加载。 → 结果：问询内容经共享组件提交，本页只负责打开弹窗并在成功后重新初始化。 （`src/views/project/declaration/recordAudit.vue#L733-L739`, `src/views/project/declaration/recordAudit.vue#L156-L157`, `src/components/declaration/processFormVis.vue#L120-L133`, `src/components/declaration/processFormVis.vue#L183-L188`）

### 当前节点审核（终审）并提交流程审核（`flow_end_comment`）
- **触发入口**：`审核` / `@click.stop="clickEndComment()"`（`src/views/project/declaration/recordAudit.vue#L96-L100`）
- **前置条件**：record.processId && record.processUserBo && hasCurUser(record.processUserBo.userIds) && !['checkMaterial', 'expertAudit', 'selfComment', 'inviteComment', 'expertComment', 'end', 'inquiryAsk', 'inquiryAnswer'].includes(record.processUserBo.nodeType)
  1. 条件：无条件 → clickEndComment()：this.$refs['processFormVis'].init(this.record.processUserBo || {}) 打开共享流程表单弹窗；组件内按 processAuditType === 1 且 nodeType 非询问节点显示「通 过」「驳 回」按钮，提交调用 /admin/process/auditProcess，成功后 emit processFormFinishSave → 本页 init() 重新加载。 → 结果：流程审核结论由共享组件内的 auditProcess 提交，本页在成功后重新拉取详情。 （`src/views/project/declaration/recordAudit.vue#L561-L570`, `src/components/declaration/processFormVis.vue#L30-L39`, `src/components/declaration/processFormVis.vue#L110-L112`）

### 材料审核时勾选字段「有问题」标记（`flow_mark_problem_fields`）
- **触发入口**：`标记此项材料有问题 / 取消「有问题」标记（字段行标记图标）` / `edit-form-answer 通过 inject 调用 recordAudit.toggleMaterialRejectMark({fieldId, pageId, formAnswerId, remark: ''})`（`src/views/project/declaration/recordAudit.vue#L221-L225`, `src/components/xhyForm/editFormAnswer/editFormAnswer.vue#L436-L449`）
- **前置条件**：hasVerify === true（edit-form-answer.isMaterialAuditMarkEnabled 同时要求注入的 materialRejectMarkParent.hasVerify 为真）；字段 paramType 不属于 ['delimiter', 'subForm', 'displayFile', 'statistics', 'autoCalc']
  1. 条件：无条件 → toggleMaterialRejectMark：把 fieldId/pageId/formAnswerId 统一 String() 归一化（避免雪花 ID 转 Number 丢精度），按 materialRejectMarkKey（fieldId_pageId_formAnswerId）查找——已存在则 splice 移除，否则 push 到 materialRejectFieldMarks。 → 结果：materialRejectFieldMarks 记录当前勾选；退回重填提交时该数组作为 rejectFieldMarks 一并提交。 （`src/views/project/declaration/recordAudit.vue#L344-L385`, `src/views/project/declaration/recordAudit.vue#L459-L463`）

### 收起/展开右侧审核记录面板（`flow_toggle_audit_record`）
- **触发入口**：`审核记录收起/展开箭头（title 在「收起审核记录」「展开审核记录」间切换）` / `@click="showAuditRecord = !showAuditRecord"`（`src/views/project/declaration/recordAudit.vue#L64-L67`）
- **前置条件**：hasLoaded === true
  1. 条件：无条件 → showAuditRecord 取反：右侧 .view-right 以 v-show 控制显隐，宽度在 420px 与 0 之间过渡；面板内 examine-record 仅在 record && record.processId 为真时挂载，其内部 process-log-vis 展示流程审核记录。 → 结果：切换审核记录面板的可见性，不发起新的本页契约接口请求。 （`src/views/project/declaration/recordAudit.vue#L69-L75`, `src/views/project/declaration/recordComponent/examineRecord.vue#L38-L42`）

### 返回上一页并关闭当前页签（`flow_return_parent`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/project/declaration/recordAudit.vue#L103`）
  1. 条件：无条件 → returnParentPage()：先 $closeTagView() 关闭当前 tag 页签，再 $router.back(-1) 回退上一页，最后 sessionStorage.clear() 清空会话级存储。 → 结果：离开申报审核页并回到上游列表页，当前会话的 sessionStorage 缓存被清空。 （`src/views/project/declaration/recordAudit.vue#L424-L428`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__recordAudit__c001__getDeclarationRecordDetail` | 初始化/加载 | `GET /admin/declaration/recordDetail` | `4a68e88a60e20c5ad6fb664eb68caf0effe501ad74437dd098d15bb6bfe61121` | - | `src/views/project/declaration/recordAudit.vue#L316` |
| `project__recordAudit__c002__getNodesByTemplateId` | getNodeList | `GET /admin/process/getNodesByTemplateId` | `1ef0f882a5bf1819e8439bee140c5f97fb8646cf9acad59a9855ec51bcf2dc6c` | - | `src/views/project/declaration/recordAudit.vue#L391-L394` |
| `project__recordAudit__c003__getDeclarationDetail` | 初始化/加载 | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | - | `src/views/project/declaration/recordAudit.vue#L402` |
| `project__recordAudit__c004__declarationMaterialVerify` | newSave | `POST /admin/declaration/materialVerify` | `e22e9e13dfb21191df91ebc529e13763e12f4414afce927827ae2345e8e7dcf8` | - | `src/views/project/declaration/recordAudit.vue#L465` |
| `project__recordAudit__c005__getApplyDocByDeclarationRecordId` | downloadApplyDoc | `GET /admin/declaration/getApplyDocByDeclarationRecordId` | `d9968f268ef3928756a1a1464579d6ed52b8839cae4e6069ede6f80cc9793b86` | - | `src/views/project/declaration/recordAudit.vue#L610-L614` |
| `project__recordAudit__c006__projectTypes` | getProjectTypes | `GET /admin/declaration/projectType/projectTypes` | `805ec84012f0e368df6ae3150171261ffe20c0cec68f60684f8a1a3179017f97` | - | `src/views/project/declaration/recordAudit.vue#L644-L647` |
| `project__recordAudit__c007__declarationChangeProjectType` | 确 定 | `POST /admin/declaration/projectType/changeType` | `fa899017736b9d5562e319fe68d1120e197e4c36653162631c921f47cebb4189` | if (!this.editProjectTypeId) { this.$message.warning('请选择申报类型'); return; } ; if (selectedType && selectedType.name === this.record.projectType) { this.projectTypeDialogVis = false; | `src/views/project/declaration/recordAudit.vue#L712` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__recordAudit__c001__getDeclarationRecordDetail` | `data.processUserBo` | `processUserBo` | 是 | - | `src/views/project/declaration/recordAudit.vue#L329` |
| `project__recordAudit__c003__getDeclarationDetail` | `data.formId` | `formId` | 是 | - | `src/views/project/declaration/recordAudit.vue#L405` |
| `project__recordAudit__c003__getDeclarationDetail` | `data.docTemplates` | `docTemplates` | 是 | - | `src/views/project/declaration/recordAudit.vue#L407` |
| `project__recordAudit__c003__getDeclarationDetail` | `data.docTemplates.length` | `docTemplates.length` | 是 | - | `src/views/project/declaration/recordAudit.vue#L407` |
| `project__recordAudit__c003__getDeclarationDetail` | `data.docTemplates` | `docTemplates` | 是 | - | `src/views/project/declaration/recordAudit.vue#L409` |
| `project__recordAudit__c003__getDeclarationDetail` | `data.docTemplates` | `docTemplates` | 是 | - | `src/views/project/declaration/recordAudit.vue#L411` |
| `project__recordAudit__c003__getDeclarationDetail` | `data.docTemplates.length` | `docTemplates.length` | 是 | - | `src/views/project/declaration/recordAudit.vue#L411` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__declaration__declarationFormTabsContainer`（`src/components/declaration/declarationFormTabsContainer.vue`，确定性：`conditional`）
  - `comp__views__project__declaration__expertView`（`src/views/project/declaration/expertView.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__declaration__nodeFormFiles`（`src/components/declaration/nodeFormFiles.vue`，确定性：`conditional`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__declaration__declarationFormTabsContainer`：页面主体挂载申报表单页签容器（is-audit-mode="true"、:record-disabled、:edit-field-api），承担表单页签展示、审核模式下的按节点禁用与字段展示，向上抛 download-apply-doc 与 inquiry-ask 事件；其内部含 getInquiryProcess、getUploadApplyProcess 两个接口。（`src/views/project/declaration/recordAudit.vue#L42-L56`, `src/components/declaration/declarationFormTabsContainer.vue#L595-L612`）
- **[shared_component_open]** `comp__views__project__declaration__expertView`：左侧下方「专家评审」卡片挂载 expertView（:recordDetail="true"），展示专家评审轮次表格并绑定 @updateInit="init"；组件内结束当前轮次会调用 finishExpertComment 并在成功后触发 updateInit 让本页整体重新初始化（内部 9 个接口不在本页契约内）。（`src/views/project/declaration/recordAudit.vue#L58-L61`, `src/views/project/declaration/expertView.vue#L312-L327`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：右侧「审核记录」卡片在 record && record.processId 为真时挂载 examine-record，其 mounted 经 $nextTick 调用 process-log-vis.showProcessLog(processId, false) 以非弹窗方式加载流程审核记录（内部由 process-log 组件的 showProcessLog 调 searchProcessLogs）；弹窗标题栏的「下载操作记录」图标才走 handleExportProcessLog → exportProcessLog2Doc，与记录加载不是同一条链路。（`src/views/project/declaration/recordAudit.vue#L71-L74`, `src/views/project/declaration/recordComponent/examineRecord.vue#L3`, `src/views/project/declaration/recordComponent/examineRecord.vue#L38-L42`, `src/components/declaration/processLogVis.vue#L45-L62`, `src/components/declaration/processLog.vue#L210-L220`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：底部固定按钮容器承载审核按钮组（审核通过/退回重填/拒绝申报，受 hasVerify 与 record.status 控制）、询问/回复、审核与返回按钮。（`src/views/project/declaration/recordAudit.vue#L79-L105`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：「材料评审」弹窗在 record.processUserBo.formId 有值时挂载 form-list（ref="formsRef-process"，:answers-list="processFormAnswer"），提交前由 FormUtils.getFormValidationResult 收集校验后的答案。（`src/views/project/declaration/recordAudit.vue#L129-L132`, `src/views/project/declaration/recordAudit.vue#L436-L446`）
- **[shared_component_open]** `comp__components__declaration__nodeFormFiles`：「材料评审」弹窗挂载 node-form-files（v-if="processFormVis"，:process-id/:node-id/:form-id/:node-type，:disabled="nodeSaveLoading"，@busy 驱动 nodeFileBusy），提交前调用其 validateBeforeSubmit() 做节点材料校验。（`src/views/project/declaration/recordAudit.vue#L143-L147`, `src/views/project/declaration/recordAudit.vue#L536`）
- **[shared_component_open]** `comp__components__declaration__processFormVis`：独立挂载共享流程表单弹窗（ref="processFormVis"，@processFormFinishSave="processFormFinishSave"）：询问/回复与终审通过 init(record.processUserBo) 唤起，内部提交 /admin/process/auditProcess，成功后 emit processFormFinishSave 让本页 init() 重新加载。（`src/views/project/declaration/recordAudit.vue#L156-L157`, `src/views/project/declaration/recordAudit.vue#L561-L570`, `src/components/declaration/processFormVis.vue#L135-L193`）
- **[route_navigation]** `回退上一页（$router.back(-1)）`：returnParentPage() 在审核提交成功或点「返 回」时执行 $closeTagView() + $router.back(-1)，回退到上游申报列表页。（`src/views/project/declaration/recordAudit.vue#L424-L428`, `src/views/project/declaration/recordAudit.vue#L467-L470`）
- **[storage_write]** `sessionStorage.clear()`：returnParentPage() 末尾整体清空 sessionStorage，避免会话级缓存残留。（`src/views/project/declaration/recordAudit.vue#L427`）
- **[file_export]** `src/common/mixin.js#downloadFileMixin`：申请表下载：拿到 /admin/declaration/getApplyDocByDeclarationRecordId 返回的文件地址后，downloadFileMixin（windowOpen: false）以 XMLHttpRequest(blob) + a[download] 方式落盘，文件名优先取模板 docName，其次「申报标题 + 申请表」。（`src/views/project/declaration/recordAudit.vue#L620-L626`, `src/common/mixin.js#L381-L398`）

- **边界/异常**：/admin/declaration/recordDetail 返回 errno !== 0 → $message.warning(res.errmsg) 后 init() 直接 return，hasLoaded 始终保持 false，模板根节点 v-if="hasLoaded" 不渲染；内层 v-loading="!hasLoaded" 位于该根节点之内因而同样不渲染，页面为空白（不存在 loading 遮罩）。（`src/views/project/declaration/recordAudit.vue#L316-L317`, `src/views/project/declaration/recordAudit.vue#L3-L5`）
- **边界/异常**：/admin/declaration/detail 返回 errno !== 0 → warning 提示后只是从 getDeclarationDetail() 内部 return，init() 不会中断：getDeclarationForm、getNodeList、getProjectTypes 与最终的 hasLoaded=true 仍照常执行；由于 declarationDetail 保持 {}，getNodeList 以 undefined 的 declarationDetail.processTemplateId 调接口，表单/申请表模板相关展示缺失。（`src/views/project/declaration/recordAudit.vue#L402-L403`）
- **边界/异常**：请求层（网络/HTTP）失败使 init() 的 await 链 reject → created() 内 this.init() 既未 await 也未 .catch，processFormFinishSave() 也只是同步调用 this.init() 不返回其 Promise，因此 init 内任一请求被 reject 时会中断初始化、hasLoaded 保持 false，页面侧对该 rejection 无任何捕获，会在控制台产生未捕获 Promise 拒绝。全局 axios 响应拦截器对非 401/556 错误先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 Promise.reject；401/556 则先走 handleSessionExpiration 清会话、提示登录过期并跳 /login，该请求 Promise 同样以异常收尾。（`src/views/project/declaration/recordAudit.vue#L299-L301`, `src/views/project/declaration/recordAudit.vue#L568-L570`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：材料评审弹窗中 record.processUserBo.formId 存在但 $refs['formsRef-process'] 未挂载 → newSave 提示 warning('当前节点需要填写审核表单，请由节点审核人进入审核后提交') 并返回 false，不提交审核结论。（`src/views/project/declaration/recordAudit.vue#L439-L445`）
- **边界/异常**：材料评审弹窗点「确 定」时 node-form-files.validateBeforeSubmit() 返回 false → processFormSave 直接中止，nodeSaveLoading 不被置真，弹窗保留并停留在校验错误处。（`src/views/project/declaration/recordAudit.vue#L536`）
- **边界/异常**：审核/退回/拒绝的二次确认框被取消（$confirm reject，e === 'cancel'） → out() 与 processFormSave() 的 catch 只记录 console.error，不提交、不关闭弹窗；processFormSave 的 finally 仍复位 nodeSaveLoading=false。（`src/views/project/declaration/recordAudit.vue#L521-L528`, `src/views/project/declaration/recordAudit.vue#L534-L547`）
- **边界/异常**：拒绝申报（outStatus === -2）弹窗 → 弹窗内展示红色警示「注意：拒绝申报确定之后，该申报将结束流程，无法重新提交，请谨慎操作！」，提交后申报流程结束、无法重新提交。（`src/views/project/declaration/recordAudit.vue#L115-L117`, `src/views/project/declaration/recordAudit.vue#L138-L140`）
- **边界/异常**：下载申请表接口返回 errno !== 0、res.data 为空或请求异常 → 分别执行 warning(res.errmsg)、warning('未找到申请表文件')、error('下载失败')；finally 中始终关闭全屏 loading。（`src/views/project/declaration/recordAudit.vue#L615-L635`）
- **边界/异常**：页面运行在 consoleH5 iframe 中（window.xhyIframeSource === 'consoleH5'）时下载申请表 → downloadFileMixin 不走 blob 下载，改为 copyTextMixin 复制文件链接并弹出 $confirm('请打开浏览器下载') 提示。（`src/common/mixin.js#L366-L374`）
- **边界/异常**：修改申报类型：未选择类型，或所选类型与 record.projectType 同名 → 分别 warning('请选择申报类型') 后 return、以及直接关闭弹窗 return，两种情况都不会调用 /admin/declaration/projectType/changeType。（`src/views/project/declaration/recordAudit.vue#L679-L691`）
- **边界/异常**：修改申报类型的 $confirm 被取消或其他异常 → e === 'cancel' 时静默返回且弹窗不关闭；其他异常 console.error('修改申报类型失败:', e) 并 error('修改申报类型失败')。（`src/views/project/declaration/recordAudit.vue#L721-L727`）
- **边界/异常**：/admin/declaration/projectType/projectTypes 请求抛错 → 该接口被 http.resFn 包装：业务 errno !== 0 时 resFn 先弹 ELEMENT.Message warning(res.errmsg) 再 reject，网络异常时全局 axios 拦截器先弹「后台不能连接…」再 reject；getProjectTypes 的 catch 随后只 console.error('获取申报类型失败:', e) 并吞掉异常，projectTypeList 保持空数组，showEditProjectTypeBtn 恒为 false，编辑申报类型入口隐藏。（`src/views/project/declaration/recordAudit.vue#L641-L652`, `src/views/project/declaration/recordAudit.vue#L286-L289`）
- **边界/异常**：流程节点条为空（/admin/process/getNodesByTemplateId 返回 data 为空） → nodeList 退化为 []，v-for 不渲染任何节点名与箭头，其余表单与按钮区域不受影响。（`src/views/project/declaration/recordAudit.vue#L7-L14`, `src/views/project/declaration/recordAudit.vue#L395`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：declaration-form-tabs-container（内部 getInquiryProcess、getUploadApplyProcess）、form-list（19 个接口）、node-form-files（2 个接口）、process-form-vis（auditProcess）、expertView（9 个接口）等共享组件的内部交互与请求未在本页入口切片内展开，其字段编辑/校验/上传细节不在本页 7 条调用点范围内。（`src/views/project/declaration/recordAudit.vue#L43-L61`, `src/views/project/declaration/recordAudit.vue#L129-L157`）
- **[runtime_dependent]**（`refId=None`）：点击审核通过/退回重填后究竟走「材料评审流程表单」「理由弹窗」还是「直接确认提交」，取决于后端返回的 record.processId、record.processUserBo.nodeType 以及 record.processUserBo.userIds 是否包含当前 $getAdminId()，仅运行时可判定。（`src/views/project/declaration/recordAudit.vue#L576-L596`, `src/views/project/declaration/recordAudit.vue#L554-L556`）
- **[other]**（`refId=None`）：字段内联编辑接口 declarationUpdateSingleFieldAns 通过 :edit-field-api 传入子组件，由 edit-form-answer 在单字段保存时调用，属共享组件内部调用，未计入本页 7 条调用点。（`src/views/project/declaration/recordAudit.vue#L264`, `src/views/project/declaration/recordAudit.vue#L43-L50`）
