# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::41aefae648cf17ae`
- routeId: `41aefae648cf17ae`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/activity_user/draw`
- resolvedPath: `/mms/activity_user/draw`
- controller: `MmsActivityUserController`
- handlerSignature: `com.shy.mms.controller.MmsActivityUserController#draw(java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsActivityUserController.java`
- handlerSummary: 
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [masking.desensitization-data] 响应数据脱敏拦截器与 Jackson 字段脱敏；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L45`、`xhy-common/src/main/java/com/shy/common/interceptor/DesensitizationContextInterceptor.java#L20-L58`、`xhy-common/src/main/java/com/shy/common/annotation/DesensitizationData.java#L16-L25`、`xhy-common/src/main/java/com/shy/common/annotation/Desensitization.java#L18-L25`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| signUserId | queryOrForm | java.lang.Long | True |  |  |
| requestUser | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（5 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2214`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2218`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2221`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2214`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2218`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2221`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_sign_up_user
- tablesWritten: xhy_sign_up_user

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByPrimaryKey(signUserId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2212 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getRegistrationNum(signUpUser.getShId(),signUpUser.getSuId()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2226 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L926-933
- #3 | kind=write | sqlOp=DML | table=xhy_sign_up_user | operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2256 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2213 if (signUpUser == null) | snippet=new ValidateException("参数错误-938") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2214
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2217 if (requestUser == null || !Objects.equals(signUpUser.getUserId(),requestUser)) | snippet=new ValidateException("无权操作他人的报名记录！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2218
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2220 if (signUpUser.getDrawNo() > 0) | snippet=new ValidateException("您已抽签，请勿重复操作！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2221
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2227 if (redisUtil.sGetSetSize(key) >= registrationCount) | snippet=new ValidateException("抽签号已用完！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2228
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2242 if (randomTimes++ > maxDrawTimes) | snippet=new ValidateException("抽签失败，请稍后重试！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2243

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=sGetSetSize | snippet=redisUtil.sGetSetSize(key) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2227
- ev#2 owner=com.shy.common.util.RedisUtil | method=getLock | snippet=redisUtil.getLock(Constants.CONTRIBUTE_LOCK + key) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2235
- ev#3 owner=com.shy.common.util.RedisUtil | method=sHasKey | snippet=redisUtil.sHasKey(key,drawNo) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2239
- ev#4 owner=com.shy.common.util.RedisUtil | method=sGetSetSize | snippet=redisUtil.sGetSetSize(key) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2239
- ev#5 owner=com.shy.common.util.RedisUtil | method=sSet | snippet=redisUtil.sSet(key,drawNo) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2247
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForSet | snippet=redisTemplate.opsForSet() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L500
- ev#7 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L504
- ev#8 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L504
- ev#9 owner=org.redisson.api.RedissonClient | method=getLock | snippet=redissonClient.getLock(key) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L651
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForSet | snippet=redisTemplate.opsForSet() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L421
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L425
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L425
- ev#13 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForSet | snippet=redisTemplate.opsForSet() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L437
- ev#14 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L441
- ev#15 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L441

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_up_user ← operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2256

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsActivityUserController sig=draw(java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsActivityUserController.java#L191-L195 incomingBranch=None
```java
 191:     @PostMapping("draw")
 192:     public Object draw(@RequestParam Long signUserId, @RequestUser Long requestUser) {
 193:         Integer drawNo = signUpUserService.draw(signUserId, requestUser);
 194:         return ResponseUtil.ok(drawNo);
 195:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=draw(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L629-L632 incomingBranch=None
```java
 629:     @Override
 630:     public Integer draw(Long signUserId, Long requestUser) {
 631:         return signUpRegistrationService.draw(signUserId, requestUser);
 632:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=draw(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2210-L2259 incomingBranch=None
```java
2210:     @Override
2211:     public Integer draw(Long signUserId, Long requestUser) {
2212:         XhySignUpUser signUpUser = signUpUserMapper.selectByPrimaryKey(signUserId);
2213:         if (signUpUser == null) {
2214:             throw new ValidateException("参数错误-938");
2215:         }
2216:         // 抽签会写入签到状态和抽签号，只能由报名人本人触发；管理员代操作走独立入口
2217:         if (requestUser == null || !Objects.equals(signUpUser.getUserId(), requestUser)) {
2218:             throw new ValidateException("无权操作他人的报名记录！");
2219:         }
2220:         if (signUpUser.getDrawNo() > 0) {
2221:             throw new ValidateException("您已抽签，请勿重复操作！");
2222:         }
2223:         String key = Constants.ACTIVITY_DRAW + signUpUser.getSuId();
2224: 
2225:         //获取报名总人数
2226:         int registrationCount = signUpUserMapper.getRegistrationNum(signUpUser.getShId(), signUpUser.getSuId());
2227:         if (redisUtil.sGetSetSize(key) >= registrationCount) {
2228:             throw new ValidateException("抽签号已用完！");
2229:         }
2230: 
2231:         ThreadLocalRandom random = RandomUtil.getRandom();
2232:         //获取随机抽签号
2233:         int drawNo = random.nextInt(registrationCount) + 1;
2234:         //防止重号
2235:         RLock lock = redisUtil.getLock(Constants.CONTRIBUTE_LOCK + key);
2236:         try {
2237:             lock.lock();
2238:             int randomTimes = 1, maxDrawTimes = registrationCount * registrationCount;
2239:             while (redisUtil.sHasKey(key, drawNo) && redisUtil.sGetSetSize(key) < registrationCount) {
2240:                 drawNo = random.nextInt(registrationCount) + 1;
2241:                 //给一个最大循环次数，防止死循环
2242:                 if (randomTimes++ > maxDrawTimes) {
2243:                     throw new ValidateException("抽签失败，请稍后重试！");
2244:                 }
2245:             }
2246:             //此次抽签号放入redis set
2247:             redisUtil.sSet(key, drawNo);
2248:         } finally {
2249:             lock.unlock();
2250:         }
2251:         //更新数据库
2252:         signUpUser.setDrawNo(drawNo);
2253:         signUpUser.setUpdateTime(new Date());
2254:         signUpUser.setCheckTime(new Date());
2255:         signUpUser.setCheckStatus(1);
2256:         signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
2257: 
2258:         return drawNo;
2259:     }
```

### [4] role=other depth=3 class=com.shy.common.util.RedisUtil sig=sGetSetSize(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L492-L506 incomingBranch=None
```java
 492:     /**
 493:      * 获取set缓存的长度
 494:      *
 495:      * @param key 键
 496:      * @return
 497:      */
 498:     public long sGetSetSize(String key) {
 499:         try {
 500:             return redisTemplate.opsForSet().size(key);
 501:         } catch (Exception e) {
 502:             return 0;
 503:         } finally {
 504:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 505:         }
 506:     }
```

### [5] role=other depth=3 class=com.shy.common.util.RedisUtil sig=getLock(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L645-L652 incomingBranch=None
```java
 645:     /**
 646:      * 获取redis分布式锁
 647:      * @param key
 648:      * @return RLock
 649:      */
 650:     public RLock getLock(String key) {
 651:         return redissonClient.getLock(key);
 652:     }
```

### [6] role=other depth=3 class=com.shy.common.util.RedisUtil sig=sHasKey(java.lang.String,java.lang.Object) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L412-L427 incomingBranch=None
```java
 412:     /**
 413:      * 根据value从一个set中查询,是否存在
 414:      *
 415:      * @param key   键
 416:      * @param value 值
 417:      * @return true 存在 false不存在
 418:      */
 419:     public boolean sHasKey(String key, Object value) {
 420:         try {
 421:             return redisTemplate.opsForSet().isMember(key, value);
 422:         } catch (Exception e) {
 423:             return false;
 424:         } finally {
 425:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 426:         }
 427:     }
```

### [7] role=other depth=3 class=com.shy.common.util.RedisUtil sig=sSet(java.lang.String,java.lang.Object[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L429-L443 incomingBranch=None
```java
 429:     /**
 430:      * 将数据放入set缓存
 431:      *
 432:      * @param key    键
 433:      * @param values 值
 434:      */
 435:     public void sSet(String key, Object... values) {
 436:         try {
 437:             redisTemplate.opsForSet().add(key, values);
 438:         } catch (Exception e) {
 439:             log.error("Redis set 写入失败, key:{}", key, e);
 440:         } finally {
 441:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 442:         }
 443:     }
```
