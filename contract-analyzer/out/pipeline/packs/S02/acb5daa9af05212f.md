# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::acb5daa9af05212f`
- routeId: `acb5daa9af05212f`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/wechatWork/getTicket`
- resolvedPath: `/wechatWork/getTicket`
- controller: `WechatWorkController`
- handlerSignature: `com.shy.wechatWork.WechatWorkController#getTicket(java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/wechatWork/WechatWorkController.java`
- handlerSummary: 
- handlerDoc: @return 获取ticket
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| corpId | query | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | -1 | json | application/json |  |
| 2 | return | 200 | -1 | json | application/json |  |
| 3 | return | 200 | 0 | json | application/json |  |
证据：
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_wechat_work
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_wechat_work | operation=zpWechatWorkMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L81 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(key) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L315
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L315 if (redisUtil.hasKey(key)) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L316
- ev#3 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(key,ticket,expires) | branch=L326 if (CommonUtil.isNotEmpty(ticket)) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L327
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=hasKey | snippet=redisTemplate.hasKey(key) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L315 if (redisUtil.hasKey(key)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L315 if (redisUtil.hasKey(key)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L315 if (redisUtil.hasKey(key)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#10 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(key) | branch=L315 else !(redisUtil.hasKey(key)) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L143
- ev#11 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L143 if (redisUtil.hasKey(key)) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L144
- ev#12 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(key,token,resObj.getLong("expires_in")) | branch=L153 if (resObj.containsKey("access_token")) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L155
- ev#13 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#14 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#15 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L326 if (CommonUtil.isNotEmpty(ticket)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#16 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L326 if (CommonUtil.isNotEmpty(ticket)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#17 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(REDIS_KEY_SUITE_TOKEN) | branch=L143 else !(redisUtil.hasKey(key)) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L116
- ev#18 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(REDIS_KEY_SUITE_TOKEN) | branch=L116 if (redisUtil.hasKey(REDIS_KEY_SUITE_TOKEN)) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L117
- ev#19 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(REDIS_KEY_SUITE_TOKEN,token,resObj.getLong("expires_in")) | branch=L127 if (resObj.containsKey("suite_access_token")) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L129
- ev#20 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#21 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#22 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#23 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(REDIS_KEY_SUITE_TICKET) | branch=L116 else !(redisUtil.hasKey(REDIS_KEY_SUITE_TOKEN)) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L209
- ev#24 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(REDIS_KEY_SUITE_TICKET) | branch=L116 else !(redisUtil.hasKey(REDIS_KEY_SUITE_TOKEN)) | evidence=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L209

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
- -1, 0

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wechatWork.WechatWorkController sig=getTicket(java.lang.String) file=xhy-api/src/main/java/com/shy/wechatWork/WechatWorkController.java#L72-L89 incomingBranch=None
```java
  72:     /**
  73:      * @return 获取ticket
  74:      */
  75:     @GetMapping("/getTicket")
  76:     public Object getTicket(String corpId) {
  77:         Map<String, Object> result = new HashMap<>();
  78:         if (CommonUtil.isBlank(corpId)) {
  79:             return ResponseUtil.fail(-1, "企业ID不能为空");
  80:         }
  81:         ZpWechatWork wechatWork = wechatWorkService.findByCorpId(corpId);
  82:         if (wechatWork == null) {
  83:             return ResponseUtil.fail(-1, "企业ID不存在");
  84:         }
  85:         String ticket = wechatWorkUtil.getTicket(wechatWork.getCorpId(), wechatWork.getPermanentCode());
  86:         result.put("ticket", ticket);
  87:         result.put("agentId", wechatWork.getAgentId());
  88:         return ResponseUtil.ok(result);
  89:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.WechatWorkServiceImpl sig=findByCorpId(java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L77-L82 incomingBranch=None
```java
  77:     @Override
  78:     public ZpWechatWork findByCorpId(String corpId) {
  79:         ZPExample example = new ZPExample(ZpWechatWork.class);
  80:         example.and().andEqualTo("corpId", corpId).andEqualTo("deleted", false);
  81:         return zpWechatWorkMapper.selectByExampleLimitOne(example);
  82:     }
```

### [3] role=component depth=1 class=com.shy.common.util.WechatWorkUtil sig=getTicket(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L313-L332 incomingBranch=None
```java
 313:     public String getTicket(String corpId, String permanentCode) {
 314:         String key = REDIS_KEY_CROP_TICKET + corpId;
 315:         if (redisUtil.hasKey(key)) {
 316:             String ticket = (String) redisUtil.get(key);
 317:             logger.info("=================redis REDIS_KEY_CROP_TICKET ticket:" + ticket);
 318:             return ticket;
 319:         } else {
 320:             String url = "https://qyapi.weixin.qq.com/cgi-bin/ticket/get?type=agent_config&access_token=" + getCorpToken(corpId, permanentCode);
 321:             String result = RestHttpUtil.sendGetRequest(restTemplate, url);
 322:             logger.info("==============getTicket:" + result);
 323:             JSONObject obj = JSONObject.parseObject(result);
 324:             String ticket = obj.getString("ticket");
 325:             Integer expires = obj.getInteger("expires_in");
 326:             if (CommonUtil.isNotEmpty(ticket)) {
 327:                 redisUtil.set(key, ticket, expires);
 328:                 logger.info("=================重新生成 ticket:" + ticket);
 329:             }
 330:             return ticket;
 331:         }
 332:     }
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

### [5] role=other depth=2 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L315 if (redisUtil.hasKey(key))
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

### [6] role=component depth=2 class=com.shy.common.util.WechatWorkUtil sig=getCorpToken(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L135-L159 incomingBranch=L315 else !(redisUtil.hasKey(key))
```java
 135:     /**
 136:      * @param corpId        授权方corpid
 137:      * @param permanentCode 永久授权码
 138:      * @return 获取企业凭证
 139:      */
 140:     public String getCorpToken(String corpId, String permanentCode) {
 141:         String token = "";
 142:         String key = REDIS_KEY_CROP_TOKEN + corpId;
 143:         if (redisUtil.hasKey(key)) {
 144:             token = redisUtil.get(key).toString();
 145:         } else {
 146:             String url = "https://qyapi.weixin.qq.com/cgi-bin/service/get_corp_token?suite_access_token=" + getSuiteToken();
 147:             JSONObject param = new JSONObject();
 148:             param.put("auth_corpid", corpId);
 149:             param.put("permanent_code", permanentCode);
 150:             String res = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
 151:             logger.info("============getCorpToken:{}", res);
 152:             JSONObject resObj = JSON.parseObject(res);
 153:             if (resObj.containsKey("access_token")) {
 154:                 token = resObj.getString("access_token");
 155:                 redisUtil.set(key, token, resObj.getLong("expires_in"));
 156:             }
 157:         }
 158:         return token;
 159:     }
```

### [7] role=other depth=2 class=com.shy.common.util.RestHttpUtil sig=sendGetRequest(org.springframework.web.client.RestTemplate,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RestHttpUtil.java#L57-L59 incomingBranch=L315 else !(redisUtil.hasKey(key))
```java
  57:     public static String sendGetRequest(RestTemplate restTemplate, String url) {
  58:         return restTemplate.getForObject(url, String.class);
  59:     }
```

### [8] role=other depth=2 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=L326 if (CommonUtil.isNotEmpty(ticket))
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

### [9] role=component depth=3 class=com.shy.common.util.WechatWorkUtil sig=getSuiteToken() file=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L111-L133 incomingBranch=L143 else !(redisUtil.hasKey(key))
```java
 111:     /**
 112:      * @return 获取三方凭证
 113:      */
 114:     public String getSuiteToken() {
 115:         String token = "";
 116:         if (redisUtil.hasKey(REDIS_KEY_SUITE_TOKEN)) {
 117:             token = redisUtil.get(REDIS_KEY_SUITE_TOKEN).toString();
 118:         } else {
 119:             String url = "https://qyapi.weixin.qq.com/cgi-bin/service/get_suite_token";
 120:             JSONObject param = new JSONObject();
 121:             param.put("suite_id", wechatWorkProperties.getSuiteId());
 122:             param.put("suite_secret", wechatWorkProperties.getSuiteSecret());
 123:             param.put("suite_ticket", getSuiteTicket());
 124:             String res = RestHttpUtil.sendPostRequestJson(restTemplate, url, param.toJSONString());
 125:             logger.info("============getSuiteToken:{}", res);
 126:             JSONObject resObj = JSON.parseObject(res);
 127:             if (resObj.containsKey("suite_access_token")) {
 128:                 token = resObj.getString("suite_access_token");
 129:                 redisUtil.set(REDIS_KEY_SUITE_TOKEN, token, resObj.getLong("expires_in"));
 130:             }
 131:         }
 132:         return token;
 133:     }
```

### [10] role=other depth=3 class=com.shy.common.util.RestHttpUtil sig=sendPostRequestJson(org.springframework.web.client.RestTemplate,java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RestHttpUtil.java#L62-L70 incomingBranch=L143 else !(redisUtil.hasKey(key))
```java
  62:     public static String sendPostRequestJson(RestTemplate restTemplate, String url, String requestBody) {
  63:         // headers
  64:         HttpHeaders requestHeaders = new HttpHeaders();
  65:         requestHeaders.setContentType(MediaType.APPLICATION_JSON);
  66:         // body
  67:         HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, requestHeaders);
  68:         ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, requestEntity, String.class);
  69:         return responseEntity.getBody();
  70:     }
```

### [11] role=other depth=3 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174 incomingBranch=L186 else !(time > 0)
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

### [12] role=component depth=4 class=com.shy.common.util.WechatWorkUtil sig=getSuiteTicket() file=xhy-common/src/main/java/com/shy/common/util/WechatWorkUtil.java#L208-L210 incomingBranch=L116 else !(redisUtil.hasKey(REDIS_KEY_SUITE_TOKEN))
```java
 208:     public String getSuiteTicket() {
 209:         return redisUtil.hasKey(REDIS_KEY_SUITE_TICKET) ? redisUtil.get(REDIS_KEY_SUITE_TICKET).toString() : "";
 210:     }
```
