# `/project/expertView` — 项目评审 > 专家评审

- **`pageId`**：`project__expertView` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/project/declaration/expertView.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3482-L3489`

## 一、页面概览

「专家评审」页（/project/expertView）位于「项目评审 -> 专家评审」，本路由没有有效的页内 push 入口：declarationRecord.vue 的 assignExpertDetail(row) 唯一调用按钮已在第 196 行被注释、方法属不可达死代码；实际入边为左侧菜单，以及 recordDetail.vue / recordAudit.vue 以 :recordDetail="true" 内嵌复用同一套轮次与专家评审视图（内嵌时子组件读取宿主 $route.query.id，即申报记录 ID）。左侧菜单显隐由后端 res.path 动态重算，仅影响左侧导航，已登录用户仍可 URL 直达。首屏依次（await 串行）拉取申报记录详情、申报详情与专家节点、评审轮次列表，页面以轮次表格展示专家组/得分、已评审/总数、汇总分，并提供「结束当前轮次」「导出」「导出专家评审文档」「评审结果」「退回修改」「返回」等操作，涉及 /admin/declaration/* 与 /admin/process/* 共 9 条接口；导出接口无即时文件时跳转「导出任务列表」/dashboard/exportTaskList，专家评审详情弹窗复用共享组件 form-list 做只读渲染。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「项目评审 -> 专家评审」进入 /project/expertView；本路由没有有效的页内 push 入口：declarationRecord.vue#L957 的 assignExpertDetail(row) 虽会 push {path: '/project/expertView', query: {id: row.id}}，但唯一引用该方法的「专家评审」按钮已在 declarationRecord.vue#L196 被注释，方法属不可达死代码；该组件实际被 recordDetail.vue#L74 与 recordAudit.vue#L60 以 <expertView @updateInit="init" :recordDetail="true"> 内嵌复用（内嵌时子组件读取宿主路由 $route.query.id，即申报记录 ID），内嵌时顶部操作条（含「返回」）不渲染；已登录管理员带 query id 直接访问本页 URL 时同样可用。
- **URL 参数**：id=申报记录 ID，created 中读取 $route.query.id 赋给 this.recordId，作为 /admin/declaration/recordDetail 与 /admin/declaration/expert/getRoundsByRecordId 的入参

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/expertView`） · 静态隐藏：`False`
- 静态路由 /project/expertView 声明在 asyncRouterMap 内，未设置 meta.adminPerm，也没有硬编码隐藏覆盖（staticHidden: false）
- 左侧菜单显隐由 permission.js 第 42-44 行按后端返回的 res.path 动态重算 meta.hidden：child.meta.adminPerm 为空时取 !checkPathExistence(role, route[i].path, menuPath(route[i], child))，后端菜单下发该路径则显示、未下发则隐藏——仅决定左侧导航是否出现，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 名单（白名单仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，beforeEach 先校验 getShId()/getAdminId()/getAuthorization()，缺失时 next({path: '/login'})
- 登录且动态路由已生成后，beforeEach 仅按登录态与 to.matched 中 meta.adminPerm 拦截（本路由未配置 adminPerm）；动态路由由 loadChamberRoutes 里 router.addRoutes(addRouter) 全量注册，不依据后端菜单路径拦截 URL 直达，后端菜单路径只影响第一层左侧导航显隐

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「评审对象」操作条整体受 v-if="!recordDetail"（第 3 行）控制；「返回」按钮本身无额外守卫，内嵌复用时不渲染
- 顶部「结束当前轮次」受 v-if="currentRound && currentRound.nodeType === 'expertComment' && currentRound.status === 1"；内嵌场景另有一个同文案按钮受 v-if="currentRound && currentRound.nodeType === 'expertComment' && currentRound.status === 1 && recordDetail"
- 「导出」受 v-if="currentRound"；currentRound 为 computed：processUserBo.nodeId 存在且在 rounds 中命中 String(r.nodeId) === String(processUserBo.nodeId) 且 status === 1 的轮次，否则为 null
- 「导出专家评审文档」下拉受 v-if="recordId && expertReviewTemplates.length"，模板列表由 loadExpertReviewTemplates（type: 2）填充，仅 recordDetail=true 的内嵌场景会拉取
- 轮次行内「结束轮次」受 v-if="round.nodeType === 'expertComment' && round.status === 1 && isCurrentRound(round)"
- 专家子表「评审结果」受 v-if="!expert.isChecker && expert.submissionId && expert.submitStatus === 1"；「退回修改」受 v-if="!expert.isChecker && expert.submissionId && expert.submitStatus === 1 && isCurrentRound(round)"
- 专家分数列仅 !expert.isChecker 时渲染（submitStatus === -1 显示 '-'，否则显示 score）；评审状态按 submitStatus === 1 显示「已评审/已校对」、=== 2 显示「已审核」、=== -1 显示「驳回」，其余显示「校对中/评审中」
- 轮次状态按 round.status === 1 显示「进行中」、=== 2 显示「已结束」、=== 0 显示「已分配」，其余显示「已取消」；「专家节点」区块受 v-if="expertNodes.length > 0"
- 「专家评审详情」弹窗内容受 v-if="detailVis && expertViewInfo.formList && expertViewInfo.formList.length"，仅 formList 多于一页时显示页标题 v-if="expertViewInfo.formList.length > 1"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直连 9 条后端接口契约（xhy-declare-service 的 /admin/declaration/* 与 xhy-api 的 /admin/process/*），均经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装在发包前自动注入 shId（branchId 仅在本地 haveBranch 且有 branchId 时注入）公共参数，并附加 sign（MD5）与 signTimeStamp 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 $route.query.id 赋给 this.recordId，随后 await this.getDetailInfo() 调用 /admin/declaration/recordDetail 拉取申报记录详情，回填 title（申报主体名称）、projectDeclarationId、processId 与 processUserBo（决定 currentRound 计算属性）。（覆盖 `callId`: project__expertView__c008__getDeclarationRecordDetail）；结果：申报主体与流程节点信息就位；后续 getDetail 依赖 projectDeclarationId、getRounds 依赖 recordId，故 created 中三个 await 严格串行。 （证据：`src/views/project/declaration/expertView.vue#L214-L218`, `src/views/project/declaration/expertView.vue#L412`, `src/views/project/declaration/expertView.vue#L414-L417`）
2. **[created]** 条件：无条件（上一步 await 完成后串行发起） → await this.getDetail() 调用 /admin/declaration/detail（入参 id = this.projectDeclarationId）取申报详情，返回体仅持有 data.processTemplateId 用于下一步分支判断。（覆盖 `callId`: project__expertView__c005__getDeclarationDetail）；结果：拿到申报详情与 processTemplateId；errno !== 0 时仅 warning 后中断该方法。 （证据：`src/views/project/declaration/expertView.vue#L219`, `src/views/project/declaration/expertView.vue#L358-L362`）
3. **[created]** 条件：仅在 /admin/declaration/detail 返回的 processTemplateId 为真（if (processTemplateId)）时 → 在 getDetail 内 await this.getExpertNodes(res.processTemplateId) 调用 /admin/process/getNodesByTemplateId（templateId = processTemplateId，nodeType: 'expertComment,expertSign,expertAudit'），把 res.data 写入 expertNodes。（覆盖 `callId`: project__expertView__c004__getNodesByTemplateId）；结果：顶部「专家节点：」按 expertNodes.map(n => n.name).join('、') 展示；processTemplateId 为空则整段跳过，expertNodes 保持 []。 （证据：`src/views/project/declaration/expertView.vue#L362-L364`, `src/views/project/declaration/expertView.vue#L347-L356`, `src/views/project/declaration/expertView.vue#L14-L17`）
4. **[created]** 条件：仅在 recordDetail prop 为 true（recordDetail.vue / recordAudit.vue 以 :recordDetail="true" 内嵌本组件）时 → getDetail 末尾 if (this.recordDetail) await this.loadExpertReviewTemplates() 调用 /admin/declaration/docTemplate/list（declarationId = projectDeclarationId，type: 2），把 res.data 写入 expertReviewTemplates；异常被 catch 并 console.error('加载专家评审模板失败:', error)。（覆盖 `callId`: project__expertView__c006__getDocTemplateList）；结果：「导出专家评审文档」下拉拿到模板项；作为独立路由页访问时 recordDetail 默认 false，本步骤不执行，下拉因 expertReviewTemplates.length 为 0 不渲染。 （证据：`src/views/project/declaration/expertView.vue#L179-L184`, `src/views/project/declaration/expertView.vue#L365-L367`, `src/views/project/declaration/expertView.vue#L370-L382`, `src/views/project/declaration/expertView.vue#L20`）
5. **[created]** 条件：仅在 this.recordId 非空（if (!this.recordId) return;）时 → await this.getRounds() 调用 /admin/declaration/expert/getRoundsByRecordId（shId + recordId）拉取全部评审轮次写入 rounds；errno !== 0 时 this.$message.warning(res.errmsg) 并保留原 rounds 不覆盖。（覆盖 `callId`: project__expertView__c001__getRoundsByRecordId）；结果：轮次表格渲染，并由 rounds 与 processUserBo.nodeId 计算 currentRound，决定「结束当前轮次」「导出」是否可用。 （证据：`src/views/project/declaration/expertView.vue#L220`, `src/views/project/declaration/expertView.vue#L226-L234`, `src/views/project/declaration/expertView.vue#L206-L212`）

## 四、用户核心交互流

### 结束当前专家评审轮次（`flow_end_round`）
- **触发入口**：`结束当前轮次（顶部按钮 / 内嵌详情按钮）与轮次行内「结束轮次」` / `@click="endRound(currentRound)" / @click="endRound(round)"`（`src/views/project/declaration/expertView.vue#L6`, `src/views/project/declaration/expertView.vue#L30`, `src/views/project/declaration/expertView.vue#L123`）
- **前置条件**：顶部按钮可见条件：currentRound && currentRound.nodeType === 'expertComment' && currentRound.status === 1；内嵌场景另加 && recordDetail；行内按钮可见条件：round.nodeType === 'expertComment' && round.status === 1 && isCurrentRound(round)；二次确认：await this.$confirm(`确认结束「${round.nodeName}」轮次吗？`, '提示', {type: 'warning'})，用户取消会抛出 cancel 并中断后续
  1. 条件：无条件 → 调用 endRound(round)：先 await this.$confirm 弹出「确认结束「<流程节点名>」轮次吗？」警告框。 → 结果：进入二次确认；未确认前不产生任何写请求。 （`src/views/project/declaration/expertView.vue#L312-L313`）
  2. 条件：仅在二次确认通过后 → 按 round 组装 {shId: this.$getShId(), processIds: round.processId, nodeId: round.nodeId, nodeType: 'expertComment', processType: 1}，POST /admin/declaration/expert/finishExpertComment 结束该轮次。（`callId`: project__expertView__c002__finishExpertComment） → 结果：按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg 提示结束结果。 （`src/views/project/declaration/expertView.vue#L314-L322`）
  3. 条件：仅在 res.errno === 0 时 → this.$emit('updateInit') 通知内嵌父页（recordDetail.vue / recordAudit.vue）刷新，并 await this.getRounds() 重新请求 /admin/declaration/expert/getRoundsByRecordId 刷新轮次列表。 → 结果：轮次状态与 currentRound 重算，按钮显隐随之更新；失败分支则保留旧列表。 （`src/views/project/declaration/expertView.vue#L323-L326`）

### 按当前流程节点导出专家评审过程日志（`flow_export`）
- **触发入口**：`导出` / `@click="exportExpert"`（`src/views/project/declaration/expertView.vue#L7`）
- **前置条件**：「导出」按钮可见条件：currentRound 非空（v-if="currentRound"）；this.processUserBo 由首屏 /admin/declaration/recordDetail 填充，提供 processId 与 nodeId
  1. 条件：无条件 → 读取 this.processUserBo.processId / nodeId 与 this.title，组装 {shId, processId, nodeId, title}，GET /admin/process/exportProcessNodeLogs 生成当前节点的专家评审过程日志导出文件。（`callId`: project__expertView__c003__exportProcessNodeLogs） → 结果：接口返回 res.errno 与 res.data（文件地址，或为空表示走异步导出任务）。 （`src/views/project/declaration/expertView.vue#L331-L339`）
  2. 条件：仅在 res.errno !== 0 时 → this.$message.warning(res.errmsg) 后 return，既不下载也不跳转。 → 结果：错误提示后停留在本页。 （`src/views/project/declaration/expertView.vue#L340`）
  3. 条件：仅在 res.errno === 0 且 res.data 为真时 → 调用 mixin 的 this.downloadFileMixin({fileUrl: res.data}) 下载：consoleH5 iframe 场景改为复制链接并弹「请打开浏览器下载」；非图片且 windowOpen 为 true 时 window.open 新窗口打开，否则用 XMLHttpRequest（responseType='blob'）+ 动态 a 标签落盘。 → 结果：直接拿到文件地址并在浏览器下载/新窗口打开。 （`src/views/project/declaration/expertView.vue#L341`, `src/common/mixin.js#L365-L420`）
  4. 条件：仅在 res.errno === 0 但 res.data 为空时 → this.$router.push({path: '/dashboard/exportTaskList'}) 跳转「导出任务列表」页等待异步导出结果。 → 结果：离开本页进入导出任务列表，后续在列表中查看/下载导出文件。 （`src/views/project/declaration/expertView.vue#L342`）

### 按模板导出专家评审文档（`flow_export_review_template`）
- **触发入口**：`导出专家评审文档（下拉项 {{ template.docName }}）` / `<el-dropdown @command="handleExportTemplate">`（`src/views/project/declaration/expertView.vue#L20-L29`）
- **前置条件**：下拉可见条件：recordId && expertReviewTemplates.length；expertReviewTemplates 仅在 recordDetail=true 的内嵌场景由 loadExpertReviewTemplates 请求 /admin/declaration/docTemplate/list（type: 2）填充
  1. 条件：无条件 → handleExportTemplate(templateId) 以 {shId: this.$getShId(), recordId: this.recordId, templateId} GET /admin/declaration/getExpertReviewApplyDoc 申请生成专家评审文档。（`callId`: project__expertView__c007__getExpertReviewApplyDoc） → 结果：返回文档地址 res.data 或错误信息 res.errmsg。 （`src/views/project/declaration/expertView.vue#L384-L390`）
  2. 条件：仅在 res.errno !== 0 时 → this.$message.warning(res.errmsg || '导出失败') 并 return，不下载。 → 结果：提示导出失败。 （`src/views/project/declaration/expertView.vue#L391-L394`）
  3. 条件：仅在 res.errno === 0 且 res.data 为真时 → 按 templateId 在 expertReviewTemplates 中找模板取 docName 作文件名，await this.downloadFileMixin({fileUrl: res.data, fileName: template?.docName || '专家评审文档', windowOpen: false}) 强制走 blob 下载。 → 结果：以「模板名称」为文件名下载文档；模板未匹配时回退文件名「专家评审文档」。 （`src/views/project/declaration/expertView.vue#L395-L401`）
  4. 条件：仅在 res.errno === 0 但 res.data 为空时 → this.$message.warning('未找到导出文件')。 → 结果：提示无文件，不发起下载。 （`src/views/project/declaration/expertView.vue#L402-L404`）
  5. 条件：仅在请求抛异常时 → catch 中 console.error('导出专家评审文档失败:', error) 并 this.$message.error('导出失败')。 → 结果：错误提示，页面状态不变。 （`src/views/project/declaration/expertView.vue#L405-L408`）

### 查看单个专家的评审结果详情（`flow_expert_result_dialog`）
- **触发入口**：`评审结果` / `@click="expertViewDetail(round, expert)"`（`src/views/project/declaration/expertView.vue#L76`）
- **前置条件**：按钮可见条件：!expert.isChecker && expert.submissionId && expert.submitStatus === 1；所在轮次行提供 formId，submissionId 为该专家的评审提交 ID
  1. 条件：仅在 expert.submissionId 为空时 → this.$message.warning('该专家尚未提交评审') 并 return（与按钮守卫重复兜底）。 → 结果：不打开弹窗。 （`src/views/project/declaration/expertView.vue#L423`）
  2. 条件：仅在 expert.submissionId 非空时 → 取 expert.username，调用 FormUtils.getFormPageList({formId: round.formId, recordId: expert.submissionId}) 组织表单页数据，写入 this.expertViewInfo = {username, formList} 并置 detailVis = true 打开「专家评审详情」弹窗。 → 结果：弹窗按 formList 逐页渲染 pageFieldAnswers，每页内嵌只读 form-list（disabled + triggerShowJumpQuest）展示专家作答与得分；formList 多于一页时显示「页名（得分上限：N）」标题。 （`src/views/project/declaration/expertView.vue#L422-L431`, `src/views/project/declaration/expertView.vue#L129-L151`, `src/views/project/declaration/expertView.vue#L136-L145`）
  3. 条件：无条件（点击弹窗底部「确 定」） → detailVis = false 关闭弹窗，不产生后端请求。 → 结果：返回轮次表格视图。 （`src/views/project/declaration/expertView.vue#L149`）

### 把专家评审退回修改（`flow_rollback_review`）
- **触发入口**：`退回修改` / `@click="handleRollbackReview(expert)"`（`src/views/project/declaration/expertView.vue#L77`）
- **前置条件**：按钮可见条件：!expert.isChecker && expert.submissionId && expert.submitStatus === 1 && isCurrentRound(round)；二次确认：await this.$confirm('确认将该专家评审退回为可修改状态吗？', '提示', {type: 'warning'})
  1. 条件：仅在 expert.submissionId 为空时 → this.$message.warning('未找到评审记录，无法退回修改') 并 return。 → 结果：不发起退回请求。 （`src/views/project/declaration/expertView.vue#L436`）
  2. 条件：无条件（上一步守卫通过后） → await this.$confirm('确认将该专家评审退回为可修改状态吗？', '提示', {type: 'warning'}) 弹出二次确认。 → 结果：用户取消时抛出 cancel，方法中断，不发起退回请求。 （`src/views/project/declaration/expertView.vue#L437`）
  3. 条件：仅在二次确认通过后 → 以 {shId: this.$getShId(), submissionId: expert.submissionId} POST /admin/declaration/expert/rollbackSubmission，把该专家评审退回为可修改状态。（`callId`: project__expertView__c009__rollbackSubmission） → 结果：按 res.errno === 0 ? 'success' : 'warning' 弹出 res.errmsg（为空时用「退回成功/退回失败」兜底）。 （`src/views/project/declaration/expertView.vue#L438-L442`）
  4. 条件：仅在 res.errno === 0 时 → await this.getRounds() 重新拉取轮次列表，刷新该专家的评审状态与已评审计数。 → 结果：专家状态回到可修改（评审中），已评审/总数随之变化。 （`src/views/project/declaration/expertView.vue#L443-L445`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/project/declaration/expertView.vue#L8`）
- **前置条件**：按钮位于 v-if="!recordDetail" 的顶部操作条内，作为内嵌子组件时不渲染
  1. 条件：无条件 → 调用 src/common/mixin.js 提供的 returnBack()：先 this.$closeTagView() 关闭当前页签缓存，再 this.$router.go(-1) 回退到上一页。 → 结果：回退到浏览器历史上一页；本路由无有效页内 push 入口（assignExpertDetail 的按钮已注释），独立访问时通常来自左侧菜单或直接 URL，内嵌复用场景该按钮不渲染。 （`src/views/project/declaration/expertView.vue#L8`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__expertView__c001__getRoundsByRecordId` | getRounds | `GET /admin/declaration/expert/getRoundsByRecordId` | `387ec71a0368854d9b56334e3a4dc3cd18d7cd780adc96ec70328160afc2e415` | if (!this.recordId) return; | `src/views/project/declaration/expertView.vue#L228-L231` |
| `project__expertView__c002__finishExpertComment` | 结束当前轮次 | `POST /admin/declaration/expert/finishExpertComment` | `ca402784d324b2c568aafecea77f2ac3d23b08dd2dd3d4fc52b33474bf1c7964` | - | `src/views/project/declaration/expertView.vue#L321` |
| `project__expertView__c003__exportProcessNodeLogs` | 导出 | `GET /admin/process/exportProcessNodeLogs` | `342ba23ba84636b5247bca5c4e8955b6348e4060c59c9223a0be5fb917e52a22` | - | `src/views/project/declaration/expertView.vue#L339` |
| `project__expertView__c004__getNodesByTemplateId` | getExpertNodes | `GET /admin/process/getNodesByTemplateId` | `1ef0f882a5bf1819e8439bee140c5f97fb8646cf9acad59a9855ec51bcf2dc6c` | if (processTemplateId) | `src/views/project/declaration/expertView.vue#L349-L353` |
| `project__expertView__c005__getDeclarationDetail` | 初始化/加载 | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | - | `src/views/project/declaration/expertView.vue#L359` |
| `project__expertView__c006__getDocTemplateList` | loadExpertReviewTemplates | `GET /admin/declaration/docTemplate/list` | `2ea7e5de2133868733936e9fda1b21771bdab67850bc52b517099b1c18f08641` | - | `src/views/project/declaration/expertView.vue#L372-L376` |
| `project__expertView__c007__getExpertReviewApplyDoc` | 导出专家评审文档 {{ template.docName }} | `GET /admin/declaration/getExpertReviewApplyDoc` | `273d6431adeab576adefdd232393fa6b274b73fd124b13b9c272691aecc0b99c` | - | `src/views/project/declaration/expertView.vue#L386-L390` |
| `project__expertView__c008__getDeclarationRecordDetail` | getDetailInfo | `GET /admin/declaration/recordDetail` | `4a68e88a60e20c5ad6fb664eb68caf0effe501ad74437dd098d15bb6bfe61121` | - | `src/views/project/declaration/expertView.vue#L412` |
| `project__expertView__c009__rollbackSubmission` | 退回修改 | `POST /admin/declaration/expert/rollbackSubmission` | `90050ce647295fa1806a3412322cda47c2ead69725736ca6ea975d63c2863916` | if (!expert.submissionId) return this.$message.warning('未找到评审记录，无法退回修改'); | `src/views/project/declaration/expertView.vue#L438-L441` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__expertView__c005__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/expertView.vue#L362` |
| `project__expertView__c005__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/expertView.vue#L363` |
| `project__expertView__c008__getDeclarationRecordDetail` | `data.declarer` | `declarer` | 是 | - | `src/views/project/declaration/expertView.vue#L414` |
| `project__expertView__c008__getDeclarationRecordDetail` | `data.declarationId` | `declarationId` | 是 | - | `src/views/project/declaration/expertView.vue#L415` |
| `project__expertView__c008__getDeclarationRecordDetail` | `data.processId` | `processId` | 是 | - | `src/views/project/declaration/expertView.vue#L416` |
| `project__expertView__c008__getDeclarationRecordDetail` | `data.processUserBo` | `processUserBo` | 是 | - | `src/views/project/declaration/expertView.vue#L417` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/project/declaration/expertView.vue#L342`）

## 七、副作用与异常边界

- **[route_navigation]** `constant__dashboard__exportTaskList（/dashboard/exportTaskList）`：「导出」调用 /admin/process/exportProcessNodeLogs 成功但 res.data 为空（没有即时文件）时，push 跳转导出任务列表页，由列表承接异步导出。（`src/views/project/declaration/expertView.vue#L340-L342`）
- **[route_navigation]** `浏览器历史回退（$router.go(-1)）`：顶部「返回」经 mixin returnBack：先 $closeTagView() 关闭页签，再 $router.go(-1) 回退上一页。（`src/views/project/declaration/expertView.vue#L8`, `src/common/mixin.js#L423-L426`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：「专家评审详情」弹窗按 answer.fields.length 逐段挂载 form-list（disabled、triggerShowJumpQuest），承担专家作答的只读表单渲染。（`src/views/project/declaration/expertView.vue#L136-L145`）
- **[file_export]** `src/common/mixin.js#downloadFileMixin（XHR blob / window.open 下载）`：「导出」与「导出专家评审文档」两个入口都复用 downloadFileMixin：consoleH5 iframe 内复制链接并提示；windowOpen=true 的非图片直接 window.open；其余用 XMLHttpRequest + a[download] 落盘。（`src/views/project/declaration/expertView.vue#L341`, `src/views/project/declaration/expertView.vue#L397-L401`, `src/common/mixin.js#L365-L420`）

- **边界/异常**：路由 query 缺少 id（this.recordId 为空） → getRounds 命中 if (!this.recordId) return 直接返回，rounds 保持 []；computed currentRound 返回 null，「结束当前轮次」「导出」不渲染，轮次表格为空。但 created 中前两个 await 仍会各发一次请求（getDetailInfo 的 recordId 为 undefined、getDetail 的 id 为空串），只是取不到数据后 warning 返回；getRounds 是唯一被 if (!this.recordId) 跳过的接口。（`src/views/project/declaration/expertView.vue#L215-L216`, `src/views/project/declaration/expertView.vue#L227`, `src/views/project/declaration/expertView.vue#L206-L212`, `src/views/project/declaration/expertView.vue#L218-L220`）
- **边界/异常**：/admin/declaration/recordDetail、/admin/declaration/detail 或 /admin/declaration/expert/getRoundsByRecordId 返回 errno !== 0 → 各自 this.$message.warning(res.errmsg) 后提前 return：getRounds 只提示不覆盖已有 rounds；getDetail 失败会连带跳过 getExpertNodes 与 loadExpertReviewTemplates。（`src/views/project/declaration/expertView.vue#L413`, `src/views/project/declaration/expertView.vue#L360`, `src/views/project/declaration/expertView.vue#L232`）
- **边界/异常**：/admin/declaration/detail 未返回 processTemplateId → getExpertNodes 因 if (processTemplateId) 不成立而跳过，expertNodes 保持 []，「专家节点：」区块因 v-if="expertNodes.length > 0" 隐藏。（`src/views/project/declaration/expertView.vue#L348`, `src/views/project/declaration/expertView.vue#L362-L364`, `src/views/project/declaration/expertView.vue#L14-L17`）
- **边界/异常**：本页作为独立路由页访问（recordDetail prop 默认 false） → getDetail 中 if (this.recordDetail) 不成立，不请求 /admin/declaration/docTemplate/list，expertReviewTemplates 为空，「导出专家评审文档」下拉不渲染；内嵌到 recordDetail.vue / recordAudit.vue 时才拉取模板。（`src/views/project/declaration/expertView.vue#L179-L184`, `src/views/project/declaration/expertView.vue#L365-L367`, `src/views/project/declaration/expertView.vue#L20`）
- **边界/异常**：专家未提交评审（expert.submissionId 为空） → 「评审结果」「退回修改」按钮不渲染；即便直接调用方法，也分别提示「该专家尚未提交评审」「未找到评审记录，无法退回修改」后返回。（`src/views/project/declaration/expertView.vue#L76-L77`, `src/views/project/declaration/expertView.vue#L423`, `src/views/project/declaration/expertView.vue#L436`）
- **边界/异常**：导出接口 errno !== 0 或 res.data 为空 → errno !== 0 仅 warning 提示，既不下载也不跳转；res.data 为空时才跳转 /dashboard/exportTaskList，两条分支互斥。（`src/views/project/declaration/expertView.vue#L340-L342`）
- **边界/异常**：专家评审详情的 formList 为空或长度为 0 → 弹窗内容区 v-if 不成立，只显示「当前专家」与底部「确 定」，不渲染任何 form-list。（`src/views/project/declaration/expertView.vue#L129-L151`）
- **边界/异常**：从申报记录列表行内「专家评审」按钮进入本页 → 该入口不可达：declarationRecord.vue 中唯一引用 assignExpertDetail 的按钮（第 196 行）已被注释，模板无任何绑定；方法本身仍存在且会 push /project/expertView?id=row.id，但运行期不会被触发。本页独立路由只能经左侧菜单（通常不带 query）或已登录管理员直接输入 URL 进入。（`src/views/project/declaration/declarationRecord.vue#L196`, `src/views/project/declaration/declarationRecord.vue#L956-L964`, `src/views/project/declaration/expertView.vue#L214-L216`）
- **边界/异常**：首屏 /admin/declaration/recordDetail、/admin/declaration/detail 或 /admin/declaration/expert/getRoundsByRecordId 在网络/HTTP 层失败（Promise reject，而非返回 errno !== 0） → created 的 await 链中断：axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，后续 await 不再执行（例如 recordDetail 网络失败时 getDetail 与 getRounds 都不发起），页面停在半初始化状态；这些 rejection 由 Vue 全局 errorHandler 捕获上报，页面自身不提示也不重试。（`src/views/project/declaration/expertView.vue#L214-L220`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「评审结果」弹窗内的 form-list（comp__components__xhyForm__formList，含地区/会员/单位/用户字段等 19 个内部接口）只以只读方式渲染，本页不展开其内部请求与字段联动；弹窗数据由页面内 FormUtils.getFormPageList 组合——该方法内部会请求 GET /admin/form/pageWithAnswer（formId = round.formId、recordId = expert.submissionId）拉取表单页数据，errno !== 0 时先 ELEMENT.Message 报错并返回空数组（弹窗内容为空），该请求同样未纳入本页 apiCalls 契约。（`src/views/project/declaration/expertView.vue#L136-L145`, `src/views/project/declaration/expertView.vue#L422-L430`, `src/utils/formUtils.js#L129-L166`, `src/api/xhyForm.js#L243-L245`）
- **[other]**（`refId=None`）：本组件被 recordDetail.vue 与 recordAudit.vue 以 :recordDetail="true" 内嵌复用，顶部操作条（!recordDetail）与内嵌「结束当前轮次」（&& recordDetail）两套显隐取决于宿主组件，不是本路由独立可达的运行时分支。（`src/views/project/declaration/expertView.vue#L3-L9`, `src/views/project/declaration/expertView.vue#L30`, `src/views/project/declaration/recordDetail.vue#L74`）
