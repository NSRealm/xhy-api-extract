# `/activitySet/voteQuestList` — 活动管理 > 投票问题列表

- **`pageId`**：`activitySet__voteQuestList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/vote/voteQuestList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2124-L2132`

## 一、页面概览

该页面为「活动管理 / 投票问题列表」页（`/activitySet/voteQuestList`），静态配置了 `meta.hidden: true` 隐藏于左侧菜单，路由守卫不按 `res.path` 拦截 URL 直达，仅校验登录态。首屏通过 `pageStateMixin` 恢复分页状态并依据路由 query 参数 `id`（投票问卷 ID）拉取题目分页列表（`GET /admin/questionnaire/questionsList`），同时挂载 `DraggedSvg` 与拖拽排序能力（`updateQuestionSort`）。支持通过弹窗添加或编辑投票题目（编辑先调 `GET /admin/questionnaire/questionDetail`，保存动态调用 `questionDetailAdd` / `questionDetailUpdate`）、二次确认删除题目（`POST /admin/questionnaire/deleteQuestion`）、调用 `member-import` 批量导入投票题目，以及点击「设置选项」跳转至 `/activitySet/voteOptionList`。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 投票问题列表」（`/activitySet/voteQuestList`），静态隐藏于左侧导航栏，通常由投票列表页携带 `?id=<投票问卷ID>&questionName=<投票名称>` 跳转进入。
- **URL 参数**：`query.id`：必填，投票问卷主键 `questionnaireId`；存在时才触发首屏题目列表查询，并传给导入组件 `:commonId` 与保存参数。；`query.questionName`：投票标题名称，显示在页面顶部左侧。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/voteQuestList`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，不展示在左侧导航栏；其路径 `/activitySet/voteQuestList` 仍受 `getAddRoute` 后端 `res.path` 菜单树匹配规则管辖。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 添加/修改题目弹窗通过 `v-if="qustionVis"` 控制挂载与销毁，标题根据 `form.id ? '修改题目' : '添加题目'` 动态切换。
- 页面内未配置按钮级 `v-perm`、产品级别或分支机构门禁；模板末尾常驻挂载共享组件 `question-preview`（`previewObj.vis` 初始为 `false`，且模板无直接触发 `preview()` 的按钮）与 `member-import`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 处前端调用点全部命中后端契约（共 5 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（由局部混入 `pageStateMixin` 的 `created` 先执行） → 按 `this.$route.fullPath` 从 Vuex `state.pageCommonState` 恢复已缓存的 `page` 与 `size` 状态。；结果：若此前保存过本页分页参数则自动回填。 （证据：`src/views/activity/vote/voteQuestList.vue#L105`, `src/common/pageStateMixin.js#L10-L20`）
2. **[created]** 条件：设置 `needSetDataKeyMixin = ['page', 'size']` 与 `questionName`；仅在 `this.$route.query.id` 非空时发起列表请求 → 保存 `questionnaireId` 并调用 `getList()`，携带 `shId`、`questionnaireId`、`page`、`size` 请求 `questionDetailList` 拉取投票题目分页列表。（覆盖 `callId`: activitySet__voteQuestList__c001__questionDetailList）；结果：当 `res.errno === 0` 时更新 `list` 与 `count`，表格首列渲染共享图标组件 `DraggedSvg`；否则弹出 warning 提示。 （证据：`src/views/activity/vote/voteQuestList.vue#L15-L17`, `src/views/activity/vote/voteQuestList.vue#L162-L172`, `src/views/activity/vote/voteQuestList.vue#L181-L196`）
3. **[mounted]** 条件：无条件 → 执行 `initializeSortable()`，调用 `initDraggableUtil({ context: this, apiMethod: updateQuestionSort })` 初始化表格行拖拽排序功能，并挂载共享组件 `DraggedSvg`（`comp__components__column__DraggedSvg`）与 `question-preview`（`comp__components__questionPreview__index`）。；结果：管理员可拖动表格行重新调整投票题目顺序并持久化到后端。 （证据：`src/views/activity/vote/voteQuestList.vue#L16`, `src/views/activity/vote/voteQuestList.vue#L78`, `src/views/activity/vote/voteQuestList.vue#L159-L161`, `src/views/activity/vote/voteQuestList.vue#L175-L180`）

## 四、用户核心交互流

### 分页查询投票题目列表（`paginate_vote_questions`）
- **触发入口**：`底部分页器` / `@current-change="handleCurrentChange" / @size-change="_search"`（`src/views/activity/vote/voteQuestList.vue#L44-L46`）
- **前置条件**：`questionnaireId` 非空。
  1. 条件：翻页（`handleCurrentChange`）或调整每页条数（经防抖 `_search` 重置 `page = 1`）时 → 调用 `getList()` 发起 `questionDetailList` 查询。（`callId`: activitySet__voteQuestList__c001__questionDetailList） → 结果：刷新当前页题目列表 `list` 与总数 `count`。 （`src/views/activity/vote/voteQuestList.vue#L181-L196`, `src/views/activity/vote/voteQuestList.vue#L357-L359`, `src/views/activity/vote/voteQuestList.vue#L378-L381`）

### 批量导入投票题目（`import_vote_questions`）
- **触发入口**：`导入` / `@click="questionImport" / member-import @importSuccess="importSuccess"`（`src/views/activity/vote/voteQuestList.vue#L8`, `src/views/activity/vote/voteQuestList.vue#L79`）
  1. 条件：点击「导入」按钮时 → 调用 `this.$refs['past-member-import'].clickImport()` 打开共享导入组件 `member-import`（`comp__components__memberImport__memberImport`，`importType="voteQuestion"`，传入 `:commonId="questionnaireId"`）。 → 结果：打开投票题目导入弹窗处理文件上传。 （`src/views/activity/vote/voteQuestList.vue#L79`, `src/views/activity/vote/voteQuestList.vue#L370-L372`）
  2. 条件：仅在共享组件派发 `@importSuccess` 时 → 执行 `importSuccess()` 重新调用 `getList()` 拉取题目列表。（`callId`: activitySet__voteQuestList__c001__questionDetailList） → 结果：刷新表格展示导入后的题目列表。 （`src/views/activity/vote/voteQuestList.vue#L374-L376`）

### 添加或编辑投票题目（含最大/最少可选数量校验）（`add_or_edit_vote_question`）
- **触发入口**：`添加题目 / 编辑 / 确定 / 取消` / `@click="add()" / @click.stop="update(scope.row)" / @click="confirm()" / @click="cancel"`（`src/views/activity/vote/voteQuestList.vue#L9`, `src/views/activity/vote/voteQuestList.vue#L37`, `src/views/activity/vote/voteQuestList.vue#L48-L76`）
- **前置条件**：提交时必须满足：`questionTitle` 非空、`questionType`（最多可选）为正整数、`minSelectNum`（最少可选）为非负整数且 `Number(minSelectNum) <= Number(questionType)`。
  1. 条件：点击行「编辑」（`update(row)`）时；点击「添加题目」（`add()`）则直接初始化空白表单并打开弹窗 → 编辑模式携带 `shId` 与 `row.id` 调用 `questionDetail` 获取题目详情与已有 `optionsList`，回填 `form` 并置 `qustionVis = true` 打开弹窗。（`callId`: activitySet__voteQuestList__c003__questionDetail） → 结果：打开题目编辑弹窗并回填题目名称、最多可选与最少可选数量。 （`src/views/activity/vote/voteQuestList.vue#L225-L262`）
  2. 条件：在弹窗点击「确定」并通过所有输入校验后 → 根据 `params.id` 是否存在动态选择 `questionDetailUpdate` 或 `questionDetailAdd`，将参数 `JSON.stringify` 后发起保存请求（`loading = true`）。（`callId`: activitySet__voteQuestList__c004__questionDetailAdd, activitySet__voteQuestList__c005__questionDetailUpdate） → 结果：弹出成功或警告提示；当 `res.errno === 0` 时调用 `cancel()` 关闭弹窗并复位 `loading`。 （`src/views/activity/vote/voteQuestList.vue#L317-L345`）
  3. 条件：仅在题目新增/修改接口返回 `res.errno === 0` 时 → 重新执行 `getList()` 刷新投票题目列表。（`callId`: activitySet__voteQuestList__c001__questionDetailList） → 结果：表格同步反映新增或修改后的题目信息。 （`src/views/activity/vote/voteQuestList.vue#L337-L340`）

### 点击设置选项跳转投票选项列表页（`navigate_to_vote_option_list`）
- **触发入口**：`设置选项` / `@click.stop="goSetOption(scope.row)"`（`src/views/activity/vote/voteQuestList.vue#L38`）
  1. 条件：无条件 → 执行 `goSetOption(row)`，调用 `this.$router.push` 跳转至 `/activitySet/voteOptionList` 并携带 `query: { id: row.id }`。 → 结果：路由切换至该题目的投票选项管理页。 （`src/views/activity/vote/voteQuestList.vue#L198-L205`）

### 删除投票题目（`delete_vote_question`）
- **触发入口**：`删除` / `@click.stop="del(scope.row, scope.$index)"`（`src/views/activity/vote/voteQuestList.vue#L39`）
- **前置条件**：需在 `$confirm` 二次确认弹窗中点击确认。
  1. 条件：确认警告「确认删除此题目？删除后可能导致投票统计数据错误!」后 → 携带 `shId` 与 `row.id` 调用 `questionDetailDel` 删除题目。（`callId`: activitySet__voteQuestList__c002__questionDetailDel） → 结果：当 `res.errno === 0` 时提示「操作成功」，否则提示 `res.errmsg`。 （`src/views/activity/vote/voteQuestList.vue#L209-L224`）
  2. 条件：仅在删除返回 `res.errno === 0` 时 → 调用 `getList()` 刷新题目分页列表。（`callId`: activitySet__voteQuestList__c001__questionDetailList） → 结果：已删除题目从表格移除。 （`src/views/activity/vote/voteQuestList.vue#L217-L220`）

### 返回上一页（`return_parent_page`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/activity/vote/voteQuestList.vue#L10`）
  1. 条件：无条件 → 调用 `this.$closeTagView()` 关闭页签并执行 `this.$router.go(-1)`；离开销毁时 `pageStateMixin` 缓存 `page`、`size` 到 Vuex。 → 结果：退回投票管理上游页面。 （`src/views/activity/vote/voteQuestList.vue#L365-L368`, `src/common/pageStateMixin.js#L22-L39`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__voteQuestList__c001__questionDetailList` | 初始化/加载 | `GET /admin/questionnaire/questionsList` | `a9f75f18e49432ce5b148ce6b74fe78678601d9ec24a071d8e516e6b42e4ebf0` | - | `src/views/activity/vote/voteQuestList.vue#L182-L187` |
| `activitySet__voteQuestList__c002__questionDetailDel` | 删除 | `POST /admin/questionnaire/deleteQuestion` | `2cf616f26ffebd09e0d463a9336cf2a222f1bb05c37fefd9c9156ea3c80f1ca3` | - | `src/views/activity/vote/voteQuestList.vue#L213-L216` |
| `activitySet__voteQuestList__c003__questionDetail` | 编辑 | `GET /admin/questionnaire/questionDetail` | `60ce23dd82d75dd0cfd8ed02c343dc8f4cea2ffee9f34974fc2103e634c1eb62` | - | `src/views/activity/vote/voteQuestList.vue#L226-L229` |
| `activitySet__voteQuestList__c004__questionDetailAdd` | 确定 | `POST /admin/questionnaire/addQuestionOption` | `474a8ac1da1ce81707aa95ec1278c4c7108aa36eda163e497075818fd58fbaa6` | else of if (params.id) ; if (!positiveInteger0(this.form.minSelectNum)) return this.$message.warning('请输入正确的最少可选数量！'); | `src/views/activity/vote/voteQuestList.vue#L335` |
| `activitySet__voteQuestList__c005__questionDetailUpdate` | 确定 | `POST /admin/questionnaire/updateQuestionOption` | `0ab35d2c3a680eb2e4360c925b0a71d21ca1c36501ec37d452b14dfd49e8be9a` | if (params.id) ; if (!positiveInteger0(this.form.minSelectNum)) return this.$message.warning('请输入正确的最少可选数量！'); | `src/views/activity/vote/voteQuestList.vue#L335` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__voteQuestList__c001__questionDetailList` | `data.list` | `list` | 是 | - | `src/views/activity/vote/voteQuestList.vue#L191` |
| `activitySet__voteQuestList__c001__questionDetailList` | `data.count` | `count` | 是 | - | `src/views/activity/vote/voteQuestList.vue#L193` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__column__DraggedSvg`（`src/components/column/DraggedSvg.vue`，确定性：`confirmed`）
  - `comp__components__questionPreview__index`（`src/components/questionPreview/index.vue`，确定性：`confirmed`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__voteOptionList`（参数：id，`src/views/activity/vote/voteQuestList.vue#L199-L204`）
  - `go` → `-1`（参数：无，`src/views/activity/vote/voteQuestList.vue#L367`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/questionnaire/deleteQuestion`：二次确认后删除指定投票题目。（`src/views/activity/vote/voteQuestList.vue#L213-L222`）
- **[api_mutation]** `src/api/question.js#questionDetailAdd / questionDetailUpdate`：弹窗确认时通过动态函数变量 `confirmHttp` 提交新建或修改投票题目。（`src/views/activity/vote/voteQuestList.vue#L331-L344`）
- **[api_mutation]** `src/api/sortOrder.js#updateQuestionSort`：拖拽表格行排序后通过 `initDraggableUtil` 调用排序更新接口持久化题目顺序。（`src/views/activity/vote/voteQuestList.vue#L175-L180`）
- **[route_navigation]** `activitySet__voteOptionList`：点击行「设置选项」跳转至 `/activitySet/voteOptionList` 并传入 `query.id`。（`src/views/activity/vote/voteQuestList.vue#L198-L205`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：点击「导入」调用 `this.$refs['past-member-import'].clickImport()` 打开投票题目导入弹窗。（`src/views/activity/vote/voteQuestList.vue#L79`, `src/views/activity/vote/voteQuestList.vue#L370-L372`）
- **[vuex_write]** `PAGE_COMMON_STATE`：页面销毁时 `pageStateMixin` 将 `page` 与 `size` 持久化到 Vuex `pageCommonState[fullPath]`。（`src/views/activity/vote/voteQuestList.vue#L105`, `src/views/activity/vote/voteQuestList.vue#L163`, `src/common/pageStateMixin.js#L22-L39`）

- **边界/异常**：路由缺少 `query.id`（`questionnaireId` 为空） → `created()` 不调用 `getList()`，表格保持为空且无错误提示。（`src/views/activity/vote/voteQuestList.vue#L165-L170`）
- **边界/异常**：题目弹窗输入校验失败（标题为空、最多可选为空或非正整数、最少可选非非负整数、或最少可选 > 最多可选） → `confirm()` 依次弹出对应 warning 提示并阻断提交。（`src/views/activity/vote/voteQuestList.vue#L318-L330`）
- **边界/异常**：模板中未绑定 `preview()` 与本地选项增删改方法（`addOption` / `updateOption` / `delOption`） → 页面挂载了共享组件 `question-preview`（`comp__components__questionPreview__index`）但当前 UI 无按钮打开预览；投票选项维护已拆分至独立页面 `/activitySet/voteOptionList`。（`src/views/activity/vote/voteQuestList.vue#L78`, `src/views/activity/vote/voteQuestList.vue#L265-L309`, `src/views/activity/vote/voteQuestList.vue#L348-L354`）

## 八、待核实项与不确定性

- 无显式不确定项。
