# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9a561cfd9aef5ab2`
- routeId: `9a561cfd9aef5ab2`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/admin/practitionerType/getTypeInfo`
- resolvedPath: `/admin/practitionerType/getTypeInfo`
- controller: `AdminPractitionerTypeController`
- handlerSignature: `com.shy.admin.controller.AdminPractitionerTypeController#getTypeInfo(java.lang.Long,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerTypeController.java`
- handlerSummary: 按 id 读类型+从业配置（含是否已开登记）
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| typeId | query | java.lang.Long | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_practitioner_type_config, zp_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=configMapper.getTypeInfo(practitionerType) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #2 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=configMapper.getTypeInfo(practitionerType) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #3 | kind=read | sqlOp=SELECT | table=zp_cert | operation=configMapper.getTypeInfo(practitionerType) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #4 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=actorTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId) | branch=L94 if (shId != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L87 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(typeId == null,"类型 id 不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(shId == null,"协会 id 不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(dbType == null,"类型不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319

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
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminPractitionerTypeController sig=getTypeInfo(java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerTypeController.java#L58-L63 incomingBranch=None
```java
  58:     @GetMapping("getTypeInfo")
  59:     @Operation(summary = "按 id 读类型+从业配置（含是否已开登记）")
  60:     public Object getTypeInfo(@RequestParam Long typeId, @RequestShId Integer shId) {
  61:         ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(typeId, shId);
  62:         return ResponseUtil.ok(typeInfo);
  63:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeInfo(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99 incomingBranch=None
```java
  89:     @Override
  90:     public ActorTypeVo getTypeInfo(Long practitionerType, Integer shId) {
  91:         if (practitionerType == null) {
  92:             return null;
  93:         }
  94:         if (shId != null) {
  95:             // 先按租户确认类型归属；类型不存在/不属于当前租户时不返回配置
  96:             loadActorType(practitionerType, shId);
  97:         }
  98:         return configMapper.getTypeInfo(practitionerType);
  99:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=loadActorType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L310-L321 incomingBranch=L94 if (shId != null)
```java
 310:     /**
 311:      * 读类型自身（{@code xhy_actor_type}）：配置行的 shId 与"登记表单主体枚举"都要用它。
 312:      * 类型不存在或不属于该协会时直接抛，避免跨租户写配置。
 313:      */
 314:     private XhyActorType loadActorType(Long typeId, Integer shId) {
 315:         AssertUtils.error(typeId == null, "类型 id 不能为空！");
 316:         AssertUtils.error(shId == null, "协会 id 不能为空！");
 317:         // 租户条件下推 SQL，不再先按主键取回后在内存比对 shId
 318:         XhyActorType dbType = actorTypeService.getById(typeId, shId);
 319:         AssertUtils.error(dbType == null, "类型不存在！");
 320:         return dbType;
 321:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.ActorTypeServiceImpl sig=getById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L82-L90 incomingBranch=L94 if (shId != null)
```java
  82:     @Override
  83:     public XhyActorType getById(Long typeId, Integer shId) {
  84:         if (typeId == null || shId == null) {
  85:             return null;
  86:         }
  87:         XhyActorType dbType = actorTypeMapper.selectByPrimaryKeyWithTenant(typeId, shId);
  88:         // 已软删视为不存在，与单参 getById 口径一致
  89:         return dbType == null || Boolean.TRUE.equals(dbType.getDeleted()) ? null : dbType;
  90:     }
```
