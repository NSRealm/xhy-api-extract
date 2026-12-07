# `/activitySet/answerList` — 活动管理 > 答案列表

- **`pageId`**：`activitySet__answerList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/activity/question/answerList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2188-L2197`

## 一、页面概览

该页面为「活动管理 / 答案列表」（`/activitySet/answerList`），通过 `query.id` 与 `query.type` 统一承接问卷调查（`type=1`）、信息收集（`type=4`）和数据上报（`type=7`）的提交记录管理；静态配置 `meta.hidden: true` 并受后端 `res.path` 控制左侧菜单显隐，而路由守卫仅校验登录态且不按 `res.path` 拦截 URL 直达。首屏拉取问卷详情与分页答案列表（并随折叠子组件 `not-commit-list` 初始化未提交名单），支持日期与高级筛选、自定义列与前端排序、点击详情编辑表单答卷（`answer-vis`）、记录删除、多模式异步导出至导出任务页（`/dashboard/exportTaskList`）、跳转单份报告（`/activitySet/questReport`），以及在数据上报模式下提供上报检查（含未提交导出与复制提交）、数据统计（`/activitySet/dataStatistics`）和代填/复制上报能力。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 答案列表」（`/activitySet/answerList`），静态配置 `meta.hidden: true` 且启用 `meta.dynamicTitle: true`，通常由问卷、信息收集或数据上报列表页携带 `query.id` 与 `query.type` 跳转进入。
- **URL 参数**：`query.id`（必填）：问卷/信息收集/数据上报主键 ID，写入 `questionnaireId`；若缺失则 `created()` 直接提前返回不发起详情和列表请求。；`query.type`（可选，默认 `1`）：业务类型，`1`=问卷调查（`listType=8, subjectType=7`）、`4`=信息收集（`listType=7, subjectType=9`）、`7`=数据上报（`listType=10, subjectType=42`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/answerList`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，并由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/answerList` 动态决定左侧导航菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「上报检查」「数据统计」「添加」按钮以及表格操作列「复制」按钮仅在 `v-if="pageType === 7"`（数据上报模式）时显示。
- 「导出」按钮仅在 `v-if="selectedRows.length > 0"` 时展示勾选条数；下拉菜单中的「始终按搜索结果导出」分组（`searchExcel` / `searchFileExcel`）仅在 `v-if="hasFilterCondition"`（存在 `searchVal`、`dateRange` 或 `moreSearchParams` 任一筛选条件）时渲染。
- 动态表格列仅渲染 `v-if="column.show"` 的列；当 `column.prop === 'username' && column.fieldId < 10000` 时点击姓名触发 `drawerOpen` 打开用户抽屉，当不存在用户名列（`!hasUsernameColumn`）时改由 `column.prop === 'createTime'` 提交时间列承接点击打开用户抽屉。
- 操作列表头中的自定义列配置组件 `<custom-table-column>` 仅在 `v-if="questionnaireId"` 时渲染。
- 表格操作列「删除」按钮受 `v-if="canDeleteCurrentRecord"` 控制（并在 `del()` 内部二次校验）：`pageType === 1` 需具备 `$perm('questionList.deleteRecord')`，`pageType === 4` 需具备 `$perm('collectInfoList.deleteRecord')`，`pageType === 7` 等其余类型默认放行。
- 「添加/编辑上报」弹窗受 `v-if="commitVis"` 控制，弹窗内 `<form-list>` 仅在 `v-if="formList.length"` 时渲染。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：9 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页及折叠子组件 `notCommitList.vue` 关联的 9 个后端接口均归属 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` + `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 存在时 → 初始化 `questionnaireId = id` 与 `pageType = Number(type || 1)`，先 `await getDetail()` 调用 `detailList` 获取标题与关联表单 ID（`questionName`、`formId`），随后调用 `setMoreSearchList()` 经 `FormUtils.getFirstFieldList` 构建动态表单字段与选项缓存。（覆盖 `callId`: activitySet__answerList__c005__detailList）；结果：获取问卷标题、`formId` 与可搜索字段结构 `formListData` / `searchFieldList`。 （证据：`src/views/activity/question/answerList.vue#L296-L305`, `src/views/activity/question/answerList.vue#L375-L431`, `src/views/activity/question/answerList.vue#L488-L501`）
2. **[created]** 条件：仅在 `this.$route.query.id` 存在且 `getDetail()` 解析完成后 → 调用 `getList()`，序列化分页参数、日期范围与更多搜索参数请求 `answerList` 获取已提交答案分页列表，同步挂载 `xhy-table`、`field-table-column`、`custom-table-column`、`more-search` 与 `answer-vis` 共享组件。（覆盖 `callId`: activitySet__answerList__c007__answerList）；结果：计算序号并对每条记录 `username` 执行 `unescape`，更新表格 `list`、`count` 与 `notCommitList`，刷新 `more-search` 筛选项角标数量。 （证据：`src/views/activity/question/answerList.vue#L23-L24`, `src/views/activity/question/answerList.vue#L63-L133`, `src/views/activity/question/answerList.vue#L305`, `src/views/activity/question/answerList.vue#L521-L558`）
3. **[created]** 条件：折叠子组件 `not-commit-list` 随主模板无条件挂载时 → 子组件 `src/views/activity/dataReport/notCommitList.vue` 在 `created()` 钩子中立即执行 `getList()`，传入 `shId`、`questionnaireId`、`searchVal` 与 `moreSearchParams` 调用 `getNotCommit` 拉取未提交人员列表。（覆盖 `callId`: activitySet__answerList__c001__getNotCommit）；结果：预加载未提交人员数组 `notCommitList` 并同步更新子组件内 `more-search` 筛选计数。 （证据：`src/views/activity/question/answerList.vue#L158-L160`, `src/views/activity/dataReport/notCommitList.vue#L96-L113`）

## 四、用户核心交互流

### 按日期与更多条件筛选、自定义列、前端排序及分页查询答案列表（`filter_sort_customize_and_paginate`）
- **触发入口**：`日期范围选择器 / 更多搜索 / 自定义列配置 / 表头排序 / 底部分页器` / `@change="getList" / @requestListBySearch="requestListBySearch" / @updateTableColumns="updateTableColumns" / @sort-change="sortChange" / @current-change="handleCurrentChange" / @size-change="handleSizeChange"`（`src/views/activity/question/answerList.vue#L12-L24`, `src/views/activity/question/answerList.vue#L63-L66`, `src/views/activity/question/answerList.vue#L114-L115`, `src/views/activity/question/answerList.vue#L128-L131`）
- **前置条件**：自定义列更新时按 `pageTypeMap[pageType].listType` 持久化展示列，并将非 `createTime` 的首个日期字段 ID 记录为 `commitTimeFieldId`。
  1. 条件：通过日期选择器、更多搜索（`requestListBySearch`）或分页器变更查询条件时 → 调整每页条数时先将 `page` 重置为 1；组合 `dateRange`、`searchVal` 与 `moreSearchParams` 调用 `answerList` 拉取答案列表（排序事件 `sortChange` 仅对当前页 `list` 在前端就地排序）。（`callId`: activitySet__answerList__c007__answerList） → 结果：刷新表格数据、参与总人数 `count` 及已选行高亮状态。 （`src/views/activity/question/answerList.vue#L364-L373`, `src/views/activity/question/answerList.vue#L433-L486`, `src/views/activity/question/answerList.vue#L521-L558`, `src/views/activity/question/answerList.vue#L586-L594`）

### 查看与编辑单条答卷详情及打开用户抽屉（`view_and_edit_answer_detail`）
- **触发入口**：`详情 / 姓名或提交时间链接` / `@click.stop="detail(scope.row)" / @click="drawerOpen({type:'toUser', idObj: {userId: scope.row.userId}})" / @close="getList"`（`src/views/activity/question/answerList.vue#L81-L94`, `src/views/activity/question/answerList.vue#L119`, `src/views/activity/question/answerList.vue#L133-L135`）
- **前置条件**：点击姓名（或无姓名列时的提交时间）需 `scope.row.userId` 非空方可呈现链接态。
  1. 条件：点击行操作「详情」时 → 调用 `this.$refs.answer.getList({recordId: row.recordId, formId: this.formId})` 打开共享答卷编辑组件 `answer-vis`（`edit-form` 模式并传入 `updateSingleFieldAnsWithoutBiz` 作为字段更新 API）。 → 结果：展示完整表单答卷并支持单字段在线修订。 （`src/views/activity/question/answerList.vue#L133`, `src/views/activity/question/answerList.vue#L287-L289`, `src/views/activity/question/answerList.vue#L560-L562`）
  2. 条件：关闭 `answer-vis` 弹窗触发 `@close` 时 → 调用 `getList()` 重新请求 `answerList`。（`callId`: activitySet__answerList__c007__answerList） → 结果：列表同步反映答卷编辑后的最新内容。 （`src/views/activity/question/answerList.vue#L133`, `src/views/activity/question/answerList.vue#L521-L558`）

### 多模式导出答案（选中/全部或按搜索结果、可选附件）并跳转导出任务列表（`export_answers_to_task_list`）
- **触发入口**：`导出下拉菜单（仅表格数据 / 表格数据 + 附件 / 按搜索结果仅表格 / 按搜索结果 + 附件）` / `@command="moreExportExcel"`（`src/views/activity/question/answerList.vue#L26-L56`）
- **前置条件**：选择 `searchExcel` 或 `searchFileExcel` 要求当前存在筛选条件（`hasFilterCondition === true`）。；两种导出分支均需用户通过 `$confirm` 二次确认。
  1. 条件：选择 `default`（仅表格）或 `fileExcel`（含附件）并确认导出时 → 打开全屏 loading，收集当前可见列 `columnIds`、业务 `subjectType`/`taskType` 及勾选的 `recordIds`（未勾选则不传，代表导出全部），调用 `answerExport` 创建异步导出任务；若 `res.errno === 0` 则跳转至 `/dashboard/exportTaskList`。（`callId`: activitySet__answerList__c008__answerExport） → 结果：创建导出任务并跳转至导出任务列表页查看下载进度；失败时提示警告或「导出失败」并关闭 loading。 （`src/views/activity/question/answerList.vue#L611-L677`）
  2. 条件：选择 `searchExcel`（`needAttachments=false`）或 `searchFileExcel`（`needAttachments=true`）并确认导出时 → 忽略勾选行，携带当前可见列数组 `columnIds`、`searchVal`、`startTime`/`endTime` 与 `moreSearchParams` 调用 `exportCommitRecordWithSearch`；若 `res.errno === 0` 则跳转至 `/dashboard/exportTaskList`。（`callId`: activitySet__answerList__c009__exportCommitRecordWithSearch） → 结果：按当前筛选条件创建导出任务并跳转至导出任务列表页。 （`src/views/activity/question/answerList.vue#L687-L727`）

### 跳转单条答卷详情报告页（`export_single_answer_report`）
- **触发入口**：`导出（行操作）` / `@click.stop="goReport(scope.row)"`（`src/views/activity/question/answerList.vue#L121`）
- **前置条件**：目标行必须存在 `row.recordId`。
  1. 条件：仅在 `row.recordId` 存在时 → 调用 `this.$router.push` 跳转至 `/activitySet/questReport`，传入 `query: { id: row.recordId, questionnaireId: this.questionnaireId }`。 → 结果：进入单条答卷报告预览与导出页面。 （`src/views/activity/question/answerList.vue#L564-L573`）

### 删除单条答案记录（`delete_answer_record`）
- **触发入口**：`删除` / `@click.stop="del(scope.row)"`（`src/views/activity/question/answerList.vue#L122`）
- **前置条件**：满足 `canDeleteCurrentRecord` 权限校验（`pageType=1` 需 `questionList.deleteRecord`，`pageType=4` 需 `collectInfoList.deleteRecord`，`pageType=7` 默认允许）。；需通过二次确认弹窗「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」。
  1. 条件：权限校验通过且用户确认删除后 → 调用 `deleteAnswer` 传入 `recordId: row.recordId` 执行删除。（`callId`: activitySet__answerList__c006__deleteAnswer） → 结果：根据 `res.errno === 0` 展示成功或警告提示。 （`src/views/activity/question/answerList.vue#L502-L511`）
  2. 条件：仅在 `deleteAnswer` 返回 `res.errno === 0` 时 → 先计算删除后的有效页码 `delUpdatePage({oldPage: this.page, data: this.list})`，再调用 `getList()` 重新加载列表。（`callId`: activitySet__answerList__c007__answerList） → 结果：列表刷新并移除已删除的答案记录。 （`src/views/activity/question/answerList.vue#L512-L515`）

### 数据上报模式下代填添加或复制上报记录（`data_report_add_or_copy_commit`）
- **触发入口**：`添加 / 复制 / 保存` / `@click="commit()" / @click.stop="copy(scope.row)" / @click="commitConfirm"`（`src/views/activity/question/answerList.vue#L58`, `src/views/activity/question/answerList.vue#L120`, `src/views/activity/question/answerList.vue#L137-L156`）
- **前置条件**：仅在 `pageType === 7`（数据上报模式）下展示「添加」与行操作「复制」按钮。；保存前必须在 `search-user` 中选定提交人（`commitForm.userId` 非空）且 `form-list` 表单校验通过（`answer !== -1`）。
  1. 条件：点击「添加」（拷贝空白 `formListData`）或「复制」（经 `FormUtils.getFirstFieldList` 回填历史记录字段并触发 `searchUser.remoteMethod` 回显提交人）时 → 打开 `commitVis` 弹窗，挂载 `search-user` 与 `form-list` 共享组件供管理员选择提交人并填写/修改表单内容。 → 结果：展示预填或空白的数据上报表单弹窗。 （`src/views/activity/question/answerList.vue#L137-L151`, `src/views/activity/question/answerList.vue#L309-L328`）
  2. 条件：点击「保存」（带 `v-prevent-re-click`）且已选择 `commitForm.userId` 且表单校验未返回 `-1` 时 → 调用 `questionnaireCommit` 提交 `commitForm`（`userId`/`recordId`）、`shId`、`formId`、`answers` 与 `questionnaireId`。（`callId`: activitySet__answerList__c004__questionnaireCommit） → 结果：提示提交结果；成功时关闭弹窗、清空 `formList` 与 `commitForm`。 （`src/views/activity/question/answerList.vue#L330-L352`）
  3. 条件：仅在 `questionnaireCommit` 返回 `res.errno === 0` 时 → 重新调用 `getList()` 刷新主表格数据。（`callId`: activitySet__answerList__c007__answerList） → 结果：主列表刷新展示新增或复制提交的上报记录。 （`src/views/activity/question/answerList.vue#L351`）

### 数据上报检查：查询/导出未提交人员并复制历史记录提交（`data_report_not_commit_check_and_copy_submit`）
- **触发入口**：`上报检查 / 检查条件 / 导出 / 复制提交` / `@click="showNotCommitDialog" / @requestListBySearch="requestListBySearch" / @click.stop="exportList()" / @click="copySubmit(scope.row)" / @copy-submit="handleCopySubmit"`（`src/views/activity/question/answerList.vue#L7`, `src/views/activity/question/answerList.vue#L158-L160`, `src/views/activity/dataReport/notCommitList.vue#L8-L12`, `src/views/activity/dataReport/notCommitList.vue#L38`）
- **前置条件**：「上报检查」入口仅在 `pageType === 7` 时展示。；导出未提交人员列表前需通过 `$confirm('您确定要导出吗？')` 确认。
  1. 条件：点击「上报检查」打开未提交人员弹窗，并在弹窗内调整「检查条件」筛选时 → 打开 `not-commit-list` 弹窗；变更 `more-search` 检查条件触发 `requestListBySearch()` 后调用 `getNotCommit` 重新拉取未提交人员列表。（`callId`: activitySet__answerList__c001__getNotCommit） → 结果：刷新弹窗内的未提交人员表格。 （`src/views/activity/question/answerList.vue#L679-L681`, `src/views/activity/dataReport/notCommitList.vue#L102-L113`, `src/views/activity/dataReport/notCommitList.vue#L143-L152`）
  2. 条件：点击弹窗内「导出」按钮并确认时 → 开启全屏 loading，携带 `shId`、`questionnaireId`、`searchVal` 与 `moreSearchParams` 调用 `exportNotCommit`；若 `res.errno === 0` 则将 `window.location.href` 指向返回的下载链接并关闭 loading。（`callId`: activitySet__answerList__c002__exportNotCommit） → 结果：直接触发浏览器下载未提交人员表格文件。 （`src/views/activity/dataReport/notCommitList.vue#L115-L141`）
  3. 条件：点击某未提交人员行的「复制提交」时 → 调用 `getLatestCommit`（传 `shId`、`questionnaireId`、`userId` 与 `fieldId: commitFieldId`）查询该用户最近一次历史提交；若存在有效记录，关闭未提交弹窗并向父组件 emit `copy-submit`，由父组件 `handleCopySubmit` 打开 `commitVis` 弹窗并回填表单与提交人供管理员确认保存。（`callId`: activitySet__answerList__c003__getLatestCommit） → 结果：若该用户存在历史记录则进入预填好的上报提交弹窗（保存时走 `questionnaireCommit`）；若无历史提交记录则弹出警告「该用户无提交记录」。 （`src/views/activity/dataReport/notCommitList.vue#L154-L184`, `src/views/activity/question/answerList.vue#L730-L745`）

### 跳转数据统计页或返回上一页（`navigate_to_data_statistics_or_return`）
- **触发入口**：`数据统计 / 返 回` / `@click="clickDataStatistics" / @click="returnBack()"`（`src/views/activity/question/answerList.vue#L8`, `src/views/activity/question/answerList.vue#L60`）
- **前置条件**：「数据统计」按钮仅在 `pageType === 7` 时展示。
  1. 条件：点击「数据统计」时 → 调用 `this.$router.push` 跳转至 `/activitySet/dataStatistics`，携带 `query: { id: this.questionnaireId, formId: this.formId }`；点击「返 回」则执行混入方法 `returnBack()` 关闭页签并后退。 → 结果：进入数据上报统计分析页，或关闭当前页签返回上游列表页。 （`src/views/activity/question/answerList.vue#L355-L363`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__answerList__c001__getNotCommit` | 初始化/加载 | `POST /admin/questionnaire/getNotCommit` | `062ea551f06e51786e2f9b6519f2757ca914b931b32b8768290cc85b109b7f8a` | - | `src/views/activity/dataReport/notCommitList.vue#L103-L108` |
| `activitySet__answerList__c002__exportNotCommit` | 导出 | `POST /admin/questionnaire/exportNotCommit` | `9179455717106be0d47d25463d773bc6f0829efc291559a6df68bfe4e567bb25` | - | `src/views/activity/dataReport/notCommitList.vue#L128-L133` |
| `activitySet__answerList__c003__getLatestCommit` | 复制提交 | `POST /admin/questionnaire/getLatestCommit` | `3004a294ef6ecc6fbc230018bb03682b55d1580bc4d14837ab08a2d0623a60da` | - | `src/views/activity/dataReport/notCommitList.vue#L156-L161` |
| `activitySet__answerList__c004__questionnaireCommit` | 保存 | `POST /admin/questionnaire/questionnaireCommit` | `71102497d75a47c5293a74d9de8f40de2a105d576eb05585ede0334d6bd07018` | if (!this.commitForm.userId) return this.$message.warning('请选择提交人'); ; if (answer === -1) return; | `src/views/activity/question/answerList.vue#L342` |
| `activitySet__answerList__c005__detailList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireDetail` | `c883c0c0575ef23f1ca3bc79e087dcc52dcdbfb34be8ebe36b87a430c7e3199f` | - | `src/views/activity/question/answerList.vue#L490-L493` |
| `activitySet__answerList__c006__deleteAnswer` | 删除 | `POST /admin/questionnaire/deleteAnswer` | `06e28d0b868147680ce0cb3492b24fe81f1c9e356ae3a30783550c05ad32a657` | if (!this.canDeleteCurrentRecord) return this.$message.warning('暂无记录删除权限') | `src/views/activity/question/answerList.vue#L510` |
| `activitySet__answerList__c007__answerList` | el-date-picker | `POST /admin/questionnaire/getUserListByQuestionnaireId` | `c1691a2ff4dda9e45b063218f94f06a1f69a11995956ef1a51dfa0e1c6a36e4d` | - | `src/views/activity/question/answerList.vue#L528-L537` |
| `activitySet__answerList__c008__answerExport` | exportExcel | `GET /admin/form/export` | `efcc185c0076924d578b9725b5bc3a61baedc592948023f780ceff6aa78a781f` | - | `src/views/activity/question/answerList.vue#L656` |
| `activitySet__answerList__c009__exportCommitRecordWithSearch` | exportExcelWithSearch | `POST /admin/questionnaire/exportCommitRecordWithSearch` | `b316aacc3906ee2234d8d0b7c4e9e202e3c20142dcd47f2a40cbbb0452306e52` | - | `src/views/activity/question/answerList.vue#L715` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__answerList__c003__getLatestCommit` | `data.id` | `id` | 是 | - | `src/views/activity/dataReport/notCommitList.vue#L166` |
| `activitySet__answerList__c003__getLatestCommit` | `data.recordId` | `recordId` | 是 | - | `src/views/activity/dataReport/notCommitList.vue#L177` |
| `activitySet__answerList__c003__getLatestCommit` | `data.pageFieldAnswers` | `pageFieldAnswers` | 是 | - | `src/views/activity/dataReport/notCommitList.vue#L178` |
| `activitySet__answerList__c005__detailList` | `data.title` | `title` | 是 | - | `src/views/activity/question/answerList.vue#L496` |
| `activitySet__answerList__c005__detailList` | `data.formId` | `formId` | 是 | - | `src/views/activity/question/answerList.vue#L497` |
| `activitySet__answerList__c007__answerList` | `data.list` | `list` | 是 | - | `src/views/activity/question/answerList.vue#L541` |
| `activitySet__answerList__c007__answerList` | `data.notCommitList` | `notCommitList` | 是 | - | `src/views/activity/question/answerList.vue#L542` |
| `activitySet__answerList__c007__answerList` | `data.count` | `count` | 是 | - | `src/views/activity/question/answerList.vue#L553` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__moreSearch`（`src/components/util/moreSearch.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__xhyTable__fieldTableColumn`（`src/components/xhyTable/fieldTableColumn.vue`，确定性：`conditional`）
  - `comp__components__table__CustomTableColumn`（`src/components/table/CustomTableColumn.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
  - `comp__components__util__searchUser`（`src/components/util/searchUser.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__dataStatistics`（参数：id, formId，`src/views/activity/question/answerList.vue#L356-L362`）
  - `push` → `activitySet__questReport`（参数：id, questionnaireId，`src/views/activity/question/answerList.vue#L566-L572`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/activity/question/answerList.vue#L658-L661`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/activity/question/answerList.vue#L718-L721`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/questionnaire/questionnaireCommit`：数据上报模式下通过添加、复制或未提交复制提交弹窗保存表单数据。（`src/views/activity/question/answerList.vue#L342-L352`）
- **[api_mutation]** `POST /admin/questionnaire/deleteAnswer`：确认删除指定 `recordId` 的答卷/上报记录。（`src/views/activity/question/answerList.vue#L510-L515`）
- **[file_export]** `GET /admin/form/export`：按勾选或全部记录创建表格/含附件异步导出任务并跳转 `/dashboard/exportTaskList`。（`src/views/activity/question/answerList.vue#L656-L661`）
- **[file_export]** `POST /admin/questionnaire/exportCommitRecordWithSearch`：按当前日期和高级搜索条件创建表格/含附件异步导出任务并跳转 `/dashboard/exportTaskList`。（`src/views/activity/question/answerList.vue#L715-L721`）
- **[file_export]** `POST /admin/questionnaire/exportNotCommit`：在未提交人员弹窗中导出未提交名单并直接跳转 `window.location.href` 下载文件。（`src/views/activity/dataReport/notCommitList.vue#L128-L137`）
- **[route_navigation]** `activitySet__dataStatistics`：点击「数据统计」跳转至 `/activitySet/dataStatistics`，传入 `id` 与 `formId`。（`src/views/activity/question/answerList.vue#L356-L362`）
- **[route_navigation]** `activitySet__questReport`：点击行操作「导出」跳转至 `/activitySet/questReport`，传入 `id: row.recordId` 与 `questionnaireId`。（`src/views/activity/question/answerList.vue#L566-L572`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：表格数据异步导出提交成功后跳转至 `/dashboard/exportTaskList`。（`src/views/activity/question/answerList.vue#L658-L661`, `src/views/activity/question/answerList.vue#L718-L721`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis`：点击行操作「详情」打开答卷编辑查看弹窗，关闭后刷新列表。（`src/views/activity/question/answerList.vue#L133`, `src/views/activity/question/answerList.vue#L560-L562`）

- **边界/异常**：URL 缺少 `query.id` 时进入页面 → `created()` 直接 `return`，不会调用 `detailList` 或 `answerList`，但折叠子组件 `not-commit-list` 仍会在挂载时以空 `questionnaireId` 调用一次 `getNotCommit`。（`src/views/activity/question/answerList.vue#L158-L160`, `src/views/activity/question/answerList.vue#L297-L298`, `src/views/activity/dataReport/notCommitList.vue#L96-L108`）
- **边界/异常**：点击行操作「导出」时 `row.recordId` 为空，或无删除权限时调用 `del()` → `goReport` 静默返回不跳转；`del()` 拦截并警告提示「暂无记录删除权限」。（`src/views/activity/question/answerList.vue#L503`, `src/views/activity/question/answerList.vue#L565`）
- **边界/异常**：数据上报提交弹窗未选择提交人（`!commitForm.userId`）或表单校验未通过（`answer === -1`） → 未选提交人时提示「请选择提交人」并中止；表单校验失败时直接返回，不调用 `questionnaireCommit`。（`src/views/activity/question/answerList.vue#L331-L333`）
- **边界/异常**：未提交人员点击「复制提交」但后端未返回历史记录（`!res.data || !res?.data?.id`），或 `exportNotCommit` 返回非 0 错误码 → 无历史记录时提示「该用户无提交记录」且不关闭弹窗；`exportNotCommit` 返回 `res.errno !== 0` 时直接 `return` 提示警告，未在非 0 分支关闭全屏 `loading`。（`src/views/activity/dataReport/notCommitList.vue#L135-L138`, `src/views/activity/dataReport/notCommitList.vue#L166-L169`）
- **边界/异常**：分页器翻页回调 `handleCurrentChange(val)` 的字段赋值笔误 → 方法内部将 `val` 赋给 `this.pager` 而非 `this.page`，依赖模板 `:current-page.sync="page"` 同步更新当前页码后再发起 `getList()`。（`src/views/activity/question/answerList.vue#L128-L131`, `src/views/activity/question/answerList.vue#L591-L594`）

## 八、待核实项与不确定性

- 无显式不确定项。
