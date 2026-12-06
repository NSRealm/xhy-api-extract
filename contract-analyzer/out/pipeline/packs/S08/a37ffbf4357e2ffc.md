# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a37ffbf4357e2ffc`
- routeId: `a37ffbf4357e2ffc`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/eleInvoice/getProductCodeTree`
- resolvedPath: `/admin/eleInvoice/getProductCodeTree`
- controller: `AdminEleInvoiceController`
- handlerSignature: `com.shy.admin.controller.AdminEleInvoiceController#getProductCodeTree(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminEleInvoiceController.java`
- handlerSummary: 获取商品编码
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
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/context/EleInvoiceHandlerContext.java#L46`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L306`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L310`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/context/EleInvoiceHandlerContext.java#L46`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L306`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L310`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_ele_invoice_info
- tablesWritten: xhy_ele_invoice_info

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_ele_invoice_info | operation=eleInvoiceMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L57 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_ele_invoice_info | operation=eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice) | branch=L106 if (expireIn == null || !expireIn.equals(eleInvoice.getExpireIn())) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L62 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L45 if (eleInvoiceInfo == null) | snippet=new ValidateException("请先开通自动开票功能！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/context/EleInvoiceHandlerContext.java#L46
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L305 if (eleInvoice == null || eleInvoice.getOpenOn() == null || eleInvoice.getOpenOn() == 0) | snippet=new ValidateException("抱歉，您还没有开启自动开票功能，请联系协会易进行开通") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L306
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L308 if (StringUtils.isBlank(eleInvoice.getTenantId()) || StringUtils.isBlank(eleInvoice.getEiUsername()) || ...) | snippet=new ValidateException("请先完善自动开票信息！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L310
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L155 if (response != null) | snippet=new ValidateException(responseJson.getStr("error_description")) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L158
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=networkException("登录票税通",e) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L851
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L657 if (formData == null) | snippet=networkException(action,e) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L817
- #7 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L739 if (response == null) | snippet=new BizException("票税通接口返回为空:" + maskSensitive(url)) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L741
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L747 else !(contentType != null && (contentType.contains("png") || contentType.contains("jpg"))) | snippet=new BizException("解析票税通返回响应异常") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L758
- #9 | type=com.shy.db.eleInvoice.exception.EleInvoiceApiException | via=throw | status=200 | branch=L768 if (response.getStatus() != HttpStatus.HTTP_OK || !codeOk || !successFlag) | snippet=new EleInvoiceApiException(buildTip("票税通接口调用失败，请稍后重试或联系客服",msg),method + " " + maskSensitive(url),status,msg) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L774

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.INVOICE_PRODUCT_TREE) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/NuoNuoEleInvoiceHandler.java#L71
- ev#2 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(Constants.INVOICE_PRODUCT_TREE) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L173
- ev#3 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.INVOICE_PRODUCT_TREE) | branch=L173 if (redisUtil.hasKey(Constants.INVOICE_PRODUCT_TREE)) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L174
- ev#4 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.INVOICE_PRODUCT_TREE,productCodeTree,-1) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L177
- ev#5 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#6 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#7 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#8 owner=com.shy.common.util.RedisUtil | method=getLock | snippet=redisUtil.getLock(INVOICE_TOKEN_REFRESH_LOCK + shId) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L92
- ev#9 owner=org.springframework.data.redis.core.RedisTemplate | method=hasKey | snippet=redisTemplate.hasKey(key) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76
- ev#10 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#11 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#12 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#13 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#14 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#15 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#16 owner=org.redisson.api.RedissonClient | method=getLock | snippet=redissonClient.getLock(key) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L651
- ev#17 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#18 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#19 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=31 | reason=LLM 源码切片仅保留前 24/31 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_ele_invoice_info ← operation=eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L62；branch=L106 if (expireIn == null || !expireIn.equals(eleInvoice.getExpireIn()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminEleInvoiceController sig=getProductCodeTree(java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminEleInvoiceController.java#L124-L129 incomingBranch=None
```java
 124:     @GetMapping("getProductCodeTree")
 125:     @Operation(summary = "获取商品编码")
 126:     public Object getProductCodeTree(@RequestShId Integer shId) {
 127:         Object productCodeTree = invoiceHandlerContext.getHandler(shId).getProductCodeTree(shId);
 128:         return ResponseUtil.ok(productCodeTree);
 129:     }
```

### [2] role=component depth=1 class=com.shy.db.eleInvoice.handler.impl.NuoNuoEleInvoiceHandler sig=getProductCodeTree(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/NuoNuoEleInvoiceHandler.java#L69-L72 incomingBranch=None
```java
  69:     @Override
  70:     public Object getProductCodeTree(Integer shId) {
  71:         return redisUtil.get(Constants.INVOICE_PRODUCT_TREE);
  72:     }
```

### [3] role=component depth=1 class=com.shy.db.eleInvoice.handler.impl.PstEleInvoiceHandler sig=getProductCodeTree(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L170-L179 incomingBranch=None
```java
 170:     @Override
 171:     public Object getProductCodeTree(Integer shId) {
 172:         XhyEleInvoiceInfo invoiceData = getEffectiveToken(shId);
 173:         if (redisUtil.hasKey(Constants.INVOICE_PRODUCT_TREE)) {
 174:             return redisUtil.get(Constants.INVOICE_PRODUCT_TREE);
 175:         }
 176:         List<ItemNoTree> productCodeTree = PstEleInvoiceUtil.getProductCodeTree(invoiceData);
 177:         redisUtil.set(Constants.INVOICE_PRODUCT_TREE, productCodeTree, -1);
 178:         return productCodeTree;
 179:     }
```

### [4] role=component depth=1 class=com.shy.db.eleInvoice.context.EleInvoiceHandlerContext sig=getHandler(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/context/EleInvoiceHandlerContext.java#L43-L49 incomingBranch=None
```java
  43:     public EleInvoiceHandler getHandler(Integer shId) {
  44:         XhyEleInvoiceInfo eleInvoiceInfo = eleInvoiceService.getByShId(shId);
  45:         if (eleInvoiceInfo == null) {
  46:             throw new ValidateException("请先开通自动开票功能！");
  47:         }
  48:         return map.get(eleInvoiceInfo.getThirdType());
  49:     }
```

### [5] role=other depth=2 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=None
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

### [6] role=component depth=2 class=com.shy.db.eleInvoice.handler.impl.PstEleInvoiceHandler sig=getEffectiveToken(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L84-L118 incomingBranch=None
```java
  84:     private XhyEleInvoiceInfo getEffectiveToken(Integer shId) {
  85:         XhyEleInvoiceInfo eleInvoice = getInvoiceData(shId);
  86:         Date expireIn = eleInvoice.getExpireIn();
  87:         // token 仍有效：最常见路径，直接返回，不碰锁
  88:         if (expireIn != null && expireIn.after(new Date())) {
  89:             return eleInvoice;
  90:         }
  91:         // token 已过期：用 Redisson 单飞锁，同一 sh_id 只允许一个线程真正刷新，其余等待后复用最新 token
  92:         RLock lock = redisUtil.getLock(INVOICE_TOKEN_REFRESH_LOCK + shId);
  93:         boolean locked = false;
  94:         try {
  95:             // 等锁最多 5 秒；拿不到说明他人正在刷新
  96:             locked = lock.tryLock(5, TimeUnit.SECONDS);
  97:             // 无论是否持锁，都重读一次最新配置（他人可能已刷新成功写库）
  98:             eleInvoice = getInvoiceData(shId);
  99:             expireIn = eleInvoice.getExpireIn();
 100:             if (expireIn != null && expireIn.after(new Date())) {
 101:                 return eleInvoice;
 102:             }
 103:             // token 仍过期：刷新（持锁者刷新；未持锁者作为兜底，避免用过期 token 导致开票失败）
 104:             PstEleInvoiceUtil.getTokenInfo(eleInvoice);
 105:             //如果token有效期变动，需要更新数据库
 106:             if (expireIn == null || !expireIn.equals(eleInvoice.getExpireIn())) {
 107:                 eleInvoiceService.updateById(eleInvoice);
 108:             }
 109:         } catch (Exception e) {
 110:             // 刷新/锁异常不阻断下游开票，记录日志后按当前配置返回
 111:             log.warn("刷新发票 token 单飞异常，shId={}", shId, e);
 112:         } finally {
 113:             if (locked) {
 114:                 lock.unlock();
 115:             }
 116:         }
 117:         return eleInvoice;
 118:     }
```

### [7] role=other depth=2 class=com.shy.common.util.RedisUtil sig=hasKey(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82 incomingBranch=None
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

### [8] role=other depth=2 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=getProductCodeTree(com.shy.db.entity.XhyEleInvoiceInfo) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L549-L561 incomingBranch=None
```java
 549:     /**
 550:      * 获取商品编码表
 551:      * @param eleInvoice 配置信息
 552:      * @return 获取商品编码表
 553:      */
 554:     public static List<ItemNoTree> getProductCodeTree(XhyEleInvoiceInfo eleInvoice) {
 555:         String url = BASE_URL + "/cube-ar/arGoods/spbmTree";
 556:         HttpResponse httpResponse = get(eleInvoice, url, null);
 557:         String body = httpResponse.body();
 558:         JSONObject responseJson = JSONUtil.parseObj(body);
 559:         JSONArray data = responseJson.getJSONArray("data");
 560:         return data.toList(ItemNoTree.class);
 561:     }
```

### [9] role=other depth=2 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=None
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

### [10] role=service depth=2 class=com.shy.db.service.impl.EleInvoiceServiceImpl sig=getByShId(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L51-L58 incomingBranch=None
```java
  51:     @Override
  52:     public XhyEleInvoiceInfo getByShId(Integer shId) {
  53:         ZPExample example = new ZPExample(XhyEleInvoiceInfo.class);
  54:         example.or().andEqualTo("shId", shId)
  55:                 .andEqualTo("openOn", 1)
  56:                 .andEqualTo("deleted", 0);
  57:         return eleInvoiceMapper.selectByExampleLimitOne(example);
  58:     }
```

### [11] role=component depth=3 class=com.shy.db.eleInvoice.handler.impl.PstEleInvoiceHandler sig=getInvoiceData(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L302-L313 incomingBranch=None
```java
 302:     @Override
 303:     public XhyEleInvoiceInfo getInvoiceData(Integer shId) {
 304:         XhyEleInvoiceInfo eleInvoice = eleInvoiceService.getByShId(shId);
 305:         if (eleInvoice == null || eleInvoice.getOpenOn() == null || eleInvoice.getOpenOn() == 0) {
 306:             throw new ValidateException("抱歉，您还没有开启自动开票功能，请联系协会易进行开通");
 307:         }
 308:         if (StringUtils.isBlank(eleInvoice.getTenantId()) || StringUtils.isBlank(eleInvoice.getEiUsername())
 309:                 || StringUtils.isBlank(eleInvoice.getEiPassword()) || StringUtils.isBlank(eleInvoice.getTaxNo())) {
 310:             throw new ValidateException("请先完善自动开票信息！");
 311:         }
 312:         return eleInvoice;
 313:     }
```

### [12] role=other depth=3 class=com.shy.common.util.RedisUtil sig=getLock(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L645-L652 incomingBranch=None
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

### [13] role=other depth=3 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=getTokenInfo(com.shy.db.entity.XhyEleInvoiceInfo) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L128-L161 incomingBranch=None
```java
 128:     public static void getTokenInfo(XhyEleInvoiceInfo eleInvoice) {
 129:         //如果token有效，直接返回
 130:         if (eleInvoice.getExpireIn() != null && eleInvoice.getExpireIn().after(new Date())) {
 131:             log.info("PST token 有效，直接复用 tenantId={}", eleInvoice.getTenantId());
 132:             return;
 133:         }
 134:         //先尝试刷新token
 135:         String url = getRefreshTokenUrl(eleInvoice.getRefreshToken());
 136:         log.info("PST token 尝试刷新 tenantId={}", eleInvoice.getTenantId());
 137:         HttpResponse response = sendRequest(url, eleInvoice.getTenantId());
 138: 
 139:         if (response != null && response.getStatus() == HttpStatus.HTTP_OK) {
 140:             saveToken(response, eleInvoice);
 141:             log.info("PST token 刷新成功 tenantId={}", eleInvoice.getTenantId());
 142:             return;
 143:         }
 144:         //如果token刷新失败，重新请求token信息
 145:         log.warn("PST token 刷新失败，改用账号密码重新获取 tenantId={}", eleInvoice.getTenantId());
 146:         url = getTokenUrl(eleInvoice);
 147: 
 148:         response = sendRequest(url, eleInvoice.getTenantId());
 149: 
 150:         if (response != null && response.getStatus() == HttpStatus.HTTP_OK) {
 151:             saveToken(response, eleInvoice);
 152:             log.info("PST token 账号密码获取成功 tenantId={}", eleInvoice.getTenantId());
 153:         } else {
 154:             log.error("PST 获取token失败 tenantId={}", eleInvoice.getTenantId());
 155:             if (response != null) {
 156:                 String body = response.body();
 157:                 JSONObject responseJson = JSONUtil.parseObj(body);
 158:                 throw new ValidateException(responseJson.getStr("error_description"));
 159:             }
 160:         }
 161:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.EleInvoiceServiceImpl sig=updateById(com.shy.db.entity.XhyEleInvoiceInfo) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L60-L63 incomingBranch=L106 if (expireIn == null || !expireIn.equals(eleInvoice.getExpireIn()))
```java
  60:     @Override
  61:     public void updateById(XhyEleInvoiceInfo eleInvoice) {
  62:         eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice);
  63:     }
```

### [15] role=other depth=3 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=get(com.shy.db.entity.XhyEleInvoiceInfo,java.lang.String,java.util.Map) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L638-L643 incomingBranch=None
```java
 638:     /**
 639:      * GET 查询（查询类读超时 10s）
 640:      */
 641:     public static HttpResponse get(XhyEleInvoiceInfo eleInvoice, String url, Map<String, Object> formData) {
 642:         return get(eleInvoice, url, formData, READ_TIMEOUT_QUERY_MS);
 643:     }
```

### [16] role=other depth=3 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174 incomingBranch=L186 else !(time > 0)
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

### [17] role=other depth=4 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=getRefreshTokenUrl(java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L121-L126 incomingBranch=None
```java
 121:     private static String getRefreshTokenUrl(String refreshToken) {
 122:         // 与 getTokenUrl 同样的双问号问题一并修复
 123:         return BASE_URL + "/cube-auth/oauth/token?" +
 124:                 "refresh_token=" + refreshToken +
 125:                 "&grant_type=refresh_token&scope=all";
 126:     }
```

### [18] role=other depth=4 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=sendRequest(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L833-L854 incomingBranch=None
```java
 833:     private static HttpResponse sendRequest(String url, String tenantId) {
 834:         HttpResponse response;
 835:         try {
 836:             // 记录 token 请求发起：URL 含 password/refresh_token，需脱敏后再落日志
 837:             logRequest("POST", url, null);
 838:             response = HttpRequest.post(url)
 839:                     .header("Content-Type", "application/json")
 840:                     .header("Authorization", AUTHORIZATION)
 841:                     .header("Tenant-Id", tenantId)
 842:                     .setConnectionTimeout(CONNECT_TIMEOUT_MS)
 843:                     .setReadTimeout(READ_TIMEOUT_LOGIN_MS)
 844:                     .execute();
 845:             // 记录 token 请求响应，便于定位是网络/参数/票据哪一环失败
 846:             logResponse("POST", url, response);
 847:         } catch (Exception e) {
 848:             // 抛异常时打印 URL 与异常栈，否则只能看到一句"访问token失败"无从排查；
 849:             // 对外给可读提示（原来是"系统开小差了，请联系管理员"）
 850:             log.error("PST token 请求异常 url={}", maskSensitive(url), e);
 851:             throw networkException("登录票税通", e);
 852:         }
 853:         return response;
 854:     }
```

### [19] role=other depth=4 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=saveToken(cn.hutool.http.HttpResponse,com.shy.db.entity.XhyEleInvoiceInfo) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L163-L172 incomingBranch=L139 if (response != null && response.getStatus() == HttpStatus.HTTP_OK)
```java
 163:     private static void saveToken(HttpResponse response, XhyEleInvoiceInfo eleInvoice) {
 164:         String body = response.body();
 165:         JSONObject responseJson = JSONUtil.parseObj(body);
 166:         String accessToken = responseJson.getStr("access_token");
 167:         String refresh = responseJson.getStr("refresh_token");
 168:         eleInvoice.setAccessToken(accessToken);
 169:         eleInvoice.setRefreshToken(refresh);
 170:         //更新token有效期，10分钟
 171:         eleInvoice.setExpireIn(new Date(System.currentTimeMillis() + 10 * 60 * 1000));
 172:     }
```

### [20] role=other depth=4 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=getTokenUrl(com.shy.db.entity.XhyEleInvoiceInfo) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L112-L119 incomingBranch=None
```java
 112:     private static String getTokenUrl(XhyEleInvoiceInfo eleInvoice) {
 113:         // 原代码 token? 后又拼 ?tenantId= 得到双问号畸形 URL，这里去掉多余 ? 还原成合法查询串
 114:         return BASE_URL + "/cube-auth/oauth/token?" +
 115:                 "tenantId=" + eleInvoice.getTenantId() +
 116:                 "&username=" + eleInvoice.getEiUsername() +
 117:                 "&password=" + eleInvoice.getEiPassword() +
 118:                 "&grant_type=password&scope=all&type=account";
 119:     }
```

### [21] role=other depth=4 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=get(com.shy.db.entity.XhyEleInvoiceInfo,java.lang.String,java.util.Map,int) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L645-L665 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=5 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=logRequest(java.lang.String,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L623-L626 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=5 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=logResponse(java.lang.String,java.lang.String,cn.hutool.http.HttpResponse) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L628-L636 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=5 class=com.shy.db.eleInvoice.util.PstEleInvoiceUtil sig=maskSensitive(java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L604-L613 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
