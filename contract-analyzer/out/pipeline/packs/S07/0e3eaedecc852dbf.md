# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::0e3eaedecc852dbf`
- routeId: `0e3eaedecc852dbf`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/activity_user/companyMemberNotifyList`
- resolvedPath: `/admin/activity_user/companyMemberNotifyList`
- controller: `AdminActivityUserController`
- handlerSignature: `com.shy.admin.controller.AdminActivityUserController#companyMemberNotifyList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java`
- handlerSummary: 单位会员报名通知列表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| activityId | query | java.lang.Integer | True |  |  |
| registrationStatus | query | java.lang.Integer | False | 1 |  |
| page | query | java.lang.Integer | False | 1 |  |
| limit | query | java.lang.Integer | False | 10 |  |
| jobId | query | java.lang.Integer | False |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1851`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1851`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_company, xhy_member, xhy_member_user, xhy_point_relation, xhy_sign_up_info, xhy_sign_up_user, xhy_user, zp_cert, zp_cert_page, zp_cert_page_content, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1848 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L452 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getRegisteredCompanyTimes(shId,suId) | branch=L584 if (registrationStatus == 1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L587 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1152-1164
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getCompanyMembersByCompanyIds(shId,suId,companyIds,jobId,branchId) | branch=L584 if (registrationStatus == 1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L602 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1169-1196 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=signUpUserMapper.getCompanyMembersByCompanyIds(shId,suId,companyIds,jobId,branchId) | branch=L584 if (registrationStatus == 1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L602 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1169-1196 | dynamicTags=foreach/if
- #6 | kind=read | sqlOp=SELECT | table=zp_job | operation=signUpUserMapper.getCompanyMembersByCompanyIds(shId,suId,companyIds,jobId,branchId) | branch=L584 if (registrationStatus == 1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L602 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1169-1196 | dynamicTags=foreach/if
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getRegisteredCompanyIds(shId,suId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L620 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1138-1146
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=signUpUserMapper.getUnRegisterCompanyMembers(shId,jobId,branchId,registeredCompanyIds) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L622 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1308-1335 | dynamicTags=foreach/if
- #9 | kind=read | sqlOp=SELECT | table=xhy_company | operation=signUpUserMapper.getUnRegisterCompanyMembers(shId,jobId,branchId,registeredCompanyIds) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L622 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1308-1335 | dynamicTags=foreach/if
- #10 | kind=read | sqlOp=SELECT | table=zp_job | operation=signUpUserMapper.getUnRegisterCompanyMembers(shId,jobId,branchId,registeredCompanyIds) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L622 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1308-1335 | dynamicTags=foreach/if
- #11 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #12 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #13 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #14 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #15 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #16 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #17 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #18 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #19 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81 | via=dao-method-heuristic
- #20 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L90 if (type == SignUpTypeEnum.TRAINING.getType()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #22 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L102 if (signUpInfo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #23 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L259 if (cert != null && Boolean.TRUE.equals(needContent)) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1849 if (activity == null) | snippet=new ValidateException("未找到活动信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1851
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signUpInfo == null,"未找到报名配置！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L453
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L82 if (signUpInfo == null) | snippet=new ValidateException("参数错误-223") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=34 | reason=LLM 源码切片仅保留前 24/34 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 15 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityUserController sig=companyMemberNotifyList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L121-L128 incomingBranch=None
```java
 121:     @GetMapping("companyMemberNotifyList")
 122:     @Operation(summary = "单位会员报名通知列表")
 123:     public Object companyMemberNotifyList(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam(defaultValue = "1") Integer registrationStatus,
 124:                                  @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit,
 125:                                  @RequestParam(required = false) Integer jobId) {
 126:         Map<String, Object> map = activityUserService.companyMemberNotifyList(shId, activityId, page, limit, jobId, registrationStatus);
 127:         return ResponseUtil.ok(map);
 128:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=companyMemberNotifyList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L678-L696 incomingBranch=None
```java
 678:     @Override
 679:     public Map<String, Object> companyMemberNotifyList(Integer shId, Integer activityId, Integer page, Integer limit, Integer jobId, Integer registrationStatus) {
 680:         XhyActivity activity = activityService.findById(activityId);
 681:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
 682:         // 分页由 Service 内部处理（拆分查询的集合查询必须先于 startPage 执行），调用方不能再 startPage
 683:         List<CompanyMembersBo> companyMembersBos = signUpUserService.getCompanyMembers(shId, signUpInfo.getId(), jobId, registrationStatus, activity.getBranchId(), page, limit);
 684:         List<Long> memberIds = companyMembersBos.stream().map(CompanyMembersBo::getMemberId).collect(Collectors.toList());
 685:         List<XhyUser> userList = memberUserService.getByMemberIds(memberIds);
 686:         Map<Long, List<XhyUser>> map = userList.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
 687:         companyMembersBos.forEach(e -> {
 688:             List<XhyUser> users = map.getOrDefault(e.getMemberId(), new ArrayList<>());
 689:             List<UserBo> boList = users.stream().sorted(Comparator.comparingInt(XhyUser::getUserType)).map(XhyUser::toBo).collect(Collectors.toList());
 690:             e.setUsers(boList);
 691:         });
 692:         Map<String, Object> res = new HashMap<>();
 693:         res.put("list", companyMembersBos);
 694:         res.put("total", PageInfo.of(companyMembersBos).getTotal());
 695:         return res;
 696:     }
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

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndShId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L446-L455 incomingBranch=None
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

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getCompanyMembers(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L300-L304 incomingBranch=None
```java
 300:     @Override
 301:     public List<CompanyMembersBo> getCompanyMembers(Integer shId, Long suId, Integer jobId, Integer registrationStatus, Integer branchId,
 302:                                                     Integer page, Integer limit) {
 303:         return signUpUserBasicService.getCompanyMembers(shId, suId, jobId, registrationStatus, branchId, page, limit);
 304:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L881-L884 incomingBranch=None
```java
 881:     @Override
 882:     public List<XhyUser> getByMemberIds(List<Long> memberIds) {
 883:         return getByMemberIds(memberIds, null);
 884:     }
```

### [7] role=component depth=3 class=com.shy.db.support.LegacyMinaActivitySignUpAssembler sig=enrichActivity(com.shy.db.entity.XhyActivity,com.shy.db.service.SignUpInfoService) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L28-L32 incomingBranch=None
```java
  28:     public void enrichActivity(XhyActivity activity, SignUpInfoService signUpInfoService) {
  29:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(
  30:                 activity.getId().longValue(), SignUpTypeEnum.ACTIVITY.getType());
  31:         mergeToActivity(activity, signUpInfo);
  32:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getCompanyMembers(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L581-L623 incomingBranch=None
```java
 581:     @Override
 582:     public List<CompanyMembersBo> getCompanyMembers(Integer shId, Long suId, Integer jobId, Integer registrationStatus, Integer branchId,
 583:                                                     Integer page, Integer limit) {
 584:         if (registrationStatus == 1) {
 585:             // 已报名（拆分查询）：① 按公司聚合报名/签到时间（结果集=参与单位数，不能分页）
 586:             // ② 按公司id批量取单位会员行（分页查询）→ 再回填时间
 587:             List<CompanyMembersBo> registeredTimes = signUpUserMapper.getRegisteredCompanyTimes(shId, suId);
 588:             if (CollUtil.isEmpty(registeredTimes)) {
 589:                 // 本次活动还没有任何人报名，直接返回空页（同时避免生成空的 IN 列表）
 590:                 return new ArrayList<>();
 591:             }
 592:             List<Long> companyIds = registeredTimes.stream()
 593:                     .map(CompanyMembersBo::getCompanyId)
 594:                     .filter(Objects::nonNull)
 595:                     .collect(Collectors.toList());
 596:             if (CollUtil.isEmpty(companyIds)) {
 597:                 return new ArrayList<>();
 598:             }
 599:             // 分页只作用于下面这条会员行查询：上面的集合查询必须早于 startPage 执行，
 600:             // 否则 PageHelper 的 ThreadLocal 会被集合查询先消费掉，导致分页静默错位
 601:             PageHelper.startPage(page, limit);
 602:             List<CompanyMembersBo> members = signUpUserMapper.getCompanyMembersByCompanyIds(shId, suId, companyIds, jobId, branchId);
 603:             Map<Long, CompanyMembersBo> timeMap = registeredTimes.stream()
 604:                     .filter(e -> e.getCompanyId() != null)
 605:                     .collect(Collectors.toMap(CompanyMembersBo::getCompanyId, e -> e, (a, b) -> a));
 606:             members.forEach(e -> {
 607:                 CompanyMembersBo time = timeMap.get(e.getCompanyId());
 608:                 if (time == null) {
 609:                     return;
 610:                 }
 611:                 // 同一单位多人报名时取最早时间（口径见 getRegisteredCompanyTimes 的 min 聚合）
 612:                 e.setRegistrationTime(time.getRegistrationTime());
 613:                 e.setCheckTime(time.getCheckTime());
 614:                 e.setCheckOutTime(time.getCheckOutTime());
 615:             });
 616:             return members;
 617:         }
 618:         // 未报名（拆分查询）：先取"已报名单位"集合，再以参数形式排除（NOT IN）；
 619:         // 集合查询必须早于 startPage；无 user 的单位不参与排除（没有 user 同样属于未报名）
 620:         List<Long> registeredCompanyIds = signUpUserMapper.getRegisteredCompanyIds(shId, suId);
 621:         PageHelper.startPage(page, limit);
 622:         return signUpUserMapper.getUnRegisterCompanyMembers(shId, jobId, branchId, registeredCompanyIds);
 623:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879 incomingBranch=None
```java
 863:     @Override
 864:     public List<XhyUser> getByMemberIds(List<Long> memberIds, Integer userType) {
 865:         if (memberIds.isEmpty()) {
 866:             return new ArrayList<>();
 867:         }
 868: 
 869:         if (userType == null) {
 870:             List<XhyUser> contactUsers = memberUserMapper.getContactUsersByMemberIds(memberIds, null, null, null, null);
 871:             List<XhyUser> delegateUser = memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null);
 872:             contactUsers.addAll(delegateUser);
 873:             return contactUsers.stream().sorted(Comparator.comparingInt(XhyUser::getUserType)).collect(Collectors.toList());
 874:         }
 875:         if (userType == 1) {
 876:             return memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null);
 877:         }
 878:         return memberUserMapper.getContactUsersByMemberIds(memberIds, null, null, null, null);
 879:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111 incomingBranch=None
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

### [11] role=component depth=4 class=com.shy.db.support.LegacyMinaActivitySignUpAssembler sig=mergeToActivity(com.shy.db.entity.XhyActivity,com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L61-L84 incomingBranch=None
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

### [12] role=component depth=5 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=getSignUpInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  35:     @Override
  36:     public ActivitySignUpBo getSignUpInfo(Integer shId, Long activityId) {
  37:         // 与 ActivityService.getById 等价：同为 activityMapper.selectByPrimaryKey
  38:         XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
  39:         return toBo(activity);
  40:     }
```

### [13] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getActivityType() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  51:     public Integer getActivityType() {
  52:         return activityType;
  53:     }
```

### [14] role=other depth=5 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getAuditStatus() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  55:     public Integer getAuditStatus() {
  56:         return auditStatus;
  57:     }
```

### [15] role=service depth=5 class=com.shy.db.service.impl.UserPointServiceImpl sig=findBySubjectId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584 incomingBranch=L90 if (type == SignUpTypeEnum.TRAINING.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=5 class=com.shy.db.service.impl.CertServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466 incomingBranch=L102 if (signUpInfo.getCertId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=component depth=6 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=toBo(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=6 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245 incomingBranch=L102 if (signUpInfo.getCertId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=attendSubjectType(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L152-L155 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=activityEndTime(java.util.Date) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L147-L150 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=activityStartTime(java.util.Date) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L142-L145 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=title(java.lang.String) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L137-L140 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=checkIn(java.lang.Boolean) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L132-L135 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=7 class=com.shy.db.spi.activity.ActivitySignUpBo sig=needSign(java.lang.Integer) file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L127-L130 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
