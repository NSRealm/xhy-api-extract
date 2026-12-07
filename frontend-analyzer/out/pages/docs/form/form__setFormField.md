# `/form/setFormField` — 表单字段设置

- **`pageId`**：`form__setFormField` · **菜单域**：`form` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/form/setFormField.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L322-L330`

## 一、页面概览

「表单字段设置」页（/form/setFormField，asyncRouterMap 中 /form 下的隐藏子路由）是共享表单配置组件 xhy-form 的薄壳容器页，只负责确定 formId、列白名单与可添加字段类型，字段增删改查与排序全部委托给 xhy-form（内部约 25 个接口），并在个人/单位字段设置场景额外挂载 sync-apply-info-fields 做入会字段同步。路由静态声明 hidden: true 但没有 meta.adminPerm，左侧菜单是否出现由 permission.js 按后端 res.path 动态重算，URL 直达只受登录态约束。初始化时优先使用 props.formType（其次 $route.query.formType）与 query.formId 决定字段池：带 ?formId= 的通用路径直接使用该 ID，不再请求表单配置；formType 为 'company' / 'user' 时调用 GET /admin/chamberConfig/formConfig 取 companyForm / userForm，并把 addfieldType 与 syncMemberType 分别置为对应字段池与 2 / 1。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「表单字段设置」在后端菜单数据下发 /form/setFormField 时出现；实际进入多为上游页面携带表单上下文跳转：阶段任务配置页表格操作列的「配置字段」按钮（StageConfigPanel.vue#L88 → goFieldConfig）、活动台账列表进入的「台账详情」页（/org/activityLedgerDetail）补充材料行内的「配置字段」（StageTaskTable.vue#L191 抛 supplement-field-config → activityDetail.vue#onSupplementFieldConfig），二者都以 {path: '/form/setFormField', query: {formId, columns: 'required'}} 打开；或「字段管理」页（/form/fieldIntegration）的个人 / 单位字段 Tab 经 PractitionerTypeTabs 以 <set-form-field :form-type="formType" prefer-form-type /> 组件方式内嵌（formType 取 'user' / 'company'），也可由已登录用户直接输入 URL 访问。
- **URL 参数**：formId=表单ID（$route.query.formId；仅在 formId 为真且不是「preferFormType 为 true 且 currentFormType 非空」时采用，采用时不再请求 /admin/chamberConfig/formConfig）；formType=字段池类型（'company' 单位字段设置 / 'user' 个人字段设置；props.formType 优先于 query，二者合成 currentFormType）；columns=列白名单（逗号分隔，仅保留 ['onShow', 'editable', 'required'] 内的项，如 columns=required 只留必填列；未传或全非法时回退默认三列）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/form/setFormField`） · 静态隐藏：`True`
- 路由在 asyncRouterMap 中静态声明了 meta.hidden: true（src/router/index.js#L322-L330），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：因 child.meta.adminPerm 为空，按 menuPath（父路径 '/form' + 子路径 'setFormField'）拼出的完整路径取 !checkPathExistence(role, '/form', '/form/setFormField')，后端菜单数据含该路径时左侧菜单显示、未含时隐藏；该计算只影响左侧导航显隐，不改变路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 /form/setFormField 不在 permission.js 第 135 行的 whiteList 免登录白名单内，进入前须通过登录态校验，缺少 shId / adminId / Authorization 时由第 160–168 行重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达，且本路由没有 meta.adminPerm 级别限制，因此地址栏直达只受登录态约束

### 2.3 页内控件门控（`uiElementGuards`）
- 主体配置器 xhy-form 仅在 formId 非空时渲染（v-if="formId"），并绑定 :optionNum="false"、allow-auto-calc、:subject-type="0"、isRefField、:with-page="false"、:showEditPageBtn="false"、:showAddPageBtn="false"、:addfieldType="addfieldType"、:show-columns="showColumns"
- sync-apply-info-fields 仅在 syncMemberType 非 0 时渲染（v-if="syncMemberType"），嵌入 xhy-form 的 topRightSlot 作用域插槽并接收 {pageId}；syncMemberType 只有 formType 为 'company'（置 2）或 'user'（置 1）的分支才会赋值，直接走 ?formId= 时保持 0
- 可添加字段类型 addfieldType 默认 ['expand']（普通/自定义字段，xhyForm 用 currentFieldTypes.length 判断是否渲染「添加字段」按钮），company 分支改为 ['company']、user 分支改为 ['user']
- 列白名单为计算属性 showColumns：默认 DEFAULT_COLUMNS = ['onShow', 'editable', 'required']；有 query.columns 时按逗号拆分、trim 并仅保留 ALLOWED 内的项，picked.length 为 0 时回落默认三列，不会静默变成空列

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约（GET /admin/chamberConfig/formConfig），需经 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份；该请求显式传 {shId: this.$getShId()}，全局 Axios 封装再自动注入 shId / branchId 并按 md5(genSignStr(data) + timeStamp + secret) 附加 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 异步 created 从 $route.query 解构 formId 与 formType（别名 queryFormType），计算 currentFormType = this.formType || queryFormType（props 优先），再计算 useQueryFormId = formId && !(this.preferFormType && currentFormType)，据此决定走 query.formId 还是表单配置分支。；结果：得到是否采用 URL 上的 formId 的判定结果，并确定后续用于匹配字段池的 currentFormType。 （证据：`src/views/form/setFormField.vue#L61-L69`）
2. **[created]** 条件：仅在 useQueryFormId 为真（URL 带 formId 且不是「preferFormType 为 true 且 currentFormType 非空」）时 → 直接把 this.formId = formId || ''，不请求表单配置、不改 addfieldType（保持默认 ['expand']）、syncMemberType 保持初始 0。；结果：xhy-form 使用 URL 指定的表单 ID 渲染；因 syncMemberType 为 0，sync-apply-info-fields 不挂载；formType 分支的标题改写也不会发生。 （证据：`src/views/form/setFormField.vue#L70-L71`, `src/views/form/setFormField.vue#L47-L60`）
3. **[created]** 条件：仅在 useQueryFormId 为假（URL 未带 formId，或 preferFormType 为 true 且 currentFormType 非空而强制忽略 query.formId）时 → await this.getFormConfigMixin() 取表单配置：先读 Vuex 的 this.requestDataObj?.formConfig，命中则直接复用；未命中时经 RequestCacheDecorator(getFormConfig, {cacheTimeSec: 1}) 请求 GET /admin/chamberConfig/formConfig（传 {shId: this.$getShId()}），并把返回值 commit 到 Vuex 的 REQUEST_DATA_Obj.formConfig。随后按 currentFormType 分支：等于 'company' 时 updateViewsTagTitleMixin('单位字段设置')、formId = formConfig.companyForm || ''、addfieldType = ['company']、syncMemberType = 2；等于 'user' 时 updateViewsTagTitleMixin('个人字段设置')、formId = formConfig.userForm || ''、addfieldType = ['user']、syncMemberType = 1。（覆盖 `callId`: form__setFormField__c001__getFormConfig）；结果：确定个人/单位字段池对应的 formId 并改写页签标题；xhy-form 依 v-if="formId" 挂载，sync-apply-info-fields 因 syncMemberType 为 2 / 1 而嵌入 topRightSlot 插槽。 （证据：`src/views/form/setFormField.vue#L73-L85`, `src/views/form/setFormField.vue#L3-L15`, `src/common/mixins/requestDataMixins.js#L27-L37`）

## 四、用户核心交互流

### 入会申请字段同步完成后刷新字段配置列表（`flow_sync_apply_info_fields`）
- **触发入口**：`sync-apply-info-fields 组件同步成功事件（synced）` / `@synced="reloadFields"`（`src/views/form/setFormField.vue#L6-L14`）
- **前置条件**：syncMemberType 非 0（仅 formType 为 company 或 user 且走表单配置分支时才被置为 2 / 1）；xhy-form 已挂载（formId 非空），sync-apply-info-fields 已渲染在其 topRightSlot 插槽内
  1. 条件：仅在 this.$refs.fieldForm 存在时 → 监听子组件 sync-apply-info-fields 的 synced 事件，调用 reloadFields()，执行 this.$refs.fieldForm.getConfigList() 重新拉取当前表单的字段配置。 → 结果：同步入会申请字段后，字段配置表格即时刷新为同步后的字段列表；this.$refs.fieldForm 不存在时静默跳过。 （`src/views/form/setFormField.vue#L110-L116`, `src/views/form/setFormField.vue#L6-L14`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `form__setFormField__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__syncApplyInfoFields`（`src/components/xhyForm/syncApplyInfoFields.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：页面主体挂载共享表单配置组件 xhy-form，承担字段新增/编辑/排序/显隐/必填等全部写操作（内部约 25 个接口，含 getConfigList 等）；本页只通过 props 控制列白名单、分页与添加/编辑页按钮显隐以及可添加字段类型。（`src/views/form/setFormField.vue#L3-L15`）
- **[shared_component_open]** `comp__components__xhyForm__syncApplyInfoFields`：在 formType 为 company / user 时于 xhy-form 的 topRightSlot 插槽挂载入会申请字段同步组件（内部含 applyTypes、syncApplyInfoFields 接口），同步完成 emit synced 触发父页 reloadFields。（`src/views/form/setFormField.vue#L6-L14`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.formConfig`：getFormConfigMixin 未命中 this.requestDataObj.formConfig 缓存时，把 GET /admin/chamberConfig/formConfig 的返回值 commit 到 Vuex，后续页面复用不再重复请求。（`src/common/mixins/requestDataMixins.js#L27-L37`）

- **边界/异常**：URL 带 ?formId=xx 且未同时满足「preferFormType 为 true 且 currentFormType 非空」 → 走 query.formId 分支：不请求 /admin/chamberConfig/formConfig、不改写页签标题、addfieldType 保持 ['expand']、syncMemberType 保持 0，因此不在页面右上角渲染 sync-apply-info-fields。（`src/views/form/setFormField.vue#L68-L71`, `src/views/form/setFormField.vue#L57-L58`）
- **边界/异常**：props.preferFormType 为 true 且 props.formType / query.formType 非空 → useQueryFormId 为假，query.formId 被强制忽略并改走 getFormConfigMixin + formType 字段池，避免「从业字段」跳转残留的 formId 把基本字段错配成某个类型的表单。（`src/views/form/setFormField.vue#L34-L44`, `src/views/form/setFormField.vue#L67-L73`）
- **边界/异常**：currentFormType 既不是 'company' 也不是 'user'（且未走 query.formId 分支） → getFormConfigMixin 的返回值没有被任何分支消费，this.formId 仍为初始空字符串，v-if="formId" 不成立，xhy-form 与 sync-apply-info-fields 都不渲染（页面呈空壳）。（`src/views/form/setFormField.vue#L49-L49`, `src/views/form/setFormField.vue#L73-L85`, `src/views/form/setFormField.vue#L3-L3`）
- **边界/异常**：表单配置未返回对应字段池（formConfig.companyForm / formConfig.userForm 为空） → this.formId 被赋成空串（formConfig.xxxForm || ''），xhy-form 因 v-if="formId" 不渲染，无法配置字段。（`src/views/form/setFormField.vue#L74-L84`）
- **边界/异常**：query.columns 传入非法值或全部非法（不在 ['onShow', 'editable', 'required'] 内） → showColumns 计算属性 picked.length 为 0，回落 DEFAULT_COLUMNS 三列，不会把配置表变成没有列的空表。（`src/views/form/setFormField.vue#L98-L108`）
- **边界/异常**：Vuex 中 requestDataObj.formConfig 已有缓存 → getFormConfigMixin 直接返回缓存值，不发起 GET /admin/chamberConfig/formConfig；未命中时才请求并经 RequestCacheDecorator(cacheTimeSec: 1) 防并发重复请求后回填缓存。（`src/common/mixins/requestDataMixins.js#L27-L37`）
- **边界/异常**：sync-apply-info-fields 触发 synced 但 this.$refs.fieldForm 尚未就绪 → reloadFields 内 if (this.$refs.fieldForm) 不成立，直接跳过，不调用 getConfigList。（`src/views/form/setFormField.vue#L110-L116`）
- **边界/异常**：GET /admin/chamberConfig/formConfig 在网络层面失败（网络异常 / 超时） → axios 响应拦截器提示「后台不能连接，请检查网络或联系协会易系统管理员」后 reject，但该调用经 RequestCacheDecorator → FetchCache.getData 的内存缓存分支包裹：fetchFunction 抛错被 catch 捕获、仅 console.error 后返回 []，故 getFormConfigMixin 得到空对象（res?.data || {}）并 commit 为 formConfig，created 不会因失败中断；currentFormType 为 company / user 时 formConfig.companyForm / userForm 均为 undefined，this.formId 为空，xhy-form 因 v-if="formId" 不渲染（页面空壳）。（`src/api/FetchCache.js#L171-L195`, `src/common/mixins/requestDataMixins.js#L27-L37`, `src/plugins/axios.js#L177-L195`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：页面核心能力全部封装在共享组件内：xhy-form 含约 25 个接口（getDataList、classificationList、branchList、previewStatFields、openDefaultPages、getDataSourceOptions 等）承担字段配置读写，sync-apply-info-fields 含 applyTypes、syncApplyInfoFields 两个接口；本页切片只覆盖挂载条件与 props 传参，组件内部交互细节未展开，调用次数以组件 closure 统计为准。（`src/views/form/setFormField.vue#L3-L15`）
- **[other]**（`refId=None`）：/admin/chamberConfig/formConfig 是条件性接口：只有当 useQueryFormId 为假（无 query.formId，或 preferFormType + formType 组合强制走字段池）时才会发起，因此页面契约把该调用的 backendMatch 标记为 conditional；直接以 ?formId= 进入时本页不发生任何直接后端请求。（`src/views/form/setFormField.vue#L68-L73`, `src/common/mixins/requestDataMixins.js#L30-L33`）
