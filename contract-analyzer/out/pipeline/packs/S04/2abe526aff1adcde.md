# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2abe526aff1adcde`
- routeId: `2abe526aff1adcde`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/mms/signUp/getSignUpInfoByRequestId`
- resolvedPath: `/mms/signUp/getSignUpInfoByRequestId`
- controller: `MmsSignUpController`
- handlerSignature: `com.shy.mms.controller.MmsSignUpController#getSignUpInfoByRequestId(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java`
- handlerSummary: 根据报名请求ID获取报名详情
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| requestId | query | java.lang.Long | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L513`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L521`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L513`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L521`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, xhy_global_form_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_sign_up_fee, xhy_sign_up_info, xhy_sign_up_request, xhy_sign_up_user, xhy_sign_user_fee, xhy_sign_user_tag, zp_activity_agenda_user, zp_activity_tag, zp_chamber_branch, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=requestMapper.selectByPrimaryKey(requestId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L48 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | branch=L2526 if (CollUtil.isNotEmpty(signUpUsers)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_user_fee | operation=signUserFeeMapper.getFeeListBySignUserIds(shId,signUserIds) | branch=L2526 if (CollUtil.isNotEmpty(signUpUsers)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3854 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L47-67 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=signUserFeeMapper.getFeeListBySignUserIds(shId,signUserIds) | branch=L2526 if (CollUtil.isNotEmpty(signUpUsers)) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3854 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L47-67 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L55 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=zp_activity_agenda_user | operation=activityAgendaUserMapper.selectByExample(example) | branch=L2526 if (CollUtil.isNotEmpty(signUpUsers)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L366 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L2526 if (CollUtil.isNotEmpty(signUpUsers)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L2526 if (CollUtil.isNotEmpty(signUpUsers)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=zp_activity_tag | operation=tagMapper.selectByExample(example) | branch=L1295 if (withTagInfo) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L314 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #12 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_sign_user_tag | operation=userTagMapper.selectByExample(example) | branch=L1295 if (withTagInfo) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L364 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(request == null || Boolean.TRUE.equals(request.getDeleted()) || !Objects.equals(request.getShId(),shId),"未找到当前协会的报名记录！") | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L513
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!participant,"未找到当前用户的报名记录！") | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L521
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(principal == null || principal.getShId() == null,"未找到当前登录协会！") | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445
- #4 | type=com.shy.common.exception.NeedLoginException | via=throw | status=200 | branch=L450 if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) | snippet=new NeedLoginException() | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L451

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=44 | reason=LLM 源码切片仅保留前 24/44 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 14 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsSignUpController sig=getSignUpInfoByRequestId(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L213-L220 incomingBranch=None
```java
 213:     @GetMapping("getSignUpInfoByRequestId")
 214:     @Operation(summary = "根据报名请求ID获取报名详情")
 215:     public Object getSignUpInfoByRequestId(@RequestParam Long requestId, @LoginInfo XhyPrincipal principal) {
 216:         XhySignUpRequest request = requireRequestParticipant(requestId, principal);
 217:         SignUpRequestInfoVo requestInfoVo = signUpUserService.getSignUpInfoByRequestId(
 218:                 request.getShId(), requestId);
 219:         return ResponseUtil.ok(requestInfoVo);
 220:     }
```

### [2] role=controller depth=1 class=com.shy.mms.controller.MmsSignUpController sig=requireRequestParticipant(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L506-L523 incomingBranch=None
```java
 506:     /**
 507:      * 报名详情允许申请发起人或该 request 下的任一报名人查看；协会边界仍以 Principal 为准。
 508:      */
 509:     private XhySignUpRequest requireRequestParticipant(Long requestId, XhyPrincipal principal) {
 510:         Integer shId = requirePrincipalShId(principal);
 511:         Long userId = requirePrincipalUserId(principal);
 512:         XhySignUpRequest request = signUpRequestService.getRequestById(requestId);
 513:         AssertUtils.error(request == null || Boolean.TRUE.equals(request.getDeleted())
 514:                 || !Objects.equals(request.getShId(), shId), "未找到当前协会的报名记录！");
 515:         if (Objects.equals(request.getUserId(), userId)) {
 516:             return request;
 517:         }
 518:         boolean participant = signUpUserService.getListByRequestId(requestId).stream()
 519:                 .anyMatch(user -> !Objects.equals(user.getDeleted(), 1)
 520:                         && Objects.equals(user.getUserId(), userId));
 521:         AssertUtils.error(!participant, "未找到当前用户的报名记录！");
 522:         return request;
 523:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getSignUpInfoByRequestId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L694-L697 incomingBranch=None
```java
 694:     @Override
 695:     public SignUpRequestInfoVo getSignUpInfoByRequestId(Integer shId, Long requestId) {
 696:         return signUpRegistrationService.getSignUpInfoByRequestId(shId, requestId);
 697:     }
```

### [4] role=controller depth=2 class=com.shy.mms.controller.MmsSignUpController sig=requirePrincipalShId(com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L444-L447 incomingBranch=None
```java
 444:     private Integer requirePrincipalShId(XhyPrincipal principal) {
 445:         AssertUtils.error(principal == null || principal.getShId() == null, "未找到当前登录协会！");
 446:         return principal.getShId();
 447:     }
```

### [5] role=controller depth=2 class=com.shy.mms.controller.MmsSignUpController sig=requirePrincipalUserId(com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L449-L454 incomingBranch=None
```java
 449:     private Long requirePrincipalUserId(XhyPrincipal principal) {
 450:         if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) {
 451:             throw new NeedLoginException();
 452:         }
 453:         return principal.getUserId();
 454:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=getRequestById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545 incomingBranch=None
```java
 541:     @Override
 542:     public XhySignUpRequest getRequestById(Long requestId) {
 543:         // 查询实现下沉到 SignUpRequestQuerySupport（对外签名不变）
 544:         return signUpRequestQuerySupport.getRequestById(requestId);
 545:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getListByRequestId(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L573-L576 incomingBranch=None
```java
 573:     @Override
 574:     public List<XhySignUpUser> getListByRequestId(Long requestId) {
 575:         return signUpRegistrationService.getListByRequestId(requestId);
 576:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=getSignUpInfoByRequestId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2522-L2536 incomingBranch=None
```java
2522:     @Override
2523:     public SignUpRequestInfoVo getSignUpInfoByRequestId(Integer shId, Long requestId) {
2524:         SignUpRequestInfoVo requestInfoVo = new SignUpRequestInfoVo();
2525:         List<XhySignUpUser> signUpUsers = getListByRequestId(requestId);
2526:         if (CollUtil.isNotEmpty(signUpUsers)) {
2527:             XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUsers.get(0).getSuId());
2528:             // 详情页需要展示赛事身份；复用活动 tag 的批量回填，保留 tagIds 与 tagName。
2529:             setMemberInfo(signUpUsers);
2530:             setMultiFees(shId, signUpUsers);
2531:             setAgendaIds(shId, signUpInfo.getSubjectId(), signUpUsers);
2532:             setFormAnswer(signUpInfo, signUpUsers);
2533:         }
2534:         requestInfoVo.setSignUpUserList(signUpUsers);
2535:         return requestInfoVo;
2536:     }
```

### [9] role=component depth=3 class=com.shy.db.service.support.SignUpRequestQuerySupport sig=getRequestById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L44-L49 incomingBranch=None
```java
  44:     /**
  45:      * 按 id 取报名申请（搬自 SignUpRequestServiceImpl#getRequestById）
  46:      */
  47:     public XhySignUpRequest getRequestById(Long requestId) {
  48:         return requestMapper.selectByPrimaryKey(requestId);
  49:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=getListByRequestId(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L207-L211 incomingBranch=None
```java
 207:     @Override
 208:     public List<XhySignUpUser> getListByRequestId(Long requestId) {
 209:         // 查询实现下沉到 SignUpUserQuerySupport（对外签名不变）
 210:         return signUpUserQuerySupport.getListByRequestId(requestId);
 211:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=setMemberInfo(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1277-L1280 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
```java
1277:     @Override
1278:     public void setMemberInfo(List<XhySignUpUser> list) {
1279:         setMemberInfo(list, true);
1280:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=setMultiFees(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3849-L3868 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
```java
3849:     /**
3850:      * 加载票种
3851:      */
3852:     private void setMultiFees(Integer shId, List<XhySignUpUser> signUpUsers) {
3853:         List<Long> signUserIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
3854:         List<SignUserFeeDto> userFees = signUserFeeMapper.getFeeListBySignUserIds(shId, signUserIds);
3855:         if (CollUtil.isNotEmpty(userFees)) {
3856:             List<MultiFeeDto> feeDtos = userFees.stream().map(e -> {
3857:                 MultiFeeDto feeDto = new MultiFeeDto();
3858:                 BeanUtils.copyProperties(e, feeDto);
3859:                 BigDecimal buyNum = BigDecimal.valueOf(e.getBuyNum() == null ? 1 : e.getBuyNum());
3860:                 feeDto.setTotalFee(e.getChangeFee() == null ? BigDecimal.ZERO : e.getChangeFee().multiply(buyNum));
3861:                 return feeDto;
3862:             }).collect(Collectors.toList());
3863:             Map<Long, List<MultiFeeDto>> userFeeMap = feeDtos.stream().collect(Collectors.groupingBy(MultiFeeDto::getSignUserId));
3864:             signUpUsers.forEach(e -> {
3865:                 e.setMultiFees(userFeeMap.getOrDefault(e.getId(), null));
3866:             });
3867:         }
3868:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=setAgendaIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3836-L3847 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
```java
3836:     /**
3837:      * 加载活动议程
3838:      */
3839:     private void setAgendaIds(Integer shId, Long activityId, List<XhySignUpUser> signUpUsers) {
3840:         List<Long> suIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
3841:         Map<Long, List<Long>> agendaMap = activityAgendaReadSpi.getByActUserIdsAndActivityId(shId, activityId.intValue(), suIds);
3842:         if (CollUtil.isNotEmpty(agendaMap)) {
3843:             signUpUsers.forEach(e -> {
3844:                 e.setAgendaIds(agendaMap.getOrDefault(e.getId(), null));
3845:             });
3846:         }
3847:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=setFormAnswer(com.shy.db.entity.XhySignUpInfo,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3804-L3834 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
```java
3804:     private void setFormAnswer(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers) {
3805:         List<Long> signUserIds = signUpUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
3806:         List<XhyFormAnswer> answerList = formService.getAnsByRecordIds(signUpInfo.getShId(), signUpInfo.getFormId(), signUserIds);
3807:         Map<Long, XhyFormAnswer> answerMap = answerList.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, (a, b) -> a));
3808:         List<Long> subFormIds = answerList.stream()
3809:                 .flatMap(answer -> answer.getAnswers().stream())
3810:                 .filter(field -> Objects.equals(field.getParamType(), FormFieldTypeEnum.SUB_FORM.getCode()))
3811:                 .map(FormFieldBo::getRefForm)
3812:                 .filter(id -> id != null && id > 0)
3813:                 .distinct().collect(Collectors.toList());
3814:         Map<Long, Map<Long, List<PageFieldBo>>> subAnswersByForm = new HashMap<>();
3815:         // 子表单按引用表单和原报名人员记录存储；每个引用表单一次查齐，保留各人员的份数与顺序。
3816:         for (Long subFormId : subFormIds) {
3817:             List<XhyFormAnswer> subAnswers = formService.getAnsByRecordIds(signUpInfo.getShId(), subFormId, signUserIds);
3818:             subAnswersByForm.put(subFormId, subAnswers.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId,
3819:                     Collectors.mapping(XhyFormAnswer::toPageFieldAnswerBo, Collectors.toList()))));
3820:         }
3821:         signUpUsers.forEach(e -> {
3822:             XhyFormAnswer formAnswer = answerMap.getOrDefault(e.getId(), null);
3823:             if (formAnswer != null) {
3824:                 formAnswer.getAnswers().stream()
3825:                         .filter(field -> Objects.equals(field.getParamType(), FormFieldTypeEnum.SUB_FORM.getCode()))
3826:                         .forEach(field -> field.setSubFieldAnswers(subAnswersByForm
3827:                                 .getOrDefault(field.getRefForm(), Collections.emptyMap())
3828:                                 .getOrDefault(e.getId(), Collections.emptyList())));
3829:                 formAnswer.setAnswer(null);
3830:                 formAnswer.setId(null);
3831:                 e.setFormAnswers(formAnswer);
3832:             }
3833:         });
3834:     }
```

### [16] role=component depth=4 class=com.shy.db.service.support.SignUpUserQuerySupport sig=getListByRequestId(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L47-L56 incomingBranch=None
```java
  47:     /**
  48:      * 按报名申请 id 取报名人列表（按 id 倒序）
  49:      * （搬自 SignUpRegistrationServiceImpl#getListByRequestId）
  50:      */
  51:     public List<XhySignUpUser> getListByRequestId(Long requestId) {
  52:         ZPExample example = new ZPExample(XhySignUpUser.class);
  53:         example.or().andEqualTo("requestId", requestId);
  54:         example.setOrderByClause("id desc");
  55:         return signUpUserMapper.selectByExample(example);
  56:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=setMemberInfo(java.util.List,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1282-L1298 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
```java
1282:     private void setMemberInfo(List<XhySignUpUser> list, boolean withTagInfo) {
1283:         if (list.isEmpty()) {
1284:             return;
1285:         }
1286:         List<Long> userIds = list.stream().map(XhySignUpUser::getUserId).filter(e -> e != null && e > 0)
1287:                 .collect(Collectors.toList());
1288:         Map<Long, XhyUser> userMap = memberUserService.getByIdsWithMemberInfo(userIds);
1289:         list.forEach(e -> {
1290:             XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
1291:             e.setMemberType(user.getMemberType());
1292:             e.setUserType(user.getUserType());
1293:             e.setIsMember(user.getMemberId() != null && user.getMemberId() > 0 ? 1 : 0);
1294:         });
1295:         if (withTagInfo) {
1296:             activityTagReadSpi.setTagInfo(list);
1297:         }
1298:     }
```

### [18] role=component depth=4 class=com.shy.db.spi.activity.ActivityAgendaReadSpiImpl sig=getByActUserIdsAndActivityId(java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityAgendaReadSpiImpl.java#L22-L25 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
```java
  22:     @Override
  23:     public Map<Long, List<Long>> getByActUserIdsAndActivityId(Integer shId, Integer activityId, List<Long> actUserIds) {
  24:         return activityAgendaService.getByActUserIdsAndActivityId(shId, activityId, actUserIds);
  25:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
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

### [20] role=service depth=5 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIdsWithMemberInfo(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L138-L142 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
```java
 138:     @Override
 139:     public Map<Long, XhyUser> getByIdsWithMemberInfo(List<Long> userIds) {
 140:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
 141:         return memberUserQueryService.getByIdsWithMemberInfo(userIds);
 142:     }
```

### [21] role=component depth=5 class=com.shy.db.spi.activity.ActivityTagReadSpiImpl sig=setTagInfo(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityTagReadSpiImpl.java#L23-L26 incomingBranch=L1295 if (withTagInfo)
```java
  23:     @Override
  24:     public void setTagInfo(List<? extends TagInfoInclude> list) {
  25:         activityTagService.setTagInfo(list);
  26:     }
```

### [22] role=service depth=5 class=com.shy.db.service.impl.ActivityAgendaServiceImpl sig=getByActUserIdsAndActivityId(java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L361-L369 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=L2526 if (CollUtil.isNotEmpty(signUpUsers))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
