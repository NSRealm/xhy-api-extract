# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::1f34d4bddbf8b5b9`
- routeId: `1f34d4bddbf8b5b9`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/qr/checkCode`
- resolvedPath: `/qr/checkCode`
- controller: `WxQrController`
- handlerSignature: `com.shy.qr.controller.WxQrController#checkCode(java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/qr/controller/WxQrController.java`
- handlerSummary: 
- handlerDoc: 校验二维码并返回 actionId（旧小程序扫普通二维码时调用）。
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| code | query | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: （空）

### dbOps（数据库读写操作）
（无数据库操作）

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L174 if (!code.startsWith(qrDomain)) | snippet=new BizException(456,"二维码不合法！") | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L175
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L179 if (actionId == null) | snippet=new BizException(456,"二维码已过期！") | ev=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L180

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=hget | snippet=redisUtil.hget(ticket,"actionId") | evidence=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L178
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForHash | snippet=redisTemplate.opsForHash() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L227
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229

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
- 0, 443

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.qr.controller.WxQrController sig=checkCode(java.lang.String) file=xhy-api/src/main/java/com/shy/qr/controller/WxQrController.java#L22-L28 incomingBranch=None
```java
  22:     /**
  23:      * 校验二维码并返回 actionId（旧小程序扫普通二维码时调用）。
  24:      */
  25:     @GetMapping("qr/checkCode")
  26:     public Object checkCode(@RequestParam String code) {
  27:         return ResponseUtil.ok(qrLoginService.checkCode(code));
  28:     }
```

### [2] role=service depth=1 class=com.shy.qr.service.QrLoginService sig=checkCode(java.lang.String) file=xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L170-L183 incomingBranch=None
```java
 170:     /**
 171:      * 旧 /qr/checkCode：校验二维码域名前缀并返回 actionId。
 172:      */
 173:     public Integer checkCode(String code) {
 174:         if (!code.startsWith(qrDomain)) {
 175:             throw new BizException(456, "二维码不合法！");
 176:         }
 177:         String ticket = code.replace(qrDomain, "");
 178:         Object actionId = redisUtil.hget(ticket, "actionId");
 179:         if (actionId == null) {
 180:             throw new BizException(456, "二维码已过期！");
 181:         }
 182:         return Integer.valueOf(actionId.toString());
 183:     }
```

### [3] role=other depth=2 class=com.shy.common.util.RedisUtil sig=hget(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L218-L231 incomingBranch=None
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
