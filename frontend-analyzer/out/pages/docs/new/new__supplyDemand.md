# `/new/supplyDemand` — 信息发布 > 供求信息

- **`pageId`**：`new__supplyDemand` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/publish/supplydemand/supplyDemand.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L503-L510`

## 一、页面概览

「供求信息」页（/new/supplyDemand）位于「信息发布 -> 供求信息」，是后台对供求信息做审核跟踪、上下线、置顶、删除、上首页轮播、浏览显示次数与每日发布额度设置的运营工作台。左侧菜单显隐由 permission.js 依据后端返回的 res.path 动态重算 meta.hidden 决定；路由准入只校验登录态并按 to.matched 上的 meta.adminPerm 拦截（本路由无 adminPerm），不按后端菜单路径阻断 URL 直达。首屏在 created 中无 await 连续发起 GET /admin/supplyDemand/list 与分类树 GET /admin/supplyTag/tagTree（异步并发），并以 pageTypeThat = pageType（本路由未配置 props，恒为 1）驱动全部「供求」专属 UI；写操作分别调用 /admin/supplyDemand/updateViewDisplay、/online、/onTop、/delete、/infoApp/homeSlide/add、/chamberConfig/updateGlobalConfig。页面还挂载共享组件 serviceWindow（type=2 绑定供求服务窗口），并通过 $router.push 跳转 /new/specRead、/new/supplyTag、/new/projectTags、/notice/msgSend、/new/supplyDemandEdit、/new/projectEdit、/user/roleList、/dashboard/reply。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「信息发布 -> 供求信息」进入（后端菜单返回 /new/supplyDemand 时才在左侧显示）；另可从工作台首页待办卡片「供求审核」进入（dashboard.vue 第 480 行，path: '/new/supplyDemand'，show 由 checkPathExistence(rolePath, '/homepage', '/new/supplyDemand') 决定；该卡片只在无分会/无 branchIdMixin 时渲染的 noBranchTodos 列表里，有分会时渲染的 hasBranchTodos 不含此项）；已登录管理员也可直接用 URL 打开。同一 SFC 还被「项目合作」页 project.vue 以 <supplydemand :pageType="2"> 复用，但本路由未在路由表配置 props，pageType 取 prop 默认值 1。
- **URL 参数**：本页不读取 $route.query / $route.params；pageType 是组件 prop（default: 1），本路由路由表未配置 props，因此 pageTypeThat 恒为 1（供求模式），pageTypeThat === 2（项目合作）分支在本路由不可达。；筛选与分页状态（page、limit、expireStatus、audit、selectType、keyWord、pageTypeThat、tagType、supplyType）不写入路由，而是由 pageStateMixin 在 beforeDestroy 时写入 Vuex pageCommonState[this.$route.fullPath]，再次进入同一路由时先回填再发首屏请求。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/supplyDemand`） · 静态隐藏：`False`
- 路由未设置静态隐藏（staticHidden 为 false，meta 只有 title「供求信息」），也未配置 meta.adminPerm，不在 permission.js 硬编码隐藏名单内。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：未设置 adminPerm 的菜单按 checkPathExistence(role, '/new', '/new/supplyDemand') 判断后端返回的 res.path 是否包含本路径——后端菜单返回该路径时左侧显示「信息发布 -> 供求信息」，未返回时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不属于免登录白名单（whiteList 不含本路径）且 requiresLogin 为真：getShId() / getAdminId() / getAuthorization() 任一为空即 next({ path: '/login' })，未登录无法进入。
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册 asyncRouterMap 动态路由；beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截（非超管且 adminPerm 不满足时重定向 /dashboard/home），不按后端 res.path 阻断 URL 直达——本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接用 URL 打开。

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部统计与「类型」筛选仅在 pageTypeThat === 1 时渲染（v-if="pageTypeThat === 1"）：显示「供应数量：{{ supplyCount || 0 }}」「需求数量：{{ demandCount || 0 }}」，否则显示「数量：{{ num || 0 }}」；本路由恒显示前者。
- 「发布设置」（v-if="pageTypeThat === 1"）、「权限设置」（v-if="pageTypeThat === 1"）、服务窗口配置组件 serviceWindow（v-if="pageTypeThat === 1" :type="2"）在本路由均渲染；「分类设置」按钮文案按 `pageTypeThat === 1 ? '供求' : '项目合作'` 渲染为「供求分类」；「代发布」按钮无 v-if。
- 表格「类型」列仅在 pageTypeThat === 1 时渲染，取值按 `scope.row.type == 0 ? '需求' : '供应'` 展示。
- 状态列分支：`scope.row.audit === -1` 显示「未通过」；`scope.row.audit === 0` 显示「待审核」并带可点审核图标；`scope.row.isExpire` 显示红色「已过期」；`scope.row.audit === 1 && scope.row.online === true` 显示「已上线」并带「通知」图标；`scope.row.audit === 1 && scope.row.online === false` 显示「已下线」。
- 操作列整组按钮由外层 `v-if="scope.row.audit != 0"` 控制；其中「编辑」「删除」无条件渲染，「评论」额外需 pageTypeThat === 1，「上线/下线」额外需 scope.row.audit == 1（文案按 `scope.row.online ? '下线' : '上线'`），「上轮播」额外需 scope.row.audit == 1 && scope.row.online && pageTypeThat === 1。
- 「上轮播」弹窗仅在 dialogVisible_slide 为真时渲染（v-if="dialogVisible_slide"），「确 定」按钮带 :loading="loading" 与 v-prevent-re-click；发布次数设置、信息删除、栏目下线、栏目上线四个弹窗用 :visible.sync 常驻渲染。
- 「浏览显示」列用 el-popover（placement=bottom、trigger=click、width=70）内嵌 el-textarea（maxlength=8、oninput 过滤非数字、show-word-limit），@after-enter 时把 noteTextarea 初始化为该行 viewDisplay。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：10 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 10 处前端调用点全部命中后端契约（共 10 条路由，属跨 2 个后端服务：`xhy-api`（9 条）、`xhy-info-service`（1 条）），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 先于组件自身 created 执行） → pageStateMixin 的 created 记录 currentRouteName = this.$route.fullPath，读取 this.$store.state.pageCommonState[this.$route.fullPath]，对缓存对象中与组件 data 同名的键执行 `this[key] = cache[key] ?? this[key]` 回填（此时页面自己的 needSetDataKeyMixin 尚未赋值，回填范围取决于上次 beforeDestroy 时缓存下来的键）。；结果：从上一个会话缓存中恢复 page / limit / audit / selectType / keyWord / tagType / supplyType 等筛选条件，供接着发出的首屏请求使用。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/store/modules/user.js#L25-L28`, `src/views/publish/supplydemand/supplyDemand.vue#L279`）
2. **[created]** 条件：无条件 → 组件 created 先赋值 needSetDataKeyMixin = ['page', 'limit', 'expireStatus', 'audit', 'selectType', 'keyWord', 'pageTypeThat', 'tagType', 'supplyType']，再把 pageTypeThat 设为 this.pageType（本路由未配置 props → prop 默认值 1），随后同步调用 this.requestList()：requestList 内按 expireStatus / audit / upline / supplyType / selectType / keyWord / pageTypeThat / tagType 拼装参数后调 supplyDemandList(params) → GET /admin/supplyDemand/list。（覆盖 `callId`: new__supplyDemand__c005__supplyDemandList）；结果：返回后把 data.list 逐行补 index 并 decodeURI(userName)，写回 tableData、demandCount、supplyCount、num（= res.total * 1），清空表格勾选并复位 tableLoading，渲染首个分页的供求列表与顶部供应/需求数量统计。 （证据：`src/views/publish/supplydemand/supplyDemand.vue#L378-L385`, `src/views/publish/supplydemand/supplyDemand.vue#L536-L586`）
3. **[created]** 条件：无条件（与上一步在同一个 created 内按源码顺序同步发起、无 await 阻塞、两个请求异步并发完成） → 紧接着调用 this.getSupplyTagList()：组装 { shId, page: 1, limit: 10000 }，pageTypeThat === 1 时选用 getSupplyTagTree（GET /admin/supplyTag/tagTree），pageTypeThat === 2 时改用 supplyTagList（GET /admin/supplyTag/list）；返回结果经 deepDeleteEmptyChildTags 递归删除空 childTags 后赋值给 supplyTagList。（覆盖 `callId`: new__supplyDemand__c002__getSupplyTagTree, new__supplyDemand__c003__supplyTagList）；结果：为顶部「分类」级联选择器（el-cascader，props: label=tagName / value=id / children=childTags / emitPath:false）准备两级分类选项。 （证据：`src/views/publish/supplydemand/supplyDemand.vue#L378-L385`, `src/views/publish/supplydemand/supplyDemand.vue#L424-L457`, `src/views/publish/supplydemand/supplyDemand.vue#L35-L42`）

## 四、用户核心交互流

### 按审核/上线状态筛选供求信息（`flow_filter_status`）
- **触发入口**：`状态筛选下拉（全部 / 待审核 / 未通过 / 已上线 / 已下线 / 已过期）` / `@change="handleChange"`（`src/views/publish/supplydemand/supplyDemand.vue#L11-L18`）
- **前置条件**：选项来自 data.options：全部=0、待审核=1、未通过=2、已上线=3、已下线=4、已过期=5；el-select 的 v-model 先于 @change 把 selectType 更新为所选值，因此后续 requestList 中 `this.selectType === 0` 的删除分支仅在选「全部」时成立
  1. 条件：无条件 → handleChange(e) 先把 this.expireStatus 复位为 false，再按 e 映射查询条件：`e == 1` → audit = 0；`e == 2` → audit = -1；`e == 3` → audit = 1 且 upline = 1；`e == 4` → audit = 1 且 upline = 0；`e == 5` → expireStatus = true（audit / upline 不改写）；最后 page = 1 并调用 requestList()。（`callId`: new__supplyDemand__c005__supplyDemandList） → 结果：requestList 依据 expireStatus / audit / upline 组装并重新请求列表：expireStatus 为真时带 audit=1 与 expireStatus=true；audit > 0 时带 audit 与 online=upline；否则只带 audit。 （`src/views/publish/supplydemand/supplyDemand.vue#L323-L341`, `src/views/publish/supplydemand/supplyDemand.vue#L477-L494`, `src/views/publish/supplydemand/supplyDemand.vue#L542-L559`）

### 按供应/需求类型筛选（`flow_filter_type`）
- **触发入口**：`类型筛选下拉（全部 / 供应 / 需求）` / `@change="handleChange"`（`src/views/publish/supplydemand/supplyDemand.vue#L19-L26`）
- **前置条件**：仅 pageTypeThat === 1 时渲染（v-if="pageTypeThat === 1"），本路由恒成立；该下拉 clearable，清空后 supplyType 为 ''，requestList 不再带 type 参数
  1. 条件：无条件 → 复用同一个 handleChange：类型下拉的选中值被当作 e 传入——选「供应」(e == 1) 命中 `if (e == 1)` 分支把 audit 置 0，选「需求」(e == 0) 或清空（e == ''）不命中任何分支；两种情况都先把 expireStatus 复位为 false，然后 page = 1 并调用 requestList()。类型筛选实际由 v-model 绑定的 supplyType 决定：requestList 中 `if (this.supplyType !== '') params.type = this.supplyType` 把 1（供应）或 0（需求）带入查询。（`callId`: new__supplyDemand__c005__supplyDemandList） → 结果：列表按所选类型过滤并回到第 1 页；但状态下拉的 selectType 不会被同步重置：若此前停在「全部」(selectType === 0)，requestList 仍执行 `delete params.online` / `delete params.audit`，handleChange 写入的 audit 不生效、只按 type 过滤；若此前选过具体状态（selectType !== 0），选「供应」会把 audit 改写为 0 而状态下拉仍显示原状态，出现展示与查询不一致，选「需求」或清空则原 audit / upline 保持不变、状态条件照旧随请求发出。 （`src/views/publish/supplydemand/supplyDemand.vue#L343-L353`, `src/views/publish/supplydemand/supplyDemand.vue#L477-L494`, `src/views/publish/supplydemand/supplyDemand.vue#L552-L554`）

### 按供求分类筛选（`flow_filter_tag`）
- **触发入口**：`分类级联选择器（占位文案「请选择分类,默认全部」）` / `@change="searchTagChange"`（`src/views/publish/supplydemand/supplyDemand.vue#L35-L42`）
- **前置条件**：当前实现为 el-cascader（原 el-select 版本已注释），:props 为 { label: 'tagName', value: 'id', children: 'childTags', emitPath: false }，只回传选中节点自身 id；选项来源于 created 中 getSupplyTagList 拉取的分类树
  1. 条件：无条件 → searchTagChange() 只做两件事：this.page = 1、this.requestList()；选中的分类 id 保存在 tagType，requestList 中 `if (this.tagType) params.tagId = this.tagType` 作为 tagId 提交。（`callId`: new__supplyDemand__c005__supplyDemandList） → 结果：列表按所选分类过滤并回到第 1 页；清空级联选择器后 tagType 为空，请求不再带 tagId。 （`src/views/publish/supplydemand/supplyDemand.vue#L35-L42`, `src/views/publish/supplydemand/supplyDemand.vue#L507-L510`, `src/views/publish/supplydemand/supplyDemand.vue#L563`）

### 按标题或发布会员关键字搜索（`flow_search_keyword`）
- **触发入口**：`搜索框（placeholder「请输入标题或发布会员」）` / `@input="searchByTit"`（`src/views/publish/supplydemand/supplyDemand.vue#L49-L51`）
- **前置条件**：@input 逐次输入即触发，代码未做防抖/节流，会连续发请求；clearable，清空后 keyWord 为空串，requestList 不再带 keyWord
  1. 条件：无条件 → searchByTit(val) 把 this.keyWord 设为输入值、this.page = 1，再调用 requestList()；requestList 中 `if (this.keyWord) params.keyWord = this.keyWord` 把关键字带入查询（后端按标题或发布会员模糊匹配）。（`callId`: new__supplyDemand__c005__supplyDemandList） → 结果：列表按关键字刷新并回到第 1 页。 （`src/views/publish/supplydemand/supplyDemand.vue#L49-L51`, `src/views/publish/supplydemand/supplyDemand.vue#L501-L505`, `src/views/publish/supplydemand/supplyDemand.vue#L561`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（页码 / 每页条数）` / `@current-change="handleCurrentChange" @size-change="handleSizeChange"`（`src/views/publish/supplydemand/supplyDemand.vue#L252-L255`）
- **前置条件**：分页器 :total 绑定 num（= res.total * 1），:page-size.sync="limit"、:current-page.sync="page"
  1. 条件：仅在点击分页器页码时 → handleCurrentChange(page) 把 this.page 设为目标页后调用 requestList()。（`callId`: new__supplyDemand__c005__supplyDemandList） → 结果：表格切换到目标页数据，行序号按 `(page - 1) * limit + i + 1` 重算。 （`src/views/publish/supplydemand/supplyDemand.vue#L512-L515`, `src/views/publish/supplydemand/supplyDemand.vue#L576-L577`）
  2. 条件：仅在切换每页条数时 → handleSizeChange(size) 把 this.limit 更新为所选条数、this.page 重置为 1 后调用 requestList()。（`callId`: new__supplyDemand__c005__supplyDemandList） → 结果：按新的 limit 从第一页重新拉取列表。 （`src/views/publish/supplydemand/supplyDemand.vue#L495-L499`）

### 修改单条供求的浏览显示次数（`flow_view_display`）
- **触发入口**：`「浏览显示」列的编辑图标（el-popover trigger=click）` / `@hide="saveViewDisplay(scope)"（弹层打开时 @after-enter="noteTextarea = scope.row.viewDisplay"）`（`src/views/publish/supplydemand/supplyDemand.vue#L181-L208`）
- **前置条件**：输入框 maxlength=8 且 oninput 只保留数字，show-word-limit；弹层关闭（@hide）才触发保存，打开期间不发请求
  1. 条件：仅在 row.id 非空 且 this.noteTextarea !== row.viewDisplay 时 → saveViewDisplay({ row, $index: index }) 先执行两个前置 return：`if (!row.id) { this.noteTextarea = ''; return; }`、`if (this.noteTextarea === row.viewDisplay) { this.noteTextarea = ''; return; }`；条件均不成立时才调用 updateViewDisplay({ id: row.id, viewDisplay: this.noteTextarea }) → POST /admin/supplyDemand/updateViewDisplay。（`callId`: new__supplyDemand__c001__updateViewDisplay） → 结果：errno !== 0 时 $message.warning(res.errmsg)；errno === 0 时把 row.viewDisplay 改为新值、`this.tableData.splice(index, 1, row)` 就地替换该行触发视图更新、$message.success('浏览显示已修改')，最后清空 noteTextarea。 （`src/views/publish/supplydemand/supplyDemand.vue#L390-L409`, `src/views/publish/supplydemand/supplyDemand.vue#L184-L195`）

### 置顶 / 取消置顶供求信息（`flow_top_toggle`）
- **触发入口**：`「置顶」列的按钮（文案 `scope.row.onTop ? "已置顶" : "未置顶"`）` / `@click="popupDialog_onTop(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L160-L166`）
- **前置条件**：已置顶行的按钮文字变橙色（:style 按 scope.row.onTop 切换 color: orange）；先弹 $confirm：提示文案为 `您确定要${row.onTop ? '取消' : ''}置顶【${row.title}】吗？`，标题为 `${row.onTop ? '取消' : ''}置顶`，type: 'warning'
  1. 条件：仅在确认框点击确定后 → popupDialog_onTop(row) 用 `await this.$confirm(...)` 等待确认，随后 `await updateSupplyDemandOnTop({ id: row.id, onTop: row.onTop ^ 1 })` → POST /admin/supplyDemand/onTop（用异或取反实现置顶/取消置顶）。（`callId`: new__supplyDemand__c007__updateSupplyDemandOnTop） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 反馈；`res.errno === 0 && this.requestList()` 命中时刷新列表，让「已置顶/未置顶」文案与排序同步。 （`src/views/publish/supplydemand/supplyDemand.vue#L663-L669`）

### 上线 / 下线供求信息（`flow_online_offline`）
- **触发入口**：`操作列的上线/下线按钮（文案 `scope.row.online ? ("下线") : ("上线")`）` / `@click="popupDialog_offline(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L240-L242`）
- **前置条件**：操作列整组按钮需 scope.row.audit != 0，该按钮额外需 scope.row.audit == 1；先打开对应二次确认弹窗：已上线行弹「栏目下线」，未上线行弹「栏目上线」；真正提交时 stateChange 读取的是 this.selectedRow（由 @row-click/@select 的 selectCheckBox 赋值），不是弹窗里的行对象
  1. 条件：无条件 → popupDialog_offline(row) 按 row.online 分支：为真时用 offlineMsgTemplate 生成 offlineMsg（「您确定要将【标题】下线吗？下线之后，该栏目将不在前端小程序界面中显示，请谨慎操作！」）并打开「栏目下线」弹窗；为假时用 onlineMsgTemplate 生成 onlineMsg 并打开「栏目上线」弹窗。 → 结果：对应确认弹窗显示，尚未发请求。 （`src/views/publish/supplydemand/supplyDemand.vue#L720-L728`, `src/views/publish/supplydemand/supplyDemand.vue#L96-L113`, `src/views/publish/supplydemand/supplyDemand.vue#L300-L301`）
  2. 条件：仅在弹窗点「确 定」时（取消则只关闭弹窗） → submit_offline() / submit_online() 分别调用 stateChange(false) / stateChange(true) 并立即把 dialogVisible_offline / dialogVisible_online 置 false；stateChange(flag) 调 uplineSupplyDemand({ id: this.selectedRow.id, online: flag }) → POST /admin/supplyDemand/online。（`callId`: new__supplyDemand__c004__uplineSupplyDemand） → 结果：errno !== 0 时 $message.warning(res.errmsg) 返回；errno === 0 时 $message.success('操作成功')，并在 `(index) % this.limit === 0 && this.page != 1 && this.tableData.length == 1` 成立时把 page 回退一页，最后 requestList() 刷新列表状态列。 （`src/views/publish/supplydemand/supplyDemand.vue#L517-L534`, `src/views/publish/supplydemand/supplyDemand.vue#L730-L738`, `src/views/publish/supplydemand/supplyDemand.vue#L622-L627`）

### 删除供求信息（`flow_delete`）
- **触发入口**：`操作列「删除」` / `@click="popupDialog_delete(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L239`）
- **前置条件**：操作列整组按钮需 scope.row.audit != 0；先打开「信息删除」确认弹窗，文案由 deleteMsgTemplate 的 %CATEGORY% 替换为行标题后生成
  1. 条件：无条件 → popupDialog_delete(row) 置 dialogVisible_delete = true，把 this.id 记录为 row.id，并用 `this.deleteMsgTemplate.replace("%CATEGORY%", row.title)` 生成提示文案。 → 结果：「信息删除」弹窗展示「您确定要删除【标题】吗？删除之后，该栏目将不在前端小程序界面中显示，请谨慎操作！」。 （`src/views/publish/supplydemand/supplyDemand.vue#L712-L718`, `src/views/publish/supplydemand/supplyDemand.vue#L86-L93`, `src/views/publish/supplydemand/supplyDemand.vue#L299`）
  2. 条件：仅在「信息删除」弹窗点「确 定」时 → submit_delete() 调用 requestDelete(this.id) 并立即 dialogVisible_delete = false；requestDelete 调 deleteSupplyDemand({ id }) → POST /admin/supplyDemand/delete。（`callId`: new__supplyDemand__c006__deleteSupplyDemand） → 结果：errno !== 0 时 $message.warning(res.errmsg)；成功时用 delUpdatePage({ oldPage: this.page, data: this.tableData }) 修正页码（当前页最后一条时回退一页）并 requestList() 刷新列表。 （`src/views/publish/supplydemand/supplyDemand.vue#L588-L596`, `src/views/publish/supplydemand/supplyDemand.vue#L740-L743`, `src/common/mixins/commonMixins.js#L60-L73`）

### 将供求信息加到首页轮播（`flow_slide`）
- **触发入口**：`操作列「上轮播」` / `@click="popupDialog_slide(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L243-L246`）
- **前置条件**：按钮可见条件为 scope.row.audit == 1 && scope.row.online && pageTypeThat === 1（且外层 audit != 0）；先弹「添加轮播」确认框，文案为「您确定要【标题】添加至轮播吗？添加后请在轮播列表进行下一步操作，请谨慎操作！」
  1. 条件：无条件 → popupDialog_slide(row) 记录 this.id 与 this.rowData = row，把 onTitle 设为「添加轮播」、slideMsgTemplate 设为带行标题的提示语，并置 dialogVisible_slide = true 打开轮播确认弹窗（模板 v-if="dialogVisible_slide"）。 → 结果：确认弹窗出现，「确 定」按钮处于可点状态（带 v-prevent-re-click 防重复提交）。 （`src/views/publish/supplydemand/supplyDemand.vue#L655-L661`, `src/views/publish/supplydemand/supplyDemand.vue#L116-L124`）
  2. 条件：仅在 params.articleId 与 params.slideImg 均非空时 → toSlide() 组装 params = { shId, upline: 1, slideImg: this.rowData.thumbImg, articleId: this.rowData.id, slideTitle: this.rowData.title, wxPath: 5, publishStatus: 1, slideType: 0, infoType: this.rowData.type, parentSn: 1 }；先 `if (!params.articleId) return;`（静默返回），再 `if (!params.slideImg) return this.$message.warning('请上传配图！')`；通过后 this.loading = true 并调用 addHomeSlide(params) → POST /admin/infoApp/homeSlide/add。（`callId`: new__supplyDemand__c008__addHomeSlide） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errno === 0 ? '添加成功！' : res.errmsg) 反馈；addHomeSlide 的 Promise 只要返回（含业务失败 errno !== 0）都会把 dialogVisible_slide 置 false 并把 loading 复位为 false；只有请求被 reject（网络/拦截器错误）时才走 catch，此分支仅复位 loading，弹窗保持打开、页面不再额外提示。 （`src/views/publish/supplydemand/supplyDemand.vue#L672-L697`）

### 设置每日供应/需求发布次数（`flow_publish_setting`）
- **触发入口**：`发布设置` / `@click="setShow"`（`src/views/publish/supplydemand/supplyDemand.vue#L45`）
- **前置条件**：按钮 v-if="pageTypeThat === 1"，本路由恒渲染；弹窗内两个 type=number 输入框 oninput 限制 `if(value.length>2)value=value.slice(0,2)`，单位「次/天」
  1. 条件：无条件 → setShow() 调 globalConfig({ shId: this.$getShId() }) → GET /admin/chamberConfig/globalConfig。（`callId`: new__supplyDemand__c009__globalConfig） → 结果：`res.errno == 0` 时回填 supplyLimit / demandLimit（`res.supplyLimit * 1 === -1 ? '' : res.supplyLimit`，-1 视为不限并显示空值）并置 dialogVisible_set = true 打开「发布次数设置」弹窗；否则 $message.warning('获取数据出错，请稍后再试') 且不打开弹窗。 （`src/views/publish/supplydemand/supplyDemand.vue#L745-L758`, `src/views/publish/supplydemand/supplyDemand.vue#L63-L83`）
  2. 条件：仅在「发布次数设置」弹窗点「确 定」时 → submit_set() 组装 params = { supplyLimit: this.supplyLimit === '' ? -1 : this.supplyLimit, demandLimit: this.demandLimit === '' ? -1 : this.demandLimit, shId: this.$getShId() } → updateGlobalConfig(params) → POST /admin/chamberConfig/updateGlobalConfig，并立即 dialogVisible_set = false（不等待响应）。（`callId`: new__supplyDemand__c010__updateGlobalConfig） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errno === 0 ? '设置成功！' : res.errmsg) 反馈；空值提交为 -1，代表该类型不限发布次数。 （`src/views/publish/supplydemand/supplyDemand.vue#L760-L770`）

### 跳转权限设置（`flow_permission_setting`）
- **触发入口**：`权限设置` / `@click="toLimit"`（`src/views/publish/supplydemand/supplyDemand.vue#L52`）
- **前置条件**：按钮 v-if="pageTypeThat === 1"，本路由恒渲染
  1. 条件：无条件 → toLimit() 执行 `this.$router.push({ path: '/user/roleList' })`，跳转到角色权限设置页。 → 结果：当前页签保持，进入 /user/roleList 配置角色权限。 （`src/views/publish/supplydemand/supplyDemand.vue#L610-L615`）

### 跳转供求分类设置（`flow_tag_settings`）
- **触发入口**：`供求分类（文案 `{{ pageTypeThat === 1 ? '供求' : '项目合作' }}分类`）` / `@click="goSupplyTagList"`（`src/views/publish/supplydemand/supplyDemand.vue#L53-L56`）
- **前置条件**：两个分支互斥：pageTypeThat === 1 走供求分类页，pageTypeThat === 2 走项目合作分类页
  1. 条件：无条件 → goSupplyTagList()：pageTypeThat === 1 时 `this.$router.push({ path: '/new/supplyTag' })`（new__supplyTag）；pageTypeThat === 2 时 `this.$router.push({ path: '/new/projectTags' })`（new__projectTags，仅当本组件被 project.vue 以 :pageType="2" 复用时生效）。 → 结果：跳转到对应的分类维护页：/new/supplyTag 即分类页 supplyTag.vue；/new/projectTags 是 projectTags.vue 以 <supplyTag :pageType="2"> 复用同一个分类页组件（pageType=2 时按 type=1 查询项目合作分类）。 （`src/views/publish/supplydemand/supplyDemand.vue#L460-L470`）

### 代发布一条供求信息（`flow_add_supply_demand`）
- **触发入口**：`代发布` / `@click="addSupplyDemand()"`（`src/views/publish/supplydemand/supplyDemand.vue#L58`）
- **前置条件**：按钮无 v-if 条件，始终渲染（不区分是否有代发布额度）
  1. 条件：无条件 → addSupplyDemand()：pageTypeThat === 1 时 `this.$router.push({ path: '/new/supplyDemandEdit' })`（new__supplyDemandEdit）；pageTypeThat === 2 时 `this.$router.push({ path: '/new/projectEdit' })`（new__projectEdit）。 → 结果：跳转到对应编辑页新增一条供求信息/项目合作信息（不带 id，编辑页按新增模式渲染）。 （`src/views/publish/supplydemand/supplyDemand.vue#L598-L608`）

### 编辑 / 审核供求信息详情（`flow_edit_supply_demand`）
- **触发入口**：`操作列「编辑」或状态列「待审核」的审核图标` / `@click="popupDialog_modify(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L235`, `src/views/publish/supplydemand/supplyDemand.vue#L217-L221`）
- **前置条件**：操作列「编辑」需 scope.row.audit != 0；audit === 0 的行不渲染操作列按钮组，只能点状态列的审核图标进入；两处入口调用同一个 popupDialog_modify
  1. 条件：仅在 row 非空时 → popupDialog_modify(row)：pageTypeThat === 1 时 `this.$router.push({ path: '/new/supplyDemandEdit', query: { id: row.id } })`（new__supplyDemandEdit），pageTypeThat === 2 时跳 `/new/projectEdit` 并带 id（new__projectEdit）。 → 结果：进入详情编辑页携带 id，可查看并修改该条供求信息、对未审核数据做审核处理。 （`src/views/publish/supplydemand/supplyDemand.vue#L635-L653`, `src/views/publish/supplydemand/supplyDemand.vue#L232-L235`）

### 查看/回复该条供求的评论（`flow_comment`）
- **触发入口**：`操作列「评论」` / `@click="goCommentList(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L236-L238`）
- **前置条件**：需外层 scope.row.audit != 0 且 pageTypeThat === 1，本路由恒满足后者
  1. 条件：仅在 row 非空时 → goCommentList(row) 执行 `this.$router.push({ path: '/dashboard/reply', query: { id: row.id, title: row.title, type: 4 } })`（constant__dashboard__reply 评论回复页，type=4 标识供求评论）。 → 结果：跳转到评论回复页，按该供求的 id 与标题查看评论线程。 （`src/views/publish/supplydemand/supplyDemand.vue#L699-L710`）

### 查看该条供求的阅读明细（`flow_spec_read`）
- **触发入口**：`「浏览次数」列的眼睛图标` / `@click="handle_view(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L174-L180`）
- **前置条件**：图标逐行渲染，无 v-if 条件；该列数字取 `scope.row.viewCount || 0`
  1. 条件：无条件 → handle_view(row) 执行 `this.$router.push({ path: '/new/specRead', query: { id: row.id, title: row.title, type: 'supply' } })`（new__specRead 阅读明细页）。 → 结果：跳转到该供求信息的阅读记录页，type='supply' 告知明细页数据来源。 （`src/views/publish/supplydemand/supplyDemand.vue#L412-L421`）

### 给已上线供求的发布人发通知（`flow_send_msg`）
- **触发入口**：`状态列「已上线」后的「通知」图标` / `@click.stop="sendMsg(scope.row)"`（`src/views/publish/supplydemand/supplyDemand.vue#L223-L226`）
- **前置条件**：该图标仅在 `scope.row.audit === 1 && scope.row.online === true` 分支渲染
  1. 条件：无条件 → sendMsg(row) 执行 `this.$router.push({ path: '/notice/msgSend', query: { msgType: row.type === 2 ? 44 : 43, id: row.id } })`（notice__msgSend 消息发送页），msgType 按行类型区分 43/44。 → 结果：跳转到消息发送页并预置消息类型与目标 id，编辑内容后发送给发布会员。 （`src/views/publish/supplydemand/supplyDemand.vue#L471-L476`）

### 查看发布人信息抽屉（`flow_publisher_drawer`）
- **触发入口**：`「发布人」列的会员姓名 {{ userName }}` / `@click="drawerOpen({type:'toUser',idObj:{userId: userId}})"`（`src/views/publish/supplydemand/supplyDemand.vue#L150-L156`）
- **前置条件**：userId 非空时姓名加 xhy-link-o 可点样式（:class 按 !isIdEmpty(userId) 判断），但 @click 本身无条件绑定；页面底部挂了 <member-drawer ref="memberDrawer"> 与 <user-drawer ref="userDrawer"> 两个全局抽屉容器
  1. 条件：仅在 isIdEmpty(idObj.userId) 为假时（全局 mixin drawerOpen 首行校验） → 点击姓名触发全局 mixin 的 drawerOpen({ type: 'toUser', idObj: { userId } })：在 $nextTick 中取 this.$refs.userDrawer 并调用其 openDrawer(idObj) 打开用户信息抽屉；ref 不存在时只 console.warn('The Drawer component is not yet mounted.')。 → 结果：右侧滑出用户信息抽屉展示该会员资料，不离开当前列表页。 （`src/views/publish/supplydemand/supplyDemand.vue#L150-L156`, `src/views/publish/supplydemand/supplyDemand.vue#L256-L257`, `src/common/mixins/commonMixins.js#L38-L59`）

### 绑定供求咨询的服务窗口（`flow_service_window`）
- **触发入口**：`服务窗口配置（共享组件 serviceWindow 内按钮）` / `@click="clickServiceConfig"`（`src/components/mapDialog/serviceWindow.vue#L3`）
- **前置条件**：共享组件以 <serviceWindow v-if="pageTypeThat === 1" :type="2" style="margin: 0 10px"> 挂在搜索栏右侧，type=2 即供求场景，本路由恒渲染；弹窗标题为「请选择供求绑定的服务窗口」，下拉 placeholder「请选择服务窗口」（filterable、clearable）
  1. 条件：无条件 → 点击「服务窗口配置」执行 clickServiceConfig() → getServeList()：先 serveList({ shId }) → GET /admin/member/service/list 取服务窗口列表，成功后串行调用 getServiceId() → getServiceIdByType({ shId, type: 2 }) → GET /admin/subjectService/getServiceIdByType 取已绑定窗口 id，并置 serviceVis = true 打开弹窗。 → 结果：弹窗展示当前绑定的服务窗口；任一接口 errno !== 0 时 $message.warning(res.errmsg) 且中断后续步骤，弹窗不打开。 （`src/views/publish/supplydemand/supplyDemand.vue#L57`, `src/components/mapDialog/serviceWindow.vue#L4-L32`, `src/components/mapDialog/serviceWindow.vue#L62-L84`）
  2. 条件：仅在弹窗点「确 定」时 → setServiceConfig() 调 updateSubjectService({ shId, type: 2, serviceId: this.serviceId || 0 }) → POST /admin/subjectService/updateSubjectService，成功时 $message.success('设置成功') 并 serviceVis = false。 → 结果：供求信息在小程序端咨询时进入所选服务窗口；选空则提交 serviceId=0 解除绑定。 （`src/components/mapDialog/serviceWindow.vue#L85-L96`）
  3. 条件：仅在点击弹窗标题旁的「供求咨询可在服务窗口查看」链接时 → jumpToService() 执行 `this.$router.push({ path: '/column/memberServe', query: { type: String(this.type) } })`，跳转服务窗口管理页。 → 结果：离开本页进入 /column/memberServe?type=2 维护服务窗口内容。 （`src/components/mapDialog/serviceWindow.vue#L13`, `src/components/mapDialog/serviceWindow.vue#L97-L104`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__supplyDemand__c001__updateViewDisplay` | saveViewDisplay | `POST /admin/supplyDemand/updateViewDisplay` | `c28e628f9a15d26223deee1512a1c21e13724b978f87b4322f4083090b2d5e24` | if (!row.id) { this.noteTextarea = '' return; } ; if (this.noteTextarea === row.viewDisplay) { this.noteTextarea = '' return; } | `src/views/publish/supplydemand/supplyDemand.vue#L401` |
| `new__supplyDemand__c002__getSupplyTagTree` | getSupplyTagList | `GET /admin/supplyTag/tagTree` | `6b6451ebbe5a581b2020c91c3a54081466def2fffb2600e842ed24c61dd1adfa` | else of if (isProject) | `src/views/publish/supplydemand/supplyDemand.vue#L435` |
| `new__supplyDemand__c003__supplyTagList` | getSupplyTagList | `GET /admin/supplyTag/list` | `4554d3182512a3d534beb133c9aba27737c3b4ff117b57b5227ea10be5bf8132` | if (isProject) | `src/views/publish/supplydemand/supplyDemand.vue#L435` |
| `new__supplyDemand__c004__uplineSupplyDemand` | stateChange | `POST /admin/supplyDemand/online` | `5c4cf63fb99e4806a3311fc03459a99e7c8202ee763631ca4e5708a198600f2e` | - | `src/views/publish/supplydemand/supplyDemand.vue#L518-L521` |
| `new__supplyDemand__c005__supplyDemandList` | requestList | `GET /admin/supplyDemand/list` | `0205c7f2050baf4a4b91932574bf603c8a11b36e0b0a62550e8ebfa96d179caa` | - | `src/views/publish/supplydemand/supplyDemand.vue#L566` |
| `new__supplyDemand__c006__deleteSupplyDemand` | requestDelete | `POST /admin/supplyDemand/delete` | `e6ee4094d1b95bf54117cd06f29b191f257c5212e3d8420892f888067a1603c3` | - | `src/views/publish/supplydemand/supplyDemand.vue#L589-L591` |
| `new__supplyDemand__c007__updateSupplyDemandOnTop` | {{ scope.row.onTop ? "已置顶" : "未置顶" }} | `POST /admin/supplyDemand/onTop` | `e0b231a37dd373349c9f2ac3c26313f9d023738b2934d907c663245d43fc256b` | - | `src/views/publish/supplydemand/supplyDemand.vue#L666` |
| `new__supplyDemand__c008__addHomeSlide` | 确 定 | `POST /admin/infoApp/homeSlide/add` | `9031d33138f122426fc4504a7078925fa70f6b153e84cb6ae50b2d88b99f7b4e` | if (!params.articleId) return; ; if (!params.slideImg) return this.$message.warning('请上传配图！'); | `src/views/publish/supplydemand/supplyDemand.vue#L690` |
| `new__supplyDemand__c009__globalConfig` | 发布设置 | `GET /admin/chamberConfig/globalConfig` | `c74ce41a7914b00ea3ed122f9cda336b7918befc211c639d58d2204ac9f20fd0` | - | `src/views/publish/supplydemand/supplyDemand.vue#L746-L748` |
| `new__supplyDemand__c010__updateGlobalConfig` | 确 定 | `POST /admin/chamberConfig/updateGlobalConfig` | `e179183d22b6b71103fe6c34f6cdcebdca1bdf2afa25d3a8a77bbc16e80658d1` | - | `src/views/publish/supplydemand/supplyDemand.vue#L766` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__supplyDemand__c002__getSupplyTagTree` | `data.list` | `list` | 是 | - | `src/views/publish/supplydemand/supplyDemand.vue#L439` |
| `new__supplyDemand__c003__supplyTagList` | `data.list` | `list` | 是 | - | `src/views/publish/supplydemand/supplyDemand.vue#L439` |
| `new__supplyDemand__c005__supplyDemandList` | `data.list` | `list` | 是 | - | `src/views/publish/supplydemand/supplyDemand.vue#L575` |
| `new__supplyDemand__c005__supplyDemandList` | `data.demandCount` | `demandCount` | 是 | - | `src/views/publish/supplydemand/supplyDemand.vue#L580` |
| `new__supplyDemand__c005__supplyDemandList` | `data.supplyCount` | `supplyCount` | 是 | - | `src/views/publish/supplydemand/supplyDemand.vue#L581` |
| `new__supplyDemand__c005__supplyDemandList` | `data.total` | `total` | 是 | - | `src/views/publish/supplydemand/supplyDemand.vue#L583` |
| `new__supplyDemand__c009__globalConfig` | `data.supplyLimit` | `supplyLimit` | 是 | - | `src/views/publish/supplydemand/supplyDemand.vue#L751` |
| `new__supplyDemand__c009__globalConfig` | `data.demandLimit` | `demandLimit` | 是 | - | `src/views/publish/supplydemand/supplyDemand.vue#L752` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__mapDialog__serviceWindow`（`src/components/mapDialog/serviceWindow.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `new__specRead`（参数：id, title, type，`src/views/publish/supplydemand/supplyDemand.vue#L413-L420`）
  - `push` → `new__supplyTag`（参数：无，`src/views/publish/supplydemand/supplyDemand.vue#L462-L464`）
  - `push` → `new__projectTags`（参数：无，`src/views/publish/supplydemand/supplyDemand.vue#L466-L468`）
  - `push` → `notice__msgSend`（参数：msgType, id，`src/views/publish/supplydemand/supplyDemand.vue#L472-L475`）
  - `push` → `new__supplyDemandEdit`（参数：无，`src/views/publish/supplydemand/supplyDemand.vue#L600-L602`）
  - `push` → `new__projectEdit`（参数：无，`src/views/publish/supplydemand/supplyDemand.vue#L604-L606`）
  - `push` → `user__roleList`（参数：无，`src/views/publish/supplydemand/supplyDemand.vue#L611-L614`）
  - `push` → `new__supplyDemandEdit`（参数：id，`src/views/publish/supplydemand/supplyDemand.vue#L638-L643`）
  - `push` → `new__projectEdit`（参数：id，`src/views/publish/supplydemand/supplyDemand.vue#L645-L650`）
  - `push` → `constant__dashboard__reply`（参数：id, title, type，`src/views/publish/supplydemand/supplyDemand.vue#L701-L708`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__mapDialog__serviceWindow`：搜索栏右侧常驻挂载共享组件 serviceWindow（:type="2" 供求场景），内部再弹一个「请选择服务窗口」对话框；该组件自行发起 serveList / getServiceIdByType / updateSubjectService 三个接口，并可通过链接跳转 /column/memberServe?type=2。（`src/views/publish/supplydemand/supplyDemand.vue#L57`, `src/components/mapDialog/serviceWindow.vue#L1-L34`）
- **[vuex_write]** `Vuex:pageCommonState[this.$route.fullPath]（PAGE_COMMON_STATE）`：pageStateMixin 的 beforeDestroy 把 needSetDataKeyMixin 列出的 page / limit / expireStatus / audit / selectType / keyWord / pageTypeThat / tagType / supplyType 打包，commit('PAGE_COMMON_STATE', [this.currentRouteName, {...旧值, ...新值}]) 写入 Vuex 列表通用状态缓存，供下次进入同一路由时回填筛选条件。（`src/common/pageStateMixin.js#L22-L39`, `src/views/publish/supplydemand/supplyDemand.vue#L378-L379`, `src/store/modules/user.js#L120-L122`）
- **[api_mutation]** `POST /admin/supplyDemand/updateViewDisplay、POST /admin/supplyDemand/online、POST /admin/supplyDemand/onTop、POST /admin/supplyDemand/delete、POST /admin/infoApp/homeSlide/add、POST /admin/chamberConfig/updateGlobalConfig`：页面内的六类写操作分别由 saveViewDisplay / stateChange / popupDialog_onTop / requestDelete / toSlide / submit_set 发起；其中 saveViewDisplay 成功后就地替换该行，stateChange / popupDialog_onTop / requestDelete 成功后调用 requestList() 刷新列表，toSlide 与 submit_set 成功后只提示并复位弹窗/loading，不重新拉取列表。（`src/views/publish/supplydemand/supplyDemand.vue#L401`, `src/views/publish/supplydemand/supplyDemand.vue#L518-L521`, `src/views/publish/supplydemand/supplyDemand.vue#L666`, `src/views/publish/supplydemand/supplyDemand.vue#L589-L591`, `src/views/publish/supplydemand/supplyDemand.vue#L690`, `src/views/publish/supplydemand/supplyDemand.vue#L766`）
- **[route_navigation]** `/column/memberServe?type=2`：共享组件 serviceWindow 的「供求咨询可在服务窗口查看」链接调用 jumpToService()，$router.push 到服务窗口管理页。（`src/components/mapDialog/serviceWindow.vue#L97-L104`）

- **边界/异常**：未选中表格行（this.selectedRow 为 null）时点上线/下线并在弹窗点「确 定」 → stateChange 内直接读取 `this.selectedRow.id` 抛 TypeError，请求不会发出；selectedRow 只由 @row-click / @select 的 selectCheckBox 赋值，且 @select-all 的 cancelSelectAll 会把它清空，因此「先全选再取消」后必须重新点击目标行。（`src/views/publish/supplydemand/supplyDemand.vue#L517-L521`, `src/views/publish/supplydemand/supplyDemand.vue#L622-L632`, `src/views/publish/supplydemand/supplyDemand.vue#L131-L132`）
- **边界/异常**：上轮播行没有缩略图（thumbImg 为空）或没有有效 id → toSlide 中 `if (!params.articleId) return;` 静默返回；`if (!params.slideImg) return this.$message.warning('请上传配图！')` 只提示不发请求，弹窗保持打开。（`src/views/publish/supplydemand/supplyDemand.vue#L685-L686`）
- **边界/异常**：在置顶确认框点「取 消」 → popupDialog_onTop 用 `await this.$confirm(...)` 但没有 try/catch，取消产生的 rejection 未被捕获（控制台出现未处理拒绝），后续 updateSupplyDemandOnTop 不会执行，行状态不变。（`src/views/publish/supplydemand/supplyDemand.vue#L663-L669`）
- **边界/异常**：列表接口返回 errno !== 0 → requestList 在 `if (res.errno !== 0) return this.$message.warning(res.errmsg)` 处提前返回，tableData / num 保持上一次结果，且因 tableLoading 只在成功分支（L584）复位，表格 v-loading 会一直停留在加载态。（`src/views/publish/supplydemand/supplyDemand.vue#L565-L567`, `src/views/publish/supplydemand/supplyDemand.vue#L576-L584`）
- **边界/异常**：状态筛选为「全部」（selectType === 0） → requestList 中执行 `delete params.online`、`delete params.audit`，请求不带审核/上线条件，展示全部数据；选择具体状态后 selectType !== 0，audit（可能为 0）会被真实带到请求里。（`src/views/publish/supplydemand/supplyDemand.vue#L556-L559`）
- **边界/异常**：状态筛选切到「已过期」（e == 5） → handleChange 只把 expireStatus 置 true（不改 audit / upline），requestList 走 `if (this.expireStatus)` 分支强制带 audit = 1 与 expireStatus = true（源码注释「过期只搜索 审核通过的」）；切到其它状态时 handleChange 首行先把 expireStatus 复位为 false。（`src/views/publish/supplydemand/supplyDemand.vue#L477-L494`, `src/views/publish/supplydemand/supplyDemand.vue#L542-L551`）
- **边界/异常**：pageTypeThat === 2（项目合作）相关分支 → 本路由在路由表未配置 props，pageType 取默认值 1，因此 addSupplyDemand / popupDialog_modify / goSupplyTagList / getSupplyTagList 的 === 2 分支（/new/projectEdit、/new/projectTags、supplyTagList 接口）在本页不可达；它们只在「项目合作」页 project.vue 以 <supplydemand :pageType="2"> 复用同一个 SFC（/new/project）时生效。（`src/views/publish/supplydemand/supplyDemand.vue#L283-L288`, `src/views/publish/supplydemand/supplyDemand.vue#L460-L470`, `src/views/publish/supplydemand/supplyDemand.vue#L598-L607`, `src/views/publish/project/project.vue#L1-L7`）
- **边界/异常**：发布设置弹窗读取 globalConfig 失败 → `res.errno == 0` 不成立时只 $message.warning('获取数据出错，请稍后再试')，不回填次数、也不设置 dialogVisible_set，弹窗不打开。（`src/views/publish/supplydemand/supplyDemand.vue#L749-L757`）
- **边界/异常**：搜索框逐字输入 → @input 直接调用 searchByTit → requestList，没有防抖/节流，连续输入会并发多个 GET /admin/supplyDemand/list 请求，先发出的响应可能后到并覆盖列表（无请求序号校验）。（`src/views/publish/supplydemand/supplyDemand.vue#L49-L51`, `src/views/publish/supplydemand/supplyDemand.vue#L501-L505`）
- **边界/异常**：离开页面后再次进入（pageStateMixin 从 Vuex pageCommonState 回填筛选条件） → 回填只覆盖 needSetDataKeyMixin 列出的 page / limit / expireStatus / audit / selectType / keyWord / pageTypeThat / tagType / supplyType，upline 不在缓存键里、保持 data 默认值 0；若离开前停在「已上线」(selectType=3 时 audit=1、upline=1)，返回后状态下拉仍显示「已上线」，但首屏 requestList 走 `audit > 0` 分支带 audit=1、online=0，实际查询的是「已下线」数据。（`src/views/publish/supplydemand/supplyDemand.vue#L378-L379`, `src/views/publish/supplydemand/supplyDemand.vue#L355`, `src/views/publish/supplydemand/supplyDemand.vue#L546-L548`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 serviceWindow（src/components/mapDialog/serviceWindow.vue）内部的三个接口 serveList / getServiceIdByType / updateSubjectService 与弹窗交互未在页面契约 apiCalls 中登记，本说明只据该组件源码描述其触发顺序，未展开到字段级。（`src/views/publish/supplydemand/supplyDemand.vue#L57`, `src/components/mapDialog/serviceWindow.vue#L36-L105`）
- **[runtime_dependent]**（`refId=None`）：上下线提交采用「先打开确认弹窗、再由 submit_online / submit_offline 读取 this.selectedRow」的间接模型，实际选中的行取决于 Element UI 表格 @row-click / @select 与按钮点击的冒泡时序，属运行时行为，无法从静态切片完全确定。（`src/views/publish/supplydemand/supplyDemand.vue#L131-L132`, `src/views/publish/supplydemand/supplyDemand.vue#L517-L521`, `src/views/publish/supplydemand/supplyDemand.vue#L730-L738`）
