# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d97de5a47cc2cbdd`
- routeId: `d97de5a47cc2cbdd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/cert/searchMemberCerts`
- resolvedPath: `/admin/cert/searchMemberCerts`
- controller: `AdminCertController`
- handlerSignature: `com.shy.admin.controller.AdminCertController#searchMemberCerts(com.shy.db.bo.CertSearchBo)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java`
- handlerSummary: 证书列表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| certSearchBo | body | com.shy.db.bo.CertSearchBo | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2529`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_global_form_config, zp_cert, zp_cert_page, zp_cert_page_content, zp_member_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certSearchBo.getCertId()) | branch=L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L251 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.searchMemberCerts(certSearchBo) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L263 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L267-317 | dynamicTags=choose/foreach/if/when
- #3 | kind=read | sqlOp=SELECT | table=zp_cert | operation=memberCertMapper.searchMemberCerts(certSearchBo) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L263 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L267-317 | dynamicTags=choose/foreach/if/when
- #4 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certSearchBo.getCertId()) | branch=L268 if (certSearchBo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L269 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L597 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #7 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L268 if (certSearchBo.getCertId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L268 if (certSearchBo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L305 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | branch=L268 if (certSearchBo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L306 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L268 if (certSearchBo.getCertId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L268 if (certSearchBo.getCertId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L831 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByPrimaryKey(memberCertId) | branch=L832 if (memberCertId != null && cert.getMultiTemplate() && Integer.valueOf(1).equals(cert.getMultiType())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L833 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L255 | via=dao-method-heuristic
- #16 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L848 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L524 if (defaultPageId == null || defaultPageId == 0) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #19 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2528 if (throwException && formAnswers.isEmpty()) | snippet=new ValidateException("暂无数据！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2529
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L268 if (certSearchBo.getCertId() != null) | snippet=AssertUtils.error(cert == null,"证书模板不存在") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | snippet=AssertUtils.error(cert == null,"未找到证书模板！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=53 | reason=LLM 源码切片仅保留前 24/53 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 17 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminCertController sig=searchMemberCerts(com.shy.db.bo.CertSearchBo) file=xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L453-L459 incomingBranch=None
```java
 453:     @PostMapping("searchMemberCerts")
 454:     @Operation(summary = "证书列表",parameters = {
 455:     })
 456:     public Object searchMemberCerts(@Validated(Valid.Page.class) @RequestBody CertSearchBo certSearchBo) {
 457:         Map<String, Object> map = certService.searchMemberCerts(certSearchBo);
 458:         return ResponseUtil.ok(map);
 459:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=searchMemberCerts(com.shy.db.bo.CertSearchBo) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L566-L569 incomingBranch=None
```java
 566:     @Override
 567:     public Map<String, Object> searchMemberCerts(CertSearchBo certSearchBo) {
 568:         return memberCertQueryService.searchMemberCerts(certSearchBo);
 569:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=searchMemberCerts(com.shy.db.bo.CertSearchBo) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L245-L279 incomingBranch=None
```java
 245:     @Override
 246:     public Map<String, Object> searchMemberCerts(CertSearchBo certSearchBo) {
 247:         Map<String, Object> map = new HashMap<>(2);
 248:         certSearchBo.checkSortField();
 249: 
 250:         if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition())) {
 251:             ZpCert cert = certMapper.selectByPrimaryKey(certSearchBo.getCertId());
 252:             List<Long> ids;
 253:             try {
 254:                 ids = formService.searchRecord(certSearchBo.getShId(), cert.getFormId(), certSearchBo.getSearchCondition(), true);
 255:             } catch (Exception e) {
 256:                 return map;
 257:             }
 258:             certSearchBo.setIds(ids);
 259:         }
 260: 
 261:         PageHelper.startPage(certSearchBo.getPage(), certSearchBo.getSize());
 262: 
 263:         List<ZpMemberCert> list = memberCertMapper.searchMemberCerts(certSearchBo);
 264: 
 265:         setCertName(list);
 266:         setCertOwner(list);
 267:         setStatus(list);
 268:         if (certSearchBo.getCertId() != null) {
 269:             ZpCert cert = certMapper.selectByPrimaryKey(certSearchBo.getCertId());
 270:             formService.setListColumnFormAnswers(certSearchBo.getShId(), cert.getFormId(), list, false);
 271:             // 未颁发证书补「缺哪些必填字段」的原因：前端据此提示，避免只看到状态、不知道差什么
 272:             fillUnawardReason(cert, list);
 273:         }
 274: 
 275:         map.put("list", list);
 276:         map.put("total", ((int) PageInfo.of(list).getTotal()));
 277: 
 278:         return map;
 279:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=searchRecord(java.lang.Integer,java.lang.Long,java.util.List,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2525-L2532 incomingBranch=L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition()))
```java
2525:     @Override
2526:     public List<Long> searchRecord(Integer shId, Long formId, List<SearchFieldVo> searchCondition, Boolean throwException) {
2527:         List<XhyFormAnswer> formAnswers = getByConditions(shId, formId, searchCondition, Lists.newArrayList("record_id"));
2528:         if (throwException && formAnswers.isEmpty()) {
2529:             throw new ValidateException("暂无数据！");
2530:         }
2531:         return formAnswers.stream().map(XhyFormAnswer::getRecordId).distinct().collect(Collectors.toList());
2532:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=setCertName(java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L481-L493 incomingBranch=None
```java
 481:     private void setCertName(List<ZpMemberCert> memberCerts) {
 482:         if (memberCerts.isEmpty()) {
 483:             return;
 484:         }
 485:         List<Integer> certIds = memberCerts.stream().map(ZpMemberCert::getCertId).distinct().collect(Collectors.toList());
 486:         Map<Integer, ZpCert> certMap = certTemplateService.getCertByIds(certIds);
 487:         memberCerts.forEach(e -> {
 488:             ZpCert cert = certMap.getOrDefault(e.getCertId(), new ZpCert());
 489:             e.setCertName(cert.getCertName());
 490:             e.setCertType(cert.getType());
 491:             e.setMobile(MobileCoverUtil.coverMobile(e.getMobile()));
 492:         });
 493:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=setCertOwner(java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L550-L569 incomingBranch=None
```java
 550:     private void setCertOwner(List<ZpMemberCert> list) {
 551:         List<Long> userIds = list.stream().map(ZpMemberCert::getUserId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
 552:         Map<Long, XhyUser> userMap = userService.getByIds(userIds);
 553: 
 554:         List<Long> companyIds = list.stream().map(ZpMemberCert::getCompanyId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
 555:         Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
 556: 
 557:         for (ZpMemberCert memberCert : list) {
 558:             XhyUser user = userMap.get(memberCert.getUserId());
 559:             if (memberCert.getCompanyId() != null && memberCert.getCompanyId() > 0) {
 560:                 XhyCompany company = companyMap.get(memberCert.getCompanyId());
 561:                 memberCert.setCertOwn(company == null ? "" : company.getCompanyName() +
 562:                         (user == null || StringUtils.isBlank(user.getUsername()) ? "" : "(" + user.getUsername() + ")"));
 563:             } else {
 564:                 if (user != null) {
 565:                     memberCert.setCertOwn((StringUtils.isEmpty(user.getUsername()) ? user.getMobile() : user.getUsername()));
 566:                 }
 567:             }
 568:         }
 569:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=setStatus(java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L495-L505 incomingBranch=None
```java
 495:     private void setStatus(List<ZpMemberCert> list) {
 496:         list.forEach(e -> {
 497:             if (e.getInvalid()) {
 498:                 e.setStatus("已作废");
 499:             } else if (!e.getOnline()) {
 500:                 e.setStatus("已下线");
 501:             } else {
 502:                 e.setStatus(e.getAwardStatus() == 1 ? "已颁发" : "未颁发");
 503:             }
 504:         });
 505:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=setListColumnFormAnswers(java.lang.Integer,java.lang.Long,java.util.List,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4372-L4399 incomingBranch=L268 if (certSearchBo.getCertId() != null)
```java
4372:     @Override
4373:     public void setListColumnFormAnswers(Integer shId, Long formId, List<? extends ListColumnItem> columnItems, boolean refIdAsKey) {
4374:         List<Long> recordIds = columnItems.stream().map(ListColumnItem::getId).collect(Collectors.toList());
4375:         if (recordIds.isEmpty()) {
4376:             return;
4377:         }
4378:         //设置列表元素的答案
4379:         Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = getFieldAnswers(shId, formId, recordIds);
4380:         columnItems.forEach(e -> e.setFieldAnswers(fieldAnswers.getOrDefault(e.getId(), new HashMap<>(0))));
4381:         //看是否有引用用户或者单位的字段
4382:         List<Long> subjectIds = columnItems.stream().filter(ListColumnItem::hasRefSubjectFields).map(ListColumnItem::getSubjectId)
4383:                 .collect(Collectors.toList());
4384:         if (subjectIds.isEmpty()) {
4385:             return;
4386:         }
4387:         //如果引用了字段，需要查询对应主体的信息，填充字段答案
4388:         SubjectEnum refSubject = columnItems.get(0).formSubject();
4389:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
4390:         Long refFormId = formConfig.subjectPoolForm(refSubject);
4391:         Map<Long, Map<Long, List<FormAnswerItem>>> refFieldAnswers = getFieldAnswers(shId, refFormId, subjectIds);
4392:         List<XhyFormField> fieldList = getFields(shId, formId, false);
4393:         columnItems.forEach(e -> {
4394:             Map<Long, List<FormAnswerItem>> map = refFieldAnswers.getOrDefault(e.getSubjectId(),new HashMap<>());
4395:             Map<Long, List<FormAnswerItem>> refAnswerMap = fieldList.stream().filter(f -> f.getRefId() > 0 && map.containsKey(f.getRefId()))
4396:                     .collect(Collectors.toMap(refIdAsKey ? XhyFormField::getRefId : XhyFormField::getId, f -> map.get(f.getRefId())));
4397:             e.getFieldAnswers().putAll(refAnswerMap);
4398:         });
4399:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=fillUnawardReason(com.shy.db.entity.ZpCert,java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L507-L540 incomingBranch=L268 if (certSearchBo.getCertId() != null)
```java
 507:     /**
 508:      * 未颁发证书补缺项原因（前端用于提示「未颁发：缺少 xx」）。
 509:      * <p>
 510:      * 证书状态由模板必填字段是否都有值决定，与发证日期无关：证书编号不参与判定（发证时自动生成），
 511:      * 证书图片由系统异步出图、出图后状态自动转为已颁发。因此未颁发一定是别的必填字段缺值。
 512:      */
 513:     private void fillUnawardReason(ZpCert cert, List<ZpMemberCert> list) {
 514:         List<ZpMemberCert> unawardList = list.stream()
 515:                 .filter(e -> Objects.equals(e.getAwardStatus(), 0))
 516:                 .collect(Collectors.toList());
 517:         if (unawardList.isEmpty() || cert == null || cert.getFormId() == null) {
 518:             return;
 519:         }
 520:         // 模板必填字段（证书编号除外），口径与发证时 genResults 的判定保持一致
 521:         List<FormFieldBo> requiredFields = certTemplateService.getPermitList(cert.getId(), false).getFields().stream()
 522:                 .filter(f -> Boolean.TRUE.equals(f.getRequired()))
 523:                 .filter(f -> !CERT_NO.getFieldProperty().equals(f.getFieldProperty()))
 524:                 .collect(Collectors.toList());
 525:         if (requiredFields.isEmpty()) {
 526:             return;
 527:         }
 528:         List<Long> mcIds = unawardList.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
 529:         // 证书表单多页时同一 recordId 会有多条答案，这里按 recordId 合并（与其它证书查询一致）
 530:         List<XhyFormAnswer> answerList = formService.getAnsByRecordIds(cert.getShId(), cert.getFormId(), mcIds);
 531:         Map<Long, Map<String, List<FormAnswerItem>>> answerMap = CollUtil.isEmpty(answerList) ? Collections.emptyMap()
 532:                 : answerList.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap, (a, b) -> a));
 533:         unawardList.forEach(e -> {
 534:             Map<String, List<FormAnswerItem>> answers = answerMap.getOrDefault(e.getId(), Collections.emptyMap());
 535:             e.setUnawardReason(requiredFields.stream()
 536:                     .filter(f -> isAnswerEmpty(answers.get(f.getAnswerMapKey())))
 537:                     .map(FormFieldBo::getFieldName)
 538:                     .collect(Collectors.joining("、")));
 539:         });
 540:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getByConditions(java.lang.Integer,java.lang.Long,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4339-L4342 incomingBranch=L250 if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition()))
```java
4339:     @Override
4340:     public List<XhyFormAnswer> getByConditions(Integer shId, Long formId, List<SearchFieldVo> conditions, List<String> resultProperties) {
4341:         return getByConditions(shId, formId, null, conditions, resultProperties);
4342:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertByIds(java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L590-L599 incomingBranch=None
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

### [12] role=other depth=4 class=com.shy.common.util.MobileCoverUtil sig=coverMobile(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L21-L23 incomingBranch=None
```java
  21:     public static String coverMobile(String mobile) {
  22:         return DesensitizedUtil.mobilePhone(mobile);
  23:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126 incomingBranch=None
```java
 123:     @Override
 124:     public Map<Long, XhyUser> getByIds(List<Long> userIds) {
 125:         return userQueryService.getByIds(userIds);
 126:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101 incomingBranch=None
```java
  98:     @Override
  99:     public Map<Long, XhyCompany> getByIds(List<Long> companyIds) {
 100:         return companyQueryService.getByIds(companyIds);
 101:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4040-L4052 incomingBranch=L268 if (certSearchBo.getCertId() != null)
```java
4040:     @Override
4041:     public Map<Long, Map<Long, List<FormAnswerItem>>> getFieldAnswers(Integer shId, Long formId, List<Long> recordIds) {
4042:         List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, formId, recordIds);
4043:         //根据recordId分组，当表单有多页时，对应每页存储了多条数据
4044:         Map<Long, List<XhyFormAnswer>> recordMap = answerList.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId));
4045:         //取出每页的答案合并，制作映射
4046:         return recordMap.entrySet().stream()
4047:                 .collect(Collectors.toMap(Map.Entry::getKey,
4048:         e -> e.getValue().stream().filter(a -> a.getAnswers() != null)
4049:                 .flatMap(a -> a.getAnswers().stream())
4050:                 .filter(f -> CollUtil.isNotEmpty(f.answerItemWithRecordId()))
4051:                 .collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::answerItemWithRecordId, (a, b) -> a))));
4052:     }
```

### [16] role=other depth=4 class=com.shy.common.itfc.ListColumnItem sig=setFieldAnswers(java.util.Map) file=xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L18-L18 incomingBranch=L268 if (certSearchBo.getCertId() != null)
```java
  18:     void setFieldAnswers(Map<Long, List<FormAnswerItem>> formAnswerMap);
```

### [17] role=other depth=4 class=com.shy.common.itfc.ListColumnItem sig=getId() file=xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L16-L16 incomingBranch=L268 if (certSearchBo.getCertId() != null)
```java
  16:     Long getId();
```

### [18] role=other depth=4 class=com.shy.common.itfc.ListColumnItem sig=formSubject() file=xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L29-L34 incomingBranch=L268 if (certSearchBo.getCertId() != null)
```java
  29:     /**
  30:      * @return 获取用户/单位id
  31:      */
  32:     default SubjectEnum formSubject(){
  33:         return null;
  34:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=L268 if (certSearchBo.getCertId() != null)
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [20] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L268 if (certSearchBo.getCertId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=4 class=com.shy.common.itfc.ListColumnItem sig=getSubjectId() file=xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L36-L41 incomingBranch=L268 if (certSearchBo.getCertId() != null)
```java
  36:     /**
  37:      * @return 获取用户/单位id
  38:      */
  39:     default Long getSubjectId(){
  40:         return null;
  41:     }
```

### [22] role=other depth=4 class=com.shy.common.itfc.ListColumnItem sig=getFieldAnswers() file=xhy-common/src/main/java/com/shy/common/itfc/ListColumnItem.java#L20-L20 incomingBranch=L268 if (certSearchBo.getCertId() != null)
```java
  20:     Map<Long, List<FormAnswerItem>> getFieldAnswers();
```

### [23] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getPermitList(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L297-L300 incomingBranch=L268 if (certSearchBo.getCertId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226 incomingBranch=L268 if (certSearchBo.getCertId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
