# `/activitySet/activityEditLive` — 活动管理 > 现场活动

- **`pageId`**：`activitySet__activityEditLive` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/activityEditLive.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L1864-L1872`

## 一、页面概览

该页面是「活动管理 / 现场活动」的新增与编辑入口包装页（`/activitySet/activityEditLive`），在静态路由和 `permission.js` 硬编码列表 `hiddenPaths` 中均配置为左侧菜单隐藏，但路由守卫仅校验登录态、不按菜单权限拦截 URL 直达。页面自身不直接发起后端接口请求或维护业务表单状态，而是挂载共享组件 `comp__views__activity__activityList__chamberActivityEdit`（`chamberActivityEdit`）并透传 `:activityCategoryType="1"` 以指定「现场活动」类别，全部表单加载、校验、保存与跳转交互均委托该共享组件完成。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 现场活动」（`/activitySet/activityEditLive`），左侧导航栏默认隐藏，通常由活动列表页新增或编辑现场活动时通过路由跳转进入，也可由已登录管理员通过 URL 直达。
- **URL 参数**：包装页本身未直接读取路由 `query` 或 `params`；编辑态所需的活动 ID 等路由参数由内部挂载的共享组件 `chamberActivityEdit` 自行读取处理。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityEditLive`） · 静态隐藏：`True`
- 路由静态元数据声明 `meta.hidden = true`，左侧菜单默认不展示该路由。
- 动态菜单处理 `getAddRoute` 按后端 `res.path` 匹配 `/activitySet/activityEditLive` 计算显隐，且 `src/permission.js` 中存在硬编码隐藏覆盖 `hiddenPaths.includes('activityEditLive') -> child.meta.hidden = true`，强制将其在左侧导航中隐藏。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前要求管理员处于已登录态，未登录将跳转至 `/login`。
- 未配置 `meta.adminPerm` 级别拦截，也无 `proRouter` 物理路由裁剪门禁；路由守卫不按后端菜单 `res.path` 或 `hiddenPaths` 拦截 URL 直达，已登录管理员可直接访问该地址。

### 2.3 页内控件门控（`uiElementGuards`）
- 本包装页模板内无按钮、区块或 Tab 级别的 `v-if` / `v-perm` 显隐与禁用控制，内部表单元素权限由 `chamberActivityEdit` 自行控制。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 渲染共享活动编辑组件 `chamberActivityEdit`，并固定传入属性 `:activityCategoryType="1"` 以按「现场活动」类别初始化表单配置与数据。；结果：页面内容完全交由 `chamberActivityEdit` 接管展示，包括现场活动详情拉取、分组/议程/报名配置与提交能力。 （证据：`src/views/activity/activityList/activityEditLive.vue#L1-L16`）

## 四、用户核心交互流

无独立用户交互流（纯重定向、共享布局壳层或只读页面）。

## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__views__activity__activityList__chamberActivityEdit`（`src/views/activity/activityList/chamberActivityEdit.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__views__activity__activityList__chamberActivityEdit`：挂载共享组件 `chamberActivityEdit` 并传入 `:activityCategoryType="1"`，由其承担全部后端接口读写与表单交互。（`src/views/activity/activityList/activityEditLive.vue#L3`, `src/views/activity/activityList/activityEditLive.vue#L8-L15`）

- **边界/异常**：缺少或传入无效的活动编辑路由参数（如 `query.id`）或表单提交异常 → 当前包装页未做前置参数校验或错误捕获，所有参数判定、接口异常提示及回退行为均由共享组件 `chamberActivityEdit` 内部逻辑处理。（`src/views/activity/activityList/activityEditLive.vue#L1-L16`）

## 八、待核实项与不确定性

- 无显式不确定项。
