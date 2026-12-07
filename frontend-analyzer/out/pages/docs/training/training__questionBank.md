# `/training/questionBank` — 在线培训 > 考试题库

- **`pageId`**：`training__questionBank` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/questionBank.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3106-L3113`

## 一、页面概览

「考试题库」页（/training/questionBank，菜单「在线培训 -> 考试题库」）管理在线培训考试的题库：顶部显示「题库数量」与题库名称搜索框，提供「试卷管理」跳转与「添加题库」；表格按题库名称、题库说明、创建时间列出题库，行内提供「编辑」「题目」「删除」。路由未静态隐藏，左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 动态重算，URL 可达性只受登录态约束。首屏 created 仅调用 getList() 请求 GET /admin/questionnaire/questionnaireList（type=1，带 title 搜索）；新增/编辑按 form.id 选择 addQuestionList（POST /questionnaire/addQuestionnaire）或 updateQuestionList（POST /questionnaire/updateQuestionnaire），删除走 POST /questionnaire/{id}/questionnaireDelete。「题目」跳转 training__examTopic，「试卷管理」跳转 training__paperList；模板中的「题目分值」按钮已被注释，题目分值弹窗与 scoreConfig / updateScoreConfig 两条接口当前无入口、不可达。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「在线培训 -> 考试题库」进入 /training/questionBank；页内右上角「试卷管理」按钮可反向跳转到 /training/paperList（goPaperList），登录用户也可直接输入地址访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/questionBank`） · 静态隐藏：`False`
- 静态路由表在 src/router/index.js#L3106-L3113 为该路由只声明了 meta: { title: '考试题库' }，既无 hidden 标记也无 meta.adminPerm，hardcodedHiddenOverrides 为空
- 运行时由 permission.js 第 42–44 行 getAddRoute 重算：因 child.meta.adminPerm 为空，走 `child.meta.hidden = !checkPathExistence(role, route[i].path, path)` 分支，按后端返回的 res.path 是否包含「在线培训/考试题库」这一级路径决定 hidden——后端下发该路径时左侧菜单显示，未下发时隐藏
- 菜单重算只作用于左侧导航显隐，不改变路由注册结果，也不影响地址栏直达

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为 true 且不在白名单内：permission.js 第 158 行 `whiteList.includes(to.path)` 对 /training/questionBank 不成立，第 160 行要求 getShId()、getAdminId()、getAuthorization() 三项凭证齐备，缺任一项即 next({path: '/login'}) 重定向到登录页
- 登录成功后 loadChamberRoutes 把 asyncRouterMap 动态路由全量 addRoutes 注册；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 meta.adminPerm，故不做 adminPerm 级别拦截，也不按 res.path 拦截 URL 直达
- physicalRoutePruningGates 为空，无 proRouter 物理裁剪，登录用户可直接通过 URL 打开 /training/questionBank

### 2.3 页内控件门控（`uiElementGuards`）
- 「试卷管理」与「添加题库」按钮无可见性或禁用守卫，始终可点（src/views/onlineTraining/questionBank.vue#L11-L12）
- 行内「编辑」「题目」「删除」三个按钮同处操作列且均为 @click.stop，无禁用与权限条件（#L38-L41）
- 「题目分值」按钮在第 10 行被注释（`<!-- <el-button type="primary" @click="scoreSet()">题目分值</el-button>-->`），页内没有其它入口把 scoreVis 置为 true，故题目分值弹窗实际不可达
- 题库名称搜索框 `v-model.trim="title"` clearable maxlength=100，`@input="iptSearch"`（debounce 300ms）与 `@keyup.enter.native="search"`（#L6-L7）
- 题目分值弹窗的题型输入项由 `v-for="(item,index) in scoreList"` 渲染，label 取 `questionTypeMap[index][item.questionType]`（#L72-L80）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 6 处前端调用点，其中 4 处命中后端契约（对应 4 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。其余 2 处调用（/admin/questionnaire/scoreConfig（UNMATCHED_FRONTEND_ONLY）、/admin/questionnaire/updateScoreConfig（UNMATCHED_FRONTEND_ONLY））未匹配到后端 v1 契约路由，其服务端鉴权策略暂无法基于后端契约断言。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子调用 getList()：先置 tableLoading = true，经 src/api/question.js#questionList 发起 GET /admin/questionnaire/questionnaireList，参数 {page: this.page(初始 1), limit: this.size(初始 10), shId: this.$getShId(), type: 1, title: this.title(初始空串)}；返回后 list 取 res.data.list，逐行写入序号 index = `(this.page - 1) * this.size + i + 1`，若 this.selectedRow 存在则调用 resetChoose() 清空并恢复行选中，最后 total 取 res.count。（覆盖 `callId`: training__questionBank__c003__questionList）；结果：渲染题库分页表格并显示「题库数量：{{ total || 0 }}」；errno !== 0 时 $message.warning(res.errmsg) 后提前 return，此时 list/total 保持原值且 tableLoading 停留为 true。 （证据：`src/views/onlineTraining/questionBank.vue#L149-L151`, `src/views/onlineTraining/questionBank.vue#L205-L227`, `src/views/onlineTraining/questionBank.vue#L4-L5`）

## 四、用户核心交互流

### 按题库名称搜索题库（`flow_search_bank`）
- **触发入口**：`请输入题库名称搜索（输入框）` / `@input="iptSearch"、@keyup.enter.native="search"`（`src/views/onlineTraining/questionBank.vue#L6-L7`）
  1. 条件：无条件 → 输入内容触发 iptSearch（`debounce(function () { this.search() }, 300)` 包装，300ms 内连续输入只发一次），回车触发 search()；search() 先 `this.page = 1` 再调 getList()，getList 把 this.title 作为 title 参数随 GET /admin/questionnaire/questionnaireList（type: 1）提交。（`callId`: training__questionBank__c003__questionList） → 结果：列表按题库名称过滤并从第 1 页重新加载，total 同步为过滤后的数量。 （`src/views/onlineTraining/questionBank.vue#L196-L213`）

### 翻页 / 切换每页条数刷新题库列表（`flow_pagination`）
- **触发入口**：`分页组件（@current-change / @size-change）` / `@current-change="getList"、@size-change="search"`（`src/views/onlineTraining/questionBank.vue#L47-L51`）
  1. 条件：无条件 → 页码变化直接触发 getList()；每页条数变化触发 search()，search 先 `this.page = 1` 再调 getList()。两条路径都以新的 page / limit(=size) / shId / type=1 / title 重新请求 GET /admin/questionnaire/questionnaireList。（`callId`: training__questionBank__c003__questionList） → 结果：列表按新页码或新每页条数重渲染，行内序号重算；若此前有选中行（selectedRow），getList 返回后调用 resetChoose() 先 clearSelection 再按 id 找回行并 toggleRowSelection 恢复单选高亮。 （`src/views/onlineTraining/questionBank.vue#L47-L51`, `src/views/onlineTraining/questionBank.vue#L196-L227`, `src/views/onlineTraining/questionBank.vue#L256-L273`）

### 新增题库（`flow_add_bank`）
- **触发入口**：`添加题库` / `@click="popupDialog_add()"`（`src/views/onlineTraining/questionBank.vue#L12`）
- **前置条件**：题库名称必填（保存时 `!this.form.title` 会被拦截）
  1. 条件：无条件 → popupDialog_add() 把 form 重置为 {type: 1, title: '', introduction: ''}（不带 id 字段），并置 dialogVisible = true 打开「添加题库」弹窗。 → 结果：弹窗标题为「添加题库」；因 form.id 不存在，后续保存走新增分支 addQuestionList。 （`src/views/onlineTraining/questionBank.vue#L280-L287`, `src/views/onlineTraining/questionBank.vue#L53-L64`）
  2. 条件：仅在 this.form.title 非空且用户点击「保存」时 → save() 先校验 `!this.form.title` 提示「请输入题库名称！」并 return；通过后 `let api = this.form.id ? updateQuestionList : addQuestionList` 选中 src/api/question.js#addQuestionList（POST /questionnaire/addQuestionnaire），params = Object.assign({}, this.form, {shId: this.$getShId(), publishStatus: 1}) 提交。（`callId`: training__questionBank__c005__addQuestionList） → 结果：按 `res.errno === 0` 提示 success/warning(errmsg)；成功时 getList() 重新拉列表并关闭弹窗，新题库出现在结果中。 （`src/views/onlineTraining/questionBank.vue#L299-L316`, `src/views/onlineTraining/questionBank.vue#L67-L68`）

### 编辑题库（`flow_edit_bank`）
- **触发入口**：`编辑` / `@click.stop="popupDialog_modify(scope.row)"`（`src/views/onlineTraining/questionBank.vue#L38`）
- **前置条件**：题库名称必填（保存时 `!this.form.title` 会被拦截）
  1. 条件：无条件 → popupDialog_modify(row) 用当前行回填 form = {type: 1, title: row.title, introduction: row.introduction || '', id: row.id}，并置 dialogVisible = true。 → 结果：弹窗标题变为「编辑题库」，名称与说明预填当前行数据；因 form.id 有值，保存走修改分支 updateQuestionList。 （`src/views/onlineTraining/questionBank.vue#L289-L297`, `src/views/onlineTraining/questionBank.vue#L53-L54`）
  2. 条件：仅在 this.form.title 非空且用户点击「保存」时 → save() 校验名称后 `let api = this.form.id ? updateQuestionList : addQuestionList` 命中 src/api/question.js#updateQuestionList（POST /questionnaire/updateQuestionnaire），提交 Object.assign({}, this.form, {shId, publishStatus: 1})（含 id）。（`callId`: training__questionBank__c006__updateQuestionList） → 结果：按 errno 提示 res.errmsg；成功时 getList() 刷新列表并关闭弹窗。 （`src/views/onlineTraining/questionBank.vue#L299-L316`）

### 删除题库（二次确认后提交删除）（`flow_delete_bank`）
- **触发入口**：`删除` / `@click.stop="sDelete(scope.row, scope.$index)"`（`src/views/onlineTraining/questionBank.vue#L40-L41`）
- **前置条件**：先经 `this.$confirm('您确定要删除吗？请谨慎操作！', '提示', {type: 'warning'})` 二次确认；点取消则 then 不执行，不发请求
  1. 条件：仅在确认框点击确定（$confirm resolve）时 → delQuestionList(row.id, {shId: this.$getShId()})（POST /admin/questionnaire/{id}/questionnaireDelete，模板路径）；成功时先 `this.page = this.delUpdatePage({oldPage: this.page, data: this.list})` 调整页码（规则 `data.length <= sum && oldPage > 1 ? oldPage - 1 : oldPage`，sum 默认 1），再 getList() 重新拉列表。（`callId`: training__questionBank__c004__delQuestionList） → 结果：按 errno 提示 res.errmsg；删除成功且当前页仅剩被删行时页码自动回退一页，列表随之刷新。 （`src/views/onlineTraining/questionBank.vue#L229-L243`, `src/common/mixins/commonMixins.js#L67-L73`）

### 查看题库题目（跳转题目列表页）（`flow_view_topics`）
- **触发入口**：`题目` / `@click.stop="goTopic(scope.row)"`（`src/views/onlineTraining/questionBank.vue#L39`）
  1. 条件：无条件 → goTopic(row) 执行 `this.$router.push({path: '/training/examTopic', query: {id: row.id, questionName: row.title, fullCredit: row.fullCredit}})`，把题库 id、名称与满分额度带到目标页。 → 结果：离开本页进入 /training/examTopic（training__examTopic），由该页加载并维护所选题库下的题目。 （`src/views/onlineTraining/questionBank.vue#L245-L250`）

### 前往试卷管理（`flow_goto_paper_list`）
- **触发入口**：`试卷管理` / `@click="goPaperList"`（`src/views/onlineTraining/questionBank.vue#L11`）
  1. 条件：无条件 → goPaperList() 执行 `this.$router.push({path: '/training/paperList'})`，不带任何 query 参数。 → 结果：跳转到 /training/paperList（training__paperList）试卷管理页。 （`src/views/onlineTraining/questionBank.vue#L252-L254`）

### 题目分值设置（模板入口已注释，当前不可达）（`flow_score_config_dead`）
- **触发入口**：`题目分值` / `@click="scoreSet()"（模板第 10 行整行被注释，页内无其它入口）`（`src/views/onlineTraining/questionBank.vue#L10`）
- **前置条件**：源码第 10 行 `<el-button ... @click="scoreSet()">题目分值</el-button>` 已被注释，scoreVis 无入口被置为 true，本流在现网模板下不可达；仅在模板恢复注释时生效
  1. 条件：仅在 scoreSet() 被调用时（当前模板无入口） → scoreSet() 先置 scoreVis = true，再调 scoreConfig({shId: this.$getShId()})（GET /admin/questionnaire/scoreConfig）；errno !== 0 时 $message.warning 提示后 return；返回空数组时按 questionTypeMap（单选/多选/不定项/判断/填空/问答共 6 类）各推一条 {shId, score: '', questionType}，非空时逐类 `res.find(item => item.questionType * 1 === Object.keys(obj)[0] * 1)` 匹配后推入 scoreList。（`callId`: training__questionBank__c001__scoreConfig） → 结果：打开「题目分值」弹窗（scoreVis = true）并渲染 6 个题型的分数输入框；入口被注释时该弹窗永远不会出现。 （`src/views/onlineTraining/questionBank.vue#L154-L179`, `src/views/onlineTraining/questionBank.vue#L72-L86`）
  2. 条件：仅在题目分值弹窗点「保存」时（scoreVis 恒为 false，故当前不可达） → scoreSave() 逐个校验 scoreList 的 item：`!item.score` 提示「请输入题目分数！」、`!/^[1-9]\d*$/.test(item.score)` 提示「请输入正确的分数！输入不能为空或者为0」、`item.score * 1 > 100` 提示「请输入正确的分数,不能超过100！」；全部通过后 `JSON.stringify(this.scoreList)` 作为整体入参调用 updateScoreConfig(params)（POST /admin/questionnaire/updateScoreConfig），errno === 0 时关闭弹窗。（`callId`: training__questionBank__c002__updateScoreConfig） → 结果：分值保存成功后 scoreVis = false 并提示 res.errmsg；当前模板下该分支无触发路径。 （`src/views/onlineTraining/questionBank.vue#L181-L194`, `src/views/onlineTraining/questionBank.vue#L82-L85`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__questionBank__c001__scoreConfig` | scoreSet | `GET /admin/questionnaire/scoreConfig` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/onlineTraining/questionBank.vue#L156` |
| `training__questionBank__c002__updateScoreConfig` | 保存 | `POST /admin/questionnaire/updateScoreConfig` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/onlineTraining/questionBank.vue#L190` |
| `training__questionBank__c003__questionList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/onlineTraining/questionBank.vue#L207-L213` |
| `training__questionBank__c004__delQuestionList` | 删除 | `POST /admin/questionnaire/{*}/questionnaireDelete` | `9591a7db11efc52936a000db99571ff31d322898b4e7e32993bf28e21656c422` | - | `src/views/onlineTraining/questionBank.vue#L233-L235` |
| `training__questionBank__c005__addQuestionList` | 保存 | `POST /admin/questionnaire/addQuestionnaire` | `4965a461bec9c9baeaa1e4892833dc9a98de565240f67f6289ed2880c5893cf1` | else of if (this.form.id) ; if (!this.form.title) return this.$message.warning('请输入题库名称！') | `src/views/onlineTraining/questionBank.vue#L309` |
| `training__questionBank__c006__updateQuestionList` | 保存 | `POST /admin/questionnaire/updateQuestionnaire` | `38db0c5905cf85bd268f99a1be7c66eb6dbbf44ecc323febe9ef04d24ea91c7d` | if (this.form.id) ; if (!this.form.title) return this.$message.warning('请输入题库名称！') | `src/views/onlineTraining/questionBank.vue#L309` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__questionBank__c003__questionList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/questionBank.vue#L217` |
| `training__questionBank__c003__questionList` | `data.count` | `count` | 是 | - | `src/views/onlineTraining/questionBank.vue#L225` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `training__examTopic`（参数：id, questionName, fullCredit，`src/views/onlineTraining/questionBank.vue#L246-L249`）
  - `push` → `training__paperList`（参数：无，`src/views/onlineTraining/questionBank.vue#L253`）

## 七、副作用与异常边界

- **[route_navigation]** `training__examTopic`：行内「题目」经 goTopic 执行 $router.push({path: '/training/examTopic', query: {id, questionName, fullCredit}}) 跨页跳转到题目列表页。（`src/views/onlineTraining/questionBank.vue#L245-L250`）
- **[route_navigation]** `training__paperList`：右上角「试卷管理」经 goPaperList 执行 $router.push({path: '/training/paperList'}) 跳转到试卷管理页。（`src/views/onlineTraining/questionBank.vue#L11`, `src/views/onlineTraining/questionBank.vue#L252-L254`）
- **[api_mutation]** `/admin/questionnaire/addQuestionnaire、/admin/questionnaire/updateQuestionnaire`：题库弹窗保存时按 `this.form.id` 动态选择 addQuestionList（POST /questionnaire/addQuestionnaire）或 updateQuestionList（POST /questionnaire/updateQuestionnaire），统一附加 shId 与 publishStatus: 1，成功后刷新列表并关闭弹窗。（`src/views/onlineTraining/questionBank.vue#L299-L316`）

- **边界/异常**：「题目分值」入口：模板第 10 行的按钮被注释掉，全页无其它位置把 scoreVis 置为 true → scoreSet() 方法无入口、不可达（死代码），题目分值弹窗永远不显示，scoreConfig 与 updateScoreConfig 两条接口在现网模板下不会被触发；它们仍保留在页面方法表中，一旦恢复注释即会生效。（`src/views/onlineTraining/questionBank.vue#L10`, `src/views/onlineTraining/questionBank.vue#L72-L86`, `src/views/onlineTraining/questionBank.vue#L154-L158`）
- **边界/异常**：若恢复入口且后端 scoreConfig 返回的题型集合不含前端 questionTypeMap 中的某个题型 → 非空分支里 `let item = res.find(...)` 未命中时 item 为 undefined，仍被 push 进 scoreList；scoreList 更新触发弹窗重渲染时，模板 label `questionTypeMap[index][item.questionType]`（#L75）读取 undefined 的 questionType 即抛 TypeError，组件渲染中断、弹窗无法正常显示输入项，用户走不到 scoreSave（其 `if (!item.score)` 同样会抛错）。（`src/views/onlineTraining/questionBank.vue#L72-L86`, `src/views/onlineTraining/questionBank.vue#L169-L177`, `src/views/onlineTraining/questionBank.vue#L182-L186`）
- **边界/异常**：getList 返回 errno !== 0 → `return this.$message.warning(res.errmsg)` 提前返回，list/total 不被覆盖，且 tableLoading 停留在 true（表格持续显示加载态）；该状态会在下一次 getList（搜索、翻页、或保存/删除成功后的刷新）成功返回时被复位。（`src/views/onlineTraining/questionBank.vue#L213-L218`）
- **边界/异常**：点击「删除」后在确认框中点取消 → $confirm 被 reject，then 回调不执行，不发 delQuestionList 请求，列表与页码均不变；该 promise 链没有 .catch（#L229-L243），控制台会产生未处理的 Promise rejection（cancel）。（`src/views/onlineTraining/questionBank.vue#L229-L243`）
- **边界/异常**：题库名称为空时点「保存」 → save() 命中 `!this.form.title` 提示「请输入题库名称！」并 return，不调用 addQuestionList / updateQuestionList（题库说明为空是允许的，其必填校验在源码中被注释）。（`src/views/onlineTraining/questionBank.vue#L299-L303`）
- **边界/异常**：表格行点击 / 行选择 → el-table 的 @row-click 与 @select 都调用 selectCheckBox(row)：先 clearSelection() 再 toggleRowSelection(row)，实现单选高亮；@select-all 走 cancelSelectAll() 清空选择并把 selectedRow 置 null。翻页后若 selectedRow 存在，getList 会调用 resetChoose() 按 id 找回该行恢复选中。（`src/views/onlineTraining/questionBank.vue#L16-L18`, `src/views/onlineTraining/questionBank.vue#L256-L278`）
- **边界/异常**：题库相关请求在网络层失败（axios 响应拦截器 reject，而非 errno !== 0 业务失败） → axios 响应拦截器会先弹出全局错误提示「后台不能连接，请检查网络或联系协会易系统管理员」再 reject；getList 的 .then 链没有 .catch，tableLoading 会一直停留在 true；save 的 api(params).then、scoreSave 的 updateScoreConfig(...).then 与 sDelete 内层 delQuestionList.then 都未接 catch（sDelete 外层无 catch，确认框取消同样未捕获），这些失败都会产生未处理的 Promise rejection。（`src/views/onlineTraining/questionBank.vue#L205-L227`, `src/views/onlineTraining/questionBank.vue#L299-L316`, `src/views/onlineTraining/questionBank.vue#L181-L194`, `src/views/onlineTraining/questionBank.vue#L229-L243`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：goTopic 的 query 中 `fullCredit: row.fullCredit` 取自题库列表行数据，而本页表格并未展示满分列；若后端 list 未返回该字段，目标页 /training/examTopic 会收到 undefined 的 fullCredit，其取值语义依赖后端响应与目标页处理，不在本页切片内。（`src/views/onlineTraining/questionBank.vue#L245-L249`, `src/views/onlineTraining/questionBank.vue#L19-L33`）
- **[other]**（`refId=None`）：「题目分值」相关逻辑（scoreSet / scoreSave / 题目分值弹窗）保留在模板与方法表中，但触发按钮在源码第 10 行被注释，属模板未绑定的不可达逻辑；本说明按「恢复入口后的行为」记录其接口调用，供后续版本对照，不代表当前版本可操作。（`src/views/onlineTraining/questionBank.vue#L10`, `src/views/onlineTraining/questionBank.vue#L154-L194`）
