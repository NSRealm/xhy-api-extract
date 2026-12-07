# `/activitySet/ActivityVote` — 活动管理 > 活动表决

- **`pageId`**：`activitySet__ActivityVote` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityVote/activityVoteList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1836-L1844`

## 一、页面概览

该页面为「活动管理 / 活动表决」任务列表页（`/activitySet/ActivityVote`），在左侧菜单中静态隐藏，通常从活动列表携带 `query.id` 进入，路由守卫仅校验登录态。首屏拉取活动详情名称（`GET /admin/activity/{*}/detailV3`）及活动关联的议事表决任务分页列表（`GET /admin/activityVote/list`），并在前端依据起止时间计算任务状态。支持跳转发起新表决任务（`/activitySet/ActivityVoteEdit`）、查看任务详情（`/notice/taskDetail`），以及对未结束任务弹窗同步补入新增参会代表（`POST /admin/activityVote/sync`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 活动表决」（`/activitySet/ActivityVote`），左侧菜单默认隐藏，由活动管理相关入口携带 `query.id` 跳转进入。
- **URL 参数**：`query.id`：目标活动 ID（必填），若缺失则弹出「缺少活动参数」提示并中止初始化请求。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/ActivityVote`） · 静态隐藏：`True`
- 静态路由配置 `meta.hidden = true`，左侧菜单默认不展示；`getAddRoute` 同时按后端 `res.path` 匹配 `/activitySet/ActivityVote` 计算显隐。
- 无 `permission.js` 硬编码隐藏覆盖，无菜单级 `adminPerm` 限制。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前要求管理员处于已登录态，未登录会跳转至 `/login`。
- 未配置 `meta.adminPerm` 级别拦截及 `proRouter` 裁剪门禁；路由守卫不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 表格操作列的「同步参会代表」按钮仅在前端计算的任务状态 `row.status !== 'finished'`（即待开始或进行中）时显示，已结束任务隐藏该按钮。
- 底部分页组件仅在 `total > 0` 时展示。
- 同步参会代表弹窗中的「确定」按钮与行内「同步参会代表」按钮在提交同步期间按 `syncingId` 进入 loading 状态防重提交。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份，并由 Axios 自动注入公共参数与 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 存在时（否则提示「缺少活动参数」并中止） → 读取 `activityId` 后调用 `getActivityName()`，通过 `activityDetail({ shId }, this.activityId)` 获取活动详情（响应经 `flattenActivityDetailVo` 扁平化转换）。（覆盖 `callId`: activitySet__ActivityVote__c001__activityDetail）；结果：提取 `data.title` 写入 `activityName` 展示在页头；请求失败仅打印控制台错误，不阻断任务列表展示。 （证据：`src/views/activity/activityVote/activityVoteList.vue#L101-L121`）
2. **[created]** 条件：仅在 `this.$route.query.id` 存在时 → 调用 `getList()` 发起 `activityVoteTaskList({ activityId, page: 1, size: 10 })` 分页拉取该活动的表决任务列表。（覆盖 `callId`: activitySet__ActivityVote__c002__activityVoteTaskList）；结果：写入 `total` 与 `tableData`，并通过 `buildStatus` 结合当前时间及 `startTime`/`endTime` 为每行补充前端状态（`not_started` 待开始、`in_progress` 进行中、`finished` 已结束）。 （证据：`src/views/activity/activityVote/activityVoteList.vue#L108`, `src/views/activity/activityVote/activityVoteList.vue#L124-L161`）

## 四、用户核心交互流

### 发起新的活动表决任务（`launch_activity_vote`）
- **触发入口**：`发起表决任务` / `@click="goLaunch"`（`src/views/activity/activityVote/activityVoteList.vue#L8`）
  1. 条件：无条件 → 调用 `this.$router.push` 跳转至 `/activitySet/ActivityVoteEdit` 并携带 `query: { id: this.activityId }`。 → 结果：进入活动表决任务发起编辑页。 （`src/views/activity/activityVote/activityVoteList.vue#L172-L177`）

### 查看活动表决任务执行详情（`view_vote_task_detail`）
- **触发入口**：`任务名称链接 / 详情` / `@click="goDetail(row)"`（`src/views/activity/activityVote/activityVoteList.vue#L21`, `src/views/activity/activityVote/activityVoteList.vue#L33`）
  1. 条件：无条件 → 调用 `this.$router.push` 跳转至 `/notice/taskDetail`，携带 `id: row.taskId` 与 `source: 'activityVote'` 以复用任务详情页并启用活动表决执行人接口。 → 结果：进入任务详情页查看已完成/未完成参会代表名单及表决结果。 （`src/views/activity/activityVote/activityVoteList.vue#L179-L185`）

### 同步补入新增参会代表至表决名单（`sync_vote_attendees`）
- **触发入口**：`同步参会代表 -> 确定` / `@click="openSync(row)" -> @click="confirmSync"`（`src/views/activity/activityVote/activityVoteList.vue#L35-L39`, `src/views/activity/activityVote/activityVoteList.vue#L56-L63`）
- **前置条件**：目标表决任务未结束（`row.status !== 'finished'`）。；目标行具备有效 `taskId`。
  1. 条件：点击行内「同步参会代表」时 → 记录 `syncRow = row`，重置 `syncNotify = true`（默认勾选「同步后通知本次新增的代表」），并打开同步确认弹窗。 → 结果：展示只补不删说明及通知复选框；若点击「取消」则关闭弹窗不发起请求。 （`src/views/activity/activityVote/activityVoteList.vue#L56-L63`, `src/views/activity/activityVote/activityVoteList.vue#L188-L192`）
  2. 条件：点击「确定」且 `this.syncRow?.taskId` 存在时 → 置入 `syncingId` 防重状态，调用 `syncActivityVoteAttendees({ taskId: row.taskId, notify: this.syncNotify })` 补入新报名的参会代表。（`callId`: activitySet__ActivityVote__c003__syncActivityVoteAttendees） → 结果：按返回 `addedCount`、`noticeSkipped`、`noticeSent` 区分提示「已是最新名单」「已补入但未发通知」「已补入但通知失败」或「已补入并通知」，随后关闭弹窗并释放 `syncingId`。 （`src/views/activity/activityVote/activityVoteList.vue#L195-L224`）
  3. 条件：仅在同步接口返回 `res.errno === 0` 时 → 重新调用 `getList()` 刷新当前分页表决任务列表。（`callId`: activitySet__ActivityVote__c002__activityVoteTaskList） → 结果：表格刷新为最新任务列表状态。 （`src/views/activity/activityVote/activityVoteList.vue#L216-L217`）

### 分页切换活动表决任务列表（`paginate_vote_task_list`）
- **触发入口**：`底部分页器` / `@current-change="handlePageChange" / @size-change="handleSizeChange"`（`src/views/activity/activityVote/activityVoteList.vue#L44-L53`）
- **前置条件**：表决任务总数 `total > 0`。
  1. 条件：翻页或修改每页条数（修改条数时重置 `currentPage = 1`） → 调用 `getList()` 发起 `activityVoteTaskList` 请求。（`callId`: activitySet__ActivityVote__c002__activityVoteTaskList） → 结果：更新当前页任务数据并重算行状态。 （`src/views/activity/activityVote/activityVoteList.vue#L124-L144`, `src/views/activity/activityVote/activityVoteList.vue#L226-L235`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__ActivityVote__c001__activityDetail` | getActivityName | `GET /admin/activity/{*}/detailV3` | `675ee4dc9551bc3916c62ba16a89e963407f02b37dcd060eae934284721e76fc` | - | `src/views/activity/activityVote/activityVoteList.vue#L115` |
| `activitySet__ActivityVote__c002__activityVoteTaskList` | 初始化/加载 | `GET /admin/activityVote/list` | `20eb1ca6e0add96422bc880089740712b406ca903d995827e69d7b6528a78ea8` | - | `src/views/activity/activityVote/activityVoteList.vue#L127-L131` |
| `activitySet__ActivityVote__c003__syncActivityVoteAttendees` | 确定 | `POST /admin/activityVote/sync` | `9b5e1270c95a648332a51f61bede3de9037292b013e24fcbf435788a45dc2514` | if (!row?.taskId) return | `src/views/activity/activityVote/activityVoteList.vue#L200` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__ActivityVote__c001__activityDetail` | `<untraceable>` | `title` | 否 | `src/views/activity/activityList/constants/activityEditConstants.js#flattenActivityDetailVo` | `src/views/activity/activityVote/activityVoteList.vue#L117` |
| `activitySet__ActivityVote__c002__activityVoteTaskList` | `data.total` | `total` | 是 | - | `src/views/activity/activityVote/activityVoteList.vue#L137` |
| `activitySet__ActivityVote__c002__activityVoteTaskList` | `data.list` | `list` | 是 | - | `src/views/activity/activityVote/activityVoteList.vue#L138` |
| `activitySet__ActivityVote__c003__syncActivityVoteAttendees` | `data.addedCount` | `addedCount` | 是 | - | `src/views/activity/activityVote/activityVoteList.vue#L206` |
| `activitySet__ActivityVote__c003__syncActivityVoteAttendees` | `data.noticeSkipped` | `noticeSkipped` | 是 | - | `src/views/activity/activityVote/activityVoteList.vue#L209` |
| `activitySet__ActivityVote__c003__syncActivityVoteAttendees` | `data.noticeSent` | `noticeSent` | 是 | - | `src/views/activity/activityVote/activityVoteList.vue#L211` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `activitySet__ActivityVoteEdit`（参数：id，`src/views/activity/activityVote/activityVoteList.vue#L173-L176`）
  - `push` → `notice__taskDetail`（参数：id, source，`src/views/activity/activityVote/activityVoteList.vue#L181-L184`）

## 七、副作用与异常边界

- **[route_navigation]** `activitySet__ActivityVoteEdit`：点击「发起表决任务」跳转 `/activitySet/ActivityVoteEdit` 并携带活动 `id`。（`src/views/activity/activityVote/activityVoteList.vue#L173-L176`）
- **[route_navigation]** `notice__taskDetail`：点击任务名称或「详情」跳转 `/notice/taskDetail` 并携带 `id` 与 `source=activityVote`。（`src/views/activity/activityVote/activityVoteList.vue#L181-L184`）
- **[api_mutation]** `POST /admin/activityVote/sync`：确认同步参会代表时向后端补入表决名单并按勾选决定是否触发消息通知。（`src/views/activity/activityVote/activityVoteList.vue#L200`）

- **边界/异常**：路由缺少 `query.id` → `created` 钩子弹出「缺少活动参数」warning 并直接返回，不发起活动详情和任务列表请求。（`src/views/activity/activityVote/activityVoteList.vue#L102-L106`）
- **边界/异常**：`activityVoteTaskList` 返回 `res.errno !== 0` 或抛出异常 → 业务错误弹出 `res.errmsg` 警告，网络异常打印错误日志，并在 `finally` 中重置 `loading = false`。（`src/views/activity/activityVote/activityVoteList.vue#L132-L143`）
- **边界/异常**：同步参会代表时新增人数为 0、跳过通知或通知发送失败 → `addedCount === 0` 提示「已是最新名单」；`noticeSkipped` 为真时提示未发通知可后续补发；`noticeSent === false` 时弹出 warning 提示名单已补入但通知发送失败；异常时弹出「同步参会代表失败」。（`src/views/activity/activityVote/activityVoteList.vue#L206-L221`）

## 八、待核实项与不确定性

- **[untraceable_response_transform]**（`refId=activitySet__ActivityVote__d001`）：调用 `activityDetail`（`activitySet__ActivityVote__c001__activityDetail`）后响应经 `flattenActivityDetailVo` 双轨展开/透传，消费字段 `title` 在静态分析下无法唯一映射回原始后端响应路径。（`src/views/activity/activityVote/activityVoteList.vue#L115-L117`）
