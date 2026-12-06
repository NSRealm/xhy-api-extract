# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fada6f8f3bd024f8`
- routeId: `fada6f8f3bd024f8`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/pcWeb/memberOffer/searchFields`
- resolvedPath: `/pcWeb/memberOffer/searchFields`
- controller: `PcMemberOfferController`
- handlerSignature: `com.shy.pcWeb.controller.PcMemberOfferController#searchFields(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java`
- handlerSummary: 获取任职名录搜索条件
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.domain-mapping-api] 官网域名映射租户/站点注入（xhy-api @DomainMapping）；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L65-L67`、`xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L34-L70`、`xhy-api/src/main/java/com/shy/pcWeb/config/ShIdDomainMappingResolver.java#L29-L145`、`xhy-api/src/main/java/com/shy/pcWeb/config/anno/DomainMapping.java#L14-L17`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| mappingShId | context | java.lang.Integer | False |  | pcWeb.domainShId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L48`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, xhy_dynamic_field_show, xhy_form_field, xhy_global_form_config, xhy_static_list_column_config, zp_chamber_branch, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L105 if (branchOptions == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L348 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L116 if (offerJobOptions == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_dynamic_field_show | operation=dynamicFieldShowMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L74 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | branch=L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(id) | branch=L252 if (branchType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_static_list_column_config | operation=staticListColumnConfigMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L63 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L47 if (!map.containsKey(subjectType.getKey())) | snippet=new BizException("不支持搜索该类型") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L48

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=27 | reason=LLM 源码切片仅保留前 24/27 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 4 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.pcWeb.controller.PcMemberOfferController sig=searchFields(java.lang.Integer) file=xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L62-L69 incomingBranch=None
```java
  62:     @GetMapping("searchFields")
  63:     @Operation(summary = "获取任职名录搜索条件")
  64:     public Object searchFields(@DomainMapping Integer mappingShId) {
  65:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(mappingShId);
  66:         List<SearchFieldVo> searchFields = dynamicFieldShowService.getShowFields2Search(mappingShId, formConfig.getOfferForm(), 2);
  67:         fillOfferDirectorySearchOptions(mappingShId, searchFields);
  68:         return ResponseUtil.ok(searchFields);
  69:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getShowFields2Search(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L173-L176 incomingBranch=None
```java
 173:     @Override
 174:     public List<SearchFieldVo> getShowFields2Search(Integer shId, Long formId, Integer location) {
 175:         return getShowFields2Search(shId, formId, location, false);
 176:     }
```

### [4] role=controller depth=1 class=com.shy.pcWeb.controller.PcMemberOfferController sig=fillOfferDirectorySearchOptions(java.lang.Integer,java.util.List) file=xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L98-L124 incomingBranch=None
```java
  98:     private void fillOfferDirectorySearchOptions(Integer shId, List<SearchFieldVo> searchFields) {
  99:         List<FormOption> branchOptions = null;
 100:         List<FormOption> offerJobOptions = null;
 101:         for (SearchFieldVo searchField : searchFields) {
 102:             String fieldProperty = searchField.getFieldProperty();
 103:             if (StaticFieldPool.BRANCH_ID.getFieldProperty().equals(fieldProperty)
 104:                     || StaticFieldPool.OFFER_BRANCH.getFieldProperty().equals(fieldProperty)) {
 105:                 if (branchOptions == null) {
 106:                     branchOptions = chamberBranchService.getChamberBranchesWithoutSettle(shId).stream()
 107:                             .map(this::branchToOption)
 108:                             .collect(Collectors.toList());
 109:                 }
 110:                 searchField.setOptions(branchOptions);
 111:                 continue;
 112:             }
 113:             if (StaticFieldPool.JOB_ID.getFieldProperty().equals(fieldProperty)
 114:                     || StaticFieldPool.APPLY_JOB.getFieldProperty().equals(fieldProperty)
 115:                     || StaticFieldPool.OFFER_JOB.getFieldProperty().equals(fieldProperty)) {
 116:                 if (offerJobOptions == null) {
 117:                     offerJobOptions = jobService.findByShId(shId, null, 2).stream()
 118:                             .map(this::jobToOption)
 119:                             .collect(Collectors.toList());
 120:                 }
 121:                 searchField.setOptions(offerJobOptions);
 122:             }
 123:         }
 124:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getShowFields2Search(java.lang.Integer,java.lang.Long,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L178-L203 incomingBranch=None
```java
 178:     private List<SearchFieldVo> getShowFields2Search(Integer shId, Long formId, Integer location, boolean externalDisplay) {
 179:         List<FormFieldBo> showFields = getShowFields(shId, formId, location);
 180:         return showFields.stream().filter(e -> FormFieldTypeEnum.canSearch(e.getParamType())).map(e -> {
 181:             SearchFieldVo searchFieldVo = new SearchFieldVo();
 182:             searchFieldVo.fromField(e);
 183:             if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB.getFieldProperty().equals(e.getFieldProperty())) {
 184:                 SubjectSearchHandler searchHandler = subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.JOB_SEARCH);
 185:                 List<AbstractSubject> subjectList = searchHandler.getSubjectList(shId, null, externalDisplay);
 186:                 List<FormOption> optionList = subjectList.stream().map(AbstractSubject::toFormOption).collect(Collectors.toList());
 187:                 searchFieldVo.setOptions(optionList);
 188:             }
 189:             if (StaticFieldPool.INDUSTRY_IDS.getFieldProperty().equals(e.getFieldProperty())) {
 190:                 SubjectSearchHandler searchHandler = subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.CLASSIFICATION_SEARCH);
 191:                 List<AbstractSubject> subjectList = searchHandler.getSubjectList(shId, null, ClassificationTypeEnum.INDUSTRY.getType());
 192:                 List<FormOption> optionList = subjectList.stream().map(AbstractSubject::toFormOption).collect(Collectors.toList());
 193:                 searchFieldVo.setOptions(optionList);
 194:             }
 195:             if (StaticFieldPool.CLASSIFICATION_ID_LIST.getFieldProperty().equals(e.getFieldProperty())) {
 196:                 SubjectSearchHandler searchHandler = subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.CLASSIFICATION_SEARCH);
 197:                 List<AbstractSubject> subjectList = searchHandler.getSubjectList(shId, null, ClassificationTypeEnum.EXPERT.getType());
 198:                 List<FormOption> optionList = subjectList.stream().map(AbstractSubject::toFormOption).collect(Collectors.toList());
 199:                 searchFieldVo.setOptions(optionList);
 200:             }
 201:             return searchFieldVo;
 202:         }).collect(Collectors.toList());
 203:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getChamberBranchesWithoutSettle(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L341-L349 incomingBranch=L105 if (branchOptions == null)
```java
 341:     @Override
 342:     public List<TkChamberBranch> getChamberBranchesWithoutSettle(Integer shId) {
 343:         ZPExample example = new ZPExample(TkChamberBranch.class);
 344:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
 345:                 .andNotEqualTo("branchType", 3)
 346:                 .andCondition(UPLINE_ONLINE_CONDITION);
 347:         example.setOrderByClause("branch_type,sort_order");
 348:         return chamberBranchMapper.selectByExample(example);
 349:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=findByShId(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L268-L271 incomingBranch=L116 if (offerJobOptions == null)
```java
 268:     @Override
 269:     public List<TKJob> findByShId(Integer shId, @Nullable Integer branchId, Integer type) {
 270:         return getByShId(shId, branchId, type, null, null);
 271:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getShowFields(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L205-L254 incomingBranch=None
```java
 205:     @Override
 206:     public List<FormFieldBo> getShowFields(Integer shId, Long formId, Integer location) {
 207:         List<XhyDynamicFieldShow> showList = getByFormIdAndLocation(shId, formId, location);
 208:         if (showList.isEmpty()) {
 209:             return Collections.emptyList();
 210:         }
 211:         Map<Long, Integer> sortMap = showList.stream().collect(Collectors.toMap(XhyDynamicFieldShow::getFieldId, XhyDynamicFieldShow::getSortOrder, FunctionUtils.mapMerge()));
 212:         Map<Long, Boolean> coverMap = showList.stream().collect(Collectors.toMap(XhyDynamicFieldShow::getFieldId, XhyDynamicFieldShow::getNeedCover, FunctionUtils.mapMerge()));
 213:         Map<Long, Boolean> markExpiredMap = showList.stream().collect(Collectors.toMap(XhyDynamicFieldShow::getFieldId, e -> Boolean.TRUE.equals(e.getMarkExpired()), FunctionUtils.mapMerge()));
 214:         Map<Long, String> columnWidthMap = showList.stream().collect(Collectors.toMap(XhyDynamicFieldShow::getFieldId,
 215:                 e -> StringUtils.defaultString(e.getColumnWidth()), FunctionUtils.mapMerge()));
 216: 
 217:         Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(new ArrayList<>(sortMap.keySet()));
 218:         // 字段 id 全局自增，但虚拟字段 id 与静态列共用小整数；读元数据时过滤他租户行，命中不了一律走虚拟兜底
 219:         fieldMap.entrySet().removeIf(e -> !Objects.equals(e.getValue().getShId(), shId));
 220: 
 221:         List<FormFieldBo> result = fieldMap.values().stream().map(XhyFormField::trans2Bo)
 222:                 .peek(e -> {
 223:                     e.setNeedCover(coverMap.get(e.getId()));
 224:                     e.setMarkExpired(markExpiredMap.get(e.getId()));
 225:                     e.setColumnWidth(columnWidthMap.get(e.getId()));
 226:                 })
 227:                 .collect(Collectors.toList());
 228: 
 229:         // 兜底：配置里有、但 xhy_form_field 查不到的，由各 VirtualFieldCandidateProvider 提供的虚拟模板补回
 230:         Map<Long, FormFieldBo> virtualTemplateMap = virtualTemplateMap();
 231:         sortMap.keySet().stream()
 232:                 .filter(id -> !fieldMap.containsKey(id) && virtualTemplateMap.containsKey(id))
 233:                 .forEach(id -> {
 234:                     FormFieldBo virtualBo = FormFieldBo.copyVirtualTemplate(virtualTemplateMap.get(id));
 235:                     virtualBo.setFormId(formId);
 236:                     virtualBo.setShId(shId);
 237:                     virtualBo.setSortOrder(sortMap.get(id));
 238:                     virtualBo.setNeedCover(coverMap.get(id));
 239:                     virtualBo.setMarkExpired(markExpiredMap.get(id));
 240:                     virtualBo.setColumnWidth(columnWidthMap.get(id));
 241:                     result.add(virtualBo);
 242:                 });
 243: 
 244:         // location 为"列表类"场景时，按用户自定义 sort 排序
 245:         // 2 = 查询结果列表字段；4 = 名片名录-名录列表字段
 246:         if (location != null && (location == 2 || location == 4)) {
 247:             return result.stream()
 248:                     .sorted(Comparator.comparingInt(e -> sortMap.get(e.getId())))
 249:                     .collect(Collectors.toList());
 250:         }
 251:         return result.stream()
 252:                 .sorted(Comparator.comparing(FormFieldBo::getPageId).thenComparing(FormFieldBo::getSortOrder))
 253:                 .collect(Collectors.toList());
 254:     }
```

### [10] role=component depth=3 class=com.shy.db.context.SubjectSearchContext sig=getSubjectSearchHandler(com.shy.common.enums.SubjectSearchEnum) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L46-L51 incomingBranch=L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)
```java
  46:     public SubjectSearchHandler getSubjectSearchHandler(SubjectSearchEnum subjectType) {
  47:         if (!map.containsKey(subjectType.getKey())) {
  48:             throw new BizException("不支持搜索该类型");
  49:         }
  50:         return map.get(subjectType.getKey());
  51:     }
```

### [11] role=component depth=3 class=com.shy.db.abstracts.search.handler.ClassificationSearchHandler sig=getSubjectList(java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/abstracts/search/handler/ClassificationSearchHandler.java#L32-L41 incomingBranch=L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)
```java
  32:     @Override
  33:     public List<AbstractSubject> getSubjectList(Integer shId, String keyword, Integer subType) {
  34:         List<XhyClassification> classifications = classificationService.getListByType(shId, subType, true);
  35:         return classifications.stream().map(e -> {
  36:             AbstractSubject abstractSubject = new AbstractSubject();
  37:             abstractSubject.setSubjectId(e.getId().longValue());
  38:             abstractSubject.setSubjectName(e.getTagName());
  39:             return abstractSubject;
  40:         }).collect(Collectors.toList());
  41:     }
```

### [12] role=component depth=3 class=com.shy.db.abstracts.search.handler.CompanySearchHandler sig=getSubjectList(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/abstracts/search/handler/CompanySearchHandler.java#L31-L45 incomingBranch=L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)
```java
  31:     @Override
  32:     public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
  33:         PageHelper.startPage(1, 10);
  34:         List<XhyCompany> companyList = companyService.getCompanyListDataSource(shId, keyword);
  35:         if (companyList == null || companyList.isEmpty()) {
  36:             return new ArrayList<>();
  37:         }
  38: 
  39:         return companyList.stream().map(e -> {
  40:             AbstractSubject subject = new AbstractSubject();
  41:             subject.setSubjectId(e.getId());
  42:             subject.setSubjectName(e.getCompanyName());
  43:             return subject;
  44:         }).collect(Collectors.toList());
  45:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.JobServiceImpl sig=getByShId(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L239-L266 incomingBranch=L116 if (offerJobOptions == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=4 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L62-L65 incomingBranch=None
```java
  62:     @Override
  63:     public List<XhyDynamicFieldShow> getByFormIdAndLocation(Integer shId, Long formId, Integer location){
  64:         return queryByFormIdAndLocation(shId, formId, location);
  65:     }
```

### [15] role=other depth=4 class=com.shy.common.util.FunctionUtils sig=mapMerge() file=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L14-L16 incomingBranch=None
```java
  14:     public static <T> BinaryOperator<T> mapMerge() {
  15:         return (a,b) -> a;
  16:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488 incomingBranch=None
```java
1480:     @Override
1481:     public Map<Long, XhyFormField> getFieldByIds(List<Long> fieldIds) {
1482:         if (fieldIds.isEmpty()) {
1483:             return new HashMap<>(0);
1484:         }
1485:         ZPExample example = new ZPExample(XhyFormField.class);
1486:         example.or().andIn("id", fieldIds).andEqualTo("deleted", 0);
1487:         return fieldMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
1488:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=virtualTemplateMap() file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L256-L266 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L38-L41 incomingBranch=L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)
```java
  38:     @Override
  39:     public List<XhyClassification> getListByType(Integer shId, Integer type, Boolean isShow) {
  40:         return getListByType(shId, type, null, isShow, null, null);
  41:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=getCompanyListDataSource(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L138-L141 incomingBranch=L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getBranchType(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L422-L432 incomingBranch=L252 if (branchType == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=queryByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L67-L75 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=5 class=com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider sig=virtualTemplatesByFieldId() file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L33-L36 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60 incomingBranch=L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.CompanyQueryService sig=getCompanyListDataSource(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L54-L54 incomingBranch=L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
