# `/project/recordDetail` — 项目评审 > 申报详情

- **`pageId`**：`project__recordDetail` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/project/declaration/recordDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3466-L3473`

## 一、页面概览

「申报详情」页（/project/recordDetail）位于「项目评审 -> 申报详情」，是单条项目申报记录的详情页：展示流程节点条、申报类型/申报编号/待评对象、申报表单页签、专家评审轮次、审核记录与合并申报列表。左侧菜单显隐由后端下发的 res.path 重算 meta.hidden 决定（只影响导航），已登录用户可通过 URL 直达且本路由无 meta.adminPerm 限制。首屏由 created → init() 串行拉取 /admin/declaration/recordDetail、/admin/declaration/detail、/admin/process/getNodesByTemplateId、/admin/declaration/projectType/projectTypes，并在不 await 的情况下补查 /admin/declaration/simpleRecordList 补齐合并申报单位名。页内提供申报编号生成（/admin/declaration/genRecordNo）、申报类型修改（/admin/declaration/projectType/changeType）、申请表下载（/admin/declaration/getApplyDocByDeclarationRecordId）以及合并申报子记录跳转，并挂载 declaration-form-tabs-container、expertView、process-log-vis、process-form-vis、fixed-bottom-btn 等共享组件。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「项目评审 -> 申报详情」进入 /project/recordDetail；上游真实入口为「项目申报记录」列表行内「详情」按钮（declarationRecord.vue#recordDetail）、「综评管理」列表「详情」按钮（finalCommentManagement.vue#recordDetail）以及「专家评审管理」的「分配专家 / 专家评分」页签 detail()（AssignExpertTab.vue / ExpertReviewTab.vue），均以 query id 打开（部分入口还附带 reviewed/canEditor/nodeType 或 hasVerify，本页只读取 id）；页面内点击合并申报子项会经 /redirect/project/recordDetail 中转后以新 id 重新进入本页。
- **URL 参数**：id=申报记录 ID（recordId），用于 /admin/declaration/recordDetail 查询、申请表下载与编号生成

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/recordDetail`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中静态声明，meta 仅含 title: '申报详情'，未声明 hidden 也未声明 adminPerm，且不在 permission.js 的硬编码隐藏名单内
- 左侧导航显隐由 permission.js 第 42–44 行按后端下发的 res.path 重算 child.meta.hidden：后端菜单返回 /project/recordDetail 时左侧显示，未返回时隐藏；该计算只影响左侧菜单展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内：permission.js 第 160–168 行在 shId/adminId/Authorization 任一缺失时 next({path: '/login', query})，进入本页前须通过登录态校验
- 登录后由 loadChamberRoutes → getAddRoute 计算菜单并 router.addRoutes 全量注册动态路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 meta.adminPerm，所以不按后端菜单路径拦截 URL 直达，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 整页根节点与操作区仅在 hasLoaded === true 时渲染（<div v-if="hasLoaded" id="recordDetail">）；内层 <div v-loading="!hasLoaded"> 位于该 v-if 之内，只有 hasLoaded 为真时才会渲染，因此 loading 遮罩实际永不出现（该绑定在运行时恒为假，属无效指令）；首屏请求失败时页面呈现空白而不是载入态
- 「编辑申报类型」图标仅在 showEditProjectTypeBtn 为真时显示：projectTypeList.length > 0 && this.$perm('declarationRecord.update')
- 「生成」编号按钮仅在 showGenRecordNoBtn 为真时显示：!this.record.recordNo && this.$perm('declarationRecord.update')，并带 :loading="genRecordNoLoading" 与 v-prevent-re-click
- 「合并申报」卡片仅在 refSubRecords && refSubRecords.length > 0 时渲染，子项单位名仅在 refSubRecordCompanies[item.id] 有值时以（单位名）形式追加显示
- 右侧「审核记录」卡片内 examine-record 仅在 record && record.processId 为真时挂载
- 流程节点条：命中当前节点的节点名标红（:style="record.processUserBo && item.id === record.processUserBo.nodeId ? 'color: red;' : ''"），非末节点后渲染右箭头（v-if="index !== nodeList.length - 1"）
- 表单页签与字段编辑受 recordDisabled = !this.$perm('declarationRecord.update') 控制（:record-disabled 传入 declaration-form-tabs-container，:is-audit-mode="false"）
- 修改申报类型弹窗 :close-on-click-modal="false"，@close 时重置 editProjectTypeId；弹窗「确 定」按钮带 v-prevent-re-click

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 8 条后端接口契约：xhy-declare-service 的 /admin/declaration/recordDetail、/admin/declaration/simpleRecordList、/admin/declaration/detail、/admin/declaration/getApplyDocByDeclarationRecordId、/admin/declaration/projectType/projectTypes、/admin/declaration/genRecordNo、/admin/declaration/projectType/changeType 与 xhy-api 的 /admin/process/getNodesByTemplateId，均经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 自动注入 shId / branchId 并附加 MD5 sign 签名头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 钩子直接调用 this.init()，未 await） → init() 先将 hasLoaded 置 false，从 $route.query 取出 id 写入 recordDetailId，再 await getDeclarationRecordDetail({recordId: id}) 拉取申报记录主体、流程节点与表单页数据。（覆盖 `callId`: project__recordDetail__c001__getDeclarationRecordDetail）；结果：写入 record、declarationSubject（Number 转换）、declarationId、userId；errno !== 0 时 $message.warning(res.errmsg) 并 return，init 中断；hasLoaded 保持 false，根节点 v-if="hasLoaded" 不渲染、内层 v-loading="!hasLoaded" 也随之不渲染，页面为空白（不存在 loading 遮罩）。 （证据：`src/views/project/declaration/recordDetail.vue#L227-L229`, `src/views/project/declaration/recordDetail.vue#L253-L264`）
2. **[created]** 条件：仅在第 1 步 errno === 0（未 return）时，await 串行执行 → await getDeclarationDetail({id: this.declarationId}) 拉取申报详情：写入 formId（res?.formId || ''）与 declarationDetail，并按 res?.docTemplates 是否非空设置 shoDocTemplateDownload 与 applyDocTemplates。（覆盖 `callId`: project__recordDetail__c004__getDeclarationDetail）；结果：确定表单 formId 与申请表模板列表；errno !== 0 时仅从 getDeclarationDetail() 内部 warning 并 return（不会中断 init），getDeclarationForm/getNodeList/getProjectTypes、合并申报补查与 hasLoaded=true 仍照常执行；此时 declarationDetail 保持空对象，getNodeList 以 undefined 的 processTemplateId 发请求，申请表模板下载入口也不会出现。 （证据：`src/views/project/declaration/recordDetail.vue#L265`, `src/views/project/declaration/recordDetail.vue#L324-L335`）
3. **[created]** 条件：无条件（依赖第 1 步返回的 formPages） → await getDeclarationForm(formPages)：调用 FormUtils.handleFormPage(formPages) 把表单页数据转换为 pagesList——转换主体在前端完成，但 paramType 为 selectWithDataSource 且有答案的字段会经 syncAnswerByOption 按答案项并行请求 GET /admin/dataSource/getDataById（api/xhyForm.js#getDataById）回填选项文案；该间接请求不在本页 8 条契约调用点内。；结果：得到 declaration-form-tabs-container 的 :pages-list 数据源，按节点顺序混排表单页/申报表/问询页签。 （证据：`src/views/project/declaration/recordDetail.vue#L266`, `src/views/project/declaration/recordDetail.vue#L340-L342`, `src/utils/formUtils.js#L301-L349`, `src/api/xhyForm.js#L279-L281`）
4. **[created]** 条件：无条件（依赖第 2 步写入的 declarationDetail.processTemplateId），await 串行执行 → await getNodeList()：调用 /admin/process/getNodesByTemplateId，入参 shId = this.$getShId()、templateId = this.declarationDetail.processTemplateId，结果写入 nodeList = res.data || []。（覆盖 `callId`: project__recordDetail__c003__getNodesByTemplateId）；结果：得到顶部流程节点条数据；接口未做 errno 判断，data 为空时 nodeList 退化为空数组。 （证据：`src/views/project/declaration/recordDetail.vue#L267`, `src/views/project/declaration/recordDetail.vue#L313-L319`）
5. **[created]** 条件：无条件（getProjectTypes 内部仅在 this.declarationId 为空时提前 return），await 串行执行 → 先把第 1 步响应中的 processUserBo 写入 currentProcessUserBo，再 await getProjectTypes()：调用 /admin/declaration/projectType/projectTypes，入参 shId = this.$getShId()、declareId = this.declarationId，结果写入 projectTypeList = res || []。（覆盖 `callId`: project__recordDetail__c006__projectTypes）；结果：projectTypeList 决定「编辑申报类型」入口是否出现，currentProcessUserBo 供流程相关展示使用。 （证据：`src/views/project/declaration/recordDetail.vue#L269-L273`, `src/views/project/declaration/recordDetail.vue#L402-L413`）
6. **[created]** 条件：仅在 this.refSubRecords.length 非 0 且 this.declarationId 非空时发包（fillRefSubRecordCompany 内部守卫），调用处未加 await → init() 先把第 1 步响应中的 refSubRecords 写入 data（this.refSubRecords = res.refSubRecords || []），随即同步发起 fillRefSubRecordCompany()（未 await、不阻塞后续渲染）；该方法 POST /admin/declaration/simpleRecordList，入参 shId、declarationId、recordIds=refSubRecords.map(item => item.id)，按返回的 finishCompany || companyName 取逗号前第一家单位名构建 recordId → 单位名映射，整体替换 refSubRecordCompanies。（覆盖 `callId`: project__recordDetail__c002__getDeclarationSimpleRecordList）；结果：补齐「合并申报」列表的单位名展示；该请求与 hasLoaded = true 同步发起、无 await 阻塞、异步并发完成，失败时 catch 仅 console.error，不影响列表与详情渲染。 （证据：`src/views/project/declaration/recordDetail.vue#L275-L280`, `src/views/project/declaration/recordDetail.vue#L288-L308`）

## 四、用户核心交互流

### 生成申报编号（`flow_generate_record_no`）
- **触发入口**：`生成` / `@click="generateRecordNo"（el-button type="text"，v-prevent-re-click，:loading="genRecordNoLoading"）`（`src/views/project/declaration/recordDetail.vue#L40-L46`）
- **前置条件**：showGenRecordNoBtn 为真：!this.record.recordNo && this.$perm('declarationRecord.update')；方法内再次判空：!this.recordDetailId || this.record.recordNo 时直接 return（不发包）
  1. 条件：无条件 → generateRecordNo()：置 genRecordNoLoading=true，await generateDeclarationRecordNo({recordId: this.recordDetailId}) 按当前申报模板的编号规则补号。（`callId`: project__recordDetail__c007__generateDeclarationRecordNo） → 结果：errno !== 0 时 warning(errmsg)；res.data 为空时 warning('未设置项目编号生成规则！无法生成！')；成功则 $set(this.record, 'recordNo', recordNo) 并 success('申报编号已生成')；异常 error('生成申报编号失败')；finally 复位 genRecordNoLoading=false。 （`src/views/project/declaration/recordDetail.vue#L418-L441`）

### 修改申报记录的申报类型（`flow_edit_project_type`）
- **触发入口**：`编辑申报类型（申报类型旁的铅笔图标）` / `@click="openProjectTypeDialog"`（`src/views/project/declaration/recordDetail.vue#L26-L32`）
- **前置条件**：showEditProjectTypeBtn 为真：projectTypeList.length > 0 && this.$perm('declarationRecord.update')；record.projectType 为空时弹窗内不回填初始值
  1. 条件：无条件 → openProjectTypeDialog()：按 record.projectType 在 projectTypeList 中按名称匹配回填 editProjectTypeId（匹配不到置 null），置 projectTypeDialogVis=true 打开「修改申报类型」弹窗，下拉选项来自 projectTypeList。 → 结果：弹窗展示可清空（clearable）的申报类型 el-select。 （`src/views/project/declaration/recordDetail.vue#L446-L455`, `src/views/project/declaration/recordDetail.vue#L118-L148`）
  2. 条件：仅在点击弹窗「确 定」时 → confirmProjectTypeChange()：if (!this.editProjectTypeId) 则 warning('请选择申报类型') 并 return；若所选类型 name === record.projectType 则直接关闭弹窗 return（两种情况都不发包）。 → 结果：前端拦截未选择与未变更两类无效提交。 （`src/views/project/declaration/recordDetail.vue#L468-L480`）
  3. 条件：仅在已选择不同类型且通过 $confirm('修改申报类型可能会影响现有申报/评审信息，请确认是否继续操作？', '提示') 时 → POST /admin/declaration/projectType/changeType，参数 typeId=editProjectTypeId、recordId=this.recordDetailId、userId=this.userId || this.$getAdminId()。（`callId`: project__recordDetail__c008__declarationChangeProjectType） → 结果：errno === 0 时 success(res.errmsg || '修改成功')、关闭弹窗并 await this.init() 重新初始化整页；否则 warning(res.errmsg || '修改失败')，弹窗保留。 （`src/views/project/declaration/recordDetail.vue#L482-L517`, `src/views/project/declaration/recordDetail.vue#L501`）

### 下载申报表模板文件（`flow_download_apply_doc`）
- **触发入口**：`申请表下载下拉（下拉项文案为模板 docName）` / `declaration-form-tabs-container 内 el-dropdown @command="handleDownloadApplyDoc" → $emit('download-apply-doc', templateId) → 本页 @download-apply-doc="downloadApplyDoc"`（`src/views/project/declaration/recordDetail.vue#L57-L70`, `src/components/declaration/declarationFormTabsContainer.vue#L61-L70`, `src/components/declaration/declarationFormTabsContainer.vue#L477-L479`）
- **前置条件**：shoDocTemplateDownload === true && applyDocTemplates.length > 0（由 /admin/declaration/detail 返回的 docTemplates 决定）；当前的表单页签落在字段渲染分支（#applyDoc 插槽存在）
  1. 条件：无条件 → downloadApplyDoc(templateId)：先 open 全屏 loading「正在下载...」，再 await getApplyDocByDeclarationRecordId({recordId: this.recordDetailId, shId: this.$getShId(), templateId})；成功取到 res.data 后调用 downloadFileMixin({fileUrl, fileName: template?.docName || (declarationDetail?.title || '项目申报') + '申请表', windowOpen: false}) 以 blob + a[download] 触发浏览器下载。（`callId`: project__recordDetail__c005__getApplyDocByDeclarationRecordId） → 结果：errno !== 0 时 warning(res.errmsg)；res.data 为空时 warning('未找到申请表文件')；异常时 error('下载失败')；finally 关闭 loading。 （`src/views/project/declaration/recordDetail.vue#L363-L397`, `src/common/mixin.js#L365-L419`）

### 查看合并申报的子申报记录详情（`flow_go_sub_record`）
- **触发入口**：`合并申报列表项「查看详情」` / `@click="goToSubRecordDetail(item)"`（`src/views/project/declaration/recordDetail.vue#L85-L101`）
- **前置条件**：refSubRecords && refSubRecords.length > 0（外层卡片 v-if）；item 与 item.id 非空（方法内 if (!item || !item.id) return）
  1. 条件：无条件 → goToSubRecordDetail(item)：this.$router.replace({path: '/redirect/project/recordDetail', query: {id: item.id}}) —— 由 /redirect/:path 中转组件把路径还原为 /project/recordDetail 并以子记录 id 重新进入本页。 → 结果：页面以子申报记录 id 重新挂载，created → init() 重新串行拉取详情；因使用 replace，浏览历史中不新增记录。 （`src/views/project/declaration/recordDetail.vue#L534-L540`, `src/views/redirect/index.vue#L1-L7`, `src/router/index.js#L176-L177`）

### 在问询节点打开共享流程表单弹窗提交问询（`flow_inquiry_ask`）
- **触发入口**：`询问（申报表单页签右上操作区按钮）` / `declaration-form-tabs-container 内 el-button @click="handleInquiryAsk" → $emit('inquiry-ask') → 本页 @inquiry-ask="handleInquiryAsk"`（`src/views/project/declaration/recordDetail.vue#L57-L70`, `src/components/declaration/declarationFormTabsContainer.vue#L109-L120`, `src/components/declaration/declarationFormTabsContainer.vue#L481-L483`）
- **前置条件**：共享组件 isInquiryAsk 为真：record?.processUserBo?.nodeType === 'inquiryAsk'；本页方法内 if (!this.record?.processUserBo) 时 warning('流程信息不存在') 并返回
  1. 条件：无条件 → handleInquiryAsk()：this.$refs['processFormVis'].init(this.record.processUserBo || {}) 打开共享流程表单弹窗（标题按 nodeType 显示「询问」），提交由组件内部调用 auditProcess，成功后 $emit('processFormFinishSave') → 本页 processFormFinishSave() → this.init() 重新加载。 → 结果：问询内容经共享组件提交，本页只负责打开弹窗并在成功后重新初始化。 （`src/views/project/declaration/recordDetail.vue#L522-L528`, `src/views/project/declaration/recordDetail.vue#L115-L116`, `src/components/declaration/processFormVis.vue#L120-L133`, `src/components/declaration/processFormVis.vue#L183-L188`）

### 在专家评审区域结束当前轮次并刷新详情（`flow_end_expert_round`）
- **触发入口**：`结束当前轮次（专家评审卡片右上按钮）` / `expertView 内部 @click="endRound(currentRound)" → $confirm 确认 → finishExpertComment → $emit('updateInit') → 本页 @updateInit="init"`（`src/views/project/declaration/recordDetail.vue#L72-L75`, `src/views/project/declaration/expertView.vue#L30`, `src/views/project/declaration/expertView.vue#L312-L327`）
- **前置条件**：currentRound && currentRound.nodeType === 'expertComment' && currentRound.status === 1（按钮显示条件）；用户在 $confirm('确认结束「该节点名」轮次吗？') 中确认
  1. 条件：无条件 → 共享组件 endRound 提交 finishExpertComment({shId, processIds, nodeId, nodeType: 'expertComment', processType: 1})；errno === 0 时 $emit('updateInit') 触发本页 init() 重新执行首屏串行请求，同时组件内重新拉取轮次列表。 → 结果：轮次结束后整页详情（流程节点、表单、审核记录等）按最新状态刷新。 （`src/views/project/declaration/expertView.vue#L312-L327`, `src/views/project/declaration/recordDetail.vue#L74`, `src/views/project/declaration/recordDetail.vue#L245-L247`）

### 返回上一页并关闭当前页签（`flow_return_parent`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/project/declaration/recordDetail.vue#L110`）
  1. 条件：无条件 → returnParentPage()：先 $closeTagView() 关闭当前 tag 页签，再 $router.back(-1) 回退上一页，最后 sessionStorage.clear() 清空会话级存储。 → 结果：离开申报详情页并回到上游列表页，当前会话的 sessionStorage 缓存被清空。 （`src/views/project/declaration/recordDetail.vue#L356-L360`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__recordDetail__c001__getDeclarationRecordDetail` | 初始化/加载 | `GET /admin/declaration/recordDetail` | `4a68e88a60e20c5ad6fb664eb68caf0effe501ad74437dd098d15bb6bfe61121` | - | `src/views/project/declaration/recordDetail.vue#L257` |
| `project__recordDetail__c002__getDeclarationSimpleRecordList` | fillRefSubRecordCompany | `POST /admin/declaration/simpleRecordList` | `acbb6debff02d26243751c7b115553139e6d3d905a51f33f989de056a20bf319` | if (!this.refSubRecords.length \|\| !this.declarationId) return; | `src/views/project/declaration/recordDetail.vue#L291-L295` |
| `project__recordDetail__c003__getNodesByTemplateId` | getNodeList | `GET /admin/process/getNodesByTemplateId` | `1ef0f882a5bf1819e8439bee140c5f97fb8646cf9acad59a9855ec51bcf2dc6c` | - | `src/views/project/declaration/recordDetail.vue#L314-L317` |
| `project__recordDetail__c004__getDeclarationDetail` | 初始化/加载 | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | - | `src/views/project/declaration/recordDetail.vue#L325` |
| `project__recordDetail__c005__getApplyDocByDeclarationRecordId` | downloadApplyDoc | `GET /admin/declaration/getApplyDocByDeclarationRecordId` | `d9968f268ef3928756a1a1464579d6ed52b8839cae4e6069ede6f80cc9793b86` | - | `src/views/project/declaration/recordDetail.vue#L371-L375` |
| `project__recordDetail__c006__projectTypes` | getProjectTypes | `GET /admin/declaration/projectType/projectTypes` | `805ec84012f0e368df6ae3150171261ffe20c0cec68f60684f8a1a3179017f97` | - | `src/views/project/declaration/recordDetail.vue#L405-L408` |
| `project__recordDetail__c007__generateDeclarationRecordNo` | 生成 | `POST /admin/declaration/genRecordNo` | `853c53d028a9386b15e2f7ed5afa239836c356f4085137480fcc9d976940bf82` | if (!this.recordDetailId \|\| this.record.recordNo) { return; } | `src/views/project/declaration/recordDetail.vue#L424` |
| `project__recordDetail__c008__declarationChangeProjectType` | 确 定 | `POST /admin/declaration/projectType/changeType` | `fa899017736b9d5562e319fe68d1120e197e4c36653162631c921f47cebb4189` | if (!this.editProjectTypeId) { this.$message.warning('请选择申报类型'); return; } ; if (selectedType && selectedType.name === this.record.projectType) { this.projectTypeDialogVis = false; | `src/views/project/declaration/recordDetail.vue#L501` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__recordDetail__c001__getDeclarationRecordDetail` | `data.processUserBo` | `processUserBo` | 是 | - | `src/views/project/declaration/recordDetail.vue#L270` |
| `project__recordDetail__c001__getDeclarationRecordDetail` | `data.refSubRecords` | `refSubRecords` | 是 | - | `src/views/project/declaration/recordDetail.vue#L276` |
| `project__recordDetail__c004__getDeclarationDetail` | `data.formId` | `formId` | 是 | - | `src/views/project/declaration/recordDetail.vue#L328` |
| `project__recordDetail__c004__getDeclarationDetail` | `data.docTemplates` | `docTemplates` | 是 | - | `src/views/project/declaration/recordDetail.vue#L330` |
| `project__recordDetail__c004__getDeclarationDetail` | `data.docTemplates.length` | `docTemplates.length` | 是 | - | `src/views/project/declaration/recordDetail.vue#L330` |
| `project__recordDetail__c004__getDeclarationDetail` | `data.docTemplates` | `docTemplates` | 是 | - | `src/views/project/declaration/recordDetail.vue#L332` |
| `project__recordDetail__c004__getDeclarationDetail` | `data.docTemplates` | `docTemplates` | 是 | - | `src/views/project/declaration/recordDetail.vue#L334` |
| `project__recordDetail__c004__getDeclarationDetail` | `data.docTemplates.length` | `docTemplates.length` | 是 | - | `src/views/project/declaration/recordDetail.vue#L334` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__declaration__declarationFormTabsContainer`（`src/components/declaration/declarationFormTabsContainer.vue`，确定性：`conditional`）
  - `comp__views__project__declaration__expertView`（`src/views/project/declaration/expertView.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`conditional`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `replace` → `/redirect/project/recordDetail`（参数：id，`src/views/project/declaration/recordDetail.vue#L536-L539`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__declaration__declarationFormTabsContainer`：页面主体挂载申报表单页签容器（:is-audit-mode="false"、:record-disabled、:edit-field-api、:node-list），承担表单页/申报表/问询页签展示与按节点混排；非审核模式下表单页/申报表字段是否可编辑由 recordDisabled = !$perm('declarationRecord.update') 决定（getPageDisabled 与 getApplyItemDisabled 均直接返回 recordDisabled，disabled 为 false 时 edit-form-answer 会出现内联编辑入口并调用 :edit-field-api 保存），问询页签恒为 disabled；容器向上抛 download-apply-doc 与 inquiry-ask 事件，内部含 getInquiryProcess、getUploadApplyProcess 两个接口。（`src/views/project/declaration/recordDetail.vue#L57-L70`, `src/components/declaration/declarationFormTabsContainer.vue#L595-L612`）
- **[shared_component_open]** `comp__views__project__declaration__expertView`：左侧「专家评审」卡片挂载 expertView（:recordDetail="true"），展示评审轮次与专家节点，绑定 @updateInit="init"；组件内「结束当前轮次」会调用 finishExpertComment 成功后触发 updateInit 让本页整体重新初始化（内部 9 个接口不在本页契约内）。（`src/views/project/declaration/recordDetail.vue#L72-L75`, `src/views/project/declaration/expertView.vue#L312-L327`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：右侧「审核记录」卡片在 record && record.processId 为真时挂载 examine-record，其 mounted 经 $nextTick 调用 process-log-vis.showProcessLog(processId, false) 以非弹窗方式加载流程审核记录（内部由 process-log 组件的 showProcessLog 调 searchProcessLogs）；弹窗标题栏的「下载操作记录」图标才走 handleExportProcessLog → exportProcessLog2Doc，与记录加载不是同一条链路。（`src/views/project/declaration/recordDetail.vue#L79-L83`, `src/views/project/declaration/recordComponent/examineRecord.vue#L3`, `src/views/project/declaration/recordComponent/examineRecord.vue#L38-L42`, `src/components/declaration/processLogVis.vue#L45-L62`, `src/components/declaration/processLog.vue#L210-L220`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：底部固定按钮容器仅承载「返 回」按钮（详情页无可提交的审核动作）。（`src/views/project/declaration/recordDetail.vue#L106-L112`）
- **[shared_component_open]** `comp__components__declaration__processFormVis`：独立挂载共享流程表单弹窗（ref="processFormVis"，@processFormFinishSave="processFormFinishSave"）：询问入口 init(record.processUserBo) 唤起，内部提交 /admin/process/auditProcess，成功后 emit processFormFinishSave 让本页 init() 重新加载。（`src/views/project/declaration/recordDetail.vue#L115-L116`, `src/views/project/declaration/recordDetail.vue#L522-L528`, `src/components/declaration/processFormVis.vue#L135-L193`）
- **[route_navigation]** `/redirect/project/recordDetail`：点击合并申报子项时 $router.replace 到 /redirect/project/recordDetail?id=...，经 /redirect/:path 中转组件还原为 /project/recordDetail 并以子记录 id 重新挂载本页。（`src/views/project/declaration/recordDetail.vue#L534-L540`, `src/views/redirect/index.vue#L1-L7`）
- **[route_navigation]** `回退上一页（$router.back(-1)）`：点「返 回」时 $closeTagView() 关闭当前 tag 页签后 $router.back(-1) 回退到上游列表页。（`src/views/project/declaration/recordDetail.vue#L356-L360`）
- **[storage_write]** `sessionStorage.clear()`：returnParentPage() 末尾整体清空 sessionStorage，避免会话级缓存残留。（`src/views/project/declaration/recordDetail.vue#L359`）
- **[file_export]** `src/common/mixin.js#downloadFileMixin`：申请表下载：拿到 /admin/declaration/getApplyDocByDeclarationRecordId 返回的文件地址后，downloadFileMixin（windowOpen: false）以 XMLHttpRequest(blob) + a[download] 方式落盘，文件名优先取模板 docName，其次「申报标题 + 申请表」。（`src/views/project/declaration/recordDetail.vue#L381-L387`, `src/common/mixin.js#L381-L398`）

- **边界/异常**：/admin/declaration/recordDetail 返回 errno !== 0 → $message.warning(res.errmsg) 后 init() 直接 return，hasLoaded 始终保持 false，模板根节点 v-if="hasLoaded" 不渲染；内层 v-loading="!hasLoaded" 位于该根节点之内因而同样不渲染，页面为空白（不存在 loading 遮罩）。（`src/views/project/declaration/recordDetail.vue#L257-L258`, `src/views/project/declaration/recordDetail.vue#L3-L5`）
- **边界/异常**：/admin/declaration/detail 返回 errno !== 0 → warning 提示后只是从 getDeclarationDetail() 内部 return，init() 不会中断：getDeclarationForm、getNodeList、getProjectTypes、合并申报补查与 hasLoaded=true 仍照常执行；由于 declarationDetail 保持 {}，getNodeList 以 undefined 的 declarationDetail.processTemplateId 调接口，表单/申请表模板相关展示缺失。（`src/views/project/declaration/recordDetail.vue#L325-L326`）
- **边界/异常**：请求层（网络/HTTP）失败使 init() 的 await 链 reject → created() 内 this.init() 既未 await 也未 .catch，processFormFinishSave() 也只是同步调用 this.init() 不返回其 Promise，因此 init 内任一请求被 reject 时会中断初始化、hasLoaded 保持 false，页面侧对该 rejection 无任何捕获，会在控制台产生未捕获 Promise 拒绝。全局 axios 响应拦截器对非 401/556 错误先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 Promise.reject；401/556 则先走 handleSessionExpiration 清会话、提示登录过期并跳 /login，该请求 Promise 同样以异常收尾。（`src/views/project/declaration/recordDetail.vue#L227-L229`, `src/views/project/declaration/recordDetail.vue#L245-L247`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：/admin/declaration/projectType/projectTypes 请求抛错 → 该接口被 http.resFn 包装：业务 errno !== 0 时 resFn 先弹 ELEMENT.Message warning(res.errmsg) 再 reject，网络异常时全局 axios 拦截器先弹「后台不能连接…」再 reject；getProjectTypes 的 catch 随后只 console.error('获取申报类型失败:', e) 并吞掉异常，projectTypeList 保持空数组，showEditProjectTypeBtn 恒为 false，编辑申报类型入口隐藏。（`src/views/project/declaration/recordDetail.vue#L402-L413`, `src/views/project/declaration/recordDetail.vue#L217-L220`）
- **边界/异常**：refSubRecords 为空或 declarationId 为空时调用 fillRefSubRecordCompany → 方法首行 if (!this.refSubRecords.length || !this.declarationId) return，不发 simpleRecordList 请求；请求失败时仅 console.error('查询合并申报单位失败:', e)，合并申报列表照常展示但单位名不显示。（`src/views/project/declaration/recordDetail.vue#L288-L308`）
- **边界/异常**：生成申报编号：recordDetailId 缺失或 record.recordNo 已有值 → generateRecordNo 首行判断后直接 return，不调用 /admin/declaration/genRecordNo。（`src/views/project/declaration/recordDetail.vue#L418-L421`）
- **边界/异常**：生成申报编号接口返回 errno !== 0、data 为空或请求异常 → 分别执行 warning(errmsg)、warning('未设置项目编号生成规则！无法生成！')、error('生成申报编号失败')；finally 始终复位 genRecordNoLoading=false。（`src/views/project/declaration/recordDetail.vue#L424-L440`）
- **边界/异常**：修改申报类型：未选择类型，或所选类型与 record.projectType 同名 → 分别 warning('请选择申报类型') 后 return、以及直接关闭弹窗 return，两种情况都不会调用 /admin/declaration/projectType/changeType。（`src/views/project/declaration/recordDetail.vue#L468-L480`）
- **边界/异常**：修改申报类型的 $confirm 被取消或其他异常 → e === 'cancel' 时静默返回且弹窗不关闭；其他异常 console.error('修改申报类型失败:', e) 并 error('修改申报类型失败')。（`src/views/project/declaration/recordDetail.vue#L510-L516`）
- **边界/异常**：下载申请表接口返回 errno !== 0、res.data 为空或请求异常 → 分别执行 warning(res.errmsg)、warning('未找到申请表文件')、error('下载失败')；finally 中始终关闭全屏 loading。（`src/views/project/declaration/recordDetail.vue#L376-L396`）
- **边界/异常**：页面运行在 consoleH5 iframe 中（window.xhyIframeSource === 'consoleH5'）时下载申请表 → downloadFileMixin 不走 blob 下载，改为 copyTextMixin 复制文件链接并弹出 $confirm('请打开浏览器下载') 提示。（`src/common/mixin.js#L366-L374`）
- **边界/异常**：合并申报子项缺少 id（item 或 item.id 为空） → goToSubRecordDetail 首行 if (!item || !item.id) return，不发生 /redirect/project/recordDetail 跳转。（`src/views/project/declaration/recordDetail.vue#L534-L535`）
- **边界/异常**：脚本内 changeActiveName(step) 与 showOnShow(list) 两个方法 → changeActiveName：模板未绑定、无入口、不可达（其内部引用的 this.forbidSubmit 也未在 data 中声明）；showOnShow：同样未被模板或其它方法引用，属未绑定死代码。（`src/views/project/declaration/recordDetail.vue#L344-L351`, `src/views/project/declaration/recordDetail.vue#L237-L240`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：declaration-form-tabs-container（内部 getInquiryProcess、getUploadApplyProcess 与 edit-form-answer 的字段内联保存）、expertView（9 个接口）、process-log-vis（审核记录接口）、process-form-vis（auditProcess）等共享组件的内部交互与请求未在本页入口切片内展开，其细节不在本页 8 条调用点范围内。（`src/views/project/declaration/recordDetail.vue#L57-L75`, `src/views/project/declaration/recordDetail.vue#L115-L116`）
- **[runtime_dependent]**（`refId=None`）：「合并申报」区域与单位名完全依赖后端数据：refSubRecords 为空则整块不渲染；单位名由 simpleRecordList 按 recordIds 批量查询后取 finishCompany || companyName 的逗号前第一家，关联表无数据（如团体/个人主体申报）时该子项不显示单位名，且查询失败不会阻断页面。（`src/views/project/declaration/recordDetail.vue#L275-L280`, `src/views/project/declaration/recordDetail.vue#L296-L303`）
- **[other]**（`refId=None`）：字段内联编辑接口 declarationUpdateSingleFieldAns 通过 :edit-field-api 传入 declaration-form-tabs-container，由子组件在单字段保存时调用，属共享组件内部调用，未计入本页 8 条调用点。（`src/views/project/declaration/recordDetail.vue#L197`, `src/views/project/declaration/recordDetail.vue#L57-L66`）
