# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::becaf324caa9808c`
- routeId: `becaf324caa9808c`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/banquet/updateResource`
- resolvedPath: `/admin/banquet/updateResource`
- controller: `AdminActivityBanquetController`
- handlerSignature: `com.shy.admin.controller.AdminActivityBanquetController#updateResource(java.lang.Integer,com.shy.db.entity.ZpActivityResource)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java`
- handlerSummary: 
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
| resource | modelAttribute | com.shy.db.entity.ZpActivityResource | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260`、`xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, zp_activity_resource
- tablesWritten: zp_activity_resource

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_activity_resource | operation=activityResourceMapper.updateByPrimaryKeySelective(resource) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L588 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=activityResourceMapper.selectByPrimaryKeyWithTenant(resourceId,shId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L617 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKeyWithTenant(activityId,shId) | branch=L53 if (resource.getActivityId() != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L892 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L259 if (resource == null) | snippet=new ValidateException("资源不存在！") | ev=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L260
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L282 if (activityService.getByIdAndShId(activityId,shId) == null) | snippet=new ValidateException("活动不存在！") | ev=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L283

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_activity_resource ← operation=activityResourceMapper.updateByPrimaryKeySelective(resource) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L588

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityBanquetController sig=updateResource(java.lang.Integer,com.shy.db.entity.ZpActivityResource) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L50-L59 incomingBranch=None
```java
  50:     @PostMapping("updateResource")
  51:     public Object updateResource(@RequestShId Integer shId, @Validated(Valid.Update.class) ZpActivityResource resource) {
  52:         requireResource(resource.getId(), shId);
  53:         if (resource.getActivityId() != null) {
  54:             requireActivity(resource.getActivityId(), shId);
  55:         }
  56:         resource.setShId(shId);
  57:         activityResourceService.updateResource(resource);
  58:         return ResponseUtil.ok();
  59:     }
```

### [2] role=controller depth=1 class=com.shy.admin.controller.AdminActivityBanquetController sig=requireResource(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L254-L263 incomingBranch=None
```java
 254:     /**
 255:      * 资源必须属于当前租户，避免仅凭 resourceId 跨协会读写。
 256:      */
 257:     private ZpActivityResource requireResource(Integer resourceId, Integer shId) {
 258:         ZpActivityResource resource = activityResourceService.getResourceById(resourceId, shId);
 259:         if (resource == null) {
 260:             throw new ValidateException("资源不存在！");
 261:         }
 262:         return resource;
 263:     }
```

### [3] role=controller depth=1 class=com.shy.admin.controller.AdminActivityBanquetController sig=requireActivity(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityBanquetController.java#L281-L285 incomingBranch=L53 if (resource.getActivityId() != null)
```java
 281:     private void requireActivity(Integer activityId, Integer shId) {
 282:         if (activityService.getByIdAndShId(activityId, shId) == null) {
 283:             throw new ValidateException("活动不存在！");
 284:         }
 285:     }
```

### [4] role=service depth=1 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=updateResource(com.shy.db.entity.ZpActivityResource) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L585-L589 incomingBranch=None
```java
 585:     @Override
 586:     public void updateResource(ZpActivityResource resource) {
 587:         resource.setUpdateTime(new Date());
 588:         activityResourceMapper.updateByPrimaryKeySelective(resource);
 589:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=getResourceById(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L611-L618 incomingBranch=None
```java
 611:     @Override
 612:     public ZpActivityResource getResourceById(Integer resourceId, Integer shId) {
 613:         if (resourceId == null || shId == null) {
 614:             return null;
 615:         }
 616:         // 按资源主键 + 租户查，避免仅凭 resourceId 读到其他协会的宴会资源
 617:         return activityResourceMapper.selectByPrimaryKeyWithTenant(resourceId, shId);
 618:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=getByIdAndShId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L887-L893 incomingBranch=L53 if (resource.getActivityId() != null)
```java
 887:     @Override
 888:     public XhyActivity getByIdAndShId(Integer activityId, Integer shId) {
 889:         if (activityId == null || shId == null) {
 890:             return null;
 891:         }
 892:         return activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
 893:     }
```
