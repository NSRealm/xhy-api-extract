# `/set/adminList` — 设置管理 > 管理账号

- **`pageId`**：`set__adminList` · **菜单域**：`set` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/set/adminList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3794-L3802`

## 一、页面概览

「管理账号」页（/set/adminList）位于「设置管理 -> 管理账号」，用于查询协会全部管理账号，并为每个账号配置管理身份（分会所属 + 管理角色）、区域范围、入会申请/会员缴费/对公转账/报名审核四类通知开关、管理端小程序准入，超管/技术支持（adminInfo.isAdmin ≥ 3）还可设置导出任务并发数，并支持取消管理员与跳转「管理角色」页。左侧菜单显隐由后端 res.path 是否下发 /set/adminList 决定，但本路由未设 meta.adminPerm，登录后即可通过 URL 直达，两者互不影响。首屏在 created 中按源码顺序同步发起管理角色列表、账号列表、分支机构列表（仅 settle 场景）与区域列表，最后回填全局「各管理员仅看自己会员」开关；写操作统一走 /admin/chamber_admin/updateAdmin，全局开关走 /admin/chamberConfig/updateGlobalConfig。页面常驻挂载共享组件 roleMenuConfig，但其原始「菜单配置」入口已被注释，调用方 routSet 成为不可达死代码。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「设置管理 -> 管理账号」进入 /set/adminList；父级路由 /set（name=set，meta.title「设置管理」，component=Home）承载左侧框架。页面通过 $route.query.settle 切换 settle 场景（非空时 getList 追加 settle=1、branchList 改由 /admin/chamber_branch/settleList 拉取）；但仓库内唯一会携带 settle 的入口是 src/views/settled/settledMember/settledMemberList.vue 第 32–34 行已注释掉的「管理账号」按钮（morePage('/set/adminList', { settle: 1 })，在 settledMemberList.vue 第 301–303 行实现为 $router.push），当前没有活动入口会自动带上 settle，只能手动构造 ?settle=1 的 URL 进入。
- **URL 参数**：settle：读取自 this.$route.query（src/views/set/adminList.vue#L329-L330）；非空时 getList 追加 settle=1 请求参数，并把分支机构数据源从本地 mixin 改为 /admin/chamber_branch/settleList

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/set/adminList`） · 静态隐藏：`False`
- 路由静态声明于 asyncRouterMap，未设 hidden、未设 meta.adminPerm（src/router/index.js#L3794-L3802）
- 左侧菜单显隐由 permission.js 第 42-44 行在 ChamberDetail 返回后重算：child.meta.adminPerm 为空时按 !checkPathExistence(role, '/set', '/set/adminList') 赋值 child.meta.hidden —— 后端返回的菜单数据含 /set/adminList 时左侧显示该菜单，未返回时隐藏（仅影响左侧导航展示，不影响路由注册）
- 父级 /set 的 meta.hidden 由子菜单是否全部可见汇总得出（permission.js 第 45-49 行），因此 /set 分组显隐随之联动

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行的 whiteList（['/printf','/certAutoForNode','/member-view-iframe','/audit-user-iframe','/subFormList']）内；缺少 shId / adminId / authorization 任一凭证时 beforeEach 会重定向到 /login（permission.js#L158-L168）
- 登录后 loadChamberRoutes 通过 router.addRoutes 全量注册异步路由；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截地址栏直达，本路由无 adminPerm 级别限制，因此登录用户可直接输入 /set/adminList 访问，后端未下发该菜单路径也不影响直达
- standard 版 proRouter 物理裁剪依赖 productNot 黑名单（当前为空数组）且只作用于会员诚信路由，不裁剪本路由（permission.js#L11-L28）

### 2.3 页内控件门控（`uiElementGuards`）
- 「各管理员仅看自己会员」勾选块外层绑定 v-permission="2"：permission 指令按 getCurrentAdminLevel() >= 2 判定，级别不足时直接移除该 DOM 节点（src/views/set/adminList.vue#L25-L29，src/common/vueUtils.js#L61-L84）
- 「角色权限配置」与「添加管理员」按钮：v-if="adminInfo.isAdmin >= 2"（L33、L34-L35）
- 「管理角色」表格列：v-if="adminInfo.isAdmin*1 > 1"；列内优先渲染 identityRoleNames(scope.row.identityList)（scope.row.identityList && scope.row.identityList.length），否则回退 roleNames(scope.row.adminRoleIds)（v-else-if="scope.row.adminRoleIds"）（L49-L58）
- 「操作」列：v-if="adminInfo.isAdmin*1 > 1 && !settle"；列内「编辑」按钮：v-if="canEditAdmin(scope.row)"，即 Number(adminInfo.isAdmin) > Number(row.isAdmin) || Number(adminInfo.adminShId) === 0 || isSeniorSelf(row)（L59-L65、L691-L699）
- 编辑弹窗「选择用户」：adminSetObj.isAdmin 为真（编辑模式）时渲染 :disabled="true" 的 el-select 显示 userLabel，否则渲染 filterable/remote 且 :remote-method="remoteMethod" 的用户搜索选择器（L71-L96）
- 「管理身份」表单项：v-if="adminInfo.isAdmin >=1"；每行「请选择所属」与「管理角色」多选： :disabled="adminSetObj.selfEdit && identity.locked"；「删除」:disabled="adminSetObj.identityList.length <= 1 || (adminSetObj.selfEdit && identity.locked)"；「添加身份」:disabled="adminSetObj.identityList.length >= branchList.length"；角色选项 v-if="canUseAdminRole(identity, item)"（L98-L142、L625-L633）
- 「进入管理端小程序」提示文案：v-if="isPureBranchAdmin"（identityList 非空且每一项 normalizeBranchId(branchId) > 0）（L226、L379-L385）
- 「导出任务数」表单项：v-if="adminInfo.isAdmin >= 3"；同时 confirmSet 只在 adminInfo.isAdmin >= 3 时才把 exportTaskLimit 放入请求体（L230-L236、L517-L520）
- 弹窗底部：v-if="adminSetObj.isAdmin && !adminSetObj.selfEdit" 渲染「取消管理员」，v-else 渲染「取 消」（L244-L245）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：8 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 9 个前端调用点命中 8 条 xhy-api 后端路由契约（chamberConfig 2 条，chamber_admin 2 条，chamber_branch / adminRole / user / region 各 1 条；updateAdmin 由 confirmSet 与 delAdmin 两处各调一次），均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在参数未显式携带时补 shId、在本机存在分会信息（haveBranch 且 branchId 非空）时补 branchId，并附加 sign + signTimeStamp（MD5）请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首行调用 this.getListAdminRoles()，同步发起 listAdminRoles({shId: this.$getShId(), adminLevel: 3})；errno 为真时 this.$message.warning(res.errmsg)，否则把 res.data 写入 adminRolesList。（覆盖 `callId`: set__adminList__c007__listAdminRoles）；结果：管理角色下拉数据与 idToRoleName 角色名映射就绪，供弹窗「管理角色」多选与列表「管理角色」列回显。 （证据：`src/views/set/adminList.vue#L327-L328`, `src/views/set/adminList.vue#L751-L762`）
2. **[created]** 条件：无条件（settle 非空时额外附带 settle=1 参数） → 解构 this.$route.query 取 settle 存入 this.settle，随后调用 this.getList()：以 {shId} 为参数（this.settle 为真时追加 settle: 1）请求 /admin/chamber_admin/adminList，errno === 0 时把 res.data 逐行补 index=(page-1)*limit+index+1 后赋给 list，否则 warning。（覆盖 `callId`: set__adminList__c004__getUserAdminList）；结果：顶部「总数：{{ list.length }}」与管理员表格数据就绪。 （证据：`src/views/set/adminList.vue#L329-L332`, `src/views/set/adminList.vue#L430-L451`）
3. **[created]** 条件：仅在 settle 为真时调用 getBranchList() 并请求接口；settle 为空时该分支不发请求，直接用 chamberDisplayName 与 branchListMixin 拼装 branchList → settle 为真走「管理账号」分支：await settleListList({shId, page: 1, size: 10000})，errno 为真时 warning 并 return，否则 branchList = res.data.list；settle 为空时 branchList 初始化为 [{branchId:0, branchName: chamberDisplayName}] 再 push(...branchListMixin)。（覆盖 `callId`: set__adminList__c002__settleListList）；结果：branchList 就绪，供顶部「全部所属」筛选下拉、弹窗内「请选择所属」下拉以及「添加身份」上限 branchList.length 使用。 （证据：`src/views/set/adminList.vue#L334-L343`, `src/views/set/adminList.vue#L417-L422`）
4. **[created]** 条件：仅在 this.$store.state.regionList 为空（或长度为 0）时请求 /admin/region/regionList；Vuex 已有缓存时只做 JSON 深拷贝、不发请求 → getRegionList()：命中 Vuex 缓存则 this.regionList = JSON.parse(JSON.stringify(store.state.regionList))；否则 await regionList({})，errno === 0 时 this.$store.commit('regionList', res.data || []) 并同步 this.regionList。（覆盖 `callId`: set__adminList__c009__regionList）；结果：区域级联数据就绪，供弹窗「选择区域」级联选择器与 adminSet 回显 getRegionCodeArrByCode(row.adminRegion) 使用；首次请求结果同时写入 Vuex 缓存。 （证据：`src/views/set/adminList.vue#L345`, `src/views/set/adminList.vue#L808-L818`, `src/views/set/adminList.vue#L482-L487`）
5. **[created]** 条件：无条件 → globalConfig({shId: this.$getShId()})，then 内先判 res.errno !== 0 则 this.$message.warning 并 return，否则取 res.data（缺省 {}）把 justLookFollow 回填到勾选框（res.justLookFollow || false）。（覆盖 `callId`: set__adminList__c001__globalConfig）；结果：「各管理员仅看自己会员」勾选状态与协会全局配置一致。created 内的 getListAdminRoles / getList / getBranchList / getRegionList / globalConfig 按源码顺序同步发起、无 await 阻塞、异步并发完成（仅 getBranchList、getRegionList 函数体内各自 await 自己的请求）。 （证据：`src/views/set/adminList.vue#L347-L353`, `src/views/set/adminList.vue#L423-L428`）

## 四、用户核心交互流

### 开启/关闭「各管理员仅看自己会员」全局开关（`flow_set_just_look`）
- **触发入口**：`各管理员仅看自己会员` / `@change="setJustLook"`（`src/views/set/adminList.vue#L25-L29`）
- **前置条件**：外层 div 命中 v-permission="2"：当前管理员级别 getCurrentAdminLevel() >= 2 才渲染该勾选框，否则 DOM 被指令移除
  1. 条件：无条件 → 勾选状态变化即触发 setJustLook()，组装 params = {justLookFollow: this.justLookFollow, shId: this.$getShId()} 调用 updateGlobalConfig。（`callId`: set__adminList__c003__updateGlobalConfig） → 结果：按 res.errno === 0 选择 this.$message.success / this.$message.warning(res.errmsg) 提示；勾选框状态不回滚（本地状态以用户点击为准）。 （`src/views/set/adminList.vue#L26-L28`, `src/views/set/adminList.vue#L423-L428`）

### 跳转「管理角色」页配置角色权限（`flow_manage_role`）
- **触发入口**：`角色权限配置` / `@click="manageRole"`（`src/views/set/adminList.vue#L33`, `src/views/set/adminList.vue#L747-L750`）
- **前置条件**：按钮 v-if="adminInfo.isAdmin >= 2"（高级管理员或更高）
  1. 条件：无条件 → manageRole() 执行 this.$router.push('/set/manageRole')，无 query 参数、无前置接口。 → 结果：路由跳转到「设置管理 -> 管理角色」页 set__manageRole，本页不保存任何状态。 （`src/views/set/adminList.vue#L747-L750`, `src/router/index.js#L3803-L3811`）

### 添加管理员账号（`flow_add_admin`）
- **触发入口**：`添加管理员` / `@click="addAdmin"`（`src/views/set/adminList.vue#L34-L35`, `src/views/set/adminList.vue#L763-L785`）
- **前置条件**：按钮 v-if="adminInfo.isAdmin >= 2"
  1. 条件：仅在 this.settle && !this.branchList.length 成立时 → addAdmin 先 await this.getBranchList() 补拉分支机构列表（复用 settleListList，与首屏第 3 步同一方法）。 → 结果：弹窗「请选择所属」下拉与「添加身份」上限所需的分会清单到位（首屏已加载过则不重复请求）。 （`src/views/set/adminList.vue#L764-L767`, `src/views/set/adminList.vue#L417-L422`）
  2. 条件：无条件 → 整体重置 adminSetObj（adminBranch=defaultAdminBranch(getDefaultBranchIds())、identityList=getDefaultIdentityList()、receiveSms1~4=0、canMinaConsole=1、exportTaskLimit=1、regionCodeArr=[0]、selfEdit=false），清空 userId，置 adminSetVis=true 打开弹窗。 → 结果：弹窗以新增模式打开，标题 ${adminSetObj.isAdmin ? '编辑' : '添加'}管理员 显示「添加管理员」，底部主按钮文案为「添加管理员」。 （`src/views/set/adminList.vue#L68-L69`, `src/views/set/adminList.vue#L240-L243`, `src/views/set/adminList.vue#L764-L785`, `src/views/set/adminList.vue#L547-L566`）

### 远程搜索并选择待设置为管理员的用户（`flow_select_user`）
- **触发入口**：`搜索姓名,手机号,单位` / `:remote-method="remoteMethod"`（`src/views/set/adminList.vue#L79-L96`, `src/views/set/adminList.vue#L786-L788`）
- **前置条件**：adminSetObj.isAdmin 为假（新增模式）时才渲染该 remote el-select；编辑模式渲染的是 :disabled="true" 的用户标签选择器
  1. 条件：无条件（每次输入关键词由 el-select remote 调用一次） → remoteMethod(query) → requestVip(searchText)，以 {shId, type: 0, withJobName: false, limit: 20, searchText} 请求 /admin/user/findMemberUsers；errno === 0 时逐行补 value=id、label=`username (companyName) mobile` 赋给 options，否则 warning。（`callId`: set__adminList__c008__findMemberUsers） → 结果：下拉展示最多 20 条会员候选，选中后 userId 即为本次要设置管理员的账号。 （`src/views/set/adminList.vue#L786-L788`, `src/views/set/adminList.vue#L790-L807`）

### 编辑现有管理员账号（`flow_edit_admin`）
- **触发入口**：`编辑` / `@click="adminSet(scope.row)"`（`src/views/set/adminList.vue#L59-L65`）
- **前置条件**：「操作」列渲染条件 v-if="adminInfo.isAdmin*1 > 1 && !settle" 成立；按钮 v-if="canEditAdmin(scope.row)" 成立：Number(adminInfo.isAdmin) > Number(row.isAdmin) || Number(adminInfo.adminShId) === 0 || isSeniorSelf(row)
  1. 条件：无条件 → adminSet(row) 回填 adminSetObj：isAdmin=row.isAdmin；selfEdit=isSeniorSelf(row)；identityList=normalizeIdentityList(row) 再对 selfEdit 且 originalBranchId 归一化为 0 的身份打 locked:true；branchIds/adminBranch/adminRoleIds 由身份列表派生；receiveSms 按位拆成 receiveSms1~4（(receiveSms >> 0/1/2/3) & 1）；canMinaConsole、exportTaskLimit、userLabel、userId、regionCodeArr（row.adminRegion 用 getRegionCodeArrByCode 换算，否则 []），最后 adminSetVis=true。 → 结果：弹窗以编辑模式打开并回显该账号的全部配置，底部按钮变为「确认修改」，且 selfEdit 为假时才出现「取消管理员」。 （`src/views/set/adminList.vue#L458-L490`, `src/views/set/adminList.vue#L244-L245`, `src/views/set/adminList.vue#L575-L589`, `src/views/set/adminList.vue#L691-L693`）

### 维护管理员的多个管理身份（所属分会 + 管理角色）（`flow_identity_edit`）
- **触发入口**：`添加身份 / 删除 / 请选择所属` / `@click="addIdentity" / @click="removeIdentity(index)" / @change="handleIdentityBranchChange(identity)"`（`src/views/set/adminList.vue#L98-L142`）
- **前置条件**：「管理身份」表单项 v-if="adminInfo.isAdmin >=1"；「删除」:disabled="adminSetObj.identityList.length <= 1 || (adminSetObj.selfEdit && identity.locked)"；「添加身份」:disabled="adminSetObj.identityList.length >= branchList.length"
  1. 条件：仅在 branchList 中存在未被 identityList 占用的分会时（否则按钮已 disabled 且方法内 return） → addIdentity() 从 branchList 取第一个 !usedIds.includes(normalizeBranchId(item.branchId)) 的分会，追加一行 {branchId, adminRoleIds: [], originalBranchId: null, originalAdminRoleIds: [], locked: false}。 → 结果：身份列表新增一行空的「请选择所属 / 请选择管理角色」。 （`src/views/set/adminList.vue#L599-L612`, `src/views/set/adminList.vue#L136-L140`）
  2. 条件：仅在 identityList.length > 1 且（非 selfEdit 或该身份未 locked）时可点 → removeIdentity(index) 执行 this.adminSetObj.identityList.splice(index, 1)。 → 结果：该身份行被移除，删除按钮在只剩一行时自动 disabled。 （`src/views/set/adminList.vue#L614-L616`, `src/views/set/adminList.vue#L131-L134`）
  3. 条件：仅在所属改变且该行未 disabled 时 → handleIdentityBranchChange(identity) 过滤 identity.adminRoleIds：保留 !role || canUseAdminRole(identity, role) 的角色，剔除切换到分会后不再有权的角色；canUseAdminRole 在 normalizeBranchId(branchId) > 0 && role.roleLevel >= 2 时只允许「原身份原角色」（isOriginalIdentityRole），否则按 Number(adminInfo.isAdmin) > Number(role.roleLevel) || Number(adminInfo.adminShId) === 0。 → 结果：分会身份不会残留高级管理员角色，角色多选项同时按 canUseAdminRole 过滤（v-if="canUseAdminRole(identity, item)"）。 （`src/views/set/adminList.vue#L618-L623`, `src/views/set/adminList.vue#L625-L633`, `src/views/set/adminList.vue#L122-L129`）

### 确认修改 / 添加管理员并保存（`flow_confirm_set`）
- **触发入口**：`{{ adminSetObj.isAdmin ? '确认修改' : '添加管理员' }}` / `@click="confirmSet()"`（`src/views/set/adminList.vue#L240-L243`）
- **前置条件**：编辑/添加弹窗已打开（adminSetVis=true）；userId 非空；getValidIdentityList 的全部校验通过；$confirm 二次确认点「确定」
  1. 条件：无条件 → confirmSet 先判 !this.userId → this.$message.warning("请选择管理员！") 并 return；再调 getValidIdentityList() 逐项校验：身份为空→「管理员至少包含一个管理身份」；this.settle && branchId===0→「请选择所属」；branchId 重复→「分支机构身份不能重复」；无角色→「每个身份至少包含一个管理角色」；分会身份含新增高级角色（hasNewSeniorRole）→「分支机构不能选择高级管理员角色」；任一失败返回 null 并中断提交。 → 结果：校验通过则得到仅含 {branchId, adminRoleIds} 的 identityList 用于提交；否则弹出对应 warning 且不发请求。 （`src/views/set/adminList.vue#L493-L499`, `src/views/set/adminList.vue#L650-L681`）
  2. 条件：无条件（校验通过后必定弹出） → await this.$confirm(`您确定${this.adminSetObj.isAdmin ? '要修改吗?' : '要设置管理员吗？'}`, '提示', {type: 'warning'}) 做二次确认；点「取消」时 reject 未被 try/catch 捕获，提交流程在该处中断。 → 结果：确认后继续组装请求，取消则本次提交作废（控制台留下未处理的 Promise rejection）。 （`src/views/set/adminList.vue#L500`）
  3. 条件：仅在二次确认通过后 → 组装 params：shId、userId、receiveSms = receiveSms1 + receiveSms2*2 + receiveSms3*4 + receiveSms4*8、canMinaConsole、adminBranch = defaultAdminBranch(branchIds)、branchIds、isAdmin = this.adminSetObj.isAdmin || 1、adminRoleIds = mergeIdentityRoleIds(identityList)、identityList、adminRegion = regionCodeArr 末位（空则为 0）；若 adminInfo.isAdmin >= 3 再附 exportTaskLimit。await updateAdmin(params)。（`callId`: set__adminList__c005__updateAdmin, set__adminList__c004__getUserAdminList） → 结果：errno === 0 时 $message.success(res.errmsg)，随后 this.getList() 重新拉取账号列表并 adminSetVis=false 关闭弹窗；errno 非 0 时只 warning，弹窗保持打开。 （`src/views/set/adminList.vue#L502-L528`）

### 取消管理员身份（`flow_del_admin`）
- **触发入口**：`取消管理员` / `@click="delAdmin"`（`src/views/set/adminList.vue#L244`, `src/views/set/adminList.vue#L530-L545`）
- **前置条件**：弹窗底部 v-if="adminSetObj.isAdmin && !adminSetObj.selfEdit" 成立（编辑模式下、且不是高级管理员编辑自己）
  1. 条件：无条件 → await this.$confirm('您确定要取消管理员吗？', '提示', {type: 'warning'}) 二次确认；取消时 reject 未被捕获，流程中断。 → 结果：确认后进入删除请求，取消则不作任何变更。 （`src/views/set/adminList.vue#L531`）
  2. 条件：仅在二次确认通过后 → 以 {shId, isAdmin: 0, userId} 调 updateAdmin（与保存同一接口，靠 isAdmin:0 表达取消管理员）。（`callId`: set__adminList__c006__updateAdmin, set__adminList__c004__getUserAdminList） → 结果：errno === 0 → success 提示 + this.getList() 刷新列表 + adminSetVis=false；否则仅 warning，弹窗不关闭。 （`src/views/set/adminList.vue#L533-L544`）

### 按所属分会与关键词本地筛选管理员列表（`flow_filter_admins`）
- **触发入口**：`全部所属 / 搜索姓名、手机号` / `v-model="branchFilter" / v-model="searchKeyword"（驱动 computed filteredAdminList）`（`src/views/set/adminList.vue#L6-L24`, `src/views/set/adminList.vue#L358-L371`）
  1. 条件：无条件 → 两个 v-model 只改本地状态，computed filteredAdminList 在 list 上过滤：关键词按 [item.username, item.mobile] 任一 String 包含匹配；所属按 rowBranchIds(item).includes(normalizeBranchId(branchFilter)) 命中任一身份即保留；两者都为空时直接返回 list。 → 结果：表格数据实时过滤，全程不发任何接口请求（列表一次性全量返回，无分页参数）。 （`src/views/set/adminList.vue#L358-L371`, `src/views/set/adminList.vue#L9-L18`, `src/views/set/adminList.vue#L19-L24`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `set__adminList__c001__globalConfig` | 初始化 | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/set/adminList.vue#L347-L349` |
| `set__adminList__c002__settleListList` | getBranchList | `GET /admin/chamber_branch/settleList` | `2fe77e2b7a99344c6649e72aa0bcef4b8010d07f9f23ae18aa348b96ebd45499` | - | `src/views/set/adminList.vue#L418` |
| `set__adminList__c003__updateGlobalConfig` | 各管理员仅看自己会员 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/set/adminList.vue#L425` |
| `set__adminList__c004__getUserAdminList` | 初始化/加载 | `GET /admin/chamber_admin/adminList` | `d09b491399c73a760aa2880867b48e8d03d41c85fff3c914d6cab92c46d61963` | - | `src/views/set/adminList.vue#L438` |
| `set__adminList__c005__updateAdmin` | {{ adminSetObj.isAdmin ? '确认修改' : '添加管理员' }} | `POST /admin/chamber_admin/updateAdmin` | `1a44391442837291997ada6e763fa35d2ede3c9ee0218dd1871aaae78b4944b5` | - | `src/views/set/adminList.vue#L522` |
| `set__adminList__c006__updateAdmin` | 取消管理员 | `POST /admin/chamber_admin/updateAdmin` | `1a44391442837291997ada6e763fa35d2ede3c9ee0218dd1871aaae78b4944b5` | - | `src/views/set/adminList.vue#L539` |
| `set__adminList__c007__listAdminRoles` | getListAdminRoles | `GET /admin/adminRole/listAdminRoles` | `b4e7c577b3ec827b437369386fa69299d6825f83d7df88861a41c5b1ca489f61` | - | `src/views/set/adminList.vue#L752-L755` |
| `set__adminList__c008__findMemberUsers` | requestVip | `GET /admin/user/findMemberUsers` | `bbaba618a714c9db3ecc49957b58dd609a3d9b58f8efd5611dc13115b96fe2af` | - | `src/views/set/adminList.vue#L791-L797` |
| `set__adminList__c009__regionList` | getRegionList | `GET /admin/region/regionList` | `c5a9e598ea4806caf3c3079800e3f3aa12b79326d4ef7f052db3dd00c3519d39` | else of if (this.$store.state.regionList && this.$store.state.regionList.length) | `src/views/set/adminList.vue#L812` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `set__adminList__c001__globalConfig` | `data.justLookFollow` | `justLookFollow` | 是 | - | `src/views/set/adminList.vue#L352` |
| `set__adminList__c002__settleListList` | `data.list` | `list` | 是 | - | `src/views/set/adminList.vue#L421` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__roleMenuConfig__roleMenuConfig`（`src/components/roleMenuConfig/roleMenuConfig.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `set__manageRole`（参数：无，`src/views/set/adminList.vue#L749`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/chamberConfig/updateGlobalConfig`：勾选/取消「各管理员仅看自己会员」即通过 setJustLook 立即持久化 justLookFollow，属全协会级配置写入，无二次确认。（`src/views/set/adminList.vue#L26-L28`, `src/views/set/adminList.vue#L423-L428`）
- **[api_mutation]** `/admin/chamber_admin/updateAdmin`：confirmSet（新增/修改，isAdmin = adminSetObj.isAdmin || 1）与 delAdmin（isAdmin: 0）共用同一写接口，成功后均回调 getList 刷新列表并关闭弹窗。（`src/views/set/adminList.vue#L505-L527`, `src/views/set/adminList.vue#L533-L544`）
- **[route_navigation]** `set__manageRole（/set/manageRole）`：「角色权限配置」按钮 → manageRole → this.$router.push('/set/manageRole')，无 query 透传。（`src/views/set/adminList.vue#L33`, `src/views/set/adminList.vue#L747-L750`）
- **[shared_component_open]** `comp__components__roleMenuConfig__roleMenuConfig`：页面末尾常驻挂载 <roleMenuConfig ref="roleMenu" :userId="curUserId">；其 show(settle) 仅由 routSet 调用，而 routSet 的模板入口（原「菜单配置」按钮，L31）已被注释，因此组件虽渲染但运行时不会弹出，内部 4 个接口也不会被本页触发。（`src/views/set/adminList.vue#L249`, `src/views/set/adminList.vue#L31`, `src/views/set/adminList.vue#L453-L456`）
- **[vuex_write]** `Vuex:regionList`：getRegionList 在 Vuex 无缓存且 /admin/region/regionList 返回 errno === 0 时 commit('regionList', res.data || [])，供其他页面复用区域树。（`src/views/set/adminList.vue#L808-L818`）

- **边界/异常**：routSet（菜单配置）方法：模板第 31 行的「菜单配置」按钮 `<el-button v-if="settle" @click="routSet()">` 整行已被注释，页面没有任何入口调用 routSet → 该方法在脚本中保留但未绑定任何模板事件、不可达（死代码）；this.curUserId 永不赋值，共享组件 roleMenuConfig 的 show() 不会被调用，菜单配置抽屉在运行时无入口。（`src/views/set/adminList.vue#L31`, `src/views/set/adminList.vue#L249`, `src/views/set/adminList.vue#L453-L456`）
- **边界/异常**：update(row) 方法与 departVis 状态：模板中不存在依赖 departVis 的离职/部门编辑弹窗，departVis 只在 data 初始化与 update 内被赋值 → update(row) 未绑定任何模板事件、不可达（死代码），弹窗永远不会出现。（`src/views/set/adminList.vue#L282`, `src/views/set/adminList.vue#L732-L745`）
- **边界/异常**：handleCurrentChange(val) 分页回调：模板中表格没有 el-pagination（也未绑定 current-change） → handleCurrentChange 未绑定、不可达（无入口）；getList 中 page/limit 参数被注释，账号列表一次性全量返回，page 只用于计算行号 index。（`src/views/set/adminList.vue#L39-L66`, `src/views/set/adminList.vue#L430-L451`, `src/views/set/adminList.vue#L727-L730`）
- **边界/异常**：confirmSet / delAdmin 中 this.$confirm 被用户点「取消」（Promise reject） → 两处 await this.$confirm 均未包裹 try/catch，取消会在控制台留下未被捕获的 Promise rejection，提交中断且无任何提示；弹窗保持打开。（`src/views/set/adminList.vue#L500`, `src/views/set/adminList.vue#L531`）
- **边界/异常**：任一接口因网络或 HTTP 异常 reject（业务 errno !== 0 不会 reject：http.get / http.json 仍以完整响应体 resolve） → 全页调用点均无 catch：getListAdminRoles / getList / setJustLook / globalConfig 只挂 .then，created 中未 await 的 getBranchList / getRegionList、addAdmin 与 requestVip 的 await、confirmSet / delAdmin 的 await updateAdmin 都没有 try/catch，rejection 成为未捕获 rejection；全局拦截器对非 401/556 先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject、401/556 走 handleSessionExpiration，await 之后的代码不再执行（如 requestVip 不回填 options，confirmSet / delAdmin 不执行页面自身的 $message 与 getList 刷新）。（`src/plugins/axios.js#L177-L195`, `src/views/set/adminList.vue#L327-L354`, `src/views/set/adminList.vue#L423-L428`, `src/views/set/adminList.vue#L751-L762`, `src/views/set/adminList.vue#L790-L807`, `src/views/set/adminList.vue#L492-L545`）
- **边界/异常**：/admin/chamberConfig/globalConfig 返回 errno !== 0 → 仅 this.$message.warning(res.errmsg)，justLookFollow 保持 data 初值 false，勾选框显示为未勾选（可能与后端真实配置不一致）。（`src/views/set/adminList.vue#L322`, `src/views/set/adminList.vue#L347-L353`）
- **边界/异常**：Vuex 无 regionList 缓存且 /admin/region/regionList 返回 errno !== 0 → getRegionList 没有 else 分支处理失败，this.regionList 保持 []，弹窗「选择区域」级联选择器无任何可选节点，也无错误提示。（`src/views/set/adminList.vue#L808-L818`）
- **边界/异常**：settle 查询参数为空（默认场景，不请求分会清单接口） → branchList 初始化为 [{branchId: 0, branchName: chamberDisplayName}] 后再 push(...branchListMixin)，不请求接口；getDefaultBranchIds 先判 this.branchIdMixin（本地记录的分会 ID，为真时返回 [branchIdMixin * 1]），否则返回 [0]；「添加身份」上限等于该本地 branchList 长度，且 getValidIdentityList 不校验 branchId === 0（该校验只在 this.settle 为真时生效）。（`src/views/set/adminList.vue#L334-L343`, `src/views/set/adminList.vue#L547-L566`, `src/views/set/adminList.vue#L661-L664`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 roleMenuConfig（src/components/roleMenuConfig/roleMenuConfig.vue）内部涉及 navRoutList / getAdminByUserId / routerSettings / saverRouterSetting 四个接口与菜单配置交互，未在本页切片展开；且本页唯一调用方 routSet 已无模板入口，其实例化的运行时行为无法从本页源码确认。（`src/views/set/adminList.vue#L249`, `src/views/set/adminList.vue#L453-L456`）
- **[runtime_dependent]**（`refId=None`）：按钮/列/表单项的可见性由运行时登录管理员级别（adminInfo.isAdmin：4 技术支持 / 3 超管 / 2 高级管理 / 1 普通管理）、adminInfo.adminShId === 0 以及 settle 查询参数共同决定，未登录到对应级别时页面上并不存在这些控件；本说明按源码条件表达式原样给出，不做取舍。（`src/views/set/adminList.vue#L25-L35`, `src/views/set/adminList.vue#L49-L65`, `src/views/set/adminList.vue#L230-L236`, `src/common/vueUtils.js#L65-L84`）
