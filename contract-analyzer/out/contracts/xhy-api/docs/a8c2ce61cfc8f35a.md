# `POST /admin/pay_notify/reject` — 驳回修改

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a8c2ce61cfc8f35a` |
| 声明路径模板 | `/admin/pay_notify/reject` |
| 解析后路径 | `/admin/pay_notify/reject` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminPayNotifyController#reject(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L668-L682` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：38） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 112 | `audit` | `aop.admin-operate-log` | 在业务执行前提取操作摘要并在 finally 中异步记录管理员操作日志（操作人、内容、shId、类型、客户端 IP）；全程异常吞掉并记日志，不会阻断请求也不会修改返回值。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `notifyId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `tips` | `java.lang.String` | 否 | - |  |
| `queryOrForm` | `note` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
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
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端对线下支付记录执行驳回修改：POST /admin/pay_notify/reject 先按 notifyId+shId 校验支付订单归属，再读取订单并拦截已删除、已到账订单，最终用条件更新把支付通知置为驳回。接口要求管理端登录态（Bearer 令牌 + /admin 主体类型校验，开发环境可内网免登注入租户），并记录管理员操作审计日志；订单有 userId 时异步推送站内信并写 xhy_user_message。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 校验支付订单归属：payNotifyService.validatePayNotify(notifyId,shId) 内部执行 payNotifyMapper.selectByPrimaryKeyWithTenant(notifyId,shId)，未命中抛 BizException(456)。 | zp_pay_notify | 订单不存在返回 HTTP 200、业务码 456；存在则继续。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L675-L681`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L498-L504` |
| 2 | 无条件（前置校验通过后执行） | 读取支付通知：reject 内 getById(notifyId) 执行 payNotifyMapper.selectByPrimaryKey(notifyId)，返回 null 时抛 ValidateException（业务码 447）。 | zp_pay_notify | 订单不存在返回 HTTP 200、业务码 447；存在则继续。 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1421-L1423`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491` |
| 3 | 无条件（前置校验通过后执行） | 拦截已删除订单：AssertUtils.error(Objects.equals(notify.getDeleted(),1),...) 为真时抛 ValidateException（业务码 447）。 |  | deleted=1 的订单返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1426` |
| 4 | 无条件（前置校验通过后执行） | 执行条件更新：payNotifyMapper.rejectIfNotPaid(notifyId,tips,note) 更新 zp_pay_notify，再以 AssertUtils.error(rows == 0,...) 校验影响行数。 | zp_pay_notify | rows>0 驳回成功；rows==0 返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1428-L1429` |
| 5 | 仅在 L1431 if (notify.getUserId() != null) 成立时触发 | 异步发送通知：subscribeTemplateService.push(shId,userId,notifyId.longValue(),SystemMessageTypeEnum.PAY_NOTIFY_REJECT,null,null)（@Async）。 | xhy_user_message | 通知异步执行，不阻塞接口返回。 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1431-L1432`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85-L88` |
| 6 | 仅在 L151 if (messageType != null) 成立时触发 | 写入站内信：订阅模板服务执行 userMessageMapper.insertSelective(message) 插入 xhy_user_message。 | xhy_user_message | 新增一条站内信记录，接口返回 ResponseUtil.ok()（业务码 0）。 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L151-L164` |

### 5.2 副作用汇总

- **db_write** `zp_pay_notify`：payNotifyMapper.rejectIfNotPaid(notifyId,tips,note) 条件更新支付通知为驳回（UPDATE zp_pay_notify）。（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1428`）
- **db_write** `xhy_user_message`：userMessageMapper.insertSelective(message) 插入站内信（INSERT xhy_user_message）。（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **redis** `Constants.MINA_TOKEN + appId`：推送链路读取/写入微信公众号 token 缓存 redisUtil.get/set。（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）
- **other** `SubscribeTemplateServiceImpl.push`：@Async 异步推送通知，副作用在异步线程执行。（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`）

### 5.3 边界条件与异常分支

- notifyId 缺失 → 返回 HTTP 200、业务码 443（缺少必填请求参数）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- notifyId 等参数类型转换失败 → 返回 HTTP 200、业务码 445。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 租户上下文注入失败 → 返回 HTTP 200、业务码 426。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- validatePayNotify 未查到该租户支付订单 → 返回 HTTP 200、业务码 456（未找到支付订单！）。（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L503-L504`）
- reject 内 getById 返回 null → 返回 HTTP 200、业务码 447（支付信息有误！）。（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1421-L1423`）
- 订单 deleted=1（已删除） → 返回 HTTP 200、业务码 447（订单已删除，不能驳回！）。（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1426`）
- rejectIfNotPaid 影响行数为 0（订单已到账） → 返回 HTTP 200、业务码 447（订单已到账，不能驳回！）。（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1428-L1429`）
- 雪花 ID 生成时钟回拨（异步推送链路） → 返回 HTTP 200、系统异常（RuntimeException，无业务码）。（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）

### 5.4 静态不可判定 / 待核实项

- rejectIfNotPaid 为 MyBatis 动态 SQL（if/set），具体更新列未在切片中展开。
- push 内部通知渠道（微信模板/短信/邮件）选择依赖协会配置，失败处理无法静态确认。
- 源码切片仅保留 24/38 个方法，推送链路次要分支可能未覆盖。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (UPDATE) | `zp_pay_notify` | 无条件 | `payNotifyMapper.rejectIfNotPaid(notifyId,tips,note)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1428` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L367-378` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByPrimaryKeyWithTenant(notifyId,shId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L498` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByPrimaryKey(notifyId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490` |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `xhy_user` | L1431 if (notify.getUserId() != null) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber` | L1431 if (notify.getUserId() != null) | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | L1431 if (notify.getUserId() != null) | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `zp_login` | L1431 if (notify.getUserId() != null) | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_subscribe_template` | L1431 if (notify.getUserId() != null) | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_chamber` | L1431 if (notify.getUserId() != null) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L503 if (getByIdAndShId(notifyId,shId) == null) | `new BizException(456,"未找到支付订单！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1422 if (notify == null) | `new ValidateException("支付信息有误！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1423` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(Objects.equals(notify.getDeleted(),1),"订单已删除，不能驳回！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1426` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(rows == 0,"订单已到账，不能驳回！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1429` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1431 if (notify.getUserId() != null) | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/38 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminPayNotifyController#reject(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L668-L682`
- `[L1 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#validatePayNotify(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L501-L506`
- `[L1 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#reject(java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1413-L1434`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getByIdAndShId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L493-L499`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491`
- `[L2 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L5 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L5 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpAppIdByShId(java.lang.Integer,int)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L5 service]` `com.shy.db.member.spi.LoginReadSpiImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpOpenIdByUnionId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpTemplateId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#resolveNoticeLink(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L5 component]` `com.shy.db.notice.handler.CompositeNoticeHandler#notice(com.shy.db.notice.NoticeParam)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L151 if (messageType != null)`）
- `[L5 other]` `com.shy.db.notice.VarReplaceBo#formatContent(java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L62-L65`（条件：`L151 if (messageType != null)`）
- `[L5 other]` `com.shy.db.notice.VarReplaceBo#formatContent()` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L57-L60`（条件：`L151 if (messageType != null)`）
- `[L6 service]` `com.shy.db.member.spi.LoginReadSpiImpl#toBo(com.shy.db.entity.ZpLogin)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L47-L54`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L6 component]` `com.shy.db.service.support.LoginQuerySupport#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43`（条件：`L1431 if (notify.getUserId() != null)`）
- `[L6 service]` `com.shy.common.wechat.XhyWxOpenService#getWxOpenComponentService()` → `xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
