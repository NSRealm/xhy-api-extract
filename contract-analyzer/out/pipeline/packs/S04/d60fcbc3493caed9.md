# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d60fcbc3493caed9`
- routeId: `d60fcbc3493caed9`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/authCompanyEmployee`
- resolvedPath: `/mms/authCompanyEmployee`
- controller: `MmsUserController`
- handlerSignature: `com.shy.mms.controller.MmsUserController#authCompanyEmployee(java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java`
- handlerSummary: 认证单位的单位员工
- handlerDoc: 认证单位的单位员工 @param userId  用户id
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| userId | queryOrForm | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L142`、`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: xhy_user

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByExampleSelective(user,example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L205 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L141 if (isPlatform()) | snippet=new NoAuthorityException() | ev=xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L142
- #2 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_user ← operation=userMapper.updateByExampleSelective(user,example) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L205

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsUserController sig=authCompanyEmployee(java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L272-L282 incomingBranch=None
```java
 272:     /**
 273:      * 认证单位的单位员工
 274:      *
 275:      * @param userId 用户id
 276:      */
 277:     @PostMapping("authCompanyEmployee")
 278:     @Operation(summary = "认证单位的单位员工")
 279:     public Object authCompanyEmployee(@RequestParam Long userId) {
 280:         userService.authCompanyEmployee(AuthContext.current().requireShId(), userId);
 281:         return ResponseUtil.ok();
 282:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserServiceImpl sig=authCompanyEmployee(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L471-L474 incomingBranch=None
```java
 471:     @Override
 472:     public void authCompanyEmployee(Integer shId, Long userId) {
 473:         userWriteService.authCompanyEmployee(shId, userId);
 474:     }
```

### [3] role=other depth=1 class=com.shy.common.auth.AuthContext sig=requireShId() file=xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L135-L145 incomingBranch=None
```java
 135:     /**
 136:      * 取租户 id，取不到即拒绝：用于必须落到具体租户的接口
 137:      *
 138:      * @throws NoAuthorityException 未登录或平台身份（无租户归属），由全局异常处理转成 426
 139:      */
 140:     public Integer requireShId() {
 141:         if (isPlatform()) {
 142:             throw new NoAuthorityException();
 143:         }
 144:         return principal.getShId();
 145:     }
```

### [4] role=other depth=1 class=com.shy.common.auth.AuthContext sig=current() file=xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L48-L63 incomingBranch=None
```java
  48:     /**
  49:      * 取当前请求的身份上下文；无请求上下文时返回匿名实例
  50:      */
  51:     public static AuthContext current() {
  52:         HttpServletRequest request = RequestContextUtil.getRequest();
  53:         if (request == null) {
  54:             return ANONYMOUS;
  55:         }
  56:         Object cached = request.getAttribute(REQUEST_ATTRIBUTE);
  57:         if (cached instanceof AuthContext) {
  58:             return (AuthContext) cached;
  59:         }
  60:         AuthContext context = of(resolve(request));
  61:         request.setAttribute(REQUEST_ATTRIBUTE, context);
  62:         return context;
  63:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserWriteServiceImpl sig=authCompanyEmployee(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L198-L206 incomingBranch=None
```java
 198:     @Override
 199:     public void authCompanyEmployee(Integer shId, Long userId) {
 200:         ZPExample example = new ZPExample(XhyUser.class);
 201:         example.and().andEqualTo("id", userId).andEqualTo("shId", shId);
 202:         XhyUser user = new XhyUser();
 203:         user.setAuthStatus(true);
 204:         user.setUpdateTime(new Date());
 205:         userMapper.updateByExampleSelective(user, example);
 206:     }
```

### [6] role=other depth=2 class=com.shy.common.auth.AuthContext sig=isPlatform() file=xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L114-L119 incomingBranch=None
```java
 114:     /**
 115:      * 是否为平台身份：没有租户归属（shId 为空或 <= 0），如超管、内部任务令牌
 116:      */
 117:     public boolean isPlatform() {
 118:         return principal == null || principal.getShId() == null || principal.getShId() <= 0;
 119:     }
```

### [7] role=other depth=2 class=com.shy.common.util.RequestContextUtil sig=getRequest() file=xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27 incomingBranch=None
```java
  21:     public static HttpServletRequest getRequest() {
  22:         ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
  23:         if (requestAttributes != null) {
  24:             return requestAttributes.getRequest();
  25:         }
  26:         return null;
  27:     }
```

### [8] role=other depth=2 class=com.shy.common.auth.AuthContext sig=of(com.shy.common.auth.entity.XhyPrincipal) file=xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L92-L105 incomingBranch=None
```java
  92:     /**
  93:      * 识别匿名主体：TokenUtils 的匿名对象只有 userId=0、memberId=0，其余字段全空；
  94:      * 管理员主体一定带 id 或 shId，会员主体带 memberId，因此不能用 userId==0 单独判匿名。
  95:      */
  96:     private static AuthContext of(XhyPrincipal principal) {
  97:         if (principal == null) {
  98:             return ANONYMOUS;
  99:         }
 100:         boolean anonymous = principal.getId() == null
 101:                 && principal.getShId() == null
 102:                 && principal.getUserId() == 0L
 103:                 && principal.getMemberId() == null;
 104:         return anonymous ? ANONYMOUS : new AuthContext(principal);
 105:     }
```

### [9] role=other depth=2 class=com.shy.common.auth.AuthContext sig=resolve(javax.servlet.http.HttpServletRequest) file=xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L81-L90 incomingBranch=None
```java
  81:     /**
  82:      * 先取安全链写入的主体，取不到再回退到 Redis 会话（白名单路径没有安全链）
  83:      */
  84:     private static XhyPrincipal resolve(HttpServletRequest request) {
  85:         Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
  86:         if (authentication != null && authentication.getPrincipal() instanceof XhyPrincipal) {
  87:             return (XhyPrincipal) authentication.getPrincipal();
  88:         }
  89:         return SpringUtil.getBean(TokenUtils.class).getPrincipalWithOutCheck(request);
  90:     }
```

### [10] role=component depth=3 class=com.shy.common.util.TokenUtils sig=getPrincipalWithOutCheck(javax.servlet.http.HttpServletRequest) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L64-L72 incomingBranch=None
```java
  64:     public XhyPrincipal getPrincipalWithOutCheck(HttpServletRequest request) {
  65:         String tokenKey = getTokenKey(request, false);
  66:         //redis获取认证信息
  67:         Authentication authentication = redisTokenStore.readAuthentication(tokenKey);
  68:         if (authentication == null) {
  69:             return anonymous();
  70:         }
  71:         return ((XhyPrincipal) authentication.getPrincipal());
  72:     }
```

### [11] role=component depth=4 class=com.shy.common.util.TokenUtils sig=getTokenKey(javax.servlet.http.HttpServletRequest,boolean) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138 incomingBranch=None
```java
 124:     /**
 125:      * 取 token（mustExist=true 时无 token 视为"凭证缺失"）：
 126:      * 抛 {@link AuthorityExpiredException} → errno 401「登录过期！」，由客户端静默重登 + 重放自愈。
 127:      * <p>
 128:      * 历史说明：早期设计曾计划在此抛 NeedWxLoginException（errno 448），但该分支最终收敛为 401
 129:      * （未携带 token 与 token 失效用同一个码，客户端动作一致：重登 + 重放），448 目前没有任何抛出点，
 130:      * 客户端也不应再对 448 做特殊处理。码表见 mina/utils/errno.js。
 131:      */
 132:     private String getTokenKey(HttpServletRequest request, boolean mustExist) {
 133:         String token = resolveBearerToken(request);
 134:         if (mustExist && StringUtils.isBlank(token)) {
 135:             throw new AuthorityExpiredException();
 136:         }
 137:         return token;
 138:     }
```

### [12] role=component depth=4 class=com.shy.common.util.TokenUtils sig=anonymous() file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L74-L79 incomingBranch=L68 if (authentication == null)
```java
  74:     private XhyPrincipal anonymous() {
  75:         XhyPrincipal principal = new XhyPrincipal();
  76:         principal.setUserId(0L);
  77:         principal.setMemberId(0L);
  78:         return principal;
  79:     }
```

### [13] role=component depth=5 class=com.shy.common.util.TokenUtils sig=resolveBearerToken(javax.servlet.http.HttpServletRequest) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122 incomingBranch=None
```java
 108:     /**
 109:      * 从请求头解析 Bearer token（统一入口，各处取签名密钥/token 复用）：
 110:      * 无请求上下文、未携带 Authorization、格式异常均返回 null
 111:      */
 112:     public static String resolveBearerToken(HttpServletRequest request) {
 113:         if (request == null) {
 114:             return null;
 115:         }
 116:         String authorization = request.getHeader("Authorization");
 117:         if (StringUtils.isBlank(authorization)) {
 118:             return null;
 119:         }
 120:         String[] arr = authorization.split(" ");
 121:         return arr.length > 1 ? arr[1] : null;
 122:     }
```
