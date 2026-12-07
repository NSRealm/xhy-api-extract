# `/column/forumCategory` — 平台版块 > 论坛分类

- **`pageId`**：`column__forumCategory` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/forum/forumCategory.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2848-L2856`

## 一、页面概览

「论坛分类」页（/column/forumCategory）位于「平台版块 -> 论坛分类」，用于维护论坛帖子分类字典：顶部展示分类数量，表格展示分类名称与创建时间，并提供添加、编辑、删除三类写操作。左侧菜单显隐由 permission.js 第 42–44 行按后端返回的角色菜单 res.path 动态重算 meta.hidden，已登录管理员可通过 URL 直接访问且本路由无 meta.adminPerm 级别限制。首屏由 created 钩子调用 getList 请求 GET /admin/forum/category/list 拉取全量分类（无分页组件）；添加与编辑共用同一弹窗，submitForm 按 this.form.id 是否为空由三元表达式 this.form.id ? updateForumCategory : createForumCategory 动态选择创建或更新接口，删除前有 $confirm 二次确认，成功后都会重新调用 getList 刷新。页面无共享组件、无全局抽屉，跨页流转为「返回」按钮触发 mixin 的 returnBack（关闭页签 + router.go(-1)）通常回到来源列表页 /column/forumList。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「平台版块 -> 论坛分类」进入 /column/forumCategory；「论坛管理」页（/column/forumList）顶部「分类管理」按钮 goToCategory 执行 this.$router.push('/column/forumCategory') 跳入；已登录管理员也可直接通过 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/forumCategory`） · 静态隐藏：`True`
- 静态路由表声明 meta.hidden: true 且未配置 meta.adminPerm（src/router/index.js 第 2848–2856 行），因此该静态值是默认隐藏，而非最终结论。
- 运行时由 permission.js 第 31–53 行的 getAddRoute 重算 child.meta.hidden：本路由未设置 meta.adminPerm，走第 44 行的 !checkPathExistence(role, '/column', '/column/forumCategory') 分支——后端返回到当前管理员角色菜单中的 res.path 包含 /column/forumCategory 时左侧菜单显示，未包含时隐藏（静态 hidden 值被该重算覆盖）。
- 上述重算只影响左侧导航显隐；permission.js 第 11 行的产品黑名单 productNot 为空数组，proRouter 不会对本路由做物理裁剪。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内，进入前须通过登录态校验。
- getShId()、getAdminId()、getAuthorization() 任一为空时，beforeEach 第 160–168 行重定向到 /login（若 localStorage.hiddenXhy === '1' 则附带 query.type=1），未登录无法进入本页。
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 第 170–178 行仅在 to.matched 中存在 meta.adminPerm 且当前管理员级别不足时重定向 /dashboard/home；本路由无 meta.adminPerm，因此不拦截 URL 直达，也不按后端菜单路径拦截直达。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「分类数量：{{ tableData.length }}」直接取表格数据长度，页面无分页组件，列表为全量数据。
- 表格以 v-loading="loading" 展示加载态，loading 仅在 getList 中置 true，只有成功分支与 catch 分支会置回 false。
- 添加/编辑共用同一个 el-dialog：:title="dialogTitle"（取值「添加分类」或「编辑分类」）、:close-on-click-modal="false"，点击遮罩不会关闭。
- 弹窗内 el-form 由 v-if="showForm" 控制渲染，dialogVisible 关闭后触发 @closed → handleClose 把 showForm 置为 false，使下次打开重新挂载表单、重置校验状态。
- 模板中无按钮级权限判断（无 v-if / v-permission / :disabled 条件），所有已登录管理员均可执行添加、编辑、删除。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子（第 87–89 行）直接调用 this.getList()：先把 this.loading 置 true，再调用 src/api/forum.js 的 getForumCategoryList({ shId: this.$getShId() })，即 GET /admin/forum/category/list 拉取全量分类列表。（覆盖 `callId`: column__forumCategory__c001__getForumCategoryList）；结果：res.errno === 0 时以 this.tableData = res.data 渲染表格（列：序号、分类名称 name、创建时间 createTime、操作）并置 loading 为 false；res.errno !== 0 时仅 $message.warning(res.errmsg) 后提前 return，此时 loading 仍为 true；请求异常时走 catch 分支只重置 loading。 （证据：`src/views/column/forum/forumCategory.vue#L87-L101`, `src/api/forum.js#L3-L6`, `src/views/column/forum/forumCategory.vue#L13-L44`）

## 四、用户核心交互流

### 添加论坛分类（`flow_add_category`）
- **触发入口**：`添加分类` / `@click="handleAdd"`（`src/views/column/forum/forumCategory.vue#L8`）
- **前置条件**：页面已加载，弹窗处于关闭状态（dialogVisible 为 false）；分类名称须通过 el-form 校验：required 且长度在 2 到 20 个字符之间（trigger 均为 blur）
  1. 条件：无条件 → handleAdd() 把 dialogTitle 置为「添加分类」，form 重置为 { id: '', name: '', sort: 0 }，再依次把 showForm 置 true、dialogVisible 置 true 打开弹窗。 → 结果：弹出「添加分类」弹窗，仅有一个「分类名称」输入框（v-focus 自动聚焦，placeholder「请输入分类名称」），表单因 v-if="showForm" 重新挂载。 （`src/views/column/forum/forumCategory.vue#L103-L112`, `src/views/column/forum/forumCategory.vue#L47-L52`）
  2. 条件：仅在 el-form 校验回调 valid 为 true 时继续 → submitForm() 把 form 展开为 params 并补 shId: this.$getShId()，因 form.id 为空串，三元表达式 this.form.id ? updateForumCategory : createForumCategory 选中创建分支，调用 POST /admin/forum/category/create（http.json 提交）。（`callId`: column__forumCategory__c003__createForumCategory） → 结果：按 res.errno 选择 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；errno === 0 时先置 dialogVisible = false 关闭弹窗，再调用 getList()。 （`src/views/column/forum/forumCategory.vue#L140-L154`, `src/api/forum.js#L8-L11`）
  3. 条件：仅在创建成功（res.errno === 0）后 → 调用 this.getList() 重新请求 GET /admin/forum/category/list 刷新表格数据。（`callId`: column__forumCategory__c001__getForumCategoryList） → 结果：表格出现新分类，「分类数量：{{ tableData.length }}」同步加一；创建失败时弹窗保持打开、列表不刷新。 （`src/views/column/forum/forumCategory.vue#L150-L153`, `src/views/column/forum/forumCategory.vue#L92-L101`）

### 编辑论坛分类名称（`flow_edit_category`）
- **触发入口**：`编辑` / `@click="handleEdit(scope.row)"（操作列 fixed="right"）`（`src/views/column/forum/forumCategory.vue#L40`）
- **前置条件**：表格中已存在该分类行；分类名称须通过 el-form 校验：required 且长度在 2 到 20 个字符之间
  1. 条件：无条件 → handleEdit(row) 把 dialogTitle 置为「编辑分类」，form 回填为 { id: row.id, name: row.name, sort: row.sort }，再置 showForm 与 dialogVisible 为 true。 → 结果：弹出「编辑分类」弹窗，「分类名称」输入框预填当前行名称。 （`src/views/column/forum/forumCategory.vue#L114-L123`）
  2. 条件：仅在 el-form 校验回调 valid 为 true 时继续 → submitForm() 组装 { ...form, shId: this.$getShId() }，因 form.id 非空，三元表达式 this.form.id ? updateForumCategory : createForumCategory 选中更新分支，调用 POST /admin/forum/category/update（http.json 提交）。（`callId`: column__forumCategory__c004__updateForumCategory） → 结果：errno === 0 时提示 res.errmsg、置 dialogVisible = false 关闭弹窗并调用 getList() 刷新列表（仍复用同一 getList 请求）；非 0 时只提示警告，弹窗保留修改内容。 （`src/views/column/forum/forumCategory.vue#L140-L157`, `src/api/forum.js#L13-L16`）

### 删除论坛分类（`flow_delete_category`）
- **触发入口**：`删除` / `@click="handleDelete(scope.row)"（操作列 fixed="right"）`（`src/views/column/forum/forumCategory.vue#L41`）
- **前置条件**：表格中已存在该分类行；点击后弹出 this.$confirm('确认删除该分类吗？', '提示', { type: 'warning' }) 二次确认，选择取消则不发起请求
  1. 条件：仅在 $confirm 确认（resolve）后 → 调用 src/api/forum.js 的 deleteForumCategory({ id: row.id })，即 GET /admin/forum/category/delete，仅显式传分类 id（shId 由全局 Axios 自动注入）。（`callId`: column__forumCategory__c002__deleteForumCategory） → 结果：按 res.errno 选择 success/warning 提示 res.errmsg；errno === 0 时调用 this.getList() 重新拉取分类列表，被删行从表格消失、分类数量减一。 （`src/views/column/forum/forumCategory.vue#L129-L138`, `src/api/forum.js#L18-L21`）

### 取消添加/编辑弹窗（`flow_cancel_dialog`）
- **触发入口**：`取 消` / `@click="dialogVisible = false"`（`src/views/column/forum/forumCategory.vue#L54`）
- **前置条件**：添加或编辑弹窗处于打开状态
  1. 条件：无条件 → 点击「取 消」直接把 dialogVisible 置为 false 关闭弹窗；el-dialog 关闭后触发 @closed 事件回调 handleClose()，把 showForm 置为 false，从而卸载 el-form。 → 结果：弹窗关闭且不发起任何保存请求；由于 v-if="showForm" 卸载了表单，下次打开时 form 与校验状态重新初始化（form 数据本身仍保留上一次编辑值，由 handleAdd/handleEdit 重新赋值覆盖）。 （`src/views/column/forum/forumCategory.vue#L54`, `src/views/column/forum/forumCategory.vue#L47-L48`, `src/views/column/forum/forumCategory.vue#L125-L127`）

### 返回来源列表页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/column/forum/forumCategory.vue#L9`）
  1. 条件：无条件 → 调用 mixin（src/common/mixin.js）注入的 returnBack()：先 this.$closeTagView() 提交 SET_NEED_REFRESH 并 dispatch delVisitedViews 关闭当前页签，再 this.$router.go(-1) 回退到浏览器历史上一页。 → 结果：离开「论坛分类」页，通常回到进入本页的「论坛管理」列表页 /column/forumList；本页页签从多页签栏移除。 （`src/common/mixin.js#L422-L426`, `src/common/index.js#L249-L260`, `src/views/column/forum/forumCategory.vue#L9`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__forumCategory__c001__getForumCategoryList` | 初始化/加载 | `GET /admin/forum/category/list` | `7081cf29e7c1d21d31dd8d9eb4cbebd045a8a0add5d1d741bdf659733f9ccb87` | - | `src/views/column/forum/forumCategory.vue#L94` |
| `column__forumCategory__c002__deleteForumCategory` | 删除 | `GET /admin/forum/category/delete` | `a20037eb885c15718834f2f16742cf0b5b01b838224a4db06a25a3d1b8e92eff` | - | `src/views/column/forum/forumCategory.vue#L133` |
| `column__forumCategory__c003__createForumCategory` | 确 定 | `POST /admin/forum/category/create` | `97da6a4f1517ae673b5f7478cb946d1ce90d45fcb4b4652d39e0d1e2028b906d` | else of if (this.form.id) ; if (valid) | `src/views/column/forum/forumCategory.vue#L148` |
| `column__forumCategory__c004__updateForumCategory` | 确 定 | `POST /admin/forum/category/update` | `a210b133cbe85da2a39caefb19e8b718e8490ac3b2f7088b3bcd06f7dea449e9` | if (this.form.id) ; if (valid) | `src/views/column/forum/forumCategory.vue#L148` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/forum/category/create、POST /admin/forum/category/update`：添加/编辑弹窗点击「确 定」后，submitForm 通过 this.form.id ? updateForumCategory : createForumCategory 动态选择写入接口，均为 http.json（带 MD5 加签）提交；成功后关闭弹窗并刷新列表。（`src/views/column/forum/forumCategory.vue#L140-L157`, `src/api/forum.js#L8-L16`）
- **[api_mutation]** `GET /admin/forum/category/delete`：「删除」按钮经 $confirm 二次确认后调用 deleteForumCategory({ id: row.id }) 物理删除分类，errno === 0 时重新拉取列表。（`src/views/column/forum/forumCategory.vue#L129-L138`, `src/api/forum.js#L18-L21`）
- **[route_navigation]** `this.$router.go(-1)（回退上一页，通常为 /column/forumList）`：顶部「返回」按钮与保存无关联，直接调用 mixin 的 returnBack()：$closeTagView() 后 $router.go(-1)，属于浏览器历史回退而非固定路由跳转。（`src/common/mixin.js#L422-L426`, `src/views/column/forum/forumCategory.vue#L9`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：returnBack() 内的 $closeTagView() 执行 commit('SET_NEED_REFRESH', true) 与 dispatch('delVisitedViews', 当前路由)，关闭本页对应的多页签。（`src/common/index.js#L249-L260`, `src/common/mixin.js#L423-L425`）

- **边界/异常**：GET /admin/forum/category/list 返回 res.errno !== 0 → 只执行 this.$message.warning(res.errmsg) 后提前 return，this.loading 未被置回 false，表格持续显示 loading 遮罩（源码未在失败分支重置 loading）。（`src/views/column/forum/forumCategory.vue#L92-L100`）
- **边界/异常**：res.errno === 0 但返回的 data 为 null/undefined → this.tableData 被直接赋为该空值（源码未做 || [] 兜底），顶部「分类数量：{{ tableData.length }}」与 el-table 的 :data 会因对空值取 length 而渲染报错。（`src/views/column/forum/forumCategory.vue#L94-L97`, `src/views/column/forum/forumCategory.vue#L5`）
- **边界/异常**：列表请求抛异常（网络错误或会话失效被拦截器踢回登录） → 进入 .catch(() => {}) 仅把 loading 置回 false，tableData 保持空数组，页面展示「分类数量：0」的空表格，不额外提示。（`src/views/column/forum/forumCategory.vue#L98-L100`, `src/views/column/forum/forumCategory.vue#L5`）
- **边界/异常**：分类名称为空或长度不在 2 到 20 个字符之间 → el-form 校验不通过，validate 回调的 valid 为 false，submitForm 不发起任何请求，弹窗保持打开并显示校验提示（「请输入分类名称」/「长度在 2 到 20 个字符」）。（`src/views/column/forum/forumCategory.vue#L78-L83`, `src/views/column/forum/forumCategory.vue#L141-L142`）
- **边界/异常**：删除确认弹窗点击「取消」 → $confirm 的 reject 被 .catch(() => {}) 静默吞掉，既不发起 /admin/forum/category/delete，也不给出任何提示。（`src/views/column/forum/forumCategory.vue#L130-L138`）
- **边界/异常**：创建/更新接口返回 res.errno !== 0 → 只提示 warning(res.errmsg)，dialogVisible 与列表都不变化，弹窗保留已填内容供修正后重试。（`src/views/column/forum/forumCategory.vue#L148-L154`）
- **边界/异常**：删除接口请求本身失败（Promise reject，网络异常或 HTTP 错误） → handleDelete 内层 deleteForumCategory({ id: row.id }).then(...) 既未返回该 Promise、也未挂 .catch，外层 .catch(() => {}) 只覆盖 $confirm 的 reject，因此这次拒绝不会被任何处理器捕获：既无提示也不刷新列表，属于未捕获的 Promise 拒绝。（`src/views/column/forum/forumCategory.vue#L133-L137`）
- **边界/异常**：创建/更新接口请求本身失败（Promise reject） → api(params).then(...).catch(() => {}) 静默吞掉异常：不提示、不关闭弹窗、不刷新列表，弹窗保留已填内容但用户看不到任何失败反馈。（`src/views/column/forum/forumCategory.vue#L148-L154`）

## 八、待核实项与不确定性

- 无显式不确定项。
