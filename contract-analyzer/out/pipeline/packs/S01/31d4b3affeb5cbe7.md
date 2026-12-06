# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::31d4b3affeb5cbe7`
- routeId: `31d4b3affeb5cbe7`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/server/aiAgent/verifySuperAdmin`
- resolvedPath: `/server/aiAgent/verifySuperAdmin`
- controller: `AiAgentServer`
- handlerSignature: `com.shy.server.AiAgentServer#verifySuperAdmin(javax.servlet.http.HttpServletRequest)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/AiAgentServer.java`
- handlerSummary: 
- handlerDoc: 校验调用方是否为平台超管。 @param request  取 Authorization 头（Bearer token 由超管后端原样转发而来） @return {@code} {valid: true/false, adminType: 管理员类型或 null}}；永远 200（判定结果在 body 里）
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| request | framework | javax.servlet.http.HttpServletRequest | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: （空）

### dbOps（数据库读写操作）
（无数据库操作）

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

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
- （无）

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.AiAgentServer sig=verifySuperAdmin(javax.servlet.http.HttpServletRequest) file=xhy-api/src/main/java/com/shy/server/AiAgentServer.java#L43-L64 incomingBranch=None
```java
  43:     /**
  44:      * 校验调用方是否为平台超管。
  45:      *
  46:      * @param request 取 Authorization 头（Bearer token 由超管后端原样转发而来）
  47:      * @return {@code {valid: true/false, adminType: 管理员类型或 null}}；永远 200（判定结果在 body 里）
  48:      */
  49:     @GetMapping("verifySuperAdmin")
  50:     public Map<String, Object> verifySuperAdmin(HttpServletRequest request) {
  51:         // 1) 解析 Bearer token：统一走 TokenUtils（与仓库其它取 token 的地方同一入口）
  52:         String token = TokenUtils.resolveBearerToken(request);
  53:         // 2) 用 Redis 里的登录态解析 token——不是本地验签：登出/踢下线后立即失效
  54:         AccessToken accessToken = token == null ? null : redisTokenStore.readAccessToken(token);
  55:         Integer adminType = resolveAdminType(accessToken);
  56:         // 3) 只放行平台超管（SUPER_ADMIN=3）：需求方 2026-09-17 决定不纳入技术支持(4)——
  57:         //    AI 咨询记录含用户对话原文，可见范围宜窄；后续若需放开，改这一处即可
  58:         boolean valid = adminType != null && adminType == AdminTypeEnum.SUPER_ADMIN.getKey();
  59:         Map<String, Object> result = new LinkedHashMap<>();
  60:         result.put("valid", valid);
  61:         // adminType 供调用方记日志区分"token 失效"与"权限口径不符"，不含任何业务数据
  62:         result.put("adminType", adminType);
  63:         return result;
  64:     }
```

### [2] role=component depth=1 class=com.shy.common.util.TokenUtils sig=resolveBearerToken(javax.servlet.http.HttpServletRequest) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122 incomingBranch=None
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

### [3] role=controller depth=1 class=com.shy.server.AiAgentServer sig=resolveAdminType(com.shy.common.auth.entity.AccessToken) file=xhy-api/src/main/java/com/shy/server/AiAgentServer.java#L109-L116 incomingBranch=None
```java
 109:     /**
 110:      * 从登录态里取管理员类型。
 111:      * token 不存在 / 非后台登录主体（如小程序会员身份）时返回 null。
 112:      */
 113:     private Integer resolveAdminType(AccessToken accessToken) {
 114:         XhyPrincipal principal = resolvePrincipal(accessToken);
 115:         return principal == null ? null : principal.getIsAdmin();
 116:     }
```

### [4] role=controller depth=2 class=com.shy.server.AiAgentServer sig=resolvePrincipal(com.shy.common.auth.entity.AccessToken) file=xhy-api/src/main/java/com/shy/server/AiAgentServer.java#L95-L107 incomingBranch=None
```java
  95:     /**
  96:      * 从登录态里取管理员主体（非后台登录主体/小程序会员身份时返回 null）。
  97:      */
  98:     private XhyPrincipal resolvePrincipal(AccessToken accessToken) {
  99:         if (accessToken == null || accessToken.getAuthentication() == null) {
 100:             return null;
 101:         }
 102:         PrincipalAuthenticationToken authentication = accessToken.getAuthentication();
 103:         if (!(authentication.getPrincipal() instanceof XhyPrincipal)) {
 104:             return null;
 105:         }
 106:         return (XhyPrincipal) authentication.getPrincipal();
 107:     }
```
