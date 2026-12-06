# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bd1e1eae3bdde33d`
- routeId: `bd1e1eae3bdde33d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/voucher/getAvailableVouchers`
- resolvedPath: `/mina/wx/voucher/getAvailableVouchers`
- controller: `WxVoucherController`
- handlerSignature: `com.shy.wx.controller.WxVoucherController#getAvailableVouchers(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean,java.lang.Long,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxVoucherController.java`
- handlerSummary: 查询可用代金券列表
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| ownerType | query | java.lang.Integer | True |  |  |
| ownerId | query | java.lang.Long | True |  |  |
| type | query | java.lang.Integer | False |  |  |
| subjectId | query | java.lang.Long | False |  |  |
| registerCompanyId | query | java.lang.Long | False |  |  |
| includeOwnedCompany | query | java.lang.Boolean | False |  |  |
| holdSignUserId | query | java.lang.Long | False |  |  |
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
- tablesRead: xhy_member, xhy_member_offer, xhy_member_user, xhy_user, xhy_voucher, xhy_voucher_record, zp_chamber_branch, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_voucher | operation=voucherMapper.getAvailableVoucherList(shId,type,subjectId,ownerType,ownerId,companyIds) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L293 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L103-144 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_voucher_record | operation=voucherRecordMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L434 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_voucher | operation=voucherMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L77 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #7 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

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
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxVoucherController sig=getAvailableVouchers(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxVoucherController.java#L21-L37 incomingBranch=None
```java
  21:     @GetMapping("/getAvailableVouchers")
  22:     @Operation(summary = "查询可用代金券列表")
  23:     public ApiResult<ApiPageInfo<XhyVoucher>> getAvailableVouchers(
  24:             @Parameter(description = "商会ID") @RequestParam Integer shId,
  25:             @Parameter(description = "主体类型：0-单位，1-个人") @RequestParam Integer ownerType,
  26:             @Parameter(description = "主体ID") @RequestParam Long ownerId,
  27:             @Parameter(description = "业务类型：0-活动") @RequestParam(required = false) Integer type,
  28:             @Parameter(description = "业务ID") @RequestParam(required = false) Long subjectId,
  29:             @Parameter(description = "单位报名所选单位，传入后可抵扣该单位的代金券") @RequestParam(required = false) Long registerCompanyId,
  30:             @Parameter(description = "是否附带查询人所属单位的单位券，仅我的代金券传 true") @RequestParam(required = false) Boolean includeOwnedCompany,
  31:             @Parameter(description = "修改预报名时传入当前报名人员 id，把这条已占用的券也返回") @RequestParam(required = false) Long holdSignUserId,
  32:             @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
  33:             @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size) {
  34: 
  35:         return ApiResult.ok(voucherService.getAvailableVoucherList(shId, page, size, type, subjectId, ownerType, ownerId,
  36:                 registerCompanyId, includeOwnedCompany, holdSignUserId));
  37:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.VoucherServiceImpl sig=getAvailableVoucherList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L287-L300 incomingBranch=None
```java
 287:     @Override
 288:     public ApiPageInfo<XhyVoucher> getAvailableVoucherList(Integer shId, Integer page, Integer size,
 289:                                                       Integer type, Long subjectId, Integer ownerType, Long ownerId,
 290:                                                       Long registerCompanyId, Boolean includeOwnedCompany, Long holdSignUserId) {
 291:         List<Long> companyIds = resolveAvailableCompanyIds(ownerType, ownerId, registerCompanyId, includeOwnedCompany);
 292:         PageHelper.startPage(page, size);
 293:         List<XhyVoucher> voucherList = voucherMapper.getAvailableVoucherList(shId, type, subjectId, ownerType, ownerId, companyIds);
 294:         int baseTotal = (int) PageInfo.of(voucherList).getTotal();
 295:         int beforeSize = voucherList.size();
 296:         appendHeldVouchers(voucherList, shId, holdSignUserId);
 297:         int added = Math.max(0, voucherList.size() - beforeSize);
 298: 
 299:         return new ApiPageInfo<>(voucherList, baseTotal + added);
 300:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.VoucherServiceImpl sig=resolveAvailableCompanyIds(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L378-L406 incomingBranch=None
```java
 378:     /**
 379:      * 单位报名只带所选单位。我的代金券才带查询人所属单位，避免本人报名、多人报名看到单位券。
 380:      */
 381:     private List<Long> resolveAvailableCompanyIds(Integer ownerType, Long ownerId, Long registerCompanyId,
 382:                                                   Boolean includeOwnedCompany) {
 383:         if (registerCompanyId != null) {
 384:             return Collections.singletonList(registerCompanyId);
 385:         }
 386:         if (!Boolean.TRUE.equals(includeOwnedCompany) || ownerId == null
 387:                 || !Integer.valueOf(VoucherOwnerTypeEnum.PERSONAL.getKey()).equals(ownerType)) {
 388:             return null;
 389:         }
 390:         UserBo user = memberUserSpi.getByIdWithMemberInfo(ownerId);
 391:         if (user == null) {
 392:             return null;
 393:         }
 394:         List<MemberBo> memberInfos = user.getMemberInfos() == null ? Collections.emptyList() : user.getMemberInfos();
 395:         List<Long> companyIds = memberInfos.stream()
 396:                 .filter(e -> e.getMemberType() != null && e.getMemberType() == MemberTypeEnum.COMPANY.getMemberType())
 397:                 .map(MemberBo::getCompanyId)
 398:                 .filter(companyId -> companyId != null && companyId > 0)
 399:                 .distinct()
 400:                 .collect(Collectors.toList());
 401:         Long boundCompanyId = user.getCompanyId();
 402:         if (boundCompanyId != null && boundCompanyId > 0 && !companyIds.contains(boundCompanyId)) {
 403:             companyIds.add(boundCompanyId);
 404:         }
 405:         return companyIds.isEmpty() ? null : companyIds;
 406:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.VoucherServiceImpl sig=appendHeldVouchers(java.util.List,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L302-L330 incomingBranch=None
```java
 302:     /**
 303:      * 修改预报名时，当前这条占用已经把剩余张数扣成 0，可用券查询不会再返回它。补回这张，页面才能换人或改券。
 304:      */
 305:     private void appendHeldVouchers(List<XhyVoucher> voucherList, Integer shId, Long holdSignUserId) {
 306:         if (holdSignUserId == null) {
 307:             return;
 308:         }
 309:         List<XhyVoucherRecord> records = listUsedRecords(Collections.singletonList(holdSignUserId));
 310:         if (CollUtil.isEmpty(records)) {
 311:             return;
 312:         }
 313:         Set<Long> exists = voucherList.stream().map(XhyVoucher::getId).filter(Objects::nonNull).collect(Collectors.toSet());
 314:         List<Long> missingIds = records.stream().map(XhyVoucherRecord::getVoucherId)
 315:                 .filter(voucherId -> voucherId != null && !exists.contains(voucherId))
 316:                 .distinct()
 317:                 .collect(Collectors.toList());
 318:         if (CollUtil.isEmpty(missingIds)) {
 319:             return;
 320:         }
 321:         for (XhyVoucher voucher : getByIds(missingIds)) {
 322:             if (voucher == null || Boolean.TRUE.equals(voucher.getDeleted())) {
 323:                 continue;
 324:             }
 325:             if (shId != null && !shId.equals(voucher.getShId())) {
 326:                 continue;
 327:             }
 328:             voucherList.add(voucher);
 329:         }
 330:     }
```

### [5] role=service depth=3 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84 incomingBranch=None
```java
  66:     @Override
  67:     public UserBo getByIdWithMemberInfo(Long userId) {
  68:         if (userId == null) {
  69:             return null;
  70:         }
  71:         XhyUser user = memberUserQueryService.getByIdWithMemberInfo(userId);
  72:         if (user == null) {
  73:             return null;
  74:         }
  75:         UserBo bo = new UserBo();
  76:         BeanUtils.copyProperties(user, bo, "memberInfos");
  77:         List<XhyMember> memberInfos = user.getMemberInfos();
  78:         if (memberInfos != null && !memberInfos.isEmpty()) {
  79:             bo.setMemberInfos(memberInfos.stream().map(XhyMember::toBo).collect(Collectors.toList()));
  80:         } else {
  81:             bo.setMemberInfos(new ArrayList<>(0));
  82:         }
  83:         return bo;
  84:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.VoucherServiceImpl sig=listUsedRecords(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L423-L435 incomingBranch=None
```java
 423:     private List<XhyVoucherRecord> listUsedRecords(List<Long> signUpUserIds) {
 424:         if (CollUtil.isEmpty(signUpUserIds)) {
 425:             return Collections.emptyList();
 426:         }
 427:         Example example = new Example(XhyVoucherRecord.class);
 428:         example.createCriteria()
 429:                 .andIn("signUpUserId", signUpUserIds)
 430:                 .andEqualTo("deleted", 0)
 431:                 .andEqualTo("useStatus", VoucherUseStatusEnum.USED.getKey());
 432:         // 同一报名人员可能因历史换券留下多条占用，按核销时间倒序，首条即为当前占用的券
 433:         example.setOrderByClause("use_time desc");
 434:         return voucherRecordMapper.selectByExample(example);
 435:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.VoucherServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L68-L79 incomingBranch=None
```java
  68:     /**
  69:      * 批量查询原始代金券信息，保持 getById 不附加有效期/归属过滤的预览语义。
  70:      */
  71:     @Override
  72:     public List<XhyVoucher> getByIds(List<Long> ids) {
  73:         return BatchExecutor.batch(ids, batch -> {
  74:             ZPExample example = new ZPExample(XhyVoucher.class);
  75:             example.or().andIn("id", batch);
  76:             // 统一使用 IN 查询，批量超过阈值时由 BatchExecutor 自动拆分，避免超长 SQL。
  77:             return voucherMapper.selectByExample(example);
  78:         });
  79:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=None
```java
  42:     @Override
  43:     public XhyUser getByIdWithMemberInfo(Long userId) {
  44:         XhyUser user = userQueryService.getById(userId);
  45:         if (user == null) {
  46:             return null;
  47:         }
  48:         setMemberInfos(user);
  49:         return user;
  50:     }
```

### [9] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91 incomingBranch=None
```java
  61:     @Override
  62:     public void setMemberInfos(XhyUser user) {
  63:         if (user == null) {
  64:             return;
  65:         }
  66:         //获取用户所有关联的会员信息
  67:         List<XhyMember> memberList = getMemberInfoByUserId(user.getId(), null);
  68:         memberList = new ArrayList<>(memberList.stream()
  69:                 .collect(Collectors.toMap(XhyMember::getId, e -> e, (o1, o2) -> o1))
  70:                 .values());
  71:         user.setMemberInfos(memberList);
  72:         List<XhyMemberOffer> offerList = memberOfferQuerySupport.getByUserId(user.getShId(), user.getId());
  73:         // 补「分支名+职务」：jobName 是 @Transient，不补前端会显示 null
  74:         memberOfferJobNameSupport.fillJobName(offerList);
  75:         user.setOffers(offerList);
  76: 
  77:         if (!memberList.isEmpty()) {
  78:             XhyMember member = memberQueryService.getNotExpiredMemberId(memberList);
  79:             if (member != null) {
  80:                 user.setMemberId(member.getId());
  81:                 user.setJobName(member.getJobName());
  82:                 user.setUserType(member.getUserType());
  83:             } else {
  84:                 user.setMemberId(0L);
  85:                 user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
  86:             }
  87:         } else {
  88:             user.setMemberId(0L);
  89:             user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
  90:         }
  91:     }
```

### [11] role=service depth=6 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132 incomingBranch=None
```java
 125:     @Override
 126:     public List<XhyMember> getMemberInfoByUserId(Long userId, Integer memberType) {
 127:         List<XhyMember> members = memberUserMapper.getMemberInfoByUserId(userId);
 128:         List<XhyMember> memberList = memberQueryService.getByUserId(userId);
 129:         memberList.addAll(members);
 130:         memberList.removeIf(e -> memberType != null && !e.getMemberType().equals(memberType));
 131:         return memberList;
 132:     }
```

### [12] role=component depth=6 class=com.shy.db.service.support.MemberOfferQuerySupport sig=getByUserId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38 incomingBranch=None
```java
  26:     /**
  27:      * 按用户查有效任职（offerStatus=1）；shId 为空时不限定协会，与 MemberOfferQueryService.getByUserId 口径一致
  28:      */
  29:     public List<XhyMemberOffer> getByUserId(Integer shId, Long userId) {
  30:         ZPExample example = new ZPExample(XhyMemberOffer.class);
  31:         ZPExample.Criteria criteria = example.or().andEqualTo("userId", userId)
  32:                 .andEqualTo("offerStatus", 1)
  33:                 .andEqualTo("deleted", 0);
  34:         if (shId != null) {
  35:             criteria.andEqualTo("shId", shId);
  36:         }
  37:         return memberOfferMapper.selectByExample(example);
  38:     }
```

### [13] role=component depth=6 class=com.shy.db.service.support.MemberOfferJobNameSupport sig=fillJobName(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46 incomingBranch=None
```java
  32:     /**
  33:      * 批量补全任职的 jobName：总会取职务，分支取「分支名 + 职务」（与原 MemberOfferQueryService.fillJobName 口径一致）
  34:      */
  35:     public void fillJobName(List<XhyMemberOffer> memberOffers) {
  36:         if (memberOffers == null || memberOffers.isEmpty()) {
  37:             return;
  38:         }
  39:         List<Integer> jobIds = memberOffers.stream().map(XhyMemberOffer::getJobId).distinct().collect(Collectors.toList());
  40:         List<Integer> branchIds = memberOffers.stream().map(XhyMemberOffer::getBranchId).distinct().collect(Collectors.toList());
  41:         Map<Integer, String> branchMap = chamberBranchService.getByIds(branchIds);
  42:         Map<Integer, TKJob> jobMap = memberJobQueryService.getByIds(jobIds);
  43:         memberOffers.forEach(e ->
  44:                 e.setJobName(branchMap.getOrDefault(e.getBranchId(), "")
  45:                         + jobMap.getOrDefault(e.getJobId(), new TKJob()).getJobName()));
  46:     }
```

### [14] role=service depth=6 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getNotExpiredMemberId(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90 incomingBranch=L77 if (!memberList.isEmpty())
```java
  80:     @Override
  81:     public XhyMember getNotExpiredMemberId(List<XhyMember> memberInfos) {
  82:         if (CollUtil.isNotEmpty(memberInfos)) {
  83:             for (XhyMember member : memberInfos) {
  84:                 if (isNotExpired(member)) {
  85:                     return member;
  86:                 }
  87:             }
  88:         }
  89:         return null;
  90:     }
```

### [15] role=service depth=7 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=7 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=7 class=com.shy.db.service.impl.MemberJobQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=7 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=isNotExpired(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107 incomingBranch=L82 if (CollUtil.isNotEmpty(memberInfos))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=8 class=com.shy.db.service.impl.JobServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
