# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::c6fbab8e2ac8b1b1`
- routeId: `c6fbab8e2ac8b1b1`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/mms/supplyDemand/tagTree`
- resolvedPath: `/mms/supplyDemand/tagTree`
- controller: `MmsSupplyDemandController`
- handlerSignature: `com.shy.mms.controller.MmsSupplyDemandController#tagTree(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java`
- handlerSummary: 供求分类树
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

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
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsSupplyDemandController sig=tagTree(java.lang.Integer) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L77-L84 incomingBranch=None
```java
  77:     @GetMapping("/tagTree")
  78:     @Operation(summary = "供求分类树")
  79:     public Object tagTree(@RequestParam Integer shId) {
  80:         Integer storeType = SupplyTypeMapper.toClassificationType(0);
  81:         List<XhyClassification> tree = classificationService.getTagTree(shId, storeType);
  82:         toClientView(tree);
  83:         return ResponseUtil.ok(tree);
  84:     }
```

### [2] role=mapper depth=1 class=com.shy.common.util.SupplyTypeMapper sig=toClassificationType(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L21-L40 incomingBranch=None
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

### [3] role=service depth=1 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getTagTree(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L270-L294 incomingBranch=None
```java
 270:     @Override
 271:     public List<XhyClassification> getTagTree(Integer shId, Integer type) {
 272:         // 拉全量同 sh_id + type 数据后按 parent_id 拼装：一级挂载在结果列表，二级挂到对应一级的 childTags
 273:         List<XhyClassification> all = getListByType(shId, type, null, null, null, null);
 274:         if (CollUtil.isEmpty(all)) {
 275:             return new ArrayList<>(0);
 276:         }
 277:         List<XhyClassification> parents = all.stream()
 278:                 .filter(e -> e.getParentId() != null && e.getParentId() == 0)
 279:                 .collect(Collectors.toList());
 280:         List<XhyClassification> children = all.stream()
 281:                 .filter(e -> e.getParentId() != null && e.getParentId() > 0)
 282:                 .collect(Collectors.toList());
 283:         if (!children.isEmpty()) {
 284:             Map<Integer, XhyClassification> parentMap = parents.stream()
 285:                     .collect(Collectors.toMap(XhyClassification::getId, e -> e));
 286:             children.forEach(c -> {
 287:                 XhyClassification parent = parentMap.get(c.getParentId());
 288:                 if (parent != null) {
 289:                     parent.getChildTags().add(c);
 290:                 }
 291:             });
 292:         }
 293:         return parents;
 294:     }
```

### [4] role=controller depth=1 class=com.shy.mms.controller.MmsSupplyDemandController sig=toClientView(java.util.List) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L169-L179 incomingBranch=None
```java
 169:     private void toClientView(List<XhyClassification> list) {
 170:         if (list == null) {
 171:             return;
 172:         }
 173:         for (XhyClassification classification : list) {
 174:             classification.setType(SupplyTypeMapper.toClientType(classification.getType()));
 175:             if (classification.getChildTags() != null && !classification.getChildTags().isEmpty()) {
 176:                 toClientView(classification.getChildTags());
 177:             }
 178:         }
 179:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60 incomingBranch=None
```java
  43:     @Override
  44:     public List<XhyClassification> getListByType(Integer shId, Integer type, Integer parentId, Boolean isShow, String sortField, String sortType) {
  45:         ZPExample example = new ZPExample(XhyClassification.class);
  46:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("type", type)
  47:                 .andEqualTo("deleted", 0);
  48:         if (isShow != null && isShow) {
  49:             criteria.andEqualTo("isShow", 1);
  50:         }
  51:         if (parentId != null) {
  52:             criteria.andEqualTo("parentId", parentId);
  53:         }
  54:         if(CommonUtil.isBlank(sortField) || CommonUtil.isBlank(sortType)){
  55:             example.setOrderByClause("sort_order asc, id ");
  56:         }else{
  57:             example.setOrderByClause(sortField + " " + sortType);
  58:         }
  59:         return classificationMapper.selectByExample(example);
  60:     }
```

### [6] role=mapper depth=2 class=com.shy.common.util.SupplyTypeMapper sig=toClientType(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L42-L62 incomingBranch=None
```java
  42:     /**
  43:      * 存储 type (19/20/21/22) → 客户端 type (0/1/2/3)
  44:      */
  45:     public static Integer toClientType(Integer classificationType) {
  46:         if (classificationType == null) {
  47:             return null;
  48:         }
  49:         if (classificationType == ClassificationTypeEnum.SUPPLY_DEMAND.getType()) {
  50:             return 0;
  51:         }
  52:         if (classificationType == ClassificationTypeEnum.SUPPLY_PROJECT.getType()) {
  53:             return 1;
  54:         }
  55:         if (classificationType == ClassificationTypeEnum.CHAMBER_TAG.getType()) {
  56:             return 2;
  57:         }
  58:         if (classificationType == ClassificationTypeEnum.SUPPLY_PRODUCT.getType()) {
  59:             return 3;
  60:         }
  61:         return classificationType;
  62:     }
```
