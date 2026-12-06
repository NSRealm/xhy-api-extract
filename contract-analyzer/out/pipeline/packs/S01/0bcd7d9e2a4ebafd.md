# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::0bcd7d9e2a4ebafd`
- routeId: `0bcd7d9e2a4ebafd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/server/form/getConditions`
- resolvedPath: `/server/form/getConditions`
- controller: `FormServer`
- handlerSignature: `com.shy.server.FormServer#getConditions(java.lang.Integer,java.lang.Long,java.lang.Integer)`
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
| subjectId | query | java.lang.Long | True |  |  |
| subjectType | query | java.lang.Integer | True |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L63`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L929`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_field_search_condition, xhy_form_field, zp_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_field_search_condition | operation=searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L41 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFieldSearchConditionMapper.xml#L22-38 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L41 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFieldSearchConditionMapper.xml#L22-38 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByExample(certExample) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L928 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L62 if (!handlerMap.containsKey(subjectEnum)) | snippet=new BizException("不支持该列表类型") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L63
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(certs.isEmpty(),"该分类下没有证书,请先前往模板编辑中设置！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L929

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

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
- 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.FormServer sig=getConditions(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/server/FormServer.java#L258-L261 incomingBranch=None
```java
 258:     @GetMapping("getConditions")
 259:     public List<FieldSearchConditionBo> getConditions(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType) {
 260:         return fieldSearchService.getConditions(shId, subjectId, subjectType);
 261:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FieldSearchServiceImpl sig=getConditions(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L39-L48 incomingBranch=None
```java
  39:     @Override
  40:     public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, Integer subjectType) {
  41:         List<XhyFieldSearchCondition> conditionList = searchConditionMapper.getConditionsWithFieldName(shId, subjectId, subjectType);
  42:         List<FieldSearchConditionBo> conditionBos = conditionList.stream().map(e -> {
  43:             FieldSearchConditionBo conditionBo = new FieldSearchConditionBo();
  44:             BeanUtils.copyProperties(e, conditionBo);
  45:             return conditionBo;
  46:         }).collect(Collectors.toList());
  47:         return searchFieldGetHandlerContext.getConditions(shId, subjectType, subjectId, conditionBos);
  48:     }
```

### [3] role=component depth=2 class=com.shy.db.context.SearchFieldGetHandlerContext sig=getConditions(java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L60-L67 incomingBranch=None
```java
  60:     public List<FieldSearchConditionBo> getConditions(Integer shId, Integer subjectType, Long subjectId, List<FieldSearchConditionBo> conditionList) {
  61:         SubjectEnum subjectEnum = SubjectEnum.getByType(subjectType);
  62:         if (!handlerMap.containsKey(subjectEnum)) {
  63:             throw new BizException("不支持该列表类型");
  64:         }
  65: 
  66:         return handlerMap.get(subjectEnum).getConditions(shId, subjectId, conditionList);
  67:     }
```

### [4] role=component depth=3 class=com.shy.db.handler.searchField.PractitionerSearchFieldGetHandler sig=getConditions(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/handler/searchField/PractitionerSearchFieldGetHandler.java#L30-L33 incomingBranch=None
```java
  30:     @Override
  31:     public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, List<FieldSearchConditionBo> conditionList) {
  32:         return conditionList;
  33:     }
```

### [5] role=component depth=3 class=com.shy.db.handler.searchField.CertClassificationSearchFieldGetHandler sig=getConditions(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/handler/searchField/CertClassificationSearchFieldGetHandler.java#L35-L48 incomingBranch=None
```java
  35:     @Override
  36:     public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, List<FieldSearchConditionBo> conditionList) {
  37:         Map<String, XhyFormField> fieldMap = certService.getIntersectionFieldMap(shId, subjectId.intValue());
  38:         return conditionList.stream().map(e -> {
  39:             String property = StaticFieldPool.getFieldPropertyById(e.getFieldId());
  40:             XhyFormField certPermit = fieldMap.get(property);
  41:             if (certPermit == null) {
  42:                 return null;
  43:             }
  44:             e.setFieldName(certPermit.getFieldName());
  45:             e.setParamType(certPermit.getParamType());
  46:             return e;
  47:         }).filter(Objects::nonNull).collect(Collectors.toList());
  48:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.CertServiceImpl sig=getIntersectionFieldMap(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L168-L171 incomingBranch=None
```java
 168:     @Override
 169:     public Map<String, XhyFormField> getIntersectionFieldMap(Integer shId, Integer classificationId) {
 170:         return certTemplateService.getIntersectionFieldMap(shId, classificationId);
 171:     }
```

### [7] role=service depth=5 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getIntersectionFieldMap(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L421-L436 incomingBranch=None
```java
 421:     @Override
 422:     public Map<String, XhyFormField> getIntersectionFieldMap(Integer shId, Integer classificationId) {
 423:         List<XhyFormField> classificationFields = getClassificationFields(shId, classificationId);
 424:         Map<Long, List<String>> formPropertyMap = classificationFields.stream()
 425:                 .filter(e -> CERT_PROPERTY_ID_MAP.containsKey(e.getFieldProperty()))
 426:                 .collect(groupingBy(XhyFormField::getFormId, Collectors.mapping(XhyFormField::getFieldProperty, Collectors.toList())));
 427:         List<List<String>> groupFields = new ArrayList<>(formPropertyMap.values());
 428:         List<String> result = groupFields.get(0);
 429:         for (List<String> groupField : groupFields) {
 430:             result = (List<String>) CollUtil.intersection(result, groupField);
 431:         }
 432:         Map<String, XhyFormField> propertyMap = classificationFields.stream()
 433:                 .filter(e -> CERT_PROPERTY_ID_MAP.containsKey(e.getFieldProperty()))
 434:                 .collect(Collectors.toMap(XhyFormField::getFieldProperty, e -> e, (a, b) -> a));
 435:         return result.stream().collect(Collectors.toMap(e -> e, propertyMap::get));
 436:     }
```

### [8] role=service depth=6 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getClassificationFields(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L922-L932 incomingBranch=None
```java
 922:     private List<XhyFormField> getClassificationFields(Integer shId, Integer classificationId) {
 923:         // 按 shId + classificationId 取分类下模板：分类 id 来自请求，单靠它会跨租户
 924:         ZPExample certExample = new ZPExample(ZpCert.class);
 925:         certExample.and().andEqualTo("shId", shId)
 926:                 .andEqualTo("classificationId", classificationId)
 927:                 .andEqualTo("deleted", 0);
 928:         List<ZpCert> certs = certMapper.selectByExample(certExample);
 929:         AssertUtils.error(certs.isEmpty(), "该分类下没有证书,请先前往模板编辑中设置！");
 930:         List<Long> formIds = certs.stream().map(ZpCert::getFormId).collect(Collectors.toList());
 931:         return formService.getFieldsByFormIds(shId, formIds, true);
 932:     }
```

### [9] role=service depth=7 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937 incomingBranch=None
```java
2921:     @Override
2922:     public List<XhyFormField> getFieldsByFormIds(Integer shId, List<Long> formIds, Boolean onlyShow) {
2923:         if (CollUtil.isEmpty(formIds)) {
2924:             return Collections.emptyList();
2925:         }
2926:         ZPExample example = new ZPExample(XhyFormField.class);
2927:         Example.Criteria criteria = example.createCriteria().andEqualTo("deleted", 0)
2928:                 .andIn("formId", formIds);
2929:         if (onlyShow!= null && onlyShow) {
2930:             criteria.andEqualTo("onShow", 1);
2931:         }
2932:         if (shId != null) {
2933:             criteria.andEqualTo("shId", shId);
2934:         }
2935:         example.setOrderByClause("page_id,sort_order");
2936:         return fieldMapper.selectByExample(example);
2937:     }
```
