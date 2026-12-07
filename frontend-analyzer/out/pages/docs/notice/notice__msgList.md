# `/notice/msgList` — 消息通知 > 消息列表

- **`pageId`**：`notice__msgList` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/notice/msgList.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L846-L853`

## 一、页面概览

「消息列表」页（/notice/msgList）位于「消息通知 -> 消息列表」，是已发送 / 未发送消息的统一台账：顶部按发送机构（仅 haveBranch 为真时）、发送状态、消息类型与标题筛选，表格分页展示发送时间、消息类型、机构、标题、发送状态与「已读 / 已发送」回执数。菜单显隐由后端返回的 res.path 重算 meta.hidden 决定，只影响左侧导航；本页 requiresLogin 且不在白名单内，登录后动态路由全量注册、不做后端菜单路径的 URL 直达拦截。首屏由 Vuex msgListState 恢复筛选条件后请求 /admin/receiptMessage/list；行内操作覆盖再次通知（/admin/receiptMessage/notifyAgain）、查看回执（跳 /notice/receiptList）、编辑未发送消息（跳 /notice/msgSend）、已发送消息按类型跳 /activitySet/answerList 或 /activitySet/voteResult，其余弹出共享组件 Editor 的富文本弹窗读改正文（/admin/receiptMessage/detail + /update），未发送消息可删除（/admin/receiptMessage/delete）。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「消息通知 -> 消息列表」进入 /notice/msgList；该路由声明在 asyncRouterMap 的 notice 分组下（path: 'msgList'，name: 'msgList'，meta.title: '消息列表'），已登录管理员也可直接输入 URL 访问。本页是 5 条跨页跳转的源页（/notice/receiptList、/notice/msgSend、/activitySet/answerList 两条分支、/activitySet/voteResult），页内没有进入本页的跳转入口。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/msgList`） · 静态隐藏：`False`
- 路由未声明静态隐藏（staticHidden: false），也未配置 meta.adminPerm，且不在 permission.js 的硬编码隐藏名单内
- 左侧菜单显隐由 permission.js 的 getAddRoute 第 42–44 行按后端返回的 res.path 重算 child.meta.hidden：后端下发 /notice/msgList 时菜单显示，未下发时隐藏；该计算只写入 hidden 字段，仅作用于左侧导航

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由 requiresLogin: true 且 isWhiteList: false：permission.js 第 158–168 行先判断 whiteList（第 135 行数组）未命中，再校验 getShId() / getAdminId() / getAuthorization()，任一缺失即 next({path: '/login'})
- 登录后 loadChamberRoutes 依据 ChamberDetail 结果 addRoutes 全量注册动态路由；beforeEach 第 170–178 行只按登录态与 to.matched[].meta.adminPerm 拦截并重定向 /dashboard/home，本路由无 adminPerm，因此不会被管理员级别拦截
- 后端菜单路径只参与 meta.hidden 计算，不影响动态路由注册，也不构成 URL 访问准入判断

### 2.3 页内控件门控（`uiElementGuards`）
- 「发送机构」筛选块（第 6–13 行）与表格「发送机构」列（第 53–55 行）均受 v-if="haveBranch" 控制；haveBranch = getLocal('haveBranch') * 1，来自本地 mixin 的 data
- 发送机构下拉 :disabled="isBranchAdmin"（isBranchAdmin = haveBranch === 1 && branchIdMixin > 0）：机构管理员被禁用，branchOptions 只返回本机构一项；总会可选项为「全部 / 本会 / 各机构」，并排除 branchType * 1 === 3 的入驻商会
- 操作列按行状态分支：v-if="!scope.row.sendTime" 显示「编辑」「删除」；已发送行 `[1,89].includes(scope.row.type)` 渲染空 div（无任何操作按钮）；`scope.row.type === 15 || scope.row.type === 16` 显示「查看结果」；其余已发送行显示「查看内容」
- 发送结果列的「查看回执」图标按钮仅在 v-if="scope.row.sendTime" 时渲染，「再次通知」图标按钮无守卫；「提交修改」按钮带 v-prevent-re-click（首点后禁用 1000ms 防重复提交）
- 消息类型下拉为 clearable，选项来自 typeMap（LIST_FILTER_TYPES 共 21 个类型，其中 16 显示为「投票」、89 为「会刊消息」、77 为「专家邀请」）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：5 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 5 条接口均命中 xhy-api 后端契约，鉴权层级为 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token；全局 Axios 封装自动注入 shId（本页 getList / reSendMsg / submitChanges 显式传 this.$getShId()，receiptMessageDetail / receiptDelete 未显式传、由封装补）、有分会时注入 branchId，并计算 MD5 请求签名。

## 三、首屏初始化序列

1. **[mixin_hook]** 条件：无条件（本地 mixin data 先于页面 created 执行） → 本地 mixin（src/common/mixin.js）data() 从 localStorage 读取 branchIdMixin = getLocal('branchId') * 1 与 haveBranch = getLocal('haveBranch') * 1；computed 由 Vuex getter 提供 branchListMixin，methods 提供 getBranchTypeNameMixin（仅 branchLabel 生成发送机构下拉选项的类型文案时使用），isBranchAdmin 只用 data 里的 haveBranch / branchIdMixin 判定；本步骤不发起网络请求。；结果：决定「发送机构」筛选块与表格列是否渲染、下拉是否禁用，以及 branchName() 对 0 返回「本会」、机构被删时回退展示「机构#id」。 （证据：`src/common/mixin.js#L25-L26`, `src/common/mixin.js#L286-L290`, `src/views/notice/msgList.vue#L184-L205`）
2. **[created]** 条件：无条件 → 从 this.$store.state.msgListState 恢复筛选状态：page = item.page || 1、size = item.size || 10、sendStatus = item.sendStatus ?? -1、type = item.type ?? -1、branchId = item.branchId ?? -1；随后若 isBranchAdmin 为真则强制 this.branchId = this.branchIdMixin，不沿用上次缓存的机构。；结果：筛选控件回到上次离开本页时的状态（机构管理员一律固定为本机构）。 （证据：`src/views/notice/msgList.vue#L218-L226`, `src/views/notice/msgList.vue#L184-L187`）
3. **[created]** 条件：无条件（created 内未 await，请求异步完成） → 调用 getList() 组装参数 {shId: this.$getShId(), page, size}，并依次条件追加：`if (this.sendStatus !== -1) params.sendStatus`、`if (this.type && this.type !== -1) params.type`、`if (this.title) params.title`、`if (this.branchId !== -1) params.branchId`，然后 await receiptMessageList(params)。（覆盖 `callId`: notice__msgList__c002__receiptMessageList）；结果：errno !== 0 时 $message.warning(res.errmsg) 并提前 return（列表不变）；否则 res = res.data || {}，this.list = res.list || []、this.total = res.total || 0，表格按 :row-key="row => row.id" 渲染，分页器同步 total。 （证据：`src/views/notice/msgList.vue#L253-L270`, `src/views/notice/msgList.vue#L36-L41`, `src/views/notice/msgList.vue#L103-L113`）

## 四、用户核心交互流

### 切换发送机构 / 发送状态 / 消息类型重新查询（`flow_filter_change`）
- **触发入口**：`发送机构、发送状态、选择消息类型 三个 el-select` / `@change="handleSizeChange"`（`src/views/notice/msgList.vue#L8-L12`, `src/views/notice/msgList.vue#L16-L20`, `src/views/notice/msgList.vue#L22-L26`）
- **前置条件**：发送机构下拉仅在 haveBranch 为真时渲染，且机构管理员被 :disabled="isBranchAdmin" 禁用（只能查本机构）；发送状态选项固定为 -1 全部 / 0 未发送 / 1 已发送
  1. 条件：无条件 → handleSizeChange() 先把 this.page 置 1，再调用 getList() 按当前 sendStatus / type / branchId 重新请求 /admin/receiptMessage/list。（`callId`: notice__msgList__c002__receiptMessageList） → 结果：表格与 total 按新筛选条件刷新，页码回到第 1 页。 （`src/views/notice/msgList.vue#L286-L289`, `src/views/notice/msgList.vue#L253-L270`）

### 按消息标题搜索（`flow_title_search`）
- **触发入口**：`请输入消息标题搜索` / `@input="iptSearch"（debounce 包装）`（`src/views/notice/msgList.vue#L30-L31`）
- **前置条件**：输入框 clearable 且 v-model.trim="title"，清空后 title 为空串即不再传 title 参数
  1. 条件：无条件（输入被 debounce 合并后触发） → debounce 后的 iptSearch 置 this.page = 1 并调用 getList()；仅当 title 非空时才把 title 放入请求参数。（`callId`: notice__msgList__c002__receiptMessageList） → 结果：表格按标题模糊匹配结果刷新，页码回到第 1 页。 （`src/views/notice/msgList.vue#L248-L251`, `src/views/notice/msgList.vue#L259-L261`）

### 分页翻页与切换每页条数（`flow_pagination`）
- **触发入口**：`分页器（layout: total, sizes, prev, pager, next）` / `@size-change="handleSizeChange" @current-change="getList"`（`src/views/notice/msgList.vue#L103-L113`）
- **前置条件**：每页条数选项来自全局 mixin pageSizeArrayMixin = [10, 20, 50, 100]；size 初值 10、page 初值 1（created 可由 Vuex 恢复）
  1. 条件：切换每页条数（@size-change） → handleSizeChange() 置 page = 1 后调用 getList()。（`callId`: notice__msgList__c002__receiptMessageList） → 结果：按新 size 从第 1 页重新拉取列表。 （`src/views/notice/msgList.vue#L286-L289`, `src/common/mixins/commonMixins.js#L9`）
  2. 条件：点击页码 / 上一页 / 下一页（:current-page.sync="page"） → @current-change="getList" 直接以更新后的 page 重新查询，不再重置页码。（`callId`: notice__msgList__c002__receiptMessageList） → 结果：表格切换为目标页数据，total 不变。 （`src/views/notice/msgList.vue#L103-L113`, `src/views/notice/msgList.vue#L253-L258`）

### 再次通知未读与未处理的用户（短信重发）（`flow_resend`）
- **触发入口**：`再次通知（icon-xiaoxi 消息图标，title="再次通知"）` / `@click.stop="reSendMsg(scope.row)"`（`src/views/notice/msgList.vue#L79-L80`）
- **前置条件**：「再次通知」图标无 v-if 守卫，已发送与未发送行都可点击；确认框文案含红色提示「(注: 再次通知为短信通知，会产生短信费用)」，必须点「确定」才继续
  1. 条件：无条件 → reSendMsg(row) 用 this.$createElement 组装确认内容（「确定要再次通知一遍未读和未处理的用户吗？」+ 红色费用提示），调用 this.$confirm('提示', {message: ..., confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'})。 → 结果：确认后进入下一步；点「取消」走 `.catch(() => {})` 空处理，不发请求、无提示。 （`src/views/notice/msgList.vue#L234-L240`, `src/views/notice/msgList.vue#L245-L246`）
  2. 条件：确认通过且 row.id 存在 → `if (!row.id) return this.$message.warning("通知失败")`；否则 await notifyAgain({shId: this.$getShId(), receiptId: row.id}) 发起 GET /admin/receiptMessage/notifyAgain。（`callId`: notice__msgList__c001__notifyAgain） → 结果：按 res.errno 显示 $message[errno === 0 ? 'success' : 'warning'](res.errmsg)，不刷新列表（发送/回执数需手动翻页或改条件才会更新）。 （`src/views/notice/msgList.vue#L241-L244`）

### 查看消息回执明细（`flow_view_receipt`）
- **触发入口**：`查看回执（el-icon-view 图标按钮，位于「发送结果」列）` / `@click="goReceiptList(scope.row)"`（`src/views/notice/msgList.vue#L74-L77`）
- **前置条件**：仅在 v-if="scope.row.sendTime"（已发送）时渲染该按钮
  1. 条件：无条件 → goReceiptList({title, id, type, confirmType}) 执行 this.$router.push({path: '/notice/receiptList', query: {title, id, type, q: confirmType || ""}})。 → 结果：离开本页进入「消息回执」页，并把消息标题 / ID / 类型与确认方式（q）带入目标页 query。 （`src/views/notice/msgList.vue#L295-L300`）

### 编辑未发送消息（`flow_edit_unsent`）
- **触发入口**：`编辑` / `@click="goDetail(scope.row)"`（`src/views/notice/msgList.vue#L88-L89`）
- **前置条件**：仅在 v-if="!scope.row.sendTime"（未发送）时渲染「编辑」「删除」按钮
  1. 条件：!sendTime 成立（未发送） → goDetail({id, sendTime, type, contentId, linkId}) 在首段 `if (!sendTime)` 分支执行 push {path: '/notice/msgSend', query: {msgId: id, sendTime, msgType: type}} 并 return，不再走后续 switch。 → 结果：进入「消息发送」页继续编辑该未发送消息（携带 msgId / sendTime / msgType）。 （`src/views/notice/msgList.vue#L302-L309`）

### 查看已发送消息的结果或正文内容（`flow_view_result_content`）
- **触发入口**：`查看结果 / 查看内容` / `@click="goDetail(scope.row)"（v-else-if="scope.row.type === 15 || scope.row.type === 16" 或 v-else）`（`src/views/notice/msgList.vue#L95-L96`）
- **前置条件**：位于已发送行（v-else 分支）；已发送且 type ∈ [1, 89] 的行只渲染空 div，没有「查看结果 / 查看内容」按钮；goDetail 在 sendTime 为真时按 type 进入 switch (type)
  1. 条件：scope.row.type === 15（问卷调查） → push {path: '/activitySet/answerList', query: {id: linkId}}。 → 结果：进入问卷答卷列表页，query.id 为该项目关联的 linkId。 （`src/views/notice/msgList.vue#L310-L316`）
  2. 条件：scope.row.type === 16（投票） → push {path: '/activitySet/voteResult', query: {id: linkId}}。 → 结果：进入投票结果页，query.id 为 linkId。 （`src/views/notice/msgList.vue#L317-L322`）
  3. 条件：scope.row.type === 18（信息收集） → push {path: '/activitySet/answerList', query: {id: linkId, type: '4'}}。 → 结果：进入答卷列表页并额外携带 type: '4'（区分信息收集场景）。 （`src/views/notice/msgList.vue#L323-L328`）
  4. 条件：其他类型（switch default 分支） → 调用 showMessageDialog(id, contentId)：先置 dialogVisible = true 并记录 currentId / currentContentId，再 await receiptMessageDetail({id})；errno !== 0 时 warning 并 return，否则 contentUrl = await fullTask.getHtmlStr(res.data.contentUrl || res.data.content || '')（正文以 .txt 地址存储时会下载并读回 HTML 源码）。（`callId`: notice__msgList__c003__receiptMessageDetail） → 结果：弹出「消息内容」对话框，共享组件 Editor 以 v-model="contentUrl" 展示可编辑正文（config-open=false、config-height=400、z-index=3000）。 （`src/views/notice/msgList.vue#L335-L345`, `src/views/notice/msgList.vue#L116-L122`, `src/utils/fullInput.js#L57-L68`）

### 提交消息正文修改（`flow_submit_changes`）
- **触发入口**：`提交修改` / `@click="submitChanges"（v-prevent-re-click，首点后禁用 1000ms）`（`src/views/notice/msgList.vue#L120`）
- **前置条件**：必须先打开过「消息内容」弹窗，currentId / currentContentId 才有值（由 showMessageDialog 写入）
  1. 条件：无条件 → submitChanges() 组装 {id: currentId, contentId: currentContentId, contentUrl: await fullTask.setCosUrl(this.contentUrl), shId}；setCosUrl 在内容为空时返回空串、内容本身已是 .txt 地址时原样返回、内容与打开弹窗时的 htmlStr 完全相同时复用旧 cosUrl，否则调用 uploadRichTextContent({content}) 上传 COS 换取新地址。 → 结果：得到可提交的正文地址（未改动正文时不产生重复上传）。 （`src/views/notice/msgList.vue#L347-L354`, `src/utils/fullInput.js#L88-L104`）
  2. 条件：无条件 → await receiptMessageUpdate(params)（http.json，POST /admin/receiptMessage/update）。（`callId`: notice__msgList__c004__receiptMessageUpdate） → 结果：errno === 0 时 dialogVisible = false 并 $message.success('修改已提交')；否则 $message.warning(res.errmsg)，弹窗保持打开供重试。 （`src/views/notice/msgList.vue#L354-L360`）

### 关闭消息内容弹窗（放弃修改）（`flow_close_content_dialog`）
- **触发入口**：`取消` / `@click="dialogVisible = false"`（`src/views/notice/msgList.vue#L119`）
- **前置条件**：「消息内容」弹窗已打开（dialogVisible 为 true）
  1. 条件：无条件 → 直接把 dialogVisible 置 false 关闭弹窗，不保存、不发请求（currentId / currentContentId / contentUrl 仍保留上次值）。 → 结果：弹窗关闭，列表数据不变。 （`src/views/notice/msgList.vue#L116-L121`）

### 删除未发送消息（`flow_delete`）
- **触发入口**：`删除` / `@click="del(scope.row)"`（`src/views/notice/msgList.vue#L90`）
- **前置条件**：仅在 v-if="!scope.row.sendTime"（未发送）时渲染；删除前必须通过 Element 二次确认框「您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！」
  1. 条件：无条件 → del({id}) 首行 `if (!id) return` 做前置短路。 → 结果：行 id 缺失时既不提示也不发请求，流程直接结束。 （`src/views/notice/msgList.vue#L363-L364`）
  2. 条件：id 存在 → await this.$confirm('您确定要删除吗？删除后关联数据会丢失且不可恢复，请谨慎操作！', '提示', {type: 'warning'})。 → 结果：点「取消」时 $confirm 抛错且 del 内未 try/catch，后续删除请求不执行、列表与页码不变。 （`src/views/notice/msgList.vue#L365`）
  3. 条件：二次确认通过 → await receiptDelete({id})（http.post，POST /admin/receiptMessage/delete）。（`callId`: notice__msgList__c005__receiptDelete） → 结果：按 res.errno 显示 success / warning 提示；errno === 0 时先 this.page = this.delUpdatePage({oldPage: this.page, data: this.list})（全局 mixin 内 `data.length <= sum && oldPage > 1 ? oldPage - 1 : oldPage`，即删完当前页且不是第 1 页时页码减 1），再 await getList() 刷新列表。 （`src/views/notice/msgList.vue#L366-L371`, `src/common/mixins/commonMixins.js#L67-L73`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `notice__msgList__c001__notifyAgain` | 再次通知 | `GET /admin/receiptMessage/notifyAgain` | `d71ec7c294824f29573fba38ac2cc59de0fd268b9beade1cf9f78992f9504a83` | - | `src/views/notice/msgList.vue#L243` |
| `notice__msgList__c002__receiptMessageList` | 初始化/加载 | `GET /admin/receiptMessage/list` | `a6fd0ea5ad8925bbc010c18c2b9814733237dcf3ff43b09147559a5b3a2f7757` | - | `src/views/notice/msgList.vue#L265` |
| `notice__msgList__c003__receiptMessageDetail` | showMessageDialog | `GET /admin/receiptMessage/detail` | `24d4c72ee4c76333d0b96e7341d41f5175d03033f014cf76e950b3c7e42343e0` | - | `src/views/notice/msgList.vue#L339` |
| `notice__msgList__c004__receiptMessageUpdate` | 提交修改 | `POST /admin/receiptMessage/update` | `77b956333cd1c4a2b8264065d59c8a205b1b201beafbca3c9faf2933438b8fae` | - | `src/views/notice/msgList.vue#L354` |
| `notice__msgList__c005__receiptDelete` | 删除 | `POST /admin/receiptMessage/delete` | `dfed709053736346816ce7e3c9a26ba671d8d54f143414ec5f5040362bed0ed4` | if (!id) return | `src/views/notice/msgList.vue#L366` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `notice__msgList__c002__receiptMessageList` | `data.list` | `list` | 是 | - | `src/views/notice/msgList.vue#L268` |
| `notice__msgList__c002__receiptMessageList` | `data.total` | `total` | 是 | - | `src/views/notice/msgList.vue#L269` |
| `notice__msgList__c003__receiptMessageDetail` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/notice/msgList.vue#L344` |
| `notice__msgList__c003__receiptMessageDetail` | `data.content` | `content` | 是 | - | `src/views/notice/msgList.vue#L344` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`confirmed`）
- **跨页跳转**：
  - `push` → `notice__receiptList`（参数：title, id, type, q，`src/views/notice/msgList.vue#L296-L299`）
  - `push` → `notice__msgSend`（参数：msgId, sendTime, msgType，`src/views/notice/msgList.vue#L304-L307`）
  - `push` → `activitySet__answerList`（参数：id，`src/views/notice/msgList.vue#L312-L315`）
  - `push` → `activitySet__voteResult`（参数：id，`src/views/notice/msgList.vue#L318-L321`）
  - `push` → `activitySet__answerList`（参数：id, type，`src/views/notice/msgList.vue#L324-L327`）

## 七、副作用与异常边界

- **[vuex_write]** `Vuex:MSG_LIST_STATE`：beforeDestroy 时提交 {page, size, sendStatus, type, branchId}（?? 兜底为 1 / 10 / -1），供下次进入本页 created 恢复筛选条件。（`src/views/notice/msgList.vue#L208-L216`）
- **[shared_component_open]** `comp__components__135Editor`：「消息内容」弹窗挂载共享富文本组件 Editor（id="editor"、v-model="contentUrl"、:config-open="false"、:config-height="400"、:z-index="3000"），承担正文展示与编辑。（`src/views/notice/msgList.vue#L116-L122`, `src/views/notice/msgList.vue#L130`）
- **[file_upload_cos]** `src/api/cos.js#uploadRichTextContent`：「提交修改」前经 fullTask.setCosUrl 把编辑器富文本重新上传 COS 换取正文地址（内容未变则复用旧 cosUrl，已是 .txt 地址则原样返回）。（`src/utils/fullInput.js#L88-L104`, `src/views/notice/msgList.vue#L351`）
- **[route_navigation]** `notice__receiptList / notice__msgSend / activitySet__answerList / activitySet__voteResult`：行内操作触发 5 条 this.$router.push：/notice/receiptList（查看回执，query: title/id/type/q）、/notice/msgSend（编辑未发送，query: msgId/sendTime/msgType）、/activitySet/answerList（问卷 15 与信息收集 18，query: id[/type]）、/activitySet/voteResult（投票 16，query: id）。（`src/views/notice/msgList.vue#L295-L328`）
- **[api_mutation]** `/admin/receiptMessage/notifyAgain`：再次通知：对已发送消息重发未读/未处理用户的短信通知（确认框已提示会产生短信费用），成功后不刷新列表。（`src/views/notice/msgList.vue#L240-L244`）
- **[api_mutation]** `/admin/receiptMessage/update`：提交正文修改：以 http.json 提交 {id, contentId, contentUrl, shId}，成功后关闭弹窗并提示「修改已提交」。（`src/views/notice/msgList.vue#L347-L360`）
- **[api_mutation]** `/admin/receiptMessage/delete`：删除未发送消息后按 delUpdatePage 修正页码并重新拉取列表。（`src/views/notice/msgList.vue#L363-L372`）

- **边界/异常**：删除确认框点「取消」 → await this.$confirm 被 reject 且 del 未接 catch，receiptDelete 不执行，列表与页码保持不变（控制台出现未处理的 rejection）。（`src/views/notice/msgList.vue#L365-L367`）
- **边界/异常**：行数据缺少 id 时点「删除」 → `if (!id) return` 直接返回：不弹确认、不发请求、无任何提示。（`src/views/notice/msgList.vue#L363-L364`）
- **边界/异常**：「再次通知」确认通过但 row.id 为空 → `if (!row.id) return this.$message.warning("通知失败")`，不发 notifyAgain 请求。（`src/views/notice/msgList.vue#L241`）
- **边界/异常**：已发送的新闻通知（type 1）或会刊消息（type 89） → 操作列 `v-if="[1,89].includes(scope.row.type)"` 渲染空 div，不显示「查看结果 / 查看内容」，该行没有可用的内容查看入口。（`src/views/notice/msgList.vue#L93-L97`）
- **边界/异常**：type 为 15 / 16 / 18 且行上 linkId 为空 → 仍会 push 目标页，但 query.id 为 undefined（vue-router 会忽略该键），目标页拿不到关联业务 ID。（`src/views/notice/msgList.vue#L310-L328`）
- **边界/异常**：分支机构管理员进入本页 → created 中 isBranchAdmin 分支强制 this.branchId = this.branchIdMixin，覆盖 Vuex 缓存的「全部 / 其他机构」选择；下拉同时 :disabled="isBranchAdmin"，只能查本机构。（`src/views/notice/msgList.vue#L184-L187`, `src/views/notice/msgList.vue#L226`）
- **边界/异常**：handleCurrentChange（第 291–293 行） → 该方法体为空且模板未绑定任何事件（分页用的是 @current-change="getList"）：死代码、无入口、不可达。（`src/views/notice/msgList.vue#L291-L293`, `src/views/notice/msgList.vue#L112`）
- **边界/异常**：/admin/receiptMessage/detail 返回的 contentUrl 与 content 都为空，或 .txt 地址 GET 失败 → fullTask.getHtmlStr('') 立即返回空串；downloadFileAndReadAsString 捕获异常后返回空串，Editor 显示空白正文（弹窗仍打开，可直接编辑后提交）。（`src/utils/fullInput.js#L57-L68`, `src/utils/fullInput.js#L30-L50`）
- **边界/异常**：打开弹窗后未改动正文即点「提交修改」（且正文以 .txt 地址存储、getHtmlStr 已把 htmlStr / cosUrl 记入 oldDataMap） → setCosUrl 命中 `str === oldData.htmlStr && oldData.cosUrl` 分支复用旧地址，不重复上传 COS，只提交 /admin/receiptMessage/update；若正文在库里直接是 HTML 字符串（getHtmlStr 记下 htmlStr: '' / cosUrl: ''），未改动也会走 uploadRichTextContent 重新上传一次。（`src/utils/fullInput.js#L92-L99`）
- **边界/异常**：/admin/receiptMessage/list 返回 errno !== 0 → 只 $message.warning(res.errmsg) 并 return，this.list 与 this.total 保持上一次的值，表格不刷新。（`src/views/notice/msgList.vue#L265-L269`）
- **边界/异常**：任一请求因网络/HTTP 异常 reject（区别于业务层 errno !== 0） → http.get / http.post / http.json 的 Promise 会 reject（全局封装会先提示「后台不能连接…」；401/556 则统一登出并跳登录页），getList（async 且无 catch）与 showMessageDialog / submitChanges / del 的 await 之后语句都不会执行：列表停留在旧值、正文弹窗虽已打开但 contentUrl 不更新、提交成功提示与关闭弹窗不执行、删除后页码修正与 getList 不执行，均产生未捕获的 rejection；submitChanges 在 await fullTask.setCosUrl 阶段失败（COS 凭证/上传失败）时也不会发起 /admin/receiptMessage/update。唯一例外是 reSendMsg，notifyAgain 的 reject 会被 `.catch(() => {})` 静默吞掉、无任何提示。（`src/views/notice/msgList.vue#L240-L246`, `src/views/notice/msgList.vue#L253-L270`, `src/views/notice/msgList.vue#L335-L345`, `src/views/notice/msgList.vue#L347-L360`, `src/views/notice/msgList.vue#L363-L372`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：共享富文本组件 Editor（comp__components__135Editor，src/components/135Editor.vue，impactCertainty=confirmed、apiCallCount=0）的工具栏、图片上传/粘贴等内部行为未在本页切片展开；本页只通过 v-model="contentUrl" 与 config-open / config-height / z-index 三个 props 控制它。（`src/views/notice/msgList.vue#L116-L122`, `src/views/notice/msgList.vue#L130`）
- **[runtime_dependent]**（`refId=None`）：发送机构维度的数据范围最终由后端按登录身份强制（源码注释「分支机构管理员固定本机构（后端也强制）」「列表只应看到本机构（后端也会强制，这里只控制筛选控件）」），前端只用 :disabled="isBranchAdmin" 与固定选项限制控件；总会下拉的「各机构」选项依赖 Vuex getter branchListMixin 的运行时内容，且排除 branchType * 1 === 3 的入驻商会。（`src/views/notice/msgList.vue#L157-L158`, `src/views/notice/msgList.vue#L184-L205`, `src/views/notice/msgList.vue#L262-L263`）
- **[other]**（`refId=None`）：正文以 .txt 文件存储时，fullTask.getHtmlStr 用裸 axios（非全局封装的 http）直接 GET 该地址读回源码，该下载请求不经过全局 MD5 加签与 401/556 统一拦截，仅由 try/catch 兜底返回空串。（`src/utils/fullInput.js#L30-L50`, `src/utils/fullInput.js#L57-L68`）
