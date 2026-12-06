# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bb967bec5fda276c`
- routeId: `bb967bec5fda276c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/member/service/reply`
- resolvedPath: `/mina/member/service/reply`
- controller: `WxMemberServiceController`
- handlerSignature: `com.shy.wx.controller.WxMemberServiceController#reply(java.lang.Long,java.lang.String,java.lang.Long,java.util.List)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxMemberServiceController.java`
- handlerSummary: 回复
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | queryOrForm | java.lang.Long | True |  |  |
| reply | queryOrForm | java.lang.String | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| answerPics | queryOrForm | java.util.List<java.lang.String> | False |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L496`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L501`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L580`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L496`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L501`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L580`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_member_user, xhy_process_group_user, xhy_user, zp_chamber, zp_login, zp_member_consult, zp_member_service, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_user_message, zp_member_consult

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_consult | operation=memberConsultMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L490 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_member_consult | operation=memberConsultMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L491 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=zp_member_service | operation=memberServiceMapper.selectByPrimaryKey(consult.getServiceId()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L495 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=write | sqlOp=DML | table=zp_member_consult | operation=memberConsultMapper.updateByExampleSelective(consult,example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L587 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #5 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L515 if (replyUserId != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_process_group_user | operation=groupUserMapper.selectByExample(example) | branch=L600 if (Objects.equals(receptionistType,2)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L321 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L605 if (Objects.equals(receptionistType,3)) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L222 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L605 if (Objects.equals(receptionistType,3)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64 | via=SelectByExampleMapper.selectByExample
- #10 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #11 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #12 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #13 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #14 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #15 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #16 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #17 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L605 if (Objects.equals(receptionistType,3)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #18 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L605 if (Objects.equals(receptionistType,3)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #19 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #21 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #22 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #23 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(memberService == null,"服务窗口不存在，请确认提交信息是否正确！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L496
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(questionAndAnswerBoList),"该咨询记录不存在，请确认信息是否正确！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L501
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(consult == null || Boolean.TRUE.equals(consult.getDeleted()),"咨询记录不存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L580
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L596 if (Objects.equals(receptionistType,1) || Objects.equals(receptionistType,4)) | snippet=AssertUtils.error(!Objects.equals(consult.getReceiverId(),replyUserId),"当前咨询已不归您处理！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L597
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L600 if (Objects.equals(receptionistType,2)) | snippet=AssertUtils.error(CollUtil.isEmpty(groupReceiverIds) || !groupReceiverIds.contains(replyUserId),"当前咨询已不归您处理！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L602
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L605 if (Objects.equals(receptionistType,3)) | snippet=AssertUtils.error(CollUtil.isEmpty(companyContactUser) || !companyContactUser.contains(replyUserId),"当前咨询已不归您处理！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L607
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(count != 1,"咨询记录已变化，请刷新后重试！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L588
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L441 if (company == null) | snippet=new ValidateException("未找到单位信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L442
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L450 if (memberList.isEmpty()) | snippet=new ValidateException("未找到单位的会员信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L451
- #10 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.MemberServiceServiceImpl | method=reply(java.lang.Long,java.lang.String,java.lang.Long,java.util.List) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L481
- tx#2 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.MemberServiceServiceImpl | method=reply(java.lang.Long,java.lang.String,java.lang.Long,java.util.List,java.lang.Integer) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L487
- tx#3 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#4 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91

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
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=47 | reason=LLM 源码切片仅保留前 24/47 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_member_consult ← operation=memberConsultMapper.updateByExampleSelective(consult,example) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L587
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 14 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMemberServiceController sig=reply(java.lang.Long,java.lang.String,java.lang.Long,java.util.List) file=xhy-api/src/main/java/com/shy/wx/controller/WxMemberServiceController.java#L64-L74 incomingBranch=None
```java
  64:     @Operation(summary = "回复", parameters = {
  65:             @Parameter(name = "reply", description = "回复内容"),
  66:             @Parameter(name = "answerPics", description = "携带的图片地址集合")
  67:     })
  68:     @PostMapping("reply")
  69:     @Idempotent
  70:     public Object reply(@RequestParam Long id, @RequestParam String reply, @RequestUser Long userId,
  71:                         @RequestParam(required = false) List<String> answerPics) {
  72:         memberServiceService.reply(id, reply, userId, answerPics);
  73:         return ResponseUtil.ok();
  74:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=reply(java.lang.Long,java.lang.String,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L474-L484 incomingBranch=None
```java
 474:     /**
 475:      * 回复咨询
 476:      * @param id 咨询记录id
 477:      * @param reply 回复内容
 478:      * @param answerPics 携带的图片地址集合
 479:      */
 480:     @Override
 481:     @DataSource(DataSourceType.WRITE)
 482:     public void reply(Long id, String reply, Long replyUserId, List<String> answerPics) {
 483:         reply(id, reply, replyUserId, answerPics, null);
 484:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=reply(java.lang.Long,java.lang.String,java.lang.Long,java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L486-L541 incomingBranch=None
```java
 486:     @Override
 487:     @DataSource(DataSourceType.WRITE)
 488:     public void reply(Long id, String reply, Long replyUserId, List<String> answerPics, Integer shId) {
 489:         ZpMemberConsult consult = shId == null
 490:                 ? memberConsultMapper.selectByPrimaryKey(id)
 491:                 : memberConsultMapper.selectByPrimaryKeyWithTenant(id, shId);
 492:         checkConsultExists(consult);
 493: 
 494:         //获取服务窗口详情
 495:         ZpMemberService memberService = memberServiceMapper.selectByPrimaryKey(consult.getServiceId());
 496:         AssertUtils.error(memberService==null, "服务窗口不存在，请确认提交信息是否正确！");
 497:         checkReplyPermission(consult, memberService, replyUserId);
 498: 
 499:         //判断最新一条记录 是否需要回复
 500:         List<QuestionAndAnswerBo> questionAndAnswerBoList = consult.getQuestionAndAnswerList();
 501:         AssertUtils.error(CollUtil.isEmpty(questionAndAnswerBoList), "该咨询记录不存在，请确认信息是否正确！");
 502: 
 503:         // 只在那条记录的回复为空时 才设置该属性
 504:         if (StringUtils.isBlank(consult.getAnswer())) {
 505:             consult.setAnswer(reply);
 506:         }
 507:         consult.setStatus(1);
 508:         Date now = new Date();
 509:         consult.setReplyTime(now);
 510:         consult.setUpdateTime(now);
 511:         consult.setViewed(false);
 512: 
 513:         //获取回复人姓名 单位会员接待设置为单位名称
 514:         String userName = null;
 515:         if(replyUserId != null){
 516:             XhyUser replyUser = userService.getById(replyUserId);
 517:             if(memberService.getReceptionistType() == 3){
 518:                 userName = replyUser.getCompanyName();
 519:             }else{
 520:                 userName = replyUser.getUsername();
 521:             }
 522:         }
 523: 
 524:         //4.8版本后变化 为支持多条连续提问/回复 回复和问题分开 各作一条QuestionAndAnswer记录
 525:         QuestionAndAnswerBo theQuestionAndAnswerBo = new QuestionAndAnswerBo();
 526:         theQuestionAndAnswerBo.setAnswer(reply);
 527:         theQuestionAndAnswerBo.setReplyTime(now);
 528:         theQuestionAndAnswerBo.setReplyUserId(replyUserId);
 529:         theQuestionAndAnswerBo.setReplyUserName(userName);
 530:         theQuestionAndAnswerBo.setPics(answerPics);
 531:         questionAndAnswerBoList.add(theQuestionAndAnswerBo);
 532: 
 533:         consult.setQuestionAndAnswerList(questionAndAnswerBoList);
 534: 
 535:         updateExistingConsult(consult);
 536: 
 537:         //发送消息通知
 538:         String messageLink = shortLinkService.getDefaultLink(consult.getShId());
 539:         subscribeTemplateService.push(consult.getShId(), consult.getUserId(), consult.getId(),
 540:                 SystemMessageTypeEnum.MEMBER_CONSULT_NOTICE, VarReplaceBo.builder().link(messageLink).build(), null);
 541:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=checkConsultExists(com.shy.db.entity.ZpMemberConsult) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L579-L581 incomingBranch=None
```java
 579:     private void checkConsultExists(ZpMemberConsult consult) {
 580:         AssertUtils.error(consult == null || Boolean.TRUE.equals(consult.getDeleted()), "咨询记录不存在！");
 581:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=checkReplyPermission(com.shy.db.entity.ZpMemberConsult,com.shy.db.entity.ZpMemberService,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L591-L609 incomingBranch=None
```java
 591:     private void checkReplyPermission(ZpMemberConsult consult, ZpMemberService memberService, Long replyUserId) {
 592:         if (replyUserId == null || memberService.getReceptionistType() == null) {
 593:             return;
 594:         }
 595:         Integer receptionistType = memberService.getReceptionistType();
 596:         if (Objects.equals(receptionistType, 1) || Objects.equals(receptionistType, 4)) {
 597:             AssertUtils.error(!Objects.equals(consult.getReceiverId(), replyUserId), "当前咨询已不归您处理！");
 598:             return;
 599:         }
 600:         if (Objects.equals(receptionistType, 2)) {
 601:             List<Long> groupReceiverIds = memberProcessGroupReadSpi.findGroupUserSubjectIds(consult.getShId(), consult.getReceiverId());
 602:             AssertUtils.error(CollUtil.isEmpty(groupReceiverIds) || !groupReceiverIds.contains(replyUserId), "当前咨询已不归您处理！");
 603:             return;
 604:         }
 605:         if (Objects.equals(receptionistType, 3)) {
 606:             List<Long> companyContactUser = MemberUserService.getCompanyContactUser(consult.getShId(), consult.getReceiverId());
 607:             AssertUtils.error(CollUtil.isEmpty(companyContactUser) || !companyContactUser.contains(replyUserId), "当前咨询已不归您处理！");
 608:         }
 609:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L515 if (replyUserId != null)
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberServiceServiceImpl sig=updateExistingConsult(com.shy.db.entity.ZpMemberConsult) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceServiceImpl.java#L583-L589 incomingBranch=None
```java
 583:     private void updateExistingConsult(ZpMemberConsult consult) {
 584:         ZPExample example = new ZPExample(ZpMemberConsult.class);
 585:         example.or().andEqualTo("id", consult.getId()).andEqualTo("shId", consult.getShId())
 586:                 .andEqualTo("deleted", false);
 587:         int count = memberConsultMapper.updateByExampleSelective(consult, example);
 588:         AssertUtils.error(count != 1, "咨询记录已变化，请刷新后重试！");
 589:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ShortLinkServiceImpl sig=getDefaultLink(java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L34-L38 incomingBranch=None
```java
  34:     @Override
  35:     public String getDefaultLink(Integer shId) {
  36:         TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
  37:         return wxQrCodeUtil.genUrl(chamber.getAppid(), chamber.getSecret(), "pages/mine/toolbar/message/mymessage", null);
  38:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=None
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [10] role=service depth=4 class=com.shy.db.member.spi.MemberProcessGroupReadSpiImpl sig=findGroupUserSubjectIds(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberProcessGroupReadSpiImpl.java#L29-L39 incomingBranch=L600 if (Objects.equals(receptionistType,2))
```java
  29:     @Override
  30:     public List<Long> findGroupUserSubjectIds(Integer shId, Long groupId) {
  31:         if (groupId == null) {
  32:             return Collections.emptyList();
  33:         }
  34:         List<XhyProcessGroupUser> groupUsers = processTemplateService.findByGroupId(shId, groupId);
  35:         if (groupUsers == null || groupUsers.isEmpty()) {
  36:             return Collections.emptyList();
  37:         }
  38:         return groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).collect(Collectors.toList());
  39:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getCompanyContactUser(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L438-L460 incomingBranch=L605 if (Objects.equals(receptionistType,3))
```java
 438:     @Override
 439:     public List<Long> getCompanyContactUser(Integer shId, Long companyId) {
 440:         XhyCompany company = companyQueryService.findById(companyId);
 441:         if (company == null) {
 442:             throw new ValidateException("未找到单位信息！");
 443:         }
 444:         List<XhyUser> companyUser = userQueryService.getCompanyUser(shId, companyId, null);
 445:         List<Long> receptionIds = companyUser.stream().filter(XhyUser::getReception).map(XhyUser::getId).collect(Collectors.toList());
 446:         if (!receptionIds.isEmpty()) {
 447:             return receptionIds;
 448:         }
 449:         List<XhyMember> memberList = memberQueryService.getByCompanyId(shId, companyId);
 450:         if (memberList.isEmpty()) {
 451:             throw new ValidateException("未找到单位的会员信息！");
 452:         }
 453:         List<Long> memberIds = memberList.stream().map(XhyMember::getId).collect(Collectors.toList());
 454:         List<XhyUser> memberUsers = getByMemberIds(memberIds);
 455:         List<Long> contactIds = memberUsers.stream().filter(e -> e.getUserType() == 3).map(XhyUser::getId).collect(Collectors.toList());
 456:         if (contactIds.isEmpty()) {
 457:             contactIds = memberUsers.stream().map(XhyUser::getId).collect(Collectors.toList());
 458:         }
 459:         return contactIds;
 460:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L515 if (replyUserId != null)
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [13] role=component depth=4 class=com.shy.common.util.WxQrCodeUtil sig=genUrl(java.lang.String,java.lang.String,java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L106-L125 incomingBranch=None
```java
 106:     /**
 107:      * 获取小程序 URL Link，适用于短信、邮件、网页、微信内等拉起小程序的业务场景
 108:      * @param path           通过 URL Link 进入的小程序页面路径，必须是已经发布的小程序存在的页面，不可携带 query 。path 为空时会跳转小程序主页
 109:      * @param query          通过 URL Link 进入小程序时的query，最大1024个字符，只支持数字，大小写英文以及部分特殊字符：!#$&'()*+,/:;=?@-._~
 110:      *                       expire_type   小程序 URL Link 失效类型，失效时间：0，失效间隔天数：1
 111:      *                       expire_interval 到期失效的 URL Link 的失效间隔天数。生成的到期失效 URL Link 在该间隔时间到达前有效。最长间隔天数为 30 天。expire_type 为 1 必填
 112:      * @return String
 113:      */
 114:     public String genUrl(String appId,String appKey, String path, String query) {
 115:         String accessToken = getAccessToken(appId, appKey);
 116:         String requestUrl = "https://api.weixin.qq.com/wxa/generate_urllink?access_token=" + accessToken;
 117:         Map<String, Object> params = new HashMap<>(8);
 118:         params.put("path", path);
 119:         params.put("query", query);
 120:         params.put("expire_interval", 30);
 121:         params.put("expire_type", 1);
 122: 
 123:         ResponseEntity<String> entity = restTemplate.postForEntity(requestUrl, JSON.toJSONString(params), String.class);
 124:         return JSONObject.parseObject(entity.getBody()).getString("url_link");
 125:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=None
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

### [15] role=service depth=5 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findByGroupId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L316-L322 incomingBranch=L600 if (Objects.equals(receptionistType,2))
```java
 316:     @Override
 317:     public List<XhyProcessGroupUser> findByGroupId(Integer shId, Long groupId){
 318:         ZPExample example = new ZPExample(XhyProcessGroupUser.class);
 319:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
 320:         .andEqualTo("groupId", groupId);
 321:         return groupUserMapper.selectByExample(example);
 322:     }
```

### [16] role=service depth=5 class=com.shy.db.service.CompanyQueryService sig=findById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L17-L17 incomingBranch=L605 if (Objects.equals(receptionistType,3))
```java
  17:     XhyCompany findById(Long companyId);
```

### [17] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getCompanyUser(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L213-L223 incomingBranch=L605 if (Objects.equals(receptionistType,3))
```java
 213:     @Override
 214:     public List<XhyUser> getCompanyUser(Integer shId, Long companyId, String keyword) {
 215:         ZPExample example = new ZPExample(XhyUser.class);
 216:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 217:                 .andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
 218:         if (StringUtils.isNotBlank(keyword)) {
 219:             criteria.andLike("username", "%" + keyword + "%");
 220:         }
 221:         example.setOrderByClause("create_time desc,id");
 222:         return userMapper.selectByExample(example);
 223:     }
```

### [18] role=service depth=5 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByCompanyId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L60-L65 incomingBranch=L605 if (Objects.equals(receptionistType,3))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=5 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L881-L884 incomingBranch=L605 if (Objects.equals(receptionistType,3))
```java
 881:     @Override
 882:     public List<XhyUser> getByMemberIds(List<Long> memberIds) {
 883:         return getByMemberIds(memberIds, null);
 884:     }
```

### [20] role=component depth=5 class=com.shy.common.util.WxQrCodeUtil sig=getAccessToken(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L81 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=6 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879 incomingBranch=L605 if (Objects.equals(receptionistType,3))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=6 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=6 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
