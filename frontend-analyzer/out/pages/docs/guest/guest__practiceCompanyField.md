# `/guest/practiceCompanyField` — 用户管理 > 从业机构字段

- **`pageId`**：`guest__practiceCompanyField` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/practiceCompany/practiceCompanyField.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1772-L1779`

## 一、页面概览

「从业机构字段」页（/guest/practiceCompanyField，路由名 practiceCompanyField）位于「用户管理 -> 从业机构字段」，是一个只负责承载共享表单组件的壳页面：created 仅从 $route.query 读取 formId / id / typeName，页面自身不发任何后端请求，formId 非空时挂载 xhy-form（:form-id、:addfieldType="['company','expand']"、:isRefField="true"、:inherit-fixed="false"、:subject-type="39"、:showColumns="['onShow', 'editable', 'required']"）由组件内部完成从业机构字段的增删改查。左侧菜单显隐由后端 res.path 重算，路由直达只校验登录态、无 adminPerm 级别拦截，也不按后端菜单路径拦截直达。页面把「岗位」按钮放进 xhy-form 的 registrationType 具名插槽并绑定 goRegistrationType()（router.push 携带 id 与 typeName 指向 /guest/regType 即 guest__regType），但 xhy-form 的模板没有声明承接该具名插槽的 <slot>，插槽内容不会被渲染，故「岗位」按钮与这次跳转均为不可达死代码。

## 二、四层权限与入口约束

- **访问入口**：从左侧导航「用户管理 -> 从业机构字段」进入 /guest/practiceCompanyField（asyncRouterMap 动态路由；meta.title = 从业机构字段）；页面本身没有默认 formId，只有 URL 携带 query.formId 时才渲染 xhy-form 主体（id / typeName 仅用于向 /guest/regType 透传）；本页未列入白名单，已登录用户可直接通过 URL 访问，未登录访问会被重定向到 /login（见 routeAccessRules）。
- **URL 参数**：formId=表单ID（created 直接赋给 this.formId，决定 v-if="formId" 是否挂载 xhy-form）；id=业务对象ID（仅被 goRegistrationType 用于 /guest/regType 的 query.id；该跳转因插槽未渲染而不可达，参数当前实际不生效）；typeName=类型名称（仅被 goRegistrationType 用于 /guest/regType 的 query.typeName；该跳转不可达，参数当前实际不生效）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/practiceCompanyField`） · 静态隐藏：`False`
- 该路由静态声明在 asyncRouterMap 中，未设置 staticHidden、无 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 左侧导航显隐运行时由 permission.js 的 getAddRoute 在第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端下发 /guest/practiceCompanyField 时菜单显示，未下发时隐藏；该重算只影响左侧菜单展示，不影响路由注册
- 本路由 meta.adminPerm 为空，不进入第 42–43 行的管理员级别比较分支，直接按 checkPathExistence 判断后端路径是否存在来决定 hidden

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 whiteList 白名单（isWhiteList: false），进入前必须已具备登录态
- beforeEach 中若 !getShId() || !getAdminId() || !getAuthorization() 成立（缺少任一身份要素），重定向至 /login（permission.js 第 160–168 行）
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达（本路由无 adminPerm 限制），不存在基于后端菜单路径的直达拦截，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 整个表单主体 xhy-form 受 v-if="formId" 控制：formId 为空（或 URL 未带该参数）时页面只剩一个空 div，无任何可操作元素
- 页面在 xhy-form 的 registrationType 具名插槽内放了「岗位」按钮（<template slot="registrationType"> 中 @click.stop="goRegistrationType()"），但共享组件 xhyForm.vue 的模板没有声明 <slot name="registrationType">（其具名插槽只有 topRightSlot / fieldId / onShow / editable / modifyAudit / passCart / expertShow / applyJobSlot / certNoSlot / registrationNo / certLevelOption / sourceSetSlot），该插槽内容不会被渲染，按钮实际不出现；formId 只决定 xhy-form 是否挂载
- xhy-form 固定传入 :addfieldType="['company','expand']"、:isRefField="true"、:inherit-fixed="false"、:subject-type="39"、:showColumns="['onShow', 'editable', 'required']" 与 :requiredDisabledFields="[]"，字段配置的列与主体类型由这些属性决定，页面无其它显隐/禁用于条件

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 解构 this.$route.query 得到 { formId, id, typeName } 并原样赋给同名 data 字段（data 初值为空串，created 直接覆盖、无 || 兜底，query 缺失时得到 undefined；无接口调用、无校验提示）；formId 非空时挂载共享组件 xhy-form（:form-id="formId"、:addfieldType="['company','expand']"、:isRefField="true"、:inherit-fixed="false"、:subject-type="39"、:showColumns="['onShow', 'editable', 'required']"、:requiredDisabledFields="[]"），字段配置的读写全部交给组件内部完成；页面提供的 registrationType 具名插槽没有宿主 <slot> 承接，「岗位」按钮不会渲染。；结果：formId 非空时按 URL 参数装配 form-id / subject-type=39 / 字段列等配置后渲染从业机构字段配置表单；本页自身不发任何后端请求，也无 loading 与错误提示逻辑。 （证据：`src/views/guest/practiceCompany/practiceCompanyField.vue#L29-L34`, `src/views/guest/practiceCompany/practiceCompanyField.vue#L3-L8`, `src/views/guest/practiceCompany/practiceCompanyField.vue#L21-L27`）

## 四、用户核心交互流

### （不可达）从「岗位」按钮跳转到执业岗位页（`flow_goto_registration_type`）
- **触发入口**：`岗位` / `@click.stop="goRegistrationType()"`（`src/views/guest/practiceCompany/practiceCompanyField.vue#L5-L7`）
- **前置条件**：formId 非空（v-if="formId"）：否则 xhy-form 不挂载；即便 formId 非空，页面传入的 registrationType 具名插槽在 xhyForm.vue 中没有对应的 <slot name="registrationType"> 承接，插槽内容被丢弃，「岗位」按钮不会渲染，本流程运行期不可触发（代码级死代码）
  1. 条件：无条件 → 假如按钮能被点击：goRegistrationType() 会调用 this.$router.push({ path: '/guest/regType', query: { id: this.id, typeName: this.typeName } })，把 created 中从本页 URL 取到的 id 与 typeName 原样透传；@click.stop 阻止事件冒泡。但按钮所在插槽未渲染，该方法实际不会被调用。 → 结果：设计意图是跳转到 guest__regType（/guest/regType，菜单标题「执业岗位」，目标页 created 读取 query.id / query.typeName）并携带 id 与 typeName；实际因按钮不可渲染而不可达，本页不发起接口请求、不做离开前保存。 （`src/views/guest/practiceCompany/practiceCompanyField.vue#L38-L46`, `src/views/guest/practiceCompany/practiceCompanyField.vue#L6`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `guest__regType`（参数：id, typeName，`src/views/guest/practiceCompany/practiceCompanyField.vue#L39-L45`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：页面唯一主体是共享表单组件 xhy-form（apiCallCount=25，涉及 getDataList / previewStatFields / openDefaultPages / getDataSourceOptions 等），从业机构字段的增删改查、显隐/必填配置与排序全部由组件内部完成，本页只传配置属性与 registrationType 插槽。（`src/views/guest/practiceCompany/practiceCompanyField.vue#L3-L8`）
- **[route_navigation]** `guest__regType (/guest/regType)`：goRegistrationType 以 router.push 跳转 guest__regType（/guest/regType，菜单标题「执业岗位」），query 携带 id 与 typeName；但入口按钮位于 xhy-form 的 registrationType 插槽内，而 xhyForm.vue 没有声明该具名插槽，按钮不会渲染，该跳转不可达。（`src/views/guest/practiceCompany/practiceCompanyField.vue#L6`, `src/views/guest/practiceCompany/practiceCompanyField.vue#L38-L46`）

- **边界/异常**：URL 未携带 query.formId（formId 为 undefined 或空串） → v-if="formId" 不成立，共享表单 xhy-form 不渲染，页面只剩空壳；created 未做任何兜底提示或重定向。即便 formId 非空，「岗位」入口也因插槽无承接而不渲染（见下条）。（`src/views/guest/practiceCompany/practiceCompanyField.vue#L3`, `src/views/guest/practiceCompany/practiceCompanyField.vue#L30-L31`）
- **边界/异常**：formId 非空、xhy-form 已挂载时，页面提供的 registrationType 具名插槽 → 页面模板用 <template slot="registrationType"> 放「岗位」按钮，但共享组件 xhyForm.vue 的模板没有 <slot name="registrationType"> 承接该具名插槽（其具名插槽只有 topRightSlot / fieldId / onShow / editable / modifyAudit / passCart / expertShow / applyJobSlot / certNoSlot / registrationNo / certLevelOption / sourceSetSlot 等），Vue 会丢弃插槽内容，按钮不渲染，goRegistrationType() 与 /guest/regType 跳转均为不可达死代码。（`src/views/guest/practiceCompany/practiceCompanyField.vue#L5-L7`, `src/components/xhyForm/xhyForm.vue#L28`, `src/components/xhyForm/xhyForm.vue#L168`, `src/components/xhyForm/xhyForm.vue#L245-L246`, `src/components/xhyForm/xhyForm.vue#L277-L279`）
- **边界/异常**：URL 缺少 query.id 或 query.typeName → created 把 undefined 直接赋给 this.id / this.typeName（覆盖 data 里的空串初值）；若 goRegistrationType 被调用，router.push 会忽略值为 undefined 的 query 键（等于未传 id / typeName），目标页 regType 的 created 取到 undefined，查不到对应岗位。（`src/views/guest/practiceCompany/practiceCompanyField.vue#L30-L33`, `src/views/guest/practiceCompany/practiceCompanyField.vue#L41-L44`）
- **边界/异常**：本页页级接口数量为 0 → 字段配置的全部读写（bundle 记 25 条内部接口）由挂载的 xhy-form 内部发起；页面自身没有 loading、异常提示、保存/取消按钮或离开守卫，任何取数失败只体现在组件内部。（`src/views/guest/practiceCompany/practiceCompanyField.vue#L3-L8`, `src/views/guest/practiceCompany/practiceCompanyField.vue#L36-L47`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：本页 0 条页级接口，从业机构字段的读取与保存（25 条内部接口）完全在共享组件 xhy-form 内完成，其内部交互与请求细节未在本页切片展开；本页只透传 form-id、addfieldType=['company','expand']、isRefField=true、inherit-fixed=false、subject-type=39、showColumns=['onShow','editable','required'] 与空 requiredDisabledFields。（`src/views/guest/practiceCompany/practiceCompanyField.vue#L3-L4`）
- **[runtime_dependent]**（`refId=None`）：formId / id / typeName 全部来自打开本页时 URL 上的 query，页面未做合法性校验；formId 为空则整页不渲染，故本页能否工作强依赖打开时的运行时参数。（`src/views/guest/practiceCompany/practiceCompanyField.vue#L29-L34`）
