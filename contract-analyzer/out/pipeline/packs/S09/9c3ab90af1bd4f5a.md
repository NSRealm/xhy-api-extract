# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9c3ab90af1bd4f5a`
- routeId: `9c3ab90af1bd4f5a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/pay_notify/noPayOrderInform`
- resolvedPath: `/admin/pay_notify/noPayOrderInform`
- controller: `AdminPayNotifyController`
- handlerSignature: `com.shy.admin.controller.AdminPayNotifyController#noPayOrderInform(java.lang.Integer,java.util.List)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java`
- handlerSummary: 无支付凭证通知
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| notifyIds | queryOrForm | java.util.List<java.lang.Integer> | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 445 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 6 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`
  - responses[6].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_meeting_seat, xhy_meeting_seat_layout, xhy_member, xhy_member_offer, xhy_member_user, xhy_sign_up_user, zp_activity_resource, zp_chamber, zp_chamber_branch, zp_job, zp_login, zp_pay_notify, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_user_message

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByPrimaryKeyWithTenant(notifyId,shId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L498 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56 | via=SelectByExampleMapper.selectByExample
- #3 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchUpdateSelective(messages) | branch=L282 if (messages.get(0).getId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L283 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages) | branch=L282 else !(messages.get(0).getId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L286 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_login | operation=zpWxOpenFansMapper.getMpOpenIdByUserIds(shId,userIds,appId) | branch=L217 if (CommonUtil.isNotBlank(mpAppId)) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L72 | xmlEvidence=xhy-biz/xhy-biz-thirdparty/src/main/resources/com/shy/db/dao/ZpWxOpenFansMapper.xml#L63-70 | dynamicTags=foreach
- #8 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.getMpOpenIdByUserIds(shId,userIds,appId) | branch=L217 if (CommonUtil.isNotBlank(mpAppId)) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L72 | xmlEvidence=xhy-biz/xhy-biz-thirdparty/src/main/resources/com/shy/db/dao/ZpWxOpenFansMapper.xml#L63-70 | dynamicTags=foreach
- #9 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #10 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L58 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #12 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=zpActivityResourceMapper.selectByPrimaryKey(resourceId) | branch=L128 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L82 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=xhyActivityMapper.selectByPrimaryKey(activityId) | branch=L131 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L94 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=zpActivityResourceUserMapper.getMsgVarInfo(shId,resourceId) | branch=L142 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L44 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L151-170
- #15 | kind=read | sqlOp=SELECT | table=xhy_meeting_seat | operation=xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221
- #16 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221
- #17 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #18 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #19 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=xhy_meeting_seat_layout | operation=xhyMeetingSeatLayoutMapper.selectByActivity(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L74 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatLayoutMapper.xml#L20-28
- #21 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L503 if (getByIdAndShId(notifyId,shId) == null) | snippet=new BizException(456,"未找到支付订单！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504
- #2 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Async | src=@Async("noticeTaskExecutor") | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L185
- tx#2 annotation=Async | src=@Async("noticeTaskExecutor") | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map,com.shy.db.entity.ZpReceiptMessage,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L198

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=62 | reason=LLM 源码切片仅保留前 24/62 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_user_message ← operation=userMessageMapper.batchUpdateSelective(messages) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L283；branch=L282 if (messages.get(0).getId() != null)
- 表 xhy_user_message ← operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L286；branch=L282 else !(messages.get(0).getId() != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 16 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminPayNotifyController sig=noPayOrderInform(java.lang.Integer,java.util.List) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L698-L709 incomingBranch=None
```java
 698:     @PostMapping("noPayOrderInform")
 699:     @Operation(summary = "无支付凭证通知")
 700:     public Object noPayOrderInform(@RequestShId Integer shId, @RequestParam List<Integer> notifyIds){
 701:         if (CollUtil.isEmpty(notifyIds)) {
 702:             return ResponseUtil.badArgumentValue();
 703:         }
 704:         for (Integer notifyId : notifyIds) {
 705:             payNotifyService.validatePayNotify(notifyId, shId);
 706:         }
 707:         payNotifyService.noPayOrderInform(notifyIds);
 708:         return ResponseUtil.ok();
 709:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=validatePayNotify(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L501-L506 incomingBranch=None
```java
 501:     @Override
 502:     public void validatePayNotify(Integer notifyId, Integer shId) {
 503:         if (getByIdAndShId(notifyId, shId) == null) {
 504:             throw new BizException(456, "未找到支付订单！");
 505:         }
 506:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=noPayOrderInform(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1436-L1460 incomingBranch=None
```java
1436:     @Override
1437:     public void noPayOrderInform(List<Integer> notifyIds) {
1438:         Map<Integer, TkPayNotify> map = getByIds(notifyIds);
1439:         SystemMessageTypeEnum messageType = SystemMessageTypeEnum.NO_PAY_ORDER;
1440:         // 逐单 push 每单投一个异步任务（批量催缴可能上千单）；改为按 shId 分组后分批交给 batchPush。
1441:         // 分组是必要的：batchPush 一次只接收一个 shId，而批量催缴可能跨协会。
1442:         Map<Integer, List<TkPayNotify>> notifiesByShId = map.values().stream()
1443:                 .filter(notify -> notify.getUserId() != null)
1444:                 .collect(Collectors.groupingBy(TkPayNotify::getShId));
1445:         notifiesByShId.forEach((shId, notifies) -> {
1446:             for (List<TkPayNotify> batch : CollUtil.split(notifies, Constants.NOTICE_BATCH_SIZE)) {
1447:                 List<XhyUserMessage> messageList = batch.stream().map(notify -> {
1448:                     XhyUserMessage message = new XhyUserMessage();
1449:                     message.setShId(shId);
1450:                     message.setUserId(notify.getUserId());
1451:                     message.setType(messageType.getType());
1452:                     message.setTitle(messageType.getTitle());
1453:                     message.setLinkId(notify.getId().longValue());
1454:                     return message;
1455:                 }).collect(Collectors.toList());
1456:                 subscribeTemplateService.batchPush(shId, messageType.getType(), messageList,
1457:                         ReceiptSendTypeEnum.ALL.getId(), null);
1458:             }
1459:         });
1460:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getByIdAndShId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L493-L499 incomingBranch=None
```java
 493:     @Override
 494:     public TkPayNotify getByIdAndShId(Integer notifyId, Integer shId) {
 495:         if (notifyId == null || shId == null) {
 496:             return null;
 497:         }
 498:         return payNotifyMapper.selectByPrimaryKeyWithTenant(notifyId, shId);
 499:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L744-L748 incomingBranch=None
```java
 744:     @Override
 745:     public Map<Integer, TkPayNotify> getByIds(List<Integer> notifyIds) {
 746:         // 只读查询转发到 PayNotifyQueryService（#4049 环3）：对外签名、方法名（决定读库路由）均不变
 747:         return payNotifyQueryService.getByIds(notifyIds).stream().collect(Collectors.toMap(TkPayNotify::getId, e -> e));
 748:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L184-L188 incomingBranch=None
```java
 184:     @Override
 185:     @Async("noticeTaskExecutor")
 186:     public void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messages, Integer sendType, Map<Long, XhyUser> userMap) {
 187:         batchPush(shId, messageType, messages, sendType, userMap, null, SmsSendSourceEnum.AUTO);
 188:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.PayNotifyQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L49-L57 incomingBranch=None
```java
  49:     @Override
  50:     public List<TkPayNotify> getByIds(List<Integer> notifyIds) {
  51:         if (notifyIds.isEmpty()) {
  52:             return new ArrayList<>();
  53:         }
  54:         ZPExample example = new ZPExample(TkPayNotify.class);
  55:         example.or().andIn("id", notifyIds).andEqualTo("deleted", 0);
  56:         return payNotifyMapper.selectByExample(example);
  57:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map,com.shy.db.entity.ZpReceiptMessage,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L197-L289 incomingBranch=None
```java
 197:     @Override
 198:     @Async("noticeTaskExecutor")
 199:     public void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messages, Integer sendType,
 200:                           Map<Long, XhyUser> userMap, ZpReceiptMessage receiptMessage, SmsSendSourceEnum source) {
 201:         if (source == null) {
 202:             source = SmsSendSourceEnum.AUTO;
 203:         }
 204:         TkSubscribeTemplate template = getTemplateIdByScenarioId(shId, 3);
 205:         ChamberBo chamber = chamberReadSpi.getById(shId);
 206: 
 207:         List<Long> userIds = messages.stream().map(XhyUserMessage::getUserId).collect(Collectors.toList());
 208:         //同样由于异步事务的原因，这里查询可能查不到user数据，所以需要从调用方传入
 209:         if (userMap == null) {
 210:             userMap = userService.getByIds(userIds);
 211:         }
 212: 
 213: 
 214:         String mpAppId = wxOpenReadSpi.getMpAppIdByShId(shId, 2);
 215:         Map<Long, String> mpOpenMap = new HashMap<>(0);
 216:         String mpTemplateId = null;
 217:         if (CommonUtil.isNotBlank(mpAppId)) {
 218:             mpOpenMap = wxOpenReadSpi.getMpOpenIdByUserIds(shId, userIds, mpAppId);
 219:             mpTemplateId = wxOpenReadSpi.getMpTemplateId(mpAppId, WxMpTemplateShortIdEnum.MSG_SEND_NOTICE.getTitle());
 220:         }
 221:         Map<Long, LoginBo> loginMap = loginReadSpi.getByUserIds(shId, userIds);
 222:         if (loginMap == null) {
 223:             loginMap = new HashMap<>(0);
 224:         }
 225: 
 226:         SystemMessageTypeEnum systemMessageTypeEnum = SystemMessageTypeEnum.getByType(messageType);
 227:         String defaultLink = resolveNoticeLink(shId, sendType);
 228:         String activityName = resolveActivityName(shId, receiptMessage);
 229:         boolean needResourceVars = needResourceVarReplace(receiptMessage, messages);
 230:         boolean needMemberVars = needMemberVarReplace(messages);
 231:         Map<Long, ActivityResourceMsgBo> resourceVarMap = needResourceVars
 232:                 ? resolveResourceVarMap(shId, receiptMessage) : Collections.emptyMap();
 233:         Map<Long, UserBo> memberUserMap = needMemberVars
 234:                 ? memberUserSpi.getByIds(userIds) : Collections.emptyMap();
 235: 
 236:         for (XhyUserMessage msg : messages) {
 237:             try {
 238:                 XhyUser user = userMap.get(msg.getUserId());
 239:                 String mpOpenId = mpOpenMap.get(msg.getUserId());
 240:                 UserBo userBo = memberUserMap.getOrDefault(msg.getUserId(), new UserBo());
 241:                 ActivityResourceMsgBo resourceVar = resourceVarMap.getOrDefault(msg.getUserId(), new ActivityResourceMsgBo());
 242:                 VarReplaceBo replaceBo = VarReplaceBo.builder()
 243:                         .chamberName(chamber == null ? null : chamber.getName())
 244:                         .link(defaultLink)
 245:                         .activityName(activityName)
 246:                         .content(msg.getSmsContent())
 247:                         .username(userBo.getUsername())
 248:                         .companyName(userBo.getCompanyName())
 249:                         .jobName(MsgVarFormatUtil.firstJobName(userBo.getJobName()))
 250:                         .tableName(resourceVar.getTableName())
 251:                         .groupNo(resourceVar.getGroupNo())
 252:                         // 每条消息自己的变量（如详情页 webUrl）：push 由调用方传 varReplaceBo 带下来，批量路径只能从消息行上取
 253:                         .params(msg.getParams())
 254:                         .build();
 255:                 NoticeParam param = NoticeParam.builder()
 256:                         .openId(Optional.ofNullable(loginMap.get(msg.getUserId())).map(LoginBo::getWxOpenId).orElse(null))
 257:                         .user(user)
 258:                         .mpAppId(mpAppId)
 259:                         .mpOpenId(mpOpenId)
 260:                         .mpTemplateId(mpTemplateId)
 261:                         .subscribeTemplate(template)
 262:                         .sendType(sendType)
 263:                         .smsSendSource(source)
 264:                         .chamber(chamber)
 265:                         .varReplaceBo(replaceBo)
 266:                         .messageType(systemMessageTypeEnum)
 267:                         .id(msg.getLinkId())
 268:                         .build();
 269:                 Integer status = compositeNoticeHandler.notice(param);
 270:                 msg.setSubStatus(status);
 271:             } catch (Exception e) {
 272:                 // 单条失败不能中断整批：循环中断后本批剩余消息既发不出去、也会跳过循环后的落库，等于整批都丢了记录。
 273:                 // 这里只把该条标记为发送失败（与短信发送失败的 -1 同义），继续处理后面的消息。
 274:                 log.error("批量通知单条发送失败，shId：{}，userId：{}，messageType：{}",
 275:                         shId, msg.getUserId(), systemMessageTypeEnum, e);
 276:                 msg.setSubStatus(NOTICE_SEND_FAIL_STATUS);
 277:             }
 278:         }
 279:         //此方法异步调用，如果是在调用处批量写入message，可能执行到这里，调用处的事务还未提交，所以在这种情况下，干脆直接发送完成后写入message
 280:         //在调用处不写入id，用来判断update/insert
 281:         if (!messages.isEmpty()) {
 282:             if (messages.get(0).getId() != null) {
 283:                 userMessageMapper.batchUpdateSelective(messages);
 284:             } else {
 285:                 messages.forEach(e -> e.setId(SequenceUtils.getLongSequence()));
 286:                 userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages);
 287:             }
 288:         }
 289:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176 incomingBranch=None
```java
 173:     @Override
 174:     public TkSubscribeTemplate getTemplateIdByScenarioId(Integer shId, Integer scenarioId) {
 175:         return subscribeTemplateConfigService.getTemplateIdByScenarioId(shId, scenarioId);
 176:     }
```

### [10] role=service depth=4 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=None
```java
  23:     @Override
  24:     public ChamberBo getById(Integer shId) {
  25:         if (shId == null) {
  26:             return null;
  27:         }
  28:         TkChamber chamber = tkChamberMapper.selectByPrimaryKey(shId);
  29:         if (chamber == null) {
  30:             return null;
  31:         }
  32:         ChamberBo bo = new ChamberBo();
  33:         BeanUtils.copyProperties(chamber, bo);
  34:         return bo;
  35:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126 incomingBranch=L209 if (userMap == null)
```java
 123:     @Override
 124:     public Map<Long, XhyUser> getByIds(List<Long> userIds) {
 125:         return userQueryService.getByIds(userIds);
 126:     }
```

### [12] role=service depth=4 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpAppIdByShId(java.lang.Integer,int) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52 incomingBranch=None
```java
  39:     @Override
  40:     public String getMpAppIdByShId(Integer shId, int type) {
  41:         if (shId == null) {
  42:             return null;
  43:         }
  44:         Example example = new Example(ZpWxMpAuthorize.class);
  45:         example.createCriteria()
  46:                 .andEqualTo("shId", shId)
  47:                 .andEqualTo("type", type)
  48:                 .andEqualTo("authorized", true);
  49:         example.orderBy("updateTime").desc();
  50:         ZpWxMpAuthorize auth = zpWxMpAuthorizeMapper.selectOneByExample(example);
  51:         return auth == null ? null : auth.getAppId();
  52:     }
```

### [13] role=service depth=4 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpOpenIdByUserIds(java.lang.Integer,java.util.List,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L67-L80 incomingBranch=L217 if (CommonUtil.isNotBlank(mpAppId))
```java
  67:     @Override
  68:     public Map<Long, String> getMpOpenIdByUserIds(Integer shId, List<Long> userIds, String appId) {
  69:         if (shId == null || userIds == null || userIds.isEmpty() || appId == null || appId.isEmpty()) {
  70:             return Collections.emptyMap();
  71:         }
  72:         List<XhyUserMpOpenId> items = zpWxOpenFansMapper.getMpOpenIdByUserIds(shId, userIds, appId);
  73:         if (items == null || items.isEmpty()) {
  74:             return Collections.emptyMap();
  75:         }
  76:         return items.stream()
  77:                 .filter(Objects::nonNull)
  78:                 .filter(e -> e.getUserId() != null && e.getMpOpenId() != null)
  79:                 .collect(Collectors.toMap(XhyUserMpOpenId::getUserId, XhyUserMpOpenId::getMpOpenId, (a, b) -> a, LinkedHashMap::new));
  80:     }
```

### [14] role=service depth=4 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpTemplateId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101 incomingBranch=L217 if (CommonUtil.isNotBlank(mpAppId))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=4 class=com.shy.db.member.spi.LoginReadSpiImpl sig=getByUserIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L37-L45 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=resolveNoticeLink(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298 incomingBranch=None
```java
 292:     /** 纯短信不生成微信 URL Link，避免短信正文被运营商拦截。 */
 293:     private String resolveNoticeLink(Integer shId, Integer sendType) {
 294:         if (ReceiptSendTypeEnum.SMS.getId().equals(sendType)) {
 295:             return "";
 296:         }
 297:         return shortLinkService.getDefaultLink(shId);
 298:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=resolveActivityName(java.lang.Integer,com.shy.db.entity.ZpReceiptMessage) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L300-L308 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=needResourceVarReplace(com.shy.db.entity.ZpReceiptMessage,java.util.List) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L310-L316 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=needMemberVarReplace(java.util.List) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L318-L322 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=resolveResourceVarMap(java.lang.Integer,com.shy.db.entity.ZpReceiptMessage) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L339-L352 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=4 class=com.shy.common.util.MsgVarFormatUtil sig=firstJobName(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/MsgVarFormatUtil.java#L11-L19 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=4 class=com.shy.db.notice.handler.CompositeNoticeHandler sig=notice(com.shy.db.notice.NoticeParam) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L282 else !(messages.get(0).getId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
