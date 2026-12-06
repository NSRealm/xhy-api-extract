# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::938a7fa3cda25cbc`
- routeId: `938a7fa3cda25cbc`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/minaAdmin/activity/user/list`
- resolvedPath: `/minaAdmin/activity/user/list`
- controller: `MinaActivityUserController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaActivityUserController#getList(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java`
- handlerSummary: 参与人员列表
- handlerDoc: 新增条件过滤
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| activityId | query | java.lang.Integer | False |  |  |
| suId | query | java.lang.Long | True |  |  |
| registerStatus | query | java.lang.Integer | False |  |  |
| checkStatus | query | java.lang.Integer | False |  |  |
| keyword | query | java.lang.String | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, xhy_global_form_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_sign_up_fee, xhy_sign_up_info, xhy_sign_up_user, xhy_sign_user_fee, xhy_sign_user_tag, xhy_training_package, xhy_training_package_course, xhy_user, zp_activity_agenda_user, zp_activity_tag, zp_chamber_branch, zp_job, zp_training_course
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getWxConsoleUsers(shId,suId,registerStatus,checkStatus,keyword) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2272 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L705-734 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=signUpUserMapper.getWxConsoleUsers(shId,suId,registerStatus,checkStatus,keyword) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2272 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L705-734 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=xhy_member | operation=signUpUserMapper.getWxConsoleUsers(shId,suId,registerStatus,checkStatus,keyword) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2272 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L705-734 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=zp_activity_agenda_user | operation=activityAgendaUserMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L366 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_sign_user_fee | operation=signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35 | dynamicTags=foreach
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35 | dynamicTags=foreach
- #8 | kind=read | sqlOp=SELECT | table=xhy_training_package | operation=signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35 | dynamicTags=foreach
- #9 | kind=read | sqlOp=SELECT | table=xhy_training_package_course | operation=signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35 | dynamicTags=foreach
- #10 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=zp_activity_tag | operation=tagMapper.selectByExample(example) | branch=L1295 if (withTagInfo) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L314 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L157 if (needLoadAnswers) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L396 if (signUpInfo != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #15 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #16 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_sign_user_tag | operation=userTagMapper.selectByExample(example) | branch=L1295 if (withTagInfo) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L364 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L157 if (needLoadAnswers) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #21 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=52 | reason=LLM 源码切片仅保留前 24/52 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 11 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaActivityUserController sig=getList(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L47-L58 incomingBranch=None
```java
  47:     /**
  48:      * 新增条件过滤
  49:      */
  50:     @GetMapping("/list")
  51:     @Operation(summary="参与人员列表")
  52:     public Object getList(@RequestParam Integer shId, Integer activityId, @RequestParam Long suId,
  53:                           Integer registerStatus, Integer checkStatus,
  54:                            String keyword,
  55:                           @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
  56:         Map<String, Object> map = activityUserService.getWxConsoleUsers(shId, activityId, suId, registerStatus, checkStatus, keyword, page, size);
  57:         return ResponseUtil.ok(map);
  58:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=getWxConsoleUsers(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L370-L406 incomingBranch=None
```java
 370:     /**
 371:      * 查询 参与活动的用户
 372:      *
 373:      * @param shId           商会id
 374:      * @param activityId     活动id 也是subject_id
 375:      * @param suId           sign_up_info 的主键
 376:      * @param registerStatus 报名状态
 377:      * @param checkStatus    签到状态
 378:      * @param keyword        查询关键字
 379:      * @param page           分页参数 页码
 380:      * @param size           分页参数 页面数量
 381:      */
 382:     @Override
 383:     public Map<String, Object> getWxConsoleUsers(Integer shId, Integer activityId, Long suId, Integer registerStatus, Integer checkStatus, String keyword, Integer page, Integer size) {
 384:         PageHelper.startPage(page, size);
 385:         if (CommonUtil.isBlank(keyword)) {
 386:             keyword = null;
 387:         } else {
 388:             keyword = "%" + keyword + "%";
 389:         }
 390:         List<XhySignUpUser> list = signUpUserService.getWxConsoleUsers(shId, suId, registerStatus, checkStatus, keyword);
 391:         if (list.isEmpty()) {
 392:             return null;
 393:         }
 394:         signUpUserService.setMemberInfo(list);
 395:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
 396:         if (signUpInfo != null) {
 397:             signUpUserService.fillPersonalInfoFromSignFormForList(shId, signUpInfo.getFormId(), list);
 398:         }
 399:         setAgendaInfo(shId, activityId, list);
 400:         signUpUserService.setFeeInfo(list);
 401: 
 402:         HashMap<String, Object> map = Maps.newHashMap();
 403:         map.put("list", list);
 404:         map.put("total", ((int) PageInfo.of(list).getTotal()));
 405:         return map;
 406:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getWxConsoleUsers(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L639-L642 incomingBranch=None
```java
 639:     @Override
 640:     public List<XhySignUpUser> getWxConsoleUsers(Integer shId, Long suId, Integer registerStatus, Integer checkStatus, String keyword) {
 641:         return signUpRegistrationService.getWxConsoleUsers(shId, suId, registerStatus, checkStatus, keyword);
 642:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=setMemberInfo(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L608-L611 incomingBranch=None
```java
 608:     @Override
 609:     public void setMemberInfo(List<XhySignUpUser> list) {
 610:         signUpRegistrationService.setMemberInfo(list);
 611:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=fillPersonalInfoFromSignFormForList(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L499-L502 incomingBranch=L396 if (signUpInfo != null)
```java
 499:     @Override
 500:     public void fillPersonalInfoFromSignFormForList(Integer shId, Long formId, List<XhySignUpUser> users) {
 501:         signUpFormService.fillPersonalInfoFromSignFormForList(shId, formId, users);
 502:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=setAgendaInfo(java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L766-L773 incomingBranch=None
```java
 766:     private void setAgendaInfo(Integer shId, Integer activityId, List<XhySignUpUser> list) {        List<Long> actUserIds = list.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
 767:         Map<Long, List<Long>> map = activityAgendaService
 768:                 .getByActUserIdsAndActivityId(shId, activityId, actUserIds);
 769:         list.forEach(e -> {
 770:             List<Long> agendaIds = map.getOrDefault(e.getId(), new ArrayList<>());
 771:             e.setAgendaIds(agendaIds);
 772:         });
 773:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=setFeeInfo(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L457-L460 incomingBranch=None
```java
 457:     @Override
 458:     public void setFeeInfo(List<XhySignUpUser> list) {
 459:         signUpFeeService.setFeeInfo(list);
 460:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=getWxConsoleUsers(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2270-L2273 incomingBranch=None
```java
2270:     @Override
2271:     public List<XhySignUpUser> getWxConsoleUsers(Integer shId, Long suId, Integer registerStatus, Integer checkStatus, String keyword) {
2272:         return signUpUserMapper.getWxConsoleUsers(shId, suId, registerStatus, checkStatus, keyword);
2273:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=setMemberInfo(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1277-L1280 incomingBranch=None
```java
1277:     @Override
1278:     public void setMemberInfo(List<XhySignUpUser> list) {
1279:         setMemberInfo(list, true);
1280:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.SignUpFormServiceImpl sig=fillPersonalInfoFromSignFormForList(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L181-L190 incomingBranch=L396 if (signUpInfo != null)
```java
 181:     @Override
 182:     public void fillPersonalInfoFromSignFormForList(Integer shId, Long formId, List<XhySignUpUser> users) {
 183:         fillPersonalInfoFromSignForm(shId, formId, users);
 184:         if (CollUtil.isEmpty(users)) {
 185:             return;
 186:         }
 187:         for (XhySignUpUser user : users) {
 188:             user.setFieldAnswers(null);
 189:         }
 190:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.ActivityAgendaServiceImpl sig=getByActUserIdsAndActivityId(java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L361-L369 incomingBranch=None
```java
 361:     @Override
 362:     public Map<Long, List<Long>> getByActUserIdsAndActivityId(Integer shId, Integer activityId, List<Long> actUserIds) {
 363:         ZPExample example = new ZPExample(ZpActivityAgendaUser.class);
 364:         example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId)
 365:                 .andIn("actUserId", actUserIds).andEqualTo("deleted", 0);
 366:         return activityAgendaUserMapper.selectByExample(example).stream()
 367:                 .collect(Collectors.groupingBy(ZpActivityAgendaUser::getActUserId, Collectors
 368:                         .mapping(ZpActivityAgendaUser::getAgendaId, Collectors.toList())));
 369:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=setFeeInfo(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2199-L2214 incomingBranch=None
```java
2199:     @Override
2200:     public void setFeeInfo(List<XhySignUpUser> list) {
2201:         if (list == null || list.isEmpty()) {
2202:             return;
2203:         }
2204:         List<Long> signUserIds = list.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
2205:         Map<Long, SignUserFeeNameDto> map = getSignUserFeeDtoBySignUserIds(signUserIds);
2206:         list.forEach(e -> {
2207:             SignUserFeeNameDto dto = map.getOrDefault(e.getId(), new SignUserFeeNameDto());
2208:             e.setFeeNames(dto.feeNamesWithCost(e.getCost()));
2209:             e.setProofUrl(dto.getProofUrl());
2210:             e.setPackageClassHours(dto.getPackageClassHours());
2211:             e.setPackageStudyCredit(dto.getPackageStudyCredit());
2212:             e.setPackageCourses(dto.getPackageCourses());
2213:         });
2214:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=setMemberInfo(java.util.List,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1282-L1298 incomingBranch=None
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

### [15] role=service depth=4 class=com.shy.db.service.impl.SignUpFormServiceImpl sig=fillPersonalInfoFromSignForm(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L135-L179 incomingBranch=L396 if (signUpInfo != null)
```java
 135:     /**
 136:      * 从报名表单答案回填人员展示字段；表单没有则为空，不用用户表兜底。
 137:      */
 138:     @Override
 139:     public void fillPersonalInfoFromSignForm(Integer shId, Long formId, List<XhySignUpUser> users) {
 140:         if (CollUtil.isEmpty(users)) {
 141:             return;
 142:         }
 143:         // 先清空行上可能来自用户表 join 的值，避免误用
 144:         for (XhySignUpUser user : users) {
 145:             user.setUsername("");
 146:             user.setMobile("");
 147:             user.setCompanyName("");
 148:             user.setCompanyJob("");
 149:             user.setIdCard("");
 150:             user.setGender("");
 151:         }
 152:         if (shId == null || formId == null) {
 153:             return;
 154:         }
 155:         // 列表等场景可能已挂 fieldAnswers，避免重复查库
 156:         boolean needLoadAnswers = users.stream().anyMatch(u -> u.getFieldAnswers() == null);
 157:         if (needLoadAnswers) {
 158:             formService.setListColumnFormAnswers(shId, formId, users, false);
 159:         }
 160:         List<XhyFormField> fields = formService.getFields(shId, formId, false);
 161:         if (CollUtil.isEmpty(fields)) {
 162:             return;
 163:         }
 164:         Map<String, Long> propFieldIdMap = fields.stream()
 165:                 .filter(f -> StringUtils.isNotBlank(f.getFieldProperty()))
 166:                 .collect(Collectors.toMap(XhyFormField::getFieldProperty, XhyFormField::getId, (a, b) -> a));
 167:         for (XhySignUpUser user : users) {
 168:             Map<Long, List<FormAnswerItem>> fieldAnswers = user.getFieldAnswers();
 169:             if (fieldAnswers == null) {
 170:                 fieldAnswers = Collections.emptyMap();
 171:             }
 172:             user.setUsername(joinFormAnswer(fieldAnswers, propFieldIdMap.get(USERNAME.getFieldProperty())));
 173:             user.setMobile(joinFormAnswer(fieldAnswers, propFieldIdMap.get(MOBILE.getFieldProperty())));
 174:             user.setCompanyName(joinFormAnswer(fieldAnswers, propFieldIdMap.get(COMPANY_NAME.getFieldProperty())));
 175:             user.setCompanyJob(joinFormAnswer(fieldAnswers, propFieldIdMap.get(COMPANY_JOB.getFieldProperty())));
 176:             user.setIdCard(joinFormAnswer(fieldAnswers, propFieldIdMap.get(ID_CARD.getFieldProperty())));
 177:             user.setGender(joinFormAnswer(fieldAnswers, propFieldIdMap.get(GENDER.getFieldProperty())));
 178:         }
 179:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=getSignUserFeeDtoBySignUserIds(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2227-L2231 incomingBranch=None
```java
2227:     @Override
2228:     public Map<Long, SignUserFeeNameDto> getSignUserFeeDtoBySignUserIds(List<Long> signUserIds) {
2229:         List<SignUserFeeNameDto> dtoList = signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds);
2230:         return dtoList.stream().collect(Collectors.toMap(SignUserFeeNameDto::getSignUserId, e->e));
2231:     }
```

### [17] role=service depth=5 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIdsWithMemberInfo(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L138-L142 incomingBranch=None
```java
 138:     @Override
 139:     public Map<Long, XhyUser> getByIdsWithMemberInfo(List<Long> userIds) {
 140:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
 141:         return memberUserQueryService.getByIdsWithMemberInfo(userIds);
 142:     }
```

### [18] role=component depth=5 class=com.shy.db.spi.activity.ActivityTagReadSpiImpl sig=setTagInfo(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityTagReadSpiImpl.java#L23-L26 incomingBranch=L1295 if (withTagInfo)
```java
  23:     @Override
  24:     public void setTagInfo(List<? extends TagInfoInclude> list) {
  25:         activityTagService.setTagInfo(list);
  26:     }
```

### [19] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=setListColumnFormAnswers(java.lang.Integer,java.lang.Long,java.util.List,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4372-L4399 incomingBranch=L157 if (needLoadAnswers)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L396 if (signUpInfo != null)
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [21] role=service depth=5 class=com.shy.db.service.impl.SignUpFormServiceImpl sig=joinFormAnswer(java.util.Map,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L192-L204 incomingBranch=L396 if (signUpInfo != null)
```java
 192:     private static String joinFormAnswer(Map<Long, List<FormAnswerItem>> fieldAnswers, Long fieldId) {
 193:         if (fieldId == null || fieldAnswers == null) {
 194:             return "";
 195:         }
 196:         List<FormAnswerItem> items = fieldAnswers.get(fieldId);
 197:         if (CollUtil.isEmpty(items)) {
 198:             return "";
 199:         }
 200:         return items.stream()
 201:                 .map(FormAnswerItem::getAnswer)
 202:                 .filter(StringUtils::isNotBlank)
 203:                 .collect(Collectors.joining(","));
 204:     }
```

### [22] role=service depth=6 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdsWithMemberInfo(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L52-L59 incomingBranch=None
```java
  52:     @Override
  53:     public Map<Long, XhyUser> getByIdsWithMemberInfo(List<Long> userIds) {
  54:         Map<Long, XhyUser> users = userQueryService.getByIds(userIds);
  55:         if (!users.isEmpty()) {
  56:             setMemberInfos(new ArrayList<>(users.values()));
  57:         }
  58:         return users;
  59:     }
```

### [23] role=service depth=6 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=setTagInfo(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L237-L265 incomingBranch=L1295 if (withTagInfo)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4040-L4052 incomingBranch=L157 if (needLoadAnswers)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
