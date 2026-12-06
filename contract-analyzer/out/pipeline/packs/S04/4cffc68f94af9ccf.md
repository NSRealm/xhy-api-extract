# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::4cffc68f94af9ccf`
- routeId: `4cffc68f94af9ccf`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/form/{id}/deleteAnswer`
- resolvedPath: `/mms/form/{id}/deleteAnswer`
- controller: `MmsFormController`
- handlerSignature: `com.shy.mms.controller.MmsFormController#deleteAnswer(java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java`
- handlerSummary: 根据id删除用户答案
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | path | java.lang.Long | True |  |  |
| formId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form, xhy_form_answer, xhy_form_field
- tablesWritten: xhy_form_answer

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1242 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(answerList) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1264 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=deleteAnswer(java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1240

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#2 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#3 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1294 if (diff < 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1294 if (diff < 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1294 if (diff < 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(answerList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1264

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsFormController sig=deleteAnswer(java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L123-L129 incomingBranch=None
```java
 123:     @Operation(summary = "根据id删除用户答案")
 124:     @PostMapping("/{id}/deleteAnswer")
 125:     @Idempotent
 126:     public Object deleteAnswer(@PathVariable("id") Long recordId, @RequestUser Long formId) {
 127:         formService.deleteAnswer(recordId, formId);
 128:         return ResponseUtil.ok();
 129:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=deleteAnswer(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1239-L1265 incomingBranch=None
```java
1239:     @Override
1240:     @Transactional(rollbackFor = Exception.class)
1241:     public void deleteAnswer(Long recordId, Long formId) {
1242:         XhyForm form = formMapper.selectByPrimaryKey(formId);
1243:         if (form == null) {
1244:             return;
1245:         }
1246:         List<XhyFormField> fields = getFields(form.getShId(), formId, false);
1247:         List<Long> subFormIds = fields.stream().filter(e -> Objects.equals(FormFieldTypeEnum.SUB_FORM.getCode(), e.getParamType()))
1248:                 .map(XhyFormField::getRefForm).collect(Collectors.toList());
1249:         List<XhyFormAnswer> subAnswers = getAnswerByFormIds(form.getShId(), subFormIds, recordId);
1250: 
1251:         List<XhyFormAnswer> answerList = getAnsByRecordId(formId, recordId);
1252:         if (answerList.isEmpty()) {
1253:             return;
1254:         }
1255:         //恢复选项计数
1256:         recoverOptionCounter(answerList, formId);
1257:         //删除答案/子表单答案
1258:         answerList.addAll(subAnswers);
1259:         answerList.forEach(e -> {
1260:             e.setDeleted(true);
1261:             e.setAnswers(null);
1262:             e.setUpdateTime(new Date());
1263:         });
1264:         answerMapper.batchUpdateSelective(answerList);
1265:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getAnswerByFormIds(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6695-L6705 incomingBranch=None
```java
6695:     private List<XhyFormAnswer> getAnswerByFormIds(Integer shId, List<Long> formIds, Long recordId) {
6696:         if (formIds.isEmpty()) {
6697:             return Collections.emptyList();
6698:         }
6699:         ZPExample example = new ZPExample(XhyFormAnswer.class);
6700:         example.or().andEqualTo("shId", shId).andEqualTo("recordId", recordId)
6701:                 .andIn("formId", formIds).andEqualTo("deleted", 0);
6702:         //子表单题内的多个条目同样按序号展示，历史数据存在序号为空、为0或重复的行，用行标识兜底
6703:         example.setOrderByClause("idx asc, id asc");
6704:         return answerMapper.selectByExample(example);
6705:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272 incomingBranch=None
```java
1267:     private List<XhyFormAnswer> getAnsByRecordId(Long formId, Long recordId) {
1268:         ZPExample example = new ZPExample(XhyFormAnswer.class);
1269:         example.or().andEqualTo("formId", formId).andEqualTo("recordId", recordId)
1270:                 .andEqualTo("deleted", 0);
1271:         return answerMapper.selectByExample(example);
1272:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=recoverOptionCounter(java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1274-L1280 incomingBranch=None
```java
1274:     private void recoverOptionCounter(List<XhyFormAnswer> answerList, Long formId) {
1275:         if(CommonUtil.collectionIsNotNull(answerList)){
1276:             Integer shId = answerList.get(0).getShId();
1277:             Map<Long, XhyFormField> fieldMap = getFieldMap(shId, formId);
1278:             dealOptionCounter(fieldMap, answerList, Collections.emptyList());
1279:         }
1280:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldMap(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6504-L6507 incomingBranch=L1275 if (CommonUtil.collectionIsNotNull(answerList))
```java
6504:     private Map<Long, XhyFormField> getFieldMap(Integer shId, Long formId) {
6505:         List<XhyFormField> fieldList = getFields(shId, formId, false);
6506:         return fieldList.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
6507:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(java.util.Map,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4307-L4321 incomingBranch=L1275 if (CommonUtil.collectionIsNotNull(answerList))
```java
4307:     private void dealOptionCounter(Map<Long,XhyFormField> fieldMap, List<XhyFormAnswer> oldAnswers, List<FormFieldBo> newAnswers) {
4308:         List<XhyFormField> counterFields = fieldMap.values().stream().filter(XhyFormField::getCounterEnable).collect(Collectors.toList());
4309:         if (counterFields.isEmpty()) {
4310:             return;
4311:         }
4312:         Map<Long, List<FormAnswerItem>> oldAnsItemMap = oldAnswers.stream().peek(e -> e.trans2Answers(new ArrayList<>(fieldMap.values())))
4313:                 .flatMap(e -> e.getAnswers().stream())
4314:                 .collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, this::mergeAnswer));
4315:         Map<Long, List<FormAnswerItem>> ansItemMap = newAnswers.stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, this::mergeAnswer));
4316:         counterFields.forEach(e -> {
4317:             List<FormAnswerItem> oldAns = oldAnsItemMap.getOrDefault(e.getId(), new ArrayList<>());
4318:             List<FormAnswerItem> newAns = ansItemMap.getOrDefault(e.getId(), new ArrayList<>());
4319:             dealOptionCounter(e, oldAns, newAns);
4320:         });
4321:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=None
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

### [11] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309 incomingBranch=L1275 if (CommonUtil.collectionIsNotNull(answerList))
```java
1282:     private void dealOptionCounter(XhyFormField field, List<FormAnswerItem> oldAnswers, List<FormAnswerItem> newAnswers) {
1283:         if (!field.getCounterEnable() || CollUtil.isEmpty(field.getOption())) {
1284:             return;
1285:         }
1286:         Map<String, Long> existMap = oldAnswers.stream().collect(Collectors.groupingBy(FormAnswerItem::getBizValue, Collectors.counting()));
1287:         Map<String, Long> newMap = newAnswers.stream().collect(Collectors.groupingBy(FormAnswerItem::getBizValue, Collectors.counting()));
1288:         //先校验数量再更新redis
1289:         for (FormOption formOption : field.getOption()) {
1290:             String key = Constants.FIELD_OPTION_COUNT + field.getId() + ":" + formOption.getId();
1291:             Long inc = existMap.getOrDefault(formOption.getId().toString(),0L);
1292:             Long dec = newMap.getOrDefault(formOption.getId().toString(), 0L) * -1;
1293:             long diff = inc + dec;
1294:             if (diff < 0) {
1295:                 Object count = redisUtil.get(key);
1296:                 AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0, "选项：" + formOption.getT() + "，数量已满！");
1297:             }
1298:         }
1299:         field.getOption().forEach(e -> {
1300:             String key = Constants.FIELD_OPTION_COUNT + field.getId() + ":" + e.getId();
1301:             Long inc = existMap.getOrDefault(e.getId().toString(),0L);
1302:             Long dec = newMap.getOrDefault(e.getId().toString(), 0L) * -1;
1303:             long diff = inc + dec;
1304:             if (diff != 0) {
1305:                 Long cur = redisUtil.incr(key, diff);
1306:                 log.info("=========选项：{},计数：{}", e.getT(), cur);
1307:             }
1308:         });
1309:     }
```

### [12] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=None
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

### [13] role=other depth=5 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L1294 if (diff < 0)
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

### [14] role=other depth=5 class=com.shy.common.util.RedisUtil sig=incr(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213 incomingBranch=L1304 if (diff != 0)
```java
 200:     /**
 201:      * 递增
 202:      *
 203:      * @param key   键
 204:      * @param delta 要增加几(大于0)
 205:      * @return
 206:      */
 207:     public Long incr(String key, long delta) {
 208:         try {
 209:             return redisTemplate.opsForValue().increment(key, delta);
 210:         } finally {
 211:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 212:         }
 213:     }
```
