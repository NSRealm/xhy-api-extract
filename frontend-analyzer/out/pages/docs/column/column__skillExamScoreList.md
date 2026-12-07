# `/column/skillExamScoreList` — 平台版块 > 职业技能认定成绩

- **`pageId`**：`column__skillExamScoreList` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/skillExam/skillExamScoreList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2901-L2909`

## 一、页面概览

「职业技能认定成绩」页（/column/skillExamScoreList）属于「平台版块」菜单域，展示某一职业技能认定批次下全体考生的总分、通过状态、评分状态与完成时间。该路由在静态路由表声明了 hidden: true，但未配置 meta.adminPerm、不在 hardcodedHiddenOverrides 内，左侧菜单显隐由 permission.js 依据后端返回的 res.path 动态重算（后端下发该路径时显示、未下发时隐藏）；本路由也不在 whiteList，进入须已登录。首屏先 await 考卷列表 /admin/skillExam/paper/list 回填默认 paperId，再请求成绩列表 /admin/skillExam/scoreResult/list，页面以共享组件 xhy-table 渲染表格，支持通过状态/评分状态/准考证号筛选、分页与导出，并可跳转「明细」/column/skillExamScoreDetail 或「返回」/column/skillExamList。

## 二、四层权限与入口约束

- **访问入口**：由「平台版块 -> 职业技能认定」批次列表 /column/skillExamList 行内操作「成绩」（该按钮带 v-perm="'skillExam.score'" 指令）跳转进入，query 携带 id=批次ID、title=批次名称；也可由已登录管理员直接输入 URL 访问。
- **URL 参数**：id=职业技能认定批次（考试）ID，来自 this.$route.query.id，作为两个列表接口的 examId（缺省为空字符串）；title=批次名称，来自 this.$route.query.title，缺省回退为「成绩」，仅用于页头标题与跳转明细时透传

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/skillExamScoreList`） · 静态隐藏：`True`
- 静态路由表 skillExamScoreList 声明了 meta.hidden: true（staticHidden），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单（hardcodedHiddenOverrides 为空）内
- 左侧菜单显隐由 permission.js 第 42–44 行在 getAddRoute 中按后端返回的 role 菜单树经 checkPathExistence 重算 child.meta.hidden：后端菜单树包含 /column/skillExamScoreList 时左侧菜单显示，未下发时隐藏（该计算只影响左侧导航展示）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 免登录白名单内（whiteList 仅含 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList），本地缺 shId / adminId / Authorization 任一时 beforeEach 直接重定向到 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截；本路由未配置 meta.adminPerm，后端 res.path 仅决定左侧菜单显隐，不影响已登录用户的 URL 直达
- 无 proRouter 物理裁剪（physicalRoutePruningGates 为空），isIframeEntry 为 false，不存在 iframe 白名单入口

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「通过状态」下拉为 passStatus，选项 -1「全部」/ 1「通过」/ 0「未通过」，@change="search" 切换即重查
- 顶部「评分状态」下拉为 scoreStatus，选项 -1「全部」/ 1「考评中」/ 2「已完成」/ 3「已弃考」，@change="search" 切换即重查
- 顶部「准考证号」搜索框 v-model.trim="keyword" clearable，@input="debouncedSearch" 经 300ms 防抖后查询
- 表格「通过」列按行数据分支：row.passStatus === 1 显示绿色「通过」，v-else-if row.passStatus === 0 显示橙色「未通过」，其余显示「-」
- 表格「评分状态」列由 scoreStatusText 映射：3→「已弃考」、2→「已完成」、1→「考评中」，其余值→「未开始」
- 表格空数据时展示 empty-text「暂无成绩」；loading 期间以 v-loading 遮罩整张表格
- 顶部「导出」「返回」按钮与每行「明细」按钮均无 v-if / :disabled 条件，始终可点，无行级或角色级显隐判断

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：3 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 3 条 xhy-api 后端接口（/admin/skillExam/paper/list、/admin/skillExam/scoreResult/list、/admin/skillExam/scoreResult/export），均受 Spring Security AuthenticationFilter + TokenAuthenticationManager 校验 Bearer Token 身份保护；全局 Axios 自动注入 shId 并附加 sign / signTimeStamp 请求头签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 先于组件自身 created 执行） → pageStateMixin 以 this.$route.fullPath 为 key 从 Vuex pageCommonState 取回上次离开本页时缓存的字段，逐项赋值覆盖（值为 null/undefined 时保留 data 默认值）。；结果：从明细页返回时恢复页码与筛选条件；首次进入或无缓存条目时保持 data 默认值（page=1、size=10、passStatus=-1、scoreStatus=-1、keyword 为空）。 （证据：`src/views/column/skillExam/skillExamScoreList.vue#L74-L74`, `src/common/pageStateMixin.js#L10-L20`）
2. **[created]** 条件：无条件 → 先声明 this.needSetDataKeyMixin = ['page', 'size', 'passStatus', 'scoreStatus', 'keyword']，再读取 this.$route.query.id 赋给 examId、this.$route.query.title 赋给 title（缺省「成绩」），随后调用 init()。；结果：确定本页查询的批次 ID 与标题，并登记离开页面时需要回写 Vuex 的状态字段。 （证据：`src/views/column/skillExam/skillExamScoreList.vue#L92-L98`）
3. **[created]** 条件：无条件（由 init() 的第一句 await this.loadPapers() 发起） → loadPapers() 以 { examId: this.examId, shId: this.$getShId() } 请求 GET /admin/skillExam/paper/list；res.errno !== 0 时直接 return，否则取 res.data || []，在 !this.paperId && papers.length 成立时把第一张考卷的 id 写入 this.paperId。（覆盖 `callId`: column__skillExamScoreList__c001__skillExamPaperList）；结果：得到该批次的考卷清单并选定默认 paperId，后续成绩列表带上 paperId 过滤到单张考卷（接口失败或返回空数组时 paperId 保持空字符串）。 （证据：`src/views/column/skillExam/skillExamScoreList.vue#L117-L129`）
4. **[created]** 条件：无条件（loadPapers 的 await 结束后继续，不因考卷列表 errno !== 0 而中断） → getList() 置 loading = true，组装 { shId: this.$getShId(), examId, page, size }，按 if (this.paperId)、if (this.passStatus != null && this.passStatus !== -1)、if (this.scoreStatus != null && this.scoreStatus !== -1)、if (this.keyword) 逐项追加可选参数，请求 GET /admin/skillExam/scoreResult/list，把 data.list / data.total 写入 list / total，finally 关闭 loading。（覆盖 `callId`: column__skillExamScoreList__c002__skillExamScoreResultList）；结果：首次进入渲染第 1 页、每页 10 条成绩数据（此时 paperId 已由上一步回填）；从明细页返回时 page / size / passStatus / scoreStatus / keyword 已由 mixin 恢复（见 order 1），本次按恢复值查询；errno !== 0 时以 $message.warning(res.errmsg) 提示且不覆盖 list / total。 （证据：`src/views/column/skillExam/skillExamScoreList.vue#L131-L152`）

## 四、用户核心交互流

### 按通过状态筛选成绩（`flow_filter_by_pass_status`）
- **触发入口**：`通过状态下拉（全部 / 通过 / 未通过）` / `@change="search"`（`src/views/column/skillExam/skillExamScoreList.vue#L6-L10`）
- **前置条件**：页面已完成首屏加载（考卷列表与成绩列表已就绪）
  1. 条件：无条件 → search() 先把 this.page 重置为 1，再调用 getList()；getList 仅在 this.passStatus != null && this.passStatus !== -1 时追加 passStatus 参数（选择「全部」即 -1 时不传该参数）。（`callId`: column__skillExamScoreList__c002__skillExamScoreResultList） → 结果：回到第 1 页并按新的通过状态重查成绩表；失败时提示后端 errmsg，表格保留原有数据。 （`src/views/column/skillExam/skillExamScoreList.vue#L112-L115`, `src/views/column/skillExam/skillExamScoreList.vue#L141-L145`）

### 按评分状态筛选成绩（`flow_filter_by_score_status`）
- **触发入口**：`评分状态下拉（全部 / 考评中 / 已完成 / 已弃考）` / `@change="search"`（`src/views/column/skillExam/skillExamScoreList.vue#L11-L16`）
- **前置条件**：页面已完成首屏加载（考卷列表与成绩列表已就绪）
  1. 条件：无条件 → search() 先把 this.page 重置为 1，再调用 getList()；getList 仅在 this.scoreStatus != null && this.scoreStatus !== -1 时追加 scoreStatus 参数，选「全部」时按全量查询。（`callId`: column__skillExamScoreList__c002__skillExamScoreResultList） → 结果：回到第 1 页并按新的评分状态重查成绩表，表格「评分状态」列的映射文案同步变化。 （`src/views/column/skillExam/skillExamScoreList.vue#L11-L16`, `src/views/column/skillExam/skillExamScoreList.vue#L112-L115`, `src/views/column/skillExam/skillExamScoreList.vue#L142-L142`）

### 按准考证号搜索考生成绩（`flow_search_by_admission_no`）
- **触发入口**：`准考证号搜索框（clearable）` / `@input="debouncedSearch"`（`src/views/column/skillExam/skillExamScoreList.vue#L17-L18`）
- **前置条件**：页面已完成首屏加载
  1. 条件：无条件（debounce 300ms 后触发一次） → debouncedSearch 由 debounce(function () { this.search() }, 300) 包装，300ms 内的连续输入只执行最后一次 search()：page 置 1 后调用 getList()，仅在 this.keyword 为真时追加 keyword 参数。（`callId`: column__skillExamScoreList__c002__skillExamScoreResultList） → 结果：从第 1 页按准考证号关键字重查；清空输入框同样触发 @input，最终以不带 keyword 的请求恢复全量列表。 （`src/views/column/skillExam/skillExamScoreList.vue#L108-L110`, `src/views/column/skillExam/skillExamScoreList.vue#L112-L115`, `src/views/column/skillExam/skillExamScoreList.vue#L143-L143`）

### 翻页与切换每页条数（`flow_paging`）
- **触发入口**：`分页器页码与每页条数选择（10 / 20 / 50）` / `@current-change="getList" / @size-change="search"`（`src/views/column/skillExam/skillExamScoreList.vue#L53-L56`）
- **前置条件**：成绩列表已返回，total 大于 0
  1. 条件：无条件 → 点击页码触发 getList()（沿用手动更新的 page 与当前 size 直接重查）；切换每页条数触发 search()（先把 page 重置为 1 再 getList），两种入口共用同一套可选参数拼装逻辑。（`callId`: column__skillExamScoreList__c002__skillExamScoreResultList） → 结果：按新的页码或每页条数重新拉取成绩数据并刷新表格与分页总数。 （`src/views/column/skillExam/skillExamScoreList.vue#L53-L56`, `src/views/column/skillExam/skillExamScoreList.vue#L112-L115`, `src/views/column/skillExam/skillExamScoreList.vue#L131-L152`）

### 导出当前筛选条件下的成绩（`flow_export_scores`）
- **触发入口**：`导出` / `@click="exportScore"`（`src/views/column/skillExam/skillExamScoreList.vue#L19-L19`）
- **前置条件**：无前置校验，按钮始终可点（不要求页面已加载出数据）
  1. 条件：无条件 → exportScore() 组装 { shId: this.$getShId(), examId }，按 if (this.paperId)、if (this.passStatus != null && this.passStatus !== -1)、if (this.scoreStatus != null && this.scoreStatus !== -1)、if (this.keyword) 追加与列表相同的筛选条件，请求 GET /admin/skillExam/scoreResult/export。（`callId`: column__skillExamScoreList__c003__skillExamScoreResultExport） → 结果：errno !== 0 时以 $message.warning(res.errmsg) 提示；成功且 res.data 为真时执行 window.location.href = res.data，由浏览器直接下载后端生成的文件。 （`src/views/column/skillExam/skillExamScoreList.vue#L173-L185`）

### 查看某位考生的考评明细（`flow_view_score_detail`）
- **触发入口**：`表格操作列「明细」` / `@click="goScoreDetail(row)"`（`src/views/column/skillExam/skillExamScoreList.vue#L45-L49`）
- **前置条件**：表格已有数据行（「明细」按钮对每一行无条件渲染）
  1. 条件：无条件 → goScoreDetail(row) 以 $router.push 跳转 /column/skillExamScoreDetail，query 透传 examId: this.examId、examUserId: row.id、paperId: row.paperId || this.paperId || ''、username / admissionNo / idCard（空值兜底空字符串）与 title: this.title。 → 结果：进入该考生在该考卷下的考评详情页（目标页并非只读：scoreStatus !== 3 时每道试题可「修改评分」并调用 POST /admin/skillExam/score/modify 提交），本页不发起额外后端请求。 （`src/views/column/skillExam/skillExamScoreList.vue#L154-L171`）

### 返回职业技能认定批次列表（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/column/skillExam/skillExamScoreList.vue#L20-L20`）
- **前置条件**：无前置条件，按钮始终可点
  1. 条件：无条件 → returnBack() 以 $router.push({ path: '/column/skillExamList' }) 硬编码跳转，不读 history 栈、不带 query。 → 结果：回到职业技能认定批次列表页；本页被销毁时由 pageStateMixin 把页码与筛选条件回写 Vuex 供后续返回复用。 （`src/views/column/skillExam/skillExamScoreList.vue#L187-L189`, `src/common/pageStateMixin.js#L22-L39`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__skillExamScoreList__c001__skillExamPaperList` | loadPapers | `GET /admin/skillExam/paper/list` | `3e4f1c17b8d5a7ea491452ef64b7cf641c6f0bfae21c044b467193a64777e2ad` | - | `src/views/column/skillExam/skillExamScoreList.vue#L123` |
| `column__skillExamScoreList__c002__skillExamScoreResultList` | 初始化/加载 | `GET /admin/skillExam/scoreResult/list` | `61887742e2e1503a0c22819ad5ac9b439861e52fc2f4943b793d45f3cf91c381` | - | `src/views/column/skillExam/skillExamScoreList.vue#L144` |
| `column__skillExamScoreList__c003__skillExamScoreResultExport` | 导出 | `GET /admin/skillExam/scoreResult/export` | `aad30edd295038c7a948548b93a342ffaaa66d15a76ed58046addd31eb756bf8` | - | `src/views/column/skillExam/skillExamScoreList.vue#L182` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__skillExamScoreList__c002__skillExamScoreResultList` | `data.list` | `list` | 是 | - | `src/views/column/skillExam/skillExamScoreList.vue#L147` |
| `column__skillExamScoreList__c002__skillExamScoreResultList` | `data.total` | `total` | 是 | - | `src/views/column/skillExam/skillExamScoreList.vue#L148` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `column__skillExamScoreDetail`（参数：examId, examUserId, paperId, username, admissionNo, idCard, title，`src/views/column/skillExam/skillExamScoreList.vue#L159-L170`）
  - `push` → `column__skillExamList`（参数：无，`src/views/column/skillExam/skillExamScoreList.vue#L188`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：页面主体表格由共享组件 xhy-table 渲染，父组件下发 v-loading、:data="list"、stripe 与 empty-text="暂无成绩"，列定义经 #column 插槽透传；该组件 apiCallCount 为 0，不额外发起请求，本页也未调用其 ref 方法。（`src/views/column/skillExam/skillExamScoreList.vue#L24-L51`）
- **[file_export]** `/admin/skillExam/scoreResult/export`：导出成功后前端执行 window.location.href = res.data 跳出当前页下载后端生成的文件；res.data 为空时不发生跳转，即不产生下载。（`src/views/column/skillExam/skillExamScoreList.vue#L182-L184`）
- **[route_navigation]** `column__skillExamScoreDetail`：行内「明细」通过 $router.push 跳转考评详情页（目标页并非只读，scoreStatus !== 3 时可「修改评分」提交 /admin/skillExam/score/modify），并透传 examId / examUserId / paperId / username / admissionNo / idCard / title 七个 query 参数。（`src/views/column/skillExam/skillExamScoreList.vue#L158-L171`）
- **[vuex_write]** `Vuex:pageCommonState`：页面销毁时 pageStateMixin 的 beforeDestroy 把 needSetDataKeyMixin 登记的 page / size / passStatus / scoreStatus / keyword 以 this.$route.fullPath 为 key 通过 PAGE_COMMON_STATE mutation 写回 Vuex，供下次进入本页恢复。（`src/views/column/skillExam/skillExamScoreList.vue#L94-L94`, `src/common/pageStateMixin.js#L22-L39`）

- **边界/异常**：考卷列表接口 /admin/skillExam/paper/list 返回 errno !== 0 → loadPapers 直接 return 且不弹提示，this.paperId 保持空字符串；随后 init 仍继续调用 getList，因 if (this.paperId) 不成立而不传 paperId，成绩列表按该批次全部考卷返回。（`src/views/column/skillExam/skillExamScoreList.vue#L122-L128`, `src/views/column/skillExam/skillExamScoreList.vue#L140-L140`）
- **边界/异常**：考卷列表接口返回空数组（papers.length 为 0） → 默认考卷无法选定，paperId 保持空字符串，首屏成绩列表不带 paperId 过滤。（`src/views/column/skillExam/skillExamScoreList.vue#L125-L128`, `src/views/column/skillExam/skillExamScoreList.vue#L140-L140`）
- **边界/异常**：成绩列表接口 /admin/skillExam/scoreResult/list 返回 errno !== 0 → 调用 $message.warning(res.errmsg) 弹出后端错误信息，list / total 不更新（保留上一次渲染的数据），finally 中把 loading 复位。（`src/views/column/skillExam/skillExamScoreList.vue#L144-L151`）
- **边界/异常**：导出接口返回 errno !== 0，或成功但 res.data 为空 → errno !== 0 时弹 warning 提示后端错误；res.data 为空时既不跳转也不下载，页面停留在当前列表。（`src/views/column/skillExam/skillExamScoreList.vue#L182-L184`）
- **边界/异常**：三个接口任一发生 HTTP/网络层失败（非 2xx 状态、断网、401/556 等），而非 errno 业务失败 → 全局 axios 响应拦截器先统一提示「后台不能连接，请检查网络或联系协会易系统管理员」或按 401/556 处理登录过期，然后 reject；页面各 await 处均无 catch：考卷列表失败时，loadPapers 由 init 以 await 调用、init 在 created 里以 this.init() 调用且未接返回值，该 rejection 让 init 中断，成绩列表请求根本不会发起（list 保持初始空数组）并成为未捕获 Promise 拒绝；成绩列表失败时 getList 仅 finally 复位 loading，且 init / search（@change、@input 防抖、@size-change 均未 return 其 Promise）触发时无人接管，属未捕获拒绝；仅页码 @current-change 直接绑定 async getList、导出 @click 直接绑定 async exportScore 这两条路径由 Vue 2.6 把返回 Promise 的 reject 交给全局 errorHandler（watchError 上报异常日志）；导出失败因此不会执行 window.location.href 下载。（`src/plugins/axios.js#L177-L196`, `src/views/column/skillExam/skillExamScoreList.vue#L117-L120`, `src/views/column/skillExam/skillExamScoreList.vue#L131-L152`, `src/views/column/skillExam/skillExamScoreList.vue#L173-L185`, `src/watchError.js#L21-L40`, `src/main.js#L75`）
- **边界/异常**：通过状态或评分状态选择「全部」（值为 -1） → 对应参数不会被加入请求（判据为 passStatus != null && passStatus !== -1，scoreStatus 同理），后端按不筛选返回全量数据；导出接口使用同一套判据。（`src/views/column/skillExam/skillExamScoreList.vue#L141-L142`, `src/views/column/skillExam/skillExamScoreList.vue#L179-L180`）
- **边界/异常**：路由 query 缺少 id（例如手工拼 URL 直达本页） → examId 为空字符串，两个列表接口仍会以空 examId 发起请求；title 回退为「成绩」，页面不会阻止渲染。（`src/views/column/skillExam/skillExamScoreList.vue#L95-L97`）
- **边界/异常**：成绩接口返回空列表 → xhy-table 展示空态文案「暂无成绩」，total 置 0，分页器显示 0 条。（`src/views/column/skillExam/skillExamScoreList.vue#L24-L24`, `src/views/column/skillExam/skillExamScoreList.vue#L146-L148`）
- **边界/异常**：从明细页 /column/skillExamScoreDetail 返回本页 → 组件已销毁重建，pageStateMixin 以 $route.fullPath 为 key 从 Vuex 恢复 page / size / passStatus / scoreStatus / keyword，筛选条件不丢失；若用户在明细页刷新浏览器则 Vuex 缓存丢失，回到默认 page=1、全量筛选。（`src/views/column/skillExam/skillExamScoreList.vue#L74-L74`, `src/common/pageStateMixin.js#L10-L20`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享组件 comp__components__xhyTable__xhyTable 承担表体渲染（v-loading 遮罩、stripe 条纹、空态文案与 #column 列插槽），其内部实现未展开在本页切片中；本页未调用其 ref 方法（refMethodsCalled 为空），数据查询完全由父组件 getList 驱动。（`src/views/column/skillExam/skillExamScoreList.vue#L24-L51`）
- **[runtime_dependent]**（`refId=None`）：导出文件的具体形态由后端 /admin/skillExam/scoreResult/export 返回的 res.data 决定（前端仅做 window.location.href 跳转），文件格式、有效期以及取件是否需要登录态均不在本页代码控制范围内。（`src/views/column/skillExam/skillExamScoreList.vue#L182-L184`）
