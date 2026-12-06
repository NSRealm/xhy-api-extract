# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d39850fdf4f9ebef`
- routeId: `d39850fdf4f9ebef`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/minaAdmin/supplyDemand/audit`
- resolvedPath: `/minaAdmin/supplyDemand/audit`
- controller: `MinaSupplyDemandController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaSupplyDemandController#audit(java.lang.Long,java.lang.Boolean)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java`
- handlerSummary: 审核
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | queryOrForm | java.lang.Long | False |  |  |
| audit | queryOrForm | java.lang.Boolean | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L302`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_global_score_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_point, xhy_point_relation, xhy_point_rule_new, xhy_user, zp_chamber, zp_chamber_branch, zp_expert_info, zp_job, zp_login, zp_subscribe_template, zp_supply_demand, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_point, xhy_user_attend, xhy_user_message, zp_supply_demand

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L299 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=zp_supply_demand | operation=supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L309 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L167 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_point | operation=pointMapper.selectCountByExample(example) | branch=L104 if (companyMemberId != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L111 | via=SelectCountByExampleMapper.selectCountByExample
- #5 | kind=write | sqlOp=DML | table=xhy_user_attend | operation=userAttendMapper.insertSelective(attend) | branch=L327 if (attendWriteSpi != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L283 | via=InsertSelectiveMapper.insertSelective
- #6 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #7 | kind=read | sqlOp=SELECT | table=xhy_point_rule_new | operation=pointRuleMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L237 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #11 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L35 if (!pointEnum.isDefault()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=xhy_global_score_config | operation=scoreConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L347 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L51 if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #15 | kind=write | sqlOp=DML | table=xhy_point | operation=pointMapper.insertSelective(record) | branch=L104 if (score != 0) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106 | via=InsertSelectiveMapper.insertSelective
- #16 | kind=read | sqlOp=SELECT | table=xhy_member | operation=xhyMemberMapper.selectByPrimaryKey(memberId) | branch=L327 if (attendWriteSpi != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L65 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #18 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #19 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L97 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #21 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L97 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #22 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType()) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90 | via=dao-method-heuristic
- #23 | kind=read | sqlOp=SELECT | table=xhy_point_rule_new | operation=pointRuleMapper.selectByPrimaryKey(record.getRuleId()) | branch=L161 if (record.getRuleId() != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L162 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #24 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L97 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L327 if (attendWriteSpi != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #26 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByExample(example) | branch=L296 if (companyIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L327 if (attendWriteSpi != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #28 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L327 if (attendWriteSpi != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L301 if (supplyDemand == null) | snippet=new ValidateException("未找到供求详情！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L302
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L168 if (supplyDemand == null || Boolean.TRUE.equals(supplyDemand.getDeleted())) | snippet=new ValidateException("未找到供求详情！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169
- #3 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L109 if (!ignoreException) | snippet=new ValidateException("添加积分失败") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L161 if (record.getRuleId() != null) | snippet=AssertUtils.error(rule == null || !Objects.equals(rule.getShId(),record.getShId()),"规则不存在") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L161 if (record.getRuleId() != null) | snippet=AssertUtils.error(ruleTypeEnum == null,"规则不存在") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L166
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L289 if (member == null) | snippet=new ValidateException("参数错误！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=audit(java.lang.Long,java.lang.Boolean) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L290
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=audit(java.lang.Long,java.lang.Boolean,java.lang.Integer) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L296
- tx#3 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#4 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L68
- tx#5 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91
- tx#6 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L74
- tx#7 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L75
- tx#8 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserPointServiceImpl | method=addPoint(com.shy.db.entity.XhyPoint,boolean) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L91
- tx#9 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserPointServiceImpl | method=addPointWithScoreConfig(com.shy.db.entity.XhyPoint,boolean,com.shy.db.entity.XhyGlobalScoreConfig) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L97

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
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=80 | reason=LLM 源码切片仅保留前 24/80 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_supply_demand ← operation=supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L309
- 表 xhy_user_attend ← operation=userAttendMapper.insertSelective(attend) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L283；branch=L327 if (attendWriteSpi != null)
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)
- 表 xhy_point ← operation=pointMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106；branch=L104 if (score != 0)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 17 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaSupplyDemandController sig=audit(java.lang.Long,java.lang.Boolean) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L89-L94 incomingBranch=None
```java
  89:     @PostMapping("audit")
  90:     @Operation(summary="审核")
  91:     public Object audit(Long id, Boolean audit) {
  92:         supplyDemandService.audit(id, audit);
  93:         return ResponseUtil.ok();
  94:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=audit(java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L289-L293 incomingBranch=None
```java
 289:     @Override
 290:     @Transactional(rollbackFor = Exception.class)
 291:     public void audit(Long id, Boolean audit) {
 292:         audit(id, audit, null);
 293:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=audit(java.lang.Long,java.lang.Boolean,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L295-L333 incomingBranch=None
```java
 295:     @Override
 296:     @Transactional(rollbackFor = Exception.class)
 297:     public void audit(Long id, Boolean audit, Integer shId) {
 298:         ZpSupplyDemand supplyDemand = shId == null
 299:                 ? supplyDemandMapper.selectByPrimaryKey(id)
 300:                 : requireSupplyDemand(id, shId);
 301:         if (supplyDemand == null) {
 302:             throw new ValidateException("未找到供求详情！");
 303:         }
 304:         supplyDemand.setAudit((byte) (audit ? 1 : -1));
 305:         if (audit) {
 306:             supplyDemand.setOnline(true);
 307:             supplyDemand.setPublishTime(new Date());
 308:         }
 309:         supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand);
 310: 
 311:         SystemMessageTypeEnum messageTypeEnum;
 312:         if (supplyDemand.getType() == 2) {
 313:             messageTypeEnum = audit ? SystemMessageTypeEnum.COOPERATION_AUDIT_SUCCESS : SystemMessageTypeEnum.COOPERATION_AUDIT_FAIL;
 314:         } else {
 315:             messageTypeEnum = audit ? SystemMessageTypeEnum.SUPPLY_AUDIT_SUCCESS : SystemMessageTypeEnum.SUPPLY_AUDIT_FAIL;
 316:         }
 317:         VarReplaceBo replaceBo = VarReplaceBo.builder()
 318:                 .auditResult(audit ? "已通过" : "未通过")
 319:                 .build();
 320:         subscribeTemplateService.push(supplyDemand.getShId(), supplyDemand.getUserId(), supplyDemand.getId(),
 321:                 messageTypeEnum, replaceBo, null);
 322:         userPointAutoGrantService.addUserPoint(supplyDemand.getShId(), supplyDemand.getMemberId(), supplyDemand.getUserId(),
 323:                 supplyDemand.getId(), UserPointEnum.SUPPLY_DEMAND);
 324: 
 325:         if(audit){
 326:             UserAttendWriteSpi attendWriteSpi = userAttendWriteSpiObjectProvider.getIfAvailable();
 327:             if (attendWriteSpi != null) {
 328:                 attendWriteSpi.addPublishedAttend(supplyDemand.getShId(), supplyDemand.getId(),
 329:                         supplyDemand.getType() == 2 ? UserAttendSubjectTypeEnum.COOPERATION.getType() : UserAttendSubjectTypeEnum.SUPPLY_DEMAND.getType(),
 330:                         supplyDemand.getUserId(), supplyDemand.getPublishTime());
 331:             }
 332:         }
 333:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=requireSupplyDemand(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L163-L172 incomingBranch=None
```java
 163:     /**
 164:      * 管理端按 id + sh_id 校验供求归属，删除态视为不存在。
 165:      */
 166:     private ZpSupplyDemand requireSupplyDemand(Long id, Integer shId) {
 167:         ZpSupplyDemand supplyDemand = supplyDemandMapper.selectByPrimaryKeyWithTenant(id, shId);
 168:         if (supplyDemand == null || Boolean.TRUE.equals(supplyDemand.getDeleted())) {
 169:             throw new ValidateException("未找到供求详情！");
 170:         }
 171:         return supplyDemand;
 172:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=None
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.UserPointAutoGrantServiceImpl sig=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L67-L71 incomingBranch=None
```java
  67:     @Override
  68:     @Async
  69:     public void addUserPoint(Integer shId, Long memberId, Long userId, Long subjectId, UserPointEnum pointEnum) {
  70:         addUserPoint(shId, memberId, userId, subjectId, pointEnum, null);
  71:     }
```

### [7] role=other depth=3 class=com.shy.common.itfc.DisposeJobName sig=getMemberId() file=xhy-common/src/main/java/com/shy/common/itfc/DisposeJobName.java#L29-L31 incomingBranch=None
```java
  29:     default Long getMemberId() {
  30:         return null;
  31:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.UserAttendWriteServiceImpl sig=addPublishedAttend(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L110-L117 incomingBranch=L327 if (attendWriteSpi != null)
```java
 110:     @Override
 111:     public void addPublishedAttend(Integer shId, Long subjectId, Integer subjectType, Long userId, Date attendTime) {
 112:         try {
 113:             doAddPublishedAttend(shId, subjectId, subjectType, userId, attendTime);
 114:         } catch (Exception e) {
 115:             log.error("addPublishedAttend:", e);
 116:         }
 117:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=None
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

### [10] role=service depth=4 class=com.shy.db.service.impl.UserPointAutoGrantServiceImpl sig=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L73-L133 incomingBranch=None
```java
  73:     @Override
  74:     @Async
  75:     @DataSource(DataSourceType.WRITE)
  76:     public void addUserPoint(Integer shId, Long memberId, Long userId, Long subjectId, UserPointEnum pointEnum,
  77:                              Long companyMemberId) {
  78:         if (userId == null || userId == 0) {
  79:             return;
  80:         }
  81:         if (memberId == null) {
  82:             memberId = 0L;
  83:         }
  84:         Integer pointRuleId = getPointRuleId(shId, subjectId, pointEnum);
  85:         if (pointRuleId == null) {
  86:             return;
  87:         }
  88:         XhyPointRule pointRule = userPointService.getRuleDetail(pointRuleId);
  89:         if (pointRule == null) {
  90:             return;
  91:         }
  92:         Integer pointType = pointRule.getPointType();
  93:         if (pointType == PointTypeEnum.MEMBER_POINT.getType()) {
  94:             // 本场已记录无单位会籍时，不能回溯用户当前所属单位获得会员积分。
  95:             if (companyMemberId != null) {
  96:                 memberId = companyMemberId;
  97:             } else if (memberId == 0) {
  98:                 memberId = pointScoreMemberSpi.resolveMemberIdForAutoPoint(shId, userId, memberId);
  99:             }
 100:             // 会员积分必须落到真实会员，非会员不加分
 101:             if (memberId == null || memberId == 0) {
 102:                 return;
 103:             }
 104:             if (companyMemberId != null) {
 105:                 // 更换本场单位不转移历史积分，也不能绕过原来按会员判重的规则向另一单位再次记分。
 106:                 ZPExample example = new ZPExample(XhyPoint.class);
 107:                 example.and().andEqualTo("shId", shId).andEqualTo("userId", userId)
 108:                         .andEqualTo("uniqueKey", subjectId).andEqualTo("autoType", pointEnum.getAutoType())
 109:                         .andEqualTo("pointType", pointType).andEqualTo("ruleId", pointRuleId)
 110:                         .andEqualTo("deleted", false).andNotEqualTo("memberId", memberId);
 111:                 if (pointMapper.selectCountByExample(example) > 0) {
 112:                     return;
 113:                 }
 114:             }
 115:         } else if (pointType == PointTypeEnum.EXPERT_POINT.getType()) {
 116:             // 专家积分仅本会正常状态专家可获得
 117:             if (!pointScoreMemberSpi.isValidExpert(shId, userId)) {
 118:                 return;
 119:             }
 120:         }
 121:         XhyPoint point = new XhyPoint();
 122:         point.setShId(shId);
 123:         point.setPointType(pointType);
 124:         point.setContent(pointRule.getTitle());
 125:         point.setRuleId(pointRuleId);
 126:         point.setPoint(pointRule.getScore());
 127:         point.setMemberId(memberId);
 128:         point.setUserId(userId);
 129:         point.setUniqueKey(subjectId);
 130:         point.setAutoType(pointEnum.getAutoType());
 131:         point.setEventTime(new Date());
 132:         userPointService.addPoint(point, true);
 133:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.UserAttendWriteServiceImpl sig=doAddPublishedAttend(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L267-L284 incomingBranch=L327 if (attendWriteSpi != null)
```java
 267:     /**
 268:      * 发布型参与记录（我发布的，type=2）：与活动报名无关，直接按发布者写入。
 269:      */
 270:     private void doAddPublishedAttend(Integer shId, Long subjectId, Integer subjectType, Long userId, Date attendTime) {
 271:         if (userId == null || userId == 0) {
 272:             return;
 273:         }
 274:         XhyUserAttend attend = new XhyUserAttend();
 275:         attend.setAttendTime(attendTime);
 276:         attend.setId(SequenceUtils.getLongSequence());
 277:         attend.setUserId(userId);
 278:         attend.setCompanyId(resolveCompanyId(shId, userId));
 279:         attend.setShId(shId);
 280:         attend.setType(2);
 281:         attend.setSubjectId(subjectId);
 282:         attend.setSubjectType(subjectType);
 283:         userAttendMapper.insertSelective(attend);
 284:     }
```

### [12] role=service depth=5 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=5 class=com.shy.db.service.impl.UserPointAutoGrantServiceImpl sig=getPointRuleId(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L33-L65 incomingBranch=None
```java
  33:     @Override
  34:     public Integer getPointRuleId(Integer shId, Long subjectId, UserPointEnum pointEnum) {
  35:         if (!pointEnum.isDefault()) {
  36:             XhyPointRelation relation = userPointService.findBySubjectId(subjectId, pointEnum.getAutoType());
  37:             return relation == null ? null : relation.getPointRuleId();
  38:         }
  39:         XhyGlobalScoreConfig scoreConfig = userPointService.getScoreConfig(shId);
  40:         if (scoreConfig == null) {
  41:             return null;
  42:         }
  43:         switch (pointEnum) {
  44:             case LOGIN:
  45:                 return scoreConfig.getLogin();
  46:             case VIEW:
  47:                 return scoreConfig.getArticleView();
  48:             case REPLY:
  49:                 return scoreConfig.getComment();
  50:             case SEND_MESSAGE:
  51:                 return scoreConfig.getMemberCardConcat();
  52:             case ARTICLE_LIKES:
  53:                 return scoreConfig.getArticleLikes();
  54:             case SHEEP_FEE:
  55:                 return scoreConfig.getMemberPay();
  56:             case DONATE:
  57:                 return scoreConfig.getDonate();
  58:             case ARTICLE_COMMIT:
  59:                 return scoreConfig.getArticleCommit();
  60:             case SUPPLY_DEMAND:
  61:                 return scoreConfig.getSupplyDemand();
  62:             default:
  63:                 return null;
  64:         }
  65:     }
```

### [15] role=service depth=5 class=com.shy.db.service.impl.UserPointServiceImpl sig=getRuleDetail(java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L235-L238 incomingBranch=None
```java
 235:     @Override
 236:     public XhyPointRule getRuleDetail(Integer id) {
 237:         return pointRuleMapper.selectByPrimaryKey(id);
 238:     }
```

### [16] role=service depth=5 class=com.shy.db.member.spi.PointScoreMemberSpiImpl sig=resolveMemberIdForAutoPoint(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/PointScoreMemberSpiImpl.java#L42-L56 incomingBranch=L97 if (memberId == 0)
```java
  42:     @Override
  43:     public Long resolveMemberIdForAutoPoint(Integer shId, Long userId, Long memberId) {
  44:         if (memberId == null || memberId != 0) {
  45:             return memberId;
  46:         }
  47:         List<XhyMember> memberList = memberUserService.getMemberInfoByUserId(userId, null);
  48:         XhyMember member = memberList.isEmpty() ? null : memberList.get(0);
  49:         if (member == null) {
  50:             XhyUser user = userQueryService.getById(userId);
  51:             if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) {
  52:                 member = memberQueryService.getByCompanyId(user.getCompanyId());
  53:             }
  54:         }
  55:         return member == null ? memberId : member.getId();
  56:     }
```

### [17] role=service depth=5 class=com.shy.db.member.spi.PointScoreMemberSpiImpl sig=isValidExpert(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/PointScoreMemberSpiImpl.java#L58-L61 incomingBranch=L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType())
```java
  58:     @Override
  59:     public boolean isValidExpert(Integer shId, Long userId) {
  60:         return expertService.getByUserIdAndShId(userId, shId) != null;
  61:     }
```

### [18] role=service depth=5 class=com.shy.db.service.impl.UserPointServiceImpl sig=addPoint(com.shy.db.entity.XhyPoint,boolean) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L90-L94 incomingBranch=None
```java
  90:     @Override
  91:     @Transactional(rollbackFor = Exception.class)
  92:     public void addPoint(XhyPoint record, boolean ignoreException) {
  93:         addPointWithScoreConfig(record, ignoreException, getScoreConfig(record.getShId()));
  94:     }
```

### [19] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L327 if (attendWriteSpi != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.service.impl.UserAttendWriteServiceImpl sig=resolveCompanyId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L286-L312 incomingBranch=L327 if (attendWriteSpi != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=6 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [22] role=service depth=6 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=6 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpAppIdByShId(java.lang.Integer,int) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.member.spi.LoginReadSpiImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
