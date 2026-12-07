# `/finance/smsRecharge` — 财务管理 > 短信充值

- **`pageId`**：`finance__smsRecharge` · **菜单域**：`finance` · **路由类型**：`page` · **复杂度**：`BRANCHED`
- **入口组件**：`src/views/finance/smsRecharge.vue`
- **生成方式**：`llm` · **横切规则**：`FE-ROUTE-01`, `FE-HTTP-01`, `FE-HTTP-02`, `FE-HTTP-03`, `FE-HTTP-04`
- **源码证据**：`src/router/index.js#L2641-L2648`

## 一、页面概览

「短信充值」页（/finance/smsRecharge）位于「财务管理 -> 短信充值」，用于查看协会短信充值流水并自助购买短信条数包。左侧菜单显隐由后端 res.path 动态重算，本路由不在白名单、进入须有登录态，但无 meta.adminPerm 级别限制，也不按后端菜单路径拦截 URL 直达。首屏 created 仅调用 /admin/sms/recharge_list 拉取充值记录、总条数与总充值金额；点击「短信充值」打开「短信自助充值」弹窗并按 type=4 拉取可选商品，选定商品并在 invoice-info 中填写开票信息后点击「立即支付」，串行创建订单、取支付宝预下单表单 HTML 并自动提交跳转到支付宝收银台。

## 二、四层权限与入口约束

- **访问入口**：通过左侧导航「财务管理 -> 短信充值」进入 /finance/smsRecharge；另有两条真实站内入口：①「短信记录」页 /notice/smsRecord 复用的 smsRecordTable 顶部工具栏「短信充值」按钮（goSmsRecharge() → this.$router.push({path: '/finance/smsRecharge'})）；②「短信发送统计」页 /info/smsSendCollect 顶部的「短信充值」按钮（同一 goSmsRecharge 逻辑）。本页模板自身没有指向其它列表页的跳转入口，路由也不在白名单、不是 iframe 入口，已登录管理员也可直接通过 URL 访问。
- **URL 参数**：无

### 2.1 左侧菜单显隐（`menuVisibility`）
- 受后端 `res.path` 控制：`True`（路径：`/finance/smsRecharge`） · 静态隐藏：`False`
- 路由在 asyncRouterMap 中静态声明（path: smsRecharge，meta.title「短信充值」），未设 hidden、未配置 meta.adminPerm，也不在 permission.js 硬编码隐藏名单内（staticHidden: false）
- 左侧菜单显隐由 permission.js 的 getAddRoute 按后端返回的 res.path 重算：未声明 meta.adminPerm 的菜单项取 child.meta.hidden = !checkPathExistence(role, route[i].path, path)，后端下发 /finance/smsRecharge 时「财务管理 -> 短信充值」显示，未下发时隐藏（只影响左侧导航显隐）

### 2.2 路由准入守卫（`routeAccessGuard`）
- 需登录：`True` · 白名单：`False` · 按后端菜单拦 URL 直达：`False` · 管理员级别门槛：`None`
- 本路由不在 whiteList（/subFormList、/printf、/certAutoForNode、/member-view-iframe、/audit-user-iframe）内，进入前须具备登录态：白名单判断不命中后，permission.js 校验 getShId()、getAdminId()、getAuthorization()，任一缺失即 next({path:'/login'})
- 登录后由 loadChamberRoutes → addRouter 全量 addRoutes 注册动态路由，beforeEach 只按登录态与 to.matched[].meta.adminPerm 拦截（级别不足才 replace 到 /dashboard/home）；本路由未配置 meta.adminPerm，因此不会因管理员级别被拦截，也不会因后端菜单路径而无法直达

### 2.3 页内控件门控（`uiElementGuards`）
- 顶部「短信充值」按钮为 el-button plain type="success"，无 v-if / v-perm 限制，登录管理员均可见可点
- 模板中原本的「返回」按钮整段处于 HTML 注释内，页面上不存在触发 returnBack 的入口
- 充值流水表格 el-table（ref="Table"）仅有列定义、无操作列（原「已处理」按钮列同样被注释），因此列表侧只有排序与分页交互
- 「短信自助充值」弹窗 :close-on-click-modal="false"、width="60%"；商品卡片按 goodsPrice > 0 && rechargeNum > 0 过滤后渲染，选中项 class 为 goods_active，勾选图标按 goodsId === goods.goodsId 显示
- 弹窗底部「立即支付」按钮 :loading="loading"，下单期间防止重复点击；开票信息表单 invoice-info 受其内部 invoiceInfo.needInvoice 开关控制，关闭时整体表单不渲染（组件 data 中 needInvoice 默认为 true，即弹窗打开后表单默认展开，需填齐单位名称 / 接收邮箱 / 税号或先关闭「申请开票」开关才能通过 getInvoiceInfo() 校验）

### 2.4 后端接口鉴权关联（`backendAuthRef`）
- 命中后端路由数：4 · 观测鉴权级别：`org.springframework.security.web.authentication.AuthenticationFilter + com.shy.common.auth.filter.TokenAuthenticationManager`
- 说明：本页直接关联 4 条 xhy-api 后端接口契约（短信充值流水 /admin/sms/recharge_list、商品列表 /admin/pay/goodsList、创建订单 /admin/pay/create、支付宝预下单 /admin/pay/ali-prePay），均需经 org.springframework.security.web.authentication.AuthenticationFilter 与 com.shy.common.auth.filter.TokenAuthenticationManager 校验 Bearer Token 身份；全局 Axios 封装在发包前自动注入 shId / branchId，并附加 sign=md5(genSignStr(data)+timeStamp+secret) 与 signTimeStamp 请求头。

## 三、首屏初始化序列

1. **[created]** 条件：无条件 → 调用 getList()，把 data 中预置的 query（shId: this.$getShId()、page: 1、limit: 10）整体作为请求参数 GET /admin/sms/recharge_list。（覆盖 `callId`: finance__smsRecharge__c001__smsRechargeList）；结果：errno === 0 时写入 this.count（总条数）、this.totalMoney（总充值金额）与 this.logList（按 (page - 1) * limit + index + 1 补序号），顶部「总充值金额」与充值流水表格首次渲染；errno !== 0 时仅 warning res.errmsg，三个字段保持初值。 （证据：`src/views/finance/smsRecharge.vue#L67-L85`, `src/views/finance/smsRecharge.vue#L95-L97`, `src/views/finance/smsRecharge.vue#L100-L112`）

## 四、用户核心交互流

### 打开「短信自助充值」弹窗并加载可选商品（`flow_open_recharge_dialog`）
- **触发入口**：`短信充值` / `@click="smsRecharge"`（`src/views/finance/smsRecharge.vue#L8`）
  1. 条件：无条件 → 先把 this.rechargeDia 置 true 打开「短信自助充值」弹窗，同时以 {type: 4} GET /admin/pay/goodsList，errno === 0 时把 (res.data || []).filter(goods => goods.goodsPrice > 0 && goods.rechargeNum > 0) 写入 this.goodsList。（`callId`: finance__smsRecharge__c002__getGoods） → 结果：弹窗内按商品渲染价格卡片（价格文案 {{ goods.goodsPrice }} 元 + {{ goods.goodsName }}），并展示 invoice-info 开票信息表单与「立即支付」按钮；errno !== 0 时不提示也不赋值，弹窗内无商品可选。 （`src/views/finance/smsRecharge.vue#L29-L48`, `src/views/finance/smsRecharge.vue#L124-L134`）

### 选择短信充值套餐（`flow_choose_goods`）
- **触发入口**：`商品卡片（{{ goods.goodsPrice }} 元 {{ goods.goodsName }}）` / `@click="chooseGoods(goods)"`（`src/views/finance/smsRecharge.vue#L31-L38`）
- **前置条件**：弹窗已打开且 /admin/pay/goodsList 已返回可用商品（goodsList 非空）
  1. 条件：无条件 → 把 this.goodsId 置为所点商品的 goods.goodsId（data 中默认值 420）。 → 结果：被点卡片加上 goods_active 高亮，其勾选图标按 goodsId === goods.goodsId 显示，后续「立即支付」以该 goodsId 下单。 （`src/views/finance/smsRecharge.vue#L31-L38`, `src/views/finance/smsRecharge.vue#L79`, `src/views/finance/smsRecharge.vue#L135-L137`）

### 立即支付：创建短信充值订单并跳转支付宝收银台（`flow_pay_now`）
- **触发入口**：`立即支付` / `@click="recharge()"`（`src/views/finance/smsRecharge.vue#L45`）
- **前置条件**：「短信自助充值」弹窗已打开；源码没有「必须先点选商品」的门槛——goodsId 由 data 初值 420 兜底（弹窗打开不会重置），用户不点选任何卡片也会按 goodsId=420 下单；invoice-info 的开票信息校验通过：needInvoice 默认为 true，此时单位名称、接收邮箱、税号均不能为空，否则 getInvoiceInfo() 返回 {errno: -1, errmsg} 导致中止；也可先在组件内关闭「申请开票」开关再支付
  1. 条件：无条件 → 组装 order = {shId: this.$getShId(), goodsId: [this.goodsId], payType: 2}（源码注释：1-小程序支付，2-支付宝转账，3-对公转账，4-其他，5-微信转账），同步调用 this.$refs.invoice.getInvoiceInfo() 取开票信息；errno !== 0 时 warning invoice.errmsg 并 return，否则把 invoice.invoiceInfo 合并进 order。 → 结果：得到含 shId / goodsId / payType 的下单参数；needInvoice 为真时再合并开票字段（needInvoice、invoiceHeader、mailAddress、taxNumber、invoiceRemark），needInvoice 为假时组件只返回 {needInvoice: false}，order 中不含这些开票字段。 （`src/views/finance/smsRecharge.vue#L138-L148`, `src/components/invoiceFile/invoiceInfo.vue#L108-L115`）
  2. 条件：仅在开票信息校验通过（invoice.errno === 0）时 → 把 this.loading 置 true 并以 order 为请求体、URL query userId=${this.$getAdminId()} 调用 POST /admin/pay/create 创建订单。（`callId`: finance__smsRecharge__c003__createOrder） → 结果：成功时得到待支付订单号 res.data.orderSn，进入下一步预下单；errno !== 0 时仅把 loading 复位，不提示错误、弹窗保持打开。 （`src/views/finance/smsRecharge.vue#L148-L154`, `src/views/finance/smsRecharge.vue#L189-L191`）
  3. 条件：仅在 createOrder 返回 errno === 0 时 → 以 {orderSn: res.data.orderSn} POST /admin/pay/ali-prePay 取支付宝支付表单 HTML，把 this.loading 复位；errno === 0 时写入 this.formHtml，并在 $nextTick 中定位 div#payForm 内的 form 元素执行 form.submit() 自动提交。（`callId`: finance__smsRecharge__c004__aliPrePay） → 结果：页面渲染隐藏的 v-html 表单并自动提交，浏览器跳转到支付宝收银台完成支付；aliPrePay 返回 errno !== 0 时既不注入表单也不提交，只复位 loading（无提示）。 （`src/views/finance/smsRecharge.vue#L151-L191`, `src/views/finance/smsRecharge.vue#L49`）

### 充值流水分页与每页条数切换（`flow_paging`）
- **触发入口**：`底部分页（页码 / 每页条数选择）` / `@current-change="handleCurrentChange"、@size-change="handleSizeChange"`（`src/views/finance/smsRecharge.vue#L51-L54`）
  1. 条件：无条件 → 页码变更写入 this.query.page、每页条数变更写入 this.query.limit，随后都重新调用 getList() 复用 /admin/sms/recharge_list。（`callId`: finance__smsRecharge__c001__smsRechargeList） → 结果：列表按新页码/条数重新取数，序号按 (page - 1) * limit + index + 1 重排；query.shId 始终为首次取到的协会 ID。 （`src/views/finance/smsRecharge.vue#L51-L54`, `src/views/finance/smsRecharge.vue#L114-L122`）


## 五、后端接口调用与消费字段契约

| `callId` | 触发点 | 方法 & 路径 | 后端 `routeId` | 局部守卫 | 证据 |
| --- | --- | --- | --- | --- | --- |
| `finance__smsRecharge__c001__smsRechargeList` | 初始化/加载 | `GET /admin/sms/recharge_list` | `8d737d3565d31f23c0b076b8ff0dbaee82ffd3456779e00f9317b3a5e357a88f` | - | `src/views/finance/smsRecharge.vue#L101` |
| `finance__smsRecharge__c002__getGoods` | 短信充值 | `GET /admin/pay/goodsList` | `59b036e941bf068ef81f153753627c34fe9e4fd5aa0418f16b4d6bd6fec91c3b` | - | `src/views/finance/smsRecharge.vue#L129` |
| `finance__smsRecharge__c003__createOrder` | 立即支付 | `POST /admin/pay/create` | `3ab3bebbf2095bc7d468aa8057310ac77387dc28b60df4ceb6c6cb2ac6ebeab3` | if (invoice.errno !== 0) return this.$message.warning(invoice.errmsg); | `src/views/finance/smsRecharge.vue#L149` |
| `finance__smsRecharge__c004__aliPrePay` | 立即支付 | `POST /admin/pay/ali-prePay` | `7cb2d666b23e2ea59205bdd5bc2d96fd3654b0b3d3a658fbc09c82226e5a2098` | if (invoice.errno !== 0) return this.$message.warning(invoice.errmsg); ; if (res.errno === 0) | `src/views/finance/smsRecharge.vue#L155` |

### 消费响应字段明细（`responseFieldsConsumed`）

| `callId` | 原始响应路径 (`rawResponsePath`) | 视图字段 (`viewFieldPath`) | 可溯源 | 转换映射 | 证据 |
| --- | --- | --- | :---: | --- | --- |
| `finance__smsRecharge__c001__smsRechargeList` | `data.list` | `list` | 是 | - | `src/views/finance/smsRecharge.vue#L104` |
| `finance__smsRecharge__c001__smsRechargeList` | `data.count` | `count` | 是 | - | `src/views/finance/smsRecharge.vue#L105` |
| `finance__smsRecharge__c001__smsRechargeList` | `data.totalMoney` | `totalMoney` | 是 | - | `src/views/finance/smsRecharge.vue#L106` |
| `finance__smsRecharge__c003__createOrder` | `data.orderSn` | `orderSn` | 是 | - | `src/views/finance/smsRecharge.vue#L153` |

## 六、共享组件与跨页跳转

- **引用共享组件**：
  - `comp__components__invoiceFile__invoiceInfo`（`src/components/invoiceFile/invoiceInfo.vue`，确定性：`conditional`）
- **跨页跳转**：
  - `go` → `-1`（参数：无，`src/views/finance/smsRecharge.vue#L195`）

## 七、副作用与异常边界

- **[shared_component_open]** `comp__components__invoiceFile__invoiceInfo`：「短信自助充值」弹窗内以 ref="invoice" 挂载共享组件 invoice-info，提供 needInvoice 开关与单位名称、接收邮箱、税号、发票备注输入；点「立即支付」时由本页调用 $refs.invoice.getInvoiceInfo() 同步收集并校验开票信息，该组件内部无后端调用。（`src/views/finance/smsRecharge.vue#L41`, `src/views/finance/smsRecharge.vue#L144-L146`, `src/components/invoiceFile/invoiceInfo.vue#L108-L115`）
- **[external_link]** `支付宝收银台（div#payForm 表单自动提交）`：/admin/pay/ali-prePay 返回的表单 HTML 通过 v-html 渲染进隐藏的 div#payForm，随后在 $nextTick 中取其中 form 元素调用 form.submit()，浏览器整页跳转到支付宝收银台完成支付；本页不含支付结果回显、轮询或回调处理。（`src/views/finance/smsRecharge.vue#L49`, `src/views/finance/smsRecharge.vue#L157-L165`）

- **边界/异常**：脚本中的 returnBack() 方法（先 this.$closeTagView() 再 this.$router.go(-1)） → 模板第 9 行的「返回」按钮整段处于 HTML 注释内，页面上没有任何元素绑定 returnBack，该方法未被绑定、属死代码，因此不存在真实可用的「返回上一页」交互入口。（`src/views/finance/smsRecharge.vue#L9`, `src/views/finance/smsRecharge.vue#L193-L196`）
- **边界/异常**：/admin/pay/goodsList 返回 errno !== 0 → smsRecharge() 内只判断 res.errno === 0 才赋值 goodsList，失败时无任何提示、goodsList 不被赋值（首次打开时为空数组，之前已加载过商品则保留上一次的列表），弹窗照常打开。（`src/views/finance/smsRecharge.vue#L124-L134`）
- **边界/异常**：invoice-info 校验失败（needInvoice 为真但单位名称 / 接收邮箱 / 税号为空） → getInvoiceInfo() 返回 {errno: -1, errmsg: '单位名称不能为空' | '接收邮箱不能为空' | '税号不能为空'}，recharge() 中 warning 该 errmsg 后 return，不创建订单也不发起预下单。（`src/views/finance/smsRecharge.vue#L144-L146`, `src/components/invoiceFile/invoiceInfo.vue#L108-L115`）
- **边界/异常**：/admin/pay/create 返回 errno !== 0（下单失败） → 走 else 分支只把 this.loading 复位为 false，不弹错误提示、不请求 ali-prePay，弹窗停留在当前状态供用户重试。（`src/views/finance/smsRecharge.vue#L189-L191`）
- **边界/异常**：/admin/pay/ali-prePay 返回 errno !== 0 → loading 已在上一步复位，formHtml 不更新、不执行 form.submit()，浏览器停留在本页，且无任何错误提示。（`src/views/finance/smsRecharge.vue#L155-L158`）
- **边界/异常**：/admin/sms/recharge_list 返回 errno !== 0 → getList 只 warning res.errmsg 并提前 return，this.count、this.totalMoney、this.logList 保持上一次的值（首次进入则保持 0 / 空表）。（`src/views/finance/smsRecharge.vue#L100-L103`）
- **边界/异常**：/admin/pay/goodsList 未返回默认商品 420 → goodsId 仍为 data 中的初值 420，界面上没有任何卡片呈现 goods_active 高亮；用户若不重新点选商品，订单仍按 goodsId=420 下单。（`src/views/finance/smsRecharge.vue#L79`, `src/views/finance/smsRecharge.vue#L31-L38`）
- **边界/异常**：「立即支付」被连续点击 → 按钮 :loading="loading" 在 createOrder 前置 true；createOrder 成功时由 aliPrePay 返回后复位，createOrder 返回 errno !== 0 时由 else 分支立即复位，重复点击期间按钮呈加载态，起到防重复下单的作用。（`src/views/finance/smsRecharge.vue#L45`, `src/views/finance/smsRecharge.vue#L148-L156`）
- **边界/异常**：createOrder / aliPrePay 的请求本身失败（网络异常，或 HTTP 401/556 登录失效） → recharge() 的两处 await 都没有 try/catch/finally：请求 Promise 被 reject 时后续步骤不再执行，this.loading 停在 true（「立即支付」按钮持续加载态）、formHtml 不更新，async 方法的 rejection 未被捕获；网络异常时仅由 axios 响应拦截器给通用错误提示，401/556 时进入登录过期处理并跳登录页。（`src/views/finance/smsRecharge.vue#L138-L192`, `src/views/finance/smsRecharge.vue#L148-L156`）

## 八、待核实项与不确定性

- **[conditional_shared_component]**（`refId=None`）：开票信息表单的字段联动（needInvoice 开关控制 el-form 渲染、输入去空格、字段必填校验）封装在共享组件 invoice-info 内，本页只调用其 getInvoiceInfo() 取值并判断 errno；组件内部实现细节（单位名称/接收邮箱/税号三项必填的完整规则）未在入口切片展开，但已确认该组件自身不发起后端请求。（`src/views/finance/smsRecharge.vue#L41`, `src/components/invoiceFile/invoiceInfo.vue#L108-L115`）
- **[runtime_dependent]**（`refId=None`）：支付跳转完全依赖 /admin/pay/ali-prePay 返回的表单 HTML 内容（提交目标、method、签名等均由后端生成），浏览器跳到支付宝收银台后与本页不再有交互；本页无支付结果回显接口、无轮询，成功与否需用户重新进入本页查看充值流水。（`src/views/finance/smsRecharge.vue#L155-L191`）
- **[parse_partial]**（`refId=finance__smsRecharge__c001__smsRechargeList`）：页面契约把 c001 的 requestFieldsPassed 记为 []，但源码实际以 this.query 整体传参（shId、page、limit 三个键），契约对该请求字段的提取不完整。（`src/views/finance/smsRecharge.vue#L67-L75`, `src/views/finance/smsRecharge.vue#L101`）
