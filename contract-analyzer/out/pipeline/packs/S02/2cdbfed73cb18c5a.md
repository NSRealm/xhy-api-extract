# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2cdbfed73cb18c5a`
- routeId: `2cdbfed73cb18c5a`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/pcWeb/company/getIndustryList`
- resolvedPath: `/pcWeb/company/getIndustryList`
- controller: `PcCompanyController`
- handlerSignature: `com.shy.pcWeb.controller.PcCompanyController#getIndustryList(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/pcWeb/controller/PcCompanyController.java`
- handlerSummary: 菜单栏--获取行业分类
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.domain-mapping-api] 官网域名映射租户/站点注入（xhy-api @DomainMapping）；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L65-L67`、`xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L34-L70`、`xhy-api/src/main/java/com/shy/pcWeb/config/ShIdDomainMappingResolver.java#L29-L145`、`xhy-api/src/main/java/com/shy/pcWeb/config/anno/DomainMapping.java#L14-L17`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| mappingShId | context | java.lang.Integer | False |  | pcWeb.domainShId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, zp_member_industry
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=companyMapper.getUsedTags(mappingShId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L419 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L496-504
- #2 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=companyMapper.getUsedTags(mappingShId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L419 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L496-504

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
- 0, 426

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.pcWeb.controller.PcCompanyController sig=getIndustryList(java.lang.Integer) file=xhy-api/src/main/java/com/shy/pcWeb/controller/PcCompanyController.java#L70-L75 incomingBranch=None
```java
  70:     @GetMapping("getIndustryList")
  71:     @Operation(summary="菜单栏--获取行业分类")
  72:     public Object getIndustryList( @DomainMapping Integer mappingShId) {
  73:         List<XhyClassification> tagList = MemberCompanyService.getUsedTags(mappingShId);
  74:         return ResponseUtil.ok(tagList);
  75:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberCompanyServiceImpl sig=getUsedTags(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L109-L112 incomingBranch=None
```java
 109:     @Override
 110:     public List<XhyClassification> getUsedTags(Integer mappingShId) {
 111:         return memberCompanyQueryService.getUsedTags(mappingShId);
 112:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=getUsedTags(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L417-L420 incomingBranch=None
```java
 417:     @Override
 418:     public List<XhyClassification> getUsedTags(Integer mappingShId) {
 419:         return companyMapper.getUsedTags(mappingShId);
 420:     }
```
