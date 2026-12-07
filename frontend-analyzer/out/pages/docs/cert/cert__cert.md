# `/cert/cert` — 证书管理 > 资质提醒

- **`pageId`**：`cert__cert` · **菜单域**：`cert` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/cert/cert.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3181-L3188`

## 一、页面概览

「资质提醒」页（/cert/cert）位于「证书管理 -> 资质提醒」，用于按截止日期、证书类型、是否过期与关键词筛选会员单位证书的到期提醒名单。本路由的左侧菜单显隐由后端 res.path 动态重算，但路由准入只看登录态（无 meta.adminPerm 拦截），二者互不影响。页面在 created 中同时发起 GET /admin/cert/noticeList（提醒名单）与 GET /admin/cert/certList（证书字典）两条请求；行内「跟进记录」跳转 /user/memberFollowUserList 查看该会员跟进记录，顶部「返回」关闭标签并回退上一页。原「提醒」按钮已在模板中整段注释，POST /admin/cert/process 仅作为脚本残留方法保留、当前无入口。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「证书管理 -> 资质提醒」进入 /cert/cert；页面顶部「返回」按钮执行 $closeTagView() 关闭当前标签并 $router.go(-1) 回退上一页。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/cert/cert`） · 静态隐藏：`False`
- 路由以 asyncRouterMap 子路由声明（path: 'cert'、name: 'cert'，meta 仅含 title: '资质提醒'），未设置静态隐藏标记，也没有 meta.adminPerm
- 左侧菜单显隐由 permission.js 的 getAddRoute 第 42–44 行在拿到后端菜单后动态重算 child.meta.hidden：按 checkPathExistence(role, 父级 path, '/cert/cert') 判定，后端返回该路径时左侧菜单显示、未返回时隐藏（仅影响导航展示）
- 本页不在 permission.js 的硬编码隐藏名单内，也无 hardcodedHiddenOverrides 覆盖

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin 为真且本路由不在 permission.js 的 whiteList 白名单数组内：beforeEach 先放行白名单（第 158 行），随后校验 getShId() / getAdminId() / getAuthorization() 三者齐备（第 160 行），任一缺失即 next({path: '/login'})
- 登录后动态路由整体 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由未声明 adminPerm，因此不按后端菜单路径拦截 URL 直达，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 状态列文案二选一：v-if="isExpiration(scope.row.expiredTime)" 成立时显示「已过期」，v-else 显示「正常」
- 操作列只渲染「跟进记录」按钮，受 v-if="scope.row.memberId" 控制；该字段为空的行不出现任何操作按钮
- 原「提醒」按钮（v-if="!scope.row.proceed"）与配套「已提醒」文案在模板第 59–60 行整段注释，当前页面不再渲染
- 截止日期选择器 :clearable="false"（不可清空），且 pickerOptions.disabledDate 以 formatDateTime(v) < formatDateTime(dateTime) 禁选早于当日 00:00:00 的日期（dateTime 为模块加载时生成的当天零点字符串）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：2 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 2 条 xhy-api 后端接口契约（GET /admin/cert/noticeList、GET /admin/cert/certList），二者均需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 请求签名。脚本残留的 POST /admin/cert/process 在后端契约中未匹配到路由。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 先把 this.endTime 初始化为「当前时间 + 7 天」的日期部分（new Date(date.getTime() + 7 * 24 * 60 * 60 * 1000) 经 formatDateTime 后 split(' ')[0]），随后立即调用 this.getList()；该调用没有 await，与紧随其后的证书字典请求按源码顺序同步发起、异步并发完成。getList 组装参数 {shId: this.$getShId(), endTime: this.endTime, page: this.page, size: this.size, keyword: this.keyword}，仅在 this.certId !== -1 时附加 certId、仅在 this.expired !== -1 时附加 expired，并先置 this.tableLoading = true 再调用 noticeList。（覆盖 `callId`: cert__cert__c002__noticeList）；结果：首屏以「截止日期 = 今天 +7 天、证书 = 全部(-1)、过期状态 = 全部(-1)、关键词为空」的条件加载第 1 页（page=1 / size=10）提醒列表：res.data.list 逐行补 index = (this.page - 1) * this.size + index + 1 后写入 this.list，res.data.total 写入 this.total，tableLoading 置 false；res.errno !== 0 时仅 warning 提示并提前返回。 （证据：`src/views/cert/cert.vue#L111-L116`, `src/views/cert/cert.vue#L148-L170`）
2. **[created]** 条件：无条件（在 this.getList() 之后按源码顺序同步发起，无 await 阻塞） → 调用 certList({shId: this.$getShId(), type: 1}) 拉取当前协会下 type=1 的单位证书字典，用于右上角证书筛选下拉的选项渲染。（覆盖 `callId`: cert__cert__c001__certList）；结果：res.errno !== 0 时 this.$message.warning(res.errmsg) 并直接 return；成功时 this.certList = res.data || []，证书下拉渲染固定的「全部」(:value="-1") 项加若干 item.certName / item.id 选项。 （证据：`src/views/cert/cert.vue#L118-L124`, `src/views/cert/cert.vue#L23-L28`）

## 四、用户核心交互流

### 按截止日期筛选待提醒证书（`flow_filter_by_deadline`）
- **触发入口**：`截止日期（默认今天 +7 天）` / `@change="changeEndTime"`（`src/views/cert/cert.vue#L8-L13`）
- **前置条件**：选择器 :clearable="false"，且 disabledDate 禁选早于当日 00:00:00 的日期
  1. 条件：选定新的截止日期后触发 change → changeEndTime() 先把 this.page 重置为 1，再调用 this.getList() 以新的 endTime 重新请求 /admin/cert/noticeList（证书与过期状态仍为「全部」时请求中不含 certId / expired）。（`callId`: cert__cert__c002__noticeList） → 结果：列表以新截止日期从第 1 页刷新，tableLoading 由 true 起、请求完成后置 false。 （`src/views/cert/cert.vue#L189-L192`, `src/views/cert/cert.vue#L148-L170`）

### 按证书类型与是否过期筛选（`flow_filter_cert_and_expired`）
- **触发入口**：`证书下拉 / 过期状态下拉` / `@change="changeExpired"`（`src/views/cert/cert.vue#L23-L34`）
- **前置条件**：证书下拉首项为「全部」(:value="-1")，其后遍历 certList 渲染 item.certName / item.id；过期状态下拉为「全部」-1 /「已过期」1 /「未过期」0
  1. 条件：任一下拉变更后触发 change → changeExpired() 先把 this.page 置 1 再调用 getList()；getList 内仅在 this.certId !== -1 时把 certId 放进参数、仅在 this.expired !== -1 时把 expired 放进参数。（`callId`: cert__cert__c002__noticeList） → 结果：提醒名单按证书类型与过期状态联动刷新，两个「全部」项不携带对应参数、交由后端全量查询。 （`src/views/cert/cert.vue#L184-L187`, `src/views/cert/cert.vue#L157-L158`）

### 按姓名或单位名称搜索（`flow_keyword_search`）
- **触发入口**：`搜姓名或单位名称` / `@input="_search"`（`src/views/cert/cert.vue#L17-L20`）
- **前置条件**：输入框 maxlength="20" 且 clearable，无防抖包装，每次输入事件都会触发
  1. 条件：输入或清空关键词时逐次触发 input 事件 → _search() 先把 this.page 置 1，再调用 this.getList()，把 this.keyword 作为 keyword 参数随 GET /admin/cert/noticeList 发出。（`callId`: cert__cert__c002__noticeList） → 结果：列表从第 1 页开始按关键词刷新。 （`src/views/cert/cert.vue#L173-L176`）

### 分页切换提醒名单（`flow_pagination`）
- **触发入口**：`分页器（页码 / 每页条数）` / `@current-change="getList" @size-change="getList"`（`src/views/cert/cert.vue#L68-L72`）
- **前置条件**：每页条数候选由全局混入 src/common/mixins/commonMixins.js 的 pageSizeArrayMixin（[10,20,50,100]）提供（src/main.js 第 63 行 Vue.mixin 注册），并非本页局部混入 src/common/mixin.js；分页 total 来自 noticeList 的 res.data.total
  1. 条件：切换页码或每页条数时 → 两个事件都直接绑定 getList()：current-change 由 :current-page.sync 更新 page 后按当前筛选条件刷新；size-change 由 :page-size.sync 更新 size 后刷新，但不会像 _search / changeExpired / changeEndTime 那样把 page 重置为 1。（`callId`: cert__cert__c002__noticeList） → 结果：列表按新的分页参数重新请求并重新计算行序号 index。 （`src/views/cert/cert.vue#L68-L72`, `src/views/cert/cert.vue#L164-L167`）

### 查看该会员的跟进记录（`flow_go_user_follow_list`）
- **触发入口**：`跟进记录` / `@click="goUserFollowList(scope.row)"`（`src/views/cert/cert.vue#L61-L63`）
- **前置条件**：行数据 scope.row.memberId 存在（v-if="scope.row.memberId" 成立才渲染该按钮）
  1. 条件：仅在 row.memberId 存在时（方法内第 133 行 if (!row.memberId) return 先行拦截） → goUserFollowList(row) 执行 this.$router.push({path: '/user/memberFollowUserList', query: {type: 2, subjectId: row.memberId}})。 → 结果：跳转到跟进记录列表页，并携带 type=2 与 subjectId=会员 ID 两个 query 参数。 （`src/views/cert/cert.vue#L132-L142`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/cert/cert.vue#L35`）
  1. 条件：无条件 → returnBack() 先执行 this.$closeTagView() 关闭当前标签页，再执行 this.$router.go(-1) 回退到浏览器历史中的上一页。 → 结果：退出本页返回上一页（无历史记录时不发生跳转）。 （`src/views/cert/cert.vue#L237-L241`）

### 标记资质提醒已处理（接口保留、模板入口已注释）（`flow_mark_cert_notified`）
- **触发入口**：`提醒（模板第 59–60 行已整段注释，当前无渲染入口）` / `@click="handled(scope.row)"（已注释）`（`src/views/cert/cert.vue#L59-L60`）
- **前置条件**：原按钮可见条件为 v-if="!scope.row.proceed"，且方法内要求 row.id 非空（if (!row.id) return）；该按钮与「已提醒」文案已被注释，页面无任何入口可触发本流程，属未绑定死代码
  1. 条件：仅在绕过界面直接调用 handled(row) 且 row.id 非空时（模板未绑定、正常操作不可达） → handled(row) 弹出 $confirm('确认已提醒了吗？', '提示', {type: 'warning'})，确认后调用 process({id: row.id}) 提交 POST /admin/cert/process。（`callId`: cert__cert__c003__process） → 结果：按 res.errno === 0 选择 $message.success 或 $message.warning 提示 res.errmsg，errno === 0 时再调用 getList() 刷新列表；取消确认走 catch 分支静默返回。 （`src/views/cert/cert.vue#L222-L235`, `src/views/cert/cert.vue#L59-L60`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `cert__cert__c001__certList` | 初始化 | `GET /admin/cert/certList` | `f8f4da8f6e2fde8c3b733f17e74c857015b5ead2af55d0b737dc456b5b2b4cb5` | - | `src/views/cert/cert.vue#L118-L121` |
| `cert__cert__c002__noticeList` | 初始化/加载 | `GET /admin/cert/noticeList` | `6f3a27ae1bdebf991d9446368cbd3fc61943a2b8ab8ccf174861512aedd9b5fe` | - | `src/views/cert/cert.vue#L160` |
| `cert__cert__c003__process` | handled | `POST /admin/cert/process` | `UNMATCHED_FRONTEND_ONLY` | if (!row.id) return | `src/views/cert/cert.vue#L227-L229` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `cert__cert__c002__noticeList` | `data.list` | `list` | 是 | - | `src/views/cert/cert.vue#L163` |
| `cert__cert__c002__noticeList` | `data.total` | `total` | 是 | - | `src/views/cert/cert.vue#L169` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `user__memberFollowUserList`（参数：type, subjectId，`src/views/cert/cert.vue#L135-L141`）
  - `go` → `-1`（参数：无，`src/views/cert/cert.vue#L240`）

## 七、副作用与异常边界

- **[route_navigation]** `user__memberFollowUserList`：行内「跟进记录」按钮经 goUserFollowList 执行 $router.push 跳转 /user/memberFollowUserList，携带 query {type: 2, subjectId: 会员 ID}。（`src/views/cert/cert.vue#L132-L142`）
- **[route_navigation]** `router.go(-1)`：顶部「返回」按钮先 $closeTagView() 关闭当前标签页，再 $router.go(-1) 回退/返回上一页。（`src/views/cert/cert.vue#L237-L241`）
- **[api_mutation]** `POST /admin/cert/process`：脚本残留方法 handled() 在 $confirm 二次确认通过后提交 process({id: row.id}) 写操作；当前模板入口已被注释，正常页面路径不会触发。（`src/views/cert/cert.vue#L222-L235`）

- **边界/异常**：脚本方法 handled(row) 与其调用的 POST /admin/cert/process：模板第 59–60 行「提醒」按钮与「已提醒」文案已整段注释，页面无入口，属未绑定死代码（不可达） → 正常页面操作无法触发该接口；只有绕过界面直接调用方法才会在二次确认后发包并刷新列表。即便被直接调用，内层 process({id: row.id}).then(...) 也没有 .catch，外层 .catch(() => {}) 只覆盖 $confirm 取消产生的 reject，process 在请求层失败时该 Promise 拒绝仍不会被捕获。（`src/views/cert/cert.vue#L57-L66`, `src/views/cert/cert.vue#L59-L60`, `src/views/cert/cert.vue#L222-L235`）
- **边界/异常**：GET /admin/cert/noticeList 返回 res.errno !== 0 → 执行 return this.$message.warning(res.errmsg) 提前返回：this.list / this.total 不更新，且 this.tableLoading 未复位（一直为 true），表格持续显示 loading。（`src/views/cert/cert.vue#L160-L170`）
- **边界/异常**：GET /admin/cert/certList 返回 res.errno !== 0 → this.$message.warning(res.errmsg) 后直接 return，this.certList 保持空数组，右上角证书下拉只剩「全部」一项。（`src/views/cert/cert.vue#L118-L124`, `src/views/cert/cert.vue#L23-L28`）
- **边界/异常**：GET /admin/cert/noticeList 或 GET /admin/cert/certList 在请求层失败（网络断开 / HTTP 非 2xx），而非返回业务 errno !== 0 → noticeList(...).then 与 certList(...).then 都只挂了成功回调、没有 .catch（getList 不是 async、也不返回请求 Promise），created 中两次调用均未 await/捕获：非 401/556 的 HTTP 异常先由全局 axios 响应拦截器弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（src/plugins/axios.js 第 177–196 行），401/556 则走 handleSessionExpiration；页面侧 this.list / this.total（noticeList）或 this.certList（certList）不更新；noticeList 失败时 this.tableLoading 停在 true（表格持续显示 loading），该 Promise 拒绝成为未捕获 rejection。（`src/views/cert/cert.vue#L160-L170`, `src/views/cert/cert.vue#L118-L124`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：GET /admin/cert/noticeList 或 GET /admin/cert/certList 返回 HTTP 200 但响应体 res.errno 为 401 / 556（会话失效） → 在已写的 errno !== 0 分支（仅弹 warning、tableLoading 停在 true）之外，全局 axios 响应拦截器还会按 needLogoutErrno=[401,556] 触发 handleSessionExpiration：清会话、提示「登录过期，请重新登录！」、1 秒后 router.push('/login')（src/plugins/axios.js 第 78 行、第 172–174 行、第 104–127 行）；因此这两类 errno 不会稳定停留在当前页与 loading 表格；只有其余业务 errno 才仅弹 warning（noticeList 失败时 tableLoading 一直不复位）。（`src/views/cert/cert.vue#L160-L162`, `src/views/cert/cert.vue#L118-L124`, `src/plugins/axios.js#L78-L127`, `src/plugins/axios.js#L172-L174`）
- **边界/异常**：行数据 expiredTime 为空 → isExpiration(undefined) 中 time < formatDateTime(new Date()) 不成立，状态列落到 v-else 显示「正常」；到期时间列 showTime 遇空值返回空字符串。（`src/views/cert/cert.vue#L144-L146`, `src/views/cert/cert.vue#L178-L182`, `src/views/cert/cert.vue#L50-L51`）
- **边界/异常**：证书下拉选「全部」(certId === -1) 或过期状态下拉选「全部」(expired === -1) → getList 不把对应参数放入请求，交由后端默认全量查询。（`src/views/cert/cert.vue#L157-L158`）
- **边界/异常**：切换每页条数（size-change） → 直接调用 getList()，不会把 page 重置为 1，仍以当前页码重新请求。（`src/views/cert/cert.vue#L68-L72`）

## 八、待核实项与不确定性

- **[other]**（`refId=cert__cert__c003__process`）：POST /admin/cert/process 在后端契约中未匹配到路由（UNMATCHED_FRONTEND_ONLY），前端仅按 res.errno / res.errmsg 做通用提示与列表刷新，无法从本页确认该接口的服务端提醒状态流转语义。（`src/views/cert/cert.vue#L227-L232`）
- **[runtime_dependent]**（`refId=None`）：状态列「已过期 / 正常」由 isExpiration 以字符串比较 time < formatDateTime(new Date()) 判定，依赖后端 expiredTime 返回 yyyy-MM-dd HH:mm:ss 的格式约定，格式不一致时过期判定会失真。（`src/views/cert/cert.vue#L144-L146`）
