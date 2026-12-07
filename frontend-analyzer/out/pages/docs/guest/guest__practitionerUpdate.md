# `/guest/practitionerUpdate` — 用户管理 > 从业人员编辑

- **`pageId`**：`guest__practitionerUpdate` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/guest/practitioner/practitionerUpdate.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1658-L1665`

## 一、页面概览

「从业人员编辑」页（/guest/practitionerUpdate，菜单归属「用户管理 -> 从业人员编辑」）是单个从业人员的资料与执业登记工作台：左栏按 URL 是否带 practitionerId 切换「只读答案展示（edit-form-answer）」与「可编辑字段表单（form-list）」两种形态，右栏卡片罗列该人员的登记记录并可打开「登记信息」弹窗，底部固定按钮区提供「保 存」与「返 回」。首屏在 created 中按 practitionerId 真假走两条串行 await 分支：编辑模式先调 /admin/practitioner/practitionerDetail，返回后按 certId 条件调 /admin/practitioner/qualificationCerts，再调 /admin/practitioner/getRegistrationsByPractitionerId；新增模式改读 URL 的 typeId/formId 取字段后调 /admin/practitionerType/typeList 换取从业证书 ID。保存分别打到 /admin/practitioner/upsertPractitioner 与 /admin/practitioner/updateRegistration，「查看从业证书」委托 add-or-edit-cert 组件的 editCertOpen 打开证书详情，「修改记录」由 modify-record-card 组件自取。左侧菜单显隐由 permission.js 依据后端下发的菜单角色路径动态重算，路由本身无 meta.adminPerm，不影响地址栏直达。

## 二、四层权限与入口约束

- **访问入口**：静态路由挂在 /guest（用户管理）下、meta 未设 hidden，后端下发该菜单路径时左侧出现「从业人员编辑」，已登录管理员也可在地址栏直接访问；实际业务入口由 router.push 带 query 跳入：「从业人员」列表的「详情」按钮带 practitionerId（行上有 subjectId 时再带 userId）、「添加从业人员」下拉按所选类型带 typeId+formId（subjectType=3 时再带 affiliatedCompanyID），「执业登记」页的「从业信息」按钮与单位员工面板的「编辑」按钮带 practitionerId（及 userId）。页面按 URL 是否携带 practitionerId 呈现「编辑既有从业人员」或「新增从业人员」两种形态。
- **URL 参数**：practitionerId=从业人员 ID（来自 this.$route.query.practitionerId），非空即编辑模式，决定首屏走 /admin/practitioner/practitionerDetail 分支，同时作为 v-if 条件在 edit-form-answer / form-list 之间二选一渲染，并作为 modify-record-card 的 :practitioner-id 入参；userId=关联用户 ID（来自 this.$route.query.userId），编辑模式作为 edit-form-answer 的 record-id，提交时写入 user 与 subjectId；affiliatedCompanyID=归属单位 ID（来自 this.$route.query.affiliatedCompanyID），非空时保存会写入 params.companyId（形如 /admin/practitioner/upsertPractitioner）；typeId=从业类型 ID（新增模式下从 this.$route.query.typeId 读取并赋给 practitionerType）；formId=从业字段表单 ID（新增模式下从 this.$route.query.formId 读取，传给 FormUtils.getFirstFieldList 取字段列表）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/practitionerUpdate`） · 静态隐藏：`False`
- 静态路由表该条目只声明 path/name/component 与 meta.title，未设置隐藏标记，也未配置 meta.adminPerm，且不在 permission.js 硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的菜单角色路径重算 child.meta.hidden：checkPathExistence(role, route[i].path, path) 命中则二级菜单 hidden 置 false（左侧出现「从业人员编辑」），后端未下发 /guest/practitionerUpdate 时 hidden 置 true（左侧不出现）；该计算只作用于左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- isWhiteList 为 false：permission.js 第 158 行 whiteList 未命中后，第 160–168 行校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login', query}) 跳转登录页，登录态齐备才放行
- 登录态齐备且动态路由已就绪时，第 170–177 行仅对 to.matched 中带 meta.adminPerm 且 getCurrentAdminLevel() 低于该级别的路由执行 next({path: '/dashboard/home', replace: true})；本路由无 meta.adminPerm，该分支不生效
- 登录后动态路由全量 addRoutes 注册，后端菜单路径只决定左侧导航显隐，不影响本页地址栏直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「人员信息」主体区块受 v-if="userFieldList.length" 控制，字段列表为空时整块不渲染
- 编辑模式（practitionerId 非空）渲染 edit-form-answer（v-if="practitionerId"，入参 :form-list-data="userFieldList"、:record-id="userId"）；新增模式渲染可编辑的 form-list（v-else，ref="userFormListRef"，openFlex、noFilterShow、show-sub-form、:record-id="practitionerId || ''"）
- 「从业资格证书」区块位于 v-if="userFieldList.length" 的容器内、并再受 v-if="practitionerCertId" 控制；其中「查看从业证书」按钮还要满足 v-if="qualificationCertList.length"，不满足时同位置展示灰色文案「暂无从业证书」
- 右侧「登记信息」卡片按 v-for="(item, index) in registrationList" 逐条渲染，审核状态用三个互斥分支 v-if="item.auditStatus === -1"（已拒绝，红字）、v-if="item.auditStatus === 0"（待审核，橙字）、v-if="item.auditStatus === 1"（已通过，绿字）展示
- 「修改记录」整行卡片受 v-if="practitionerId" 控制，仅编辑模式挂载 modify-record-card（:initial-page-size="9"）
- 「登记信息」弹窗由 :visible.sync="registerVis" 控制，弹窗内容与「保存」「关闭」按钮再套一层 v-if="registerVis"；弹窗内 el-form 声明 disabled，字段为只读展示
- 底部固定按钮区「保 存」仅在 v-if="!practitionerId"（新增模式）时渲染，并带 :loading="loading" 与 v-prevent-re-click；「返 回」始终渲染
- 「从业资格证书」选择弹窗由 :visible.sync="changeCertVis" 控制（:close-on-click-modal="false"、append-to-body、width=500px），空态提示 v-if="!certLoading && !qualificationCertList.length"

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 个调用点关联 6 条 xhy-api 后端接口契约，均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验保护；全局 Axios 封装在发包前自动注入 shId / branchId 并计算 MD5 sign 与 signTimeStamp 请求头，会话失效（401/556）统一登出并跳转 /login。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 首行解构 this.$route.query 的 userId / practitionerId / affiliatedCompanyID，分别写入 this.practitionerId = practitionerId || ''、this.userId = userId || ''、this.affiliatedCompanyID = affiliatedCompanyID || ''，随后按 this.practitionerId 真假进入两条互斥且各自串行 await 的初始化分支。；结果：确定本页形态：practitionerId 非空为编辑模式（先拉详情再拉登记记录），为空为新增模式（先取表单字段再取从业类型证书 ID）。 （证据：`src/views/guest/practitioner/practitionerUpdate.vue#L140-L153`）
2. **[created]** 条件：仅在 this.practitionerId 非空时（created 的 if 分支首句 await this.getPractitionerDetail()） → 调用 src/api/practitioner.js#getPractitionerDetail（GET /admin/practitioner/practitionerDetail，参数 practitionerId；该 API 内部用 http.resFn 包装，只有 errno === 0 才 resolve res.data），成功时把 res.formAnswers 写入 this.userFieldList、res.certId 写入 this.practitionerCertId、res.typeId 写入 this.practitionerType，然后在本方法内 await this.loadQualificationCerts()。（覆盖 `callId`: guest__practitionerUpdate__c001__getPractitionerDetail）；结果：成功时 edit-form-answer 获得字段与答案数据开始只读渲染，同时把 practitionerCertId 交给下一步骤决定是否拉取从业证书；业务失败（errno !== 0）时 resFn 已先 warning(res.errmsg) 再 reject，本方法与 async created 都无 try/catch，created 初始化链在此中断、后续 await this.getRegistrationList() 不再执行（见 edgeCasesAndErrors）。 （证据：`src/views/guest/practitioner/practitionerUpdate.vue#L147`, `src/views/guest/practitioner/practitionerUpdate.vue#L156-L164`）
3. **[created]** 条件：仅在 this.practitionerId 与 this.practitionerCertId 均非空时（loadQualificationCerts 首行 if (!this.practitionerId || !this.practitionerCertId) 会置空数组并直接 return） → 置 certLoading = true 后调用 src/api/practitioner.js#getQualificationCerts（GET /admin/practitioner/qualificationCerts，参数 shId: this.$getShId()、practitionerId）；errno !== 0 时 this.$message.warning(res.errmsg) 并 return，否则 this.qualificationCertList = res?.data || []，finally 复位 certLoading = false。（覆盖 `callId`: guest__practitionerUpdate__c004__getQualificationCerts）；结果：qualificationCertList 填充后「查看从业证书」按钮（v-if="qualificationCertList.length"）才出现；practitionerCertId 缺失时不发请求、数组置空，且「从业资格证书」整块因 v-if="practitionerCertId" 不渲染（块内「暂无从业证书」仅在 certId 非空而列表为空时出现）。 （证据：`src/views/guest/practitioner/practitionerUpdate.vue#L163`, `src/views/guest/practitioner/practitionerUpdate.vue#L219-L240`）
4. **[created]** 条件：仅在 this.practitionerId 非空时（created 的 if 分支第二句 await this.getRegistrationList()） → 调用 src/api/practitioner.js#getRegistrationsByPractitionerId（GET /admin/practitioner/getRegistrationsByPractitionerId，参数 shId: this.$getShId()、practitionerId）；errno !== 0 时 this.$message.warning(res.errmsg) 并 return，否则 this.registrationList = res.data?.list || []、this.registrationFormId = res.data?.registrationFormId || ''。（覆盖 `callId`: guest__practitionerUpdate__c005__getRegistrationsByPractitionerId）；结果：右侧「登记信息」卡片按登记记录逐条渲染，并把 registrationFormId 缓存下来供「详情」弹窗取表单字段。 （证据：`src/views/guest/practitioner/practitionerUpdate.vue#L148`, `src/views/guest/practitioner/practitionerUpdate.vue#L260-L268`, `src/views/guest/practitioner/practitionerUpdate.vue#L266-L267`）
5. **[created]** 条件：仅在 this.practitionerId 为空时（created 的 else 分支首句 await this.getPractitionerDetailByFormId()） → 读取 $route.query 的 typeId / formId，this.userFieldList = await FormUtils.getFirstFieldList({formId})（内部经 src/utils/formUtils.js#getFormPageList 调用 GET /admin/form/pageWithAnswer），this.practitionerType = typeId || ''。该调用为 util 间接调用，未登记为本页 apiCalls。；结果：新增模式获得待填写的从业字段列表；formId 为空时 getFirstFieldList 只 console.error 并返回空数组，主体区块因 userFieldList.length 为 0 不渲染。 （证据：`src/views/guest/practitioner/practitionerUpdate.vue#L149-L152`, `src/views/guest/practitioner/practitionerUpdate.vue#L166-L170`, `src/utils/formUtils.js#L85-L93`, `src/utils/formUtils.js#L129-L152`）
6. **[created]** 条件：仅在 this.practitionerId 为空时（created 的 else 分支第二句 await this.getPractitionerCertIdByTypeList()） → 调用 src/api/practitioner.js#practitionerTypeList（GET /admin/practitionerType/typeList，参数 shId: this.$getShId()）；errno !== 0 时 this.$message.warning(res.errmsg) 并 return，否则从 res.data 中取 list.find(item => item.id === this.practitionerType)?.certId || '' 赋给 this.practitionerCertId。（覆盖 `callId`: guest__practitionerUpdate__c002__practitionerTypeList）；结果：按从业类型换算出 practitionerCertId；新增模式若取了字段则 form-list 可编辑渲染（本页不发证书列表请求）。 （证据：`src/views/guest/practitioner/practitionerUpdate.vue#L151`, `src/views/guest/practitioner/practitionerUpdate.vue#L172-L181`）

## 四、用户核心交互流

### 查看从业资格证书详情（`flow_view_qualification_certs`）
- **触发入口**：`「查看从业证书」按钮 与 证书选择弹窗内的证书卡片` / `@click="viewCerts"（按钮） / @click="viewCert(item)"（卡片）`（`src/views/guest/practitioner/practitionerUpdate.vue#L11-L13`, `src/views/guest/practitioner/practitionerUpdate.vue#L78-L82`, `src/common/vueUtils.js#L21-L43`）
- **前置条件**：外层 v-if="practitionerCertId" 不成立时「从业资格证书」整块不渲染；practitionerCertId 非空但 qualificationCertList 为空时，「查看从业证书」按钮不渲染、同位置显示灰色「暂无从业证书」；按钮挂了 v-prevent-re-click，点击后元素被 disabled，1000ms 后自动恢复，防重复点击
  1. 条件：仅在 this.qualificationCertList.length === 1 时 → viewCerts 跳过选择弹窗，直接 this.viewCert(this.qualificationCertList[0])。 → 结果：单张证书时一步直达证书详情弹窗，不弹中间选择框。 （`src/views/guest/practitioner/practitionerUpdate.vue#L242-L246`）
  2. 条件：仅在 this.qualificationCertList.length !== 1 且不为 0 时（方法内先有 if (!this.qualificationCertList.length) return） → this.changeCertVis = true 打开标题「从业资格证书」的 el-dialog，内部按 v-for="(item, index) in qualificationCertList" 渲染可点击证书卡片，标题为 item.certName || '证书'，证书多于一张时追加「（序号）」。 → 结果：弹出证书选择列表供用户挑选要查看的证书。 （`src/views/guest/practitioner/practitionerUpdate.vue#L75-L85`, `src/views/guest/practitioner/practitionerUpdate.vue#L248`, `src/views/guest/practitioner/practitionerUpdate.vue#L78-L82`）
  3. 条件：仅在点击某张证书卡片且该卡片 item.mcId 非空时 → viewCert(item) 调用 this.$refs.certRef.editCertOpen({mcId: item.mcId})，await 完成后 this.changeCertVis = false 关闭选择弹窗。 → 结果：add-or-edit-cert 组件内部先 GET /admin/cert/certDetail 拉取证书数据，再以「编辑人员证书/编辑单位证书」标题打开证书编辑弹窗（certVis = true）。 （`src/views/guest/practitioner/practitionerUpdate.vue#L251-L257`, `src/components/certComponents/addOrEditCert.vue#L496-L506`, `src/components/certComponents/addOrEditCert.vue#L547`）

### 查看某条执业登记的登记信息（`flow_view_registration_detail`）
- **触发入口**：`「详情」按钮` / `@click.stop="clickRegistration(item)"`（`src/views/guest/practitioner/practitionerUpdate.vue#L39`）
- **前置条件**：该从业人员存在登记记录（右侧卡片按 v-for="(item, index) in registrationList" 渲染，按钮随行出现）；registrationFormId 已由 getRegistrationList 依据 res.data.registrationFormId 赋值
  1. 条件：无条件 → this.rowId = item.id；this.registerList = await FormUtils.getFirstFieldList({formId: this.registrationFormId, recordId: item.id})；this.registerVis = true。 → 结果：以 900px 宽度、标题「登记信息」打开弹窗，弹窗内 form-list（ref="registerRef"、show-field、openFlex）在 disabled 的 el-form 中只读展示该条登记的字段答案。 （`src/views/guest/practitioner/practitionerUpdate.vue#L270-L274`, `src/views/guest/practitioner/practitionerUpdate.vue#L54-L58`）
  2. 条件：无条件（点「关闭」时） → 「关闭」按钮执行 registerVis = false，弹窗内容随之因 v-if="registerVis" 卸载。 → 结果：关闭登记信息弹窗，不发任何请求。 （`src/views/guest/practitioner/practitionerUpdate.vue#L61`, `src/views/guest/practitioner/practitionerUpdate.vue#L55`）

### 保存登记的登记信息（`flow_save_registration`）
- **触发入口**：`「保存」按钮` / `@click="saveRegister"`（`src/views/guest/practitioner/practitionerUpdate.vue#L60`）
- **前置条件**：登记信息弹窗已打开（外层 v-if="registerVis"）；按钮挂了 v-prevent-re-click 防重复点击
  1. 条件：无条件（先取答案与校验） → answerObj = await this.$refs.registerRef?.getAnswer(false) || {status: -1, data: null}，解构 fieldObj 与 data: answers，再执行 if (answerObj.status === -1 || answers?.length === 0) return。 → 结果：ref 不存在或答案为空时立即返回，弹窗保持打开且不发请求；getAnswer(false) 关闭必填校验，正常返回 {status: 1, data: answers, fieldObj}。 （`src/views/guest/practitioner/practitionerUpdate.vue#L276-L279`, `src/components/xhyForm/formList.vue#L2109`, `src/components/xhyForm/formList.vue#L2248-L2254`）
  2. 条件：仅在答案非空且 status 不为 -1 时 → 组装 params = {id: this.rowId, ...fieldObj, formAnswers: answers}，调用 src/api/practitioner.js#updateRegistration（POST /admin/practitioner/updateRegistration，JSON 提交）。（`callId`: guest__practitionerUpdate__c006__updateRegistration） → 结果：按 res.errno 用 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示保存结果。 （`src/views/guest/practitioner/practitionerUpdate.vue#L280-L286`, `src/views/guest/practitioner/practitionerUpdate.vue#L285`）
  3. 条件：仅在 res.errno === 0 时 → this.registerVis = false 关闭弹窗，并 await this.getRegistrationList() 重新请求 GET /admin/practitioner/getRegistrationsByPractitionerId。（`callId`: guest__practitionerUpdate__c005__getRegistrationsByPractitionerId） → 结果：右侧「登记信息」卡片按最新数据重渲染（执业机构、登记日期、登记状态、审核状态同步刷新）。 （`src/views/guest/practitioner/practitionerUpdate.vue#L287-L290`, `src/views/guest/practitioner/practitionerUpdate.vue#L260-L268`）

### 新增从业人员并保存（`flow_save_practitioner`）
- **触发入口**：`「保 存」按钮` / `@click="confirmUpdateUser"`（`src/views/guest/practitioner/practitionerUpdate.vue#L68`, `src/views/guest/practitioner/practitionerUpdate.vue#L66-L71`, `src/common/vueUtils.js#L21-L43`）
- **前置条件**：按钮仅在 v-if="!practitionerId"（新增模式）时渲染，编辑模式无此入口；按钮带 :loading="loading" 与 v-prevent-re-click
  1. 条件：无条件（先取表单元数据） → this.loading = true；params 初始化为 {shId: this.$getShId()}；取 this.$refs['userFormListRef']，存在则 await userFormListRef.getAnswer(false)，否则兜底 {status: -1, data: null}；随后 if (userFormAnswer.status === -1) return。 → 结果：拿不到表单实例（ref 缺失）或状态异常时直接返回，不调用 upsertPractitioner。 （`src/views/guest/practitioner/practitionerUpdate.vue#L186-L194`）
  2. 条件：无条件（status 不为 -1） → 解构 userAnswer 与 userFieldObj，user = {...userFieldObj, formAnswers: userAnswer}，this.userId 非空时补 user.userId；随后 params = {...user, ...params, typeId: practitionerType, subjectId: userId}；if (practitionerId) params.id = practitionerId；if (affiliatedCompanyID) params.companyId = affiliatedCompanyID。 → 结果：形成包含表单答案、从业类型、关联用户/单位的提交体。 （`src/views/guest/practitioner/practitionerUpdate.vue#L195-L206`）
  3. 条件：无条件 → 调用 src/api/practitioner.js#upsertPractitioner（POST /admin/practitioner/upsertPractitioner，body 为 JSON.stringify(params)），按 res.errno 用 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；res.errno === 0 时 setTimeout(this.returnBack, 500)。（`callId`: guest__practitionerUpdate__c003__upsertPractitioner） → 结果：保存成功后 500ms 自动回退到上一页；失败只提示不跳转。 （`src/views/guest/practitioner/practitionerUpdate.vue#L208-L212`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返 回」按钮` / `@click="returnBack"`（`src/views/guest/practitioner/practitionerUpdate.vue#L69`）
  1. 条件：无条件 → returnBack 来自 src/common/mixin.js（本页 mixins: [mixin]），方法体为 this.$closeTagView() 关闭当前页签视图 + this.$router.go(-1)。 → 结果：关闭当前页签并回退到上一页（浏览历史无上一条时停留在本页）。 （`src/views/guest/practitioner/practitionerUpdate.vue#L69`, `src/views/guest/practitioner/practitionerUpdate.vue#L108`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__practitionerUpdate__c001__getPractitionerDetail` | 初始化/加载 | `GET /admin/practitioner/practitionerDetail` | `c41d648f8bb63343da4d0a774dead6555bef864e88d5ae31781250ec60e70569` | - | `src/views/guest/practitioner/practitionerUpdate.vue#L157-L159` |
| `guest__practitionerUpdate__c002__practitionerTypeList` | getPractitionerCertIdByTypeList | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | - | `src/views/guest/practitioner/practitionerUpdate.vue#L176` |
| `guest__practitionerUpdate__c003__upsertPractitioner` | 保 存 | `POST /admin/practitioner/upsertPractitioner` | `760247ab3c176d7f99f7a0975bd6b6307106b6dcfffad838a0149e3c4a70fb19` | - | `src/views/guest/practitioner/practitionerUpdate.vue#L208` |
| `guest__practitionerUpdate__c004__getQualificationCerts` | loadQualificationCerts | `GET /admin/practitioner/qualificationCerts` | `eedb8f564b6c5858a056e7d50cf1bf44517f931851f5a07aedebf79257d65981` | if (!this.practitionerId \|\| !this.practitionerCertId) { this.qualificationCertList = [] return | `src/views/guest/practitioner/practitionerUpdate.vue#L226-L229` |
| `guest__practitionerUpdate__c005__getRegistrationsByPractitionerId` | getRegistrationList | `GET /admin/practitioner/getRegistrationsByPractitionerId` | `ea473d22ada2d8c0529cc14bd9b9d922cf8fd2ade04127e7a67ad9e37be2cc6a` | - | `src/views/guest/practitioner/practitionerUpdate.vue#L261-L264` |
| `guest__practitionerUpdate__c006__updateRegistration` | 保存 | `POST /admin/practitioner/updateRegistration` | `b9d6f5481337e3f61fd5b4226f16ce424705dbacb4da8f31eac9e06b4a066ec7` | if (answerObj.status === -1 \|\| answers?.length === 0) return; | `src/views/guest/practitioner/practitionerUpdate.vue#L285` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `guest__practitionerUpdate__c005__getRegistrationsByPractitionerId` | `data.list` | `list` | 是 | - | `src/views/guest/practitioner/practitionerUpdate.vue#L266` |
| `guest__practitionerUpdate__c005__getRegistrationsByPractitionerId` | `data.registrationFormId` | `registrationFormId` | 是 | - | `src/views/guest/practitioner/practitionerUpdate.vue#L267` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__practitioner__ModifyRecordCard`（`src/components/practitioner/ModifyRecordCard.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）
  - `comp__components__certComponents__addOrEditCert`（`src/components/certComponents/addOrEditCert.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__editFormAnswer__editFormAnswer`：编辑模式（practitionerId 非空）以只读形态挂载 edit-form-answer，入参 :form-list-data="userFieldList"、:record-id="userId"、item-class="field-item"；组件内部另有 7 条接口（getPhoneArea、regionList、showMemberInfo、getDataList、classificationList、branchList、previewStatFields）用于地区/手机号区号/会员信息/统计字段预览。（`src/views/guest/practitioner/practitionerUpdate.vue#L18`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：form-list 在两处挂载：新增模式人员信息表单（ref="userFormListRef"，openFlex/noFilterShow/show-sub-form）与「登记信息」弹窗只读表单（ref="registerRef"，show-field/openFlex）；其 getAnswer 负责收集字段答案与 fieldObj，组件内部还有 19 条接口（如 userFields、companyFields、branchList、getPhoneArea、regionList 等）。（`src/views/guest/practitioner/practitionerUpdate.vue#L19`, `src/views/guest/practitioner/practitionerUpdate.vue#L57`, `src/components/xhyForm/formList.vue#L2109`）
- **[shared_component_open]** `comp__components__practitioner__ModifyRecordCard`：编辑模式（v-if="practitionerId"）在下方整行卡片挂载 modify-record-card（:initial-page-size="9"），组件 created 即请求 GET /admin/practitioner/modifyRecords（src/api/practitioner.js#getPractitionerModifyRecords），并按「修改字段 / 改前值 / 改后值 / 修改时间 / 修改人」卡片分页展示（page-sizes 9/18/27/36）。（`src/views/guest/practitioner/practitionerUpdate.vue#L49-L51`, `src/components/practitioner/ModifyRecordCard.vue#L50-L52`, `src/components/practitioner/ModifyRecordCard.vue#L17-L20`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：底部固定按钮容器 fixed-bottom-btn 通过 btn 插槽承载「保 存」（仅新增模式）与「返 回」两个操作入口。（`src/views/guest/practitioner/practitionerUpdate.vue#L66-L71`）
- **[shared_component_open]** `comp__components__certComponents__addOrEditCert`：以 ref="certRef" 常驻挂载的证书编辑组件（初始 certVis 为 false 不显示），仅在「查看从业证书」流程中被 editCertOpen 唤起并加载证书详情，组件内部共 17 条接口。（`src/views/guest/practitioner/practitionerUpdate.vue#L73`, `src/components/certComponents/addOrEditCert.vue#L496-L506`）
- **[route_navigation]** `src/common/mixin.js#returnBack → this.$router.go(-1)`：「返 回」按钮与「保 存」成功后 500ms 的 setTimeout(this.returnBack, 500) 都会走 mixin 的 returnBack：先 $closeTagView() 关闭页签，再 $router.go(-1) 回退/返回上一页。（`src/views/guest/practitioner/practitionerUpdate.vue#L69`, `src/views/guest/practitioner/practitionerUpdate.vue#L211`, `src/common/mixin.js#L422-L426`）

- **边界/异常**：新增模式（URL 未带 practitionerId）下 /admin/form/pageWithAnswer 未返回任何字段，userFieldList.length 为 0 → 外层 v-if="userFieldList.length" 不成立，form-list 不挂载、ref userFormListRef 不存在；点「保 存」时 getAnswer 兜底 {status: -1} 使 confirmUpdateUser 在 try 内 return，第 216 行的 this.loading = false 不会执行，按钮停留在 loading 态且不发 upsertPractitioner。（`src/views/guest/practitioner/practitionerUpdate.vue#L7`, `src/views/guest/practitioner/practitionerUpdate.vue#L19`, `src/views/guest/practitioner/practitionerUpdate.vue#L192-L194`, `src/views/guest/practitioner/practitionerUpdate.vue#L216`）
- **边界/异常**：编辑模式（URL 带 practitionerId） → 「保 存」按钮因 v-if="!practitionerId" 不渲染，无入口；confirmUpdateUser 中 if (practitionerId) params.id = practitionerId 的分支在本页 UI 上不可达，页面只保留「查看从业证书」「详情」「返 回」等入口。（`src/views/guest/practitioner/practitionerUpdate.vue#L68`, `src/views/guest/practitioner/practitionerUpdate.vue#L205`）
- **边界/异常**：编辑模式下 /admin/practitioner/practitionerDetail 业务失败（errno !== 0，该 API 用 http.resFn 包装） → resFn 先 ELEMENT.Message warning(res.errmsg) 再 reject，created 中的 await this.getPractitionerDetail() 直接抛出且 created 未包 try/catch：后续 await this.getRegistrationList() 不再执行（右侧登记信息卡片保持空），userFieldList / practitionerCertId / practitionerType 都未赋值，「人员信息」区块因 userFieldList.length 为 0 不渲染；该 rejection 从 async created 钩子冒出后无人接住（未捕获 rejection）。（`src/views/guest/practitioner/practitionerUpdate.vue#L147`, `src/views/guest/practitioner/practitionerUpdate.vue#L156-L159`, `src/api/practitioner.js#L205-L207`, `src/plugins/axios.js#L264-L285`）
- **边界/异常**：从业证书 ID（practitionerCertId）为空 → 第 8 行 v-if="practitionerCertId" 不成立，「从业资格证书」整块不渲染；证书选择弹窗内空态提示 v-if="!certLoading && !qualificationCertList.length" 显示「暂无从业证书」。（`src/views/guest/practitioner/practitionerUpdate.vue#L8`, `src/views/guest/practitioner/practitionerUpdate.vue#L11-L14`, `src/views/guest/practitioner/practitionerUpdate.vue#L83`）
- **边界/异常**：/admin/practitioner/qualificationCerts 返回 errno !== 0 → this.$message.warning(res.errmsg) 后 return（finally 仍复位 certLoading = false），qualificationCertList 保持原值；若为空则按钮 v-if="qualificationCertList.length" 不成立，只显示「暂无从业证书」。（`src/views/guest/practitioner/practitionerUpdate.vue#L230-L239`）
- **边界/异常**：/admin/practitionerType/typeList 返回 errno !== 0（新增模式） → this.$message.warning(res.errmsg) 后 return，practitionerCertId 保持初始空串，从业资格证书相关区块不渲染。（`src/views/guest/practitioner/practitionerUpdate.vue#L177-L180`）
- **边界/异常**：/admin/practitioner/upsertPractitioner 请求抛异常（网络中断或后端 5xx） → catch 内只 console.error(e)，页面自身不弹提示（技术层失败时全局 Axios 响应拦截器仍会统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」）；方法末尾 this.loading = false，不执行 setTimeout(this.returnBack, 500)，页面停留在新增表单。（`src/views/guest/practitioner/practitionerUpdate.vue#L213-L217`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：登记信息弹窗中答案为空（answers?.length === 0）或 getAnswer 返回 status === -1 → saveRegister 第一道判断即 return，不调用 updateRegistration，弹窗保持打开、列表不刷新。（`src/views/guest/practitioner/practitionerUpdate.vue#L277-L279`）
- **边界/异常**：浏览器历史中本页为第一条记录时点「返 回」或保存成功后自动回退 → this.$router.go(-1) 无可回退的历史条目，页面停留在原处（仅执行 $closeTagView 关闭页签）。（`src/common/mixin.js#L422-L426`）
- **边界/异常**：新增模式下 /admin/form/pageWithAnswer（经 FormUtils.getFirstFieldList 内部调用）返回 errno !== 0 → src/utils/formUtils.js#getFormPageList 用 ELEMENT.Message 以 error 类型提示 res.errmsg 并返回空数组（不抛异常），userFieldList 为空导致主体区块与 form-list 不渲染；created 仍继续执行 await this.getPractitionerCertIdByTypeList()。（`src/utils/formUtils.js#L157-L163`, `src/views/guest/practitioner/practitionerUpdate.vue#L166-L170`, `src/views/guest/practitioner/practitionerUpdate.vue#L149-L151`）
- **边界/异常**：其余接口技术层失败（网络中断或 HTTP 非 200：http.get / http.json 及 util 内部请求都会 reject） → getRegistrationList、getPractitionerCertIdByTypeList、新增模式与「详情」弹窗的 FormUtils.getFirstFieldList、viewCert 内的 editCertOpen、saveRegister 内的 updateRegistration 都没有 try/catch：rejection 从 created 或 @click / @click.stop 处理函数冒出后无人接住（未捕获 rejection）；保存登记失败时弹窗保持打开、registerVis 不复位、列表不刷新，全局 Axios 响应拦截器会统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」。（`src/views/guest/practitioner/practitionerUpdate.vue#L147-L152`, `src/views/guest/practitioner/practitionerUpdate.vue#L251-L257`, `src/views/guest/practitioner/practitionerUpdate.vue#L260-L291`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：add-or-edit-cert（17 条内部接口）、form-list（19 条）、edit-form-answer（7 条）与 modify-record-card（1 条 getPractitionerModifyRecords）的内部交互与接口调用未在本页切片展开，故不计入本页 apiCalls，也不参与 callId 覆盖。（`src/views/guest/practitioner/practitionerUpdate.vue#L18-L19`, `src/views/guest/practitioner/practitionerUpdate.vue#L57`, `src/views/guest/practitioner/practitionerUpdate.vue#L73`）
- **[other]**（`refId=None`）：新增模式与「详情」弹窗的字段数据由 FormUtils.getFirstFieldList 经 src/utils/formUtils.js#getFormPageList 内部请求 GET /admin/form/pageWithAnswer 取得，属 util 间接调用，契约 apiCalls 未登记对应 callId。（`src/views/guest/practitioner/practitionerUpdate.vue#L168`, `src/views/guest/practitioner/practitionerUpdate.vue#L272`, `src/utils/formUtils.js#L129-L152`）
- **[runtime_dependent]**（`refId=None`）：confirmUpdateUser 依赖 this.$refs['userFormListRef'] 是否已渲染（取决于 /admin/form/pageWithAnswer 是否返回字段），以及 getAnswer 的 status；当 ref 缺失时 loading 不会被复位，按钮的 loading 表现属运行时数据依赖。（`src/views/guest/practitioner/practitionerUpdate.vue#L192-L194`, `src/views/guest/practitioner/practitionerUpdate.vue#L216`）
