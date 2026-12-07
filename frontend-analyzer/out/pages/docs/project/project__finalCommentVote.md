# `/project/finalCommentVote` — 项目评审 > 表决历史

- **`pageId`**：`project__finalCommentVote` · **菜单域**：`project` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/project/declaration/finalCommentVote.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L3531-L3539`

## 一、页面概览

「项目评审 -> 表决历史」页（/project/finalCommentVote）是等额表决与差额选举两类表决历史的合并清单页，顶部展示项目名称与当前评审流程节点名。页面在左侧菜单中的显隐由后端 res.path 动态重算决定，但不限制已登录用户通过 URL 直达，也无 meta.adminPerm 级别限制。进入后 created 先校验 query 必填参数，再串行请求 /admin/declaration/detail 与 /admin/declaration/process/getNodesByTemplateId，随后用 Promise.allSettled 并发请求 /admin/declaration/finalVote/historyList 与 /admin/declaration/projectElection/historyList 并合并倒序排序成表格。每行「查看结果」跳转到 project__finalCommentVoteResult（/project/finalCommentVoteResult）；未携带 historyId 且为等额表决的行可「删除」并通过 /admin/declaration/finalVote/deleteHistory 删除该表决历史。

## 二、四层权限与入口约束

- **访问入口**：由「项目评审 -> 综评管理」的「更多功能」下拉「投票评选」（或发起表决成功后自动跳转）进入，仅带 id / nodeId；也可由「评审历史」行内「投票结果」进入（带 historyId）、由「会审投票评选」的「投票历史」进入（带 scene=EXPERT_SIGN 与 expertGroupId）。已登录用户也可直接以 URL 访问 /project/finalCommentVote。
- **URL 参数**：id=申报（项目）ID，写入 this.declarationId，并作为 /admin/declaration/detail 的 id 参数（缺省则提示缺少路由参数并中止初始化）；nodeId=评审流程节点 ID，用于在 getNodesByTemplateId 返回的节点数组中定位 this.nodeInfo；historyId=表决历史批次 ID，写入 this.historyId；该值非空时页面不渲染「删除」按钮，并作为两条 historyList 接口的 historyId 参数（空值兜底为 0）；scene=业务场景，缺省 'FINAL_COMMENT'；当 scene === 'EXPERT_SIGN' 时 getNodesByTemplateId 的 nodeType 传 'expertSign'，否则传 'finalComment'；expertGroupId=专家分组 ID，缺省为 ''；仅差额选举接口透传，且值为空时该字段传 undefined

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/project/finalCommentVote`） · 静态隐藏：`True`
- 路由表为该路由声明了静态隐藏标记（meta.hidden: true，staticHidden），但未配置 meta.adminPerm，也不在 permission.js 硬编码隐藏覆盖名单内（hardcodedHiddenOverrides 为空）
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端菜单下发 /project/finalCommentVote 时左侧菜单显示，未下发时隐藏；该计算只影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin 为 true 且 isWhiteList 为 false，不在 whiteList 白名单内，登录态缺失时 beforeEach 会重定向至 /login
- 登录后动态路由全量 addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 判定，不依据后端菜单路径决定是否放行直达；本路由 adminPermGuardLevel 为 null、physicalRoutePruningGates 为空，因此菜单未下发时仍可凭 URL 直达本页

### 2.3 页内控件门控（`uiElementGuards`）
- 操作列「删除」按钮仅在 v-if="!historyId && row.voteType === 'EQUAL'" 成立时渲染，即当前路由未携带 historyId 且该行来自等额表决接口（voteType 被本页标记为 'EQUAL'）
- 顶部项目名取 declaration.title || ''；节点名仅在 getDetail 成功取到 res.processTemplateId 且 getNodesByTemplateId 结果中匹配到 nodeId 对应节点时，以 `· {{ nodeInfo.name }}` 追加显示（v-if="nodeInfo"）
- 「返回」按钮与每行「查看结果」按钮无可见性条件，始终渲染
- 「状态」列文字颜色按 row.statusText === '进行中' ? '#e6a23c' : '#909399' 着色，空值渲染为 '—'

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 5 条 xhy-declare-service 后端接口契约（/admin/declaration/detail、/admin/declaration/process/getNodesByTemplateId、/admin/declaration/finalVote/historyList、/admin/declaration/projectElection/historyList、/admin/declaration/finalVote/deleteHistory），均受 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId / branchId 并计算 MD5 签名。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 从 this.$route.query 解构 id / nodeId / historyId / scene / expertGroupId 并写入实例字段 declarationId、nodeId、historyId、scene（scene || 'FINAL_COMMENT'）、expertGroupId（expertGroupId || ''）。；结果：若 !this.declarationId || !this.nodeId 成立，则 $message.warning('缺少路由参数') 并 return，后续 getDetail 与 loadVoteHistory 全部不发；否则继续按源码顺序串行执行。 （证据：`src/views/project/declaration/finalCommentVote.vue#L74-L87`）
2. **[created]** 条件：仅在 declarationId 与 nodeId 均非空（created 未提前 return）时，作为 created 中第一个 await 发起 → getDetail() 调用 getDeclarationDetail({ id: this.declarationId }) 请求 GET /admin/declaration/detail；若 res.errno !== 0 直接 return 不合并数据，否则取 res.data || {} 并用 this.$set 逐键合入 this.declaration。（覆盖 `callId`: project__finalCommentVote__c001__getDeclarationDetail）；结果：得到申报项目基础信息（如 declaration.title）用于顶部标题，并据 res.processTemplateId 的真假决定是否继续拉取流程节点。 （证据：`src/views/project/declaration/finalCommentVote.vue#L90-L94`, `src/views/project/declaration/finalCommentVote.vue#L91`）
3. **[created]** 条件：仅在 res.errno === 0 且 res.processTemplateId 为真时（getDetail 内第二个 await，与上一步串行依赖） → 调用 getDeclarationNodesByTemplateId({ shId: this.$getShId(), templateId: res.processTemplateId, nodeType: this.scene === 'EXPERT_SIGN' ? 'expertSign' : 'finalComment' }) 请求 GET /admin/declaration/process/getNodesByTemplateId。（覆盖 `callId`: project__finalCommentVote__c002__getDeclarationNodesByTemplateId）；结果：nodesRes.errno === 0 && Array.isArray(nodesRes.data) 时用 String(n.id) === String(this.nodeId) 找出当前节点写入 this.nodeInfo，顶部标题追加节点名；否则 nodeInfo 保持 null。 （证据：`src/views/project/declaration/finalCommentVote.vue#L95-L105`, `src/views/project/declaration/finalCommentVote.vue#L101`）
4. **[created]** 条件：仅在 created 未提前 return 时，在 await this.getDetail() 之后串行发起（historyLoading 置 true 期间表格显示 loading） → loadVoteHistory() 先构造 baseParams = { shId: this.$getShId(), declareId: this.declarationId, historyId: this.historyId || 0, nodeId: this.nodeId }，再用 Promise.allSettled 同时发起 finalCommentVoteHistory(baseParams)（GET /admin/declaration/finalVote/historyList）与 projectElectionHistory({ ...baseParams, expertGroupId: this.expertGroupId || undefined })（GET /admin/declaration/projectElection/historyList）；两个请求按源码顺序同步发起、无 await 阻塞、异步并发完成。（覆盖 `callId`: project__finalCommentVote__c003__finalCommentVoteHistory, project__finalCommentVote__c004__projectElectionHistory）；结果：等额记录（errno === 0 且 data 为数组）逐条打上 voteType 'EQUAL'；差额记录打上 'DIFFERENCE' 并把 groupName 映射为 item.title || '差额选举'、voterGroupName 兜底 '—'、voteItemCount 取 item.candidateCount、statusText 缺省时用 differenceStatusText(item) 计算；二者合并后用 parseTime(b.createTime || b.startTime) - parseTime(a.createTime || a.startTime) 倒序排序写入 this.voteHistoryList，最后 historyLoading 复位为 false。 （证据：`src/views/project/declaration/finalCommentVote.vue#L108-L147`, `src/views/project/declaration/finalCommentVote.vue#L117-L123`, `src/views/project/declaration/finalCommentVote.vue#L139-L141`）

## 四、用户核心交互流

### 查看某条表决记录的结果（`flow_view_result`）
- **触发入口**：`查看结果` / `@click="viewResult(row)"`（`src/views/project/declaration/finalCommentVote.vue#L38`）
- **前置条件**：表格已渲染出至少一条记录（voteHistoryList 非空，即初始化两条 historyList 接口返回了数据）
  1. 条件：无条件 → viewResult(row) 执行 this.$router.push 跳到 /project/finalCommentVoteResult，并透传 query：id=this.declarationId、nodeId=this.nodeId、voteType=row.voteType（'EQUAL' 或 'DIFFERENCE'）、voteGroupId=row.voteGroupId、nodeVoteId=row.nodeVoteId、electionId=row.electionId、groupName=row.groupName、scene=this.scene、expertGroupId=this.expertGroupId。 → 结果：跳转到「表决结果」页 project__finalCommentVoteResult，由其按 query.voteType 分流到差额选举结果接口或等额表决结果接口。 （`src/views/project/declaration/finalCommentVote.vue#L38`, `src/views/project/declaration/finalCommentVote.vue#L161-L176`）

### 删除等额表决历史记录（`flow_delete_history`）
- **触发入口**：`删除` / `@click="confirmDelete(row)"`（`src/views/project/declaration/finalCommentVote.vue#L39`）
- **前置条件**：v-if="!historyId && row.voteType === 'EQUAL'"：当前路由未携带 historyId，且该行来自等额表决接口（voteType 为 'EQUAL'）；二次确认弹窗：$confirm('确定删除该表决记录吗？删除后表决数据将无法恢复。', '提示', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })，取消则流程中止
  1. 条件：仅在 $confirm 被确认（promise resolve）后 → 调用 finalCommentVoteDeleteHistory({ shId: this.$getShId(), voteGroupId: row.voteGroupId })，以表单方式 POST /admin/declaration/finalVote/deleteHistory。（`callId`: project__finalCommentVote__c005__finalCommentVoteDeleteHistory） → 结果：finalCommentVoteDeleteHistory 的返回值未校验 errno（await 后直接进入成功分支），因此只要请求未在网络/HTTP 层失败，就会 $message.success('删除成功') 并 await this.loadVoteHistory() 重新拉取两条 historyList 接口刷新表格（即再次覆盖 c003 与 c004 两个调用点）；即使后端返回 errno 非 0（HTTP 200）也会先误提示「删除成功」。 （`src/views/project/declaration/finalCommentVote.vue#L178-L190`, `src/views/project/declaration/finalCommentVote.vue#L185-L188`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/project/declaration/finalCommentVote.vue#L5`）
  1. 条件：无条件 → returnBack() 执行 this.$router.go(-1)，回退浏览器历史中的上一页（通常为进入本页的「综评管理」列表页）。 → 结果：路由后退一页，本页不发起任何后端请求。 （`src/views/project/declaration/finalCommentVote.vue#L199-L201`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `project__finalCommentVote__c001__getDeclarationDetail` | 初始化/加载 | `GET /admin/declaration/detail` | `c66bc9c8e6b0c75895319fb94cb842d7f65d7c742d515160b7439bd88ef37411` | - | `src/views/project/declaration/finalCommentVote.vue#L91` |
| `project__finalCommentVote__c002__getDeclarationNodesByTemplateId` | 初始化/加载 | `GET /admin/declaration/process/getNodesByTemplateId` | `0d6bc862c88c54e0ff2d821d9f5c7ffb67f7adec3f161c2264a123cb883e4152` | if (res.errno !== 0) return; ; if (res.processTemplateId) | `src/views/project/declaration/finalCommentVote.vue#L101` |
| `project__finalCommentVote__c003__finalCommentVoteHistory` | loadVoteHistory | `GET /admin/declaration/finalVote/historyList` | `c847cf9baf8c5351a372be20f36385ab379051ab4ed8763d058925f300cb576e` | - | `src/views/project/declaration/finalCommentVote.vue#L118` |
| `project__finalCommentVote__c004__projectElectionHistory` | loadVoteHistory | `GET /admin/declaration/projectElection/historyList` | `17f889624d56df5567b82c6862093f5e20390e23b6431e431a190042d294030c` | - | `src/views/project/declaration/finalCommentVote.vue#L119-L122` |
| `project__finalCommentVote__c005__finalCommentVoteDeleteHistory` | 删除 | `POST /admin/declaration/finalVote/deleteHistory` | `d7b26a92464a1588f6b052c227d0cd1543888baac6560b9170daa6158bc46d3d` | - | `src/views/project/declaration/finalCommentVote.vue#L185-L188` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `project__finalCommentVote__c001__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/finalCommentVote.vue#L95` |
| `project__finalCommentVote__c001__getDeclarationDetail` | `data.processTemplateId` | `processTemplateId` | 是 | - | `src/views/project/declaration/finalCommentVote.vue#L98` |

## 六、共享组件与跨页跳转

- **跨页跳转**：
  - `push` → `project__finalCommentVoteResult`（参数：id, nodeId, voteType, voteGroupId, nodeVoteId, electionId, groupName, scene, expertGroupId，`src/views/project/declaration/finalCommentVote.vue#L162-L175`）
  - `go` → `-1`（参数：无，`src/views/project/declaration/finalCommentVote.vue#L200`）

## 七、副作用与异常边界

- **[api_mutation]** `/admin/declaration/finalVote/deleteHistory`：「删除」二次确认后以 POST 提交 shId 与 voteGroupId，服务端删除该表决批次历史且确认文案明确「删除后表决数据将无法恢复」。（`src/views/project/declaration/finalCommentVote.vue#L185-L188`）
- **[route_navigation]** `project__finalCommentVoteResult`：点击行内「查看结果」push 到 /project/finalCommentVoteResult，携带 id、nodeId、voteType、voteGroupId、nodeVoteId、electionId、groupName、scene、expertGroupId 共 9 个 query。（`src/views/project/declaration/finalCommentVote.vue#L162-L175`）
- **[route_navigation]** `router.go(-1)`：点击「返回」执行 this.$router.go(-1) 回退到上一页。（`src/views/project/declaration/finalCommentVote.vue#L199-L201`）

- **边界/异常**：this.$route.query 缺少 id 或 nodeId → $message.warning('缺少路由参数') 并直接 return，getDetail 与 loadVoteHistory 均不发起，表格为空、顶部标题为空字符串。（`src/views/project/declaration/finalCommentVote.vue#L74-L84`）
- **边界/异常**：/admin/declaration/detail 返回 res.errno !== 0 → getDetail 内立即 return，既不合并 declaration 数据也不请求流程节点；created 仍继续执行 loadVoteHistory，表格数据照常按 id/nodeId 加载。（`src/views/project/declaration/finalCommentVote.vue#L91-L92`, `src/views/project/declaration/finalCommentVote.vue#L85-L86`）
- **边界/异常**：getDetail 或其中第二个 await getDeclarationNodesByTemplateId 在网络/HTTP 层抛错（未走到 errno 分支） → getDetail 与 created 均无 try/catch，created 中 await this.getDetail() 的 rejection 会中断 created，后续 await this.loadVoteHistory() 不再执行、表格保持为空；页面不额外提示（全局 axios 拦截器已先弹错误提示），该 rejection 会经 Vue 全局 errorHandler（src/watchError.js 的 app.config.errorHandler）上报异常日志。（`src/views/project/declaration/finalCommentVote.vue#L85-L86`, `src/views/project/declaration/finalCommentVote.vue#L90-L105`）
- **边界/异常**：/admin/declaration/detail 未返回 processTemplateId（假值） → 跳过 getNodesByTemplateId 调用，this.nodeInfo 保持 null，标题不追加节点名（v-if="nodeInfo" 不成立）。（`src/views/project/declaration/finalCommentVote.vue#L95`, `src/views/project/declaration/finalCommentVote.vue#L8`）
- **边界/异常**：两条 historyList 接口中任一条失败（业务 errno 非 0，或网络/HTTP 异常） → Promise.allSettled 本身不 reject：业务 errno 非 0 时该项仍为 fulfilled，对应列表因 errno === 0 不成立被记为 []，页面不弹提示；网络/HTTP 异常时该项为 rejected（全局 axios 拦截器已先弹「后台不能连接…」），页面同样按 {} → [] 处理。两种情况下另一类记录仍正常展示、合并排序不受影响。（`src/views/project/declaration/finalCommentVote.vue#L117-L129`）
- **边界/异常**：用户在删除二次确认弹窗点击「取消」（$confirm reject 且 e === 'cancel'） → 不发起 deleteHistory 请求、不弹错误提示，静默结束（catch 内以 e !== 'cancel' 判断才走失败分支；element-ui 2.15 默认 distinguishCancelAndClose=false，点「取消」、右上角 × 与遮罩层关闭都以 'cancel' reject）。（`src/views/project/declaration/finalCommentVote.vue#L180-L196`）
- **边界/异常**：deleteHistory 请求在网络/HTTP 层抛错（axios reject）且非 cancel → 全局 axios 响应拦截器先弹出错误提示（网络异常为「后台不能连接，请检查网络或联系协会易系统管理员」，401/556 为「登录过期，请重新登录！」）并 reject；catch 内 e !== 'cancel' 成立时再 console.error('删除表决历史失败:', e) 并 $message.error('删除失败')，不刷新表格，当前 voteHistoryList 保持删除前数据。注意 http.post 未走 resFn 解包、页面也未校验返回值 errno，故后端 errno 非 0（HTTP 200）不会进入该 catch，仍会提示「删除成功」并刷新列表。（`src/views/project/declaration/finalCommentVote.vue#L191-L196`, `src/api/project.js#L661-L663`）
- **边界/异常**：差额选举记录缺少 statusText 且 endTime 为空/为未来时间/为过去时间 → differenceStatusText 返回 '—'（无 endTime）；否则以 parseTime(row.endTime) > Date.now() 判定为「进行中」，反之为「已结束」，并据此决定状态列文字颜色。（`src/views/project/declaration/finalCommentVote.vue#L156-L159`, `src/views/project/declaration/finalCommentVote.vue#L28`）

## 八、待核实项与不确定性

- **[other]**（`refId=None`）：本页混入的 src/common/mixins/commonMixins.js 会在 components 中注册 memberDrawer / UserDrawer / DepartDrawer 并暴露 drawerOpen，但本页模板未声明任何抽屉标签、也未调用 drawerOpen，因此页面内不存在抽屉唤起副作用（globalDrawersInvoked 为空）。（`src/common/mixins/commonMixins.js#L13`, `src/views/project/declaration/finalCommentVote.vue#L59`）
- **[runtime_dependent]**（`refId=None`）：差额选举行的展示字段依赖后端返回结构：voteItemCount 直接取 item.candidateCount、voterGroupName 取 item.voterGroupName || '—'、状态文字取 item.statusText 或运行时按 endTime 与 Date.now() 计算，后端字段变化会直接改变表格呈现。（`src/views/project/declaration/finalCommentVote.vue#L129-L138`, `src/views/project/declaration/finalCommentVote.vue#L156-L159`）
