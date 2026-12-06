# `POST /admin/pay_notify/refund/notify` — 退款回调

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `64ddce6bafbf77f0` |
| 声明路径模板 | `/admin/pay_notify/refund/notify` |
| 解析后路径 | `/admin/pay_notify/refund/notify` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.admin.controller.AdminPayNotifyController#refundNotify(javax.servlet.http.HttpServletRequest)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L462-L494` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：72） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

调用方无显式业务参数。

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（10 处） |

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1740` |
| `read` (SELECT) | `zp_pay_mch` | 无条件 | `payMchMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L76` |
| `write` (DML) | `xhy_pay_log` | L382 if (payLog == null) | `payLogMapper.insertSelective(payLog)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037` |
| `write` (DML) | `xhy_pay_log` | L387 if (payLog != null && payLog.getStatus() == 0) | `payLogMapper.updateByPrimaryKeySelective(payLog)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991` |
| `write` (DML) | `zp_pay_notify` | L484 if (requestBo.getRefundSuccess()) | `payNotifyMapper.updateByPrimaryKeySelective(payNotify)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459` |
| `write` (DML) | `zp_invoice_record` | L377 if (!isPart) | `invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269` |
| `read` (SELECT) | `xhy_global_config` | L265 if (needUpdateForm) | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `read` (SELECT) | `xhy_global_form_config` | L265 if (needUpdateForm) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | L106 if (record.getInvoiceHeaderAnswer() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L106 if (record.getInvoiceHeaderAnswer() != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_user` | L3260 if (updateUserInfo) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | `new ValidateException("当前用户已经提交退款申请， 请勿重复提交")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L128 if (CollUtil.isEmpty(businessInfos)) | `new ValidateException("发票信息保存失败，无效的税号！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L133 if (businessInfo == null) | `new ValidateException("发票信息保存失败，发票抬头错误！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L106 if (record.getInvoiceHeaderAnswer() != null) | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3260 if (updateUserInfo) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L360`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`hasKey` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2017`); `set` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2023`); `hasKey` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/72 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminPayNotifyController#refundNotify(javax.servlet.http.HttpServletRequest)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L462-L494`
- `[L1 component]` `com.shy.db.pay.context.PayNotifyRequestParserChain#parseRefund(javax.servlet.http.HttpServletRequest,java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/context/PayNotifyRequestParserChain.java#L66-L81`
- `[L1 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getByTradeNo(java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1736-L1741`
- `[L1 component]` `com.shy.db.pay.context.PayHandlerContext#getPayHandler(int)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/context/PayHandlerContext.java#L46-L49`（条件：`L484 if (requestBo.getRefundSuccess())`）
- `[L1 other]` `com.shy.db.pay.handler.AbstractPayHandler#doRefund(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L360-L364`（条件：`L484 if (requestBo.getRefundSuccess())`）
- `[L2 component]` `com.shy.db.pay.parser.impl.FuiouPayNotifyRequestParser#parseRefund(javax.servlet.http.HttpServletRequest,java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/parser/impl/FuiouPayNotifyRequestParser.java#L95-L135`
- `[L2 component]` `com.shy.db.pay.parser.impl.HuaXiaPayNotifyRequestParser#parseRefund(javax.servlet.http.HttpServletRequest,java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/parser/impl/HuaXiaPayNotifyRequestParser.java#L46-L49`
- `[L2 other]` `com.shy.db.pay.handler.AbstractPayHandler#refund(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L358-L358`（条件：`L484 if (requestBo.getRefundSuccess())`）
- `[L2 other]` `com.shy.db.pay.handler.AbstractPayHandler#updateRefundStatus(com.shy.db.entity.TkPayNotify,com.shy.db.service.PayNotifyService,boolean,com.shy.db.entity.XhyPayLog)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L368-L396`（条件：`L484 if (requestBo.getRefundSuccess())`）
- `[L3 component]` `com.shy.db.pay.parser.impl.FuiouPayNotifyRequestParser#readJsonParams(javax.servlet.http.HttpServletRequest)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/parser/impl/FuiouPayNotifyRequestParser.java#L158-L176`
- `[L3 service]` `com.shy.db.service.impl.PayMchServiceImpl#getByMchId(java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L72-L77`
- `[L3 component]` `com.shy.db.pay.parser.impl.FuiouPayNotifyRequestParser#verifySign(java.util.Map,java.lang.String,java.lang.String,java.lang.String[])` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/parser/impl/FuiouPayNotifyRequestParser.java#L137-L156`
- `[L3 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#updateInvoiceStatus(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1475-L1484`（条件：`L377 if (!isPart)`）
- `[L3 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#createPayLog(java.lang.Integer,java.lang.Integer,java.math.BigDecimal,java.util.List,int,int)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2012-L2039`（条件：`L382 if (payLog == null)`）
- `[L3 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#updatePayLog(com.shy.db.entity.XhyPayLog)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1989-L1992`（条件：`L387 if (payLog != null && payLog.getStatus() == 0)`）
- `[L3 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#updateById(com.shy.db.entity.TkPayNotify)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L456-L460`（条件：`L484 if (requestBo.getRefundSuccess())`）
- `[L4 other]` `com.shy.db.pay.util.FuiouPayUtil#md5Sign(java.util.Map,java.lang.String,java.lang.String[])` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L82-L98`
- `[L4 service]` `com.shy.db.service.impl.InvoiceServiceImpl#updateById(com.shy.db.entity.ZpInvoiceRecord,boolean)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L263-L270`（条件：`L377 if (!isPart)`）
- `[L4 other]` `com.shy.common.util.RedisUtil#hasKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82`（条件：`L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))`）
- `[L4 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`（条件：`L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L382 if (payLog == null)`）
- `[L5 other]` `com.shy.common.util.Md5Util#encoder32ByMd5(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/Md5Util.java#L32-L54`
- `[L5 service]` `com.shy.db.service.impl.InvoiceServiceImpl#dealFormAnswer(com.shy.db.entity.ZpInvoiceRecord)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L103-L137`（条件：`L265 if (needUpdateForm)`）
- `[L5 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L186 else !(time > 0)`）
