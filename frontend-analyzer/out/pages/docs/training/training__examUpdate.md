# `/training/examUpdate` — 在线培训 > 编辑考试

- **`pageId`**：`training__examUpdate` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/onlineTraining/exam/examUpdate.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3064-L3071`

## 一、页面概览

「编辑考试」页（/training/examUpdate）位于「在线培训 -> 编辑考试」，是考试的新增/编辑一体化表单页：以 $route.query.id 是否存在区分新增与编辑，页面由「考试配置」「练习配置」「报名配置」「补考配置」四个 Tab 组成。首屏 created 先 await 拉取考试详情，再依次发起报名信息、题库、试卷、证书、分类五组初始化请求。核心写操作是「保 存」触发的十余段前置校验与提交（本路由未传 examType，取默认值 1，实际调用 examinationCreate/examinationUpdate），并挂载 135Editor 富文本、sign-up-set 报名配置、pay-set/fee-set 补考缴费、exam-score-setting 抽题设置等共享组件；「去设置」跳转证书列表（cert__certList）。左侧菜单显隐由后端 res.path 动态重算，路由直达只受登录态与 meta.adminPerm 约束。

## 二、四层权限与入口约束

- **访问入口**：从「在线培训 -> 在线考试」考试列表页（src/views/onlineTraining/exam/exam.vue）进入：顶部「添加考试」执行 popupDialog_add，以 path: '/training/examUpdate' 不带 query.id 跳转；行内「编辑」执行 popupDialog_modify，带 query.id 跳转；弹出菜单「复制」打开「考试复制」弹窗，点「确 定」执行 confirmCopyExamination，复制成功后以新考试 id（query: {id: String(newId)}）跳转。也可由左侧菜单「在线培训 -> 编辑考试」直接进入（菜单显隐由后端 res.path 重算）。
- **URL 参数**：id=考试ID（来自 $route.query.id；存在即编辑态并由 created 触发 /admin/examination/detail，缺失则为新增态）；raceId=知识竞赛ID（来自 $route.query.raceId，仅在 hasRace 即 examType===2 的竞赛考试复用场景下写入 examTypeId）；trainingSuId=培训报名配置ID（来自 $route.query.trainingSuId，仅在培训考试 examType===4 分支作为补考费用项的 sign-up-id 使用）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/examUpdate`） · 静态隐藏：`False`
- 路由注册在 asyncRouterMap，静态未声明 hidden（staticHidden: false，src/router/index.js 第 3064-3071 行仅配置 meta.title「编辑考试」）
- 左侧菜单显隐由 permission.js 第 42-44 行在 ChamberDetail 返回后重算 child.meta.hidden：本路由未配置 meta.adminPerm，故 child.meta.hidden = !checkPathExistence(role, '/training', 'examUpdate')——后端 res.path 下发该路径时菜单显示，未下发时隐藏，且该结果只影响左侧导航展示，不影响路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 数组（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，且 requiresLogin 为 true：getShId()/getAdminId()/getAuthorization() 任一缺失时 beforeEach 直接 next({path: '/login'})（第 160-168 行）
- 登录后 loadChamberRoutes 会依据 backend res.path 重算菜单并把 asyncRouterMap 全量 router.addRoutes 注册（第 117 行），beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达（第 170-178 行）；本路由无 meta.adminPerm、无产品级别 proRouter 物理裁剪门槛，因此不以菜单权限拦截直达访问

### 2.3 页内控件门控（`uiElementGuards`）
- Tab 显隐由 examType props 的四个计算属性决定：「练习配置」v-if="!hasContinueEducation"（L233）、「报名配置」v-if="hasExam"（L266）、「补考配置」v-if="hasExam || (hasTraining && trainingSuId)"（L291）；本路由入口未传 props，examType 取默认值 1，故 hasExam=true 而 hasRace/hasTraining/hasContinueEducation 均为 false，四个 Tab 全部渲染
- 「考试分类」下拉 v-if="!hasRace"；「获得证书」级联选择与「去设置」按钮 v-if="hasExam"（L12、L40、L52）
- 「考试类型」下拉与「模拟次数」「正式次数」「考试开始时间」「考试结束时间」等包在 <template v-if="!hasRace"> 中；「模拟次数」v-show="form.bitSwitch !== 2"，「正式次数」v-show="form.bitSwitch !== 1"，「考试开始时间/结束时间」v-show="form.bitSwitch !== 1"，「公布考试结果/公布考试答案」v-show="form.bitSwitch !== 1 && !hasRace"
- 「题目来源」为 el-switch :active-value="1" :inactive-value="0"（active-text「试卷」/inactive-text「题库」）：form.sourceType === 0 时渲染「及格分」「满分」「模拟题库」「正式题库」与两个「点击编辑」；form.sourceType 非 0 时（模板 v-else 分支）渲染 multiple 的「模拟试卷」与单选的「正式试卷」
- 模拟题库下拉 v-show="form.bitSwitch !== 2" 且 :disabled="simulationBankSelectDisabled"，正式题库下拉 v-show="form.bitSwitch !== 1" 且 :disabled="formalBankSelectDisabled"；两个计算属性（L373-L386）的判定为：hasRace 时取 Boolean(this.id)；无 id 时 false；bitSwitch 为 1（模拟题库用 2）时锁定 true；否则取首屏详情是否已带题库的 initialFormalBanksConfigured / initialSimulationBanksConfigured
- 两个「点击编辑」分别 :disabled="!Boolean(simulationQuestionIds && simulationQuestionIds.length)" 与 :disabled="!Boolean(questionnaireIds && questionnaireIds.length)"，即未选择题库时不可打开抽题设置弹窗
- 「签名确认」v-if="canShowSignConfirm"，其计算属性为 (hasExam || hasTraining || hasContinueEducation) && Number(form.bitSwitch) !== 1 && Number(form.deployType) === 0（L387-L391）；watch 在 canShowSignConfirm 变为 false 时强制把 form.signConfirm 置 false（L394-L398）
- 「练习配置」内「题目来源」v-if="form.openExercise"，「练习题库」v-if="form.openExercise && form.exerciseSourceType !== 1"，「练习试卷」v-if="form.openExercise && form.exerciseSourceType === 1"（L239、L248、L255）
- 「报名配置」插槽内「会员折扣」「任职折扣」开关与「开票项目名称」输入框 v-if="!hasRace"（L270）；「补考配置」中 pay-set 与 fee-set 仅在 form.resitEnable 为真时渲染（L296-L301）
- 「考试配图」预览 el-image v-if="form.thumbImg"；上传控件 :before-upload="beforeUploadMixin" 仅接受 acceptImgMixin 列表内格式（JPG/JPEG/PNG/BMP/GIF）且单图不超过 20M（L433-L444）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：14 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 14 处前端调用点全部命中后端契约（共 14 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 顶部同步执行） → 从 this.$route.query 解构出 {id, raceId, trainingSuId}：hasRace（examType===2）时置 this.examTypeId = raceId || '' 并强制 this.form.bitSwitch = 2（竞赛考试只有正式）；写入 this.trainingSuId = trainingSuId || ''；写入 this.id = id。；结果：准备出编辑/新增所需的考试ID与竞赛、培训上下文，后续所有初始化请求与提交接口选择都以这些值为分支依据。 （证据：`src/views/onlineTraining/exam/examUpdate.vue#L489-L499`）
2. **[created]** 条件：仅在 this.$route.query.id 非空时（源码为 id && await this.getDetail()） → await 调用 getDetail() 请求 /admin/examination/detail（params: id、shId）；响应 description 先经 fullTask.getHtmlStr 从 COS 文本地址还原为 HTML，再把 data 合并进 this.form（补充 resitEnable/categoryId/certId/startTime/endTime/preventLeave/signConfirm/sourceType/exerciseSourceType/exercisePaperIds/paperId/simulationPaperIds 的归一化与默认值，规避 Vue 2 未声明键不响应），最后把 questionnaireId/simulationQuestionnaire/exerciseQuestionnaire 逗号串拆成数组并置 initialFormalBanksConfigured / initialSimulationBanksConfigured 锁定标记。（覆盖 `callId`: training__examUpdate__c005__examinationDetail）；结果：编辑态表单回填完成（含富文本前言、题目来源、模拟/正式试卷与题库ID），下拉与日期组件获得可响应的数据；新增态（无 id）整步跳过，form 保持 data() 默认值（bitSwitch: 3、sourceType: 0、deployType: 0、deployAnswer: 1、simulationLimit: 1、formalLimit: 1）。 （证据：`src/views/onlineTraining/exam/examUpdate.vue#L500`, `src/views/onlineTraining/exam/examUpdate.vue#L605-L641`, `src/utils/fullInput.js#L57-L68`）
3. **[created]** 条件：无条件调用 getSignUpDetail()（源码未 await）；该方法内部仅在 this.id 非空 && (this.hasExam || this.hasTraining) 成立时才真正发包 → 调用 getSignUpDetail() 请求 /admin/signUp/signInfo（params: shId、subjectId: this.id、type: 3），成功后回写 this.signUpId = res.data.id，hasExam 时再回显 openDiscount / openOfferDiscount / form.certId。（覆盖 `callId`: training__examUpdate__c001__getSignUpInfo）；结果：取得考试（或培训）绑定的报名配置ID，并回显「报名配置」插槽中的会员折扣、任职折扣开关与已选证书；请求在 getDetail 的 await 结束后立即同步发起，不阻塞后续步骤。 （证据：`src/views/onlineTraining/exam/examUpdate.vue#L501`, `src/views/onlineTraining/exam/examUpdate.vue#L509-L528`）
4. **[created]** 条件：无条件 → 调用 getBank() 请求 /admin/questionnaire/questionnaireList（params: page: 1、limit: 1000000、shId、type: 1），成功后把 res.data.list 写入 this.bankList，供模拟题库、正式题库、练习题库三个多选下拉共用。（覆盖 `callId`: training__examUpdate__c003__questionList）；结果：题库候选列表就绪；请求按源码顺序紧跟 getSignUpDetail 同步发起（两者都未 await，异步并发完成）。 （证据：`src/views/onlineTraining/exam/examUpdate.vue#L502`, `src/views/onlineTraining/exam/examUpdate.vue#L541-L552`）
5. **[created]** 条件：无条件（源码为 await this.getPaperList()，串行等待） → await 调用 getPaperList() 请求 /admin/examPaper/list（params: page: 1、limit: 1000000、shId），成功后写入 this.paperOptions，并对 form.paperId、form.simulationPaperId 执行 normalizePaperId（空值或字符串 '0' 归一为 ''，其余转 String）。（覆盖 `callId`: training__examUpdate__c004__paperList）；结果：试卷候选列表就绪并完成已有试卷ID的类型归一；该步骤是 created 中唯一被 await 的列表请求，证书与分类请求在其返回后才发起。 （证据：`src/views/onlineTraining/exam/examUpdate.vue#L503`, `src/views/onlineTraining/exam/examUpdate.vue#L555-L570`）
6. **[created]** 条件：无条件（在 getPaperList 的 await 完成后执行） → 调用 getCertList() 请求 /admin/cert/certList（params: shId）；成功后将 data 过滤掉 templateId === -1（会员证书），再按 type === 2 / type === 1 组装成「个人证书」「单位证书」两级级联选项写入 this.certList。（覆盖 `callId`: training__examUpdate__c014__certList）；结果：「获得证书」级联选择获得「个人证书 / 单位证书」选项；请求未 await，与紧随其后的分类请求并发完成。 （证据：`src/views/onlineTraining/exam/examUpdate.vue#L504`, `src/views/onlineTraining/exam/examUpdate.vue#L896-L921`）
7. **[created]** 条件：仅在 !this.hasRace 成立时 → 调用 getClassificationList() 请求 /admin/classification/getList（params: shId、type: 18、page: 1、size: 0），成功后把 res.data.list 写入 this.classificationList。（覆盖 `callId`: training__examUpdate__c002__classificationList）；结果：「考试分类」下拉获得分类选项（竞赛考试复用场景 hasRace 为真时整步跳过）。 （证据：`src/views/onlineTraining/exam/examUpdate.vue#L505`, `src/views/onlineTraining/exam/examUpdate.vue#L529-L539`）

## 四、用户核心交互流

### 保存考试配置（新增或更新）（`flow_save_exam`）
- **触发入口**：`保 存` / `@click="submit(1)"（按钮带 v-prevent-re-click 防重复点击）`（`src/views/onlineTraining/exam/examUpdate.vue#L307`）
- **前置条件**：表单未处于非法状态：名称、配图、分值、题目来源、时间、时长等校验全部通过；题目来源为试卷时须选中试卷并由 syncPaperCreditFromSelection 自动带入满分/及格分；题库来源时须手填满分、及格分；按钮通过 v-prevent-re-click 指令防重复提交
  1. 条件：无条件（submit(1) 入口的前置校验） → 依次校验 form.title 非空、form.thumbImg 非空、题目来源分值：sourceType === 1 时调用 syncPaperCreditFromSelection() 并要求 fullCredit/passCredit 均有值（否则提示「请完整选择试卷，系统将自动带入满分与及格分！」）；sourceType === 0 时要求满分/及格分为 /^[1-9]\d*$/ 且 passCredit * 1 <= fullCredit * 1（否则提示「及格分不能大于满分！」）；再校验 formalLimit 为 /^[1-9]\d*$/ 或 parseInt 后等于 -1，任一失败即 $message.warning 并 return 中断。 → 结果：不满足条件的保存被就地拦截，不发起任何写请求。 （`src/views/onlineTraining/exam/examUpdate.vue#L653-L669`）
  2. 条件：仅在 form.sourceType === 0（题库来源）成立时 → 按 form.bitSwitch 校验并拼接题库：=== 1 时要求 simulationQuestionIds 非空（否则提示「请选择模拟题库！」）、模拟次数在 -1~255 之间，然后 form.simulationQuestionnaire = simulationQuestionIds.join(',') 并 delete form.questionnaireId；=== 2 时要求 questionnaireIds 非空并把 questionnaireId 拼接、delete simulationQuestionnaire；其余值（3 模拟+正式）要求两者都非空，并校验模拟次数范围。 → 结果：题库来源下模拟/正式题库ID串写入 form，供后续 params 直接提交。 （`src/views/onlineTraining/exam/examUpdate.vue#L671-L689`）
  3. 条件：仅在 form.sourceType 非 0（试卷来源，模板 v-else 分支）成立时 → 按 form.bitSwitch 校验试卷选择：=== 1 时要求 form.simulationPaperIds 非空并校验模拟次数范围；=== 2 时要求 form.paperId 非空（否则提示「请选择正式试卷！」）；两者兼有时要求模拟试卷与正式试卷都已选择，并校验模拟次数范围。 → 结果：试卷来源下未选试卷的保存被拦截。 （`src/views/onlineTraining/exam/examUpdate.vue#L690-L702`）
  4. 条件：仅在 !this.hasContinueEducation && this.form.openExercise 成立时 → 练习配置校验：exerciseSourceType 为试卷（Number(...) === 1）时要求 form.exercisePaperIds 非空，否则要求 exerciseQuestionIds 非空，失败提示「请选择练习试卷！」/「请选择练习题库！」。 → 结果：开启练习刷题但未选练习内容的保存被拦截。 （`src/views/onlineTraining/exam/examUpdate.vue#L704-L708`）
  5. 条件：无条件 → 校验考试前言非空（isEmptyRichText(form.description) 为真时提示「请输入考试前言！」），取 const canShowSignConfirm = this.canShowSignConfirm（为 false 时先把 this.form.signConfirm 置 false），随后组装 params = {...this.form, shId: this.$getShId()}；源码在 if (!hasContinueEducation) 内补充 exerciseSourceType、exerciseQuestionnaire（练习题库逗号串）、exercisePaperIds；接着判断 hasFormalExam（Number(bitSwitch) !== 1）且 Number(deployType) === -1 时，若 Number(deployAnswer) === 1 提示「不公布考试结果时不能公布考试答案！」并中断；再按 canShowSignConfirm 改写或删除 params.signConfirm（非 hasExam/hasTraining/hasContinueEducation 时 delete）；publishStatus 为真时 params.publishStatus = 1。 → 结果：富文本前言（135Editor 双向绑定的 form.description）参与提交前校验，params 携带练习配置与签名确认开关。 （`src/views/onlineTraining/exam/examUpdate.vue#L710-L732`, `src/views/onlineTraining/exam/examUpdate.vue#L226`）
  6. 条件：无条件 → 时间与公布规则校验：deployType === 1 且无 endTime 时提示设置结束时间；params.bitSwitch === 1 时强制 startTime/endTime 置空，否则开始/结束时间必须成对（只设其一分别提示「请设置考试结束时间！」/「请设置考试开始时间！」）；时长须为正整数（params.timeLimit < 0 或 !$positiveInteger 均拦截）；开始/结束时间切片到分钟并补 :00 / :59 后比较先后，开始大于结束则提示「考试开始时间不允许大于结束时间，请重新进行设置！」。 → 结果：时间/公布/时长类的业务冲突全部在提交前拦截。 （`src/views/onlineTraining/exam/examUpdate.vue#L734-L764`）
  7. 条件：仅在 !this.hasRace 成立时（其中 this.hasExam 再细分报名配置） → hasExam 时调用 this.$refs.signUp?.getSignUpData() 取报名配置：返回 -1 视为校验失败直接 return，否则解构出 {signUpInfo, feeList}，把 openDiscount / openOfferDiscount 合并进 signUpInfo 写入 params.signUpInfo、params.feeList；随后 form.resitEnable 为真时再取 this.$refs.resitFeeSet?.getFeeList() 追加到 params.feeList。 → 结果：报名配置组件（sign-up-set）与补考费用组件（fee-set）内的报名/费用明细被合并进保存参数。 （`src/views/onlineTraining/exam/examUpdate.vue#L766-L778`, `src/views/onlineTraining/exam/examUpdate.vue#L268-L300`）
  8. 条件：仅在 form.sourceType === 0（题库来源）成立时 → 按 bitSwitch 从 settingsMap 取 {simulationSettings} / {formalSettings} / {两者}；formalBankMode 或 simulationBankMode 为 1（各题库分开抽题）时直接用 form 中已配置的设置，否则调用 completeSettings 为缺题型补 questionType/questionnaireId:0/num:0/score:0/questionCount:0 默认项；同时写入 formalBankMode、simulationBankMode，并清空 paperId、simulationPaperId、simulationPaperIds，避免切换来源后残留试卷ID被提交。 → 结果：题库来源的抽题题型配置被补全为后端可接受的完整矩阵，试卷字段被清空。 （`src/views/onlineTraining/exam/examUpdate.vue#L784-L811`, `src/views/onlineTraining/exam/examUpdate.vue#L866-L893`）
  9. 条件：仅在 form.sourceType 非 0（试卷来源，v-else 分支）成立时 → 清空 questionnaireId、simulationQuestionnaire、formalSettings、simulationSettings，并按 bitSwitch 写入 paperId（bitSwitch === 1 时为空）与 simulationPaperIds（bitSwitch === 2 时为空），simulationPaperId 取数组首项。 → 结果：试卷来源提交时题库字段被清空，只提交所选试卷ID。 （`src/views/onlineTraining/exam/examUpdate.vue#L812-L821`）
  10. 条件：无条件 → 先按考试类型选择 addApi/updateApi：hasRace → createRaceExamination/updateRaceExamination；hasTraining → createTrainingExamination/updateTrainingExamination；hasContinueEducation → continueEducationCreateExamination/continueEducationUpdateExamination；否则 → examinationCreate/examinationUpdate（POST /examination/create 或 POST /examination/update，JSON 体）。本路由直接挂载组件且未传 examType（默认 1），故实际只会命中 else 分支；其余分支仅当该组件被 trainingExamEdit（examType=4）/ raceExamEdit（2）/ continueEducationExamEdit（5）等页面以内嵌组件复用时才生效。最终 api 由 params.id 是否存在决定（有 id 走 update，无 id 走 create），随后 await fullTask.setCosUrl(params.description) 把富文本正文转存为 COS 地址，再执行 api(params) 提交。（`callId`: training__examUpdate__c006__continueEducationCreateExamination, training__examUpdate__c007__continueEducationUpdateExamination, training__examUpdate__c008__createRaceExamination, training__examUpdate__c009__updateRaceExamination, training__examUpdate__c010__createTrainingExamination, training__examUpdate__c011__examinationCreate, training__examUpdate__c012__examinationUpdate, training__examUpdate__c013__updateTrainingExamination） → 结果：考试主体数据（含前言 COS 地址、题库/试卷配置、报名与费用明细）提交到后端；本页实际调用 examinationCreate 或 examinationUpdate，其余考试类型的 create/update 接口仅在该组件被外页复用时才会被选中。 （`src/views/onlineTraining/exam/examUpdate.vue#L823-L846`, `src/api/training.js#L122-L129`）
  11. 条件：无条件（响应回调内） → 用 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 反馈结果，errno !== 0 直接 return；成功后调用 this.$refs.signUp?.savePaySetting(res?.data || params.id || '') 与 this.$refs.resitPaySet?.savePaySetting(...) 落库支付方式；hasTraining 且新增成功时 sessionStorage.setItem('newTrainingExamId', res.data)，hasContinueEducation 时 setItem('newContinueEducationExamId', res?.data || params.id)；最后 this.returnBack()。 → 结果：保存成功的消息提示后，报名/补考支付方式被保存、培训与继续教育场景回写考试ID到 sessionStorage，并 $closeTagView() + $router.go(-1) 返回上一页；失败时仅提示不写库。 （`src/views/onlineTraining/exam/examUpdate.vue#L846-L863`, `src/common/mixin.js#L423-L426`）

### 设置正式题目抽题规则（`flow_open_formal_score_setting`）
- **触发入口**：`点击编辑（正式题目设置）` / `@click="openExamScoreSetting(1)"`（`src/views/onlineTraining/exam/examUpdate.vue#L142-L145`）
- **前置条件**：form.sourceType === 0（题库来源）时才渲染该「正式题目设置」区块；v-show="form.bitSwitch !== 1" 为真（正式考试或模拟+正式考试）；:disabled="!Boolean(questionnaireIds && questionnaireIds.length)" 为假（已选正式题库）
  1. 条件：无条件 → 取 this.$refs.examScoreSetting 并调用其 Open()，传入 id: this.id || ''、readonly: this.formalBankSelectDisabled、questionnaireIds: this.questionnaireIds、bankList: this.bankList、examinationType: 1（正式）、bankMode: this.form.formalBankMode || 0、creditProps: {fullCredit, passCredit}、examScoreSetting: this.form.formalSettings。 → 结果：抽题设置弹窗以正式题库与已保存的正式设置打开；首屏已配置过正式题库时 readonly 为 true，弹窗内只读展示。 （`src/views/onlineTraining/exam/examUpdate.vue#L929-L946`, `src/views/onlineTraining/exam/examUpdate.vue#L311`）
  2. 条件：仅在弹窗抛出 @examSave 事件时 → examScoreSettingSave({list, bankMode}) 把 this.form.formalSettings 置为 list、this.form.formalBankMode 置为 bankMode || 0。 → 结果：弹窗内配置的题型题量与抽题方式回写到 form，供「保 存」时按题库来源拼装 formalSettings。 （`src/views/onlineTraining/exam/examUpdate.vue#L948-L951`, `src/views/onlineTraining/exam/examUpdate.vue#L311`）

### 设置模拟题目抽题规则（`flow_open_simulation_score_setting`）
- **触发入口**：`点击编辑（模拟题目设置）` / `@click="openExamScoreSetting(2)"`（`src/views/onlineTraining/exam/examUpdate.vue#L127-L130`）
- **前置条件**：form.sourceType === 0（题库来源）时才渲染该「模拟题目设置」区块；v-show="form.bitSwitch !== 2" 为真（模拟考试或模拟+正式考试）；:disabled="!Boolean(simulationQuestionIds && simulationQuestionIds.length)" 为假（已选模拟题库）
  1. 条件：无条件 → 取 this.$refs.simulationExamScoreSetting 并调用 Open()，传入 readonly: this.simulationBankSelectDisabled、questionnaireIds: this.simulationQuestionIds、examinationType: 2（模拟，历史兼容值）、bankMode: this.form.simulationBankMode || 0、examScoreSetting: this.form.simulationSettings 等。 → 结果：抽题设置弹窗以模拟题库与已保存的模拟设置打开。 （`src/views/onlineTraining/exam/examUpdate.vue#L929-L946`, `src/views/onlineTraining/exam/examUpdate.vue#L312`）
  2. 条件：仅在弹窗抛出 @examSave 事件时 → simulationExamScoreSettingSave({list, bankMode}) 把 this.form.simulationSettings 置为 list、this.form.simulationBankMode 置为 bankMode || 0。 → 结果：模拟抽题配置回写到 form.simulationSettings / simulationBankMode。 （`src/views/onlineTraining/exam/examUpdate.vue#L952-L955`, `src/views/onlineTraining/exam/examUpdate.vue#L312`）

### 选择试卷并自动带入满分与及格分（`flow_select_paper_sync_credit`）
- **触发入口**：`请选择试卷（模拟试卷 / 正式试卷）` / `@change="onPaperSelectionChange"`（`src/views/onlineTraining/exam/examUpdate.vue#L152-L157`, `src/views/onlineTraining/exam/examUpdate.vue#L161-L166`）
- **前置条件**：form.sourceType 非 0（试卷来源）时该 v-else 区块才渲染；「模拟试卷」v-show="form.bitSwitch !== 2"，「正式试卷」v-show="form.bitSwitch !== 1"
  1. 条件：无条件 → onPaperSelectionChange() 先把 form.simulationPaperId 置为 form.simulationPaperIds[0] || ''，再调用 syncPaperCreditFromSelection()。 → 结果：多选模拟试卷与单选正式试卷的取值保持同步，兼容依赖 simulationPaperId 的历史逻辑。 （`src/views/onlineTraining/exam/examUpdate.vue#L599-L602`）
  2. 条件：仅在 form.sourceType === 1 成立时（syncPaperCreditFromSelection 内首行判断） → 按 Number(form.bitSwitch) 选择计分试卷：=== 1 时取 simulationPapers[0]（所选模拟试卷首份），否则取 getPaperById(form.paperId)（正式试卷）；取到后把该试卷 fullCredit / passCredit 回填到 form.fullCredit / form.passCredit。 → 结果：满分与及格分由所选试卷自动带入（后端 applyPaperCredit 规则一致），用户在试卷来源下无需手填分值。 （`src/views/onlineTraining/exam/examUpdate.vue#L587-L597`, `src/views/onlineTraining/exam/examUpdate.vue#L573-L581`）

### 切换题库并清空已配置的抽题设置（`flow_change_bank_selection`）
- **触发入口**：`请选择（模拟题库 / 正式题库）` / `@change="onSimulationQuestionIdsChange" / @change="onQuestionnaireIdsChange"`（`src/views/onlineTraining/exam/examUpdate.vue#L119-L123`, `src/views/onlineTraining/exam/examUpdate.vue#L134-L138`）
- **前置条件**：form.sourceType === 0（题库来源）时题库下拉才渲染；下拉未被 :disabled="simulationBankSelectDisabled" / :disabled="formalBankSelectDisabled" 锁定
  1. 条件：仅在模拟题库选择变化时 → onSimulationQuestionIdsChange() 把 this.form.simulationSettings 置为空数组，等待用户重新进入「点击编辑」配置。 → 结果：题库变动使已保存的模拟分开抽题配置失效并被清空，避免提交与题库不匹配的题型配置。 （`src/views/onlineTraining/exam/examUpdate.vue#L965-L967`）
  2. 条件：仅在正式题库选择变化时 → onQuestionnaireIdsChange() 把 this.form.formalSettings 置为空数组。 → 结果：正式抽题配置随后端题库选择一起清空。 （`src/views/onlineTraining/exam/examUpdate.vue#L961-L963`）

### 切换题目来源（题库 / 试卷）（`flow_toggle_source_type`）
- **触发入口**：`题目来源（题库 / 试卷）` / `el-switch v-model="form.sourceType" :active-value="1" :inactive-value="0"`（`src/views/onlineTraining/exam/examUpdate.vue#L98-L105`）
- **前置条件**：表单已渲染（「考试配置」Tab 内）
  1. 条件：无条件 → 切换后模板按 form.sourceType 走不同分支：=== 0 显示「及格分」「满分」「模拟题库」「正式题库」与两个「点击编辑」，并提示「关联题库：每位考生考试时随机抽题」；非 0 走 v-else 显示「模拟试卷」（multiple）与「正式试卷」，并提示「固定试卷：所有考生题目一致」。 → 结果：题目来源决定后续填写项与最终提交字段（保存时题库来源清理试卷字段、试卷来源清理题库字段）。 （`src/views/onlineTraining/exam/examUpdate.vue#L102-L168`）

### 开启补考并加载补考缴费与费用项配置（`flow_enable_resit`）
- **触发入口**：`开启补考` / `el-switch v-model="form.resitEnable"`（`src/views/onlineTraining/exam/examUpdate.vue#L293-L295`）
- **前置条件**：「补考配置」Tab 仅在 hasExam || (hasTraining && trainingSuId) 时渲染（本路由 hasExam=true）
  1. 条件：仅在 form.resitEnable 为真时 → 渲染 pay-set（:subject-type="11"、:subject-id="id"）与 fee-set（:open-add-fee="false"、:is-resit="true"、:sign-up-id="hasTraining ? trainingSuId : signUpId"）两个共享组件，供配置补考缴费方式与补考费用项。 → 结果：补考缴费与费用项配置区挂载；保存时 fee-set 的 getFeeList() 会被合并进 params.feeList，pay-set 在保存成功后执行 savePaySetting。 （`src/views/onlineTraining/exam/examUpdate.vue#L296-L301`）

### 上传考试配图（`flow_upload_thumb`）
- **触发入口**：`考试配图上传（加号图标）` / `el-upload :before-upload="beforeUploadMixin" :http-request="httpRequestCos"`（`src/views/onlineTraining/exam/examUpdate.vue#L29-L34`）
- **前置条件**：文件格式属于 acceptImgMixin 列表（JPG/JPEG/PNG/BMP/GIF），且单张不超过 20M，否则 beforeUploadMixin 返回 false 并提示「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」或「单张照片不能超过20M！」
  1. 条件：无条件（校验通过后） → httpRequestCos({file}) 调用 cosUploadFileObj({filePath: file, typeName: 'examination', type: 'thumbImg'}) 直传 COS，成功后把返回地址写入 this.form.thumbImg。 → 结果：考试配图上传至 COS 并回显预览（el-image v-if="form.thumbImg"），保存时随 form.thumbImg 提交。 （`src/views/onlineTraining/exam/examUpdate.vue#L643-L651`, `src/common/mixin.js#L433-L444`）

### 跳转证书列表配置证书（`flow_go_cert`）
- **触发入口**：`去设置` / `@click="goCert()"`（`src/views/onlineTraining/exam/examUpdate.vue#L52`）
- **前置条件**：v-if="hasExam" 成立（本路由 examType 默认 1，成立）
  1. 条件：无条件 → goCert() 执行 this.$router.push({path: '/cert/certList'}) 跳转到证书列表页。 → 结果：离开考试编辑页进入证书列表；返回后需重新加载本页（keepAlive 为 false）以刷新「获得证书」级联选项。 （`src/views/onlineTraining/exam/examUpdate.vue#L923-L927`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/onlineTraining/exam/examUpdate.vue#L308`）
  1. 条件：无条件 → 调用 mixin 的 returnBack()：先 this.$closeTagView() 关闭当前多标签页签，再 this.$router.go(-1) 返回上一页。 → 结果：关闭当前标签并回退到来源页（未做未保存修改的二次确认）。 （`src/views/onlineTraining/exam/examUpdate.vue#L308`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__examUpdate__c001__getSignUpInfo` | 初始化/加载 | `GET /admin/signUp/signInfo` | `c59c27c473fc752041f41ca333ad80fabbec137bed7f105ecbda9ba3afe53bd8` | if (!this.id) return; ; if (!this.hasExam && !this.hasTraining) return; | `src/views/onlineTraining/exam/examUpdate.vue#L512-L516` |
| `training__examUpdate__c002__classificationList` | getClassificationList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/onlineTraining/exam/examUpdate.vue#L530-L535` |
| `training__examUpdate__c003__questionList` | getBank | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | - | `src/views/onlineTraining/exam/examUpdate.vue#L542-L547` |
| `training__examUpdate__c004__paperList` | getPaperList | `GET /admin/examPaper/list` | `69f766fefd5cb13fb95d50a0e52f0e48dc01388bc3fa9cc045898c67d8b569a0` | - | `src/views/onlineTraining/exam/examUpdate.vue#L556-L560` |
| `training__examUpdate__c005__examinationDetail` | 初始化/加载 | `GET /admin/examination/detail` | `34eeeeb6268cece3d8d0de05858a17960f461c1b7e9b30c1fc170834c2283d0b` | - | `src/views/onlineTraining/exam/examUpdate.vue#L606` |
| `training__examUpdate__c006__continueEducationCreateExamination` | 保 存 | `POST /admin/continueEducation/createExamination` | `f66abfaffd7ef36ce950d14d1113930836076ea854d28d83d51b5476f2836f26` | else of if (params.id) ; else of if (this.hasRace) ; else of if (this.hasTraining) ; if (this.hasContinueEducation) | `src/views/onlineTraining/exam/examUpdate.vue#L846` |
| `training__examUpdate__c007__continueEducationUpdateExamination` | 保 存 | `POST /admin/continueEducation/updateExamination` | `851ad81be721362141c7467a56c1dcd6d4b7a3b087caaf6f19b64f0ec04485ce` | if (params.id) ; else of if (this.hasRace) ; else of if (this.hasTraining) ; if (this.hasContinueEducation) | `src/views/onlineTraining/exam/examUpdate.vue#L846` |
| `training__examUpdate__c008__createRaceExamination` | 保 存 | `POST /admin/knowledgeRace/createRaceExamination` | `fe4051a8cce8ea1687612d54156127be380155f07c88c68862444eb18520b0e6` | else of if (params.id) ; if (this.hasRace) | `src/views/onlineTraining/exam/examUpdate.vue#L846` |
| `training__examUpdate__c009__updateRaceExamination` | 保 存 | `POST /admin/knowledgeRace/updateRaceExamination` | `4fcf9eb68b4c13607ead41a5dd45778f5c380f94f658ca72959b46aab40a67aa` | if (params.id) ; if (this.hasRace) | `src/views/onlineTraining/exam/examUpdate.vue#L846` |
| `training__examUpdate__c010__createTrainingExamination` | 保 存 | `POST /admin/training/createExamination` | `7b3ad7b19ed89a95ea21eb803318edcc209cf58220682f4a4f48c1d2f433d100` | else of if (params.id) ; else of if (this.hasRace) ; if (this.hasTraining) | `src/views/onlineTraining/exam/examUpdate.vue#L846` |
| `training__examUpdate__c011__examinationCreate` | 保 存 | `POST /admin/examination/create` | `03538078bd8ce2078cb6a6517eead697145dca78de4ab5511c288844184e4a6b` | else of if (params.id) ; else of if (this.hasRace) ; else of if (this.hasTraining) ; else of if (this.hasContinueEducation) | `src/views/onlineTraining/exam/examUpdate.vue#L846` |
| `training__examUpdate__c012__examinationUpdate` | 保 存 | `POST /admin/examination/update` | `a46d1daf3ca4ad1235c7f67507122bd5dda8d2233815d32cdf4a0b003b73be8e` | if (params.id) ; else of if (this.hasRace) ; else of if (this.hasTraining) ; else of if (this.hasContinueEducation) | `src/views/onlineTraining/exam/examUpdate.vue#L846` |
| `training__examUpdate__c013__updateTrainingExamination` | 保 存 | `POST /admin/training/updateExamination` | `700e8a8a2880e13dcd7ebbf692d66712083b7d64b83c554b44d185fa23f2a378` | if (params.id) ; else of if (this.hasRace) ; if (this.hasTraining) | `src/views/onlineTraining/exam/examUpdate.vue#L846` |
| `training__examUpdate__c014__certList` | getCertList | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | - | `src/views/onlineTraining/exam/examUpdate.vue#L897` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__examUpdate__c001__getSignUpInfo` | `data.id` | `id` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L522` |
| `training__examUpdate__c001__getSignUpInfo` | `data.openDiscount` | `openDiscount` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L524` |
| `training__examUpdate__c001__getSignUpInfo` | `data.openOfferDiscount` | `openOfferDiscount` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L525` |
| `training__examUpdate__c001__getSignUpInfo` | `data.certId` | `certId` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L526` |
| `training__examUpdate__c002__classificationList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L537` |
| `training__examUpdate__c003__questionList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L550` |
| `training__examUpdate__c004__paperList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L562` |
| `training__examUpdate__c005__examinationDetail` | `data.description` | `description` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L610` |
| `training__examUpdate__c005__examinationDetail` | `data.simulationPaperIds` | `simulationPaperIds` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L611` |
| `training__examUpdate__c005__examinationDetail` | `data.simulationPaperId` | `simulationPaperId` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L611` |
| `training__examUpdate__c005__examinationDetail` | `data.categoryId` | `categoryId` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L617` |
| `training__examUpdate__c005__examinationDetail` | `data.certId` | `certId` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L618` |
| `training__examUpdate__c005__examinationDetail` | `data.startTime` | `startTime` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L619` |
| `training__examUpdate__c005__examinationDetail` | `data.endTime` | `endTime` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L620` |
| `training__examUpdate__c005__examinationDetail` | `data.preventLeave` | `preventLeave` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L621` |
| `training__examUpdate__c005__examinationDetail` | `data.signConfirm` | `signConfirm` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L622` |
| `training__examUpdate__c005__examinationDetail` | `data.sourceType` | `sourceType` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L623` |
| `training__examUpdate__c005__examinationDetail` | `data.exerciseSourceType` | `exerciseSourceType` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L624` |
| `training__examUpdate__c005__examinationDetail` | `data.exercisePaperIds` | `exercisePaperIds` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L625` |
| `training__examUpdate__c005__examinationDetail` | `data.paperId` | `paperId` | 是 | - | `src/views/onlineTraining/exam/examUpdate.vue#L627` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
  - `comp__components__xhySignUp__signUpSet`（`src/components/xhySignUp/signUpSet.vue`，确定性：`conditional`）
  - `comp__components__xhyPaySet__paySet`（`src/components/xhyPaySet/paySet.vue`，确定性：`conditional`）
  - `comp__components__xhySignUp__FeeSet`（`src/components/xhySignUp/FeeSet.vue`，确定性：`conditional`）
  - `comp__views__onlineTraining__exam__examScoreSetting`（`src/views/onlineTraining/exam/examScoreSetting.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `cert__certList`（参数：无，`src/views/onlineTraining/exam/examUpdate.vue#L924-L926`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__135Editor`：「考试配置」Tab 底部挂载 135Editor 富文本编辑器（id="editor"、:config-height="400"），v-model 绑定 form.description；保存前用 isEmptyRichText 校验非空，提交时经 fullTask.setCosUrl 转存 COS。（`src/views/onlineTraining/exam/examUpdate.vue#L221-L228`, `src/views/onlineTraining/exam/examUpdate.vue#L317`）
- **[shared_component_open]** `comp__components__xhySignUp__signUpSet`：「报名配置」Tab（v-if="hasExam"）挂载 sign-up-set（:subject-type="3"、:subject-id="id"），并通过 paySet 插槽追加会员折扣/任职折扣开关与开票项目名称输入；保存时读取其 getSignUpData()，成功后调用 savePaySetting。（`src/views/onlineTraining/exam/examUpdate.vue#L266-L288`, `src/views/onlineTraining/exam/examUpdate.vue#L768-L772`, `src/views/onlineTraining/exam/examUpdate.vue#L851-L852`）
- **[shared_component_open]** `comp__components__xhyPaySet__paySet`：「补考配置」中 form.resitEnable 为真时挂载 pay-set（:subject-type="11"、:subject-id="id"）配置补考支付方式；保存成功后由父组件调用其 savePaySetting 落库。（`src/views/onlineTraining/exam/examUpdate.vue#L296-L301`, `src/views/onlineTraining/exam/examUpdate.vue#L852`）
- **[shared_component_open]** `comp__components__xhySignUp__FeeSet`：「补考配置」中 form.resitEnable 为真时挂载 fee-set（:open-add-fee="false"、:is-resit="true"、:sign-up-id="hasTraining ? trainingSuId : signUpId"）维护补考费用项，保存时 getFeeList() 结果并入 params.feeList。（`src/views/onlineTraining/exam/examUpdate.vue#L298-L300`, `src/views/onlineTraining/exam/examUpdate.vue#L776-L778`）
- **[shared_component_open]** `comp__views__onlineTraining__exam__examScoreSetting`：页面尾部挂载两个 exam-score-setting 实例（ref=examScoreSetting / ref=simulationExamScoreSetting，@examSave 分别回写正式与模拟抽题设置），由两个「点击编辑」按钮调用其 Open() 打开。（`src/views/onlineTraining/exam/examUpdate.vue#L311-L312`, `src/views/onlineTraining/exam/examUpdate.vue#L929-L955`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：「考试配图」上传经 httpRequestCos 调用 cosUploadFileObj（typeName: examination，type: thumbImg）直传 COS，成功后写入 form.thumbImg。（`src/views/onlineTraining/exam/examUpdate.vue#L643-L651`, `src/views/onlineTraining/exam/examUpdate.vue#L333`）
- **[file_upload_cos]** `src/api/cos.js#uploadRichTextContent`：保存时 fullTask.setCosUrl(params.description) 会把富文本正文上传为 COS 文本（内容与首屏读取时的 htmlStr 相同则直接复用旧 COS 地址），再随 params.description 提交。（`src/views/onlineTraining/exam/examUpdate.vue#L844`, `src/utils/fullInput.js#L88-L104`）
- **[route_navigation]** `cert__certList`：「获得证书」右侧「去设置」按钮调用 goCert() 执行 $router.push({path: '/cert/certList'}) 跳转证书列表页。（`src/views/onlineTraining/exam/examUpdate.vue#L923-L927`）
- **[route_navigation]** `router.go(-1)`：「返 回」按钮与保存成功回调都调用 mixin.returnBack()，先 $closeTagView() 关闭页签再 $router.go(-1) 返回上一页。（`src/views/onlineTraining/exam/examUpdate.vue#L862`, `src/common/mixin.js#L423-L426`）
- **[api_mutation]** `/admin/examination/update`：「保 存」提交考试主体数据：有 params.id 时走 examinationUpdate（POST /examination/update，JSON 体），无 id 时走 examinationCreate（POST /examination/create）；知识竞赛/培训/继续教育复用场景分别改走各自 create/update 接口。（`src/views/onlineTraining/exam/examUpdate.vue#L823-L846`, `src/api/training.js#L122-L129`）
- **[storage_write]** `sessionStorage:newTrainingExamId`：培训考试（examType===4）且新增成功时 sessionStorage.setItem('newTrainingExamId', res.data)，供返回培训编辑页时自动选中该考试；本路由 examType 默认 1，该分支不触发。（`src/views/onlineTraining/exam/examUpdate.vue#L854-L857`）
- **[storage_write]** `sessionStorage:newContinueEducationExamId`：继续教育考试（examType===5）新增或编辑成功时 sessionStorage.setItem('newContinueEducationExamId', res?.data || params.id)；本路由 examType 默认 1，该分支不触发。（`src/views/onlineTraining/exam/examUpdate.vue#L858-L861`）
- **[other]** `src/utils/fullInput.js#FullTaskClass.getHtmlStr`：编辑态打开时若后端 description 是 txt 文件地址，fullTask.getHtmlStr 会先下载该 COS 文本再渲染为 HTML（oldDataMap 记录旧值用于保存时比对复用）。（`src/views/onlineTraining/exam/examUpdate.vue#L610`, `src/utils/fullInput.js#L57-L68`）

- **边界/异常**：未携带 query.id 直接进入（新增态） → created 中 id && await this.getDetail() 不执行，表单保持 data() 默认值（bitSwitch: 3、sourceType: 0、deployType: 0、deployAnswer: 1、simulationLimit: 1、formalLimit: 1）；保存时 params.id 为空，api 选择 examinationCreate。（`src/views/onlineTraining/exam/examUpdate.vue#L418-L455`, `src/views/onlineTraining/exam/examUpdate.vue#L500`, `src/views/onlineTraining/exam/examUpdate.vue#L842`）
- **边界/异常**：this.id 为空，或考试类型既非 hasExam 也非 hasTraining → getSignUpDetail 在第 510-511 行直接 return，不发 /admin/signUp/signInfo；培训考试（hasTraining）分支接口 errno !== 0 时静默返回不弹提示。（`src/views/onlineTraining/exam/examUpdate.vue#L509-L520`）
- **边界/异常**：/admin/examPaper/list 返回 errno !== 0 → getPaperList 直接 return，this.paperOptions 保持 []，试卷来源下「模拟试卷/正式试卷」无选项，且 form.paperId / simulationPaperId 的归一化不执行。（`src/views/onlineTraining/exam/examUpdate.vue#L555-L565`）
- **边界/异常**：题目来源为试卷但未选全试卷或分值未带入 → submit 提示「请完整选择试卷，系统将自动带入满分与及格分！」并 return，不发起保存请求。（`src/views/onlineTraining/exam/examUpdate.vue#L657-L661`）
- **边界/异常**：不公布考试结果（bitSwitch !== 1 && deployType === -1）却选择公布答案（deployAnswer === 1） → submit 提示「不公布考试结果时不能公布考试答案！」并中断保存。（`src/views/onlineTraining/exam/examUpdate.vue#L723-L726`）
- **边界/异常**：考试类型为仅模拟（params.bitSwitch === 1），或开始/结束时间未成对设置 → 仅模拟时 startTime/endTime 被强制置为 ""；否则开始与结束时间必须同时存在，只设其一时提示「请设置考试结束时间！」或「请设置考试开始时间！」。（`src/views/onlineTraining/exam/examUpdate.vue#L736-L745`）
- **边界/异常**：考试时长为负数或非正整数 → params.timeLimit < 0 时提示「考试时长不能为负数！」；!$positiveInteger(params.timeLimit) 时提示「考试时长应为正整数！」，均中断保存。（`src/views/onlineTraining/exam/examUpdate.vue#L747-L750`）
- **边界/异常**：开始时间晚于结束时间 → 补齐秒位后比较 new Date(startTime) > new Date(endTime)，提示「考试开始时间不允许大于结束时间，请重新进行设置！」并中断。（`src/views/onlineTraining/exam/examUpdate.vue#L752-L763`）
- **边界/异常**：报名配置组件返回 -1（内部校验不通过） → submit 中 signUpRes === -1 时直接 return，params.signUpInfo 与 feeList 不组装，考试主体不被保存。（`src/views/onlineTraining/exam/examUpdate.vue#L768-L770`）
- **边界/异常**：canShowSignConfirm 变为 false（如把「公布考试结果」改为「不公布」或「考试时间结束后公布」，或把考试类型改为「仅模拟」，或考试类型不属于正常考试/培训考试/继续教育考试） → watch 立即把 form.signConfirm 置 false；submit 中也会在提交前再做一次 if (!canShowSignConfirm) this.form.signConfirm = false，且仅 hasExam/hasTraining/hasContinueEducation 时写 params.signConfirm。注意 canShowSignConfirm 的判定是 Number(form.bitSwitch) !== 1：把考试类型改为「仅正式」（bitSwitch = 2）并不会让它变为 false，只有改为「仅模拟」（bitSwitch = 1）、deployType !== 0（不公布或考试时间结束后公布）或考试类型不属于那三种时才会变 false。（`src/views/onlineTraining/exam/examUpdate.vue#L394-L398`, `src/views/onlineTraining/exam/examUpdate.vue#L712-L731`, `src/views/onlineTraining/exam/examUpdate.vue#L387-L391`）
- **边界/异常**：首屏详情已带正式/模拟题库（initialFormalBanksConfigured / initialSimulationBanksConfigured 为真） → formalBankSelectDisabled / simulationBankSelectDisabled 计算属性生效，对应题库下拉被 :disabled 锁定，且「点击编辑」打开抽题设置时 readonly 传 true——避免已有配置在错误入口被改写；复制产生的新考试初次进入无题库，不会锁定。（`src/views/onlineTraining/exam/examUpdate.vue#L373-L386`, `src/views/onlineTraining/exam/examUpdate.vue#L933-L934`）
- **边界/异常**：保存过程中 135Editor 内容为空（仅 br/nbsp 等无可见正文） → isEmptyRichText(form.description) 为真，提示「请输入考试前言！」并中断保存。（`src/views/onlineTraining/exam/examUpdate.vue#L710`, `src/utils/fullInput.js#L10-L23`）
- **边界/异常**：保存时富文本转存 COS 或考试主体保存请求在请求层失败（Promise reject） → params.description = await fullTask.setCosUrl(params.description) 被 reject 时 submit 在 await 处中断、api 不会调用；api(params) 只挂 .then 没有 .catch，请求 reject 时成功回调里的消息提示、savePaySetting 落库、sessionStorage 回写与 returnBack() 都不会执行，submit 的异步错误无人接住（未捕获 rejection），页面只可能看到全局 axios 拦截器的网络错误提示。（`src/views/onlineTraining/exam/examUpdate.vue#L844-L863`, `src/utils/fullInput.js#L88-L104`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：保存接口按 hasRace/hasTraining/hasContinueEducation 拆出四组写入分支，本路由直接挂载组件且不传 examType（默认 1），运行时只会走 else 分支 examinationCreate / examinationUpdate，另外三条分支仅当组件被 trainingExamEdit / raceExamEdit / continueEducationExamEdit 复用时才生效。（`src/views/onlineTraining/exam/examUpdate.vue#L823-L846`）
- **[conditional_shared_component]**（`refId=None`）：sign-up-set（内部 getSignUpInfo）、pay-set（paySettingSave/paySettingDetail/chamberPayInfo/getCorporateAccount）、fee-set（signUpUpdateFee/signUpFeeList/feeTypes/feeList）、exam-score-setting（dailyGetExaminationSetting/getExaminationSettingByBank）四个共享组件的内部交互与请求由组件自身发起，未展开在本页切片；本页只描述其挂载条件与父组件对 ref 方法（getSignUpData/getFeeList/savePaySetting/Open）的调用。（`src/views/onlineTraining/exam/examUpdate.vue#L268-L312`）
