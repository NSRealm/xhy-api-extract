# `/activitySet/voteDetail` — 活动管理 > 编辑投票

- **`pageId`**：`activitySet__voteDetail` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/vote/voteDetail.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2115-L2123`

## 一、页面概览

该页面为「活动管理 / 编辑投票」（`/activitySet/voteDetail`）投票新增与编辑表单页，路由静态配置 `meta.hidden: true` 不在左侧导航展示，URL 直达仅校验登录态且不按 `res.path` 拦截。携带 `query.id` 进入时首屏调用 `GET /admin/questionnaire/questionnaireDetail` 回显投票配置与富文本介绍；页面集成 COS 标题配图上传、共享积分规则选择组件 `set-point-rule` 及富文本组件 `Editor`，支持折叠左侧配置栏、校验并动态调用新建/更新接口保存投票，同时源码中保留了无模板入口的遗留方法 `reduction`（调用 `GET /admin/member/service/type/detail`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 编辑投票」（`/activitySet/voteDetail`），因静态声明 `meta.hidden: true` 不在左侧菜单展示，由上游投票列表页新建或携带 `id` 编辑时跳转进入。
- **URL 参数**：`id`（选填）：投票活动（问卷类型 `type=2`）ID；存在时进入编辑模式并拉取详情回显，缺失时按默认配置新建投票。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/voteDetail`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，无论后端 `res.path` 是否包含 `/activitySet/voteDetail`，左侧导航栏均保持隐藏。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未配置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；全局 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 标题配图缩略预览仅在 `v-if="detailData.thumbImg"` 成立时显示。
- 「允许重复投票」提示文案根据投票次数控制类型动态切换：`v-if="detailData.partakeType===0"`（每天次数）提示当天不可重复、次日可投，`v-else`（累计次数）提示允许将所有票重复投给同一选项。
- 左侧表单面板折叠按钮根据 `v-if="!isHidden"` 切换左箭头（收起）或右箭头（展开），并动态绑定 `hidden-a` 样式类。
- 开始时间与结束时间选择器通过 `startTimeOptions` / `endTimeOptions` 互相约束可选日期范围。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `setUeditorConfig()` 按 `window.innerHeight - 280` 计算富文本编辑器初始高度，读取 `this.$route.query.id` 并挂载共享组件 `set-point-rule` 与 `Editor`。；结果：完成编辑器视口高度配置并渲染投票基础表单、积分规则选择器（`set-point-rule`）及富文本编辑区（`Editor`）。 （证据：`src/views/activity/vote/voteDetail.vue#L99`, `src/views/activity/vote/voteDetail.vue#L114`, `src/views/activity/vote/voteDetail.vue#L174-L179`, `src/views/activity/vote/voteDetail.vue#L214-L216`）
2. **[created]** 条件：仅在 `this.$route.query.id` 存在时 → 调用 `getDetail()`，携带 `id` 与 `shId` 请求 `detailList` 拉取投票详情，再经 `fullTask.getHtmlStr` 还原富文本介绍 HTML。（覆盖 `callId`: activitySet__voteDetail__c001__detailList）；结果：回填 `detailData`（并兜底 `pointRuleId = res.pointRuleId ?? ''`）到表单及 `Editor`、`set-point-rule`；非 0 状态码时弹出 warning。 （证据：`src/views/activity/vote/voteDetail.vue#L178`, `src/views/activity/vote/voteDetail.vue#L204-L212`）

## 四、用户核心交互流

### 上传投票标题配图至 COS（`upload_vote_cover_image`）
- **触发入口**：`上传图片` / `:before-upload="beforeUploadMixin" + :http-request="httpRequestCos"`（`src/views/activity/vote/voteDetail.vue#L27-L31`）
- **前置条件**：上传前须通过 `beforeUploadMixin` 校验：图片格式限定 JPG/JPEG/PNG/BMP/GIF 且单张不超过 20M。
  1. 条件：文件通过 `beforeUploadMixin` 校验后 → 执行 `httpRequestCos` 调用 `cosUploadFile(file, 'vote', 'thumbImg')` 直传腾讯云 COS。 → 结果：将返回图片 URL 写入 `detailData.thumbImg` 并展示可放大预览缩略图。 （`src/views/activity/vote/voteDetail.vue#L16-L31`, `src/views/activity/vote/voteDetail.vue#L218-L222`, `src/common/mixin.js#L433-L444`）

### 折叠配置栏、校验并保存投票配置（`toggle_sidebar_and_save_vote`）
- **触发入口**：`折叠箭头 / 保 存 / 返 回` / `@click="isHidden = !isHidden" / @click="submit(1)" / @click="returnBack"`（`src/views/activity/vote/voteDetail.vue#L107-L110`, `src/views/activity/vote/voteDetail.vue#L118-L119`）
- **前置条件**：保存时须填写 `title`、已上传 `thumbImg`、已选 `endTime`（若填写了 `startTime` 则 `endTime` 必须严格大于 `startTime`）、`partakeNum` 非空且为正整数，且富文本 `introduction` 非空。
  1. 条件：点击左侧面板折叠箭头时 → 切换 `isHidden` 布尔状态以收起或展开左侧表单栏，扩大右侧 `Editor` 富文本编辑视野。 → 结果：切换左侧配置面板可见宽度，保留表单与 `set-point-rule` / `Editor` 当前值。 （`src/views/activity/vote/voteDetail.vue#L5-L6`, `src/views/activity/vote/voteDetail.vue#L99`, `src/views/activity/vote/voteDetail.vue#L107-L115`）
  2. 条件：点击「保 存」且全部字段与时间范围校验通过后 → 补全 `shId` 与默认 `publishTime`（当 `type === 2 && !publishTime`），调用 `fullTask.setCosUrl` 转存富文本内容，随后按 `this.id` 是否存在动态调用 `updateQuestionList` 或 `addQuestionList` 提交保存。（`callId`: activitySet__voteDetail__c002__addQuestionList, activitySet__voteDetail__c003__updateQuestionList） → 结果：弹出成功或警告提示；返回 `errno === 0` 时调用 `returnBack()` 关闭页签并执行 `$router.go(-1)` 返回上一页。 （`src/views/activity/vote/voteDetail.vue#L224-L260`）
  3. 条件：点击「返 回」按钮时 → 直接执行 `returnBack()` 关闭当前页签并调用 `this.$router.go(-1)`。 → 结果：返回上级页面。 （`src/views/activity/vote/voteDetail.vue#L119`, `src/views/activity/vote/voteDetail.vue#L282-L285`）

### 遗留方法 reduction 拉取服务类型默认图标（无模板入口）（`legacy_reduction_service_logo`）
- **触发入口**：`无模板入口（脚本遗留方法 reduction）` / `reduction()`（`src/views/activity/vote/voteDetail.vue#L267-L275`）
- **前置条件**：该方法未绑定至任何模板事件或生命周期，且依赖未在 `data()` 中声明的 `this.form.serviceType`。
  1. 条件：仅在外部显式调用 `reduction()` 时 → 携带 `id: this.form.serviceType * 1` 调用 `serveTypeDetail` 拉取会员服务类型详情，并尝试将 `res.data.logo` 写回 `this.form.serviceLogo`。（`callId`: activitySet__voteDetail__c004__serveTypeDetail） → 结果：若 `this.form` 存在则回填 `serviceLogo`，当前模板中不可达。 （`src/views/activity/vote/voteDetail.vue#L267-L275`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__voteDetail__c001__detailList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireDetail` | `c883c0c0575ef23f1ca3bc79e087dcc52dcdbfb34be8ebe36b87a430c7e3199f` | - | `src/views/activity/vote/voteDetail.vue#L205` |
| `activitySet__voteDetail__c002__addQuestionList` | 保 存 | `POST /admin/questionnaire/addQuestionnaire` | `4965a461bec9c9baeaa1e4892833dc9a98de565240f67f6289ed2880c5893cf1` | else of if (this.id) | `src/views/activity/vote/voteDetail.vue#L254` |
| `activitySet__voteDetail__c003__updateQuestionList` | 保 存 | `POST /admin/questionnaire/updateQuestionnaire` | `38db0c5905cf85bd268f99a1be7c66eb6dbbf44ecc323febe9ef04d24ea91c7d` | if (this.id) | `src/views/activity/vote/voteDetail.vue#L254` |
| `activitySet__voteDetail__c004__serveTypeDetail` | reduction | `GET /admin/member/service/type/detail` | `7822caa94bd322b043b2c7d33a8f4ca0012d36c026a58e68df8d2bed9ba04fd5` | - | `src/views/activity/vote/voteDetail.vue#L268-L270` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__voteDetail__c001__detailList` | `data.introduction` | `introduction` | 是 | - | `src/views/activity/vote/voteDetail.vue#L209` |
| `activitySet__voteDetail__c001__detailList` | `data.pointRuleId` | `pointRuleId` | 是 | - | `src/views/activity/vote/voteDetail.vue#L211` |
| `activitySet__voteDetail__c004__serveTypeDetail` | `data.logo` | `logo` | 是 | - | `src/views/activity/vote/voteDetail.vue#L273` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__setPointRule`（`src/components/util/setPointRule.vue`，确定性：`confirmed`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/vote/voteDetail.vue#L284`）

## 七、副作用与异常边界

- **[file_upload_cos]** `cosUploadFile / fullTask.setCosUrl`：上传标题配图至 COS（`vote/thumbImg`），以及保存时将投票介绍富文本转存 COS。（`src/views/activity/vote/voteDetail.vue#L218-L222`, `src/views/activity/vote/voteDetail.vue#L252`）
- **[api_mutation]** `src/api/question.js#addQuestionList / updateQuestionList`：点击「保 存」后按是否存在 `id` 动态调用创建或更新投票问卷接口。（`src/views/activity/vote/voteDetail.vue#L241-L259`）
- **[route_navigation]** `router.go(-1)`：保存成功或点击「返 回」时关闭当前标签页并回退上一页。（`src/views/activity/vote/voteDetail.vue#L256-L258`, `src/views/activity/vote/voteDetail.vue#L282-L285`）

- **边界/异常**：提交保存时缺少标题/配图/结束时间/介绍、结束时间小于等于开始时间或可投次数非正整数 → 依次拦截并弹出对应 warning 提示，不触发保存请求；另外 `submit(1)` 传入的 `publishStatus` 参数在方法体内被注释未生效。（`src/views/activity/vote/voteDetail.vue#L118`, `src/views/activity/vote/voteDetail.vue#L224-L246`）
- **边界/异常**：保存调用采用动态变量 `let api = this.id ? updateQuestionList : addQuestionList; api(params)` → 静态接口提取未将其展开为页面契约 `apiCalls` 条目，实际运行时按新建或编辑态分别调用对应接口。（`src/views/activity/vote/voteDetail.vue#L241-L254`）
- **边界/异常**：源码保留了无模板绑定的遗留方法 `reduction`（调用 `serveTypeDetail`）、`changeType`、`uploadSuccess` 与 `choose` → 这些方法来自会员服务页复制遗留，`data()` 中并未定义 `this.form`，页面正常交互不会触发；若外部强行调用会因读取 `this.form` 属性抛出运行时异常。（`src/views/activity/vote/voteDetail.vue#L147-L172`, `src/views/activity/vote/voteDetail.vue#L262-L289`）

## 八、待核实项与不确定性

- 无显式不确定项。
