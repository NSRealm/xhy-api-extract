# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9dff5e26d8bc2cf0`
- routeId: `9dff5e26d8bc2cf0`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/minaAdmin/supplyDemand/list`
- resolvedPath: `/minaAdmin/supplyDemand/list`
- controller: `MinaSupplyDemandController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaSupplyDemandController#list(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java`
- handlerSummary: 供求列表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | False |  |  |
| keyWord | query | java.lang.String | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |
| audit | query | java.lang.Integer | False |  |  |
| online | query | java.lang.Integer | False |  |  |
| type | query | java.lang.Integer | False |  |  |
| expireStatus | query | java.lang.Boolean | False |  |  |
| tags | query | java.lang.Integer | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 445 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_supply_demand, zp_supply_demand_tag
- tablesWritten: zp_supply_demand

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #2 | kind=write | sqlOp=DML | table=zp_supply_demand | operation=supplyDemandMapper.batchUpdateSelective(collect) | branch=L133 if (!collect.isEmpty()) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L136 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectCountByExample(example) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L363 | via=SelectCountByExampleMapper.selectCountByExample
- #4 | kind=read | sqlOp=SELECT | table=zp_supply_demand_tag | operation=demandTagMapper.selectByExample(tagExample) | branch=L119 if (tagId != null) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L66 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=findByShId(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer,java.lang.Integer) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L91

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_supply_demand ← operation=supplyDemandMapper.batchUpdateSelective(collect) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L136；branch=L133 if (!collect.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaSupplyDemandController sig=list(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaSupplyDemandController.java#L39-L57 incomingBranch=None
```java
  39:     @GetMapping("/list")
  40:     @Operation(summary="供求列表")
  41:     public Object list(Integer shId, String keyWord, @RequestParam(defaultValue = "1") Integer page,
  42:                        @RequestParam(defaultValue = "10") Integer size, Integer audit, Integer online, Integer type, Boolean expireStatus, Integer tags) {
  43:         if (shId == null) {
  44:             return ResponseUtil.badArgumentValue();
  45:         }
  46:         List<ZpSupplyDemand> demands = supplyDemandService.findByShId(shId, keyWord, audit, online, type, expireStatus, tags, page, size);
  47:         int supplyCount = supplyDemandService.countByShIdAndType(shId, 1);
  48:         int demandCount = supplyDemandService.countByShIdAndType(shId, 0);
  49: 
  50:         HashMap<Object, Object> vo = Maps.newHashMap();
  51:         vo.put("total", PageInfo.of(demands).getTotal());
  52:         vo.put("list", demands);
  53:         vo.put("supplyCount", supplyCount);
  54:         vo.put("demandCount", demandCount);
  55: 
  56:         return ResponseUtil.ok(vo);
  57:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=findByShId(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L91-L139 incomingBranch=None
```java
  91:     @DataSource(DataSourceType.WRITE)
  92:     @Override
  93:     public List<ZpSupplyDemand> findByShId(Integer shId, String keyWord, Integer audit, Integer online, Integer type, Boolean expireStatus, Integer tagId, Integer page, Integer size) {
  94:         ZPExample example = new ZPExample(ZpSupplyDemand.class);
  95:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", false);
  96:         if (null != audit) {
  97:             criteria.andEqualTo("audit", audit);
  98:         }
  99:         if (null != online) {
 100:             criteria.andEqualTo("online", online);
 101:         }
 102:         if (null != type) {
 103:             criteria.andEqualTo("type", type);
 104:         } else {
 105:             criteria.andIn("type", Arrays.asList(0, 1));
 106:         }
 107:         if (null != expireStatus) {
 108:             if (expireStatus) {
 109:                 criteria.andLessThanOrEqualTo("expireTime", new Date());
 110:             } else {
 111:                 criteria.andGreaterThanOrEqualTo("expireTime", new Date());
 112:             }
 113: 
 114:         }
 115:         if (StringUtils.isNotBlank(keyWord)) {
 116:             keyWord = "%" + keyWord + "%";
 117:             criteria.andCondition("(title like '" + keyWord + "' or user_name like '" + keyWord + "')");
 118:         }
 119:         if (tagId != null) {
 120:             List<ZpSupplyDemandTag> supplyDemandTagList = sdTagService.getSdTagsByTagId(shId, tagId);
 121:             List<Long> supplyDemandIds = supplyDemandTagList.stream().map(ZpSupplyDemandTag::getSupplyDemandId).collect(Collectors.toList());
 122:             if (supplyDemandIds.isEmpty()) {
 123:                 return new ArrayList<>(0);
 124:             }
 125:             criteria.andIn("id", supplyDemandIds);
 126:         }
 127: 
 128:         example.setOrderByClause("on_top desc,update_time desc");
 129: 
 130:         PageHelper.startPage(page, size);
 131:         List<ZpSupplyDemand> supplyDemands = supplyDemandMapper.selectByExample(example);
 132:         List<ZpSupplyDemand> collect = supplyDemands.stream().filter(e -> e.getViewDisplay() == null).collect(Collectors.toList());
 133:         if (!collect.isEmpty()) {
 134:             collect.forEach(e -> e.setViewDisplay(e.getViewCount()));
 135:             supplyDemands.forEach(e -> e.setViewDisplay(e.getViewDisplay() == null ? e.getViewCount() : e.getViewDisplay()));
 136:             supplyDemandMapper.batchUpdateSelective(collect);
 137:         }
 138:         return supplyDemands;
 139:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=countByShIdAndType(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L358-L364 incomingBranch=None
```java
 358:     @Override
 359:     public int countByShIdAndType(Integer shId, Integer type) {
 360:         ZPExample example = new ZPExample(ZpSupplyDemand.class);
 361:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", false)
 362:                 .andEqualTo("type", type);
 363:         return supplyDemandMapper.selectCountByExample(example);
 364:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SupplyDemandTagServiceImpl sig=getSdTagsByTagId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L61-L67 incomingBranch=L119 if (tagId != null)
```java
  61:     @Override
  62:     public List<ZpSupplyDemandTag> getSdTagsByTagId(Integer shId, Integer tagId) {
  63:         ZPExample tagExample = new ZPExample(ZpSupplyDemandTag.class);
  64:         tagExample.or().andEqualTo("shId", shId).andEqualTo("supplyTagId", tagId).andEqualTo("deleted", 0);
  65:         tagExample.selectProperties("supplyDemandId");
  66:         return demandTagMapper.selectByExample(tagExample);
  67:     }
```
