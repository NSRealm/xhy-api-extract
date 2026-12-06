# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ebdb12c6cf5d559b`
- routeId: `ebdb12c6cf5d559b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/cert/getCertApplyFee`
- resolvedPath: `/mina/wx/cert/getCertApplyFee`
- controller: `WxCertController`
- handlerSignature: `com.shy.wx.controller.WxCertController#getCertApplyFee(java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java`
- handlerSummary: 获取待申领证书的费用
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| mcId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, zp_cert, zp_member_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByPrimaryKey(mcId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L998 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(memberCert.getCertId()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1002 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L848 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(cert == null,"未找到证书模板！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849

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
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxCertController sig=getCertApplyFee(java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L312-L317 incomingBranch=None
```java
 312:     @GetMapping("getCertApplyFee")
 313:     @Operation(summary = "获取待申领证书的费用")
 314:     public Object getCertApplyFee(@RequestParam Long mcId) {
 315:         BigDecimal certFee = certService.getMemberCertFee(mcId);
 316:         return ResponseUtil.ok(certFee);
 317:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=getMemberCertFee(java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L110-L113 incomingBranch=None
```java
 110:     @Override
 111:     public BigDecimal getMemberCertFee(Long mcId) {
 112:         return memberCertService.getMemberCertFee(mcId);
 113:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberCertServiceImpl sig=getMemberCertFee(java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L996-L1012 incomingBranch=None
```java
 996:     @Override
 997:     public BigDecimal getMemberCertFee(Long mcId) {
 998:         ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(mcId);
 999:         if (memberCert == null || memberCert.getDeleted()) {
1000:             return BigDecimal.ZERO;
1001:         }
1002:         ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
1003:         if (memberCert.getCertLevel() == null) {
1004:             return cert.getCertFee();
1005:         }
1006:         List<FormOption> levelList = certTemplateService.getCertLevelsByCertId(memberCert.getShId(), memberCert.getCertId());
1007:         if (levelList == null || levelList.isEmpty()) {
1008:             return cert.getCertFee();
1009:         }
1010:         FormOption level = levelList.stream().filter(e -> e.getV() != null && e.getV().intValue() == memberCert.getCertLevel()).findAny().orElse(null);
1011:         return level == null || level.getF() == null ? cert.getCertFee() : level.getF();
1012:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertLevelsByCertId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L449-L456 incomingBranch=None
```java
 449:     @Override
 450:     public List<FormOption> getCertLevelsByCertId(Integer shId, Integer certId) {
 451:         XhyFormField levelPermit = getLevelPermitField(certId, shId);
 452:         if (levelPermit == null) {
 453:             return new ArrayList<>(0);
 454:         }
 455:         return levelPermit.getOption();
 456:     }
```

### [5] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getLevelPermitField(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L846-L851 incomingBranch=None
```java
 846:     @Override
 847:     public XhyFormField getLevelPermitField(Integer certId, Integer shId) {
 848:         ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
 849:         AssertUtils.error(cert == null, "未找到证书模板！");
 850:         return formService.getFieldByProperty(cert.getShId(), cert.getFormId(), CERT_LEVEL.getFieldProperty());
 851:     }
```

### [6] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByProperty(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1586-L1590 incomingBranch=None
```java
1586:     @Override
1587:     public XhyFormField getFieldByProperty(Integer shId, Long formId, String fieldProperty) {
1588:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1589:         return formQueryService.getFieldByProperty(shId, formId, fieldProperty);
1590:     }
```

### [7] role=service depth=6 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFieldByProperty(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L100-L107 incomingBranch=None
```java
 100:     @Override
 101:     public XhyFormField getFieldByProperty(Integer shId, Long formId, String fieldProperty) {
 102:         // 与 FormServiceImpl#getFieldByProperty 逐字一致
 103:         ZPExample example = new ZPExample(XhyFormField.class);
 104:         example.and().andEqualTo("shId", shId).andEqualTo("formId", formId)
 105:                 .andEqualTo("fieldProperty", fieldProperty).andEqualTo("deleted", 0);
 106:         return fieldMapper.selectByExampleLimitOne(example);
 107:     }
```
