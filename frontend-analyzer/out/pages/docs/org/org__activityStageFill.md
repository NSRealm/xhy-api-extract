# `/org/activityStageFill` — 机构管理 > 填写阶段表单

- **`pageId`**：`org__activityStageFill` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/committeeActivity/activityStageFill.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1076-L1085`

## 一、页面概览

「填写阶段表单」页（/org/activityStageFill?instanceId=&activityId=&taskId=&recordId=）位于「机构管理 -> 填写阶段表单」，是专委会活动台账的阶段任务填写容器：左侧是本阶段任务清单（必填/可多份/补充材料标签、状态、份数、草稿时间、行内「+ 再填一份」与「重提第 N 份」），右侧是当前表单（单页直接渲染共享组件 form-list，多页用 el-tabs 分页签，另加「提交说明」输入框），底部按编辑态给「清空重填 / 保存草稿 / 提交」或只读态给「再填一份」。created 先校验 query.instanceId，进入 init 后用 Promise.all 并发拉活动详情与阶段实例详情，再串行拉当前阶段任务清单、定位初始表单并通过 FormUtils.getFormPageList（GET /admin/form/pageWithAnswer）装载表单结构。写操作分别落 /admin/stage/instance/task/draft/save（保存草稿）、/draft/delete（清空重填）、/task/submit（提交）；「返回」按是否带 activityId 分别回「台账详情」/org/activityLedgerDetail 或「活动台账」/org/activityLedger。左侧菜单显隐由后端 res.path 动态重算，登录之后可直达本页。

## 二、四层权限与入口约束

- **访问入口**：从「台账详情」页（/org/activityLedgerDetail）进入：阶段卡片「填写本阶段表单」按钮、任务清单行「填写 / 继续填写」按钮与展开行「重提」都走 activityDetail.vue 的 goStageFill，push /org/activityStageFill 并带 instanceId、activityId 及可选的 taskId / recordId（taskId 来自任务行，recordId 来自被重提的那一份）；「发起活动」页 /org/applyActivity 提交成功后也会以 $router.replace 跳入本页，只带 instanceId / activityId。也可直接访问带 instanceId 的 URL；左侧导航「机构管理 -> 填写阶段表单」是同一路由的菜单入口（无 instanceId 时提示并停在空态）。
- **URL 参数**：instanceId=阶段实例 ID，created 中读取并作强制校验，为空则提示「缺少活动阶段信息，请从活动详情进入」并中止初始化；activityId=活动 ID，仅用于 loadActivity 取活动标题、以及「返回」时定位回同一活动的台账详情；taskId=指定初始选中的任务 ID，selectInitialTask 优先按它定位左侧清单条目；recordId=配合 taskId 指定初始要查看/重提的那一份记录 ID（status === 3 时进入重提，否则进入只读查看）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/activityStageFill`） · 静态隐藏：`True`
- 静态路由表为 /org/activityStageFill 声明了 meta.hidden: true（staticHidden: true），且未配置 meta.adminPerm
- 左侧导航显隐由 permission.js 第 42–44 行在每次 getAddRoute 时按后端返回的 res.path 重算 child.meta.hidden：本路由无 meta.adminPerm，因此走 `!checkPathExistence(role, route[i].path, path)` 分支——后端返回 /org/activityStageFill 时该二级菜单显示，未返回时隐藏
- 不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空），也没有 meta.adminPerm 这一层写死权限

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList 名单内：whiteList.includes(to.path) 不成立，缺少 shId / adminId / Authorization 时统一 next({ path: '/login' })，即进入本路由前必须已登录
- 登录后 loadChamberRoutes 会把 asyncRouterMap 全量 addRoutes 注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 判定放行（本路由无 adminPerm，不会触发 /dashboard/home 的 replace 重定向），后端菜单路径只参与左侧导航显隐计算，不参与 URL 直达的拦截判定（blocksDirectUrlByBackendMenu: false）

### 2.3 页内控件门控（`uiElementGuards`）
- 左侧任务项三个标签的条件：「必填」v-if="isRequired(task)"（Number(task?.required) === 1 || task?.required === true）、「可多份」v-if="task.multiAble"、「补充材料」v-if="isSupplement(task)"（XhyUtils.isIdEmpty(task?.refTaskId) 为真）
- 行内操作区 v-if="canOperate(task)"（needsFill(task) || task?.multiAble）；其中「+ 再填一份」再受 v-if="task.multiAble"，重提按钮按 getRejectedRecords(task).slice(0, 3) 最多渲染 3 个
- 「上一份 / 下一份」仅在 v-if="activeTask.multiAble && portionList.length > 1" 时渲染，:disabled="!hasPrevPortion"（portionIndex > 0）、:disabled="!hasNextPortion"（portionIndex >= 0 && portionIndex < portionList.length - 1）
- 右列表单渲染三态：v-if="pagesList.length === 1" 直接渲染 form-list；v-else-if="pagesList.length > 1" 用 el-tabs 按页签渲染 form-list；v-else-if="!formLoading" 显示「该表单尚未配置字段，请联系管理员配置后再填写」
- 「提交说明」el-form 仅在 v-if="pagesList.length" 时渲染（textarea maxlength=500，选填）
- 底部按钮区按编辑态切换：v-if="editing.mode !== 'view'" 分支渲染「清空重填」（再受 v-if="isDraftEditing"：!!activeTask?.draft && String(activeTask.draft.draftId) === String(editing.recordId)）、「保存草稿」、「提交」；v-else 分支渲染「再填一份」（v-if="activeTask.multiAble"）或文案「已提交，等待确认；如需修改请联系管理员退回」
- 右列表单头标签：v-if="editing.mode === 'view'" 显示「仅可查看」，v-else-if="editing.mode === 'reject'" 显示「重提被退回的那一份」
- 左侧空态 v-if="!tasks.length && !pageLoading"，按 tasksLoadFailed 分别显示「阶段表单加载失败，请刷新页面重试」或「本阶段暂无表单」；右侧未选中表单时显示「请选择左侧表单开始填写」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 6 条 xhy-api 后端接口契约（/admin/committeeActivity/detail、/admin/stage/instance/detail、/admin/stage/instance/stageTaskList、/admin/stage/instance/task/draft/save、/admin/stage/instance/task/draft/delete、/admin/stage/instance/task/submit），后端统一由 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装另会自动注入 shId / branchId 公共参数，并附加 MD5 签名请求头（sign / signTimeStamp）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件执行参数解析；其中 XhyUtils.isIdEmpty(this.instanceId) 为真时提前 return → 读取 this.$route.query.instanceId 与 this.$route.query.activityId；若 instanceId 为空则 this.$message.warning('缺少活动阶段信息，请从活动详情进入') 并 return，否则调用 this.init()。；结果：instanceId 非空时进入 init 的首屏加载；为空时 6 条接口全部不发起，页面停在 pageLoading=false 的初始空态（左侧提示「本阶段暂无表单」）。 （证据：`src/views/member/committeeActivity/activityStageFill.vue#L346-L354`, `src/views/member/committeeActivity/activityStageFill.vue#L59-L61`）
2. **[created]** 条件：仅在进入 init() 后（即 instanceId 非空） → init 置 pageLoading = true 后执行 await Promise.all([this.loadStageInfo(), this.loadActivity()])：阶段实例详情与活动标题两个请求按源码顺序同时发起、由 Promise.all 并发等待，两者之间无串行依赖。loadStageInfo 取 /admin/stage/instance/detail 后按 instance.currentStageId 在 stages 中匹配出 instanceStageId 与 stageName；loadActivity 仅在 activityId 非空时取 /admin/committeeActivity/detail 的 data.activity 作为标题。（覆盖 `callId`: org__activityStageFill__c002__stageInstanceDetail, org__activityStageFill__c001__committeeActivityDetail）；结果：确定当前阶段 instanceStageId 与阶段名（顶部 el-tag 显示 stageName）以及活动标题；两个请求各自 catch，互不阻塞。 （证据：`src/views/member/committeeActivity/activityStageFill.vue#L358-L368`, `src/views/member/committeeActivity/activityStageFill.vue#L370-L379`, `src/views/member/committeeActivity/activityStageFill.vue#L381-L394`）
3. **[created]** 条件：仅在 init 内执行到此处且 !XhyUtils.isIdEmpty(this.instanceStageId) 成立时发包；instanceStageId 为空则 this.tasks = [] 并直接 return，不发起请求 → await this.loadTasks()：GET /admin/stage/instance/stageTaskList，参数 { instanceId: this.instanceId, instanceStageId: this.instanceStageId }；返回数组直接赋给 this.tasks（注释明确任务顺序以后端 sort 为准，前端不再排序，避免与详情页清单顺序打架）。（覆盖 `callId`: org__activityStageFill__c003__stageInstanceTaskList）；结果：左侧渲染本阶段任务清单（名称、必填/可多份/补充材料标签、状态、份数、草稿时间）；失败时 tasks = [] 且 tasksLoadFailed = true，空态显示「阶段表单加载失败，请刷新页面重试」。 （证据：`src/views/member/committeeActivity/activityStageFill.vue#L396-L412`, `src/views/member/committeeActivity/activityStageFill.vue#L59-L61`）
4. **[created]** 条件：仅在 init 内、任务清单加载之后；selectInitialTask 首行 if (!this.tasks.length) return → await this.selectInitialTask() 定位初始表单：优先 query.taskId 命中的任务——若同时带 query.recordId 且该份 status === STAGE_TASK_STATUS.REJECTED 则 startResubmit(task, record) 进入重提，否则以 EDIT_MODE.VIEW 只读装载该份；命中任务但未带 recordId、或带了的 recordId 在该任务 records 中匹配不到，则 onSelectTask(byQuery, false)；query 未命中则取第一张 needsFill(task)（有草稿 / 未提交 / 已退回）的任务，都没有就落到 this.tasks[0]，走 onSelectTask(..., false)。两条路径最终都调 loadFormPages(task, recordId)，内部 await FormUtils.getFormPageList({ formId: task.formId, recordId })——该请求由 src/utils/formUtils.js 统一发起（GET /admin/form/pageWithAnswer），不属于本页契约登记的 6 条 apiCalls。；结果：activeTaskId / editing（recordId、mode、seq）/ pagesList 就位，右侧渲染 form-list（单页）或 el-tabs + form-list（多页）；若所有页都没有字段则 $message.warning(isHqIdentity ? '该任务表单尚未配置字段，请联系管理员配置' : '请先配置表单字段后再提交')。init 的 finally 将 pageLoading 复位为 false。 （证据：`src/views/member/committeeActivity/activityStageFill.vue#L414-L445`, `src/views/member/committeeActivity/activityStageFill.vue#L545-L564`, `src/utils/formUtils.js#L129-L166`）

## 四、用户核心交互流

### 切换左侧清单中的阶段任务表单（`flow_select_task`）
- **触发入口**：`左侧任务项（{{ task.taskName }} + 必填/可多份/补充材料标签 + 状态与份数）` / `@click="onSelectTask(task)"`（`src/views/member/committeeActivity/activityStageFill.vue#L16-L22`）
- **前置条件**：仅在 task.id !== this.activeTaskId 且当前处于可编辑态且有内容（confirmLeaveEditing：editing.mode !== 'view' && hasAnyAnswer()）时先弹「切换后当前未保存的内容会丢失，是否先保存草稿？」，按钮为「保存草稿并切换」/「直接切换」，distinguishCancelAndClose 生效；选「保存草稿并切换」后若 saveDraft(true) 返回 false，则提示「草稿保存失败，已留在当前表单，请重试或先复制内容」并放弃切换；点「直接切换」继续；右上角关闭（action === 'close'）则不切换
  1. 条件：无条件（确认或无需确认后） → this.activeTaskId = task.id，随后按优先级决定编辑上下文：task.draft 存在 → editing = { recordId: draft.draftId, mode: 'new', seq: getRecordCount(task) + 1 } 且 submitRemark = String(task.draft.remark ?? '')；否则 getRejectedRecords(task) 非空 → 取最后一份 editing = { recordId: record.id, mode: 'reject', seq: Number(record.seq) || 1 }；否则 getRecordCount(task) > 0 → 取最近一份 editing = { recordId: latest.id, mode: 'view', seq: Number(latest.seq) || 1 }；三者都不成立则转 startNewPortion(task, true)。 → 结果：右侧切换为对应任务，表单头显示「仅可查看」/「重提被退回的那一份」/当前填写份号等标签。 （`src/views/member/committeeActivity/activityStageFill.vue#L459-L487`）
  2. 条件：仅在前一步进入 loadFormPages 分支（草稿 / 被退回份 / 已提交份）时 → loadFormPages(task, recordId)：formLoadToken += 1（拼进 form-list 的 :key 强制重建，因为 form-list 只在 created 初始化配置）、清空 pagesList、activePageName = '0'，再 await FormUtils.getFormPageList({ formId: task.formId, recordId: recordId || '' }) 回显该条记录的答案。 → 结果：pagesList 按新任务/新份重建，form-list 重新初始化字段与答案；加载期间 formLoading 为 true，失败时 pagesList = [] 并 console.error('表单加载失败：', error)。 （`src/views/member/committeeActivity/activityStageFill.vue#L545-L564`, `src/views/member/committeeActivity/activityStageFill.vue#L89-L122`）

### 为可多份任务再填一份（`flow_new_portion`）
- **触发入口**：`左侧任务项内的「+ 再填一份」与只读态底部的「再填一份」` / `@click="startNewPortion(task)" / @click="startNewPortion(activeTask, true)"`（`src/views/member/committeeActivity/activityStageFill.vue#L42-L47`, `src/views/member/committeeActivity/activityStageFill.vue#L156`）
- **前置条件**：左侧入口：canOperate(task) 为真（needsFill(task) || task?.multiAble）且 task.multiAble；切换任务时同样走未保存提醒（skipConfirm 为 false）；底部入口：editing.mode === 'view'（只读态）且 activeTask.multiAble，调用时 skipConfirm 传 true，不再弹未保存提醒
  1. 条件：无条件 → this.activeTaskId = task.id；this.editing = { recordId: '', mode: 'new', seq: getRecordCount(task) + 1 }；this.submitRemark = ''；await this.loadFormPages(task, '') 装载空白表单（recordId 为空表示新填一份）。 → 结果：右侧变为同一任务的空白表单，表单头显示「当前填写：第 N 份」（N = 已交份数 + 1）；提交时不带 recordId 即由后端新增一份。 （`src/views/member/committeeActivity/activityStageFill.vue#L489-L496`, `src/views/member/committeeActivity/activityStageFill.vue#L317-L333`）

### 重提被退回的那一份表单（`flow_resubmit`）
- **触发入口**：`左侧任务项内的「重提第 {{ record.seq }} 份」` / `@click="startResubmit(task, record)"`（`src/views/member/committeeActivity/activityStageFill.vue#L48-L55`）
- **前置条件**：canOperate(task) 为真（任务仍需填写或可多份）；按钮由 v-for="record in getRejectedRecords(task).slice(0, 3)" 渲染，只取被退回份中份号最小的前 3 条；task.id !== this.activeTaskId 时先走 confirmLeaveEditing 未保存提醒
  1. 条件：无条件 → this.activeTaskId = task.id；this.editing = { recordId: record.id, mode: 'reject', seq: Number(record.seq) || 1 }；this.submitRemark = String(record.remark ?? '')；await this.loadFormPages(task, record.id) 按下发答案回显。 → 结果：表单头显示红色标签「重提被退回的那一份」；可多份任务的份号处还会显示「第 N 份 · 已退回，改完可重提」（单份任务 currentPortionText 返回空串，不显示份号文案）。提交时带上该份 recordId（份号不变，不新增一份）。 （`src/views/member/committeeActivity/activityStageFill.vue#L498-L505`, `src/views/member/committeeActivity/activityStageFill.vue#L317-L333`）

### 多份任务内「上一份 / 下一份」逐份翻看或重提（`flow_goto_portion`）
- **触发入口**：`表单头右侧「上一份」「下一份」` / `@click="gotoPortion(-1)" / @click="gotoPortion(1)"`（`src/views/member/committeeActivity/activityStageFill.vue#L78-L81`）
- **前置条件**：activeTask.multiAble && portionList.length > 1（portionList = 已提交各份按 seq 升序 + 末尾一条「新填一份」）；「上一份」:disabled="!hasPrevPortion"，「下一份」:disabled="!hasNextPortion"；仅在从可编辑态离开时（editing.mode !== 'view'）走 confirmLeaveEditing 未保存提醒；翻看已提交的份不提醒
  1. 条件：无条件 → 取 target = this.portionList[this.portionIndex + offset]，target 为空直接 return；再按 editing.mode !== 'view' 判断是否需要未保存提醒。 → 结果：确定目标份并完成必要的保存/切换确认。 （`src/views/member/committeeActivity/activityStageFill.vue#L757-L765`）
  2. 条件：仅在 target.isNew 为真（末尾「新填一份」）时 → editing = { recordId: task.draft?.draftId || '', mode: 'new', seq: target.seq }；submitRemark = String(task.draft?.remark ?? '')；await loadFormPages(task, draftId)——有草稿则回显草稿，无草稿则为空白表单。 → 结果：停留在该任务的「新填一份」，份号为已交最大份号 + 1。 （`src/views/member/committeeActivity/activityStageFill.vue#L766-L773`）
  3. 条件：仅在 target.isNew 不为真时：target.status === STAGE_TASK_STATUS.REJECTED 走重提，其余（待确认 / 已确认）走只读查看 → 被退回份 → 在 task.records 中找到该 recordId 后 startResubmit(task, record)；其余 → editing = { recordId: target.recordId, mode: 'view', seq: target.seq }、submitRemark = ''、await loadFormPages(task, target.recordId)。 → 结果：被退回份进入重提编辑态；已提交份以只读态展示该份答案与状态（表单头「第 N 份 · 待确认 / 已确认」）。 （`src/views/member/committeeActivity/activityStageFill.vue#L775-L784`）

### 保存当前表单草稿（`flow_save_draft`）
- **触发入口**：`底部「保存草稿」` / `@click="saveDraft"（带 v-prevent-re-click 防重复点击，按钮 :loading="savingDraft"）`（`src/views/member/committeeActivity/activityStageFill.vue#L148`, `src/views/member/committeeActivity/activityStageFill.vue#L619-L647`）
- **前置条件**：底部按钮区仅在 editing.mode !== 'view' 时渲染；saveDraft 首行 if (!this.activeTask) return false；草稿不做必填校验：collectPages(false) 走 FormUtils.collectFormAnswers 的 hasVerify=false 分支，form-list 的 status=-1 只在 hasVerify 为真时产生，因此不会返回 -1（saveDraft 里的 if (pages === -1) return false 是防御性死代码）
  1. 条件：无条件 → await this.collectPages(false)：按 pagesList 逐份采集答案（FormUtils.collectFormAnswers，hasVerify=false、showErrors=false），校验回调统一由本页提示。 → 结果：得到待落库的 pages 结构；由于不校验必填，collectFormAnswers 不会返回 -1，该中止分支在本页不可达（若 getAnswer 抛错则 collectPages 的 Promise 直接 reject，也不会走 -1 分支）。 （`src/views/member/committeeActivity/activityStageFill.vue#L594-L612`, `src/views/member/committeeActivity/activityStageFill.vue#L621-L622`, `src/utils/formUtils.js#L606-L633`）
  2. 条件：仅在 pages !== -1 时 → savingDraft = true 后 POST /admin/stage/instance/task/draft/save，body = { instanceTaskId: this.activeTask.id, remark: String(this.submitRemark || '').trim() || undefined, pages }（提交说明为空则不传，后端按 NULL 落库）；成功后本地回填 this.activeTask.draft = { draftId, remark, saveTime: formatDateTime(new Date()) } 并 editing = { ...editing, recordId: draftId }，非 silent 时 $message.success('草稿已保存')。（`callId`: org__activityStageFill__c004__stageTaskDraftSave） → 结果：左侧清单立即出现「草稿 · MM-DD HH:mm」，后续提交带上该 draftId 即把草稿提升为正式提交；finally 复位 savingDraft。 （`src/views/member/committeeActivity/activityStageFill.vue#L624-L646`, `src/views/member/committeeActivity/activityStageFill.vue#L37`）

### 清空草稿并重新填写这一份（`flow_clear_draft`）
- **触发入口**：`底部「清空重填」` / `@click="clearDraft"`（`src/views/member/committeeActivity/activityStageFill.vue#L147`, `src/views/member/committeeActivity/activityStageFill.vue#L650-L661`）
- **前置条件**：底部按钮区仅在 editing.mode !== 'view' 时渲染，「清空重填」再受 v-if="isDraftEditing"（!!activeTask?.draft && String(activeTask.draft.draftId) === String(editing.recordId)）；clearDraft 首行 if (!this.activeTask?.draft) return；二次确认「确定清空当前草稿并重新填写吗？已保存的草稿内容将丢失。」（type: warning）
  1. 条件：仅在确认弹窗点击「确定」后 → await this.$confirm(...)；POST /admin/stage/instance/task/draft/delete，body = { instanceTaskId: this.activeTask.id }；成功后 this.activeTask.draft = null、$message.success('已清空')，再 await this.startNewPortion(this.activeTask, true) 重新装载空白表单。（`callId`: org__activityStageFill__c005__stageTaskDraftDelete） → 结果：该任务唯一的一份草稿被删除，左侧「草稿」提示消失，右侧回到空白的新填一份（份号 = 已交份数 + 1）。 （`src/views/member/committeeActivity/activityStageFill.vue#L650-L661`）

### 提交当前表单（`flow_submit`）
- **触发入口**：`底部「提交」` / `@click="submitTask"（带 v-prevent-re-click，按钮 :loading="submitting"）`（`src/views/member/committeeActivity/activityStageFill.vue#L149`, `src/views/member/committeeActivity/activityStageFill.vue#L664-L692`）
- **前置条件**：底部按钮区仅在 editing.mode !== 'view' 时渲染；submitTask 首行 if (!this.activeTask) return；collectPages(true) 按现有规则校验必填，返回 -1 时中止且不提交
  1. 条件：无条件 → await this.collectPages(true)：采集并校验答案；校验失败时 onValidationError 先把 activePageName 切到出错页签、$message.warning(message || '请完善表单必填项')，再在 $nextTick 中通过 formRef.showErrorAndScroll(fieldPositionIndex) 滚动到出错字段并标红（隐藏页签里滚动无效）。 → 结果：校验通过得到 pages；不通过则停在当前表单并定位到第一个出错字段。 （`src/views/member/committeeActivity/activityStageFill.vue#L594-L612`, `src/views/member/committeeActivity/activityStageFill.vue#L666-L667`）
  2. 条件：仅在 !XhyUtils.isIdEmpty(this.editing.recordId) && this.editing.mode !== 'view' 成立时追加 recordId → submitParams = { instanceTaskId: this.activeTask.id, remark: String(this.submitRemark || '').trim() || undefined, pages }；满足上述条件时再补 submitParams.recordId = this.editing.recordId（编辑草稿提升为正式提交 / 重提被退回的那一份）；新填一份不带 recordId，表示新增一份。 → 结果：组装出区分「新增一份」与「复用原份」的提交参数。 （`src/views/member/committeeActivity/activityStageFill.vue#L669-L678`）
  3. 条件：无条件 → submitting = true 后 POST /admin/stage/instance/task/submit；成功后 seq = Number(result?.seq) || this.editing.seq || 1，$message.success(`已提交第 ${seq} 份，等待确认`)，再 await refreshAfterSubmit()（重新 loadTasks 并把 activeTaskId 重新指向新对象）与 await afterSubmit(isMulti, seq)。（`callId`: org__activityStageFill__c006__stageTaskSubmit, org__activityStageFill__c003__stageInstanceTaskList） → 结果：本份提交成功，左侧清单的份数/状态/草稿信息按后端最新数据刷新；finally 复位 submitting。 （`src/views/member/committeeActivity/activityStageFill.vue#L680-L702`）
  4. 条件：仅在 isMulti 为真（activeTask.multiAble）时 → 弹 $confirm(`已提交第 ${seq} 份`, '提交成功')：选「继续填下一份」→ 取当前任务后 startNewPortion(task, true) 留在本任务连续录入；选「下一张表单」（cancel）→ 继续走 goNextFillable；右上角关闭（action === 'close'）→ 直接 return 停留在当前页。 → 结果：可多份任务提交后可按用户选择继续在同一任务下再填一份。 （`src/views/member/committeeActivity/activityStageFill.vue#L709-L728`）
  5. 条件：单份任务直接执行；多份任务在未选「继续填下一份」时执行 → await this.goNextFillable()：先在本任务之后的任务里找第一张 needsFill(task)，找不到再从当前位置之前找；命中则 onSelectTask(next, true) 跳过去；都没有则 $message.success('本阶段表单已全部提交')，并把当前任务以只读态重新装载，避免停留在已提交表单上还能重复点「提交」。 → 结果：自动前进到下一张待填表单；全部交完时给出「本阶段表单已全部提交」并转只读。 （`src/views/member/committeeActivity/activityStageFill.vue#L730-L747`）

### 返回活动台账（`flow_return_back`）
- **触发入口**：`页头「返回」（text 按钮，icon el-icon-arrow-left）` / `@click="returnBack"`（`src/views/member/committeeActivity/activityStageFill.vue#L6`, `src/views/member/committeeActivity/activityStageFill.vue#L846-L853`）
- **前置条件**：无额外守卫，仅在下方按 query.activityId 是否存在分流
  1. 条件：仅在 this.$route.query.activityId 为真时 → this.$router.push({ path: '/org/activityLedgerDetail', query: { activityId: this.$route.query.activityId } })。 → 结果：回到「台账详情」页并保持定位在同一活动。 （`src/views/member/committeeActivity/activityStageFill.vue#L847-L850`）
  2. 条件：仅在 this.$route.query.activityId 为空时 → this.$router.push({ path: '/org/activityLedger' })。 → 结果：退回「活动台账」列表页（不带任何查询参数）。 （`src/views/member/committeeActivity/activityStageFill.vue#L851-L852`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__activityStageFill__c001__committeeActivityDetail` | loadActivity | `GET /admin/committeeActivity/detail` | `a604b4e6dde8020bad3764145096cfad17031b2a2697a2c1a584be2ca9f25753` | if (XhyUtils.isIdEmpty(this.activityId)) return | `src/views/member/committeeActivity/activityStageFill.vue#L374` |
| `org__activityStageFill__c002__stageInstanceDetail` | loadStageInfo | `GET /admin/stage/instance/detail` | `61df8d72a531378ae559be6f2ad06118f48b4adb9f471943bfe1b9fd9c11d748` | - | `src/views/member/committeeActivity/activityStageFill.vue#L384` |
| `org__activityStageFill__c003__stageInstanceTaskList` | loadTasks | `GET /admin/stage/instance/stageTaskList` | `643fe26537f907563cab5e68455c248f23c3d63c3b136be4eaa414aa3b2f6be3` | if (XhyUtils.isIdEmpty(this.instanceStageId)) { this.tasks = [] return } | `src/views/member/committeeActivity/activityStageFill.vue#L403` |
| `org__activityStageFill__c004__stageTaskDraftSave` | 保存草稿 | `POST /admin/stage/instance/task/draft/save` | `1670880da1fae50f79a3dc92519b036cdd7ccce35b4b0bec72f618c23ee2419e` | if (!this.activeTask) return false ; if (pages === -1) return false | `src/views/member/committeeActivity/activityStageFill.vue#L626-L631` |
| `org__activityStageFill__c005__stageTaskDraftDelete` | 清空重填 | `POST /admin/stage/instance/task/draft/delete` | `2877487dc9da0253f52db6308c4005af5d7e0f24a6f3ae95487e01d39fb6c6d9` | if (!this.activeTask?.draft) return | `src/views/member/committeeActivity/activityStageFill.vue#L654` |
| `org__activityStageFill__c006__stageTaskSubmit` | 提交 | `POST /admin/stage/instance/task/submit` | `428f0ea781fa8b5178466c7bd17017a336ba5becccb39fefb2b2f587f4538d82` | - | `src/views/member/committeeActivity/activityStageFill.vue#L682` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `org__activityLedgerDetail`（参数：activityId，`src/views/member/committeeActivity/activityStageFill.vue#L849`）
  - `push` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/activityStageFill.vue#L852`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__formList`：右列表单由共享组件 form-list 承担渲染与答案采集：页面按 :form-id / :form-list-data / :record-id / :disabled（editing.mode === 'view'）/ openFlex / showSubForm / show-tip 传参，并把 formLoadToken 拼进 :key 强制重建；答案采集与定位出错字段通过 $refs[`fillFormRef-${fieldId}`] 取实例（单页为实例、页签内为数组，用 Array.isArray 兼容）。（`src/views/member/committeeActivity/activityStageFill.vue#L89-L122`, `src/views/member/committeeActivity/activityStageFill.vue#L576-L592`）
- **[api_mutation]** `/admin/stage/instance/task/draft/save`：覆盖式保存当前任务唯一的一份草稿（一个任务只有一份草稿，草稿不占份、不计入份数），成功后本地回填 draft 信息并更新 editing.recordId。（`src/views/member/committeeActivity/activityStageFill.vue#L624-L646`）
- **[api_mutation]** `/admin/stage/instance/task/draft/delete`：清空重填时删除当前任务的草稿，随后以空白表单重新开始这一份。（`src/views/member/committeeActivity/activityStageFill.vue#L650-L661`）
- **[api_mutation]** `/admin/stage/instance/task/submit`：提交当前表单：带 editing.recordId 表示提升草稿或重提被退回的那一份，不带则表示新增一份；成功后重拉任务清单并根据是否可多份决定下一步去向。（`src/views/member/committeeActivity/activityStageFill.vue#L680-L702`）
- **[route_navigation]** `org__activityLedgerDetail`：「返回」按钮在 query.activityId 存在时 push 到 /org/activityLedgerDetail 并带 activityId。（`src/views/member/committeeActivity/activityStageFill.vue#L847-L850`）
- **[route_navigation]** `org__activityLedger`：「返回」按钮在无 activityId 时 push 到 /org/activityLedger 活动台账列表。（`src/views/member/committeeActivity/activityStageFill.vue#L851-L852`）

- **边界/异常**：URL 缺少 instanceId（XhyUtils.isIdEmpty(this.instanceId) 为真） → created 中 $message.warning('缺少活动阶段信息，请从活动详情进入') 后直接 return，不进入 init()，阶段实例详情、活动详情、任务清单、表单页请求全部不发起，页面停在初始空态（左侧「本阶段暂无表单」）。（`src/views/member/committeeActivity/activityStageFill.vue#L346-L354`, `src/views/member/committeeActivity/activityStageFill.vue#L59-L61`）
- **边界/异常**：URL 未带 activityId → loadActivity 首行 if (XhyUtils.isIdEmpty(this.activityId)) return，不请求 /admin/committeeActivity/detail；顶部标题回落为「填写阶段表单」，「返回」改跳 /org/activityLedger。（`src/views/member/committeeActivity/activityStageFill.vue#L370-L373`, `src/views/member/committeeActivity/activityStageFill.vue#L7`, `src/views/member/committeeActivity/activityStageFill.vue#L851-L852`）
- **边界/异常**：/admin/stage/instance/detail 失败或出参中没有匹配当前阶段的 stages → catch 只 console.error('阶段信息加载失败：', error)，instanceStageId 保持空串；随后 loadTasks 因 XhyUtils.isIdEmpty(this.instanceStageId) 直接令 tasks = []（不发请求），左侧提示「本阶段暂无表单」。（`src/views/member/committeeActivity/activityStageFill.vue#L381-L394`, `src/views/member/committeeActivity/activityStageFill.vue#L397-L401`）
- **边界/异常**：/admin/stage/instance/stageTaskList 抛错 → console.error('阶段任务加载失败：', error)，tasks = [] 且 tasksLoadFailed = true，左侧空态显示「阶段表单加载失败，请刷新页面重试」（用于区分接口失败与确实没有表单）。（`src/views/member/committeeActivity/activityStageFill.vue#L402-L411`, `src/views/member/committeeActivity/activityStageFill.vue#L59-L61`）
- **边界/异常**：任务对应的表单未配置字段（所有页 getPageFirstFields(page).length 都为 0） → loadFormPages 后 $message.warning(isHqIdentity ? '该任务表单尚未配置字段，请联系管理员配置' : '请先配置表单字段后再提交')（isHqIdentity = branchIdMixin === 0），右侧显示「该表单尚未配置字段，请联系管理员配置后再填写」。（`src/views/member/committeeActivity/activityStageFill.vue#L560-L563`, `src/views/member/committeeActivity/activityStageFill.vue#L124-L126`）
- **边界/异常**：保存草稿失败（/admin/stage/instance/task/draft/save 抛错） → catch 只 console.error('保存草稿失败：', error) 并返回 false，finally 复位 savingDraft，不弹成功提示；若本次保存来自切换表单的未保存提醒，则提示「草稿保存失败，已留在当前表单，请重试或先复制内容」并阻止切换。（`src/views/member/committeeActivity/activityStageFill.vue#L641-L646`, `src/views/member/committeeActivity/activityStageFill.vue#L521-L526`）
- **边界/异常**：提交失败（/admin/stage/instance/task/submit 抛错） → catch 只 console.error('提交任务失败：', error)，finally 复位 submitting；不重拉任务清单、不前进到下一张表单，停留在当前表单。（`src/views/member/committeeActivity/activityStageFill.vue#L687-L691`）
- **边界/异常**：清空重填的二次确认被取消或右上角关闭（error 为 'cancel' / 'close'） → 静默返回，不调用 /admin/stage/instance/task/draft/delete，草稿与当前表单内容保持不变；仅其它异常才 console.error('清空草稿失败：', error)。（`src/views/member/committeeActivity/activityStageFill.vue#L658-L660`）
- **边界/异常**：多份任务提交成功后，在「已提交第 N 份」弹窗点右上角关闭（action === 'close'） → afterSubmit 直接 return，停留在当前任务，不自动 startNewPortion 也不跳下一张表单，由用户自行在左侧清单切换。（`src/views/member/committeeActivity/activityStageFill.vue#L709-L726`）
- **边界/异常**：提交成功后本阶段已没有 needsFill(task)（无草稿、状态不是未提交/已退回）的表单 → $message.success('本阶段表单已全部提交')，并把当前任务重新以只读态装载（onSelectTask(current, true)），避免停留在一张已提交表单上还能再点「提交」。（`src/views/member/committeeActivity/activityStageFill.vue#L731-L747`）
- **边界/异常**：form-list 的 $refs 形态在两处分支不同（单页分支不在 v-for 内，为组件实例；页签分支在 v-for 内，为数组） → getFormRefByFieldId 用 Array.isArray(ref) ? ref[0] : ref 兼容两种形态；只写 [0] 会在单页时取到 undefined，表现为「提交成功但答案全空」（采集不到组件，必填校验也一并被跳过）。（`src/views/member/committeeActivity/activityStageFill.vue#L576-L592`）
- **边界/异常**：点击的正是当前已选中的任务项（task.id === this.activeTaskId） → onSelectTask / startNewPortion 的未保存提醒条件中含 task.id !== this.activeTaskId，因此重复点当前项不会弹「切换后未保存的内容会丢失」确认框。（`src/views/member/committeeActivity/activityStageFill.vue#L461`, `src/views/member/committeeActivity/activityStageFill.vue#L491`）
- **边界/异常**：失败态与空态的文案区分（tasks 为空时） → v-if="!tasks.length && !pageLoading" 时才显示空态，并按 tasksLoadFailed 分别显示「阶段表单加载失败，请刷新页面重试」与「本阶段暂无表单」，避免把接口失败误读成没有表单。（`src/views/member/committeeActivity/activityStageFill.vue#L59-L61`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：右侧表单的字段渲染、答案双向绑定、子表单（showSubForm）与页面内必填校验规则由共享组件 form-list（src/components/xhyForm/formList.vue，内部含 19 处接口调用）实现；本页只通过 :form-id / :form-list-data / :record-id / :disabled 传参，并通过 $refs 调用 showErrorAndScroll，组件内部逻辑未在本页切片中展开。（`src/views/member/committeeActivity/activityStageFill.vue#L89-L122`, `src/views/member/committeeActivity/activityStageFill.vue#L576-L592`）
- **[untraceable_response_transform]**（`refId=None`）：表单页结构与答案由 FormUtils.getFormPageList 内部发起 GET /admin/form/pageWithAnswer 取得，再经 FormUtils.handleFormPage 做页面/字段答案归一化（多份页面 multiActive、缺失 id 用 webId 兜底等）；该请求与响应转换在 src/utils/formUtils.js 中完成，未登记在本页契约的 6 条 apiCalls 内，故不在 coveredCallIds 中体现。（`src/utils/formUtils.js#L129-L166`, `src/views/member/committeeActivity/activityStageFill.vue#L545-L564`）
- **[runtime_dependent]**（`refId=None`）：任务状态（TASK_STATUS_META 的 0 未提交 / 1 待确认 / 2 已确认 / 3 已退回）、required、multiAble、records[].seq/status 与 draft 是否存在均由后端 /admin/stage/instance/stageTaskList 下发决定；前端只按这些字段决定可编辑态（needsFill / canOperate）与份号文案，实际能否提交仍以后端校验为准。（`src/views/member/committeeActivity/activityStageFill.vue#L182-L202`, `src/views/member/committeeActivity/activityStageFill.vue#L447-L453`）
