# `/org/activityCreate` — 机构管理 > 创建活动

- **`pageId`**：`org__activityCreate` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/committeeActivity/activityCreate.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1028-L1037`

## 一、页面概览

「创建活动」页（/org/activityCreate）挂在「机构管理」下，是活动台账「创建活动」的落地页。进入时读取 $route.query.activityId，先过两道守卫（缺参或非总会秘书处身份都 $router.replace 回 /org/activityLedger），再在 Promise.all 中并发拉取活动分类字典、台账详情与 AI 草稿，用草稿预填标题/活动时间/地点/介绍等字段，秘书处核对补全后点「保 存」调用 /admin/committeeActivity/activityCreate 创建活动，成功后 replace 到台账详情（org__activityLedgerDetail）。路由静态声明了 meta.hidden: true，但左侧菜单显隐由 permission.js 按后端 res.path 重算；路由准入只受登录态与 meta.adminPerm 约束，本页没有 adminPerm。共 4 处接口调用点，未引用任何共享组件；实际入口为台账详情页推进弹窗勾选「同时智能创建活动」后跳入（携带台账记录 id），也支持以 /org/activityCreate?activityId=<台账记录 ID> URL 直达。

## 二、四层权限与入口约束

- **访问入口**：路由已在 router 中注册为 /org/activityCreate（父级 /org，name: orgActivityCreate，meta.title「创建活动」并声明 hidden: true）。实际入口在台账详情页（org__activityLedgerDetail，src/views/member/committeeActivity/activityDetail.vue）的「推进阶段」弹窗：仅当 canSmartCreate（总会身份、当前处于第一阶段、且该台账记录尚未关联活动）时显示「同时智能创建活动」复选（src/components/stageFlow/StageActionDialogs.vue），推进落库成功后 onActionSuccess 调 goCreateActivity()，以 this.$router.push({ path: '/org/activityCreate', query: { activityId: this.activityId } }) 跳入；若该记录已关联活动则 $message.info('该申请已创建活动，无需重复创建') 不跳转。源码中仅此一处 push 到该路径，活动台账列表页没有直接进入的按钮；也可直接以 /org/activityCreate?activityId=<台账记录 ID> URL 直达。
- **URL 参数**：activityId = 台账记录 ID（xhy_committee_activity.id），来自 this.$route.query.activityId；为空时页面直接 replace 回 /org/activityLedger

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/activityCreate`） · 静态隐藏：`True`
- 静态路由表声明了 hidden: true，但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- permission.js 第 42–44 行按后端返回的 res.path 重算 meta.hidden：本路由无 adminPerm，走 hidden = !checkPathExistence(role, '/org', '/org/activityCreate') 分支，后端下发该路径时静态 hidden 会被覆盖为 false（左侧菜单显示），未下发时保持隐藏；该重算只影响左侧菜单展示，不改变路由是否注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 免登录白名单内：permission.js 第 158 行先放行白名单，本路由不命中，随后第 160 行要求 shId / adminId / Authorization 三者齐备，缺失时重定向到 /login
- 登录后动态路由由 addRoutes 全量注册；beforeEach 只在第 170–178 行按登录态与 to.matched[].meta.adminPerm 做拦截，本路由没有 meta.adminPerm、没有 physicalRoutePruningGates，因此不按后端菜单路径做 URL 直达拦截，也不裁剪路由注册

### 2.3 页内控件门控（`uiElementGuards`）
- 页面根节点 v-loading="loading"；顶部「保 存」按钮 :loading="submitting"、:disabled="topicSettingTemplateInvalid"（主题关联模板失效时禁用）
- 「活动类型」下拉 :disabled="templateLocked"（模板锁定后只读）；templateLocked 由 lockedActivityType !== null 决定，锁定时 activityTypeOptions 只保留模板类别
- 「报名方式」单选组 :disabled="templateLocked"，其中「不用报名」单选额外 :disabled="requireRegistration"（活动类型属于 [3, 4, 5] 时不选项不可点）
- 「报名时间」表单项 v-if="signType !== 3"，切到「不用报名」时整块隐藏
- 顶部四条提示：v-if="topicSettingTemplate"（模板摘要 info）、v-if="topicSettingTemplateInvalid"（模板失效 error）、v-if="aiFailed"（AI 失败 warning）与 v-else-if="!loading"（AI 预填说明 info）
- 「活动分类」下拉下方 v-if="!classificationOptions.length" 提示当前租户未配置活动分类（此时活动无法保存）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 个调用点关联 4 条 xhy-api 后端路由，均需经 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装通过 handleCommonParams 注入 shId / branchId，并附加 md5 签名与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（进入即执行） → 读取 this.activityId = this.$route.query.activityId || ''，并用 XhyUtils.isIdEmpty 判断；为空时 $message.warning('缺少台账记录参数') 并 this.$router.replace('/org/activityLedger')，随后 return 结束 created，不进入加载流程。；结果：缺少台账记录 ID 时直接回到台账列表页，页面停在 loading 骨架，不发任何业务请求。 （证据：`src/views/member/committeeActivity/activityCreate.vue#L312-L318`）
2. **[created]** 条件：仅在 activityId 非空、且 this.branchIdMixin !== 0（非总会秘书处身份）时 → $message.warning('创建活动仅限总会秘书处操作') 并 this.$router.replace('/org/activityLedger')，随后 return；isHq 计算属性即 branchIdMixin === 0。；结果：分支机构身份被前端入口直接拦下，避免打开一个保存必然被后端拒绝的页面。 （证据：`src/views/member/committeeActivity/activityCreate.vue#L319-L324`, `src/views/member/committeeActivity/activityCreate.vue#L268-L271`）
3. **[created]** 条件：仅在前面两道守卫均通过后 → loadPage()：置 loading = true，先给 form.registrationBeginsTime 一个 formatDateTime(new Date()) 默认值，然后在 await Promise.all([loadClassificationOptions(), loadContext(), loadDraft()]) 中按源码书写顺序同步发起三个请求（无逐个 await 串行阻塞，异步并发完成，失败各自 try/catch 降级）。本步为第一路 loadClassificationOptions()，请求 /admin/classification/getList（shId、page: 1、size: 0、type: ACTIVITY_CLASSIFICATION_TYPE = 16）。（覆盖 `callId`: org__activityCreate__c001__classificationList）；结果：errno === 0 时取 res.data.list 写入 classificationOptions（活动分类候选，AI 也只能从这份候选里选）；errno !== 0 时提示并把候选置空，抛错则被捕获后置空数组，均不阻断页面。 （证据：`src/views/member/committeeActivity/activityCreate.vue#L330-L336`, `src/views/member/committeeActivity/activityCreate.vue#L342-L361`）
4. **[created]** 条件：与 order 3 的 loadClassificationOptions 并发发起（同一 Promise.all 的第二路） → loadContext() 请求 /admin/committeeActivity/detail（activityId）；拿到 detail.activity 后先记录 topicSettingTemplateInvalid = info.topicSettingTemplateInvalid === true，再 applyTopicTemplate(info.topicSettingTemplate) 锁定活动类别与报名方式（若有模板），最后用 title / branchName 拼出标题下的副标题 contextText。（覆盖 `callId`: org__activityCreate__c002__committeeActivityDetail）；结果：详情与草稿两路并发返回、先后次序不确定；但无论谁先，最终都按模板优先（applyTopicTemplate 用模板值覆盖 activityType / signType，applyDraft 也以 lockedActivityType ?? 取模板类别）；请求失败仅 console.error，不阻断草稿加载。 （证据：`src/views/member/committeeActivity/activityCreate.vue#L364-L379`, `src/views/member/committeeActivity/activityCreate.vue#L386-L398`）
5. **[created]** 条件：与 order 3 的 loadClassificationOptions 并发发起（同一 Promise.all 的第三路） → loadDraft() 请求 /admin/committeeActivity/activityDraft（POST，activityId）；成功后 applyDraft(draft) 回填表单：标题、活动类型取 this.lockedActivityType ?? (Number(draft.activityType) || 1)、分类只认非空 classificationId、活动起止时间、地点、参与对象、介绍、人数上限，并按活动是否已开始计算报名窗口默认值。（覆盖 `callId`: org__activityCreate__c003__committeeActivityDraft）；结果：Promise.all 三路全部完成后 loadPage 把 loading 置为 false，页面按 AI 预填内容渲染；草稿失败时置 aiFailed = true，页面按空表单渲染并显示「AI 未能生成活动内容」提示。 （证据：`src/views/member/committeeActivity/activityCreate.vue#L406-L415`, `src/views/member/committeeActivity/activityCreate.vue#L418-L442`, `src/views/member/committeeActivity/activityCreate.vue#L41-L54`）

## 四、用户核心交互流

### 核对 AI 预填内容并保存创建活动（`flow_submit`）
- **触发入口**：`保 存` / `@click="submit"（:loading="submitting"、:disabled="topicSettingTemplateInvalid"）`（`src/views/member/committeeActivity/activityCreate.vue#L10-L18`）
- **前置条件**：按钮在 topicSettingTemplateInvalid 为真时被禁用，submit 内还有同样的兜底拦截；必填项：活动分类、活动标题、活动类型、活动起止时间、举办地点；报名方式非「不用报名」时还需报名起止时间
  1. 条件：仅在 this.topicSettingTemplateInvalid 为真时 → $message.error('本主题关联的活动模板已失效，请到活动台账的主题里重新选择活动模板') 后 return，兜底拦截回车或脚本触发的提交。 → 结果：不发任何请求，停留在当前页并提示去重新选择活动模板。 （`src/views/member/committeeActivity/activityCreate.vue#L551-L554`）
  2. 条件：仅在 validate() 命中任一校验分支时 → 依次校验：活动分类字典为空、未选活动分类、标题 trim 后为空、未选活动类型、活动起止缺失、开始晚于结束（timeInvalid）、举办地点 trim 后为空、（requireRegistration && signType === 3）、报名起止缺失或倒置、报名与活动时间关系（LIVE_ACTIVITY_TYPES = [1, 6] 要求报名开始 ≤ 活动开始且报名结束 ≤ 活动结束，其它类型要求报名结束 ≤ 活动开始）、人数上限须为 1~30000 的正整数；命中分支均 $message.warning 后 return false。 → 结果：校验不过直接中断，不调用创建接口，弹窗/页面保持原状。 （`src/views/member/committeeActivity/activityCreate.vue#L479-L546`）
  3. 条件：无条件（校验通过后） → 置 submitting = true，调用 committeeActivityCreate 传 14 个字段：activityId、title（trim）、activityType、classificationId（classificationIds.join(',')）、activityStartTime、activityEndTime、activityAddress（trim）、needRegistration、needSign、registrationBeginsTime、registrationEndTime（signType === 3 时两者传 undefined）、registrationNum、participants、article。（`callId`: org__activityCreate__c004__committeeActivityCreate） → 结果：成功提示「活动已创建，并已关联到该申请」；失败只 console.error('创建活动失败：', error) 不弹成功提示；finally 中复位 submitting = false。 （`src/views/member/committeeActivity/activityCreate.vue#L556-L581`）
  4. 条件：仅在 committeeActivityCreate 成功（未进入 catch）时 → this.$router.replace({path: '/org/activityLedgerDetail', query: {activityId: this.activityId}}) 回台账详情；用 replace 而非 push，创建页不再留在历史栈。 → 结果：跳转到台账详情页（org__activityLedgerDetail）并携带 activityId，返回时不会回到已完成的创建页。 （`src/views/member/committeeActivity/activityCreate.vue#L574-L576`）

### 切换报名方式（报名+签到 / 仅报名 / 不用报名）（`flow_sign_type`）
- **触发入口**：`报名方式：报名 + 签到 / 仅报名 / 不用报名` / `@change="onSignTypeChange"（单选组 :disabled="templateLocked"，「不用报名」项 :disabled="requireRegistration"）`（`src/views/member/committeeActivity/activityCreate.vue#L134-L138`）
- **前置条件**：主题已关联活动模板时整组单选被 templateLocked 禁用（报名方式由模板决定）；「不用报名」选项在 requireRegistration 为真（活动类型属于 [3, 4, 5]：抽签/赛事/棋类）时禁用
  1. 条件：无条件 → onSignTypeChange(value) 映射两个提交位：this.form.needRegistration = value === 3 ? 0 : 1，this.form.needSign = value === 1 ? 1 : 0；当 value !== 3 时立即调用 fillRegistrationTimeIfEmpty() 补报名时间。 → 结果：报名方式与后端 needRegistration / needSign 字段同步；从「不用报名」切回报名时报名时间立即补齐。 （`src/views/member/committeeActivity/activityCreate.vue#L445-L450`）
  2. 条件：仅在 [3, 4, 5].includes(Number(this.form.activityType)) 且 this.signType === 3 时（watch 'form.activityType'） → 把 this.signType 自动纠正为 1，并再次调用 this.onSignTypeChange(1)。 → 结果：把活动类型切成抽签/赛事/棋类时，「不用报名」被自动改回「报名 + 签到」，避免选出必然被后端拒绝的组合。 （`src/views/member/committeeActivity/activityCreate.vue#L303-L309`, `src/views/member/committeeActivity/activityCreate.vue#L273-L275`）

### 选择活动时间后自动补齐报名时间（`flow_activity_time`）
- **触发入口**：`活动时间（开始时间 / 结束时间）日期选择器` / `watch 'form.activityStartTime' / 'form.activityEndTime' → fillRegistrationTimeIfEmpty()`（`src/views/member/committeeActivity/activityCreate.vue#L102-L118`, `src/views/member/committeeActivity/activityCreate.vue#L297-L302`）
- **前置条件**：signType === 3（不用报名）时方法首行就 return；form.activityStartTime 为空时方法直接 return（活动时间没填就不猜报名时间）
  1. 条件：仅在 signType !== 3 且 form.activityStartTime 非空时 → fillRegistrationTimeIfEmpty()：报名开始为空则置为当前时间；报名结束为空时比较活动开始与当前时间——活动开始晚于当前时间取活动开始时间，否则取活动结束时间（为空再回退到活动开始时间）。只补空值，不覆盖管理员已填或已改的值。 → 结果：活动时间改动后自动补齐报名窗口，避免 AI 失败或只填了活动时间时报名时间一直空着导致保存被拦。 （`src/views/member/committeeActivity/activityCreate.vue#L458-L470`）

### 返回上一页（关闭标签页并回退）（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"（方法来自局部 mixin src/common/mixin.js）`（`src/views/member/committeeActivity/activityCreate.vue#L9`, `src/common/mixin.js#L422-L426`）
- **前置条件**：returnBack 由 src/common/mixin.js 提供（组件 mixins: [mixin]，本页未覆写该方法）
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 回退上一页。 → 结果：返回/回退到进入本页之前的页面（通常是活动台账），并关闭本页标签。 （`src/common/mixin.js#L423-L426`, `src/views/member/committeeActivity/activityCreate.vue#L9`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__activityCreate__c001__classificationList` | loadClassificationOptions | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/member/committeeActivity/activityCreate.vue#L345-L350` |
| `org__activityCreate__c002__committeeActivityDetail` | loadContext | `GET /admin/committeeActivity/detail` | `a604b4e6dde8020bad3764145096cfad17031b2a2697a2c1a584be2ca9f25753` | - | `src/views/member/committeeActivity/activityCreate.vue#L366` |
| `org__activityCreate__c003__committeeActivityDraft` | loadDraft | `POST /admin/committeeActivity/activityDraft` | `a1df57b770c38bd98e8dc594d48f9ada5498f8258055298da6660bb44fdd305b` | - | `src/views/member/committeeActivity/activityCreate.vue#L408` |
| `org__activityCreate__c004__committeeActivityCreate` | 保 存 | `POST /admin/committeeActivity/activityCreate` | `2b7e70651080f16f6f3cb08f3585ae3e2de8e72396309cc01c069bcc5fc162e6` | if (this.topicSettingTemplateInvalid) { this.$message.error('本主题关联的活动模板已失效，请到活动台账的主题里重新选择活动模板') return ; if (!this.validate()) return | `src/views/member/committeeActivity/activityCreate.vue#L558-L573` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `org__activityCreate__c001__classificationList` | `data.list` | `list` | 是 | - | `src/views/member/committeeActivity/activityCreate.vue#L356` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `replace` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/activityCreate.vue#L316`）
  - `replace` → `org__activityLedger`（参数：无，`src/views/member/committeeActivity/activityCreate.vue#L322`）
  - `replace` → `org__activityLedgerDetail`（参数：activityId，`src/views/member/committeeActivity/activityCreate.vue#L576`）

## 七、副作用与异常边界

- **[route_navigation]** `org__activityLedger`：created 的两道守卫（缺少 activityId / 非总会秘书处身份）都会 $message.warning 后 this.$router.replace('/org/activityLedger') 返回台账列表。（`src/views/member/committeeActivity/activityCreate.vue#L314-L324`）
- **[route_navigation]** `org__activityLedgerDetail`：保存成功后 this.$router.replace({path: '/org/activityLedgerDetail', query: {activityId}}) 进入台账详情；用 replace 避免返回时回到已完成的创建页。（`src/views/member/committeeActivity/activityCreate.vue#L574-L576`）
- **[route_navigation]** `上一页（$router.go(-1) 返回/回退）`：「返 回」按钮走 mixin 的 returnBack：先 $closeTagView() 关闭标签页，再 $router.go(-1) 返回/回退上一页。（`src/common/mixin.js#L423-L426`, `src/views/member/committeeActivity/activityCreate.vue#L9`）

- **边界/异常**：URL 未携带 activityId（或值为空） → $message.warning('缺少台账记录参数') + $router.replace('/org/activityLedger')，created 直接 return，不加载分类/详情/草稿，页面停留在 loading 骨架。（`src/views/member/committeeActivity/activityCreate.vue#L313-L318`）
- **边界/异常**：this.branchIdMixin !== 0（分支机构身份进入） → $message.warning('创建活动仅限总会秘书处操作') + $router.replace('/org/activityLedger')，直接退出，不再发任何请求。（`src/views/member/committeeActivity/activityCreate.vue#L319-L324`）
- **边界/异常**：AI 草稿生成失败（committeeActivityDraft 抛错，含「已关联活动的记录后端拒绝草稿」） → 置 aiFailed = true，页面按空表单渲染并显示「AI 未能生成活动内容，已为你打开空白表单，请手动填写必填项后保存。」，不阻断手动填写与保存。（`src/views/member/committeeActivity/activityCreate.vue#L406-L415`, `src/views/member/committeeActivity/activityCreate.vue#L41-L47`）
- **边界/异常**：本租户未配置活动分类（classificationOptions 为空） → 表单下方常驻提示去「设置 → 分类管理」添加活动分类；保存时 validate 第一条即拦下并提示「当前租户还没有配置「活动分类」，请先到分类管理里添加」。（`src/views/member/committeeActivity/activityCreate.vue#L74-L77`, `src/views/member/committeeActivity/activityCreate.vue#L480-L483`）
- **边界/异常**：topicSettingTemplateInvalid === true（主题关联的活动模板已失效） → 顶部红色 alert 提示去活动台账主题里重选模板，「保 存」按钮禁用；submit 内再兜底 $message.error 拦截（回车/脚本也发不出去），因为后端创建必然拒绝。（`src/views/member/committeeActivity/activityCreate.vue#L31-L38`, `src/views/member/committeeActivity/activityCreate.vue#L10-L18`, `src/views/member/committeeActivity/activityCreate.vue#L551-L554`）
- **边界/异常**：主题关联了活动模板（templateLocked 为真） → 活动类型下拉只剩模板类别（activityTypeOptions 过滤）、报名方式单选禁用，applyDraft 也按 this.lockedActivityType ?? ... 取模板值而不采信草稿；页面提示「活动类别与报名方式由模板决定」。（`src/views/member/committeeActivity/activityCreate.vue#L282-L289`, `src/views/member/committeeActivity/activityCreate.vue#L418-L421`, `src/views/member/committeeActivity/activityCreate.vue#L22-L29`）
- **边界/异常**：committeeActivityCreate 请求失败（后端校验拒绝或网络异常） → 只在 catch 中 console.error('创建活动失败：', error)，不弹成功提示也不跳转，停留在表单页；finally 复位 submitting，可修正后重试。（`src/views/member/committeeActivity/activityCreate.vue#L577-L581`）
- **边界/异常**：活动类型属于 [3, 4, 5]（抽签/赛事/棋类）时选择「不用报名」 → 「不用报名」单选被 :disabled="requireRegistration" 禁用，watch 还会把已选中的 signType 自动纠回 1；保存时 validate 再兜底提示「该活动类型必须开启报名」。（`src/views/member/committeeActivity/activityCreate.vue#L137`, `src/views/member/committeeActivity/activityCreate.vue#L303-L309`, `src/views/member/committeeActivity/activityCreate.vue#L509-L512`）
- **边界/异常**：「人数上限」填 0、负数或超过 30000 或非整数 → validate 提示「活动人数只能填写 1~30000 的正整数」并中断保存。（`src/views/member/committeeActivity/activityCreate.vue#L540-L544`）
- **边界/异常**：入口绑定：台账详情页推进弹窗勾选「同时智能创建活动」并推进成功后进入 → 仅当 canSmartCreate（总会身份、当前处于第一阶段、台账记录尚未关联活动）时推进弹窗才显示该勾选；推进落库成功后 goCreateActivity 校验记录未关联才 push /org/activityCreate?activityId=<台账记录 id>，已关联时只 $message.info('该申请已创建活动，无需重复创建') 不跳转。（`src/views/member/committeeActivity/activityDetail.vue#L1073-L1080`, `src/views/member/committeeActivity/activityDetail.vue#L1094-L1099`, `src/components/stageFlow/StageActionDialogs.vue#L74-L75`, `src/router/index.js#L1028-L1037`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：AI 草稿内容（title/activityStartTime/classificationId 等是否识别出）由服务端 /admin/committeeActivity/activityDraft 决定，前端只做回填与降级；topicSettingTemplate / topicSettingTemplateInvalid 由详情接口决定；branchIdMixin 取自 localStorage，分会身份下整个页面会被守卫直接退出。（`src/views/member/committeeActivity/activityCreate.vue#L406-L442`, `src/views/member/committeeActivity/activityCreate.vue#L369-L371`, `src/views/member/committeeActivity/activityCreate.vue#L320-L323`）
- **[other]**（`refId=None`）：入口链路已定位到台账详情页（activityDetail.vue#L1094-L1099）：只有「推进阶段」弹窗勾选「同时智能创建活动」且推进成功后才会 push 本页，activityId 直接复用台账详情页自身的 $route.query.activityId（台账记录 id）；因此本页能否被实际到达取决于上游台账记录所处阶段与是否已关联活动（canSmartCreate 条件），按 URL 携带 activityId 直达则不经过该入口条件。（`src/views/member/committeeActivity/activityDetail.vue#L476-L480`, `src/views/member/committeeActivity/activityDetail.vue#L1094-L1099`, `src/views/member/committeeActivity/activityCreate.vue#L312-L313`）
