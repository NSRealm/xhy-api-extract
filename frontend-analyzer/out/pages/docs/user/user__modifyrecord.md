# `/user/modifyrecord` — 会员管理 > 修改记录

- **`pageId`**：`user__modifyrecord` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/modifyrecord/modifyRecord.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1525-L1533`

## 一、页面概览

该页面为「会员管理 / 修改记录」隐藏子页（`/user/modifyrecord`），静态配置 `meta.hidden: true` 不展示在左侧菜单，路由直达仅要求已登录态且不按后端菜单路径拦截。页面兼容「会员修改记录」与「从业人员修改记录」两种模式：根据路由 query 的 `id`（`memberId`）或 `practitionerId` 分别调用 `GET /admin/modifyLog/memberModifyLogs` 或 `GET /admin/practitioner/modifyRecords` 拉取分页变更日志，支持分页查询、点击行「详情」拉取字段变更明细弹窗（`GET /admin/modifyLog/logDetailList`）并即时标记已读红点，以及关闭页签返回上一页。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 修改记录」（`/user/modifyrecord`），静态配置 `meta.hidden: true`，不在左侧导航栏显示，由会员列表或从业人员列表页携带 `id` 或 `practitionerId` 跳转进入。
- **URL 参数**：`query.id`：目标会员 ID（赋值给 `memberId`），存在时优先走会员修改记录模式（调用 `modifyList`）。；`query.practitionerId`：目标从业人员 ID，在未传 `query.id` 时生效，走从业人员修改记录模式（调用 `getPractitionerModifyRecords`）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/modifyrecord`） · 静态隐藏：`True`
- 静态路由已显式配置 `meta.hidden: true`，同时受 `getAddRoute` 对后端 `res.path` 的匹配逻辑控制，默认不在左侧导航菜单中展示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部栏中的职务与姓名文案 `{{ showJobName(jobName) }}：{{ username }}` 仅在 `v-if="!practitionerId"` 成立（会员修改记录模式）时显示。
- 表格操作列中的「详情」按钮仅在 `v-if="scope.row.hasdetail != 0"` 成立时渲染。
- 「详情」按钮通过 `<el-badge :is-dot="!scope.row.readStatus">` 控制未读红点，点击查看详情成功后前端即时将 `row.readStatus` 置为 `1` 以消除红点。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口（`GET /admin/practitioner/modifyRecords`、`GET /admin/modifyLog/memberModifyLogs`、`GET /admin/modifyLog/logDetailList`）均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 存在（优先）或 `this.$route.query.practitionerId` 存在时执行；在 `requestList()` 中按 `if (this.practitionerId)` 分支调用不同接口 → 读取 `query.id` 或 `query.practitionerId` 后调用 `requestList()`：当 `this.practitionerId` 存在时调用 `getPractitionerModifyRecords`（传入 `shId`、`page`、`size`、`practitionerId`）；否则调用 `modifyList`（传入 `shId`、`page`、`size`、`memberId`）。（覆盖 `callId`: user__modifyrecord__c001__getPractitionerModifyRecords, user__modifyrecord__c002__modifyList）；结果：接口返回 `errno === 0` 时清空表格选中态，对 `content` 与 `createUser` 执行 `unescape` 解码并计算分页序号，更新 `tableData`、修改次数 `num`、`username` 与 `jobName`；异常时提示「获取修改记录失败」。 （证据：`src/views/member/memberList/modifyrecord/modifyRecord.vue#L98-L109`, `src/views/member/memberList/modifyrecord/modifyRecord.vue#L138-L204`）

## 四、用户核心交互流

### 调整分页条数或翻页查询修改记录（`paginate_modify_records`）
- **触发入口**：`底部分页器` / `@size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/member/memberList/modifyrecord/modifyRecord.vue#L57-L60`）
- **前置条件**：页面已完成初始化并持有 `memberId` 或 `practitionerId`。
  1. 条件：修改每页条数时将 `page` 重置为 1；翻页时按新页码查询，并按 `this.practitionerId` 是否存在选择对应接口 → 调用 `requestList()` 请求 `getPractitionerModifyRecords` 或 `modifyList` 拉取对应分页数据。（`callId`: user__modifyrecord__c001__getPractitionerModifyRecords, user__modifyrecord__c002__modifyList） → 结果：刷新表格修改记录列表、修改次数总数 `num` 及顶部标题信息。 （`src/views/member/memberList/modifyrecord/modifyRecord.vue#L127-L204`）

### 查看单条修改记录的字段变更前后详情（`view_modify_record_detail`）
- **触发入口**：`详情` / `@click="editDetail(scope.row, scope.$index)"`（`src/views/member/memberList/modifyrecord/modifyRecord.vue#L47-L53`）
- **前置条件**：目标行需满足 `scope.row.hasdetail != 0` 才会渲染「详情」按钮。
  1. 条件：无条件 → 调用 `editDetail(row, index)`，携带 `logId: row.id`、`shId`、`page=1`、`limit=10000` 请求 `logDetailList` 拉取该次变更的所有字段改前/改后值。（`callId`: user__modifyrecord__c003__logDetailList） → 结果：接口返回 `errno === 0` 时对 `oldValue`、`newValue` 执行 `unescape` 解码并生成序号，将当前行 `readStatus` 置为 `1` 消除未读红点，写入 `editData` 并打开「修改详情表」弹窗（`dialogVisible_edit = true`）；异常时提示「获取修改详情失败」。 （`src/views/member/memberList/modifyrecord/modifyRecord.vue#L13-L25`, `src/views/member/memberList/modifyrecord/modifyRecord.vue#L206-L240`）

### 关闭页签并返回上一页（`return_parent_page`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/member/memberList/modifyrecord/modifyRecord.vue#L9`）
  1. 条件：无条件 → 调用 `$closeTagView()` 关闭当前页签并执行 `$router.go(-1)` 返回来源页。 → 结果：当前修改记录页签关闭并回退至上一页面。 （`src/views/member/memberList/modifyrecord/modifyRecord.vue#L242-L245`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__modifyrecord__c001__getPractitionerModifyRecords` | requestList | `GET /admin/practitioner/modifyRecords` | `ec43691ec2a63d8c8e251831e65c88ee0b40802e38647628bf25416fc0396eec` | if (this.practitionerId) | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L149` |
| `user__modifyrecord__c002__modifyList` | requestList | `GET /admin/modifyLog/memberModifyLogs` | `4d96e18c61a5f261f533aaca61d364e964884576434176f21045f7707c82277a` | else of if (this.practitionerId) | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L178` |
| `user__modifyrecord__c003__logDetailList` | 详情 | `GET /admin/modifyLog/logDetailList` | `787296ca29dce61dab51a9086e92d25a06ae8ccaf8b72b78361893240e73f137` | - | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L208-L213` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__modifyrecord__c001__getPractitionerModifyRecords` | `data.list` | `list` | 是 | - | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L158` |
| `user__modifyrecord__c001__getPractitionerModifyRecords` | `data.total` | `total` | 是 | - | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L167` |
| `user__modifyrecord__c001__getPractitionerModifyRecords` | `data.username` | `username` | 是 | - | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L168` |
| `user__modifyrecord__c001__getPractitionerModifyRecords` | `data.jobName` | `jobName` | 是 | - | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L169` |
| `user__modifyrecord__c002__modifyList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L187` |
| `user__modifyrecord__c002__modifyList` | `data.total` | `total` | 是 | - | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L196` |
| `user__modifyrecord__c002__modifyList` | `data.username` | `username` | 是 | - | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L197` |
| `user__modifyrecord__c002__modifyList` | `data.jobName` | `jobName` | 是 | - | `src/views/member/memberList/modifyrecord/modifyRecord.vue#L198` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/member/memberList/modifyrecord/modifyRecord.vue#L244`）

## 七、副作用与异常边界

- **[route_navigation]** `-1`：点击「返 回」后关闭当前 TagView 并执行 `$router.go(-1)` 返回上一页。（`src/views/member/memberList/modifyrecord/modifyRecord.vue#L242-L245`）

- **边界/异常**：访问 `/user/modifyrecord` 时未传 `query.id` 也未传 `query.practitionerId`，或同时传入两者 → 两者均缺失时首屏不会调用列表查询接口，表格保持为空；若同时传入两者，`created` 中 `if (memberId) ... else if (practitionerId)` 会优先忽略 `practitionerId`，仅查询会员修改记录。（`src/views/member/memberList/modifyrecord/modifyRecord.vue#L98-L109`）
- **边界/异常**：详情弹窗内表格与主列表表格重复声明了同名 `ref="Table"` → 两个 `<el-table>` 均使用 `ref="Table"`，后挂载表格可能覆盖 `$refs.Table` 引用，从而影响 `clearSelection()` / `toggleRowSelection()` 的目标组件；此外组件声明 `name: 'archives'` 与路由 `name: 'modifyrecord'` 不一致。（`src/views/member/memberList/modifyrecord/modifyRecord.vue#L17`, `src/views/member/memberList/modifyrecord/modifyRecord.vue#L27`, `src/views/member/memberList/modifyrecord/modifyRecord.vue#L71`, `src/views/member/memberList/modifyrecord/modifyRecord.vue#L218`）
- **边界/异常**：列表或详情接口抛出网络异常或返回非 0 `errno` → 非 0 `errno` 弹出 `res.errmsg` 警告；抛出异常时由 `try/catch` 捕获并分别提示「获取修改记录失败」或「获取修改详情失败」。（`src/views/member/memberList/modifyrecord/modifyRecord.vue#L148-L202`, `src/views/member/memberList/modifyrecord/modifyRecord.vue#L207-L239`）

## 八、待核实项与不确定性

- 无显式不确定项。
