# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::1dfcdcbf9b3b75ce`
- routeId: `1dfcdcbf9b3b75ce`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/practitioner/certFields`
- resolvedPath: `/admin/practitioner/certFields`
- controller: `AdminPractitionerController`
- handlerSignature: `com.shy.admin.controller.AdminPractitionerController#certFields(java.lang.Integer,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerController.java`
- handlerSummary: 获取从业机构证书字段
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
| shId | context | java.lang.Integer | False |  | tenant.shId |
| certId | query | java.lang.Integer | True |  |  |
| practitionerId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（5 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L325`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L326`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L333`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L325`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L326`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L333`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type_ref, xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_practitioner, zp_cert, zp_cert_page, zp_cert_page_content, zp_member_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.selectByPrimaryKey(practitionerId) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L324 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectByPrimaryKey(refId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L305 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L306 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L831 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByPrimaryKey(memberCertId) | branch=L832 if (memberCertId != null && cert.getMultiTemplate() && Integer.valueOf(1).equals(cert.getMultiType())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L833 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L255 | via=dao-method-heuristic
- #12 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L848 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L524 if (defaultPageId == null || defaultPageId == 0) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(practitioner == null || Boolean.TRUE.equals(practitioner.getDeleted()),"从业机构不存在") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L325
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!shId.equals(practitioner.getShId()),"无权操作该从业机构") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L326
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(companyAnswer == null,"未找到机构信息") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L333
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(cert == null,"证书模板不存在") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | snippet=AssertUtils.error(cert == null,"未找到证书模板！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=32 | reason=LLM 源码切片仅保留前 24/32 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 8 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminPractitionerController sig=certFields(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerController.java#L173-L177 incomingBranch=None
```java
 173:     @GetMapping("certFields")
 174:     @Operation(summary = "获取从业机构证书字段")
 175:     public Object certFields(@RequestShId Integer shId, @RequestParam Integer certId, @RequestParam Long practitionerId) {
 176:         return ResponseUtil.ok(practitionerService.permitListWithPractitionerInfo(shId, certId, practitionerId));
 177:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PractitionerServiceImpl sig=permitListWithPractitionerInfo(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L190-L193 incomingBranch=None
```java
 190:     @Override
 191:     public CertWithFields permitListWithPractitionerInfo(Integer shId, Integer certId, Long practitionerId) {
 192:         return practitionerFormService.permitListWithPractitionerInfo(shId, certId, practitionerId);
 193:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PractitionerFormServiceImpl sig=permitListWithPractitionerInfo(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L322-L348 incomingBranch=None
```java
 322:     @Override
 323:     public CertWithFields permitListWithPractitionerInfo(Integer shId, Integer certId, Long practitionerId) {
 324:         XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
 325:         AssertUtils.error(practitioner == null || Boolean.TRUE.equals(practitioner.getDeleted()), "从业机构不存在");
 326:         AssertUtils.error(!shId.equals(practitioner.getShId()), "无权操作该从业机构");
 327: 
 328:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 329:         // 主体 id 归属在关联表（关联行与从业记录共享 id）
 330:         XhyActorTypeRef actorTypeRef = actorTypeRefService.getById(practitionerId);
 331:         XhyFormAnswer companyAnswer = formService.getAnsByRecordIdLimitOne(formConfig.getId(),
 332:                 formConfig.getCompanyPool(), actorTypeRef == null ? null : actorTypeRef.getSubjectId());
 333:         AssertUtils.error(companyAnswer == null, "未找到机构信息");
 334: 
 335:         List<FormFieldBo> fieldAnswers = companyAnswer.getAnswers().stream()
 336:                 .filter(e -> CollUtil.isNotEmpty(e.getAnswerItems()))
 337:                 .collect(Collectors.toList());
 338: 
 339:         CertWithFields dto = certTemplateService.getPermitList(certId, false);
 340:         Map<String, List<FormAnswerItem>> answerMap = fieldAnswers.stream()
 341:                 .collect(Collectors.toMap(FormFieldBo::uniqueKey, FormFieldBo::getAnswerItems, (a, b) -> a));
 342:         dto.getFields().forEach(field -> {
 343:             List<FormAnswerItem> answerItems = answerMap.get(field.uniqueKey());
 344:             field.setAnswerItems(answerItems);
 345:             field.setDefaultValue(FormAnswerUtils.getAnswer(answerItems));
 346:         });
 347:         return dto;
 348:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ActorTypeRefServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L40-L43 incomingBranch=None
```java
  40:     @Override
  41:     public XhyActorTypeRef getById(Long refId) {
  42:         return refId == null ? null : actorTypeRefMapper.selectByPrimaryKey(refId);
  43:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434 incomingBranch=None
```java
1430:     @Override
1431:     public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
1432:         // 实现已下沉到 FormQueryService（mapper-only + 字段只读支撑），此处保留对外方法做转发（#4049）
1433:         return formQueryService.getAnsByRecordIdLimitOne(shId, formId, recordId);
1434:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getPermitList(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L297-L300 incomingBranch=None
```java
 297:     @Override
 298:     public CertWithFields getPermitList(Integer certId, Boolean onlyShow) {
 299:         return getPermitList(certId, null, onlyShow);
 300:     }
```

### [8] role=other depth=3 class=com.shy.common.util.FormAnswerUtils sig=getAnswer(java.util.List) file=xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L31-L38 incomingBranch=None
```java
  31:     public static String getAnswer(List<FormAnswerItem> formAnswerItems) {
  32:         if (CollUtil.isEmpty(formAnswerItems)) {
  33:             return "";
  34:         }
  35:         return formAnswerItems.stream().map(e -> CommonUtil.isNotBlank(e.getOtherOption())
  36:                         ? e.getAnswer() + ":" + e.getOtherOption() : e.getAnswer())
  37:                 .filter(Objects::nonNull).collect(Collectors.joining(","));
  38:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57 incomingBranch=None
```java
  41:     @Override
  42:     public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
  43:         // 与 FormServiceImpl#getAnsByRecordIdLimitOne 逐字一致（字段池表单取 poolForm，按创建时间倒序取一条）
  44:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
  45:         Long poolForm = formConfig.subjectPoolForm(formId);
  46: 
  47:         ZPExample example = new ZPExample(XhyFormAnswer.class);
  48:         example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andEqualTo("recordId", recordId)
  49:                 .andEqualTo("deleted", 0);
  50:         example.setOrderByClause("create_time desc");
  51:         XhyFormAnswer answer = answerMapper.selectByExampleLimitOne(example);
  52:         if (answer == null) {
  53:             return null;
  54:         }
  55:         answer.trans2Answers(formFieldReadSupport.getFormAllFields(shId, formId));
  56:         return answer;
  57:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getPermitList(java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L302-L328 incomingBranch=None
```java
 302:     @Override
 303:     public CertWithFields getPermitList(Integer certId, Integer shId, Boolean onlyShow) {
 304:         ZpCert cert = shId == null
 305:                 ? certMapper.selectByPrimaryKey(certId)
 306:                 : certMapper.selectByPrimaryKeyWithTenant(certId, shId);
 307:         AssertUtils.error(cert == null, "证书模板不存在");
 308:         List<XhyFormField> fieldList = formService.getFields(cert.getShId(), cert.getFormId(), onlyShow);
 309:         List<FormFieldBo> permitList = fieldList.stream().map(e -> {
 310:             FormFieldBo fieldBo = new FormFieldBo();
 311:             BeanUtils.copyProperties(e, fieldBo);
 312:             return fieldBo;
 313:         }).collect(Collectors.toList());
 314:         CertWithFields certWithPermitDto = new CertWithFields();
 315:         certWithPermitDto.setFields(permitList);
 316:         certWithPermitDto.setCertId(certId);
 317:         certWithPermitDto.setFormId(cert.getFormId());
 318:         certWithPermitDto.setShId(cert.getShId());
 319:         certWithPermitDto.setCertName(cert.getCertName());
 320:         certWithPermitDto.setCertType(cert.getType());
 321:         certWithPermitDto.setIsOnlyOne(cert.getIsOnlyOne());
 322:         certWithPermitDto.setMultiType(cert.getMultiType());
 323:         certWithPermitDto.setValidPeriod(cert.getValidPeriod());
 324:         if (Boolean.TRUE.equals(cert.getMultiTemplate())) {
 325:             certWithPermitDto.setMultPageIds(getMultiTemplatePageIds(cert.getShId(), cert.getMultiType(), cert.getId(), null));
 326:         }
 327:         return certWithPermitDto;
 328:     }
```

### [12] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=None
```java
  30:     /**
  31:      * 取表单的全部字段（含协会级 shId=0 的系统字段）；与原 FormServiceImpl#getFormAllFields 逐字一致
  32:      */
  33:     public List<XhyFormField> getFormAllFields(Integer shId, Long formId) {
  34:         ZPExample example = new ZPExample(XhyFormField.class);
  35:         example.or().andIn("shId", Arrays.asList(shId, 0)).andEqualTo("formId", formId);
  36:         List<XhyFormField> formFields = fieldMapper.selectByExample(example);
  37:         fillOptionCounter(formFields);
  38:         return formFields;
  39:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [14] role=service depth=5 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getMultiTemplatePageIds(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L280-L295 incomingBranch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))
```java
 280:     @Override
 281:     public Integer getMultiTemplatePageIds(Integer shId, Integer multiType, Integer certId, Long memberCertId) {
 282:         CertMultiTypeEnum multiTypeEnum = CertMultiTypeEnum.getType(multiType);
 283:         if (multiTypeEnum == null) {
 284:             return null;
 285:         }
 286:         MultiTypeRuleStrategy multiTypeRuleStrategy = multiTypeRuleFactory.getByType(multiTypeEnum);
 287:         if (multiTypeRuleStrategy == null) {
 288:             return null;
 289:         }
 290:         MultiTypeRuleBo ruleBo = new MultiTypeRuleBo();
 291:         ruleBo.setCertId(certId);
 292:         ruleBo.setShId(shId);
 293:         ruleBo.setMemberCertId(memberCertId);
 294:         return multiTypeRuleStrategy.getPageIds(ruleBo);
 295:     }
```

### [15] role=component depth=6 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=None
```java
  41:     /**
  42:      * 回填选项计数（存 redis）；与原 FormServiceImpl#fillOptionCounter 逐字一致（异常静默吞掉）
  43:      */
  44:     public void fillOptionCounter(List<XhyFormField> formFields) {
  45:         try {
  46:             formFields.forEach(e -> {
  47:                 if (e.getCounterEnable() && e.getOption() != null) {
  48:                     e.getOption().forEach(a -> {
  49:                         Object count = redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":" + a.getId());
  50:                         a.setC(count != null ? Integer.parseInt(count.toString()) : null);
  51:                     });
  52:                 }
  53:             });
  54:         }catch (Exception ignored){
  55:         }
  56:     }
```

### [16] role=service depth=6 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [17] role=component depth=6 class=com.shy.db.multiTemplateRule.MultiTypeRuleFactory sig=getByType(com.shy.db.enums.CertMultiTypeEnum) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/multiTemplateRule/MultiTypeRuleFactory.java#L27-L29 incomingBranch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))
```java
  27:     public MultiTypeRuleStrategy getByType(CertMultiTypeEnum multiTypeEnum) {
  28:         return map.get(multiTypeEnum.getType());
  29:     }
```

### [18] role=component depth=6 class=com.shy.db.multiTemplateRule.impl.CertLevelRule sig=getPageIds(com.shy.db.bo.MultiTypeRuleBo) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/multiTemplateRule/impl/CertLevelRule.java#L19-L22 incomingBranch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))
```java
  19:     @Override
  20:     public Integer getPageIds(MultiTypeRuleBo ruleBo) {
  21:         return certTemplateService.getCertLevelPageIds(ruleBo.getShId(), ruleBo.getCertId(), null);
  22:     }
```

### [19] role=component depth=6 class=com.shy.db.multiTemplateRule.impl.SelfRule sig=getPageIds(com.shy.db.bo.MultiTypeRuleBo) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/multiTemplateRule/impl/SelfRule.java#L19-L22 incomingBranch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))
```java
  19:     @Override
  20:     public Integer getPageIds(MultiTypeRuleBo ruleBo) {
  21:         return certTemplateService.getSelfPageIds(ruleBo.getShId(), ruleBo.getCertId(), ruleBo.getMemberCertId());
  22:     }
```

### [20] role=other depth=7 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L47 if (e.getCounterEnable() && e.getOption() != null)
```java
 134:     /**
 135:      * 普通缓存获取
 136:      *
 137:      * @param key 键
 138:      * @return 值
 139:      */
 140:     public Object get(String key) {
 141:         try {
 142:             return key == null ? null : redisTemplate.opsForValue().get(key);
 143:         } finally {
 144:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 145:         }
 146:     }
```

### [21] role=service depth=7 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=None
```java
  81:     @Override
  82:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow, Boolean hiddenSign) {
  83:         // 与 FormServiceImpl#getFields(4 参) 逐字一致
  84:         ZPExample example = new ZPExample(XhyFormField.class);
  85:         Example.Criteria criteria = example.or().andEqualTo("formId", formId).andEqualTo("shId", shId)
  86:                 .andEqualTo("deleted", 0);
  87:         if (onlyShow) {
  88:             criteria.andEqualTo("onShow", 1);
  89:         }
  90:         if(hiddenSign != null && hiddenSign){
  91:             criteria.andNotEqualTo("paramType", FormFieldTypeEnum.HAND_SIGN.getCode());
  92:         }
  93:         example.setOrderByClause("page_id,sort_order");
  94:         List<XhyFormField> formFields = fieldMapper.selectByExample(example);
  95:         formFieldReadSupport.fillOptionCounter(formFields);
  96: 
  97:         return formFields;
  98:     }
```

### [22] role=service depth=7 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertLevelPageIds(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L498-L532 incomingBranch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=7 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getSelfPageIds(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L829-L844 incomingBranch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))
```java
 829:     @Override
 830:     public Integer getSelfPageIds(Integer shId, Integer certId, Long memberCertId) {
 831:         ZpCert cert = certMapper.selectByPrimaryKey(certId);
 832:         if (memberCertId != null && cert.getMultiTemplate() && Integer.valueOf(1).equals(cert.getMultiType())) {
 833:             ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(memberCertId);
 834:             if (memberCert == null || memberCert.getMultPageIds() == null) {
 835:                 return null;
 836:             }
 837:             return memberCert.getMultPageIds();
 838:         }
 839:         if (cert.getDefaultPageId() != null) {
 840:             return cert.getDefaultPageId();
 841:         }
 842:         List<ZpCertPage> certPages = findByCertId(shId, certId, false);
 843:         return CommonUtil.collectionIsNotNull(certPages) ? certPages.get(0).getId() : null;
 844:     }
```

### [24] role=service depth=8 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245 incomingBranch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
