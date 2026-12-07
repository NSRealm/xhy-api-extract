# `/project/finalCommentVoteResult` — 项目评审 > 表决结果

- **`pageId`**：`project__finalCommentVoteResult` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/project/declaration/finalCommentVoteResult.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3540-L3548`

## 一、页面概览

「项目评审 -> 表决结果」页（/project/finalCommentVoteResult）承接表决历史页的「查看结果」跳转，按 query.voteType 分流展示等额表决结果（POST /admin/declaration/finalVote/page）或差额选举结果（GET /admin/declaration/projectElection/resultPage），并动态渲染每位专家一列的表决明细。页面提供批量「修改评审结果」（打开共享弹窗 set-result-dialog）、行内「修改评审结果」弹窗（GET /admin/declaration/resultType/list 后提交 setDeclareResult 或 updateRoundResult）、「投票人管理/投票名单」（打开共享弹窗 vote-roster-dialog）、「导出表决结果」（POST /admin/declaration/finalVote/export 后 window.open 打开下载地址），以及行内「表决统计」/「答卷」跳转 activitySet__resolveRes、activitySet__resolveResList。菜单显隐由后端 res.path 动态重算，不影响已登录用户 URL 直达；本页 9 条后端接口（10 个调用点）均受 Token 鉴权。

## 二、四层权限与入口约束

- **访问入口**：由「项目评审 -> 表决历史」页（/project/finalCommentVote）的行内「查看结果」按钮跳转进入，携带 id / nodeId / voteType / voteGroupId / nodeVoteId / electionId / groupName / scene 等 query；已登录用户也可直接以 URL 访问 /project/finalCommentVoteResult。
- **URL 参数**：id=申报（项目）ID，写入 this.declarationId，作为 /admin/declaration/detail 与各分页、导出、结果类型接口的 declareId 参数；nodeId=评审流程节点 ID，用于定位 this.nodeInfo，并作为分页/结果类型/名单摘要接口的 nodeId 参数；voteType=表决类型，缺省 'EQUAL'；值为 'DIFFERENCE' 时 isDifferenceVote 为 true，走差额选举接口与差额列渲染；voteGroupId=等额表决批次 ID；voteType 非 DIFFERENCE 时 rosterVoteId 取该值；nodeVoteId=节点表决 ID，仅接收记录（本页未再透传给接口）；electionId=差额选举 ID；voteType 为 'DIFFERENCE' 时作为 projectElectionPage 的 electionId 参数与 rosterVoteId；groupName=表决名称，缺省 ''，用于顶部标题追加与投票名单弹窗标题；scene=业务场景，缺省 'FINAL_COMMENT'；scene === 'EXPERT_SIGN' 时 isExpertSignScene 为 true，节点类型传 'expertSign'、名单场景传 'EXPERT_SIGN'，且批量弹窗启用 saveRoundResult 作为保存回调

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/finalCommentVoteResult`） · 静态隐藏：`True`
- 路由表为该路由声明了静态隐藏标记（meta.hidden: true，staticHidden），但未配置 meta.adminPerm，也不在 permission.js 硬编码隐藏覆盖名单内（hardcodedHiddenOverrides 为空）
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /project/finalCommentVoteResult 时左侧菜单显示，未下发时隐藏；该计算只影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为 true 且 isWhiteList 为 false，不在 whiteList 白名单内，登录态缺失时 beforeEach 会重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 判定，不依据后端菜单路径决定是否放行直达；本路由 adminPermGuardLevel 为 null、physicalRoutePruningGates 为空，因此菜单未下发时仍可凭 URL 直达本页

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部名单按钮 v-if="rosterVoteId"（rosterVoteId = isDifferenceVote ? this.electionId : this.voteGroupId；created 已用同一表达式校验非空，故该条件实际恒成立、按钮始终渲染），文案为 {{ rosterButtonText }}，当 rosterBadge > 0 时追加徽标数字
- 「导出表决结果」仅 v-if="!isDifferenceVote" 时渲染，且 :disabled="exportLoading"（导出请求期间禁用）
- 批量「修改评审结果」按钮仅在 v-if="multipleSelection.length" 成立（表格已勾选至少一行）时出现
- 行内「表决统计」与「答卷」均 v-if="!isDifferenceVote" 且 :disabled="!row.voteId"；行内「修改评审结果」无条件渲染
- 差额选举（isDifferenceVote 为真）时表格改为展示「申报编号」「总票数」「流程状态」列，等额表决时展示「赞成」「反对」「弃权」「投票结果」列；专家列按 voters 数组逐条 v-for 生成，模板用 v-if="!isDifferenceVote" / v-else 二选一（差额列文案取 differenceVoterName、单元格取 differenceVoterOptionName）。此外差额模式还按 differenceOptions（election.options 按 sortOrder 升序）逐项渲染一列，单元格取 optionVoteCount = Number(row.optionCounts[option.id]) || 0；该 v-for 位于上述 v-if/v-else 块之外，等额模式下因 election 为 null 而不出列
- 单元格占位：表决明细 voterStatusOf 返回空串、declareResultAfterEdit 为空、voteStatusShow 返回空串时均渲染灰色 '—'
- 「修改评审结果」弹窗内「新评审结果」为 required 且下拉数据来自 editResultTypeList（openEditResult 拉取）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 9 条 xhy-declare-service 后端接口契约（/admin/declaration/detail、/admin/declaration/process/getNodesByTemplateId、/admin/declaration/projectElection/resultPage、/admin/declaration/finalVote/page、/admin/declaration/voteRoster/info、/admin/declaration/finalVote/export、/admin/declaration/resultType/list、/admin/declaration/expert/expertReview/updateRoundResult、/admin/declaration/setDeclareResult）；合计 10 个调用点（/admin/declaration/expert/expertReview/updateRoundResult 由 submitEditResult 与 saveRoundResult 各发起一次），均受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 并计算 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 解构 id / nodeId / voteType / voteGroupId / nodeVoteId / electionId / groupName / scene 并赋值：declarationId、nodeId、voteType（voteType || 'EQUAL'）、voteGroupId、nodeVoteId、electionId、groupName（groupName || ''）、scene（scene || 'FINAL_COMMENT'）；随后计算 voteBizId = this.isDifferenceVote ? this.electionId : this.voteGroupId。；结果：若 !this.declarationId || !this.nodeId || !voteBizId 成立，则 $message.warning('缺少路由参数') 并 return，getDetail 与 getList 均不发起；否则继续按源码顺序初始化。 （证据：`src/views/project/declaration/finalCommentVoteResult.vue#L246-L263`）
2. **[created]** 条件：仅在 id / nodeId / voteBizId 校验通过后，作为 created 中唯一被 await 的首屏请求 → getDetail() 调用 getDeclarationDetail({ id: this.declarationId }) 请求 GET /admin/declaration/detail；res.errno !== 0 时直接 return，否则把 res.data || {} 逐键 $set 合入 this.declaration。（覆盖 `callId`: project__finalCommentVoteResult__c001__getDeclarationDetail）；结果：得到申报项目基础信息用于顶部标题，并据 res.processTemplateId 真假决定是否继续拉取流程节点。 （证据：`src/views/project/declaration/finalCommentVoteResult.vue#L266-L270`, `src/views/project/declaration/finalCommentVoteResult.vue#L267`）
3. **[created]** 条件：仅在 res.errno === 0 且 res.processTemplateId 为真时（getDetail 内第二个 await，与上一步串行依赖） → 调用 getDeclarationNodesByTemplateId({ shId: this.$getShId(), templateId: res.processTemplateId, nodeType: this.scene === 'EXPERT_SIGN' ? 'expertSign' : 'finalComment' }) 请求 GET /admin/declaration/process/getNodesByTemplateId。（覆盖 `callId`: project__finalCommentVoteResult__c002__getDeclarationNodesByTemplateId）；结果：nodesRes.errno === 0 && Array.isArray(nodesRes.data) 时用 String(n.id) === String(this.nodeId) 定位当前节点写入 this.nodeInfo，顶部标题追加 `· {{ nodeInfo.name }}`；否则 nodeInfo 保持 null。 （证据：`src/views/project/declaration/finalCommentVoteResult.vue#L271-L281`, `src/views/project/declaration/finalCommentVoteResult.vue#L277`）
4. **[created]** 条件：created 中在 await this.getDetail() 之后以 this.getList() 非 await 方式发起，且仅在 isDifferenceVote 为真（voteType === 'DIFFERENCE'）时进入本分支 → getList() 先置 tableLoading = true，再 await projectElectionPage({ shId: this.$getShId(), declareId: this.declarationId, nodeId: this.nodeId, electionId: this.electionId, page: this.page, size: this.size }) 请求 GET /admin/declaration/projectElection/resultPage。（覆盖 `callId`: project__finalCommentVoteResult__c003__projectElectionPage）；结果：errno !== 0 时 $message.warning(res.errmsg || '加载失败') 并 return（不覆盖列表、不再请求名单摘要）；成功时把 d.list 映射为 declareResult = item.resultTypeName || ''、declareResultAfterEdit = item.resultTypeNameAfterEdit || ''，写入 total / submittedCount / totalVoterCount / election / voters，然后 await this.loadRosterSummary() 并 return。 （证据：`src/views/project/declaration/finalCommentVoteResult.vue#L284-L313`, `src/views/project/declaration/finalCommentVoteResult.vue#L288-L295`）
5. **[created]** 条件：与上一步同一次 getList 调用内互斥分支：仅在 isDifferenceVote 为假（voteType 为缺省 'EQUAL' 或其它非 'DIFFERENCE' 值）时执行 → getList() 原置 tableLoading = true 后，await finalCommentVotePage({ shId: this.$getShId(), declareId: this.declarationId, nodeId: this.nodeId, voteGroupId: this.voteGroupId, page: this.page, size: this.size }) 以 JSON 方式 POST /admin/declaration/finalVote/page。（覆盖 `callId`: project__finalCommentVoteResult__c004__finalCommentVotePage）；结果：errno !== 0 时 $message.warning(res.errmsg || '加载失败') 并 return（finally 复位 tableLoading）；成功时写入 this.list = d.list || []、this.total、this.voters = d.voters || []（bug 7959 动态专家列数据），然后 await this.loadRosterSummary()。 （证据：`src/views/project/declaration/finalCommentVoteResult.vue#L315-L334`, `src/views/project/declaration/finalCommentVoteResult.vue#L315-L322`）
6. **[created]** 条件：作为 getDetail 之后 getList 的收尾 await 调用，且仅在 rosterVoteId 非空（isDifferenceVote ? electionId : voteGroupId）时真正发包 → loadRosterSummary() 调用 voteRosterInfo({ shId: this.$getShId(), declareId: this.declarationId, nodeId: this.nodeId, voteType: this.voteType, voteId: this.rosterVoteId }) 请求 GET /admin/declaration/voteRoster/info；rosterVoteId 为空时提前 return 并置 rosterSummary = null（created 已保证 rosterVoteId 非空，该提前返回实为不可达的防御分支）。（覆盖 `callId`: project__finalCommentVoteResult__c005__voteRosterInfo）；结果：res.errno === 0 时 rosterSummary = res.data || null，否则与 catch 分支一样置 null；随后 rosterBadge 在 !rosterSummary || rosterSummary.canAdjust === false 时为 0、否则取 Number(notVotedCount) || 0，rosterButtonText 在 canAdjust === false 时显示「投票名单」、否则显示「投票人管理」。 （证据：`src/views/project/declaration/finalCommentVoteResult.vue#L344-L361`, `src/views/project/declaration/finalCommentVoteResult.vue#L221-L227`）

## 四、用户核心交互流

### 勾选待评对象行以启用批量修改（`flow_select_rows`）
- **触发入口**：`表格行复选框` / `@selection-change="handleSelectionChange"`（`src/views/project/declaration/finalCommentVoteResult.vue#L25-L26`）
- **前置条件**：列表已加载出至少一条记录（getList 成功写入 this.list）
  1. 条件：无条件 → el-table 触发 selection-change，handleSelectionChange(selection) 把选中行数组写入 this.multipleSelection。 → 结果：v-if="multipleSelection.length" 成立后顶部出现批量「修改评审结果」按钮；勾选内容同时决定后续 dialogRecords 与 saveRoundResult 使用的 roundId 集合。 （`src/views/project/declaration/finalCommentVoteResult.vue#L22-L26`, `src/views/project/declaration/finalCommentVoteResult.vue#L518-L520`）

### 批量修改评审结果（勾选后设置结果）（`flow_set_result_batch`）
- **触发入口**：`修改评审结果` / `@click="clickSetResultBtn"`（`src/views/project/declaration/finalCommentVoteResult.vue#L22-L24`）
- **前置条件**：已勾选至少一行（multipleSelection.length > 0，按钮本身由该条件控制渲染）；set-result-dialog 组件内还需选择「评审结果」并保有选中记录，否则在子组件内被拦截
  1. 条件：无条件（handler 内仍有 if (!this.multipleSelection.length) return this.$message.warning('请先选择申报记录') 的防御分支） → clickSetResultBtn() 把 multipleSelection 映射为 dialogRecords（逐条展开并补 id: item.recordId，因 FinalCommentVoteRowVo 的 ID 字段是 recordId 而组件读 id），再把 setResultVis 置 true 打开共享弹窗 set-result-dialog，并把 declarationId / nodeId / save-handler（isExpertSignScene ? saveRoundResult : null）传入。 → 结果：批量「修改评审结果」弹窗打开，待选评审结果列表由组件内部自行加载；handler 中提示「请先选择申报记录」时弹窗不打开。 （`src/views/project/declaration/finalCommentVoteResult.vue#L132-L140`, `src/views/project/declaration/finalCommentVoteResult.vue#L522-L532`）
  2. 条件：仅在 isExpertSignScene 为真（scene === 'EXPERT_SIGN'，此时 :save-handler 被绑定为 saveRoundResult）且在弹窗内确认提交时 → 组件 confirmSet 组装 { shId, recordIds, typeId, resultLabel, nodeId（nodeId 非空时） } 后调用 saveFn（即本页 saveRoundResult(params)）；saveRoundResult 用 (this.multipleSelection || []).map(item => item.roundId).filter(Boolean) 收集 roundIds，为空则直接返回 { errno: -1, errmsg: '未找到对应轮次数据' } 不发请求，非空则调用 setExpertSignRoundResult({ shId: params.shId, roundIds: roundIds.join(','), resultTypeId: params.typeId }) 以表单方式 POST /admin/declaration/expert/expertReview/updateRoundResult。（`callId`: project__finalCommentVoteResult__c010__setExpertSignRoundResult） → 结果：返回的 res.errno !== 0 时组件提示 res.errmsg 且弹窗保持；errno === 0 时组件提示「设置成功」、关闭弹窗并 $emit('refresh')。非 EXPERT_SIGN 场景 save-handler 为 null，组件回退到其内部 setDeclareResult，不产生本页 callId。 （`src/views/project/declaration/finalCommentVoteResult.vue#L534-L542`, `src/components/declaration/setResultDialog.vue#L137-L143`）
  3. 条件：仅在子组件保存成功并发出 refresh 事件时 → handleSetResultSuccess() 把 setResultVis 置 false 关闭弹窗，并调用 this.getList() 重新请求当前 voteType 对应的分页接口与 /admin/declaration/voteRoster/info。 → 结果：按当前 voteType 重新请求分页接口并再次拉取名单摘要，表格刷新出最新的评审结果与人数统计，名单徽标按新的 rosterSummary 重算。 （`src/views/project/declaration/finalCommentVoteResult.vue#L138`, `src/views/project/declaration/finalCommentVoteResult.vue#L544-L547`）

### 行内修改某一行的评审结果（`flow_edit_result_row`）
- **触发入口**：`修改评审结果` / `@click="openEditResult(row)"`（`src/views/project/declaration/finalCommentVoteResult.vue#L95`）
- **前置条件**：列表已渲染出该行（row 非空）；提交前必须在弹窗下拉中选择新评审结果，否则被 if (!this.editResultTypeId) return this.$message.warning('请选择评审结果') 拦截
  1. 条件：无条件 → openEditResult(row) 先置 editResultRow = row、清空 editResultTypeId 与 editResultTypeList、打开 editResultVisible，随后 await resultTypes({ shId: this.$getShId(), declareId: this.declarationId, nodeId: this.nodeId }) 请求 GET /admin/declaration/resultType/list 填充 editResultTypeList。（`callId`: project__finalCommentVoteResult__c007__resultTypes） → 结果：「修改评审结果」弹窗展示待评对象、当前结果（declareResultAfterEdit || declareResult）与可选的新评审结果下拉；接口异常时 console.error('加载评审结果类型失败:', e)，下拉为空但弹窗仍打开。 （`src/views/project/declaration/finalCommentVoteResult.vue#L467-L482`, `src/views/project/declaration/finalCommentVoteResult.vue#L473-L477`）
  2. 条件：点击弹窗「确 定」且 isExpertSignScene 为真（scene === 'EXPERT_SIGN'） → submitEditResult() 通过前置校验后置 editResultLoading = true，先 await setExpertSignRoundResult({ shId: this.$getShId(), roundIds: String(this.editResultRow.roundId), resultTypeId: this.editResultTypeId }) 以表单方式 POST /admin/declaration/expert/expertReview/updateRoundResult。（`callId`: project__finalCommentVoteResult__c008__setExpertSignRoundResult） → 结果：res.errno !== 0 时 $message.warning(res.errmsg || '修改失败') 并保留弹窗；errno === 0 时 $message.success('修改成功')、置 editResultVisible = false 并 await this.getList() 刷新列表，最后 finally 复位 editResultLoading。 （`src/views/project/declaration/finalCommentVoteResult.vue#L484-L500`, `src/views/project/declaration/finalCommentVoteResult.vue#L490-L494`）
  3. 条件：点击弹窗「确 定」且 isExpertSignScene 为假（默认 FINAL_COMMENT 场景） → submitEditResult() 在 else 路径先用 editResultTypeList.find(item => item.id === this.editResultTypeId) 取选中项名称，再 await setDeclareResult({ shId: this.$getShId(), recordIds: String(this.editResultRow.recordId), typeId: this.editResultTypeId, resultLabel: selectedResult ? selectedResult.name : '', nodeId: this.nodeId }) 以表单方式 POST /admin/declaration/setDeclareResult。（`callId`: project__finalCommentVoteResult__c009__setDeclareResult） → 结果：res.errno !== 0 时 $message.warning(res.errmsg || '修改失败') 并保留弹窗；errno === 0 时 $message.success('修改成功')、关闭弹窗并 await this.getList() 刷新。 （`src/views/project/declaration/finalCommentVoteResult.vue#L501-L515`, `src/views/project/declaration/finalCommentVoteResult.vue#L502-L508`）

### 取消修改评审结果弹窗（`flow_cancel_edit_result`）
- **触发入口**：`取 消` / `@click="editResultVisible = false"`（`src/views/project/declaration/finalCommentVoteResult.vue#L127`）
- **前置条件**：「修改评审结果」弹窗已打开（editResultVisible 为 true）
  1. 条件：无条件 → 点击「取 消」直接把 editResultVisible 置 false 关闭弹窗；弹窗 @closed 回调执行 editResultRow = null; editResultTypeId = ''，清空本次编辑上下文。 → 结果：弹窗关闭且未提交任何修改，列表数据不变；再次打开时会重新请求 resultType/list。 （`src/views/project/declaration/finalCommentVoteResult.vue#L111-L130`）

### 打开投票人管理弹窗（投票人名单/表决状态核对与调整）（`flow_view_roster`）
- **触发入口**：`{{ rosterButtonText }}（投票人管理 / 投票名单）` / `@click="openVoteRoster"`（`src/views/project/declaration/finalCommentVoteResult.vue#L13-L15`）
- **前置条件**：v-if="rosterVoteId"：模板条件，但 created 已用同一表达式（voteBizId）校验非空后才发起初始化，故按钮实际始终渲染（rosterVoteId 等额取 voteGroupId、差额取 electionId）；handler 内仍有 if (!this.rosterVoteId) return this.$message.warning('当前没有可管理的投票') 的防御分支
  1. 条件：无条件 → openVoteRoster() 把 voteRosterVisible 置 true，打开共享弹窗 vote-roster-dialog，并传入 :sh-id="$getShId()"、:declare-id="declarationId"、:node-id="nodeId"、:vote-type="voteType"、:scene="isExpertSignScene ? 'EXPERT_SIGN' : 'FINAL_COMMENT'"、:vote-id="rosterVoteId"、:vote-title="voteRosterTitle"。 → 结果：投票人管理弹窗打开，弹窗内部使用 voteRosterInfo / voteRosterAdjust / noticeSingle / taskNoticeAll 共 4 个接口（6 个调用点）加载并调整投票名单；标题在差额时取 election.title || groupName，等额时取 groupName。 （`src/views/project/declaration/finalCommentVoteResult.vue#L142-L151`, `src/views/project/declaration/finalCommentVoteResult.vue#L337-L342`）
  2. 条件：仅在弹窗内部完成名单调整并发出 refresh 事件时 → handleRosterRefresh() 调用 this.getList()，按当前 voteType 重新请求分页接口并再次 await loadRosterSummary() 拉取 /admin/declaration/voteRoster/info。 → 结果：列表与名单徽标（rosterBadge 取 notVotedCount）刷新为调整后的最新数据。 （`src/views/project/declaration/finalCommentVoteResult.vue#L151`, `src/views/project/declaration/finalCommentVoteResult.vue#L363-L365`）

### 导出表决结果（`flow_export`）
- **触发入口**：`导出表决结果` / `@click="handleExport"`（`src/views/project/declaration/finalCommentVoteResult.vue#L16-L18`）
- **前置条件**：v-if="!isDifferenceVote"：仅等额表决结果页展示该按钮，差额选举页不展示；:disabled="exportLoading"：导出请求进行中按钮禁用
  1. 条件：无条件（按钮可点击时） → handleExport() 先置 exportLoading = true，再 await finalCommentVoteExport({ shId: this.$getShId(), declareId: this.declarationId, nodeId: this.nodeId, voteGroupId: this.voteGroupId }) 以 JSON 方式 POST /admin/declaration/finalVote/export（只传顶层字段，不传 page/size，后端内部强制全量分页）。（`callId`: project__finalCommentVoteResult__c006__finalCommentVoteExport） → 结果：取 const url = res?.data ?? res：不是非空字符串时 $message.warning('导出失败') 并 return（不开新窗口）；是字符串时 window.open(url, '_blank') 在新标签页打开后端返回的导出文件地址；异常时 console.error(e) + $message.error('导出失败')；finally 复位 exportLoading。 （`src/views/project/declaration/finalCommentVoteResult.vue#L394-L414`, `src/views/project/declaration/finalCommentVoteResult.vue#L399-L407`）

### 查看某行表决统计（`flow_go_resolve_res`）
- **触发入口**：`表决统计` / `@click="goResolveRes(row)"`（`src/views/project/declaration/finalCommentVoteResult.vue#L93`）
- **前置条件**：v-if="!isDifferenceVote"：仅等额表决结果页出现该按钮；:disabled="!row.voteId"：该行无 voteId 时按钮禁用；handler 内亦有 if (!row.voteId) return 兜底
  1. 条件：仅在 row.voteId 非空时 → goResolveRes(row) 执行 this.$router.push 到 /activitySet/resolveRes，query 为 { id: row.voteId, title: this.getReviewTargetName(row, ''), status: row.voteStatus, deployStatus: 0, fromFinalCommentVote: 1 }。 → 结果：跳转到活动表决统计页 activitySet__resolveRes，并以 fromFinalCommentVote=1 标记来自项目评审表决结果。 （`src/views/project/declaration/finalCommentVoteResult.vue#L441-L453`）

### 查看某行答卷（`flow_go_resolve_res_list`）
- **触发入口**：`答卷` / `@click="goResolveResList(row)"`（`src/views/project/declaration/finalCommentVoteResult.vue#L94`）
- **前置条件**：v-if="!isDifferenceVote"：仅等额表决结果页出现该按钮；:disabled="!row.voteId"：该行无 voteId 时按钮禁用；handler 内亦有 if (!row.voteId) return 兜底
  1. 条件：仅在 row.voteId 非空时 → goResolveResList(row) 执行 this.$router.push 到 /activitySet/resolveResList，query 为 { id: row.voteId, title: this.getReviewTargetName(row, ''), status: row.voteStatus }。 → 结果：跳转到答卷列表页 activitySet__resolveResList，查看该投票的原始答卷明细。 （`src/views/project/declaration/finalCommentVoteResult.vue#L455-L465`）

### 切换页码或每页条数重新加载列表（`flow_pagination`）
- **触发入口**：`分页器（总数 / 每页条数 / 上一页 / 页码 / 下一页）` / `@size-change="search"；@current-change="getList"`（`src/views/project/declaration/finalCommentVoteResult.vue#L100-L109`）
- **前置条件**：首屏 getList 已成功返回过一次分页数据（total 已写入）
  1. 条件：无条件 → 改变每页条数时 search() 调用 this.getList()；改变页码时 @current-change 直接调用 getList()。两者都按当前 this.page / this.size 重新请求当前 voteType 对应的分页接口（差额走 /admin/declaration/projectElection/resultPage，等额走 /admin/declaration/finalVote/page），并在成功分支末尾再次 await loadRosterSummary()。 → 结果：重复调用已覆盖的 c003 / c004 / c005 三个调用点，列表与名单徽标按新分页刷新；本步骤不引入新的 callId。 （`src/views/project/declaration/finalCommentVoteResult.vue#L100-L109`, `src/views/project/declaration/finalCommentVoteResult.vue#L385-L387`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/project/declaration/finalCommentVoteResult.vue#L5`）
  1. 条件：无条件 → returnBack() 执行 this.$router.go(-1)，回退浏览器历史中的上一页（通常为 /project/finalCommentVote 表决历史页）。 → 结果：路由后退一页，本页不发起任何后端请求。 （`src/views/project/declaration/finalCommentVoteResult.vue#L549-L551`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__finalCommentVoteResult__c001__getDeclarationDetail` | 初始化/加载 | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | - | `src/views/project/declaration/finalCommentVoteResult.vue#L267` |
| `project__finalCommentVoteResult__c002__getDeclarationNodesByTemplateId` | 初始化/加载 | `GET /admin/declaration/process/getNodesByTemplateId` | `0d6bc862c88c54e0ff2d821d9f5c7ffb67f7adec3f161c2264a123cb883e4152` | if (res.errno !== 0) return; ; if (res.processTemplateId) | `src/views/project/declaration/finalCommentVoteResult.vue#L277` |
| `project__finalCommentVoteResult__c003__projectElectionPage` | 初始化/加载 | `GET /admin/declaration/projectElection/resultPage` | `4f55be167601070d8097444d2c005b34867423e0f02cfa915a4912538baeb996` | if (this.isDifferenceVote) | `src/views/project/declaration/finalCommentVoteResult.vue#L288-L295` |
| `project__finalCommentVoteResult__c004__finalCommentVotePage` | 初始化/加载 | `POST /admin/declaration/finalVote/page` | `b58189bc1a8356ec839e4329077cf41ec7257301e9c758958a21365020658d80` | - | `src/views/project/declaration/finalCommentVoteResult.vue#L315-L322` |
| `project__finalCommentVoteResult__c005__voteRosterInfo` | loadRosterSummary | `GET /admin/declaration/voteRoster/info` | `ac7f48e28e4518de0264edb5da32125fb0a4cbf67d18ffea712e15ea28faab6b` | if (!this.rosterVoteId) { this.rosterSummary = null; return; } | `src/views/project/declaration/finalCommentVoteResult.vue#L350-L356` |
| `project__finalCommentVoteResult__c006__finalCommentVoteExport` | 导出表决结果 | `POST /admin/declaration/finalVote/export` | `902347c592e71de82dff551dac9492a5ee8d8410a1b5eef693aa4ad08c01a210` | - | `src/views/project/declaration/finalCommentVoteResult.vue#L399-L404` |
| `project__finalCommentVoteResult__c007__resultTypes` | 修改评审结果 | `GET /admin/declaration/resultType/list` | `c62c2431fe6ef9b5000607827159127578af8276ea653d71a5f660544a7db2cf` | - | `src/views/project/declaration/finalCommentVoteResult.vue#L473-L477` |
| `project__finalCommentVoteResult__c008__setExpertSignRoundResult` | 确 定 | `POST /admin/declaration/expert/expertReview/updateRoundResult` | `721e1f2166931a8a3a9be0323320bd1e63331c0678ce86e6e0927d2df11a32b3` | if (!this.editResultRow) return; ; if (this.isExpertSignScene) | `src/views/project/declaration/finalCommentVoteResult.vue#L490-L494` |
| `project__finalCommentVoteResult__c009__setDeclareResult` | 确 定 | `POST /admin/declaration/setDeclareResult` | `5ff528a8a208916ffe21531f8bbdd1aba030d4de004deba9c4ff3d65153ecd85` | if (!this.editResultTypeId) return this.$message.warning('请选择评审结果'); ; if (!this.editResultRow) return; | `src/views/project/declaration/finalCommentVoteResult.vue#L502-L508` |
| `project__finalCommentVoteResult__c010__setExpertSignRoundResult` | saveRoundResult | `POST /admin/declaration/expert/expertReview/updateRoundResult` | `721e1f2166931a8a3a9be0323320bd1e63331c0678ce86e6e0927d2df11a32b3` | if (!roundIds.length) return { errno: -1, errmsg: '未找到对应轮次数据' }; | `src/views/project/declaration/finalCommentVoteResult.vue#L537-L541` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__finalCommentVoteResult__c001__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L271` |
| `project__finalCommentVoteResult__c001__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L274` |
| `project__finalCommentVoteResult__c003__projectElectionPage` | `data.list` | `list` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L301` |
| `project__finalCommentVoteResult__c003__projectElectionPage` | `data.total` | `total` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L306` |
| `project__finalCommentVoteResult__c003__projectElectionPage` | `data.submittedCount` | `submittedCount` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L307` |
| `project__finalCommentVoteResult__c003__projectElectionPage` | `data.totalVoterCount` | `totalVoterCount` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L308` |
| `project__finalCommentVoteResult__c003__projectElectionPage` | `data.election` | `election` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L309` |
| `project__finalCommentVoteResult__c003__projectElectionPage` | `data.voters` | `voters` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L310` |
| `project__finalCommentVoteResult__c004__finalCommentVotePage` | `data.list` | `list` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L328` |
| `project__finalCommentVoteResult__c004__finalCommentVotePage` | `data.total` | `total` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L329` |
| `project__finalCommentVoteResult__c004__finalCommentVotePage` | `data.voters` | `voters` | 是 | - | `src/views/project/declaration/finalCommentVoteResult.vue#L330` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__declaration__setResultDialog`（`src/components/declaration/setResultDialog.vue`，确定性：`confirmed`）
  - `comp__components__declaration__VoteRosterDialog`（`src/components/declaration/VoteRosterDialog.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `window_open` → `url`（参数：无，`src/views/project/declaration/finalCommentVoteResult.vue#L407`）
  - `push` → `activitySet__resolveRes`（参数：id, title, status, deployStatus, fromFinalCommentVote，`src/views/project/declaration/finalCommentVoteResult.vue#L443-L452`）
  - `push` → `activitySet__resolveResList`（参数：id, title, status，`src/views/project/declaration/finalCommentVoteResult.vue#L457-L464`）
  - `go` → `-1`（参数：无，`src/views/project/declaration/finalCommentVoteResult.vue#L550`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__declaration__setResultDialog`：勾选记录后点击批量「修改评审结果」打开 set-result-dialog，通过 :save-handler 注入本页 saveRoundResult（仅 EXPERT_SIGN 场景）完成批量结果设置，成功后经 @refresh 触发 getList 刷新。（`src/views/project/declaration/finalCommentVoteResult.vue#L132-L140`）
- **[shared_component_open]** `comp__components__declaration__VoteRosterDialog`：顶部「投票人管理 / 投票名单」按钮打开 vote-roster-dialog（内部使用 voteRosterInfo、voteRosterAdjust、noticeSingle、taskNoticeAll 共 4 个接口、6 个调用点，均由组件自身发起、不计入本页 callId），弹窗调整完成后经 @refresh 回调 handleRosterRefresh 重新拉取列表。（`src/views/project/declaration/finalCommentVoteResult.vue#L142-L151`）
- **[file_export]** `/admin/declaration/finalVote/export`：「导出表决结果」以 JSON POST 提交 shId / declareId / nodeId / voteGroupId，后端返回导出文件地址（voteExport 内部强制全量分页，前端不传 page/size）。（`src/views/project/declaration/finalCommentVoteResult.vue#L394-L404`）
- **[external_link]** `window.open(url, '_blank')`：导出接口返回的字符串地址通过 window.open 在新标签页打开下载；返回值不是非空字符串时改弹「导出失败」而不打开窗口。（`src/views/project/declaration/finalCommentVoteResult.vue#L405-L407`）
- **[api_mutation]** `/admin/declaration/setDeclareResult`：行内「修改评审结果」在非 EXPERT_SIGN 场景以表单提交 { shId, recordIds, typeId, resultLabel, nodeId } 修改申报评审结果，成功后 reload 列表。（`src/views/project/declaration/finalCommentVoteResult.vue#L502-L512`）
- **[api_mutation]** `/admin/declaration/expert/expertReview/updateRoundResult`：会审签署（scene === 'EXPERT_SIGN'）场景下，行内弹窗与批量弹窗回调均以 { shId, roundIds, resultTypeId } 更新轮次评审结果。（`src/views/project/declaration/finalCommentVoteResult.vue#L490-L494`, `src/views/project/declaration/finalCommentVoteResult.vue#L537-L541`）
- **[route_navigation]** `activitySet__resolveRes`：行内「表决统计」push 到 /activitySet/resolveRes，携带 id / title / status / deployStatus / fromFinalCommentVote。（`src/views/project/declaration/finalCommentVoteResult.vue#L443-L452`）
- **[route_navigation]** `activitySet__resolveResList`：行内「答卷」push 到 /activitySet/resolveResList，携带 id / title / status。（`src/views/project/declaration/finalCommentVoteResult.vue#L457-L464`）
- **[route_navigation]** `router.go(-1)`：点击「返回」执行 this.$router.go(-1) 回退到上一页。（`src/views/project/declaration/finalCommentVoteResult.vue#L549-L551`）

- **边界/异常**：query 缺少 id 或 nodeId，或按 voteType 计算出的 voteBizId 为空 → $message.warning('缺少路由参数') 并直接 return，getDetail 与 getList 均不发起，页面仅显示空表格与空标题。（`src/views/project/declaration/finalCommentVoteResult.vue#L256-L260`）
- **边界/异常**：/admin/declaration/detail 返回 res.errno !== 0 → getDetail 内立即 return，declaration 保持初始的 { title: '' }，也不请求流程节点；created 仍继续 this.getList() 加载结果表格。（`src/views/project/declaration/finalCommentVoteResult.vue#L267-L270`）
- **边界/异常**：getDetail 或其中第二个 await getDeclarationNodesByTemplateId 在网络/HTTP 层抛错（未走到 errno 分支） → getDetail 与 created 均无 try/catch，created 中 await this.getDetail() 的 rejection 会中断 created，紧随其后的 this.getList() 不再发起、表格保持为空；页面不额外提示（全局 axios 拦截器已先弹错误提示），该 rejection 会经 Vue 全局 errorHandler（src/watchError.js 的 app.config.errorHandler）上报异常日志。（`src/views/project/declaration/finalCommentVoteResult.vue#L261-L262`, `src/views/project/declaration/finalCommentVoteResult.vue#L266-L281`）
- **边界/异常**：/admin/declaration/detail 未返回 processTemplateId（假值） → 跳过 getNodesByTemplateId，nodeInfo 保持 null，顶部标题不追加节点名（v-if="nodeInfo" 不成立）。（`src/views/project/declaration/finalCommentVoteResult.vue#L271-L281`, `src/views/project/declaration/finalCommentVoteResult.vue#L8`）
- **边界/异常**：差额分支 /admin/declaration/projectElection/resultPage 返回 errno !== 0 → $message.warning(res.errmsg || '加载失败') 并 return：既不覆盖 list / total / voters，也不再调用 loadRosterSummary，tableLoading 由 finally 复位。（`src/views/project/declaration/finalCommentVoteResult.vue#L296-L299`, `src/views/project/declaration/finalCommentVoteResult.vue#L332-L334`）
- **边界/异常**：等额分支 /admin/declaration/finalVote/page 返回 errno !== 0 → $message.warning(res.errmsg || '加载失败') 并 return：列表与统计保持上一次数据，不再调用 loadRosterSummary，tableLoading 由 finally 复位。（`src/views/project/declaration/finalCommentVoteResult.vue#L323-L326`, `src/views/project/declaration/finalCommentVoteResult.vue#L332-L334`）
- **边界/异常**：getList 内的 projectElectionPage / finalCommentVotePage 在网络/HTTP 层抛错（未走到 errno 分支） → getList 只有 try/finally、没有 catch：tableLoading 会在 finally 复位，但失败在页面内既无提示也不回滚列表；首屏这次 this.getList() 在 created 中既未 await 也未 return（该 Promise 未被返回给框架），失败时列表保持空、也不会继续 await loadRosterSummary，rejection 处于未处理状态。（`src/views/project/declaration/finalCommentVoteResult.vue#L284-L334`, `src/views/project/declaration/finalCommentVoteResult.vue#L262`）
- **边界/异常**：rosterVoteId 为空（差额时 electionId 为空，或等额时 voteGroupId 为空）——本页实际不可达 → created 用同一表达式 voteBizId 计算并校验非空，为空时已提示「缺少路由参数」并 return、getList 不会发起；因此 loadRosterSummary 的 !rosterVoteId 提前返回、顶部按钮 v-if="rosterVoteId" 的 false 分支与 openVoteRoster 的「当前没有可管理的投票」提示均为不可达的防御性死分支（通过入口校验后 rosterVoteId 恒非空），页面实际总会请求 /admin/declaration/voteRoster/info 并渲染名单按钮。（`src/views/project/declaration/finalCommentVoteResult.vue#L256-L260`, `src/views/project/declaration/finalCommentVoteResult.vue#L344-L348`, `src/views/project/declaration/finalCommentVoteResult.vue#L337-L342`）
- **边界/异常**：/admin/declaration/voteRoster/info 抛错或 errno 非 0 → catch / 三元判断把 rosterSummary 置 null：rosterBadge 变 0、rosterButtonText 回退为「投票人管理」，其余列表数据不受影响。（`src/views/project/declaration/finalCommentVoteResult.vue#L357-L360`, `src/views/project/declaration/finalCommentVoteResult.vue#L221-L227`）
- **边界/异常**：导出接口返回体经 res?.data ?? res 解析后不是非空字符串（如空值或对象） → $message.warning('导出失败') 并 return，不调用 window.open，exportLoading 由 finally 复位。（`src/views/project/declaration/finalCommentVoteResult.vue#L405-L406`）
- **边界/异常**：导出接口请求抛出异常 → console.error(e) 并 $message.error('导出失败')，不打开新窗口，finally 复位 exportLoading。（`src/views/project/declaration/finalCommentVoteResult.vue#L408-L413`）
- **边界/异常**：行内弹窗未选择新评审结果就点「确 定」（!editResultTypeId） → submitEditResult 立即 $message.warning('请选择评审结果') 并 return，不发任何写接口，也不置 editResultLoading（仍为 false）。（`src/views/project/declaration/finalCommentVoteResult.vue#L485-L486`）
- **边界/异常**：批量弹窗确认时 multipleSelection 中不存在 roundId（saveRoundResult 收集到的 roundIds 为空） → saveRoundResult 直接返回 { errno: -1, errmsg: '未找到对应轮次数据' }，不请求 updateRoundResult；子组件据 errno !== 0 提示该 errmsg，弹窗保持打开。（`src/views/project/declaration/finalCommentVoteResult.vue#L534-L542`）
- **边界/异常**：写接口返回 errno !== 0（updateRoundResult 或 setDeclareResult） → $message.warning(res.errmsg || '修改失败') 并保留弹窗（editResultVisible 不置 false、列表不刷新），用户可重试或取消。（`src/views/project/declaration/finalCommentVoteResult.vue#L495`, `src/views/project/declaration/finalCommentVoteResult.vue#L509`）
- **边界/异常**：批量按钮在未勾选时被触发（clickSetResultBtn 防御分支） → $message.warning('请先选择申报记录') 并 return，setResultVis 不置 true，弹窗不打开（正常情况下按钮由 v-if="multipleSelection.length" 隐藏）。（`src/views/project/declaration/finalCommentVoteResult.vue#L522-L525`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：vote-roster-dialog（comp__components__declaration__VoteRosterDialog）内部封装 voteRosterInfo、voteRosterAdjust 与 task.js 的 noticeSingle / taskNoticeAll 共 4 个接口、6 个调用点（noticeSingle 与 voteRosterAdjust 各有 2 处调用）的名单调整与通知逻辑，均由组件自身发起、不计入本页 callId；本页只通过 :visible.sync 与 sh-id/declare-id/node-id/vote-type/scene/vote-id/vote-title 传参及 @refresh 回调接入，其内部交互未在本页切片中展开。（`src/views/project/declaration/finalCommentVoteResult.vue#L142-L151`）
- **[conditional_shared_component]**（`refId=None`）：set-result-dialog（comp__components__declaration__setResultDialog）在 save-handler 为 null（非 EXPERT_SIGN 场景）时回退调用其自身 import 的 setDeclareResult（组件内 `const saveFn = this.saveHandler || setDeclareResult`），该次调用不落在本页 callId 清单内；弹窗内评审结果列表也由组件自行加载。（`src/views/project/declaration/finalCommentVoteResult.vue#L132-L140`, `src/components/declaration/setResultDialog.vue#L137-L143`）
- **[runtime_dependent]**（`refId=None`）：差额列渲染依赖后端运行时结构：election.optionIdByUserAndSubjectId 以 executeUser / subjectId 两级键映射选项 ID，row.optionCounts 以 option.id 取票数，缺键时分别渲染占位符与 0，后端结构变化会直接改变表格内容。（`src/views/project/declaration/finalCommentVoteResult.vue#L367-L383`, `src/views/project/declaration/finalCommentVoteResult.vue#L234-L243`）
