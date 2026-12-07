# `/guest/personalReview` — 用户管理 > 从业人员评价

- **`pageId`**：`guest__personalReview` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/practitioner/personalReview.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1672-L1679`

## 一、页面概览

「从业人员评价」页（/guest/personalReview，路由名 personalReview）位于「用户管理 -> 从业人员评价」，展示某位从业人员在各评价单位留下的分项评分记录，顶部汇总「评价对象」与「评价数量」。左侧菜单显隐由后端 res.path 重算，路由直达只校验登录态、无 adminPerm 级别拦截，也不按后端菜单路径拦截直达。首屏从 query 读取 practitionerId / evaluationFormId / username（缺少 practitionerId 时仅提示「缺少从业人员id」，不中断），随后 GET /admin/practitionerEvaluation/getEvaluationRecordList 拉取分页列表；行内「查看」把 formId 与 recordId 透传给共享组件 answer-vis 打开「详情」弹窗，「移除」经 $confirm 二次确认后 POST /admin/practitionerEvaluation/removeEvaluationRecord 删除并重刷列表；模板另存一套由 lookVis 控制的旧详情弹窗，其打开逻辑已整段注释，属不可达死代码。

## 二、四层权限与入口约束

- **访问入口**：从左侧导航「用户管理 -> 从业人员评价」进入 /guest/personalReview（asyncRouterMap 动态路由；meta.title = 从业人员评价）；也可由「从业人员」页 /guest/practitionerList 的「评分」按钮（v-if="subjectType !== 2"，调用 gotoPersonalReview）或「从业机构详情」页 /guest/practiceCompanyUpdate 内嵌的 PractitionerCompanyStaffPanel 从业人员表格「评分」按钮（其 gotoPersonalReview）携带 practitionerId / username / evaluationFormId 跳转；已登录用户亦可直接通过 URL 访问。
- **URL 参数**：practitionerId=从业人员ID（created 取自 this.$route.query.practitionerId，作为列表查询主键，缺失时提示「缺少从业人员id」）；evaluationFormId=评价表单ID（created 取自 this.$route.query.evaluationFormId，行内「查看」时作为 formId 透传给 answer-vis）；username=评价对象姓名（上游以 encodeURIComponent 编码，created 中 decodeURIComponent 解码后展示在「评价对象：」）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/personalReview`） · 静态隐藏：`False`
- 该路由静态声明在 asyncRouterMap 中，未设置 staticHidden、无 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧导航显隐运行时由 permission.js 的 getAddRoute 在第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端下发 /guest/personalReview 时菜单显示，未下发时隐藏；该重算只影响左侧菜单展示，不影响路由注册
- 本路由 meta.adminPerm 为空，不进入第 42–43 行的管理员级别比较分支，直接按 checkPathExistence 判断后端路径是否存在来决定 hidden

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 whiteList 白名单（isWhiteList: false），进入前必须已具备登录态
- beforeEach 中若 !getShId() || !getAdminId() || !getAuthorization() 成立（缺少任一身份要素），重定向至 /login（permission.js 第 160–168 行）
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达（本路由无 adminPerm 限制），不存在基于后端菜单路径的直达拦截，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「评价对象：{{ username }}」与「评价数量：{{ total }}」两个统计项恒显示，分别绑定 created 解码后的 username 与列表接口返回的 total
- 表格 el-table 以 :data="list"、:row-key="row => row.id" 渲染，并用 v-loading="loading" 展示请求中遮罩；「序号」列按 scope.$index + 1 + (page - 1) * size 计算跨页序号
- 行内「查看」「移除」按钮（el-button size="small" type="text"）无 v-if / v-perm 限制，列表任意行都显示
- 分页 :page-sizes="pageSizeArrayMixin"（全局混入 commonMixins 的 [10, 20, 50, 100]），页码由 :current-page.sync="page" 同步并绑定 @current-change="getListRequest"，每页条数由 :page-size.sync="size" 绑定 @size-change="_search"
- el-dialog「从业人员评价」由 :visible.sync="lookVis" 控制，但全页已无任何把 lookVis 置为 true 的代码（look 内打开旧弹窗的逻辑被整段注释），该弹窗实际不可达

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 2 条业务接口 GET /admin/practitionerEvaluation/getEvaluationRecordList 与 POST /admin/practitionerEvaluation/removeEvaluationRecord 的后端鉴权级别均为 admin_required，须经 Spring Security 的 AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token；全局 Axios 另自动注入 shId / branchId 并附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 读取 practitionerId 与 evaluationFormId（?. 兜底后缺省为空串），并把 username 经 decodeURIComponent(this.$route?.query?.username || '') 解码写入 this.username；当 !this.practitionerId 成立时执行 this.$message.warning('缺少从业人员id')，但不 return、不阻断后续流程。；结果：顶部「评价对象」与两个查询主键就绪；缺少从业人员ID时仅弹一次警告，页面仍按空 practitionerId 继续查询。 （证据：`src/views/guest/practitioner/personalReview.vue#L87-L93`, `src/views/guest/practitioner/personalReview.vue#L5-L6`）
2. **[created]** 条件：无条件（created 内以 await 串行执行，是首屏唯一的列表请求） → await this._getList()：先置 this.loading = true，再以 { page: this.page, size: this.size, practitionerId: this.practitionerId, shId: this.$getShId() } 调用 GET /admin/practitionerEvaluation/getEvaluationRecordList；res.errno !== 0 时复位 loading 并 this.$message.warning(res.errmsg) 提前返回，否则 res = res.data || {} 后把 res.list || [] 写入 this.list、res.total || 0 写入 this.total，最后复位 loading。（覆盖 `callId`: guest__personalReview__c002__getEvaluationRecordList）；结果：渲染「评价时间 / 评价单位 / 评分 / 等级」表格与分页总数，顶部「评价数量」显示 total。 （证据：`src/views/guest/practitioner/personalReview.vue#L94`, `src/views/guest/practitioner/personalReview.vue#L128-L144`, `src/views/guest/practitioner/personalReview.vue#L12-L33`）

## 四、用户核心交互流

### 查看单条评价详情（`flow_view_evaluation`）
- **触发入口**：`查看` / `@click="look(scope.row)"`（`src/views/guest/practitioner/personalReview.vue#L24`）
- **前置条件**：「查看」按钮无权限或状态限制，列表存在数据即可点击；点击不做二次确认，直接透传当前行 id
  1. 条件：无条件 → look(row) 调用 this.$refs.answer.getList({ formId: this.evaluationFormId, recordId: row.id })，把评价表单 ID 与当前行记录 ID 透传给页面底部挂载的共享组件 answer-vis；本页不再发起任何自己的接口请求。 → 结果：answer-vis 内部以 recordId 定位该条评价记录，formId 用于确定表单结构。 （`src/views/guest/practitioner/personalReview.vue#L59`, `src/views/guest/practitioner/personalReview.vue#L97-L98`）
  2. 条件：仅在入参未带 onlyGetAnswer 时（本页未传该参数） → answer-vis 的 getList 在设置 recordId 后把内部 answerVis 置为 true，渲染标题「详情」的 el-dialog（width 980px、top 10vh、:close-on-click-modal="false"），弹窗内以 xhy-answer 只读展示该记录的分页答案，并委托 this.$refs?.xhyanswer?.getList(obj) 取数；点击底部「关 闭」按钮触发 close 收起。 → 结果：弹出「详情」弹窗展示该条评价的表单答案；列表数据与 loading 不受影响。 （`src/components/xhyForm/answerVis.vue#L4-L17`, `src/components/xhyForm/answerVis.vue#L89-L105`）

### 移除一条评价记录（`flow_remove_evaluation`）
- **触发入口**：`移除` / `@click="remove(scope.row)"`（`src/views/guest/practitioner/personalReview.vue#L25`）
- **前置条件**：必须在 $confirm('是否移除该评价？', '提示') 弹窗中点击「确定」（取消按钮为「取消」，type: 'warning'）；取消或关闭确认框时不发请求：$confirm 被 reject，而该调用链只有 .then 没有 .catch，取消会在控制台留下未处理的 Promise 拒绝
  1. 条件：无条件 → remove(row) 先调 this.$confirm('是否移除该评价？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })，只在确认回调 .then 内继续后续动作。 → 结果：弹出移除二次确认框；用户点「取消」则流程结束，不发任何请求。 （`src/views/guest/practitioner/personalReview.vue#L111-L116`）
  2. 条件：仅在确认框点击「确定」后 → 以 { recordId: row.id } 调用 deleteEvaluationRecord 删除该条评价记录（本方法未传 shId，由全局 handleCommonParams 自动补当前协会 ID）。（`callId`: guest__personalReview__c001__deleteEvaluationRecord） → 结果：POST /admin/practitionerEvaluation/removeEvaluationRecord 提交删除（表单编码请求体；全局 handleCommonParams 补 shId，分会场景再补 branchId，并附加 MD5 sign 与 signTimeStamp 请求头）。 （`src/views/guest/practitioner/personalReview.vue#L117-L119`, `src/plugins/axios.js#L227-L243`, `src/plugins/axios.js#L287-L303`）
  3. 条件：无条件（res.errno !== 0 与 res.errno === 0 两个分支） → res.errno !== 0 时 return this.$message.warning(res.errmsg) 且不刷新；否则 this.$message.success('移除成功') 后调用 this._getList() 以当前 page / size 重新请求列表。（`callId`: guest__personalReview__c002__getEvaluationRecordList） → 结果：失败只弹警告并停留原列表；成功提示「移除成功」并刷新表格与顶部「评价数量」（total 随重新查询更新）。 （`src/views/guest/practitioner/personalReview.vue#L119-L125`）

### 翻页与切换每页条数刷新列表（`flow_pagination_refresh`）
- **触发入口**：`分页组件（页码 / 每页条数）` / `@current-change="getListRequest" @size-change="_search"`（`src/views/guest/practitioner/personalReview.vue#L31-L33`, `src/common/mixins/commonMixins.js#L9`）
- **前置条件**：分页在列表请求完成后按接口返回的 total 展示，total 为 0 时无可翻页页码；每页条数候选取自全局混入 commonMixins 的 pageSizeArrayMixin = [10, 20, 50, 100]，默认 size = 10
  1. 条件：仅在 @current-change（页码变化）触发时 → getListRequest() 直接调用 this._getList()，以 :current-page.sync 同步后的 this.page 与当前 this.size 重新请求列表。（`callId`: guest__personalReview__c002__getEvaluationRecordList） → 结果：表格刷新为所选页数据，「序号」列按 scope.$index + 1 + (page - 1) * size 重新编号。 （`src/views/guest/practitioner/personalReview.vue#L31-L33`, `src/views/guest/practitioner/personalReview.vue#L149-L151`）
  2. 条件：仅在 @size-change（每页条数变化）触发时 → _search() 先把 this.page 重置为 1，再调用 this._getList() 重新请求。（`callId`: guest__personalReview__c002__getEvaluationRecordList） → 结果：每页条数变更后回到第一页并重新请求，顶部「评价数量」不变（总数不随分页变化）。 （`src/views/guest/practitioner/personalReview.vue#L31-L33`, `src/views/guest/practitioner/personalReview.vue#L145-L148`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__personalReview__c001__deleteEvaluationRecord` | 移除 | `POST /admin/practitionerEvaluation/removeEvaluationRecord` | `9a4cf8d9c5ead8535693bcef63a75ffd002377fe6d005110f253a6e3b29b68a3` | - | `src/views/guest/practitioner/personalReview.vue#L117-L119` |
| `guest__personalReview__c002__getEvaluationRecordList` | _getList | `GET /admin/practitionerEvaluation/getEvaluationRecordList` | `e204251f8da391827536cecbeffd8d24bc00bd67797c2fd7c52c8035ff2829ea` | - | `src/views/guest/practitioner/personalReview.vue#L130-L135` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `guest__personalReview__c002__getEvaluationRecordList` | `data.list` | `list` | 是 | - | `src/views/guest/practitioner/personalReview.vue#L141` |
| `guest__personalReview__c002__getEvaluationRecordList` | `data.total` | `total` | 是 | - | `src/views/guest/practitioner/personalReview.vue#L142` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__answerVis`：页面底部常驻挂载共享组件 answer-vis（ref=answer），「查看」时由其内部 answerVis 状态打开标题「详情」的 el-dialog 只读展示评价答案；组件自身文件登记了 2 条接口调用（updateSingleFieldAns / savePageAnswers），但它们只在 editForm 模式下由 saveEdit / addForm 触发，本页未传 editForm（默认 false）、只走 xhy-answer 只读分支，这 2 条请求实际不会发起，详情取数由内部 xhy-answer 的 getList 经 FormUtils 完成。（`src/views/guest/practitioner/personalReview.vue#L59`, `src/views/guest/practitioner/personalReview.vue#L97-L98`, `src/components/xhyForm/answerVis.vue#L4-L17`, `src/components/xhyForm/xhyAnswer.vue#L215-L231`）

- **边界/异常**：URL 未携带 query.practitionerId（或为空串） → created 只执行 this.$message.warning('缺少从业人员id')，不 return；随后仍以 practitionerId: '' 调用 getEvaluationRecordList，请求照发、列表通常为空。（`src/views/guest/practitioner/personalReview.vue#L91-L94`）
- **边界/异常**：getEvaluationRecordList 返回 res.errno !== 0 → 先 this.loading = false 再 this.$message.warning(res.errmsg) 提前返回，this.list 与 this.total 保持上一次的值（首屏即空表格与「评价数量：0」）。（`src/views/guest/practitioner/personalReview.vue#L136-L139`）
- **边界/异常**：getEvaluationRecordList 的 HTTP 请求本身失败（网络异常 / 非 2xx，axios 拦截器 reject） → http.get 的 Promise 被 reject，而 _getList 与 created 都没有 try/catch：this.loading 在 await 前置为 true 后不会再复位，表格遮罩一直停留；await 链抛出的 rejection 无人捕获，axios 拦截器只做提示（普通网络/非 2xx 错误弹「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 走登录过期处理）并让 Promise 保持 reject，页面自身没有错误处理。（`src/views/guest/practitioner/personalReview.vue#L94`, `src/views/guest/practitioner/personalReview.vue#L128-L135`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：removeEvaluationRecord 返回 res.errno !== 0 或调用抛异常 → errno !== 0 时仅 warning(res.errmsg) 且不刷新列表；该链路没有 try/catch，也没有按钮 loading 或防重入限制，确认框关闭后异常只会落到未处理的 Promise。（`src/views/guest/practitioner/personalReview.vue#L119-L125`）
- **边界/异常**：模板中的旧详情弹窗（el-dialog「从业人员评价」，:visible.sync="lookVis"）及其「返 回」按钮、EvaluationObj 表单 → look() 内打开该弹窗并请求 getEvaluationRecordDetail 的整段代码已被 /* */ 注释，全页再无 lookVis = true 的赋值，因此该弹窗、「返 回」按钮（click 仅把 lookVis 置 false）与 EvaluationObj.evaluationDescription 输入框均不可达、属死代码；实际「查看」走的是共享组件 answer-vis 的弹窗。（`src/views/guest/practitioner/personalReview.vue#L36-L56`, `src/views/guest/practitioner/personalReview.vue#L82`, `src/views/guest/practitioner/personalReview.vue#L97-L110`）
- **边界/异常**：query.username 含未转义的 % 序列（上游未按 encodeURIComponent 传入） → created 中 decodeURIComponent(this.$route?.query?.username || '') 抛出 URIError，created 中断，随后的 this._getList() 不执行，页面无列表也无错误提示。（`src/views/guest/practitioner/personalReview.vue#L90`, `src/views/guest/practitioner/personalReview.vue#L94`）
- **边界/异常**：query.evaluationFormId 缺失（上游传空串） → this.evaluationFormId 为空串，「查看」仍以 formId: '' 调用 answer-vis#getList；xhy-answer 取数时 FormUtils.getFormPageList 因 !formId 直接 console.error('getFormPageList---获取表单没有formId') 并返回空数组，因此「详情」弹窗会打开但内容为空。（`src/views/guest/practitioner/personalReview.vue#L89`, `src/views/guest/practitioner/personalReview.vue#L98`, `src/components/xhyForm/xhyAnswer.vue#L215-L231`, `src/utils/formUtils.js#L129-L133`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「查看」的详情内容由共享组件 answer-vis 内部 xhy-answer 的 getList 经 FormUtils 取表单页数据渲染；answer-vis 自身登记的 2 条接口（updateSingleFieldAns / savePageAnswers）属编辑模式能力，本页不传 editForm、不会触发。其内部请求参数构造与字段渲染细则未在本页切片展开；本页仅透传 formId 与 recordId。（`src/views/guest/practitioner/personalReview.vue#L59`, `src/views/guest/practitioner/personalReview.vue#L97-L98`, `src/components/xhyForm/answerVis.vue#L89-L105`, `src/components/xhyForm/xhyAnswer.vue#L215-L231`）
- **[other]**（`refId=None`）：旧详情弹窗（lookVis / EvaluationObj / getEvaluationRecordDetail）保留在模板与 data 中，但取数逻辑已被整段注释，判断为历史上改由 answer-vis 承接后的遗留代码，不排除后续版本重新启用。（`src/views/guest/practitioner/personalReview.vue#L36-L56`, `src/views/guest/practitioner/personalReview.vue#L99-L109`）
