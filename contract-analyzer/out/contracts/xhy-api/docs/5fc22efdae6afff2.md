# `POST /mina/wx/bizCard/exchangeAudit` — 名片交换审核

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5fc22efdae6afff2` |
| 声明路径模板 | `/${minaCp.name}/wx/bizCard/exchangeAudit` |
| 解析后路径 | `/mina/wx/bizCard/exchangeAudit` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxBizCardController#exchangeAudit(java.lang.Long,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxBizCardController.java#L39-L47` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：39） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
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
| `queryOrForm` | `messageId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `auditStatus` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端名片交换审核接口（POST /mina/wx/bizCard/exchangeAudit）：按当前登录 userId+messageId 定位交换记录，auditStatus=1 同意时异步推送答复通知并写入双方名片夹，非 1 时仅置审核状态 -1，最后统一更新交换记录。会员端 /mina/** 走匿名准入+签名校验，userId 由 @RequestUser 注入，开发环境内网直连可免登。写 xhy_biz_card_exchange、xhy_biz_card_holder、xhy_user_message 三表，并伴随 @Async 通知与 Redis 缓存读取。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 @RequestParam messageId、auditStatus 与 @RequestUser 注入的 userId，调用 bizCardService.exchangeAudit(userId, messageId, auditStatus)，成功返回 ResponseUtil.ok() | bizCardService.exchangeAudit, ResponseUtil.ok() | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/wx/controller/WxBizCardController.java#L39-L47` |
| 2 | 无条件（前置校验通过后执行） | 按 messageId、targetId=userId、deleted=0 调用 cardExchangeMapper.selectByExampleLimitOne(example) 查询 xhy_biz_card_exchange | xhy_biz_card_exchange, cardExchangeMapper.selectByExampleLimitOne | 返回唯一交换记录，未命中返回 null | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L173-L178` |
| 3 | 仅在 L84 if (cardExchange == null) 成立时触发 | 抛出 ValidateException("未找到名片交换记录！") | ValidateException | HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L84-L86` |
| 4 | 仅在 L88 else !(auditStatus != 1) 成立时触发 | 置 auditStatus=1，调用 userMapper.selectByPrimaryKey(targetId) 读取 xhy_user；用户为空则抛 ValidateException("用户不存在！") | xhy_user, userMapper.selectByPrimaryKey | 取得目标用户信息，否则 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L90-L95`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L42-L46` |
| 5 | 仅在 L88 else !(auditStatus != 1) 成立时触发 | 构造 VarReplaceBo 后调用 subscribeTemplateService.push(shId, userId, null, BIZ_CARD_EXCHANGE_REPLY, ...) 异步发通知，再经 NoticeFutureAwaiter.await 有界等待并回写 replyMessageId | SubscribeTemplateServiceImpl.push, NoticeFutureAwaiter.await | 通知成功得到 messageId；超时/异常返回 null 按未通知成功处理 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L100-L106`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/NoticeFutureAwaiter.java#L49-L66` |
| 6 | 仅在 L151 if (messageType != null) 成立时触发 | 用 SequenceUtils.getLongSequence() 生成消息 ID 后调用 userMessageMapper.insertSelective(message) 写 xhy_user_message 站内消息 | xhy_user_message, userMessageMapper.insertSelective | 持久化一条站内消息并返回 messageId | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L151-L164` |
| 7 | 仅在 L88 else !(auditStatus != 1) 成立时触发 | addBizCardHolder 中两次调用 bizCardHolderMapper.insertSelective(cardHolder) 向 xhy_biz_card_holder 插入双方名片夹记录（第二条交换 userId/targetId） | xhy_biz_card_holder, bizCardHolderMapper.insertSelective | 新增两条互相可见的名片夹记录 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L158-L171` |
| 8 | 无条件（前置校验通过后执行） | 对内存中已赋 updateTime、auditStatus、replyMessageId 的既有记录调用 cardExchangeMapper.updateByPrimaryKeySelective(cardExchange) 更新 xhy_biz_card_exchange | xhy_biz_card_exchange, cardExchangeMapper.updateByPrimaryKeySelective | 审核结果落库：拒绝为 -1、同意为 1 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L107-L110` |

### 5.2 副作用汇总

- **db_write** `xhy_biz_card_exchange`：cardExchangeMapper.updateByPrimaryKeySelective(cardExchange) 更新审核状态、updateTime、replyMessageId（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L110`）
- **db_write** `xhy_biz_card_holder`：bizCardHolderMapper.insertSelective(cardHolder) 两条插入，记录双方名片可见关系（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L163`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L170`）
- **db_write** `xhy_user_message`：userMessageMapper.insertSelective(message) 写入站内消息（messageType 非空时）（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **event** `SubscribeTemplateServiceImpl.push`：@Async 异步推送订阅通知，由 CompositeNoticeHandler 动态分发微信模板/短信渠道（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`）
- **redis** `Redis（MINA_TOKEN 等键）`：通知链路解析二维码/令牌时通过 RedisUtil.get/set 读写缓存（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）

### 5.3 边界条件与异常分支

- 缺少必填参数 messageId 或 auditStatus → HTTP 200、业务码 443（MissingServletRequestParameterException 经 GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- messageId/auditStatus 类型转换失败 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException 经 GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 注入的登录用户上下文缺失 → HTTP 200、业务码 426（NoAuthorityException 经 GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 按 messageId+userId 查不到未删除的交换记录 → HTTP 200、业务码 447，提示“未找到名片交换记录！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L85`）
- 同意时按交换记录 targetId 查不到用户 → HTTP 200、业务码 447，提示“用户不存在！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L94`）
- auditStatus != 1（拒绝分支） → HTTP 200、业务码 0，仅将 auditStatus 置 -1 并更新记录，不推送通知、不写名片夹（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L88-L89`）
- 生成消息 ID 时系统时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException("Clock moved backwards. Refusing to generate id")，经全局异常处理器兜底返回失败业务码（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）
- 通知链路邮件发送失败 → HTTP 200、业务码 447（ValidateException“邮件发送失败!”）（`xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`）

### 5.4 静态不可判定 / 待核实项

- NoticeFutureAwaiter 默认等待超时秒数未在切片给出，超时后 replyMessageId 置 null。
- CompositeNoticeHandler.notice 源码被截断，微信模板/短信具体发送渠道与结果码无法静态确认。
- WxOpenReadSpiImpl.getMpTemplateId 源码被截断，服务号模板 ID 的取法不明。
- MyBatis 动态 SQL 与 Redis 缓存键的实际读写方未在闭包内展开。
- auditStatus 仅以 !=1 判断同意，其他取值是否等同拒绝未在切片中约束取值域。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_biz_card_exchange` | 无条件 | `cardExchangeMapper.updateByPrimaryKeySelective(cardExchange)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L110` |
| `read` (SELECT) | `xhy_biz_card_exchange` | 无条件 | `cardExchangeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L177` |
| `write` (DML) | `xhy_biz_card_holder` | L88 else !(auditStatus != 1) | `bizCardHolderMapper.insertSelective(cardHolder)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L163` |
| `write` (DML) | `xhy_biz_card_holder` | L88 else !(auditStatus != 1) | `bizCardHolderMapper.insertSelective(cardHolder)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L170` |
| `read` (SELECT) | `xhy_user` | L88 else !(auditStatus != 1) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `zp_chamber` | L88 else !(auditStatus != 1) | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | L88 else !(auditStatus != 1) | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `zp_login` | L88 else !(auditStatus != 1) | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_subscribe_template` | L88 else !(auditStatus != 1) | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_chamber` | L88 else !(auditStatus != 1) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L84 if (cardExchange == null) | `new ValidateException("未找到名片交换记录！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L85` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L93 if (user == null) | `new ValidateException("用户不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L94` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L88 else !(auditStatus != 1) | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/39 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxBizCardController#exchangeAudit(java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxBizCardController.java#L39-L47`
- `[L1 service]` `com.shy.db.service.impl.BizCardServiceImpl#exchangeAudit(java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L81-L111`
- `[L2 service]` `com.shy.db.service.impl.BizCardServiceImpl#getExchangeByMessageIdAndTargetId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L173-L178`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L88 else !(auditStatus != 1)`）
- `[L2 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88`（条件：`L88 else !(auditStatus != 1)`）
- `[L2 other]` `com.shy.db.notice.NoticeFutureAwaiter#await(java.util.concurrent.CompletableFuture,java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/NoticeFutureAwaiter.java#L35-L44`（条件：`L88 else !(auditStatus != 1)`）
- `[L2 service]` `com.shy.db.service.impl.BizCardServiceImpl#addBizCardHolder(com.shy.db.entity.XhyBizCardExchange)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L158-L171`（条件：`L88 else !(auditStatus != 1)`）
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`（条件：`L88 else !(auditStatus != 1)`）
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102`（条件：`L88 else !(auditStatus != 1)`）
- `[L3 other]` `com.shy.db.notice.NoticeFutureAwaiter#await(java.util.concurrent.CompletableFuture,long,java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/NoticeFutureAwaiter.java#L46-L66`（条件：`L88 else !(auditStatus != 1)`）
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171`（条件：`L88 else !(auditStatus != 1)`）
- `[L5 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`（条件：`L88 else !(auditStatus != 1)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpAppIdByShId(java.lang.Integer,int)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52`（条件：`L88 else !(auditStatus != 1)`）
- `[L5 service]` `com.shy.db.member.spi.LoginReadSpiImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35`（条件：`L88 else !(auditStatus != 1)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpOpenIdByUnionId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpTemplateId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176`（条件：`L88 else !(auditStatus != 1)`）
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#resolveNoticeLink(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298`（条件：`L88 else !(auditStatus != 1)`）
- `[L5 component]` `com.shy.db.notice.handler.CompositeNoticeHandler#notice(com.shy.db.notice.NoticeParam)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68`（条件：`L88 else !(auditStatus != 1)`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L151 if (messageType != null)`）
- `[L5 other]` `com.shy.db.notice.VarReplaceBo#formatContent(java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L62-L65`（条件：`L151 if (messageType != null)`）
- `[L5 other]` `com.shy.db.notice.VarReplaceBo#formatContent()` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L57-L60`（条件：`L151 if (messageType != null)`）
- `[L6 service]` `com.shy.db.member.spi.LoginReadSpiImpl#toBo(com.shy.db.entity.ZpLogin)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L47-L54`（条件：`L88 else !(auditStatus != 1)`）
- `[L6 component]` `com.shy.db.service.support.LoginQuerySupport#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43`（条件：`L88 else !(auditStatus != 1)`）
