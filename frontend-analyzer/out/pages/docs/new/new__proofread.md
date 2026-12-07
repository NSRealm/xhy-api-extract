# `/new/proofread` — 信息发布 > 审校结果

- **`pageId`**：`new__proofread` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/news/newsProofread.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L780-L787`

## 一、页面概览

「审校结果」页（/new/proofread，路由 name newsProofread）位于「信息发布 -> 审校结果」，是公众号文章 AI 审校任务的结果查看页：顶部按文章标题、状态（1 处理中 / 2 完成 / 3 失败）、来源（1 编辑同步 / 2 编辑异步 / 3 批量）筛选，页首显示记录数、表格展示序号、文章标题、来源、状态、问题数、操作人与时间，点击行打开右侧 420px「审校结果」抽屉逐条查看疑似问题词、审校类型、修改建议与上下文高亮。页面直接调用 3 个后端接口：POST /admin/infoApp/article/proofread/taskList（列表）、POST /admin/infoApp/article/proofread/taskSync（同步单个处理中任务）、GET /admin/infoApp/article/proofread/taskDetail（抽屉详情），抽屉内「去修改」再 push 到 /new/NewsEventsEdit 携带 id 与 proofreadTaskId。左侧菜单显隐由 permission.js 按后端 res.path 重算，但不影响已登录管理员 URL 直达。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 审校结果」进入 /new/proofread（asyncRouterMap 动态路由，路由 name 为 newsProofread，路径由父级 /new 与子级 proofread 拼成），已登录管理员也可直接在地址栏访问；上游入口还包括「新闻动态」列表页（/new/NewsEvents）「更多功能」下拉中的「智能审校结果」项（v-if="proofreadEnabled"，command=7）与文章编辑页（/new/NewsEventsEdit）审校面板中的「查看审校任务结果」按钮（v-if="proofreadAsync"），二者均 push /new/proofread；抽屉内「去修改」会跳到 /new/NewsEventsEdit 继续编辑文章。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/proofread`） · 静态隐藏：`False`
- 静态路由表未声明隐藏标记（staticHidden: false，本路由 meta 只有 { title: '审校结果' }）
- 该路由没有配置 meta.adminPerm，故 permission.js 第 42–44 行按后端菜单数据重算 hidden 时走 !checkPathExistence(role, route[i].path, path) 分支：后端返回的菜单路径包含 /new/proofread 时左侧菜单显示，未返回时隐藏；此重算仅影响左侧导航显隐
- 该路由不在 permission.js 的硬编码隐藏覆盖名单内（hardcodedHiddenOverrides 为空）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为真且不在 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内：permission.js 中 whiteList.includes(to.path) 不成立，缺少 shId / adminId / Authorization 任一项时强制 next({path: '/login'})
- 登录后由 loadChamberRoutes → router.addRoutes 全量注册动态路由；beforeEach 只做两处拦截，一是登录态，二是 to.matched[].meta.adminPerm 低于当前管理员级别时 next({path: '/dashboard/home', replace: true})；本路由无 meta.adminPerm，故已登录管理员可直达，不依据后端菜单路径拦截 URL 直达
- physicalRoutePruningGates 为空：不存在按产品级别或分会裁剪路由的物理门禁

### 2.3 页内控件门控（`uiElementGuards`）
- 行内同步图标仅在 v-if="scope.row.status === 1"（处理中）时渲染，图标类名随 :class="syncingId === scope.row.id ? 'el-icon-loading' : 'el-icon-refresh'" 切换，title 为「同步任务状态」
- 状态列 el-tooltip 的失败原因浮层仅在 :disabled 为假时可用，条件为 :disabled="scope.row.status !== 3 || !scope.row.failMessage"，即只有 status === 3 且 failMessage 非空才会弹出
- 抽屉底部「去修改」区块仅在 v-if="detail.articleId && detail.articleTitle !== '文章已删除'" 成立时渲染
- 抽屉内失败原因提示块仅在 v-if="detail.failMessage && detail.status === 3" 时展示；无审校条目时展示「暂无审校条目」（v-if="!detail.items.length"）
- 审校卡片的「建议」行仅在 v-if="item.suggestion" 时展示，上下文行仅在 v-if="item.context" 时渲染（经 proofreadContextHtml 转义后以 v-html 输出）
- 页面无按会员类型 / 产品级别 / 分会的按钮级门禁：uiElementGuards 的 productLevelGates、branchGates、featureFlags 均为空

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 条接口（/admin/infoApp/article/proofread/taskList、/admin/infoApp/article/proofread/taskSync、/admin/infoApp/article/proofread/taskDetail）均精确命中 xhy-info-service 后端契约，鉴权级别为 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager，即请求须携带 Bearer Token 并经 TokenAuthenticationManager 校验身份；全局 Axios 请求拦截器从 getAuthorization() 注入 Authorization 头、附加 X-CONSOLE-VERSION；handleCommonParams 在参数缺失时补 shId，仅在存在分会身份（本地 haveBranch 与 branchId 均为真值）且未显式传 branchId 时才补 branchId；post/json/get 请求统一以 MD5 计算 sign 并附加 signTimeStamp 头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子调用 this.getList()：先以 {page: this.page, size: this.size}（初始 page=1、size=10）为参数，再仅在 this.title 为真时追加 title、仅在 this.status !== '' && this.status !== null 时追加 status、仅在 this.triggerType !== '' && this.triggerType !== null 时追加 triggerType，随后 await proofreadTaskList(params) 发起 POST /admin/infoApp/article/proofread/taskList。（覆盖 `callId`: new__proofread__c001__proofreadTaskList）；结果：errno !== 0 时 $message.warning(res.errmsg) 并直接 return，list 保持 []、total 保持 0；成功时把 res.data.list 逐行补序号 index = (this.page - 1) * this.size + index + 1 写入 list，并把 res.data.total || 0 写入 total（页首「记录数：N」）。 （证据：`src/views/publish/news/newsProofread.vue#L95-L97`, `src/views/publish/news/newsProofread.vue#L106-L119`, `src/views/publish/news/newsProofread.vue#L81-L93`）

## 四、用户核心交互流

### 按标题 / 状态 / 来源筛选审校记录（`flow_search_by_filters`）
- **触发入口**：`文章标题输入框、状态下拉、来源下拉` / `@input="search"（标题）与 @change="search"（状态、来源）`（`src/views/publish/news/newsProofread.vue#L6`, `src/views/publish/news/newsProofread.vue#L7-L16`）
- **前置条件**：三个筛选项均可 clearable，清空即视为该条件不参与查询（对应 title 为假 / status === '' 、triggerType === '' 时不追加参数）
  1. 条件：无条件 → 输入标题或切换状态/来源即调用 search()：先把 this.page 重置为 1，再调用 getList()，以 {page: 1, size} + 已选筛选项重新请求 proofreadTaskList。（`callId`: new__proofread__c001__proofreadTaskList） → 结果：列表与记录数按新条件刷新，行序号从 1 重新计算；errno !== 0 时仅提示 res.errmsg 且列表不变。 （`src/views/publish/news/newsProofread.vue#L99-L102`, `src/views/publish/news/newsProofread.vue#L106-L119`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@size-change="getList"、@current-change="getList"`（`src/views/publish/news/newsProofread.vue#L43-L46`）
- **前置条件**：列表请求成功且 total 大于 0；分页器通过 :current-page.sync="page" / :page-size.sync="size" 双向绑定页码与每页条数
  1. 条件：无条件 → 切换页码或每页条数后直接调用 getList()（不经过 search()，因此不会把 page 重置为 1），以新的 page / size 重新请求 proofreadTaskList。（`callId`: new__proofread__c001__proofreadTaskList） → 结果：列表按新页码/条数刷新，行序号 index = (page - 1) * size + index + 1 随之重算。 （`src/views/publish/news/newsProofread.vue#L43-L46`, `src/views/publish/news/newsProofread.vue#L113-L118`）

### 同步处理中任务的审校状态（`flow_sync_task_status`）
- **触发入口**：`同步任务状态（行内刷新图标）` / `@click.stop="syncTask(scope.row)"`（`src/views/publish/news/newsProofread.vue#L31-L35`）
- **前置条件**：该行 v-if="scope.row.status === 1"（处理中）才渲染同步图标；this.syncingId 为空——同一时刻只允许一个同步请求，if (this.syncingId) return 会丢弃重复点击；图标使用 @click.stop，点击不会触发表格 @row-click 打开抽屉
  1. 条件：仅在 this.syncingId 为空时 → 先把 this.syncingId 置为当前行 id（图标切换为 el-icon-loading），再 await proofreadTaskSync(row.id) 发起 POST /admin/infoApp/article/proofread/taskSync，页面只传行 id（shId 等公共参数由全局 Axios 补齐）。（`callId`: new__proofread__c002__proofreadTaskSync） → 结果：errno !== 0 时 $message.warning(res.errmsg) 并 return（finally 仍会把 syncingId 清空、图标恢复），当前行数据不变。 （`src/views/publish/news/newsProofread.vue#L123-L128`, `src/views/publish/news/newsProofread.vue#L136-L138`）
  2. 条件：仅在 res.errno === 0 时 → 把 res.data 的 status / itemCount / failMessage 回写到当前行，并按 data.status 分支提示：=== 1 走 $message.info('仍在处理中')，=== 2 走 $message.success('审校已完成')，=== 3 走 $message.warning(data.failMessage || '审校失败')。 → 结果：表格状态标签与问题数即时更新；状态变为 2 或 3 后该行的同步图标因 v-if="scope.row.status === 1" 不再渲染，无法再次同步。 （`src/views/publish/news/newsProofread.vue#L129-L135`, `src/views/publish/news/newsProofread.vue#L26-L37`）

### 打开审校结果详情抽屉（`flow_open_detail`）
- **触发入口**：`点击表格行` / `@row-click="openDetail"`（`src/views/publish/news/newsProofread.vue#L20`）
- **前置条件**：列表已加载出行数据；行内同步图标使用 @click.stop，点它不会触发行点击；其余单元格点击均进入本流
  1. 条件：无条件 → 点击行执行 openDetail(row)：以行 id 调用 proofreadTaskDetail(row.id)，即 GET /admin/infoApp/article/proofread/taskDetail（页面只传行 id，契约未提取到额外请求字段；shId 由全局 Axios 补齐）。（`callId`: new__proofread__c003__proofreadTaskDetail） → 结果：errno !== 0 时 $message.warning(res.errmsg) 并 return，抽屉不打开、detail 保持上次值。 （`src/views/publish/news/newsProofread.vue#L140-L143`）
  2. 条件：仅在 res.errno === 0 时 → this.detail = res.data || {items: []}，若 detail.items 缺失则补空数组，随后 detailVisible = true 打开右侧 420px「审校结果」抽屉。 → 结果：抽屉标题右侧展示「可能存在共 {{ detail.items.length }} 条」，正文渲染 detail.articleTitle、detail.message、失败原因，并按 detail.items 逐条渲染问题词 content（颜色取自 errorCategory）、审校类型 inspectType || '审校'、修改建议 suggestion 与上下文高亮。 （`src/views/publish/news/newsProofread.vue#L143-L145`, `src/views/publish/news/newsProofread.vue#L48-L67`）

### 从审校结果跳转文章编辑（`flow_go_edit`）
- **触发入口**：`去修改` / `@click="goEdit"`（`src/views/publish/news/newsProofread.vue#L68-L70`）
- **前置条件**：抽屉已打开且 detail.articleId 为真；detail.articleTitle !== '文章已删除'（文章已删除时按钮不渲染，无法跳转）
  1. 条件：无条件 → 点击「去修改」执行 goEdit()：this.$router.push({path: '/new/NewsEventsEdit', query: {id: this.detail.articleId, proofreadTaskId: this.detail.id}})，把文章 id 与审校任务 id 带到文章编辑页。 → 结果：离开审校结果页进入文章编辑页（new__NewsEventsEdit）：query.id 用于定位文章；编辑页读取 query.proofreadTaskId 存入 pendingProofreadTaskId，在文章详情与编辑器就绪后由 tryOpenCarriedProofread() 自动打开审校面板并调用 proofreadTaskDetail(taskId) 载入该任务的审校结果（只读展示，不改动正文）。 （`src/views/publish/news/newsProofread.vue#L147-L152`, `src/views/publish/news/newsProofread.vue#L68-L70`, `src/views/publish/news/newsEventsEdit.vue#L586-L587`, `src/views/publish/news/newsEventsEdit.vue#L937-L946`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__proofread__c001__proofreadTaskList` | 初始化/加载 | `POST /admin/infoApp/article/proofread/taskList` | `be7b6446ac817073a9de42f87f99060a59953e0a9ffc578abd4b73b4c20b836e` | - | `src/views/publish/news/newsProofread.vue#L111` |
| `new__proofread__c002__proofreadTaskSync` | 同步任务状态 | `POST /admin/infoApp/article/proofread/taskSync` | `a7232ab5940041344042e52dff18ab9a98c46bdff12df0676ea8327838db5664` | if (this.syncingId) return | `src/views/publish/news/newsProofread.vue#L127` |
| `new__proofread__c003__proofreadTaskDetail` | openDetail | `GET /admin/infoApp/article/proofread/taskDetail` | `f0568342807b4967b0f660d9df16b7dbcaa1c6a9e98a9998fdb2a4d25e0b5bc0` | - | `src/views/publish/news/newsProofread.vue#L141` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__proofread__c001__proofreadTaskList` | `data.list` | `list` | 是 | - | `src/views/publish/news/newsProofread.vue#L113` |
| `new__proofread__c001__proofreadTaskList` | `data.total` | `total` | 是 | - | `src/views/publish/news/newsProofread.vue#L118` |
| `new__proofread__c002__proofreadTaskSync` | `data.status` | `status` | 是 | - | `src/views/publish/news/newsProofread.vue#L130` |
| `new__proofread__c002__proofreadTaskSync` | `data.itemCount` | `itemCount` | 是 | - | `src/views/publish/news/newsProofread.vue#L131` |
| `new__proofread__c002__proofreadTaskSync` | `data.failMessage` | `failMessage` | 是 | - | `src/views/publish/news/newsProofread.vue#L132` |
| `new__proofread__c002__proofreadTaskSync` | `data.status` | `status` | 是 | - | `src/views/publish/news/newsProofread.vue#L133` |
| `new__proofread__c002__proofreadTaskSync` | `data.status` | `status` | 是 | - | `src/views/publish/news/newsProofread.vue#L134` |
| `new__proofread__c002__proofreadTaskSync` | `data.status` | `status` | 是 | - | `src/views/publish/news/newsProofread.vue#L135` |
| `new__proofread__c002__proofreadTaskSync` | `data.failMessage` | `failMessage` | 是 | - | `src/views/publish/news/newsProofread.vue#L135` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `new__NewsEventsEdit`（参数：id, proofreadTaskId，`src/views/publish/news/newsProofread.vue#L148-L151`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/infoApp/article/proofread/taskSync`：向审校服务同步单个处理中任务的最新结果（POST，页面只传行 id，shId 由全局 Axios 补齐），成功后把 status / itemCount / failMessage 回写该行并弹出状态提示，属页面内唯一的写操作。（`src/views/publish/news/newsProofread.vue#L123-L138`）
- **[route_navigation]** `new__NewsEventsEdit`：抽屉「去修改」通过 this.$router.push({path: '/new/NewsEventsEdit', query: {id, proofreadTaskId}}) 跳转文章编辑页。（`src/views/publish/news/newsProofread.vue#L147-L152`）
- **[other]** `el-drawer「审校结果」`：详情抽屉为本页内联 el-drawer（custom-class="proofread-drawer"、size="420px"、:visible.sync="detailVisible"），不经过全局抽屉注册表；正文的上下文块以 v-html 渲染经 escapeProofreadHtml 转义后的 HTML 片段。（`src/views/publish/news/newsProofread.vue#L48-L54`, `src/views/publish/news/newsProofread.vue#L184-L194`）

- **边界/异常**：任一接口返回 errno !== 0 → 列表、同步、详情三处均先判断 res.errno !== 0 再 return this.$message.warning(res.errmsg)：列表不刷新、行数据不回写、抽屉不打开，避免把错误响应当数据渲染。（`src/views/publish/news/newsProofread.vue#L112`, `src/views/publish/news/newsProofread.vue#L128`, `src/views/publish/news/newsProofread.vue#L142`）
- **边界/异常**：协同/重复点击同步图标（this.syncingId 非空） → if (this.syncingId) return 直接丢弃本次点击，不会并发提交 taskSync；finally 中 syncingId = '' 保证请求结束后可再次同步。（`src/views/publish/news/newsProofread.vue#L124-L125`, `src/views/publish/news/newsProofread.vue#L136-L138`）
- **边界/异常**：行状态非失败或缺少 failMessage → el-tooltip 的 :disabled="scope.row.status !== 3 || !scope.row.failMessage"，因此只有 status === 3 且 failMessage 非空才弹出失败原因浮层，其余状态下悬停无浮层。（`src/views/publish/news/newsProofread.vue#L28-L30`）
- **边界/异常**：详情返回的 items 为空或缺字段 → detail.items 缺失时补空数组，抽屉正文展示「暂无审校条目」；detail.message 与 detail.failMessage（且 status === 3）各自仅在非空时展示。（`src/views/publish/news/newsProofread.vue#L143-L145`, `src/views/publish/news/newsProofread.vue#L57-L59`）
- **边界/异常**：审校条目缺少 context 或 content 未出现在 context 中 → proofreadContextHtml 中 at = context.indexOf(content)，当 context 为空或 at < 0 时退回 escapeProofreadHtml(context || content) 整段原样输出（不做高亮），避免把未命中的片段错误高亮。（`src/views/publish/news/newsProofread.vue#L184-L191`）
- **边界/异常**：文章已删除或缺失 articleId → detail.articleTitle === '文章已删除' 或 detail.articleId 为空时抽屉底部「去修改」整块不渲染，用户无法跳转文章编辑页。（`src/views/publish/news/newsProofread.vue#L68-L70`）
- **边界/异常**：taskList / taskSync / taskDetail 请求被拒绝（网络或 HTTP 异常） → getList、syncTask、openDetail 均没有 catch：axios 响应拦截器先弹全局「后台不能连接…」错误提示并 reject；getList 的 await 之后不再执行（列表保持原状，生命周期里的 rejection 未处理）、syncTask 的 finally 仍把 syncingId 清空但 await 之后的提示与行回写不执行、openDetail 的抽屉不会打开；三处 rejection 均未捕获。（`src/views/publish/news/newsProofread.vue#L106-L119`, `src/views/publish/news/newsProofread.vue#L123-L138`, `src/views/publish/news/newsProofread.vue#L140-L146`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：审校条目的高亮颜色取决于后端返回的 item.errorCategory：'2' → #fa8c16、'3' → #d48806、'4' → #1890ff、'5' → #722ed1，其余（含空值）统一回退 #f5222d；该映射与 item.inspectType 文案均直接来自 taskDetail 响应，前端不做枚举校验，故实际配色与类型标签需以运行时数据为准。（`src/views/publish/news/newsProofread.vue#L172-L183`, `src/views/publish/news/newsProofread.vue#L62-L63`）
- **[other]**（`refId=None`）：taskDetail 的请求参数在源码中为位置参数 proofreadTaskDetail(row.id)（GET query），契约的 requestFieldsPassed 为空数组，故未在叙述中枚举字段名；statusText 另支持 status === 0 显示「待提交」，但筛选下拉只提供 1/2/3 三项，0 态只能由后端数据带出。（`src/views/publish/news/newsProofread.vue#L140-L146`, `src/views/publish/news/newsProofread.vue#L159-L165`）
