# `POST /admin/pay_notify/noPayOrderInform` — 无支付凭证通知

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `9c3ab90af1bd4f5a` |
| 声明路径模板 | `/admin/pay_notify/noPayOrderInform` |
| 解析后路径 | `/admin/pay_notify/noPayOrderInform` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminPayNotifyController#noPayOrderInform(java.lang.Integer,java.util.List)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L698-L709` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：62） |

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
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `notifyIds` | `java.util.List<java.lang.Integer>` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `445` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 445
    },
    "errmsg": {
      "const": "参数值不对"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端无支付凭证通知接口（POST /admin/pay_notify/noPayOrderInform），需 admin_required（Bearer 会话 + /admin 主体校验，开发环境内网直连可免登），@RequestShId 注入租户 shId，notifyIds 经 @RequestParam 传入。先逐单校验支付单租户归属，再批量读 zp_pay_notify、按 shId 分组并按 NOTICE_BATCH_SIZE 分批构造 NO_PAY_ORDER 消息，交由 @Async batchPush 异步发送，最后仅在首条消息已有 ID 时批量更新、否则批量插入 xhy_user_message。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端鉴权与参数绑定：@RequestShId 注入 shId、@RequestParam 绑定 notifyIds；CollUtil.isEmpty(notifyIds) 时返回 ResponseUtil.badArgumentValue() | AdminPayNotifyController#noPayOrderInform, notifyIds, tenant.shId | notifyIds 为空返回 HTTP 200、业务码 445；缺少参数 443、上下文缺失 426 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L698-L703` |
| 2 | 无条件（前置校验通过后执行） | 遍历 notifyIds 逐个 validatePayNotify，调用 payNotifyMapper.selectByPrimaryKeyWithTenant(notifyId,shId) 读 zp_pay_notify 校验归属，查不到即抛 BizException(456) | zp_pay_notify, payNotifyMapper.selectByPrimaryKeyWithTenant | 任一支付单不存在或跨租户返回 HTTP 200、业务码 456（未找到支付订单！） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L498`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504` |
| 3 | 无条件（前置校验通过后执行） | noPayOrderInform 调用 getByIds→payNotifyQueryService.getByIds，经 payNotifyMapper.selectByExample 按 id in 且 deleted=0 读 zp_pay_notify | zp_pay_notify, payNotifyMapper.selectByExample | 得到 notifyId→支付单映射；空入参返回空列表 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L745` |
| 4 | 无条件（前置校验通过后执行） | 过滤 userId 为空后按 shId 分组，再用 CollUtil.split(Constants.NOTICE_BATCH_SIZE) 分批组装 NO_PAY_ORDER 类型 XhyUserMessage（标题与 linkId） | XhyUserMessage, Constants.NOTICE_BATCH_SIZE | 得到按租户与批次划分的待发消息列表 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1442-L1456` |
| 5 | 无条件（前置校验通过后执行） | 逐批调用 subscribeTemplateService.batchPush(shId,messageType,messageList,ALL,null)，目标方法标注 @Async(noticeTaskExecutor) 异步执行 | SubscribeTemplateServiceImpl#batchPush, noticeTaskExecutor | 主线程不等待通知完成，接口继续返回成功 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1456-L1457`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L198-L199` |
| 6 | 无条件（前置校验通过后执行） | batchPush 读取通知配置：getTemplateIdByScenarioId 读 zp_subscribe_template，chamberReadSpi.getById 读 zp_chamber | zp_subscribe_template, zp_chamber, getTemplateIdByScenarioId | 得到订阅模板与协会信息，二者均可能为 null | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L204-L205`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| 7 | 无条件（前置校验通过后执行） | wxOpenReadSpi.getMpAppIdByShId(shId,2) 经 zpWxMpAuthorizeMapper.selectOneByExample 读 zp_wx_mp_authorize 取公众号 appId | zp_wx_mp_authorize, getMpAppIdByShId | 得到 mpAppId（可为 null，后续公众号分支据此判断） | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L214`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| 8 | 仅在 L217 if (CommonUtil.isNotBlank(mpAppId)) 成立时触发 | 调用 zpWxOpenFansMapper.getMpOpenIdByUserIds(shId,userIds,appId) 读 zp_login/zp_wx_open_fans 取会员公众号 openId，并 getMpTemplateId 取模板 | zp_login, zp_wx_open_fans, zpWxOpenFansMapper.getMpOpenIdByUserIds | 得到 userId→mpOpenId 映射与 mpTemplateId；mpAppId 为空时跳过该分支 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L217-L219`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L72` |
| 9 | 无条件（前置校验通过后执行） | loginReadSpi.getByUserIds 读 zp_login 组装 NoticeParam，循环 messages 调 compositeNoticeHandler.notice(param)，单条异常置 subStatus 失败值并继续 | zp_login, CompositeNoticeHandler#notice | 每条消息得到发送状态，单条失败不中断整批 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L221-L278`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L58` |
| 10 | 仅在 L282 if (messages.get(0).getId() != null) 成立时触发 | 调用 userMessageMapper.batchUpdateSelective(messages) 批量更新 xhy_user_message 的发送状态 | xhy_user_message, userMessageMapper.batchUpdateSelective | 已有 ID 的消息批量更新落库 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L283` |
| 11 | 仅在 L282 else !(messages.get(0).getId() != null) 成立时触发 | 先 messages.forEach 用 SequenceUtils.getLongSequence 生成 id，再 userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages) 批量插入 xhy_user_message | xhy_user_message, userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys | 新消息批量插入落库 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L286` |

### 5.2 副作用汇总

- **db_write** `xhy_user_message`：messages 非空时按首条消息 ID 分支：L282 if (messages.get(0).getId() != null) 走 userMessageMapper.batchUpdateSelective(messages)；L282 else !(messages.get(0).getId() != null) 先生成雪花 ID 再 userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages)（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L283`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L286`）
- **other** `subscribeTemplateService.batchPush`：@Async(noticeTaskExecutor) 异步批量推送站内信/短信/微信通知，单条失败置失败状态不中断整批；不在请求线程事务内（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L185`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L198-L199`）

### 5.3 边界条件与异常分支

- notifyIds 为空列表 → 返回 HTTP 200、业务码 445（ResponseUtil.badArgumentValue）（`xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L701-L703`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 缺少必填请求参数 notifyIds → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- notifyIds 元素类型转换失败或参数绑定异常 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 无法注入 shId（登录上下文缺失） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 任一 notifyId 无对应支付单或不属于当前租户 → 返回 HTTP 200、业务码 456（BizException：未找到支付订单！），后续通知不执行（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504`）
- 异步批量通知中单条发送抛出异常 → 该条 subStatus 置失败值（-1 同义），其余消息继续处理，整批记录仍会落库（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L271-L277`）
- 异步通知中邮件发送失败 → 抛出 ValidateException 并以业务码 447 处理（邮件发送失败!）（`xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`）
- SequenceUtils 生成消息 ID 时检测到时钟回拨（nowTime 小于 lastStamp） → 抛出 RuntimeException（Clock moved backwards. Refusing to generate id），消息落库中断（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）

### 5.4 静态不可判定 / 待核实项

- batchPush 为 @Async，实际通知结果与落库结果对 HTTP 响应不可见，失败重试策略未见
- Constants.NOTICE_BATCH_SIZE 的具体取值未在切片中给出，单批消息规模不确定
- CompositeNoticeHandler 的渠道顺序与降级细节由协会 noticeOrder 配置动态决定，未静态展开
- 资源变量/会员变量替换读库（L128/L131/L142/L145/L55 分支）是否执行取决于被截断的 needResourceVarReplace/needMemberVarReplace 判定，本调用 path 下 receiptMessage 为 null
- 订阅模板 scenarioId=3 的模板配置为动态数据，消息标题与链接最终文本未展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByPrimaryKeyWithTenant(notifyId,shId)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L498` |
| `read` (SELECT) | `zp_pay_notify` | 无条件 | `payNotifyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56` |
| `write` (DML) | `xhy_user_message` | L282 if (messages.get(0).getId() != null) | `userMessageMapper.batchUpdateSelective(messages)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L283` |
| `write` (DML) | `xhy_user_message` | L282 else !(messages.get(0).getId() != null) | `userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L286` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | 无条件 | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_login` | L217 if (CommonUtil.isNotBlank(mpAppId)) | `zpWxOpenFansMapper.getMpOpenIdByUserIds(shId,userIds,appId)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L72` / XML `xhy-biz/xhy-biz-thirdparty/src/main/resources/com/shy/db/dao/ZpWxOpenFansMapper.xml#L63-70` |
| `read` (SELECT) | `zp_wx_open_fans` | L217 if (CommonUtil.isNotBlank(mpAppId)) | `zpWxOpenFansMapper.getMpOpenIdByUserIds(shId,userIds,appId)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L72` / XML `xhy-biz/xhy-biz-thirdparty/src/main/resources/com/shy/db/dao/ZpWxOpenFansMapper.xml#L63-70` |
| `read` (SELECT) | `zp_subscribe_template` | 无条件 | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L58` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |
| `read` (SELECT) | `zp_activity_resource` | L128 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | `zpActivityResourceMapper.selectByPrimaryKey(resourceId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L82` |
| `read` (SELECT) | `xhy_activity` | L131 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | `xhyActivityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L94` |
| `read` (SELECT) | `zp_activity_resource` | L142 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | `zpActivityResourceUserMapper.getMsgVarInfo(shId,resourceId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L44` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L151-170` |
| `read` (SELECT) | `xhy_meeting_seat` | L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | `xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221` |
| `read` (SELECT) | `xhy_sign_up_user` | L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | `xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_meeting_seat_layout` | L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | `xhyMeetingSeatLayoutMapper.selectByActivity(shId,activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L74` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatLayoutMapper.xml#L20-28` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L503 if (getByIdAndShId(notifyId,shId) == null) | `new BizException(456,"未找到支付订单！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L185`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L198`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/62 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminPayNotifyController#noPayOrderInform(java.lang.Integer,java.util.List)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L698-L709`
- `[L1 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#validatePayNotify(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L501-L506`
- `[L1 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#noPayOrderInform(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1436-L1460`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getByIdAndShId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L493-L499`
- `[L2 service]` `com.shy.db.service.impl.PayNotifyServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L744-L748`
- `[L2 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L184-L188`
- `[L3 service]` `com.shy.db.service.impl.PayNotifyQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L49-L57`
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map,com.shy.db.entity.ZpReceiptMessage,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L197-L289`
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176`
- `[L4 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126`（条件：`L209 if (userMap == null)`）
- `[L4 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpAppIdByShId(java.lang.Integer,int)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52`
- `[L4 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpOpenIdByUserIds(java.lang.Integer,java.util.List,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L67-L80`（条件：`L217 if (CommonUtil.isNotBlank(mpAppId))`）
- `[L4 service]` `com.shy.db.thirdparty.spi.WxOpenReadSpiImpl#getMpTemplateId(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101`（条件：`L217 if (CommonUtil.isNotBlank(mpAppId))`）
- `[L4 service]` `com.shy.db.member.spi.LoginReadSpiImpl#getByUserIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L37-L45`
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#resolveNoticeLink(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298`
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#resolveActivityName(java.lang.Integer,com.shy.db.entity.ZpReceiptMessage)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L300-L308`
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#needResourceVarReplace(com.shy.db.entity.ZpReceiptMessage,java.util.List)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L310-L316`
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#needMemberVarReplace(java.util.List)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L318-L322`
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#resolveResourceVarMap(java.lang.Integer,com.shy.db.entity.ZpReceiptMessage)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L339-L352`
- `[L4 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64`
- `[L4 other]` `com.shy.common.util.MsgVarFormatUtil#firstJobName(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/MsgVarFormatUtil.java#L11-L19`
- `[L4 component]` `com.shy.db.notice.handler.CompositeNoticeHandler#notice(com.shy.db.notice.NoticeParam)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L282 else !(messages.get(0).getId() != null)`）
