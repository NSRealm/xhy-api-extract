# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2ac0b3fef6ffa9f1`
- routeId: `2ac0b3fef6ffa9f1`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/pcWeb/expert/showDirectoryFields`
- resolvedPath: `/pcWeb/expert/showDirectoryFields`
- controller: `PcExpertController`
- handlerSignature: `com.shy.pcWeb.controller.PcExpertController#showDirectoryFields(java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/pcWeb/controller/PcExpertController.java`
- handlerSummary: 获取名录表头/详情字段
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.domain-mapping-api] 官网域名映射租户/站点注入（xhy-api @DomainMapping）；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L65-L67`、`xhy-api/src/main/java/com/shy/pcWeb/config/DomainMappingResolverRegistrar.java#L34-L70`、`xhy-api/src/main/java/com/shy/pcWeb/config/ShIdDomainMappingResolver.java#L29-L145`、`xhy-api/src/main/java/com/shy/pcWeb/config/anno/DomainMapping.java#L14-L17`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| mappingShId | context | java.lang.Integer | False |  | pcWeb.domainShId |
| location | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_dynamic_field_show, xhy_form_field, xhy_global_form_config, xhy_static_list_column_config
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_dynamic_field_show | operation=dynamicFieldShowMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L74 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_static_list_column_config | operation=staticListColumnConfigMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L63 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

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
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.pcWeb.controller.PcExpertController sig=showDirectoryFields(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/pcWeb/controller/PcExpertController.java#L51-L55 incomingBranch=None
```java
  51:     @GetMapping("showDirectoryFields")
  52:     @Operation(summary="获取名录表头/详情字段")
  53:     public Object showDirectoryFields(@DomainMapping Integer mappingShId,@RequestParam Integer location) {
  54:         return ResponseUtil.ok(dynamicFieldShowService.getShowFieldsByType(mappingShId, 3, location));
  55:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getShowFieldsByType(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L377-L381 incomingBranch=None
```java
 377:     @Override
 378:     public List<FormFieldBo> getShowFieldsByType(Integer shId, Integer type, Integer location) {
 379:         Long formId = getFormIdByType(shId, type);
 380:         return getShowFields(shId, formId, location);
 381:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getFormIdByType(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L383-L394 incomingBranch=None
```java
 383:     private Long getFormIdByType(Integer shId, Integer type) {
 384:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 385:         Long formId;
 386:         if (type == 1) {
 387:             formId = formConfig.getPersonalMemberForm();
 388:         } else if (type == 2) {
 389:             formId = formConfig.getCompanyMemberForm();
 390:         } else {
 391:             formId = formConfig.getExpertForm();
 392:         }
 393:         return formId;
 394:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getShowFields(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L205-L254 incomingBranch=None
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

### [5] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L62-L65 incomingBranch=None
```java
  62:     @Override
  63:     public List<XhyDynamicFieldShow> getByFormIdAndLocation(Integer shId, Long formId, Integer location){
  64:         return queryByFormIdAndLocation(shId, formId, location);
  65:     }
```

### [7] role=other depth=3 class=com.shy.common.util.FunctionUtils sig=mapMerge() file=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L14-L16 incomingBranch=None
```java
  14:     public static <T> BinaryOperator<T> mapMerge() {
  15:         return (a,b) -> a;
  16:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488 incomingBranch=None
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

### [9] role=service depth=3 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=virtualTemplateMap() file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L256-L266 incomingBranch=None
```java
 256:     /**
 257:      * 汇总各 {@link VirtualFieldCandidateProvider} 的虚拟模板，按 fieldId 建索引，用于 getShowFields / getSelectedFields 兜底。
 258:      * 若不同 Provider 出现相同 fieldId，后遍历到的 Bean 会覆盖前者，故 fieldId 应在全库虚拟列维度唯一。
 259:      */
 260:     private Map<Long, FormFieldBo> virtualTemplateMap() {
 261:         Map<Long, FormFieldBo> map = new HashMap<>();
 262:         for (VirtualFieldCandidateProvider p : virtualFieldCandidateProviders) {
 263:             map.putAll(p.virtualTemplatesByFieldId());
 264:         }
 265:         return map;
 266:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=queryByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L67-L75 incomingBranch=None
```java
  67:     private List<XhyDynamicFieldShow> queryByFormIdAndLocation(Integer shId, Long formId, Integer location) {
  68:         ZPExample example = new ZPExample(XhyDynamicFieldShow.class);
  69:         example.and().andEqualTo("shId", shId)
  70:                 .andEqualTo("formId", formId)
  71:                 .andEqualTo("location", location)
  72:                 .andEqualTo("deleted", false);
  73:         example.setOrderByClause(" sort ");
  74:         return dynamicFieldShowMapper.selectByExample(example);
  75:     }
```

### [12] role=component depth=4 class=com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider sig=virtualTemplatesByFieldId() file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L33-L36 incomingBranch=None
```java
  33:     @Override
  34:     public Map<Long, FormFieldBo> virtualTemplatesByFieldId() {
  35:         return loadFromStaticListColumnConfig();
  36:     }
```

### [13] role=component depth=5 class=com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider sig=loadFromStaticListColumnConfig() file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L54-L75 incomingBranch=None
```java
  54:     /**
  55:      * 按 sub_type、sort_order；同一 field_id 多 sub_type 时保留第一条。
  56:      */
  57:     private Map<Long, FormFieldBo> loadFromStaticListColumnConfig() {
  58:         ZPExample example = new ZPExample(XhyStaticListColumnConfig.class);
  59:         example.and()
  60:                 .andEqualTo("listType", ListColumnTypeEnum.CERT.getType())
  61:                 .andEqualTo("deleted", 0);
  62:         example.setOrderByClause("sub_type, sort_order");
  63:         List<XhyStaticListColumnConfig> rows = staticListColumnConfigMapper.selectByExample(example);
  64:         if (CollUtil.isEmpty(rows)) {
  65:             return Collections.emptyMap();
  66:         }
  67:         Map<Long, FormFieldBo> map = new LinkedHashMap<>();
  68:         for (XhyStaticListColumnConfig row : rows) {
  69:             if (row.getFieldId() == null) {
  70:                 continue;
  71:             }
  72:             map.putIfAbsent(row.getFieldId(), rowToTemplate(row));
  73:         }
  74:         return map;
  75:     }
```

### [14] role=component depth=6 class=com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider sig=rowToTemplate(com.shy.db.entity.XhyStaticListColumnConfig) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L77-L88 incomingBranch=None
```java
  77:     private static FormFieldBo rowToTemplate(XhyStaticListColumnConfig row) {
  78:         FormFieldBo bo = new FormFieldBo();
  79:         bo.setId(row.getFieldId());
  80:         bo.setFieldProperty(row.getProp());
  81:         bo.setFieldName(row.getLabel());
  82:         bo.setParamType(row.getFieldType());
  83:         bo.setEditable(false);
  84:         bo.setRequired(false);
  85:         bo.setFixed(true);
  86:         bo.setSortOrder(row.getSortOrder() != null ? row.getSortOrder() : 0);
  87:         return bo;
  88:     }
```
