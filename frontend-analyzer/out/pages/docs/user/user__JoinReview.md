# `/user/JoinReview` — 会员管理 > 入会审核

- **`pageId`**：`user__JoinReview` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/audit/joinReview.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1161-L1169`

## 一、页面概览

「入会审核」页面位于「会员管理 → 入会审核」（路由 `/user/JoinReview`），是协会及分支机构处理入会申请审批、多维筛选、代支付上传凭证、批量审核/批量结束流程、再次通知缴费、导出申请表与记录以及进入各类入会/退会配置的核心工作台。该路由受后端 `res.path` 控制左侧菜单显隐，但 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达。页面首屏并发拉取变更审核角标、流程节点、申请类型模板与入会申请列表，集成 6 个共享子组件及 `userDrawer`/`memberDrawer` 全局抽屉，覆盖 12 处后端接口调用与 7 个下游跳转路由。

## 二、四层权限与入口约束

- **访问入口**：已登录管理员通过左侧菜单「会员管理 → 入会审核」或直接访问 URL `/user/JoinReview` 进入（页面混入 `pageStateMixin` 持久化筛选与分页状态）。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/JoinReview`） · 静态隐藏：`False`
- 路由位于 `asyncRouterMap`，静态配置 `meta.title = '入会审核'` 且未静态隐藏，由 `getAddRoute` 依据后端 `res.path`（`/user/JoinReview`）控制左侧菜单显隐，仅影响左侧导航展示。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 非白名单路由，需已登录（未登录由 `beforeEach` 跳转 `/login`）。
- 无 `meta.adminPerm` 级别限制，无 `proRouter` 物理路由裁剪，路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，登录后可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「更多操作」下拉菜单仅在 `applyType === 0 && !branchType`（总会标准入会审核视角）时展示，其中「入会字段配置」「退会字段配置」需 `v-permission="3"`；「入驻申请配置」按钮仅在 `applyType === 12` 时展示。
- 高级筛选面板中「分支机构」下拉仅在 `!branchIdMixin && haveBranch` 时显示；「申请类型」选项经 `filteredApplyTypeList` 按 `$allowMemberType(item.memberType)` 裁剪。
- 批量操作栏中「批量审核」需 `!branchIdMixin && !branchType`；「批量结束」需 `!branchIdMixin && !branchType` 且具备 `v-perm="'joinReview.endProcess'"`；「再次通知缴费」仅在 `applyType === 0` 时显示；表格复选框仅对存在 `row.processId` 的行可选。
- 流程节点列按 `applyStatus`（`0` 待支付/已关闭、`1` 待确认到账、`5` 等待任职审核、`10` 审核中/已忽略、`20` 待表决、`30` 上传申请表、`40` 驳回重填、`60` 已通过待缴费、`61` 已通过待确认到账、`99` 已通过/已拒绝）条件展示；其中 `applyStatus === 0 && auditStatus === 0` 展示代支付图标；`applyStatus === 10` 且当前管理员在 `processUserBo.userIds` 中时展示审核图标并允许点击进入审核。
- 行操作列「审核记录」仅在 `scope.row.processUserBo` 存在时展示；更多下拉中「申请表」由 `shouldShowApplyReport(row)` 依据 `applyTypeTemplateMap` 判断，「关闭」仅在 `!processId && applyStatus === 0 && auditStatus !== -1` 时展示，「会员证」仅在 `memberCertId && memberCertId !== '0' && branchId === 0` 时展示，「结束流程」需 `processId && applyStatus !== 99 && !branchIdMixin && !branchType` 且具备 `v-perm="'joinReview.endProcess'"`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：12 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 12 处前端调用点全部命中后端契约（共 12 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 注册 `needSetDataKeyMixin` 持久化筛选键并组装本地分支机构选项 `getBranchList()`；同时调用 `getAuditMemberNum()` 请求 `memberChangeList({ shId, page, size, auditStatus: 0 })` 获取待审核变更申请角标数。（覆盖 `callId`: user__JoinReview__c002__memberChangeList）；结果：成功时将 `data.total` 写入 `auditMemberNum`；同时初始化筛选栏中的 `branchList`。 （证据：`src/views/member/audit/joinReview.vue#L501-L509`, `src/views/member/audit/joinReview.vue#L556-L587`）
2. **[created]** 条件：无条件 → 调用 `getMemberApplyNodesList()` 请求 `getMemberApplyNodes({ shId, memberType, applyType: 11 })` 拉取入会流程节点筛选选项。（覆盖 `callId`: user__JoinReview__c001__getMemberApplyNodes）；结果：将返回的流程节点列表写入 `applyNodesList` 供高级筛选使用。 （证据：`src/views/member/audit/joinReview.vue#L506`, `src/views/member/audit/joinReview.vue#L532-L538`）
3. **[created]** 条件：无条件 → 调用 `await getApplyTypes()` 请求 `applyTypes({ shId })` 获取申请类型及 Word 申请表模板映射。（覆盖 `callId`: user__JoinReview__c011__applyTypes）；结果：填充 `applyTypeList` 与 `applyTypeTemplateMap`；若已持久化的 `applyTypeId` 不在当前允许的会员类型范围内则清空。 （证据：`src/views/member/audit/joinReview.vue#L507`, `src/views/member/audit/joinReview.vue#L1020-L1040`）
4. **[created]** 条件：在 `getApplyTypes()` 完成后执行 → 调用 `requestList()` 请求 `applyUserList`（`GET /admin/apply_user/list`），按审核状态、关键字、流程节点、时间段、分支机构、申请类型及分会管理员锁定 `branchIdMixin` 拉取入会申请分页数据。（覆盖 `callId`: user__JoinReview__c003__applyUserList）；结果：将 `list`、`count`、`notAuditCount` 写入表格与计数栏，并按 `payActualFee` 与 `payType`（1 小程序/2 支付宝/3 对公转账/5 微信支付）格式化 `payInfo` 字段。 （证据：`src/views/member/audit/joinReview.vue#L508`, `src/views/member/audit/joinReview.vue#L637-L691`）

## 四、用户核心交互流

### 多条件筛选、高级筛选与分页查询申请列表（`filter_search_and_paginate`）
- **触发入口**：`审核状态 / 关键字搜索 / 筛选展开 / 重置 / 流程节点 / 审核时间 / 分支机构 / 申请类型 / 分页器` / `seachByAudit / toggleAdvancedSearch / resetSearch / requestList / handleChangeBranch / changeApplyType / handleCurrentChange / handleSizeChange`（`src/views/member/audit/joinReview.vue#L9-L32`, `src/views/member/audit/joinReview.vue#L57-L98`, `src/views/member/audit/joinReview.vue#L239-L242`）
  1. 条件：仅在切换「申请类型」（`changeApplyType`）时触发 → 同步更新 `memberType`、清空 `applyNodeId`，并调用 `getMemberApplyNodesList()` 重新拉取该申请类型对应的流程节点。（`callId`: user__JoinReview__c001__getMemberApplyNodes） → 结果：流程节点下拉选项按最新申请类型刷新。 （`src/views/member/audit/joinReview.vue#L624-L630`）
  2. 条件：筛选条件变化、重置或分页切换时 → 必要时重置 `page = 1` 并调用 `requestList()` 请求 `GET /admin/apply_user/list`。（`callId`: user__JoinReview__c003__applyUserList） → 结果：刷新表格数据、总条数 `num` 与待审核数 `notAuditCount`。 （`src/views/member/audit/joinReview.vue#L516-L526`, `src/views/member/audit/joinReview.vue#L569-L573`, `src/views/member/audit/joinReview.vue#L613-L691`）

### 查看/审核入会申请、查看审核记录与渠道/会员抽屉（`view_or_audit_application`）
- **触发入口**：`流程节点（待审核）/ 查看 / 审核记录 / 渠道来源姓名 / 编辑渠道来源图标` / `popupDialog_view / lookApply_view / showProcessLog / drawerOpen / handleEditShare`（`src/views/member/audit/joinReview.vue#L139-L145`, `src/views/member/audit/joinReview.vue#L173-L189`, `src/views/member/audit/joinReview.vue#L214-L221`）
- **前置条件**：点击流程节点进入审核需当前管理员在 `processUserBo.userIds` 中（`hasCurUser`）；字段可编辑权限由 `$perm('joinReview.editField')` 决定。
  1. 条件：点击可审核流程节点或「查看」按钮 → 通过 `$router.push` 跳转至 `/user/AuditUser`，透传 `id`、`editDisabled`（及查看模式下的 `onlyLook`）。 → 结果：进入入会申请详情/审核页。 （`src/views/member/audit/joinReview.vue#L588-L591`, `src/views/member/audit/joinReview.vue#L694-L715`）
  2. 条件：点击「审核记录」或「编辑渠道来源」或渠道来源推荐人姓名 → 分别调用 `processLogVis.showProcessLog(processId)`、打开 `editChannelSource.open({ id: row.id })`（保存成功后触发 `requestList`），或调用 `drawerOpen({ type: 'toUser', idObj: { userId: row.shareUser } })` 打开用户/会员侧滑抽屉（`userDrawer` / `memberDrawer`）。 → 结果：在当前页弹窗/抽屉内展示审批流转记录、修改推荐渠道或查看推荐人档案。 （`src/views/member/audit/joinReview.vue#L139-L145`, `src/views/member/audit/joinReview.vue#L274-L294`, `src/views/member/audit/joinReview.vue#L779-L783`, `src/views/member/audit/joinReview.vue#L1016-L1018`）

### 行内更多操作：下载申请表、关闭未入流申请、编辑会员证、单条结束流程（`row_more_actions`）
- **触发入口**：`行操作更多（•••）→ 申请表 / 关闭 / 会员证 / 结束流程` / `@command="cmd => handleRowCommand(cmd, scope.row)"`（`src/views/member/audit/joinReview.vue#L223-L233`, `src/views/member/audit/joinReview.vue#L540-L555`）
- **前置条件**：各菜单项受行状态、`applyTypeTemplateMap`、`memberCertId`、`branchId` 及 `v-perm="'joinReview.endProcess'"` 门控。
  1. 条件：选择「申请表」并经 `$confirm` 确认 → 调用 `downloadFile(row)` 请求 `exportApplyInfoToWord({ shId, applyId: row.id })`。（`callId`: user__JoinReview__c004__exportApplyInfoToWord） → 结果：返回文件地址时通过 `window.location.href = res.data` 触发 Word 申请表下载；为空或失败时提示错误。 （`src/views/member/audit/joinReview.vue#L722-L766`）
  2. 条件：选择「关闭」且 `row.id` 存在并经 `$confirm` 确认 → 直接调用 `this.$http.get('/apply_user/' + row.id + '/closeApply', { shId: this.$store.state.shId })` 关闭待支付申请。（`callId`: user__JoinReview__c005__closeApply） → 结果：成功时提示并调用 `requestList()` 刷新列表；取消时提示「已取消！」。 （`src/views/member/audit/joinReview.vue#L768-L778`）
  3. 条件：选择「会员证」且 `row.memberCertId` 存在 → 调用共享组件 `this.$refs.certRef.editCertOpen({ mcId: row.memberCertId })` 打开证书编辑弹窗。 → 结果：进入该会员申请关联会员证的查看与编辑弹窗。 （`src/views/member/audit/joinReview.vue#L272`, `src/views/member/audit/joinReview.vue#L593-L598`）
  4. 条件：选择「结束流程」打开快捷结束弹窗、选择操作类型（拒绝入会 `-1` / 完成入会 `1`）并点击「确定」 → 调用 `processFinish({ processId, shId, auditRemark, auditStatus })` 结束单条入会流程。（`callId`: user__JoinReview__c009__processFinish） → 结果：提示执行结果，成功时刷新列表，并重置关闭弹窗。 （`src/views/member/audit/joinReview.vue#L244-L270`, `src/views/member/audit/joinReview.vue#L784-L826`, `src/views/member/audit/joinReview.vue#L903-L932`）

### 批量审核、批量结束流程与批量再次通知缴费（`batch_audit_end_and_resend_pay`）
- **触发入口**：`批量审核 / 批量结束 / 再次通知缴费` / `openEndProcessDialog('batchAudit' | 'batchEnd') -> confirmEndProcessDialog / batchResendPayNotice`（`src/views/member/audit/joinReview.vue#L102-L106`, `src/views/member/audit/joinReview.vue#L268`）
- **前置条件**：需勾选至少一条表格记录；批量审核要求所选记录位于同一流程节点（`nodeIds.length <= 1`）；再次通知缴费要求所选记录均为会费缴纳节点待缴费状态（`applyStatus === 0 && processUserBo?.nodeType === 'memberPay'`）并经 `$confirm` 确认。
  1. 条件：点击「批量审核」或「批量结束」，在弹窗中选择操作类型并点击「确定」 → `processFinish()` 检测到 `endProcessObj.batchType` 非空后转交 `processFinishBatch(auditStatus)`，按类型间接调用 `processBatchAudit`（带同节点校验及 `curNodeId`）或 `processBatchFinish`。（`callId`: user__JoinReview__c006__processBatchAudit, user__JoinReview__c007__processBatchFinish） → 结果：批量提交审核或结束流程，成功后刷新列表并重置关闭弹窗。 （`src/views/member/audit/joinReview.vue#L784-L857`, `src/views/member/audit/joinReview.vue#L903-L904`）
  2. 条件：点击「再次通知缴费」且全部选中记录校验通过并确认发送 → 开启全屏 loading，调用 `batchResendPayNotice({ shId, applyIds })` 重新推送缴费通知。（`callId`: user__JoinReview__c008__batchResendPayNotice） → 结果：成功时提示「缴费通知发送成功」；失败或异常时给出提示，并在 `finally` 关闭 loading。 （`src/views/member/audit/joinReview.vue#L859-L901`）

### 管理员代支付（上传支付凭证并提交）（`pay_by_admin`）
- **触发入口**：`待支付旁的代支付图标 / 上传凭证 / 代支付弹窗「确定」` / `@click="openPayByAdminDialog(scope.row)" / :http-request="httpRequestCos" / @click="confirmPayByAdmin"`（`src/views/member/audit/joinReview.vue#L162-L165`, `src/views/member/audit/joinReview.vue#L297-L327`）
- **前置条件**：目标申请需处于 `applyStatus === 0 && auditStatus === 0`（待支付）。；提交前必须至少上传一张支付凭证图片（`payTicket` 非空）。
  1. 条件：打开代支付弹窗并选择 `.jpg/.jpeg/.png` 图片上传 → 调用 `cosUploadFile(file, 'pay', 'payTicket')` 上传支付凭证至 COS，将返回地址逗号拼接至 `payByAdminDialog.payTicket`（支持预览与删除单张凭证）。 → 结果：弹窗中回显已上传的支付凭证缩略图列表。 （`src/views/member/audit/joinReview.vue#L300-L320`, `src/views/member/audit/joinReview.vue#L1043-L1049`, `src/views/member/audit/joinReview.vue#L1079-L1096`）
  2. 条件：支付凭证非空且点击「确定」 → 调用 `payByAdmin({ applyId, payTicket })` 提交代支付。（`callId`: user__JoinReview__c012__payByAdmin） → 结果：成功时提示「代支付成功」、关闭重置弹窗并调用 `requestList()` 刷新列表；失败或异常时弹出提示。 （`src/views/member/audit/joinReview.vue#L1052-L1076`）

### 顶部「更多操作」：导出申请记录、公函/机构配置与跨页跳转（`more_operations_export_and_config`）
- **触发入口**：`更多操作下拉项 / 入驻申请配置` / `@command="handleCommand" / @click="setJoinEx"`（`src/views/member/audit/joinReview.vue#L33-L53`, `src/views/member/audit/joinReview.vue#L934-L970`）
- **前置条件**：「更多操作」仅在 `applyType === 0 && !branchType` 时可见；「入驻申请配置」仅在 `applyType === 12` 时可见。
  1. 条件：选择「导出申请记录」并经 `$confirm` 确认 → 开启全屏 loading，按当前全部筛选条件调用 `exportApplyUser(params)` 请求 `GET /admin/apply_user/export`。（`callId`: user__JoinReview__c010__exportApplyUser） → 结果：成功时通过 `window.location.href = res.data` 下载导出文件；失败时关闭 loading 并给出提示。 （`src/views/member/audit/joinReview.vue#L936-L938`, `src/views/member/audit/joinReview.vue#L972-L1014`）
  2. 条件：选择「入会申请缴费公函设置」「缴纳会费缴费公函设置」或「可申请机构」 → 分别调用 `officialLetterSetting.open(1)`、`officialLetterSetting.open(2)` 或置 `memberApplyBranchDialogVisible = true` 打开共享配置弹窗 `apply-offer-branch-dialog`。 → 结果：在当前页打开对应缴费公函或可申请机构范围配置弹窗。 （`src/views/member/audit/joinReview.vue#L278-L285`, `src/views/member/audit/joinReview.vue#L960-L968`）
  3. 条件：选择配置/补录跳转菜单项或点击「入驻申请配置」 → 分别执行 `$router.push` 跳转：`config` → `/user/joinExList`、`departConfig` → `/user/departExList`、`duction` → `/user/preface`、`departDuction` → `/user/departPreface`、`memberSupplementAudit` → `/user/memberSupplementAudit`、「入驻申请配置」 → `/user/setJoinEx?applyType=...`。 → 结果：进入对应的入会/退会字段配置、前言配置、补录审核或入驻申请配置页面。 （`src/views/member/audit/joinReview.vue#L600-L611`, `src/views/member/audit/joinReview.vue#L939-L959`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__JoinReview__c001__getMemberApplyNodes` | getMemberApplyNodesList | `GET /admin/process/getMemberApplyNodes` | `94ef2902de4ff729066888eabb94c3ae315450ec5ea280dda909aee943d449af` | - | `src/views/member/audit/joinReview.vue#L533` |
| `user__JoinReview__c002__memberChangeList` | getAuditMemberNum | `GET /admin/changeApply/list` | `b91b9ec7379d664b9a704e8709bc9e91dd8c734aa564e5a2cc2d06a6c101002c` | - | `src/views/member/audit/joinReview.vue#L582` |
| `user__JoinReview__c003__applyUserList` | 请选择 | `GET /admin/apply_user/list` | `ce08ed30f64c7d8be314f08d0f53e5c7c55d5c4c7ab8ef086d7b7013f4bc6b5c` | - | `src/views/member/audit/joinReview.vue#L658` |
| `user__JoinReview__c004__exportApplyInfoToWord` | downloadFile | `GET /admin/user_apply_config/exportApplyInfoToWord` | `fc61364f09d9b624fada71cac5e74ea8f228120a09508bf959e4d5f7e9c5a48e` | - | `src/views/member/audit/joinReview.vue#L746-L749` |
| `user__JoinReview__c005__closeApply` | closeApply | `GET /admin/apply_user/{*}/closeApply` | `dfa560c547bdfde36fc8ad8e88073b86a4c7d5210febcc33df76d8ca0ca6de4d` | if (!row \|\| !row.id) return; | `src/views/member/audit/joinReview.vue#L771` |
| `user__JoinReview__c006__processBatchAudit` | processFinishBatch | `POST /admin/process/batchAudit` | `f91bb255b58700db01a796450effeb26aca02c62c7e575f9ece4758007080ea1` | if (this.endProcessObj.batchType === 'batchAudit') | `src/views/member/audit/joinReview.vue#L851` |
| `user__JoinReview__c007__processBatchFinish` | processFinishBatch | `POST /admin/process/batchFinish` | `0b804f4789b9193360054f813431e783352ea156602fd0295b28ae91168c33c0` | else of if (this.endProcessObj.batchType === 'batchAudit') | `src/views/member/audit/joinReview.vue#L851` |
| `user__JoinReview__c008__batchResendPayNotice` | 再次通知缴费 | `POST /admin/apply_user/batchResendPayNotice` | `2a0dfbafb65ee90795a7690ea5d42274eb7894adaa35de754f2551ee8b5a67d4` | if (hasInvalidRecord) { return this.$message.warning('仅支持会费缴纳节点待缴费状态的申请记录') } | `src/views/member/audit/joinReview.vue#L889-L892` |
| `user__JoinReview__c009__processFinish` | processFinish | `POST /admin/process/finish` | `a214973286bc31be4b2e1437750431f5d4a70aa2612c01f20fb95ba36e7b382e` | if (this.endProcessObj.batchType) return this.processFinishBatch(auditStatus) ; if (!currentProcessId) return this.$message.warning('当前流程不存在'); | `src/views/member/audit/joinReview.vue#L916` |
| `user__JoinReview__c010__exportApplyUser` | exportList | `GET /admin/apply_user/export` | `5e6988bbed2ae4fa33414047d866449f22a06d627bca77d1bdd1a1a310114f80` | - | `src/views/member/audit/joinReview.vue#L1002` |
| `user__JoinReview__c011__applyTypes` | getApplyTypes | `GET /admin/user_apply_config/applyTypes` | `9802f3a2a039b866a60e1f8b070eecf674b1d523ff1c947b6e01dcb4e6f11005` | - | `src/views/member/audit/joinReview.vue#L1022` |
| `user__JoinReview__c012__payByAdmin` | 确定 | `POST /admin/apply_user/payByAdmin` | `4600987e3e2a3268eaa06a5586ccb23e7e862bc8df28dde034df1ce29aba920b` | if (!payTicket) { return this.$message.warning('请上传支付凭证') } | `src/views/member/audit/joinReview.vue#L1058` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__JoinReview__c002__memberChangeList` | `data.total` | `total` | 是 | - | `src/views/member/audit/joinReview.vue#L586` |
| `user__JoinReview__c003__applyUserList` | `data.list` | `list` | 是 | - | `src/views/member/audit/joinReview.vue#L661` |
| `user__JoinReview__c003__applyUserList` | `data.count` | `count` | 是 | - | `src/views/member/audit/joinReview.vue#L662` |
| `user__JoinReview__c003__applyUserList` | `data.notAuditCount` | `notAuditCount` | 是 | - | `src/views/member/audit/joinReview.vue#L663` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__certComponents__addOrEditCert`（`src/components/certComponents/addOrEditCert.vue`，确定性：`conditional`）
  - `comp__components__declaration__processLogVis`（`src/components/declaration/processLogVis.vue`，确定性：`conditional`）
  - `comp__components__channelSource__editChannelSource`（`src/components/channelSource/editChannelSource.vue`，确定性：`conditional`）
  - `comp__components__officialLetter__officialLetterSetting`（`src/components/officialLetter/officialLetterSetting.vue`，确定性：`conditional`）
  - `comp__components__aboutMember__applyOfferBranchDialog`（`src/components/aboutMember/applyOfferBranchDialog.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `user__setJoinEx`（参数：applyType，`src/views/member/audit/joinReview.vue#L601-L604`）
  - `push` → `user__joinExList`（参数：无，`src/views/member/audit/joinReview.vue#L608-L610`）
  - `push` → `user__AuditUser`（参数：id, editDisabled，`src/views/member/audit/joinReview.vue#L696-L702`）
  - `push` → `user__AuditUser`（参数：id, onlyLook, editDisabled，`src/views/member/audit/joinReview.vue#L707-L714`）
  - `push` → `user__departExList`（参数：无，`src/views/member/audit/joinReview.vue#L943`）
  - `push` → `user__preface`（参数：无，`src/views/member/audit/joinReview.vue#L946-L948`）
  - `push` → `user__departPreface`（参数：无，`src/views/member/audit/joinReview.vue#L951-L953`）
  - `push` → `user__memberSupplementAudit`（参数：无，`src/views/member/audit/joinReview.vue#L956-L958`）

## 七、副作用与异常边界

- **[api_mutation]** `GET /admin/apply_user/{*}/closeApply & POST /admin/process/finish & POST /admin/apply_user/batchResendPayNotice & POST /admin/apply_user/payByAdmin`：执行关闭待支付申请、快捷结束流程、批量补发缴费通知及管理员代支付写操作；批量审核与批量结束通过间接引用调用 `processBatchAudit`/`processBatchFinish`。（`src/views/member/audit/joinReview.vue#L768-L778`, `src/views/member/audit/joinReview.vue#L849-L923`, `src/views/member/audit/joinReview.vue#L1052-L1067`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFile`：代支付弹窗将支付凭证图片上传至 COS（`pay/payTicket`）。（`src/views/member/audit/joinReview.vue#L1079-L1083`）
- **[file_export]** `GET /admin/user_apply_config/exportApplyInfoToWord & GET /admin/apply_user/export`：导出单条 Word 入会申请表或按当前筛选条件导出申请记录，通过 `window.location.href` 触发浏览器下载。（`src/views/member/audit/joinReview.vue#L742-L766`, `src/views/member/audit/joinReview.vue#L972-L1014`）
- **[shared_component_open]** `comp__components__xhyTable__xhyTable / comp__components__certComponents__addOrEditCert / comp__components__declaration__processLogVis / comp__components__channelSource__editChannelSource / comp__components__officialLetter__officialLetterSetting / comp__components__aboutMember__applyOfferBranchDialog`：嵌入表格并按需唤起会员证编辑、审批日志、渠道来源编辑、缴费公函设置、可申请机构配置弹窗以及全局 `userDrawer`/`memberDrawer` 抽屉。（`src/views/member/audit/joinReview.vue#L99-L100`, `src/views/member/audit/joinReview.vue#L272-L294`）
- **[route_navigation]** `user__AuditUser / user__joinExList / user__departExList / user__preface / user__departPreface / user__memberSupplementAudit / user__setJoinEx`：跳转至申请详情审核页及 6 个入会/退会/补录/入驻配置与审核页面。（`src/views/member/audit/joinReview.vue#L600-L611`, `src/views/member/audit/joinReview.vue#L694-L715`, `src/views/member/audit/joinReview.vue#L939-L959`）

- **边界/异常**：批量审核勾选了分属不同流程节点的记录 → `processFinishBatch` 提取去重后的 `nodeIds`，若 `nodeIds.length > 1` 直接拦截并提示「所选记录的流程节点不同，请分开审核」。（`src/views/member/audit/joinReview.vue#L842-L847`）
- **边界/异常**：批量再次通知缴费勾选了非「会费缴纳节点待缴费」记录，或未勾选任何记录 → `batchResendPayNotice` 校验 `applyStatus !== 0 || processUserBo?.nodeType !== 'memberPay'`，拦截请求并提示「仅支持会费缴纳节点待缴费状态的申请记录」。（`src/views/member/audit/joinReview.vue#L859-L869`）
- **边界/异常**：结束流程弹窗提交中（`endProcessLoading === true`）或未选择操作类型 → 未选操作类型时提示「请选择操作类型」；提交期间禁用取消按钮、点击遮罩与 ESC 关闭，防止重复提交。（`src/views/member/audit/joinReview.vue#L244-L269`, `src/views/member/audit/joinReview.vue#L808-L826`）
- **边界/异常**：代支付未上传支付凭证即点击确定，或 `getAuditMemberNum` 请求时 `this.size` 未定义 → `confirmPayByAdmin` 校验 `!payTicket` 拦阻提交并提示「请上传支付凭证」；另注意 `getAuditMemberNum` 使用了未在 `data()` 中声明的 `this.size`（列表分页变量为 `pageSize`），请求中 `size` 为 `undefined`。（`src/views/member/audit/joinReview.vue#L369`, `src/views/member/audit/joinReview.vue#L578`, `src/views/member/audit/joinReview.vue#L1053-L1056`）

## 八、待核实项与不确定性

- 无显式不确定项。
