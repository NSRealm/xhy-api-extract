# `/training/paperList` — 在线培训 > 试卷管理

- **`pageId`**：`training__paperList` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/paper/paperList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3114-L3122`

## 一、页面概览

「试卷管理」页（/training/paperList，菜单「在线培训 -> 试卷管理」）维护在线培训考试的试卷清单：顶部显示「试卷数量」并提供「添加试卷」，表格按组卷方式、试卷名称、满分、及格分、更新时间列出试卷，行内提供「编辑」「试卷内容」「删除」。路由静态声明了 meta.hidden: true 但未配置 meta.adminPerm，左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 动态重算，URL 可达性只受登录态约束。首屏 created 依次发起题库下拉（/admin/questionnaire/questionnaireList，type=1）与试卷分页（/admin/examPaper/list）；组卷设置分派给共享组件 comp__views__onlineTraining__exam__examScoreSetting（新建 + 随机抽取）与折叠子组件 manual-select（手动选题或编辑任意试卷时，逐题库请求 /admin/questionnaire/questionsList）。「试卷内容」经 goContent 跳转 training__paperContent。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「在线培训 -> 试卷管理」进入 /training/paperList；也可由「在线培训 -> 考试题库」页顶部「试卷管理」按钮经 goPaperList 跳转（src/views/onlineTraining/questionBank.vue#L252-L254），或由已登录用户直接输入地址访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/paperList`） · 静态隐藏：`True`
- 静态路由表在 src/router/index.js#L3114-L3122 为该路由声明了 meta: { title: '试卷管理', hidden: true }，但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行 getAddRoute 重算：因 child.meta.adminPerm 为空，走 `child.meta.hidden = !checkPathExistence(role, route[i].path, path)` 分支，直接用后端返回的 res.path 是否包含「在线培训/试卷管理」这一级路径来决定 hidden，静态声明的 hidden: true 会被该表达式覆盖——后端下发该路径时左侧菜单显示，未下发时隐藏
- 上述重算只决定左侧导航是否出现该条目，不参与路由注册，也不影响地址栏直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为 true 且不在白名单内：permission.js 第 158 行 `whiteList.includes(to.path)` 对 /training/paperList 不成立，第 160 行进一步要求 getShId()、getAdminId()、getAuthorization() 三项凭证齐备，缺任一项即 next({path: '/login'}) 重定向到登录页
- 登录成功后 loadChamberRoutes 把 asyncRouterMap 动态路由全量 addRoutes 注册；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 meta.adminPerm，故不做 adminPerm 级别拦截，也不按 res.path 拦截 URL 直达
- physicalRoutePruningGates 为空，无 proRouter 物理裁剪，登录用户可直接通过 URL 打开 /training/paperList

### 2.3 页内控件门控（`uiElementGuards`）
- 「添加试卷」按钮无任何可见性或禁用守卫，始终可点（src/views/onlineTraining/paper/paperList.vue#L6）
- 组卷方式单选组 `:disabled="!!form.id"`：编辑已有试卷（form.id 非空）时「随机抽取 / 手动选题」不可切换（#L47-L50）
- 「点击设置抽题 / 点击手动选题」按钮 `:disabled="!questionnaireIds.length"`：未选择关联题库时禁用（#L73-L75）
- 设置项的 label 与按钮文案由 isRandomCreate 决定（`{{ isRandomCreate ? '点击设置抽题' : '点击手动选题' }}`），isRandomCreate 计算式为 `!this.form.id && this.form.composeType === 1`（#L72-L77、#L121-L123）
- manual-select 弹窗的题目勾选组与题型分值输入 `:disabled="readonly"`，本页 Open 时恒传 readonly: false，故始终可编辑（src/views/onlineTraining/paper/manualSelect.vue#L15、#L36-L40）
- manual-select 的「题型分值」区块 `v-if="selectedTypeList.length"`：只有已选题目非空时才渲染按题型统一设分区（src/views/onlineTraining/paper/manualSelect.vue#L31-L44）
- manual-select 的「保存」按钮 `v-if="!readonly"`：本页恒传 readonly: false，按钮恒显示（src/views/onlineTraining/paper/manualSelect.vue#L58）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：7 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 7 处前端调用点全部命中后端契约（共 7 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子第一句调用 getBank()：经 src/api/question.js#questionList 发起 GET /admin/questionnaire/questionnaireList，参数 {page: 1, limit: 1000000, shId: this.$getShId(), type: 1}，用于一次性拉全量题库填充「关联题库」多选下拉的 bankList（无分页、limit 取 1000000）；errno !== 0 时 $message.warning(res.errmsg) 并 return，否则取 res.data?.list 赋给 bankList。（覆盖 `callId`: training__paperList__c002__questionList）；结果：bankList 就绪，「关联题库」下拉可选项由该结果渲染；题库列表为空时下拉无选项，后续设置按钮保持 `:disabled="!questionnaireIds.length"` 禁用态。 （证据：`src/views/onlineTraining/paper/paperList.vue#L136-L139`, `src/views/onlineTraining/paper/paperList.vue#L163-L168`, `src/views/onlineTraining/paper/paperList.vue#L66-L69`）
2. **[created]** 条件：无条件 → created 钩子紧接着调用 getList()：先置 tableLoading = true，经 src/api/paper.js#paperList 发起 GET /admin/examPaper/list，参数 {page: this.page(初始 1), limit: this.size(初始 10), shId: this.$getShId()}；返回后 list 取 data.list、total 取 data.count，并为每行写入序号 index = `(this.page - 1) * this.size + i + 1`。getBank 与 getList 在 created 中按源码顺序同步调用、均未 await，两个请求异步并发完成，谁先返回不影响编号顺序。（覆盖 `callId`: training__paperList__c003__paperList）；结果：表格渲染试卷分页列表，顶部显示「试卷数量：{{ total || 0 }}」；errno !== 0 时 $message.warning(res.errmsg) 且不覆盖 list/total，请求异常走 catch 仅关闭 tableLoading。 （证据：`src/views/onlineTraining/paper/paperList.vue#L136-L139`, `src/views/onlineTraining/paper/paperList.vue#L175-L189`, `src/views/onlineTraining/paper/paperList.vue#L3-L4`）

## 四、用户核心交互流

### 打开「添加试卷」弹窗（`flow_add_paper`）
- **触发入口**：`添加试卷` / `@click="openAdd"`（`src/views/onlineTraining/paper/paperList.vue#L6`）
  1. 条件：无条件 → openAdd() 先用 defaultForm() 重置 form（id 为空串、composeType 1、title/fullCredit/passCredit 空、settings 为空数组、bankMode 0、questionIds/typeScoreList/questions 均为空数组），再把 questionnaireIds 置 []，最后置 dialogVisible = true 打开弹窗。 → 结果：弹窗标题为「添加试卷」，组卷方式默认选中「随机抽取」（composeType 1）且可切换；「点击设置抽题」按钮因 questionnaireIds 为空处于 `:disabled="!questionnaireIds.length"` 禁用态，configuredTip 显示「未配置」。 （`src/views/onlineTraining/paper/paperList.vue#L191-L195`, `src/views/onlineTraining/paper/paperList.vue#L43-L44`, `src/views/onlineTraining/paper/paperList.vue#L142-L157`, `src/views/onlineTraining/paper/paperList.vue#L126-L133`）

### 打开「编辑试卷」并回填详情（`flow_edit_paper`）
- **触发入口**：`编辑` / `@click.stop="openEdit(scope.row)"`（`src/views/onlineTraining/paper/paperList.vue#L28`）
  1. 条件：无条件 → openEdit(row) 以 await 串行等待 paperDetail({id: row.id, shId: this.$getShId()})（GET /admin/examPaper/detail）；errno !== 0 时 $message.warning(res.errmsg) 并 return，不打开弹窗。（`callId`: training__paperList__c004__paperDetail） → 结果：取得试卷详情 data（questionnaireId/bankMode/settings/questionList/typeScoreList 等），作为下一步回填数据。 （`src/views/onlineTraining/paper/paperList.vue#L197-L200`）
  2. 条件：仅在 paperDetail 返回 errno === 0 时 → 用详情回填：questionnaireIds 由 `String(detail.questionnaireId).split(',').filter(Boolean).map(Number)` 还原（questionnaireId 为空则 []）；form 在 defaultForm() 之上写入 id、composeType（`Number(detail.composeType) || 1`）、title、fullCredit、passCredit、bankMode（`Number(detail.bankMode) || 0`）、settings、questionIds（questionList 逐项 `Number(q.questionId)`）、typeScoreList、questions；最后 dialogVisible = true。 → 结果：弹窗标题变为「编辑试卷」，组卷方式单选组因 form.id 非空被 `:disabled="!!form.id"` 锁定，抽题/选题设置按钮按已还原的关联题库解除禁用。 （`src/views/onlineTraining/paper/paperList.vue#L200-L218`, `src/views/onlineTraining/paper/paperList.vue#L43`, `src/views/onlineTraining/paper/paperList.vue#L47`, `src/views/onlineTraining/paper/paperList.vue#L73`）

### 切换组卷方式（随机抽取 / 手动选题）（`flow_switch_compose_type`）
- **触发入口**：`随机抽取 · 手动选题` / `@change="onComposeTypeChange"`（`src/views/onlineTraining/paper/paperList.vue#L47-L50`）
- **前置条件**：仅在新建试卷（form.id 为空）时可切换：编辑态由 `:disabled="!!form.id"` 锁死单选组
  1. 条件：无条件 → onComposeTypeChange() 清空另一组卷方式已配置的数据：form.settings = []、form.bankMode = 0、form.questionIds = []、form.typeScoreList = []、form.questions = []。 → 结果：isRandomCreate 重算（`!this.form.id && this.form.composeType === 1`），设置项 label 与按钮文案在「抽题设置/点击设置抽题」与「选题设置/点击手动选题」之间切换，configuredTip 回落为「未配置」或「未选题」。 （`src/views/onlineTraining/paper/paperList.vue#L220-L227`, `src/views/onlineTraining/paper/paperList.vue#L121-L133`, `src/views/onlineTraining/paper/paperList.vue#L72-L77`）

### 变更关联题库并清空已配置组卷数据（`flow_change_banks`）
- **触发入口**：`关联题库多选（占位文案「请选择」）` / `@change="onQuestionnaireIdsChange"`（`src/views/onlineTraining/paper/paperList.vue#L66-L69`）
  1. 条件：无条件 → onQuestionnaireIdsChange() 清空 form.settings、form.questionIds、form.typeScoreList、form.questions，使已做的抽题规则或手动选题失效。 → 结果：configuredTip 回到「未配置」或「未选题」，用户需重新点「点击设置抽题 / 点击手动选题」配置。 （`src/views/onlineTraining/paper/paperList.vue#L229-L235`, `src/views/onlineTraining/paper/paperList.vue#L126-L133`）

### 打开组卷设置（随机抽题设置 / 手动选题）（`flow_open_compose_setting`）
- **触发入口**：`{{ isRandomCreate ? '点击设置抽题' : '点击手动选题' }}` / `@click="openSetting"`（`src/views/onlineTraining/paper/paperList.vue#L72-L77`）
- **前置条件**：「关联题库」已选择，按钮 `:disabled="!questionnaireIds.length"` 才解除禁用；打开前须通过 checkCreditBeforeSetting 的满分/及格分校验
  1. 条件：无条件（校验不通过即中止） → openSetting() 先调 checkCreditBeforeSetting()：`!/^[1-9]\d*$/.test(this.form.fullCredit)` 提示「请先输入正确的满分！」、`!/^[1-9]\d*$/.test(this.form.passCredit)` 提示「请先输入正确的及格分！」、`Number(this.form.passCredit) > Number(this.form.fullCredit)` 提示「及格分不能大于满分！」，任一命中即 return false，openSetting 直接返回、不打开任何设置弹窗。 → 结果：非法分值状态下无法进入组卷设置，避免按错误满分校验总分。 （`src/views/onlineTraining/paper/paperList.vue#L237-L238`, `src/views/onlineTraining/paper/paperList.vue#L262-L277`）
  2. 条件：仅在 this.isRandomCreate 为 true（新建且 composeType === 1）时 → 调用共享组件 comp__views__onlineTraining__exam__examScoreSetting（模板标签 exam-score-setting，ref=examScoreSetting）的 this.$refs.examScoreSetting.Open({id: '', questionnaireIds, bankList, examinationType: 1, bankMode: this.form.bankMode || 0, creditProps: {fullCredit, passCredit}, examScoreSetting: this.form.settings, readonly: false})；组件内 Open 依次赋值并调 loadSettings()，因未传 souruceType（默认 ''，非 'dailyQuestion'）走 loadFromBankApi，以 examinationType 1 调用 src/api/training.js#getExaminationSettingByBank（GET /admin/examination/getExaminationSettingByBank）拉取按题库分组的可抽题量与分值；本页实际只会发起这一条，dailyGetExaminationSetting 仅在 souruceType === 'dailyQuestion' 时调用、本页不触发。 → 结果：弹出抽题设置弹窗（组件内 el-dialog 标题为「题目数量」），展示各题型可用题量与分值；弹窗内保存经 @examSave 回到 examScoreSettingSave，把 {list, bankMode} 写回 form.settings / form.bankMode。 （`src/views/onlineTraining/paper/paperList.vue#L86`, `src/views/onlineTraining/paper/paperList.vue#L239-L249`, `src/views/onlineTraining/paper/paperList.vue#L279-L282`, `src/views/onlineTraining/exam/examScoreSetting.vue#L293-L303`, `src/views/onlineTraining/exam/examScoreSetting.vue#L319-L361`）
  3. 条件：仅在 this.isRandomCreate 为 false（手动选题，或编辑任意试卷）时 → 调用折叠子组件 manual-select（src/views/onlineTraining/paper/manualSelect.vue）的 this.$refs.manualSelect.Open({questionnaireIds, bankList, creditProps, selectedIds: this.form.questionIds, typeScoreList: this.form.typeScoreList, readonly: false})：Open 先回填 readonly/creditProps/selectedIds/typeScoreMap 并置 visible = true，再调 loadBankQuestions(questionnaireIds, bankList)，后者对每个题库 id 并发调用 questionDetailList({shId: this.$getShId(), questionnaireId: qId, page: 1, size: 1000000})（GET /admin/questionnaire/questionsList），把每题挂上来源 questionnaireId 后合成 bankTabs。（`callId`: training__paperList__c001__questionDetailList） → 结果：弹出「手动选题」弹窗，按题库分 Tab（标签显示「已选 N」）渲染题目勾选列表，底部汇总「已选 X 题 / 已选总分」，打开时若 questionnaireIds 为空则 bankTabs = [] 并直接返回、不发请求。 （`src/views/onlineTraining/paper/paperList.vue#L87`, `src/views/onlineTraining/paper/paperList.vue#L250-L259`, `src/views/onlineTraining/paper/manualSelect.vue#L144-L154`, `src/views/onlineTraining/paper/manualSelect.vue#L162-L189`）

### 手动选题弹窗保存并回写已选题目与题型分值（`flow_manual_select_save`）
- **触发入口**：`保存（手动选题弹窗）` / `@click="save"`（`src/views/onlineTraining/paper/manualSelect.vue#L58`）
- **前置条件**：manual-select 已通过 Open 打开且 readonly 为 false（本页恒传 false）；至少勾选一道题、每种已选题型都填入大于 0 的分值、已选总分等于试卷满分
  1. 条件：无条件 → save() 依次校验：`this.readonly` 为真则直接 visible = false；`!this.selectedIds.length` 提示「请至少选择一道题目！」；遍历 selectedTypeList，若 `score === undefined || score === '' || Number(score) <= 0` 提示「请为「X」设置正确的分值！」；`Number(this.creditProps.fullCredit) !== Number(this.totalScore)` 提示「已选总分（X）需与试卷满分（Y）一致！」。 → 结果：任一校验不通过即中止，弹窗保持打开，不向父组件 emit 数据。 （`src/views/onlineTraining/paper/manualSelect.vue#L208-L220`）
  2. 条件：仅在上述校验全部通过时 → 按 selectedTypeList 拼装 typeScoreList（{questionType, score}），再以 selectedIds 逐个映射出 questions（questionId / questionType / questionnaireId / score），$emit('manualSave', {questionIds, typeScoreList, questions})，随后 visible = false 关闭弹窗。 → 结果：父组件 paperList 的 @manualSave 触发 manualSelectSave，把 questionIds / typeScoreList / questions 写回 form，configuredTip 变为「已选 N 题」。 （`src/views/onlineTraining/paper/manualSelect.vue#L222-L243`, `src/views/onlineTraining/paper/paperList.vue#L87`, `src/views/onlineTraining/paper/paperList.vue#L284-L288`）

### 保存试卷（新增 / 编辑）（`flow_save_paper`）
- **触发入口**：`保存` / `@click="save"（v-prevent-re-click 防重复点击）`（`src/views/onlineTraining/paper/paperList.vue#L81`）
- **前置条件**：「添加试卷」或「编辑」弹窗已打开；试卷名称非空；满分、及格分匹配 /^[1-9]\d*$/；及格分不大于满分；已选择关联题库；isRandomCreate 时须已配置抽题规则（form.settings 非空）；否则须已手动选题（form.questionIds 非空）
  1. 条件：无条件 → save() 依次校验：`!this.form.title` 提示「请输入试卷名称！」；`!/^[1-9]\d*$/.test(this.form.fullCredit)` 提示「请输入正确的满分！」；及格分同理；`Number(this.form.passCredit) > Number(this.form.fullCredit)` 提示「及格分不能大于满分！」；`!this.questionnaireIds.length` 提示「请选择关联题库！」。通过后组装 params：shId、id（`this.form.id || undefined`）、composeType、title、fullCredit/passCredit 转 Number、questionnaireId（questionnaireIds.join(',')）。 → 结果：任一校验失败即 return，不发起提交请求。 （`src/views/onlineTraining/paper/paperList.vue#L290-L305`）
  2. 条件：仅在 this.isRandomCreate 为 true 时 → 随机抽取（新建）分支：`!this.form.settings || !this.form.settings.length` 提示「请先设置抽题规则！」并 return；否则 params.bankMode = `Number(this.form.bankMode) === 1 ? 1 : 0`、params.settings = this.form.settings，一次性把抽题规则交给后端抽题并固定题目。 → 结果：提交参数携带 settings / bankMode，由后端按规则抽题。 （`src/views/onlineTraining/paper/paperList.vue#L307-L311`）
  3. 条件：仅在 this.isRandomCreate 为 false 时 → 手动选题 / 编辑分支：`!this.form.questionIds || !this.form.questionIds.length` 提示「请先手动选题！」并 return；否则 params.questionIds = this.form.questionIds、params.typeScoreList = this.form.typeScoreList。 → 结果：提交参数携带逐题 questionIds 与按题型汇总的 typeScoreList。 （`src/views/onlineTraining/paper/paperList.vue#L312-L317`）
  4. 条件：无条件（按 form.id 二选一） → 以 `const api = this.form.id ? paperUpdate : paperCreate` 动态选择接口：编辑走 src/api/paper.js#paperUpdate（http.json → POST /admin/examPaper/update），新增走 src/api/paper.js#paperCreate（http.json → POST /admin/examPaper/create）；回调以 `res.errno === 0` 决定 success/warning 提示文案，成功时关闭弹窗并重新 getList() 刷新列表。（`callId`: training__paperList__c005__paperCreate, training__paperList__c006__paperUpdate） → 结果：保存成功后 dialogVisible = false 且列表分页重新加载（再次触发 GET /admin/examPaper/list）。 （`src/views/onlineTraining/paper/paperList.vue#L319-L327`）

### 删除试卷（二次确认后提交删除）（`flow_delete_paper`）
- **触发入口**：`删除` / `@click.stop="sDelete(scope.row)"`（`src/views/onlineTraining/paper/paperList.vue#L30`）
- **前置条件**：先经 `this.$confirm('您确定要删除此试卷吗？请谨慎操作！', '提示', {type: 'warning'})` 二次确认；点取消走 catch 空处理，不发请求
  1. 条件：仅在确认框点击确定（$confirm resolve）时 → paperDelete(row.id, {shId: this.$getShId()})（POST /admin/examPaper/{id}/delete，模板路径）；成功时先 `this.page = this.delUpdatePage({oldPage: this.page, data: this.list})` 调整页码（规则 `data.length <= sum && oldPage > 1 ? oldPage - 1 : oldPage`，sum 默认 1），再 getList() 重新拉列表。（`callId`: training__paperList__c007__paperDelete） → 结果：按 errno 提示 res.errmsg；删除成功且当前页仅剩被删行时页码自动回退一页，列表随之刷新。 （`src/views/onlineTraining/paper/paperList.vue#L329-L339`, `src/common/mixins/commonMixins.js#L67-L73`）

### 查看试卷内容（跳转试卷内容页）（`flow_view_content`）
- **触发入口**：`试卷内容` / `@click.stop="goContent(scope.row)"`（`src/views/onlineTraining/paper/paperList.vue#L29`）
  1. 条件：无条件 → goContent(row) 执行 `this.$router.push({path: '/training/paperContent', query: {id: row.id, title: row.title}})`，把试卷 id 与名称作为 query 带到目标页。 → 结果：离开本页进入「试卷内容」页 /training/paperContent 查看该试卷的题目明细。 （`src/views/onlineTraining/paper/paperList.vue#L341-L346`）

### 翻页 / 切换每页条数刷新试卷列表（`flow_pagination`）
- **触发入口**：`分页组件（@current-change / @size-change）` / `@current-change="getList"、@size-change="search"`（`src/views/onlineTraining/paper/paperList.vue#L36-L40`）
  1. 条件：无条件 → 页码变化直接触发 getList()；每页条数变化触发 search()，search 先 `this.page = 1` 再调 getList()。两条路径都以新的 page / limit(=size) / shId 重新请求 GET /admin/examPaper/list。（`callId`: training__paperList__c003__paperList） → 结果：列表按新页码或新每页条数重新渲染，total 与行内序号同步重算。 （`src/views/onlineTraining/paper/paperList.vue#L36-L40`, `src/views/onlineTraining/paper/paperList.vue#L170-L177`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__paperList__c001__questionDetailList` | loadBankQuestions | `GET /admin/questionnaire/questionsList` | `a9f75f18e49432ce5b148ce6b74fe78678601d9ec24a071d8e516e6b42e4ebf0` | if (!ids.length) { this.bankTabs = [] return } | `src/views/onlineTraining/paper/manualSelect.vue#L170-L175` |
| `training__paperList__c002__questionList` | getBank | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/onlineTraining/paper/paperList.vue#L164` |
| `training__paperList__c003__paperList` | 初始化/加载 | `GET /admin/examPaper/list` | `69f766fefd5cb13fb95d50a0e52f0e48dc01388bc3fa9cc045898c67d8b569a0` | - | `src/views/onlineTraining/paper/paperList.vue#L177` |
| `training__paperList__c004__paperDetail` | 编辑 | `GET /admin/examPaper/detail` | `6b7080a67f25463f751afd72676f68974e283a58371736cfdccfd4b64c17194c` | - | `src/views/onlineTraining/paper/paperList.vue#L198` |
| `training__paperList__c005__paperCreate` | 保存 | `POST /admin/examPaper/create` | `44c2ca7354d766d59790530e398e697a004ea5f1a92903c2ec1faa2dd3797692` | else of if (this.form.id) ; if (!this.questionnaireIds.length) return this.$message.warning('请选择关联题库！') | `src/views/onlineTraining/paper/paperList.vue#L320` |
| `training__paperList__c006__paperUpdate` | 保存 | `POST /admin/examPaper/update` | `a20ac93a85d157cf4976b6b25058e5f03419579dc77aae945b0cdf0676f2e230` | if (this.form.id) ; if (!this.questionnaireIds.length) return this.$message.warning('请选择关联题库！') | `src/views/onlineTraining/paper/paperList.vue#L320` |
| `training__paperList__c007__paperDelete` | 删除 | `POST /admin/examPaper/{*}/delete` | `a4b01d268b274f1bcbddcc6c62790e2e23105a8f901eecb9b6e2c7ff6524059d` | - | `src/views/onlineTraining/paper/paperList.vue#L331` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__paperList__c001__questionDetailList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/paper/manualSelect.vue#L179` |
| `training__paperList__c002__questionList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L166` |
| `training__paperList__c003__paperList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L181` |
| `training__paperList__c003__paperList` | `data.count` | `count` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L185` |
| `training__paperList__c004__paperDetail` | `data.questionnaireId` | `questionnaireId` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L201` |
| `training__paperList__c004__paperDetail` | `data.questionnaireId` | `questionnaireId` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L202` |
| `training__paperList__c004__paperDetail` | `data.id` | `id` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L206` |
| `training__paperList__c004__paperDetail` | `data.composeType` | `composeType` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L207` |
| `training__paperList__c004__paperDetail` | `data.title` | `title` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L208` |
| `training__paperList__c004__paperDetail` | `data.fullCredit` | `fullCredit` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L209` |
| `training__paperList__c004__paperDetail` | `data.passCredit` | `passCredit` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L210` |
| `training__paperList__c004__paperDetail` | `data.bankMode` | `bankMode` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L211` |
| `training__paperList__c004__paperDetail` | `data.settings` | `settings` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L212` |
| `training__paperList__c004__paperDetail` | `data.questionList` | `questionList` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L213` |
| `training__paperList__c004__paperDetail` | `data.typeScoreList` | `typeScoreList` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L214` |
| `training__paperList__c004__paperDetail` | `data.questionList` | `questionList` | 是 | - | `src/views/onlineTraining/paper/paperList.vue#L215` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__onlineTraining__exam__examScoreSetting`（`src/views/onlineTraining/exam/examScoreSetting.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `training__paperContent`（参数：id, title，`src/views/onlineTraining/paper/paperList.vue#L342-L345`）

## 七、副作用与异常边界

- **[route_navigation]** `training__paperContent`：行内「试卷内容」经 goContent 执行 $router.push({path: '/training/paperContent', query: {id, title}}) 跨页跳转到试卷内容页。（`src/views/onlineTraining/paper/paperList.vue#L341-L346`）
- **[shared_component_open]** `comp__views__onlineTraining__exam__examScoreSetting`：新建 + 随机抽取时通过 this.$refs.examScoreSetting.Open(...) 唤起考试题型分值设置组件（tagName exam-score-setting，impactCertainty=conditional，内部 2 个接口调用），承载抽题数量与分值配置，保存经 @examSave 回调写回 form。（`src/views/onlineTraining/paper/paperList.vue#L86`, `src/views/onlineTraining/paper/paperList.vue#L239-L249`）
- **[shared_component_open]** `src/views/onlineTraining/paper/manualSelect.vue`：非 isRandomCreate（手动选题或编辑）时通过 this.$refs.manualSelect.Open(...) 唤起手动选题弹窗，内部对每个关联题库并发请求 /admin/questionnaire/questionsList 拉题，保存经 @manualSave 回调写回 form。（`src/views/onlineTraining/paper/paperList.vue#L87`, `src/views/onlineTraining/paper/paperList.vue#L250-L259`, `src/views/onlineTraining/paper/manualSelect.vue#L162-L189`）
- **[api_mutation]** `/admin/examPaper/create、/admin/examPaper/update`：保存试卷时按 `this.form.id` 动态选择 paperCreate（http.json POST /admin/examPaper/create）或 paperUpdate（http.json POST /admin/examPaper/update）提交组卷参数，成功后关闭弹窗并刷新列表。（`src/views/onlineTraining/paper/paperList.vue#L319-L327`）

- **边界/异常**：questionnaireIds 为空时仍触发 loadBankQuestions（例如编辑一份历史未关联题库的试卷） → 命中 `if (!ids.length) { this.bankTabs = []; return }`，不发起任何 /admin/questionnaire/questionsList 请求；弹窗走 `v-else` 分支显示「请先在试卷表单中选择关联题库」。正常情况下该场景被 `:disabled="!questionnaireIds.length"` 的按钮禁用态拦住。（`src/views/onlineTraining/paper/manualSelect.vue#L162-L168`, `src/views/onlineTraining/paper/manualSelect.vue#L27`, `src/views/onlineTraining/paper/paperList.vue#L73-L75`）
- **边界/异常**：点「点击设置抽题 / 点击手动选题」时满分或及格分为空、非正整数，或及格分大于满分 → checkCreditBeforeSetting 返回 false，openSetting 立即 return，不打开 exam-score-setting 或 manual-select 弹窗，仅提示「请先输入正确的满分！」/「请先输入正确的及格分！」/「及格分不能大于满分！」。（`src/views/onlineTraining/paper/paperList.vue#L237-L238`, `src/views/onlineTraining/paper/paperList.vue#L262-L277`）
- **边界/异常**：save 时 isRandomCreate 为 true 但尚未配置抽题规则（form.settings 为空） → 提示「请先设置抽题规则！」并中止提交，不调用 paperCreate/paperUpdate。（`src/views/onlineTraining/paper/paperList.vue#L307-L311`）
- **边界/异常**：手动选题保存时已选总分与试卷满分不一致，或某已选题型未填分值 → manualSelect.save 在 emit 之前提示「已选总分（X）需与试卷满分（Y）一致！」或「请为「X」设置正确的分值！」并中止，父组件 form 不被修改。（`src/views/onlineTraining/paper/manualSelect.vue#L212-L220`）
- **边界/异常**：getBank / getList / paperDetail 返回 errno !== 0 → 统一 $message.warning(res.errmsg)：getBank 保留原 bankList；getList 不覆盖 list/total（仅关闭 tableLoading）；openEdit 直接 return 不打开弹窗。（`src/views/onlineTraining/paper/paperList.vue#L164-L167`, `src/views/onlineTraining/paper/paperList.vue#L177-L189`, `src/views/onlineTraining/paper/paperList.vue#L197-L200`）
- **边界/异常**：在「编辑试卷」弹窗内试图改组卷方式 → 单选组被 `:disabled="!!form.id"` 锁定，无法在编辑态切换随机抽取/手动选题，只能改名称与分值并通过「点击手动选题」调整题目；manualSelect 的只读关闭分支（`if (this.readonly) return this.visible = false`）因本页恒传 readonly: false 不会被触发。（`src/views/onlineTraining/paper/paperList.vue#L47-L50`, `src/views/onlineTraining/paper/paperList.vue#L248`, `src/views/onlineTraining/paper/paperList.vue#L257`, `src/views/onlineTraining/paper/manualSelect.vue#L209`）
- **边界/异常**：首次加载试卷列表接口异常（errno !== 0 或请求被 catch）时表格空态 → list 保持初始空数组，el-table 显示「暂无数据」，顶部「试卷数量：{{ total || 0 }}」显示 0；表格 v-loading 绑定 tableLoading，getList 的 catch 分支会把 tableLoading 置回 false；若是后续翻页/刷新失败，list/total 保留上一次成功结果而不会被清空。（`src/views/onlineTraining/paper/paperList.vue#L3-L10`, `src/views/onlineTraining/paper/paperList.vue#L186-L188`）
- **边界/异常**：试卷相关请求在网络层失败（axios 响应拦截器 reject，而非 errno !== 0 业务失败） → axios 响应拦截器会先弹出全局错误提示「后台不能连接，请检查网络或联系协会易系统管理员」再 reject；getList 的 .catch 会复位 tableLoading，但 getBank、save 的 .then 链未接 catch，openEdit（async/await）无 try/catch，sDelete 内层 paperDelete.then 也未接 catch（外层 .catch 只捕获 $confirm 取消），这些失败均产生未处理的 Promise rejection，弹窗与列表保持原样。（`src/views/onlineTraining/paper/paperList.vue#L163-L168`, `src/views/onlineTraining/paper/paperList.vue#L197-L200`, `src/views/onlineTraining/paper/paperList.vue#L319-L327`, `src/views/onlineTraining/paper/paperList.vue#L329-L339`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 exam-score-setting（comp__views__onlineTraining__exam__examScoreSetting，impactCertainty=conditional）内部的抽题方式切换、题库分组 Tab、拖拽排序与 examSave 前校验未展开在本页入口切片内；本页只负责按其 Open 契约传参并接收 examSave 回调，因此其内部两个接口（dailyGetExaminationSetting / getExaminationSettingByBank）不登记为本页 apiCalls。（`src/views/onlineTraining/paper/paperList.vue#L86`, `src/views/onlineTraining/paper/paperList.vue#L239-L249`, `src/views/onlineTraining/exam/examScoreSetting.vue#L293-L361`）
- **[runtime_dependent]**（`refId=None`）：手动选题按关联题库数量并发 `Promise.all(ids.map(... questionDetailList ...))`，实际请求次数等于所选题库个数（每个题库一次 /admin/questionnaire/questionsList，page=1、size=1000000 全量拉取），契约按单次调用登记，运行期请求数随题库数量变化。（`src/views/onlineTraining/paper/manualSelect.vue#L170-L188`）
