# `/column/skillExamScoreLog` — 平台版块 > 职业技能认定考评记录

- **`pageId`**：`column__skillExamScoreLog` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/skillExam/skillExamScoreLog.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2919-L2927`

## 一、页面概览

「职业技能认定考评记录」页（/column/skillExamScoreLog）属于「平台版块」菜单域，按考试批次汇总展示考评打分的变更审计流水：时间、考生、准考证号、考卷、试题、提交人与来源（考评员提交 / 秘书处修改 / 弃考）。该路由在静态路由表声明 hidden: true，但未配置 meta.adminPerm 且不在硬编码隐藏名单内，左侧菜单显隐由 permission.js 依据后端 res.path 动态重算；本路由不在 whiteList，进入须已登录。首屏 created 直接请求唯一后端接口 /admin/skillExam/score/log/list，列表由共享组件 xhy-table 渲染，支持「准考证号/姓名」防抖搜索与分页，行内「详情」跳转 /column/skillExamScoreLogDetail，「返回」跳回 /column/skillExamList。

## 二、四层权限与入口约束

- **访问入口**：由「平台版块 -> 职业技能认定」批次列表 /column/skillExamList 行内操作「考评记录」（该按钮带 v-perm="'skillExam.scoreLog'" 指令）跳转进入，query 携带 id=批次ID、title=批次名称；也可由已登录管理员直接输入 URL 访问。
- **URL 参数**：id=职业技能认定批次（考试）ID，来自 this.$route.query.id，赋值给 examId 后作为 score/log/list 的 examId 并在跳转详情时透传（缺省为空字符串）；title=批次名称，来自 this.$route.query.title，缺省回退为「考评记录」，仅用于页头标题与向详情页透传

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/skillExamScoreLog`） · 静态隐藏：`True`
- 静态路由表 skillExamScoreLog 声明了 meta.hidden: true（staticHidden），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单（hardcodedHiddenOverrides 为空）内
- 左侧菜单显隐由 permission.js 第 42–44 行在 getAddRoute 中按后端返回的 role 菜单树经 checkPathExistence 重算 child.meta.hidden：后端菜单树包含 /column/skillExamScoreLog 时左侧菜单显示，未下发时隐藏（该计算只影响左侧导航展示）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 免登录白名单内（whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），本地缺 shId / adminId / Authorization 任一时 beforeEach 直接重定向到 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由未配置 meta.adminPerm，后端 res.path 仅决定左侧菜单显隐，不影响已登录用户的 URL 直达
- 无 proRouter 物理裁剪（physicalRoutePruningGates 为空），isIframeEntry 为 false，不存在 iframe 白名单入口

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「准考证号/姓名」搜索框 v-model.trim="keyword" clearable，@input="debouncedSearch" 经 300ms 防抖后查询
- 「来源」列按行数据分支：row.sourceType === 1 显示「考评员提交」，v-else-if row.sourceType === 2 显示橙色「秘书处修改」，v-else-if row.sourceType === 3 显示红色「弃考」，其余显示「-」
- 空数据时 xhy-table 展示 empty-text「暂无考评记录」，loading 期间以 v-loading 遮罩整表
- 「返回」按钮与每行「详情」按钮均无 v-if / :disabled 条件，始终可点

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页唯一后端接口 /admin/skillExam/score/log/list 匹配 xhy-api 契约，受 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份保护；全局 Axios 自动注入 shId 并附加 sign / signTimeStamp 请求头签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中读取 this.$route.query.id 赋给 examId、this.$route.query.title 赋给 title（缺省「考评记录」），随后立即调用 getList()；getList 置 loading = true，组装 { shId: this.$getShId(), examId, page, size }（仅当 this.keyword 为真才追加 keyword），请求 GET /admin/skillExam/score/log/list，成功后写入 data.list / data.total，finally 关闭 loading。（覆盖 `callId`: column__skillExamScoreLog__c001__skillExamScoreLogList）；结果：页面创建时即按批次 ID 拉取第 1 页、每页 10 条考评记录并渲染表格；created 阶段没有前置请求或 await 串联，不存在并发首发。 （证据：`src/views/column/skillExam/skillExamScoreLog.vue#L66-L70`, `src/views/column/skillExam/skillExamScoreLog.vue#L82-L100`）

## 四、用户核心交互流

### 按准考证号或姓名搜索考评记录（`flow_search_keyword`）
- **触发入口**：`准考证号/姓名搜索框（clearable）` / `@input="debouncedSearch"`（`src/views/column/skillExam/skillExamScoreLog.vue#L6-L7`）
- **前置条件**：页面已完成首屏加载
  1. 条件：无条件（debounce 300ms 后触发一次） → debouncedSearch 由 debounce(function () { this.search() }, 300) 包装；search() 先把 this.page 置 1，再调用 getList()，仅在 this.keyword 为真时追加 keyword 参数。（`callId`: column__skillExamScoreLog__c001__skillExamScoreLogList） → 结果：连续输入过程中只在停顿 300ms 后发一次请求，从第 1 页按关键词重查；清空输入框同样触发 @input，最终以不带 keyword 的请求恢复全量记录。 （`src/views/column/skillExam/skillExamScoreLog.vue#L73-L80`, `src/views/column/skillExam/skillExamScoreLog.vue#L91-L92`）

### 翻页与切换每页条数（`flow_paging`）
- **触发入口**：`分页器页码与每页条数选择（10 / 20 / 50）` / `@current-change="getList" / @size-change="search"`（`src/views/column/skillExam/skillExamScoreLog.vue#L37-L40`）
- **前置条件**：考评记录列表已返回，total 大于 0
  1. 条件：无条件 → 点击页码触发 getList()（沿用当前 size 与新 page 直接重查）；切换每页条数触发 search()（先把 page 重置为 1 再 getList），两种入口共用同一段参数拼装逻辑。（`callId`: column__skillExamScoreLog__c001__skillExamScoreLogList） → 结果：按新的页码或每页条数重新拉取考评记录并刷新表格与分页总数。 （`src/views/column/skillExam/skillExamScoreLog.vue#L37-L40`, `src/views/column/skillExam/skillExamScoreLog.vue#L77-L89`）

### 查看某条考评记录的变更详情（`flow_view_log_detail`）
- **触发入口**：`表格操作列「详情」` / `@click="goDetail(row)"`（`src/views/column/skillExam/skillExamScoreLog.vue#L29-L32`）
- **前置条件**：表格已有数据行（「详情」按钮对每一行无条件渲染）
  1. 条件：无条件 → goDetail(row) 以 $router.push 跳转 /column/skillExamScoreLogDetail，query 仅传 id: row.id、examId: this.examId、title: this.title 三个参数。 → 结果：进入该条考评记录的只读变更详情页，本页不发起额外后端请求。 （`src/views/column/skillExam/skillExamScoreLog.vue#L102-L111`）

### 返回职业技能认定批次列表（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/column/skillExam/skillExamScoreLog.vue#L8-L8`）
- **前置条件**：无前置条件，按钮始终可点
  1. 条件：无条件 → returnBack() 以 $router.push({ path: '/column/skillExamList' }) 硬编码跳转，不读 history 栈、不带 query。 → 结果：回到职业技能认定批次列表页。 （`src/views/column/skillExam/skillExamScoreLog.vue#L113-L115`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__skillExamScoreLog__c001__skillExamScoreLogList` | 初始化/加载 | `GET /admin/skillExam/score/log/list` | `e2ba8f8a8dc1a0672c761b1af009335db7d7d0764f1538540aba005b2b3d374e` | - | `src/views/column/skillExam/skillExamScoreLog.vue#L92` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__skillExamScoreLog__c001__skillExamScoreLogList` | `data.list` | `list` | 是 | - | `src/views/column/skillExam/skillExamScoreLog.vue#L95` |
| `column__skillExamScoreLog__c001__skillExamScoreLogList` | `data.total` | `total` | 是 | - | `src/views/column/skillExam/skillExamScoreLog.vue#L96` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `column__skillExamScoreLogDetail`（参数：id, examId, title，`src/views/column/skillExam/skillExamScoreLog.vue#L107-L110`）
  - `push` → `column__skillExamList`（参数：无，`src/views/column/skillExam/skillExamScoreLog.vue#L114`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面主体表格由共享组件 xhy-table 渲染，父组件下发 v-loading、:data="list"、stripe 与 empty-text="暂无考评记录"，列定义经 #column 插槽透传；该组件 apiCallCount 为 0，不额外发起请求，本页也未调用其 ref 方法。（`src/views/column/skillExam/skillExamScoreLog.vue#L12-L35`）
- **[route_navigation]** `column__skillExamScoreLogDetail`：行内「详情」通过 $router.push 跳转变更详情页，并透传 id / examId / title 三个 query 参数。（`src/views/column/skillExam/skillExamScoreLog.vue#L106-L111`）

- **边界/异常**：考评记录接口 /admin/skillExam/score/log/list 返回 errno !== 0 → 调用 $message.warning(res.errmsg) 弹出后端错误信息，list / total 不更新（保留上一次渲染数据），finally 中把 loading 复位。（`src/views/column/skillExam/skillExamScoreLog.vue#L92-L99`）
- **边界/异常**：考评记录接口发生 HTTP/网络层失败（非 2xx 状态、断网、401/556 等） → 全局 axios 响应拦截器先统一提示「后台不能连接，请检查网络或联系协会易系统管理员」或按 401/556 处理登录过期，然后 reject；getList 只有 finally 复位 loading、没有 catch，created 中 this.getList() 未接返回值，经 search（@input 防抖、@size-change 均未 return 其 Promise）触发时同样无人接管，这些入口的 rejection 都是未捕获 Promise 拒绝，list / total 保持初始空值、loading 已复位；仅页码 @current-change 直接绑定 async getList 的路径，由 Vue 2.6 把返回 Promise 的 reject 交给全局 errorHandler（watchError 上报异常日志）。（`src/plugins/axios.js#L177-L196`, `src/views/column/skillExam/skillExamScoreLog.vue#L82-L100`, `src/watchError.js#L21-L40`, `src/main.js#L75`）
- **边界/异常**：搜索框为空（keyword 为空字符串） → if (this.keyword) 不成立，请求中不携带 keyword 参数，等价于按批次全量查询。（`src/views/column/skillExam/skillExamScoreLog.vue#L91-L92`）
- **边界/异常**：路由 query 缺少 id（例如手工拼 URL 直达本页） → examId 为空字符串，仍照常以空 examId 请求 log/list；title 回退为「考评记录」，页面不阻止渲染。（`src/views/column/skillExam/skillExamScoreLog.vue#L67-L69`）
- **边界/异常**：接口返回空列表 → xhy-table 展示空态文案「暂无考评记录」，total 置 0。（`src/views/column/skillExam/skillExamScoreLog.vue#L12-L12`, `src/views/column/skillExam/skillExamScoreLog.vue#L94-L96`）
- **边界/异常**：某行 row.id 为空时点击「详情」 → 仍然跳转 /column/skillExamScoreLogDetail，但 query.id 为空；详情页 getDetail 命中 if (!this.logId) 只提示「缺少考评记录参数」且不发请求，形成列表到详情的空主键落空路径。（`src/views/column/skillExam/skillExamScoreLog.vue#L106-L111`, `src/views/column/skillExam/skillExamScoreLogDetail.vue#L118-L119`）
- **边界/异常**：从详情页返回本页（浏览器回退或详情页「返回」） → 本页未引入 pageStateMixin（mixinsApplied 为空）且 keepAlive 为 false，组件重建后 page 回到 1、keyword 清空，上一次的搜索词与页码不会保留。（`src/views/column/skillExam/skillExamScoreLog.vue#L49-L64`）
- **边界/异常**：用户直接刷新本页或从外部链接进入 → 「详情」「返回」均为硬编码 $router.push，不依赖 history 栈，刷新后仍可正常跳转；批次参数完全来自 URL query。（`src/views/column/skillExam/skillExamScoreLog.vue#L106-L115`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 comp__components__xhyTable__xhyTable 承担表体渲染（v-loading 遮罩、stripe 条纹、空态文案与 #column 列插槽），其内部实现未展开在本页切片中；本页未调用其 ref 方法（refMethodsCalled 为空），数据查询完全由父组件 getList 驱动。（`src/views/column/skillExam/skillExamScoreLog.vue#L12-L35`）
