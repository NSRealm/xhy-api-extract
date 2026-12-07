# `/column/continueEducationTrainingEdit` — 平台版块 > 添加继续教育培训

- **`pageId`**：`column__continueEducationTrainingEdit` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/continueEducation/continueEducationTrainingEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2964-L2972`

## 一、页面概览

「添加继续教育培训」页（/column/continueEducationTrainingEdit）位于「平台版块 -> 添加继续教育培训」，本身只是一个壳容器：模板仅渲染共享课程编辑组件 training-update，并以无值属性写法把 isPackage 固定为 true 进入继续教育课程模式。路由表声明 meta.hidden: true 且无 meta.adminPerm，左侧菜单显隐由 permission.js 按后端返回的菜单路径重算，登录态之外不额外拦截 URL 直达。本页自身 0 条 apiCalls，全部接口读写由 training-update 组件内部（共 16 个接口调用点）承担；mounted 仅在 URL 带 id 时把页签标题改为「编辑继续教育课程」，与 /column/continueEducationTraining 列表页构成「新增 / 编辑」流转，保存成功后还会引导跳转 /training/classes 配置课程内容。

## 二、四层权限与入口约束

- **访问入口**：主要由「继续教育课程列表」页（/column/continueEducationTraining）的「添加课程」或「编辑」按钮 router.push 进入——新增时不带 query，编辑时携带 query.id；也可通过左侧导航「平台版块 -> 添加继续教育培训」（后端返回该路径时显示）或直接在地址栏访问。
- **URL 参数**：id=继续教育课程 ID（mounted 中 let {id} = this.$route.query 读取，见第 25 行）：存在时把页签标题改为「编辑继续教育课程」，并被共享组件 training-update 用于判定编辑态（编辑态才会调用 courseDetail 拉详情）还是新增态

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/continueEducationTrainingEdit`） · 静态隐藏：`True`
- 路由表（src/router/index.js 第 2964-2972 行）把本路由声明为 meta: { title: '添加继续教育培训', hidden: true }，即带静态隐藏标记；但未配置 meta.adminPerm（adminPermLevel 为 null），也不在任何 permission.js 硬编码隐藏名单内（hardcodedHiddenOverrides 为空）
- permission.js 第 42-44 行按 child.meta.hidden = child.meta.adminPerm ? (getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden) : !checkPathExistence(role, route[i].path, path) 重算：本路由无 adminPerm，因此走 !checkPathExistence(...) 分支——后端返回的菜单数据（res.path）包含 /column/continueEducationTrainingEdit 时左侧菜单显示该项，未返回时隐藏
- 一级分组「平台版块」（path: '/column'，第 2716-2727 行）的 hidden 由子级是否还有可见项决定（第 45 行置 hidden = false、第 49 行回写），故本路由显隐会连带影响该分组展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 的放行名单内：该名单仅含 '/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'，不含 /column/continueEducationTrainingEdit，因此会执行第 158 行之后的登录态校验
- 登录态校验（第 160-168 行）：!getShId() || !getAdminId() || !getAuthorization() 成立时重定向至 /login（localStorage 中 hiddenXhy === '1' 时附带 query.type = 1）
- 登录后由 loadChamberRoutes 依据 ChamberDetail 返回的 res.path 生成动态路由并 router.addRoutes 全量注册；beforeEach（第 170-178 行）只在 to.matched 中存在 meta.adminPerm 且 getCurrentAdminLevel() < 该值时重定向 /dashboard/home，本路由无 adminPerm，故后端菜单是否下发该路径都不影响该地址的直达访问（菜单路径只决定第一层显隐）
- 标准版（chamberDetail.productId * 1 === 0）会先执行 proRouter(addRouter) 做物理裁剪（第 103 行），但黑名单 productNot 是空数组（第 11 行），当前对任何路由都不产生裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 本页自身模板只有一层 <div> 包裹 <training-update isPackage>（第 1-5 行），不含任何按钮、表单、表格元素，页面所有可见控件均由 training-update 渲染
- isPackage 以无值属性写法固定为 true（第 3 行）：training-update 中所有 v-if="!isPackage" 的表单项与 tab 在本页都不渲染，例如：培训分类（第 19 行）、培训类型（第 49 行）、学时年度（第 58 行）、课程考试（第 65 行）、报名证书/截止时间/正式考试条件（第 83、126、132 行）、内容引用（第 165 行）、报名配置 tab（第 207 行）、报名表单 tab（第 229 行）、课程管理权限 tab（第 240 行）
- 「保存并上线」按钮 v-if="!isPackage"（第 247 行），本页因 isPackage 恒为 true 而不渲染该按钮
- 「保存」按钮 v-if="formObj.publishStatus === 0"（第 248 行），只有未发布（草稿）课程可见，点击执行 confirmUpdate(0)
- 「返 回」按钮常显（第 249 行），无 v-if 条件，点击执行组件级 mixin（src/common/mixin.js，trainingUpdate 以 mixins: [mixin] 引入）里的 returnBack()

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件（该 created 属于本页渲染的共享组件 training-update，子组件的 created 先于宿主页 mounted 执行） → training-update 的 created 先读取 this.$route.query.id 存进 this.id，用 debounce(this.searchSourceCourses, 400) 初始化远程搜索防抖，并调用 initContentReference()（该调用未 await，与后续 getDetail / getTagList 等请求并发执行；其内部在 localStorage 无 version 时再 await getChamberVersion({shId}) 拉取协会小程序版本号并 setLocal 缓存，据此决定「内容引用」入口是否可用）；随后 if (id) { await this.getDetail(); this.setExamProxy(); this.getSignUpDetail(id) } else { this.setExamProxy() }（其中 getSignUpDetail 首行 if (this.isPackage) return，本页 isPackage 恒为 true，故该调用不发出报名详情请求）；最后依次发起 getTagList()、getQuestionList()、getCertList() 三个请求——这三条未加 await、按源码顺序同步发起，异步各自完成。；结果：编辑态（query.id 存在）先按 courseDetail 应答逐字段回填 formObj（含 tagId 的 CSV 解析、classHourYear 转字符串、缺年度时预填当前年度），再拉分类树（type=6）、考试列表（type=4，size=1000000）与证书列表作为下拉数据；新增态跳过详情与报名详情请求，只准备下拉数据后渲染空表单。 （证据：`src/views/onlineTraining/trainingUpdate.vue#L410-L427`, `src/views/onlineTraining/trainingUpdate.vue#L513-L523`, `src/views/onlineTraining/trainingUpdate.vue#L456-L458`, `src/views/onlineTraining/trainingUpdate.vue#L433-L434`, `src/views/onlineTraining/trainingUpdate.vue#L964-L975`, `src/views/onlineTraining/trainingUpdate.vue#L666-L672`, `src/views/onlineTraining/trainingUpdate.vue#L721-L722`）
2. **[mounted]** 条件：仅在 this.$route.query.id 为真值时（if (id)） → 调用本页组件级 mixin（src/common/mixin.js，页面以 mixins: [mixin] 引入）中的 updateViewsTagTitleMixin('编辑继续教育课程')，其内部执行 this.$store.dispatch('updateViewsTagTitle', { path: this.$route.path, title }) 把当前路由对应的页签标题改为编辑语义。；结果：编辑态页签显示「编辑继续教育课程」；新增态不调用该方法，页签沿用路由 meta.title「添加继续教育培训」。 （证据：`src/views/column/continueEducation/continueEducationTrainingEdit.vue#L24-L27`, `src/common/mixin.js#L520-L522`）

## 四、用户核心交互流

### 保存继续教育课程（草稿态提交）（`flow_save_continue_education_course`）
- **触发入口**：`保存` / `@click="confirmUpdate(0)"`（`src/views/onlineTraining/trainingUpdate.vue#L248`）
- **前置条件**：「保存」按钮受 v-if="formObj.publishStatus === 0" 控制，仅未发布（草稿）课程可见；本页 isPackage 恒为 true，故「保存并上线」（v-if="!isPackage" 的 confirmUpdate(1)）不渲染，本页只能以 publishStatus = 0 提交
  1. 条件：无条件 → confirmUpdate(0) 以 { ...this.formObj, shId: this.$getShId(), publishStatus: 0 } 组装参数：tagIdList 为空时 params.tagId = 0，非空时 params.tagId = tagIdList.join(',') 并删除 tagIdList 字段；因为 !this.isPackage && tagIdList.some(...) 恒为假，本页不会触发「该培训分类下已有子分类，请选择二级分类」的拦截；编辑态存在 this.id 时还会 params.id = this.id。 → 结果：得到待提交参数，且本页不会进入父分类校验分支。 （`src/views/onlineTraining/trainingUpdate.vue#L793-L810`）
  2. 条件：依次执行前置校验，任一不通过即中止 → params.trainingType = Number(params.trainingType) || 1；params.trainingType === 2 && !params.classHourYear 时 $message.warning('请选择学时年度！') 并 return；examConditionType === 'hours' 且 needClassHours <= 0 时 warning('请输入有效的学时数！') 并 return；随后 !params.title → warning('请输入课程名称！')、!params.thumbImg → warning('请上传课程配图！')、params.independentManage && !params.createUsername && !params.adminUserList.length → warning('开启活动独立管理，请设置课程管理人！')。 → 结果：任一校验不通过都直接中止，不会调用保存接口。 （`src/views/onlineTraining/trainingUpdate.vue#L812-L858`）
  3. 条件：仅在 isPackage 为 true 时（本页固定命中） → 第 839 行 if (!this.isPackage) 整段报名配置逻辑（signUp 数据采集、signUpInfo / feeList 组装）被跳过；随后 let addApi = this.isPackage ? continueEducationCreateCourse : trainingCreate、let updateApi = this.isPackage ? continueEducationUpdateCourse : trainingUpdate，再按 params.id 是否存在二选一：新增走 POST /admin/continueEducation/createCourse，编辑走 POST /admin/continueEducation/updateCourse。 → 结果：提交目标确定为继续教育课程保存接口（而非常规培训的 trainingCreate / trainingUpdate）。 （`src/views/onlineTraining/trainingUpdate.vue#L839-L867`, `src/api/continueEducation.js#L59-L66`）
  4. 条件：仅在 params.description 非空时（setCosUrl 首行 if (!str) return ''） → params.description = await fullTask.setCosUrl(params.description)：已是 COS 地址或内容与旧值一致时直接复用旧 COS 地址，否则调用 uploadRichTextContent({ content }) 把富文本上传到 COS 并取回地址。 → 结果：课程描述以 COS 地址形式随表单提交，避免把大段富文本塞进 JSON 请求体。 （`src/views/onlineTraining/trainingUpdate.vue#L869`, `src/utils/fullInput.js#L88-L104`）
  5. 条件：无条件 → await api(params) 发起保存请求；随后 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)，若 res.errno !== 0 则直接 return，不做任何后续跳转。注意 http.json / http.post 只在网络或 HTTP 异常时 reject、业务 errno 非 0 仍会 resolve；网络异常时 confirmUpdate 没有 try/catch，后续提示与跳转都不执行，属未捕获 rejection，只有全局 Axios 响应拦截器弹「后台不能连接，请检查网络或联系协会易系统管理员」。 → 结果：业务失败（errno !== 0）时只弹错误文案、停留在本页不跳转。 （`src/views/onlineTraining/trainingUpdate.vue#L871-L873`）
  6. 条件：仅在 isPackage 为 true 且 res.errno === 0 时 → 转入 isPackageAfter(res, params)：当 res.data 存在或 params.id 为空（新增必进；编辑态则取决于更新接口是否回传 data）时弹 $confirm('添加成功！去设置课程内容吗？', '提示：', { confirmButtonText: '去设置', cancelButtonText: '返回', type: 'success' })——点「去设置」执行 $router.push({ path: '/training/classes', query: { id: res.data, tit: params.title } })；点「返回」（catch 分支）执行 returnBack()；编辑态且应答未带新 id 时直接 returnBack()。 → 结果：新增（params.id 为空）必定弹确认引导去课程内容页配置章节/课时；编辑态仅在应答带 data 时同样弹确认，应答不带 data 时直接 returnBack() 回退上一页；本页不会走到非 isPackage 分支的 returnBack + signUp 支付方式保存逻辑。 （`src/views/onlineTraining/trainingUpdate.vue#L892`, `src/views/onlineTraining/trainingUpdate.vue#L900-L919`）

### 返回上一页并关闭当前页签（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/onlineTraining/trainingUpdate.vue#L249`）
- **前置条件**：按钮常显，无 v-if / disabled 条件
  1. 条件：无条件 → 调用组件级 mixin src/common/mixin.js 中的 returnBack()（trainingUpdate 以 mixins: [mixin] 引入，不是全局 Vue.mixin）：先 this.$closeTagView()（main.js 第 55 行注入的 Vue.prototype.$closeTagView，实现在 src/common/index.js）关闭当前页签，再 this.$router.go(-1) 回退到上一页，通常即来源的 /column/continueEducationTraining 列表。 → 结果：页签被关闭且浏览器回退一页，回到继续教育课程列表。 （`src/common/mixin.js#L423-L426`, `src/main.js#L55`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__onlineTraining__trainingUpdate`（`src/views/onlineTraining/trainingUpdate.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__onlineTraining__trainingUpdate`：本页主体就是共享课程编辑组件 training-update（内部含 16 个接口调用），以 isPackage=true 隐藏常规培训相关表单项，并把保存接口切换为继续教育课程的 createCourse / updateCourse。（`src/views/column/continueEducation/continueEducationTrainingEdit.vue#L3`, `src/views/onlineTraining/trainingUpdate.vue#L864-L867`）
- **[vuex_write]** `Vuex:updateViewsTagTitle`：mounted 中 query.id 存在时 dispatch updateViewsTagTitle，把当前路由 path 对应的页签标题改为「编辑继续教育课程」。（`src/views/column/continueEducation/continueEducationTrainingEdit.vue#L24-L27`, `src/common/mixin.js#L520-L522`）
- **[storage_write]** `localStorage:version`：training-update 的 created 调用 initContentReference：localStorage 无 version 时请求 getChamberVersion 并把 res.data.releaseVersion 写回 localStorage 缓存，用于判断协会小程序版本是否达到「内容引用」门槛。（`src/views/onlineTraining/trainingUpdate.vue#L513-L523`）
- **[file_upload_cos]** `uploadRichTextContent`：保存时若课程描述非空且不是已有 COS 地址，fullTask.setCosUrl 会调用 uploadRichTextContent({ content }) 把富文本内容上传到 COS 再以地址提交。（`src/utils/fullInput.js#L88-L104`, `src/views/onlineTraining/trainingUpdate.vue#L869`）
- **[route_navigation]** `training__classes（/training/classes）`：保存成功后 isPackageAfter 的「去设置」按钮带 id 与 tit 跳转课程内容页；「返回」以及未返回新 id 的编辑态则走 returnBack 的 router.go(-1) 回退。（`src/views/onlineTraining/trainingUpdate.vue#L900-L919`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：在本页寻找「保存并上线」按钮 → 该按钮为 v-if="!isPackage"，而本页固定以 isPackage 渲染 training-update，故不出现；本页提交的 publishStatus 恒为 0（confirmUpdate(0)），无法在本页把继续教育课程直接发布上线。（`src/views/column/continueEducation/continueEducationTrainingEdit.vue#L3`, `src/views/onlineTraining/trainingUpdate.vue#L247-L248`）
- **边界/异常**：直接访问 /column/continueEducationTrainingEdit（URL 缺少 query.id） → mounted 中 if (id) 不成立，页签标题保持默认「添加继续教育培训」；training-update 的 created 也走 else 分支，不调用 courseDetail、不请求报名详情，按新增课程处理。（`src/views/column/continueEducation/continueEducationTrainingEdit.vue#L24-L27`, `src/views/onlineTraining/trainingUpdate.vue#L411-L423`）
- **边界/异常**：在 isPackage 模式下涉及内容引用（引用其它课程作为内容源） → 内容引用在本页整体失效：远程搜索入口 searchSourceCourses 首行 if (!this.contentReferenceEnabled || this.isPackage) return；保存后的引用建立分支也被 contentReferenceEnabled && !this.isPackage && !params.id && this.contentSourceId 拦掉，不会调用 referenceTrainingCourse。（`src/views/onlineTraining/trainingUpdate.vue#L534-L537`, `src/views/onlineTraining/trainingUpdate.vue#L877`）
- **边界/异常**：培训类型为继续教育（trainingType === 2）但未选学时年度 → confirmUpdate 在发请求前直接 warning('请选择学时年度！') 并 return；编辑态下 getDetail 会为缺年度的存量课程预填当前年度（defaultClassHourYear），以尽量避免进入该拦截分支。（`src/views/onlineTraining/trainingUpdate.vue#L814-L817`, `src/views/onlineTraining/trainingUpdate.vue#L483-L486`）
- **边界/异常**：考试条件类型为「至少获得学时」（examConditionType === 'hours'）但学时数为空或 <= 0 → confirmUpdate 提示「请输入有效的学时数！」并中止，不调用保存接口；其余两种条件类型会直接把 learnedLimit / needClassHours 置为固定组合后继续。（`src/views/onlineTraining/trainingUpdate.vue#L821-L837`）
- **边界/异常**：查看本页组件 name 声明 → 组件 name 写成 'continueEducationExamEdit'，与路由 name 'continueEducationTrainingEdit' 及路由标题「添加继续教育培训」都不一致；本路由 keepAlive=false 未启用缓存，故当前不会造成缓存错配，但按 name 检索或复用时会产生混淆。（`src/views/column/continueEducation/continueEducationTrainingEdit.vue#L12`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页 0 条 apiCalls，全部业务读写由共享组件 training-update 内部承担（该组件共 16 个接口调用点：课程详情 courseDetail、小程序版本 getChamberVersion、分类树 classificationTree、考试列表 examinationList、证书 certList、继续教育课程 createCourse / updateCourse、章节与权限管理等）；其中 isPackage 模式下部分调用点不会触发：getSignUpInfo 被 getSignUpDetail 首行 if (this.isPackage) return 拦下，报名配置 / 报名表单 / 课程管理权限三个 tab 因 v-if 条件不渲染、其内部请求因此不发出，常规培训 trainingCreate / trainingUpdate 与引用接口也按 isPackage 分支切换；其表单校验与章节管理细节未在本页入口切片范围内展开。（`src/views/column/continueEducation/continueEducationTrainingEdit.vue#L1-L5`, `src/views/onlineTraining/trainingUpdate.vue#L410-L427`）
- **[other]**（`refId=None`）：页面契约 matchedBackendRouteCount 为 0，故 backendAuthSummary 记为 null；真正受 Token 保护的调用发生在上一条所述的共享组件内部，鉴权由全局 Axios 从 getAuthorization() 注入 Authorization: Bearer 头并附加 MD5 签名完成。（`src/plugins/axios.js#L46-L76`）
