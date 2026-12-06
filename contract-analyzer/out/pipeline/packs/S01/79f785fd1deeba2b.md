# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::79f785fd1deeba2b`
- routeId: `79f785fd1deeba2b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/server/process/copyTemplateWithForms`
- resolvedPath: `/server/process/copyTemplateWithForms`
- controller: `ProcessServer`
- handlerSignature: `com.shy.server.ProcessServer#copyTemplateWithForms(com.shy.common.dto.ProcessTemplateCopyDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/ProcessServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| dto | body | com.shy.common.dto.ProcessTemplateCopyDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（6 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L33`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L92`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form, xhy_form_field, xhy_form_page, xhy_process_node, xhy_process_template
- tablesWritten: xhy_form, xhy_form_field, xhy_form_page, xhy_process_node, xhy_process_template

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_process_template | operation=templateMapper.selectByPrimaryKey(dto.getTemplateId()) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L32 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=xhy_process_template | operation=templateMapper.insertSelective(template) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L55 | via=InsertSelectiveMapper.insertSelective
- #3 | kind=write | sqlOp=DML | table=xhy_process_node | operation=nodeMapper.batchInsertSelectiveWithoutGeneratedKeys(nodes) | branch=L69 if (!nodes.isEmpty()) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L70 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByExample(buildExample(XhyForm.class,shId,"id",batch)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L95 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(buildExample(XhyFormPage.class,shId,"formId",batch)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L99 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(buildExample(XhyFormField.class,shId,"formId",batch)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L102 | via=SelectByExampleMapper.selectByExample
- #8 | kind=write | sqlOp=DML | table=xhy_form | operation=formMapper.batchInsertSelectiveWithoutGeneratedKeys(formList) | branch=L221 if (!formList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L222 | via=dao-method-heuristic
- #9 | kind=write | sqlOp=DML | table=xhy_form_page | operation=pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) | branch=L214 if (!pageList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215 | via=dao-method-heuristic
- #10 | kind=write | sqlOp=DML | table=xhy_form_field | operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) | branch=L207 if (!fieldList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(template == null || !Objects.equals(dto.getShId(),template.getShId()) || Boolean.TRUE.equals(template.getDeleted()),"流程模板不存在") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L33
- #2 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(depth > 20,"子表单层级过深，无法复制") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L92
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(forms.size() != ids.size(),"原表单不存在，无法复制") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L96
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(source == null || source.length == 0,"节点模板读取失败") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L211
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=exception | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L215
- #7 | type=java.lang.IllegalStateException | via=throw | status=200 | snippet=new IllegalStateException("节点表单模板复制失败，请重试",exception) | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L218
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L163 if (field.getFormParamLimit() != null) | snippet=AssertUtils.error(targetId != null && targetId < 0,"模板字段旧ID存在歧义：" + sourceId + "，请改用对应表单的当前字段ID") | ev=xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L119
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L571 if (StringUtils.isBlank(filePath)) | snippet=new ValidateException("获取图片字节数组失败！") | ev=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=42 | reason=LLM 源码切片仅保留前 24/42 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_process_template ← operation=templateMapper.insertSelective(template) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L55
- 表 xhy_process_node ← operation=nodeMapper.batchInsertSelectiveWithoutGeneratedKeys(nodes) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L70；branch=L69 if (!nodes.isEmpty())
- 表 xhy_form ← operation=formMapper.batchInsertSelectiveWithoutGeneratedKeys(formList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L222；branch=L221 if (!formList.isEmpty())
- 表 xhy_form_page ← operation=pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215；branch=L214 if (!pageList.isEmpty())
- 表 xhy_form_field ← operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208；branch=L207 if (!fieldList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 4 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.ProcessServer sig=copyTemplateWithForms(com.shy.common.dto.ProcessTemplateCopyDto) file=xhy-api/src/main/java/com/shy/server/ProcessServer.java#L63-L66 incomingBranch=None
```java
  63:     @PostMapping("/copyTemplateWithForms")
  64:     public Integer copyTemplateWithForms(@RequestBody ProcessTemplateCopyDto dto) {
  65:         return templateCopyService.createTemplateCopy(dto);
  66:     }
```

### [2] role=service depth=1 class=com.shy.db.service.ProcessTemplateCopyService sig=createTemplateCopy(com.shy.common.dto.ProcessTemplateCopyDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L31-L74 incomingBranch=None
```java
  31:     public Integer createTemplateCopy(ProcessTemplateCopyDto dto) {
  32:         XhyProcessTemplate template = templateMapper.selectByPrimaryKey(dto.getTemplateId());
  33:         AssertUtils.error(template == null || !Objects.equals(dto.getShId(), template.getShId())
  34:                 || Boolean.TRUE.equals(template.getDeleted()), "流程模板不存在");
  35:         List<XhyProcessNode> nodes = templateService.findNodesByTemplateId(dto.getShId(), dto.getTemplateId(), null);
  36:         Map<Long, Long> sources = new LinkedHashMap<>();
  37:         Map<Long, Integer> uses = new HashMap<>();
  38:         for (XhyProcessNode node : nodes) {
  39:             Long sourceId = node.getFormId() != null ? node.getFormId() : node.getBackupFormId();
  40:             if (sourceId != null) {
  41:                 sources.put(node.getId(), sourceId);
  42:                 if (ProcessNodeTypeEnum.supportsNodeForm(node.getType())) {
  43:                     uses.put(node.getId(), 1);
  44:                 } else if (ProcessNodeTypeEnum.isExpertNode(node.getType())) {
  45:                     uses.put(node.getId(), 3);
  46:                 }
  47:             }
  48:         }
  49:         // 先处理 COS 文件，再进入本地事务原子保存表单定义和新流程。
  50:         FormDefinitionCopyService.CopyBatch copies = formCopyService.createCopies(dto.getShId(), sources, uses,
  51:                 dto.getFieldIdMap(), dto.getPageIdMap());
  52:         return transactionTemplate.execute(status -> {
  53:             formCopyService.saveCopies(copies);
  54:             template.setId(null);
  55:             templateMapper.insertSelective(template);
  56:             Map<Long, Long> nodeIds = new HashMap<>();
  57:             nodes.forEach(node -> nodeIds.put(node.getId(), SequenceUtils.getLongSequence()));
  58:             for (XhyProcessNode node : nodes) {
  59:                 Long copiedForm = copies.getFormIds().get(node.getId());
  60:                 boolean configured = node.getFormId() != null;
  61:                 node.setId(nodeIds.get(node.getId()));
  62:                 node.setTemplateId(template.getId());
  63:                 node.setFormId(configured ? copiedForm : null);
  64:                 node.setBackupFormId(configured ? null : copiedForm);
  65:                 node.setPassId(nodeIds.get(node.getPassId()));
  66:                 node.setRejectId(nodeIds.get(node.getRejectId()));
  67:                 // forkNodes 未参与现有流转计算，保留原配置；实际流转引用为 passId/rejectId。
  68:             }
  69:             if (!nodes.isEmpty()) {
  70:                 nodeMapper.batchInsertSelectiveWithoutGeneratedKeys(nodes);
  71:             }
  72:             return template.getId();
  73:         });
  74:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1357-L1360 incomingBranch=None
```java
1357:     @Override
1358:     public List<XhyProcessNode> findNodesByTemplateId(Integer shId, Integer processTemplateId, Boolean onShow) {
1359:         return findNodesByTemplateId(shId, processTemplateId, onShow, null);
1360:     }
```

### [4] role=service depth=2 class=com.shy.db.service.FormDefinitionCopyService sig=createCopies(java.lang.Integer,java.util.Map,java.util.Map,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L58-L84 incomingBranch=None
```java
  58:     public CopyBatch createCopies(Integer shId, Map<Long, Long> sources, Map<Long, Integer> uses,
  59:                                   Map<Long, Long> externalFields, Map<Long, Long> externalPages) {
  60:         CopyBatch batch = new CopyBatch();
  61:         if (sources.isEmpty()) {
  62:             return batch;
  63:         }
  64:         Definitions definitions = new Definitions();
  65:         loadDefinitions(shId, new HashSet<>(sources.values()), definitions, 0);
  66:         // 各个配置键使用独立映射，同一源表被多个节点使用时也不会共享新表。
  67:         for (Map.Entry<Long, Long> entry : sources.entrySet()) {
  68:             Map<Long, Long> formIds = new HashMap<>();
  69:             Map<Long, Long> pageIds = new HashMap<>(externalPages == null ? Collections.emptyMap() : externalPages);
  70:             Map<Long, Long> fieldIds = new HashMap<>(externalFields == null ? Collections.emptyMap() : externalFields);
  71:             CopyBatch current = new CopyBatch();
  72:             cloneDefinition(entry.getValue(), definitions, current, formIds, pageIds, fieldIds);
  73:             Long newFormId = formIds.get(entry.getValue());
  74:             current.getForms().stream().filter(form -> Objects.equals(form.getId(), newFormId))
  75:                     .forEach(form -> form.setUseTo(uses.getOrDefault(entry.getKey(), form.getUseTo())));
  76:             remapFields(current.getFields(), fieldIds);
  77:             copyTemplates(shId, current, fieldIds, pageIds);
  78:             batch.getForms().addAll(current.getForms());
  79:             batch.getPages().addAll(current.getPages());
  80:             batch.getFields().addAll(current.getFields());
  81:             batch.getFormIds().put(entry.getKey(), newFormId);
  82:         }
  83:         return batch;
  84:     }
```

### [5] role=service depth=2 class=com.shy.db.service.FormDefinitionCopyService sig=saveCopies(com.shy.db.service.FormDefinitionCopyService.CopyBatch) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L222-L227 incomingBranch=None
```java
 222:     /** 调用方与新节点一起提交，避免出现只保存部分定义的流程副本。 */
 223:     public void saveCopies(CopyBatch batch) {
 224:         formService.batchInsertForm(batch.getForms());
 225:         formService.batchInsertPage(batch.getPages());
 226:         formService.batchInsertField(batch.getFields());
 227:     }
```

### [6] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [7] role=service depth=3 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1362-L1375 incomingBranch=None
```java
1362:     @Override
1363:     public List<XhyProcessNode> findNodesByTemplateId(Integer shId, Integer processTemplateId, Boolean onShow, List<String> nodeTypes) {
1364:         ZPExample example = new ZPExample(XhyProcessNode.class);
1365:         Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
1366:                 .andEqualTo("templateId", processTemplateId);
1367:         if(onShow != null){
1368:             criteria.andEqualTo("onShow", onShow);
1369:         }
1370:         if(CollUtil.isNotEmpty(nodeTypes)){
1371:             criteria.andIn("type", nodeTypes);
1372:         }
1373:         example.setOrderByClause(" sort_order ");
1374:         return processNodeMapper.selectByExample(example);
1375:     }
```

### [8] role=service depth=3 class=com.shy.db.service.FormDefinitionCopyService sig=loadDefinitions(java.lang.Integer,java.util.Set,com.shy.db.service.FormDefinitionCopyService.Definitions,int) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L86-L107 incomingBranch=None
```java
  86:     /** 按子表单依赖层批量读取，不能按节点逐个查询相同定义。 */
  87:     private void loadDefinitions(Integer shId, Set<Long> ids, Definitions target, int depth) {
  88:         ids.removeAll(target.getForms().keySet());
  89:         if (ids.isEmpty()) {
  90:             return;
  91:         }
  92:         AssertUtils.error(depth > 20, "子表单层级过深，无法复制");
  93:         List<Long> keys = new ArrayList<>(ids);
  94:         List<XhyForm> forms = BatchExecutor.batch(keys,
  95:                 batch -> formMapper.selectByExample(buildExample(XhyForm.class, shId, "id", batch)));
  96:         AssertUtils.error(forms.size() != ids.size(), "原表单不存在，无法复制");
  97:         forms.forEach(form -> target.getForms().put(form.getId(), form));
  98:         List<XhyFormPage> pages = BatchExecutor.batch(keys,
  99:                 batch -> pageMapper.selectByExample(buildExample(XhyFormPage.class, shId, "formId", batch)));
 100:         target.getPages().putAll(pages.stream().collect(Collectors.groupingBy(XhyFormPage::getFormId)));
 101:         List<XhyFormField> fields = BatchExecutor.batch(keys,
 102:                 batch -> fieldMapper.selectByExample(buildExample(XhyFormField.class, shId, "formId", batch)));
 103:         target.getFields().putAll(fields.stream().collect(Collectors.groupingBy(XhyFormField::getFormId)));
 104:         Set<Long> children = fields.stream().map(XhyFormField::getRefForm)
 105:                 .filter(id -> id != null && id > 0).collect(Collectors.toSet());
 106:         loadDefinitions(shId, children, target, depth + 1);
 107:     }
```

### [9] role=service depth=3 class=com.shy.db.service.FormDefinitionCopyService sig=cloneDefinition(java.lang.Long,com.shy.db.service.FormDefinitionCopyService.Definitions,com.shy.db.service.FormDefinitionCopyService.CopyBatch,java.util.Map,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L115-L159 incomingBranch=None
```java
 115:     private void cloneDefinition(Long sourceId, Definitions source, CopyBatch target,
 116:                                  Map<Long, Long> formIds, Map<Long, Long> pageIds, Map<Long, Long> fieldIds) {
 117:         if (formIds.containsKey(sourceId)) {
 118:             return;
 119:         }
 120:         XhyForm form = BeanUtil.copyProperties(source.getForms().get(sourceId), XhyForm.class);
 121:         form.setId(SequenceUtils.getLongSequence());
 122:         form.setCreateTime(new Date());
 123:         form.setUpdateTime(new Date());
 124:         formIds.put(sourceId, form.getId());
 125:         target.getForms().add(form);
 126:         List<XhyFormPage> pages = source.getPages().getOrDefault(sourceId, Collections.emptyList());
 127:         pages.forEach(page -> pageIds.put(page.getId(), SequenceUtils.getLongSequence()));
 128:         for (XhyFormPage page : pages) {
 129:             XhyFormPage copy = BeanUtil.copyProperties(page, XhyFormPage.class);
 130:             copy.setId(pageIds.get(page.getId()));
 131:             copy.setFormId(form.getId());
 132:             copy.setRefPageId(pageIds.get(page.getRefPageId()));
 133:             copy.setCreateTime(new Date());
 134:             copy.setUpdateTime(new Date());
 135:             target.getPages().add(copy);
 136:         }
 137:         for (XhyFormField field : source.getFields().getOrDefault(sourceId, Collections.emptyList())) {
 138:             XhyFormField copy = BeanUtil.copyProperties(field, XhyFormField.class);
 139:             copy.setId(SequenceUtils.getLongSequence());
 140:             copy.setFormId(form.getId());
 141:             copy.setPageId(pageIds.getOrDefault(field.getPageId(), field.getPageId()));
 142:             copy.setCreateTime(new Date());
 143:             copy.setUpdateTime(new Date());
 144:             fieldIds.merge(field.getId(), copy.getId(), (previous, current) ->
 145:                     Objects.equals(previous, current) ? current : -1L);
 146:             if (field.getOldId() != null && field.getOldId() > 0) {
 147:                 Long previous = fieldIds.putIfAbsent(field.getOldId(), copy.getId());
 148:                 if (previous != null && !Objects.equals(previous, copy.getId())) {
 149:                     fieldIds.put(field.getOldId(), -1L);
 150:                 }
 151:             }
 152:             copy.setOldId(field.getOldId() == null || field.getOldId() <= 0 ? field.getId() : field.getOldId());
 153:             if (field.getRefForm() != null && field.getRefForm() > 0) {
 154:                 cloneDefinition(field.getRefForm(), source, target, formIds, pageIds, fieldIds);
 155:                 copy.setRefForm(formIds.get(field.getRefForm()));
 156:             }
 157:             target.getFields().add(copy);
 158:         }
 159:     }
```

### [10] role=service depth=3 class=com.shy.db.service.FormDefinitionCopyService sig=remapFields(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L161-L175 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=service depth=3 class=com.shy.db.service.FormDefinitionCopyService sig=copyTemplates(java.lang.Integer,com.shy.db.service.FormDefinitionCopyService.CopyBatch,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L196-L203 incomingBranch=None
```java
 196:     private void copyTemplates(Integer shId, CopyBatch batch, Map<Long, Long> fieldIds, Map<Long, Long> pageIds) {
 197:         for (XhyForm form : batch.getForms()) {
 198:             form.setDocTemplate(copyTemplate(shId, form.getDocTemplate(), fieldIds, pageIds));
 199:         }
 200:         for (XhyFormPage page : batch.getPages()) {
 201:             page.setDocTemplate(copyTemplate(shId, page.getDocTemplate(), fieldIds, pageIds));
 202:         }
 203:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=batchInsertForm(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L219-L224 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=batchInsertPage(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L212-L217 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=batchInsertField(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.FormDefinitionCopyService sig=buildExample(java.lang.Class,java.lang.Integer,java.lang.String,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L109-L113 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=other depth=4 class=com.shy.common.util.FormTemplateCopyUtils sig=replaceFormulaFieldIds(java.lang.String,java.util.Map) file=xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L124-L132 incomingBranch=L163 if (field.getFormParamLimit() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.FormDefinitionCopyService sig=copyOptions(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L177-L194 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.FormDefinitionCopyService sig=copyTemplate(java.lang.Integer,java.lang.String,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L205-L220 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=5 class=com.shy.common.util.FormTemplateCopyUtils sig=replaceByPattern(java.lang.String,java.util.regex.Pattern,java.util.function.Function,java.util.function.BiFunction) file=xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L244-L264 incomingBranch=L163 if (field.getFormParamLimit() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=5 class=com.shy.common.util.FormTemplateCopyUtils sig=getMappedId(java.util.regex.Matcher,java.util.Map) file=xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L113-L122 incomingBranch=L163 if (field.getFormParamLimit() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=5 class=com.shy.common.util.COSClientUtils sig=getFileBytesFromUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=5 class=com.shy.common.util.FormTemplateCopyUtils sig=replaceTemplatePlaceholdersInDocx(byte[],java.util.Map,java.util.Map) file=xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L27-L40 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
