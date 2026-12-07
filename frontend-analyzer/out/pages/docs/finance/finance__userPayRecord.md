# `/finance/userPayRecord` — 财务管理 > 缴费记录

- **`pageId`**：`finance__userPayRecord` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`SIMPLE_CRUD`
- **入口组件**：`src/views/finance/payRecord/userPayRecord.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2594-L2602`

## 一、页面概览

「缴费记录」页（/finance/userPayRecord）位于「财务管理 -> 缴费记录」，按 URL 上的 memberId 展示单个会员的历史缴费明细（缴费时间、会员等级、缴费事项、缴费起止、金额）。该菜单项的静态路由声明了 meta.hidden，但 permission.js 会用后端 res.path 的匹配结果重写该字段，因此显隐仍由后端菜单数据决定；路由本身需登录、不按后端菜单路径限制地址栏直达。页面只有一个初始化查询 /admin/memberShip/getRecordByMemberId（分页与每页条数复用它），交互面只有「返 回」与分页器，另用 arraySpanMethod 把「缴费起始 / 缴费至」两列在终身与年度套餐场景合并成跨列展示。

## 二、四层权限与入口约束

- **访问入口**：由上游页面跳转进入（memberPayRecord 组件内嵌于会员视图页 views/member/memberList/memberView.vue 第 176 行，也出现在会员信息抽屉 components/xhyDrawer/departDrawer.vue 第 143 行），也可由已登录管理员直接访问 /finance/userPayRecord。源码中实际可触发的入口方法只有一个：memberPayRecord 卡片右上角的「共{{ count }}条」文本按钮（components/aboutMember/memberView/memberPayRecord.vue 第 14 行，@click 绑定 goAllList），goAllList（第 176–183 行）跳转 /finance/userPayRecord?memberId=<会员ID>。另有 views/settled/settledMember/settledMemberList.vue 的 getPayRecord（第 403–412 行）会跳转 /finance/userPayRecord?userId=..&username=..&jobName=..，但该方法在模板中没有任何绑定（其操作列第 125–142 行只有编辑 / 删除 / 设为管理员 / 取消管理员），属不可达死代码，不构成真实入口。
- **URL 参数**：memberId=会员 ID（created 中 this.$route.query.memberId，直接作为 getRecordList 的 memberId 参数发起查询）；userId / username / jobName=settledMemberList.getPayRecord（模板无绑定、不可达）若被调用会携带的会员信息，实际不会出现在本页 URL 上；本页 created 只读取 memberId，不消费这三个参数

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/userPayRecord`） · 静态隐藏：`True`
- 静态路由表声明了 meta.hidden: true（staticHidden），但未声明 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（hardcodedHiddenOverrides 为空）
- permission.js 的 getAddRoute 第 42–44 行会用 else 分支（!checkPathExistence(role, '/finance', '/finance/userPayRecord')）覆盖 child.meta.hidden：后端下发了 /finance/userPayRecord 时左侧菜单显示，未下发时隐藏
- 因此该条目的可见性最终由后端 res.path 决定，静态声明只是初始值，是运行时被重写的中间状态

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList 数组内：第 158 行 whiteList.includes(to.path) 对该路径不成立，会继续执行后续校验
- 进入前须通过登录态校验：第 160–168 行要求 getShId() / getAdminId() / getAuthorization() 均有值，任一缺失时重定向到 /login
- 登录后动态路由由 addRouter 全量注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达（第 170–178 行）；本路由没有 meta.adminPerm，因此不按后端菜单路径限制地址栏直达

### 2.3 页内控件门控（`uiElementGuards`）
- 「返 回」按钮没有任何 v-if / v-show / v-perm / :disabled 守卫，能进入本页的管理员都可点击
- 顶部「缴费次数：{{ count }}」直接展示接口返回的总数 res.total
- 分页器 :page-size="limit"（初值 10）、:total="count"，layout 为 total, sizes, prev, pager, next；每页条数变化走 handleSizeChange，页码变化走 handleCurrentChange
- 「缴费起始」列在 endTime && endTime.startsWith('9999') 时显示「终身」，在 memberModel === 3 && feeType === 1 && (startYear === endYear) && (endTime.startsWith(endYear+'-12-31')) 时显示「{endYear}年度」，否则显示 startTime 的日期部分
- 「缴费至」列在 endTime && endTime.startsWith('9999') 时显示「终身」，否则显示 endTime 的日期部分
- 表格通过 :span-method="arraySpanMethod" 在上述两种终身/年度场景下把「缴费起始」与「缴费至」两列合并为一行跨两列（[1, 2] / [0, 0]）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页仅 1 条 xhy-api 接口 GET /admin/memberShip/getRecordByMemberId（src/api/member.js#userPayRecord），匹配到受保护的后端路由，需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId，并对 get 请求附加 MD5 sign 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 取 memberId 赋给 this.memberId（data 中的初值 1 会被覆盖），未做空值兜底，也没有任何提示或重定向分支。；结果：确定后续查询使用的会员 ID；URL 未带 memberId 时该字段为 undefined。 （证据：`src/views/finance/payRecord/userPayRecord.vue#L65`, `src/views/finance/payRecord/userPayRecord.vue#L69-L70`）
2. **[created]** 条件：无条件（与上一步串行、无 await，赋值完成后立即调用） → 调用 getRecordList()：组装 {shId: getShId(), memberId, page: 1, size: 10} 后请求 userPayRecord；只有 res.errno === 0 时才处理响应，把 count 置为 res.total，并把 list 逐行补 index = (page-1)*limit+index+1、对 username 做 unescape 解码、从 startTime/endTime 拆出 startYear/endYear。（覆盖 `callId`: finance__userPayRecord__c001__userPayRecord）；结果：页面展示该会员的缴费记录列表与「缴费次数」总数；补出的 startYear/endYear 供「缴费起始」列与 arraySpanMethod 判断年度套餐（终身分支只看 endTime 是否以 9999 开头，不依赖 startYear/endYear）。 （证据：`src/views/finance/payRecord/userPayRecord.vue#L72`, `src/views/finance/payRecord/userPayRecord.vue#L87-L111`）

## 四、用户核心交互流

### 返回上一页并清空会话存储（`flow_return_parent`）
- **触发入口**：`返 回` / `@click="returnParentPage()"`（`src/views/finance/payRecord/userPayRecord.vue#L8`）
  1. 条件：无条件 → returnParentPage()：先 this.$closeTagView() 关闭当前标签页（$closeTagView 由 main.js 挂到 Vue.prototype，内部 commit('SET_NEED_REFRESH') 并 dispatch('delVisitedViews')），再 this.$router.back(-1) 回退到上一页，最后 sessionStorage.clear() 清空整个标签页会话存储。 → 结果：当前标签页被关闭并返回上一页（通常是来源页面，如会员视图页或打开会员信息抽屉的页面），同时该标签页的 sessionStorage 被整体清空。 （`src/views/finance/payRecord/userPayRecord.vue#L122-L126`, `src/main.js#L55`, `src/common/index.js#L249-L260`）

### 切换页码或每页条数重新查询缴费记录（`flow_pagination`）
- **触发入口**：`底部分页器（total, sizes, prev, pager, next）` / `@current-change="handleCurrentChange" @size-change="handleSizeChange"`（`src/views/finance/payRecord/userPayRecord.vue#L45-L46`）
- **前置条件**：分页器 :page-size 绑定 limit（初值 10）、:total 绑定 count（接口返回总数）
  1. 条件：无条件 → handleCurrentChange(page) 把 this.page 置为新页码后调用 getRecordList()；handleSizeChange(val) 把 this.limit 置为新条数后调用 getRecordList()。（`callId`: finance__userPayRecord__c001__userPayRecord） → 结果：按新的 page / size 重新拉取该会员的缴费记录，行序号按 index = (page-1)*limit+index+1 重算。 （`src/views/finance/payRecord/userPayRecord.vue#L113-L121`, `src/views/finance/payRecord/userPayRecord.vue#L87-L93`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__userPayRecord__c001__userPayRecord` | getRecordList | `GET /admin/memberShip/getRecordByMemberId` | `76d854a749aec2efcaaa8594be3cb24588b1ef1ab3c730945d6f6e0bfa4011f9` | - | `src/views/finance/payRecord/userPayRecord.vue#L95` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__userPayRecord__c001__userPayRecord` | `data.total` | `total` | 是 | - | `src/views/finance/payRecord/userPayRecord.vue#L98` |
| `finance__userPayRecord__c001__userPayRecord` | `data.list` | `list` | 是 | - | `src/views/finance/payRecord/userPayRecord.vue#L100` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[route_navigation]** `this.$router.back(-1) → 上一页`：「返 回」先关闭当前标签页再回退到上一页，页面本身不提供指定目标路由的跳转。（`src/views/finance/payRecord/userPayRecord.vue#L122-L126`）
- **[storage_write]** `sessionStorage`：returnParentPage 末尾执行 sessionStorage.clear()，清空整个标签页的会话级存储（不只是本页写入的键）。（`src/views/finance/payRecord/userPayRecord.vue#L125`）

- **边界/异常**：URL 未携带 memberId（直接访问 /finance/userPayRecord，或调用到未被模板绑定的 settledMemberList.getPayRecord 死方法） → created 中 this.memberId 被赋为 undefined，getRecordList 仍会发起 /admin/memberShip/getRecordByMemberId 请求，但参数对象里的 memberId 为 undefined，axios 序列化时会直接省略该参数（请求不携带 memberId）；页面没有成员缺失的提示或拦截分支，列表与「缴费次数」取决于该次请求结果。（`src/views/settled/settledMember/settledMemberList.vue#L403-L412`, `src/views/settled/settledMember/settledMemberList.vue#L125-L142`, `src/views/finance/payRecord/userPayRecord.vue#L69-L72`, `src/views/finance/payRecord/userPayRecord.vue#L87-L95`）
- **边界/异常**：/admin/memberShip/getRecordByMemberId 返回 res.errno !== 0 → getRecordList 只在 res.errno === 0 分支内处理数据，非 0 时页面自身不弹提示、也不改动 recordList 与 count，页面保留上一次的展示结果（首次进入则为空表与 0 次）；例外在全局 axios 响应拦截器：errno 401 / 556 会触发登录过期处理（提示「登录过期，请重新登录！」并清会话），errno 496 会弹网站升级刷新提示。（`src/views/finance/payRecord/userPayRecord.vue#L95-L110`）
- **边界/异常**：请求层失败（网络异常 / HTTP 非 2xx，Promise 被 reject）而非业务 errno 非 0 → getRecordList 的 userPayRecord(params).then(...) 没有 catch：全局 axios 响应拦截器先对非登录过期类错误弹「后台不能连接，请检查网络或联系协会易系统管理员」（HTTP 401 / 556 走登录过期处理），随后 reject 的 Promise 没有处理方，产生一次未捕获的 Promise rejection（控制台可见），recordList / count 保持原值。（`src/views/finance/payRecord/userPayRecord.vue#L95-L110`, `src/plugins/axios.js#L177-L196`）
- **边界/异常**：某行 endTime 为空，但 memberModel === 3 且 feeType === 1 且 startYear === endYear → arraySpanMethod 的 else-if 分支直接执行 endTime.startsWith(endYear+'-12-31')，缺少空值保护，会抛 TypeError；该分支只在第一条件 endTime 为真时才被跳过。（`src/views/finance/payRecord/userPayRecord.vue#L128-L145`）
- **边界/异常**：缴费事项列的标签推导 → getPaymentItemLabel 按优先级返回：memberFeeTermType === 'LIFETIME' → 「终身套餐」；'YEAR' → 「{memberFeePayYear}年套餐」；endTime.startsWith('9999') → 「终身会费」；Number(payYears) > 1 且起止年份都有 → 「{startYear}年-{endYear}年会费」；否则「{startYear}年会费」或空串。（`src/views/finance/payRecord/userPayRecord.vue#L76-L86`）
- **边界/异常**：终身会费或同年度套餐行 → 「缴费起始」与「缴费至」两列被 arraySpanMethod 合并：columnIndex === 4 返回 [1, 2]（跨两列），columnIndex === 5 返回 [0, 0]（隐藏），单元格只显示「终身」或「{endYear}年度」。（`src/views/finance/payRecord/userPayRecord.vue#L22-L37`, `src/views/finance/payRecord/userPayRecord.vue#L128-L145`）
- **边界/异常**：接口返回的 username 为历史编码值 → 列表渲染前对 username 做 unescape 解码（item.username ? unescape(item.username) : ''），该列不参与筛选也不展示在表格里，仅用于数据补全。（`src/views/finance/payRecord/userPayRecord.vue#L103`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：页面未引用任何共享组件、全局抽屉或 Vuex，列表与分页均为 Element UI 原生组件；除 /admin/memberShip/getRecordByMemberId 外没有其它接口，各列表字段均来自该接口返回体，静态源码无法确定其完整结构。（`src/views/finance/payRecord/userPayRecord.vue#L12-L46`）
- **[runtime_dependent]**（`refId=None`）：getRecordList 依赖后端返回的 memberModel / feeType / memberFeeTermType / payYears / startTime / endTime 组合决定「终身 / 年度 / 普通」三种展示形态，这些字段取值语义来自后端而非本页，源码只能确定判定顺序。（`src/views/finance/payRecord/userPayRecord.vue#L22-L37`, `src/views/finance/payRecord/userPayRecord.vue#L76-L86`, `src/views/finance/payRecord/userPayRecord.vue#L128-L145`）
