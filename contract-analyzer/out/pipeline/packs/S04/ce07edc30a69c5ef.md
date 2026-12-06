# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ce07edc30a69c5ef`
- routeId: `ce07edc30a69c5ef`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/supplyDemand/release`
- resolvedPath: `/mms/supplyDemand/release`
- controller: `MmsSupplyDemandController`
- handlerSignature: `com.shy.mms.controller.MmsSupplyDemandController#release(com.shy.mms.dto.MmsSupplyDemandDto,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java`
- handlerSummary: 发布供求
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| dto | body | com.shy.mms.dto.MmsSupplyDemandDto | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 456 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L147`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L165`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L527`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L147`、`xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L165`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L527`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, xhy_company_employee_permission, xhy_global_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber_branch, zp_expert_info, zp_job, zp_role, zp_role_resource, zp_supply_demand
- tablesWritten: zp_supply_demand, zp_supply_demand_tag

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectCountByExample(example) | callSite=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L185 | via=SelectCountByExampleMapper.selectCountByExample
- #3 | kind=write | sqlOp=DML | table=zp_supply_demand | operation=supplyDemandMapper.insertSelective(supplyDemand) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L398 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=read | sqlOp=SELECT | table=zp_role_resource | operation=roleResourceMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleResourceServiceImpl.java#L106 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L448 | via=SelectByExampleMapper.selectByExample
- #6 | kind=write | sqlOp=DML | table=zp_supply_demand_tag | operation=demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList) | branch=L81 if (!tagList.isEmpty()) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L82 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L49 if (CollUtil.isNotEmpty(user.getMemberInfos())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #11 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #12 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #15 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #16 | kind=read | sqlOp=SELECT | table=zp_role | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #17 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_company_employee_permission | operation=companyEmployeePermissionMapper.selectByExampleLimitOne(example) | branch=L70 if (user.getCompanyId() != null && user.getCompanyId() != 0L) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L49 | via=dao-method-heuristic
- #20 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L146 if (!canWrite(shId,userId,type)) | snippet=new NoAuthorityException() | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L147
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L164 if (type == null || (type != 0 && type != 1)) | snippet=new ValidateException("供需类型不正确！") | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L165
- #3 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L526 if (user == null || !Objects.equals(shId,user.getShId())) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L527
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L489 if (type == null || (type != 0 && type != 1)) | snippet=new ValidateException("供需类型不正确！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L490
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("供需分类不正确！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L500
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L512 if (!valid) | snippet=new ValidateException("供需分类不正确！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L513
- #7 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L51 if (resource == null || !Boolean.TRUE.equals(resource.getCanWrite())) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L52
- #8 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=releaseMySupplyDemand(com.shy.db.dto.AddSupplyDemandDTO,java.lang.Long) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L452
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=releaseSupplyOrDemand(com.shy.db.dto.AddSupplyDemandDTO) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L388

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=49 | reason=LLM 源码切片仅保留前 24/49 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_supply_demand ← operation=supplyDemandMapper.insertSelective(supplyDemand) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L398
- 表 zp_supply_demand_tag ← operation=demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L82；branch=L81 if (!tagList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 8 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447, 456

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsSupplyDemandController sig=release(com.shy.mms.dto.MmsSupplyDemandDto,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L95-L108 incomingBranch=None
```java
  95:     @PostMapping("/release")
  96:     @Operation(summary = "发布供求")
  97:     @Idempotent
  98:     @NeedSecCheck
  99:     public Object release(@RequestBody @Valid MmsSupplyDemandDto dto, @RequestUser Long userId) {
 100:         assertWritePermission(dto.getShId(), userId, dto.getType());
 101:         String limitMessage = getLimitMessage(dto.getShId(), userId, dto.getType());
 102:         if (limitMessage != null) {
 103:             return ResponseUtil.fail(456, limitMessage);
 104:         }
 105:         AddSupplyDemandDTO demandDto = toServiceDto(dto);
 106:         supplyDemandService.releaseMySupplyDemand(demandDto, userId);
 107:         return ResponseUtil.ok();
 108:     }
```

### [2] role=controller depth=1 class=com.shy.mms.controller.MmsSupplyDemandController sig=assertWritePermission(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L144-L149 incomingBranch=None
```java
 144:     private void assertWritePermission(Integer shId, Long userId, Integer type) {
 145:         validateType(type, false);
 146:         if (!canWrite(shId, userId, type)) {
 147:             throw new NoAuthorityException();
 148:         }
 149:     }
```

### [3] role=controller depth=1 class=com.shy.mms.controller.MmsSupplyDemandController sig=getLimitMessage(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L134-L142 incomingBranch=None
```java
 134:     private String getLimitMessage(Integer shId, Long userId, Integer type) {
 135:         XhyGlobalConfig config = chamberConfigService.getGlobalConfig(shId);
 136:         Byte limit = type == 1 ? config.getSupplyLimit() : config.getDemandLimit();
 137:         if (limit == null || limit == -1) {
 138:             return null;
 139:         }
 140:         int count = wxSupplyDemandService.getCountByUserIdToday(userId, type);
 141:         return limit <= count ? "今日可发布次数已达上限！" : null;
 142:     }
```

### [4] role=controller depth=1 class=com.shy.mms.controller.MmsSupplyDemandController sig=toServiceDto(com.shy.mms.dto.MmsSupplyDemandDto) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L128-L132 incomingBranch=None
```java
 128:     private AddSupplyDemandDTO toServiceDto(MmsSupplyDemandDto dto) {
 129:         AddSupplyDemandDTO demandDto = new AddSupplyDemandDTO();
 130:         BeanUtils.copyProperties(dto, demandDto);
 131:         return demandDto;
 132:     }
```

### [5] role=service depth=1 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=releaseMySupplyDemand(com.shy.db.dto.AddSupplyDemandDTO,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L451-L460 incomingBranch=None
```java
 451:     @Override
 452:     @Transactional(rollbackFor = Exception.class)
 453:     public void releaseMySupplyDemand(AddSupplyDemandDTO demandDto, Long userId) {
 454:         UserBo user = requireUserInChamber(demandDto.getShId(), userId);
 455:         validateMmsSupplyDemand(demandDto);
 456:         assertMmsWritePermission(demandDto.getShId(), userId, demandDto.getType());
 457:         demandDto.setUserId(userId);
 458:         demandDto.setUserName(user.getUsername());
 459:         releaseSupplyOrDemand(demandDto);
 460:     }
```

### [6] role=controller depth=2 class=com.shy.mms.controller.MmsSupplyDemandController sig=validateType(java.lang.Integer,boolean) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L160-L167 incomingBranch=None
```java
 160:     private void validateType(Integer type, boolean nullable) {
 161:         if (type == null && nullable) {
 162:             return;
 163:         }
 164:         if (type == null || (type != 0 && type != 1)) {
 165:             throw new ValidateException("供需类型不正确！");
 166:         }
 167:     }
```

### [7] role=controller depth=2 class=com.shy.mms.controller.MmsSupplyDemandController sig=canWrite(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L151-L158 incomingBranch=None
```java
 151:     private boolean canWrite(Integer shId, Long userId, Integer type) {
 152:         Integer resourceId = type == 1
 153:                 ? EmployeeResourceEnum.SUPPLY_ACCESS.getResourceId()
 154:                 : EmployeeResourceEnum.DEMAND_ACCESS.getResourceId();
 155:         Integer roleCode = resourcePermissionSpi.getUserRoleCode(shId, userId, resourceId);
 156:         ZpRoleResource resource = roleResourceService.getByRoleCodeAndResourceId(shId, roleCode, resourceId);
 157:         return resource != null && Boolean.TRUE.equals(resource.getCanWrite());
 158:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59 incomingBranch=None
```java
  56:     @Override
  57:     public XhyGlobalConfig getGlobalConfig(Integer shId) {
  58:         return globalConfigMapper.selectByPrimaryKey(shId);
  59:     }
```

### [9] role=service depth=2 class=com.shy.wx.service.WxSupplyDemandService sig=getCountByUserIdToday(java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L180-L186 incomingBranch=None
```java
 180:     public int getCountByUserIdToday(Long userId, Integer type) {
 181:         ZPExample example = new ZPExample(ZpSupplyDemand.class);
 182:         Date now = new Date();
 183:         example.or().andEqualTo("userId", userId).andEqualTo("type", type)
 184:                 .andBetween("createTime", DateUtil.beginOfDay(now), DateUtil.endOfDay(now));
 185:         return supplyDemandMapper.selectCountByExample(example);
 186:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=requireUserInChamber(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L524-L530 incomingBranch=None
```java
 524:     private UserBo requireUserInChamber(Integer shId, Long userId) {
 525:         UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
 526:         if (user == null || !Objects.equals(shId, user.getShId())) {
 527:             throw new NoAuthorityException();
 528:         }
 529:         return user;
 530:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=validateMmsSupplyDemand(com.shy.db.dto.AddSupplyDemandDTO) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L487-L515 incomingBranch=None
```java
 487:     private void validateMmsSupplyDemand(AddSupplyDemandDTO demandDto) {
 488:         Integer type = demandDto.getType();
 489:         if (type == null || (type != 0 && type != 1)) {
 490:             throw new ValidateException("供需类型不正确！");
 491:         }
 492:         if (StringUtils.isBlank(demandDto.getSupplyTagIds())) {
 493:             return;
 494:         }
 495: 
 496:         List<Integer> tagIds;
 497:         try {
 498:             tagIds = CommonUtil.getIdList(demandDto.getSupplyTagIds(), ",");
 499:         } catch (NumberFormatException e) {
 500:             throw new ValidateException("供需分类不正确！");
 501:         }
 502:         if (tagIds.isEmpty()) {
 503:             return;
 504:         }
 505: 
 506:         List<XhyClassification> classifications = classificationService.getByIds(demandDto.getShId(), tagIds);
 507:         Integer supplyDemandTagType = SupplyTypeMapper.toClassificationType(0);
 508:         Set<Integer> requestedIds = new HashSet<>(tagIds);
 509:         boolean valid = classifications != null
 510:                 && classifications.size() == requestedIds.size()
 511:                 && classifications.stream().allMatch(e -> Objects.equals(supplyDemandTagType, e.getType()));
 512:         if (!valid) {
 513:             throw new ValidateException("供需分类不正确！");
 514:         }
 515:     }
```

### [12] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=assertMmsWritePermission(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L480-L485 incomingBranch=None
```java
 480:     private void assertMmsWritePermission(Integer shId, Long userId, Integer type) {
 481:         Integer resourceId = type == 1
 482:                 ? EmployeeResourceEnum.SUPPLY_ACCESS.getResourceId()
 483:                 : EmployeeResourceEnum.DEMAND_ACCESS.getResourceId();
 484:         resourcePermissionSpi.checkWriteAccess(shId, userId, resourceId);
 485:     }
```

### [13] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=releaseSupplyOrDemand(com.shy.db.dto.AddSupplyDemandDTO) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L387-L401 incomingBranch=None
```java
 387:     @Override
 388:     @Transactional(rollbackFor = Exception.class)
 389:     public void releaseSupplyOrDemand(AddSupplyDemandDTO demandDto) {
 390:         Date now = new Date();
 391:         ZpSupplyDemand supplyDemand = new ZpSupplyDemand();
 392:         BeanUtils.copyProperties(demandDto, supplyDemand);
 393:         supplyDemand.setId(SequenceUtils.getLongSequence());
 394:         supplyDemand.setOnline(true);
 395:         supplyDemand.setPublishTime(now);
 396:         supplyDemand.setCreateTime(now);
 397:         supplyDemand.setUpdateTime(now);
 398:         supplyDemandMapper.insertSelective(supplyDemand);
 399: 
 400:         sdTagService.addSdTags(demandDto.getSupplyTagIds(), supplyDemand.getId(), demandDto.getShId());
 401:     }
```

### [14] role=component depth=3 class=com.shy.db.member.spi.ResourcePermissionSpiImpl sig=getUserRoleCode(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L56-L59 incomingBranch=None
```java
  56:     @Override
  57:     public Integer getUserRoleCode(Integer shId, Long userId, Integer resourceId) {
  58:         return userPermissionService.getRoleCodeByResourceId(shId, userId, resourceId);
  59:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.RoleResourceServiceImpl sig=getByRoleCodeAndResourceId(java.lang.Integer,java.lang.Integer,int) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleResourceServiceImpl.java#L101-L107 incomingBranch=None
```java
 101:     @Override
 102:     public ZpRoleResource getByRoleCodeAndResourceId(Integer shId, Integer myRoleCode, int resourceId) {
 103:         ZPExample example = new ZPExample(ZpRoleResource.class);
 104:         example.or().andEqualTo("shId", shId).andEqualTo("roleCode", myRoleCode)
 105:                 .andEqualTo("resourceId", resourceId).andEqualTo("deleted", 0);
 106:         return roleResourceMapper.selectByExampleLimitOne(example);
 107:     }
```

### [16] role=service depth=3 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84 incomingBranch=None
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

### [17] role=service depth=3 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L440-L449 incomingBranch=None
```java
 440:     @Override
 441:     public List<XhyClassification> getByIds(Integer shId, List<Integer> ids) {
 442:         if (ids.isEmpty()) {
 443:             return new ArrayList<>(0);
 444:         }
 445:         ZPExample example = new ZPExample(XhyClassification.class);
 446:         example.or().andEqualTo("shId", shId).andIn("id", ids)
 447:                 .andEqualTo("deleted", 0);
 448:         return classificationMapper.selectByExample(example);
 449:     }
```

### [18] role=mapper depth=3 class=com.shy.common.util.SupplyTypeMapper sig=toClassificationType(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L21-L40 incomingBranch=None
```java
  21:     /**
  22:      * 客户端 type (0/1/2/3) → 存储 type (19/20/21/22)
  23:      */
  24:     public static Integer toClassificationType(Integer clientType) {
  25:         if (clientType == null) {
  26:             return null;
  27:         }
  28:         switch (clientType) {
  29:             case 0:
  30:                 return ClassificationTypeEnum.SUPPLY_DEMAND.getType();
  31:             case 1:
  32:                 return ClassificationTypeEnum.SUPPLY_PROJECT.getType();
  33:             case 2:
  34:                 return ClassificationTypeEnum.CHAMBER_TAG.getType();
  35:             case 3:
  36:                 return ClassificationTypeEnum.SUPPLY_PRODUCT.getType();
  37:             default:
  38:                 return clientType;
  39:         }
  40:     }
```

### [19] role=component depth=3 class=com.shy.db.member.spi.ResourcePermissionSpiImpl sig=checkWriteAccess(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L47-L54 incomingBranch=None
```java
  47:     @Override
  48:     public void checkWriteAccess(Integer shId, Long userId, Integer resourceId) {
  49:         Integer roleCode = userPermissionService.getRoleCodeByResourceId(shId, userId, resourceId);
  50:         ZpRoleResource resource = roleResourceService.getByRoleCodeAndResourceId(shId, roleCode, resourceId);
  51:         if (resource == null || !Boolean.TRUE.equals(resource.getCanWrite())) {
  52:             throw new NoAuthorityException();
  53:         }
  54:     }
```

### [20] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [21] role=service depth=3 class=com.shy.db.service.impl.SupplyDemandTagServiceImpl sig=addSdTags(java.lang.String,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L69-L84 incomingBranch=None
```java
  69:     @Override
  70:     public void addSdTags(String supplyTagIds, Long sdId, Integer shId) {
  71:         List<Integer> ids = CommonUtil.getIdList(supplyTagIds, ",");
  72:         List<ZpSupplyDemandTag> tagList = ids.stream().map(e -> {
  73:                     ZpSupplyDemandTag tag = new ZpSupplyDemandTag();
  74:                     tag.setId(SequenceUtils.getLongSequence());
  75:                     tag.setSupplyTagId(e);
  76:                     tag.setSupplyDemandId(sdId);
  77:                     tag.setShId(shId);
  78:                     return tag;
  79:                 }
  80:         ).collect(Collectors.toList());
  81:         if (!tagList.isEmpty()) {
  82:             demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList);
  83:         }
  84:     }
```

### [22] role=service depth=4 class=com.shy.db.service.impl.UserPermissionServiceImpl sig=getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L35-L82 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=None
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

### [24] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
