# `/process/declareApply` — 流程管理 > 我的申请

- **`pageId`**：`process__declareApply` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/process/declareApply/declareApply.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3909-L3917`

## 一、页面概览

「我的申请」页（/process/declareApply）是项目申报的填写与流转页面，本仓库源码内唯一可见入口是首页工作台「我的申请」卡片（dashboard.vue 的 onMyApplyClick，processType===1 且 bizRefId 非空时）携带 query declareId、title 跳入，recordId 由 URL query 读取或页内切换记录时写回。路由静态声明 meta.hidden: true 但未配置 meta.adminPerm，左侧菜单实际由 permission.js 按后端 res.path 动态重算，登录后可直接以 URL 打开。初始化按 await 顺序拉取申报主题详情、申报类型、我的申报记录、记录详情、申报表节点与流程节点；主表单委托共享组件 mult-form、申报表上传 Tab 委托 form-list，另挂载 process-log-vis（审核记录）与 declare-my-record-dialog（申报记录切换）。页内支持切换申报类型、保存草稿/提交、下载申报表、查看审核记录、下一步翻 Tab、流程结束后「再次申请」以及「返回」回工作台。

## 二、四层权限与入口约束

- **访问入口**：本仓库源码内可见的跳转入口只有首页工作台「我的申请」卡片：dashboard.vue 的 onMyApplyClick 在 Number(item.processType) === 1 && item.bizRefId 为真时 this.$router.push({path:'/process/declareApply', query:{declareId: item.bizRefId, title: item.title || ''}})，不携带 recordId；recordId 可由 URL query 直接携带，也可在无 recordId 时由页面按 simpleRecordList 自动定位已有记录，页内切换记录时再经 $router.replace 写回 query.recordId（routeName=declareApply，menuTrail=[流程管理, 我的申请]）。左侧导航入口是否存在取决于后端菜单路径，已登录管理员也可直接以 URL 打开。
- **URL 参数**：declareId=申报主题 ID（initPage 读取 $route.query.declareId，缺失时提示「缺少申报主题」并 goBack 跳工作台）；title=页面标题（缺省「项目申报」，加载详情后会被 declaration.title 覆盖）；recordId=申报记录 ID（URL 已带则跳过我的记录查询直接 loadRecord；切换记录时用 $router.replace 写回 query.recordId）；onlyView=只读标记（['1', 1, true, 'true'].includes(qv) 为真时 onlyViewMode 生效，整页只读）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/declareApply`） · 静态隐藏：`True`
- 路由静态声明 meta.hidden: true（staticHidden=true），且未设置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- permission.js 的 getAddRoute 在拿到后端角色菜单后重算 meta.hidden：因本路由没有 meta.adminPerm，第 42–44 行走 else 分支 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，静态的 hidden: true 会被该重算覆盖——后端 res.path 返回 /process/declareApply 路径时左侧菜单显示、未返回时隐藏；该重算只影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 permission.js 第 135 行的 whiteList 数组，beforeEach 第 158–168 行要求 getShId()、getAdminId()、getAuthorization() 三者齐备，缺一即被重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截，本路由无 meta.adminPerm 级别限制、无 proRouter 物理裁剪，也不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部状态条 el-alert 以 v-if="processStatusText" 为门槛，但 processStatusText 所有分支都返回非空文案（最终兜底「已提交，请根据流程状态操作」），因此实际始终渲染；文案按 newApplyMode / 无 recordId / onlyViewMode 且 status===-1 / isProcessEnded / isRejectRefill / isUploadApplyDocNode && canEditApplyDoc / record.processStatusShow / status===STATUS_DRAFT(-99) 分支变化，:type 由 statusAlertType 决定
- 「退回原因」块 v-if="rejectReason"（取 record.rejectReason 或 record.processUserBo.rejectRemark）；「请根据退回意见修改…」提示 v-if="showRejectRefillHint"（= isRejectRefill && !onlyViewMode && hasProcessEditPermission），其中「标红」二字仅 parsedMaterialRejectFieldMarks.length 为真时出现，「重填截止时间」仅 resubmitDeadlineText 非空时出现
- 审批流程卡片 el-card v-if="showProcessPanel"（newApplyMode 时看 nodeList.length > 0，否则 nodeList.length > 0 || !!(recordId && record.processId)）；「审核记录」按钮 v-if="record.processId"；节点链容器 v-if="nodeList.length"、箭头 v-if="index !== nodeList.length - 1"；流程 meta 区 v-if="recordId && !newApplyMode"
- 申报类型 el-select 使用 :disabled="!canSelectProjectType"（canSelectProjectType：newApplyMode 恒真；否则须 canEdit 为真；已有 recordId 时还须 Number(record.status) === STATUS_DRAFT），@change="onProjectTypeChange"，filterable
- 主表单 mult-form 仅 v-else-if="projectTypeId && pagesList.length" 渲染，:disabled="!canEdit"；未选类型时显示「请先选择申报类型」，v-else-if="formLoaded" 时显示「暂无申报表单内容」
- 申报表上传 Tab（mult-form 的 appendTabPanes 插槽）仅在 applyScanTabList.length 为真时渲染；每个 Tab 的「下载申报表」按钮 v-if="applyItem.isCurrentNode && canEditApplyDoc"，其内 form-list 受 v-if="getApplyScanTabFields(applyItem).length" 与 :disabled="applyItem.disabled || !canEditApplyDoc" 控制，无字段时显示「暂无申报表上传项」
- 无主表单页但有申报表时改走 el-tabs 分支 v-else-if="projectTypeId && applyScanTabList.length"，Tab 内容与上面结构一致（下载按钮 + form-list）
- 底部操作区 v-if="showFormFooter"：showApplyAgainBtn 时只显示「再次申请」；否则 isUploadApplyDocNode && canEditApplyDoc 时显示「提交申报表」；否则 canEdit && projectTypeId && pagesList.length 时显示 保存草稿(showSaveDraftBtn)、提 交 与 下一步(showNextStepBtn)；按钮带 :loading="saving"
- 「下载申报表」点击后：applyDocTemplates.length === 1 直接按该模板下载，多于 1 个时弹出「选择申报表模板」el-dialog 由 confirmDownloadApplyDoc 确认
- 处理人判定 hasProcessEditPermission 依赖 getApplyUserId()：默认 $getAdminId()，仅当 window.xhyIframeSource === 'consoleH5' 时优先取 localStorage.minaConsoleIframeUserId；record.processUserBo.userIds 非空时要求包含当前 userId 才可编辑

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 10 处前端调用点全部命中后端契约（共 10 条路由，属跨 2 个后端服务：`xhy-api`（2 条）、`xhy-declare-service`（8 条）），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 仅 new 一个 initPage 调用，不 await） → created 钩子调用 this.initPage()；initPage 先从 this.$route.query 解构出 declareId、title、recordId，若 !declareId 则 $message.warning('缺少申报主题') 并 this.goBack() 后 return（整页初始化中止）；否则记录 this.declareId=declareId、pageTitle=title||'项目申报'、recordId=recordId||''，并把 pageLoading 置 true 进入 try 块。；结果：确定 declareId 与初始 recordId；declareId 缺失时直接跳到 /dashboard/home，后续 6 个初始化步骤全部不执行。 （证据：`src/views/process/declareApply/declareApply.vue#L550-L552`, `src/views/process/declareApply/declareApply.vue#L661-L671`）
2. **[created]** 条件：无条件（declareId 非空时，initPage 中第一个 await） → await this.loadDeclaration()：调用 GET /admin/declaration/detail，参数 {id: this.declareId}；errno !== 0 时 $message.warning(res.errmsg) 后 return，成功则 declaration=res.data||{}、formId=declaration.formId、applyDocTemplates=declaration.docTemplates||[]，并在 declaration.title 存在时覆盖 pageTitle。（覆盖 `callId`: process__declareApply__c001__getDeclarationDetail）；结果：拿到申报主题详情（表单 ID、申报表模板列表、流程模板 ID 等后续步骤依赖），顶部标题更新为申报主题标题。 （证据：`src/views/process/declareApply/declareApply.vue#L672-L673`, `src/views/process/declareApply/declareApply.vue#L701-L713`）
3. **[created]** 条件：无条件（loading 详情之后串行 await） → await this.loadProjectTypes()：调用 GET /admin/declaration/projectType/projectTypes，参数 {shId: this.$getShId(), declareId: this.declareId}；方法整体包 try/catch，成功时 projectTypeList = Array.isArray(list) ? list : (list || [])，异常时 projectTypeList = []。（覆盖 `callId`: process__declareApply__c002__projectTypes）；结果：填充「申报类型」下拉候选；后续是否自动选类型取决于该列表长度是否为 1。 （证据：`src/views/process/declareApply/declareApply.vue#L674`, `src/views/process/declareApply/declareApply.vue#L714-L724`）
4. **[created]** 条件：仅在 URL 未携带 recordId 时（if (!this.recordId)） → await this.tryLoadExistingRecord() → await this.fetchMyDeclarationRecords()：先由 getApplyUserId() 取 userId，若 !userId || !this.declareId 直接 return []；再 POST /admin/declaration/simpleRecordList，参数 {shId: this.$getShId(), declarationId: this.declareId, userId, page:1, size:20}；errno !== 0 返回 []，否则经 normalizeMyRecordList 归一化，优先取 status===STATUS_DRAFT(-99) 或 processStatus===0 的第一条、否则取 list[0]，把其 id 写入 recordId。（覆盖 `callId`: process__declareApply__c003__getMyDeclarationRecords）；结果：无 recordId 进入时自动定位到「草稿中/待提交」的已有申报记录；列表为空则 recordId 保持空串，页面进入空白新建申报态。 （证据：`src/views/process/declareApply/declareApply.vue#L675-L677`, `src/views/process/declareApply/declareApply.vue#L736-L768`）
5. **[created]** 条件：仅在上一步或 URL 得到 recordId 时（if (this.recordId)） → await this.loadRecord()：调用 GET /admin/declaration/recordDetail，参数 {recordId: this.recordId}；errno !== 0 时 $message.warning 后 return，成功则 record=res.data||{}，recordFormPages 取 record.formPages（为空则 null），record.projectTypeId 存在时回填 projectTypeId 与 projectTypeName。（覆盖 `callId`: process__declareApply__c004__getDeclarationRecordDetail）；结果：拿到记录详情（status、processStatus、processUserBo、formPages 等），驱动只读态、按钮显隐与主表单回显。 （证据：`src/views/process/declareApply/declareApply.vue#L678-L680`, `src/views/process/declareApply/declareApply.vue#L811-L825`）
6. **[created]** 条件：仅在 this.projectTypeId 已有值，或 projectTypeList.length === 1 时自动取唯一申报类型的情况下 → await loadFormPages() → await loadApplyScanForms() → await $nextTick() → focusActiveTabAfterLoad()。loadFormPages：有 recordFormPages 时走 FormUtils.handleFormPage，否则 FormUtils.getFormPageList（formId、recordId、sourceType:'declaration'、declareId、projectTypeId），结果经 filterMainFormPages 处理（仅剔除 f.fieldProperty==='applyDoc' && f.onShow 的字段，并丢弃处理后没有任何字段的表单页）后写入 pagesList。loadApplyScanForms：先清空 applyScanTabList，若 !this.recordId || !this.projectTypeId 则直接 return；否则 GET /admin/declaration/getUploadApplyProcess（recordId、shId）把非当前节点的历史申报表节点以 disabled:true 加入 applyScanTabList，当前节点在 bo.nodeType === 'uploadDeclareApplyDoc' && bo.formId && bo.nodeId 时单独组装 isCurrentNode:true（无历史时改用 FormUtils.getFormPageList 取表单页），异常被 try/catch 吞掉仅 console.error。（覆盖 `callId`: process__declareApply__c006__getUploadApplyProcess）；结果：主表单（mult-form）与「申报表上传」Tab（form-list）渲染就绪；focusActiveTabAfterLoad 在上传申报表节点时调用 mult-form 的 setActivePage 定位当前节点 Tab，否则调用 setActivePageByIndex(0) 回到第一个表单页。 （证据：`src/views/process/declareApply/declareApply.vue#L681-L693`, `src/views/process/declareApply/declareApply.vue#L849-L873`, `src/views/process/declareApply/declareApply.vue#L899-L948`, `src/views/process/declareApply/declareApply.vue#L949-L965`）
7. **[created]** 条件：仅在 declaration.processTemplateId 非空时（if (this.declaration.processTemplateId)） → await this.loadProcessNodes()：调用 GET /admin/process/getNodesByTemplateId，参数 {shId: this.$getShId(), templateId: this.declaration.processTemplateId}；仅当 res.errno === 0 时把 res.data 写入 nodeList。（覆盖 `callId`: process__declareApply__c005__getNodesByTemplateId）；结果：审批流程卡片的节点链（含当前节点高亮 isCurrentProcessNode）渲染；无 processTemplateId 时卡片只能靠 recordId && record.processId 显示标题行。 （证据：`src/views/process/declareApply/declareApply.vue#L694-L696`, `src/views/process/declareApply/declareApply.vue#L826-L834`）

## 四、用户核心交互流

### 切换申报类型（`flow_switch_project_type`）
- **触发入口**：`请选择申报类型` / `@change="onProjectTypeChange"（el-select，:disabled="!canSelectProjectType"）`（`src/views/process/declareApply/declareApply.vue#L73-L85`）
- **前置条件**：canSelectProjectType 为真：newApplyMode 恒真；否则须 canEdit 且（无 recordId 或 Number(record.status) === STATUS_DRAFT）
  1. 条件：无条件（选择一个申报类型后） → onProjectTypeChange(typeId) 先从 projectTypeList 找到该项回填 projectTypeName，再清空 recordFormPages、pagesList、applyScanTabList 并把 formLoaded 置 false；当 typeId 非空时依次 await loadFormPages()、await loadApplyScanForms()（GET /admin/declaration/getUploadApplyProcess）、await $nextTick() 并 focusActiveTabAfterLoad()。（`callId`: process__declareApply__c006__getUploadApplyProcess） → 结果：主表单分页与「申报表上传」Tab 按新申报类型的表单重建，并自动聚焦到当前节点 Tab 或第一个表单页。 （`src/views/process/declareApply/declareApply.vue#L835-L848`, `src/views/process/declareApply/declareApply.vue#L505-L516`）

### 保存草稿或提交申报（`flow_save_and_submit`）
- **触发入口**：`保存草稿 / 提 交` / `@click="handleSave(false)" / @click="handleSave(true)"`（`src/views/process/declareApply/declareApply.vue#L175-L176`）
- **前置条件**：底部操作区可见（v-if="showFormFooter"）且不满足 isUploadApplyDocNode && canEditApplyDoc（该组合下底部按钮是「提交申报表」，走另一条流）；canEdit 为真（只读态、非当前处理人、已结束流程均为假）；projectTypeId 非空且 pagesList.length 非空
  1. 条件：无条件（点击时先做这三层前置判断） → handleSave(isSubmit) 先判 isUploadApplyDocNode && canEditApplyDoc，成立则转交 submitApplyScanForm()；再判 !canEdit 时 $message.warning('当前流程状态不可编辑') 后 return、!projectTypeId 时 $message.warning('请选择申报类型') 后 return；随后 collectAnswers(!isSubmit) 调用 this.$refs.declareFormRef.getPageAnswer(!ignoreEmpty, false) 收集答案，返回 -1（formRef 缺失或 pagesList 为空）时静默中止。 → 结果：校验通过后得到待提交的 formPages 答案结构；任一层不通过则停留在当前页。 （`src/views/process/declareApply/declareApply.vue#L1028-L1041`, `src/views/process/declareApply/declareApply.vue#L1021-L1027`）
  2. 条件：无条件（答案收集成功后） → 组装 params={formPages, declarationId, declarationSubject: declaration.declarationSubject, userId: getApplyUserId(), memberId:0, shId: this.$getShId(), formId, projectTypeId, projectType: projectTypeName}；当 this.recordId 存在且非 newApplyMode 时追加 recordId 与 id；saving=true 后以 const api = isSubmit ? declarationCommit : declarationCommitDraft 提交。（`callId`: process__declareApply__c008__declarationCommit, process__declareApply__c009__declarationCommitDraft） → 结果：失败时 $message.warning(res.errmsg || (isSubmit ? '提交失败' : '保存失败'))；草稿成功时 recordId=res.data||recordId、newApplyMode=false、提示「草稿已保存」并 await loadRecord()+loadFormPages()；提交成功时提示「提交成功」，用 (res.data && res.data.subjectId) || res.data || recordId 刷新 recordId 后 await loadRecord()+loadFormPages()+loadApplyScanForms()+focusActiveTabAfterLoad()，若 res.data.nodeType === 'uploadDeclareApplyDoc' 追加提示「提交成功，请上传申报表」。 （`src/views/process/declareApply/declareApply.vue#L1042-L1090`）

### 提交当前节点的申报表（`flow_submit_apply_scan`）
- **触发入口**：`提交申报表` / `@click="handleSave(true)"（v-else-if="isUploadApplyDocNode && canEditApplyDoc"）`（`src/views/process/declareApply/declareApply.vue#L171-L173`）
- **前置条件**：当前处理节点为 uploadDeclareApplyDoc 且 canEditApplyDoc 为真；applyScanTabList 中存在 isCurrentNode && !disabled 的申报表 Tab；record.processUserBo.processId 非空
  1. 条件：无条件（点击时先做前置校验） → submitApplyScanForm() 用 findIndex(item => item.isCurrentNode && !item.disabled) 定位申报表 Tab，<0 时提示「当前无可提交的申报表」；record.processUserBo.processId 为空时提示「缺少流程信息，无法提交」；再取 this.$refs[`applyScanRef-${applyIndex}`]（数组时取 [0]），非函数则提示「申报表未加载完成」；随后 await formRef.getAnswer(true, {showErrors: false})，若返回对象 status === -1 则切到该申报表 Tab，且仅当 answerResult.message 非空时 $message.warning(answerResult.message)，随后中止。 → 结果：表单校验通过后得到 answerData（answerResult?.data || answerResult），准备提交流程审批。 （`src/views/process/declareApply/declareApply.vue#L1092-L1119`）
  2. 条件：无条件（校验通过后） → 组装 auditParams={shId: this.$getShId(), userId: this.getApplyUserId(), processId: bo.processId, auditStatus: 1, auditRemark: '', curNodeId: bo.nodeId}，仅当 Array.isArray(answerData) && answerData.length 时附加 answer；saving=true 后 await auditProcess(auditParams) 请求 POST /admin/process/audit。（`callId`: process__declareApply__c010__auditProcess） → 结果：errno !== 0 时 $message.warning(res.errmsg || '提交失败')；成功提示「申报表提交成功」并 await loadRecord() + loadApplyScanForms() + focusActiveTabAfterLoad()，刷新流程状态与申报表 Tab。 （`src/views/process/declareApply/declareApply.vue#L1119-L1144`）

### 下载申报表（`flow_download_apply_doc`）
- **触发入口**：`下载申报表` / `@click="downloadApplyDoc"（两处：mult-form 插槽内与 el-tabs 分支内，均 v-if="applyItem.isCurrentNode && canEditApplyDoc"）`（`src/views/process/declareApply/declareApply.vue#L107-L111`, `src/views/process/declareApply/declareApply.vue#L139-L143`）
- **前置条件**：recordId 非空（否则提示「请先保存申报后再下载申报表」）；applyDocTemplates 非空（否则提示「暂无可下载的申报表模板」）
  1. 条件：仅在 applyDocTemplates.length !== 1（多于 1 个模板）时 → downloadApplyDoc() 把 selectedTemplateId 默认置为第一条模板 id 并 templateDialogVisible = true 打开「选择申报表模板」对话框；用户点「下 载」后 confirmDownloadApplyDoc() 校验 selectedTemplateId（为空提示「请选择申报表模板」），关闭对话框并调用 doDownloadApplyDoc(selectedTemplateId)。 → 结果：用户选定模板后进入实际下载；模板恰好 1 个时跳过该对话框，直接 doDownloadApplyDoc(applyDocTemplates[0].id)。 （`src/views/process/declareApply/declareApply.vue#L966-L986`, `src/views/process/declareApply/declareApply.vue#L181-L202`）
  2. 条件：无条件（进入实际下载后） → doDownloadApplyDoc(templateId) 先 this.$loading({lock:true, text:'正在下载...'}) 开启全屏 loading，再 GET /admin/declaration/getApplyDocByDeclarationRecordId（recordId、shId、templateId）；errno !== 0 时 $message.warning 后 return，res.data 非空时调用 this.downloadFileMixin({fileUrl: res.data, fileName: template?.docName || (pageTitle + '申报表'), windowOpen: false}) 触发文件下载，否则提示「未找到可下载的申报表文件」；catch 中 $message.error('下载失败')，finally 关闭 loading。（`callId`: process__declareApply__c007__getApplyDocByDeclarationRecordId） → 结果：拿到模板文件地址后以 windowOpen:false 调用 downloadFileMixin，走 XHR 拉取 blob + 动态 a 标签 click 触发下载（windowOpen:false 时不会进入 window.open 分支）；consoleH5 iframe 下改为复制链接并提示「请打开浏览器下载」。 （`src/views/process/declareApply/declareApply.vue#L987-L1020`, `src/common/mixin.js#L365-L380`）

### 打开申报记录并切换到指定记录（`flow_switch_record`）
- **触发入口**：`申报记录` / `@click="openMyRecordDialog"，弹窗回传 @select="switchToRecord"`（`src/views/process/declareApply/declareApply.vue#L6`, `src/views/process/declareApply/declareApply.vue#L206-L211`）
- **前置条件**：declareId 非空（否则提示「缺少申报主题」）
  1. 条件：无条件 → openMyRecordDialog() 调用子组件 this.$refs.myRecordDialog.open()，打开申报记录对话框（组件内部自行查询 getDeclarationRecordList）。 → 结果：弹出申报记录列表，并高亮 current-record-id。 （`src/views/process/declareApply/declareApply.vue#L769-L774`, `src/views/process/declareApply/declareApply.vue#L206-L211`）
  2. 条件：仅在回传 row 与当前 recordId 不同或处于 newApplyMode 时 → switchToRecord(row)：与当前记录相同则直接 this.$refs.myRecordDialog.close() 返回；否则 newApplyMode=false、清空 record/pagesList/applyScanTabList/formLoaded，用 this.$router.replace 把 query.recordId 更新为新 id，pageLoading=true 后 await loadRecord()（GET /admin/declaration/recordDetail），有 projectTypeId 时再 await loadFormPages()+await loadApplyScanForms()（GET /admin/declaration/getUploadApplyProcess）+$nextTick()+focusActiveTabAfterLoad()，finally 关闭对话框并复位 pageLoading。（`callId`: process__declareApply__c004__getDeclarationRecordDetail, process__declareApply__c006__getUploadApplyProcess） → 结果：页面按所选记录的流程状态/表单内容整体重载，URL query 同步为新 recordId（便于刷新与分享）。 （`src/views/process/declareApply/declareApply.vue#L776-L810`）

### 查看审核记录（`flow_view_process_log`）
- **触发入口**：`审核记录` / `@click="showProcessLog"（v-if="record.processId"）`（`src/views/process/declareApply/declareApply.vue#L28-L33`）
- **前置条件**：record.processId 非空（按钮不渲染，方法内也先判 if (!this.record.processId) return）
  1. 条件：无条件（record.processId 非空时） → showProcessLog() 调用 this.$refs.processLogVis.showProcessLog(this.record.processId)，打开共享组件 process-log-vis 展示该流程的审批日志（组件内部另含导出接口 exportProcessLog2Doc）。 → 结果：以 el-dialog「操作记录」弹层展示流程审核记录，可继续执行组件内的「下载操作记录」导出（exportProcessLog2Doc）。 （`src/views/process/declareApply/declareApply.vue#L630-L635`, `src/views/process/declareApply/declareApply.vue#L204`）

### 切换到下一个申报表单页 Tab（`flow_next_tab`）
- **触发入口**：`下一步` / `@click="goNextDeclareTab"（v-if="showNextStepBtn"）`（`src/views/process/declareApply/declareApply.vue#L177`）
- **前置条件**：showNextStepBtn 为真：canEdit 为真且 declareTabNames.length > 1 且 !isLastDeclareTab
  1. 条件：无条件（点击时） → goNextDeclareTab() 由 declareTabNames（pagesList 各页 id + applyScan-N）与 getActiveDeclareTabName()（有 declareFormRef 时取 formRef.baseActiveNames，否则取 applyScanActiveTab）定位当前 Tab，取下一个名称：有 this.$refs.declareFormRef 时调用其 setActivePage(nextName)，否则直接给 applyScanActiveTab 赋值；idx < 0 或已到最后一个时 return。 → 结果：mult-form 切到下一个表单页/申报表 Tab；已在最后一个 Tab 时按钮不显示（isLastDeclareTab）。 （`src/views/process/declareApply/declareApply.vue#L577-L590`, `src/views/process/declareApply/declareApply.vue#L402-L422`）

### 流程结束后再次申请（`flow_apply_again`）
- **触发入口**：`再次申请` / `@click="startNewApply"（v-if="showApplyAgainBtn"）`（`src/views/process/declareApply/declareApply.vue#L165-L170`）
- **前置条件**：showApplyAgainBtn 为真：!newApplyMode && recordId 非空且（isProcessEnded || isOverResubmitDeadline）
  1. 条件：无条件（点击时） → startNewApply() 置 newApplyMode=true，清空 recordId、record、recordFormPages、pagesList、applyScanTabList 并把 formLoaded 置 false；若 projectTypeId 仍有值则 await loadFormPages()、await loadApplyScanForms()（GET /admin/declaration/getUploadApplyProcess）、await $nextTick() 并 focusActiveTabAfterLoad()。（`callId`: process__declareApply__c006__getUploadApplyProcess） → 结果：回到空白新建申报态（onlyViewMode 因 newApplyMode 恒 false、canEdit 由 !!projectTypeId 决定），可重新填表并保存草稿或提交。 （`src/views/process/declareApply/declareApply.vue#L646-L660`, `src/views/process/declareApply/declareApply.vue#L270-L282`, `src/views/process/declareApply/declareApply.vue#L314-L319`）

### 返回工作台（`flow_go_back`）
- **触发入口**：`返 回` / `@click="goBack"`（`src/views/process/declareApply/declareApply.vue#L7`）
  1. 条件：无条件 → goBack() 执行 this.$router.push({path:'/dashboard/home'})，跳转到工作台首页。 → 结果：离开申报页进入 /dashboard/home；initPage 发现缺少 declareId 时也走同一跳转作为兜底。 （`src/views/process/declareApply/declareApply.vue#L643-L645`, `src/views/process/declareApply/declareApply.vue#L663-L667`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__declareApply__c001__getDeclarationDetail` | loadDeclaration | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | - | `src/views/process/declareApply/declareApply.vue#L702` |
| `process__declareApply__c002__projectTypes` | loadProjectTypes | `GET /admin/declaration/projectType/projectTypes` | `805ec84012f0e368df6ae3150171261ffe20c0cec68f60684f8a1a3179017f97` | - | `src/views/process/declareApply/declareApply.vue#L716-L719` |
| `process__declareApply__c003__getMyDeclarationRecords` | fetchMyDeclarationRecords | `POST /admin/declaration/simpleRecordList` | `acbb6debff02d26243751c7b115553139e6d3d905a51f33f989de056a20bf319` | if (!userId \|\| !this.declareId) { return []; } | `src/views/process/declareApply/declareApply.vue#L741-L747` |
| `process__declareApply__c004__getDeclarationRecordDetail` | loadRecord | `GET /admin/declaration/recordDetail` | `4a68e88a60e20c5ad6fb664eb68caf0effe501ad74437dd098d15bb6bfe61121` | - | `src/views/process/declareApply/declareApply.vue#L812` |
| `process__declareApply__c005__getNodesByTemplateId` | loadProcessNodes | `GET /admin/process/getNodesByTemplateId` | `1ef0f882a5bf1819e8439bee140c5f97fb8646cf9acad59a9855ec51bcf2dc6c` | - | `src/views/process/declareApply/declareApply.vue#L827-L830` |
| `process__declareApply__c006__getUploadApplyProcess` | loadApplyScanForms | `GET /admin/declaration/getUploadApplyProcess` | `7dfcda708f3096a831f3e1cbd491963e282ba4e80b936011f812b11696b48bd0` | if (!this.recordId \|\| !this.projectTypeId) { return; } | `src/views/process/declareApply/declareApply.vue#L908-L911` |
| `process__declareApply__c007__getApplyDocByDeclarationRecordId` | doDownloadApplyDoc | `GET /admin/declaration/getApplyDocByDeclarationRecordId` | `d9968f268ef3928756a1a1464579d6ed52b8839cae4e6069ede6f80cc9793b86` | - | `src/views/process/declareApply/declareApply.vue#L995-L999` |
| `process__declareApply__c008__declarationCommit` | 提交申报表 | `POST /admin/declaration/commit` | `696bd267b328780ab5592bc2462c7f2519bb9f2014a5ea55221170593dff9b90` | if (isSubmit) ; if (formPages === -1) { return; } | `src/views/process/declareApply/declareApply.vue#L1060` |
| `process__declareApply__c009__declarationCommitDraft` | 提交申报表 | `POST /admin/declaration/commitDraft` | `599f4448c0adf553f1672ed653b5ea5788028a3dae793f746c0c34cd35bc7ab9` | else of if (isSubmit) ; if (formPages === -1) { return; } | `src/views/process/declareApply/declareApply.vue#L1060` |
| `process__declareApply__c010__auditProcess` | submitApplyScanForm | `POST /admin/process/audit` | `ffd617feb679f7cdd2ad4bf7fb23a60ec6dc34c6e1ff786c225c836250d934fc` | - | `src/views/process/declareApply/declareApply.vue#L1133` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `process__declareApply__c008__declarationCommit` | `data.subjectId` | `subjectId` | 是 | - | `src/views/process/declareApply/declareApply.vue#L1077` |
| `process__declareApply__c008__declarationCommit` | `data.nodeType` | `nodeType` | 是 | - | `src/views/process/declareApply/declareApply.vue#L1085` |
| `process__declareApply__c009__declarationCommitDraft` | `data.subjectId` | `subjectId` | 是 | - | `src/views/process/declareApply/declareApply.vue#L1077` |
| `process__declareApply__c009__declarationCommitDraft` | `data.nodeType` | `nodeType` | 是 | - | `src/views/process/declareApply/declareApply.vue#L1085` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__multForm__multForm`（`src/components/xhyForm/multForm/multForm.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__declaration__declareMyRecordDialog`（`src/components/declaration/declareMyRecordDialog.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `constant__dashboard__home`（参数：无，`src/views/process/declareApply/declareApply.vue#L644`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__multForm__multForm`：主表单容器 mult-form（tag mult-form）承担申报表单分页渲染、Tab 切换（setActivePage / setActivePageByIndex）与 getPageAnswer 答案收集，内部另含 reorderAnswers、deleteAnswerById 等接口。（`src/views/process/declareApply/declareApply.vue#L91-L100`, `src/views/process/declareApply/declareApply.vue#L949-L965`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：申报表上传 Tab 的 form-list（tag form-list）按节点渲染申报表字段，接受 material-reject-field-marks / material-reject-page-id 以标红退回字段，内部含 regionList、people_member 等 19 个接口。（`src/views/process/declareApply/declareApply.vue#L112-L128`, `src/views/process/declareApply/declareApply.vue#L144-L156`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：点击「审核记录」通过 ref.processLogVis.showProcessLog(record.processId) 打开审批日志组件，组件内部含 exportProcessLog2Doc 导出能力。（`src/views/process/declareApply/declareApply.vue#L204`, `src/views/process/declareApply/declareApply.vue#L630-L635`）
- **[shared_component_open]** `comp__components__declaration__declareMyRecordDialog`：点击「申报记录」打开 declare-my-record-dialog，通过 ref.open()/close() 控制，@select 回传所选记录交父页 switchToRecord 处理。（`src/views/process/declareApply/declareApply.vue#L206-L211`, `src/views/process/declareApply/declareApply.vue#L769-L774`）
- **[route_navigation]** `constant__dashboard__home`：「返 回」按钮 goBack 以 $router.push({path:'/dashboard/home'}) 跳工作台；缺少 declareId 时 initPage 也调用该跳转兜底。（`src/views/process/declareApply/declareApply.vue#L643-L645`, `src/views/process/declareApply/declareApply.vue#L663-L667`）
- **[file_export]** `src/common/mixin.js#downloadFileMixin`：doDownloadApplyDoc 拿到申报表文件地址后调用 downloadFileMixin 下载（windowOpen:false 时以 blob + a.click 下载；consoleH5 iframe 下改为复制链接并提示在浏览器中打开）。（`src/views/process/declareApply/declareApply.vue#L1004-L1013`, `src/common/mixin.js#L365-L398`）
- **[other]** `localStorage:minaConsoleIframeUserId`：getApplyUserId() 默认取 $getAdminId()，仅当 window.xhyIframeSource === 'consoleH5' 时改为优先读取 localStorage 的 minaConsoleIframeUserId；该 userId 参与我的申报记录查询与处理人权限判定。（`src/views/process/declareApply/declareApply.vue#L636-L641`）

- **边界/异常**：$route.query 缺少 declareId → initPage 立即 $message.warning('缺少申报主题') 并 goBack() 跳 /dashboard/home 后 return，loadDeclaration / loadProjectTypes / getMyDeclarationRecords / loadRecord / getUploadApplyProcess / getNodesByTemplateId 全部不发起。（`src/views/process/declareApply/declareApply.vue#L661-L667`）
- **边界/异常**：/admin/declaration/detail 或 /admin/declaration/recordDetail 返回 errno !== 0 → 分别只 $message.warning(res.errmsg) 后 return：declaration/record 保持空对象，导致 formId、processTemplateId、processUserBo、formPages 等派生状态缺失（流程卡片与部分底部按钮不渲染）。（`src/views/process/declareApply/declareApply.vue#L701-L707`, `src/views/process/declareApply/declareApply.vue#L811-L817`）
- **边界/异常**：/admin/declaration/projectType/projectTypes 抛异常或返回空 → catch 分支把 projectTypeList 置为 []（返回空数组时同样为空）；若 record.projectTypeId 也未回填，则页面停留在「请先选择申报类型」，既不自动选中类型也不会加载表单。（`src/views/process/declareApply/declareApply.vue#L714-L724`, `src/views/process/declareApply/declareApply.vue#L686-L693`）
- **边界/异常**：无 recordId 进入且 fetchMyDeclarationRecords 返回空数组 → tryLoadExistingRecord 直接返回、recordId 保持空串，页面进入空白新建申报态并展示「当前为新建申报，填写后可保存草稿或提交」。（`src/views/process/declareApply/declareApply.vue#L754-L756`, `src/views/process/declareApply/declareApply.vue#L423-L429`）
- **边界/异常**：downloadApplyDoc 在 recordId 为空或 applyDocTemplates 为空时 → 分别提示「请先保存申报后再下载申报表」「暂无可下载的申报表模板」，不发起 /admin/declaration/getApplyDocByDeclarationRecordId。（`src/views/process/declareApply/declareApply.vue#L966-L972`）
- **边界/异常**：下载接口成功但 res.data 为空 → 提示「未找到可下载的申报表文件」，不调用 downloadFileMixin 触发下载；接口异常则 catch 中 $message.error('下载失败')。（`src/views/process/declareApply/declareApply.vue#L1000-L1016`）
- **边界/异常**：submitApplyScanForm 找不到 isCurrentNode && !disabled 的申报表 Tab，或取不到 applyScanRef-N → 分别提示「当前无可提交的申报表」与「申报表未加载完成」并中止；record.processUserBo.processId 为空时提示「缺少流程信息，无法提交」。（`src/views/process/declareApply/declareApply.vue#L1093-L1105`）
- **边界/异常**：申报表 formRef.getAnswer 返回 status === -1（校验未通过） → 自动切到对应申报表 Tab（declareFormRef.setActivePage 或 applyScanActiveTab 赋值），且仅当 answerResult.message 非空时 $message.warning(answerResult.message)，随后中止，不调用 /admin/process/audit。（`src/views/process/declareApply/declareApply.vue#L1106-L1118`）
- **边界/异常**：handleSave 中 collectAnswers 返回 -1（this.$refs.declareFormRef 缺失或 pagesList 为空） → handleSave 直接 return，既无 warning 也无提示，属于静默中止分支。（`src/views/process/declareApply/declareApply.vue#L1021-L1027`, `src/views/process/declareApply/declareApply.vue#L1038-L1041`）
- **边界/异常**：初始化或保存/提交过程中接口在 HTTP 层 reject（网络/HTTP 异常，而非业务 res.errno !== 0） → initPage、switchToRecord、loadFormPages、handleSave、submitApplyScanForm 均用 try/finally 包裹但没有 catch：全局 Axios 响应拦截器先弹出「后台不能连接…」错误，finally 只复位 pageLoading/saving，方法内成功提示与后续刷新步骤都不执行；initPage 的 rejection 因 created 未 await 而成为未捕获 rejection。（`src/views/process/declareApply/declareApply.vue#L672-L699`, `src/views/process/declareApply/declareApply.vue#L798-L809`, `src/views/process/declareApply/declareApply.vue#L855-L872`, `src/views/process/declareApply/declareApply.vue#L1057-L1090`, `src/views/process/declareApply/declareApply.vue#L1131-L1144`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：onlyViewMode 为真（query.onlyView ∈ ['1',1,true,'true']，或 isProcessEnded，或驳回重填已过 resubmitDeadline） → canEdit=false ⇒ 主表单 :disabled、申报类型不可选、底部 保存草稿/提 交/下一步 均不渲染；只有流程结束或超期时才显示「再次申请」。（`src/views/process/declareApply/declareApply.vue#L270-L282`, `src/views/process/declareApply/declareApply.vue#L472-L504`）
- **边界/异常**：用户在「选择申报表模板」对话框中未选择模板即点「下 载」 → confirmDownloadApplyDoc 提示「请选择申报表模板」后 return，不发起下载请求（默认值仅在打开对话框时被置为第一条模板 id）。（`src/views/process/declareApply/declareApply.vue#L980-L986`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：主表单与申报表字段渲染封装在共享组件 mult-form（内部 2 个接口）与 form-list（内部 19 个接口）中；申报表 Tab 字段取自 getApplyScanTabFields(applyItem)（优先 pageFieldAnswers[0].fields，回退 applyItem.fields），组件内部交互未在本页入口切片内展开。（`src/views/process/declareApply/declareApply.vue#L91-L128`, `src/views/process/declareApply/declareApply.vue#L601-L611`）
- **[runtime_dependent]**（`refId=None`）：hasProcessEditPermission 用 getApplyUserId() 与 record.processUserBo.userIds 做字符串包含判断（userIds 非空时），userId 默认 $getAdminId()、consoleH5 iframe 下优先 localStorage.minaConsoleIframeUserId；最终可编辑性同时取决于后端返回的 status / processStatus / processUserBo.nodeType 组合。（`src/views/process/declareApply/declareApply.vue#L341-L352`, `src/views/process/declareApply/declareApply.vue#L353-L355`, `src/views/process/declareApply/declareApply.vue#L636-L641`）
- **[other]**（`refId=None`）：表单页数据由 FormUtils.getFormPageList / FormUtils.handleFormPage 动态组装，具体字段渲染依赖运行时后端下发的表单配置。（`src/views/process/declareApply/declareApply.vue#L849-L873`, `src/views/process/declareApply/declareApply.vue#L1057-L1060`）
