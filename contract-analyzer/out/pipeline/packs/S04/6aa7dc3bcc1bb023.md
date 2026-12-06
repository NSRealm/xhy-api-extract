# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::6aa7dc3bcc1bb023`
- routeId: `6aa7dc3bcc1bb023`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/form/savePageAnswers`
- resolvedPath: `/mms/form/savePageAnswers`
- controller: `MmsFormController`
- handlerSignature: `com.shy.mms.controller.MmsFormController#savePageAnswers(com.shy.common.bo.PageFieldBo)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java`
- handlerSummary: 保存单份答案
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| answers | body | com.shy.common.bo.PageFieldBo | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1891`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2979`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, zp_questionnaire
- tablesWritten: xhy_form_answer

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L2972 if (formAnswer.getId() == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2975 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKeyWithTenant(formAnswer.getId(),pageAnswers.getShId()) | branch=L2972 else !(formAnswer.getId() == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2978 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(formAnswer,answerExample) | branch=L2972 else !(formAnswer.getId() == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2985 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #4 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2264 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!isAllowModify(questionnaire),"该问卷不允许修改已提交记录") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1891
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2972 else !(formAnswer.getId() == null) | snippet=AssertUtils.error(exist == null || !Objects.equals(exist.getFormId(),pageAnswers.getFormId()) || !Objects.equals(exist.getPageId(),pageAnswers.getPageId()) || !... | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2979
- #3 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #7 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #9 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=savePageAnswers(com.shy.common.bo.PageFieldBo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2961

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=49 | reason=LLM 源码切片仅保留前 24/49 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2975；branch=L2972 if (formAnswer.getId() == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(formAnswer,answerExample) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2985；branch=L2972 else !(formAnswer.getId() == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsFormController sig=savePageAnswers(com.shy.common.bo.PageFieldBo) file=xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L152-L159 incomingBranch=None
```java
 152:     @Operation(summary="保存单份答案")
 153:     @PostMapping("savePageAnswers")
 154:     @Idempotent
 155:     public Object savePageAnswers(@RequestBody @Validated PageFieldBo answers) {
 156:         questionnaireService.checkRecordModifiable(answers.getShId(), answers.getFormId(), answers.getRecordId());
 157:         Long ansId = formService.savePageAnswers(answers);
 158:         return ResponseUtil.ok(ansId);
 159:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=checkRecordModifiable(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1882-L1892 incomingBranch=None
```java
1882:     @Override
1883:     public void checkRecordModifiable(Integer shId, Long formId, Long recordId) {
1884:         if (formId == null || recordId == null) {
1885:             return;
1886:         }
1887:         TkQuestionnaire questionnaire = getByFormId(shId, formId);
1888:         if (questionnaire == null) {
1889:             return;
1890:         }
1891:         AssertUtils.error(!isAllowModify(questionnaire), "该问卷不允许修改已提交记录");
1892:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=savePageAnswers(com.shy.common.bo.PageFieldBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2960-L2989 incomingBranch=None
```java
2960:     @Override
2961:     @Transactional(rollbackFor = Exception.class)
2962:     public Long savePageAnswers(PageFieldBo pageAnswers) {
2963:         XhyFormAnswer formAnswer = new XhyFormAnswer();
2964:         BeanUtils.copyProperties(pageAnswers, formAnswer);
2965:         formAnswer.setAnswers(pageAnswers.getFields());
2966:         List<XhyFormField> fieldDefs = getFields(pageAnswers.getShId(), pageAnswers.getFormId(), false);
2967:         mergeFieldDefsIntoAnswers(formAnswer.getAnswers(), fieldDefs);
2968:         recalcStatisticsFields(formAnswer.getAnswers(), fieldDefs, pageAnswers.getShId(), pageAnswers.getRecordId());
2969:         Map<String, List<FormAnswerItem>> answerMap = formAnswer.assembleAnswerMap();
2970:         formAnswer.setAnswer(answerMap);
2971:         formAnswer.setUpdateTime(new Date());
2972:         if (formAnswer.getId() == null) {
2973:             formAnswer.setCreateTime(new Date());
2974:             formAnswer.setId(SequenceUtils.getLongSequence());
2975:             answerMapper.insertSelective(formAnswer);
2976:         } else {
2977:             // 编辑答案前按 id + shId 校验归属，并确认表单/页面/记录一致，避免跨租户改写
2978:             XhyFormAnswer exist = answerMapper.selectByPrimaryKeyWithTenant(formAnswer.getId(), pageAnswers.getShId());
2979:             AssertUtils.error(exist == null
2980:                     || !Objects.equals(exist.getFormId(), pageAnswers.getFormId())
2981:                     || !Objects.equals(exist.getPageId(), pageAnswers.getPageId())
2982:                     || !Objects.equals(exist.getRecordId(), pageAnswers.getRecordId()), "未找到表单答案！");
2983:             ZPExample answerExample = new ZPExample(XhyFormAnswer.class);
2984:             answerExample.or().andEqualTo("id", formAnswer.getId()).andEqualTo("shId", pageAnswers.getShId());
2985:             answerMapper.updateByExampleSelective(formAnswer, answerExample);
2986:         }
2987: 
2988:         return formAnswer.getId();
2989:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getByFormId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2260-L2265 incomingBranch=None
```java
2260:     @Override
2261:     public TkQuestionnaire getByFormId(Integer shId, Long formId) {
2262:         ZPExample example = new ZPExample(TkQuestionnaire.class);
2263:         example.or().andEqualTo("shId", shId).andEqualTo("formId", formId);
2264:         return questionnaireMapper.selectByExampleLimitOne(example);
2265:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=isAllowModify(com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L393-L399 incomingBranch=None
```java
 393:     /**
 394:      * 是否允许修改/删除已提交记录。
 395:      * 与「只允许提交一次」（cover）互不排斥；空值按允许处理，兼容历史数据。
 396:      */
 397:     private boolean isAllowModify(TkQuestionnaire questionnaire) {
 398:         return !Boolean.FALSE.equals(questionnaire.getAllowModify());
 399:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=mergeFieldDefsIntoAnswers(java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4788-L4806 incomingBranch=None
```java
4788:     private void mergeFieldDefsIntoAnswers(List<FormFieldBo> answers, List<XhyFormField> fieldDefs) {
4789:         if (CollUtil.isEmpty(answers) || CollUtil.isEmpty(fieldDefs)) {
4790:             return;
4791:         }
4792:         Map<Long, XhyFormField> defMap = fieldDefs.stream()
4793:                 .collect(Collectors.toMap(XhyFormField::getId, Function.identity(), (a, b) -> a));
4794:         answers.forEach(answer -> {
4795:             XhyFormField def = defMap.get(answer.getId());
4796:             if (def == null) {
4797:                 return;
4798:             }
4799:             if (StringUtils.isBlank(answer.getParamType())) {
4800:                 answer.setParamType(def.getParamType());
4801:             }
4802:             if (answer.getFormParamLimit() == null) {
4803:                 answer.setFormParamLimit(def.getFormParamLimit());
4804:             }
4805:         });
4806:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=recalcStatisticsFields(java.util.List,java.util.List,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4808-L4821 incomingBranch=None
```java
4808:     /**
4809:      * 先算子表单每一行（含行内同级引用），再按当前 recordId 做 sum/avg，最后算本级自动计算。
4810:      * 预览请求里带了子表单行就用请求值，否则按 recordId + 子表单 formId 读已保存答案。
4811:      */
4812:     private void recalcStatisticsFields(List<FormFieldBo> answers, List<XhyFormField> fieldDefs, Integer shId, Long recordId) {
4813:         if (CollUtil.isEmpty(answers) || CollUtil.isEmpty(fieldDefs)) {
4814:             return;
4815:         }
4816:         mergeFieldDefsIntoAnswers(answers, fieldDefs);
4817:         Map<Long, BigDecimal> sumByField = new HashMap<>();
4818:         Map<Long, BigDecimal> avgByField = new HashMap<>();
4819:         fillSubFormAggregates(answers, fieldDefs, shId, recordId, sumByField, avgByField);
4820:         applyStatistics(answers, fieldDefs, sumByField, avgByField);
4821:     }
```

### [9] role=other depth=2 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=assembleAnswerMap() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L48-L142 incomingBranch=None
```java
  48:     /**
  49:      * 根据是否为会员相关表单，组装并返回表单答案的映射集合
  50:      * 此方法主要用于处理表单数据，通过反射机制获取当前对象的字段信息，并结合表单答案数据，
  51:      * 生成一个映射集合，其中键为表单字段ID，值为该字段的答案列表
  52:      *
  53:      * @return 返回一个Map，其中包含表单字段ID与答案列表的映射
  54:      */
  55:     default Map<String, List<FormAnswerItem>> assembleAnswerMap(){
  56:         // 通过反射获取当前类的所有字段
  57:         Class<? extends BizFormDtoToFieldAnswer> clazz = this.getClass();
  58:         Field[] fields = ReflectUtil.getFields(clazz);
  59: 
  60:         // 获取表单答案列表
  61:         List<FormFieldBo> formAnswers = getFormAnswers();
  62:         // 创建一个映射集合，用于存放表单字段ID与答案列表的对应关系
  63:         Map<String, List<FormAnswerItem>> answerMap = new HashMap<>();
  64:         if (formAnswers != null) {
  65:             formAnswers.forEach(e -> {
  66:                 if (CollUtil.isNotEmpty(e.getAnswerItems()) && FormFieldTypeEnum.DATE.getCode().equals(e.getParamType())) {
  67:                     e.getAnswerItems().forEach(a -> a.setAnswer(a.getAnswer().replace('/', '-')));
  68:                 }
  69:             });
  70:             // 根据是否为会员相关表单，将表单答案流转换为字段ID与答案列表的映射，并合并到answerMap中
  71:             Map<String, List<FormAnswerItem>> fieldAnswerMap = formAnswers.stream().collect(Collectors
  72:                     .toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a));
  73:             answerMap.putAll(fieldAnswerMap);
  74:         }
  75:         //如果不需要合并实体类中的属性值，直接返回answerMap
  76:         if (!needAssemblePropertyAnswerMap()) {
  77:             return answerMap;
  78:         }
  79: 
  80:         // 获取实体对象中的所有属性，并转换为表单字段和答案的集合
  81:         Map<String, List<FormAnswerItem>> propertyValueMap = Arrays.stream(fields)
  82:                 // 过滤掉带有Ignore注解的字段或带有BizField注解的字段
  83:                 .filter(e -> !e.isAnnotationPresent(Ignore.class) && !e.isAnnotationPresent(BizField.class))
  84:                 .map(e -> {
  85:                     // 设置字段可访问
  86:                     e.setAccessible(true);
  87:                     try {
  88:                         Object val = e.get(this); // 获取字段值
  89:                         // 如果字段值为空，则跳过当前字段
  90:                         if (val == null) {
  91:                             return null;
  92:                         }
  93:                         // 如果属性ID映射中不存在当前字段名，则记录错误并跳过
  94:                         if (PROPERTY_ID_MAP.get(e.getName()) == null) {
  95:                             return null;
  96:                         }
  97:                         FormFieldBo formFieldBo = new FormFieldBo();
  98:                         formFieldBo.setFieldProperty(e.getName()); // 设置字段名称
  99:                         formFieldBo.setId(PROPERTY_ID_MAP.get(e.getName())); // 设置字段ID
 100:                         //如果表单答案中存在当前字段ID的答案项，则跳过
 101:                         if (answerMap.containsKey(formFieldBo.getId().toString())) {
 102:                             return null;
 103:                         }
 104:                         List<FormAnswerItem> answerItems = new ArrayList<>(); // 答案项列表
 105:                         // 根据字段类型处理字段值
 106:                         if (e.getType().equals(Date.class)) {
 107:                             // 处理日期类型字段
 108:                             String ans = DateUtils.formatDate(((Date) val), "yyyy-MM-dd");
 109:                             FormAnswerItem item = new FormAnswerItem();
 110:                             item.setAnswer(ans);
 111:                             answerItems.add(item);
 112:                         } else if (e.getType().equals(LocalDate.class)) {
 113:                             // 处理LocalDate类型字段
 114:                             String ans = LocalDateTimeUtil.format(((LocalDate) val), "yyyy-MM-dd");
 115:                             FormAnswerItem item = new FormAnswerItem();
 116:                             item.setAnswer(ans);
 117:                             answerItems.add(item);
 118:                         } else {
 119:                             // 处理其他基本类型字段
 120:                             FormAnswerItem item = new FormAnswerItem();
 121:                             // 对特定字段名进行特殊值转换
 122:                             if (StaticFieldPool.GENDER.getFieldProperty().equals(e.getName())) {
 123:                                 item.setAnswer(GenderEnum.getByGender(val.toString()));
 124:                                 item.setBizValue(val.toString());
 125:                             } else {
 126:                                 item.setAnswer(val.toString());
 127:                             }
 128:                             answerItems.add(item);
 129:                         }
 130:                         formFieldBo.setAnswerItems(answerItems); // 设置答案项列表
 131:                         return formFieldBo;
 132:                     } catch (IllegalAccessException ex) {
 133:                         logger.error(ex.getMessage());
 134:                     }
 135:                     return null;
 136:                 })
 137:                 .filter(Objects::nonNull)
 138:                 .collect(Collectors.toMap(e -> e.getId().toString(), FormFieldBo::getAnswerItems, (a, b) -> a));
 139:         // 将实体对象的属性值映射合并到答案映射中
 140:         answerMap.putAll(propertyValueMap);
 141:         return answerMap;
 142:     }
```

### [10] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L2972 if (formAnswer.getId() == null)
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

### [11] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=fillSubFormAggregates(java.util.List,java.util.List,java.lang.Integer,java.lang.Long,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4823-L4861 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=applyStatistics(java.util.List,java.util.List,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4951-L4989 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=other depth=3 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=getFormAnswers() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L34-L38 incomingBranch=None
```java
  34:     /**
  35:      * 获取当前对象的表单答案列表。
  36:      * @return 表单答案列表
  37:      */
  38:     List<FormFieldBo> getFormAnswers();
```

### [15] role=other depth=3 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=needAssemblePropertyAnswerMap() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L40-L46 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L2972 if (formAnswer.getId() == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=collectAggFieldIds(java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4863-L4874 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=listFieldsByIds(java.lang.Integer,java.util.Collection) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5105-L5112 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=groupFieldsByFormId(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5123-L5129 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=listFieldsByFormIds(java.lang.Integer,java.util.Collection) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5114-L5121 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=readRequestSubRows(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4876-L4894 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=loadSubFormRows(java.lang.Integer,java.lang.Long,java.util.List,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4896-L4924 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
