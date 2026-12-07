# `/training/trainingUpdate` — 在线培训 > 编辑课程

- **`pageId`**：`training__trainingUpdate` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/trainingUpdate.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3002-L3010`

## 一、页面概览

「编辑课程」页（/training/trainingUpdate，位于「在线培训 → 编辑课程」）是课程新增/编辑一体化表单页：主要入口是「在线培训」列表页行内操作列「编辑」按钮与顶部工具栏「添加课程」按钮 push 进入（前者带当前行 id 为编辑态、后者不带 id 为新增态），同类「继续教育课程编辑」页也会以 <training-update isPackage> 内嵌复用本组件。左侧菜单显隐由后端 res.path 经 permission.js 第 42–44 行动态重算，路由直达只校验登录态且无 adminPerm 拦截。首屏串行拉取课程详情后并发拉取报名配置、培训分类树、考试列表与证书列表，并按协会小程序版本决定是否显示「课程内容引用」；页面以 6 个页签组织课程配置/课程简介/章节配置/报名配置/报名表单/课程管理权限，写操作覆盖章节增删改、课程内容引用与取消引用、课程保存/保存并上线（候选内容源按课程名远程搜索），并跳转 training__trainingExamEdit 维护课程考试、跳转 cert__certList 维护证书。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「在线培训 → 编辑课程」对应本路由；实际业务入口全部在「在线培训」列表页 training__training：行内操作列「编辑」按钮执行 update(scope.row)（src/views/onlineTraining/training.vue#L106），顶部工具栏「添加课程」按钮执行 update()（#L20，不传行参数），两者共用 update(row = {}) 里的 push { path: '/training/trainingUpdate', query: row.id ? { id: row.id } : {} }（#L408-L414）——「添加课程」位于顶部工具栏，行内操作列进入编辑态的入口是「编辑」（该列另有报名列表/课程内容/考试结果等按钮）。此外「继续教育课程编辑」页以 <training-update isPackage> 内嵌复用本组件（src/views/column/continueEducation/continueEducationTrainingEdit.vue#L3）。
- **URL 参数**：id=课程 ID，取自 this.$route.query.id 并赋给 this.id（src/views/onlineTraining/trainingUpdate.vue#L411-L412）：有值时进入编辑态（拉课程详情与报名配置、显示「报名表单」页签、章节子组件带 courseId 发请求）；无值时进入新增态（只拉分类树/考试/证书，保存走创建接口，章节改动只留本地 this.sections）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/trainingUpdate`） · 静态隐藏：`True`
- 静态路由声明了 meta.hidden: true，同时没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内；因此其左侧菜单状态不是静态常量：permission.js 第 42–44 行在 adminPerm 为空时按后端返回的角色路径重算 child.meta.hidden = !checkPathExistence(role, '/training', '/training/trainingUpdate')（父级实参是 route[i].path 即 '/training'，目标实参是 menuPath(route[i], child) 拼出的全路径，而非裸 'trainingUpdate'）——后端返回 /training/trainingUpdate 时该菜单项在左侧导航可见，未返回时隐藏
- 上述重算只决定左侧导航是否展示该入口，不参与任何请求级或页面内的权限判断

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList（仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，进入前必须已登录：getShId()、getAdminId()、getAuthorization() 任一缺失即 next({ path: '/login' })
- 登录后动态路由通过 router.addRoutes 全量注册；beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 adminPerm，因此后端是否下发该菜单路径都不影响已登录用户从地址栏直达本页

### 2.3 页内控件门控（`uiElementGuards`）
- 整组「课程配置」项受 v-if="!isPackage" 控制：培训分类、培训类型、课程考试、报名证书/获得证书区块、截止时间、正式考试条件、以及「保存并上线」按钮；本路由由 router 直接挂载不传 isPackage（prop 默认 false），故这些项在路由访问下恒显示，仅在被继续教育页内嵌 isPackage 时隐藏
- 「学时年度」仅在 v-if="!isPackage && formObj.trainingType === 2"（继续教育）时出现，并带 class="required"
- 「自动发证条件」仅在 hasAwardCert（computed：!XhyUtils.isIdEmpty(this.formObj.certId)）成立时渲染；其下拉第 3 项 value=2「考试通过后自动颁发」仅在 hasCourseExam（examinationId 非空且 !== '__add_exam__'）成立时追加
- 「课程内容引用」表单项受 v-if="contentReferenceEnabled && !isPackage" 控制，contentReferenceEnabled 由 initContentReference 按协会小程序版本是否 >= '5.10.0' 计算
- 「报名表单」页签仅 v-if="!isPackage && id"（新建课程不显示）；「报名配置」「课程管理权限」页签仅 v-if="!isPackage"
- 底部按钮：「保存并上线」v-if="!isPackage"；「保存」v-if="formObj.publishStatus === 0"；两者均带 v-prevent-re-click 防重复点击，「返 回」无守卫
- 「章节配置」页签顶部同步提示 v-if="formObj.contentSourceTitle || formObj.refCount > 0"，按引用/被引用状态拼接不同 alert 文案
- 「正式考试条件」选择 hours 时才渲染学时数字输入框 v-if="examConditionType === 'hours'"，并限制 :min="1" :max="totalHours"
- 课程配图预览 el-image 仅 v-if="formObj.thumbImg" 时渲染
- 课程管理权限子组件中，创建人输入框恒定 :disabled="true"；「课程创建人」表单项仅 v-if="mangeObj.aId"（本页传入 { aId: id }，新增课程无 id 时不显示）；管理人下拉选项 :disabled="item.username === training.createUsername"，且列表按 isAdmin * 1 < 3 过滤

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：18 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 20 处前端调用点全部命中后端契约（对应 18 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 getLocal('version') 为空（登录后未写入协会小程序版本号）时才会真正发包；已有缓存时本步不发请求 → created 中先执行 initContentReference()（未加 await，与后续请求并发）：读取本地版本号，缺失时调用 getChamberVersion({ shId }) 拉取 /admin/chamber/version，取 res.data.releaseVersion 并 setLocal('version', version)；最后用 isMinaVersionAtLeast(version, MINA_MIN_VERSION_FOR_REFERENCE) 与 '5.10.0' 逐段数字比较，写入 this.contentReferenceEnabled。（覆盖 `callId`: training__trainingUpdate__c008__getChamberVersion）；结果：确定「课程内容引用」入口是否渲染：版本号取不到或低于 5.10.0 时 contentReferenceEnabled 保持 false，表单项与远程搜索均不出现，且 searchSourceCourses / handleReferenceChange 首行会再兜底 return。 （证据：`src/views/onlineTraining/trainingUpdate.vue#L410-L416`, `src/views/onlineTraining/trainingUpdate.vue#L513-L523`, `src/views/onlineTraining/trainingUpdate.vue#L276-L293`）
2. **[created]** 条件：仅在 this.$route.query.id 存在（编辑态）时；本步带 await，后续报名配置请求要等它返回 → 调用 getDetail()：await courseDetail({ courseId: this.id, shId: this.$getShId() })，errno !== 0 时 warning 提示并提前 return；否则用 fullTask.getHtmlStr(res.description) 把简介 HTML 从 COS 还原，再按 formObj 的键逐项回填（含 tagId/tagIdList 经 parseTagIdList 解析、classHourYear 强制字符串、adminUserList 空数组兜底等），并补齐 publishStatus/publishTime/examinationId/contentSourceTitle/refCount/contentSourceId、totalHours，最后 setExamConditionType() 由 learnedLimit 与 needClassHours 反推 examConditionType。（覆盖 `callId`: training__trainingUpdate__c007__courseDetail）；结果：课程配置各字段回显（课程名、发布时间、配图、简介、培训分类、培训类型与学时年度、考试、证书、截止时间、考试条件开关等），并得到 totalHours 作为考试学时输入上限；随后 created 中紧接着 setExamProxy() 把 formObj 换成 Proxy。 （证据：`src/views/onlineTraining/trainingUpdate.vue#L417-L423`, `src/views/onlineTraining/trainingUpdate.vue#L456-L507`, `src/views/onlineTraining/trainingUpdate.vue#L759-L772`）
3. **[created]** 条件：仅在 query.id 存在且上一步 getDetail 的 await 返回后；getSignUpDetail 内部再判断 this.isPackage 为 true 时直接 return 不发请求 → 调用 getSignUpDetail(id)：getSignUpInfo({ shId, subjectId: id, type: 2 }) 拉取该课程的报名配置，回填 openDiscount / openOfferDiscount / formObj.certId / needCertId / trainingSuId，并按 res.certAwardCondition（为空时按 hasCourseExam ? 2 : 1 兜底）计算 certAwardCondition；若没有关联考试而结果为 2 则回落为 1。（覆盖 `callId`: training__trainingUpdate__c006__getSignUpInfo）；结果：会员折扣/任职折扣开关、报名所需证书、获得证书与自动发证条件按服务端配置回显，trainingSuId 作为后续「添加课程考试」跳转时携带的报名配置 id；errno !== 0 时 warning 提示 errmsg。 （证据：`src/views/onlineTraining/trainingUpdate.vue#L417-L423`, `src/views/onlineTraining/trainingUpdate.vue#L433-L454`）
4. **[created]** 条件：无条件（在 getDetail 的 await 之后连续发起，与后续两步异步并发、互不等待） → 调用 getTagList()：classificationTree({ shId, type: 6 }) 拉取培训分类树，res.errno === 0 时用 normalizeTagTree 递归把空的 childTags 数组改成 undefined（避免 el-cascader 把叶子误判成父节点），否则 warning 提示 errmsg。（覆盖 `callId`: training__trainingUpdate__c020__classificationTree）；结果：tagList 作为「培训分类」级联选择器的 options（多选、checkStrictly、只允许选叶子），同时被 isParentTagWithChildren 用于提交前的一级分类合法性校验。 （证据：`src/views/onlineTraining/trainingUpdate.vue#L424`, `src/views/onlineTraining/trainingUpdate.vue#L963-L976`, `src/views/onlineTraining/trainingUpdate.vue#L1013-L1022`）
5. **[created]** 条件：无条件（调用即发请求，不 await 上一步；与证书列表请求并发） → 调用 getQuestionList()：examinationList({ page: 1, size: 1000000, shId, type: 4 }) 一次性取全量课程考试（type 4），写入 questionList；随后执行 checkNewTrainingExam()，读 sessionStorage.getItem('newTrainingExamId')，命中则 removeItem，并且仅当该考试存在于本次列表中时把 formObj.examinationId 自动设为该 id。（覆盖 `callId`: training__trainingUpdate__c013__examinationList）；结果：「课程考试」下拉填充全量考试选项；从考试新增页返回时若带 newTrainingExamId，则自动选中刚创建的考试（注意：setExamProxy 机制会让这次赋值走一次关联考试确认提示）。 （证据：`src/views/onlineTraining/trainingUpdate.vue#L425`, `src/views/onlineTraining/trainingUpdate.vue#L665-L680`, `src/views/onlineTraining/trainingUpdate.vue#L683-L693`）
6. **[created]** 条件：无条件（与上一步并发发起） → 调用 getCertList()：certList({ shId }) 拉取证书列表，用 filter(item => item.templateId !== -1) 保留非会员证书、剔除 templateId === -1 的会员证书，再按 type === 2 / type === 1 分别组装成「个人证书」「单位证书」两个二级级联分组。（覆盖 `callId`: training__trainingUpdate__c014__certList）；结果：「报名证书」与「获得证书」两个 el-cascader 的选项就绪（:props="{emitPath: false}"，选中即证书 id）；errno !== 0 时 warning 提示 errmsg。 （证据：`src/views/onlineTraining/trainingUpdate.vue#L426`, `src/views/onlineTraining/trainingUpdate.vue#L720-L746`, `src/views/onlineTraining/trainingUpdate.vue#L83-L124`）

## 四、用户核心交互流

### 进入「章节配置」页签加载章节列表（`flow_open_section_tab`）
- **触发入口**：`「章节配置」页签（章节列表）` / `el-tabs v-model="activeTab" 下 <section-list ref="sectionList" :courseId="id" :refCount="formObj.refCount"> 挂载，子组件 created 触发 getSectionList`（`src/views/onlineTraining/trainingUpdate.vue#L195-L205`, `src/views/onlineTraining/components/sectionList.vue#L106-L108`）
- **前置条件**：「章节配置」页签本身没有 v-if，编辑态与新增态都存在；但子组件 this.courseId（即路由 query.id）为空时 getSectionList 首行直接 return，不发请求
  1. 条件：仅在 this.courseId 非空时 → section-list 的 created 钩子调用 getSectionList()，经 getSectionList({ courseId: this.courseId }) 发起 GET /admin/training/sections。（`callId`: training__trainingUpdate__c001__getSectionList） → 结果：res.errno === 0 时把 res.data 写入章节表格 list（标题/配图/简介/序号/操作列），否则 warning 提示 res.errmsg；新建课程不发请求，表格为空。 （`src/views/onlineTraining/components/sectionList.vue#L111-L116`, `src/views/onlineTraining/components/sectionList.vue#L8-L32`）

### 新增课程章节（`flow_add_section`）
- **触发入口**：`「添加」按钮` / `@click="add"`（`src/views/onlineTraining/components/sectionList.vue#L5`）
- **前置条件**：位于「章节配置」页签；点「确 定」时 section.title 与 section.thumbImg 必须非空，否则分别 warning「请输入章节标题」「请上传章节配图」并中止；该内容被其它课程引用（refCount * 1 > 0）且已存在 courseId 时，新增前需通过 confirmSyncSection('添加') 的二次确认
  1. 条件：无条件 → add() 把 section 重置为空的 { title, thumbImg, description }、editIndex = ''，并置 vis = true 打开「章节设置」弹窗。 → 结果：弹窗以新增模式打开（标题/配图/简介三项空白）。 （`src/views/onlineTraining/components/sectionList.vue#L125-L133`, `src/views/onlineTraining/components/sectionList.vue#L34-L58`）
  2. 条件：仅在点击弹窗内「选择图片」时 → _choosePic() 置 chooseObj.vis = true 唤起图片选择组件 choose-pic（:chooseObj、:type="{ large: 'training', small: 'section' }"、chooseType="editor"）；选择成功回调 chooseSuccess(item) 把地址写入 section.thumbImg。 → 结果：章节配图地址回填，「章节设置」弹窗内 80x40 的 el-image 预览随之显示（其内部相册/文件接口由 choose-pic 组件自行发起）。 （`src/views/onlineTraining/components/sectionList.vue#L40-L48`, `src/views/onlineTraining/components/sectionList.vue#L60-L61`, `src/views/onlineTraining/components/sectionList.vue#L118-L123`）
  3. 条件：仅在标题与配图都已填写时（否则第 174–176 行校验直接 return） → submit() 先做必填校验，再 await confirmSyncSection('添加') 决定是否继续（无 courseId 或 refCount 不为正时直接返回 true），随后按 editIndex === '' 调 addSubmit()，并在同一同步批次执行 this.$emit('changeSections', this.list) 通知父组件。 → 结果：新增被放行并通知父组件；若同步确认被取消则整个提交流程终止、弹窗保持打开。注意 addSubmit() 未被 await，$emit('changeSections') 在请求返回前就已触发。 （`src/views/onlineTraining/components/sectionList.vue#L174-L188`, `src/views/onlineTraining/components/sectionList.vue#L139-L148`, `src/views/onlineTraining/trainingUpdate.vue#L430-L432`）
  4. 条件：仅在 this.courseId 非空时走接口分支；courseId 为空时只更新本地列表 → addSubmit() 调用 addSection({ ...this.section, courseId: this.courseId })，按 res.errno 弹成功/警告；成功后重新调用 getSectionList() 刷新列表并置 vis = false 关闭弹窗。（`callId`: training__trainingUpdate__c003__addSection） → 结果：章节落库并回显在列表中；errno !== 0 时提示 errmsg 且不刷新、不关窗。新建课程（无 courseId）时改为 this.list.push(this.section) 后关窗。 （`src/views/onlineTraining/components/sectionList.vue#L190-L200`）

### 编辑课程章节（`flow_edit_section`）
- **触发入口**：`章节行操作列「编辑」按钮` / `@click="update(row, $index)"`（`src/views/onlineTraining/components/sectionList.vue#L26-L31`）
- **前置条件**：章节列表已加载出具体行；点「确 定」时标题与配图仍须非空；被其它课程引用（refCount 为正）时，编辑前需通过 confirmSyncSection('修改') 的二次确认
  1. 条件：无条件 → update(row, index) 把当前行的 title/thumbImg/description/id 拷入 section，记录 editIndex = index 并打开「章节设置」弹窗。 → 结果：弹窗以编辑模式打开并回显该章节内容（id 一并带入，用于提交更新）。 （`src/views/onlineTraining/components/sectionList.vue#L163-L172`）
  2. 条件：仅在标题与配图校验通过、且 confirmSyncSection('修改') 未被取消时 → submit() 走 editIndex !== '' 分支调用 editSubmit()，并同步 $emit('changeSections', this.list)。 → 结果：进入更新提交；同步确认被取消则弹窗保持打开、不调接口。 （`src/views/onlineTraining/components/sectionList.vue#L174-L188`）
  3. 条件：仅在 this.courseId 非空时调接口；无 courseId 时只替换本地行 → editSubmit() 调用 updateSection({ ...this.section, courseId: this.courseId })，按 res.errno 弹成功/警告；随后 this.list.splice(this.editIndex, 1, this.section) 替换该行并置 vis = false。（`callId`: training__trainingUpdate__c004__updateSection） → 结果：章节修改落库并原地刷新表格行；errno !== 0 时提示 errmsg 且提前 return（不替换、不关窗）。 （`src/views/onlineTraining/components/sectionList.vue#L202-L210`）

### 删除课程章节（`flow_delete_section`）
- **触发入口**：`章节行操作列「删除」按钮` / `@click="del(row, $index)"`（`src/views/onlineTraining/components/sectionList.vue#L26-L31`）
- **前置条件**：章节行已存在；被其它课程引用（this.courseId 非空且 refCount * 1 > 0）时，先弹同步确认；否则该确认直接放行
  1. 条件：仅在 this.courseId 非空且 this.refCount * 1 > 0 时真正弹窗；不满足时 confirmSyncSection 直接 resolve(true) → await confirmSyncSection('删除') 弹出「该内容被 N 门课程引用，删除章节会同步到全部引用课程，是否继续？」，取消则 del() 立即 return。 → 结果：确认后才继续删除；取消则什么都不发生。 （`src/views/onlineTraining/components/sectionList.vue#L139-L148`, `src/views/onlineTraining/components/sectionList.vue#L150-L153`）
  2. 条件：无条件（同步确认已通过） → await this.$confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示') 做第二次确认。 → 结果：点「确定」继续；该 await 未包 try/catch，点「取消」会产生未捕获的 Promise 拒绝并中断本次删除（详见边界说明）。 （`src/views/onlineTraining/components/sectionList.vue#L150-L154`）
  3. 条件：仅在 this.courseId 非空时调接口；无 courseId 时仅删本地行 → deleteSection({ sectionId: row.id })，按 res.errno 弹成功/警告，errno !== 0 时提前 return。（`callId`: training__trainingUpdate__c002__deleteSection） → 结果：章节在后端删除，接口失败时保留该行并提示 errmsg。 （`src/views/onlineTraining/components/sectionList.vue#L155-L159`）
  4. 条件：仅在接口未失败（或无需调接口）时 → this.list.splice(index, 1) 从表格数据中移除该行；本方法不触发 changeSections 事件。 → 结果：表格即时少一行；父组件 this.sections 只在 submit() 提交时才会被 sync 更新。 （`src/views/onlineTraining/components/sectionList.vue#L156-L161`, `src/views/onlineTraining/components/sectionList.vue#L187`）

### 配置课程独立管理权限与课程管理人（`flow_course_admin_permission`）
- **触发入口**：`「课程管理权限」页签 / 「课程独立管理」开关` / `el-tabs 页签 <training-mange :training="formObj" :mangeObj="{ aId: id }"> 挂载 + el-switch v-model="training.independentManage"`（`src/views/onlineTraining/trainingUpdate.vue#L240-L242`, `src/views/onlineTraining/trainingManage.vue#L13-L18`）
- **前置条件**：页签受 v-if="!isPackage" 控制，本路由下显示；折叠面板标题行的 @click.stop="() => {}" 是空操作，仅用于阻止点击标题文字时触发折叠，本身没有业务行为
  1. 条件：无条件（子组件 created 即发起，与 training.independentManage 是否为 true 无关） → training-mange 的 created 调用 getAdminList()，以 getUserAdminList({ shId }) 拉取管理人候选，并过滤 item.isAdmin * 1 < 3 后写入 allocateAdminList。（`callId`: training__trainingUpdate__c005__getUserAdminList） → 结果：「课程管理人」多选下拉获得候选管理员（源数据为空时列表为空），课程创建人同名选项被 :disabled="item.username === training.createUsername" 置灰。 （`src/views/onlineTraining/trainingManage.vue#L84-L95`, `src/views/onlineTraining/trainingManage.vue#L27-L43`）
  2. 条件：仅在「课程独立管理」开关打开后该配置才生效（页面提示文案 1） → 勾选「课程管理人」多选（v-model="training.adminUserList"，default-first-option filterable multiple）；「课程创建人」只读展示 v-if="mangeObj.aId" 且 :disabled="true"。 → 结果：formObj.independentManage 与 formObj.adminUserList 被改写，随保存一起提交。 （`src/views/onlineTraining/trainingManage.vue#L21-L34`）
  3. 条件：仅在 params.independentManage && !params.createUsername && !params.adminUserList.length 同时成立时 → 保存流程中拦截，warning「开启活动独立管理，请设置课程管理人！」并中止提交。 → 结果：未选管理人的独立管理配置不会提交。 （`src/views/onlineTraining/trainingUpdate.vue#L856-L858`）

### 选择/切换课程考试并联动自动发证条件（`flow_select_exam`）
- **触发入口**：`「课程考试」下拉（请选择考试）` / `el-select v-model="formObj.examinationId"，写入被 setExamProxy 的 Proxy set 拦截器接管`（`src/views/onlineTraining/trainingUpdate.vue#L65-L81`, `src/views/onlineTraining/trainingUpdate.vue#L940-L962`）
- **前置条件**：setExamProxy() 已把 formObj 换成 Proxy（编辑态在 getDetail 之后执行、新增态在 created 中直接执行）；下拉里额外有一条 value="__add_exam__" 且 disabled 的「添加课程考试」选项，仅用于承载跳转按钮
  1. 条件：仅在写入 formObj.examinationId 时（其它字段直接透传，不受拦截） → Proxy 的 set 拦截触发 updateExamWarn()，弹出 dangerouslyUseHTMLString 的确认框，提示「1.关联考试取消后，考试结果会消失…2.更改之前的考试结果会消失…」。 → 结果：每次选择/清空考试都先弹确认，防止误改已有关联考试。 （`src/views/onlineTraining/trainingUpdate.vue#L922-L938`, `src/views/onlineTraining/trainingUpdate.vue#L940-L945`）
  2. 条件：仅在确认框点「确定」时（resolve(1) 才写入 obj[prop]） → 写入新的 examinationId，并按新旧值联动自动发证条件：本次从未关联变为有关联且 !this.id && !this.certAwardConditionTouched 时把 certAwardCondition 置 2（考试通过后自动颁发）；原有值从有关联被清空且 certAwardCondition === 2 时回落为 1。 → 结果：考试选择生效，「自动发证条件」的选项集合（hasCourseExam 决定是否出现 value=2）与当前值同步更新。 （`src/views/onlineTraining/trainingUpdate.vue#L946-L955`, `src/views/onlineTraining/trainingUpdate.vue#L326-L342`）
  3. 条件：仅在确认框点「取消」时（callback 收到非 confirm 动作，resolve(0)） → 不执行 obj[prop] = value，本次赋值被丢弃。 → 结果：下拉仍显示原考试；但 el-select 的 v-model 视图刷新依赖下一次数据变更，用户可能看到下拉短暂的旧值/新值不一致。 （`src/views/onlineTraining/trainingUpdate.vue#L930-L936`, `src/views/onlineTraining/trainingUpdate.vue#L944-L946`）

### 跳转课程考试编辑页（添加课程考试 / 去编辑）（`flow_goto_exam_edit`）
- **触发入口**：`「添加课程考试」/「去编辑」` / `@click.stop="addExam()" / @click="goExam()"`（`src/views/onlineTraining/trainingUpdate.vue#L65-L81`）
- **前置条件**：整个「课程考试」表单项受 v-if="!isPackage" 控制；「去编辑」在未选考试时会先 warning「请选择考试！」并中止
  1. 条件：仅在点击「添加课程考试」时 → addExam() 执行 $router.push({ path: '/training/trainingExamEdit', query: this.trainingSuId ? { trainingSuId: this.trainingSuId } : {} })。 → 结果：进入课程考试新增页；若已有报名配置 id（trainingSuId）则一并携带，便于返回后关联。 （`src/views/onlineTraining/trainingUpdate.vue#L695-L700`）
  2. 条件：仅在 formObj.examinationId 非空时 → goExam() 组装 query = { id: formObj.examinationId }，trainingSuId 存在时追加 query.trainingSuId，再 push 到 /training/trainingExamEdit。 → 结果：进入该考试的编辑页；返回本页且考试新增页写了 sessionStorage.newTrainingExamId 时，本页 getQuestionList 之后会自动选中该考试。 （`src/views/onlineTraining/trainingUpdate.vue#L702-L712`, `src/views/onlineTraining/trainingUpdate.vue#L683-L693`）

### 跳转证书列表维护页（`flow_goto_cert_list`）
- **触发入口**：`「报名证书」「获得证书」两处的「去设置」按钮` / `@click="goCert()"`（`src/views/onlineTraining/trainingUpdate.vue#L95`, `src/views/onlineTraining/trainingUpdate.vue#L109`）
- **前置条件**：两处按钮同处 v-if="!isPackage" 的证书区块内，本路由下可见
  1. 条件：无条件 → goCert() 执行 $router.push({ path: '/cert/certList' }) 打开证书管理列表页去新建/维护证书模板。 → 结果：离开本页进入证书列表；返回时本页会被重建：Home.vue 的 keep-alive 段已注释、router-view 以 $route.name 作 key（本路由 keepAlive=false，换路由即换 key），返回后 created 重新执行、getCertList 重新请求，因此刚维护的证书无需额外操作就会出现在下拉中。 （`src/views/onlineTraining/trainingUpdate.vue#L714-L718`, `src/views/onlineTraining/trainingUpdate.vue#L720-L746`, `src/views/Home.vue#L183-L186`）

### 远程搜索课程内容引用并建立/取消引用（`flow_content_reference`）
- **触发入口**：`「课程内容引用」下拉（输入课程名称搜索）` / `:remote-method="handleSourceCourseSearch" + @change="handleReferenceChange"`（`src/views/onlineTraining/trainingUpdate.vue#L165-L185`）
- **前置条件**：表单项 v-if="contentReferenceEnabled && !isPackage"：仅当协会小程序版本 >= 5.10.0 且非继续教育内嵌模式时可见；已有课程（this.id 存在）才会真正调引用/取消引用接口；新建课程仅记录选择并在保存成功后建立引用
  1. 条件：仅在 contentReferenceEnabled 为 true 且关键词 trim 后非空时；关键词为空时只把当前选中项放回下拉、不发请求 → 输入课程名触发 handleSourceCourseSearch(keyword)，经 debounce(…, 400) 后执行 searchSourceCourses：await trainingList({ shId, page: 1, size: 20, title }) 远程搜索同协会课程；结果过滤掉自身（String(item.id) !== String(this.id)）与本身已是引用方的课程（XhyUtils.isIdEmpty(item.contentSourceId)），再 mergeSelectedSourceCourse 合并当前选中项。（`callId`: training__trainingUpdate__c009__trainingList） → 结果：sourceCourseOptions 填充最多 20 条候选并置 sourceCourseSearched = true（占位文案从「输入课程名称搜索」切换为「未找到匹配的课程」）；errno !== 0 时 warning 提示。 （`src/views/onlineTraining/trainingUpdate.vue#L526-L556`, `src/views/onlineTraining/trainingUpdate.vue#L167-L174`）
  2. 条件：仅在选中某门课程（value 非空）且 this.id 存在时 → 先 await $confirm('引用后内容与源课程共用，修改会同步到所有引用课程，是否继续？')，确认后调用 referenceTrainingCourse({ courseId: this.id, sourceCourseId: value })。（`callId`: training__trainingUpdate__c010__referenceTrainingCourse） → 结果：errno === 0 时提示「操作成功」并把 originalContentSourceId 前移；请求抛错或 errno !== 0 时 warning（「操作失败，请稍后重试」/res.errmsg）并把 contentSourceId 回滚到 previous；用户取消确认同样回滚。 （`src/views/onlineTraining/trainingUpdate.vue#L614-L641`）
  3. 条件：仅在清空下拉（value 为空）且 this.id 存在时 → 先 await $confirm('取消引用后本课程章节/课时将为空，是否继续？')，确认后调用 unreferenceTrainingCourse({ courseId: this.id })。（`callId`: training__trainingUpdate__c011__unreferenceTrainingCourse） → 结果：取消引用成功则提示「操作成功」；已有报名学员等业务拒绝由后端返回，前端按 res.errmsg 警告并回滚下拉。 （`src/views/onlineTraining/trainingUpdate.vue#L614-L641`, `src/views/onlineTraining/trainingUpdate.vue#L176-L185`）
  4. 条件：仅在引用/取消引用接口返回 errno === 0 之后 → 调用 refreshReferenceInfo() 重新拉课程详情（courseDetail({ courseId, shId })），回填 contentSourceTitle、refCount、originalContentSourceId、sourceCourseOptions 与 totalHours，并执行 this.$refs.sectionList?.getSectionList?.() 刷新章节列表。（`callId`: training__trainingUpdate__c012__courseDetail） → 结果：章节同步提示与总学时按新内容刷新；刷新过程抛错被 try/catch 吞掉，只保留已生效的选择不回滚。 （`src/views/onlineTraining/trainingUpdate.vue#L643-L663`）

### 保存并上线 / 保存课程（`flow_save_course`）
- **触发入口**：`「保存并上线」/「保存」` / `@click="confirmUpdate(1)" / @click="confirmUpdate(0)"`（`src/views/onlineTraining/trainingUpdate.vue#L246-L250`）
- **前置条件**：「保存并上线」仅 v-if="!isPackage" 时渲染；「保存」仅 v-if="formObj.publishStatus === 0" 时渲染（已上线课程只剩上线按钮）；两个按钮均带 v-prevent-re-click，点击后短时内不可重复提交；非 isPackage 时须通过「报名配置」组件自身的 getSignUpData() 校验，返回 -1 即中止
  1. 条件：无条件 → 组装 params = { ...formObj, shId, publishStatus }，先归一培训分类：tagIdList 为空时 params.tagId = 0；非空时若非 isPackage 且命中 tagIdList.some(id => isParentTagWithChildren(id)) 则 warning「该培训分类下已有子分类，请选择二级分类」并 return，否则 params.tagId = tagIdList.join(',')；随后 delete params.tagIdList，并把 params.trainingType 归一为 Number(...) || 1。 → 结果：得到合法 tagId CSV 与培训类型；一级分类不合法时整次提交中止。 （`src/views/onlineTraining/trainingUpdate.vue#L793-L813`, `src/views/onlineTraining/trainingUpdate.vue#L1006-L1010`）
  2. 条件：仅在 params.trainingType === 2（继续教育）时必须已有 classHourYear；examConditionType 三态归一 → 继续教育无学时年度则 warning「请选择学时年度！」并 return，否则 classHourYear 转 Number（常规培训一律置 null）；按 examConditionType 设置 learnedLimit / needClassHours：unlimited → false/0，required → true/0，hours → true 且 needClassHours 为空或 <= 0 时 warning「请输入有效的学时数！」并 return。 → 结果：考试条件三元组与学时年度按前端规则落参数，非法组合不会提交。 （`src/views/onlineTraining/trainingUpdate.vue#L815-L837`）
  3. 条件：仅在 !isPackage 时 → 取 this.$refs.signUp?.getSignUpData() || -1（getSignUpData 不是本页方法，由共享组件 sign-up-set 定义在 src/components/xhySignUp/signUpSet.vue#L114-L134，本页 L840 只持有其 ref 并调用），等于 -1 直接 return；否则取出 signUpInfo/feeList，把 openDiscount、openOfferDiscount、needCertId（空则 0）、certAwardCondition 合并进 params.signUpInfo，新建课程再挂 params.feeList = feeList。之后继续校验：标题为空 warning「请输入课程名称！」、配图为空 warning「请上传课程配图！」、开启独立管理但无管理人 warning（见上一条流），最后把空 certId/examinationId 置 0，新建课程带上 params.sections = this.sections。 → 结果：报名配置随课程一起提交；任一前置校验失败即中止，不产生半成品课程。 （`src/views/onlineTraining/trainingUpdate.vue#L839-L862`, `src/components/xhySignUp/signUpSet.vue#L114-L134`）
  4. 条件：无条件（前置校验全部通过后） → 先按 params.id 与 isPackage 动态选出 api：有 id 用 trainingUpdate（isPackage 时用 continueEducationUpdateCourse），无 id 用 trainingCreate（isPackage 时 continueEducationCreateCourse）；再把 params.description 经 fullTask.setCosUrl 转存 COS，最后 await api(params)。（`callId`: training__trainingUpdate__c015__continueEducationCreateCourse, training__trainingUpdate__c016__continueEducationUpdateCourse, training__trainingUpdate__c017__trainingCreate, training__trainingUpdate__c018__trainingUpdate） → 结果：按 res.errno 弹出 res.errmsg（成功 success / 失败 warning），errno !== 0 时直接 return，不再执行后续引用与返回逻辑。 （`src/views/onlineTraining/trainingUpdate.vue#L864-L873`, `src/api/training.js#L3-L5`, `src/api/training.js#L24-L26`）
  5. 条件：仅在 contentReferenceEnabled && !isPackage && !params.id && this.contentSourceId 同时成立时（新建课程 + 已选内容源） → 用保存返回的新课程 id 调 referenceTrainingCourse({ courseId: newCourseId, sourceCourseId: this.contentSourceId })；接口未返回 id 时以 { errno: -1, errmsg: '未返回课程 id' } 兜底。（`callId`: training__trainingUpdate__c019__referenceTrainingCourse） → 结果：引用建立成功则静默继续；失败只 warning「课程已保存，但内容引用建立失败：…」，不阻断后续返回，避免用户误以为课程没保存。 （`src/views/onlineTraining/trainingUpdate.vue#L875-L890`）
  6. 条件：仅在 this.isPackage 为 true 时（本路由由 router 挂载时不传该 prop，故本路由下不可达，仅继续教育内嵌场景生效） → 走 isPackageAfter(res, params)：res.data 存在或本次非编辑时弹 $confirm「添加成功！去设置课程内容吗？」，「去设置」push /training/classes 并带 query.id 与 query.tit，「返回」则 returnBack()。 → 结果：跳转继续教育课程内容编辑页（training__classes）或关闭页签回退上一页。 （`src/views/onlineTraining/trainingUpdate.vue#L892`, `src/views/onlineTraining/trainingUpdate.vue#L900-L920`）
  7. 条件：仅在 this.isPackage 为 false 时 → 调用 this.$refs.signUp?.savePaySetting(res?.data || params.id || '') 发起报名/支付设置保存：sign-up-set 的同名方法只同步转调 paySet 的 async savePaySetting、不返回 Promise，本页也未 await，属并发发起；随后立即 returnBack()。 → 结果：支付/报名设置的保存请求已发起但不等返回结果，当前页签关闭并回到「在线培训」列表页。 （`src/views/onlineTraining/trainingUpdate.vue#L894-L896`, `src/components/xhySignUp/signUpSet.vue#L135-L137`）

### 返回上一页并关闭当前页签（`flow_return_back`）
- **触发入口**：`「返 回」` / `@click="returnBack"`（`src/views/onlineTraining/trainingUpdate.vue#L249`）
- **前置条件**：按钮无 v-if 守卫，任何状态下都可点击（未保存的改动不会二次确认，直接丢弃）
  1. 条件：无条件 → 调用混入方法 returnBack()：先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 回退浏览器历史。 → 结果：顶部页签被关闭并返回上一页（通常是「在线培训」课程列表）；保存成功后 confirmUpdate 也会自动走同一方法。 （`src/common/mixin.js#L422-L426`, `src/views/onlineTraining/trainingUpdate.vue#L896`）

### 课程配置项联动校验（培训分类/培训类型/考试条件/发证条件）（`flow_form_linkage`）
- **触发入口**：`培训分类级联 / 培训类型单选 / 正式考试条件下拉 / 自动发证条件下拉` / `@change="handleTagIdChange" / @change="handleTrainingTypeChange" / @change="handleExamConditionChange" / @change="certAwardConditionTouched = true"`（`src/views/onlineTraining/trainingUpdate.vue#L19-L28`, `src/views/onlineTraining/trainingUpdate.vue#L49-L55`, `src/views/onlineTraining/trainingUpdate.vue#L132-L148`）
- **前置条件**：前三项均在 v-if="!isPackage" 的容器内；「自动发证条件」还额外要求 hasAwardCert 成立（已选「获得证书」）
  1. 条件：仅在多选结果中剔除了「有子分类的一级分类」时提示；无剔除时静默返回 → handleTagIdChange(list) 用 isParentTagWithChildren 过滤掉一级分类，若有剔除则 warning「该培训分类下已有子分类，请选择二级分类」，并在 $nextTick 把过滤后的 validList 回写 formObj.tagIdList。 → 结果：父级分类不会留在 tagIdList 中，级联选择器回显被纠正为二级分类；提交时还有一道同样规则的拦截。 （`src/views/onlineTraining/trainingUpdate.vue#L995-L1010`, `src/views/onlineTraining/trainingUpdate.vue#L314-L325`）
  2. 条件：仅在 !isPackage 时（培训类型单选可见） → handleTrainingTypeChange(val)：Number(val) !== 2 时清空 classHourYear 并返回；切到继续教育且 classHourYear 为空时用 defaultClassHourYear()（String(new Date().getFullYear())）补当前年度。 → 结果：常规培训不携带学时年度、继续教育默认当年且「学时年度」表单项随 v-if 出现为必填。 （`src/views/onlineTraining/trainingUpdate.vue#L576-L592`, `src/views/onlineTraining/trainingUpdate.vue#L49-L63`）
  3. 条件：仅在 !isPackage 时（正式考试条件可见） → handleExamConditionChange(value)：unlimited → learnedLimit = false、needClassHours = 0；required → learnedLimit = true、needClassHours = 0；hours → learnedLimit = true 且 needClassHours 为 0 时置 1，并展开 :min="1" :max="totalHours" 的学时输入框。 → 结果：考试条件与后端 learnedLimit / needClassHours 双字段保持等价映射，来回切换不会残留脏值。 （`src/views/onlineTraining/trainingUpdate.vue#L775-L791`, `src/views/onlineTraining/trainingUpdate.vue#L132-L148`）
  4. 条件：仅在 hasAwardCert（formObj.certId 非空）时该下拉才渲染 → 下拉选项由 certAwardConditionOptions 计算：固定 0「不自动颁发」、1「报名成功后自动颁发」，hasCourseExam 成立时追加 2「考试通过后自动颁发」；用户任意改动即把 certAwardConditionTouched 置 true，避免 Proxy 里自动改写覆盖用户选择。 → 结果：发证条件只提供当前业务实际可用的项；已手动调整过的值不会被选考试逻辑自动改写。 （`src/views/onlineTraining/trainingUpdate.vue#L112-L123`, `src/views/onlineTraining/trainingUpdate.vue#L326-L342`, `src/views/onlineTraining/trainingUpdate.vue#L949-L953`）

### 上传课程配图到 COS（`flow_upload_thumb`）
- **触发入口**：`「课程配图」上传框` / `el-upload :before-upload="beforeUploadMixin" :http-request="httpRequestCos"`（`src/views/onlineTraining/trainingUpdate.vue#L30-L43`）
- **前置条件**：beforeUploadMixin 前置校验：文件 MIME 不在 acceptImgMixin（'image/gif,image/jpeg,image/png,image/jpg,image/bmp'）内时 warning「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」；file.size / 1024 / 1024 > 20 时 warning「单张照片不能超过20M！」；两种情况均返回 false 阻止上传
  1. 条件：仅在 before-upload 校验通过时 → httpRequestCos({ file }) 调用 cosUploadFileObj({ filePath: file, typeName: 'training', type: 'thumbImg' })，成功后把返回地址写入 this.formObj.thumbImg。 → 结果：配图存入 COS 并在表单左侧回显 100x100 的 el-image 预览（v-if="formObj.thumbImg"）；保存时若无配图会被「请上传课程配图！」拦下。 （`src/views/onlineTraining/trainingUpdate.vue#L748-L756`, `src/views/onlineTraining/trainingUpdate.vue#L30-L34`, `src/common/mixin.js#L433-L444`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__trainingUpdate__c001__getSectionList` | getSectionList | `GET /admin/training/sections` | `4f4eec694093bac700e0f1e8d72271c8f054cf59cfa37b2e6bee93304d5e850e` | if (!this.courseId) return; | `src/views/onlineTraining/components/sectionList.vue#L113` |
| `training__trainingUpdate__c002__deleteSection` | 删除 | `POST /admin/training/deleteSection` | `3d913bbf9b1b25fc0622b2a6b6991661118196ed002f7ba69c0c28c25d67656a` | if (!(await this.confirmSyncSection('删除'))) return; ; if (this.courseId) | `src/views/onlineTraining/components/sectionList.vue#L156` |
| `training__trainingUpdate__c003__addSection` | addSubmit | `POST /admin/training/addSection` | `96226a114625f779049632a2b723d7c9e3bb7a2ad03b73125e9140d710ee8e3a` | if (this.courseId) | `src/views/onlineTraining/components/sectionList.vue#L192` |
| `training__trainingUpdate__c004__updateSection` | editSubmit | `POST /admin/training/updateSection` | `4e9efcaea735ad0648aad3f0544479f1ff44e86cc6d45db541f11bbb3912c5aa` | if (this.courseId) | `src/views/onlineTraining/components/sectionList.vue#L204` |
| `training__trainingUpdate__c005__getUserAdminList` | getAdminList | `GET /admin/chamber_admin/adminList` | `d09b491399c73a760aa2880867b48e8d03d41c85fff3c914d6cab92c46d61963` | - | `src/views/onlineTraining/trainingManage.vue#L90` |
| `training__trainingUpdate__c006__getSignUpInfo` | 初始化/加载 | `GET /admin/signUp/signInfo` | `c59c27c473fc752041f41ca333ad80fabbec137bed7f105ecbda9ba3afe53bd8` | if (this.isPackage) return; | `src/views/onlineTraining/trainingUpdate.vue#L435-L439` |
| `training__trainingUpdate__c007__courseDetail` | 初始化/加载 | `GET /admin/training/courseDetail` | `f12c0c95f08a7a81c8d8c873cc2b72b65aad1be4db59fcd3dba40cf2f1bc9af2` | - | `src/views/onlineTraining/trainingUpdate.vue#L457` |
| `training__trainingUpdate__c008__getChamberVersion` | 初始化/加载 | `GET /admin/chamber/version` | `ec61d471e318730a1e44d298009b85a25434310598fb4c86f63a4a79e634254f` | if (!version) | `src/views/onlineTraining/trainingUpdate.vue#L516` |
| `training__trainingUpdate__c009__trainingList` | searchSourceCourses | `GET /admin/training/courseList` | `d09281afb834ef42c06fe309db45cd7d32011b03c2ac208c7bec5cfb73a012a9` | if (!this.contentReferenceEnabled \|\| this.isPackage) return; ; if (!title) { this.sourceCourseOptions = this.selectedSourceCourseOption(); this.sourceCourseSearched = | `src/views/onlineTraining/trainingUpdate.vue#L545` |
| `training__trainingUpdate__c010__referenceTrainingCourse` | 输入课程名称搜索 | `POST /admin/training/course/reference` | `384586d2a3a2c761401b2863b60fb77d0d453e443968120b685356b0fc9e4649` | if (!this.id) { try { if (value) { await this.$confirm('引用后内容与源课程共用，修改会同步到所有引用课程，是否继续？', ' | `src/views/onlineTraining/trainingUpdate.vue#L627` |
| `training__trainingUpdate__c011__unreferenceTrainingCourse` | 输入课程名称搜索 | `POST /admin/training/course/unreference` | `aeb81f25b5f01590752d7af9059ad11468b9085a3af2704a46d68cfb895a9f3d` | if (!this.id) { try { if (value) { await this.$confirm('引用后内容与源课程共用，修改会同步到所有引用课程，是否继续？', ' | `src/views/onlineTraining/trainingUpdate.vue#L628` |
| `training__trainingUpdate__c012__courseDetail` | refreshReferenceInfo | `GET /admin/training/courseDetail` | `f12c0c95f08a7a81c8d8c873cc2b72b65aad1be4db59fcd3dba40cf2f1bc9af2` | - | `src/views/onlineTraining/trainingUpdate.vue#L649` |
| `training__trainingUpdate__c013__examinationList` | getQuestionList | `GET /admin/examination/list` | `f3cfea41672fa2e6db1014b904d87d84e63b1bb0dc339337de380d47b734efb4` | - | `src/views/onlineTraining/trainingUpdate.vue#L667-L672` |
| `training__trainingUpdate__c014__certList` | getCertList | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | - | `src/views/onlineTraining/trainingUpdate.vue#L722` |
| `training__trainingUpdate__c015__continueEducationCreateCourse` | 保存并上线 | `POST /admin/continueEducation/createCourse` | `a36c66d16e6d29c4f26e8bcf0f82005719fc798f2d9f2b7109d12679572609de` | else of if (params.id) ; if (this.isPackage) | `src/views/onlineTraining/trainingUpdate.vue#L871` |
| `training__trainingUpdate__c016__continueEducationUpdateCourse` | 保存并上线 | `POST /admin/continueEducation/updateCourse` | `85b0e3999b313449c841e6848e3e8ce945712a8283b7b31aa9a7afc478fd6e55` | if (params.id) ; if (this.isPackage) | `src/views/onlineTraining/trainingUpdate.vue#L871` |
| `training__trainingUpdate__c017__trainingCreate` | 保存并上线 | `POST /admin/training/course/create` | `48f9e9363f458e8995ed57f6f46082832af178f0aade8108a6474fff58a09bc1` | else of if (params.id) ; else of if (this.isPackage) | `src/views/onlineTraining/trainingUpdate.vue#L871` |
| `training__trainingUpdate__c018__trainingUpdate` | 保存并上线 | `POST /admin/training/course/update` | `f5efa959fe2cf03a3517e938fe24fb0d853c42d126052e567b854cf0e4ef78b4` | if (params.id) ; else of if (this.isPackage) | `src/views/onlineTraining/trainingUpdate.vue#L871` |
| `training__trainingUpdate__c019__referenceTrainingCourse` | 保存并上线 | `POST /admin/training/course/reference` | `384586d2a3a2c761401b2863b60fb77d0d453e443968120b685356b0fc9e4649` | if (res.errno !== 0) return; ; if (this.contentReferenceEnabled && !this.isPackage && !params.id && this.contentSourceId) | `src/views/onlineTraining/trainingUpdate.vue#L881` |
| `training__trainingUpdate__c020__classificationTree` | getTagList | `GET /admin/classification/tagTree` | `81ae9117f0673a2274a2f4ce81646f2ab06073f24a37ab347a1ddc3d6065e034` | - | `src/views/onlineTraining/trainingUpdate.vue#L969` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__trainingUpdate__c006__getSignUpInfo` | `data.openDiscount` | `openDiscount` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L442` |
| `training__trainingUpdate__c006__getSignUpInfo` | `data.openOfferDiscount` | `openOfferDiscount` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L443` |
| `training__trainingUpdate__c006__getSignUpInfo` | `data.certId` | `certId` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L444` |
| `training__trainingUpdate__c006__getSignUpInfo` | `data.needCertId` | `needCertId` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L445` |
| `training__trainingUpdate__c006__getSignUpInfo` | `data.id` | `id` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L446` |
| `training__trainingUpdate__c006__getSignUpInfo` | `data.certAwardCondition` | `certAwardCondition` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L447` |
| `training__trainingUpdate__c006__getSignUpInfo` | `data.certAwardCondition` | `certAwardCondition` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L449` |
| `training__trainingUpdate__c007__courseDetail` | `data.description` | `description` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L461` |
| `training__trainingUpdate__c007__courseDetail` | `data.tagId` | `tagId` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L469` |
| `training__trainingUpdate__c007__courseDetail` | `data.tagId` | `tagId` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L472` |
| `training__trainingUpdate__c007__courseDetail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L488` |
| `training__trainingUpdate__c007__courseDetail` | `data.publishTime` | `publishTime` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L489` |
| `training__trainingUpdate__c007__courseDetail` | `data.examinationId` | `examinationId` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L490` |
| `training__trainingUpdate__c007__courseDetail` | `data.contentSourceTitle` | `contentSourceTitle` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L493` |
| `training__trainingUpdate__c007__courseDetail` | `data.refCount` | `refCount` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L494` |
| `training__trainingUpdate__c007__courseDetail` | `data.contentSourceId` | `contentSourceId` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L495` |
| `training__trainingUpdate__c007__courseDetail` | `data.totalHours` | `totalHours` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L501` |
| `training__trainingUpdate__c008__getChamberVersion` | `data.releaseVersion` | `releaseVersion` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L518` |
| `training__trainingUpdate__c009__trainingList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L547` |
| `training__trainingUpdate__c012__courseDetail` | `data.contentSourceTitle` | `contentSourceTitle` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L652` |
| `training__trainingUpdate__c012__courseDetail` | `data.refCount` | `refCount` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L653` |
| `training__trainingUpdate__c012__courseDetail` | `data.contentSourceId` | `contentSourceId` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L654` |
| `training__trainingUpdate__c012__courseDetail` | `data.totalHours` | `totalHours` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L658` |
| `training__trainingUpdate__c013__examinationList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/trainingUpdate.vue#L676` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__choosePic__index`（`src/components/choosePic/index.vue`，确定性：`conditional`）
  - `comp__components__xhySignUp__signUpSet`（`src/components/xhySignUp/signUpSet.vue`，确定性：`conditional`）
  - `comp__views__activity__activityList__sign__signUpSet`（`src/views/activity/activityList/sign/signUpSet.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `training__trainingExamEdit`（参数：无，`src/views/onlineTraining/trainingUpdate.vue#L696-L699`）
  - `push` → `training__trainingExamEdit`（参数：id, trainingSuId，`src/views/onlineTraining/trainingUpdate.vue#L708-L711`）
  - `push` → `cert__certList`（参数：无，`src/views/onlineTraining/trainingUpdate.vue#L715-L717`）
  - `push` → `training__classes`（参数：id, tit，`src/views/onlineTraining/trainingUpdate.vue#L907-L913`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：「课程简介」页签内以 <Editor id="editor" :config-open="false" :config-height="300" v-model="formObj.description"/> 承载课程简介富文本（内部 0 个接口调用）；详情加载时用 fullTask.getHtmlStr 还原、保存时用 fullTask.setCosUrl 把正文图片转存 COS。（`src/views/onlineTraining/trainingUpdate.vue#L189-L193`, `src/views/onlineTraining/trainingUpdate.vue#L461`, `src/views/onlineTraining/trainingUpdate.vue#L869`）
- **[shared_component_open]** `comp__components__choosePic__index`：「章节设置」弹窗内点击「选择图片」唤起图片选择器 choose-pic（:chooseObj="chooseObj"、:type="{ large: 'training', small: 'section' }"、chooseType="editor"），其内部含 6 个接口（getAlbumImgList / getFileListByShId / updateRemark / classificationList / addPhoto / addAlbum）；选图成功经 @chooseSuccess 回填 chapter 配图。（`src/views/onlineTraining/components/sectionList.vue#L60-L61`, `src/views/onlineTraining/components/sectionList.vue#L118-L123`）
- **[shared_component_open]** `comp__components__xhySignUp__signUpSet`：「报名配置」页签（v-if="!isPackage"）挂载报名设置组件 sign-up-set（:subject-type="2" :subject-id="id"），通过 paySet 作用域插槽注入「会员折扣」「任职折扣」开关与「开票项目名称」输入框；保存时 confirmUpdate 调其 getSignUpData() 取 signUpInfo/feeList，成功后调 savePaySetting(...) 落库，内部另有 1 个报名接口。（`src/views/onlineTraining/trainingUpdate.vue#L207-L227`, `src/views/onlineTraining/trainingUpdate.vue#L839-L852`, `src/views/onlineTraining/trainingUpdate.vue#L894-L896`）
- **[shared_component_open]** `comp__views__activity__activityList__sign__signUpSet`：「报名表单」页签（v-if="!isPackage && id"）在 keep-alive 内挂载活动报名表单单据组件 activity-sign-up-form（:activity-id="id" :activity-name="formObj.title" :subject-type="2" source="trainingUpdate"），其内部 5 个报名接口（getSignUpInfo / passCardShowIds / passCardShowIdsStar / toPassCardShow / updatePassCardStar）由该组件自行发起。（`src/views/onlineTraining/trainingUpdate.vue#L229-L238`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：课程配图 el-upload 使用 :http-request="httpRequestCos" 覆盖默认上传，以 typeName='training'、type='thumbImg' 直传 COS，成功后把地址写入 formObj.thumbImg；章节配图则由 choose-pic 组件内部走相册体系。（`src/views/onlineTraining/trainingUpdate.vue#L748-L756`, `src/views/onlineTraining/trainingUpdate.vue#L262`）
- **[storage_write]** `localStorage:version`：本地无 version 缓存时，initContentReference 兜底拉 /admin/chamber/version，拿到 releaseVersion 后 setLocal('version', version)，供后续页面直接判断小程序版本门槛。（`src/views/onlineTraining/trainingUpdate.vue#L514`, `src/views/onlineTraining/trainingUpdate.vue#L519`）
- **[storage_write]** `sessionStorage:newTrainingExamId`：getQuestionList 之后 checkNewTrainingExam 读取该键，存在则立即 removeItem，并在考试列表中命中时把 formObj.examinationId 自动设为该 id（来自考试新增页的回写约定）。（`src/views/onlineTraining/trainingUpdate.vue#L684`, `src/views/onlineTraining/trainingUpdate.vue#L686-L691`）
- **[route_navigation]** `src/common/mixin.js#returnBack`：「返 回」按钮与保存成功分支都调用混入方法 returnBack()：先 $closeTagView() 关闭当前顶部页签，再 $router.go(-1) 回退上一页（回退语义，无固定目标路由）。（`src/common/mixin.js#L422-L426`, `src/views/onlineTraining/trainingUpdate.vue#L249`, `src/views/onlineTraining/trainingUpdate.vue#L896`）
- **[api_mutation]** `/admin/training/course/create|/admin/training/course/update`：保存主写操作在 confirmUpdate 中按 params.id 与 isPackage 动态选择 trainingCreate / trainingUpdate（继续教育内嵌时换为 continueEducationCreateCourse / continueEducationUpdateCourse）后提交，contract 未静态解析该调用点，最终路径取决于运行时是否存在 id。（`src/views/onlineTraining/trainingUpdate.vue#L864-L872`, `src/api/training.js#L3-L5`, `src/api/training.js#L24-L26`）

- **边界/异常**：localStorage 无 version 且 /admin/chamber/version 未返回 releaseVersion，或返回版本号低于 5.10.0 → isMinaVersionAtLeast 返回 false（取不到版本号时按不开放处理），contentReferenceEnabled 保持 false：「课程内容引用」表单项不渲染；即使旧缓存页面直接触发 searchSourceCourses 或 handleReferenceChange，也会在首行兜底 return 不发请求。（`src/views/onlineTraining/trainingUpdate.vue#L282-L293`, `src/views/onlineTraining/trainingUpdate.vue#L513-L523`, `src/views/onlineTraining/trainingUpdate.vue#L536`, `src/views/onlineTraining/trainingUpdate.vue#L601`）
- **边界/异常**：在内容引用下拉里输入后又被清空（关键词 trim 后为空） → 不发起 /admin/training/courseList 请求，只把当前选中项放回 sourceCourseOptions 并置 sourceCourseSearched = false，占位文案回到「输入课程名称搜索」。（`src/views/onlineTraining/trainingUpdate.vue#L534-L542`, `src/views/onlineTraining/trainingUpdate.vue#L167-L170`）
- **边界/异常**：新建课程（无 this.id）时在内容引用下拉中选择或清空课程 → 不调用引用/取消引用接口：选择时 $confirm 提示后 info「保存课程后将自动建立引用」，清空时 info「已取消内容引用」；用户取消确认则把 contentSourceId 回滚为 originalContentSourceId。（`src/views/onlineTraining/trainingUpdate.vue#L599-L613`）
- **边界/异常**：引用/取消引用接口抛错或返回 errno !== 0 → warning 提示「操作失败，请稍后重试」或 res.errmsg，并把下拉值回滚到 previous（originalContentSourceId 不前移），不刷新详情。（`src/views/onlineTraining/trainingUpdate.vue#L624-L638`）
- **边界/异常**：课程已有报名学员时取消内容引用 → 前端只做「取消引用后本课程章节/课时将为空」的二次确认，实际拦截依赖后端：请求返回非 0 时按 res.errmsg 警告并回滚下拉（页面说明文案明确「已有报名学员时不能取消」）。（`src/views/onlineTraining/trainingUpdate.vue#L176-L181`, `src/views/onlineTraining/trainingUpdate.vue#L616-L638`）
- **边界/异常**：保存时任一前置校验不通过（一级分类含子分类 / 继续教育缺学时年度 / 学时条件填 0 / 报名配置内部校验失败 / 缺课程名 / 缺配图 / 开了独立管理却没选管理人） → 分别 warning：「该培训分类下已有子分类，请选择二级分类」「请选择学时年度！」「请输入有效的学时数！」（getSignUpData 返回 -1 时静默中止）「请输入课程名称！」「请上传课程配图！」「开启活动独立管理，请设置课程管理人！」，均不发起保存请求。（`src/views/onlineTraining/trainingUpdate.vue#L799-L862`）
- **边界/异常**：课程保存成功但新建课程的内容引用建立失败（接口抛错、errno !== 0 或保存接口未返回新课程 id） → 不阻断流程：按情况 warning「课程已保存，但内容引用建立失败：<errmsg>」或「课程已保存，但内容引用建立失败，请到编辑页重新设置」，随后照常写报名设置并返回上一页。（`src/views/onlineTraining/trainingUpdate.vue#L875-L890`）
- **边界/异常**：删除章节时在「您确定要删除吗？」确认框点「取消」 → del() 中该 await this.$confirm(...) 未包 try/catch，取消会让 Promise 拒绝未被捕获、函数中断：既不调 deleteSection 也不 splice，页面无业务提示（只有 ElementUI 关闭弹窗）。（`src/views/onlineTraining/components/sectionList.vue#L150-L159`）
- **边界/异常**：章节新增/编辑提交后再删除某行（新建课程场景观察父组件 sections） → 只有 submit() 会 $emit('changeSections', this.list)，del() 删除成功后没有 emit；父组件 this.sections 的更新依赖 submit 那次同步。（`src/views/onlineTraining/components/sectionList.vue#L150-L161`, `src/views/onlineTraining/components/sectionList.vue#L187`, `src/views/onlineTraining/trainingUpdate.vue#L430-L432`）
- **边界/异常**：选择或切换「课程考试」（触发 updateExamWarn 的 HTML 提示框） → 提示串首段写成 '<p">1.关联考试取消后，考试结果会消失，请谨慎选择！</p>'，引号位置错误；以 dangerouslyUseHTMLString 渲染时第一个 <p> 标签解析异常，编号项展示结构可能不完整。（`src/views/onlineTraining/trainingUpdate.vue#L922-L938`）
- **边界/异常**：在关联考试确认框点「取消」（resolve(0)），或在未手动改过发证条件时首次选中考试 → 点取消则不写入 examinationId（这次选择被丢弃，obj[prop] 保持原值）；未取消时若 !this.id && !certAwardConditionTouched，会自动把 certAwardCondition 置 2（考试通过后自动颁发），原有 2 被清空关联时回落为 1。（`src/views/onlineTraining/trainingUpdate.vue#L930-L955`）
- **边界/异常**：以本路由（router 直接挂载、不传 isPackage）访问时走到保存成功分支 → isPackage 恒为 false（prop 默认值），因此 isPackageAfter 与 $router.push('/training/classes') 这一段在本路由下不可达，只会在 continueEducationTrainingEdit.vue 以 <training-update isPackage> 内嵌时生效；本路由保存成功后走 savePaySetting + returnBack()。（`src/views/onlineTraining/trainingUpdate.vue#L299-L304`, `src/views/onlineTraining/trainingUpdate.vue#L892`, `src/views/onlineTraining/trainingUpdate.vue#L900-L920`, `src/views/column/continueEducation/continueEducationTrainingEdit.vue#L3`）
- **边界/异常**：课程已上线（formObj.publishStatus !== 0） → 「保存」按钮不渲染（v-if="formObj.publishStatus === 0"），只剩「保存并上线」；isPackage 内嵌模式则「保存并上线」也不渲染，仅当 publishStatus === 0 时出现「保存」。（`src/views/onlineTraining/trainingUpdate.vue#L246-L250`）
- **边界/异常**：课程详情接口未返回 adminUserList（字段缺省） → getDetail 的回填循环对 adminUserList 直接取 res[key].length，未做空值保护，会抛 TypeError 中断后续字段回填（包括 publishStatus/publishTime/totalHours 等显式赋值段）；该异常从 created 的 await this.getDetail() 抛回，created 后续的 setExamProxy/getSignUpDetail/getTagList/getQuestionList/getCertList 全部不执行，且该 Promise 拒绝无人捕获。（`src/views/onlineTraining/trainingUpdate.vue#L463-L481`）
- **边界/异常**：章节配置/课程管理权限页签内的子组件请求时机 → section-list 与 training-mange 都位于 el-tab-pane 内，本页未设置 lazy；其 created 请求（/admin/training/sections、/admin/chamber_admin/adminList）的发出时点取决于 ElementUI 页签渲染策略，故本说明未把它们并入 lifecycleInit 的首屏序列（见 uncertainties）。（`src/views/onlineTraining/trainingUpdate.vue#L195-L205`, `src/views/onlineTraining/trainingUpdate.vue#L240-L242`, `src/views/onlineTraining/components/sectionList.vue#L106-L108`, `src/views/onlineTraining/trainingManage.vue#L84-L86`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：四个共享组件的内部交互未在本页入口切片内展开：Editor（135 富文本，0 接口）、choose-pic（选图，6 接口）、sign-up-set（报名配置，1 接口）、activity-sign-up-form（报名表单，5 接口），这些内部接口不计入本页的 20 条 apiCalls。（`src/views/onlineTraining/trainingUpdate.vue#L189-L193`, `src/views/onlineTraining/trainingUpdate.vue#L207-L238`, `src/views/onlineTraining/components/sectionList.vue#L60-L61`）
- **[runtime_dependent]**（`refId=None`）：「章节配置」页签的 section-list 与「课程管理权限」页签的 training-mange 位于 el-tab-pane 中且本页未设置 lazy，二者 created 请求相对父组件 created 内后续请求（signInfo / tagTree / examination/list / certList）的真实先后关系取决于 ElementUI 页签渲染策略，本阶段未做运行时核验，故这两个调用记入 userFlows 而非 lifecycleInit 首屏序列。（`src/views/onlineTraining/trainingUpdate.vue#L195-L205`, `src/views/onlineTraining/trainingUpdate.vue#L240-L242`, `src/views/onlineTraining/components/sectionList.vue#L106-L108`, `src/views/onlineTraining/trainingManage.vue#L84-L86`）
