# `/form/fieldIntegration` — 字段管理

- **`pageId`**：`form__fieldIntegration` · **菜单域**：`form` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/form/fieldIntegration.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L340-L348`

## 一、页面概览

「字段管理」页（/form/fieldIntegration）是协会各类表单字段配置的统一入口，用一级 Tab 平铺「会员字段 / 任职字段 / 个人字段 / 单位字段 / 专家字段 / 产品字段 / 从业登记字段 / 机构年审字段」八类字段配置。左侧菜单显隐由后端返回的角色路由 res.path 动态重算，登录后可直接用 URL 访问且本路由无 meta.adminPerm 限制；Tab 可由 ?tab= 深链指定，点击 Tab 时用 $router.replace 回写 query 而不刷新页面。页面自身只做 Tab 编排，字段增删改查全部委托给共享组件 member-field、xhy-form、set-form-field、practitioner-form-tabs、practitioner-type、expert-field 以及折叠子组件 member-offer-field / product-field。后端 4 个接口调用点（3 条不同接口）：/admin/chamberConfig/formConfig（任职字段与产品字段两处各有一次 getFormConfigMixin 调用点，命中 Vuex requestDataObj.formConfig 缓存即不再发包，只有首个未命中缓存的调用点真正请求一次）、/admin/actorType/typeList（个人字段 / 单位字段 Tab 的 loadTypes）与 /admin/practitionerType/typeList（从业登记字段 / 机构年审字段 Tab 的 loadTypes），均需 Bearer Token 鉴权。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「字段管理」进入 /form/fieldIntegration；也支持带 ?tab=<Tab 名> 深链直达指定一级 Tab（created 读取 this.$route.query.tab）。
- **URL 参数**：tab=一级 Tab 名称（member / offer / user / company / expert / product / practitioner / practiceCompany），created 与 watch('$route.query.tab') 都会读取；created 中非法值被 isValidTab 拒绝后保持默认 'member'，watch 中非法值不触发切换（保持当前 Tab）；id=人员/单位类型 ID：从类型行「从业字段」跳转带入，PractitionerTypeTabs 的 applyRouteTarget 依此定位到对应类型格；formId / registrationFormId / practitionerType / typeName=类型字段定位参数：handleTabClick 在切到非 practitioner/practiceCompany 的 Tab 时会从 query 中删除，避免 setFormField 优先读到残留的 query.formId 而把「基本字段」错配成某个类型的表单

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/form/fieldIntegration`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中只声明 meta.title「字段管理」与 meta.icon「sign」，未设置 meta.hidden（staticHidden 为假），也未配置 meta.adminPerm。
- 运行时由 permission.js 第 42–44 行按后端返回的角色路由重算 child.meta.hidden：child.meta.adminPerm 为空时取 !checkPathExistence(role, '/form', '/form/fieldIntegration')，后端 res.path 含该路径则左侧菜单显示、未含则隐藏——该重算只决定左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 集合（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）内，进入前必须先通过登录态校验：getShId()/getAdminId()/getAuthorization() 任一为空即 next({path:'/login'})。
- 登录态就绪后动态路由由 addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由 meta 中不含 adminPerm，因此不会因后端未下发该菜单路径而被拦截，菜单路径只影响第一层左侧导航显隐。

### 2.3 页内控件门控（`uiElementGuards`）
- 八个一级 Tab 面板均以 v-if 绑定 activeTab（v-if="activeTab === 'member'" 等），只有当前 Tab 的子组件被挂载，切换即销毁重建（各 Tab 子组件都带 :key 强制重建）。
- PractitionerTypeTabs 的「基本字段」格仅在 showBasic 为真时存在（v-if="showBasic"）：「个人字段 / 单位字段」用默认 showBasic=true，「从业登记字段 / 机构年审字段」显式传 :show-basic="false"。
- 类型 Tab 标题上的编辑/删除图标只在 v-if="activeTab === String(item.id)"（该类型被选中）时出现；删除图标再叠加 v-if="pane !== 'registration'"，即从业登记/机构年审侧不提供删除入口。
- 「类型管理」格与右上角「添加类型」按钮均受 v-if="showManage && pane !== 'registration'" 控制，从业侧两者都不显示。
- 每个类型格内的 practitioner-form-tabs 由 v-if="activeTab === String(item.id)" 懒加载，避免一次把所有类型（可能几十个）的表单接口全部打出去。
- 各字段表单容器均以 formId 非空为前提渲染：member-field / member-offer-field / set-form-field / product-field 为 v-if="formId"，expert-field 为 v-if="formConfig.expertForm"；formId 未就绪时对应表单不出现（产品字段另有「产品字段表单未初始化，请先执行本版本的初始化 SQL。」兜底文案）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 3 条 xhy-api 后端接口契约（/admin/chamberConfig/formConfig、/admin/actorType/typeList、/admin/practitionerType/typeList），均需经 org.springframework.security.web.authentication.AuthenticationFilter 配合 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId 与 MD5 请求签名。被委托的共享组件（xhy-form 25 个、practitioner-type 7 个 API 调用点）内部另有一批同样经全局 Axios 携带 Bearer Token 的表单接口。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created() 从 this.$route.query 解构出 tab，仅在 tab 为真且 this.isValidTab(tab) 成立时把 data 中的 activeTab 由默认值 'member' 改写为该值；isValidTab 的白名单为 ['member', 'offer', 'user', 'company', 'expert', 'product', 'practitioner', 'practiceCompany']。；结果：决定首屏渲染哪一个一级 Tab；tab 缺省或非法时停留在「会员字段」（activeTab: 'member'）。 （证据：`src/views/form/fieldIntegration.vue#L105-L117`, `src/views/form/fieldIntegration.vue#L138-L141`）
2. **[mounted]** 条件：仅在 activeTab === 'member'（默认值且 created 未改写）成立时 → 首屏挂载共享组件 member-field（v-if="activeTab === 'member'"、:key="'member-field'"），其自身 created 调用 getFormConfigMixin 取 /admin/chamberConfig/formConfig（命中 Vuex requestDataObj.formConfig 缓存时不再发包），并按 $fixedMemberType() || 1 决定展示个人或单位会员字段表单。；结果：「会员字段」Tab 内出现会员字段配置表（内部为 xhy-form，formId 未取到则不渲染）；该请求由共享组件内部发起，不计入本页 4 条 apiCalls。 （证据：`src/views/form/fieldIntegration.vue#L6-L11`, `src/views/member/memberList/memberField.vue#L3-L5`, `src/views/member/memberList/memberField.vue#L89-L97`）

## 四、用户核心交互流

### 切换一级字段 Tab 并把 tab 名同步回 URL query（`flow_switch_primary_tab`）
- **触发入口**：`一级 Tab 栏（会员字段 / 任职字段 / 个人字段 / 单位字段 / 专家字段 / 产品字段 / 从业登记字段 / 机构年审字段）` / `@tab-click="handleTabClick"`（`src/views/form/fieldIntegration.vue#L4`, `src/views/form/fieldIntegration.vue#L6-L77`）
  1. 条件：无条件 → handleTabClick(tab) 先构造 const query = { ...this.$route.query, tab: tab.name }，再判断 isPractitionerTab = tab.name === 'practitioner' || tab.name === 'practiceCompany'；当 !isPractitionerTab 时依次 delete query.id / query.typeName / query.formId / query.registrationFormId / query.practitionerType，最后 this.$router.replace({ path: this.$route.path, query }) 只改地址栏不刷新页面。 → 结果：URL query.tab 与当前 Tab 一致；v-if 驱动的子组件随之卸载/挂载，非从业类 Tab 的历史类型定位参数被清除。 （`src/views/form/fieldIntegration.vue#L143-L165`）
  2. 条件：仅在 tab && this.isValidTab(tab) && tab !== this.activeTab 成立时 → watch('$route.query.tab') 把 activeTab 同步为新的 tab 值（同一路由只换 query 时组件实例被复用、created 不再执行，只能靠该 watcher 同步）。 → 结果：深链进入或浏览器前进/后退改变 query.tab 时，Tab 内容跟随 URL 变化。 （`src/views/form/fieldIntegration.vue#L119-L130`）

### 查看与配置会员字段（默认 Tab）（`flow_member_field_tab`）
- **触发入口**：`「会员字段」Tab` / `@tab-click="handleTabClick" → v-if="activeTab === 'member'"`（`src/views/form/fieldIntegration.vue#L6-L11`）
- **前置条件**：activeTab === 'member'（首屏默认值，或用户点「会员字段」Tab）
  1. 条件：仅在 activeTab === 'member' 时 → 挂载共享组件 member-field（:key="'member-field'"）；其 created 内 getFormConfigMixin() 取 /admin/chamberConfig/formConfig 后按 $fixedMemberType() || 1 选定个人/单位会员 formId，通过 topRightSlot 提供会员类型切换与 sync-apply-info-fields 同步入口。 → 结果：会员字段配置表在 Tab 内渲染，字段的新增、排序、显隐与必填配置由组件内部的 xhy-form 完成。 （`src/views/form/fieldIntegration.vue#L6-L11`, `src/views/member/memberList/memberField.vue#L3-L34`）

### 配置任职字段并同步入会申请字段（`flow_offer_field_tab`）
- **触发入口**：`「任职字段」Tab` / `@tab-click="handleTabClick" → v-if="activeTab === 'offer'"`（`src/views/form/fieldIntegration.vue#L14-L19`）
- **前置条件**：activeTab === 'offer' 才挂载 member-offer-field；getFormConfigMixin 命中 Vuex requestDataObj.formConfig 时直接复用缓存、不重复发包
  1. 条件：仅在 activeTab === 'offer' 挂载 member-offer-field 时；其 created 内 getFormConfigMixin 仅在 requestDataObj.formConfig 未命中缓存（if (resData) return resData 不成立）时才真正发请求 → member-offer-field 的 created 调用 this.getFormConfigMixin()：先读 Vuex requestDataObj.formConfig，命中即返回；未命中则经 RequestCacheDecorator(getFormConfig, {cacheTimeSec: 1}) 请求 GET /admin/chamberConfig/formConfig（带 shId），成功后 commit('REQUEST_DATA_Obj', {...requestDataObj, formConfig: res}) 回填缓存。（`callId`: form__fieldIntegration__c001__getFormConfig） → 结果：回调中 this.formId = res?.offerForm || ''；formId 非空后 v-if="formId" 成立，挂载共享组件 xhy-form（show-title「任职字段」、with-page、addfieldType ['member']、canClosePage=false）。 （`src/views/member/memberOffer/memberOfferField.vue#L3-L5`, `src/views/member/memberOffer/memberOfferField.vue#L45-L49`, `src/common/mixins/requestDataMixins.js#L27-L37`）
  2. 条件：仅在 xhy-form 的 topRightSlot 回传的 Number(pageFlag) === 26 成立时 → 插槽内挂载共享组件 sync-apply-info-fields（:form-id="formId"、:page-id="pageId"、:member-type="1"），其同步完成后触发 @synced="reloadFields"。 → 结果：reloadFields 在 this.$refs.fieldForm 存在时调用其 getConfigList()，重新拉取当前分页的任职字段配置。 （`src/views/member/memberOffer/memberOfferField.vue#L6-L14`, `src/views/member/memberOffer/memberOfferField.vue#L51-L56`）

### 配置产品字段（`flow_product_field_tab`）
- **触发入口**：`「产品字段」Tab` / `@tab-click="handleTabClick" → v-if="activeTab === 'product'"`（`src/views/form/fieldIntegration.vue#L50-L55`）
- **前置条件**：activeTab === 'product' 才挂载 product-field；getFormConfigMixin 命中 Vuex 缓存时不重复请求
  1. 条件：仅在 activeTab === 'product' 挂载 product-field 时；其 async created 中同样仅在 requestDataObj.formConfig 未命中缓存时才真正发请求 → product-field 的 async created 中 await this.getFormConfigMixin()（同一个 mixin 方法，来源 src/common/mixins/requestDataMixins.js），拿到配置后 this.formId = formConfig.productForm || ''。（`callId`: form__fieldIntegration__c002__getFormConfig） → 结果：formId 非空时渲染 xhy-form（:subject-type="0"、:show-columns="['onShow', 'editable', 'required']"、:with-page="false"、:addfield-type="['expand']"）；formId 为空时改为显示「产品字段表单未初始化，请先执行本版本的初始化 SQL。」。 （`src/views/database/productLib/components/productField.vue#L3-L15`, `src/views/database/productLib/components/productField.vue#L35-L38`）

### 配置专家字段（`flow_expert_field_tab`）
- **触发入口**：`「专家字段」Tab` / `@tab-click="handleTabClick" → v-if="activeTab === 'expert'"`（`src/views/form/fieldIntegration.vue#L42-L47`）
- **前置条件**：activeTab === 'expert' 才挂载 expert-field
  1. 条件：仅在 activeTab === 'expert' 时 → 挂载共享组件 expert-field（:key="'expert-field'"）；其 created 中 await getFormConfigMixin() 后把 formConfig 收窄为 { userForm, expertForm }，模板以 v-if="formConfig.expertForm" 决定是否渲染 xhy-form（show-title「专家字段」、:subject-type="28"、show-columns 三列、addfieldType 为空数组），插槽内在 Number(pageFlag) === 26 时再挂 sync-apply-info-fields。 → 结果：专家字段配置表按 expertForm 渲染，可增删自定义专家字段并同步入会申请字段。 （`src/views/form/fieldIntegration.vue#L42-L47`, `src/views/expert/expertField.vue#L3-L16`, `src/views/expert/expertField.vue#L40-L47`）

### 个人字段 / 单位字段：基本字段与各类型字段平铺配置（`flow_user_company_types`）
- **触发入口**：`「个人字段」/「单位字段」Tab（二级 Tab 栏：基本字段 | 类型1 | 类型2 … | 类型管理）` / `@tab-click="handleTabClick" → v-if="activeTab === 'user'" / v-if="activeTab === 'company'"`（`src/views/form/fieldIntegration.vue#L22-L39`）
- **前置条件**：一级 Tab 为 user（:subject-type="1" form-type="user"）或 company（:subject-type="2" form-type="company"），故 PractitionerTypeTabs 的 pane 取默认 'practitioner'、showBasic 取默认 true、showManage 取默认 true
  1. 条件：无条件（PractitionerTypeTabs 的 created 内） → async created 先 await this.loadTypes()：inRegistrationPane = this.pane === 'registration' 为 false，于是走 await actorTypeList(params)，params = { shId: this.$getShId(), subjectType: this.subjectType }；res.errno !== 0 时 $message.warning(res.errmsg) 并 return，否则 this.typeList = res?.data || []。（`callId`: form__fieldIntegration__c004__actorTypeList） → 结果：二级 Tab 按类型平铺渲染；data 中 activeTab 初值为 this.showBasic ? 'basic' : ''，此处因 showBasic 为真落在「基本字段」。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L148-L166`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L211-L224`）
  2. 条件：仅在 loadTypes 完成后 this.$route.query.id 命中 typeList（applyRouteTarget 返回 true）时 → applyRouteTarget() 读取 target = this.$route?.query?.id，若 typeList 中存在 String(item.id) === String(target) 则 this.activeTab = String(target) 并 return true，跳过后续 fallbackTab 回落。 → 结果：URL 上带 id 且命中本 pane 的类型列表时直接定位到该类型格，而不是停在默认的「基本字段」；不命中时保持现有 activeTab 不变（类型行「从业字段」跳转落在从业登记字段 / 机构年审字段 Tab 的实例上，同样走这段逻辑定位类型格）。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L156-L166`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L183-L190`）
  3. 条件：仅在 activeTab 仍为空或不在 validTabs 内时 → loadTypes 计算 validTabs = ['basic', 'types', ...list.map(item => String(item.id))]；若 !this.activeTab || !validTabs.includes(this.activeTab)，用 fallbackTab(list) 回落——showBasic 为真返回 'basic'，否则 list 非空取 String(list[0].id)、为空返回 'types'。 → 结果：当前选中的类型被删掉或本来未选中时，Tab 回落到一个真实存在的格子，不会停在已不存在的类型上。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L197-L202`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L226-L232`）
  4. 条件：仅在 activeTab === 'basic'（本 Tab 默认）时 → 「基本字段」格挂载共享组件 set-form-field（:key="`basic-${formType}`"、:form-type="formType"、prefer-form-type）；其 created 解构 $route.query 的 { formId, formType }，因 preferFormType 且 currentFormType 非空使 useQueryFormId 为 false，改由 getFormConfigMixin 取 formConfig.companyForm（currentFormType === 'company'，同时 addfieldType=['company']、syncMemberType=2、标题改「单位字段设置」）或 formConfig.userForm（currentFormType === 'user'，addfieldType=['user']、syncMemberType=1、标题改「个人字段设置」）。 → 结果：基本字段按属人池/属单位池渲染 xhy-form（show-columns 默认 ['onShow','editable','required']），并据 syncMemberType 在插槽内挂载 sync-apply-info-fields。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L6-L13`, `src/views/form/setFormField.vue#L3-L14`, `src/views/form/setFormField.vue#L61-L86`）
  5. 条件：仅在 activeTab === String(item.id)（某个类型被选中）时 → 每个类型格懒加载共享组件 practitioner-form-tabs（:key="`type-${item.id}`"、:practitioner-type="subjectType"、:show-type-select="false"、:type-info="item"、embedded、:only-pane="pane"），同时显示标题上的编辑图标。 → 结果：只挂载当前所选类型的字段表单，未选中的类型不发任何请求。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L16-L20`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L42-L54`）
  6. 条件：仅在 showManage && pane !== 'registration'（本 Tab 下两者均为默认真值）时 → 渲染最后一格「类型管理」：共享组件 practitioner-type（ref="typeManager"、:subject-type="subjectType"、:show-practitioner-config="pane === 'registration'"、:only-registration="pane === 'registration'"、embedded、@changed="loadTypes"）；同时右上角出现「添加类型」按钮。 → 结果：人员/单位类型的名称与开关在「类型管理」格维护，类型变化后 @changed 触发 loadTypes 重建平铺 Tab。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L59-L68`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L72-L74`）

### 从业登记字段 / 机构年审字段：按类型配置登记与年审字段（`flow_registration_types`）
- **触发入口**：`「从业登记字段」/「机构年审字段」Tab` / `@tab-click="handleTabClick" → v-if="activeTab === 'practitioner'" / v-if="activeTab === 'practiceCompany'"`（`src/views/form/fieldIntegration.vue#L58-L77`）
- **前置条件**：practitioner-type-tabs 传入 pane="registration"、:show-basic="false"，subject-type 分别为 1（人员侧）与 2（机构侧）
  1. 条件：无条件（PractitionerTypeTabs 的 created 内） → loadTypes 中 inRegistrationPane = this.pane === 'registration' 为 true，于是走 await practitionerTypeList(params)，params 仍为 { shId: this.$getShId(), subjectType: this.subjectType }；该接口由服务端过滤、恒只返回「已开启登记」的类型，前端不再二次 filter。（`callId`: form__fieldIntegration__c003__practitionerTypeList） → 结果：每个已开启登记/年审的类型各占一格；无「基本字段」格（:show-basic="false"），activeTab 先为 '' 再按 fallbackTab 落到第一个类型（无类型则 'types'）。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L204-L224`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L148-L154`）
  2. 条件：仅在 pane === 'registration' 时 → 不渲染「类型管理」格与「添加类型」按钮（v-if="showManage && pane !== 'registration'" 不成立），改为渲染一个 v-show="false" 的 practitioner-type 隐藏实例（:show-basic-fields="false"、:show-practitioner-config="true"、:only-registration="true"、@changed="loadTypes"）作为编辑弹窗的挂载点；类型标题上只保留编辑图标，删除图标因 v-if="pane !== 'registration'" 不成立而缺席。 → 结果：从业侧只能编辑「从业相关配置」（弹窗 append-to-body，不受 v-show=false 影响），不能在此改名或删除类型本身。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L28-L40`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L72-L88`）
  3. 条件：仅在 activeTab === String(item.id) 时 → 每格渲染 practitioner-form-tabs 且 :only-pane="pane"（'registration'），只展示该类型的登记/年审字段子 tab；类型已由外层 Tab 决定，故 :show-type-select="false" 关掉组件内的类型下拉。 → 结果：从业登记/机构年审字段按类型分别配置，互不干扰。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L42-L54`）

### 编辑人员/单位类型（`flow_edit_type`）
- **触发入口**：`类型 Tab 标题上的编辑图标（title「编辑类型」）` / `@click.stop="editType(item)"`（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L30-L31`）
- **前置条件**：该类型 Tab 处于选中态：外层 template 受 v-if="activeTab === String(item.id)" 控制，未选中的类型不显示图标
  1. 条件：无条件 → editType(row) → this.callTypeManager('update', row)：优先取 this.$refs.typeManager 并调用其 update(row) 打开类型编辑弹窗；若取不到 ref，则先 this.activeTab = 'types'，$nextTick 后重试取 ref 并调用，仍取不到则 console.error('类型管理块未挂载，无法执行:', method) 并 $message.error('页面还没准备好，请稍后再试')。 → 结果：弹出该类型的编辑框（内部按需加载证书与管理机构选项）；保存或改名后类型管理块 emit changed → loadTypes 刷新平铺 Tab。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L243-L245`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L263-L279`）

### 删除人员/单位类型（`flow_delete_type`）
- **触发入口**：`类型 Tab 标题上的删除图标（title「删除类型」）` / `@click.stop="removeType(item)"`（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L32-L38`）
- **前置条件**：仅在个人字段/单位字段侧可用：外层 template 受 v-if="activeTab === String(item.id)" 约束，删除图标再受 v-if="pane !== 'registration'" 约束，从业登记/机构年审侧没有该入口
  1. 条件：无条件 → removeType(row) → this.callTypeManager('del', row) → this.$refs.typeManager.del(row)（类型管理块自带二次确认与占用校验）；ref 缺失时同样先切到 'types' 格再 $nextTick 重试。 → 结果：确认删除后类型管理块 emit changed → loadTypes 重新拉类型列表，失效的 activeTab 由 fallbackTab 回落到存在的格子。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L251-L253`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L226-L232`）

### 新增人员/单位类型（`flow_add_type`）
- **触发入口**：`添加类型` / `@click="addType"`（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L72-L74`）
- **前置条件**：按钮受 v-if="showManage && pane !== 'registration'" 控制：个人字段/单位字段侧显示，从业登记/机构年审侧不显示
  1. 条件：无条件 → addType() 先把 this.activeTab 置 'types' 以挂载/显示类型管理格，然后 this.$nextTick(() => this.callTypeManager('add')) 调用类型管理块的 add() 弹出新增框。 → 结果：弹出新增类型对话框；创建成功后 @changed 触发 loadTypes，新类型出现在平铺 Tab 中。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L281-L287`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L59-L68`）

### 路由 query.id 变化时重新定位到对应类型格（`flow_route_id_watch`）
- **触发入口**：`（无页面内按钮，由上游 URL query 变化触发）` / `watch: '$route.query.id'`（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L168-L176`）
- **前置条件**：同一路由只换 query 跳转时组件实例被复用，created 不再执行
  1. 条件：无条件 → watch '$route.query.id' 调用 applyRouteTarget()：target 命中 typeList 时 this.activeTab = String(target)，未命中则保持当前 activeTab 不变。 → 结果：从类型行「从业字段」再次深链到另一个类型时，平铺 Tab 能切换到新目标类型。 （`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L168-L176`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L183-L190`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `form__fieldIntegration__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `form__fieldIntegration__c002__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae806676055857e8def08fa8e445f378df06f715ec30cc4e78ccc51d` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `form__fieldIntegration__c003__practitionerTypeList` | loadTypes | `GET /admin/practitionerType/typeList` | `8218eb4b2af1f66d47e2fe8afbc53aebfae55487a8cd164c4e2d577693595244` | - | `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L219` |
| `form__fieldIntegration__c004__actorTypeList` | loadTypes | `GET /admin/actorType/typeList` | `24dfe64a447fe9e447dafe5dac033167907fa64d260a3cbc9c2d93f97295ea05` | - | `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L220` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__member__memberList__memberField`（`src/views/member/memberList/memberField.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__syncApplyInfoFields`（`src/components/xhyForm/syncApplyInfoFields.vue`，确定性：`conditional`）
  - `comp__views__form__setFormField`（`src/views/form/setFormField.vue`，确定性：`conditional`）
  - `comp__views__guest__practitioner__practitionerFormTabs`（`src/views/guest/practitioner/practitionerFormTabs.vue`，确定性：`conditional`）
  - `comp__views__guest__practitioner__practitionerType`（`src/views/guest/practitioner/practitionerType.vue`，确定性：`conditional`）
  - `comp__views__expert__expertField`（`src/views/expert/expertField.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `replace` → `this.$route.path`（参数：tab，`src/views/form/fieldIntegration.vue#L161-L164`）

## 七、副作用与异常边界

- **[route_navigation]** `/form/fieldIntegration?tab=<Tab 名>`：handleTabClick 用 this.$router.replace({ path: this.$route.path, query }) 把 tab 名写回 URL，并在非从业类 Tab 上删除 id/typeName/formId/registrationFormId/practitionerType，仅更新地址不触发刷新。（`src/views/form/fieldIntegration.vue#L147-L165`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj.formConfig`：getFormConfigMixin 在未命中 requestDataObj.formConfig 缓存时，把 /admin/chamberConfig/formConfig 的 data 写入 Vuex（commit('REQUEST_DATA_Obj', {...requestDataObj, formConfig: res})），供会员字段、任职字段、专家字段、产品字段、基本字段等各 Tab 组件复用同一份 formId 配置。（`src/common/mixins/requestDataMixins.js#L27-L37`）
- **[shared_component_open]** `comp__views__member__memberList__memberField`：默认 Tab（activeTab === 'member'）挂载会员字段配置组件 member-field，本页仅透传 :key 不做额外参数控制。（`src/views/form/fieldIntegration.vue#L6-L11`）
- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：任职字段、专家字段、产品字段、基本字段、各类型字段的配置主体都是共享组件 xhy-form（内部 25 个 API 调用点），本页与其折叠子组件只负责传 formId、show-columns、addfieldType、with-page 等参数。（`src/views/member/memberOffer/memberOfferField.vue#L3-L5`, `src/views/database/productLib/components/productField.vue#L3-L15`, `src/views/form/setFormField.vue#L3-L5`）
- **[shared_component_open]** `comp__components__xhyForm__syncApplyInfoFields`：入会申请字段同步组件在会员字段（member-field 内 syncMemberType(pageFlag) 返回 1/2 时）、任职字段（Number(pageFlag) === 26）、基本字段（syncMemberType 为真）、专家字段（Number(pageFlag) === 26）四处插槽内按条件挂载，同步成功后各自触发 reloadFields → fieldForm.getConfigList()。（`src/views/member/memberList/memberField.vue#L12-L18`, `src/views/member/memberOffer/memberOfferField.vue#L6-L14`, `src/views/form/setFormField.vue#L6-L14`, `src/views/expert/expertField.vue#L7-L15`）
- **[shared_component_open]** `comp__views__expert__expertField`：「专家字段」Tab 挂载 expert-field；formConfig.expertForm 为空时其内部 xhy-form 不渲染。（`src/views/form/fieldIntegration.vue#L42-L47`, `src/views/expert/expertField.vue#L3-L5`）
- **[shared_component_open]** `comp__views__guest__practitioner__practitionerType`：「类型管理」格（个人字段/单位字段）与从业侧的隐藏实例（pane === 'registration'）都挂 practitioner-type，作为类型新增/编辑/删除弹窗与从业相关配置的宿主，@changed 统一回流 loadTypes。（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L59-L68`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L78-L88`）
- **[shared_component_open]** `comp__views__guest__practitioner__practitionerFormTabs`：每个类型格按 activeTab === String(item.id) 懒加载 practitioner-form-tabs，:only-pane 决定展示类型自身字段（practitioner）还是登记/年审字段（registration）。（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L42-L54`）
- **[shared_component_open]** `comp__views__form__setFormField`：「基本字段」格挂 set-form-field 并传 prefer-form-type，强制按 formType（user/company）取属人池/属单位池表单，忽略 URL 上残留的 query.formId。（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L6-L13`, `src/views/form/setFormField.vue#L61-L86`）
- **[other]** `RequestCacheDecorator(getFormConfig, {cacheTimeSec: 1})`：多个 Tab 组件在同一秒内先后挂载时，getFormConfigMixin 用 1 秒缓存装饰器合并并发请求，避免重复打 /admin/chamberConfig/formConfig。（`src/common/mixins/requestDataMixins.js#L32-L36`）

- **边界/异常**：?tab= 传入的值不在 isValidTab 白名单内（例如 tab=unknown） → created 中 isValidTab(tab) 为假，activeTab 保持默认 'member'，页面渲染「会员字段」Tab。（`src/views/form/fieldIntegration.vue#L111-L117`, `src/views/form/fieldIntegration.vue#L138-L141`）
- **边界/异常**：/admin/actorType/typeList 或 /admin/practitionerType/typeList 返回 errno !== 0 → loadTypes 中 $message.warning(res.errmsg) 并 return，typeList 保持原值（首次加载即保持空数组），不渲染任何类型格。（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L221-L224`）
- **边界/异常**：loadTypes 请求抛错 → catch 中 console.error('获取类型列表失败:', error) 并 $message.error('获取类型列表失败')，平铺 Tab 不更新。（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L233-L236`）
- **边界/异常**：当前选中的类型被删除，或 activeTab 不在 validTabs（['basic','types', ...类型 id]）内 → activeTab 由 fallbackTab(list) 回落：showBasic 为真回 'basic'，否则 list 非空取 String(list[0].id)、为空回 'types'，避免停在一个已不存在的格子上导致内容整块空白。（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L197-L202`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L226-L232`）
- **边界/异常**：点编辑/删除/添加时 this.$refs.typeManager 取不到（类型管理块未挂载） → callTypeManager 先切到 'types' 格并 $nextTick 重试；仍取不到则 console.error('类型管理块未挂载，无法执行:', method) 并 $message.error('页面还没准备好，请稍后再试')，不会静默无反应。（`src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L263-L279`）
- **边界/异常**：/admin/chamberConfig/formConfig 未返回 productForm → product-field 的 formId 为空字符串，v-if="formId" 不成立，改为渲染提示「产品字段表单未初始化，请先执行本版本的初始化 SQL。」。（`src/views/database/productLib/components/productField.vue#L3-L15`, `src/views/database/productLib/components/productField.vue#L35-L38`）
- **边界/异常**：formConfig 未返回 offerForm / expertForm → member-offer-field 的 formId 为 ''（res?.offerForm || ''），expert-field 的 formConfig.expertForm 为 ''，两者内部的 xhy-form 都因 v-if 不成立而不渲染，Tab 内为空白。（`src/views/member/memberOffer/memberOfferField.vue#L3-L5`, `src/views/member/memberOffer/memberOfferField.vue#L45-L49`, `src/views/expert/expertField.vue#L3-L5`）
- **边界/异常**：从类型行跳转过来时 URL 上带 id/formId 等类型定位参数，随后切到非从业类 Tab → handleTabClick 在 !isPractitionerTab 时删除 query 上的 id/typeName/formId/registrationFormId/practitionerType，避免 setFormField 优先读 query.formId 把「基本字段」错配成某个类型的表单。（`src/views/form/fieldIntegration.vue#L147-L164`, `src/views/form/setFormField.vue#L61-L72`）
- **边界/异常**：switch 一级 Tab 后返回上一级（浏览器后退） → watch('$route.query.tab') 检测到 tab 合法且与当前 activeTab 不同则同步切换；query.tab 缺失或非法时不做任何切换。（`src/views/form/fieldIntegration.vue#L124-L130`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页的字段读写能力全部封装在委托组件内：xhy-form（25 个 API 调用点，含 getDataList/getDataSourceOptions/openDefaultPages 等）、practitioner-type（7 个 API 调用点，含 practitionerTypeInfo/savePractitionerTypeConfig/practitionerDeleteType）、practitioner-form-tabs、set-form-field、sync-apply-info-fields（applyTypes/syncApplyInfoFields）以及 member-field；这些内部交互细节未在本页入口切片展开，本页只覆盖编排层面的调用点。（`src/views/form/fieldIntegration.vue#L6-L77`, `src/views/member/memberOffer/memberOfferField.vue#L45-L56`, `src/views/guest/practitioner/components/PractitionerTypeTabs.vue#L211-L237`）
- **[runtime_dependent]**（`refId=None`）：一级 Tab 的首屏归属取决于运行时 URL 的 query.tab（缺省或非法时落在 member），后端角色路由是否下发 /form/fieldIntegration 只影响左侧菜单显隐，不影响 Tab 归属与 URL 直达；各表单能否渲染取决于 /admin/chamberConfig/formConfig 运行时返回的 offerForm/expertForm/productForm/companyForm/userForm；类型平铺 Tab 的格数取决于 /admin/actorType/typeList、/admin/practitionerType/typeList 返回的类型数量。静态源码无法给出这些运行时取值。（`src/permission.js#L42-L44`, `src/views/form/fieldIntegration.vue#L111-L117`, `src/views/database/productLib/components/productField.vue#L35-L38`）
