# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::6f40cb8ddad3dec1`
- routeId: `6f40cb8ddad3dec1`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/apply_user/updateShareUser`
- resolvedPath: `/admin/apply_user/updateShareUser`
- controller: `AdminMemberApplyController`
- handlerSignature: `com.shy.admin.controller.AdminMemberApplyController#updateShareUser(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyController.java`
- handlerSummary: 修改渠道来源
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
| memberApplyId | queryOrForm | java.lang.Long | True |  |  |
| shareUserId | queryOrForm | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1008`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1008`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_global_form_config, xhy_member_apply, xhy_member_apply_type, xhy_practitioner_type_config, xhy_user, zp_cert
- tablesWritten: xhy_member_apply

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_member_apply | operation=memberApplyMapper.updateByPrimaryKeySelective(memberApply) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1013 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKeyWithTenant(applyId,shId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1225 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_member_apply_type | operation=memberApplyTypeMapper.selectByExampleLimitOne(example) | branch=L712 else !(apply.getApplyType() == 13) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #5 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #6 | kind=read | sqlOp=SELECT | table=zp_cert | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L746 if (apply.getMemberType() == 1) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L709 if (apply.getApplyType() == 12) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1007 if (exist == null) | snippet=new ValidateException("未找到申请信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1008
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L712 else !(apply.getApplyType() == 13) | snippet=AssertUtils.error(applyType == null || applyType.getFormId() == 0,"未找到对应会员类型的申请表单！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_member_apply ← operation=memberApplyMapper.updateByPrimaryKeySelective(memberApply) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1013

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 6 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberApplyController sig=updateShareUser(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberApplyController.java#L83-L88 incomingBranch=None
```java
  83:     @PostMapping("updateShareUser")
  84:     @Operation(summary = "修改渠道来源")
  85:     public Object updateShareUser(@RequestShId Integer shId, @RequestParam Long memberApplyId,@RequestParam Long shareUserId){
  86:         userApplyService.updateShareUser(memberApplyId, shareUserId, shId);
  87:         return ResponseUtil.ok();
  88:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyServiceImpl sig=updateShareUser(java.lang.Long,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1004-L1014 incomingBranch=None
```java
1004:     @Override
1005:     public void updateShareUser(Long memberApplyId, Long shareUserId, Integer shId) {
1006:         XhyMemberApply exist = getByIdAndShId(memberApplyId, shId);
1007:         if (exist == null) {
1008:             throw new ValidateException("未找到申请信息！");
1009:         }
1010:         XhyMemberApply memberApply = new XhyMemberApply();
1011:         memberApply.setId(memberApplyId);
1012:         memberApply.setShareUser(shareUserId);
1013:         memberApplyMapper.updateByPrimaryKeySelective(memberApply);
1014:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getByIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1220-L1226 incomingBranch=None
```java
1220:     @Override
1221:     public XhyMemberApply getByIdAndShId(Long applyId, Integer shId) {
1222:         if (applyId == null || shId == null) {
1223:             return null;
1224:         }
1225:         return fillApplyDetail(memberApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId));
1226:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=fillApplyDetail(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1228-L1240 incomingBranch=None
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

### [5] role=service depth=4 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=setApplySubject(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L737-L754 incomingBranch=None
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

### [6] role=service depth=4 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=getApplyFormId(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L704-L718 incomingBranch=None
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

### [7] role=service depth=4 class=com.shy.db.service.impl.PractitionerServiceImpl sig=getTypeInfo(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L87-L91 incomingBranch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0)
```java
  87:     @Override
  88:     public ActorTypeVo getTypeInfo(Long practitionerType) {
  89:         // 类型读取走只读服务：评价侧（PractitionerEvaluationService）也要用，避免其反向依赖本类形成环（#4049）
  90:         return practitionerQueryService.getTypeInfo(practitionerType);
  91:     }
```

### [8] role=service depth=5 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L746 if (apply.getMemberType() == 1)
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [9] role=service depth=5 class=com.shy.db.service.impl.CompanyServiceImpl sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31 incomingBranch=L746 else !(apply.getMemberType() == 1)
```java
  28:     @Override
  29:     public XhyCompany findById(Long companyId, boolean withContent) {
  30:         return companyQueryService.findById(companyId, withContent);
  31:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=L709 if (apply.getApplyType() == 12)
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [11] role=service depth=5 class=com.shy.db.service.impl.UserApplyConfigServiceImpl sig=getMemberApplyFormId(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L300-L309 incomingBranch=L712 else !(apply.getApplyType() == 13)
```java
 300:     @Override
 301:     public Long getMemberApplyFormId(Integer shId, Integer memberType, Long practitionerType) {
 302:         ZPExample example = new ZPExample(XhyMemberApplyType.class);
 303:         example.or().andEqualTo("shId", shId).andEqualTo("memberType", memberType)
 304:                 .andEqualTo("practitionerType",practitionerType)
 305:                 .andEqualTo("deleted", 0);
 306:         XhyMemberApplyType applyType = memberApplyTypeMapper.selectByExampleLimitOne(example);
 307:         AssertUtils.error(applyType == null || applyType.getFormId() == 0, "未找到对应会员类型的申请表单！");
 308:         return applyType.getFormId();
 309:     }
```

### [12] role=service depth=5 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getTypeInfo(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L82-L90 incomingBranch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0)
```java
  82:     @Override
  83:     public ActorTypeVo getTypeInfo(Long practitionerType) {
  84:         // 按 id 也要走组装查询 —— registrationActive（当前要不要登记）、各表单 id、
  85:         // 证书、管理机构都在从业配置表上，只查基础类型表读不到。
  86:         if (practitionerType == null) {
  87:             return null;
  88:         }
  89:         return practitionerTypeConfigMapper.getTypeInfo(practitionerType);
  90:     }
```

### [13] role=service depth=6 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L746 if (apply.getMemberType() == 1)
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [14] role=service depth=6 class=com.shy.db.service.CompanyQueryService sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24 incomingBranch=L746 else !(apply.getMemberType() == 1)
```java
  24:     XhyCompany findById(Long companyId, boolean withContent);
```

### [15] role=service depth=6 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=L709 if (apply.getApplyType() == 12)
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```
