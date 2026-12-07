# `/guest/companyList` — 用户管理 > 单位列表

- **`pageId`**：`guest__companyList` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/guest/company/companyList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-MIXIN-01`
- **源码证据**：`src/router/index.js#L1721-L1728`

## 一、页面概览

「单位列表」页（/guest/companyList）挂在「用户管理 -> 单位列表」下，是秘书处维护单位会员与非会员单位基础数据的列表工作台。左侧菜单显隐由后端 res.path 动态重算，本路由不在免登录白名单内、须登录访问，且无 meta.adminPerm 级别拦截，登录后可通过 URL 直达。首屏由 created 调用 /admin/user/manage/getCompanyList 拉取分页列表，行内提供编辑、删除、员工、从业人员、重置密码、更换管理员、设置服务接待人与打开会员/单位抽屉，顶部提供身份筛选、关键字搜索、异步导出与单位导入；写操作与专用查询分别落在 deleteCompany、resetPwd、updateInitPwd、changeCompanyAdmin、markReception 与 /admin/user/staffList/{id} 等接口，并挂载共享组件 company-drawer、member-import 与全局抽屉 memberDrawer。跨页流转至 guest__companyParty、guest__companyUpdate、guest__staffList、guest__companyPractitionerWrapper、form__fieldIntegration 与 constant__dashboard__exportTaskList。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 单位列表」进入 /guest/companyList；也可由 guest__companyPractitionerWrapper 页的「返回单位列表」按钮回跳，或已登录管理员直接在地址栏访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/companyList`） · 静态隐藏：`False`
- 本路由是 asyncRouterMap 中 /guest（meta.title「用户管理」）的子路由（meta.title「单位列表」），未设置静态 hidden、无 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- 运行时左侧菜单显隐由 permission.js 第 42–44 行动态重算：child.meta.hidden = child.meta.adminPerm ? ... : !checkPathExistence(role, '/guest', '/guest/companyList')——后端角色路径返回该路径时左侧菜单显示，未返回时隐藏；该计算只影响左侧导航渲染，不改变路由注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内；beforeEach 在 !getShId() || !getAdminId() || !getAuthorization() 时统一重定向 /login
- 登录后 ChamberDetail 成功即 router.addRoutes 全量注册动态路由，beforeEach 仅用 to.matched 逐层查找 meta.adminPerm 做管理员级别拦截；本路由无 adminPerm，故不做级别重定向，也不依据后端菜单路径阻断 URL 直达（菜单路径只影响第一层左侧菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「添加」按钮与行内「编辑」按钮均为 v-perm="'companyList.edit'"：当前协会 buttonPermission 不含该动作键时，指令把元素置为 display:none
- 行内「删除」按钮 v-perm="'companyList.delete'"；「更多功能」下的「单位导入」v-perm="'companyList.importCompany'"、「初始密码」v-perm="'companyList.initialPassword'"，同理按按钮权限显隐
- 「更多功能 -> 单位字段」使用 v-permission="3"：getCurrentAdminLevel() < 3 时指令在 inserted 阶段直接把该菜单项从 DOM 移除（普通/高级管理员看不到入口）
- 顶部「党支部」按钮 v-if="isShowCompanyParty()"：仅当 rolePath 中存在 path === '/guest/companyParty' 的二级路由时显示
- 行内「从业人员」按钮 v-if="isShowPractitioner()"：仅当 rolePath 中 /guest 下存在 '/guest/practitionerList' 时显示
- 「身份」列内区块按 v-if="identityList && identityList.length" 判断：为真时逐条渲染 identity，否则显示「非会员单位」（列本身始终渲染）；「服务接待人」列内链接按 v-if="row.receptionUserName" 渲染，为假时显示「--」
- 未认证员工角标 el-tooltip v-if="scope.row.uncertifiedCount > 0"，提示文案含未认证人数并可点击跳转员工列表
- 密码设置弹窗字段标题按 setPwdType 切换：setPwdType === 'resetPwd' 显示「单位密码」，否则显示「初始密码」；弹窗标题固定「设置」，确定按钮带 v-prevent-re-click 防重复提交

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 9 条 xhy-api 后端接口契约，均需经 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 并按 MD5 sign + signTimeStamp 加签。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → 局部混入 pageStateMixin 的 created 先于组件自身 created 执行：以 this.$route.fullPath 为 key 读取 this.$store.state.pageCommonState 缓存，对每个缓存字段在 this.hasOwnProperty(key) 成立时回填（?? 兜底保留原值），从而恢复上次离开时的 page / size / keyword / fieldValue。；结果：页码、每页条数、搜索关键字与身份筛选沿用上次访问状态，首屏请求参数与用户离开前一致。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/guest/company/companyList.vue#L201`, `src/views/guest/company/companyList.vue#L247`）
2. **[created]** 条件：无条件 → 组件 created 中先声明 this.needSetDataKeyMixin = ['page', 'size', 'keyword', 'fieldValue']，随后同步调用 this.getCompanyListRequest()：组装 {shId: this.$getShId(), page: this.page, size: this.size}，仅在 this.keyword 非空时追加 keyword、仅在 this.fieldValue 非空时追加 fieldValue，置 loading = true 后 await getCompanyList(params)。（覆盖 `callId`: guest__companyList__c003__getCompanyList）；结果：errno !== 0 时 loading 置 false 并 $message.warning(res.errmsg)，列表保持空；成功时 total = res.data.total || 0、list = res.data.list || []，渲染首页表格数据。 （证据：`src/views/guest/company/companyList.vue#L246-L250`, `src/views/guest/company/companyList.vue#L330-L348`）

## 四、用户核心交互流

### 按单位身份（全部/会员单位/非会员单位）筛选列表（`flow_filter_by_identity`）
- **触发入口**：`「请选择类型」下拉（全部 / 会员单位 / 非会员单位）` / `@change="handleChangeIdentity"`（`src/views/guest/company/companyList.vue#L8-L14`）
- **前置条件**：下拉 v-model="fieldValue"，选中值对应 ''（全部）、'member'（会员单位）、'user'（非会员单位）
  1. 条件：无条件 → handleChangeIdentity(val) 先把 val 写入 this.fieldValue、把 this.page 重置为 1，再立即调用 getCompanyListRequest()：fieldValue 非空时作为 query 参数 fieldValue 提交，keyword 非空时一并带上。（`callId`: guest__companyList__c003__getCompanyList） → 结果：按单位身份分类重新拉取第 1 页数据，total 与 list 同步刷新。 （`src/views/guest/company/companyList.vue#L383-L387`, `src/views/guest/company/companyList.vue#L330-L337`）

### 按单位名称关键字搜索（`flow_search_by_keyword`）
- **触发入口**：`「请输入单位名称搜索」输入框` / `@input="_search"`（`src/views/guest/company/companyList.vue#L17-L18`）
- **前置条件**：输入框 maxlength="20"、clearable；this._search 是由 debounce 包装的函数（默认 300ms 防抖），连续输入会被合并
  1. 条件：无条件（防抖等待期内只触发最后一次） → _search 执行 function(){ this.page = 1; this.getCompanyListRequest() }：先重置页码，再以 keyword = this.keyword 作为 query 参数重新请求列表。（`callId`: guest__companyList__c003__getCompanyList） → 结果：列表按单位名称模糊过滤后回到第 1 页展示，顶部「数量」随之更新。 （`src/views/guest/company/companyList.vue#L350-L353`, `src/views/guest/company/companyList.vue#L17-L18`, `src/common/index.js#L122-L124`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页条（total, sizes, prev, pager, next）` / `@current-change="getCompanyListRequest" / @size-change="_search"`（`src/views/guest/company/companyList.vue#L96-L98`）
- **前置条件**：page-sizes 取自全局混入 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]）
  1. 条件：点击页码/上一页/下一页（current-change）时 → :current-page.sync 先把新页码写回 this.page，随后以该 page 调用 getCompanyListRequest() 请求对应页数据。（`callId`: guest__companyList__c003__getCompanyList） → 结果：表格切换到目标页，序号列按 page 与 size 计算连续序号。 （`src/views/guest/company/companyList.vue#L96-L98`, `src/views/guest/company/companyList.vue#L330-L348`）
  2. 条件：切换每页条数（size-change）时 → :page-size.sync 更新 this.size 后触发 _search：防抖结束时把 this.page 置为 1 并重新请求，避免停留在超出范围的页码。（`callId`: guest__companyList__c003__getCompanyList） → 结果：以新 size 从第 1 页重新加载列表。 （`src/views/guest/company/companyList.vue#L96-L98`, `src/views/guest/company/companyList.vue#L350-L353`）

### 新增单位（跳转单位编辑页）（`flow_add_company`）
- **触发入口**：`「添加」按钮` / `@click="updateCompany()"`（`src/views/guest/company/companyList.vue#L20`）
- **前置条件**：v-perm="'companyList.edit'"：当前协会 buttonPermission 含该键，否则按钮 display:none 不可点击
  1. 条件：无条件 → updateCompany() 以默认空对象入参调用（row = {}），因 row.companyId 为空，push 时 query 为 {}，即跳转 /guest/companyUpdate 新增模式。 → 结果：离开本页进入单位编辑页，不携带 companyId 表示新增。 （`src/views/guest/company/companyList.vue#L20`, `src/views/guest/company/companyList.vue#L355-L360`）

### 编辑指定单位（跳转单位编辑页）（`flow_edit_company`）
- **触发入口**：`行内「编辑」按钮` / `@click="updateCompany(scope.row)"`（`src/views/guest/company/companyList.vue#L81`）
- **前置条件**：v-perm="'companyList.edit'"：无该按钮权限时按钮 display:none
  1. 条件：无条件 → updateCompany(scope.row) 因 row.companyId 非空，push /guest/companyUpdate 并携带 query {companyId: row.companyId}。 → 结果：进入单位编辑页并加载该单位详情。 （`src/views/guest/company/companyList.vue#L81`, `src/views/guest/company/companyList.vue#L355-L360`）

### 删除单位（`flow_delete_company`）
- **触发入口**：`行内「删除」按钮` / `@click="delCompany(scope.row)"`（`src/views/guest/company/companyList.vue#L90`）
- **前置条件**：v-perm="'companyList.delete'"：无该按钮权限时按钮 display:none；弹出 $confirm('此操作将删除该单位, 是否继续?', '提示') 二次确认，点「确定」才发请求
  1. 条件：用户在二次确认弹窗点击「确定」后 → delCompany(row) 先组装 params = {companyId: row.companyId, shId: this.$getShId()}，$confirm 的 then 分支中调用 deleteCompany(params)。（`callId`: guest__companyList__c004__deleteCompany） → 结果：res.errno === 0 时重新调用 getCompanyListRequest() 刷新列表并 $message.success('删除成功！')；否则 $message.warning(res.errmsg)。 （`src/views/guest/company/companyList.vue#L90`, `src/views/guest/company/companyList.vue#L362-L381`）

### 行内重置单位密码（`flow_reset_company_pwd`）
- **触发入口**：`行内「重置密码」按钮` / `@click="setCompanyPwd('resetPwd',scope.row)"`（`src/views/guest/company/companyList.vue#L89`）
- **前置条件**：密码需通过前端校验：长度 8~16 位，且大写/小写/数字/特殊字符四类中 typeCount >= 2；重置密码需要传入行数据的 companyId
  1. 条件：无条件 → setCompanyPwd('resetPwd', row) 清空 companyPwdVal、把 setPwdType 置为 'resetPwd'、setPwdCompanyId 置为 row?.companyId || ''，并打开 companyPwdVis 弹窗（字段标题显示「单位密码」）。 → 结果：弹出「设置」密码弹窗，输入框 show-password 且 onCompanyPwdInput 会实时剔除输入中的中文。 （`src/views/guest/company/companyList.vue#L89`, `src/views/guest/company/companyList.vue#L423-L428`, `src/views/guest/company/companyList.vue#L100-L112`）
  2. 条件：点击弹窗「确 定」且 companyPwdVal 非空、validatePassword 通过、setPwdCompanyId 非空 → saveCompanyPwd() 进入 setPwdType === 'resetPwd' 分支，await resetPwd({companyId: this.setPwdCompanyId, pwd: this.companyPwdVal})。（`callId`: guest__companyList__c001__resetPwd） → 结果：按 res.errno === 0 提示成功或告警（$message[errno === 0 ? 'success' : 'warning'](res.errmsg)）；成功时关闭弹窗，不强制刷新列表。 （`src/views/guest/company/companyList.vue#L304-L328`, `src/views/guest/company/companyList.vue#L286-L303`, `src/views/guest/company/companyList.vue#L109`）

### 设置本单位初始密码（更多功能入口）（`flow_set_init_pwd`）
- **触发入口**：`「更多功能 -> 初始密码」下拉项` / `@command="morePage"，command="clickCompanyPwd"`（`src/views/guest/company/companyList.vue#L22-L32`）
- **前置条件**：该下拉项 v-perm="'companyList.initialPassword'"：无该按钮权限时 display:none；走初始密码分支时不带行数据，请求体为 {shId, pwd}
  1. 条件：无条件 → morePage('clickCompanyPwd') 调用 setCompanyPwd('initPwd')（row 为 undefined）：setPwdCompanyId 置空、setPwdType 置为 'initPwd'，打开弹窗（字段标题显示「初始密码」）。 → 结果：弹出同一「设置」密码弹窗，只是文案与后续接口分支不同。 （`src/views/guest/company/companyList.vue#L410-L428`, `src/views/guest/company/companyList.vue#L102`）
  2. 条件：点击「确 定」且密码通过 validatePassword 校验 → saveCompanyPwd() 进入 else 分支，await updateInitPwd({shId: this.$getShId(), pwd: this.companyPwdVal})。（`callId`: guest__companyList__c002__updateInitPwd） → 结果：按 res.errno === 0 提示成功或告警，成功时关闭弹窗；失败保留弹窗供重新输入。 （`src/views/guest/company/companyList.vue#L304-L328`, `src/views/guest/company/companyList.vue#L319-L324`）

### 点击单位名称查看会员/单位详情抽屉（`flow_open_member_or_company_drawer`）
- **触发入口**：`单位名称链接（xhy-link-o）` / `@click="openCompanyDrawer(row)"`（`src/views/guest/company/companyList.vue#L42-L46`）
- **前置条件**：row.companyId 与 row.memberId 均非空，否则只提示「数据有误」不打开抽屉
  1. 条件：row.memberId && !isIdEmpty(row.memberId) 成立 → openCompanyDrawer(row) 先以 if (!row.companyId || !row.memberId) return this.$message.warning('数据有误') 做前置拦截，随后调用全局混入 drawerOpen({type: 'toMember', idObj: {memberId: row.memberId}})。 → 结果：drawerOpen 在 $nextTick 中取 this.$refs.memberDrawer 并调用其 openDrawer(idObj)，打开会员详情抽屉。 （`src/views/guest/company/companyList.vue#L459-L470`, `src/common/mixins/commonMixins.js#L38-L59`, `src/views/guest/company/companyList.vue#L114`）
  2. 条件：仅在 row.memberId 被 isIdEmpty 判为空值时才走 else if (row.companyId) 分支 → 调用 this.$refs.companyDrawer.openDrawer({companyId: row.companyId, companyName: row.companyName || ''}) 打开单位详情抽屉。 → 结果：以单位维度展示单位资料；因第一步已要求 memberId 非空，该分支通常只在 memberId 为占位值时可达。 （`src/views/guest/company/companyList.vue#L459-L470`, `src/views/guest/company/companyList.vue#L115`）

### 点击管理员/服务接待人姓名查看用户抽屉（`flow_open_user_drawer`）
- **触发入口**：`管理员姓名链接、服务接待人姓名链接` / `@click="drawerOpen({type:'toUser',idObj:{userId:...}})"`（`src/views/guest/company/companyList.vue#L61-L77`）
- **前置条件**：目标 userId 非空：commonMixins.drawerOpen 首行对 toUser 分支执行 isIdEmpty(idObj.userId) 判空，空值直接 return
  1. 条件：无条件 → 点击「管理员」列姓名触发 drawerOpen({type: 'toUser', idObj: {userId: row.userId}})，在 $nextTick 中取 this.$refs.userDrawer 并 openDrawer(idObj)。 → 结果：打开用户详情抽屉查看该管理员账号信息。 （`src/views/guest/company/companyList.vue#L61-L67`, `src/common/mixins/commonMixins.js#L38-L59`, `src/views/guest/company/companyList.vue#L113`）
  2. 条件：row.receptionUserName 非空（v-if="row.receptionUserName"） → 点击「服务接待人」列姓名触发 drawerOpen({type: 'toUser', idObj: {userId: row.receptionUserId}})，同样打开 $refs.userDrawer。 → 结果：查看该服务接待人的用户详情；接待人为空时该列只显示「--」不可点击。 （`src/views/guest/company/companyList.vue#L69-L77`, `src/common/mixins/commonMixins.js#L38-L59`）

### 更换单位管理员（`flow_change_company_admin`）
- **触发入口**：`管理员列 🔄 图标（tooltip「更换管理员」）` / `@click.stop="openChangeAdminDialog(row)"`（`src/views/guest/company/companyList.vue#L64-L66`）
- **前置条件**：必须先在「新管理员」远程搜索框中选中一名候选用户，否则 confirmChangeAdmin 直接提示「请选择新管理员」；弹窗仅配置 :close-on-click-modal="false"（点击遮罩不关闭）：源码未关闭 el-dialog 默认的 show-close 与 close-on-press-escape，右上角 × 与 Esc 仍可关闭弹窗，确定/取消并非唯一出口
  1. 条件：无条件 → openChangeAdminDialog(row) 打开「更换管理员」弹窗：changeAdminDialogVisible = true、changeAdminCompanyId = row.companyId，并清空 changeAdminUser / changeAdminSearch / changeAdminOptions。 → 结果：弹窗展示橙色提示「如未找到目标用户，请先前往"个人列表"添加后再操作。」与空候选下拉。 （`src/views/guest/company/companyList.vue#L472-L478`, `src/views/guest/company/companyList.vue#L121-L145`）
  2. 条件：在「新管理员」el-select 中输入关键字（filterable remote，触发 :remote-method） → remoteSearchAdminUser(query)：记录 changeAdminSearch；query 为空时清空候选项并 return，否则 await findMemberUsers({shId, type: 0, withJobName: false, limit: 20, searchText: query})，成功后把结果映射为 {label: `${item.username}（${item.companyName || '无单位'}）${item.mobile}`, value: item.id}。（`callId`: guest__companyList__c006__findMemberUsers） → 结果：下拉候选更新为匹配到的用户；errno !== 0 时候选被清空。 （`src/views/guest/company/companyList.vue#L479-L500`, `src/views/guest/company/companyList.vue#L127-L138`）
  3. 条件：点击弹窗「确 定」且 changeAdminUser 非空 → confirmChangeAdmin()：置 changeAdminLoading = true 后 await changeCompanyAdmin({companyId: this.changeAdminCompanyId, userId: this.changeAdminUser, shId: this.$getShId()})。（`callId`: guest__companyList__c007__changeCompanyAdmin） → 结果：按 res.errno === 0 提示成功或告警；成功时关闭弹窗并 getCompanyListRequest() 刷新列表；finally 中复位 changeAdminLoading。 （`src/views/guest/company/companyList.vue#L501-L518`, `src/views/guest/company/companyList.vue#L143`）

### 设置单位服务接待人（`flow_set_service_reception`）
- **触发入口**：`服务接待人列 🔄 图标（tooltip「设置服务接待人」）` / `@click.stop="openSetReceptionDialog(row)"`（`src/views/guest/company/companyList.vue#L73-L75`）
- **前置条件**：row.companyId 非空，否则只提示「数据有误」；弹窗表格只显示已认证员工（filter item => item.authStatus）
  1. 条件：row.companyId 非空 → openSetReceptionDialog(row) 打开「设置服务接待人」弹窗：记录 setReceptionCompanyId / setReceptionCompanyName，currentReceptionUserId 与 selectedReceptionUserId 均初始化为 row.receptionUserId || ''，清空 receptionStaffList 后 await this.getReceptionStaffList()。 → 结果：弹窗以 v-loading 呈现员工候选表格，当前接待人所在行显示「当前接待人」标签。 （`src/views/guest/company/companyList.vue#L521-L530`, `src/views/guest/company/companyList.vue#L147-L174`）
  2. 条件：setReceptionCompanyId 非空 → getReceptionStaffList() 置 receptionStaffLoading = true 并 await specificCallbookList({shId, id: this.setReceptionCompanyId, pageNum: 1, pageSize: 1000})，返回后仅保留 item.authStatus 为真的员工。（`callId`: guest__companyList__c008__specificCallbookList） → 结果：errno === 401 && errmsg === '没有数据了' 时静默清空候选；其他错误 $message.warning(res.errmsg) 并清空；正常时渲染可选接待人列表。 （`src/views/guest/company/companyList.vue#L533-L558`, `src/views/guest/company/companyList.vue#L152-L174`）
  3. 条件：点击行或单选按钮改变选中人（handleRowClick 写入 selectedReceptionUserId）后点击「确 定」 → confirmSetReception()：若 selectedReceptionUserId === currentReceptionUserId 直接关闭弹窗不发请求；否则先 $confirm 二次确认，再置 setReceptionLoading = true 并 await markReception({userId: this.selectedReceptionUserId || '', companyId: this.setReceptionCompanyId})。（`callId`: guest__companyList__c009__markReception） → 结果：按 res.errno === 0 提示成功或告警；成功时关闭弹窗并 getCompanyListRequest() 刷新接待人列；点「清空接待人」（:label="''"）时 userId 传空串表示清空。 （`src/views/guest/company/companyList.vue#L566-L596`, `src/views/guest/company/companyList.vue#L176-L181`）

### 批量导入单位（单位导入）（`flow_import_companies`）
- **触发入口**：`「更多功能 -> 单位导入」下拉项` / `@command="morePage"，command="clickImport"`（`src/views/guest/company/companyList.vue#L22-L32`）
- **前置条件**：下拉项 v-perm="'companyList.importCompany'"：无该按钮权限时 display:none；adminInfo.isAdmin * 1 >= 2（普通管理员被拦截）
  1. 条件：if (this.adminInfo.isAdmin * 1 < 2) 成立时 → morePage('clickImport') 直接 return this.$message.warning('您的权限不足，不能进行用户导入！')，不调用导入组件。 → 结果：普通管理员看不到导入弹窗，仅收到权限不足提示。 （`src/views/guest/company/companyList.vue#L410-L415`, `src/views/guest/company/companyList.vue#L253`）
  2. 条件：adminInfo.isAdmin * 1 >= 2 时 → 调用 this.$refs['company-import'].clickImport()：member-import 组件在 importType === 'companyImport' 分支把 practitionerCompanyId 置为 '0' 并置 importVis = true，打开导入弹窗（含模板下载、文件上传与结果反馈）。 → 结果：导入成功后组件 $emit('importSuccess')，父组件绑定的 @importSuccess="_search" 触发防抖刷新，列表回第 1 页。 （`src/views/guest/company/companyList.vue#L117-L119`, `src/views/guest/company/companyList.vue#L413-L415`, `src/components/memberImport/memberImport.vue#L759-L788`）

### 导出单位列表并跳转导出任务页（`flow_export_companies`）
- **触发入口**：`「更多功能 -> 单位导出」下拉项` / `@command="morePage"，command="clickExport"`（`src/views/guest/company/companyList.vue#L22-L32`）
- **前置条件**：导出条件跟随当前筛选：fieldValue 与 keyword 取自页面当前值，exportTitle 固定「单位列表导出」
  1. 条件：无条件 → morePage('clickExport') 调用 clickExport()：组装 {shId, fieldValue, keyword, exportTitle: '单位列表导出'}，先以 duration: 0 弹出 $notify「文件正在导出中.....」，随后调用 companyExcelList(params) 提交异步导出任务。（`callId`: guest__companyList__c005__companyExcelList） → 结果：导出请求返回 errno !== 0 时提示 res.errmsg 且不跳转；返回 errno === 0 时进入下一步。 （`src/views/guest/company/companyList.vue#L431-L445`）
  2. 条件：companyExcelList 返回 errno === 0 → push 到 /dashboard/exportTaskList（query 为空对象）查看导出任务进度；finally 中通过 $notify.close 关闭「文件正在导出中.....」通知。 → 结果：页面跳转到导出任务列表，等待后台生成文件后可下载。 （`src/views/guest/company/companyList.vue#L444-L456`, `src/views/guest/company/companyList.vue#L446-L449`）

### 进入党支部信息页（`flow_go_company_party`）
- **触发入口**：`顶部「党支部」按钮` / `@click="goCompanyParty"`（`src/views/guest/company/companyList.vue#L21`）
- **前置条件**：v-if="isShowCompanyParty()"：rolePath.some(item => item.children.some(child => child.path === '/guest/companyParty')) 为真才显示
  1. 条件：无条件 → goCompanyParty() 执行 this.$router.push({path: '/guest/companyParty'})，不带 query。 → 结果：离开单位列表进入党支部信息列表页。 （`src/views/guest/company/companyList.vue#L21`, `src/views/guest/company/companyList.vue#L274-L278`, `src/views/guest/company/companyList.vue#L258-L262`）

### 查看单位员工列表（`flow_go_staff_list`）
- **触发入口**：`行内「员工」按钮 / 未认证人数角标` / `@click="goStaffList(scope.row)"`（`src/views/guest/company/companyList.vue#L82-L87`）
- **前置条件**：row.companyId 非空，否则 goStaffList 直接 return；未认证角标仅在 scope.row.uncertifiedCount > 0 时渲染
  1. 条件：无条件 → goStaffList(row)：先 if (!row.companyId) return；再取 memberId = row.identityList[0]?.subjectId || ''，push /guest/staffList 并携带 query {id: row.companyId, memberId, companyName: row.companyName}。 → 结果：进入员工列表页并携带单位与会员身份上下文。 （`src/views/guest/company/companyList.vue#L83`, `src/views/guest/company/companyList.vue#L389-L398`）
  2. 条件：scope.row.uncertifiedCount > 0 时点击橙色角标（@click.stop） → 角标 span 同样绑定 goStaffList(scope.row)，跳转参数与「员工」按钮一致。 → 结果：同样进入员工列表，用于排查未认证员工。 （`src/views/guest/company/companyList.vue#L84-L86`, `src/views/guest/company/companyList.vue#L389-L398`）

### 查看单位从业人员（`flow_go_practitioner_list`）
- **触发入口**：`行内「从业人员」按钮` / `@click="goPractitionerList(scope.row)"`（`src/views/guest/company/companyList.vue#L88`）
- **前置条件**：v-if="isShowPractitioner()"：rolePath 中 /guest 下存在 '/guest/practitionerList' 才显示；row.companyId 非空，否则 goPractitionerList 直接 return
  1. 条件：无条件 → goPractitionerList(row)：先 if (!row.companyId) return；再 push /guest/companyPractitionerWrapper 并携带 query {companyId: row.companyId, companyName: row.companyName}。 → 结果：进入单位从业人员页，顶部展示「单位名称：<companyName>」并由内嵌 practitioner-list 展示该单位从业人员。 （`src/views/guest/company/companyList.vue#L88`, `src/views/guest/company/companyList.vue#L400-L407`, `src/views/guest/company/companyList.vue#L264-L273`）

### 跳转单位字段配置（`flow_go_field_integration`）
- **触发入口**：`「更多功能 -> 单位字段」下拉项` / `@command="morePage"，command="goFieldSet"`（`src/views/guest/company/companyList.vue#L30`）
- **前置条件**：该下拉项使用 v-permission="3"：getCurrentAdminLevel() < 3 时指令在 inserted 阶段把节点从 DOM 移除，入口不可达
  1. 条件：无条件（仅超管级别可见可点） → morePage('goFieldSet') 执行 this.$router.push({path: '/form/fieldIntegration', query: {tab: 'company'}}) 进入单位字段配置页。 → 结果：跳转到字段集成页并默认定位单位（tab=company）字段配置。 （`src/views/guest/company/companyList.vue#L30`, `src/views/guest/company/companyList.vue#L410-L421`, `src/common/vueUtils.js#L65-L84`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__companyList__c001__resetPwd` | 确 定 | `POST /admin/user/manage/company/resetPwd` | `28c2b0c0b30cc8208dde691f1780dd5b63afd5eef2b48a7c7c8f7d667b35e4d4` | if (!this.validatePassword(this.companyPwdVal)) { return this.$message.warning(this.passwordMsg); } ; if (this.setPwdType === 'resetPwd') | `src/views/guest/company/companyList.vue#L315-L318` |
| `guest__companyList__c002__updateInitPwd` | 确 定 | `POST /admin/user/manage/company/updateInitPwd` | `377a33a2dd54c8d1ed36a6ba252a035cce4c0906e3b8c9ee0f5c5c3e1c1fb0a2` | if (!this.validatePassword(this.companyPwdVal)) { return this.$message.warning(this.passwordMsg); } ; else of if (this.setPwdType === 'resetPwd') | `src/views/guest/company/companyList.vue#L320-L323` |
| `guest__companyList__c003__getCompanyList` | getCompanyListRequest | `GET /admin/user/manage/getCompanyList` | `edf829adf48ab19ac910063c25cfd5fdd29d791f6b4f6395d84b462d46ab7679` | - | `src/views/guest/company/companyList.vue#L339` |
| `guest__companyList__c004__deleteCompany` | 删除 | `POST /admin/user/manage/deleteCompany` | `8f547f0a83f404aec49ff249b04ff85d486b9442f1ca0def96722c4062ea1f49` | - | `src/views/guest/company/companyList.vue#L372` |
| `guest__companyList__c005__companyExcelList` | clickExport | `GET /admin/user/manage/exportCompanyList` | `5d2a3cbaa4477145b767a6c13b3922e1fa16c9b19069e68e152103fe11fb11e4` | - | `src/views/guest/company/companyList.vue#L444` |
| `guest__companyList__c006__findMemberUsers` | remoteSearchAdminUser | `GET /admin/user/findMemberUsers` | `bbaba618a714c9db3ecc49957b58dd609a3d9b58f8efd5611dc13115b96fe2af` | if (!query) { this.changeAdminOptions = []; return; } | `src/views/guest/company/companyList.vue#L485-L491` |
| `guest__companyList__c007__changeCompanyAdmin` | 确 定 | `POST /admin/user/manage/changeCompanyAdmin` | `e0233e5689e7d3e0c6e8ec4f123446dfe32a9da4151d2933728a791ca234abda` | if (!this.changeAdminUser) return this.$message.warning('请选择新管理员'); | `src/views/guest/company/companyList.vue#L505-L509` |
| `guest__companyList__c008__specificCallbookList` | getReceptionStaffList | `GET /admin/user/staffList/{*}` | `57ddff62e5cd44e264ca160b57fb7819569d3ef7363234a30af65adb570cfab2` | if (!this.setReceptionCompanyId) return; | `src/views/guest/company/companyList.vue#L537-L542` |
| `guest__companyList__c009__markReception` | 确 定 | `POST /admin/user/manage/markReception` | `59f6804a1ebe3f8d80cfcc042e7ff0465533d0edc856bf8f23c9d828e56520c3` | - | `src/views/guest/company/companyList.vue#L582-L585` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `guest__companyList__c003__getCompanyList` | `data.total` | `total` | 是 | - | `src/views/guest/company/companyList.vue#L345` |
| `guest__companyList__c003__getCompanyList` | `data.list` | `list` | 是 | - | `src/views/guest/company/companyList.vue#L346` |
| `guest__companyList__c008__specificCallbookList` | `data.list` | `list` | 是 | - | `src/views/guest/company/companyList.vue#L554` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyDrawer__companyDrawer`（`src/components/xhyDrawer/companyDrawer.vue`，确定性：`conditional`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
- **调用全局抽屉**：`toMember` -> `comp__components__xhyDrawer__memberDrawer`
- **跨页跳转**：
  - `push` → `guest__companyParty`（参数：无，`src/views/guest/company/companyList.vue#L275-L277`）
  - `push` → `guest__companyUpdate`（参数：无，`src/views/guest/company/companyList.vue#L356-L359`）
  - `push` → `guest__staffList`（参数：id, memberId, companyName，`src/views/guest/company/companyList.vue#L394-L397`）
  - `push` → `guest__companyPractitionerWrapper`（参数：companyId, companyName，`src/views/guest/company/companyList.vue#L403-L406`）
  - `push` → `form__fieldIntegration`（参数：tab，`src/views/guest/company/companyList.vue#L419`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/guest/company/companyList.vue#L446-L449`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__memberImport__memberImport`：挂载共享导入组件（importType="companyImport"），由「更多功能 -> 单位导入」经 $refs['company-import'].clickImport() 打开弹窗；导入成功后 $emit('importSuccess')，父组件以 @importSuccess="_search" 刷新列表。（`src/views/guest/company/companyList.vue#L117-L119`, `src/components/memberImport/memberImport.vue#L759-L788`）
- **[shared_component_open]** `comp__components__xhyDrawer__companyDrawer`：挂载共享单位详情抽屉 company-drawer，点击单位名称且 memberId 被 isIdEmpty 判空时由 $refs.companyDrawer.openDrawer({companyId, companyName}) 打开。（`src/views/guest/company/companyList.vue#L115`, `src/views/guest/company/companyList.vue#L463-L469`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer（drawerType=toMember）`：全局抽屉：<member-drawer ref="memberDrawer"> 由全局混入 commonMixins.drawerOpen({type:'toMember', idObj:{memberId}}) 在 $nextTick 后调用 openDrawer 打开会员详情。（`src/views/guest/company/companyList.vue#L114`, `src/views/guest/company/companyList.vue#L462`, `src/common/mixins/commonMixins.js#L38-L59`）
- **[vuex_write]** `Vuex:pageCommonState[/guest/companyList]`：pageStateMixin 的 beforeDestroy 把 needSetDataKeyMixin 指定的 page / size / keyword / fieldValue 组装为对象，调用本地方法 setPageStateToVuexMixin（内部以 commit('PAGE_COMMON_STATE', [currentRouteName, {...old, ...pageStateObj}]) 落库），供下次进入回填。（`src/common/pageStateMixin.js#L22-L39`, `src/views/guest/company/companyList.vue#L247`）
- **[file_export]** `/admin/user/manage/exportCompanyList`：「单位导出」先 popup 一个 duration: 0 的「文件正在导出中.....」通知，并发起异步导出任务；请求结束（finally）时关闭该通知，成功后跳转导出任务列表。（`src/views/guest/company/companyList.vue#L431-L457`）
- **[route_navigation]** `constant__dashboard__exportTaskList（/dashboard/exportTaskList）`：导出任务提交成功后 push /dashboard/exportTaskList（query 为空对象），由导出任务列表承接进度与下载。（`src/views/guest/company/companyList.vue#L446-L449`）

- **边界/异常**：/admin/user/manage/getCompanyList 返回 res.errno !== 0 → this.loading 置 false 并 return this.$message.warning(res.errmsg)，list 与 total 保持上一次的值（首屏则保持空数组与 0）。（`src/views/guest/company/companyList.vue#L338-L348`）
- **边界/异常**：密码弹窗点击「确 定」时 companyPwdVal 为空，或 validatePassword 不通过（长度 < 8 或 > 16，或大写/小写/数字/特殊字符命中数 typeCount < 2） → companyPwdVal 为空时提示「您还没有输入单位密码/初始密码」；格式不通过时提示固定文案 passwordMsg（密码长度在8-16位之间，且必须包含大写字母、小写字母、数字、特殊字符其中至少两项），两种情况都不发请求。（`src/views/guest/company/companyList.vue#L304-L310`, `src/views/guest/company/companyList.vue#L233`, `src/views/guest/company/companyList.vue#L286-L303`）
- **边界/异常**：重置密码分支下 this.setPwdCompanyId 为空 → return this.$message.warning('操作有误，请联系秘书处！')，不调用 resetPwd；初始密码分支则不需要 companyId，仅提交 {shId, pwd}。（`src/views/guest/company/companyList.vue#L313-L324`）
- **边界/异常**：点击单位名称时 row.companyId 或 row.memberId 缺失 → openCompanyDrawer 立即 return this.$message.warning('数据有误')，不打开会员抽屉也不打开单位抽屉。（`src/views/guest/company/companyList.vue#L459-L461`）
- **边界/异常**：openCompanyDrawer 中的 else if (row.companyId) 分支 → 该分支位于 isIdEmpty(row.memberId) 为真的前提之后，而前置守卫已要求 memberId 非空，只有 memberId 为占位值（被 XhyUtils.isIdEmpty 判空）时才会走到 company-drawer，否则一律走 toMember 全局抽屉。（`src/views/guest/company/companyList.vue#L459-L470`, `src/common/index.js#L141-L144`）
- **边界/异常**：更换管理员弹窗搜索框清空（query 为空字符串）或未选择新管理员就点「确 定」 → remoteSearchAdminUser 对空 query 直接清空 changeAdminOptions 并 return（不发请求）；confirmChangeAdmin 未选中时 return this.$message.warning('请选择新管理员')，不调用 changeCompanyAdmin。（`src/views/guest/company/companyList.vue#L479-L483`, `src/views/guest/company/companyList.vue#L501-L503`）
- **边界/异常**：/admin/user/staffList/{id} 返回 errno === 401 且 errmsg === '没有数据了'，或返回其他错误 → 前者静默把 receptionStaffList 置空（无可用接待人）；后者 $message.warning(res.errmsg) 并把 receptionStaffList 置空；finally 中复位 receptionStaffLoading。（`src/views/guest/company/companyList.vue#L543-L557`）
- **边界/异常**：设置服务接待人时选中的 selectedReceptionUserId 与 currentReceptionUserId 完全相同 → confirmSetReception 直接关闭弹窗 return，不弹二次确认、不调用 /admin/user/manage/markReception。（`src/views/guest/company/companyList.vue#L566-L571`）
- **边界/异常**：普通管理员（adminInfo.isAdmin * 1 < 2）点击「更多功能 -> 单位导入」 → 仅提示「您的权限不足，不能进行用户导入！」，不调用 member-import 的 clickImport，导入弹窗不会出现。（`src/views/guest/company/companyList.vue#L413-L415`）
- **边界/异常**：删除单位时在 $confirm 中点击「取消」 → delCompany 只挂了 .then 分支没有 catch，取消后既不发送 deleteCompany 请求也不提示，仅产生一次未处理的 Promise rejection（无用户可见反馈）。（`src/views/guest/company/companyList.vue#L362-L381`）
- **边界/异常**：「更多功能 -> 单位字段」在当前管理员级别 getCurrentAdminLevel() < 3 时 → v-permission 指令在 inserted 阶段直接 el.parentNode.removeChild(el)，该菜单项不在 DOM 中，morePage('goFieldSet') 无入口（不可达）。（`src/common/vueUtils.js#L65-L84`, `src/views/guest/company/companyList.vue#L30`）
- **边界/异常**：关键字输入连续变化 → 由于 _search 由 debounce 包装（默认 300ms），只以最后一次输入值请求一次，避免逐字符打字打爆接口。（`src/common/index.js#L122-L124`, `src/views/guest/company/companyList.vue#L350-L353`）
- **边界/异常**：行数据缺少 identityList 字段（模板「身份」列自身按 identityList && identityList.length 做了空值兜底，说明该字段可能缺失）时，点击行内「员工」按钮或未认证人数角标 → goStaffList 只拦截 !row.companyId，随后直接取 row.identityList[0]?.subjectId：identityList 为 null/undefined 时访问 [0] 抛 TypeError，跳转不会发生且无用户提示；identityList 为空数组时可正常以 memberId = '' 跳转。（`src/views/guest/company/companyList.vue#L389-L398`, `src/views/guest/company/companyList.vue#L49-L59`）
- **边界/异常**：接口发生网络/HTTP 层失败（axios 拦截器 reject，非业务 errno），或服务接待人二次确认被取消时 → 本页 api 封装均为 http.get/http.post（非 http.resFn）：业务 errno !== 0 会正常 resolve 并由各方法自行提示，网络层失败则 reject，且多数 await/链式调用未接 catch——getCompanyListRequest 的 this.loading 停在 true（表格 v-loading 遮罩常驻）；saveCompanyPwd、remoteSearchAdminUser、confirmChangeAdmin、getReceptionStaffList（进而 openSetReceptionDialog）的 await 链抛出未捕获 rejection（confirmChangeAdmin 的 finally 仍复位 changeAdminLoading，getReceptionStaffList 的 finally 仍复位 receptionStaffLoading）；clickExport 的 companyExcelList 链无 catch，但 finally 仍会关闭「文件正在导出中.....」通知。此外 confirmSetReception 的 await this.$confirm 位于 try 之外，用户取消二次确认产生的 rejection 不会被下方标着「用户取消确认」的 catch 吞掉（该 catch 只覆盖 try 内 markReception 之后的代码），属未捕获 rejection。上述网络失败在页面层均无额外提示，仅由全局 axios 拦截器统一提示「后台不能连接，请检查网络或联系协会易系统管理员」（401/556 状态改走登录过期清理）。（`src/views/guest/company/companyList.vue#L330-L348`, `src/views/guest/company/companyList.vue#L304-L328`, `src/views/guest/company/companyList.vue#L479-L500`, `src/views/guest/company/companyList.vue#L501-L518`, `src/views/guest/company/companyList.vue#L533-L558`, `src/views/guest/company/companyList.vue#L566-L596`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 member-import（importType="companyImport"，含 12 个导入/模板类接口调用点）与全局抽屉 memberDrawer / userDrawer、单位抽屉 company-drawer 的内部交互与内部接口未在本页切片展开；本页契约只登记页面自身直接发起的 9 条接口。（`src/views/guest/company/companyList.vue#L113-L119`, `src/components/memberImport/memberImport.vue#L759-L788`）
- **[runtime_dependent]**（`refId=None`）：openCompanyDrawer 中「打开会员抽屉还是单位抽屉」取决于运行时 isIdEmpty(row.memberId)（XhyUtils 内置判定，未在本仓库 src 内展开），因此该分支归属需结合真实 row.memberId 取值判断。（`src/views/guest/company/companyList.vue#L459-L470`, `src/common/index.js#L141-L144`）
- **[other]**（`refId=None`）：「党支部」「从业人员」两个入口的可见性依赖 Vuex getter rolePath（后端下发的角色路由树），本页只读取该 getter 做 isShowCompanyParty() / isShowPractitioner() 判定，具体返回值由协会菜单配置决定。（`src/views/guest/company/companyList.vue#L252-L273`）
