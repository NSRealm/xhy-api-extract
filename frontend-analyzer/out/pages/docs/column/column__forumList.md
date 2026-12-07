# `/column/forumList` — 平台版块 > 论坛管理

- **`pageId`**：`column__forumList` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/forum/forumList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2822-L2829`

## 一、页面概览

「论坛管理」页（/column/forumList）位于「平台版块 -> 论坛管理」，是论坛帖子的运营列表：顶部显示帖子总数、按分类下拉筛选并提供「分类管理」入口，表格用共享组件 xhy-table 展示序号、标题、分类（由分类 ID 映射名称）、作者、发布时间、置顶状态与操作列，底部为 el-pagination 分页。created 中按源码顺序连续发起两个无 await 阻塞的请求：GET /admin/forum/category/list 取分类字典、GET /admin/forum/topic/list 取分页帖子列表；筛选、翻页、改页长与删除/置顶成功后都会重新调用 getList。页面有三条跨页跳转：goToCategory → /column/forumCategory（column__forumCategory）、handleEdit → /column/forumDetail?id=（column__forumDetail）、handleComment → /column/forumReply?topicId=&title=（column__forumReply）。左侧菜单显隐由 permission.js 第 42–44 行按后端 res.path 动态重算 meta.hidden，已登录管理员可 URL 直达且无 adminPerm 限制。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「平台版块 -> 论坛管理」进入 /column/forumList；也可由已登录管理员直接通过 URL 访问。本页是论坛相关页面的枢纽：行内「编辑」跳 /column/forumDetail、「评论」跳 /column/forumReply、顶部「分类管理」跳 /column/forumCategory。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/forumList`） · 静态隐藏：`False`
- 静态路由表未声明 hidden（src/router/index.js 第 2822–2829 行 meta 仅有 title「论坛管理」），也未配置 meta.adminPerm，因此静态默认可见。
- 运行时由 permission.js 第 31–53 行的 getAddRoute 重算 child.meta.hidden：本路由无 meta.adminPerm，走第 44 行的 !checkPathExistence(role, '/column', '/column/forumList') 分支——后端返回到当前管理员角色菜单的 res.path 含 /column/forumList 时左侧菜单显示，未含时隐藏；父级「平台版块」的 hidden 由子级是否有可见项决定（第 45–49 行）。
- 上述重算只影响左侧导航显隐；permission.js 第 11 行的产品黑名单 productNot 为空数组，proRouter 不会裁剪本路由。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList（'/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'）内，进入前须通过登录态校验。
- getShId()、getAdminId()、getAuthorization() 任一为空时，beforeEach 第 160–168 行重定向到 /login（localStorage.hiddenXhy === '1' 时附带 query.type=1），未登录无法进入本页。
- 登录后动态路由经 router.addRoutes 全量注册，beforeEach 第 170–178 行仅在 to.matched 中存在 meta.adminPerm 且当前管理员级别不足时重定向 /dashboard/home；本路由无 meta.adminPerm，因此不拦截 URL 直达，也不按后端菜单路径拦截直达。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「帖子数量：{{ page.total }}」取自列表接口返回的 total（Number(res.data.total || 0)），而非当前页条数。
- 分类筛选为 el-select v-model="searchForm.categoryId" clearable placeholder「请选择分类」、宽度 150px，选项来自 categoryOptions（v-for item，:label="item.name"、:value="item.id"）；原「标题」搜索输入框在模板第 18–20 行被注释掉，本页只能按分类筛选。
- 「置顶」列渲染 el-tag，:type="scope.row.isTop ? 'success' : 'info'"，文案 {{ scope.row.isTop ? '已置顶' : '未置顶' }}，并带 cursor: pointer 作为可点击开关。
- 「分类」列通过 getCategoryName(scope.row.categoryId) 在 categoryOptions 中按 id 反查名称，找不到时显示空串。
- 表格使用共享组件 xhy-table，class 含 xhy-show-empty-wrap 以展示空状态；操作列 fixed="right"，三个按钮「编辑」「评论」「删除」均无条件渲染。
- 分页 el-pagination :page-sizes="[10, 20, 30, 50]"，layout="total, sizes, prev, pager, next"，只有 :current-page.sync，page.size 由 handleSizeChange 手动赋值。
- 模板中无按钮级权限判断（无 v-if / v-permission / :disabled 条件），所有已登录管理员均可筛选、置顶、编辑、评论、删除。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 处前端调用点全部命中后端契约（共 5 条路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（与第 2 步按源码顺序同步发起、无 await 阻塞、异步并发完成） → created 钩子（第 122–125 行）先调用 this.getCategoryList()，其中 await getForumCategoryList({ shId: this.$getShId() })，即 GET /admin/forum/category/list，为分类筛选与「分类」列名称映射提供字典。（覆盖 `callId`: column__forumList__c001__getForumCategoryList）；结果：res.errno === 0 时 this.categoryOptions = res.data || []，分类下拉选项与表格「分类」列名称同步可用；errno !== 0 时提示 res.message；请求异常时 catch 内 console.error('获取分类列表失败:', error) 吞掉，分类区为空。 （证据：`src/views/column/forum/forumList.vue#L122-L124`, `src/views/column/forum/forumList.vue#L132-L141`, `src/api/forum.js#L3-L6`）
2. **[created]** 条件：无条件（紧接第 1 步同步发起，无 await 阻塞） → 调用 this.getList()：先把 this.loading 置 true，再组装 { pageNum: this.page.current, pageSize: this.page.size, categoryId: this.searchForm.categoryId, shId: this.$getShId() } 并 await getForumTopicList(params)，即 GET /admin/forum/topic/list。（覆盖 `callId`: column__forumList__c002__getForumTopicList）；结果：errno === 0 时 this.tableData = res.data.list || []、this.page.total = Number(res.data.total || 0)，表格与「帖子数量」刷新；errno !== 0 时提示 res.message；finally 中无条件把 loading 置回 false。 （证据：`src/views/column/forum/forumList.vue#L124`, `src/views/column/forum/forumList.vue#L146-L166`, `src/api/forum.js#L29-L32`）

## 四、用户核心交互流

### 按分类筛选帖子列表（`flow_filter_by_category`）
- **触发入口**：`请选择分类（el-select，clearable）` / `@change="handleSearch"`（`src/views/column/forum/forumList.vue#L7-L14`）
- **前置条件**：categoryOptions 已由 GET /admin/forum/category/list 加载（为空时下拉无可选项）
  1. 条件：无条件 → 选择或清空分类后触发 handleSearch()：先把 this.page.current 重置为 1，再调用 this.getList()，以 searchForm.categoryId 作为 categoryId 参数请求 GET /admin/forum/topic/list。（`callId`: column__forumList__c002__getForumTopicList） → 结果：列表切回第 1 页并只显示该分类的帖子；clearable 清空后 categoryId 为空串，等同于不过滤，页码同样回到 1。 （`src/views/column/forum/forumList.vue#L168-L172`, `src/views/column/forum/forumList.vue#L147-L160`）

### 翻页与切换每页条数（`flow_paginate`）
- **触发入口**：`el-pagination（页码与每页条数）` / `@size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/column/forum/forumList.vue#L84-L93`）
- **前置条件**：列表已加载（page.total 非 0 时才会出现可点页码）
  1. 条件：无条件 → 改变每页条数时 handleSizeChange(val) 执行 this.page.size = val 后调用 this.getList()；改变页码时 handleCurrentChange(val) 执行 this.page.current = val 后调用 this.getList()。两者都以新的 pageNum(page.current) / pageSize(page.size) 请求 GET /admin/forum/topic/list。（`callId`: column__forumList__c002__getForumTopicList） → 结果：表格按新分页参数重新渲染，page.total 由接口返回的 total 回写；切页长不会自动回到第 1 页（current 保持原值）。 （`src/views/column/forum/forumList.vue#L207-L216`, `src/views/column/forum/forumList.vue#L150-L160`）

### 置顶 / 取消置顶帖子（`flow_toggle_top`）
- **触发入口**：`置顶状态标签（文案「已置顶」/「未置顶」）` / `@click="handleTop(scope.row)"`（`src/views/column/forum/forumList.vue#L65-L68`）
- **前置条件**：点击前按行状态计算动作：const action = row.isTop ? '取消置顶' : '置顶'；弹出 this.$confirm(`确认${action}该帖子吗？`, '提示', { type: 'warning' }) 二次确认，取消则不发起请求
  1. 条件：仅在 $confirm 确认（resolve）后 → handleTop(row) 用 const api = row.isTop ? cancelTopForumTopic : topForumTopic 动态选择接口：已置顶行调用 GET /admin/forum/topic/untop，未置顶行调用 GET /admin/forum/topic/top，均只显式传 { id: row.id, shId: this.$getShId() }。（`callId`: column__forumList__c004__cancelTopForumTopic, column__forumList__c005__topForumTopic） → 结果：按 res.errno 选择 this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示；errno === 0 时调用 this.getList() 刷新列表，使标签文案在「已置顶」与「未置顶」之间切换。 （`src/views/column/forum/forumList.vue#L218-L234`, `src/api/forum.js#L49-L57`）

### 编辑帖子内容（跳转论坛详情）（`flow_edit_topic`）
- **触发入口**：`编辑` / `@click="handleEdit(scope.row)"`（`src/views/column/forum/forumList.vue#L76`）
- **前置条件**：表格中已存在该帖子行
  1. 条件：无条件 → handleEdit(row) 执行 this.$router.push({ path: '/column/forumDetail', query: { id: row.id } })，跳转论坛详情页 column__forumDetail 并携带帖子 ID。 → 结果：离开列表进入 /column/forumDetail?id=xxx；详情页据此请求帖子详情并允许修改标题、分类与正文。本页无 keep-alive（Home.vue 第 183–186 行的 keep-alive 被注释、router-view 以 $route.name 作 key），返回列表时组件重新创建、created 再次请求 getList，改动随即可见。 （`src/views/column/forum/forumList.vue#L173-L181`, `src/views/Home.vue#L183-L186`）

### 查看/管理帖子评论（跳转评论列表）（`flow_comment_topic`）
- **触发入口**：`评论` / `@click="handleComment(scope.row)"`（`src/views/column/forum/forumList.vue#L77`）
- **前置条件**：表格中已存在该帖子行
  1. 条件：无条件 → handleComment(row) 执行 this.$router.push({ path: '/column/forumReply', query: { topicId: row.id, title: row.title } })，携带帖子 ID 与标题跳转评论列表页。 → 结果：进入 /column/forumReply?topicId=xxx&title=xxx，评论列表页以该 topicId 拉取评论；title 仅用于展示上下文。 （`src/views/column/forum/forumList.vue#L182-L191`）

### 删除帖子（`flow_delete_topic`）
- **触发入口**：`删除` / `@click="handleDelete(scope.row)"`（`src/views/column/forum/forumList.vue#L78`）
- **前置条件**：表格中已存在该帖子行；点击后 await this.$confirm('确认删除该帖子吗？', '提示', { type: 'warning' }) 二次确认，取消则不发起请求
  1. 条件：仅在 $confirm 确认（resolve）后 → 调用 src/api/forum.js 的 deleteForumTopic({ id: row.id, shId: this.$getShId() })，即 GET /admin/forum/topic/delete。（`callId`: column__forumList__c003__deleteForumTopic） → 结果：res.errno !== 0 时只提示 res.message 不刷新；errno === 0 时 $message.success('删除成功') 并调用 this.getList() 重新拉取当前页列表。 （`src/views/column/forum/forumList.vue#L192-L206`, `src/api/forum.js#L44-L47`）

### 进入分类管理（`flow_go_category_manage`）
- **触发入口**：`分类管理` / `@click="goToCategory"`（`src/views/column/forum/forumList.vue#L15`）
  1. 条件：无条件 → goToCategory() 执行 this.$router.push('/column/forumCategory')，跳转论坛分类维护页。 → 结果：进入论坛分类页维护分类字典。本页无 keep-alive，返回时组件重新创建、created 再次请求分类列表，新的分类选项随即刷新；仅在本页重新筛选（handleSearch 只调 getList）不会刷新分类字典。 （`src/views/column/forum/forumList.vue#L142-L145`, `src/views/Home.vue#L183-L186`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__forumList__c001__getForumCategoryList` | getCategoryList | `GET /admin/forum/category/list` | `7081cf29e7c1d21d31dd8d9eb4cbebd045a8a0add5d1d741bdf659733f9ccb87` | - | `src/views/column/forum/forumList.vue#L135` |
| `column__forumList__c002__getForumTopicList` | 初始化/加载 | `GET /admin/forum/topic/list` | `845c04217d1457df1c287205d46f9a3c8e64145e5fa5af160180ecbacdc97fca` | - | `src/views/column/forum/forumList.vue#L157` |
| `column__forumList__c003__deleteForumTopic` | 删除 | `GET /admin/forum/topic/delete` | `12bd3fd5e1281e95d9f71de9311c055872c13799fec56b4c8bbb8c02fb681f88` | - | `src/views/column/forum/forumList.vue#L198` |
| `column__forumList__c004__cancelTopForumTopic` | {{ scope.row.isTop ? '已置顶' : '未置顶' }} | `GET /admin/forum/topic/untop` | `706f844d20bd7a003626919177c5518fd822695a97935b9685f32e9ea451f58e` | if (row.isTop) | `src/views/column/forum/forumList.vue#L226` |
| `column__forumList__c005__topForumTopic` | {{ scope.row.isTop ? '已置顶' : '未置顶' }} | `GET /admin/forum/topic/top` | `2ad303d253e64879ab8fb90f2a0deffba7101eb3aaa68032b5503d8c857e74d8` | else of if (row.isTop) | `src/views/column/forum/forumList.vue#L226` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__forumList__c002__getForumTopicList` | `data.list` | `list` | 是 | - | `src/views/column/forum/forumList.vue#L159` |
| `column__forumList__c002__getForumTopicList` | `data.total` | `total` | 是 | - | `src/views/column/forum/forumList.vue#L160` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `column__forumCategory`（参数：无，`src/views/column/forum/forumList.vue#L144`）
  - `push` → `column__forumDetail`（参数：id，`src/views/column/forum/forumList.vue#L175-L180`）
  - `push` → `column__forumReply`（参数：topicId, title，`src/views/column/forum/forumList.vue#L184-L190`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：帖子表格由共享组件 xhy-table 承载（v-loading="loading"、:data="tableData"、class="table-border xhy-show-empty-wrap"、highlight-current-row、stripe），列定义全部通过 #column 插槽传入；空状态与表格外壳由组件内部渲染。（`src/views/column/forum/forumList.vue#L25-L82`）
- **[route_navigation]** `column__forumCategory（/column/forumCategory）`：顶部「分类管理」按钮 goToCategory 执行 $router.push('/column/forumCategory') 进入论坛分类维护页。（`src/views/column/forum/forumList.vue#L142-L145`）
- **[route_navigation]** `column__forumDetail（/column/forumDetail）`：行内「编辑」按钮 handleEdit 执行 $router.push({ path: '/column/forumDetail', query: { id: row.id } })。（`src/views/column/forum/forumList.vue#L173-L181`）
- **[route_navigation]** `column__forumReply（/column/forumReply）`：行内「评论」按钮 handleComment 执行 $router.push({ path: '/column/forumReply', query: { topicId: row.id, title: row.title } })。（`src/views/column/forum/forumList.vue#L182-L191`）
- **[api_mutation]** `GET /admin/forum/topic/delete`：「删除」经 $confirm 确认后调用 deleteForumTopic({ id, shId }) 物理删除帖子，errno === 0 时重新拉取列表。（`src/views/column/forum/forumList.vue#L192-L206`, `src/api/forum.js#L44-L47`）
- **[api_mutation]** `GET /admin/forum/topic/top、GET /admin/forum/topic/untop`：「置顶」标签点击后按 row.isTop 由 const api = row.isTop ? cancelTopForumTopic : topForumTopic 动态选择置顶或取消置顶接口，成功后刷新列表。（`src/views/column/forum/forumList.vue#L218-L234`, `src/api/forum.js#L49-L57`）

- **边界/异常**：GET /admin/forum/topic/list 返回 res.errno !== 0 → $message.warning(res.message) 提前 return，但 try/finally 保证 loading 仍被置回 false；tableData 与 page.total 保持上一次的值，表格不清空。（`src/views/column/forum/forumList.vue#L147-L165`）
- **边界/异常**：列表接口成功但 res.data 为 null → 第 159 行 this.tableData = res.data.list 会因取 null 的 list 抛 TypeError，进入 catch 打印「获取帖子列表失败:」并被 finally 收起 loading，表格保持旧数据。（`src/views/column/forum/forumList.vue#L157-L165`）
- **边界/异常**：GET /admin/forum/category/list 请求异常或返回空 → 异常被 catch 打印「获取分类列表失败:」吞掉；categoryOptions 为 []，分类下拉无选项，表格「分类」列 getCategoryName 全部返回空串（帖子照常显示）。（`src/views/column/forum/forumList.vue#L133-L141`, `src/views/column/forum/forumList.vue#L127-L131`）
- **边界/异常**：帖子的 categoryId 在分类字典中已不存在 → getCategoryName 的 find 返回 undefined，三元回落为空串，「分类」列显示空白，不会报错。（`src/views/column/forum/forumList.vue#L127-L131`）
- **边界/异常**：删除确认弹窗点击「取消」 → await this.$confirm reject 后进入 catch，error === 'cancel' 时直接 return，既不发起 /admin/forum/topic/delete 也不提示。（`src/views/column/forum/forumList.vue#L193-L206`）
- **边界/异常**：置顶确认弹窗点击「取消」 → await this.$confirm reject 后进入 catch，error === 'cancel' 时直接 return，不调用 topForumTopic / cancelTopForumTopic，标签状态不变。（`src/views/column/forum/forumList.vue#L218-L233`）
- **边界/异常**：POST/GET 置顶或取消置顶接口返回 res.errno !== 0 → 提示 warning(res.errmsg)，因 errno === 0 不成立而不调用 getList()，标签维持原状态。（`src/views/column/forum/forumList.vue#L226-L229`）
- **边界/异常**：删除接口成功（errno === 0）但当前页最后一条被删 → 仍以当前 page.current 重新请求列表，不做页码回退处理；若该页已无数据，接口返回空 list，页面呈现 xhy-table 的空状态。（`src/views/column/forum/forumList.vue#L199-L201`, `src/views/column/forum/forumList.vue#L25-L30`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：表格外壳由共享组件 xhy-table（src/components/xhyTable/xhyTable.vue，契约登记 0 个接口调用）提供：空数据提示、加载遮罩与列插槽渲染逻辑在组件内部展开，本页只通过 :data 与 #column 插槽驱动，无法在本页层面精确描述其空状态文案与分页联动。（`src/views/column/forum/forumList.vue#L25-L31`）
