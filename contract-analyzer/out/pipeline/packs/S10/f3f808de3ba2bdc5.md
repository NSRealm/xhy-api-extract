# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::f3f808de3ba2bdc5`
- routeId: `f3f808de3ba2bdc5`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/admin/signUp/getGroupByIdCard`
- resolvedPath: `/admin/signUp/getGroupByIdCard`
- controller: `AdminSignUpController`
- handlerSignature: `com.shy.admin.controller.AdminSignUpController#getGroupByIdCard(java.lang.Integer,java.lang.String,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java`
- handlerSummary: 根据身份证获取赛事组别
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
| idCard | query | java.lang.String | True |  |  |
| suId | query | java.lang.Long | True |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L72`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L616`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L628`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L72`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L616`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L628`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_sign_up_group, xhy_sign_up_info
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(signUpInfo.getSubjectId()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L610 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_group | operation=groupMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L626 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L70 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L71 if (signUpInfo == null) | snippet=new ValidateException("报名信息不存在！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L72
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L615 if (!validCard) | snippet=new ValidateException("身份证号码不合法！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L616
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L627 if (group == null) | snippet=new ValidateException("未找到对应的组别！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L628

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

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSignUpController sig=getGroupByIdCard(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L393-L399 incomingBranch=None
```java
 393:     @GetMapping("getGroupByIdCard")
 394:     @Operation(summary = "根据身份证获取赛事组别")
 395:     public Object getGroupByIdCard(@RequestShId Integer shId, @RequestParam String idCard, @RequestParam Long suId) {
 396:         signUpTenantGuard.requireSignUpInfo(suId, shId);
 397:         List<Long> group = activityService.getGroupByIdCard(idCard, suId);
 398:         return ResponseUtil.ok(group);
 399:     }
```

### [2] role=service depth=1 class=com.shy.db.service.support.SignUpTenantGuard sig=requireSignUpInfo(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L66-L74 incomingBranch=None
```java
  66:     /**
  67:      * 取当前租户的报名配置（suId），不存在直接报业务异常。
  68:      */
  69:     public void requireSignUpInfo(Long suId, Integer shId) {
  70:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoByIdAndShId(suId, shId);
  71:         if (signUpInfo == null) {
  72:             throw new ValidateException("报名信息不存在！");
  73:         }
  74:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.ActivityServiceImpl sig=getGroupByIdCard(java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L604-L631 incomingBranch=None
```java
 604:     @Override
 605:     public List<Long> getGroupByIdCard(String idCard, Long suId) {
 606:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
 607:         if (signUpInfo.getType() != 1) {
 608:             return Collections.singletonList(0L);
 609:         }
 610:         XhyActivity activity = activityMapper.selectByPrimaryKey(signUpInfo.getSubjectId());
 611:         if (!ActivityTypeEnum.hasGroups().contains(activity.getActivityType())) {
 612:             return Collections.singletonList(0L);
 613:         }
 614:         boolean validCard = IdcardUtil.isValidCard(idCard);
 615:         if (!validCard) {
 616:             throw new ValidateException("身份证号码不合法！");
 617:         }
 618:         Date birthDate = IdcardUtil.getBirthDate(idCard);
 619:         int gender = IdcardUtil.getGenderByIdCard(idCard);
 620:         ZPExample example = new ZPExample(XhySignUpGroup.class);
 621:         example.or().andEqualTo("suId", suId)
 622:                 .andIn("gender", Arrays.asList(gender == 1 ? 1 : 2, 0))
 623:                 .andLessThanOrEqualTo("startBirthday", birthDate)
 624:                 .andGreaterThanOrEqualTo("endBirthday", birthDate)
 625:                 .andEqualTo("deleted", 0);
 626:         List<XhySignUpGroup> group = groupMapper.selectByExample(example);
 627:         if (group == null) {
 628:             throw new ValidateException("未找到对应的组别！");
 629:         }
 630:         return group.stream().map(XhySignUpGroup::getId).collect(Collectors.toList());
 631:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoByIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L64-L71 incomingBranch=None
```java
  64:     @Override
  65:     public XhySignUpInfo getSignUpInfoByIdAndShId(Long id, Integer shId) {
  66:         if (id == null || shId == null) {
  67:             return null;
  68:         }
  69:         // 按 id + sh_id 查询，避免只凭 suId 读到其他协会的报名配置
  70:         return signUpInfoMapper.selectByPrimaryKeyWithTenant(id, shId);
  71:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```
