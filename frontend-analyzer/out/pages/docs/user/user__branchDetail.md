# `/user/branchDetail` — 会员管理 > 分支机构详情

- **`pageId`**：`user__branchDetail` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/organization/branchDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1143-L1151`

## 一、页面概览

该页面为「会员管理 / 分支机构详情」隐藏子页（`/user/branchDetail`），静态配置 `meta.hidden: true` 不在左侧导航栏展示，路由直达仅要求已登录态且不按后端菜单路径拦截。页面围绕「机构简介」「机构成员」「机构历程」三个 Tab 展示并维护单个分支机构或总会信息，首屏并行拉取机构基础信息、机构简介指南、届期列表与成员名单（未配置届期时兜底拉取 `offerList`）以及机构历程时间线，同时支持按届切换成员、Excel 导入届期成员名单、COS 上传附件的新增/编辑/删除历程记录，以及跳转至分支机构列表（`org__branchList`）、任职管理（`org__offerManage`）和历届设置（`user__sessionSet`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 分支机构详情」（`/user/branchDetail`），静态配置 `meta.hidden: true`，不显示在左侧菜单中，通常由组织架构/分支机构列表页携带 `branchId`、`branchName`、`tab`、`sessionId` 等参数跳转进入。
- **URL 参数**：`query.branchId`：分支机构 ID（转为 `Number`；`0` 代表总会），用于拉取机构信息、简介、届期、成员及历程数据。；`query.branchName`：分支机构初始名称（缺省回退为 `'分支机构'`，接口返回 `branchName` 后会覆盖更新）。；`query.tab`：可选，指定默认激活的 Tab（`intro` / `members` / `progress`，默认为 `'intro'`）。；`query.sessionId`：可选，预设需选中的届期 ID（存入 `pendingSessionId`，加载届期列表后优先选中）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/branchDetail`） · 静态隐藏：`True`
- 静态路由已显式配置 `meta.hidden: true`，同时受 `getAddRoute` 对后端 `res.path` 的匹配规则管控，默认不在左侧导航菜单中展示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部标题栏中「总会」标签仅在 `v-if="branchId === 0"` 时渲染；「换届中」警告标签仅在 `v-if="isChanging"`（即 `Number(changeoverStatus) === 1`）时渲染。
- 「机构简介」Tab 中仅当 `v-if="!intro"` 时展示「暂无简介」占位文案。
- 「机构成员」Tab 中仅当 `v-if="currentSession"` 时显示当前届期的起止时间；底部分页器仅在 `v-if="memberTotal > 0"` 时渲染。
- 「机构历程」Tab 中附件列表仅在 `v-if="item.attachments"` 时渲染；空状态提示仅在 `v-if="!progressList.length"` 时展示；分页器仅在 `v-if="progressTotal > progressSize"` 时渲染。
- 导入弹窗中已选文件名仅在 `v-if="offerImportData.fileName"` 时显示；添加/编辑历程弹窗标题按 `progressEditId ? '编辑历程' : '添加历程'` 动态切换。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：11 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 11 个后端接口分布在 `xhy-api`（9 个组织/届期/任职/历程接口）与 `xhy-info-service`（2 个机构指南查询接口），统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 及 MD5 请求签名（文件上传接口不加签）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `applyRouteQuery()` 解析路由 `query` 中的 `branchId`、`branchName`、`tab`、`sessionId`，然后调用 `loadBranchInfo()` 拉取机构基础信息与换届状态。（覆盖 `callId`: user__branchDetail__c001__organizationBranchInfo）；结果：接口返回 `errno === 0` 时更新 `changeoverStatus`（决定是否展示「换届中」标签）及最新 `branchName`。 （证据：`src/views/member/organization/branchDetail.vue#L231-L246`, `src/views/member/organization/branchDetail.vue#L272-L278`）
2. **[created]** 条件：无条件 → 执行 `loadGuide()`，先调用 `getChamberGuideList`（`page=1`、`limit=1`、`branchId`）获取该机构首条指南记录 ID，随后调用 `chamberGuideDetail` 拉取指南富文本正文。（覆盖 `callId`: user__branchDetail__c002__getChamberGuideList, user__branchDetail__c003__chamberGuideDetail）；结果：将返回的 `detailRes.data.article` 写入 `intro`，通过 `v-cdn-html` 渲染机构简介。 （证据：`src/views/member/organization/branchDetail.vue#L16-L19`, `src/views/member/organization/branchDetail.vue#L233`, `src/views/member/organization/branchDetail.vue#L289-L302`）
3. **[created]** 条件：无条件 → 执行 `loadSessions()` 调用 `organizationSessions` 拉取当前机构的全部届期列表，并为每项生成 `第X届` 标签。（覆盖 `callId`: user__branchDetail__c004__organizationSessions）；结果：若存在届期，优先匹配 `pendingSessionId`，否则取 `current === true` 的当届设置 `sessionId`；若未配置任何届期，则置 `sessionId = null` 进入在任任职兜底分支。 （证据：`src/views/member/organization/branchDetail.vue#L234`, `src/views/member/organization/branchDetail.vue#L304-L332`）
4. **[created]** 条件：当存在届期且确定了 `sessionId` 时执行 `loadMembers()`；当机构未配置届期（`sessions.length === 0`）或 `!this.sessionId` 时回退执行 `loadBranchOffers()` → 有届期时调用 `organizationSessionMembers`（`orgId=0`）拉取该届成员分页数据；未配置届期时调用 `offerList`（`offerStatus=1`）拉取该机构全部在任任职作为成员列表兜底。（覆盖 `callId`: user__branchDetail__c005__organizationSessionMembers, user__branchDetail__c006__offerList）；结果：填充「机构成员」表格 `members` 与分页总数 `memberTotal`（兜底分支会将任职字段映射为 `jobName`/`username`/`mobile`/`companyName`/`companyJob`）。 （证据：`src/views/member/organization/branchDetail.vue#L312-L326`, `src/views/member/organization/branchDetail.vue#L334-L379`）
5. **[created]** 条件：无条件 → 执行 `loadProgress()` 调用 `organizationBranchProgress` 拉取机构重大事件与档案历程分页列表（默认 `progressPage=1`、`progressSize=10`）。（覆盖 `callId`: user__branchDetail__c008__organizationBranchProgress）；结果：接口返回 `errno === 0` 时更新 `progressList` 时间线与 `progressTotal`。 （证据：`src/views/member/organization/branchDetail.vue#L235`, `src/views/member/organization/branchDetail.vue#L428-L443`）

## 四、用户核心交互流

### 切换届期或翻页查看机构成员（`switch_session_or_paginate_members`）
- **触发入口**：`按届查看下拉选择框 / 机构成员分页器` / `@change="loadMembers" / @current-change="loadMembers"`（`src/views/member/organization/branchDetail.vue#L23-L26`, `src/views/member/organization/branchDetail.vue#L42-L44`）
- **前置条件**：用户处于「机构成员」Tab。
  1. 条件：当 `this.sessionId` 存在时调用 `organizationSessionMembers`；当 `!this.sessionId` 时回退调用 `loadBranchOffers()`（`offerList`） → 按选中的 `sessionId`（或当前 `branchId`）及当前页码 `memberPage` 拉取对应成员分页数据。（`callId`: user__branchDetail__c005__organizationSessionMembers, user__branchDetail__c006__offerList） → 结果：刷新成员表格 `members` 与 `memberTotal`，同时联动更新届期起止日期显示。 （`src/views/member/organization/branchDetail.vue#L204-L206`, `src/views/member/organization/branchDetail.vue#L334-L379`）

### 下载模板并批量导入当前届期机构成员（`import_session_members_excel`）
- **触发入口**：`导入名单 -> 下载模板 / 上传文件 -> 开始导入` / `@click="triggerImport" / @click="downloadImportTemp" / :before-upload="beforeUpload" / @click="startingImport()"`（`src/views/member/organization/branchDetail.vue#L32`, `src/views/member/organization/branchDetail.vue#L82-L106`）
- **前置条件**：打开导入弹窗及提交导入时必须已选中有效届期 `this.sessionId`。；开始导入前必须已通过文件选择器选中 `.xls`/`.xlsx` 文件（`offerImportData.file` 非空）。
  1. 条件：仅在 `this.sessionId` 存在时（否则警告「请先选择届期」并中止） → 打开「分支机构成员导入」弹窗并重置待上传文件状态；用户可点击「下载模板」调用 `downloadFileMixin` 下载静态 Excel 模板，并在选择 Excel 文件后经 `beforeUpload` 拦截自动上传、将文件对象暂存至 `offerImportData.file`。 → 结果：完成模板下载或本地导入文件选择并显示已选文件名。 （`src/views/member/organization/branchDetail.vue#L161`, `src/views/member/organization/branchDetail.vue#L381-L403`）
  2. 条件：点击「开始导入」且 `offerImportData.file` 与 `sessionId` 均有效时 → 调用 `organizationImportSessionMembers` 以 `multipart/form-data` 提交 `shId`、`sessionId` 与 `file`。（`callId`: user__branchDetail__c007__organizationImportSessionMembers） → 结果：提示「导入成功」，关闭弹窗并清空已选文件状态。 （`src/views/member/organization/branchDetail.vue#L405-L426`）
  3. 条件：导入请求成功后 → 自动调用 `loadMembers()` 重新查询当前届期成员列表。（`callId`: user__branchDetail__c005__organizationSessionMembers） → 结果：表格刷新展示最新导入的届期成员。 （`src/views/member/organization/branchDetail.vue#L424`, `src/views/member/organization/branchDetail.vue#L334-L354`）

### 新增、编辑、翻页及查看机构历程记录与附件（`manage_branch_progress_records`）
- **触发入口**：`+ 添加记录 / 修改 / 确定 / 历程分页器 / 附件标签` / `@click="showAddProgress" / @click="editProgress(item)" / @click="submitProgress" / @current-change="loadProgress" / @click="viewAttachment(att)"`（`src/views/member/organization/branchDetail.vue#L49`, `src/views/member/organization/branchDetail.vue#L59`, `src/views/member/organization/branchDetail.vue#L65-L69`, `src/views/member/organization/branchDetail.vue#L75-L77`, `src/views/member/organization/branchDetail.vue#L109-L140`）
- **前置条件**：提交保存前必须填写发生时间 `progressForm.occurTime` 与事件内容 `progressForm.content`。；历程附件最多允许上传 5 个文件，上传前经 `beforeUploadFileImgMixin` 校验文件类型。
  1. 条件：点击「+ 添加记录」或「修改」时 → 新增时清空 `progressEditId` 并初始化当日日期表单；编辑时回填 `item.id`、`occurTime`、`content` 及拆分后的 `attachmentFileList`；打开历程弹窗 `progressDialogVisible = true`。用户选择附件时通过 `httpRequestCos` 调用 `cosUploadFileObj` 直传 COS 并拼接逗号分隔的 `attachments` URL 字符串。 → 结果：完成表单初始化与附件上传/移除维护。 （`src/views/member/organization/branchDetail.vue#L455-L510`）
  2. 条件：点击弹窗「确定」且 `occurTime`、`content` 均非空时；存在 `progressEditId` 走更新接口，否则走新增接口 → 按 `this.progressEditId` 是否存在分别调用 `organizationUpdateBranchProgress` 或 `organizationAddBranchProgress` 提交历程内容与附件。（`callId`: user__branchDetail__c009__organizationUpdateBranchProgress, user__branchDetail__c010__organizationAddBranchProgress） → 结果：返回 `errno !== 0` 时提示 `res.errmsg`；否则提示「保存成功」并关闭历程弹窗。 （`src/views/member/organization/branchDetail.vue#L512-L539`）
  3. 条件：保存成功后或用户点击历程分页器翻页时 → 调用 `loadProgress()` 请求 `organizationBranchProgress` 刷新机构历程时间线；用户点击历程卡片中的附件标签时调用 `viewAttachment(att)` 经 `downloadFileMixin` 下载或新窗口打开附件。（`callId`: user__branchDetail__c008__organizationBranchProgress） → 结果：机构历程列表更新展示最新记录，或触发附件文件下载/预览。 （`src/views/member/organization/branchDetail.vue#L428-L453`, `src/views/member/organization/branchDetail.vue#L537`）

### 删除机构历程记录（`delete_branch_progress_record`）
- **触发入口**：`删除` / `@click="deleteProgress(item)"`（`src/views/member/organization/branchDetail.vue#L60`）
- **前置条件**：需在二次确认弹窗 `$confirm('确定删除该记录吗？')` 中点击确定。
  1. 条件：用户确认删除后 → 调用 `organizationDeleteBranchProgress` 传入 `progressId: item.id` 删除目标历程记录。（`callId`: user__branchDetail__c011__organizationDeleteBranchProgress） → 结果：提示「删除成功」。 （`src/views/member/organization/branchDetail.vue#L541-L546`）
  2. 条件：删除接口完成后 → 调用 `loadProgress()` 重新拉取机构历程列表。（`callId`: user__branchDetail__c008__organizationBranchProgress） → 结果：时间线同步移除已删除记录。 （`src/views/member/organization/branchDetail.vue#L545`, `src/views/member/organization/branchDetail.vue#L428-L443`）

### 跳转任职管理、历届设置或返回分支机构列表（`navigate_related_org_pages`）
- **触发入口**：`任职管理 / 历届 / 返回` / `@click="goOfferManage" / @click="goSessionSet" / @click="returnBack"`（`src/views/member/organization/branchDetail.vue#L10-L11`, `src/views/member/organization/branchDetail.vue#L30`）
  1. 条件：点击「任职管理」时 → 跳转至 `/org/offerManage`（`org__offerManage`），携带 `branchId` 与 `branchName`。 → 结果：进入该机构的任职管理页。 （`src/views/member/organization/branchDetail.vue#L265-L270`）
  2. 条件：点击「历届」链接时 → 跳转至 `/user/sessionSet`（`user__sessionSet`），携带 `mode: 'org'`、`orgName`、`branchId`（当 `Number(branchId) === 0` 时额外附带 `headquarters: 1`）。 → 结果：进入该机构或总会的历届管理设置页。 （`src/views/member/organization/branchDetail.vue#L280-L287`）
  3. 条件：点击顶部「返回」按钮时 → 关闭当前 TagView 并通过 `$router.push('/org/branchList')` 跳转回分支机构列表页（`org__branchList`）。 → 结果：返回组织架构分支机构列表页。 （`src/views/member/organization/branchDetail.vue#L260-L263`）

### 路由 query 变更时重新加载机构详情数据（`react_to_route_query_change`）
- **触发入口**：`路由 query 参数变更（sessionId / tab / branchId）` / `watch: '$route.query'`（`src/views/member/organization/branchDetail.vue#L212-L229`）
- **前置条件**：同组件复用场景下 `oldQuery` 存在，且 `sessionId`、`tab` 或 `branchId` 至少一项发生变化。
  1. 条件：当 `branchChanged` 成立时并行刷新简介、历程与机构信息，并始终重新拉取届期列表及对应成员 → 执行 `applyRouteQuery()` 更新组件状态；若 `branchId` 变化则依次触发 `loadGuide()`、`loadProgress()`、`loadBranchInfo()`；随后均触发 `loadSessions()`（并按届期情况联动 `loadMembers()` 或 `loadBranchOffers()`）。（`callId`: user__branchDetail__c001__organizationBranchInfo, user__branchDetail__c002__getChamberGuideList, user__branchDetail__c003__chamberGuideDetail, user__branchDetail__c004__organizationSessions, user__branchDetail__c005__organizationSessionMembers, user__branchDetail__c006__offerList, user__branchDetail__c008__organizationBranchProgress） → 结果：页面数据与新路由参数保持一致。 （`src/views/member/organization/branchDetail.vue#L212-L229`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__branchDetail__c001__organizationBranchInfo` | loadBranchInfo | `GET /admin/organization/branchInfo` | `4ef15d62112c318efb4889805637dd0da94e17c8f2f1d6f597f3584b21360fc6` | - | `src/views/member/organization/branchDetail.vue#L273` |
| `user__branchDetail__c002__getChamberGuideList` | loadGuide | `GET /admin/infoApp/chamber_guide/list` | `371cf397a3b1fb31bdd4c4452708d35b54c6278a94a86343e81fa1fbb33973df` | - | `src/views/member/organization/branchDetail.vue#L296` |
| `user__branchDetail__c003__chamberGuideDetail` | loadGuide | `GET /admin/infoApp/chamber_guide/{*}/detail` | `6662c7dff91455a8c904eceb5a4aa59a3cd8b4f5c7a223692ebfc2b960e5c5a1` | - | `src/views/member/organization/branchDetail.vue#L298-L300` |
| `user__branchDetail__c004__organizationSessions` | loadSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/branchDetail.vue#L306-L309` |
| `user__branchDetail__c005__organizationSessionMembers` | 按届查看 | `GET /admin/organization/sessionMembers` | `d9e99a0859ef418e7d65f1291191f42414f01531dcccb30e4529cac855a27108` | if (!this.sessionId) { return this.loadBranchOffers() } | `src/views/member/organization/branchDetail.vue#L340-L346` |
| `user__branchDetail__c006__offerList` | loadBranchOffers | `POST /admin/memberOffer/offerList` | `3d0ae08e3b4f8455abf5d26abff4cad2976f070d62e3c361966f28d25017580f` | - | `src/views/member/organization/branchDetail.vue#L359-L365` |
| `user__branchDetail__c007__organizationImportSessionMembers` | 开始导入 | `POST /admin/organization/importSessionMembers` | `4fbb7c692e51716417f5245f9f37c52e9799ce6af0955dd15ab5cfb0cf86f690` | if (!this.offerImportData.file) { this.$message.warning('请先上传导入文件') return } ; if (!this.sessionId) { this.$message.warning('届期信息已失效，请关闭后重新打开') return } | `src/views/member/organization/branchDetail.vue#L415-L419` |
| `user__branchDetail__c008__organizationBranchProgress` | loadProgress | `GET /admin/organization/branchProgress` | `4c21decd813a627de6c2273d3d608a6f3d4c3189a6e1217941870dd742b29bc7` | - | `src/views/member/organization/branchDetail.vue#L430-L435` |
| `user__branchDetail__c009__organizationUpdateBranchProgress` | 确定 | `POST /admin/organization/updateBranchProgress` | `ed1d7258f07e558929e062d6588cd254377fe00b3c5420880996e098b2bdeb08` | if (!this.progressForm.occurTime \|\| !this.progressForm.content) { return this.$message.warning('请填写发生时间和内容') } ; if (this.progressEditId) | `src/views/member/organization/branchDetail.vue#L519-L524` |
| `user__branchDetail__c010__organizationAddBranchProgress` | 确定 | `POST /admin/organization/addBranchProgress` | `7676941db1f4e93413f58d0a677c97598422ef8b9179a0f9c05c0f78c6755540` | if (!this.progressForm.occurTime \|\| !this.progressForm.content) { return this.$message.warning('请填写发生时间和内容') } ; else of if (this.progressEditId) | `src/views/member/organization/branchDetail.vue#L526-L532` |
| `user__branchDetail__c011__organizationDeleteBranchProgress` | 删除 | `POST /admin/organization/deleteBranchProgress` | `ae6ad6e2e7adeb6e4c03c99aebc2a55d684b1b670dd38c4f5ceb70dc41d1a84c` | - | `src/views/member/organization/branchDetail.vue#L543` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__branchDetail__c001__organizationBranchInfo` | `data.changeoverStatus` | `changeoverStatus` | 是 | - | `src/views/member/organization/branchDetail.vue#L275` |
| `user__branchDetail__c001__organizationBranchInfo` | `data.branchName` | `branchName` | 是 | - | `src/views/member/organization/branchDetail.vue#L276` |
| `user__branchDetail__c003__chamberGuideDetail` | `data.article` | `article` | 是 | - | `src/views/member/organization/branchDetail.vue#L301` |
| `user__branchDetail__c005__organizationSessionMembers` | `data.list` | `list` | 是 | - | `src/views/member/organization/branchDetail.vue#L348` |
| `user__branchDetail__c005__organizationSessionMembers` | `data.total` | `total` | 是 | - | `src/views/member/organization/branchDetail.vue#L349` |
| `user__branchDetail__c008__organizationBranchProgress` | `data.list` | `list` | 是 | - | `src/views/member/organization/branchDetail.vue#L437` |
| `user__branchDetail__c008__organizationBranchProgress` | `data.total` | `total` | 是 | - | `src/views/member/organization/branchDetail.vue#L438` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `org__branchList`（参数：无，`src/views/member/organization/branchDetail.vue#L262`）
  - `push` → `org__offerManage`（参数：branchId, branchName，`src/views/member/organization/branchDetail.vue#L266-L269`）
  - `push` → `user__sessionSet`（参数：mode, orgName, branchId, headquarters，`src/views/member/organization/branchDetail.vue#L283-L286`）

## 七、副作用与异常边界

- **[route_navigation]** `org__branchList`：点击「返回」时关闭当前 TagView 并跳转至 `/org/branchList`。（`src/views/member/organization/branchDetail.vue#L260-L263`）
- **[route_navigation]** `org__offerManage`：点击「任职管理」跳转至 `/org/offerManage`，传递 `branchId`、`branchName`。（`src/views/member/organization/branchDetail.vue#L265-L270`）
- **[route_navigation]** `user__sessionSet`：点击「历届」跳转至 `/user/sessionSet`，传递 `mode='org'`、`orgName`、`branchId` 及可选 `headquarters=1`。（`src/views/member/organization/branchDetail.vue#L280-L287`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：历程记录弹窗上传附件时将文件直传至腾讯云 COS（`typeName='organization'`、`type='branchProgress'`）。（`src/views/member/organization/branchDetail.vue#L489-L495`）
- **[api_mutation]** `POST /admin/organization/importSessionMembers`：导入弹窗提交 Excel 文件以批量导入当前届期的机构成员名单。（`src/views/member/organization/branchDetail.vue#L415-L419`）
- **[api_mutation]** `POST /admin/organization/addBranchProgress`：新增机构历程记录及附件列表。（`src/views/member/organization/branchDetail.vue#L526-L532`）
- **[api_mutation]** `POST /admin/organization/updateBranchProgress`：更新已有机构历程记录的时间、内容与附件。（`src/views/member/organization/branchDetail.vue#L519-L524`）
- **[api_mutation]** `POST /admin/organization/deleteBranchProgress`：确认后删除单条机构历程记录。（`src/views/member/organization/branchDetail.vue#L541-L546`）
- **[file_export]** `src/common/mixin.js#downloadFileMixin`：下载历届成员导入 Excel 模板或下载/打开机构历程附件。（`src/views/member/organization/branchDetail.vue#L391-L396`, `src/views/member/organization/branchDetail.vue#L450-L453`）

- **边界/异常**：`getChamberGuideList` 返回空列表导致 `id` 为 `undefined` → `loadGuide()` 未对 `id` 做判空保护，仍会继续请求 `chamberGuideDetail(undefined, ...)`，并在失败或无数据时将 `intro` 置为空字符串。（`src/views/member/organization/branchDetail.vue#L296-L301`）
- **边界/异常**：分支机构未配置任何届期（`sessions.length === 0`） → 页面自动回退调用 `offerList`（`offerStatus=1`）展示机构全部在任任职作为成员列表；此时点击「导入名单」会被拦截并提示「请先选择届期」。（`src/views/member/organization/branchDetail.vue#L322-L326`, `src/views/member/organization/branchDetail.vue#L381-L385`）
- **边界/异常**：存在历史届期但没有 `current === true` 且未传 `pendingSessionId` → `loadSessions()` 会将 `sessionId` 置为 `null` 并清空 `members` 与 `memberTotal`（不自动回退调用 `offerList`）。（`src/views/member/organization/branchDetail.vue#L312-L321`）
- **边界/异常**：历程附件超过 5 个、提交历程缺少必填项或删除历程点击取消 → 超出 5 个附件提示「最多上传5个附件」；缺少发生时间或内容提示「请填写发生时间和内容」并阻断提交；点击删除确认弹窗取消时 `$confirm` reject，不会调用删除接口。（`src/views/member/organization/branchDetail.vue#L508-L515`, `src/views/member/organization/branchDetail.vue#L541-L546`）

## 八、待核实项与不确定性

- 无显式不确定项。
