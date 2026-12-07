# `/activitySet/question` — 活动管理 > 问卷题目列表

- **`pageId`**：`activitySet__question` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/question/question.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2179-L2187`

## 一、页面概览

该页面为「活动管理 / 问卷题目列表」通用表单字段配置包装页（`/activitySet/question`，`meta.hidden: true`），左侧菜单默认隐藏，但路由守卫不按 `res.path` 拦截已登录用户的 URL 直达。页面自身不直接发起后端 API 请求，仅在 `created` 读取 `query` 中的 `id`、`questionName`、`type`、`formId`，按业务类型 `type`（问卷/信息收集/服务窗口/作品投稿/流程审批/数据上报）动态更新顶部页签标题（`dispatch('updateViewsTagTitle')`），并将差异化配置透传给共享表单设计器组件 `comp__components__xhyForm__xhyForm`（`<xhy-form>`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的 `/activitySet/question`（默认隐藏子页），由问卷调查/信息收集/作品投稿/数据上报等列表页点击「设置题目」或「表单」携带 `query` 参数跳转进入。
- **URL 参数**：`id`（query）：业务主体 ID，存入 `subjectId`。；`questionName`（query）：问卷或表单名称，拼接为 `showTitle` 传给 `<xhy-form>`。；`type`（query）：表单业务主体类型编码（转为数值后作为 `subject-type`：`7` 问卷表单、`9` 信息收集表单、`12` 服务窗口表单、`13` 作品投稿表单、`18` 流程审批表单、`42` 数据上报表单），控制 `<xhy-form>` 特性开关与标签页标题。；`formId`（query）：关联表单 ID，直接传给 `<xhy-form :form-id="formId">`。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/question`） · 静态隐藏：`True`
- 静态路由配置 `meta.hidden: true`，并由 `getAddRoute` 依据后端返回的 `res.path` 决定左侧菜单显隐（默认不在左侧导航栏展示）。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- `<xhy-form>` 展示列 `:show-columns` 依据 `type === 42` 切换：数据上报（`42`）传 `['onShow', 'required']`，其余传 `['required']`。
- 分页题目开关 `:with-page` 仅在 `type === 7` 为 `true`；导入开关 `:showImport` 仅在 `[7, 9, 42].includes(type)` 为 `true`；唯一性校验开关 `:showCheckUnique` 仅在 `[42].includes(type)` 为 `true`。
- 必填项禁用字段 `:requiredDisabledFields` 仅在 `type === 13` 时传入 `['projectType', 'singlePhoto', 'multiPhote', 'video', 'title']`，其余为空数组。
- 字段 ID、Word 模板设置与字段布局开关（`showFieldId`、`showWordSet`、`showFieldLayout`）均由 `showFieldIdMap[type] || false` 控制（仅 `type` 为 `7`、`9`、`42` 时开启）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[created]** 条件：无条件解析路由参数；仅在 `query.type` 存在时派发 Vuex 标题更新 → 读取 `this.$route.query` 中的 `id`、`questionName`、`type`、`formId` 并初始化组件状态；若 `type` 为真值，将其转为数值并根据 `titleMap` 映射表调用 `this.$store.dispatch('updateViewsTagTitle', { path: this.$route.path, title: titleMap[type] })`，随后挂载 `<xhy-form>`。；结果：顶部多页签视图标题更新为对应表单类型名称，页面渲染共享表单配置组件 `comp__components__xhyForm__xhyForm`（所有题目/字段增删改查 API 调用由其内部执行）。 （证据：`src/views/activity/question/question.vue#L3-L9`, `src/views/activity/question/question.vue#L46-L63`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyForm__xhyForm`（`src/components/xhyForm/xhyForm.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[vuex_write]** `dispatch:updateViewsTagTitle`：当 `query.type` 存在时按 `titleMap`（7/9/12/13/18/42）更新当前路由在页签栏中的标题。（`src/views/activity/question/question.vue#L51-L62`）
- **[shared_component_open]** `comp__components__xhyForm__xhyForm`：直接挂载共享组件 `<xhy-form>`，传入 `formId`、`subjectType`、`showTitle` 及按 `type` 派生的特性开关，承接表单字段与题目设计操作。（`src/views/activity/question/question.vue#L3-L9`）

- **边界/异常**：路由未传 `questionName` 参数 → `this.showTitle = `${questionName}`` 会将标题赋值为字面字符串 `'undefined'` 并传入 `<xhy-form>`。（`src/views/activity/question/question.vue#L47-L50`）
- **边界/异常**：路由 `type` 不在 `titleMap`（7/9/12/13/18/42）范围内或未传 `formId` → `titleMap[type]` 为 `undefined`；`<xhy-form>` 无 `v-if="formId"` 守卫，将以空 `formId` 直接挂载。（`src/views/activity/question/question.vue#L3`, `src/views/activity/question/question.vue#L51-L62`）

## 八、待核实项与不确定性

- 无显式不确定项。
