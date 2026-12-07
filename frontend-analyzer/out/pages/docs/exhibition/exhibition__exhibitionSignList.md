# `/exhibition/exhibitionSignList` — 展会管理 > 参展列表

- **`pageId`**：`exhibition__exhibitionSignList` · **菜单域**：`exhibition` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/exhibition/exhibitionSignList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2469-L2476`

## 一、页面概览

「参展列表」页（/exhibition/exhibitionSignList）位于「展会管理 -> 参展列表」，以分页表格展示指定展会的报名人员（单位名称、申请人、联系电话、报名时间）。首屏由 created 并发请求 /admin/exhibition/exhibitionUsers 取列表与 /admin/signUp/signInfo 取报名表单 formId；行内「详情」通过共享组件 answer-vis（comp__components__xhyForm__answerVis）按 formId 展示该报名人的答卷，「删除」仅在 Vuex adminInfo.isAdmin >= 2 时渲染并经二次确认后调用 /admin/signUp/deleteUser。「报名配置」跳转 /activitySet/signUpSet（activitySet__signUpSet）并透传 id/title/type=4，「返 回」走 mixin 的 returnBack() 执行 $router.go(-1)。页面还常驻挂载共享导入组件 member-import（comp__components__memberImport__memberImport，importType="examSign"），但模板中的「导入」「导出」按钮均被 HTML 注释，exportUser（/admin/examination/exportUsers）与 importExam 当前无入口。左侧菜单显隐由后端 res.path 动态重算，路由要求登录态且无 meta.adminPerm 硬权限限制。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「展会管理 -> 参展列表」进入 /exhibition/exhibitionSignList；业务上通常由展会列表页（exhibitionList）「参展」列显示 venderCount 的数字按钮触发 goSignList(row)，携带 query{id, title} 跳转而来；登录后也可直接输入 URL 访问。
- **URL 参数**：id=展会ID：created 中 this.exhibitionId = id || ''，既是参展人员列表请求（/admin/exhibition/exhibitionUsers）的 exhibitionId 参数（删除接口只传 signUserId，不带展会 id），也作为 /admin/signUp/signInfo 的 subjectId；title=展会名称：直接渲染顶部「当前展会: {{ title }}」，并在「报名配置」跳转 /activitySet/signUpSet 时原样透传

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/exhibition/exhibitionSignList`） · 静态隐藏：`False`
- 静态路由表该项未声明 hidden、未配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内（staticHidden: false、hardcodedHiddenOverrides 为空）
- 左侧导航显隐由 permission.js 第 42–44 行 getAddRoute 按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /exhibition/exhibitionSignList 时左侧菜单显示，未下发时隐藏
- 上述 hidden 只作用于左侧菜单渲染，不改变 loadChamberRoutes 的动态路由注册结果

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 名单内且 requiresLogin 为 true：permission.js 第 158 行只对 whiteList 路径直接 next()，本路由不命中，第 160 行在 shId / adminId / Authorization 任一缺失时 next({path: '/login'})，未登录访问会被重定向到登录页
- 登录后 loadChamberRoutes 将 asyncRouterMap 全量 addRoutes 注册，beforeEach 不按 res.path 拦截 URL 直达；本路由无 meta.adminPerm，故第 173–176 行的非超管重定向 /dashboard/home 不会作用到本页

### 2.3 页内控件门控（`uiElementGuards`）
- 「删除」按钮带 v-if="adminInfo.isAdmin >= 2"：仅当 computed 中 mapGetters('adminInfo') 取到的 adminInfo.isAdmin 大于等于 2 时渲染，级别不足时行内只保留「详情」
- 「导入」「导出」两个按钮在模板中被 HTML 注释包裹（第 11–12 行），当前页面不渲染这两个入口，对应 importExam / exportUser 方法无任何触发点
- 顶部关键词输入框 placeholder「姓名,单位搜索」、v-model.trim="query.keyword"、clearable，输入即触发 @input="_search"
- member-import 与 answer-vis 两个共享组件在模板中均无 v-if，随页面常驻挂载：member-import 绑定 :exhibitionId 与 importType="examSign"；answer-vis 绑定 :form-id="formId"（初值为空串，待 /admin/signUp/signInfo 返回后填充）与 :subject-type="15"
- 分页器 :page-sizes="pageSizeArrayMixin"（commonMixins 提供的 [10, 20, 50, 100]），@size-change 走 _search、@current-change 走 getList

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（POST /admin/examination/exportUsers、GET /admin/signUp/signInfo、POST /admin/signUp/deleteUser、GET /admin/exhibition/exhibitionUsers），全部处于 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验链路内；全局 Axios 封装自动注入 shId 公共参数，并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：仅在 this.exhibitionId 非空时（getList 首行 if (!this.exhibitionId) return） → created 先从 this.$route.query 解构 {id, title}，赋 this.exhibitionId = id || ''、this.title = title，随后无 await 直接调用 this.getList()：以 exhibitionId 与展开的 this.query（page 1 / size 10 / keyword ''）组装参数，请求本展会参展人员分页列表。（覆盖 `callId`: exhibition__exhibitionSignList__c004__exhibitionUsers）；结果：errno === 0 时 res.data.list 渲染表格、res.data.total 写入 this.total（分页总数）；errno !== 0 时仅 $message.warning(res.errmsg)，signList 与 total 保持上一次的值。 （证据：`src/views/exhibition/exhibitionSignList.vue#L105-L111`, `src/views/exhibition/exhibitionSignList.vue#L180-L192`）
2. **[created]** 条件：无条件（created 直接以 this.exhibitionId 作为 subjectId 调用 getSignUpDetail，方法内无空值守卫） → await getSignUpInfo({shId: this.$getShId(), subjectId: this.exhibitionId, type: 4}) 查询展会报名表单信息，取 res.data.formId 写入 this.formId，供「详情」按报名表单取答卷。（覆盖 `callId`: exhibition__exhibitionSignList__c002__getSignUpInfo）；结果：formId 被填充到常驻挂载的 answer-vis :form-id，后续「详情」可直接按表单取答卷；errno !== 0 时仅 warning 提示，formId 保持空串。本步与第 1 步按源码顺序同步发起、无 await 阻塞、异步并发完成。 （证据：`src/views/exhibition/exhibitionSignList.vue#L105-L111`, `src/views/exhibition/exhibitionSignList.vue#L154-L163`）

## 四、用户核心交互流

### 按姓名 / 单位关键词搜索参展报名人员（`flow_search_sign`）
- **触发入口**：`姓名,单位搜索（顶部输入框）` / `@input="_search"`（`src/views/exhibition/exhibitionSignList.vue#L7-L8`）
- **前置条件**：this.exhibitionId 非空（否则 getList 直接 return）；输入值经 v-model.trim 去首尾空格；点击 clearable 清除同样触发
  1. 条件：无条件（每次 input 触发；_search 为非 debounce 的同步方法） → _search() 先 this.query.page = 1，再调用 this.getList()，以新的 query.keyword 重新请求参展人员列表。（`callId`: exhibition__exhibitionSignList__c004__exhibitionUsers） → 结果：列表回到第 1 页并只展示命中关键词的报名记录，total 同步刷新。 （`src/views/exhibition/exhibitionSignList.vue#L194-L197`, `src/views/exhibition/exhibitionSignList.vue#L180-L192`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（total, sizes, prev, pager, next）` / `@current-change="getList" / @size-change="_search"`（`src/views/exhibition/exhibitionSignList.vue#L39-L49`）
- **前置条件**：this.exhibitionId 非空；:current-page.sync="query.page"、:page-size.sync="query.size"、:total="total"
  1. 条件：仅在页码变化时 → 分页器 current-change 直接调用 this.getList()，按新的 query.page 与当前 query.size 重新请求。（`callId`: exhibition__exhibitionSignList__c004__exhibitionUsers） → 结果：表格渲染目标页码的报名记录，搜索关键词保持。 （`src/views/exhibition/exhibitionSignList.vue#L39-L49`, `src/views/exhibition/exhibitionSignList.vue#L180-L192`）
  2. 条件：仅在切换每页条数时 → 分页器 size-change 调用 _search()：先 this.query.page = 1 再 getList()，避免条数变化后页码越界。（`callId`: exhibition__exhibitionSignList__c004__exhibitionUsers） → 结果：列表从第 1 页按新条数重新加载。 （`src/views/exhibition/exhibitionSignList.vue#L194-L197`）

### 查看报名人答卷详情（`flow_sign_up_detail`）
- **触发入口**：`详情` / `@click="signUpDetail(row)"`（`src/views/exhibition/exhibitionSignList.vue#L32-L33`）
- **前置条件**：行内「详情」按钮无 v-if 守卫，所有已登录管理员可见；answer-vis 常驻挂载（ref="answer"、:form-id="formId"、:subject-type="15"）；this.formId 可能仍为空串（getSignUpDetail 尚未返回或返回失败）
  1. 条件：无条件 → signUpDetail(row) 调用 this.$refs.answer.getList({userId: row.userId, recordId: row.id, formId: this.formId})，把该报名记录的人员、答卷记录与表单 id 交给共享组件 answer-vis 加载答卷。 → 结果：由 answer-vis 组件展示该报名人的表单答案（其内部答卷查询/保存请求不在本页契约内）；formId 为空时该组件将拿不到有效表单上下文。 （`src/views/exhibition/exhibitionSignList.vue#L150-L152`, `src/views/exhibition/exhibitionSignList.vue#L53-L54`）

### 删除参展报名记录（`flow_delete_sign`）
- **触发入口**：`删除` / `@click="deleteUser(row)"`（`src/views/exhibition/exhibitionSignList.vue#L34`）
- **前置条件**：「删除」按钮仅在 v-if="adminInfo.isAdmin >= 2" 成立时渲染（Vuex mapGetters('adminInfo')）；必须先在 $confirm 弹窗确认（type: 'warning'，文案「您确定要删除这条记录吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」）
  1. 条件：无条件（点击即弹出） → 组装 param = {signUserId: row.id}，调用 this.$confirm(...) 弹出不可恢复的二次确认；确认回调进入 .then，取消走 .catch(()=>{}) 静默吞掉。 → 结果：确认后继续第 2 步；取消则既不请求也不提示。 （`src/views/exhibition/exhibitionSignList.vue#L165-L169`）
  2. 条件：仅在二次确认通过后 → deleteUser(param) 以 {signUserId: row.id} 调用 /admin/signUp/deleteUser 删除该报名记录。（`callId`: exhibition__exhibitionSignList__c003__deleteUser） → 结果：以 $message[res.errno === 0 ? 'success' : 'warning'](res.errmsg) 提示删除结果。 （`src/views/exhibition/exhibitionSignList.vue#L170-L172`）
  3. 条件：仅在 res.errno === 0 时 → 调用 this.getList() 重新拉取当前页报名列表（页码沿用 this.query.page，不做删除后页码回退）。（`callId`: exhibition__exhibitionSignList__c004__exhibitionUsers） → 结果：被删除记录从表格消失、total 减一；若该页被删空则显示空表格而不自动回退页码。 （`src/views/exhibition/exhibitionSignList.vue#L172-L174`）

### 进入展会报名配置（`flow_go_set_sign`）
- **触发入口**：`报名配置` / `@click="goSetSign()"`（`src/views/exhibition/exhibitionSignList.vue#L10`）
- **前置条件**：this.exhibitionId 非空（goSetSign 首行 if (!this.exhibitionId) return）
  1. 条件：仅在 this.exhibitionId 非空时 → this.$router.push({path: '/activitySet/signUpSet', query: {id: this.exhibitionId, title: this.title || '', type: 4}}) 跳转报名配置页，type: 4 标识展会报名类型。 → 结果：进入报名配置页并自动带入展会 id、标题与类型；exhibitionId 为空时点击无任何反应（静默 return）。 （`src/views/exhibition/exhibitionSignList.vue#L136-L148`）

### 导入完成后刷新参展列表（`flow_import_success`）
- **触发入口**：`member-import 组件导入成功事件` / `@importSuccess="importSuccess"`（`src/views/exhibition/exhibitionSignList.vue#L51-L52`）
- **前置条件**：member-import 常驻挂载（ref="training-exam-import"、:exhibitionId="exhibitionId"、importType="examSign"）；当前模板的「导入」按钮已被注释，用户无法从这里主动唤起导入弹窗（详见边界说明）
  1. 条件：仅在 member-import 抛出 importSuccess 事件时 → importSuccess() 先将 this.query.page 重置为 1，再调用 this.getList() 重新拉取参展人员列表。（`callId`: exhibition__exhibitionSignList__c004__exhibitionUsers） → 结果：导入的报名人员出现在列表第 1 页，total 同步刷新。 （`src/views/exhibition/exhibitionSignList.vue#L114-L117`, `src/views/exhibition/exhibitionSignList.vue#L51-L52`）

### 导出参展报名人员（模板入口已被注释，当前不可达的死代码路径）（`flow_export_users_dead_unreachable`）
- **触发入口**：`导出（模板第 12 行的 el-button 被 HTML 注释包裹，页面无可见入口）` / `@click="exportUser()"（注释内，未绑定到渲染结果）`（`src/views/exhibition/exhibitionSignList.vue#L11-L12`）
- **前置条件**：当前源码快照下无任何入口触发 exportUser：按钮被 HTML 注释，页面也无其他按钮或快捷键调用该方法；若按源码逻辑执行（例如恢复按钮），还需在 $confirm('您确定要导出吗？', '提示', {type: 'warning'}) 中确认
  1. 条件：仅在方法被调用时（当前模板未绑定，属不可达路径） → exportUser() 先 await this.$confirm('您确定要导出吗？', '提示', {type: 'warning'})，确认后 await examExportUsers({exhibitionId: this.exhibitionId}) 请求导出。（`callId`: exhibition__exhibitionSignList__c001__examExportUsers） → 结果：errno !== 0 时 $message.warning(res.errmsg)；res.data 有值时 window.location.href = res.data 触发浏览器下载导出文件（接口为 POST application/json，复用考试导出接口）。 （`src/views/exhibition/exhibitionSignList.vue#L125-L134`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回（页面顶部）` / `@click="returnBack()"`（`src/views/exhibition/exhibitionSignList.vue#L13`）
- **前置条件**：无守卫（returnBack 来自局部 mixin src/common/mixin.js）
  1. 条件：无条件 → 执行 mixin 的 returnBack()：先 this.$closeTagView() 关闭当前标签页视图，再 this.$router.go(-1) 返回上一页。 → 结果：退出本页回到来源页（通常为展会列表）；若本页是新标签页首屏，go(-1) 依赖浏览器历史。 （`src/common/mixin.js#L422-L426`, `src/views/exhibition/exhibitionSignList.vue#L13`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `exhibition__exhibitionSignList__c001__examExportUsers` | exportUser | `POST /admin/examination/exportUsers` | `7d9ccb583c423b9dd94dd458dc533d8457b7d00929b2285667ac0862058c6d88` | - | `src/views/exhibition/exhibitionSignList.vue#L128` |
| `exhibition__exhibitionSignList__c002__getSignUpInfo` | 初始化/加载 | `GET /admin/signUp/signInfo` | `c59c27c473fc752041f41ca333ad80fabbec137bed7f105ecbda9ba3afe53bd8` | - | `src/views/exhibition/exhibitionSignList.vue#L155-L159` |
| `exhibition__exhibitionSignList__c003__deleteUser` | 删除 | `POST /admin/signUp/deleteUser` | `b1cbc95ab41c68dee7fed54383ca3b503020e274b1b16bddc8a31128f7545316` | - | `src/views/exhibition/exhibitionSignList.vue#L170` |
| `exhibition__exhibitionSignList__c004__exhibitionUsers` | 初始化/加载 | `GET /admin/exhibition/exhibitionUsers` | `f9bd9d7e2c2e9b2c2277368beb478c26eeb94380fcf271fd7da0ca2e93f234e1` | if (!this.exhibitionId) return; | `src/views/exhibition/exhibitionSignList.vue#L186` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `exhibition__exhibitionSignList__c002__getSignUpInfo` | `data.formId` | `formId` | 是 | - | `src/views/exhibition/exhibitionSignList.vue#L162` |
| `exhibition__exhibitionSignList__c004__exhibitionUsers` | `data.list` | `list` | 是 | - | `src/views/exhibition/exhibitionSignList.vue#L189` |
| `exhibition__exhibitionSignList__c004__exhibitionUsers` | `data.total` | `total` | 是 | - | `src/views/exhibition/exhibitionSignList.vue#L190` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__components__xhyForm__answerVis`（`src/components/xhyForm/answerVis.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `push` → `activitySet__signUpSet`（参数：id, title, type，`src/views/exhibition/exhibitionSignList.vue#L140-L147`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__memberImport__memberImport（member-import）`：页面常驻挂载共享导入组件 member-import：ref="training-exam-import"、:exhibitionId="exhibitionId"、importType="examSign"、@importSuccess="importSuccess"；源码保留 importExam() 通过 this.$refs['training-exam-import'].clickImport() 唤起导入面板，但对应「导入」按钮已被注释，当前无入口。（`src/views/exhibition/exhibitionSignList.vue#L51-L52`, `src/views/exhibition/exhibitionSignList.vue#L119-L122`）
- **[shared_component_open]** `comp__components__xhyForm__answerVis（answer-vis）`：页面常驻挂载答卷展示组件 answer-vis（ref="answer"、:form-id="formId"、:subject-type="15"），行内「详情」通过 this.$refs.answer.getList({userId, recordId, formId}) 打开该报名人的答卷内容。（`src/views/exhibition/exhibitionSignList.vue#L53-L54`, `src/views/exhibition/exhibitionSignList.vue#L150-L152`）
- **[route_navigation]** `activitySet__signUpSet（/activitySet/signUpSet）`：「报名配置」按钮调用 goSetSign()，以 query {id: this.exhibitionId, title: this.title || '', type: 4} push 到展会报名配置页；exhibitionId 为空时静默 return。（`src/views/exhibition/exhibitionSignList.vue#L136-L148`）
- **[route_navigation]** `router.go(-1)（返回上一页）`：顶部「返 回」按钮调用 mixin 的 returnBack()：this.$closeTagView() 关闭当前标签视图后 this.$router.go(-1) 回退到上一页。（`src/common/mixin.js#L422-L426`, `src/views/exhibition/exhibitionSignList.vue#L13`）
- **[file_export]** `/admin/examination/exportUsers 返回的下载地址（window.location.href = res.data）`：exportUser() 成功时直接把后端的 res.data 作为浏览器下载地址赋值给 window.location.href 触发文件导出；该方法的入口按钮在模板中被注释，当前不可达。（`src/views/exhibition/exhibitionSignList.vue#L125-L134`）

- **边界/异常**：URL 未携带 id（created 中 this.exhibitionId 为空串） → getList 首行 if (!this.exhibitionId) return 短路，列表请求不发、表格为空；但 created 仍会以 subjectId = '' 调用 getSignUpDetail，等于用空展会 id 请求 /admin/signUp/signInfo。（`src/views/exhibition/exhibitionSignList.vue#L105-L111`, `src/views/exhibition/exhibitionSignList.vue#L154-L163`）
- **边界/异常**：「导入」「导出」按钮被 HTML 注释（第 11–12 行） → exportUser 与 importExam 在模板中均无入口、不可达（死代码）：/admin/examination/exportUsers 不会被触发，member-import 的 clickImport 也永远不会被调用；本说明仅按 callId 门禁登记其源码路径，并在 edgeCasesAndErrors 中如实标注不可达。（`src/views/exhibition/exhibitionSignList.vue#L11-L12`, `src/views/exhibition/exhibitionSignList.vue#L119-L134`）
- **边界/异常**：「删除」的二次确认被取消 → $confirm 的 rejection 被 .catch(()=>{}) 静默吞掉：不调用 /admin/signUp/deleteUser、无任何提示，列表保持原状。（`src/views/exhibition/exhibitionSignList.vue#L169-L177`）
- **边界/异常**：接口因网络/超时等传输层错误 reject（未进入 res.errno 业务分支） → getList 的 exhibitionUsers(...).then 无 catch、created 中 getSignUpDetail 的 await 未接 catch、deleteUser 内层 .then 也未返回给外层 $confirm 链，三处都会产生未捕获的 Promise rejection；全局 Axios 响应拦截器已先行弹出统一错误提示（HTTP 401/556 则走登录过期流程）。$confirm 链末端的 .catch(()=>{}) 只吞掉「取消确认」的 rejection，不覆盖删除接口失败。（`src/views/exhibition/exhibitionSignList.vue#L154-L163`, `src/views/exhibition/exhibitionSignList.vue#L169-L177`, `src/views/exhibition/exhibitionSignList.vue#L180-L192`）
- **边界/异常**：当前登录管理员 adminInfo.isAdmin 小于 2 → v-if="adminInfo.isAdmin >= 2" 不成立，「删除」按钮不渲染，行内仅保留「详情」。（`src/views/exhibition/exhibitionSignList.vue#L31-L36`, `src/views/exhibition/exhibitionSignList.vue#L77-L81`）
- **边界/异常**：exportUser 中 /admin/examination/exportUsers 返回 errno !== 0 → 仅 $message.warning(res.errmsg)，不执行 window.location.href，不产生下载；异常另由 try/catch 捕获并 console.error。（`src/views/exhibition/exhibitionSignList.vue#L125-L134`）
- **边界/异常**：/admin/signUp/signInfo 返回 errno !== 0（或尚未返回） → this.formId 保持空字符串，answer-vis 的 :form-id 为空；此时点击「详情」仍会以 formId: '' 调用 this.$refs.answer.getList，答卷内容无法定位到具体表单。（`src/views/exhibition/exhibitionSignList.vue#L154-L163`, `src/views/exhibition/exhibitionSignList.vue#L150-L152`）
- **边界/异常**：getList 返回 errno !== 0 → 直接 return 且只 warning 提示，signList 与 total 保留上一次的值（不置空），页面继续展示旧数据。（`src/views/exhibition/exhibitionSignList.vue#L186-L191`）
- **边界/异常**：goSetSign 时 this.exhibitionId 为空 → 首行 if (!this.exhibitionId) return 静默终止，不跳转、无提示。（`src/views/exhibition/exhibitionSignList.vue#L137-L139`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：member-import（契约中 apiCallCount=12，含考试/培训/实务人员导入模板与导入接口）与 answer-vis（updateSingleFieldAns、savePageAnswers 等）的内部交互与请求参数未在本页切片内展开；本页只通过 ref 调用 clickImport / getList 并接收 importSuccess 事件，故其内部链路无法逐条核验。另：member-import 未声明 exhibitionId prop（其 examSign 导入参数取 examinationId），模板上的 :exhibitionId 绑定不会进入组件逻辑。（`src/views/exhibition/exhibitionSignList.vue#L51-L54`）
- **[other]**（`refId=None`）：本页复用了考试模块的导出接口（POST /admin/examination/exportUsers）与考试答卷展示组件（answer-vis :subject-type="15"），而报名类型取 type: 4；这种跨模块复用是否为展会报名场景的正确入口，需以业务口径确认。另：answer-vis 未声明 subject-type prop，模板上的 :subject-type="15" 仅作非 prop 属性透传，不参与组件逻辑。（`src/views/exhibition/exhibitionSignList.vue#L125-L134`, `src/views/exhibition/exhibitionSignList.vue#L154-L159`）
