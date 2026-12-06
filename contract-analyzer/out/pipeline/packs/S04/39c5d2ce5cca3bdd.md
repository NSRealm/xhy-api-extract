# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::39c5d2ce5cca3bdd`
- routeId: `39c5d2ce5cca3bdd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/mms/user/personalMembers`
- resolvedPath: `/mms/user/personalMembers`
- controller: `MmsUserController`
- handlerSignature: `com.shy.mms.controller.MmsUserController#personalMembers(java.lang.Long,java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java`
- handlerSummary: 某个单位的个人会员列表
- handlerDoc: 个人会员列表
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
| companyId | query | java.lang.Long | True |  |  |
| shId | query | java.lang.Integer | True |  |  |
| keyword | query | java.lang.String | False |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2106`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2114`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_member_offer, xhy_user, zp_chamber, zp_chamber_branch, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByPrimaryKey(memberId) | branch=L2103 else !(!principal.isMember()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L116 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberMapper.getPersonalMembersByCompanyId(shId,companyId,keyword) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L428 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1616-1644 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getPersonalMembersByCompanyId(shId,companyId,keyword) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L428 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1616-1644 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.getPersonalMembersByCompanyId(shId,companyId,keyword) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L428 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1616-1644 | dynamicTags=if
- #6 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberMapper.getMemberOffersByMemberIds(shId,memberIds) | branch=L98 if (CollUtil.isNotEmpty(staffVoList)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614 | dynamicTags=foreach
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberMapper.getMemberOffersByMemberIds(shId,memberIds) | branch=L98 if (CollUtil.isNotEmpty(staffVoList)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614 | dynamicTags=foreach
- #8 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.getMemberOffersByMemberIds(shId,memberIds) | branch=L98 if (CollUtil.isNotEmpty(staffVoList)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614 | dynamicTags=foreach
- #9 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L357 if (needChamberName) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L98 if (CollUtil.isNotEmpty(staffVoList)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L2105 if (company == null) | snippet=new BizException("登录信息错误，未找到单位信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2106
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L2108 if (targetUserId != null && Objects.equals(targetUserId,company.getAdminId())) | snippet=new BizException("非单位管理员，无操作权限") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2109
- #3 | type=com.shy.common.exception.NeedLoginException | via=throw | status=200 | branch=L2113 if (member == null) | snippet=new NeedLoginException() | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2114
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L2118 if (company == null) | snippet=new BizException("未找到单位信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2119
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L2125 if (user == null) | snippet=new BizException("未找到员工信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2126
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L2128 if (!Objects.equals(user.getCompanyId(),company.getId())) | snippet=new BizException("无删除权限") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2129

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
- 本接口共 6 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsUserController sig=personalMembers(java.lang.Long,java.lang.Integer,java.lang.String,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L259-L270 incomingBranch=None
```java
 259:     /**
 260:      * 个人会员列表
 261:      */
 262:     @GetMapping("user/personalMembers")
 263:     @Operation(summary = "某个单位的个人会员列表")
 264:     public Object personalMembers(@RequestParam Long companyId, @RequestParam Integer shId,
 265:                             String keyword, @LoginInfo XhyPrincipal principal,
 266:                             @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
 267:         memberUserService.checkCompanyEmployeeOperateAuth(principal, null, true);
 268:         Map<String, Object> personalMembers = memberService.personalMembers(shId, companyId, keyword, page, size);
 269:         return ResponseUtil.ok(personalMembers);
 270:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberUserServiceImpl sig=checkCompanyEmployeeOperateAuth(com.shy.common.auth.entity.XhyPrincipal,java.lang.Long,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L2098-L2132 incomingBranch=None
```java
2098:     @Override
2099:     public XhyCompany checkCompanyEmployeeOperateAuth(XhyPrincipal principal, Long targetUserId, boolean allowCreate) {
2100:         XhyCompany company;
2101:         if (principal.getPrincipalType() == PrincipalType.COMPANY.getType()) {
2102:             company = companyQueryService.findById(principal.getId());
2103:         } else if (!principal.isMember()) {
2104:             company = companyQueryService.findById(principal.getCompanyId());
2105:             if (company == null) {
2106:                 throw new BizException("登录信息错误，未找到单位信息");
2107:             }
2108:             if (targetUserId != null && Objects.equals(targetUserId, company.getAdminId())) {
2109:                 throw new BizException("非单位管理员，无操作权限");
2110:             }
2111:         } else {
2112:             XhyMember member = memberQueryService.getById(principal.getMemberId());
2113:             if (member == null) {
2114:                 throw new NeedLoginException();
2115:             }
2116:             company = companyQueryService.findById(member.getCompanyId());
2117:         }
2118:         if (company == null) {
2119:             throw new BizException("未找到单位信息");
2120:         }
2121:         if (allowCreate) {
2122:             return company;
2123:         }
2124:         XhyUser user = userQueryService.getById(targetUserId);
2125:         if (user == null) {
2126:             throw new BizException("未找到员工信息");
2127:         }
2128:         if (!Objects.equals(user.getCompanyId(), company.getId())) {
2129:             throw new BizException("无删除权限");
2130:         }
2131:         return company;
2132:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.MemberServiceImpl sig=personalMembers(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L1109-L1112 incomingBranch=None
```java
1109:     @Override
1110:     public Map<String, Object> personalMembers(Integer shId, Long companyId, String keyword, Integer page, Integer size) {
1111:         return memberStaffService.personalMembers(shId, companyId, keyword, page, size);
1112:     }
```

### [4] role=service depth=2 class=com.shy.db.service.CompanyQueryService sig=findById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L17-L17 incomingBranch=L2101 if (principal.getPrincipalType() == PrincipalType.COMPANY.getType())
```java
  17:     XhyCompany findById(Long companyId);
```

### [5] role=service depth=2 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L114-L117 incomingBranch=L2103 else !(!principal.isMember())
```java
 114:     @Override
 115:     public XhyMember getById(Long memberId) {
 116:         return memberMapper.selectByPrimaryKey(memberId);
 117:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.MemberStaffServiceImpl sig=personalMembers(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStaffServiceImpl.java#L94-L108 incomingBranch=None
```java
  94:     @Override
  95:     public Map<String, Object> personalMembers(Integer shId, Long companyId, String keyword, Integer page, Integer size) {
  96:         PageHelper.startPage(page, size);
  97:         List<StaffVo> staffVoList = memberQueryService.getPersonalMembersByCompanyId(shId, companyId, keyword);
  98:         if (CollUtil.isNotEmpty(staffVoList)) {
  99:             // 任职信息按当前页会员 ID 批量补齐，避免列表渲染时循环查库。
 100:             List<Long> memberIds = staffVoList.stream().map(StaffVo::getMemberId).filter(Objects::nonNull).collect(Collectors.toList());
 101:             Map<Long, List<MemberListItem>> offerMap = getOfferByLinkIds(shId, memberIds);
 102:             staffVoList.forEach(e -> e.setOffers(offerMap.getOrDefault(e.getMemberId(), Collections.emptyList())));
 103:         }
 104:         Map<String, Object> map = new HashMap<>();
 105:         map.put("list", staffVoList);
 106:         map.put("total", ((int) PageInfo.of(staffVoList).getTotal()));
 107:         return map;
 108:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getPersonalMembersByCompanyId(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L426-L429 incomingBranch=None
```java
 426:     @Override
 427:     public List<StaffVo> getPersonalMembersByCompanyId(Integer shId, Long companyId, String keyword) {
 428:         return memberMapper.getPersonalMembersByCompanyId(shId, companyId, keyword);
 429:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.MemberStaffServiceImpl sig=getOfferByLinkIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberStaffServiceImpl.java#L146-L152 incomingBranch=L98 if (CollUtil.isNotEmpty(staffVoList))
```java
 146:     @Override
 147:     public Map<Long, List<MemberListItem>> getOfferByLinkIds(Integer shId, List<Long> memberIds) {
 148:         List<MemberListItem> offerInfos = memberQueryService.getMemberOffersByMemberIds(shId, memberIds);
 149:         JobNameFormatUtil.fillOfferInfoWithBranch(offerInfos, memberBranchQueryService.getBranchMap(shId, true));
 150:         return offerInfos.stream()
 151:                 .collect(Collectors.groupingBy(MemberListItem::getLinkId));
 152:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getMemberOffersByMemberIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L299-L305 incomingBranch=L98 if (CollUtil.isNotEmpty(staffVoList))
```java
 299:     @Override
 300:     public List<MemberListItem> getMemberOffersByMemberIds(Integer shId, List<Long> memberIds) {
 301:         if (CollUtil.isEmpty(memberIds)) {
 302:             return Collections.emptyList();
 303:         }
 304:         return memberMapper.getMemberOffersByMemberIds(shId, memberIds);
 305:     }
```

### [11] role=other depth=4 class=com.shy.db.bo.JobNameFormatUtil sig=fillOfferInfoWithBranch(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/bo/JobNameFormatUtil.java#L63-L82 incomingBranch=L98 if (CollUtil.isNotEmpty(staffVoList))
```java
  63:     /**
  64:      * 任职展示名与个人列表身份列一致：分支名（总会为协会简称）+ 职务名
  65:      *
  66:      * @param offerInfos    任职列表，offerInfo 为职务名，branchId 为任职机构
  67:      * @param branchNameMap getBranchMap(shId, true) 结果
  68:      */
  69:     public static void fillOfferInfoWithBranch(List<MemberListItem> offerInfos, Map<Integer, String> branchNameMap) {
  70:         if (offerInfos == null || offerInfos.isEmpty() || branchNameMap == null) {
  71:             return;
  72:         }
  73:         for (MemberListItem item : offerInfos) {
  74:             String jobName = item.getOfferInfo();
  75:             if (StringUtils.isBlank(jobName)) {
  76:                 continue;
  77:             }
  78:             String branchName = branchNameMap.get(item.getBranchId());
  79:             // 与个人列表 buildPersonalIdentity 一致：branchName + jobName
  80:             item.setOfferInfo(branchName + jobName);
  81:         }
  82:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.MemberBranchQueryServiceImpl sig=getBranchMap(java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberBranchQueryServiceImpl.java#L16-L19 incomingBranch=L98 if (CollUtil.isNotEmpty(staffVoList))
```java
  16:     @Override
  17:     public Map<Integer, String> getBranchMap(Integer shId, boolean needChamberName) {
  18:         return chamberBranchService.getBranchMap(shId, needChamberName);
  19:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getBranchMap(java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L351-L366 incomingBranch=L98 if (CollUtil.isNotEmpty(staffVoList))
```java
 351:     @Override
 352:     public Map<Integer, String> getBranchMap(Integer shId, boolean needChamberName) {
 353:         List<TkChamberBranch> chamberBranches = getChamberBranches(shId, null, null);
 354:         Map<Integer, String> map = chamberBranches
 355:                 .stream()
 356:                 .collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchName));
 357:         if (needChamberName) {
 358:             TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
 359:             String chamberName = StringUtils.isNotBlank(chamber.getShortName())
 360:                     ? chamber.getShortName() : chamber.getName();
 361:             map.put(0, chamberName);
 362:         } else {
 363:             map.put(0, "");
 364:         }
 365:         return map;
 366:     }
```

### [14] role=service depth=6 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L187-L190 incomingBranch=L98 if (CollUtil.isNotEmpty(staffVoList))
```java
 187:     @Override
 188:     public List<TkChamberBranch> getChamberBranches(Integer shId, Integer branchType, String branchName) {
 189:         return getChamberBranches(shId, branchType, branchName, null);
 190:     }
```

### [15] role=service depth=7 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L143-L145 incomingBranch=L98 if (CollUtil.isNotEmpty(staffVoList))
```java
 143:     private List<TkChamberBranch> getChamberBranches(Integer shId, Integer branchType, String branchName, Integer tagId) {
 144:         return queryChamberBranches(shId, branchType, branchName, tagId, false);
 145:     }
```

### [16] role=service depth=8 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=queryChamberBranches(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L151-L170 incomingBranch=L98 if (CollUtil.isNotEmpty(staffVoList))
```java
 151:     private List<TkChamberBranch> queryChamberBranches(Integer shId, Integer branchType, String branchName, Integer tagId, boolean onlineOnly) {
 152:         ZPExample example = new ZPExample(TkChamberBranch.class);
 153:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 154:                 .andEqualTo("deleted", 0).andNotEqualTo("branchType", 3);
 155:         if (onlineOnly) {
 156:             criteria.andCondition(UPLINE_ONLINE_CONDITION);
 157:         }
 158:         if (branchType != null) {
 159:             criteria.andEqualTo("branchType", branchType);
 160:         }
 161:         if (branchName != null) {
 162:             criteria.andLike("branchName", "%" + branchName + "%");
 163:         }
 164:         if (tagId != null) {
 165:             criteria.andEqualTo("tagId", tagId);
 166:         }
 167:         example.setOrderByClause("branch_type,sort_order");
 168: 
 169:         return chamberBranchMapper.selectByExample(example);
 170:     }
```
