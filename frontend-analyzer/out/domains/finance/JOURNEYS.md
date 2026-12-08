# 跨页核心业务旅程：财务/发票（`finance`）

> 所属布局路由：[finance](../../pages/docs/finance/finance.md)（`/finance`，菜单分组「财务管理」，挂载 `comp__views__Home`）。本域共 15 条路由、16 条跨页/外链边，核心以「服务订单」「微信支付对账」「会费缴纳」三大枢纽串联开票、流水、对账与统计预警。

## 全域跨页导航总览

```mermaid
flowchart LR
  signUpPay["服务订单 (/finance/signUpPay)"]
  wxRecord["支付流水 (/finance/wxRecord)"]
  wxRecList["微信支付对账 (/finance/wxPayReconcileList)"]
  wxRecDetail["对账详情 (/finance/wxPayReconcileDetail)"]
  invLog["发票流水 (/finance/invoiceOperateLog)"]
  orderSvc["服务费用 (/finance/orderService)"]
  payRec["会费缴纳 (/finance/PayRecord)"]
  statFee["会费统计 (/stat/statMemberFee)"]
  expireRem["会费预警 (/dashboard/expireRemind)"]
  extPst["电子发票服务商 (window_open)"]

  signUpPay -->|"goWxPayRecord"| wxRecord
  signUpPay -->|"goWxPayReconcile"| wxRecList
  signUpPay -->|"goInvoiceOperateLog"| invLog
  signUpPay -->|"goFeeList"| orderSvc
  signUpPay -->|"redirectPst"| extPst
  wxRecList -->|"onImportSuccess / goDetail (id, billDate)"| wxRecDetail
  wxRecDetail -->|"returnBack"| wxRecList
  payRec -->|"goStat"| statFee
  payRec -->|"sendNote"| expireRem
```

## 旅程一：服务订单枢纽与开票、流水、价目联动

- **主链路**：[finance__signUpPay](../../pages/docs/finance/finance__signUpPay.md)（`/finance/signUpPay`）→ [finance__invoiceOperateLog](../../pages/docs/finance/finance__invoiceOperateLog.md)（`/finance/invoiceOperateLog`）/ [finance__wxRecord](../../pages/docs/finance/finance__wxRecord.md)（`/finance/wxRecord`）/ [finance__orderService](../../pages/docs/finance/finance__orderService.md)（`/finance/orderService`）
- **入口与参数传递**：
  - [finance__signUpPay](../../pages/docs/finance/finance__signUpPay.md) 首屏在 `created` 解析 `$route.query` 的活动/看板筛选，按 `localStorage.autoInvoice` 加载电子发票服务商配置，并发起订单与管理员列表请求；由 `goInvoiceOperateLog`、`goWxPayRecord`、`goFeeList` 无 query 直跳三张静态隐藏配置/流水子页，另由 `redirectPst` 通过 `window_open(this.noPasswordRedirectUrl)` 跳转第三方电子发票服务商。
- **核心共享组件与接口**：
  - **服务订单台**（[finance__signUpPay](../../pages/docs/finance/finance__signUpPay.md)）：`comp__components__xhyTable__xhyTable`、`comp__components__xhySignUp__signUpUserNames`、`comp__components__table__CustomTableColumn`、`comp__components__finance__signUpOrderOperate`；核心接口 `GET /admin/signUp/feeList`、`GET /admin/signUp/lastSignInfos`、`GET /admin/chamber_admin/adminList`、`GET /admin/eleInvoice/eleInvoiceInfo`、`GET /admin/eleInvoice/getAppIdList`、`GET /admin/eleInvoice/getRedirectUrl`、`POST /admin/pay_notify/batchAutoInvoice`、`POST /admin/pay_notify/batchInvoice`。
  - **发票流水**（[finance__invoiceOperateLog](../../pages/docs/finance/finance__invoiceOperateLog.md)）：`GET /admin/pay_notify/invoice/operateLogList`、`GET /admin/pay_notify/invoice/exportOperateLog`。
  - **支付流水**（[finance__wxRecord](../../pages/docs/finance/finance__wxRecord.md)）：复用 `comp__components__util__choseMatter` 筛选类别事项，接口 `GET /admin/pay_notify/wxPayRecordList`、`GET /admin/pay_notify/exportWxPayRecord`。
  - **服务费用价目**（[finance__orderService](../../pages/docs/finance/finance__orderService.md)）：先 `await` 拉取 `GET /admin/fee/feeTypes` 再拉取 `GET /admin/fee/feeList`，写操作走 `POST /admin/fee/createFee`、`POST /admin/fee/updateFee`、`POST /admin/fee/deleteFee` 及分类 CRUD（`createFeeType` / `updateFeeType` / `deleteFeeType`）。

## 旅程二：微信支付对账导入与逐笔异常核销闭环

- **主链路**：[finance__signUpPay](../../pages/docs/finance/finance__signUpPay.md)（`/finance/signUpPay`）→ [finance__wxPayReconcileList](../../pages/docs/finance/finance__wxPayReconcileList.md)（`/finance/wxPayReconcileList`）↔ [finance__wxPayReconcileDetail](../../pages/docs/finance/finance__wxPayReconcileDetail.md)（`/finance/wxPayReconcileDetail`）
- **入口与参数传递**：
  - 从服务订单页点击 `goWxPayReconcile` 进入 [finance__wxPayReconcileList](../../pages/docs/finance/finance__wxPayReconcileList.md)。
  - 导入对账单成功（`onImportSuccess`）或行内点击详情（`goDetail`）均通过 `push` 携带 `query: { id, billDate }` 进入 [finance__wxPayReconcileDetail](../../pages/docs/finance/finance__wxPayReconcileDetail.md)。
  - 详情页返回不走浏览器历史回退，而是通过 `returnBack` 显式 `push('/finance/wxPayReconcileList')` 回到对账列表。
- **核心共享组件与接口**：
  - **对账列表**：`GET /admin/pay_notify/wxReconcile/list`、`GET /admin/pay_notify/wxReconcile/checkDate`（重复日期校验）、`POST /admin/pay_notify/wxReconcile/importBill`、`POST /admin/pay_notify/wxReconcile/delete`。
  - **对账详情**：挂载 `comp__components__xhyDrawer__orderDetail` 查看关联订单抽屉，接口 `GET /admin/pay_notify/wxReconcile/detail`、`POST /admin/pay_notify/wxReconcile/rerun`（重新对账）、`POST /admin/pay_notify/wxReconcile/updateDetail`（修改对账结果/备注）。

## 旅程三：会费缴纳台账、跨域统计预警与单会员缴费查询

- **主链路**：[finance__PayRecord](../../pages/docs/finance/finance__PayRecord.md)（`/finance/PayRecord`）→ [stat__statMemberFee](../../pages/docs/stat/stat__statMemberFee.md)（`/stat/statMemberFee`）/ [constant__dashboard__expireRemind](../../pages/docs/constant/constant__dashboard__expireRemind.md)（`/dashboard/expireRemind`）；配套配置与单人明细：[finance__paySet](../../pages/docs/finance/finance__paySet.md)（`/finance/paySet`）、[finance__userPayRecord](../../pages/docs/finance/finance__userPayRecord.md)（`/finance/userPayRecord`）
- **入口与参数传递**：
  - [finance__PayRecord](../../pages/docs/finance/finance__PayRecord.md) 作为会费管理枢纽，经 `goStat` 跨域跳转统计域 [stat__statMemberFee](../../pages/docs/stat/stat__statMemberFee.md)，经 `sendNote` 跨域跳转常量工作台 [constant__dashboard__expireRemind](../../pages/docs/constant/constant__dashboard__expireRemind.md)；未缴费与已缴费导出（`_exportNoPay`、`_exportRecordList`）走 `window_open(res.data)`。
  - [finance__userPayRecord](../../pages/docs/finance/finance__userPayRecord.md) 按 URL 上的 `memberId` 只读展示单会员历次缴费明细；[finance__paySet](../../pages/docs/finance/finance__paySet.md) 三 Tab 配置会费模式、缴费设置与开票设置。
- **核心共享组件与接口**：
  - **会费缴纳**：`comp__components__xhyTable__xhyTable`、`comp__components__memberImport__memberImport`、`comp__components__util__paymentRecordForm`、`comp__components__xhyDrawer__orderDetail`；接口 `GET /admin/memberShip/list`、`GET /admin/job/listV2`、`GET /admin/tag/groupList`、`GET /admin/departUser/detailByMemberId`、`GET /admin/memberShip/exportExpiredListNew`、`GET /admin/memberShip/exportRecordList`、`POST /admin/memberShip/update`、`POST /admin/memberShip/delete`。
  - **缴费设置与单人记录**：[finance__paySet](../../pages/docs/finance/finance__paySet.md) 集成 `comp__components__xhyPaySet__paySet` 并直连 `GET /admin/chamberConfig/globalConfig`、`GET /admin/role/list`、`POST /admin/chamberConfig/updateGlobalConfig`、`POST /admin/pay_notify/updateRolePayModel`；[finance__userPayRecord](../../pages/docs/finance/finance__userPayRecord.md) 仅调用 `GET /admin/memberShip/getRecordByMemberId`。

## 旅程四：对公转账复核、劳务代开与专项财务工作台

- **范围**：[finance__tranBuss](../../pages/docs/finance/finance__tranBuss.md)（`/finance/tranBuss`）、[finance__laborInvoice](../../pages/docs/finance/finance__laborInvoice.md)（`/finance/laborInvoice`）、[finance__goldCoupons](../../pages/docs/finance/finance__goldCoupons.md)（`/finance/goldCoupons`）、[finance__donateList](../../pages/docs/finance/finance__donateList.md)（`/finance/donateList`）、[finance__smsRecharge](../../pages/docs/finance/finance__smsRecharge.md)（`/finance/smsRecharge`）
- **交互与边界特征**：
  - **对公转账**（[finance__tranBuss](../../pages/docs/finance/finance__tranBuss.md)）：读取 `$route.query.status / messageId`，结合 `comp__components__util__choseMatter`、`comp__components__vis__corporateReviewVis`、`comp__components__xhyDrawer__orderDetail` 完成线下转账复核（`GET /admin/pay_notify/offlinePayRecords`、`POST /admin/pay_notify/batchAuditOfflinePay`、`POST /admin/pay_notify/noPayOrderInform`、`GET /admin/pay_notify/exportOfflinePays`、`POST /admin/pay_notify/updateNote`、`POST /admin/pay_notify/delete`）。
  - **劳务代开**（[finance__laborInvoice](../../pages/docs/finance/finance__laborInvoice.md)）：挂载 `comp__components__util__choseMemberUser` 与 `comp__components__laborInvoice__laborContractSetting`，驱动「提交代开 → 确认代开 → 获取付款码」（`GET /admin/invoiceAgency/feeList`、`GET /admin/invoiceAgency/agencySetting`、`GET /admin/invoiceAgency/getAgencyDetail`、`GET /admin/invoiceAgency/getPayCode`、`GET /admin/invoiceAgency/exportFeeList`），`previewInvoice` 通过 `window_open(invoiceImg)` 预览票面。
  - **代金券 / 捐款 / 短信充值**：[finance__goldCoupons](../../pages/docs/finance/finance__goldCoupons.md)（`comp__components__xhyCoupon__couponGiven`、`GET /admin/voucher/list`、`POST /admin/voucher/changeOwner`、`POST /admin/voucher/delete`）、[finance__donateList](../../pages/docs/finance/finance__donateList.md)（从 query 或 Vuex `selectedActItem` 取活动 ID，调用 `/admin/activity_donate/*` 与 `GET /admin/user/getUserListByKeyword`）、[finance__smsRecharge](../../pages/docs/finance/finance__smsRecharge.md)（`comp__components__invoiceFile__invoiceInfo`，串行 `GET /admin/pay/goodsList` → `POST /admin/pay/create` → `POST /admin/pay/ali-prePay`），三者均通过 `returnBack` 调用 `go(-1)` 返回上一页。

## 跨域跳转与权限/守卫要点

| 类别 | 源页面 / 路由 | 目标 / 规则 | 参数与触发方法 | 权限/守卫与陷阱说明 |
| :--- | :--- | :--- | :--- | :--- |
| 跨域跳转 | [finance__PayRecord](../../pages/docs/finance/finance__PayRecord.md) | [stat__statMemberFee](../../pages/docs/stat/stat__statMemberFee.md)（`stat` 域） | `goStat`，无 query | 缴费统计看板，依赖目标域菜单与登录态 |
| 跨域跳转 | [finance__PayRecord](../../pages/docs/finance/finance__PayRecord.md) | [constant__dashboard__expireRemind](../../pages/docs/constant/constant__dashboard__expireRemind.md)（`constant` 域） | `sendNote`，无 query | 会费到期提醒工作台 |
| 外链打开 | [finance__signUpPay](../../pages/docs/finance/finance__signUpPay.md) / [finance__PayRecord](../../pages/docs/finance/finance__PayRecord.md) / [finance__laborInvoice](../../pages/docs/finance/finance__laborInvoice.md) | 第三方收银/电票/导出文件/票面图 | `redirectPst` / `_exportNoPay` / `_exportRecordList` / `previewInvoice`（`window_open`） | 非 Vue Router 导航，需注意浏览器弹窗拦截与下载地址时效 |
| 四层权限守卫 | `finance` 全域 15 条路由 | `isWhiteList: false`，`adminPerm: null` | 登录态校验 + `permission.js` 按 `res.path` 重算 `meta.hidden` | 静态 `staticHidden: true` 的 8 个子页（`donateList`、`invoiceOperateLog`、`orderService`、`paySet`、`userPayRecord`、`wxPayReconcileDetail`、`wxPayReconcileList`、`wxRecord`）运行时显隐会被后端 `res.path` 覆盖；且全域无 `meta.adminPerm` 越级拦截，已登录管理员可 URL 直达（菜单隐藏 ≠ 路由鉴权），实际数据保护依赖后端接口 Bearer Token 校验 |
