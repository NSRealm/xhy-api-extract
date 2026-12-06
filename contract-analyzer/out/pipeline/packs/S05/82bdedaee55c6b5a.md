# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::82bdedaee55c6b5a`
- routeId: `82bdedaee55c6b5a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/cert/memberCertList`
- resolvedPath: `/mina/wx/cert/memberCertList`
- controller: `WxCertController`
- handlerSignature: `com.shy.wx.controller.WxCertController#memberCertsForCertCenter(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java`
- handlerSummary: 查询所有证书
- handlerDoc: 证书中心改版新接口，查询所有证书
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [masking.desensitization-data] 响应数据脱敏拦截器与 Jackson 字段脱敏；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L45`、`xhy-common/src/main/java/com/shy/common/interceptor/DesensitizationContextInterceptor.java#L20-L58`、`xhy-common/src/main/java/com/shy/common/annotation/DesensitizationData.java#L16-L25`、`xhy-common/src/main/java/com/shy/common/annotation/Desensitization.java#L18-L25`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |
| keyword | query | java.lang.String | False |  |  |
| classificationId | query | java.lang.Integer | False |  |  |
| certId | query | java.lang.Integer | False |  |  |
| version | query | java.lang.Integer | False | 1 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L623`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_global_config, xhy_member, zp_cert, zp_member_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L503 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberCertMapper.getExpiredMemberCert(shId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L632 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L254-266
- #3 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L124 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=xhyGlobalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L597 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L622 if (globalConfig == null) | snippet=new ValidateException("未找到配置信息！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L623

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

### [1] role=controller depth=0 class=com.shy.wx.controller.WxCertController sig=memberCertsForCertCenter(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L68-L88 incomingBranch=None
```java
  68:     /**
  69:      * 证书中心改版新接口，查询所有证书
  70:      *
  71:      * @since 2.7.6
  72:      */
  73:     @GetMapping("memberCertList")
  74:     @DesensitizationData
  75:     @Operation(summary = "查询所有证书")
  76:     public Object memberCertsForCertCenter(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
  77:                                            @RequestParam(defaultValue = "10") Integer size,
  78:                                            String keyword, Integer classificationId, Integer certId,
  79:                                            @RequestParam(defaultValue = "1") Integer version) {
  80:         if (version == 1) {
  81:             return ResponseUtil.levelUp();
  82:         }
  83:         List<ZpMemberCert> memberCerts = certService.getMemberCertsForWxCertCenter(shId, keyword, classificationId, page, size, certId);
  84:         Map<String, Object> map = new HashMap<>(2);
  85:         map.put("list", memberCerts);
  86:         map.put("size", PageInfo.of(memberCerts).getTotal());
  87:         return ResponseUtil.ok(map);
  88:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=getMemberCertsForWxCertCenter(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L478-L482 incomingBranch=None
```java
 478:     @Override
 479:     public List<ZpMemberCert> getMemberCertsForWxCertCenter(Integer shId, String keyword, Integer classificationId, Integer page, Integer size, Integer certId) {
 480:         List<Long> hiddenMemberCert = getHiddenMemberCert(shId, null);
 481:         return memberCertService.getMemberCertsForWxCertCenter(shId, keyword, classificationId, page, size, certId, hiddenMemberCert);
 482:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.CertServiceImpl sig=getHiddenMemberCert(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L173-L176 incomingBranch=None
```java
 173:     @Override
 174:     public List<Long> getHiddenMemberCert(Integer shId, Integer certId) {
 175:         return memberCertQueryService.getHiddenMemberCert(shId, certId);
 176:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.MemberCertServiceImpl sig=getMemberCertsForWxCertCenter(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L472-L506 incomingBranch=None
```java
 472:     @Override
 473:     public List<ZpMemberCert> getMemberCertsForWxCertCenter(Integer shId, String keyword, Integer classificationId,
 474:                                                             Integer page, Integer size, Integer certId, List<Long> hiddenMemberCert) {
 475:         List<ZpCert> certs = certTemplateService.certList(shId, null, null, classificationId);
 476:         if (certs.isEmpty()) {
 477:             return new ArrayList<>();
 478:         }
 479:         List<Integer> certIds = certs.stream().map(ZpCert::getId).collect(Collectors.toList());
 480:         PageHelper.startPage(page, size);
 481:         ZPExample example = new ZPExample(ZpMemberCert.class);
 482:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 483:                 .andEqualTo("auditStatus", 1)
 484:                 .andEqualTo("awardStatus", 1)
 485:                 .andEqualTo("invalid", 0)
 486:                 .andEqualTo("online", 1)
 487:                 .andEqualTo("deleted", 0)
 488:                 .andNotEqualTo("certImg", "");
 489:         if (StringUtils.isNotBlank(keyword)) {
 490:             Example.Criteria criteria1 = example.and().andLike("username", "%" + keyword + "%")
 491:                     .orLike("companyName", "%" + keyword + "%");
 492:             example.and(criteria1);
 493:         }
 494:         if (CollUtil.isNotEmpty(hiddenMemberCert)) {
 495:             criteria.andNotIn("id", hiddenMemberCert);
 496:         }
 497:         if (certId != null) {
 498:             criteria.andEqualTo("certId", certId);
 499:         } else {
 500:             criteria.andIn("certId", certIds);
 501:         }
 502:         example.setOrderByClause("award_time desc,id desc");
 503:         List<ZpMemberCert> memberCerts = memberCertMapper.selectByExample(example);
 504:         setCertName(memberCerts);
 505:         return memberCerts;
 506:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=getHiddenMemberCert(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L619-L633 incomingBranch=None
```java
 619:     @Override
 620:     public List<Long> getHiddenMemberCert(Integer shId, Integer certId) {
 621:         GlobalConfigBo globalConfig = chamberConfigReadSpi.getGlobalConfig(shId);
 622:         if (globalConfig == null) {
 623:             throw new ValidateException("未找到配置信息！");
 624:         }
 625:         if (oweFeeDisplay(shId)) {
 626:             return null;
 627:         }
 628:         if (certId != null && !certId.equals(globalConfig.getDefaultCompanyCert())
 629:                 && !certId.equals(globalConfig.getDefaultPersonalCert())) {
 630:             return null;
 631:         }
 632:         return memberCertMapper.getExpiredMemberCert(shId);
 633:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L110-L125 incomingBranch=None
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

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberCertServiceImpl sig=setCertName(java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1061-L1073 incomingBranch=None
```java
1061:     private void setCertName(List<ZpMemberCert> memberCerts) {
1062:         if (memberCerts.isEmpty()) {
1063:             return;
1064:         }
1065:         List<Integer> certIds = memberCerts.stream().map(ZpMemberCert::getCertId).distinct().collect(Collectors.toList());
1066:         Map<Integer, ZpCert> certMap = certTemplateService.getCertByIds(certIds);
1067:         memberCerts.forEach(e -> {
1068:             ZpCert cert = certMap.get(e.getCertId());
1069:             if (cert != null) {
1070:                 e.setCertName(cert.getCertName());
1071:             }
1072:         });
1073:     }
```

### [8] role=service depth=4 class=com.shy.db.chamber.spi.ChamberConfigReadSpiImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29 incomingBranch=None
```java
  17:     @Override
  18:     public GlobalConfigBo getGlobalConfig(Integer shId) {
  19:         if (shId == null) {
  20:             return null;
  21:         }
  22:         XhyGlobalConfig globalConfig = xhyGlobalConfigMapper.selectByPrimaryKey(shId);
  23:         if (globalConfig == null) {
  24:             return null;
  25:         }
  26:         GlobalConfigBo bo = new GlobalConfigBo();
  27:         BeanUtils.copyProperties(globalConfig, bo);
  28:         return bo;
  29:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=oweFeeDisplay(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L614-L617 incomingBranch=None
```java
 614:     private boolean oweFeeDisplay(Integer shId) {
 615:         GlobalConfigBo config = chamberConfigReadSpi.getGlobalConfig(shId);
 616:         return config != null && config.getCertConfig() != null && config.getCertConfig().isOweFeeDisplay();
 617:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertByIds(java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L590-L599 incomingBranch=None
```java
 590:     @Override
 591:     public Map<Integer, ZpCert> getCertByIds(List<Integer> certIds) {
 592:         if (CollUtil.isEmpty(certIds)) {
 593:             return new HashMap<>(0);
 594:         }
 595:         ZPExample example = new ZPExample(ZpCert.class);
 596:         example.or().andIn("id", certIds).andEqualTo("deleted", 0);
 597:         List<ZpCert> certs = certMapper.selectByExample(example);
 598:         return certs.stream().collect(Collectors.toMap(ZpCert::getId, e -> e));
 599:     }
```
