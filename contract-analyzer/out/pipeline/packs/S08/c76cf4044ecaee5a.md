# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::c76cf4044ecaee5a`
- routeId: `c76cf4044ecaee5a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/expert/expertDetail`
- resolvedPath: `/admin/expert/expertDetail`
- controller: `AdminExpertController`
- handlerSignature: `com.shy.admin.controller.AdminExpertController#getExpertDetail(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java`
- handlerSummary: 专家详情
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
| expertId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L77`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L77`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_actor_type_ref, xhy_expert_apply_type, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, zp_expert_apply, zp_expert_info
- tablesWritten: xhy_form_answer

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByPrimaryKeyWithTenant(expertId,shId) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L76 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_expert_apply | operation=expertApplyMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L523 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #6 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList) | branch=L6722 if (!answerList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6723 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=actorTypeMapper.selectByPrimaryKey(typeId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L542 if (!hasAnswers) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L542 if (!hasAnswers) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectTypeIdsBySubject(shId,subjectType,subjectId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L110 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyActorTypeRefMapper.xml#L31-38
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=xhy_expert_apply_type | operation=expertApplyTypeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L168 if (userPool != null && userId != null && userId > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(expertInfo == null,"未找到专家信息！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L77
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(composite.getFormId() == null,"表单id不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227
- #3 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L229 if (!duplicated.isEmpty()) | snippet=new ValidateException("该专家类型的资料字段存在重复的属性：" + String.join("、",duplicated) + "，请先在人员类型的字段管理里处理后再申请") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L230

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExpertFormServiceImpl | method=expertDetail(java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L74
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=copyFormAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6708

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=43 | reason=LLM 源码切片仅保留前 24/43 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6723；branch=L6722 if (!answerList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 5 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExpertController sig=getExpertDetail(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L67-L72 incomingBranch=None
```java
  67:     @GetMapping("expertDetail")
  68:     @Operation(summary="专家详情")
  69:     public Object getExpertDetail(@RequestShId Integer shId, @RequestParam Long expertId) {
  70:         ExpertFormInfo expertDetail = expertService.expertDetail(shId, expertId);
  71:         return ResponseUtil.ok(expertDetail);
  72:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertServiceImpl sig=expertDetail(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L326-L329 incomingBranch=None
```java
 326:     @Override
 327:     public ExpertFormInfo expertDetail(Integer shId, Long expertId) {
 328:         return expertFormService.expertDetail(shId, expertId);
 329:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExpertFormServiceImpl sig=expertDetail(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L73-L96 incomingBranch=None
```java
  73:     @Override
  74:     @Transactional(rollbackFor = Exception.class)
  75:     public ExpertFormInfo expertDetail(Integer shId, Long expertId) {
  76:         ZpExpertInfo expertInfo = expertInfoMapper.selectByPrimaryKeyWithTenant(expertId, shId);
  77:         AssertUtils.error(expertInfo == null, "未找到专家信息！");
  78:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
  79: 
  80:         BizFormRecordIdComposite recordIdComposite = BizFormRecordIdComposite.builder()
  81:                 .shId(shId)
  82:                 .expertId(expertId)
  83:                 .userId(expertInfo.getUserId())
  84:                 .recordId(expertId)
  85:                 .formId(formConfig.getExpertForm())
  86:                 .build();
  87:         List<FormPageBo> pageBoList = formService.getBizFormAnswers(recordIdComposite);
  88:         if (repairSubFormAnswersFromApplyIfNeeded(shId, expertId, formConfig.getExpertForm())) {
  89:             pageBoList = formService.getBizFormAnswers(recordIdComposite);
  90:         }
  91:         ExpertFormInfo result = new ExpertFormInfo();
  92:         result.setExpertId(expertId);
  93:         result.setUserId(expertInfo.getUserId());
  94:         fillExpertTypePages(shId, formConfig.getExpertForm(), expertId, expertInfo.getUserId(), pageBoList, result);
  95:         return result;
  96:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getBizFormAnswers(com.shy.common.bo.BizFormRecordIdComposite) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5224-L5238 incomingBranch=None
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

### [6] role=service depth=3 class=com.shy.db.service.impl.ExpertFormServiceImpl sig=repairSubFormAnswersFromApplyIfNeeded(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L514-L548 incomingBranch=None
```java
 514:     /**
 515:      * 历史审核通过时未复制子表单答案的专家，从关联申请记录补全
 516:      */
 517:     private boolean repairSubFormAnswersFromApplyIfNeeded(Integer shId, Long expertId, Long expertFormId) {
 518:         ZPExample example = new ZPExample(ZpExpertApply.class);
 519:         example.and().andEqualTo("shId", shId)
 520:                 .andEqualTo("expertId", expertId)
 521:                 .andEqualTo("applyStatus", 1)
 522:                 .andEqualTo("deleted", false);
 523:         ZpExpertApply apply = expertApplyMapper.selectByExampleLimitOne(example);
 524:         if (apply == null) {
 525:             return false;
 526:         }
 527:         List<XhyFormField> fields = formService.getFields(shId, expertFormId, false);
 528:         List<Long> refFormIds = fields.stream()
 529:                 .filter(f -> FormFieldTypeEnum.SUB_FORM.getCode().equalsIgnoreCase(f.getParamType()))
 530:                 .map(XhyFormField::getRefForm)
 531:                 .filter(refForm -> refForm != null && refForm > 0)
 532:                 .distinct()
 533:                 .collect(Collectors.toList());
 534:         if (CollUtil.isEmpty(refFormIds)) {
 535:             return false;
 536:         }
 537:         Long applyId = apply.getId().longValue();
 538:         boolean repaired = false;
 539:         for (Long refFormId : refFormIds) {
 540:             Map<Long, List<XhyFormAnswer>> expertAns = formService.getAnsByRecordId(shId, refFormId, expertId);
 541:             boolean hasAnswers = expertAns.values().stream().anyMatch(CollUtil::isNotEmpty);
 542:             if (!hasAnswers) {
 543:                 formService.copyFormAnswer(shId, refFormId, applyId, expertId);
 544:                 repaired = true;
 545:             }
 546:         }
 547:         return repaired;
 548:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ExpertFormServiceImpl sig=fillExpertTypePages(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.util.List,com.shy.common.dto.ExpertFormInfo) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L98-L125 incomingBranch=None
```java
  98:     /**
  99:      * 按该专家所属的**专家类型**拼页签：每个类型一套（个人信息页换成该类型的资料字段），
 100:      * 第一套放 {@code formPages} 保持老端（会员管理系统等）的渲染结构不变，
 101:      * 全部分组放 {@code expertTypePages} 供需要分 tab 的一端使用；没有专家类型归属时原样返回。
 102:      */
 103:     private void fillExpertTypePages(Integer shId, Long expertFormId, Long expertId, Long userId, List<FormPageBo> pageBoList,
 104:                                      ExpertFormInfo result) {
 105:         List<XhyExpertApplyType> expertTypes = listExpertApplyTypes(shId, userId);
 106:         if (expertTypes.isEmpty()) {
 107:             result.setFormPages(pageBoList);
 108:             return;
 109:         }
 110:         List<ExpertFormInfo.ExpertTypePages> groups = new ArrayList<>(expertTypes.size());
 111:         for (XhyExpertApplyType expertType : expertTypes) {
 112:             // 类型名称用配置表里的（协会可在申请配置里改名，专家库 tab 也是这个名字）
 113:             ExpertFormInfo.ExpertTypePages group = new ExpertFormInfo.ExpertTypePages();
 114:             group.setActorTypeId(expertType.getActorTypeId());
 115:             group.setTypeName(expertType.getTypeName());
 116:             // 资料表单从关联的人员类型推；人员类型已被删除时取不到，这一套退回专家表单原样（不替换）
 117:             XhyActorType actorType = actorTypeService.getById(expertType.getActorTypeId());
 118:             // 每个类型各拷贝一份页结构再换字段：替换会就地改页上的字段，共用一份会让几套内容互相覆盖
 119:             group.setFormPages(expertApplyTypeSupport.replacePersonPage(shId, expertFormId, expertId, userId,
 120:                     actorType == null ? null : actorType.getFormId(), copyPages(pageBoList)));
 121:             groups.add(group);
 122:         }
 123:         result.setFormPages(groups.get(0).getFormPages());
 124:         result.setExpertTypePages(groups);
 125:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=None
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

### [10] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231 incomingBranch=None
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

### [12] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=buildPageFieldAnswer(java.lang.Integer,com.shy.common.bo.BizFormRecordIdComposite,com.shy.db.entity.XhyFormPage,java.util.Map,java.util.List,com.shy.db.entity.XhyGlobalFormConfig) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5251-L5320 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=copyFormAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6707-L6725 incomingBranch=L542 if (!hasAnswers)
```java
6707:     @Override
6708:     @Transactional(rollbackFor = Exception.class)
6709:     public void copyFormAnswer(Integer shId, Long formId, Long originRecordId, Long recordId) {
6710:         List<XhyFormAnswer> answerList = getAnsByRecordId(formId, originRecordId);
6711:         List<XhyFormField> fields = getFields(shId, formId, false);
6712:         List<Long> refFormIds = fields.stream().filter(e -> Objects.equals(e.getParamType(), FormFieldTypeEnum.SUB_FORM.getCode()))
6713:                 .map(XhyFormField::getRefForm).collect(Collectors.toList());
6714:         List<XhyFormAnswer> subFormAns = getAnswerByFormIds(shId, refFormIds, originRecordId);
6715:         answerList.addAll(subFormAns);
6716:         answerList.forEach(e -> {
6717:             e.setId(SequenceUtils.getLongSequence());
6718:             e.setRecordId(recordId);
6719:             e.setCreateTime(new Date());
6720:             e.setUpdateTime(new Date());
6721:         });
6722:         if (!answerList.isEmpty()) {
6723:             answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList);
6724:         }
6725:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.ExpertFormServiceImpl sig=listExpertApplyTypes(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L153-L171 incomingBranch=None
```java
 153:     /**
 154:      * 查该专家**配成专家类型**的那些类型（启用中的，按专家类型的排序 —— 与专家库 tab 的顺序一致）。
 155:      * <p>
 156:      * 不能直接用 {@code xhy_actor_type_ref} 里的全部类型：那张表里还有从业登记、会员等其它入口建的归属，
 157:      * 它们不是专家类型，当成专家详情的 tab 会把这个人所有的从业类型都列出来。
 158:      */
 159:     private List<XhyExpertApplyType> listExpertApplyTypes(Integer shId, Long userId) {
 160:         if (userId == null) {
 161:             return new ArrayList<>(0);
 162:         }
 163:         List<Long> typeIds = actorTypeRefService.listTypeIdsBySubject(shId, SUBJECT_TYPE_PERSON, userId);
 164:         if (CollUtil.isEmpty(typeIds)) {
 165:             return new ArrayList<>(0);
 166:         }
 167:         // 详情/类型页签按 ref 出全部类型；停用的类型只要有归属仍要显示，不能只取启用中的
 168:         return expertApplyTypeService.getList(shId, null).stream()
 169:                 .filter(e -> e.getActorTypeId() != null && typeIds.contains(e.getActorTypeId()))
 170:                 .collect(Collectors.toList());
 171:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.ActorTypeServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L72-L80 incomingBranch=None
```java
  72:     @Override
  73:     public XhyActorType getById(Long typeId) {
  74:         if (typeId == null) {
  75:             return null;
  76:         }
  77:         XhyActorType dbType = actorTypeMapper.selectByPrimaryKey(typeId);
  78:         // 已软删视为不存在：软删行只用于"再开启时恢复"，不作为可用类型返回
  79:         return dbType == null || Boolean.TRUE.equals(dbType.getDeleted()) ? null : dbType;
  80:     }
```

### [16] role=component depth=4 class=com.shy.db.service.support.ExpertApplyTypeSupport sig=replacePersonPage(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L51-L114 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.ExpertFormServiceImpl sig=copyPages(java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L173-L200 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [19] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434 incomingBranch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
```java
1430:     @Override
1431:     public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
1432:         // 实现已下沉到 FormQueryService（mapper-only + 字段只读支撑），此处保留对外方法做转发（#4049）
1433:         return formQueryService.getAnsByRecordIdLimitOne(shId, formId, recordId);
1434:     }
```

### [21] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=buildPageFields(com.shy.db.entity.XhyFormAnswer,java.util.List,int,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5322-L5349 incomingBranch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226 incomingBranch=L5297 if (page.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getPageFields(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5351-L5358 incomingBranch=L5307 if (fieldAnswerBos.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272 incomingBranch=L542 if (!hasAnswers)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
