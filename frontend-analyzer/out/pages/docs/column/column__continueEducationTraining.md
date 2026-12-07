# `/column/continueEducationTraining` — 平台版块 > 继续教育课程列表

- **`pageId`**：`column__continueEducationTraining` · **菜单域**：`column` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/column/continueEducation/continueEducationTraining.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2973-L2981`

## 一、页面概览

「继续教育课程列表」页（/column/continueEducationTraining）位于「平台版块 -> 继续教育课程列表」，是继续教育课程的分页列表页。路由表把该路由声明为 meta.hidden: true 且未配置 meta.adminPerm，左侧菜单显隐由 permission.js 按后端返回的菜单路径重算，但登录态之外不额外拦截 URL 直达。首屏在 created 中调用 GET /admin/continueEducation/courseList（按课程名称模糊搜索 + 分页）填充列表，表格渲染交给共享组件 xhy-table；页面上有三个按钮跳转入口——「添加课程」「编辑」跳 /column/continueEducationTrainingEdit，「课程内容」跳 /training/classes（携带 isEduc=1）；另有课程名称搜索框（300ms 防抖 + 回车即时触发）与底部分页器两个交互区域。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「平台版块 -> 继续教育课程列表」进入 /column/continueEducationTraining（该子菜单是否显示取决于后端返回的菜单路径）；已登录用户也可直接在浏览器地址栏访问该地址。
- **URL 参数**：本路由不读取任何 query / params 参数（源码无 $route.query、$route.params 访问，contract 的 queryParamsRead / routeParamsRead 均为空）；分页位置由 pageStateMixin 以 $route.fullPath 为键在 Vuex pageCommonState 中缓存与还原

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/column/continueEducationTraining`） · 静态隐藏：`True`
- 路由表（src/router/index.js 第 2973-2981 行）把本路由声明为 meta: { title: '继续教育课程列表', hidden: true }，即带静态隐藏标记；但未配置 meta.adminPerm（adminPermLevel 为 null），也不在任何 permission.js 硬编码隐藏名单内（hardcodedHiddenOverrides 为空）
- permission.js 第 42-44 行按 child.meta.hidden = child.meta.adminPerm ? (getCurrentAdminLevel() < child.meta.adminPerm || !!child.meta.hidden) : !checkPathExistence(role, route[i].path, path) 重算：本路由无 adminPerm，因此走 !checkPathExistence(...) 分支——后端返回的菜单数据（res.path）包含 /column/continueEducationTraining 时左侧菜单显示该项，未返回时隐藏
- 一级分组「平台版块」（path: '/column'，第 2716-2727 行）自身的 hidden 由子级是否还有可见项决定（第 45 行 hidden = false、第 49 行回写 route[i].meta.hidden），故本路由的显隐会连带影响该分组的展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 的放行名单内：该名单仅含 '/printf'、'/certAutoForNode'、'/member-view-iframe'、'/audit-user-iframe'、'/subFormList'，不含 /column/continueEducationTraining，因此会执行第 158 行之后的登录态校验
- 登录态校验（第 160-168 行）：!getShId() || !getAdminId() || !getAuthorization() 成立时重定向至 /login（localStorage 中 hiddenXhy === '1' 时附带 query.type = 1）
- 登录后由 loadChamberRoutes 依据 ChamberDetail 返回的 res.path 生成动态路由并 router.addRoutes 全量注册；beforeEach（第 170-178 行）只在 to.matched 中存在 meta.adminPerm 且 getCurrentAdminLevel() < 该值时重定向 /dashboard/home，本路由无 adminPerm，故后端菜单是否下发该路径都不影响该地址的直达访问（菜单路径只决定第一层显隐）
- 标准版（chamberDetail.productId * 1 === 0）会先执行 proRouter(addRouter) 做物理裁剪（第 103 行），但黑名单 productNot 是空数组（第 11 行），当前对任何路由都不产生裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「添加课程」按钮（第 9 行）无 v-if / v-show / :disabled 条件，任何可进入本页的管理员均可见可点
- 行操作「编辑」（第 37 行）、「课程内容」（第 38 行）逐行固定渲染，无权限、状态或 disabled 条件
- 「复制」与「删除」两个行操作按钮在源码中已被 HTML 注释（第 39-40 行），因此本页不提供复制课程或删除课程的入口
- xhy-table 无数据时显示 empty-text="暂无课程数据"（第 14 行）；表格带 highlight-current-row 与 stripe，行键为 :row-key="row => row.id"（第 13 行）
- 分页每页条数候选值来自全局混合的 pageSizeArrayMixin（src/common/mixins/commonMixins.js 第 9 行，值为 [10, 20, 50, 100]），本页 :page-sizes 直接引用
- 课程配图列用 :preview-src-list="[ scope.row.thumbImg ]" 支持点击预览，缩略图地址经 cosW(100) 过滤器生成（第 21-25 行）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页唯一接口 GET /admin/continueEducation/courseList 与 xhy-api 后端契约精确匹配（MATCHED_EXACT），需经 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装会自动注入 shId（存在分会身份时再补 branchId），并附加 sign=md5(XhyUtils.genSignStr(data)+timeStamp+secret) 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（pageStateMixin 的 created 先于组件自身 created 执行） → pageStateMixin 以 this.$route.fullPath 为键取出 this.$store.state.pageCommonState 中缓存的页面状态，并对 key 逐个回填 this[key] = pageStateObj[key] ?? this[key]（本页缓存的正是 page 与 size）。；结果：从编辑页返回或路由复用进入时优先还原上次的分页页码与每页条数，为随后的 getList 提供 page / size。 （证据：`src/common/pageStateMixin.js#L10-L20`, `src/views/column/continueEducation/continueEducationTraining.vue#L63`）
2. **[created]** 条件：无条件 → 先声明 needSetDataKeyMixin = ["page", "size"]（供 beforeDestroy 回写缓存），随即调用 getList()：组装 shId（this.$getShId()）、page、size、title 四个参数后请求 GET /admin/continueEducation/courseList。（覆盖 `callId`: column__continueEducationTraining__c001__continueEducationCourseList）；结果：应答按 res.list / res.total 回填 list 与 total，并把 tableLoading 置为 false 后由 xhy-table 渲染；应答 errno !== 0 时只 toast 提示、不覆盖列表，tableLoading 也不会被置 false。 （证据：`src/views/column/continueEducation/continueEducationTraining.vue#L89-L92`, `src/views/column/continueEducation/continueEducationTraining.vue#L104-L119`, `src/api/continueEducation.js#L79-L81`）

## 四、用户核心交互流

### 按课程名称搜索继续教育课程（`flow_search_course`）
- **触发入口**：`请输入课程名称搜索（带 clearable 的输入框）` / `@input="iptSearch" 与 @keyup.enter.native="search"`（`src/views/column/continueEducation/continueEducationTraining.vue#L5-L6`）
- **前置条件**：搜索框常显，无前置条件；输入路径经 300ms 防抖；回车路径立即触发
  1. 条件：在输入框中逐字输入（触发 @input） → 调用 iptSearch —— 它是 debounce(function () { this.search() }, 300) 的包装，300ms 内的连续输入只会真正执行一次 search()。 → 结果：避免每敲一个字都请求一次列表接口。 （`src/views/column/continueEducation/continueEducationTraining.vue#L100-L102`）
  2. 条件：防抖到期或被回车直接调用 search() → search() 先把 page 重置为 1，再调用 getList() 重新请求 GET /admin/continueEducation/courseList；请求里的 title 取输入框 v-model.trim 的当前值。（`callId`: column__continueEducationTraining__c001__continueEducationCourseList） → 结果：列表按课程名称模糊过滤并回到第一页，total 同步更新。 （`src/views/column/continueEducation/continueEducationTraining.vue#L5-L6`, `src/views/column/continueEducation/continueEducationTraining.vue#L95-L98`, `src/views/column/continueEducation/continueEducationTraining.vue#L104-L119`）

### 添加继续教育课程（新增态跳转）（`flow_add_course`）
- **触发入口**：`添加课程` / `@click="goTraining()"`（`src/views/column/continueEducation/continueEducationTraining.vue#L9`）
- **前置条件**：按钮常显，无 v-if 条件
  1. 条件：无条件 → goTraining() 以默认形参 row = {} 调用，row.id 为假值，因此 $router.push 的 query 展开为 {}（不携带 id），跳转 /column/continueEducationTrainingEdit。 → 结果：进入「添加继续教育培训」页：目标页内嵌的课程编辑组件 training-update 在 created 里读到 $route.query 无 id，走新增分支（不调用 courseDetail）；路由 meta.title 即「添加继续教育培训」，目标页 mounted 的 updateViewsTagTitleMixin 只在有 id 时改名，故页签标题保持「添加继续教育培训」。 （`src/views/column/continueEducation/continueEducationTraining.vue#L9`, `src/views/column/continueEducation/continueEducationTraining.vue#L122-L129`, `src/views/column/continueEducation/continueEducationTrainingEdit.vue#L24-L27`, `src/views/onlineTraining/trainingUpdate.vue#L410-L423`）

### 编辑已有继续教育课程（`flow_edit_course`）
- **触发入口**：`编辑` / `@click="goTraining(scope.row)"`（`src/views/column/continueEducation/continueEducationTraining.vue#L37`）
- **前置条件**：该行存在于当前列表中（行数据来自 /admin/continueEducation/courseList）
  1. 条件：无条件（行有 id 时 query 才会带值） → goTraining(scope.row) 中 row.id 为真值，$router.push({ path: '/column/continueEducationTrainingEdit', query: { id: row.id } })，把课程 ID 作为 query 带给编辑页。 → 结果：进入编辑态：目标页 mounted 读到 $route.query.id 后把页签标题改为「编辑继续教育课程」；其内嵌的 training-update 在 created 中也读 $route.query.id，id 存在时 await getDetail() 调用 courseDetail({courseId: id, shId}) 回填表单。 （`src/views/column/continueEducation/continueEducationTraining.vue#L37`, `src/views/column/continueEducation/continueEducationTraining.vue#L122-L129`, `src/views/column/continueEducation/continueEducationTrainingEdit.vue#L24-L27`, `src/views/onlineTraining/trainingUpdate.vue#L410-L423`）

### 进入课程内容（章节/课时）配置（`flow_course_content`）
- **触发入口**：`课程内容` / `@click="goTrainingContent(scope.row)"`（`src/views/column/continueEducation/continueEducationTraining.vue#L38`）
- **前置条件**：该行存在于当前列表；row.id 非空，否则方法首行守卫直接返回
  1. 条件：仅在 row.id 为真值时（否则首行 if (!row.id) return 直接返回，无跳转也无提示） → $router.push({ path: '/training/classes', query: { id: row.id, tit: row.title, isEduc: 1 } }) 跳转课程内容配置页，isEduc=1 用于标识该课程来自继续教育。 → 结果：进入课程内容配置页并携带课程 ID、课程标题与继续教育标识。 （`src/views/column/continueEducation/continueEducationTraining.vue#L38`, `src/views/column/continueEducation/continueEducationTraining.vue#L130-L140`）

### 翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`底部分页器（total, sizes, prev, pager, next）` / `@current-change="getList" 与 @size-change="search"`（`src/views/column/continueEducation/continueEducationTraining.vue#L46-L50`）
- **前置条件**：列表接口已返回 total（首次应答后分页器才具备可翻页的总数）
  1. 条件：点击页码或上一页/下一页（current-change） → 直接调用 getList()，用当前 page / size 重新请求 GET /admin/continueEducation/courseList（page 由 :current-page.sync 同步）。（`callId`: column__continueEducationTraining__c001__continueEducationCourseList） → 结果：列表切换到目标页，序号列按 $index + 1 + (page - 1) * size 重新编号。 （`src/views/column/continueEducation/continueEducationTraining.vue#L16-L19`, `src/views/column/continueEducation/continueEducationTraining.vue#L46-L50`, `src/views/column/continueEducation/continueEducationTraining.vue#L104-L119`）
  2. 条件：切换每页条数（size-change） → 绑定的是 search()：先把 page 置为 1，再调用 getList()（size 已由 :page-size.sync 同步为新值）。（`callId`: column__continueEducationTraining__c001__continueEducationCourseList） → 结果：按新的每页条数从第一页重新加载列表。 （`src/views/column/continueEducation/continueEducationTraining.vue#L46-L50`, `src/views/column/continueEducation/continueEducationTraining.vue#L95-L98`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `column__continueEducationTraining__c001__continueEducationCourseList` | 初始化/加载 | `GET /admin/continueEducation/courseList` | `c2ac4146e26544ae1870941fb6ae744ea64a4b1d41abbd2c65d121cb2f02bea8` | - | `src/views/column/continueEducation/continueEducationTraining.vue#L112` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `column__continueEducationTraining__c001__continueEducationCourseList` | `data.list` | `list` | 是 | - | `src/views/column/continueEducation/continueEducationTraining.vue#L115` |
| `column__continueEducationTraining__c001__continueEducationCourseList` | `data.total` | `total` | 是 | - | `src/views/column/continueEducation/continueEducationTraining.vue#L116` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyTable__xhyTable`（`src/components/xhyTable/xhyTable.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `column__continueEducationTrainingEdit`（参数：无，`src/views/column/continueEducation/continueEducationTraining.vue#L123-L128`）
  - `push` → `training__classes`（参数：id, tit, isEduc，`src/views/column/continueEducation/continueEducationTraining.vue#L132-L139`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyTable__xhyTable`：列表主体由共享组件 xhy-table 渲染（props：:data="list"、:row-key="row => row.id"、empty-text、highlight-current-row、stripe，列通过 #column 插槽注入）；本页未调用其任何 ref 方法，组件内部不发起接口（apiCallCount 为 0）。（`src/views/column/continueEducation/continueEducationTraining.vue#L13-L44`）
- **[vuex_write]** `Vuex:pageCommonState`：beforeDestroy 时把 needSetDataKeyMixin 声明的 page / size 经 setPageStateToVuexMixin 提交 PAGE_COMMON_STATE，键为 pageStateMixin.created 记录的 this.currentRouteName（即进入页面时的 $route.fullPath），用于下次进入还原分页位置。（`src/common/pageStateMixin.js#L22-L28`, `src/common/pageStateMixin.js#L35-L39`）
- **[route_navigation]** `column__continueEducationTrainingEdit`：「添加课程」（无 id）与「编辑」（带 query.id）都通过 goTraining 的 $router.push 跳到 /column/continueEducationTrainingEdit。（`src/views/column/continueEducation/continueEducationTraining.vue#L122-L129`）
- **[route_navigation]** `training__classes`：「课程内容」通过 goTrainingContent 在 row.id 存在时 $router.push 到 /training/classes，携带 query.id、query.tit 与 query.isEduc=1。（`src/views/column/continueEducation/continueEducationTraining.vue#L130-L140`）

- **边界/异常**：/admin/continueEducation/courseList 返回 res.errno !== 0 → if (res.errno !== 0) return this.$message.warning(res.errmsg) 直接返回：本次不回填 list / total；this.tableLoading = false 只在成功分支执行，因此首屏失败时表格一直处于加载态，后续请求失败则保持旧数据（loading 已在首次成功时置 false）。（`src/views/column/continueEducation/continueEducationTraining.vue#L112-L118`）
- **边界/异常**：/admin/continueEducation/courseList 在网络层失败（Promise reject，无 .catch 兜底） → getList 的 then 链没有 catch：rejection 无人处理（控制台出现未处理的 Promise rejection），tableLoading 保持请求前的值（首屏即失败时一直为 true），列表不更新；页面自身不提示，错误提示由 axios 拦截器统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」。（`src/views/column/continueEducation/continueEducationTraining.vue#L104-L119`, `src/plugins/axios.js#L177-L194`）
- **边界/异常**：应答 res.data 为空对象或缺少 list / total → res = res.data || {} 与 this.list = res.list || []、this.total = res.total || 0 双重兜底，表格显示 empty-text「暂无课程数据」、total 归零。（`src/views/column/continueEducation/continueEducationTraining.vue#L14`, `src/views/column/continueEducation/continueEducationTraining.vue#L114-L116`）
- **边界/异常**：点击「课程内容」时该行 row.id 为空 → goTrainingContent 首行 if (!row.id) return 静默返回，不发生跳转，也没有任何提示。（`src/views/column/continueEducation/continueEducationTraining.vue#L130-L131`）
- **边界/异常**：在表格行上寻找「删除」或「复制」操作 → 这两个按钮在模板中被 HTML 注释包裹（第 39-40 行），本页没有任何删除/复制入口，页内也未引入对应的删除/复制 API。（`src/views/column/continueEducation/continueEducationTraining.vue#L35-L42`）
- **边界/异常**：行数据缺少 title → 课程名称列用 {{ scope.row.title || '' }} 兜底并配 over-text-3 截断、:title 悬浮提示，空标题只显示空白、不报错。（`src/views/column/continueEducation/continueEducationTraining.vue#L28-L32`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：列表渲染完全委托给共享组件 comp__components__xhyTable__xhyTable（xhy-table）：本页只传 :data / :row-key / empty-text / highlight-current-row / stripe 并通过 #column 插槽注入列定义，未调用其任何 ref 方法；该组件内部是否含额外的分页或排序联动逻辑不在本页入口切片范围内。（`src/views/column/continueEducation/continueEducationTraining.vue#L13-L44`）
