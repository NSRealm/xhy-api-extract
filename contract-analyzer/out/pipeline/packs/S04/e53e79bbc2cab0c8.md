# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e53e79bbc2cab0c8`
- routeId: `e53e79bbc2cab0c8`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/listColumnConfig/searchAbleFields`
- resolvedPath: `/mms/listColumnConfig/searchAbleFields`
- controller: `MmsListColumnConfigController`
- handlerSignature: `com.shy.mms.controller.MmsListColumnConfigController#searchAbleFields(com.shy.db.vo.ListColumnSearchFieldsDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsListColumnConfigController.java`
- handlerSummary: 获取可搜索的字段
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| fieldsDto | body | com.shy.db.vo.ListColumnSearchFieldsDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_static_list_column_config
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_static_list_column_config | operation=staticListColumnConfigMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L119 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample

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
- 0

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsListColumnConfigController sig=searchAbleFields(com.shy.db.vo.ListColumnSearchFieldsDto) file=xhy-api/src/main/java/com/shy/mms/controller/MmsListColumnConfigController.java#L55-L60 incomingBranch=None
```java
  55:     @PostMapping("searchAbleFields")
  56:     @Operation(summary = "获取可搜索的字段")
  57:     public Object searchAbleFields(@RequestBody ListColumnSearchFieldsDto fieldsDto) {
  58:         List<SearchFieldVo> searchFieldVos = listColumnConfigService.searchAbleFields(fieldsDto);
  59:         return ResponseUtil.ok(searchFieldVos);
  60:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ListColumnConfigServiceImpl sig=searchAbleFields(com.shy.db.vo.ListColumnSearchFieldsDto) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L293-L334 incomingBranch=None
```java
 293:     @Override
 294:     public List<SearchFieldVo> searchAbleFields(ListColumnSearchFieldsDto fieldsDto) {
 295:         //特殊列
 296:         List<XhyStaticListColumnConfig> defaultColumns = getStaticListColumnConfigs(fieldsDto.getListType(), fieldsDto.getSubType());
 297:         //表单列
 298:         Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldsDto.getFieldIds());
 299:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(fieldsDto.getShId());
 300:         //需要过滤的列
 301:         Long contactPageId = formService.getContactPageId(fieldsDto.getShId(), formConfig.getCompanyMemberForm());
 302:         //有一些字段可以通过通用搜索，这些字段需要过滤掉
 303:         List<String> filterProps = defaultColumns.stream().map(XhyStaticListColumnConfig::getProp).collect(Collectors.toList());
 304:         List<SearchFieldVo> fieldSearch = fieldsDto.getFieldIds().stream().filter(fieldMap::containsKey).map(fieldMap::get)
 305:                 //过滤不支持搜索的字段
 306:                 .filter(e -> FormFieldTypeEnum.canSearch(e.getParamType()))
 307:                 .filter(e -> !StaticFieldPool.MEMBER_NO.getFieldProperty().equals(e.getFieldProperty()))
 308:                 //过滤综合搜索字段
 309:                 //.filter(e -> !filterProps.contains(e.getFieldProperty()))
 310:                 //过滤联络人表单
 311:                 .filter(e -> !e.getPageId().equals(contactPageId))
 312:                 .map(e -> {
 313:                     SearchFieldVo searchFieldVo = new SearchFieldVo();
 314:                     searchFieldVo.fromField(e.trans2Bo());
 315:                     return searchFieldVo;
 316:                 }).collect(Collectors.toList());
 317:         Map<String, XhyFormField> propertyFieldMap = fieldMap.values().stream().collect(Collectors.toMap(XhyFormField::getFieldProperty, e -> e,(a,b)->a));
 318:         List<SearchFieldVo> bizSearch = defaultColumns.stream().filter(XhyStaticListColumnConfig::getSearchAble).map(e -> {
 319:             SearchFieldVo searchFieldVo = new SearchFieldVo();
 320:             searchFieldVo.setParamType(e.getFieldType());
 321:             searchFieldVo.setFieldId(e.getFieldId());
 322:             searchFieldVo.setBiz(true);
 323:             searchFieldVo.setFieldName(e.getLabel());
 324:             searchFieldVo.setFieldProperty(e.getProp());
 325:             searchFieldVo.setOptions(e.getSearchOption());
 326:             if (propertyFieldMap.containsKey(e.getProp())) {
 327:                 XhyFormField field = propertyFieldMap.get(e.getProp());
 328:                 searchFieldVo.setFormParamLimit(field.getFormParamLimit());
 329:             }
 330:             return searchFieldVo;
 331:         }).collect(Collectors.toList());
 332:         bizSearch.addAll(fieldSearch);
 333:         return bizSearch;
 334:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ListColumnConfigServiceImpl sig=getStaticListColumnConfigs(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L112-L120 incomingBranch=None
```java
 112:     private List<XhyStaticListColumnConfig> getStaticListColumnConfigs(Integer listType, Integer subType) {
 113:         ZPExample example = new ZPExample(XhyStaticListColumnConfig.class);
 114:         example.or()
 115:                 .andEqualTo("subType", subType)
 116:                 .andEqualTo("listType", listType)
 117:                 .andEqualTo("deleted", 0);
 118:         example.setOrderByClause("sort_order");
 119:         return staticListColumnConfigMapper.selectByExample(example);
 120:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488 incomingBranch=None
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

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getContactPageId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L7036-L7041 incomingBranch=None
```java
7036:     @Override
7037:     public Long getContactPageId(Integer shId, Long companyMemberForm) {
7038:         List<XhyFormPage> pageList = getPageList(shId, companyMemberForm);
7039:         return pageList.stream().filter(e -> e.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()))
7040:                 .map(XhyFormPage::getId).findAny().orElse(null);
7041:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=None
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
