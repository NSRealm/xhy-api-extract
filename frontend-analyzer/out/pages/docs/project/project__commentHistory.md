# `/project/commentHistory` — 项目评审 > 评审历史

- **`pageId`**：`project__commentHistory` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/project/declaration/commentHistory.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3558-L3565`

## 一、页面概览

「评审历史」页（/project/commentHistory）位于「项目评审 -> 评审历史」，按申报主题与终评环节查看历次评审记录，并可为单次评审替换会议纪要附件。该路由是 asyncRouterMap 动态路由，左侧菜单显隐由 permission.js 按后端 res.path 动态重算，但不限制已登录用户的地址栏直达，也无 adminPerm 级限制。created 中按 query 的 id 与 nodeId 先用 await 串行拉取 /admin/declaration/detail、/admin/declaration/process/getNodesByTemplateId，再调用 /admin/declaration/getCommentHistoryList 取分页列表；「替换会议附件」先走 COS 上传再 POST /admin/declaration/updateCommentHistory。操作列「评审结果」「投票结果」分别跳转 project__finalCommentManagement 与 project__finalCommentVote，「返 回」执行 $router.go(-1)。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「项目评审 -> 评审历史」进入 /project/commentHistory（该菜单项是否显示由后端 res.path 决定，见 menuVisibilityRules）；站内唯一带参入口是综评管理页 finalCommentManagement（路由 /project/finalCommentManagement，meta.title「综评管理」）：其「更多功能」下拉仅在非历史结果视图（v-if="!historyId"）时渲染，选中「评审历史」项（command=goToCommentHistory）后 moreCommand 调用 goToCommentHistory()，以 {path: '/project/commentHistory', query: {id: this.declarationId, nodeId: this.nodeId}} push 进入本页。本页不读取 route params，只从 $route.query 取 id 与 nodeId。
- **URL 参数**：id=申报主题（申报记录）ID，取自 this.$route.query.id 并赋给 declarationId，用于 /admin/declaration/detail 的 id 以及列表接口的 declareId；nodeId=终评环节节点 ID，取自 this.$route.query.nodeId，用于从节点列表中定位当前环节名称，并作为列表接口的 nodeId 过滤条件

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/commentHistory`） · 静态隐藏：`False`
- 该路由是 asyncRouterMap 中 /project 的子路由（path: 'commentHistory'，meta 仅声明 title「评审历史」），没有 meta.adminPerm、没有静态 hidden，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算子菜单 meta.hidden：后端返回该路径时左侧菜单显示，未返回时该菜单项隐藏（此判定只影响左侧导航显隐）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由未列入 permission.js 第 135 行的 whiteList（['/printf', '/certAutoForNode', '/member-view-iframe', '/audit-user-iframe', '/subFormList']）；缺少 shId / adminId / Authorization 时，beforeEach 第 160–168 行会重定向到 /login（hiddenXhy 为 1 时附带 type=1）
- 登录后由 loadChamberRoutes 一次性 router.addRoutes 全量注册动态路由；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截，本路由没有 adminPerm，因此不影响已登录用户的地址栏直达（后端菜单路径只作用于第一层菜单显隐）

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部标题区渲染 `{{ declaration.title }}: {{ nodeInfo ? nodeInfo.name : '' }}`，节点名只有在节点列表命中 nodeId 后才有值
- 「会议纪要附件」列按 `v-if="row.fileUrl"` 分支：有值渲染可点击的 <a>（target="_blank"），无值渲染灰色「暂无附件」
- 分页器带 `v-if="total > 0"`，列表为空时整块分页不渲染
- 操作列的「替换会议附件」放在 el-upload 内，accept 限定 ".doc,.docx,.pdf,.xls,.xlsx,.ppt,.pptx"，before-upload 再由 beforeUploadFileMixin 按 fileExtMapMixin 扩展名白名单二次校验

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页关联 4 条 xhy-declare-service 后端接口契约（/admin/declaration/detail、/admin/declaration/process/getNodesByTemplateId、/admin/declaration/getCommentHistoryList、POST /admin/declaration/updateCommentHistory），均受 Spring Security AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 会自动注入 shId / branchId 并计算 MD5 请求签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件（先读 query，再按 id 与 nodeId 是否同时存在决定后续） → 从 this.$route.query 解构 {id, nodeId} 并分别写入 this.declarationId / this.nodeId，然后判断 `if (id && nodeId)`，两者同时为真才继续初始化，否则整个 created 不再发起任何请求。；结果：参数齐备时进入加载流程；缺 id 或 nodeId 时页面保持空白（标题没有节点名、表格无数据、分页器不渲染），也不产生任何接口调用。 （证据：`src/views/project/declaration/commentHistory.vue#L88-L97`）
2. **[created]** 条件：仅在 `if (id && nodeId)` 成立时 → `await this.getDetail()` 调用 getDeclarationDetail({id: this.declarationId}) 请求 GET /admin/declaration/detail，成功后用 `for (const resKey in res) this.$set(this.declaration, resKey, res[resKey])` 把返回体字段逐个回填到 declaration。（覆盖 `callId`: project__commentHistory__c001__getDeclarationDetail）；结果：拿到申报主题标题等字段；若 `res.errno !== 0` 则 `$message.warning(res.errmsg)` 后提前 return，不回填 declaration，也就不再请求终评节点列表。若该请求在请求层 reject（网络异常或 HTTP 错误，由全局 axios 拦截器统一处理），getDetail 内没有 try/catch，created 的 await 抛出，后续 getList 不执行，且该 rejection 未被页面捕获。 （证据：`src/views/project/declaration/commentHistory.vue#L101-L108`）
3. **[created]** 条件：仅在详情返回的 `res.processTemplateId` 为真时（getDetail 内部 await 串行） → 以 {shId: this.$getShId(), templateId: res.processTemplateId, nodeType: 'finalComment'} 调用 getDeclarationNodesByTemplateId 请求 GET /admin/declaration/process/getNodesByTemplateId，并在 `nodesRes.errno === 0 && nodesRes.data && Array.isArray(nodesRes.data)` 时用 `find(node => String(node.id) === String(this.nodeId))` 定位当前终评节点写入 nodeInfo。（覆盖 `callId`: project__commentHistory__c002__getDeclarationNodesByTemplateId）；结果：命中节点时顶部标题显示「申报主题标题: 节点名」；未命中、返回体不是数组或 errno 非 0 时 nodeInfo 保持 null，标题只显示申报主题标题，列表仍照常加载。但若该请求在请求层 reject，getDetail 同样抛出，created 中断、getList 不执行，且该 rejection 未被页面捕获。 （证据：`src/views/project/declaration/commentHistory.vue#L110-L121`）
4. **[created]** 条件：仅在 `if (id && nodeId)` 成立且 `await this.getDetail()` 未抛错时（在 await getDetail() 返回后调用，未加 await 阻塞后续） → 调用 getList()：置 tableLoading=true，以 {shId: this.$getShId(), declareId: this.declarationId, nodeId: this.nodeId, page: this.page, size: this.size} 请求 GET /admin/declaration/getCommentHistoryList，成功后写 commentHistoryList = res.data?.list || []、total = Number(res.data?.total) || 0。（覆盖 `callId`: project__commentHistory__c003__getCommentHistoryList）；结果：渲染评审历史表格与分页器（total > 0 才显示分页）；errno 非 0 时提示 res.errmsg || '获取评审历史失败' 并 return，请求抛异常时提示「获取评审历史失败」，finally 复位 tableLoading。 （证据：`src/views/project/declaration/commentHistory.vue#L94-L96`, `src/views/project/declaration/commentHistory.vue#L125-L150`）

## 四、用户核心交互流

### 查看某次评审的评审结果（`flow_view_history_result`）
- **触发入口**：`评审结果` / `@click="goToHistoryDetail(row)"`（`src/views/project/declaration/commentHistory.vue#L24`）
- **前置条件**：操作列每行都渲染该按钮，无额外显隐或禁用条件
  1. 条件：无条件 → goToHistoryDetail(row) 以 {path: '/project/finalCommentManagement', query: {id: this.declarationId, nodeId: this.nodeId, historyId: row.id, eventName: row.eventName}} 执行 $router.push，跳转 project__finalCommentManagement（/project/finalCommentManagement），由该页识别 historyId 呈现只读的历史评审结果。 → 结果：离开本页进入综评管理页的历史评审结果视图（带 historyId 与 eventName 两个定位参数）。 （`src/views/project/declaration/commentHistory.vue#L152-L163`）

### 查看某次评审的投票结果（`flow_view_vote_result`）
- **触发入口**：`投票结果` / `@click="goVoteResult(row)"`（`src/views/project/declaration/commentHistory.vue#L26`）
- **前置条件**：行数据必须带 id（方法内先判 `row == null || row.id == null` 才继续）
  1. 条件：仅在 `row == null || row.id == null` 不成立时（该守卫命中则直接 return，不发生跳转） → goVoteResult(row) 以 {path: '/project/finalCommentVote', query: {id: this.declarationId, nodeId: this.nodeId, historyId: String(row.id)}} 执行 $router.push，跳转 project__finalCommentVote（/project/finalCommentVote）查看该次评审的表决结果；historyId 显式转成字符串。 → 结果：进入表决历史页并按 historyId 展示对应表决结果；行数据缺 id 时点击无任何反应。 （`src/views/project/declaration/commentHistory.vue#L165-L177`）

### 替换某次评审的会议纪要附件（`flow_replace_meeting_file`）
- **触发入口**：`替换会议附件` / `:http-request="(options) => uploadHistoryFile(options, row)"（外层 el-upload 的 before-upload 为 beforeUploadFileMixin）`（`src/views/project/declaration/commentHistory.vue#L27-L35`）
- **前置条件**：文件扩展名必须命中 beforeUploadFileMixin 的 fileExtMapMixin 白名单，否则提示「抱歉，暂不支持该文件类型的上传！」并阻止上传；文件选择器限定 accept=".doc,.docx,.pdf,.xls,.xlsx,.ppt,.pptx"
  1. 条件：无条件（el-upload 选中文件并通过 before-upload 校验后） → uploadHistoryFile({file, onSuccess}, row) 先执行 cosUploadFileObj({filePath: file, typeName: 'declaration', type: 'meeting'}) 把会议附件上传到 COS，成功回调里拿到返回值作为新的 fileUrl。 → 结果：得到 COS 文件地址；上传失败走 catch 分支提示「上传失败」，不产生后续绑定。 （`src/views/project/declaration/commentHistory.vue#L63`, `src/views/project/declaration/commentHistory.vue#L180-L185`, `src/views/project/declaration/commentHistory.vue#L208-L211`）
  2. 条件：仅在 COS 上传成功的 then 回调内 → 以 {id: row.id, shId: this.$getShId(), declarationId: this.declarationId, fileUrl: res} 调用 updateCommentHistory 请求 POST /admin/declaration/updateCommentHistory，把新附件绑定到该条评审历史。（`callId`: project__commentHistory__c004__updateCommentHistory） → 结果：errno 非 0 时提示 `updateRes.errmsg || '更新会议附件失败'` 并 return；成功时提示「上传成功」、调用 onSuccess(res) 并继续刷新列表。 （`src/views/project/declaration/commentHistory.vue#L186-L200`）
  3. 条件：仅在 updateCommentHistory 返回 errno === 0 时 → 调用 this.getList() 重新请求 GET /admin/declaration/getCommentHistoryList（page / size 不变）刷新「会议纪要附件」列。（`callId`: project__commentHistory__c003__getCommentHistoryList） → 结果：列表回显新的附件地址；旧版 32 位十六进制 `_meeting` 文件名由 getFileNameFromUrl 兜底显示为「会议纪要 + 扩展名」。 （`src/views/project/declaration/commentHistory.vue#L200-L203`, `src/views/project/declaration/commentHistory.vue#L215-L226`）

### 翻页或调整每页条数重新加载评审历史（`flow_paginate`）
- **触发入口**：`分页器（total / sizes / prev / pager / next）` / `@size-change="getList" 与 @current-change="getList"`（`src/views/project/declaration/commentHistory.vue#L49-L50`）
- **前置条件**：分页器仅在 `v-if="total > 0"` 成立时渲染，空列表无分页入口
  1. 条件：无条件 → 切换每页条数（:page-size.sync="size"）或翻页（:current-page.sync="page"）都直接调用 getList()；本页代码没有把 page 重置为 1 的逻辑，请求参数直接取当前 page=this.page、size=this.size，其余参数与首屏一致。（`callId`: project__commentHistory__c003__getCommentHistoryList） → 结果：按新分页参数重新拉取评审历史并刷新 total；可选条数由全局混入 commonMixins 的 pageSizeArrayMixin 提供，值为 [10, 20, 50, 100]。 （`src/views/project/declaration/commentHistory.vue#L40-L51`, `src/common/mixins/commonMixins.js#L9`, `src/main.js#L63`）

### 在新标签页打开会议纪要附件（`flow_open_attachment`）
- **触发入口**：`会议纪要附件（{{ getFileNameFromUrl(row.fileUrl) }}）` / `<a :href="row.fileUrl | cos" target="_blank">（无 @click 事件）`（`src/views/project/declaration/commentHistory.vue#L16-L18`）
- **前置条件**：仅在 `v-if="row.fileUrl"` 为真时渲染可点击链接，否则该列显示「暂无附件」
  1. 条件：仅在 row.fileUrl 有值时 → 附件名链接把 row.fileUrl 交给 `| cos` 过滤器处理（本页混入的 src/common/mixin.js 只注册了 cosW 过滤器，cos 未被注册，Vue 解析失败时按 identity 兜底，故实际使用的仍是 row.fileUrl 原值），随后以 target="_blank" 在新标签页打开该文件；展示名由 getFileNameFromUrl 取 URL 末段并 decodeURIComponent 得到。 → 结果：新标签页直接打开会议纪要附件；无附件时该列只是灰色「暂无附件」文案，不可点击。 （`src/views/project/declaration/commentHistory.vue#L14-L21`, `src/views/project/declaration/commentHistory.vue#L215-L231`, `src/common/mixin.js#L293-L302`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack()"`（`src/views/project/declaration/commentHistory.vue#L7`）
  1. 条件：无条件 → returnBack() 执行 this.$router.go(-1) 回退浏览器历史，返回进入本页之前的页面（本路由 keepAlive=false，返回后页面状态不保留）。 → 结果：回到上一页；若本页是直接打开的首个历史记录，go(-1) 无历史可退则停留在原页。 （`src/views/project/declaration/commentHistory.vue#L7`, `src/views/project/declaration/commentHistory.vue#L233-L236`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__commentHistory__c001__getDeclarationDetail` | 初始化/加载 | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | - | `src/views/project/declaration/commentHistory.vue#L102` |
| `project__commentHistory__c002__getDeclarationNodesByTemplateId` | 初始化/加载 | `GET /admin/declaration/process/getNodesByTemplateId` | `0d6bc862c88c54e0ff2d821d9f5c7ffb67f7adec3f161c2264a123cb883e4152` | if (res.errno !== 0) return this.$message.warning(res.errmsg); ; if (res.processTemplateId) | `src/views/project/declaration/commentHistory.vue#L117` |
| `project__commentHistory__c003__getCommentHistoryList` | 初始化/加载 | `GET /admin/declaration/getCommentHistoryList` | `79e2e9361ca7fee956597cb6c14d4f4dae0ea5ef97c2e9eff0a844d9e66f106e` | - | `src/views/project/declaration/commentHistory.vue#L136` |
| `project__commentHistory__c004__updateCommentHistory` | uploadHistoryFile | `POST /admin/declaration/updateCommentHistory` | `10644382b24f1cb9e71a5d36c2bc6b75d1569e203ac51d4773dc2b11a7385edb` | - | `src/views/project/declaration/commentHistory.vue#L194` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__commentHistory__c001__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/commentHistory.vue#L111` |
| `project__commentHistory__c001__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/commentHistory.vue#L114` |
| `project__commentHistory__c003__getCommentHistoryList` | `data.list` | `list` | 是 | - | `src/views/project/declaration/commentHistory.vue#L142` |
| `project__commentHistory__c003__getCommentHistoryList` | `data.total` | `total` | 是 | - | `src/views/project/declaration/commentHistory.vue#L143` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `project__finalCommentManagement`（参数：id, nodeId, historyId, eventName，`src/views/project/declaration/commentHistory.vue#L154-L162`）
  - `push` → `project__finalCommentVote`（参数：id, nodeId, historyId，`src/views/project/declaration/commentHistory.vue#L169-L176`）
  - `go` → `-1`（参数：无，`src/views/project/declaration/commentHistory.vue#L235`）

## 七、副作用与异常边界

- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj`：「替换会议附件」先把所选文件以 typeName: 'declaration'、type: 'meeting' 上传到 COS，再用返回地址调用 updateCommentHistory 绑定到该条评审历史。（`src/views/project/declaration/commentHistory.vue#L63`, `src/views/project/declaration/commentHistory.vue#L180-L185`）
- **[api_mutation]** `POST /admin/declaration/updateCommentHistory`：以 {id, shId, declarationId, fileUrl} 提交会议附件替换，成功后刷新 GET /admin/declaration/getCommentHistoryList。（`src/views/project/declaration/commentHistory.vue#L186-L203`）
- **[route_navigation]** `/project/finalCommentManagement（project__finalCommentManagement）`：「评审结果」列执行 $router.push，携带 id / nodeId / historyId / eventName 跳转综评管理页的历史结果视图。（`src/views/project/declaration/commentHistory.vue#L152-L163`）
- **[route_navigation]** `/project/finalCommentVote（project__finalCommentVote）`：「投票结果」列执行 $router.push，携带 id / nodeId / historyId 跳转表决历史页。（`src/views/project/declaration/commentHistory.vue#L165-L177`）
- **[route_navigation]** `router.go(-1)（返回上一页）`：「返 回」按钮调用 returnBack() 执行浏览器历史回退。（`src/views/project/declaration/commentHistory.vue#L7`, `src/views/project/declaration/commentHistory.vue#L233-L236`）

- **边界/异常**：URL 上缺少 id 或 nodeId（`if (id && nodeId)` 不成立） → created 内不再调用 getDetail / getList，页面标题只剩前缀、表格为空、分页器因 total=0 不渲染，全程无接口请求也无错误提示。（`src/views/project/declaration/commentHistory.vue#L88-L97`, `src/views/project/declaration/commentHistory.vue#L40-L41`）
- **边界/异常**：/admin/declaration/detail 返回 errno !== 0 → 提示 res.errmsg 后 getDetail 提前 return，不回填 declaration、也不请求终评节点列表；但 created 仍继续执行 this.getList()，评审历史列表照常请求。若该请求在请求层 reject（网络异常或 HTTP 错误，由全局 axios 拦截器统一处理），getDetail 内无 try/catch，created 的 await 抛出，getList 不会执行、表格为空，该 rejection 未被本页捕获。（`src/views/project/declaration/commentHistory.vue#L102-L104`, `src/views/project/declaration/commentHistory.vue#L94-L96`, `src/views/project/declaration/commentHistory.vue#L101-L122`）
- **边界/异常**：详情未返回 processTemplateId，或节点列表接口返回 errno !== 0、返回体不是数组、未命中当前 nodeId → 跳过节点查询或 nodeInfo 停留为 null，顶部标题仅显示「申报主题标题: 」，后续 getList 仍照常发起、列表与附件功能不受影响。但若 getDeclarationNodesByTemplateId 在请求层 reject（网络异常或 HTTP 错误），getDetail 内没有 try/catch，created 的 await 抛出，getList 不会执行（表格为空），该 rejection 未被页面捕获。（`src/views/project/declaration/commentHistory.vue#L110-L121`, `src/views/project/declaration/commentHistory.vue#L5`, `src/views/project/declaration/commentHistory.vue#L93-L96`）
- **边界/异常**：/admin/declaration/getCommentHistoryList 返回 errno !== 0 或请求抛异常 → 分别提示 res.errmsg || '获取评审历史失败' 与「获取评审历史失败」，列表保持上一次数据，finally 复位 tableLoading 结束 loading 态。（`src/views/project/declaration/commentHistory.vue#L137-L149`）
- **边界/异常**：COS 上传失败，或上传成功但 updateCommentHistory 返回 errno !== 0 → 上传失败提示「上传失败」并结束流程；绑定失败提示 updateRes.errmsg || '更新会议附件失败' 后直接 return，不提示成功、不调用 onSuccess、也不刷新列表。（`src/views/project/declaration/commentHistory.vue#L195-L211`）
- **边界/异常**：所选附件扩展名不在 fileExtMapMixin 白名单内 → beforeUploadFileMixin 提示「抱歉，暂不支持该文件类型的上传！」并返回 false，el-upload 不触发自定义 http-request，因此不会产生 COS 文件与更新请求。（`src/common/mixin.js#L471-L479`）
- **边界/异常**：历史数据的 fileUrl 末段是 32 位十六进制加 `_meeting` 的旧版 COS 文件名 → getFileNameFromUrl 无法还原原始文件名，退化为「会议纪要 + 原扩展名」；解析抛异常时再退化为 URL 最后一段或「查看附件」。（`src/views/project/declaration/commentHistory.vue#L215-L231`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：getDetail 用 `for (const resKey in res) this.$set(this.declaration, resKey, res[resKey])` 把 /admin/declaration/detail 的返回体字段全量回填到 declaration，页面实际展示的字段集合随后端返回动态变化，未在本页固定声明。（`src/views/project/declaration/commentHistory.vue#L106-L108`）
- **[other]**（`refId=None`）：模板使用的 `| cos` 过滤器在 src 内未找到注册（本页混入的 src/common/mixin.js 只注册了 cosW），按 Vue 的 identity 兜底行为，附件链接实际仍使用 row.fileUrl 原值；COS 上传本身的桶与签名细节封装在 src/api/cos.js#cosUploadFileObj 内，未在本页展开。（`src/views/project/declaration/commentHistory.vue#L16-L18`, `src/common/mixin.js#L293-L302`, `src/views/project/declaration/commentHistory.vue#L180-L185`）
