# `/activitySet/resolveResList` — 活动管理 > 表决答卷

- **`pageId`**：`activitySet__resolveResList` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/resolve/resolveResList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2302-L2309`

## 一、页面概览

该页面为「活动管理 / 表决答卷」明细管理页（`/activitySet/resolveResList`），左侧菜单显隐由后端 `res.path` 动态控制，路由直达仅要求登录态且不按 `res.path` 拦截。首屏根据 `query.id` 拉取表决事项详情（`GET /admin/vote/{*}/detail`，手写签名配置缺失时追加查询 `GET /admin/vote/groupDetail`）及分页表决人记录（`GET /admin/vote/voteUserList`），支持按表决结果与会员名称筛选、点击表决人打开用户详情抽屉、导出答卷至导出任务列表（`GET /admin/vote/export` -> `/dashboard/exportTaskList`），以及在未结束状态下删除单条表决结果（`GET /admin/vote/{*}/deleteVoteUser`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 表决答卷」（`/activitySet/resolveResList`），当后端返回的菜单路径包含 `/activitySet/resolveResList` 时在左侧导航可见；常规业务从「表决事项」（`/activitySet/voteMatters`）点击行内「答卷」携带 `id`、`title`、`status` 进入。
- **URL 参数**：`id`（query）：表决事项 ID，作为 `voteId` 与路径参数使用；缺失时 `created` 直接 `return`，不发起接口请求。；`status`（query）：表决状态（`0`=未发送、`1`=未表决、`2`=已通过、`-1`=未通过）；当 `status * 1 === 2 || status * 1 === -1` 时置 `disabled = true`，禁止删除答卷。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/resolveResList`） · 静态隐藏：`False`
- 静态路由未设置 `meta.hidden`，由 `getAddRoute` 根据后端返回的 `res.path` 是否包含 `/activitySet/resolveResList` 动态决定左侧菜单显隐。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫及 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按 `res.path` 拦截 URL 直达，仅按 `whiteList`/登录态/`meta.adminPerm`/`proRouter` 控制，已登录管理员可直接访问该路由。

### 2.3 页内控件门控（`uiElementGuards`）
- 「签名图片」列仅在 `v-if="showSignPicColumn"`（`resolveHandSigned || list.some(item => !!item.signPic)`）成立时渲染，行内仅在 `v-if="signPic"` 时显示可点击大图预览的缩略图。
- 「表决结果」列按数值分支渲染：`v-if="voteStatus*1 === 1"` 显示绿色「赞成」，`v-else-if="voteStatus*1 === 2"` 显示红色「反对」，`v-else-if="voteStatus*1 === 3"` 显示橙色「弃权」。
- 操作列的「删除」按钮仅在 `v-if="!disabled"`（即 `status * 1 !== 2 && status * 1 !== -1`）时渲染。
- 表决人列仅在 `row.userId` 存在时附加 `xhy-link-o` 链接样式并在点击时触发 `drawerOpen`。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 5 个后端接口均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 封装自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 `this.$route.query.id` 存在时（`if (!id) return`） → 解析 `id` 与 `status` 计算只读开关 `disabled = status * 1 === 2 || status * 1 === -1`，并调用 `getResolveDetail()` 请求表决事项详情（`GET /admin/vote/{*}/detail`）。（覆盖 `callId`: activitySet__resolveResList__c002__getResolveDetail）；结果：若 `res.errno === 0`，回填 `title` 与 `resolveHandSigned = !!data.handSigned`。 （证据：`src/views/activity/resolve/resolveResList.vue#L116-L125`, `src/views/activity/resolve/resolveResList.vue#L155-L162`）
2. **[created]** 条件：仅在 `getResolveDetail` 返回 `res.errno === 0` 且 `!this.resolveHandSigned && data.groupId` 成立时 → 在 `getResolveDetail()` 内部追加调用 `voteGroupDetail`（`GET /admin/vote/groupDetail`）查询所属分组的手写签名开关。（覆盖 `callId`: activitySet__resolveResList__c003__voteGroupDetail）；结果：若 `groupRes.errno === 0`，以分组的 `handSigned` 更新 `resolveHandSigned`，从而决定是否展示「签名图片」列。 （证据：`src/views/activity/resolve/resolveResList.vue#L162-L174`）
3. **[created]** 条件：仅在 `this.$route.query.id` 存在时 → 与 `getResolveDetail()` 并行执行 `getResolveUserListRequest()`，携带 `shId`、`page=1`、`size=10`、`voteId`、`memberName`、`voteStatus` 调用 `getResolveUserList` 获取首屏表决答卷分页数据。（覆盖 `callId`: activitySet__resolveResList__c001__getResolveUserList）；结果：若 `res.errno === 0`，更新表格 `list` 与顶部总数 `total`；非 0 时弹出 `res.errmsg` 警告。 （证据：`src/views/activity/resolve/resolveResList.vue#L126`, `src/views/activity/resolve/resolveResList.vue#L137-L152`）

## 四、用户核心交互流

### 按表决结果筛选、会员名称搜索与分页查看答卷（`filter_search_and_paginate_votes`）
- **触发入口**：`表决结果下拉框 / 搜索会员名称输入框 / 底部分页器` / `@change="handleSearch" / @clear="handleSearch" / @keyup.enter.native="handleSearch" / @size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/activity/resolve/resolveResList.vue#L6-L26`, `src/views/activity/resolve/resolveResList.vue#L81-L85`）
- **前置条件**：筛选下拉支持 `''`（全部）、`'1'`（通过）、`'2'`（反对）、`'3'`（弃权）；会员名称支持回车搜索与清空重查。
  1. 条件：筛选条件变化、清空/回车搜索、调整每页条数或切换页码时 → `handleSearch` 与 `handleSizeChange` 先将 `page` 重置为 1，随后调用 `getResolveUserListRequest()` 请求 `getResolveUserList`。（`callId`: activitySet__resolveResList__c001__getResolveUserList） → 结果：刷新答卷表格与总数统计。 （`src/views/activity/resolve/resolveResList.vue#L137-L152`, `src/views/activity/resolve/resolveResList.vue#L191-L198`, `src/views/activity/resolve/resolveResList.vue#L213-L216`）

### 导出表决答卷并跳转导出任务列表（`export_vote_responses`）
- **触发入口**：`导出` / `@click="exportExcel()"`（`src/views/activity/resolve/resolveResList.vue#L27`）
- **前置条件**：存在有效 `this.id`，且用户在 `$confirm('您确定要导出表决事项吗?')` 弹窗中点击确认。
  1. 条件：确认导出弹窗后 → 调用 `voteExport({ shId, voteId: this.id, exportTitle: this.title })` 提交异步导出任务。（`callId`: activitySet__resolveResList__c004__voteExport） → 结果：若 `res.errno !== 0` 则弹出警告提示；成功时进入下一步路由跳转。 （`src/views/activity/resolve/resolveResList.vue#L176-L184`）
  2. 条件：仅在 `voteExport` 返回 `res.errno === 0` 时 → 调用 `this.$router.push({ path: '/dashboard/exportTaskList', query: {} })` 跳转至导出任务列表页。 → 结果：页面导航至导出任务中心以便下载生成的导出文件。 （`src/views/activity/resolve/resolveResList.vue#L185-L189`）

### 删除单条表决答卷记录（`delete_vote_response`）
- **触发入口**：`删除` / `@click.stop="del(row)"`（`src/views/activity/resolve/resolveResList.vue#L74-L78`）
- **前置条件**：`!disabled` 成立（表决未处于已通过 `status === 2` 或未通过 `status === -1` 状态），且通过不可恢复二次确认弹窗。
  1. 条件：用户确认 `$confirm` 删除提示后 → 调用 `deleteVoteUser(row.id)` 删除指定表决人答卷。（`callId`: activitySet__resolveResList__c005__deleteVoteUser） → 结果：根据 `res.errno === 0` 展示成功或警告提示；成功时调用 `delUpdatePage` 修正当前页码（避免末页删空留白）并重新拉取列表。 （`src/views/activity/resolve/resolveResList.vue#L201-L211`）
  2. 条件：仅在 `deleteVoteUser` 返回 `res.errno === 0` 时 → 调用 `getResolveUserListRequest()` 刷新列表。（`callId`: activitySet__resolveResList__c001__getResolveUserList） → 结果：表格与总数同步更新。 （`src/views/activity/resolve/resolveResList.vue#L207-L210`）

### 打开表决人详情抽屉或返回上一页（`view_voter_profile_or_return`）
- **触发入口**：`表决人姓名/手机号 / 返 回` / `@click="row.userId && drawerOpen({type:'toUser',idObj:{userId: row.userId}})" / @click="returnBack()"`（`src/views/activity/resolve/resolveResList.vue#L28`, `src/views/activity/resolve/resolveResList.vue#L41-L48`, `src/views/activity/resolve/resolveResList.vue#L87`）
- **前置条件**：打开用户抽屉要求 `row.userId` 存在。
  1. 条件：点击含 `userId` 的表决人单元格时 → 调用 `drawerOpen({ type: 'toUser', idObj: { userId: row.userId } })` 打开页面内挂载的 `user-drawer`。 → 结果：展开对应表决人的用户资料侧边抽屉。 （`src/views/activity/resolve/resolveResList.vue#L43`, `src/views/activity/resolve/resolveResList.vue#L87`）
  2. 条件：点击「返 回」按钮时 → 执行 `src/common/mixin.js` 中的 `returnBack()` 关闭页签并回退历史记录。 → 结果：返回来源页面。 （`src/views/activity/resolve/resolveResList.vue#L28`, `src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__resolveResList__c001__getResolveUserList` | getResolveUserListRequest | `GET /admin/vote/voteUserList` | `afabefc84c477863c1dba1ff544c473a094c36b52cebdecddabc1af3a508d4fe` | - | `src/views/activity/resolve/resolveResList.vue#L146` |
| `activitySet__resolveResList__c002__getResolveDetail` | 初始化/加载 | `GET /admin/vote/{*}/detail` | `03f92cd4d80d93a0d6c1a0cdc15c6d75dbdff5091a7977b46763f886165ff540` | - | `src/views/activity/resolve/resolveResList.vue#L157` |
| `activitySet__resolveResList__c003__voteGroupDetail` | 初始化/加载 | `GET /admin/vote/groupDetail` | `0d36c9727215b110db9ec5cdda9195767c32a613d05a10c6addbdfc96b697308` | - | `src/views/activity/resolve/resolveResList.vue#L164-L167` |
| `activitySet__resolveResList__c004__voteExport` | 导出 | `GET /admin/vote/export` | `39107634aedb9c31b261efb9928b4db087e93041264099c307a8664340dcdde4` | if (!this.id) return; | `src/views/activity/resolve/resolveResList.vue#L183` |
| `activitySet__resolveResList__c005__deleteVoteUser` | 删除 | `GET /admin/vote/{*}/deleteVoteUser` | `be5fe445b6e16afa1788bb0b3c63c6355807a26f1f55a0ca115f5a11168c59f9` | - | `src/views/activity/resolve/resolveResList.vue#L204` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__resolveResList__c001__getResolveUserList` | `data.list` | `list` | 是 | - | `src/views/activity/resolve/resolveResList.vue#L150` |
| `activitySet__resolveResList__c001__getResolveUserList` | `data.total` | `total` | 是 | - | `src/views/activity/resolve/resolveResList.vue#L151` |
| `activitySet__resolveResList__c002__getResolveDetail` | `data.title` | `title` | 是 | - | `src/views/activity/resolve/resolveResList.vue#L160` |
| `activitySet__resolveResList__c002__getResolveDetail` | `data.handSigned` | `handSigned` | 是 | - | `src/views/activity/resolve/resolveResList.vue#L161` |
| `activitySet__resolveResList__c002__getResolveDetail` | `data.groupId` | `groupId` | 是 | - | `src/views/activity/resolve/resolveResList.vue#L162` |
| `activitySet__resolveResList__c002__getResolveDetail` | `data.groupId` | `groupId` | 是 | - | `src/views/activity/resolve/resolveResList.vue#L166` |
| `activitySet__resolveResList__c003__voteGroupDetail` | `data.handSigned` | `handSigned` | 是 | - | `src/views/activity/resolve/resolveResList.vue#L169` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/activity/resolve/resolveResList.vue#L185-L188`）

## 七、副作用与异常边界

- **[api_mutation]** `GET /admin/vote/{*}/deleteVoteUser`：确认删除后按答卷记录 ID 删除该条表决结果（不可恢复）。（`src/views/activity/resolve/resolveResList.vue#L201-L211`）
- **[file_export]** `GET /admin/vote/export`：提交表决答卷异步导出任务。（`src/views/activity/resolve/resolveResList.vue#L176-L184`）
- **[route_navigation]** `constant__dashboard__exportTaskList`：导出提交成功后跳转至 `/dashboard/exportTaskList` 查看与下载导出任务。（`src/views/activity/resolve/resolveResList.vue#L185-L188`）
- **[shared_component_open]** `user-drawer`：点击存在 `userId` 的表决人单元格打开用户详情抽屉。（`src/views/activity/resolve/resolveResList.vue#L43`, `src/views/activity/resolve/resolveResList.vue#L87`）

- **边界/异常**：路由缺少 `query.id` → `created()` 直接 `return`，既不请求表决详情也不请求答卷列表；点击「导出」同样在 `if (!this.id) return` 处静默返回。（`src/views/activity/resolve/resolveResList.vue#L118-L119`, `src/views/activity/resolve/resolveResList.vue#L177`）
- **边界/异常**：用户取消导出确认弹窗或取消删除确认弹窗 → `exportExcel()` 与 `del()` 直接 `await this.$confirm(...)` 且未包裹 `try/catch`，取消时会产生未捕获的 `'cancel'` Promise rejection，不发起后续接口调用。（`src/views/activity/resolve/resolveResList.vue#L179-L181`, `src/views/activity/resolve/resolveResList.vue#L202`）
- **边界/异常**：`getResolveDetail` 或 `voteGroupDetail` 抛出异常 → `catch` 块记录错误日志但不中断页面，签名列可依据列表数据中是否存在 `item.signPic` 兜底显示。（`src/views/activity/resolve/resolveResList.vue#L130-L132`, `src/views/activity/resolve/resolveResList.vue#L171-L173`）

## 八、待核实项与不确定性

- 无显式不确定项。
