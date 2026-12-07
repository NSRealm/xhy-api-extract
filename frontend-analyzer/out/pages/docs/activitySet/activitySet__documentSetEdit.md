# `/activitySet/documentSetEdit` — 活动管理 > 活动文档详情

- **`pageId`**：`activitySet__documentSetEdit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/pc/documentSet/documentSetEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`, `FE-CACHE-01`
- **源码证据**：`src/router/index.js#L2098-L2106`

## 一、页面概览

该页面为「活动管理 / 活动文档详情」编辑页（`/activitySet/documentSetEdit`，源码位于 `src/views/pc/documentSet/documentSetEdit.vue`），静态配置 `meta.hidden: true` 并受后端 `res.path` 控制左侧菜单显隐，路由直达仅要求已登录态且不按 `res.path` 拦截。首屏从路由 `query.id` 读取记录 ID，通过局部混入 `requestDataMixins` 获取协会表单配置（命中缓存或调用 `GET /admin/chamberConfig/formConfig`）定位 `activityDocForm`，再通过 `FormUtils.getFirstFieldList` 加载动态字段并挂载 `form-list` 渲染折叠表单；点击底部固定栏「保 存」完成表单校验后调用 `saveFormAnswerList` 保存并返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 活动文档详情」（`/activitySet/documentSetEdit`），静态配置 `meta.hidden: true`，通常由活动文档列表页携带 `query.id`（编辑）或不带 `id`（新增）跳转进入。
- **URL 参数**：`query.id`（可选）：活动文档记录 ID，写入 `actRowId`，作为 `FormUtils.getFirstFieldList` 回显参数、`<form-list :record-id="actRowId">` 以及保存接口的 `recordId`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/documentSetEdit`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，并由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/documentSetEdit` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 外层卡片绑定 `v-loading="requestLoading"`（初始为 `true`，待表单字段加载结束在 `finally` 中置为 `false`）；当屏幕缩放级别 `zoomLevel < 110` 时为表单附加 `x-mr-100px` 样式类。
- 折叠面板「活动文档信息」及内部 `<form-list>` 仅在 `v-if="actFormContent.length"`（动态字段数组非空）时渲染。
- 底部固定操作栏 `<fixed-bottom-btn>` 中的「保 存」按钮在提交期间通过 `:loading="loading"` 展示加载态。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`allowlist`, `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页经局部混入 `requestDataMixins` 关联的 4 个已匹配后端接口均归属 `xhy-api` 服务，后端鉴权覆盖 `allowlist` 与 Spring Security `AuthenticationFilter` + `TokenAuthenticationManager`（Bearer Token 校验）；请求经全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名，并叠加 1 秒防并发缓存 `RequestCacheDecorator` 与 Vuex 字典缓存。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（若 Vuex `requestDataObj.formConfig` 未命中缓存则发起后端请求） → 读取 `this.$route.query.id` 赋值 `actRowId`，调用 `getUserDetail()` -> `this.getFormConfigMixin()`（经 `RequestCacheDecorator` 请求 `getFormConfig` 并写回 Vuex `REQUEST_DATA_Obj`）获取 `formRes.activityDocForm` 作为 `actFormId`，随后调用 `FormUtils.getFirstFieldList({ shId, formId, recordId })` 拉取动态字段配置并在 `finally` 中关闭 `requestLoading`。（覆盖 `callId`: activitySet__documentSetEdit__c001__getFormConfig）；结果：填充 `actFormContent` 满足 `v-if="actFormContent.length"` 条件并挂载 `form-list` 展示可编辑文档字段，同时底部挂载 `fixed-bottom-btn` 操作条。 （证据：`src/views/pc/documentSet/documentSetEdit.vue#L6-L18`, `src/views/pc/documentSet/documentSetEdit.vue#L58-L82`, `src/common/mixins/requestDataMixins.js#L27-L37`）
2. **[mixin_hook]** 条件：当通过局部混入 `src/common/mixins/requestDataMixins.js` 暴露的字典加载方法被调用且对应 Vuex 缓存未命中时（国际区号 `phoneOptions`、省市区 `regionList.length === 0`、会员标签 `memberLabelOptions`） → 分别经 `RequestCacheDecorator(apiFn, {cacheTimeSec: 1})` 按需请求 `getPhoneArea`、`regionList`、`getTagGroupList` 并将结果提交至 Vuex（`REQUEST_DATA_Obj` 或 `regionList`）缓存。（覆盖 `callId`: activitySet__documentSetEdit__c002__getPhoneArea, activitySet__documentSetEdit__c003__regionList, activitySet__documentSetEdit__c004__getTagGroupList）；结果：为动态表单字段（手机号区号、省市区、会员标签等）提供去重且会话内复用的静态字典缓存。 （证据：`src/views/pc/documentSet/documentSetEdit.vue#L24`, `src/views/pc/documentSet/documentSetEdit.vue#L33`, `src/common/mixins/requestDataMixins.js#L40-L86`）

## 四、用户核心交互流

### 校验并保存活动文档动态表单（`save_activity_document_form`）
- **触发入口**：`保 存` / `@click="save()"`（`src/views/pc/documentSet/documentSetEdit.vue#L13-L18`）
- **前置条件**：动态表单 `<form-list ref="actFormListRef">` 校验需通过（`FormUtils.getFormValidationResult` 不返回 `-1` 或空值）。
  1. 条件：点击底部固定栏「保 存」按钮时 → 开启按钮 `loading`，调用 `FormUtils.getFormValidationResult(this.$refs.actFormListRef, false)` 校验并收集答案；若返回 `-1` 则结束提交，否则序列化 `{ shId, recordId: actRowId, formId: actFormId, answers }` 调用 `saveFormAnswerList` 保存。 → 结果：弹出 `res.errmsg` 成功或警告提示；当 `res.errno === 0` 时调用混入方法 `returnBack()` 关闭页签并返回上一页，最后关闭 `loading`。 （`src/views/pc/documentSet/documentSetEdit.vue#L85-L108`, `src/common/mixin.js#L423-L426`）

### 放弃编辑并返回上一页（`return_previous_page`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/pc/documentSet/documentSetEdit.vue#L16`）
- **前置条件**：方法来自局部混入 `src/common/mixin.js`。
  1. 条件：无条件 → 执行 `returnBack()`，调用 `this.$closeTagView()` 关闭当前页签并执行 `this.$router.go(-1)` 返回上一页。 → 结果：退出活动文档编辑页并返回上游页面。 （`src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__documentSetEdit__c001__getFormConfig` | getFormConfigMixin | `GET /admin/chamberConfig/formConfig` | `2d634e51ae...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L33` |
| `activitySet__documentSetEdit__c002__getPhoneArea` | getAreaPhoneMixin | `GET /admin/region/allAreaMobileCode` | `1f61a3cfba...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L46` |
| `activitySet__documentSetEdit__c003__regionList` | getRegionListMixin | `GET /admin/region/regionList` | `c5a9e598ea...` | else of if (this.$store.state.regionList.length) | `src/common/mixins/requestDataMixins.js#L59` |
| `activitySet__documentSetEdit__c004__getTagGroupList` | getMemberLabelListMixin | `GET /admin/tag/groupList` | `27d8d26078...` | if (resData) return resData; | `src/common/mixins/requestDataMixins.js#L77-L81` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__formList`（`src/components/xhyForm/formList.vue`，确定性：`conditional`）
  - `comp__components__util__fixedBottomBtn`（`src/components/util/fixedBottomBtn.vue`，确定性：`confirmed`）

## 七、副作用与异常边界

- **[api_mutation]** `src/api/xhyForm.js#saveFormAnswerList`：点击「保 存」并通过动态表单校验后提交活动文档表单答案。（`src/views/pc/documentSet/documentSetEdit.vue#L100-L103`）
- **[vuex_write]** `Vuex:REQUEST_DATA_Obj / regionList`：局部混入 `requestDataMixins` 在首次拉取表单配置、国际区号、省市区及会员标签时将结果写入 Vuex 缓存。（`src/common/mixins/requestDataMixins.js#L35`, `src/common/mixins/requestDataMixins.js#L48`, `src/common/mixins/requestDataMixins.js#L61`, `src/common/mixins/requestDataMixins.js#L84`）
- **[shared_component_open]** `comp__components__xhyForm__formList`：在折叠面板内挂载 `form-list` 动态表单组件渲染活动文档字段及子表单。（`src/views/pc/documentSet/documentSetEdit.vue#L6-L8`）
- **[shared_component_open]** `comp__components__util__fixedBottomBtn`：页面底部挂载 `fixed-bottom-btn` 固定悬浮条承载「保 存」「返 回」按钮。（`src/views/pc/documentSet/documentSetEdit.vue#L13-L18`）

- **边界/异常**：首屏 `FormUtils.getFirstFieldList(params)` 抛错或返回空数组 → 抛错时在 `catch` 中弹出警告提示 `error.errmsg || '获取表单数据失败'` 并在 `finally` 关闭 `requestLoading`；当 `actFormContent` 为空时折叠面板与 `<form-list>` 不会渲染。（`src/views/pc/documentSet/documentSetEdit.vue#L6`, `src/views/pc/documentSet/documentSetEdit.vue#L75-L81`）
- **边界/异常**：页面混入了 `requestDataMixins.js`，但自身脚本仅直接调用 `getFormConfigMixin()` → `getAreaPhoneMixin`、`getRegionListMixin`、`getMemberLabelListMixin` 虽挂在页面实例上但不会在页面 `created()` 中自动触发，实际多由子组件 `form-list` 按需加载。（`src/views/pc/documentSet/documentSetEdit.vue#L33`, `src/views/pc/documentSet/documentSetEdit.vue#L66-L67`, `src/common/mixins/requestDataMixins.js#L27-L86`）
- **边界/异常**：点击「保 存」时表单校验失败（`activityAnswer === -1`）或接口抛出异常 → 校验失败时关闭 `loading` 并提前返回，不调用 `saveFormAnswerList`；请求抛错时若异常含 `errmsg` 则弹出警告并复位 `loading`。（`src/views/pc/documentSet/documentSetEdit.vue#L88-L107`）

## 八、待核实项与不确定性

- 无显式不确定项。
