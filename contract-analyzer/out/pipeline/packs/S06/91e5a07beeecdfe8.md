# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::91e5a07beeecdfe8`
- routeId: `91e5a07beeecdfe8`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/product/create`
- resolvedPath: `/mina/product/create`
- controller: `WxProductController`
- handlerSignature: `com.shy.wx.controller.WxProductController#create(java.lang.Long,java.lang.Long,com.shy.db.entity.XhyProduct)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxProductController.java`
- handlerSummary: 创建产品
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| myUserId | context | java.lang.Long | False |  | auth.user |
| myMemberId | queryOrForm | java.lang.Long | False |  |  |
| product | body | com.shy.db.entity.XhyProduct | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L121`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L121`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company
- tablesWritten: xhy_product, zp_supply_demand_tag

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_product | operation=productMapper.insertSelective(product) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L126 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=zp_supply_demand_tag | operation=demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList) | branch=L81 if (!tagList.isEmpty()) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L82 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByExample(example) | branch=L296 if (companyIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L120 if (companyIds.isEmpty()) | snippet=new ValidateException("提交失败，仅支持单位会员添加产品！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L121
- #2 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L289 if (member == null) | snippet=new ValidateException("参数错误！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_product ← operation=productMapper.insertSelective(product) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L126
- 表 zp_supply_demand_tag ← operation=demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L82；branch=L81 if (!tagList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxProductController sig=create(java.lang.Long,java.lang.Long,com.shy.db.entity.XhyProduct) file=xhy-api/src/main/java/com/shy/wx/controller/WxProductController.java#L63-L70 incomingBranch=None
```java
  63:     @Operation(summary = "创建产品")
  64:     @PostMapping("create")
  65:     @Idempotent
  66:     public Object create(@RequestUser Long myUserId, Long myMemberId, @RequestBody @Validated(Valid.Create.class) XhyProduct product) {
  67:         productService.checkProductWriteAuthority();
  68:         productService.create(myUserId, myMemberId, product);
  69:         return ResponseUtil.ok(product.getId());
  70:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProductServiceImpl sig=checkProductWriteAuthority() file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L411-L414 incomingBranch=None
```java
 411:     @RoleLimit(resourceType = ResourceEnum.PRODUCT, operation = ResourceOperationEnum.WRITE)
 412:     @Override
 413:     public void checkProductWriteAuthority() {
 414:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.ProductServiceImpl sig=create(java.lang.Long,java.lang.Long,com.shy.db.entity.XhyProduct) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L115-L129 incomingBranch=None
```java
 115:     @Override
 116:     public void create(Long userId, Long memberId, XhyProduct product) {
 117:         //获取当前登录用户所在公司，没有公司不能添加产品
 118:         if (product.getCompanyId() == null || product.getCompanyId() == 0) {
 119:             List<Long> companyIds = memberUserSpi.findCompanyIdByUser(product.getShId(), userId, memberId);
 120:             if (companyIds.isEmpty()) {
 121:                 throw new ValidateException("提交失败，仅支持单位会员添加产品！");
 122:             }
 123:             product.setCompanyId(companyIds.get(0));
 124:         }
 125:         product.setId(SequenceUtils.getLongSequence());
 126:         productMapper.insertSelective(product);
 127: 
 128:         sdTagService.addSdTags(product.getSupplyTagIds(), product.getId(), product.getShId());
 129:     }
```

### [4] role=service depth=2 class=com.shy.db.member.spi.MemberUserSpiImpl sig=findCompanyIdByUser(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L130-L133 incomingBranch=L118 if (product.getCompanyId() == null || product.getCompanyId() == 0)
```java
 130:     @Override
 131:     public List<Long> findCompanyIdByUser(Integer shId, Long userId, Long memberId) {
 132:         return memberCompanyService.findCompanyIdByUser(shId, userId, memberId);
 133:     }
```

### [5] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [6] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandTagServiceImpl sig=addSdTags(java.lang.String,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L69-L84 incomingBranch=None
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

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberCompanyServiceImpl sig=findCompanyIdByUser(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L74-L77 incomingBranch=L118 if (product.getCompanyId() == null || product.getCompanyId() == 0)
```java
  74:     @Override
  75:     public List<Long> findCompanyIdByUser(Integer shId, Long userId, Long memberId) {
  76:         return memberCompanyQueryService.findCompanyIdByUser(shId, userId, memberId);
  77:     }
```

### [8] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [9] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=findCompanyIdByUser(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L284-L303 incomingBranch=L118 if (product.getCompanyId() == null || product.getCompanyId() == 0)
```java
 284:     @Override
 285:     public List<Long> findCompanyIdByUser(Integer shId, Long userId, Long memberId) {
 286:         List<Long> companyIds = new ArrayList<>();
 287:         if (memberId != null && memberId > 0) {
 288:             XhyMember member = memberQueryService.getMemberById(memberId);
 289:             if (member == null) {
 290:                 throw new ValidateException("参数错误！");
 291:             }
 292:             if (member.getMemberType() == 2) {
 293:                 companyIds.add(member.getCompanyId());
 294:             }
 295:         }
 296:         if (companyIds.isEmpty()) {
 297:             List<XhyCompany> companies = findByAdminId(shId, userId);
 298:             if (companies != null && !companies.isEmpty()) {
 299:                 companyIds.addAll(companies.stream().map(XhyCompany::getId).collect(Collectors.toList()));
 300:             }
 301:         }
 302:         return companyIds;
 303:     }
```

### [11] role=service depth=5 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=findByAdminId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L277-L282 incomingBranch=L296 if (companyIds.isEmpty())
```java
 277:     @Override
 278:     public List<XhyCompany> findByAdminId(Integer shId, Long userId) {
 279:         ZPExample example = new ZPExample(XhyCompany.class);
 280:         example.and().andEqualTo("shId", shId).andEqualTo("adminId", userId).andEqualTo("deleted", 0);
 281:         return companyMapper.selectByExample(example);
 282:     }
```
