# `/activitySet/activityTemplateIconList` — 活动管理 > 活动模板工具栏

- **`pageId`**：`activitySet__activityTemplateIconList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activitySettingTemplate/activityTemplateIconList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2079-L2088`

## 一、页面概览

该页面为「活动管理 / 活动模板工具栏」（`/activitySet/activityTemplateIconList`）配置页，静态声明 `meta.hidden: true` 不在左侧导航展示，URL 直达仅要求登录态且不按 `res.path` 拦截。首屏 `created` 钩子首先校验总会视角（`!branchIdMixin`）及 query 参数 `id` 非空，通过后调用 `GET /admin/activitySettingTemplate/{*}` 拉取模板名称并展示加载态；详情加载成功后挂载共享组件 `home-icon`（`toolbar-location=8`、`subject-id=templateId`）承载工具栏项的增删改查。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 活动模板工具栏」（`/activitySet/activityTemplateIconList`），静态配置 `meta.hidden: true` 不在左侧导航展示，由上游活动设置模板列表携带 `id` 跳转进入。
- **URL 参数**：`id`：活动设置模板 ID，用于请求模板详情校验有效性并作为 `subject-id` 传入共享组件 `home-icon`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityTemplateIconList`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，无论后端 `res.path` 是否包含 `/activitySet/activityTemplateIconList`，左侧导航栏均不展示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未配置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；全局 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达，但页面 `created` 钩子会在客户端检查 `this.branchIdMixin`，若为分支机构视角则警告并退回上一页。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面根节点绑定 `v-loading="loading"`，在模板详情请求完成前展示加载态。
- 共享组件 `home-icon` 仅在 `v-if="!loading && !loadFailed"` 成立时渲染，防止模板不存在、已删或无权访问时渲染工具栏创建孤儿配置行。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用的 1 个后端接口（`GET /admin/activitySettingTemplate/{*}`）位于 `xhy-api` 服务，经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求经全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 依次检查分支机构身份（`this.branchIdMixin`）与路由参数 `this.$route.query.id`（`XhyUtils.isIdEmpty(id)`）；任一不通过则分别弹出「仅总会可配置活动模板」或「模板不存在」警告，并调用 `mixin.js` 提供的 `returnBack()` 关闭页签返回上一页。；结果：拦截分支机构误入或缺少有效模板 ID 的访问，通过校验后记录 `this.templateId = id`。 （证据：`src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L37-L50`, `src/common/mixin.js#L25`, `src/common/mixin.js#L423-L426`）
2. **[created]** 条件：仅在 `!this.branchIdMixin` 且 `!XhyUtils.isIdEmpty(id)` 成立时 → 调用 `activitySettingTemplateDetail(id)` 拉取活动模板详情以验证模板可用性并获取模板名称。（覆盖 `callId`: activitySet__activityTemplateIconList__c001__activitySettingTemplateDetail）；结果：成功时设置 `templateName = detail?.name || ''` 并在 `finally` 中关闭 `loading`；若异常则将 `loadFailed` 置为 `true`、对非业务错误提示「加载模板失败」并调用 `returnBack()` 退出。 （证据：`src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L51-L63`）
3. **[created]** 条件：仅在 `!loading && !loadFailed` 成立时 → 条件渲染共享组件 `home-icon`，传入 `subject-id: String(templateId)`、`page-title: templateName` 与 `toolbar-location: 8`（活动模板工具栏）。；结果：由 `home-icon` 接管该模板下工具栏图标列表的拉取与增删改查交互。 （证据：`src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L4-L9`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activityTemplateIconList__c001__activitySettingTemplateDetail` | 初始化 | `GET /admin/activitySettingTemplate/{*}` | `cf3af1ddce7dabb32253ea9d9b8ef2c7ef34748b0a1179c3b340c47e9633a85d` | if (this.branchIdMixin) { this.$message.warning('仅总会可配置活动模板') this.returnBack() return } ; if (XhyUtils.isIdEmpty(id)) { this.$message.warning('模板不存在') this.returnBack() return } | `src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L53` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__set__homeIcon__homeIcon`（`src/views/set/homeIcon/homeIcon.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__set__homeIcon__homeIcon`：模板详情校验通过后挂载 `home-icon`（`toolbar-location=8`），将工具栏配置交互委托给该共享组件。（`src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L4-L9`）
- **[route_navigation]** `router.go(-1)`：分支机构访问、模板 ID 缺失或模板详情加载异常时调用 `returnBack()` 关闭页签并回退上一页。（`src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L41`, `src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L47`, `src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L60`, `src/common/mixin.js#L423-L426`）

- **边界/异常**：分支机构管理员直接通过 URL 访问本页（`this.branchIdMixin` 为真） → 提示「仅总会可配置活动模板」并立即调用 `returnBack()` 关闭页签返回，不请求模板详情也不渲染 `home-icon`。（`src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L39-L43`）
- **边界/异常**：路由 query 缺少 `id` 或为空 ID（`XhyUtils.isIdEmpty(id)`） → 提示「模板不存在」并立即调用 `returnBack()` 退出。（`src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L44-L49`）
- **边界/异常**：`activitySettingTemplateDetail` 请求异常（模板不存在、已删除、无权限或网络故障） → 仅当捕获错误无数字 `errno` 时弹出「加载模板失败」，随后置 `loadFailed = true` 阻止 `home-icon` 渲染并调用 `returnBack()` 退出，避免在无效 `subjectId` 下产生孤儿工具栏数据。（`src/views/activity/activitySettingTemplate/activityTemplateIconList.vue#L55-L61`）

## 八、待核实项与不确定性

- 无显式不确定项。
