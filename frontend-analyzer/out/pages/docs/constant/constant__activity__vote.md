# `/activity/vote` — vote

- **`pageId`**：`constant__activity__vote` · **菜单域**：`constant` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/activityLive/vote.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L219-L227`

## 一、页面概览

「议事表决」页（/activity/vote）是活动现场大屏的表决看板：默认以列表展示本次活动的全部现场表决事项（序号/表决事项/赞成/反对/弃权/最终结果/计票），点击某行「计票」列的按钮进入该表决项的详情态，用三条 el-progress 实时展示赞成/反对/弃权占比，并由主持人点击「通过」或「不通过」把结果提交后不可修改。菜单层不可见（父级 /activity 在 constantRouterMap 中声明 meta: {hidden: true}），但不在白名单内、需登录，登录后可直接通过 URL 打开。本页组件在 created / mounted 阶段不发请求——首屏列表由 keep-alive 的 activated 钩子触发（首次挂载即触发一次）：activated 先把 /admin/activity/live/voteList 拉成列表；点击「计票」列按钮进入详情时按 proceedStatus 决定是否先 POST /admin/vote/updateProceed 把表决置为「表决中」，再 GET /admin/vote/statVote 取票数，并对未出结果的表决项启动 3 秒轮询 /admin/activityLive/getDataByType 增量计票；最终结果由 POST /admin/vote/{voteId}/submitResult 提交。

## 二、四层权限与入口约束

- **访问入口**：活动详情页右上角「LIVE现场」按钮（src/views/activity/activityList/chamberActivityLive.vue#L35、#L76-L84）先 setActivityId(this.id)，再用 openWin(href)（href = this.$router.resolve({path: '/activity'}).href，以 target=_blank 打开新标签页）打开大屏，/activity 默认重定向到 /activity/sign；在大屏右侧导航点击「表决」图标触发 activityType('vote')（src/views/activityLive/index.vue#L33-L37）把路由切到 /activity/vote。投票二维码由父级布局在 v-if="$route.name === 'vote' && isShowPage" 时渲染（data-text="扫码表决"），本页只负责计票与大屏结果展示。
- **URL 参数**：本路由不读取 route.query / route.params（queryParamsRead、routeParamsRead 均为空）；activityId 在模块级由 getActivityId() 从 localStorage 读取，shId 由全局 $getShId()（= getShId）在每次请求时读取，voteId 来自列表行数据 row.voteId 而非路由参数

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`False`（路径：`None`） · 静态隐藏：`False`
- 父级 /activity 在 constantRouterMap 中声明 meta: {hidden: true} 且 redirect 到 /activity/sign（src/router/index.js#L183-L191），所以「活动现场」分组及其子路由 /activity/sign、/activity/raffle、/activity/raffleing、/activity/vote、/activity/winList、/activity/message 在左侧导航中固定不展示；本页记录自身未声明 hidden，也无 meta.adminPerm
- permission.js 的 getAddRoute 只对 asyncRouterMap 动态路由按后端 res.path 重算 meta.hidden（src/permission.js#L100 传入 asyncRouterMap、#L31-L53 逐层计算），constantRouterMap 静态路由不参与该重算，故本页的菜单可见性与后端菜单数据无关

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- requiresLogin = true 且本路由不在 whiteList 名单（名单仅 /printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内：permission.js 的 beforeEach 在 localStorage 缺 shId / adminId / Authorization 时把访问重定向到 /login（src/permission.js#L135、#L158-L168）
- 登录后 loadChamberRoutes 用 router.addRoutes 全量注册动态路由，beforeEach 在登录态就绪后只按 to.matched 上的 meta.adminPerm 拦截地址栏直达（本页无 meta.adminPerm，非超管也可直接访问），不依据后端菜单路径做直达拦截；proRouter 物理裁剪只在 productId 为 0 时作用于动态路由，不影响本页

### 2.3 页内控件门控（`uiElementGuards`）
- 列表态与详情态互斥：<div v-if="!nowVoteObj.id"> 渲染全量表决列表，<template v-else> 渲染当前表决项详情（src/views/activityLive/vote.vue#L15、#L66）
- 两级表格都带 v-if="loading"：loading 初值 false，只有 voteList 接口成功后才置 true，因此首次进入表格是延迟出现的（src/views/activityLive/vote.vue#L21、#L74、#L177、#L284）
- 列表「计票」列按钮文案由 getProceedStatusText(row) 决定：proceedStatus === 2 →「详情」、=== 1 →「表决中」、其余 →「开始」，按钮 class 由 getButtonClass(row) 在 detail-btn / voting-btn / start-btn 间切换（src/views/activityLive/vote.vue#L49-L61、#L381-L395）
- 详情态操作区：v-if="status !== 2 && status !== -1" 时展示「通过」「不通过」两个按钮，否则展示只读结论 span（status === 2 →「通过」，否则「不通过」）（src/views/activityLive/vote.vue#L137-L155）
- 详情态表格「计票」列按钮文案为 row.proceedStatus === 1 ? '表决中' : '返回列表'，点击 outNowDetail() 退出当前表决（src/views/activityLive/vote.vue#L85-L96）
- 结果标签由 getStatusText 取值：status === -1 →「未通过」、=== 2 →「已通过」、其余 →「待定」，class 对应 reject / pass / pending（src/views/activityLive/vote.vue#L42-L48、#L369-L379）
- 三条 el-progress 的 percentage 受分母保护：realCount ? Math.round(passCount/realCount*100) : 0（反对、弃权同理），realCount 为 0 时比例强制 0（src/views/activityLive/vote.vue#L104-L131）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 条接口均命中 xhy-api 后端契约，受 org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 请求拦截器统一注入 Authorization: Bearer 与 X-CONSOLE-VERSION，并由 handleCommonParams 自动补 shId / branchId、按 MD5 生成 sign 与 signTimeStamp 加签。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 只有一句 console.log("create")，mounted 为空实现——本页首屏不在 created / mounted 阶段发起任何请求，仅有 created 的一条控制台日志。；结果：无数据副作用；首屏数据全部延后到 activated 钩子发起。 （证据：`src/views/activityLive/vote.vue#L212-L217`）
2. **[activated]** 条件：无条件（父级布局 <keep-alive exclude="winList,raffleing,raffle,message"> 未排除 vote，本页首次挂载即触发 activated，之后每次重新激活再触发一次） → activated 先执行 if (this.voteId) this.pollingMethod(this.getVoteData)——首次进入时 voteId 尚未赋值，因此不启动计票轮询；随后调用 this.getList()：activityVoteList({ shId: this.$getShId(), activityId })（src/api/resolve.js#activityVoteList → GET /admin/activity/live/voteList）；最后按 window.innerWidth / 1920 计算 this.scaleNum。（覆盖 `callId`: constant__activity__vote__c002__activityVoteList）；结果：res.errno === 0 时 this.list = res.data || [] 并置 this.loading = true，v-if="loading" 的列表表格随之渲染出全部现场表决行；errno !== 0 时只 warning(res.errmsg)，loading 保持 false、首次进入时表格不出现（之后某次 getList 成功仍会置 true 并渲染）。scaleNum 计算后未被模板或样式引用。 （证据：`src/views/activityLive/index.vue#L9-L11`, `src/views/activityLive/vote.vue#L277-L286`, `src/views/activityLive/vote.vue#L399-L407`, `src/views/activityLive/vote.vue#L16-L22`）

## 四、用户核心交互流

### 进入某个表决项详情并开始计票（含首次「开始」置为表决中）（`flow_open_vote_detail`）
- **触发入口**：`列表「计票」列的按钮（文案 getProceedStatusText(row)：详情 / 表决中 / 开始）` / `@click="showDetail(row)"`（`src/views/activityLive/vote.vue#L49-L61`）
- **前置条件**：列表已加载：loading === true 且 nowVoteObj.id 为空（列表态 v-if="!nowVoteObj.id"）；按钮文案随行状态变化：proceedStatus === 2 显示「详情」、=== 1 显示「表决中」、其余（0/未发送）显示「开始」
  1. 条件：无条件（先把计数清零） → showDetail(row) 首先把 this.dropCount / passCount / rejectCount / realCount 全部置 0，避免上一个表决项的票数残留。 → 结果：详情态三条进度条与统计先归零，等待接口回填。 （`src/views/activityLive/vote.vue#L298-L302`）
  2. 条件：仅在 row.proceedStatus === 0 时 → await updateProceed({ shId: this.$getShId(), id: row.id })（src/api/resolve.js#updateProceed → POST /admin/vote/updateProceed），把该现场表决从「未发送」推入「表决中」；res.errno !== 0 时 warning(res.errmsg) 并 return，中断后续所有步骤（不进入详情态）；成功后本地 proceedStatus = 1。（`callId`: constant__activity__vote__c003__updateProceed） → 结果：该表决项在后端被置为表决中（现场开始投票），前端本地 proceedStatus 同步为 1；接口失败则停留在列表页。 （`src/views/activityLive/vote.vue#L309-L314`）
  3. 条件：无条件 → 把 this.title / this.voteId / this.status 写成该行的 title / voteId / status，并用 row 组装 this.nowVoteObj = { title, activityVoteId: row.id, id: row.id, voteId: row.voteId, status: row.status, proceedStatus, sortOrder }，再置 this.nowVoteList = [this.nowVoteObj]。 → 结果：nowVoteObj.id 变为真值，模板从列表态 v-if="!nowVoteObj.id" 切到详情态（标题显示「议事表决({{ nowVoteObj.title }})」，详情表格只渲染当前一行）。 （`src/views/activityLive/vote.vue#L316-L328`, `src/views/activityLive/vote.vue#L5-L10`, `src/views/activityLive/vote.vue#L66-L98`）
  4. 条件：无条件 → await getResolveRes({ shId: this.$getShId(), voteId: row.voteId })（src/api/resolve.js#getResolveRes → GET /admin/vote/statVote）；errno !== 0 时 warning(res.errmsg) 并 return；成功则把 res.data 的 dropCount / passCount / rejectCount / realCount 写入组件（缺失取 0）。（`callId`: constant__activity__vote__c004__getResolveRes） → 结果：详情态三条 el-progress 显示当前票数：赞成（passCount）、反对（rejectCount）、弃权（dropCount），百分比以 realCount 为分母（realCount 为 0 时为 0）。 （`src/views/activityLive/vote.vue#L331-L337`, `src/views/activityLive/vote.vue#L101-L133`）
  5. 条件：仅在 row.status !== -1 && row.status !== 2（该表决尚未出最终结果）时 → clearInterval(this.pollingTimer) 后调用 this.pollingMethod(this.getVoteData)：先立即执行一次 getVoteData()，再注册 setInterval(() => setTimeout(getVoteData, 0), 3000) 每 3 秒轮询。getVoteData 内部先判断 if (!this.voteId) return clearInterval(this.pollingTimer)，随后 GET /admin/activityLive/getDataByType（参数 shId、activityId、type: 3、voteId），errno !== 0 时 warning(res.errmsg)；成功则若 res.status === 2 || res.status === -1 调用 voteOver(res)，并在 socketObj.voteId 与当前 voteId 一致时刷新 dropCount / passCount / rejectCount / realCount。（`callId`: constant__activity__vote__c001__getDataByType） → 结果：详情态票数每 3 秒自动刷新；一旦后端把该表决置为已通过(2)/未通过(-1)，voteOver 会重新调用 getList 刷新列表，并在 vote.id 与当前 voteId 一致时把 this.status 更新为最终值，操作区自动切换为只读结论。 （`src/views/activityLive/vote.vue#L340-L343`, `src/views/activityLive/vote.vue#L221-L275`）

### 提交最终表决结果（通过 / 不通过，提交后不可修改）（`flow_submit_vote_result`）
- **触发入口**：`通过 / 不通过` / `@click="submitResolve(2)" / @click="submitResolve(-1)"（均带 v-prevent-re-click）`（`src/views/activityLive/vote.vue#L137-L150`）
- **前置条件**：仅在 status !== 2 && status !== -1 时渲染——已出结果的表决只显示只读结论，不出现这两个按钮；已进入详情态（nowVoteObj 已由 showDetail 装配，voteId 非空）；两个按钮都带 v-prevent-re-click 指令，点击后按钮禁用 1000ms，防止重复提交
  1. 条件：仅在 this.voteId 为真且用户在 $confirm 中点「确定」时 → submitResolve(status) 先执行 if (!this.voteId) return；再 await this.$confirm(`您确定要将该表决提交为【${status === 2 ? '通过' : '未通过'}】吗？确定后不可修改，请谨慎操作！`, '提示', { type: 'warning', center: true })——取消则 Promise reject、后续代码不执行，不发任何请求（源码未 try/catch，控制台会出现未处理的 Promise 拒绝）。 → 结果：二次确认弹窗；取消即终止流程，表决状态不变。 （`src/views/activityLive/vote.vue#L347-L352`）
  2. 条件：无条件（确认后） → await submitResult({ activityVoteId: this.nowVoteObj.activityVoteId, status }, this.voteId)（src/api/resolve.js#submitResult → POST /admin/vote/{voteId}/submitResult，路径里的 id 是 row.voteId，请求体里的 activityVoteId 是现场表决关联 ID）；随后按 res.errno 用 $message.success / $message.warning 提示 res.errmsg。（`callId`: constant__activity__vote__c005__submitResult） → 结果：res.errno === 0 时：调用 getList() 刷新列表、this.status = status、nowVoteObj.proceedStatus = 2，并同步 nowVoteList[0].status / .proceedStatus——操作区的「通过/不通过」按钮被 v-if="status !== 2 && status !== -1" 收起，改为只读结论「通过」或「不通过」。 （`src/views/activityLive/vote.vue#L354-L365`, `src/views/activityLive/vote.vue#L151-L155`）

### 返回表决列表（退出当前选中的表决项）（`flow_back_to_list`）
- **触发入口**：`详情态表格「计票」列按钮（文案 row.proceedStatus === 1 ? '表决中' : '返回列表'）` / `@click="outNowDetail()"`（`src/views/activityLive/vote.vue#L85-L96`）
- **前置条件**：当前处于详情态（nowVoteObj.id 为真值），否则该按钮不渲染
  1. 条件：无条件 → outNowDetail() 依次清空 this.title、this.voteId、this.status、this.nowVoteObj = {}、this.nowVoteList = []，然后调用 this.getList() 重新拉取 /admin/activity/live/voteList。 → 结果：nowVoteObj.id 变空，模板切回全量列表态并刷新各行票数与状态；outNowDetail 本身不 clearInterval，但 voteId 已置空，下一次 3 秒轮询进入 getVoteData 时会被 if (!this.voteId) return clearInterval(this.pollingTimer) 停掉定时器。 （`src/views/activityLive/vote.vue#L289-L296`, `src/views/activityLive/vote.vue#L241-L241`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `constant__activity__vote__c001__getDataByType` | getVoteData | `GET /admin/activityLive/getDataByType` | `815172ec15d2c83de144cc0fd2f5b96b00ccd07768de67185ff9a7ec7f221682` | - | `src/views/activityLive/vote.vue#L242-L247` |
| `constant__activity__vote__c002__activityVoteList` | 初始化/加载 | `GET /admin/activity/live/voteList` | `f077611b5260858f269c438ac9894557a175d79e88c142cc6cc4fc6d965f5b10` | - | `src/views/activityLive/vote.vue#L278-L281` |
| `constant__activity__vote__c003__updateProceed` | {{ getProceedStatusText(row) }} | `POST /admin/vote/updateProceed` | `c181a14faea81e2493e2b2c6130b3db8fd2a2ecea05d6eb3258f31ae9fb89b5b` | if (row.proceedStatus === 0) | `src/views/activityLive/vote.vue#L311` |
| `constant__activity__vote__c004__getResolveRes` | {{ getProceedStatusText(row) }} | `GET /admin/vote/statVote` | `e582785bc7c7b347141d2e6451375ef013defc6de0f38de1ab57f170cd7f7c45` | - | `src/views/activityLive/vote.vue#L331` |
| `constant__activity__vote__c005__submitResult` | 通过 | `POST /admin/vote/{*}/submitResult` | `86f21905fd00e91abae16c1ff7346607f266a8d50db8f064021faa51d5705f49` | if (!this.voteId) return; | `src/views/activityLive/vote.vue#L354-L357` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `constant__activity__vote__c001__getDataByType` | `data.status` | `status` | 是 | - | `src/views/activityLive/vote.vue#L253` |
| `constant__activity__vote__c004__getResolveRes` | `data.dropCount` | `dropCount` | 是 | - | `src/views/activityLive/vote.vue#L334` |
| `constant__activity__vote__c004__getResolveRes` | `data.passCount` | `passCount` | 是 | - | `src/views/activityLive/vote.vue#L335` |
| `constant__activity__vote__c004__getResolveRes` | `data.rejectCount` | `rejectCount` | 是 | - | `src/views/activityLive/vote.vue#L336` |
| `constant__activity__vote__c004__getResolveRes` | `data.realCount` | `realCount` | 是 | - | `src/views/activityLive/vote.vue#L337` |

## 六、共享组件与跨页跳转


## 七、副作用与异常边界

- **[timer_poll]** `Timer:setInterval(3000ms) getVoteData`：进入未出结果的表决项详情时由 pollingMethod 注册 3 秒轮询（外层 setInterval 3000ms + 内层 setTimeout 0），每轮请求 /admin/activityLive/getDataByType 刷新票数；注册前与 deactivated / beforeDestroy 时都会 clearInterval(this.pollingTimer)。（`src/views/activityLive/vote.vue#L221-L236`, `src/views/activityLive/vote.vue#L340-L343`, `src/views/activityLive/vote.vue#L409-L417`）
- **[api_mutation]** `/admin/vote/updateProceed`：proceedStatus === 0 的表决项在首次进入详情时被推入「表决中」状态（POST /vote/updateProceed，参数 shId + id），属于现场表决的启动动作。（`src/views/activityLive/vote.vue#L309-L314`, `src/api/resolve.js#L72-L74`）
- **[api_mutation]** `/admin/vote/{*}/submitResult`：提交最终表决结果（通过 2 / 不通过 -1），二次确认提示明确「确定后不可修改」，是页面唯一的不可逆写操作。（`src/views/activityLive/vote.vue#L347-L365`, `src/api/resolve.js#L82-L84`）
- **[other]** `keep-alive deactivated / beforeDestroy`：大屏切到其它活动页时 deactivated 执行 clearInterval(this.pollingTimer) 暂停计票轮询；组件销毁时 beforeDestroy 再清一次定时器并置 null，避免重复轮询。（`src/views/activityLive/vote.vue#L409-L417`, `src/views/activityLive/index.vue#L9-L11`）

- **边界/异常**：/admin/activity/live/voteList 返回 errno !== 0（活动未配置现场表决等） → 只提示 warning(res.errmsg)；由于 loading 仍是初值 false，v-if="loading" 的两级表格都不会渲染，页面停留在仅有标题的空白状态。（`src/views/activityLive/vote.vue#L277-L286`, `src/views/activityLive/vote.vue#L177-L177`）
- **边界/异常**：首次「开始」时 /admin/vote/updateProceed 返回 errno !== 0 → warning(res.errmsg) 后 return，后续的 nowVoteObj 装配、statVote 请求与轮询全部不执行——页面停留在列表态，不会进入详情。（`src/views/activityLive/vote.vue#L310-L314`）
- **边界/异常**：/admin/vote/statVote 返回 errno !== 0 → warning(res.errmsg) 后 return：此时已进入详情态但票数保持 showDetail 开头清零的 0，进度条全部显示 0 票（0%）；且该 return 发生在 pollingMethod 之前，本次不会启动 3 秒轮询。（`src/views/activityLive/vote.vue#L331-L337`）
- **边界/异常**：轮询拿到的数据不属于当前表决项：socketObj.voteId 为空或与 this.voteId 不相等 → if (!socketObj.voteId || socketObj.voteId !== this.voteId) return：直接丢弃该包，不更新任何计数（防止大屏切项瞬间的数据串台）。（`src/views/activityLive/vote.vue#L257-L266`）
- **边界/异常**：轮询返回 status === 2 || status === -1（后端判定表决已结束） → voteOver(res) 会重新调用 getList() 刷新列表；若返回的 vote.id 与当前 voteId 一致，则把 this.status 写成最终值，详情态操作区自动从「通过/不通过」切换为只读结论，轮询仍在继续（提交路径同样不会 clearInterval）。（`src/views/activityLive/vote.vue#L253-L255`, `src/views/activityLive/vote.vue#L270-L275`）
- **边界/异常**：已出结果（status === 2 或 -1）的表决项再次被打开 → 详情态 showDetail 中 if (row.status !== -1 && row.status !== 2) 不成立，因此不启动轮询，只做一次 statVote 取票数；操作区只读，不允许二次提交。（`src/views/activityLive/vote.vue#L340-L343`, `src/views/activityLive/vote.vue#L137-L155`）
- **边界/异常**：getVoteData 请求抛异常（断网/超时/HTTP 非 2xx） → catch (e) {} 只吞掉该次 rejection（源码不再额外提示）；axios 响应拦截器在 reject 前已统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」（401/556 走登录过期流程、COS 404 静默），并非完全无提示。票数保持上一轮值，3 秒后继续轮询。（`src/views/activityLive/vote.vue#L267-L267`）
- **边界/异常**：updateProceed / statVote / voteList / submitResult 在网络层失败（断网、超时、HTTP 非 2xx） → 这些调用都以 await 或 .then 直接暴露 rejection（getList 无 catch，showDetail / submitResolve 是 async 且未 try/catch），失败会从对应方法抛出成为未处理的 Promise 拒绝；axios 响应拦截器已先统一提示连接失败。showDetail 中断在失败点：updateProceed 失败时仍停留在列表态，statVote 失败时已进入详情态但无票数且不启动轮询；submitResolve 失败则不更新本地状态（按钮仍在）。（`src/views/activityLive/vote.vue#L277-L286`, `src/views/activityLive/vote.vue#L309-L314`, `src/views/activityLive/vote.vue#L331-L337`, `src/views/activityLive/vote.vue#L347-L365`）
- **边界/异常**：源码中的残留/无效代码：updateResolveStatus 在 import 中被引入但其调用在 showDetail 内被注释；scaleNum 在 activated 中赋值却从未被模板或样式引用 → 二者均不产生任何效果——updateResolveStatus 不会额外改写表决状态（改状态只走 updateProceed 与 submitResult），scaleNum 属于无引用的赋值（死数据）。（`src/views/activityLive/vote.vue#L166-L166`, `src/views/activityLive/vote.vue#L304-L307`, `src/views/activityLive/vote.vue#L193-L193`, `src/views/activityLive/vote.vue#L405-L406`）

## 八、待核实项与不确定性

- **[runtime_dependent]**（`refId=None`）：本页首屏列表与「重新激活后的轮询重启」都挂在 activated 钩子上（created 只有一条 console.log、mounted 为空实现；首次进入详情时的轮询由 showDetail 启动，不由 activated 启动），属于 keep-alive 生命周期；能否触发取决于父级布局是否用 <keep-alive exclude="winList,raffleing,raffle,message"> 缓存 vote（当前未排除，首次挂载即触发一次）。（`src/views/activityLive/index.vue#L9-L11`, `src/views/activityLive/vote.vue#L212-L217`, `src/views/activityLive/vote.vue#L399-L407`）
- **[other]**（`refId=None`）：详情态票数的最终一致性依赖后端 /admin/activityLive/getDataByType 的 status 与计数字段（status / voteId / passTicketCount / rejectTicketCount / dropTicketCount / id），前端只做字段兜底取值与 voteId 比对，除 voteId 显式转字符串比较、voteOver 中 vote.status * 1 数值化之外不再做类型转换。（`src/views/activityLive/vote.vue#L250-L266`）
