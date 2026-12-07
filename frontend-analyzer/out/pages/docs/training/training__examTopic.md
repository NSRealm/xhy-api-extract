# `/training/examTopic` — 在线培训 > 考试题目

- **`pageId`**：`training__examTopic` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/exam/examTopic.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3132-L3140`

## 一、页面概览

「考试题目」页（/training/examTopic，路由表中静态声明 meta.hidden: true）是某个题库的题目维护台：由「在线培训 -> 考试题库」列表行内「题目」按钮（src/views/onlineTraining/questionBank.vue 的 goTopic）带入 query 的 id（题库 ID）、questionName（题库名）、fullCredit（考试配置总分），顶部显示「题库：{{ questionName }}」与「题目数量：{{ total }}」。该静态 hidden 在动态注册时会被 permission.js 第 42–44 行按后端返回的 res.path 重算，只影响左侧导航是否出现；路由准入仅校验登录态，本路由不在 whiteList 也无 meta.adminPerm，不按后端菜单路径拦截 URL 直达。首屏在 created 中解析 query 后直接同步调用 getList（GET /admin/questionnaire/questionsList），列表由共享组件 xhy-table 承载，勾选后出现批量操作区并可批量删除；行内支持修改（GET /admin/questionnaire/questionDetail 回填后用 fullTask 把富文本转 COS 再 questionDetailAdd/questionDetailUpdate 保存）、删除（POST /admin/questionnaire/deleteQuestion）与处置「题目有误」上报（GET /admin/questionnaire/markProblem 固定传 isProblem: false）；另有添加题目弹窗（含 wEditor 富文本、选项增删改、题目/选项图片 COS 直传）、批量添加题目弹窗（预检 POST /admin/questionnaire/preBatchAdd + 保存 POST /admin/questionnaire/batchAdd）、题目导入弹窗 member-import 与导出（GET /admin/questionnaire/exportQuestions 成功后跳 /dashboard/exportTaskList）。「配置题目」分数弹窗与其 set() / updateScoreConfig() 链路在模板中没有打开入口，属不可达死代码。

## 二、四层权限与入口约束

- **访问入口**：由「在线培训 -> 考试题库」页（src/views/onlineTraining/questionBank.vue，路由 /training/questionBank）列表行内「题目」按钮 goTopic 跳转到 /training/examTopic，并在 query 携带 id（题库 ID）、questionName（题库名称）、fullCredit（题库配置总分）。本路由在路由表中静态声明 meta.hidden: true，左侧菜单最终显隐由 permission.js 第 31–53 行的 getAddRoute 按后端返回的 res.path 重算（后端返回该路径时菜单显示，未返回时隐藏）；该静态 hidden 只影响左侧导航，不参与路由注册，也不按后端菜单路径拦截 URL 直达——已登录管理员可直接输入 URL 访问，只是不带 query.id 时页面不会加载题目列表。
- **URL 参数**：id=题库（questionnaire）ID：created 中赋给 this.questionnaireId，非空时才调用 getList；同时作为成员导入组件的 :commonId 与批量预检/批量保存的 questionnaireId；questionName=题库名称：渲染在顶部「题库：{{ questionName }}」，并用于导出标题 exportTitle = (this.questionName || '题目') + '导出'；fullCredit=考试配置总分：仅在「配置题目」弹窗中展示「考试配置总分: {{ fullCredit }}」，页面其余逻辑不消费

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/examTopic`） · 静态隐藏：`True`
- 路由表第 3132–3140 行为本路由静态声明了 meta.hidden: true（hiddenInMenu: true），但未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧菜单最终显隐由 permission.js 第 31–53 行的 getAddRoute 在 ChamberDetail 返回后重算：本路由非 adminPerm 路由，执行 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，即后端 res.path 返回 /training/examTopic 时左侧菜单显示、未返回时隐藏；静态声明的 hidden 会被该重算结果取代，仅作为初始值
- 该层只决定左侧导航是否出现，不参与路由注册与 URL 直达拦截

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内（isWhiteList: false），进入前须通过登录态校验：permission.js 第 160–168 行在缺 shId / adminId / Authorization 时重定向 /login；缺少 query.id 时页面仍会渲染，只是不加载题目列表
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达；本路由无 meta.adminPerm、无 proRouter 物理裁剪，后端菜单路径不参与直达拦截

### 2.3 页内控件门控（`uiElementGuards`）
- 题目名称搜索框 @input="_search"（maxlength=100、clearable），每次键入即回到第 1 页重查
- 「保存」按钮仅在 v-if="batchResult.questionList.length > 0 && batchResult.questionList.length + '' === batchAdd.questionCount" 成立时渲染：预检返回的成功题目非空且其条数按字符串与输入框 batchAdd.questionCount 完全相等；该条件不要求 batchResult.errorList 为空，预检存在失败项但把题目总数填成成功条数时按钮同样会出现
- 预检结果区仅当 batchResult.errorList.length > 0 || batchResult.questionList.length > 0 时显示（errorList 为空时文字为绿色，否则红色）；序号不连续提示仅当 batchResult.questNoErrorList.length > 0 时显示
- 行内橙色警告图标按钮 v-if="scope.row.isProblem"，仅对已被考生上报有误的题目显示
- 题目弹窗内：选项列表区 v-if="form.questionType === 0 || form.questionType === 1 || form.questionType === 6"；判断题答案 v-if="form.questionType === 3"；填空/问答答案 v-if="form.questionType === 4 || form.questionType === 5"；关键词答案 v-if="form.questionType === 5"；填空数量 v-if="form.questionType === 4"
- 题目详细区由 v-show="toggleDetail" 控制显示，答案解析区由 v-if="toggleAnalysisDetail" 控制挂载，两者都在 v-if="qustionVis" 的题目弹窗内
- 「配置题目」弹窗 v-if="setVis"，但全页没有任何把 setVis 置 true 的模板事件——仅 set() 方法内置 true 而 set 未绑定，该弹窗与 set() 内的 scoreConfig 请求实际不可达

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 12 处前端调用点，其中 10 处命中后端契约（对应 10 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。其余 2 处调用（/admin/questionnaire/scoreConfig（UNMATCHED_FRONTEND_ONLY）、/admin/questionnaire/updateScoreConfig（UNMATCHED_FRONTEND_ONLY））未匹配到后端 v1 契约路由，其服务端鉴权策略暂无法基于后端契约断言。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 this.$route.query.id 非空时（created 内 if (questionnaireId) 才执行 questionnaireId 赋值与 getList） → created 读取 this.$route.query 的 id / questionName / fullCredit 分别写入 this.questionnaireId（经局部变量 questionnaireId）、this.questionName、this.fullCredit；query.id 为真时同步调用 this.getList()，由 getList 组 params = { shId: this.$getShId(), questionnaireId, page, size } 并在 this.title 非空时补 title，然后 GET /admin/questionnaire/questionsList 拉取当前页题目。（覆盖 `callId`: training__examTopic__c005__questionDetailList）；结果：errno !== 0 时 $message.warning(errmsg)；errno === 0 时把 res.data.list 写入 this.list 并为每行补 index = (this.page - 1) * this.size + i + 1、this.total = res.count，表格渲染题目序号/名称/类型/创建时间与操作列。 （证据：`src/views/onlineTraining/exam/examTopic.vue#L553-L561`, `src/views/onlineTraining/exam/examTopic.vue#L690-L710`）

## 四、用户核心交互流

### 按题目名称搜索与翻页（`flow_search_and_pagination`）
- **触发入口**：`「请输入题目名称」搜索框；底部分页器` / `@input="_search"；@current-change="getList" / @size-change="_search"`（`src/views/onlineTraining/exam/examTopic.vue#L10-L11`, `src/views/onlineTraining/exam/examTopic.vue#L54-L58`）
- **前置条件**：questionnaireId 非空才有题目可查（getList 不做非空校验，questionnaireId 为空时仍会带着空值发包）；搜索框每次输入立即触发，无防抖
  1. 条件：无条件 → _search() 先把 this.page 重置为 1，再调用 getList()；getList 中 if (this.title) params.title = this.title 把题目名称并入查询条件。（`callId`: training__examTopic__c005__questionDetailList） → 结果：列表与 total 按题目名称过滤后的结果刷新并回到第 1 页。 （`src/views/onlineTraining/exam/examTopic.vue#L649-L652`, `src/views/onlineTraining/exam/examTopic.vue#L690-L698`）
  2. 条件：无条件 → 翻页触发 @current-change="getList"（直接按新 page 查询）；修改每页条数触发 @size-change="_search"（先 page = 1 再查询）。分页参数 :page-size.sync="size"、:total="total"，可选条数来自全局 mixin 的 pageSizeArrayMixin = [10, 20, 50, 100]。（`callId`: training__examTopic__c005__questionDetailList） → 结果：按新页码/每页条数重新拉取题目列表，序号列按 page 与 size 重新编号。 （`src/views/onlineTraining/exam/examTopic.vue#L54-L58`, `src/views/onlineTraining/exam/examTopic.vue#L700-L708`, `src/common/mixins/commonMixins.js#L9`, `src/main.js#L63`）

### 添加题目并保存（`flow_add_question`）
- **触发入口**：`「添加题目」` / `@click="add()"`（`src/views/onlineTraining/exam/examTopic.vue#L12`）
- **前置条件**：无前置条件；add() 把 questionType 默认为 1（单选题）、answerNum 默认为 1，并打开 addIptVis 与 qustionVis
  1. 条件：无条件 → add() 重置 this.form（questionTitle 空、questionType=1、list=[]、correctOptions 空、analysis 空、thumbImg 空、answerNum=1、keywords 空），清空 this.questionContent 与 this.radioVal，并把 qustionVis / addIptVis 置 true、toggleDetail / toggleAnalysisDetail 复位为 false，弹出「添加题目」弹窗（标题取 form.id ? '修改题目' : '添加题目'）。 → 结果：弹窗以新增态打开，题目类型下拉可在单选题/多选题/不定项选择题/判断题/填空题/问答题之间切换。 （`src/views/onlineTraining/exam/examTopic.vue#L787-L805`, `src/views/onlineTraining/exam/examTopic.vue#L195-L196`, `src/views/onlineTraining/exam/examTopic.vue#L448-L473`）
  2. 条件：仅在通过 confirm() 内全部前置校验后 → 点「确定」执行 confirm()：先 fullTask.setCosUrl(this.questionContent, params.id || 'add') 与 fullTask.setCosUrl(params.analysis, `analysis-${params.id}`) 把两段富文本转存为 COS 链接，再按 let confirmHttp = params.id ? questionDetailUpdate : questionDetailAdd 选择新增/更新接口提交（loading 置 true，结果后复位）。（`callId`: training__examTopic__c009__questionDetailAdd, training__examTopic__c010__questionDetailUpdate） → 结果：errno === 0 时提示「成功」、收起弹窗并 this.getList() 刷新列表；否则提示 res.errmsg。这两个保存接口未出现在本页契约 apiCalls 中，故不占用 callId。 （`src/views/onlineTraining/exam/examTopic.vue#L942-L959`）

### 修改已有题目（`flow_edit_question`）
- **触发入口**：`行内「修改」` / `@click.stop="update(scope.row)"`（`src/views/onlineTraining/exam/examTopic.vue#L41`）
- **前置条件**：题目弹窗（ref 无，直接操作 this.form）共用同一套字段，修改态 form.id 非空时弹窗标题为「修改题目」
  1. 条件：无条件 → update(row) 执行 GET /admin/questionnaire/questionDetail，参数 { shId: this.$getShId(), id: row.id }；成功后拆出 detail 与 optionsList，把正确答案对应的 option 写入 this.radioVal，重建 this.form（含 questionType 为 3 时 correctOptions 转数字），并用 await fullTask.getHtmlStr 把 detail.analysis 与 detail.questionContent 还原为富文本 HTML。（`callId`: training__examTopic__c007__questionDetail） → 结果：errno !== 0 时提示 errmsg；成功时 detail.questionType 不是 -2 / -1 才把 optionsList 写回 form.list，经 handleQuestionType({item, forward: false}) 把 42–45 归一为填空题类型 4，最后 qustionVis = true 打开弹窗并回填全部字段。 （`src/views/onlineTraining/exam/examTopic.vue#L732-L767`, `src/views/onlineTraining/exam/examTopic.vue#L961-L968`）
  2. 条件：仅在通过 confirm() 内全部前置校验后 → 弹窗内点「确定」执行 confirm()，因 params.id 非空选择 questionDetailUpdate 提交更新（同样先经 handleQuestionType({item: params}) 与 fullTask.setCosUrl 处理富文本）。 → 结果：errno === 0 时提示「成功」、cancel() 关弹窗并 getList() 刷新；该更新接口不在本页契约 apiCalls 中。 （`src/views/onlineTraining/exam/examTopic.vue#L944-L958`）

### 删除单道题目（`flow_delete_question`）
- **触发入口**：`行内「删除」` / `@click.stop="del(scope.row, scope.$index)"`（`src/views/onlineTraining/exam/examTopic.vue#L42`）
- **前置条件**：二次确认 $confirm('确认删除此题目？', '提示', {type: 'warning'})
  1. 条件：无条件（确认后） → del(row, index) 在 $confirm 的 then 中执行 POST /admin/questionnaire/deleteQuestion，参数 { shId: this.$getShId(), id: row.id }。（`callId`: training__examTopic__c006__questionDetailDel） → 结果：errno === 0 时先用全局 mixin 的 delUpdatePage({oldPage: this.page, data: this.list}) 修正页码（该页数据条数 <= 1 且 oldPage > 1 时回退一页），再 getList() 刷新并提示「操作成功」；否则 $message.warning(res.errmsg)。 （`src/views/onlineTraining/exam/examTopic.vue#L714-L730`, `src/common/mixins/commonMixins.js#L67-L73`, `src/main.js#L63`）

### 勾选后批量删除题目（`flow_batch_delete`）
- **触发入口**：`表格批量操作区「批量删除」` / `@click="batchDelete()"（xhy-table 的 #batch 插槽）`（`src/views/onlineTraining/exam/examTopic.vue#L22-L26`）
- **前置条件**：必须先勾选行：xhy-table 的 showBatch 计算属性为 this.selectedRows.length && this.$slots.batch && this.$slots.batch.length，未勾选时批量区（含「已选N项」与「批量删除」）整体不渲染；未勾选直接调用时提示「请选择要删除的题目」并 return；确认框为 $confirm('确认要批量删除选中的题目吗？')；表格 data 变化时 xhy-table 的 watch data 会执行 clearSelection，列表刷新后勾选被清空
  1. 条件：仅在 this.selectedRows.length 非空且确认删除后 → batchDelete 取 const ids = this.selectedRows.map(row => row.id) 并 join(',')，POST /admin/questionnaire/batchDeleteQuestion，参数 { shId: this.$getShId(), ids, questionnaireId: this.questionnaireId }。（`callId`: training__examTopic__c012__batchDeleteQuestion） → 结果：errno === 0 时提示「操作成功」，调用 this.$refs.Table.clearSelection() 清空勾选、selectedRows 置空并 getList() 刷新；否则 $message.warning(res.errmsg)。 （`src/views/onlineTraining/exam/examTopic.vue#L1022-L1048`, `src/components/xhyTable/xhyTable.vue#L42-L44`, `src/components/xhyTable/xhyTable.vue#L58-L61`）

### 批量添加题目（预检后保存）（`flow_batch_add`）
- **触发入口**：`「批量添加题目」` / `@click="batchAddShow()"`（`src/views/onlineTraining/exam/examTopic.vue#L13`）
- **前置条件**：弹窗按题目类型分三个 Tab：判断题(name="3")、单选题(name="1")、多选题(name="0")，切换 Tab 触发 @tab-click="changeType" 只清空已填的题目文本 batchAdd.content（序号分隔符、选项分隔符、答案格式、题目总数等其余输入保留）；保存按钮需满足 v-if="batchResult.questionList.length > 0 && batchResult.questionList.length + '' === batchAdd.questionCount"
  1. 条件：无条件 → batchAddShow() 把 this.batchAdd.show 置 true，弹出「批量添加题目」弹窗（宽 1200px）；changeType() 在切换 Tab 时清空 batchAdd.content。 → 结果：弹窗打开，可粘贴题目文本并设置题目序号分隔符、选项分隔符、答案格式、题目总数等解析参数。 （`src/views/onlineTraining/exam/examTopic.vue#L564-L569`, `src/views/onlineTraining/exam/examTopic.vue#L82-L154`）
  2. 条件：无条件 → 「预检」执行 checkBatchAdd()：先把 batchAdd.questionnaireId = this.questionnaireId、batchAdd.shId = this.$getShId()，再 POST /admin/questionnaire/preBatchAdd。（`callId`: training__examTopic__c001__preBatchAdd） → 结果：errno !== 0 时提示 errmsg；成功时把返回的 res.data.errorList / questList / questNoErrorList 分别写入 batchResult.errorList / questionList / questNoErrorList，界面显示「总共N个题目，预检失败M个」与不连续序号提示；errorList 为空时文字为绿色。 （`src/views/onlineTraining/exam/examTopic.vue#L570-L580`, `src/views/onlineTraining/exam/examTopic.vue#L156-L192`）
  3. 条件：仅在 batchResult.questionList.length > 0 && batchResult.questionList.length + '' === batchAdd.questionCount 成立、保存按钮已渲染时 → 「保存」执行 batchAddQuest()：同样先补 questionnaireId 与 shId，再 POST /admin/questionnaire/batchAdd 提交整批解析结果。（`callId`: training__examTopic__c002__batchAddQuestions） → 结果：errno !== 0 时提示 errmsg；成功时 $message.success(res) 提示后置结果（源码在此之后没有再调用 getList，需手动刷新或重进页面才能看到新题目）。 （`src/views/onlineTraining/exam/examTopic.vue#L581-L590`, `src/views/onlineTraining/exam/examTopic.vue#L165-L166`）

### 导出题目并跳转导出任务列表（`flow_export_questions`）
- **触发入口**：`「导出题目」` / `@click="questionExport"`（`src/views/onlineTraining/exam/examTopic.vue#L14`）
- **前置条件**：二次确认 $confirm('确认导出题目的抽取，回答和正确次数？', '提示', {type: 'warning'})
  1. 条件：无条件（确认后） → questionExport 调用 GET /admin/questionnaire/exportQuestions，参数 { shId: this.$getShId(), questionnaireId: this.questionnaireId, exportTitle: (this.questionName || '题目') + '导出' }。（`callId`: training__examTopic__c008__exportQuestions） → 结果：errno !== 0 时提示 errmsg 并结束；errno === 0 时提示「导出任务已创建」并进入下一步跳转。 （`src/views/onlineTraining/exam/examTopic.vue#L769-L779`）
  2. 条件：仅在导出接口返回 errno === 0 时 → this.$router.push({ path: '/dashboard/exportTaskList' }) 跳转到导出任务列表查看进度。 → 结果：离开题目列表进入导出任务列表页。 （`src/views/onlineTraining/exam/examTopic.vue#L780-L782`）

### 导入题目（`flow_import_questions`）
- **触发入口**：`「导入题目」` / `@click="_importQuestion()"`（`src/views/onlineTraining/exam/examTopic.vue#L15`）
- **前置条件**：成员导入组件以 ref="member-question-import"、:commonId="questionnaireId"、importType="question" 常驻挂载
  1. 条件：无条件 → _importQuestion 调用 this.$refs['member-question-import'].clickImport() 打开共享组件 member-import 的导入弹窗（importType="question" 走题目导入模板与解析）。 → 结果：弹出题目导入弹窗（组件内部 12 个导入相关接口未在本页展开）；导入成功 emit importSuccess 后本页 importSuccess() 调用 getList 刷新列表。 （`src/views/onlineTraining/exam/examTopic.vue#L682-L688`, `src/views/onlineTraining/exam/examTopic.vue#L387-L388`）

### 处置「题目有误」上报（取消标记）（`flow_mark_problem`）
- **触发入口**：`行内橙色警告图标按钮（tooltip：有考生上报题目有误，请及时确认）` / `@click.stop="handleProblemMark(scope.row)"，v-if="scope.row.isProblem"`（`src/views/onlineTraining/exam/examTopic.vue#L44-L48`）
- **前置条件**：该行数据 isProblem 为真，否则按钮不渲染；二次确认 $confirm('确认要取消该题目的标记吗？')
  1. 条件：仅在确认后 → handleProblemMark(row) 调用 GET /admin/questionnaire/markProblem，固定提交 { id: row.id, isProblem: false }（即只做「取消标记」，不提供保留标记的分支）。（`callId`: training__examTopic__c011__markProblem） → 结果：按 res.errno === 0 选择 success/warning 提示 res.errmsg；errno === 0 时调用 this.getList() 刷新列表；若确认框被取消（err === 'cancel'）则静默，其它异常提示「操作失败」。 （`src/views/onlineTraining/exam/examTopic.vue#L997-L1020`）

### 配置题目分数（弹窗无打开入口，当前不可达）（`flow_score_config`）
- **触发入口**：`「配置题目」弹窗底部「确定」按钮（v-if="setVis"）` / `@click="updateScoreConfig()"`（`src/views/onlineTraining/exam/examTopic.vue#L76-L79`）
- **前置条件**：setVis 必须为 true，而全页只有 set() 方法内置 this.setVis = true；set() 在模板中没有绑定任何 @click、也没有生命周期或其它方法调用它，因此该弹窗无入口、实际不可达（属死代码）；同理「取消」按钮只执行 setVis = false，弹窗打不开时也不可达
  1. 条件：仅在 set() 被调用时（模板未绑定，实际不可达） → set() 首行 if (!this.questionnaireId) return；随后清空 this.nums，调用 GET /admin/questionnaire/scoreConfig，参数 { questionnaireId: this.questionnaireId }。（`callId`: training__examTopic__c003__scoreConfig） → 结果：errno !== 0 时提示 errmsg；res.data 为空数组时提示「暂无题目，请先添加题目！」并 return；有数据则写入 scoreConfigList、以 $set 把每个分值的题目数写入 nums，并把 setVis 置 true 打开弹窗。 （`src/views/onlineTraining/exam/examTopic.vue#L626-L647`）
  2. 条件：仅在弹窗已打开（setVis 为 true，实际不可达）时 → 「确定」执行 updateScoreConfig()：逐条校验 item.num 是否小于 0 或含小数、是否超过 item.questionNum，全部通过后 JSON.stringify(params) 并以 JSON 体 POST /admin/questionnaire/updateScoreConfig。（`callId`: training__examTopic__c004__updateScoreConfig） → 结果：校验失败分别提示「请输入正确的题目数！」与「分数为X分的题目数超出！」并 return；请求后按 errno === 0 提示 success/warning，成功时 setVis = false 关闭弹窗。 （`src/views/onlineTraining/exam/examTopic.vue#L661-L680`）

### 题目选项的新增、编辑与删除（`flow_option_edit`）
- **触发入口**：`「添加选项」、选项行内 ✓ / 铅笔 / 垃圾桶按钮` / `@click="addOptionIpt"、@click="addOption"、@click="clickEdit(item,index)"、@click="updateOption"、@click="delOption(item, index)"`（`src/views/onlineTraining/exam/examTopic.vue#L293-L301`, `src/views/onlineTraining/exam/examTopic.vue#L333-L340`）
- **前置条件**：整个选项区 v-if="form.questionType === 0 || form.questionType === 1 || form.questionType === 6"（多选/单选/不定项才显示）；正确答案由 el-checkbox-group v-model="radioVal" 收集，:max="form.questionType === 1 ? 1 : 100000"（单选最多一个）；输入框内按回车（@keyup.enter.native）等同于点 ✓
  1. 条件：无条件 → addOptionIpt(type) 若有未保存的编辑（this.updateIdx !== ''）先 updateOption() 保存，然后置 addIptVis = true 显示新增选项输入行，并把 addOptionType 设为 type === 1 ? 1 : 0。 → 结果：出现「选项内容」输入框与图片上传/确认按钮。 （`src/views/onlineTraining/exam/examTopic.vue#L808-L813`, `src/views/onlineTraining/exam/examTopic.vue#L306-L336`）
  2. 条件：无条件 → addOption 在 !this.optionName && !this.addOptionThumbImg 时直接收起输入行；若同名选项已存在（this.optionName 非空且 findIndex >= 0）提示「请勿添加重复选项！」并清空输入；否则把 { id: null, option, optionType, thumbImg } push 进 form.list（$set 触发响应）并收起输入行、清空待添加图片。 → 结果：选项被追加到选项列表，可继续添加下一个选项。 （`src/views/onlineTraining/exam/examTopic.vue#L823-L847`）
  3. 条件：无条件 → clickEdit(item,index) 先结算未保存的编辑与未添加的输入，再把 updateIdx 置为该行索引、optionEdit 置为该选项文案；updateOption 把新文案写回 form.list 并同步替换 radioVal 中已选中的旧文案，updateIdx 复位为空；delOption 先按选项文案从 radioVal 中移除勾选，再 splice 掉该选项并 $forceUpdate。 → 结果：选项文案与正确答案勾选保持一致地增删改；删除后列表立即刷新。 （`src/views/onlineTraining/exam/examTopic.vue#L849-L892`）

### 为题目或选项上传配图（COS 直传）（`flow_upload_image`）
- **触发入口**：`题目名称旁 / 选项行内 / 新增选项行的「上传图片」按钮` / `:http-request="httpRequestCosTmp"（acceped 后缀 .jpg,.jpeg,.png）`（`src/views/onlineTraining/exam/examTopic.vue#L216-L222`, `src/views/onlineTraining/exam/examTopic.vue#L325-L331`）
- **前置条件**：e-upload 设置 :show-file-list="false"、action=""，完全走自定义 http-request；选项行内与新增选项行的上传按钮分别受 v-if="updateIdx === index" 与 addIptVis 控制；已上传的图片可点右上角 x 触发 delThumbImg(type, index)，其实现等同 upload_img('', type, index) 清空对应字段
  1. 条件：无条件 → httpRequestCosTmp 转调 httpRequestCos，以 { filePath: file, typeName: 'member', type: 'info', tmp: false } 调用 src/api/cos.js 的 cosUploadFileObj 上传到 COS，成功后回调 onSuccess。 → 结果：上传返回的 COS 地址进入 upload_img：key 为 'titleThumbImg' 写 form.thumbImg；'optionThumbImg' 同时更新 form.list[index].thumbImg 与 radioVal 中已选项文案；'addOptionThumbImg' 写 this.addOptionThumbImg。 （`src/views/onlineTraining/exam/examTopic.vue#L596-L623`）

### 展开/收起题目详细与答案解析编辑区（`flow_toggle_editor_panels`）
- **触发入口**：`「点击展开 / 点击收起」条（题目详细、答案解析各一处）` / `@click="toggleDetail = !toggleDetail" / @click="toggleAnalysisDetail = !toggleAnalysisDetail"`（`src/views/onlineTraining/exam/examTopic.vue#L228-L231`, `src/views/onlineTraining/exam/examTopic.vue#L364-L367`）
- **前置条件**：两处折叠条都在 v-if="qustionVis" 的题目弹窗内；题目详细内容用 v-show、答案解析内容用 v-if 控制
  1. 条件：无条件 → 点击折叠条翻转对应布尔值：题目详细区切换 v-show="toggleDetail"，答案解析区切换 v-if="toggleAnalysisDetail" 并据此挂载/卸载 wEditor（分别绑定 questionContent 与 form.analysis）。 → 结果：对应富文本编辑器显示或隐藏，箭头图标按 is-reverse 类翻转。 （`src/views/onlineTraining/exam/examTopic.vue#L226-L236`, `src/views/onlineTraining/exam/examTopic.vue#L362-L372`）

### 切换题目类型并清空既有选项与答案（`flow_change_question_type`）
- **触发入口**：`题目类型下拉（选项：单选题/多选题/不定项选择题/判断题/填空题/问答题）` / `@change="changeQuestionType"`（`src/views/onlineTraining/exam/examTopic.vue#L238-L244`）
- **前置条件**：题型来自 typeArr（1/0/6/3/4/5），列表展示时另有 extraArr（4/42/43/44/45）用于把「填空题(每题N空)」映射回类型名
  1. 条件：无条件 → changeQuestionType 把 this.form.list 置空、this.form.correctOptions 置空、this.form.keywords 置空、this.radioVal 置空。 → 结果：切换题型后已填的选项与答案被清空，界面按新题型渲染对应答案控件（判断题单选/填空问答文本域/选项列表等）。 （`src/views/onlineTraining/exam/examTopic.vue#L654-L659`, `src/views/onlineTraining/exam/examTopic.vue#L346-L376`）

### 返回上一页（`flow_return_parent`）
- **触发入口**：`「返 回」` / `@click="returnParentPage()"`（`src/views/onlineTraining/exam/examTopic.vue#L16`）
- **前置条件**：无前置条件（本页 methods 内自行实现，未走 mixin 的 returnBack）
  1. 条件：无条件 → returnParentPage() 先 this.$closeTagView() 关闭当前标签页，再 this.$router.go(-1) 回退到上一页（即进入本页的题库/试卷列表）。 → 结果：关闭当前页签并返回上一页。 （`src/views/onlineTraining/exam/examTopic.vue#L992-L995`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__examTopic__c001__preBatchAdd` | 预检 | `POST /admin/questionnaire/preBatchAdd` | `45eadf7070740f784f318778bb88c5851ee55df147bc513da8a0aee9d45d8040` | - | `src/views/onlineTraining/exam/examTopic.vue#L573` |
| `training__examTopic__c002__batchAddQuestions` | 保存 | `POST /admin/questionnaire/batchAdd` | `73ef7fcf4ab3090fb9dd50a245e6eff07a16e7fb47e61da5698ebd091b65a6b4` | - | `src/views/onlineTraining/exam/examTopic.vue#L584` |
| `training__examTopic__c003__scoreConfig` | set | `GET /admin/questionnaire/scoreConfig` | `UNMATCHED_FRONTEND_ONLY` | if (!this.questionnaireId) return; | `src/views/onlineTraining/exam/examTopic.vue#L630-L632` |
| `training__examTopic__c004__updateScoreConfig` | 确定 | `POST /admin/questionnaire/updateScoreConfig` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/onlineTraining/exam/examTopic.vue#L676` |
| `training__examTopic__c005__questionDetailList` | 初始化/加载 | `GET /admin/questionnaire/questionsList` | `a9f75f18e49432ce5b148ce6b74fe78678601d9ec24a071d8e516e6b42e4ebf0` | - | `src/views/onlineTraining/exam/examTopic.vue#L698` |
| `training__examTopic__c006__questionDetailDel` | 删除 | `POST /admin/questionnaire/deleteQuestion` | `2cf616f26ffebd09e0d463a9336cf2a222f1bb05c37fefd9c9156ea3c80f1ca3` | - | `src/views/onlineTraining/exam/examTopic.vue#L718-L721` |
| `training__examTopic__c007__questionDetail` | 修改 | `GET /admin/questionnaire/questionDetail` | `60ce23dd82d75dd0cfd8ed02c343dc8f4cea2ffee9f34974fc2103e634c1eb62` | - | `src/views/onlineTraining/exam/examTopic.vue#L733-L736` |
| `training__examTopic__c008__exportQuestions` | 导出题目 | `GET /admin/questionnaire/exportQuestions` | `c231e7b86e999a2d504061d6574bbf2aa4aa7b283e243ccb35fd2b4481103c78` | - | `src/views/onlineTraining/exam/examTopic.vue#L773-L777` |
| `training__examTopic__c009__questionDetailAdd` | 确定 | `POST /admin/questionnaire/addQuestionOption` | `474a8ac1da1ce81707aa95ec1278c4c7108aa36eda163e497075818fd58fbaa6` | else of if (params.id) | `src/views/onlineTraining/exam/examTopic.vue#L949` |
| `training__examTopic__c010__questionDetailUpdate` | 确定 | `POST /admin/questionnaire/updateQuestionOption` | `0ab35d2c3a680eb2e4360c925b0a71d21ca1c36501ec37d452b14dfd49e8be9a` | if (params.id) | `src/views/onlineTraining/exam/examTopic.vue#L949` |
| `training__examTopic__c011__markProblem` | el-button | `GET /admin/questionnaire/markProblem` | `fb68163a4f6fa9ed9a38657d683743d87e5006da4517e14541c96cf91d3c5a85` | - | `src/views/onlineTraining/exam/examTopic.vue#L1005-L1008` |
| `training__examTopic__c012__batchDeleteQuestion` | 批量删除 | `POST /admin/questionnaire/batchDeleteQuestion` | `e5f936b8756990f228276e939007719947bd6f5cf119a032e1f6ec4dfac32fbe` | if (!this.selectedRows.length) { return this.$message.warning('请选择要删除的题目'); } | `src/views/onlineTraining/exam/examTopic.vue#L1033-L1037` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__examTopic__c001__preBatchAdd` | `data.errorList` | `errorList` | 是 | - | `src/views/onlineTraining/exam/examTopic.vue#L576` |
| `training__examTopic__c001__preBatchAdd` | `data.questList` | `questList` | 是 | - | `src/views/onlineTraining/exam/examTopic.vue#L577` |
| `training__examTopic__c001__preBatchAdd` | `data.questNoErrorList` | `questNoErrorList` | 是 | - | `src/views/onlineTraining/exam/examTopic.vue#L578` |
| `training__examTopic__c005__questionDetailList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/examTopic.vue#L702` |
| `training__examTopic__c005__questionDetailList` | `data.count` | `count` | 是 | - | `src/views/onlineTraining/exam/examTopic.vue#L707` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`conditional`）
  - `comp__components__wEditor__wEditor`（`src/components/wEditor/wEditor.vue`，确定性：`conditional`）
  - `comp__components__questionPreview__index`（`src/components/questionPreview/index.vue`，确定性：`confirmed`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/onlineTraining/exam/examTopic.vue#L780-L782`）
  - `go` → `-1`（参数：无，`src/views/onlineTraining/exam/examTopic.vue#L994`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：题目列表由 xhy-table 承载（ref="Table"、:row-key="getRowKeys"、@selection-change="handleSelectionChange"），勾选行数大于 0 且存在 #batch 插槽时渲染批量操作区（「已选N项」+「批量删除」）；批量删除成功后本页调用其 clearSelection() 清空勾选，其 watch data 在列表刷新时也会自动 clearSelection。（`src/views/onlineTraining/exam/examTopic.vue#L20-L52`, `src/components/xhyTable/xhyTable.vue#L4-L7`, `src/components/xhyTable/xhyTable.vue#L58-L61`, `src/components/xhyTable/xhyTable.vue#L86-L89`）
- **[shared_component_open]** `comp__components__wEditor__wEditor`：题目详细（v-model="questionContent"，v-show=toggleDetail）与答案解析（v-model="form.analysis"，v-if=toggleAnalysisDetail）各挂一个 wEditor 富文本编辑器，保存时分别经 fullTask.setCosUrl 转存 COS 后再提交。（`src/views/onlineTraining/exam/examTopic.vue#L233`, `src/views/onlineTraining/exam/examTopic.vue#L369`, `src/views/onlineTraining/exam/examTopic.vue#L947-L948`）
- **[shared_component_open]** `comp__components__questionPreview__index`：题目预览弹窗 question-preview 以 :previewObj="previewObj" 常驻挂载，内部自带 questionPreview 接口；但打开它的 preview() 方法在模板中没有绑定（原「预览」按钮在源码第 7 行被整段注释），previewObj.vis 恒为 false，弹窗实际不会出现。（`src/views/onlineTraining/exam/examTopic.vue#L386`, `src/views/onlineTraining/exam/examTopic.vue#L971-L977`, `src/views/onlineTraining/exam/examTopic.vue#L7`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：题目导入弹窗组件 member-import 以 ref="member-question-import"、:commonId="questionnaireId"、importType="question" 常驻挂载，内部含 12 个导入模板/解析接口；「导入题目」按钮调用其 clickImport() 打开，导入成功后经 @importSuccess="importSuccess" 触发 getList 刷新列表。（`src/views/onlineTraining/exam/examTopic.vue#L387-L388`, `src/views/onlineTraining/exam/examTopic.vue#L682-L688`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：题目配图、选项配图与新增选项配图均由 el-upload 的 :http-request="httpRequestCosTmp" 走自定义上传：cosUploadFileObj({ filePath: file, typeName: 'member', type: 'info', tmp: false })，成功后 upload_img 把返回地址写回 form.thumbImg / form.list[index].thumbImg / addOptionThumbImg。（`src/views/onlineTraining/exam/examTopic.vue#L596-L623`, `src/views/onlineTraining/exam/examTopic.vue#L216-L222`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：导出题目接口返回 errno === 0 后执行 $router.push({ path: '/dashboard/exportTaskList' }) 跳转导出任务列表。（`src/views/onlineTraining/exam/examTopic.vue#L779-L782`）
- **[route_navigation]** `router.go(-1)：返回上一页`：「返 回」按钮执行 returnParentPage()：$closeTagView() 关闭当前标签 + $router.go(-1) 回退上一页。（`src/views/onlineTraining/exam/examTopic.vue#L992-L995`, `src/views/onlineTraining/exam/examTopic.vue#L16`）

- **边界/异常**：URL 未携带 query.id → created 中 if (questionnaireId) 不成立，this.questionnaireId 保持空串、getList() 不会被调用：页面顶部仍显示「题库：」「题目数量：0」，表格为空；此后搜索/翻页仍会带着空 questionnaireId 发包，而 set() 有 if (!this.questionnaireId) return 保护。（`src/views/onlineTraining/exam/examTopic.vue#L553-L561`, `src/views/onlineTraining/exam/examTopic.vue#L626-L627`）
- **边界/异常**：「配置题目」分数弹窗与 set() / updateScoreConfig() 链路 → setVis 只在 set() 内被置 true，而 set() 在模板中没有任何 @click、也没有生命周期或其它方法引用它，弹窗无入口、不可达，属未绑定的死代码；因此 c003 scoreConfig 与 c004 updateScoreConfig 两个调用在界面上无法触发（本文仅在源码调用点层面覆盖它们）。（`src/views/onlineTraining/exam/examTopic.vue#L60-L80`, `src/views/onlineTraining/exam/examTopic.vue#L626-L680`）
- **边界/异常**：预览方法 preview() → 模板中「预览」按钮在源码第 7 行被 HTML 注释包裹，preview() 未被任何事件绑定，previewObj.vis 恒为 false —— question-preview 组件虽挂载，但预览弹窗不可达、preview() 属未绑定死代码。（`src/views/onlineTraining/exam/examTopic.vue#L7`, `src/views/onlineTraining/exam/examTopic.vue#L386`, `src/views/onlineTraining/exam/examTopic.vue#L971-L977`）
- **边界/异常**：题目弹窗「确定」时未填题目名称 → confirm() 首行 if (!this.form.questionTitle) 提示「请输入题目名称！」并 return，不发请求。（`src/views/onlineTraining/exam/examTopic.vue#L902-L903`）
- **边界/异常**：仍有未保存的选项编辑（this.updateIdx !== ''） → confirm() 提示「您还有没有保存的选项！」并 return，必须先在行内点 ✓ 或回车保存选项。（`src/views/onlineTraining/exam/examTopic.vue#L905`）
- **边界/异常**：多选/单选/不定项题型的选项与答案校验 → !this.form.list.length 提示「请至少添加一个选项！」；多选 list.length < 2 提示「多选题请至少添加两个选项！」；!this.radioVal.length 提示「请选择正确答案（直接点击选项即可选择正确答案）！」；单选题 radioVal.length > 1 提示「单选题只能有一个正确答案！」；多选题 radioVal.length < 2 提示「多选题请至少设置两个正确答案！」。（`src/views/onlineTraining/exam/examTopic.vue#L911-L918`）
- **边界/异常**：判断题未选正确/错误，或填空/问答题未填答案 → 判断题 correctOptions 既不是 1 也不是 0 时提示「请选择判断题的答案，正确或者错误！」；填空/问答题 correctOptions 为空时按题型提示「请输入填空题的正确答案！」或「请输入问答题的正确答案！」。（`src/views/onlineTraining/exam/examTopic.vue#L923-L926`）
- **边界/异常**：填空题的填空数量与答案行数不一致 → answerNum 为空提示「请设置填空数量！」；correctOptions 按 \n 切分后存在空白行时提示「第 N 个答案未填写」；answers.length !== Number(this.form.answerNum) 时提示「填空数量与填写的答案数量不一致！」并 return。（`src/views/onlineTraining/exam/examTopic.vue#L927-L940`）
- **边界/异常**：填空题「填空数量」输入非法字符或越界 → handleInput 用 /[^\d]/g 剔除非数字、去除前导 0；val > 5 时置 5、val < 1 时置空串，因此该输入实际只接受 1–5。（`src/views/onlineTraining/exam/examTopic.vue#L815-L821`, `src/views/onlineTraining/exam/examTopic.vue#L374-L376`）
- **边界/异常**：批量添加时「保存」按钮的显示条件 → 按钮仅在 batchResult.questionList.length > 0 && batchResult.questionList.length + '' === batchAdd.questionCount 时渲染：题目总数来自输入框（字符串），必须与预检成功条数按字符串比对完全相等，否则预检后看不到保存按钮。（`src/views/onlineTraining/exam/examTopic.vue#L165-L166`）
- **边界/异常**：预检结果显示的颜色与序号提示 → 结果行 :style 依 batchResult.errorList.length === 0 取绿色、否则红色，且仅在 errorList 或 questionList 非空时渲染；questNoErrorList 非空时追加「以下序号不连续，请检查：」并逐个红色输出 posNo。（`src/views/onlineTraining/exam/examTopic.vue#L157-L163`）
- **边界/异常**：单条删除确认框被取消 → del() 只写了 $confirm(...).then(...) 没有 .catch，取消时不会发起 /admin/questionnaire/deleteQuestion、也不会刷新列表（控制台可能出现未处理的 Promise rejection 提示，页面无提示）。（`src/views/onlineTraining/exam/examTopic.vue#L714-L730`）
- **边界/异常**：列表行 key 取 row.question_id，而行内操作取 row.id → getRowKeys(row) 返回 row.question_id 作为 el-table 的 row-key（选择列声明了 reserve-selection，设计意图是保留勾选），但 xhy-table 的 data watcher 在列表数据变化时执行 clearSelection，搜索/翻页刷新后勾选实际会被清空；而 del / batchDelete / markProblem 等行内操作取的是 row.id，与 row-key 的 question_id 并非同一字段，若后端未返回 question_id，row-key 为 undefined。（`src/views/onlineTraining/exam/examTopic.vue#L984-L986`, `src/views/onlineTraining/exam/examTopic.vue#L28`, `src/views/onlineTraining/exam/examTopic.vue#L1032`, `src/components/xhyTable/xhyTable.vue#L58-L61`）
- **边界/异常**：未勾选任何题目就点「批量删除」（批量区未渲染时的兜底分支） → batchDelete 首行 if (!this.selectedRows.length) 提示「请选择要删除的题目」并 return；正常交互下未勾选时 xhy-table 的 showBatch 为假，批量区与其按钮都不渲染，因此该提示仅在方法被直接调用时出现。（`src/views/onlineTraining/exam/examTopic.vue#L1022-L1026`, `src/components/xhyTable/xhyTable.vue#L42-L44`）
- **边界/异常**：已上报有误的题目被确认取消标记 → handleProblemMark 固定提交 isProblem: false（只取消标记，没有保留标记的入口）；成功且 errno === 0 时刷新列表使橙色图标消失；取消确认（err === 'cancel'）静默，其它异常提示「操作失败」。（`src/views/onlineTraining/exam/examTopic.vue#L997-L1020`）
- **边界/异常**：批量保存成功后 → batchAddQuest 成功后只 $message.success(res) 提示，没有调用 getList，列表不会自动刷新，需要重新搜索/翻页或重进页面才能看到新增题目；同时弹窗不会自动关闭。（`src/views/onlineTraining/exam/examTopic.vue#L581-L590`）
- **边界/异常**：方法 handleCurrentChange()（空方法体） → 本页分页器实际绑定的是 @current-change="getList" 与 @size-change="_search"，handleCurrentChange 方法体为空且模板无绑定，属无入口的遗留方法，调用也无任何效果。（`src/views/onlineTraining/exam/examTopic.vue#L980-L982`, `src/views/onlineTraining/exam/examTopic.vue#L57-L58`）
- **边界/异常**：保存题目时富文本转存 COS 失败（fullTask.setCosUrl 的 await 被 reject） → confirm() 在 await 处中断：questionDetailAdd / questionDetailUpdate 不会发起，then 与 catch 都不执行，this.loading 停留在 true 且无兜底，弹窗保持打开、页面本身不提示成功或失败（仅可能看到全局 axios 拦截器的网络错误提示），并产生未捕获 Promise rejection。（`src/views/onlineTraining/exam/examTopic.vue#L944-L958`, `src/utils/fullInput.js#L88-L104`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：四处共享组件的内部逻辑未在本页切片内展开：xhy-table（勾选/批量区/clearSelection 与表格高度计算）、wEditor 富文本编辑器、question-preview（内部调用 questionPreview 接口）、member-import（12 个导入模板/解析接口，importType="question" 分支）。（`src/views/onlineTraining/exam/examTopic.vue#L20-L21`, `src/views/onlineTraining/exam/examTopic.vue#L233`, `src/views/onlineTraining/exam/examTopic.vue#L386-L388`）
- **[runtime_dependent]**（`refId=None`）：confirm() 保存前调用 fullTask.getHtmlStr / fullTask.setCosUrl（src/utils/fullInput.js）在富文本 HTML 与 COS 链接之间做双向转换，其内部实现与图片转存规则未包含本页切片，运行时行为取决于该工具模块。（`src/views/onlineTraining/exam/examTopic.vue#L753-L758`, `src/views/onlineTraining/exam/examTopic.vue#L947-L948`）
