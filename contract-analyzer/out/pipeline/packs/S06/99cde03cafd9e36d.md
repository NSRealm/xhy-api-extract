# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::99cde03cafd9e36d`
- routeId: `99cde03cafd9e36d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/user/changeMobile`
- resolvedPath: `/mina/wx/user/changeMobile`
- controller: `WxUserController`
- handlerSignature: `com.shy.wx.controller.WxUserController#changeMobile(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java`
- handlerSummary: 更换当前用户手机号
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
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
| shId | queryOrForm | java.lang.Integer | True |  |  |
| mobile | queryOrForm | java.lang.String | True |  |  |
| verificationCode | queryOrForm | java.lang.String | True |  |  |
| currentUserId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L791`、`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L801`、`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L814`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L791`、`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L801`、`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L814`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber_branch, zp_expert_info, zp_job
- tablesWritten: xhy_form_answer, xhy_user, zp_login

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L108 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #5 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76 | via=dao-method-heuristic
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L872 if (owner.getCompanyId() != null && owner.getCompanyId() != 0L) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #9 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L100 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.logicDeleteById(userId) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L101 | via=dao-method-heuristic
- #11 | kind=write | sqlOp=DML | table=zp_login | operation=loginMapper.deleteByExample(example) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L121 | via=DeleteByExampleMapper.deleteByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #14 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #15 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L798 if (mobileOwner != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.isBlank(verificationCode),"请输入验证码！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L791
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L800 if (blockingIdentity != null) | snippet=new BizException(ERRNO_MOBILE_HAS_IDENTITY,StrUtil.format("该手机号账号存在{}身份，不能更换，请联系秘书处。",blockingIdentity)) | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L801
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formConfig == null || formConfig.getUserPool() == null,"未找到用户表单配置！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L814
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(currentUserId == null,"用户未登录！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L835
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.isBlank(mobile),"请输入手机号！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L836
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(user == null || Boolean.TRUE.equals(user.getDeleted()),"用户不存在或已注销！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L842
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(user.getShId(),shId),"商会信息不匹配！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L843
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(Objects.equals(user.getMobile(),mobile),"新手机号与当前手机号一致！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L844
- #9 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (redisUtil.get(lockKey) != null) | snippet=new BizException(scene.getLockedCode(),scene.getLockedMsg()) | ev=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L38
- #10 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L43 if (cached == null && !scene.isExpiredAsWrong()) | snippet=new BizException(scene.getExpiredCode(),scene.getExpiredMsg()) | ev=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L44
- #11 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock()) | snippet=new BizException(scene.getCountLockCode(),scene.getCountLockMsg()) | ev=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L54
- #12 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L57 if (cached == null || !String.valueOf(cached).equals(code)) | snippet=new BizException(scene.getWrongCode(),scene.getWrongMsg()) | ev=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L60
- #13 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.wx.service.WxMyInfoService | method=updateMobile(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.String) | evidence=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L789
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=logicDeleteById(java.lang.Long) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L94
- tx#3 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.LoginWriteServiceImpl | method=logout(java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L108

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(lockKey) | evidence=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L37
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(codeKey) | evidence=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L42
- ev#3 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(errorKey) | evidence=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L48
- ev#4 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(lockKey,1,scene.getLockSeconds()) | branch=L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock()) | evidence=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L50
- ev#5 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(errorKey) | branch=L51 if (scene.isDeleteErrorOnLock()) | evidence=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L52
- ev#6 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(errorKey,1) | branch=L57 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L58
- ev#7 owner=com.shy.common.util.RedisUtil | method=expire | snippet=redisUtil.expire(errorKey,scene.getErrorTtlSeconds()) | branch=L57 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L59
- ev#8 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(scene.getLockKeyPrefix() + target,scene.getCodeKeyPrefix() + target,scene.getErrorKeyPrefix() + target) | evidence=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L65
- ev#9 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#10 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#11 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#12 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#13 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#14 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#15 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#16 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#17 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#18 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L51 if (scene.isDeleteErrorOnLock()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#19 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L51 if (scene.isDeleteErrorOnLock()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#20 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L57 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#21 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L57 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#22 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L57 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#23 owner=org.springframework.data.redis.core.RedisTemplate | method=expire | snippet=redisTemplate.expire(key,time,TimeUnit.SECONDS) | branch=L42 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L43
- ev#24 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L57 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L49
- ev#25 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L57 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L49
- ev#26 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#27 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#28 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#29 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(new UserDeletedEvent(user.getShId(),userId)) | branch=L798 if (mobileOwner != null) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L106
- ev#30 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=57 | reason=LLM 源码切片仅保留前 24/57 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71
- 表 xhy_user ← operation=userMapper.logicDeleteById(userId) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L101；branch=L798 if (mobileOwner != null)
- 表 zp_login ← operation=loginMapper.deleteByExample(example) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L121；branch=L798 if (mobileOwner != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 14 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxUserController sig=changeMobile(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java#L304-L311 incomingBranch=None
```java
 304:     @PostMapping("changeMobile")
 305:     @Operation(summary = "更换当前用户手机号")
 306:     @Idempotent
 307:     public Object changeMobile(@RequestParam Integer shId, @RequestParam String mobile,
 308:                                @RequestParam String verificationCode, @RequestUser Long currentUserId) {
 309:         wxMyInfoService.updateMobile(shId, currentUserId, mobile, verificationCode);
 310:         return ResponseUtil.ok();
 311:     }
```

### [2] role=service depth=1 class=com.shy.wx.service.WxMyInfoService sig=updateMobile(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L781-L825 incomingBranch=None
```java
 781:     /**
 782:      * 小程序当前登录用户更换手机号。
 783:      * <ul>
 784:      *   <li>新号不存在：验码后直接更换</li>
 785:      *   <li>新号存在且为纯用户：验码后先软删占号账号，再更换</li>
 786:      *   <li>新号存在且有会员/任职/员工/专家等身份：拒绝，提示联系秘书处</li>
 787:      * </ul>
 788:      */
 789:     @Transactional(rollbackFor = Exception.class)
 790:     public void updateMobile(Integer shId, Long currentUserId, String mobile, String verificationCode) {
 791:         AssertUtils.error(StringUtils.isBlank(verificationCode), "请输入验证码！");
 792:         mobile = checkChangeMobile(shId, currentUserId, mobile);
 793: 
 794:         loginGuardService.verifySms(SmsCodeScene.MEMBER_CHANGE_MOBILE, mobile, verificationCode);
 795: 
 796:         // 验码通过后再处理占号账号，避免发码到提交期间状态变化
 797:         XhyUser mobileOwner = userService.getExistMobile(shId, mobile, currentUserId);
 798:         if (mobileOwner != null) {
 799:             String blockingIdentity = resolveBlockingIdentity(mobileOwner);
 800:             if (blockingIdentity != null) {
 801:                 throw new BizException(ERRNO_MOBILE_HAS_IDENTITY,
 802:                         StrUtil.format("该手机号账号存在{}身份，不能更换，请联系秘书处。", blockingIdentity));
 803:             }
 804:             // 纯用户占号：软删腾号后再绑定到当前用户
 805:             softDeleteOccupiedUser(mobileOwner.getId());
 806:         }
 807: 
 808:         XhyUser updateUser = new XhyUser();
 809:         updateUser.setId(currentUserId);
 810:         updateUser.setMobile(mobile);
 811:         userService.updateById(updateUser);
 812: 
 813:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 814:         AssertUtils.error(formConfig == null || formConfig.getUserPool() == null, "未找到用户表单配置！");
 815:         Map<String, List<FormAnswerItem>> answers = new HashMap<>(1);
 816:         answers.put(StaticFieldPool.MOBILE.getId().toString(), Collections.singletonList(new FormAnswerItem(mobile)));
 817:         XhyFormAnswer formAnswer = new XhyFormAnswer();
 818:         formAnswer.setShId(shId);
 819:         formAnswer.setRecordId(currentUserId);
 820:         formAnswer.setFormId(formConfig.getUserPool());
 821:         formAnswer.setAnswer(answers);
 822:         formService.saveUserFieldAnswer(formAnswer);
 823: 
 824:         loginGuardService.clearSms(SmsCodeScene.MEMBER_CHANGE_MOBILE, mobile);
 825:     }
```

### [3] role=service depth=2 class=com.shy.wx.service.WxMyInfoService sig=checkChangeMobile(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L827-L846 incomingBranch=None
```java
 827:     /**
 828:      * 校验当前登录用户发验证码前的基础条件。
 829:      * 手机号处理与登录发验证码一致：去掉前缀「+」，不做格式强校验。
 830:      * 不在此阶段披露新号是否已被占用及身份，避免用手机号探测他人身份；占号与身份校验放在验码通过后。
 831:      *
 832:      * @return 归一化后的手机号
 833:      */
 834:     public String checkChangeMobile(Integer shId, Long currentUserId, String mobile) {
 835:         AssertUtils.error(currentUserId == null, "用户未登录！");
 836:         AssertUtils.error(StringUtils.isBlank(mobile), "请输入手机号！");
 837:         if (mobile.startsWith("+")) {
 838:             mobile = mobile.substring(1);
 839:         }
 840: 
 841:         XhyUser user = userService.getById(currentUserId);
 842:         AssertUtils.error(user == null || Boolean.TRUE.equals(user.getDeleted()), "用户不存在或已注销！");
 843:         AssertUtils.error(!Objects.equals(user.getShId(), shId), "商会信息不匹配！");
 844:         AssertUtils.error(Objects.equals(user.getMobile(), mobile), "新手机号与当前手机号一致！");
 845:         return mobile;
 846:     }
```

### [4] role=service depth=2 class=com.shy.login.service.LoginGuardService sig=verifySms(com.shy.login.service.SmsCodeScene,java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L31-L62 incomingBranch=None
```java
  31:     /**
  32:      * 校验短信验证码；失败抛 BizException（错误码/文案由场景配置决定）。
  33:      * 校验成功只做“通过”，不删除验证码；由调用方在业务成功后调用 clearSms。
  34:      */
  35:     public void verifySms(SmsCodeScene scene, String target, String code) {
  36:         String lockKey = scene.getLockKeyPrefix() + target;
  37:         if (redisUtil.get(lockKey) != null) {
  38:             throw new BizException(scene.getLockedCode(), scene.getLockedMsg());
  39:         }
  40: 
  41:         String codeKey = scene.getCodeKeyPrefix() + target;
  42:         Object cached = redisUtil.get(codeKey);
  43:         if (cached == null && !scene.isExpiredAsWrong()) {
  44:             throw new BizException(scene.getExpiredCode(), scene.getExpiredMsg());
  45:         }
  46: 
  47:         String errorKey = scene.getErrorKeyPrefix() + target;
  48:         Object errorTimes = redisUtil.get(errorKey);
  49:         if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock()) {
  50:             redisUtil.set(lockKey, 1, scene.getLockSeconds());
  51:             if (scene.isDeleteErrorOnLock()) {
  52:                 redisUtil.del(errorKey);
  53:             }
  54:             throw new BizException(scene.getCountLockCode(), scene.getCountLockMsg());
  55:         }
  56: 
  57:         if (cached == null || !String.valueOf(cached).equals(code)) {
  58:             redisUtil.incr(errorKey, 1);
  59:             redisUtil.expire(errorKey, scene.getErrorTtlSeconds());
  60:             throw new BizException(scene.getWrongCode(), scene.getWrongMsg());
  61:         }
  62:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getExistMobile(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L83-L86 incomingBranch=None
```java
  83:     @Override
  84:     public XhyUser getExistMobile(Integer shId, String mobile, Long userId) {
  85:         return userQueryService.getExistMobile(shId, mobile, userId);
  86:     }
```

### [6] role=service depth=2 class=com.shy.wx.service.WxMyInfoService sig=resolveBlockingIdentity(com.shy.db.entity.XhyUser) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L848-L879 incomingBranch=L798 if (mobileOwner != null)
```java
 848:     /**
 849:      * 解析占号账号的阻塞身份；纯用户（可自助注销）返回 null。
 850:      */
 851:     private String resolveBlockingIdentity(XhyUser owner) {
 852:         if (owner == null) {
 853:             return null;
 854:         }
 855:         memberUserService.setMemberInfos(owner);
 856:         if (CollUtil.isNotEmpty(owner.getMemberInfos())) {
 857:             XhyMember member = owner.getMemberInfos().get(0);
 858:             Integer showType = member.getShowType() == null ? member.getMemberType() : member.getShowType();
 859:             String jobName = JobNameFormatUtil.reviseJobName(member.getJobName(), showType);
 860:             if (StringUtils.isNotBlank(jobName)) {
 861:                 return jobName;
 862:             }
 863:             return "会员";
 864:         }
 865:         if (CollUtil.isNotEmpty(owner.getOffers())) {
 866:             String offerName = owner.getOffers().get(0).getJobName();
 867:             return StringUtils.isNotBlank(offerName) ? offerName : "任职";
 868:         }
 869:         if (expertService.getByUserId(owner.getId()) != null) {
 870:             return UserTypeEnum.EXPERT.getDesc();
 871:         }
 872:         if (owner.getCompanyId() != null && owner.getCompanyId() != 0L) {
 873:             XhyMember companyMember = memberService.getByCompanyId(owner.getCompanyId());
 874:             if (companyMember != null) {
 875:                 return UserTypeEnum.STAFF.getDesc();
 876:             }
 877:         }
 878:         return null;
 879:     }
```

### [7] role=service depth=2 class=com.shy.wx.service.WxMyInfoService sig=softDeleteOccupiedUser(java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L881-L887 incomingBranch=L798 if (mobileOwner != null)
```java
 881:     /**
 882:      * 软删占号的纯用户账号并清其登录态（不影响当前更换手机号的登录用户）。
 883:      */
 884:     private void softDeleteOccupiedUser(Long userId) {
 885:         userService.logicDeleteById(userId);
 886:         loginService.logout(userId);
 887:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=updateById(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L78-L81 incomingBranch=None
```java
  78:     @Override
  79:     public void updateById(XhyUser user) {
  80:         userWriteService.updateById(user);
  81:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=saveUserFieldAnswer(com.shy.db.entity.XhyFormAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751 incomingBranch=None
```java
3735:     @Override
3736:     public void saveUserFieldAnswer(XhyFormAnswer formAnswer) {
3737:         XhyFormAnswer exist = getAnsByRecordIdLimitOne(formAnswer.getShId(), formAnswer.getFormId(), formAnswer.getRecordId());
3738:         if (exist == null) {
3739:             formAnswer.setId(SequenceUtils.getLongSequence());
3740:             formAnswer.setCreateTime(new Date());
3741:             formAnswer.setUpdateTime(new Date());
3742:             answerMapper.insertSelective(formAnswer);
3743:         } else {
3744:             List<XhyFormField> fieldList = getFields(exist.getShId(), exist.getFormId(), false);
3745:             Map<Long, XhyFormField> fieldMap = fieldList.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
3746:             Map<String, List<FormAnswerItem>> answerMap = resetAnswerMapKey(formAnswer, exist, fieldMap);
3747:             exist.setAnswer(answerMap);
3748:             exist.setUpdateTime(new Date());
3749:             answerMapper.updateByPrimaryKeySelective(exist);
3750:         }
3751:     }
```

### [11] role=service depth=2 class=com.shy.login.service.LoginGuardService sig=clearSms(com.shy.login.service.SmsCodeScene,java.lang.String) file=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L64-L68 incomingBranch=None
```java
  64:     public void clearSms(SmsCodeScene scene, String target) {
  65:         redisUtil.del(scene.getLockKeyPrefix() + target,
  66:                 scene.getCodeKeyPrefix() + target,
  67:                 scene.getErrorKeyPrefix() + target);
  68:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [13] role=other depth=3 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=None
```java
 134:     /**
 135:      * 普通缓存获取
 136:      *
 137:      * @param key 键
 138:      * @return 值
 139:      */
 140:     public Object get(String key) {
 141:         try {
 142:             return key == null ? null : redisTemplate.opsForValue().get(key);
 143:         } finally {
 144:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 145:         }
 146:     }
```

### [14] role=other depth=3 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock())
```java
 176:     /**
 177:      * 普通缓存放入并设置时间
 178:      *
 179:      * @param key   键
 180:      * @param value 值
 181:      * @param time  时间(秒) time要大于0 如果time小于等于0 将设置无限期
 182:      * @return true成功 false 失败
 183:      */
 184:     public boolean set(String key, Object value, long time) {
 185:         try {
 186:             if (time > 0) {
 187:                 redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
 188:             } else {
 189:                 set(key, value);
 190:             }
 191:             return true;
 192:         } catch (Exception e) {
 193:             log.error(e.getMessage(), e);
 194:             return false;
 195:         } finally {
 196:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 197:         }
 198:     }
```

### [15] role=other depth=3 class=com.shy.common.util.RedisUtil sig=del(java.lang.String[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104 incomingBranch=L51 if (scene.isDeleteErrorOnLock())
```java
  84:     /**
  85:      * 删除缓存
  86:      *
  87:      * @param key 可以传一个值 或多个
  88:      */
  89:     @SuppressWarnings("unchecked")
  90:     public void del(String... key) {
  91:         try {
  92:             if (key != null && key.length > 0) {
  93:                 if (key.length == 1) {
  94:                     log.info("删除redis--key:{}", key[0]);
  95:                     redisTemplate.delete(key[0]);
  96:                 } else {
  97:                     redisTemplate.delete((Collection<String>) CollectionUtils.arrayToList(key));
  98:                 }
  99:             }
 100:         } finally {
 101:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 102:         }
 103: 
 104:     }
```

### [16] role=other depth=3 class=com.shy.common.util.RedisUtil sig=incr(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213 incomingBranch=L57 if (cached == null || !String.valueOf(cached).equals(code))
```java
 200:     /**
 201:      * 递增
 202:      *
 203:      * @param key   键
 204:      * @param delta 要增加几(大于0)
 205:      * @return
 206:      */
 207:     public Long incr(String key, long delta) {
 208:         try {
 209:             return redisTemplate.opsForValue().increment(key, delta);
 210:         } finally {
 211:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 212:         }
 213:     }
```

### [17] role=other depth=3 class=com.shy.common.util.RedisUtil sig=expire(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L33-L51 incomingBranch=L57 if (cached == null || !String.valueOf(cached).equals(code))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getExistMobile(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L97-L109 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L627-L631 incomingBranch=L798 if (mobileOwner != null)
```java
 627:     @Override
 628:     public void setMemberInfos(XhyUser user) {
 629:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
 630:         memberUserQueryService.setMemberInfos(user);
 631:     }
```

### [20] role=other depth=3 class=com.shy.db.bo.JobNameFormatUtil sig=reviseJobName(java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/bo/JobNameFormatUtil.java#L21-L50 incomingBranch=L856 if (CollUtil.isNotEmpty(owner.getMemberInfos()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.ExpertServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L211-L214 incomingBranch=L798 if (mobileOwner != null)
```java
 211:     @Override
 212:     public ZpExpertInfo getByUserId(Long userId) {
 213:         return expertCoreService.getByUserId(userId);
 214:     }
```

### [22] role=service depth=3 class=com.shy.db.service.impl.MemberServiceImpl sig=getByCompanyId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L172-L175 incomingBranch=L872 if (owner.getCompanyId() != null && owner.getCompanyId() != 0L)
```java
 172:     @Override
 173:     public XhyMember getByCompanyId(Long companyId) {
 174:         return memberQueryService.getByCompanyId(companyId);
 175:     }
```

### [23] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=logicDeleteById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L98-L101 incomingBranch=L798 if (mobileOwner != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.LoginServiceImpl sig=logout(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L311-L315 incomingBranch=L798 if (mobileOwner != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
