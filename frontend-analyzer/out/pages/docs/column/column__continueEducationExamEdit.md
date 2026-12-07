# `/column/continueEducationExamEdit` — 平台版块 > 添加继续教育考试

- **`pageId`**：`column__continueEducationExamEdit` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/continueEducation/continueEducationExamEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2955-L2963`

## 一、页面概览

「添加继续教育考试」页（/column/continueEducationExamEdit）是继续教育考试的新增/编辑壳页面：模板只渲染一个容器并挂载共享考试表单组件 exam-update，且把 :exam-type 固定为 5（继续教育考试），页面自身是 0 条接口调用的路由。编辑态由 $route.query.id 决定：mounted 中存在 id 时调用 updateViewsTagTitleMixin('编辑继续教育考试') 改写页签标题，无 id 时保留路由 meta.title「添加继续教育考试」。左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 动态重算（静态 meta.hidden 会被该表达式覆盖），路由需登录但登录后可直接 URL 访问，无 meta.adminPerm 拦截。考试的题库、试卷、证书、分类加载与保存全部委托 exam-update 组件，其内部 6 个接口调用点（本页实际发起 4~5 个）不属于本页契约。

## 二、四层权限与入口约束

- **访问入口**：本页是编辑子页，左侧菜单中是否有该入口由后端 res.path 动态决定（见下），常规入口是「继续教育」项目编辑页（/column/continueEducationEdit）的课程套餐组件（该组件仅在 id 存在且套餐 Tab 加载后渲染，continueEducationEdit.vue 第 92 行）：其「添加继续教育考试」addExam() 不带 query 跳转、goExam() 携带 query.id = 当前套餐 examinationId 跳转（未选择考试时先提示「请选择考试！」）；已登录用户也可直接输入 /column/continueEducationExamEdit 访问，带 ?id= 即进入编辑态。
- **URL 参数**：id=继续教育考试 ID（来自 $route.query.id，页面 mounted 读取用于判断是否改写页签标题）；id=继续教育考试 ID（共享组件 exam-update 的 created 再次读取同一 query.id，非空时先 await 拉取考试详情并回填 form；表单渲染不等待该异步请求）；无 route.params 读取；不带 id 即新增考试，页面不对参数做必填校验

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/continueEducationExamEdit`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明 meta.hidden: true（src/router/index.js 第 2955–2963 行），且未配置 meta.adminPerm
- permission.js 的 getAddRoute 对无 meta.adminPerm 的子路由统一执行 child.meta.hidden = !checkPathExistence(role, 父路径, 本路径)（第 42–44 行），显隐由后端返回的 res.path 是否包含 /column/continueEducationExamEdit 动态重算：后端返回该路径时左侧菜单显示，未返回时隐藏——路由表里的静态 hidden 会被这次重算覆盖
- 不在 permission.js 的 whiteList 内，也不属于 constantRouterMap 常驻路由；无 hardcodedHiddenOverrides 硬编码隐藏名单项

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 登录是前置条件：whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList，本路由不在其中；permission.js 第 158–168 行在缺少 shId / adminId / Authorization 时 next({path: '/login'})
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达（permission.js 第 170–178 行）；本路由无 meta.adminPerm，因此不会按后端菜单路径拦截 URL 直达，菜单路径只影响第一层左侧导航显隐
- 动态路由尚未注册时（store.getters.routes 为空）先 loadChamberRoutes() 再 next({...to, replace: true}) 重进；拉取失败则 logout + RESET_SESSION_STATE + resetRouter 并跳 /login（permission.js 第 180–202 行）

### 2.3 页内控件门控（`uiElementGuards`）
- 模板仅一个 div 容器 + <exam-update :exam-type="5">，exam-type 为常量 5，使组件内 hasContinueEducation 为 true（examUpdate.vue 第 365–367 行），保存时走 continueEducationCreateExamination / continueEducationUpdateExamination 分支（第 833–841 行）
- 页签标题条件：页面 mounted 中只有 if (id) 成立时才改写为「编辑继续教育考试」（continueEducationExamEdit.vue 第 24–27 行），无 id 时沿用 meta.title「添加继续教育考试」
- 继续教育考试类型下组件内部跳过练习来源校验：if (!this.hasContinueEducation && this.form.openExercise) 恒为假（examUpdate.vue 第 704–708 行）
- 页面自身没有任何 v-perm / v-if 按钮级权限判断，全部按钮与区块由共享组件 exam-update 按其内部条件渲染

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件（共享子组件 exam-update 的 created 先于父页面 mounted 执行） → 共享组件 exam-update 在其 created 中读取 const {id, raceId, trainingSuId} = this.$route.query：记录 this.id，id 为真时 await getDetail() 拉取考试详情；随后按源码顺序先调 getSignUpDetail()（examType=5：无 id 时在第 510 行、有 id 时在第 511 行立即 return，不发包），再调 getBank()、await getPaperList()、getCertList()，末了因 !hasRace 调用 getClassificationList()。其中 getBank、getCertList、getClassificationList 均未加 await：getBank 与随后 await 的 getPaperList 同时进行，getCertList、getClassificationList 在 getPaperList 返回后才依次发起（均不阻塞后续）；只有 getDetail 与 getPaperList 被 await。；结果：编辑态（有 id）在 created 中先 await 考试详情并回填 form（组件渲染不等待该异步过程）；新增态仅加载题库、试卷、证书与标签分类等下拉数据源，页面本身不直接发起任何接口。 （证据：`src/views/onlineTraining/exam/examUpdate.vue#L489-L506`, `src/views/onlineTraining/exam/examUpdate.vue#L509-L511`, `src/views/onlineTraining/exam/examUpdate.vue#L604-L610`）
2. **[mounted]** 条件：无条件 → 页面 mounted 读取 let {id} = this.$route.query；仅在 id 存在时调用混入方法 updateViewsTagTitleMixin('编辑继续教育考试')，该方法向 Vuex 派发 updateViewsTagTitle 动作改写当前路由对应的页签标题。；结果：编辑态页签标题显示「编辑继续教育考试」；新增态页签保持路由 meta.title「添加继续教育考试」。 （证据：`src/views/column/continueEducation/continueEducationExamEdit.vue#L24-L27`, `src/common/mixin.js#L515-L522`）

## 四、用户核心交互流

### 在共享考试表单中保存继续教育考试（`flow_save_continue_education_exam`）
- **触发入口**：`保 存` / `@click="submit(1)"（共享组件 exam-update 内的保存按钮）`（`src/views/onlineTraining/exam/examUpdate.vue#L307`）
- **前置条件**：exam-type 固定为 5，hasContinueEducation 为 true，保存走继续教育考试接口分支；表单校验全部通过：form.title 非空、form.thumbImg 已上传、满分与及格分为正整数且及格分不大于满分、按 sourceType 与 bitSwitch 组合校验题库/试卷与考试次数、考试前言非空（examUpdate.vue 第 653–710 行）
  1. 条件：仅在上述表单校验全部通过后 → 按 sourceType 分别组装 questionnaireId / paperId / simulationPaperIds / formalSettings 等字段（题库来源清算试卷字段、试卷来源清空题库字段）；先按 params.id 是否存在确定 let api = params.id ? updateApi : addApi，再把 params.description 经 await fullTask.setCosUrl 转成 COS 地址，最后 api(params) 提交——examType=5 时 updateApi / addApi 分别是 continueEducationUpdateExamination 与 continueEducationCreateExamination（均以 http.json 提交）；保存按钮传入 submit(1)，第 732 行会附带 params.publishStatus = 1（即按已上线状态提交）。 → 结果：保存成功按 res.errmsg 弹出 success 提示；随后的 $refs.signUp?.savePaySetting 与 $refs.resitPaySet?.savePaySetting 因本页 examType=5 下报名配置 Tab（v-if="hasExam"）与补考配置 Tab（v-if="hasExam || (hasTraining && trainingSuId)"）均未渲染而被可选链跳过（不保存收费设置）；接着把考试 ID 写入 sessionStorage.newContinueEducationExamId（供返回继续教育编辑页的课程套餐组件自动选中新考试），并调用 returnBack() 关闭页签回退上一页。errno !== 0 时仅弹出 warning 提示后 return，不写 sessionStorage、不返回。 （`src/views/onlineTraining/exam/examUpdate.vue#L783-L852`, `src/views/onlineTraining/exam/examUpdate.vue#L846-L862`, `src/views/onlineTraining/exam/examUpdate.vue#L714-L732`, `src/views/column/continueEducation/components/CoursePackage.vue#L409-L420`）

### 从考试表单返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"（混入方法 src/common/mixin.js#returnBack）`（`src/views/onlineTraining/exam/examUpdate.vue#L308`）
- **前置条件**：无前置条件；按钮无权限或状态判断
  1. 条件：无条件 → 调用混入方法 returnBack()：先 $closeTagView() 关闭当前页签（commit SET_NEED_REFRESH 并 dispatch delVisitedViews 从 Vuex tagsView 移除该页签），再 this.$router.go(-1) 回退上一页。 → 结果：当前页签被移除并返回来源页（正常链路为继续教育编辑页 /column/continueEducationEdit）；直接以地址栏打开时 go(-1) 退回浏览器历史中的上一页。 （`src/common/mixin.js#L422-L426`, `src/common/index.js#L249-L260`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__onlineTraining__exam__examUpdate`（`src/views/onlineTraining/exam/examUpdate.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__onlineTraining__exam__examUpdate`：页面以 <exam-update :exam-type="5"> 挂载在线考试表单共享组件，承担考试新增/编辑的全部表单渲染、校验与保存；该组件共有 6 个接口调用点（getSignUpInfo、classificationList、questionList、paperList、examinationDetail、certList），全部由其 created 发起，但本页 examType=5 下 getSignUpInfo 因 getSignUpDetail 的 !hasExam && !hasTraining 提前 return 永不发起，examinationDetail 仅在带 id 的编辑态发起——新增态实际发起 4 个、编辑态 5 个。（`src/views/column/continueEducation/continueEducationExamEdit.vue#L1-L15`, `src/views/onlineTraining/exam/examUpdate.vue#L347-L353`）
- **[vuex_write]** `Vuex:updateViewsTagTitle`：mounted 中 id 存在时 updateViewsTagTitleMixin 派发 updateViewsTagTitle 动作，把当前路由对应的页签标题改为「编辑继续教育考试」。（`src/views/column/continueEducation/continueEducationExamEdit.vue#L24-L27`, `src/common/mixin.js#L515-L522`）
- **[route_navigation]** `column__continueEducationEdit`：共享组件的「返 回」按钮与保存成功后的收尾（第 862 行 this.returnBack()）都经混入 returnBack 关闭页签后 $router.go(-1) 回退到来源页（正常链路为继续教育编辑页 /column/continueEducationEdit）。（`src/common/mixin.js#L422-L426`, `src/views/onlineTraining/exam/examUpdate.vue#L308`, `src/views/onlineTraining/exam/examUpdate.vue#L862`）

- **边界/异常**：以不带 id 的地址进入 /column/continueEducationExamEdit → mounted 中 if (id) 不成立，不调用 updateViewsTagTitleMixin，页签保持「添加继续教育考试」；表单按新增渲染，保存时 api = addApi = continueEducationCreateExamination。（`src/views/column/continueEducation/continueEducationExamEdit.vue#L24-L27`, `src/views/onlineTraining/exam/examUpdate.vue#L842`）
- **边界/异常**：examType 为 5 时共享组件调用 getSignUpDetail() → 无 id 时 getSignUpDetail 在第 510 行先 return；有 id 时在第 511 行因 !this.hasExam && !this.hasTraining 成立而 return——两种情况都不会请求 /admin/signUp/signInfo；报名/折扣相关字段不会被该接口回填：detail 只展开考试详情，openDiscount/openOfferDiscount 保持 data 默认值。（`src/views/onlineTraining/exam/examUpdate.vue#L509-L511`）
- **边界/异常**：保存时考试名称、配图、分值、题库/试卷或考试前言任一校验失败 → submit 逐项 this.$message.warning（如「请输入考试名称！」「请上传考试配图！」「及格分不能大于满分！」「请输入考试前言！」）后 return，不发出新增/更新请求。（`src/views/onlineTraining/exam/examUpdate.vue#L653-L710`）
- **边界/异常**：考试详情接口 errno !== 0 → getDetail 弹出 this.$message.warning(res.errmsg) 后 return，form 不被详情覆盖，表单停留在初始值。（`src/views/onlineTraining/exam/examUpdate.vue#L604-L607`）
- **边界/异常**：编辑态但详情返回空对象或省略字段 → 详情字段按兜底归一（categoryId 为 '0' 或空时置空串、certId 缺省为空串、simulationPaperIds 转成去重后的数组）；由于 form.id 仅来自详情返回值（data 中 form 无 id 初始键），详情缺失 id 时 params.id 为空，保存会落到 addApi = continueEducationCreateExamination 而非更新接口。（`src/views/onlineTraining/exam/examUpdate.vue#L609-L629`）
- **边界/异常**：保存请求（继续教育新增/更新考试接口）被 reject（网络异常等） → submit 内 api(params).then 链没有 .catch：全局响应拦截器先弹出「后台不能连接，请检查网络或联系协会易系统管理员」，但此链的 rejection 未被页面捕获（浏览器 UnhandledPromiseRejection），success 提示、sessionStorage 写入与 returnBack 均不执行，表单停留在当前页。（`src/views/onlineTraining/exam/examUpdate.vue#L846-L847`, `src/plugins/axios.js#L189-L194`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面 0 条自身接口调用，全部业务读写由共享组件 exam-update 完成：组件共 6 个接口调用点（examinationDetail、questionList、paperList、certList、classificationList、getSignUpInfo），本页 examType=5 下 getSignUpInfo 永不发起、examinationDetail 仅编辑态发起，即新增态实际 4 个、编辑态 5 个；这些调用归属组件而非本页契约，组件内部表单交互与校验细节未展开在本页切片内。（`src/views/column/continueEducation/continueEducationExamEdit.vue#L1-L15`, `src/views/onlineTraining/exam/examUpdate.vue#L489-L506`）
- **[other]**（`refId=None`）：页面通过 src/common/mixin.js 局部混入获得 returnBack、updateViewsTagTitleMixin 等通用方法，并依赖全局 Vue.mixin(commonMixins)（src/main.js 第 63 行）提供的 drawerOpen、delUpdatePage 等能力；这类跨页通用行为不体现为本页 apiCalls。（`src/views/column/continueEducation/continueEducationExamEdit.vue#L13`, `src/main.js#L63`）
