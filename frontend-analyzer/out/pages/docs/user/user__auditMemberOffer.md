# `/user/auditMemberOffer` — 会员管理 > 任职申请

- **`pageId`**：`user__auditMemberOffer` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberOffer/auditMemberOffer.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1282-L1289`

## 一、页面概览

该页面为「会员管理 / 任职申请」审核列表页（`/user/auditMemberOffer`），左侧菜单显隐受后端 `res.path` 控制，路由守卫仅校验登录态且不按后端菜单 `res.path` 拦截 URL 直达。首屏在 `xhy-table`（`comp__components__xhyTable__xhyTable`）中分页拉取任职申请列表（`GET /admin/memberOffer/applyList`，默认筛选 `auditStatus = 0` 待审核）及审批流程节点（`GET /admin/process/getMemberApplyNodes`），并借助 `pageStateMixin` 缓存搜索条件。支持多维筛选、跳转申请字段配置页（`user__applyOfferFormList`）、导出申请记录（`GET /admin/memberOffer/exportApplyList`）、配置四项任职规则弹窗（`access-offer-type-dialog`、`apply-offer-branch-dialog`、`max-committee-offer-dialog`、`offer-payed-to-limit-dialog`）、侧边抽屉查看单位会员卡片（`member-drawer`）、弹窗查看申请人现有任职（`GET /admin/memberOffer/getUserOffers`）、查看审核记录（`process-log-vis`）、快捷结束流程（`POST /admin/process/finish`），以及跳转任职审核详情页（`user__auditOffer`）与会籍详情页（`user__memberView`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 任职申请」（`/user/auditMemberOffer`），当后端返回菜单路径包含 `/user/auditMemberOffer` 时在左侧导航栏可见并点击进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数（组件声明了可选 prop `applyType`，默认值为 `0`，路由直入时使用默认值）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/auditMemberOffer`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/user/auditMemberOffer` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「分支机构」筛选下拉仅在 `v-if="!branchIdMixin && haveBranch"`（总会视角且协会启用分支机构）时显示。
- 右上角「更多操作」下拉菜单仅在 `v-if="applyType === 0 && !branchType"`（默认任职申请类型且本地缓存 `local:branchType` 为 falsy）时显示。
- 「任职类型」列按 `row.offerSource === 1` 显示「个人」，否则显示「单位」并在 `v-if="row.companyName"` 时追加企业名（存在 `row.linkId` 时高亮可点击打开会员抽屉）。
- 「流程节点」列按 `applyStatus`（`0` 待支付/已关闭、`1` 待确认到账、`5` 等待任职审核、`10` 审批中、`20` 待表决、`30` 上传申请表、`40` 驳回重填、`60` 已通过待缴费、`61` 已通过待确认到账、`99` 已完结）与 `auditStatus`（`0` 待审核、`1` 已通过、`2` 已拒绝、`-1` 已关闭、`3` 已忽略）多分支渲染；仅当 `applyStatus === 10 && [0, 3].includes(auditStatus) && processUserBo` 且当前登录管理员在 `processUserBo.userIds` 中（`hasCurUser`）时展示审核图标并可点击直入审核。
- 操作列「审核记录」仅在 `v-if="scope.row.processUserBo"` 时显示；行内更多菜单中「会籍」受 `v-if="scope.row.linkId"` 控制，「结束流程」同时受按钮权限指令 `v-perm="'joinReview.endProcess'"` 与条件 `v-if="scope.row.processId && scope.row.applyStatus !== 99 && !branchIdMixin && !branchType"` 双重控制。
- 「任职信息」弹窗空态提示仅在 `v-if="!userOfferList.length"` 时显示；「申请流程快捷结束」弹窗底部「拒绝申请」「直接通过」按钮均绑定 `v-prevent-re-click`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用的 5 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId`（本页列表查询默认显式传 `branchId: -1` 以在总会全量查询时移除自动注入）与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 注册 `pageStateMixin` 需持久化的筛选字段列表，调用 `getBranchList()` 基于 Vuex `branchListMixin` 组装分支机构下拉选项，并调用 `getMemberApplyNodesList()` 携带 `shId`、`memberType: '1'`、`applyType: 13` 请求 `getMemberApplyNodes` 加载流程节点筛选项。（覆盖 `callId`: user__auditMemberOffer__c001__getMemberApplyNodes）；结果：成功时将流程节点列表写入 `applyNodesList`；非 0 时警告提示 `res.errmsg`。 （证据：`src/views/member/memberOffer/auditMemberOffer.vue#L347-L353`, `src/views/member/memberOffer/auditMemberOffer.vue#L377-L395`）
2. **[created]** 条件：无条件 → 调用 `requestList()`，通过 `getParams()` 汇总分页、审核状态（默认 `0` 待审核）、流程节点、分支机构（未选时 `branchId: -1`，分会视角强制 `branchIdMixin`）、关键词与审核日期范围，调用 `offerApplyList` 拉取任职申请列表。（覆盖 `callId`: user__auditMemberOffer__c002__offerApplyList）；结果：更新 `tableData`、顶部总数 `num` 与待审计数 `notAuditCount` 并渲染至 `xhy-table`。 （证据：`src/views/member/memberOffer/auditMemberOffer.vue#L352`, `src/views/member/memberOffer/auditMemberOffer.vue#L429-L455`）

## 四、用户核心交互流

### 多条件筛选、重置与分页查询任职申请列表（`filter_reset_and_paginate_apply_list`）
- **触发入口**：`分支机构 / 流程节点 / 搜索申请主体 / 审核状态 / 审核时间 / 重置 / 分页器` / `@change="handleChangeBranch" / @change="requestList" / @click="seachByAudit" / @change="seachByAudit" / @click="resetSearch" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/member/memberOffer/auditMemberOffer.vue#L7-L59`, `src/views/member/memberOffer/auditMemberOffer.vue#L204-L207`）
- **前置条件**：筛选状态支持 `0`（待审核）、`1`（已通过）、`2`（已拒绝）、`-1`（已关闭）、`3`（已忽略）；点击「重置」会将 `auditStatus` 恢复为 `0` 并清空其余筛选项。
  1. 条件：任一筛选条件变更、点击重置或调整分页时 → 除切换「流程节点」直接调用 `requestList()` 及翻页保留目标页码外，其余筛选与重置均先置 `page = 1`，再调用 `offerApplyList(params)` 刷新列表。（`callId`: user__auditMemberOffer__c002__offerApplyList） → 结果：刷新表格数据及顶部 `num`/`notAuditCount` 统计。 （`src/views/member/memberOffer/auditMemberOffer.vue#L356-L364`, `src/views/member/memberOffer/auditMemberOffer.vue#L396-L400`, `src/views/member/memberOffer/auditMemberOffer.vue#L413-L455`）

### 顶部「更多操作」字段配置、导出记录与规则弹窗设置（`more_actions_config_and_export`）
- **触发入口**：`更多操作（申请字段配置 / 导出申请记录 / 可申请类型 / 可申请机构 / 任职数量上限 / 申请缴费限制）` / `@command="handleCommand"`（`src/views/member/memberOffer/auditMemberOffer.vue#L60-L74`）
- **前置条件**：`applyType === 0 && !branchType` 成立（总会视角默认模式）。；选择「导出申请记录」需通过 `$confirm('确认要导出申请记录吗？')` 二次确认。
  1. 条件：选择命令 `config`（申请字段配置）时 → 调用 `goJoinExList()` 通过 `$router.push('/user/applyOfferFormList')` 跳转至任职申请字段配置页。 → 结果：路由切换至 `/user/applyOfferFormList`。 （`src/views/member/memberOffer/auditMemberOffer.vue#L407-L411`, `src/views/member/memberOffer/auditMemberOffer.vue#L565-L567`）
  2. 条件：选择命令 `export`（导出申请记录）并确认弹窗后 → 执行 `exportList()`，复用 `getParams()` 当前筛选条件调用 `exportApplyList(params)` 获取导出文件 URL，并赋值给 `window.location.href` 触发浏览器下载。（`callId`: user__auditMemberOffer__c005__exportApplyList） → 结果：浏览器直接下载当前筛选条件下的任职申请记录文件。 （`src/views/member/memberOffer/auditMemberOffer.vue#L562-L564`, `src/views/member/memberOffer/auditMemberOffer.vue#L583-L593`）
  3. 条件：选择命令 `accessOfferType` / `offerApplyBranch` / `maxCommitteeOffer` / `offerPayedToLimit` 时 → 分别置对应弹窗可见状态为 `true`，打开共享配置弹窗 `access-offer-type-dialog`、`apply-offer-branch-dialog`、`max-committee-offer-dialog` 或 `offer-payed-to-limit-dialog`。 → 结果：弹出对应任职申请全局规则配置对话框，由各共享组件独立读写配置接口。 （`src/views/member/memberOffer/auditMemberOffer.vue#L221-L224`, `src/views/member/memberOffer/auditMemberOffer.vue#L568-L580`）

### 点击待审核节点或「查看」进入任职申请审核详情页（`navigate_audit_or_view_offer`）
- **触发入口**：`待审核流程节点 / 操作列「查看」` / `@click="popupDialog_view(scope.row, hasCurUser(...))" / @click="lookApply_view(scope.row, ...)"`（`src/views/member/memberOffer/auditMemberOffer.vue#L136-L152`, `src/views/member/memberOffer/auditMemberOffer.vue#L176-L179`）
- **前置条件**：点击流程节点进入审核需满足 `scope.row.processUserBo` 存在且 `hasCurUser(scope.row.processUserBo.userIds)` 为真（当前登录管理员在审批人名单中）。
  1. 条件：点击待审核流程节点且 `canAuth` 为真时 → 执行 `popupDialog_view` 调用 `$router.push({ path: '/user/auditOffer', query: { id: row.id } })`。 → 结果：以可审核模式打开任职申请审核详情页。 （`src/views/member/memberOffer/auditMemberOffer.vue#L457-L465`）
  2. 条件：点击行内「查看」按钮时 → 执行 `lookApply_view` 跳转 `/user/auditOffer`，携带 `id: row.id` 与 `onlyLook`（当前用户非该节点审批人时为 `1`，否则为 `0`）。 → 结果：根据审批权限以只读或可操作模式进入 `/user/auditOffer`。 （`src/views/member/memberOffer/auditMemberOffer.vue#L466-L474`）

### 查看申请人现有任职、审核记录、会员抽屉与会籍详情（`view_user_offers_and_member_info`）
- **触发入口**：`查看任职 / 审核记录 / 单位名称链接 / 行更多菜单「会籍」` / `@click="viewUserOffers(scope.row)" / @click="showProcessLog(...)" / @click="row.linkId && openMemberCard(row)" / @command="cmd => handleRowCommand(cmd, scope.row)"`（`src/views/member/memberOffer/auditMemberOffer.vue#L96-L100`, `src/views/member/memberOffer/auditMemberOffer.vue#L181-L198`）
- **前置条件**：「查看任职」要求解析出的 `memberId` 或 `userId` 至少有一个非 0。；「审核记录」要求 `scope.row.processUserBo` 存在且 `processId` 非空。；打开会员抽屉及「会籍」菜单项要求 `row.linkId` 非空。
  1. 条件：点击「查看任职」且 `memberId || userId` 有效时 → 打开「任职信息」弹窗，携带 `shId`、`memberId`、`userId`、`memberType` 调用 `getUserOffers` 查询该申请人在协会及各分支机构的全部任职。（`callId`: user__auditMemberOffer__c003__getUserOffers） → 结果：弹窗表格渲染 `userOfferList`（无数据时显示「暂无任职信息」）；异常时提示「获取任职信息失败」。 （`src/views/member/memberOffer/auditMemberOffer.vue#L225-L240`, `src/views/member/memberOffer/auditMemberOffer.vue#L490-L510`）
  2. 条件：点击「审核记录」且 `processId` 非空时 → 调用 `this.$refs['processLogVis'].showProcessLog(processId)` 打开共享审批日志弹窗。 → 结果：展示当前申请单的完整审批流转记录并支持导出审批单。 （`src/views/member/memberOffer/auditMemberOffer.vue#L217`, `src/views/member/memberOffer/auditMemberOffer.vue#L512-L516`）
  3. 条件：点击单位任职行的企业名（`row.linkId` 存在）时 → 执行 `openMemberCard(row)` 调用 `this.$refs.memberDrawer?.openDrawer({ memberId: row.linkId })`。 → 结果：右侧滑出会员名片抽屉展示该单位会员档案。 （`src/views/member/memberOffer/auditMemberOffer.vue#L219`, `src/views/member/memberOffer/auditMemberOffer.vue#L485-L488`）
  4. 条件：点击行更多菜单「会籍」（`command === 'membership'`）时 → 执行 `lookMemberView(row)` 跳转 `/user/memberView`，携带 `query: { id: row.linkId }`。 → 结果：进入该会员的会籍详情页。 （`src/views/member/memberOffer/auditMemberOffer.vue#L368-L370`, `src/views/member/memberOffer/auditMemberOffer.vue#L476-L483`）

### 快捷结束任职申请审批流程（直接通过或拒绝申请）（`quick_end_offer_process`）
- **触发入口**：`行更多菜单「结束流程」 / 弹窗「拒绝申请」「直接通过」` / `handleRowCommand('endProcess', scope.row) / @click="cancelEndProcessDialog" / @click="confirmEndProcessDialog"`（`src/views/member/memberOffer/auditMemberOffer.vue#L196`, `src/views/member/memberOffer/auditMemberOffer.vue#L209-L215`）
- **前置条件**：当前账号具备按钮权限 `joinReview.endProcess`，且 `scope.row.processId && scope.row.applyStatus !== 99 && !branchIdMixin && !branchType`。；`endProcessObj.currentProcessId` 非空。
  1. 条件：选择行更多菜单「结束流程」时 → 执行 `openEndProcessDialog(row.processId)` 记录 `currentProcessId`、清空原因输入框并打开「申请流程快捷结束」弹窗。 → 结果：展示原因输入框及「拒绝申请」「直接通过」按钮。 （`src/views/member/memberOffer/auditMemberOffer.vue#L371-L373`, `src/views/member/memberOffer/auditMemberOffer.vue#L517-L523`）
  2. 条件：点击「拒绝申请」（`auditStatus = -1`）或「直接通过」（`auditStatus = 1`）且 `currentProcessId` 非空时 → 调用 `processFinish({ processId, shId, auditRemark, auditStatus })` 直接完结审批流程。（`callId`: user__auditMemberOffer__c004__processFinish） → 结果：展示成功或警告提示，重置并关闭弹窗；若 `res.errno === 0` 则刷新申请列表。 （`src/views/member/memberOffer/auditMemberOffer.vue#L525-L558`）
  3. 条件：仅在 `processFinish` 返回 `res.errno === 0` 时 → 重新调用 `requestList()` 请求 `offerApplyList` 刷新列表。（`callId`: user__auditMemberOffer__c002__offerApplyList） → 结果：列表状态与待审计数同步更新。 （`src/views/member/memberOffer/auditMemberOffer.vue#L545-L547`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__auditMemberOffer__c001__getMemberApplyNodes` | getMemberApplyNodesList | `GET /admin/process/getMemberApplyNodes` | `94ef2902de4ff729066888eabb94c3ae315450ec5ea280dda909aee943d449af` | - | `src/views/member/memberOffer/auditMemberOffer.vue#L378` |
| `user__auditMemberOffer__c002__offerApplyList` | 请选择流程节点 | `GET /admin/memberOffer/applyList` | `e2dccda85e5da26ebc727af2f81a64e12864aa2a56bc4ef1328528ea2d82e368` | - | `src/views/member/memberOffer/auditMemberOffer.vue#L451` |
| `user__auditMemberOffer__c003__getUserOffers` | 查看任职 | `GET /admin/memberOffer/getUserOffers` | `bcd041804cd30ea68d17ef99805702ec7f61dd71f0a1d876474aa22399975d00` | if (!memberId && !userId) return this.$message.warning('无法获取申请人信息'); | `src/views/member/memberOffer/auditMemberOffer.vue#L500-L505` |
| `user__auditMemberOffer__c004__processFinish` | processFinish | `POST /admin/process/finish` | `a214973286bc31be4b2e1437750431f5d4a70aa2612c01f20fb95ba36e7b382e` | if (!currentProcessId) return this.$message.warning('当前流程不存在'); | `src/views/member/memberOffer/auditMemberOffer.vue#L543` |
| `user__auditMemberOffer__c005__exportApplyList` | exportList | `GET /admin/memberOffer/exportApplyList` | `469951d089de83737bdbdbf9cced9eee209aead974dc50342307301e5b26a3d3` | - | `src/views/member/memberOffer/auditMemberOffer.vue#L591` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__xhyDrawer__memberDrawer`（`src/components/xhyDrawer/memberDrawer.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__accessOfferTypeDialog`（`src/components/aboutMember/accessOfferTypeDialog.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__applyOfferBranchDialog`（`src/components/aboutMember/applyOfferBranchDialog.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__maxCommitteeOfferDialog`（`src/components/aboutMember/maxCommitteeOfferDialog.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__offerPayedToLimitDialog`（`src/components/aboutMember/offerPayedToLimitDialog.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `user__applyOfferFormList`（参数：无，`src/views/member/memberOffer/auditMemberOffer.vue#L408-L410`）
  - `push` → `user__auditOffer`（参数：id，`src/views/member/memberOffer/auditMemberOffer.vue#L459-L464`）
  - `push` → `user__auditOffer`（参数：id, onlyLook，`src/views/member/memberOffer/auditMemberOffer.vue#L467-L473`）
  - `push` → `user__memberView`（参数：id，`src/views/member/memberOffer/auditMemberOffer.vue#L477-L482`）

## 七、副作用与异常边界

- **[route_navigation]** `user__applyOfferFormList`：点击「更多操作 -> 申请字段配置」跳转至 `/user/applyOfferFormList`。（`src/views/member/memberOffer/auditMemberOffer.vue#L407-L411`）
- **[route_navigation]** `user__auditOffer`：点击待审核流程节点或「查看」按钮跳转至 `/user/auditOffer`（传入 `id` 及可选 `onlyLook`）。（`src/views/member/memberOffer/auditMemberOffer.vue#L459-L473`）
- **[route_navigation]** `user__memberView`：点击行更多菜单「会籍」跳转至 `/user/memberView`（传入 `id: row.linkId`）。（`src/views/member/memberOffer/auditMemberOffer.vue#L477-L482`）
- **[file_export]** `GET /admin/memberOffer/exportApplyList`：确认导出后请求导出链接并赋值 `window.location.href` 触发浏览器文件下载。（`src/views/member/memberOffer/auditMemberOffer.vue#L590-L592`）
- **[api_mutation]** `POST /admin/process/finish`：在快捷结束弹窗中强制直接通过或拒绝未完结的任职审批流程。（`src/views/member/memberOffer/auditMemberOffer.vue#L543`）
- **[shared_component_open]** `comp__components__xhyDrawer__memberDrawer`：点击单位任职行中的企业名时打开右侧会员名片抽屉。（`src/views/member/memberOffer/auditMemberOffer.vue#L485-L488`）
- **[shared_component_open]** `comp__components__declaration__processLogVis`：点击行「审核记录」时打开审批日志弹窗。（`src/views/member/memberOffer/auditMemberOffer.vue#L512-L516`）
- **[shared_component_open]** `comp__components__aboutMember__accessOfferTypeDialog`：通过顶部「更多操作」打开可申请类型配置弹窗（同组还支持打开 `apply-offer-branch-dialog`、`max-committee-offer-dialog`、`offer-payed-to-limit-dialog`）。（`src/views/member/memberOffer/auditMemberOffer.vue#L221-L224`, `src/views/member/memberOffer/auditMemberOffer.vue#L568-L580`）

- **边界/异常**：切换「流程节点」下拉框时未重置页码 → `el-select` 直接绑定 `@change="requestList"` 而未像其他筛选项一样经 `seachByAudit` 重置 `page = 1`，若当前处于第 2 页及以上切换节点可能出现空页。（`src/views/member/memberOffer/auditMemberOffer.vue#L19-L21`, `src/views/member/memberOffer/auditMemberOffer.vue#L424-L427`）
- **边界/异常**：点击「查看任职」时目标行既无有效 `linkId` 也无有效 `subjectId`/`opUser` → `viewUserOffers` 校验 `!memberId && !userId` 后直接弹出警告「无法获取申请人信息」，不打开弹窗也不请求接口；若接口抛错则捕获并提示「获取任职信息失败」。（`src/views/member/memberOffer/auditMemberOffer.vue#L491-L509`）
- **边界/异常**：快捷结束流程时 `currentProcessId` 为空或非当前审批人点击待审核节点 → `processFinish` 提示「当前流程不存在」并中止；`popupDialog_view` 在 `!canAuth` 时直接 `return` 不跳转。（`src/views/member/memberOffer/auditMemberOffer.vue#L457-L458`, `src/views/member/memberOffer/auditMemberOffer.vue#L534-L535`）
- **边界/异常**：审核时间范围清空后 `auditSearchTimes` 为 `null` → `getParams()` 判断 `if (this.auditSearchTimes)` 跳过赋值 `startTime`/`endTime`，避免读取空数组下标报错。（`src/views/member/memberOffer/auditMemberOffer.vue#L442-L445`）

## 八、待核实项与不确定性

- 无显式不确定项。
