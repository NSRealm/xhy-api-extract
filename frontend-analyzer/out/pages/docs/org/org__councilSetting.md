# `/org/councilSetting` — 机构管理 > 理事会

- **`pageId`**：`org__councilSetting` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/organization/orgSetting.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L921-L928`

## 一、页面概览

「理事会」页（/org/councilSetting，左侧菜单「机构管理 -> 理事会」）的入口组件 src/views/member/organization/orgSetting.vue 被三条路由共用，computed pageMode 依据 this.$route.name 决定渲染哪一块（councilSetting 对应「理事会」、orgBranchList 对应「分支机构」、OrgSetting 对应「会员大会」），本路由只显示理事会区块，其余两块由 v-show 隐藏但仍渲染 DOM。首屏先调 /admin/organization/sessions 拉届期、随后调 /admin/organization/list（jobType=2）拉理事会机构（列表请求不带届期参数），支持按届查看、添加/设置机构（跳转 /user/OrgModify）、删除、查看任职成员弹窗（含届期与成员分页）、以及跳转 /user/sessionSet 管理历届。共用组件的分支机构视图另提供类型/关键词筛选、准备/取消换届、任职管理入口和任职申请码/主页码二维码；会员大会视图提供分支机构切换、组织编辑删除与 DraggedSvg 拖拽排序（updateOrganizationSort）。左侧菜单显隐由后端 res.path 重算；路由准入只校验登录态与 meta.adminPerm，本路由无 adminPerm，因此不按后端菜单路径限制已登录用户 URL 直达。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「机构管理 -> 理事会」进入 /org/councilSetting。/org 分组本身 redirect 到 /org/JobSetting，本页是它的 children 之一（router/index.js 中 path 'councilSetting'、name 'councilSetting'、meta.title '理事会'）；同一入口组件还被 /org/branchList（name=orgBranchList）与 /user/OrgSetting（name=OrgSetting）复用，靠 computed pageMode 区分视图。
- **URL 参数**：sessionId=届期 ID：loadCouncilSessions 拉到届期后用 String(s.id) === String(this.$route.query.sessionId) 匹配，命中则选中该届；未命中且当前尚未选择时回退到 current === true 的届

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/councilSetting`） · 静态隐藏：`False`
- 本路由挂在 asyncRouterMap 的 /org 分组 children 下，未设置静态 hidden，也未声明 meta.adminPerm
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端返回的 res.path 重算：child.meta.hidden 取决于 checkPathExistence(role, '/org', '/org/councilSetting')，后端下发该路径时左侧菜单显示、未下发时隐藏；该计算只影响左侧导航可见性，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 列表内：getShId() / getAdminId() / getAuthorization() 任一缺失时 beforeEach 重定向到 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 meta.adminPerm 拦截；本路由无 meta.adminPerm，已登录用户可直接通过 URL 直达，不按后端菜单路径拦截直达

### 2.3 页内控件门控（`uiElementGuards`）
- 三个视图块互斥显示：理事会 v-show="pageMode === 'council'"、分支机构 v-show="pageMode === 'branch'"、会员大会 v-show="showMemberAssembly"（showMemberAssembly 为 computed，等于 pageMode === 'member'）；本路由只显示理事会块
- 「添加机构」「设置」「添加组织」「编辑」四个按钮受 v-perm="'orgSetting.edit'" 控制，无该权限时按钮不渲染
- 理事会表格「删除」按钮 v-if="canDeleteCouncilOrg(scope.row)"，即 row.orgName 不属于常量 COUNCIL_ORG_NAMES（['理事会','监事会']）时才显示
- 分支机构操作列整体包在 v-if="canOperateBranch(row)" 的 div 内：branchIdMixin 为空时恒为 true，否则仅 Number(row.id) === Number(this.branchIdMixin) 的本分行返回 true
- 「任职管理」「•••」下拉与分隔线受 v-if="!isBranchOffline(row)"（Number(row.upline) !== 0）控制；「准备换届」v-if="!isBranchOffline(row) && !isBranchChanging(row)"，「取消换届」v-if="!isBranchOffline(row) && isBranchChanging(row)"（isBranchChanging 为 Number(row.changeoverStatus) === 1）
- 「•••」下拉中「主页码」菜单项仅 Number(row.branchType) === 2 时出现，「任职申请码」始终出现
- 「分支机构设置」按钮 v-if="!branchIdMixin"（分会管理员不显示）；会员大会的分支机构选择器 v-if="!branchIdMixin && haveBranch && $independentBranch"
- 分页条件渲染：分支机构分页 v-if="branchTotal > 0"，详情弹窗成员分页 v-if="detailMemberTotal > 0"
- 两个二维码弹窗按数据渲染：任职申请码 img v-if="offerApplyCode" 否则显示「二维码生成中...」；专委会主页码 img v-if="committeeHomeCode" 否则同样显示「二维码生成中...」

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 10 条 xhy-api 后端接口契约（/admin/organization/sessions、/admin/organization/list、/admin/organization/{*}/delete、/admin/organization/branchList、/admin/organization/prepareChangeover、/admin/organization/cancelChangeover、/admin/organization/sessionMembers、/admin/organization/importSessionMembers、/admin/sms/getWxCode、/admin/chamber_branch/committeeHomeCode），全部需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token，并由全局 Axios 封装自动注入 shId / branchId 及 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 先于组件自身钩子执行） → pageStateMixin 的 created 以 this.$route.fullPath 为 key 从 Vuex pageCommonState 取出上次离开本页时缓存的字段，并用 this.hasOwnProperty 逐个回填；本页在 data 中声明了 needSetDataKeyMixin = ['activeTab','memberBranchId','branchTypeFilter','branchKeyword','branchPage']，组件自身没有 created 钩子。；结果：回填上次的 tab、会员大会分支机构、分支机构类型/关键词/页码等界面状态（随后 mounted 会用 pageMode 覆盖 activeTab）。 （证据：`src/views/member/organization/orgSetting.vue#L254`, `src/views/member/organization/orgSetting.vue#L250`, `src/common/pageStateMixin.js#L10-L20`）
2. **[mounted]** 条件：无条件（this.$route.name === 'councilSetting'，pageMode 计算为 'council'） → mounted 中先执行 this.activeTab = this.pageMode，再调用 this.onTabClick()；因 activeTab === 'council' 进入 this.loadCouncilSessions()，立即以 GET /admin/organization/sessions 发起首屏请求（shId = this.$getShId()、branchId = 0），未 await，先返回 Promise。（覆盖 `callId`: org__councilSetting__c001__organizationSessions）；结果：发出届期列表请求；同一组件若以 branch/member 路由打开，onTabClick 的分派改走 loadBranchList / loadMemberList。 （证据：`src/views/member/organization/orgSetting.vue#L305-L313`, `src/views/member/organization/orgSetting.vue#L333-L335`, `src/views/member/organization/orgSetting.vue#L361-L369`, `src/views/member/organization/orgSetting.vue#L371-L376`）
3. **[mounted]** 条件：无条件（与第 2 步的异步请求互不阻塞） → mounted 末尾注册 this.$nextTick(() => this.initializeMemberSortable())：DOM 就绪后取 this.$refs.MemberTable，调用 initDraggableUtil({ context, tableRef: this.$refs.MemberTable, listName: 'memberOrgList', apiMethod: updateOrganizationSort, callback: this.loadMemberList }) 绑定会员大会表格的拖拽排序；本路由该表格位于 v-show="showMemberAssembly" 的隐藏区块，但仍渲染出 DOM 并完成绑定。；结果：会员大会表格获得拖拽手柄与排序提交回调（本路由不可见，切到 route.name='OrgSetting' 的会员大会视图后才可操作）。 （证据：`src/views/member/organization/orgSetting.vue#L336-L339`, `src/views/member/organization/orgSetting.vue#L708-L718`, `src/views/member/organization/orgSetting.vue#L125-L129`）
4. **[mounted]** 条件：仅在 organizationSessions 返回 res.errno === 0 时（organizationSessions 未经 resFn 解包，返回 { errno, data, errmsg }） → loadCouncilSessions 把 res.data 映射为带 label=`第${sessionNum}届` 的 councilSessions：先用 $route.query.sessionId 匹配、未命中且列表非空又尚未选中时取 current === true 的届；随后调用 this.loadCouncilList()，以 GET /admin/organization/list 拉理事会机构（shId、branchId=0、jobType=2）。organizationList 经 http.resFn 解包，返回值即机构数组。（覆盖 `callId`: org__councilSetting__c002__organizationList）；结果：councilOrgList = res || []，渲染理事会机构名称列表；两个请求都是 async/await 串行依赖（届期先、机构后）。 （证据：`src/views/member/organization/orgSetting.vue#L377-L393`, `src/views/member/organization/orgSetting.vue#L400-L407`, `src/api/job.js#L76-L78`, `src/api/job.js#L120-L122`）

## 四、用户核心交互流

### 按届查看理事会机构列表（`flow_council_session_filter`）
- **触发入口**：`按届查看（届期下拉）` / `@change="loadCouncilList"`（`src/views/member/organization/orgSetting.vue#L7-L10`）
- **前置条件**：pageMode === 'council'（区块 v-show="pageMode === 'council'"）；councilSessions 已由 loadCouncilSessions 填充，下拉选项 label 为「第X届」
  1. 条件：无条件 → change 直接触发 loadCouncilList()，以 GET /admin/organization/list 重新请求（shId、branchId=0、jobType=2；请求参数中不含 councilSessionId），返回数组整体赋给 councilOrgList。（`callId`: org__councilSetting__c002__organizationList） → 结果：机构列表被整体替换；由于请求不带届期，切换届别不会改变返回的机构，councilSessionId 只影响顶部届期时间展示与 isCurrentCouncilSession 的跳转分支。 （`src/views/member/organization/orgSetting.vue#L7-L10`, `src/views/member/organization/orgSetting.vue#L400-L407`, `src/views/member/organization/orgSetting.vue#L321-L323`）

### 从理事会页进入历届设置（`flow_council_history`）
- **触发入口**：`历届` / `@click="goSessionSet('理事会', 0)"`（`src/views/member/organization/orgSetting.vue#L14`）
  1. 条件：无条件 → goSessionSet(orgName='理事会', branchId=0) 执行 this.$router.push({ path: '/user/sessionSet', query: { mode: 'org', orgName, branchId } })。 → 结果：跳转历届（届期）设置页，携带组织名「理事会」与 branchId=0（总会）。 （`src/views/member/organization/orgSetting.vue#L14`, `src/views/member/organization/orgSetting.vue#L432-L437`）

### 添加理事会机构（`flow_council_org_create`）
- **触发入口**：`添加机构` / `@click="addCouncilOrg"`（`src/views/member/organization/orgSetting.vue#L16`）
- **前置条件**：pageMode === 'council'；v-perm="'orgSetting.edit'" 通过（按钮仅在具备该权限时渲染）
  1. 条件：无条件 → addCouncilOrg() 执行 this.$router.push({ path: '/user/OrgModify', query: { jobType: 2, branchId: 0 } })，不调用任何接口。 → 结果：进入组织维护页，jobType=2 表示理事会机构、branchId=0 表示总会。 （`src/views/member/organization/orgSetting.vue#L16`, `src/views/member/organization/orgSetting.vue#L417-L419`）

### 设置（编辑）单个理事会机构（`flow_council_org_edit`）
- **触发入口**：`设置` / `@click="editCouncilOrg(scope.row)"`（`src/views/member/organization/orgSetting.vue#L25`）
- **前置条件**：pageMode === 'council'；v-perm="'orgSetting.edit'" 通过
  1. 条件：无条件 → editCouncilOrg(row) 执行 this.$router.push({ path: '/user/OrgModify', query: { id: row.id, jobType: 2 } })。 → 结果：进入组织维护页并带上机构 id 进入编辑态。 （`src/views/member/organization/orgSetting.vue#L25`, `src/views/member/organization/orgSetting.vue#L421-L423`）

### 删除理事会机构（`flow_council_org_delete`）
- **触发入口**：`删除` / `@click="deleteCouncilOrg(scope.row)"`（`src/views/member/organization/orgSetting.vue#L26-L27`）
- **前置条件**：pageMode === 'council'；v-if="canDeleteCouncilOrg(scope.row)" 成立：row.orgName 不属于 COUNCIL_ORG_NAMES（['理事会','监事会']）
  1. 条件：无条件 → await this.$confirm('您确定要删除该机构吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', { type: 'warning' })。 → 结果：点「确定」继续；点「取消」$confirm 的 Promise reject，deleteCouncilOrg 未捕获该 reject（方法无 try/catch），删除请求不会发出，并留下未处理的 Promise rejection（控制台报错）。 （`src/views/member/organization/orgSetting.vue#L425-L426`）
  2. 条件：仅在二次确认通过后 → await organizationDelete({ id: row.id, shId: this.$getShId() })，即 POST /admin/organization/{id}/delete。（`callId`: org__councilSetting__c003__organizationDelete） → 结果：删除该理事会机构。 （`src/views/member/organization/orgSetting.vue#L427`, `src/api/job.js#L85-L87`）
  3. 条件：仅在删除请求成功返回后 → this.$message.success('删除成功') 后调用 this.loadCouncilList() 重新拉取 GET /admin/organization/list。（`callId`: org__councilSetting__c002__organizationList） → 结果：理事会机构列表刷新；删除流程无 try/catch：organizationDelete 走 http.resFn，业务失败时 resFn 先 warning 并 reject，$message.success('删除成功') 与 loadCouncilList 都不会执行，且该 rejection 未被捕获。 （`src/views/member/organization/orgSetting.vue#L428-L429`）

### 查看理事会机构任职成员（`flow_council_org_detail`）
- **触发入口**：`详情` / `@click="showOrgDetail(scope.row, 0)"`（`src/views/member/organization/orgSetting.vue#L24`）
- **前置条件**：pageMode === 'council'；isCurrentCouncilSession 由 currentCouncilSession != null && currentCouncilSession.current === true 计算，决定跳转还是开弹窗
  1. 条件：仅在 branchId === 0 && this.isCurrentCouncilSession 为 true（当前届） → 不打开弹窗，直接 this.$router.push({ path: '/org/memberOfferList', query: { orgId: row.id, orgType: 'chamber' } }) 后 return。 → 结果：跳转任职列表页并带组织架构筛选（orgType='chamber'）。 （`src/views/member/organization/orgSetting.vue#L600-L607`）
  2. 条件：仅在 branchId === 0 且 isCurrentCouncilSession 为 false（非当前届，或后端未返回 current 标记）时 → 写入 detailOrgName / detailOrgId / detailBranchId，置 detailVisible = true 打开「{detailOrgName} - 任职成员」弹窗，并调用 loadDetailSessions() → GET /admin/organization/sessions（shId、branchId = this.detailBranchId !== null ? this.detailBranchId : 0）。（`callId`: org__councilSetting__c009__organizationSessions） → 结果：拉取该机构的届期列表（dialog 宽度 900px，标题带机构名；弹窗内只展示自动选中的届期名称与起止时间，没有切换届期的控件）。 （`src/views/member/organization/orgSetting.vue#L143-L154`, `src/views/member/organization/orgSetting.vue#L609-L613`, `src/views/member/organization/orgSetting.vue#L616-L621`）
  3. 条件：仅在届期接口返回 res.errno === 0 且 detailSessions.length 非空 → detailSessions 映射出 label；优先取 id === councilSessionId 的届，取不到则取 detailSessions[detailSessions.length - 1]（数组最后一项）赋给 detailSessionId，随后调用 loadDetailMembers() → GET /admin/organization/sessionMembers（shId、sessionId=detailSessionId、orgId=detailOrgId || 0、page、size=10）。（`callId`: org__councilSetting__c010__organizationSessionMembers） → 结果：detailMembers = res.data?.list || []、detailMemberTotal = res.data?.total || 0，弹窗表格展示任职、姓名、手机号、单位名称、单位职务与有效期至。 （`src/views/member/organization/orgSetting.vue#L622-L632`, `src/views/member/organization/orgSetting.vue#L640-L653`）
  4. 条件：仅在 detailMemberTotal > 0（弹窗底部分页 v-if="detailMemberTotal > 0" 渲染） → 点击弹窗分页 @current-change 触发 loadDetailMembers()，按新的 detailMemberPage 重新请求 /admin/organization/sessionMembers。（`callId`: org__councilSetting__c010__organizationSessionMembers） → 结果：弹窗内翻页刷新任职成员列表。 （`src/views/member/organization/orgSetting.vue#L168-L171`, `src/views/member/organization/orgSetting.vue#L640-L649`）

### 从任职成员弹窗进入历届设置（`flow_detail_dialog_history`）
- **触发入口**：`历届（弹窗内）` / `@click="goSessionSet(detailOrgName, 0); detailVisible = false"`（`src/views/member/organization/orgSetting.vue#L150-L151`）
- **前置条件**：detailVisible 弹窗已打开
  1. 条件：无条件 → 先 goSessionSet(detailOrgName, 0) 执行 this.$router.push({ path: '/user/sessionSet', query: { mode: 'org', orgName, branchId: 0 } })，再置 detailVisible = false 关闭弹窗。 → 结果：跳转历届设置页并关闭当前弹窗，避免返回时残留遮罩。 （`src/views/member/organization/orgSetting.vue#L150-L151`, `src/views/member/organization/orgSetting.vue#L432-L437`）

### 导入历届会员名单（`flow_detail_import_members`）
- **触发入口**：`导入名单` / `@click="triggerImportMember"`（`src/views/member/organization/orgSetting.vue#L153`）
- **前置条件**：detailVisible 弹窗已打开；detailSessionId 非空（否则 triggerImportMember 直接 warning「请先选择届期」并中止）
  1. 条件：仅在 this.detailSessionId 非空 → triggerImportMember() 置 offerImportData.vis = true 打开「历届会员导入」弹窗，同时清空 fileName 与 file，不调用接口。 → 结果：弹窗展示导入须知（必须有任职和姓名）、模板下载入口与上传区。 （`src/views/member/organization/orgSetting.vue#L153`, `src/views/member/organization/orgSetting.vue#L175-L202`, `src/views/member/organization/orgSetting.vue#L659-L667`）
  2. 条件：无条件（弹窗内点「上传文件」选择 .xls/.xlsx，limit=1、multiple=false） → el-upload 的 before-upload 钩子 beforeUpload(file) 记录 file.name / file 并提示成功，随后 return false 阻止 el-upload 自动向 offerImportData.file_upload_excel 发起上传；超过 1 个文件时触发 on-exceed 提示「只能上传一个文件！」。 → 结果：文件只保存在前端 offerImportData.file（fileName 展示文件名），不发生网络上传。 （`src/views/member/organization/orgSetting.vue#L187-L194`, `src/views/member/organization/orgSetting.vue#L676-L681`）
  3. 条件：仅在 offerImportData.file 非空且 detailSessionId 非空（两个前置校验内部依次 warning 并 return） → startingImport() 调用 POST /admin/organization/importSessionMembers，multipart/form-data 携带 shId、sessionId、file（api 层用 FormData 组装后 http.upload 并经 resFn 解包）。（`callId`: org__councilSetting__c011__organizationImportSessionMembers） → 结果：成功提示「导入成功」、关闭弹窗、清空文件并调用 loadDetailMembers() 刷新弹窗成员列表；异常走空 catch（注释：resFn 已处理错误提示）。 （`src/views/member/organization/orgSetting.vue#L683-L706`, `src/api/job.js#L151-L157`）
  4. 条件：无条件 → 点「取 消」置 offerImportData.vis = false 关闭弹窗。 → 结果：放弃本次导入，已选文件不提交。 （`src/views/member/organization/orgSetting.vue#L200`）

### 下载历届会员导入模板（`flow_import_template_download`）
- **触发入口**：`下载模板` / `@click="downloadImportTemp"`（`src/views/member/organization/orgSetting.vue#L182`）
- **前置条件**：「历届会员导入」弹窗已打开
  1. 条件：无条件 → downloadImportTemp() 调用 mixin 的 downloadFileMixin({ fileUrl: importTemp, fileName: '历届会员导入模板' })，importTemp 为常量 https://static.xiehuiyi.com/xhy_assets/console/excel/历届会员导入模板.xlsx；非图片且 windowOpen 时直接 window.open(fileUrl, '_blank')。 → 结果：浏览器新开页签下载模板文件；若运行在 window.xhyIframeSource === 'consoleH5' 的 iframe 中，则改为 copyTextMixin 复制链接并弹 confirm「请打开浏览器下载」。 （`src/views/member/organization/orgSetting.vue#L242-L245`, `src/views/member/organization/orgSetting.vue#L669-L674`, `src/common/mixin.js#L365-L380`）

### 分支机构类型/关键词筛选与分页（共用工件的分支机构视图）（`flow_branch_filter_and_paging`）
- **触发入口**：`类型切换（全部 / 专委会 / 服务中心）` / `@change="onBranchTypeFilterChange"`（`src/views/member/organization/orgSetting.vue#L37-L42`）
- **前置条件**：仅当同一入口组件以 /org/branchList（route.name === 'orgBranchList'，pageMode === 'branch'）打开时本区块及按钮可见；本路由 /org/councilSetting 下整块被 v-show="pageMode === 'branch'" 隐藏，入口不可点
  1. 条件：无条件 → onBranchTypeFilterChange()：branchPage = 1 后调用 loadBranchList()；GET /admin/organization/branchList 参数为 shId、keyword=(branchKeyword || '').trim()、page、size=10，仅当 branchTypeFilter != null 时才附带 branchType（选「全部」时该字段不下发）。（`callId`: org__councilSetting__c004__organizationBranchList） → 结果：organizationBranchList 未解包，返回 { errno, data }；errno === 0 时 branchList = res.data?.list || []、branchTotal = res.data?.total || 0。 （`src/views/member/organization/orgSetting.vue#L450-L453`, `src/views/member/organization/orgSetting.vue#L465-L478`, `src/api/job.js#L163-L165`）
  2. 条件：仅在「搜索机构名称」输入后 300ms 防抖到期 → onBranchKeywordInput（debounce 300ms 包裹）→ branchPage = 1 后再次 loadBranchList()，携带 trim 后的 keyword 与当前 branchTypeFilter。（`callId`: org__councilSetting__c004__organizationBranchList） → 结果：按机构名称关键字过滤并回到第 1 页；点输入框清除按钮走 onBranchKeywordClear，同样重置页码后重新请求。 （`src/views/member/organization/orgSetting.vue#L43-L46`, `src/views/member/organization/orgSetting.vue#L455-L463`）
  3. 条件：仅在 branchTotal > 0（分页 v-if="branchTotal > 0" 渲染） → 点击分页 @current-change 触发 loadBranchList()，按新的 branchPage 重新请求 /admin/organization/branchList。（`callId`: org__councilSetting__c004__organizationBranchList） → 结果：列表按页刷新，序号列由 branchSerial(index) = (branchPage - 1) * branchSize + index + 1 计算。 （`src/views/member/organization/orgSetting.vue#L105-L107`, `src/views/member/organization/orgSetting.vue#L485-L487`）

### 查看分支机构详情（`flow_branch_detail`）
- **触发入口**：`详情（分支机构行）` / `@click="showBranchDetail(row)"`（`src/views/member/organization/orgSetting.vue#L86`）
- **前置条件**：pageMode === 'branch'（本路由隐藏）；v-if="canOperateBranch(row)"：branchIdMixin 为空时恒 true，否则仅 Number(row.id) === Number(this.branchIdMixin)
  1. 条件：无条件 → showBranchDetail(row) 执行 this.$router.push({ path: '/org/branchDetail', query: { branchId: row.id, branchName: row.branchName, introduction: row.introduction || '' } })。 → 结果：进入分支机构详情页并带上机构名与简介（简介缺省为空串）。 （`src/views/member/organization/orgSetting.vue#L86`, `src/views/member/organization/orgSetting.vue#L582-L591`, `src/views/member/organization/orgSetting.vue#L493-L497`）

### 进入分支机构任职管理（`flow_branch_offer_manage`）
- **触发入口**：`任职管理` / `@click="goOfferManage(row)"`（`src/views/member/organization/orgSetting.vue#L87`）
- **前置条件**：pageMode === 'branch'（本路由隐藏）；v-if="canOperateBranch(row)"；另需 v-if="!isBranchOffline(row)"（Number(row.upline) !== 0）；「候选人数量」列在 canOperateBranch 为 true 时以按钮形式调用同一方法（L68）
  1. 条件：无条件 → goOfferManage(row) 执行 this.$router.push({ path: '/org/offerManage', query: { branchId: row.id, branchName: row.branchName, tab: 'candidate' } })。 → 结果：进入任职管理页并默认定位到候选人 tab。 （`src/views/member/organization/orgSetting.vue#L66-L70`, `src/views/member/organization/orgSetting.vue#L87`, `src/views/member/organization/orgSetting.vue#L593-L598`）

### 查看分支机构历届（`flow_branch_history`）
- **触发入口**：`历届（分支机构行）` / `@click="openBranchSessions(row)"`（`src/views/member/organization/orgSetting.vue#L88`）
- **前置条件**：pageMode === 'branch'（本路由隐藏）；v-if="canOperateBranch(row)"
  1. 条件：仅在 Number(row.id) === 0（表格中的「总会」行，L60 显示总会 tag） → openBranchSessions 直接 this.$router.push({ path: '/user/sessionSet', query: { mode: 'org', headquarters: 1, orgName: row.branchName, branchId: 0 } }) 并 return。 → 结果：总会历届设置页，额外带 headquarters=1 标记。 （`src/views/member/organization/orgSetting.vue#L439-L446`）
  2. 条件：仅在 Number(row.id) !== 0（普通分会行） → 回退到 goSessionSet(row.branchName, row.id)，push /user/sessionSet（mode: 'org', orgName, branchId=row.id）。 → 结果：分会历届设置页，branchId 为当前分会。 （`src/views/member/organization/orgSetting.vue#L439-L448`, `src/views/member/organization/orgSetting.vue#L432-L437`）

### 准备换届（`flow_branch_prepare_changeover`）
- **触发入口**：`准备换届` / `@click="prepareChangeover(row)"`（`src/views/member/organization/orgSetting.vue#L89-L90`）
- **前置条件**：pageMode === 'branch'（本路由隐藏）；v-if="!isBranchOffline(row) && !isBranchChanging(row)"：机构未注销（upline !== 0）且 changeoverStatus !== 1
  1. 条件：无条件 → this.$confirm('进入换届中后，现任继续履职，下一届名单在候选中维护，期间不可转正。', '准备换届', { type: 'warning' })。 → 结果：确认后进入下一步；取消时 .catch(() => {}) 静默忽略，不发请求。 （`src/views/member/organization/orgSetting.vue#L522-L525`）
  2. 条件：仅在二次确认通过后 → organizationPrepareChangeover({ shId: this.$getShId(), branchId: row.id })，即 POST /admin/organization/prepareChangeover；接口未解包，返回 { errno }。（`callId`: org__councilSetting__c005__organizationPrepareChangeover） → 结果：res.errno !== 0 直接 return；成功则提示「已进入换届中」。 （`src/views/member/organization/orgSetting.vue#L526-L528`, `src/api/job.js#L218-L220`）
  3. 条件：仅在 res.errno === 0 时 → 调用 loadBranchList() 重新拉取分支机构列表，状态列 getBranchStatusText 优先返回「换届中」。（`callId`: org__councilSetting__c004__organizationBranchList） → 结果：列表刷新后该行「准备换届」消失、「取消换届」出现。 （`src/views/member/organization/orgSetting.vue#L528-L529`, `src/views/member/organization/orgSetting.vue#L499-L507`）

### 取消换届（`flow_branch_cancel_changeover`）
- **触发入口**：`取消换届` / `@click="cancelChangeover(row)"`（`src/views/member/organization/orgSetting.vue#L91-L92`）
- **前置条件**：pageMode === 'branch'（本路由隐藏）；v-if="!isBranchOffline(row) && isBranchChanging(row)"：changeoverStatus === 1
  1. 条件：无条件 → this.$confirm('取消后将退出换届中，候选名单会保留。', '取消换届', { type: 'warning' })。 → 结果：确认后进入下一步；取消时 .catch(() => {}) 静默忽略。 （`src/views/member/organization/orgSetting.vue#L534-L535`）
  2. 条件：仅在二次确认通过后 → organizationCancelChangeover({ shId: this.$getShId(), branchId: row.id })，即 POST /admin/organization/cancelChangeover，未解包返回 { errno }。（`callId`: org__councilSetting__c006__organizationCancelChangeover） → 结果：res.errno !== 0 直接 return；成功提示「已取消换届」。 （`src/views/member/organization/orgSetting.vue#L537-L539`, `src/api/job.js#L223-L225`）
  3. 条件：仅在 res.errno === 0 时 → 调用 loadBranchList() 刷新分支机构列表，状态列回到正常/到期等状态。（`callId`: org__councilSetting__c004__organizationBranchList） → 结果：列表刷新后该行恢复「准备换届」入口。 （`src/views/member/organization/orgSetting.vue#L539-L540`, `src/views/member/organization/orgSetting.vue#L503-L507`）

### 查看任职申请码 / 专委会主页码（`flow_branch_qr_codes`）
- **触发入口**：`•••（任职申请码 / 主页码）` / `@command="cmd => onMoreCommand(cmd, row)"`（`src/views/member/organization/orgSetting.vue#L94-L100`）
- **前置条件**：pageMode === 'branch'（本路由隐藏）；v-if="canOperateBranch(row)" 且 v-if="!isBranchOffline(row)"（机构未注销）；「主页码」菜单项仅 Number(row.branchType) === 2 时出现，其中 2 对应 inline 枚举「专委会」
  1. 条件：仅在 cmd === 'applyCode'（任职申请码） → onMoreCommand 调 showOfferApplyCode(row)：先置 codeVisible = true；若 codeBranchId === row.id && offerApplyCode 已有值则直接 return 复用缓存；否则记录 codeBranchId、清空 offerApplyCode 后请求 GET /admin/sms/getWxCode（shId、path='package-aboutUsers/pages/memberOfferApply/memberOfferApply'、scene=`ob_${row.id}`）。（`callId`: org__councilSetting__c007__getWxCode） → 结果：res.errno === 0 时 offerApplyCode = res.data || ''，弹窗渲染二维码图片；errno !== 0 时静默 return，弹窗停留在「二维码生成中...」。 （`src/views/member/organization/orgSetting.vue#L517-L520`, `src/views/member/organization/orgSetting.vue#L544-L557`, `src/views/member/organization/orgSetting.vue#L204-L210`）
  2. 条件：仅在 cmd === 'homeCode' 且 Number(row.branchType) === 2 → showCommitteeHomeCode(row)：置 homeCodeVisible = true；若 homeCodeBranchId === row.id && committeeHomeCode 已有值则 return；否则记录 homeCodeBranchId、清空后请求 GET /admin/chamber_branch/committeeHomeCode（shId、branchId=row.id）。（`callId`: org__councilSetting__c008__committeeHomeCode） → 结果：成功且 data 非空时渲染「专委会主页码」；errno !== 0 时关闭弹窗并 warning（res.errmsg ||「二维码生成失败，请稍后重试」）；data 为空时只 warning「二维码生成失败，请稍后重试」、弹窗保持「二维码生成中...」；请求层 reject 的 catch 分支关闭弹窗并 warning 同样文案；响应回来时若 homeCodeBranchId !== row.id 直接丢弃，避免串号到另一机构。 （`src/views/member/organization/orgSetting.vue#L517-L520`, `src/views/member/organization/orgSetting.vue#L559-L580`, `src/views/member/organization/orgSetting.vue#L212-L218`）

### 进入分支机构设置（`flow_branch_setting_entry`）
- **触发入口**：`分支机构设置` / `@click="$router.push('/set/branchSet')"`（`src/views/member/organization/orgSetting.vue#L49`）
- **前置条件**：pageMode === 'branch'（本路由隐藏）；v-if="!branchIdMixin"：分会管理员登录时该按钮不渲染
  1. 条件：无条件 → 模板内联 this.$router.push('/set/branchSet')，不经过 methods。 → 结果：进入分支机构设置页。 （`src/views/member/organization/orgSetting.vue#L49`）

### 按分支机构筛选会员大会组织（共用工件的会员大会视图）（`flow_member_branch_filter`）
- **触发入口**：`请选择分支机构` / `@change="loadMemberList"`（`src/views/member/organization/orgSetting.vue#L115-L121`）
- **前置条件**：仅当同一入口组件以 /user/OrgSetting（route.name === 'OrgSetting'，pageMode === 'member'）打开时本区块可见；本路由 /org/councilSetting 下整块被 v-show="showMemberAssembly" 隐藏；选择器 v-if="!branchIdMixin && haveBranch && $independentBranch"，选项为 chamberDisplayName（value 0）与 branchListMixin 各分会
  1. 条件：无条件 → change 触发 loadMemberList()：GET /admin/organization/list（shId、jobType=1、branchId = this.memberBranchId != null ? this.memberBranchId : (this.branchIdMixin != null ? this.branchIdMixin : 0)），接口经 http.resFn 解包。（`callId`: org__councilSetting__c012__organizationList） → 结果：memberOrgList = res || []、memberCount = memberOrgList.length，顶部「组织总数」与表格随之更新。 （`src/views/member/organization/orgSetting.vue#L110-L124`, `src/views/member/organization/orgSetting.vue#L720-L733`, `src/api/job.js#L76-L78`）

### 拖拽调整会员大会组织排序（`flow_member_sort_drag`）
- **触发入口**：`组织排序拖拽手柄（DraggedSvg）` / `拖动会员大会表格行（initDraggableUtil 绑定，apiMethod=updateOrganizationSort，callback=loadMemberList）`（`src/views/member/organization/orgSetting.vue#L125-L130`, `src/views/member/organization/orgSetting.vue#L708-L718`）
- **前置条件**：pageMode === 'member'（会员大会视图表格可见；本路由该表格隐藏，仅完成绑定不可操作）；mounted 的 $nextTick 中 this.$refs.MemberTable 已存在并完成 initDraggableUtil 初始化
  1. 条件：无条件 → 拖拽结束时 initDraggableUtil 内部调用传入的 apiMethod=updateOrganizationSort 提交新顺序，并在成功后调用 callback=this.loadMemberList 重新拉取组织列表。 → 结果：组织排序持久化到后端并刷新 memberOrgList；updateOrganizationSort 不在本页 apiCalls 契约内，无 callId 可归属。 （`src/views/member/organization/orgSetting.vue#L125-L130`, `src/views/member/organization/orgSetting.vue#L708-L718`）

### 添加会员大会组织（`flow_member_org_create`）
- **触发入口**：`添加组织` / `@click="addMemberOrg"`（`src/views/member/organization/orgSetting.vue#L123`）
- **前置条件**：pageMode === 'member'（本路由隐藏）；v-perm="'orgSetting.edit'" 通过
  1. 条件：无条件 → addMemberOrg() 执行 this.$router.push({ path: '/user/OrgModify', query: { jobType: 1, branchId: this.memberBranchId } })。 → 结果：进入组织维护页，jobType=1 表示会员大会组织，branchId 取当前筛选的分支机构。 （`src/views/member/organization/orgSetting.vue#L123`, `src/views/member/organization/orgSetting.vue#L735-L740`）

### 编辑会员大会组织（`flow_member_org_edit`）
- **触发入口**：`编辑` / `@click="editMemberOrg(scope.row)"`（`src/views/member/organization/orgSetting.vue#L135`）
- **前置条件**：pageMode === 'member'（本路由隐藏）；v-perm="'orgSetting.edit'" 通过
  1. 条件：无条件 → editMemberOrg(row) 执行 this.$router.push({ path: '/user/OrgModify', query: { id: row.id, jobType: 1 } })。 → 结果：进入组织维护页并带上组织 id 进入编辑态。 （`src/views/member/organization/orgSetting.vue#L135`, `src/views/member/organization/orgSetting.vue#L742-L747`）

### 删除会员大会组织（`flow_member_org_delete`）
- **触发入口**：`删除（会员大会行）` / `@click="deleteMemberOrg(scope.row)"`（`src/views/member/organization/orgSetting.vue#L136`）
- **前置条件**：pageMode === 'member'（本路由隐藏）；该「删除」按钮没有 v-perm 限制，仅受 pageMode 区块显隐控制
  1. 条件：无条件 → await this.$confirm('您确定要删除该架构吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', { type: 'warning' })。 → 结果：确认后继续；取消则 Promise reject，删除请求不发出（方法内未捕获）。 （`src/views/member/organization/orgSetting.vue#L749-L750`）
  2. 条件：仅在二次确认通过后 → await organizationDelete({ id: row.id, shId: this.$getShId() })，即 POST /admin/organization/{id}/delete。（`callId`: org__councilSetting__c013__organizationDelete） → 结果：删除该会员大会组织。 （`src/views/member/organization/orgSetting.vue#L751`, `src/api/job.js#L85-L87`）
  3. 条件：仅在删除请求成功返回后 → this.$message.success('删除成功') 后调用 this.loadMemberList() 重新拉取 /admin/organization/list（jobType=1）。（`callId`: org__councilSetting__c012__organizationList） → 结果：会员大会组织列表与「组织总数」刷新。 （`src/views/member/organization/orgSetting.vue#L752-L753`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__councilSetting__c001__organizationSessions` | loadCouncilSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/orgSetting.vue#L373-L376` |
| `org__councilSetting__c002__organizationList` | 按届查看 | `GET /admin/organization/list` | `7338d68085f661ee4d5057701d3ee8ece39a8bd916517f125b362bf3a1e09bd1` | - | `src/views/member/organization/orgSetting.vue#L402-L406` |
| `org__councilSetting__c003__organizationDelete` | 删除 | `POST /admin/organization/{*}/delete` | `36ea6a3b6323c38faabea6c20dea6ea229b6ea057c3490369fca3e4c8eaa3aea` | - | `src/views/member/organization/orgSetting.vue#L427` |
| `org__councilSetting__c004__organizationBranchList` | loadBranchList | `GET /admin/organization/branchList` | `a7861f0f06b3f75d1393bb31ffaaa68abdcbf9f3b69de84cc2c0e0393859f4ae` | - | `src/views/member/organization/orgSetting.vue#L474` |
| `org__councilSetting__c005__organizationPrepareChangeover` | 准备换届 | `POST /admin/organization/prepareChangeover` | `95e2b76ad2db47472dfee9d67ac85a66be575da1945e6230923365a9fc180c51` | - | `src/views/member/organization/orgSetting.vue#L526` |
| `org__councilSetting__c006__organizationCancelChangeover` | 取消换届 | `POST /admin/organization/cancelChangeover` | `5b6e709c62509a17829bda17ece06a5d4dc5c01ad11d8a45eb1898ef63b1925e` | - | `src/views/member/organization/orgSetting.vue#L537` |
| `org__councilSetting__c007__getWxCode` | showOfferApplyCode | `GET /admin/sms/getWxCode` | `cf4199b7538c2d3e3e9db44ade012b78f75e4f9805bc81903dc8a9619da243c8` | if (this.codeBranchId === row.id && this.offerApplyCode) return | `src/views/member/organization/orgSetting.vue#L549-L553` |
| `org__councilSetting__c008__committeeHomeCode` | showCommitteeHomeCode | `GET /admin/chamber_branch/committeeHomeCode` | `e3dc4357309ccf3fc172459b7a2a051a146021f9bab7aa611b0eaec713c98487` | if (this.homeCodeBranchId === row.id && this.committeeHomeCode) return | `src/views/member/organization/orgSetting.vue#L564-L567` |
| `org__councilSetting__c009__organizationSessions` | loadDetailSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/orgSetting.vue#L618-L621` |
| `org__councilSetting__c010__organizationSessionMembers` | loadDetailMembers | `GET /admin/organization/sessionMembers` | `d9e99a0859ef418e7d65f1291191f42414f01531dcccb30e4529cac855a27108` | if (!this.detailSessionId) return | `src/views/member/organization/orgSetting.vue#L643-L649` |
| `org__councilSetting__c011__organizationImportSessionMembers` | 开始导入 | `POST /admin/organization/importSessionMembers` | `4fbb7c692e51716417f5245f9f37c52e9799ce6af0955dd15ab5cfb0cf86f690` | if (!this.offerImportData.file) { this.$message.warning('请先上传导入文件') return } ; if (!this.detailSessionId) { this.$message.warning('届期信息已失效，请关闭后重新打开') return } | `src/views/member/organization/orgSetting.vue#L693-L697` |
| `org__councilSetting__c012__organizationList` | 请选择分支机构 | `GET /admin/organization/list` | `7338d68085f661ee4d5057701d3ee8ece39a8bd916517f125b362bf3a1e09bd1` | - | `src/views/member/organization/orgSetting.vue#L722-L726` |
| `org__councilSetting__c013__organizationDelete` | 删除 | `POST /admin/organization/{*}/delete` | `36ea6a3b6323c38faabea6c20dea6ea229b6ea057c3490369fca3e4c8eaa3aea` | - | `src/views/member/organization/orgSetting.vue#L751` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `org__councilSetting__c004__organizationBranchList` | `data.list` | `list` | 是 | - | `src/views/member/organization/orgSetting.vue#L476` |
| `org__councilSetting__c004__organizationBranchList` | `data.total` | `total` | 是 | - | `src/views/member/organization/orgSetting.vue#L477` |
| `org__councilSetting__c010__organizationSessionMembers` | `data.list` | `list` | 是 | - | `src/views/member/organization/orgSetting.vue#L651` |
| `org__councilSetting__c010__organizationSessionMembers` | `data.total` | `total` | 是 | - | `src/views/member/organization/orgSetting.vue#L652` |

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

- **[vuex_write]** `Vuex:pageCommonState[this.$route.fullPath]`：离开本页（beforeDestroy）时 pageStateMixin 把 needSetDataKeyMixin 指定的 activeTab / memberBranchId / branchTypeFilter / branchKeyword / branchPage 以 this.$route.fullPath 为 key 组装后 commit('PAGE_COMMON_STATE', …)，下次进入由 created 回填。（`src/views/member/organization/orgSetting.vue#L254`, `src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`）
- **[shared_component_open]** `comp__components__column__DraggedSvg`：会员大会表格首列渲染 DraggedSvg 拖拽手柄，并由 mounted 的 $nextTick 调 initializeMemberSortable 绑定 initDraggableUtil（listName='memberOrgList'、apiMethod=updateOrganizationSort、callback=loadMemberList）；本路由该表格所在区块 v-show 隐藏但仍渲染并与工具绑定。（`src/views/member/organization/orgSetting.vue#L125-L130`, `src/views/member/organization/orgSetting.vue#L336-L339`, `src/views/member/organization/orgSetting.vue#L708-L718`）
- **[file_export]** `https://static.xiehuiyi.com/xhy_assets/console/excel/历届会员导入模板.xlsx`：「下载模板」经 mixin 的 downloadFileMixin 以 window.open(fileUrl, '_blank') 打开 Excel 模板（非图片且 windowOpen=true）；在 window.xhyIframeSource === 'consoleH5' 时改为复制链接并弹 confirm「请打开浏览器下载」。（`src/views/member/organization/orgSetting.vue#L242-L245`, `src/views/member/organization/orgSetting.vue#L669-L674`, `src/common/mixin.js#L365-L380`）
- **[api_mutation]** `src/api/sortOrder.js#updateOrganizationSort`：拖拽排序提交接口，由 @/utils/sortOrder 的 initDraggableUtil 在拖拽结束时调用（不是本页 apiCalls 解析出的直接调用点，故无 callId）；成功后回调 loadMemberList 刷新 memberOrgList。（`src/views/member/organization/orgSetting.vue#L226-L228`, `src/views/member/organization/orgSetting.vue#L708-L718`）
- **[route_navigation]** `/user/OrgModify`：添加机构 / 设置 / 添加组织 / 编辑均通过 this.$router.push 跳到组织维护页（jobType=2 为理事会、jobType=1 为会员大会组织）后离开本页。（`src/views/member/organization/orgSetting.vue#L417-L423`, `src/views/member/organization/orgSetting.vue#L735-L747`）

- **边界/异常**：在「按届查看」下拉切换届期（councilSessionId 变化） → loadCouncilList 的请求参数固定为 { shId, branchId: 0, jobType: 2 }，不带届期；切换届别只改变顶部届期时间展示与 isCurrentCouncilSession 的跳转分支，理事会机构列表内容不变。（`src/views/member/organization/orgSetting.vue#L400-L407`, `src/views/member/organization/orgSetting.vue#L314-L316`, `src/views/member/organization/orgSetting.vue#L321-L323`）
- **边界/异常**：organizationSessions 返回的届期列表缺少 current === true 标记 → isCurrentCouncilSession 为 false，理事会「详情」不再跳 /org/memberOfferList，而是打开任职成员弹窗走 loadDetailSessions / loadDetailMembers。（`src/views/member/organization/orgSetting.vue#L321-L323`, `src/views/member/organization/orgSetting.vue#L600-L613`）
- **边界/异常**：$route.query.sessionId 与届期列表匹配 / 不匹配 → 匹配则选中该届（councilSessionId = queryMatch.id）；不匹配且列表非空且尚未选择时回退到 current === true 的届；仍无 current 时保持 null，顶部不显示届期时间。（`src/views/member/organization/orgSetting.vue#L383-L392`）
- **边界/异常**：organizationSessions 抛错或返回 res.errno !== 0；organizationList 抛错 → organizationSessions 抛错时 loadCouncilSessions 的 catch 把 councilOrgList 置空，且不会调用 loadCouncilList；organizationSessions 返回 res.errno !== 0 时静默跳过（不请求列表也不清空）。organizationList 走 http.resFn：业务失败时 resFn 先 ELEMENT.Message warning 再 reject，catch 只把 councilOrgList 置空；请求层失败由 axios 响应拦截器提示后同样 reject（organizationSessions 请求层失败也有同样的全局提示）。因此两条链路都只有全局/resFn 提示，页面代码不追加本地提示。（`src/views/member/organization/orgSetting.vue#L377-L378`, `src/views/member/organization/orgSetting.vue#L395-L397`, `src/views/member/organization/orgSetting.vue#L408-L410`）
- **边界/异常**：详情弹窗的届期接口返回 res.errno === 0 但 detailSessions 为空（或接口抛错） → res.errno === 0 且 detailSessions 为空时 detailMembers = []、detailMemberTotal = 0，弹窗只显示空表格不下发成员请求；请求抛错时 catch 只清空 detailSessions / detailMembers（detailMemberTotal 不重置）；返回 res.errno !== 0 时两个分支都不走，弹窗保留原有数据。（`src/views/member/organization/orgSetting.vue#L629-L637`）
- **边界/异常**：导入弹窗内未选文件点「开始导入」，或弹窗打开后 detailSessionId 已失效 → 分别 warning「请先上传导入文件」「届期信息已失效，请关闭后重新打开」并中止请求；接口异常走空 catch（注释：resFn 已处理错误提示）。（`src/views/member/organization/orgSetting.vue#L683-L691`, `src/views/member/organization/orgSetting.vue#L703-L705`）
- **边界/异常**：重复对同一机构打开「任职申请码」，或 getWxCode 返回 errno !== 0 → codeBranchId === row.id && offerApplyCode 命中缓存时直接复用不再请求；换机构先清空再请求；业务 errno !== 0 时静默 return，弹窗保持「二维码生成中...」，页面不追加提示；请求层失败时该 .then 无 catch（axios 拦截器已先提示），同样留下未捕获 rejection。（`src/views/member/organization/orgSetting.vue#L544-L557`）
- **边界/异常**：专委会主页码请求返回时用户已切到另一机构（homeCodeBranchId !== row.id） → 响应被直接丢弃（成功与 catch 两条路径都校验 homeCodeBranchId），避免把上一机构的二维码展示到当前机构；errno !== 0 时关闭弹窗并 warning，data 为空时只 warning「二维码生成失败，请稍后重试」、弹窗保持「二维码生成中...」不关闭；请求层 reject 的 catch 分支关闭弹窗并 warning。（`src/views/member/organization/orgSetting.vue#L567-L579`）
- **边界/异常**：本路由未开启 keep-alive（Home.vue 中 <keep-alive> 已被注释，router-view 以 $route.name + identityViewKey + viewRefreshKey 为 key），组件另实现了 activated 钩子与对 $route.name 的 watch → 首次进入由 mounted → onTabClick 分派数据加载；当前 Home.vue 布局下 router-view 的 key 随 $route.name 变化，在 /org/councilSetting、/org/branchList、/user/OrgSetting 之间切换时组件被销毁重建、由新实例的 mounted 重新加载对应列表，因此 activated（L342-L351）不会触发，对 '$route.name' 的 watch（L326-L331）在这三条路由间切换时也不会触发（同一 name 下 $route.name 不变），两者都属于当前布局下的死代码。（`src/views/member/organization/orgSetting.vue#L326-L351`, `src/router/index.js#L921-L928`, `src/views/Home.vue#L178-L186`）
- **边界/异常**：分会管理员登录（branchIdMixin 非空） → canOperateBranch 只对本分行行返回 true，其它机构行不渲染任何操作按钮；「分支机构设置」因 v-if="!branchIdMixin" 隐藏，会员大会的分支机构选择器也隐藏，避免越权操作。（`src/views/member/organization/orgSetting.vue#L49`, `src/views/member/organization/orgSetting.vue#L115-L121`, `src/views/member/organization/orgSetting.vue#L493-L497`, `src/common/mixin.js#L25`）
- **边界/异常**：删除 / 准备换届 / 取消换届的 $confirm 被取消 → prepareChangeover 与 cancelChangeover 用 .catch(() => {}) 静默忽略、不发请求；deleteCouncilOrg 与 deleteMemberOrg 未捕获 $confirm 的 reject（方法无 try/catch），会留下未处理的 Promise rejection，同样不会发出删除请求。（`src/views/member/organization/orgSetting.vue#L425-L430`, `src/views/member/organization/orgSetting.vue#L522-L542`, `src/views/member/organization/orgSetting.vue#L749-L751`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：DraggedSvg 组件与 @/utils/sortOrder 的 initDraggableUtil 内部拖拽交互未展开（拖拽落点校验、失败提示、请求参数拼装等），其调用的 updateOrganizationSort 未进入本页 apiCalls 契约（无 callId），请求体与失败分支无法从本页切片确定。（`src/views/member/organization/orgSetting.vue#L125-L130`, `src/views/member/organization/orgSetting.vue#L226-L228`, `src/views/member/organization/orgSetting.vue#L708-L718`）
- **[runtime_dependent]**（`refId=None`）：pageMode 由运行时 this.$route.name 决定，同一入口组件还承载 /org/branchList（orgBranchList）与 /user/OrgSetting（OrgSetting）两个路由的视图；本页叙述中分支机构、会员大会相关入口只在对应路由下可见，实际调用次数与顺序取决于访问的路由。（`src/views/member/organization/orgSetting.vue#L305-L313`, `src/router/index.js#L921-L928`, `src/router/index.js#L938-L944`, `src/router/index.js#L1124-L1132`）
- **[other]**（`refId=None`）：/admin/organization/list 在本页以 jobType=2（理事会机构）调用、在会员大会视图以 jobType=1 调用，契约据此拆成 c002 / c012 两个 callId；请求体不含届期与分页参数，服务端按 jobType 区分数据范围的细节需以后端契约为准。（`src/views/member/organization/orgSetting.vue#L400-L407`, `src/views/member/organization/orgSetting.vue#L720-L726`）
