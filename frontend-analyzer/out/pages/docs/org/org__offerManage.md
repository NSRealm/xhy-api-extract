# `/org/offerManage` — 机构管理 > 任职管理

- **`pageId`**：`org__offerManage` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/organization/offerManage.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L971-L979`

## 一、页面概览

「任职管理」页（/org/offerManage）位于「机构管理 -> 任职管理」，是某个分支机构（或总会）的任职申请、任职候选与正式任职一体化管理页。左侧菜单显隐由后端 res.path 动态计算，但不影响已登录用户通过 URL 直达，本路由也无 meta.adminPerm 级别限制。首屏 created 调用 loadPage 先按源码顺序并发拉取机构换届状态、职务列表与历届列表，再按 activeTab 加载任职申请列表或候选人列表；候选人的添加、单条/批量转正与淘汰、文件导入、从本届正式任职一键带入，以及换届与新增届次分别调用 /admin/memberOffer/* 与 /admin/organization/* 系列接口。正式任职页签内嵌共享组件 member-offer-list，候选人表格使用 xhy-table，添加候选人弹窗用 chose-member-user 选择会籍；跨页跳转覆盖 /org/branchList、/user/auditOffer、/org/offerVoteList。

## 二、四层权限与入口约束

- **访问入口**：由左侧导航「机构管理 -> 分支机构」（/org/branchList）列表行内的「任职管理」按钮或「候选人数量」列数字按钮进入本页：orgSetting.vue 的 goOfferManage 携带 query 的 branchId、branchName、tab='candidate'（loadPage 读取 this.$route.query）；后端下发 /org/offerManage 菜单路径时，左侧导航「机构管理」下也会出现「任职管理」入口；页头「返回」按钮以 $router.push('/org/branchList') 回到分支机构页。已登录用户也可直接通过地址栏访问 /org/offerManage。
- **URL 参数**：branchId=分支机构 ID（loadPage 读取 $route.query.branchId：undefined 或空串时置 0，即总会；否则 Number 转换）；branchName=分支机构名称（$route.query.branchName，缺省为「分支机构」；organizationBranchInfo 返回 res.data.branchName 时以其覆盖）；tab=初始页签（$route.query.tab 存在时覆盖默认 activeTab='candidate'；取 'apply' 走任职申请列表，取 'candidate' 走候选人列表）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/offerManage`） · 静态隐藏：`True`
- 静态路由条目声明了 meta.hidden: true（src/router/index.js 第 975-978 行）且未配置 meta.adminPerm、不在硬编码隐藏名单内；由于本路由属于 asyncRouterMap 且受后端菜单路径控制，左侧菜单显隐在 permission.js 第 42-44 行按 `child.meta.adminPerm ? ... : !checkPathExistence(role, route[i].path, path)` 重算——后端返回的 res.path 含 /org/offerManage 时显示，未返回时隐藏
- 上述 meta.hidden 重算只决定左侧导航里是否出现该菜单项，不影响本路由的动态注册与地址栏访问

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在白名单内（isWhiteList 为 false），requiresLogin 为 true：permission.js 第 158-168 行在缺少 shId / adminId / Authorization 时统一 next({ path: '/login' })，未登录访客无法进入
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched 中的 meta.adminPerm 拦截（第 170-178 行）；本路由 meta 未声明 adminPerm，故不做管理员级别拦截，也不依据后端菜单路径拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 页头「总会」标签仅在 branchId === 0 时展示（v-if="branchId === 0"）
- 「换届中」标签与「一键换届」按钮仅在 isChanging（computed 为 Number(changeoverStatus) === 1）时展示（v-if="isChanging"）
- 候选人表格批量区「批量转正」仅在 !isChanging 时渲染（v-if="!isChanging"），「批量淘汰」自身无 v-if；两者都位于 xhy-table 的 #batch 插槽，xhy-table 的 showBatch = selectedRows.length && $slots.batch && $slots.batch.length 使整个批量区只在表格有勾选行时出现
- 行内「转正」按钮仅在 !isChanging && Number(scope.row.candidateStatus) === 0 时展示；行内「淘汰」按钮仅在 Number(scope.row.candidateStatus) === 0 时展示
- 候选表格勾选框 selectable 由 canSelectCandidate 判定，只有 Number(row.candidateStatus) === 0 的待候选行可被勾选，批量按钮只处理这些行
- 添加候选人弹窗内「人员」下拉在 Number(addForm.memberType) === 1（所选会籍为个人会员）时 disabled，锁定为会籍本人
- 任职候选分页仅在 candidateTotal > 0 时渲染（v-if="candidateTotal > 0"），任职申请分页仅在 applyTotal > 0 时渲染（v-if="applyTotal > 0"）
- 「正式任职」页签声明 lazy，member-offer-list 只在该页签首次被激活时挂载

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：15 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 15 条接口调用均命中 xhy-api 后端契约路由（MATCHED_EXACT），受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 保护；其中 14 条经 http.get / http.post / http.json 发出，由全局 Axios 封装在发包前注入 shId / branchId 公共参数并附加 MD5 签名（sign / signTimeStamp 请求头）；例外是 c013 候选人导入 POST /admin/memberOffer/candidate/import，它走 http.upload 以 multipart/form-data 提交（shId / branchId 在 api/memberOffer.js 里显式 append 进 FormData），只设置 Content-Type 头、不附加 sign / signTimeStamp。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 直接调用 this.loadPage()） → created 调用 loadPage()：先解析 this.$route.query 得到 branchId（undefined 或空串时置 0）、branchName（缺省「分支机构」）与 activeTab（query.tab 存在则覆盖），随后按源码顺序调用 loadBranchInfo()、loadJobs()、loadSessions()——三者均为 async 但都未加 await，三个请求按源码顺序同步发起、异步并发完成。（覆盖 `callId`: org__offerManage__c001__organizationBranchInfo, org__offerManage__c002__memberJobList, org__offerManage__c003__organizationSessions）；结果：organizationBranchInfo 返回 errno === 0 时写入 changeoverStatus（res.data?.changeoverStatus || 0）并可用 res.data.branchName 覆盖页头名称，决定「换届中」标签与「一键换届」按钮是否出现；/admin/job/listV2（type: 2）的 res.data.list（或 res.data）写入 jobList，供「拟任职」下拉；/admin/organization/sessions 的 res.data 映射为带 label「第N届」的 sessions 数组，供换届弹窗与当前届计算。loadJobs / loadSessions 在 res.errno !== 0 时直接 return，保持原值（首次加载失败时 jobList / sessions 为空数组，后续失败则沿用上一次的值）。 （证据：`src/views/member/organization/offerManage.vue#L288-L290`, `src/views/member/organization/offerManage.vue#L340-L352`, `src/views/member/organization/offerManage.vue#L360-L382`）
2. **[created]** 条件：无条件（loadPage 内位于三个 load 调用之后顺序执行） → 执行 this.offerListKey += 1，用于给「正式任职」页签内嵌的 member-offer-list 换 key（:key="offerListKey"）。该页签声明 lazy：默认 activeTab='candidate' 时首屏不挂载，换 key 在后续首次激活时生效（若 query.tab='offer'，首屏即以递增后的 key 挂载）；已挂载后再次 loadPage 会通过 key 变化触发组件重建。；结果：内嵌正式任职列表按当前 branchId（:embed-branch-id="branchId"）重建；该组件 created 中只发起 memberJobList（/admin/job/listV2）与 offerList 两个网络请求，其余查询/写接口由组件内交互触发（其 API 调用点共 12 个）。 （证据：`src/views/member/organization/offerManage.vue#L348-L349`, `src/views/member/organization/offerManage.vue#L103-L105`, `src/views/member/memberOffer/memberOfferList.vue#L624-L630`, `src/views/member/memberOffer/memberOfferList.vue#L1128-L1134`, `src/views/member/memberOffer/memberOfferList.vue#L1207-L1227`）
3. **[created]** 条件：无条件；按 activeTab 二选一：activeTab === 'apply' 时走 loadApplyList()，activeTab === 'candidate' 时走 loadCandidateList()（默认 activeTab 为 'candidate'，故首屏默认加载候选人列表） → loadPage 末尾按 activeTab 条件调用：loadApplyList() 发送 GET /admin/memberOffer/applyList（shId、branchId、page=applyPage、limit=applySize），loadCandidateList() 发送 GET /admin/memberOffer/candidate/list（shId、branchId、candidateStatus、keyword、page=candidatePage、size=candidateSize）。（覆盖 `callId`: org__offerManage__c004__offerApplyList, org__offerManage__c007__offerCandidateList）；结果：任职申请列表写入 applyList / applyTotal（取 res.list / res.count），候选列表写入 candidateList / candidateTotal；候选人表格由共享组件 xhy-table 渲染（含 #batch 批量按钮插槽与 #column 列插槽），并据 candidateTotal 决定分页是否出现。 （证据：`src/views/member/organization/offerManage.vue#L350-L351`, `src/views/member/organization/offerManage.vue#L384-L393`, `src/views/member/organization/offerManage.vue#L443-L454`, `src/views/member/organization/offerManage.vue#L61-L68`）

## 四、用户核心交互流

### 切换任职申请 / 任职候选 / 正式任职页签（`flow_switch_tab`）
- **触发入口**：`el-tabs 页签（任职申请、任职候选、正式任职）` / `@tab-click="onTabClick"`（`src/views/member/organization/offerManage.vue#L15-L16`）
  1. 条件：仅在点击「任职申请」页签、页面名 name === 'apply' 时 → onTabClick 取 tab.paneName || tab.name 得到 name，等于 'apply' 时调用 loadApplyList() 重新请求 GET /admin/memberOffer/applyList。（`callId`: org__offerManage__c004__offerApplyList） → 结果：任职申请表格按 applyPage / applySize 刷新，applyTotal 决定分页是否展示。 （`src/views/member/organization/offerManage.vue#L354-L358`, `src/views/member/organization/offerManage.vue#L384-L393`）
  2. 条件：仅在点击「任职候选」页签、页面名 name === 'candidate' 时 → 调用 loadCandidateList()，按当前 candidateStatus 与 candidateKeyword 请求 GET /admin/memberOffer/candidate/list。（`callId`: org__offerManage__c007__offerCandidateList） → 结果：候选人列表与 candidateTotal 刷新，xhy-table 重新渲染候选行。 （`src/views/member/organization/offerManage.vue#L34`, `src/views/member/organization/offerManage.vue#L354-L358`, `src/views/member/organization/offerManage.vue#L443-L454`）
  3. 条件：仅在点击「正式任职」页签时（该页签声明 lazy，首次激活才挂载） → 挂载共享组件 member-offer-list（:key="offerListKey"、:embed-branch-id="branchId"），正式任职的查询与写操作全部由其内部接口完成。 → 结果：渲染正式任职列表；此后 loadPage 递增 offerListKey 会重建该组件，使其按新机构重新请求。 （`src/views/member/organization/offerManage.vue#L103-L105`）

### 按候选状态与关键词筛选候选人（`flow_candidate_filter`）
- **触发入口**：`「候选状态」下拉 / 「姓名、手机号、单位名称」输入框（回车、清空）/ 输入框内的搜索图标按钮` / `@change="onCandidateFilter"；@keyup.enter.native="onCandidateFilter"、@clear="onCandidateFilter"、@click="onCandidateFilter"`（`src/views/member/organization/offerManage.vue#L38-L47`）
  1. 条件：无条件 → onCandidateFilter 先把 candidatePage 置 1、清空 selectedCandidateIds，再调用 loadCandidateList()，按 candidateStatus（0 待候选 / 1 已通过 / 2 淘汰）与 candidateKeyword 请求 GET /admin/memberOffer/candidate/list。（`callId`: org__offerManage__c007__offerCandidateList） → 结果：候选列表回到第一页并按筛选条件刷新，数量文案「数量: candidateTotal」随之更新。 （`src/views/member/organization/offerManage.vue#L37-L47`, `src/views/member/organization/offerManage.vue#L395-L399`, `src/views/member/organization/offerManage.vue#L443-L454`）

### 手动添加任职候选人（`flow_add_candidate`）
- **触发入口**：`「+ 添加候选人」` / `@click="openAdd"`（`src/views/member/organization/offerManage.vue#L50`）
- **前置条件**：「+ 添加候选人」按钮位于「任职候选」页签工具区；弹窗为 xhy-el-dialog，width 520px，标题「添加候选人」
  1. 条件：无条件（点击「+ 添加候选人」） → openAdd() 重置 addForm（userId / jobId / memberId / memberType 全为 null）与 userOptions，置 addVisible = true 打开弹窗，并在 $nextTick 调用 this.$refs.choseMemberUser?.reset() 清空会籍选择组件。 → 结果：「添加候选人」弹窗打开，会籍选择框为空，人员与职务下拉均未选。 （`src/views/member/organization/offerManage.vue#L108-L113`, `src/views/member/organization/offerManage.vue#L480-L485`）
  2. 条件：仅在 chose-member-user 抛出 change 事件时 → changeMemberUser(val) 先以 Number(val?.memberType) === 1 && !!val?.userId 算出 isPersonal，再写入 addForm.memberId = val?.memberId || null 与 addForm.memberType（isPersonal 成立为 1，否则为 null）；isPersonal 成立时 userOptions 收敛为会籍本人（userId / userName / mobile）并直接带入 addForm.userId，不成立时不清空既有 userOptions，人员可自由搜索选择。 → 结果：个人会员场景下「人员」下拉被禁用且锁定为会籍本人（:disabled="Number(addForm.memberType) === 1"）；单位会员/非会员会籍则不锁定人员。 （`src/views/member/organization/offerManage.vue#L110-L120`, `src/views/member/organization/offerManage.vue#L488-L500`）
  3. 条件：仅在「人员」下拉触发 remote-method 且 keyword 非空时 → searchUser(keyword) 置 userLoading = true 并 POST /admin/user/manage/getPersonList（shId、page: 1、size: 20、keyword），返回后置 userLoading = false，res.errno === 0 时把 res.data?.list 写入 userOptions。（`callId`: org__offerManage__c008__getPersonList） → 结果：人员下拉展示按姓名或手机号搜索到的人员候选（label 为 `${username} ${mobile}`）。 （`src/views/member/organization/offerManage.vue#L115-L120`, `src/views/member/organization/offerManage.vue#L503-L510`）
  4. 条件：仅在点击「确定」时；若 !this.addForm.userId || !this.addForm.jobId 则不发起请求 → submitAdd() 先校验人员与职务都已选（否则 this.$message.warning('请选择人员和职务') 并返回），通过后 POST /admin/memberOffer/candidate/add（shId、branchId、userId、jobId、memberId），随后置 addVisible = false、提示「已加入候选」并调用 loadCandidateList() 刷新候选列表。（`callId`: org__offerManage__c009__addOfferCandidate, org__offerManage__c007__offerCandidateList） → 结果：新候选人写入后端，弹窗关闭，候选列表按当前筛选条件刷新。 （`src/views/member/organization/offerManage.vue#L129-L132`, `src/views/member/organization/offerManage.vue#L512-L526`）
  5. 条件：仅在点击「取消」时 → addVisible = false 关闭弹窗，不发起任何请求。 → 结果：弹窗关闭，addForm 中的已填内容不被重置（下次 openAdd 时才清空）。 （`src/views/member/organization/offerManage.vue#L130`）

### 单条候选人转正（`flow_promote_candidate`）
- **触发入口**：`候选行内「转正」` / `@click="promote(scope.row)"`（`src/views/member/organization/offerManage.vue#L90-L91`）
- **前置条件**：按钮仅在 !isChanging && Number(scope.row.candidateStatus) === 0 时渲染（非换届中且该行仍为待候选）；点击后先弹出 $confirm 二次确认
  1. 条件：无条件（在按钮可见的前提下点击） → $confirm(`将「${row.username}」转为正式任职？`, '转正', { type: 'warning' }) 二次确认；确认后 POST /admin/memberOffer/candidate/promote（shId、id = row.id），成功提示「已转正」并调用 loadCandidateList() 刷新。（`callId`: org__offerManage__c010__promoteOfferCandidate, org__offerManage__c007__offerCandidateList） → 结果：该候选人转为正式任职，候选列表刷新；用户取消确认时走 .catch(() => {})，无请求、无提示。 （`src/views/member/organization/offerManage.vue#L90-L91`, `src/views/member/organization/offerManage.vue#L528-L534`）

### 单条候选人淘汰（`flow_eliminate_candidate`）
- **触发入口**：`候选行内「淘汰」` / `@click="removeCandidate(scope.row)"`（`src/views/member/organization/offerManage.vue#L92-L93`）
- **前置条件**：按钮仅在 Number(scope.row.candidateStatus) === 0 时渲染（换届中仍可用）；点击后先弹出 $confirm 二次确认
  1. 条件：无条件（在按钮可见的前提下点击） → $confirm(`淘汰候选「${row.username}」？`, '淘汰', { type: 'warning' }) 二次确认；确认后 POST /admin/memberOffer/candidate/delete（shId、id = row.id），成功提示「已淘汰」并调用 loadCandidateList() 刷新。（`callId`: org__offerManage__c011__deleteOfferCandidate, org__offerManage__c007__offerCandidateList） → 结果：该候选人被淘汰（候选状态置为 2），候选列表刷新；取消确认则无请求。 （`src/views/member/organization/offerManage.vue#L92-L93`, `src/views/member/organization/offerManage.vue#L536-L542`）

### 批量转正所选候选人（`flow_batch_promote`）
- **触发入口**：`xhy-table 批量区「批量转正」` / `@click="batchPromote"`（`src/views/member/organization/offerManage.vue#L65`）
- **前置条件**：「批量转正」仅在 !isChanging 时渲染（v-if="!isChanging"）；所在 xhy-table #batch 批量区整体只在表格有勾选行时渲染（showBatch），未勾选时批量区不可见；需先在候选表格勾选待候选行：勾选框 selectable 由 canSelectCandidate 限定 Number(row.candidateStatus) === 0，@selection-change 只把待候选行的 id 汇入 selectedCandidateIds
  1. 条件：仅在 selectedCandidateIds 非空时继续；为空时 this.$message.warning('请选择待候选记录') 并 return，不发起请求 → $confirm(`将选中的 ${N} 人转为正式任职？`, '批量转正', { type: 'warning' }) 二次确认（N = selectedCandidateIds.length）。 → 结果：确认后进入批量转正请求；取消则走 .catch(() => {})，无请求、无提示。 （`src/views/member/organization/offerManage.vue#L401-L409`, `src/views/member/organization/offerManage.vue#L411-L415`）
  2. 条件：仅在二次确认通过后 → 批量转正候选调用 POST /admin/memberOffer/candidate/batchPromote（shId、branchId、ids = selectedCandidateIds），成功提示「已转正」、清空 selectedCandidateIds 并调用 loadCandidateList() 刷新。（`callId`: org__offerManage__c005__batchPromoteOfferCandidates, org__offerManage__c007__offerCandidateList） → 结果：所选待候选记录批量转为正式任职，候选列表刷新且勾选清空。 （`src/views/member/organization/offerManage.vue#L65`, `src/views/member/organization/offerManage.vue#L416-L424`）

### 批量淘汰所选候选人（`flow_batch_eliminate`）
- **触发入口**：`xhy-table 批量区「批量淘汰」` / `@click="batchEliminate"`（`src/views/member/organization/offerManage.vue#L66`）
- **前置条件**：「批量淘汰」自身无 v-if（换届中也可用）；同样随 xhy-table #batch 批量区只在表格有勾选行时出现；需先在候选表格勾选待候选行（selectedCandidateIds 非空）
  1. 条件：仅在 selectedCandidateIds 非空时继续；为空时 $message.warning('请选择待候选记录') 并 return，不发起请求 → $confirm(`淘汰选中的 ${N} 人？`, '批量淘汰', { type: 'warning' }) 二次确认（N = selectedCandidateIds.length）。 → 结果：确认后进入批量淘汰请求；取消则无请求。 （`src/views/member/organization/offerManage.vue#L427-L431`）
  2. 条件：仅在二次确认通过后 → 批量淘汰调用 POST /admin/memberOffer/candidate/batchDelete（shId、branchId、ids = selectedCandidateIds），成功提示「已淘汰」、清空 selectedCandidateIds 并调用 loadCandidateList() 刷新。（`callId`: org__offerManage__c006__batchDeleteOfferCandidates, org__offerManage__c007__offerCandidateList） → 结果：所选候选人被批量淘汰，候选列表刷新且勾选清空。 （`src/views/member/organization/offerManage.vue#L66`, `src/views/member/organization/offerManage.vue#L432-L440`）

### 从 Excel 文件导入候选人（`flow_import_file`）
- **触发入口**：`「导入」下拉 -> 「从文件导入」` / `@command="onImportCommand"（command = 'file'）`（`src/views/member/organization/offerManage.vue#L51-L57`）
- **前置条件**：下拉菜单位于「任职候选」页签工具区，trigger="click"；「导入候选」弹窗（xhy-el-dialog，width 520px）声明 Excel 表头：姓名、手机号、拟任职职务，按手机号匹配人员
  1. 条件：仅在 command === 'file' 时 → onImportCommand 调用 triggerImport()：置 importFile = null、importVisible = true 打开「导入候选」弹窗；弹窗内 el-upload 设置 :auto-upload="false"、:limit="1"、accept=".xls,.xlsx"，点击「选择文件」仅选取本地文件。 → 结果：弹窗打开并等待选择文件，未选择前提交会被拦截。 （`src/views/member/organization/offerManage.vue#L51-L57`, `src/views/member/organization/offerManage.vue#L135-L140`, `src/views/member/organization/offerManage.vue#L544-L557`）
  2. 条件：仅在 el-upload 触发 on-change 时 → onImportFile(file) 把 file?.raw 存入 this.importFile。 → 结果：提交时以该 File 对象作为导入文件。 （`src/views/member/organization/offerManage.vue#L137-L140`, `src/views/member/organization/offerManage.vue#L578-L580`）
  3. 条件：仅在点击「开始导入」时；若 !this.importFile 则不发起请求 → submitImport() 先校验文件已选（否则 $message.warning('请选择文件') 并返回），通过后 POST /admin/memberOffer/candidate/import（shId、branchId、file），再置 importVisible = false、提示「导入完成」并调用 loadCandidateList() 刷新。（`callId`: org__offerManage__c013__importOfferCandidates, org__offerManage__c007__offerCandidateList） → 结果：文件解析并批量写入候选人，弹窗关闭，候选列表刷新。 （`src/views/member/organization/offerManage.vue#L141-L144`, `src/views/member/organization/offerManage.vue#L582-L592`）

### 从本届正式任职一键带入候选（`flow_import_current`）
- **触发入口**：`「导入」下拉 -> 「从本届正式任职一键带入」` / `@command="onImportCommand"（command = 'current'）`（`src/views/member/organization/offerManage.vue#L51-L57`）
- **前置条件**：点击后先弹出 $confirm 二次确认（文案：将把本届在任任职带入候选，已在候选中的人会跳过。）
  1. 条件：仅在 command === 'current' 且用户确认后 → $confirm 确认后 POST /admin/memberOffer/candidate/importFromOffers（shId、branchId），并按响应 res.imported / res.skipped 分支提示：imported === 0 时 $message.warning(`没有新增，已跳过 ${skipped} 人`)，否则 $message.success(`已带入 ${imported} 人` + (skipped ? `，跳过 ${skipped} 人` : ''))。（`callId`: org__offerManage__c012__importCandidatesFromOffers） → 结果：本届在任任职被写入候选（已在候选中的跳过），并按新增数量给出成功或警告提示。 （`src/views/member/organization/offerManage.vue#L559-L573`）
  2. 条件：无条件（请求返回后；用户取消确认则走 .catch(() => {}) 不执行） → 调用 loadCandidateList() 重新拉取 GET /admin/memberOffer/candidate/list。（`callId`: org__offerManage__c007__offerCandidateList） → 结果：候选列表展示新带入的记录。 （`src/views/member/organization/offerManage.vue#L574`）

### 查看候选人详情（`flow_candidate_detail`）
- **触发入口**：`候选行内「详情」` / `@click="showCandidateDetail(scope.row)"`（`src/views/member/organization/offerManage.vue#L89`）
  1. 条件：仅在 row.applyId 为真时 → $router.push({ path: '/user/auditOffer', query: { id: row.applyId } }) 跳到任职申请审核页。 → 结果：离开本页进入任职申请审核页（按 applyId 打开对应申请）。 （`src/views/member/organization/offerManage.vue#L468-L472`）
  2. 条件：仅在 row.applyId 为空（falsy）时 → 退化为 $alert 本地弹窗，以 dangerouslyUseHTMLString 展示「职务 / 姓名 / 单位 / 手机」四项，标题「候选详情」。 → 结果：仅展示该候选人的基本信息，不跳转、不发起接口请求。 （`src/views/member/organization/offerManage.vue#L473-L478`）

### 查看任职申请审核详情（`flow_view_audit`）
- **触发入口**：`任职申请行内「查看」` / `@click="goAudit(scope.row)"`（`src/views/member/organization/offerManage.vue#L25`）
- **前置条件**：按钮位于「任职申请」页签表格的操作列
  1. 条件：无条件 → $router.push({ path: '/user/auditOffer', query: { id: row.id } }) 跳到任职申请审核页。 → 结果：按申请记录 id 打开审核页。 （`src/views/member/organization/offerManage.vue#L23-L27`, `src/views/member/organization/offerManage.vue#L456-L458`）

### 进入任职投票评选页（`flow_vote_list`）
- **触发入口**：`「投票评选」` / `@click="goVoteList"`（`src/views/member/organization/offerManage.vue#L58`）
- **前置条件**：按钮位于「任职候选」页签工具区
  1. 条件：无条件 → $router.push({ path: '/org/offerVoteList', query: { branchId: this.branchId, branchName: this.branchName } }) 带上当前机构进入投票评选页。 → 结果：投票评选页按当前机构列出所有投票组。 （`src/views/member/organization/offerManage.vue#L58`, `src/views/member/organization/offerManage.vue#L460-L466`）

### 一键换届到下一届（`flow_changeover`）
- **触发入口**：`页头「一键换届」` / `@click="openCompleteDialog"`（`src/views/member/organization/offerManage.vue#L10`）
- **前置条件**：「一键换届」仅在 isChanging（Number(changeoverStatus) === 1）时展示（v-if="isChanging"），changeoverStatus 来自 /admin/organization/branchInfo；「换届操作」弹窗仅设置 :close-on-click-modal="false"（点击遮罩不关闭）；源码未设置 :show-close="false" 与 :close-on-press-escape="false"，右上角关闭按钮与 Esc 键同样可关闭弹窗（等价于「取 消」，仅把 completeVisible 置为 false，不发起请求）
  1. 条件：无条件（点击「一键换届」）；currentSession 为空或 changeoverSessionOptions 为空时提前返回、不打开弹窗 → openCompleteDialog()：currentSession（sessions 中 current === true 的一届）为空则 $message.warning('未设置当前届，无法换届') 并 return；changeoverSessionOptions（Number(sessionNum) > 当前届 sessionNum 的历届）为空则 warning('没有可换入的届次，请先新增下一届') 并 return；否则把 nextSessionId 默认设为 options[0].id 并置 completeVisible = true。 → 结果：打开「换届操作」弹窗，展示「当前为{{第N届}}，仅可换到其后的届次」与「准备换届到」下拉、「新一届时间」。 （`src/views/member/organization/offerManage.vue#L10`, `src/views/member/organization/offerManage.vue#L147-L165`, `src/views/member/organization/offerManage.vue#L594-L602`）
  2. 条件：仅在「准备换届到」下拉触发 change 时 → onNextSessionChange() 为空实现，切换届次不发起请求；newSessionTimeText 由 currentNextSession 计算（formatDate(startTime) 至 formatDate(endTime)）。 → 结果：弹窗内「新一届时间」文案随所选届次更新。 （`src/views/member/organization/offerManage.vue#L157-L165`, `src/views/member/organization/offerManage.vue#L263-L270`, `src/views/member/organization/offerManage.vue#L604`）
  3. 条件：仅在点击「确 定」时；!this.nextSessionId 或目标届次不在 changeoverSessionOptions 内则不发起请求 → completeChangeover() 先校验已选届次（否则 warning('请选择换入届次')），再以 changeoverSessionOptions.some(s => String(s.id) === String(this.nextSessionId)) 校验是否在允许集合内（否则 warning('只能换到当前届及以后的届次')），通过后 POST /admin/organization/completeChangeover（shId、branchId、nextSessionId）。（`callId`: org__offerManage__c015__organizationCompleteChangeover） → 结果：res.errno !== 0 时直接 return、弹窗保持打开；成功则 completeVisible = false 并提示「换届完成」。 （`src/views/member/organization/offerManage.vue#L171`, `src/views/member/organization/offerManage.vue#L634-L645`）
  4. 条件：仅在换届成功后（res.errno === 0） → 依次执行 offerListKey += 1、loadBranchInfo()、loadCandidateList()、loadSessions()（后三者均为 async 但未 await，按序同步发起、异步完成）：key 变化使已挂载的正式任职列表重建，并重拉换届状态、候选列表与历届数据。（`callId`: org__offerManage__c001__organizationBranchInfo, org__offerManage__c007__offerCandidateList, org__offerManage__c003__organizationSessions） → 结果：changeoverStatus 重新拉取，页面退出「换届中」状态；正式任职页签若已挂载则按新 key 立即重建，未挂载则在首次激活时以新 key 挂载；候选人列表与届次下拉同步刷新。 （`src/views/member/organization/offerManage.vue#L646-L649`）

### 换届弹窗内新增届次（`flow_add_session`）
- **触发入口**：`「换届操作」弹窗内「新增」` / `@click="openAddSession"`（`src/views/member/organization/offerManage.vue#L160`）
- **前置条件**：需先通过「一键换届」打开「换届操作」弹窗（completeVisible）；「历届添加」弹窗同样设置 :close-on-click-modal="false"
  1. 条件：无条件 → openAddSession() 把 newSession 重置为 { startTime: '', endTime: '' } 并置 addSessionVisible = true 打开「历届添加」弹窗（两个日期选择器 type="date"、value-format="yyyy-MM-dd"、:clearable="false"）。 → 结果：弹窗打开，届期时间（开始日期 / 结束日期）均为空。 （`src/views/member/organization/offerManage.vue#L160`, `src/views/member/organization/offerManage.vue#L176-L187`, `src/views/member/organization/offerManage.vue#L606-L609`）
  2. 条件：仅在点击「确 定」时；起始或结束时间为空、或 startTime >= endTime 时不发起请求 → submitAddSession() 先校验：!startTime || !endTime 时 warning('届数起始时间不能为空')；this.newSession.startTime >= this.newSession.endTime 时 warning('届数起始时间设置有误')；通过后 POST /admin/organization/addSession（shId、branchId、startTime、endTime）。（`callId`: org__offerManage__c014__organizationAddSession） → 结果：res.errno !== 0 时直接 return、弹窗保持打开；成功则 addSessionVisible = false 并提示「已新增届次」。 （`src/views/member/organization/offerManage.vue#L188-L191`, `src/views/member/organization/offerManage.vue#L611-L626`）
  3. 条件：仅在新增届次成功后 → await loadSessions() 重新拉取 GET /admin/organization/sessions，随后在 changeoverSessionOptions 非空时把 nextSessionId 指向 options[options.length - 1].id（即届次最大的一届）。（`callId`: org__offerManage__c003__organizationSessions） → 结果：「换届操作」弹窗的「准备换届到」下拉包含新届次，并默认选中最新一届。 （`src/views/member/organization/offerManage.vue#L627-L631`）

### 返回分支机构列表（`flow_return_back`）
- **触发入口**：`页头「返回」` / `@click="returnBack"`（`src/views/member/organization/offerManage.vue#L11`）
  1. 条件：无条件 → returnBack() 先调用 this.$closeTagView() 关闭当前页签，再 this.$router.push('/org/branchList') 回到分支机构列表。 → 结果：当前标签页关闭并跳转回 /org/branchList。 （`src/views/member/organization/offerManage.vue#L11`, `src/views/member/organization/offerManage.vue#L335-L338`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__offerManage__c001__organizationBranchInfo` | loadBranchInfo | `GET /admin/organization/branchInfo` | `4ef15d62112c318efb4889805637dd0da94e17c8f2f1d6f597f3584b21360fc6` | - | `src/views/member/organization/offerManage.vue#L361` |
| `org__offerManage__c002__memberJobList` | loadJobs | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/organization/offerManage.vue#L369` |
| `org__offerManage__c003__organizationSessions` | loadSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/offerManage.vue#L376` |
| `org__offerManage__c004__offerApplyList` | loadApplyList | `GET /admin/memberOffer/applyList` | `e2dccda85e5da26ebc727af2f81a64e12864aa2a56bc4ef1328528ea2d82e368` | - | `src/views/member/organization/offerManage.vue#L385-L390` |
| `org__offerManage__c005__batchPromoteOfferCandidates` | 批量转正 | `POST /admin/memberOffer/candidate/batchPromote` | `e2e1d0b4c62096f762e7749793214ac84df15392a8f1f7eb4ff1816e3ada4206` | if (!this.selectedCandidateIds.length) return this.$message.warning('请选择待候选记录') | `src/views/member/organization/offerManage.vue#L416-L420` |
| `org__offerManage__c006__batchDeleteOfferCandidates` | 批量淘汰 | `POST /admin/memberOffer/candidate/batchDelete` | `a6951887ddd385c275067bc62e1be436d96c03f9cdd4c56666b079a7d517493e` | if (!this.selectedCandidateIds.length) return this.$message.warning('请选择待候选记录') | `src/views/member/organization/offerManage.vue#L432-L436` |
| `org__offerManage__c007__offerCandidateList` | loadCandidateList | `GET /admin/memberOffer/candidate/list` | `f13ea664dc5efa4946e37264f989f0a1ebdaa0b18f50bd608aace3eddb97b0cf` | - | `src/views/member/organization/offerManage.vue#L444-L451` |
| `org__offerManage__c008__getPersonList` | searchUser | `POST /admin/user/manage/getPersonList` | `839966daa32ed1e4ed8f6b0d8a061a86c51070eb5a1ba07c8616997e721346b6` | if (!keyword) return | `src/views/member/organization/offerManage.vue#L506` |
| `org__offerManage__c009__addOfferCandidate` | 确定 | `POST /admin/memberOffer/candidate/add` | `ca8f10d6e127fd32f1593d6ca8a654403f20a5d1680ed0f0c72e17e0cb98c291` | if (!this.addForm.userId \|\| !this.addForm.jobId) { return this.$message.warning('请选择人员和职务') } | `src/views/member/organization/offerManage.vue#L516-L522` |
| `org__offerManage__c010__promoteOfferCandidate` | 转正 | `POST /admin/memberOffer/candidate/promote` | `23f7e3cbe5d31ba6b6e0071d542cdbc5ac7d959fd85ce9a74258cff658cc9051` | - | `src/views/member/organization/offerManage.vue#L530` |
| `org__offerManage__c011__deleteOfferCandidate` | 淘汰 | `POST /admin/memberOffer/candidate/delete` | `b9e8db84f21505b006d8f0d0bc644379f276235022ae08e1bfe0f1887ea45f54` | - | `src/views/member/organization/offerManage.vue#L538` |
| `org__offerManage__c012__importCandidatesFromOffers` | importFromCurrentOffers | `POST /admin/memberOffer/candidate/importFromOffers` | `ce0f665f8cb9528447c852ac3cfc57d7a7b035cd417ab01dacfd32722b527245` | - | `src/views/member/organization/offerManage.vue#L563-L566` |
| `org__offerManage__c013__importOfferCandidates` | 开始导入 | `POST /admin/memberOffer/candidate/import` | `e5e8a70bf02c64eed058dcfc3466b56680aa77363c92576e2ae134f397e0bc24` | if (!this.importFile) return this.$message.warning('请选择文件') | `src/views/member/organization/offerManage.vue#L584-L588` |
| `org__offerManage__c014__organizationAddSession` | 确 定 | `POST /admin/organization/addSession` | `f3cf132bd31be5718722ebbdbea9345cebb3c9478cbcd990ddfdbf239b989fef` | if (!this.newSession.startTime \|\| !this.newSession.endTime) { return this.$message.warning('届数起始时间不能为空') } ; if (this.newSession.startTime >= this.newSession.endTime) { return t... | `src/views/member/organization/offerManage.vue#L618-L623` |
| `org__offerManage__c015__organizationCompleteChangeover` | 确 定 | `POST /admin/organization/completeChangeover` | `f0889221dc0babb36d5bc6e18dce7dd40f62228170b426d3b6bbbba7777a8469` | if (!this.nextSessionId) return this.$message.warning('请选择换入届次') ; if (!allowed) return this.$message.warning('只能换到当前届及以后的届次') | `src/views/member/organization/offerManage.vue#L638-L642` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `org__offerManage__c001__organizationBranchInfo` | `data.changeoverStatus` | `changeoverStatus` | 是 | - | `src/views/member/organization/offerManage.vue#L363` |
| `org__offerManage__c001__organizationBranchInfo` | `data.branchName` | `branchName` | 是 | - | `src/views/member/organization/offerManage.vue#L364` |
| `org__offerManage__c002__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/organization/offerManage.vue#L372` |
| `org__offerManage__c008__getPersonList` | `data.list` | `list` | 是 | - | `src/views/member/organization/offerManage.vue#L509` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__views__member__memberOffer__memberOfferList`（`src/views/member/memberOffer/memberOfferList.vue`，确定性：`conditional`）
  - `comp__components__util__choseMemberUser`（`src/components/util/choseMemberUser.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `org__branchList`（参数：无，`src/views/member/organization/offerManage.vue#L337`）
  - `push` → `user__auditOffer`（参数：id，`src/views/member/organization/offerManage.vue#L457`）
  - `push` → `org__offerVoteList`（参数：branchId, branchName，`src/views/member/organization/offerManage.vue#L462-L465`）
  - `push` → `user__auditOffer`（参数：id，`src/views/member/organization/offerManage.vue#L470`）

## 七、副作用与异常边界

- **[route_navigation]** `/org/branchList`：页头「返回」触发 returnBack：先 $closeTagView() 关闭当前标签页，再 $router.push('/org/branchList') 返回分支机构列表（页面标识 org__branchList）。（`src/views/member/organization/offerManage.vue#L335-L338`）
- **[route_navigation]** `/user/auditOffer`：两个入口跳同一审核页：任职申请「查看」走 goAudit（query.id = row.id），候选「详情」在 row.applyId 为真时走 showCandidateDetail（query.id = row.applyId）。（`src/views/member/organization/offerManage.vue#L456-L458`, `src/views/member/organization/offerManage.vue#L468-L472`）
- **[route_navigation]** `/org/offerVoteList`：「投票评选」触发 goVoteList，带 query { branchId, branchName } 跳转任职投票评选页（页面标识 org__offerVoteList）。（`src/views/member/organization/offerManage.vue#L460-L466`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：候选人列表使用共享组件 xhy-table：:data="candidateList"、:row-key="row => row.id"、:height-offset="80"、@selection-change="onCandidateSelectionChange"，#batch 插槽放「批量转正 / 批量淘汰」，#column 插槽放候选列定义与行内操作按钮。（`src/views/member/organization/offerManage.vue#L61-L97`）
- **[shared_component_open]** `comp__views__member__memberOffer__memberOfferList`：「正式任职」页签（声明 lazy）内嵌共享组件 member-offer-list，传入 :key="offerListKey" 与 :embed-branch-id="branchId"，正式任职的查询与写操作由该组件内部接口完成。（`src/views/member/organization/offerManage.vue#L103-L105`, `src/views/member/organization/offerManage.vue#L217`, `src/views/member/organization/offerManage.vue#L223`）
- **[shared_component_open]** `comp__components__util__choseMemberUser`：「添加候选人」弹窗内使用 chose-member-user 选择会籍（placeholder「请输入姓名或单位名称搜索会籍」，@change="changeMemberUser"），选中后回填 memberId 并决定人员是否锁定。（`src/views/member/organization/offerManage.vue#L110-L113`, `src/views/member/organization/offerManage.vue#L219`, `src/views/member/organization/offerManage.vue#L223`）
- **[api_mutation]** `/admin/memberOffer/candidate/(add|promote|delete|batchPromote|batchDelete|import|importFromOffers)`：7 个候选人写接口成功后统一调用 loadCandidateList() 刷新候选列表；批量接口在成功后额外清空 selectedCandidateIds；其中只有 importFromCurrentOffers（c012）按 res.imported / res.skipped 给出成功或警告提示，submitImport（c013）成功后仅提示「导入完成」。（`src/views/member/organization/offerManage.vue#L416-L424`, `src/views/member/organization/offerManage.vue#L432-L440`, `src/views/member/organization/offerManage.vue#L516-L525`, `src/views/member/organization/offerManage.vue#L530-L533`, `src/views/member/organization/offerManage.vue#L538-L541`, `src/views/member/organization/offerManage.vue#L563-L574`, `src/views/member/organization/offerManage.vue#L584-L591`）
- **[api_mutation]** `/admin/organization/completeChangeover`：换届成功（res.errno === 0）后关闭弹窗、提示「换届完成」，并递增 offerListKey、重拉 branchInfo / candidate/list / sessions 三处数据。（`src/views/member/organization/offerManage.vue#L643-L649`）
- **[api_mutation]** `/admin/organization/addSession`：新增届次成功后关闭「历届添加」弹窗、提示「已新增届次」，await loadSessions() 重拉历届并把 nextSessionId 指向最新一届。（`src/views/member/organization/offerManage.vue#L624-L631`）

- **边界/异常**：机构处于换届中（/admin/organization/branchInfo 返回 data.changeoverStatus，写入后 Number(changeoverStatus) === 1） → 页头出现「换届中」标签与「一键换届」按钮；「批量转正」（v-if="!isChanging"）与行内「转正」（v-if="!isChanging && Number(scope.row.candidateStatus) === 0"）不渲染，而「批量淘汰」与行内「淘汰」（v-if="Number(scope.row.candidateStatus) === 0"）仍可用。（`src/views/member/organization/offerManage.vue#L7`, `src/views/member/organization/offerManage.vue#L10`, `src/views/member/organization/offerManage.vue#L65`, `src/views/member/organization/offerManage.vue#L90-L93`）
- **边界/异常**：batchPromote / batchEliminate 中的 if (!this.selectedCandidateIds.length) 空选择判断 → 命中时 $message.warning('请选择待候选记录') 并 return，不发起 batchPromote / batchDelete 请求。但正常 UI 下该分支不可达：两个入口位于 xhy-table 的 #batch 插槽，xhy-table 的 showBatch = selectedRows.length && $slots.batch && $slots.batch.length 使批量区只在有勾选行时渲染，而勾选列 :selectable="canSelectCandidate" 只允许 Number(row.candidateStatus) === 0 的行被选中，故批量按钮可见时 selectedCandidateIds 必非空；该判断实为防御性兜底。（`src/views/member/organization/offerManage.vue#L412`, `src/views/member/organization/offerManage.vue#L428`, `src/components/xhyTable/xhyTable.vue#L4-L7`, `src/components/xhyTable/xhyTable.vue#L41-L44`）
- **边界/异常**：添加候选人时未选人员或未选拟任职职务 → submitAdd 以 if (!this.addForm.userId || !this.addForm.jobId) 提前 return 并警告「请选择人员和职务」，不请求 /admin/memberOffer/candidate/add，弹窗保持打开。（`src/views/member/organization/offerManage.vue#L513-L515`）
- **边界/异常**：「导入候选」弹窗未选择文件就点击「开始导入」 → submitImport 以 if (!this.importFile) 提前 return 并警告「请选择文件」，不请求 /admin/memberOffer/candidate/import。（`src/views/member/organization/offerManage.vue#L583`）
- **边界/异常**：「从本届正式任职一键带入」返回 imported === 0 → 提示 $message.warning(`没有新增，已跳过 ${skipped} 人`)；imported > 0 时提示 `已带入 ${imported} 人`，skipped 非 0 再追加「，跳过 N 人」；两种情况都会 loadCandidateList() 刷新列表。（`src/views/member/organization/offerManage.vue#L567-L574`）
- **边界/异常**：换届相关前置校验不通过（未设置当前届 / 没有可换入的届次 / 未选换入届次 / 目标届次不在允许集合） → 分别提示「未设置当前届，无法换届」「没有可换入的届次，请先新增下一届」「请选择换入届次」「只能换到当前届及以后的届次」并提前返回，均不请求 /admin/organization/completeChangeover。（`src/views/member/organization/offerManage.vue#L595-L598`, `src/views/member/organization/offerManage.vue#L635-L637`）
- **边界/异常**：新增届次时起止时间为空，或 startTime >= endTime → 分别提示「届数起始时间不能为空」「届数起始时间设置有误」并提前返回；接口返回 res.errno !== 0 时也直接 return，「历届添加」弹窗不关闭。（`src/views/member/organization/offerManage.vue#L612-L617`, `src/views/member/organization/offerManage.vue#L624`）
- **边界/异常**：/admin/job/listV2 或 /admin/organization/sessions 返回 res.errno !== 0 → loadJobs / loadSessions 直接 return，jobList / sessions 保持原值：首次加载即失败时为两个空数组，「拟任职」下拉无选项、sessions 为空使 currentSession 为 null，点击「一键换届」会提示「未设置当前届，无法换届」并提前返回；若此前已成功加载过，则继续沿用旧下拉/旧届次数据。（`src/views/member/organization/offerManage.vue#L369-L372`, `src/views/member/organization/offerManage.vue#L376-L381`）
- **边界/异常**：候选人没有关联的 applyId（非由任职申请转化而来） → 「详情」不跳转 /user/auditOffer，退化为 $alert 本地展示「职务 / 姓名 / 单位 / 手机」四项信息。（`src/views/member/organization/offerManage.vue#L468-L478`）
- **边界/异常**：同一路由（name === 'orgOfferManage'）下 $route.query 的 branchId / tab / branchName 任一发生变化 → watch('$route.query') 在 oldQuery 存在且三项与旧值不完全相同时重新执行 loadPage()（整体重载：重新解析机构、三个基础请求、offerListKey 递增、按 activeTab 加载列表）；$route.name 不是 orgOfferManage 或 oldQuery 为空时跳过。（`src/views/member/organization/offerManage.vue#L292-L301`）
- **边界/异常**：「正式任职」页签尚未被激活（el-tab-pane 声明 lazy） → member-offer-list 未挂载，loadPage 中的 offerListKey += 1 不会立即产生任何请求，仅在该页签首次激活时以当时的 key 挂载并请求。（`src/views/member/organization/offerManage.vue#L103-L105`, `src/views/member/organization/offerManage.vue#L348-L349`）
- **边界/异常**：loadApplyList / loadCandidateList 的接口返回空值 → 源码以 `await xxx({...}) || {}` 兜底，res 为 {} 时 applyList / candidateList 退化为 []、applyTotal / candidateTotal 退化为 0，对应分页（v-if 判断 total > 0）不渲染。（`src/views/member/organization/offerManage.vue#L385-L392`, `src/views/member/organization/offerManage.vue#L444-L453`）
- **边界/异常**：接口请求失败（resFn 对 errno !== 0 先 ELEMENT.Message warning 再 reject；网络/HTTP 错误由 axios 响应拦截器提示后 reject） → submitAdd、submitImport、searchUser、completeChangeover、submitAddSession 及各 load* 方法都没有 try/catch：await 抛出后，后续的关闭弹窗、$message.success、loadCandidateList 不会执行（弹窗保持打开、列表保持旧值），且 rejection 无人捕获；searchUser 在传输层失败时 userLoading 停在 true。promote、removeCandidate、批量转正/淘汰、从本届正式任职一键带入的 rejection 被链尾 .catch(() => {}) 吞掉（与用户取消确认共用同一个 catch），页面层没有失败处理。另注：completeChangeover / submitAddSession 走 http.post / http.json（非 resFn），业务 errno !== 0 时正常 resolve，才由 `if (res.errno !== 0) return` 静默返回；resFn 包装的写接口业务失败时先弹 warning 再 reject。（`src/views/member/organization/offerManage.vue#L512-L525`, `src/views/member/organization/offerManage.vue#L582-L591`, `src/views/member/organization/offerManage.vue#L503-L509`, `src/views/member/organization/offerManage.vue#L611-L631`, `src/views/member/organization/offerManage.vue#L634-L649`, `src/views/member/organization/offerManage.vue#L424`, `src/views/member/organization/offerManage.vue#L533`, `src/views/member/organization/offerManage.vue#L575`, `src/plugins/axios.js#L264-L283`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「正式任职」页签内嵌的 member-offer-list 共有 12 个 API 调用点（created 阶段仅发起 memberJobList 与 offerList 两个请求，其余查询与写操作由组件内交互触发），本页只展开到 :key="offerListKey" 与 :embed-branch-id="branchId" 的挂载关系，其内部按钮、弹窗与接口细节未在本页切片内展开。（`src/views/member/organization/offerManage.vue#L103-L105`, `src/views/member/organization/offerManage.vue#L217`, `src/views/member/memberOffer/memberOfferList.vue#L624-L630`, `src/views/member/memberOffer/memberOfferList.vue#L1207-L1227`）
- **[conditional_shared_component]**（`refId=None`）：chose-member-user（会籍选择）内部含 5 个接口（会籍搜索/分页等）未展开；本页只消费其 change 事件载荷的 memberId / memberType / userId / userName / mobile 五个字段，并据此决定人员是否锁定。（`src/views/member/organization/offerManage.vue#L110-L113`, `src/views/member/organization/offerManage.vue#L487-L501`）
