# `/settled/settledList` — 商会入驻 > 商会入驻列表

- **`pageId`**：`settled__settledList` · **菜单域**：`settled` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/settled/settledList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2512-L2519`

## 一、页面概览

「商会入驻列表」页（/settled/settledList，菜单路径「商会入驻 -> 商会入驻列表」）以表格展示入驻商会（分支机构）的 logo、商会名称与创建时间，顶部「数量：」显示总条数并支持分页。左侧菜单显隐由 permission.js 第 42–44 行按后端返回的 res.path 重算 meta.hidden，但本路由没有 meta.adminPerm，登录后仍可用 URL 直达。首屏 mounted 后调用 /admin/chamber_branch/settleList 拉取列表；「新增」「编辑」统一跳转 /settled/editSettled（编辑携带 query.id），「删除」经 $confirm 二次确认后调用 /admin/chamber_branch/delete，成功后按 delUpdatePage 回退页码、重拉列表并 dispatch Vuex 的 BranchList。页内「分支机构添加」弹窗及其 submit_add / COS 上传链路没有任何打开入口，属死代码。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「商会入驻 -> 商会入驻列表」进入 /settled/settledList；本路由为 asyncRouterMap 动态路由，非 iframe 入口、无白名单直达入口，已登录管理员也可直接在地址栏输入该 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/settled/settledList`） · 静态隐藏：`False`
- 路由记录只声明 meta.title（「商会入驻列表」，src/router/index.js 第 2512–2519 行），未配置 meta.adminPerm，也未静态隐藏（hiddenInMenu: false / staticHidden: false），未命中任何硬编码隐藏名单。
- 左侧菜单显隐在 src/permission.js 第 42–44 行按后端 ChamberDetail 返回的 res.path 逐项重算：child.meta.hidden = child.meta.adminPerm ? getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden : !checkPathExistence(role, route[i].path, path)——后端返回 /settled/settledList 时左侧菜单显示，未返回时隐藏，父级「商会入驻」的 hidden 由子级是否全部隐藏回推（第 45–49 行）。
- 该重算只落到 meta.hidden（导航/页签展示层），不参与路由注册，也不改变 URL 直达结果。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 内，src/permission.js 第 158 行的白名单直行分支（if (whiteList.includes(to.path)) return next()）不适用于本页。
- 未登录（缺 shId / adminId / Authorization）时被重定向到 /login（src/permission.js 第 160–168 行），因此本页必须在登录态下访问。
- 登录后首次进入由 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册动态路由；beforeEach 仅在 to.matched.find(record => record.meta?.adminPerm) 命中且 getCurrentAdminLevel() 低于该级别时重定向 /dashboard/home（第 170–178 行），本路由无 adminPerm，故登录后 URL 直达不受后端菜单路径与 adminPerm 限制。
- 无 proRouter 物理裁剪门槛（physicalRoutePruningGates: []），动态路由注册结果与菜单显隐相互独立。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「新增」按钮（el-button icon="el-icon-plus" type="success"）与表格操作列的「编辑」「删除」按钮均无 v-if / v-show / :disabled 及权限指令，登录后一律可见可点。
- 「分支机构添加」el-dialog 外层为 v-if="dialogVisible_add"，该标志在 data 中初始为 false，脚本其余位置只在 submit_add 末尾赋 false，从未置 true，因此弹窗及其「商会名称」「创建时间」「logo」表单项实际不会渲染。
- 分页器绑定 :total="count"、:current-page.sync="page"、:page-size.sync="size"，data 中 page 默认 1、size 默认 20，:page-sizes 取全局混入 commonMixins 的 pageSizeArrayMixin（[10, 20, 50, 100]），layout 为 total, sizes, prev, pager, next。
- 表格 logo 列 el-image 仅在该行 scope.row.branchLogo 有值时渲染，并绑定 :preview-src-list="[ scope.row.branchLogo ]" 支持点击预览。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 4 处前端调用点全部命中后端契约（共 4 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mounted]** 条件：无条件（组件 mounted 后立即执行） → mounted() 调用 requestList()：组装 params = {shId: this.$getShId(), page: this.page（默认 1）, size: this.size（默认 20）}，调用 settleListList(params) 发起 GET /chamber_branch/settleList（基址拼接后为 /admin/chamber_branch/settleList）。（覆盖 `callId`: settled__settledList__c001__settleListList）；结果：res.errno === 0 时先调度 $nextTick 清除表格选中（this.$refs.Table.clearSelection()），随后同步置 selectedRow = null；接着 res = res.data || {}、tableData = res.list || []、count = res.total || 0（顶部「数量：」随之更新）。否则仅 $message.warning(res.errmsg)，列表保持原状。 （证据：`src/views/settled/settledList.vue#L114-L116`, `src/views/settled/settledList.vue#L140-L161`, `src/api/branch.js#L43-L45`）

## 四、用户核心交互流

### 新增商会入驻（跳转编辑商会页）（`flow_add_settled`）
- **触发入口**：`新增` / `@click="popupDialog_add()"`（`src/views/settled/settledList.vue#L8`）
- **前置条件**：无参调用 popupDialog_add()，row 为 undefined，不需要先选中任何表格行；「新增」按钮无 v-if / 权限指令，登录后即可见
  1. 条件：无条件 → popupDialog_add() 中 row?.id 为 undefined，query 保持 undefined，执行 this.$router.push({path: '/settled/editSettled', query: query || {}})（即空 query）跳转到「编辑商会」页。 → 结果：进入 /settled/editSettled 且不带 id，由目标页按新增商会处理；本页不发起任何写接口。 （`src/views/settled/settledList.vue#L8`, `src/views/settled/settledList.vue#L185-L196`）

### 编辑商会（携带 id 跳转编辑商会页）（`flow_edit_settled`）
- **触发入口**：`编辑` / `@click="popupDialog_add(scope.row)"`（`src/views/settled/settledList.vue#L68`）
- **前置条件**：按钮位于 el-table 操作列 template slot-scope="scope" 内，scope.row 为当前行数据；仅当 row?.id 有值时才构造 query 对象
  1. 条件：无条件（row?.id 有值时携带 id，无值时 query 为 undefined 后退化为空对象） → popupDialog_add(scope.row)：if (row?.id) 成立时 query = {id: row?.id}，随后执行 this.$router.push({path: '/settled/editSettled', query}) 跳转到编辑商会页并携带 id。 → 结果：进入 /settled/editSettled，由目标页根据 query.id 加载对应商会详情；本页只做路由跳转，不提交数据。 （`src/views/settled/settledList.vue#L68`, `src/views/settled/settledList.vue#L185-L196`）

### 删除商会（二次确认后删除并刷新列表）（`flow_delete_settled`）
- **触发入口**：`删除` / `@click="popupDialog_delete(scope.row)"`（`src/views/settled/settledList.vue#L69`）
- **前置条件**：点击行内「删除」后弹出 $confirm 确认框（标题「提示」），只有点击确定才继续；确认文案按行拼接：您确定要删除【row.branchName】吗？删除后关联数据会丢失且不可恢复，请谨慎操作！
  1. 条件：仅在 $confirm 的 then 回调中（用户点击确定） → popupDialog_delete(row) 先 this.$confirm(...)，确认后把 this.selectedRow = row，再同步调用 this.requestDelete()。 → 结果：待删除目标锁定为当前行（selectedRow 只用于 requestDelete 取 id；删除后的页码回退依据是当前页 this.tableData 的长度，即 delUpdatePage({oldPage, data: this.tableData})）。 （`src/views/settled/settledList.vue#L178-L183`）
  2. 条件：无条件（承接上一步的 requestDelete） → requestDelete() 组装 params = {id: this.selectedRow.id}，调用 branchDelete(params) 发起 POST /chamber_branch/delete（拼接后 /admin/chamber_branch/delete）。（`callId`: settled__settledList__c002__branchDelete） → 结果：res.errno == '0' 时：this.page = this.delUpdatePage({oldPage: this.page, data: this.tableData})（当 data.length <= 1 且 oldPage > 1 时页码减 1，否则不变）→ 再次 requestList() 重拉当前页 → this.$store.dispatch('BranchList', this.$getShId() * 1) 刷新分支机构数据；errno 非 '0' 时仅 $message.warning(res.errmsg)，页码与列表都不变。 （`src/views/settled/settledList.vue#L163-L176`, `src/common/mixins/commonMixins.js#L67-L73`）

### 分页与每页条数切换（`flow_pagination`）
- **触发入口**：`分页器（total / sizes / prev / pager / next）` / `@current-change="requestList" / @size-change="_search"`（`src/views/settled/settledList.vue#L74-L78`）
- **前置条件**：分页器 :total="count" 由列表接口返回的 res.data.total 决定
  1. 条件：仅在 el-pagination 触发 @size-change（切换每页条数）时 → _search() 先把 this.page = 1，再调用 this.requestList()，以新的 size 从第 1 页重新请求列表。 → 结果：列表回到第 1 页并按新每页条数（10/20/50/100）展示。 （`src/views/settled/settledList.vue#L74-L78`, `src/views/settled/settledList.vue#L119-L122`）
  2. 条件：仅在 el-pagination 触发 @current-change（点击页码/上一页/下一页）时 → requestList() 直接以新的 this.page 请求同一接口，不再重置页码。 → 结果：表格数据与「数量：」按新页码覆盖为对应页内容。 （`src/views/settled/settledList.vue#L74-L78`, `src/views/settled/settledList.vue#L140-L161`）

### 不可达死代码：页内分支机构添加弹窗提交（submit_add）（`flow_unreachable_submit_add`）
- **触发入口**：`无打开入口（dialogVisible_add 恒为 false）` / `submit_add()（弹窗不可达）`（`src/views/settled/settledList.vue#L198-L217`）
- **前置条件**：dialogVisible_add 在 data 中初始化为 false 且从未置为 true，弹窗与 submit_add() 在运行时永不触发
  1. 条件：不发起：dialogVisible_add 恒为 false，属不可达死代码（若执行则按 params.branchId 区分调用 branchUpdate 或 branchAdd） → 登记死代码方法 submit_add() 内的条件调用 `(params.branchId ? branchUpdate : branchAdd)(params)`，分别对应 `POST /admin/chamber_branch/update` 与 `POST /admin/chamber_branch/add`。（`callId`: settled__settledList__c003__branchAdd, settled__settledList__c004__branchUpdate） → 结果：运行时永不触发，仅保留契约调用点完整登记。 （`src/views/settled/settledList.vue#L204`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `settled__settledList__c001__settleListList` | requestList | `GET /admin/chamber_branch/settleList` | `2fe77e2b7a99344c6649e72aa0bcef4b8010d07f9f23ae18aa348b96ebd45499` | - | `src/views/settled/settledList.vue#L146` |
| `settled__settledList__c002__branchDelete` | requestDelete | `POST /admin/chamber_branch/delete` | `25231deca98a60191a8a073c84f0ae1ec30154329a3fe04fe04ae5519c7b6f58` | - | `src/views/settled/settledList.vue#L167` |
| `settled__settledList__c003__branchAdd` | 确 定 | `POST /admin/chamber_branch/add` | `ae0e400525f4d6bf0d2bc79c70f59d2dab46a2f5cfda72f4f40c113422b98d0b` | else of if (params.branchId) ; if (!params.branchType) return this.$message.warning('请选择分支机构类型'); ; if (!params.branchName) return this.$message.warning('请输入商会名称'); | `src/views/settled/settledList.vue#L204` |
| `settled__settledList__c004__branchUpdate` | 确 定 | `POST /admin/chamber_branch/update` | `6e382d9f1b0efb40396b07d05477facde9d7019351238a7b8911f2a6ad260cd5` | if (params.branchId) ; if (!params.branchType) return this.$message.warning('请选择分支机构类型'); ; if (!params.branchName) return this.$message.warning('请输入商会名称'); | `src/views/settled/settledList.vue#L204` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `settled__settledList__c001__settleListList` | `data.list` | `list` | 是 | - | `src/views/settled/settledList.vue#L154` |
| `settled__settledList__c001__settleListList` | `data.total` | `total` | 是 | - | `src/views/settled/settledList.vue#L156` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `settled__editSettled`（参数：无，`src/views/settled/settledList.vue#L192-L195`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:BranchList`：删除成功（res.errno == '0'）后执行 this.$store.dispatch('BranchList', this.$getShId() * 1)，重新加载当前协会的分支机构数据，供会员、分会切换等其它页面共享使用。（`src/views/settled/settledList.vue#L171`）
- **[route_navigation]** `/settled/editSettled`：「新增」与行内「编辑」都复用 popupDialog_add，通过 $router.push 跳转到 /settled/editSettled；编辑时附带 query.id。（`src/views/settled/settledList.vue#L185-L196`）

- **边界/异常**：页内「分支机构添加」弹窗：dialogVisible_add 在 data 中初始化为 false，脚本其余位置只把它赋为 false（submit_add 末尾），从未置 true → el-dialog 的 v-if="dialogVisible_add" 永不成立，弹窗不渲染；submit_add、httpRequestCos、uploadSuccess 以及 script 中引入的 branchAdd / branchUpdate（branchAdd 见 @/api/chamber.js#L79-L81、branchUpdate 见 #L84-L86）与 cosUploadFile（@/api/cos.js）均无入口、不可达，属死代码；即便强行打开弹窗，addObj 从未被赋值出 branchType，submit_add 也会先被 !params.branchType 拦截并提示「请选择分支机构类型」。（`src/views/settled/settledList.vue#L13-L14`, `src/views/settled/settledList.vue#L83-L84`, `src/views/settled/settledList.vue#L125-L134`, `src/views/settled/settledList.vue#L198-L217`）
- **边界/异常**：requestList 返回 res.errno !== 0 → $message.warning(res.errmsg) 提示后结束，不覆盖已有 tableData 与 count，页面停留在上一次成功加载的列表。（`src/views/settled/settledList.vue#L157-L159`）
- **边界/异常**：requestDelete 返回 errno 非 '0'（如后端拒绝删除） → $message.warning(res.errmsg) 提示，不调整页码、不重拉列表、也不 dispatch BranchList，删除目标 selectedRow 仍保留。（`src/views/settled/settledList.vue#L172-L174`）
- **边界/异常**：删除的是当前页最后一条数据且 this.page > 1 → delUpdatePage 返回 oldPage - 1，requestList 接着请求上一页，避免删除后停留在空页。（`src/views/settled/settledList.vue#L169`, `src/common/mixins/commonMixins.js#L67-L73`）
- **边界/异常**：requestList / requestDelete 的接口请求技术性失败（Promise reject，而非返回 errno !== 0） → 非 401/556 时全局 axios 响应拦截器先弹「后台不能连接，请检查网络或联系协会易系统管理员」并 reject，401/556 走 handleSessionExpiration（清会话、提示「登录过期，请重新登录！」、1 秒后跳 /login）；两处 .then 都没有 catch，因此不进入 errno 分支、不刷新列表、不给出页内提示，并产生未捕获 Promise 拒绝（本页唯一带 .catch 的 submit_add 属不可达死代码）。（`src/plugins/axios.js#L129-L197`, `src/views/settled/settledList.vue#L140-L161`, `src/views/settled/settledList.vue#L163-L176`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：表格使用 :row-key="getRowKeys"（return row.id），删除时以 this.selectedRow.id 作为唯一入参；若后端 /admin/chamber_branch/settleList 返回的行缺少 id，删除参数 id 为 undefined：handleCommonParams 仍会补 shId，而 http.post 里 qs.stringify 会丢弃 undefined 字段，最终请求体不含 id（只剩 shId 等公共参数）。静态源码无法保证该字段必然存在，也无法覆盖删除时该行已被他人删除等并发场景。（`src/views/settled/settledList.vue#L53`, `src/views/settled/settledList.vue#L136-L138`, `src/views/settled/settledList.vue#L163-L166`）
- **[other]**（`refId=None`）：本页只显式调用两个接口，但全局 Axios 封装会统一处理 shId / branchId 注入、MD5 加签以及 401/556 会话过期跳转，这些横切行为不在本页脚本内展开。（`src/plugins/axios.js#L226-L243`, `src/plugins/axios.js#L78-L197`）
