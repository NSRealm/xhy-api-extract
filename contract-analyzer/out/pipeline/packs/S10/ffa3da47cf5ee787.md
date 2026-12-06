# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ffa3da47cf5ee787`
- routeId: `ffa3da47cf5ee787`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/supplyTag/add`
- resolvedPath: `/admin/supplyTag/add`
- controller: `AdminSupplyTagController`
- handlerSignature: `com.shy.admin.controller.AdminSupplyTagController#add(com.shy.db.entity.XhyClassification,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java`
- handlerSummary: 添加标签
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| tag | modelAttribute | com.shy.db.entity.XhyClassification | False |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 443 | json | application/json |  |
| 2 | return | 200 | -1 | json | application/json |  |
| 3 | return | 200 | 0 | json | application/json |  |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L133`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L133`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification
- tablesWritten: xhy_classification

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByPrimaryKeyWithTenant(classificationId,shId) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L458 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_classification | operation=classificationMapper.insertSelective(classification) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L74 | via=InsertSelectiveMapper.insertSelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L132 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.getMaxSort(shId,type) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L84 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyClassificationMapper.xml#L24-30
- #5 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByPrimaryKey(classification.getId()) | branch=L145 if (classification.getId() != null) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L146 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(exist != null,"分类名称已存在！") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L133

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=batchDel | snippet=redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + classification.getShId() + ":") | evidence=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L77
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=execute | snippet=redisTemplate.execute((RedisCallback<Void>)connection -> { ScanOptions options=ScanOptions.scanOptions().match(prefix + "*").count(1000).bui... | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112
- ev#3 owner=org.springframework.data.redis.connection.RedisKeyCommands | method=scan | snippet=connection.scan(options) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(keys) | branch=L124 if (!keys.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_classification ← operation=classificationMapper.insertSelective(classification) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L74

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- -1, 0, 426, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSupplyTagController sig=add(com.shy.db.entity.XhyClassification,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSupplyTagController.java#L72-L93 incomingBranch=None
```java
  72:     @PostMapping("/add")
  73:     @Operation(summary = "添加标签")
  74:     public Object add(XhyClassification tag, @RequestShId Integer shId) {
  75:         if (StringUtils.isBlank(tag.getTagName())) {
  76:             return ResponseUtil.badArgument();
  77:         }
  78:         tag.setShId(shId);
  79:         // 二级标签的父级必须属于当前租户，避免挂到其他协会的分类下
  80:         if (tag.getParentId() != null && tag.getParentId() > 0
  81:                 && classificationService.getById(tag.getParentId(), shId) == null) {
  82:             return ResponseUtil.fail(-1, "父级分类不存在");
  83:         }
  84:         if (tag.getType() == null) {
  85:             tag.setType(0);
  86:         }
  87:         tag.setType(SupplyTypeMapper.toClassificationType(tag.getType()));
  88:         if (tag.getIsShow() == null) {
  89:             tag.setIsShow(true);
  90:         }
  91:         classificationService.addOne(tag);
  92:         return ResponseUtil.ok();
  93:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getById(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L456-L461 incomingBranch=None
```java
 456:     @Override
 457:     public XhyClassification getById(Integer classificationId, Integer shId) {
 458:         XhyClassification classification = classificationMapper.selectByPrimaryKeyWithTenant(classificationId, shId);
 459:         // 已删除分类不返回，避免管理端继续编辑
 460:         return classification != null && Objects.equals(classification.getDeleted(), 1) ? null : classification;
 461:     }
```

### [3] role=mapper depth=1 class=com.shy.common.util.SupplyTypeMapper sig=toClassificationType(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L21-L40 incomingBranch=None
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

### [4] role=service depth=1 class=com.shy.db.service.impl.ClassificationServiceImpl sig=addOne(com.shy.db.entity.XhyClassification) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L62-L78 incomingBranch=None
```java
  62:     @Override
  63:     public void addOne(XhyClassification classification) {
  64:         // parentId 未传统一兜底为 0（一级），保证新旧调用方都能正常工作
  65:         if (classification.getParentId() == null) {
  66:             classification.setParentId(0);
  67:         }
  68:         checkName(classification);
  69: 
  70:         // 排序号按同 sh_id + type 全局递增，一级与二级共用一套排序值（保持原历史行为）
  71:         classification.setSortOrder(getMaxSort(classification.getShId(), classification.getType()) + 1);
  72:         classification.setCreateTime(new Date());
  73:         classification.setUpdateTime(new Date());
  74:         classificationMapper.insertSelective(classification);
  75: 
  76:         //删除redis导航栏缓存
  77:         redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + classification.getShId() + ":");
  78:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ClassificationServiceImpl sig=checkName(com.shy.db.entity.XhyClassification) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L115-L134 incomingBranch=None
```java
 115:     /**
 116:      * 名称唯一性校验：同 sh_id + type + parent_id 维度下 tagName 唯一。
 117:      * 兼容旧调用方：未传 parentId 时（编辑场景以原记录 parent_id 作为对照），
 118:      * 当 type 还未启用二级、全部数据 parent_id=0 时等价于原"同 type 全局唯一"。
 119:      */
 120:     private void checkName(XhyClassification classification) {
 121:         Integer parentId = resolveParentIdForCheck(classification);
 122: 
 123:         ZPExample example = new ZPExample(XhyClassification.class);
 124:         Example.Criteria criteria = example.or().andEqualTo("shId", classification.getShId())
 125:                 .andEqualTo("type", classification.getType())
 126:                 .andEqualTo("parentId", parentId)
 127:                 .andEqualTo("deleted", 0)
 128:                 .andEqualTo("tagName", classification.getTagName());
 129:         if (classification.getId() != null) {
 130:             criteria.andNotEqualTo("id", classification.getId());
 131:         }
 132:         XhyClassification exist = classificationMapper.selectByExampleLimitOne(example);
 133:         AssertUtils.error(exist != null, "分类名称已存在！");
 134:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getMaxSort(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L80-L85 incomingBranch=None
```java
  80:     /**
  81:      * 同 sh_id + type 下最大排序号（一级与二级共用一套排序值）
  82:      */
  83:     private Integer getMaxSort(Integer shId, Integer type) {
  84:         return classificationMapper.getMaxSort(shId, type);
  85:     }
```

### [7] role=other depth=2 class=com.shy.common.util.RedisUtil sig=batchDel(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130 incomingBranch=None
```java
 106:     /**
 107:      * 根据通配符删除key,key自动追加通配符*
 108:      */
 109:     public void batchDel(String prefix) {
 110:         try {
 111:             Set<String> keys = new HashSet<>();
 112:             redisTemplate.execute((RedisCallback<Void>) connection -> {
 113:                 ScanOptions options = ScanOptions.scanOptions()
 114:                         .match(prefix + "*")
 115:                         .count(1000)
 116:                         .build();
 117:                 try (Cursor<byte[]> cursor = connection.scan(options)) {
 118:                     while (cursor.hasNext()) {
 119:                         keys.add(new String(cursor.next()));
 120:                     }
 121:                 }
 122:                 return null;
 123:             });
 124:             if (!keys.isEmpty()) {
 125:                 redisTemplate.delete(keys);
 126:             }
 127:         } finally {
 128:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 129:         }
 130:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ClassificationServiceImpl sig=resolveParentIdForCheck(com.shy.db.entity.XhyClassification) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L136-L152 incomingBranch=None
```java
 136:     /**
 137:      * 解析参与名称唯一性校验的 parentId：
 138:      * - 新增/入参带 parentId 时以入参为准
 139:      * - 编辑且入参未带 parentId 时回查原记录的 parentId（避免漏掉同级重名）
 140:      */
 141:     private Integer resolveParentIdForCheck(XhyClassification classification) {
 142:         if (classification.getParentId() != null) {
 143:             return classification.getParentId();
 144:         }
 145:         if (classification.getId() != null) {
 146:             XhyClassification old = classificationMapper.selectByPrimaryKey(classification.getId());
 147:             if (old != null && old.getParentId() != null) {
 148:                 return old.getParentId();
 149:             }
 150:         }
 151:         return 0;
 152:     }
```
