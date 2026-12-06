# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ba0534f66fedbbe7`
- routeId: `ba0534f66fedbbe7`
- service: `xhy-api`
- complexity: `BRANCHED`
- methods: GET
- declaredPath: `/admin/questionnaire/questionsWithOptions`
- resolvedPath: `/admin/questionnaire/questionsWithOptions`
- controller: `AdminQuestionnaireController`
- handlerSignature: `com.shy.admin.controller.AdminQuestionnaireController#getQuestionsWithOptions(java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminQuestionnaireController.java`
- handlerSummary: 获取投票题目以及投票项得票数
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
| questionnaireId | query | java.lang.Integer | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| sortType | query | java.lang.Integer | False | 1 |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L254`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L258`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L254`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L258`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: zp_questionnaire, zp_questionnaire_options, zp_questionnaire_questions
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_questionnaire_questions | operation=questionsMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1207 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L256 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=zp_questionnaire_options | operation=optionsMapper.selectByExample(example) | branch=L1211 if (needOptions) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1131 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L253 if (shId == null) | snippet=new ValidateException("shId不能为空") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L254
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L257 if (questionnaire == null) | snippet=new ValidateException("未找到问卷信息！") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L258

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
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminQuestionnaireController sig=getQuestionsWithOptions(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminQuestionnaireController.java#L465-L481 incomingBranch=None
```java
 465:     @GetMapping("/questionsWithOptions")
 466:     @Operation(
 467:             summary = "获取投票题目以及投票项得票数",
 468:             description = "根据问卷ID获取题目列表及选项得票数，支持按序号或得票数排序"
 469:     )
 470:     @ApiResponses({
 471:             @ApiResponse(responseCode = "200", description = "成功，返回题目列表 List<TkQuestionnaireQuestions>")
 472:     })
 473:     public Object getQuestionsWithOptions(
 474:             @Parameter(description = "问卷ID", required = true) @RequestParam Integer questionnaireId,
 475:             @Parameter(description = "协会ID") @RequestShId Integer shId,
 476:             @Parameter(description = "选项排序方式：1按序号 2按投票数", example = "1") @RequestParam(defaultValue = "1") Integer sortType) {
 477:         questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
 478:         List<TkQuestionnaireQuestions> questionList = questionnaireService
 479:                 .getQuestionList(shId, questionnaireId, true, sortType);
 480:         return ResponseUtil.ok(questionList);
 481:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=assertQuestionnaireTenant(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L263-L266 incomingBranch=None
```java
 263:     @Override
 264:     public void assertQuestionnaireTenant(Integer questionnaireId, Integer shId) {
 265:         getQuestionnaireDetail(questionnaireId, shId);
 266:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getQuestionList(java.lang.Integer,java.lang.Integer,boolean,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1201-L1215 incomingBranch=None
```java
1201:     @Override
1202:     public List<TkQuestionnaireQuestions> getQuestionList(Integer shId, Integer questionnaireId, boolean needOptions,
1203:                                                           Integer sortType) {
1204:         ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
1205:         example.or().andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId).andEqualTo("deleted", 0);
1206:         example.setOrderByClause("sort_order");
1207:         List<TkQuestionnaireQuestions> questionsList = questionsMapper.selectByExample(example);
1208:         if (questionsList.isEmpty()) {
1209:             return questionsList;
1210:         }
1211:         if (needOptions) {
1212:             setOptions(shId, questionsList, sortType);
1213:         }
1214:         return questionsList;
1215:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getQuestionnaireDetail(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L251-L261 incomingBranch=None
```java
 251:     @Override
 252:     public TkQuestionnaire getQuestionnaireDetail(Integer id, Integer shId) {
 253:         if (shId == null) {
 254:             throw new ValidateException("shId不能为空");
 255:         }
 256:         TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKeyWithTenant(id, shId);
 257:         if (questionnaire == null) {
 258:             throw new ValidateException("未找到问卷信息！");
 259:         }
 260:         return questionnaire;
 261:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=setOptions(java.lang.Integer,java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1746-L1760 incomingBranch=L1211 if (needOptions)
```java
1746:     @Override
1747:     public void setOptions(Integer shId, List<TkQuestionnaireQuestions> questions, Integer sortType) {
1748:         List<Integer> questionIds = questions.stream().map(TkQuestionnaireQuestions::getId)
1749:                 .collect(Collectors.toList());
1750:         List<TkQuestionnaireOptions> optionsList = getOptionsByQuestionIds(questionIds, shId);
1751: 
1752:         Map<Integer, List<TkQuestionnaireOptions>> listMap = optionsList.stream()
1753:                 .collect(Collectors.groupingBy(TkQuestionnaireOptions::getQuestionId));
1754: 
1755:         questions.forEach(e -> e.setList(listMap.getOrDefault(e.getId(), new ArrayList<>()).stream().
1756:                 sorted(sortType == 1 ?
1757:                         Comparator.comparing(TkQuestionnaireOptions::getSortOrder) :
1758:                         Comparator.comparing(TkQuestionnaireOptions::getSelectCount).reversed())
1759:                 .collect(Collectors.toList())));
1760:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getOptionsByQuestionIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1125-L1132 incomingBranch=L1211 if (needOptions)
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
