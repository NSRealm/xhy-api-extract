# `/activitySet/activitySettingTemplateList` — 活动管理 > 活动模板配置

- **`pageId`**：`activitySet__activitySettingTemplateList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2061-L2069`

## 一、页面概览

该页面为「活动管理 / 活动模板配置」列表页（`/activitySet/activitySettingTemplateList`），静态配置了 `meta.hidden: true` 隐藏于左侧菜单，路由守卫不按 `res.path` 拦截 URL 直达，但页面在 `created` 中校验 `isHqAdmin`（`!branchIdMixin`），分支机构账号将被提示并退回。首屏拉取活动模板列表（`GET /admin/activitySettingTemplate/list`），支持按所属（总会可见）与活动类别（按 Vuex `rolePath` 权限裁剪选项）筛选；提供新建模板（支持按活动类别远程搜索 `GET /admin/activity/list` 复制来源活动设置，创建后自动跳转至 `/activitySet/activitySettingTemplateEdit`）、修改模板名称/所属、删除模板及进入详细模板配置页等操作。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 活动模板配置」（`/activitySet/activitySettingTemplateList`），静态隐藏于左侧导航栏，通常从活动列表等上游入口跳转进入或由已登录总会管理员通过 URL 直达。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activitySettingTemplateList`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，不展示在左侧导航栏；其路径 `/activitySet/activitySettingTemplateList` 仍受 `getAddRoute` 后端 `res.path` 菜单树匹配规则管辖。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。
- 页面内部在 `created()` 中执行总会视角门禁：当 `!this.isHqAdmin`（即 `this.branchIdMixin` 为真）时，弹出 warning「仅总会可配置活动模板」并调用 `this.returnBack()` 退回。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「所属」筛选下拉框及弹窗内「所属」表单项均受 `v-if="isHqAdmin"`（`!this.branchIdMixin`）控制，仅总会管理员可见。
- 活动类别筛选及新建表单中的 `activityCategoryOptions` 由 `filterCreateActivityOptions(this.rolePath)` 根据当前账号 Vuex `rolePath` 菜单权限动态过滤生成。
- 弹窗内「活动类别」与「来源活动」表单项仅在 `dialogMode === 'add'`（新建模式）下渲染，修改模式不可更改活动类别。
- 新建弹窗内「来源活动」远程搜索下拉框受 `:disabled="!form.activityType"` 控制，未选定活动类别前禁用。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 5 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `!this.isHqAdmin`（即 `this.branchIdMixin` 为真）时 → 弹出 warning 提示「仅总会可配置活动模板」并调用 `this.returnBack()` 退出页面，终止模板列表请求。；结果：关闭当前标签页并返回上一页。 （证据：`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L184-L190`）
2. **[created]** 条件：仅在 `this.isHqAdmin` 为真时 → 执行 `requestList()`，开启 `tableLoading`，调用 `activitySettingTemplateList` 拉取当前协会活动配置模板列表（初始 `activityType` 与 `belongType` 均为 `undefined`）。（覆盖 `callId`: activitySet__activitySettingTemplateList__c001__activitySettingTemplateList）；结果：填充 `tableData` 展示模板名称、所属、活动类别及格式化后的更新时间，最后关闭 `tableLoading`。 （证据：`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L191`, `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L213-L227`）

## 四、用户核心交互流

### 按所属与活动类别筛选模板列表（`filter_template_list`）
- **触发入口**：`所属 / 活动类别` / `@change="requestList"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L5-L33`）
- **前置条件**：「所属」筛选仅在 `isHqAdmin` 为真时可见。
  1. 条件：切换或清空所属/活动类别筛选条件时 → 调用 `requestList()`，携带 `activityType` 与 `belongType`（空字符串转为 `undefined`）请求 `activitySettingTemplateList`。（`callId`: activitySet__activitySettingTemplateList__c001__activitySettingTemplateList） → 结果：按筛选结果刷新 `tableData`。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L213-L227`）

### 新建活动配置模板（可选从已有活动复制设置）（`create_activity_template`）
- **触发入口**：`新建模板 / 活动类别 / 来源活动 / 确 定` / `@click="openAddDialog" / @change="handleActivityTypeChange" / :remote-method="searchSourceActivity" / @click="submitDialog"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L36`, `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L61-L120`）
- **前置条件**：弹窗表单通过必填校验：`name`（模板名称）、`belongType`（所属）、`activityType`（活动类别）。；搜索来源活动前必须先选择 `form.activityType`。
  1. 条件：点击「新建模板」 → `openAddDialog()` 将 `dialogMode` 置为 `'add'`，重置 `form`（默认 `belongType: BELONG_TYPE_HQ`）与 `sourceActivityList`，打开弹窗并清除旧校验状态。 → 结果：展示新建活动模板配置弹窗。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L228-L235`）
  2. 条件：在已选 `form.activityType`（`!XhyUtils.isIdEmpty(activityType)`）的前提下，于「来源活动」下拉输入关键词搜索时 → 切换活动类别会通过 `handleActivityTypeChange()` 清空已选来源活动；输入关键字触发 `searchSourceActivity(query)`，携带 `page: 1`、`limit: 20`、`title: query || ''`、`type: activityType` 调用 `activityList`。（`callId`: activitySet__activitySettingTemplateList__c002__activityList） → 结果：若 `res.errno === 0`，更新 `sourceActivityList` 供选择要复制设置和表单的来源活动；否则弹出 warning 提示。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L249-L268`）
  3. 条件：点击「确 定」且 `templateForm.validate` 通过（`dialogMode === 'add'`）时 → `submitAdd()` 开启 `submitLoading`，携带 `name`、`belongType`、`activityType` 及可选 `sourceActivityId` 调用 `activitySettingTemplateAdd` 创建模板。（`callId`: activitySet__activitySettingTemplateList__c003__activitySettingTemplateAdd） → 结果：关闭弹窗并提示「创建成功」。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L269-L299`）
  4. 条件：创建返回非空 `data.id` 时跳转配置页，否则刷新列表 → 若 `!XhyUtils.isIdEmpty(data?.id)`，调用 `goEditSettings({ id })` 跳转至 `/activitySet/activitySettingTemplateEdit`；否则调用 `requestList()` 刷新模板列表。（`callId`: activitySet__activitySettingTemplateList__c001__activitySettingTemplateList） → 结果：自动进入新模板的详细配置页或在当前页刷新列表。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L287-L292`, `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L318-L323`）

### 点击编辑进入模板详细配置页（`edit_template_settings_nav`）
- **触发入口**：`编辑` / `@click="goEditSettings(scope.row)"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L54`）
- **前置条件**：目标模板行存在有效 `row.id`。
  1. 条件：无条件 → 调用 `this.$router.push` 跳转至 `/activitySet/activitySettingTemplateEdit` 并携带 `query: { id: row.id }`。 → 结果：路由切换至编辑活动模板配置页。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L318-L323`）

### 修改模板基础信息（名称与所属）（`update_template_meta`）
- **触发入口**：`修改 / 确 定` / `@click="openUpdateDialog(scope.row)" / @click="submitDialog"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L55`, `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L118`）
- **前置条件**：表单通过必填校验（`name`、`belongType`）。
  1. 条件：点击「修改」并确认提交（`dialogMode === 'update'`）时 → `openUpdateDialog(row)` 回填行数据并打开修改弹窗；点击「确 定」校验通过后执行 `submitUpdate()`，向 `activitySettingTemplateUpdate(this.editingId, { name, belongType })` 提交更新。（`callId`: activitySet__activitySettingTemplateList__c004__activitySettingTemplateUpdate） → 结果：关闭弹窗并提示「修改成功」。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L236-L248`, `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L300-L317`）
  2. 条件：修改接口调用成功后 → 调用 `requestList()` 重新拉取模板列表。（`callId`: activitySet__activitySettingTemplateList__c001__activitySettingTemplateList） → 结果：列表同步展示修改后的模板名称与所属。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L310`）

### 删除活动配置模板（`delete_activity_template`）
- **触发入口**：`删除` / `@click="removeTemplate(scope.row)"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L56`）
- **前置条件**：需在 `$confirm` 二次确认弹窗中点击确认。
  1. 条件：用户确认删除提示「确定删除模板『row.name』？已创建的活动不受影响。」后 → 调用 `activitySettingTemplateDelete(row.id)` 删除指定模板。（`callId`: activitySet__activitySettingTemplateList__c005__activitySettingTemplateDelete） → 结果：提示「已删除」。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L324-L334`）
  2. 条件：删除成功后 → 调用 `requestList()` 刷新模板列表。（`callId`: activitySet__activitySettingTemplateList__c001__activitySettingTemplateList） → 结果：已删除模板从表格移除。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L329`）

### 返回上一页（`return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L37`）
  1. 条件：无条件 → 调用 mixin 的 `returnBack()` 关闭当前 TagView 并执行 `this.$router.go(-1)`。 → 结果：返回进入本页前的上游页面。 （`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L37`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activitySettingTemplateList__c001__activitySettingTemplateList` | 所属 | `GET /admin/activitySettingTemplate/list` | `2f8ef2729d0e0a4d43b7cf98669916f7c72e571489fba71c7668c2cb294a9800` | - | `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L216-L219` |
| `activitySet__activitySettingTemplateList__c002__activityList` | searchSourceActivity | `GET /admin/activity/list` | `3a50866f0ab4e6086e04e825f2c7213cbf7865b9b33c20e740742dafb5d38005` | if (XhyUtils.isIdEmpty(activityType)) return | `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L257-L262` |
| `activitySet__activitySettingTemplateList__c003__activitySettingTemplateAdd` | submitAdd | `POST /admin/activitySettingTemplate/add` | `e4ae4059779e335208eb46951886a2ea7ef0044df8da12eb8afa952baeadad7a` | - | `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L279-L284` |
| `activitySet__activitySettingTemplateList__c004__activitySettingTemplateUpdate` | submitUpdate | `POST /admin/activitySettingTemplate/{*}/update` | `ffb177ccc521cd266cc1f47fe1c73652ac0ce2f7cbf7a3c8adadcc34aff6252f` | - | `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L307` |
| `activitySet__activitySettingTemplateList__c005__activitySettingTemplateDelete` | 删除 | `POST /admin/activitySettingTemplate/{*}/delete` | `a15b0ee8cba89c0ce8b7376acf5cf840c981d83649bff13afb38783221afbe40` | - | `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L327` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__activitySettingTemplateList__c002__activityList` | `data.list` | `list` | 是 | - | `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L264` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `activitySet__activitySettingTemplateEdit`（参数：id，`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L319-L322`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/activitySettingTemplate/add`：新建活动配置模板（可复制来源活动配置与表单）。（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L279-L284`）
- **[api_mutation]** `POST /admin/activitySettingTemplate/{*}/update`：修改模板名称与所属范围。（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L307`）
- **[api_mutation]** `POST /admin/activitySettingTemplate/{*}/delete`：确认后删除指定活动配置模板。（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L327`）
- **[route_navigation]** `activitySet__activitySettingTemplateEdit`：点击「编辑」或新建模板返回有效 ID 后，跳转至 `/activitySet/activitySettingTemplateEdit` 并传递 `query.id`。（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L288-L290`, `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L318-L323`）

- **边界/异常**：分支机构管理员访问本页（`!isHqAdmin`，即 `branchIdMixin` 为真） → `created()` 立即弹出 warning「仅总会可配置活动模板」并调用 `returnBack()` 退出。（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L186-L190`）
- **边界/异常**：删除确认弹窗中点击取消或关闭（`e === 'cancel' || e === 'close'`） → 静默返回，不调用删除接口也不弹出错误提示。（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L326-L333`）
- **边界/异常**：加载列表、创建或修改模板抛出非业务错误（`typeof e?.errno !== 'number'`） → 分别弹出错误提示「加载模板失败」「创建失败」「修改失败」，并在 `finally` 中复位对应 loading 状态。（`src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L221-L226`, `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L293-L298`, `src/views/activity/activitySettingTemplate/activitySettingTemplateList.vue#L311-L316`）

## 八、待核实项与不确定性

- 无显式不确定项。
