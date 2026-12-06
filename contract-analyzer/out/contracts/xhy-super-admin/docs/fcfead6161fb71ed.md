# `POST /superAdmin/pay/ali/refund` — 支付退款

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `fcfead6161fb71ed` |
| 声明路径模板 | `/superAdmin/pay/ali/refund` |
| 解析后路径 | `/superAdmin/pay/ali/refund` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperAdminPayController#aliPayRefund(java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L45-L87` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `orderSn` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 0
    },
    "errmsg": {
      "const": "成功"
    },
    "data": {
      "type": [
        "string",
        "null"
      ]
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：超管端 POST /superAdmin/pay/ali/refund 接口根据 orderSn 查询 `xhy_chamber_order` 订单并校验订单号与 totalFee 后，调用支付宝证书客户端发起全额退款；支付宝返回成功则将订单 refundStatus 设为 1（并经 updateOrder(order, true) 更新 payStatus/payTime/updateTime）写入 `xhy_chamber_order` 后返回成功，失败则抛出 ValidateException。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求通过超管认证且 orderSn 参数绑定成功 | 触发条件：POST 请求进入 /superAdmin/pay/ali/refund -> 动作：按 orderSn 调用 orderService.getByOrderSn(orderSn)，构造 ZPExample 条件查询单条订单并判空 -> 操作对象：表 `xhy_chamber_order` -> 结果：若 order == null 则抛出 ValidateException("订单不存在")（HTTP 200，businessCode 447），否则返回订单实体 | `xhy_chamber_order` | 查得订单继续；未查得抛出 ValidateException（businessCode 447） | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L47-L51`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L99-L102` |
| 2 | order != null | 触发条件：订单存在 -> 动作：读取 order.getOrderSn() 与 order.getTotalFee() 并校验非空且退款金额不为 0 -> 操作对象：outTradeNo 与 refundAmount -> 结果：若 StringUtils.isBlank(outTradeNo) \|\| refundAmount == null \|\| refundAmount.equals(BigDecimal.ZERO)，抛出 ValidateException("订单号或退款金额不能为空")（HTTP 200，businessCode 447） | outTradeNo, refundAmount | 参数完整则继续；缺失或金额为 0 抛出 ValidateException（businessCode 447） | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L52-L57` |
| 3 | outTradeNo 非空白且 refundAmount 非空且非零 | 触发条件：订单号与退款金额有效 -> 动作：组装 out_trade_no 和 refund_amount 构造 AlipayTradeRefundRequest 并调用 alipayClient.certificateExecute(refundRequest) -> 操作对象：支付宝退款接口 -> 结果：若抛出 AlipayApiException，记录错误日志并抛出 ValidateException("退款失败")（HTTP 200，businessCode 447）；否则获得 refundResponse | AlipayClient | 获得 AlipayTradeRefundResponse 或抛出 ValidateException（businessCode 447） | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L60-L75` |
| 4 | refundResponse.isSuccess() == true | 触发条件：refundResponse.isSuccess() 为 true -> 动作：设置 order.setRefundStatus(1) 并调用 orderService.updateOrder(order, true) -> orderWriteSupport.updateOrder(order, true)，设置 payStatus=1、payTime 及 updateTime 后执行 orderMapper.updateByPrimaryKeySelective(order) -> 操作对象：表 `xhy_chamber_order` -> 结果：记录成功日志并返回 ResponseUtil.ok("退款成功")（HTTP 200，businessCode 0） | `xhy_chamber_order` | 更新 `xhy_chamber_order` 并返回 HTTP 200、businessCode 0、data="退款成功" | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L78-L82`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L126-L129`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L29-L35` |
| 5 | !refundResponse.isSuccess() | 触发条件：refundResponse.isSuccess() 为 false -> 动作：记录失败日志（含 orderSn 与 subMsg）并抛出异常 -> 操作对象：refundResponse.getSubMsg() -> 结果：抛出 ValidateException("退款失败：" + refundResponse.getSubMsg())（HTTP 200，businessCode 447） | AlipayTradeRefundResponse | 抛出 ValidateException（businessCode 447） | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L83-L86` |

### 5.2 副作用汇总

- **external_api** `AlipayClient#certificateExecute(AlipayTradeRefundRequest)`：构建 AlipayTradeRefundRequest（包含 out_trade_no 和 refund_amount），通过 alipayClient.certificateExecute(refundRequest) 向支付宝网关发起退款交易请求。（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L60-L71`）
- **db_write** ``xhy_chamber_order``：当 refundResponse.isSuccess() 为 true 时，设置 order.setRefundStatus(1) 并调用 orderService.updateOrder(order, true) -> orderWriteSupport.updateOrder(order, true)，设置 payStatus = 1、payTime = new Date()、updateTime = new Date() 后执行 orderMapper.updateByPrimaryKeySelective(order) 更新表 `xhy_chamber_order`。（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L78-L80`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L126-L129`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L30-L35`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 orderSn（MissingServletRequestParameterException） → 经 GlobeExceptionHandler 处理返回 HTTP 200，businessCode 443（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L47`）
- 按 orderSn 查询不到订单（order == null） → 抛出 ValidateException("订单不存在")，返回 HTTP 200，businessCode 447（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L49-L50`）
- outTradeNo 为空白或 refundAmount 为 null 或等于 BigDecimal.ZERO → 抛出 ValidateException("订单号或退款金额不能为空")，返回 HTTP 200，businessCode 447（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L55-L56`）
- 调用 alipayClient.certificateExecute(refundRequest) 抛出 AlipayApiException → 记录 error 日志并抛出 ValidateException("退款失败")，返回 HTTP 200，businessCode 447（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L71-L74`）
- 支付宝退款响应 refundResponse.isSuccess() 为 false → 记录 error 日志并抛出 ValidateException("退款失败：" + refundResponse.getSubMsg())，返回 HTTP 200，businessCode 447（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L83-L85`）

### 5.4 静态不可判定 / 待核实项

- alipayClient 的证书配置、应用参数及 AlipayTradeRefundResponse 若为 null 时 L78 可能触发的空指针行为未在切片中体现。
- 退款成功分支调用 updateOrder(order, true) 会重新设置 payStatus=1 与 payTime=new Date()，是否为业务预期需结合完整订单状态机确认。
- ZPExample 与 selectByExampleLimitOne 的底层 SQL 生成逻辑未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_chamber_order` | 无条件 | `orderMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L102` |
| `write` (DML) | `xhy_chamber_order` | L78 if (refundResponse.isSuccess()) | `orderMapper.updateByPrimaryKeySelective(order)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L35` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L49 if (order == null) | `new ValidateException("订单不存在")` | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L50` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L55 if (StringUtils.isBlank(outTradeNo) \|\| refundAmount == null \|\| refundAmount.equals(BigDecimal.ZERO)) | `new ValidateException("订单号或退款金额不能为空")` | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L56` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("退款失败")` | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L74` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L78 else !(refundResponse.isSuccess()) | `new ValidateException("退款失败：" + refundResponse.getSubMsg())` | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L85` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperAdminPayController#aliPayRefund(java.lang.String)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminPayController.java#L45-L87`
- `[L1 service]` `com.shy.db.service.impl.OrderServiceImpl#getByOrderSn(java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L98-L103`
- `[L1 service]` `com.shy.db.service.impl.OrderServiceImpl#updateOrder(com.shy.db.entity.XhyChamberOrder,boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L125-L130`（条件：`L78 if (refundResponse.isSuccess())`）
- `[L2 component]` `com.shy.db.service.support.OrderWriteSupport#updateOrder(com.shy.db.entity.XhyChamberOrder,boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L26-L36`（条件：`L78 if (refundResponse.isSuccess())`）
