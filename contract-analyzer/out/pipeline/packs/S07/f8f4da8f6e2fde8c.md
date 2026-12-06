# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::f8f4da8f6e2fde8c`
- routeId: `f8f4da8f6e2fde8c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/cert/certList`
- resolvedPath: `/admin/cert/certList`
- controller: `AdminCertController`
- handlerSignature: `com.shy.admin.controller.AdminCertController#certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java`
- handlerSummary: 证书模板列表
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
| type | query | java.lang.Integer | False |  |  |
| keyword | query | java.lang.String | False |  |  |
| auditType | query | java.lang.Integer | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_cert_audit, xhy_point_relation, zp_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_cert_audit | operation=certAuditMapper.getCertList(shId,auditType,type,keyword) | branch=L714 if (auditType != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L715 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/XhyCertAuditMapper.xml#L63-78 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certAuditMapper.getCertList(shId,auditType,type,keyword) | branch=L714 if (auditType != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L715 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/XhyCertAuditMapper.xml#L63-78 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_cert_audit | operation=certAuditMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L96 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByExample(example) | branch=L714 else !(auditType != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L124 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L591 | via=SelectByExampleMapper.selectByExample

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
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminCertController sig=certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L81-L86 incomingBranch=None
```java
  81:     @GetMapping("certList")
  82:     @Operation(summary = "证书模板列表")
  83:     public Object certList(@RequestShId Integer shId, Integer type, String keyword,Integer auditType) {
  84:         List<ZpCert> cert = certService.getCertListWithProcess(shId, type, keyword, auditType);
  85:         return ResponseUtil.ok(cert);
  86:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=getCertListWithProcess(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L296-L299 incomingBranch=None
```java
 296:     @Override
 297:     public List<ZpCert> getCertListWithProcess(Integer shId, Integer type, String keyword, Integer auditType) {
 298:         return certTemplateService.getCertListWithProcess(shId, type, keyword, auditType);
 299:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertListWithProcess(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L711-L723 incomingBranch=None
```java
 711:     @Override
 712:     public List<ZpCert> getCertListWithProcess(Integer shId, Integer type, String keyword, Integer auditType) {
 713:         List<ZpCert> certList;
 714:         if (auditType != null) {
 715:             certList = certAuditMapper.getCertList(shId, auditType, type, keyword);
 716:         } else {
 717:             certList = getCertByShId(shId, type, keyword);
 718:         }
 719:         List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
 720:         Map<Integer, List<XhyCertAudit>> auditMap = certAuditService.getByCertIds(shId, certIds);
 721:         certList.forEach(e -> e.setAuditInfos(auditMap.get(e.getId())));
 722:         return certList;
 723:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertByShId(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L105-L108 incomingBranch=L714 else !(auditType != null)
```java
 105:     @Override
 106:     public List<ZpCert> getCertByShId(Integer shId, Integer type, String keyword) {
 107:         return certList(shId, type, keyword, null);
 108:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.CertAuditServiceImpl sig=getByCertIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L87-L104 incomingBranch=None
```java
  87:     @Override
  88:     public Map<Integer, List<XhyCertAudit>> getByCertIds(Integer shId, List<Integer> certIds) {
  89:         if (certIds.isEmpty()) {
  90:             return Collections.emptyMap();
  91:         }
  92:         ZPExample example = new ZPExample(XhyCertAudit.class);
  93:         example.and().andIn("certId", certIds)
  94:                 .andEqualTo("shId", shId)
  95:                 .andEqualTo("deleted", false);
  96:         List<XhyCertAudit> certAudits = certAuditMapper.selectByExample(example);
  97:         if (certAudits.isEmpty()) {
  98:             return Collections.emptyMap();
  99:         }
 100:         Map<Long, Integer> map = userPointService.findBySubjectIds(certIds, UserPointEnum.CERT_COMMIT.getAutoType());
 101:         certAudits.forEach(e -> e.setPointRule(map.get(e.getCertId().longValue())));
 102: 
 103:         return certAudits.stream().collect(Collectors.groupingBy(XhyCertAudit::getCertId));
 104:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L110-L125 incomingBranch=L714 else !(auditType != null)
```java
 110:     @Override
 111:     public List<ZpCert> certList(Integer shId, Integer type, String keyword, Integer classificationId) {
 112:         ZPExample example = new ZPExample(ZpCert.class);
 113:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 114:         if (type != null) {
 115:             criteria.andEqualTo("type", type);
 116:         }
 117:         if (StringUtils.isNotBlank(keyword)) {
 118:             criteria.andLike("certName", "%" + keyword + "%");
 119:         }
 120:         if (classificationId != null) {
 121:             criteria.andEqualTo("classificationId", classificationId);
 122:         }
 123:         example.setOrderByClause("create_time desc");
 124:         return certMapper.selectByExample(example);
 125:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.UserPointServiceImpl sig=findBySubjectIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L586-L592 incomingBranch=None
```java
 586:     @Override
 587:     public Map<Long,Integer> findBySubjectIds(List<? extends Number> subjectIds, Integer subjectType) {
 588:         ZPExample example = new ZPExample(XhyPointRelation.class);
 589:         example.and().andIn("subjectId", subjectIds)
 590:                 .andEqualTo("subjectType", subjectType).andEqualTo("deleted", false);
 591:         return pointRelationMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyPointRelation::getSubjectId, XhyPointRelation::getPointRuleId));
 592:     }
```
