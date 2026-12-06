# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::005d2acc12a1fcdf`
- routeId: `005d2acc12a1fcdf`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/receiptMessage/send`
- resolvedPath: `/admin/receiptMessage/send`
- controller: `AdminReceiptMessageController`
- handlerSignature: `com.shy.admin.controller.AdminReceiptMessageController#send(com.shy.db.bo.ReceiptSendDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java`
- handlerSummary: 发送消息
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| receiptDto | body | com.shy.db.bo.ReceiptSendDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L318`、`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L362`、`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L170`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_meeting_seat, xhy_meeting_seat_layout, xhy_member, xhy_member_offer, xhy_member_user, xhy_sign_up_user, zp_activity_resource, zp_chamber, zp_chamber_branch, zp_job, zp_login, zp_receipt_message, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_user_message, zp_receipt_message

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_receipt_message | operation=receiptMessageMapper.selectByPrimaryKeyWithTenant(dto.getId(),dto.getShId()) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L316 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=zp_receipt_message | operation=receiptMessageMapper.updateByPrimaryKeySelective(message) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L335 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L293 | via=dao-method-heuristic
- #5 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchUpdateSelective(messages) | branch=L282 if (messages.get(0).getId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L283 | via=dao-method-heuristic
- #6 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages) | branch=L282 else !(messages.get(0).getId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L286 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_login | operation=zpWxOpenFansMapper.getMpOpenIdByUserIds(shId,userIds,appId) | branch=L217 if (CommonUtil.isNotBlank(mpAppId)) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L72 | xmlEvidence=xhy-biz/xhy-biz-thirdparty/src/main/resources/com/shy/db/dao/ZpWxOpenFansMapper.xml#L63-70 | dynamicTags=foreach
- #10 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.getMpOpenIdByUserIds(shId,userIds,appId) | branch=L217 if (CommonUtil.isNotBlank(mpAppId)) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L72 | xmlEvidence=xhy-biz/xhy-biz-thirdparty/src/main/resources/com/shy/db/dao/ZpWxOpenFansMapper.xml#L63-70 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #12 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L58 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=zpActivityResourceMapper.selectByPrimaryKey(resourceId) | branch=L128 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L82 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=xhyActivityMapper.selectByPrimaryKey(activityId) | branch=L131 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L94 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=zpActivityResourceUserMapper.getMsgVarInfo(shId,resourceId) | branch=L142 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L44 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L151-170
- #17 | kind=read | sqlOp=SELECT | table=xhy_meeting_seat | operation=xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221
- #18 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221
- #19 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #20 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #21 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=xhy_meeting_seat_layout | operation=xhyMeetingSeatLayoutMapper.selectByActivity(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L74 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatLayoutMapper.xml#L20-28
- #23 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L317 if (message == null || Boolean.TRUE.equals(message.getDeleted())) | snippet=new ValidateException("消息不存在！") | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L318
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L361 if (chamber != null && recipientCount > chamber.getSmsNumber()) | snippet=new BizException(456,"短信余额不足，无法发送！请先前往充值或使用纯微信方式发送") | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L362
- #3 | type=java.lang.RuntimeException | via=throw | status=200 | snippet=e | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L170
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L381 if (CollUtil.isEmpty(rows)) | snippet=new ValidateException(SmsImportBatchStore.MISSING_HINT) | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L382
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (StringUtils.isBlank(contentUrl)) | snippet=new BizException("消息正文上传失败，请稍后重试！") | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L181
- #6 | type=java.lang.RuntimeException | via=throw | status=200 | snippet=cause instanceof RuntimeException ? (RuntimeException)cause : new BizException("消息正文上传失败，请稍后重试！",cause) | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L192
- #7 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("消息正文上传被中断，请稍后重试！") | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L196
- #8 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MessageServiceImpl | method=saveReceiptMessagesToMembers(com.shy.db.entity.ZpReceiptMessage,java.util.List,java.util.Map) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L226
- tx#2 annotation=Async | src=@Async("noticeTaskExecutor") | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map,com.shy.db.entity.ZpReceiptMessage,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L198

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key(shId,batchId)) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/SmsImportBatchStore.java#L73
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#6 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#8 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#9 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#11 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#12 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#13 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=82 | reason=LLM 源码切片仅保留前 24/82 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_receipt_message ← operation=receiptMessageMapper.updateByPrimaryKeySelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L335
- 表 xhy_user_message ← operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L293
- 表 xhy_user_message ← operation=userMessageMapper.batchUpdateSelective(messages) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L283；branch=L282 if (messages.get(0).getId() != null)
- 表 xhy_user_message ← operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L286；branch=L282 else !(messages.get(0).getId() != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 16 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminReceiptMessageController sig=send(com.shy.db.bo.ReceiptSendDto) file=xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java#L176-L185 incomingBranch=None
```java
 176:     @Operation(summary="发送消息")
 177:     @PostMapping("send")
 178:     // 会真发短信（花钱）：同一管理员并发重复提交（双击/弱网重试）只放行一次；
 179:     // 发送链路含 COS 上传，耗时可能超过默认 30 秒，故显式声明 10 分钟 TTL
 180:     @Idempotent(ttlSeconds = 600)
 181:     public Object send(@RequestBody @Validated ReceiptSendDto receiptDto) {
 182:         // 收件人去重计数、短信余额校验、Excel 模板消息的每人正文渲染都在服务层（Controller 只做转发与响应包装）
 183:         receiptMessageService.sendToMembers(receiptDto);
 184:         return ResponseUtil.ok();
 185:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ReceiptMessageServiceImpl sig=sendToMembers(com.shy.db.bo.ReceiptSendDto) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L313-L341 incomingBranch=None
```java
 313:     @Override
 314:     public void sendToMembers(ReceiptSendDto dto) {
 315:         // dto.shId 已由 TenantBodyShIdAdvice 从登录令牌覆盖；按 id + sh_id 取消息，堵住跨租户发送
 316:         ZpReceiptMessage message = receiptMessageMapper.selectByPrimaryKeyWithTenant(dto.getId(), dto.getShId());
 317:         if (message == null || Boolean.TRUE.equals(message.getDeleted())) {
 318:             throw new ValidateException("消息不存在！");
 319:         }
 320:         // 同一会籍兼任多个角色只发一次，不合并不同会籍的通知
 321:         long recipientCount = countDistinctRecipients(dto.getReceiptUsers());
 322:         if (recipientCount == 0) {
 323:             // 没有收件人：保持原语义——直接返回，不报错、不落任何行
 324:             return;
 325:         }
 326:         assertSmsNumberEnough(message.getShId(), dto.getSendType(), recipientCount);
 327: 
 328:         // 事务外：Excel 模板消息的每人正文先渲染再上传 COS——外部调用绝不进事务，否则 COS 一慢事务就跟着挂住
 329:         Map<Long, String> contentUrlMap = messageService.uploadExcelContents(message.getShId(),
 330:                 buildExcelContents(message, dto));
 331: 
 332:         // 短事务：只做本地写（标记已发送 + 落收件人行，两件事必须同一事务）；返回落库行供提交后推送复用
 333:         List<XhyUserMessage> savedMessages = transactionTemplate.execute(status -> {
 334:             message.setSendTime(new Date());
 335:             receiptMessageMapper.updateByPrimaryKeySelective(message);
 336:             return messageService.saveReceiptMessagesToMembers(message, dto.getReceiptUsers(), contentUrlMap);
 337:         });
 338: 
 339:         // 提交之后再投递通知（事务回滚则不发，避免"通知已发、数据回滚"的幽灵通知）
 340:         messageService.pushReceiptMessages(message, dto.getSendType(), savedMessages);
 341:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ReceiptMessageServiceImpl sig=countDistinctRecipients(java.util.List) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L343-L350 incomingBranch=None
```java
 343:     /** 收件人去重计数：同一会籍（memberId）下同一用户只算一人，不同会籍分别计 */
 344:     private long countDistinctRecipients(List<ReceiptUserDto> receiptUsers) {
 345:         return receiptUsers.stream()
 346:                 .flatMap(e -> e.getUserIds().stream().map(userId -> Arrays.asList(
 347:                         e.getMemberId() == null ? 0L : e.getMemberId(), userId)))
 348:                 .distinct()
 349:                 .count();
 350:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ReceiptMessageServiceImpl sig=assertSmsNumberEnough(java.lang.Integer,java.lang.Integer,long) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L352-L364 incomingBranch=None
```java
 352:     /**
 353:      * 短信余额校验（纯微信发送不校验）。
 354:      * <p>租户取自消息里持久化的 shId，不用请求传入的 shId（多租户红线：不信任客户端）。
 355:      */
 356:     private void assertSmsNumberEnough(Integer shId, Integer sendType, long recipientCount) {
 357:         if (Objects.equals(sendType, ReceiptSendTypeEnum.WX.getId())) {
 358:             return;
 359:         }
 360:         TkChamber chamber = chamberService.findById(shId);
 361:         if (chamber != null && recipientCount > chamber.getSmsNumber()) {
 362:             throw new BizException(456, "短信余额不足，无法发送！请先前往充值或使用纯微信方式发送");
 363:         }
 364:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.MessageServiceImpl sig=uploadExcelContents(java.lang.Integer,java.util.Map) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L137-L173 incomingBranch=None
```java
 137:     /**
 138:      * 事务外：Excel 模板消息的每人内容上传 COS，返回 userId → content_url。
 139:      *
 140:      * <p>刻意留在事务外：COS 是外部依赖，上传慢/超时都不该占着数据库事务（2026-09-18 线上
 141:      * 「事务未提交」告警就是这一步在事务里静默了 38 秒以上）。</p>
 142:      *
 143:      * <p>每人一篇正文 = 每人一次 PUT，所以这里**并发**上传（2026-10-09）：串行时 1000 人的名单要 1 分钟以上，
 144:      * 前端 axios 默认 60 秒就断开连接，用户看到「失败」而服务端还在跑。并发数见
 145:      * {@link com.shy.db.config.MessageContentUploadConfig}。</p>
 146:      *
 147:      * @param userIdMapContent userId → 内容（Excel 模板里每人不同的正文，如优惠码）；为空表示非 Excel 模板消息
 148:      */
 149:     @Override
 150:     public Map<Long, String> uploadExcelContents(Integer shId, Map<Long, String> userIdMapContent) {
 151:         if (CollUtil.isEmpty(userIdMapContent)) {
 152:             return null;
 153:         }
 154:         // 结果用并发容器：上传在各自线程里写，主线程只负责等与汇总
 155:         Map<Long, String> contentUrlMap = new ConcurrentHashMap<>(userIdMapContent.size());
 156:         List<Future<?>> uploadTasks = new ArrayList<>(userIdMapContent.size());
 157:         for (Map.Entry<Long, String> entry : userIdMapContent.entrySet()) {
 158:             uploadTasks.add(contentUploadExecutor.submit(() -> uploadOneContent(shId, entry, contentUrlMap)));
 159:         }
 160:         // 逐个等结果：任一失败就整体抛出（不做部分成功，避免一部分人收到没有正文的消息）。
 161:         // 此时尚未进事务、未落任何库，用户重试即可。
 162:         try {
 163:             for (Future<?> uploadTask : uploadTasks) {
 164:                 awaitUpload(uploadTask);
 165:             }
 166:         } catch (RuntimeException e) {
 167:             // 已经失败了就别再往下传：COS 一旦出问题（限流/网络），继续把上千个上传打过去只会更糟。
 168:             // cancel(false) 只拦还没开跑的任务，在途的上传照常跑完（不中断，避免留下半截请求）
 169:             uploadTasks.forEach(uploadTask -> uploadTask.cancel(false));
 170:             throw e;
 171:         }
 172:         return contentUrlMap;
 173:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ReceiptMessageServiceImpl sig=buildExcelContents(com.shy.db.entity.ZpReceiptMessage,com.shy.db.bo.ReceiptSendDto) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L366-L403 incomingBranch=None
```java
 366:     /**
 367:      * Excel 模板消息：按导入批次号还原每个收件人的正文（userId → 渲染后的正文）。
 368:      * <p>
 369:      * 改动前这份 map 由前端整份塞进请求体（每人一篇完整正文，5000 行即 MB 级、超限被截断会报验签失败）；
 370:      * 现在前端只回传批次号：模板取消息已持久化的正文（含 `#{列名}` 占位符），按名单行逐人替换。
 371:      * <p>
 372:      * <b>必须在事务外调用</b>：读正文要访问 COS（HTTP），渲染后的正文还要逐个上传 COS。
 373:      *
 374:      * @return userId → 该用户的正文；非导入路径（无批次号）返回 null，表示没有每人不同的正文
 375:      */
 376:     private Map<Long, String> buildExcelContents(ZpReceiptMessage message, ReceiptSendDto dto) {
 377:         if (StrUtil.isBlank(dto.getBatchId())) {
 378:             return null;
 379:         }
 380:         List<Map<String, Object>> rows = smsImportBatchStore.getUserList(message.getShId(), dto.getBatchId());
 381:         if (CollUtil.isEmpty(rows)) {
 382:             throw new ValidateException(SmsImportBatchStore.MISSING_HINT);
 383:         }
 384:         String template = message.articleContent();
 385:         if (StrUtil.isBlank(template)) {
 386:             return null;
 387:         }
 388:         // 只给"本次确实要发"的人渲染：收件人已由前端按同一口径筛过（表格里没匹配到用户的、访客都不在其中）
 389:         Set<Long> recipientIds = dto.getReceiptUsers().stream()
 390:                 .flatMap(e -> e.getUserIds().stream())
 391:                 .filter(Objects::nonNull)
 392:                 .collect(Collectors.toSet());
 393:         Map<Long, String> contents = new HashMap<>();
 394:         for (Map<String, Object> row : rows) {
 395:             Long userId = ImportBatchRowSupport.userId(row);
 396:             if (userId == null || !recipientIds.contains(userId)) {
 397:                 continue;
 398:             }
 399:             // 同一 userId 命中多行时后写覆盖（与改动前前端 result[userId] = … 的语义一致）
 400:             contents.put(userId, ImportBatchRowSupport.renderPlaceholders(template, ImportBatchRowSupport.excelRow(row)));
 401:         }
 402:         return contents;
 403:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.MessageServiceImpl sig=saveReceiptMessagesToMembers(com.shy.db.entity.ZpReceiptMessage,java.util.List,java.util.Map) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L219-L245 incomingBranch=None
```java
 219:     /**
 220:      * 事务内：同一会籍内按用户去重，不同会籍分别生成消息行；不投递通知。
 221:      *
 222:      * <p>与 {@link #saveReceiptMessages} 同理：{@code @Transactional} 只作兜底，正常由调用方的
 223:      * {@code TransactionTemplate} 决定事务边界。</p>
 224:      */
 225:     @Override
 226:     @Transactional(rollbackFor = Exception.class)
 227:     public List<XhyUserMessage> saveReceiptMessagesToMembers(ZpReceiptMessage message, List<ReceiptUserDto> receiptUsers,
 228:                                                              Map<Long, String> contentUrlMap) {
 229:         Map<List<Long>, XhyUserMessage> recipients = new LinkedHashMap<>();
 230:         for (ReceiptUserDto receiptUser : receiptUsers) {
 231:             Long memberId = receiptUser.getMemberId() == null ? 0L : receiptUser.getMemberId();
 232:             for (Long userId : receiptUser.getUserIds()) {
 233:                 List<Long> key = Arrays.asList(memberId, userId);
 234:                 if (recipients.containsKey(key)) {
 235:                     continue;
 236:                 }
 237:                 XhyUserMessage userMessage = new XhyUserMessage();
 238:                 userMessage.setUserId(userId);
 239:                 // 持久化会籍标识，重发时才能区分不同会籍和未带标识的历史消息。
 240:                 userMessage.setParams(Collections.singletonMap(RECEIPT_MEMBER_ID_PARAM, memberId.toString()));
 241:                 recipients.put(key, userMessage);
 242:             }
 243:         }
 244:         return buildAndSaveReceiptMessages(message, new ArrayList<>(recipients.values()), contentUrlMap);
 245:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.MessageServiceImpl sig=pushReceiptMessages(com.shy.db.entity.ZpReceiptMessage,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L247-L262 incomingBranch=None
```java
 247:     @Override
 248:     public void pushReceiptMessages(ZpReceiptMessage message, Integer sendType, List<XhyUserMessage> messages) {
 249:         if (CollUtil.isEmpty(messages)) {
 250:             return;
 251:         }
 252:         try {
 253:             // 调用时事务已提交：@Async 只换执行线程，消息中心的数据此时已可见
 254:             subscribeTemplateService.batchPush(message.getShId(), message.getType(), messages, sendType, null, message,
 255:                     SmsSendSourceEnum.MANUAL);
 256:         } catch (Exception e) {
 257:             // 数据已落库，投递失败不能反过来让业务报失败（否则用户重试会造成重复发送）；
 258:             // 只记日志，运营用后台「重新发送通知」补投。
 259:             log.error("回执消息通知投递失败：receiptId={}，shId={}，收件人 {} 人", message.getId(), message.getShId(),
 260:                     messages.size(), e);
 261:         }
 262:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.ChamberServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113 incomingBranch=None
```java
 110:     @Override
 111:     public TkChamber findById(Integer shId) {
 112:         return chamberMapper.selectByPrimaryKey(shId);
 113:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.MessageServiceImpl sig=uploadOneContent(java.lang.Integer,java.util.Map.Entry,java.util.Map) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L175-L184 incomingBranch=None
```java
 175:     /** 上传一篇正文并写入结果映射（结果映射是并发容器，多个上传线程同时写） */
 176:     private void uploadOneContent(Integer shId, Map.Entry<Long, String> entry, Map<Long, String> contentUrlMap) {
 177:         String contentUrl = cosClientUtils.uploadContent(entry.getValue(), shId);
 178:         if (StringUtils.isBlank(contentUrl)) {
 179:             // uploadContent 内部吞掉 CosClientException 后返回空串：这里显式失败，避免"上传失败但消息照样发出去、
 180:             // 收件人看到空正文"（并发上传后这种静默失败更难发现）
 181:             throw new BizException("消息正文上传失败，请稍后重试！");
 182:         }
 183:         contentUrlMap.put(entry.getKey(), contentUrl);
 184:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.MessageServiceImpl sig=awaitUpload(java.util.concurrent.Future) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L186-L198 incomingBranch=None
```java
 186:     /** 等一个上传任务结束：失败按原始异常抛出（保住外层按异常类型分流的处理），中断恢复标记后再报错 */
 187:     private void awaitUpload(Future<?> uploadTask) {
 188:         try {
 189:             uploadTask.get();
 190:         } catch (ExecutionException e) {
 191:             Throwable cause = e.getCause();
 192:             throw cause instanceof RuntimeException ? (RuntimeException) cause
 193:                     : new BizException("消息正文上传失败，请稍后重试！", cause);
 194:         } catch (InterruptedException e) {
 195:             Thread.currentThread().interrupt();
 196:             throw new BizException("消息正文上传被中断，请稍后重试！");
 197:         }
 198:     }
```

### [12] role=component depth=3 class=com.shy.db.service.support.SmsImportBatchStore sig=getUserList(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/SmsImportBatchStore.java#L63-L96 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=other depth=3 class=com.shy.db.service.support.ImportBatchRowSupport sig=userId(java.util.Map) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L45-L49 incomingBranch=None
```java
  45:     /** 取该行匹配到的用户 id；未匹配到用户时为 null */
  46:     public static Long userId(Map<String, Object> row) {
  47:         Map<String, Object> userInfo = userInfo(row);
  48:         return userInfo == null ? null : asLong(userInfo.get("id"));
  49:     }
```

### [14] role=other depth=3 class=com.shy.db.service.support.ImportBatchRowSupport sig=renderPlaceholders(java.lang.String,java.util.Map) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L51-L68 incomingBranch=None
```java
  51:     /**
  52:      * 按 `#{列名}` 替换成该行的单元格文本（缺失的列替换为空串）。
  53:      * <p>对应前端 `row[key] || ''` 的口径，用于 Excel 模板消息"每人一份正文"在服务端渲染。
  54:      */
  55:     public static String renderPlaceholders(String template, Map<String, Object> excelRow) {
  56:         if (StrUtil.isBlank(template) || excelRow == null || excelRow.isEmpty()) {
  57:             return template;
  58:         }
  59:         Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
  60:         // quoteReplacement：单元格文本里的 $ 与 \ 按字面量写入（JS 用函数替换时同样不解释 $）
  61:         StringBuffer rendered = new StringBuffer(template.length());
  62:         while (matcher.find()) {
  63:             Object value = excelRow.get(matcher.group(1));
  64:             matcher.appendReplacement(rendered, Matcher.quoteReplacement(value == null ? "" : value.toString()));
  65:         }
  66:         matcher.appendTail(rendered);
  67:         return rendered.toString();
  68:     }
```

### [15] role=other depth=3 class=com.shy.db.service.support.ImportBatchRowSupport sig=excelRow(java.util.Map) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L34-L38 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.service.impl.MessageServiceImpl sig=buildAndSaveReceiptMessages(com.shy.db.entity.ZpReceiptMessage,java.util.List,java.util.Map) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L264-L295 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map,com.shy.db.entity.ZpReceiptMessage,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L197-L289 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=component depth=4 class=com.shy.common.util.COSClientUtils sig=uploadContent(java.lang.String,java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1171-L1181 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=4 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=4 class=com.shy.db.service.support.SmsImportBatchStore sig=key(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/SmsImportBatchStore.java#L98-L100 incomingBranch=None
```java
  98:     private String key(Integer shId, String batchId) {
  99:         return KEY_PREFIX + shId + ":" + batchId;
 100:     }
```

### [21] role=other depth=4 class=com.shy.db.service.support.ImportBatchRowSupport sig=userInfo(java.util.Map) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L40-L43 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=4 class=com.shy.db.service.support.ImportBatchRowSupport sig=asLong(java.lang.Object) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L97-L103 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=4 class=com.shy.db.service.support.ImportBatchRowSupport sig=asMap(java.lang.Object) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/support/ImportBatchRowSupport.java#L91-L95 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=4 class=com.shy.common.util.HtmlUtils sig=html2Text(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/HtmlUtils.java#L79-L100 incomingBranch=L275 if (StringUtils.isBlank(smsContent) && Objects.equals(message.getType(),SystemMessageTypeEnum.ACTIVITY_R...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
