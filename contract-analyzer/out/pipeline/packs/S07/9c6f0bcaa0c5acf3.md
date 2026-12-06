# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9c6f0bcaa0c5acf3`
- routeId: `9c6f0bcaa0c5acf3`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/activity_user/number`
- resolvedPath: `/admin/activity_user/number`
- controller: `AdminActivityUserController`
- handlerSignature: `com.shy.admin.controller.AdminActivityUserController#getNumber(java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java`
- handlerSummary: 
- handlerDoc: @return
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
| activityId | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_sign_up_info, xhy_sign_up_request, xhy_sign_up_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getRegistrationNum(shId,suId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L414 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L926-933
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getRegistrationCompanyNum(shId,suId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L419 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L934-944
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getCheckCompanyCount(shId,suId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L85 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L982-987
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.findCheckedUserNum(isMember,suId,shId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L62 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L65-78 | dynamicTags=if
- #6 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.findCheckOutUserNum(isMember,suId,shId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L70 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L79-92 | dynamicTags=if
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectCountByExample(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2267 | via=SelectCountByExampleMapper.selectCountByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getCancelUserCount(shId,suId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L424 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L205-213
- #9 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=signUpUserMapper.getCancelUserCount(shId,suId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L424 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L205-213

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signUpInfo == null,"未找到报名配置！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453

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
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityUserController sig=getNumber(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L143-L151 incomingBranch=None
```java
 143:     /**
 144:      * @return
 145:      * @desc 查看总人数
 146:      */
 147:     @GetMapping("/number")
 148:     public Object getNumber(@RequestShId Integer shId, @RequestParam Integer activityId) {
 149:         Map<String, Integer> map = activityUserService.getNum(shId, activityId);
 150:         return ResponseUtil.ok(map);
 151:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=getNum(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L807-L829 incomingBranch=None
```java
 807:     @Override
 808:     public Map<String, Integer> getNum(Integer shId, Integer activityId) {
 809:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
 810:         int registrationCount = signUpUserService.getRegistrationNum(shId, signUpInfo.getId());
 811:         int registrationCompanyCount = signUpUserService.getRegistrationCompanyNum(shId, signUpInfo.getId());
 812:         int checkCompanyCount = signUpUserService.getCheckCompanyCount(shId, signUpInfo.getId());
 813:         int checkCount = signUpUserService.getCheckCount(shId, signUpInfo.getId(), false);
 814:         int checkOutCount = signUpUserService.getCheckOutCount(shId, signUpInfo.getId(), false);
 815:         int drawCount = signUpUserService.getDrawCount(shId, signUpInfo.getId());
 816:         int cancelUserCount = signUpUserService.getCancelUserCount(shId, signUpInfo.getId());
 817: 
 818:         Map<String, Integer> map = new HashMap<>();
 819:         map.put("registrationNum", registrationCount);
 820:         map.put("registrationCompanyNum", registrationCompanyCount);
 821:         map.put("checkNum", checkCount);
 822:         // 返回增加签退人数
 823:         map.put("checkOutNum", checkOutCount);
 824:         map.put("drawCount", drawCount);
 825:         map.put("cancelUserCount", cancelUserCount);
 826:         map.put("checkCompanyCount", checkCompanyCount);
 827: 
 828:         return map;
 829:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndShId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L446-L455 incomingBranch=None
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

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getRegistrationNum(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L245-L248 incomingBranch=None
```java
 245:     @Override
 246:     public int getRegistrationNum(Integer shId, Long suId) {
 247:         return signUpUserBasicService.getRegistrationNum(shId, suId);
 248:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getRegistrationCompanyNum(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L250-L253 incomingBranch=None
```java
 250:     @Override
 251:     public int getRegistrationCompanyNum(Integer shId, Long suId) {
 252:         return signUpUserBasicService.getRegistrationCompanyNum(shId, suId);
 253:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getCheckCompanyCount(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L87-L90 incomingBranch=None
```java
  87:     @Override
  88:     public int getCheckCompanyCount(Integer shId, Long suId) {
  89:         return signUpCheckService.getCheckCompanyCount(shId, suId);
  90:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getCheckCount(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L67-L70 incomingBranch=None
```java
  67:     @Override
  68:     public int getCheckCount(Integer shId, Long suId, Boolean isMember) {
  69:         return signUpCheckService.getCheckCount(shId, suId, isMember);
  70:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getCheckOutCount(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L72-L75 incomingBranch=None
```java
  72:     @Override
  73:     public int getCheckOutCount(Integer shId, Long suId, Boolean isMember) {
  74:         return signUpCheckService.getCheckOutCount(shId, suId, isMember);
  75:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getDrawCount(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L634-L637 incomingBranch=None
```java
 634:     @Override
 635:     public int getDrawCount(Integer shId, Long suId) {
 636:         return signUpRegistrationService.getDrawCount(shId, suId);
 637:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getCancelUserCount(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L255-L258 incomingBranch=None
```java
 255:     @Override
 256:     public int getCancelUserCount(Integer shId, Long suId) {
 257:         return signUpUserBasicService.getCancelUserCount(shId, suId);
 258:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getRegistrationNum(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L412-L415 incomingBranch=None
```java
 412:     @Override
 413:     public int getRegistrationNum(Integer shId, Long suId) {
 414:         return signUpUserMapper.getRegistrationNum(shId, suId);
 415:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getRegistrationCompanyNum(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L417-L420 incomingBranch=None
```java
 417:     @Override
 418:     public int getRegistrationCompanyNum(Integer shId, Long suId) {
 419:         return signUpUserMapper.getRegistrationCompanyNum(shId, suId);
 420:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.SignUpCheckServiceImpl sig=getCheckCompanyCount(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L83-L86 incomingBranch=None
```java
  83:     @Override
  84:     public int getCheckCompanyCount(Integer shId, Long suId) {
  85:         return signUpUserMapper.getCheckCompanyCount(shId, suId);
  86:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.SignUpCheckServiceImpl sig=getCheckCount(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L60-L63 incomingBranch=None
```java
  60:     @Override
  61:     public int getCheckCount(Integer shId, Long suId, Boolean isMember) {
  62:         return signUpUserMapper.findCheckedUserNum(isMember, suId, shId);
  63:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.SignUpCheckServiceImpl sig=getCheckOutCount(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L65-L71 incomingBranch=None
```java
  65:     /**
  66:      * 查询主体 签退人数
  67:      */
  68:     @Override
  69:     public int getCheckOutCount(Integer shId, Long suId, Boolean isMember) {
  70:         return signUpUserMapper.findCheckOutUserNum(isMember, suId, shId);
  71:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=getDrawCount(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2261-L2268 incomingBranch=None
```java
2261:     @Override
2262:     public int getDrawCount(Integer shId, Long suId) {
2263:         ZPExample example = new ZPExample(XhySignUpUser.class);
2264:         example.or().andEqualTo("shId", shId).andEqualTo("suId", suId)
2265:                 .andEqualTo("deleted", 0).andGreaterThanOrEqualTo("registrationStatus", 1)
2266:                 .andGreaterThan("drawNo", 0);
2267:         return signUpUserMapper.selectCountByExample(example);
2268:     }
```

### [17] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getCancelUserCount(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L422-L425 incomingBranch=None
```java
 422:     @Override
 423:     public int getCancelUserCount(Integer shId, Long suId) {
 424:         return signUpUserMapper.getCancelUserCount(shId, suId);
 425:     }
```
