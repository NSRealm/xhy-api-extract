# 菜单域索引与确定性导航图：`finance`

- 路由总数：**15**（page=14 / layout=1 / redirect=0）
- 跨页跳转边：**16**（已解析目标路由：9）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `finance` | `layout` | `/finance` | 财务管理 | `BRANCHED` | 0 | 1 | 0/0 |
| `finance__PayRecord` | `page` | `/finance/PayRecord` | 财务管理 > 会费缴纳 | `COMPLEX` | 11 | 4 | 0/4 |
| `finance__donateList` | `page` | `/finance/donateList` | 财务管理 > 捐款列表 | `COMPLEX` | 6 | 0 | 1/1 |
| `finance__goldCoupons` | `page` | `/finance/goldCoupons` | 财务管理 > 代金券 | `BRANCHED` | 4 | 4 | 1/1 |
| `finance__invoiceOperateLog` | `page` | `/finance/invoiceOperateLog` | 财务管理 > 发票流水 | `BRANCHED` | 2 | 0 | 1/0 |
| `finance__laborInvoice` | `page` | `/finance/laborInvoice` | 财务管理 > 劳务代开 | `COMPLEX` | 20 | 2 | 0/1 |
| `finance__orderService` | `page` | `/finance/orderService` | 财务管理 > 服务费用 | `BRANCHED` | 4 | 0 | 1/0 |
| `finance__paySet` | `page` | `/finance/paySet` | 财务管理 > 缴费设置 | `COMPLEX` | 6 | 1 | 2/0 |
| `finance__signUpPay` | `page` | `/finance/signUpPay` | 财务管理 > 服务订单 | `COMPLEX` | 12 | 4 | 1/5 |
| `finance__smsRecharge` | `page` | `/finance/smsRecharge` | 财务管理 > 短信充值 | `BRANCHED` | 4 | 1 | 1/1 |
| `finance__tranBuss` | `page` | `/finance/tranBuss` | 财务管理 > 对公转账 | `COMPLEX` | 6 | 6 | 0/0 |
| `finance__userPayRecord` | `page` | `/finance/userPayRecord` | 财务管理 > 缴费记录 | `SIMPLE_CRUD` | 1 | 0 | 1/0 |
| `finance__wxPayReconcileDetail` | `page` | `/finance/wxPayReconcileDetail` | 财务管理 > 对账详情 | `BRANCHED` | 4 | 1 | 2/1 |
| `finance__wxPayReconcileList` | `page` | `/finance/wxPayReconcileList` | 财务管理 > 微信支付对账 | `BRANCHED` | 4 | 0 | 2/2 |
| `finance__wxRecord` | `page` | `/finance/wxRecord` | 财务管理 > 支付流水 | `BRANCHED` | 2 | 1 | 1/0 |
