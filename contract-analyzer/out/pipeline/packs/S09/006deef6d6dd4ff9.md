# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::006deef6d6dd4ff9`
- routeId: `006deef6d6dd4ff9`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/questionnaire/optionDetail`
- resolvedPath: `/admin/questionnaire/optionDetail`
- controller: `AdminQuestionnaireController`
- handlerSignature: `com.shy.admin.controller.AdminQuestionnaireController#optionDetail(java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminQuestionnaireController.java`
- handlerSummary: 获取投票项详情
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
| optionId | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（8 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L282`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L286`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1278`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L282`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L286`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1278`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_questionnaire, zp_questionnaire_options, zp_questionnaire_questions
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_questionnaire_options | operation=optionsMapper.selectByPrimaryKeyWithTenant(optionId,shId) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L284 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_questionnaire_options | operation=optionsMapper.selectByPrimaryKey(optionId) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1276 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=zp_questionnaire_questions | operation=questionsMapper.selectByPrimaryKey(questionId) | branch=L1281 if (needRank) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1298 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=zp_questionnaire_options | operation=optionsMapper.selectByExample(example) | branch=L1281 if (needRank) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1131 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByPrimaryKey(id) | branch=L1281 if (needRank) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2524 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L281 if (shId == null) | snippet=new ValidateException("shId不能为空") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L282
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L285 if (option == null) | snippet=new ValidateException("未找到选项信息！") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L286
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1277 if (options == null) | snippet=new ValidateException("未找到选项！") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1278
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2525 if (questionnaire == null || questionnaire.getDeleted() || questionnaire.getPublishStatus() == 0) | snippet=new ValidateException("已下线!") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2526
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1923 if (questionnaire == null) | snippet=new ValidateException("该{}不存在",typeName) | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1924
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1936 if (questionnaire.getDeleted()) | snippet=new ValidateException("该{}不存在",typeName) | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1937
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1945 if (questionnaire.getEndTime() != null && questionnaire.getEndTime().before(new Date())) | snippet=new ValidateException("该{}已结束",typeName) | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1946
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1948 if (questionnaire.getPublishStatus() != null && questionnaire.getPublishStatus() == 0) | snippet=new ValidateException("该{}已下线",typeName) | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1949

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
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminQuestionnaireController sig=optionDetail(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminQuestionnaireController.java#L327-L333 incomingBranch=None
```java
 327:     @GetMapping("optionDetail")
 328:     @Operation(summary="获取投票项详情")
 329:     public Object optionDetail(@RequestShId Integer shId, @RequestParam Integer optionId) {
 330:         questionnaireService.assertOptionTenant(optionId, shId);
 331:         TkQuestionnaireOptions optionDetail = questionnaireService.getOptionDetail(optionId, false);
 332:         return ResponseUtil.ok(optionDetail);
 333:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=assertOptionTenant(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L279-L288 incomingBranch=None
```java
 279:     @Override
 280:     public void assertOptionTenant(Integer optionId, Integer shId) {
 281:         if (shId == null) {
 282:             throw new ValidateException("shId不能为空");
 283:         }
 284:         TkQuestionnaireOptions option = optionsMapper.selectByPrimaryKeyWithTenant(optionId, shId);
 285:         if (option == null) {
 286:             throw new ValidateException("未找到选项信息！");
 287:         }
 288:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getOptionDetail(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1274-L1295 incomingBranch=None
```java
1274:     @Override
1275:     public TkQuestionnaireOptions getOptionDetail(Integer optionId, Boolean needRank) {
1276:         TkQuestionnaireOptions options = optionsMapper.selectByPrimaryKey(optionId);
1277:         if (options == null) {
1278:             throw new ValidateException("未找到选项！");
1279:         }
1280:         options.setContent(options.articleContent());
1281:         if (needRank) {
1282:             validQuestionnaire(options.getQuestionId());
1283:             List<TkQuestionnaireOptions> optionsList = getOptionsByQuestionIds(
1284:                     Collections.singletonList(options.getQuestionId()), options.getShId());
1285:             AtomicInteger rank = new AtomicInteger();
1286:             optionsList.stream().map(TkQuestionnaireOptions::getSelectCount)
1287:                     .sorted(Comparator.comparing(Integer::intValue).reversed()).filter(e -> {
1288:                         rank.incrementAndGet();
1289:                         return e.equals(options.getSelectCount());
1290:                     }).findFirst();
1291:             options.setRank(rank.get());
1292:         }
1293: 
1294:         return options;
1295:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=validQuestionnaire(java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1297-L1300 incomingBranch=L1281 if (needRank)
```java
1297:     private void validQuestionnaire(Integer questionId) {
1298:         TkQuestionnaireQuestions questions = questionsMapper.selectByPrimaryKey(questionId);
1299:         getById(questions.getQuestionnaireId());
1300:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getOptionsByQuestionIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1125-L1132 incomingBranch=L1281 if (needRank)
```java
1125:     public List<TkQuestionnaireOptions> getOptionsByQuestionIds(List<Integer> list, Integer shId) {
1126:         if (list.isEmpty()) {
1127:             return new ArrayList<>();
1128:         }
1129:         ZPExample example = new ZPExample(TkQuestionnaireOptions.class);
1130:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("questionId", list);
1131:         return optionsMapper.selectByExample(example);
1132:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2522-L2530 incomingBranch=L1281 if (needRank)
```java
2522:     @Override
2523:     public TkQuestionnaire getById(Integer id) {
2524:         TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(id);
2525:         if (questionnaire == null || questionnaire.getDeleted() || questionnaire.getPublishStatus() == 0) {
2526:             throw new ValidateException("已下线!");
2527:         }
2528:         checkQuestionnaire(questionnaire);
2529:         return questionnaire;
2530:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=checkQuestionnaire(com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1921-L1951 incomingBranch=L1281 if (needRank)
```java
1921:     private void checkQuestionnaire(TkQuestionnaire questionnaire) {
1922:         String typeName = "内容";
1923:         if (questionnaire == null) {
1924:             throw new ValidateException("该{}不存在", typeName);
1925:         }
1926:         Integer type = questionnaire.getType();
1927:         if (type == 6) {
1928:             typeName = "投稿";
1929:         } else if (type == 0) {
1930:             typeName = "问卷";
1931:         } else if (type == 4) {
1932:             typeName = "信息收集";
1933:         } else {
1934:             return;
1935:         }
1936:         if (questionnaire.getDeleted()) {
1937:             throw new ValidateException("该{}不存在", typeName);
1938:         }
1939: 
1940:         // 放开作品投稿的结束时间详情校验
1941:         if (type == 6) {
1942:             return;
1943:         }
1944: 
1945:         if (questionnaire.getEndTime() != null && questionnaire.getEndTime().before(new Date())) {
1946:             throw new ValidateException("该{}已结束", typeName);
1947:         }
1948:         if (questionnaire.getPublishStatus() != null && questionnaire.getPublishStatus() == 0) {
1949:             throw new ValidateException("该{}已下线", typeName);
1950:         }
1951:     }
```
