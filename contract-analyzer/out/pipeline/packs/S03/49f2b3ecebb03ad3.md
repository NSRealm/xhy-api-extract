# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::49f2b3ecebb03ad3`
- routeId: `49f2b3ecebb03ad3`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/minaAdmin/supplyDemand/update`
- resolvedPath: `/minaAdmin/supplyDemand/update`
- controller: `MinaSupplyDemandController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaSupplyDemandController#update(com.shy.db.entity.ZpSupplyDemand)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java`
- handlerSummary: 编辑供求
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| demand | modelAttribute | com.shy.db.entity.ZpSupplyDemand | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L246`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber_branch, zp_job, zp_supply_demand, zp_supply_demand_tag
- tablesWritten: zp_supply_demand, zp_supply_demand_tag

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectByPrimaryKey(demand.getId()) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L243 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=UPDATE | table=zp_supply_demand | operation=supplyDemandMapper.clearExpireTime(demand.getId()) | branch=L260 if (demand.getExpireTime() == null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L261 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpSupplyDemandMapper.xml#L41-45
- #3 | kind=write | sqlOp=DML | table=zp_supply_demand | operation=supplyDemandMapper.updateByPrimaryKeySelective(demand) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L263 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L167 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=demandTagMapper.getTagBySupplyId(id) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L27 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/ZpSupplyDemandTagMapper.xml#L16-27
- #6 | kind=read | sqlOp=SELECT | table=zp_supply_demand_tag | operation=demandTagMapper.getTagBySupplyId(id) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L27 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/ZpSupplyDemandTagMapper.xml#L16-27
- #7 | kind=write | sqlOp=DML | table=zp_supply_demand_tag | operation=demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) | branch=L40 if (!adds.isEmpty()) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L41 | via=dao-method-heuristic
- #8 | kind=write | sqlOp=DML | table=zp_supply_demand_tag | operation=demandTagMapper.updateByExampleSelective(zpSupplyDemandTag,example) | branch=L44 if (!deleteIds.isEmpty()) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L91 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #9 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #11 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #12 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L245 if (exist == null) | snippet=new ValidateException("未找到供求详情！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L246
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L168 if (supplyDemand == null || Boolean.TRUE.equals(supplyDemand.getDeleted())) | snippet=new ValidateException("未找到供求详情！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L169
- #3 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=update(com.shy.db.entity.ZpSupplyDemand) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L233
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=update(com.shy.db.entity.ZpSupplyDemand,java.lang.Integer) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L239

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_supply_demand ← operation=supplyDemandMapper.clearExpireTime(demand.getId()) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L261；branch=L260 if (demand.getExpireTime() == null)
- 表 zp_supply_demand ← operation=supplyDemandMapper.updateByPrimaryKeySelective(demand) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L263
- 表 zp_supply_demand_tag ← operation=demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L41；branch=L40 if (!adds.isEmpty())
- 表 zp_supply_demand_tag ← operation=demandTagMapper.updateByExampleSelective(zpSupplyDemandTag,example) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L91；branch=L44 if (!deleteIds.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 10 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaSupplyDemandController sig=update(com.shy.db.entity.ZpSupplyDemand) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L66-L72 incomingBranch=None
```java
  66:     @PostMapping("update")
  67:     @Operation(summary="编辑供求")
  68:     @NeedSecCheck
  69:     public Object update(ZpSupplyDemand demand) {
  70:         supplyDemandService.update(demand);
  71:         return ResponseUtil.ok();
  72:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=update(com.shy.db.entity.ZpSupplyDemand) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L232-L236 incomingBranch=None
```java
 232:     @Override
 233:     @Transactional(rollbackFor = Exception.class)
 234:     public void update(ZpSupplyDemand demand) {
 235:         update(demand, null);
 236:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=update(com.shy.db.entity.ZpSupplyDemand,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L238-L266 incomingBranch=None
```java
 238:     @Override
 239:     @Transactional(rollbackFor = Exception.class)
 240:     public void update(ZpSupplyDemand demand, Integer shId) {
 241:         // 管理端先校验归属，再按主键更新；旧入口传 null 保持原行为
 242:         ZpSupplyDemand exist = shId == null
 243:                 ? supplyDemandMapper.selectByPrimaryKey(demand.getId())
 244:                 : requireSupplyDemand(demand.getId(), shId);
 245:         if (exist == null) {
 246:             throw new ValidateException("未找到供求详情！");
 247:         }
 248:         if (shId != null) {
 249:             demand.setShId(shId);
 250:         }
 251:         if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) {
 252:             UserBo user = memberUserSpi.getByIdWithMemberInfo(demand.getUserId());
 253:             demand.setJobName(user.getJobName());
 254:             demand.setUsername(user.getUsername());
 255:             //为null不更新数据，需置为空串
 256:             if (demand.getCompanyName() == null) {
 257:                 demand.setCompanyName("");
 258:             }
 259:         }
 260:         if (demand.getExpireTime() == null) {
 261:             supplyDemandMapper.clearExpireTime(demand.getId());
 262:         }
 263:         supplyDemandMapper.updateByPrimaryKeySelective(demand);
 264: 
 265:         sdTagService.processTagItems(demand.getId(), demand.getShId(), demand.getSupplyTagIds());
 266:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=requireSupplyDemand(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L163-L172 incomingBranch=None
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

### [5] role=service depth=3 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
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

### [6] role=service depth=3 class=com.shy.db.service.impl.SupplyDemandTagServiceImpl sig=processTagItems(java.lang.Long,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L25-L47 incomingBranch=None
```java
  25:     @Override
  26:     public void processTagItems(Long id, Integer shId, String classificationIds) {
  27:         Map<String, String> tagMap = demandTagMapper.getTagBySupplyId(id);
  28:         List<Integer> oldIds = tagMap != null ? CommonUtil.getIdList(tagMap.get("tagId"), ",") : new ArrayList<>();
  29:         List<Integer> newIds = CommonUtil.getIdList(classificationIds, ",");
  30:         List<ZpSupplyDemandTag> adds = newIds.stream()
  31:                 .filter(e -> !oldIds.contains(e))
  32:                 .map(e -> {
  33:                     ZpSupplyDemandTag tag = new ZpSupplyDemandTag();
  34:                     tag.setShId(shId);
  35:                     tag.setSupplyDemandId(id);
  36:                     tag.setSupplyTagId(e);
  37:                     tag.setId(SequenceUtils.getLongSequence());
  38:                     return tag;
  39:                 }).collect(Collectors.toList());
  40:         if (!adds.isEmpty()) {
  41:             demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds);
  42:         }
  43:         List<Integer> deleteIds = oldIds.stream().filter(e -> !newIds.contains(e)).collect(Collectors.toList());
  44:         if (!deleteIds.isEmpty()) {
  45:             deleteTagByTagIds(deleteIds, id);
  46:         }
  47:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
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

### [8] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [9] role=service depth=4 class=com.shy.db.service.impl.SupplyDemandTagServiceImpl sig=deleteTagByTagIds(java.util.List,java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L86-L92 incomingBranch=L44 if (!deleteIds.isEmpty())
```java
  86:     private void deleteTagByTagIds(List<Integer> deleteIds, Long id) {
  87:         ZPExample example = new ZPExample(ZpSupplyDemandTag.class);
  88:         ZpSupplyDemandTag zpSupplyDemandTag = new ZpSupplyDemandTag();
  89:         zpSupplyDemandTag.setDeleted(1);
  90:         example.or().andIn("supplyTagId", deleteIds).andEqualTo("supplyDemandId", id);
  91:         demandTagMapper.updateByExampleSelective(zpSupplyDemandTag, example);
  92:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [11] role=service depth=5 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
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

### [12] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [13] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [14] role=service depth=6 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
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

### [15] role=component depth=6 class=com.shy.db.service.support.MemberOfferQuerySupport sig=getByUserId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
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

### [16] role=component depth=6 class=com.shy.db.service.support.MemberOfferJobNameSupport sig=fillJobName(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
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

### [17] role=service depth=6 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getNotExpiredMemberId(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90 incomingBranch=L77 if (!memberList.isEmpty())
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

### [18] role=service depth=7 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L127-L132 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
```java
 127:     @Override
 128:     public List<XhyMember> getByUserId(Long userId) {
 129:         ZPExample example = new ZPExample(XhyMember.class);
 130:         example.and().andEqualTo("userId", userId).andEqualTo("deleted", 0);
 131:         return memberMapper.selectByExample(example);
 132:     }
```

### [19] role=service depth=7 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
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

### [20] role=service depth=7 class=com.shy.db.service.impl.MemberJobQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
```java
  24:     @Override
  25:     public Map<Integer, TKJob> getByIds(List<Integer> jobIds) {
  26:         if (jobIds == null || jobIds.isEmpty()) {
  27:             return Collections.emptyMap();
  28:         }
  29:         return jobService.getByIds(jobIds);
  30:     }
```

### [21] role=service depth=7 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=isNotExpired(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L104-L107 incomingBranch=L82 if (CollUtil.isNotEmpty(memberInfos))
```java
 104:     @Override
 105:     public boolean isNotExpired(XhyMember member) {
 106:         return member != null && (member.getExpireTime() == null || member.getExpireTime().after(new Date()));
 107:     }
```

### [22] role=service depth=8 class=com.shy.db.service.impl.JobServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849 incomingBranch=L251 if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
