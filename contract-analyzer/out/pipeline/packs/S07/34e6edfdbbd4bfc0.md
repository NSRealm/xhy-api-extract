# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::34e6edfdbbd4bfc0`
- routeId: `34e6edfdbbd4bfc0`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/dataSource/getDataList`
- resolvedPath: `/admin/dataSource/getDataList`
- controller: `AdminDataSourceController`
- handlerSignature: `com.shy.admin.controller.AdminDataSourceController#getDataListByDataSourceType(java.lang.Integer,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminDataSourceController.java`
- handlerSummary: 获取数据列表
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
| dataSourceType | query | java.lang.Integer | True |  |  |
| keyword | query | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L48`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: （空）

### dbOps（数据库读写操作）
（无数据库操作）

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L47 if (!map.containsKey(subjectType.getKey())) | snippet=new BizException("不支持搜索该类型") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L48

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
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminDataSourceController sig=getDataListByDataSourceType(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminDataSourceController.java#L34-L41 incomingBranch=None
```java
  34:     @GetMapping("/getDataList")
  35:     @Operation(summary="获取数据列表")
  36:     public Object getDataListByDataSourceType( @RequestShId Integer shId,
  37:                                                @RequestParam Integer dataSourceType,
  38:                                                @RequestParam String keyword) {
  39:         List<AbstractSubject> list = dataSourceService.getDataListByDataSourceType(shId, dataSourceType, keyword);
  40:         return ResponseUtil.ok(list);
  41:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.DataSourceServiceImpl sig=getDataListByDataSourceType(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DataSourceServiceImpl.java#L28-L32 incomingBranch=None
```java
  28:     @Override
  29:     public List<AbstractSubject> getDataListByDataSourceType(Integer shId, Integer dataSourceType, String keyword) {
  30:         SubjectSearchHandler searchHandler = getSearchHandler(dataSourceType);
  31:         return searchHandler.getSubjectList(shId, keyword);
  32:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.DataSourceServiceImpl sig=getSearchHandler(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DataSourceServiceImpl.java#L40-L43 incomingBranch=None
```java
  40:     private SubjectSearchHandler getSearchHandler(Integer dataSourceType) {
  41:         // 获取对应的实现
  42:         return subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.getInstance(dataSourceType));
  43:     }
```

### [4] role=component depth=2 class=com.shy.db.abstracts.search.handler.ClassificationSearchHandler sig=getSubjectList(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/abstracts/search/handler/ClassificationSearchHandler.java#L27-L30 incomingBranch=None
```java
  27:     @Override
  28:     public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
  29:         return new ArrayList<>();
  30:     }
```

### [5] role=component depth=2 class=com.shy.db.abstracts.search.handler.CompanySearchHandler sig=getSubjectList(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/abstracts/search/handler/CompanySearchHandler.java#L31-L45 incomingBranch=None
```java
  31:     @Override
  32:     public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
  33:         PageHelper.startPage(1, 10);
  34:         List<XhyCompany> companyList = companyService.getCompanyListDataSource(shId, keyword);
  35:         if (companyList == null || companyList.isEmpty()) {
  36:             return new ArrayList<>();
  37:         }
  38: 
  39:         return companyList.stream().map(e -> {
  40:             AbstractSubject subject = new AbstractSubject();
  41:             subject.setSubjectId(e.getId());
  42:             subject.setSubjectName(e.getCompanyName());
  43:             return subject;
  44:         }).collect(Collectors.toList());
  45:     }
```

### [6] role=component depth=3 class=com.shy.db.context.SubjectSearchContext sig=getSubjectSearchHandler(com.shy.common.enums.SubjectSearchEnum) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L46-L51 incomingBranch=None
```java
  46:     public SubjectSearchHandler getSubjectSearchHandler(SubjectSearchEnum subjectType) {
  47:         if (!map.containsKey(subjectType.getKey())) {
  48:             throw new BizException("不支持搜索该类型");
  49:         }
  50:         return map.get(subjectType.getKey());
  51:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.CompanyServiceImpl sig=getCompanyListDataSource(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L138-L141 incomingBranch=None
```java
 138:     @Override
 139:     public List<XhyCompany> getCompanyListDataSource(Integer shId, String companyName) {
 140:         return companyQueryService.getCompanyListDataSource(shId, companyName);
 141:     }
```

### [8] role=service depth=4 class=com.shy.db.service.CompanyQueryService sig=getCompanyListDataSource(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L54-L54 incomingBranch=None
```java
  54:     List<XhyCompany> getCompanyListDataSource(Integer shId, String companyName);
```
