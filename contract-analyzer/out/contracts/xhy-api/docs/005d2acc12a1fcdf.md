# `POST /admin/receiptMessage/send` — 发送消息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `005d2acc12a1fcdf` |
| 声明路径模板 | `/admin/receiptMessage/send` |
| 解析后路径 | `/admin/receiptMessage/send` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminReceiptMessageController#send(com.shy.db.bo.ReceiptSendDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java#L176-L185` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：82） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `receiptDto` | `com.shy.db.bo.ReceiptSendDto` | 是 | - |  |

#### 请求对象展开：`receiptDto` (`com.shy.db.bo.ReceiptSendDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |
| `type` | `java.lang.Integer` | 是 | NotNull |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `receiptUsers` | `java.util.List<com.shy.db.dto.ReceiptUserDto>` | 是 | NotNull |  |
| `receiptUsers[].memberId` | `java.lang.Long` | 否 | - |  |
| `receiptUsers[].userIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `sendType` | `java.lang.Integer` | 否 | - | 发送方式 1消息通知 2纯短信通知 3 纯微信通知 |
| `smsContent` | `java.lang.String` | 否 | - |  |
| `batchId` | `java.lang.String` | 否 | - | 导入批次号（Excel 模板消息专用，`uploadMessageTemplate` 出参返回）。<p>改动前这里是 `userIdMapContent`（{@code userId → 该用户的完整正文}）—— 每人一篇正文直接进请求体，5000 行即 MB 级，超过 body 限制被截断后服务端算出的 sign 与前端不一致 → 报「验签失败」。现改为只回传批次号：正文模板取消息已持久化的内容（带 #{列名} 占位符），服务端按名单行逐人渲染（见 `ReceiptMessageServiceImpl#sendToMembers`）。**不保留旧字段的兼容分支**（需求方口径）。 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_receipt_message` | 无条件 | `receiptMessageMapper.selectByPrimaryKeyWithTenant(dto.getId(),dto.getShId())` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L316` |
| `write` (DML) | `zp_receipt_message` | 无条件 | `receiptMessageMapper.updateByPrimaryKeySelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L335` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112` |
| `write` (DML) | `xhy_user_message` | 无条件 | `userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L293` |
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
| `cn.hutool.core.exceptions.ValidateException` | `447` | L317 if (message == null \|\| Boolean.TRUE.equals(message.getDeleted())) | `new ValidateException("消息不存在！")` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L318` |
| `com.shy.common.exception.BizException` | `-` | L361 if (chamber != null && recipientCount > chamber.getSmsNumber()) | `new BizException(456,"短信余额不足，无法发送！请先前往充值或使用纯微信方式发送")` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L362` |
| `java.lang.RuntimeException` | `-` | - | `e` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L170` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L381 if (CollUtil.isEmpty(rows)) | `new ValidateException(SmsImportBatchStore.MISSING_HINT)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L382` |
| `com.shy.common.exception.BizException` | `-` | L178 if (StringUtils.isBlank(contentUrl)) | `new BizException("消息正文上传失败，请稍后重试！")` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L181` |
| `java.lang.RuntimeException` | `-` | - | `cause instanceof RuntimeException ? (RuntimeException)cause : new BizException("消息正文上传失败，请稍后重试！",cause)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L192` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException("消息正文上传被中断，请稍后重试！")` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L196` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L226`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L198`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/SmsImportBatchStore.java#L73`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/82 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminReceiptMessageController#send(com.shy.db.bo.ReceiptSendDto)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java#L176-L185`
- `[L1 service]` `com.shy.db.service.impl.ReceiptMessageServiceImpl#sendToMembers(com.shy.db.bo.ReceiptSendDto)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L313-L341`
- `[L2 service]` `com.shy.db.service.impl.ReceiptMessageServiceImpl#countDistinctRecipients(java.util.List)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L343-L350`
- `[L2 service]` `com.shy.db.service.impl.ReceiptMessageServiceImpl#assertSmsNumberEnough(java.lang.Integer,java.lang.Integer,long)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L352-L364`
- `[L2 service]` `com.shy.db.service.impl.MessageServiceImpl#uploadExcelContents(java.lang.Integer,java.util.Map)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L137-L173`
- `[L2 service]` `com.shy.db.service.impl.ReceiptMessageServiceImpl#buildExcelContents(com.shy.db.entity.ZpReceiptMessage,com.shy.db.bo.ReceiptSendDto)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L366-L403`
- `[L2 service]` `com.shy.db.service.impl.MessageServiceImpl#saveReceiptMessagesToMembers(com.shy.db.entity.ZpReceiptMessage,java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L219-L245`
- `[L2 service]` `com.shy.db.service.impl.MessageServiceImpl#pushReceiptMessages(com.shy.db.entity.ZpReceiptMessage,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L247-L262`
- `[L3 service]` `com.shy.db.service.impl.ChamberServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113`
- `[L3 service]` `com.shy.db.service.impl.MessageServiceImpl#uploadOneContent(java.lang.Integer,java.util.Map.Entry,java.util.Map)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L175-L184`
- `[L3 service]` `com.shy.db.service.impl.MessageServiceImpl#awaitUpload(java.util.concurrent.Future)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L186-L198`
- `[L3 component]` `com.shy.db.service.support.SmsImportBatchStore#getUserList(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/SmsImportBatchStore.java#L63-L96`
- `[L3 other]` `com.shy.db.service.support.ImportBatchRowSupport#userId(java.util.Map)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L45-L49`
- `[L3 other]` `com.shy.db.service.support.ImportBatchRowSupport#renderPlaceholders(java.lang.String,java.util.Map)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L51-L68`
- `[L3 other]` `com.shy.db.service.support.ImportBatchRowSupport#excelRow(java.util.Map)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L34-L38`
- `[L3 service]` `com.shy.db.service.impl.MessageServiceImpl#buildAndSaveReceiptMessages(com.shy.db.entity.ZpReceiptMessage,java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L264-L295`
- `[L3 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map,com.shy.db.entity.ZpReceiptMessage,com.shy.common.enums.SmsSendSourceEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L197-L289`
- `[L4 component]` `com.shy.common.util.COSClientUtils#uploadContent(java.lang.String,java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1171-L1181`
- `[L4 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L4 component]` `com.shy.db.service.support.SmsImportBatchStore#key(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/SmsImportBatchStore.java#L98-L100`
- `[L4 other]` `com.shy.db.service.support.ImportBatchRowSupport#userInfo(java.util.Map)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L40-L43`
- `[L4 other]` `com.shy.db.service.support.ImportBatchRowSupport#asLong(java.lang.Object)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L97-L103`
- `[L4 other]` `com.shy.db.service.support.ImportBatchRowSupport#asMap(java.lang.Object)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L91-L95`
- `[L4 other]` `com.shy.common.util.HtmlUtils#html2Text(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/HtmlUtils.java#L79-L100`（条件：`L275 if (StringUtils.isBlank(smsContent) && Objects.equals(message.getType(),SystemMessageTypeEnum.ACTIVITY_R...)`）
