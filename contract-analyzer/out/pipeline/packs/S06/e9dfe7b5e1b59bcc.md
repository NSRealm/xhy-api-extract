# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e9dfe7b5e1b59bcc`
- routeId: `e9dfe7b5e1b59bcc`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/supplyDemand/{id}/mobile`
- resolvedPath: `/mina/wx/supplyDemand/{id}/mobile`
- controller: `WxSupplyDemandController`
- handlerSignature: `com.shy.wx.controller.WxSupplyDemandController#mobileDetail(java.lang.Long,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java`
- handlerSummary: 供求联系方式 --数据脱敏
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [masking.desensitization-data] 响应数据脱敏拦截器与 Jackson 字段脱敏；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L45`、`xhy-common/src/main/java/com/shy/common/interceptor/DesensitizationContextInterceptor.java#L20-L58`、`xhy-common/src/main/java/com/shy/common/annotation/DesensitizationData.java#L16-L25`、`xhy-common/src/main/java/com/shy/common/annotation/Desensitization.java#L18-L25`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | path | java.lang.Long | True |  |  |
| openId | query | java.lang.String | True |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L236`、`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L250`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company_employee_permission, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber_branch, zp_expert_info, zp_job, zp_login, zp_role, zp_role_resource, zp_supply_demand
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectByPrimaryKey(id) | callSite=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L234 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L96 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=zp_role_resource | operation=roleResourceMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleResourceServiceImpl.java#L106 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L49 if (CollUtil.isNotEmpty(user.getMemberInfos())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #9 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #10 | kind=read | sqlOp=SELECT | table=zp_role | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #11 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #12 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #13 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_company_employee_permission | operation=companyEmployeePermissionMapper.selectByExampleLimitOne(example) | branch=L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L49 | via=dao-method-heuristic
- #15 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L235 if (supplyDemand == null) | snippet=new ValidateException("未找到详情！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L236
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("暂无权限！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L250

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=30 | reason=LLM 源码切片仅保留前 24/30 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 7 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxSupplyDemandController sig=mobileDetail(java.lang.Long,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java#L65-L73 incomingBranch=None
```java
  65:     @GetMapping("{id}/mobile")
  66:     @Operation(summary="供求联系方式 --数据脱敏",parameters = {
  67:             @Parameter(name = "id", description = "供求id")
  68:     })
  69:     @DesensitizationData
  70:     public Object mobileDetail(@PathVariable Long id, @RequestParam String openId) {
  71:         String mobile = wxSupplyDemandService.mobileDetail(id, openId);
  72:         return ResponseUtil.ok(mobile);
  73:     }
```

### [2] role=service depth=1 class=com.shy.wx.service.WxSupplyDemandService sig=mobileDetail(java.lang.Long,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L233-L251 incomingBranch=None
```java
 233:     public String mobileDetail(Long id, String openId) {
 234:         ZpSupplyDemand supplyDemand = supplyDemandMapper.selectByPrimaryKey(id);
 235:         if (supplyDemand == null) {
 236:             throw new ValidateException("未找到详情！");
 237:         }
 238:         ZpLogin login = loginService.getByOpenId(supplyDemand.getShId(), openId);
 239:         Integer resourceId = supplyDemand.getType() == 1 ? EmployeeResourceEnum.SUPPLY_ACCESS.getResourceId()
 240:                 : EmployeeResourceEnum.DEMAND_ACCESS.getResourceId();
 241:         // 这里还要查询 这个登录人是否是单位员工 根据单位员工的会员权限去判断
 242:         Integer roleCode = userPermissionService.getRoleCodeByResourceId(supplyDemand.getShId(), login.getUserId(),
 243:                 resourceId);
 244: 
 245:         ZpRoleResource resource = roleResourceService.getByRoleCodeAndResourceId(supplyDemand.getShId(),
 246:                 roleCode, supplyDemand.getType() == 1 ? 2 : 3);
 247:         if (resource.getCanContact()) {
 248:             return supplyDemand.getPhone();
 249:         }
 250:         throw new ValidateException("暂无权限！");
 251:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.LoginServiceImpl sig=getByOpenId(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L89-L97 incomingBranch=None
```java
  89:     @Override
  90:     public ZpLogin getByOpenId(Integer shId, String openid) {
  91:         ZPExample example = new ZPExample(ZpLogin.class);
  92:         Example.Criteria criteria = example.or().andEqualTo("wxOpenId", openid).andEqualTo("deleted", 0);
  93:         if (shId != null) {
  94:             criteria.andEqualTo("shId", shId);
  95:         }
  96:         return loginMapper.selectByExampleLimitOne(example);
  97:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.UserPermissionServiceImpl sig=getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L35-L82 incomingBranch=None
```java
  35:     @Override
  36:     public Integer getRoleCodeByResourceId(Integer shId, Long userId, Integer resourceId) {
  37:         if (userId == null || userId == 0L) {
  38:             return RoleLevelEnum.VISITOR.getRoleCode();
  39:         }
  40:         XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
  41:         if (user == null || user.getDeleted() == null || user.getDeleted()) {
  42:             return RoleLevelEnum.VISITOR.getRoleCode();
  43:         }
  44:         if (!user.getShId().equals(shId)) {
  45:             return RoleLevelEnum.VISITOR.getRoleCode();
  46:         }
  47: 
  48:         //先取会员的权限
  49:         if (CollUtil.isNotEmpty(user.getMemberInfos())) {
  50:             List<Integer> jobIds = user.getMemberInfos().stream().map(XhyMember::getJobId).collect(Collectors.toList());
  51:             TKJob maxJob = jobService.getMaxJob(jobIds);
  52:             if (maxJob != null) {
  53:                 return maxJob.getRoleCode();
  54:             }
  55:         }
  56: 
  57:         //再取任职的权限
  58:         if (CollUtil.isNotEmpty(user.getOffers())) {
  59:             List<Integer> jobIds = user.getOffers().stream()
  60:                     .map(XhyMemberOffer::getJobId).collect(Collectors.toList());
  61:             TKJob maxJob = jobService.getMaxJob(jobIds);
  62:             if (maxJob != null) {
  63:                 return maxJob.getRoleCode();
  64:             }
  65:         }
  66: 
  67:         //再取单位的权限
  68:         Integer roleCode = RoleLevelEnum.GUEST.getRoleCode();
  69:         // 有单位 返回会员单位的角色
  70:         if (user.getCompanyId() != null && user.getCompanyId() != 0L) {
  71:             roleCode = companyEmployeePermissionService.getRoleCodeByResourceId(userId, resourceId);
  72:         }
  73: 
  74:         // 到这里如果还是访客的角色 并且当前是文件库的资源 则去寻找专家身份 =》 role 则变成 会员
  75:         if (Objects.equals(roleCode, RoleLevelEnum.GUEST.getRoleCode())
  76:                 && Objects.equals(resourceId, EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId())) {
  77:             ZpExpertInfo expertInfo = expertService.getByUserId(userId);
  78:             roleCode = (expertInfo == null ? RoleLevelEnum.GUEST.getRoleCode() : RoleLevelEnum.MEMBER.getRoleCode());
  79:         }
  80: 
  81:         return roleCode;
  82:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.RoleResourceServiceImpl sig=getByRoleCodeAndResourceId(java.lang.Integer,java.lang.Integer,int) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleResourceServiceImpl.java#L101-L107 incomingBranch=None
```java
 101:     @Override
 102:     public ZpRoleResource getByRoleCodeAndResourceId(Integer shId, Integer myRoleCode, int resourceId) {
 103:         ZPExample example = new ZPExample(ZpRoleResource.class);
 104:         example.or().andEqualTo("shId", shId).andEqualTo("roleCode", myRoleCode)
 105:                 .andEqualTo("resourceId", resourceId).andEqualTo("deleted", 0);
 106:         return roleResourceMapper.selectByExampleLimitOne(example);
 107:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L132-L136 incomingBranch=None
```java
 132:     @Override
 133:     public XhyUser getByIdWithMemberInfo(Long userId) {
 134:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
 135:         return memberUserQueryService.getByIdWithMemberInfo(userId);
 136:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.JobServiceImpl sig=getMaxJob(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1007-L1024 incomingBranch=L49 if (CollUtil.isNotEmpty(user.getMemberInfos()))
```java
1007:     @Override
1008:     public TKJob getMaxJob(List<Integer> jobIds){
1009:         if(CommonUtil.collectionIsNull(jobIds)){
1010:             return null;
1011:         }
1012: 
1013:         // 获取这些职务id中职级最高的 jobLevelId
1014:         List<TKJob> jobList = findByIds(jobIds);
1015:         if(CommonUtil.collectionIsNull(jobList)){
1016:             return null;
1017:         }
1018: 
1019:         // 筛选出职级最高的（roleCode最小的）
1020:         return jobList.stream()
1021:                 .filter(e -> e.getRoleCode() != null)
1022:                 .min(Comparator.comparingInt(TKJob::getRoleCode))
1023:                 .orElse(jobList.get(0));
1024:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl sig=getRoleCodeByResourceId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L86-L94 incomingBranch=L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)
```java
  86:     @Override
  87:     public Integer getRoleCodeByResourceId(Long userId, Integer resourceId) {
  88:         XhyUser theUser = userService.getById(userId);
  89:         if (theUser == null || theUser.getCompanyId() == 0L) {
  90:             return RoleLevelEnum.GUEST.getRoleCode();
  91:         }
  92: 
  93:         return getRoleCodeByResourceId(theUser.getShId(), theUser.getCompanyId(), theUser.getAuthStatus(), resourceId);
  94:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.ExpertServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L211-L214 incomingBranch=L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...)
```java
 211:     @Override
 212:     public ZpExpertInfo getByUserId(Long userId) {
 213:         return expertCoreService.getByUserId(userId);
 214:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=None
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

### [11] role=service depth=4 class=com.shy.db.service.impl.JobServiceImpl sig=findByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L866-L875 incomingBranch=L49 if (CollUtil.isNotEmpty(user.getMemberInfos()))
```java
 866:     @Override
 867:     public List<TKJob> findByIds(List<Integer> jobIds) {
 868:         if (jobIds.isEmpty()) {
 869:             return new ArrayList<>(0);
 870:         }
 871:         ZPExample example = new ZPExample(TKJob.class);
 872:         example.or().andIn("id", jobIds).andEqualTo("deleted", 0);
 873:         example.setOrderByClause("sort_order");
 874:         return jobMapper.selectByExample(example);
 875:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl sig=getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L96-L119 incomingBranch=L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)
```java
  96:     @Override
  97:     public Integer getRoleCodeByResourceId(Integer shId, Long companyId, Boolean authStatus, Integer resourceId) {
  98:         Integer result = RoleLevelEnum.GUEST.getRoleCode();
  99:         // 参数校验 参数不合法 或者没有绑定的单位 返回访客
 100:         if (shId == null || companyId == null || companyId == 0L) {
 101:             return result;
 102:         }
 103: 
 104:         // 是否继承了该资源的权限
 105:         Boolean hasAuthority = hasEmployeeResourceAuth(shId, authStatus, resourceId);
 106:         if (hasAuthority) {
 107:             // 查询该会员单位
 108:             XhyMember member = memberQueryService.getByCompanyId(companyId);
 109:             // 不是会员 或者过期了直接返回
 110:             if (member == null || (member.getExpireTime() != null && member.getExpireTime().before(new Date()))) {
 111:                 return result;
 112:             }
 113:             // 返回该会员单位的会员权限 roleCode
 114:             ZpRole role = memberRoleService.getRoleByMemberId(member.getId(), shId);
 115:             return role.getRoleCode();
 116:         }
 117: 
 118:         return result;
 119:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.ExpertCoreServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L72-L77 incomingBranch=L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...)
```java
  72:     @Override
  73:     public ZpExpertInfo getByUserId(Long userId) {
  74:         ZPExample example = new ZPExample(ZpExpertInfo.class);
  75:         example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey());
  76:         return expertInfoMapper.selectByExampleLimitOne(example);
  77:     }
```

### [15] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91 incomingBranch=None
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

### [17] role=service depth=5 class=com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl sig=hasEmployeeResourceAuth(java.lang.Integer,java.lang.Boolean,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L147-L151 incomingBranch=L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)
```java
 147:     @Override
 148:     public Boolean hasEmployeeResourceAuth(Integer shId, Boolean authStatus, Integer resourceId) {
 149:         XhyCompanyEmployeePermission permissionConfig = getPermissionConfig(shId, authStatus);
 150:         return hasEmployeeResourceAuth(permissionConfig, resourceId);
 151:     }
```

### [18] role=service depth=5 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByCompanyId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L150-L155 incomingBranch=L106 if (hasAuthority)
```java
 150:     @Override
 151:     public XhyMember getByCompanyId(Long companyId) {
 152:         ZPExample example = new ZPExample(XhyMember.class);
 153:         example.or().andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
 154:         return memberMapper.selectByExampleLimitOne(example);
 155:     }
```

### [19] role=service depth=5 class=com.shy.db.service.impl.MemberRoleServiceImpl sig=getRoleByMemberId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L33-L42 incomingBranch=L106 if (hasAuthority)
```java
  33:     @Override
  34:     public ZpRole getRoleByMemberId(Long memberId, Integer shId) {
  35:         ZpRole role = memberMapper.getRoleByMemberId(shId, memberId);
  36:         if (role == null) {
  37:             role = new ZpRole();
  38:             role.setMemberModel(1);
  39:             role.setRoleCode(RoleLevelEnum.GUEST.getRoleCode());
  40:         }
  41:         return role;
  42:     }
```

### [20] role=service depth=6 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132 incomingBranch=None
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

### [21] role=component depth=6 class=com.shy.db.service.support.MemberOfferQuerySupport sig=getByUserId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=6 class=com.shy.db.service.support.MemberOfferJobNameSupport sig=fillJobName(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=6 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getNotExpiredMemberId(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90 incomingBranch=L77 if (!memberList.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl sig=getPermissionConfig(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L42-L50 incomingBranch=L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
