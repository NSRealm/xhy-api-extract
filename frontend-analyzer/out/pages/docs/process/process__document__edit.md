# `/process/document/edit` — 流程管理 > 发文编辑

- **`pageId`**：`process__document__edit` · **菜单域**：`process` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/process/document/docEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3968-L3977`

## 一、页面概览

「发文编辑」页（/process/document/edit，路由名 documentEdit）是公文统一页面：新建、编辑、驳回重填与已提交公文的只读查看（旧详情页 /process/document/detail 已重定向到本页），位于「流程管理 -> 发文编辑」。进入方式以 query 区分：带 id 为编辑/驳回重填/查看，带 applyTemplateId 为首页申请入口新建（历史参数 mode 不参与权限判定，只在 reloadDocument 同步地址栏时被读取并删除），整页读写由 readonly 计算属性按公文状态与流程节点判定。首屏 created 串行发起 GET /admin/document/detail（编辑态）、GET /admin/document/init（模板与建议文号）、GET /admin/document/myRecord（首页入口带出最近一条）、GET /admin/process/getProcessNodes 或 /admin/apply/template/applyEnableTemplates + /admin/process/getNodesByTemplateId（审批流程节点链）；页面内可保存 /admin/document/save、提交 /admin/document/submit、预览 /admin/document/preview、撤回 /admin/document/cancel、下载 /admin/document/download 与重新生成 PDF。正文与附件分别上传 COS（fullInput / document），审批、审核记录与申请记录分别委托共享组件 process-form-vis、process-log-vis、document-record-dialog，正文编辑委托共享组件 wEditor。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「流程管理 -> 发文编辑」进入 /process/document/edit；实际入口多来自上游：首页「我的申请」中 processType=16 的「公文发文」卡片带 applyTemplateId 打开（进入时为无 id 的空表单，随后自动带出最近一条公文）、公文管理列表的「查看/编辑」与待办列表的 processType=16 入口带 id 打开（待办还会带 processId），以及旧地址 /process/document/detail 保留并重定向到本页（query 原样透传）。
- **URL 参数**：id=公文 ID（编辑/驳回重填/查看），来自 const { id, applyTemplateId } = this.$route.query；applyTemplateId=首页「公文发文」申请入口 ID，页面内存与 query 两处保存；它不写入 /admin/document/save 的 params（该接口参数由表单字段组装），而是在新建态 loadInitForCreate 与切换模板 handleTemplateChange 两处作为 params.applyTemplateId 带到 GET /admin/document/init，提交时再随 POST /admin/document/submit 回传；processId=流程实例 ID 兜底：detail.processId 为空时才读 this.$route.query.processId；mode=历史入口参数（源码注释提到 resubmit），页面并不按它判定是否可改稿（isResubmit 只认「签发中 + 回到开始节点 + 本人拟稿」）；只有 reloadDocument 会把它的存在当作需要同步地址栏的信号，replace 后随 query 一起删掉

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/process/document/edit`） · 静态隐藏：`True`
- 静态路由声明了隐藏标记：src/router/index.js 中 /process/document/edit 的 meta 为 { title: '发文编辑', hidden: true }（staticHidden 为 true）
- 该路由没有 meta.adminPerm，permission.js 的 getAddRoute 在运行时按后端菜单数据重算 child.meta.hidden：hidden = !checkPathExistence(role, '/process', '/process/document/edit')，静态 hidden:true 会被运行时结果覆盖——后端下发该路径时左侧菜单显示，未下发时隐藏
- 该重算只决定左侧菜单是否出现，不参与路由注册与地址栏访问判断（两套独立逻辑）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 isWhiteList 为 false、requiresLogin 为 true：进入前必须已登录，缺少 shId / adminId / Authorization 时 beforeEach 会把访问重定向至 /login
- 登录后动态路由全量 router.addRoutes 注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 meta.adminPerm，因此不存在按管理员级别或后端菜单路径阻断地址栏直达的逻辑
- 本路由不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空），也不在 proRouter 按产品版本物理裁剪的名单内

### 2.3 页内控件门控（`uiElementGuards`）
- 整页读写由 readonly 计算属性决定：无 id（新建）返回 false；status === 0（草稿）返回 false；!Number.isFinite(this.status)（新建页首次保存后详情尚未回填）返回 false；其余仅当 this.status === 1 && bo && bo.nodeType === 'start' && this.isApplyUser 时可编辑，否则只读——只读走详情视图分支，可编辑走表单分支
- 顶部状态条 v-if="statusAlertTitle"（loading 时为空串不显示）：新建态「当前为新建发文，填写后可提交」、驳回重填「当前为驳回重填，请根据退回意见修改后重新提交」、草稿「当前为草稿，可继续编辑后提交」、签发中追加「（当前环节：…）」、只读时再补「，仅可查看」
- 模板为空告警 v-if="!loading && !templates.length"（尚未配置发文模板，草稿可保存，预览/提交不可用 +「去发文模板」按钮）；申请入口不可用告警 v-if="!loading && applyTemplateChecked && !applyTemplateUsable"（「去申请中心」按钮）
- 审批流程卡片 v-if="showProcessPanel" = this.nodeList.length > 0 || this.hasProcess；节点链 v-if="nodeList.length"，为空时显示「暂无流程节点信息」；「审核记录」按钮再受 v-if="hasProcess"（processId 非空）限制
- 文号三态：v-if="docNoSplitMode" 显示前缀/序号/后缀三段输入并实时预览，否则整串单输入；三段输入框 :disabled="docNoReadonly"（readonly || isResubmit || status === 1）且 @input="syncDocNoFromParts"；v-if="!docNoReadonly" 才显示「改整串输入」，v-if="!docNoReadonly && currentTemplate" 才显示「拆成三段」；v-if="docNoReadonly && !readonly" 提示「提交后发文字号不可修改」
- 公文模板下拉 :disabled="templateSelectDisabled"（readonly || isResubmit），v-if="templateTip" 显示模板提示（如「原模板已删除，请重新选择」「未选择模板，预览/提交不可用」）
- 只读视图按钮按计算属性裁剪：新建发文 v-if="showStartNew"、审批 v-if="canAudit"、撤回 v-if="canCancel"、下载 v-if="canDownload"（status === 2）、重新生成 PDF v-if="canRegeneratePdf"（status === 2 && !hasPdf && !detail.sealPdfUrl）；用印信息卡片 v-if="showSealCard"，其中「刷新状态」v-if="status === 4"、「查看盖章件」v-if="detail.sealPdfUrl"
- 编辑态底部按钮：预览 :disabled="!form.templateId"、保存 v-if="!readonly"（:loading="saving"）、提交 v-if="canSubmit"（!readonly && templates.length > 0，文案按 isResubmit 显示「重新提交」或「提 交」，带 v-prevent-re-click）、取消常驻；上传附件与附件删除均 v-if="!readonly"，附件区整体 v-if="!readonly || attachments.length"
- 正文编辑器 wEditor 以 v-if="!loading" 挂载且 :enable-image-upload="false"（正文只允许纯文字）；只读视图与预览弹窗的成稿统一用 iframe :srcdoc 加 sandbox="" 隔离渲染
- 只读按钮判据分两类：canCancel 与 canAudit 是接口布尔与本地状态取交——canCancel = !!(bo && bo.canRevoke) && this.status === 1 && this.isApplyUser；canAudit = !!(bo && bo.canAudit) && this.hasCurUser(bo.userIds)；canDownload 只看 this.status === 2，canRegeneratePdf 只看 this.status === 2 && !this.hasPdf && !this.detail.sealPdfUrl（不读 processUserBo 的接口布尔开关）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：12 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 12 条 xhy-api 后端接口（/admin/document/detail、/admin/document/init、/admin/document/myRecord、/admin/document/save、/admin/document/submit、/admin/document/cancel、/admin/document/download、/admin/document/pdf/regenerate、/admin/document/preview、/admin/process/getProcessNodes、/admin/process/getNodesByTemplateId、/admin/apply/template/applyEnableTemplates），均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId，并对 get/post 附加 MD5 签名（sign 与 signTimeStamp 请求头）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 先解构 this.$route.query 取出 { id, applyTemplateId }：id 存在则 this.documentId = String(id)，否则空串；applyTemplateId 同理。随后 loading = true —— 因整页 v-loading="loading" 且正文编辑器 wEditor 以 v-if="!loading" 挂载，此时编辑器尚未创建。；结果：确定本次进入是「编辑/驳回重填/查看」还是「新建」，并进入加载态。 （证据：`src/views/process/document/docEdit.vue#L636-L641`, `src/views/process/document/docEdit.vue#L245-L252`）
2. **[created]** 条件：仅在 this.documentId 非空（query 带 id：公文管理列表点入、待办、旧 /document/detail 重定向）；首页入口带出最近一条时的 loadDetail 在 order 5 的 tryLoadLastDocument 中执行 → await this.loadDetail()：GET /admin/document/detail（参数 { id: documentId }）取详情，回填 this.detail 与 this.processUserBo，并逐字段写入 form（id/title/signOrg/signDate/docNo/contentUrl）；附件优先取 detail.attachments 数组，缺失时用 detail.attachmentUrls 逗号串 split 后映射为 { name, url }；正文写 this.content 并同步 loadedContentHtml 与 contentBaseline。此步骤与后续串行 await，不并发。（覆盖 `callId`: process__document__edit__c001__getDocumentDetail）；结果：表单与只读态判据（readonly / canAudit / canCancel / canDownload / canRegeneratePdf / showSealCard）由 detail + processUserBo 决定，正文回填编辑器。 （证据：`src/views/process/document/docEdit.vue#L642-L645`, `src/views/process/document/docEdit.vue#L678-L702`）
3. **[created]** 条件：仅编辑分支（紧跟 loadDetail 之后串行执行） → await this.loadTemplatesForEdit()：GET /admin/document/init（无入参），只取 templates 与 defaultTemplateId、忽略 suggestDocNo（不覆盖已保存文号）；随后 applyTemplatePreselect(Number(this.detail.templateId) || 0) 做模板三态预选，再 initDocNoParts(this.form.docNo) 重建文号三段。（覆盖 `callId`: process__document__edit__c002__getDocumentInit）；结果：模板下拉就绪并按公文上的 template_id 预选：>0 且在列表内直接选中；>0 但不在列表内置空并提示「原模板已删除，请重新选择」（驳回重填时为「原模板已删除，无法重新提交，请先撤回后重新选择模板」）；==0 且恰好 1 条模板时按 defaultTemplateId 预选。 （证据：`src/views/process/document/docEdit.vue#L645`, `src/views/process/document/docEdit.vue#L708-L716`, `src/views/process/document/docEdit.vue#L745-L769`）
4. **[created]** 条件：仅新建分支（this.documentId 为空） → await this.loadInitForCreate()：当 applyTemplateId 非空时把它作为 params.applyTemplateId，否则传空对象，GET /admin/document/init；回填 templates、defaultTemplateId、applyTemplateUsable（!== false）、applyTemplateChecked = true，并令 form.templateId = defaultTemplateId || ''（仅恰好 1 条模板时后端才给默认模板），随后用 init.suggestDocNo 回填 form.docNo、initDocNoParts(suggest)，最后 applySignOrgFromTemplate(this.currentTemplate) 按模板带出落款机关。（覆盖 `callId`: process__document__edit__c003__getDocumentInit）；结果：新建表单预填建议文号与落款机关；未选模板时 templateTip 提示「未选择模板，预览/提交不可用」，模板为空时「去发文模板」告警出现。 （证据：`src/views/process/document/docEdit.vue#L646-L647`, `src/views/process/document/docEdit.vue#L719-L737`）
5. **[created]** 条件：仅在 !this.documentId && this.applyTemplateId（从首页「公文发文」申请入口进入的新建态） → await this.tryLoadLastDocument()：GET /admin/document/myRecord（参数 { page: 1, size: 1 }）取最近一条记录；命中且 id 有效时把 id 写入 documentId，再 await this.loadDetail(this.documentId)（与本页 c001 同一调用点）回填，随后 applyTemplatePreselect(Number(detail.templateId) || 0)、initDocNoParts(form.docNo)，并用 updateRouteDocumentId 通过 this.$router.replace({ query }) 把 id 补进地址栏（applyTemplateId 保留）。（覆盖 `callId`: process__document__edit__c004__getMyDocumentRecord）；结果：首页入口打开即带出最近一条公文（草稿可继续编辑、已提交则按只读查看态展示）；接口失败或无记录时保持空白新建，刷新/复制链接仍落在同一条公文上。 （证据：`src/views/process/document/docEdit.vue#L648-L651`, `src/views/process/document/docEdit.vue#L776-L803`, `src/views/process/document/docEdit.vue#L856-L864`）
6. **[created]** 条件：无条件执行（两个分支互斥：hasProcess 为真走流程实例，否则走申请入口解析） → await this.loadProcessNodes()：先清空 nodeList。① this.hasProcess（processId 非空）时 await getProcessNodes({ processId: this.processId })，仅取 res.errno === 0 && Array.isArray(res.data) 的 data 后直接 return；② 未提交时先 await resolveProcessTemplateId() —— GET /admin/apply/template/applyEnableTemplates，带 applyTemplateId 时按 id 精确匹配取该入口的 processTemplateId，未带时只接受 processType === 16 的入口恰好 1 条的情形，其余返回空串；解析为空则 return，否则 await getNodesByTemplateId({ templateId: processTemplateId }) 取节点链。（覆盖 `callId`: process__document__edit__c005__getProcessNodes, process__document__edit__c006__getNodesByTemplateId, process__document__edit__c007__getApplyEnableTemplates）；结果：审批流程卡片（showProcessPanel = nodeList.length > 0 || hasProcess）展示提交后要走的环节或当前流程实例的节点链，当前节点按 processUserBo.nodeId 高亮。 （证据：`src/views/process/document/docEdit.vue#L873-L894`, `src/views/process/document/docEdit.vue#L902-L916`, `src/views/process/document/docEdit.vue#L494-L500`）
7. **[created]** 条件：无条件（try/finally 内） → 收尾：this.baseSnapshot = this.metaSnapshot（非正文字段快照：templateId/docNo/title/signOrg/signDate/附件 URL 列表）；finally 中复位 loading = false、置 initialized = true。；结果：「未保存改动」基线（dirty = initialized && (metaSnapshot !== baseSnapshot || content !== contentBaseline)）建立，beforeRouteLeave 的离开确认与「新建发文」「申请记录切换」的二次确认据此生效。 （证据：`src/views/process/document/docEdit.vue#L654-L660`, `src/views/process/document/docEdit.vue#L621-L634`, `src/views/process/document/docEdit.vue#L662-L670`）

## 四、用户核心交互流

### 切换公文模板并按号段重取建议文号（`flow_switch_template`）
- **触发入口**：`请选择公文模板` / `@change="handleTemplateChange"（el-select clearable filterable）`（`src/views/process/document/docEdit.vue#L182-L191`）
- **前置条件**：下拉禁用条件 :disabled="templateSelectDisabled" = readonly || isResubmit（只读态与驳回重填不能换模板，避免与已生成号段冲突）；模板选项来自 created 阶段 /admin/document/init 返回的 templates
  1. 条件：仅在 this.documentId 非空（编辑/查看态） → 先置 templateTip = ''，再 applySignOrgFromTemplate(this.currentTemplate) 按新模板带出落款机关（用户手填过、即 current 非空且不等于 lastAutoSignOrg 时不动），然后 initDocNoParts(this.form.docNo) 只按新模板前缀/后缀重建三段并 return——编辑态不发请求、不覆盖已保存文号。 → 结果：落款机关跟随新模板调整（或被保留），文号三段按新模板重新拆分，文号本身不变。 （`src/views/process/document/docEdit.vue#L1138-L1146`, `src/views/process/document/docEdit.vue#L1122-L1131`）
  2. 条件：仅在 !this.documentId（新建态）且 !XhyUtils.isIdEmpty(templateId) → 组装 params = { templateId }，applyTemplateId 非空时一并带上，GET /admin/document/init 取 suggestDocNo；若 !this.form.docNo || this.form.docNo === this.lastSuggestDocNo（用户没手改过）则用建议文号覆盖 form.docNo 并 initDocNoParts(suggest)，否则保留用户手写号只重建三段；最后记录 lastSuggestDocNo = suggest。清空模板（id 为空）时只重建三段、不发请求。（`callId`: process__document__edit__c011__getDocumentInit） → 结果：新模板号段对应的建议文号自动回填（未手改时），文号三段拆分与右侧「实时预览」同步更新。 （`src/views/process/document/docEdit.vue#L1147-L1166`, `src/views/process/document/docEdit.vue#L547-L551`）

### 预览公文成稿版式（`flow_preview`）
- **触发入口**：`预 览` / `@click="handlePreview"（:disabled="!form.templateId"）`（`src/views/process/document/docEdit.vue#L286`）
- **前置条件**：按钮禁用条件 :disabled="!form.templateId"（未选模板不可点）；方法内二次校验 if (!this.form.templateId) return this.$message.warning('请先选择公文模板')；预览无需先保存、无需先上传正文到 COS
  1. 条件：仅在 this.form.templateId 非空 → 先置 previewVisible = true、previewLoading = true、previewHtml = ''，再 POST /admin/document/preview 传 { docNo, signOrg, signDate, title, content, templateId }；返回值为字符串直接当 HTML，为对象取 data.html 写入 previewHtml；finally 复位 previewLoading。（`callId`: process__document__edit__c014__previewDocument） → 结果：「公文预览」弹窗（width 900px、top 6vh）用 iframe :srcdoc="previewHtml" 加 sandbox="" 渲染后端拼版的成稿；无内容且非加载中时显示「暂无预览内容」。 （`src/views/process/document/docEdit.vue#L1378-L1398`, `src/views/process/document/docEdit.vue#L295-L311`）

### 保存发文（新建/编辑/驳回重填统一入口）（`flow_save`）
- **触发入口**：`保 存` / `@click="handleSave"（v-if="!readonly"，:loading="saving"）`（`src/views/process/document/docEdit.vue#L287`）
- **前置条件**：按钮仅 v-if="!readonly" 时出现；readonly 在无 id（新建）、status === 0（草稿）、!Number.isFinite(status)（新建页首次保存后详情尚未回填）时返回 false，其余仅当 status === 1 && processUserBo.nodeType === 'start' && isApplyUser（驳回重填）可编辑，status 2/3/4/5（已签发/已拒绝/盖章中/盖章失败）以及 status === 1 但未回到 start 节点或本人非拟稿人的情形均为只读；saveDocument 首行 if (this.saving) return null 防重复提交；保存前校验：标题非空、正文非空（isEmptyRichText）、发文字号非空、不含 '#del'、长度不超过 130 个字符，再执行 el-form rules（title/docNo 必填）
  1. 条件：无条件 → await this.validateBeforeSave()：依次校验 form.title 非空、!isEmptyRichText(this.content)、form.docNo 非空、!docNo.includes('#del')、docNo.length <= 130，任一不满足即 $message.warning 并返回 false（saveDocument 随之返回 null，不发请求）；全部通过后返回 this.validateForm()（el-form 整表校验）。 → 结果：校验失败只弹提示，页面与表单数据不变，不产生任何后端写入。 （`src/views/process/document/docEdit.vue#L1254-L1277`, `src/views/process/document/docEdit.vue#L1284-L1285`）
  2. 条件：仅在校验通过后 → await this.resolveContentUrl()：正文为空（isEmptyRichText）返回空串；若 this.form.contentUrl 存在且 content === this.loadedContentHtml 则复用旧 COS 地址；否则 await uploadRichTextContent({ content }) 上传正文（typeName 必须是 fullInput）。地址为空时提示「正文上传失败，请稍后重试」并返回 null 中止保存。 → 结果：正文落成 COS 上的 .txt 地址；内容未变时复用已有地址，减少孤儿对象。 （`src/views/process/document/docEdit.vue#L1187-L1193`, `src/views/process/document/docEdit.vue#L1288-L1292`）
  3. 条件：仅在拿到 contentUrl 后 → 组装 params（id: this.form.id || 0、title/contentUrl/signOrg/signDate/docNo、attachmentUrls 为附件 URL 逗号串；templateId 仅当 !XhyUtils.isIdEmpty(this.form.templateId) 时传），POST /admin/document/save；成功后回填 form.id / documentId、按后端归一化的 savedDocNo 回填文号并 initDocNoParts、写回 form.contentUrl 与 loadedContentHtml、重置 baseSnapshot 与 contentBaseline；首次保存（!this.$route.query.id）时 $router.replace 把 id 补进地址栏。（`callId`: process__document__edit__c012__saveDocument） → 结果：handleSave 提示「保存成功」；新建页首次保存后转为编辑态（页面标题由「新建发文」变为「编辑发文」），刷新/返回不丢上下文。 （`src/views/process/document/docEdit.vue#L1293-L1337`, `src/views/process/document/docEdit.vue#L435-L442`）

### 提交发文（驳回重填为重新提交）（`flow_submit`）
- **触发入口**：`{{ submitButtonText }}（「提 交」/「重新提交」）` / `@click="handleSubmit"（v-if="canSubmit"，v-prevent-re-click + :loading="submitting"）`（`src/views/process/document/docEdit.vue#L288-L290`）
- **前置条件**：按钮 v-if="canSubmit" = !this.readonly && this.templates.length > 0（无模板时整颗按钮不渲染）；handleSubmit 首行 if (this.submitting) return 防重复；if (!this.form.templateId) return this.$message.warning('请先选择公文模板')；二次确认「提交后将进入审批流程，公文内容与发文字号不可再修改，确定提交吗？」，取消则中止
  1. 条件：无条件 → 先校验 form.templateId 非空（否则 warning 后 return），再 await this.$confirm('提交后将进入审批流程，公文内容与发文字号不可再修改，确定提交吗？', '提示', { type: 'warning' })；用户取消（Promise reject）直接 return。 → 结果：未选模板或未确认时不发任何请求。 （`src/views/process/document/docEdit.vue#L1342-L1351`）
  2. 条件：仅在二次确认通过后 → await this.saveDocument() 先落库拿 id（与本页 c012 同一调用点，内部含保存前校验、正文 COS 上传与 /admin/document/save）；返回 null 时整体中止，不进入提交。（`callId`: process__document__edit__c012__saveDocument） → 结果：提交前先确保公文已保存，得到 saved.id 与归一化后的 saved.docNo。 （`src/views/process/document/docEdit.vue#L1352-L1353`, `src/views/process/document/docEdit.vue#L1283-L1337`）
  3. 条件：仅在保存成功（saved 非空）后 → 组装 params = { id: saved.id, templateId: this.form.templateId }，applyTemplateId 非空时补 params.applyTemplateId（首页卡片带来、取自 query；/admin/document/save 的 params 不含该字段，init 与 submit 两处请求会回传它），POST /admin/document/submit；成功后提示「提交成功，请等待审核」、置 skipLeaveConfirm = true，并 await this.reloadDocument(saved.id) 原地切成只读查看态（finally 复位 submitting）。（`callId`: process__document__edit__c013__submitDocument） → 结果：公文进入签发中：页面原地刷新为只读视图（状态条、审批流程环节、用印信息卡片按新状态展示），不再跨路由跳详情页。 （`src/views/process/document/docEdit.vue#L1354-L1372`, `src/views/process/document/docEdit.vue#L1020-L1053`）

### 打开审批弹窗并完成审核（`flow_audit`）
- **触发入口**：`审 批` / `@click="openAuditDialog"（只读视图 v-if="canAudit"）`（`src/views/process/document/docEdit.vue#L165`）
- **前置条件**：v-if="canAudit" = !!(bo && bo.canAudit) && this.hasCurUser(bo.userIds)：节点时间窗与「当前登录人在节点处理人列表」取交；if (XhyUtils.isIdEmpty(this.processId)) return this.$message.warning('缺少流程信息，无法审批')
  1. 条件：仅在 this.processId 非空 → this.$refs.processFormVis.init(this.processUserBo || {}) 唤起通用流程审核组件（通过/驳回 + 意见 + 节点表单）；组件内部提交走 /admin/process/audit，完成后抛 processFormFinishSave 事件，handleAuditFinish 再 await this.reloadDocument(this.documentId) 重取详情与节点链。 → 结果：审核提交后状态、按钮与成稿一起刷新；组件内部接口细节未展开在本页切片内。 （`src/views/process/document/docEdit.vue#L944-L955`, `src/views/process/document/docEdit.vue#L322-L323`）

### 查看审批流程审核记录（`flow_process_log`）
- **触发入口**：`审核记录` / `@click="showProcessLog"（审批流程卡片内，v-if="hasProcess"）`（`src/views/process/document/docEdit.vue#L43-L47`）
- **前置条件**：卡片 v-if="showProcessPanel" = this.nodeList.length > 0 || this.hasProcess；按钮 v-if="hasProcess" = !XhyUtils.isIdEmpty(this.processId)；方法内再判 if (!this.hasProcess) return
  1. 条件：仅在 hasProcess 为真时 → this.$refs.processLogVis.showProcessLog(this.processId)：按流程实例 id 打开共享审批日志弹窗，加载该实例既有的审批日志（组件内导出走 src/api/process.js#exportProcessLog2Doc）。 → 结果：弹窗展示当前流程实例的审批日志；撤回后重提只看当前实例。 （`src/views/process/document/docEdit.vue#L320`, `src/views/process/document/docEdit.vue#L926-L929`）

### 从申请记录切换到另一条公文（`flow_record_switch`）
- **触发入口**：`申请记录` / `@click="openRecordDialog"（v-if="documentId"）`（`src/views/process/document/docEdit.vue#L7`）
- **前置条件**：按钮 v-if="documentId"：新建态（尚无 id）不显示，因为新建态本身没有记录可切；handleRecordSelect 内 if (!row || XhyUtils.isIdEmpty(row.id)) return；与当前 documentId 相同的行直接 return；有未保存改动时二次确认「当前内容未保存，确定切换到另一条公文吗？」
  1. 条件：仅在 documentId 非空 → this.$refs.recordDialog.open() 打开共享「申请记录」弹窗，并向组件传 :current-doc-id="documentId" 与 :user-id="currentUserId"；组件在弹窗 @open 时一次性 GET /admin/document/myRecord（参数 { page: 1, size: 100 }）拉取第一页 100 条渲染，无分页控件，选中行通过 @select="handleRecordSelect" 回抛本页。 → 结果：弹窗列出「我」的公文记录，可切条目。 （`src/views/process/document/docEdit.vue#L313-L317`, `src/views/process/document/docEdit.vue#L1402-L1404`）
  2. 条件：仅在选中行 id 有效且与当前 documentId 不同、dirty 二次确认通过后 → handleRecordSelect 先 close() 关闭弹窗，再 await this.reloadDocument(row.id)：置 loading 让编辑器卸载、清 detail/processUserBo/lastAutoSignOrg，串行 await loadDetail(id) → loadTemplatesForEdit() → loadProcessNodes()（复用 c005 / c007→c006 调用点），重定 baseSnapshot 与 contentBaseline；若地址栏 id 不一致或带 mode 则 $router.replace({ query }) 并 delete query.mode。（`callId`: process__document__edit__c001__getDocumentDetail, process__document__edit__c002__getDocumentInit） → 结果：同路由换数据：页面按新公文渲染（只读或可编辑），地址栏同步新 id，编辑器与附件全部重建。 （`src/views/process/document/docEdit.vue#L1410-L1422`, `src/views/process/document/docEdit.vue#L1020-L1053`）

### 撤回已提交的公文（`flow_cancel_document`）
- **触发入口**：`撤 回` / `@click="handleCancel"（只读视图 v-if="canCancel"）`（`src/views/process/document/docEdit.vue#L166`）
- **前置条件**：v-if="canCancel" = !!(bo && bo.canRevoke) && this.status === 1 && this.isApplyUser（canRevoke 只判最后操作人，必须再与状态、本人取交）；二次确认「确定撤回该公文吗？撤回后回到草稿状态，可继续编辑。」，取消即 return
  1. 条件：仅在二次确认通过后 → POST /admin/document/cancel（参数 { id: this.documentId }）；成功后提示「撤回成功」并 await this.reloadDocument(this.documentId) 刷新详情与节点链。后端还会再校验 sh_id + apply_user=本人 + status=1 + canRevoke。（`callId`: process__document__edit__c008__cancelDocument） → 结果：状态回草稿，页面原地刷新为可编辑表单（readonly 计算属性转为 false）。 （`src/views/process/document/docEdit.vue#L957-L971`）

### 下载公文正式件 PDF（`flow_download`）
- **触发入口**：`下 载` / `@click="handleDownload"（只读视图 v-if="canDownload"）`（`src/views/process/document/docEdit.vue#L167`）
- **前置条件**：v-if="canDownload" = this.status === 2（已签发才有正式件）；data 兼容字符串地址与 { pdfUrl } 两种返回形态；地址为空时提示「尚未生成正式文件，请稍后重试」而不打开窗口
  1. 条件：仅在 status === 2 → GET /admin/document/download（参数 { id: this.documentId }）取正式件地址；typeof data === 'string' 直接当地址，否则取 data?.pdfUrl；拿到地址后 window.open(pdfUrl, '_blank') 在新标签页打开。（`callId`: process__document__edit__c009__downloadDocument） → 结果：浏览器新标签页打开公文 PDF 正式件；附件不并入正文 PDF，需在附件区逐条下载。 （`src/views/process/document/docEdit.vue#L973-L987`）

### 重新生成公文 PDF（`flow_regenerate_pdf`）
- **触发入口**：`重新生成 PDF` / `@click="handleRegeneratePdf"（只读视图 v-if="canRegeneratePdf"）`（`src/views/process/document/docEdit.vue#L168`）
- **前置条件**：v-if="canRegeneratePdf" = this.status === 2 && !this.hasPdf && !this.detail.sealPdfUrl（已签发、尚无 PDF、且未盖章——已盖章件不允许换来源件）
  1. 条件：仅在 canRegeneratePdf 为真时 → POST /admin/document/pdf/regenerate（参数 { id: this.documentId }）；返回 data 有值时提示「重新生成成功」并 await this.reloadDocument(this.documentId)，无值时提示「已提交生成，请稍后刷新查看」（后端幂等，已存在正式件时直接返回原地址）。（`callId`: process__document__edit__c010__regenerateDocumentPdf） → 结果：生成成功时页面刷新出 PDF 地址，「重新生成 PDF」按钮随 hasPdf 变为 true 而消失。 （`src/views/process/document/docEdit.vue#L989-L998`）

### 查看盖章件（`flow_seal_pdf`）
- **触发入口**：`查看盖章件` / `@click="openSealPdf"（用印信息卡片内 v-if="detail.sealPdfUrl"）`（`src/views/process/document/docEdit.vue#L149`）
- **前置条件**：用印信息卡片 v-if="showSealCard"：documentId 与 detail.id 均存在，且 detail.sealConfigured !== undefined || detail.canSealSubmit !== undefined || !!detail.sealPdfUrl || status === 4 || status === 5；按钮 v-if="detail.sealPdfUrl"；方法内再判 if (!this.detail.sealPdfUrl) return
  1. 条件：仅在 detail.sealPdfUrl 非空时 → window.open(this.detail.sealPdfUrl, '_blank') 在新标签页打开盖章件 PDF。 → 结果：新标签页展示盖章后的 PDF；未配置印章时卡片提示「该公文模板未配置印章，公文不盖章」。 （`src/views/process/document/docEdit.vue#L1000-L1003`, `src/views/process/document/docEdit.vue#L128-L161`）

### 盖章中手动刷新状态（`flow_refresh_seal_status`）
- **触发入口**：`刷新状态` / `@click="reloadDocument(documentId)"（用印信息卡片内 v-if="status === 4"）`（`src/views/process/document/docEdit.vue#L132`）
- **前置条件**：v-if="showSealCard" && status === 4（盖章中是异步回调收敛的，只在此状态允许手动刷新）
  1. 条件：仅在盖章中（status === 4） → reloadDocument(documentId)：置 loading 卸载编辑器，串行 await loadDetail(id) → loadTemplatesForEdit() → loadProcessNodes()，重定基线；当 String(this.$route.query.id || '') !== id 或存在 query.mode 时才 $router.replace({ query }) 并 delete query.mode，避免同地址重复导航（NavigationDuplicated）。（`callId`: process__document__edit__c001__getDocumentDetail） → 结果：盖章状态、盖章件地址与失败原因随详情刷新；status 变为 5 或 2 时「刷新状态」按钮消失。 （`src/views/process/document/docEdit.vue#L1020-L1053`, `src/views/process/document/docEdit.vue#L592-L609`）

### 从首页带出的最近一条切回空白新建（`flow_start_new`）
- **触发入口**：`新建发文` / `@click="startNewDocument"（只读视图与编辑态底栏均 v-if="showStartNew"）`（`src/views/process/document/docEdit.vue#L164`, `src/views/process/document/docEdit.vue#L285`）
- **前置条件**：v-if="showStartNew" = !this.isResubmit && !!this.applyTemplateId && !!this.documentId && !this.loading（只有首页申请入口带出记录后才出现）；有未保存改动时先二次确认「当前内容未保存，确定另起一篇新的发文吗？」，取消即 return
  1. 条件：仅在 dirty 为 true 时 → await this.$confirm('当前内容未保存，确定另起一篇新的发文吗？', '提示', { type: 'warning' })，用户取消（reject）时直接 return，不丢稿。 → 结果：未确认则停留在当前公文，内容不变。 （`src/views/process/document/docEdit.vue#L811-L817`）
  2. 条件：确认后无条件 → 置 loading = true 让 wEditor（v-if="!loading"）先卸载（复用旧实例会把上一条正文带过来），await this.$nextTick() 后清空 documentId、detail、processUserBo、form、content、loadedContentHtml、contentBaseline、attachments、docNoSplitMode、docNoParts、lastSuggestDocNo、lastAutoSignOrg、nodeList；再 await this.loadInitForCreate()（GET /admin/document/init，带 applyTemplateId）与 await this.loadProcessNodes()，updateRouteDocumentId('') 通过 $router.replace 去掉 query.id，重定 baseSnapshot 并复位 skipLeaveConfirm。（`callId`: process__document__edit__c003__getDocumentInit） → 结果：回到空白新建表单，模板与建议文号按当前申请入口重取，审批流程卡片展示「提交后要走的流程」。 （`src/views/process/document/docEdit.vue#L818-L850`, `src/views/process/document/docEdit.vue#L856-L864`）

### 上传与移除公文附件（`flow_upload_attachment`）
- **触发入口**：`上传附件 / 删除` / `el-upload :http-request="uploadAttachment" :before-upload="beforeAttachmentUpload"；附件项 @click="removeAttachment(index)"`（`src/views/process/document/docEdit.vue#L261-L278`）
- **前置条件**：上传按钮与附件「删除」均 v-if="!readonly"；附件区整体 v-if="!readonly || attachments.length"；beforeAttachmentUpload 校验扩展名 ∈ ['pdf','doc','docx','xls','xlsx','png','jpg','jpeg']，不匹配提示「仅支持 PDF / 图片 / Word / Excel 附件」并返回 false；this.attachments.length >= 20 时提示「附件不能超过 20 个」并返回 false
  1. 条件：仅在扩展名与数量校验通过后 → uploadAttachment({ file, onSuccess, onError })：置 uploadLoading = true，await cosUploadFileObj({ filePath: file, typeName: 'document' }) 直传 COS；地址为空抛错（onError），成功则 this.attachments.push({ name: file.name, url }) 并 onSuccess(url)，finally 复位 uploadLoading。 → 结果：附件加入待保存列表（保存时按逗号拼成 attachmentUrls），附件不并入正文 PDF。 （`src/views/process/document/docEdit.vue#L1213-L1226`, `src/views/process/document/docEdit.vue#L1296-L1300`）
  2. 条件：仅在 !readonly 时显示删除入口 → removeAttachment(index) 用 this.attachments.splice(index, 1) 移除指定附件，不发请求，改动在下次保存时生效。 → 结果：附件从待保存列表移除，metaSnapshot 变化使 dirty 为 true（离开页面会提示未保存）。 （`src/views/process/document/docEdit.vue#L1228-L1230`, `src/views/process/document/docEdit.vue#L621-L634`）

### 只读态下载附件（`flow_attachment_download`）
- **触发入口**：`{{ item.name }}（附件文件名按钮）` / `@click="downloadAttachment(item)"（只读视图附件项，v-if="readonly" && v-if="attachments.length"）`（`src/views/process/document/docEdit.vue#L98-L105`）
- **前置条件**：只读视图（readonly 为 true）下附件以文件名按钮逐条呈现；编辑态用「删除」而非下载；downloadAttachment 内 if (!item || !item.url) return
  1. 条件：仅在 item.url 非空时 → this.downloadFileMixin({ fileUrl: item.url, fileName: item.name || '' })：非图片地址直接 window.open(fileUrl, '_blank')；图片地址则用 XMLHttpRequest + Blob + a.download 触发浏览器下载（传入的 fileName 只在 XHR 分支参与命名）。 → 结果：附件按后端给定文件名下载或在新标签页打开（附件不并入正文 PDF）。 （`src/views/process/document/docEdit.vue#L1006-L1012`, `src/common/mixin.js#L365-L378`）

### 返回/取消回到工作台首页（`flow_back_home`）
- **触发入口**：`返 回 / 取 消` / `@click="goBack"（顶栏、只读视图底栏与编辑态底栏三处）`（`src/views/process/document/docEdit.vue#L8`, `src/views/process/document/docEdit.vue#L169`, `src/views/process/document/docEdit.vue#L291`）
- **前置条件**：goBack 明确 push 首页而不是 $router.back()：刷新或直接打开时没有可回退历史（back 会退出系统），回退到同名路由还会出现地址变了页面没变；存在未保存改动时 beforeRouteLeave 仍会拦一道「当前内容未保存，确定离开？」（提交成功后 skipLeaveConfirm 为 true 则放行）
  1. 条件：无条件 → this.$router.push({ path: '/dashboard/home' }) 跳到工作台首页 constant__dashboard__home；离开前触发本页 beforeRouteLeave，dirty 且未放行时弹确认，取消则 next(false) 留在本页。 → 结果：回到 /dashboard/home；取消离开时停留本页且内容不丢。 （`src/views/process/document/docEdit.vue#L1432-L1440`, `src/views/process/document/docEdit.vue#L662-L670`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `process__document__edit__c001__getDocumentDetail` | 初始化/加载 | `GET /admin/document/detail` | `772108501a4f8fa7fce40251b664599ce9516592b18e562abe8e4fa3279947a6` | - | `src/views/process/document/docEdit.vue#L679` |
| `process__document__edit__c002__getDocumentInit` | loadTemplatesForEdit | `GET /admin/document/init` | `7dd83b7e01217c8a4e4cc387214105ea005dc5c4b23d7486f4a9210be5769be3` | - | `src/views/process/document/docEdit.vue#L709` |
| `process__document__edit__c003__getDocumentInit` | loadInitForCreate | `GET /admin/document/init` | `7dd83b7e01217c8a4e4cc387214105ea005dc5c4b23d7486f4a9210be5769be3` | - | `src/views/process/document/docEdit.vue#L722` |
| `process__document__edit__c004__getMyDocumentRecord` | tryLoadLastDocument | `GET /admin/document/myRecord` | `e353ce2ce8b224af931c70e104ae91f286e356ad184e38a1b4442af701933146` | - | `src/views/process/document/docEdit.vue#L779` |
| `process__document__edit__c005__getProcessNodes` | loadProcessNodes | `GET /admin/process/getProcessNodes` | `b7f54d413988ac7e6607fae36a7ea2d862cf46d3a728281adf91e7ac062f0376` | if (this.hasProcess) | `src/views/process/document/docEdit.vue#L878` |
| `process__document__edit__c006__getNodesByTemplateId` | loadProcessNodes | `GET /admin/process/getNodesByTemplateId` | `1ef0f882a5bf1819e8439bee140c5f97fb8646cf9acad59a9855ec51bcf2dc6c` | if (this.hasProcess) { try { const res = await getProcessNodes({ processId: this.processId }) ; if (XhyUtils.isIdEmpty(processTemplateId)) return | `src/views/process/document/docEdit.vue#L889` |
| `process__document__edit__c007__getApplyEnableTemplates` | resolveProcessTemplateId | `GET /admin/apply/template/applyEnableTemplates` | `aeadf6167c04902eca6f6efadd1f7fd2f518267d87f6866ebd4ad84413d96271` | - | `src/views/process/document/docEdit.vue#L904` |
| `process__document__edit__c008__cancelDocument` | 撤 回 | `POST /admin/document/cancel` | `fe256df69ef4164abcefa477082ba5c08ca59befdba0215f2f2b0df361f77c4e` | - | `src/views/process/document/docEdit.vue#L965` |
| `process__document__edit__c009__downloadDocument` | 下 载 | `GET /admin/document/download` | `681800e6ab0e6cbdae7c59415ced37e7d847727d035624bd2721e552842e28fc` | - | `src/views/process/document/docEdit.vue#L976` |
| `process__document__edit__c010__regenerateDocumentPdf` | 重新生成 PDF | `POST /admin/document/pdf/regenerate` | `68dc632d576c4d79b86ed366c816203de61985a1497e3549e53c540e56fb2450` | - | `src/views/process/document/docEdit.vue#L992` |
| `process__document__edit__c011__getDocumentInit` | 请选择公文模板 | `GET /admin/document/init` | `7dd83b7e01217c8a4e4cc387214105ea005dc5c4b23d7486f4a9210be5769be3` | if (this.documentId) { // 编辑态：文号以已保存值/用户填写为准，只按新模板重建三段拆分 this.initDocNoParts(this.form.docNo) ; if (XhyUtils.isIdEmpty(templateId)) { this.initDocNoParts(this.form.docNo) return } | `src/views/process/document/docEdit.vue#L1154` |
| `process__document__edit__c012__saveDocument` | saveDocument | `POST /admin/document/save` | `da7ba2ab07eede7c0c53df383b91150f89896674a495122f9a78c6527972c6bd` | if (this.saving) return null ; if (!(await this.validateBeforeSave())) return null | `src/views/process/document/docEdit.vue#L1304` |
| `process__document__edit__c013__submitDocument` | {{ submitButtonText }} | `POST /admin/document/submit` | `24184251963b5cf6d354ec8601bbbc7fd08de1028479fb3f129151a7c84043f6` | if (!saved) return | `src/views/process/document/docEdit.vue#L1362` |
| `process__document__edit__c014__previewDocument` | 预 览 | `POST /admin/document/preview` | `a9f08b0d3c190d80b36e73558164408307b70961cfa2473c3e6b707798c311b0` | if (!this.form.templateId) return this.$message.warning('请先选择公文模板') | `src/views/process/document/docEdit.vue#L1384-L1391` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__wEditor__wEditor`（`src/components/wEditor/wEditor.vue`，确定性：`conditional`）
  - `comp__components__documentRecordDialog`（`src/components/documentRecordDialog.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__declaration__processFormVis`（`src/components/declaration/processFormVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `window_open` → `pdfUrl`（参数：无，`src/views/process/document/docEdit.vue#L983`）
  - `window_open` → `this.detail.sealPdfUrl`（参数：无，`src/views/process/document/docEdit.vue#L1002`）
  - `push` → `process__document__config`（参数：无，`src/views/process/document/docEdit.vue#L1425`）
  - `push` → `process__applyCenter`（参数：无，`src/views/process/document/docEdit.vue#L1429`）
  - `push` → `constant__dashboard__home`（参数：无，`src/views/process/document/docEdit.vue#L1439`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__wEditor__wEditor`：正文富文本编辑器 wEditor（tagName wEditor）在 loading 结束后挂载（v-if="!loading"），以 v-model 绑定 this.content、:enable-image-upload="false" 关闭图片上传，@ready="handleEditorReady" 用编辑器规范化后的内容重建「未保存」基线。（`src/views/process/document/docEdit.vue#L245-L252`, `src/views/process/document/docEdit.vue#L1175-L1179`）
- **[route_navigation]** `process__document__config`：协会尚未配置公文模板时（!loading && !templates.length）顶部告警内的「去发文模板」按钮调 goConfig，this.$router.push({ path: '/process/document/config' }) 跳到发文模板页。（`src/views/process/document/docEdit.vue#L22-L27`, `src/views/process/document/docEdit.vue#L1424-L1426`）
- **[route_navigation]** `process__applyCenter`：首页带来的申请入口不可用时（!loading && applyTemplateChecked && !applyTemplateUsable）告警内的「去申请中心」按钮调 goApplyCenter，this.$router.push({ path: '/process/applyCenter' }) 跳到申请中心配置入口与审核流程。（`src/views/process/document/docEdit.vue#L30-L36`, `src/views/process/document/docEdit.vue#L1428-L1430`）
- **[route_navigation]** `$router.replace({query})`：地址栏与当前公文同步：updateRouteDocumentId 保留 applyTemplateId 并增删 query.id；保存首次落库、带出最近一条、切换记录、新建都会触发 $router.replace（不发后端请求）；reloadDocument 仅当地址栏 id 与目标不一致或存在 query.mode 时才 replace，并 delete query.mode 避免历史参数残留（同 id 刷新状态不触发路由变更）。（`src/views/process/document/docEdit.vue#L856-L864`, `src/views/process/document/docEdit.vue#L1039-L1044`）
- **[file_upload_cos]** `COS:fullInput`：保存/提交前把正文 HTML 上传为 COS 上的 .txt 对象（uploadRichTextContent，typeName 必须为 fullInput），内容未变时复用已有 contentUrl 以减少孤儿对象。（`src/views/process/document/docEdit.vue#L1187-L1193`, `src/views/process/document/docEdit.vue#L330`）
- **[file_upload_cos]** `COS:document`：附件通过 el-upload 的 :http-request 直传 COS（cosUploadFileObj，typeName 用 document 与正文的 fullInput 区分），最多 20 个、扩展名限 PDF/图片/Word/Excel。（`src/views/process/document/docEdit.vue#L1196-L1226`）
- **[api_mutation]** `/admin/document/save`：新建/编辑/驳回重填保存都走同一接口（id 为 0 表示新建），提交前也会先调用它落库；成功后回填 id 与归一化文号并重置未保存基线。（`src/views/process/document/docEdit.vue#L1283-L1337`）
- **[api_mutation]** `/admin/document/submit`：提交后公文进入审批流程（驳回重填的「重新提交」同样走该接口，后端按 processId 分两支），成功后页面原地转只读查看态。（`src/views/process/document/docEdit.vue#L1342-L1372`）

- **边界/异常**：created 主链路中 loadDetail / loadTemplatesForEdit / loadInitForCreate 抛错 → 被 created 的 try/catch 捕获并 console.error('初始化发文编辑页失败:')，finally 仍复位 loading 与 initialized，页面以已有数据渲染（缺模板时出现「去发文模板」告警）；tryLoadLastDocument 的 myRecord/详情失败与 loadProcessNodes 的节点接口失败各自在方法内 catch 只记录日志、不外抛，不会触发这段兜底。（`src/views/process/document/docEdit.vue#L655-L660`, `src/views/process/document/docEdit.vue#L781-L784`, `src/views/process/document/docEdit.vue#L790-L797`, `src/views/process/document/docEdit.vue#L880-L893`）
- **边界/异常**：首页入口带出的最近一条详情读不到（并发删除/无权限） → tryLoadLastDocument 回退成空白新建：documentId = ''、detail = {}、processUserBo = null 后 return，不会卡在「编辑一条不存在的公文」。（`src/views/process/document/docEdit.vue#L788-L797`）
- **边界/异常**：编辑的公文引用的模板已被删除（templateId > 0 但不在 templates 列表内） → form.templateId 置空并给 templateTip：普通态「原模板已删除，请重新选择」；驳回重填态「原模板已删除，无法重新提交，请先撤回后重新选择模板」（驳回重填禁换模板）。（`src/views/process/document/docEdit.vue#L754-L761`）
- **边界/异常**：解析审核流程模板 ID 失败（无 applyTemplateId 且 processType === 16 的入口不止 1 条，或接口异常） → resolveProcessTemplateId 返回空串（接口异常时 catch 后 return ''），loadProcessNodes 在 XhyUtils.isIdEmpty(processTemplateId) 时直接 return；审批流程卡片若也无 processId 则整块不渲染，有流程实例时显示「暂无流程节点信息」兜底。（`src/views/process/document/docEdit.vue#L902-L916`, `src/views/process/document/docEdit.vue#L886-L887`, `src/views/process/document/docEdit.vue#L498-L504`）
- **边界/异常**：当前登录人不在 canAudit 判据内（canAudit 为真但 userIds 不含本人）或 canRevoke 为真但状态不是签发中/本人不是拟稿人 → canAudit = !!(bo && bo.canAudit) && this.hasCurUser(bo.userIds)、canCancel = !!(bo && bo.canRevoke) && this.status === 1 && this.isApplyUser 取交为 false，「审 批」「撤 回」按钮均不渲染；伪造 URL 的 mode=resubmit 也不会把已签发公文变成可编辑（isResubmit 只认「签发中 + 回到开始节点 + 本人拟稿」）。（`src/views/process/document/docEdit.vue#L456-L463`, `src/views/process/document/docEdit.vue#L574-L583`）
- **边界/异常**：打开审批时 processId 为空 → openAuditDialog 直接 $message.warning('缺少流程信息，无法审批') 并 return，不唤起 process-form-vis。（`src/views/process/document/docEdit.vue#L945-L950`）
- **边界/异常**：下载正式件时后端未返回地址（尚未生成） → handleDownload 提示「尚未生成正式文件，请稍后重试」并 return，不执行 window.open。（`src/views/process/document/docEdit.vue#L977-L983`）
- **边界/异常**：文号与所选模板前缀/后缀不匹配（整串输入后点「拆成三段」） → parseDocNo 返回 null，trySplitDocNo 提示「当前文号与所选模板的前缀/后缀不匹配，无法拆分」并保持整串单输入（docNoSplitMode 仍为 false）。（`src/views/process/document/docEdit.vue#L1065-L1077`, `src/views/process/document/docEdit.vue#L1098-L1105`）
- **边界/异常**：用户已有未保存改动时离开页面 → beforeRouteLeave 判 dirty（initialized && 非正文字段快照变化或正文与编辑器基线不一致）时弹「当前内容未保存，确定离开？」，取消则 next(false) 留在本页；提交成功后 skipLeaveConfirm 置 true 放行。（`src/views/process/document/docEdit.vue#L662-L670`, `src/views/process/document/docEdit.vue#L632-L634`）
- **边界/异常**：附件扩展名不在白名单或数量已达 20 → beforeAttachmentUpload 返回 false 并 warning（「仅支持 PDF / 图片 / Word / Excel 附件」或「附件不能超过 20 个」），文件不会进入 uploadAttachment，也不发 COS 请求。（`src/views/process/document/docEdit.vue#L1196-L1207`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：四个共享组件的内部实现未展开在本页切片内：wEditor（正文编辑，apiCallCount 0）、document-record-dialog（申请记录列表，@open 时一次性 getMyDocumentRecord({ page: 1, size: 100 })，无分页控件）、process-log-vis（审批日志，内部导出走 exportProcessLog2Doc）、process-form-vis（流程审核，内部提交走 /admin/process/audit）；它们在何种条件下渲染/打开的判断已在本页记录，但内部请求参数与状态机需看组件自身源码。（`src/views/process/document/docEdit.vue#L313-L323`, `src/views/process/document/docEdit.vue#L245-L252`）
- **[runtime_dependent]**（`refId=None`）：接口失败时的提示文案多数由全局 resFn 与 axios 响应拦截器按后端 errmsg 透出（如 /admin/document/save、/admin/document/submit 的失败提示），本页 catch 只 console.error 记录，实际文案随后端返回变化；另 downloadFileMixin 在 consoleH5 iframe 模式下改为复制链接并弹「请打开浏览器下载」，行为取决于 window.xhyIframeSource。（`src/views/process/document/docEdit.vue#L1326-L1329`, `src/views/process/document/docEdit.vue#L1367-L1369`, `src/common/mixin.js#L365-L378`）
