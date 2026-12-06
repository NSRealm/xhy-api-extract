# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::edf829adf48ab19a`
- routeId: `edf829adf48ab19a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/user/manage/getCompanyList`
- resolvedPath: `/admin/user/manage/getCompanyList`
- controller: `AdminUserManageController`
- handlerSignature: `com.shy.admin.controller.AdminUserManageController#getCompanyList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminUserManageController.java`
- handlerSummary: 获取单位列表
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
| keyword | query | java.lang.String | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |
| fieldValue | query | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_actor_type_ref, xhy_company, xhy_member, xhy_practitioner, xhy_user, zp_chamber_branch
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_company | operation=userMapper.getCompanyListForUserManage(shId,keyword,companyId,fieldValue) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1766 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L247-278 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=xhy_member | operation=userMapper.getCompanyListForUserManage(shId,keyword,companyId,fieldValue) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1766 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L247-278 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.getCompanyListForUserManage(shId,keyword,companyId,fieldValue) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1766 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L247-278 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.countUncertifiedUsersByCompanyIds(shId,companyIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1792 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyUserMapper.xml#L334-345 | dynamicTags=foreach
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.getCompanyPractitionerType(shId,companyIds) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L73 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L231-251 | dynamicTags=foreach
- #8 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=practitionerMapper.getCompanyPractitionerType(shId,companyIds) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L73 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L231-251 | dynamicTags=foreach
- #9 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=practitionerMapper.getCompanyPractitionerType(shId,companyIds) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L73 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L231-251 | dynamicTags=foreach
- #10 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L309 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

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
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminUserManageController sig=getCompanyList(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminUserManageController.java#L81-L87 incomingBranch=None
```java
  81:     @GetMapping("getCompanyList")
  82:     @Operation(summary = "获取单位列表")
  83:     public Object getCompanyList(@RequestShId Integer shId, String keyword, @RequestParam(defaultValue = "1") Integer page,
  84:                                  @RequestParam(defaultValue = "10") Integer size, String fieldValue) {
  85:         Map<String, Object> map = MemberUserService.getCompanyList(shId, keyword, null, page, size, fieldValue);
  86:         return ResponseUtil.ok(map);
  87:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getCompanyList(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1762-L1778 incomingBranch=None
```java
1762:     @Override
1763:     public Map<String, Object> getCompanyList(Integer shId, String keyword, Long companyId, Integer page, Integer size, String fieldValue) {
1764:         PageHelper.startPage(page, size);
1765:         keyword = StringUtils.isBlank(keyword) ? null : "%" + keyword + "%";
1766:         List<UserManageVo> companyList = userMapper.getCompanyListForUserManage(shId, keyword, companyId, fieldValue);
1767:         if (companyList == null || companyList.isEmpty()) {
1768:             return new HashMap<>();
1769:         }
1770:         buildCompanyIdentity(companyList, shId);
1771:         // 填充各单位未认证员工数量
1772:         populateUncertifiedCount(companyList, shId);
1773: 
1774:         Map<String, Object> map = new HashMap<>(2);
1775:         map.put("list", companyList);
1776:         map.put("total", (int) PageInfo.of(companyList).getTotal());
1777:         return map;
1778:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=buildCompanyIdentity(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L471-L518 incomingBranch=None
```java
 471:     @Override
 472:     public void buildCompanyIdentity(List<UserManageVo> companyList, Integer shId) {
 473:         List<Long> companyIds = companyList.stream().map(UserManageVo::getCompanyId).filter(e -> e > 0).collect(Collectors.toList());
 474:         Map<Long, List<XhyMember>> memberMap = memberQueryService.getByCompanyIds(shId, companyIds);
 475: 
 476:         List<Integer> branchIdList = companyList.stream().map(UserManageVo::getBranchId).distinct().collect(Collectors.toList());
 477:         Map<Integer, String> branchNameMap = chamberBranchService.getByIds(branchIdList);
 478: 
 479:         Map<Long, List<PractitionerInfo>> practitionerMap = practitionerQueryService.getCompanyPractitionerType(shId, companyIds);
 480: 
 481:         Map<Long, XhyUser> receptionInfoMap = userQueryService.getReceptionInfoByCompanyIds(shId, companyIds);
 482: 
 483:         companyList.forEach(e -> {
 484:             if (e.getMemberId() != null && e.getMemberId() > 0) {
 485:                 List<XhyMember> memberList = memberMap.getOrDefault(e.getCompanyId(), new ArrayList<>());
 486:                 List<UserIdentityDto> dtoList = memberList.stream().sorted(Comparator.comparingInt(XhyMember::getBranchId))
 487:                         .map(m -> {
 488:                             UserIdentityDto identityDto = new UserIdentityDto();
 489:                             identityDto.setSubjectId(m.getId());
 490:                             identityDto.setIdentityType(1);
 491:                             identityDto.setIdentity(JobNameFormatUtil.reviseJobName(m.getJobName(), 2));
 492:                             identityDto.setBranchId(m.getBranchId());
 493:                             identityDto.setBranchName(branchNameMap.get(m.getBranchId()));
 494:                             return identityDto;
 495:                         }).collect(Collectors.toList());
 496: 
 497:                 List<PractitionerInfo> practitionerInfos = practitionerMap.getOrDefault(e.getCompanyId(), new ArrayList<>());
 498:                 List<UserIdentityDto> practitionerIdentityList = practitionerInfos.stream().map(p -> {
 499:                     UserIdentityDto identityDto = new UserIdentityDto();
 500:                     identityDto.setSubjectId(p.getId());
 501:                     identityDto.setIdentityType(5);
 502:                     identityDto.setIdentity(JobNameFormatUtil.revisePractitionerTypeName(p.getTypeName()));
 503:                     return identityDto;
 504:                 }).collect(Collectors.toList());
 505:                 dtoList.addAll(practitionerIdentityList);
 506: 
 507:                 e.setIdentityList(dtoList);
 508:             } else {
 509:                 e.setIdentityList(new ArrayList<>());
 510:             }
 511: 
 512:             XhyUser receptionUser = receptionInfoMap.get(e.getCompanyId());
 513:             if (receptionUser != null) {
 514:                 e.setReceptionUserId(receptionUser.getId());
 515:                 e.setReceptionUserName(receptionUser.getUsername());
 516:             }
 517:         });
 518:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=populateUncertifiedCount(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1780-L1811 incomingBranch=None
```java
1780:     /**
1781:      * 填充各单位下未认证员工的数量
1782:      */
1783:     private void populateUncertifiedCount(List<UserManageVo> companyList, Integer shId) {
1784:         List<Long> companyIds = companyList.stream()
1785:                 .map(UserManageVo::getCompanyId)
1786:                 .filter(id -> id != null && id > 0)
1787:                 .distinct()
1788:                 .collect(Collectors.toList());
1789:         if (companyIds.isEmpty()) {
1790:             return;
1791:         }
1792:         List<Map<String, Object>> countList = userMapper.countUncertifiedUsersByCompanyIds(shId, companyIds);
1793:         if (countList == null || countList.isEmpty()) {
1794:             return;
1795:         }
1796:         Map<Long, Integer> countMap = new HashMap<>();
1797:         for (Map<String, Object> row : countList) {
1798:             Object companyIdObj = row.get("companyId");
1799:             Object cntObj = row.get("cnt");
1800:             if (companyIdObj != null && cntObj != null) {
1801:                 Long cid = Long.valueOf(companyIdObj.toString());
1802:                 Integer cnt = Integer.valueOf(cntObj.toString());
1803:                 countMap.put(cid, cnt);
1804:             }
1805:         }
1806:         for (UserManageVo vo : companyList) {
1807:             if (vo.getCompanyId() != null) {
1808:                 vo.setUncertifiedCount(countMap.getOrDefault(vo.getCompanyId(), 0));
1809:             }
1810:         }
1811:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByCompanyIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L67-L78 incomingBranch=None
```java
  67:     @Override
  68:     public Map<Long, List<XhyMember>> getByCompanyIds(Integer shId, List<Long> companyIds) {
  69:         if (companyIds == null || companyIds.isEmpty()) {
  70:             return new HashMap<>(0);
  71:         }
  72:         ZPExample example = new ZPExample(XhyMember.class);
  73:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
  74:                 .andEqualTo("isSettle", 0)
  75:                 .andIn("companyId", companyIds);
  76:         return memberMapper.selectByExample(example).stream()
  77:                 .collect(Collectors.groupingBy(XhyMember::getCompanyId));
  78:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334 incomingBranch=None
```java
 325:     @Override
 326:     public Map<Integer, String> getByIds(List<Integer> branchIds) {
 327:         if (branchIds == null || branchIds.isEmpty()) {
 328:             return new HashMap<>(0);
 329:         }
 330:         ZPExample example = new ZPExample(TkChamberBranch.class);
 331:         example.or().andIn("id", branchIds);
 332:         return chamberBranchMapper.selectByExample(example).stream()
 333:                 .collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchName));
 334:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getCompanyPractitionerType(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L68-L75 incomingBranch=None
```java
  68:     @Override
  69:     public Map<Long, List<PractitionerInfo>> getCompanyPractitionerType(Integer shId, List<Long> companyIds) {
  70:         if (companyIds == null || companyIds.isEmpty()) {
  71:             return Collections.emptyMap();
  72:         }
  73:         List<PractitionerInfo> typeList = practitionerMapper.getCompanyPractitionerType(shId, companyIds);
  74:         return typeList.stream().collect(Collectors.groupingBy(PractitionerInfo::getCompanyId));
  75:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getReceptionInfoByCompanyIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L299-L311 incomingBranch=None
```java
 299:     @Override
 300:     public Map<Long, XhyUser> getReceptionInfoByCompanyIds(Integer shId, List<Long> companyIds) {
 301:         if (CollUtil.isEmpty(companyIds)) {
 302:             return Collections.emptyMap();
 303:         }
 304:         ZPExample example = new ZPExample(XhyUser.class);
 305:         example.createCriteria().andIn("companyId", companyIds)
 306:                 .andEqualTo("deleted", 0)
 307:                 .andEqualTo("shId", shId)
 308:                 .andEqualTo("reception", true);
 309:         return userMapper.selectByExample(example).stream()
 310:                 .collect(Collectors.toMap(XhyUser::getCompanyId, e -> e, (e1, e2) -> e1));
 311:     }
```

### [9] role=other depth=3 class=com.shy.db.bo.JobNameFormatUtil sig=reviseJobName(java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/bo/JobNameFormatUtil.java#L21-L50 incomingBranch=L484 if (e.getMemberId() != null && e.getMemberId() > 0)
```java
  21:     /**
  22:      * 修正展示的会员职务名称
  23:      * @param jobName 系统会员职务名
  24:      * @param showType 展示类型 1个人展示 2 单位展示
  25:      * @return
  26:      */
  27:     public static String reviseJobName(String jobName,Integer showType) {
  28:         if (jobName == null) {
  29:             return null;
  30:         }
  31:         String suf = "单位";
  32:         if (showType == MemberTypeEnum.PERSONAL.getMemberType()) {
  33:             //个人展示去除单位后缀
  34:             return Arrays.stream(jobName.split(SPLIT)).map(job -> {
  35:                 if (job.endsWith(suf)) {
  36:                     return job.substring(0, job.length() - 2);
  37:                 }
  38:                 return job;
  39:             }).collect(Collectors.joining(SPLIT));
  40:         } else if (showType == MemberTypeEnum.COMPANY.getMemberType()) {
  41:             //单位展示，如果职务后缀不带单位为其添加 单位
  42:             return Arrays.stream(jobName.split(SPLIT)).map(job -> {
  43:                 if (!job.endsWith(suf)) {
  44:                     return job + suf;
  45:                 }
  46:                 return job;
  47:             }).collect(Collectors.joining(SPLIT));
  48:         }
  49:         return jobName;
  50:     }
```

### [10] role=other depth=3 class=com.shy.db.bo.JobNameFormatUtil sig=revisePractitionerTypeName(java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/bo/JobNameFormatUtil.java#L52-L61 incomingBranch=L484 if (e.getMemberId() != null && e.getMemberId() > 0)
```java
  52:     /**
  53:      * 格式化从业机构类型名称
  54:      * @return
  55:      */
  56:     public static String revisePractitionerTypeName(String typeName) {
  57:         if (!typeName.endsWith("机构")) {
  58:             typeName += "从业机构";
  59:         }
  60:         return typeName;
  61:     }
```
