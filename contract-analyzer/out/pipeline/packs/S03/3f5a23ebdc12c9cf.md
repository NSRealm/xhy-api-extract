# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::3f5a23ebdc12c9cf`
- routeId: `3f5a23ebdc12c9cf`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/minaAdmin/exception/log/save`
- resolvedPath: `/minaAdmin/exception/log/save`
- controller: `MinaAdminExceptionLogController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaAdminExceptionLogController#saveExceptionLog(com.shy.db.entity.XhyExceptionLog)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminExceptionLogController.java`
- handlerSummary: 记录异常日志
- handlerDoc: 记录异常日志 @param exceptionLog  异常日志信息 @return 是否记录成功
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| exceptionLog | body | com.shy.db.entity.XhyExceptionLog | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: xhy_exception_log

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_exception_log | operation=exceptionLogMapper.insertSelective(exceptionLog) | branch=L79 if (traceId.equals(newTraceId)) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L82 | via=InsertSelectiveMapper.insertSelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_exception_log ← operation=exceptionLogMapper.insertSelective(exceptionLog) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L82；branch=L79 if (traceId.equals(newTraceId))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaAdminExceptionLogController sig=saveExceptionLog(com.shy.db.entity.XhyExceptionLog) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminExceptionLogController.java#L33-L46 incomingBranch=None
```java
  33:     /**
  34:      * 记录异常日志
  35:      *
  36:      * @param exceptionLog 异常日志信息
  37:      * @return 是否记录成功
  38:      */
  39:     @PostMapping("/save")
  40:     @Operation(summary = "记录异常日志")
  41:     public ApiResult<Long> saveExceptionLog(@RequestBody @Validated(Valid.Create.class) XhyExceptionLog exceptionLog) {
  42:         if(exceptionLog!=null && StringUtils.isBlank(exceptionLog.getIpAddress())){
  43:             exceptionLog.setIpAddress(IpUtil.getClientIp());
  44:         }
  45:         return ApiResult.ok(exceptionLogService.saveExceptionLog(exceptionLog));
  46:     }
```

### [2] role=other depth=1 class=com.shy.common.util.IpUtil sig=getClientIp() file=xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L18-L34 incomingBranch=L42 if (exceptionLog != null && StringUtils.isBlank(exceptionLog.getIpAddress()))
```java
  18:     /**
  19:      * 获取客户端ip
  20:      * @return
  21:      */
  22:     public static String getClientIp() {
  23:         HttpServletRequest request = RequestContextUtil.getRequest();
  24:         if (request == null) {
  25:             return null;
  26:         }
  27:         String ip = request.getHeader("X-Real-IP");
  28:         //只信任X-Real-IP这个请求头，nginx转发携带的客户端ip地址
  29:         if (StringUtils.isNotBlank(ip)) {
  30:             return ip;
  31:         }
  32:         //没走转发，获取直连的ip
  33:         return request.getRemoteAddr();
  34:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.XhyExceptionLogServiceImpl sig=saveExceptionLog(com.shy.db.entity.XhyExceptionLog) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L70-L92 incomingBranch=None
```java
  70:     @Override
  71:     public Long saveExceptionLog(XhyExceptionLog exceptionLog) {
  72:         if (exceptionLog.getId() == null) {
  73:             exceptionLog.setId(SequenceUtils.getLongSequence());
  74:         }
  75:         Long newTraceId = exceptionLog.getId();
  76: 
  77:         // 检查是否与最近N个异常相同，如果相同则使用旧的traceId，否则使用新的并更新缓存
  78:         Long traceId = checkAndUpdateExceptionCache(exceptionLog, newTraceId);
  79:         if (traceId.equals(newTraceId)) {
  80:             // 异常不在缓存中，保存到数据库
  81:             try {
  82:                 exceptionLogMapper.insertSelective(exceptionLog);
  83:             } catch (Exception e) {
  84:                 log.error("保存异常日志失败", e);
  85:             }
  86:         } else {
  87:             // 找到相同异常，使用旧的traceId，跳过数据库保存
  88:             log.info("异常与最近{}个异常中的某个相同，使用旧的traceId：{}，跳过数据库记录。异常类型：{}",
  89:                     MAX_CACHE_SIZE, traceId, exceptionLog.getExceptionType());
  90:         }
  91:         return traceId;
  92:     }
```

### [4] role=other depth=2 class=com.shy.common.util.RequestContextUtil sig=getRequest() file=xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27 incomingBranch=L42 if (exceptionLog != null && StringUtils.isBlank(exceptionLog.getIpAddress()))
```java
  21:     public static HttpServletRequest getRequest() {
  22:         ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
  23:         if (requestAttributes != null) {
  24:             return requestAttributes.getRequest();
  25:         }
  26:         return null;
  27:     }
```

### [5] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L72 if (exceptionLog.getId() == null)
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.XhyExceptionLogServiceImpl sig=checkAndUpdateExceptionCache(com.shy.db.entity.XhyExceptionLog,java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L100-L133 incomingBranch=None
```java
 100:     /**
 101:      * 检查当前异常是否与最近N个异常中的某个相同，如果不同则更新缓存（原子操作，保证线程安全）
 102:      * 使用专门的锁对象，避免锁定整个实例，减少死锁风险和性能影响
 103:      * @param exceptionLog 当前异常
 104:      * @param newTraceId 新生成的traceId
 105:      * @return 如果找到相同异常返回旧的traceId，否则返回新的traceId
 106:      */
 107:     private Long checkAndUpdateExceptionCache(XhyExceptionLog exceptionLog, Long newTraceId) {
 108:         // 在同步块外构建缓存对象，减少锁持有时间，提升性能
 109:         ExceptionCache currentCache = buildExceptionCache(exceptionLog, newTraceId);
 110: 
 111:         // 使用专门的锁对象，只锁定必要的代码块
 112:         synchronized (exceptionCacheLock) {
 113:             // 检查当前异常是否在最近N个异常中
 114:             for (ExceptionCache cachedException : exceptionCacheList) {
 115:                 if (cachedException.equals(currentCache)) {
 116:                     // 异常相同，返回旧的traceId（跳过保存）
 117:                     return cachedException.getTraceId();
 118:                 }
 119:             }
 120: 
 121:             // 异常不在最近N个中，需要保存
 122:             // 添加到列表末尾
 123:             exceptionCacheList.add(currentCache);
 124: 
 125:             // 如果超过最大缓存数量，移除最旧的（列表头部）
 126:             if (exceptionCacheList.size() > MAX_CACHE_SIZE) {
 127:                 exceptionCacheList.remove(0);
 128:             }
 129: 
 130:             // 返回新的traceId
 131:             return newTraceId;
 132:         }
 133:     }
```

### [7] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L72 if (exceptionLog.getId() == null)
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [8] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.XhyExceptionLogServiceImpl sig=buildExceptionCache(com.shy.db.entity.XhyExceptionLog,java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L135-L159 incomingBranch=None
```java
 135:     /**
 136:      * 构建异常缓存对象
 137:      * @param exceptionLog 异常对象
 138:      * @param traceId traceId
 139:      * @return 异常缓存对象
 140:      */
 141:     private ExceptionCache buildExceptionCache(XhyExceptionLog exceptionLog, Long traceId) {
 142:         String exceptionType = exceptionLog.getExceptionType();
 143:         String message = exceptionLog.getMessage();
 144:         // 只取前5行内容生成hash，避免因为堆栈细节差异导致无法命中缓存
 145:         int messageHash = 0;
 146:         if (message != null) {
 147:             String[] lines = message.split("\\r?\\n");
 148:             StringBuilder sb = new StringBuilder();
 149:             int limit = Math.min(5, lines.length);
 150:             for (int i = 0; i < limit; i++) {
 151:                 if (i > 0) {
 152:                     sb.append('\n');
 153:                 }
 154:                 sb.append(lines[i]);
 155:             }
 156:             messageHash = sb.toString().hashCode();
 157:         }
 158:         return new ExceptionCache(exceptionType, messageHash, exceptionLog.getRequestUrl(), traceId);
 159:     }
```

### [10] role=other depth=3 class=com.shy.db.service.impl.XhyExceptionLogServiceImpl.ExceptionCache sig=equals(com.shy.db.service.impl.XhyExceptionLogServiceImpl.ExceptionCache) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L59-L66 incomingBranch=None
```java
  59:         public boolean equals(ExceptionCache other) {
  60:             if (other == null) {
  61:                 return false;
  62:             }
  63:             return Objects.equals(messageHash, other.messageHash) &&
  64:                     Objects.equals(exceptionType, other.exceptionType) &&
  65:                     Objects.equals(requestUri, other.requestUri);
  66:         }
```
