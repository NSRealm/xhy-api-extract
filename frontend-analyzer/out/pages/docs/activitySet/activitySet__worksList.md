# `/activitySet/worksList` — 活动管理 > 作品列表

- **`pageId`**：`activitySet__worksList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/contribute/worksList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2259-L2267`

## 一、页面概览

该页面为「活动管理 / 作品列表」投稿评审管理页（`/activitySet/worksList`），静态配置了 `meta.hidden: true` 隐藏于左侧菜单，路由守卫不按 `res.path` 拦截 URL 直达，仅校验登录态。首屏按路由 query 参数 `id`（征集活动/问卷 ID）串行拉取问卷详情获取 `formId`（`GET /admin/questionnaire/questionnaireDetail`）、作品分页列表（`GET /admin/worksCommission/list`）与表单作品类型选项；支持按作品类型与审核状态筛选、勾选作品并导出（带/不带附件，调 `GET /admin/worksCommission/exportWorkCommissions` 后跳转 `/dashboard/exportTaskList`）、行内编辑浏览/点赞显示数（`GET /admin/worksCommission/updateViewAndLikeDisplay`）、经共享组件 `answer-vis` 查看表单详情、单个或批量连续作品评审（`GET /admin/worksCommission/detail`、`POST /admin/worksCommission/audit` 及弹窗内 `xhy-answer` 展示）和删除作品（`POST /admin/worksCommission/delete`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 作品列表」（`/activitySet/worksList`），静态隐藏于左侧导航栏，通常从作品征集列表携带 `?id=<问卷ID>&questionName=<征集名称>` 跳转进入。
- **URL 参数**：`query.id`：必填，征集活动/问卷 ID（写入 `questionnaireId`），用于查询表单配置 `formId`、拉取作品列表及导出作品。；`query.questionName`：征集活动标题（写入 `questionnaireName`），用于拼接导出任务标题 `exportTitle`。；`query.type`：在 `created()` 第 303 行解构但未进一步使用。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/worksList`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，不展示在左侧导航栏；其路径 `/activitySet/worksList` 仍受 `getAddRoute` 后端 `res.path` 菜单树匹配规则管辖。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 表格作品封面 `<el-image>` 仅在 `row.thumbImg` 非空时渲染；状态列在 `!row.auditStatus`（待初审）时标橙色显示。
- 作品评审弹窗内：顶部「待初审 / 初审通过 / 已获奖」Tab 栏与总数仅在 `auditType === 'mult'`（批量评审模式）时渲染；主体内容区受 `v-if="auditForm.id"` 控制（否则显示「暂无数据」），内部 `xhy-answer` 受 `v-if="formId"` 控制。
- 评审弹窗内「获奖结果」下拉框仅在 `auditForm.auditStatus === '1'`（初审通过）时渲染。
- 评审弹窗底部快捷按钮「初审通过」仅在 `auditForm.auditStatus !== '1'` 时显示；批量模式下「上一个」受 `v-if="currentPage !== 1"` 控制、「提交」受 `v-if="currentPage === 1 && auditTotal === 1"` 控制、「下一个」受 `v-if="currentPage !== auditTotal"` 控制；单个评审模式下常驻「提交」按钮。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 7 个不同后端接口（8 处调用点）均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取路由 query 参数 `id`、`questionName`、`type`，调用 `getDetail()` 携带 `shId` 与 `questionnaireId` 请求 `detailList` 获取征集问卷详情与关联 `formId`。（覆盖 `callId`: activitySet__worksList__c001__detailList）；结果：成功时将 `res.data.formId` 写入 `this.formId`（供后续表单类型选项查询、`xhy-answer` 及 `answer-vis` 使用）；否则弹出 warning 提示。 （证据：`src/views/activity/contribute/worksList.vue#L302-L306`, `src/views/activity/contribute/worksList.vue#L312-L320`）
2. **[created]** 条件：仅在 `this.questionnaireId` 非空时（`getDetail` 完成后顺序执行） → 执行 `getList()`，携带 `shId`、`page=1`、`size=10`、`questionnaireId`、`type=null`、`auditStatus=null` 调用 `worksCommissionList` 拉取首屏作品分页数据。（覆盖 `callId`: activitySet__worksList__c004__worksCommissionList）；结果：更新表格 `list` 与总条数 `total`。 （证据：`src/views/activity/contribute/worksList.vue#L307`, `src/views/activity/contribute/worksList.vue#L395-L410`）
3. **[created]** 条件：仅在 `this.questionnaireId` 非空时（`getList` 完成后顺序执行） → 执行 `getTypeMapList()`，调用 `FormUtils.getFirstFieldList({ formId: this.formId })` 查找 `fieldProperty === 'projectType'` 字段并提取作品类型枚举，首位插入 `{ t: '全部' }`。；结果：填充顶部「类型」筛选下拉与表格「作品类型」列映射表 `typeList`。 （证据：`src/views/activity/contribute/worksList.vue#L308`, `src/views/activity/contribute/worksList.vue#L412-L421`）

## 四、用户核心交互流

### 按类型/审核状态筛选及分页查询作品列表（`filter_and_paginate_works`）
- **触发入口**：`类型下拉 / 状态下拉 / 底部分页器` / `@change="_search" / @size-change="handleSizeChange" / @current-change="getList"`（`src/views/activity/contribute/worksList.vue#L8-L16`, `src/views/activity/contribute/worksList.vue#L142-L145`）
- **前置条件**：`questionnaireId` 非空。
  1. 条件：切换筛选条件（`_search` 重置 `page = 1`）、调整每页条数（`handleSizeChange` 重置 `page = 1`）或翻页时 → 调用 `getList()` 携带 `type`、`auditStatus`、`page`、`size` 请求 `worksCommissionList`。（`callId`: activitySet__worksList__c004__worksCommissionList） → 结果：刷新作品列表 `list` 与总条数 `total`。 （`src/views/activity/contribute/worksList.vue#L395-L410`, `src/views/activity/contribute/worksList.vue#L423-L432`）

### 行内气泡编辑作品浏览显示数与点赞显示数（`inline_edit_view_and_like_display`）
- **触发入口**：`浏览显示 / 点赞显示编辑图标` / `el-popover @after-enter / @hide="saveViewAndLikeDisplay('saveViewDisplay' | 'saveLikeDisplay', scope)"`（`src/views/activity/contribute/worksList.vue#L61-L88`, `src/views/activity/contribute/worksList.vue#L91-L118`）
- **前置条件**：行存在 `row.id`，且编辑后的数值与原 `row.viewDisplay` / `row.likeDisplay` 不相等。
  1. 条件：仅在 `row.id` 存在且修改后的 `viewDisplay`/`likeDisplay` 与原值不同时（未改动则清空草稿直接返回） → 气泡关闭触发 `saveViewAndLikeDisplay`，携带 `worksCommissionId`、`viewNum`、`likeNum`、`shId` 调用 `updateViewAndLikeDisplay` 提交修改。（`callId`: activitySet__worksList__c002__updateViewAndLikeDisplay） → 结果：接口成功后更新行对象对应显示数并尝试调用 `this.tableData.splice(index, 1, row)`（注意源码中 `tableData` 未定义，存在运行时异常风险），随后弹出修改成功提示并清空输入草稿。 （`src/views/activity/contribute/worksList.vue#L322-L356`）

### 导出作品列表（带附件或不带附件）并跳转导出任务列表（`export_works_list`）
- **触发入口**：`导出（带附件 / 不带附件）` / `el-dropdown @command="handleExportCommand"`（`src/views/activity/contribute/worksList.vue#L19-L27`）
- **前置条件**：`command` 非空（`withAttachment` 或 `withoutAttachment`）。；需在 `$confirm` 二次确认弹窗中点击确认；若在表格中勾选了行（`selectedIds.length > 0`），仅导出选中作品 ID。
  1. 条件：用户确认「您确定要导出此作品列表吗？」后 → 开启全屏导出 loading，携带 `shId`、`questionnaireId`、`exportTitle`、`needAttachments` 及可选 `workCommissionIds` 调用 `exportWorkCommissions` 创建导出任务。（`callId`: activitySet__worksList__c003__exportWorkCommissions） → 结果：若 `res.errno !== 0` 则提示警告，否则进入跳转步骤；`finally` 关闭全屏 loading。 （`src/views/activity/contribute/worksList.vue#L358-L393`）
  2. 条件：仅在 `exportWorkCommissions` 返回 `res.errno === 0` 时 → 调用 `this.$router.push({ path: '/dashboard/exportTaskList', query: {} })` 跳转至导出任务列表页。 → 结果：跳转至导出任务中心查看异步导出进度与下载文件。 （`src/views/activity/contribute/worksList.vue#L383-L386`）

### 查看单条作品表单提交详情（`view_work_form_detail`）
- **触发入口**：`详情` / `@click="workFormDetail(row)"`（`src/views/activity/contribute/worksList.vue#L134`, `src/views/activity/contribute/worksList.vue#L207`）
  1. 条件：无条件 → 执行 `workFormDetail(row)`，调用共享组件 `answer-vis`（`comp__components__xhyForm__answerVis`）的 `this.$refs.answer.getList({ recordId: row.id, formId: this.formId, subjectType: 13 })`。 → 结果：打开表单答案详情抽屉/弹窗展示该作品的完整表单提交内容。 （`src/views/activity/contribute/worksList.vue#L207`, `src/views/activity/contribute/worksList.vue#L434-L436`）

### 单个作品评审与提交（`single_work_audit`）
- **触发入口**：`评审 / 初审通过 / 提交` / `@click="workAudit(row)" / @click="auditForm.auditStatus = '1'" / @click="auditSubmit()"`（`src/views/activity/contribute/worksList.vue#L135`, `src/views/activity/contribute/worksList.vue#L157-L203`）
- **前置条件**：提交时 `auditForm.id` 非空且作品点评 `remark.length <= 500`。
  1. 条件：点击行「评审」（`row.id` 非空）时 → `workAudit(row)` 置 `auditType = ''`，调用 `workDetail(row.id)` 请求 `worksCommissionDetail` 拉取作品评审详情（若原 `auditStatus === 2` 回显为 `'1'`，默认奖项 `'入围作品'`），打开弹窗并在 `$nextTick` 后调用共享组件 `xhy-answer`（`comp__components__xhyForm__xhyAnswer`）的 `this.$refs.xhyanswer.getList({ recordId: row.id })` 加载作品表单内容。（`callId`: activitySet__worksList__c006__worksCommissionDetail） → 结果：展示单作品评审弹窗，可修改审核状态、奖项及不超过 500 字的作品点评。 （`src/views/activity/contribute/worksList.vue#L159`, `src/views/activity/contribute/worksList.vue#L450-L474`）
  2. 条件：点击「提交」且 `remark.length <= 500` 时 → `auditSubmit()` 当 `auditStatus * 1 < 1` 时清空 `prizeResult`，当 `prizeResult` 非空且不为 `'入围作品'` 时将 `auditStatus` 自动升为 `2`（已获奖），随后调用 `worksCommissionAudit` 提交评审结果。（`callId`: activitySet__worksList__c007__worksCommissionAudit） → 结果：提示操作结果；成功后调整翻页并进入列表刷新与关窗步骤。 （`src/views/activity/contribute/worksList.vue#L476-L485`）
  3. 条件：仅在 `worksCommissionAudit` 返回 `res.errno === 0` 时 → 调用 `getList()` 刷新主列表并关闭评审弹窗（`auditVis = false`）。（`callId`: activitySet__worksList__c004__worksCommissionList） → 结果：表格状态更新且退出评审弹窗。 （`src/views/activity/contribute/worksList.vue#L485-L497`）

### 批量作品连续评审（按待初审/初审通过/已获奖分 Tab 逐条切换）（`batch_sequential_work_audit`）
- **触发入口**：`作品评审 / 评审状态 Tab / 上一个 / 提交 / 下一个` / `@click="auditMult()" / @tab-click="activeChange" / @click="auditSubmit('mult', -1 | 1)"`（`src/views/activity/contribute/worksList.vue#L29`, `src/views/activity/contribute/worksList.vue#L149-L156`, `src/views/activity/contribute/worksList.vue#L193-L198`）
- **前置条件**：提交时 `auditForm.id` 非空且 `remark.length <= 500`。
  1. 条件：点击顶部「作品评审」（默认 `activeAudit = '0'`、`currentPage = 1`）或切换评审弹窗内 Tab（`activeChange` 重置 `currentPage = 1`）时 → 执行 `getCurrentWork()`，以 `page: this.currentPage`、`size: 1`、`auditStatus: this.activeAudit || null` 调用 `worksCommissionList` 获取当前待审单条作品与 `auditTotal`。（`callId`: activitySet__worksList__c008__worksCommissionList） → 结果：若当前分组无作品则置 `auditForm.id = ''`、`auditTotal = 0` 并展示「暂无数据」；否则进入 `workAudit(list[0], 'mult')` 加载详情。 （`src/views/activity/contribute/worksList.vue#L500-L529`）
  2. 条件：仅在 `getCurrentWork()` 返回至少一条作品时 → 调用 `workDetail(list[0].id)` 请求 `worksCommissionDetail` 并加载 `xhy-answer` 表单展示当前作品。（`callId`: activitySet__worksList__c006__worksCommissionDetail） → 结果：在批量评审弹窗内展示当前序号作品的表单与审核状态。 （`src/views/activity/contribute/worksList.vue#L450-L474`, `src/views/activity/contribute/worksList.vue#L522-L523`）
  3. 条件：点击「上一个」「提交」或「下一个」（`auditSubmit('mult', pageNum)`）且点评长度 ≤ 500 时 → 调用 `worksCommissionAudit` 提交当前作品评审结果；成功后刷新主列表 `getList()`，若新 `auditStatus` 仍与当前 `activeAudit` 相同则按 `currentPage += pageNum` 步进，并再次调用 `getCurrentWork()` 拉取下一条/上一条作品。（`callId`: activitySet__worksList__c007__worksCommissionAudit, activitySet__worksList__c004__worksCommissionList, activitySet__worksList__c008__worksCommissionList） → 结果：连续完成当前作品评审并自动切换至相邻待审作品。 （`src/views/activity/contribute/worksList.vue#L476-L498`, `src/views/activity/contribute/worksList.vue#L506-L524`）

### 删除投稿作品（`delete_work`）
- **触发入口**：`删除` / `@click="workDelete(row)"`（`src/views/activity/contribute/worksList.vue#L136`）
- **前置条件**：需在 `$confirm` 二次确认弹窗中点击确认。
  1. 条件：确认「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」后 → 调用 `worksCommissionDelete({ id: row.id })` 删除目标作品。（`callId`: activitySet__worksList__c005__worksCommissionDelete） → 结果：按 `res.errno === 0` 展示成功或警告提示。 （`src/views/activity/contribute/worksList.vue#L438-L441`）
  2. 条件：仅在删除返回 `res.errno === 0` 时 → 经 `delUpdatePage` 修正当前页码后重新调用 `getList()` 刷新作品列表。（`callId`: activitySet__worksList__c004__worksCommissionList） → 结果：已删除作品从表格移除并同步更新总数。 （`src/views/activity/contribute/worksList.vue#L442-L446`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__worksList__c001__detailList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireDetail` | `c883c0c0575ef23f1ca3bc79e087dcc52dcdbfb34be8ebe36b87a430c7e3199f` | - | `src/views/activity/contribute/worksList.vue#L313-L316` |
| `activitySet__worksList__c002__updateViewAndLikeDisplay` | saveViewAndLikeDisplay | `GET /admin/worksCommission/updateViewAndLikeDisplay` | `0b6cc86eb3b006140eb9d7bbb26275e62e3ee08e5d0ac6a586abb14e532810fb` | if (type === 'saveViewDisplay' && this.viewDisplay === row.viewDisplay) { this.viewDisplay = '' return ; if (type === 'saveLikeDisplay' && this.likeDisplay === row.likeDisplay) ... | `src/views/activity/contribute/worksList.vue#L346` |
| `activitySet__worksList__c003__exportWorkCommissions` | 导出 带附件 不带附件 | `GET /admin/worksCommission/exportWorkCommissions` | `6f572fb5ebaa486c10c3431d4854c931bede54ab4eb16449b94c51b115e9e076` | if(!command) return; | `src/views/activity/contribute/worksList.vue#L381` |
| `activitySet__worksList__c004__worksCommissionList` | 初始化/加载 | `GET /admin/worksCommission/list` | `f739d3b2a1988e8a9cbc2854055e8da5a312a57a852073de54cd652236dc3687` | if (!this.questionnaireId) return; | `src/views/activity/contribute/worksList.vue#L405` |
| `activitySet__worksList__c005__worksCommissionDelete` | 删除 | `POST /admin/worksCommission/delete` | `42a78b4294f365d6a855f6a34f50fc3827496b3ef6fa3c28e3f2fce6f5020d2d` | - | `src/views/activity/contribute/worksList.vue#L440` |
| `activitySet__worksList__c006__worksCommissionDetail` | workDetail | `GET /admin/worksCommission/detail` | `92be4f8e1db6c2d50395b54fbdf2afc5cb4ae111d9346cd012f3a1df27f3ad79` | - | `src/views/activity/contribute/worksList.vue#L464` |
| `activitySet__worksList__c007__worksCommissionAudit` | 提交 | `POST /admin/worksCommission/audit` | `5750a0e7b048c6a767394820124d7baa723c7e66d845a495f6d8a4e5faf29a67` | if(remark.length > 500) return this.$message.warning('作品点评不能超过500字'); | `src/views/activity/contribute/worksList.vue#L483` |
| `activitySet__worksList__c008__worksCommissionList` | getCurrentWork | `GET /admin/worksCommission/list` | `f739d3b2a1988e8a9cbc2854055e8da5a312a57a852073de54cd652236dc3687` | - | `src/views/activity/contribute/worksList.vue#L514` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__worksList__c001__detailList` | `data.formId` | `formId` | 是 | - | `src/views/activity/contribute/worksList.vue#L319` |
| `activitySet__worksList__c004__worksCommissionList` | `data.list` | `list` | 是 | - | `src/views/activity/contribute/worksList.vue#L408` |
| `activitySet__worksList__c004__worksCommissionList` | `data.total` | `total` | 是 | - | `src/views/activity/contribute/worksList.vue#L409` |
| `activitySet__worksList__c006__worksCommissionDetail` | `data.auditStatus` | `auditStatus` | 是 | - | `src/views/activity/contribute/worksList.vue#L468` |
| `activitySet__worksList__c006__worksCommissionDetail` | `data.auditStatus` | `auditStatus` | 是 | - | `src/views/activity/contribute/worksList.vue#L471` |
| `activitySet__worksList__c006__worksCommissionDetail` | `data.prizeResult` | `prizeResult` | 是 | - | `src/views/activity/contribute/worksList.vue#L472` |
| `activitySet__worksList__c008__worksCommissionList` | `data.list` | `list` | 是 | - | `src/views/activity/contribute/worksList.vue#L517` |
| `activitySet__worksList__c008__worksCommissionList` | `data.total` | `total` | 是 | - | `src/views/activity/contribute/worksList.vue#L523` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyAnswer`（`src/components/xhyForm/xhyAnswer.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/activity/contribute/worksList.vue#L383-L386`）

## 七、副作用与异常边界

- **[api_mutation]** `GET /admin/worksCommission/updateViewAndLikeDisplay`：行内气泡编辑后修改作品前端展示的浏览数或点赞数。（`src/views/activity/contribute/worksList.vue#L346-L355`）
- **[file_export]** `GET /admin/worksCommission/exportWorkCommissions`：触发后端异步导出全部或已勾选作品（可选带附件或不带附件）。（`src/views/activity/contribute/worksList.vue#L372-L389`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：提交作品导出任务成功后跳转至 `/dashboard/exportTaskList`。（`src/views/activity/contribute/worksList.vue#L383-L386`）
- **[api_mutation]** `POST /admin/worksCommission/audit`：单条或批量评审提交更新作品的审核状态、获奖结果及点评内容。（`src/views/activity/contribute/worksList.vue#L483-L497`）
- **[api_mutation]** `POST /admin/worksCommission/delete`：二次确认后永久删除指定投稿作品记录。（`src/views/activity/contribute/worksList.vue#L440-L446`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：点击行「详情」调用 `this.$refs.answer.getList(...)` 展示完整作品表单答案。（`src/views/activity/contribute/worksList.vue#L207`, `src/views/activity/contribute/worksList.vue#L434-L436`）
- **[shared_component_open]** `comp__components__xhyForm__xhyAnswer`：打开作品评审弹窗后调用 `this.$refs.xhyanswer.getList({ recordId })` 渲染作品提交内容。（`src/views/activity/contribute/worksList.vue#L159`, `src/views/activity/contribute/worksList.vue#L457-L460`）

- **边界/异常**：行内修改浏览显示数或点赞显示数成功返回后 → 第 350 行调用 `this.tableData.splice(index, 1, row)`，但组件 `data()` 实际列表字段名为 `list` 而非 `tableData`，会抛出未捕获的 `TypeError`，阻断后续成功提示与草稿清空。（`src/views/activity/contribute/worksList.vue#L256`, `src/views/activity/contribute/worksList.vue#L346-L355`）
- **边界/异常**：点击「导出」后的确认弹窗中选择取消或关闭 → `handleExportCommand` 的外层 `.catch()` 第 391 行引用了定义在 `.then()` 块级作用域内的 `const loading`，将触发 `ReferenceError: loading is not defined`。（`src/views/activity/contribute/worksList.vue#L362-L392`）
- **边界/异常**：点击表格行触发 `@row-click="selectCheckBox"` 切换勾选状态 → `selectCheckBox` 第 540 行使用 `this.selectedIds.includes(row.recordId)`，而 `selectedIds` 计算属性收集的是 `item.id`，字段不一致可能导致点击行无法正确反选。（`src/views/activity/contribute/worksList.vue#L231-L236`, `src/views/activity/contribute/worksList.vue#L539-L542`）
- **边界/异常**：作品点评字数超过 500 字或后端详情返回的 `remark` 为空（`null`/`undefined`） → 超过 500 字时弹出 warning「作品点评不能超过500字」拦截提交；若 `remark` 为 `null`/`undefined`，直接读取 `remark.length` 会抛出 `TypeError`。（`src/views/activity/contribute/worksList.vue#L478-L479`）
- **边界/异常**：批量评审模式下，在「已获奖」或「初审通过」Tab 调整作品状态导致该作品移出当前 Tab 分组 → `auditSubmit` 仅在 `auditStatus * 1 === this.activeAudit * 1` 时累加 `currentPage += pageNum`，状态变更导致条目移出当前分组时保持原 `currentPage` 直接拉取下一条补位作品。（`src/views/activity/contribute/worksList.vue#L489-L493`）

## 八、待核实项与不确定性

- 无显式不确定项。
