# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2a0dfbafb65ee907`
- routeId: `2a0dfbafb65ee907`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/apply_user/batchResendPayNotice`
- resolvedPath: `/admin/apply_user/batchResendPayNotice`
- controller: `AdminMemberApplyController`
- handlerSignature: `com.shy.admin.controller.AdminMemberApplyController#batchResendPayNotice(java.lang.Integer,java.util.List,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyController.java`
- handlerSummary: 批量再次发送入会缴费通知
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| applyIds | queryOrForm | java.util.List<java.lang.Long> | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（10 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L262`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L263`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L268`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L262`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L263`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L268`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_member, xhy_member_apply, xhy_member_user, xhy_process, xhy_process_node, xhy_user, zp_chamber, zp_login, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_user_message

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByExample(applyExample) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L276 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1111 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsers(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsers(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUser(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUser(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUser(memberId) | branch=L802 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #9 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUser(memberId) | branch=L802 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #10 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsers(memberId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsers(memberId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #12 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103 | via=SelectByExampleMapper.selectByExample
- #14 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #15 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | branch=L44 if (!pass) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | branch=L44 if (!pass) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #17 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #18 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | branch=L44 if (!pass) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #19 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | branch=L44 if (!pass) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #20 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L44 if (!pass) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(shId == null,"商会id不能为空") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L262
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(applyIds),"请选择要通知的申请记录") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L263
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(chamberMismatch,"无操作权限") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L268
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(memberApplies.size() != distinctApplyIds.size(),"部分申请记录不存在，请刷新后重试") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L277
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L280 if (adminBranch != null && adminBranch > 0) | snippet=AssertUtils.error(hasUnauthorizedApply,"无操作权限") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L284
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(processIds.size() != memberApplies.size(),"仅支持会费缴纳节点待缴费状态的申请记录") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L292
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(processMap.size() != processIds.size(),"部分申请流程不存在，请刷新后重试") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L296
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(hasMissingNode,"仅支持会费缴纳节点待缴费状态的申请记录") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L299
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(invalidProcess || invalidNode,"仅支持会费缴纳节点待缴费状态的申请记录") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L317
- #10 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L44 if (!pass) | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | branch=L44 if (!pass) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | branch=L44 if (!pass) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L44 if (!pass) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L44 if (!pass) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L44 if (!pass) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L44 if (!pass) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L44 if (!pass) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=47 | reason=LLM 源码切片仅保留前 24/47 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 13 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberApplyController sig=batchResendPayNotice(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyController.java#L102-L110 incomingBranch=None
```java
 102:     @PostMapping("batchResendPayNotice")
 103:     @Operation(summary = "批量再次发送入会缴费通知")
 104:     @Idempotent
 105:     public Object batchResendPayNotice(@RequestShId Integer shId,
 106:                                        @RequestParam List<Long> applyIds,
 107:                                        @RequestUser Long userId) {
 108:         userApplyService.batchResendPayNotice(shId, applyIds, userId);
 109:         return ResponseUtil.ok();
 110:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyServiceImpl sig=batchResendPayNotice(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L160-L163 incomingBranch=None
```java
 160:     @Override
 161:     public void batchResendPayNotice(Integer shId, List<Long> applyIds, Long userId) {
 162:         userApplyAuditService.batchResendPayNotice(shId, applyIds, userId);
 163:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=batchResendPayNotice(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L260-L324 incomingBranch=None
```java
 260:     @Override
 261:     public void batchResendPayNotice(Integer shId, List<Long> applyIds, Long userId) {
 262:         AssertUtils.error(shId == null, "商会id不能为空");
 263:         AssertUtils.error(CollUtil.isEmpty(applyIds), "请选择要通知的申请记录");
 264: 
 265:         XhyAdmin admin = adminService.getByUserId(userId);
 266:         boolean chamberMismatch = admin == null || admin.getShId() == null
 267:                 || (admin.getShId() != 0 && !Objects.equals(admin.getShId(), shId));
 268:         AssertUtils.error(chamberMismatch, "无操作权限");
 269: 
 270:         List<Long> distinctApplyIds = applyIds.stream().distinct().collect(Collectors.toList());
 271:         ZPExample applyExample = new ZPExample(XhyMemberApply.class);
 272:         applyExample.and().andEqualTo("shId", shId)
 273:                 .andEqualTo("applyType", 11)
 274:                 .andEqualTo("deleted", 0)
 275:                 .andIn("id", distinctApplyIds);
 276:         List<XhyMemberApply> memberApplies = memberApplyMapper.selectByExample(applyExample);
 277:         AssertUtils.error(memberApplies.size() != distinctApplyIds.size(), "部分申请记录不存在，请刷新后重试");
 278: 
 279:         Integer adminBranch = admin.getAdminBranch();
 280:         if (adminBranch != null && adminBranch > 0) {
 281:             boolean hasUnauthorizedApply = memberApplies.stream().anyMatch(apply ->
 282:                     !Objects.equals(apply.getBranchId(), adminBranch)
 283:                             && !Objects.equals(apply.getOfferBranch(), adminBranch));
 284:             AssertUtils.error(hasUnauthorizedApply, "无操作权限");
 285:         }
 286: 
 287:         List<Long> processIds = memberApplies.stream()
 288:                 .map(XhyMemberApply::getProcessId)
 289:                 .filter(Objects::nonNull)
 290:                 .distinct()
 291:                 .collect(Collectors.toList());
 292:         AssertUtils.error(processIds.size() != memberApplies.size(), "仅支持会费缴纳节点待缴费状态的申请记录");
 293: 
 294:         Map<Long, XhyProcess> processMap = processService.findByIds(shId, processIds).stream()
 295:                 .collect(Collectors.toMap(XhyProcess::getId, Function.identity()));
 296:         AssertUtils.error(processMap.size() != processIds.size(), "部分申请流程不存在，请刷新后重试");
 297: 
 298:         boolean hasMissingNode = processMap.values().stream().anyMatch(process -> process.getNodeId() == null);
 299:         AssertUtils.error(hasMissingNode, "仅支持会费缴纳节点待缴费状态的申请记录");
 300: 
 301:         List<Long> nodeIds = processMap.values().stream()
 302:                 .map(XhyProcess::getNodeId)
 303:                 .distinct()
 304:                 .collect(Collectors.toList());
 305:         Map<Long, XhyProcessNode> nodeMap = processTemplateService.getNodeByIds(shId, nodeIds).stream()
 306:                 .collect(Collectors.toMap(XhyProcessNode::getId, Function.identity()));
 307: 
 308:         for (XhyMemberApply apply : memberApplies) {
 309:             XhyProcess process = processMap.get(apply.getProcessId());
 310:             XhyProcessNode currentNode = process == null ? null : nodeMap.get(process.getNodeId());
 311:             boolean invalidProcess = process == null
 312:                     || !Objects.equals(process.getSubjectId(), apply.getId())
 313:                     || !Objects.equals(process.getProcessType(), ProcessTypeEnum.MEMBER_APPLY.getType())
 314:                     || !Objects.equals(process.getProcessStatus(), ProcessStatusEnum.AUDITING.getType());
 315:             boolean invalidNode = currentNode == null
 316:                     || !ProcessNodeTypeEnum.MEMBER_PAY.getCode().equals(currentNode.getType());
 317:             AssertUtils.error(invalidProcess || invalidNode, "仅支持会费缴纳节点待缴费状态的申请记录");
 318:         }
 319: 
 320:         for (XhyMemberApply apply : memberApplies) {
 321:             memberApplyNotifyService.sendApplyAuditToUser(
 322:                     apply, SmsTemplateEnum.MEMBER_APPLY_PAY.getType(), null);
 323:         }
 324:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.AdminServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76 incomingBranch=None
```java
  64:     @Override
  65:     public XhyAdmin getByUserId(Long userId) {
  66:         ZPExample example = new ZPExample(XhyAdmin.class);
  67:         example.and().andEqualTo("userId", userId)
  68:                 .andEqualTo("deleted", false);
  69:         example.setOrderByClause("sh_id asc, id asc");
  70:         XhyAdmin admin = adminMapper.selectByExampleLimitOne(example);
  71:         if (admin == null) {
  72:             return null;
  73:         }
  74:         applyUserInfo(admin, userService.getById(admin.getUserId()));
  75:         return admin;
  76:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ProcessServiceImpl sig=findByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L81-L84 incomingBranch=None
```java
  81:     @Override
  82:     public List<XhyProcess> findByIds(Integer shId, List<Long> processIds) {
  83:         return processInstanceService.findByIds(shId, processIds);
  84:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getNodeByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1106-L1112 incomingBranch=None
```java
1106:     @Override
1107:     public List<XhyProcessNode> getNodeByIds(Integer shId, List<Long> nodeIds) {
1108:         ZPExample example = new ZPExample(XhyProcessNode.class);
1109:         example.and().andEqualTo("shId", shId).andIn("id", nodeIds)
1110:                 .andEqualTo("deleted", 0);
1111:         return processNodeMapper.selectByExample(example);
1112:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberApplyNotifyServiceImpl sig=sendApplyAuditToUser(com.shy.db.entity.XhyMemberApply,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyNotifyServiceImpl.java#L40-L70 incomingBranch=None
```java
  40:     @Override
  41:     public void sendApplyAuditToUser(XhyMemberApply apply, Integer type, String reason) {
  42:         boolean pass = !type.equals(SmsTemplateEnum.JOIN_REFUSE.getType());
  43: 
  44:         if (!pass) {
  45:             Long userId = apply.getOpUser();
  46:             if (userId == null && apply.getSubjectId() != null) {
  47:                 userId = apply.getSubjectId();
  48:                 if (apply.getMemberType() == 2) {
  49:                     XhyCompany company = companyService.findById(apply.getSubjectId(), false);
  50:                     userId = company.getAdminId();
  51:                 }
  52:             }
  53:             if (userId == null) {
  54:                 logger.error("===========发送入会审核拒绝短信失败，applyId：{}", apply.getId());
  55:                 return;
  56:             }
  57:             notice(apply.getShId(), SystemMessageTypeEnum.CHAMBER_APPLY_FAIL, reason, userId, null);
  58:             return;
  59:         }
  60:         if (type.equals(SmsTemplateEnum.MEMBER_APPLY_PAY.getType()) && apply.getOpUser() > 0) {
  61:             notice(apply.getShId(), SystemMessageTypeEnum.CHAMBER_APPLY_SUCCESS_PAY,
  62:                     reason, apply.getOpUser(), apply.getId());
  63:             return;
  64:         }
  65:         List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(apply.getMemberId(), null);
  66:         for (XhyUser user : userList) {
  67:             notice(apply.getShId(), SystemMessageTypeEnum.CHAMBER_APPLY_SUCCESS_NOTICE_PAY,
  68:                     reason, user.getId(), null);
  69:         }
  70:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.AdminServiceImpl sig=applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118 incomingBranch=None
```java
 110:     private void applyUserInfo(XhyAdmin admin, XhyUser user) {
 111:         if (user == null) {
 112:             admin.setUsername(null);
 113:             admin.setMobile(null);
 114:             return;
 115:         }
 116:         admin.setUsername(user.getUsername());
 117:         admin.setMobile(user.getMobile());
 118:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.ProcessInstanceServiceImpl sig=findByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L66-L69 incomingBranch=None
```java
  66:     @Override
  67:     public List<XhyProcess> findByIds(Integer shId, List<Long> processIds) {
  68:         return processInstanceSupport.findByIds(shId, processIds);
  69:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31 incomingBranch=L48 if (apply.getMemberType() == 2)
```java
  28:     @Override
  29:     public XhyCompany findById(Long companyId, boolean withContent) {
  30:         return companyQueryService.findById(companyId, withContent);
  31:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.MemberApplyNotifyServiceImpl sig=notice(java.lang.Integer,com.shy.common.enums.SystemMessageTypeEnum,java.lang.String,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyNotifyServiceImpl.java#L98-L107 incomingBranch=L44 if (!pass)
```java
  98:     private void notice(Integer shId, SystemMessageTypeEnum systemMessageTypeEnum, String reason,
  99:                         Long userId, Long linkId) {
 100:         String resolvedReason = reason;
 101:         if (systemMessageTypeEnum == SystemMessageTypeEnum.CHAMBER_APPLY_FAIL) {
 102:             resolvedReason = StringUtils.defaultIfBlank(reason, "（审核方未填写原因）");
 103:         }
 104:         VarReplaceBo varReplaceBo = VarReplaceBo.builder()
 105:                 .reason(resolvedReason).build();
 106:         subscribeTemplateService.push(shId, userId, linkId, systemMessageTypeEnum, varReplaceBo, null);
 107:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIdAndUserType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L793-L807 incomingBranch=None
```java
 793:     @Override
 794:     public List<XhyUser> getByMemberIdAndUserType(Long memberId, Integer userType) {
 795:         if (userType == null) {
 796:             List<XhyUser> contactUsers = memberUserMapper.getContactUsers(memberId);
 797:             XhyUser delegateUser = memberUserMapper.getDelegateUser(memberId);
 798:             contactUsers.add(delegateUser);
 799:             return contactUsers.stream().filter(Objects::nonNull)
 800:                     .sorted(Comparator.comparingInt(XhyUser::getUserType)).collect(Collectors.toList());
 801:         }
 802:         if (userType == 1) {
 803:             XhyUser delegateUser = memberUserMapper.getDelegateUser(memberId);
 804:             return Collections.singletonList(delegateUser);
 805:         }
 806:         return memberUserMapper.getContactUsers(memberId);
 807:     }
```

### [14] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [15] role=component depth=5 class=com.shy.db.service.support.ProcessInstanceSupport sig=findByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L96-L104 incomingBranch=None
```java
  96:     /**
  97:      * 按 id 集合查流程（限定协会与未删除）
  98:      */
  99:     public List<XhyProcess> findByIds(Integer shId, List<Long> processIds) {
 100:         ZPExample example = new ZPExample(XhyProcess.class);
 101:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
 102:                 .andIn("id", processIds);
 103:         return processMapper.selectByExample(example);
 104:     }
```

### [16] role=service depth=5 class=com.shy.db.service.CompanyQueryService sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24 incomingBranch=L48 if (apply.getMemberType() == 2)
```java
  24:     XhyCompany findById(Long companyId, boolean withContent);
```

### [17] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=L44 if (!pass)
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [18] role=service depth=6 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=L44 if (!pass)
```java
  90:     @Override
  91:     @Async
  92:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType,
  93:                                                 VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType, SmsSendSourceEnum source) {
  94:         NoticeResult result = new NoticeResult();
  95:         XhyUser user = userService.getById(userId);
  96:         if (user == null) {
  97:             log.info("=====秘信发送失败，userId：{}", userId);
  98:             result.setSuccess(false);
  99:             return CompletableFuture.completedFuture(result);
 100:         }
 101:         return push(shId, user, linkId, messageType, varReplaceBo, sendType, source);
 102:     }
```

### [19] role=service depth=7 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171 incomingBranch=L44 if (!pass)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=8 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=L44 if (!pass)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=8 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpAppIdByShId(java.lang.Integer,int) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52 incomingBranch=L44 if (!pass)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=8 class=com.shy.db.member.spi.LoginReadSpiImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35 incomingBranch=L44 if (!pass)
```java
  32:     @Override
  33:     public LoginBo getByUserId(Long userId) {
  34:         return toBo(loginQuerySupport.getByUserId(userId));
  35:     }
```

### [23] role=service depth=8 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpOpenIdByUnionId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=8 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpTemplateId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
