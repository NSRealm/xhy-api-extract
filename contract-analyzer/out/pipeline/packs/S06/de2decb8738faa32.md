# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::de2decb8738faa32`
- routeId: `de2decb8738faa32`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/practitioner/getCurrentEffectiveRegistrationForApply`
- resolvedPath: `/mina/practitioner/getCurrentEffectiveRegistrationForApply`
- controller: `WxPractitionerController`
- handlerSignature: `com.shy.wx.controller.WxPractitionerController#getCurrentEffectiveRegistrationForApply(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java`
- handlerSummary: 获取个人当前有效登记，用于离职/变更执业机构申请
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| practitionerType | query | java.lang.Long | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（9 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L342`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L771`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L773`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L342`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L771`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L773`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_actor_type_ref, xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_practitioner, xhy_practitioner_apply, xhy_practitioner_registration, xhy_practitioner_type_config, zp_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_practitioner_apply | operation=practitionerApplyMapper.getPendingApply(tenantId,userId,practitionerTypeId) | branch=L357 if (tenantId != null) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L358 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerApplyMapper.xml#L46-56
- #2 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.selectByPrimaryKey(ref.getId()) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L388 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_practitioner_registration | operation=registrationMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L371 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_practitioner_registration | operation=registrationMapper.selectByPrimaryKey(regId) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L183 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId()) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L186 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #6 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId()) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L186 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #7 | kind=read | sqlOp=SELECT | table=zp_cert | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId()) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L186 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #8 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=configMapper.getTypeInfo(practitionerType) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #9 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=configMapper.getTypeInfo(practitionerType) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #10 | kind=read | sqlOp=SELECT | table=zp_cert | operation=configMapper.getTypeInfo(practitionerType) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #11 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L69 | via=dao-method-heuristic
- #12 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.selectByPrimaryKey(practitionerId) | branch=L408 if (lastRegistration == null) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L119 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=practitionerTypeConfigMapper.getTypeInfo(typeId) | branch=L408 if (lastRegistration == null) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #14 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=practitionerTypeConfigMapper.getTypeInfo(typeId) | branch=L408 if (lastRegistration == null) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #15 | kind=read | sqlOp=SELECT | table=zp_cert | operation=practitionerTypeConfigMapper.getTypeInfo(typeId) | branch=L408 if (lastRegistration == null) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L408 if (lastRegistration == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #18 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=actorTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId) | branch=L94 if (shId != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L87 | via=dao-method-heuristic
- #20 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106 | via=dao-method-heuristic
- #21 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectByPrimaryKey(refId) | branch=L408 if (lastRegistration == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #22 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L408 if (lastRegistration == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(practitionerTypeId == null,"从业类型不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L342
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(practitionerTypeId == null,"从业类型不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L771
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(typeInfo == null,"从业类型不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L773
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(registration == null,"登记信息不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L184
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L408 if (lastRegistration == null) | snippet=AssertUtils.error(practitioner == null,"该从业人员不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L120
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L408 if (lastRegistration == null) | snippet=AssertUtils.error(practitionerType == null,"从业类型不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L125
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(typeId == null,"类型 id 不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(shId == null,"协会 id 不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(dbType == null,"类型不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=35 | reason=LLM 源码切片仅保留前 24/35 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 10 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxPractitionerController sig=getCurrentEffectiveRegistrationForApply(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L199-L204 incomingBranch=None
```java
 199:     @GetMapping("getCurrentEffectiveRegistrationForApply")
 200:     @Operation(summary = "获取个人当前有效登记，用于离职/变更执业机构申请")
 201:     public Object getCurrentEffectiveRegistrationForApply(@RequestParam Integer shId, @RequestParam Long practitionerType,
 202:                                                           @RequestUser Long userId) {
 203:         return ResponseUtil.ok(practitionerApplyService.getCurrentEffectiveRegistrationForApply(shId, userId, practitionerType));
 204:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PractitionerApplyServiceImpl sig=getCurrentEffectiveRegistrationForApply(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L340-L364 incomingBranch=None
```java
 340:     @Override
 341:     public PractitionerFormDto getCurrentEffectiveRegistrationForApply(Integer shId, Long userId, Long practitionerTypeId) {
 342:         AssertUtils.error(practitionerTypeId == null, "从业类型不能为空！");
 343:         ActorTypeVo typeInfo = getTypeInfo(practitionerTypeId);
 344:         if (!isRegistrationEnabled(typeInfo)) {
 345:             return null;
 346:         }
 347:         PractitionerFormDto detail = practitionerRegistrationService.getRegistrationDetailBySubjectIdAndType(userId, practitionerTypeId);
 348:         if (detail == null) {
 349:             return null;
 350:         }
 351:         if (detail.getRegistration() == null || !Boolean.TRUE.equals(detail.getRegistration().getStatus())
 352:                 || !Objects.equals(detail.getRegistration().getAuditStatus(), 1)) {
 353:             return null;
 354:         }
 355:         // 离职/变更办理页同样要提前显示「申请审核中」：带上该类型下处理中的申请
 356:         Integer tenantId = shId != null ? shId : detail.getShId();
 357:         if (tenantId != null) {
 358:             XhyPractitionerApply pending = practitionerApplyMapper.getPendingApply(tenantId, userId, practitionerTypeId);
 359:             if (pending != null) {
 360:                 detail.setPendingApply(buildPendingApplyBo(pending));
 361:             }
 362:         }
 363:         return detail;
 364:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PractitionerApplyServiceImpl sig=getTypeInfo(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L770-L775 incomingBranch=None
```java
 770:     private ActorTypeVo getTypeInfo(Long practitionerTypeId) {
 771:         AssertUtils.error(practitionerTypeId == null, "从业类型不能为空！");
 772:         ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(practitionerTypeId);
 773:         AssertUtils.error(typeInfo == null, "从业类型不存在！");
 774:         return typeInfo;
 775:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.PractitionerApplyServiceImpl sig=isRegistrationEnabled(com.shy.db.vo.ActorTypeVo) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L781-L787 incomingBranch=None
```java
 781:     private boolean isRegistrationEnabled(ActorTypeVo typeInfo) {
 782:         // 拆表后没有 registration_enable 列了 ——「要不要登记」的唯一判据是
 783:         // **配置行存在且未软删**（组装查询算出的 registrationActive）。
 784:         // 不能用 registrationFormId 是否存在来判断：关掉登记的类型仍然有配置行、
 785:         // 也仍然带着登记表单 id（软删行的列值都留着，用于展示与恢复）。
 786:         return typeInfo != null && Boolean.TRUE.equals(typeInfo.getRegistrationActive());
 787:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.PractitionerRegistrationServiceImpl sig=getRegistrationDetailBySubjectIdAndType(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L399-L412 incomingBranch=None
```java
 399:     @Override
 400:     public PractitionerFormDto getRegistrationDetailBySubjectIdAndType(Long subjectId, Long practitionerType) {
 401:         XhyPractitioner practitioner = getPractitionerInfoBySubjectIdAndPractitionerType(practitionerType, subjectId);
 402:         if (practitioner == null) {
 403:             return null;
 404:         }
 405:         // 复用只读服务的登记详情组装（主体详情 + 登记表单答案 + 单位/登记类型展示字段已下沉到
 406:         // PractitionerQueryService，同一口径不再两处维护）；无登记记录时与原实现一致，只返回主体详情
 407:         XhyPractitionerRegistration lastRegistration = getLastRegistration(practitioner.getId());
 408:         if (lastRegistration == null) {
 409:             return practitionerQueryService.practitionerDetail(practitioner.getShId(), practitioner.getId());
 410:         }
 411:         return practitionerQueryService.getRegistrationDetail(lastRegistration.getId());
 412:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.PractitionerApplyServiceImpl sig=buildPendingApplyBo(com.shy.db.entity.XhyPractitionerApply) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerApplyServiceImpl.java#L327-L338 incomingBranch=L359 if (pending != null)
```java
 327:     /**
 328:      * 组装「处理中申请」概要，供端侧把状态显示到按钮上。
 329:      */
 330:     private PendingPractitionerApplyBo buildPendingApplyBo(XhyPractitionerApply apply) {
 331:         PendingPractitionerApplyBo bo = new PendingPractitionerApplyBo();
 332:         bo.setApplyId(apply.getId());
 333:         bo.setApplyType(apply.getApplyType());
 334:         bo.setApplyStatus(apply.getApplyStatus());
 335:         bo.setPractitionerTypeId(apply.getPractitionerTypeId());
 336:         bo.setCreateTime(apply.getCreateTime());
 337:         return bo;
 338:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeInfo(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L84-L87 incomingBranch=None
```java
  84:     @Override
  85:     public ActorTypeVo getTypeInfo(Long practitionerType) {
  86:         return getTypeInfo(practitionerType, null);
  87:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.PractitionerRegistrationServiceImpl sig=getPractitionerInfoBySubjectIdAndPractitionerType(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L374-L391 incomingBranch=None
```java
 374:     /**
 375:      * 按「主体 + 类型」反查从业记录。
 376:      * 归属的唯一真相是关联表 —— 先按 (subject_id, type_id) 找未软删的关联行，
 377:      * 关联行 id 即从业记录 id，再取从业记录（关联行可能没有对应的从业记录：本任务之后
 378:      * 「不用从业也能有类型」，此时按原语义返回 null）。
 379:      */
 380:     private XhyPractitioner getPractitionerInfoBySubjectIdAndPractitionerType(Long practitionerType, Long subjectId) {
 381:         if (practitionerType == null || subjectId == null) {
 382:             return null;
 383:         }
 384:         XhyActorTypeRef ref = actorTypeRefService.findActiveBySubjectAndType(subjectId, practitionerType);
 385:         if (ref == null) {
 386:             return null;
 387:         }
 388:         XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(ref.getId());
 389:         // 与原 ZPExample（带 deleted = 0）口径一致：软删的从业记录视为不存在
 390:         return practitioner == null || Boolean.TRUE.equals(practitioner.getDeleted()) ? null : practitioner;
 391:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.PractitionerRegistrationServiceImpl sig=getLastRegistration(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L367-L372 incomingBranch=None
```java
 367:     private XhyPractitionerRegistration getLastRegistration(Long practitionerId) {
 368:         ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
 369:         example.or().andEqualTo("practitionerId", practitionerId).andEqualTo("deleted", 0);
 370:         example.setOrderByClause("registration_time desc,id desc");
 371:         return registrationMapper.selectByExampleLimitOne(example);
 372:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=practitionerDetail(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L111-L114 incomingBranch=L408 if (lastRegistration == null)
```java
 111:     @Override
 112:     public PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId) {
 113:         return practitionerDetail(shId, practitionerId, true);
 114:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getRegistrationDetail(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L179-L194 incomingBranch=None
```java
 179:     @Override
 180:     public PractitionerFormDto getRegistrationDetail(Long regId) {
 181:         // 与 PractitionerRegistrationServiceImpl#getRegistrationDetail 逐字一致：
 182:         // 内部对 practitionerDetail 的调用由跨类回调改为本类自调用，formService 只读调用换 FormQueryService
 183:         XhyPractitionerRegistration registration = registrationMapper.selectByPrimaryKey(regId);
 184:         AssertUtils.error(registration == null, "登记信息不存在！");
 185:         PractitionerFormDto practitionerFormDto = practitionerDetail(registration.getShId(), registration.getPractitionerId());
 186:         ActorTypeVo practitionerType = practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId());
 187:         XhyFormAnswer formAnswer = formQueryService.getAnsByRecordIdLimitOne(registration.getShId(), practitionerType.getRegistrationFormId(), registration.getId());
 188:         PractitionerRegistrationFormDto registrationFormDto = new PractitionerRegistrationFormDto();
 189:         BeanUtils.copyProperties(registration, registrationFormDto);
 190:         fillRegistrationDisplayFields(registrationFormDto, practitionerType);
 191:         registrationFormDto.setFormAnswers(formAnswer == null ? Collections.emptyList() : formAnswer.getAnswers());
 192:         practitionerFormDto.setRegistration(registrationFormDto);
 193:         return practitionerFormDto;
 194:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeInfo(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99 incomingBranch=None
```java
  89:     @Override
  90:     public ActorTypeVo getTypeInfo(Long practitionerType, Integer shId) {
  91:         if (practitionerType == null) {
  92:             return null;
  93:         }
  94:         if (shId != null) {
  95:             // 先按租户确认类型归属；类型不存在/不属于当前租户时不返回配置
  96:             loadActorType(practitionerType, shId);
  97:         }
  98:         return configMapper.getTypeInfo(practitionerType);
  99:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.ActorTypeRefServiceImpl sig=findActiveBySubjectAndType(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L60-L70 incomingBranch=None
```java
  60:     @Override
  61:     public XhyActorTypeRef findActiveBySubjectAndType(Long subjectId, Long typeId) {
  62:         if (subjectId == null || typeId == null) {
  63:             return null;
  64:         }
  65:         ZPExample example = new ZPExample(XhyActorTypeRef.class);
  66:         example.or().andEqualTo("subjectId", subjectId)
  67:                 .andEqualTo("typeId", typeId)
  68:                 .andEqualTo("deleted", 0);
  69:         return actorTypeRefMapper.selectByExampleLimitOne(example);
  70:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=practitionerDetail(java.lang.Integer,java.lang.Long,boolean) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L116-L149 incomingBranch=L408 if (lastRegistration == null)
```java
 116:     @Override
 117:     public PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId, boolean includePendingAnswers) {
 118:         // 与 PractitionerFormServiceImpl#practitionerDetail 逐字一致，仅把 formService 的只读调用换成 FormQueryService
 119:         XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
 120:         AssertUtils.error(practitioner == null, "该从业人员不存在！");
 121:         // 从业记录不再自带 type / subject_id，归属统一从关联表取（关联行与从业记录共享 id）
 122:         XhyActorTypeRef actorTypeRef = refOf(practitioner);
 123:         Long typeId = actorTypeRef == null ? null : actorTypeRef.getTypeId();
 124:         ActorTypeVo practitionerType = practitionerTypeConfigMapper.getTypeInfo(typeId);
 125:         AssertUtils.error(practitionerType == null, "从业类型不存在！");
 126:         PractitionerFormDto practitionerFormDto = new PractitionerFormDto();
 127:         BeanUtils.copyProperties(practitioner, practitionerFormDto);
 128:         // 实体已删列 → copyProperties 拷不到这两个字段，显式从关联行回填，保证对外字段口径不变
 129:         practitionerFormDto.setTypeId(typeId);
 130:         practitionerFormDto.setSubjectId(actorTypeRef == null ? null : actorTypeRef.getSubjectId());
 131:         XhyGlobalFormConfig formConfig = formQueryService.getGlobalFormConfig(shId);
 132: 
 133:         List<FormFieldBo> formAnswers = getPractitionerFormAnswers(formConfig, practitionerType, actorTypeRef);
 134:         boolean pendingFormAnswers = false;
 135:         if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(), 2)
 136:                 && Objects.equals(practitioner.getAuditStatus(), 0)) {
 137:             List<FormFieldBo> pendingAnswers = loadPendingPractitionerAnswers(practitioner.getShId(),
 138:                     practitionerType.getFormId(), practitioner.getId());
 139:             if (CollUtil.isNotEmpty(pendingAnswers)) {
 140:                 formAnswers = pendingAnswers;
 141:                 pendingFormAnswers = true;
 142:             }
 143:         }
 144:         practitionerFormDto.setFormAnswers(formAnswers);
 145:         practitionerFormDto.setPendingFormAnswers(pendingFormAnswers);
 146:         practitionerFormDto.setCertId(practitionerType.getCertId());
 147:         practitionerFormDto.setTypeName(practitionerType.getTypeName());
 148:         return practitionerFormDto;
 149:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57 incomingBranch=None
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

### [16] role=service depth=4 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=fillRegistrationDisplayFields(com.shy.common.dto.bizForm.PractitionerRegistrationFormDto,com.shy.db.vo.ActorTypeVo) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L196-L200 incomingBranch=None
```java
 196:     private void fillRegistrationDisplayFields(PractitionerRegistrationFormDto registrationFormDto, ActorTypeVo practitionerType) {
 197:         XhyCompany company = companyService.findById(registrationFormDto.getCompanyId(), false);
 198:         registrationFormDto.setCompanyName(company == null ? null : company.getCompanyName());
 199:         registrationFormDto.setRegistrationTypeName(getRegistrationTypeName(practitionerType, registrationFormDto.getRegistrationType()));
 200:     }
```

### [17] role=service depth=5 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=loadActorType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L310-L321 incomingBranch=L94 if (shId != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=5 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=refOf(com.shy.db.entity.XhyPractitioner) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L224-L227 incomingBranch=L408 if (lastRegistration == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=L408 if (lastRegistration == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getPractitionerFormAnswers(com.shy.db.entity.XhyGlobalFormConfig,com.shy.db.vo.ActorTypeVo,com.shy.db.entity.XhyActorTypeRef) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L151-L164 incomingBranch=L408 if (lastRegistration == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=loadPendingPractitionerAnswers(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L166-L170 incomingBranch=L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.CompanyServiceImpl sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getRegistrationTypeName(com.shy.db.vo.ActorTypeVo,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L202-L216 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
