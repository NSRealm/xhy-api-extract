# `/notice/receiptList` — 消息通知 > 消息回执

- **`pageId`**：`notice__receiptList` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/notice/receiptList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L863-L871`

## 一、页面概览

「消息回执」页（/notice/receiptList）位于「消息通知 -> 消息回执」，是单条回执/表决消息的收件人处理明细表：由消息列表页（/notice/msgList）表格「发送结果」列的查看图标按钮（el-icon-view）触发 goReceiptList，携带 query（title / id / type / q）进入，按 id 分页拉取收件人的会员身份、单位、发送状态、处理状态与处理结果。页面唯一后端接口是 GET /admin/receiptMessage/receiptList，支持处理状态下拉筛选、姓名/单位关键字 debounce 搜索、分页与页大小切换，并用 pageStateMixin 把 page/size/readStatus 写回 Vuex 以便回退后恢复。左侧菜单显隐由后端 res.path 运行时重算，不限制已登录管理员的 URL 直达。

## 二、四层权限与入口约束

- **访问入口**：由消息列表页（/notice/msgList）表格「发送结果」列的查看图标按钮（el-icon-view，位于 v-if="scope.row.sendTime" 的已发送行）触发 goReceiptList，以 $router.push({path: '/notice/receiptList', query: {title, id, type, q: confirmType || ''}}) 携带 title / id / type / q 进入，表决类消息也以 type=51 走同一入口；源码中除左侧导航（后端菜单下发该路径时）外，显式跳转到本页的业务代码仅此一处。路由在菜单树中归属「消息通知 -> 消息回执」，路由表声明 meta.hidden: true（默认隐藏，是否出现在左侧导航由后端菜单路径 /notice/receiptList 经 permission.js 重算）。
- **URL 参数**：id=回执消息 ID（本页全部列表查询的主键，缺失时 created 直接 return，不加载任何数据）；title=页面顶部标题文案（渲染在带 -webkit-line-clamp: 2 的 div 文本与 title 属性上）；type=消息类型（3 回执消息 / 51 表决），决定处理状态下拉的选项文案与「已收到/已回复/已表决」选项是否出现；q=回执确认类型（传给 confirmType，3 表示需要回复，其余按需要确认收到处理），仅 type 为 3 时参与文案计算

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/receiptList`） · 静态隐藏：`True`
- 路由表声明了 hidden: true（staticHidden: true），但没有配置 meta.adminPerm，也不存在针对本路由的硬编码隐藏覆盖；其显隐完全由后端菜单路径是否包含 /notice/receiptList 决定
- 运行时由 permission.js 第 42–44 行在 getAddRoute 中按后端返回的 res.path 与本地路由 path 比对重算 child.meta.hidden：后端返回该路径时左侧菜单显示，未返回时隐藏；该计算只影响左侧导航，不影响路由注册与地址栏访问

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 第 135 行的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）范围内；缺少 shId / adminId / authorization 时 beforeEach 统一 next({path:'/login'})
- 登录后 loadChamberRoutes 经 getAddRoute 计算 meta.hidden 并 router.addRoutes 全量注册动态路由，beforeEach 只校验登录态与 to.matched[].meta.adminPerm；本路由 adminPermGuardLevel 为 null 且无物理裁剪，已登录管理员可直接通过地址栏打开 /notice/receiptList

### 2.3 页内控件门控（`uiElementGuards`）
- 处理状态下拉选项按 type 裁剪：第 3 项 label 由 getReadLabel 计算（type === 3 为「已读未处理」，type === 51 为「已读未表决」，否则「已读」）；第 4 项 v-if="showConfirmOption"（type === 3 || type === 51）才渲染，label 由 confirmTypeLabel 计算（type === 51 为「已表决」；type === 3 时 Number(confirmType) === 3 ?「已回复」:「已收到」）
- 发送状态列按 scope.row.subStatus*1 分支渲染：1 已发送（订阅消息）、2 已发送（模板消息）、3 已发送（短信）、4 已发送（邮件消息）、-1 发送失败（橙色）、-2 未发送（微信）（橙色）
- 处理状态列文案由 getReadStatusLabel 按 readStatus 与 type 计算，readStatus === 0 显示「未读」并附加 #999999 置灰样式（getReadStatusStyle）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页唯一关联接口 GET /admin/receiptMessage/receiptList 命中 xhy-api 后端契约，鉴权层为 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager，请求须携带 Bearer Token；全局 Axios 还会自动补齐 shId（以及有分支机构身份时的 branchId），并在请求头计算 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件 → pageStateMixin 的 created 以 this.$route.fullPath 作为 key，从 Vuex 的 pageCommonState 中取出上次离开本页时缓存的字段，并回填到当前实例同名 data（本页缓存字段为 page / size / readStatus）。；结果：筛选状态与分页位置在反复进入本页时得以保留；缓存为空时不做任何覆盖。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/notice/receiptList.vue#L115`）
2. **[created]** 条件：无条件 → 声明需要缓存的字段 needSetDataKeyMixin = ['page', 'size', 'readStatus']，并把 readStatus 兜底为 -2（全部）；随后从 $route.query 取 {title, id, type, q}，若 id 为空立即 return 不加载数据；否则赋值 title / id / type*1 / confirmType=q*1 并调用 getList() 发起 GET /admin/receiptMessage/receiptList（必传 page / size / id，readStatus !== -2 时才带 readStatus，keyword 非空时才带 keyword）。（覆盖 `callId`: notice__receiptList__c001__receiptList）；结果：首屏按 URL 带入的 id 渲染该条回执消息的收件人明细（res.list 写入 list，res.total 写入 total）。 （证据：`src/views/notice/receiptList.vue#L114-L125`, `src/views/notice/receiptList.vue#L186-L199`）

## 四、用户核心交互流

### 按处理状态筛选收件人明细（`flow_filter_read_status`）
- **触发入口**：`处理状态下拉（全部 / 未读 / 已读… / 已收到·已回复·已表决）` / `@change="handleSizeChange"`（`src/views/notice/receiptList.vue#L8-L13`）
- **前置条件**：URL 已携带 query.id（否则 created 提前 return，页面无数据可筛）；下拉第 4 项仅在 type === 3 || type === 51 时才渲染
  1. 条件：无条件 → handleSizeChange() 先把 this.page 重置为 1，再调用 getList() 重新请求 /admin/receiptMessage/receiptList；params 中只有 this.readStatus !== -2 时才附加 readStatus，选择「全部」（-2）时该字段不下发。（`callId`: notice__receiptList__c001__receiptList） → 结果：列表按新的处理状态从第 1 页重新加载，total 同步刷新。 （`src/views/notice/receiptList.vue#L181-L184`, `src/views/notice/receiptList.vue#L186-L195`）

### 按姓名或单位关键字搜索（`flow_keyword_search`）
- **触发入口**：`请输入姓名或单位搜索` / `@input="iptSearch"`（`src/views/notice/receiptList.vue#L15-L16`）
- **前置条件**：输入框 v-model.trim 绑定 keyword，clearable 清空同样触发输入事件；URL 已携带 query.id
  1. 条件：无条件（输入即触发，内部 debounce 合并） → iptSearch 是 debounce 包装后的函数，合并连续输入后调用 handleSizeChange()：page 归 1 并调用 getList()，keyword 非空时才作为参数下发。（`callId`: notice__receiptList__c001__receiptList） → 结果：列表按关键字过滤后从第 1 页重新加载，连续键入不会逐字放大请求。 （`src/views/notice/receiptList.vue#L177-L179`, `src/views/notice/receiptList.vue#L192-L193`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`el-pagination（total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" / @current-change="getList"`（`src/views/notice/receiptList.vue#L70-L80`）
- **前置条件**：URL 已携带 query.id；page-size 候选来自全局 mixin 的 pageSizeArrayMixin
  1. 条件：改变每页条数（@size-change） → handleSizeChange() 把 page 归 1 后调用 getList()，按新的 size 请求第一页。（`callId`: notice__receiptList__c001__receiptList） → 结果：以新页大小重新加载第一页数据并刷新 total。 （`src/views/notice/receiptList.vue#L78`, `src/views/notice/receiptList.vue#L181-L184`）
  2. 条件：点击页码或上一页/下一页（@current-change） → 直接调用 getList()，params 取当前 page / size / id（以及已选 readStatus、keyword）。（`callId`: notice__receiptList__c001__receiptList） → 结果：加载目标页的收件人明细，序号列按 page/size 重新计算（scope.$index + 1 + (page-1)*size）。 （`src/views/notice/receiptList.vue#L79`, `src/views/notice/receiptList.vue#L186-L191`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/notice/receiptList.vue#L17`）
  1. 条件：无条件 → returnBack() 来自全局 mixin：先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 回退一个历史记录（返回上游消息列表）。 → 结果：回到进入本页前的上一页：正常从消息列表 /notice/msgList 进入时即回到消息列表，若以地址栏直达打开本页则回退到浏览器历史上一页而非本页上游；离开前 page / size / readStatus 由 pageStateMixin 的 beforeDestroy 写回 Vuex。 （`src/common/mixin.js#L423-L426`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `notice__receiptList__c001__receiptList` | 初始化/加载 | `GET /admin/receiptMessage/receiptList` | `af81d05a30b90a36c824ef7bf34f42ebc39ab1d3111a8c44d040ae152ebe43d3` | - | `src/views/notice/receiptList.vue#L195` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `notice__receiptList__c001__receiptList` | `data.list` | `list` | 是 | - | `src/views/notice/receiptList.vue#L198` |
| `notice__receiptList__c001__receiptList` | `data.total` | `total` | 是 | - | `src/views/notice/receiptList.vue#L199` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[vuex_write]** `Vuex:pageCommonState[$route.fullPath]`：pageStateMixin 的 beforeDestroy 按 needSetDataKeyMixin = ['page','size','readStatus'] 组装快照并 commit PAGE_COMMON_STATE，key 为 this.$route.fullPath（即 currentRouteName），下次进入本页时回填。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`, `src/views/notice/receiptList.vue#L115`）

- **边界/异常**：直接访问 /notice/receiptList 且 URL 未携带 query.id → created 中 if (!id) return; 提前结束，不调用 getList，页面标题为空、表格无数据、total 保持 0，也不弹任何提示。（`src/views/notice/receiptList.vue#L118-L124`）
- **边界/异常**：当前页码超过最大页（this.page > Math.ceil(this.total / this.size)） → getList 末尾调用 handleSizeChange() 回到第 1 页并重新请求：total > 0 时只会额外多发一次请求即满足条件退出；但 total 为 0 时条件恒成立（1 > Math.ceil(0/size) 即 1 > 0），handleSizeChange 再次触发 getList，两者互不 await，形成持续自我触发的列表请求循环，直到组件销毁（选择出 0 条结果的筛选/搜索即可触发）。（`src/views/notice/receiptList.vue#L200-L202`）
- **边界/异常**：接口返回 res.errno !== 0 → 只执行 this.$message.warning(res.errmsg) 后 return，list 与 total 不被覆盖，界面保留上一次成功加载的数据，getList 末尾的页码纠正也被跳过。（`src/views/notice/receiptList.vue#L196`）
- **边界/异常**：接口请求本身失败（HTTP 4xx/5xx、断网或超时，axios 响应拦截器 reject） → 非 401/556 的失败由 axios 响应拦截器弹出「后台不能连接，请检查网络或联系协会易系统管理员」并以 reject 结束（401/556 先走登录过期处理，之后同样落到 reject）；getList 没有 try/catch，await 之后的 list/total 更新与页码纠正都不会执行，且 created 与表格事件对 getList 的调用均未 .catch，产生未捕获的 Promise rejection。（`src/plugins/axios.js#L177-L196`, `src/views/notice/receiptList.vue#L195-L202`）
- **边界/异常**：type 既不是 3 也不是 51（例如普通通知回执明细） → 处理状态下拉只有「全部 / 未读 / 已读」三项，第 4 项因 showConfirmOption 为 false 不渲染；getReadStatusLabel 也只可能返回「未读」「已读」或空串。（`src/views/notice/receiptList.vue#L144-L146`, `src/views/notice/receiptList.vue#L152-L176`）
- **边界/异常**：连续在搜索框键入关键字 → iptSearch 是 debounce 包装，连续输入被合并成一次 handleSizeChange → getList，只发一次列表请求。（`src/views/notice/receiptList.vue#L177-L179`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：title / id / type / q 四个 query 参数完全由消息列表页（/notice/msgList）的 goReceiptList 拼装，本页只做 type*1、q*1 的数值转换与文案分支，不校验 id 合法性；type 传入非 3/51 时处理状态文案会退化为通用「已读」，属运行时由入口页决定的行为。（`src/views/notice/msgList.vue#L295-L300`, `src/views/notice/receiptList.vue#L118-L123`, `src/views/notice/receiptList.vue#L152-L176`）
