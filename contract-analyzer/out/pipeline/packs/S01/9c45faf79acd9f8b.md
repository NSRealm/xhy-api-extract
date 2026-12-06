# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9c45faf79acd9f8b`
- routeId: `9c45faf79acd9f8b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/server/form/findByRecordId`
- resolvedPath: `/server/form/findByRecordId`
- controller: `FormServer`
- handlerSignature: `com.shy.server.FormServer#findByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/FormServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| formId | query | java.lang.Long | True |  |  |
| recordId | query | java.lang.Long | False |  |  |
| onlyShow | query | java.lang.Boolean | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_apply_field, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_apply_field | operation=applyFieldMapper.selectByExample(example) | branch=L1654 if (isApply) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | snippet=AssertUtils.error(composite.getFormId() == null,"表单id不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227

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
- 本接口共 6 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.FormServer sig=findByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean) file=xhy-api/src/main/java/com/shy/server/FormServer.java#L143-L146 incomingBranch=None
```java
 143:     @GetMapping("/findByRecordId")
 144:     public List<FormPageBo> findByRecordId(@RequestParam Integer shId, @RequestParam Long formId, Long recordId, @RequestParam Boolean onlyShow) {
 145:         return formService.getPagesWithAnswer(shId, formId, recordId, onlyShow);
 146:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1603-L1617 incomingBranch=None
```java
1603:     @Override
1604:     public List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, Long recordId, boolean onlyShow) {
1605:         //兼容小程序5.0以下，联络人表单
1606:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
1607:         if (Objects.equals(formConfig.getContactForm(), formId)) {
1608:             BizFormRecordIdComposite composite = BizFormRecordIdComposite.builder()
1609:                     .shId(shId)
1610:                     .formId(formConfig.getCompanyMemberForm())
1611:                     .contactIds(Collections.singletonList(recordId))
1612:                     .pageFlag(SubjectEnum.CONTACT_FIELD_FORM)
1613:                     .build();
1614:             return getBizFormAnswers(composite);
1615:         }
1616:         return getPagesWithAnswer(shId, formId, recordId, onlyShow, false);
1617:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getBizFormAnswers(com.shy.common.bo.BizFormRecordIdComposite) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5224-L5238 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
```java
5224:     @Override
5225:     public List<FormPageBo> getBizFormAnswers(BizFormRecordIdComposite composite) {
5226:         Integer shId = composite.getShId();
5227:         AssertUtils.error(composite.getFormId() == null, "表单id不能为空！");
5228:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
5229:         List<XhyFormPage> pageList = getPageList(shId, composite.getFormId());
5230:         List<XhyFormField> fieldList = getFields(shId, composite.getFormId(), composite.isOnlyShow());
5231:         Map<Long, List<XhyFormField>> fieldMap = fieldList.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
5232:         Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, composite.getFormId(), composite.getRecordId());
5233:         return pageList.stream()
5234:                 // 如果请求中指定了页面类型（pageFlag），则只返回对应类型的页面
5235:                 .filter(e -> composite.getPageFlag() == null || Objects.equals(e.getFlag(), composite.getPageFlag().getSubjectType()))
5236:                 .map(e -> buildPageFieldAnswer(shId, composite, e, ansMap, fieldMap.getOrDefault(e.getId(), new ArrayList<>(0)), formConfig))
5237:                 .collect(Collectors.toList());
5238:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1619-L1633 incomingBranch=None
```java
1619:     @Override
1620:     public List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, Long recordId, boolean onlyShow, boolean isApply) {
1621:         List<XhyFormPage> pageList = getPageListWithDefault(shId, formId);
1622: 
1623:         Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, formId, recordId);
1624: 
1625:         Map<Long, List<XhyFormField>> pageFieldMap = dealPageFieldMap(shId, formId, onlyShow, isApply);
1626: 
1627:         return pageList.stream().map(e -> {
1628:             FormPageBo pageBo = new FormPageBo();
1629:             BeanUtils.copyProperties(e, pageBo);
1630:             setPageField(pageBo, ansMap, pageFieldMap);
1631:             return pageBo;
1632:         }).collect(Collectors.toList());
1633:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
```java
 989:     @Override
 990:     public List<XhyFormPage> getPageList(Integer shId, Long formId) {
 991:         ZPExample example = new ZPExample(XhyFormPage.class);
 992:         example.and().andEqualTo("shId", shId).andEqualTo("formId", formId)
 993:                 .andEqualTo("deleted", 0);
 994:         example.setOrderByClause("sort_order");
 995:         return pageMapper.selectByExample(example);
 996:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
```java
1213:     @Override
1214:     public Map<Long, List<XhyFormAnswer>> getAnsByRecordId(Integer shId, Long formId, Long recordId) {
1215:         if (recordId == null) {
1216:             return new HashMap<>(0);
1217:         }
1218:         //看当前表单是否引用自字段池，如果是的话，表单答案的formId为poolForm
1219:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
1220:         Long poolForm = formConfig.subjectPoolForm(formId);
1221: 
1222:         ZPExample example = new ZPExample(XhyFormAnswer.class);
1223:         example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andEqualTo("recordId", recordId)
1224:                 .andEqualTo("deleted", 0);
1225:         //页内多份答案用于界面按顺序展示，历史数据存在序号为空、为0或重复的行，用行标识兜底保证顺序确定
1226:         example.setOrderByClause("idx asc, id asc");
1227:         List<XhyFormAnswer> formAnswers = answerMapper.selectByExample(example);
1228:         List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(shId, formId);
1229:         formAnswers.forEach(e -> e.trans2Answers(fields));
1230:         return formAnswers.stream().collect(Collectors.groupingBy(XhyFormAnswer::getPageId));
1231:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=buildPageFieldAnswer(java.lang.Integer,com.shy.common.bo.BizFormRecordIdComposite,com.shy.db.entity.XhyFormPage,java.util.Map,java.util.List,com.shy.db.entity.XhyGlobalFormConfig) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5251-L5320 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
```java
5251:     /**
5252:      * 根据传入的参数构建并填充一个表单页面业务对象（FormPageBo）。
5253:      * <p>
5254:      * 此方法会根据页面的类型（flag）来决定如何填充页面的答案数据。
5255:      * 1.  如果页面有对应的答案（在ansMap中），则直接使用这些答案。
5256:      * 2.  如果页面没有直接对应的答案，则会根据页面的flag判断是否为特殊的业务字段页面（如个人、企业、会员、联系人信息），
5257:      *     并从相应的"资料池"中获取数据进行填充。
5258:      * 3.  对于联系人这类可能有多条记录的页面，会遍历所有联系人ID并分别为其构建答案。
5259:      * 4.  如果以上情况都不是，则表示这是一个尚未填写的页面，只包含字段定义，不包含答案。
5260:      *
5261:      * @param shId       商会ID
5262:      * @param composite  业务表单记录ID的复合对象，包含了如userId, companyId等
5263:      * @param page       当前的表单页面对象
5264:      * @param ansMap     一个Map，存储了已填写的表单答案，key为页面ID
5265:      * @param fields     当前页面的字段定义列表
5266:      * @param formConfig 全局表单配置，包含了各种资料池的ID
5267:      * @return 返回一个填充了数据（或仅有字段定义）的FormPageBo对象
5268:      */
5269:     private FormPageBo buildPageFieldAnswer(Integer shId, BizFormRecordIdComposite composite, XhyFormPage page, Map<Long, List<XhyFormAnswer>> ansMap,
5270:                                              List<XhyFormField> fields, XhyGlobalFormConfig formConfig) {
5271:         FormPageBo pageBo = new FormPageBo();
5272:         BeanUtils.copyProperties(page, pageBo);
5273:         pageBo.setRecordId(composite.getRecordId());
5274:         List<XhyFormAnswer> formAnswers = ansMap.get(page.getId());
5275:         // 查到有表单答案说明是非业务tab（即普通填写的表单页面）
5276:         if (formAnswers != null) {
5277:             List<PageFieldBo> pageFieldBos = formAnswers.stream().map(XhyFormAnswer::toPageFieldAnswerBo).collect(Collectors.toList());
5278:             pageBo.setPageFieldAnswers(pageFieldBos);
5279:         } else if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) {
5280:             // 个人字段表单：从用户资料池获取信息
5281:             XhyFormAnswer answer = getAnsByRecordIdLimitOne(shId, formConfig.getUserPool(), composite.getUserId());
5282:             PageFieldBo pageFieldBo = buildPageFields(answer, fields, 1, composite.getUserId());
5283:             pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
5284:             pageBo.setRecordId(composite.getUserId());
5285:         }else if (page.getFlag().equals(SubjectEnum.COMPANY_FIELD_FORM.getSubjectType())) {
5286:             // 企业字段表单：从企业资料池获取信息
5287:             XhyFormAnswer answer = getAnsByRecordIdLimitOne(shId, formConfig.getCompanyPool(), composite.getCompanyId());
5288:             PageFieldBo pageFieldBo = buildPageFields(answer, fields, 1, composite.getCompanyId());
5289:             pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
5290:             pageBo.setRecordId(composite.getCompanyId());
5291:         } else if (page.getFlag().equals(SubjectEnum.MEMBER_FIELD_FORM.getSubjectType())) {
5292:             // 会员字段表单：从会员资料池获取信息
5293:             XhyFormAnswer answer = getAnsByRecordIdLimitOne(shId, formConfig.getMemberPool(), composite.getMemberId());
5294:             PageFieldBo pageFieldBo = buildPageFields(answer, fields, 1, composite.getMemberId());
5295:             pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
5296:             pageBo.setRecordId(composite.getMemberId());
5297:         } else if (page.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())) {
5298:             // 联系人字段表单：从用户资料池获取多个联系人的信息
5299:             List<XhyFormAnswer> formAnswer = getAnsByRecordIds(shId, formConfig.getUserPool(), composite.getContactIds());
5300:             Map<Long, XhyFormAnswer> answerMap = formAnswer.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e));
5301:             AtomicInteger idx = new AtomicInteger(1);
5302:             // 为每个联系人构建一个PageFieldBo
5303:             List<PageFieldBo> fieldAnswerBos = composite.getContactIds().stream()
5304:                     .map(e -> buildPageFields(answerMap.get(e), fields, idx.getAndIncrement(), e))
5305:                     .collect(Collectors.toList());
5306:             // 如果没有联系人信息，则创建一个只包含字段定义的空答案，并标记为无答案
5307:             if (fieldAnswerBos.isEmpty()) {
5308:                 PageFieldBo pageFieldBo = getPageFields(fields);
5309:                 fieldAnswerBos = Collections.singletonList(pageFieldBo);
5310:             }
5311: 
5312:             pageBo.setPageFieldAnswers(fieldAnswerBos);
5313:         } else {
5314:             // 对于没有答案且非业务字段的普通页面，只返回字段定义
5315:             PageFieldBo pageFieldBo = getPageFields(fields);
5316:             pageFieldBo.setRecordId(composite.getRecordId());
5317:             pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
5318:         }
5319:         return pageBo;
5320:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPageListWithDefault(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1668-L1682 incomingBranch=None
```java
1668:     private List<XhyFormPage> getPageListWithDefault(Integer shId, Long formId) {
1669:         List<XhyFormPage> pageList = getPageList(shId, formId);
1670:         if (pageList.isEmpty()) {
1671:             XhyFormPage defaultPage = new XhyFormPage();
1672:             defaultPage.setId(0L);
1673:             defaultPage.setFlag(-1);
1674:             defaultPage.setMultiAble(false);
1675:             defaultPage.setPageName("表单信息");
1676:             defaultPage.setSortOrder(1);
1677:             defaultPage.setFormId(formId);
1678:             defaultPage.setShId(shId);
1679:             pageList.add(defaultPage);
1680:         }
1681:         return pageList;
1682:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealPageFieldMap(java.lang.Integer,java.lang.Long,boolean,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1652-L1665 incomingBranch=None
```java
1652:     private Map<Long, List<XhyFormField>> dealPageFieldMap(Integer shId, Long formId, boolean onlyShow, boolean isApply) {
1653:         List<XhyFormField> fields = getFields(shId, formId, onlyShow);
1654:         if(isApply){
1655:             //如果是申请表单
1656:             List<XhyApplyField> applyFields = getApplyFields(formId);
1657:             List<Long> applyFieldIds = applyFields.stream().map(XhyApplyField::getId).collect(Collectors.toList());
1658:             fields.removeIf(e -> !applyFieldIds.contains(e.getId()));
1659:             Map<Long, XhyApplyField> applyFieldMap = applyFields.stream().collect(Collectors.toMap(XhyApplyField::getId, e -> e));
1660:             fields.forEach(e -> {
1661:                 BeanUtils.copyProperties(applyFieldMap.get(e.getId()), e);
1662:             });
1663:         }
1664:         return fields.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
1665:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=setPageField(com.shy.common.bo.FormPageBo,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2740-L2750 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [15] role=component depth=4 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434 incomingBranch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=buildPageFields(com.shy.db.entity.XhyFormAnswer,java.util.List,int,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5322-L5349 incomingBranch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226 incomingBranch=L5297 if (page.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getPageFields(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5351-L5358 incomingBranch=L5307 if (fieldAnswerBos.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getApplyFields(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2232-L2237 incomingBranch=L1654 if (isApply)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57 incomingBranch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=6 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L47 if (e.getCounterEnable() && e.getOption() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
