# `/activitySet/expertSubmit` — 活动管理 > 参会专家

- **`pageId`**：`activitySet__expertSubmit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/sign/expertSubmit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1952-L1960`

## 一、页面概览

该页面为「活动管理 / 参会专家」提交记录管理页（`/activitySet/expertSubmit`），静态配置了 `meta.hidden: true` 隐藏于左侧菜单，路由守卫不按 `res.path` 拦截 URL 直达，仅校验登录态。进入页面时读取路由 query 参数 `id` 或 `suId`（报名事项 ID），依次调用 `GET /admin/signUp/signUpInfoBySuId` 获取活动标题及专家表单 ID（`expertForm`）并拉取专家列表（`GET /admin/signUp/signUpExpertList`）。支持按关键词搜索与分页查看专家提交状态、经 `GET /admin/signUp/exportSignUpExperts` 导出已提交专家表单文件，以及在弹窗中以只读模式通过共享组件 `edit-form-answer` 查看单条专家提交表单详情。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 参会专家」（`/activitySet/expertSubmit`），静态隐藏于左侧导航栏，通常由上游活动/报名管理页携带 `?id=<suId>` 或 `?suId=<suId>` 跳转进入。
- **URL 参数**：`query.id` / `query.suId`：必填（优先取 `id`，缺省取 `suId`），报名事项 ID；两者均缺失时弹出错误提示「缺少报名事项参数」并立即调用 `goBack()` 退回。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/expertSubmit`） · 静态隐藏：`True`
- 静态路由配置了 `meta.hidden: true`，不展示在左侧导航栏；其路径 `/activitySet/expertSubmit` 仍受 `getAddRoute` 后端 `res.path` 菜单树匹配规则管辖。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部告警条仅在 `suId && !expertFormId`（未配置专家提交表单）时渲染，提示无法导出与查看表单排版。
- 顶部导出按钮（文案随 `expertFormId` 动态显示「导出」或「导出（未配置表单）」）与表格操作列「详情」按钮均受 `:disabled="!expertFormId"` 控制，未配置专家表单时禁用。
- 分页组件仅在 `total > 0` 时渲染。
- 表单详情弹窗主体受 `v-if="detailVisible && expertFormId"` 与 `v-if="formPageList.length"` 控制，内部 `edit-form-answer` 组件固定传入 `:disabled="true"` 仅作只读展示。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id || this.$route.query.suId` 非空时（缺失则报错「缺少报名事项参数」并调用 `goBack()`） → 执行 `bootstrap()`，携带 `shId` 与 `suId` 调用 `signUpInfoBySuId` 获取报名事项标题及专家表单配置 ID。（覆盖 `callId`: activitySet__expertSubmit__c001__signUpInfoBySuId）；结果：若 `res.errno === 0`，更新 `signTitle = info.title || '—'` 与 `expertFormId = info.expertForm || null` 并继续拉取专家列表；否则弹出 warning 提示并中止。 （证据：`src/views/activity/activityList/sign/expertSubmit.vue#L120-L128`, `src/views/activity/activityList/sign/expertSubmit.vue#L147-L157`）
2. **[created]** 条件：仅在 `signUpInfoBySuId` 成功返回且 `this.suId` 非空时链式执行 → 执行 `loadList()`，开启 `pageLoading`，携带 `shId`、`suId`、`page=1`、`size=20`、`keyword=undefined` 调用 `signUpExpertList` 拉取首屏参会专家列表。（覆盖 `callId`: activitySet__expertSubmit__c002__signUpExpertList）；结果：更新 `list`、`total`，表格按 `row.signStatus === true || row.signStatus === 1` 展示「已提交/未提交」状态，结束时关闭 `pageLoading`。 （证据：`src/views/activity/activityList/sign/expertSubmit.vue#L133-L135`, `src/views/activity/activityList/sign/expertSubmit.vue#L156`, `src/views/activity/activityList/sign/expertSubmit.vue#L166-L187`）

## 四、用户核心交互流

### 按关键词搜索与分页查询参会专家列表（`search_and_paginate_experts`）
- **触发入口**：`姓名、手机号、单位搜索框 / 搜索按钮 / 分页器` / `@clear="reloadFromFirstPage" / @keyup.enter.native="reloadFromFirstPage" / @click="reloadFromFirstPage" / @size-change="onPageSizeChange" / @current-change="loadList"`（`src/views/activity/activityList/sign/expertSubmit.vue#L12-L19`, `src/views/activity/activityList/sign/expertSubmit.vue#L54-L61`）
- **前置条件**：`this.suId` 非空。
  1. 条件：关键词搜索/清空、变更每页条数（先将 `pageNum` 重置为 1）或翻页时 → 调用 `loadList()` 请求 `signUpExpertList`，传递 `shId`、`suId`、`page: pageNum`、`size: pageSize` 与 `keyword: searchKeyword || undefined`。（`callId`: activitySet__expertSubmit__c002__signUpExpertList） → 结果：刷新表格 `list` 与总条数 `total`，`finally` 关闭 `pageLoading`。 （`src/views/activity/activityList/sign/expertSubmit.vue#L158-L187`）

### 导出已提交专家的表单数据（`export_expert_form_data`）
- **触发入口**：`导出（{{ exportLabel }}）` / `@click="onExport"`（`src/views/activity/activityList/sign/expertSubmit.vue#L20`）
- **前置条件**：`expertFormId` 非空（未配置专家表单时按钮处于 `:disabled="!expertFormId"` 状态，且方法内二次校验拦截）。；需在 `$confirm` 二次确认弹窗中点击确认。
  1. 条件：确认「按当前搜索条件导出已提交专家的表单数据（未提交记录不会导出）。是否继续？」后 → 展示全屏导出 loading，携带 `shId`、`suId` 及当前 `keyword` 调用 `exportSignUpExperts` 生成导出文件地址。（`callId`: activitySet__expertSubmit__c003__exportSignUpExperts） → 结果：若 `res.errno === 0` 且 `res.data` 非空，通过 `window.location.href = res.data` 触发浏览器下载；否则提示「未生成下载链接」或错误信息，`finally` 关闭全屏 loading。 （`src/views/activity/activityList/sign/expertSubmit.vue#L188-L227`）

### 弹窗只读查看专家提交表单详情（`view_expert_form_detail`）
- **触发入口**：`详情 / 关 闭` / `@click="openDetail(row)" / @tab-click="onTabClick" / @close="closeDetail"`（`src/views/activity/activityList/sign/expertSubmit.vue#L49`, `src/views/activity/activityList/sign/expertSubmit.vue#L63-L86`）
- **前置条件**：`expertFormId` 非空（按钮受 `:disabled="!expertFormId"` 限制，且 `openDetail` 内有前置判断）。
  1. 条件：仅在 `this.expertFormId` 非空时 → 记录 `detailRecordId = row.id`，重置 `formPageList` 与 `activeTab = '0'`，调用 `FormUtils.getFormPageList({ formId: this.expertFormId, recordId: row.id })` 加载分页表单配置及答案，随后打开弹窗并按页签渲染只读共享组件 `edit-form-answer`（`comp__components__xhyForm__editFormAnswer__editFormAnswer`，`:disabled="true"`）。 → 结果：展示专家已填报表单的多页只读视图；关闭弹窗时由 `closeDetail()` 重置 `detailRecordId`、`formPageList` 与 `activeTab`。 （`src/views/activity/activityList/sign/expertSubmit.vue#L63-L86`, `src/views/activity/activityList/sign/expertSubmit.vue#L228-L257`）

### 返回上一页（`go_back`）
- **触发入口**：`返 回` / `@click="goBack"`（`src/views/activity/activityList/sign/expertSubmit.vue#L21`）
  1. 条件：无条件 → 调用 `this.$closeTagView && this.$closeTagView()` 并执行 `this.$router.go(-1)`。 → 结果：关闭当前标签页并返回来源路由。 （`src/views/activity/activityList/sign/expertSubmit.vue#L143-L146`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__expertSubmit__c001__signUpInfoBySuId` | bootstrap | `GET /admin/signUp/signUpInfoBySuId` | `7b97b923663ab91bb33f566090ed0683b5ec589208c125ff3de537375f1f3ee6` | - | `src/views/activity/activityList/sign/expertSubmit.vue#L148` |
| `activitySet__expertSubmit__c002__signUpExpertList` | loadList | `GET /admin/signUp/signUpExpertList` | `ccfed2c033077e33e8c59fb1775ceee1dd8b55484cbd10a567def25037f02de5` | if (!this.suId) return | `src/views/activity/activityList/sign/expertSubmit.vue#L170-L176` |
| `activitySet__expertSubmit__c003__exportSignUpExperts` | {{ exportLabel }} | `GET /admin/signUp/exportSignUpExperts` | `3e15772fe00c7cc016b8094bd756ac950faa5607d0d9344c6e51e18066beb4eb` | if (!this.expertFormId) { this.$message.warning('未配置专家提交表单，无法导出') return } | `src/views/activity/activityList/sign/expertSubmit.vue#L207-L211` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__expertSubmit__c001__signUpInfoBySuId` | `data.title` | `title` | 是 | - | `src/views/activity/activityList/sign/expertSubmit.vue#L154` |
| `activitySet__expertSubmit__c001__signUpInfoBySuId` | `data.expertForm` | `expertForm` | 是 | - | `src/views/activity/activityList/sign/expertSubmit.vue#L155` |
| `activitySet__expertSubmit__c002__signUpExpertList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/sign/expertSubmit.vue#L182` |
| `activitySet__expertSubmit__c002__signUpExpertList` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/sign/expertSubmit.vue#L183` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__editFormAnswer__editFormAnswer`（`src/components/xhyForm/editFormAnswer/editFormAnswer.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/activityList/sign/expertSubmit.vue#L145`）

## 七、副作用与异常边界

- **[file_export]** `GET /admin/signUp/exportSignUpExperts`：确认导出后请求后端生成导出链接，并通过 `window.location.href = res.data` 触发浏览器下载专家提交表单数据。（`src/views/activity/activityList/sign/expertSubmit.vue#L207-L220`）
- **[shared_component_open]** `comp__components__xhyForm__editFormAnswer__editFormAnswer`：点击行「详情」后在弹窗中按表单分页渲染只读 `edit-form-answer`（`:disabled="true"`）组件查看提交答案。（`src/views/activity/activityList/sign/expertSubmit.vue#L65-L80`, `src/views/activity/activityList/sign/expertSubmit.vue#L228-L246`）
- **[route_navigation]** `router.go(-1)`：缺少 `suId` 或点击「返 回」时关闭当前 TagView 并后退一级历史记录。（`src/views/activity/activityList/sign/expertSubmit.vue#L122-L125`, `src/views/activity/activityList/sign/expertSubmit.vue#L143-L146`）

- **边界/异常**：路由缺少 `query.id` 且缺少 `query.suId` → `created()` 弹出错误提示「缺少报名事项参数」并调用 `goBack()` 退回，不发起任何接口请求。（`src/views/activity/activityList/sign/expertSubmit.vue#L121-L126`）
- **边界/异常**：报名事项未配置 `expertForm`（`expertFormId` 为空） → 页面顶部展示黄色 warning 告警，禁用「导出（未配置表单）」与所有行「详情」按钮；仍正常展示专家基础档案列表。（`src/views/activity/activityList/sign/expertSubmit.vue#L20`, `src/views/activity/activityList/sign/expertSubmit.vue#L25-L26`, `src/views/activity/activityList/sign/expertSubmit.vue#L49`）
- **边界/异常**：导出接口未返回下载链接（`res.data` 为空）或发生网络异常 → 分别提示「未生成下载链接」或「导出失败」，并在 `finally` 中安全关闭全屏 loading。（`src/views/activity/activityList/sign/expertSubmit.vue#L216-L226`）
- **边界/异常**：`FormUtils.getFormPageList` 加载专家表单详情抛出异常 → 捕获异常并提示「加载表单失败」，不打开详情弹窗。（`src/views/activity/activityList/sign/expertSubmit.vue#L236-L245`）

## 八、待核实项与不确定性

- 无显式不确定项。
