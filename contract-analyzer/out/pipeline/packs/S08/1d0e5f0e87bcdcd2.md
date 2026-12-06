# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::1d0e5f0e87bcdcd2`
- routeId: `1d0e5f0e87bcdcd2`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/expertApply/export`
- resolvedPath: `/admin/expertApply/export`
- controller: `AdminExpertApplyController`
- handlerSignature: `com.shy.admin.controller.AdminExpertApplyController#export(com.shy.common.dto.ExpertApplyDto,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyController.java`
- handlerSummary: 专家入会申请列表导出
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| expertApplyDto | modelAttribute | com.shy.common.dto.ExpertApplyDto | False |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L512`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L519`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5632`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L512`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L519`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5632`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_apply_field, xhy_classification, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_process, xhy_process_log, xhy_process_node, zp_expert_apply
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_expert_apply | operation=expertApplyMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L308 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L324 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findNodeLogs(shId,processIds) | branch=L505 if (CommonUtil.collectionIsNotNull(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #5 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processLogMapper.findNodeLogs(shId,processIds) | branch=L505 if (CommonUtil.collectionIsNotNull(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #6 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findNodeLogs(shId,processIds) | branch=L505 if (CommonUtil.collectionIsNotNull(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2953 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_apply_field | operation=applyFieldMapper.selectByExample(example) | branch=L1654 if (isApply) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | branch=L505 if (CommonUtil.collectionIsNotNull(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | branch=L505 if (CommonUtil.collectionIsNotNull(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(expertApplies),"暂无数据!") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L512
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(recordIds),"暂无可导出的申请记录!") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L519
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L5631 if (CollUtil.isNotEmpty(recordIds) && CollUtil.isEmpty(answersList)) | snippet=new ValidateException("暂无数据！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5632
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L113 if (needHead && headers == null && clazz == null) | snippet=new ValidateException("excel表头数据不能为空！") | ev=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=107 | reason=LLM 源码切片仅保留前 24/107 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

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
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExpertApplyController sig=export(com.shy.common.dto.ExpertApplyDto,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyController.java#L40-L45 incomingBranch=None
```java
  40:     @Operation(summary="专家入会申请列表导出")
  41:     @GetMapping("/export")
  42:     public Object export(ExpertApplyDto expertApplyDto, @RequestShId Integer shId) {
  43:         expertApplyDto.setShId(shId);
  44:         return ResponseUtil.ok(expertApplyService.exportExpertApplyList(expertApplyDto));
  45:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=exportExpertApplyList(com.shy.common.dto.ExpertApplyDto) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L508-L576 incomingBranch=None
```java
 508:     @Override
 509:     public String exportExpertApplyList(ExpertApplyDto expertApplyDto) {
 510:         expertApplyDto.setNeedPage(false);
 511:         List<ZpExpertApply> expertApplies = getExpertApplies(expertApplyDto);
 512:         AssertUtils.error(CollUtil.isEmpty(expertApplies), "暂无数据!");
 513:         setTagName(expertApplyDto.getShId(), expertApplies);
 514:         processApplicationService.setProcessUser(expertApplyDto.getShId(), expertApplies);
 515: 
 516:         List<String> customerHeaders = Arrays.asList("序号", "姓名", "手机号", "单位名称", "专家分类", "修改时间", "流程节点", "流程执行人");
 517:         List<Long> recordIds = expertApplies.stream().map(ZpExpertApply::getId).filter(Objects::nonNull).map(Integer::longValue)
 518:                 .collect(Collectors.toList());
 519:         AssertUtils.error(CollUtil.isEmpty(recordIds), "暂无可导出的申请记录!");
 520:         Map<Long, List<Object>> customerData = new HashMap<>(recordIds.size());
 521: 
 522:         int rowNum = 1;
 523:         for (ZpExpertApply e : expertApplies) {
 524:             if (e.getId() == null) {
 525:                 continue;
 526:             }
 527:             customerData.put(e.getId().longValue(), Arrays.asList(
 528:                     String.valueOf(rowNum++),
 529:                     StrUtil.blankToDefault(e.getUsername(), "-"),
 530:                     StrUtil.blankToDefault(e.getMobile(), "-"),
 531:                     StrUtil.blankToDefault(e.getCompanyName(), "-"),
 532:                     StrUtil.blankToDefault(e.getTagName(), "-"),
 533:                     e.getUpdateTime() == null ? "-" : DateUtils.formatDate(e.getUpdateTime(), "yyyy-MM-dd HH:mm:ss"),
 534:                     StrUtil.blankToDefault(buildExpertApplyProcessNodeText(e), "-"),
 535:                     StrUtil.blankToDefault(buildExpertApplyProcessExecutorName(e), "-")
 536:             ));
 537:         }
 538: 
 539:         FormExportDto formExportDto = FormExportDto.builder()
 540:                 .shId(expertApplyDto.getShId())
 541:                 .recordIds(recordIds)
 542:                 .exportTitle("专家申请列表")
 543:                 .customerHeaders(customerHeaders)
 544:                 .customerData(customerData)
 545:                 .needAttachments(false)
 546:                 .needCommitInfo(false)
 547:                 .build();
 548:         try {
 549:             XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(expertApplyDto.getShId());
 550:             if (globalFormConfig == null || globalFormConfig.getExpertForm() == null) {
 551:                 log.warn("专家申请未配置表单，降级默认导出。shId={}", expertApplyDto.getShId());
 552:                 return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
 553:             }
 554:             formExportDto.setFormId(globalFormConfig.getExpertForm());
 555: 
 556:             FormExportResult exportResult = formService.formExportDataByPage(formExportDto);
 557:             if (exportResult == null || CollUtil.isEmpty(exportResult.getData())) {
 558:                 log.warn("专家申请自定义字段导出无有效数据，降级默认导出。shId={}, recordSize={}", expertApplyDto.getShId(), recordIds.size());
 559:                 return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
 560:             }
 561:             if (exportResult.getData().size() != recordIds.size()) {
 562:                 log.warn("专家申请自定义字段导出行数异常，降级默认导出。shId={}, recordSize={}, exportSize={}",
 563:                         expertApplyDto.getShId(), recordIds.size(), exportResult.getData().size());
 564:                 return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
 565:             }
 566:             byte[] bytes = FormExportUtils.writeFormExcel(exportResult);
 567:             if (bytes == null || bytes.length == 0) {
 568:                 log.warn("专家申请导出生成空文件，降级默认导出。shId={}, recordSize={}", expertApplyDto.getShId(), recordIds.size());
 569:                 return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
 570:             }
 571:             return cosClientUtils.uploadFile(bytes, expertApplyDto.getShId(), "专家申请列表", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
 572:         } catch (Exception e) {
 573:             log.error("专家申请导出自定义字段失败，降级默认导出。shId={}, err={}", expertApplyDto.getShId(), e.getMessage(), e);
 574:             return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
 575:         }
 576:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=getExpertApplies(com.shy.common.dto.ExpertApplyDto) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L289-L309 incomingBranch=None
```java
 289:     private List<ZpExpertApply> getExpertApplies(ExpertApplyDto expertApplyDto) {
 290:         ZPExample example = new ZPExample(ZpExpertApply.class);
 291:         Example.Criteria criteria = example.and()
 292:                 .andEqualTo("shId", expertApplyDto.getShId())
 293:                 .andEqualTo("deleted", false);
 294:         if (expertApplyDto.getApplyStatus() != null) {
 295:             criteria.andEqualTo("applyStatus", expertApplyDto.getApplyStatus());
 296:         } else {
 297:             criteria.andNotEqualTo("applyStatus", -1);
 298:         }
 299:         if (StringUtils.isNotBlank(expertApplyDto.getKeyword())) {
 300:             example.and().orLike("username", "%" + expertApplyDto.getKeyword() + "%")
 301:                     .orLike("mobile", "%" + expertApplyDto.getKeyword() + "%");
 302:         }
 303:         example.setOrderByClause("update_time desc");
 304: 
 305:         if(expertApplyDto.getNeedPage()){
 306:             PageHelper.startPage(expertApplyDto.getPage(), expertApplyDto.getLimit());
 307:         }
 308:         return expertApplyMapper.selectByExample(example);
 309:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=setTagName(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L725-L778 incomingBranch=None
```java
 725:     private void setTagName(Integer shId, List<ZpExpertApply> expertApplies) {
 726:         if (CollUtil.isEmpty(expertApplies)) {
 727:             return;
 728:         }
 729: 
 730:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 731:         if (formConfig == null || formConfig.getExpertForm() == null) {
 732:             return;
 733:         }
 734: 
 735:         List<Long> applyIds = expertApplies.stream()
 736:                 .map(ZpExpertApply::getId)
 737:                 .filter(Objects::nonNull)
 738:                 .map(Integer::longValue)
 739:                 .collect(Collectors.toList());
 740:         if (CollUtil.isEmpty(applyIds)) {
 741:             return;
 742:         }
 743: 
 744:         List<FormPageBo> pageBos = formService.getPagesWithAnswer(shId, formConfig.getExpertForm(), applyIds, false, true);
 745:         Map<Long, List<FormAnswerItem>> tagItemsMap = new HashMap<>();
 746:         for (FormPageBo pageBo : pageBos) {
 747:             if (CollUtil.isEmpty(pageBo.getPageFieldAnswers())) {
 748:                 continue;
 749:             }
 750:             for (PageFieldBo pageFieldBo : pageBo.getPageFieldAnswers()) {
 751:                 if (pageFieldBo.getRecordId() == null || CollUtil.isEmpty(pageFieldBo.getFields())) {
 752:                     continue;
 753:                 }
 754:                 for (FormFieldBo field : pageFieldBo.getFields()) {
 755:                     if (!CLASSIFICATION_ID_LIST.getFieldProperty().equals(field.getFieldProperty()) || CollUtil.isEmpty(field.getAnswerItems())) {
 756:                         continue;
 757:                     }
 758:                     tagItemsMap.computeIfAbsent(pageFieldBo.getRecordId(), key -> new ArrayList<>()).addAll(field.getAnswerItems());
 759:                 }
 760:             }
 761:         }
 762: 
 763:         List<Integer> tagIds = tagItemsMap.values().stream()
 764:                 .flatMap(Collection::stream)
 765:                 .map(FormAnswerItem::getBizValue)
 766:                 .filter(StrUtil::isNotBlank)
 767:                 .map(this::parseTagId)
 768:                 .filter(Objects::nonNull)
 769:                 .distinct()
 770:                 .collect(Collectors.toList());
 771:         Map<Integer, String> tagNameMap = CollUtil.isEmpty(tagIds) ? Collections.emptyMap() : classificationService.getTagNameByIds(shId, tagIds);
 772: 
 773:         for (ZpExpertApply expertApply : expertApplies) {
 774:             Long applyId = expertApply.getId() == null ? null : expertApply.getId().longValue();
 775:             List<FormAnswerItem> answerItems = applyId == null ? Collections.emptyList() : tagItemsMap.getOrDefault(applyId, Collections.emptyList());
 776:             expertApply.setTagName(buildTagName(answerItems, tagNameMap));
 777:         }
 778:     }
```

### [5] role=service depth=2 class=com.shy.db.process.pipeline.ProcessApplicationService sig=setProcessUser(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L502-L514 incomingBranch=None
```java
 502:     public void setProcessUser(Integer shId, List<? extends ProcessUserInfoBo > list){
 503:         if(CollUtil.isNotEmpty(list)){
 504:             List<Long> processIds = list.stream().map(ProcessUserInfoBo::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
 505:             if(CommonUtil.collectionIsNotNull(processIds)) {
 506:                 Map<Long, ProcessUserBo> processUserBoMap = getCurOperateUserInfoBatch(shId, processIds);
 507:                 for (ProcessUserInfoBo item : list) {
 508:                     if (item.getProcessId() != null && processUserBoMap.containsKey(item.getProcessId())) {
 509:                         item.setProcessUserBo(processUserBoMap.get(item.getProcessId()));
 510:                     }
 511:                 }
 512:             }
 513:         }
 514:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=buildExpertApplyProcessNodeText(com.shy.db.entity.ZpExpertApply) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L979-L1003 incomingBranch=None
```java
 979:     /**
 980:      * 与控制台 joinReview 列表「流程节点」展示规则一致
 981:      */
 982:     private static String buildExpertApplyProcessNodeText(ZpExpertApply e) {
 983:         Integer status = e.getApplyStatus();
 984:         if (status == null) {
 985:             return "";
 986:         }
 987:         if (status == 0 && e.getProcessUserBo() != null) {
 988:             return e.getProcessUserBo().getNodeName() != null ? e.getProcessUserBo().getNodeName() : "";
 989:         }
 990:         if (status == 1) {
 991:             return "审核通过";
 992:         }
 993:         if (status == 2) {
 994:             if (StringUtils.isNotBlank(e.getRejectRemark())) {
 995:                 return "审核拒绝（" + e.getRejectRemark() + "）";
 996:             }
 997:             return "审核拒绝";
 998:         }
 999:         if (status == 3) {
1000:             return "已忽略";
1001:         }
1002:         return "";
1003:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=buildExpertApplyProcessExecutorName(com.shy.db.entity.ZpExpertApply) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L1005-L1010 incomingBranch=None
```java
1005:     private static String buildExpertApplyProcessExecutorName(ZpExpertApply e) {
1006:         if (e.getProcessUserBo() != null && StringUtils.isNotBlank(e.getProcessUserBo().getName())) {
1007:             return e.getProcessUserBo().getName();
1008:         }
1009:         return "";
1010:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=exportDefaultExpertApplyList(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L578-L598 incomingBranch=L550 if (globalFormConfig == null || globalFormConfig.getExpertForm() == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [10] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=formExportDataByPage(com.shy.common.dto.export.FormExportDto) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5624-L5675 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=component depth=2 class=com.shy.common.export.excel.exp.FormExportUtils sig=writeFormExcel(com.shy.common.entity.FormExportResult) file=xhy-common/src/main/java/com/shy/common/export/excel/exp/FormExportUtils.java#L20-L55 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=component depth=2 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,java.lang.String,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156 incomingBranch=None
```java
1145:     /**
1146:      * 上传带标题的文件
1147:      * @param bytes 字节数组
1148:      * @param title 文件标题
1149:      * @param filePath 文件夹路径
1150:      * @param suffix 文件后缀
1151:      * @return cos地址
1152:      */
1153:     public String uploadFile(byte[] bytes, Integer shId, String title, CosFilePathEnum filePath, FileSuffixEnum suffix) {
1154:         String fullName = "shy/" + shId + filePath.getPath() + title + "-" + System.currentTimeMillis() + "." + suffix.getSuffix();
1155:         return uploadFile(bytes, fullName);
1156:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.util.List,boolean,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1635-L1650 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getTagNameByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L316-L326 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=buildTagName(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L788-L805 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.process.pipeline.ProcessApplicationService sig=getCurOperateUserInfoBatch(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496 incomingBranch=L505 if (CommonUtil.collectionIsNotNull(processIds))
```java
 494:     public Map<Long, ProcessUserBo> getCurOperateUserInfoBatch(Integer shId, List<Long> processIds) {
 495:         return processOperateUserService.getCurOperateUserInfo(shId, processIds);
 496:     }
```

### [17] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=other depth=3 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98 incomingBranch=L550 if (globalFormConfig == null || globalFormConfig.getExpertForm() == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121 incomingBranch=L550 if (globalFormConfig == null || globalFormConfig.getExpertForm() == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnswers(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6105-L6108 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getUserMap(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6114-L6120 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=genPageFiledList(java.lang.Integer,java.lang.Long,java.util.List,com.shy.common.dto.export.FormExportDto) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6155-L6201 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getSubFormAnswers(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6132-L6136 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
