# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::28bacecd4d54c69a`
- routeId: `28bacecd4d54c69a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/server/form/getMergedSubFormFieldAnswers`
- resolvedPath: `/server/form/getMergedSubFormFieldAnswers`
- controller: `FormServer`
- handlerSignature: `com.shy.server.FormServer#getMergedSubFormFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/FormServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| refFormId | queryOrForm | java.lang.Long | True |  |  |
| recordIds | body | java.util.List<java.lang.Long> | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, xhy_global_form_config
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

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
- 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.FormServer sig=getMergedSubFormFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-api/src/main/java/com/shy/server/FormServer.java#L217-L220 incomingBranch=None
```java
 217:     @PostMapping("getMergedSubFormFieldAnswers")
 218:     public Map<Long, Map<Long, List<FormAnswerItem>>> getMergedSubFormFieldAnswers(@RequestParam Integer shId, @RequestParam Long refFormId, @RequestBody List<Long> recordIds) {
 219:         return formService.getMergedSubFormFieldAnswers(shId, refFormId, recordIds);
 220:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=getMergedSubFormFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4054-L4066 incomingBranch=None
```java
4054:     @Override
4055:     public Map<Long, Map<Long, List<FormAnswerItem>>> getMergedSubFormFieldAnswers(Integer shId, Long refFormId, List<Long> recordIds) {
4056:         List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, refFormId, recordIds);
4057:         Map<Long, List<XhyFormAnswer>> recordMap = answerList.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId));
4058:         return recordMap.entrySet().stream()
4059:                 .collect(Collectors.toMap(Map.Entry::getKey, e -> {
4060:                     List<FormFieldBo> fieldAnswers = e.getValue().stream()
4061:                             .filter(a -> a.getAnswers() != null)
4062:                             .flatMap(a -> a.getAnswers().stream())
4063:                             .collect(Collectors.toList());
4064:                     return FormAnswerUtils.toFieldAnswerMap(FormAnswerUtils.mergeSubFormFieldAnswers(fieldAnswers));
4065:                 }));
4066:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226 incomingBranch=None
```java
6203:     @Override
6204:     public List<XhyFormAnswer> getAnsByRecordIds(Integer shId, Long formId, List<Long> recordId) {
6205:         if (CollUtil.isEmpty(recordId)) {
6206:             return new ArrayList<>(0);
6207:         }
6208:         //看当前表单是否引用自字段池，如果是的话，表单答案的formId为poolForm
6209:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
6210:         Long poolForm = formConfig.subjectPoolForm(formId);
6211: 
6212:         // 分批按 recordId 查后合并（去重/批大小/告警由 BatchExecutor 处理），避免超长 IN 触发全表扫
6213:         List<XhyFormAnswer> answers = BatchExecutor.batch(log, recordId, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
6214:             ZPExample example = new ZPExample(XhyFormAnswer.class);
6215:             example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andIn("recordId", batch)
6216:                     .andEqualTo("deleted", 0);
6217:             example.setOrderByClause("idx asc");
6218:             return answerMapper.selectByExample(example);
6219:         });
6220:         // 分批会打乱批间顺序，按 idx 恢复原排序
6221:         answers.sort(Comparator.comparing(XhyFormAnswer::safeIdx));
6222: 
6223:         List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(shId, formId);
6224:         answers.forEach(e -> e.trans2Answers(fields));
6225:         return answers;
6226:     }
```

### [4] role=other depth=2 class=com.shy.common.util.FormAnswerUtils sig=toFieldAnswerMap(java.util.List) file=xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L67-L73 incomingBranch=None
```java
  67:     public static Map<Long, List<FormAnswerItem>> toFieldAnswerMap(List<FormFieldBo> mergedFields) {
  68:         if (CollUtil.isEmpty(mergedFields)) {
  69:             return Collections.emptyMap();
  70:         }
  71:         return mergedFields.stream()
  72:                 .collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, (a, b) -> a));
  73:     }
```

### [5] role=other depth=2 class=com.shy.common.util.FormAnswerUtils sig=mergeSubFormFieldAnswers(java.util.List) file=xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L49-L65 incomingBranch=None
```java
  49:     /**
  50:      * 合并子表单多份(idx)字段答案，与表单导出 {@code FormServiceImpl#getSubAnswers} 逻辑一致
  51:      */
  52:     public static List<FormFieldBo> mergeSubFormFieldAnswers(List<FormFieldBo> fieldAnswers) {
  53:         if (CollUtil.isEmpty(fieldAnswers)) {
  54:             return Collections.emptyList();
  55:         }
  56:         Map<Long, List<FormFieldBo>> subAnsMap = fieldAnswers.stream()
  57:                 .collect(Collectors.groupingBy(FormFieldBo::getId));
  58:         return subAnsMap.values().stream().map(e -> {
  59:             FormFieldBo formFieldBo = e.get(0);
  60:             List<FormAnswerItem> allAnswerItems = e.stream()
  61:                     .flatMap(a -> a.getAnswerItems().stream()).collect(Collectors.toList());
  62:             formFieldBo.setAnswerItems(allAnswerItems);
  63:             return formFieldBo;
  64:         }).sorted(Comparator.comparingInt(FormFieldBo::getSortOrder)).collect(Collectors.toList());
  65:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [7] role=component depth=3 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=None
```java
  30:     /**
  31:      * 取表单的全部字段（含协会级 shId=0 的系统字段）；与原 FormServiceImpl#getFormAllFields 逐字一致
  32:      */
  33:     public List<XhyFormField> getFormAllFields(Integer shId, Long formId) {
  34:         ZPExample example = new ZPExample(XhyFormField.class);
  35:         example.or().andIn("shId", Arrays.asList(shId, 0)).andEqualTo("formId", formId);
  36:         List<XhyFormField> formFields = fieldMapper.selectByExample(example);
  37:         fillOptionCounter(formFields);
  38:         return formFields;
  39:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [9] role=component depth=4 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=None
```java
  41:     /**
  42:      * 回填选项计数（存 redis）；与原 FormServiceImpl#fillOptionCounter 逐字一致（异常静默吞掉）
  43:      */
  44:     public void fillOptionCounter(List<XhyFormField> formFields) {
  45:         try {
  46:             formFields.forEach(e -> {
  47:                 if (e.getCounterEnable() && e.getOption() != null) {
  48:                     e.getOption().forEach(a -> {
  49:                         Object count = redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":" + a.getId());
  50:                         a.setC(count != null ? Integer.parseInt(count.toString()) : null);
  51:                     });
  52:                 }
  53:             });
  54:         }catch (Exception ignored){
  55:         }
  56:     }
```

### [10] role=other depth=5 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L47 if (e.getCounterEnable() && e.getOption() != null)
```java
 134:     /**
 135:      * 普通缓存获取
 136:      *
 137:      * @param key 键
 138:      * @return 值
 139:      */
 140:     public Object get(String key) {
 141:         try {
 142:             return key == null ? null : redisTemplate.opsForValue().get(key);
 143:         } finally {
 144:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 145:         }
 146:     }
```
