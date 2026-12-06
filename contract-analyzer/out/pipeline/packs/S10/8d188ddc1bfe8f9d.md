# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::8d188ddc1bfe8f9d`
- routeId: `8d188ddc1bfe8f9d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/skillExam/score/detail`
- resolvedPath: `/admin/skillExam/score/detail`
- controller: `AdminSkillExamController`
- handlerSignature: `com.shy.admin.controller.AdminSkillExamController#scoreDetail(java.lang.Long,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java`
- handlerSummary: 评分详情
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
| scoreId | query | java.lang.Long | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2372`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L391`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2372`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L391`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_skill_exam_paper, xhy_skill_exam_score
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_skill_exam_score | operation=skillExamScoreMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2371 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_skill_exam_paper | operation=skillExamPaperMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L390 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2813 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L2422 if (CollUtil.isNotEmpty(fieldIds)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(score == null,"评分记录不存在！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2372
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(paper == null,"未找到考卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L391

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
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSkillExamController sig=scoreDetail(java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSkillExamController.java#L228-L232 incomingBranch=None
```java
 228:     @GetMapping("/score/detail")
 229:     @Operation(summary = "评分详情")
 230:     public Object scoreDetail(@RequestParam Long scoreId, @RequestShId Integer shId) {
 231:         return ResponseUtil.ok(skillExamService.getScoreDetail(scoreId, shId));
 232:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SkillExamServiceImpl sig=getScoreDetail(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2367-L2382 incomingBranch=None
```java
2367:     @Override
2368:     public XhySkillExamScore getScoreDetail(Long scoreId, Integer shId) {
2369:         ZPExample example = new ZPExample(XhySkillExamScore.class);
2370:         example.and().andEqualTo("id", scoreId).andEqualTo("shId", shId).andEqualTo("deleted", false);
2371:         XhySkillExamScore score = skillExamScoreMapper.selectByExampleLimitOne(example);
2372:         AssertUtils.error(score == null, "评分记录不存在！");
2373:         fillScoreFieldDisplay(Collections.singletonList(score));
2374:         XhySkillExamPaper paper = getPaperDetail(score.getPaperId(), shId);
2375:         // 表单答案按 examUserId 存
2376:         Map<Long, List<List<FormFieldBo>>> fields = formService.getFieldsWithAnswer(shId, paper.getFormId(),
2377:                 score.getExamUserId(), false);
2378:         if (fields != null && fields.containsKey(score.getPageId())) {
2379:             score.setFormAnswers(fields.get(score.getPageId()));
2380:         }
2381:         return score;
2382:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=fillScoreFieldDisplay(java.util.List) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2413-L2444 incomingBranch=None
```java
2413:     private void fillScoreFieldDisplay(List<XhySkillExamScore> list) {
2414:         List<Long> pageIds = list.stream().map(XhySkillExamScore::getPageId).filter(Objects::nonNull).distinct()
2415:                 .collect(Collectors.toList());
2416:         Map<Long, XhyFormPage> pageMap = CollUtil.isEmpty(pageIds) ? Collections.emptyMap()
2417:                 : formService.getPageByIds(pageIds).stream()
2418:                 .collect(Collectors.toMap(XhyFormPage::getId, p -> p, (a, b) -> a));
2419:         List<Long> fieldIds = list.stream().map(XhySkillExamScore::getFieldId).filter(Objects::nonNull).distinct()
2420:                 .collect(Collectors.toList());
2421:         Map<Long, XhyFormField> fieldMap = new HashMap<>();
2422:         if (CollUtil.isNotEmpty(fieldIds)) {
2423:             Map<Long, List<XhySkillExamScore>> byPaper = list.stream()
2424:                     .filter(s -> s.getPaperId() != null)
2425:                     .collect(Collectors.groupingBy(XhySkillExamScore::getPaperId));
2426:             for (Map.Entry<Long, List<XhySkillExamScore>> entry : byPaper.entrySet()) {
2427:                 XhySkillExamPaper paper = getPaperDetail(entry.getKey(), entry.getValue().get(0).getShId());
2428:                 formService.getFields(paper.getShId(), paper.getFormId(), false).stream()
2429:                         .filter(f -> fieldIds.contains(f.getId()))
2430:                         .forEach(f -> fieldMap.put(f.getId(), f));
2431:             }
2432:         }
2433:         for (XhySkillExamScore score : list) {
2434:             XhyFormPage page = pageMap.get(score.getPageId());
2435:             if (page != null) {
2436:                 score.setPageName(page.getPageName());
2437:             }
2438:             XhyFormField field = fieldMap.get(score.getFieldId());
2439:             if (field != null) {
2440:                 score.setFieldName(field.getFieldName());
2441:             }
2442:             score.setPageScore(score.getFieldScore());
2443:         }
2444:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SkillExamServiceImpl sig=getPaperDetail(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L386-L393 incomingBranch=None
```java
 386:     @Override
 387:     public XhySkillExamPaper getPaperDetail(Long paperId, Integer shId) {
 388:         ZPExample example = new ZPExample(XhySkillExamPaper.class);
 389:         example.and().andEqualTo("id", paperId).andEqualTo("shId", shId).andEqualTo("deleted", false);
 390:         XhySkillExamPaper paper = skillExamPaperMapper.selectByExampleLimitOne(example);
 391:         AssertUtils.error(paper == null, "未找到考卷！");
 392:         return paper;
 393:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldsWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2752-L2767 incomingBranch=None
```java
2752:     @Override
2753:     public Map<Long, List<List<FormFieldBo>>> getFieldsWithAnswer(Integer shId, Long formId, Long recordId, Boolean onlyShow) {
2754:         List<XhyFormField> fields = getFields(shId, formId, onlyShow);
2755:         Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, formId, recordId);
2756:         // pageId -> idx -> field
2757:         //把表单字段转换成多份
2758:         Map<Long, Map<Integer, List<FormFieldBo>>> pageMap = fields.stream()
2759:                 .flatMap(e -> getPageFieldStream(ansMap, e))
2760:                 .collect(Collectors.groupingBy(FormFieldBo::getPageId,Collectors.groupingBy(FormFieldBo::getIdx,Collectors.toList())));
2761:         // ansMap结构：pageId -> 答案数组
2762:         //将当前记录的answer转换成pageId -> idx -> fieldId -> answer[]
2763:         Map<Long, Map<Integer, Map<Long, List<FormAnswerItem>>>> pageIdxFieldAnsMap = ansMap.entrySet().stream()
2764:                 .collect(Collectors.toMap(Map.Entry::getKey, e -> ansToFieldList(e.getValue())));
2765:         // pageId -> field[][]
2766:         return pageMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> getPageAnswers(pageIdxFieldAnsMap, e)));
2767:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPageByIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2809-L2814 incomingBranch=None
```java
2809:     @Override
2810:     public List<XhyFormPage> getPageByIds(List<Long> pageIds) {
2811:         ZPExample example = new ZPExample(XhyFormPage.class);
2812:         example.and().andIn("id", pageIds).andEqualTo("deleted", false);
2813:         return pageMapper.selectByExample(example);
2814:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L2422 if (CollUtil.isNotEmpty(fieldIds))
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231 incomingBranch=None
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

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPageFieldStream(java.util.Map,com.shy.db.entity.XhyFormField) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2788-L2802 incomingBranch=None
```java
2788:     private Stream<FormFieldBo> getPageFieldStream(Map<Long, List<XhyFormAnswer>> ansMap, XhyFormField field) {
2789:         //获取当前页的答案
2790:         List<XhyFormAnswer> pageAnswerList =  ansMap.getOrDefault(field.getPageId(), new ArrayList<>());
2791:         //如果页没有答案，则创建一个空的字段数组，用于前端渲染
2792:         int size = pageAnswerList.isEmpty() ? 1 : pageAnswerList.size();
2793:         List<FormFieldBo> list = new ArrayList<>(size);
2794:         //根据当前页的答案份数，创建对应数量的字段对象
2795:         //当前字段会出现多次，因为页存在提交多份的情况
2796:         for (int i = 0; i < size; i++) {
2797:             FormFieldBo fieldBo = field.trans2Bo();
2798:             fieldBo.setIdx(i + 1);
2799:             list.add(fieldBo);
2800:         }
2801:         return list.stream();
2802:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=ansToFieldList(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2782-L2786 incomingBranch=None
```java
2782:     private Map<Integer, Map<Long, List<FormAnswerItem>>> ansToFieldList(List<XhyFormAnswer> ans) {
2783:         //将所有的答案先根据提交时的下标排序，然后再解析记录里的答案信息，然后根据下标分组
2784:         return ans.stream().sorted(Comparator.comparingInt(XhyFormAnswer::getIdx)).flatMap(e -> e.getAnswers().stream())
2785:                 .collect(Collectors.groupingBy(FormFieldBo::getIdx, Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, (a, b) -> a)));
2786:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPageAnswers(java.util.Map,java.util.Map.Entry) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2769-L2773 incomingBranch=None
```java
2769:     private List<List<FormFieldBo>> getPageAnswers(Map<Long, Map<Integer, Map<Long, List<FormAnswerItem>>>> pageIdxFieldAnsMap,
2770:                                                       Map.Entry<Long, Map<Integer, List<FormFieldBo>>> idxFieldEntry) {
2771:         return idxFieldEntry.getValue().entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getKey)).map(Map.Entry::getValue)
2772:                 .peek(fieldList -> setFieldAnswer(pageIdxFieldAnsMap, fieldList)).collect(Collectors.toList());
2773:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=L2422 if (CollUtil.isNotEmpty(fieldIds))
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [14] role=component depth=4 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=None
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

### [15] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=setFieldAnswer(java.util.Map,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2775-L2780 incomingBranch=None
```java
2775:     private void setFieldAnswer(Map<Long, Map<Integer, Map<Long, List<FormAnswerItem>>>> pageIdxFieldAnsMap, List<FormFieldBo> fieldList) {
2776:         fieldList.forEach(f -> {
2777:             f.setAnswerItems(pageIdxFieldAnsMap.getOrDefault(f.getPageId(), Collections.emptyMap())
2778:                     .getOrDefault(f.getIdx(), Collections.emptyMap()).get(f.getId()));
2779:         });
2780:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=L2422 if (CollUtil.isNotEmpty(fieldIds))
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

### [17] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [18] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=None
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

### [19] role=other depth=6 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L47 if (e.getCounterEnable() && e.getOption() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
