# `/org/offerVoteList` — 机构管理 > 任职投票评选

- **`pageId`**：`org__offerVoteList` · **菜单域**：`org` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/member/organization/offerVoteList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L980-L988`

## 一、页面概览

「任职投票评选」页（/org/offerVoteList）位于「机构管理 -> 任职投票评选」，按分支机构列出任职（等额表决）投票组，是本机构任职管理的二级子页。左侧菜单显隐由后端 res.path 匹配动态重算，但路由不因此拦截 URL 直达，缺登录态才会被重定向到 /login。首屏 created 先拉当前届数（GET /admin/organization/sessions）再拉投票组分页（GET /admin/memberOffer/vote/page），两者均未 await、异步并发完成；核心操作是「发起投票」（写操作：共享弹窗组件 vote-launch-dialog 校验后 POST /admin/memberOffer/vote/launch，成功后在同一弹窗结果区展示小程序码）、行内「二维码」（GET 读取小程序码）与「删除」（写操作）。跨页流转为「表决结果」push 到 /org/offerVoteResult、「返回」push 回 /org/offerManage。

## 二、四层权限与入口约束

- **访问入口**：由「机构管理 -> 任职管理」（/org/offerManage）页的 goVoteList() 携带 branchId、branchName 跳入本页；后端下发该菜单路径时左侧导航「机构管理」下也会出现「任职投票评选」入口，登录状态下也可直接通过 URL /org/offerVoteList 访问。
- **URL 参数**：branchId=分支机构 ID（created 内 this.$route.query.branchId 经 Number() 转换，非法值落 0）；branchName=分支机构名称（this.$route.query.branchName，缺省显示「分支机构」）

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/org/offerVoteList`） · 静态隐藏：`True`
- 路由静态声明 meta.title「任职投票评选」与 meta.hidden: true，但没有配置 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端返回该菜单路径时左侧菜单显示，未返回时隐藏；该重算只作用于左侧导航显隐，不影响动态路由注册

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）内，且 requiresLogin 为 true：缺少 shId、adminId 或 Authorization 时 beforeEach 直接 next({path: '/login'})
- 登录后 loadChamberRoutes 全量 addRoutes 注册异步路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截，本路由无 adminPerm、无 proRouter 物理裁剪，因此 beforeEach 不按 res.path 拦截 URL 直达

### 2.3 页内控件门控（`uiElementGuards`）
- 底部分页器仅在 total > 0 时渲染（v-if="total > 0"），页码变化触发 loadList 重新拉取
- 「投票方式」列固定渲染文案「等额表决」、「表决人」列固定渲染文案「不限定」，均为静态文案不读后端字段
- 状态列由 statusText(row) 计算：endTime 为空、解析失败或解析后晚于当前时间显示「进行中」（class status-processing），否则「已结束」（class status-ended）
- 发起投票弹窗内二维码结果区由组件 v-if="resultVisible" 控制，页面传 :result-visible="!!qrCode"，即只有发起成功且返回小程序码时表单被替换为二维码
- 独立「投票二维码」弹窗中的 <img> 与「下载二维码」按钮均受 v-if="qrCode" 控制，二维码为空时只剩说明文案与「关 闭」按钮

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：6 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 6 条 xhy-api 后端接口契约（/admin/organization/sessions、/admin/memberOffer/vote/page、/admin/memberOffer/candidate/list、/admin/memberOffer/vote/launch、/admin/memberOffer/vote/qrCode、/admin/memberOffer/vote/delete），全部受 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 的 Bearer Token 校验保护；全局 Axios 封装自动注入 shId / branchId 并附加 MD5 sign/signTimeStamp 与 X-CONSOLE-VERSION 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 内先用 Number(this.$route.query.branchId) || 0 写入 this.branchId，再用 this.$route.query.branchName || '分支机构' 写入 this.branchName，随后立刻调用 this.loadSessions()（源码此处未 await）。loadSessions 以 { shId: this.$getShId(), branchId } 调用 organizationSessions。（覆盖 `callId`: org__offerVoteList__c001__organizationSessions）；结果：从返回数组（res.data）中 find(item => item.current === true) 取当前届次写入 this.sessionNum（找不到则 null），仅用于「发起投票」弹窗的默认投票名称；organizationSessions 是未包 http.resFn 的 http.get，res.errno !== 0 时直接 return 不写 sessionNum（业务失败不会自动弹提示）；catch 内仅 console.error，网络/HTTP 异常另由 axios 响应拦截器弹全局错误提示。 （证据：`src/views/member/organization/offerVoteList.vue#L145-L150`, `src/views/member/organization/offerVoteList.vue#L182-L191`, `src/api/job.js#L120-L122`, `src/plugins/axios.js#L177-L195`）
2. **[created]** 条件：无条件（与上一步同处 created，未 await loadSessions 的返回，按源码顺序同步发起、无 await 阻塞、异步并发完成） → created 内紧接着调用 this.loadList()：先置 this.loading = true，再以 { shId, branchId, page: this.page, size: this.size }（初始 page=1、size=10）调用 offerVotePage。（覆盖 `callId`: org__offerVoteList__c002__offerVotePage）；结果：this.list = res.list || []、this.total = res.count || 0，投票组表格与分页器渲染；finally 中 this.loading = false 关闭 v-loading。offerVotePage 由 http.resFn 包装，业务失败（errno !== 0）时 resFn 先 ELEMENT.Message 弹后端 errmsg（type: warning）再 reject，catch 内仅 console.error，网络/HTTP 异常同样由 axios 响应拦截器统一弹提示。 （证据：`src/views/member/organization/offerVoteList.vue#L145-L150`, `src/views/member/organization/offerVoteList.vue#L193-L209`, `src/api/memberOffer.js#L183-L186`, `src/plugins/axios.js#L264-L285`, `src/plugins/axios.js#L177-L195`）

## 四、用户核心交互流

### 打开「发起投票」弹窗并统计待候选人数（`flow_open_launch_dialog`）
- **触发入口**：`发起投票` / `@click="openLaunch"`（`src/views/member/organization/offerVoteList.vue#L9`）
- **前置条件**：按钮无 v-if / v-show / :disabled 守卫，页面可见即可点击；不需要预先勾选行，候选人数由接口按 candidateStatus: 0 统计
  1. 条件：无条件 → openLaunch 先清空 this.qrCode、this.qrTitle，用 defaultGroupName() 重建 launchForm（模板拼装「机构名 + 第N届（sessionNum 为空则省略）+ 任职候选投票-yyyyMMdd」，并 .slice(0, 32) 截断；endTime 置空、handSigned false、noAbstain true、needVoteNote false、passLimitMin/passLimitMax 置空），再 await offerCandidateList({ shId, branchId, candidateStatus: 0, page: 1, size: 1 }) 取 res.count 写入 this.candidateCount（catch 中兜底为 0），最后 this.launchVisible = true 打开共享弹窗组件。（`callId`: org__offerVoteList__c003__offerCandidateList） → 结果：vote-launch-dialog 以 title「发起投票」、width 620px、:name-required="false"、:end-time-required="false"、:show-vote-type="false"、voter-text「不限定，扫码即可参与（无需设置名单）」打开，「#extra」插槽显示「本次将对该机构 {{ candidateCount }} 名待候选发起表决」。 （`src/views/member/organization/offerVoteList.vue#L220-L246`, `src/views/member/organization/offerVoteList.vue#L211-L218`, `src/views/member/organization/offerVoteList.vue#L51-L82`, `src/api/memberOffer.js#L139-L142`）

### 弹窗内确定并发起任职投票（返回小程序码）（`flow_submit_launch`）
- **触发入口**：`确定（弹窗底部主按钮，组件 handleSubmit 校验通过后抛出 submit 事件）` / `@submit="submitLaunch"`（`src/views/member/organization/offerVoteList.vue#L67`, `src/components/vote/VoteLaunchDialog.vue#L78-L86`）
- **前置条件**：vote-launch-dialog 内部 handleSubmit 校验通过：本页传 :name-required="false"、:end-time-required="false"、:show-vote-type="false"，故投票名称与截止时间非必填；赞成数区间两端均可留空（留空即该端不限制），填了须为正整数且最少不大于最多（组件 buildPassLimit 内提示「最少赞成数必须为正整数」「最多赞成数必须为正整数」「最少赞成数不能大于最多赞成数」）；this.launchLoading 为 false，否则 submitLaunch 首行直接 return；该判断属防御性兜底——确定按钮 :loading="launchLoading" 期间会被禁用、组件 handleSubmit 也先判 loading，正常交互下提交时该值必为 false；candidateCount 为 0，或 form.passLimitMin 满足 form.passLimitMin <= this.candidateCount（否则 $message.warning('最少赞成数不能大于候选人数') 直接返回，不发请求）
  1. 条件：仅在上述守卫全部通过时 → 置 this.launchLoading = true，以 { shId, branchId, groupName, endTime: form.endTime || '', handSigned, noAbstain, needVoteNote, passLimitMin, passLimitMax } 调用 launchOfferVote（POST /admin/memberOffer/vote/launch）；返回后取 (data && data.qrCode) || '' 写入 this.qrCode，this.qrTitle 取 form.groupName 或返回的 groupName，随后 this.page = 1 并调用 this.loadList() 刷新列表。（`callId`: org__offerVoteList__c004__launchOfferVote） → 结果：qrCode 非空时提示「已发起投票」，弹窗切到「#result」插槽展示小程序码与提示「扫码进入协会小程序参与投票」；qrCode 为空时提示「投票组已创建，二维码生成失败，可在列表点「二维码」重试」，:result-visible="!!qrCode" 为 false 故仍停留在表单态；finally 中 launchLoading 复位。 （`src/views/member/organization/offerVoteList.vue#L252-L287`, `src/views/member/organization/offerVoteList.vue#L66-L81`, `src/components/vote/VoteLaunchDialog.vue#L292-L353`, `src/api/memberOffer.js#L188-L191`）

### 查看某个投票组的小程序码（`flow_show_qrcode`）
- **触发入口**：`二维码` / `@click="showQr(row)"`（`src/views/member/organization/offerVoteList.vue#L41`）
- **前置条件**：行内「二维码」文字按钮无额外守卫，任意状态（进行中/已结束）的投票组均可点击
  1. 条件：无条件 → 以 { shId: this.$getShId(), voteId: row.voteId } 调用 getOfferVoteQrCode（GET /admin/memberOffer/vote/qrCode），对返回做兼容解析：typeof data === 'string' 直接作为地址，否则取 (data && data.qrCode) || ''。（`callId`: org__offerVoteList__c005__getOfferVoteQrCode） → 结果：二维码非空时写入 this.qrCode、this.qrTitle = row.groupName 并打开「投票二维码」弹窗（xhy-el-dialog，width 420px）；二维码为空时 $message.warning('二维码生成失败，请稍后重试') 且不打开弹窗。 （`src/views/member/organization/offerVoteList.vue#L289-L304`, `src/views/member/organization/offerVoteList.vue#L84-L93`, `src/api/memberOffer.js#L193-L196`）

### 下载投票二维码图片（`flow_download_qrcode`）
- **触发入口**：`下载二维码` / `@click="downloadQr"（弹窗结果区与二维码弹窗两处，后者带 v-if="qrCode"）`（`src/views/member/organization/offerVoteList.vue#L79`, `src/views/member/organization/offerVoteList.vue#L88`）
- **前置条件**：二维码弹窗内按钮受 v-if="qrCode" 控制；方法内部再判一次 !this.qrCode 时提示「暂无二维码可下载」并 return
  1. 条件：仅在 this.qrCode 非空时 → downloadQr 调用 downloadImage(this.qrCode, '任职投票二维码')：以 crossOrigin=anonymous 加载图片，绘制到 canvas 后 toDataURL('image/png')，再创建 <a download> 并派发 MouseEvent('click') 触发浏览器下载。 → 结果：浏览器下载名为「任职投票二维码」的 PNG；downloadImage 只注册 onload，若外链图片在 CORS 模式下加载失败（CDN 未放通 CORS），onload 不会执行、下载静默不发生且无任何提示。 （`src/views/member/organization/offerVoteList.vue#L306-L309`, `src/common/index.js#L203-L221`）

### 删除投票组（`flow_remove_vote_group`）
- **触发入口**：`删除` / `@click="removeVote(row)"`（`src/views/member/organization/offerVoteList.vue#L42`）
- **前置条件**：行内「删除」按钮无 v-if 守卫（红色文字按钮）；必须通过 $confirm 二次确认，取消时走 .catch(() => {}) 静默返回
  1. 条件：无条件 → 弹出 $confirm('删除后该投票组将从列表移除，原二维码不能再继续投票（已产生的表决记录保留）。确定删除？', '删除投票组', { type: 'warning' }) 等待用户确认。 → 结果：用户取消则整条链路结束、不发请求；确认后进入下一步。 （`src/views/member/organization/offerVoteList.vue#L312-L317`）
  2. 条件：仅在用户点击确认后（.then 分支） → await deleteOfferVote({ shId: this.$getShId(), voteId: row.voteId })（POST /admin/memberOffer/vote/delete），成功后提示「已删除」，并在 if (this.list.length === 1 && this.page > 1) 成立时把 this.page 减 1，最后调用 this.loadList() 刷新列表。（`callId`: org__offerVoteList__c006__deleteOfferVote） → 结果：投票组从列表移除（关联记录逻辑删除、结束表决分组），页码必要时回退一页后重新拉取分页。 （`src/views/member/organization/offerVoteList.vue#L317-L324`, `src/api/memberOffer.js#L198-L201`）

### 查看某个投票组的表决结果（跨页）（`flow_go_vote_result`）
- **触发入口**：`表决结果` / `@click="goResult(row)"`（`src/views/member/organization/offerVoteList.vue#L40`）
- **前置条件**：按钮无守卫；目标路由 /org/offerVoteResult 以 meta.readonly 控制只读态，不把 readonly 放到 URL 上
  1. 条件：无条件 → this.$router.push({ path: '/org/offerVoteResult', query: { id: row.groupId, matterName: row.groupName } })。 → 结果：进入「任职投票结果」页并按 id 分组过滤该投票组的表决事项列表。 （`src/views/member/organization/offerVoteList.vue#L326-L335`）

### 返回任职管理页（`flow_return_back`）
- **触发入口**：`返回` / `@click="returnBack"`（`src/views/member/organization/offerVoteList.vue#L10`）
- **前置条件**：按钮无守卫；页内 returnBack 覆盖了 mixin 的同名方法，不执行 router.go(-1)
  1. 条件：无条件 → 先 this.$closeTagView() 关闭当前标签页，再 this.$router.push({ path: '/org/offerManage', query: { branchId: this.branchId, branchName: this.branchName } }) 回带分支机构信息。 → 结果：回到「任职管理」页并保持同一分支机构上下文（mixin 版本为 $router.go(-1)，本页以显式路由覆盖）。 （`src/views/member/organization/offerVoteList.vue#L337-L343`, `src/common/mixin.js#L422-L426`）

### 翻页浏览更多投票组（`flow_pagination`）
- **触发入口**：`分页器（total / prev / pager / next）` / `@current-change="loadList"`（`src/views/member/organization/offerVoteList.vue#L46-L48`）
- **前置条件**：仅在 total > 0 时分页器渲染
  1. 条件：无条件 → 页码变化（:current-page.sync="page"）后调用 loadList()，按新的 this.page 与固定的 this.size 重新调用 offerVotePage。（`callId`: org__offerVoteList__c002__offerVotePage） → 结果：列表切换到对应页数据；loadList 每次都会用响应 res.count 重新赋值 this.total（删除、发起投票成功后各自再调 loadList 时同样刷新）。 （`src/views/member/organization/offerVoteList.vue#L46-L48`, `src/views/member/organization/offerVoteList.vue#L193-L209`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `org__offerVoteList__c001__organizationSessions` | loadSessions | `GET /admin/organization/sessions` | `bc1d569a35188bc4f6424e797508fd9b35453f3fc8af4230f43b88608be1a81a` | - | `src/views/member/organization/offerVoteList.vue#L184` |
| `org__offerVoteList__c002__offerVotePage` | loadList | `GET /admin/memberOffer/vote/page` | `a151f7d4a23fa15936866d4f4870804363767ee026c5e60be8d59cc85c3f484c` | - | `src/views/member/organization/offerVoteList.vue#L196-L201` |
| `org__offerVoteList__c003__offerCandidateList` | 发起投票 | `GET /admin/memberOffer/candidate/list` | `f13ea664dc5efa4946e37264f989f0a1ebdaa0b18f50bd608aace3eddb97b0cf` | - | `src/views/member/organization/offerVoteList.vue#L234-L240` |
| `org__offerVoteList__c004__launchOfferVote` | 发起投票 | `POST /admin/memberOffer/vote/launch` | `bcce1bf9227a937f2ea7f218ddc26c5f1938c4ab829c9e384726c8edb3f16518` | if (this.launchLoading) return ; if (this.candidateCount > 0 && form.passLimitMin !== null && form.passLimitMin > this.candidateCount) { return this. | `src/views/member/organization/offerVoteList.vue#L260-L271` |
| `org__offerVoteList__c005__getOfferVoteQrCode` | 二维码 | `GET /admin/memberOffer/vote/qrCode` | `491f3e169730e63f06ed1f87d9a3a555cd597ae30f3149213f00bb60ade77796` | - | `src/views/member/organization/offerVoteList.vue#L291` |
| `org__offerVoteList__c006__deleteOfferVote` | 删除 | `POST /admin/memberOffer/vote/delete` | `3e7d5ab0ecb30f0c18e5804ee21e7b8b7ed5a557bc11cc29e8177453b1cfc841` | - | `src/views/member/organization/offerVoteList.vue#L318` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__vote__VoteLaunchDialog`（`src/components/vote/VoteLaunchDialog.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `org__offerVoteResult`（参数：id, matterName，`src/views/member/organization/offerVoteList.vue#L328-L334`）
  - `push` → `org__offerManage`（参数：branchId, branchName，`src/views/member/organization/offerVoteList.vue#L339-L342`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__vote__VoteLaunchDialog`：「发起投票」按钮挂载共用弹窗组件 vote-launch-dialog（tagName vote-launch-dialog）：组件负责表单展示与校验（名称、投票截止、手写签字、禁止弃权、赞成数区间、填写反对意见），通过 submit 事件把规范化表单回传父页面，通过 update:form 在关闭时回写；本页传 :show-vote-type="false" 固定等额表决并用两个具名插槽 #extra（候选人数）/ #result（发起成功后的二维码）做场景扩展。（`src/views/member/organization/offerVoteList.vue#L51-L82`, `src/components/vote/VoteLaunchDialog.vue#L12-L77`）
- **[api_mutation]** `/admin/memberOffer/vote/launch 与 /admin/memberOffer/vote/delete`：本页两处写操作：launchOfferVote 创建表决分组并返回小程序码；deleteOfferVote 逻辑删除投票组并结束表决分组，删除后旧二维码不能再继续投票（已产生的表决记录保留）。（`src/views/member/organization/offerVoteList.vue#L260-L271`, `src/views/member/organization/offerVoteList.vue#L312-L322`）
- **[file_export]** `downloadImage（任职投票二维码.png）`：downloadQr 通过 src/common/index.js 的 downloadImage 把二维码画到 canvas 后以 <a download> 落盘，属浏览器端文件下载，不经过后端导出接口。（`src/views/member/organization/offerVoteList.vue#L306-L309`, `src/common/index.js#L203-L221`）
- **[route_navigation]** `org__offerVoteResult（/org/offerVoteResult）`：行内「表决结果」经 goResult 以 query id=row.groupId、matterName=row.groupName 跳转任职投票结果页。（`src/views/member/organization/offerVoteList.vue#L326-L335`）
- **[route_navigation]** `org__offerManage（/org/offerManage）`：「返回」经页面级 returnBack 先 $closeTagView 关标签再 push 回任职管理页，并回带 branchId / branchName。（`src/views/member/organization/offerVoteList.vue#L337-L343`）

- **边界/异常**：GET /admin/organization/sessions 返回 res.errno !== 0 或抛异常 → loadSessions 直接 return（或 catch 内 console.error），this.sessionNum 保持 null，defaultGroupName() 生成的默认投票名称退化为「机构名 + 任职候选投票-yyyyMMdd」（不含「第N届」）。（`src/views/member/organization/offerVoteList.vue#L182-L191`, `src/views/member/organization/offerVoteList.vue#L211-L218`）
- **边界/异常**：candidateCount > 0 且 form.passLimitMin !== null 且 form.passLimitMin > this.candidateCount → submitLaunch 不发起接口，直接 $message.warning('最少赞成数不能大于候选人数') 返回（后端仍有同样校验）。（`src/views/member/organization/offerVoteList.vue#L252-L257`）
- **边界/异常**：launchOfferVote 成功但返回的 qrCode 为空 → 提示「投票组已创建，二维码生成失败，可在列表点「二维码」重试」；因 :result-visible="!!qrCode" 为 false，弹窗仍停留在表单态等用户关闭，列表已刷新出该投票组。（`src/views/member/organization/offerVoteList.vue#L272-L279`, `src/views/member/organization/offerVoteList.vue#L66`）
- **边界/异常**：getOfferVoteQrCode 返回空字符串/空对象 → $message.warning('二维码生成失败，请稍后重试') 并 return，二维码弹窗保持关闭。（`src/views/member/organization/offerVoteList.vue#L293-L297`）
- **边界/异常**：删除成功后当前页只剩 1 条记录且 this.page > 1 → this.page 自减 1 后再 loadList()，避免停留在删除后的空白页；首页则原地刷新。（`src/views/member/organization/offerVoteList.vue#L318-L323`）
- **边界/异常**：URL 未携带 branchId / branchName 进入本页 → this.branchId 落 0、页头分支名显示「分支机构」，loadList 与 loadSessions 均显式传 branchId=0（shId 同样由 this.$getShId() 显式传入，限定协会维度）。（`src/views/member/organization/offerVoteList.vue#L145-L150`, `src/views/member/organization/offerVoteList.vue#L117-L118`）
- **边界/异常**：downloadQr 时 this.qrCode 为空 → $message.warning('暂无二维码可下载') 并 return，不生成 canvas、不下载。（`src/views/member/organization/offerVoteList.vue#L306-L309`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：vote-launch-dialog 的表单校验与结果区切换全部封装在共享组件内部（handleSubmit / buildPassLimit / 具名插槽渲染）；本页通过 :form.sync 双向绑定、:loading、:result-visible、:show-vote-type、name-/end-time-* 等属性与 #extra / #result 具名插槽控制弹窗展示，并监听 submit 事件；组件 apiCallCount=0，不直接发接口，但其校验提示文案与字段联动细节未在本页展开。（`src/views/member/organization/offerVoteList.vue#L51-L82`, `src/components/vote/VoteLaunchDialog.vue#L292-L353`）
- **[runtime_dependent]**（`refId=None`）：二维码图片由后端返回小程序码外链，downloadImage 通过 image.setAttribute('crossOrigin','anonymous') 以 CORS 模式加载图片后再绘制到 canvas 导出；代码只注册 onload、没有 onerror 或 try/catch，若 COS/CDN 未放通 CORS 导致图片加载失败，下载会静默不发生（既不下载也无提示），实际可用性取决于运行期 CDN 配置。（`src/common/index.js#L203-L221`, `src/views/member/organization/offerVoteList.vue#L306-L309`）
