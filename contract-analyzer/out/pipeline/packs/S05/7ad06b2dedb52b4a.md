# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::7ad06b2dedb52b4a`
- routeId: `7ad06b2dedb52b4a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/member_fee/applyPaymentInfo`
- resolvedPath: `/mina/wx/member_fee/applyPaymentInfo`
- controller: `WxMemberFeeController`
- handlerSignature: `com.shy.wx.controller.WxMemberFeeController#applyPaymentInfo(java.lang.Integer,java.lang.Long,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxMemberFeeController.java`
- handlerSummary: 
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
| applyId | query | java.lang.Long | True |  |  |
| minaVersion | query | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L920`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_company_employee_permission, xhy_global_config, xhy_global_form_config, xhy_member, xhy_member_apply, xhy_member_apply_type, xhy_member_user, xhy_practitioner_type_config, xhy_user, zp_cert, zp_job, zp_role
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKey(applyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1217 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByPrimaryKey(jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=zp_role | operation=roleMapper.selectLimitOne(record,null,null) | branch=L925 if (job != null) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L97 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | branch=L925 if (job != null) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L143 if (memberApply.getMemberType() == 1) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_member_apply_type | operation=memberApplyTypeMapper.selectByExampleLimitOne(example) | branch=L712 else !(apply.getApplyType() == 13) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #8 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #9 | kind=read | sqlOp=SELECT | table=zp_cert | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #10 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L954 if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #11 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L954 if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #12 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L962 if (MemberTypeEnum.COMPANY.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L161 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=xhy_company_employee_permission | operation=companyEmployeePermissionMapper.selectByExampleLimitOne(example) | branch=L925 if (job != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1093 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L1055 if (hasEmployeeFeeDiscount(authPermission)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #15 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L1055 if (hasEmployeeFeeDiscount(authPermission)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #16 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L709 if (apply.getApplyType() == 12) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L954 if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(apply == null,"申请记录不存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L920
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L712 else !(apply.getApplyType() == 13) | snippet=AssertUtils.error(applyType == null || applyType.getFormId() == 0,"未找到对应会员类型的申请表单！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=51 | reason=LLM 源码切片仅保留前 24/51 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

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
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMemberFeeController sig=applyPaymentInfo(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/controller/WxMemberFeeController.java#L68-L76 incomingBranch=None
```java
  68:     @GetMapping("applyPaymentInfo")
  69:     public Object applyPaymentInfo(@RequestParam Integer shId,
  70:                                    @RequestParam Long applyId,
  71:                                    @RequestParam String minaVersion) {
  72:         if (!supportsCurrentVersion(minaVersion)) {
  73:             return ResponseUtil.levelUp();
  74:         }
  75:         return ResponseUtil.ok(userApplyService.getApplyJobInfo(shId, applyId));
  76:     }
```

### [2] role=controller depth=1 class=com.shy.wx.controller.WxMemberFeeController sig=supportsCurrentVersion(java.lang.String) file=xhy-api/src/main/java/com/shy/wx/controller/WxMemberFeeController.java#L127-L130 incomingBranch=None
```java
 127:     private boolean supportsCurrentVersion(String minaVersion) {
 128:         return StrUtil.isNotBlank(minaVersion)
 129:                 && StrUtil.compareVersion(minaVersion, MIN_MINA_VERSION) >= 0;
 130:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getApplyJobInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L917-L935 incomingBranch=None
```java
 917:     @Override
 918:     public TKJob getApplyJobInfo(Integer shId, Long applyId) {
 919:         XhyMemberApply apply = getById(applyId);
 920:         AssertUtils.error(apply == null, "申请记录不存在！");
 921:         if (apply.getApplyJob() == null || apply.getApplyJob() == 0) {
 922:             return null;
 923:         }
 924:         TKJob job = jobService.findById(apply.getApplyJob());
 925:         if (job != null) {
 926:             ZpRole role = roleService.getByRoleCode(shId, job.getRoleCode());
 927:             job.setMemberModel(role.getMemberModel());
 928:             // 重新计算会员价格
 929:             BigDecimal fee = memberService.getMembershipFeeByMemberApply(apply, job);
 930:             job.setMembershipFees(fee);
 931:             attachApplyPayedTo(job, apply);
 932:             memberFeeService.attachApplyMemberFeePriceOptions(apply, job);
 933:         }
 934:         return job;
 935:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1215-L1218 incomingBranch=None
```java
1215:     @Override
1216:     public XhyMemberApply getById(Long applyId) {
1217:         return fillApplyDetail(memberApplyMapper.selectByPrimaryKey(applyId));
1218:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L273-L276 incomingBranch=None
```java
 273:     @Override
 274:     public TKJob findById(Integer jobId) {
 275:         return jobMapper.selectByPrimaryKey(jobId);
 276:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.RoleServiceImpl sig=getByRoleCode(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L89-L98 incomingBranch=L925 if (job != null)
```java
  89:     @Override
  90:     public ZpRole getByRoleCode(Integer shId, Integer roleCode) {
  91:         ZpRole record = new ZpRole();
  92:         record.setShId(shId);
  93:         if (roleCode != null) {
  94:             record.setRoleCode(roleCode);
  95:         }
  96:         record.setDeleted(false);
  97:         return roleMapper.selectLimitOne(record, null, null);
  98:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.MemberServiceImpl sig=getMembershipFeeByMemberApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L135-L138 incomingBranch=L925 if (job != null)
```java
 135:     @Override
 136:     public BigDecimal getMembershipFeeByMemberApply(XhyMemberApply memberApply, TKJob job) {
 137:         return memberFeeService.getMembershipFeeByMemberApply(memberApply, job);
 138:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.UserApplyServiceImpl sig=attachApplyPayedTo(com.shy.db.entity.TKJob,com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L937-L945 incomingBranch=L925 if (job != null)
```java
 937:     /**
 938:      * 申请人与已存在会员关联时，带出已缴费至供前端「只缴本年」等逻辑使用
 939:      */
 940:     private void attachApplyPayedTo(TKJob job, XhyMemberApply apply) {
 941:         Date payedTo = resolveMemberPayedToForApply(apply);
 942:         if (payedTo != null) {
 943:             job.setPayedTo(DateUtil.formatDate(payedTo));
 944:         }
 945:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=attachApplyMemberFeePriceOptions(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L482-L491 incomingBranch=L925 if (job != null)
```java
 482:     @Override
 483:     public void attachApplyMemberFeePriceOptions(XhyMemberApply memberApply, TKJob job) {
 484:         if (job == null) {
 485:             return;
 486:         }
 487:         XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(job.getShId());
 488:         attachMemberFeePriceOptions(
 489:                 job, chamberSetting, true, job.getMemberModel(), 1,
 490:                 getEmployeeFeeDiscount(memberApply));
 491:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=fillApplyDetail(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1228-L1240 incomingBranch=None
```java
1228:     private XhyMemberApply fillApplyDetail(XhyMemberApply apply) {
1229:         if (apply == null) {
1230:             return null;
1231:         }
1232:         userApplyAuditService.setApplySubject(apply);
1233:         apply.setFormId(userApplyAuditService.getApplyFormId(apply));
1234: 
1235:         if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) {
1236:             ActorTypeVo typeInfo = practitionerService.getTypeInfo(apply.getPractitionerType());
1237:             apply.setPractitionerFormId(typeInfo == null ? null : typeInfo.getFormId());
1238:         }
1239:         return apply;
1240:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getMembershipFeeByMemberApply(com.shy.db.entity.XhyMemberApply,com.shy.db.entity.TKJob) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L138-L149 incomingBranch=L925 if (job != null)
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

### [12] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=resolveMemberPayedToForApply(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L947-L966 incomingBranch=L925 if (job != null)
```java
 947:     private Date resolveMemberPayedToForApply(XhyMemberApply apply) {
 948:         if (apply == null) {
 949:             return null;
 950:         }
 951:         XhyMember member = null;
 952:         if (apply.getMemberId() != null && apply.getMemberId() > 0) {
 953:             member = memberService.getMemberById(apply.getMemberId());
 954:         } else if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) {
 955:             List<XhyMember> members = memberUserService.getMemberInfoByUserId(apply.getSubjectId(), MemberTypeEnum.PERSONAL.getMemberType());
 956:             if (CollUtil.isNotEmpty(members)) {
 957:                 member = members.stream()
 958:                         .filter(m -> m.getShId().equals(apply.getShId()) && Objects.equals(m.getBranchId(), apply.getBranchId()))
 959:                         .findFirst()
 960:                         .orElse(null);
 961:             }
 962:         } else if (MemberTypeEnum.COMPANY.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) {
 963:             member = memberService.getByCompanyId(apply.getSubjectId(), apply.getBranchId());
 964:         }
 965:         return member != null ? member.getPayedTo() : null;
 966:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59 incomingBranch=L925 if (job != null)
```java
  56:     @Override
  57:     public XhyGlobalConfig getGlobalConfig(Integer shId) {
  58:         return globalConfigMapper.selectByPrimaryKey(shId);
  59:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=attachMemberFeePriceOptions(com.shy.db.entity.TKJob,com.shy.db.entity.XhyGlobalConfig,boolean,java.lang.Integer,int,java.math.BigDecimal) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L493-L505 incomingBranch=L925 if (job != null)
```java
 493:     private void attachMemberFeePriceOptions(TKJob job, XhyGlobalConfig chamberSetting,
 494:                                               boolean memberApply,
 495:                                               Integer memberModel, int recommendedPayYear,
 496:                                               BigDecimal employeeDiscount) {
 497:         MemberFeePriceConfig config = getV2MemberFeePriceConfig(job);
 498:         if (config == null) {
 499:             return;
 500:         }
 501:         job.setMemberFeePricingVersion(MemberFeePriceConfig.PRICING_VERSION_V2);
 502:         job.setMemberFeePriceOptions(buildMemberFeePriceOptions(
 503:                 job, chamberSetting, memberApply, memberModel, recommendedPayYear,
 504:                 employeeDiscount));
 505:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getEmployeeFeeDiscount(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1044-L1051 incomingBranch=L925 if (job != null)
```java
1044:     private BigDecimal getEmployeeFeeDiscount(XhyMemberApply memberApply) {
1045:         if (memberApply == null || !Objects.equals(memberApply.getMemberType(), 1)) {
1046:             return BigDecimal.ONE;
1047:         }
1048:         XhyUser user = userQueryService.getById(memberApply.getSubjectId());
1049:         return user == null ? BigDecimal.ONE : getEmployeeFeeDiscountByUser(
1050:                 memberApply.getShId(), user, memberApply.getBranchId());
1051:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=setApplySubject(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L737-L754 incomingBranch=None
```java
 737:     /**
 738:      * 设置申请主体名称
 739:      */
 740:     @Override
 741:     public void setApplySubject(XhyMemberApply apply) {
 742:         if (apply == null) {
 743:             return;
 744:         }
 745:         if (apply.getSubjectId() != null) {
 746:             if (apply.getMemberType() == 1) {
 747:                 XhyUser user = userService.getById(apply.getSubjectId());
 748:                 apply.setApplySubject(user.getUsername());
 749:             } else {
 750:                 XhyCompany company = companyService.findById(apply.getSubjectId(), false);
 751:                 apply.setApplySubject(company.getCompanyName());
 752:             }
 753:         }
 754:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=getApplyFormId(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L704-L718 incomingBranch=None
```java
 704:     /**
 705:      * 获取申请对应的表单ID
 706:      */
 707:     @Override
 708:     public Long getApplyFormId(XhyMemberApply apply) {
 709:         if (apply.getApplyType() == 12) {
 710:             XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(apply.getShId());
 711:             return formConfig.getSettleApplyForm();
 712:         } else if (apply.getApplyType() == 13) {
 713:             XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(apply.getShId());
 714:             return formConfig.getOfferForm();
 715:         } else {
 716:             return userApplyConfigService.getMemberApplyFormId(apply.getShId(), apply.getMemberType(), apply.getPractitionerType());
 717:         }
 718:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.PractitionerServiceImpl sig=getTypeInfo(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L87-L91 incomingBranch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0)
```java
  87:     @Override
  88:     public ActorTypeVo getTypeInfo(Long practitionerType) {
  89:         // 类型读取走只读服务：评价侧（PractitionerEvaluationService）也要用，避免其反向依赖本类形成环（#4049）
  90:         return practitionerQueryService.getTypeInfo(practitionerType);
  91:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L143 if (memberApply.getMemberType() == 1)
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [20] role=service depth=4 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getMembershipFeeByUser(java.lang.Integer,com.shy.db.entity.XhyUser,java.math.BigDecimal,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1027-L1029 incomingBranch=L143 if (memberApply.getMemberType() == 1)
```java
1027:     private BigDecimal getMembershipFeeByUser(Integer shId, XhyUser user, BigDecimal jobFee, Integer branchId) {
1028:         return getEmployeeFeeDiscountByUser(shId, user, branchId).multiply(jobFee);
1029:     }
```

### [21] role=service depth=4 class=com.shy.db.service.impl.MemberServiceImpl sig=getMemberById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L914-L917 incomingBranch=L952 if (apply.getMemberId() != null && apply.getMemberId() > 0)
```java
 914:     @Override
 915:     public XhyMember getMemberById(Long memberId) {
 916:         return memberQueryService.getMemberById(memberId);
 917:     }
```

### [22] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1007-L1011 incomingBranch=L954 if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null)
```java
1007:     @Override
1008:     public List<XhyMember> getMemberInfoByUserId(Long userId, Integer memberType) {
1009:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
1010:         return memberUserQueryService.getMemberInfoByUserId(userId, memberType);
1011:     }
```

### [23] role=service depth=4 class=com.shy.db.service.impl.MemberServiceImpl sig=getByCompanyId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L177-L180 incomingBranch=L962 if (MemberTypeEnum.COMPANY.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null)
```java
 177:     @Override
 178:     public XhyMember getByCompanyId(Long companyId, Integer branchId) {
 179:         return memberQueryService.getByCompanyId(companyId, branchId);
 180:     }
```

### [24] role=service depth=4 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getV2MemberFeePriceConfig(com.shy.db.entity.TKJob) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L636-L644 incomingBranch=L925 if (job != null)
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
