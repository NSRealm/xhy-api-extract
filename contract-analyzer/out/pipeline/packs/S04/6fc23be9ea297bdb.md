# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::6fc23be9ea297bdb`
- routeId: `6fc23be9ea297bdb`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/supplyDemand/delete`
- resolvedPath: `/mms/supplyDemand/delete`
- controller: `MmsSupplyDemandController`
- handlerSignature: `com.shy.mms.controller.MmsSupplyDemandController#delete(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java`
- handlerSummary: 删除供求
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| id | queryOrForm | java.lang.Long | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L542`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L527`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L542`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L527`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber_branch, zp_job, zp_supply_demand
- tablesWritten: zp_supply_demand, zp_supply_demand_tag

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L540 | via=SelectOneByExampleMapper.selectOneByExample
- #2 | kind=write | sqlOp=DML | table=zp_supply_demand | operation=supplyDemandMapper.updateByPrimaryKeySelective(zpSupplyDemand) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L350 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectByPrimaryKeyWithTenant(id,shId) | branch=L344 if (shId != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L167 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=zp_supply_demand_tag | operation=demandTagMapper.updateByExampleSelective(zpSupplyDemandTag,example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L100 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #7 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #8 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.InfoClient | method=deleteBySupplyDemand(java.lang.Long) | targetApp=xhy-info-service | path=/info/server/homeSlide/deleteBySupplyDemand | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L354

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L541 if (supplyDemand == null) | snippet=new ValidateException("未找到供求详情！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L542
- #2 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L526 if (user == null || !Objects.equals(shId,user.getShId())) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L527
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L168 if (supplyDemand == null || Boolean.TRUE.equals(supplyDemand.getDeleted())) | snippet=new ValidateException("未找到供求详情！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=deleteMySupplyDemand(java.lang.Integer,java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L518
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=delete(java.lang.Long) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L336
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=delete(java.lang.Long,java.lang.Integer) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L342

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_supply_demand ← operation=supplyDemandMapper.updateByPrimaryKeySelective(zpSupplyDemand) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L350
- 表 zp_supply_demand_tag ← operation=demandTagMapper.updateByExampleSelective(zpSupplyDemandTag,example) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L100

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- InfoClient.deleteBySupplyDemand path=/info/server/homeSlide/deleteBySupplyDemand app=xhy-info-service callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L354

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsSupplyDemandController sig=delete(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L121-L126 incomingBranch=None
```java
 121:     @PostMapping("/delete")
 122:     @Operation(summary = "删除供求")
 123:     public Object delete(@RequestParam Integer shId, @RequestParam Long id, @RequestUser Long userId) {
 124:         supplyDemandService.deleteMySupplyDemand(shId, userId, id);
 125:         return ResponseUtil.ok();
 126:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=deleteMySupplyDemand(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L517-L522 incomingBranch=None
```java
 517:     @Override
 518:     @Transactional(rollbackFor = Exception.class)
 519:     public void deleteMySupplyDemand(Integer shId, Long userId, Long id) {
 520:         getOwnedSupplyDemand(shId, userId, id);
 521:         delete(id);
 522:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=getOwnedSupplyDemand(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L532-L545 incomingBranch=None
```java
 532:     private ZpSupplyDemand getOwnedSupplyDemand(Integer shId, Long userId, Long id) {
 533:         requireUserInChamber(shId, userId);
 534:         ZPExample example = new ZPExample(ZpSupplyDemand.class);
 535:         example.and()
 536:                 .andEqualTo("id", id)
 537:                 .andEqualTo("shId", shId)
 538:                 .andEqualTo("userId", userId)
 539:                 .andEqualTo("deleted", false);
 540:         ZpSupplyDemand supplyDemand = supplyDemandMapper.selectOneByExample(example);
 541:         if (supplyDemand == null) {
 542:             throw new ValidateException("未找到供求详情！");
 543:         }
 544:         return supplyDemand;
 545:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=delete(java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L335-L339 incomingBranch=None
```java
 335:     @Override
 336:     @Transactional(rollbackFor = Exception.class)
 337:     public void delete(Long id) {
 338:         delete(id, null);
 339:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=requireUserInChamber(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L524-L530 incomingBranch=None
```java
 524:     private UserBo requireUserInChamber(Integer shId, Long userId) {
 525:         UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
 526:         if (user == null || !Objects.equals(shId, user.getShId())) {
 527:             throw new NoAuthorityException();
 528:         }
 529:         return user;
 530:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=delete(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L341-L356 incomingBranch=None
```java
 341:     @Override
 342:     @Transactional(rollbackFor = Exception.class)
 343:     public void delete(Long id, Integer shId) {
 344:         if (shId != null) {
 345:             requireSupplyDemand(id, shId);
 346:         }
 347:         ZpSupplyDemand zpSupplyDemand = new ZpSupplyDemand();
 348:         zpSupplyDemand.setId(id);
 349:         zpSupplyDemand.setDeleted(true);
 350:         int result = supplyDemandMapper.updateByPrimaryKeySelective(zpSupplyDemand);
 351:         if (1 > result) {
 352:             return;
 353:         }
 354:         infoClient.deleteBySupplyDemand(id);
 355:         sdTagService.deleteAllTagById(id);
 356:     }
```

### [7] role=service depth=4 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84 incomingBranch=None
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

### [8] role=service depth=4 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=requireSupplyDemand(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L163-L172 incomingBranch=L344 if (shId != null)
```java
 163:     /**
 164:      * 管理端按 id + sh_id 校验供求归属，删除态视为不存在。
 165:      */
 166:     private ZpSupplyDemand requireSupplyDemand(Long id, Integer shId) {
 167:         ZpSupplyDemand supplyDemand = supplyDemandMapper.selectByPrimaryKeyWithTenant(id, shId);
 168:         if (supplyDemand == null || Boolean.TRUE.equals(supplyDemand.getDeleted())) {
 169:             throw new ValidateException("未找到供求详情！");
 170:         }
 171:         return supplyDemand;
 172:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.SupplyDemandTagServiceImpl sig=deleteAllTagById(java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L94-L101 incomingBranch=None
```java
  94:     @Override
  95:     public void deleteAllTagById(Long id) {
  96:         ZPExample example = new ZPExample(ZpSupplyDemandTag.class);
  97:         ZpSupplyDemandTag zpSupplyDemandTag = new ZpSupplyDemandTag();
  98:         zpSupplyDemandTag.setDeleted(1);
  99:         example.or().andEqualTo("supplyDemandId", id);
 100:         demandTagMapper.updateByExampleSelective(zpSupplyDemandTag, example);
 101:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=None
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

### [11] role=service depth=6 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [12] role=service depth=6 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91 incomingBranch=None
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

### [13] role=service depth=7 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132 incomingBranch=None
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

### [14] role=component depth=7 class=com.shy.db.service.support.MemberOfferQuerySupport sig=getByUserId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38 incomingBranch=None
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

### [15] role=component depth=7 class=com.shy.db.service.support.MemberOfferJobNameSupport sig=fillJobName(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46 incomingBranch=None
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

### [16] role=service depth=7 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getNotExpiredMemberId(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90 incomingBranch=L77 if (!memberList.isEmpty())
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

### [17] role=service depth=8 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132 incomingBranch=None
```java
 127:     @Override
 128:     public List<XhyMember> getByUserId(Long userId) {
 129:         ZPExample example = new ZPExample(XhyMember.class);
 130:         example.and().andEqualTo("userId", userId).andEqualTo("deleted", 0);
 131:         return memberMapper.selectByExample(example);
 132:     }
```

### [18] role=service depth=8 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334 incomingBranch=None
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

### [19] role=service depth=8 class=com.shy.db.service.impl.MemberJobQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30 incomingBranch=None
```java
  24:     @Override
  25:     public Map<Integer, TKJob> getByIds(List<Integer> jobIds) {
  26:         if (jobIds == null || jobIds.isEmpty()) {
  27:             return Collections.emptyMap();
  28:         }
  29:         return jobService.getByIds(jobIds);
  30:     }
```

### [20] role=service depth=8 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=isNotExpired(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107 incomingBranch=L82 if (CollUtil.isNotEmpty(memberInfos))
```java
 104:     @Override
 105:     public boolean isNotExpired(XhyMember member) {
 106:         return member != null && (member.getExpireTime() == null || member.getExpireTime().after(new Date()));
 107:     }
```

### [21] role=service depth=9 class=com.shy.db.service.impl.JobServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849 incomingBranch=None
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
