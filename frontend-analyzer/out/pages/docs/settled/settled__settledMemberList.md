# `/settled/settledMemberList` — 商会入驻 > 企业入驻列表

- **`pageId`**：`settled__settledMemberList` · **菜单域**：`settled` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/settled/settledMember/settledMemberList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2547-L2554`

## 一、页面概览

「企业入驻列表」页（/settled/settledMemberList，菜单路径「商会入驻 -> 企业入驻列表」）用于按入驻商会与关键词分页检索已入驻企业会员，并提供新增、编辑、删除、设为/取消管理员与 Excel 导入等维护能力。左侧菜单显隐由 permission.js 第 42–44 行依据后端返回的 res.path 重算 meta.hidden，但该结果不影响登录后的 URL 直达：本路由未配置 meta.adminPerm，beforeEach 只校验登录态与 adminPerm 级别。首屏先 await 请求 /admin/chamber_branch/settleList 装配「入驻商会」下拉，再调用 requestList 请求 /admin/chamber_audit/userList 渲染表格；管理员操作串行调用 /admin/adminRole/listAdminRoles 与 /admin/chamber_admin/updateAdmin，删除调用 /admin/user/deleteMember，导入能力委托共享组件 member-import（comp__components__memberImport__memberImport）。表格行内入口分别跳转 user__modifyrecord、user__memberFollowUserList、user__archives、notice__msgSend 与 settled__settledMemberAdd；脚本另保留跳转 /finance/userPayRecord 的 getPayRecord、returnBack 回退与 morePage 通用跳转方法，但模板中均无触发入口（死代码）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「商会入驻 -> 企业入驻列表」进入 /settled/settledMemberList；本路由为 asyncRouterMap 动态路由，非 iframe 入口、无白名单直达入口，已登录管理员亦可直接在地址栏输入该 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/settled/settledMemberList`） · 静态隐藏：`False`
- 路由记录只声明 meta.title（「企业入驻列表」，src/router/index.js 第 2547–2554 行），未配置 meta.adminPerm，也未静态隐藏（hiddenInMenu: false / staticHidden: false），更未命中任何硬编码隐藏名单。
- 左侧菜单显隐在 src/permission.js 第 42–44 行按后端 ChamberDetail 返回的 res.path 逐项重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)——后端返回 /settled/settledMemberList 时左侧菜单显示，未返回时隐藏，父级「商会入驻」的 hidden 由子级是否全部隐藏回推（第 45–49 行）。
- 该重算只落到 meta.hidden（导航/页签展示层），不参与路由注册，也不改变 URL 直达结果。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内，src/permission.js 第 158 行的白名单直行分支（if (whiteList.includes(to.path)) return next()）不适用于本页。
- 未登录（缺 shId/adminId/Authorization）时被重定向到 /login（src/permission.js 第 160–168 行），因此本页必须在登录态下访问。
- 登录后首次进入由 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册动态路由；beforeEach 仅在 to.matched.find(record => record.meta?.adminPerm) 命中且 getCurrentAdminLevel() 低于该级别时重定向 /dashboard/home（第 170–178 行），本路由无 adminPerm，故登录后 URL 直达不受后端菜单路径与 adminPerm 限制。
- 无 proRouter 物理裁剪门槛（physicalRoutePruningGates: []），动态路由注册结果与菜单显隐相互独立。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「请选择入驻商会(可输入搜索)」下拉仅在 v-if="!branchIdMixin" 时渲染；branchIdMixin 取自 localStorage.branchId（src/common/mixin.js 第 25 行），有分会身份时整个下拉隐藏，且 created 中 if (this.branchIdMixin) this.branchId = this.branchIdMixin 强制锁定为该分会。
- 表格「序号」列仅在 v-if="branchId !== -1 && branchId" 成立时渲染，即已选定某个入驻商会（非「全部」）时才显示。
- 操作列「设为管理员」按钮 v-if="canManageSettledAdmin && !scope.row.isAdmin"；「取消管理员」按钮 v-else-if="canManageSettledAdmin"（二者互斥）；canManageSettledAdmin = adminInfo.adminShId === 0 || adminInfo.isAdmin >= 2（第 210–213 行），数据来自 Vuex getters adminInfo。
- 「会员等级」列的信息修改记录红色图标 v-if="scope.row.modifyRead"；「代表人」列的会员档案图标 v-if="scope.row.username"；「代表人」姓名 v-if="scope.row.username.length > 3" 时整字展示、v-else 时定宽 45px。
- 「登录」列的「已登录/未登录」按 scope.row.login 着色（已登录 #333、未登录 #999），未登录行才渲染「通知会员登录」图标 v-if="!scope.row.login"，且 scope.row.noticeTimes 为真时图标加深为 #606266。
- 共享导入组件 member-import 的「选择入驻商会」下拉带 :disabled="!!branchIdMixin"（src/components/memberImport/memberImport.vue 第 503–506 行），锁定分会身份时不可改选。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 6 个后端调用点、5 条 xhy-api 后端路由（/admin/chamber_branch/settleList、/admin/chamber_audit/userList、/admin/chamber_admin/updateAdmin 在「设为管理员」与「取消管理员」两处各调用一次、/admin/adminRole/listAdminRoles、/admin/user/deleteMember），均需通过 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 另自动注入 shId / branchId 公共参数并附加 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（进入路由即执行；若 Vuex 中无缓存则走 data 默认值） → 读取 this.$store.state.settledMemberListState，恢复上次离开本页时的分页与搜索条件：this.page = item.page || 1、this.size = item.limit || 20、this.selectField = item.selectField || this.selectField（默认 'company_name'）、this.namemobile = item.namemobile || ''。；结果：首屏列表的分页尺寸与关键词/搜索字段直接沿用上次浏览状态，而不是回到第 1 页空搜索。 （证据：`src/views/settled/settledMember/settledMemberList.vue#L233-L240`）
2. **[created]** 条件：无条件（用 await 串行，第 1 步完成后才发起） → await settleListList({shId: this.$getShId(), page: 1, size: 10000}) 拉取全部入驻商会，取 res?.data?.list || [] 追加进初始只含 {branchId: -1, branchName: '全部'} 的 this.settleList；随后 this.branchId = item.branchId || -1，并在 if (this.branchIdMixin) 成立时用 this.branchIdMixin 覆盖 branchId。（覆盖 `callId`: settled__settledMemberList__c001__settleListList）；结果：「请选择入驻商会(可输入搜索)」下拉获得「全部 + 各入驻商会」选项（分支导入弹窗复用 importSettleList 时 shift 掉「全部」项），branchId 被重置为缓存值或当前分会 ID。 （证据：`src/views/settled/settledMember/settledMemberList.vue#L199-L202`, `src/views/settled/settledMember/settledMemberList.vue#L243-L247`, `src/views/settled/settledMember/settledMemberList.vue#L214-L219`, `src/views/settled/settledMember/settledMemberList.vue#L8-L9`）
3. **[created]** 条件：无条件（第 2 步 await 完成后同步调用；本步请求未 await，按源码顺序发起、异步完成） → 调用 this.requestList()：组装 {shId: this.$getShId(), page: this.page, limit: this.size, keyword: this.namemobile}，if (params.keyword) 时补 params.field = this.selectField；if (this.branchId && this.branchId != -1) 时补 params.branchId，if (this.branchIdMixin) 时再强制覆盖 params.branchId，随后调用 settledUserList(params)。（覆盖 `callId`: settled__settledMemberList__c002__settledUserList）；结果：res.errno === 0 时 tableData = res.data.list || []、count = res.data.count || 0，并对每行执行 unescape(username)、memberType 转「个人会员/单位会员」标签、index 行号计算；errno !== 0 时走异常分支（401 + '没有数据了' 清空列表，否则 $message.warning(errmsg)）。 （证据：`src/views/settled/settledMember/settledMemberList.vue#L317-L335`, `src/views/settled/settledMember/settledMemberList.vue#L336-L358`, `src/views/settled/settledMember/settledMemberList.vue#L366-L374`）

## 四、用户核心交互流

### 切换入驻商会筛选列表（`flow_switch_settle_branch`）
- **触发入口**：`请选择入驻商会(可输入搜索)` / `@change="handleChangeBranch"`（`src/views/settled/settledMember/settledMemberList.vue#L5-L10`）
- **前置条件**：下拉仅在 v-if="!branchIdMixin" 时渲染，即当前登录身份未绑定分会；下拉 clearable filterable，选项来自 settleList（首项为 {branchId: -1, branchName: '全部'}）
  1. 条件：无条件 → handleChangeBranch(val) 执行 this.branchId = val、this.page = 1，然后调用 this.requestList() 以新 branchId 重新请求列表（val 为空/falsy 时不带 branchId 参数）。（`callId`: settled__settledMemberList__c002__settledUserList） → 结果：表格与分页 total 按所选入驻商会过滤并回到第 1 页；选中「全部」等同于不带 branchId 条件。 （`src/views/settled/settledMember/settledMemberList.vue#L305-L309`, `src/views/settled/settledMember/settledMemberList.vue#L328-L331`）

### 按单位名称/姓名/手机号搜索企业（`flow_search_list`）
- **触发入口**：`搜索输入框（前置下拉：单位名称 / 姓名 / 手机号）` / `@input="_search"`（`src/views/settled/settledMember/settledMemberList.vue#L12-L22`）
- **前置条件**：搜索字段由 v-model="selectField" 的前置 el-select 决定，选项值为 company_name / username / mobile，默认 'company_name'；输入框 maxlength="20"、clearable，v-model.trim="namemobile"
  1. 条件：无条件（每次输入触发） → _search() 执行 this.page = 1 后调用 this.requestList()：params.keyword = this.namemobile，if (params.keyword) params.field = this.selectField。（`callId`: settled__settledMemberList__c002__settledUserList） → 结果：列表按当前关键词与搜索字段重新检索并回到第 1 页；清空关键词后恢复全量列表。 （`src/views/settled/settledMember/settledMemberList.vue#L312-L315`, `src/views/settled/settledMember/settledMemberList.vue#L325-L326`）

### 分页与每页条数切换（`flow_pagination`）
- **触发入口**：`底部分页器（total / sizes / prev / pager / next）` / `@current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/settled/settledMember/settledMemberList.vue#L145-L149`）
- **前置条件**：el-pagination 使用 :current-page.sync="page"、:page-size.sync="size"、:total="count"，每页条数候选来自全局 mixin 的 pageSizeArrayMixin（[10, 20, 50, 100]，src/common/mixins/commonMixins.js 第 9 行）
  1. 条件：仅当触发 @current-change 时 → handleCurrentChange(val) 执行 this.page = val 后调用 this.requestList()。（`callId`: settled__settledMemberList__c002__settledUserList） → 结果：按新页码请求并渲染对应页数据，params.page 取 this.page、params.limit 取 this.size。 （`src/views/settled/settledMember/settledMemberList.vue#L387-L390`, `src/views/settled/settledMember/settledMemberList.vue#L322-L323`）
  2. 条件：仅当触发 @size-change 时 → handleSizeChange(size) 执行 this.size = size、this.page = 1 后调用 this.requestList()。（`callId`: settled__settledMemberList__c002__settledUserList） → 结果：以新的每页条数从第 1 页重新请求，表格与 total 同步刷新。 （`src/views/settled/settledMember/settledMemberList.vue#L392-L396`）

### 新增入驻企业（`flow_add_settled_member`）
- **触发入口**：`添加企业` / `@click="popupDialog_add()"`（`src/views/settled/settledMember/settledMemberList.vue#L27-L29`）
- **前置条件**：按钮无 v-if 守卫，进入页面即可见
  1. 条件：无条件 → popupDialog_add() 执行 this.$router.push({path: '/settled/settledMemberAdd', query: {branchId: (this.branchId && this.branchId !== -1) ? this.branchId : ''}}) 跳转新增页。 → 结果：进入「入驻商会会员编辑」页；当前已选入驻商会时把 branchId 作为 query 带入，选「全部」时 branchId 为空串。 （`src/views/settled/settledMember/settledMemberList.vue#L415-L420`）

### 编辑入驻企业（`flow_modify_settled_member`）
- **触发入口**：`编辑` / `@click.stop="popupDialog_modify(scope.row)"`（`src/views/settled/settledMember/settledMemberList.vue#L128-L130`）
- **前置条件**：行数据需带 memberId：if (!row.memberId) return; 否则不跳转也无提示
  1. 条件：无条件（除前置 memberId 校验失败外） → popupDialog_modify(row) 执行 this.$router.push({path: '/settled/settledMemberAdd', query: {id: row.memberId}})。目标路由标题为「入驻商会会员编辑」，但路由组件 settledMemberAdd 的 created 为空、实际渲染的 memberAdd 在 created 中只从 $route.query 解构 branchId / memberType，未读取 id（memberAdd 的 memberId 仅在 addUser 创建成功后赋值），因此不会加载/回填 row 对应的会员数据。 → 结果：进入标题为「入驻商会会员编辑」的路由，但目标组件不读取 query.id、按新增表单渲染（表单初值来自本机 memberAddDataCache 草稿）；实际不会进入该会员的编辑态，query.id 在此链路上未被消费。 （`src/views/settled/settledMember/settledMemberList.vue#L422-L431`, `src/views/settled/settledMember/settledMemberAdd.vue#L1-L13`, `src/views/member/memberList/memberAdd.vue#L188-L207`, `src/views/member/memberList/memberAdd.vue#L484-L491`）

### 删除入驻企业会员（`flow_delete_settled_member`）
- **触发入口**：`删除` / `@click.stop="popupDialog_delete(scope.row)"`（`src/views/settled/settledMember/settledMemberList.vue#L131-L133`）
- **前置条件**：点击「删除」先打开确认弹窗（title「删除会员」，width 700px，:close-on-click-modal="false"），必须再点「确 定」才会真正删除；弹窗提示文案由 popupDialog_delete 按行数据拼装，含「您确定要删除【会员姓名】会员吗？」与数据丢失警告
  1. 条件：无条件 → popupDialog_delete(row) 执行 this.dialogVisible_delete = true，并把 this.value = row.memberId、this.jobId = row.jobId、this.deleteMsg 拼装为含 row.username 的确认文案。 → 结果：页面弹出删除确认框，尚未发出任何网络请求。 （`src/views/settled/settledMember/settledMemberList.vue#L513-L523`, `src/views/settled/settledMember/settledMemberList.vue#L155-L158`）
  2. 条件：无条件（点「确 定」触发） → submit_delete() 先 this.dialogVisible_delete = false 关闭弹窗，再校验 if (!this.value) return this.$message.warning('数据错误，没有memberId, 无法删除！')，通过后调用 this.requestDelete()。 → 结果：关闭弹窗；value 为空时直接警告中止，不发起删除请求。 （`src/views/settled/settledMember/settledMemberList.vue#L159`, `src/views/settled/settledMember/settledMemberList.vue#L525-L529`）
  3. 条件：无条件（上一步校验通过后） → requestDelete() 调用 this.$http.post('/user/deleteMember', {shId: this.$getShId(), memberId: this.value})。（`callId`: settled__settledMemberList__c006__deleteMember） → 结果：按 res.errno 弹出 success/warning 提示。 （`src/views/settled/settledMember/settledMemberList.vue#L531-L537`）
  4. 条件：仅在 res.errno === 0 时 → this.page = this.delUpdatePage({oldPage: this.page, data: this.tableData}) 修正页码（delUpdatePage 规则 data.length <= sum && oldPage > 1 ? oldPage - 1 : oldPage），随后调用 this.requestList() 刷新列表。（`callId`: settled__settledMemberList__c002__settledUserList） → 结果：删除当前页最后一条时自动回退一页，再拉取最新数据，避免停留在空页。 （`src/views/settled/settledMember/settledMemberList.vue#L536-L542`, `src/common/mixins/commonMixins.js#L67-L73`）

### 取消删除弹窗（`flow_cancel_delete_dialog`）
- **触发入口**：`取 消` / `@click="dialogVisible_delete = false"`（`src/views/settled/settledMember/settledMemberList.vue#L160`）
- **前置条件**：删除确认弹窗已打开
  1. 条件：无条件 → 点击「取 消」直接把 dialogVisible_delete 置为 false，仅关闭弹窗，不调用 submit_delete / requestDelete。 → 结果：弹窗关闭，列表数据与 this.value 保持原状，无任何接口请求。 （`src/views/settled/settledMember/settledMemberList.vue#L158-L161`）

### 设为入驻商会管理员（`flow_set_branch_admin`）
- **触发入口**：`设为管理员` / `@click.stop="setSettledBranchAdmin(scope.row)"`（`src/views/settled/settledMember/settledMemberList.vue#L134-L136`）
- **前置条件**：按钮可见条件：v-if="canManageSettledAdmin && !scope.row.isAdmin"，即当前管理员为协会超管（adminShId === 0）或级别 isAdmin >= 2，且该行还不是管理员；方法入口校验：if (!this.canManageSettledAdmin) return this.$message.warning('无权限操作')；行数据校验：if (!row.userId || !row.branchId) 直接 return（无提示）；二次确认：await this.$confirm('您确定要设置管理员吗？', '提示', {type: 'warning'})，取消则 Promise reject 中断整条流程
  1. 条件：无条件（通过前置校验后） → await this.$confirm('您确定要设置管理员吗？', '提示', {type: 'warning'}) 弹出警告风格确认框。 → 结果：用户确认后继续；取消则抛出 reject，后续 listAdminRoles / updateAdmin 均不执行。 （`src/views/settled/settledMember/settledMemberList.vue#L441`）
  2. 条件：仅当 this.defaultAdminRoleId 为空时真正发起请求（if (this.defaultAdminRoleId) return this.defaultAdminRoleId;） → await this.getDefaultAdminRoleId() 调用 listAdminRoles({shId: this.$getShId(), adminLevel: this.adminInfo.isAdmin})；errno !== 0 时 $message.warning(res.errmsg) 并返回 null；否则从 res.data 中筛出 roleLevel === 1 的普通角色，按「defaulted && roleName === '普通管理员' → defaulted → roleName === '普通管理员' → 仅剩一个角色」的优先级选中，写入 this.defaultAdminRoleId 并返回其 id。（`callId`: settled__settledMemberList__c005__listAdminRoles） → 结果：确定要授予的管理角色 id（缓存到组件 data 的 defaultAdminRoleId，本次页面实例内二次操作不再请求；本路由 keepAlive=False，离开页面即销毁组件，重新进入会再次请求）；无可用普通角色时为 null。 （`src/views/settled/settledMember/settledMemberList.vue#L442`, `src/views/settled/settledMember/settledMemberList.vue#L492-L511`, `src/views/settled/settledMember/settledMemberList.vue#L203`）
  3. 条件：仅当 adminRoleId 为真值（否则 return this.$message.warning('请先配置管理角色') 中止） → 组装 params = {shId: this.$getShId(), userId: row.userId, receiveSms: 0, adminBranch: row.branchId, branchIds: [row.branchId], isAdmin: 1, adminRoleIds: [adminRoleId], identityList: [{branchId: row.branchId, adminRoleIds: [adminRoleId]}]} 并 await updateAdmin(params)。（`callId`: settled__settledMemberList__c003__updateAdmin） → 结果：把该企业会员在该入驻商会下提升为管理员并绑定默认普通管理员角色，receiveSms: 0 表示不发送短信通知。 （`src/views/settled/settledMember/settledMemberList.vue#L443-L461`）
  4. 条件：仅在 res.errno === 0 时刷新列表 → this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)，成功则调用 this.requestList() 重新拉取列表。（`callId`: settled__settledMemberList__c002__settledUserList） → 结果：提示设置结果；成功后该行 isAdmin 生效，操作列按钮切换为「取消管理员」。 （`src/views/settled/settledMember/settledMemberList.vue#L462-L465`）

### 取消入驻商会管理员（`flow_cancel_branch_admin`）
- **触发入口**：`取消管理员` / `@click.stop="cencalSettledBranchAdmin(scope.row)"`（`src/views/settled/settledMember/settledMemberList.vue#L137-L139`）
- **前置条件**：按钮可见条件：v-else-if="canManageSettledAdmin"（与「设为管理员」互斥，说明该行当前是管理员）；方法入口校验：if (!this.canManageSettledAdmin) return this.$message.warning('无权限操作')；行数据校验：if (!row.userId || !row.branchId) 直接 return（无提示）；二次确认：await this.$confirm('您确定要取消管理员吗？', '提示', {type: 'warning'})
  1. 条件：无条件（通过前置校验后） → await this.$confirm('您确定要取消管理员吗？', '提示', {type: 'warning'}) 弹出确认框，取消则中止。 → 结果：用户确认后继续，取消则不发起任何请求。 （`src/views/settled/settledMember/settledMemberList.vue#L477`）
  2. 条件：无条件（确认后） → 组装 params = {shId: this.$getShId(), userId: row.userId, isAdmin: 0} 并 await updateAdmin(params)。（`callId`: settled__settledMemberList__c004__updateAdmin） → 结果：以 isAdmin: 0 撤销该会员的入驻商会管理员身份（该调用点不再查询角色，也不传 adminRoleIds/branchIds）。 （`src/views/settled/settledMember/settledMemberList.vue#L479-L485`）
  3. 条件：仅在 res.errno === 0 时刷新列表 → this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)，成功则调用 this.requestList()。（`callId`: settled__settledMemberList__c002__settledUserList） → 结果：提示取消结果并刷新列表，操作列按钮回到「设为管理员」。 （`src/views/settled/settledMember/settledMemberList.vue#L486-L489`）

### 批量导入入驻企业（`flow_import_settled_members`）
- **触发入口**：`导入企业` / `@click="settledMemberImport()"`（`src/views/settled/settledMember/settledMemberList.vue#L30-L31`）
- **前置条件**：导入弹窗由共享组件 member-import 承担（页面第 152–153 行挂载，:haveBranch="1" importType="settledMember"，并传入 :settle-list="importSettleList"）；member-import 的 props 中并未声明 haveBranch（第 600–646 行），因此 this.haveBranch 实际取自 mixin 的 haveBranch: getLocal('haveBranch') * 1（src/common/mixin.js 第 26 行），只有当前浏览器 localStorage 的 haveBranch 标记为真时才会先弹「选择入驻商会」框，否则同一方法走最后的 else 分支直接 this.importVis = true 打开导入框
  1. 条件：无条件 → settledMemberImport() 计算 let branchId = (this.branchId && this.branchId !== -1) ? this.branchId : ''，随后调用 this.$refs['settled-member-import'].clickImport({branchId})。 → 结果：把当前所选入驻商会作为默认值交给共享导入组件。 （`src/views/settled/settledMember/settledMemberList.vue#L377-L380`, `src/views/settled/settledMember/settledMemberList.vue#L152-L153`）
  2. 条件：当 this.haveBranch 为真值时；否则同一方法走 else 分支直接 this.importVis = true → clickImport({branchId}) 命中 this.haveBranch && (this.importType === 'member' || this.importType === 'member2' || this.importType === 'settledMember') 分支：if (branchId) this.changeBranchId = branchId; 然后 this.branchVis = true，弹出标题「会员导入」的选择框（下拉「选择入驻商会」带 :disabled="!!branchIdMixin"）。 → 结果：先要求选择入驻商会；未选分会身份时下拉可用，否则被锁定。 （`src/components/memberImport/memberImport.vue#L759-L767`, `src/components/memberImport/memberImport.vue#L499-L510`）
  3. 条件：仅在选择框点「确定」（importType === 'settledMember' 专用按钮）时 → importVisSettledMember() 校验 if (!this.changeBranchId) return this.$message.warning('请选择入驻商会！')，通过后 branchVis = false、importVis = true 打开导入弹窗（含导入模板下载与 Excel 上传）。 → 结果：进入 Excel 导入界面，模板下载类型为 memberImport（importTypeMap.settledMember.downTempType）。 （`src/components/memberImport/memberImport.vue#L746-L750`, `src/components/memberImport/memberImport.vue#L521-L524`, `src/components/memberImport/memberImport.vue#L708-L711`）
  4. 条件：仅在子组件导入成功后 $emit('importSuccess') 时 → 父组件 @importSuccess="importSuccess" 回调执行 this.requestList() 重新拉取列表；子组件 formalImport 中按 apiMap.settledMember = settledImport 发起正式导入，res.errno === 0 时 $emit('importSuccess')（第 1116 行）触发该回调。（`callId`: settled__settledMemberList__c002__settledUserList） → 结果：导入完成后列表立即刷新，展示新导入的入驻企业。 （`src/views/settled/settledMember/settledMemberList.vue#L383-L385`, `src/components/memberImport/memberImport.vue#L1095`, `src/components/memberImport/memberImport.vue#L1101-L1117`）

### 查看会员信息修改记录（`flow_row_modify_record`）
- **触发入口**：`信息修改记录（会员等级列红色查看图标）` / `@click.stop="goModifyRead(scope.row)"`（`src/views/settled/settledMember/settledMemberList.vue#L56-L61`）
- **前置条件**：图标可见条件：v-if="scope.row.modifyRead"（该会员存在待审/已审的信息修改记录）；方法入口校验：if (!row.memberId) return;
  1. 条件：无条件（除前置 memberId 校验失败外） → goModifyRead(row) 执行 this.$router.push({path: '/user/modifyrecord', query: {id: row.memberId}})。 → 结果：跳转到该会员的信息修改记录页，以 query.id 定位会员。 （`src/views/settled/settledMember/settledMemberList.vue#L258-L267`）

### 查看企业跟进记录（`flow_row_follow_list`）
- **触发入口**：`跟进记录（单位名称列图标）` / `@click.stop="goFollowList(scope.row)"`（`src/views/settled/settledMember/settledMemberList.vue#L69-L73`）
- **前置条件**：图标无 v-if 守卫，每行都渲染；方法入口校验：if (!row.memberId) return;
  1. 条件：无条件（除前置 memberId 校验失败外） → goFollowList(row) 执行 this.$router.push({path: '/user/memberFollowUserList', query: {type: 2, subjectId: row.memberId}})。 → 结果：跳转到该会员的跟进记录列表，type: 2 固定表示主体为企业会员。 （`src/views/settled/settledMember/settledMemberList.vue#L269-L279`）

### 打开会员档案（`flow_row_archives`）
- **触发入口**：`会员档案（代表人列档案图标）` / `@click="archives(scope)"`（`src/views/settled/settledMember/settledMemberList.vue#L85-L89`）
- **前置条件**：图标可见条件：v-if="scope.row.username"（代表人姓名非空）；入参为整个表格 scope 对象，方法内解构为 {row, $index}
  1. 条件：无条件 → archives({row, $index}) 执行 this.$router.push({path: '/user/archives', query: {id: row.memberId, memberName: row.username}})。 → 结果：跳转到该会员的档案页，并把会员姓名作为 memberName 一并带入。 （`src/views/settled/settledMember/settledMemberList.vue#L290-L298`）

### 通知会员登录（短信/消息）（`flow_send_note`）
- **触发入口**：`通知会员登录（「登录」列表头消息图标、未登录行内消息图标）` / `@click="sendNote"（表头）/ @click="sendNote(scope.row)"（行内）`（`src/views/settled/settledMember/settledMemberList.vue#L108-L110`, `src/views/settled/settledMember/settledMemberList.vue#L117-L121`）
- **前置条件**：表头图标无守卫，始终可点；行内图标受 v-if="!scope.row.login" 控制，仅未登录会员行显示
  1. 条件：无条件 → sendNote(row) 执行 this.$router.push({path: '/notice/msgSend', query: {msgType: 6}})；方法体未使用传入的 row 参数。 → 结果：跳转到消息发送页，msgType 固定为 6；表头与行内两个入口的跳转参数完全相同，不携带被点行的会员标识，需在消息页另行选择接收人。 （`src/views/settled/settledMember/settledMemberList.vue#L282-L288`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `settled__settledMemberList__c001__settleListList` | 初始化 | `GET /admin/chamber_branch/settleList` | `2fe77e2b7a99344c6649e72aa0bcef4b8010d07f9f23ae18aa348b96ebd45499` | - | `src/views/settled/settledMember/settledMemberList.vue#L243` |
| `settled__settledMemberList__c002__settledUserList` | requestList | `GET /admin/chamber_audit/userList` | `c1ef769e90b6a88e85f66b3677ce2f92395e49fc9730a06a12ad959becc90761` | - | `src/views/settled/settledMember/settledMemberList.vue#L331` |
| `settled__settledMemberList__c003__updateAdmin` | 设为管理员 | `POST /admin/chamber_admin/updateAdmin` | `1a44391442837291997ada6e763fa35d2ede3c9ee0218dd1871aaae78b4944b5` | if (!adminRoleId) { return this.$message.warning('请先配置管理角色'); } | `src/views/settled/settledMember/settledMemberList.vue#L461` |
| `settled__settledMemberList__c004__updateAdmin` | 取消管理员 | `POST /admin/chamber_admin/updateAdmin` | `1a44391442837291997ada6e763fa35d2ede3c9ee0218dd1871aaae78b4944b5` | if (!this.canManageSettledAdmin) { return this.$message.warning('无权限操作'); } ; if (!row.userId \|\| !row.branchId) { return; } | `src/views/settled/settledMember/settledMemberList.vue#L485` |
| `settled__settledMemberList__c005__listAdminRoles` | getDefaultAdminRoleId | `GET /admin/adminRole/listAdminRoles` | `b4e7c577b3ec827b437369386fa69299d6825f83d7df88861a41c5b1ca489f61` | if (this.defaultAdminRoleId) { return this.defaultAdminRoleId; } | `src/views/settled/settledMember/settledMemberList.vue#L496-L499` |
| `settled__settledMemberList__c006__deleteMember` | requestDelete | `POST /admin/user/deleteMember` | `8a2d9f4f840d0e2d31b49ee9e1bd2699cf6c10abd297b07d82d941542a0edc1d` | - | `src/views/settled/settledMember/settledMemberList.vue#L532-L535` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `settled__settledMemberList__c001__settleListList` | `data.list` | `list` | 是 | - | `src/views/settled/settledMember/settledMemberList.vue#L244` |
| `settled__settledMemberList__c002__settledUserList` | `data.list` | `list` | 是 | - | `src/views/settled/settledMember/settledMemberList.vue#L334` |
| `settled__settledMemberList__c002__settledUserList` | `data.count` | `count` | 是 | - | `src/views/settled/settledMember/settledMemberList.vue#L335` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__contactsList`（`src/components/aboutMember/contactsList.vue`，确定性：`candidate`）
- **跨页跳转**：
  - `push` → `user__modifyrecord`（参数：id，`src/views/settled/settledMember/settledMemberList.vue#L261-L266`）
  - `push` → `user__memberFollowUserList`（参数：type, subjectId，`src/views/settled/settledMember/settledMemberList.vue#L272-L278`）
  - `push` → `notice__msgSend`（参数：msgType，`src/views/settled/settledMember/settledMemberList.vue#L284-L287`）
  - `push` → `user__archives`（参数：id, memberName，`src/views/settled/settledMember/settledMemberList.vue#L291-L297`）
  - `push` → `path`（参数：无，`src/views/settled/settledMember/settledMemberList.vue#L302`）
  - `go` → `-1`（参数：无，`src/views/settled/settledMember/settledMemberList.vue#L400`）
  - `push` → `finance__userPayRecord`（参数：userId, username, jobName，`src/views/settled/settledMember/settledMemberList.vue#L404-L411`）
  - `push` → `settled__settledMemberAdd`（参数：branchId，`src/views/settled/settledMember/settledMemberList.vue#L416-L419`）
  - `push` → `settled__settledMemberAdd`（参数：id，`src/views/settled/settledMember/settledMemberList.vue#L425-L430`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:SETTLED_MEMBER_LIST_STATE`：页面 beforeDestroy 时向 Vuex 提交 {page, limit: this.size, selectField, namemobile, branchId}，供下次进入时由 created 恢复分页、搜索条件与所选入驻商会。（`src/views/settled/settledMember/settledMemberList.vue#L222-L231`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：「导入企业」通过 ref settled-member-import 调用共享组件的 clickImport 打开导入弹窗，弹窗内的模板下载、Excel 上传、预检与导入结果（含 12 处内部接口）由 member-import 自行承担，完成后 $emit('importSuccess') 触发父页刷新。（`src/views/settled/settledMember/settledMemberList.vue#L152-L153`, `src/views/settled/settledMember/settledMemberList.vue#L377-L385`, `src/components/memberImport/memberImport.vue#L759-L788`）
- **[api_mutation]** `/admin/chamber_admin/updateAdmin`：「设为管理员」（isAdmin: 1 + adminRoleIds/branchIds/identityList）与「取消管理员」（isAdmin: 0）两个写操作均落到同一接口，成功后刷新列表。（`src/views/settled/settledMember/settledMemberList.vue#L447-L465`, `src/views/settled/settledMember/settledMemberList.vue#L479-L489`）
- **[api_mutation]** `/admin/user/deleteMember`：删除确认后以 $http.post('/user/deleteMember', {shId, memberId}) 提交删除，成功后按 delUpdatePage 修正页码并刷新列表。（`src/views/settled/settledMember/settledMemberList.vue#L531-L542`）
- **[other]** `window.onresize`：页面 destroyed 时把全局 window.onresize 重置为空函数，会清掉其他页面/组件注册的窗口尺寸监听（本页自身未在别处重新注册）。（`src/views/settled/settledMember/settledMemberList.vue#L252-L255`）

- **边界/异常**：/admin/chamber_branch/settleList 请求失败（Promise reject）或返回空 list → created 中该调用位于 await 且没有 try/catch 包裹：reject 时后续 this.requestList() 不会执行，表格停留在空数组，页面自身无提示（网络/HTTP 异常会先由全局 axios 拦截器弹「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 走登录过期处理；async created 返回的 rejected Promise 会被 Vue 生命周期包装捕获并打印，不构成未处理的 rejection）；仅返回空 list 时 settleList 只剩初始的「全部」项，下拉无法选择具体入驻商会。（`src/views/settled/settledMember/settledMemberList.vue#L199-L202`, `src/views/settled/settledMember/settledMemberList.vue#L243-L249`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：列表接口返回 errno !== 0 → 若 errno === 401 && errmsg === '没有数据了' 则页内清空 tableData 并把 count 置 0、不再弹 $message；但 errno 401 同时命中全局 axios 响应拦截器的 needLogoutErrno（[401, 556]），响应返回时即执行 handleSessionExpiration（清会话、提示「登录过期，请重新登录！」、1 秒后跳 /login），因此并非静默；其余错误只弹 $message.warning(res.errmsg)，tableData/count 保留上一次结果，不会清空。（`src/views/settled/settledMember/settledMemberList.vue#L366-L374`, `src/plugins/axios.js#L160-L175`）
- **边界/异常**：任一接口发生网络/HTTP 级失败（axios Promise reject） → 全局响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 走 handleSessionExpiration）；requestList 与 requestDelete 的 .then 链没有 catch 也没有 return，链路 reject 会成为未处理的 Promise rejection，页面不进入 errno 分支、不刷新列表；setSettledBranchAdmin / cencalSettledBranchAdmin / getDefaultAdminRoleId 的 await 均无 try/catch，reject 时后续 updateAdmin、$message 与 requestList 都不执行，但这些由 @click 内联语句返回的 rejected Promise 会被 Vue 2.7 事件错误包装捕获并打印（非未处理 rejection）。（`src/plugins/axios.js#L177-L196`, `src/views/settled/settledMember/settledMemberList.vue#L317-L375`, `src/views/settled/settledMember/settledMemberList.vue#L434-L489`, `src/views/settled/settledMember/settledMemberList.vue#L531-L542`）
- **边界/异常**：搜索关键词非空时（params.keyword 为真值） → 代码执行 this.expandRowKeys = this.tableData.filter(item => item.users.length).map(item => item.memberId)，若接口行数据未返回 users 数组会抛 TypeError 中断本次渲染收尾（该异常从 .then 回调抛出且链上无 catch，产生未处理的 Promise rejection）；同时判断条件中的 params.login / params.login === 0 分支因 requestList 从未赋值 params.login 而实际不可达。（`src/views/settled/settledMember/settledMemberList.vue#L360-L365`）
- **边界/异常**：点「删除」后确定时 this.value 为空（例如未经过 popupDialog_delete 赋值的异常路径） → submit_delete 直接 this.$message.warning('数据错误，没有memberId, 无法删除！') 并中止，不发删除请求。（`src/views/settled/settledMember/settledMemberList.vue#L525-L529`）
- **边界/异常**：行数据缺少 userId 或 branchId（入驻企业未产生会员账号或未绑定分会） → setSettledBranchAdmin / cencalSettledBranchAdmin 在二次确认之前就 if (!row.userId || !row.branchId) return，静默退出，既不提示也不发请求。（`src/views/settled/settledMember/settledMemberList.vue#L438-L440`, `src/views/settled/settledMember/settledMemberList.vue#L473-L475`）
- **边界/异常**：接口 /admin/adminRole/listAdminRoles 报错或角色列表中没有 roleLevel === 1 的普通管理员角色 → getDefaultAdminRoleId 返回 null（errno !== 0 时还会 $message.warning(res.errmsg)），上层随即 return this.$message.warning('请先配置管理角色')，不执行 updateAdmin。（`src/views/settled/settledMember/settledMemberList.vue#L443-L445`, `src/views/settled/settledMember/settledMemberList.vue#L500-L510`）
- **边界/异常**：getDefaultAdminRoleId 请求参数 adminLevel: this.adminInfo.isAdmin 依赖 Vuex getters adminInfo → adminInfo 在 Vuex 中始终是对象（chamberInfo 初始 state 为 {}，ADMIN_INFO mutation 也写入 val || {}），不会出现 undefined，因此 getDefaultAdminRoleId 里的 this.adminInfo.isAdmin 不会抛错；canManageSettledAdmin 用 this.adminInfo || {} 兜底、getDefaultAdminRoleId 直接解引用，两处对空值的防御确实不一致，但 adminInfo 缺 isAdmin 时 canManageSettledAdmin 必为 false 并在方法入口先 $message.warning('无权限操作') 返回，因此只有 adminShId === 0 且 isAdmin 缺失的非常规数据才会走到 getDefaultAdminRoleId，并把 adminLevel: undefined 传给 /admin/adminRole/listAdminRoles。（`src/views/settled/settledMember/settledMemberList.vue#L210-L213`, `src/views/settled/settledMember/settledMemberList.vue#L496-L499`, `src/store/modules/chamberInfo.js#L29`, `src/store/modules/chamberInfo.js#L135-L137`）
- **边界/异常**：morePage(path, query) 仅有被注释掉的绑定（第 32–34 行 <!-- @click="morePage('/set/adminList', { settle: 1 }) --> 管理账号按钮） → 模板中没有任何有效入口调用 morePage，该方法不可达、属死代码，页面不提供额外的「管理账号」跳转。（`src/views/settled/settledMember/settledMemberList.vue#L32-L34`, `src/views/settled/settledMember/settledMemberList.vue#L301-L303`）
- **边界/异常**：returnBack() 定义在脚本第 398–401 行（this.$closeTagView() 后再 this.$router.go(-1)），但模板未绑定任何返回按钮 → 该方法无入口、不可达（同时覆盖了 mixin 中的 returnBack），页面没有「返 回」交互，属死代码；若需返回需依赖顶部页签或其他方式。（`src/views/settled/settledMember/settledMemberList.vue#L398-L401`）
- **边界/异常**：getPayRecord(row) 定义跳转 /finance/userPayRecord（query: userId / username / jobName），但模板中未绑定任何触发入口 → 该方法无入口、不可达，属死代码，页面无法从 UI 跳到缴费记录页。（`src/views/settled/settledMember/settledMemberList.vue#L403-L412`）
- **边界/异常**：contactsList 组件在第 171 行 import、第 181 行注册，但整个模板未出现 <contactsList> / <contacts-list> 标签 → 该共享组件（candidate 级，含 6 个内部接口）在本页从未挂载、不会发起任何请求，也无任何交互入口。（`src/views/settled/settledMember/settledMemberList.vue#L171`, `src/views/settled/settledMember/settledMemberList.vue#L180-L183`）
- **边界/异常**：姓名展示依赖 unescape 解码且模板使用 scope.row.username.length > 3 判断宽度 → requestList 已用 unescape(this.tableData[i].username || '') 兜底为空串，因此空姓名行不会因 .length 抛错；非空用户名会按浏览器内建 unescape 的规则解码（%u5F20 → 张），而 UTF-8 百分号串如 %E5%BC%A0 只会被逐字节按 Latin-1 解码成乱码，不会还原成「张」。（`src/views/settled/settledMember/settledMemberList.vue#L339`, `src/views/settled/settledMember/settledMemberList.vue#L81-L82`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享导入组件 member-import（comp__components__memberImport__memberImport，含 12 处内部接口，如模板下载、上传与导入提交）的内部交互未在本页展开；且它未声明 haveBranch prop，this.haveBranch 实际来自 mixin 的 localStorage.haveBranch，是否先弹「选择入驻商会」取决于运行时 localStorage 标记，静态无法判定。（`src/views/settled/settledMember/settledMemberList.vue#L152-L153`, `src/components/memberImport/memberImport.vue#L600-L646`, `src/components/memberImport/memberImport.vue#L759-L767`, `src/common/mixin.js#L26`）
- **[runtime_dependent]**（`refId=None`）：「设为管理员 / 取消管理员」按钮与两个方法入口的权限判定依赖 Vuex getters adminInfo 的运行时值（adminInfo.adminShId === 0 || adminInfo.isAdmin >= 2），静态源码无法确定某个具体管理员是否会看到这两个按钮。（`src/views/settled/settledMember/settledMemberList.vue#L210-L213`, `src/views/settled/settledMember/settledMemberList.vue#L434-L440`, `src/views/settled/settledMember/settledMemberList.vue#L469-L475`）
- **[other]**（`refId=None`）：表格 :expand-row-keys="expandRowKeys" 与 :row-key="row => row.memberId" 是展开行配置，但模板中没有任何 el-table-column type="expand"（样式里的 .el-table__expanded-cell 也没有对应列，属死样式），因此 expandRowKeys 不会产生展开行、users 联络人数据不会被渲染；该数组仅在搜索关键词非空时被计算（params.login 分支不可达），接口行数据未返回 users 时会因 item.users.length 抛 TypeError。（`src/views/settled/settledMember/settledMemberList.vue#L39-L40`, `src/views/settled/settledMember/settledMemberList.vue#L360-L365`, `src/views/settled/settledMember/settledMemberList.vue#L601-L603`）
