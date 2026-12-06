# `POST /server/message/pushSubscribeTemplateBatch` — pushSubscribeTemplateBatch

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fe4ba2cceffdd6a7` |
| 声明路径模板 | `/server/message/pushSubscribeTemplateBatch` |
| 解析后路径 | `/server/message/pushSubscribeTemplateBatch` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.MessageServer#pushSubscribeTemplateBatch(java.lang.Integer,java.util.List,java.lang.Long,int,java.lang.String)` |
| 声明返回类型 | `void` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/MessageServer.java#L27-L33` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：34） |
| 内部 Feign 调用方 | `MessagePushClient.pushSubscribeTemplateBatch(java.lang.Integer,java.util.List,java.lang.Long,int,java.lang.String)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `userIds` | `java.util.List<java.lang.Long>` | 是 | - |  |
| `queryOrForm` | `id` | `java.lang.Long` | 否 | - |  |
| `queryOrForm` | `messageType` | `int` | 是 | - |  |
| `queryOrForm` | `formatContent` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `-` | `empty` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：订阅模板消息批量推送接口：POST /server/message/pushSubscribeTemplateBatch 按 shId、userIds、messageType 为每个 userId 异步推送通知。路由在安全链白名单内（public_ignore_path），跳过认证与主体校验，缺参/类型错误映射 443/445，通知失败可映射 447。控制器循环调用 subscribeTemplateService.push（@Async），每个用户独立查 xhy_user、机构/公众号/登录/订阅模板数据并条件读公众号粉丝表，执行 compositeNoticeHandler.notice 后向 xhy_user_message 插入站内消息；控制器无返回体。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入控制器后先完成参数绑定） | @RequestParam 绑定 shId、userIds（必填）、messageType（必填 int）及可选 id、formatContent，缺失或类型错误在进入业务前被拦截 | shId, userIds, messageType | 缺参返回 HTTP 200、业务码 443；类型/绑定失败返回 HTTP 200、业务码 445；否则继续 | `xhy-api/src/main/java/com/shy/server/MessageServer.java#L27-L33`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66` |
| 2 | 无条件（参数绑定后执行） | 构造 VarReplaceBo(content=formatContent)，for (Long userId : userIds) 循环调用 subscribeTemplateService.push(shId,userId,id,...)，每次调用均提交 @Async 异步任务 | VarReplaceBo, userIds, subscribeTemplateService.push | 控制器不等待结果立即返回空体（HTTP 200、empty），每个用户各自异步推送 | `xhy-api/src/main/java/com/shy/server/MessageServer.java#L27-L33`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88` |
| 3 | 无条件（每个用户的异步任务开始后） | userService.getById(userId) → UserQueryServiceImpl 执行 userMapper.selectByPrimaryKey(userId) 读取 xhy_user；该用户不存在则记日志并返回 success=false | xhy_user, userMapper.selectByPrimaryKey | 该用户结束流程，不发通知、不写消息；存在则带 XhyUser 继续 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47` |
| 4 | 无条件（用户存在时执行） | chamberReadSpi.getById(shId) → tkChamberMapper.selectByPrimaryKey(shId) 读 zp_chamber；wxOpenReadSpi.getMpAppIdByShId(shId,2) → zpWxMpAuthorizeMapper.selectOneByExample 读 zp_wx_mp_authorize | zp_chamber, zp_wx_mp_authorize | 得到机构信息 ChamberBo 与服务号 appId（未授权时为 null） | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| 5 | 无条件（用户存在时执行） | loginReadSpi.getByUserId(user.getId()) → LoginQuerySupport 执行 loginMapper.selectByExampleLimitOne(example) 读 zp_login，取 openId 与 unionId | zp_login, loginMapper.selectByExampleLimitOne | 得到登录记录 LoginBo（可能为 null） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35` |
| 6 | 仅在 L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) 成立时触发 | wxOpenReadSpi.getMpOpenIdByUnionId(unionId,mpAppId) 执行 zpWxOpenFansMapper.selectOneByExample(example) 读 zp_wx_open_fans，并 getMpTemplateId 取公众号模板 id | zp_wx_open_fans, zpWxOpenFansMapper.selectOneByExample | 得到公众号 openId 与模板消息 templateId（查询不到时为 null） | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101` |
| 7 | 无条件（前置数据读取后执行） | getTemplateIdByScenarioId(shId,3) → templateMapper.selectOneByExample(example) 读 zp_subscribe_template；resolveNoticeLink → shortLinkService.getDefaultLink → chamberMapper.selectByPrimaryKey(shId) 读 zp_chamber | zp_subscribe_template, zp_chamber | 得到订阅模板配置与默认跳转链接（纯短信发送类型时链接置空串） | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |
| 8 | 无条件（通知参数组装完成后执行） | 组装 NoticeParam 并调用 compositeNoticeHandler.notice(param)，按机构 noticeOrder 依次执行通知处理器，单处理器异常被捕获置 -1，首个返回 >0 的值即 status | NoticeParam, compositeNoticeHandler.notice | 得到该用户的通知结果 status（全部失败为 -1） | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L148` |
| 9 | 仅在 L151 if (messageType != null) 成立时触发 | SequenceUtils.getLongSequence() 生成 messageId，构造 XhyUserMessage（userId、shId、type、subStatus=status、title、linkId、params）并 userMessageMapper.insertSelective(message) 写入 xhy_user_message | xhy_user_message, userMessageMapper.insertSelective | 为该用户新增一条站内消息，messageId 回填 NoticeResult | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L151-L165` |
| 10 | 无条件（循环提交完毕） | 每个异步任务组装 NoticeResult(messageId, success=status>0) 返回；控制器不等待异步结果，直接结束 | NoticeResult, pushSubscribeTemplateBatch | 返回 HTTP 200，响应体为空 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L167-L170`, `xhy-api/src/main/java/com/shy/server/MessageServer.java#L27-L33` |

### 5.2 副作用汇总

- **db_write** `xhy_user_message`：每个 userId 一个异步任务，userMessageMapper.insertSelective(message)（SubscribeTemplateServiceImpl#L164）在 L151 if (messageType != null) 分支向 xhy_user_message 插入站内消息（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **other** `Spring @Async 异步线程`：SubscribeTemplateServiceImpl.push 标注 @Async（#L85、#L91），控制器循环提交异步任务后立即返回空体，通知发送与落库在异步线程完成（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`）
- **redis** `Redis 缓存 Constants.MINA_TOKEN+appId`：闭包内 RedisUtil.get/set 以 Constants.MINA_TOKEN+appId 读取并缓存微信服务号 token（TTL 7000s）（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）

### 5.3 边界条件与异常分支

- 缺少 shId、userIds 或 messageType 请求参数 → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- messageType 非整数或 userIds 元素非 Long 等参数类型错误 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- userIds 中某个 userId 对应用户不存在 → 该用户的异步任务记日志并返回 success=false、不写消息，其余用户继续；接口仍返回 HTTP 200 空体（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L96-L100`）
- 邮件通知发送失败（MailUtil 抛出 ValidateException） → 返回 HTTP 200、业务码 447（邮件发送失败!）（`xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 生成 messageId 时系统时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException(Clock moved backwards...)，该用户异步任务失败；接口已返回 HTTP 200 空体（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）
- SystemMessageTypeEnum.getByType(messageType) 返回 null → L151 if (messageType != null) 不成立，不插入 xhy_user_message，仍执行通知发送（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L151-L165`）
- 某个用户的全部通知处理器均未返回 >0（status=-1） → HTTP 200 空体；messageType 非空时仍插入 subStatus=-1 的 xhy_user_message，NoticeResult.success=false（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L148-L168`）

### 5.4 静态不可判定 / 待核实项

- userIds 为空列表时参数绑定结果是 443 还是静默无操作，digest 未给出
- 每个 userId 独立异步 push，同一 shId 的机构、公众号与订阅模板数据会被重复查询
- SystemMessageTypeEnum.getByType 对未知枚举值的具体行为未包含在切片中
- 控制器始终传入非 null VarReplaceBo，L129 if (varReplaceBo == null) 分支不会进入
- compositeNoticeHandler 按机构 noticeOrder 选出的具体通知处理器由运行时配置决定
- 订阅模板查询与 shortLinkService.getDefaultLink 实现被截断，只能确认读取的表

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | 无条件 | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_subscribe_template` | 无条件 | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/34 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.MessageServer#pushSubscribeTemplateBatch(java.lang.Integer,java.util.List,java.lang.Long,int,java.lang.String)` → `xhy-api/src/main/java/com/shy/server/MessageServer.java#L27-L33`
- `[L1 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88`
- `[L2 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L4 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`
- `[L4 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpAppIdByShId(java.lang.Integer,int)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52`
- `[L4 service]` `com.shy.db.member.spi.LoginReadSpiImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35`
- `[L4 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpOpenIdByUnionId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L4 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpTemplateId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176`
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#resolveNoticeLink(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298`
- `[L4 component]` `com.shy.db.notice.handler.CompositeNoticeHandler#notice(com.shy.db.notice.NoticeParam)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L151 if (messageType != null)`）
- `[L4 other]` `com.shy.db.notice.VarReplaceBo#formatContent(java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L62-L65`（条件：`L151 if (messageType != null)`）
- `[L4 other]` `com.shy.db.notice.VarReplaceBo#formatContent()` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L57-L60`（条件：`L151 if (messageType != null)`）
- `[L5 service]` `com.shy.db.member.spi.LoginReadSpiImpl#toBo(com.shy.db.entity.ZpLogin)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L47-L54`
- `[L5 component]` `com.shy.db.service.support.LoginQuerySupport#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43`
- `[L5 service]` `com.shy.common.wechat.XhyWxOpenService#getWxOpenComponentService()` → `xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38`（条件：`L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)`）
- `[L5 service]` `com.shy.db.service.impl.SubscribeTemplateConfigServiceImpl#getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L23-L31`
- `[L5 service]` `com.shy.db.service.impl.ShortLinkServiceImpl#getDefaultLink(java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L34-L38`
- `[L5 component]` `com.shy.db.notice.handler.MailNoticeHandler#notice(com.shy.db.notice.NoticeParam)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/MailNoticeHandler.java#L27-L41`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L151 if (messageType != null)`）
