# `/activitySet/materialReceive` — 活动管理 > 现场码记录

- **`pageId`**：`activitySet__materialReceive` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/materialReceive.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2425-L2432`

## 一、页面概览

该页面为「活动管理 / 现场码记录」明细列表页（`/activitySet/materialReceive`），左侧菜单显隐由后端 `res.path` 动态控制，路由直达仅要求登录态且不按 `res.path` 拦截。页面依据路由 `query` 中的 `id`、`title`、`type`（1=领取、2=验票、3=入场）分页查询现场码记录（`GET /admin/signUp/materialReceives`），在验票/入场模式下提供结果筛选与结果列展示，并支持点击姓名打开用户/会员侧边抽屉及返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 现场码记录」（`/activitySet/materialReceive`），当后端返回的菜单路径包含 `/activitySet/materialReceive` 时在左侧导航可见；实际业务中通常由活动现场码/物料配置页携带 `id`、`title`、`type` 参数跳转进入。
- **URL 参数**：`id`（query）：物料/现场码 ID，赋值 `this.id` 并作为 `materialId` 传入列表接口。；`title`（query）：页面左上角展示的现场码标题。；`type`（query）：现场码业务类型，经 `Number(this.$route.query.type) || 1` 转换；`2` 表示验票，`3` 表示入场，其余默认 `1`（物料领取）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/materialReceive`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/materialReceive` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部结果筛选下拉仅在 `v-if="isCheckType"`（`type === 2 || type === 3`）时渲染，前置标签按 `type === 3 ? '入场结果：' : '验票结果：'` 切换，选项包括 `''`（全部）、`1`（通过）、`0`（不通过）。
- 表格结果列仅在 `v-if="isCheckType"` 时渲染，表头为 `resultColumnLabel`（`type === 3 ? '入场结果' : '验票结果'`），单元格按 `scope.row.result === 1` 显示绿色「通过」，`v-else` 显示红色「不通过」。
- 时间列标题由 `timeColumnLabel` 控制：`type === 3` 为「入场时间」，`type === 2` 为「验票时间」，其余为「领取时间」。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 1 个后端接口位于 `xhy-api` 服务，经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取路由 `query.id`、`query.title` 与 `Number(query.type) || 1`，随后执行 `getList()`，携带 `materialId`、`page=1`、`size=10`（以及 `isCheckType && result !== ''` 时的 `result`）调用 `materialReceives` 拉取首屏记录。（覆盖 `callId`: activitySet__materialReceive__c001__materialReceives）；结果：若 `res.errno === 0`，更新表格 `list` 与总数 `total`；否则弹出 `res.errmsg` 警告提示。 （证据：`src/views/activity/activityList/materialReceive.vue#L94-L100`, `src/views/activity/activityList/materialReceive.vue#L114-L128`）

## 四、用户核心交互流

### 按验票/入场结果筛选及分页查询现场码记录（`filter_and_paginate_receive_records`）
- **触发入口**：`验票/入场结果下拉框 / 底部分页器` / `@change="_search" / @size-change="refreshList" / @current-change="getList"`（`src/views/activity/activityList/materialReceive.vue#L7-L14`, `src/views/activity/activityList/materialReceive.vue#L48-L50`）
- **前置条件**：结果筛选下拉仅在 `isCheckType`（`type === 2 || type === 3`）成立时展示。
  1. 条件：修改结果筛选（`_search`）、变更每页条数（`refreshList`）或切换页码（`getList`）时 → `_search` 与 `refreshList` 先将 `page` 重置为 1，再调用 `getList()` 发起 `materialReceives` 请求；仅当 `isCheckType && result !== ''` 时附带 `result` 查询参数。（`callId`: activitySet__materialReceive__c001__materialReceives） → 结果：表格与数量统计（`total`）同步刷新为筛选/翻页后的结果。 （`src/views/activity/activityList/materialReceive.vue#L102-L105`, `src/views/activity/activityList/materialReceive.vue#L110-L128`）

### 点击姓名打开用户及会员详情抽屉（`open_user_and_member_drawer`）
- **触发入口**：`{{ scope.row.username }}` / `@click="drawerOpen({type:'toUser',idObj:{userId:scope.row.userId}})"`（`src/views/activity/activityList/materialReceive.vue#L29-L33`, `src/views/activity/activityList/materialReceive.vue#L51-L58`）
- **前置条件**：表格已加载记录且页面挂载了 `user-drawer`、`member-drawer` 组件。
  1. 条件：无条件 → 调用全局/混入的 `drawerOpen({ type: 'toUser', idObj: { userId: scope.row.userId } })` 打开用户详情抽屉，并在抽屉内通过 `@drawerOpen` 支持在 `user-drawer` 与 `member-drawer` 之间联动跳转。 → 结果：侧边抽屉展开展示对应用户的资料及关联会员信息。 （`src/views/activity/activityList/materialReceive.vue#L31`, `src/views/activity/activityList/materialReceive.vue#L51-L58`）

### 关闭标签并返回上一页（`return_parent_page`）
- **触发入口**：`返回` / `@click="returnParentPage"`（`src/views/activity/activityList/materialReceive.vue#L16`）
- **前置条件**：页面顶部工具栏已渲染。
  1. 条件：无条件 → 调用 `this.$closeTagView()` 关闭当前页签，再调用 `this.$router.go(-1)` 返回上一页。 → 结果：退出当前现场码记录页并回退至上游页面。 （`src/views/activity/activityList/materialReceive.vue#L106-L109`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__materialReceive__c001__materialReceives` | 初始化/加载 | `GET /admin/signUp/materialReceives` | `f30b56b43e5c9d73b777acfdf9577a01da53c89399428957f4aee9a0617c35c7` | - | `src/views/activity/activityList/materialReceive.vue#L123` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__materialReceive__c001__materialReceives` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/materialReceive.vue#L126` |
| `activitySet__materialReceive__c001__materialReceives` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/materialReceive.vue#L127` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/activity/activityList/materialReceive.vue#L108`）

## 七、副作用与异常边界

- **[shared_component_open]** `user-drawer / member-drawer`：点击表格姓名列调用 `drawerOpen` 打开用户详情抽屉，并支持与会员详情抽屉双向联动。（`src/views/activity/activityList/materialReceive.vue#L31`, `src/views/activity/activityList/materialReceive.vue#L51-L58`）
- **[route_navigation]** `$router.go(-1)`：点击「返回」按钮关闭当前标签页并回退上一历史路由。（`src/views/activity/activityList/materialReceive.vue#L106-L109`）

- **边界/异常**：路由未传 `query.type` 或传入非法非数字值 → `Number(this.$route.query.type) || 1` 回退为 `1`（物料领取模式），隐藏结果筛选下拉与结果列，时间列显示为「领取时间」。（`src/views/activity/activityList/materialReceive.vue#L82-L97`）
- **边界/异常**：`materialReceives` 接口返回 `res.errno !== 0` → 弹出 `res.errmsg` 警告并提前返回，不覆盖当前 `list` 与 `total`。（`src/views/activity/activityList/materialReceive.vue#L123-L127`）

## 八、待核实项与不确定性

- 无显式不确定项。
