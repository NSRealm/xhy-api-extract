# `/notice/taskDetail` — 消息通知 > 任务详情

- **`pageId`**：`notice__taskDetail` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/notice/task/taskDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-MIXIN-01`
- **源码证据**：`src/router/index.js#L820-L828`

## 一、页面概览

「任务详情」页（/notice/taskDetail）位于「消息通知 -> 任务详情」，是任务的新建与详情双模态页：无 query.id 时为新建态（表单可编辑、底部固定「保 存」按钮提交 POST /admin/task/create 后返回上一页），有 query.id 时为详情态（四个下拉被 :disabled="Boolean(taskId)" 锁定，标题/开始时间/结束时间改为 debounce 1 秒的自动保存接口）。详情态在 taskDetail 返回后才渲染「未完成 / 已完成」两个执行人名单 Tab（折叠子组件 TaskMemberTable 通过 GET /admin/activityVote/executors 或 GET /admin/task/executorList 拉取），并支持单个/批量消息通知、通知记录弹窗与点击执行主体打开会员抽屉。表单联动依赖 /admin/organization/list、/admin/organization/branchList、/admin/process/userGroupList 三选一的执行对象接口、/admin/questionnaire/questionnaireList 与 /admin/vote/groupList 二选一的关联任务接口，以及议事表决开关的 /admin/vote/groupDetail、/admin/vote/updateGroupSwitch。

## 二、四层权限与入口约束

- **访问入口**：主要由「消息通知 -> 任务列表」（/notice/taskList）的「创建任务」（不带 query，进入新建态）、「详情」（query {id}，进入详情态）与「任务名称」按钮跳入——但「任务名称」仅在行 linkType 不是 18/51 时才跳本页（18 先跳 /activitySet/answerList?id=linkId&type=4、51 跳 /activitySet/voteMatters?id=linkId，二者都不进本页）；另有两个上游入口：活动表决列表的 goDetail 以 query {id, source: 'activityVote'} 跳入、问卷列表的 setItAsATask 以 query {linkId, linkType: 18, title} 跳入。也可由已登录用户在地址栏直接访问。
- **URL 参数**：id=任务ID（来自 $route.query.id；存在即进入详情/编辑态，同时决定 taskDetail 请求的 id 参数）；activeTab=默认选中的名单 Tab（来自 $route.query.activeTab，缺省 'unfinished'；仅在带 id 的详情态赋给 activeTab，新建态不读取生效）；linkId=关联任务ID（新建态回填 form.linkId，String(linkId || '')）；linkType=任务类型（新建态回填 form.linkType，Number(linkType || 18)）；title=任务名称（新建态回填 form.title，title || ''）；source=来源标记（=== 'activityVote' 时把 routeSourceBizType 置为 'activityVote'，执行人名单改走活动表决专用接口）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/taskDetail`） · 静态隐藏：`True`
- 静态路由表为该子路由声明了 hidden: true，但该字段并不能固定左侧菜单的显隐：permission.js 第 42-44 行会对每个二级路由整体重算 child.meta.hidden——本路由未配置 meta.adminPerm，因此取 else 分支 !checkPathExistence(role, route[i].path, path)，即后端返回的 res.path 中存在该路径时菜单显示、不存在时隐藏；该重算只影响左侧导航展示，不影响路由注册与 URL 直达
- 父级「消息通知」的 meta.hidden 由子项是否全部不可见决定（permission.js 第 45-49 行），当所有子路由均被判定隐藏时父级一级菜单一并隐藏

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 白名单内（该白名单仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），须通过 getShId()/getAdminId()/getAuthorization() 登录态校验，未登录时 next({path: '/login', query}) 重定向至登录页
- 登录后 loadChamberRoutes 依据后端返回动态路由全量 addRoutes 注册，beforeEach 只在登录态就绪后按 to.matched[].meta.adminPerm 拦截；本路由无 meta.adminPerm，因此不按后端菜单路径拦截 URL 直达，带 query 的地址可直达本页

### 2.3 页内控件门控（`uiElementGuards`）
- 任务类型、关联任务（信息收集/议事表决）、执行对象、执行对象列表四个下拉统一带 :disabled="Boolean(taskId)"，即详情态不可改类型/执行范围，只有新建态可选
- 关联任务下拉仅在 v-if="form.linkType !== 5" 时渲染（任务类型为 5 会费缴纳时不显示）；其 placeholder 为 `请选择${form.linkType === 18?'信息收集':'议事表决'}`
- 表决开关区块 v-if="showVoteSettings"，computed 条件为 Number(this.form.linkType) === 51 && !!this.form.linkId && this.form.linkId !== 'null' && this.form.linkId !== 'undefined'
- 执行对象可选项由 computed executeTypeOptions 裁剪：form.linkType === 5 时只保留 value === 1（会员大会）；否则过滤 value !== 3 || !this.$independentBranch（独立分会场景剔除「专委会」）
- 底部「保 存」包裹在 fixed-bottom-btn 中且整体 v-if="!taskId"，即仅新建态出现，按钮带 v-prevent-re-click 防重复点击
- 执行人名单区块 v-if="isEdit && detailLoaded"，按 tabs 渲染两个 task-member-table（tab 名 unfinished / finished），Tab 标题展示 `${tab.label} (${totals[tab.name]})` 计数
- TaskMemberTable 内：选择列仅 v-if="type === 'unfinished'" 渲染；「消息通知」在 type === 'unfinished' && isMemberCompany(row) 时为下拉（通知代表人 command=1 / 通知联络人 command=3），v-else-if="type === 'unfinished'" 时为直接按钮；「通知记录」按钮无可见性条件
- 「批量通知」按钮位于共享组件 xhy-table 的 #batch 插槽内，而 xhy-table 的 showBatch 计算属性要求表格内部已选中至少 1 行（selectedRows.length && $slots.batch && $slots.batch.length）才渲染批量操作条与插槽内容；未勾选任何行时「批量通知」不可见
- TaskMemberTable 内「完成人」「完成时间」两列仅 v-if="type === 'finished'" 渲染；执行主体文本仅在 canOpenMember(row)（row.subjectType === 1 && !isIdEmpty(row.subjectId)）时加 xhy-link-o 可点击样式

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：17 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 17 条 xhy-api 后端接口契约（任务详情/创建/改名/改起止时间、执行人列表、活动表决执行人、组织与分会、用户组、表决分组详情与开关、问卷与表决分组列表、单发/批量通知与通知记录），均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数并附加 MD5 sign 与 signTimeStamp 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 内先解构 this.$route.query 的 {id, activeTab, linkId, linkType, title, source}，并按 source === 'activityVote' 把 routeSourceBizType 置为 'activityVote'（否则空串），用于后续执行人名单选择接口。；结果：确定本次是新建态还是详情态，以及是否按活动表决口径展示执行人名单（详情态稍后还会用 form.sourceBizType 覆盖）。 （证据：`src/views/notice/task/taskDetail.vue#L249-L252`）
2. **[created]** 条件：无条件（首屏 form.executeType 默认 1，进入 executeType === 1 || executeType === 2 分支） → 调用 getExecutorOptions()（未 await，先清空 executorOptions）：因 executeType 为 1，走 organizationList({branchId: 0, jobType: this.form.executeType === 2 ? 2 : undefined})，把返回数组映射为 {value: normalizeExecutorValue(item.id), label: item.orgName}（该 api 内部用 http.resFn 解包，await 结果直接是机构数组）。（覆盖 `callId`: notice__taskDetail__c006__organizationList）；结果：填充「执行对象列表」下拉的会员大会（executeType=1）机构候选。 （证据：`src/views/notice/task/taskDetail.vue#L253`, `src/views/notice/task/taskDetail.vue#L271-L283`）
3. **[created]** 条件：仅在 $route.query.id 为真（详情/编辑态） → 置 isEdit = true、activeTab = activeTab || 'unfinished'、taskId = id，并调用 getTaskDetail(id) 请求任务详情。（覆盖 `callId`: notice__taskDetail__c013__taskDetail）；结果：以 {shId: this.$getShId(), id} 拉取任务详情；errno !== 0 时 this.$message.warning(res.errmsg) 后终止后续回填。 （证据：`src/views/notice/task/taskDetail.vue#L254-L258`, `src/views/notice/task/taskDetail.vue#L423-L428`）
4. **[created]** 条件：仅在 taskDetail 返回 res.errno === 0（详情态 .then 内） → 用 res.data 回填 form（linkType: Number(form.linkType || 18)、linkId 非 null 且非空串时 String(form.linkId)、executeType: form.executeType || 1、orgId 与 targetId 均取 normalizeExecutorValue(form.targetId ?? form.orgId)、title/startTime/endTime、sourceBizType: form.sourceBizType || ''），随后立即调用 getLinkList()：form.linkType === 18 时走 questionList，否则走 voteGroupList。（覆盖 `callId`: notice__taskDetail__c011__questionList, notice__taskDetail__c012__voteGroupList）；结果：回填表单后按任务类型加载「关联任务」下拉：信息收集取 type: 4、page: 1、limit: 0 的问卷列表并映射 {value: String(item.id), label: item.title}；议事表决取 page: 1、size: 0、type: 15 的表决分组列表并映射 {value: String(item.id), label: item.groupName || ''}。两个接口由同一个方法按 linkType 分支发起，只会命中其中一条。 （证据：`src/views/notice/task/taskDetail.vue#L429-L442`, `src/views/notice/task/taskDetail.vue#L388-L422`）
5. **[created]** 条件：仅在详情回填完成后（与上一步在同一个 .then 内按源码顺序同步连续发起、无 await 阻塞、异步并发完成） → 再调用一次 getExecutorOptions()，按回填后的 form.executeType 三分支请求：1 或 2 → organizationList({branchId: 0, jobType: executeType === 2 ? 2 : undefined})；3 → 若 this.$independentBranch 则直接 return（不发请求），否则 organizationBranchList({page: 1, size: 0, shId, keyword: '', branchType: 2})；4 或 5 → userGroupList({shId, page: 1, limit: 500, type: 0, isExpert: executeType === 5})。（覆盖 `callId`: notice__taskDetail__c006__organizationList, notice__taskDetail__c007__organizationBranchList, notice__taskDetail__c008__userGroupList）；结果：执行对象列表下拉换成与该任务 executeType 匹配的候选：分会场景取 (res?.data?.list || res?.data) 过滤掉无 id 项并映射 branchName；用户组/专家组取 res?.data?.list 映射 groupName。 （证据：`src/views/notice/task/taskDetail.vue#L443`, `src/views/notice/task/taskDetail.vue#L284-L314`）
6. **[created]** 条件：仅在 showVoteSettings 为真（Number(form.linkType) === 51 且 form.linkId 非空且不为 'null' / 'undefined'） → 调用 loadVoteGroupSetting()：先 voteGroupDetail({shId: this.$getShId(), groupId: this.form.linkId})，res.errno === 0 && res.data 时用 res.data 的 handSigned / noAbstain / needVoteNote 回填三个表决开关，否则 resetVoteSettings()。（覆盖 `callId`: notice__taskDetail__c009__voteGroupDetail）；结果：表决开关（表决时手写签字 / 禁止弃权 / 填写反对意见）回显该表决分组的既有配置；条件不满足时不发请求，仅重置三个开关为 false。 （证据：`src/views/notice/task/taskDetail.vue#L444`, `src/views/notice/task/taskDetail.vue#L336-L359`）
7. **[created]** 条件：仅在 isEdit && detailLoaded 成立后渲染 <task-member-table>（两个 Tab 各一个实例，折叠子组件自身的 created 钩子） → 父级在详情回填末尾置 this.detailLoaded = true，触发名单区块渲染；每个 TaskMemberTable 实例 created 调用 fetchList()，按 sourceBizType === 'activityVote' 选择 activityVoteExecutorList({taskId, page, size, executeStatus, keyword})，否则调用 taskExecutorList({shId, taskId, page, size, executeStatus, memberName})。（覆盖 `callId`: notice__taskDetail__c001__activityVoteExecutorList, notice__taskDetail__c002__taskExecutorList）；结果：两个 Tab 各自拉取第一页执行人名单并回写 list / total，同时 $emit('update:total', total) 让父级 Tab 标题的 (总数) 生效；executeStatus 由 type 决定，'finished' 传 1、'unfinished' 传 0。 （证据：`src/views/notice/task/taskDetail.vue#L159-L176`, `src/views/notice/task/taskDetail.vue#L446`, `src/views/notice/task/components/TaskMemberTable.vue#L177-L240`）
8. **[created]** 条件：仅在 $route.query.id 为空（新建态） → 用 query 回填 form（linkId: String(linkId || '')、linkType: Number(linkType || 18)、title: title || ''），随后调用 getLinkList()（linkType === 18 → questionList，否则 → voteGroupList）。（覆盖 `callId`: notice__taskDetail__c011__questionList, notice__taskDetail__c012__voteGroupList）；结果：新建态首屏按 query 预选的任务类型加载「关联任务」候选：仓库内唯一以 query 进入新建态的入口是问卷列表的 setItAsATask（固定 linkType: 18，另带 linkId 与 title），因此候选恒为问卷列表并已按该问卷预选 form.linkId；taskList 的「创建任务」不带 query，linkType 回退默认 18、linkId 与 title 为空；活动表决列表的 goDetail 固定传 id，进入的是详情态而非新建态，不存在「活动表决跳转后在新建态续填」的路径。 （证据：`src/views/notice/task/taskDetail.vue#L259-L266`, `src/views/notice/task/taskDetail.vue#L388-L422`）
9. **[created]** 条件：仅在 $route.query.id 为空（新建态，与 getLinkList 同段顺序调用） → 调用 loadVoteGroupSetting()：showVoteSettings 为真时请求 voteGroupDetail 回显表决开关，否则 resetVoteSettings() 后直接返回。（覆盖 `callId`: notice__taskDetail__c009__voteGroupDetail）；结果：在仓库现有入口下本次调用不会发出 voteGroupDetail 请求：showVoteSettings 要求 Number(form.linkType) === 51 且 form.linkId 非空，而带 query 进入新建态的问卷列表 setItAsATask 固定 linkType: 18、taskList 的创建入口完全不带 query（linkType 回退 18），活动表决列表则因带 id 落详情态，故新建态一律 resetVoteSettings() 后直接 return。会真正请求该接口的是新建态把任务类型切到「议事表决」(51) 并选中分组后触发的 onLinkIdChange，或手工构造 linkType=51&linkId=xxx 的 URL 直达。 （证据：`src/views/notice/task/taskDetail.vue#L267`, `src/views/notice/task/taskDetail.vue#L336-L340`, `src/views/activity/question/questionList.vue#L647-L656`, `src/views/activity/activityVote/activityVoteList.vue#L179-L185`, `src/views/notice/task/taskList.vue#L182-L202`）

## 四、用户核心交互流

### 新建态切换任务类型并重载关联任务与执行对象（`flow_change_task_type`）
- **触发入口**：`请选择任务类型（信息收集 / 议事表决 / 会费缴纳）` / `@change="handleTypeChange"`（`src/views/notice/task/taskDetail.vue#L7-L11`）
- **前置条件**：新建态：任务类型下拉未被锁定（:disabled="Boolean(taskId)" 为 false）
  1. 条件：无条件 → handleTypeChange 先清空 form.linkId 并 resetVoteSettings()（三个开关置 false）；若 form.linkType === 5 则强制 form.executeType = 1；随后调用 handleExecuteTypeChange()（内部清空 form.orgId 与 form.targetId 后调用 getExecutorOptions()）。（`callId`: notice__taskDetail__c006__organizationList, notice__taskDetail__c007__organizationBranchList, notice__taskDetail__c008__userGroupList） → 结果：执行对象候选按新类型重建（会费缴纳强制会员大会 → organizationList），已选执行对象被清空。 （`src/views/notice/task/taskDetail.vue#L319-L327`, `src/views/notice/task/taskDetail.vue#L383-L387`）
  2. 条件：无条件（handleExecuteTypeChange 之后同步继续） → handleTypeChange 末尾调用 getLinkList()，按新的 form.linkType 走 questionList（=== 18）或 voteGroupList（其余）。（`callId`: notice__taskDetail__c011__questionList, notice__taskDetail__c012__voteGroupList） → 结果：「关联任务」下拉候选整体替换为与任务类型匹配的问卷或表决分组，已选 form.linkId 因上一步清空而一并失效。 （`src/views/notice/task/taskDetail.vue#L326`, `src/views/notice/task/taskDetail.vue#L388-L422`）

### 选择关联的信息收集/议事表决并回显表决开关（`flow_change_linked_task`）
- **触发入口**：`请选择信息收集 / 请选择议事表决（关联任务下拉）` / `@change="onLinkIdChange"`（`src/views/notice/task/taskDetail.vue#L14-L28`）
- **前置条件**：该列仅在 form.linkType !== 5 时渲染，即任务类型不是会费缴纳；下拉可用：:disabled="Boolean(taskId)" 为 false（新建态）
  1. 条件：无条件（方法内部再按 showVoteSettings 分支） → onLinkIdChange 调用 loadVoteGroupSetting()：showVoteSettings 为真时 await voteGroupDetail({shId: this.$getShId(), groupId: this.form.linkId})，用 handSigned / noAbstain / needVoteNote 回填开关；否则 resetVoteSettings() 直接返回。（`callId`: notice__taskDetail__c009__voteGroupDetail） → 结果：选定议事表决分组后，三个表决开关按该分组既有配置回显（errno !== 0 / 无 data / 请求异常时统一回落为 false）。 （`src/views/notice/task/taskDetail.vue#L328-L330`, `src/views/notice/task/taskDetail.vue#L336-L359`）

### 切换执行对象并重载执行对象列表候选（`flow_change_executor_type`）
- **触发入口**：`请选择执行对象（会员大会 / 理事会 / 专委会 / 用户组 / 专家组）` / `@change="handleExecuteTypeChange"`（`src/views/notice/task/taskDetail.vue#L29-L40`）
- **前置条件**：新建态（:disabled="Boolean(taskId)" 为 false）；候选项由 executeTypeOptions 裁剪：linkType === 5 时只有会员大会；$independentBranch 为真时无专委会
  1. 条件：无条件 → handleExecuteTypeChange 清空 form.orgId 与 form.targetId 后调用 getExecutorOptions()，按 executeType 三分支请求对应接口。（`callId`: notice__taskDetail__c006__organizationList, notice__taskDetail__c007__organizationBranchList, notice__taskDetail__c008__userGroupList） → 结果：「执行对象列表」下拉候选切换为机构（orgName）/分会（branchName）/用户组（groupName），已选执行对象被清空，需重新选择才能保存。 （`src/views/notice/task/taskDetail.vue#L383-L387`, `src/views/notice/task/taskDetail.vue#L271-L314`）

### 切换表决开关并同步到表决分组配置（`flow_toggle_vote_setting`）
- **触发入口**：`表决时手写签字 / 禁止弃权 / 填写反对意见（el-switch）` / `@change="val => onVoteSettingChange('handSigned', 'voteHandSigned', val)" 等三个开关`（`src/views/notice/task/taskDetail.vue#L96-L150`）
- **前置条件**：表决开关区块可见：v-if="showVoteSettings"，即 Number(form.linkType) === 51 且 form.linkId 非空且不是 'null' / 'undefined'
  1. 条件：无条件（方法内部再次校验 showVoteSettings，不满足则直接 return） → onVoteSettingChange(field, localKey, val) 以 {id: this.form.linkId, [field]: !!val} 调用 updateGroupSwitch（http.json）；res && res.errno !== 0 时把 this[localKey] 回滚为 !val 并 this.$message.warning(res.errmsg || '更新失败')，成功则 this.$message.success('已更新')；异常时同样回滚并提示「更新失败」。（`callId`: notice__taskDetail__c010__updateGroupSwitch） → 结果：开关的即时变更写入对应表决分组（field 分别为 handSigned / noAbstain / needVoteNote），失败时开关自动弹回原值，避免界面与后端配置不一致。 （`src/views/notice/task/taskDetail.vue#L366-L382`）

### 详情态修改任务名称（debounce 自动保存）（`flow_edit_title_autosave`）
- **触发入口**：`任务名称输入框` / `@input="handleTitleChange"`（`src/views/notice/task/taskDetail.vue#L62-L70`）
- **前置条件**：详情态：isEdit 为 true（新建态该方法直接 return）；停止输入 1000ms 触发（debounce 1000）
  1. 条件：仅在 this.isEdit 为真 → debounce 1 秒后调用 updateTakTitle({id: this.taskId, title: value, shId: this.$getShId()})；res.errno !== 0 时 this.$message.warning(res.errmsg)，成功弹「任务名称更新成功」。（`callId`: notice__taskDetail__c014__updateTakTitle） → 结果：任务名称即时落库，无需点保存；失败仅提示、表单保留用户输入值。 （`src/views/notice/task/taskDetail.vue#L461-L472`）

### 详情态修改开始时间（debounce 自动保存）（`flow_edit_start_time_autosave`）
- **触发入口**：`选择开始时间（datetime 选择器）` / `@change="handleStartTimeChange"`（`src/views/notice/task/taskDetail.vue#L72-L81`）
- **前置条件**：详情态：isEdit 为 true；时间区间校验通过：validateTimeRange 在 startTime 或 endTime 任一为空时返回 true，否则要求 formatDate(startTime) < formatDate(endTime)
  1. 条件：仅在 this.isEdit 为真且 validateTimeRange(value, this.form.endTime) 通过 → debounce 1 秒后调用 updateStartTime({id: this.taskId, startTime: value, shId: this.$getShId()})；errno !== 0 时 warning，成功弹「开始时间更新成功」。（`callId`: notice__taskDetail__c015__updateStartTime） → 结果：开始时间落库；若开始时间晚于已有结束时间则仅提示「开始时间必须小于结束时间」且不发请求。 （`src/views/notice/task/taskDetail.vue#L473-L489`, `src/views/notice/task/taskDetail.vue#L452-L460`）

### 详情态修改结束时间（debounce 自动保存）（`flow_edit_end_time_autosave`）
- **触发入口**：`选择结束时间（datetime 选择器）` / `@change="handleEndTimeChange"`（`src/views/notice/task/taskDetail.vue#L83-L93`）
- **前置条件**：详情态：isEdit 为 true；form.endTime 非空；validateTimeRange(this.form.startTime, value) 通过
  1. 条件：仅在 this.isEdit 为真且 this.form.endTime 非空 → 先校验 this.form.endTime 为空则 this.$message.warning('请选择结束时间') 返回；再校验 validateTimeRange(this.form.startTime, value)，不通过则提示「开始时间必须小于结束时间」返回；通过后 debounce 1 秒调用 updateEndTime({id: this.taskId, endTime: value, shId: this.$getShId()})。（`callId`: notice__taskDetail__c016__updateEndTime） → 结果：结束时间落库并提示「结束时间更新成功」；errno !== 0 时 warning；前置校验不通过时不发请求。 （`src/views/notice/task/taskDetail.vue#L490-L507`）

### 新建态保存任务并返回上一页（`flow_save_task`）
- **触发入口**：`保 存` / `@click="saveTask"`（`src/views/notice/task/taskDetail.vue#L152-L156`）
- **前置条件**：仅新建态渲染：fixed-bottom-btn 整体 v-if="!taskId"；按钮带 v-prevent-re-click 指令，防止重复点击重复创建
  1. 条件：无条件（依次做五项前置校验，命中任一即提示并 return） → saveTask 校验：form.linkType !== 5 && !form.linkId → '请选择任务'；!form.orgId → '请选择执行对象'；!form.title → '请输入任务名称'；!form.endTime → '请选择结束时间'；validateTimeRange(form.startTime, form.endTime) 不通过 → '开始时间必须小于结束时间'。 → 结果：任一校验失败仅弹 warning，不发起创建请求。 （`src/views/notice/task/taskDetail.vue#L508-L516`）
  2. 条件：仅在上述校验全部通过后 → 组装 params = {...this.form, targetId: this.form.orgId, shId: this.$getShId()}；若 ![4, 5].includes(this.form.executeType) 则 params.orgId = this.form.orgId，否则 delete params.orgId；随后 createTask(params)（http.json）创建任务。（`callId`: notice__taskDetail__c017__createTask） → 结果：errno !== 0 时 this.$message.warning(res.errmsg) 停留在表单；成功时提示「创建任务成功」继续下一步。 （`src/views/notice/task/taskDetail.vue#L518-L531`）
  3. 条件：仅在创建成功（res.errno === 0）后 → 先 this.$closeTagView() 关闭当前标签（提交 SET_NEED_REFRESH 并 dispatch delVisitedViews），再 this.$router.go(-1) 返回上一页。 → 结果：当前任务详情标签页被移除，浏览器历史回退一页（通常回到上一级页，如 /notice/taskList）。 （`src/views/notice/task/taskDetail.vue#L531-L534`, `src/common/index.js#L250-L260`）

### 执行人名单按执行主体名称搜索（`flow_search_member`）
- **触发入口**：`请输入执行主体名称（搜索输入框 / 追加搜索按钮）` / `@clear="handleSearch" @keyup.enter.native="handleSearch"，追加按钮 @click="handleSearch"`（`src/views/notice/task/components/TaskMemberTable.vue#L3-L14`）
- **前置条件**：名单区块已渲染（详情态 isEdit && detailLoaded）
  1. 条件：无条件 → handleSearch 把 currentPage 重置为 1 后调用 fetchList()；fetchList 按 sourceBizType === 'activityVote' 决定请求 activityVoteExecutorList（关键词字段 keyword）还是 taskExecutorList（关键词字段 memberName）。（`callId`: notice__taskDetail__c001__activityVoteExecutorList, notice__taskDetail__c002__taskExecutorList） → 结果：列表按 searchMemberName 过滤后整体替换（res = res.data || {}；list / total 回写），loading 在 finally 中复位。 （`src/views/notice/task/components/TaskMemberTable.vue#L206-L209`, `src/views/notice/task/components/TaskMemberTable.vue#L213-L240`）

### 执行人名单翻页与调整每页条数（`flow_member_pagination`）
- **触发入口**：`名单分页器（页码 / 每页条数）` / `@current-change="handlePageChange" @size-change="handleSizeChange"`（`src/views/notice/task/components/TaskMemberTable.vue#L81-L90`）
- **前置条件**：名单区块已渲染且 total 决定分页页数
  1. 条件：仅在触发 @current-change 时 → handlePageChange(page) 置 currentPage = page 后调用 fetchList()。（`callId`: notice__taskDetail__c001__activityVoteExecutorList, notice__taskDetail__c002__taskExecutorList） → 结果：按新页码重新拉取该 Tab 的名单数据。 （`src/views/notice/task/components/TaskMemberTable.vue#L197-L200`）
  2. 条件：仅在触发 @size-change 时 → handleSizeChange(size) 置 pageSize = size、currentPage = 1 后调用 fetchList()。（`callId`: notice__taskDetail__c001__activityVoteExecutorList, notice__taskDetail__c002__taskExecutorList） → 结果：按新页大小并回到第 1 页重新拉取名单。 （`src/views/notice/task/components/TaskMemberTable.vue#L201-L205`）

### 对单个执行主体发送消息通知（`flow_notice_single`）
- **触发入口**：`消息通知（企业会员主体为下拉：通知代表人 / 通知联络人；其余主体为按钮）` / `@command="command => handleNotice(command, scope.row)"（下拉）/ @click="handleNotice('1', scope.row)"（按钮）`（`src/views/notice/task/components/TaskMemberTable.vue#L60-L78`）
- **前置条件**：当前 Tab 为「未完成」：v-if="type === 'unfinished' && isMemberCompany(scope.row)" 出下拉，v-else-if="type === 'unfinished'" 出按钮；「已完成」Tab 无该入口；isMemberCompany(row) 为真（row.subjectType === 1 && row.memberType === 2）时可选 command='1'（通知代表人）或 command='3'（通知联络人）；二次确认弹窗点击「确定」
  1. 条件：无条件（command 事件触发后立即执行） → handleNotice(userType, row) 按 targetText = isMemberCompany(row) ? (String(userType) === '1' ? '代表人' : '联络人') : '执行人' 计算文案，并 this.$confirm(`确认发送通知给${targetText}吗?`, '提示', {type: 'warning'}) 二次确认；取消时 .catch(() => {}) 静默结束。 → 结果：用户取消不发起任何请求；点击确定继续下一步。 （`src/views/notice/task/components/TaskMemberTable.vue#L244-L252`）
  2. 条件：仅在二次确认被确定后 → 打开全屏 this.$loading({lock: true, text: '发送中...'})，并 noticeSingle({executorId: row.id, userType, shId: this.$getShId()}) 发送单人通知。（`callId`: notice__taskDetail__c003__noticeSingle） → 结果：返回后关闭 loading；res.errno !== 0 时 warning(res.errmsg)，成功提示「通知发送成功」；请求异常时提示「通知发送失败」。 （`src/views/notice/task/components/TaskMemberTable.vue#L253-L271`）

### 批量通知选中的执行主体（`flow_batch_notice`）
- **触发入口**：`批量通知（xhy-table 的 #batch 插槽）` / `@click="batchNotice"`（`src/views/notice/task/components/TaskMemberTable.vue#L24-L28`）
- **前置条件**：「批量通知」位于 TaskMemberTable 传给共享组件 xhy-table 的 #batch 插槽内，xhy-table 仅当 showBatch（自身 selectedRows.length && $slots.batch && $slots.batch.length）为真时渲染批量操作条与插槽内容——即必须先勾选至少 1 行，按钮才会出现；已在「未完成」Tab（选择列 v-if="type === 'unfinished'"，因此只有该 Tab 能勾选）勾选记录，@selection-change 维护 selectedRows；二次确认 `确认通知选中的 N 个执行主体吗?` 点击「确定」
  1. 条件：仅在 this.selectedRows.length 为 0 时（代码内防御分支：未勾选时 xhy-table 不渲染「批量通知」按钮，正常 UI 操作无法进入该分支） → 直接 return this.$message.warning('请选择要通知的执行主体')，不弹确认框也不发请求。 → 结果：提示「请选择要通知的执行主体」并终止流程；由于按钮本身受 xhy-table 的 showBatch 门控，该分支只在代码层面兜底，正常勾选/取消勾选操作走不到。 （`src/views/notice/task/components/TaskMemberTable.vue#L274-L276`, `src/components/xhyTable/xhyTable.vue#L4-L7`, `src/components/xhyTable/xhyTable.vue#L41-L45`）
  2. 条件：仅在已选中记录且确认弹窗被确定后 → 打开全屏 loading，调用 taskNoticeBatch({shId: this.$getShId(), taskId: this.taskId, executorIds: this.selectedRows.map(row => row.id).join(',')}) 批量发送。（`callId`: notice__taskDetail__c004__taskNoticeBatch） → 结果：errno !== 0 时 warning(res.errmsg)；成功时取 res.data 的 {success = 0, skip = 0}，skip 非 0 追加「，跳过 N 条（无执行人或已完成）」，提示「通知成功 N 条…」，随后 clearSelection() 清空勾选。请求异常（网络失败）时走 .catch：关闭 loading 并 this.$message.error('批量通知发送失败')。 （`src/views/notice/task/components/TaskMemberTable.vue#L277-L299`）
  3. 条件：仅在批量通知成功后（与上一步同链式顺序） → 调用 fetchList() 刷新当前 Tab 名单。（`callId`: notice__taskDetail__c001__activityVoteExecutorList, notice__taskDetail__c002__taskExecutorList） → 结果：名单按当前 sourceBizType 重新拉取，total 与父级 Tab 计数同步更新。 （`src/views/notice/task/components/TaskMemberTable.vue#L300`）

### 查看某个执行主体的通知记录（`flow_open_message_record`）
- **触发入口**：`通知记录` / `@click="openMessageRecord(scope.row)"`（`src/views/notice/task/components/TaskMemberTable.vue#L76`）
- **前置条件**：名单行存在（「未完成」「已完成」两个 Tab 都有该按钮，无类型限制）
  1. 条件：无条件（先打开弹窗，再按 row.id 是否为空决定是否请求） → openMessageRecord(row) 置 recordRow = row || {}、recordVisible = true、recordList = []；若 !row?.id 直接 return，否则置 recordLoading = true 并调用 taskMessageRecord({executorId: row.id, shId: this.$getShId()})。（`callId`: notice__taskDetail__c005__taskMessageRecord） → 结果：弹窗标题区展示任务名称、执行主体、执行人、手机号；res.errno !== 0 时 warning 且列表为空；成功时 recordList = res.data || []，finally 复位 recordLoading。 （`src/views/notice/task/components/TaskMemberTable.vue#L312-L327`, `src/views/notice/task/components/TaskMemberTable.vue#L93-L125`）

### 点击执行主体打开会员资料抽屉（`flow_open_member_drawer`）
- **触发入口**：`执行主体（{{ row.memberName || '—' }}）` / `@click="openSubject(row)"`（`src/views/notice/task/components/TaskMemberTable.vue#L41-L47`）
- **前置条件**：canOpenMember(row) 为真：row.subjectType === 1 && !isIdEmpty(row.subjectId)（此时执行主体文本才带可点击链接样式 xhy-link-o）
  1. 条件：仅在 canOpenMember(row) 为真 → openSubject 调用全局 mixin 方法 this.drawerOpen({type: 'toMember', idObj: {memberId: row.subjectId}})；drawerOpen 先校验 memberId 非空，再在 $nextTick 中取 this.$refs.memberDrawer 并执行 openDrawer(idObj)。 → 结果：弹出会员资料抽屉（模板中的 <member-drawer ref="memberDrawer">，由 Vue.mixin(commonMixins) 全局注册），抽屉内部的资料加载与跟进记录弹窗逻辑由其自身发起。 （`src/views/notice/task/components/TaskMemberTable.vue#L91`, `src/views/notice/task/components/TaskMemberTable.vue#L333-L339`, `src/common/mixins/commonMixins.js#L38-L59`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `notice__taskDetail__c001__activityVoteExecutorList` | fetchList | `GET /admin/activityVote/executors` | `d309e9a6311785d9f22f317173eb3e42e189b21bf8de02b4fc1658767970b9f2` | - | `src/views/notice/task/components/TaskMemberTable.vue#L217-L223` |
| `notice__taskDetail__c002__taskExecutorList` | fetchList | `GET /admin/task/executorList` | `a5c08b7748f6a8c797a01786c0ab0ab884b0fb130db6eea795ab12ba33bd9494` | - | `src/views/notice/task/components/TaskMemberTable.vue#L224-L231` |
| `notice__taskDetail__c003__noticeSingle` | 消息通知 | `POST /admin/task/noticeSingle` | `67b6d9be6e464822cf5f4a99750f892c9173616d4c9484fb0541754bf7703db1` | - | `src/views/notice/task/components/TaskMemberTable.vue#L259-L263` |
| `notice__taskDetail__c004__taskNoticeBatch` | 批量通知 | `POST /admin/task/noticeBatch` | `ad27e4eb716c6cb95a63d8bd1968fb0d36068856f0cbb570b14f26eb219b38c4` | if (!this.selectedRows.length) { return this.$message.warning('请选择要通知的执行主体') } | `src/views/notice/task/components/TaskMemberTable.vue#L289-L293` |
| `notice__taskDetail__c005__taskMessageRecord` | 通知记录 | `GET /admin/task/messageRecord` | `74b9fe5befb715b95fa7259b794437b1c64963d125feba6eaece2fdca4a24096` | if (!row?.id) return | `src/views/notice/task/components/TaskMemberTable.vue#L318-L321` |
| `notice__taskDetail__c006__organizationList` | getExecutorOptions | `GET /admin/organization/list` | `7338d68085f661ee4d5057701d3ee8ece39a8bd916517f125b362bf3a1e09bd1` | if (this.form.executeType === 1 \|\| this.form.executeType === 2) | `src/views/notice/task/taskDetail.vue#L274-L277` |
| `notice__taskDetail__c007__organizationBranchList` | getExecutorOptions | `GET /admin/organization/branchList` | `a7861f0f06b3f75d1393bb31ffaaa68abdcbf9f3b69de84cc2c0e0393859f4ae` | if (this.form.executeType === 1 \|\| this.form.executeType === 2) { const res = await organizationList({ ; if (this.form.executeType === 3) | `src/views/notice/task/taskDetail.vue#L286-L292` |
| `notice__taskDetail__c008__userGroupList` | getExecutorOptions | `GET /admin/process/userGroupList` | `fc66434441a32012c0f2146e00026c411e919f8d74f9172dda879394ab281479` | if (this.form.executeType === 1 \|\| this.form.executeType === 2) { const res = await organizationList({ ; if (this.form.executeType === 3) { if (this.$independentBranch) return c... | `src/views/notice/task/taskDetail.vue#L302-L308` |
| `notice__taskDetail__c009__voteGroupDetail` | loadVoteGroupSetting | `GET /admin/vote/groupDetail` | `0d36c9727215b110db9ec5cdda9195767c32a613d05a10c6addbdfc96b697308` | if (!this.showVoteSettings) { this.resetVoteSettings() return } | `src/views/notice/task/taskDetail.vue#L343-L346` |
| `notice__taskDetail__c010__updateGroupSwitch` | onVoteSettingChange | `POST /admin/vote/updateGroupSwitch` | `e37f429638ca3f09578acacc0f24cbe6d166b4f62ef3b8aa1565fbacb07175cc` | if (!this.showVoteSettings) return | `src/views/notice/task/taskDetail.vue#L369-L372` |
| `notice__taskDetail__c011__questionList` | getLinkList | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | if (this.form?.linkType === 18) | `src/views/notice/task/taskDetail.vue#L391-L396` |
| `notice__taskDetail__c012__voteGroupList` | getLinkList | `GET /admin/vote/groupList` | `6f39deebfd2a69242356b2afae4e28bceb4fa6568ad359986664dfcc09de332d` | else of if (this.form?.linkType === 18) | `src/views/notice/task/taskDetail.vue#L406-L411` |
| `notice__taskDetail__c013__taskDetail` | 初始化/加载 | `GET /admin/task/detail` | `5bcba0638fed7701b0c3113688e74a861ef4dd57bc9858d3edfea515dbcc4611` | - | `src/views/notice/task/taskDetail.vue#L424-L427` |
| `notice__taskDetail__c014__updateTakTitle` | <top_level> | `POST /admin/task/updateTakTitle` | `b7fa733d2760d93946a5922406adca0dede3cd4294866faa56b7273bd124f8b6` | - | `src/views/notice/task/taskDetail.vue#L464-L468` |
| `notice__taskDetail__c015__updateStartTime` | <top_level> | `POST /admin/task/updateStartTime` | `d876d2c783b4ed8149e6f678184a227b65ad3a4652059e2ccda928f7c4fd4dd3` | - | `src/views/notice/task/taskDetail.vue#L481-L485` |
| `notice__taskDetail__c016__updateEndTime` | <top_level> | `POST /admin/task/updateEndTime` | `bdece7116700b5d0583629084284500f7f5a8be3dfb4f597ef996dc3ef8f124b` | - | `src/views/notice/task/taskDetail.vue#L499-L503` |
| `notice__taskDetail__c017__createTask` | 保 存 | `POST /admin/task/create` | `b5d3fb605ace86aebb9f80d6a416239f9258086d6473fd72a126f45cef0f8516` | if (!this.form.endTime) return this.$message.warning('请选择结束时间') ; if (!this.validateTimeRange(this.form.startTime, this.form.endTime)) { return this.$message.warning('开始时间必须小于结束 | `src/views/notice/task/taskDetail.vue#L529` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `notice__taskDetail__c007__organizationBranchList` | `data.list` | `list` | 是 | - | `src/views/notice/task/taskDetail.vue#L293` |
| `notice__taskDetail__c008__userGroupList` | `data.list` | `list` | 是 | - | `src/views/notice/task/taskDetail.vue#L309` |
| `notice__taskDetail__c009__voteGroupDetail` | `data.handSigned` | `handSigned` | 是 | - | `src/views/notice/task/taskDetail.vue#L348` |
| `notice__taskDetail__c009__voteGroupDetail` | `data.noAbstain` | `noAbstain` | 是 | - | `src/views/notice/task/taskDetail.vue#L349` |
| `notice__taskDetail__c009__voteGroupDetail` | `data.needVoteNote` | `needVoteNote` | 是 | - | `src/views/notice/task/taskDetail.vue#L350` |
| `notice__taskDetail__c011__questionList` | `data.list` | `list` | 是 | - | `src/views/notice/task/taskDetail.vue#L397` |
| `notice__taskDetail__c012__voteGroupList` | `data.list` | `list` | 是 | - | `src/views/notice/task/taskDetail.vue#L412` |
| `notice__taskDetail__c013__taskDetail` | `data.linkType` | `linkType` | 是 | - | `src/views/notice/task/taskDetail.vue#L431` |
| `notice__taskDetail__c013__taskDetail` | `data.linkId` | `linkId` | 是 | - | `src/views/notice/task/taskDetail.vue#L432` |
| `notice__taskDetail__c013__taskDetail` | `data.executeType` | `executeType` | 是 | - | `src/views/notice/task/taskDetail.vue#L433` |
| `notice__taskDetail__c013__taskDetail` | `data.targetId` | `targetId` | 是 | - | `src/views/notice/task/taskDetail.vue#L434` |
| `notice__taskDetail__c013__taskDetail` | `data.orgId` | `orgId` | 是 | - | `src/views/notice/task/taskDetail.vue#L434` |
| `notice__taskDetail__c013__taskDetail` | `data.targetId` | `targetId` | 是 | - | `src/views/notice/task/taskDetail.vue#L435` |
| `notice__taskDetail__c013__taskDetail` | `data.orgId` | `orgId` | 是 | - | `src/views/notice/task/taskDetail.vue#L435` |
| `notice__taskDetail__c013__taskDetail` | `data.title` | `title` | 是 | - | `src/views/notice/task/taskDetail.vue#L436` |
| `notice__taskDetail__c013__taskDetail` | `data.startTime` | `startTime` | 是 | - | `src/views/notice/task/taskDetail.vue#L437` |
| `notice__taskDetail__c013__taskDetail` | `data.endTime` | `endTime` | 是 | - | `src/views/notice/task/taskDetail.vue#L438` |
| `notice__taskDetail__c013__taskDetail` | `data.sourceBizType` | `sourceBizType` | 是 | - | `src/views/notice/task/taskDetail.vue#L440` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **调用全局抽屉**：`toMember` -> `comp__components__xhyDrawer__memberDrawer`
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/notice/task/taskDetail.vue#L533`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：新建态用 fixed-bottom-btn 承载底部固定悬浮的「保 存」按钮（slot name="btn"），容器 fixed 定位且宽度随 Vuex navHidden（64px / 210px）计算，保证长表单滚动时保存入口常驻。（`src/views/notice/task/taskDetail.vue#L152-L156`, `src/components/util/fixedBottomBtn.vue#L1-L11`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：执行人名单表格封装在共享组件 xhy-table 中：TaskMemberTable 通过 #batch 插槽放「批量通知」、#column 插槽声明列，绑定 @selection-change 维护 selectedRows；xhy-table 的 showBatch 计算属性（自身 selectedRows.length && $slots.batch）决定批量操作条是否渲染，未勾选行时「批量通知」按钮不可见；清空勾选走 $refs[`table_${type}`].clearSelection()（xhy-table 在 mounted 中把内部 el-table 的方法挂到自身上）。（`src/views/notice/task/components/TaskMemberTable.vue#L16-L31`, `src/views/notice/task/components/TaskMemberTable.vue#L307-L311`, `src/components/xhyTable/xhyTable.vue#L4-L7`, `src/components/xhyTable/xhyTable.vue#L41-L45`, `src/components/xhyTable/xhyTable.vue#L75-L83`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer`：点击执行主体时通过全局 mixin drawerOpen({type: 'toMember', idObj: {memberId}}) 唤起会员资料抽屉（drawerType=toMember），组件实例由 <member-drawer ref="memberDrawer"> 挂载。（`src/views/notice/task/components/TaskMemberTable.vue#L91`, `src/views/notice/task/components/TaskMemberTable.vue#L336-L339`, `src/common/mixins/commonMixins.js#L38-L59`, `src/main.js#L62-L63`）
- **[vuex_write]** `Vuex:tagsView / SET_NEED_REFRESH`：saveTask 创建成功后调用 $closeTagView()：commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', view) 移除当前任务详情标签页。（`src/views/notice/task/taskDetail.vue#L532`, `src/common/index.js#L250-L260`）
- **[route_navigation]** `go(-1)`：saveTask 创建成功后执行 this.$router.go(-1) 返回/回退到上一页（通常为上级任务列表页）。（`src/views/notice/task/taskDetail.vue#L533`）

- **边界/异常**：/admin/task/detail 返回 res.errno !== 0 → getTaskDetail 内 this.$message.warning(res.errmsg) 后直接 return，不回填 form、也不把 detailLoaded 置 true，导致 v-if="isEdit && detailLoaded" 不成立，执行人名单两个 Tab 不渲染。（`src/views/notice/task/taskDetail.vue#L427-L429`, `src/views/notice/task/taskDetail.vue#L159`）
- **边界/异常**：getExecutorOptions 时 form.executeType === 3 且 this.$independentBranch 为真 → 方法在 organizationBranchList 之前直接 return，executorOptions 保持空数组（同时 computed executeTypeOptions 也已把「专委会」过滤掉），执行对象列表无候选可选。（`src/views/notice/task/taskDetail.vue#L284-L285`, `src/views/notice/task/taskDetail.vue#L238-L243`）
- **边界/异常**：/admin/organization/branchList 返回结构为 res.data 而非 res.data.list → getExecutorOptions 用 const list = res?.data?.list || res?.data || [] 兼容两种结构，并过滤掉 item.id 为空的项，避免脏选项。（`src/views/notice/task/taskDetail.vue#L286-L299`）
- **边界/异常**：详情态（.query.id 非空）首屏两次调用 getExecutorOptions() → created 中第一次调用（L253）未被 await，调用时 form.executeType 还是默认 1，按会员大会分支发 organizationList；taskDetail 回填后在同一 .then 内（L443）再按回填后的 executeType 发第二次（可能是 organizationList/organizationBranchList/userGroupList）。两次请求并发，各自先清空 executorOptions、在 await 返回后才写入映射结果，源码没有请求序号或取消机制——若首次 organizationList 晚于第二次返回，执行对象列表会被旧的会员大会候选覆盖。（`src/views/notice/task/taskDetail.vue#L253`, `src/views/notice/task/taskDetail.vue#L271-L283`, `src/views/notice/task/taskDetail.vue#L442-L446`）
- **边界/异常**：showVoteSettings 为假（非议事表决或尚未选择表决分组） → loadVoteGroupSetting 不发请求直接 resetVoteSettings()（三个开关置 false）；onVoteSettingChange 也因 !showVoteSettings 直接 return，不会调用 updateGroupSwitch。（`src/views/notice/task/taskDetail.vue#L337-L340`, `src/views/notice/task/taskDetail.vue#L366-L367`）
- **边界/异常**：voteGroupDetail 返回 errno !== 0、无 data 或请求异常 → 统一走 resetVoteSettings() 把表决时手写签字/禁止弃权/填写反对意见回落到 false（catch 与 else 分支一致），finally 中复位 voteGroupLoading。（`src/views/notice/task/taskDetail.vue#L347-L358`）
- **边界/异常**：updateGroupSwitch 返回 errno !== 0 或请求抛错 → 把对应本地开关回滚为 !val（this[localKey] = !val），并弹出 res.errmsg || '更新失败' / '更新失败'，界面与后端配置保持一致。（`src/views/notice/task/taskDetail.vue#L369-L381`）
- **边界/异常**：新建态（$route.query.id 为空）修改任务名称、开始时间或结束时间 → 三个 handle*Change 方法首行都是 if (!this.isEdit) return，不发 updateTakTitle / updateStartTime / updateEndTime，表单值仅本地保留，等「保 存」时随 createTask 一起提交。（`src/views/notice/task/taskDetail.vue#L462`, `src/views/notice/task/taskDetail.vue#L474`, `src/views/notice/task/taskDetail.vue#L491`）
- **边界/异常**：saveTask 时 form.linkType === 5（会费缴纳）且未选关联任务 → 校验 form.linkType !== 5 && !form.linkId 被短路，不会因 linkId 为空而拦截；但执行对象、任务名称、结束时间、时间区间仍逐项校验。（`src/views/notice/task/taskDetail.vue#L509-L516`）
- **边界/异常**：TaskMemberTable 的 sourceBizType prop 在挂载后发生变化 → watch sourceBizType（非 immediate）会把 currentPage 重置为 1 并重新 fetchList()，从 taskExecutorList 切到 activityVoteExecutorList；父级用 isEdit && detailLoaded 门控保证首挂载时值已就绪，正常流程不会先按普通任务查一次（源码注释亦然）。（`src/views/notice/task/components/TaskMemberTable.vue#L182-L191`, `src/views/notice/task/taskDetail.vue#L158-L159`）
- **边界/异常**：「通知记录」行数据 row.id 为空 → openMessageRecord 仍会打开弹窗并把 recordList 置空（recordRow 已赋值），但 if (!row?.id) return 使 taskMessageRecord 不发出，表格呈现空列表。（`src/views/notice/task/components/TaskMemberTable.vue#L312-L317`）
- **边界/异常**：方法 messageNotifications(row) → 方法体为空且模板中没有任何 @click / 事件绑定指向它——未绑定、无入口、不可达（死代码），不产生任何请求或界面反馈。（`src/views/notice/task/taskDetail.vue#L449-L451`）
- **边界/异常**：organizationList（经 http.resFn 解包）业务失败，或本页其余链式接口（taskDetail / getLinkList / updateTakTitle / updateStartTime / updateEndTime / createTask / TaskMemberTable.fetchList / openMessageRecord）发生网络异常 → organizationList 的 errno 失败由 resFn 先弹全局 warning 再 reject，getExecutorOptions 中 await 之后的候选映射不会执行（executorOptions 停留空数组）；其余方法只挂 .then（fetchList、openMessageRecord 另用 .finally 复位 loading），成功回调中的回填/成功提示/$closeTagView + go(-1) 均不执行，且这些调用点都没有 .catch，rejection 成为未捕获拒绝（页面无兜底，仅全局 axios 响应拦截器对网络异常统一弹「后台不能连接，请检查网络或联系协会易系统管理员」）；noticeSingle、taskNoticeBatch 例外，各自 .catch 会关闭 loading 并分别提示「通知发送失败」「批量通知发送失败」。（`src/views/notice/task/taskDetail.vue#L271-L283`, `src/views/notice/task/taskDetail.vue#L423-L447`, `src/views/notice/task/taskDetail.vue#L461-L507`, `src/views/notice/task/taskDetail.vue#L529-L534`, `src/views/notice/task/components/TaskMemberTable.vue#L232-L239`, `src/views/notice/task/components/TaskMemberTable.vue#L318-L326`, `src/plugins/axios.js#L177-L197`, `src/plugins/axios.js#L264-L285`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：会员资料抽屉（comp__components__xhyDrawer__memberDrawer，drawerType=toMember）经全局 mixin drawerOpen 打开后，其内部会员资料加载、跟进记录弹窗等交互与接口未展开在本页切片内，因此未在本页逐步叙述。（`src/views/notice/task/components/TaskMemberTable.vue#L333-L339`, `src/common/mixins/commonMixins.js#L38-L59`）
- **[runtime_dependent]**（`refId=None`）：名单行内「消息通知」形态（下拉选代表人/联络人 vs 直接通知执行人）、执行主体是否可点击打开抽屉，均由后端返回的 subjectType / memberType / subjectId 运行时决定（isMemberCompany、canOpenMember），前端仅按数据分支渲染。（`src/views/notice/task/components/TaskMemberTable.vue#L62-L75`, `src/views/notice/task/components/TaskMemberTable.vue#L241-L243`, `src/views/notice/task/components/TaskMemberTable.vue#L333-L335`）
