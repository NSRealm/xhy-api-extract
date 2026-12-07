# `/org/offerPayStat` — 机构管理 > 任职缴费统计

- **`pageId`**：`org__offerPayStat` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/member/organization/offerPayStat.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L989-L998`

## 一、页面概览

「任职缴费统计」页（/org/offerPayStat）位于「机构管理 -> 任职缴费统计」，从正式任职列表的「更多功能」进入，按「机构 + 当前届」统计每位任职人员在当前届各年度的缴费金额与本届合计。左侧菜单显隐由后端 res.path 动态计算，但不影响已登录用户通过 URL 直达，本路由也无 meta.adminPerm 级别限制。首屏 created 先解析 query 的 branchId / branchName，随后立即调用 requestList 拉取 /admin/memberOffer/payStat/page；页面提供分会切换（分会管理员被禁用）、关键词搜索、分页、导出（创建后端异步导出任务后跳转 /dashboard/exportTaskList）以及「详情」查看单个任职的缴费明细（/admin/memberOffer/payStat/paymentList）。页头「返回」跳回 /org/branchList。

## 二、四层权限与入口约束

- **访问入口**：从「机构管理 -> 任职管理」（/org/offerManage）的正式任职列表「更多功能」进入本页，并携带 query 的 branchId / branchName（created 读取 this.$route.query）；已登录用户也可直接通过地址栏访问 /org/offerPayStat。页头「返回」按钮调用 returnBack 回到 /org/branchList。
- **URL 参数**：branchId=分支机构 ID（created 读取 $route.query.branchId：undefined 或空串时置 0，即总会；否则 Number 转换；分会管理员会被强制改写为 Number(branchIdMixin)）；branchName=分支机构名称（$route.query.branchName || ''；requestList 返回 res.branchName 时以其覆盖，并由 computed branchOptions 在总会首项展示 chamberDisplayName）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/offerPayStat`） · 静态隐藏：`True`
- 静态路由条目声明了 meta.hidden: true（src/router/index.js 第 994-997 行）且未配置 meta.adminPerm、不在硬编码隐藏名单内；本路由属于 asyncRouterMap 且受后端菜单路径控制，左侧菜单显隐在 permission.js 第 42-44 行按 `child.meta.adminPerm ? ... : !checkPathExistence(role, route[i].path, path)` 重算——后端返回的 res.path 含 /org/offerPayStat 时左侧菜单显示该入口，未返回时隐藏
- 上述 meta.hidden 重算只决定左侧导航是否出现该项，不影响本路由的动态注册与地址栏访问

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在白名单内（isWhiteList 为 false），requiresLogin 为 true：permission.js 第 158-168 行在缺少 shId / adminId / Authorization 时统一 next({ path: '/login' })，未登录访客无法进入
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched 中的 meta.adminPerm 拦截（第 170-178 行）；本路由 meta 未声明 adminPerm，故不做管理员级别拦截，也不依据后端菜单路径拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 分会选择器在 isBranchAdmin 为真（Number(this.branchIdMixin) > 0，branchIdMixin 取 localStorage.branchId）时禁用：:disabled="isBranchAdmin"，分会管理员只能看本机构，且 created 强制 branchId = Number(branchIdMixin)
- 页头届次标签 el-tag 仅在 sessionTag 非空时展示（v-if="sessionTag"）；sessionTag 需 sessionNum 为真，格式 `${branchName} · 第${sessionNum}届 · ${startYear}－${endYear}`
- 顶部警告 el-alert 仅在 loaded && !sessionNum 时展示，文案「该机构未设置当前届，请先在「历届」中设置当前届，再查看任职缴费统计」
- 年份列由 computed years 生成（v-for="year in years"）：!sessionNum || startYear == null || endYear == null 时 years 返回 []，不渲染年份列
- 分页器仅在 total > 0 时渲染（v-if="total > 0"），:page-sizes="[20, 50, 100]"，@size-change="onSearch"、@current-change="requestList"
- 「导出」按钮 :loading="exporting"，请求进行中显示 loading 以阻断重复点击
- 分会下拉选项：分会管理员仅本机构一项；非分会管理员首项为 { branchId: 0, branchName: chamberDisplayName }，其余为 branchListMixin 中 branchType !== 3 的分支

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 3 条接口调用均命中 xhy-api 后端契约路由（MATCHED_EXACT），受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 保护；全局 Axios 封装在发包前自动注入 shId / branchId 公共参数并附加 MD5 签名（sign / signTimeStamp 请求头）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（created 末尾直接调用 this.requestList()，无前置判断） → created 先取 this.$route.query：branchId 在 undefined 或空串时置 0、否则 Number 转换，branchName 取 query.branchName || ''；若 isBranchAdmin（Number(branchIdMixin) > 0）则强制 branchId = Number(branchIdMixin)；随后调用 requestList() 置 loading = true 并发送 GET /admin/memberOffer/payStat/page（shId = this.$getShId()、branchId、keyword、page、size）。（覆盖 `callId`: org__offerPayStat__c001__offerPayStatPage）；结果：返回后写入 sessionNum（res.sessionNum || null）、startYear / endYear（res.startYear == null ? null : Number(...)）、branchName（res.branchName 存在时覆盖）、list（res.list || []）、total（res.total || 0）；finally 置 loading = false、loaded = true，从而驱动届次标签、未设当前届警告条、年份列与分页的渲染。 （证据：`src/views/member/organization/offerPayStat.vue#L155-L162`, `src/views/member/organization/offerPayStat.vue#L181-L203`, `src/views/member/organization/offerPayStat.vue#L139-L152`）

## 四、用户核心交互流

### 关键词搜索与翻页刷新统计列表（`flow_search_and_page`）
- **触发入口**：`「搜索」按钮 / 「姓名、手机号、单位名称」输入框（回车、清空）/ 分页器` / `搜索按钮 @click="onSearch"；输入框 @keyup.enter.native="onSearch"、@clear="onSearch"；分页 @size-change="onSearch"、@current-change="requestList"`（`src/views/member/organization/offerPayStat.vue#L21-L24`, `src/views/member/organization/offerPayStat.vue#L54-L56`）
  1. 条件：仅在点击「搜索」、输入框回车/清空或切换每页条数（size-change）时 → onSearch() 先把 page 置 1，再调用 requestList()，以新的 keyword（v-model.trim）+ size 重新请求 GET /admin/memberOffer/payStat/page（shId、branchId、keyword、page、size）。（`callId`: org__offerPayStat__c001__offerPayStatPage） → 结果：统计列表回到第一页并按关键词刷新 total / sessionNum / startYear / endYear，届次标签、年份列与分页随之重算。 （`src/views/member/organization/offerPayStat.vue#L21-L24`, `src/views/member/organization/offerPayStat.vue#L176-L179`, `src/views/member/organization/offerPayStat.vue#L181-L203`）
  2. 条件：仅在点击分页页码（current-change）时 → requestList() 以已同步的 page（:current-page.sync="page"）再次请求 GET /admin/memberOffer/payStat/page，keyword 与 branchId 保持不变。（`callId`: org__offerPayStat__c001__offerPayStatPage） → 结果：渲染对应页的任职缴费统计行（序号列按 scope.$index + 1 + (page - 1) * size 连续编号）。 （`src/views/member/organization/offerPayStat.vue#L34-L36`, `src/views/member/organization/offerPayStat.vue#L54-L56`, `src/views/member/organization/offerPayStat.vue#L181-L203`）

### 切换统计机构（`flow_branch_change`）
- **触发入口**：`分会选择器（el-select，选项由 branchOptions 渲染；模板未设 placeholder，选中项按 option 的 branchName 展示）` / `@change="onBranchChange"`（`src/views/member/organization/offerPayStat.vue#L15-L19`）
- **前置条件**：仅在 isBranchAdmin 为 false（Number(branchIdMixin) <= 0）时可操作；isBranchAdmin 为真时选择器 :disabled="isBranchAdmin"
  1. 条件：无条件（在选择器可用的前提下切换选项） → onBranchChange() 用 branchOptions.find(item => Number(item.branchId) === Number(this.branchId)) 匹配当前选项并写入 branchName（匹配不到时置 ''），随后调用 onSearch()（page = 1 + requestList）。（`callId`: org__offerPayStat__c001__offerPayStatPage） → 结果：按新 branchId 重新统计，届次标签中的机构名与年份列同步更新。 （`src/views/member/organization/offerPayStat.vue#L170-L179`, `src/views/member/organization/offerPayStat.vue#L127-L137`）

### 导出任职缴费统计（`flow_export`）
- **触发入口**：`工具栏「导出」` / `@click="exportStat"`（`src/views/member/organization/offerPayStat.vue#L26`）
- **前置条件**：导出前必须有当前届：if (!this.sessionNum) 时只提示「该机构未设置当前届，无法导出」并不发请求；请求进行中按钮 :loading="exporting"，重复点击不会重复提交
  1. 条件：仅在 sessionNum 为真时继续；否则直接 $message.warning('该机构未设置当前届，无法导出') 并 return → exportStat 置 exporting = true，然后 POST /admin/memberOffer/payStat/export（shId、branchId、keyword，不含分页参数）。（`callId`: org__offerPayStat__c002__exportOfferPayStat） → 结果：导出任务在后端异步生成，前端不直接下载文件。 （`src/views/member/organization/offerPayStat.vue#L205-L214`, `src/views/member/organization/offerPayStat.vue#L26`）
  2. 条件：仅在导出请求成功（then 分支）时 → $message.success('导出任务已创建，请到导出列表查看') 并 $router.push({ path: '/dashboard/exportTaskList' }) 跳到导出任务列表。 → 结果：跳转导出任务列表页查看任务进度；finally 中置 exporting = false 复原按钮状态。 （`src/views/member/organization/offerPayStat.vue#L214-L221`）

### 查看单个任职的缴费明细（`flow_detail`）
- **触发入口**：`表格操作列「详情」` / `@click="openDetail(scope.row)"`（`src/views/member/organization/offerPayStat.vue#L47-L51`）
- **前置条件**：非会员任职（XhyUtils.isIdEmpty(row.memberId) 为真）时只提示「非会员任职，无会籍缴费记录」，不打开弹窗、不请求明细；明细弹窗为 xhy-el-dialog（width 820px），标题由 detailTitle 与 detailSubTitle 组合，明细表 max-height="460"
  1. 条件：仅在 memberId 非空时继续 → openDetail(row) 组装 detailTitle（`${row.username || ''} · 缴费记录`）与 detailSubTitle（[row.jobName, row.companyName].filter(Boolean).join(' · ')），清空 paymentList，置 detailVisible = true、detailLoading = true，然后 GET /admin/memberOffer/payStat/paymentList（shId、offerId = row.offerId）。（`callId`: org__offerPayStat__c003__offerPayStatPaymentList） → 结果：弹窗打开并展示「缴费日期 / 实缴会费(元) / 缴费起始 / 缴费至」四列明细（res?.list || []），finally 置 detailLoading = false。 （`src/views/member/organization/offerPayStat.vue#L224-L242`, `src/views/member/organization/offerPayStat.vue#L59-L81`）
  2. 条件：仅在点击弹窗底部「关 闭」时 → detailVisible = false 关闭缴费明细弹窗，不发起任何请求。 → 结果：弹窗关闭，paymentList 保留上次数据直到下次 openDetail 被清空。 （`src/views/member/organization/offerPayStat.vue#L82-L84`）

### 返回分支机构列表（`flow_return_back`）
- **触发入口**：`页头「返回」` / `@click="returnBack"`（`src/views/member/organization/offerPayStat.vue#L9`）
  1. 条件：无条件 → returnBack() 先调用 this.$closeTagView() 关闭当前页签，再 this.$router.push('/org/branchList') 回到分支机构列表。 → 结果：当前标签页关闭并跳转回 /org/branchList。 （`src/views/member/organization/offerPayStat.vue#L9`, `src/views/member/organization/offerPayStat.vue#L165-L168`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__offerPayStat__c001__offerPayStatPage` | requestList | `GET /admin/memberOffer/payStat/page` | `f1867eb4c349d5137cc73927a655e9a0979a3aea6ee1513c09f97b163f45bdd4` | - | `src/views/member/organization/offerPayStat.vue#L184-L190` |
| `org__offerPayStat__c002__exportOfferPayStat` | 导出 | `POST /admin/memberOffer/payStat/export` | `467dcab2b42db8b94f3a64526ab31e8b549e53b8bfa5f32f15e763dea62b3693` | if (!this.sessionNum) { return this.$message.warning('该机构未设置当前届，无法导出') } | `src/views/member/organization/offerPayStat.vue#L210-L214` |
| `org__offerPayStat__c003__offerPayStatPaymentList` | 详情 | `GET /admin/memberOffer/payStat/paymentList` | `31ee93026fcdd65cda7ef16f246ca726b679a32be3c1580e930bb5769f6232ea` | - | `src/views/member/organization/offerPayStat.vue#L235` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `org__branchList`（参数：无，`src/views/member/organization/offerPayStat.vue#L167`）
  - `push` → `constant__dashboard__exportTaskList`（参数：无，`src/views/member/organization/offerPayStat.vue#L216`）

## 七、副作用与异常边界

- **[route_navigation]** `/org/branchList`：页头「返回」触发 returnBack：先 $closeTagView() 关闭当前标签页，再 $router.push('/org/branchList') 返回分支机构列表（页面标识 org__branchList）。（`src/views/member/organization/offerPayStat.vue#L165-L168`）
- **[route_navigation]** `/dashboard/exportTaskList`：导出请求成功后提示「导出任务已创建，请到导出列表查看」并 $router.push({ path: '/dashboard/exportTaskList' }) 跳到导出任务列表页（页面标识 constant__dashboard__exportTaskList）。（`src/views/member/organization/offerPayStat.vue#L214-L216`）
- **[file_export]** `/admin/memberOffer/payStat/export`：导出为后端异步任务：前端只提交 shId / branchId / keyword 创建导出任务，成功后跳转导出任务列表查看与下载，本页不产生本地文件下载。（`src/views/member/organization/offerPayStat.vue#L205-L221`）
- **[api_mutation]** `/admin/memberOffer/payStat/page（关键统计口径字段回写）`：requestList 把接口返回的 sessionNum / startYear / endYear / branchName / list / total 写回组件状态，直接决定届次标签、警告条、年份列与分页是否渲染，属于读接口驱动的视图口径变更。（`src/views/member/organization/offerPayStat.vue#L191-L196`）

- **边界/异常**：机构未设置当前届（requestList 返回的 sessionNum 为空且 loaded 已为 true） → 顶部展示警告条「该机构未设置当前届，请先在「历届」中设置当前届，再查看任职缴费统计」；computed years 返回 [] 因而不渲染年份列；此时点击「导出」直接被拦截提示「该机构未设置当前届，无法导出」，不发请求。（`src/views/member/organization/offerPayStat.vue#L30-L31`, `src/views/member/organization/offerPayStat.vue#L139-L147`, `src/views/member/organization/offerPayStat.vue#L206-L208`）
- **边界/异常**：当前管理员是分会管理员（Number(branchIdMixin) > 0） → created 强制 branchId = Number(branchIdMixin)，分会选择器 :disabled="isBranchAdmin" 不可切换；branchOptions 只返回本机构一项（own 取 branchListMixin 中 branchId 匹配项，取不到时回退 this.branchName）。（`src/views/member/organization/offerPayStat.vue#L100`, `src/views/member/organization/offerPayStat.vue#L123-L137`, `src/views/member/organization/offerPayStat.vue#L160`）
- **边界/异常**：点击「详情」的行是非会员任职（row.memberId 为空，由 XhyUtils.isIdEmpty 判定，"0"/空串都算空） → 提前 return 并提示「非会员任职，无会籍缴费记录」，不打开弹窗、不请求 /admin/memberOffer/payStat/paymentList。（`src/views/member/organization/offerPayStat.vue#L225-L228`）
- **边界/异常**：requestList 请求抛异常 → catch 中仅 console.error('offerPayStatPage failed:', e)，finally 仍置 loading = false、loaded = true；列表与届次信息保留上一次数据。并非静默失败：offerPayStatPage 由 http.resFn 包装，业务失败（errno !== 0）时 resFn 先 ELEMENT.Message 弹后端 errmsg（type: warning）再 reject；网络/HTTP 异常由 axios 响应拦截器弹「后台不能连接，请检查网络或联系协会易系统管理员」，页面自身不再追加提示。（`src/views/member/organization/offerPayStat.vue#L197-L202`, `src/plugins/axios.js#L264-L285`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：exportStat 请求失败 → catch 中 console.error('exportOfferPayStat failed:', e)，finally 置 exporting = false；不跳转 /dashboard/exportTaskList、不提示导出任务已创建。（`src/views/member/organization/offerPayStat.vue#L217-L221`）
- **边界/异常**：openDetail 的明细接口失败 → catch 中 console.error('offerPayStatPaymentList failed:', e)，finally 置 detailLoading = false；弹窗保持打开但明细为空（paymentList 已在打开前被清空）。（`src/views/member/organization/offerPayStat.vue#L231-L241`）
- **边界/异常**：金额为 null / undefined / '' 或 Number(amount) 为 0（含 0.00） → formatAmount 一律返回空串，交由表格 class="xhy-show-empty" 补占位，使「没缴」与「没会籍」表现一致；非零金额按 zh-CN 且 minimumFractionDigits: 2 格式化。（`src/views/member/organization/offerPayStat.vue#L244-L250`）
- **边界/异常**：startYear > endYear 或任一为 null → computed years 的 for (let year = this.startYear; year <= this.endYear; year++) 不产生任何年份列，表格只保留姓名/手机号码/任职职务/就职单位名称/本届合计/操作列。（`src/views/member/organization/offerPayStat.vue#L139-L147`, `src/views/member/organization/offerPayStat.vue#L37-L51`）
- **边界/异常**：本页在同一路由下 query（branchId / branchName）发生变化 → 页面没有 watch('$route.query')，created 只在首次进入时读取一次 query：路由 query 变化不会触发重新请求，需返回后重新进入或手动切换机构/搜索。（`src/views/member/organization/offerPayStat.vue#L155-L162`）
- **边界/异常**：分页 total 为 0 → el-pagination 的 v-if="total > 0" 不成立，分页器不渲染；列表以 xhy-show-empty 展示空态占位。（`src/views/member/organization/offerPayStat.vue#L33`, `src/views/member/organization/offerPayStat.vue#L54-L56`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：届次标签、年份列跨度与「未设当前届」警告完全依赖 GET /admin/memberOffer/payStat/page 返回的 sessionNum / startYear / endYear / branchName；后端未配置当前届时页面退化为无年份列的普通列表，且导出被前端前置拦截（异常兜底以 `await ... || {}` 处理为 {}）。（`src/views/member/organization/offerPayStat.vue#L184-L196`, `src/views/member/organization/offerPayStat.vue#L139-L152`）
- **[other]**（`refId=None`）：缴费明细弹窗使用全局通用封装 xhy-el-dialog（未登记在本页 componentClosure.sharedComponentsReferenced / globalDrawersInvoked 中），其内部标题插槽与关闭行为未展开；本页只控制可见性（detailVisible）、加载态（detailLoading）、标题/副标题文案（detailTitle / detailSubTitle）与明细数据（paymentList），并通过 #title 与 footer 具名插槽提供弹窗内容。（`src/views/member/organization/offerPayStat.vue#L59-L85`）
