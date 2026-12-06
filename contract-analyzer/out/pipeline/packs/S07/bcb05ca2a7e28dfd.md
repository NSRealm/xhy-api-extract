# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bcb05ca2a7e28dfd`
- routeId: `bcb05ca2a7e28dfd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/cert/getCertQrCode`
- resolvedPath: `/admin/cert/getCertQrCode`
- controller: `AdminCertController`
- handlerSignature: `com.shy.admin.controller.AdminCertController#getCertQrCode(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java`
- handlerSummary: 
- handlerDoc: 预生成证书小程序码
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_chamber
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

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
- 0, 426

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminCertController sig=getCertQrCode(java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L295-L302 incomingBranch=None
```java
 295:     /**
 296:      * 预生成证书小程序码
 297:      */
 298:     @GetMapping("getCertQrCode")
 299:     public Object getCertQrCode(@RequestShId Integer shId) {
 300:         Map<String, Object> map = certService.getQrCode(shId);
 301:         return ResponseUtil.ok(map);
 302:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=getQrCode(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L458-L461 incomingBranch=None
```java
 458:     @Override
 459:     public Map<String, Object> getQrCode(Integer shId) {
 460:         return memberCertService.createQrCode(shId);
 461:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberCertServiceImpl sig=createQrCode(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L2019-L2028 incomingBranch=None
```java
2019:     @Override
2020:     public Map<String, Object> createQrCode(Integer shId) {
2021:         long id = SequenceUtils.getLongSequence();
2022:         ChamberBo chamber = chamberReadSpi.getById(shId);
2023:         String qrCode = genQrCode(chamber, id);
2024:         Map<String, Object> map = new HashMap<>(2);
2025:         map.put("id", id);
2026:         map.put("qrCode", qrCode);
2027:         return map;
2028:     }
```

### [4] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [5] role=service depth=3 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=None
```java
  23:     @Override
  24:     public ChamberBo getById(Integer shId) {
  25:         if (shId == null) {
  26:             return null;
  27:         }
  28:         TkChamber chamber = tkChamberMapper.selectByPrimaryKey(shId);
  29:         if (chamber == null) {
  30:             return null;
  31:         }
  32:         ChamberBo bo = new ChamberBo();
  33:         BeanUtils.copyProperties(chamber, bo);
  34:         return bo;
  35:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberCertServiceImpl sig=genQrCode(com.shy.common.bo.ChamberBo,long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1300-L1304 incomingBranch=None
```java
1300:     private String genQrCode(ChamberBo chamber, long id) {
1301:         return wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(),
1302:                 "package-home/pages/certDetail/certDetail",
1303:                 chamber.getId(), Long.toString(id), true);
1304:     }
```

### [7] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [8] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [9] role=component depth=4 class=com.shy.common.util.WxQrCodeUtil sig=getWxaCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,boolean) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L202-L216 incomingBranch=None
```java
 202:     /**
 203:      * 获取不限制的小程序码
 204:      * @param isHyaLine 是否透明
 205:      * @param scene 最大32个可见字符，只支持数字，大小写英文以及部分特殊字符：!#$&'()*+,/:;=?@-._~，其它字符请自行编码为合法字符
 206:      * @return
 207:      */
 208:     public String getWxaCodeUnLimit(String appId, String appKey, String path, Integer shId, String scene,boolean isHyaLine) {
 209:         String accessToken = getAccessToken(appId, appKey);
 210:         if (StringUtils.isBlank(accessToken)) {
 211:             return "";
 212:         }
 213: 
 214:         byte[] bytes = getQrCodeUnLimit(scene, accessToken, path, isHyaLine);
 215:         return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
 216:     }
```

### [10] role=component depth=5 class=com.shy.common.util.WxQrCodeUtil sig=getAccessToken(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L81 incomingBranch=None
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

### [11] role=component depth=5 class=com.shy.common.util.WxQrCodeUtil sig=getQrCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,boolean) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L142-L183 incomingBranch=None
```java
 142:     /**
 143:      * 获取小程序码，适用于需要的码数量极多的业务场景。通过该接口生成的小程序码，永久有效，数量暂无限制
 144:      * @param sceneStr 最大32个可见字符，只支持数字，大小写英文以及部分特殊字符：!#$&'()*+,/:;=?@-._~，
 145:      *                 其它字符请自行编码为合法字符（因不支持%，中文无法使用 urlencode 处理，请使用其他编码方式）
 146:      *
 147:      * @param pageUrl 页面 page，例如 pages/index/index，根路径前不要填加 /，不能携带参数（参数请放在scene字段里），
 148:      *                如果不填写这个字段，默认跳主页面
 149:      *
 150:      * @param isHyaLine 是否需要透明底色，为 true 时，生成透明底色的小程序
 151:      *
 152:      * @return
 153:      */
 154:     public byte[] getQrCodeUnLimit(String sceneStr, String accessToken, String pageUrl,boolean isHyaLine) {
 155:         String requestUrl = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=" + accessToken;
 156:         HttpHeaders headers = new HttpHeaders();
 157:         headers.setContentType(Constants.APPLICATION_JSON_UTF8);
 158: 
 159:         ObjectMapper mapper = new ObjectMapper();
 160:         Map<String, Object> params = new HashMap<>(8);
 161:         //必传且不能为空 长度不超过32个字符
 162:         params.put("scene", sceneStr);
 163:         if (StringUtils.isBlank(sceneStr)) {
 164:             params.put("scene", "-");
 165:         }
 166:         params.put("page", pageUrl);
 167:         params.put("width", 1280);
 168:         // 未配置 env_version 时交给微信默认（线上版），不能把 null 传给微信
 169:         if (StringUtils.isNotBlank(envVersion)) {
 170:             params.put("env_version", envVersion);
 171:         }
 172:         params.put("check_path", false);
 173:         params.put("auto_color", false);
 174:         params.put("is_hyaline", isHyaLine);
 175:         String value = "";
 176:         try {
 177:             value = mapper.writeValueAsString(params);
 178:         } catch (Exception e) {
 179:             log.error("getQrCode throw ex:", e);
 180:         }
 181:         HttpEntity<String> requestEntity = new HttpEntity<>(value, headers);
 182:         return restTemplate.postForEntity(requestUrl, requestEntity, byte[].class).getBody();
 183:     }
```

### [12] role=component depth=5 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121 incomingBranch=None
```java
1112:     /**
1113:      * 上传文件，后缀为枚举
1114:      * @param bytes 字节数组
1115:      * @param filePath 文件夹路径
1116:      * @return cos地址
1117:      */
1118:     public String uploadFile(byte[] bytes, Integer shId, CosFilePathEnum filePath, FileSuffixEnum suffix) {
1119:         String fileName = "shy/" + shId + filePath.getPath() + UUIDGen.getUUID() + "." + suffix.getSuffix();
1120:         return uploadFile(bytes, fileName);
1121:     }
```

### [13] role=other depth=6 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=None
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

### [14] role=other depth=6 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=None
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

### [15] role=other depth=6 class=com.shy.common.util.UUIDGen sig=getUUID() file=xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18 incomingBranch=None
```java
  16:     public static String getUUID() {
  17:         return UUID.randomUUID().toString().replaceAll("-", "");
  18:     }
```

### [16] role=component depth=6 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296 incomingBranch=None
```java
 273:     public String uploadFile(byte[] bytes, String fileName) {
 274:         fileName = CommonUtil.disposeFileName(fileName);
 275:         String backUrl = "";
 276: 
 277:         ObjectMetadata metadata = new ObjectMetadata();
 278: 
 279:         metadata.setContentLength(bytes.length);
 280:         if (fileName.contains("nginx-sync/")) {
 281:             metadata.setCacheControl("no-cache, no-store, must-revalidate");
 282:         }
 283:         PutObjectRequest putObjectRequest = new PutObjectRequest(config.getCosBucket(), fileName,
 284:                 new ByteArrayInputStream(bytes), metadata);
 285: 
 286:         COSClient cc = getCosClient();
 287:         try {
 288:             cc.putObject(putObjectRequest);
 289:             // putObjectResult会返回文件的etag
 290:             return genKey(fileName, 1);
 291:         } catch (CosClientException e) {
 292:             logger.error("", e);
 293:         }
 294: 
 295:         return backUrl;
 296:     }
```

### [17] role=other depth=7 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174 incomingBranch=L186 else !(time > 0)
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

### [18] role=component depth=7 class=com.shy.common.util.COSClientUtils sig=getCosClient() file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144 incomingBranch=None
```java
 142:     private COSClient getCosClient() {
 143:         return cosClient;
 144:     }
```

### [19] role=component depth=7 class=com.shy.common.util.COSClientUtils sig=genKey(java.lang.String,int) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333 incomingBranch=None
```java
 330:     public String genKey(String fileName, int mediaType) {
 331:         String prefix = mediaType == 1 ? config.getCdnAddress() : config.getVideoCdnAddress();
 332:         return prefix + fileName;
 333:     }
```
