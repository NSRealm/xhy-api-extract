# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::8fa9fe727fa9bf8d`
- routeId: `8fa9fe727fa9bf8d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/cert/searchCert`
- resolvedPath: `/mina/wx/cert/searchCert`
- controller: `WxCertController`
- handlerSignature: `com.shy.wx.controller.WxCertController#searchCert(java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java`
- handlerSummary: 根据证书编号或者身份证号码获取搜索证书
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
| certNo | query | java.lang.String | False |  |  |
| idCard | query | java.lang.String | False |  |  |
| username | query | java.lang.String | False |  |  |
| shId | query | java.lang.Integer | True |  |  |
| searchType | query | java.lang.Integer | False | 2 |  |
| companyName | query | java.lang.String | False |  |  |
| certId | query | java.lang.Integer | False |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L672`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_global_config, xhy_member, zp_cert, zp_member_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L660 else !(certId == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L670 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L695 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByExample(example) | branch=L660 if (certId == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L785 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L597 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=xhyGlobalConfigMapper.selectByPrimaryKey(shId) | branch=L583 if (memberCertList != null && !memberCertList.isEmpty()) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getOweFeeMembersByCompanyIds(shId,companyIds) | branch=L598 if (!companyMap.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L765 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1110-1127 | dynamicTags=foreach
- #7 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getOweFeeMembersByUserIds(shId,userIds) | branch=L604 if (!userMap.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L770 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1129-1146 | dynamicTags=foreach

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L671 if (target == null || !shId.equals(target.getShId()) || !Boolean.TRUE.equals(target.getSearchShow())) | snippet=new ValidateException("该证书暂不支持查询") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L672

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
- 本接口共 5 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxCertController sig=searchCert(java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L161-L172 incomingBranch=None
```java
 161:     @GetMapping("searchCert")
 162:     @Operation(summary="根据证书编号或者身份证号码获取搜索证书")
 163:     @DesensitizationData
 164:     public Object searchCert(@RequestParam(required = false)  String certNo,
 165:                              @RequestParam(required = false)  String idCard,
 166:                              @RequestParam(required = false)  String username,
 167:                              @RequestParam  Integer shId,
 168:                              @RequestParam(required = false, defaultValue = "2")  Integer searchType,
 169:                              @RequestParam(required = false)  String companyName,
 170:                              @RequestParam(required = false) Integer certId) {
 171:         return ResponseUtil.ok(certService.searchCert(certNo, idCard, shId, companyName, username, searchType, certId));
 172:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=searchCert(java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L382-L395 incomingBranch=None
```java
 382:     /**
 383:      * 根据证书编号或者身份证号 查询证书
 384:      *
 385:      * @param certNo      证书编号
 386:      * @param idCard      身份证号
 387:      * @param shId        商会id
 388:      * @param companyName 公司名称
 389:      * @param username
 390:      * @return 证书信息列表
 391:      */
 392:     @Override
 393:     public List<ZpMemberCert> searchCert(String certNo, String idCard, Integer shId, String companyName, String username, Integer searchType, Integer certId) {
 394:         return memberCertQueryService.searchCert(certNo, idCard, shId, companyName, username, searchType, certId);
 395:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=searchCert(java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L374-L379 incomingBranch=None
```java
 374:     @Override
 375:     public List<ZpMemberCert> searchCert(String certNo, String idCard, Integer shId, String companyName, String username, Integer searchType, Integer certId) {
 376:         List<ZpMemberCert> resultList = memberCertService.searchCert(certNo, idCard, shId, companyName, username, searchType, certId);
 377:         dealOweFeeUser(shId, resultList);
 378:         return resultList;
 379:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.MemberCertServiceImpl sig=searchCert(java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L650-L698 incomingBranch=None
```java
 650:     @Override
 651:     public List<ZpMemberCert> searchCert(String certNo, String idCard, Integer shId, String companyName,
 652:                                          String username, Integer searchType, Integer certId) {
 653:         if (searchType == 2 && CommonUtil.isBlank(certNo) && CommonUtil.isBlank(idCard) && CommonUtil.isBlank(username)) {
 654:             return null;
 655:         }
 656:         if (searchType == 1 && (CommonUtil.isBlank(certNo) || CommonUtil.isBlank(companyName))) {
 657:             return null;
 658:         }
 659:         List<Integer> certIds;
 660:         if (certId == null) {
 661:             // 只查「对外可查」的模板：协会在控制台关掉某模板的开启查询后，官网/小程序都搜不到它的证书记录
 662:             List<ZpCert> certs = certTemplateService.getQueryableCertByShId(shId, searchType, null);
 663:             if (certs == null || certs.isEmpty()) {
 664:                 return null;
 665:             }
 666:             certIds = certs.stream().map(ZpCert::getId).collect(Collectors.toList());
 667:         } else {
 668:             // 指定模板时同样校验总闸：关闭「开启查询」或不属于当前协会时直接拦截并给出明确文案，
 669:             // 避免绕过查询入口（首页图标/分享链接带 certId）拉到已关闭或别家的证书
 670:             ZpCert target = certMapper.selectByPrimaryKey(certId);
 671:             if (target == null || !shId.equals(target.getShId()) || !Boolean.TRUE.equals(target.getSearchShow())) {
 672:                 throw new ValidateException("该证书暂不支持查询");
 673:             }
 674:             certIds = Collections.singletonList(certId);
 675:         }
 676:         ZPExample example = new ZPExample(ZpMemberCert.class);
 677:         example.and().andEqualTo("deleted", 0).andEqualTo("shId", shId)
 678:                 .andIn("certId", certIds)
 679:                 .andEqualTo("online", 1)
 680:                 .andEqualTo("invalid", 0)
 681:                 .andEqualTo("awardStatus", 1)
 682:                 .andEqualTo("auditStatus", 1);
 683:         if (CommonUtil.isNotBlank(idCard)) {
 684:             example.and().andEqualTo("idCard", idCard);
 685:         }
 686:         if (CommonUtil.isNotBlank(username)) {
 687:             example.and().andEqualTo("username", username);
 688:         }
 689:         if (CommonUtil.isNotBlank(certNo)) {
 690:             example.and().andEqualTo("certNo", certNo);
 691:         }
 692:         if (CommonUtil.isNotBlank(companyName)) {
 693:             example.and().andEqualTo("companyName", companyName);
 694:         }
 695:         List<ZpMemberCert> resultList = memberCertMapper.selectByExample(example);
 696:         setCertName(resultList);
 697:         return resultList;
 698:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=dealOweFeeUser(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L582-L612 incomingBranch=None
```java
 582:     private void dealOweFeeUser(Integer shId, List<ZpMemberCert> memberCertList) {
 583:         if (memberCertList != null && !memberCertList.isEmpty()) {
 584:             if (!oweFeeDisplay(shId)) {
 585:                 Map<Long, List<ZpMemberCert>> companyMap = new HashMap<>();
 586:                 Map<Long, List<ZpMemberCert>> userMap = new HashMap<>();
 587:                 for (ZpMemberCert memberCert : memberCertList) {
 588:                     if (memberCert.getCompanyId() > 0) {
 589:                         List<ZpMemberCert> memberCerts = companyMap.getOrDefault(memberCert.getCompanyId(), new ArrayList<>());
 590:                         memberCerts.add(memberCert);
 591:                         companyMap.put(memberCert.getCompanyId(), memberCerts);
 592:                     } else if (memberCert.getUserId() > 0) {
 593:                         List<ZpMemberCert> memberCerts = userMap.getOrDefault(memberCert.getUserId(), new ArrayList<>());
 594:                         memberCerts.add(memberCert);
 595:                         userMap.put(memberCert.getUserId(), memberCerts);
 596:                     }
 597:                 }
 598:                 if (!companyMap.isEmpty()) {
 599:                     List<Long> companyIds = memberFeeReadSpi.getOweFeeCompanyIds(shId, Lists.newArrayList(companyMap.keySet()));
 600:                     if (companyIds != null && !companyIds.isEmpty()) {
 601:                         companyIds.forEach(e -> memberCertList.removeAll(companyMap.get(e)));
 602:                     }
 603:                 }
 604:                 if (!userMap.isEmpty()) {
 605:                     List<Long> userIds = memberFeeReadSpi.getOweFeeUserIds(shId, Lists.newArrayList(userMap.keySet()));
 606:                     if (userIds != null && !userIds.isEmpty()) {
 607:                         userIds.forEach(e -> memberCertList.removeAll(userMap.get(e)));
 608:                     }
 609:                 }
 610:             }
 611:         }
 612:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getQueryableCertByShId(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L772-L786 incomingBranch=L660 if (certId == null)
```java
 772:     @Override
 773:     public List<ZpCert> getQueryableCertByShId(Integer shId, Integer type, String keyword) {
 774:         ZPExample example = new ZPExample(ZpCert.class);
 775:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 776:                 .andEqualTo("deleted", false)
 777:                 .andEqualTo("searchShow", true);
 778:         if (type != null) {
 779:             criteria.andEqualTo("type", type);
 780:         }
 781:         if (StringUtils.isNotBlank(keyword)) {
 782:             criteria.andLike("certName", "%" + keyword + "%");
 783:         }
 784:         example.setOrderByClause("create_time desc");
 785:         return certMapper.selectByExample(example);
 786:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.MemberCertServiceImpl sig=setCertName(java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1061-L1073 incomingBranch=None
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

### [8] role=service depth=4 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=oweFeeDisplay(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L614-L617 incomingBranch=L583 if (memberCertList != null && !memberCertList.isEmpty())
```java
 614:     private boolean oweFeeDisplay(Integer shId) {
 615:         GlobalConfigBo config = chamberConfigReadSpi.getGlobalConfig(shId);
 616:         return config != null && config.getCertConfig() != null && config.getCertConfig().isOweFeeDisplay();
 617:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.spi.MemberFeeReadSpiImpl sig=getOweFeeCompanyIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/spi/MemberFeeReadSpiImpl.java#L31-L34 incomingBranch=L598 if (!companyMap.isEmpty())
```java
  31:     @Override
  32:     public List<Long> getOweFeeCompanyIds(Integer shId, List<Long> companyIds) {
  33:         return memberService.getOweFeeMembersByCompanyIds(shId, companyIds);
  34:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.spi.MemberFeeReadSpiImpl sig=getOweFeeUserIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/spi/MemberFeeReadSpiImpl.java#L36-L39 incomingBranch=L604 if (!userMap.isEmpty())
```java
  36:     @Override
  37:     public List<Long> getOweFeeUserIds(Integer shId, List<Long> userIds) {
  38:         return memberService.getOweFeeMembersByUserIds(shId, userIds);
  39:     }
```

### [11] role=service depth=5 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertByIds(java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L590-L599 incomingBranch=None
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

### [12] role=service depth=5 class=com.shy.db.chamber.spi.ChamberConfigReadSpiImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29 incomingBranch=L583 if (memberCertList != null && !memberCertList.isEmpty())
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

### [13] role=service depth=5 class=com.shy.db.service.impl.MemberServiceImpl sig=getOweFeeMembersByCompanyIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L424-L432 incomingBranch=L598 if (!companyMap.isEmpty())
```java
 424:     /**
 425:      * 根据companyIds查询单位会员欠费信息，不考虑一人一费的情况
 426:      *
 427:      * @return 返回欠费的companyId列表
 428:      */
 429:     @Override
 430:     public List<Long> getOweFeeMembersByCompanyIds(Integer shId, List<Long> companyIds) {
 431:         return memberFeeService.getOweFeeMembersByCompanyIds(shId, companyIds);
 432:     }
```

### [14] role=service depth=5 class=com.shy.db.service.impl.MemberServiceImpl sig=getOweFeeMembersByUserIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L434-L437 incomingBranch=L604 if (!userMap.isEmpty())
```java
 434:     @Override
 435:     public List<Long> getOweFeeMembersByUserIds(Integer shId, List<Long> userIds) {
 436:         return memberFeeService.getOweFeeMembersByUserIds(shId, userIds);
 437:     }
```

### [15] role=service depth=6 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getOweFeeMembersByCompanyIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L763-L766 incomingBranch=L598 if (!companyMap.isEmpty())
```java
 763:     @Override
 764:     public List<Long> getOweFeeMembersByCompanyIds(Integer shId, List<Long> companyIds) {
 765:         return memberMapper.getOweFeeMembersByCompanyIds(shId, companyIds);
 766:     }
```

### [16] role=service depth=6 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getOweFeeMembersByUserIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L768-L771 incomingBranch=L604 if (!userMap.isEmpty())
```java
 768:     @Override
 769:     public List<Long> getOweFeeMembersByUserIds(Integer shId, List<Long> userIds) {
 770:         return memberMapper.getOweFeeMembersByUserIds(shId, userIds);
 771:     }
```
