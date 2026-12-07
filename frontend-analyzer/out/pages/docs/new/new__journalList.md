# `/new/journalList` — 信息发布 > 电子会刊

- **`pageId`**：`new__journalList` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/journal/journalList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L564-L571`

## 一、页面概览

「电子会刊」列表页（/new/journalList）位于「信息发布 -> 电子会刊」，用带分页的 el-table 展示会刊（配图、会刊分类、标题、浏览次数、阅读权限、发布时间、发布状态与操作列），支持按状态/分类筛选、进入会刊分类维护、添加与编辑会刊、上线/下线、删除、生成 3D 仿真翻页图、查看浏览明细与发送会刊通知。首屏由 created 从 Vuex journalListState 还原分页与筛选条件，随后同步连续发起 getJournalList（/admin/periodical/getList）与 getJournalTypeList（/admin/classification/getList），离开时 beforeDestroy 把分页与筛选写回 Vuex。左侧菜单显隐由后端 res.path 在运行时重算，无 adminPerm 级别限制、已登录可通过 URL 直达；操作类接口为 /admin/periodical/updatePeriodical、/admin/periodical/deletePeriodical、/admin/periodical/toImg 与 /admin/interactive/updateArticleViewDisplay（后者所在「浏览显示」列已整段注释，属不可达死代码）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「信息发布 -> 电子会刊」进入；页内「会刊分类」「添加会刊」「编辑」「通知」「浏览次数」等入口分别跳转 /new/journalTag、/new/journalEdit（新增/编辑）、/notice/msgSend 与 /new/specRead。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/journalList`） · 静态隐藏：`False`
- 路由未声明静态隐藏（src/router/index.js 中 meta 仅有 `{ title: '电子会刊' }`，即 staticHidden 为 false），也没有配置 meta.adminPerm，不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 的 getAddRoute 第 42–44 行重算 child.meta.hidden：本路由无 adminPerm 时取 `!checkPathExistence(role, route[i].path, path)`，后端返回的 res.path 包含 /new/journalList 时左侧菜单显示、未返回时隐藏；该重算只影响左侧导航树显隐

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 whiteList 内：permission.js 第 158 行 `if (whiteList.includes(to.path)) return next()` 对本路由不成立，未登录（shId/adminId/Authorization 任一缺失）时第 160–168 行执行 `next({ path: '/login' })` 重定向到登录页
- 登录后动态路由通过 addRoutes 全量注册，beforeEach 只在 to.matched 命中带 meta.adminPerm 的路由且 `getCurrentAdminLevel() < hardPermRoute.meta.adminPerm` 时回 /dashboard/home（第 170–177 行）；本路由无 adminPerm 级别限制、无 proRouter 物理裁剪，因此已登录管理员可直接访问 /new/journalList，后端菜单路径只参与第一层菜单显隐计算

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部计数标题随发布状态切换：`v-if="publishStatus === -1"` 显示「会刊总数」、`v-if="publishStatus === 0"` 显示「会刊下线」、`v-if="publishStatus === 1"` 显示「会刊上线」，数值取 `total || 0`
- 状态下拉固定三个选项：-1「全部」、1「已上线」、0「已下线」，data 中 publishStatus 默认 -1；分类下拉首项「全部」value 为字符串 '0'，其余按 journalTypeList 渲染，data 中 tagId 默认 '0'
- 「浏览显示」表格列（第 59–81 行，含 viewDisplay 的 el-popover 编辑气泡）整段被 HTML 注释包裹，当前不渲染、也无任何绑定入口
- 操作列文案随行数据切换：`{{ scope.row.publishStatus ? '下线' : '上线' }}` 与 `{{ scope.row.pdfImg ? '重新生成' : '生成' }}`；发布状态列在未上线时给文本加 `color: orange;` 内联样式
- 阅读权限列取 `scope.row.permission ? scope.row.permission : '公开'`；浏览次数列展示 `scope.row.viewCount || 0` 并在后面附带可点击的眼睛图标
- 分页组件 layout 为 `total, sizes, prev, pager, next`，:page-sizes 绑定全局 mixin 的 pageSizeArrayMixin（[10, 20, 50, 100]）；el-table 的 :data 绑定 journalList、v-loading 绑定 tableLoading

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 6 条被匹配的 xhy-api 后端接口（GET /admin/periodical/getList、GET /admin/classification/getList、POST /admin/periodical/updatePeriodical、POST /admin/periodical/deletePeriodical、POST /admin/periodical/toImg、POST /admin/interactive/updateArticleViewDisplay）均受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 身份校验；全局 Axios 封装自动注入 shId/branchId 并附加 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 读取 `this.$store.state.journalListState || {}`，把 page、limit、publishStatus、tagId 分别还原到 this.query.page / this.query.limit / this.publishStatus / this.tagId（publishStatus 用 `??` 保留 0 值，tagId 用 `||` 回退默认 '0'）。；结果：从其他页面返回时沿用上次的分页与筛选条件，而非重置为第 1 页「全部」。 （证据：`src/views/publish/journal/journalList.vue#L160-L166`）
2. **[created]** 条件：无条件 → 调用 getJournalList()：以 `Object.assign({}, this.query, { shId: this.$getShId() })` 组参，再按 `if (Number(this.tagId)) params.tagId = this.tagId` 与 `if (this.publishStatus !== -1) params.publishStatus = this.publishStatus` 条件追加筛选项，置 tableLoading=true 后请求 /admin/periodical/getList。（覆盖 `callId`: new__journalList__c002__getJournalList）；结果：解析 res.data：hasUnKnownTag 为真时把 tagId 重置为 '0' 并提示「该分类已被删除，分类调整为全部」；把 list 逐项补上序号 `(params.page - 1) * params.limit + index + 1` 写入 journalList，count 写入 total，最后复位 tableLoading。 （证据：`src/views/publish/journal/journalList.vue#L219-L248`）
3. **[created]** 条件：无条件（与第 2 步在 created 中同步连续发起、无 await 阻塞、异步并发完成） → 调用 getJournalTypeList()，以 `{ shId: this.$getShId(), page: 1, size: 0, type: 4 }` 请求会刊分类字典；errno!==0 时 `$message.warning(res.errmsg)` 后中断，否则 `this.journalTypeList = res.data?.list || []`。（覆盖 `callId`: new__journalList__c006__classificationList）；结果：「分类」下拉用该字典 journalTypeList 填充选项；列表「会刊分类」列展示的是列表接口行数据里的 tagName，与该字典无绑定；若缓存分类已被删除，列表接口返回的 hasUnKnownTag 会触发第 2 步的兜底提示。 （证据：`src/views/publish/journal/journalList.vue#L333-L344`）

## 四、用户核心交互流

### 按发布状态筛选会刊列表（`flow_filter_publish_status`）
- **触发入口**：`状态（el-select，placeholder「请选择」）` / `@change="changePublish"`（`src/views/publish/journal/journalList.vue#L13-L19`）
- **前置条件**：publishStatus 取值为 -1（全部）/1（已上线）/0（已下线）
  1. 条件：无条件 → changePublish(val) 把 this.publishStatus 置为 val、this.query.page 重置为 1，随后调用 getJournalList() 重新请求第一页（复用第 2 步已覆盖的 new__journalList__c002__getJournalList，且仅当 `this.publishStatus !== -1` 时才把状态并入请求参数）。 → 结果：列表、序号与顶部计数（会刊总数/会刊上线/会刊下线）按新状态刷新；该筛选值会在离开页面时随 beforeDestroy 写入 Vuex。 （`src/views/publish/journal/journalList.vue#L208-L212`, `src/views/publish/journal/journalList.vue#L225`）

### 按会刊分类筛选列表（`flow_filter_tag`）
- **触发入口**：`分类（el-select，placeholder「请选择分类」，clearable）` / `@change="changeTag"`（`src/views/publish/journal/journalList.vue#L24-L28`）
- **前置条件**：分类下拉首项「全部」value 为 '0'，其余选项来自 getJournalTypeList 返回的 journalTypeList
  1. 条件：无条件 → changeTag(val) 把 this.tagId 置为 val、this.query.page 重置为 1 后调用 getJournalList()；`Number(this.tagId)` 为真（即不是 '0'「全部」）时才把 tagId 并入请求参数。 → 结果：列表按所选分类过滤并回到第一页；清空下拉时 tagId 为空值，`Number('')` 为 0 不传 tagId，等效全部分类。 （`src/views/publish/journal/journalList.vue#L213-L217`, `src/views/publish/journal/journalList.vue#L224`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页组件（total / sizes / prev / pager / next）` / `@size-change="handleSizeChange" / @current-change="handleCurrentChange"`（`src/views/publish/journal/journalList.vue#L112-L120`）
- **前置条件**：每页条数选项来自全局 mixin 的 pageSizeArrayMixin（[10, 20, 50, 100]），:total 绑定列表接口返回的 count
  1. 条件：无条件 → handleCurrentChange() 直接按当前 this.query.page 重新调用 getJournalList()；handleSizeChange() 先把 this.query.page 置 1 再调用 getJournalList()。 → 结果：按新页码/每页条数刷新列表，序号按 `(params.page - 1) * params.limit + index + 1` 重算。 （`src/views/publish/journal/journalList.vue#L318-L325`, `src/views/publish/journal/journalList.vue#L242-L245`）

### 进入会刊分类维护页（`flow_jump_to_tag`）
- **触发入口**：`会刊分类` / `@click="jumpToTag()"`（`src/views/publish/journal/journalList.vue#L34`）
  1. 条件：无条件 → jumpToTag() 调用 `this.$router.push({ path: '/new/journalTag' })`。 → 结果：跳转到会刊分类页 new__journalTag 维护分类，返回后本页 created 会重新拉取分类字典。 （`src/views/publish/journal/journalList.vue#L327-L331`）

### 新增会刊（`flow_add_journal`）
- **触发入口**：`添加会刊` / `@click="journalAdd()"`（`src/views/publish/journal/journalList.vue#L35`）
  1. 条件：无条件 → journalAdd() 调用 `this.$router.push({ path: '/new/journalEdit' })`（不带 query）。 → 结果：进入编辑页的新增态（无 id，发布时间默认当前时刻），保存/发布成功后回到本页。 （`src/views/publish/journal/journalList.vue#L287-L291`）

### 编辑已有会刊（`flow_edit_journal`）
- **触发入口**：`编辑` / `@click="editJournal(scope.row)"`（`src/views/publish/journal/journalList.vue#L101`）
  1. 条件：无条件 → editJournal(row) 调用 `this.$router.push({ path: '/new/journalEdit', query: { id: row.id } })`。 → 结果：携带 id 进入编辑页编辑态，由 /admin/periodical/getDetail 回填表单。 （`src/views/publish/journal/journalList.vue#L293-L300`）

### 上线或下线会刊（`flow_toggle_publish`）
- **触发入口**：`上线 / 下线（`{{ scope.row.publishStatus ? '下线' : '上线' }}`）` / `@click="upline(scope.row)"`（`src/views/publish/journal/journalList.vue#L102-L104`）
- **前置条件**：`$confirm(`您确定要将该会刊${row.publishStatus ? '下线' : '上线'}吗？`, '提示', {type:'warning'})` 二次确认，取消则不请求
  1. 条件：无条件 → upline(row)：确认后用 `Object.assign({}, row, { shId: this.$getShId(), publishStatus: row.publishStatus ^ 1 })` 组参（按位异或翻转发布状态）调用 updateJournal(params)。（`callId`: new__journalList__c005__updateJournal） → 结果：按 res.errno 用 success/warning 提示 res.errmsg；errno===0 时调用 getJournalList() 刷新列表，使发布状态列、操作按钮文案与顶部计数同步。 （`src/views/publish/journal/journalList.vue#L302-L316`）

### 删除会刊（`flow_delete_journal`）
- **触发入口**：`删除` / `@click="delJournal(scope.row,scope.$index)"`（`src/views/publish/journal/journalList.vue#L105`）
- **前置条件**：`if (!row.id) return` —— 行数据无 id 时直接返回，不弹确认框；`$confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type:'warning'})` 二次确认
  1. 条件：无条件 → delJournal(row, index)：确认后以 `{ id: row.id }` 调用 /admin/periodical/deletePeriodical。（`callId`: new__journalList__c004__delJournal） → 结果：按 res.errno 提示 res.errmsg；errno===0 时再提示「删除成功！」，随后执行 `this.page = this.delUpdatePage({ oldPage: this.page, data: this.journalList })` 并调用 getJournalList() 刷新列表（页码回退实际未生效，见边界说明）。 （`src/views/publish/journal/journalList.vue#L268-L285`）

### 生成或重新生成 3D 仿真翻页电子会刊（`flow_generate_pdf_img`）
- **触发入口**：`生成 / 重新生成（`{{ scope.row.pdfImg ? '重新生成' : '生成' }}`）` / `@click="bookToImg(scope.row,scope.$index)"`（`src/views/publish/journal/journalList.vue#L106`）
- **前置条件**：`if (!row.id) return` —— 行数据无 id 时直接返回；`$confirm(`您确定要${row.pdfImg ? '重新生成' : '生成'}3D仿真翻页电子会刊吗？确定生成后，将在24小时内生效，请耐心等候！`, '提示', {type:'warning'})` 二次确认
  1. 条件：无条件 → bookToImg(row)：确认后以 `{ id: row.id, shId: this.$getShId() }` 调用 /admin/periodical/toImg 触发后端异步转换。（`callId`: new__journalList__c003__periodicalToImg） → 结果：按 res.errno 用 success/warning 提示 res.errmsg；errno===0 时调用 getJournalList() 刷新列表（3D 图 24 小时内生效，需等待后端转换）。 （`src/views/publish/journal/journalList.vue#L250-L266`）

### 查看单条会刊的浏览次数明细（`flow_view_count`）
- **触发入口**：`浏览次数后的眼睛图标（icon-shy icon-eye）` / `@click="handle_view(scope.row)"`（`src/views/publish/journal/journalList.vue#L53-L58`）
  1. 条件：无条件 → handle_view(row) 调用 `this.$router.push({ path: '/new/specRead', query: { id: row.id, title: row.title, type: 'journal' } })`。 → 结果：跳转到浏览明细页 new__specRead，并以 type='journal' 标识数据来源为电子会刊。 （`src/views/publish/journal/journalList.vue#L197-L206`）

### 发送会刊通知（`flow_send_msg`）
- **触发入口**：`通知（发布状态列的 icon-xiaoxi 图标，title="通知"）` / `@click.stop="sendMsg(scope.row)"`（`src/views/publish/journal/journalList.vue#L89-L96`）
  1. 条件：无条件 → sendMsg(row) 调用 `this.$router.push({ path: '/notice/msgSend', query: { msgType: 89, id: row.id } })`。 → 结果：跳转到消息发送页 notice__msgSend，msgType 固定 89（消息页中对应「会刊通知」），id 为该会刊 ID；消息页按该 id 调会刊详情预填通知标题与文案，收件人需在页内另行选择。 （`src/views/publish/journal/journalList.vue#L172-L177`）

### 修改「浏览显示」次数（该列已下线，方法当前不可达）（`flow_view_display_dead`）
- **触发入口**：`「浏览显示」列 el-popover 的 @hide 回调` / `@hide="saveViewDisplay(scope)" / @after-enter="noteTextarea = scope.row.viewDisplay"`（`src/views/publish/journal/journalList.vue#L59-L81`）
- **前置条件**：「浏览显示」表格列（第 59–81 行）整段被 HTML 注释包裹，页面无任何可点击入口，saveViewDisplay 属未绑定死代码，当前不可达
  1. 条件：仅在 row.id 存在且 `this.noteTextarea !== row.viewDisplay` 时（脚本中两道前置 return 之后） → saveViewDisplay({ row, $index }) 先执行 `if (!row.id) { this.noteTextarea = ''; return; }` 与 `if (this.noteTextarea === row.viewDisplay) { this.noteTextarea = ''; return; }`，再以 `{ id: row.id, viewDisplay: this.noteTextarea, type: 11 }` 调用 updateArticleViewDisplay。（`callId`: new__journalList__c001__updateArticleViewDisplay） → 结果：errno!==0 时提示 res.errmsg 并中断；成功则 `row.viewDisplay = this.noteTextarea`、`this.journalList.splice(index, 1, row)` 原地替换该行并提示「浏览显示已修改」；因模板入口被注释，该链路在当前版本无实际触发路径。 （`src/views/publish/journal/journalList.vue#L179-L195`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__journalList__c001__updateArticleViewDisplay` | saveViewDisplay | `POST /admin/interactive/updateArticleViewDisplay` | `d515d91dff342d753727fb31d5a0d8fcdd9fac1fb82afe1b7fea48158fbacca0` | if (!row.id) { this.noteTextarea = ''; return; } ; if (this.noteTextarea === row.viewDisplay) { this.noteTextarea = ''; return; } | `src/views/publish/journal/journalList.vue#L188` |
| `new__journalList__c002__getJournalList` | getJournalList | `GET /admin/periodical/getList` | `f095c5ef300dec67f2b403f1c449cab12ba9ac76f98e5483f6ff476cb1aec287` | - | `src/views/publish/journal/journalList.vue#L228` |
| `new__journalList__c003__periodicalToImg` | {{ scope.row.pdfImg ? '重新生成' : '生成' }} | `POST /admin/periodical/toImg` | `10b226aa8f285d82f3836eed74decedb5fea774ddc3e6e2ca9c51a16ef4ee054` | if (!row.id) return | `src/views/publish/journal/journalList.vue#L256-L259` |
| `new__journalList__c004__delJournal` | 删除 | `POST /admin/periodical/deletePeriodical` | `aa15dac6f7e8d914027775dc7ce07c37233009b94e1e2fa95a5fbf0d7c8ad376` | if (!row.id) return | `src/views/publish/journal/journalList.vue#L274-L276` |
| `new__journalList__c005__updateJournal` | {{ scope.row.publishStatus ? '下线' : '上线' }} | `POST /admin/periodical/updatePeriodical` | `bed800a433f9dcfbbd8abed2ca3d34cadecc0fda958af5c4d6743167151d6fee` | - | `src/views/publish/journal/journalList.vue#L311` |
| `new__journalList__c006__classificationList` | getJournalTypeList | `GET /admin/classification/getList` | `965f01305ce57eca1eed12ea263c3adaeace41e3e5ee142ae1e3a17804b2c62b` | - | `src/views/publish/journal/journalList.vue#L340` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__journalList__c002__getJournalList` | `data.hasUnKnownTag` | `hasUnKnownTag` | 是 | - | `src/views/publish/journal/journalList.vue#L233` |
| `new__journalList__c002__getJournalList` | `data.list` | `list` | 是 | - | `src/views/publish/journal/journalList.vue#L238` |
| `new__journalList__c002__getJournalList` | `data.count` | `count` | 是 | - | `src/views/publish/journal/journalList.vue#L240` |
| `new__journalList__c006__classificationList` | `data.list` | `list` | 是 | - | `src/views/publish/journal/journalList.vue#L342` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/publish/journal/journalList.vue#L173-L176`）
  - `push` → `new__specRead`（参数：id, title, type，`src/views/publish/journal/journalList.vue#L198-L205`）
  - `push` → `new__journalEdit`（参数：无，`src/views/publish/journal/journalList.vue#L288-L290`）
  - `push` → `new__journalEdit`（参数：id，`src/views/publish/journal/journalList.vue#L294-L299`）
  - `push` → `new__journalTag`（参数：无，`src/views/publish/journal/journalList.vue#L328-L330`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:journalListState（commit 'journalList'）`：beforeDestroy 时把 `{ page: this.query.page, limit: this.query.limit, publishStatus: this.publishStatus, tagId: this.tagId }` 提交到 store，下次进入本页由 created 还原。（`src/views/publish/journal/journalList.vue#L151-L158`, `src/views/publish/journal/journalList.vue#L160-L166`）
- **[route_navigation]** `new__journalEdit`：journalAdd() 以无 query 形式、editJournal(row) 以 `{ id: row.id }` 形式分别 push /new/journalEdit，进入新增态或编辑态。（`src/views/publish/journal/journalList.vue#L287-L300`）
- **[route_navigation]** `new__specRead`：浏览次数后的眼睛图标调用 handle_view，携带 id/title/type='journal' 跳转浏览明细页。（`src/views/publish/journal/journalList.vue#L197-L206`）
- **[route_navigation]** `notice__msgSend`：发布状态列的「通知」图标调用 sendMsg，携带 msgType: 89 与会刊 id 跳转站内消息发送页。（`src/views/publish/journal/journalList.vue#L172-L177`）
- **[route_navigation]** `new__journalTag`：「会刊分类」按钮调用 jumpToTag 跳转会刊分类维护页。（`src/views/publish/journal/journalList.vue#L327-L331`）

- **边界/异常**：getJournalList 返回的 data.hasUnKnownTag 为真（Vuex 缓存的 tagId 指向已被删除的分类） → 把 this.tagId 重置为 '0' 并提示「该分类已被删除，分类调整为全部」；本次响应仍直接展示后端返回的 list（不自动重发请求），分类下拉回到「全部」，后续筛选或翻页才按全部分类请求。（`src/views/publish/journal/journalList.vue#L232-L236`）
- **边界/异常**：getJournalList / getJournalTypeList / updatePeriodical / deletePeriodical / periodicalToImg 返回 errno !== 0 → getJournalList 与 getJournalTypeList 用 `if (res.errno !== 0) return this.$message.warning(res.errmsg)` 提前中断；updatePeriodical / deletePeriodical / periodicalToImg 没有提前 return，而是先 `this.$message[res.errno === 0 ? 'success' : 'warning'](res.errmsg)`，再由 `if (res.errno === 0)` 决定是否刷新列表。本页 http 调用与 `$confirm(...).then(...)` 链均未接 `.catch`：网络/HTTP 层失败时 http.get/post 会 reject 并由 axios 响应拦截器统一弹出错误提示，失败属未捕获 rejection；getJournalList 失败时 tableLoading 也不复位；取消确认时的 'cancel' rejection 同样未捕获。（`src/views/publish/journal/journalList.vue#L229`, `src/views/publish/journal/journalList.vue#L341`, `src/views/publish/journal/journalList.vue#L260`, `src/views/publish/journal/journalList.vue#L277`, `src/views/publish/journal/journalList.vue#L312`, `src/views/publish/journal/journalList.vue#L219-L248`, `src/views/publish/journal/journalList.vue#L302-L316`）
- **边界/异常**：表格行数据缺少 id（row.id 为空） → delJournal 与 bookToImg 首行 `if (!row.id) return` 直接返回，不弹确认框也不发请求；saveViewDisplay 则清空 noteTextarea 后返回。（`src/views/publish/journal/journalList.vue#L251`, `src/views/publish/journal/journalList.vue#L269`, `src/views/publish/journal/journalList.vue#L180-L183`）
- **边界/异常**：删除成功后执行 `this.page = this.delUpdatePage({ oldPage: this.page, data: this.journalList })` → 组件 data 中并无 page 字段（真实分页参数是 this.query.page），oldPage 传入 undefined 时 delUpdatePage 走 `return oldPage ? oldPage : 1` 返回 1，赋给非响应式的 this.page 后不参与请求组装，页码回退逻辑实际未生效——列表仍按原 query.page 重新请求，删光当前页最后一条时可能出现空页。（`src/views/publish/journal/journalList.vue#L280-L281`, `src/common/mixins/commonMixins.js#L67-L73`）
- **边界/异常**：「浏览显示」列（第 59–81 行）被 HTML 注释、视图中无任何绑定入口 → saveViewDisplay 与 /admin/interactive/updateArticleViewDisplay 调用属未绑定死代码、无入口不可达，页面无法修改浏览显示次数（该能力已从界面下线）。（`src/views/publish/journal/journalList.vue#L59-L81`）
- **边界/异常**：upline 用 `row.publishStatus ^ 1` 按位异或计算目标状态 → `^` 会先做数值强制转换，若后端返回的 publishStatus 缺失、为字符串 '1' 或非常规数值，结果可能与预期不符：undefined ^ 1 === 1（界面此时显示「上线」，点击后仍置为上线，未真正翻转）、'1' ^ 1 === 0、2 ^ 1 === 3（把会刊置成非法状态值），须依赖后端兜底或再次点击纠正。（`src/views/publish/journal/journalList.vue#L302-L311`）
- **边界/异常**：从列表进入编辑/分类/浏览明细页后再返回本页（keepAlive 为 false，组件重新创建） → 本页 beforeDestroy 已把分页与筛选写回 Vuex，重新进入时 created 按上次条件复原列表，而不是重置到第 1 页「全部」。（`src/views/publish/journal/journalList.vue#L151-L169`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：删除成功分支调用的 delUpdatePage 与分页 :page-sizes 使用的 pageSizeArrayMixin 均来自全局 `Vue.mixin(commonMixins)`（main.js 第 63 行），本页 componentClosure.mixinsApplied 为空未记录该全局依赖；由于 this.page 不是 data 字段、本页也无其他代码读取它，删除后的页码回退实际不生效（详见边界说明）。（`src/common/mixins/commonMixins.js#L9`, `src/common/mixins/commonMixins.js#L67-L73`, `src/main.js#L63`）
- **[other]**（`refId=None`）：「浏览显示」编辑链路（saveViewDisplay → updateArticleViewDisplay，callId new__journalList__c001__updateArticleViewDisplay）所在表格列在模板中被整段注释，已按不可达死代码记录；本页无截断、无动态 URL，其余 5 个 callId 均落在真实触发的生命周期或交互步骤中。（`src/views/publish/journal/journalList.vue#L59-L81`, `src/views/publish/journal/journalList.vue#L179-L195`）
