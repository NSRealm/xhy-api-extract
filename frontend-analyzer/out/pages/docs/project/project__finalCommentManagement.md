# `/project/finalCommentManagement` — 项目评审 > 综评管理

- **`pageId`**：`project__finalCommentManagement` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/project/declaration/finalCommentManagement.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3523-L3530`

## 一、页面概览

「综评管理」页（/project/finalCommentManagement）位于「项目评审 -> 综评管理」，由「项目申报记录」页 declarationRecord.vue 内嵌的流程节点条 NodeStatusTrack 在综评节点（node.type === 'finalComment'）上的「管理」图标（onManage → goToFinalCommentPage(node)）以 id+nodeId 进入，评审历史页 commentHistory.vue 行内「评审结果」按钮 goToHistoryDetail(row) 再追加 historyId 与 eventName 进入只读历史模式。左侧菜单显隐由后端 res.path 动态重算，仅影响左侧导航，已登录用户仍可 URL 直达。首屏按 id && nodeId 串行加载申报详情（含综评节点）、申报类型、评审结果类型后拉取申报记录分页列表并预载专家组/用户组；页面提供「结束评审」（会议纪要 COS 上传）、「发起投票」（等额表决与差额选举两条接口链）、「修改评审结果」「流程淘汰」以及行内「详情/操作记录」，并跨页跳转评审历史、投票评选、申报详情、申报审核记录四个页面。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「项目评审 -> 综评管理」；真实页内入边是「项目评审 -> 项目申报记录」declarationRecord.vue 内嵌的流程节点条 NodeStatusTrack：综评节点（node.type === 'finalComment'）节点框上的「管理」图标（onManage → goToFinalCommentPage）以 {path: '/project/finalCommentManagement', query: {id: declarationId, nodeId: node.id}} 进入；评审历史页 commentHistory.vue 行内「评审结果」按钮 goToHistoryDetail(row) 再追加 historyId 与 eventName 复用本页查看历史评审结果。
- **URL 参数**：id=申报项目 ID（this.declarationId），用于 /admin/declaration/detail、申报类型/评审结果类型与列表查询；nodeId=综评节点 ID（this.nodeId），用于匹配 nodeInfo、列表 finalNodeId/searchNodeId、结束评审、发起投票与流程淘汰；historyId=评审历史 ID，存在时进入只读历史模式：隐藏结束评审/发起投票/更多功能/批量按钮，列表改走 /admin/declaration/getHistoryRelationList；eventName=评审事件名称，historyId 模式下展示在筛选行（historyId && historyEventName）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/finalCommentManagement`） · 静态隐藏：`False`
- 静态路由 /project/finalCommentManagement 声明在 asyncRouterMap 内，未设置 meta.adminPerm，也没有硬编码隐藏覆盖（staticHidden: false）
- 左侧菜单显隐由 permission.js 第 42-44 行按后端返回的 res.path 动态重算 meta.hidden：child.meta.adminPerm 为空时取 !checkPathExistence(role, route[i].path, menuPath(route[i], child))，后端菜单下发该路径则显示、未下发则隐藏——仅决定左侧导航是否出现，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 名单（白名单仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，beforeEach 先校验 getShId()/getAdminId()/getAuthorization()，缺失时 next({path: '/login'})
- 登录且动态路由已生成后，beforeEach 仅按登录态与 to.matched 中 meta.adminPerm 拦截（本路由未配置 adminPerm）；动态路由由 loadChamberRoutes 里 router.addRoutes(addRouter) 全量注册，不依据后端菜单路径拦截 URL 直达，后端菜单路径只影响第一层左侧导航显隐

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「结束评审」「发起投票」与「更多功能」下拉均受 v-if="!historyId"；表格 #batch 插槽内「修改评审结果」「流程淘汰」除受 v-if="!Boolean(historyId)" 外，还受 xhy-table 的 showBatch 控制（selectedRows.length > 0 才渲染 batch 区），未勾选记录时整块不显示
- 「返 回」按钮无额外守卫，始终渲染
- 申报类型下拉受 v-if="projectTypeList.length"、评审结果下拉受 v-if="resultTypeList.length"，两者均 @change="_search"
- 「当前节点：」行受 v-if="nodeInfo && nodeInfo.name"；历史事件名受 v-if="historyId && historyEventName"
- 行内操作：「详情」常显；「操作记录」按 row.processId 二选一——非空时 @click="showProcessLog(row.processId)"，否则 v-else 走 @click="goDeclarationRecordAudit(row)"
- 动态列循环 v-for="column in tableColumn" 且 v-if="column.prop !== 'expertScore' && column.prop !== 'groupName'"，仅 ['declareResult','groupName'].includes(column.prop) 时右固定；可排序列写死为 ['declareTime','projectType','declareResult'].includes(item.prop) ? 'custom' : false
- 「结束评审」弹窗中会议纪要文件名区域受 v-if="endReviewForm.fileUrl"，上传后以 <a :href> 展示并带清除图标（@click="endReviewForm.fileUrl = ''"）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直连 10 条后端接口契约（xhy-declare-service 的 /admin/declaration/* 与 xhy-api 的 /admin/process/*），均经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装在发包前自动注入 shId（branchId 仅在本地 haveBranch 且有 branchId 时注入）公共参数，并附加 sign（MD5）与 signTimeStamp 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（mixin created 先于组件 created 执行） → pageStateMixin.created 以 this.$route.fullPath 为 key 从 Vuex pageCommonState 取缓存对象，对组件同名 data（page/size/keyword/sortType/moreSearchParams/searchFields/projectTypeId/resultTypeId）逐一覆盖恢复；首次进入缓存为空对象，等价无操作。；结果：再次进入同一 fullPath（含 query）时恢复上次的筛选、分页与排序状态；beforeDestroy 时按 needSetDataKeyMixin（组件 created 第 315 行赋值）回存。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/common/pageStateMixin.js#L22-L28`, `src/views/project/declaration/finalCommentManagement.vue#L315`）
2. **[created]** 条件：无条件 → 从 $route.query 解构 {id, nodeId, historyId, eventName}，写入 declarationId / nodeId / historyId（historyId || ''）/ historyEventName（eventName || ''）；把 page、size、keyword、sortType、moreSearchParams、searchFields、projectTypeId、resultTypeId 登记进 needSetDataKeyMixin。；结果：参数就位并决定是否为历史只读模式；后续所有首屏请求都要求 id && nodeId 同时非空。 （证据：`src/views/project/declaration/finalCommentManagement.vue#L315-L320`）
3. **[created]** 条件：仅在 id && nodeId 同时非空（if (id && nodeId)）时 → await this.getDetail() 调用 /admin/declaration/detail（id = declarationId），把返回 data 逐键 this.$set 进 declaration（标题等展示字段）。（覆盖 `callId`: project__finalCommentManagement__c003__getDeclarationDetail）；结果：页面标题 declaration.title 就位；errno !== 0 时仅 warning 后中断 getDetail，不阻断 created 后续步骤。 （证据：`src/views/project/declaration/finalCommentManagement.vue#L322-L323`, `src/views/project/declaration/finalCommentManagement.vue#L335-L343`）
4. **[created]** 条件：仅在 /admin/declaration/detail 返回的 processTemplateId 为真（if (res.processTemplateId)）时 → 在 getDetail 内按 {shId, templateId: res.processTemplateId, nodeType: 'finalComment'} await 调用 /admin/declaration/process/getNodesByTemplateId，并用 String(node.id) === String(this.nodeId) 从节点数组中定位 nodeInfo。（覆盖 `callId`: project__finalCommentManagement__c004__getDeclarationNodesByTemplateId）；结果：「当前节点：{{ nodeInfo.name }}」就位；nodesRes.errno === 0 且 data 为数组时才 find，未命中则 nodeInfo 为 undefined，当前节点行隐藏。 （证据：`src/views/project/declaration/finalCommentManagement.vue#L344-L355`, `src/views/project/declaration/finalCommentManagement.vue#L8-L10`）
5. **[created]** 条件：无条件（上一步 await 完成后串行发起） → await this.getProjectTypes() 调用 /admin/declaration/projectType/projectTypes（shId + declareId）并把返回值整体赋给 projectTypeList；该接口由 http.resFn 包装：errno === 0 才 resolve 响应 data（故 res 即列表数据），errno !== 0 时 resFn 先 ELEMENT.Message warning(res.errmsg) 再 reject；页面 try/catch 只额外 console.error('获取申报类型失败:', e)，不阻断 created 后续。（覆盖 `callId`: project__finalCommentManagement__c005__projectTypes）；结果：「申报类型」下拉在 projectTypeList.length > 0 时渲染，供列表按申报类型过滤。 （证据：`src/views/project/declaration/finalCommentManagement.vue#L324`, `src/views/project/declaration/finalCommentManagement.vue#L358-L369`, `src/views/project/declaration/finalCommentManagement.vue#L23-L30`, `src/api/project.js#L224-L226`, `src/plugins/axios.js#L264-L285`）
6. **[created]** 条件：无条件（串行发起） → await this.getResultTypes() 调用 /admin/declaration/resultType/list（shId + declareId，this.nodeId 非空时追加 nodeId）并把返回值整体赋给 resultTypeList；该接口同样由 http.resFn 包装（errno !== 0 时 resFn 先 warning 再 reject，页面 catch 只额外 console.error('获取评审结果类型失败:', e)）。（覆盖 `callId`: project__finalCommentManagement__c006__resultTypes）；结果：「评审结果」下拉在 resultTypeList.length > 0 时渲染；该列表还作为发起投票弹窗的默认选项来源。 （证据：`src/views/project/declaration/finalCommentManagement.vue#L325`, `src/views/project/declaration/finalCommentManagement.vue#L371-L387`, `src/views/project/declaration/finalCommentManagement.vue#L32-L39`, `src/api/project.js#L323-L325`, `src/plugins/axios.js#L264-L285`）
7. **[created]** 条件：无条件（未加 await，按源码顺序在 getResultTypes 之后同步发起，与下一步 loadUserGroups 异步并发完成） → this.getList() 组装 {shId, page, size, declarationId, sortType, sortNode, sortField, ...moreSearchParams}，keyword/projectTypeId/resultTypeId 非空时追加，nodeId 非空时同时写入 finalNodeId 与 searchNodeId；historyId 非空走 getHistoryRelationListWrap，否则 getDeclarationRecordListWrap（两者均经 withLatestOnlyDecorator 只保留最新响应）。成功后写 list / total 并调用 this.$refs.moreSearch.getSearchValNum() 刷新更多搜索已选条件计数。页面同屏挂载 xhy-table（#batch 与 #column 插槽）、field-table-column、custom-table-column 与 more-search。；结果：申报记录表格与分页渲染完成，tableLoading 复位；响应为空（被 withLatestOnlyDecorator 丢弃）时保持原列表。 （证据：`src/views/project/declaration/finalCommentManagement.vue#L326`, `src/views/project/declaration/finalCommentManagement.vue#L390-L430`, `src/views/project/declaration/finalCommentManagement.vue#L48-L50`, `src/views/project/declaration/finalCommentManagement.vue#L68-L115`）
8. **[created]** 条件：仅在 !this.historyId 时（历史只读模式不预载用户组） → this.loadUserGroups()（未 await）用 Promise.allSettled 并行两次调用 /admin/process/userGroupList：基础参数 {page: 1, limit: 500, type: 0} 分别叠加 isExpert: false 与 isExpert: true，结果分别写入 normalUserGroups / expertUserGroups；单次 errno !== 0 时抛错被 allSettled 吞掉，对应分组置 []。（覆盖 `callId`: project__finalCommentManagement__c008__userGroupList）；结果：computed voterOptions 按非空分组生成「专家组 / 用户组」候选项，供「发起投票」弹窗选择投票人范围。 （证据：`src/views/project/declaration/finalCommentManagement.vue#L327-L329`, `src/views/project/declaration/finalCommentManagement.vue#L672-L689`, `src/views/project/declaration/finalCommentManagement.vue#L301-L311`）

## 四、用户核心交互流

### 结束当前综评节点的评审（可上传会议纪要）（`flow_end_review`）
- **触发入口**：`结束评审` / `@click="showEndReviewDialog"`（`src/views/project/declaration/finalCommentManagement.vue#L13`）
- **前置条件**：按钮可见条件：v-if="!historyId"（查看评审历史时不出现）；评审事件名称必填：endReviewRules.eventName = [{ required: true, message: '请输入评审事件名称', trigger: 'blur' }]；二次确认：$confirm('确定要结束评审吗？此操作将批量通过当前节点，请谨慎操作！')
  1. 条件：无条件 → showEndReviewDialog 重置 endReviewForm = {eventName: '', fileUrl: ''} 与 meetingFileName，置 endReviewDialogVisible = true 打开「结束当前评审」弹窗。 → 结果：弹窗出现，表单为空待填。 （`src/views/project/declaration/finalCommentManagement.vue#L493-L500`）
  2. 条件：仅在点击弹窗内「上传」选择文件时 → el-upload 先走 :before-upload="beforeUploadFileMixin"：按 file.name 取扩展名查 mixin 的 fileExtMapMixin 白名单，未命中则 this.$message.warning('抱歉，暂不支持该文件类型的上传！') 并 return false 阻止上传。 → 结果：仅白名单扩展名（doc/docx/xls/xlsx/pdf/ppt/pptx 等）可继续上传。 （`src/views/project/declaration/finalCommentManagement.vue#L135-L142`, `src/common/mixin.js#L471-L479`）
  3. 条件：仅在扩展名校验通过后 → uploadMeetingFile({file, onSuccess}) 调用 cosUploadFileObj({filePath: file, typeName: 'declaration', type: 'meeting'}) 上传会议纪要；成功后 endReviewForm.fileUrl = res、meetingFileName = file.name、onSuccess(res) 并 this.$message.success('上传成功')；失败 catch 中 console.error('上传失败:', err) 与 this.$message.warning('上传失败')。 → 结果：会议纪要拿到 COS 地址，弹窗内以文件名链接形式回显（v-if="endReviewForm.fileUrl"）。 （`src/views/project/declaration/finalCommentManagement.vue#L502-L517`, `src/views/project/declaration/finalCommentManagement.vue#L143-L147`）
  4. 条件：无条件（点击弹窗底部「确 定」） → confirmEndReview → this.$refs.endReviewForm.validate(valid => { if (!valid) return; ... })，校验评审事件名称必填。 → 结果：校验失败直接返回，不发请求、不弹二次确认。 （`src/views/project/declaration/finalCommentManagement.vue#L520-L522`, `src/views/project/declaration/finalCommentManagement.vue#L266-L270`）
  5. 条件：仅在表单校验通过后 → await this.$confirm('确定要结束评审吗？此操作将批量通过当前节点，请谨慎操作！', '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'}) 二次确认；取消时进入 catch，error === 'cancel' 分支静默返回。 → 结果：未确认前不产生写请求。 （`src/views/project/declaration/finalCommentManagement.vue#L524-L529`）
  6. 条件：仅在二次确认通过后 → 置 endReviewLoading = true，组装 {shId, declareId: declarationId, nodeId, eventName: endReviewForm.eventName, fileUrl: endReviewForm.fileUrl || undefined}，keyword/projectTypeId/resultTypeId 非空时追加，GET /admin/declaration/finalVote/finishFinalComment 结束当前综评节点。（`callId`: project__finalCommentManagement__c007__declarationtransNode） → 结果：返回 res.errno / res.errmsg，决定提示与是否刷新。 （`src/views/project/declaration/finalCommentManagement.vue#L531-L544`）
  7. 条件：仅在 res.errno !== 0 时 → this.$message.warning(res.errmsg || '结束评审失败') 并 return，弹窗保持打开。 → 结果：失败提示，便于用户修正后重试。 （`src/views/project/declaration/finalCommentManagement.vue#L545-L548`）
  8. 条件：仅在 res.errno === 0 时 → this.$message.success('结束评审成功')、endReviewDialogVisible = false 关闭弹窗，并 this.getList() 刷新申报记录列表（当前节点通过后行数据随之变化）。 → 结果：弹窗关闭、列表刷新为本节点最新状态。 （`src/views/project/declaration/finalCommentManagement.vue#L550-L553`）
  9. 条件：无条件（finally） → endReviewLoading = false 解除「确 定」按钮 loading；非 cancel 的异常另行 console.error('结束评审失败:', error) + warning('结束评审失败')。 → 结果：按钮恢复可点击，异常有明确提示。 （`src/views/project/declaration/finalCommentManagement.vue#L554-L561`）

### 发起综评投票（等额表决 / 差额选举）（`flow_launch_vote`）
- **触发入口**：`发起投票（弹窗底部提交）` / `@click="openLaunchDialog" → <vote-launch-dialog @submit="submitLaunch">`（`src/views/project/declaration/finalCommentManagement.vue#L14`, `src/views/project/declaration/finalCommentManagement.vue#L170-L177`）
- **前置条件**：「发起投票」按钮可见条件：v-if="!historyId"；投票名称/投票人/截止时间/赞成数区间的校验由 vote-launch-dialog 组件内部完成，通过后才 emit('submit', form)；差额选举（DIFFERENCE）先预览范围并二次确认；等额表决（EQUAL）提交前弹「投票范围为当前列表筛选结果」确认
  1. 条件：无条件 → openLaunchDialog：若 normalUserGroups 与 expertUserGroups 均为空则 await this.loadUserGroups()（复用首屏的双发 /admin/process/userGroupList）；launchForm.groupName 为空时用 [declaration.title, nodeInfo && nodeInfo.name].filter(Boolean).join(' - ').slice(0, 200) 预填；options 为空时用 resultTypeList.map((item, index) => ({name: item.name, electionNum: 1, sortOrder: index + 1})) 预填；置 launchVisible = true 打开「发起投票」弹窗，并把 voterOptions 与 loading 传入。 → 结果：弹窗带默认名称、默认选项与「专家组/用户组」投票人候选打开。 （`src/views/project/declaration/finalCommentManagement.vue#L644-L662`, `src/views/project/declaration/finalCommentManagement.vue#L170-L177`, `src/views/project/declaration/finalCommentManagement.vue#L301-L311`）
  2. 条件：无条件（弹窗 emit submit） → submitLaunch(form) 置 launchLoading = true，先 buildVoteRecordQuery(form.voteType === 'DIFFERENCE') 组装 recordQuery {shId, declarationId, searchNodeId: nodeId}；等额表决补 page: 1、size: 500；keyword/projectTypeId/resultTypeId 非空时追加；moreSearchParams.searchCondition 存在时 Object.assign(recordQuery, moreSearchParams) 合并更多搜索条件。 → 结果：得到本次投票的投票范围（recordQuery），镜像当前列表筛选条件。 （`src/views/project/declaration/finalCommentManagement.vue#L695-L699`, `src/views/project/declaration/finalCommentManagement.vue#L758-L777`）
  3. 条件：仅在 form.voteType === 'DIFFERENCE'（差额选举）时 → 组装 payload {shId, declareId: declarationId, nodeId, scene: 'FINAL_COMMENT', expertGroupId: null, voterOrgId: form.orgId, title: form.groupName, endTime: form.endTime, handSigned: form.handSigned, options: form.options, recordQuery} 后调用 voteLaunchMixin 的 previewAndLaunchElection(payload)。 → 结果：进入「预览范围 → 二次确认 → 发起」的差额选举流程。 （`src/views/project/declaration/finalCommentManagement.vue#L700-L715`）
  4. 条件：仅在 previewAndLaunchElection 内逐步执行时 → 先 POST /admin/declaration/projectElection/preview 取 data.candidateCount / data.voterCount；若 options 的 electionNum 之和 totalElectionNum >= candidateCount 则 warning('选票分类总名额必须小于待评对象数') 并 return false；否则 $confirm(`待评对象 X 个、选票分类 Y 类、每人总选 Z 个、投票人 N 人，确定发起？`) 后 POST /admin/declaration/projectElection/launch，成功提示「发起成功，已通知投票人」并 return true；若 preview 接口 errno !== 0，mixin 先 warning(previewRes.errmsg || '加载投票范围失败') 并 return false，submitLaunch 直接 return（弹窗保持打开，launchLoading 由 finally 复位）（`callId`: project__finalCommentManagement__c001__projectElectionPreview, project__finalCommentManagement__c002__projectElectionLaunch） → 结果：差额选举在服务端建单并发通知；名额不足时提前拦截不下发 launch。 （`src/common/mixins/voteLaunchMixin.js#L14-L46`, `src/common/mixins/voteLaunchMixin.js#L14-L20`）
  5. 条件：仅在 previewAndLaunchElection 返回 true 时 → this.launchVisible = false 关闭弹窗并 this.goVoteSelection() 跳转投票评选页 /project/finalCommentVote，随后 return 结束 submitLaunch。 → 结果：离开本页进入投票评选页查看已发起的差额选举。 （`src/views/project/declaration/finalCommentManagement.vue#L715-L719`, `src/views/project/declaration/finalCommentManagement.vue#L588-L596`）
  6. 条件：仅在 form.voteType !== 'DIFFERENCE'（等额表决）时 → await this.$confirm('投票范围为当前列表筛选结果，确定发起投票？', '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'}) 后组装 payload {shId, declareId, processNodeId: this.nodeId, groupName: form.groupName, orgId: form.orgId, endTime, handSigned, noAbstain, needVoteNote, passLimitMin, passLimitMax, recordQuery}，POST /admin/declaration/finalVote/launch。（`callId`: project__finalCommentManagement__c009__finalCommentVoteLaunch） → 结果：等额表决在服务端建单；errno !== 0 时 warning(res.errmsg || '发起失败') 并 return。 （`src/views/project/declaration/finalCommentManagement.vue#L721-L743`）
  7. 条件：仅在等额表决 res.errno === 0 时 → this.$message.success('发起成功，已通知投票人')、launchVisible = false 关闭弹窗并 this.goVoteSelection() 跳转 /project/finalCommentVote 查看表决历史。 → 结果：投票创建成功并跳转到投票评选页。 （`src/views/project/declaration/finalCommentManagement.vue#L744-L747`）
  8. 条件：仅在抛出 cancel / close 之外的异常时 → catch 中 console.error('发起投票失败:', e) 与 this.$message.error('发起投票失败')；e === 'cancel' 或 'close' 时静默，不提示。 → 结果：异常有提示，取消无打扰。 （`src/views/project/declaration/finalCommentManagement.vue#L748-L752`）
  9. 条件：无条件（弹窗关闭时 @closed） → handleLaunchClosed 清空 launchForm.endTime、passLimitMin、passLimitMax 与 options，避免上次填写被带到下一次发起；finally 中 launchLoading = false。 → 结果：弹窗重复打开时字段干净，仅保留 groupName/orgId 等可复用项。 （`src/views/project/declaration/finalCommentManagement.vue#L664-L670`, `src/views/project/declaration/finalCommentManagement.vue#L753-L755`）

### 批量修改勾选记录的评审结果（`flow_set_result`）
- **触发入口**：`修改评审结果` / `@click="clickSetResultBtn"`（`src/views/project/declaration/finalCommentManagement.vue#L72`）
- **前置条件**：可见条件：v-if="!Boolean(historyId)"（历史只读模式隐藏批次按钮区）；需先在表格中勾选记录：xhy-table 的 batch 区只在 selectedRows.length > 0 时渲染（showBatch），未勾选时按钮不可见；clickSetResultBtn 内 multipleSelection 为空的 warning 是模板路径不可达的防御性死代码
  1. 条件：仅在 multipleSelection 为空时（防御性分支，正常 UI 路径不可达：未勾选时 batch 区不渲染） → this.$message.warning('请先选择申报记录！') 并 return，不打开弹窗。 → 结果：提示先勾选；正常 UI 下按钮不显示，该分支不会触发。 （`src/views/project/declaration/finalCommentManagement.vue#L599-L602`, `src/components/xhyTable/xhyTable.vue#L41-L45`, `src/components/xhyTable/xhyTable.vue#L58-L61`）
  2. 条件：仅在已勾选记录时 → setResultVis = true 打开共享弹窗 set-result-dialog，传入 :declaration-id、:selected-records="multipleSelection"、:node-id；组件内部自带评审结果类型列表（/admin/declaration/resultType/list）与提交逻辑。 → 结果：弹窗出现，展示勾选条数与结果类型选择。 （`src/views/project/declaration/finalCommentManagement.vue#L603`, `src/views/project/declaration/finalCommentManagement.vue#L160-L167`）
  3. 条件：仅在子组件 emit refresh（保存成功）时 → handleSetResultSuccess() 调用 this.getList() 重新拉取当前页列表，刷新被修改记录的评审结果列；emit close 时 setResultVis = false 关闭弹窗。 → 结果：列表即时反映新的评审结果。 （`src/views/project/declaration/finalCommentManagement.vue#L606-L609`, `src/views/project/declaration/finalCommentManagement.vue#L164-L166`）

### 批量流程淘汰勾选的申报记录（`flow_batch_eliminate`）
- **触发入口**：`流程淘汰` / `@click="batchEliminate"`（`src/views/project/declaration/finalCommentManagement.vue#L73`）
- **前置条件**：可见条件：v-if="!Boolean(historyId)"；需先勾选记录（batch 区只在 selectedRows.length > 0 时渲染，未勾选时按钮不可见；recordIds 为空的 warning 是模板路径不可达的防御性死代码）；eliminateLoading 为 true 时防重入直接返回；二次确认：$confirm(`确认流程淘汰 N 条记录吗？淘汰后记录不再进入下一节点。`)
  1. 条件：仅在过滤后的 recordIds 为空时（防御性分支，正常 UI 路径不可达：未勾选时 batch 区不渲染） → recordIds = (this.multipleSelection || []).map(item => item.id).filter(Boolean)；为空时 this.$message.warning('请先选择申报记录！') 并 return。 → 结果：提示先勾选、不发起请求；正常 UI 下按钮不显示，该分支不会触发。 （`src/views/project/declaration/finalCommentManagement.vue#L780-L781`）
  2. 条件：仅在点击确认框「确定」时 → await this.$confirm(`确认流程淘汰 ${recordIds.length} 条记录吗？淘汰后记录不再进入下一节点。`, '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'})；catch 中直接 return，取消则不执行。 → 结果：确认后才进入淘汰请求。 （`src/views/project/declaration/finalCommentManagement.vue#L782-L790`）
  3. 条件：仅在 this.eliminateLoading 为 false 时 → 置 eliminateLoading = true 后 POST /admin/declaration/finalComment/batchProcess，参数 {shId, nodeId: this.nodeId, recordIds, action: 'ELIMINATE', remark: '综合评审流程淘汰'}。（`callId`: project__finalCommentManagement__c010__finalCommentBatchProcess） → 结果：服务端把这些记录淘汰出下一节点；重复点击被 eliminateLoading 拦截。 （`src/views/project/declaration/finalCommentManagement.vue#L791-L800`）
  4. 条件：仅在 !res 或 res.errno !== 0 时 → this.$message.warning((res && res.errmsg) || '流程淘汰失败') 并 return。 → 结果：失败提示，列表保持不变。 （`src/views/project/declaration/finalCommentManagement.vue#L801-L803`）
  5. 条件：仅在 res.errno === 0 时 → this.$message.success('流程淘汰成功')、multipleSelection = []、this.$refs.Table && this.$refs.Table.clearSelection() 清空表格勾选，并 this.getList() 刷新列表。 → 结果：勾选态清空、列表刷新为淘汰后的结果；finally 中 eliminateLoading = false。 （`src/views/project/declaration/finalCommentManagement.vue#L804-L810`）

### 通过「更多功能」进入评审历史或投票评选（`flow_more_commands`）
- **触发入口**：`更多功能（评审历史 / 投票评选）` / `@command="moreCommand"`（`src/views/project/declaration/finalCommentManagement.vue#L54-L62`）
- **前置条件**：外层 template 可见条件：v-if="!historyId"（历史只读模式不出现）
  1. 条件：仅在 command === 'goToCommentHistory' 时 → moreCommand 调用 goToCommentHistory()：this.$router.push({path: '/project/commentHistory', query: {id: this.declarationId, nodeId: this.nodeId}})。 → 结果：进入评审历史列表；历史页再用 historyId + eventName 回到本页查看某次历史结果。 （`src/views/project/declaration/finalCommentManagement.vue#L566-L586`）
  2. 条件：仅在 command === 'goVoteSelection' 时 → moreCommand 调用 goVoteSelection()：this.$router.push({path: '/project/finalCommentVote', query: {id: this.declarationId, nodeId: this.nodeId}})。 → 结果：进入投票评选页查看本节点已发起的表决。 （`src/views/project/declaration/finalCommentManagement.vue#L566-L575`, `src/views/project/declaration/finalCommentManagement.vue#L588-L596`）

### 查看单条申报记录详情（`flow_record_detail`）
- **触发入口**：`详情` / `@click="recordDetail(row)"`（`src/views/project/declaration/finalCommentManagement.vue#L108`）
- **前置条件**：行内按钮，无额外可见守卫
  1. 条件：无条件 → recordDetail(row, hasVerify = false) 以 {path: '/project/recordDetail', query: {id: row.id, hasVerify}} 跳转；模板只以 recordDetail(row) 调用，hasVerify 恒为 false，且目标页 recordDetail.vue 只读取 query.id、不读取 hasVerify（hasVerify === 'true' 的材料审核语义只在 recordAudit.vue 中生效，本页不传 true）。 → 结果：进入申报详情页查看该记录材料。 （`src/views/project/declaration/finalCommentManagement.vue#L617-L624`, `src/views/project/declaration/recordDetail.vue#L254-L257`, `src/views/project/declaration/recordAudit.vue#L313-L315`）

### 查看/跳转申报记录的操作记录（`flow_process_log`）
- **触发入口**：`操作记录` / `row.processId ? @click="showProcessLog(row.processId)" : @click="goDeclarationRecordAudit(row)"`（`src/views/project/declaration/finalCommentManagement.vue#L109-L110`）
- **前置条件**：两个同名按钮互斥：v-if="row.processId" 显示弹窗版，v-else 显示跳转版
  1. 条件：仅在 row.processId 为真时 → showProcessLog(processId)：先 if (!processId) return 兜底，再 this.$refs['processLogVis'].showProcessLog(processId) 打开共享「操作记录」弹窗（内部 process-log 组件加载该流程日志，标题栏含下载入口）。 → 结果：弹窗展示该记录已走的流程节点与审核日志。 （`src/views/project/declaration/finalCommentManagement.vue#L626-L630`, `src/views/project/declaration/finalCommentManagement.vue#L157`）
  2. 条件：仅在 row.processId 为空（v-else）时 → goDeclarationRecordAudit(row)：this.$router.push({path: '/project/declarationRecordAudit', query: {id: row.id}})。 → 结果：进入申报审核记录页查看该记录的历史审核信息。 （`src/views/project/declaration/finalCommentManagement.vue#L632-L640`）

### 按类型/关键字/排序/分页筛选列表（`flow_filter_and_page`）
- **触发入口**：`申报类型、评审结果下拉，关键字输入框，表格排序与分页` / `@change="_search"、@input="_search"、@sort-change="sortChange"、@size-change="search"、@current-change="getList"`（`src/views/project/declaration/finalCommentManagement.vue#L23-L46`, `src/views/project/declaration/finalCommentManagement.vue#L69`, `src/views/project/declaration/finalCommentManagement.vue#L117-L120`）
- **前置条件**：申报类型下拉仅在 projectTypeList.length 非空时渲染；评审结果下拉仅在 resultTypeList.length 非空时渲染；关键字输入框 maxlength=20，placeholder 为「搜索项目名称、编号、姓名、手机号」
  1. 条件：仅在筛选变化触发的 _search 中 → _search = debounce(function () { this.page = 1; this.search(); }, 300)：先回到第 1 页再 search() → getList()，按 keyword/projectTypeId/resultTypeId/finalNodeId/searchNodeId/moreSearchParams 组参重新请求列表。 → 结果：列表按最新筛选重置到首页，300ms 内连续输入只发一次请求。 （`src/views/project/declaration/finalCommentManagement.vue#L433-L440`, `src/views/project/declaration/finalCommentManagement.vue#L390-L408`）
  2. 条件：仅在表格 sort-change 事件中 → sortChange({prop, order})：order 有值时 sortNode = null、sortField = prop、sortType = order === 'ascending' ? 'asc' : 'desc'；order 为空时 sortNode / sortField / sortType 全部置空字符串；随后 changeSortType() 回到 page = 1 并 getList()。 → 结果：服务端按 sortField + sortType 重新排序当前列表。 （`src/views/project/declaration/finalCommentManagement.vue#L459-L476`）
  3. 条件：无条件（more-search 触发 requestListBySearch） → requestListBySearch(type)：let moreParams = this.$refs.moreSearch?.getRequestMoreParams(this.searchFields || [])；把 {searchCondition: moreParams.searchCondition, ...moreParams.params} 合并进 this.moreSearchParams 后调用 this._search()。 → 结果：更多搜索条件进入下一次列表请求的公共参数。 （`src/views/project/declaration/finalCommentManagement.vue#L442-L452`, `src/views/project/declaration/finalCommentManagement.vue#L48-L50`）
  4. 条件：仅在列表请求返回且 res.errno === 0 时 → 写入 list / total、tableLoading = false，并执行 this.$refs.moreSearch && this.$refs.moreSearch.getSearchValNum() 刷新更多搜索已选条件计数；res 为空（被 withLatestOnlyDecorator 丢弃）时仅复位 loading。 → 结果：表格、分页总数与更多搜索角标同步更新；分页 size-change 走 search()、current-change 走 getList()。 （`src/views/project/declaration/finalCommentManagement.vue#L420-L430`, `src/views/project/declaration/finalCommentManagement.vue#L117-L120`）

### 自定义操作列表头显示的字段列（`flow_table_columns`）
- **触发入口**：`操作列表头的列配置器` / `<custom-table-column @updateTableColumns="updateTableColumns">`（`src/views/project/declaration/finalCommentManagement.vue#L101-L102`）
- **前置条件**：组件绑定 :list-type="12"、:sub-type="0"、:subject-id="declarationId"，列配置按申报列表类型持久化
  1. 条件：无条件（子组件回传列配置后） → updateTableColumns(newTableColumns)：先 tableColumn = []，在 $nextTick 中按列配置 map——sortable 写死为 ['declareTime', 'projectType', 'declareResult'].includes(item.prop) ? 'custom' : false（列配置里的 sortable 不再采信），filter(v => v.show) 过滤隐藏列；同时 searchFields = tableColumn.filter(item => item.searchable) 驱动 more-search 可选搜索字段。 → 结果：表格列与更多搜索字段同步刷新，动态扩展字段列一律不可排序（后端无排序分支）。 （`src/views/project/declaration/finalCommentManagement.vue#L478-L490`, `src/views/project/declaration/finalCommentManagement.vue#L88-L95`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/project/declaration/finalCommentManagement.vue#L15`）
- **前置条件**：按钮无可见守卫，始终渲染
  1. 条件：无条件 → 本页覆写了 mixin 的 returnBack()：直接 this.$router.go(-1) 回退上一页，不调用 $closeTagView 清理页签缓存。 → 结果：回退到来源页（流程节点跟踪所在页或评审历史页）。 （`src/views/project/declaration/finalCommentManagement.vue#L813-L816`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__finalCommentManagement__c001__projectElectionPreview` | previewAndLaunchElection | `POST /admin/declaration/projectElection/preview` | `ac4c35d9195e12c08163a3659880bef9620a9e1d5439918ffc0d954ee781daf0` | - | `src/common/mixins/voteLaunchMixin.js#L16` |
| `project__finalCommentManagement__c002__projectElectionLaunch` | previewAndLaunchElection | `POST /admin/declaration/projectElection/launch` | `6014afeccb2569958239f8088fbf1bb932b9b725451d59cff94acf91075eb1ee` | - | `src/common/mixins/voteLaunchMixin.js#L40` |
| `project__finalCommentManagement__c003__getDeclarationDetail` | 初始化/加载 | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | - | `src/views/project/declaration/finalCommentManagement.vue#L336` |
| `project__finalCommentManagement__c004__getDeclarationNodesByTemplateId` | 初始化/加载 | `GET /admin/declaration/process/getNodesByTemplateId` | `0d6bc862c88c54e0ff2d821d9f5c7ffb67f7adec3f161c2264a123cb883e4152` | if (res.errno !== 0) return this.$message.warning(res.errmsg); ; if (res.processTemplateId) | `src/views/project/declaration/finalCommentManagement.vue#L351` |
| `project__finalCommentManagement__c005__projectTypes` | getProjectTypes | `GET /admin/declaration/projectType/projectTypes` | `805ec84012f0e368df6ae3150171261ffe20c0cec68f60684f8a1a3179017f97` | - | `src/views/project/declaration/finalCommentManagement.vue#L361-L364` |
| `project__finalCommentManagement__c006__resultTypes` | getResultTypes | `GET /admin/declaration/resultType/list` | `c62c2431fe6ef9b5000607827159127578af8276ea653d71a5f660544a7db2cf` | - | `src/views/project/declaration/finalCommentManagement.vue#L382` |
| `project__finalCommentManagement__c007__declarationtransNode` | 确 定 | `GET /admin/declaration/finalVote/finishFinalComment` | `fc8ec939dfef5be14269af7e98c81b9d053c37c230bc05eaf4bff3624a93d4bc` | - | `src/views/project/declaration/finalCommentManagement.vue#L544` |
| `project__finalCommentManagement__c008__userGroupList` | requestGroup | `GET /admin/process/userGroupList` | `fc66434441a32012c0f2146e00026c411e919f8d74f9172dda879394ab281479` | - | `src/views/project/declaration/finalCommentManagement.vue#L675-L679` |
| `project__finalCommentManagement__c009__finalCommentVoteLaunch` | vote-launch-dialog | `POST /admin/declaration/finalVote/launch` | `f0d42f90cdb2c447b2d91a1fa740553c0c2addbbc675c0a0836f30fa9b90aef3` | - | `src/views/project/declaration/finalCommentManagement.vue#L742` |
| `project__finalCommentManagement__c010__finalCommentBatchProcess` | 流程淘汰 | `POST /admin/declaration/finalComment/batchProcess` | `123c06a432e7a616932d15cdef701cbde51c38384596ddab86b374a4bb58b7b7` | if (!recordIds.length) return this.$message.warning('请先选择申报记录！'); ; if (this.eliminateLoading) return; | `src/views/project/declaration/finalCommentManagement.vue#L794-L800` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__finalCommentManagement__c001__projectElectionPreview` | `data.candidateCount` | `candidateCount` | 是 | - | `src/common/mixins/voteLaunchMixin.js#L22` |
| `project__finalCommentManagement__c001__projectElectionPreview` | `data.voterCount` | `voterCount` | 是 | - | `src/common/mixins/voteLaunchMixin.js#L23` |
| `project__finalCommentManagement__c003__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/finalCommentManagement.vue#L345` |
| `project__finalCommentManagement__c003__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/finalCommentManagement.vue#L348` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__declaration__setResultDialog`（`src/components/declaration/setResultDialog.vue`，确定性：`confirmed`）
  - `comp__components__vote__VoteLaunchDialog`（`src/components/vote/VoteLaunchDialog.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `project__commentHistory`（参数：id, nodeId，`src/views/project/declaration/finalCommentManagement.vue#L579-L585`）
  - `push` → `project__finalCommentVote`（参数：id, nodeId，`src/views/project/declaration/finalCommentManagement.vue#L589-L595`）
  - `push` → `project__recordDetail`（参数：id, hasVerify，`src/views/project/declaration/finalCommentManagement.vue#L620-L623`）
  - `push` → `project__declarationRecordAudit`（参数：id，`src/views/project/declaration/finalCommentManagement.vue#L634-L639`）
  - `go` → `-1`（参数：无，`src/views/project/declaration/finalCommentManagement.vue#L815`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj（会议纪要 COS 上传）`：「结束评审」弹窗的 el-upload 以 :http-request="uploadMeetingFile" 调 cosUploadFileObj({filePath: file, typeName: 'declaration', type: 'meeting'})，成功后把返回地址写入 endReviewForm.fileUrl 并记录 meetingFileName。（`src/views/project/declaration/finalCommentManagement.vue#L502-L517`, `src/views/project/declaration/finalCommentManagement.vue#L135-L142`）
- **[route_navigation]** `project__commentHistory（/project/commentHistory）`：「更多功能 -> 评审历史」经 goToCommentHistory push 到评审历史页，携带 id 与 nodeId。（`src/views/project/declaration/finalCommentManagement.vue#L578-L586`）
- **[route_navigation]** `project__finalCommentVote（/project/finalCommentVote）`：「更多功能 -> 投票评选」与「发起投票」成功（等额与差额两条链）后都经 goVoteSelection push 到投票评选页，携带 id 与 nodeId。（`src/views/project/declaration/finalCommentManagement.vue#L588-L596`, `src/views/project/declaration/finalCommentManagement.vue#L716-L717`, `src/views/project/declaration/finalCommentManagement.vue#L745-L747`）
- **[route_navigation]** `project__recordDetail（/project/recordDetail）`：行内「详情」经 recordDetail(row, hasVerify = false) push 到申报详情页，携带 id 与 hasVerify。（`src/views/project/declaration/finalCommentManagement.vue#L617-L624`）
- **[route_navigation]** `project__declarationRecordAudit（/project/declarationRecordAudit）`：row.processId 为空时行内「操作记录」改为 goDeclarationRecordAudit(row) push 到申报审核记录页。（`src/views/project/declaration/finalCommentManagement.vue#L632-L640`）
- **[route_navigation]** `浏览器历史回退（$router.go(-1)）`：顶部「返 回」触发页面覆写的 returnBack()，直接 this.$router.go(-1) 回退上一页。（`src/views/project/declaration/finalCommentManagement.vue#L15`, `src/views/project/declaration/finalCommentManagement.vue#L813-L816`）
- **[vuex_write]** `Vuex:pageCommonState[$route.fullPath]`：pageStateMixin 在 created 读取、beforeDestroy 通过 commit('PAGE_COMMON_STATE', [fullPath, {...old, ...pageStateObj}]) 回存 needSetDataKeyMixin 列出的 page/size/keyword/sortType/moreSearchParams/searchFields/projectTypeId/resultTypeId。（`src/common/pageStateMixin.js#L13-L18`, `src/common/pageStateMixin.js#L22-L39`, `src/views/project/declaration/finalCommentManagement.vue#L315`）
- **[shared_component_open]** `comp__components__vote__VoteLaunchDialog`：vote-launch-dialog 常驻挂载（模板无 v-if），launchVisible 只经 :visible.sync 控制显隐；承载投票名称/投票方式/投票人/截止时间/赞成数区间的表单与校验，通过 @submit 回传规范化 form、@closed 清空临时字段。（`src/views/project/declaration/finalCommentManagement.vue#L170-L177`）
- **[shared_component_open]** `comp__components__declaration__setResultDialog`：set-result-dialog 常驻挂载（模板无 v-if），setResultVis 只经 :visible.sync 控制显隐；接收 declarationId/selectedRecords/nodeId，保存成功后 emit refresh 让本页刷新列表。（`src/views/project/declaration/finalCommentManagement.vue#L160-L167`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：行内「操作记录」调用 ref 方法 showProcessLog(processId) 打开操作记录弹窗，组件内部 process-log 负责加载日志，并含 /admin/process/exportProcessLog2Doc 下载。（`src/views/project/declaration/finalCommentManagement.vue#L157`, `src/views/project/declaration/finalCommentManagement.vue#L626-L630`）

- **边界/异常**：路由 query 缺少 id 或 nodeId → created 中 if (id && nodeId) 不成立，首屏不请求详情/类型/列表，页面标题为空、筛选器不渲染、表格与分页保持空数据。（`src/views/project/declaration/finalCommentManagement.vue#L316-L322`）
- **边界/异常**：带 historyId 进入（查看历史评审结果） → 「结束评审」「发起投票」「更多功能」以及批次按钮区（修改评审结果/流程淘汰）全部隐藏，页面展示 historyEventName 且列表改走 /admin/declaration/getHistoryRelationList，同时 created 跳过 loadUserGroups。（`src/views/project/declaration/finalCommentManagement.vue#L13-L15`, `src/views/project/declaration/finalCommentManagement.vue#L21`, `src/views/project/declaration/finalCommentManagement.vue#L53-L63`, `src/views/project/declaration/finalCommentManagement.vue#L70-L76`, `src/views/project/declaration/finalCommentManagement.vue#L327-L329`, `src/views/project/declaration/finalCommentManagement.vue#L413-L418`）
- **边界/异常**：列表请求返回空（withLatestOnlyDecorator 丢弃过期响应） → 命中 if (!res) 分支：tableLoading = false 后直接 return，list/total 保持上一次结果，不弹错误提示。（`src/views/project/declaration/finalCommentManagement.vue#L420-L423`, `src/views/project/declaration/finalCommentManagement.vue#L208-L209`）
- **边界/异常**：/admin/declaration/detail 返回 errno !== 0 → getDetail 内 this.$message.warning(res.errmsg) 后 return，declaration.title 与 nodeInfo 不更新，但 created 中后续 getProjectTypes / getResultTypes / getList 仍继续执行。（`src/views/project/declaration/finalCommentManagement.vue#L336-L337`）
- **边界/异常**：结束评审弹窗未填写评审事件名称 → endReviewForm.validate 回调收到 valid === false 直接 return，不弹二次确认、不发 /admin/declaration/finalVote/finishFinalComment。（`src/views/project/declaration/finalCommentManagement.vue#L266-L270`, `src/views/project/declaration/finalCommentManagement.vue#L521-L522`）
- **边界/异常**：结束评审的二次确认被取消或接口抛异常 → catch 中 error === 'cancel' 静默返回；其他异常才 console.error('结束评审失败:', error) 与 warning('结束评审失败')，finally 始终把 endReviewLoading 复位。（`src/views/project/declaration/finalCommentManagement.vue#L554-L561`）
- **边界/异常**：差额选举的选票分类总名额 >= 待评对象数 → voteLaunchMixin 中 warning('选票分类总名额必须小于待评对象数') 并 return false，既不弹二次确认也不调用 /admin/declaration/projectElection/launch。（`src/common/mixins/voteLaunchMixin.js#L22-L30`）
- **边界/异常**：流程淘汰未勾选记录 / 确认框取消 / 重复点击 → 未勾选时 warning('请先选择申报记录！') 返回；确认框取消时 catch 直接 return；eliminateLoading 为 true 时直接 return 防重入，不产生重复淘汰请求。（`src/views/project/declaration/finalCommentManagement.vue#L780-L792`）
- **边界/异常**：会议纪要上传失败 → cosUploadFileObj 抛错时 catch 内 console.error('上传失败:', err) 与 warning('上传失败')，endReviewForm.fileUrl 保持原值（未上传成功则为空），结束评审仍可无附件提交（fileUrl 传 undefined）。（`src/views/project/declaration/finalCommentManagement.vue#L513-L516`, `src/views/project/declaration/finalCommentManagement.vue#L538`）
- **边界/异常**：方法 exportSelectedRecords 无入口 → 模板中对应的「导出」span 在第 74 行已被注释，该方法未绑定任何模板事件、属于不可达死代码；即便被调用也只会执行 this.$message.info('导出功能待实现') 并携带 TODO 注释，不发起任何导出请求。（`src/views/project/declaration/finalCommentManagement.vue#L74`, `src/views/project/declaration/finalCommentManagement.vue#L611-L615`）
- **边界/异常**：列表接口 /admin/declaration/recordList 或 /admin/declaration/getHistoryRelationList 返回 errno !== 0，或请求层 reject；以及路由缺少 id 或 nodeId → getList 的 errno !== 0 分支只 this.$message.warning(res.errmsg) 后 return，tableLoading 留在 true（表格持续 loading），要等下一次成功 getList 才复位；请求层 reject 时没有 catch/finally，同样停在 loading，且该 rejection 未被页面消费（axios 响应拦截器已先提示网络错误，401/556 走登录过期清理）。路由缺少 id 或 nodeId 时 created 完全不调用 getList，tableLoading 初始值 true 也会一直保持。（`src/views/project/declaration/finalCommentManagement.vue#L409-L430`, `src/views/project/declaration/finalCommentManagement.vue#L322-L330`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：首屏 /admin/declaration/detail 或 /admin/declaration/process/getNodesByTemplateId 在网络/HTTP 层失败（Promise reject，而非返回 errno !== 0） → created 中 await this.getDetail() 抛错中断，其后的 getProjectTypes、getResultTypes、getList 与 loadUserGroups 全部不执行，页面无标题、无当前节点、无列表；axios 已先弹出网络错误提示，该 rejection 页面无人 catch。（`src/views/project/declaration/finalCommentManagement.vue#L322-L326`, `src/views/project/declaration/finalCommentManagement.vue#L335-L356`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：流程淘汰接口 /admin/declaration/finalComment/batchProcess 请求层 reject → batchEliminate 只写了 try/finally（复位 eliminateLoading），没有 catch：淘汰请求失败时成功提示、清空勾选与 getList 刷新都不执行，rejection 未被页面消费。（`src/views/project/declaration/finalCommentManagement.vue#L791-L810`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：vote-launch-dialog 的表单字段与校验、set-result-dialog 的批量设置结果提交（内部含 /admin/declaration/resultType/list 接口）以及 process-log-vis 内 process-log 子组件的日志加载均封装在共享组件内部，本页只以 props / 事件对接，未在本页切片中展开其请求细节。（`src/views/project/declaration/finalCommentManagement.vue#L157`, `src/views/project/declaration/finalCommentManagement.vue#L160-L177`）
- **[other]**（`refId=None`）：列表两条接口 getDeclarationRecordList（/admin/declaration/recordList）与 getHistoryRelationList（/admin/declaration/getHistoryRelationList）经 withLatestOnlyDecorator 包装只保留最新响应，且未出现在本页 apiCalls 契约中；其分页/更多搜索参数由 moreSearchParams 运行时决定，服务端过滤与排序行为依赖后端实现。（`src/views/project/declaration/finalCommentManagement.vue#L208-L209`, `src/views/project/declaration/finalCommentManagement.vue#L390-L430`, `src/views/project/declaration/finalCommentManagement.vue#L443-L452`）
