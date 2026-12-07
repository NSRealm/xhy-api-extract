# `/activitySet/raceExamList` — 活动管理 > 知识竞赛考试

- **`pageId`**：`activitySet__raceExamList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/knowledgeRace/raceExamList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2348-L2355`

## 一、页面概览

该页面为「活动管理 / 知识竞赛考试」列表包装页（`/activitySet/raceExamList`），左侧菜单显隐由后端 `res.path` 动态控制，路由直达仅要求登录态且不按 `res.path` 拦截。页面自身无直接后端接口调用与本地交互事件，核心职责是挂载共享考试管理组件 `exam`（`comp__views__onlineTraining__exam__exam`）并传入固定属性 `:exam-type="2"`，以知识竞赛模式复用在线培训考试的列表、配置、发布、复制、报名码与删除等完整能力。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 知识竞赛考试」（`/activitySet/raceExamList`），当后端返回的菜单路径包含 `/activitySet/raceExamList` 时在左侧导航栏可见，点击进入。
- **URL 参数**：本包装页面自身未读取路由 `query` 或 `params` 参数（若存在路由参数交互均由内部共享组件 `exam` 处理）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/raceExamList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/raceExamList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 本包装页面模板无额外 `v-if` / `v-perm` 条件门禁，直接渲染 `<exam :exam-type="2"></exam>`，页面内按钮及区块显隐全部委托给共享组件 `src/views/onlineTraining/exam/exam.vue` 按 `examType === 2` 逻辑控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染并挂载共享组件 `exam`（`comp__views__onlineTraining__exam__exam`），传入固定参数 `:exam-type="2"`（知识竞赛考试类型），由该共享组件自行执行首屏数据初始化。；结果：展示知识竞赛考试管理列表及其对应的发布、设置、分类筛选、复制、报名码和删除等业务界面。 （证据：`src/views/activity/knowledgeRace/raceExamList.vue#L1-L5`, `src/views/activity/knowledgeRace/raceExamList.vue#L8-L14`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__onlineTraining__exam__exam`（`src/views/onlineTraining/exam/exam.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__onlineTraining__exam__exam`：页面直接挂载 `src/views/onlineTraining/exam/exam.vue` 并传入 `:exam-type="2"`，所有知识竞赛考试的查询与变更副作用均在该共享组件内部执行。（`src/views/activity/knowledgeRace/raceExamList.vue#L3`, `src/views/activity/knowledgeRace/raceExamList.vue#L8`）

- **边界/异常**：包装页自身不包含异常处理或空态逻辑 → 列表加载失败、权限校验或操作确认等全部边界与错误处理均由共享组件 `comp__views__onlineTraining__exam__exam` 内部承担。（`src/views/activity/knowledgeRace/raceExamList.vue#L1-L30`）

## 八、待核实项与不确定性

- 无显式不确定项。
