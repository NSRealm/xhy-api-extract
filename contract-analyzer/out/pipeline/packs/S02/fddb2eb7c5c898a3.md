# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fddb2eb7c5c898a3`
- routeId: `fddb2eb7c5c898a3`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/qr/qrStatus/{ticket}`
- resolvedPath: `/qr/qrStatus/{ticket}`
- controller: `AdminQrController`
- handlerSignature: `com.shy.qr.controller.AdminQrController#qrStatus(java.lang.String,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/qr/controller/AdminQrController.java`
- handlerSummary: 
- handlerDoc: 轮询用户扫码状态（旧 console）：无 pollSecret，保留旧消费语义。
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
| ticket | path | java.lang.String | True |  |  |
| anti | queryOrForm | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（9 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L349`、`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L354`、`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L360`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_admin_role, xhy_admin_user_role, xhy_company, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber, zp_chamber_branch, zp_job, zp_login
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | branch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.getById(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L49 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L123-134
- #4 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=userMapper.getById(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L49 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L123-134
- #5 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.getById4Principal(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37
- #6 | kind=read | sqlOp=SELECT | table=xhy_user | operation=loginMapper.getById4Principal(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37
- #7 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=loginMapper.getById4Principal(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=loginMapper.getById4Principal(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L52 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/ZpLoginMapper.xml#L29-37
- #9 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.getById(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L55 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L233-241
- #10 | kind=read | sqlOp=SELECT | table=xhy_member | operation=companyMapper.getById(id) | branch=L44 switch (principalType) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L55 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L233-241
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #12 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | branch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L63 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByPrimaryKey(id) | branch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L296 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #15 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #16 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_admin_role | operation=adminRoleMapper.selectByExample(example) | branch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminRoleQueryServiceImpl.java#L37 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(id) | branch=L269 if (normalizedBranchId > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L348 if (uId == null || actionIdObj == null) | snippet=new BizException(456,"二维码已过期！") | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L349
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L353 if (Long.parseLong(uId.toString()) == 0L) | snippet=new BizException(554,String.valueOf(ttl)) | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L354
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L359 if (!redisUtil.tryLock(lockKey,60000)) | snippet=new BizException(456,"二维码已过期，请重新获取！") | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L360
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L363 if (currentUserId == null || Long.parseLong(currentUserId.toString()) != userId) | snippet=new BizException(456,"二维码已过期！！") | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L365
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L371 if (user == null) | snippet=new BizException(466,"用户不存在！") | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L372
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L375 if (chamber == null) | snippet=new BizException(456,"未找到协会信息！") | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L376
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L379 if (DateUtil.offsetDay(chamber.getExpireTime(),0).before(new Date())) | snippet=new ValidateException("无法登录，抱歉您的产品已停用！") | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L380
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L385 if (admin == null) | snippet=new BizException(567,"当前账号非管理员，无法登陆！") | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L386
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L40 if (CommonUtil.isBlank(anti) || anti.length() < ANTI_MIN_LENGTH) | snippet=new ValidateException("非法请求-1！") | ev=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L41
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L47 if (antiPlain == null) | snippet=new ValidateException("非法请求-2！") | ev=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L48
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L54 if (CommonUtil.isBlank(clientId) || clientId.length() != 32) | snippet=new ValidateException("非法请求-3！") | ev=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L55
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L59 if (!CommonUtil.isNumeric(timestampStr) || timestampStr.length() != 13) | snippet=new ValidateException("非法请求-4！") | ev=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L60
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L65 if (qrRect.length != 4) | snippet=new ValidateException("非法请求-6！") | ev=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L66
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L70 if (mousePos.length != 2) | snippet=new ValidateException("非法请求-7！") | ev=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L71
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L81 if (Long.parseLong(timestampStr) <= Long.parseLong(lastTimeStr)) | snippet=new ValidateException("非法请求-5！") | ev=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L82
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L51 else !(antiInfos.length >= 5) | snippet=new ValidateException("非法请求！-8") | ev=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L88
- #17 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L255 if (principal == null) | snippet=new BizException(466,"管理员信息异常！") | ev=xhy-api/src/main/java/com/shy/login/service/AdminLoginService.java#L256
- #18 | type=org.springframework.security.authentication.AuthenticationCredentialsNotFoundException | via=throw | status=200 | branch=L57 if (principal == null) | snippet=new AuthenticationCredentialsNotFoundException("用户不存在,id:" + id) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L58

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.XhyPrincipalService | method=getPrincipal(java.lang.Long,com.shy.common.auth.entity.PrincipalType) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyPrincipalService.java#L41

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=hget | snippet=redisUtil.hget(ticket,"userId") | evidence=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L346
- ev#2 owner=com.shy.common.util.RedisUtil | method=hget | snippet=redisUtil.hget(ticket,"actionId") | evidence=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L347
- ev#3 owner=com.shy.common.util.RedisUtil | method=getExpire | snippet=redisUtil.getExpire(ticket) | evidence=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L352
- ev#4 owner=com.shy.common.util.RedisUtil | method=tryLock | snippet=redisUtil.tryLock(lockKey,60000) | evidence=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L359
- ev#5 owner=com.shy.common.util.RedisUtil | method=hget | snippet=redisUtil.hget(ticket,"userId") | evidence=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L362
- ev#6 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(lockKey) | branch=L363 if (currentUserId == null || Long.parseLong(currentUserId.toString()) != userId) | evidence=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L364
- ev#7 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(ticket) | evidence=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L367
- ev#8 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(redisKey) | branch=L51 if (antiInfos.length >= 5) | evidence=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L75
- ev#9 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(redisKey,timestampStr,TEN_MINUTE_SECONDS) | branch=L76 if (lastTimeStr == null) | evidence=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L78
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForHash | snippet=redisTemplate.opsForHash() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L227
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229
- ev#13 owner=org.springframework.data.redis.core.RedisTemplate | method=getExpire | snippet=redisTemplate.getExpire(key) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L62
- ev#14 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64
- ev#15 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64
- ev#16 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637
- ev#17 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#18 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#19 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#20 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#21 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L363 if (currentUserId == null || Long.parseLong(currentUserId.toString()) != userId) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#22 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L363 if (currentUserId == null || Long.parseLong(currentUserId.toString()) != userId) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#23 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L51 if (antiInfos.length >= 5) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#24 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L51 if (antiInfos.length >= 5) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#25 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L51 if (antiInfos.length >= 5) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#26 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#27 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#28 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L76 if (lastTimeStr == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#29 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L76 if (lastTimeStr == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#30 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#31 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#32 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=50 | reason=LLM 源码切片仅保留前 24/50 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 13 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.qr.controller.AdminQrController sig=qrStatus(java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/qr/controller/AdminQrController.java#L46-L52 incomingBranch=None
```java
  46:     /**
  47:      * 轮询用户扫码状态（旧 console）：无 pollSecret，保留旧消费语义。
  48:      */
  49:     @PostMapping("qr/qrStatus/{ticket}")
  50:     public Object qrStatus(@PathVariable String ticket, @RequestParam String anti) {
  51:         return ResponseUtil.ok(qrLoginService.statusLegacy(ticket, anti));
  52:     }
```

### [2] role=service depth=1 class=com.shy.qr.service.QrLoginService sig=statusLegacy(java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L341-L399 incomingBranch=None
```java
 341:     /**
 342:      * 旧 /qr/qrStatus：无 pollSecret，保留 loginLock 与先删后校验。
 343:      */
 344:     public Map<String, Object> statusLegacy(String ticket, String anti) {
 345:         AntiUtil.checkAnti(anti, redisUtil);
 346:         Object uId = redisUtil.hget(ticket, "userId");
 347:         Object actionIdObj = redisUtil.hget(ticket, "actionId");
 348:         if (uId == null || actionIdObj == null) {
 349:             throw new BizException(456, "二维码已过期！");
 350:         }
 351:         int actionId = Integer.parseInt(actionIdObj.toString());
 352:         long ttl = redisUtil.getExpire(ticket);
 353:         if (Long.parseLong(uId.toString()) == 0L) {
 354:             throw new BizException(554, String.valueOf(ttl));
 355:         }
 356: 
 357:         long userId = Long.parseLong(uId.toString());
 358:         String lockKey = "loginLock:" + ticket;
 359:         if (!redisUtil.tryLock(lockKey, 60000)) {
 360:             throw new BizException(456, "二维码已过期，请重新获取！");
 361:         }
 362:         Object currentUserId = redisUtil.hget(ticket, "userId");
 363:         if (currentUserId == null || Long.parseLong(currentUserId.toString()) != userId) {
 364:             redisUtil.del(lockKey);
 365:             throw new BizException(456, "二维码已过期！！");
 366:         }
 367:         redisUtil.del(ticket);
 368: 
 369:         Map<String, Object> res = new HashMap<>(4);
 370:         XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
 371:         if (user == null) {
 372:             throw new BizException(466, "用户不存在！");
 373:         }
 374:         TkChamber chamber = chamberService.findById(user.getShId());
 375:         if (chamber == null) {
 376:             throw new BizException(456, "未找到协会信息！");
 377:         }
 378:         chamber.setSecret(null);
 379:         if (DateUtil.offsetDay(chamber.getExpireTime(), 0).before(new Date())) {
 380:             throw new ValidateException("无法登录，抱歉您的产品已停用！");
 381:         }
 382: 
 383:         if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) {
 384:             XhyAdmin admin = adminService.getByUserId(userId);
 385:             if (admin == null) {
 386:                 throw new BizException(567, "当前账号非管理员，无法登陆！");
 387:             }
 388:             AdminIdentityVo currentIdentity = adminLoginService.applyDefaultAdminIdentity(res, admin, chamber.getId());
 389:             adminLoginService.putBranchName(res, currentIdentity);
 390:         } else {
 391:             memberUserService.disposeJobNameForWxUserInfo(user);
 392:             AccessToken accessToken = tokenGenerator.getToken(user.getId(), PrincipalType.USER);
 393:             res.put("token", accessToken.getTokenValue());
 394:             res.put("admin", user);
 395:         }
 396:         res.put("chamberInfo", chamber);
 397:         res.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()));
 398:         return res;
 399:     }
```

### [3] role=other depth=2 class=com.shy.qr.util.AntiUtil sig=checkAnti(java.lang.String,com.shy.common.util.RedisUtil) file=xhy-api/src/main/java/com/shy/qr/util/AntiUtil.java#L26-L90 incomingBranch=None
```java
  26:     /**
  27:      * anti格式:
  28:      * url,clientId,timestamp,qrRect,mousePos
  29:      * url:当前页面地址+参数t=当前时间戳
  30:      * clientId:客户端标识
  31:      * timestamp:客户端当前时间戳
  32:      * qrRect:二维码四维,格式t_l_w_h (top,left,width,height)
  33:      * mousePos:当前鼠标位置,格式x_y
  34:      *
  35:      * @param anti      anti
  36:      * @param redisUtil redisUtil
  37:      * @return boolean
  38:      */
  39:     public static AntiResult checkAnti(String anti, RedisUtil redisUtil) {
  40:         if (CommonUtil.isBlank(anti) || anti.length() < ANTI_MIN_LENGTH) {
  41:             throw new ValidateException("非法请求-1！");
  42:         }
  43:         String antiPlain = DesUtils4Mnp.decrypt(anti);
  44: //		logger.info("解密anti明文：{}", antiPlain);
  45: 
  46:         //解密失败
  47:         if (antiPlain == null) {
  48:             throw new ValidateException("非法请求-2！");
  49:         }
  50:         String[] antiInfos = antiPlain.split(SPLIT_CHAR);
  51:         if (antiInfos.length >= 5) {
  52:             //检查最后一个参数
  53:             String clientId = antiInfos[1];
  54:             if (CommonUtil.isBlank(clientId) || clientId.length() != 32) {
  55:                 throw new ValidateException("非法请求-3！");
  56:             }
  57:             String timestampStr = antiInfos[2];
  58:             //时间戳必须是13位长度的数字
  59:             if (!CommonUtil.isNumeric(timestampStr) || timestampStr.length() != 13) {
  60:                 throw new ValidateException("非法请求-4！");
  61:             }
  62: 
  63:             String[] qrRect = antiInfos[3].split("_");
  64:             //二维码四维4围tlwh(top,left,width,height)
  65:             if (qrRect.length != 4) {
  66:                 throw new ValidateException("非法请求-6！");
  67:             }
  68:             //当前鼠标的坐标
  69:             String[] mousePos = antiInfos[4].split("_");
  70:             if (mousePos.length != 2) {
  71:                 throw new ValidateException("非法请求-7！");
  72:             }
  73: 
  74:             String redisKey = LAST_ANTI_TIME_KEY_PREFIX + ":" + clientId;
  75:             String lastTimeStr = (String) redisUtil.get(redisKey);
  76:             if (lastTimeStr == null) {
  77:                 //保存用户最后使用的时间戳,后续只能增加不能减少
  78:                 redisUtil.set(redisKey, timestampStr, TEN_MINUTE_SECONDS);
  79:             } else{
  80:                 //说明已使用过的时间戳
  81:                 if (Long.parseLong(timestampStr) <= Long.parseLong(lastTimeStr)) {
  82:                     throw new ValidateException("非法请求-5！");
  83:                 }
  84:             }
  85: 
  86:             return new AntiResult(false, 0);
  87:         } else {
  88:             throw new ValidateException("非法请求！-8");
  89:         }
  90:     }
```

### [4] role=other depth=2 class=com.shy.common.util.RedisUtil sig=hget(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L218-L231 incomingBranch=None
```java
 218:     /**
 219:      * HashGet
 220:      *
 221:      * @param key  键 不能为null
 222:      * @param item 项 不能为null
 223:      * @return 值
 224:      */
 225:     public Object hget(String key, String item) {
 226:         try {
 227:             return redisTemplate.opsForHash().get(key, item);
 228:         } finally {
 229:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 230:         }
 231:     }
```

### [5] role=other depth=2 class=com.shy.common.util.RedisUtil sig=getExpire(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L53-L66 incomingBranch=None
```java
  53:     /**
  54:      * 根据key 获取过期时间
  55:      *
  56:      * @param key 键 不能为null
  57:      * @return 时间(秒) 返回-1代表为永久有效 -2 已过期/不存在
  58:      *
  59:      */
  60:     public long getExpire(String key) {
  61:         try {
  62:             return redisTemplate.getExpire(key);
  63:         } finally {
  64:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
  65:         }
  66:     }
```

### [6] role=other depth=2 class=com.shy.common.util.RedisUtil sig=tryLock(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643 incomingBranch=None
```java
 628:     /**
 629:      * 将键值对设定一个指定的时间timeout.
 630:      *
 631:      * @param key
 632:      * @param timeout 键值对缓存的时间，单位是毫秒
 633:      * @return 设置成功返回true，否则返回false
 634:      */
 635:     public boolean tryLock(String key, long timeout) {
 636:         try {
 637:             return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, 1, timeout, TimeUnit.MILLISECONDS));
 638:         }catch (Exception e){
 639:             return false;
 640:         }finally {
 641:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 642:         }
 643:     }
```

### [7] role=other depth=2 class=com.shy.common.util.RedisUtil sig=del(java.lang.String[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104 incomingBranch=L363 if (currentUserId == null || Long.parseLong(currentUserId.toString()) != userId)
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

### [8] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L132-L136 incomingBranch=None
```java
 132:     @Override
 133:     public XhyUser getByIdWithMemberInfo(Long userId) {
 134:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
 135:         return memberUserQueryService.getByIdWithMemberInfo(userId);
 136:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.ChamberServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113 incomingBranch=None
```java
 110:     @Override
 111:     public TkChamber findById(Integer shId) {
 112:         return chamberMapper.selectByPrimaryKey(shId);
 113:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.AdminServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76 incomingBranch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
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

### [11] role=service depth=2 class=com.shy.login.service.AdminLoginService sig=applyDefaultAdminIdentity(java.util.Map,com.shy.db.entity.XhyAdmin,java.lang.Integer) file=xhy-api/src/main/java/com/shy/login/service/AdminLoginService.java#L206-L220 incomingBranch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
```java
 206:     /**
 207:      * 控制台默认身份：取身份列表第一个；登录入口把选定协会作为 loginShId 传入。
 208:      */
 209:     public AdminIdentityVo applyDefaultAdminIdentity(Map<String, Object> result, XhyAdmin admin, Integer loginShId) {
 210:         List<AdminIdentityVo> identityList = adminUserRoleService.getAdminIdentities(loginShId, admin);
 211:         if (identityList == null) {
 212:             identityList = new ArrayList<>();
 213:         }
 214:         AdminIdentityVo currentIdentity = identityList.isEmpty() ? new AdminIdentityVo() : identityList.get(0);
 215:         if (currentIdentity.getBranchId() == null) {
 216:             currentIdentity.setBranchId(0);
 217:         }
 218:         applyAdminIdentity(result, admin, identityList, currentIdentity, loginShId);
 219:         return currentIdentity;
 220:     }
```

### [12] role=service depth=2 class=com.shy.login.service.AdminLoginService sig=putBranchName(java.util.Map,com.shy.db.vo.AdminIdentityVo) file=xhy-api/src/main/java/com/shy/login/service/AdminLoginService.java#L280-L286 incomingBranch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
```java
 280:     /**
 281:      * 各入口对 branchName 的写法一致：有分支机构才返回名称。
 282:      */
 283:     public void putBranchName(Map<String, Object> result, AdminIdentityVo currentIdentity) {
 284:         result.put("branchName", currentIdentity != null && currentIdentity.getBranchId() != null
 285:                 && currentIdentity.getBranchId() > 0 ? currentIdentity.getBranchName() : null);
 286:     }
```

### [13] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=disposeJobNameForWxUserInfo(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1830-L1852 incomingBranch=L383 else !(actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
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

### [14] role=component depth=2 class=com.shy.db.util.TokenGenerator sig=getToken(java.lang.Long,com.shy.common.auth.entity.PrincipalType) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/TokenGenerator.java#L30-L36 incomingBranch=L383 else !(actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=other depth=2 class=com.shy.common.util.AESUtil sig=aesEncrypt(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L89-L97 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=component depth=3 class=com.shy.qr.util.DesUtils4Mnp sig=decrypt(java.lang.String) file=xhy-api/src/main/java/com/shy/qr/util/DesUtils4Mnp.java#L85-L102 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=other depth=3 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L51 if (antiInfos.length >= 5)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=other depth=3 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=L76 if (lastTimeStr == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.AdminServiceImpl sig=applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118 incomingBranch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [22] role=service depth=3 class=com.shy.db.service.impl.AdminUserRoleServiceImpl sig=getAdminIdentities(java.lang.Integer,com.shy.db.entity.XhyAdmin) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L239-L259 incomingBranch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.login.service.AdminLoginService sig=applyAdminIdentity(java.util.Map,com.shy.db.entity.XhyAdmin,java.util.List,com.shy.db.vo.AdminIdentityVo,java.lang.Integer) file=xhy-api/src/main/java/com/shy/login/service/AdminLoginService.java#L235-L278 incomingBranch=L383 if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58 incomingBranch=L383 else !(actionId == QrActionEnum.CONSOLE_LOGIN.getActionId())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
