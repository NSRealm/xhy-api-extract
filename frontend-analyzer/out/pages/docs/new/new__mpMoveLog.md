# `/new/mpMoveLog` — 信息发布 > 公众号同步记录

- **`pageId`**：`new__mpMoveLog` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/publish/mpMove/mpMoveLog.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L706-L714`

## 一、页面概览

「公众号同步记录」页（/new/mpMoveLog）位于「信息发布 -> 公众号同步记录」，用于查看公众号文章「预览/同步」任务的执行结果。页面在 created 钩子调用 getList() 分页拉取同步记录，表格按 result 渲染「成功/同步中/失败/待同步/已撤销」，仅待同步（result === -2）的行出现「撤销」按钮，点击后二次确认并调用 /admin/infoApp/article/syncCancel 撤销定时发送，成功后重新拉取当前页。「返回」按钮先 $closeTagView 关闭页签再 $router.go(-1) 回退；左侧菜单显隐由后端 res.path 重算，路由准入只校验登录态。

## 二、四层权限与入口约束

- **访问入口**：由「信息发布 -> 新闻动态」列表页 newsEvents.vue（路由 /new/NewsEvents）的「更多功能」下拉项「同步公众号记录」（:command="2" → moreFunClick 的 case 2）触发 goMpMoveLog()，执行 this.$router.push({ path: '/new/mpMoveLog' }) 进入；也可由已登录管理员通过 URL 直达。左侧菜单归属「信息发布 -> 公众号同步记录」。
- **URL 参数**：本页不读取 $route.query / $route.params；页码与每页条数由组件 data 自行维护（初始 page=1、size=10），并未从路由参数带入任何查询条件。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/mpMoveLog`） · 静态隐藏：`True`
- 静态路由元信息声明 hidden: true（staticHidden），但未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内，因此该静态 hidden 不是最终结论。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：未设置 adminPerm 的菜单按后端返回的 res.path 是否包含 /new/mpMoveLog 决定——后端菜单返回该路径时左侧显示「信息发布 -> 公众号同步记录」，未返回时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不属于免登录白名单（whiteList 不含本路径）且 requiresLogin 为真：getShId() / getAdminId() / getAuthorization() 任一为空即 next({ path: '/login' })，未登录无法进入。
- 登录后 router.addRoutes 全量注册 asyncRouterMap 动态路由，beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截；本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接通过 URL 打开。

### 2.3 页内控件门控（`uiElementGuards`）
- 「撤销」按钮仅在行 result === -2 时渲染（v-if="scope.row.result === -2"），其余状态行不出现该按钮。
- 「同步状态」列按 result 分别渲染 1=成功、0=同步中、-1=失败、-2=待同步、-3=已撤销；各状态为独立 v-if，没有 else 兜底。
- 「同步时间」列在 result === -2 时显示 row.sendTime（定时发送时间），其余状态显示 row.createTime。
- 「标题配图」「标题」两列以 v-if="scope.row.articles && scope.row.articles.length" 为前提，「文章数量」列的条件是 v-if="scope.row.articles && (scope.row.articles instanceof Array)"：articles 缺失/非数组时三列单元格均留空，但 articles 为空数组（[]）时「文章数量」仍会渲染 0，配图与标题则因 length 为 0 而留空。
- 「返回」按钮无条件渲染于右上角工具栏；分页器使用 :page-size.sync="size"、:page-sizes="pageSizeArrayMixin"（全局 mixin 默认 [10, 20, 50, 100]）。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 2 个接口契约均命中 xhy-info-service 后端路由（GET /admin/infoApp/article/mpNewsSyncRecords、POST /admin/infoApp/article/syncCancel），需经 Spring Security AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId，附加 MD5 签名（sign + signTimeStamp）与 X-CONSOLE-VERSION 头，不存在匿名放行的接口。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 钩子调用 this.getList()，按源码顺序同步发起 1 个请求、无 await 阻塞：mpNewsSyncRecords({ shId: this.$getShId(), page: this.page, size: this.size })，此时 page=1、size=10。（覆盖 `callId`: new__mpMoveLog__c001__mpNewsSyncRecords）；结果：res.errno !== 0 时 $message.warning(res.errmsg) 直接返回、列表不更新；成功时 res = res.data || {}，this.list = res.list || [] 渲染表格、this.total = res.total || 0 驱动分页。 （证据：`src/views/publish/mpMove/mpMoveLog.vue#L100-L102`, `src/views/publish/mpMove/mpMoveLog.vue#L105-L116`）

## 四、用户核心交互流

### 撤销待同步的公众号定时发送任务（`flow_cancel_pending_sync`）
- **触发入口**：`撤销` / `@click="cancel(scope.row)"（行内按钮，渲染条件 v-if="scope.row.result === -2"）`（`src/views/publish/mpMove/mpMoveLog.vue#L69-L73`）
- **前置条件**：该行同步状态 result === -2（待同步），否则「撤销」按钮不渲染；需在二次确认弹窗中点击「确定」
  1. 条件：无条件 → cancel(row) 先弹出二次确认框 this.$confirm(`确定撤销定时发送吗？`, "警告", { confirmButtonText: "确定", cancelButtonText: "取消", type: "warning" })。 → 结果：点击「确定」进入 .then 分支继续撤销；点击「取消」或关闭弹窗时 Promise reject，不发起任何后端请求。 （`src/views/publish/mpMove/mpMoveLog.vue#L118-L123`, `src/views/publish/mpMove/mpMoveLog.vue#L131`）
  2. 条件：仅在二次确认点击「确定」后（$confirm 的 .then 内） → 调用 syncCancel({ id: row.id, shId: this.$getShId() })，以 application/x-www-form-urlencoded 提交 POST /admin/infoApp/article/syncCancel。（`callId`: new__mpMoveLog__c002__syncCancel） → 结果：res.errno !== 0 时 $message.warning(res.errmsg) 并 return（列表不刷新）；errno === 0 时调用 this.getList() 重新拉取当前页，该行状态由「待同步」变为「已撤销」(-3)。 （`src/views/publish/mpMove/mpMoveLog.vue#L124-L130`, `src/views/publish/mpMove/mpMoveLog.vue#L55-L63`）

### 翻页或切换每页条数重新加载同步记录（`flow_pagination`）
- **触发入口**：`分页器（layout: total, sizes, prev, pager, next）` / `@current-change="getList" / @size-change="handleSizeChange"`（`src/views/publish/mpMove/mpMoveLog.vue#L76-L79`）
- **前置条件**：列表首次加载完成，el-pagination 已渲染并绑定 :total
  1. 条件：仅在切换每页条数时（@size-change） → handleSizeChange() 先把 this.page 重置为 1，再调用 getList()。 → 结果：页码回到第 1 页，随后按新的 size 重新请求列表。 （`src/views/publish/mpMove/mpMoveLog.vue#L139-L142`）
  2. 条件：翻页（@current-change）或上一步重置页码之后 → getList() 以新的 page / size 再次调用 mpNewsSyncRecords —— 与首屏为同一调用点（已由 lifecycleInit 覆盖）。 → 结果：替换表格数据与 total，序号列按 scope.$index + 1 + (page - 1) * size 重新计算。 （`src/views/publish/mpMove/mpMoveLog.vue#L13-L17`, `src/views/publish/mpMove/mpMoveLog.vue#L105-L116`）

### 关闭页签并返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack()"`（`src/views/publish/mpMove/mpMoveLog.vue#L6-L8`）
  1. 条件：无条件 → returnBack() 先执行 this.$closeTagView() 关闭当前「公众号同步记录」多页签，再执行 this.$router.go(-1) 回退上一页。 → 结果：当前页签被移除，历史记录后退一格，回到来源的公众号文章列表页。 （`src/views/publish/mpMove/mpMoveLog.vue#L134-L137`, `src/common/index.js#L250-L260`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__mpMoveLog__c001__mpNewsSyncRecords` | 初始化/加载 | `GET /admin/infoApp/article/mpNewsSyncRecords` | `b9e059f40479c786c3539e407de3371a3a428a0a5bdcd8cc2c3995122ab6ae38` | - | `src/views/publish/mpMove/mpMoveLog.vue#L106-L110` |
| `new__mpMoveLog__c002__syncCancel` | 撤销 | `POST /admin/infoApp/article/syncCancel` | `f8f9a0e56efe2f229eb7c0b6860c734dc5b2a9e7d1efb78f8250bce00b672e32` | - | `src/views/publish/mpMove/mpMoveLog.vue#L124-L127` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__mpMoveLog__c001__mpNewsSyncRecords` | `data.list` | `list` | 是 | - | `src/views/publish/mpMove/mpMoveLog.vue#L114` |
| `new__mpMoveLog__c001__mpNewsSyncRecords` | `data.total` | `total` | 是 | - | `src/views/publish/mpMove/mpMoveLog.vue#L115` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/publish/mpMove/mpMoveLog.vue#L136`）

## 七、副作用与异常边界

- **[api_mutation]** `POST /admin/infoApp/article/syncCancel`：撤销定时发送：仅对待同步（result === -2）记录开放，成功返回 errno === 0 后重新拉取列表，该行显示为「已撤销」。（`src/views/publish/mpMove/mpMoveLog.vue#L118-L131`）
- **[route_navigation]** `this.$router.go(-1)（回退上一页）`：「返回」按钮触发 returnBack()：$closeTagView() 关闭当前页签后 $router.go(-1) 回退到上一页。（`src/views/publish/mpMove/mpMoveLog.vue#L7`, `src/views/publish/mpMove/mpMoveLog.vue#L134-L137`）
- **[vuex_write]** `Vuex:tagsView.visitedViews / SET_NEED_REFRESH`：$closeTagView() 内部 commit('SET_NEED_REFRESH', true) 并 dispatch('delVisitedViews', 当前路由)，移除本页的页签访问记录。（`src/common/index.js#L250-L260`）

- **边界/异常**：GET /admin/infoApp/article/mpNewsSyncRecords 返回 errno !== 0 → $message.warning(res.errmsg) 后直接 return，this.list / this.total 不更新，表格保持上一次结果（首屏时为空表）。（`src/views/publish/mpMove/mpMoveLog.vue#L110-L116`）
- **边界/异常**：撤销确认弹窗点击「取消」或右上角关闭 → $confirm 返回 rejected Promise，.then 内的 syncCancel 不执行，不产生任何后端请求与列表刷新；该 rejection 未追加 .catch，未被捕获。（`src/views/publish/mpMove/mpMoveLog.vue#L118-L131`）
- **边界/异常**：POST /admin/infoApp/article/syncCancel 返回 errno !== 0 → $message.warning(res.errmsg) 并 return，不调用 getList()，行状态保持原样。（`src/views/publish/mpMove/mpMoveLog.vue#L127-L130`）
- **边界/异常**：行数据的 articles 为空数组或缺失 → articles 缺失/非数组时三列单元格均留空（v-if="scope.row.articles && …" 前半段为假）；articles 为空数组时「标题配图」「标题」因 length 为 0 而留空，但「文章数量」的守卫是 instanceof Array，仍会渲染 0。两种情况表格均不报错。（`src/views/publish/mpMove/mpMoveLog.vue#L25-L47`）
- **边界/异常**：result 取值不在 1 / 0 / -1 / -2 / -3 之内 → 「同步状态」列无任何文案（各状态均为独立 v-if，没有 else 分支）；同时「撤销」按钮也不会出现（仅 result === -2 才渲染）。（`src/views/publish/mpMove/mpMoveLog.vue#L55-L63`, `src/views/publish/mpMove/mpMoveLog.vue#L69-L73`）
- **边界/异常**：撤销成功后（syncCancel 返回 errno === 0，.then 内） → 只调用 this.getList() 按当前 page、size 重新拉取列表，不重置 page、也不做页码回退或收敛（区别于 handleSizeChange 的 page=1 复位）；列表内容与 total 完全以后端重新返回的数据为准，前端不本地删除/改写该行（正常情形该行由「待同步」-2 变为「已撤销」-3）。（`src/views/publish/mpMove/mpMoveLog.vue#L128-L130`）
- **边界/异常**：接口发生网络级失败（HTTP 错误或超时），而非业务 errno 非 0 → axios 响应拦截器先统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」；getList() / syncCancel() 的 Promise 链均未追加 .catch，rejection 未被捕获，this.list / this.total 与行状态保持不变，页面也没有需要复位的 loading 或页码。（`src/views/publish/mpMove/mpMoveLog.vue#L105-L116`, `src/views/publish/mpMove/mpMoveLog.vue#L124-L130`, `src/plugins/axios.js#L177-L196`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：列表中的「同步中(0)」「待同步(-2)」「已撤销(-3)」等状态由后端公众号同步/定时发送任务异步推进，前端仅在 created、翻页换页与撤销成功后调用 getList() 重新拉取，页面内没有定时轮询、WebSocket 或事件总线订阅。（`src/views/publish/mpMove/mpMoveLog.vue#L100-L116`）
