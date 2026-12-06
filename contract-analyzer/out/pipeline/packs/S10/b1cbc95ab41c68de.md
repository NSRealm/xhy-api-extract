# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::b1cbc95ab41c68de`
- routeId: `b1cbc95ab41c68de`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/signUp/deleteUser`
- resolvedPath: `/admin/signUp/deleteUser`
- controller: `AdminSignUpController`
- handlerSignature: `com.shy.admin.controller.AdminSignUpController#deleteUser(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java`
- handlerSummary: 删除报名人员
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
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| signUserId | queryOrForm | java.lang.Long | True |  |  |
| loginUserId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L52`、`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L52`、`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, xhy_global_form_config, xhy_sign_up_info, xhy_sign_up_request, xhy_sign_up_user, xhy_voucher_record
- tablesWritten: xhy_sign_up_request, xhy_sign_up_user, xhy_voucher, xhy_voucher_record

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_sign_up_user | operation=signUpUserMapper.logicDeleteById(signUserId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2663 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L93 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=write | sqlOp=DML | table=xhy_sign_up_request | operation=requestMapper.updateByPrimaryKeySelective(request) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #6 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=requestMapper.selectByPrimaryKey(requestId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L48 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_voucher_record | operation=voucherRecordMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L555 | via=SelectByExampleMapper.selectByExample
- #9 | kind=write | sqlOp=UPDATE | table=xhy_voucher | operation=voucherMapper.recoverVoucherQuantity(voucherId,recoverNum) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L61-67
- #10 | kind=write | sqlOp=DML | table=xhy_voucher_record | operation=voucherRecordMapper.updateByExampleSelective(record,example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L587 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #11 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1275 if (CommonUtil.collectionIsNotNull(answerList)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L51 if (signUpUser == null) | snippet=new ValidateException("报名人员不存在！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L52
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L10 if (!expression) | snippet=new BizException(message) | ev=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SignUpRegistrationServiceImpl | method=deleteUser(java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2654
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.VoucherServiceImpl | method=recoverVoucherRecord(java.lang.Long,java.util.List,java.lang.Long) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L518

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=setRemove | snippet=redisUtil.setRemove(Constants.ACTIVITY_DRAW + signUpUser.getSuId(),signUpUser.getDrawNo()) | branch=L2670 if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2671
- ev#2 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new SignUpSceneEvent(SignUpSceneOperateEnum.DELETED,signUpInfo.getShId(),signUpInfo.getSubjectId(),signUpInf... | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1734
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForSet | snippet=redisTemplate.opsForSet() | branch=L2670 if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L517
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L2670 if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L521
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L2670 if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L521
- ev#6 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#7 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#8 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#9 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#10 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#11 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#12 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#13 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#14 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=34 | reason=LLM 源码切片仅保留前 24/34 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_up_user ← operation=signUpUserMapper.logicDeleteById(signUserId) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2663
- 表 xhy_sign_up_request ← operation=requestMapper.updateByPrimaryKeySelective(request) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969
- 表 xhy_voucher ← operation=voucherMapper.recoverVoucherQuantity(voucherId,recoverNum) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594
- 表 xhy_voucher_record ← operation=voucherRecordMapper.updateByExampleSelective(record,example) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L587

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSignUpController sig=deleteUser(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L497-L503 incomingBranch=None
```java
 497:     @PostMapping("deleteUser")
 498:     @Operation(summary = "删除报名人员")
 499:     public Object deleteUser(@RequestShId Integer shId, @RequestParam Long signUserId, @RequestUser Long loginUserId) {
 500:         signUpTenantGuard.requireSignUser(signUserId, shId);
 501:         signUpUserService.deleteUser(signUserId, loginUserId);
 502:         return ResponseUtil.ok();
 503:     }
```

### [2] role=service depth=1 class=com.shy.db.service.support.SignUpTenantGuard sig=requireSignUser(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L46-L54 incomingBranch=None
```java
  46:     /**
  47:      * 取当前租户的报名人员，不存在直接报业务异常。
  48:      */
  49:     public void requireSignUser(Long signUserId, Integer shId) {
  50:         XhySignUpUser signUpUser = signUpUserService.getByIdAndShId(signUserId, shId);
  51:         if (signUpUser == null) {
  52:             throw new ValidateException("报名人员不存在！");
  53:         }
  54:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=deleteUser(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L709-L712 incomingBranch=None
```java
 709:     @Override
 710:     public void deleteUser(Long signUserId, Long optUserId) {
 711:         signUpRegistrationService.deleteUser(signUserId, optUserId);
 712:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getByIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L149-L152 incomingBranch=None
```java
 149:     @Override
 150:     public XhySignUpUser getByIdAndShId(Long signUserId, Integer shId) {
 151:         return signUpUserBasicService.getByIdAndShId(signUserId, shId);
 152:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=deleteUser(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2653-L2677 incomingBranch=None
```java
2653:     @Override
2654:     @Transactional(rollbackFor = Exception.class)
2655:     public void deleteUser(Long signUserId, @Nullable Long optUserId) {
2656:         XhySignUpUser signUpUser = signUpUserBasicService.getById(signUserId);
2657:         AssertUtils.check(signUpUser != null, "未找到报名记录！");
2658:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
2659: 
2660:         // 删除报名联动（清座位交给 activity、删考试记录交给 examination）
2661:         publishDeletedSceneEvent(signUpInfo, signUpUser, optUserId);
2662: 
2663:         signUpUserMapper.logicDeleteById(signUserId);
2664:         XhySignUpRequest signUpRequest = signUpRequestService.getRequestById(signUpUser.getRequestId());
2665:         AssertUtils.check(signUpRequest != null, "未找到报名请求！");
2666:         //更新报名中的报名数量
2667:         signUpRequest.setBuyNum(signUpRequest.getBuyNum() - 1);
2668:         signUpRequestService.updateRequest(signUpRequest);
2669:         //移除考号，抽签号
2670:         if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0) {
2671:             redisUtil.setRemove(Constants.ACTIVITY_DRAW + signUpUser.getSuId(), signUpUser.getDrawNo());
2672:         }
2673:         //恢复表单选项计数
2674:         formService.recoverOptionCounter(signUpInfo.getShId(), Collections.singletonList(signUserId), signUpInfo.getFormId());
2675:         //如使用了代金券 恢复代金券次数
2676:         voucherSpi.recoverVoucherRecord(signUpRequest.getId(), Collections.singletonList(signUserId), optUserId);
2677:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getByIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L87-L94 incomingBranch=None
```java
  87:     @Override
  88:     public XhySignUpUser getByIdAndShId(Long id, Integer shId) {
  89:         if (id == null || shId == null) {
  90:             return null;
  91:         }
  92:         // 按 id + sh_id 查询，避免只凭 signUserId 改动其他协会报名人员
  93:         return signUpUserMapper.selectByPrimaryKeyWithTenant(id, shId);
  94:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85 incomingBranch=None
```java
  82:     @Override
  83:     public XhySignUpUser getById(Long id) {
  84:         return signUpUserMapper.selectByPrimaryKey(id);
  85:     }
```

### [8] role=other depth=3 class=com.shy.common.util.AssertUtils sig=check(boolean,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L9-L13 incomingBranch=None
```java
   9:     public static void check(boolean expression, String message) {
  10:         if (!expression) {
  11:             throw new BizException(message);
  12:         }
  13:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=publishDeletedSceneEvent(com.shy.db.entity.XhySignUpInfo,com.shy.db.entity.XhySignUpUser,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1725-L1736 incomingBranch=None
```java
1725:     /**
1726:      * 发布「删除报名」场景联动事件（清座位交给 activity、删考试记录交给 examination）
1727:      */
1728:     private void publishDeletedSceneEvent(XhySignUpInfo signUpInfo, XhySignUpUser signUpUser, Long userId) {
1729:         SignUpSceneUserBo bo = new SignUpSceneUserBo();
1730:         bo.setSignUserId(signUpUser.getId());
1731:         bo.setUserId(signUpUser.getUserId());
1732:         bo.setSuId(signUpUser.getSuId());
1733:         bo.setShId(signUpUser.getShId());
1734:         applicationContext.publishEvent(new SignUpSceneEvent(SignUpSceneOperateEnum.DELETED,
1735:                 signUpInfo.getShId(), signUpInfo.getSubjectId(), signUpInfo.getType(), Collections.singletonList(bo), userId));
1736:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=getRequestById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545 incomingBranch=None
```java
 541:     @Override
 542:     public XhySignUpRequest getRequestById(Long requestId) {
 543:         // 查询实现下沉到 SignUpRequestQuerySupport（对外签名不变）
 544:         return signUpRequestQuerySupport.getRequestById(requestId);
 545:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=updateRequest(com.shy.db.entity.XhySignUpRequest) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L966-L970 incomingBranch=None
```java
 966:     @Override
 967:     public void updateRequest(XhySignUpRequest request) {
 968:         request.setUpdateTime(new Date());
 969:         requestMapper.updateByPrimaryKeySelective(request);
 970:     }
```

### [13] role=other depth=3 class=com.shy.common.util.RedisUtil sig=setRemove(java.lang.String,java.lang.Object[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L508-L523 incomingBranch=L2670 if (signUpUser.getDrawNo() != null && signUpUser.getDrawNo() > 0)
```java
 508:     /**
 509:      * 移除值为value的
 510:      *
 511:      * @param key    键
 512:      * @param values 值 可以是多个
 513:      * @return 移除的个数
 514:      */
 515:     public long setRemove(String key, Object... values) {
 516:         try {
 517:             return redisTemplate.opsForSet().remove(key, values);
 518:         } catch (Exception e) {
 519:             return 0;
 520:         } finally {
 521:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 522:         }
 523:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=recoverOptionCounter(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6498-L6502 incomingBranch=None
```java
6498:     @Override
6499:     public void recoverOptionCounter(Integer shId, List<Long> recordIds, Long formId) {
6500:         List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, formId, recordIds);
6501:         recoverOptionCounter(answerList, formId);
6502:     }
```

### [15] role=component depth=3 class=com.shy.db.spi.order.VoucherSpiImpl sig=recoverVoucherRecord(java.lang.Long,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/VoucherSpiImpl.java#L31-L34 incomingBranch=None
```java
  31:     @Override
  32:     public void recoverVoucherRecord(Long requestId, @Nullable List<Long> signUserIds, @Nullable Long optUserId) {
  33:         voucherService.recoverVoucherRecord(requestId, signUserIds, optUserId);
  34:     }
```

### [16] role=component depth=4 class=com.shy.db.service.support.SignUpRequestQuerySupport sig=getRequestById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L44-L49 incomingBranch=None
```java
  44:     /**
  45:      * 按 id 取报名申请（搬自 SignUpRequestServiceImpl#getRequestById）
  46:      */
  47:     public XhySignUpRequest getRequestById(Long requestId) {
  48:         return requestMapper.selectByPrimaryKey(requestId);
  49:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226 incomingBranch=None
```java
6203:     @Override
6204:     public List<XhyFormAnswer> getAnsByRecordIds(Integer shId, Long formId, List<Long> recordId) {
6205:         if (CollUtil.isEmpty(recordId)) {
6206:             return new ArrayList<>(0);
6207:         }
6208:         //看当前表单是否引用自字段池，如果是的话，表单答案的formId为poolForm
6209:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
6210:         Long poolForm = formConfig.subjectPoolForm(formId);
6211: 
6212:         // 分批按 recordId 查后合并（去重/批大小/告警由 BatchExecutor 处理），避免超长 IN 触发全表扫
6213:         List<XhyFormAnswer> answers = BatchExecutor.batch(log, recordId, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
6214:             ZPExample example = new ZPExample(XhyFormAnswer.class);
6215:             example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andIn("recordId", batch)
6216:                     .andEqualTo("deleted", 0);
6217:             example.setOrderByClause("idx asc");
6218:             return answerMapper.selectByExample(example);
6219:         });
6220:         // 分批会打乱批间顺序，按 idx 恢复原排序
6221:         answers.sort(Comparator.comparing(XhyFormAnswer::safeIdx));
6222: 
6223:         List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(shId, formId);
6224:         answers.forEach(e -> e.trans2Answers(fields));
6225:         return answers;
6226:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=recoverOptionCounter(java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1274-L1280 incomingBranch=None
```java
1274:     private void recoverOptionCounter(List<XhyFormAnswer> answerList, Long formId) {
1275:         if(CommonUtil.collectionIsNotNull(answerList)){
1276:             Integer shId = answerList.get(0).getShId();
1277:             Map<Long, XhyFormField> fieldMap = getFieldMap(shId, formId);
1278:             dealOptionCounter(fieldMap, answerList, Collections.emptyList());
1279:         }
1280:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.VoucherServiceImpl sig=recoverVoucherRecord(java.lang.Long,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L511-L539 incomingBranch=None
```java
 511:     /**
 512:      * 报名取消后 恢复代金券次数
 513:      * @param requestId 报名requestId
 514:      * @param optUserId 操作人
 515:      * @param signUpUserIds signUpUser表id
 516:      */
 517:     @Override
 518:     @Transactional(rollbackFor = Exception.class)
 519:     public void recoverVoucherRecord(Long requestId, @Nullable List<Long> signUpUserIds, @Nullable Long optUserId) {
 520:         List<XhyVoucherRecord> records = queryRecordByRequestId(requestId, signUpUserIds);
 521:         if(CollUtil.isEmpty(records)){
 522:             return;
 523:         }
 524:         //根据代金券id分组
 525:         Map<Long, List<XhyVoucherRecord>> recordMap = records.stream().collect(Collectors.groupingBy(XhyVoucherRecord::getVoucherId));
 526:         for (Map.Entry<Long, List<XhyVoucherRecord>> entry : recordMap.entrySet()) {
 527:             Long voucherId = entry.getKey();
 528:             List<XhyVoucherRecord> recordList = entry.getValue();
 529:             //获取本次报名使用的代金券次数
 530:             Integer recoverNum = recordList.stream()
 531:                     .map(XhyVoucherRecord::getUseQuantity)
 532:                     .filter(Objects::nonNull)
 533:                     .reduce(0, Integer::sum);
 534:             //代金券次数恢复
 535:             recoverVoucherQuantity(voucherId, recoverNum);
 536:         }
 537:         //代金券使用记录置为撤销
 538:         updateRecordByRequestId(requestId, VoucherUseStatusEnum.CANCELLED.getKey(), signUpUserIds, optUserId);
 539:     }
```

### [20] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [21] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=None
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

### [22] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldMap(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6504-L6507 incomingBranch=L1275 if (CommonUtil.collectionIsNotNull(answerList))
```java
6504:     private Map<Long, XhyFormField> getFieldMap(Integer shId, Long formId) {
6505:         List<XhyFormField> fieldList = getFields(shId, formId, false);
6506:         return fieldList.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
6507:     }
```

### [23] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(java.util.Map,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4307-L4321 incomingBranch=L1275 if (CommonUtil.collectionIsNotNull(answerList))
```java
4307:     private void dealOptionCounter(Map<Long,XhyFormField> fieldMap, List<XhyFormAnswer> oldAnswers, List<FormFieldBo> newAnswers) {
4308:         List<XhyFormField> counterFields = fieldMap.values().stream().filter(XhyFormField::getCounterEnable).collect(Collectors.toList());
4309:         if (counterFields.isEmpty()) {
4310:             return;
4311:         }
4312:         Map<Long, List<FormAnswerItem>> oldAnsItemMap = oldAnswers.stream().peek(e -> e.trans2Answers(new ArrayList<>(fieldMap.values())))
4313:                 .flatMap(e -> e.getAnswers().stream())
4314:                 .collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, this::mergeAnswer));
4315:         Map<Long, List<FormAnswerItem>> ansItemMap = newAnswers.stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, this::mergeAnswer));
4316:         counterFields.forEach(e -> {
4317:             List<FormAnswerItem> oldAns = oldAnsItemMap.getOrDefault(e.getId(), new ArrayList<>());
4318:             List<FormAnswerItem> newAns = ansItemMap.getOrDefault(e.getId(), new ArrayList<>());
4319:             dealOptionCounter(e, oldAns, newAns);
4320:         });
4321:     }
```

### [24] role=service depth=5 class=com.shy.db.service.impl.VoucherServiceImpl sig=queryRecordByRequestId(java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L541-L556 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
