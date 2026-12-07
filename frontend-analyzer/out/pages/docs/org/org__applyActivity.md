# `/org/applyActivity` — 机构管理 > 发起活动

- **`pageId`**：`org__applyActivity` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/committeeActivity/applyActivity.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1057-L1065`

## 一、页面概览

「发起活动」页（/org/applyActivity）挂在「机构管理 -> 发起活动」下，是专委会（分支机构）按申报主题填写并提交活动申请表的表单页。路由静态带 hidden 标记但未配 meta.adminPerm，左侧菜单显隐由 permission.js 第 42–44 行按后端返回的 res.path 重算，是否出现在左侧菜单不影响已登录用户在地址栏直达。首屏在 created 中依次过「专委会身份」与「topicId 非空」两道闸门，通过后调用 /admin/committeeActivity/applyForm 取申请表单，再用共享组件 form-list 按页签渲染表单；底部「保存草稿」写 /admin/committeeActivity/applyDraft/save（不校验必填），「提交申请」写 /admin/committeeActivity/add（先做必填校验），成功后按返回的 activityId/stageInstanceId 跳 /org/activityStageFill，缺失时回 /org/activityLedger。

## 二、四层权限与入口约束

- **访问入口**：从活动台账主页面（/org/activityLedger）的主题列表带上 topicId 进入（组件注释说明这是发起活动入口参数）；路由注册在 asyncRouterMap「机构管理」分组下，已登录的专委会管理员也可在地址栏直接输入 /org/applyActivity?topicId=xxx 打开，缺 topicId 会被弹回活动台账。
- **URL 参数**：topicId=申报主题ID（取自 this.$route.query.topicId，缺省为空串；XhyUtils.isIdEmpty 为真时 redirect 回 /org/activityLedger）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/applyActivity`） · 静态隐藏：`True`
- 路由条目静态声明了 meta.hidden: true（src/router/index.js 第 1057–1065 行），但未配置 meta.adminPerm，也不在 permission.js 白名单或任何硬编码隐藏覆盖名单内
- 左侧菜单最终显隐由 permission.js 第 42–44 行动态重算：child.meta.adminPerm 为空时取 !checkPathExistence(role, route[i].path, path)，即后端返回的 res.path 菜单树里含 /org/applyActivity 时左侧菜单显示、不含时隐藏——只决定左侧导航是否出现，不决定路由是否注册
- 页面所在的一级菜单「机构管理」的 meta.hidden 由子路由是否全部隐藏反推（permission.js 第 45–49 行）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 的 whiteList 数组（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，未登录（缺 shId/adminId/Authorization）访问会 next 重定向至 /login
- 登录后动态路由经 addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由没有 meta.adminPerm，也不做物理裁剪，所以后端下发的菜单路径不构成地址栏直达的门槛
- 页面自身还有两道业务闸门（非路由守卫）：created 中 branchIdMixin === 0（总会）时提示「发起活动仅限专委会操作」并 replace 回 /org/activityLedger；topicId 为空时提示「请从活动台账的主题列表进入发起」并同样 replace

### 2.3 页内控件门控（`uiElementGuards`）
- 整页主体受 v-if="!loadFailed" 控制：loadApplyForm 抛错（如主题已下线、尚未初始化阶段配置）时改渲染 v-else 空态页，展示「尚未初始化阶段配置，请联系总会管理员」
- 表单页签与申请说明区只在有表单页时出现：el-tabs v-if="pagesList.length"、申请说明 el-form v-if="pagesList.length"；接口成功但 pages 为空（pagesList.length === 0）且 loading 结束时展示 v-else-if="!loading" 的「该申请表单尚未配置字段，请联系总会管理员」；若 pages 非空但某页没有任何字段，该页签内不渲染 form-list，也不会显示这句提示（提示只挂在 pagesList 为空的分支上）
- 每个页签内的共享组件 form-list 受 v-if="getPageFirstFields(page).length" 控制，并绑定 :form-id="String(applyForm.formId || '')"、:form-list-data="getPageFirstFields(page)"、:openFlex="true"、showSubForm、show-tip
- 「保存草稿」按钮 :disabled="!pagesList.length || submitting"（提交中禁用）并带 v-prevent-re-click 防重复点击；「提交申请」按钮 :disabled="!pagesList.length || savingDraft"（保存草稿中禁用）
- 主体容器带 v-loading="loading"，loadApplyForm 期间整块遮罩加载

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 3 条 xhy-api 后端接口（申请表单读取 /admin/committeeActivity/applyForm、草稿保存 /applyDraft/save、活动申请提交 /add），均需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数并附加 MD5 请求签名（sign + signTimeStamp）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 第一道身份闸门：若 this.branchIdMixin === 0（总会秘书处身份），执行 this.$message.warning('发起活动仅限专委会操作') 与 this.$router.replace('/org/activityLedger') 后直接 return。；结果：总会身份不会进入本页流程，既不读取 query 也不发起 applyForm 请求。 （证据：`src/views/member/committeeActivity/applyActivity.vue#L95-L101`）
2. **[created]** 条件：仅在上一道身份闸门通过（this.branchIdMixin !== 0）时 → 读取入口参数 this.topicId = this.$route.query.topicId || ''；若 XhyUtils.isIdEmpty(this.topicId) 成立，提示「请从活动台账的主题列表进入发起」并 this.$router.replace('/org/activityLedger') 后 return，避免带着空 topicId 请求后端。；结果：缺少主题参数的直达访问被弹回活动台账主页面。 （证据：`src/views/member/committeeActivity/applyActivity.vue#L103-L109`）
3. **[created]** 条件：仅在 topicId 非空（前两道闸门均通过）时 → 调用 loadApplyForm()：先置 loading = true，再 await committeeActivityApplyForm({ topicId: this.topicId }) 发 GET /admin/committeeActivity/applyForm；把返回体赋给 this.applyForm、用 data?.remark || '' 回显申请说明，随后 await FormUtils.handleFormPage(data?.pages || []) 归一化表单页结构（补「份」id、多份 active 态，有草稿时页内已带答案）并赋给 this.pagesList，最后置 loadFailed = false。（覆盖 `callId`: org__applyActivity__c001__committeeActivityApplyForm）；结果：pagesList 非空时按页渲染 border-card 页签 + form-list 表单 + 申请说明输入框；捕获异常时置 loadFailed = true，整页转「尚未初始化阶段配置，请联系总会管理员」空态；finally 关闭 loading。 （证据：`src/views/member/committeeActivity/applyActivity.vue#L125-L144`, `src/views/member/committeeActivity/applyActivity.vue#L9-L28`）

## 四、用户核心交互流

### 保存活动申请草稿（`flow_save_draft`）
- **触发入口**：`保存草稿` / `@click="saveDraft"`（`src/views/member/committeeActivity/applyActivity.vue#L51`）
- **前置条件**：pagesList.length 非空（否则按钮 disabled）；当前不在保存/提交中：方法开头 if (this.savingDraft || this.submitting) return;；按钮带 v-prevent-re-click 指令防连点
  1. 条件：无条件 → saveDraft() 置 this.savingDraft = true 后调用 FormUtils.collectFormAnswers({ pagesList: this.pagesList, getComponentRef: ({ fieldId }) => this.$refs[`applyFormRef-${fieldId}`]?.[0], hasVerify: false, showErrors: false })——按页签 ref 逐页收集答案，草稿不校验必填、也不弹校验提示。 → 结果：收集结果为 -1 才直接 return（本次不落库）；但 hasVerify: false 时 formList 的 getAnswer 校验分支被 hasVerify 整体短路（也未传 insertDataValidator），不会返回 status -1，该判断实际不可达、属防御性代码，正常流程总是带着 pages 进入下一步。 （`src/views/member/committeeActivity/applyActivity.vue#L149-L159`, `src/components/xhyForm/formList.vue#L2210`, `src/utils/formUtils.js#L618-L632`）
  2. 条件：代码条件为 collectFormAnswers 返回的 pages !== -1；因 hasVerify: false 时 pages === -1 不可达，实际总是进入本步 → 发 POST /admin/committeeActivity/applyDraft/save，入参 { topicId: this.topicId, remark: String(this.remark || '').trim() || undefined, pages }（申请说明为空则不传该字段）。（`callId`: org__applyActivity__c002__applyDraftSave） → 结果：成功提示「草稿已保存」并留在本页（不跳转）；失败 console.error('保存草稿失败：', error)；finally 把 savingDraft 复位并解除按钮 loading。 （`src/views/member/committeeActivity/applyActivity.vue#L161-L171`）

### 提交活动申请并流转到阶段填写页（`flow_submit_apply`）
- **触发入口**：`提交申请` / `@click="submit"`（`src/views/member/committeeActivity/applyActivity.vue#L52`）
- **前置条件**：pagesList.length 非空（否则按钮 disabled）；当前不在保存草稿中（savingDraft 为假，否则按钮 disabled）
  1. 条件：无条件 → submit() 置 this.submitting = true 后调用 FormUtils.collectFormAnswers({ pagesList: this.pagesList, getComponentRef: ({ fieldId }) => this.$refs[`applyFormRef-${fieldId}`]?.[0], hasVerify: true, showErrors: false, onValidationError: ({ pageIndex, message, fieldItem, fieldPositionIndex }) => {...} }) 做必填校验；校验失败回调先 this.activePageName = String(pageIndex || 0) 切到出错页签、this.$message.warning(message || '请完善表单必填项')，再在 this.$nextTick 中取 formRef.showErrorAndScroll(fieldPositionIndex) 把出错字段滚到可视区并标红。 → 结果：校验未通过（pages === -1）时直接 return，不发起提交请求，页面停留在第一个出错页签。 （`src/views/member/committeeActivity/applyActivity.vue#L174-L194`）
  2. 条件：仅在 collectFormAnswers 返回的 pages !== -1 时 → 发 POST /admin/committeeActivity/add，入参 { topicId: this.topicId, remark: String(this.remark || '').trim() || undefined, pages }；topicId 决定用哪套阶段配置与申请表单，后端按字段 fieldProperty 回填活动业务表并创建阶段流实例。（`callId`: org__applyActivity__c003__committeeActivityAdd） → 结果：成功提示「已提交，等待总会秘书处确认」，随后按返回体分流（见后续步骤）；失败只 console.error('发起活动失败：', error)，finally 把 submitting 复位。 （`src/views/member/committeeActivity/applyActivity.vue#L196-L202`, `src/views/member/committeeActivity/applyActivity.vue#L212-L216`）
  3. 条件：仅在 result?.activityId && result?.stageInstanceId 同时成立时 → 执行 this.$router.replace({ path: '/org/activityStageFill', query: { instanceId: result.stageInstanceId, activityId: result.activityId } }) 直接进入本阶段剩余的填写页，并 return 结束流程。 → 结果：以 replace 方式跳转 /org/activityStageFill（本页不留在历史栈），用户接着把「申请中」阶段剩下的表单一并填完。 （`src/views/member/committeeActivity/applyActivity.vue#L203-L209`）
  4. 条件：仅在 result?.activityId 或 result?.stageInstanceId 缺失时 → 执行 this.$router.replace('/org/activityLedger') 回活动台账主页面。 → 结果：回到活动台账（主题 tab 与申请记录在主页面承载），不会停留在缺少实例信息的填写页。 （`src/views/member/committeeActivity/applyActivity.vue#L210-L211`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"（returnBack 由局部 mixin src/common/mixin.js 提供）`（`src/views/member/committeeActivity/applyActivity.vue#L53`）
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前标签视图，再 this.$router.go(-1) 回退浏览器历史（不指定目标路径，也没有二次确认）。 → 结果：退回进入本页之前的页面（通常为活动台账主题列表），未保存的表单内容随之丢弃。 （`src/common/mixin.js#L422-L426`, `src/views/member/committeeActivity/applyActivity.vue#L53`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__applyActivity__c001__committeeActivityApplyForm` | loadApplyForm | `GET /admin/committeeActivity/applyForm` | `c89aaa25d1cc35339d902838354a38eb17e6858d7a97cb9372c03f980bf897f0` | - | `src/views/member/committeeActivity/applyActivity.vue#L129` |
| `org__applyActivity__c002__applyDraftSave` | 保存草稿 | `POST /admin/committeeActivity/applyDraft/save` | `87af43f345c26c8a43ebfb9dda5e5b1f80d2a992622742127513dbec1f6da994` | if (this.savingDraft \|\| this.submitting) return; | `src/views/member/committeeActivity/applyActivity.vue#L161-L165` |
| `org__applyActivity__c003__committeeActivityAdd` | 提交申请 | `POST /admin/committeeActivity/add` | `293abc383aef2c97025bd8e0622cd2e0d86f40c2c3cfd71ef116de28fa41a6c1` | - | `src/views/member/committeeActivity/applyActivity.vue#L197-L201` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `replace` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/applyActivity.vue#L99`）
  - `replace` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/applyActivity.vue#L107`）
  - `replace` → `org__activityStageFill`（参数：instanceId, activityId，`src/views/member/committeeActivity/applyActivity.vue#L205-L208`）
  - `replace` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/applyActivity.vue#L211`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__formList`：每个表单页签按 getPageFirstFields(page) 非空时挂载共享组件 form-list（ref 为 applyFormRef-${getPageFirstId(page)}），承担字段渲染、子表单展示与答案收集；保存草稿/提交申请时按 ref 逐页收集。（`src/views/member/committeeActivity/applyActivity.vue#L16-L24`, `src/views/member/committeeActivity/applyActivity.vue#L114-L123`）
- **[route_navigation]** `org__activityStageFill`：提交成功且返回体同时含 activityId 与 stageInstanceId 时，replace 到 /org/activityStageFill 并携带 instanceId、activityId。（`src/views/member/committeeActivity/applyActivity.vue#L203-L209`）
- **[route_navigation]** `org__activityLedger`：created 两道闸门（总会身份、topicId 为空）不通过时 replace 回活动台账；提交成功但缺少 activityId/stageInstanceId 时同样 replace 回活动台账。（`src/views/member/committeeActivity/applyActivity.vue#L97-L109`, `src/views/member/committeeActivity/applyActivity.vue#L210-L211`）
- **[api_mutation]** `/admin/committeeActivity/add`：提交活动申请写操作：后端按字段 fieldProperty 回填活动业务表并创建阶段流实例，返回 activityId 与 stageInstanceId 供前端流转。（`src/views/member/committeeActivity/applyActivity.vue#L196-L208`）
- **[api_mutation]** `/admin/committeeActivity/applyDraft/save`：保存草稿写操作：提交 topicId、可选 remark 与逐页答案 pages，不校验必填，成功后留在本页。（`src/views/member/committeeActivity/applyActivity.vue#L161-L166`）

- **边界/异常**：总会身份（this.branchIdMixin === 0）打开本页 → created 提示「发起活动仅限专委会操作」并 $router.replace('/org/activityLedger') 后 return，不读取 query、不发 /admin/committeeActivity/applyForm 请求。（`src/views/member/committeeActivity/applyActivity.vue#L95-L101`）
- **边界/异常**：URL 未带 topicId 或 topicId 为空（XhyUtils.isIdEmpty 为真） → 提示「请从活动台账的主题列表进入发起」并 replace 回 /org/activityLedger，避免带空 topicId 请求后端。（`src/views/member/committeeActivity/applyActivity.vue#L103-L109`）
- **边界/异常**：/admin/committeeActivity/applyForm 抛错（如主题已下线、尚未初始化阶段配置） → 置 loadFailed = true，v-if="!loadFailed" 的主体不渲染，改展示「尚未初始化阶段配置，请联系总会管理员」空态页；loading 在 finally 关闭。（`src/views/member/committeeActivity/applyActivity.vue#L125-L144`, `src/views/member/committeeActivity/applyActivity.vue#L44-L48`）
- **边界/异常**：接口成功但 pages 为空数组（pagesList.length === 0） → 不算失败：loadFailed 保持 false，pagesList 为空使 el-tabs 与申请说明 el-form 都不渲染，展示「该申请表单尚未配置字段，请联系总会管理员」；此时两个操作按钮因 !pagesList.length 均 disabled。（`src/views/member/committeeActivity/applyActivity.vue#L9-L41`, `src/views/member/committeeActivity/applyActivity.vue#L50-L54`）
- **边界/异常**：提交时 FormUtils 必填校验未通过（pages === -1） → 直接 return，不发起 /admin/committeeActivity/add；页面切到第一个出错页签并 showErrorAndScroll 滚动标红，submitting 在 finally 恢复。（`src/views/member/committeeActivity/applyActivity.vue#L174-L194`）
- **边界/异常**：（防御分支，实际不可达）保存草稿时 collectFormAnswers 返回 -1 → return 且不写 /admin/committeeActivity/applyDraft/save，savingDraft 在 finally 恢复；但 hasVerify: false 时 formList.getAnswer 的校验分支整体跳过、不会返回 status -1，此路径实际不会触发。（`src/views/member/committeeActivity/applyActivity.vue#L149-L171`）
- **边界/异常**：提交成功但返回体缺少 activityId 或 stageInstanceId → 不跳阶段填写页，改为 $router.replace('/org/activityLedger') 回活动台账；申请已创建成功，可在主题 tab 的申请记录中查看。（`src/views/member/committeeActivity/applyActivity.vue#L203-L211`）
- **边界/异常**：重复点击「保存草稿」或「提交申请」 → 「保存草稿」带 v-prevent-re-click 指令且方法开头 if (this.savingDraft || this.submitting) return; 双重防重；两个按钮互相以 :disabled 互斥（提交中禁用保存草稿，保存草稿中禁用提交）。（`src/views/member/committeeActivity/applyActivity.vue#L50-L52`, `src/views/member/committeeActivity/applyActivity.vue#L150`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 comp__components__xhyForm__formList（src/components/xhyForm/formList.vue，条件渲染 v-if="getPageFirstFields(page).length"，含 19 个内部接口：getPhoneArea、regionList、showMemberInfo、people_member、userFields、getCompanyList、companyFields 等）承担字段渲染、选人/地区等数据源加载与答案收集，其内部交互与请求时机未展开在本页入口切片内。（`src/views/member/committeeActivity/applyActivity.vue#L16-L24`）
- **[runtime_dependent]**（`refId=None`）：loadApplyForm 中的 FormUtils.handleFormPage → handlePageFieldAnswers → syncAnswerByOption：仅当表单带真实答案（草稿）且字段 paramType === 'selectWithDataSource' 时，才会对每个答案项再请求 getDataById 取显示文本（pageWithAnswer 只在 getFormPageList 取表单结构时使用，不在这条链路上）；触发条件随草稿数据动态决定，未计入本页 3 条契约调用。（`src/views/member/committeeActivity/applyActivity.vue#L135`, `src/utils/formUtils.js#L266-L283`, `src/utils/formUtils.js#L320-L349`）
