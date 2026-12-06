# `POST /mina/wx/bizCard/exchangeApply` — 申请交换名片

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `98fdf7dbb54e8abf` |
| 声明路径模板 | `/${minaCp.name}/wx/bizCard/exchangeApply` |
| 解析后路径 | `/mina/wx/bizCard/exchangeApply` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxBizCardController#exchangeApply(java.lang.Long,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxBizCardController.java#L29-L37` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：38） |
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
| `queryOrForm` | `targetId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST 接口 /mina/wx/bizCard/exchangeApply 申请交换名片。会员端 /mina/** 匿名准入、Bearer 可选，userId 由 @RequestUser 上下文注入，targetId/shId 必填。核心流程先查重（已申请返回 447）并校验申请人存在（不存在 447），随后 @Async 异步发送名片交换系统消息（仅在 messageType != null 时写 xhy_user_message），再有界等待通知结果并写 xhy_biz_card_exchange，最后返回空 body 成功响应。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入业务方法后执行） | 调用 getExchangeExist(shId, userId, targetId)，执行 cardExchangeMapper.selectByExampleLimitOne(example) 按 userId+shId+deleted=0+targetId 查 xhy_biz_card_exchange；存在记录则 throw new ValidateException("您已提交过申请，请耐心等待！")。 | xhy_biz_card_exchange | 无重复申请则继续，否则返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L78`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L45-L47` |
| 2 | 无条件（查重通过后执行） | 调用 userService.getById(userId) → userQueryService.getById → userMapper.selectByPrimaryKey 查 xhy_user；为 null 时 throw new ValidateException("用户不存在！")。 | xhy_user | 用户存在则继续，否则返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L49-L51` |
| 3 | 无条件（用户校验通过后执行） | 用 user.getUsername() 组装 VarReplaceBo 后调用 subscribeTemplateService.push(shId, targetId, null, BIZ_CARD_EXCHANGE_APPLY, varReplaceBo, null)，该方法带 @Async 异步执行并返回 CompletableFuture。 | subscribeTemplateService.push, SystemMessageTypeEnum | 提交异步通知任务，返回 CompletableFuture 供有界等待 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L53-L56`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88` |
| 4 | 无条件（异步通知流程内执行） | 通知流程先 chamberReadSpi.getById(shId) 执行 tkChamberMapper.selectByPrimaryKey 查 zp_chamber，再 wxOpenReadSpi.getMpAppIdByShId 执行 zpWxMpAuthorizeMapper.selectOneByExample 查 zp_wx_mp_authorize。 | zp_chamber, zp_wx_mp_authorize | 得到商会信息与服务号 appId | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| 5 | 无条件（通知配置查询继续执行） | loginReadSpi.getByUserId 执行 loginMapper.selectByExampleLimitOne 查 zp_login；getTemplateIdByScenarioId 执行 templateMapper.selectOneByExample 查 zp_subscribe_template；随后 compositeNoticeHandler.notice(param) 派发通知。 | zp_login, zp_subscribe_template | 组装 NoticeParam 并派发通知，返回发送状态 status | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| 6 | 仅在 L151 if (messageType != null) 成立时触发 | 用 SequenceUtils.getLongSequence() 生成 messageId 后执行 userMessageMapper.insertSelective(message) 写入 xhy_user_message（含 userId/shId/type/subStatus/title/linkId）。 | xhy_user_message | 新增一条系统消息记录并回传 messageId | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L151-L164` |
| 7 | 无条件（通知任务提交后执行） | 调用 NoticeFutureAwaiter.await(result, scene) 有界等待通知结果；超时、中断或执行异常均返回 null 并打 WARN，不阻断主请求。 | NoticeFutureAwaiter, CompletableFuture | 得到 NoticeResult 或 null（未通知成功） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L60-L61`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/NoticeFutureAwaiter.java#L49-L65` |
| 8 | 无条件（通知等待完成后执行） | 构造 XhyBizCardExchange（shId/userId/targetId/createTime/updateTime/messageId）并 cardExchangeMapper.insertSelective(exchangeExist) 写入 xhy_biz_card_exchange，控制器 ResponseUtil.ok() 返回成功。 | xhy_biz_card_exchange | 返回 HTTP 200、业务码 0（messageId 可能为 null） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L63-L71`, `xhy-api/src/main/java/com/shy/wx/controller/WxBizCardController.java#L34-L36` |

### 5.2 副作用汇总

- **db_write** `xhy_biz_card_exchange`：cardExchangeMapper.insertSelective(exchangeExist) 在通知等待后写入名片交换申请记录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L71`）
- **db_write** `xhy_user_message`：userMessageMapper.insertSelective(message) 在 @Async 通知流程内写入系统消息，仅在 L151 if (messageType != null) 时执行（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **event** `subscribeTemplateService.push (@Async 系统消息)`：名片交换申请通知异步推送，经 compositeNoticeHandler.notice 派发，并查询 zp_chamber、zp_wx_mp_authorize、zp_login、zp_subscribe_template（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L55-L56`）
- **redis** `RedisUtil/WxQrCodeUtil MINA_TOKEN 缓存`：通知链路涉及的微信开放平台 access token 缓存读写（redisUtil.get/set Constants.MINA_TOKEN+appId）（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）

### 5.3 边界条件与异常分支

- 同一 shId+userId+targetId 已存在未删除的交换申请记录 → 返回 HTTP 200、业务码 447，提示您已提交过申请，请耐心等待！（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L45-L47`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- 当前 userId 在 xhy_user 中不存在 → 返回 HTTP 200、业务码 447，提示用户不存在！（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L49-L51`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 缺少必填参数 targetId 或 shId → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- targetId/shId 类型转换失败或为空值串 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 上下文用户注入缺失/解析失败 → 返回 HTTP 200、业务码 426（NoAuthorityException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 通知超时、被中断或异步执行异常 → NoticeFutureAwaiter.await 返回 null（仅 WARN 日志），messageId 落库为 null，主请求仍返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/NoticeFutureAwaiter.java#L49-L65`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L60-L61`）
- 异步通知抛异常（如雪花 ID 时钟回拨 RuntimeException、邮件发送失败 ValidateException） → 异常经 CompletableFuture 由 await 捕获，按未通知成功处理；主请求仍返回 HTTP 200、业务码 0（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`, `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`）

### 5.4 静态不可判定 / 待核实项

- SystemMessageTypeEnum、ReceiptSendTypeEnum 的枚举值与通知派发策略未在 digest 中完整给出。
- getTemplateIdByScenarioId、resolveNoticeLink、CompositeNoticeHandler.notice 源码被截断，模板与短链解析细节无法确认。
- 通知由 @Async 线程执行，与主请求并发，push 内部查询顺序无法静态保证。
- zp_wx_open_fans 仅在 mpAppId/openId/unionId 均非空的分支内查询（分支文本被截断）。
- 通知链路中 access token 缓存的具体 key 与过期策略由 WxQrCodeUtil 实现细节决定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_biz_card_exchange` | 无条件 | `cardExchangeMapper.insertSelective(exchangeExist)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L71` |
| `read` (SELECT) | `xhy_biz_card_exchange` | 无条件 | `cardExchangeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L78` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | 无条件 | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_subscribe_template` | 无条件 | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L46 if (exchangeExist != null) | `new ValidateException("您已提交过申请，请耐心等待！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L47` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L50 if (user == null) | `new ValidateException("用户不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L51` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/38 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxBizCardController#exchangeApply(java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxBizCardController.java#L29-L37`
- `[L1 service]` `com.shy.db.service.impl.BizCardServiceImpl#exchangeApply(java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L43-L72`
- `[L2 service]` `com.shy.db.service.impl.BizCardServiceImpl#getExchangeExist(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/BizCardServiceImpl.java#L74-L79`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L2 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88`
- `[L2 other]` `com.shy.db.notice.NoticeFutureAwaiter#await(java.util.concurrent.CompletableFuture,java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/NoticeFutureAwaiter.java#L35-L44`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102`
- `[L3 other]` `com.shy.db.notice.NoticeFutureAwaiter#await(java.util.concurrent.CompletableFuture,long,java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/NoticeFutureAwaiter.java#L46-L66`
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171`
- `[L5 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpAppIdByShId(java.lang.Integer,int)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52`
- `[L5 service]` `com.shy.db.member.spi.LoginReadSpiImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35`
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpOpenIdByUnionId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpTemplateId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176`
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#resolveNoticeLink(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298`
- `[L5 component]` `com.shy.db.notice.handler.CompositeNoticeHandler#notice(com.shy.db.notice.NoticeParam)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L151 if (messageType != null)`）
- `[L5 other]` `com.shy.db.notice.VarReplaceBo#formatContent(java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L62-L65`（条件：`L151 if (messageType != null)`）
- `[L5 other]` `com.shy.db.notice.VarReplaceBo#formatContent()` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L57-L60`（条件：`L151 if (messageType != null)`）
- `[L6 service]` `com.shy.db.member.spi.LoginReadSpiImpl#toBo(com.shy.db.entity.ZpLogin)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L47-L54`
- `[L6 component]` `com.shy.db.service.support.LoginQuerySupport#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43`
- `[L6 service]` `com.shy.common.wechat.XhyWxOpenService#getWxOpenComponentService()` → `xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
