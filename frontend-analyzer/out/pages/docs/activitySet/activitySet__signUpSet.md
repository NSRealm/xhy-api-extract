# `/activitySet/signUpSet` — 活动管理 > 报名表单

- **`pageId`**：`activitySet__signUpSet` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/sign/signUpSet.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1970-L1978`

## 一、页面概览

本页是「活动管理 > 报名表单」配置页（`/activitySet/signUpSet`），既可作为隐藏路由独立访问，也可通过 props 嵌入活动/培训编辑页使用。页面首屏根据活动/事项 ID 拉取报名配置（`getSignUpInfo`）拿到 `formId` 与 `suId`，并将通用表单设计委托给共享组件 `comp__components__xhyForm__xhyForm`（`xhy-form`）；当事项类型为活动（`subjectType === 1`）时，额外加载并维护字段在电子通行证上的「通行证显示」开关及「高亮（星标）」配置。

## 二、四层权限与入口约束

- **访问入口**：静态配置为隐藏子路由（`/activitySet/signUpSet`），不在左侧菜单直接展示，由活动/培训/考试/展会相关入口带 query 参数跳转进入，或作为子组件传入 props 嵌入 `chamberActivityEdit`、`trainingUpdate` 等页面。
- **URL 参数**：id：活动/事项 ID（仅当未通过 prop `activityId` 传入时读取，用作 `getSignUpInfo` 的 `subjectId`）。；type：报名事项类型（1=活动，2=培训，3=考试，4=展会；未传默认 1，经 `type * 1` 转为数值 `subjectType`）。；title：事项标题（透传给 `xhy-form` 的 `show-title` 展示）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/signUpSet`） · 静态隐藏：`True`
- 挂在 `asyncRouterMap` 下，虽在静态路由表中声明 `meta.hidden = true`，但未配置 `meta.adminPerm` 且不在 `permission.js` 硬编码隐藏名单内；运行时由 `permission.js` 第 42–44 行按后端 `res.path` 是否包含 `/activitySet/signUpSet` 重算 `child.meta.hidden`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 非白名单路由，`beforeEach` 校验用户登录态（未登录跳转 `/login`）。
- 无 `meta.adminPerm` 管理员级别限制，且 `beforeEach` 不按后端 `res.path` 阻断 URL 直达，无 `proRouter` 物理裁剪。

### 2.3 页内控件门控（`uiElementGuards`）
- 共享组件 `xhy-form` 仅在 `v-if="formId"` 时渲染；`showReturnBtn` 在 `source !== 'chamberActivityEdit' && source !== 'trainingUpdate'` 时显示返回按钮；`mobile` 与 `companyName` 固定禁止修改可编辑性；当 `subjectType === 1 && activityType !== 1` 时禁用 `username` 的必填开关。
- 插槽列「通行证显示」仅在 `v-if="subjectType === 1"`（活动场景）时显示。
- 「通行证显示」开关仅对非媒体上传类字段渲染：`!['imgUpload', 'multiUpload', 'fileUpload', 'video'].includes(row.paramType)`。
- 「高亮」星标按钮仅在字段已开启通行证显示（`v-if="passShowVal(row)"`）时显示，点亮状态由 `findStarById(row.id)` 决定。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：关联 5 个 `xhy-api` 后端接口，均需经过 `AuthenticationFilter + TokenAuthenticationManager` 登录态鉴权；所有请求由全局 Axios 拦截器自动注入认证头、公共参数 `shId`/`branchId` 及 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `!this.activityId`（非父组件 props 传入模式）成立时 → 从 `this.$route.query` 解析 `type`、`title`、`id`，赋值给 `subjectType`（默认 1）、`activityName` 与 `activityId`。；结果：确立当前配置对应的事项 ID、类型与标题上下文。 （证据：`src/views/activity/activityList/sign/signUpSet.vue#L73-L81`）
2. **[created]** 条件：仅在 `!XhyUtils.isIdEmpty(this.activityId)` 成立时 → 调用 `getSignInfo()` 发起 `getSignUpInfo({ shId, subjectId: activityId, type: subjectType })`（`GET /admin/signUp/signInfo`）。（覆盖 `callId`: activitySet__signUpSet__c001__getSignUpInfo）；结果：成功时回填 `formId`、`suId` 与 `activityType`，触发 `xhy-form` 渲染并加载对应表单字段；若 `errno !== 0` 则弹出警告提示。 （证据：`src/views/activity/activityList/sign/signUpSet.vue#L3-L6`, `src/views/activity/activityList/sign/signUpSet.vue#L82`, `src/views/activity/activityList/sign/signUpSet.vue#L87-L99`）
3. **[created]** 条件：仅在 `this.subjectType === 1 && this.suId` 成立时 → 调用 `getShowPassList()`，依次请求 `passCardShowIds({ suId })`（`GET /admin/signUp/passCardShowIds`）与 `passCardShowIdsStar({ suId })`（`GET /admin/signUp/passCardShowIdsStar`）。（覆盖 `callId`: activitySet__signUpSet__c002__passCardShowIds, activitySet__signUpSet__c003__passCardShowIdsStar）；结果：分别将返回 ID 列表写入 `showPassList` 与 `starPassSet`，用于控制每行字段的通行证显示开关与高亮星星点亮态。 （证据：`src/views/activity/activityList/sign/signUpSet.vue#L83`, `src/views/activity/activityList/sign/signUpSet.vue#L101-L109`）

## 四、用户核心交互流

### 切换报名字段在电子通行证上的显示状态（`flow_toggle_pass_card_show`）
- **触发入口**：`通行证显示列开关（el-switch 外层 span）` / `click.stop -> passShow(row, $index)`（`src/views/activity/activityList/sign/signUpSet.vue#L10-L15`）
- **前置条件**：事项类型为活动（`subjectType === 1`）。；当前字段类型非图片/多图/文件/视频上传（`!['imgUpload', 'multiUpload', 'fileUpload', 'video'].includes(row.paramType)`）。；需通过二次确认弹窗 `$confirm("确定要将【<fieldName>】在通行证上显示/隐藏吗？")`。
  1. 条件：用户点击二次确认弹窗「确定」 → 调用 `toPassCardShow({ suId, questionId: row.id, show: !passShowVal(row) })`（`POST /admin/signUp/toPassCardShow`）提交字段通行证显隐状态变更。（`callId`: activitySet__signUpSet__c004__toPassCardShow） → 结果：根据 `res.errno === 0` 分别以 success/warning 展示 `res.errmsg`。 （`src/views/activity/activityList/sign/signUpSet.vue#L122-L125`）
  2. 条件：仅在 `res.errno === 0` 且 `this.suId` 存在时 → 调用 `getShowPassList()` 重新拉取 `passCardShowIds` 与 `passCardShowIdsStar`。（`callId`: activitySet__signUpSet__c002__passCardShowIds, activitySet__signUpSet__c003__passCardShowIdsStar） → 结果：同步刷新 `showPassList` 与 `starPassSet`，更新开关与高亮图标状态。 （`src/views/activity/activityList/sign/signUpSet.vue#L126`, `src/views/activity/activityList/sign/signUpSet.vue#L101-L109`）

### 切换通行证显示字段的高亮（星标）状态（`flow_toggle_pass_card_star`）
- **触发入口**：`通行证显示列高亮星标图标（el-icon-star-on/off）` / `click.stop -> toggleStar(row)`（`src/views/activity/activityList/sign/signUpSet.vue#L16-L20`）
- **前置条件**：事项类型为活动（`subjectType === 1`）且非媒体上传字段。；当前字段已开启通行证显示（`passShowVal(row)` 为 `true`）。
  1. 条件：无条件 → 调用 `updatePassCardStar({ suId, questionId: row.id })`（`POST /admin/signUp/updatePassCardStar`）切换该字段在通行证上的高亮状态。（`callId`: activitySet__signUpSet__c005__updatePassCardStar） → 结果：请求完成进入刷新步骤；若抛出异常则捕获并弹出 error 提示「更新星星状态失败，请稍后再试。」。 （`src/views/activity/activityList/sign/signUpSet.vue#L130-L144`）
  2. 条件：`updatePassCardStar` 未抛异常且 `this.suId` 存在时 → 调用 `getShowPassList()` 重新拉取 `passCardShowIds` 与 `passCardShowIdsStar`，并弹出「星星状态已更新」成功提示。（`callId`: activitySet__signUpSet__c002__passCardShowIds, activitySet__signUpSet__c003__passCardShowIdsStar） → 结果：刷新星标状态列表并更新界面图标样式。 （`src/views/activity/activityList/sign/signUpSet.vue#L138-L139`, `src/views/activity/activityList/sign/signUpSet.vue#L101-L109`）

### 维护报名表单通用字段与显示/必填/可修改属性（`flow_xhy_form_config`）
- **触发入口**：`xhy-form 表单字段配置面板` / `comp__components__xhyForm__xhyForm（组件内部交互）`（`src/views/activity/activityList/sign/signUpSet.vue#L3-L9`）
- **前置条件**：`getSignUpInfo` 已成功返回非空 `formId`。
  1. 条件：用户增删字段、拖拽排序或切换「是否可修改/必填/显示」列 → 由共享组件 `comp__components__xhyForm__xhyForm`（`xhy-form`）内部处理字段加载、保存与校验，允许新增 `['user', 'expand']` 类型字段。 → 结果：实时更新报名表单结构配置。 （`src/views/activity/activityList/sign/signUpSet.vue#L3-L9`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__signUpSet__c001__getSignUpInfo` | getSignInfo | `GET /admin/signUp/signInfo` | `c59c27c473fc752041f41ca333ad80fabbec137bed7f105ecbda9ba3afe53bd8` | if (XhyUtils.isIdEmpty(this.activityId)) return; | `src/views/activity/activityList/sign/signUpSet.vue#L89-L93` |
| `activitySet__signUpSet__c002__passCardShowIds` | getShowPassList | `GET /admin/signUp/passCardShowIds` | `08983207face35580e8fcd5f5974b915e27d4fba84a4187f376b98248765705d` | if (!this.suId) return; | `src/views/activity/activityList/sign/signUpSet.vue#L103` |
| `activitySet__signUpSet__c003__passCardShowIdsStar` | getShowPassList | `GET /admin/signUp/passCardShowIdsStar` | `f1f0f7552814f329521a967b5ec483de0c652928179b935a81acc20be979cb37` | if (!this.suId) return; | `src/views/activity/activityList/sign/signUpSet.vue#L104` |
| `activitySet__signUpSet__c004__toPassCardShow` | span | `POST /admin/signUp/toPassCardShow` | `82f00388dac8f0d441f426a89fed1bdaad8943f15494658f9e7c2fbcee18b8e9` | - | `src/views/activity/activityList/sign/signUpSet.vue#L124` |
| `activitySet__signUpSet__c005__updatePassCardStar` | span | `POST /admin/signUp/updatePassCardStar` | `b596e31893738ddd7f4fc5b539c9b759ac7268e551f34356b1ba3002a26665e6` | - | `src/views/activity/activityList/sign/signUpSet.vue#L133-L136` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__signUpSet__c001__getSignUpInfo` | `data.formId` | `formId` | 是 | - | `src/views/activity/activityList/sign/signUpSet.vue#L96` |
| `activitySet__signUpSet__c001__getSignUpInfo` | `data.id` | `id` | 是 | - | `src/views/activity/activityList/sign/signUpSet.vue#L97` |
| `activitySet__signUpSet__c001__getSignUpInfo` | `data.activityType` | `activityType` | 是 | - | `src/views/activity/activityList/sign/signUpSet.vue#L98` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：当 `formId` 就绪后挂载 `xhy-form` 共享表单配置组件，通过具名插槽 `passCart` 注入活动通行证显示与星标操作列。（`src/views/activity/activityList/sign/signUpSet.vue#L3-L24`）
- **[api_mutation]** `POST /admin/signUp/toPassCardShow`：修改单个报名字段在活动电子通行证上的显示开关并刷新通行证字段列表。（`src/views/activity/activityList/sign/signUpSet.vue#L124-L126`）
- **[api_mutation]** `POST /admin/signUp/updatePassCardStar`：切换单个报名字段在活动电子通行证上的高亮星标状态并刷新列表。（`src/views/activity/activityList/sign/signUpSet.vue#L133-L139`）

- **边界/异常**：`activityId` 为空（未传 props 且 query 中 `id` 为空） → `getSignInfo` 命中 `XhyUtils.isIdEmpty(this.activityId)` 直接返回，不发接口请求，也不渲染 `xhy-form`。（`src/views/activity/activityList/sign/signUpSet.vue#L88`）
- **边界/异常**：`getSignUpInfo` 返回错误或 `suId` 为空 → 弹出 `this.$message.warning(res.errmsg)`，`formId` 保持为空而不渲染表单，且不触发 `getShowPassList`。（`src/views/activity/activityList/sign/signUpSet.vue#L83`, `src/views/activity/activityList/sign/signUpSet.vue#L94-L98`）
- **边界/异常**：`toggleStar` 业务返回 `errno !== 0` 但未触发网络异常 → 代码未检查 `updatePassCardStar` 返回体的 `errno`，仍会刷新列表并弹出「星星状态已更新」提示；仅当请求 reject 抛错时才提示失败。（`src/views/activity/activityList/sign/signUpSet.vue#L131-L144`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：报名表单的字段增删改查、排序与预览均由共享组件 `comp__components__xhyForm__xhyForm`（`xhy-form`，含 27 处 API 调用）内部完成，本页仅处理报名主体信息拉取与通行证显隐/高亮列。（`src/views/activity/activityList/sign/signUpSet.vue#L3-L24`）
