# `/org/branchList` — 机构管理 > 分支机构

- **`pageId`**：`org__branchList` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/organization/orgSetting.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L938-L945`

## 一、页面概览

「分支机构」页（/org/branchList，路由名 orgBranchList）与「理事会」（/org/councilSetting）、「会员大会」（/user/OrgSetting）复用同一个组件 src/views/member/organization/orgSetting.vue：computed pageMode 按 $route.name 判定视图，进入本路由时返回 'branch'，模板用三块 v-show 区块（L4 / L34 / L111）切换，因此本页只显示分支机构区块。左侧菜单显隐由后端返回的 res.path 与 /org/branchList 匹配后重算 meta.hidden（permission.js 第 42–44 行）；登录后动态路由全量注册，URL 直达不受后端菜单路径影响，本路由也未声明 meta.adminPerm。本页核心是分支机构列表：首屏 loadBranchList 调 /admin/organization/branchList（支持「类型切换」下拉、机构名 300ms 防抖搜索、分页），行内提供「详情」「任职管理」「历届」「准备换届」「取消换届」「•••（任职申请码 / 主页码）」，分别跳转 /org/branchDetail、/org/offerManage、/user/sessionSet 并调用 /admin/organization/prepareChangeover、/admin/organization/cancelChangeover、/admin/sms/getWxCode、/admin/chamber_branch/committeeHomeCode。同一组件承载的理事会机构管理（/admin/organization/list、/{id}/delete）与会员大会组织管理（/admin/organization/list、/{id}/delete）以及届期成员弹窗（/sessionMembers、/importSessionMembers）在本页仅渲染不显示，需在各自路由视图内操作。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「机构管理 -> 分支机构」进入 /org/branchList；该路由的组件与「理事会」（src/router/index.js#L921-L928，路由名 councilSetting，/org/councilSetting）、「会员大会」（src/router/index.js#L1124-L1133，路由名 OrgSetting，/user/OrgSetting）共用 orgSetting.vue，进入本路由时 computed pageMode 返回 'branch'，仅有分支机构区块（v-show="pageMode === 'branch'"）可见。
- **URL 参数**：sessionId（可选）：仅被理事会区块的 loadCouncilSessions 读取（this.$route.query.sessionId，用于在届期下拉中预选指定届）；分支机构区块不读取任何 query 参数，故本路由下该参数不生效

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/branchList`） · 静态隐藏：`False`
- 本路由在静态路由表中的声明未带 hidden 标记（staticHidden: false），也没有配置 meta.adminPerm
- 左侧菜单显隐不写死：permission.js 的 getAddRoute 在第 42–44 行按后端返回的 res.path 经 menuPath 拼出 /org/branchList 判断 checkPathExistence，未声明 adminPerm 的菜单一律按后端菜单路径重算 child.meta.hidden——后端返回该路径时左侧菜单显示，未返回时隐藏（只影响导航展示）
- permission.js 硬编码隐藏名单只针对 /activitySet 下若干子路由（第 105–111 行），不涉及本路由

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin=true、isWhiteList=false：必须先具备登录态（getShId / getAdminId / getAuthorization 三者齐备），否则 beforeEach 第 160–168 行重定向至 /login
- 登录后 loadChamberRoutes 在 permission.js 第 100–117 行执行 getAddRoute + router.addRoutes，动态路由全量注册；beforeEach 第 170–178 行只按登录态与 to.matched 上的 meta.adminPerm 拦截，本路由无 meta.adminPerm，因此不做管理员级别拦截
- 后端菜单路径只参与第一层菜单显隐；permission.js 没有按后端菜单路径拦截 URL 直达的逻辑（blocksDirectUrlByBackendMenu: false），直接输入 /org/branchList 可正常进入
- 无 proRouter 物理裁剪命中本路由（physicalRoutePruningGates 为空）

### 2.3 页内控件门控（`uiElementGuards`）
- 三块视图靠 v-show 切换：理事会 v-show="pageMode === 'council'"、分支机构 v-show="pageMode === 'branch'"、会员大会 v-show="showMemberAssembly"（computed：pageMode === 'member'）
- 「添加机构」「设置」「添加组织」「编辑」受权限指令 v-perm="'orgSetting.edit'" 控制：vueUtils.js 第 91–98 行的 v-perm 在 store.state.chamberInfo.buttonPermission 不含该动作时把元素 display 置为 none
- 理事会「删除」按钮条件 v-if="canDeleteCouncilOrg(scope.row)"，即 !['理事会','监事会'].includes(row.orgName)
- 分支机构操作列整组 v-if="canOperateBranch(row)"：无分会身份（branchIdMixin 为 0）时恒 true，分会身份下仅 Number(row.id) === Number(branchIdMixin) 的行可见
- 分支机构「任职管理」与「•••」下拉 v-if="!isBranchOffline(row)"（isBranchOffline 为 Number(row.upline) === 0，即已注销机构隐藏）
- 「准备换届」v-if="!isBranchOffline(row) && !isBranchChanging(row)"；「取消换届」v-if="!isBranchOffline(row) && isBranchChanging(row)"（isBranchChanging 为 Number(row.changeoverStatus) === 1）
- 「•••」下拉中「主页码」项 v-if="Number(row.branchType) === 2"，即仅专委会（branchType=2）出现；「类型切换」下拉选项为 全部(null) / 专委会(2) / 服务中心(4)
- 「分支机构设置」按钮 v-if="!branchIdMixin"（分会身份下不显示）；会员大会的分支机构下拉 v-if="!branchIdMixin && haveBranch && $independentBranch"
- 分支机构分页器 v-if="branchTotal > 0"；理事会届期时间文案 v-if="currentCouncilSession"，详情弹窗届期文案 v-if="currentDetailSession"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 10 条 xhy-api 后端契约接口（/admin/organization/*、/admin/sms/getWxCode、/admin/chamber_branch/committeeHomeCode），均经 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 公共参数并附加 MD5 签名（sign + signTimeStamp）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 钩子，先于组件自身 mounted 执行） → 以 this.$route.fullPath 为 key 从 Vuex pageCommonState 取出上次离开本页时缓存的字段对象，逐键回填 needSetDataKeyMixin 声明的 activeTab / memberBranchId / branchTypeFilter / branchKeyword / branchPage：缓存值为 null 或 undefined 时用 ?? 保留页面 data() 默认值；首次进入无缓存时该对象为空，所有字段保持默认。；结果：首屏恢复上次的类型筛选、关键字与分页位置，直接影响随后 loadBranchList 的入参。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/member/organization/orgSetting.vue#L250`, `src/views/member/organization/orgSetting.vue#L252-L254`）
2. **[mounted]** 条件：无条件（activeTab 被赋值为 pageMode，本路由取值为 'branch'） → mounted 中先 this.activeTab = this.pageMode 再调 onTabClick()：因 activeTab === 'branch' 走 loadBranchList()，以 GET 请求 /admin/organization/branchList，入参 shId=$getShId()、keyword=(branchKeyword || '').trim()、page=branchPage、size=branchSize，且仅当 branchTypeFilter != null 时追加 branchType；返回 errno === 0 时用 res.data.list / res.data.total 落 branchList 与 branchTotal。该请求未 await，随首屏同步发起、异步完成。（覆盖 `callId`: org__branchList__c004__organizationBranchList）；结果：分支机构表格渲染当前页数据，「数量: {{ branchTotal }}」显示总数，分页器在 branchTotal > 0 时出现。 （证据：`src/views/member/organization/orgSetting.vue#L333-L340`, `src/views/member/organization/orgSetting.vue#L361-L369`, `src/views/member/organization/orgSetting.vue#L465-L483`）
3. **[mounted]** 条件：无条件（mounted 末尾的 this.$nextTick 回调，仅在 this.$refs.MemberTable 存在时执行） → 调 initializeMemberSortable()，以 pageMode 判定时为 'member' 的那张表 this.$refs.MemberTable 为 tableRef，注册 initDraggableUtil({context, tableRef, listName: 'memberOrgList', apiMethod: updateOrganizationSort, callback: this.loadMemberList})；拖动结束后由 apiMethod 提交排序，再回调 loadMemberList 刷新。；结果：会员大会表格获得行拖拽排序能力（首列即 DraggedSvg 拖拽手柄）；在本路由下该表格所在区块 v-show 为 false，仅完成绑定、不可实际拖拽，且 updateOrganizationSort 不属于本页契约 apiCalls。 （证据：`src/views/member/organization/orgSetting.vue#L336-L340`, `src/views/member/organization/orgSetting.vue#L709-L718`, `src/views/member/organization/orgSetting.vue#L125-L129`）

## 四、用户核心交互流

### 按类型 / 关键字 / 分页筛选分支机构列表（`flow_filter_branch_list`）
- **触发入口**：`「类型切换」下拉（全部 / 专委会 / 服务中心）` / `@change="onBranchTypeFilterChange"（同区块「搜索机构名称」输入框 @input="onBranchKeywordInput" 为 300ms 防抖、@clear="onBranchKeywordClear"、分页器 @current-change="loadBranchList" 走同一方法）`（`src/views/member/organization/orgSetting.vue#L37-L46`, `src/views/member/organization/orgSetting.vue#L105-L107`）
- **前置条件**：分支机构区块可见（v-show="pageMode === 'branch'"）；「搜索机构名称」输入框 v-model.trim="branchKeyword"，输入经 debounce(…, 300) 包装后才发包
  1. 条件：无条件 → 下拉变化先把 branchPage 重置为 1，再调 loadBranchList()：GET /admin/organization/branchList，branchType 仅在 branchTypeFilter != null（选「全部」时该字段不下发）时携带，keyword 由 branchKeyword 去空格得到。（`callId`: org__branchList__c004__organizationBranchList） → 结果：列表与总数按新筛选条件刷新；类型切换、关键字输入/清空、翻页均复用同一请求与同一回填逻辑。 （`src/views/member/organization/orgSetting.vue#L450-L463`, `src/views/member/organization/orgSetting.vue#L465-L483`）

### 查看分支机构详情（`flow_branch_detail`）
- **触发入口**：`行内「详情」` / `@click="showBranchDetail(row)"`（`src/views/member/organization/orgSetting.vue#L86`）
- **前置条件**：分支机构区块可见且 canOperateBranch(row) 为真（分会身份下仅本分会行渲染该操作组）
  1. 条件：无条件 → showBranchDetail(row) 通过 this.$router.push 跳转 /org/branchDetail，query 携带 branchId=row.id、branchName=row.branchName、introduction=row.introduction || ''。 → 结果：离开本页进入分支机构详情页（org__branchDetail），由目标页自行加载详情数据。 （`src/views/member/organization/orgSetting.vue#L582-L591`）

### 进入分支机构的任职管理（`flow_offer_manage`）
- **触发入口**：`行内「任职管理」或「候选人数量」按钮` / `@click="goOfferManage(row)"（候选人数量按钮 {{ row.candidateCount || 0 }}，v-if="canOperateBranch(row)"）`（`src/views/member/organization/orgSetting.vue#L68`, `src/views/member/organization/orgSetting.vue#L87`）
- **前置条件**：「任职管理」仅在 !isBranchOffline(row)（非已注销）时渲染；「候选人数量」按钮受 canOperateBranch(row) 控制
  1. 条件：无条件 → goOfferManage(row) 通过 this.$router.push 跳转 /org/offerManage，query 携带 branchId=row.id、branchName=row.branchName、tab='candidate'（直接落在候选名单页签）。 → 结果：离开本页进入任职管理页（org__offerManage）并默认选中候选名单页签。 （`src/views/member/organization/orgSetting.vue#L593-L598`）

### 查询机构的历届届期（`flow_branch_session_history`）
- **触发入口**：`行内「历届」` / `@click="openBranchSessions(row)"`（`src/views/member/organization/orgSetting.vue#L88`）
- **前置条件**：canOperateBranch(row) 为真
  1. 条件：仅在 Number(row.id) === 0（总会行）时 → 直接 this.$router.push('/user/sessionSet')，query 为 mode='org'、headquarters=1、orgName=row.branchName、branchId=0，随后 return。 → 结果：进入届期设置页并以总会身份查看历届。 （`src/views/member/organization/orgSetting.vue#L439-L446`）
  2. 条件：仅在 Number(row.id) !== 0（分支/专委会行）时 → 改调 goSessionSet(row.branchName, row.id)，跳转 /user/sessionSet，query 为 mode='org'、orgName=机构名、branchId=row.id。 → 结果：进入届期设置页查看该机构历届。 （`src/views/member/organization/orgSetting.vue#L432-L437`, `src/views/member/organization/orgSetting.vue#L447`）

### 把机构置为换届中（准备换届）（`flow_prepare_changeover`）
- **触发入口**：`行内「准备换届」` / `@click="prepareChangeover(row)"`（`src/views/member/organization/orgSetting.vue#L89-L90`）
- **前置条件**：按钮渲染条件 v-if="!isBranchOffline(row) && !isBranchChanging(row)"（非已注销且当前不在换届中）；点击后弹出 this.$confirm('进入换届中后，现任继续履职，下一届名单在候选中维护，期间不可转正。', '准备换届', {type: 'warning'})
  1. 条件：仅在用户在二次确认中点击确定时 → POST /admin/organization/prepareChangeover，入参 shId=$getShId()、branchId=row.id。（`callId`: org__branchList__c005__organizationPrepareChangeover） → 结果：res.errno === 0 时 this.$message.success('已进入换届中') 并调 loadBranchList() 刷新列表（该行状态列变为「换届中」，「准备换届」隐藏、「取消换届」出现）；errno !== 0 时直接 return 不刷新。 （`src/views/member/organization/orgSetting.vue#L522-L531`, `src/views/member/organization/orgSetting.vue#L499-L515`）

### 取消机构的换届中状态（`flow_cancel_changeover`）
- **触发入口**：`行内「取消换届」` / `@click="cancelChangeover(row)"`（`src/views/member/organization/orgSetting.vue#L91-L92`）
- **前置条件**：按钮渲染条件 v-if="!isBranchOffline(row) && isBranchChanging(row)"（非已注销且 isBranchChanging 为 Number(row.changeoverStatus) === 1）；点击后弹出 this.$confirm('取消后将退出换届中，候选名单会保留。', '取消换届', {type: 'warning'})
  1. 条件：仅在用户在二次确认中点击确定时 → POST /admin/organization/cancelChangeover，入参 shId=$getShId()、branchId=row.id。（`callId`: org__branchList__c006__organizationCancelChangeover） → 结果：res.errno === 0 时 this.$message.success('已取消换届') 并调 loadBranchList() 刷新列表；errno !== 0 时直接 return。 （`src/views/member/organization/orgSetting.vue#L533-L542`）

### 查看任职申请码 / 专委会主页码（`flow_more_command_codes`）
- **触发入口**：`行内「•••」下拉（任职申请码 / 主页码）` / `@command="cmd => onMoreCommand(cmd, row)"`（`src/views/member/organization/orgSetting.vue#L94-L100`, `src/views/member/organization/orgSetting.vue#L517-L520`）
- **前置条件**：「•••」下拉 v-if="!isBranchOffline(row)"，且整组操作受 canOperateBranch(row) 控制；「主页码」项仅在 Number(row.branchType) === 2 时出现
  1. 条件：仅在 cmd === 'applyCode'（点击「任职申请码」）时 → showOfferApplyCode(row)：先置 codeVisible = true 打开「任职申请码」弹窗（未取到图时显示「二维码生成中...」），若 this.codeBranchId === row.id && this.offerApplyCode 已成立则直接复用缓存不重复请求；否则重置 offerApplyCode 并 GET /admin/sms/getWxCode，入参 shId、path=OFFER_APPLY_PAGE、scene=`ob_${row.id}`。（`callId`: org__branchList__c007__getWxCode） → 结果：res.errno === 0 时把 res.data 赋给 offerApplyCode，弹窗内渲染 240x240 二维码（扫码进入任职申请页且机构锁定为当前机构）；errno !== 0 时 then 内静默 return、弹窗停在「二维码生成中...」且不提示用户；接口网络/HTTP 异常由响应拦截器先弹连接失败提示，而该 .then 未接 .catch，rejection 无人消费会形成未处理的 Promise rejection。 （`src/views/member/organization/orgSetting.vue#L544-L557`, `src/views/member/organization/orgSetting.vue#L204-L210`）
  2. 条件：仅在 cmd === 'homeCode'（点击「主页码」，且 row.branchType 为 2）时 → showCommitteeHomeCode(row)：先置 homeCodeVisible = true 打开「专委会主页码」弹窗，若 this.homeCodeBranchId === row.id && this.committeeHomeCode 已成立则复用缓存；否则重置后 GET /admin/chamber_branch/committeeHomeCode，入参 shId、branchId=row.id。（`callId`: org__branchList__c008__committeeHomeCode） → 结果：成功时把 res.data 赋给 committeeHomeCode 渲染 240x240 主页码；errno !== 0 或请求异常时关闭弹窗并 this.$message.warning(res.errmsg || '二维码生成失败，请稍后重试')，且 this.homeCodeBranchId !== row.id 时直接丢弃过期响应。 （`src/views/member/organization/orgSetting.vue#L559-L580`, `src/views/member/organization/orgSetting.vue#L212-L218`）

### 打开分支机构设置（`flow_branch_set_entry`）
- **触发入口**：`右上角「分支机构设置」` / `@click="$router.push('/set/branchSet')"`（`src/views/member/organization/orgSetting.vue#L49`）
- **前置条件**：v-if="!branchIdMixin"：总会身份（branchIdMixin 为 0）才显示该按钮
  1. 条件：无条件 → 模板内联 this.$router.push('/set/branchSet') 跳转到分支机构设置页（该跳转在模板中硬编码，未登记进契约 outboundNavigations）。 → 结果：离开本页进入分支机构设置路由。 （`src/views/member/organization/orgSetting.vue#L49`）

### （同组件「理事会」视图）进入时加载届期并自动刷新机构列表（`flow_council_view_entry`）
- **触发入口**：`左侧菜单「机构管理 -> 理事会」` / `路由切换至 /org/councilSetting：组件文件复用但实例随 router-view key（含 $route.name）变化重建，新实例 mounted 里 activeTab = pageMode 后调 onTabClick`（`src/router/index.js#L921-L928`, `src/views/Home.vue#L183-L186`, `src/views/member/organization/orgSetting.vue#L333-L340`, `src/views/member/organization/orgSetting.vue#L361-L369`）
- **前置条件**：仅在 pageMode === 'council'（路由名 councilSetting）时执行；在本路由 /org/branchList 下 pageMode 为 'branch'，理事会区块 v-show 为 false，该初始化走 branch 分支而不走本流
  1. 条件：仅在 activeTab === 'council' 时 → loadCouncilSessions()：GET /admin/organization/sessions，入参 shId=$getShId()、branchId=0；res.errno === 0 时把 res.data 映射为带 label（第N届）的届期数组，并按 this.$route.query.sessionId 优先预选、未命中时回退到 current === true 的届期。（`callId`: org__branchList__c001__organizationSessions） → 结果：「按届查看」下拉被填充并定位默认届期，右侧展示该届起止时间（v-if="currentCouncilSession"）。 （`src/views/member/organization/orgSetting.vue#L371-L398`, `src/views/member/organization/orgSetting.vue#L7-L13`）
  2. 条件：仅在 loadCouncilSessions 的 res.errno === 0 分支内（串行 await 依赖完成后） → 紧接着调 loadCouncilList()：GET /admin/organization/list，入参 shId=$getShId()、branchId=0、jobType=2（理事会机构）。（`callId`: org__branchList__c002__organizationList） → 结果：理事会机构表格渲染（机构名称列 prop='orgName'），并对含「理事会」「监事会」之外的行显示「删除」。 （`src/views/member/organization/orgSetting.vue#L393`, `src/views/member/organization/orgSetting.vue#L400-L411`）

### （同组件「理事会」视图）按届查看切换机构列表（`flow_council_session_switch`）
- **触发入口**：`「按届查看」届期下拉（clearable）` / `@change="loadCouncilList"`（`src/views/member/organization/orgSetting.vue#L7-L10`）
- **前置条件**：仅在 pageMode === 'council' 时该下拉可见（v-show="pageMode === 'council'"）；清空选择时 councilSessionId 为 null，列表仍按 jobType=2 拉取
  1. 条件：无条件 → 下拉变化直接调 loadCouncilList()：GET /admin/organization/list（shId、branchId=0、jobType=2），返回结果整体赋给 councilOrgList。（`callId`: org__branchList__c002__organizationList） → 结果：理事会机构列表刷新；上方展示所选届的起止时间（formatSessionTime 只取日期部分）。 （`src/views/member/organization/orgSetting.vue#L400-L411`, `src/views/member/organization/orgSetting.vue#L354-L359`）

### （同组件「理事会」视图）新增 / 设置 / 删除理事会机构（`flow_council_org_manage`）
- **触发入口**：`「添加机构」「设置」「删除」` / `@click="addCouncilOrg" / @click="editCouncilOrg(scope.row)" / @click="deleteCouncilOrg(scope.row)"`（`src/views/member/organization/orgSetting.vue#L16`, `src/views/member/organization/orgSetting.vue#L25-L27`）
- **前置条件**：仅在 pageMode === 'council' 时该区块可见；「添加机构」「设置」受 v-perm="'orgSetting.edit'" 控制；「删除」受 v-if="canDeleteCouncilOrg(scope.row)" 控制；「删除」前弹出 this.$confirm('您确定要删除该机构吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'})
  1. 条件：仅在点击「添加机构」时 → addCouncilOrg()：this.$router.push({path: '/user/OrgModify', query: {jobType: 2, branchId: 0}})。 → 结果：进入机构新增页并预置 jobType=2（理事会机构）、branchId=0。 （`src/views/member/organization/orgSetting.vue#L417-L419`）
  2. 条件：仅在点击「设置」时 → editCouncilOrg(row)：this.$router.push({path: '/user/OrgModify', query: {id: row.id, jobType: 2}})。 → 结果：进入机构编辑页并带上待编辑机构 id。 （`src/views/member/organization/orgSetting.vue#L421-L423`）
  3. 条件：仅在点击「删除」且在二次确认中点击确定时 → deleteCouncilOrg(row)：await this.$confirm(...) 通过后 POST /admin/organization/{id}/delete，入参 id=row.id、shId=$getShId()。（`callId`: org__branchList__c003__organizationDelete） → 结果：成功提示 this.$message.success('删除成功') 后调 loadCouncilList() 重新拉取理事会机构列表。 （`src/views/member/organization/orgSetting.vue#L425-L430`）

### （同组件「理事会」视图）查看机构任职成员并导入名单（`flow_council_org_detail`）
- **触发入口**：`行内「详情」` / `@click="showOrgDetail(scope.row, 0)"`（`src/views/member/organization/orgSetting.vue#L24`）
- **前置条件**：仅在 pageMode === 'council' 时该表格可见；showOrgDetail 的第二个实参为 0（branchId），是否跳转取决于 isCurrentCouncilSession（后端 current 标记为 true）
  1. 条件：仅在 branchId === 0 && this.isCurrentCouncilSession 成立时 → 直接 this.$router.push({path: '/org/memberOfferList', query: {orgId: row.id, orgType: 'chamber'}}) 并 return，不打开弹窗。 → 结果：跳转任职列表页并按组织架构筛选。 （`src/views/member/organization/orgSetting.vue#L600-L608`）
  2. 条件：仅在非当前届（isCurrentCouncilSession 不成立）时 → 置 detailOrgName / detailOrgId / detailBranchId 后 detailVisible = true 打开 900px「机构 - 任职成员」弹窗，并调 loadDetailSessions()：GET /admin/organization/sessions，入参 shId、branchId=this.detailBranchId !== null ? this.detailBranchId : 0。（`callId`: org__branchList__c009__organizationSessions） → 结果：detailSessions 被映射为带 label 的届期数组；优先选中与 councilSessionId 相同的届，否则取数组最后一个届。 （`src/views/member/organization/orgSetting.vue#L609-L613`, `src/views/member/organization/orgSetting.vue#L616-L638`, `src/views/member/organization/orgSetting.vue#L143-L152`）
  3. 条件：仅在 detailSessions 非空（detailSessionId 已确定）时 → 调 loadDetailMembers()：GET /admin/organization/sessionMembers，入参 shId、sessionId=detailSessionId、orgId=detailOrgId || 0、page=detailMemberPage、size=detailMemberSize。方法入口先判 if (!this.detailSessionId) return。（`callId`: org__branchList__c010__organizationSessionMembers） → 结果：res.errno === 0 时用 res.data.list / res.data.total 渲染任职成员表（任职、姓名、手机号、单位名称、单位职务、有效期至），并在 detailMemberTotal > 0 时出现分页。 （`src/views/member/organization/orgSetting.vue#L640-L657`, `src/views/member/organization/orgSetting.vue#L155-L171`）
  4. 条件：仅在弹窗内点击「导入名单」（triggerImportMember 且 detailSessionId 存在）时 → 在「历届会员导入」弹窗（xhy-el-dialog）选择文件：el-upload 的 :action 绑定 offerImportData.file_upload_excel，但 :before-upload="beforeUpload" 返回 false 阻止自动直传，仅把 file.name / file 记入 offerImportData；随后点「开始导入」调 startingImport() → POST /admin/organization/importSessionMembers（multipart，shId、sessionId=detailSessionId、file）。（`callId`: org__branchList__c011__organizationImportSessionMembers） → 结果：导入成功提示 this.$message.success('导入成功')、关闭弹窗并清空 file/fileName，再调 loadDetailMembers() 刷新成员表；未选文件或 detailSessionId 丢失时分别 warning('请先上传导入文件') / warning('届期信息已失效，请关闭后重新打开') 后中止。 （`src/views/member/organization/orgSetting.vue#L659-L667`, `src/views/member/organization/orgSetting.vue#L676-L706`, `src/views/member/organization/orgSetting.vue#L176-L202`）

### 下载历届会员导入模板（`flow_download_import_template`）
- **触发入口**：`导入弹窗内「下载模板」` / `@click="downloadImportTemp"`（`src/views/member/organization/orgSetting.vue#L182`）
- **前置条件**：已在「历届会员导入」弹窗内（由详情弹窗「导入名单」打开）
  1. 条件：无条件 → downloadImportTemp() 调用混入方法 this.downloadFileMixin({fileUrl: importTemp, fileName: '历届会员导入模板'})：非图片地址走 window.open(fileUrl, '_blank') 打开静态 xlsx；在 window.xhyIframeSource === 'consoleH5' 的 iframe 环境下改为 copyTextMixin 复制链接并 $confirm('请打开浏览器下载', '链接已复制')。 → 结果：浏览器新窗口/下载动作取得导入模板，不产生后端接口调用。 （`src/views/member/organization/orgSetting.vue#L669-L674`, `src/common/mixin.js#L365-L380`）

### （同组件「会员大会」视图）维护组织架构及排序（`flow_member_org_manage`）
- **触发入口**：`「添加组织」「编辑」「删除」与「请选择分支机构」下拉` / `@click="addMemberOrg" / @click="editMemberOrg(scope.row)" / @click="deleteMemberOrg(scope.row)" / @change="loadMemberList"`（`src/views/member/organization/orgSetting.vue#L123`, `src/views/member/organization/orgSetting.vue#L135-L136`, `src/views/member/organization/orgSetting.vue#L115-L121`）
- **前置条件**：仅在 pageMode === 'member'（会员大会路由 /user/OrgSetting，菜单「会员管理 -> 会员大会」）时 showMemberAssembly 为真、该区块可见；本路由下 v-show 为 false；「添加组织」「编辑」受 v-perm="'orgSetting.edit'" 控制；「删除」无权限指令约束；分支机构下拉仅在 !branchIdMixin && haveBranch && $independentBranch 时渲染
  1. 条件：仅在下拉选择变化时 → loadMemberList()：GET /admin/organization/list，入参 shId、jobType=1、branchId=memberBranchId != null ? memberBranchId : (branchIdMixin != null ? branchIdMixin : 0)。（`callId`: org__branchList__c012__organizationList） → 结果：memberOrgList 与 memberCount（组织总数）被刷新。 （`src/views/member/organization/orgSetting.vue#L720-L733`, `src/views/member/organization/orgSetting.vue#L111-L114`）
  2. 条件：仅在点击「添加组织」或「编辑」时 → addMemberOrg() 跳 /user/OrgModify 并带 query {jobType: 1, branchId: memberBranchId}；editMemberOrg(row) 跳 /user/OrgModify 并带 query {id: row.id, jobType: 1}。 → 结果：进入组织架构新增 / 编辑页。 （`src/views/member/organization/orgSetting.vue#L735-L747`）
  3. 条件：仅在点击「删除」且在二次确认中点击确定时 → deleteMemberOrg(row)：await this.$confirm('您确定要删除该架构吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'}) 通过后 POST /admin/organization/{id}/delete，入参 id=row.id、shId=$getShId()。（`callId`: org__branchList__c013__organizationDelete） → 结果：提示 this.$message.success('删除成功') 后调 loadMemberList() 刷新该表。 （`src/views/member/organization/orgSetting.vue#L749-L754`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__branchList__c001__organizationSessions` | loadCouncilSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/orgSetting.vue#L373-L376` |
| `org__branchList__c002__organizationList` | 按届查看 | `GET /admin/organization/list` | `7338d68085f661ee4d5057701d3ee8ece39a8bd916517f125b362bf3a1e09bd1` | - | `src/views/member/organization/orgSetting.vue#L402-L406` |
| `org__branchList__c003__organizationDelete` | 删除 | `POST /admin/organization/{*}/delete` | `36ea6a3b6323c38faabea6c20dea6ea229b6ea057c3490369fca3e4c8eaa3aea` | - | `src/views/member/organization/orgSetting.vue#L427` |
| `org__branchList__c004__organizationBranchList` | loadBranchList | `GET /admin/organization/branchList` | `a7861f0f06b3f75d1393bb31ffaaa68abdcbf9f3b69de84cc2c0e0393859f4ae` | - | `src/views/member/organization/orgSetting.vue#L474` |
| `org__branchList__c005__organizationPrepareChangeover` | 准备换届 | `POST /admin/organization/prepareChangeover` | `95e2b76ad2db47472dfee9d67ac85a66be575da1945e6230923365a9fc180c51` | - | `src/views/member/organization/orgSetting.vue#L526` |
| `org__branchList__c006__organizationCancelChangeover` | 取消换届 | `POST /admin/organization/cancelChangeover` | `5b6e709c62509a17829bda17ece06a5d4dc5c01ad11d8a45eb1898ef63b1925e` | - | `src/views/member/organization/orgSetting.vue#L537` |
| `org__branchList__c007__getWxCode` | showOfferApplyCode | `GET /admin/sms/getWxCode` | `cf4199b7538c2d3e3e9db44ade012b78f75e4f9805bc81903dc8a9619da243c8` | if (this.codeBranchId === row.id && this.offerApplyCode) return | `src/views/member/organization/orgSetting.vue#L549-L553` |
| `org__branchList__c008__committeeHomeCode` | showCommitteeHomeCode | `GET /admin/chamber_branch/committeeHomeCode` | `e3dc4357309ccf3fc172459b7a2a051a146021f9bab7aa611b0eaec713c98487` | if (this.homeCodeBranchId === row.id && this.committeeHomeCode) return | `src/views/member/organization/orgSetting.vue#L564-L567` |
| `org__branchList__c009__organizationSessions` | loadDetailSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/orgSetting.vue#L618-L621` |
| `org__branchList__c010__organizationSessionMembers` | loadDetailMembers | `GET /admin/organization/sessionMembers` | `d9e99a0859ef418e7d65f1291191f42414f01531dcccb30e4529cac855a27108` | if (!this.detailSessionId) return | `src/views/member/organization/orgSetting.vue#L643-L649` |
| `org__branchList__c011__organizationImportSessionMembers` | 开始导入 | `POST /admin/organization/importSessionMembers` | `4fbb7c692e51716417f5245f9f37c52e9799ce6af0955dd15ab5cfb0cf86f690` | if (!this.offerImportData.file) { this.$message.warning('请先上传导入文件') return } ; if (!this.detailSessionId) { this.$message.warning('届期信息已失效，请关闭后重新打开') return } | `src/views/member/organization/orgSetting.vue#L693-L697` |
| `org__branchList__c012__organizationList` | 请选择分支机构 | `GET /admin/organization/list` | `7338d68085f661ee4d5057701d3ee8ece39a8bd916517f125b362bf3a1e09bd1` | - | `src/views/member/organization/orgSetting.vue#L722-L726` |
| `org__branchList__c013__organizationDelete` | 删除 | `POST /admin/organization/{*}/delete` | `36ea6a3b6323c38faabea6c20dea6ea229b6ea057c3490369fca3e4c8eaa3aea` | - | `src/views/member/organization/orgSetting.vue#L751` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `org__branchList__c004__organizationBranchList` | `data.list` | `list` | 是 | - | `src/views/member/organization/orgSetting.vue#L476` |
| `org__branchList__c004__organizationBranchList` | `data.total` | `total` | 是 | - | `src/views/member/organization/orgSetting.vue#L477` |
| `org__branchList__c010__organizationSessionMembers` | `data.list` | `list` | 是 | - | `src/views/member/organization/orgSetting.vue#L651` |
| `org__branchList__c010__organizationSessionMembers` | `data.total` | `total` | 是 | - | `src/views/member/organization/orgSetting.vue#L652` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__OrgModify`（参数：jobType, branchId，`src/views/member/organization/orgSetting.vue#L418`）
  - `push` → `user__OrgModify`（参数：id, jobType，`src/views/member/organization/orgSetting.vue#L422`）
  - `push` → `user__sessionSet`（参数：mode, orgName, branchId，`src/views/member/organization/orgSetting.vue#L433-L436`）
  - `push` → `user__sessionSet`（参数：mode, headquarters, orgName, branchId，`src/views/member/organization/orgSetting.vue#L441-L444`）
  - `push` → `org__branchDetail`（参数：branchId, branchName, introduction，`src/views/member/organization/orgSetting.vue#L583-L590`）
  - `push` → `org__offerManage`（参数：branchId, branchName, tab，`src/views/member/organization/orgSetting.vue#L594-L597`）
  - `push` → `org__memberOfferList`（参数：orgId, orgType，`src/views/member/organization/orgSetting.vue#L603-L606`）
  - `push` → `user__OrgModify`（参数：jobType, branchId，`src/views/member/organization/orgSetting.vue#L736-L739`）
  - `push` → `user__OrgModify`（参数：id, jobType，`src/views/member/organization/orgSetting.vue#L743-L746`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__column__DraggedSvg`：会员大会表格首列（width=30）用 v-slot 渲染 <DraggedSvg /> 作为拖拽手柄，与 mounted 里 initDraggableUtil 注册的 Sortable 配合完成行拖拽排序；本路由下该表格所在区块 v-show=false，仅完成挂载与绑定。（`src/views/member/organization/orgSetting.vue#L125-L129`, `src/views/member/organization/orgSetting.vue#L709-L718`）
- **[route_navigation]** `/set/branchSet`：「分支机构设置」按钮内联 this.$router.push('/set/branchSet')：该跳转未登记在契约 outboundNavigations 中，是模板里唯一硬编码的跨页出口；其余跨页出口为 /org/branchDetail、/org/offerManage、/org/memberOfferList、/user/sessionSet、/user/OrgModify。（`src/views/member/organization/orgSetting.vue#L49`, `src/views/member/organization/orgSetting.vue#L582-L606`, `src/views/member/organization/orgSetting.vue#L432-L448`）
- **[api_mutation]** `/admin/organization/{*}/delete`：理事会「删除」与会员大会「删除」都走同一个 organizationDelete（路径由 params.id 拼接），二次确认后删除机构并各自刷新对应列表，属不可逆写操作。（`src/views/member/organization/orgSetting.vue#L425-L430`, `src/views/member/organization/orgSetting.vue#L749-L754`）
- **[file_export]** `历届会员导入模板（importTemp 静态 xlsx）`：downloadImportTemp 走 downloadFileMixin：非图片地址直接 window.open 新窗口下载；consoleH5 iframe 环境下改为复制链接并用 $confirm 提示用户自行打开浏览器下载。（`src/views/member/organization/orgSetting.vue#L243`, `src/views/member/organization/orgSetting.vue#L669-L674`, `src/common/mixin.js#L365-L380`）
- **[vuex_write]** `Vuex:pageCommonState[$route.fullPath]`：pageStateMixin 的 beforeDestroy 把 needSetDataKeyMixin 声明的 activeTab / memberBranchId / branchTypeFilter / branchKeyword / branchPage 通过 commit('PAGE_COMMON_STATE', [fullPath, {...old, ...new}]) 写回 Vuex，供下次进入同一 fullPath 时在 created 中回填。（`src/common/pageStateMixin.js#L22-L40`, `src/views/member/organization/orgSetting.vue#L254`）

- **边界/异常**：在「删除」/「准备换届」/「取消换届」的 this.$confirm 二次确认框上点击取消 → Promise 被拒绝：deleteCouncilOrg / deleteMemberOrg 因 await 抛错而终止、不发起 organizationDelete，且这两个方法都没有 try/catch，取消或接口 reject 产生的错误无人消费，会形成未处理的 Promise rejection（控制台报错）；prepareChangeover / cancelChangeover 的 .then(...).catch(() => {}) 静默吞掉取消，不提示、不刷新列表。（`src/views/member/organization/orgSetting.vue#L425-L430`, `src/views/member/organization/orgSetting.vue#L522-L542`, `src/views/member/organization/orgSetting.vue#L749-L754`）
- **边界/异常**：prepareChangeover / cancelChangeover 返回 res.errno !== 0 → 方法内 `if (res.errno !== 0) return` 直接返回：不弹成功提示、不调 loadBranchList，列表状态保持原样，也不会出现任何错误提示——organizationPrepareChangeover / organizationCancelChangeover 由 http.post 直接 resolve 响应体、未套 resFn，全局响应拦截器只处理 errno 496（网站升级）与 401/556（登录过期），普通 errno !== 0 的 errmsg 被直接丢弃；网络/HTTP 异常时响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject，随后被 .catch(() => {}) 静默吞掉。（`src/views/member/organization/orgSetting.vue#L526-L529`, `src/views/member/organization/orgSetting.vue#L537-L540`, `src/plugins/axios.js#L160-L196`）
- **边界/异常**：同一机构重复点「•••」中的任职申请码 / 主页码 → 命中缓存早退——任职申请码在 `this.codeBranchId === row.id && this.offerApplyCode` 成立时直接复用上一张图；主页码同理判断 `this.homeCodeBranchId === row.id && this.committeeHomeCode`，避免重复请求；主页码响应迟到时用 `this.homeCodeBranchId !== row.id` 丢弃过期结果，接口报错则关闭弹窗并 warning。（`src/views/member/organization/orgSetting.vue#L546-L548`, `src/views/member/organization/orgSetting.vue#L561-L579`）
- **边界/异常**：分支机构列表 / 理事会列表 / 成员列表请求抛异常 → 各自 catch 分支把数据清空：loadBranchList 置 branchList=[] 且 branchTotal=0（分页器随 v-if="branchTotal > 0" 消失）；loadCouncilSessions / loadCouncilList 清空 councilOrgList；loadDetailSessions 清空 detailSessions 与 detailMembers；loadDetailMembers 清空 detailMembers。（`src/views/member/organization/orgSetting.vue#L395-L397`, `src/views/member/organization/orgSetting.vue#L408-L410`, `src/views/member/organization/orgSetting.vue#L479-L482`, `src/views/member/organization/orgSetting.vue#L634-L637`, `src/views/member/organization/orgSetting.vue#L654-L656`）
- **边界/异常**：机构已注销（Number(row.upline) === 0）或正处于换届中（Number(row.changeoverStatus) === 1） → 已注销行的「任职管理」「•••」以及操作组内分隔线一并隐藏，且「准备换届」「取消换届」均不出现；换届中行只出现「取消换届」。状态列文案按 isBranchOffline('已注销') > isBranchChanging('换届中') > row.session?.status || '正常' 的优先级取值，并映射 status-normal / status-warning / status-offline 配色。（`src/views/member/organization/orgSetting.vue#L85-L100`, `src/views/member/organization/orgSetting.vue#L489-L515`）
- **边界/异常**：当前账号是分会身份（branchIdMixin 非 0） → canOperateBranch(row) 仅对 Number(row.id) === Number(branchIdMixin) 的行返回 true，其余行整组操作按钮不渲染；「分支机构设置」按钮（v-if="!branchIdMixin"）与会员大会的分支机构下拉（v-if="!branchIdMixin && haveBranch && $independentBranch"）同时隐藏。（`src/views/member/organization/orgSetting.vue#L49`, `src/views/member/organization/orgSetting.vue#L115-L121`, `src/views/member/organization/orgSetting.vue#L493-L497`）
- **边界/异常**：在本路由（pageMode === 'branch'）下尝试点击理事会 / 会员大会区块的按钮 → 不可达：三块视图用 v-show 渲染，理事会区块与会员大会区块始终在 DOM 中但 display 为 none，按钮无法点击；这些交互（organizationSessions 届期加载、organizationList 机构列表、机构增删改、届期成员弹窗与导入名单、组织下拉与拖拽排序）只有在各自路由视图（/org/councilSetting、/user/OrgSetting）下才可触发。（`src/views/member/organization/orgSetting.vue#L4`, `src/views/member/organization/orgSetting.vue#L34`, `src/views/member/organization/orgSetting.vue#L111`, `src/views/member/organization/orgSetting.vue#L304-L313`）
- **边界/异常**：在 /org/councilSetting、/org/branchList、/user/OrgSetting 三路由间切换，或切换身份 / 视图刷新导致 router-view key 变化时 → Home.vue 的 router-view 以 $route.name（再拼 identityViewKey、viewRefreshKey）作 key（src/views/Home.vue#L186），keep-alive 已注释掉（src/views/Home.vue#L183-L185）：$route.name 变化时旧实例被销毁、新实例重建，数据由新实例的 mounted → onTabClick 按新的 pageMode 拉取，返回态由 pageStateMixin 的 beforeDestroy / created 按各自 fullPath 维护；因此组件内 watch '$route.name' 与 activated() 都不会触发，属不可达代码（activated 还需要 keep-alive 才会执行，而本应用 router-view 未启用 keep-alive）。（`src/views/Home.vue#L183-L186`, `src/views/member/organization/orgSetting.vue#L326-L331`, `src/views/member/organization/orgSetting.vue#L333-L340`, `src/views/member/organization/orgSetting.vue#L342-L351`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 comp__components__column__DraggedSvg 只是拖拽手柄图标（apiCallCount=0），真正的排序请求由 initDraggableUtil 内部调用 apiMethod=updateOrganizationSort 发起；该接口不属于本页契约 apiCalls，故未占用任何 callId，其请求参数与失败处理未在本页切片内展开。（`src/views/member/organization/orgSetting.vue#L125-L129`, `src/views/member/organization/orgSetting.vue#L709-L718`）
- **[runtime_dependent]**（`refId=None`）：pageMode 由 this.$route.name 动态计算（'councilSetting' → 'council'，'orgBranchList' → 'branch'，其余 → 'member'），三块视图共用同一份 data 与 mixin 状态；因此同一份源码在不同路由下的可见区块、首屏请求与可点击按钮都不同，本叙述以 /org/branchList（branch）为主视图并标注了其它视图的触发条件。（`src/views/member/organization/orgSetting.vue#L304-L313`, `src/views/member/organization/orgSetting.vue#L333-L340`）
- **[other]**（`refId=None`）：查询参数 sessionId 只在理事会区块的 loadCouncilSessions 内被读取（用于预选届期），分支机构区块不读取 query；契约把 sessionId 登记为本页 queryParamsRead，但其实际作用范围限于同组件的理事会视图。（`src/views/member/organization/orgSetting.vue#L383-L392`）
