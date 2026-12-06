# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a54dd0901aaea1ee`
- routeId: `a54dd0901aaea1ee`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/getMinaSchema`
- resolvedPath: `/mina/wx/getMinaSchema`
- controller: `WxSmsController`
- handlerSignature: `com.shy.wx.controller.WxSmsController#getMinaSchema(java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java`
- handlerSummary: 短链换取小程序scheme码
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | queryOrForm | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 456 | json | application/json |  |
| 2 | return | 200 | 456 | json | application/json |  |
| 3 | return | 200 | 0 | json | application/json |  |
| 4 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L166`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_short_link, zp_chamber
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_short_link | operation=shortLinkMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L31 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(link == null,"未找到短链信息！") | ev=xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L166

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L170 if ("prod".equals(profile)) | evidence=xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L173
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(key,1,60) | branch=L177 if (lc == null) | evidence=xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L178
- ev#3 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,1) | branch=L177 else !(lc == null) | evidence=xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L180
- ev#4 owner=com.shy.common.util.RedisUtil | method=expire | snippet=redisUtil.expire(key,redisUtil.getExpire(key)) | branch=L177 else !(lc == null) | evidence=xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L181
- ev#5 owner=com.shy.common.util.RedisUtil | method=getExpire | snippet=redisUtil.getExpire(key) | branch=L177 else !(lc == null) | evidence=xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L181
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L170 if ("prod".equals(profile)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#7 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L170 if ("prod".equals(profile)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#8 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L170 if ("prod".equals(profile)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#9 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#10 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L177 if (lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L177 if (lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#13 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L177 else !(lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#14 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L177 else !(lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#15 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L177 else !(lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#16 owner=org.springframework.data.redis.core.RedisTemplate | method=expire | snippet=redisTemplate.expire(key,time,TimeUnit.SECONDS) | branch=L42 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L43
- ev#17 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L177 else !(lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L49
- ev#18 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L177 else !(lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L49
- ev#19 owner=org.springframework.data.redis.core.RedisTemplate | method=getExpire | snippet=redisTemplate.getExpire(key) | branch=L177 else !(lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L62
- ev#20 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L177 else !(lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64
- ev#21 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L177 else !(lc == null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64
- ev#22 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#23 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#24 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#25 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#26 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78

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
- 0, 443, 447, 456

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxSmsController sig=getMinaSchema(java.lang.String) file=xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L162-L196 incomingBranch=None
```java
 162:     @PostMapping("getMinaSchema")
 163:     @Operation(summary="短链换取小程序scheme码")
 164:     public Object getMinaSchema(@RequestParam String id) {
 165:         XhyShortLink link = shortLinkService.getById(id);
 166:         AssertUtils.error(link == null, "未找到短链信息！");
 167: 
 168:         String profile = applicationContext.getEnvironment().getActiveProfiles()[0];
 169: 
 170:         if ("prod".equals(profile)) {
 171:             String clientIp = IpUtil.getClientIp();
 172:             String key = Constants.SMS_LINK_SCHEMA_LIMIT + clientIp;
 173:             Object lc = redisUtil.get(key);
 174:             if (lc != null && Integer.parseInt(lc.toString()) > 100) {
 175:                 return ResponseUtil.fail(456, "请求过于频繁！");
 176:             } else {
 177:                 if (lc == null) {
 178:                     redisUtil.set(key, 1, 60);
 179:                 } else {
 180:                     redisUtil.incr(key, 1);
 181:                     redisUtil.expire(key, redisUtil.getExpire(key));
 182:                 }
 183:             }
 184:         }
 185: 
 186:         TkChamber chamber = chamberService.findById(link.getShId());
 187:         if (chamber == null) {
 188:             return ResponseUtil.fail(456, "请求数据不存在！");
 189:         }
 190:         String scheme = wxQrCodeUtil.genScheme(chamber.getAppid(), chamber.getSecret(), link.getPagePath(), link.getQuery());
 191:         Map<String, Object> map = new HashMap<>(2);
 192:         map.put("scheme", scheme);
 193:         map.put("chamberName", chamber.getName());
 194: 
 195:         return ResponseUtil.ok(map);
 196:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ShortLinkServiceImpl sig=getById(java.lang.String) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L29-L32 incomingBranch=None
```java
  29:     @Override
  30:     public XhyShortLink getById(String id) {
  31:         return shortLinkMapper.selectByPrimaryKey(id);
  32:     }
```

### [3] role=other depth=1 class=com.shy.common.util.IpUtil sig=getClientIp() file=xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L18-L34 incomingBranch=L170 if ("prod".equals(profile))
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

### [4] role=other depth=1 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L170 if ("prod".equals(profile))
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

### [5] role=other depth=1 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=L177 if (lc == null)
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

### [6] role=other depth=1 class=com.shy.common.util.RedisUtil sig=incr(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213 incomingBranch=L177 else !(lc == null)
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

### [7] role=other depth=1 class=com.shy.common.util.RedisUtil sig=expire(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L33-L51 incomingBranch=L177 else !(lc == null)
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

### [8] role=other depth=1 class=com.shy.common.util.RedisUtil sig=getExpire(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L53-L66 incomingBranch=L177 else !(lc == null)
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

### [9] role=service depth=1 class=com.shy.db.service.impl.ChamberServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113 incomingBranch=None
```java
 110:     @Override
 111:     public TkChamber findById(Integer shId) {
 112:         return chamberMapper.selectByPrimaryKey(shId);
 113:     }
```

### [10] role=component depth=1 class=com.shy.common.util.WxQrCodeUtil sig=genScheme(java.lang.String,java.lang.String,java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L83-L104 incomingBranch=None
```java
  83:     /**
  84:      * 获取小程序 scheme 码，适用于短信、邮件、外部网页、微信内等拉起小程序的业务场景。
  85:      *
  86:      * @return String
  87:      */
  88:     public String genScheme(String appId, String appKey, String path, String query) {
  89:         String requestUrl = "https://api.weixin.qq.com/wxa/generatescheme?access_token=" + getAccessToken(appId, appKey);
  90:         Map<String, Object> params = new HashMap<>(8);
  91:         params.put("is_expire", true);
  92:         params.put("expire_interval", 15);
  93:         params.put("expire_type", 1);
  94:         HashMap<String, Object> maInfo = new HashMap<>();
  95:         params.put("jump_wxa", maInfo);
  96:         maInfo.put("query", query);
  97:         maInfo.put("path", path);
  98:         ResponseEntity<String> entity = restTemplate.postForEntity(requestUrl, JSON.toJSONString(params), String.class);
  99: 
 100:         log.info("genScheme result-body:{}", entity.getBody());
 101:         JSONObject jsonObject = JSON.parseObject(entity.getBody());
 102: 
 103:         return jsonObject.getString("openlink");
 104:     }
```

### [11] role=other depth=2 class=com.shy.common.util.RequestContextUtil sig=getRequest() file=xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27 incomingBranch=L170 if ("prod".equals(profile))
```java
  21:     public static HttpServletRequest getRequest() {
  22:         ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
  23:         if (requestAttributes != null) {
  24:             return requestAttributes.getRequest();
  25:         }
  26:         return null;
  27:     }
```

### [12] role=other depth=2 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174 incomingBranch=L186 else !(time > 0)
```java
 156:     /**
 157:      * 普通缓存放入
 158:      *
 159:      * @param key   键
 160:      * @param value 值
 161:      * @return true成功 false失败
 162:      */
 163:     public boolean set(String key, Object value) {
 164:         try {
 165:             redisTemplate.opsForValue().set(key, value);
 166:             return true;
 167:         } catch (Exception e) {
 168:             log.error(e.getMessage(), e);
 169:             return false;
 170:         } finally {
 171:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 172:         }
 173: 
 174:     }
```

### [13] role=component depth=2 class=com.shy.common.util.WxQrCodeUtil sig=getAccessToken(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L81 incomingBranch=None
```java
  47:     public String getAccessToken(String appId, String appKey) {
  48:         if (StringUtils.isBlank(appId)) {
  49:             return "";
  50:         }
  51:         //缓存
  52:         Object cache = redisUtil.get(Constants.MINA_TOKEN + appId);
  53:         if (cache != null) {
  54:             return cache.toString();
  55:         }
  56: 
  57:         String requestUrl = "https://api.weixin.qq.com/cgi-bin/stable_token";
  58:         HashMap<String, String> body = new HashMap<>(4);
  59:         body.put("appid", appId);
  60:         body.put("grant_type", "client_credential");
  61:         body.put("secret", appKey);
  62: 
  63:         HttpEntity<Map<String, String>> entity = new HttpEntity<>(body);
  64: 
  65:         ResponseEntity<JSONObject> responseEntity = restTemplate.postForEntity(requestUrl, entity, JSONObject.class);
  66:         JSONObject result = responseEntity.getBody();
  67:         if (result == null) {
  68:             log.error("获取小程序令牌失败，appId：{},result:{}", appId, responseEntity.getStatusCodeValue());
  69:             return "";
  70:         }
  71:         String token = result.getString(ACCESS_TOKEN);
  72: 
  73:         if (StringUtils.isBlank(token)) {
  74:             log.error("获取小程序令牌失败，appId：{},result:{}", appId, result);
  75:             return "";
  76:         }
  77:         //缓存
  78:         redisUtil.set(Constants.MINA_TOKEN + appId, token, 7000);
  79: 
  80:         return token;
  81:     }
```
