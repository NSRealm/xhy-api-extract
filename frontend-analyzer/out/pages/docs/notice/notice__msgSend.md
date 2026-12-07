# `/notice/msgSend` — 消息通知 > 消息发送

- **`pageId`**：`notice__msgSend` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/notice/msgSend.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L854-L862`

## 一、页面概览

「消息发送」页（/notice/msgSend）是消息通知的统一发送台，路由表声明 meta.hidden: true，左侧菜单是否出现由 permission.js 按后端 res.path 运行时重算，只由「发送通知」卡片页、消息列表、活动/投票/问卷/资源等业务页通过 query（msgType 等）带入。页面按 messageTypes.js 的类型表决定表单形态（notice/rich/both/sms/resolve）与实际发送通道（receipt/sms/password/resolve/resource），首屏在 created 里解析路由、按类型拉取表决详情（/admin/vote/{id}/detail + /admin/vote/{id}/messageUsers）或已保存消息详情（/admin/receiptMessage/detail）或业务预填，mounted 里改写多页签标题。收件人由共享组件 msgUserList 承担（含表格导入 memberImport），编辑区 message-compose 内嵌 135Editor、insertVarBar、smsPhone、wxShortLink 四个共享组件；保存/发送统一入口 onAction 按通道分派：回执与资源通道先建/改消息、再调 /admin/receiptMessage/send 或 /admin/receiptMessage/noticeUsersSend，表决通道调 /admin/vote/update|add|sendVote，纯短信与密码通道另走 smsBatch/sendPassword。缴费通知（msgType=5）另可由 official-letter-drawer 上传公函模板（COS）并作为附件插入正文。

## 二、四层权限与入口约束

- **访问入口**：左侧菜单显隐由 permission.js 按后端 res.path 运行时重算（路由初始 meta.hidden 为 true），实际入口是「发送通知」页 /notice/sendNotice 的卡片（携带 msgType=3/5/6/7/8）、消息列表 /notice/msgList 的未发送消息编辑入口（携带 msgId，sendTime 为空）、议事表决列表（msgType=51 携带 sendState=10 或 20 与 voteGroupId）、活动报名、资源通知（msgType=23 携带 resourceId/subjectId/subjectType/noticeScene）、培训通知（msgType=74 携带 courseId）等上游页面 push 进入。
- **URL 参数**：msgType=消息类型（Number(query.msgType) || 0，对应 messageTypes.js 类型表；为 0 时 created 提前 return 且模板 v-if="msgType" 整页不渲染）；id=路由原始 id（rawId，用于编辑器只读判断）；bizId 取 query.id || query.courseId（培训类用 courseId）；msgId=已保存未发送消息 ID（存在时改为拉回执消息详情并进入编辑态）；sendTime=已发送时间（非空表示消息已发送，编辑区与保存/发送按钮随之禁用或隐藏）；registered=活动报名来源标记（与 msgType === 2 组合成 isRegisteredActivity）；isBatch=是否缴费通知「指定人员批量」（与 msgType === 5 组合成 isBatchSms）；sendState=议事表决阶段（10 只编辑内容 / 20 内容已冻结只管理发送，对应 RESOLVE_STATE.EDIT / SEND）；voteGroupId=表决分组 ID（仅 isResolve 时写入 data.voteGroupId，作为 sendVote 的路径参数）；resourceId / subjectId / subjectType / noticeScene=资源通知维度参数（23 会议排桌用 subjectId+subjectType，noticeScene === 'meetingSeat' 时插入变量文案改为「行号/列号」）；courseId=培训通知（74）的业务 id

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/msgSend`） · 静态隐藏：`True`
- 路由表声明了 hidden: true（staticHidden: true），但没有配置 meta.adminPerm，也不在 permission.js 的硬编码隐藏名单内
- 运行时由 permission.js 第 42–44 行在 getAddRoute 中按后端返回的 res.path 与本地路由 path 比对重算 child.meta.hidden：后端返回该路径时左侧菜单显示，未返回时隐藏；该计算只影响左侧导航展示，不影响路由注册与地址栏访问

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 不在 permission.js 第 135 行的 whiteList（/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe、/subFormList）范围内；缺少 shId / adminId / authorization 时 beforeEach 统一 next({path:'/login'})
- 登录后 loadChamberRoutes 经 getAddRoute 计算 meta.hidden 并 router.addRoutes 全量注册动态路由，beforeEach 只校验登录态与 to.matched[].meta.adminPerm；本路由 adminPermGuardLevel 为 null 且无物理裁剪，已登录管理员可直接通过地址栏打开 /notice/msgSend?msgType=…

### 2.3 页内控件门控（`uiElementGuards`）
- 整页由外层 v-if="msgType" 控制：msgType 为 0 时模板整体不渲染
- 收件人列表 msgUserList 受 v-if="sendState !== 10" 控制（表决「只编辑内容」阶段没有收件人区）；编辑区外层 div 受 v-show="sendState !== 20" 控制（表决发送阶段隐藏编辑区）
- 右侧操作栏 div 受 v-if="showActionBar" 控制，showActionBar = typeInfo.layout !== 'notice' || isSmsMode；「返 回」按钮位于同一个 div 内（L82），notice 形态且非短信方式时连返回按钮一起不渲染；保存/发送区在该 div 内再套一层 v-if="!sendTime"
- 「生成公函」按钮：v-if="msgType === 5"（且位于 v-if="!sendTime" 内，已发送后不再出现）
- 「发送」按钮单独分支：v-if="isSmsOnlyType"（typeInfo.layout === 'sms'，即 6/7/8 纯短信类型只给发送、不给保存）
- 「保存」+「发送」分支：v-else-if="showBtn && isReceipt"，其中「保存」再加 v-if="!isExcelRecipient"（表格导入名单时只能发送），「发送」无额外条件
- 表决分支：v-else-if="isResolve"，其中「保存」v-if="sendState === 10"、「发送」v-if="sendState === 20"
- 默认分支：「保存」v-if="!['sms', 'password', 'resource'].includes(typeInfo.submit) && !isRegisteredActivity"，「发送」v-if="!isReceipt"
- 编辑区 message-compose 内：标题 textarea :disabled="!showBtn"；通知方式 el-radio-group 仅在 typeInfo.channels 非空时出现，channelOptions 由 typeInfo.channels 过滤（回执消息 3 的 CHANNEL_NO_SMS 不含短信项）；「立即发送」按钮 v-if="typeInfo.layout === 'notice' && !isSmsMode"；回执单选框 v-if="msgType === 3" 且 :disabled="!showBtn"；收件人单选（手动选择/表格导入）仅在 showRecipientSelect（msgType === 3 || msgType === 7）时出现，「上传文件」与 member-import 受 v-if="isExcelRecipient" 控制；活动报名「消息类型 + 消息内容」卡片受 v-if="isRegisteredActivity && isSecretMode" 控制；富文本 Editor 受 v-if="showComposeForm" 与 v-show="showRichBody" 双重控制；sms-phone 手机壳受 v-if="showSmsBody" 控制，其插入插槽里的 wx-short-link 受 v-if="showDefaultInsert" 控制

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：11 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页 13 处前端调用点全部命中后端契约（对应 11 条去重后端路由，属`xhy-api` 服务），均需经 `org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager` 校验 Bearer Token 身份。前端发送层由全局 Axios 封装统一注入 `Authorization` 头，并对 `get`/`post`/`json` 自动补全 `shId`/`branchId` 与 MD5 请求签名（`sign` / `signTimeStamp`）。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → parseRouteQuery(this.$route.query) 一次性解析路由上下文并写入 routeCtx，同时把 msgType、id（bizId）、msgId、sendTime、registered、isBatch、sendState 落到 data；isResolve 时额外写 voteGroupId，registered 时把 activityId 置为路由原始 id（ctx.rawId）。解析完成后立刻 `if (!this.msgType) return` 阻断后续所有逻辑。；结果：确定本次要渲染的消息类型与来源业务 id；msgType 缺失时页面停在未初始化状态（模板 v-if="msgType" 不渲染任何内容，也不发请求）。 （证据：`src/views/notice/msgSend.vue#L317-L333`, `src/views/notice/msgSend/routeContext.js#L13-L34`）
2. **[created]** 条件：仅在 this.msgType 非空（通过第 1 步的 return 阻断）后执行 → setUeditorConfig(ctx.rawId, ctx.sendTime) 按 msgType 计算富文本高度 configHeight（回执 3 减 RECEIPT 偏移，1/2/51 再分别减 NOTICE/ACTIVITY/RESOLVE 偏移）与操作栏高度 initialFrameHeight，并用 !!rawId && !!sendTime 决定 disableEditor（sendTime 只取自路由 query，应用内各入口 push 时都不带非空值，故从应用内进入时该只读位实际为 false）；随后 `if (!this.msgId) this.showBtn = true` 让新建消息可编辑。；结果：编辑器尺寸与 disableEditor 计算就绪（应用内进入时富文本并非只读）；新建消息（msgId 为空）时 showBtn 置 true 可编辑，从消息列表编辑已保存消息（msgId 非空）时 showBtn 暂为 false，待第 4 步详情返回后按 res.sendTime 决定标题与回执单选是否禁用。 （证据：`src/views/notice/msgSend.vue#L336-L337`, `src/views/notice/msgSend.vue#L461-L471`）
3. **[created]** 条件：仅在 this.isResolve && this.id（议事表决且带业务 id）时执行 → 调用 getResolveDetail()，方法体内按源码顺序同步发起两个请求且都不加 await：先 getResolveDetail({shId: this.$getShId()}, this.id) 取 GET /admin/vote/{id}/detail 回填 title 与 contentUrl，紧接着 resolveMessageUsers(this.id) 取 GET /admin/vote/{id}/messageUsers 回填 sendUserList；两次调用按顺序同步发出、无 await 阻塞、异步并发完成，各自 errno !== 0 时只 $message.warning(res.errmsg)。（覆盖 `callId`: notice__msgSend__c001__getResolveDetail, notice__msgSend__c002__resolveMessageUsers）；结果：表决标题、正文 HTML 与已选表决人名单回填到页面，按 sendState 呈现「只编辑内容」或「只管理发送」形态。 （证据：`src/views/notice/msgSend.vue#L340`, `src/views/notice/msgSend.vue#L379-L393`）
4. **[created]** 条件：仅在 this.msgId 非空（从消息列表进入编辑已保存消息）时执行；与第 5 步互斥 → 调用 async getReceiptDetail(this.msgId)，调用方刻意不 await（源码注释「不 await：详情异步返回后会再覆盖一次标题与正文」）：先 await receiptMessageDetail({id}) 取 GET /admin/receiptMessage/detail，再 await fullTask.getHtmlStr(res.contentUrl || res.content) 还原正文 HTML，并回填 title、confirmType、contentId、sendTime 决定的 showBtn、sendType 写回 sendMessageMode、receiptSendUserVOList 写回 sendUserList（memberUsers 逐项补 userId = id）。（覆盖 `callId`: notice__msgSend__c004__receiptMessageDetail）；结果：已保存消息的标题/正文/回执类型/收件人回填完成；res.sendTime 非空时 showBtn 置 false（标题 textarea 与回执单选进入禁用态），但 getReceiptDetail 不回写 data.sendTime，模板的 v-if="!sendTime" 与 disableEditor 仍只看路由 query。 （证据：`src/views/notice/msgSend.vue#L342-L346`, `src/views/notice/msgSend.vue#L473-L491`）
5. **[created]** 条件：仅在 this.msgId 为空时执行（新建消息分支，与第 4 步互斥） → await this.applyPrefill(ctx) → loadPrefill(this.msgType, {shId, bizId: ctx.bizId, isBatch}) 按消息类型向来源业务取预填的标题/正文/短信模板，成功后 Object.assign(this, prefill)；异常被 catch，console.error 后 $message.warning(e.message || '获取消息内容失败')，保留表单默认值；随后 isBatchSms 时强制 sendMessageMode = SEND_MODE.SMS。；结果：新建消息时表单已按类型带出默认文案与通知方式；预填失败不阻断页面，仅提示。 （证据：`src/views/notice/msgSend.vue#L347`, `src/views/notice/msgSend.vue#L441-L459`）
6. **[created]** 条件：仅在 this.msgType === 41 || this.msgType === 42 || this.isBatchSms 时执行 → 再次 await this.applyPrefill(ctx) 覆盖一次预填，并把 this.contentUrl = this.smsMsg 写入正文（源码注释：即使从消息列表进入编辑也会再预填一次并覆盖正文）。；结果：逾期通知、预警通知与缴费通知「指定人员批量」场景的正文与短信内容以最新预填为准。 （证据：`src/views/notice/msgSend.vue#L350-L354`）
7. **[created]** 条件：仅在 !this.contentUrl && !(prefill && 'contentUrl' in prefill) && xhyStorage.get(this.editorStorageKey) 为真时执行 → 从 xhyStorage 读取 key = `msgSendContent_${this.msgType}` 的本地草稿并回填 contentUrl；当预填显式给了正文（43/44 等）时不回填，避免盖掉业务正文。；结果：刷新或重新进入同一消息类型时恢复上次未提交的正文草稿。 （证据：`src/views/notice/msgSend.vue#L356-L359`, `src/views/notice/msgSend.vue#L299-L301`）
8. **[mounted]** 条件：无条件 → dispatch updateViewsTagTitle：msgType === 51 时把当前路由的页签标题改为「编辑表决」，其余类型改为「消息发送」（path 取 this.$route.path）。；结果：多页签标题与实际消息类型一致，表决场景显示为「编辑表决」。 （证据：`src/views/notice/msgSend.vue#L362-L368`）

## 四、用户核心交互流

### 保存/发送统一入口：表单校验后按发送通道分流（`flow_action_dispatch`）
- **触发入口**：`保存 / 发送 / 立即发送` / `@click="onAction(false)" / @click="onAction(true)"；message-compose 的「立即发送」@click="$emit('send')" 在页面侧绑定 @send="onAction(true)"`（`src/views/notice/msgSend.vue#L50`, `src/views/notice/msgSend.vue#L65-L78`, `src/views/notice/msgSend/components/messageCompose.vue#L45-L53`）
- **前置条件**：按钮出现在 v-if="!sendTime" 分支内（已发送消息不显示保存/发送）；按类型/状态分四套渲染：isSmsOnlyType 只给「发送」；showBtn && isReceipt 给「保存」（且 !isExcelRecipient）+「发送」；isResolve 按 sendState === 10 给「保存」、sendState === 20 给「发送」；其余类型「保存」需 !['sms','password','resource'].includes(typeInfo.submit) && !isRegisteredActivity；操作栏整体需 showActionBar（typeInfo.layout !== 'notice' || isSmsMode）成立；notice 形态改由表单内「立即发送」触发
  1. 条件：无条件（每次点击都先校验） → onAction(isSend) 首行 `if (!this.validateBeforeAction()) return`：sendChannel 为 'sms' 或 'password' 时只走 validateSmsContent（(smsType || isSmsMode) && !userSetText → 提示「请输入自定义短信内容！」并返回 false）；其余通道先 validateTitle（标题为空且非表决 → 「请输入消息标题！」返回 false；表决仅在 sendState === RESOLVE_STATE.EDIT 时提示「请输入表决标题！」但不阻断提交）再 validateBody（正文为空时，表决在非 EDIT 阶段、或 notice 形态视为可选放行，否则提示「请输入表决正文！」/「请输入消息正文！」并返回 false）。 → 结果：校验不通过时只弹提示，不发起任何请求；通过后进入通道分流。 （`src/views/notice/msgSend/mixins/submitMixin.js#L39-L40`, `src/views/notice/msgSend/mixins/formMixin.js#L15-L65`）
  2. 条件：校验通过 → `switch (this.sendChannel)` 分流：'receipt' → await this.submitReceipt(isSend)；'sms' → await this.submitSms()（sendSmsBatch(smsBatch)）；'password' → await this.submitPassword()（sendSmsBatch(sendPassword)）；'resolve' → await this.submitResolve(isSend)；'resource' → await this.submitResource(isSend)；default 打印 '[msgSend] 未配置发送通道：'。sendChannel 计算规则：typeInfo.submit 为 'sms' 或 'password' 时直接用类型通道，否则 isSmsMode ? 'sms' : typeInfo.submit。 → 结果：请求落到与当前消息类型/通知方式匹配的唯一通道，具体请求见各通道子流程。 （`src/views/notice/msgSend/mixins/submitMixin.js#L41-L60`, `src/views/notice/msgSend.vue#L283-L288`）
  3. 条件：提交过程中抛出异常 → catch 中 `if (e === 'cancel' || e === 'close') return`（$confirm 取消不算失败、静默返回）；否则 console.error('[msgSend] 提交失败', e)，仅当 e?.isBusinessError 为真时 $message.warning(e.message)；网络异常本页不提示，但 HTTP 层失败会先被全局 axios 拦截器统一弹出「后台不能连接，请检查网络或联系协会易系统管理员」。 → 结果：用户取消确认框无副作用；后端业务失败由本页弹 errmsg，网络异常只有全局拦截器提示、本页仅记录日志。 （`src/views/notice/msgSend/mixins/submitMixin.js#L61-L67`, `src/plugins/axios.js#L177-L197`）

### 回执/秘信通道：保存消息或先创建再立即发送（`flow_submit_receipt`）
- **触发入口**：`保存 / 发送（回执消息 msgType=3 与秘信通道类型）` / `@click="onAction(false)" / @click="onAction(true)" → submitReceipt(isSend)`（`src/views/notice/msgSend.vue#L65-L66`, `src/views/notice/msgSend/mixins/submitMixin.js#L142-L181`）
- **前置条件**：sendChannel === 'receipt'（msgType 3/1/2/4/5/15/16/18/31/32/41/42/43/44/57/89/94/97 等类型表 submit 为 receipt 的类型，且未切到纯短信方式）；发送时需已有收件人：`isSend && !this.sendUserList.length && !this.registered && this.msgType !== 23 && this.msgType !== 74` 会拦截
  1. 条件：无条件（进入 submitReceipt） → 先做收件人校验（见前置条件，拦截时提示「请选择收件人后再发送！」并 return）；再 await buildReceiptParams() 组装 params：confirmType、contentUrl（await fullTask.setCosUrl 把富文本转存 COS）、title、shId、type、sendType、receiptUserList（带 jobName）；msgType === 5 追加 officialLetterTemplate；导入产生过「不在系统内」名单时 reGetPromptTips() 重算提示语，且仅当 msgType === 3 且提示名单非空时才 await $confirm 二次确认；msgType !== 3 时删除 confirmType、未保存过则补 linkId = this.id；msgId/contentId 存在时带上。buildReceiptParams 返回后，活动报名来源（registered && msgType === 2）还要改写 linkId = questionnaireId || activityId、按 activityType 把 type 改为 16/15/18，receiptUserList 为空时提示「请先选择收件人！」并中止。 → 结果：生成与服务端契约一致的创建/更新参数；回执消息（3）在导入名单产生过「不在系统内」提示时会先弹「发送提示」二次确认，活动报名来源的发送类型被改写为 15/16/18。 （`src/views/notice/msgSend/mixins/submitMixin.js#L142-L148`, `src/views/notice/msgSend/mixins/submitMixin.js#L102-L135`, `src/views/notice/msgSend/mixins/submitMixin.js#L117-L124`, `src/views/notice/msgSend/mixins/submitMixin.js#L157-L164`）
  2. 条件：isSend === false（保存） → await this.$confirm('保存后可在【消息列表】中筛选【未发送】查看，进入详情继续发送！', '确定保存吗？', {type:'warning'})；随后在 withLoading 内调用创建/更新接口（this.msgId ? receiptMessageUpdate : receiptMessageCreate），errno !== 0 抛 bizError，成功后 this.returnBack() 返回上一页，finally 清空 this.contentUrl。（`callId`: notice__msgSend__c005__receiptMessageCreate, notice__msgSend__c006__receiptMessageUpdate） → 结果：消息以「未发送」状态存档并回到来源页，可在消息列表继续编辑发送。 （`src/views/notice/msgSend/mixins/submitMixin.js#L149-L177`）
  3. 条件：isSend === true 且创建/更新接口 errno === 0 → `if (res.data) this.msgId = res.data` 记住新消息 ID，随后 await sendReceiptMessage()：按当前名单组装 receiptUsers / shId / type / smsContent / sendType（msgType === 3 且表格导入时改为过滤后的 receiptUsers + batchId，批号缺失提示「导入名单已失效，请重新导入后再发送！」；msgId 存在时带 id），经 withLoading 发 POST /admin/receiptMessage/send，按 errno 提示 res.errmsg，成功即 returnBack() 返回上一页。（`callId`: notice__msgSend__c007__receiptMessageSend） → 结果：消息发送成功并回退；失败时只提示 errmsg 并停留在本页（finally 仍会清空 contentUrl）。 （`src/views/notice/msgSend/mixins/submitMixin.js#L168-L177`, `src/views/notice/msgSend/mixins/submitMixin.js#L187-L218`）

### 资源通知通道：保存消息或按资源维度直接发送（`flow_submit_resource`）
- **触发入口**：`保存 / 发送（资源通知 msgType=23、培训通知 msgType=74）` / `@click="onAction(false)" / @click="onAction(true)" → submitResource(isSend)`（`src/views/notice/msgSend.vue#L76-L78`, `src/views/notice/msgSend/mixins/submitMixin.js#L225-L250`）
- **前置条件**：sendChannel === 'resource'（类型表 submit 为 resource 的 23/74，且未切到纯短信方式）；资源维度参数来自 created 已解析的 routeCtx.resource（resourceId / courseId / subjectId / subjectType），不再直读 $route
  1. 条件：无条件（进入 submitResource） → await buildReceiptParams() 组装参数（同回执通道，不含 confirmType 字段）；!isSend 时先 $confirm「确定保存吗？」；在 withLoading 内调用创建/更新接口，errno !== 0 抛 bizError 由 onAction 统一提示。（`callId`: notice__msgSend__c008__receiptMessageCreate, notice__msgSend__c009__receiptMessageUpdate） → 结果：消息主体创建/更新完成，拿到 messageId。 （`src/views/notice/msgSend/mixins/submitMixin.js#L226-L239`）
  2. 条件：isSend === false → 直接 this.returnBack() 返回上一页（只保存消息，不触发资源维度发送）。 → 结果：消息以未发送状态回到来源页。 （`src/views/notice/msgSend/mixins/submitMixin.js#L240-L243`）
  3. 条件：isSend === true 且创建/更新接口 errno === 0 → 先记录 this.msgId = res.data，再 await sendResourceMessage()：从 routeCtx.resource 取参数，msgType === 23 时 subjectId = subjectId || resourceId、subjectType = Number(subjectType) || 1；msgType === 74 时 subjectId = courseId、subjectType = 2；连 shId / messageId / sendType 一并 POST /admin/receiptMessage/noticeUsersSend，按 errno 提示 res.errmsg，成功即 returnBack()。（`callId`: notice__msgSend__c010__resourceUsersSend） → 结果：按资源/排桌维度把消息推送到关联收件人并回退到来源页。 （`src/views/notice/msgSend/mixins/submitMixin.js#L244-L246`, `src/views/notice/msgSend/mixins/submitMixin.js#L256-L275`）

### 议事表决：保存表决内容（新增或更新）（`flow_resolve_save`）
- **触发入口**：`保存（表决编辑阶段）` / `@click="onAction(false)"，按钮 v-if="sendState === 10"`（`src/views/notice/msgSend.vue#L70-L73`, `src/views/notice/msgSend/mixins/submitMixin.js#L282-L309`）
- **前置条件**：sendChannel === 'resolve'（msgType=51，typeInfo.layout === 'resolve'）；isSend === false（保存）；表决发送走 sendResolveMsg 的独立流程
  1. 条件：无条件（isSend 为 false 分支） → 组装 params = { content: this.contentUrl, title: this.title, groupId: this.voteGroupId ? this.voteGroupId : 0, shId: this.$getShId(), status: 0 }，准备按 id 是否存在二选一提交。 → 结果：表决内容与分组参数就绪。 （`src/views/notice/msgSend/mixins/submitMixin.js#L287-L295`）
  2. 条件：仅在 this.id 非空（从表决列表「编辑」带 id 进入）时 → params.id = this.id 并 delete params.status，然后 await resolveUpdate(JSON.stringify(params)) → POST /admin/vote/update；按 res.errno 决定 success/warning 提示，errno === 0 时清空 contentUrl 并 returnBack() 返回上一页。（`callId`: notice__msgSend__c011__resolveUpdate） → 结果：已有表决内容被更新并回退到表决列表；失败只提示不跳转。 （`src/views/notice/msgSend/mixins/submitMixin.js#L296-L308`）
  3. 条件：仅在 this.id 为空（新建表决）时 → await resolveAddSend(JSON.stringify(params)) → POST /admin/vote/add；同样按 res.errno 提示，成功后清空 contentUrl 并 returnBack()。（`callId`: notice__msgSend__c012__resolveAddSend） → 结果：新建表决条目成功并回退；errno !== 0 时停留在本页并提示 errmsg。 （`src/views/notice/msgSend/mixins/submitMixin.js#L300-L308`）

### 议事表决：向表决人发送表决通知（`flow_resolve_send`）
- **触发入口**：`发送（表决发送阶段）` / `@click="onAction(true)"，按钮 v-if="sendState === 20"`（`src/views/notice/msgSend.vue#L72`, `src/views/notice/msgSend/mixins/submitMixin.js#L310-L319`）
- **前置条件**：isSend === true 且 sendChannel === 'resolve'；`isSend && !this.sendUserList.length && !this.registered` 时会被拦截
  1. 条件：仅在收件人名单为空且非活动报名来源时 → 立即 $message.warning('请选择表决人后再发送！') 并 return，不发请求（提示语用「表决人」而非「收件人」）。 → 结果：未选表决人时阻止发送。 （`src/views/notice/msgSend/mixins/submitMixin.js#L283-L286`）
  2. 条件：名单非空（或来自活动报名） → toReceiptUserList().map(item => item.userIds) 后 flat().filter(item => !!item) 得到 userIdlist，再经 withLoading 调用 sendResolveMsg({shId: this.$getShId(), userIds: userIdlist.join(',')}, this.voteGroupId) → POST /admin/vote/{voteGroupId}/sendVote；按 res.errno 提示 res.errmsg，成功后 returnBack()。（`callId`: notice__msgSend__c013__sendResolveMsg） → 结果：表决通知按 userIds 群发成功并回退到表决列表；失败只提示并留在本页。 （`src/views/notice/msgSend/mixins/submitMixin.js#L311-L318`）

### 短信通道：群发自定义短信（登录提醒/短信通知/密码通知/切短信方式）（`flow_sms_send`）
- **触发入口**：`发送（纯短信类型只有该按钮；其它类型选「短信」通知方式后也可发送）` / `@click="onAction(true)" → submitSms()/submitPassword() → sendSmsBatch(api)`（`src/views/notice/msgSend.vue#L61-L63`, `src/views/notice/msgSend/mixins/submitMixin.js#L322-L366`）
- **前置条件**：sendChannel 为 'sms'（类型表 submit 为 sms 的 6/7，或任意类型把通知方式切成 SEND_MODE.SMS=2）或 'password'（msgType=8 密码通知）；showSmsBody 成立（typeInfo.layout === 'sms' || isSmsMode）才会渲染 sms-phone 短信区
  1. 条件：无条件 → sendSmsBatch 先做两条内容校验：`if (this.smsType && !this.userSetText)` 与 `if (this.isSmsMode && !this.userSetText)` 均提示「请输入自定义短信内容！」；随后 await buildSmsRecipients() 组装 recipients——isSmsMode 时遍历 activityUserList/sendUserList 逐成员取 userId/mobile（掩码手机号不下发）并补 memberId/offerId，msgType === 7 && isExcelRecipient 时按行替换 #{变量} 并走异常名单确认、缺 importBatchId 提示「导入名单已失效，请重新导入后再发送！」；手动方式同理；名单为空提示「可发送人员为0人，请核对人员信息后重试！」并中止。 → 结果：得到逐行收件人数组与资源变量，否则中止发送。 （`src/views/notice/msgSend/mixins/submitMixin.js#L337-L345`, `src/views/notice/msgSend/mixins/submitMixin.js#L394-L470`）
  2. 条件：recipients 非空 → 组装 requestParams = {shId, type: 13, content: this.userSetText, recipients, ...resourceVar}；从表格导入批次发送时带 batchId，否则带 sendType；smsBatch 额外加 groupSend = true（服务端据此落短信批次，密码短信不加）；经 withLoading 调用 api（src/api/sms.js#smsBatch 或 src/api/sms.js#sendPassword），按 errno 提示 res.errmsg，成功后 returnBack()，finally 清空 contentUrl。 → 结果：短信/密码短信群发成功并回退来源页；失败提示 errmsg 留在本页。 （`src/views/notice/msgSend/mixins/submitMixin.js#L344-L365`）

### 切换通知方式（秘信 / 秘信（仅微信）/ 短信）（`flow_change_channel`）
- **触发入口**：`通知方式（单选：秘信、秘信（仅微信）、短信）` / `@change="$emit('change-channel', $event)" → 页面 changeRegisterCustomType(val)`（`src/views/notice/msgSend/components/messageCompose.vue#L31-L39`, `src/views/notice/msgSend.vue#L46`, `src/views/notice/msgSend.vue#L499-L511`）
- **前置条件**：typeInfo.channels 非空才渲染「通知方式」行；channelOptions 由 typeInfo.channels 过滤（回执消息 3 用 CHANNEL_NO_SMS，没有短信选项）；单选框 :value="sendMessageMode" + @input 同步回页面
  1. 条件：val === 3（切到「秘信（仅微信）」） → this.$confirm('通知方式改为秘信（仅微信），未在小程序中订阅消息的用户将无法收到通知，是否确定？', '提示', {confirmButtonText:'确定', cancelButtonText:'取消', closeOnClickModal:false, type:'warning'})；用户点取消（catch）时把 sendMessageMode 还原为 SEND_MODE.SECRET 并 $message.success('已还原通知方式')。 → 结果：仅微信方式需二次确认，取消则回退到秘信方式。 （`src/views/notice/msgSend.vue#L499-L510`）
  2. 条件：val !== 3（秘信或短信） → 无确认框，sendMessageMode 由 @input 直接写回页面 data，sendChannel / isSmsMode / showSmsBody / showRichBody 等计算属性随之重算。 → 结果：界面即时切换短信区/富文本区的显示，后续保存/发送走对应通道。 （`src/views/notice/msgSend.vue#L222-L288`, `src/views/notice/msgSend/components/messageCompose.vue#L320-L322`）

### 活动报名：切换消息类型并加载投票/问卷列表（`flow_change_activity_type`）
- **触发入口**：`消息类型（默认(仅显示消息正文) / 投票评选 / 问卷调查 / 信息收集）` / `@change="$emit('change-activity')" → 页面 changeActivityType()`（`src/views/notice/msgSend/components/messageCompose.vue#L88-L101`, `src/views/notice/msgSend.vue#L49`）
- **前置条件**：isRegisteredActivity && isSecretMode 成立（活动报名来源且当前是秘信方式），否则整块「消息类型 + 消息内容」卡片不渲染；activityType 由 el-select @input 同步到页面 data
  1. 条件：无条件（每次选择都先清空已选问卷） → changeActivityType() 先把 this.questionnaireId 置为空串避免残留旧关联，然后调用 getQuestionList()；getQuestionList 首行 `if (![1, 2, 3].includes(this.activityType)) return;`，选中「默认(仅显示消息正文)」（0）时不发请求。 → 结果：切回默认类型时「消息内容」区提示「默认 仅显示消息正文」，不产生请求。 （`src/views/notice/msgSend.vue#L415-L421`, `src/views/notice/msgSend/components/messageCompose.vue#L104-L115`）
  2. 条件：this.activityType ∈ [1, 2, 3] → 按 typeMap {1: 2, 2: '', 3: 4} 映射查询类型，调用 questionList({shId: this.$getShId(), page: 1, limit: 1000, type: typeMap[this.activityType]}) → GET /admin/questionnaire/questionnaireList；errno !== 0 时 $message.warning(res.errmsg)，成功把 res.list 写入 qList 供「消息内容」下拉展示。（`callId`: notice__msgSend__c003__questionList） → 结果：「消息内容」下拉拿到对应的投票/问卷/信息收集列表，选中项写入 questionnaireId 并在发送时作为 linkId 提交。 （`src/views/notice/msgSend.vue#L420-L434`）

### 切换收件人方式并通过表格导入名单（`flow_recipient_import`）
- **触发入口**：`收件人（手动选择 / 表格导入）→ 上传文件` / `@change="handleRecipientSelectChange"；@click="clickUpload"`（`src/views/notice/msgSend/components/messageCompose.vue#L69-L84`）
- **前置条件**：showRecipientSelect 成立（msgType === 3 回执消息 或 msgType === 7 短信通知），否则不渲染收件人单选；「上传文件」与 member-import 只在 isExcelRecipient（recipientSelect === 2）时渲染
  1. 条件：切换收件人方式后触发 handleRecipientSelectChange → handleRecipientSelectChange 按 msgType 分流 emit：msgType === 3 抛 'change-receipt' → 页面 changeReceiptSelect() 清空 contentUrl / insertArr / importBatchId / popverPromptArr 与提示语，并调用 msgUserList 的 clearAll() 后 setRecipientMode(isExcelRecipient)；否则抛 'change-recipient' → changeMessageReceipt() 清空 userSetText / insertArr 与名单后同样 setRecipientMode。 → 结果：切方式时旧名单与旧批次号一起失效，避免拿旧批次发新名单。 （`src/views/notice/msgSend/components/messageCompose.vue#L438-L440`）
  2. 条件：点击「上传文件」（表格导入方式下） → clickUpload() 调用 this.$refs.memberImport.clickImport() 打开共享导入组件（importType="smsImport"）选择 Excel；组件本身不占位，只负责弹窗与解析。 → 结果：导入弹窗打开，等待用户选择文件。 （`src/views/notice/msgSend/components/messageCompose.vue#L81-L84`, `src/views/notice/msgSend/components/messageCompose.vue#L428-L432`）
  3. 条件：导入成功（member-import 抛 importSuccess） → 组件 @importSuccess="$emit('import-success', $event)"，页面 @import-success="handleImportSuccess" 再分流：msgType === 7 → messageImportSuccess（insertArr = headList、importBatchId = batchId，按『手机号码』去重且至多保留 5000 条，兼容旧扁平结构）；其余类型 → importSuccess（insertArr = headList、importBatchId = batchId、popverPromptArr 重置、名单经 mapImportRows 归一，并标记不在系统内的行用于发送前提示）。名单回写通过 msgUserList 的 @update:sendUserList 同步到页面 sendUserList。 → 结果：表格名单与表头变量落入页面，「插入」行改用表头字段作为可插入变量，后续发送按名单/批次执行。 （`src/views/notice/msgSend/mixins/recipientMixin.js#L113-L119`, `src/views/notice/msgSend/mixins/recipientMixin.js#L74-L105`, `src/views/notice/msgSend/mixins/recipientMixin.js#L45-L68`, `src/views/notice/msgSend.vue#L12-L16`）

### 缴费通知生成公函：上传模板并插入附件链接（`flow_official_letter`）
- **触发入口**：`生成公函` / `@click="showOfficialLetter()"，按钮 v-if="msgType === 5" 且位于 v-if="!sendTime" 内`（`src/views/notice/msgSend.vue#L59`, `src/views/notice/msgSend/components/officialLetterDrawer.vue#L10-L19`）
- **前置条件**：msgType === 5（缴费通知）且消息未发送（sendTime 为空）；抽屉由页面 official-letter-drawer 标签以 :visible.sync 控制
  1. 条件：无条件 → showOfficialLetter() 把 officialLetterObj.vis 置 true，并把当前正文快照写入 officialLetterObj.content 供抽屉内预览，打开右侧 580px 抽屉。 → 结果：公函抽屉打开，展示模板上传区与正文预览叠层。 （`src/views/notice/msgSend.vue#L395-L398`, `src/views/notice/msgSend.vue#L86-L91`）
  2. 条件：点击「上传公函模板」（el-upload 的 :http-request 自定义上传） → 先经 :before-upload="beforeUploadMixin" 做图片格式/大小校验，再由 httpRequestCos({file, onSuccess, onError}) 调用 cosUploadFileObj({filePath: file, typeName: 'sms', type: 'temp'}) 上传到 COS 临时目录；成功 onSuccess → uploadSuccess 通过 @update:letterTemplate 回写模板地址，失败 console.error + $message.error('公函模板上传失败，请重试')。 → 结果：得到公函模板图片地址，抽屉内出现模板底图与正文叠加预览。 （`src/views/notice/msgSend/components/officialLetterDrawer.vue#L92-L110`, `src/views/notice/msgSend/components/officialLetterDrawer.vue#L57`）
  3. 条件：点击「添加为附件」 → 抽屉 @click="$emit('add')" → 页面 insertOfficialLetter()：模板为空时 $message.warning('请上传公函模板！') 并终止；正文已包含 official="xhy_official_flag" 的下载链接时只关闭抽屉（防重复插入），否则把 '<br/><a official="xhy_official_flag" style="color: #0099FF;">点击下载附件</a>' 追加到 contentUrl 末尾，关闭抽屉并把模板地址记录到 officialLetterTemplate（发送时随 params.officialLetterTemplate 提交）。 → 结果：正文末尾插入可下载的公函附件链接，抽屉关闭；重复点击不会重复插入。 （`src/views/notice/msgSend/components/officialLetterDrawer.vue#L48-L49`, `src/views/notice/msgSend.vue#L400-L413`）
  4. 条件：点击「取消」或触发 :before-close → 抽屉 $emit('update:visible', false)（handleBeforeClose 同样先抛 update:visible 再执行 done），父页面 officialLetterObj.vis 置 false 关闭抽屉，正文与模板地址保持不变。 → 结果：取消不产生任何正文改动。 （`src/views/notice/msgSend/components/officialLetterDrawer.vue#L49`, `src/views/notice/msgSend/components/officialLetterDrawer.vue#L86-L89`）

### 在正文或短信正文中插入变量/短链（`flow_insert_variable`）
- **触发入口**：`插入（变量条）与短信手机壳的「链接」` / `@insert="insertContent"（正文）/ @insert="insert"（短信插槽）/ @confirmShortLink="insert"`（`src/views/notice/msgSend/components/messageCompose.vue#L120-L125`, `src/views/notice/msgSend/components/messageCompose.vue#L144-L157`）
- **前置条件**：正文插入行 showInsertRow 成立：showRichBody 为真（layout 为 rich/both/resolve 且非短信方式），且（表格导入时 insertOptions.length > 0，手动方式时 typeInfo.vars.length > 0）；短信插入条需 showSmsBody 成立；「链接」入口另需 showDefaultInsert（isSmsEditable && isManualRecipient && msgType !== 8）
  1. 条件：点击「插入」行的某个变量 → insert-var-bar 抛 @insert=value（形如 #{username}），折叠子组件 message-compose 的 insertContent(value) 调用 this.$refs.editor.insetContent(value) 在 135Editor 富文本光标处插入占位符；变量清单由 insertOptions 统一生成：表格导入取上传表头 insertArr，msgType === 8 只给「单位名称/登录密码」，其余固定「单位/姓名/会员等级」，msgType === 23 追加「行号/列号」（会议排桌，否则「组名/座位」），41/42 与 5+批量追加「到期日期」，msgType === 5 追加「会费金额」。 → 结果：占位符写入正文，发送时由服务端替换为对应会员的单位/姓名/会员等级等真实值。 （`src/views/notice/msgSend/components/messageCompose.vue#L129-L140`, `src/views/notice/msgSend/components/messageCompose.vue#L361-L407`, `src/views/notice/msgSend/components/messageCompose.vue#L446-L448`）
  2. 条件：短信区插入（sms-phone 的 #insert 插槽，smsInsertOptions 非空） → 同一 insert-var-bar 组件以 smsInsertOptions 渲染（手动方式按 SMS_VAR_KEYS = ['companyName','username','jobName','password','tableName','groupNo'] 过滤，表格导入直接用表头字段，默认模板只读时为空数组），点击后把变量插入短信正文。 → 结果：短信正文落入服务端可替换的占位符（不会被替换的变量被过滤掉）。 （`src/views/notice/msgSend/components/messageCompose.vue#L144-L152`, `src/views/notice/msgSend/components/messageCompose.vue#L173-L173`, `src/views/notice/msgSend/components/messageCompose.vue#L393-L400`）
  3. 条件：仅在 showDefaultInsert 成立时，点击「链接」 → wx-short-link 以 <el-link title="插入链接，点击跳转小程序页面">链接</el-link> 作为触发器，确认短链后抛 @confirmShortLink=insert，把小程序短链插入短信正文；同时 #tip 插槽展示「插入单位、姓名、会员等级…插入链接，用户打开链接可跳转至对应小程序页面」提示。 → 结果：短信正文带上可跳转小程序页面的短链。 （`src/views/notice/msgSend/components/messageCompose.vue#L146-L156`, `src/views/notice/msgSend/components/messageCompose.vue#L353-L355`）

### 返回上一页（`flow_return_back`）
- **触发入口**：`返 回` / `@click="returnBack"，按钮位于操作栏末位且 v-if="showActionBar"`（`src/views/notice/msgSend.vue#L82`）
- **前置条件**：整页 v-if="msgType" 成立；操作栏 div 受 v-if="showActionBar" 控制（notice 形态且非短信方式时整栏含返回按钮都不渲染）
  1. 条件：无条件 → returnBack() 先 this.$closeTagView() 关闭当前多页签，再 this.$router.go(-1) 回退一个历史记录；保存/发送成功后的自动返回也复用同一方法。 → 结果：回到进入本页前的来源页（发送通知卡片页、消息列表、表决列表等）；离开前 beforeDestroy 会把正文写入本地草稿。 （`src/views/notice/msgSend.vue#L493-L496`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `notice__msgSend__c001__getResolveDetail` | 初始化/加载 | `GET /admin/vote/{*}/detail` | `03f92cd4d80d93a0d6c1a0cdc15c6d75dbdff5091a7977b46763f886165ff540` | - | `src/views/notice/msgSend.vue#L380` |
| `notice__msgSend__c002__resolveMessageUsers` | 初始化/加载 | `GET /admin/vote/{*}/messageUsers` | `f9257ee6042ea4b669eb052a71ad7c14bc2b83eb02e0df37545877aef0491ffa` | - | `src/views/notice/msgSend.vue#L388` |
| `notice__msgSend__c003__questionList` | getQuestionList | `GET /admin/questionnaire/questionnaireList` | `382f333a5b3255a52f0bb4ab91334dcdb5c85ad2cbfdf8769318d72dd76b22af` | if (![1, 2, 3].includes(this.activityType)) return; | `src/views/notice/msgSend.vue#L424-L429` |
| `notice__msgSend__c004__receiptMessageDetail` | 初始化/加载 | `GET /admin/receiptMessage/detail` | `24d4c72ee4c76333d0b96e7341d41f5175d03033f014cf76e950b3c7e42343e0` | - | `src/views/notice/msgSend.vue#L474` |
| `notice__msgSend__c005__receiptMessageCreate` | submitReceipt | `POST /admin/receiptMessage/create` | `3cdafd06e047aaf49cfb6439434520e50d396c15b5d0852fd850198a992db433` | else of if (this.msgId) | `src/views/notice/msgSend/mixins/submitMixin.js#L169` |
| `notice__msgSend__c006__receiptMessageUpdate` | submitReceipt | `POST /admin/receiptMessage/update` | `77b956333cd1c4a2b8264065d59c8a205b1b201beafbca3c9faf2933438b8fae` | if (this.msgId) | `src/views/notice/msgSend/mixins/submitMixin.js#L169` |
| `notice__msgSend__c007__receiptMessageSend` | sendReceiptMessage | `POST /admin/receiptMessage/send` | `005d2acc12a1fcdf9c8125fcf49e41a89a979b9f305a9124546bf0dcc17661d6` | - | `src/views/notice/msgSend/mixins/submitMixin.js#L215` |
| `notice__msgSend__c008__receiptMessageCreate` | submitResource | `POST /admin/receiptMessage/create` | `3cdafd06e047aaf49cfb6439434520e50d396c15b5d0852fd850198a992db433` | else of if (this.msgId) | `src/views/notice/msgSend/mixins/submitMixin.js#L238` |
| `notice__msgSend__c009__receiptMessageUpdate` | submitResource | `POST /admin/receiptMessage/update` | `77b956333cd1c4a2b8264065d59c8a205b1b201beafbca3c9faf2933438b8fae` | if (this.msgId) | `src/views/notice/msgSend/mixins/submitMixin.js#L238` |
| `notice__msgSend__c010__resourceUsersSend` | sendResourceMessage | `POST /admin/receiptMessage/noticeUsersSend` | `ad2c4dfdf0f512f9b32e81ffd8a6cefbe2e72318e284ff3340a089c8a935bfad` | - | `src/views/notice/msgSend/mixins/submitMixin.js#L272` |
| `notice__msgSend__c011__resolveUpdate` | submitResolve | `POST /admin/vote/update` | `41cd68cbf5cffe175f6f0f38516c870582675c375e98761921a72f23321720c2` | if (!isSend) ; if (this.id) | `src/views/notice/msgSend/mixins/submitMixin.js#L299` |
| `notice__msgSend__c012__resolveAddSend` | submitResolve | `POST /admin/vote/add` | `25b97b3a4138ee2425e2e177d459d263bfd98d7fc84e4388dc6fa3368b4302c4` | if (!isSend) ; else of if (this.id) | `src/views/notice/msgSend/mixins/submitMixin.js#L301` |
| `notice__msgSend__c013__sendResolveMsg` | submitResolve | `POST /admin/vote/{*}/sendVote` | `dfb8c1aff47341897c4692c7c6b51882d07d6d423ed22dbb20a023f58b9f1b26` | if (isSend && !this.sendUserList.length && !this.registered) { return this.$message.warning('请选择表决人后再发送！') ; if (!isSend) { const params = { content: this.contentUrl, title: thi... | `src/views/notice/msgSend/mixins/submitMixin.js#L313-L316` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `notice__msgSend__c001__getResolveDetail` | `data.title` | `title` | 是 | - | `src/views/notice/msgSend.vue#L383` |
| `notice__msgSend__c001__getResolveDetail` | `data.content` | `content` | 是 | - | `src/views/notice/msgSend.vue#L385` |
| `notice__msgSend__c003__questionList` | `data.list` | `list` | 是 | - | `src/views/notice/msgSend.vue#L432` |
| `notice__msgSend__c004__receiptMessageDetail` | `data.title` | `title` | 是 | - | `src/views/notice/msgSend.vue#L478` |
| `notice__msgSend__c004__receiptMessageDetail` | `data.contentUrl` | `contentUrl` | 是 | - | `src/views/notice/msgSend.vue#L479` |
| `notice__msgSend__c004__receiptMessageDetail` | `data.content` | `content` | 是 | - | `src/views/notice/msgSend.vue#L479` |
| `notice__msgSend__c004__receiptMessageDetail` | `data.confirmType` | `confirmType` | 是 | - | `src/views/notice/msgSend.vue#L480` |
| `notice__msgSend__c004__receiptMessageDetail` | `data.contentId` | `contentId` | 是 | - | `src/views/notice/msgSend.vue#L481` |
| `notice__msgSend__c004__receiptMessageDetail` | `data.sendTime` | `sendTime` | 是 | - | `src/views/notice/msgSend.vue#L482` |
| `notice__msgSend__c004__receiptMessageDetail` | `data.sendType` | `sendType` | 是 | - | `src/views/notice/msgSend.vue#L483` |
| `notice__msgSend__c004__receiptMessageDetail` | `data.sendType` | `sendType` | 是 | - | `src/views/notice/msgSend.vue#L484` |
| `notice__msgSend__c004__receiptMessageDetail` | `data.receiptSendUserVOList` | `receiptSendUserVOList` | 是 | - | `src/views/notice/msgSend.vue#L486` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__msgUserList__msgUserList`（`src/components/msgUserList/msgUserList.vue`，确定性：`conditional`）
  - `comp__components__memberImport__memberImport`（`src/components/memberImport/memberImport.vue`，确定性：`conditional`）
  - `comp__components__insertVarBar__insertVarBar`（`src/components/insertVarBar/insertVarBar.vue`，确定性：`conditional`）
  - `comp__components__135Editor`（`src/components/135Editor.vue`，确定性：`conditional`）
  - `comp__components__smsPhone__smsPhone`（`src/components/smsPhone/smsPhone.vue`，确定性：`conditional`）
  - `comp__components__vis__wxShortLink`（`src/components/vis/wxShortLink.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/notice/msgSend.vue#L495`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__msgUserList__msgUserList`：页面左侧常驻收件人选择器 msgUserList（v-if="sendState !== 10"），接收 :defaultHidden / :initialSendUserList / :routeQuery / :mobileDis，通过 @update:sendUserList 回写名单、@activityUserList 回写活动报名名单；recipientMixin 还调用其 clearAll() 与 setRecipientMode()。（`src/views/notice/msgSend.vue#L12-L16`, `src/views/notice/msgSend/mixins/recipientMixin.js#L138-L157`）
- **[shared_component_open]** `comp__components__memberImport__memberImport`：表格导入名单的弹窗组件（importType="smsImport"），通过 ref="memberImport" + clickImport() 唤起，importSuccess 事件经 $emit('import-success') 交给页面 handleImportSuccess 落地。（`src/views/notice/msgSend/components/messageCompose.vue#L83`, `src/views/notice/msgSend/components/messageCompose.vue#L428-L432`）
- **[shared_component_open]** `comp__components__insertVarBar__insertVarBar`：富文本「插入」行与短信手机壳插槽共用同一变量条组件，:options 来自 insertOptions / smsInsertOptions，@insert 分别回调 insertContent 与插槽内的 insert。（`src/views/notice/msgSend/components/messageCompose.vue#L120-L125`, `src/views/notice/msgSend/components/messageCompose.vue#L146-L151`）
- **[shared_component_open]** `comp__components__135Editor`：富文本正文编辑器（tagName Editor，ref="editor"），v-if="showComposeForm" + v-show="showRichBody"，接收 configHeight / disableEditor / value，@input 通过 v-model 回写 contentUrl，插入变量时调用其 insetContent(value)。（`src/views/notice/msgSend/components/messageCompose.vue#L129-L140`, `src/views/notice/msgSend/components/messageCompose.vue#L446-L448`）
- **[shared_component_open]** `comp__components__smsPhone__smsPhone`：短信正文手机壳（v-if="showSmsBody"），接收 :editable / :text 并 v-model 回写 smsText，提供 #insert 变量插槽与 #tip 说明文案，字数与计费条数由组件内部计算。（`src/views/notice/msgSend/components/messageCompose.vue#L144-L157`）
- **[shared_component_open]** `comp__components__vis__wxShortLink`：短信正文插入短链的组件（v-if="showDefaultInsert"），确认后抛 @confirmShortLink，把小程序短链插入短信文本。（`src/views/notice/msgSend/components/messageCompose.vue#L148-L150`）
- **[file_upload_cos]** `src/api/cos.js#cosUploadFileObj（typeName: 'sms', type: 'temp'）`：公函模板图片经 el-upload 的 :http-request=httpRequestCos 直传 COS 临时目录，成功后回写 letterTemplate；失败提示「公函模板上传失败，请重试」。（`src/views/notice/msgSend/components/officialLetterDrawer.vue#L92-L105`, `src/views/notice/msgSend/components/officialLetterDrawer.vue#L57`）
- **[vuex_write]** `Vuex:viewsTag（dispatch:updateViewsTagTitle）`：mounted 中按 msgType 是否为 51 把当前路由页签标题改成「编辑表决」或「消息发送」，path 取 $route.path。（`src/views/notice/msgSend.vue#L362-L368`）
- **[storage_write]** `xhyStorage:msgSendContent_${msgType}`：beforeDestroy 时若 contentUrl 非空则 xhyStorage.set 落本地草稿，否则 xhyStorage.remove 清理；created 第 7 步按同一 key 恢复草稿。（`src/views/notice/msgSend.vue#L369-L375`, `src/views/notice/msgSend.vue#L356-L359`）
- **[route_navigation]** `$router.go(-1)（returnBack）`：用户点「返 回」或保存/发送成功后，统一走 returnBack：$closeTagView() 关页签 + $router.go(-1) 回退到来源页。（`src/views/notice/msgSend.vue#L493-L496`）
- **[api_mutation]** `/admin/receiptMessage/send、/admin/receiptMessage/noticeUsersSend`：保存/发送对本页数据是写操作：回执通道先建/改消息再调 send，资源通知通道先建/改消息再按资源维度调 noticeUsersSend。（`src/views/notice/msgSend/mixins/submitMixin.js#L215`, `src/views/notice/msgSend/mixins/submitMixin.js#L272`）
- **[api_mutation]** `/admin/vote/update、/admin/vote/add、/admin/vote/{*}/sendVote`：议事表决（msgType=51）的保存与发送分别写 /vote/update、/vote/add 与 /vote/{voteGroupId}/sendVote。（`src/views/notice/msgSend/mixins/submitMixin.js#L299-L316`）

- **边界/异常**：URL 未携带 msgType（或 msgType 非数字，Number(query.msgType) 为 0） → created 中 `if (!this.msgType) return` 提前结束，不发任何请求；模板外层 v-if="msgType" 使整页空白，不渲染收件人、编辑区与操作栏。（`src/views/notice/msgSend.vue#L333`, `src/views/notice/msgSend.vue#L9`）
- **边界/异常**：打开的是一条已发送/已冻结的消息（两个独立信号，需分别看） → ① 路由 query 带非空 sendTime 时：created 把它写入 data，模板 v-if="!sendTime" 整块隐藏保存/发送，操作栏只剩「返 回」（且 showActionBar 仍须为真）；setUeditorConfig 的 !!id && !!sendTime 也会把 disableEditor（富文本只读）置 true——但应用内各入口 push 时都不带非空 sendTime，只有手工构造 URL 才会命中。② 走 msgId 拉详情时：getReceiptDetail 的 showBtn = !res.sendTime 只让标题 textarea 与回执单选 :disabled="!showBtn" 禁用，且不回写 data.sendTime，模板的 !sendTime 与 disableEditor 仍按路由 query 判断（富文本此时并未只读）。（`src/views/notice/msgSend.vue#L58`, `src/views/notice/msgSend.vue#L82`, `src/views/notice/msgSend.vue#L469`, `src/views/notice/msgSend.vue#L482`）
- **边界/异常**：纯短信类型（msgType 为 6/7/8，typeInfo.layout === 'sms'） → showActionBar 为真但 isSmsOnlyType 分支只渲染「发送」按钮，没有「保存」；messageCompose 里 showComposeForm 为 false，标题/通知方式/正文都不渲染，只显示 sms-phone 短信区。（`src/views/notice/msgSend.vue#L61-L63`, `src/views/notice/msgSend/components/messageCompose.vue#L303-L309`, `src/views/notice/msgSend/components/messageCompose.vue#L320-L322`）
- **边界/异常**：notice 形态类型（如 1 新闻通知、15/16、89/94）且当前不是短信方式 → showActionBar = typeInfo.layout !== 'notice' || isSmsMode 为 false，右侧整栏连「返 回」一起不渲染；发送改由表单内的「立即发送」按钮触发 onAction(true)。（`src/views/notice/msgSend.vue#L236-L238`, `src/views/notice/msgSend.vue#L56`, `src/views/notice/msgSend/components/messageCompose.vue#L45-L53`）
- **边界/异常**：表决进入 sendState === 20（内容已冻结、只管理发送） → 收件人区正常渲染（v-if="sendState !== 10"），编辑区 div 被 v-show="sendState !== 20" 隐藏；操作栏只剩「发送」（v-if="sendState === 20"）与「返 回」。（`src/views/notice/msgSend.vue#L12`, `src/views/notice/msgSend.vue#L19`, `src/views/notice/msgSend.vue#L70-L73`）
- **边界/异常**：回执消息（msgType=3）选了表格导入但 importBatchId 已失效 → sendReceiptMessage 中 `if (!this.importBatchId) return this.$message.warning('导入名单已失效，请重新导入后再发送！')`，不调用 /receiptMessage/send；短信通道下 buildSmsRecipients 有同样拦截。（`src/views/notice/msgSend/mixins/submitMixin.js#L208-L212`, `src/views/notice/msgSend/mixins/submitMixin.js#L440-L443`）
- **边界/异常**：短信通道最终收件人为 0 人 → buildSmsRecipients 末尾 `if (!recipients.length)` → $message.warning('可发送人员为0人，请核对人员信息后重试！') 返回 null，sendSmsBatch 直接 return，不发请求。（`src/views/notice/msgSend/mixins/submitMixin.js#L466-L470`, `src/views/notice/msgSend/mixins/submitMixin.js#L340-L342`）
- **边界/异常**：表格导入名单超过 5000 行 → takeImportRowsWithUniqueKey 按去重键只保留至多 MAX_IMPORT_ROWS(5000) 条，并 $message.warning 提示「导入文件中共有 N 条记录，超出上限，仅保留至多 5000 条不重复记录…请分批导入其余数据」。（`src/views/notice/msgSend/mixins/recipientMixin.js#L10`, `src/views/notice/msgSend/mixins/recipientMixin.js#L21-L39`）
- **边界/异常**：用户取消 $confirm（保存确认、不在系统内名单确认、仅微信方式确认） → Promise 被 reject 为 'cancel'/'close'，onAction 的 catch 中 `if (e === 'cancel' || e === 'close') return` 静默返回，不提示失败、不产生脏数据；切「仅微信」的通知方式取消时额外还原为 SEND_MODE.SECRET。（`src/views/notice/msgSend/mixins/submitMixin.js#L61-L67`, `src/views/notice/msgSend.vue#L506-L509`）
- **边界/异常**：缴费通知重复点击「添加为附件」 → insertOfficialLetter 先用 content.includes(officialHtml) 判断，已存在 official="xhy_official_flag" 的下载链接时只关闭抽屉不重复追加。（`src/views/notice/msgSend.vue#L404-L411`）
- **边界/异常**：服务端返回 errno !== 0 → 各请求按渠道分别处理：详情类只 $message.warning(res.errmsg) 并保留原值；提交类通过 bizError 抛出后由 onAction 统一 $message.warning(e.message)；只有 errno === 0 才 returnBack() 关闭页面，失败时停留在本页便于修改重试。（`src/views/notice/msgSend/mixins/submitMixin.js#L168-L177`, `src/views/notice/msgSend/mixins/submitMixin.js#L216-L217`, `src/views/notice/msgSend.vue#L381-L385`）
- **边界/异常**：详情/问卷等 fire-and-forget 请求在 HTTP 层失败（断网、非 2xx） → created 里的 getResolveDetail()（内部两个 .then 均无 .catch）、getReceiptDetail(msgId)（async 方法被调用处直接丢弃返回 Promise）、以及 changeActivityType 触发的 getQuestionList()（.then 无 .catch）都不 await 也不 catch：HTTP 层失败时 reject 未被捕获，业务 errno 分支走不到，页面不做任何本地提示；用户只看到全局 axios 拦截器弹出的「后台不能连接，请检查网络或联系协会易系统管理员」。（`src/views/notice/msgSend.vue#L340`, `src/views/notice/msgSend.vue#L345`, `src/views/notice/msgSend.vue#L379-L393`, `src/views/notice/msgSend.vue#L420-L434`, `src/views/notice/msgSend.vue#L473-L491`, `src/plugins/axios.js#L177-L197`）
- **边界/异常**：消息类型不在 messageTypes.js 类型表内（如后端新增未登记类型） → getMessageTypeInfo 回落到 DEFAULT_TYPE_INFO（layout 'rich'、channels null、submit 'receipt'、vars 为基础变量），页面按富文本 + 回执通道渲染；开发环境另会 console.warn 提示类型表缺登记。（`src/views/notice/msgSend/messageTypes.js#L56-L82`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：收件人选择、导入与编辑控件的行为封装在共享组件内、本页只通过 props/事件与 ref 方法交互：msgUserList（内部另有 getTagGroupList/createGroup/saveGroupUser 等 3 个接口，暴露 clearAll/setRecipientMode）、memberImport（12 个导入相关接口，暴露 clickImport，导入类型 smsImport）、135Editor（insetContent）、smsPhone、wxShortLink（iconActivityList/getShortLink 2 个接口）。（`src/views/notice/msgSend.vue#L12-L16`, `src/views/notice/msgSend/components/messageCompose.vue#L81-L84`, `src/views/notice/msgSend/components/messageCompose.vue#L129-L157`）
- **[runtime_dependent]**（`refId=None`）：新建消息的默认标题/正文由 applyPrefill → ./msgSend/prefill.js 的 loadPrefill 按 msgType 与 bizId 向不同来源业务取数，其内部接口不属于本页 apiCalls 契约；预填结果取决于来源业务数据是否存在，失败只提示「获取消息内容失败」并保留空表单。（`src/views/notice/msgSend.vue#L441-L459`）
- **[other]**（`refId=None`）：短信通道的 smsBatch / sendPassword 实际由 submitMixin 在 send 前调用，未展开在本页页面级 apiCalls 中。（`src/views/notice/msgSend/mixins/submitMixin.js#L6-L18`, `src/views/notice/msgSend/mixins/submitMixin.js#L142-L150`）
