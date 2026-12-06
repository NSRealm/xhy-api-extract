# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e1db244c105edaca`
- routeId: `e1db244c105edaca`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/member_guide/batchCreateMemberGuide`
- resolvedPath: `/admin/member_guide/batchCreateMemberGuide`
- controller: `AdminMemberGuideController`
- handlerSignature: `com.shy.admin.controller.AdminMemberGuideController#batchCreateMemberGuide(java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java`
- handlerSummary: 批量生成会员风采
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
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| branchId | queryOrForm | java.lang.Integer | False | 0 |  |
| jobId | queryOrForm | java.lang.Integer | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L418`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L421`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L418`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L421`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_member, xhy_user, zp_job, zp_member_guide
- tablesWritten: zp_member_guide

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_guide | operation=memberGuideMapper.getWithBranchV2(shId,null,branchId,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L367 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L145-194 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberGuideMapper.getWithBranchV2(shId,null,branchId,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L367 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L145-194 | dynamicTags=foreach/if
- #3 | kind=read | sqlOp=SELECT | table=xhy_company | operation=memberGuideMapper.getWithBranchV2(shId,null,branchId,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L367 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L145-194 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberGuideMapper.getWithBranchV2(shId,null,branchId,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L367 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L145-194 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getByShIdAnBranchId(shId,branchId,jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L190 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L908-933 | dynamicTags=if
- #6 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberMapper.getByShIdAnBranchId(shId,branchId,jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L190 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L908-933 | dynamicTags=if
- #7 | kind=read | sqlOp=SELECT | table=xhy_company | operation=memberMapper.getByShIdAnBranchId(shId,branchId,jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L190 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L908-933 | dynamicTags=if
- #8 | kind=write | sqlOp=UPDATE | table=zp_member_guide | operation=memberGuideMapper.updateSort(shId,maxSortByJobId,list.size(),branchId) | branch=L450 if (!list.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L452 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L79-86
- #9 | kind=write | sqlOp=DML | table=zp_member_guide | operation=memberGuideMapper.batchInsertSelective(list) | branch=L450 if (!list.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L453 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=zp_member_guide | operation=memberGuideMapper.getMaxSortByJob(shId,job.getSortOrder(),branchId) | branch=L391 if (memberList != null && !memberList.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L201 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L115-129
- #11 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberGuideMapper.getMaxSortByJob(shId,job.getSortOrder(),branchId) | branch=L391 if (memberList != null && !memberList.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L201 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L115-129
- #12 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberGuideMapper.getMaxSortByJob(shId,job.getSortOrder(),branchId) | branch=L391 if (memberList != null && !memberList.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L201 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L115-129
- #13 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByPrimaryKey(jobId) | branch=L391 if (memberList != null && !memberList.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L417 if (xhyMember.getMemberType() == 1 && user == null) | snippet=new ValidateException("个人会员信息有误，请检查是否每个会员都有人员信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L418
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L420 if (xhyMember.getMemberType() == 2 && company == null) | snippet=new ValidateException("单位会员信息有误，请检查是否每个会员都有单位信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L421

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberGuideServiceImpl | method=batchCreateMemberGuide(java.lang.Integer,java.lang.Integer,java.lang.Integer) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L364

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=batchDel | snippet=redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + shId) | branch=L391 if (memberList != null && !memberList.isEmpty()) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L455
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=execute | snippet=redisTemplate.execute((RedisCallback<Void>)connection -> { ScanOptions options=ScanOptions.scanOptions().match(prefix + "*").count(1000).bui... | branch=L391 if (memberList != null && !memberList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112
- ev#3 owner=org.springframework.data.redis.connection.RedisKeyCommands | method=scan | snippet=connection.scan(options) | branch=L391 if (memberList != null && !memberList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(keys) | branch=L124 if (!keys.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L391 if (memberList != null && !memberList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L391 if (memberList != null && !memberList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_member_guide ← operation=memberGuideMapper.updateSort(shId,maxSortByJobId,list.size(),branchId) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L452；branch=L450 if (!list.isEmpty())
- 表 zp_member_guide ← operation=memberGuideMapper.batchInsertSelective(list) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L453；branch=L450 if (!list.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 6 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberGuideController sig=batchCreateMemberGuide(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberGuideController.java#L131-L136 incomingBranch=None
```java
 131:     @PostMapping("batchCreateMemberGuide")
 132:     @Operation(summary = "批量生成会员风采")
 133:     public Object batchCreateMemberGuide(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId, Integer jobId) {
 134:         memberGuideService.batchCreateMemberGuide(shId, branchId, jobId);
 135:         return ResponseUtil.ok();
 136:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberGuideServiceImpl sig=batchCreateMemberGuide(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L363-L401 incomingBranch=None
```java
 363:     @Override
 364:     @Transactional(rollbackFor = Exception.class)
 365:     public void batchCreateMemberGuide(Integer shId, Integer branchId, Integer jobId) {
 366:         List<XhyMember> xhyMembers = memberQueryService.getByShIdAndBranchId(shId, branchId, jobId);
 367:         List<WxMemberGuide> exists = memberGuideMapper.getWithBranchV2(shId, null, branchId, null, null);
 368: 
 369:         //校验是否都有风采
 370:         List<Long> existMemberIds = exists.stream().filter(Objects::nonNull).map(WxMemberGuide::getMemberId)
 371:                 .filter(e -> e != null && e > 0).collect(Collectors.toList());
 372:         xhyMembers.removeIf(e -> existMemberIds.contains(e.getId()));
 373: 
 374:         if (xhyMembers.isEmpty()) {
 375:             return;
 376:         }
 377:         List<Long> companyIds = xhyMembers.stream().map(XhyMember::getCompanyId)
 378:                 .filter(Objects::nonNull).distinct().collect(Collectors.toList());
 379:         List<Long> userIds = xhyMembers.stream().map(XhyMember::getUserId).filter(Objects::nonNull).collect(Collectors.toList());
 380: 
 381:         List<XhyUser> xhyUsers = userService.getListByIds(userIds);
 382:         Map<Long, XhyUser> userMap = xhyUsers.stream().filter(Objects::nonNull).collect(Collectors.toMap(XhyUser::getId, e -> e));
 383:         List<XhyCompany> companyList = companyService.findByIds(companyIds);
 384:         Map<Long, XhyCompany> companyMap = companyList.stream().filter(Objects::nonNull).collect(Collectors.toMap(XhyCompany::getId, e -> e));
 385: 
 386:         Map<Integer, List<XhyMember>> memberMapByJobId = xhyMembers.stream().filter(e -> e != null && e.getJobId() != null)
 387:                 .collect(Collectors.groupingBy(XhyMember::getJobId));
 388: 
 389:         if (jobId != null) {
 390:             List<XhyMember> memberList = memberMapByJobId.get(jobId);
 391:             if (memberList != null && !memberList.isEmpty()) {
 392:                 insertMemberGuide(shId, branchId, userMap, companyMap, jobId, memberList);
 393:             }
 394:         } else {
 395:             memberMapByJobId.forEach((job, members) -> {
 396:                 if (members != null && !members.isEmpty()) {
 397:                     insertMemberGuide(shId, branchId, userMap, companyMap, job, members);
 398:                 }
 399:             });
 400:         }
 401:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByShIdAndBranchId(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L188-L191 incomingBranch=None
```java
 188:     @Override
 189:     public List<XhyMember> getByShIdAndBranchId(Integer shId, Integer branchId, Integer jobId) {
 190:         return memberMapper.getByShIdAnBranchId(shId, branchId, jobId);
 191:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getListByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L128-L131 incomingBranch=None
```java
 128:     @Override
 129:     public List<XhyUser> getListByIds(List<Long> userIds) {
 130:         return userQueryService.getListByIds(userIds);
 131:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.CompanyServiceImpl sig=findByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L33-L36 incomingBranch=None
```java
  33:     @Override
  34:     public List<XhyCompany> findByIds(List<Long> companyIds) {
  35:         return companyQueryService.findByIdsWithContent(companyIds);
  36:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.MemberGuideServiceImpl sig=insertMemberGuide(java.lang.Integer,java.lang.Integer,java.util.Map,java.util.Map,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L403-L456 incomingBranch=L391 if (memberList != null && !memberList.isEmpty())
```java
 403:     private void insertMemberGuide(Integer shId, Integer branchId, Map<Long, XhyUser> userMap, Map<Long, XhyCompany> companyMap,
 404:                                    Integer jobId, List<XhyMember> members) {
 405:         List<TkMemberGuide> list = new ArrayList<>();
 406:         int maxSortByJobId = getMaxSortByJobId(shId, jobId, branchId);
 407:         AtomicInteger sort = new AtomicInteger(maxSortByJobId);
 408:         for (XhyMember xhyMember : members) {
 409:             Long memberId = xhyMember.getId();
 410:             Long userId = xhyMember.getUserId();
 411:             XhyUser user = userMap.get(userId);
 412:             TkMemberGuide memberGuide = new TkMemberGuide();
 413:             Long companyId = xhyMember.getCompanyId();
 414: 
 415:             XhyCompany company = companyMap.get(companyId);
 416: 
 417:             if (xhyMember.getMemberType() == 1 && user == null) {
 418:                 throw new ValidateException("个人会员信息有误，请检查是否每个会员都有人员信息");
 419:             }
 420:             if (xhyMember.getMemberType() == 2 && company == null) {
 421:                 throw new ValidateException("单位会员信息有误，请检查是否每个会员都有单位信息");
 422:             }
 423: 
 424:             if (company != null) {
 425:                 BeanUtils.copyProperties(company, memberGuide);
 426:             }
 427:             if (user != null) {
 428:                 BeanUtils.copyProperties(user, memberGuide);
 429:             }
 430:             BeanUtils.copyProperties(xhyMember, memberGuide);
 431: 
 432:             int showType = xhyMember.getShowType() == null ? 1 : xhyMember.getShowType();
 433:             memberGuide.setThumbImg(xhyMember.getMemberType() == 1 ? (user == null ? "" : user.getIdPhoto()) :
 434:                     showType == 1 ? (user == null ? "" : user.getIdPhoto()) :
 435:                             (company == null ? "" : company.getLogoPic()));
 436:             memberGuide.setSortOrder(sort.incrementAndGet());
 437:             memberGuide.setId(null);
 438:             memberGuide.setMemberId(memberId);
 439:             //自动生成的会员风采属于标准模板
 440:             memberGuide.setContentStyle(3);
 441:             memberGuide.setPublishStatus(0);
 442:             Date now = new Date();
 443:             memberGuide.setCreateTime(now);
 444:             memberGuide.setUpdateTime(now);
 445:             memberGuide.setPublishTime(now);
 446:             memberGuide.setBranchId(branchId);
 447:             memberGuide.setDeleted(0);
 448:             list.add(memberGuide);
 449:         }
 450:         if (!list.isEmpty()) {
 451:             //维护排序号
 452:             memberGuideMapper.updateSort(shId, maxSortByJobId, list.size(), branchId);
 453:             memberGuideMapper.batchInsertSelective(list);
 454:         }
 455:         redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + shId);
 456:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getListByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L85-L95 incomingBranch=None
```java
  85:     @Override
  86:     public List<XhyUser> getListByIds(List<Long> userIds) {
  87:         if (CollUtil.isEmpty(userIds)) {
  88:             return new ArrayList<>(0);
  89:         }
  90:         return BatchExecutor.batch(log, userIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
  91:             ZPExample example = new ZPExample(XhyUser.class);
  92:             example.or().andIn("id", batch);
  93:             return userMapper.selectByExample(example);
  94:         });
  95:     }
```

### [8] role=service depth=3 class=com.shy.db.service.CompanyQueryService sig=findByIdsWithContent(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L26-L26 incomingBranch=None
```java
  26:     List<XhyCompany> findByIdsWithContent(List<Long> companyIds);
```

### [9] role=service depth=3 class=com.shy.db.service.impl.MemberGuideServiceImpl sig=getMaxSortByJobId(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L199-L202 incomingBranch=L391 if (memberList != null && !memberList.isEmpty())
```java
 199:     private int getMaxSortByJobId(Integer shId, Integer jobId, Integer branchId) {
 200:         TKJob job = jobService.findById(jobId);
 201:         return memberGuideMapper.getMaxSortByJob(shId, job.getSortOrder(), branchId);
 202:     }
```

### [10] role=other depth=3 class=com.shy.common.util.RedisUtil sig=batchDel(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130 incomingBranch=L391 if (memberList != null && !memberList.isEmpty())
```java
 106:     /**
 107:      * 根据通配符删除key,key自动追加通配符*
 108:      */
 109:     public void batchDel(String prefix) {
 110:         try {
 111:             Set<String> keys = new HashSet<>();
 112:             redisTemplate.execute((RedisCallback<Void>) connection -> {
 113:                 ScanOptions options = ScanOptions.scanOptions()
 114:                         .match(prefix + "*")
 115:                         .count(1000)
 116:                         .build();
 117:                 try (Cursor<byte[]> cursor = connection.scan(options)) {
 118:                     while (cursor.hasNext()) {
 119:                         keys.add(new String(cursor.next()));
 120:                     }
 121:                 }
 122:                 return null;
 123:             });
 124:             if (!keys.isEmpty()) {
 125:                 redisTemplate.delete(keys);
 126:             }
 127:         } finally {
 128:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 129:         }
 130:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.JobServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L273-L276 incomingBranch=L391 if (memberList != null && !memberList.isEmpty())
```java
 273:     @Override
 274:     public TKJob findById(Integer jobId) {
 275:         return jobMapper.selectByPrimaryKey(jobId);
 276:     }
```
