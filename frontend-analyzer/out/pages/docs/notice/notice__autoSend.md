# `/notice/autoSend` — 消息通知 > 自动发送

- **`pageId`**：`notice__autoSend` · **菜单域**：`notice` · **路由类型**：`page` · **复杂度**：`COMPLEX`
- **入口组件**：`src/views/notice/autoSend.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L837-L844`

## 一、页面概览

「自动发送」页（/notice/autoSend）位于「消息通知 -> 自动发送」，集中管理协会各类消息事项（会员到期提醒、缴费通知、生日祝福、证书提醒等）的自动发送开关、触发时间、通知发送对象与通知内容。首屏在 created 中用 await Promise.all([getList(), loadAutoSmsSwitch()]) 并发拉取 GET /admin/message/config/list 与 GET /admin/message/config/autoSmsSwitch，表格每行提供自动发送开关与内容编辑抽屉（内嵌 smsEditor），并按 msgType 分支提供触发时间弹窗与「设置」弹窗（普通事项配置通知发送人、msgType === 4 配置生日短信发送对象）。所有写操作分别落到 POST /admin/message/config/updateConfig（保存内容/改发送对象/开关）与 POST /admin/message/config/updateRuleDays（改触发天数）。msgType === 6 的行用 router-link 跳到「证书模板」页 /cert/certList（cert__certList）。左侧菜单显隐由后端 res.path 动态重算，路由准入只校验登录态与 meta.adminPerm。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「消息通知 -> 自动发送」进入 /notice/autoSend；也支持已登录管理员直接输入 URL 访问。页面不读取 query/params，加载后立即展示本协会全部消息事项配置。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/notice/autoSend`） · 静态隐藏：`False`
- 静态路由表声明为 asyncRouterMap 普通二级路由（hiddenInMenu=false、staticHidden=false），未设置 meta.adminPerm，仅 meta.title='自动发送'
- 左侧导航显隐在运行时由 permission.js 第 42-49 行按后端返回的菜单路径重算：checkPathExistence 命中 /notice/autoSend 时 child.meta.hidden 为 false（菜单显示），后端未下发该路径时隐藏；该计算只影响左侧导航展示

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList 数组内（isWhiteList: false）；未登录（缺少 shId/adminId/Authorization）时 beforeEach 在 permission.js 第 160-167 行重定向到 /login
- 登录后动态路由全量 router.addRoutes 注册，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截直达；本路由无 meta.adminPerm，故不按后端菜单路径阻断 URL 直达，也无 proRouter 物理裁剪

### 2.3 页内控件门控（`uiElementGuards`）
- 「自动发送」列开关 el-switch：展示值由 :value="getAutoSendSwitchValue(scope.row)" 决定（纯短信行取 this.autoSmsEnabled && row.autoSend，其余取 !!row.autoSend），:disabled="isRowSwitchDisabled(scope.row)"（row.switchLoading 为真，或纯短信行且 !this.autoSmsEnabled 时禁用），外层 el-tooltip 的 :disabled="!getAutoSendTooltip(scope.row)" 控制提示浮层是否出现
- 纯短信行（sendType === 2）且全局自动短信关闭时，tooltip 文案为「自动触发短信已关闭，短信通知暂不生效」；秘信行（sendType === 1）已开启但全局短信关闭时 tooltip 为「秘信仍会自动发送」并显示 el-tag「短信已暂停」（v-if="isSmsPaused(scope.row)"）
- 顶部「自动通知：{{ autoSendCount }}/{{ list.length }}」的 autoSendCount 为 computed：纯短信行要求 this.autoSmsEnabled && row.autoSend，其余行只看 !!row.autoSend
- 「操作」列按 msgType 分支渲染：「编辑内容」无条件渲染；「触发时间」受 v-if="[1, 5, 7, 8].includes(row.msgType)" 控制；「设置」受 v-if="[1, 2, 4, 8].includes(row.msgType)" 控制
- 「触发条件」列按 msgType 分派：===1 显示「到期日提前 N 天」；[7].includes(row.msgType) 时 row.msgRuleDays === 0 显示「到期当天」否则显示「到期日提前 N 天」；===5 显示「开始前 N 小时」；===6 渲染 router-link 指向 /cert/certList；===8 显示「到期后 N 天」；===2/3/4 为纯文案不可点
- 内容编辑抽屉 el-drawer 默认不渲染（drawerVisible: false），:wrapper-closable="false" 且 size="520px"，标题区左侧固定「编辑内容」、右侧以 :title="msgObj.title" 省略展示当前事项名；抽屉内嵌 smsEditor :msgObj="msgObj"
- 「修改触发时间」弹窗的 el-input-number 范围由 :min="[6,7].includes(msgContentType) ? 0 : 1" 与 :max="1000" 决定，[6,7].includes(msgContentType) 时额外显示提示「0 表示到期当天触发」；注意打开该弹窗的入口只覆盖 msgType 1/5/7/8，因此 [6,7] 中的 msgType 6 分支实际不可达
- 三个弹窗与抽屉的确认按钮（保存 / 三个「确 定」）均带 v-prevent-re-click 指令防重复点击；「取 消」「取消」只关闭对应弹窗或抽屉，不提交

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约，均为 admin_required：GET /admin/message/config/list、GET /admin/message/config/autoSmsSwitch、POST /admin/message/config/updateConfig、POST /admin/message/config/updateRuleDays 都需经 Spring Security AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份，并由全局 Axios 自动注入 shId 与 MD5 签名请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → created 中执行 await Promise.all([this.getList(), this.loadAutoSmsSwitch()])，两组请求并发发起；getList() 取列表：按 shId=this.$getShId() 调用 GET /admin/message/config/list，成功后用 res.data.list 填充 this.list。（覆盖 `callId`: notice__autoSend__c007__messageConfigList）；结果：表格数据与顶部「自动通知：n/m」的分母就绪；errno !== 0 时 $message.warning(res.errmsg) 并提前 return，list 保持空数组。 （证据：`src/views/notice/autoSend.vue#L205-L207`, `src/views/notice/autoSend.vue#L415-L422`）
2. **[created]** 条件：无条件 → 同一 Promise.all 中并发调用 loadAutoSmsSwitch()：以 shId=this.$getShId() 调用 GET /admin/message/config/autoSmsSwitch，并按 this.autoSmsEnabled = !!(res.data && res.data.autoSmsEnabled) 写入全局自动触发短信开关。（覆盖 `callId`: notice__autoSend__c002__getAutoSmsSwitch）；结果：autoSmsEnabled 决定纯短信行开关是否禁用/展示为关闭、顶部计数是否计入以及是否出现「短信已暂停」标签；errno !== 0 时 $message.warning(res.errmsg) 并提前 return，保留初始值 true。 （证据：`src/views/notice/autoSend.vue#L205-L207`, `src/views/notice/autoSend.vue#L243-L253`）

## 四、用户核心交互流

### 打开内容编辑抽屉并加载该事项正文（`flow_edit_content`）
- **触发入口**：`编辑内容` / `@click="showContent(row)"`（`src/views/notice/autoSend.vue#L74-L76`）
- **前置条件**：「编辑内容」按钮在「操作」列无条件渲染，任意 msgType 行都可点；抽屉默认关闭（drawerVisible: false），需本次点击才打开
  1. 条件：无条件 → showContent(row)：写入 this.id = row.id、this.msgObj.msgType = row.sendType、this.msgObj.title = row.msgDesc、this.msgObj.msgContentType = row.msgType，并先置 this.drawerVisible = true 打开抽屉（避免等待正文接口时点击无反馈）。 → 结果：右侧弹出内容编辑抽屉，标题区显示「编辑内容」+ 当前事项名称，内部挂载 smsEditor。 （`src/views/notice/autoSend.vue#L312-L318`, `src/views/notice/autoSend.vue#L138-L154`）
  2. 条件：已打开的抽屉正文按 this.msgObj.msgType !== 2（即该行 sendType !== 2，非纯短信）走富文本回填，否则走纯文本回填 → 非纯短信时 await fullTask.getHtmlStr(row.msgTemplate, this.id) 把 COS 上的富文本模板取回并赋给 this.msgObj.msgContent；纯短信（sendType === 2）时直接 this.msgObj.msgContent = row.msgTemplate || ''。 → 结果：正文回填由 smsEditor 完成：非纯短信时，UEditor 已就绪则 watch msgObj.msgContent 立即 setContent，尚未就绪则该内容在 Editor 触发 ready 后由 editorReady 回填；纯短信则模板切换为 sms-phone 并以 v-model 绑定 msgObj.msgContent 直接展示。 （`src/views/notice/autoSend.vue#L320-L324`, `src/components/xhyEditor/smsEditor.vue#L124-L132`, `src/components/xhyEditor/smsEditor.vue#L37`, `src/components/xhyEditor/smsEditor.vue#L161-L164`）

### 保存消息通知内容（`flow_save_content`）
- **触发入口**：`保存` / `@click="saveContent"`（`src/views/notice/autoSend.vue#L158`）
- **前置条件**：内容编辑抽屉已打开（drawerVisible 为真）；「保存」按钮带 v-prevent-re-click 防重复提交；抽屉 :wrapper-closable="false"，「取消」只关闭不保存
  1. 条件：无条件 → saveContent() 先调用 getContent()：从 this.$refs.editor.getContent()（smsEditor 暴露方法：msgType !== 2 时取 ueditor 内容，否则取 msgContent）取值并写入 this.msgObj.msgContent。 → 结果：msgObj.msgContent 变为编辑器当前正文，作为提交参数来源；但富文本（msgType !== 2）下若 UEditor 尚未就绪，getContent 返回空串，保存会以空 msgTemplate 提交（setCosUrl('') 也直接返回空串、不触发上传）。 （`src/views/notice/autoSend.vue#L224-L226`, `src/views/notice/autoSend.vue#L254-L257`, `src/components/xhyEditor/smsEditor.vue#L150-L156`, `src/utils/fullInput.js#L88-L89`）
  2. 条件：仅当 this.msgObj.msgType !== 2（非纯短信）时执行 COS 上传 → 组装 params = {id: this.id, msgTemplate: this.msgObj.msgContent} 后，用 await fullTask.setCosUrl(params.msgTemplate, this.id) 把富文本正文上传 COS 并用返回的可访问 URL 替换 msgTemplate；纯短信则保持纯文本模板原样。 → 结果：params.msgTemplate 为 COS 地址（富文本）或原始纯文本（短信）。 （`src/views/notice/autoSend.vue#L227-L234`）
  3. 条件：无条件 → 调用 POST /admin/message/config/updateConfig（JSON body: {id, msgTemplate}）保存当前事项的通知内容。（`callId`: notice__autoSend__c001__updateConfig） → 结果：errno === 0 时 $message.success('操作成功！') 并调用 this.getList() 刷新表格（未 await，且源码未置 drawerVisible=false，成功路径抽屉也不会自动关闭）；否则 $message.warning(res.errmsg)，抽屉保持打开。 （`src/views/notice/autoSend.vue#L235-L241`）

### 修改自动通知触发时间（天数/小时）（`flow_change_rule_days`）
- **触发入口**：`触发时间（操作列按钮）或触发条件列中的「N 天 / N 小时 / 当天」链接` / `@click="showRuleDaysDig(row)"`（`src/views/notice/autoSend.vue#L77-L79`, `src/views/notice/autoSend.vue#L20`, `src/views/notice/autoSend.vue#L24`, `src/views/notice/autoSend.vue#L31`, `src/views/notice/autoSend.vue#L39`）
- **前置条件**：操作列「触发时间」仅在 [1, 5, 7, 8].includes(row.msgType) 时为真时渲染；「触发条件」列的可点数字仅 msgType 为 1、5、7、8 的行渲染；msgType 7 且 row.msgRuleDays === 0 时文案为「当天」；「确 定」按钮带 v-prevent-re-click 防重复提交
  1. 条件：无条件 → showRuleDaysDig(row)：记录 this.id = row.id、this.msgContentType = row.msgType、this.ruleDays = row.msgRuleDays，并置 showRuleDaysDialog = true 打开「修改触发时间」弹窗；输入框的 :min 由 [6,7].includes(msgContentType) ? 0 : 1 决定，:max 为 1000。 → 结果：弹窗回显当前触发天数/小时数，:min 按 [6,7].includes(msgContentType) ? 0 : 1 决定；但入口只覆盖 msgType 1/5/7/8，实际只有 msgType 7 会取到 0（表示到期当天触发），msgType 6 分支无入口、不可达。 （`src/views/notice/autoSend.vue#L258-L263`, `src/views/notice/autoSend.vue#L88-L97`）
  2. 条件：无条件 → 点「确 定」调用 updateDays()：组装 param = {id: this.id, msgRuleDays: this.ruleDays}，POST /admin/message/config/updateRuleDays。（`callId`: notice__autoSend__c004__updateRuleDays） → 结果：errno === 0 时关闭弹窗、调用 this.getList() 刷新表格并 $message.success('操作成功！')；否则 $message.warning(res.errmsg) 保留弹窗。 （`src/views/notice/autoSend.vue#L95`, `src/views/notice/autoSend.vue#L298-L311`）

### 设置通知发送人（代表人/联络人）（`flow_setting_send_to`）
- **触发入口**：`设置` / `@click="openSetting(row)"`（`src/views/notice/autoSend.vue#L80-L82`）
- **前置条件**：「设置」按钮仅在 [1, 2, 4, 8].includes(row.msgType) 时为真时渲染；msgType === 4 的行由 openSetting 内部转投「生日短信发送对象」弹窗，不打开本弹窗；复选组可同时勾选代表人（label=1）与联络人（label=3）
  1. 条件：仅当 row.msgType !== 4（非生日事项）时 → openSetting(row) 把整行 Object.assign({}, row) 存入 this.configObj，并按 row.sendTo 回显复选：sendTo === 1 回显 [1]（代表人），sendTo === 3 回显 [3]（联络人），其余情况回显 [1, 3] 全选，随后 settingVis = true 打开「设置」弹窗。 → 结果：弹窗按该行当前配置回显通知发送人勾选状态。 （`src/views/notice/autoSend.vue#L265-L282`, `src/views/notice/autoSend.vue#L98-L121`）
  2. 条件：仅当 this.sendToCheckList 为空数组时拦截 → 点「确 定」调用 updateSendObj()：先取 list = this.sendToCheckList || []，若 list.length === 0 则 $message.warning('请至少选择一种通知对象') 并 return，不发起请求。 → 结果：未勾选任何发送人时提交被拦下，弹窗保持打开。 （`src/views/notice/autoSend.vue#L326-L331`, `src/views/notice/autoSend.vue#L119`）
  3. 条件：校验通过后无条件执行 → 把勾选映射为 sendTo：list.length === 2 时 sendTo = 0（均通知），否则 sendTo = list[0]（1 或 3）；写入 this.configObj.sendTo 后 POST /admin/message/config/updateConfig（body 为整行配置副本）。（`callId`: notice__autoSend__c005__updateConfig） → 结果：errno === 0 时 $message.success('操作成功！')、await this.getList() 刷新后关闭弹窗；否则 $message.warning(res.errmsg) 保留弹窗。 （`src/views/notice/autoSend.vue#L332-L346`）

### 设置生日短信发送对象（msgType === 4）（`flow_set_birthday_target`）
- **触发入口**：`设置 → 生日短信发送对象弹窗` / `@click="openSetting(row)" 的 row.msgType === 4 分支`（`src/views/notice/autoSend.vue#L80-L82`, `src/views/notice/autoSend.vue#L266-L271`）
- **前置条件**：行 msgType === 4（会员生日当天发送），该行「设置」按钮在 [1, 2, 4, 8] 允许范围内；「确 定」按钮带 v-prevent-re-click 防重复提交
  1. 条件：仅当 row.msgType === 4 时 → openSetting 走生日分支：this.birthdayConfigObj = Object.assign({}, row)，this.birthdaySendTarget 按 row.birthdaySendTarget == null ? this.birthdayTargetTypes.MEMBER : Number(row.birthdaySendTarget) 回显（MEMBER=1、OFFER_WITH_MEMBER=2），置 birthdayTargetVis = true 打开「生日短信发送对象」弹窗并 return（不再打开「设置」弹窗）。 → 结果：弹窗回显当前发送对象选项（会员 / 有会籍的任职人员）。 （`src/views/notice/autoSend.vue#L266-L271`, `src/views/notice/autoSend.vue#L122-L135`）
  2. 条件：仅当 Number(this.birthdaySendTarget) 不在 [1, 2] 内时拦截 → 点「确 定」调用 updateBirthdayTarget()：若 ![this.birthdayTargetTypes.MEMBER, this.birthdayTargetTypes.OFFER_WITH_MEMBER].includes(Number(this.birthdaySendTarget)) 成立，则 $message.warning('请选择发送对象') 并 return，不发请求。 → 结果：非法的发送对象取值被前端拦下，弹窗保持打开。 （`src/views/notice/autoSend.vue#L284-L287`）
  3. 条件：校验通过后无条件执行 → 写入 this.birthdayConfigObj.birthdaySendTarget = Number(this.birthdaySendTarget)，随后 POST /admin/message/config/updateConfig（body 为整行配置副本 + birthdaySendTarget）。（`callId`: notice__autoSend__c003__updateConfig） → 结果：errno === 0 时 $message.success('操作成功！')、关闭弹窗并 await this.getList() 刷新；否则 $message.warning(res.errmsg)。 （`src/views/notice/autoSend.vue#L288-L296`）

### 开关单个事项的自动发送（`flow_toggle_auto_send`）
- **触发入口**：`自动发送列 el-switch` / `@change="value => changeSendStaus(scope.row, value)"`（`src/views/notice/autoSend.vue#L54-L58`）
- **前置条件**：开关在 isRowSwitchDisabled(row) 为真时禁用：row.switchLoading 为真，或纯短信行（sendType === 2）且 !this.autoSmsEnabled；纯短信行在全局自动短信关闭时即使触发到方法也会被脚本守卫拦下
  1. 条件：仅在 this.isSmsOnlyRow(row) && !this.autoSmsEnabled 不成立时继续，否则立即 return → changeSendStaus(row, targetStatus) 入口先守卫「纯短信行 + 全局短信关闭」组合，命中则静默返回，不发起任何请求。 → 结果：被禁用的纯短信行无法产生写请求（模板 :disabled 与脚本守卫双重保护）。 （`src/views/notice/autoSend.vue#L397-L400`, `src/views/notice/autoSend.vue#L390-L395`）
  2. 条件：守卫通过后无条件执行 → 先用 this.$set(row, 'switchLoading', true) 置行内加载态（开关转为禁用），再用 Object.assign({}, row, {autoSend: targetStatus}) 复制整行参数，POST /admin/message/config/updateConfig。（`callId`: notice__autoSend__c006__updateConfig） → 结果：errno === 0 时把 row.autoSend 回写为 targetStatus 并 $message.success('操作成功！')，顶部「自动通知：n/m」计数随之变化；否则 $message.warning(res.errmsg) 且开关值不变。 （`src/views/notice/autoSend.vue#L401-L410`）
  3. 条件：无条件（finally 块） → 无论成功或失败，finally 中执行 this.$set(row, 'switchLoading', false) 复位行内加载态。 → 结果：开关解除禁用，可继续操作。 （`src/views/notice/autoSend.vue#L411-L413`）

### 从证书事项跳到证书模板页（`flow_goto_cert_list`）
- **触发入口**：`触发条件列中的证书事项按钮（msgType === 6）` / `<router-link to="/cert/certList"> 包裹的 el-button`（`src/views/notice/autoSend.vue#L33-L37`）
- **前置条件**：仅当行 msgType === 6 时渲染该 router-link 分支，其他 msgType 行无此入口
  1. 条件：仅在 row.msgType === 6 时 → 点击该按钮由 router-link 直接做前端路由跳转到 /cert/certList（该路由 meta.title='证书模板'，目标页面 cert__certList），不调用任何接口、不弹窗确认。 → 结果：离开「自动发送」页，进入「证书模板」页 cert__certList。 （`src/views/notice/autoSend.vue#L33-L37`, `src/router/index.js#L3190-L3196`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `notice__autoSend__c001__updateConfig` | 保存 | `POST /admin/message/config/updateConfig` | `724daed2971aef3229f2d69f6e12470fab9b4cc59935df7adcdcc14cf404ffb8` | - | `src/views/notice/autoSend.vue#L235` |
| `notice__autoSend__c002__getAutoSmsSwitch` | loadAutoSmsSwitch | `GET /admin/message/config/autoSmsSwitch` | `61468dc380165423f7ad390140dfecd407aec0b1eef29721d341caa8a97892cb` | - | `src/views/notice/autoSend.vue#L247` |
| `notice__autoSend__c003__updateConfig` | 确 定 | `POST /admin/message/config/updateConfig` | `724daed2971aef3229f2d69f6e12470fab9b4cc59935df7adcdcc14cf404ffb8` | if (![this.birthdayTargetTypes.MEMBER, this.birthdayTargetTypes.OFFER_WITH_MEMBER].includes(Number(this.birthdaySendTarg | `src/views/notice/autoSend.vue#L289` |
| `notice__autoSend__c004__updateRuleDays` | 确 定 | `POST /admin/message/config/updateRuleDays` | `9e281de422ba4b8e50423b90466f11d01a34e4050c767fe450b0bc046ac32c28` | - | `src/views/notice/autoSend.vue#L303` |
| `notice__autoSend__c005__updateConfig` | 确 定 | `POST /admin/message/config/updateConfig` | `724daed2971aef3229f2d69f6e12470fab9b4cc59935df7adcdcc14cf404ffb8` | if (list.length === 0) { this.$message.warning('请至少选择一种通知对象'); return; } | `src/views/notice/autoSend.vue#L339` |
| `notice__autoSend__c006__updateConfig` | changeSendStaus | `POST /admin/message/config/updateConfig` | `724daed2971aef3229f2d69f6e12470fab9b4cc59935df7adcdcc14cf404ffb8` | if (this.isSmsOnlyRow(row) && !this.autoSmsEnabled) { return; } | `src/views/notice/autoSend.vue#L404` |
| `notice__autoSend__c007__messageConfigList` | 初始化/加载 | `GET /admin/message/config/list` | `3d357ab47d16ac57181a03f4c968432756138fc43173b9fbb7626f372f1d94f3` | - | `src/views/notice/autoSend.vue#L419` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `notice__autoSend__c002__getAutoSmsSwitch` | `data.autoSmsEnabled` | `autoSmsEnabled` | 是 | - | `src/views/notice/autoSend.vue#L252` |
| `notice__autoSend__c007__messageConfigList` | `data.list` | `list` | 是 | - | `src/views/notice/autoSend.vue#L421` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__xhyEditor__smsEditor`（`src/components/xhyEditor/smsEditor.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `router_link` → `cert__certList`（参数：无，`src/views/notice/autoSend.vue#L34-L36`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__xhyEditor__smsEditor`：内容编辑抽屉内挂载 smsEditor（ref="editor"、:msgObj="msgObj"），承担富文本 UEditor / 短信文本编辑；保存时页面通过 ref 调其 getContent() 取正文。（`src/views/notice/autoSend.vue#L152-L154`, `src/views/notice/autoSend.vue#L254-L257`）
- **[file_upload_cos]** `src/utils/fullInput.js#setCosUrl`：保存内容时，非纯短信（msgObj.msgType !== 2）的富文本正文先经 fullTask.setCosUrl 上传 COS 并替换为可访问 URL 再提交；纯短信不走上传。（`src/views/notice/autoSend.vue#L232-L234`）
- **[route_navigation]** `cert__certList`：msgType === 6 的证书事项行在「触发条件」列以 router-link 跳转 /cert/certList（「证书模板」页 cert__certList）。（`src/views/notice/autoSend.vue#L33-L37`, `src/router/index.js#L3190-L3196`）
- **[api_mutation]** `/admin/message/config/updateConfig`：保存内容、修改通知发送人、修改生日发送对象、开关自动发送四类写操作都复用到 POST /admin/message/config/updateConfig；触发天数则由 POST /admin/message/config/updateRuleDays 单独更新。（`src/views/notice/autoSend.vue#L235`, `src/views/notice/autoSend.vue#L303`, `src/views/notice/autoSend.vue#L339`, `src/views/notice/autoSend.vue#L404`）

- **边界/异常**：GET /admin/message/config/list 返回 errno !== 0 → $message.warning(res.errmsg) 后提前 return，this.list 保持 []，表格为空且顶部显示「自动通知：0/0」。（`src/views/notice/autoSend.vue#L419-L421`）
- **边界/异常**：GET /admin/message/config/autoSmsSwitch 返回 errno !== 0 → $message.warning(res.errmsg) 后提前 return，this.autoSmsEnabled 保持初始值 true，不会因为接口失败把纯短信行开关全部禁用。（`src/views/notice/autoSend.vue#L247-L252`）
- **边界/异常**：全局自动短信开关关闭（autoSmsEnabled 为 false） → 纯短信行（sendType === 2）开关按 getAutoSendSwitchValue 展示为 autoSmsEnabled && row.autoSend（即 false）且被禁用，tooltip 提示「自动触发短信已关闭，短信通知暂不生效」；秘信行若已开启则显示「短信已暂停」标签并提示「秘信仍会自动发送」。（`src/views/notice/autoSend.vue#L54-L60`, `src/views/notice/autoSend.vue#L368-L388`）
- **边界/异常**：updateSendObj 时 sendToCheckList 为空 → $message.warning('请至少选择一种通知对象') 并 return，不调用 updateConfig。（`src/views/notice/autoSend.vue#L327-L331`）
- **边界/异常**：updateBirthdayTarget 时 birthdaySendTarget 不属于 {1, 2} → $message.warning('请选择发送对象') 并 return，不调用 updateConfig。（`src/views/notice/autoSend.vue#L284-L287`）
- **边界/异常**：saveContent 时 msgObj.msgType !== 2 且 COS 上传（fullTask.setCosUrl）失败抛错 → 该 await 未包 try/catch，异常向上抛出，后续 updateConfig 不会执行，抽屉保持打开、正文不落库。（`src/views/notice/autoSend.vue#L232-L235`）
- **边界/异常**：任一 xhy-api 请求本身抛出网络/HTTP 异常（首屏 Promise.all 的两条 GET，以及各写请求 updateConfig / updateRuleDays） → 这些页面方法均未 try/catch（changeSendStaus 仅 finally），await 抛出后成功提示、弹窗关闭与列表刷新都不执行，异常成为未捕获 rejection；首屏 Promise.all 随之整体 reject，已成功的另一条请求结果仍会写入；全局 axios 拦截器会先统一提示网络错误「后台不能连接，请检查网络或联系协会易系统管理员」（HTTP 401/556 则另走登录过期处理）。（`src/views/notice/autoSend.vue#L205-L207`, `src/views/notice/autoSend.vue#L235-L241`, `src/views/notice/autoSend.vue#L303-L310`, `src/views/notice/autoSend.vue#L339-L346`, `src/views/notice/autoSend.vue#L401-L413`, `src/plugins/axios.js#L177-L195`）
- **边界/异常**：changeSendStaus 请求返回 errno !== 0 或抛异常 → finally 复位 row.switchLoading，row.autoSend 不被回写，开关回到旧值，仅在 errno !== 0 时 $message.warning(res.errmsg)。（`src/views/notice/autoSend.vue#L401-L413`）
- **边界/异常**：内容编辑抽屉为 :wrapper-closable="false" 且页面关闭方式受控 → 点击抽屉外的遮罩不会关闭；除「取消」与抽屉右上角的关闭按钮外，el-drawer 默认（页面未设置 :close-on-press-escape="false"）还允许按 Esc 关闭；「取消」仅置 drawerVisible = false，不保存已改内容。（`src/views/notice/autoSend.vue#L138-L143`, `src/views/notice/autoSend.vue#L157`）
- **边界/异常**：行 msgType 不属于 1/2/3/4/5/6/7/8 中任何分支 → 「触发条件」列所有 v-if / v-else-if 均不成立，该单元格为空；「触发时间」与「设置」按钮也不渲染，仅剩「编辑内容」可用。（`src/views/notice/autoSend.vue#L18-L44`, `src/views/notice/autoSend.vue#L72-L84`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：smsEditor 内部负责 UEditor 初始化、插入字段下拉（姓名/会员等级/单位/协会/到期日期等）与 watch 回填逻辑，本页只通过 :msgObj 传参与 ref.getContent() 取值，组件内部细节未在本页切片展开。（`src/views/notice/autoSend.vue#L152-L154`, `src/components/xhyEditor/smsEditor.vue#L124-L132`）
- **[runtime_dependent]**（`refId=None`）：fullTask.getHtmlStr / setCosUrl 依赖 COS 与后端返回的模板内容，富文本正文最终的可访问 URL 由上传结果决定，页面不持有该地址。（`src/views/notice/autoSend.vue#L232-L234`, `src/views/notice/autoSend.vue#L321`）
- **[other]**（`refId=None`）：通知发送人取值语义（0 表示均通知、1 代表人、3 联络人）由行数据 row.sendTo 回显与后端约定共同决定，页面只做长度映射未做枚举校验。（`src/views/notice/autoSend.vue#L272-L281`, `src/views/notice/autoSend.vue#L332-L338`）
