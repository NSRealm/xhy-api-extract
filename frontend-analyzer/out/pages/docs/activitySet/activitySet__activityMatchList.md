# `/activitySet/activityMatchList` — 活动管理 > 对阵表

- **`pageId`**：`activitySet__activityMatchList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/activityList/sports/activityMatchList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1926-L1933`

## 一、页面概览

该页面为「活动管理 / 对阵表」管理页（`/activitySet/activityMatchList`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅要求登录态且不按 `res.path` 拦截。进入页面时读取路由 query 参数 `id`（活动 ID），依次串行拉取活动详情（`GET /admin/activity/{*}/detailV3`）、分组列表（`GET /admin/activity/groupList`）、轮次列表（`GET /admin/activity/getActivityRoundInfoList`）及对阵表分页列表（`GET /admin/activity/getActivityMatchTableList`）。支持按分组与轮次筛选、分页查看红黑双方对阵信息，并通过共享导入组件 `member-import` 导入当前轮次对阵表数据。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 对阵表」（`/activitySet/activityMatchList`），后端返回的菜单路径包含 `/activitySet/activityMatchList` 时在左侧导航可见，实际业务通常从体育赛事/活动列表携带 `?id=<活动ID>` 跳转进入。
- **URL 参数**：`query.id`：必填，目标活动 ID，用于查询活动详情、轮次信息、对阵表数据以及作为对阵表导入组件的 `:activityId` 入参。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/activityMatchList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/activityMatchList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 右上角「对阵表导入」按钮受 `:disabled="!roundNum"` 控制：未选中有效轮次（`roundNum` 为空）时处于禁用状态，无法触发导入弹窗。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 4 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 非空时（缺失则弹出 warning「缺少参数id」并中止） → 保存 `this.id = id` 并执行 `getActivityDetail()`，携带 `shId` 和路径参数 `this.id` 调用 `activityDetail` 获取活动详情。（覆盖 `callId`: activitySet__activityMatchList__c001__activityDetail）；结果：接口经 `flattenActivityDetailVo` 后处理；若 `res.errno === 0`，将 `res.data` 写入 `this.activityDetail` 并继续触发 `getGroupList()`，否则弹出 warning 提示并停止后续链路。 （证据：`src/views/activity/activityList/sports/activityMatchList.vue#L119-L124`, `src/views/activity/activityList/sports/activityMatchList.vue#L134-L142`）
2. **[created]** 条件：仅在 `activityDetail` 返回 `res.errno === 0` 后链式执行 → 执行 `getGroupList()`，携带 `suId: this.activityDetail.suId` 调用 `getActivityGroupList` 拉取活动分组列表。（覆盖 `callId`: activitySet__activityMatchList__c002__getActivityGroupList）；结果：若 `res.errno === 0` 且分组数组非空，写入 `groupList`、默认选中首项 `groupId = groupList[0].id` 并链式调用 `getRoundInfoList()`；若分组为空则提示「没有分组信息」并中止。 （证据：`src/views/activity/activityList/sports/activityMatchList.vue#L143-L153`）
3. **[created]** 条件：仅在 `getActivityGroupList` 返回非空分组列表后链式执行 → 执行 `getRoundInfoList()`，携带 `shId`、`activityId` 与当前 `groupId` 调用 `getActivityRoundInfoList` 拉取该分组下的轮次列表。（覆盖 `callId`: activitySet__activityMatchList__c003__getActivityRoundInfoList）；结果：若 `res.errno === 0` 且轮次数组非空，写入 `roundInfoList`、默认选中首轮 `roundNum = roundInfoList[0].roundNum` 并链式调用 `getList()`；若无轮次则提示「没有轮次信息」并中止。 （证据：`src/views/activity/activityList/sports/activityMatchList.vue#L154-L166`）
4. **[created]** 条件：仅在 `getActivityRoundInfoList` 返回非空轮次列表后链式执行 → 开启 `tableLoading`，执行 `getList()`，携带 `shId`、`page`、`size`、`activityId`、`roundNum`、`groupId` 调用 `getActivityMatchTableList` 拉取首屏对阵表分页数据。（覆盖 `callId`: activitySet__activityMatchList__c004__getActivityMatchTableList）；结果：若 `res.errno === 0`，更新 `list = res.data.list || []`、`total = res.data.total || 0` 并关闭 `tableLoading`，表格渲染台号、红方（编号/单位名称/姓名/积分）、成绩及黑方信息。 （证据：`src/views/activity/activityList/sports/activityMatchList.vue#L21-L69`, `src/views/activity/activityList/sports/activityMatchList.vue#L168-L184`）

## 四、用户核心交互流

### 切换分组并重新加载轮次与对阵表（`change_group_and_reload_rounds`）
- **触发入口**：`请选择分组` / `@change="handleChangeGroup"`（`src/views/activity/activityList/sports/activityMatchList.vue#L7-L9`）
- **前置条件**：已加载出可选的 `groupList` 分组数据。
  1. 条件：无条件 → `handleChangeGroup` 将 `page` 重置为 1，清空 `list`、`roundNum` 与 `roundInfoList`，随后调用 `getRoundInfoList()` 拉取新分组的轮次列表。（`callId`: activitySet__activityMatchList__c003__getActivityRoundInfoList） → 结果：更新新分组下的 `roundInfoList`；若存在轮次则自动选中第一个轮次 `roundNum`。 （`src/views/activity/activityList/sports/activityMatchList.vue#L154-L166`, `src/views/activity/activityList/sports/activityMatchList.vue#L186-L192`）
  2. 条件：仅在新分组存在至少一个轮次时 → 自动链式调用 `getList()`，按新分组与默认首轮拉取对阵表分页数据。（`callId`: activitySet__activityMatchList__c004__getActivityMatchTableList） → 结果：刷新表格 `list` 与总条数 `total`。 （`src/views/activity/activityList/sports/activityMatchList.vue#L163-L184`）

### 切换轮次或分页查询对阵表（`change_round_or_paginate`）
- **触发入口**：`请选择轮次 / 底部分页器` / `@change="getList" / @size-change="search" / @current-change="getList"`（`src/views/activity/activityList/sports/activityMatchList.vue#L10-L12`, `src/views/activity/activityList/sports/activityMatchList.vue#L71-L74`）
- **前置条件**：存在当前活动 `id`、分组 `groupId` 及轮次 `roundNum`。
  1. 条件：切换轮次、调整每页条数（先经 `search()` 将 `page` 重置为 1）或翻页时 → 调用 `getList()` 请求 `getActivityMatchTableList` 拉取对应轮次及分页的对阵数据。（`callId`: activitySet__activityMatchList__c004__getActivityMatchTableList） → 结果：刷新表格对阵列表与总数显示。 （`src/views/activity/activityList/sports/activityMatchList.vue#L168-L184`, `src/views/activity/activityList/sports/activityMatchList.vue#L193-L196`）

### 导入对阵表并在导入成功后刷新数据（`import_match_table_excel`）
- **触发入口**：`对阵表导入` / `@click="matchImport" -> $refs['match-table-import'].clickImport()`（`src/views/activity/activityList/sports/activityMatchList.vue#L17`, `src/views/activity/activityList/sports/activityMatchList.vue#L76-L77`, `src/views/activity/activityList/sports/activityMatchList.vue#L128-L133`）
- **前置条件**：`roundNum` 非空（「对阵表导入」按钮在 `!roundNum` 时禁用）。
  1. 条件：无条件 → 调用共享组件 `member-import`（`comp__components__memberImport__memberImport`，`importType="matchTable"`，传入 `:activityId="id"`、`:common-id="groupId"`、`:roundNum="roundNum"`）的 `clickImport()` 方法打开对阵表 Excel 导入弹窗。 → 结果：打开导入弹窗，由共享组件处理模板下载与对阵表文件上传。 （`src/views/activity/activityList/sports/activityMatchList.vue#L76-L77`, `src/views/activity/activityList/sports/activityMatchList.vue#L128-L130`）
  2. 条件：仅在共享组件派发 `@importSuccess` 事件时 → 触发 `importSuccess()`，重新从 `getGroupList()` 开始链式拉取分组列表、轮次列表及对阵表列表。（`callId`: activitySet__activityMatchList__c002__getActivityGroupList, activitySet__activityMatchList__c003__getActivityRoundInfoList, activitySet__activityMatchList__c004__getActivityMatchTableList） → 结果：重新加载分组与轮次并刷新对阵表表格数据（注意会重新默认选中第一个分组与第一个轮次）。 （`src/views/activity/activityList/sports/activityMatchList.vue#L131-L133`, `src/views/activity/activityList/sports/activityMatchList.vue#L143-L184`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__activityMatchList__c001__activityDetail` | 初始化/加载 | `GET /admin/activity/{*}/detailV3` | `675ee4dc9551bc3916c62ba16a89e963407f02b37dcd060eae934284721e76fc` | - | `src/views/activity/activityList/sports/activityMatchList.vue#L135-L137` |
| `activitySet__activityMatchList__c002__getActivityGroupList` | getGroupList | `GET /admin/activity/groupList` | `0e326d6310125a82b742a54d2a29095c03559efb8a2b320b71442140e2393b2c` | - | `src/views/activity/activityList/sports/activityMatchList.vue#L144-L146` |
| `activitySet__activityMatchList__c003__getActivityRoundInfoList` | getRoundInfoList | `GET /admin/activity/getActivityRoundInfoList` | `13e6af8b80b4a71bb73e2e4b16cf1d175231c3b62b1e5a337e53432c14fafa4e` | - | `src/views/activity/activityList/sports/activityMatchList.vue#L155-L159` |
| `activitySet__activityMatchList__c004__getActivityMatchTableList` | 请选择轮次 | `GET /admin/activity/getActivityMatchTableList` | `d2373597bfdd514080eb66c7d40f9d1fc3d5731fe2507d4a56f39c78a95b5974` | - | `src/views/activity/activityList/sports/activityMatchList.vue#L178` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__activityMatchList__c004__getActivityMatchTableList` | `data.list` | `list` | 是 | - | `src/views/activity/activityList/sports/activityMatchList.vue#L180` |
| `activitySet__activityMatchList__c004__getActivityMatchTableList` | `data.total` | `total` | 是 | - | `src/views/activity/activityList/sports/activityMatchList.vue#L181` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__memberImport__memberImport`：点击「对阵表导入」调用 `this.$refs['match-table-import'].clickImport()` 打开共享导入组件（`importType="matchTable"`）执行 Excel 导入。（`src/views/activity/activityList/sports/activityMatchList.vue#L76-L77`, `src/views/activity/activityList/sports/activityMatchList.vue#L128-L130`）

- **边界/异常**：路由 `query.id` 缺失 → `created()` 弹出 warning 提示「缺少参数id」并直接返回，不发起任何后端接口请求。（`src/views/activity/activityList/sports/activityMatchList.vue#L119-L122`）
- **边界/异常**：活动没有分组数据（`groupList` 为空）或所选分组没有轮次数据（`roundInfoList` 为空） → 分别弹出 warning 提示「没有分组信息」或「没有轮次信息」并中断后续级联请求；此时 `roundNum` 为空，「对阵表导入」按钮保持禁用状态。（`src/views/activity/activityList/sports/activityMatchList.vue#L17`, `src/views/activity/activityList/sports/activityMatchList.vue#L149`, `src/views/activity/activityList/sports/activityMatchList.vue#L162`）
- **边界/异常**：`getActivityMatchTableList` 返回 `res.errno !== 0` 或网络异常 → 业务报错分支在 `if (res.errno !== 0) return this.$message.warning(res.errmsg)` 提前返回且无 `finally` 块，导致 `tableLoading` 未被重置为 `false`，表格可能持续处于 loading 状态。（`src/views/activity/activityList/sports/activityMatchList.vue#L177-L183`）
- **边界/异常**：切换轮次下拉框（`@change="getList"`）时当前页码 `page > 1` → 轮次下拉直接绑定 `getList` 而非 `search`，不会将 `page` 重置为 1，可能在新轮次请求到空页。（`src/views/activity/activityList/sports/activityMatchList.vue#L10-L12`, `src/views/activity/activityList/sports/activityMatchList.vue#L168-L184`）

## 八、待核实项与不确定性

- 无显式不确定项。
