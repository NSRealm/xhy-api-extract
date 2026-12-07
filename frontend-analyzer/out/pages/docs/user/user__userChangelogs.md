# `/user/userChangelogs` — 会员管理 > 用户更新日志

- **`pageId`**：`user__userChangelogs` · **菜单域**：`user` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/memberList/modifyrecord/userChangelogs.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1594-L1602`

## 一、页面概览

该页面为「会员管理 / 用户更新日志」（`/user/userChangelogs`），静态路由标记 `meta.hidden: true` 不在左侧导航展示，路由守卫不按后端菜单 `res.path` 拦截 URL 直达且无超管级别拦截。首屏按卡片流分页拉取用户资料未读修改记录（`GET /admin/modifyLog/userModifyLogs`，固定 `readStatus=0`、默认每页 9 条），支持按用户名关键词搜索、分页浏览、点击用户名打开用户详情抽屉（`UserDrawer`）以及点击「返 回」关闭当前标签并返回上一页；脚本中同时保留了旧版表格模式下的修改明细查询（`GET /admin/modifyLog/logDetailList`）与批量标为已读（`POST /admin/modifyLog/batchRead`）方法。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「会员管理 / 用户更新日志」（`/user/userChangelogs`），属于静态隐藏子页，通常由会员列表或工作台提醒入口跳转进入。
- **URL 参数**：本页面未读取路由 `query` 或 `params` 参数。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/user/userChangelogs`） · 静态隐藏：`True`
- 静态路由设置了 `meta.hidden: true`，无论后端 `res.path` 是否包含 `/user/userChangelogs`，均不会在左侧导航菜单显示。
- 无 `permission.js` 硬编码隐藏覆盖，未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 拦截 URL 直达，已登录管理员可直接通过 URL 访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 日志卡片中的用户名文本在 `!isIdEmpty(item.userId)` 成立时动态附加高亮可点击样式类 `xhy-link-o`，并在存在 `item.companyName` 时拼接括号单位名称。
- 字段名、改前值、改后值均通过 `renderValue(...)` 转换后以 `v-html` 渲染。
- 分页器覆盖了 `commonMixins` 默认的 `pageSizeArrayMixin`，提供 `[9, 18, 27, 36]` 四档每页卡片数量。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 3 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 执行 `requestList()`，置 `tableLoading = true`，携带 `shId`、`page=1`、`size=9`、`readStatus=0`（以及非空时的 `keyword`）调用 `userModifyLogs` 拉取用户更新日志列表。（覆盖 `callId`: user__userChangelogs__c001__userModifyLogs）；结果：若 `res.errno === 0`，为每条日志计算分页序号并对 `content`、`createUser` 执行 `unescape` 解码，更新卡片列表 `tableData`、总数 `num`（`res.total * 1 || 0`）并关闭 `tableLoading`。 （证据：`src/views/member/memberList/modifyrecord/userChangelogs.vue#L68-L70`, `src/views/member/memberList/modifyrecord/userChangelogs.vue#L82-L106`）

## 四、用户核心交互流

### 按用户名搜索与分页浏览用户更新日志（`search_and_paginate_changelogs`）
- **触发入口**：`用户名搜索输入框 / 搜索按钮 / 清空图标 / 底部分页器` / `@keyup.enter.native="handleSearch" / @click="handleSearch" / @clear="handleClear" / @size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L8-L9`, `src/views/member/memberList/modifyrecord/userChangelogs.vue#L23-L26`）
- **前置条件**：无前置条件；`readStatus` 固定为 `0`。
  1. 条件：执行搜索、清空关键词、修改每页条数（先将 `page` 重置为 1）或翻页时 → 调用 `requestList()`，当 `searchUsername` 非空时附加 `keyword` 参数请求 `userModifyLogs`。（`callId`: user__userChangelogs__c001__userModifyLogs） → 结果：刷新卡片流展示的更新记录与更新数量统计。 （`src/views/member/memberList/modifyrecord/userChangelogs.vue#L72-L106`, `src/views/member/memberList/modifyrecord/userChangelogs.vue#L170-L177`）

### 点击日志卡片用户名打开用户详情抽屉（`open_user_drawer_from_card`）
- **触发入口**：`日志卡片中的用户名链接` / `@click="drawerOpen({type:'toUser',idObj:{userId: item.userId}})"`（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L15`, `src/views/member/memberList/modifyrecord/userChangelogs.vue#L27`）
- **前置条件**：`item.userId` 非空（`commonMixins.drawerOpen` 内部会校验 `isIdEmpty(idObj.userId)`）。
  1. 条件：仅在 `!isIdEmpty(item.userId)` 成立时 → 调用混入 `commonMixins.js` 的 `drawerOpen`，在 `$nextTick` 中调用 `this.$refs.userDrawer.openDrawer({ userId: item.userId })`。 → 结果：打开右侧用户详情抽屉查看对应用户档案。 （`src/views/member/memberList/modifyrecord/userChangelogs.vue#L15`, `src/views/member/memberList/modifyrecord/userChangelogs.vue#L27`, `src/common/mixins/commonMixins.js#L38-L59`）

### 关闭当前标签并返回上一页（`return_parent_page`）
- **触发入口**：`返 回` / `@click="returnParentPage"`（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L10`）
- **前置条件**：无前置条件。
  1. 条件：点击「返 回」按钮时 → 执行 `returnParentPage()`，调用 `this.$closeTagView()` 关闭当前顶部标签并执行 `this.$router.go(-1)`。 → 结果：返回进入本页前的上游页面。 （`src/views/member/memberList/modifyrecord/userChangelogs.vue#L132-L135`）

### 遗留逻辑：查询单条修改明细与批量标记已读（`legacy_view_detail_and_batch_read`）
- **触发入口**：`脚本遗留方法（当前卡片模板未绑定入口）` / `editDetail(row, index) / batchRead()`（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L108-L131`, `src/views/member/memberList/modifyrecord/userChangelogs.vue#L136-L160`）
- **前置条件**：`batchRead()` 要求已勾选 `selectedRow` 且提取到的未读 `logIds` 非空，并经 `$confirm` 确认。
  1. 条件：调用 `editDetail(row)` 时 → 通过 `$http.get('/modifyLog/logDetailList')` 携带 `logId`、`shId`、`page=1`、`size=10000` 拉取字段修改明细并 `unescape` 解码 `oldValue`/`newValue`，同时取消该行勾选、打开 `dialogVisible_edit` 并调用 `requestList()` 刷新。（`callId`: user__userChangelogs__c002__logDetailList, user__userChangelogs__c001__userModifyLogs） → 结果：填充 `editData` 并刷新日志列表。 （`src/views/member/memberList/modifyrecord/userChangelogs.vue#L108-L131`）
  2. 条件：调用 `batchRead()`、校验 `selectedRow` 与 `ids` 非空并在 `$confirm` 弹窗确认后 → 调用 `userLogBatchRead({ logIds: ids, shId })` 批量将选中的修改记录标记为已读，成功后清空表格勾选与 `selectedRow` 并调用 `requestList()` 刷新。（`callId`: user__userChangelogs__c003__userLogBatchRead, user__userChangelogs__c001__userModifyLogs） → 结果：已读记录从当前未读列表中移除并刷新总数。 （`src/views/member/memberList/modifyrecord/userChangelogs.vue#L136-L160`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `user__userChangelogs__c001__userModifyLogs` | requestList | `GET /admin/modifyLog/userModifyLogs` | `6590888deaf4a76b6364f7362e04aa65175fe539d10bf244d87efa14e109af34` | - | `src/views/member/memberList/modifyrecord/userChangelogs.vue#L92` |
| `user__userChangelogs__c002__logDetailList` | editDetail | `GET /admin/modifyLog/logDetailList` | `787296ca29dce61dab51a9086e92d25a06ae8ccaf8b72b78361893240e73f137` | - | `src/views/member/memberList/modifyrecord/userChangelogs.vue#L109-L114` |
| `user__userChangelogs__c003__userLogBatchRead` | batchRead | `POST /admin/modifyLog/batchRead` | `375f44af6f21820b316888d0467aef195b8c449d7b54f2ad16cb3a08b678c5f3` | if (this.selectedRow && this.selectedRow.length === 0) return this.$message.warning('请选择未读的修改记录') ; if (ids.length === 0) return this.$message.warning('没有未读的修改记录') | `src/views/member/memberList/modifyrecord/userChangelogs.vue#L147-L150` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `user__userChangelogs__c001__userModifyLogs` | `data.list` | `list` | 是 | - | `src/views/member/memberList/modifyrecord/userChangelogs.vue#L95` |
| `user__userChangelogs__c001__userModifyLogs` | `data.total` | `total` | 是 | - | `src/views/member/memberList/modifyrecord/userChangelogs.vue#L104` |
| `user__userChangelogs__c002__logDetailList` | `data.list` | `list` | 是 | - | `src/views/member/memberList/modifyrecord/userChangelogs.vue#L118` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`candidate`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/member/memberList/modifyrecord/userChangelogs.vue#L134`）

## 七、副作用与异常边界

- **[shared_component_open]** `UserDrawer`：点击日志卡片中的用户名时通过 `commonMixins.drawerOpen` 打开用户详情抽屉。（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L15`, `src/views/member/memberList/modifyrecord/userChangelogs.vue#L27`, `src/common/mixins/commonMixins.js#L38-L59`）
- **[route_navigation]** `router.go(-1)`：点击「返 回」关闭当前标签页并回退上一路由。（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L132-L135`）
- **[api_mutation]** `POST /admin/modifyLog/batchRead`：遗留方法 `batchRead` 将选中的未读用户修改记录批量标记为已读。（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L147-L157`）

- **边界/异常**：页面已改为卡片流展示，但脚本保留了旧版表格交互方法与注册组件 → `editDetail`（`GET /admin/modifyLog/logDetailList`）、`batchRead`（`POST /admin/modifyLog/batchRead`）、`handleSelectionChange` 及注册的 `XhyTable` 组件在当前模板中均无绑定触发入口，用户仅能浏览未读卡片日志与搜索翻页。（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L13-L22`, `src/views/member/memberList/modifyrecord/userChangelogs.vue#L43`, `src/views/member/memberList/modifyrecord/userChangelogs.vue#L108-L168`）
- **边界/异常**：`userModifyLogs` 返回 `res.errno !== 0` → `requestList()` 弹出警告并提前 `return`，未重置 `this.tableLoading = false`（虽然当前模板未绑定 `v-loading="tableLoading"`）。（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L90-L105`）
- **边界/异常**：日志卡片中 `item.userId` 为空时点击用户名 → `drawerOpen` 内 `if (type === 'toUser' && isIdEmpty(idObj.userId)) return` 直接拦截，不打开用户抽屉。（`src/views/member/memberList/modifyrecord/userChangelogs.vue#L15`, `src/common/mixins/commonMixins.js#L39`）

## 八、待核实项与不确定性

- 无显式不确定项。
