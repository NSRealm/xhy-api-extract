# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2ffbe76ec5f5cab5`
- routeId: `2ffbe76ec5f5cab5`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/qr/loginByCode`
- resolvedPath: `/qr/loginByCode`
- controller: `MmsQrController`
- handlerSignature: `com.shy.qr.controller.MmsQrController#loginByCode(java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,javax.servlet.http.HttpServletRequest)`
- handlerFile: `xhy-api/src/main/java/com/shy/qr/controller/MmsQrController.java`
- handlerSummary: mms验证码登录
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| verifyCode | queryOrForm | java.lang.String | True |  |  |
| mobile | queryOrForm | java.lang.String | True |  |  |
| tcTicket | queryOrForm | java.lang.String | False |  |  |
| tcRandStr | queryOrForm | java.lang.String | False |  |  |
| request | framework | javax.servlet.http.HttpServletRequest | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_company, xhy_global_config, xhy_global_form_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber, zp_chamber_branch, zp_job, zp_login
- tablesWritten: xhy_form_answer, xhy_user

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.insertSelective(user) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #5 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #7 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.getById(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L49 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L123-134
- #9 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=userMapper.getById(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L49 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L123-134
- #10 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.getById4Principal(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=loginMapper.getById4Principal(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37
- #12 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=loginMapper.getById4Principal(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37
- #13 | kind=read | sqlOp=SELECT | table=xhy_member | operation=loginMapper.getById4Principal(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37
- #14 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.getById(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L55 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L233-241
- #15 | kind=read | sqlOp=SELECT | table=xhy_member | operation=companyMapper.getById(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L55 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L233-241
- #16 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByPrimaryKey(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L296 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #22 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L120 if (user == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (redisUtil.get(lockKey) != null) | snippet=new BizException(scene.getLockedCode(),scene.getLockedMsg()) | ev=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L38
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L43 if (cached == null && !scene.isExpiredAsWrong()) | snippet=new BizException(scene.getExpiredCode(),scene.getExpiredMsg()) | ev=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L44
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock()) | snippet=new BizException(scene.getCountLockCode(),scene.getCountLockMsg()) | ev=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L54
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L57 if (cached == null || !String.valueOf(cached).equals(code)) | snippet=new BizException(scene.getWrongCode(),scene.getWrongMsg()) | ev=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L60
- #5 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #6 | type=org.springframework.security.authentication.AuthenticationCredentialsNotFoundException | via=throw | status=200 | branch=L57 if (principal == null) | snippet=new AuthenticationCredentialsNotFoundException("用户不存在,id:" + id) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L58

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.qr.controller.MmsQrController | method=loginByCode(java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,javax.servlet.http.HttpServletRequest) | evidence=xhy-api/src/main/java/com/shy/qr/controller/MmsQrController.java#L111
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=createUserByAuthMobile(java.lang.Integer,java.lang.String) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L243
- tx#3 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.XhyPrincipalService | method=getPrincipal(java.lang.Long,com.shy.common.auth.entity.PrincipalType) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L41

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

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=48 | reason=LLM 源码切片仅保留前 24/48 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_user ← operation=userMapper.insertSelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252；branch=L120 if (user == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348；branch=L120 if (user == null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L120 if (user == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 21 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.qr.controller.MmsQrController sig=loginByCode(java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,javax.servlet.http.HttpServletRequest) file=xhy-api/src/main/java/com/shy/qr/controller/MmsQrController.java#L109-L131 incomingBranch=None
```java
 109:     @PostMapping("/loginByCode")
 110:     @Operation(summary = "mms验证码登录")
 111:     @DataSource(DataSourceType.WRITE)
 112:     public Object loginByCode(@RequestParam Integer shId, @RequestParam String verifyCode, @RequestParam String mobile,
 113:                               String tcTicket, String tcRandStr, HttpServletRequest request) {
 114: //        describeCaptchaResult.checkSlid(tcTicket, tcRandStr, request, 3);
 115:         loginGuardService.verifySms(SmsCodeScene.MMS_LOGIN, mobile, verifyCode);
 116:         // 保持原行为：验证通过后、查/建用户前消费验证码
 117:         loginGuardService.clearSms(SmsCodeScene.MMS_LOGIN, mobile);
 118: 
 119:         XhyUser user = MemberUserService.getOneByMobile(shId, mobile);
 120:         if (user == null) {
 121:             // 不存在就用这个手机号创建一个用户登录mms
 122:             user = userService.createUserByAuthMobile(shId, mobile);
 123:             memberUserService.setMemberInfos(user);
 124:         }
 125: 
 126:         Map<String, Object> res = new HashMap<>();
 127:         TkChamber chamber = chamberService.findById(shId);
 128:         memberLoginResponseService.putUserLogin(res, user, chamber);
 129: 
 130:         return ResponseUtil.ok(res);
 131:     }
```

### [2] role=service depth=1 class=com.shy.login.service.LoginGuardService sig=verifySms(com.shy.login.service.SmsCodeScene,java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L31-L62 incomingBranch=None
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

### [3] role=service depth=1 class=com.shy.login.service.LoginGuardService sig=clearSms(com.shy.login.service.SmsCodeScene,java.lang.String) file=xhy-api/src/main/java/com/shy/login/service/LoginGuardService.java#L64-L68 incomingBranch=None
```java
  64:     public void clearSms(SmsCodeScene scene, String target) {
  65:         redisUtil.del(scene.getLockKeyPrefix() + target,
  66:                 scene.getCodeKeyPrefix() + target,
  67:                 scene.getErrorKeyPrefix() + target);
  68:     }
```

### [4] role=service depth=1 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getOneByMobile(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L162-L169 incomingBranch=None
```java
 162:     @Override
 163:     public XhyUser getOneByMobile(Integer shId, String mobile) {
 164:         XhyUser user = userQueryService.getOneByMobileWithoutMemberInfo(shId, mobile);
 165:         if (user != null) {
 166:             setMemberInfos(user);
 167:         }
 168:         return user;
 169:     }
```

### [5] role=service depth=1 class=com.shy.db.service.impl.UserServiceImpl sig=createUserByAuthMobile(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L573-L576 incomingBranch=L120 if (user == null)
```java
 573:     @Override
 574:     public XhyUser createUserByAuthMobile(Integer shId, String phoneNumber) {
 575:         return userWriteService.createUserByAuthMobile(shId, phoneNumber);
 576:     }
```

### [6] role=service depth=1 class=com.shy.db.service.impl.MemberUserServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L627-L631 incomingBranch=L120 if (user == null)
```java
 627:     @Override
 628:     public void setMemberInfos(XhyUser user) {
 629:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
 630:         memberUserQueryService.setMemberInfos(user);
 631:     }
```

### [7] role=service depth=1 class=com.shy.db.service.impl.ChamberServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113 incomingBranch=None
```java
 110:     @Override
 111:     public TkChamber findById(Integer shId) {
 112:         return chamberMapper.selectByPrimaryKey(shId);
 113:     }
```

### [8] role=service depth=1 class=com.shy.login.service.MemberLoginResponseService sig=putUserLogin(java.util.Map,com.shy.db.entity.XhyUser,com.shy.db.entity.TkChamber) file=xhy-api/src/main/java/com/shy/login/service/MemberLoginResponseService.java#L28-L38 incomingBranch=None
```java
  28:     /**
  29:      * 会员登录：USER token + 协会 + 用户 + z-token。
  30:      */
  31:     public void putUserLogin(Map<String, Object> result, XhyUser user, TkChamber chamber) {
  32:         memberUserService.disposeJobNameForWxUserInfo(user);
  33:         AccessToken token = tokenGenerator.getToken(user.getId(), PrincipalType.USER);
  34:         result.put("token", token.getTokenValue());
  35:         result.put("chamber", chamber);
  36:         result.put("users", user);
  37:         result.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()));
  38:     }
```

### [9] role=other depth=2 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=None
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

### [10] role=other depth=2 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=L49 if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock())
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

### [11] role=other depth=2 class=com.shy.common.util.RedisUtil sig=del(java.lang.String[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104 incomingBranch=L51 if (scene.isDeleteErrorOnLock())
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

### [12] role=other depth=2 class=com.shy.common.util.RedisUtil sig=incr(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213 incomingBranch=L57 if (cached == null || !String.valueOf(cached).equals(code))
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

### [13] role=other depth=2 class=com.shy.common.util.RedisUtil sig=expire(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L33-L51 incomingBranch=L57 if (cached == null || !String.valueOf(cached).equals(code))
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

### [14] role=service depth=2 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getOneByMobileWithoutMemberInfo(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L111-L119 incomingBranch=None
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

### [15] role=service depth=2 class=com.shy.db.service.impl.UserWriteServiceImpl sig=createUserByAuthMobile(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L242-L257 incomingBranch=L120 if (user == null)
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

### [16] role=service depth=2 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91 incomingBranch=L120 if (user == null)
```java
  61:     @Override
  62:     public void setMemberInfos(XhyUser user) {
  63:         if (user == null) {
  64:             return;
  65:         }
  66:         //获取用户所有关联的会员信息
  67:         List<XhyMember> memberList = getMemberInfoByUserId(user.getId(), null);
  68:         memberList = new ArrayList<>(memberList.stream()
  69:                 .collect(Collectors.toMap(XhyMember::getId, e -> e, (o1, o2) -> o1))
  70:                 .values());
  71:         user.setMemberInfos(memberList);
  72:         List<XhyMemberOffer> offerList = memberOfferQuerySupport.getByUserId(user.getShId(), user.getId());
  73:         // 补「分支名+职务」：jobName 是 @Transient，不补前端会显示 null
  74:         memberOfferJobNameSupport.fillJobName(offerList);
  75:         user.setOffers(offerList);
  76: 
  77:         if (!memberList.isEmpty()) {
  78:             XhyMember member = memberQueryService.getNotExpiredMemberId(memberList);
  79:             if (member != null) {
  80:                 user.setMemberId(member.getId());
  81:                 user.setJobName(member.getJobName());
  82:                 user.setUserType(member.getUserType());
  83:             } else {
  84:                 user.setMemberId(0L);
  85:                 user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
  86:             }
  87:         } else {
  88:             user.setMemberId(0L);
  89:             user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
  90:         }
  91:     }
```

### [17] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=disposeJobNameForWxUserInfo(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1830-L1852 incomingBranch=None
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

### [18] role=component depth=2 class=com.shy.db.util.TokenGenerator sig=getToken(java.lang.Long,com.shy.common.auth.entity.PrincipalType) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/TokenGenerator.java#L30-L36 incomingBranch=None
```java
  30:     /**
  31:      * 登录后换取token
  32:      */
  33:     public AccessToken getToken(Long id, PrincipalType type) {
  34:         XhyPrincipal principal = principalService.getPrincipal(id, type);
  35:         return genAccessToken(principal);
  36:     }
```

### [19] role=other depth=2 class=com.shy.common.util.AESUtil sig=aesEncrypt(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L89-L97 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=3 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174 incomingBranch=L186 else !(time > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L120 if (user == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=3 class=com.shy.db.service.support.UserPoolFormSupport sig=initUserPassword(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L332-L349 incomingBranch=L120 if (user == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=3 class=com.shy.db.service.support.UserPoolFormSupport sig=createUserPoolAnswerForMobile(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L68-L80 incomingBranch=L120 if (user == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132 incomingBranch=L120 if (user == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
