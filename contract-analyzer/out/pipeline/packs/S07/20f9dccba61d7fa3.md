# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::20f9dccba61d7fa3`
- routeId: `20f9dccba61d7fa3`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: POST
- declaredPath: `/admin/df/dealAnswerRepeat`
- resolvedPath: `/admin/df/dealAnswerRepeat`
- controller: `DateTransferController`
- handlerSignature: `com.shy.admin.controller.DateTransferController#dealAnswerRepeat(java.util.List)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java`
- handlerSummary: 
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| ids | queryOrForm | java.util.List<java.lang.Long> | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | empty |  |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer
- tablesWritten: xhy_form_answer

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=formAnswerMapper.selectByExample(example) | callSite=xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L61 | via=SelectByExampleMapper.selectByExample
- #2 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=formAnswerMapper.updateByPrimaryKeySelective(saveItem) | branch=L64 if (formAnswer.getAnswer() != null && formAnswer.getAnswer().size() > 0) | callSite=xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L76 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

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
- 表 xhy_form_answer ← operation=formAnswerMapper.updateByPrimaryKeySelective(saveItem) callSite=xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L76；branch=L64 if (formAnswer.getAnswer() != null && formAnswer.getAnswer().size() > 0)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.DateTransferController sig=dealAnswerRepeat(java.util.List) file=xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L57-L79 incomingBranch=None
```java
  57:     @PostMapping("/dealAnswerRepeat")
  58:     public void dealAnswerRepeat(@RequestParam(name = "ids") List<Long> ids) {
  59:         ZPExample example = new ZPExample(XhyFormAnswer.class);
  60:         example.and().andIn("id", ids);
  61:         List<XhyFormAnswer> formAnswers = formAnswerMapper.selectByExample(example);
  62: 
  63:         for (XhyFormAnswer formAnswer : formAnswers) {
  64:             if (formAnswer.getAnswer() != null && formAnswer.getAnswer().size() > 0) {
  65:                 Map<String, List<FormAnswerItem>> map = formAnswer.getAnswer();
  66:                 for (String key : map.keySet()) {
  67:                     List<FormAnswerItem> items = map.get(key);
  68:                     if (CommonUtil.collectionIsNotNull(items)) {
  69:                         List<FormAnswerItem> newItems = items.stream().distinct().collect(Collectors.toList());
  70:                         map.put(key, newItems);
  71:                     }
  72:                 }
  73:                 XhyFormAnswer saveItem = new XhyFormAnswer();
  74:                 saveItem.setId(formAnswer.getId());
  75:                 saveItem.setAnswer(map);
  76:                 formAnswerMapper.updateByPrimaryKeySelective(saveItem);
  77:             }
  78:         }
  79:     }
```
