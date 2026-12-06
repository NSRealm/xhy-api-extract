# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::7aceb32edcb85f78`
- routeId: `7aceb32edcb85f78`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/admin/classification/sortByWord`
- resolvedPath: `/admin/classification/sortByWord`
- controller: `AdminClassificationController`
- handlerSignature: `com.shy.admin.controller.AdminClassificationController#sortByWord(java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminClassificationController.java`
- handlerSummary: 根据分类名排序
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| type | query | java.lang.Integer | False | 1 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification
- tablesWritten: xhy_classification

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_classification | operation=classificationMapper.batchUpdateSelective(tagList) | branch=L298 if (!tagList.isEmpty()) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L299 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59 | via=SelectByExampleMapper.selectByExample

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
- 表 xhy_classification ← operation=classificationMapper.batchUpdateSelective(tagList) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L299；branch=L298 if (!tagList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminClassificationController sig=sortByWord(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminClassificationController.java#L82-L87 incomingBranch=None
```java
  82:     @GetMapping("sortByWord")
  83:     @Operation(summary = "根据分类名排序")
  84:     public Object sortByWord(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer type) {
  85:         classificationService.sortByWord(shId, type);
  86:         return ResponseUtil.ok();
  87:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ClassificationServiceImpl sig=sortByWord(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L328-L339 incomingBranch=None
```java
 328:     @Override
 329:     public void sortByWord(Integer shId, Integer type) {
 330:         List<XhyClassification> tagList = getListByType(shId, type, null);
 331:         if (tagList.isEmpty()) {
 332:             return;
 333:         }
 334:         tagList = tagList.stream().sorted(XhyClassification::compare).collect(Collectors.toList());
 335:         for (int i = 0; i < tagList.size(); i++) {
 336:             tagList.get(i).setSortOrder(i + 1);
 337:         }
 338:         batchUpdate(tagList);
 339:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L38-L41 incomingBranch=None
```java
  38:     @Override
  39:     public List<XhyClassification> getListByType(Integer shId, Integer type, Boolean isShow) {
  40:         return getListByType(shId, type, null, isShow, null, null);
  41:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ClassificationServiceImpl sig=batchUpdate(java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L296-L301 incomingBranch=None
```java
 296:     @Override
 297:     public void batchUpdate(List<XhyClassification> tagList) {
 298:         if (!tagList.isEmpty()) {
 299:             classificationMapper.batchUpdateSelective(tagList);
 300:         }
 301:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60 incomingBranch=None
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
