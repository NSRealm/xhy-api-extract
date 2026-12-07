# 前端页面行为说明目录：`finance`

已渲染 **15** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [finance](finance.md) | `/finance` | 财务管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/finance`（菜单分组「财务管理」），挂载共享布局组件 `comp__views__Home`（`src/view |
| [finance__donateList](finance__donateList.md) | `/finance/donateList` | 财务管理 > 捐款列表 | `COMPLEX` | `llm` | 6 | 活动捐款/赞助记录管理页（/finance/donateList），属于 asyncRouterMap 动态路由且静态隐藏，需登录后访问且不 |
| [finance__goldCoupons](finance__goldCoupons.md) | `/finance/goldCoupons` | 财务管理 > 代金券 | `BRANCHED` | `llm` | 4 | 「代金券」页（/finance/goldCoupons）位于「财务管理 -> 代金券」，是协会查看活动类代金券发放清单的明细页：列表展示事项 |
| [finance__invoiceOperateLog](finance__invoiceOperateLog.md) | `/finance/invoiceOperateLog` | 财务管理 > 发票流水 | `BRANCHED` | `llm` | 2 | 「发票流水」页（/finance/invoiceOperateLog）挂在「财务管理 -> 发票流水」下，用于按操作时间区间检索发票的开票/ |
| [finance__laborInvoice](finance__laborInvoice.md) | `/finance/laborInvoice` | 财务管理 > 劳务代开 | `COMPLEX` | `llm` | 20 | 「劳务代开」页（/finance/laborInvoice）位于「财务管理 -> 劳务代开」，用于维护向个人发放劳务费并据以代开发票的记录（ |
| [finance__orderService](finance__orderService.md) | `/finance/orderService` | 财务管理 > 服务费用 | `COMPLEX` | `llm` | 8 | 「服务费用」页（/finance/orderService）位于「财务管理 -> 服务费用」，用于维护协会对外收取服务费用的价目（会员价 / |
| [finance__PayRecord](finance__PayRecord.md) | `/finance/PayRecord` | 财务管理 > 会费缴纳 | `COMPLEX` | `llm` | 8 | 「会费缴纳」页（/finance/PayRecord）位于「财务管理 -> 会费缴纳」，是协会查看与维护会员会费缴纳记录的复杂业务页：顶部展 |
| [finance__paySet](finance__paySet.md) | `/finance/paySet` | 财务管理 > 缴费设置 | `COMPLEX` | `llm` | 6 | 「缴费设置」页（/finance/paySet，routeName paySet）挂在「财务管理 -> 缴费设置」菜单下，用三个 Tab 分 |
| [finance__signUpPay](finance__signUpPay.md) | `/finance/signUpPay` | 财务管理 > 服务订单 | `COMPLEX` | `llm` | 12 | 「服务订单」页（/finance/signUpPay）位于「财务管理 -> 服务订单」，是协会全部缴费订单（会费、活动/培训/考试/展会报名 |
| [finance__smsRecharge](finance__smsRecharge.md) | `/finance/smsRecharge` | 财务管理 > 短信充值 | `BRANCHED` | `llm` | 4 | 「短信充值」页（/finance/smsRecharge）位于「财务管理 -> 短信充值」，用于查看协会短信充值流水并自助购买短信条数包。左 |
| [finance__tranBuss](finance__tranBuss.md) | `/finance/tranBuss` | 财务管理 > 对公转账 | `COMPLEX` | `llm` | 6 | 「对公转账」页（/finance/tranBuss）位于「财务管理 -> 对公转账」，用于查询、复核、导出协会线下对公转账的离线支付记录。左 |
| [finance__userPayRecord](finance__userPayRecord.md) | `/finance/userPayRecord` | 财务管理 > 缴费记录 | `SIMPLE_CRUD` | `llm` | 1 | 「缴费记录」页（/finance/userPayRecord）位于「财务管理 -> 缴费记录」，按 URL 上的 memberId 展示单个 |
| [finance__wxPayReconcileDetail](finance__wxPayReconcileDetail.md) | `/finance/wxPayReconcileDetail` | 财务管理 > 对账详情 | `BRANCHED` | `llm` | 4 | 「对账详情」页（/finance/wxPayReconcileDetail）位于「财务管理 -> 对账详情」，展示单次微信支付对账的汇总卡片 |
| [finance__wxPayReconcileList](finance__wxPayReconcileList.md) | `/finance/wxPayReconcileList` | 财务管理 > 微信支付对账 | `BRANCHED` | `llm` | 4 | 「微信支付对账」列表页（/finance/wxPayReconcileList）位于「财务管理 -> 微信支付对账」，展示按账单日期导入的微 |
| [finance__wxRecord](finance__wxRecord.md) | `/finance/wxRecord` | 财务管理 > 支付流水 | `BRANCHED` | `llm` | 2 | 「支付流水」页（/finance/wxRecord）位于「财务管理 -> 支付流水」，展示微信支付与对公转账的交易流水明细（订单号、金额、交 |
