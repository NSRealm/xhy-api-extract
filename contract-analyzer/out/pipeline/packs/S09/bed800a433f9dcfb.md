# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bed800a433f9dcfb`
- routeId: `bed800a433f9dcfb`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/periodical/updatePeriodical`
- resolvedPath: `/admin/periodical/updatePeriodical`
- controller: `AdminPeriodicalController`
- handlerSignature: `com.shy.admin.controller.AdminPeriodicalController#updatePeriodical(com.shy.db.entity.ZpPeriodical,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminPeriodicalController.java`
- handlerSummary: 编辑会刊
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
| record | modelAttribute | com.shy.db.entity.ZpPeriodical | False |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 443 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L259`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L259`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_periodical
- tablesWritten: zp_periodical

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_periodical | operation=periodicalMapper.updateByPrimaryKeySelective(record) | branch=L133 if (shId == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L128 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=read | sqlOp=SELECT | table=zp_periodical | operation=periodicalMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L257 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L258 if (periodical == null || Objects.equals(periodical.getDeleted(),1)) | snippet=new ValidateException("会刊不存在！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L259

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_periodical ← operation=periodicalMapper.updateByPrimaryKeySelective(record) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L128；branch=L133 if (shId == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminPeriodicalController sig=updatePeriodical(com.shy.db.entity.ZpPeriodical,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPeriodicalController.java#L59-L69 incomingBranch=None
```java
  59:     @PostMapping("/updatePeriodical")
  60:     @Operation(summary = "编辑会刊")
  61:     public Object updatePeriodical(ZpPeriodical record, @RequestShId Integer shId) {
  62:         if (record.getId() == null) {
  63:             return ResponseUtil.badArgument();
  64:         }
  65: 
  66:         record.setConsoleFlag(1);
  67:         Integer result = periodicalService.updateRecord(record, shId);
  68:         return ResponseUtil.ok(result);
  69:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PeriodicalServiceImpl sig=updateRecord(com.shy.db.entity.ZpPeriodical,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L131-L139 incomingBranch=None
```java
 131:     @Override
 132:     public Integer updateRecord(ZpPeriodical record, Integer shId) {
 133:         if (shId == null) {
 134:             return updateRecord(record);
 135:         }
 136:         requirePeriodical(record.getId(), shId);
 137:         record.setShId(shId);
 138:         return updateRecord(record);
 139:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PeriodicalServiceImpl sig=updateRecord(com.shy.db.entity.ZpPeriodical) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L126-L129 incomingBranch=L133 if (shId == null)
```java
 126:     @Override
 127:     public Integer updateRecord(ZpPeriodical record) {
 128:         return periodicalMapper.updateByPrimaryKeySelective(record);
 129:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.PeriodicalServiceImpl sig=requirePeriodical(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L253-L261 incomingBranch=None
```java
 253:     /**
 254:      * 管理端会刊操作统一按 id + sh_id 校验归属。
 255:      */
 256:     private void requirePeriodical(Long id, Integer shId) {
 257:         ZpPeriodical periodical = periodicalMapper.selectByPrimaryKeyWithTenant(id, shId);
 258:         if (periodical == null || Objects.equals(periodical.getDeleted(), 1)) {
 259:             throw new ValidateException("会刊不存在！");
 260:         }
 261:     }
```
