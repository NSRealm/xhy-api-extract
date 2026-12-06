# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::8079e3b1fcc8fcee`
- routeId: `8079e3b1fcc8fcee`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/mms/sign/qr/status`
- resolvedPath: `/mms/sign/qr/status`
- controller: `MmsSignQrController`
- handlerSignature: `com.shy.mms.controller.MmsSignQrController#status(java.lang.Integer,java.lang.String,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsSignQrController.java`
- handlerSummary: 轮询签名状态
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| ticket | query | java.lang.String | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L217`、`xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L231`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: （空）

### dbOps（数据库读写操作）
（无数据库操作）

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L216 if (StringUtils.isBlank(ticket) || !TICKET_PATTERN.matcher(ticket).matches()) | snippet=new BizException("二维码已过期，请重新生成") | ev=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L217
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L229 if (shId == null || userId == null || !Objects.equals(ticketShId,shId) || !Objects.equals(ownerId,userId...) | snippet=new BizException("该二维码不属于当前账号") | ev=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L231

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(key) | evidence=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L107
- ev#2 owner=com.shy.common.util.RedisUtil | method=getExpire | snippet=redisUtil.getExpire(key) | evidence=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L113
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=hasKey | snippet=redisTemplate.hasKey(key) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#6 owner=com.shy.common.util.RedisUtil | method=hget | snippet=redisUtil.hget(key,field) | evidence=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L269
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=getExpire | snippet=redisTemplate.getExpire(key) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L62
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForHash | snippet=redisTemplate.opsForHash() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L227
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229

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
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsSignQrController sig=status(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSignQrController.java#L33-L37 incomingBranch=None
```java
  33:     @Operation(summary = "轮询签名状态")
  34:     @GetMapping("status")
  35:     public Object status(@RequestParam Integer shId, @RequestParam String ticket, @RequestUser Long userId) {
  36:         return ResponseUtil.ok(signQrService.status(ticket, shId, userId));
  37:     }
```

### [2] role=service depth=1 class=com.shy.signqr.service.impl.SignQrServiceImpl sig=status(java.lang.String,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L104-L115 incomingBranch=None
```java
 104:     @Override
 105:     public Map<String, Object> status(String ticket, Integer shId, Long userId) {
 106:         String key = requireTicketKey(ticket);
 107:         if (!redisUtil.hasKey(key)) {
 108:             return statusResult(SignQrConstants.STATUS_EXPIRED, null, 0);
 109:         }
 110:         assertTicketOwner(key, shId, userId);
 111:         String status = hgetString(key, "status");
 112:         String signUrl = hgetString(key, "signUrl");
 113:         long expire = Math.max(redisUtil.getExpire(key), 0L);
 114:         return statusResult(StringUtils.defaultIfBlank(status, SignQrConstants.STATUS_WAIT), signUrl, expire);
 115:     }
```

### [3] role=service depth=2 class=com.shy.signqr.service.impl.SignQrServiceImpl sig=requireTicketKey(java.lang.String) file=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L215-L220 incomingBranch=None
```java
 215:     private String requireTicketKey(String ticket) {
 216:         if (StringUtils.isBlank(ticket) || !TICKET_PATTERN.matcher(ticket).matches()) {
 217:             throw new BizException("二维码已过期，请重新生成");
 218:         }
 219:         return ticketKey(ticket);
 220:     }
```

### [4] role=other depth=2 class=com.shy.common.util.RedisUtil sig=hasKey(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82 incomingBranch=None
```java
  68:     /**
  69:      * 判断key是否存在
  70:      *
  71:      * @param key 键
  72:      * @return true 存在 false不存在
  73:      */
  74:     public boolean hasKey(String key) {
  75:         try {
  76:             return redisTemplate.hasKey(key);
  77:         } catch (Exception e) {
  78:             return false;
  79:         } finally {
  80:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
  81:         }
  82:     }
```

### [5] role=service depth=2 class=com.shy.signqr.service.impl.SignQrServiceImpl sig=statusResult(java.lang.String,java.lang.String,long) file=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L260-L266 incomingBranch=L107 if (!redisUtil.hasKey(key))
```java
 260:     private Map<String, Object> statusResult(String status, String signUrl, long expireSeconds) {
 261:         Map<String, Object> result = new HashMap<>(4);
 262:         result.put("status", status);
 263:         result.put("signUrl", signUrl);
 264:         result.put("expireSeconds", expireSeconds);
 265:         return result;
 266:     }
```

### [6] role=service depth=2 class=com.shy.signqr.service.impl.SignQrServiceImpl sig=assertTicketOwner(java.lang.String,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L226-L233 incomingBranch=None
```java
 226:     private void assertTicketOwner(String key, Integer shId, Long userId) {
 227:         Integer ticketShId = hgetInt(key, "shId");
 228:         Long ownerId = hgetLong(key, "userId");
 229:         if (shId == null || userId == null || !Objects.equals(ticketShId, shId)
 230:                 || !Objects.equals(ownerId, userId)) {
 231:             throw new BizException("该二维码不属于当前账号");
 232:         }
 233:     }
```

### [7] role=service depth=2 class=com.shy.signqr.service.impl.SignQrServiceImpl sig=hgetString(java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L268-L271 incomingBranch=None
```java
 268:     private String hgetString(String key, String field) {
 269:         Object value = redisUtil.hget(key, field);
 270:         return value == null ? null : value.toString();
 271:     }
```

### [8] role=other depth=2 class=com.shy.common.util.RedisUtil sig=getExpire(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L53-L66 incomingBranch=None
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

### [9] role=service depth=3 class=com.shy.signqr.service.impl.SignQrServiceImpl sig=ticketKey(java.lang.String) file=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L222-L224 incomingBranch=None
```java
 222:     private String ticketKey(String ticket) {
 223:         return SignQrConstants.TICKET_KEY_PREFIX + ticket;
 224:     }
```

### [10] role=service depth=3 class=com.shy.signqr.service.impl.SignQrServiceImpl sig=hgetInt(java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L278-L281 incomingBranch=None
```java
 278:     private Integer hgetInt(String key, String field) {
 279:         String value = hgetString(key, field);
 280:         return StringUtils.isBlank(value) ? null : Integer.valueOf(value);
 281:     }
```

### [11] role=service depth=3 class=com.shy.signqr.service.impl.SignQrServiceImpl sig=hgetLong(java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L273-L276 incomingBranch=None
```java
 273:     private Long hgetLong(String key, String field) {
 274:         String value = hgetString(key, field);
 275:         return StringUtils.isBlank(value) ? null : Long.valueOf(value);
 276:     }
```

### [12] role=other depth=3 class=com.shy.common.util.RedisUtil sig=hget(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L218-L231 incomingBranch=None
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
