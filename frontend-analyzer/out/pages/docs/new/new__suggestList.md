# `/new/suggestList` — 信息发布 > 意见建议

- **`pageId`**：`new__suggestList` · **菜单域**：`new` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/member/suggestList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L790-L797`

## 一、页面概览

「意见建议」页（/new/suggestList）位于「信息发布 -> 意见建议」，是会员意见建议的只读列表页：只有一张 el-table（序号 / 姓名 / 会员身份 / 单位名称 / 单位职务 / 意见建议 / 提交时间）与底部分页器，页面不提供新增、编辑、删除按钮。左侧菜单显隐由 permission.js 依据后端返回的 res.path 动态重算 meta.hidden 决定；路由准入只校验登录态、不按后端菜单路径阻断 URL 直达，也无 adminPerm 级别拦截。页面在 created 中调用 GET /admin/suggest/list（参数 shId、page、size）取当前协会第一页 10 条数据，翻页或切换每页条数时复用同一方法重新请求；「意见建议」列用 el-tooltip 承载超长全文。

## 二、四层权限与入口约束

- **访问入口**：左侧导航「信息发布 -> 意见建议」进入 /new/suggestList（后端菜单返回该路径时才在左侧显示）；已登录管理员也可直接用 URL 打开。代码中未发现其它页面以 $router.push 指向该路径，唯一入口为菜单。
- **URL 参数**：本页不读取 $route.query / $route.params；分页状态只存在于组件 data（page=1、size=10），不随路由参数传递，刷新页面回到第 1 页。

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/new/suggestList`） · 静态隐藏：`False`
- 路由未设置静态隐藏（meta 只有 title「意见建议」），也未配置 meta.adminPerm，不在 permission.js 硬编码隐藏名单内。
- 运行时由 permission.js 第 42–44 行重算 child.meta.hidden：未设置 adminPerm 的菜单按 checkPathExistence(role, '/new', '/new/suggestList') 判断后端返回的 res.path 是否包含本路径——后端菜单返回该路径时左侧显示「信息发布 -> 意见建议」，未返回时隐藏；该计算只影响左侧导航显隐。

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不属于免登录白名单（whiteList 不含本路径）且 requiresLogin 为真：getShId() / getAdminId() / getAuthorization() 任一为空即 next({ path: '/login' })，未登录无法进入。
- 登录后 loadChamberRoutes 拉取协会详情并 router.addRoutes 全量注册 asyncRouterMap 动态路由；beforeEach 只按登录态与 to.matched 上的 meta.adminPerm 拦截，不按后端 res.path 阻断 URL 直达——本路由无 adminPerm，也无 proRouter 物理裁剪，已登录管理员可直接用 URL 打开。

### 2.3 页内控件门控（`uiElementGuards`）
- 页面无任何按钮/区块的 v-if 或 :disabled 条件：el-table 与 el-pagination 均无条件渲染。
- 「意见建议」列（prop=suggest）用 el-tooltip（placement=bottom、slot 内容最大宽度 800px）承载全文，单元格本身用 .over-text 截断显示。
- 「序号」列不取后端字段，按 `scope.$index + 1 + (page - 1) * size` 计算。
- 分页器 :page-sizes 取全局 mixin src/common/mixins/commonMixins.js 提供的 pageSizeArrayMixin = [10, 20, 50, 100]（本页未定义该字段），:current-page.sync / :page-size.sync 与组件 page、size 双向绑定。
- 「序号」列表头声明 sortable（el-table 本地排序、非服务端排序），但排序字段 prop=index 不在行数据中，页面也未监听 sort-change 事件，点击排序箭头不会发起请求。

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约（GET /admin/suggest/list），均须经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入当前协会 shId 与 branchId，并计算 MD5 sign / signTimeStamp 请求头，响应拦截统一处理 401/556 会话过期。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 组件 created 钩子调用 getSuggestList()：组装 params = { shId: this.$getShId(), page: this.page（初值 1）, size: this.size（初值 10） }，调用 suggestList(params) → GET /admin/suggest/list。（覆盖 `callId`: new__suggestList__c001__suggestList）；结果：errno === 0 时以 res.data.list 覆盖 list、res.data.total 覆盖 total，渲染第一页 10 条意见建议与总条数；首次进入无任何前置请求与 await，单次请求即完成首屏。 （证据：`src/views/member/suggestList.vue#L43-L54`, `src/views/member/suggestList.vue#L57-L69`, `src/api/member.js#L872-L874`）

## 四、用户核心交互流

### 翻页与切换每页条数查看意见建议（`flow_pagination`）
- **触发入口**：`底部分页器（页码 / 每页条数）` / `@current-change="getSuggestList" @size-change="handleSizeChange"`（`src/views/member/suggestList.vue#L30-L33`）
- **前置条件**：接口已返回 total > 0，分页器有可点击页码；分页器 :current-page.sync="page"、:page-size.sync="size" 与 data 双向绑定
  1. 条件：仅在点击分页器页码时 → :current-page.sync 先把 page 更新为目标页，随后 @current-change="getSuggestList" 直接以该 page 与当前 size 再次调用 GET /admin/suggest/list（无 ifCondition、无分页校验）。（`callId`: new__suggestList__c001__suggestList） → 结果：list 与 total 被新一页数据覆盖，序号列按 scope.$index + 1 + (page - 1) * size 重新计算。 （`src/views/member/suggestList.vue#L30-L33`, `src/views/member/suggestList.vue#L57-L69`）
  2. 条件：仅在切换每页条数时 → @size-change="handleSizeChange" 先把 this.page 重置为 1（而不是保留当前页），再调用 getSuggestList()，size 由 :page-size.sync 同步为所选值。（`callId`: new__suggestList__c001__suggestList） → 结果：页面回到第一页并按新的 size 条数展示，total 不变。 （`src/views/member/suggestList.vue#L71-L74`, `src/views/member/suggestList.vue#L30-L33`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `new__suggestList__c001__suggestList` | getSuggestList | `GET /admin/suggest/list` | `897044db7f677e82cd0bae400a2f36bd8db661fbeff544b557fb4c3dafda5927` | - | `src/views/member/suggestList.vue#L63` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `new__suggestList__c001__suggestList` | `data.list` | `list` | 是 | - | `src/views/member/suggestList.vue#L66` |
| `new__suggestList__c001__suggestList` | `data.total` | `total` | 是 | - | `src/views/member/suggestList.vue#L67` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- 无显著状态/外部副作用。

- **边界/异常**：GET /admin/suggest/list 返回 errno !== 0 → getSuggestList 内 `if (res.errno !== 0) return this.$message.warning(res.errmsg)` 提前返回，list / total 保持上一次结果，表格不清空。（`src/views/member/suggestList.vue#L63-L64`）
- **边界/异常**：接口返回成功但 data 缺失或 list / total 为空 → 先 `res = res.data || {}` 兜底，再 `this.list = res.list || []`、`this.total = res.total || 0`，表格显示暂无数据、分页器 total 为 0，不抛异常。（`src/views/member/suggestList.vue#L65-L67`）
- **边界/异常**：当前页数据被后端清空（如 page 超出实际页数） → 本页不校验返回条数、也不回退页码，仍按原 page 请求并展示空表，需用户手动点击页码或切换每页条数触发 handleSizeChange 才会把 page 重置为 1。（`src/views/member/suggestList.vue#L57-L69`, `src/views/member/suggestList.vue#L71-L74`）
- **边界/异常**：某条意见建议的 suggest 字段为长文本 → 单元格用 .over-text 单行截断，鼠标悬停时 el-tooltip 以最大宽度 800px 的 slot 内容展示全文。（`src/views/member/suggestList.vue#L16-L24`）
- **边界/异常**：页面无任何写操作入口 → 模板中没有 @click / 编辑 / 删除 / 新增按钮，也不存在批量选择列；本页仅提供查询与展示，不存在误改数据的交互路径。（`src/views/member/suggestList.vue#L1-L35`）
- **边界/异常**：GET /admin/suggest/list 网络异常或 HTTP 非 2xx → suggestList(params).then(...) 未挂 .catch：请求失败时页面自身不提示、list / total 保持上一次结果，并在控制台留下未捕获的 Promise rejection；可见的错误提示来自全局 Axios 响应拦截器（非 401/556 弹「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 触发 handleSessionExpiration 清理会话并跳 /login）。（`src/views/member/suggestList.vue#L63-L69`, `src/plugins/axios.js#L172-L197`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：契约 uiSemantics.triggers 未登记分页器上的 @current-change / @size-change（el-pagination 的组件内事件），本说明按源码第 30–33 行补记；除该分页交互外模板再无其它事件绑定，页面无 Vuex / Storage 读写。（`src/views/member/suggestList.vue#L30-L33`, `src/views/member/suggestList.vue#L52-L54`）
