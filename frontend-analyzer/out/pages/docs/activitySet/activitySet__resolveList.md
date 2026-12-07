# `/activitySet/resolveList` — 活动管理 > 议事表决

- **`pageId`**：`activitySet__resolveList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/resolve/resolveList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`
- **源码证据**：`src/router/index.js#L2277-L2285`

## 一、页面概览

该页面为「活动管理 / 议事表决」分组列表页（`/activitySet/resolveList`），静态路由标记 `meta.hidden: true` 不直接展示在左侧菜单，路由直达仅要求登录态且不按 `res.path` 拦截。页面本身不直接发起后端请求，而是复用共享分类管理组件 `Tag`（`comp__components__tagComponents__Tag`），通过 `:apiMethods` 注入议事表决分组的增删改查接口（`voteGroupList`、`addVoteGroup`、`deleteVoteGroup`、`updateGroup`），并扩展「创建时间」列及行内「表决事项」操作按钮以跳转至 `/activitySet/voteMatters`。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 议事表决」（`/activitySet/resolveList`），因静态路由配置 `meta.hidden: true` 不直接显示在左侧菜单，通常由活动相关入口或直接路由跳转进入。
- **URL 参数**：本页面自身未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/resolveList`） · 静态隐藏：`True`
- 静态路由已配置 `meta.hidden: true`，默认不在左侧导航菜单展示；同时位于 `asyncRouterMap`，由 `getAddRoute` 结合后端 `res.path`（`/activitySet/resolveList`）计算显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 本包装页面模板无额外 `v-if` / `v-perm` 显隐守卫，固定向 `Tag` 传入 `:type="15"`、`:config="{returnBack:false}"`、`:show-sort="false"`、`tag-name="groupName"`、`idName="groupId"`，隐藏返回与排序列，并在操作插槽为每行渲染「表决事项」按钮。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：0 · 观测鉴权级别：无
- 说明：无直接后端接口调用

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件 → 挂载共享组件 `Tag`（`comp__components__tagComponents__Tag`），传入 `:type="15"`、`tag-name="groupName"`、`idName="groupId"` 及 `:apiMethods`（`voteGroupList`、`addVoteGroup`、`deleteVoteGroup`、`updateGroup`），由 `Tag` 内部初始化并渲染议事表决分组列表。；结果：页面展示含「创建时间」插槽列和「表决事项」操作插槽按钮的议事表决分组管理表格，分组的新增、编辑、删除、二维码及显示切换由 `Tag` 组件内部调用注入接口完成。 （证据：`src/views/activity/resolve/resolveList.vue#L1-L18`, `src/views/activity/resolve/resolveList.vue#L21-L32`）

## 四、用户核心交互流

### 点击表决事项进入分组下的表决事项列表（`navigate_to_vote_matters`）
- **触发入口**：`表决事项` / `@click="goToVoteMatters(row)"`（`src/views/activity/resolve/resolveList.vue#L14-L16`）
- **前置条件**：共享组件 `Tag` 已加载并渲染议事表决分组行数据。
  1. 条件：无条件 → 调用 `this.$router.push` 跳转至 `/activitySet/voteMatters`，传递 `query: { id: row.id, matterName: row.tagName }`。 → 结果：进入指定表决分组的「表决事项」列表页并展示分组名称与下属表决事项。 （`src/views/activity/resolve/resolveList.vue#L33-L41`）


## 五、后端接口调用与消费字段契约

本路由无直接页面级 API 调用。

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__tagComponents__Tag`（`src/components/tagComponents/Tag.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__voteMatters`（参数：id, matterName，`src/views/activity/resolve/resolveList.vue#L34-L40`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__tagComponents__Tag`：挂载 `src/components/tagComponents/Tag.vue` 并注入 `src/api/resolve` 的分组 CRUD 方法（`voteGroupList` / `addVoteGroup` / `deleteVoteGroup` / `updateGroup`）管理表决分组。（`src/views/activity/resolve/resolveList.vue#L2-L5`, `src/views/activity/resolve/resolveList.vue#L21-L32`）
- **[route_navigation]** `activitySet__voteMatters`：点击行内「表决事项」按钮携带 `id` 与 `matterName` 跳转至 `/activitySet/voteMatters`。（`src/views/activity/resolve/resolveList.vue#L33-L41`）

- **边界/异常**：议事表决分组的新增、修改、删除、列表分页及二维码生成等异常处理 → 均委托给共享组件 `comp__components__tagComponents__Tag` 内部处理，本页面仅负责注入接口引用与跳转表决事项页。（`src/views/activity/resolve/resolveList.vue#L2-L17`, `src/views/activity/resolve/resolveList.vue#L28-L32`）

## 八、待核实项与不确定性

- 无显式不确定项。
