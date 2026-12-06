# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9e1f87debb2eca2f`
- routeId: `9e1f87debb2eca2f`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/mms/signUp/getSignPayTimer`
- resolvedPath: `/mms/signUp/getSignPayTimer`
- controller: `MmsSignUpController`
- handlerSignature: `com.shy.mms.controller.MmsSignUpController#getSignPayTimer(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java`
- handlerSummary: 获取当前报名支付倒计时
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| requestId | query | java.lang.Long | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L499`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L451`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L499`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L451`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_sign_up_request
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=requestMapper.selectByPrimaryKey(requestId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L48 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(request == null || Boolean.TRUE.equals(request.getDeleted()) || !Objects.equals(request.getShId(),shId) || !Objects.equals(request.getUserId()... | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L499
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(principal == null || principal.getShId() == null,"未找到当前登录协会！") | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445
- #3 | type=com.shy.common.exception.NeedLoginException | via=throw | status=200 | branch=L450 if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) | snippet=new NeedLoginException() | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L451

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=getExpire | snippet=redisUtil.getExpire(Constants.SIGN_REQUEST + requestId) | evidence=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L203
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=getExpire | snippet=redisTemplate.getExpire(key) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L62
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsSignUpController sig=getSignPayTimer(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L199-L204 incomingBranch=None
```java
 199:     @GetMapping("getSignPayTimer")
 200:     @Operation(summary = "获取当前报名支付倒计时")
 201:     public Object getSignPayTimer(@RequestParam Long requestId, @LoginInfo XhyPrincipal principal) {
 202:         requireOwnedRequest(requestId, principal);
 203:         return ResponseUtil.ok(redisUtil.getExpire(Constants.SIGN_REQUEST + requestId));
 204:     }
```

### [2] role=controller depth=1 class=com.shy.mms.controller.MmsSignUpController sig=requireOwnedRequest(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L495-L504 incomingBranch=None
```java
 495:     private XhySignUpRequest requireOwnedRequest(Long requestId, XhyPrincipal principal) {
 496:         Integer shId = requirePrincipalShId(principal);
 497:         Long userId = requirePrincipalUserId(principal);
 498:         XhySignUpRequest request = signUpRequestService.getRequestById(requestId);
 499:         AssertUtils.error(request == null || Boolean.TRUE.equals(request.getDeleted())
 500:                 || !Objects.equals(request.getShId(), shId)
 501:                 || !Objects.equals(request.getUserId(), userId),
 502:                 "未找到当前用户的报名记录！");
 503:         return request;
 504:     }
```

### [3] role=other depth=1 class=com.shy.common.util.RedisUtil sig=getExpire(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L53-L66 incomingBranch=None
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

### [4] role=controller depth=2 class=com.shy.mms.controller.MmsSignUpController sig=requirePrincipalShId(com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L444-L447 incomingBranch=None
```java
 444:     private Integer requirePrincipalShId(XhyPrincipal principal) {
 445:         AssertUtils.error(principal == null || principal.getShId() == null, "未找到当前登录协会！");
 446:         return principal.getShId();
 447:     }
```

### [5] role=controller depth=2 class=com.shy.mms.controller.MmsSignUpController sig=requirePrincipalUserId(com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L449-L454 incomingBranch=None
```java
 449:     private Long requirePrincipalUserId(XhyPrincipal principal) {
 450:         if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) {
 451:             throw new NeedLoginException();
 452:         }
 453:         return principal.getUserId();
 454:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=getRequestById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545 incomingBranch=None
```java
 541:     @Override
 542:     public XhySignUpRequest getRequestById(Long requestId) {
 543:         // 查询实现下沉到 SignUpRequestQuerySupport（对外签名不变）
 544:         return signUpRequestQuerySupport.getRequestById(requestId);
 545:     }
```

### [7] role=component depth=3 class=com.shy.db.service.support.SignUpRequestQuerySupport sig=getRequestById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L44-L49 incomingBranch=None
```java
  44:     /**
  45:      * 按 id 取报名申请（搬自 SignUpRequestServiceImpl#getRequestById）
  46:      */
  47:     public XhySignUpRequest getRequestById(Long requestId) {
  48:         return requestMapper.selectByPrimaryKey(requestId);
  49:     }
```
