# `/activitySet/setUsers` — 活动管理 > 设置用户

- **`pageId`**：`activitySet__setUsers` · **菜单域**：`activitySet` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activity/dataReport/setUsers.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2207-L2215`

## 一、页面概览

该页面为「活动管理 / 设置用户」数据上报白名单用户管理页（`/activitySet/setUsers`），静态路由配置 `meta.hidden: true` 在左侧导航隐藏，路由守卫不拦截已登录管理员 URL 直达。首屏按 `query.id` 分页拉取指定问卷/数据上报的授权用户列表（`GET /admin/questionnaire/questionnaireUserList`），支持通过内嵌共享组件 `search-user` 检索并添加上报用户（`POST /admin/questionnaire/addQuestionnaireUser`）、切换单行「允许上报」开关或弹窗编辑备注（两处均调用 `GET /admin/questionnaire/updateQuestionnaireUser`），以及二次确认后删除用户（`POST /admin/questionnaire/removeQuestionnaireUser`）。

## 二、四层权限与入口约束

- **访问入口**：位于动态路由 `asyncRouterMap` 的「活动管理 / 设置用户」（`/activitySet/setUsers`），静态路由在左侧菜单隐藏，通常由数据上报（问卷）管理列表页携带 `?id=<问卷/上报ID>` 跳转进入。
- **URL 参数**：`query.id`：目标问卷/数据上报 ID（直接作为 `questionnaireId` 传给列表查询、添加用户、切换允许上报开关与更新备注 4 个接口）。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/activitySet/setUsers`） · 静态隐藏：`True`
- 静态路由已声明 `meta.hidden: true`，同时受 `getAddRoute` 按后端 `res.path` 匹配处理，默认不在左侧导航栏显示。
- 不存在 `permission.js` 硬编码隐藏覆盖，也未设置菜单级 `adminPerm`。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在免登录白名单 `whiteList` 内，进入前必须处于已登录态，未登录会重定向至 `/login`。
- 未配置 `meta.adminPerm` 守卫与 `proRouter` 裁剪门禁；路由守卫 `beforeEach` 不按后端菜单 `res.path` 或 `meta.hidden` 拦截 URL 直达，已登录管理员可直接访问。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面顶部始终展示「添加用户」按钮，表格每行展示「允许上报」开关、备注编辑图标按钮与「删除」按钮，无按钮权限指令或条件隐藏门禁。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联的 4 个后端路由（对应 5 个前端调用点）均位于 `xhy-api` 服务，统一经 Spring Security `AuthenticationFilter` 与 `TokenAuthenticationManager` 校验 Bearer Token 身份；请求由全局 Axios 自动注入 `shId` / `branchId` 与 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 `getList()` 开启表格 loading，携带 `shId`、`questionnaireId: $route.query.id`、`page=1`、`size=10` 请求 `questionnaireUserList` 拉取当前数据上报已配置的用户分页列表。（覆盖 `callId`: activitySet__setUsers__c001__questionnaireUserList）；结果：成功时写入 `tableData = res.data.list` 与 `total = res.data.count`；在 `finally` 中关闭 `tableLoading`。 （证据：`src/views/activity/dataReport/setUsers.vue#L107-L128`）

## 四、用户核心交互流

### 分页浏览数据上报用户列表（`paginate_users`）
- **触发入口**：`底部分页器` / `@size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/activity/dataReport/setUsers.vue#L40-L48`）
  1. 条件：调整每页条数时重置 `page = 1`；切换页码时更新 `page` → 调用 `getList()` 重新请求 `questionnaireUserList`。（`callId`: activitySet__setUsers__c001__questionnaireUserList） → 结果：刷新当前页用户数据与总条数。 （`src/views/activity/dataReport/setUsers.vue#L112-L128`, `src/views/activity/dataReport/setUsers.vue#L168-L177`）

### 搜索并添加允许上报用户（`add_report_user`）
- **触发入口**：`添加用户 -> 弹窗「确 定」` / `@click="setUserDialog = true" -> @click="handleAdd"`（`src/views/activity/dataReport/setUsers.vue#L4`, `src/views/activity/dataReport/setUsers.vue#L50-L65`）
- **前置条件**：必须在弹窗内的共享组件 `search-user` 中选中目标用户（`selectedUserId` 非空），否则提示「请选择用户」。
  1. 条件：点击「添加用户」打开弹窗后 → 在弹窗内通过共享组件 `search-user`（`comp__components__util__searchUser`）远程检索并绑定 `selectedUserId`。 → 结果：选定待添加的用户 ID。 （`src/views/activity/dataReport/setUsers.vue#L50-L60`）
  2. 条件：点击「确 定」且 `selectedUserId` 非空时 → 调用 `addQuestionnaireUser({ shId, questionnaireId: $route.query.id, userId: selectedUserId })` 添加上报用户。（`callId`: activitySet__setUsers__c002__addQuestionnaireUser） → 结果：`errno === 0` 时提示「添加成功」、关闭弹窗并清空 `selectedUserId`。 （`src/views/activity/dataReport/setUsers.vue#L130-L147`）
  3. 条件：仅在 `addQuestionnaireUser` 返回 `res.errno === 0` 时 → 调用 `getList()` 刷新用户列表。（`callId`: activitySet__setUsers__c001__questionnaireUserList） → 结果：列表同步展示新添加的上报用户。 （`src/views/activity/dataReport/setUsers.vue#L141-L146`）

### 切换单行用户「允许上报」开关（`toggle_user_enable_status`）
- **触发入口**：`允许上报开关` / `@change="(val) => handleEnableChange(scope.row, val)"`（`src/views/activity/dataReport/setUsers.vue#L15-L22`）
  1. 条件：无条件 → 调用 `updateQuestionnaireUser({ shId, questionnaireId: $route.query.id, userId: row.userId, enable: val, remark: row.remark || '' })` 更新该用户的允许上报状态。（`callId`: activitySet__setUsers__c004__updateQuestionnaireUser） → 结果：`errno === 0` 时提示「更新成功」；业务失败或请求抛错时自动将 `row.enable` 回滚为 `!val` 并弹出错误提示。 （`src/views/activity/dataReport/setUsers.vue#L179-L199`）

### 弹窗编辑用户备注（`edit_user_remark`）
- **触发入口**：`备注列编辑图标 -> 弹窗「确定」` / `@click.stop="updateRemark(scope.row)" -> @click="confirmRemark"`（`src/views/activity/dataReport/setUsers.vue#L23-L32`, `src/views/activity/dataReport/setUsers.vue#L67-L79`）
- **前置条件**：`currentRow.userId` 非空（为空时 `confirmRemark` 直接返回）。
  1. 条件：点击行内备注编辑按钮时 → 缓存当前行至 `currentRow`，回填 `remarkEdit = row.remark || ''` 并打开「编辑备注」弹窗（最多 50 字）。 → 结果：打开备注编辑弹窗。 （`src/views/activity/dataReport/setUsers.vue#L67-L74`, `src/views/activity/dataReport/setUsers.vue#L201-L205`）
  2. 条件：点击弹窗「确定」且 `currentRow.userId` 非空时 → 调用 `updateQuestionnaireUser({ shId, questionnaireId: $route.query.id, userId: currentRow.userId, enable: currentRow.enable, remark: remarkEdit || '' })` 保存备注。（`callId`: activitySet__setUsers__c005__updateQuestionnaireUser） → 结果：成功时提示「更新成功」并关闭弹窗；失败或异常时弹出警告/错误提示。 （`src/views/activity/dataReport/setUsers.vue#L207-L228`）
  3. 条件：仅在 `updateQuestionnaireUser` 返回 `res.errno === 0` 时 → 调用 `getList()` 刷新用户列表。（`callId`: activitySet__setUsers__c001__questionnaireUserList） → 结果：列表同步展示更新后的备注文本。 （`src/views/activity/dataReport/setUsers.vue#L218-L221`）

### 移除指定上报用户（`delete_report_user`）
- **触发入口**：`删除` / `@click="handleDelete(scope.row)"`（`src/views/activity/dataReport/setUsers.vue#L35`）
- **前置条件**：需通过 `$confirm('确认删除该用户?')` 二次确认。
  1. 条件：用户确认删除弹窗后 → 调用 `removeQuestionnaireUser({ id: row.id })` 移除该条用户授权记录。（`callId`: activitySet__setUsers__c003__removeQuestionnaireUser） → 结果：`errno === 0` 时提示「删除成功」；用户取消弹窗时在 `catch` 中静默中止。 （`src/views/activity/dataReport/setUsers.vue#L149-L166`）
  2. 条件：仅在 `removeQuestionnaireUser` 返回 `res.errno === 0` 时 → 重新调用 `getList()` 刷新用户表格。（`callId`: activitySet__setUsers__c001__questionnaireUserList） → 结果：已移除用户从列表中消失。 （`src/views/activity/dataReport/setUsers.vue#L159-L162`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `activitySet__setUsers__c001__questionnaireUserList` | 初始化/加载 | `GET /admin/questionnaire/questionnaireUserList` | `1ab722e4016fadfd27f6d74b654030b4d7c710359462d5551945c91c910c0630` | - | `src/views/activity/dataReport/setUsers.vue#L115-L120` |
| `activitySet__setUsers__c002__addQuestionnaireUser` | 确 定 | `POST /admin/questionnaire/addQuestionnaireUser` | `67581729bf31671339c98363a914603f346bd50be9b2bcaf467f6f47dd29f179` | if (!this.selectedUserId) { return this.$message.warning('请选择用户') } | `src/views/activity/dataReport/setUsers.vue#L135-L139` |
| `activitySet__setUsers__c003__removeQuestionnaireUser` | 删除 | `POST /admin/questionnaire/removeQuestionnaireUser` | `df91a59037f7025e2c837176688b2ee85170b62460c23ad0e4686532a92d79f2` | - | `src/views/activity/dataReport/setUsers.vue#L155-L157` |
| `activitySet__setUsers__c004__updateQuestionnaireUser` | handleEnableChange | `GET /admin/questionnaire/updateQuestionnaireUser` | `5af19a1f003a5848a6b1129bb2fd1db1c931e3407e1ddb19d4f14c1071efcd61` | - | `src/views/activity/dataReport/setUsers.vue#L181-L187` |
| `activitySet__setUsers__c005__updateQuestionnaireUser` | 确定 | `GET /admin/questionnaire/updateQuestionnaireUser` | `5af19a1f003a5848a6b1129bb2fd1db1c931e3407e1ddb19d4f14c1071efcd61` | if (!this.currentRow.userId) return; | `src/views/activity/dataReport/setUsers.vue#L210-L216` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `activitySet__setUsers__c001__questionnaireUserList` | `data.list` | `list` | 是 | - | `src/views/activity/dataReport/setUsers.vue#L122` |
| `activitySet__setUsers__c001__questionnaireUserList` | `data.count` | `count` | 是 | - | `src/views/activity/dataReport/setUsers.vue#L123` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__util__searchUser`（`src/components/util/searchUser.vue`，确定性：`conditional`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/questionnaire/addQuestionnaireUser`：向当前数据上报（问卷）新增一名允许上报用户。（`src/views/activity/dataReport/setUsers.vue#L135-L146`）
- **[api_mutation]** `GET /admin/questionnaire/updateQuestionnaireUser`：通过 GET 请求修改指定用户的允许上报状态 `enable` 或备注 `remark`。（`src/views/activity/dataReport/setUsers.vue#L181-L194`, `src/views/activity/dataReport/setUsers.vue#L210-L224`）
- **[api_mutation]** `POST /admin/questionnaire/removeQuestionnaireUser`：删除指定的数据上报授权用户记录。（`src/views/activity/dataReport/setUsers.vue#L155-L162`）
- **[shared_component_open]** `comp__components__util__searchUser`：在「添加用户」弹窗内挂载 `search-user` 共享组件供远程搜索选择用户。（`src/views/activity/dataReport/setUsers.vue#L50-L60`）

- **边界/异常**：`addQuestionnaireUser` 或 `removeQuestionnaireUser` 返回 `res.errno !== 0` → 页面仅处理了 `if (res.errno === 0)` 成功分支，业务失败时未弹出 `res.errmsg` 警告提示，且「添加用户」弹窗不会关闭。（`src/views/activity/dataReport/setUsers.vue#L135-L146`, `src/views/activity/dataReport/setUsers.vue#L155-L162`）
- **边界/异常**：切换「允许上报」开关时接口失败或网络异常 → `handleEnableChange` 捕获失败后主动执行 `row.enable = !val` 回滚开关显示状态并给出错误提示。（`src/views/activity/dataReport/setUsers.vue#L191-L198`）
- **边界/异常**：`questionnaireUserList` 返回 `res.errno !== 0` → `getList()` 未弹出警告提示，仅关闭 `tableLoading` 保持原表格数据。（`src/views/activity/dataReport/setUsers.vue#L121-L127`）

## 八、待核实项与不确定性

- 无显式不确定项。
