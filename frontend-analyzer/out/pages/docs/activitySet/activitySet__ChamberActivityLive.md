# `/activitySet/ChamberActivityLive` — 活动管理 > LIVE现场

- **`pageId`**：`activitySet__ChamberActivityLive` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/chamberActivityLive.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1854-L1863`

## 一、页面概览

该页面为「活动管理 / LIVE现场」大屏与现场抽奖配置容器页（`/activitySet/ChamberActivityLive`，`meta.hidden: true`、`keepAlive: true`），左侧菜单默认隐藏但路由守卫不按 `res.path` 拦截已登录用户的 URL 直达。首屏在 `created` 读取 `query.id` 后调用 `GET /admin/activity/{*}/detailV3` 获取活动类型与投票分类，并按 `activityType` 动态渲染「常规设置」（`comp__components__activity__activityLive`）、「抽奖设置」（`comp__components__activity__prizeSet`）、「抽奖结果」（`comp__components__activity__prizeResult`）三个标签页；点击右上角「LIVE现场」按钮可写入活动 ID 并在新窗口打开大屏页面 `/activity`（`constant__activity`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的 `/activitySet/ChamberActivityLive`（默认隐藏子页），通常由活动列表等上游页面携带 `?id=<活动ID>` 跳转进入。
- **URL 参数**：`id`（query）：活动 ID，用于调用 `activityDetail` 拉取活动详情，并向下传递给 `activity-live`、`prize-set`、`prize-result` 子组件及大屏跳转逻辑。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/ChamberActivityLive`） · 静态隐藏：`True`
- 静态路由配置 `meta.hidden: true`，并结合 `getAddRoute` 依据后端返回的 `res.path` 判定左侧导航显隐（默认不在左侧导航栏展示）。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 整页内容容器 `<div class="activity-live">` 仅在 `v-if="isLoad"`（活动详情请求结束，含异常兜底）时渲染。
- 「常规设置」Tab（`name="live"`）仅在 `v-if="id && [1, 6].includes(activityType)"` 时显示，其内部 `activity-live` 在 `v-if="activeName === 'live'"` 时于 `<keep-alive>` 中挂载。
- 「抽奖设置」Tab（`name="prizeSet"`）与「抽奖结果」Tab（`name="prizeResult"`）仅在 `v-if="id && activityType === 1"` 时显示，内部 `prize-set` 与 `prize-result` 分别在对应 `activeName` 命中时于 `<keep-alive>` 中挂载。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接调用 1 个 `xhy-api` 后端接口（`GET /admin/activity/{*}/detailV3`），由 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；Axios 封装自动注入 `shId` / `branchId` 及 MD5 请求签名。子组件 `activity-live`、`prize-set`、`prize-result` 内部的接口调用按各自组件契约独立鉴权。

## 三、首屏初始化序列

1. **[created]** 条件：无条件读取 `this.$route.query.id`；仅在 `this.id` 存在时发起后端详情请求（`if (!this.id) return;`） → 读取路由参数 `id` 并调用 `getActivityDetail()`，携带 `shId` 与路径参数 `this.id` 请求 `activityDetail`（响应体经 `flattenActivityDetailVo` 做双轨 VO 扁平化转换）。（覆盖 `callId`: activitySet__ChamberActivityLive__c001__activityDetail）；结果：当 `res.errno === 0` 时，写入 `activity` 与 `activityType` 并将 `isLoad` 置为 `true`，默认选中 `activeName = 'live'` 并按 `activityType` 条件挂载 `<activity-live>`；若接口抛异常同样将 `isLoad` 置为 `true`。 （证据：`src/views/activity/activityList/chamberActivityLive.vue#L69-L72`, `src/views/activity/activityList/chamberActivityLive.vue#L87-L101`）

## 四、用户核心交互流

### 切换常规设置、抽奖设置与抽奖结果标签页（`switch_live_config_tabs`）
- **触发入口**：`常规设置 / 抽奖设置 / 抽奖结果（el-tabs）` / `v-model="activeName" / @tab-click="() => {}"`（`src/views/activity/activityList/chamberActivityLive.vue#L3-L33`）
- **前置条件**：`isLoad` 为 `true` 且路由携带有效 `id`。；「常规设置」需 `[1, 6].includes(activityType)`；「抽奖设置」与「抽奖结果」需 `activityType === 1`。
  1. 条件：点击对应标签页切换 `activeName`（`'live'` / `'prizeSet'` / `'prizeResult'`）时 → 在 `<keep-alive>` 内按需挂载对应共享子组件，并传入 `:id="id"`（`activity-live` 额外传入 `:voteClassification="activity.voteClassification"`）。 → 结果：展示对应现场配置、奖品设置或抽奖结果管理界面，由各共享组件自行拉取与维护其业务数据。 （`src/views/activity/activityList/chamberActivityLive.vue#L4-L32`）

### 打开 LIVE 现场大屏页面（`open_activity_live_screen`）
- **触发入口**：`LIVE现场` / `@click="goActivityLive"`（`src/views/activity/activityList/chamberActivityLive.vue#L35`）
- **前置条件**：`isLoad` 为 `true` 且 `this.id` 非空。
  1. 条件：仅在 `this.id` 存在时（`if (!this.id) return`） → 通过 `this.$router.resolve({ path: '/activity' })` 解析目标路由地址，调用 `setActivityId(this.id)` 保存当前活动 ID，再调用 `openWin(href)` 在新窗口打开 LIVE 现场页面。 → 结果：在新浏览器窗口打开 `/activity` 大屏页面展示当前活动现场。 （`src/views/activity/activityList/chamberActivityLive.vue#L76-L84`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__ChamberActivityLive__c001__activityDetail` | 初始化/加载 | `GET /admin/activity/{*}/detailV3` | `675ee4dc9551bc3916c62ba16a89e963407f02b37dcd060eae934284721e76fc` | if (!this.id) return; | `src/views/activity/activityList/chamberActivityLive.vue#L90` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__ChamberActivityLive__c001__activityDetail` | `<untraceable>` | `activityType` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityList/chamberActivityLive.vue#L95` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__activity__activityLive`（`src/components/activity/activityLive.vue`，确定性：`conditional`）
  - `comp__components__activity__prizeSet`（`src/components/activity/prizeSet.vue`，确定性：`conditional`）
  - `comp__components__activity__prizeResult`（`src/components/activity/prizeResult.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `resolve` → `constant__activity`（参数：无，`src/views/activity/activityList/chamberActivityLive.vue#L78-L80`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__activity__activityLive`：在「常规设置」Tab 激活且 `id && [1, 6].includes(activityType)` 时挂载 `activity-live`，传入 `id` 与 `voteClassification`。（`src/views/activity/activityList/chamberActivityLive.vue#L4-L11`）
- **[shared_component_open]** `comp__components__activity__prizeSet`：在「抽奖设置」Tab 激活且 `id && activityType === 1` 时挂载 `prize-set`，传入 `id`。（`src/views/activity/activityList/chamberActivityLive.vue#L14-L21`）
- **[shared_component_open]** `comp__components__activity__prizeResult`：在「抽奖结果」Tab 激活且 `id && activityType === 1` 时挂载 `prize-result`，传入 `id`。（`src/views/activity/activityList/chamberActivityLive.vue#L24-L31`）
- **[route_navigation]** `constant__activity`：点击「LIVE现场」按钮后调用 `setActivityId(this.id)` 并通过 `$router.resolve('/activity')` + `openWin(href)` 在新窗口打开 `/activity`。（`src/views/activity/activityList/chamberActivityLive.vue#L76-L84`）

- **边界/异常**：URL 缺少 `query.id` → `getActivityDetail()` 与 `goActivityLive()` 均直接 `return`，`isLoad` 保持 `false`，整页不渲染任何标签页或按钮。（`src/views/activity/activityList/chamberActivityLive.vue#L2`, `src/views/activity/activityList/chamberActivityLive.vue#L77`, `src/views/activity/activityList/chamberActivityLive.vue#L88`）
- **边界/异常**：`activityDetail` 返回 `res.errno !== 0` → 弹出 `this.$message.warning(res.errmsg)` 并提前返回，`isLoad` 保持 `false`，页面保持空白不渲染标签页。（`src/views/activity/activityList/chamberActivityLive.vue#L91`, `src/views/activity/activityList/chamberActivityLive.vue#L96`）
- **边界/异常**：`activityDetail` 网络请求抛出异常 → `catch` 分支仅打印错误日志并将 `isLoad` 置为 `true`，此时页面使用默认 `activityType: 1` 渲染全部三个 Tab。（`src/views/activity/activityList/chamberActivityLive.vue#L60`, `src/views/activity/activityList/chamberActivityLive.vue#L97-L100`）

## 八、待核实项与不确定性

- **[untraceable_response_transform]**（`refId=activitySet__ChamberActivityLive__d001`）：`activityDetail`（`GET /admin/activity/{*}/detailV3`）响应数据经过 `flattenActivityDetailVo` 做双轨 VO 扁平化重塑（仅当存在 `vo.activity` 时展开，否则原样透传），消费的 `activityType` 字段无法静态唯一追溯到原始响应路径。（`src/views/activity/activityList/chamberActivityLive.vue#L90-L95`）
