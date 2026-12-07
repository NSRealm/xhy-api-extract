# `/training/paperContent` — 在线培训 > 试卷内容

- **`pageId`**：`training__paperContent` · **菜单域**：`training` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/onlineTraining/paper/paperContent.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3123-L3131`

## 一、页面概览

「试卷内容」页（/training/paperContent）位于「在线培训 -> 试卷内容」，是从「试卷管理」列表行内「试卷内容」按钮跳入的只读查看页：接收 query.id 与 query.title，初始化时按 paperId 拉取 /admin/examPaper/questionList 并逐题渲染题型标签、选项（正确项高亮）、分值与正确答案文本。路由在静态路由表中声明了 meta.hidden: true，但左侧菜单显隐仍由 permission.js 依据后端 res.path 重算；页面唯一的交互是「返 回」（$closeTagView + $router.go(-1)）。

## 二、四层权限与入口约束

- **访问入口**：从「在线培训 -> 试卷管理」（src/views/onlineTraining/paper/paperList.vue）列表行内「试卷内容」按钮触发 goContent(row)，以 path: '/training/paperContent'、query: {id: row.id, title: row.title} 执行 this.$router.push 进入；本页为查看用途，不带 id 直接访问不会加载数据。
- **URL 参数**：id=试卷ID（来自 $route.query.id，写入 this.paperId；为真时才触发 /admin/examPaper/questionList）；title=试卷标题（来自 $route.query.title，仅用于页头「试卷：{{ title }}」展示）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/training/paperContent`） · 静态隐藏：`True`
- 静态路由表为该路由声明了 meta.hidden: true（src/router/index.js 第 3128-3129 行），但该静态标记只是初始值
- permission.js 第 42-44 行在 ChamberDetail 返回后对 asyncRouterMap 重算 child.meta.hidden：本路由未配置 meta.adminPerm，故 child.meta.hidden = !checkPathExistence(role, '/training', '/training/paperContent')（第三个实参是 path = menuPath(route[i], child) 拼出的完整路径，而非裸 'paperContent'），即后端 res.path 的 /training 分组下存在 /training/paperContent 时 hidden 被改写为 false（左侧菜单可见），未下发时重算结果仍为隐藏；静态 hidden 会被这一动态重算覆盖，只影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 permission.js 第 135 行 whiteList 数组（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，且 requiresLogin 为 true：getShId()/getAdminId()/getAuthorization() 任一缺失时 beforeEach 直接 next({path: '/login'})（第 160-168 行）
- 登录后 loadChamberRoutes 会依据后端 res.path 重算菜单并把 asyncRouterMap 全量 router.addRoutes 注册（第 117 行），beforeEach 仅按登录态与 to.matched[].meta.adminPerm 拦截 URL 直达（第 170-178 行）；本路由无 meta.adminPerm、无产品级别 proRouter 物理裁剪门槛，因此不以菜单权限拦截直达访问

### 2.3 页内控件门控（`uiElementGuards`）
- 页头「试卷：{{ title }}」与「题目数量：{{ list.length }}」始终展示：title 来自 $route.query.title（L69），list 来自接口响应赋值（L94）（模板 L5-L7）
- 选项列表 v-if="item.list && item.list.length"：仅选择题（有选项数组）才渲染选项区块（L20-L26）
- 选项正确项高亮 :class="['option-item', { 'option-correct': opt.correct }]" 并显示 el-icon-check 勾选图标 v-if="opt.correct"（L22-L24）
- 正确答案行 v-if="getAnswerText(item)"：选择题（有选项）返回空串故不显示，判断题（questionType===3）显示「正确/错误」，填空题与问答题显示 correctOptions 原文（L28-L30、L80-L86）
- 每题分值 v-if="item.score" 时以「（{{ item.score }} 分）」展示（L17）
- 空态 v-if="!loading && !list.length" 显示「暂无题目」；因 loading 初始为 true，只有在 getList 真正执行且把 loading 置回 false 后才会出现空态（成功、errno !== 0 的 then 分支、网络异常 catch 三条路径都会先置 false）（L33、L50）
- 题型标签由 getTypeLabel(questionType) 查 questionTypeMap（1 单选题、0 多选题、6 不定项选择题、3 判断题、4/42/43/44/45 填空题、5 问答题），未命中时显示「其它」（L74-L77、L52-L63）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：1 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 1 条 xhy-api 后端接口契约（GET /admin/examPaper/questionList），受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 保护；全局 Axios 封装自动注入 shId / branchId 并做 MD5 请求加签。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 读取 id 与 title：this.paperId = this.$route.query.id || ''、this.title = this.$route.query.title || ''。；结果：确定要展示的试卷ID与标题；标题直接出现在页头「试卷：{{ title }}」。 （证据：`src/views/onlineTraining/paper/paperContent.vue#L67-L69`）
2. **[created]** 条件：仅在 this.paperId 为真时（源码为 if (this.paperId) this.getList()） → 调用 getList()：先置 this.loading = true，再请求 /admin/examPaper/questionList（params: paperId、shId: this.$getShId()；该接口由 http.get 直接 resolve 响应体，未套 resFn，业务错误不会 reject）；then 回调首行先把 this.loading 置回 false，随后 errno !== 0 时以 $message.warning(res.errmsg) 提示且不赋值；成功时 data = res.data || {}，list 兼容数组与 {list: []} 两种形状（Array.isArray(data) ? data : (data.list || [])）。（覆盖 `callId`: training__paperContent__c001__paperQuestionList）；结果：题目列表渲染：每题显示序号、题型标签、题干、（分值）、选项与正确答案；页头「题目数量」随 list.length 更新。 （证据：`src/views/onlineTraining/paper/paperContent.vue#L70`, `src/views/onlineTraining/paper/paperContent.vue#L88-L98`, `src/api/paper.js#L53-L55`）

## 四、用户核心交互流

### 返回上一页（试卷列表）（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"`（`src/views/onlineTraining/paper/paperContent.vue#L8`）
  1. 条件：仅在 this.$closeTagView 存在时（源码为 this.$closeTagView && this.$closeTagView()） → 先调用 this.$closeTagView() 关闭当前多标签页签，再执行 this.$router.go(-1) 返回上一页（来源的试卷管理列表）。 → 结果：退出试卷内容页并回退到上一页；$closeTagView 缺失时跳过关标签、仍然 go(-1)。 （`src/views/onlineTraining/paper/paperContent.vue#L100-L103`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `training__paperContent__c001__paperQuestionList` | 初始化/加载 | `GET /admin/examPaper/questionList` | `959908a716d16335a2c31e7ff51c170932533e710cda098472808fa069765fbc` | - | `src/views/onlineTraining/paper/paperContent.vue#L90` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `training__paperContent__c001__paperQuestionList` | `data.list` | `list` | 是 | - | `src/views/onlineTraining/paper/paperContent.vue#L94` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/onlineTraining/paper/paperContent.vue#L102`）

## 七、副作用与异常边界

- **[route_navigation]** `router.go(-1)`：「返 回」按钮调用 returnBack()：$closeTagView() 关闭页签后 $router.go(-1) 返回上一页。（`src/views/onlineTraining/paper/paperContent.vue#L100-L103`）

- **边界/异常**：未携带 query.id 直接访问本路由 → paperId 为空字符串，created 中 if (this.paperId) 不成立，getList 不执行；loading 保持初始 true，题目区停留在加载态且「暂无题目」空态因 !loading 为假而不显示。（`src/views/onlineTraining/paper/paperContent.vue#L50`, `src/views/onlineTraining/paper/paperContent.vue#L70`, `src/views/onlineTraining/paper/paperContent.vue#L33`）
- **边界/异常**：/admin/examPaper/questionList 返回 errno !== 0 → 先置 loading = false，再 $message.warning(res.errmsg) 并 return，list 保持 []（因为赋值语句在其后），页面显示「暂无题目」；该接口是 http.get 直出响应体、未套 resFn，业务错误不会 reject 进 catch，因此提示仅此一处。（`src/views/onlineTraining/paper/paperContent.vue#L91-L94`）
- **边界/异常**：请求异常/网络错误（catch 分支） → getList 的 catch 中仅置 this.loading = false，不改动 list；网络 / 非登录态的 HTTP 异常时 axios 响应拦截器已先弹「后台不能连接，请检查网络或联系协会易系统管理员」再 reject（401/556 则走登录过期清理并跳转登录页），页面本地不再额外提示；随后渲染「暂无题目」空态。（`src/views/onlineTraining/paper/paperContent.vue#L95-L97`, `src/views/onlineTraining/paper/paperContent.vue#L33`, `src/plugins/axios.js#L177-L197`, `src/plugins/axios.js#L78-L128`）
- **边界/异常**：后端返回的 data 为数组而非 {list: [...]} 对象 → 前端两种形状都兼容：Array.isArray(data) 时直接作为 list，否则取 data.list || []。（`src/views/onlineTraining/paper/paperContent.vue#L93-L94`）
- **边界/异常**：题目 questionType 不在 questionTypeMap 内（如 2） → getTypeLabel 返回「其它」，题型标签显示为 [其它]，题目仍正常渲染。（`src/views/onlineTraining/paper/paperContent.vue#L74-L77`）
- **边界/异常**：判断题（questionType===3）缺少 correctOptions 或非 1 → getAnswerText 在 Number(item.correctOptions) === 1 时返回「正确」，否则返回「错误」，即使字段确实缺失也按「错误」展示。（`src/views/onlineTraining/paper/paperContent.vue#L80-L86`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：页面完全只读，无任何写接口；除「返 回」外没有其他模板事件绑定，因此 userFlows 仅含一条返回流。题目列表接口返回的 data 形状（数组或 {list}）后端契约未强制，前端做了双形状兼容。（`src/views/onlineTraining/paper/paperContent.vue#L93-L94`）
