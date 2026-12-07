# `/guest/regType` — 用户管理 > 执业岗位

- **`pageId`**：`guest__regType` · **菜单域**：`guest` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/guest/practitioner/regType.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L1712-L1719`

## 一、页面概览

「执业岗位」页（/guest/regType，菜单归属「用户管理 -> 执业岗位」）是某一从业类型下执业岗位（登记类型）的维护列表：顶部展示「总数：{{ list.length || 0 }}」与 URL 带入的 typeName，提供「添加」「返回」，表格按行给出「编辑」「删除」。首屏在 created 中读取 $route.query 的 id/typeName 后立即调用 getList（未 await）打 /admin/practitioner/registrationTypes；「添加」与「编辑」共用 submitPraType，按 params.id 是否存在动态选择 addRegistrationType 或 updateRegistrationType 提交；「删除」先弹 $confirm 二次确认，再打 /admin/practitioner/deleteRegistrationType，成功后统一重新 getList。左侧菜单显隐由 permission.js 依据后端下发的菜单角色路径动态重算，路由本身无 meta.adminPerm，不影响地址栏直达。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「用户管理 -> 执业岗位」进入 /guest/regType，也可由已登录管理员在地址栏直接访问；页面按 URL query 的 id（从业类型）筛选岗位列表，typeName 仅用于顶部展示。
- **URL 参数**：id=从业类型 ID（this.$route.query.id → this.practitionerType），作为 registrationTypes 请求参数 practitionerType 及新增/编辑提交时的 practitionerType；typeName=从业类型名称（this.$route.query.typeName），仅用于顶部「总数」右侧的文字展示，不参与请求

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/guest/regType`） · 静态隐藏：`False`
- 静态路由表该条目只声明 path/name/component 与 meta.title，未设置隐藏标记，也未配置 meta.adminPerm，且不在 permission.js 硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的菜单角色路径重算 child.meta.hidden：checkPathExistence(role, route[i].path, path) 命中则二级菜单 hidden 置 false（左侧出现「执业岗位」），后端未下发 /guest/regType 时 hidden 置 true（左侧不出现）；该计算只作用于左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- isWhiteList 为 false：permission.js 第 158 行 whiteList 未命中后，第 160–168 行校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login', query}) 跳转登录页，登录态齐备才放行
- 登录态齐备且动态路由已就绪时，第 170–177 行仅对 to.matched 中带 meta.adminPerm 且 getCurrentAdminLevel() 低于该级别的路由执行 next({path: '/dashboard/home', replace: true})；本路由无 meta.adminPerm，该分支不生效
- 登录后动态路由全量 addRoutes 注册，后端菜单路径只决定左侧导航显隐，不影响本页地址栏直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部左侧固定展示「总数： {{ list.length || 0 }}」与 typeName，「添加」「返回」两个按钮无权限或条件判断，始终渲染
- 表格 el-table 以 v-loading="loading" 绑定加载态、:data="list" 绑定数据、:row-key="row => row.id"；「序号」列 type="index" 且 sortable，「执业岗位名称」列取 prop="typeName"
- 操作列每行固定渲染「编辑」「删除」两个 type="text" 按钮（均 @click.stop），无行级权限判定
- 新增/编辑弹窗标题按 `${ form.id ? '修改' : '添加' }执业岗位` 动态切换，:close-on-click-modal="false"（点遮罩不关闭），名称输入框 maxlength="100" 且 clearable
- 「确 定」按钮挂 v-prevent-re-click 防重复点击，「取 消」按钮仅执行 regTypeVis = false 关闭弹窗

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页共 4 处前端调用点，其中 1 处命中后端契约（对应 1 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。其余 3 处调用（/admin/practitioner/addRegistrationType（UNMATCHED_FRONTEND_ONLY）、/admin/practitioner/updateRegistrationType（UNMATCHED_FRONTEND_ONLY）、/admin/practitioner/deleteRegistrationType（UNMATCHED_FRONTEND_ONLY））未匹配到后端 v1 契约路由，其服务端鉴权策略暂无法基于后端契约断言。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 读取 this.$route.query 的 id 与 typeName，分别写入 this.practitionerType = id、this.typeName = typeName，随后同步调用 this.getList()（未 await，请求异步发出）。；结果：确定列表的从业类型筛选值，并立即触发首屏列表请求；query 缺 id 时 this.practitionerType 与 this.typeName 均为 undefined（模板顶部 typeName 渲染为空白）。 （证据：`src/views/guest/practitioner/regType.vue#L66-L71`）
2. **[created]** 条件：无条件（created 中调用 getList，首屏唯一请求） → getList 置 this.loading = true 后调用 src/api/practitioner.js#registrationTypes（GET /admin/practitioner/registrationTypes，参数 shId: this.$getShId()、practitionerType: this.practitionerType）；errno !== 0 时 this.$message.warning(res.errmsg) 并 return，否则 this.list = res?.data || [] 并置 this.loading = false。（覆盖 `callId`: guest__regType__c001__registrationTypes）；结果：表格渲染该从业类型下的执业岗位行（序号、执业岗位名称、编辑/删除），顶部「总数」等于 list.length。 （证据：`src/views/guest/practitioner/regType.vue#L74-L85`, `src/views/guest/practitioner/regType.vue#L14-L23`）

## 四、用户核心交互流

### 新增执业岗位（`flow_add_reg_type`）
- **触发入口**：`「添加」按钮` / `@click="add"`（`src/views/guest/practitioner/regType.vue#L9`）
- **前置条件**：页面已加载，顶部「添加」按钮始终可见；弹窗 :close-on-click-modal="false"，点遮罩不会误关闭表单
  1. 条件：无条件 → add() 把 this.form 重置为 {id: '', typeName: ''}，并置 this.regTypeVis = true 打开弹窗。 → 结果：弹窗标题取 `${ form.id ? '修改' : '添加' }执业岗位`，因 form.id 为空显示「添加执业岗位」，名称输入框为空。 （`src/views/guest/practitioner/regType.vue#L87-L93`, `src/views/guest/practitioner/regType.vue#L24-L28`）
  2. 条件：仅在点「确 定」且 this.form.typeName 为空时 → submitPraType 首行执行 if (!this.form.typeName) return this.$message.warning('请输入类型名称')。 → 结果：弹出「请输入类型名称」警告，不发任何请求，弹窗保持打开。 （`src/views/guest/practitioner/regType.vue#L104-L105`）
  3. 条件：仅在 params.id 为空（新增）时：let api = params.id ? updateRegistrationType : addRegistrationType → 组装 params = {...this.form, shId: this.$getShId(), practitionerType: this.practitionerType}，走 src/api/practitioner.js#addRegistrationType（内部 http.json('/practitioner/addRegistrationType')，POST 基址 /admin，body 为 JSON.stringify(params)）。（`callId`: guest__regType__c002__addRegistrationType） → 结果：按 res.errno 用 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示结果；该调用点未登记在本页 apiCalls 中。 （`src/views/guest/practitioner/regType.vue#L106-L113`）
  4. 条件：仅在 res.errno === 0 时 → 调用 this.getList() 重新请求 /admin/practitioner/registrationTypes，并置 this.regTypeVis = false 关闭弹窗。（`callId`: guest__regType__c001__registrationTypes） → 结果：新岗位出现在刷新后的列表中，顶部「总数」随 list.length 同步 +1，弹窗关闭（该 this.getList() 未 await，即使列表刷新失败也不影响弹窗关闭）。 （`src/views/guest/practitioner/regType.vue#L114-L117`, `src/views/guest/practitioner/regType.vue#L74-L85`）

### 编辑执业岗位（`flow_edit_reg_type`）
- **触发入口**：`行内「编辑」按钮` / `@click.stop="update(row)"`（`src/views/guest/practitioner/regType.vue#L19`）
- **前置条件**：表格中存在至少一行执业岗位（list 非空）；点「编辑」时事件带 .stop，不触发表格行点击
  1. 条件：无条件 → update(row) 把 this.form 置为 {id: row.id, typeName: row.typeName}，并置 this.regTypeVis = true 打开弹窗。 → 结果：弹窗标题因 form.id 非空显示「修改执业岗位」，名称输入框预填该行 typeName。 （`src/views/guest/practitioner/regType.vue#L95-L101`, `src/views/guest/practitioner/regType.vue#L24-L28`）
  2. 条件：仅在点「确 定」且 this.form.typeName 非空时（为空走「请输入类型名称」警告分支） → submitPraType 因 params.id 非空选择 src/api/practitioner.js#updateRegistrationType（内部 http.json('/practitioner/updateRegistrationType')，POST 基址 /admin），body 为 JSON.stringify(params)（含 id、typeName、shId、practitionerType）。（`callId`: guest__regType__c003__updateRegistrationType） → 结果：按 res.errno 弹成功/警告提示；该调用点未登记在本页 apiCalls 中。 （`src/views/guest/practitioner/regType.vue#L104-L113`）
  3. 条件：仅在 res.errno === 0 时 → 调用 this.getList() 重新请求 /admin/practitioner/registrationTypes，并置 this.regTypeVis = false。（`callId`: guest__regType__c001__registrationTypes） → 结果：表格按最新名称重渲染，弹窗关闭。 （`src/views/guest/practitioner/regType.vue#L114-L117`）

### 删除执业岗位（`flow_delete_reg_type`）
- **触发入口**：`行内「删除」按钮` / `@click.stop="del(row)"`（`src/views/guest/practitioner/regType.vue#L20`）
- **前置条件**：表格中存在至少一行执业岗位；必须先通过 $confirm 二次确认（确认按钮「确定」、取消按钮「取消」、type: 'warning'）
  1. 条件：无条件 → del(row) 弹出 this.$confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'})。 → 结果：出现二次确认框，明示删除后关联数据不可恢复。 （`src/views/guest/practitioner/regType.vue#L120-L125`）
  2. 条件：仅在用户在确认框中点「确定」（.then 回调） → 调用 src/api/practitioner.js#deleteRegistrationType（内部 http.post('/practitioner/deleteRegistrationType')，表单编码提交，参数 id: row.id、shId: this.$getShId()）。（`callId`: guest__regType__c004__deleteRegistrationType） → 结果：按 res.errno 用 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示结果。 （`src/views/guest/practitioner/regType.vue#L126-L130`）
  3. 条件：仅在 res.errno === 0 时 → 调用 this.getList() 重新请求 /admin/practitioner/registrationTypes 刷新列表。（`callId`: guest__regType__c001__registrationTypes） → 结果：被删行从表格消失，顶部「总数」同步减少。 （`src/views/guest/practitioner/regType.vue#L131`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`「返回」按钮` / `@click="returnBack"`（`src/views/guest/practitioner/regType.vue#L10`）
  1. 条件：无条件 → returnBack 由 src/common/mixin.js 提供（本页 mixins: [mixin]），方法体为 this.$closeTagView() 关闭当前页签视图 + this.$router.go(-1)。 → 结果：关闭当前页签并回退到上一页（无历史记录时停留本页）。 （`src/views/guest/practitioner/regType.vue#L10`, `src/views/guest/practitioner/regType.vue#L48`, `src/common/mixin.js#L422-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `guest__regType__c001__registrationTypes` | 初始化/加载 | `GET /admin/practitioner/registrationTypes` | `1bf589f55492ab65664ff6506721a922a5cc70a0ffbac9f7468467e6fb60ce88` | - | `src/views/guest/practitioner/regType.vue#L80` |
| `guest__regType__c002__addRegistrationType` | 确 定 | `POST /admin/practitioner/addRegistrationType` | `UNMATCHED_FRONTEND_ONLY` | else of if (params.id) ; if (!this.form.typeName) return this.$message.warning('请输入类型名称'); | `src/views/guest/practitioner/regType.vue#L112` |
| `guest__regType__c003__updateRegistrationType` | 确 定 | `POST /admin/practitioner/updateRegistrationType` | `UNMATCHED_FRONTEND_ONLY` | if (params.id) ; if (!this.form.typeName) return this.$message.warning('请输入类型名称'); | `src/views/guest/practitioner/regType.vue#L112` |
| `guest__regType__c004__deleteRegistrationType` | 删除 | `POST /admin/practitioner/deleteRegistrationType` | `UNMATCHED_FRONTEND_ONLY` | - | `src/views/guest/practitioner/regType.vue#L126-L129` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[route_navigation]** `src/common/mixin.js#returnBack → this.$router.go(-1)`：「返回」按钮走 mixin 的 returnBack：先 $closeTagView() 关闭当前页签，再 $router.go(-1) 回退/返回上一页。（`src/views/guest/practitioner/regType.vue#L10`, `src/common/mixin.js#L422-L426`）
- **[other]** `this.$confirm（删除二次确认弹窗）`：「删除」不是即时生效的写操作：先经 $confirm 弹窗（标题「提示」、告警类型、确认/取消）阻断，用户点「确定」后才继续调用 deleteRegistrationType。（`src/views/guest/practitioner/regType.vue#L120-L125`）

- **边界/异常**：/admin/practitioner/registrationTypes 返回 errno !== 0 → this.$message.warning(res.errmsg) 后直接 return，this.list 保持原值、第 84 行的 this.loading = false 不会执行，表格 loading 遮罩一直转圈。（`src/views/guest/practitioner/regType.vue#L79-L84`）
- **边界/异常**：新增/编辑弹窗中点「确 定」但「执业岗位名称」为空 → submitPraType 首行 return this.$message.warning('请输入类型名称')，不发请求、弹窗不关闭。（`src/views/guest/practitioner/regType.vue#L104-L105`）
- **边界/异常**：删除二次确认框点「取消」、按 ESC 或关闭弹窗 → $confirm 返回的 Promise 以 'cancel' reject（本页 .then 未提供 rejection 处理，产生未捕获的 rejection），.then 回调不执行，deleteRegistrationType 不会被调用，列表与总数不变。（`src/views/guest/practitioner/regType.vue#L121-L133`）
- **边界/异常**：/admin/practitioner/deleteRegistrationType 返回 errno !== 0（该接口在后端 v1 契约中为 UNMATCHED_FRONTEND_ONLY） → 弹出 res.errmsg 警告提示，且因 errno !== 0 不触发 this.getList()，表格保持原样；接口是否存在取决于后端实现。（`src/views/guest/practitioner/regType.vue#L129-L132`）
- **边界/异常**：直接访问 /guest/regType 且 URL 未携带 query.id → this.practitionerType 为 undefined，axios 序列化 query 时会丢弃 undefined 值，因此 registrationTypes 请求实际不携带 practitionerType 参数，顶部 typeName 渲染为空；提交新增/编辑时 practitionerType 同样为 undefined。（`src/views/guest/practitioner/regType.vue#L67-L70`, `src/views/guest/practitioner/regType.vue#L75-L78`, `src/views/guest/practitioner/regType.vue#L106-L110`）
- **边界/异常**：新增与编辑共用 submitPraType 时 form.id 的取值差异 → add() 把 id 置为空串、update(row) 置为行 id，因此 `let api = params.id ? updateRegistrationType : addRegistrationType` 在空串时走新增、有值时走编辑；id 为 0 或空串均视为新增。（`src/views/guest/practitioner/regType.vue#L87-L92`, `src/views/guest/practitioner/regType.vue#L96-L99`, `src/views/guest/practitioner/regType.vue#L111`）
- **边界/异常**：任一请求因网络/HTTP 异常 reject（区别于业务层 errno !== 0） → http.get/http.post/http.json 返回的 Promise 在网络/HTTP 异常时会 reject，而 getList、submitPraType 与 del 内层 deleteRegistrationType(...).then 均未写 catch：getList 的 this.loading = false、submitPraType 的 $message 提示与 this.regTypeVis = false、删除后的 this.getList() 都不会执行，产生未捕获的 rejection。（`src/views/guest/practitioner/regType.vue#L74-L84`, `src/views/guest/practitioner/regType.vue#L112-L117`, `src/views/guest/practitioner/regType.vue#L126-L132`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：删除接口 /admin/practitioner/deleteRegistrationType 在后端 v1 契约中的匹配状态为 UNMATCHED_FRONTEND_ONLY（未匹配到 xhy-api 路由），其运行时可用性取决于后端实际实现，前端无法据契约确认返回结构。（`src/views/guest/practitioner/regType.vue#L126-L132`）
