# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::62a0fdc4fbba681c`
- routeId: `62a0fdc4fbba681c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/pay/getApplyInfo`
- resolvedPath: `/mms/pay/getApplyInfo`
- controller: `MmsPayController`
- handlerSignature: `com.shy.mms.controller.MmsPayController#getApplyInfo(java.util.List,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java`
- handlerSummary: 
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| applyIds | queryOrForm | java.util.List<java.lang.Long> | True |  |  |
| shId | queryOrForm | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L792`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L246`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company_employee_permission, xhy_global_config, xhy_member, xhy_member_apply, xhy_member_user, xhy_user, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L795 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L143 if (memberApply.getMemberType() == 1) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_company_employee_permission | operation=companyEmployeePermissionMapper.selectByExampleLimitOne(example) | branch=L143 if (memberApply.getMemberType() == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1093 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L1056 if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L161 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L1055 if (hasEmployeeFeeDiscount(authPermission)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L1055 if (hasEmployeeFeeDiscount(authPermission)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #9 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L1055 if (hasEmployeeFeeDiscount(authPermission)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(applyIds.isEmpty(),"请选择待支付的记录！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L792
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L245 if (years <= 0) | snippet=new ValidateException("缴费年数必须大于0！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L246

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
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsPayController sig=getApplyInfo(java.util.List,java.lang.Integer) file=xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L135-L139 incomingBranch=None
```java
 135:     @PostMapping("getApplyInfo")
 136:     public Object getApplyInfo(@RequestParam List<Long> applyIds, @RequestParam Integer shId) {
 137:         BigDecimal fee = userApplyService.getApplyInfoByIds(shId, applyIds);
 138:         return ResponseUtil.ok(fee);
 139:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getApplyInfoByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L790-L802 incomingBranch=None
```java
 790:     @Override
 791:     public BigDecimal getApplyInfoByIds(Integer shId, List<Long> applyIds) {
 792:         AssertUtils.error(applyIds.isEmpty(), "请选择待支付的记录！");
 793:         ZPExample example = new ZPExample(XhyMemberApply.class);
 794:         example.and().andEqualTo("shId", shId).andIn("id", applyIds);
 795:         List<XhyMemberApply> memberApplies = memberApplyMapper.selectByExample(example);
 796:         List<Integer> jobIds = memberApplies.stream().map(XhyMemberApply::getApplyJob).distinct().collect(Collectors.toList());
 797:         Map<Integer, TKJob> jobMap = jobService.getByIds(jobIds);
 798:         XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
 799:         return memberApplies.stream().map(e -> memberService.getMembershipPayFeeByApply(
 800:                         e, jobMap.get(e.getApplyJob()), 1, chamberSetting))
 801:                 .reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
 802:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849 incomingBranch=None
```java
 840:     @Override
 841:     public Map<Integer, TKJob> getByIds(List<Integer> jobIds) {
 842:         if (jobIds.isEmpty()) {
 843:             return new HashMap<>(0);
 844:         }
 845: 
 846:         ZPExample example = new ZPExample(TKJob.class);
 847:         example.or().andIn("id", jobIds).andEqualTo("deleted", 0);
 848:         return jobMapper.selectByExample(example).stream().collect(Collectors.toMap(TKJob::getId, e -> e));
 849:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59 incomingBranch=None
```java
  56:     @Override
  57:     public XhyGlobalConfig getGlobalConfig(Integer shId) {
  58:         return globalConfigMapper.selectByPrimaryKey(shId);
  59:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.MemberServiceImpl sig=getMembershipPayFeeByApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob,java.lang.Integer,com.shy.db.entity.XhyGlobalConfig) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L156-L160 incomingBranch=None
```java
 156:     @Override
 157:     public BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear,
 158:                                                   XhyGlobalConfig chamberSetting) {
 159:         return memberFeeService.getMembershipPayFeeByApply(memberApply, job, payYear, chamberSetting);
 160:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getMembershipPayFeeByApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob,java.lang.Integer,com.shy.db.entity.XhyGlobalConfig) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L176-L181 incomingBranch=None
```java
 176:     @Override
 177:     public BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear,
 178:                                                   XhyGlobalConfig chamberSetting) {
 179:         BigDecimal baseFee = getMembershipFeeByMemberApply(memberApply, job);
 180:         return calculateMembershipPayFee(job, baseFee, payYear, true, false, chamberSetting);
 181:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getMembershipFeeByMemberApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L138-L149 incomingBranch=None
```java
 138:     @Override
 139:     public BigDecimal getMembershipFeeByMemberApply(XhyMemberApply memberApply, TKJob job) {
 140:         if (job == null) {
 141:             return null;
 142:         }
 143:         if (memberApply.getMemberType() == 1) {
 144:             XhyUser user = userQueryService.getById(memberApply.getSubjectId());
 145:             return user == null ? job.getMembershipFees()
 146:                     : getMembershipFeeByUser(memberApply.getShId(), user, job.getMembershipFees(), memberApply.getBranchId());
 147:         }
 148:         return job.getMembershipFees();
 149:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=calculateMembershipPayFee(com.shy.db.entity.TKJob,java.math.BigDecimal,java.lang.Integer,boolean,boolean,com.shy.db.entity.XhyGlobalConfig) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L241-L278 incomingBranch=None
```java
 241:     private BigDecimal calculateMembershipPayFee(TKJob job, BigDecimal baseFee, Integer payYear,
 242:                                                   boolean memberApply, boolean excludeMemberFeePrice,
 243:                                                   XhyGlobalConfig chamberSetting) {
 244:         int years = payYear == null ? 1 : payYear;
 245:         if (years <= 0) {
 246:             throw new ValidateException("缴费年数必须大于0！");
 247:         }
 248:         MemberFeePriceConfig v2ApplyConfig = memberApply && years == 1 ? getV2MemberFeePriceConfig(job) : null;
 249:         // 代缴金额查询仍走单值计价，零元 V2 入会价需与套餐入口一致，不受旧版动态缴费开关影响。
 250:         if (v2ApplyConfig != null && v2ApplyConfig.getApplyPrice() != null
 251:                 && v2ApplyConfig.getApplyPrice().compareTo(BigDecimal.ZERO) == 0) {
 252:             return BigDecimal.ZERO;
 253:         }
 254:         if (job.getFeeType() == 2 || job.getFeeType() == 3 || job.getFeeType() == 4) {
 255:             return baseFee;
 256:         }
 257:         BigDecimal effectiveTotal = baseFee.multiply(BigDecimal.valueOf(years));
 258:         if (job.getFeeType() != 1 || excludeMemberFeePrice || !memberFeePriceEnabled(job, chamberSetting)) {
 259:             return effectiveTotal;
 260:         }
 261:         MemberFeePriceConfig config = JsonUtils.jsonToPojo(job.getMemberFeePriceConfig(), MemberFeePriceConfig.class);
 262:         if (config == null) {
 263:             log.warn("会费优惠价配置解析失败，按基础价计算，jobId：{}", job.getId());
 264:             return effectiveTotal;
 265:         }
 266:         BigDecimal configuredPrice = config.getPrice(years, memberApply);
 267:         if (configuredPrice == null) {
 268:             return effectiveTotal;
 269:         }
 270:         boolean zeroApplyPriceSupported = memberApply && years == 1
 271:                 && Objects.equals(config.getPricingVersion(), MemberFeePriceConfig.PRICING_VERSION_V2);
 272:         if (!isValidConfiguredMemberFeePrice(configuredPrice, zeroApplyPriceSupported)) {
 273:             log.warn("会费优惠价配置值无效，按基础价计算，jobId：{}，payYear：{}", job.getId(), years);
 274:             return effectiveTotal;
 275:         }
 276:         // V1/V2 统一取 min：套餐价高于折后价（baseFee×年限，已含员工折扣）时按折后价收，保住员工折扣
 277:         return configuredPrice.min(effectiveTotal);
 278:     }
```

### [9] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L143 if (memberApply.getMemberType() == 1)
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getMembershipFeeByUser(java.lang.Integer,com.shy.db.entity.XhyUser,java.math.BigDecimal,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1027-L1029 incomingBranch=L143 if (memberApply.getMemberType() == 1)
```java
1027:     private BigDecimal getMembershipFeeByUser(Integer shId, XhyUser user, BigDecimal jobFee, Integer branchId) {
1028:         return getEmployeeFeeDiscountByUser(shId, user, branchId).multiply(jobFee);
1029:     }
```

### [11] role=service depth=5 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getV2MemberFeePriceConfig(com.shy.db.entity.TKJob) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L636-L644 incomingBranch=None
```java
 636:     private MemberFeePriceConfig getV2MemberFeePriceConfig(TKJob job) {
 637:         if (job == null || StrUtil.isBlank(job.getMemberFeePriceConfig())) {
 638:             return null;
 639:         }
 640:         MemberFeePriceConfig config = JsonUtils.jsonToPojo(
 641:                 job.getMemberFeePriceConfig(), MemberFeePriceConfig.class);
 642:         return config != null && Objects.equals(config.getPricingVersion(), MemberFeePriceConfig.PRICING_VERSION_V2)
 643:                 ? config : null;
 644:     }
```

### [12] role=service depth=5 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=memberFeePriceEnabled(com.shy.db.entity.TKJob,com.shy.db.entity.XhyGlobalConfig) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L288-L292 incomingBranch=None
```java
 288:     private boolean memberFeePriceEnabled(TKJob job, XhyGlobalConfig chamberSetting) {
 289:         return job != null && job.getFeeType() != null && job.getFeeType() == 1
 290:                 && chamberSetting != null && Boolean.TRUE.equals(chamberSetting.getMemberFeeYearDynamic())
 291:                 && StrUtil.isNotBlank(job.getMemberFeePriceConfig());
 292:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=isValidConfiguredMemberFeePrice(java.math.BigDecimal,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L728-L734 incomingBranch=None
```java
 728:     private boolean isValidConfiguredMemberFeePrice(BigDecimal price, boolean allowZeroPrice) {
 729:         return allowZeroPrice
 730:                 ? price != null && price.compareTo(BigDecimal.ZERO) >= 0
 731:                     && price.compareTo(MemberFeePriceConfig.MAX_PRICE) <= 0
 732:                     && price.stripTrailingZeros().scale() <= 2
 733:                 : isValidMemberFeePrice(price);
 734:     }
```

### [14] role=service depth=6 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getEmployeeFeeDiscountByUser(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1053-L1077 incomingBranch=L143 if (memberApply.getMemberType() == 1)
```java
1053:     private BigDecimal getEmployeeFeeDiscountByUser(Integer shId, XhyUser user, Integer branchId) {
1054:         XhyCompanyEmployeePermission authPermission = getPermissionConfig(shId, true);
1055:         if (hasEmployeeFeeDiscount(authPermission)) {
1056:             if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0) {
1057:                 XhyMember companyMember = memberQueryService.getByCompanyId(user.getCompanyId(), branchId);
1058:                 if (memberQueryService.memberNotExpired(Collections.singletonList(companyMember))) {
1059:                     return authPermission.getEmployeeDiscount();
1060:                 }
1061:             }
1062:             List<XhyMember> members = getMemberInfoByUserId(user.getId());
1063:             if (CollUtil.isNotEmpty(members) && memberQueryService.memberNotExpired(members)) {
1064:                 return authPermission.getEmployeeDiscount();
1065:             }
1066:         }
1067:         XhyCompanyEmployeePermission noAuthPermission = getPermissionConfig(shId, false);
1068:         if (hasEmployeeFeeDiscount(noAuthPermission)
1069:                 && !Boolean.TRUE.equals(user.getAuthStatus())
1070:                 && user.getCompanyId() != null && user.getCompanyId() > 0) {
1071:             XhyMember companyMember = memberQueryService.getByCompanyId(user.getCompanyId(), branchId);
1072:             if (memberQueryService.memberNotExpired(Collections.singletonList(companyMember))) {
1073:                 return noAuthPermission.getEmployeeDiscount();
1074:             }
1075:         }
1076:         return BigDecimal.ONE;
1077:     }
```

### [15] role=service depth=6 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=isValidMemberFeePrice(java.math.BigDecimal) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L722-L726 incomingBranch=None
```java
 722:     private boolean isValidMemberFeePrice(BigDecimal price) {
 723:         return price != null && price.compareTo(BigDecimal.ZERO) > 0
 724:                 && price.compareTo(MemberFeePriceConfig.MAX_PRICE) <= 0
 725:                 && price.stripTrailingZeros().scale() <= 2;
 726:     }
```

### [16] role=service depth=7 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getPermissionConfig(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1087-L1094 incomingBranch=L143 if (memberApply.getMemberType() == 1)
```java
1087:     private XhyCompanyEmployeePermission getPermissionConfig(Integer shId, Boolean authStatus) {
1088:         ZPExample example = new ZPExample(XhyCompanyEmployeePermission.class);
1089:         example.and()
1090:                 .andEqualTo("shId", shId)
1091:                 .andEqualTo("deleted", 0)
1092:                 .andEqualTo("type", authStatus ? 1 : 0);
1093:         return companyEmployeePermissionMapper.selectByExampleLimitOne(example);
1094:     }
```

### [17] role=service depth=7 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=hasEmployeeFeeDiscount(com.shy.db.entity.XhyCompanyEmployeePermission) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1096-L1102 incomingBranch=L143 if (memberApply.getMemberType() == 1)
```java
1096:     private boolean hasEmployeeFeeDiscount(XhyCompanyEmployeePermission permissionConfig) {
1097:         if (permissionConfig == null) {
1098:             return false;
1099:         }
1100:         return Boolean.TRUE.equals(permissionConfig.getMemberPermission())
1101:                 || Boolean.TRUE.equals(permissionConfig.getEnjoyEmployeeDiscount());
1102:     }
```

### [18] role=service depth=7 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByCompanyId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L157-L162 incomingBranch=L1056 if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0)
```java
 157:     @Override
 158:     public XhyMember getByCompanyId(Long companyId, Integer branchId) {
 159:         ZPExample example = new ZPExample(XhyMember.class);
 160:         example.or().andEqualTo("companyId", companyId).andEqualTo("branchId", branchId).andEqualTo("deleted", 0);
 161:         return memberMapper.selectByExampleLimitOne(example);
 162:     }
```

### [19] role=service depth=7 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=memberNotExpired(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L92-L102 incomingBranch=L1056 if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0)
```java
  92:     @Override
  93:     public Boolean memberNotExpired(List<XhyMember> memberInfos) {
  94:         if (CollUtil.isNotEmpty(memberInfos)) {
  95:             for (XhyMember member : memberInfos) {
  96:                 if (isNotExpired(member)) {
  97:                     return true;
  98:                 }
  99:             }
 100:         }
 101:         return false;
 102:     }
```

### [20] role=service depth=7 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getMemberInfoByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1079-L1085 incomingBranch=L1055 if (hasEmployeeFeeDiscount(authPermission))
```java
1079:     private List<XhyMember> getMemberInfoByUserId(Long userId) {
1080:         List<XhyMember> members = memberUserMapper.getMemberInfoByUserId(userId);
1081:         List<XhyMember> memberList = memberQueryService.getByUserId(userId);
1082:         memberList.addAll(members);
1083:         memberList.removeIf(e -> !e.getMemberType().equals(2));
1084:         return memberList;
1085:     }
```

### [21] role=service depth=8 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=isNotExpired(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107 incomingBranch=L94 if (CollUtil.isNotEmpty(memberInfos))
```java
 104:     @Override
 105:     public boolean isNotExpired(XhyMember member) {
 106:         return member != null && (member.getExpireTime() == null || member.getExpireTime().after(new Date()));
 107:     }
```

### [22] role=service depth=8 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132 incomingBranch=L1055 if (hasEmployeeFeeDiscount(authPermission))
```java
 127:     @Override
 128:     public List<XhyMember> getByUserId(Long userId) {
 129:         ZPExample example = new ZPExample(XhyMember.class);
 130:         example.and().andEqualTo("userId", userId).andEqualTo("deleted", 0);
 131:         return memberMapper.selectByExample(example);
 132:     }
```
