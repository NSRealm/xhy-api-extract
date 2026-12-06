# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::5ceeecae0b1584de`
- routeId: `5ceeecae0b1584de`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/exercise/info`
- resolvedPath: `/mina/wx/exercise/info`
- controller: `WxExerciseController`
- handlerSignature: `com.shy.wx.controller.WxExerciseController#info(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxExerciseController.java`
- handlerSummary: 查询练习信息
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| exerciseId | query | java.lang.Long | True |  |  |
| myUserId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（9 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L138`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L189`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L192`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L138`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L189`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L192`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_exercise, xhy_exercise_record, xhy_question_exercise, zp_exam_paper, zp_exam_paper_question, zp_questionnaire_questions
- tablesWritten: xhy_exercise_record

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_exercise | operation=exerciseMapper.selectByPrimaryKey(exerciseId) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L137 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_exercise_record | operation=recordMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L131 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_exercise | operation=exerciseMapper.selectByPrimaryKey(exerciseId) | branch=L142 if (record == null) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L190 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=write | sqlOp=DML | table=xhy_exercise_record | operation=recordMapper.insertSelective(record) | branch=L142 if (record == null) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L207 | via=InsertSelectiveMapper.insertSelective
- #5 | kind=read | sqlOp=SELECT | table=xhy_question_exercise | operation=questionExerciseMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L287 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=zp_exam_paper_question | operation=examPaperQuestionMapper.selectByExample(example) | branch=L368 if (isPaperSource(exercise)) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L439 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_questionnaire_questions | operation=questionsMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2120 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=zp_exam_paper | operation=examPaperMapper.selectByPrimaryKey(paperId) | branch=L368 if (isPaperSource(exercise)) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L93 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=zp_exam_paper | operation=examPaperMapper.selectByExample(example) | branch=L368 if (isPaperSource(exercise)) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L111 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(exercise == null,"未找到练习！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L138
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L142 if (record == null) | snippet=AssertUtils.error(unfinished != null,"有未结束的记录，请先结束后开启新的练习！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L189
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L191 if (!exercise.getOpenOn()) | snippet=new ValidateException("暂不支持练习！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L192
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L195 if (StringUtils.isBlank(exercise.getPaperIds())) | snippet=new ValidateException("请先配置练习试卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L196
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L198 if (StringUtils.isBlank(exercise.getQuestionnaireIds())) | snippet=new ValidateException("未配置刷题题库！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L199
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L368 if (isPaperSource(exercise)) | snippet=AssertUtils.error(CollUtil.isEmpty(configured),"请先配置练习试卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L338
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L341 if (selected == null || selected <= 0) | snippet=AssertUtils.error(distinctIds.size() != 1,"请选择练习试卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L342
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L368 if (isPaperSource(exercise)) | snippet=AssertUtils.error(!distinctIds.contains(selected),"所选试卷不属于本次练习！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L345
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L368 if (isPaperSource(exercise)) | snippet=AssertUtils.error(examPaperService.getById(selected,exercise.getShId()) == null,"试卷不存在或已删除，请联系秘书处！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L346
- #10 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.ExerciseServiceImpl | method=recordInfo(java.lang.Long,java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L135

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_exercise_record ← operation=recordMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L207；branch=L142 if (record == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 5 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxExerciseController sig=info(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxExerciseController.java#L33-L37 incomingBranch=None
```java
  33:     @GetMapping("/info")
  34:     @Operation(summary="查询练习信息")
  35:     public Object info(@RequestParam Integer shId, @RequestParam Long exerciseId, @RequestUser Long myUserId) {
  36:         return ResponseUtil.ok(exerciseService.info(shId, exerciseId, myUserId));
  37:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExerciseServiceImpl sig=info(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L93-L96 incomingBranch=None
```java
  93:     @Override
  94:     public Object info(Integer shId, Long exerciseId, Long myUserId) {
  95:         return recordInfo(myUserId, exerciseId, null);
  96:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExerciseServiceImpl sig=recordInfo(java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L134-L159 incomingBranch=None
```java
 134:     @Override
 135:     @DataSource(DataSourceType.WRITE)
 136:     public Object recordInfo(Long userId, Long exerciseId, Long paperId) {
 137:         XhyExercise exercise = exerciseMapper.selectByPrimaryKey(exerciseId);
 138:         AssertUtils.error(exercise == null, "未找到练习！");
 139:         List<Integer> questionIds = resolveQuestionIds(exercise, paperId);
 140:         XhyExerciseRecord record = unfinishRecord(userId, exerciseId);
 141:         //如果没有未结束的记录，创建一条新的记录
 142:         if (record == null) {
 143:             record = startExercise(userId, exerciseId);
 144:         }
 145: 
 146:         //3, 查找已经做过的题目ID
 147:         List<Integer> trueQuestionIds = getMyExerciseQuestionIds(record.getShId(), record.getId(), true);
 148:         List<Integer> falseQuestionIds = getMyExerciseQuestionIds(record.getShId(), record.getId(), false);
 149:         List<Integer> unKnowQuestIds = getMyExerciseQuestionIds(record.getShId(), record.getId(), null);
 150: 
 151:         Map<String, Object> result = new HashMap<>();
 152:         result.put("allQuestionIds", questionIds);
 153:         result.put("trueQuestionIds", trueQuestionIds);
 154:         result.put("falseQuestionIds", falseQuestionIds);
 155:         result.put("unKnowQuestIds", unKnowQuestIds);
 156:         result.put("record", record);
 157: 
 158:         return result;
 159:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=resolveQuestionIds(com.shy.db.entity.XhyExercise,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L364-L379 incomingBranch=None
```java
 364:     /**
 365:      * 试卷来源只出学员选中的一张卷，卷内顺序保留。未传试卷时，仅配置了一张卷才默认用它。
 366:      */
 367:     private List<Integer> resolveQuestionIds(XhyExercise exercise, Long paperId) {
 368:         if (isPaperSource(exercise)) {
 369:             Long selectedPaperId = resolveExercisePaperId(exercise, paperId);
 370:             List<Integer> questionIds = examPaperService.listQuestionIdsInPaperOrder(exercise.getShId(), Collections.singletonList(selectedPaperId));
 371:             return CollUtil.isEmpty(questionIds) ? null : questionIds;
 372:         }
 373:         if (StringUtils.isBlank(exercise.getQuestionnaireIds())) {
 374:             return null;
 375:         }
 376:         List<Integer> questionnaireIds = Arrays.stream(exercise.getQuestionnaireIds().split(","))
 377:                 .filter(StringUtils::isNotBlank).map(Integer::parseInt).collect(Collectors.toList());
 378:         return questionnaireService.findQuestionIdByQuestionnaireIds(exercise.getShId(), questionnaireIds);
 379:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=unfinishRecord(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L125-L132 incomingBranch=None
```java
 125:     @Override
 126:     public XhyExerciseRecord unfinishRecord(Long userId, Long exerciseId) {
 127:         ZPExample example = new ZPExample(XhyExerciseRecord.class);
 128:         example.or().andEqualTo("userId", userId).andEqualTo("exerciseId", exerciseId)
 129:                 .andEqualTo("deleted", 0).andIsNull("finishTime");
 130:         example.setOrderByClause("create_time desc");
 131:         return recordMapper.selectByExampleLimitOne(example);
 132:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=startExercise(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L186-L209 incomingBranch=L142 if (record == null)
```java
 186:     @Override
 187:     public XhyExerciseRecord startExercise(Long userId, Long exerciseId) {
 188:         XhyExerciseRecord unfinished = unfinishRecord(userId, exerciseId);
 189:         AssertUtils.error(unfinished != null, "有未结束的记录，请先结束后开启新的练习！");
 190:         XhyExercise exercise = exerciseMapper.selectByPrimaryKey(exerciseId);
 191:         if (!exercise.getOpenOn()) {
 192:             throw new ValidateException("暂不支持练习！");
 193:         }
 194:         if (isPaperSource(exercise)) {
 195:             if (StringUtils.isBlank(exercise.getPaperIds())) {
 196:                 throw new ValidateException("请先配置练习试卷！");
 197:             }
 198:         } else if (StringUtils.isBlank(exercise.getQuestionnaireIds())) {
 199:             throw new ValidateException("未配置刷题题库！");
 200:         }
 201:         XhyExerciseRecord record = new XhyExerciseRecord();
 202:         record.setExerciseId(exerciseId);
 203:         record.setUserId(userId);
 204:         record.setId(SequenceUtils.getLongSequence());
 205:         record.setShId(exercise.getShId());
 206:         record.setCreateTime(new Date());
 207:         recordMapper.insertSelective(record);
 208:         return record;
 209:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=getMyExerciseQuestionIds(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L275-L289 incomingBranch=None
```java
 275:     public List<Integer> getMyExerciseQuestionIds(Integer shId, Long recordId, Boolean correct){
 276:         ZPExample example = new ZPExample(XhyQuestionExercise.class);
 277:         Example.Criteria criteria = example.and().andEqualTo("shId", shId)
 278:                 .andEqualTo("recordId", recordId)
 279:                 .andEqualTo("deleted", false);
 280:         if(correct != null){
 281:             criteria.andEqualTo("correct", correct);
 282:         }else{
 283:             criteria.andIsNull("correct");
 284:         }
 285:         example.selectProperties("questionId");
 286:         example.setDistinct(true);
 287:         List<XhyQuestionExercise> list = questionExerciseMapper.selectByExample(example);
 288:         return list.isEmpty() ? null : list.stream().map(XhyQuestionExercise::getQuestionId).collect(Collectors.toList());
 289:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.ExerciseServiceImpl sig=isPaperSource(com.shy.db.entity.XhyExercise) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L332-L334 incomingBranch=None
```java
 332:     private boolean isPaperSource(XhyExercise exercise) {
 333:         return exercise != null && exercise.getSourceType() != null && exercise.getSourceType() == 1;
 334:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.ExerciseServiceImpl sig=resolveExercisePaperId(com.shy.db.entity.XhyExercise,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L336-L348 incomingBranch=L368 if (isPaperSource(exercise))
```java
 336:     private Long resolveExercisePaperId(XhyExercise exercise, Long paperId) {
 337:         List<Long> configured = parsePaperIds(exercise.getPaperIds());
 338:         AssertUtils.error(CollUtil.isEmpty(configured), "请先配置练习试卷！");
 339:         List<Long> distinctIds = configured.stream().distinct().collect(Collectors.toList());
 340:         Long selected = paperId;
 341:         if (selected == null || selected <= 0) {
 342:             AssertUtils.error(distinctIds.size() != 1, "请选择练习试卷！");
 343:             selected = distinctIds.get(0);
 344:         }
 345:         AssertUtils.error(!distinctIds.contains(selected), "所选试卷不属于本次练习！");
 346:         AssertUtils.error(examPaperService.getById(selected, exercise.getShId()) == null, "试卷不存在或已删除，请联系秘书处！");
 347:         return selected;
 348:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.ExamPaperServiceImpl sig=listQuestionIdsInPaperOrder(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L424-L452 incomingBranch=L368 if (isPaperSource(exercise))
```java
 424:     @Override
 425:     public List<Integer> listQuestionIdsInPaperOrder(Integer shId, List<Long> paperIds) {
 426:         if (shId == null || CollUtil.isEmpty(paperIds)) {
 427:             return new ArrayList<>();
 428:         }
 429:         List<Long> orderedIds = paperIds.stream().filter(id -> id != null && id > 0).collect(Collectors.toList());
 430:         if (orderedIds.isEmpty()) {
 431:             return new ArrayList<>();
 432:         }
 433:         Set<Long> aliveIds = getByIds(orderedIds, shId).stream().map(ZpExamPaper::getId).collect(Collectors.toSet());
 434:         if (aliveIds.isEmpty()) {
 435:             return new ArrayList<>();
 436:         }
 437:         ZPExample example = new ZPExample(ZpExamPaperQuestion.class);
 438:         example.and().andEqualTo("shId", shId).andIn("paperId", new ArrayList<>(aliveIds));
 439:         Map<Long, List<Integer>> questionIdsByPaper = examPaperQuestionMapper.selectByExample(example).stream()
 440:                 .filter(row -> row.getQuestionId() != null)
 441:                 .collect(Collectors.groupingBy(ZpExamPaperQuestion::getPaperId,
 442:                         Collectors.collectingAndThen(Collectors.toList(), rows -> rows.stream()
 443:                                 .sorted(Comparator.comparing(ZpExamPaperQuestion::getSortOrder, Comparator.nullsLast(Integer::compareTo))
 444:                                         .thenComparing(ZpExamPaperQuestion::getId, Comparator.nullsLast(Long::compareTo)))
 445:                                 .map(ZpExamPaperQuestion::getQuestionId)
 446:                                 .collect(Collectors.toList()))));
 447:         return orderedIds.stream()
 448:                 .map(questionIdsByPaper::get)
 449:                 .filter(Objects::nonNull)
 450:                 .flatMap(List::stream)
 451:                 .collect(Collectors.toList());
 452:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=findQuestionIdByQuestionnaireIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2114-L2122 incomingBranch=None
```java
2114:     @Override
2115:     public List<Integer> findQuestionIdByQuestionnaireIds(Integer shId, List<Integer> questionnaireIds) {
2116:         ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
2117:         example.and().andEqualTo("shId", shId).andIn("questionnaireId", questionnaireIds).andEqualTo("deleted", false);
2118:         example.setOrderByClause(" id ");
2119:         example.selectProperties("id");
2120:         List<TkQuestionnaireQuestions> list = questionsMapper.selectByExample(example);
2121:         return list.isEmpty() ? null : list.stream().map(TkQuestionnaireQuestions::getId).collect(Collectors.toList());
2122:     }
```

### [12] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L142 if (record == null)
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

### [13] role=service depth=5 class=com.shy.db.service.impl.ExerciseServiceImpl sig=parsePaperIds(java.lang.String) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L321-L326 incomingBranch=L368 if (isPaperSource(exercise))
```java
 321:     private List<Long> parsePaperIds(String paperIds) {
 322:         if (StringUtils.isBlank(paperIds)) {
 323:             return null;
 324:         }
 325:         return Arrays.stream(paperIds.split(",")).filter(StringUtils::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
 326:     }
```

### [14] role=service depth=5 class=com.shy.db.service.impl.ExamPaperServiceImpl sig=getById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L88-L98 incomingBranch=L368 if (isPaperSource(exercise))
```java
  88:     @Override
  89:     public ZpExamPaper getById(Long paperId, Integer shId) {
  90:         if (paperId == null || paperId == 0) {
  91:             return null;
  92:         }
  93:         ZpExamPaper paper = examPaperMapper.selectByPrimaryKey(paperId);
  94:         if (paper == null || Boolean.TRUE.equals(paper.getDeleted()) || !Objects.equals(paper.getShId(), shId)) {
  95:             return null;
  96:         }
  97:         return paper;
  98:     }
```

### [15] role=service depth=5 class=com.shy.db.service.impl.ExamPaperServiceImpl sig=getByIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L100-L114 incomingBranch=L368 if (isPaperSource(exercise))
```java
 100:     @Override
 101:     public List<ZpExamPaper> getByIds(List<Long> paperIds, Integer shId) {
 102:         if (CollUtil.isEmpty(paperIds) || shId == null) {
 103:             return new ArrayList<>();
 104:         }
 105:         List<Long> validIds = paperIds.stream().filter(id -> id != null && id > 0)
 106:                 .distinct().collect(Collectors.toList());
 107:         List<ZpExamPaper> papers = new ArrayList<>();
 108:         for (List<Long> batchIds : Lists.partition(validIds, CallerStackUtil.DEFAULT_BATCH_SIZE)) {
 109:             ZPExample example = new ZPExample(ZpExamPaper.class);
 110:             example.and().andIn("id", batchIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
 111:             papers.addAll(examPaperMapper.selectByExample(example));
 112:         }
 113:         return papers;
 114:     }
```

### [16] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L142 if (record == null)
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [17] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```
