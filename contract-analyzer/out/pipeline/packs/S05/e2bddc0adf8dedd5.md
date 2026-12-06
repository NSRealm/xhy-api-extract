# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e2bddc0adf8dedd5`
- routeId: `e2bddc0adf8dedd5`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/activity_user/signOut`
- resolvedPath: `/mina/wx/activity_user/signOut`
- controller: `WxActivityUserController`
- handlerSignature: `com.shy.wx.controller.WxActivityUserController#checkOut(java.lang.Integer,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxActivityUserController.java`
- handlerSummary: 活动签退
- handlerDoc: 签退 @param shId        商会id @param activityId  活动id
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [masking.desensitization-data] 响应数据脱敏拦截器与 Jackson 字段脱敏；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L45`、`xhy-common/src/main/java/com/shy/common/interceptor/DesensitizationContextInterceptor.java#L20-L58`、`xhy-common/src/main/java/com/shy/common/annotation/DesensitizationData.java#L16-L25`、`xhy-common/src/main/java/com/shy/common/annotation/Desensitization.java#L18-L25`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| activityId | queryOrForm | java.lang.Integer | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（8 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1388`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1394`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1399`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1388`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1394`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1399`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_point_relation, xhy_sign_up_info, xhy_sign_up_user, zp_cert, zp_cert_page, zp_cert_page_content
- tablesWritten: xhy_check_record, xhy_sign_up_user

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1848 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=xhy_check_record | operation=checkRecordMapper.insertSelective(checkRecord) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L129 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L120 | via=dao-method-heuristic
- #6 | kind=write | sqlOp=DML | table=xhy_sign_up_user | operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #7 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L90 if (type == SignUpTypeEnum.TRAINING.getType()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #9 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L102 if (signUpInfo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L259 if (cert != null && Boolean.TRUE.equals(needContent)) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1387 if (activity == null || activity.getDeleted() == 1) | snippet=new ValidateException("活动异常！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1388
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1393 if (activityUser == null || activityUser.getRegistrationStatus() < 1) | snippet=new ValidateException("您未报名或审核未通过，无法签退！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1394
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1398 if (checkStatus == null || Objects.equals(checkStatus,ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_NO_C...) | snippet=new ValidateException("您未签到，无法签退！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1399
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1402 if (Objects.equals(checkStatus,ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_CHECK_OUT.getKey())) | snippet=new ValidateException("您已签退，请勿重复签退！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1403
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1409 if (startTime == null || now.before(startTime)) | snippet=new ValidateException("活动未开始，无法签退") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1410
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1849 if (activity == null) | snippet=new ValidateException("未找到活动信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1851
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signUpInfo == null,"未找到报名配置！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L82 if (signUpInfo == null) | snippet=new ValidateException("参数错误-223") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83
- #9 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ActivityUserServiceImpl | method=signOut(java.lang.Integer,java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1383

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=41 | reason=LLM 源码切片仅保留前 24/41 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_check_record ← operation=checkRecordMapper.insertSelective(checkRecord) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L129
- 表 xhy_sign_up_user ← operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 5 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxActivityUserController sig=checkOut(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxActivityUserController.java#L224-L237 incomingBranch=None
```java
 224:     /**
 225:      * 签退
 226:      *
 227:      * @param shId       商会id
 228:      * @param activityId 活动id
 229:      */
 230:     @Operation(summary="活动签退")
 231:     @PostMapping("/signOut")
 232:     public Object checkOut( @RequestParam Integer shId,
 233:                             @RequestParam Integer activityId,
 234:                             @RequestUser Long userId) {
 235:         activityUserService.signOut(shId, activityId, userId);
 236:         return ResponseUtil.ok();
 237:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=signOut(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1375-L1419 incomingBranch=None
```java
1375:     /**
1376:      * 活动签退
1377:      *
1378:      * @param shId       商会id
1379:      * @param activityId 活动id
1380:      * @param userId     用户id
1381:      */
1382:     @Override
1383:     @Transactional(rollbackFor = Exception.class)
1384:     public void signOut(Integer shId, Integer activityId, Long userId) {
1385:         XhyActivity activity = activityService.findById(activityId);
1386:         // 合法性检测
1387:         if (activity == null || activity.getDeleted() == 1) {
1388:             throw new ValidateException("活动异常！");
1389:         }
1390: 
1391:         // 报名用户合法性检测
1392:         XhySignUpUser activityUser = getActivityUserByUserId(shId, activityId, userId);
1393:         if (activityUser == null || activityUser.getRegistrationStatus() < 1) {
1394:             throw new ValidateException("您未报名或审核未通过，无法签退！");
1395:         }
1396:         // 未签到不允许签退
1397:         Integer checkStatus = activityUser.getCheckStatus();
1398:         if (checkStatus == null || Objects.equals(checkStatus, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_NO_CHECK.getKey())) {
1399:             throw new ValidateException("您未签到，无法签退！");
1400:         }
1401:         // 签退只允许一次：已签退再扫码不再新增签退记录，避免出现多次签退记录
1402:         if (Objects.equals(checkStatus, ActivityCheckStatusEnum.ACTIVITY_CHECK_STATUS_CHECK_OUT.getKey())) {
1403:             throw new ValidateException("您已签退，请勿重复签退！");
1404:         }
1405: 
1406:         // 活动未开始 无法签退
1407:         Date now = new Date();
1408:         Date startTime = activity.getActivityStartTime();
1409:         if (startTime == null || now.before(startTime)) {
1410:             throw new ValidateException("活动未开始，无法签退");
1411:         }
1412: 
1413:         // 签退
1414:         activityUser.setCheckStatus(2);
1415:         activityUser.setCheckOutTime(now);
1416:         signUpUserService.updateById(activityUser);
1417: 
1418:         signUpUserService.addCheckRecord(activityUser, 2);
1419:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1846-L1855 incomingBranch=None
```java
1846:     @Override
1847:     public XhyActivity findById(Integer activityId) {
1848:         XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
1849:         if (activity == null) {
1850:             log.error("未找到活动信息,id:{}", activityId);
1851:             throw new ValidateException("未找到活动信息！");
1852:         }
1853:         legacyMinaAssembler.enrichActivity(activity, signUpInfoService);
1854:         return activity;
1855:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=getActivityUserByUserId(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1287-L1296 incomingBranch=None
```java
1287:     @Override
1288:     public XhySignUpUser getActivityUserByUserId(Integer shId, Integer activityId, Long userId) {
1289:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
1290: 
1291:         XhySignUpUser signUpUser = signUpUserService.getEffectiveUser(shId, signUpInfo.getId(), userId);
1292:         if (signUpUser != null) {
1293:             signUpUser.setActivityId(activityId);
1294:         }
1295:         return signUpUser;
1296:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=updateById(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L124-L127 incomingBranch=None
```java
 124:     @Override
 125:     public Integer updateById(XhySignUpUser signUpUser) {
 126:         return signUpUserBasicService.updateById(signUpUser);
 127:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=addCheckRecord(com.shy.db.entity.XhySignUpUser,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L107-L110 incomingBranch=None
```java
 107:     @Override
 108:     public void addCheckRecord(XhySignUpUser signUpUser, int checkType) {
 109:         signUpCheckService.addCheckRecord(signUpUser, checkType);
 110:     }
```

### [7] role=component depth=3 class=com.shy.db.support.LegacyMinaActivitySignUpAssembler sig=enrichActivity(com.shy.db.entity.XhyActivity,com.shy.db.service.SignUpInfoService) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L28-L32 incomingBranch=None
```java
  28:     public void enrichActivity(XhyActivity activity, SignUpInfoService signUpInfoService) {
  29:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(
  30:                 activity.getId().longValue(), SignUpTypeEnum.ACTIVITY.getType());
  31:         mergeToActivity(activity, signUpInfo);
  32:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndShId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L446-L455 incomingBranch=None
```java
 446:     @Override
 447:     public XhySignUpInfo getSignUpInfoBySubjectIdAndShId(Integer shId, Long subjectId) {
 448:         ZPExample example = new ZPExample(XhySignUpInfo.class);
 449:         example.and().andEqualTo("subjectId", subjectId)
 450:                 .andEqualTo("shId", shId)
 451:                 .andEqualTo("deleted", 0);
 452:         XhySignUpInfo signUpInfo = signUpInfoMapper.selectByExampleLimitOne(example);
 453:         AssertUtils.error(signUpInfo == null, "未找到报名配置！");
 454:         return signUpInfo;
 455:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getEffectiveUser(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L134-L137 incomingBranch=None
```java
 134:     @Override
 135:     public XhySignUpUser getEffectiveUser(Integer shId, Long suId, Long userId) {
 136:         return signUpUserBasicService.getEffectiveUser(shId, suId, userId);
 137:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=updateById(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L174-L178 incomingBranch=None
```java
 174:     @Override
 175:     public Integer updateById(XhySignUpUser signUpUser) {
 176:         // 写实现下沉到 SignUpUserWriteSupport（对外签名不变）
 177:         return signUpUserWriteSupport.updateById(signUpUser);
 178:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.SignUpCheckServiceImpl sig=addCheckRecord(com.shy.db.entity.XhySignUpUser,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L120-L130 incomingBranch=None
```java
 120:     @Override
 121:     public void addCheckRecord(XhySignUpUser signUpUser, int checkType) {
 122:         XhyCheckRecord checkRecord = new XhyCheckRecord();
 123:         checkRecord.setCreateTime(new Date());
 124:         checkRecord.setUpdateTime(new Date());
 125:         checkRecord.setType(checkType);
 126:         checkRecord.setId(SequenceUtils.getLongSequence());
 127:         checkRecord.setShId(signUpUser.getShId());
 128:         checkRecord.setSignUserId(signUpUser.getId());
 129:         checkRecordMapper.insertSelective(checkRecord);
 130:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111 incomingBranch=None
```java
  73:     /**
  74:      * @param type  1 活动 2 培训  3 考试 4 展会
  75:      */
  76:     @Override
  77:     public XhySignUpInfo getSignUpInfoBySubjectIdAndType(Long subjectId, Integer type) {
  78:         ZPExample example = new ZPExample(XhySignUpInfo.class);
  79:         example.or().andEqualTo("subjectId", subjectId)
  80:                 .andEqualTo("type", type);
  81:         XhySignUpInfo signUpInfo = signUpInfoMapper.selectByExampleLimitOne(example);
  82:         if (signUpInfo == null) {
  83:             throw new ValidateException("参数错误-223");
  84:         }
  85:         signUpInfo.setAuditStatus(1);
  86:         if (type == SignUpTypeEnum.ACTIVITY.getType()) {
  87:             ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), subjectId);
  88:             signUpInfo.setActivityType(activity.getActivityType());
  89:             signUpInfo.setAuditStatus(activity.getAuditStatus());
  90:         } else if (type == SignUpTypeEnum.TRAINING.getType()){
  91:             XhyPointRelation pointRelation = userPointService.findBySubjectId(signUpInfo.getSubjectId(), UserPointEnum.ONLINE_CLASS_ROOM.getAutoType());
  92:             if (pointRelation != null) {
  93:                 signUpInfo.setPointRuleId(pointRelation.getPointRuleId());
  94:             }
  95:         } else if (type == SignUpTypeEnum.EXAM.getType()) {
  96:             XhyPointRelation pointRelation = userPointService.findBySubjectId(signUpInfo.getSubjectId(), UserPointEnum.EXAM.getAutoType());
  97:             if (pointRelation != null) {
  98:                 signUpInfo.setPointRuleId(pointRelation.getPointRuleId());
  99:             }
 100:         }
 101:         //获取证书名称
 102:         if(signUpInfo.getCertId() != null){
 103:             ZpCert cert = certService.getCertById(signUpInfo.getCertId());
 104:             signUpInfo.setCertName(cert == null ? null : cert.getCertName());
 105:         }
 106:         if(signUpInfo.getNeedCertId() != null){
 107:             ZpCert cert = certService.getCertById(signUpInfo.getNeedCertId());
 108:             signUpInfo.setNeedCertName(cert == null ? null : cert.getCertName());
 109:         }
 110:         return signUpInfo;
 111:     }
```

### [13] role=component depth=4 class=com.shy.db.support.LegacyMinaActivitySignUpAssembler sig=mergeToActivity(com.shy.db.entity.XhyActivity,com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L61-L84 incomingBranch=None
```java
  61:     public void mergeToActivity(XhyActivity activity, XhySignUpInfo signUpInfo) {
  62:         if (signUpInfo == null || signUpInfo.getId() == null) {
  63:             return;
  64:         }
  65:         activity.setSuId(signUpInfo.getId());
  66:         activity.setRegistrationBeginsTime(signUpInfo.getStartTime());
  67:         activity.setRegistrationEndTime(signUpInfo.getEndTime());
  68:         activity.setLiveAudit(signUpInfo.getLiveAudit());
  69:         activity.setNeedAudit(signUpInfo.getNeedAudit());
  70:         activity.setCanCancel(signUpInfo.getCanCancel());
  71:         activity.setFeeDesc(signUpInfo.getFeeDesc());
  72:         activity.setFeeRemark(signUpInfo.getFeeRemark());
  73:         activity.setCertId(signUpInfo.getCertId());
  74:         activity.setDivideDelayDay(signUpInfo.getDivideDelayDay());
  75:         activity.setCanMultiRegister(signUpInfo.getCanMultiRegister());
  76:         activity.setCanSelfRegister(signUpInfo.getCanSelfRegister());
  77:         activity.setCanCodeBuy(signUpInfo.getCanCodeBuy());
  78:         activity.setRegistrationNum(signUpInfo.getRegistrationLimit());
  79:         activity.setNeedSignCredit(signUpInfo.getNeedSignCredit());
  80:         activity.setOpenDiscount(signUpInfo.getOpenDiscount());
  81:         activity.setOpenOfferDiscount(signUpInfo.getOpenOfferDiscount());
  82:         activity.setMultiRegisterLimit(signUpInfo.getMultiRegisterLimit());
  83:         activity.setNeedCertId(signUpInfo.getNeedCertId());
  84:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getEffectiveUser(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L113-L121 incomingBranch=None
```java
 113:     @Override
 114:     public XhySignUpUser getEffectiveUser(Integer shId, Long suId, Long userId) {
 115:         ZPExample example = new ZPExample(XhySignUpUser.class);
 116:         example.or().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("suId", suId)
 117:                 .andEqualTo("deleted", 0).andNotIn("registrationStatus", Arrays.asList(-2, 0))
 118:                 .andGreaterThan("requestId", 0);
 119:         example.setOrderByClause("registration_time desc");
 120:         return signUpUserMapper.selectByExampleLimitOne(example);
 121:     }
```

### [15] role=component depth=4 class=com.shy.db.service.impl.SignUpUserWriteSupport sig=updateById(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L32-L39 incomingBranch=None
```java
  32:     /**
  33:      * 更新报名人资料：补 updateTime 后按主键选择性更新，返回受影响行数
  34:      * （搬自 SignUpUserBasicServiceImpl#updateById）
  35:      */
  36:     public Integer updateById(XhySignUpUser signUpUser) {
  37:         signUpUser.setUpdateTime(new Date());
  38:         return signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
  39:     }
```

### [16] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [17] role=component depth=5 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=getSignUpInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  35:     @Override
  36:     public ActivitySignUpBo getSignUpInfo(Integer shId, Long activityId) {
  37:         // 与 ActivityService.getById 等价：同为 activityMapper.selectByPrimaryKey
  38:         XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
  39:         return toBo(activity);
  40:     }
```

### [18] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getActivityType() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  51:     public Integer getActivityType() {
  52:         return activityType;
  53:     }
```

### [19] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getAuditStatus() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  55:     public Integer getAuditStatus() {
  56:         return auditStatus;
  57:     }
```

### [20] role=service depth=5 class=com.shy.db.service.impl.UserPointServiceImpl sig=findBySubjectId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584 incomingBranch=L90 if (type == SignUpTypeEnum.TRAINING.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.CertServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466 incomingBranch=L102 if (signUpInfo.getCertId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [23] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=component depth=6 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=toBo(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
