# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::eee4e3d6fb356ea5`
- routeId: `eee4e3d6fb356ea5`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/form_new/previewStatFields`
- resolvedPath: `/mina/wx/form_new/previewStatFields`
- controller: `WxFormV2Controller`
- handlerSignature: `com.shy.wx.controller.WxFormV2Controller#previewStatFields(com.shy.common.bo.PageFieldBo)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java`
- handlerSummary: 预览统计字段计算结果（不落库）
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| preview | body | com.shy.common.bo.PageFieldBo | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=40 | reason=LLM 源码切片仅保留前 24/40 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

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
- 0

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxFormV2Controller sig=previewStatFields(com.shy.common.bo.PageFieldBo) file=xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L121-L125 incomingBranch=None
```java
 121:     @Operation(summary = "预览统计字段计算结果（不落库）")
 122:     @PostMapping("previewStatFields")
 123:     public Object previewStatFields(@RequestBody @Validated PageFieldBo preview) {
 124:         return ResponseUtil.ok(formService.previewStatFields(preview));
 125:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=previewStatFields(com.shy.common.bo.PageFieldBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3026-L3039 incomingBranch=None
```java
3026:     @Override
3027:     public List<CalculatedFieldVo> previewStatFields(PageFieldBo preview) {
3028:         List<XhyFormField> fieldDefs = getFields(preview.getShId(), preview.getFormId(), false);
3029:         List<FormFieldBo> answers = preview.getFields();
3030:         if (CollUtil.isEmpty(answers)) {
3031:             return Collections.emptyList();
3032:         }
3033:         mergeFieldDefsIntoAnswers(answers, fieldDefs);
3034:         recalcStatisticsFields(answers, fieldDefs, preview.getShId(), preview.getRecordId());
3035:         return answers.stream()
3036:                 .filter(e -> FormFieldTypeEnum.STATISTICS.getCode().equals(e.getParamType()))
3037:                 .map(e -> new CalculatedFieldVo(e.getId(), StringUtils.trimToEmpty(e.getAnswer())))
3038:                 .collect(Collectors.toList());
3039:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=mergeFieldDefsIntoAnswers(java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4788-L4806 incomingBranch=None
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

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=recalcStatisticsFields(java.util.List,java.util.List,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4808-L4821 incomingBranch=None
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

### [6] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=fillSubFormAggregates(java.util.List,java.util.List,java.lang.Integer,java.lang.Long,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4823-L4861 incomingBranch=None
```java
4823:     private void fillSubFormAggregates(List<FormFieldBo> answers, List<XhyFormField> fieldDefs, Integer shId, Long recordId,
4824:                                        Map<Long, BigDecimal> sumByField, Map<Long, BigDecimal> avgByField) {
4825:         Set<Long> aggIds = collectAggFieldIds(answers, fieldDefs);
4826:         if (aggIds.isEmpty() || shId == null) {
4827:             return;
4828:         }
4829:         Map<Long, Long> fieldFormIds = new HashMap<>();
4830:         Set<Long> formIds = new LinkedHashSet<>();
4831:         for (XhyFormField field : listFieldsByIds(shId, aggIds)) {
4832:             if (field.getFormId() == null || !FormFieldTypeEnum.STATISTICS.getCode().equals(field.getParamType())) {
4833:                 continue;
4834:             }
4835:             fieldFormIds.put(field.getId(), field.getFormId());
4836:             formIds.add(field.getFormId());
4837:         }
4838:         if (formIds.isEmpty()) {
4839:             return;
4840:         }
4841:         Map<Long, List<XhyFormField>> defsByForm = groupFieldsByFormId(listFieldsByFormIds(shId, formIds));
4842:         Map<Long, List<List<FormFieldBo>>> requestRows = readRequestSubRows(answers);
4843:         List<Long> dbFormIds = new ArrayList<>();
4844:         for (Long formId : formIds) {
4845:             if (!requestRows.containsKey(formId)) {
4846:                 dbFormIds.add(formId);
4847:             }
4848:         }
4849:         Map<Long, List<List<FormFieldBo>>> dbRows = loadSubFormRows(shId, recordId, dbFormIds, defsByForm);
4850:         for (Long formId : formIds) {
4851:             List<List<FormFieldBo>> rows = requestRows.containsKey(formId)
4852:                     ? requestRows.get(formId) : dbRows.getOrDefault(formId, Collections.emptyList());
4853:             List<Long> targetIds = new ArrayList<>();
4854:             for (Map.Entry<Long, Long> entry : fieldFormIds.entrySet()) {
4855:                 if (formId.equals(entry.getValue())) {
4856:                     targetIds.add(entry.getKey());
4857:                 }
4858:             }
4859:             accumulateSubRows(rows, defsByForm.getOrDefault(formId, Collections.emptyList()), targetIds, sumByField, avgByField);
4860:         }
4861:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=applyStatistics(java.util.List,java.util.List,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4951-L4989 incomingBranch=None
```java
4951:     private void applyStatistics(List<FormFieldBo> answers, List<XhyFormField> fieldDefs,
4952:                                  Map<Long, BigDecimal> sumByField, Map<Long, BigDecimal> avgByField) {
4953:         if (CollUtil.isEmpty(answers)) {
4954:             return;
4955:         }
4956:         mergeFieldDefsIntoAnswers(answers, fieldDefs);
4957:         Map<Long, XhyFormField> defMap = fieldDefs == null ? Collections.emptyMap() : fieldDefs.stream()
4958:                 .collect(Collectors.toMap(XhyFormField::getId, Function.identity(), (left, right) -> left));
4959:         Map<Long, FormFieldBo> statAnswers = new LinkedHashMap<>();
4960:         Map<Long, String> formulas = new HashMap<>();
4961:         Map<Long, Set<Long>> graph = new HashMap<>();
4962:         for (FormFieldBo answer : answers) {
4963:             if (answer == null || answer.getId() == null
4964:                     || !FormFieldTypeEnum.STATISTICS.getCode().equals(answer.getParamType())) {
4965:                 continue;
4966:             }
4967:             String formula = resolveStatFormula(answer, defMap);
4968:             if (StringUtils.isBlank(formula)) {
4969:                 continue;
4970:             }
4971:             statAnswers.put(answer.getId(), answer);
4972:             formulas.put(answer.getId(), formula);
4973:             graph.put(answer.getId(), new HashSet<>(StatFormulaUtil.extractBareFieldIds(formula)));
4974:         }
4975:         Set<Long> statIds = statAnswers.keySet();
4976:         for (Set<Long> deps : graph.values()) {
4977:             deps.retainAll(statIds);
4978:         }
4979:         Map<Long, BigDecimal> values = buildInputNumValueMap(answers);
4980:         List<Long> order = orderStatFields(graph);
4981:         for (Long fieldId : order) {
4982:             writeStatAnswer(statAnswers.get(fieldId), fieldId, formulas.get(fieldId), values, sumByField, avgByField);
4983:         }
4984:         for (Map.Entry<Long, FormFieldBo> entry : statAnswers.entrySet()) {
4985:             if (!order.contains(entry.getKey())) {
4986:                 entry.getValue().setAnswerItems(Collections.singletonList(new FormAnswerItem("0")));
4987:             }
4988:         }
4989:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=None
```java
  81:     @Override
  82:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow, Boolean hiddenSign) {
  83:         // 与 FormServiceImpl#getFields(4 参) 逐字一致
  84:         ZPExample example = new ZPExample(XhyFormField.class);
  85:         Example.Criteria criteria = example.or().andEqualTo("formId", formId).andEqualTo("shId", shId)
  86:                 .andEqualTo("deleted", 0);
  87:         if (onlyShow) {
  88:             criteria.andEqualTo("onShow", 1);
  89:         }
  90:         if(hiddenSign != null && hiddenSign){
  91:             criteria.andNotEqualTo("paramType", FormFieldTypeEnum.HAND_SIGN.getCode());
  92:         }
  93:         example.setOrderByClause("page_id,sort_order");
  94:         List<XhyFormField> formFields = fieldMapper.selectByExample(example);
  95:         formFieldReadSupport.fillOptionCounter(formFields);
  96: 
  97:         return formFields;
  98:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=collectAggFieldIds(java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4863-L4874 incomingBranch=None
```java
4863:     private Set<Long> collectAggFieldIds(List<FormFieldBo> answers, List<XhyFormField> fieldDefs) {
4864:         Map<Long, XhyFormField> defMap = fieldDefs.stream()
4865:                 .collect(Collectors.toMap(XhyFormField::getId, Function.identity(), (left, right) -> left));
4866:         Set<Long> ids = new LinkedHashSet<>();
4867:         for (FormFieldBo answer : answers) {
4868:             if (answer == null || !FormFieldTypeEnum.STATISTICS.getCode().equals(answer.getParamType())) {
4869:                 continue;
4870:             }
4871:             ids.addAll(StatFormulaUtil.extractAggFieldIds(resolveStatFormula(answer, defMap)));
4872:         }
4873:         return ids;
4874:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=listFieldsByIds(java.lang.Integer,java.util.Collection) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5105-L5112 incomingBranch=None
```java
5105:     private List<XhyFormField> listFieldsByIds(Integer shId, Collection<Long> fieldIds) {
5106:         if (shId == null || CollUtil.isEmpty(fieldIds)) {
5107:             return Collections.emptyList();
5108:         }
5109:         ZPExample example = new ZPExample(XhyFormField.class);
5110:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("id", new ArrayList<>(fieldIds));
5111:         return fieldMapper.selectByExample(example);
5112:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=groupFieldsByFormId(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5123-L5129 incomingBranch=None
```java
5123:     private Map<Long, List<XhyFormField>> groupFieldsByFormId(List<XhyFormField> fields) {
5124:         Map<Long, List<XhyFormField>> grouped = new HashMap<>();
5125:         for (XhyFormField field : fields) {
5126:             grouped.computeIfAbsent(field.getFormId(), key -> new ArrayList<>()).add(field);
5127:         }
5128:         return grouped;
5129:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=listFieldsByFormIds(java.lang.Integer,java.util.Collection) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5114-L5121 incomingBranch=None
```java
5114:     private List<XhyFormField> listFieldsByFormIds(Integer shId, Collection<Long> formIds) {
5115:         if (shId == null || CollUtil.isEmpty(formIds)) {
5116:             return Collections.emptyList();
5117:         }
5118:         ZPExample example = new ZPExample(XhyFormField.class);
5119:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("formId", new ArrayList<>(formIds));
5120:         return fieldMapper.selectByExample(example);
5121:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=readRequestSubRows(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4876-L4894 incomingBranch=None
```java
4876:     private Map<Long, List<List<FormFieldBo>>> readRequestSubRows(List<FormFieldBo> answers) {
4877:         Map<Long, List<List<FormFieldBo>>> rowsByForm = new HashMap<>();
4878:         for (FormFieldBo field : answers) {
4879:             if (field == null || field.getRefForm() == null
4880:                     || !FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType())) {
4881:                 continue;
4882:             }
4883:             List<PageFieldBo> subRows = field.getSubFieldAnswers();
4884:             if (subRows == null) {
4885:                 continue;
4886:             }
4887:             List<List<FormFieldBo>> rows = new ArrayList<>();
4888:             for (PageFieldBo row : subRows) {
4889:                 rows.add(row == null || CollUtil.isEmpty(row.getFields()) ? Collections.emptyList() : row.getFields());
4890:             }
4891:             rowsByForm.put(field.getRefForm(), rows);
4892:         }
4893:         return rowsByForm;
4894:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=loadSubFormRows(java.lang.Integer,java.lang.Long,java.util.List,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4896-L4924 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=accumulateSubRows(java.util.List,java.util.List,java.util.List,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4926-L4949 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=resolveStatFormula(com.shy.common.bo.FormFieldBo,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5004-L5011 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=other depth=4 class=com.shy.common.util.StatFormulaUtil sig=extractBareFieldIds(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L47-L56 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=buildInputNumValueMap(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5131-L5151 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=orderStatFields(java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5013-L5054 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=writeStatAnswer(com.shy.common.bo.FormFieldBo,java.lang.Long,java.lang.String,java.util.Map,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4991-L5002 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=5 class=com.shy.common.util.StatFormulaUtil sig=extractAggFieldIds(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L58-L71 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getAnswerByFormIds(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6695-L6705 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
