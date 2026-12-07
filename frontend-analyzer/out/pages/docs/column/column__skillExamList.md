# `/column/skillExamList` — 平台版块 > 职业技能认定

- **`pageId`**：`column__skillExamList` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/column/skillExam/skillExamList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2866-L2873`

## 一、页面概览

「职业技能认定」页（/column/skillExamList）是职业技能认定批次的列表与配置入口：按批次名称搜索、分页浏览批次，可新增/编辑批次、复制批次、切换上下线状态、删除批次，并从操作列进入报名列表、考评员、成绩、考评记录等子页面（均为独立路由，query 带 id 与 title）。左侧菜单项是否出现由后端 res.path 经 permission.js 动态重算 meta.hidden 决定，但已登录用户可凭 URL 直达（无 meta.adminPerm、无物理裁剪）。页面通过 /admin/skillExam/list 加载列表，写操作分 /admin/skillExam/copy、/admin/skillExam/online、/admin/skillExam/delete，「成绩」「考评记录」两个入口受 v-perm 按钮权限控制。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 职业技能认定」进入 /column/skillExamList，也可由已登录管理员直接输入 URL 访问；页内「添加批次」「编辑」跳 /column/skillExamEdit，操作列分别跳 /column/skillExamSignList、/column/skillExamExaminerList、/column/skillExamScoreList、/column/skillExamScoreLog。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/skillExamList`） · 静态隐藏：`False`
- 路由静态未声明隐藏（meta 仅有 title: '职业技能认定'，src/router/index.js#L2866-L2873），也未配置 meta.adminPerm；permission.js 第 42–44 行在 getAddRoute 中按后端返回的菜单路径重算 child.meta.hidden：无 adminPerm 时取 !checkPathExistence(role, route[i].path, path)，后端 res.path 下发 /column/skillExamList 时 hidden=false、左侧菜单显示，未下发时隐藏
- 该显隐只影响左侧导航渲染，不参与路由注册与 URL 直达判定；本路由不在 permission.js 第 105–111 行的硬编码隐藏名单内，也无其他硬编码隐藏覆盖

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 需要登录：不在 permission.js 第 135 行 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内；缺少 shId / adminId / Authorization 任一时 beforeEach 直接 next({ path: '/login', query })
- 登录后动态路由经 router.addRoutes 全量注册（permission.js#L116-L117），beforeEach 只在 to.matched 命中 meta.adminPerm 时按当前管理员级别拦截并重定向 /dashboard/home；本路由没有 meta.adminPerm、physicalRoutePruningGates 为空，后端菜单路径只影响左侧菜单显隐，不存在按后端菜单路径过滤 URL 直达的逻辑

### 2.3 页内控件门控（`uiElementGuards`）
- 「成绩」按钮与其左侧分隔线受 v-perm="'skillExam.score'" 控制，「考评记录」按钮与分隔线受 v-perm="'skillExam.scoreLog'" 控制；v-perm 指令在 bind 阶段用 store.state.chamberInfo.buttonPermission 是否包含该 action 判断，无权限时设置 el.style.display = 'none'（元素保留在 DOM 中但不可见，与 v-permission 的移除节点不同，src/common/vueUtils.js#L91-L98）
- 状态列按 scope.row.publishStatus 三元渲染并变色：为真显示「已上线」且 color: green，为假显示「已下线」且 color: orange，外层 el-tooltip content="点击切换上下线状态"、placement="top"
- 搜索框 el-input 使用 v-model.trim="title"、clearable、@input="iptSearch"（debounce 300ms）、@keyup.enter.native="search"
- 分页 :page-sizes="pageSizeArrayMixin"（由 main.js 全局注册的 commonMixins 提供 [10, 20, 50, 100]）、:current-page.sync="page"、:page-size.sync="size"、@current-change="handlePageChange"、@size-change="search"
- 批次表格 xhy-table 配置 highlight-current-row、stripe、empty-text="暂无职业技能认定批次"，操作列 width="370"、fixed="right"，列为序号/批次名称/考试时间/创建时间/状态/操作

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（list / copy / online / delete），均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 自动注入 shId 并附加 sign / signTimeStamp 的 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（mixin 的 created 先于组件自身 created 执行） → pageStateMixin 的 created 以 this.$route.fullPath 为 key 读取 this.$store.state.pageCommonState，并把该缓存对象中与组件 data 同名的字段回填到 this（本页为 page、size），用于返回本页时恢复上次分页位置。；结果：若 Vuex 中已有 /column/skillExamList 的分页缓存，则 page/size 先被恢复，随后组件 created 的首次 getList 会直接使用恢复后的页码与条数。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/column/skillExam/skillExamList.vue#L90`）
2. **[created]** 条件：无条件 → 组件 created 先设置 this.needSetDataKeyMixin = ['page', 'size']（供 beforeDestroy 回写缓存），随即调用 getList()：以 shId: this.$getShId()、page、size 组装参数，仅当 this.title 非空时追加 title，触发 GET /admin/skillExam/list；.then 中先复位 tableLoading，res.errno !== 0 时 this.$message.warning(res.errmsg) 后 return，否则写 this.list = data.list || []、this.total = data.total || 0。（覆盖 `callId`: column__skillExamList__c001__skillExamList）；结果：渲染批次表格与分页（空列表显示「暂无职业技能认定批次」）；请求异常由 .catch 兜底复位 tableLoading，不阻塞页面。 （证据：`src/views/column/skillExam/skillExamList.vue#L103-L106`, `src/views/column/skillExam/skillExamList.vue#L127-L145`, `src/views/column/skillExam/skillExamList.vue#L13-L14`）

## 四、用户核心交互流

### 按批次名称搜索职业技能认定批次（`flow_search_batch`）
- **触发入口**：`请输入批次名称搜索（输入框）` / `@input="iptSearch"（debounce 300ms）与 @keyup.enter.native="search"`（`src/views/column/skillExam/skillExamList.vue#L5-L6`）
- **前置条件**：输入停顿 300ms 后才由 debounce 触发一次 search，连续输入只发最后一次请求
  1. 条件：无条件 → search() 先 this.page = 1，再调用 getList()，getList 中仅当 this.title 非空才把 title 放进查询参数（GET /admin/skillExam/list）。 → 结果：列表按批次名称过滤并回到第 1 页，total 同步更新。 （`src/views/column/skillExam/skillExamList.vue#L114-L121`, `src/views/column/skillExam/skillExamList.vue#L127-L141`）

### 新增职业技能认定批次（`flow_add_batch`）
- **触发入口**：`添加批次` / `@click="handleAdd()"`（`src/views/column/skillExam/skillExamList.vue#L9`）
  1. 条件：无条件 → handleAdd 执行 this.$router.push({ path: '/column/skillExamEdit' })，不携带 query，进入新增态批次编辑页。 → 结果：跳转职业技能认定编辑页（新增批次）。 （`src/views/column/skillExam/skillExamList.vue#L147-L149`）

### 编辑已有批次（`flow_edit_batch`）
- **触发入口**：`编辑` / `@click="handleEdit(scope.row)"`（`src/views/column/skillExam/skillExamList.vue#L41`）
  1. 条件：无条件 → handleEdit 执行 this.$router.push({ path: '/column/skillExamEdit', query: { id: row.id } })，把批次 ID 以 query.id 传给编辑页。 → 结果：跳转编辑页并加载该批次配置。 （`src/views/column/skillExam/skillExamList.vue#L151-L153`）

### 切换批次上线/下线状态（`flow_toggle_online`）
- **触发入口**：`状态列「已上线 / 已下线」（或「更多」下拉的「上线 / 下线」项）` / `@click="toggleOnline(scope.row)"；下拉为 @command="command => handleMoreCommand(command, scope.row)" 且 command === 'toggleOnline'`（`src/views/column/skillExam/skillExamList.vue#L31-L34`, `src/views/column/skillExam/skillExamList.vue#L57`, `src/views/column/skillExam/skillExamList.vue#L188-L191`）
- **前置条件**：row.id 非空，否则 toggleOnline 内 if (!row.id) return 直接中止；无 v-perm 限制，任意可进入本页的管理员都能切换；切换目标状态由 !row.publishStatus 取反得出，没有二次确认
  1. 条件：无条件（row.id 非空） → toggleOnline 先 const publishStatus = !row.publishStatus，再以 id: row.id、publishStatus POST /admin/skillExam/online；按 res.errno 提示 res.errmsg 或「操作成功/操作失败」，errno === 0 时就地把 row.publishStatus = publishStatus 翻转（不重新拉列表）。（`callId`: column__skillExamList__c004__skillExamOnline） → 结果：该批次状态列文案与颜色立即切换为「已上线（绿）/已下线（橙）」，失败仅提示、状态不变。 （`src/views/column/skillExam/skillExamList.vue#L221-L229`）

### 复制批次（复制考卷与报名表单配置）（`flow_copy_batch`）
- **触发入口**：`操作列「更多」→「复制」` / `@command="command => handleMoreCommand(command, scope.row)" 且 command === 'copy' → handleCopy(row)`（`src/views/column/skillExam/skillExamList.vue#L51-L56`, `src/views/column/skillExam/skillExamList.vue#L188-L189`）
- **前置条件**：row.id 非空，否则 handleCopy 内 if (!row.id) return 直接中止；必须在 $confirm 中确认「确定复制批次【title】吗？将复制考卷与报名表单配置，不含考评员和报名考生」，取消则中断
  1. 条件：仅在 $confirm 确认后 → handleCopy 以 shId: this.$getShId()、id: row.id POST /admin/skillExam/copy；按 res.errno 提示 res.errmsg 或「复制成功/复制失败」，errno === 0 时把 page 置 1 并调用 getList() 刷新列表。（`callId`: column__skillExamList__c002__skillExamCopy） → 结果：生成一个不含考评员与报名考生的新批次，列表回到第 1 页并展示副本。 （`src/views/column/skillExam/skillExamList.vue#L198-L207`）

### 删除批次（`flow_delete_batch`）
- **触发入口**：`操作列「更多」→「删除」` / `@command="command => handleMoreCommand(command, scope.row)" 且 command === 'delete' → handleDelete(row)`（`src/views/column/skillExam/skillExamList.vue#L51-L58`, `src/views/column/skillExam/skillExamList.vue#L191`）
- **前置条件**：row.id 非空，否则 handleDelete 内 if (!row.id) return 直接中止；必须在 $confirm 中确认「确定删除批次【title】吗？删除后不可恢复！」，取消则中断
  1. 条件：仅在 $confirm 确认后 → handleDelete 以 id: row.id、shId: this.$getShId() POST /admin/skillExam/delete；.then 中按 res.errno 提示 res.errmsg 或「删除成功/删除失败」，errno === 0 时先 this.page = this.delUpdatePage({ oldPage: this.page, data: this.list }) 再 getList()。delUpdatePage 由 main.js 全局注册的 commonMixins 提供：当 data.length <= 1 且 oldPage > 1 时返回 oldPage - 1，避免删空后停在空页。（`callId`: column__skillExamList__c003__skillExamDelete） → 结果：批次被永久删除（不可恢复），列表按修正后的页码重新加载。 （`src/views/column/skillExam/skillExamList.vue#L209-L219`, `src/common/mixins/commonMixins.js#L67-L73`, `src/main.js#L62-L63`）

### 查看批次报名列表（`flow_open_sign_list`）
- **触发入口**：`报名列表` / `@click="goSignList(scope.row)"`（`src/views/column/skillExam/skillExamList.vue#L43`）
  1. 条件：无条件 → goSignList 执行 this.$router.push({ path: '/column/skillExamSignList', query: { id: row.id, title: row.title } })。 → 结果：进入该批次的报名列表页，query 携带批次 id 与名称。 （`src/views/column/skillExam/skillExamList.vue#L155-L160`）

### 查看/维护批次考评员（`flow_open_examiner_list`）
- **触发入口**：`考评员` / `@click="goExaminer(scope.row)"`（`src/views/column/skillExam/skillExamList.vue#L45`）
  1. 条件：无条件 → goExaminer 执行 this.$router.push({ path: '/column/skillExamExaminerList', query: { id: row.id, title: row.title } })。 → 结果：进入该批次考评员名单页（本页数据随后由考评员页自身 created 拉取）。 （`src/views/column/skillExam/skillExamList.vue#L162-L167`）

### 查看批次成绩列表（`flow_open_score_list`）
- **触发入口**：`成绩` / `@click="goScoreList(scope.row)"`（`src/views/column/skillExam/skillExamList.vue#L46-L47`）
- **前置条件**：需具备按钮权限 skillExam.score：v-perm="'skillExam.score'" 在无权限时把按钮与分隔线置 display: none
  1. 条件：仅在具备 skillExam.score 按钮权限、按钮可见时 → goScoreList 执行 this.$router.push({ path: '/column/skillExamScoreList', query: { id: row.id, title: row.title } })。 → 结果：进入该批次的成绩列表页。 （`src/views/column/skillExam/skillExamList.vue#L169-L174`）

### 查看批次考评记录（`flow_open_score_log`）
- **触发入口**：`考评记录` / `@click="goScoreLog(scope.row)"`（`src/views/column/skillExam/skillExamList.vue#L48-L49`）
- **前置条件**：需具备按钮权限 skillExam.scoreLog：v-perm="'skillExam.scoreLog'" 在无权限时把按钮与分隔线置 display: none
  1. 条件：仅在具备 skillExam.scoreLog 按钮权限、按钮可见时 → goScoreLog 执行 this.$router.push({ path: '/column/skillExamScoreLog', query: { id: row.id, title: row.title } })。 → 结果：进入该批次的考评记录页。 （`src/views/column/skillExam/skillExamList.vue#L176-L181`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__skillExamList__c001__skillExamList` | 初始化/加载 | `GET /admin/skillExam/list` | `b0f86979e16f4ffbf25495d143b0595cca10b8fe2b26c93e0f5ad5d2c6916915` | - | `src/views/column/skillExam/skillExamList.vue#L136` |
| `column__skillExamList__c002__skillExamCopy` | handleCopy | `POST /admin/skillExam/copy` | `c7b6766cb287d8744f345ea8fad77f703547cd3f27a0fc086efb647b199bc714` | if (!row.id) return | `src/views/column/skillExam/skillExamList.vue#L201` |
| `column__skillExamList__c003__skillExamDelete` | handleDelete | `POST /admin/skillExam/delete` | `f89e26e6ab4be62e204815c53e4295c4c9d3c2444670a57b300172a843fb176d` | if (!row.id) return | `src/views/column/skillExam/skillExamList.vue#L212` |
| `column__skillExamList__c004__skillExamOnline` | {{ scope.row.publishStatus ? '已上线' : '已下线' }} | `POST /admin/skillExam/online` | `7d15bf97a713973a8a4d00cee8f09c1889d4dac5b076b0a85d20e776dca08428` | if (!row.id) return | `src/views/column/skillExam/skillExamList.vue#L224` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__skillExamList__c001__skillExamList` | `data.list` | `list` | 是 | - | `src/views/column/skillExam/skillExamList.vue#L140` |
| `column__skillExamList__c001__skillExamList` | `data.total` | `total` | 是 | - | `src/views/column/skillExam/skillExamList.vue#L141` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `column__skillExamEdit`（参数：无，`src/views/column/skillExam/skillExamList.vue#L148`）
  - `push` → `column__skillExamEdit`（参数：id，`src/views/column/skillExam/skillExamList.vue#L152`）
  - `push` → `column__skillExamSignList`（参数：id, title，`src/views/column/skillExam/skillExamList.vue#L156-L159`）
  - `push` → `column__skillExamExaminerList`（参数：id, title，`src/views/column/skillExam/skillExamList.vue#L163-L166`）
  - `push` → `column__skillExamScoreList`（参数：id, title，`src/views/column/skillExam/skillExamList.vue#L170-L173`）
  - `push` → `column__skillExamScoreLog`（参数：id, title，`src/views/column/skillExam/skillExamList.vue#L177-L180`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：批次列表表格由共享组件 xhy-table 承载（ref="Table"、v-loading="tableLoading"、:data="list"、highlight-current-row、stripe、empty-text="暂无职业技能认定批次"），列定义经 #column 插槽注入，含 fixed="right" 的操作列。（`src/views/column/skillExam/skillExamList.vue#L13-L65`）
- **[route_navigation]** `column__skillExamSignList、column__skillExamExaminerList、column__skillExamScoreList、column__skillExamScoreLog`：操作列四个子页面入口分别以 $router.push 跳转，并统一携带 query.id（批次 ID）与 query.title（批次名称）；其中「成绩」「考评记录」两个入口额外受 v-perm 按钮权限控制。（`src/views/column/skillExam/skillExamList.vue#L155-L181`, `src/views/column/skillExam/skillExamList.vue#L46-L49`）
- **[route_navigation]** `column__skillExamEdit`：「添加批次」不带 query 跳编辑页（新增态），「编辑」带 query.id 跳编辑页（修改态），进入后由编辑页自行加载与保存批次配置。（`src/views/column/skillExam/skillExamList.vue#L147-L153`）
- **[vuex_write]** `Vuex:PAGE_COMMON_STATE`：pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin（本页为 ['page', 'size']）把当前页码与每页条数写入 this.$store.state.pageCommonState[$route.fullPath]，commit('PAGE_COMMON_STATE', [key, {...old, ...pageStateObj}])，用于下次进入本页时恢复分页。（`src/common/pageStateMixin.js#L22-L39`, `src/views/column/skillExam/skillExamList.vue#L104`）

- **边界/异常**：GET /admin/skillExam/list 返回 errno !== 0 → 先复位 tableLoading，再 this.$message.warning(res.errmsg) 并 return，list / total 保持旧值（首次进入为空数组与 0）。（`src/views/column/skillExam/skillExamList.vue#L136-L141`）
- **边界/异常**：list 请求异常（网络/拦截器 reject） → .catch 中仅把 tableLoading 复位为 false，本页不再额外提示（错误提示由全局 Axios 响应拦截器统一处理），列表保持旧数据。（`src/views/column/skillExam/skillExamList.vue#L142-L144`）
- **边界/异常**：复制 / 删除批次时在 $confirm 点取消 → Element UI 的 $confirm 以 'cancel' reject，await 处的异常中断 handleCopy / handleDelete：不发出 copy / delete 请求、不产生副本、不刷新列表。两个 async 方法都没有 catch，reject 的 Promise 由 Vue 事件处理器的 Promise/async 兜底转给 Vue.config.errorHandler，而 watchError 对 $confirm / $msgbox 取消产生的 'cancel' / 'close' 做了静默过滤（不上报、也不提示），页面不刷新列表。（`src/views/column/skillExam/skillExamList.vue#L198-L201`, `src/views/column/skillExam/skillExamList.vue#L209-L211`）
- **边界/异常**：copy / delete / online 请求在网络或 HTTP 层 reject（区别于 HTTP 成功但 errno !== 0 的业务失败） → 三处调用链都只按 resolve 回的 res.errno 分支处理、自身没有 catch：handleCopy 中 await skillExamCopy 抛出后，其后的 $message 提示与 errno === 0 的刷新分支不执行；handleDelete 的 .then 整块不执行（无页内提示、不刷新、页码不变）；toggleOnline 中 await skillExamOnline 抛出后不提示也不翻转 row.publishStatus。页内提示仅由全局 Axios 响应拦截器负责（一般网络 / HTTP 错误提示「后台不能连接，请检查网络或联系协会易系统管理员」，401 / 556 走登录过期流程）；这些 async 方法的 reject 由 Vue 事件处理器的 Promise/async 兜底转给 Vue.config.errorHandler（watchError 上报 saveExceptionLog），页面自身既不提示也不回滚状态。业务失败（errno !== 0）仍会 resolve，按页内提示逻辑处理。（`src/views/column/skillExam/skillExamList.vue#L198-L219`, `src/views/column/skillExam/skillExamList.vue#L221-L229`, `src/plugins/axios.js#L177-L196`, `src/plugins/axios.js#L287-L351`）
- **边界/异常**：删除的是当前页最后一条数据且 page > 1 → delUpdatePage({ oldPage: this.page, data: this.list }) 返回 this.page - 1，随后 getList() 重新加载上一页，避免停留在空页。（`src/views/column/skillExam/skillExamList.vue#L214-L217`, `src/common/mixins/commonMixins.js#L67-L73`）
- **边界/异常**：「更多」下拉收到 copy / toggleOnline / delete 之外的 command → handleMoreCommand 的三个 if 均不命中，方法静默返回，不弹提示也不发请求。（`src/views/column/skillExam/skillExamList.vue#L188-L192`）
- **边界/异常**：状态列点击的行 row.id 为空 → toggleOnline 内 if (!row.id) return 直接中止，不发 /admin/skillExam/online，状态文案不变。（`src/views/column/skillExam/skillExamList.vue#L221-L224`）
- **边界/异常**：当前协会未授予 skillExam.score / skillExam.scoreLog 按钮权限 → 「成绩」「考评记录」按钮及各自前面的分隔线被 v-perm 置 display: none，用户看不到入口；对应 goScoreList / goScoreLog 方法本身不再做二次权限校验（仅靠按钮隐藏）。（`src/views/column/skillExam/skillExamList.vue#L46-L49`, `src/common/vueUtils.js#L91-L98`）
- **边界/异常**：本页 mixins 只显式引入 @/common/mixin.js 与 pageStateMixin，但模板用到 pageSizeArrayMixin、脚本用到 this.delUpdatePage → 两者都来自 main.js 中 Vue.mixin(commonMixins) 的全局注入（pageSizeArrayMixin = [10, 20, 50, 100]，delUpdatePage 见 commonMixins#L67-L73）；若全局注册被移除，分页条数与删除后的页码修正会同时失效。（`src/main.js#L62-L63`, `src/common/mixins/commonMixins.js#L9`, `src/common/mixins/commonMixins.js#L67-L73`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：批次表格由共享组件 xhy-table 承载（impactCertainty=confirmed），本页只通过 #column 插槽注入列定义并传 :data / v-loading / highlight-current-row / stripe；组件内部对空态、固定列、行高亮的具体实现不在本页切片内展开。（`src/views/column/skillExam/skillExamList.vue#L13-L65`）
- **[runtime_dependent]**（`refId=None`）：搜索框 @input 走 debounce 300ms，实际请求次数与时序取决于用户输入节奏，无法静态确定；此外 v-perm 依赖 store.state.chamberInfo.buttonPermission 的运行期返回，按钮是否可见取决于当前协会的按钮权限配置。（`src/views/column/skillExam/skillExamList.vue#L119-L121`, `src/common/vueUtils.js#L86-L98`）
