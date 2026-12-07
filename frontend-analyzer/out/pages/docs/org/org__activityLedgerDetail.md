# `/org/activityLedgerDetail` — 机构管理 > 台账详情

- **`pageId`**：`org__activityLedgerDetail` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/committeeActivity/activityDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1066-L1075`

## 一、页面概览

「台账详情」页（/org/activityLedgerDetail，路由名 activityLedgerDetail）是机构管理域下专委会活动台账的单条明细页：上方为活动业务信息卡片，中部为阶段进度时间线与当前（或所选）阶段的任务清单，下部为「活动总览」（表单记录 / 申请汇总两个 tab）与分页的「操作流水」。左侧菜单显隐由后端返回的 res.path 经 permission.js 重算决定（静态路由 meta.hidden: true 会被覆盖），但不限制已登录用户按 URL 直达，也无 meta.adminPerm 级别拦截。初始化按源码真实顺序串行拉取 /admin/committeeActivity/detail、阶段流实例与阶段任务清单，随后非 await 并发拉取差异预览、提交记录与操作流水；交互侧支持填写本阶段表单、总会推进/回退/完成归档与逐份确认退回、同步未走到阶段、补充材料新增/配置字段/删除。核心能力委托共享组件 stage-timeline、stage-task-table 与 stage-action-dialogs，跨页流转至 org__activityStageFill、form__setFormField、activitySet__ChamberActivityEdit 与 org__activityCreate。

## 二、四层权限与入口约束

- **访问入口**：上游入口为「机构管理 -> 活动台账」列表行点击（src/views/member/committeeActivity/activityRecordList.vue#L341）、阶段表单填写页返回（src/views/member/committeeActivity/activityStageFill.vue#L849）与创建活动页完成后的 replace（src/views/member/committeeActivity/activityCreate.vue#L576），均跳转 /org/activityLedgerDetail?activityId=<活动ID>；左侧导航「机构管理 -> 台账详情」在后端下发该路径时可见。
- **URL 参数**：activityId=专委会活动（台账）ID，源码取值为 `this.activityId = this.$route.query.activityId || ''`（activityDetail.vue#L554）；取空值时仅提示「缺少活动参数」并 return，不加载任何数据，也不作为路由 params 读取。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/activityLedgerDetail`） · 静态隐藏：`True`
- 路由声明在 asyncRouterMap 的「机构管理」分组下，静态 meta 为 { title: '台账详情', hidden: true }，未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏覆盖名单内（hardcodedHiddenOverrides 为空）。
- 静态 hidden 不生效：permission.js 的 getAddRoute 按 `child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)`（第 42–44 行）用后端返回的 res.path 重算——后端下发 /org/activityLedgerDetail 时左侧菜单显示，未下发时隐藏。
- 该重算只影响左侧导航展示，不参与路由注册与 URL 直达判定；父级「机构管理」的 hidden 由子项聚合（`if (!child.meta.hidden) hidden = false`），本页未下发且该分组无其他可见子项时整组隐藏。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- isWhiteList: false，/org/activityLedgerDetail 未列入 whiteList 白名单；requiresLogin 为真，缺少 shId / adminId / Authorization 时 beforeEach 会重定向到 /login（permission.js 第 158–168 行）。
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 `to.matched[].meta.adminPerm` 拦截直达（命中 adminPerm 且级别不足才 replace 到 /dashboard/home）；本路由无 meta.adminPerm，故不做管理员级别拦截，也不依据后端菜单路径拦截 URL 直达（blocksDirectUrlByBackendMenu: false），physicalRoutePruningGates 为空。

### 2.3 页内控件门控（`uiElementGuards`）
- 整页主体包在 `<template v-if="activity.id">` 内：详情接口回填 activity.id 后才渲染业务信息、阶段进度、活动总览与操作流水；`v-else-if="!loading"` 时渲染空态「活动不存在或已被删除」。
- 「填写本阶段表单」按钮 v-if="canFillStage"，判据 `!this.isHq && !this.isFinished && this.isActiveStageCurrent && Number(this.instance.state) === 1`（分支机构身份 + 进行中 + 当前查看的正是实例当前阶段）。
- 「完成归档」「推进阶段」「回退阶段」同处 `<template v-if="isHq && !isFinished">`：其中「完成归档」v-if="isLastStage"、「推进阶段」为 v-else、「回退阶段」:disabled="!canRollback"（canRollback = currentStageIndex > 0）；isHq 即 branchIdMixin === 0，isFinished 即 Number(this.instance.state) === 2。
- 差异提示条 el-alert v-if="showSyncAlert"（`this.isHq && !this.isFinished && this.syncPreview?.syncable === true`）；「明细/收起」按钮 v-if="syncDetailList.length"，明细区 v-show="syncDetailVisible"。
- 「关联活动」区块 v-if="activity.activityId"（尚未创建关联活动时不展示该行，避免无效跳转）；「已归档」el-tag v-if="isFinished"；`!isActiveStageCurrent` 时显示 el-tag「非当前阶段，仅可查看」。
- 活动总览「表单记录」「申请汇总」两处的「确认」「退回」受 v-if="canAuditRecord(row)" / v-if="canAuditRecord(record)" 控制，判据 `this.isHq && !this.isFinished && Number(row?.status) === STAGE_TASK_STATUS.WAIT_CONFIRM`（=1）；申请汇总行内单份（`Number(row.recordCount) <= 1`）显示「查看」，多份显示「展开（N 份）/ 收起」。
- 任务清单（stage-task-table）内按钮分级：`v-if="canSubmit(row)"` 的填写/继续填写、`v-if="canConfirmInMainRow(row)"`（= canConfirm && !hasMultipleRecords(task) && !!task?.pendingRecord）的确认/退回、`v-if="canManageSupplement(row)"` 的配置字段/删除、`v-if="canSupplement"` 的「+ 补充材料」。
- 推进弹窗是否出现「同时智能创建活动」勾选由 `:can-smart-create="canSmartCreate"` 传入，判据 `this.isHq && this.currentStageIndex === 0 && XhyUtils.isIdEmpty(this.activity.activityId)`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 10 条 xhy-api 后端接口契约（详情、阶段实例/任务/日志、同步预览与执行、提交记录、补充材料增删、完成归档），全部经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId，并附加 MD5 签名与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（若 `XhyUtils.isIdEmpty(this.activityId)` 成立，即 `$route.query.activityId` 为空，则先 `$message.warning('缺少活动参数')` 并 return，不再发起任何请求） → created 中从 `this.$route.query.activityId` 取活动 ID 后调用 `loadDetail()`：先置 `this.loading = true`，首个 `await` 请求 `committeeActivityDetail({ activityId: this.activityId })` 拉取台账详情，回填 `this.activity = data?.activity || {}` 以及内联的 `data?.stageInstance.instance` / `.stages`。（覆盖 `callId`: org__activityLedgerDetail__c001__committeeActivityDetail）；结果：活动业务信息区（活动名称/所属主题/所属专委会/关联活动/活动类型/起止时间/活动地点/预计规模/负责人/发起人/发起时间）与阶段进度条基础数据就绪；数据中是否内联阶段流实例决定下一步是否补拉实例详情。 （证据：`src/views/member/committeeActivity/activityDetail.vue#L553-L561`, `src/views/member/committeeActivity/activityDetail.vue#L565-L577`）
2. **[created]** 条件：仅当详情接口返回的 `data?.stageInstance?.instance` 为空、走 `else` 分支 `await this.loadStageInstance(stageInstance?.instanceId)`，且 loadStageInstance 内 `XhyUtils.isIdEmpty(targetId)` 不成立（`targetId = instanceId || this.activity?.stageInstanceId`） → 串行 await 调用 `stageInstanceDetail({ instanceId: targetId })`，用返回值覆盖 `this.instance = data?.instance || {}` 与 `this.stages = data?.stages || []`；异常仅 `console.error('阶段流实例加载失败：', error)`，不向用户弹错。（覆盖 `callId`: org__activityLedgerDetail__c002__stageInstanceDetail）；结果：补齐阶段流实例与阶段列表（或保持空对象/空数组），供阶段时间线、当前阶段下标与推进/回退/归档判据（currentStageIndex、isLastStage、canRollback）使用。 （证据：`src/views/member/committeeActivity/activityDetail.vue#L570-L577`, `src/views/member/committeeActivity/activityDetail.vue#L598-L609`）
3. **[created]** 条件：无条件执行到此处；`loadTasks(this.activeStageId)` 内部再判：`XhyUtils.isIdEmpty(instanceStageId)` 成立则 return，`this.taskCache[instanceStageId]` 已缓存也 return。首屏时 activeStageId 为空会先被置为 `currentStageId`、且 `this.taskCache = {}` 刚被清空；在正常取到阶段流实例（instanceId 与 currentStageId 均非空）时必定发起一次请求，若实例为空则 fetchTasks 因 id 为空直接返回 []、不发请求 → `await this.loadTasks(this.activeStageId)` → `fetchTasks(instanceStageId)`，其入口先判 `XhyUtils.isIdEmpty(this.instanceId) || XhyUtils.isIdEmpty(instanceStageId)` 则返回 `[]`，否则调用 `stageInstanceTaskList({ instanceId: this.instanceId, instanceStageId })`，结果用 `this.$set(this.taskCache, instanceStageId, list)` 写入按阶段缓存。（覆盖 `callId`: org__activityLedgerDetail__c003__stageInstanceTaskList）；结果：当前阶段任务清单渲染进任务表格组件（含必填/补充材料标签、逐份记录展开、填写/确认/退回/补充材料入口），请求期间由 taskLoading 控制局部 loading。 （证据：`src/views/member/committeeActivity/activityDetail.vue#L579-L581`, `src/views/member/committeeActivity/activityDetail.vue#L616-L621`, `src/views/member/committeeActivity/activityDetail.vue#L627-L641`）
4. **[created]** 条件：无条件：`loadDetail` 在 `await loadTasks` 之后按源码顺序同步发起三个非 await 请求（源码顺序即 loadSyncPreview → loadRecords → loadLogs，无 await 阻塞、异步并发完成），三者各自内部另有前置判据 → 依次调用 `this.loadSyncPreview()`（`!this.showSyncEntry || XhyUtils.isIdEmpty(this.instanceId)` 成立时把 `syncPreview` 置 null 直接返回，否则请求 `stageSyncPreview({ instanceId })`）、`this.loadRecords()`（以 `{ instanceId: this.instanceId }` 请求 `stageInstanceRecords`，兼容数组与 `{list}` 两种响应承载，并用 `item.id ?? item.recordId` 兜底记录主键）、`this.loadLogs()`（`XhyUtils.isIdEmpty(this.instanceId)` 成立时直接 return，否则请求 `stageLogList({ instanceId, page: this.logPage, size: this.logSize })`）。（覆盖 `callId`: org__activityLedgerDetail__c005__stageSyncPreview, org__activityLedgerDetail__c007__stageInstanceRecords, org__activityLedgerDetail__c004__stageLogList）；结果：「阶段配置差异」提示条（仅总会且未归档、后端返回 syncable === true 时出现）的摘要与明细数据、活动总览两个 tab 共用的提交记录、操作流水首页（每页 10 条、含总数）三块异步填充；任一失败只在各自方法内 console.error，不打断详情主流程，页面 loading 由首个 await 链结束后的 finally 关闭。 （证据：`src/views/member/committeeActivity/activityDetail.vue#L582-L586`, `src/views/member/committeeActivity/activityDetail.vue#L663-L675`, `src/views/member/committeeActivity/activityDetail.vue#L770-L782`, `src/views/member/committeeActivity/activityDetail.vue#L644-L657`）

## 四、用户核心交互流

### 点击阶段进度时间线切换查看的阶段（`flow_switch_stage`）
- **触发入口**：`阶段进度时间线（stage-timeline）节点` / `@stage-click="onStageClick"`（`src/views/member/committeeActivity/activityDetail.vue#L103-L108`）
- **前置条件**：activity.id 非空（阶段卡片在 `<template v-if="activity.id">` 内渲染）；时间线再次点击已选中的节点会抛空串，用于回落到实例当前阶段
  1. 条件：无条件（StageTimeline 的 onNodeClick 对已选中节点抛 `''`；本页未传 show-all，不渲染「全部」节点，onAllClick 在本页不可达） → `onStageClick(stageId)` 执行 `this.activeStageId = stageId || this.currentStageId`（空串回落到实例当前阶段），随即 `this.loadTasks(this.activeStageId)`：该阶段已缓存（`this.taskCache[instanceStageId]` 存在）则直接跳过，未缓存才 `fetchTasks` → `stageInstanceTaskList({ instanceId, instanceStageId })` 并写入缓存。（`callId`: org__activityLedgerDetail__c003__stageInstanceTaskList） → 结果：任务清单切换到所选阶段的任务（切换已看过的阶段不再重复请求），阶段名与「必填 X/Y」随 activeStage 重算；若所选不是实例当前阶段，显示「非当前阶段，仅可查看」且「填写本阶段表单」入口消失。 （`src/views/member/committeeActivity/activityDetail.vue#L103-L116`, `src/views/member/committeeActivity/activityDetail.vue#L750-L754`, `src/views/member/committeeActivity/activityDetail.vue#L627-L641`, `src/components/stageFlow/StageTimeline.vue#L193-L201`, `src/components/stageFlow/StageTimeline.vue#L3-L8`）

### 进入阶段表单填写页（整页填写 / 行内填写 / 被退回份重提）（`flow_stage_fill`）
- **触发入口**：`「填写本阶段表单」按钮；任务行「填写 / 继续填写」与展开行「重提」` / `@click="goStageFill" / @submit="onSubmitTask" / @resubmit="onResubmitTask"`（`src/views/member/committeeActivity/activityDetail.vue#L61-L67`, `src/views/member/committeeActivity/activityDetail.vue#L124-L125`, `src/components/stageFlow/StageTaskTable.vue#L171-L173`）
- **前置条件**：整页入口按钮 v-if="canFillStage"：`!this.isHq && !this.isFinished && this.isActiveStageCurrent && Number(this.instance.state) === 1`（分支机构身份、活动进行中、查看的正是当前阶段）；行内入口由任务表格按 `v-if="canSubmit(row)"` 与 `v-if="canResubmitRecord(row, scope.row)"` 分别控制显隐
  1. 条件：仅当 `XhyUtils.isIdEmpty(this.instanceId)` 不成立（否则 `$message.warning('阶段流信息有误，请刷新后重试')` 并 return，不跳转） → `goStageFill(task?, record?)` 组装 `query = { instanceId: this.instanceId, activityId: this.activityId }`；`!XhyUtils.isIdEmpty(task?.id)` 时补 `taskId`，`!XhyUtils.isIdEmpty(record?.id)` 时补 `recordId`，再 `this.$router.push({ path: '/org/activityStageFill', query })`。整页按钮直接 `goStageFill()`；行内填写走 `onSubmitTask(task)` → `goStageFill(task)`；重提走 `onResubmitTask(task, record)` → `goStageFill(task, record)`。 → 结果：跳转至阶段表单填写页（org__activityStageFill），携带 instanceId / activityId，按行进入时再携带 taskId / recordId 以定位初始表单或直接进入该份重提。 （`src/views/member/committeeActivity/activityDetail.vue#L942-L965`, `src/views/member/committeeActivity/activityDetail.vue#L967-L974`）

### 总会推进阶段（可同时智能创建活动）（`flow_advance`）
- **触发入口**：`「推进阶段」` / `@click="openAdvance"`（`src/views/member/committeeActivity/activityDetail.vue#L70`）
- **前置条件**：位于 `<template v-if="isHq && !isFinished">` 内且为 `v-else` 分支，即当前阶段不是最后一个阶段（isLastStage 为假）；isHq 即 `this.branchIdMixin === 0`（branchIdMixin 由 src/common/mixin.js 从 localStorage branchId 读入），isFinished 即 `Number(this.instance.state) === 2`
  1. 条件：无条件（`getCurrentStageTasks` 内 `this.taskCache[this.currentStageId]` 命中时直接复用缓存，不请求） → `await this.getCurrentStageTasks()`：命中缓存直接返回，否则 `fetchTasks(this.currentStageId)` 现取且不写缓存，用于计算推进判据。（`callId`: org__activityLedgerDetail__c003__stageInstanceTaskList） → 结果：得到当前阶段任务清单，为缺口任务与必填完成度统计提供数据。 （`src/views/member/committeeActivity/activityDetail.vue#L895-L908`, `src/views/member/committeeActivity/activityDetail.vue#L911-L913`）
  2. 条件：无条件 → 按 `Number(task?.required) === 1 && Number(task?.status) !== 2` 过滤出缺口任务的 taskName，统计 `requiredDone`（required===1 且 status===2）与 `requiredTotal`（required===1），取 `this.stages[this.currentStageIndex + 1] || {}` 作为下一阶段，然后调用 `this.$refs.stageActionDialogs?.openAdvance({ instanceId, stageName: this.activeStageNameOfCurrent(), nextStageName, gapTasks, requiredDone, requiredTotal })`。 → 结果：打开共享弹窗组件中的「推进阶段」弹窗，展示「当前阶段 → 下一阶段」、缺口任务清单与必填完成度；真正的推进请求（stageAdvance）由该组件内部发起，不在本页 apiCalls 中。 （`src/views/member/committeeActivity/activityDetail.vue#L910-L926`, `src/views/member/committeeActivity/activityDetail.vue#L928-L931`, `src/views/member/committeeActivity/activityDetail.vue#L294-L298`）
  3. 条件：仅当弹窗 emit 的 success 事件被触发（`@success="onActionSuccess"`），且 `payload?.action === 'advance'` → `onActionSuccess(payload)`：因 `payload?.action === 'advance' || payload?.action === 'rollback'` 成立，先清空 `this.activeStageId`（视图跟随新的当前阶段），再 `await this.loadDetail()` 整页重载（重放第 1~4 步的请求，含 taskCache 清空）；随后 `payload?.action === 'advance' && payload?.smartCreate` 时调用 `goCreateActivity()`：若 `!XhyUtils.isIdEmpty(this.activity?.activityId)` 则 `$message.info('该申请已创建活动，无需重复创建')` 不跳转，否则 `this.$router.push({ path: '/org/activityCreate', query: { activityId: this.activityId } })`。 → 结果：阶段推进到下一阶段后页面整页刷新（阶段条、任务清单、差异预览、活动总览与流水同步更新）；若勾选了「同时智能创建活动」则跳转创建活动页（AI 生成失败也可在目标页手填）。 （`src/views/member/committeeActivity/activityDetail.vue#L1068-L1081`, `src/views/member/committeeActivity/activityDetail.vue#L1091-L1100`）

### 总会回退阶段（`flow_rollback`）
- **触发入口**：`「回退阶段」` / `@click="openRollback"`（`src/views/member/committeeActivity/activityDetail.vue#L71`）
- **前置条件**：位于 `<template v-if="isHq && !isFinished">` 内，即总会身份且活动未归档；按钮 :disabled="!canRollback"，canRollback = `this.currentStageIndex > 0`，处于第一个阶段时按钮可见但被禁用
  1. 条件：无条件（禁用态下不触发点击） → `openRollback()` 取 `const prevStage = this.stages[this.currentStageIndex - 1] || {}`，调用 `this.$refs.stageActionDialogs?.openRollback({ instanceId: this.instanceId, nextStageName: prevStage.stageName || '' })` 打开共享弹窗组件中的回退弹窗。 → 结果：打开「回退阶段」弹窗并展示回退目标阶段名；实际回退请求（stageRollback）由组件内部发起，不在本页 apiCalls 中。 （`src/views/member/committeeActivity/activityDetail.vue#L933-L940`, `src/views/member/committeeActivity/activityDetail.vue#L294-L298`）
  2. 条件：仅当弹窗 emit success 且 `payload?.action === 'rollback'` → `onActionSuccess` 中命中 advance/rollback 分支，先清空 activeStageId 再 `await this.loadDetail()` 整页重载。 → 结果：回退生效后阶段条与当前阶段、任务清单、活动总览与流水全部刷新。 （`src/views/member/committeeActivity/activityDetail.vue#L1073-L1077`）

### 同步未走到阶段（阶段配置差异同步）（`flow_sync_stages`）
- **触发入口**：`「同步未走到阶段」` / `@click="syncStages"`（`src/views/member/committeeActivity/activityDetail.vue#L89-L96`）
- **前置条件**：按钮位于 el-alert，整条提示 v-if="showSyncAlert"，即 `this.isHq && !this.isFinished && this.syncPreview?.syncable === true`（仅总会、未归档、后端判定可同步）；按钮带 `:loading="syncLoading"` 与 `v-prevent-re-click`，且方法内 `if (this.syncLoading) return` 双重防重
  1. 条件：无条件（`if (this.syncLoading) return` 为假时继续） → 弹出二次确认：`await this.$confirm('只同步未走到的阶段：已过阶段与当前阶段不变。是否继续？', '同步未走到阶段', { confirmButtonText: '确定同步', cancelButtonText: '取消', type: 'warning' })`；catch 后直接 return（用户取消/关闭不视为异常，不发请求）。 → 结果：确认后置 `this.syncLoading = true` 进入执行；取消则流程终止。 （`src/views/member/committeeActivity/activityDetail.vue#L681-L695`）
  2. 条件：无条件 → `await stageInstanceSync({ instanceId: this.instanceId })` 执行同步；成功后 `$message.success(this.getSyncResultText(data))`（按 addedStages/updatedStages/removedStages/addedTasks/updatedTasks/removedTasks 只列 count > 0 的项，`skippedCount > 0` 时追加「（另有 N 项因已有提交记录未同步）」），置 `syncDetailVisible = false`。（`callId`: org__activityLedgerDetail__c006__stageInstanceSync） → 结果：后端按 ref_stage_id / ref_task_id 对齐把未走到的阶段与任务同步到实例，并回传各变化项计数；成功提示按变化项汇总。 （`src/views/member/committeeActivity/activityDetail.vue#L695-L700`, `src/views/member/committeeActivity/activityDetail.vue#L715-L731`）
  3. 条件：紧接上一步成功后；finally 中无论成败都 `this.syncLoading = false` → `await this.loadDetail()` 整页重载：阶段/任务结构已变，loadDetail 内部清空 taskCache 并重新取详情、任务、差异预览、提交记录与流水；异常分支仅 `console.error('同步未走到阶段失败：', error)`。 → 结果：阶段条与任务清单按同步后的新结构重绘，差异提示条随新的 syncPreview 重新计算（无差异时后端 syncable=false，提示条消失）。 （`src/views/member/committeeActivity/activityDetail.vue#L699-L706`）

### 展开/收起阶段配置差异明细（`flow_sync_detail_toggle`）
- **触发入口**：`「明细 / 收起」` / `@click="syncDetailVisible = !syncDetailVisible"`（`src/views/member/committeeActivity/activityDetail.vue#L86-L88`）
- **前置条件**：位于 showSyncAlert 为真的差异提示条内，且按钮 v-if="syncDetailList.length"（无差异条目时不显示）
  1. 条件：无条件 → 就地取反 `syncDetailVisible`；明细区 `<div v-show="syncDetailVisible">` 内按 syncDetailList 逐条渲染 `${groupName}阶段：…` / `${groupName}任务：…` 文案，分组顺序固定为 add/update/remove（CHANGE_TYPE_ORDER），阶段在前任务在后，纯前端切换、无接口调用。 → 结果：摘要一句 + 明细行的两级展示切换，不重新请求差异预览。 （`src/views/member/committeeActivity/activityDetail.vue#L77-L101`, `src/views/member/committeeActivity/activityDetail.vue#L513-L550`）

### 完成归档（最后一个阶段）（`flow_finish_archive`）
- **触发入口**：`「完成归档」` / `@click="finishActivity"`（`src/views/member/committeeActivity/activityDetail.vue#L69`）
- **前置条件**：位于 `<template v-if="isHq && !isFinished">` 内且 v-if="isLastStage"，即总会身份、活动未归档、当前阶段为最后一个阶段（`this.stages.length > 0 && this.currentStageIndex === this.stages.length - 1`）
  1. 条件：无条件 → `await this.$prompt('请输入完成说明（选填）', '完成归档', { confirmButtonText: '确定', cancelButtonText: '取消', inputPlaceholder: '选填' })` 收集完成说明；用户取消/关闭时 catch 中 `error === 'cancel' || 'close'` 不打印错误、不发请求。 → 结果：拿到可选的完成说明文本（也允许为空）。 （`src/views/member/committeeActivity/activityDetail.vue#L1051-L1059`）
  2. 条件：无条件 → `await stageFinish({ instanceId: this.instanceId, remark: String(value || '').trim() || undefined })`（说明为空时不传 remark 字段），成功后 `$message.success('已完成归档')` 并 `await this.loadDetail()`。（`callId`: org__activityLedgerDetail__c010__stageFinish） → 结果：实例置为已完成（state=2），业务侧显示「已归档」标签；整页重载后「填写本阶段表单」「推进阶段」「回退阶段」「同步未走到阶段」等入口与逐份确认/退回按钮全部隐藏。 （`src/views/member/committeeActivity/activityDetail.vue#L1059-L1066`, `src/views/member/committeeActivity/activityDetail.vue#L9`, `src/views/member/committeeActivity/activityDetail.vue#L396-L399`）

### 新增补充材料（`flow_supplement_add`）
- **触发入口**：`「+ 补充材料」（任务表格页脚）` / `@supplement-add="onSupplementAdd"`（`src/components/stageFlow/StageTaskTable.vue#L199-L201`, `src/views/member/committeeActivity/activityDetail.vue#L129`）
- **前置条件**：页脚 v-if="canSupplement"，判据 `!this.isHq && this.isCurrentStage && !this.activityFinished`（分支机构、当前阶段、活动未归档）
  1. 条件：无条件 → `await this.$prompt('请输入材料名称', '新增补充材料', { confirmButtonText: '确定', cancelButtonText: '取消', inputPlaceholder: '请输入材料名称', inputValidator: input => (String(input || '').trim() ? true : '材料名称不能为空') })` 收集材料名称。 → 结果：拿到材料名称（提交前再做 trim 与长度校验）。 （`src/views/member/committeeActivity/activityDetail.vue#L981-L987`）
  2. 条件：无条件（两种非法输入各自拦截并 return，不发请求） → `const taskName = String(value || '').trim()`；`!taskName` 时 `$message.warning('材料名称不能为空')` 并 return；`taskName.length > 64` 时 `$message.warning('材料名称不能超过 64 个字')` 并 return。 → 结果：仅合法名称进入下一步接口调用。 （`src/views/member/committeeActivity/activityDetail.vue#L989-L997`）
  3. 条件：无条件 → `await stageSupplementAdd({ instanceId: this.instanceId, taskName })`（后端建任务并自动建空表单），成功后 `$message.success('已创建补充材料，请配置表单字段')` 并 `await this.loadDetail()`；catch 中非 cancel/close 才 `console.error('新增补充材料失败：', error)`。（`callId`: org__activityLedgerDetail__c008__stageSupplementAdd） → 结果：任务清单多出一行「补充材料」任务（refTaskId 为空即判为补充材料），并提示去「配置字段」；此处不自动跳字段配置页，便于一次新增多条。 （`src/views/member/committeeActivity/activityDetail.vue#L999-L1004`, `src/components/stageFlow/StageTaskTable.vue#L394-L396`）

### 配置补充材料的表单字段（`flow_supplement_field_config`）
- **触发入口**：`「配置字段」（补充材料行内）` / `@supplement-field-config="onSupplementFieldConfig" → onSupplementFieldConfig(row)`（`src/components/stageFlow/StageTaskTable.vue#L190-L193`, `src/views/member/committeeActivity/activityDetail.vue#L130`）
- **前置条件**：按钮 v-if="canManageSupplement(row)"，判据 `canSupplement && isSupplement(task) && getRecordCount(task) === 0 && Number(task?.status) === 0`（补充材料 + 当前阶段 + 尚无提交记录）
  1. 条件：仅当 `XhyUtils.isIdEmpty(task?.formId)` 不成立（否则 `$message.warning('该补充材料还没有表单，请刷新后重试')` 并 return，不跳转） → `this.$router.push({ path: '/form/setFormField', query: { formId: task.formId, columns: 'required' } })`。 → 结果：跳转字段配置页（form__setFormField），携带 formId 与 columns=required，与阶段配置页 goFieldConfig 同一口径。 （`src/views/member/committeeActivity/activityDetail.vue#L1011-L1018`, `src/views/member/committeeActivity/activityDetail.vue#L1007-L1010`）

### 删除补充材料（`flow_supplement_delete`）
- **触发入口**：`「删除」（补充材料行内）` / `@supplement-delete="onSupplementDelete" → onSupplementDelete(row)`（`src/components/stageFlow/StageTaskTable.vue#L190-L193`, `src/views/member/committeeActivity/activityDetail.vue#L131`）
- **前置条件**：按钮 v-if="canManageSupplement(row)"（补充材料 + 当前阶段 + 无提交记录）；删除会连同该材料的表单一并删除且不可恢复，故必须二次确认
  1. 条件：无条件（用户取消/关闭时 catch 中直接跳过，不发请求） → `await this.$confirm('确定删除补充材料【${task?.taskName || ''}】吗？将同时删除该材料的表单，且不可恢复。', '提示', { type: 'warning' })` 做二次确认。 → 结果：确认后进入删除调用；取消则终止。 （`src/views/member/committeeActivity/activityDetail.vue#L1024-L1026`）
  2. 条件：无条件 → `await stageSupplementDelete({ taskId: task?.id })`，成功后 `$message.success('删除成功')` 并 `await this.loadDetail()`；catch 中非 cancel/close 才 `console.error('删除补充材料失败：', error)`。（`callId`: org__activityLedgerDetail__c009__stageSupplementDelete） → 结果：补充材料任务与其表单被删除，任务清单与活动总览、流水刷新，该行消失。 （`src/views/member/committeeActivity/activityDetail.vue#L1027-L1032`）

### 查看 / 确认 / 退回某一份提交记录（`flow_audit_record`）
- **触发入口**：`「查看」「确认」「退回」（活动总览两处表格行 + 任务清单展开行）` / `@click="openViewRecord(row)" / @click="openConfirmRecord(row)" / @click="openRejectRecord(row)"；任务表格 @view/@confirm/@reject → openViewTask/openConfirmTask/openRejectTask`（`src/views/member/committeeActivity/activityDetail.vue#L165-L173`, `src/views/member/committeeActivity/activityDetail.vue#L216-L224`, `src/views/member/committeeActivity/activityDetail.vue#L126-L128`）
- **前置条件**：「确认」「退回」仅在 v-if="canAuditRecord(row)" 为真时渲染：`this.isHq && !this.isFinished && Number(row?.status) === STAGE_TASK_STATUS.WAIT_CONFIRM`（=1 待确认）；任务清单内另有该组件自身守卫：`canConfirm && Number(scope.row.status) === 1`（展开行逐份）与 `canConfirmInMainRow(row)`（主行单份且有 pendingRecord）；「查看」无条件可见（v-if="activity.id" 的容器内）
  1. 条件：无条件 → 活动总览 `openViewRecord(row)`：先取 `const record = row?.latestRecord || row`（申请汇总多份行取最近一份），再用 `row?.task || this.buildRecordTask(record)` 兜底构造弹窗所需 task（`{ id: record?.instanceTaskId, taskName, formId, multiAble, records }`），调用 `this.$refs.stageActionDialogs?.openViewForm({ task, record })`；任务清单 `openViewTask(task, record)` 则取 `const target = record || (task?.records || [])[0]` 后调用 `openViewForm({ task, record: target })`，两条路径都打开只读答案弹窗。 → 结果：在共享弹窗组件内以只读表单展示该份提交答案。 （`src/views/member/committeeActivity/activityDetail.vue#L795-L799`, `src/views/member/committeeActivity/activityDetail.vue#L784-L793`, `src/views/member/committeeActivity/activityDetail.vue#L1045-L1049`）
  2. 条件：无条件（入口显隐由 canAuditRecord / canConfirmInMainRow 决定） → `openConfirmRecord(row)` / `openRejectRecord(row)` 与 `openConfirmTask(task, record)` / `openRejectTask(task, record)` 分别调用 `this.$refs.stageActionDialogs?.openConfirm({ task, record })` 与 `openReject({ task, record })`。 → 结果：打开确认弹窗或退回弹窗；实际确认/退回请求（stageTaskConfirm / stageTaskReject）与退回原因必填校验由组件内部完成，不在本页 apiCalls 中。 （`src/views/member/committeeActivity/activityDetail.vue#L801-L811`, `src/views/member/committeeActivity/activityDetail.vue#L1035-L1043`）
  3. 条件：仅当弹窗 emit success（`@success="onActionSuccess"`） → `onActionSuccess(payload)`：`payload?.action` 不是 advance/rollback 时保留当前查看的阶段，直接 `await this.loadDetail()` 重新拉取详情、当前阶段任务、差异预览、全部提交记录与流水首页。 → 结果：确认状态（待确认/已确认/已退回）与确认人·确认时间在「表单记录」「申请汇总」与操作流水中同步更新。 （`src/views/member/committeeActivity/activityDetail.vue#L1068-L1077`, `src/views/member/committeeActivity/activityDetail.vue#L157-L164`）

### 打开关联活动的编辑页（`flow_linked_activity`）
- **触发入口**：`关联活动名称按钮（{{ activity.activityTitle || `活动 ${activity.activityId}` }}）` / `@click="goLinkedActivity"`（`src/views/member/committeeActivity/activityDetail.vue#L20-L23`）
- **前置条件**：该信息项 v-if="activity.activityId"，即台账已关联创建出活动时才展示入口
  1. 条件：仅当 `XhyUtils.isIdEmpty(this.activity?.activityId)` 不成立（否则 return，不做跳转） → `this.$router.push({ path: '/activitySet/ChamberActivityEdit', query: { id: this.activity.activityId } })`。 → 结果：跳转活动管理里的该活动编辑页（活动由本台账创建、尚未发布）。 （`src/views/member/committeeActivity/activityDetail.vue#L1083-L1089`）

### 操作流水分页翻页（`flow_log_paging`）
- **触发入口**：`操作流水表格底部分页器（total, prev, pager, next）` / `@current-change="loadLogs"`（`src/views/member/committeeActivity/activityDetail.vue#L279-L287`）
- **前置条件**：`:current-page.sync="logPage"` 变化触发；`XhyUtils.isIdEmpty(this.instanceId)` 成立时方法内直接 return
  1. 条件：无条件（实例 id 为空时直接 return，不改数据） → `loadLogs()`：置 `this.logLoading = true`，`await stageLogList({ instanceId: this.instanceId, page: this.logPage, size: this.logSize })`，回填 `this.logList = data?.list || []` 与 `this.logTotal = Number(data?.total) || 0`，finally 关闭 loading。（`callId`: org__activityLedgerDetail__c004__stageLogList） → 结果：操作流水表换页展示（每页 10 条），动作列优先用后端 actionName、缺省时用本地 ACTION_NAME_MAP（1 提交任务 / 2 确认任务 / 3 退回任务 / 4 推进阶段 / 5 特批推进 / 6 回退阶段 / 7 完成归档）兜底。 （`src/views/member/committeeActivity/activityDetail.vue#L643-L657`, `src/views/member/committeeActivity/activityDetail.vue#L312-L321`）

### 申请汇总行展开逐份查看 / 收起（`flow_overview_summary_expand`）
- **触发入口**：`「展开（N 份）/ 收起」按钮；行首展开箭头` / `@click="toggleSummaryRow(row)"；@expand-change="onSummaryExpandChange"`（`src/views/member/committeeActivity/activityDetail.vue#L246-L254`, `src/views/member/committeeActivity/activityDetail.vue#L184-L190`）
- **前置条件**：多份行才显示「展开（N 份）」；单份行（`Number(row.recordCount) <= 1`）主行直接给「查看」，并用 row-class-name `overview-card__row--single` 配合 CSS 隐藏展开箭头；展开状态为受控模式（`:expand-row-keys="expandedSummaryKeys"`），行键取 `summaryRowKey` = instanceTaskId，缺失时退回 `${stageName}__${taskName}`
  1. 条件：无条件；`getSummaryRowClassName` 对单份行返回 `overview-card__row--single`（隐藏箭头） → `toggleSummaryRow(row)` 取行键后已在 `expandedSummaryKeys` 中则 splice 移除，否则 push 加入；用户点行首箭头时由 `onSummaryExpandChange(row, expandedRows)` 以表格实际展开集合回写 `this.expandedSummaryKeys = (expandedRows || []).map(item => this.summaryRowKey(item))`。 → 结果：展开行按份逐条列出该表单每一份的份次/提交人/提交时间/提交说明/确认状态，并可按份做查看、确认、退回（与主行状态互通，纯前端展开、无接口调用）。 （`src/views/member/committeeActivity/activityDetail.vue#L196-L228`, `src/views/member/committeeActivity/activityDetail.vue#L836-L888`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返回」` / `@click="returnBack"`（`src/views/member/committeeActivity/activityDetail.vue#L52`）
- **前置条件**：位于 `<template v-if="activity.id">` 的业务信息卡片内，即详情加载成功后才可见
  1. 条件：无条件 → 复用 mixin 的 `returnBack()`：先 `this.$closeTagView()` 关闭当前页签，再 `this.$router.go(-1)` 回退浏览器历史（无显式目标路径，依赖进入来源，如活动台账列表或阶段表单填写页）。 → 结果：页面退回上一个路由并关闭对应页签。 （`src/views/member/committeeActivity/activityDetail.vue#L52`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__activityLedgerDetail__c001__committeeActivityDetail` | 初始化/加载 | `GET /admin/committeeActivity/detail` | `a604b4e6dde8020bad3764145096cfad17031b2a2697a2c1a584be2ca9f25753` | - | `src/views/member/committeeActivity/activityDetail.vue#L568` |
| `org__activityLedgerDetail__c002__stageInstanceDetail` | loadStageInstance | `GET /admin/stage/instance/detail` | `61df8d72a531378ae559be6f2ad06118f48b4adb9f471943bfe1b9fd9c11d748` | if (XhyUtils.isIdEmpty(targetId)) return | `src/views/member/committeeActivity/activityDetail.vue#L603` |
| `org__activityLedgerDetail__c003__stageInstanceTaskList` | fetchTasks | `GET /admin/stage/instance/stageTaskList` | `643fe26537f907563cab5e68455c248f23c3d63c3b136be4eaa414aa3b2f6be3` | if (XhyUtils.isIdEmpty(this.instanceId) \|\| XhyUtils.isIdEmpty(instanceStageId)) return [] | `src/views/member/committeeActivity/activityDetail.vue#L619` |
| `org__activityLedgerDetail__c004__stageLogList` | loadLogs | `GET /admin/stage/instance/log` | `d294da631b2d1556402e5d32b42fb3ed1cea219f94143be9b0cdb421ff3525d2` | if (XhyUtils.isIdEmpty(this.instanceId)) return | `src/views/member/committeeActivity/activityDetail.vue#L649` |
| `org__activityLedgerDetail__c005__stageSyncPreview` | loadSyncPreview | `GET /admin/stage/instance/syncPreview` | `5a8422433eec883c7efcd43a93f5827b7ec31b1259ac3933c1155c328ae96beb` | if (!this.showSyncEntry \|\| XhyUtils.isIdEmpty(this.instanceId)) { this.syncPreview = null return } | `src/views/member/committeeActivity/activityDetail.vue#L670` |
| `org__activityLedgerDetail__c006__stageInstanceSync` | 同步未走到阶段 | `POST /admin/stage/instance/sync` | `e4f902b5a2257e2342e9e14f527e9db7010f43434bf5991139cd87b3030b2214` | if (this.syncLoading) return | `src/views/member/committeeActivity/activityDetail.vue#L697` |
| `org__activityLedgerDetail__c007__stageInstanceRecords` | loadRecords | `GET /admin/stage/instance/records` | `f06a667f8b70c713980d497115d67031bb54da434b0244f59464312335ce7e25` | - | `src/views/member/committeeActivity/activityDetail.vue#L773` |
| `org__activityLedgerDetail__c008__stageSupplementAdd` | onSupplementAdd | `POST /admin/stage/instance/supplement/add` | `e1b2ed2e8974a178d5fe897540a4c8908de25167b26673a5d0b3e5f23c76574a` | - | `src/views/member/committeeActivity/activityDetail.vue#L999` |
| `org__activityLedgerDetail__c009__stageSupplementDelete` | onSupplementDelete | `POST /admin/stage/instance/supplement/delete` | `58fa4733a2a350e8560781a6851fac5f70ef008d46e771e753220001879a998f` | - | `src/views/member/committeeActivity/activityDetail.vue#L1027` |
| `org__activityLedgerDetail__c010__stageFinish` | 完成归档 | `POST /admin/stage/instance/finish` | `baa66bcccadb8007f0c30d5589d02c30adc800af5b2f0c02242ea39e06e41f9a` | - | `src/views/member/committeeActivity/activityDetail.vue#L1060` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__stageFlow__StageTimeline`（`src/components/stageFlow/StageTimeline.vue`，确定性：`conditional`）
  - `comp__components__stageFlow__StageActionDialogs`（`src/components/stageFlow/StageActionDialogs.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `org__activityStageFill`（参数：instanceId, activityId, taskId, recordId，`src/views/member/committeeActivity/activityDetail.vue#L955`）
  - `push` → `form__setFormField`（参数：formId, columns，`src/views/member/committeeActivity/activityDetail.vue#L1017`）
  - `push` → `activitySet__ChamberActivityEdit`（参数：id，`src/views/member/committeeActivity/activityDetail.vue#L1088`）
  - `push` → `org__activityCreate`（参数：activityId，`src/views/member/committeeActivity/activityDetail.vue#L1099`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__stageFlow__StageTimeline`：阶段进度时间线组件（stage-timeline）挂载在阶段卡片内，接收 :stages / :current-stage-id / :active-stage-id，点击节点向外抛 stage-click 由本页 onStageClick 切换查看阶段；再次点击已选中节点抛空串回落到实例当前阶段。（`src/views/member/committeeActivity/activityDetail.vue#L103-L108`, `src/components/stageFlow/StageTimeline.vue#L193-L201`）
- **[shared_component_open]** `comp__components__stageFlow__StageActionDialogs`：页面根部的弹窗集合组件（stage-action-dialogs，:can-smart-create 传入智能创建判据、@success 回调 onActionSuccess），实际承载「查看提交记录（只读表单）/推进阶段/回退阶段/确认任务/退回任务」5 个弹窗；提交任务/保存草稿/重提已收口到阶段表单填写页，组件内没有可编辑的提交弹窗；其内部 4 个接口（stageAdvance、stageRollback、stageTaskConfirm、stageTaskReject）不在本页 apiCalls 内。（`src/views/member/committeeActivity/activityDetail.vue#L293-L298`, `src/views/member/committeeActivity/activityDetail.vue#L1073-L1081`, `src/components/stageFlow/StageActionDialogs.vue#L164-L173`）
- **[route_navigation]** `/org/activityStageFill（org__activityStageFill）`：goStageFill 携带 instanceId / activityId（可选 taskId、recordId）push 到阶段表单填写页；整页「填写本阶段表单」、任务行「填写 / 继续填写」与展开行「重提」都汇入此方法。（`src/views/member/committeeActivity/activityDetail.vue#L947-L956`）
- **[route_navigation]** `/activitySet/ChamberActivityEdit（activitySet__ChamberActivityEdit）`：goLinkedActivity 以 query { id: activityId } push 到活动编辑页，用于查看/编辑由本台账创建出的活动。（`src/views/member/committeeActivity/activityDetail.vue#L1086-L1089`）
- **[route_navigation]** `/form/setFormField（form__setFormField）`：onSupplementFieldConfig 以 query { formId, columns: 'required' } push 到字段配置页，为补充材料配置表单字段。（`src/views/member/committeeActivity/activityDetail.vue#L1011-L1018`）
- **[route_navigation]** `/org/activityCreate（org__activityCreate）`：推进弹窗勾选「同时智能创建活动」并成功后，onActionSuccess 调 goCreateActivity 以 query { activityId } push 创建活动页；已关联活动时改为 $message.info 提示无需重复创建。（`src/views/member/committeeActivity/activityDetail.vue#L1077-L1080`, `src/views/member/committeeActivity/activityDetail.vue#L1094-L1100`）
- **[route_navigation]** `浏览器历史回退 $router.go(-1)`：「返回」按钮调用 mixin 的 returnBack，回退到进入本页的上一路由；无固定目标路径。（`src/common/mixin.js#L422-L426`, `src/views/member/committeeActivity/activityDetail.vue#L52`）
- **[other]** `全局页签管理 $closeTagView()`：returnBack 在路由回退前先调用全局 $closeTagView() 关闭当前页签，保持页签栏与路由一致。（`src/common/mixin.js#L423-L425`）
- **[api_mutation]** `/admin/stage/instance/sync`：POST 同步未走到阶段（只同步未走到的阶段，已过与当前阶段不变），成功后整页 loadDetail 重载。（`src/views/member/committeeActivity/activityDetail.vue#L695-L701`）
- **[api_mutation]** `/admin/stage/instance/finish`：POST 完成归档（完成说明选填，空值不传 remark），成功后实例 state=2、页面各处操作入口按已归档收敛。（`src/views/member/committeeActivity/activityDetail.vue#L1059-L1062`）
- **[api_mutation]** `/admin/stage/instance/supplement/add、/admin/stage/instance/supplement/delete`：补充材料新增（instanceId + taskName，后端自动建空表单）与删除（taskId，后端同事务删除其表单、不可恢复），两者成功后都整页 loadDetail 重载。（`src/views/member/committeeActivity/activityDetail.vue#L999-L1001`, `src/views/member/committeeActivity/activityDetail.vue#L1027-L1029`）
- **[other]** `局部/整页 loading 状态（loading、taskLoading、logLoading、recordLoading、syncLoading）`：详情请求控制整页 v-loading；任务清单、流水、活动总览分别用 taskLoading / logLoading / recordLoading 控制各自区块加载态；同步按钮用 syncLoading 兼作防重复点击。（`src/views/member/committeeActivity/activityDetail.vue#L566-L592`, `src/views/member/committeeActivity/activityDetail.vue#L631-L640`）

- **边界/异常**：路由 query 未携带 activityId（`XhyUtils.isIdEmpty(this.activityId)` 成立） → created 中仅 `$message.warning('缺少活动参数')` 并 return，不发起任何接口请求；`<template v-if="activity.id">` 不成立且 loading 为 false，页面渲染 `v-else-if="!loading"` 的空态「活动不存在或已被删除」。（`src/views/member/committeeActivity/activityDetail.vue#L553-L561`, `src/views/member/committeeActivity/activityDetail.vue#L291`）
- **边界/异常**：详情接口既未内联 stageInstance.instance、也未给出可用的 stageInstance.instanceId，且业务表上的 `activity.stageInstanceId` 也为空 → loadStageInstance 因 `XhyUtils.isIdEmpty(targetId)` 直接 return，instance/stages 保持空；随之 instanceId 为空串，loadLogs 与 loadSyncPreview 直接返回（不请求），而 loadRecords 无该前置判据、仍会以空 instanceId 发起 /admin/stage/instance/records 请求，由后端返回空列表或错误、前端仅在方法内 console.error。（`src/views/member/committeeActivity/activityDetail.vue#L598-L601`, `src/views/member/committeeActivity/activityDetail.vue#L644-L646`, `src/views/member/committeeActivity/activityDetail.vue#L770-L782`）
- **边界/异常**：/admin/committeeActivity/detail 请求异常（网络错误或后端 errno 非 0） → catch 中仅 `console.error('活动详情加载失败：', error)`，无用户提示；finally 置 loading=false，页面停留在空态「活动不存在或已被删除」，后续任务/总览/流水请求不会发起。（`src/views/member/committeeActivity/activityDetail.vue#L587-L591`）
- **边界/异常**：非总会身份（branchIdMixin !== 0）或实例已归档（Number(instance.state) === 2） → 「推进阶段」「回退阶段」「完成归档」整块不渲染（`isHq && !isFinished`）；差异提示条与「同步未走到阶段」也不渲染（showSyncEntry = isHq && !isFinished，showSyncAlert 还要求 syncPreview?.syncable === true）；任务清单内 canConfirm 为假，逐份确认/退回全部隐藏；非归档的分支机构仍保留填写/补充材料入口，实例已归档时填写、提交与补充材料一并隐藏，仅保留查看。（`src/views/member/committeeActivity/activityDetail.vue#L68-L72`, `src/views/member/committeeActivity/activityDetail.vue#L452-L454`, `src/views/member/committeeActivity/activityDetail.vue#L507-L511`, `src/components/stageFlow/StageTaskTable.vue#L290-L309`）
- **边界/异常**：当前阶段处于第一阶段（currentStageIndex === 0）或已是最后一个阶段 → 第一阶段时 canRollback 为假，「回退阶段」按钮可见但 :disabled="!canRollback" 禁用；处于最后一个阶段时 isLastStage 为真，「推进阶段」被 v-else 替换为「完成归档」，反之显示「推进阶段」。（`src/views/member/committeeActivity/activityDetail.vue#L68-L72`, `src/views/member/committeeActivity/activityDetail.vue#L482-L490`）
- **边界/异常**：某份提交记录状态不是待确认（status !== 1）、活动已归档或当前身份不是总会 → canAuditRecord 返回假，活动总览两处表格只渲染「查看」，不渲染「确认」「退回」；任务清单展开行同理按 `canConfirm && Number(scope.row.status) === 1` 与 canConfirmInMainRow 收敛。（`src/views/member/committeeActivity/activityDetail.vue#L165-L173`, `src/views/member/committeeActivity/activityDetail.vue#L813-L816`, `src/components/stageFlow/StageTaskTable.vue#L290-L305`）
- **边界/异常**：新增补充材料时名称为空或超过 64 个字 → 先由 $prompt 的 inputValidator 拦截空值提示「材料名称不能为空」；即便绕过，trim 后为空提示「材料名称不能为空」、长度超过 64 提示「材料名称不能超过 64 个字」，两种情况都不调用 /admin/stage/instance/supplement/add。（`src/views/member/committeeActivity/activityDetail.vue#L982-L997`）
- **边界/异常**：补充材料尚未生成表单（task.formId 为空）就点「配置字段」 → `$message.warning('该补充材料还没有表单，请刷新后重试')` 并 return，不跳转 /form/setFormField。（`src/views/member/committeeActivity/activityDetail.vue#L1011-L1015`）
- **边界/异常**：同步未走到阶段时用户在二次确认弹窗点「取消」或关闭弹窗 → $confirm 被 reject，catch 内不区分处理直接 return，不调用 /admin/stage/instance/sync，也不改变 syncLoading 与提示条状态。（`src/views/member/committeeActivity/activityDetail.vue#L684-L693`）
- **边界/异常**：同步结果中 skippedCount > 0（未来阶段里已有已确认提交记录的阶段/任务被整段跳过） → 成功提示在汇总后追加「（另有 N 项因已有提交记录未同步）」，把跳过项作为保护而非失败告知；无任何变化项时提示「已同步，阶段配置无差异」。（`src/views/member/committeeActivity/activityDetail.vue#L715-L731`）
- **边界/异常**：在阶段时间线重复点击已选中节点（StageTimeline 的 onNodeClick 对已选中节点抛空串；本页未传 show-all，不渲染「全部」节点） → onStageClick 用 `this.activeStageId = stageId || this.currentStageId` 回落，视图回到实例当前阶段，任务清单仍走 taskCache，已缓存阶段不重复请求。（`src/views/member/committeeActivity/activityDetail.vue#L750-L754`, `src/components/stageFlow/StageTimeline.vue#L193-L201`, `src/components/stageFlow/StageTimeline.vue#L3-L8`）
- **边界/异常**：任务清单整体换代（切阶段、详情刷新、同步或归档后重载） → 任务表格的 tasks watcher（immediate）重置受控展开集合：按「多份任务」或「存在被退回的份」默认展开，保证被退回份的逐份「重提」入口不被折叠藏起，并清空用户手动展开记录。（`src/components/stageFlow/StageTaskTable.vue#L330-L347`, `src/components/stageFlow/StageTaskTable.vue#L417-L419`）
- **边界/异常**：切换活动总览的「表单记录」/「申请汇总」tab（overviewTab 变化） → 两个 tab 共用 loadRecords 一次取回的 recordList，不发起新请求；申请汇总由 computed summaryList 以 instanceTaskId 聚合出行（份数、最近一份的提交人与时间），确认状态按「有待确认→待确认，否则有已退回→已退回，否则已确认」归纳。（`src/views/member/committeeActivity/activityDetail.vue#L139-L140`, `src/views/member/committeeActivity/activityDetail.vue#L416-L450`, `src/views/member/committeeActivity/activityDetail.vue#L769-L782`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享弹窗组件 stage-action-dialogs（src/components/stageFlow/StageActionDialogs.vue）实际承载「查看提交记录（只读表单）/推进阶段/回退阶段/确认任务/退回任务」5 个弹窗（提交任务/保存草稿/重提已由阶段表单填写页承担，组件内无提交弹窗），其内部 4 个接口（src/api/stage.js 的 stageAdvance、stageRollback、stageTaskConfirm、stageTaskReject）未出现在本页 apiCalls 中；弹窗内的表单校验、退回原因必填与智能创建勾选细节需以该组件的独立契约为准。（`src/views/member/committeeActivity/activityDetail.vue#L293-L298`, `src/views/member/committeeActivity/activityDetail.vue#L918-L925`, `src/views/member/committeeActivity/activityDetail.vue#L1035-L1043`, `src/components/stageFlow/StageActionDialogs.vue#L164-L173`）
- **[runtime_dependent]**（`refId=None`）：左侧菜单项是否显示取决于后端 ChamberDetail 返回的 res.path 是否包含 /org/activityLedgerDetail：静态路由的 meta.hidden: true 会被 permission.js 第 42–44 行按 checkPathExistence 重算覆盖，故「当前协会实际是否出现该菜单」只能运行时判定；另 $closeTagView() 为全局页签管理方法，其实现不在本页切片内，returnBack 的页签关闭行为依赖全局插件。（`src/permission.js#L42-L44`, `src/common/mixin.js#L423-L426`）
