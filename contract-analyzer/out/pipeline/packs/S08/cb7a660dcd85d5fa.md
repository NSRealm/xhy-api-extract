# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::cb7a660dcd85d5fa`
- routeId: `cb7a660dcd85d5fa`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/invoiceAgency/syncTaxLoginStatus`
- resolvedPath: `/admin/invoiceAgency/syncTaxLoginStatus`
- controller: `AdminInvoiceAgencyController`
- handlerSignature: `com.shy.admin.controller.AdminInvoiceAgencyController#syncTaxLoginStatus(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java`
- handlerSummary: 获取所有代开在税局的登录状态
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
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
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L1012`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L1015`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L829`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_invoice_agency, xhy_invoice_agency_setting, xhy_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_invoice_agency | operation=invoiceAgencyMapper.getFeeListByShId(shId,null,null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L891 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L45-72 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=invoiceAgencyMapper.getFeeListByShId(shId,null,null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L891 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L45-72 | dynamicTags=foreach/if
- #3 | kind=read | sqlOp=SELECT | table=xhy_invoice_agency_setting | operation=settingMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L477 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L1011 if (!success) | snippet=new BizException(416,"登录过期，需重新登陆税局！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L1012
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L1014 if (!Objects.equals("S000",object.getStr("code"))) | snippet=new BizException(416,"登录过期，需重新登陆税局！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L1015
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=networkException(action,e) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L829

### transactions（事务边界）
- tx#1 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.InvoiceAgencyServiceImpl | method=syncTaxLoginStatus(java.lang.Integer) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L881

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(key) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L884
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(key,String.join(",",userIds),3600) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L902
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#8 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#9 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#11 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#12 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#13 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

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

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminInvoiceAgencyController sig=syncTaxLoginStatus(java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L47-L52 incomingBranch=None
```java
  47:     @PostMapping("syncTaxLoginStatus")
  48:     @Operation(summary = "获取所有代开在税局的登录状态")
  49:     public Object syncTaxLoginStatus(@RequestShId Integer shId) {
  50:         invoiceAgencyService.syncTaxLoginStatus(shId);
  51:         return ResponseUtil.ok();
  52:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.InvoiceAgencyServiceImpl sig=syncTaxLoginStatus(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L880-L903 incomingBranch=None
```java
 880:     @Override
 881:     @Async
 882:     public void syncTaxLoginStatus(Integer shId) {
 883:         String key = Constants.TAX_LOGIN_USER + shId;
 884:         redisUtil.del(key);
 885: 
 886:         XhyInvoiceAgencySetting agencySetting = getSettingByShId(shId);
 887:         if (agencySetting == null) {
 888:             return;
 889:         }
 890: 
 891:         List<XhyInvoiceAgency> agencyList = invoiceAgencyMapper.getFeeListByShId(shId, null, null);
 892:         Map<Long, String> userMobileMap = agencyList.stream().collect(Collectors.toMap(XhyInvoiceAgency::getUserId,
 893:                 XhyInvoiceAgency::getMobile, FunctionUtils.mapMerge()));
 894:         List<String> userIds = new ArrayList<>();
 895:         for (Map.Entry<Long, String> entry : userMobileMap.entrySet()) {
 896:             try {
 897:                 PstEleInvoiceUtil.obtainLoginStatus(agencySetting.taxBureauCode(),entry.getValue());
 898:                 userIds.add(entry.getKey().toString());
 899:             } catch (Exception ignored) {
 900:             }
 901:         }
 902:         redisUtil.set(key, String.join(",", userIds), 3600);
 903:     }
```

### [3] role=other depth=2 class=com.shy.common.util.RedisUtil sig=del(java.lang.String[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104 incomingBranch=None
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

### [4] role=service depth=2 class=com.shy.db.service.impl.InvoiceAgencyServiceImpl sig=getSettingByShId(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L473-L478 incomingBranch=None
```java
 473:     @Override
 474:     public XhyInvoiceAgencySetting getSettingByShId(Integer shId) {
 475:         ZPExample example = new ZPExample(XhyInvoiceAgencySetting.class);
 476:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
 477:         return settingMapper.selectByExampleLimitOne(example);
 478:     }
```

### [5] role=other depth=2 class=com.shy.common.util.FunctionUtils sig=mapMerge() file=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L14-L16 incomingBranch=None
```java
  14:     public static <T> BinaryOperator<T> mapMerge() {
  15:         return (a,b) -> a;
  16:     }
```

### [6] role=other depth=2 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=obtainLoginStatus(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L997-L1017 incomingBranch=None
```java
 997:     public static void obtainLoginStatus(String region, String mobile) {
 998:         JSONObject ywJson = JSONUtil.createObj()
 999:                 .putOpt("nsrsbh", "nature")
1000:                 .putOpt("nsrdq", region)
1001:                 .putOpt("yhm", mobile);
1002: 
1003:         String res = executeForBody(HttpUtil.createPost(TAX_BUREAU_URL + "/login/obtainLoginStatus")
1004:                 .contentType("application/json")
1005:                 .setConnectionTimeout(CONNECT_TIMEOUT_MS)
1006:                 .setReadTimeout(READ_TIMEOUT_LOGIN_MS)
1007:                 .body(ywJson.toJSONString(0)), "查询税局登录态");
1008: 
1009:         JSONObject object = JSONUtil.parseObj(res);
1010:         Boolean success = object.getBool("success");
1011:         if (!success) {
1012:             throw new BizException(416, "登录过期，需重新登陆税局！");
1013:         }
1014:         if (!Objects.equals("S000", object.getStr("code"))) {
1015:             throw new BizException(416, "登录过期，需重新登陆税局！");
1016:         }
1017:     }
```

### [7] role=other depth=2 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=None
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

### [8] role=other depth=3 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=executeForBody(cn.hutool.http.HttpRequest,java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L821-L831 incomingBranch=None
```java
 821:     /**
 822:      * 执行请求并返回响应体：网络异常统一翻译成可读提示（税局登录、劳务代开等直连调用共用）
 823:      */
 824:     private static String executeForBody(HttpRequest request, String action) {
 825:         try {
 826:             return request.execute().body();
 827:         } catch (Exception e) {
 828:             log.error("PST请求异常 action={}", action, e);
 829:             throw networkException(action, e);
 830:         }
 831:     }
```

### [9] role=other depth=3 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174 incomingBranch=L186 else !(time > 0)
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

### [10] role=other depth=4 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=networkException(java.lang.String,java.lang.Exception) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L794-L807 incomingBranch=None
```java
 794:     /**
 795:      * 把网络/连接类异常翻译成用户可读提示，并**保留 cause**（上层"结果未知/是否已执行"的判断依赖因果链）。
 796:      *
 797:      * 原来是"系统开小差了，请联系管理员"——等于什么都没说：用户既不知道是票税通慢还是自己网络问题，
 798:      * 也不知道要不要重试、能不能重试。现在超时/连不上分开给文案。
 799:      *
 800:      * @param action 动作短语，直接作为主语，如"查询票税通数据"、"连接票税通"、"登录票税通"
 801:      */
 802:     private static BizException networkException(String action, Exception e) {
 803:         String tip = isTimeout(e)
 804:                 ? action + "超时，请稍后重试"
 805:                 : action + "失败，请稍后重试或联系客服";
 806:         return new BizException(tip, e);
 807:     }
```

### [11] role=other depth=5 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=isTimeout(java.lang.Throwable) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L779-L792 incomingBranch=None
```java
 779:     /**
 780:      * 是否读超时（沿因果链查找：Hutool 会把 IOException 包一层，只看最外层类型会漏判）
 781:      */
 782:     private static boolean isTimeout(Throwable e) {
 783:         Throwable cause = e;
 784:         while (cause != null) {
 785:             if (cause instanceof java.net.SocketTimeoutException || cause instanceof java.io.InterruptedIOException) {
 786:                 return true;
 787:             }
 788:             cause = cause.getCause();
 789:         }
 790:         String msg = e == null ? null : e.getMessage();
 791:         return msg != null && msg.toLowerCase().contains("timed out");
 792:     }
```
