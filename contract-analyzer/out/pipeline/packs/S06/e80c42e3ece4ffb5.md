# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e80c42e3ece4ffb5`
- routeId: `e80c42e3ece4ffb5`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/mail/submitUserInfo`
- resolvedPath: `/mina/wx/mail/submitUserInfo`
- controller: `WxSmsController`
- handlerSignature: `com.shy.wx.controller.WxSmsController#submitUserInfo(com.shy.db.dto.LoginByEmailDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java`
- handlerSummary: 邮箱绑定用户信息
- handlerDoc: 邮箱绑定用户信息 @param loginByEmailDto  邮箱验证登录实体 @return 登录结果
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| loginByEmailDto | body | com.shy.db.dto.LoginByEmailDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（8 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2022`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2029`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2032`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_global_config, xhy_global_form_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber_branch, zp_job, zp_login
- tablesWritten: xhy_form_answer, xhy_user, zp_login

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.insertSelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252 | via=InsertSelectiveMapper.insertSelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L143 | via=SelectByExampleMapper.selectByExample
- #4 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #5 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #6 | kind=write | sqlOp=DML | table=zp_login | operation=loginMapper.insertSelective(login) | branch=L43 if (login == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L53 | via=InsertSelectiveMapper.insertSelective
- #7 | kind=write | sqlOp=DML | table=zp_login | operation=loginMapper.updateByPrimaryKeySelective(login) | branch=L43 else !(login == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L58 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #8 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #9 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginQueryServiceImpl.java#L28 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByPrimaryKey(memberId) | branch=L91 if (memberId != null && memberId > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L92 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #12 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #13 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2021 if (user != null) | snippet=new ValidateException("邮箱已经被占用！请重新验证！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2022
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2028 if (StringUtils.isBlank(mobile)) | snippet=new ValidateException("手机号不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2029
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2031 if (StringUtils.isBlank(username)) | snippet=new ValidateException("姓名不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2032
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2034 if (StringUtils.isBlank(companyName)) | snippet=new ValidateException("单位名称不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2035
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2040 if (exist != null) | snippet=new ValidateException("手机号码已被占用！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2041
- #6 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L33 if (redisUtil.get(lockKey) != null) | snippet=lockError(responseStyle) | ev=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L34
- #7 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L39 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= MAX_ERRORS) | snippet=lockError(responseStyle) | ev=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L41
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L45 if (cached == null && responseStyle) | snippet=new BizException(452,"验证码已过期！") | ev=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L46
- #9 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L51 if (responseStyle) | snippet=new BizException(433,"验证码错误！") | ev=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L52
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L48 if (cached == null || !String.valueOf(cached).equals(code)) | snippet=new ValidateException("验证码错误！") | ev=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L54
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L186 if (userList.size() > 1) | snippet=new ValidateException("当前邮箱绑定了多个用户！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L187
- #12 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(request == null,"未获取到请求信息！") | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L90
- #14 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L95 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L96
- #15 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberUserServiceImpl | method=submitUserInfo(com.shy.db.dto.LoginByEmailDto) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2014
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=createUserByAuthMobile(java.lang.Integer,java.lang.String) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L243
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.LoginWriteServiceImpl | method=bindingMember(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L39

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(lockKey) | evidence=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L33
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(errorKey) | evidence=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L38
- ev#3 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(lockKey,1,LOCK_SECONDS) | branch=L39 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= MAX_ERRORS) | evidence=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L40
- ev#4 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.REDIS_EMAIL_CODE_PREFIX + email) | evidence=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L44
- ev#5 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(errorKey,1) | branch=L48 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L49
- ev#6 owner=com.shy.common.util.RedisUtil | method=expire | snippet=redisUtil.expire(errorKey,LOCK_SECONDS) | branch=L48 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L50
- ev#7 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(Constants.REDIS_EMAIL_CODE_PREFIX + email,errorKey(email,responseStyle),lockKey(email,responseStyle)) | evidence=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L59
- ev#8 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#9 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#10 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#11 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#12 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#13 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L39 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= MAX_ERRORS) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#14 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L39 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= MAX_ERRORS) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#15 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L48 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#16 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L48 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#17 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L48 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#18 owner=org.springframework.data.redis.core.RedisTemplate | method=expire | snippet=redisTemplate.expire(key,time,TimeUnit.SECONDS) | branch=L42 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L43
- ev#19 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L48 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L49
- ev#20 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L48 if (cached == null || !String.valueOf(cached).equals(code)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L49
- ev#21 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#22 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#23 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#24 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#25 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#26 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#27 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=57 | reason=LLM 源码切片仅保留前 24/57 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_user ← operation=userMapper.insertSelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577
- 表 zp_login ← operation=loginMapper.insertSelective(login) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L53；branch=L43 if (login == null)
- 表 zp_login ← operation=loginMapper.updateByPrimaryKeySelective(login) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L58；branch=L43 else !(login == null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxSmsController sig=submitUserInfo(com.shy.db.dto.LoginByEmailDto) file=xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L142-L153 incomingBranch=None
```java
 142:     /**
 143:      * 邮箱绑定用户信息
 144:      *
 145:      * @param loginByEmailDto 邮箱验证登录实体
 146:      * @return 登录结果
 147:      */
 148:     @PostMapping("/mail/submitUserInfo")
 149:     @Operation(summary="邮箱绑定用户信息")
 150:     public Object submitUserInfo(@Validated @RequestBody LoginByEmailDto loginByEmailDto) {
 151:         Map<String, Object> map = memberUserService.submitUserInfo(loginByEmailDto);
 152:         return ResponseUtil.ok(map);
 153:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberUserServiceImpl sig=submitUserInfo(com.shy.db.dto.LoginByEmailDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2013-L2058 incomingBranch=None
```java
2013:     @Override
2014:     @Transactional(rollbackFor = Exception.class)
2015:     public Map<String, Object> submitUserInfo(LoginByEmailDto loginByEmailDto) {
2016:         Integer shId = loginByEmailDto.getShId();
2017:         String email = loginByEmailDto.getEmail();
2018:         emailCodeGuard.verify(email, loginByEmailDto.getCode(), false);
2019: 
2020:         XhyUser user = getOneByEmail(shId, email);
2021:         if (user != null) {
2022:             throw new ValidateException("邮箱已经被占用！请重新验证！");
2023:         }
2024: 
2025:         String mobile = loginByEmailDto.getMobile();
2026:         String username = loginByEmailDto.getUsername();
2027:         String companyName = loginByEmailDto.getCompanyName();
2028:         if (StringUtils.isBlank(mobile)) {
2029:             throw new ValidateException("手机号不能为空！");
2030:         }
2031:         if (StringUtils.isBlank(username)) {
2032:             throw new ValidateException("姓名不能为空！");
2033:         }
2034:         if (StringUtils.isBlank(companyName)) {
2035:             throw new ValidateException("单位名称不能为空！");
2036:         }
2037: 
2038:         String wxOpenId = loginByEmailDto.getWxOpenId();
2039:         XhyUser exist = userQueryService.getOneByMobileWithoutMemberInfo(shId, mobile);
2040:         if (exist != null) {
2041:             throw new ValidateException("手机号码已被占用！");
2042:         }
2043:         user = userWriteService.createUserByAuthMobile(shId, mobile);
2044:         XhyUser record = new XhyUser();
2045:         BeanUtils.copyProperties(loginByEmailDto, record);
2046:         record.setId(user.getId());
2047:         record.setShId(shId);
2048:         userWriteService.bindingCompany(record, false);
2049: 
2050:         disposeJobNameForWxUserInfo(user);
2051:         Map<String, Object> map = userClaim(shId, wxOpenId, user);
2052: 
2053:         emailCodeGuard.clear(email, false);
2054: 
2055:         map.put("id", user.getId());
2056:         map.put("user", user);
2057:         return map;
2058:     }
```

### [3] role=service depth=2 class=com.shy.common.login.EmailCodeGuard sig=verify(java.lang.String,java.lang.String,boolean) file=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L26-L56 incomingBranch=None
```java
  26:     /**
  27:      * 校验邮箱验证码：5 次错误后锁 30 分钟。
  28:      *
  29:      * @param responseStyle true=MMS 直接返回错误码（452 过期 / 433 错误 / 438 锁定）；false=会员流程抛 ValidateException
  30:      */
  31:     public void verify(String email, String code, boolean responseStyle) {
  32:         String lockKey = lockKey(email, responseStyle);
  33:         if (redisUtil.get(lockKey) != null) {
  34:             throw lockError(responseStyle);
  35:         }
  36: 
  37:         String errorKey = errorKey(email, responseStyle);
  38:         Object errorTimes = redisUtil.get(errorKey);
  39:         if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= MAX_ERRORS) {
  40:             redisUtil.set(lockKey, 1, LOCK_SECONDS);
  41:             throw lockError(responseStyle);
  42:         }
  43: 
  44:         Object cached = redisUtil.get(Constants.REDIS_EMAIL_CODE_PREFIX + email);
  45:         if (cached == null && responseStyle) {
  46:             throw new BizException(452, "验证码已过期！");
  47:         }
  48:         if (cached == null || !String.valueOf(cached).equals(code)) {
  49:             redisUtil.incr(errorKey, 1);
  50:             redisUtil.expire(errorKey, LOCK_SECONDS);
  51:             if (responseStyle) {
  52:                 throw new BizException(433, "验证码错误！");
  53:             }
  54:             throw new ValidateException("验证码错误！");
  55:         }
  56:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getOneByEmail(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L180-L192 incomingBranch=None
```java
 180:     @Override
 181:     public XhyUser getOneByEmail(Integer shId, String email) {
 182:         List<XhyUser> userList = userQueryService.findByEmail(shId, email);
 183:         if (userList.isEmpty()) {
 184:             return null;
 185:         }
 186:         if (userList.size() > 1) {
 187:             throw new ValidateException("当前邮箱绑定了多个用户！");
 188:         }
 189:         XhyUser user = userList.get(0);
 190:         setMemberInfos(user);
 191:         return user;
 192:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getOneByMobileWithoutMemberInfo(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L111-L119 incomingBranch=None
```java
 111:     @Override
 112:     public XhyUser getOneByMobileWithoutMemberInfo(Integer shId, String mobile) {
 113:         if (StringUtils.isBlank(mobile)) {
 114:             return null;
 115:         }
 116:         ZPExample example = new ZPExample(XhyUser.class);
 117:         example.or().andEqualTo("shId", shId).andEqualTo("mobile", mobile).andEqualTo("deleted", 0);
 118:         return userMapper.selectByExampleLimitOne(example);
 119:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.UserWriteServiceImpl sig=createUserByAuthMobile(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L242-L257 incomingBranch=None
```java
 242:     @Override
 243:     @Transactional(rollbackFor = Exception.class)
 244:     public XhyUser createUserByAuthMobile(Integer shId, String phoneNumber) {
 245:         XhyUser user = new XhyUser();
 246:         user.setId(SequenceUtils.getLongSequence());
 247:         user.setShId(shId);
 248:         user.setMobile(phoneNumber);
 249:         user.setMemberId(0L);
 250:         user.setCreateTime(new Date());
 251:         user.setUpdateTime(new Date());
 252:         userMapper.insertSelective(user);
 253:         // MMS 首次短信登录建的号同样带协会个人初始密码（未配置则不动）
 254:         userPoolFormSupport.initUserPassword(shId, user.getId());
 255:         userPoolFormSupport.createUserPoolAnswerForMobile(shId, user.getId(), phoneNumber);
 256:         return user;
 257:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.UserWriteServiceImpl sig=bindingCompany(com.shy.db.entity.XhyUser,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L272-L275 incomingBranch=None
```java
 272:     @Override
 273:     public void bindingCompany(XhyUser user, boolean authStatus) {
 274:         bindUserCompany(user, authStatus);
 275:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=disposeJobNameForWxUserInfo(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1830-L1852 incomingBranch=None
```java
1830:     @Override
1831:     public void disposeJobNameForWxUserInfo(XhyUser user) {
1832:         List<XhyMember> memberInfos = user.getMemberInfos();
1833:         List<Long> memberIds = memberInfos.stream().map(XhyMember::getId).collect(Collectors.toList());
1834:         List<XhyMember> memberList = memberQueryService.getByIds(memberIds);
1835:         Map<Long, XhyMember> memberMap = memberList.stream().collect(Collectors.toMap(XhyMember::getId, e -> e));
1836:         Map<Long, Long> memberCompanyMap = memberList.stream().filter(e -> e.getCompanyId() != null && e.getCompanyId() > 0)
1837:                 .collect(Collectors.toMap(XhyMember::getId, XhyMember::getCompanyId));
1838:         for (XhyMember memberInfo : memberInfos) {
1839:             Long id = memberInfo.getId();
1840:             XhyMember member = memberMap.get(id);
1841:             Integer memberType = member.getMemberType();
1842:             if (memberType != 2) {
1843:                 continue;
1844:             }
1845:             Long companyId = memberCompanyMap.get(id);
1846:             XhyCompany company = companyQueryService.findById(companyId, false);
1847:             if (company == null || StringUtils.isBlank(company.getCompanyName())) {
1848:                 continue;
1849:             }
1850:             memberInfo.setJobName(memberInfo.getJobName().concat("(").concat(company.getCompanyName()).concat(")"));
1851:         }
1852:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=userClaim(java.lang.Integer,java.lang.String,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2060-L2072 incomingBranch=None
```java
2060:     @Override
2061:     public Map<String, Object> userClaim(Integer shId, String wxOpenid, XhyUser user) {
2062:         Long memberId = 0L;
2063:         long linkId = 0L;
2064:         if (!CollUtil.isEmpty(user.getMemberInfos())) {
2065:             memberId = user.getMemberInfos().get(0).getId();
2066:         }
2067:         loginWriteService.bindingMember(shId, wxOpenid, memberId, user.getId());
2068: 
2069:         Map<String, Object> map = new HashMap<>();
2070:         map.put("userId", user.getId());
2071:         return map;
2072:     }
```

### [10] role=service depth=2 class=com.shy.common.login.EmailCodeGuard sig=clear(java.lang.String,boolean) file=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L58-L62 incomingBranch=None
```java
  58:     public void clear(String email, boolean responseStyle) {
  59:         redisUtil.del(Constants.REDIS_EMAIL_CODE_PREFIX + email,
  60:                 errorKey(email, responseStyle),
  61:                 lockKey(email, responseStyle));
  62:     }
```

### [11] role=service depth=3 class=com.shy.common.login.EmailCodeGuard sig=lockKey(java.lang.String,boolean) file=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L68-L70 incomingBranch=None
```java
  68:     private String lockKey(String email, boolean responseStyle) {
  69:         return (responseStyle ? Constants.EMAIL_LOCK_MMS : Constants.EMAIL_LOCK_MEMBER) + email;
  70:     }
```

### [12] role=other depth=3 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=None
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

### [13] role=service depth=3 class=com.shy.common.login.EmailCodeGuard sig=lockError(boolean) file=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L72-L77 incomingBranch=L33 if (redisUtil.get(lockKey) != null)
```java
  72:     private RuntimeException lockError(boolean responseStyle) {
  73:         if (responseStyle) {
  74:             return new BizException(438, "验证码错误次数过多，请30分钟后再试！");
  75:         }
  76:         return new ValidateException("验证码错误次数过多，请30分钟后再试！");
  77:     }
```

### [14] role=service depth=3 class=com.shy.common.login.EmailCodeGuard sig=errorKey(java.lang.String,boolean) file=xhy-common/src/main/java/com/shy/common/login/EmailCodeGuard.java#L64-L66 incomingBranch=None
```java
  64:     private String errorKey(String email, boolean responseStyle) {
  65:         return (responseStyle ? Constants.EMAIL_VERIFY_ERR_COUNT_MMS : Constants.EMAIL_VERIFY_ERR_COUNT_MEMBER) + email;
  66:     }
```

### [15] role=other depth=3 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=L39 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= MAX_ERRORS)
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

### [16] role=other depth=3 class=com.shy.common.util.RedisUtil sig=incr(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213 incomingBranch=L48 if (cached == null || !String.valueOf(cached).equals(code))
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

### [17] role=other depth=3 class=com.shy.common.util.RedisUtil sig=expire(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L33-L51 incomingBranch=L48 if (cached == null || !String.valueOf(cached).equals(code))
```java
  33:     /**
  34:      * 指定缓存失效时间
  35:      *
  36:      * @param key  键
  37:      * @param time 时间(秒)
  38:      * @return
  39:      */
  40:     public boolean expire(String key, long time) {
  41:         try {
  42:             if (time > 0) {
  43:                 redisTemplate.expire(key, time, TimeUnit.SECONDS);
  44:             }
  45:             return true;
  46:         } catch (Exception e) {
  47:             return false;
  48:         } finally {
  49:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
  50:         }
  51:     }
```

### [18] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=findByEmail(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L139-L144 incomingBranch=None
```java
 139:     @Override
 140:     public List<XhyUser> findByEmail(Integer shId, String email) {
 141:         ZPExample example = new ZPExample(XhyUser.class);
 142:         example.or().andEqualTo("shId", shId).andEqualTo("email", email).andEqualTo("deleted", 0);
 143:         return userMapper.selectByExample(example);
 144:     }
```

### [19] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L627-L631 incomingBranch=None
```java
 627:     @Override
 628:     public void setMemberInfos(XhyUser user) {
 629:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
 630:         memberUserQueryService.setMemberInfos(user);
 631:     }
```

### [20] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=component depth=3 class=com.shy.db.service.support.UserPoolFormSupport sig=initUserPassword(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L332-L349 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=3 class=com.shy.db.service.support.UserPoolFormSupport sig=createUserPoolAnswerForMobile(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L68-L80 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.db.service.impl.UserWriteServiceImpl sig=bindUserCompany(com.shy.db.entity.XhyUser,java.lang.Boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L575-L578 incomingBranch=None
```java
 575:     private void bindUserCompany(XhyUser user, Boolean authStatus) {
 576:         applyCompanyId(user, resolveCompanyId(user.getShId(), user.getCompanyName()), authStatus);
 577:         userMapper.updateByPrimaryKeySelective(user);
 578:     }
```

### [24] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
