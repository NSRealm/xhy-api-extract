# `/user/MemberList` — 会员管理 > 会员列表

- **`pageId`**：`user__MemberList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberList/memberList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1181-L1189`

## 一、页面概览

「会员列表」页面位于「会员管理 → 会员列表」（路由 `/user/MemberList`），是会员全生命周期运营核心列表页，集成折叠子组件 `member-level-aside` 与 `quick-add-offer-dialog`、12 个共享业务组件以及全局侧滑抽屉 `memberDrawer` / `userDrawer`。该路由受后端 `res.path` 控制左侧菜单显隐，但 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达；页面内按钮、标签页与操作列受 `branchIdMixin`/`haveBranch`/`$independentBranch`/`$isMixedMemberType()` 及多项 `v-perm` 指令精细门控。页面支持多条件高级检索与本地缓存恢复、左侧等级人数统计与组内排序、会员导入预检与确认、单条/批量退会/删除/打标签/跟进/有效期/缴费/编号/证书/转会/管理员配置以及多维导出与异步导出任务跳转，全量覆盖 35 处后端接口调用。

## 二、四层权限与入口约束

- **访问入口**：已登录管理员通过左侧菜单「会员管理 → 会员列表」或直接访问 URL `/user/MemberList` 进入，进入时从 `localStorage`（键 `_XHY_MEMBER_LIST_${shId}_${isAdmin}`）恢复上次筛选、分页与左栏收起状态。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/MemberList`） · 静态隐藏：`False`
- 路由位于 `asyncRouterMap`，静态配置 `meta.title = '会员列表'`、`meta.icon = 'sign'` 且未静态隐藏，由 `getAddRoute` 依据后端 `res.path`（`/user/MemberList`）控制左侧菜单显隐，仅影响导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 非白名单路由，需已登录（未登录由 `beforeEach` 跳转 `/login`）。
- 无 `meta.adminPerm` 级别拦截，无 `proRouter` 物理路由裁剪，路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，登录后可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 会员类型切换页签（全部/个人/单位）及导入弹窗中的「导入类型」切换与提示语受 `$isMixedMemberType()` 控制；非混合会员类型协会自动锁定 `$fixedMemberType()` 并隐藏类型页签。
- 分支机构下拉筛选受 `(!branchIdMixin || isBranchTypeFour) && haveBranch` 控制；当所选机构为专委会（`isCommittee`）时显示「专委会关注」跳转链接。
- 顶部操作区按分会身份分流：总会视角（`!branchIdMixin`）展示「更多功能」下拉（内含 `v-perm="'memberList.import'"` 控制的「会员导入」、`v-perm="'memberList.export'"` 控制的「会员导出/导出会员动态/导出会员信息」、`adminInfo.isAdmin*1 > 2` 控制的「生成会员区域」）；分会视角（`branchIdMixin`）直接展示受 `v-perm="'memberList.export'"` 控制的 3 个导出按钮。
- 「添加会员」按钮/下拉受 `v-perm="'memberList.edit'"` 控制，并按 `$allowMemberType(1/2)` 裁剪个人/单位选项。
- 批量操作栏中「转会」仅在 `$independentBranch` 开启时显示；「分配管理员」受 `v-perm="'memberList.assignAdmin'"` 控制；「退会」受 `$independentBranch || !branchIdMixin` 控制。
- 左侧等级栏底部「整理排序号 / 姓氏排序」仅在 `!isAll && showLevelSortActions`（即 `$independentBranch` 开启且选中了具体等级）时展示；表格序号列可点击行内编辑排序号仅在 `showSortOrderEdit`（`$independentBranch && !!jobId`）且非 `99999999/88888888` 特殊值时开启。
- 表格单元格中：管理员图标仅在 `row.isAdmin` 存在时显示，且仅当 `adminInfo.isAdmin*1 > row.isAdmin*1 && adminInfo.isAdmin*1 > 1` 时允许点击打开编辑管理员弹窗；「已缴费至」列仅在 `canAddPaymentRecord(payedTo)` 为真（为空或非终身且已到期）时显示「添加缴费」按钮。
- 行操作列：「编辑」受 `v-perm="'memberList.edit'"` 控制；「添加任职」需个人会员且 `$adminPerm(1) && ($perm('memberList.edit') || $perm('memberOfferList.edit'))`；「删除」需 `$adminPerm(3)`（与 `v-permission="3"`），「退会」需 `$independentBranch || !branchIdMixin`，两者同存时收纳进「•••」下拉菜单。
- 管理员设置弹窗中「管理身份」区块需 `adminInfo.isAdmin >= 1`，角色选项受 `canUseAdminRole(identity, item)` 过滤（分会身份不可新选高级角色，且需当前管理员级别高于目标角色），删除身份按钮在仅剩 1 条时禁用，添加身份按钮在数量达 `adminBranchOptions.length` 时禁用。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：32 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 35 处前端调用点全部命中后端契约（对应 32 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 初始化分支机构列表 `getBranchList()` 并执行 `await getInitDataByStorage()` 从 `localStorage` 恢复分页、分会、会员类型、搜索关键字、排序、等级与左栏收起态（兼容迁移旧 `joinTimeArr` 搜索字段），随后调用 `requestListBySearch('created')` → `requestList()`，并发拉取各等级人数 `memberJobCount` 与会员分页列表 `allMemberList`。（覆盖 `callId`: user__MemberList__c029__memberJobCount, user__MemberList__c030__allMemberList）；结果：填充表格数据 `tableData`、总人数 `count`/`allMemberTotal` 与左栏人数映射 `levelCounts`，同步挂载动态列渲染 `field-table-column`、列配置 `custom-table-column` 以及全局抽屉 `memberDrawer`/`userDrawer`，并将当前检索快照写回 `localStorage`。 （证据：`src/views/member/memberList/memberList.vue#L90-L239`, `src/views/member/memberList/memberList.vue#L620-L621`, `src/views/member/memberList/memberList.vue#L990-L999`, `src/views/member/memberList/memberList.vue#L1074-L1148`, `src/views/member/memberList/memberList.vue#L2088-L2198`）
2. **[created]** 条件：无条件 → 调用 `getJobList()` 请求 `memberJobList({ shId, branchId, memberType })`（非独立分会强制 `branchId = 0`）拉取左侧会员等级栏选项。（覆盖 `callId`: user__MemberList__c028__memberJobList）；结果：过滤 `!item.jobLevel` 后写入 `userJobList`，与 `levelCounts` 组合成左侧 `member-level-aside` 的等级列表。 （证据：`src/views/member/memberList/memberList.vue#L85-L88`, `src/views/member/memberList/memberList.vue#L997`, `src/views/member/memberList/memberList.vue#L2058-L2067`）
3. **[created]** 条件：无条件 → 调用 `await getTypeList()` 请求 `memberFollowTypeList({ page: 1, size: 1000, shId, isOpen: true })` 预加载已开启的会员跟进/走访类型列表。（覆盖 `callId`: user__MemberList__c003__memberFollowTypeList）；结果：将 `data.list` 写入 `formTypeList`，供批量添加跟进记录弹窗选择。 （证据：`src/views/member/memberList/memberList.vue#L998`, `src/views/member/memberList/memberList.vue#L1020-L1034`）

## 四、用户核心交互流

### 会员类型页签、分支机构、关键字、高级搜索（more-search）、左侧等级栏筛选与排序分页（`filter_search_more_search_and_level_aside`）
- **触发入口**：`会员类型页签 / 分支机构下拉 / 搜索框 / 高级搜索 more-search / 左侧等级栏 / 排序与分页 / 专委会关注` / `changeMemberType / handleChangeBranch / requestListBySearch / requestListMap[*] / handleLevelChange / clearLevelFilter / toggleLevelCollapse / sortChange / handleCurrentChange / jumpCommitteeUserList`（`src/views/member/memberList/memberList.vue#L4-L39`, `src/views/member/memberList/memberList.vue#L85-L92`, `src/views/member/memberList/memberList.vue#L291-L293`, `src/views/member/memberList/memberList.vue#L848-L858`）
- **前置条件**：分页跳转限制最大页码为 3000；可排序列白名单固定为 `memberNo`、`joinTime`、`expireTime`。
  1. 条件：在 `more-search` 中打开对应筛选项下拉时按 `requestListMap` 懒加载选项数据 → 按字段类型分别调用：`getJobNameList`（`memberJobList`）、`getAdminList`（`getUserAdminList`，首次加载后缓存并追加「未分配」`-1`）、`getPoliticGroupList`（`getPoliticGroup`）、`getNativeList`（`userNativeList`）、`getPractitionerTypeList`/`getPractitionerCompanyTypeList`（`practitionerTypeList`，`subjectType` 为 `1` 或 `2`）及 `getMemberLabelList`（`getTagGroupList`）。（`callId`: user__MemberList__c004__memberJobList, user__MemberList__c005__getUserAdminList, user__MemberList__c006__getPoliticGroup, user__MemberList__c007__userNativeList, user__MemberList__c008__practitionerTypeList, user__MemberList__c009__getTagGroupList） → 结果：为 `more-search` 提供会员等级、管理员、政治面貌、籍贯、人员/单位类型及标签分组的动态筛选选项。 （`src/views/member/memberList/memberList.vue#L36-L38`, `src/views/member/memberList/memberList.vue#L848-L858`, `src/views/member/memberList/memberList.vue#L1192-L1299`）
  2. 条件：切换会员类型页签（`changeMemberType`）或在独立运营分会下切换分支机构（`handleChangeBranch`） → 清空当前已选 `jobId` 与 `searchJob` 旧选项，重新调用 `getJobList()` 拉取目标类型/分会的等级列表。（`callId`: user__MemberList__c028__memberJobList） → 结果：左侧等级栏与筛选口径随会员类型及分支机构同步刷新。 （`src/views/member/memberList/memberList.vue#L1151-L1164`, `src/views/member/memberList/memberList.vue#L2044-L2067`）
  3. 条件：触发检索、切等级、列排序或翻页 → 调用 `requestList()`，若去分页/去 `jobId`/去排序后的筛选签名 `countKey` 变化则调用 `memberJobCount` 刷新左栏人数，同时调用 `allMemberList` 拉取表格数据并保存本地缓存；点击专委会「专委会关注」链接则跳转 `/user/committeeUserList?id=...`。（`callId`: user__MemberList__c029__memberJobCount, user__MemberList__c030__allMemberList） → 结果：更新表格、计数、左栏徽标及本地筛选缓存（收起状态同步持久化）；点击专委会关注时跳转对应列表页。 （`src/views/member/memberList/memberList.vue#L1302-L1336`, `src/views/member/memberList/memberList.vue#L1628-L1651`, `src/views/member/memberList/memberList.vue#L2088-L2208`）

### 等级内整理排序号、姓氏排序与行内修改会员排序号（`level_sort_and_inline_sort_order`）
- **触发入口**：`整理排序号 / 姓氏排序 / 序号列点击编辑` / `@re-sort="reSortMember" / @sort-by-name="sortByName" / @click="updateSortOrder(row)" -> @blur="confirmSortOrder"`（`src/views/member/memberList/memberList.vue#L85-L88`, `src/views/member/memberList/memberList.vue#L115-L123`, `src/views/member/memberList/components/memberLevelAside.vue#L35-L38`）
- **前置条件**：需开启独立运营分会（`$independentBranch`）且选中具体会员等级（`!!jobId`）；整理排序号与姓氏排序需经 `$confirm` 二次确认；行内排序号须为非负整数且值发生变更。
  1. 条件：点击左栏「整理排序号」并确认 → 调用 `reSortMember({ shId, jobId, branchId })` 重整当前等级下所有会员排序号。（`callId`: user__MemberList__c015__reSortMember） → 结果：成功时重置 `page = 1` 并调用 `requestList()` 刷新列表。 （`src/views/member/memberList/memberList.vue#L1654-L1668`）
  2. 条件：点击左栏「姓氏排序」并确认 → 调用 `sortByName({ shId, jobId, branchId })` 按姓氏首字母重排该等级会员。（`callId`: user__MemberList__c016__sortByName） → 结果：成功时重置 `page = 1` 并调用 `requestList()` 刷新列表。 （`src/views/member/memberList/memberList.vue#L1671-L1687`）
  3. 条件：点击可编辑排序号并修改后失焦/回车（值非空且与原值不同） → 经 `sortOrderInput` 过滤非数字/负数/小数点后，调用 `updateUserSortOrder(updateSortOrderObj)`（`POST /admin/user/move`）。（`callId`: user__MemberList__c017__updateUserSortOrder） → 结果：成功时刷新列表并退出行内编辑态；失败时提示警告。 （`src/views/member/memberList/memberList.vue#L1690-L1726`）

### 添加/查看编辑会员、快捷添加缴费、删除与单条退会（`add_view_delete_depart_and_payment_member`）
- **触发入口**：`添加会员 / 会员名·单位名·编辑 / 添加缴费图标 / 删除 / 退会` / `popupDialog_add / popupDialog_modify / openPaymentRecord / delMember / depart -> _depart`（`src/views/member/memberList/memberList.vue#L65-L77`, `src/views/member/memberList/memberList.vue#L134-L162`, `src/views/member/memberList/memberList.vue#L212-L220`, `src/views/member/memberList/memberList.vue#L244-L284`, `src/views/member/memberList/memberList.vue#L438-L476`）
- **前置条件**：删除需 `$adminPerm(3)` 且经 `$confirm` 确认；退会需 `$independentBranch || !branchIdMixin`、必填退会时间并经 `$confirm` 确认。
  1. 条件：点击「添加会员」或点击姓名/单位名/「编辑」 → 新增跳转 `/user/MemberAdd`（携带 `memberType` 与当前 `branchId`）；查看/编辑跳转 `/user/memberView?id=<memberId>`。 → 结果：进入会员新增页或会员详情编辑页。 （`src/views/member/memberList/memberList.vue#L2214-L2235`）
  2. 条件：点击「已缴费至」旁的添加缴费按钮 → 设置 `paymentMemberId` 与 `paymentMemberSearchParams` 并挂载共享组件 `payment-record-form`；缴费成功后触发 `requestList()` 刷新列表。 → 结果：在弹窗内完成该会员缴费记录补录并刷新列表。 （`src/views/member/memberList/memberList.vue#L613-L619`, `src/views/member/memberList/memberList.vue#L1615-L1625`）
  3. 条件：点击「删除」并确认 → 调用 `deleteMember({ shId, memberId: row.memberId })` 删除会员。（`callId`: user__MemberList__c031__deleteMember） → 结果：成功时调用 `refreshListAfterMutation()` 清空人数缓存签名并刷新列表与左栏等级人数。 （`src/views/member/memberList/memberList.vue#L2075-L2078`, `src/views/member/memberList/memberList.vue#L2242-L2252`）
  4. 条件：点击「退会」、选填原因/COS 附件（`cosUploadFileObj`）并确认提交 → 校验 `departUser.departTime` 非空后经二次确认，调用 `userDepart(params)` 提交退会处理。（`callId`: user__MemberList__c032__userDepart） → 结果：成功时关闭退会弹窗并调用 `refreshListAfterMutation()` 刷新列表与左栏人数。 （`src/views/member/memberList/memberList.vue#L2255-L2283`, `src/views/member/memberList/memberList.vue#L2472-L2491`）

### 个人会员快捷添加任职（QuickAddOfferDialog）（`quick_add_offer`）
- **触发入口**：`添加任职 / 弹窗「确 定」` / `@click.stop="quickAddOffer(scope.row)" -> QuickAddOfferDialog.open / changeBranch / confirm`（`src/views/member/memberList/memberList.vue#L247-L255`, `src/views/member/memberList/memberList.vue#L612`, `src/views/member/memberList/components/QuickAddOfferDialog.vue#L13-L49`）
- **前置条件**：仅个人会员（`Number(row.memberType) === 1`）且满足 `$adminPerm(1) && ($perm('memberList.edit') || $perm('memberOfferList.edit'))`。；提交前校验 `memberId`、`branchId` 与 `jobId` 非空。
  1. 条件：打开弹窗或切换「任职机构」（`changeBranch`）且目标 `branchType` 尚未缓存职务列表 → 调用 `getOfferJobList()` 请求 `memberJobList({ shId, type: 2, jobLevel: 0, branchId: -1, branchType })`。（`callId`: user__MemberList__c001__memberJobList） → 结果：过滤掉 `forbidden === 1` 的职务后填充「任职职务」下拉选项。 （`src/views/member/memberList/components/QuickAddOfferDialog.vue#L88-L140`）
  2. 条件：选择任职机构与职务后点击「确 定」 → 调用 `quickAddOffer({ shId, memberId, branchId, jobId })` 快速新增任职记录。（`callId`: user__MemberList__c002__quickAddOffer） → 结果：提示「任职添加成功」、关闭弹窗并派发 `@success` 触发父页面 `requestList()` 刷新。 （`src/views/member/memberList/components/QuickAddOfferDialog.vue#L141-L162`）

### 查看/编辑或取消会员的协会管理员身份（`admin_role_setting`）
- **触发入口**：`代表人列管理员图标 / 确认修改·添加管理员 / 取消管理员` / `@click.stop="adminSet(row)" / @click="confirmSet()" / @click="delAdmin"`（`src/views/member/memberList/memberList.vue#L163-L171`, `src/views/member/memberList/memberList.vue#L492-L569`）
- **前置条件**：仅当 `row.isAdmin` 存在且当前登录管理员级别高于目标行（`adminInfo.isAdmin*1 > row.isAdmin*1 && adminInfo.isAdmin*1 > 1`）时可点击进入。；提交前校验至少 1 个身份、所属机构不重复、每身份至少选 1 个角色且分会不能新选高级管理员角色，并经 `$confirm` 确认。
  1. 条件：点击管理员图标打开弹窗；若 `row.isAdmin` 为真则查询其现有管理员配置，且角色列表为空时加载角色列表 → 调用 `getAdminByUserId({ shId, userId: row.userId })` 解析 `identityList` 与位掩码 `receiveSms`（拆分为 `receiveSms1/2/3`），并调用 `getListAdminRoles()` 请求 `listAdminRoles({ shId, adminLevel: adminInfo.isAdmin })`。（`callId`: user__MemberList__c012__getAdminByUserId, user__MemberList__c010__listAdminRoles） → 结果：打开编辑管理员弹窗并回显多机构管理身份及三类通知开关。 （`src/views/member/memberList/memberList.vue#L1339-L1347`, `src/views/member/memberList/memberList.vue#L1392-L1423`）
  2. 条件：点击「确认修改 / 添加管理员」且通过身份校验与二次确认 → 将 `receiveSms1/2/3` 按位合成为 `receiveSms`，组装 `identityList`/`branchIds`/`adminRoleIds` 并调用 `updateAdmin(params)`。（`callId`: user__MemberList__c013__updateAdmin） → 结果：成功时关闭弹窗并调用 `requestList()` 刷新列表；失败时弹出 warning。 （`src/views/member/memberList/memberList.vue#L1520-L1585`）
  3. 条件：点击「取消管理员」并经 `$confirm` 确认 → 调用 `updateAdmin({ id, shId, userId, isAdmin: 0 })` 撤销其管理员身份。（`callId`: user__MemberList__c014__updateAdmin） → 结果：成功时关闭弹窗并调用 `requestList()` 刷新列表。 （`src/views/member/memberList/memberList.vue#L1587-L1601`）

### 勾选会员后的 9 项批量操作（标签/跟进/有效期/已缴费至/编号/转会/分配管理员/动态导出/退会）（`batch_member_operations`）
- **触发入口**：`批量栏按钮：打标签 / 添加跟进记录 / 设置有效期 / 设置已缴费至 / 生成会员编号 / 转会 / 分配管理员 / 导出会员动态 / 退会` / `changeBatchOperation(10|4|2|5|9|6|8|11|12)`（`src/views/member/memberList/memberList.vue#L94-L104`, `src/views/member/memberList/memberList.vue#L1759-L1792`）
- **前置条件**：所有批量操作均要求至少勾选 1 条会员记录（`selectedIds.length > 0`），否则提示「请选择至少1条记录！」。
  1. 条件：点击「打标签（10）」「转会（6）」或「分配管理员（8）」 → 分别调用共享组件 `memberTagBatchEdit.openTagBox({ subjectType: 1, subjectIds })`、打开 `migrate-member-vis`（`migrateMembersInBatchesVis = true`）或打开 `allocate-admin-vis`（`allocateAdminVis = true`）。 → 结果：由对应共享弹窗完成批量打标、跨分会迁移或分配管理员，成功后触发列表刷新并清除勾选。 （`src/views/member/memberList/memberList.vue#L604-L608`, `src/views/member/memberList/memberList.vue#L623`, `src/views/member/memberList/memberList.vue#L1385-L1390`, `src/views/member/memberList/memberList.vue#L1830-L1834`, `src/views/member/memberList/memberList.vue#L2308-L2311`）
  2. 条件：点击「添加跟进记录（4）」，在弹窗中选择类型并提交 → 切换类型时加载关联动态表单共享组件 `form-list`（`visitVis.getConfigList()`），点击「确 定」校验动态表单后调用 `memberFollowCreateByMember(JSON.stringify(params))`；点击「设置」链接跳转 `/user/memberFollowType`。（`callId`: user__MemberList__c011__memberFollowCreateByMember） → 结果：批量写入会员跟进记录，成功时关闭弹窗并刷新列表。 （`src/views/member/memberList/memberList.vue#L571-L602`, `src/views/member/memberList/memberList.vue#L1007-L1019`, `src/views/member/memberList/memberList.vue#L1349-L1382`）
  3. 条件：点击「设置有效期（2）」或「设置已缴费至（5）」并提交 → 打开时间设置弹窗，点击「确 定」执行 `editManyExpires()`，根据 `batchMemberExpireType` 间接调用 `updateExpire` 或 `batchUpdatePayedTo`（设置已缴费至时时间必填）。（`callId`: user__MemberList__c018__batchUpdatePayedTo, user__MemberList__c019__updateExpire） → 结果：成功时关闭弹窗并刷新会员列表。 （`src/views/member/memberList/memberList.vue#L478-L490`, `src/views/member/memberList/memberList.vue#L1729-L1756`）
  4. 条件：点击「生成会员编号（9）」并经 `$confirm` 确认 → 开启 loading，调用 `batchGenMemberNo({ shId, memberIds })` 批量生成会员编号。（`callId`: user__MemberList__c020__batchGenMemberNo） → 结果：提示结果、关闭 loading、刷新列表并清空表格勾选。 （`src/views/member/memberList/memberList.vue#L1800-L1828`）
  5. 条件：点击「退会（12）」并经 `$confirm` 确认 → 开启 loading，将勾选会员映射为 `[{ memberId, shId }]` 数组调用 `batchDepart(params)`。（`callId`: user__MemberList__c021__batchDepart） → 结果：关闭 loading，调用 `refreshListAfterMutation()` 刷新列表及左栏人数并清空勾选。 （`src/views/member/memberList/memberList.vue#L1836-L1866`）
  6. 条件：点击「导出会员动态（11）」（勾选模式 `exportByFilter = false`）并输入起止时间（间隔不超过 1 年）点击「确 定」 → 经 `validateAttendExportTime()` 校验后，调用 `exportAttends({ shId, memberIds, startTime, endTime })`。（`callId`: user__MemberList__c034__exportAttends） → 结果：成功时通过 `downloadFileMixin` 直接下载导出文件、清空勾选并关闭弹窗。 （`src/views/member/memberList/memberList.vue#L627-L660`, `src/views/member/memberList/memberList.vue#L2314-L2317`, `src/views/member/memberList/memberList.vue#L2382-L2440`）

### 会员 Excel 模板下载、预检与确认导入（`member_import_flow`）
- **触发入口**：`更多功能 → 会员导入 / 下载模板 / 开始导入 / 预检弹窗「确定」` / `morePage('clickImport') / downloadImportTemp / beforeUpload / startingImport / importDataConfirm`（`src/views/member/memberList/memberList.vue#L48`, `src/views/member/memberList/memberList.vue#L297-L436`）
- **前置条件**：需具备 `v-perm="'memberList.import'"` 且在总会视角（`!branchIdMixin`）；单次导入上限 5000 条，文件限 `.xls/.xlsx` 且每次 1 个。
  1. 条件：点击「下载模板」 → 调用 `getMemberImportExcel({ shId, memberType })` 获取模板链接并通过 `downloadFileMixin` 下载。（`callId`: user__MemberList__c025__getMemberImportExcel） → 结果：浏览器下载对应会员类型的 Excel 导入模板。 （`src/views/member/memberList/memberList.vue#L1955-L1963`）
  2. 条件：选择本地文件后点击「开始导入」 → 以 `FormData` 组装 `shId`、`file`、`branchId`、`memberType`，开启 loading 并调用 `importPreviewMember(params)` 执行服务端预检。（`callId`: user__MemberList__c026__importPreviewMember） → 结果：关闭 loading 并展示预检报告弹窗（总行数、有效行数、未识别等级/列名、重复行、无效行、空行），按是否存在错误分别给出 success/warning 提示。 （`src/views/member/memberList/memberList.vue#L1966-L2019`）
  3. 条件：在预检报告弹窗点击「确定」 → 开启 loading，调用 `importMember({ shId, filePath: previewDetail.saveFilePath, branchId })` 执行正式入库。（`callId`: user__MemberList__c027__importMember） → 结果：关闭 loading 与弹窗，并调用 `refreshListAfterMutation()` 刷新列表及左栏各等级人数。 （`src/views/member/memberList/memberList.vue#L2020-L2042`）

### 更多功能：会员分析、多维导出、批量生成证书/区域与辅助页跳转（`more_features_export_cert_region_and_analysis`）
- **触发入口**：`更多功能下拉 / 分会快捷导出按钮` / `morePage(command)`（`src/views/member/memberList/memberList.vue#L42-L63`, `src/views/member/memberList/memberList.vue#L1933-L1952`）
- **前置条件**：「生成会员区域」仅 `adminInfo.isAdmin*1 > 2` 可见；各类导出受 `v-perm="'memberList.export'"` 控制；「导出会员信息」单次上限 2000 人且需经 `$confirm` 确认。
  1. 条件：选择「会员分析」「会员导出」或路由项「生日提醒（`/user/remind`）」「退会列表（`/user/depart`）」 → 分别调用 `memberAnalysis.open()`、`memberExport.open({ memberType })` 或 `$router.push({ path })`。 → 结果：打开会员统计分析弹窗、字段自定义导出弹窗，或跳转生日提醒/退会列表页。 （`src/views/member/memberList/memberList.vue#L47-L53`, `src/views/member/memberList/memberList.vue#L610`, `src/views/member/memberList/memberList.vue#L624`, `src/views/member/memberList/memberList.vue#L1937-L1951`）
  2. 条件：选择「导出会员信息」（`exportMemberProfileBySearch`）且当前筛选命中人数在 `1~2000` 之间并确认 → 以列表渲染时的条件快照 `currentRequestListParams` 调用 `exportMemberProfileBySearch({ shId, search: paramsData })` 加入凌晨 PDF 打包导出任务。（`callId`: user__MemberList__c033__exportMemberProfileBySearch） → 结果：成功时提示「已加入导出任务，将在凌晨自动处理」并跳转 `/dashboard/exportTaskList`。 （`src/views/member/memberList/memberList.vue#L2323-L2353`）
  3. 条件：选择顶部「导出会员动态」（按筛选模式 `exportByFilter = true`）并校验时间段（不超过 1 年）后点击「确 定」 → 调用 `confirmExportAttendsByFilter()` 请求 `exportAttendsBySearch(params)` 创建跨页导出任务。（`callId`: user__MemberList__c035__exportAttendsBySearch） → 结果：成功时提示「已加入导出任务」、关闭弹窗并跳转 `/dashboard/exportTaskList`。 （`src/views/member/memberList/memberList.vue#L2356-L2359`, `src/views/member/memberList/memberList.vue#L2406-L2413`, `src/views/member/memberList/memberList.vue#L2442-L2469`）
  4. 条件：选择「批量生成证书」 → 先调用 `getTemplateCertSet({ shId })` 检查默认个人/单位证书模板；若未配置则唤起共享组件 `certTemplateSet.templateCertSet()` 并提示先设置模板；若已配置则经 `$confirm` 确认后通过 `runBatchCreateCert` 游标循环调用 `batchCreateMemberCert({ shId })` 并实时刷新进度。（`callId`: user__MemberList__c023__getTemplateCertSet, user__MemberList__c024__batchCreateMemberCert） → 结果：完成后弹出汇总提示 `batchCertSummaryText(summary)`；模板保存完成后自动回调 `batchGenerateMemberCert`。 （`src/views/member/memberList/memberList.vue#L622`, `src/views/member/memberList/memberList.vue#L1894-L1930`）
  5. 条件：选择「生成会员区域」并经 `$confirm` 确认 → 开启 loading，调用 `batchGenerateMemberRegion({ shId })` 批量计算生成会员归属区域。（`callId`: user__MemberList__c022__batchGenerateMemberRegion） → 结果：按返回结果弹出提示并关闭 loading。 （`src/views/member/memberList/memberList.vue#L1873-L1892`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__MemberList__c001__memberJobList` | getOfferJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | if (this.branchType === branchType && this.jobList.length) return; | `src/views/member/memberList/components/QuickAddOfferDialog.vue#L128-L134` |
| `user__MemberList__c002__quickAddOffer` | 确 定 | `POST /admin/memberOffer/quickAddOffer` | `6461ab8c1a3656147606db48f76d3f250dedf7899debe13ddb18cf7b78166a76` | if (this.form.branchId === '' \|\| this.form.branchId === null \|\| this.form.branchId === undefined) { return this. ; if (!this.form.jobId) return this.$message.warning('请选择任职职务'); | `src/views/member/memberList/components/QuickAddOfferDialog.vue#L150-L155` |
| `user__MemberList__c003__memberFollowTypeList` | getTypeList | `GET /admin/memberFollow/type/list` | `ad40cb3d5fb8c0188219bc8755cebf27b2c4711dcd74d0be1f4a3b9580f7fe33` | - | `src/views/member/memberList/memberList.vue#L1027` |
| `user__MemberList__c004__memberJobList` | getJobNameList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberList/memberList.vue#L1198` |
| `user__MemberList__c005__getUserAdminList` | getAdminList | `GET /admin/chamber_admin/adminList` | `d09b491399c73a760aa2880867b48e8d03d41c85fff3c914d6cab92c46d61963` | if (!this.allocateAdminList?.length) | `src/views/member/memberList/memberList.vue#L1209` |
| `user__MemberList__c006__getPoliticGroup` | getPoliticGroupList | `GET /admin/user/getPoliticGroup` | `c91a73f68eafde93935515a1ee94323d8dc3b679296168a70bd2dc3c57651e55` | - | `src/views/member/memberList/memberList.vue#L1229` |
| `user__MemberList__c007__userNativeList` | getNativeList | `GET /admin/user/nativeList` | `7a30c162e4bef3e291f6dda440133ee79679c657d4700835438fda2467f6829b` | - | `src/views/member/memberList/memberList.vue#L1240-L1243` |
| `user__MemberList__c008__practitionerTypeList` | getPractitionerTypeOptions | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | - | `src/views/member/memberList/memberList.vue#L1268` |
| `user__MemberList__c009__getTagGroupList` | getMemberLabelList | `GET /admin/tag/groupList` | `27d8d26078a403b8fce0c37488d0581ee3acbe1df9017b69fbd41ebb97d09bc4` | - | `src/views/member/memberList/memberList.vue#L1279-L1283` |
| `user__MemberList__c010__listAdminRoles` | getListAdminRoles | `GET /admin/adminRole/listAdminRoles` | `b4e7c577b3ec827b437369386fa69299d6825f83d7df88861a41c5b1ca489f61` | if (this.adminRolesList?.length) return; | `src/views/member/memberList/memberList.vue#L1341-L1344` |
| `user__MemberList__c011__memberFollowCreateByMember` | 确 定 | `POST /admin/memberFollow/createByMember` | `c895f5fd0faceb00385bf029f5a3868053b3d8d8f81e252176b7ac5092749fc6` | - | `src/views/member/memberList/memberList.vue#L1368` |
| `user__MemberList__c012__getAdminByUserId` | i | `GET /admin/chamber_admin/getAdminByUserId` | `2784808ff83160737d95ff89339f1a66428a7586c7494313eb3ee32f67910b02` | if (row.isAdmin) | `src/views/member/memberList/memberList.vue#L1406` |
| `user__MemberList__c013__updateAdmin` | {{ !addAdmin ? '确认修改' : '添加管理员' }} | `POST /admin/chamber_admin/updateAdmin` | `1a44391442837291997ada6e763fa35d2ede3c9ee0218dd1871aaae78b4944b5` | - | `src/views/member/memberList/memberList.vue#L1579` |
| `user__MemberList__c014__updateAdmin` | 取消管理员 | `POST /admin/chamber_admin/updateAdmin` | `1a44391442837291997ada6e763fa35d2ede3c9ee0218dd1871aaae78b4944b5` | - | `src/views/member/memberList/memberList.vue#L1590-L1595` |
| `user__MemberList__c015__reSortMember` | reSortMember | `POST /admin/user/reSort` | `de2c8b8e4029c6b2a6500a68fcc2f1911a3d0ec885ca346e56c908b0bd470a3c` | - | `src/views/member/memberList/memberList.vue#L1658-L1662` |
| `user__MemberList__c016__sortByName` | sortByName | `POST /admin/user/sortByName` | `b8baadda4ef4c0a5d9520378bb67cc4822ba9eeccc3bf4f0ce4cef761e913334` | - | `src/views/member/memberList/memberList.vue#L1677-L1681` |
| `user__MemberList__c017__updateUserSortOrder` | confirmSortOrder | `POST /admin/user/move` | `47101cc423ded115af85cac521282ee3b7eab3b6acb3905af9a9ffc7c2395c1e` | if (!this.updateSortOrderObj.sortOrder) return this.$message.warning('请输入正确的排序号！'); ; if (item.sortOrder === this.updateSortOrderObj.sortOrder) { this.updateSortOrderObj.memberI... | `src/views/member/memberList/memberList.vue#L1719` |
| `user__MemberList__c018__batchUpdatePayedTo` | 确 定 | `POST /admin/user/batchUpdatePayedTo` | `25f3e41c277a8ee985a3345d425c1204abdc1ec14382c68e144e035c06d61be6` | else of if (this.batchMemberExpireType === 'memberExpired') | `src/views/member/memberList/memberList.vue#L1748` |
| `user__MemberList__c019__updateExpire` | 确 定 | `POST /admin/user/updateExpireTime` | `be482754ce9f3eff6fb693d51949238f1939d02e6e13de8609ee84790b4e5228` | if (this.batchMemberExpireType === 'memberExpired') | `src/views/member/memberList/memberList.vue#L1748` |
| `user__MemberList__c020__batchGenMemberNo` | generateMemberIDsInBatch | `POST /admin/memberNo/batchGenMemberNo` | `a67be42945aa0a70b9e153e72acc8caf039ab16d95ab43dfda82dcf5992a5c4e` | if (!selectCount) return this.$message.warning('请选择至少1条记录！'); | `src/views/member/memberList/memberList.vue#L1818` |
| `user__MemberList__c021__batchDepart` | handleBatchDepart | `POST /admin/user/batchDepart` | `c3044b42c57333638faea0734454ab48006e3013413f095257424925a03000fd` | if (!selectCount) return this.$message.warning('请选择至少1条记录！'); | `src/views/member/memberList/memberList.vue#L1856` |
| `user__MemberList__c022__batchGenerateMemberRegion` | batchGenerateMemberRegion | `POST /admin/user/batchGenerateMemberRegion` | `e6b72358e4ebbcad1e8ef0a062208f7246d8ef7118adcc617d17c74224a80c73` | - | `src/views/member/memberList/memberList.vue#L1884-L1886` |
| `user__MemberList__c023__getTemplateCertSet` | batchGenerateMemberCert | `GET /admin/cert/getDefaultCert` | `9452ecf5263f9a959cbddc083e27ab001360d1d7f4864317461b54a808942a3a` | - | `src/views/member/memberList/memberList.vue#L1895` |
| `user__MemberList__c024__batchCreateMemberCert` | request | `POST /admin/cert/batchCreateMemberCert` | `5521618c4f4f4d9959bba606396db80bad9d565029bac36ee106da9fffac90f9` | - | `src/views/member/memberList/memberList.vue#L1911` |
| `user__MemberList__c025__getMemberImportExcel` | 下载模板 | `GET /admin/import_exl/getMemberImportExcel` | `1c5abedd4d2c20f6f203d050c3ff2b77f3594166793774ae62dd476a3a31ce4c` | - | `src/views/member/memberList/memberList.vue#L1956` |
| `user__MemberList__c026__importPreviewMember` | 开始导入 | `POST /admin/import_exl/import_preview` | `657c1b05a12acfb1d21d3e0a9878c7a1dfb5fe659dd975a2dee6009dbb36a212` | - | `src/views/member/memberList/memberList.vue#L1994` |
| `user__MemberList__c027__importMember` | 确定 | `POST /admin/import_exl/import` | `e8afe648a227882294d2fd5fbfc08034d9c2cc255e869b2c36a17815c9236db6` | - | `src/views/member/memberList/memberList.vue#L2033` |
| `user__MemberList__c028__memberJobList` | getJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberList/memberList.vue#L2063` |
| `user__MemberList__c029__memberJobCount` | requestJobCount | `POST /admin/user/memberJobCount` | `a2229b7f2adad6bc37f96f21afd9b5fc2bfedcbfedcc7c9b323e6dc31610c6fe` | if (countKey === this.jobCountKey) return; | `src/views/member/memberList/memberList.vue#L2103` |
| `user__MemberList__c030__allMemberList` | requestList | `POST /admin/user/memberList` | `0bc6c104fa6878e17e906903f6dd612fa703297906754e8e70caa04f676cb345` | - | `src/views/member/memberList/memberList.vue#L2177` |
| `user__MemberList__c031__deleteMember` | 删除 | `POST /admin/user/deleteMember` | `8a2d9f4f840d0e2d31b49ee9e1bd2699cf6c10abd297b07d82d941542a0edc1d` | - | `src/views/member/memberList/memberList.vue#L2245-L2248` |
| `user__MemberList__c032__userDepart` | 确 定 | `POST /admin/user/depart` | `a36b022365b70cd94daab0ea30797e7f4ad83016dd222d8e9a8dc8fbf622d2c2` | if (!this.departUser.departTime) return this.$message.warning('请输入退会时间！'); | `src/views/member/memberList/memberList.vue#L2274` |
| `user__MemberList__c033__exportMemberProfileBySearch` | exportMemberProfileBySearch | `POST /admin/user/exportMemberProfileBySearch` | `552892d09a62ea767eee82cca46ff32703bd15d313b71631ebcd5bf40a0d0c63` | if (!total) return this.$message.warning('当前筛选条件下没有会员'); ; if (total > MAX_EXPORT_SIZE) { return this.$message.warning(`当前筛选条件共 ${total} 人，超过单次导出上限 ${MAX_EXPORT_SIZE} 人，请 | `src/views/member/memberList/memberList.vue#L2343-L2346` |
| `user__MemberList__c034__exportAttends` | 确 定 | `GET /admin/user/exportAttends` | `367136d6d7d8fb36be9899793d88766ea0446b49da147d7c76a1d69f803a2566` | if (!this.validateAttendExportTime()) { return } ; if (this.exportAttendsDialog.exportByFilter) { await this.confirmExportAttendsByFilter() return | `src/views/member/memberList/memberList.vue#L2422` |
| `user__MemberList__c035__exportAttendsBySearch` | confirmExportAttendsByFilter | `POST /admin/user/exportAttendsBySearch` | `bec1ddecc3b7a4246a7c33f9466b8fd9431b1908e695b590e3fd91078da3984a` | - | `src/views/member/memberList/memberList.vue#L2454` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__MemberList__c001__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/components/QuickAddOfferDialog.vue#L135` |
| `user__MemberList__c003__memberFollowTypeList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/memberList.vue#L1031` |
| `user__MemberList__c004__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/memberList.vue#L1199` |
| `user__MemberList__c009__getTagGroupList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/memberList.vue#L1288` |
| `user__MemberList__c012__getAdminByUserId` | `data.receiveSms` | `receiveSms` | 是 | - | `src/views/member/memberList/memberList.vue#L1412` |
| `user__MemberList__c012__getAdminByUserId` | `data.receiveSms` | `receiveSms` | 是 | - | `src/views/member/memberList/memberList.vue#L1413` |
| `user__MemberList__c012__getAdminByUserId` | `data.receiveSms` | `receiveSms` | 是 | - | `src/views/member/memberList/memberList.vue#L1414` |
| `user__MemberList__c012__getAdminByUserId` | `data.receiveSms` | `receiveSms` | 是 | - | `src/views/member/memberList/memberList.vue#L1415` |
| `user__MemberList__c023__getTemplateCertSet` | `data.defaultPersonalCert` | `defaultPersonalCert` | 是 | - | `src/views/member/memberList/memberList.vue#L1897` |
| `user__MemberList__c023__getTemplateCertSet` | `data.defaultCompanyCert` | `defaultCompanyCert` | 是 | - | `src/views/member/memberList/memberList.vue#L1897` |
| `user__MemberList__c028__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/memberList.vue#L2064` |
| `user__MemberList__c030__allMemberList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/memberList.vue#L2186` |
| `user__MemberList__c030__allMemberList` | `data.count` | `count` | 是 | - | `src/views/member/memberList/memberList.vue#L2187` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__allocateAdminVis`（`src/components/aboutMember/allocateAdminVis.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__migrateMemberVis`（`src/components/aboutMember/migrateMemberVis.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberExport`（`src/components/aboutMember/memberExport.vue`，确定性：`conditional`）
  - `comp__components__util__paymentRecordForm`（`src/components/util/paymentRecordForm.vue`，确定性：`conditional`）
  - `comp__views__cert__certTemplateSet`（`src/views/cert/certTemplateSet.vue`，确定性：`conditional`）
  - `comp__components__memberTags__memberTagBatchEdit`（`src/components/memberTags/memberTagBatchEdit.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__memberAnalysis`（`src/components/aboutMember/memberAnalysis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__memberFollowType`（参数：无，`src/views/member/memberList/memberList.vue#L1008-L1010`）
  - `push` → `user__committeeUserList`（参数：id，`src/views/member/memberList/memberList.vue#L1332-L1335`）
  - `push` → `path`（参数：无，`src/views/member/memberList/memberList.vue#L1950`）
  - `push` → `user__MemberAdd`（参数：branchId，`src/views/member/memberList/memberList.vue#L2222-L2225`）
  - `push` → `user__memberView`（参数：id，`src/views/member/memberList/memberList.vue#L2231-L2234`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/member/memberList/memberList.vue#L2349`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/member/memberList/memberList.vue#L2458-L2461`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/user/deleteMember & POST /admin/user/depart & POST /admin/user/batchDepart & POST /admin/user/reSort & POST /admin/user/sortByName & POST /admin/user/move & POST /admin/chamber_admin/updateAdmin & POST /admin/memberFollow/createByMember & POST /admin/memberNo/batchGenMemberNo & POST /admin/user/batchGenerateMemberRegion & POST /admin/cert/batchCreateMemberCert & POST /admin/import_exl/import & POST /admin/memberOffer/quickAddOffer`：执行会员删除、退会、排序、管理员变更、跟进、编号、区域、证书、Excel 导入、快捷添加任职等写操作，另有 `updateExpire`/`batchUpdatePayedTo` 间接批量更新有效期与已缴费至。（`src/views/member/memberList/memberList.vue#L1368`, `src/views/member/memberList/memberList.vue#L1579-L1595`, `src/views/member/memberList/memberList.vue#L1658-L1756`, `src/views/member/memberList/memberList.vue#L1818-L2038`, `src/views/member/memberList/memberList.vue#L2245-L2274`, `src/views/member/memberList/components/QuickAddOfferDialog.vue#L150-L155`）
- **[storage_write]** `local:_XHY_MEMBER_LIST_${shId}_${isAdmin}`：每次列表请求成功、兼容迁移旧搜索字段或切换左栏收起态时写入 `localStorage` 保存当前查询参数、各类型高级搜索字段及 `levelCollapsed`。（`src/views/member/memberList/memberList.vue#L1103-L1134`, `src/views/member/memberList/memberList.vue#L1644-L1651`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：单条退会弹窗中将退会附件材料上传至 COS（`typeName: 'member'`, `type: 'depart'`）。（`src/views/member/memberList/memberList.vue#L2472-L2480`）
- **[file_export]** `GET /admin/import_exl/getMemberImportExcel & GET /admin/user/exportAttends & POST /admin/user/exportMemberProfileBySearch & POST /admin/user/exportAttendsBySearch`：直接下载导入模板/勾选会员动态文件，或提交异步导出任务（会员信息 PDF 压缩包、按筛选导出会员动态）。（`src/views/member/memberList/memberList.vue#L1955-L1963`, `src/views/member/memberList/memberList.vue#L2323-L2469`）
- **[shared_component_open]** `comp__components__util__moreSearch / comp__components__xhyTable__xhyTable / comp__components__xhyTable__fieldTableColumn / comp__components__table__CustomTableColumn / comp__components__xhyForm__formList / comp__components__aboutMember__allocateAdminVis / comp__components__aboutMember__migrateMemberVis / comp__components__aboutMember__memberExport / comp__components__util__paymentRecordForm / comp__views__cert__certTemplateSet / comp__components__memberTags__memberTagBatchEdit / comp__components__aboutMember__memberAnalysis / memberDrawer / userDrawer`：挂载高级搜索、表格与动态列/列设置、动态跟进表单、批量分配管理员/迁移/导出/打标、缴费补录、证书模板设置、会员分析共 12 个共享组件，并挂载全局抽屉 `memberDrawer` 与 `userDrawer`。（`src/views/member/memberList/memberList.vue#L36-L38`, `src/views/member/memberList/memberList.vue#L90-L239`, `src/views/member/memberList/memberList.vue#L590`, `src/views/member/memberList/memberList.vue#L604-L624`）
- **[route_navigation]** `user__MemberAdd / user__memberView / user__memberFollowType / user__committeeUserList / constant__dashboard__exportTaskList`：支持跳转新增会员、会员详情、跟进类型设置、专委会关注列表、导出任务列表，以及经 `morePage(path)` 跳转 `/user/remind`、`/user/depart`。（`src/views/member/memberList/memberList.vue#L52-L53`, `src/views/member/memberList/memberList.vue#L1007-L1011`, `src/views/member/memberList/memberList.vue#L1331-L1336`, `src/views/member/memberList/memberList.vue#L1950`, `src/views/member/memberList/memberList.vue#L2214-L2235`, `src/views/member/memberList/memberList.vue#L2349`, `src/views/member/memberList/memberList.vue#L2458-L2461`）

- **边界/异常**：「导出会员信息」当前筛选条件命中 0 人或超过 2000 人上限 → 前端基于成功回包快照 `currentRequestListCount` 提前拦阻并分别提示「当前筛选条件下没有会员」或「超过单次导出上限 2000 人，请缩小筛选范围」。（`src/views/member/memberList/memberList.vue#L2324-L2333`）
- **边界/异常**：「导出会员动态」未选起止日期、结束日期早于开始日期或跨度超过一年 → `validateAttendExportTime()` 拦截提交并弹出对应 warning（按真实年历月末对齐处理闰年/月末）。（`src/views/member/memberList/memberList.vue#L2382-L2403`）
- **边界/异常**：会员导入预检报告出现未识别等级、缺失等级、重复行、无效行、空行或未识别列名 → 弹出「表格数据有错误」并展示分项预检报告，允许用户点击「等级设置」前往补充等级或取消导入（注：模板 L372 `noJobRows` 区块循环变量误写了 `previewDetail.otherJobNameList`）。（`src/views/member/memberList/memberList.vue#L349-L429`, `src/views/member/memberList/memberList.vue#L2001-L2015`）
- **边界/异常**：翻页输入页码超过 3000，或左栏人数请求 `memberJobCount` 失败 → 页码超 3000 时截断为 3000 并提示「页码大于3000，暂不支持！」；`memberJobCount` 失败或异常时清空 `jobCountKey` 缓存签名以确保下次刷新可重试。（`src/views/member/memberList/memberList.vue#L2103-L2118`, `src/views/member/memberList/memberList.vue#L2200-L2208`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：morePage(path) 存在动态路径跳转（实际模板菜单项为 /user/remind 与 /user/depart）；模板挂载的 memberDrawer / userDrawer 在本页脚本未直接显式调用 ref，主要由全局混入或行内联动复用。（`src/views/member/memberList/memberList.vue#L52-L53`, `src/views/member/memberList/memberList.vue#L620-L621`, `src/views/member/memberList/memberList.vue#L1736-L1748`, `src/views/member/memberList/memberList.vue#L1949-L1951`）
