# `/column/continueEducationEdit` — 平台版块 > 继续教育编辑

- **`pageId`**：`column__continueEducationEdit` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/continueEducation/continueEducationEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2937-L2945`

## 一、页面概览

「继续教育编辑」页（/column/continueEducationEdit，菜单归属「平台版块 -> 继续教育编辑」）以四个 Tab 承载继续教育项目的完整配置：项目信息（年度、名称、配图、报名证书、获得证书、项目简介富文本）、课程套餐（由子组件 CoursePackage 承担套餐增删改名、套餐内课程与考试配置、会员/非会员费用）、报名表单（共享组件 xhy-form）、报名缴费（共享组件 sign-up-set，内部再挂 pay-set）。created 先并发拉取证书列表与项目详情，「课程套餐」Tab 首次点击时才懒加载子组件，其 watch eduId(immediate) 串行执行 getExamList → getPackageList → loadPackageDetail。页面在左侧菜单中的显隐由后端 res.path 动态重算，但不拦截已登录管理员的 URL 直达；从本页可跳转到课程编辑页 column__continueEducationTrainingEdit、课程内容页 training__classes 与继续教育考试编辑页 column__continueEducationExamEdit。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「平台版块 -> 继续教育编辑」可直达 /column/continueEducationEdit；常规入口是继续教育项目列表 continueEducationList.vue 的「添加项目」handleAdd()（router.push({path: '/column/continueEducationEdit'})，无 query → 新增态）与列表行内「编辑」handleEdit(row)（追加 query {id: row.id} → 编辑态）。已登录管理员也可直接输入 URL 访问。
- **URL 参数**：id=继续教育项目 ID（源码 L195 从 $route.query 解构赋给 this.id）；非空时 created 调用 getDetail() 并解锁「课程套餐」「报名表单」Tab，为空时「项目信息」的项目年度默认取当年并走新增提交；从课程编辑/考试编辑页返回时，本页未启用 keep-alive（Home.vue 的 keep-alive 被注释），组件会重建：created 仍从 $route.query 取 id 并重新拉取详情，再由 sessionStorage 的 continueEducationTab（id+tab，仅当其中的 id 与 $route.query.id 相等时生效）恢复上次所在 Tab；课程套餐内再由 continueEducationPkgId 恢复套餐选择、由继续教育考试 ID 恢复刚新建的考试选择

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/continueEducationEdit`） · 静态隐藏：`True`
- 静态路由表在 src/router/index.js L2937-L2945 中为该路由声明了 meta.hidden: true，但未配置 meta.adminPerm，也不在 permission.js 的任何硬编码隐藏名单内
- 运行时由 permission.js 的 getAddRoute（L42-L44）用后端返回的 res.path 重算 child.meta.hidden：后端下发该路径时 hidden 置为 false、左侧菜单显示，未下发时 hidden 为 true、左侧菜单不显示；该计算只决定左侧导航是否展示
- 菜单标题为「继续教育编辑」并挂在「平台版块」父级下，父级 hidden 由子级是否全部隐藏反推（L45-L49）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 白名单内（isWhiteList: false），且要求登录：beforeEach 在 permission.js L160 校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login', query}) 重定向到登录页
- 登录后 loadChamberRoutes() 拉取协会详情并 router.addRoutes 全量注册动态路由；注册完成后 beforeEach（L170-L178）只按登录态与 to.matched[].meta.adminPerm 拦截，本路由未配置 meta.adminPerm，因此不拦截已登录管理员的 URL 直达
- 本页不按后端菜单路径拦截直达：res.path 只用于 meta.hidden 计算（左侧导航显隐），不影响 /column/continueEducationEdit 的路由注册与访问判定；proRouter 的子路由裁剪黑名单 productNot（L11）为空数组，当前不裁剪任何路由

### 2.3 页内控件门控（`uiElementGuards`）
- 「课程套餐」Tab 的可用条件为 :disabled="!id"（L87），无 id 时整块禁用；「报名表单」Tab 同样 :disabled="!id"（L96）
- 「报名缴费」Tab 未设置 :disabled（L107-L112），新增态下也可进入并填写费用说明
- 课程套餐子组件渲染条件为 v-if="id && coursePackageLoaded"（L92）：id 非空且首次点击「课程套餐」Tab（或由 sessionStorage 恢复 activeTab==='package'）后 coursePackageLoaded 才为 true
- 报名表单 Tab 内的 xhy-form 渲染条件为 v-if="signUpInfo.formId"（L101-L103），项目详情未返回 signUpInfo.formId 时该 Tab 内容为空
- 报名缴费 Tab 内的 sign-up-set 始终挂载（L114-L115），其内部 pay-set 仅在 paySetType 有值（subjectType=5 映射为 13）时渲染
- 项目简介的富文本抽屉由 :visible.sync="descEditor.visible" 控制，标题固定为「项目简介」、size 840、editor-height 580（L68-L76）
- CoursePackage 内部：套餐 Tab 条 v-if="packageList.length > 0"（L5）；套餐内容区 v-if="packageList.length > 0 && currentPackage.id"（L25）；课程表 v-if="(currentPackage.courseList || []).length"（L34），为空时显示「暂无课程」空态（L68-L70）；考试信息块 v-if="currentExamInfo"（L105-L114）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：11 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 12 处前端调用点全部命中后端契约（对应 11 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 从 $route.query 解构 id 并赋给 this.id，随后调用 getCertList()：以 shId: this.$getShId() 请求 GET /admin/cert/certList，过滤掉 templateId === -1 的模板后组装成「个人证书（type===2）」「单位证书（type===1）」两级 el-cascader 选项。（覆盖 `callId`: column__continueEducationEdit__c009__certList）；结果：报名证书 / 获得证书两个级联选择框获得可选项；该请求与随后的详情请求按源码顺序同步发起、无 await 阻塞、异步并发完成（L195-L199）。 （证据：`src/views/column/continueEducation/continueEducationEdit.vue#L194-L199`, `src/views/column/continueEducation/continueEducationEdit.vue#L223-L247`）
2. **[created]** 条件：仅在 $route.query.id 为真值时（L198 的 if (id) 分支） → 调用 getDetail()：以 {id: this.id, shId: this.$getShId()} 请求 GET /admin/continueEducation/detail，errno!==0 时仅 warning 提示并中止；成功后先用 fullTask.getHtmlStr(res.description) 把 COS 文本还原成富文本 HTML，再回填 formObj（id/title/thumbImg/description/eduYear/publishStatus），并在 res.signUpInfo 存在时同步 certId、needCertId、feeDesc 与 signUpInfo。（覆盖 `callId`: column__continueEducationEdit__c010__continueEducationDetail）；结果：编辑态下四个 Tab 的表单数据就绪；res.signUpInfo.formId 决定「报名表单」Tab 内 xhy-form 是否渲染，eduYear 被强制转成字符串以免年度选择器回显 1970 年。 （证据：`src/views/column/continueEducation/continueEducationEdit.vue#L198-L199`, `src/views/column/continueEducation/continueEducationEdit.vue#L249-L271`, `src/utils/fullInput.js#L57-L68`）
3. **[created]** 条件：无条件（else 分支仅在无 id 时执行） → 无 id 时把 formObj.eduYear 置为 String(new Date().getFullYear())；随后读取 sessionStorage 的 continueEducationTab（JSON.parse），当 tabObj.tab 存在且 tabObj.id === this.id 时恢复 this.activeTab，若恢复出来的 Tab 是 'package' 则同时把 coursePackageLoaded 置为 true。；结果：从课程/考试编辑页返回本页时自动回到上次所在 Tab，并因 coursePackageLoaded=true 直接渲染 CoursePackage 子组件。 （证据：`src/views/column/continueEducation/continueEducationEdit.vue#L200-L213`）
4. **[watch_immediate]** 条件：仅在 CoursePackage 已挂载（父级 id 非空且 coursePackageLoaded 为 true，v-if="id && coursePackageLoaded"）且 eduId 有值时，watch eduId 的 immediate handler 触发 init() → init() 第一步 await this.getExamList()：以 {shId: this.$getShId(), title: title || ''} 请求 GET /admin/continueEducation/examList，把返回的 res.data 按 id 去重后 concat 进 examList（供考试配置下拉与考试信息展示使用）。（覆盖 `callId`: column__continueEducationEdit__c003__continueEducationExamList）；结果：考试列表就绪；errno!==0 时 warning 提示 res.errmsg，examList 保持原值。本步与下一步为 await 串行依赖，必须前一步完成才发起下一步（L326-L328）。 （证据：`src/views/column/continueEducation/components/CoursePackage.vue#L309-L318`, `src/views/column/continueEducation/components/CoursePackage.vue#L326-L328`, `src/views/column/continueEducation/components/CoursePackage.vue#L392-L406`）
5. **[watch_immediate]** 条件：仅在 await getExamList() 完成后（同一 init() 内的串行第二步） → await this.getPackageList()：以 {educationId: String(this.eduId), shId: this.$getShId()} 请求 GET /admin/continueEducation/packageList，成功后把 res.data 映射为带 courseList: [] 占位的套餐数组赋给 packageList。（覆盖 `callId`: column__continueEducationEdit__c001__continueEducationPackageList）；结果：套餐 Tab 条渲染（v-if="packageList.length > 0"）；errno!==0 时 warning res.errmsg（无文案时回退「获取套餐列表失败」）后 return，但该 return 只结束 getPackageList 自身、init() 仍会继续往下执行：默认（无 sessionStorage 缓存且 packageList 为空）不会设置 pkgId，从而跳过 loadPackageDetail，仅继续执行 checkNewExamOrTraining；若 sessionStorage 的 continueEducationPkgId 命中同一 eduId，init() 仍会赋 pkgId 并调用 loadPackageDetail，而 loadPackageDetail 在 if (!pkg) return 之前已执行 pkg.courseList = []（L366-L368），此时 packageList 为空、pkg 为 undefined，会抛 TypeError。 （证据：`src/views/column/continueEducation/components/CoursePackage.vue#L326-L328`, `src/views/column/continueEducation/components/CoursePackage.vue#L346-L362`, `src/views/column/continueEducation/components/CoursePackage.vue#L364-L368`）
6. **[watch_immediate]** 条件：仅在 packageList 已加载完成后；loadPackageDetail 仅在 this.pkgId 非空时调用 → 读取 sessionStorage 的 continueEducationPkgId：命中且 pkgObj.id === this.eduId 时先 removeItem 并沿用 pkgObj.pkgId，否则取 packageList[0].id 作为 pkgId；随后 if (this.pkgId) await this.loadPackageDetail(this.pkgId)，以 {packageId, shId} 请求 GET /admin/continueEducation/packageDetail，命中后把 {...pkg, ...res.data} 赋给 currentPackage 并按 examinationId 决定是否加载考试信息。（覆盖 `callId`: column__continueEducationEdit__c002__continueEducationPackageDetail）；结果：默认选中上次编辑的套餐（无缓存则选第一个），套餐内容区渲染（v-if="packageList.length > 0 && currentPackage.id"）并回填会员/非会员费用、学时、学分、课程列表与考试；examinationId 为空时 currentExamInfo 置 null，否则由 examList 计算考试信息。 （证据：`src/views/column/continueEducation/components/CoursePackage.vue#L330-L341`, `src/views/column/continueEducation/components/CoursePackage.vue#L364-L390`）
7. **[watch_immediate]** 条件：仅在 init() 末尾（loadPackageDetail 完成后）执行 → checkNewExamOrTraining() 读取 sessionStorage 的 newContinueEducationExamId；存在时先 removeItem 清除标记，再在 examList 中查找该考试，命中（examExists 为真）才把 currentPackage.examinationId 设为该 ID 并调用 loadExamInfoFromList 刷新考试信息展示。；结果：从「添加继续教育考试」页返回后自动选中刚创建的考试；因该考试已存在于 examList 中，此流程不再发起 examList 请求。 （证据：`src/views/column/continueEducation/components/CoursePackage.vue#L343`, `src/views/column/continueEducation/components/CoursePackage.vue#L408-L420`, `src/views/column/continueEducation/components/CoursePackage.vue#L725-L748`）

## 四、用户核心交互流

### 切换 Tab 并懒加载课程套餐（`flow_switch_tab`）
- **触发入口**：`顶部 Tab（项目信息 / 课程套餐 / 报名表单 / 报名缴费）` / `@tab-click="onTabClick"`（`src/views/column/continueEducation/continueEducationEdit.vue#L3`）
- **前置条件**：「课程套餐」「报名表单」Tab 的 :disabled="!id" 不成立（即已带 id 进入编辑态）
  1. 条件：仅在 tab.name === 'package' 且 !this.coursePackageLoaded 时 → onTabClick(tab) 把 coursePackageLoaded 置为 true，v-if="id && coursePackageLoaded" 成立后挂载 CoursePackage 并传入 :edu-id="id"，子组件 watch eduId(immediate) 随即启动 init() 串行拉取考试列表、套餐列表与套餐详情。 → 结果：课程套餐面板首次展示时才有套餐相关网络请求（考试列表 → 套餐列表 → 套餐详情）；「报名表单」面板内的 xhy-form 仍受 v-if="signUpInfo.formId" 控制，「报名缴费」面板内的 sign-up-set 始终挂载。 （`src/views/column/continueEducation/continueEducationEdit.vue#L3`, `src/views/column/continueEducation/continueEducationEdit.vue#L87-L104`, `src/views/column/continueEducation/continueEducationEdit.vue#L215-L221`）

### 编辑项目简介富文本（`flow_edit_description`）
- **触发入口**：`「点击编辑」（项目简介行）` / `@click="openDescEditor"`（`src/views/column/continueEducation/continueEducationEdit.vue#L66-L67`）
- **前置条件**：当前处于「项目信息」Tab
  1. 条件：无条件 → openDescEditor() 把 formObj.description 复制到 descEditor.content，并把 descEditor.visible 置为 true 打开共享抽屉组件 RichTextDrawer（内含 135Editor）。 → 结果：右侧滑出「项目简介」富文本抽屉（size 840、editor-height 580、wrapperClosable=false）。 （`src/views/column/continueEducation/continueEducationEdit.vue#L68-L76`, `src/views/column/continueEducation/continueEducationEdit.vue#L273-L277`）
  2. 条件：仅在抽屉内点击「确定」时（@confirm）；点击「取消」走 @cancel → confirmDescEditor() 把 descEditor.content 回写到 formObj.description 并关闭抽屉（visible=false）；cancelDescEditor() 仅关闭抽屉、不写回内容。 → 结果：项目简介在本地更新；真正落库要等「项目信息」Tab 的「确定」，届时正文会先经 fullTask.setCosUrl 上传为 COS 文本。 （`src/views/column/continueEducation/continueEducationEdit.vue#L279-L288`, `src/components/util/RichTextDrawer.vue#L17-L22`）

### 保存项目信息（含报名证书与报名表单数据）（`flow_save_project`）
- **触发入口**：`「确定」（项目信息 Tab 底部）` / `@click="confirmUpdate()"`（`src/views/column/continueEducation/continueEducationEdit.vue#L80-L83`）
- **前置条件**：项目年度、项目名称、项目配图三项必填校验通过；报名缴费组件 sign-up-set 的 getSignUpData() 未返回 -1（参数积分与人数限制校验通过）
  1. 条件：无条件 → confirmUpdate() 依次校验：!this.formObj.eduYear → 「请选择项目年度！」；!this.formObj.title → 「请输入项目名称！」；!this.formObj.thumbImg → 「请上传项目配图！」，任一不满足即 $message.warning 并 return。 → 结果：校验不通过时不发起任何写请求。 （`src/views/column/continueEducation/continueEducationEdit.vue#L300-L303`）
  2. 条件：无条件 → 取 let signUpRes = this.$refs.signUp?.getSignUpData() || -1，若 === -1 直接 return；否则只取其中的 signUpRes.signUpInfo 组装报名配置——sign-up-set 同时返回的 feeList（费用项）在本页 confirmUpdate 中并未被使用。 → 结果：报名表单/缴费配置合法时继续提交；参数积分或人数限制非法时由 sign-up-set 内部提示并中止本次保存。 （`src/views/column/continueEducation/continueEducationEdit.vue#L305-L306`, `src/components/xhySignUp/signUpSet.vue#L113-L134`）
  3. 条件：无条件 → 组装 params：{...formObj, shId, publishStatus: true, signUpInfo: {...signUpRes.signUpInfo, shId, certId: this.certId || 0, needCertId: this.needCertId || 0, feeDesc}}；signUpInfo.id 存在时回填 params.signUpInfo.id，this.id 存在时回填 params.id，并把 eduYear 由字符串转 Number。 → 结果：得到同时包含项目信息与报名配置的完整提交参数（publishStatus 恒为 true）。 （`src/views/column/continueEducation/continueEducationEdit.vue#L308-L324`）
  4. 条件：无条件 → 执行 params.description = await fullTask.setCosUrl(params.description)（fieldKey 默认 'default'，与 getDetail 中 fullTask.getHtmlStr(res.description) 记录旧值的 key 一致）：正文为空返回空串、已是 COS 地址原样返回；正文与 getHtmlStr 阶段记入 oldDataMap 的 htmlStr 相同且已有 cosUrl 时直接返回旧 COS 地址、不再上传（编辑态未改简介就点「确定」即走此复用分支）；其余情况才调用 uploadRichTextContent({content}) 上传为 COS 文本并回写地址。 → 结果：项目简介以 COS 地址形式随表单提交。 （`src/views/column/continueEducation/continueEducationEdit.vue#L325`, `src/utils/fullInput.js#L88-L104`）
  5. 条件：无条件 → 按 params.id 选择接口：有 id 用 continueEducationUpdate，无 id 用 continueEducationAdd，await 调用后以 res.errno === 0 选择 success/warning 提示 res.errmsg；errno !== 0 时 return，成功则调用 returnBack() 返回上一页。（`callId`: column__continueEducationEdit__c011__continueEducationAdd, column__continueEducationEdit__c012__continueEducationUpdate） → 结果：保存成功后关闭当前标签页视图并 router.go(-1) 回退；失败时停留本页展示后端错误文案。 （`src/views/column/continueEducation/continueEducationEdit.vue#L327-L334`, `src/common/mixin.js#L423-L426`）

### 报名缴费 Tab 中保存支付设置并提交项目信息（`flow_save_fee_tab`）
- **触发入口**：`「确定」（报名缴费 Tab 底部）` / `@click="confirmUpdateSignUp()"`（`src/views/column/continueEducation/continueEducationEdit.vue#L125-L128`）
- **前置条件**：当前处于「报名缴费」Tab，页面内 sign-up-set（含内部 pay-set）已渲染
  1. 条件：无条件 → confirmUpdateSignUp() 先执行 await this.$refs.signUp?.savePaySetting()（未传 id），但 sign-up-set 的 savePaySetting(id) 既非 async、也没有 return 内部 this.$refs.paySet?.savePaySetting(id) 的 Promise，调用后同步返回 undefined——这句 await 只等一个微任务、不构成任何等待；紧接着立即执行 this.confirmUpdate()（同样未 await），走与「项目信息」Tab 相同的校验与保存链路。下游 pay-set 的 async savePaySetting 内部还要先 await this.getParams(id)（其中对 payInstruction / payFinishedPopupTip 各调用一次 fullTask.setCosUrl，可能触发 COS 上传），随后对 paySettingSave(params) 只挂 .then()、既不 await 也不 return。 → 结果：支付设置与项目信息是并发发起的两次写请求，并非串行等待前者完成：confirmUpdate 立即进入校验、组装并 await continueEducationAdd/continueEducationUpdate，保存成功即 returnBack()（$closeTagView + router.go(-1)）回退上一页，此时 paySettingSave 的响应可能尚未返回；项目信息链路按 errno 提示成功/失败，而支付设置链路在本页 subjectType=13 下成功不弹提示（paySet 只在 subjectType===1 时提示成功）、仅 errno!==0 时提示「支付设置保存失败」；两条链路互不阻塞、也不相互回滚。 （`src/views/column/continueEducation/continueEducationEdit.vue#L336-L339`, `src/components/xhySignUp/signUpSet.vue#L135-L137`, `src/components/xhyPaySet/paySet.vue#L328-L341`, `src/components/xhySignUp/signUpSet.vue#L14-L19`）

### 上传项目配图到 COS（`flow_upload_thumb`）
- **触发入口**：`「项目配图」右侧的上传按钮` / `:before-upload="beforeUploadMixin" + :http-request="httpRequestCos"`（`src/views/column/continueEducation/continueEducationEdit.vue#L24-L36`）
- **前置条件**：el-upload 的 :accept="acceptImgMixin"（image/gif,image/jpeg,image/png,image/jpg,image/bmp）
  1. 条件：无条件（选中文件后先执行） → beforeUploadMixin(file) 校验 file.type 必须在 acceptImgMixin 列表内，否则提示「上传图片只能是 JPG/JPEG/PNG/BMP/GIF 格式！」并 return false；file.size / 1024 / 1024 > 20 时提示「单张照片不能超过20M！」并 return false。 → 结果：格式或体积不合规时上传被拦截，formObj.thumbImg 不变。 （`src/common/mixin.js#L433-L444`, `src/common/mixin.js#L211`）
  2. 条件：仅在 beforeUploadMixin 未返回 false 时 → httpRequestCos({file}) 调用 cosUploadFileObj({filePath: file, typeName: 'continueEducation', type: 'thumbImg'}) 直传 COS，成功回调把返回地址写入 formObj.thumbImg。 → 结果：配图上传成功并立即在 el-image 中预览（v-if="formObj.thumbImg"）。 （`src/views/column/continueEducation/continueEducationEdit.vue#L290-L298`）

### 添加课程套餐（`flow_add_package`）
- **触发入口**：`「添加套餐」` / `@click="addPackage"`（`src/views/column/continueEducation/components/CoursePackage.vue#L18-L21`）
- **前置条件**：课程套餐 Tab 已加载（packageList 至少发起过一次请求）
  1. 条件：无条件 → addPackage() 把 editPackageId 置为 null、packageTitle 清空，并打开套餐弹窗（packageDialogVisible=true，标题为「添加套餐」）。 → 结果：弹出套餐名称输入弹窗。 （`src/views/column/continueEducation/components/CoursePackage.vue#L232-L247`, `src/views/column/continueEducation/components/CoursePackage.vue#L490-L495`）
  2. 条件：点「确定」时先校验：名称非空且不与其它套餐重名（p.title === this.packageTitle && p.id !== this.editPackageId） → confirmPackage() 在添加模式下以 {educationId: String(this.eduId), shId, title: this.packageTitle} 调用 POST /admin/continueEducation/package/add。（`callId`: column__continueEducationEdit__c006__continueEducationPackageAdd） → 结果：errno!==0 时 warning「添加套餐失败」；成功时提示「添加成功」、关闭弹窗，并用 res.data 作为新套餐 ID 选中它。 （`src/views/column/continueEducation/components/CoursePackage.vue#L505-L516`, `src/views/column/continueEducation/components/CoursePackage.vue#L537-L557`）
  3. 条件：仅在 package/add 返回 errno === 0 时（添加成功分支） → 先无条件 await this.getPackageList() 刷新套餐列表（该行位于 if (newId) 之前）；随后仅当 const newId = res.data 为真值时把 this.pkgId 置为 String(newId) 并调用 loadPackageDetail(this.pkgId)（未 await）加载该套餐详情。（`callId`: column__continueEducationEdit__c001__continueEducationPackageList, column__continueEducationEdit__c002__continueEducationPackageDetail） → 结果：套餐 Tab 条刷新并自动切到新建套餐，内容区展示空课程与待填费用；若添加接口未返回 newId，则仅刷新列表，不切换套餐也不加载详情。 （`src/views/column/continueEducation/components/CoursePackage.vue#L551-L556`）

### 修改套餐名称（Tab 上的编辑图标）（`flow_rename_package`）
- **触发入口**：`套餐 Tab 标题后的编辑图标（el-icon-edit）` / `@click.stop="openEditDialog(pkg)"`（`src/views/column/continueEducation/components/CoursePackage.vue#L11-L15`）
- **前置条件**：套餐 Tab 条渲染条件 v-if="packageList.length > 0" 成立
  1. 条件：无条件 → openEditDialog(pkg) 把 editPackageId 置为该套餐 id、packageTitle 置为 pkg.title，并打开弹窗（标题为「修改套餐名称」）。 → 结果：弹窗进入编辑模式并回填原套餐名称。 （`src/views/column/continueEducation/components/CoursePackage.vue#L232-L240`, `src/views/column/continueEducation/components/CoursePackage.vue#L497-L502`）
  2. 条件：名称校验通过且 editPackageId 非空时 → confirmPackage() 走编辑分支，以 {id: pkg.id, educationId: String(this.eduId), shId, title: this.packageTitle} 调用 POST /admin/continueEducation/package/update。（`callId`: column__continueEducationEdit__c005__continueEducationPackageUpdate） → 结果：errno!==0 时 warning「修改失败」；成功时提示「修改成功」、关闭弹窗并就地更新 pkg.title（不再重新拉取套餐列表）。 （`src/views/column/continueEducation/components/CoursePackage.vue#L518-L536`）

### 删除课程套餐（Tab 上的关闭图标）（`flow_remove_package`）
- **触发入口**：`套餐 Tab 标题后的关闭图标（el-icon-close）` / `@click.stop="removePackage(pkg)"`（`src/views/column/continueEducation/components/CoursePackage.vue#L11-L15`）
- **前置条件**：套餐 Tab 条渲染条件 v-if="packageList.length > 0" 成立；二次确认弹窗 this.$confirm('确定要删除该套餐吗？', '提示', {type: 'warning'}) 被确认
  1. 条件：仅在 $confirm 被确认时（取消则 catch 后直接 return） → 以 {packageId: pkg.id} 调用 POST /admin/continueEducation/package/delete。（`callId`: column__continueEducationEdit__c004__continueEducationPackageDelete） → 结果：errno!==0 时 warning「删除失败」并保留套餐；成功时提示「删除成功」并刷新列表。 （`src/views/column/continueEducation/components/CoursePackage.vue#L467-L480`）
  2. 条件：仅在删除成功且刷新后 packageList.length > 0 → 重新调用 getPackageList() 获取套餐列表，把 pkgId 指向第一个套餐并 await loadPackageDetail(this.pkgId) 加载其详情。（`callId`: column__continueEducationEdit__c001__continueEducationPackageList, column__continueEducationEdit__c002__continueEducationPackageDetail） → 结果：删除后自动切换到剩余的第一个套餐；若已无套餐则 packageList 为空，内容区让位给「暂无套餐，请点击"添加套餐"按钮创建」空态。 （`src/views/column/continueEducation/components/CoursePackage.vue#L481-L487`, `src/views/column/continueEducation/components/CoursePackage.vue#L166-L169`）

### 切换套餐并加载其课程/考试配置（`flow_switch_package`）
- **触发入口**：`套餐 Tab 条（el-tabs）` / `@tab-click="onTabClick"`（`src/views/column/continueEducation/components/CoursePackage.vue#L5-L17`）
- **前置条件**：至少存在一个套餐（packageList.length > 0）
  1. 条件：无条件 → onTabClick(tab) 取 tab.name 作为 packageId，await this.loadPackageDetail(packageId)：以 {packageId, shId} 请求 GET /admin/continueEducation/packageDetail 并覆盖 currentPackage。（`callId`: column__continueEducationEdit__c002__continueEducationPackageDetail） → 结果：内容区切换到目标套餐：课程列表、会员/非会员费用、学时学分、考试配置与考试信息全部按该套餐详情重绘。 （`src/views/column/continueEducation/components/CoursePackage.vue#L460-L465`, `src/views/column/continueEducation/components/CoursePackage.vue#L364-L390`）

### 为套餐添加/移除课程（`flow_manage_courses`）
- **触发入口**：`「+添加课程」与课程行的「移除」` / `@click="openCourseDialog" / @click="removeCourse(index)"`（`src/views/column/continueEducation/components/CoursePackage.vue#L30-L64`）
- **前置条件**：内容区渲染条件 v-if="packageList.length > 0 && currentPackage.id" 成立；「移除」按钮所在课程表 v-if="(currentPackage.courseList || []).length" 成立
  1. 条件：无条件 → openCourseDialog() 重置 coursePage=1、清空 courseSearchKey 与 selectedCourses，await getCourseList() 以 {shId, title: courseSearchKey || '', page, size} 请求 GET /admin/continueEducation/courseList，再打开「选择课程」弹窗。（`callId`: column__continueEducationEdit__c008__continueEducationCourseList） → 结果：弹窗内课程表按接口返回渲染：若 res.data 为 {list, total} 分页格式则取 list/total，否则按数组兼容把 total 记为数组长度。 （`src/views/column/continueEducation/components/CoursePackage.vue#L624-L661`）
  2. 条件：仅在课程名搜索（回车/@click）、页码变化或每页条数变化时 → searchCourses() 重置 coursePage=1 后调用 getCourseList()；handleCoursePageChange() 直接调用 getCourseList()；handleCourseSizeChange() 先把 coursePage 重置为 1 再调用 getCourseList()。（`callId`: column__continueEducationEdit__c008__continueEducationCourseList） → 结果：弹窗内课程列表按搜索词与分页重新加载（getCourseList 内部用 courseLoading 控制表格 loading）。 （`src/views/column/continueEducation/components/CoursePackage.vue#L185-L223`, `src/views/column/continueEducation/components/CoursePackage.vue#L663-L678`）
  3. 条件：仅在点击「确定添加」时 → confirmAddCourses() 先校验 selectedCourses 非空（否则「请选择要添加的课程」），再按当前套餐 courseList 的 id 集合（existIds）过滤掉已存在的课程；若无新增则提示「所选课程已存在」，否则把新课程合并进 currentPackage.courseList、关闭弹窗并提示「添加成功」。 → 结果：课程只在本地挂到当前套餐上，需再点「保存套餐」才落库。 （`src/views/column/continueEducation/components/CoursePackage.vue#L685-L705`）
  4. 条件：无条件下可点击「移除」 → removeCourse(index) 直接执行 currentPackage.courseList.splice(index, 1)，把该课程从当前套餐内存列表中移除。 → 结果：课程从表格中消失（仅本地变更），同样要「保存套餐」后才持久化；课程行支持拖拽排序（draggable v-model="currentPackage.courseList"）。 （`src/views/column/continueEducation/components/CoursePackage.vue#L40-L67`, `src/views/column/continueEducation/components/CoursePackage.vue#L707-L713`）

### 保存套餐费用、学时与课程配置（`flow_save_package`）
- **触发入口**：`「保存套餐」` / `@click="saveCurrentPackage"`（`src/views/column/continueEducation/components/CoursePackage.vue#L159-L162`）
- **前置条件**：currentPackage 存在且 currentPackage.id 非空；会员费用、非会员费用均非空且通过 isPriceValidate（最多 2 位小数）；学时/学分若填写须为非负数且最多 2 位小数
  1. 条件：无条件 → saveCurrentPackage() 校验 memberFee（空→「请输入会员费用」，isPriceValidate 不过→「请输入正确的会员费用（最多2位小数）」）与 noMemberFee（空→「请输入非会员费用」，格式不过→「请输入正确的非会员费用（最多2位小数）」）；再用 optNum 归一化 classHours / studyCredit，非空时校验非负且最多 2 位小数，否则分别提示学时/学分文案。 → 结果：任一校验失败立即 $message.warning 并终止，不发请求。 （`src/views/column/continueEducation/components/CoursePackage.vue#L560-L600`）
  2. 条件：无条件 → 组装参数 {id, educationId: String(this.eduId), shId, title, memberFee: Number(...), noMemberFee: Number(...), classHours, studyCredit, courseIds: (courseList || []).map(c => c.id), examinationId: examinationId || '0'}（feeId 存在时附带），调用 POST /admin/continueEducation/package/update。（`callId`: column__continueEducationEdit__c007__continueEducationPackageUpdate） → 结果：errno!==0 时 warning「保存失败」；成功时提示「保存成功」，课程顺序与费用即时落库。 （`src/views/column/continueEducation/components/CoursePackage.vue#L602-L622`）

### 为套餐选择继续教育考试并展示考试信息（`flow_change_exam`）
- **触发入口**：`「考试配置」下拉（placeholder「请选择考试」）` / `@change="onExamChange"`（`src/views/column/continueEducation/components/CoursePackage.vue#L75-L100`）
- **前置条件**：内容区渲染条件 v-if="packageList.length > 0 && currentPackage.id" 成立
  1. 条件：无条件 → onExamChange(examId)：examId 有值时调用 loadExamInfoFromList(examId)，为空时把 currentExamInfo 置为 null。 → 结果：清空考试后考试信息块（v-if="currentExamInfo"）隐藏。 （`src/views/column/continueEducation/components/CoursePackage.vue#L715-L722`）
  2. 条件：仅在 examList 中找不到该 examId 时（考试由他处新建、列表尚未同步） → loadExamInfoFromList 先 await this.getExamList(examName) 补拉 GET /admin/continueEducation/examList，再在刷新后的 examList 中重新查找该考试；从下拉 @change 进入时只传了 examId、examName 为 undefined，因此 title 传空串即拉全量列表，只有由 loadPackageDetail 进入时才会带上 currentPackage.examinationName（该字段缺失时同样是 undefined → 拉全量）。（`callId`: column__continueEducationEdit__c003__continueEducationExamList） → 结果：补拉后按 id 命中考试；仍查不到时后续读取 exam.bitSwitch 会抛错（该路径无 try/catch）。 （`src/views/column/continueEducation/components/CoursePackage.vue#L725-L735`）
  3. 条件：仅在已取得 exam 对象时 → 按 bitSwitch（1=仅模拟考试、2=仅正式考试、3=模拟+正式考试，缺省按 2）计算 mockCount / formalCount，并组装 currentExamInfo = {totalScore: exam.fullCredit, passScore: exam.passCredit, mockCount, formalCount}，数量为 -1 时显示「不限」、否则显示「N次」。 → 结果：考试信息块展示满分、及格分、模拟考试次数、正式考试次数；该考试 ID 随「保存套餐」以 examinationId 落库。 （`src/views/column/continueEducation/components/CoursePackage.vue#L736-L748`, `src/views/column/continueEducation/components/CoursePackage.vue#L104-L114`）

### 从选课弹窗创建新课程或编辑既有课程（`flow_go_training`）
- **触发入口**：`「创建课程」与课程行「编辑」` / `@click="goTraining()" / @click="goTraining(row)"`（`src/views/column/continueEducation/components/CoursePackage.vue#L190-L209`）
- **前置条件**：仅在「选择课程」弹窗内可触发
  1. 条件：无条件（点击「创建课程」时 row 取默认空对象） → goTraining(row = {}) 执行 this.$router.push({path: '/column/continueEducationTrainingEdit', query: row.id ? {id: row.id} : {}})：点「创建课程」时不带 query 直达课程新增页，点课程行「编辑」时携带该课程 id。 → 结果：离开当前编辑页进入继续教育课程编辑页；返回后由 sessionStorage 恢复套餐 Tab 与 pkgId。 （`src/views/column/continueEducation/components/CoursePackage.vue#L422-L430`）

### 查看课程内容（跳转培训班级页）（`flow_go_training_content`）
- **触发入口**：`课程行「内容」` / `@click="goTrainingContent(row)"`（`src/views/column/continueEducation/components/CoursePackage.vue#L206-L211`）
- **前置条件**：仅在「选择课程」弹窗的课程表格中可触发
  1. 条件：仅在 row.id 有值时（!row.id 直接 return，不跳转） → goTrainingContent(row) 执行 this.$router.push({path: '/training/classes', query: {id: row.id, tit: row.title, isEduc: 1}})。 → 结果：跳转到 /training/classes?id=…&tit=…&isEduc=1，以继续教育课程身份查看该课程的班级/内容配置。 （`src/views/column/continueEducation/components/CoursePackage.vue#L431-L441`）

### 从考试下拉直接新增继续教育考试（`flow_add_exam_entry`）
- **触发入口**：`考试下拉中的「添加继续教育考试」按钮` / `@click.stop="addExam()"（位于 value="__add_exam__" 的禁用 el-option 内）`（`src/views/column/continueEducation/components/CoursePackage.vue#L85-L91`）
- **前置条件**：考试下拉已展开；按钮所在 el-option 为 disabled，仅按钮本身可点击
  1. 条件：无条件 → addExam() 执行 this.$router.push({path: '/column/continueEducationExamEdit'})，不携带 query。 → 结果：进入继续教育考试新增页；新建完成后通过 sessionStorage 的 newContinueEducationExamId 回填并自动选中该考试。 （`src/views/column/continueEducation/components/CoursePackage.vue#L443-L448`, `src/views/column/continueEducation/components/CoursePackage.vue#L408-L420`）

### 去编辑已选中的继续教育考试（`flow_go_exam`）
- **触发入口**：`考试配置行的「去编辑」` / `@click="goExam()"`（`src/views/column/continueEducation/components/CoursePackage.vue#L101`）
- **前置条件**：内容区渲染条件 v-if="packageList.length > 0 && currentPackage.id" 成立；currentPackage.examinationId 非空
  1. 条件：无条件 → goExam() 先判断 !this.currentPackage.examinationId，为空时 $message.warning('请选择考试！') 并 return；否则执行 this.$router.push({path: '/column/continueEducationExamEdit', query: {id: this.currentPackage.examinationId}})。 → 结果：携带考试 id 进入继续教育考试编辑页；未选考试时停留在本页并给出提示。 （`src/views/column/continueEducation/components/CoursePackage.vue#L450-L458`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返回」（项目信息 Tab 与报名缴费 Tab 各有一个）` / `@click="returnBack"`（`src/views/column/continueEducation/continueEducationEdit.vue#L80-L83`）
  1. 条件：无条件 → 页面未自定义 returnBack，直接使用 src/common/mixin.js 的公共方法：先 this.$closeTagView() 关闭当前标签页视图，再 this.$router.go(-1) 回退到上一页。 → 结果：页面回退（返回/上一页语义）；组件销毁时触发 beforeDestroy 的会话状态写盘。 （`src/common/mixin.js#L422-L426`, `src/views/column/continueEducation/continueEducationEdit.vue#L125-L128`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__continueEducationEdit__c001__continueEducationPackageList` | getPackageList | `GET /admin/continueEducation/packageList` | `2ce5c3f4bc267c7b261fa8f3bef4dd2ec09e71d6ebedde8353261b70d701f04a` | - | `src/views/column/continueEducation/components/CoursePackage.vue#L349-L352` |
| `column__continueEducationEdit__c002__continueEducationPackageDetail` | 初始化/加载 | `GET /admin/continueEducation/packageDetail` | `e93c61f332f80b4c3237759377ec7c6f398415a4005cd2704412e7f2e48c3c50` | if (!pkg) return; | `src/views/column/continueEducation/components/CoursePackage.vue#L370-L373` |
| `column__continueEducationEdit__c003__continueEducationExamList` | getExamList | `GET /admin/continueEducation/examList` | `8fef11465e3d45d5a8f7bf818994a901636966021fa316365228f5bb02aab75a` | - | `src/views/column/continueEducation/components/CoursePackage.vue#L394-L397` |
| `column__continueEducationEdit__c004__continueEducationPackageDelete` | i | `POST /admin/continueEducation/package/delete` | `bc7b00a69043d6363931dae4ad66954ce2529742d77e65d2a8e82648ed9ac715` | - | `src/views/column/continueEducation/components/CoursePackage.vue#L475` |
| `column__continueEducationEdit__c005__continueEducationPackageUpdate` | 确定 | `POST /admin/continueEducation/package/update` | `c4e4741cb5ca52629551910363a6e3434590d526de70e9a2852272cd7d21455b` | if (isDuplicate) { return this.$message.warning('套餐名称已存在'); } ; if (this.editPackageId) | `src/views/column/continueEducation/components/CoursePackage.vue#L523-L528` |
| `column__continueEducationEdit__c006__continueEducationPackageAdd` | 确定 | `POST /admin/continueEducation/package/add` | `2bc40cdd67c4378911d3fe457e4cf55cbba3678bd6833b8bd724245eddc0d67c` | if (isDuplicate) { return this.$message.warning('套餐名称已存在'); } ; else of if (this.editPackageId) | `src/views/column/continueEducation/components/CoursePackage.vue#L539-L543` |
| `column__continueEducationEdit__c007__continueEducationPackageUpdate` | 保存套餐 | `POST /admin/continueEducation/package/update` | `c4e4741cb5ca52629551910363a6e3434590d526de70e9a2852272cd7d21455b` | - | `src/views/column/continueEducation/components/CoursePackage.vue#L616` |
| `column__continueEducationEdit__c008__continueEducationCourseList` | getCourseList | `GET /admin/continueEducation/courseList` | `c2ac4146e26544ae1870941fb6ae744ea64a4b1d41abbd2c65d121cb2f02bea8` | - | `src/views/column/continueEducation/components/CoursePackage.vue#L637-L642` |
| `column__continueEducationEdit__c009__certList` | getCertList | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | - | `src/views/column/continueEducation/continueEducationEdit.vue#L225` |
| `column__continueEducationEdit__c010__continueEducationDetail` | 初始化/加载 | `GET /admin/continueEducation/detail` | `d595aa27402503ea9c4f0359e7827bf4894f4f597fe2590bd89194b95428eb8d` | - | `src/views/column/continueEducation/continueEducationEdit.vue#L251` |
| `column__continueEducationEdit__c011__continueEducationAdd` | 确定 | `POST /admin/continueEducation/add` | `e9d75e500fd09d61588f1df9ef3889cff76b216a05ceac57234a6c4efa7e5381` | else of if (params.id) | `src/views/column/continueEducation/continueEducationEdit.vue#L328` |
| `column__continueEducationEdit__c012__continueEducationUpdate` | 确定 | `POST /admin/continueEducation/update` | `c7436b899cba4d0132ba9a302a301c2688ff969042ef1079f9de1ad12dd8cdec` | if (params.id) | `src/views/column/continueEducation/continueEducationEdit.vue#L328` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__continueEducationEdit__c008__continueEducationCourseList` | `data.list` | `list` | 是 | - | `src/views/column/continueEducation/components/CoursePackage.vue#L650` |
| `column__continueEducationEdit__c008__continueEducationCourseList` | `data.list` | `list` | 是 | - | `src/views/column/continueEducation/components/CoursePackage.vue#L651` |
| `column__continueEducationEdit__c008__continueEducationCourseList` | `data.total` | `total` | 是 | - | `src/views/column/continueEducation/components/CoursePackage.vue#L652` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.description` | `description` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L255` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.id` | `id` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L257` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.title` | `title` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L258` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.thumbImg` | `thumbImg` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L259` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.description` | `description` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L260` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.eduYear` | `eduYear` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L262` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.publishStatus` | `publishStatus` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L263` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.signUpInfo` | `signUpInfo` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L265` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.signUpInfo.certId` | `signUpInfo.certId` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L266` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.signUpInfo.needCertId` | `signUpInfo.needCertId` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L267` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.signUpInfo.feeDesc` | `signUpInfo.feeDesc` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L268` |
| `column__continueEducationEdit__c010__continueEducationDetail` | `data.signUpInfo` | `signUpInfo` | 是 | - | `src/views/column/continueEducation/continueEducationEdit.vue#L269` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__RichTextDrawer`（`src/components/util/RichTextDrawer.vue`，确定性：`confirmed`）
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__xhySignUp__signUpSet`（`src/components/xhySignUp/signUpSet.vue`，确定性：`conditional`）
  - `comp__components__xhyPaySet__paySet`（`src/components/xhyPaySet/paySet.vue`，确定性：`candidate`）
- **跨页跳转**：
  - `push` → `column__continueEducationTrainingEdit`（参数：无，`src/views/column/continueEducation/components/CoursePackage.vue#L424-L429`）
  - `push` → `training__classes`（参数：id, tit, isEduc，`src/views/column/continueEducation/components/CoursePackage.vue#L433-L440`）
  - `push` → `column__continueEducationExamEdit`（参数：无，`src/views/column/continueEducation/components/CoursePackage.vue#L445-L447`）
  - `push` → `column__continueEducationExamEdit`（参数：id，`src/views/column/continueEducation/components/CoursePackage.vue#L452-L457`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__util__RichTextDrawer`：「项目简介」通过共享抽屉组件 RichTextDrawer（内部复用 135Editor）编辑，:visible.sync 控制开合、@confirm/@cancel 决定是否回写 formObj.description。（`src/views/column/continueEducation/continueEducationEdit.vue#L66-L77`）
- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：「报名表单」Tab 内嵌共享表单配置组件 xhy-form，:form-id="signUpInfo.formId"、:addfieldType="['user','expand']"、:showReturnBtn="false"、:isRefField="true"，承载报名表单字段的配置能力。（`src/views/column/continueEducation/continueEducationEdit.vue#L96-L104`）
- **[shared_component_open]** `comp__components__xhySignUp__signUpSet`：「报名缴费」Tab 内嵌共享组件 sign-up-set（ref="signUp"、:subject-type="5"、:subject-id="id"），负责报名信息与缴费设置；其内部再按 paySetType 渲染共享组件 pay-set（comp__components__xhyPaySet__paySet）。（`src/views/column/continueEducation/continueEducationEdit.vue#L107-L123`, `src/components/xhySignUp/signUpSet.vue#L14-L19`）
- **[file_upload_cos]** `COS:continueEducation/thumbImg`：项目配图经 el-upload 的 :http-request 自定义通道调用 cosUploadFileObj({filePath, typeName: 'continueEducation', type: 'thumbImg'}) 直传 COS，返回地址写入 formObj.thumbImg。（`src/views/column/continueEducation/continueEducationEdit.vue#L24-L36`, `src/views/column/continueEducation/continueEducationEdit.vue#L290-L298`）
- **[file_upload_cos]** `COS:fullInput 富文本正文（项目简介 description）`：保存项目信息前通过 fullTask.setCosUrl → uploadRichTextContent({content}) 把项目简介上传为 COS 文本文件，用返回的地址替换 params.description。（`src/views/column/continueEducation/continueEducationEdit.vue#L325`, `src/utils/fullInput.js#L88-L104`, `src/api/cos.js#L209`）
- **[storage_write]** `sessionStorage:continueEducationTab`：父页面 beforeDestroy 时写入 {id, tab} 记录当前项目与所在 Tab，created 时读取用于从课程/考试编辑页返回后恢复 Tab。（`src/views/column/continueEducation/continueEducationEdit.vue#L190-L192`, `src/views/column/continueEducation/continueEducationEdit.vue#L206-L212`）
- **[storage_write]** `sessionStorage:continueEducationPkgId`：CoursePackage 的 beforeDestroy 写入 {id: eduId, pkgId}；init 命中同一 eduId 时先 removeItem 再沿用该 pkgId 自动选中上次编辑的套餐。（`src/views/column/continueEducation/components/CoursePackage.vue#L320-L322`, `src/views/column/continueEducation/components/CoursePackage.vue#L330-L338`）
- **[storage_write]** `sessionStorage:newContinueEducationExamId`：checkNewExamOrTraining 读取该键（由继续教育考试新增页写入），一旦读到即 removeItem，并在 examList 命中时把该考试设为 currentPackage.examinationId。（`src/views/column/continueEducation/components/CoursePackage.vue#L408-L420`）
- **[route_navigation]** `column__continueEducationTrainingEdit`：「创建课程」与课程行「编辑」均 router.push 到 /column/continueEducationTrainingEdit（编辑时携带 ?id= 课程 ID）。（`src/views/column/continueEducation/components/CoursePackage.vue#L422-L430`）
- **[route_navigation]** `training__classes`：课程行「内容」在 row.id 有值时 router.push 到 /training/classes，query 为 {id, tit, isEduc: 1}。（`src/views/column/continueEducation/components/CoursePackage.vue#L431-L441`）
- **[route_navigation]** `column__continueEducationExamEdit`：考试下拉内的「添加继续教育考试」router.push 到 /column/continueEducationExamEdit（无 query）；「去编辑」在已选考试时携带 ?id= 考试 ID 跳同一路由。（`src/views/column/continueEducation/components/CoursePackage.vue#L443-L458`）
- **[route_navigation]** `$router.go(-1)`：两个 Tab 的「返回」按钮与保存成功后的 confirmUpdate 都走 mixin 的 returnBack：先 $closeTagView() 再 router.go(-1)，回退到来源页（返回/上一页语义）。（`src/common/mixin.js#L422-L426`, `src/views/column/continueEducation/continueEducationEdit.vue#L333`）

- **边界/异常**：未携带 $route.query.id 进入（新增态） → 「课程套餐」与「报名表单」两个 Tab 因 :disabled="!id" 被禁用；coursePackageLoaded 永远为 false，CoursePackage 不挂载，因此 packageList / packageDetail / examList 等请求不会发起；项目年度默认取当年，提交时因 params.id 不存在走 continueEducationAdd。（`src/views/column/continueEducation/continueEducationEdit.vue#L87-L103`, `src/views/column/continueEducation/continueEducationEdit.vue#L200-L203`, `src/views/column/continueEducation/continueEducationEdit.vue#L327`）
- **边界/异常**：项目详情未返回 signUpInfo.formId → 「报名表单」Tab 内 xhy-form 的 v-if="signUpInfo.formId" 不成立，该 Tab 只有空内容；同时 signUpInfo.id 不存在，提交时不会回填 params.signUpInfo.id。（`src/views/column/continueEducation/continueEducationEdit.vue#L101-L103`, `src/views/column/continueEducation/continueEducationEdit.vue#L265-L270`, `src/views/column/continueEducation/continueEducationEdit.vue#L321`）
- **边界/异常**：sign-up-set 的 getSignUpData() 返回 -1（参数积分非正整数或 0、或人数限制非法） → confirmUpdate 直接 return，项目信息与报名配置都不提交；具体提示由 sign-up-set 内部 $message.warning 给出（「参数积分有误，应为正整数或0！」/「人数限制有误！」）。（`src/views/column/continueEducation/continueEducationEdit.vue#L305-L306`, `src/components/xhySignUp/signUpSet.vue#L113-L124`）
- **边界/异常**：保存项目信息时后端返回 errno !== 0 → 弹出 warning 显示 res.errmsg（无文案时回退「保存失败」），随后 return，不执行 returnBack，用户停留在本页可修正后重试。（`src/views/column/continueEducation/continueEducationEdit.vue#L328-L333`）
- **边界/异常**：添加/修改套餐时套餐名称为空或与其它套餐重名 → 分别提示「请输入套餐名称」「套餐名称已存在」并 return，不发起 package/add 或 package/update 请求；重名判断为 p.title === this.packageTitle && p.id !== this.editPackageId。（`src/views/column/continueEducation/components/CoursePackage.vue#L505-L516`）
- **边界/异常**：删除套餐时在 $confirm 弹窗选择取消 → await this.$confirm 抛错被 catch 捕获后直接 return，不调用 package/delete，套餐保持不变。（`src/views/column/continueEducation/components/CoursePackage.vue#L467-L475`）
- **边界/异常**：保存套餐时会员费用/非会员费用为空或格式非法，或学时/学分为负数、超过 2 位小数 → 分别提示「请输入会员费用」「请输入非会员费用」「请输入正确的会员费用（最多2位小数）」「请输入正确的非会员费用（最多2位小数）」「学时须为非负数，最多2位小数」「学分须为非负数，最多2位小数」并终止，不调用 package/update。（`src/views/column/continueEducation/components/CoursePackage.vue#L565-L600`）
- **边界/异常**：未选考试就点「去编辑」；或在课程表格行 row.id 为空时点「内容」 → goExam 提示「请选择考试！」且不跳转；goTrainingContent 遇到 !row.id 直接 return，不执行 router.push。（`src/views/column/continueEducation/components/CoursePackage.vue#L450-L452`, `src/views/column/continueEducation/components/CoursePackage.vue#L431-L433`）
- **边界/异常**：考试配置下拉中选中的考试 ID 不在 examList 内，且补拉一次 examList 后依然找不到 → loadExamInfoFromList 在补拉后仍找不到该考试，随后读取 exam.bitSwitch 时因 exam 为 undefined 抛出运行时异常（该函数未包 try/catch），currentExamInfo 不会被更新。（`src/views/column/continueEducation/components/CoursePackage.vue#L725-L748`）
- **边界/异常**：任一 await 的请求以网络错误 reject（而非返回 errno!==0）：created 中的 getCertList / getDetail、confirmUpdate 的 fullTask.setCosUrl（内部 uploadRichTextContent）、httpRequestCos 的 cosUploadFileObj、openCourseDialog 的 getCourseList 等 → 这些调用都没有 catch 兜底：created 中 getCertList / getDetail 未被 await，reject 变成未捕获 Promise rejection（getDetail 里的 warning 只覆盖 errno!==0 的返回值）；confirmUpdate 在 params.description = await fullTask.setCosUrl(...) 抛错时既不发起 add/update、也不提示失败；httpRequestCos 上传失败时 formObj.thumbImg 不变并留下未捕获 rejection；openCourseDialog 在 await this.getCourseList() 抛错时不会执行 courseDialogVisible = true，弹窗不打开（getCourseList 的 finally 只把 courseLoading 复位）。（`src/views/column/continueEducation/continueEducationEdit.vue#L194-L199`, `src/views/column/continueEducation/continueEducationEdit.vue#L290-L298`, `src/views/column/continueEducation/continueEducationEdit.vue#L325`, `src/views/column/continueEducation/components/CoursePackage.vue#L624-L631`, `src/views/column/continueEducation/components/CoursePackage.vue#L634-L661`）
- **边界/异常**：共享组件 paySet 的引用路径 → src/views/column/continueEducation/continueEducationEdit.vue 第 147 行 import 并第 156 行注册了 paySet，但模板中未绑定该标签（无入口、属未使用的注册代码）；实际的支付设置由「报名缴费」Tab 的 sign-up-set 在内部渲染 pay-set，再经 savePaySetting 链路写入。（`src/views/column/continueEducation/continueEducationEdit.vue#L146-L148`, `src/views/column/continueEducation/continueEducationEdit.vue#L154-L160`, `src/components/xhySignUp/signUpSet.vue#L15-L19`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：「报名表单」Tab 的共享组件 comp__components__xhyForm__xhyForm（含 25 个内部接口调用）不在本页切片展开，其字段增删改查、分组与排序交互细节未覆盖在本页步骤内。（`src/views/column/continueEducation/continueEducationEdit.vue#L96-L104`）
- **[conditional_shared_component]**（`refId=None`）：「报名缴费」Tab 的 comp__components__xhySignUp__signUpSet（created 中 await getSignUpDetail，再由其内部请求 getSignUpInfo 接口）与内部 comp__components__xhyPaySet__paySet（4 个内部接口）未展开；本页只负责在 confirmUpdateSignUp 中调用其 savePaySetting（该方法非 async 且未 return 内部 Promise，实际不阻塞后续 confirmUpdate）与 getSignUpData，内部写库细节与接口契约不在本页核验范围。（`src/views/column/continueEducation/continueEducationEdit.vue#L336-L339`, `src/components/xhySignUp/signUpSet.vue#L101-L110`, `src/components/xhySignUp/signUpSet.vue#L135-L137`）
- **[conditional_shared_component]**（`refId=None`）：comp__components__util__RichTextDrawer 内部复用 135Editor，正文通过 v-model 回传 formObj.description；编辑器工具栏、图片粘贴上传等内部行为未在本页切片展开。（`src/components/util/RichTextDrawer.vue#L12-L23`）
