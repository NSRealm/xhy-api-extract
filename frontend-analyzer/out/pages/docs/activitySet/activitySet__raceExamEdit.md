# `/activitySet/raceExamEdit` — 活动管理 > 添加竞赛考试

- **`pageId`**：`activitySet__raceExamEdit` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/knowledgeRace/raceExamEdit.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2355-L2362`

## 一、页面概览

该页面为「活动管理 / 添加竞赛考试」（`/activitySet/raceExamEdit`）薄包装页，左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且不按 `res.path` 拦截。本页无直接后端接口调用，仅在 `mounted` 中检查路由 query 参数 `id` 并于编辑态将多页签标题更新为「编辑竞赛考试」，全部竞赛考试表单渲染、数据拉取与保存能力均委托给共享组件 `exam-update`（传入 `:exam-type="2"`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 添加竞赛考试」（`/activitySet/raceExamEdit`），当后端菜单 `res.path` 包含 `/activitySet/raceExamEdit` 时在左侧导航可见，也可由知识竞赛考试列表携带 `id` 跳转进入编辑。
- **URL 参数**：`id`（选填）：竞赛考试 ID；本包装页在 `mounted` 读取 `id` 以决定是否将标签页标题修改为「编辑竞赛考试」，其余详情加载与提交由 `exam-update` 内部读取处理。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/raceExamEdit`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/raceExamEdit` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 物理路由裁剪；全局 `beforeEach` 守卫不按 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 包装页模板无独立按钮或显隐判断，竞赛考试表单项、题库/试卷选择与操作按钮显隐均由共享组件 `exam-update` 依据 `exam-type=2` 内部控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `exam-update`，传入 `:exam-type="2"` 标识竞赛考试模式。；结果：由 `exam-update` 接管竞赛考试详情加载、表单编辑与保存提交。 （证据：`src/views/activity/knowledgeRace/raceExamEdit.vue#L1-L15`）
2. **[mounted]** 条件：仅在 `this.$route.query.id` 存在时 → 调用 `mixin.js` 提供的 `updateViewsTagTitleMixin('编辑竞赛考试')`，派发 Vuex action `updateViewsTagTitle` 更新当前页签标题。；结果：顶部多页签标题由「添加竞赛考试」切换为「编辑竞赛考试」。 （证据：`src/views/activity/knowledgeRace/raceExamEdit.vue#L24-L27`, `src/common/mixin.js#L520-L522`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__onlineTraining__exam__examUpdate`（`src/views/onlineTraining/exam/examUpdate.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__onlineTraining__exam__examUpdate`：直接渲染 `exam-update`（`:exam-type="2"`），所有考试配置接口请求与保存跳转均在其内部完成。（`src/views/activity/knowledgeRace/raceExamEdit.vue#L3`）
- **[vuex_write]** `updateViewsTagTitle`：携带 `query.id` 进入编辑态时，通过 `updateViewsTagTitleMixin` 修改标签页显示标题。（`src/views/activity/knowledgeRace/raceExamEdit.vue#L25-L26`, `src/common/mixin.js#L520-L522`）

- **边界/异常**：浏览器直接刷新携带 `query.id` 的编辑页 → 依据 `mixin.js` 注释，页面刷新时若多页签尚未建立对应 viewTag，`updateViewsTagTitleMixin` 无法修改标题；实际业务编辑不受影响，完全由 `exam-update` 处理。（`src/views/activity/knowledgeRace/raceExamEdit.vue#L24-L27`, `src/common/mixin.js#L516-L522`）

## 八、待核实项与不确定性

- 无显式不确定项。
