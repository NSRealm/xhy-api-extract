# `/user/OrgSetting` — 会员管理 > 会员大会

- **`pageId`**：`user__OrgSetting` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/organization/orgSetting.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1124-L1133`

## 一、页面概览

该页面为「会员管理 / 会员大会」（`/user/OrgSetting`），左侧菜单显隐受后端 `res.path` 控制，路由守卫不按后端菜单 `res.path` 拦截 URL 直达且无超管级别拦截。其入口组件 `orgSetting.vue` 为多模式复用页，依据 `$route.name` 自动切换「会员大会（`OrgSetting`）」「理事会（`councilSetting`）」与「分支机构（`orgBranchList`）」三种视图：在 `/user/OrgSetting` 下默认进入会员大会模式，加载并拖拽排序（`DraggedSvg`）会员大会组织架构（`GET /admin/organization/list`），支持新增/编辑跳转 `/user/OrgModify`（`user__OrgModify`）与删除（`POST /admin/organization/{*}/delete`）；组件内同时完整实现了理事会届期查询/详情弹窗/历届成员导入（`POST /admin/organization/importSessionMembers`）、分支机构换届状态切换与二维码生成（`GET /admin/sms/getWxCode`、`GET /admin/chamber_branch/committeeHomeCode`），以及跳转 `/user/sessionSet`（`user__sessionSet`）、`/org/branchDetail`（`org__branchDetail`）、`/org/offerManage`（`org__offerManage`）和 `/org/memberOfferList`（`org__memberOfferList`）的业务流转。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 会员大会」（`/user/OrgSetting`），当后端返回的菜单路径包含 `/user/OrgSetting` 时在左侧导航栏可见，点击进入。
- **URL 参数**：`sessionId`（可选，理事会模式下在 `loadCouncilSessions` 中读取，用于按 URL 指定默认选中的届期 ID）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/OrgSetting`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`（带有 `meta.openbar: true`），由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/user/OrgSetting` 动态决定左侧菜单显隐。
- 无 `permission.js` 硬编码隐藏覆盖，未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面视图按计算属性 `pageMode`（基于 `$route.name`）划分：`councilSetting` 显示理事会区、`orgBranchList` 显示分支机构区、其余（包括 `/user/OrgSetting`）显示会员大会区（`showMemberAssembly`）。
- 会员大会区的分支机构筛选下拉仅在 `!branchIdMixin && haveBranch && $independentBranch` 时渲染；「添加组织」与行内「编辑」按钮受 `v-perm="'orgSetting.edit'"` 控制，行内「删除」按钮未挂 `v-perm`。
- 理事会区的「添加机构」与行内「设置」按钮受 `v-perm="'orgSetting.edit'"` 控制；行内「删除」按钮仅在 `canDeleteCouncilOrg(scope.row)`（`orgName` 不属于 `['理事会', '监事会']`）时显示。
- 分支机构区的「分支机构设置」按钮仅在 `!branchIdMixin`（总会视角）时显示；表格行操作区与候选人数量链接仅在 `canOperateBranch(row)`（总会或 `Number(row.id) === Number(branchIdMixin)`）时可操作。
- 分支机构行内「任职管理」「•••」下拉菜单仅在 `!isBranchOffline(row)`（`Number(row.upline) !== 0`）时渲染；「准备换届」在 `!isBranchOffline(row) && !isBranchChanging(row)` 时显示，「取消换届」在 `!isBranchOffline(row) && isBranchChanging(row)`（`Number(row.changeoverStatus) === 1`）时显示；「主页码」菜单项仅在 `Number(row.branchType) === 2`（专委会）时显示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 10 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[mounted]** 条件：当 `pageMode === 'member'`（即 `/user/OrgSetting` 默认模式）时 → 将 `activeTab` 设为 `pageMode` 并执行 `onTabClick()` -> `loadMemberList()`，携带 `shId`、`jobType=1`、`branchId` 调用 `organizationList` 拉取会员大会组织列表；同时在 `$nextTick` 中调用 `initializeMemberSortable()` 为 `MemberTable` 绑定拖拽排序（展示 `DraggedSvg` 图标，拖拽后调用 `updateOrganizationSort`）。（覆盖 `callId`: user__OrgSetting__c012__organizationList）；结果：填充 `memberOrgList` 与 `memberCount`，并启用表格行拖拽排序能力。 （证据：`src/views/member/organization/orgSetting.vue#L125-L129`, `src/views/member/organization/orgSetting.vue#L333-L340`, `src/views/member/organization/orgSetting.vue#L361-L369`, `src/views/member/organization/orgSetting.vue#L709-L733`）
2. **[mounted]** 条件：当组件复用在 `pageMode === 'council'`（`$route.name === 'councilSetting'`）或 `$route.name` 切换至该模式时 → 执行 `loadCouncilSessions()` 携带 `shId` 与 `branchId=0` 调用 `organizationSessions` 拉取理事会届期列表，根据路由 `query.sessionId` 或后端 `current === true` 确定默认选中届期，随后自动执行 `loadCouncilList()` 调用 `organizationList`（`jobType=2, branchId=0`）。（覆盖 `callId`: user__OrgSetting__c001__organizationSessions, user__OrgSetting__c002__organizationList）；结果：填充届期下拉列表 `councilSessions` 与理事会机构列表 `councilOrgList`。 （证据：`src/views/member/organization/orgSetting.vue#L326-L335`, `src/views/member/organization/orgSetting.vue#L371-L411`）
3. **[mounted]** 条件：当组件复用在 `pageMode === 'branch'`（`$route.name === 'orgBranchList'`）或 `$route.name` 切换至该模式时 → 执行 `loadBranchList()`，携带 `shId`、`keyword`、`page`、`size` 及可选 `branchType` 调用 `organizationBranchList` 分页加载分支机构列表。（覆盖 `callId`: user__OrgSetting__c004__organizationBranchList）；结果：更新 `branchList`（`data.list`）与 `branchTotal`（`data.total`）。 （证据：`src/views/member/organization/orgSetting.vue#L333-L335`, `src/views/member/organization/orgSetting.vue#L465-L483`）
4. **[activated]** 条件：当页面被 `keep-alive` 重新激活时 → 同步 `activeTab = pageMode`，并依据当前 `pageMode` 重新调用 `loadCouncilSessions()`、`loadBranchList()` 或 `loadMemberList()` 刷新数据（路由配置中 `/user/OrgSetting` 当前 `keepAlive=false`）。（覆盖 `callId`: user__OrgSetting__c001__organizationSessions, user__OrgSetting__c004__organizationBranchList, user__OrgSetting__c012__organizationList）；结果：从编辑页或历届页返回后同步最新组织数据。 （证据：`src/views/member/organization/orgSetting.vue#L342-L351`）

## 四、用户核心交互流

### 会员大会模式：筛选分支机构、增删改组织及拖拽排序（`member_assembly_org_crud_and_sort`）
- **触发入口**：`请选择分支机构下拉框 / 添加组织 / 编辑 / 删除 / 拖拽手柄（DraggedSvg）` / `@change="loadMemberList" / @click="addMemberOrg" / @click="editMemberOrg(scope.row)" / @click="deleteMemberOrg(scope.row)" / initializeMemberSortable`（`src/views/member/organization/orgSetting.vue#L115-L138`, `src/views/member/organization/orgSetting.vue#L709-L754`）
- **前置条件**：当前处于会员大会模式（`showMemberAssembly === true`）。；「添加组织」「编辑」需具备 `orgSetting.edit` 权限；分支机构下拉仅在 `!branchIdMixin && haveBranch && $independentBranch` 时可见。
  1. 条件：切换分支机构下拉选项时 → 调用 `loadMemberList()` 携带 `jobType=1` 与选中的 `memberBranchId` 请求 `organizationList`。（`callId`: user__OrgSetting__c012__organizationList） → 结果：刷新当前分会/总会下的会员大会组织列表与总数。 （`src/views/member/organization/orgSetting.vue#L115-L121`, `src/views/member/organization/orgSetting.vue#L720-L733`）
  2. 条件：点击「添加组织」或行内「编辑」时 → 调用 `this.$router.push` 跳转至 `/user/OrgModify`（新增传 `jobType: 1, branchId: memberBranchId`，编辑传 `id: row.id, jobType: 1`）。 → 结果：进入组织架构编辑页。 （`src/views/member/organization/orgSetting.vue#L735-L747`）
  3. 条件：点击行内「删除」并在确认弹窗中点击确定后 → 执行 `deleteMemberOrg(row)`，先弹出 `$confirm` 二次确认，再携带 `id` 与 `shId` 调用 `organizationDelete` 删除架构，成功后重新执行 `loadMemberList()`。（`callId`: user__OrgSetting__c013__organizationDelete, user__OrgSetting__c012__organizationList） → 结果：提示「删除成功」并刷新会员大会组织列表。 （`src/views/member/organization/orgSetting.vue#L749-L754`）
  4. 条件：拖动表格行左侧 `DraggedSvg` 排序手柄松手后 → 由 `initDraggableUtil` 触发 `updateOrganizationSort`（`POST /admin/organization/move`），回调中执行 `loadMemberList()` 刷新顺序。（`callId`: user__OrgSetting__c012__organizationList） → 结果：持久化更新组织排序并刷新表格。 （`src/views/member/organization/orgSetting.vue#L127-L129`, `src/views/member/organization/orgSetting.vue#L709-L718`, `src/api/sortOrder.js#L23-L25`）

### 理事会模式：切换届期、增改删机构与进入历届设置（`council_mode_manage_and_delete`）
- **触发入口**：`按届查看下拉框 / 历届 / 添加机构 / 设置 / 删除` / `@change="loadCouncilList" / @click="goSessionSet('理事会', 0)" / @click="addCouncilOrg" / @click="editCouncilOrg(scope.row)" / @click="deleteCouncilOrg(scope.row)"`（`src/views/member/organization/orgSetting.vue#L7-L28`）
- **前置条件**：处于理事会模式（`pageMode === 'council'`）。；「删除」按钮仅对非「理事会」「监事会」的机构可见；「添加机构」「设置」需 `orgSetting.edit` 权限。
  1. 条件：切换「按届查看」下拉框时 → 调用 `loadCouncilList()` 携带 `shId`、`branchId=0`、`jobType=2` 请求 `organizationList`。（`callId`: user__OrgSetting__c002__organizationList） → 结果：刷新理事会机构表格并同步显示选中届期的起止时间。 （`src/views/member/organization/orgSetting.vue#L7-L13`, `src/views/member/organization/orgSetting.vue#L400-L411`）
  2. 条件：点击「历届」「添加机构」或「设置」时 → 「历届」跳转至 `/user/sessionSet`（`mode: 'org', orgName: '理事会', branchId: 0`）；「添加机构」/「设置」跳转至 `/user/OrgModify`（`jobType: 2`）。 → 结果：跳转至历届设置页或机构编辑页。 （`src/views/member/organization/orgSetting.vue#L417-L423`, `src/views/member/organization/orgSetting.vue#L432-L437`）
  3. 条件：点击行内「删除」并在确认弹窗点击确定后 → 调用 `organizationDelete({ id: row.id, shId })` 删除该理事会机构，成功后重新调用 `loadCouncilList()`。（`callId`: user__OrgSetting__c003__organizationDelete, user__OrgSetting__c002__organizationList） → 结果：提示「删除成功」并刷新理事会机构列表。 （`src/views/member/organization/orgSetting.vue#L425-L430`）

### 理事会模式：查看任职成员详情与批量导入历届名单（`council_detail_and_import_members`）
- **触发入口**：`详情 / 历届 / 导入名单 / 下载模板 / 开始导入` / `@click="showOrgDetail(scope.row, 0)" / @click="triggerImportMember" / @click="downloadImportTemp" / @click="startingImport()"`（`src/views/member/organization/orgSetting.vue#L24`, `src/views/member/organization/orgSetting.vue#L143-L202`）
- **前置条件**：处于理事会模式点击行内「详情」。；导入名单需选中有效 `detailSessionId` 且通过上传控件选取 `.xls/.xlsx` 文件。
  1. 条件：仅在 `branchId === 0 && isCurrentCouncilSession`（当前届）成立时 → 执行 `showOrgDetail` 直接跳转 `/org/memberOfferList` 并传入 `orgId: row.id, orgType: 'chamber'`。 → 结果：跳转至任职成员列表页并按当前机构筛选。 （`src/views/member/organization/orgSetting.vue#L600-L608`）
  2. 条件：当非当前届（打开「任职成员」弹窗 `detailVisible = true`）时 → 调用 `loadDetailSessions()` 请求 `organizationSessions` 加载届期，优先匹配 `councilSessionId` 或取末项作为 `detailSessionId`，随后执行 `loadDetailMembers()` 请求 `organizationSessionMembers` 分页加载该届任职成员（支持弹窗内分页翻页与跳转 `/user/sessionSet`）。（`callId`: user__OrgSetting__c009__organizationSessions, user__OrgSetting__c010__organizationSessionMembers） → 结果：在弹窗表格展示该届任职成员列表与总数。 （`src/views/member/organization/orgSetting.vue#L143-L172`, `src/views/member/organization/orgSetting.vue#L609-L657`）
  3. 条件：点击「导入名单」打开导入弹窗、选择 Excel 文件后点击「开始导入」（校验 `offerImportData.file` 与 `detailSessionId` 均非空） → 支持点击「下载模板」调用 `downloadFileMixin` 下载固定 COS 模板；点击「开始导入」执行 `startingImport()`，调用 `organizationImportSessionMembers` 上传文件导入，成功后关闭导入弹窗并重新调用 `loadDetailMembers()` 刷新成员列表。（`callId`: user__OrgSetting__c011__organizationImportSessionMembers, user__OrgSetting__c010__organizationSessionMembers） → 结果：提示「导入成功」，清空已选文件并刷新任职成员弹窗列表。 （`src/views/member/organization/orgSetting.vue#L176-L202`, `src/views/member/organization/orgSetting.vue#L659-L706`）

### 分支机构模式：筛选分页、换届切换、二维码查看与详情/任职跳转（`branch_mode_filter_changeover_codes_and_nav`）
- **触发入口**：`类型切换 / 搜索机构名称 / 分支机构设置 / 详情 / 任职管理 / 历届 / 准备换届 / 取消换届 / •••（任职申请码、主页码）` / `@change="onBranchTypeFilterChange" / @input="onBranchKeywordInput" / @click="prepareChangeover(row)" / @click="cancelChangeover(row)" / @command="cmd => onMoreCommand(cmd, row)"`（`src/views/member/organization/orgSetting.vue#L37-L108`）
- **前置条件**：处于分支机构模式（`pageMode === 'branch'`）。；行内操作受 `canOperateBranch(row)` 与 `!isBranchOffline(row)` 控制。
  1. 条件：切换机构类型（全部/`2=专委会`/`4=服务中心`）、输入防抖搜索词（300ms）或翻页时 → 筛选变更先重置 `branchPage = 1`，再调用 `loadBranchList()` 请求 `organizationBranchList`。（`callId`: user__OrgSetting__c004__organizationBranchList） → 结果：刷新分支机构分页表格与总数。 （`src/views/member/organization/orgSetting.vue#L450-L483`）
  2. 条件：点击「准备换届」或「取消换届」并在 `$confirm` 弹窗确认后 → 分别调用 `organizationPrepareChangeover` 或 `organizationCancelChangeover`（传 `shId` 与 `branchId: row.id`），若 `res.errno === 0` 则提示成功并调用 `loadBranchList()` 刷新状态。（`callId`: user__OrgSetting__c005__organizationPrepareChangeover, user__OrgSetting__c006__organizationCancelChangeover, user__OrgSetting__c004__organizationBranchList） → 结果：机构进入或退出「换届中」状态并更新表格展示。 （`src/views/member/organization/orgSetting.vue#L522-L542`）
  3. 条件：在「•••」下拉菜单中选择「任职申请码」（`applyCode`）或「主页码」（`homeCode`，仅 `Number(row.branchType) === 2`）且未命中当前行缓存时 → 打开对应二维码弹窗；「任职申请码」调用 `getWxCode`（`path: 'package-aboutUsers/pages/memberOfferApply/memberOfferApply'`, `scene: 'ob_' + row.id`），「主页码」调用 `committeeHomeCode`（`shId`, `branchId: row.id`）。（`callId`: user__OrgSetting__c007__getWxCode, user__OrgSetting__c008__committeeHomeCode） → 结果：展示小程序二维码图片；若主页码生成失败则关闭弹窗并提示警告。 （`src/views/member/organization/orgSetting.vue#L204-L218`, `src/views/member/organization/orgSetting.vue#L517-L520`, `src/views/member/organization/orgSetting.vue#L544-L580`）
  4. 条件：点击「分支机构设置」「详情」「任职管理」（或候选人数量）或「历届」时 → 分别跳转至 `/set/branchSet`、`/org/branchDetail`（`org__branchDetail`）、`/org/offerManage`（`org__offerManage`，传 `tab: 'candidate'`）或 `/user/sessionSet`（`user__sessionSet`，总会行附加 `headquarters: 1`）。 → 结果：跳转至对应的分支机构详情、任职候选管理、历届设置或分支机构设置页。 （`src/views/member/organization/orgSetting.vue#L49`, `src/views/member/organization/orgSetting.vue#L439-L448`, `src/views/member/organization/orgSetting.vue#L582-L598`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__OrgSetting__c001__organizationSessions` | loadCouncilSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/orgSetting.vue#L373-L376` |
| `user__OrgSetting__c002__organizationList` | 按届查看 | `GET /admin/organization/list` | `7338d68085f661ee4d5057701d3ee8ece39a8bd916517f125b362bf3a1e09bd1` | - | `src/views/member/organization/orgSetting.vue#L402-L406` |
| `user__OrgSetting__c003__organizationDelete` | 删除 | `POST /admin/organization/{*}/delete` | `36ea6a3b6323c38faabea6c20dea6ea229b6ea057c3490369fca3e4c8eaa3aea` | - | `src/views/member/organization/orgSetting.vue#L427` |
| `user__OrgSetting__c004__organizationBranchList` | loadBranchList | `GET /admin/organization/branchList` | `a7861f0f06b3f75d1393bb31ffaaa68abdcbf9f3b69de84cc2c0e0393859f4ae` | - | `src/views/member/organization/orgSetting.vue#L474` |
| `user__OrgSetting__c005__organizationPrepareChangeover` | 准备换届 | `POST /admin/organization/prepareChangeover` | `95e2b76ad2db47472dfee9d67ac85a66be575da1945e6230923365a9fc180c51` | - | `src/views/member/organization/orgSetting.vue#L526` |
| `user__OrgSetting__c006__organizationCancelChangeover` | 取消换届 | `POST /admin/organization/cancelChangeover` | `5b6e709c62509a17829bda17ece06a5d4dc5c01ad11d8a45eb1898ef63b1925e` | - | `src/views/member/organization/orgSetting.vue#L537` |
| `user__OrgSetting__c007__getWxCode` | showOfferApplyCode | `GET /admin/sms/getWxCode` | `cf4199b7538c2d3e3e9db44ade012b78f75e4f9805bc81903dc8a9619da243c8` | if (this.codeBranchId === row.id && this.offerApplyCode) return | `src/views/member/organization/orgSetting.vue#L549-L553` |
| `user__OrgSetting__c008__committeeHomeCode` | showCommitteeHomeCode | `GET /admin/chamber_branch/committeeHomeCode` | `e3dc4357309ccf3fc172459b7a2a051a146021f9bab7aa611b0eaec713c98487` | if (this.homeCodeBranchId === row.id && this.committeeHomeCode) return | `src/views/member/organization/orgSetting.vue#L564-L567` |
| `user__OrgSetting__c009__organizationSessions` | loadDetailSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/orgSetting.vue#L618-L621` |
| `user__OrgSetting__c010__organizationSessionMembers` | loadDetailMembers | `GET /admin/organization/sessionMembers` | `d9e99a0859ef418e7d65f1291191f42414f01531dcccb30e4529cac855a27108` | if (!this.detailSessionId) return | `src/views/member/organization/orgSetting.vue#L643-L649` |
| `user__OrgSetting__c011__organizationImportSessionMembers` | 开始导入 | `POST /admin/organization/importSessionMembers` | `4fbb7c692e51716417f5245f9f37c52e9799ce6af0955dd15ab5cfb0cf86f690` | if (!this.offerImportData.file) { this.$message.warning('请先上传导入文件') return } ; if (!this.detailSessionId) { this.$message.warning('届期信息已失效，请关闭后重新打开') return } | `src/views/member/organization/orgSetting.vue#L693-L697` |
| `user__OrgSetting__c012__organizationList` | 请选择分支机构 | `GET /admin/organization/list` | `7338d68085f661ee4d5057701d3ee8ece39a8bd916517f125b362bf3a1e09bd1` | - | `src/views/member/organization/orgSetting.vue#L722-L726` |
| `user__OrgSetting__c013__organizationDelete` | 删除 | `POST /admin/organization/{*}/delete` | `36ea6a3b6323c38faabea6c20dea6ea229b6ea057c3490369fca3e4c8eaa3aea` | - | `src/views/member/organization/orgSetting.vue#L751` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__OrgSetting__c004__organizationBranchList` | `data.list` | `list` | 是 | - | `src/views/member/organization/orgSetting.vue#L476` |
| `user__OrgSetting__c004__organizationBranchList` | `data.total` | `total` | 是 | - | `src/views/member/organization/orgSetting.vue#L477` |
| `user__OrgSetting__c010__organizationSessionMembers` | `data.list` | `list` | 是 | - | `src/views/member/organization/orgSetting.vue#L651` |
| `user__OrgSetting__c010__organizationSessionMembers` | `data.total` | `total` | 是 | - | `src/views/member/organization/orgSetting.vue#L652` |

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

- **[api_mutation]** `POST /admin/organization/{*}/delete`：删除理事会机构（`deleteCouncilOrg`）或会员大会组织架构（`deleteMemberOrg`）。（`src/views/member/organization/orgSetting.vue#L425-L430`, `src/views/member/organization/orgSetting.vue#L749-L754`）
- **[api_mutation]** `POST /admin/organization/move`：会员大会表格拖拽排序后提交最新组织排序。（`src/views/member/organization/orgSetting.vue#L709-L718`, `src/api/sortOrder.js#L23-L25`）
- **[api_mutation]** `POST /admin/organization/prepareChangeover`：将分支机构切换为「换届中」状态。（`src/views/member/organization/orgSetting.vue#L522-L531`）
- **[api_mutation]** `POST /admin/organization/cancelChangeover`：取消分支机构「换届中」状态。（`src/views/member/organization/orgSetting.vue#L533-L542`）
- **[api_mutation]** `POST /admin/organization/importSessionMembers`：通过 multipart 上传 Excel 文件批量导入指定届期任职成员名单。（`src/views/member/organization/orgSetting.vue#L683-L706`）
- **[route_navigation]** `user__OrgModify`：新增或编辑会员大会/理事会组织架构时跳转 `/user/OrgModify`。（`src/views/member/organization/orgSetting.vue#L417-L423`, `src/views/member/organization/orgSetting.vue#L735-L747`）
- **[route_navigation]** `user__sessionSet`：点击理事会、分支机构或成员弹窗内「历届」跳转 `/user/sessionSet`。（`src/views/member/organization/orgSetting.vue#L432-L448`, `src/views/member/organization/orgSetting.vue#L150-L151`）
- **[route_navigation]** `org__branchDetail`：点击分支机构行内「详情」跳转 `/org/branchDetail`。（`src/views/member/organization/orgSetting.vue#L582-L591`）
- **[route_navigation]** `org__offerManage`：点击分支机构「任职管理」或候选人数量跳转 `/org/offerManage`。（`src/views/member/organization/orgSetting.vue#L593-L598`）
- **[route_navigation]** `org__memberOfferList`：理事会当前届点击机构「详情」跳转 `/org/memberOfferList`。（`src/views/member/organization/orgSetting.vue#L600-L608`）
- **[file_export]** `https://static.xiehuiyi.com/xhy_assets/console/excel/历届会员导入模板.xlsx`：点击「下载模板」通过 `downloadFileMixin` 下载历届会员导入 Excel 模板。（`src/views/member/organization/orgSetting.vue#L243`, `src/views/member/organization/orgSetting.vue#L669-L674`）

- **边界/异常**：在 `/user/OrgSetting` 路由下访问本组件 → `pageMode` 返回 `'member'`，页面仅渲染会员大会区域；理事会与分支机构区域通过 `v-show` 隐藏，仅当切换至 `councilSetting` / `orgBranchList` 路由名时激活。（`src/views/member/organization/orgSetting.vue#L4`, `src/views/member/organization/orgSetting.vue#L34`, `src/views/member/organization/orgSetting.vue#L111`, `src/views/member/organization/orgSetting.vue#L305-L313`）
- **边界/异常**：历届成员导入未选择文件或 `detailSessionId` 为空 → 分别拦截并弹出警告「请先选择届期」「请先上传导入文件」或「届期信息已失效，请关闭后重新打开」，不发送上传请求。（`src/views/member/organization/orgSetting.vue#L659-L663`, `src/views/member/organization/orgSetting.vue#L683-L691`）
- **边界/异常**：快速切换不同专委会查看「主页码」或接口返回失败/空二维码 → 通过比对 `this.homeCodeBranchId !== row.id` 丢弃过期异步响应；接口报错或返回空串时关闭弹窗并提示「二维码生成失败，请稍后重试」。（`src/views/member/organization/orgSetting.vue#L568-L579`）
- **边界/异常**：`deleteCouncilOrg` 或 `deleteMemberOrg` 二次确认框点击取消 → `await this.$confirm(...)` reject 且未捕获，不会调用 `organizationDelete`。（`src/views/member/organization/orgSetting.vue#L425-L430`, `src/views/member/organization/orgSetting.vue#L749-L754`）

## 八、待核实项与不确定性

- 无显式不确定项。
