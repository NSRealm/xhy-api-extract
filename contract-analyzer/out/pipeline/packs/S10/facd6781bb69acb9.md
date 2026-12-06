# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::facd6781bb69acb9`
- routeId: `facd6781bb69acb9`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/point/deleteRule`
- resolvedPath: `/admin/point/deleteRule`
- controller: `AdminUserPointController`
- handlerSignature: `com.shy.admin.controller.AdminUserPointController#deleteRule(java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminUserPointController.java`
- handlerSummary: 删除积分规则
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | queryOrForm | java.lang.Integer | True |  |  |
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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L260`、`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L266`、`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L244`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L260`、`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L266`、`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L244`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_global_score_config, xhy_point_relation, xhy_point_rule_new
- tablesWritten: xhy_point_rule_new

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_global_score_config | operation=scoreConfigMapper.selectByPrimaryKey(pointRule.getShId()) | branch=L259 else !(CollUtil.isNotEmpty(relations)) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L262 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=xhy_point_rule_new | operation=pointRuleMapper.logicDeleteById(id) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L269 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_point_rule_new | operation=pointRuleMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L242 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L252 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L259 if (CollUtil.isNotEmpty(relations)) | snippet=new ValidateException("当前规则正在被使用，不能删除") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L260
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L263 if (id.equals(scoreConfig.getArticleLikes()) || id.equals(scoreConfig.getArticleView()) || id.equals(sco...) | snippet=new ValidateException("当前规则正在被使用，不能删除") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L266
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L243 if (pointRule == null || Boolean.TRUE.equals(pointRule.getDeleted())) | snippet=new ValidateException("积分规则不存在！") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L244

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_point_rule_new ← operation=pointRuleMapper.logicDeleteById(id) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L269

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminUserPointController sig=deleteRule(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminUserPointController.java#L145-L150 incomingBranch=None
```java
 145:     @PostMapping("deleteRule")
 146:     @Operation(summary = "删除积分规则")
 147:     public Object deleteRule(@RequestParam Integer id, @RequestShId Integer shId) {
 148:         userPointService.deleteRule(id, shId);
 149:         return ResponseUtil.ok();
 150:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserPointServiceImpl sig=deleteRule(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L255-L270 incomingBranch=None
```java
 255:     @Override
 256:     public void deleteRule(Integer id, Integer shId) {
 257:         XhyPointRule pointRule = getRuleDetail(id, shId);
 258:         List<XhyPointRelation> relations = findByRuleId(pointRule.getShId(), id);
 259:         if (CollUtil.isNotEmpty(relations)) {
 260:             throw new ValidateException("当前规则正在被使用，不能删除");
 261:         } else {
 262:             XhyGlobalScoreConfig scoreConfig = scoreConfigMapper.selectByPrimaryKey(pointRule.getShId());
 263:             if (id.equals(scoreConfig.getArticleLikes()) || id.equals(scoreConfig.getArticleView()) || id.equals(scoreConfig.getComment())
 264:                     || id.equals(scoreConfig.getLogin()) || id.equals(scoreConfig.getMemberPay()) || id.equals(scoreConfig.getMemberCardConcat())
 265:                     || id.equals(scoreConfig.getSupplyDemand()) || id.equals(scoreConfig.getDonate())) {
 266:                 throw new ValidateException("当前规则正在被使用，不能删除");
 267:             }
 268:         }
 269:         pointRuleMapper.logicDeleteById(id);
 270:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserPointServiceImpl sig=getRuleDetail(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L240-L247 incomingBranch=None
```java
 240:     @Override
 241:     public XhyPointRule getRuleDetail(Integer id, Integer shId) {
 242:         XhyPointRule pointRule = pointRuleMapper.selectByPrimaryKeyWithTenant(id, shId);
 243:         if (pointRule == null || Boolean.TRUE.equals(pointRule.getDeleted())) {
 244:             throw new ValidateException("积分规则不存在！");
 245:         }
 246:         return pointRule;
 247:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.UserPointServiceImpl sig=findByRuleId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L249-L253 incomingBranch=None
```java
 249:     public List<XhyPointRelation> findByRuleId(Integer shId, Integer ruleId) {
 250:         ZPExample example = new ZPExample(XhyPointRelation.class);
 251:         example.or().andEqualTo("shId", shId).andEqualTo("pointRuleId", ruleId).andEqualTo("deleted", false);
 252:         return pointRelationMapper.selectByExample(example);
 253:     }
```
