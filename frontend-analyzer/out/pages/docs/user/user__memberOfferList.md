# `/user/memberOfferList` — 会员管理 > 任职列表

- **`pageId`**：`user__memberOfferList` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/memberOffer/memberOfferList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1307-L1314`

## 一、页面概览

该页面为「会员管理 / 任职列表」综合管理页（`/user/memberOfferList`），左侧菜单显隐由后端 `res.path` 控制，路由守卫仅要求已登录态且不按 `res.path` 拦截 URL 直达。首屏恢复本地缓存及路由 `orgId`/`orgType` 上下文，加载任职职务列表（`GET /admin/job/listV2`）与任职分页数据（`POST /admin/memberOffer/offerList`），集成 `org-cascader`、`more-search`、`xhy-table`、`field-table-column`、`custom-table-column`、`member-export` 等共享组件。支持高级筛选、添加/编辑任职与查看会籍跳转（`/user/memberOfferAdd`、`/user/memberOfferView`、`/user/memberView`）、单个与批量离任及离任信息编辑（`POST /admin/memberOffer/offerDepart`、`POST /admin/memberOffer/batchOfferDepart`，含 COS 附件上传）、删除任职（`POST /admin/memberOffer/deleteOffer`）、Excel 模板下载/预检/导入（`GET /admin/import_exl/getMemberImportExcel`、`POST /admin/import_exl/offerPreview`、`POST /admin/import_exl/offerImport`）、批量生成证书（`GET /admin/cert/getDefaultCert`、`POST /admin/cert/batchCreateMemberCert`）、批量生成任职编号（`POST /admin/memberOffer/batchGenOfferNo`）及任职缴费统计跳转（`/org/offerPayStat`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 任职列表」（`/user/memberOfferList`），后端返回的菜单路径包含 `/user/memberOfferList` 时在左侧导航栏可见并点击进入；同时支持作为子组件以 `embedBranchId` 内嵌在机构任职管理页中。
- **URL 参数**：`query.orgId`：默认选中的机构 ID 或分支机构 ID（仅在非内嵌模式 `!isEmbedMode` 下与 `query.orgType` 同时存在时生效）。；`query.orgType`：机构筛选类型，`'chamber'` 表示协会组织机构（组装为 `org_${orgId}`），`'branch'` 表示分支机构（组装为 `branch_${orgId}`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/memberOfferList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/user/memberOfferList` 动态决定左侧菜单显隐。
- 无 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部机构级联选择器 `org-cascader` 通过 `:show-condition="!isEmbedMode && (!branchIdMixin || isBranchTypeFour)"` 控制，仅在独立页且为总会或服务中心（`branchType === 4`）视角时显示。
- 顶部「添加任职」按钮与表格操作列「编辑」按钮受 `v-perm="'memberOfferList.edit'"` 按钮权限控制。
- 高级筛选面板受 `v-show="showAdvancedSearch"` 控制；其中「任职类型」选项由 `$memberTypeOptions({ extras: [{label: '非会员', value: -1}] })` 按协会会员类型开关动态裁剪。
- 表格多选列通过 `:selectable="isOfferSelectable"` 限制仅 `Number(row.offerStatus) !== 0`（正常状态）的行可被勾选用于批量离任。
- 表格「任职状态」列按 `row.offerStatus === 1` 渲染「正常」或「已离任」，且仅当 `v-if="Number(row.offerStatus) === 0"` 时展示「详情」按钮查看/编辑离任信息；「所属机构」列在 `v-else-if="column.prop === 'branchId'"` 时通过 `showBranchNameById(row.branchId)` 展示名称。
- 操作列「会籍」按钮仅在 `v-if="scope.row.memberId && Number(scope.row.memberId) !== -1 && scope.row.offerSource !== '非会员'"` 时显示；「•••」下拉菜单中「离任」仅在 `v-if="Number(scope.row.offerStatus) !== 0"` 时显示，「删除」受 `v-permission="3"` 控制。
- 「任职数据导入」弹窗中的导入须知文案按 `v-if="$isMixedMemberType()"` / `v-else-if="$allowMemberType(1)"` / `v-else-if="$allowMemberType(2)"` 分支展示，「任职来源」切换开关仅在 `v-if="$isMixedMemberType()"` 时显示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：11 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用的 12 次接口请求对应 11 个去重后端路由，均归属 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；全局 Axios 封装自动注入 `shId` / `branchId` 公共参数并为普通请求计算 MD5 签名（文件上传类不加签）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `getBranchList()` 组装总会与非入驻商会的分支机构选项；再执行 `getInitDataByStorage()` 按优先级（内嵌 `embedBranchId` > 路由 `query.orgId`/`query.orgType` > `localStorage` 缓存 `_XHY_MEMBER_OFFER_LIST_${shId}_${adminInfo.isAdmin}`）恢复机构、分页、筛选条件与更多搜索字段配置（同时迁移旧版 `joinTimeArr` 字段格式）。；结果：完成页面初始机构上下文与筛选状态恢复，同时挂载表格及表头 `custom-table-column`（加载列配置并通过 `updateTableColumns` 关闭所有列排序）。 （证据：`src/views/member/memberOffer/memberOfferList.vue#L5-L7`, `src/views/member/memberOffer/memberOfferList.vue#L90-L92`, `src/views/member/memberOffer/memberOfferList.vue#L221`, `src/views/member/memberOffer/memberOfferList.vue#L624-L630`, `src/views/member/memberOffer/memberOfferList.vue#L684-L752`, `src/views/member/memberOffer/memberOfferList.vue#L841-L853`, `src/views/member/memberOffer/memberOfferList.vue#L1282-L1300`）
2. **[created]** 条件：无条件 → 执行 `await this.getJobList()`，按当前机构上下文计算 `branchIdForJob` 并调用 `memberJobList({ shId, branchId: branchIdForJob, type: 2 })`。（覆盖 `callId`: user__memberOfferList__c007__memberJobList）；结果：过滤出 `!item.jobLevel` 的任职职务列表存入 `userJobList`，并通过 `requestListMap` 为 `more-search` 提供实时职务/机构搜索选项。 （证据：`src/views/member/memberOffer/memberOfferList.vue#L535-L540`, `src/views/member/memberOffer/memberOfferList.vue#L627`, `src/views/member/memberOffer/memberOfferList.vue#L1128-L1160`）
3. **[created]** 条件：无条件 → 执行 `requestListBySearch('created')` 聚合 `more-search` 条件并保留缓存页码调用 `requestList()`，发起 `offerList(params)` 请求。（覆盖 `callId`: user__memberOfferList__c008__offerList）；结果：关闭表格 loading，清空旧勾选状态，渲染 `tableData`（动态列通过 `field-table-column` 展示）与总数 `count`，并将最新查询条件写回 `localStorage`（非内嵌模式）。 （证据：`src/views/member/memberOffer/memberOfferList.vue#L207`, `src/views/member/memberOffer/memberOfferList.vue#L629`, `src/views/member/memberOffer/memberOfferList.vue#L829-L839`, `src/views/member/memberOffer/memberOfferList.vue#L1169-L1227`）

## 四、用户核心交互流

### 切换机构、多条件筛选与分页查询任职列表（`filter_search_and_paginate_offers`）
- **触发入口**：`机构级联选择器 / 关键词搜索框 / 更多搜索 / 筛选面板（任职类型、会籍状态、任职状态） / 底部分页器` / `@change="handleChangeOrg" / @click="requestListBySearch" / @requestListBySearch="requestListBySearch" / @size-change="_search" / @current-change="handleCurrentChange"`（`src/views/member/memberOffer/memberOfferList.vue#L5-L24`, `src/views/member/memberOffer/memberOfferList.vue#L57-L88`, `src/views/member/memberOffer/memberOfferList.vue#L274-L276`）
- **前置条件**：翻页页码不超过上限 `maxPage = 3000`（超过时自动截断为 3000 并警告）。
  1. 条件：仅在通过 `org-cascader` 切换机构或分会（`handleChangeOrg`）时 → 解析 `org_`/`branch_` 前缀更新 `orgType`/`orgId`/`branchId`，重置 `jobId`，重新调用 `getJobList()` 拉取对应机构的任职职务列表，并清空 `searchFields` 中 `searchJob` 的旧选项。（`callId`: user__memberOfferList__c007__memberJobList） → 结果：更新当前机构可选职务列表并继续触发列表重查。 （`src/views/member/memberOffer/memberOfferList.vue#L1106-L1134`）
  2. 条件：触发搜索、筛选变更、每页条数变更（经防抖 `_search` 重置 `page=1`）或翻页（`handleCurrentChange`）时 → 通过 `getRequestMemberListParams()` 汇总机构、关键词、`offerSource`、`expired`、`offerStatus` 及 `more-search` 条件，调用 `requestList()` 发起 `offerList(params)`。（`callId`: user__memberOfferList__c008__offerList） → 结果：刷新表格数据、清空多选、更新总数并将筛选参数持久化至 `localStorage`（非内嵌模式）。 （`src/views/member/memberOffer/memberOfferList.vue#L755-L779`, `src/views/member/memberOffer/memberOfferList.vue#L829-L839`, `src/views/member/memberOffer/memberOfferList.vue#L1163-L1237`）

### 单条或批量办理任职离任（含 COS 附件上传）（`depart_offer_single_or_batch`）
- **触发入口**：`批量栏「离任」 / 行内「••• -> 离任」 -> 离任弹窗「确 定」` / `@click="openBatchOfferDepart" / @click.stop="openOfferDepart(scope.row)" -> @click="submitOfferDepart"`（`src/views/member/memberOffer/memberOfferList.vue#L95`, `src/views/member/memberOffer/memberOfferList.vue#L248-L252`, `src/views/member/memberOffer/memberOfferList.vue#L324-L362`）
- **前置条件**：批量离任需至少勾选 1 条正常状态（`Number(row.offerStatus) !== 0`）记录，单条离任需行存在 `row.id` 且非已离任。；弹窗中必须选择「离任时间」（`offerDepartForm.departTime`），并在 `$confirm` 弹窗中二次确认。
  1. 条件：在离任弹窗中选择上传附件材料时（可选） → 经 `beforeUploadFileImgMixin` 校验文件格式后，通过 `offerDepartHttpRequest` 调用 `cosUploadFileObj({ filePath: file, typeName: 'member', type: 'offerDepart' })` 直传腾讯云 COS，成功后写入 `offerDepartForm.attachment`（可点击链接下载或点击「删除」清除）。 → 结果：附件 URL 绑定至离任表单并提示「附件上传成功」。 （`src/views/member/memberOffer/memberOfferList.vue#L334-L356`, `src/views/member/memberOffer/memberOfferList.vue#L998-L1015`）
  2. 条件：点击「确 定」、离任时间非空且用户确认二次弹窗后 → 若 `offerDepartForm.offerIds.length > 0`（批量模式）则调用 `batchOfferDepart({ shId, offerIds, departTime, note, attachment })`；否则（单条模式）调用 `offerDepart({ shId, offerId, departTime, note, attachment })`。（`callId`: user__memberOfferList__c002__batchOfferDepart, user__memberOfferList__c003__offerDepart） → 结果：提示「操作成功」，关闭离任弹窗并调用 `requestList()` 刷新任职列表。 （`src/views/member/memberOffer/memberOfferList.vue#L878-L905`, `src/views/member/memberOffer/memberOfferList.vue#L967-L996`）
  3. 条件：离任接口请求成功后 → 调用 `requestList()` 重新请求 `offerList`。（`callId`: user__memberOfferList__c008__offerList） → 结果：列表刷新显示最新「已离任」状态并清空批量勾选。 （`src/views/member/memberOffer/memberOfferList.vue#L991`）

### 查看并修改已离任记录的离任信息（`edit_offer_depart_detail`）
- **触发入口**：`任职状态列「详情」 -> 离任信息弹窗「保 存」` / `@click.stop="openOfferDepartDetail(row)" -> @click="submitOfferDepartDetail"`（`src/views/member/memberOffer/memberOfferList.vue#L191-L197`, `src/views/member/memberOffer/memberOfferList.vue#L364-L401`）
- **前置条件**：目标行已离任（`Number(row.offerStatus) === 0`）且 `row.id` 存在。；保存前必须填写 `offerDepartDetail.departTime`。
  1. 条件：点击已离任行的「详情」按钮时 → 执行 `openOfferDepartDetail(row)` 回填 `departTime`（取非 `9999` 开头的 `expireTime` 日期部分）、`departReason` 与 `departAttachment` 并打开「离任信息」弹窗；支持通过 `offerDepartDetailHttpRequest` 调用 `cosUploadFileObj` 重新上传或清除附件。 → 结果：展示可编辑的离任详情表单。 （`src/views/member/memberOffer/memberOfferList.vue#L907-L926`, `src/views/member/memberOffer/memberOfferList.vue#L948-L965`）
  2. 条件：点击「保 存」且 `departTime` 与 `offerId` 均非空时 → 复用 `offerDepart({ shId, offerId, departTime, note, attachment })` 提交修改后的离任信息。（`callId`: user__memberOfferList__c001__offerDepart） → 结果：提示「保存成功」，关闭弹窗并调用 `requestList()` 刷新任职列表。 （`src/views/member/memberOffer/memberOfferList.vue#L929-L946`）

### 任职数据 Excel 模板下载、预检与导入（`import_offers_from_excel`）
- **触发入口**：`更多功能 -> 任职导入 -> 下载模板 / 上传文件 / 开始导入` / `@command="handleMore"('importOffer') -> @click="downloadImportTemp" / :before-upload="beforeUpload" / @click="startingImport()"`（`src/views/member/memberOffer/memberOfferList.vue#L33-L35`, `src/views/member/memberOffer/memberOfferList.vue#L279-L322`）
- **前置条件**：已在导入弹窗中选定待上传的 `.xls`/`.xlsx` 文件（由 `beforeUpload` 截获存入 `offerImportData.file`）。；预检接口返回 `errno === 0` 且用户在确认提示框中同意导入有效数据。
  1. 条件：点击导入弹窗内「下载模板」按钮时（可选） → 执行 `downloadImportTemp()` 调用 `getMemberImportExcel({ shId, memberType: 4 })`，成功时调用 `downloadFileMixin` 下载「任职导入模板」。（`callId`: user__memberOfferList__c010__getMemberImportExcel） → 结果：浏览器下载任职导入 Excel 模板（`errno !== 0` 时弹出 warning）。 （`src/views/member/memberOffer/memberOfferList.vue#L1302-L1317`）
  2. 条件：选择本地 Excel 文件后点击「开始导入」时 → 封装 `FormData`（`shId`、`file`、`branchId`、`linkType`）并开启全屏 loading，调用 `offerPreview(params)` 执行数据预检。（`callId`: user__memberOfferList__c011__offerPreview） → 结果：关闭预检 loading；若 `errno !== 0` 弹出错误确认框并中止；成功时展示有效条数 `allRowCount` 并询问是否开始导入。 （`src/views/member/memberOffer/memberOfferList.vue#L1320-L1370`）
  3. 条件：预检通过且用户确认继续导入时 → 调用 `importRequest(res.data.saveFilePath)`，开启导入全屏 loading 并发起 `offerImport({ shId, filePath, branchId, linkType })`。（`callId`: user__memberOfferList__c012__offerImport） → 结果：关闭 loading，提示「导入成功！」，关闭弹窗并清空文件状态，随后调用 `requestList()` 刷新任职列表。 （`src/views/member/memberOffer/memberOfferList.vue#L1373-L1400`）

### 批量生成任职证书（`batch_generate_offer_certs`）
- **触发入口**：`更多功能 -> 批量生成证书` / `@command="handleMore"('batchGenerateMemberCert')`（`src/views/member/memberOffer/memberOfferList.vue#L36-L38`）
- **前置条件**：协会已配置默认任职证书模板（`res.data.defaultOfferCert` 存在）。；在二次确认弹窗中点击「确定」。
  1. 条件：点击「批量生成证书」菜单项时 → 调用 `getTemplateCertSet({ shId })` 检查默认任职证书模板配置。（`callId`: user__memberOfferList__c004__getTemplateCertSet） → 结果：若未配置 `defaultOfferCert` 则警告「请先设置任职证书模板！」并中止；已配置则弹出确认框。 （`src/views/member/memberOffer/memberOfferList.vue#L1017-L1024`, `src/views/member/memberOffer/memberOfferList.vue#L1046-L1049`）
  2. 条件：模板存在且用户确认后 → 展示进度 loading，通过 `runBatchCreateCert` 游标循环调用 `batchCreateMemberCert({ shId, isOffer: 1 })` 直至全部处理完成。（`callId`: user__memberOfferList__c005__batchCreateMemberCert） → 结果：实时更新已处理条数，完成后关闭 loading 并以 `batchCertSummaryText(summary)` 提示汇总结果，异常时弹出 warning。 （`src/views/member/memberOffer/memberOfferList.vue#L1025-L1045`）

### 批量生成任职编号（`batch_generate_offer_no`）
- **触发入口**：`更多功能 -> 生成任职编号` / `@command="handleMore"('batchGenOfferNo')`（`src/views/member/memberOffer/memberOfferList.vue#L39-L41`）
- **前置条件**：需在 `$confirm` 弹窗中确认（仅对正常状态且无编号的任职补号）。
  1. 条件：用户确认弹窗后 → 开启全屏 loading 并调用 `batchGenOfferNoApi({ shId })`。（`callId`: user__memberOfferList__c006__batchGenOfferNo） → 结果：关闭 loading 并按 `res.errno === 0` 弹出成功或警告提示；成功时调用 `requestListBySearch()` 刷新列表。 （`src/views/member/memberOffer/memberOfferList.vue#L1053-L1073`）

### 导出任职数据（`export_offer_list`）
- **触发入口**：`更多功能 -> 导出` / `@command="handleMore"('exportOffer')`（`src/views/member/memberOffer/memberOfferList.vue#L45-L47`）
  1. 条件：点击「导出」菜单项时 → 调用共享组件 `this.$refs.offerExport?.open({ memberType: 'offer' })`，传入当前列表查询参数 `currentRequestListParams` 与勾选的 `selectedIds`。 → 结果：打开导出配置弹窗执行自定义字段导出。 （`src/views/member/memberOffer/memberOfferList.vue#L403`, `src/views/member/memberOffer/memberOfferList.vue#L1076-L1078`）

### 删除单条任职记录（`delete_offer_record`）
- **触发入口**：`行内「••• -> 删除」` / `@click.stop="delMember(scope.row)" / @command="cmd === 'delMember'"`（`src/views/member/memberOffer/memberOfferList.vue#L243-L265`）
- **前置条件**：当前账号满足 `v-permission="3"` 权限要求。；需在 `$confirm('确认删除吗？请谨慎操作！')` 弹窗中点击确定。
  1. 条件：用户确认删除弹窗后 → 调用 `deleteOffer({ shId, offerId: row.offerId })` 删除任职记录。（`callId`: user__memberOfferList__c009__deleteOffer） → 结果：按 `res.errno === 0` 展示成功或警告提示；成功时调用 `requestList()` 刷新任职列表。 （`src/views/member/memberOffer/memberOfferList.vue#L1270-L1280`）

### 跳转添加任职、任职详情、会员会籍或任职缴费统计页（`navigate_to_offer_subpages`）
- **触发入口**：`添加任职 / 编辑（或点击会员名、代表人） / 会籍 / 任职缴费统计` / `@click="addOffer()" / @click.stop="popupDialog_modify(row)" / @click.stop="goMemberView(row)" / @command="handleMore"('offerPayStat')`（`src/views/member/memberOffer/memberOfferList.vue#L42-L44`, `src/views/member/memberOffer/memberOfferList.vue#L51-L53`, `src/views/member/memberOffer/memberOfferList.vue#L118-L119`, `src/views/member/memberOffer/memberOfferList.vue#L138-L142`, `src/views/member/memberOffer/memberOfferList.vue#L227-L239`）
- **前置条件**：「添加任职」和「编辑」按钮需具备 `memberOfferList.edit` 权限；点击姓名/会员名单元格不受该指令隐藏。；「会籍」跳转要求 `row.memberId` 存在且不为 `-1`，且 `row.offerSource !== '非会员'`。
  1. 条件：根据用户点击的不同入口路由分支 → 「添加任职」携带 `{ memberType: 1, branchId }` 跳转 `/user/memberOfferAdd`；「编辑」/点击名称携带 `{ id: row.id }` 跳转 `/user/memberOfferView`；「会籍」携带 `{ id: row.memberId }` 跳转 `/user/memberView`；「任职缴费统计」携带当前上下文 `{ branchId, branchName }` 跳转 `/org/offerPayStat`。 → 结果：切换至对应的任职新增、详情查看/编辑、会员会籍档案或缴费统计页面。 （`src/views/member/memberOffer/memberOfferList.vue#L1084-L1091`, `src/views/member/memberOffer/memberOfferList.vue#L1243-L1267`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__memberOfferList__c001__offerDepart` | 保 存 | `POST /admin/memberOffer/offerDepart` | `7b866bb0df33eba913e516071971eb9430bda5625d053d82b7c8bd4acaed3721` | if (!this.offerDepartDetail.departTime) { return this.$message.warning('请选择离任时间！'); } ; if (!this.offerDepartDetail.offerId) return; | `src/views/member/memberOffer/memberOfferList.vue#L934-L940` |
| `user__memberOfferList__c002__batchOfferDepart` | 确 定 | `POST /admin/memberOffer/batchOfferDepart` | `c88d0c938b98ea7736c89898a4fd2a163afa50a576829f4993def591761d05da` | if (!this.offerDepartForm.departTime) { return this.$message.warning('请选择离任时间！'); } | `src/views/member/memberOffer/memberOfferList.vue#L973-L979` |
| `user__memberOfferList__c003__offerDepart` | 确 定 | `POST /admin/memberOffer/offerDepart` | `7b866bb0df33eba913e516071971eb9430bda5625d053d82b7c8bd4acaed3721` | if (!this.offerDepartForm.departTime) { return this.$message.warning('请选择离任时间！'); } | `src/views/member/memberOffer/memberOfferList.vue#L979-L985` |
| `user__memberOfferList__c004__getTemplateCertSet` | batchGenerateMemberCert | `GET /admin/cert/getDefaultCert` | `9452ecf5263f9a959cbddc083e27ab001360d1d7f4864317461b54a808942a3a` | - | `src/views/member/memberOffer/memberOfferList.vue#L1018` |
| `user__memberOfferList__c005__batchCreateMemberCert` | request | `POST /admin/cert/batchCreateMemberCert` | `5521618c4f4f4d9959bba606396db80bad9d565029bac36ee106da9fffac90f9` | - | `src/views/member/memberOffer/memberOfferList.vue#L1034` |
| `user__memberOfferList__c006__batchGenOfferNo` | batchGenOfferNo | `POST /admin/memberOffer/batchGenOfferNo` | `546512faaed82687a11fae322c099d2e3e78af32895f676761d5c9363fa14e88` | - | `src/views/member/memberOffer/memberOfferList.vue#L1064` |
| `user__memberOfferList__c007__memberJobList` | getJobList | `GET /admin/job/listV2` | `ec6caabed992e66bb1d1262d2d2cfcfac9c63ac7b7e62b9587eea1c42727e8c9` | - | `src/views/member/memberOffer/memberOfferList.vue#L1130` |
| `user__memberOfferList__c008__offerList` | requestList | `POST /admin/memberOffer/offerList` | `3d0ae08e3b4f8455abf5d26abff4cad2976f070d62e3c361966f28d25017580f` | - | `src/views/member/memberOffer/memberOfferList.vue#L1215` |
| `user__memberOfferList__c009__deleteOffer` | 删除 | `POST /admin/memberOffer/deleteOffer` | `c0811881ae871c96742a7f9ab3c2c354486b69856fe776583df4ea42afec5d52` | - | `src/views/member/memberOffer/memberOfferList.vue#L1273-L1276` |
| `user__memberOfferList__c010__getMemberImportExcel` | 下载模板 | `GET /admin/import_exl/getMemberImportExcel` | `1c5abedd4d2c20f6f203d050c3ff2b77f3594166793774ae62dd476a3a31ce4c` | - | `src/views/member/memberOffer/memberOfferList.vue#L1310` |
| `user__memberOfferList__c011__offerPreview` | 开始导入 | `POST /admin/import_exl/offerPreview` | `f94e346f9945c4a14d7aa8b7fa0c9bf8ff7d3aa4aa77bde188eb2523b7abea0a` | - | `src/views/member/memberOffer/memberOfferList.vue#L1348` |
| `user__memberOfferList__c012__offerImport` | importRequest | `POST /admin/import_exl/offerImport` | `83f9d94d7daa1d9c6eb2b9dff82cb33201f38825a9e57994754eab713b3c21fe` | - | `src/views/member/memberOffer/memberOfferList.vue#L1389` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__memberOfferList__c004__getTemplateCertSet` | `data.defaultOfferCert` | `defaultOfferCert` | 是 | - | `src/views/member/memberOffer/memberOfferList.vue#L1020` |
| `user__memberOfferList__c007__memberJobList` | `data.list` | `list` | 是 | - | `src/views/member/memberOffer/memberOfferList.vue#L1131` |
| `user__memberOfferList__c011__offerPreview` | `data.allRowCount` | `allRowCount` | 是 | - | `src/views/member/memberOffer/memberOfferList.vue#L1360` |
| `user__memberOfferList__c011__offerPreview` | `data.saveFilePath` | `saveFilePath` | 是 | - | `src/views/member/memberOffer/memberOfferList.vue#L1366` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__orgCascader__orgCascader`（`src/components/orgCascader/orgCascader.vue`，确定性：`confirmed`）
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`confirmed`）
  - `comp__components__aboutMember__memberExport`（`src/components/aboutMember/memberExport.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `user__memberFollowType`（参数：无，`src/views/member/memberOffer/memberOfferList.vue#L643-L645`）
  - `push` → `org__offerPayStat`（参数：branchId, branchName，`src/views/member/memberOffer/memberOfferList.vue#L1090`）
  - `push` → `user__memberOfferAdd`（参数：memberType, branchId，`src/views/member/memberOffer/memberOfferList.vue#L1245-L1248`）
  - `push` → `user__memberOfferView`（参数：id，`src/views/member/memberOffer/memberOfferList.vue#L1254-L1257`）
  - `push` → `user__memberView`（参数：id，`src/views/member/memberOffer/memberOfferList.vue#L1263-L1266`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/memberOffer/offerDepart`：办理单条任职离任或修改已离任记录的离任时间/原因/附件。（`src/views/member/memberOffer/memberOfferList.vue#L934-L940`, `src/views/member/memberOffer/memberOfferList.vue#L979-L985`）
- **[api_mutation]** `POST /admin/memberOffer/batchOfferDepart`：批量办理已勾选的多条正常任职离任。（`src/views/member/memberOffer/memberOfferList.vue#L973-L979`）
- **[api_mutation]** `POST /admin/memberOffer/deleteOffer`：删除单条任职记录。（`src/views/member/memberOffer/memberOfferList.vue#L1273-L1279`）
- **[api_mutation]** `POST /admin/cert/batchCreateMemberCert`：按游标分批循环调用后端批量生成任职证书。（`src/views/member/memberOffer/memberOfferList.vue#L1033-L1036`）
- **[api_mutation]** `POST /admin/memberOffer/batchGenOfferNo`：为正常状态且无编号的任职批量补发任职编号。（`src/views/member/memberOffer/memberOfferList.vue#L1064-L1067`）
- **[api_mutation]** `POST /admin/import_exl/offerImport`：将预检通过的任职 Excel 数据正式导入后端。（`src/views/member/memberOffer/memberOfferList.vue#L1389-L1393`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：离任弹窗与离任详情弹窗上传附件材料直传腾讯云 COS（`typeName: 'member'`, `type: 'offerDepart'`）。（`src/views/member/memberOffer/memberOfferList.vue#L948-L956`, `src/views/member/memberOffer/memberOfferList.vue#L998-L1006`）
- **[storage_write]** `localStorage:_XHY_MEMBER_OFFER_LIST_`：非内嵌模式下每次列表查询后缓存当前筛选参数、机构选择与 `more-search` 字段配置。（`src/views/member/memberOffer/memberOfferList.vue#L743-L749`, `src/views/member/memberOffer/memberOfferList.vue#L755-L778`）
- **[route_navigation]** `user__memberOfferAdd`：点击「添加任职」跳转至 `/user/memberOfferAdd`。（`src/views/member/memberOffer/memberOfferList.vue#L1243-L1249`）
- **[route_navigation]** `user__memberOfferView`：点击「编辑」或表格姓名/会员名跳转至 `/user/memberOfferView`。（`src/views/member/memberOffer/memberOfferList.vue#L1252-L1258`）
- **[route_navigation]** `user__memberView`：点击「会籍」跳转至 `/user/memberView`。（`src/views/member/memberOffer/memberOfferList.vue#L1261-L1267`）
- **[route_navigation]** `org__offerPayStat`：在「更多功能」中点击「任职缴费统计」跳转至 `/org/offerPayStat`。（`src/views/member/memberOffer/memberOfferList.vue#L1084-L1091`）
- **[route_navigation]** `user__memberFollowType`：脚本保留的 `addQuest()` 方法跳转至 `/user/memberFollowType`（模板无对应触发按钮）。（`src/views/member/memberOffer/memberOfferList.vue#L642-L646`）
- **[shared_component_open]** `comp__components__aboutMember__memberExport`：点击「更多功能 -> 导出」打开 `member-export` 弹窗导出任职列表。（`src/views/member/memberOffer/memberOfferList.vue#L403`, `src/views/member/memberOffer/memberOfferList.vue#L1076-L1078`）

- **边界/异常**：翻页页码大于 3000 → `handleCurrentChange` 弹出「页码大于3000，暂不支持！」警告并将页码强制截断为 `3000` 后再请求列表。（`src/views/member/memberOffer/memberOfferList.vue#L1229-L1237`）
- **边界/异常**：任职列表列排序被强制禁用 → `updateTableColumns` 将自定义列配置的 `sortable` 统一改为 `false`，且读取缓存与拼装参数时主动清空/不传 `sortField`、`sortType`，避免被后端固定排序白名单拦截。（`src/views/member/memberOffer/memberOfferList.vue#L723-L725`, `src/views/member/memberOffer/memberOfferList.vue#L841-L853`, `src/views/member/memberOffer/memberOfferList.vue#L1179-L1180`）
- **边界/异常**：删除操作中取消确认弹窗或缺少 `row.offerId` → `delMember` 使用 `await this.$confirm(...)` 未包裹 `try/catch`，取消弹窗会产生未捕获 rejection；且删除接口传参字段为 `row.offerId`（与离任/编辑使用的 `row.id` 不同）。（`src/views/member/memberOffer/memberOfferList.vue#L1270-L1280`）
- **边界/异常**：行内下拉操作项同时绑定 `@command` 与内部按钮 `@click.stop` → 点击「离任」或「删除」文字按钮时由 `@click.stop` 阻止冒泡避免重复触发，点击空白区域则由 `<el-dropdown @command>` 分发调用对应方法。（`src/views/member/memberOffer/memberOfferList.vue#L243-L267`）
- **边界/异常**：脚本残留未在模板绑定的历史方法 `addQuest()`（跳转 `/user/memberFollowType`） → 当前页面 UI 无按钮触发该方法，相关跳转入口不可达。（`src/views/member/memberOffer/memberOfferList.vue#L642-L646`）

## 八、待核实项与不确定性

- 无显式不确定项。
