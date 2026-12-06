# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::f2fb7d68efea4ac2`
- routeId: `f2fb7d68efea4ac2`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/dashboard/formStat`
- resolvedPath: `/admin/dashboard/formStat`
- controller: `AdminDashboardController`
- handlerSignature: `com.shy.admin.controller.AdminDashboardController#formStat(com.shy.db.vo.FormStatReqVo)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminDashboardController.java`
- handlerSummary: 表单统计结果（数据看板）
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [tenant.sh-id-param-match] 看板与数据空间请求参数 shId 与令牌租户一致性校验；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L48-L49`、`xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L44-L50`、`xhy-common/src/main/java/com/shy/common/interceptor/TenantShIdInterceptor.java#L22-L56`、`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L54-L62`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| reqVo | body | com.shy.db.vo.FormStatReqVo | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L357`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6614`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6836`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_form_stat
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_stat | operation=formStatMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L357 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_stat | operation=formStatMapper.selectByPrimaryKey(formStatId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4668 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_stat | operation=formStatMapper.selectByPrimaryKeyWithTenant(searchBo.getFormStatId(),searchBo.getShId()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4530 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getFormStat(searchBo.getShId(),formStat,searchConditions) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4545 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L143-191 | dynamicTags=foreach/if/trim
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByPrimaryKey(fieldId) | branch=L6830 if (CollUtil.isNotEmpty(searchVos)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getUnionStat(shId,formStat.getFormId(),groupFields,cfg.getFieldIds(),aggFunc,resultField,searchConditions) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4638 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L198-229 | dynamicTags=foreach/if/trim
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4542 if (CollUtil.isNotEmpty(searchConditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(id == null || formStatMapper.selectByPrimaryKeyWithTenant(id,shId) == null,"未找到统计报表！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L357
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formStat == null,"获取表单统计配置失败！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6614
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L6830 if (CollUtil.isNotEmpty(searchVos)) | snippet=AssertUtils.error(field == null,"查询字段信息为空！请检查参数") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6836
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4531 if (formStat == null) | snippet=new ValidateException("未找到统计报表！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4532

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
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminDashboardController sig=formStat(com.shy.db.vo.FormStatReqVo) file=xhy-api/src/main/java/com/shy/admin/controller/AdminDashboardController.java#L132-L138 incomingBranch=None
```java
 132:     @PostMapping("formStat")
 133:     @Operation(summary = "表单统计结果（数据看板）")
 134:     public ApiResult<FormStatRespVo> formStat(@RequestBody FormStatReqVo reqVo) {
 135:         // 看板统计只允许访问本协会的统计配置
 136:         formService.assertFormStatTenant(reqVo.getFormStatId(), reqVo.getShId());
 137:         return ApiResult.ok(formService.formStatDashboard(reqVo.getFormStatId(), reqVo.getSearchVos()));
 138:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=assertFormStatTenant(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L355-L358 incomingBranch=None
```java
 355:     @Override
 356:     public void assertFormStatTenant(Integer id, Integer shId) {
 357:         AssertUtils.error(id == null || formStatMapper.selectByPrimaryKeyWithTenant(id, shId) == null, "未找到统计报表！");
 358:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=formStatDashboard(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6606-L6626 incomingBranch=None
```java
6606:     /**
6607:      * 表单统计结果（数据看板）
6608:      * @return
6609:      */
6610:     @Override
6611:     public FormStatRespVo formStatDashboard(Integer formStatId, List<FormStatSearchVo> searchVos){
6612:         //获取表单统计对象
6613:         XhyFormStat formStat = getFormStatById(formStatId);
6614:         AssertUtils.error(formStat==null, "获取表单统计配置失败！");
6615:         //组装统计参数
6616:         FormStatSearchBo searchBo = buildFormStatSearchBo(formStat, searchVos);
6617:         //获取统计数据
6618:         List<Map<String, Object>> formStatList = getFormStat(searchBo);
6619:         //获取字段信息
6620:         List<XhyFormField> fields = formStat.getFormId() == null ?
6621:                 new ArrayList<>() : getFields(formStat.getShId(), formStat.getFormId(), true);
6622:         //特殊处理区域数据
6623:         formStatList = dealRegion(fields, formStatList, searchVos);
6624: 
6625:         return new FormStatRespVo(formStat, formStatList, fields);
6626:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFormStatById(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4666-L4669 incomingBranch=None
```java
4666:     @Override
4667:     public XhyFormStat getFormStatById(Integer formStatId) {
4668:         return formStatMapper.selectByPrimaryKey(formStatId);
4669:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=buildFormStatSearchBo(com.shy.db.entity.XhyFormStat,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6820-L6871 incomingBranch=None
```java
6820:     /**
6821:      * 组装统计参数
6822:      * @return
6823:      */
6824:     private FormStatSearchBo buildFormStatSearchBo(XhyFormStat formStat, List<FormStatSearchVo> searchVos){
6825:         FormStatSearchBo searchBo = new FormStatSearchBo();
6826:         searchBo.setFormStatId(formStat.getId());
6827:         searchBo.setShId(formStat.getShId());
6828:         searchBo.setSearchCondition(new ArrayList<>());
6829:         //遍历查询条件
6830:         if(CollUtil.isNotEmpty(searchVos)){
6831:             for (FormStatSearchVo searchVo : searchVos) {
6832:                 Long fieldId = searchVo.getFieldId();
6833:                 String keyword = searchVo.getKeyword();
6834:                 //获取查询的字段信息
6835:                 XhyFormField field = getFieldById(fieldId);
6836:                 AssertUtils.error(field==null, "查询字段信息为空！请检查参数");
6837:                 //组装搜索条件
6838:                 SearchFieldVo searchFieldVo = new SearchFieldVo();
6839:                 searchFieldVo.setFieldId(fieldId);
6840:                 if(StrUtil.isNotBlank(keyword)){
6841:                     if(FormFieldTypeEnum.SELECT.getCode().equals(field.getParamType())
6842:                             || FormFieldTypeEnum.RADIO.getCode().equals(field.getParamType())){
6843:                         //查询选项
6844:                         searchFieldVo.setSelect(true);
6845:                         searchFieldVo.setOptionId(keyword);
6846:                     }else if(FormFieldTypeEnum.REGION.getCode().equals(field.getParamType())
6847:                             || FormFieldTypeEnum.ADDRESS.getCode().equals(field.getParamType())){
6848:                         //查询区域
6849:                         searchFieldVo.setRegion(true);
6850:                         //处理区域编码 匹配所有下级区域
6851:                         searchFieldVo.setKeyword(buildRegionCodeFormat(keyword));
6852:                     }else if(FormFieldTypeEnum.DATE.getCode().equals(field.getParamType())){
6853:                         //时间范围查询
6854:                         if(searchVo.getStartTime() != null && searchVo.getEndTime() != null){
6855:                             searchFieldVo.setParamType(field.getParamType());
6856:                             searchFieldVo.setStartTime(DateUtil.format(searchVo.getStartTime(), DatePattern.NORM_DATE_PATTERN));
6857:                             searchFieldVo.setEndTime(DateUtil.format(searchVo.getEndTime(), DatePattern.NORM_DATE_PATTERN));
6858:                         }
6859:                     }else if(StrUtil.isNotBlank(keyword)){
6860:                         //查询关键字
6861:                         searchFieldVo.setKeyword(keyword);
6862:                         //是否模糊查询
6863:                         searchFieldVo.setCanVague(searchVo.getCanVague());
6864:                     }
6865:                     searchBo.getSearchCondition().add(searchFieldVo);
6866:                 }
6867:             }
6868:         }
6869: 
6870:         return searchBo;
6871:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFormStat(com.shy.db.bo.FormStatSearchBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4528-L4599 incomingBranch=None
```java
4528:     @Override
4529:     public List<Map<String, Object>> getFormStat(FormStatSearchBo searchBo) {
4530:         XhyFormStat formStat = formStatMapper.selectByPrimaryKeyWithTenant(searchBo.getFormStatId(), searchBo.getShId());
4531:         if (formStat == null) {
4532:             throw new ValidateException("未找到统计报表！");
4533:         }
4534:         //组装筛选条件 传参+表单统计配置
4535:         List<SearchFieldVo> searchConditions = new ArrayList<>();
4536:         if(CollUtil.isNotEmpty(searchBo.getSearchCondition())){
4537:             searchConditions.addAll(searchBo.getSearchCondition());
4538:         }
4539:         if(CollUtil.isNotEmpty(formStat.getSearchFields())){
4540:             searchConditions.addAll(formStat.getSearchFields());
4541:         }
4542:         if(CollUtil.isNotEmpty(searchConditions)){
4543:             setStaticFieldId(searchConditions);
4544:         }
4545:         List<Map<String, Object>> list = answerMapper.getFormStat(searchBo.getShId(), formStat, searchConditions);
4546: 
4547:         //联合统计：走独立 SQL，按分组字段 merge 到主结果；主 SQL 不受影响
4548:         mergeUnionStat(searchBo.getShId(), formStat, list, searchConditions);
4549: 
4550:         if(CollUtil.isNotEmpty(list) && CollUtil.isNotEmpty(formStat.getSecondStatConfig())){
4551:             // 判断排序方向：获取第一个排序配置的排序方向
4552:             // 如果是倒序（desc），第一行（最新日期）应该有环比，最后一行不应该有环比
4553:             // 如果是正序（asc），第一行不应该有环比，最后一行应该有环比
4554:             boolean isDesc = false;
4555:             if(CollUtil.isNotEmpty(formStat.getSortConfig())){
4556:                 String firstOrderBy = formStat.getSortConfig().get(0).getOrderBy();
4557:                 isDesc = "desc".equalsIgnoreCase(firstOrderBy);
4558:             }
4559: 
4560:             for(FormStatResultVo item : formStat.getSecondStatConfig()){
4561:                 if(isDesc){
4562:                     // 倒序：从第一行开始计算环比，最后一行不计算（因为没有"前一个"数据）
4563:                     for(int i = 0 ; i < list.size() - 1 ; i++){
4564:                         Map<String, Object> curMap = list.get(i);
4565:                         Map<String, Object> lastMap = list.get(i + 1); // 倒序时，前一个数据在下一行
4566:                         double curVal = Double.parseDouble(curMap.getOrDefault(item.getFieldId(), "0").toString());
4567:                         double lastVal = Double.parseDouble(lastMap.getOrDefault(item.getFieldId(), "0").toString());
4568:                         if("qoq".equalsIgnoreCase(item.getStatType())){
4569:                             //环比
4570:                             double qoq = lastVal == 0 ? curVal * 100 : (curVal - lastVal) / lastVal * 100;
4571:                             curMap.put(item.getResultField(), BigDecimal.valueOf(qoq).setScale(2, RoundingMode.HALF_UP));
4572:                         }else if("incr".equalsIgnoreCase(item.getStatType())){
4573:                             //增量
4574:                             double incr = curVal - lastVal;
4575:                             curMap.put(item.getResultField(), BigDecimal.valueOf(incr).setScale(2, RoundingMode.HALF_UP));
4576:                         }
4577:                     }
4578:                 } else {
4579:                     // 正序：从第二行开始计算环比，第一行不计算（因为没有"前一个"数据）
4580:                     for(int i = 1 ; i < list.size() ; i++){
4581:                         Map<String, Object> curMap = list.get(i);
4582:                         Map<String, Object> lastMap = list.get(i - 1);
4583:                         double curVal = Double.parseDouble(curMap.getOrDefault(item.getFieldId(), "0").toString());
4584:                         double lastVal = Double.parseDouble(lastMap.getOrDefault(item.getFieldId(), "0").toString());
4585:                         if("qoq".equalsIgnoreCase(item.getStatType())){
4586:                             //环比
4587:                             double qoq = lastVal == 0 ? curVal * 100 : (curVal - lastVal) / lastVal * 100;
4588:                             curMap.put(item.getResultField(), BigDecimal.valueOf(qoq).setScale(2, RoundingMode.HALF_UP));
4589:                         }else if("incr".equalsIgnoreCase(item.getStatType())){
4590:                             //增量
4591:                             double incr = curVal - lastVal;
4592:                             curMap.put(item.getResultField(), BigDecimal.valueOf(incr).setScale(2, RoundingMode.HALF_UP));
4593:                         }
4594:                     }
4595:                 }
4596:             }
4597:         }
4598:         return list;
4599:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=dealRegion(java.util.List,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6897-L6963 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldById(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3468-L3471 incomingBranch=L6830 if (CollUtil.isNotEmpty(searchVos))
```java
3468:     @Override
3469:     public XhyFormField getFieldById(Long fieldId) {
3470:         return fieldMapper.selectByPrimaryKey(fieldId);
3471:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=buildRegionCodeFormat(java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6873-L6895 incomingBranch=L6846 if (FormFieldTypeEnum.REGION.getCode().equals(field.getParamType()) || FormFieldTypeEnum.ADDRESS.getCode...)
```java
6873:     /**
6874:      * 处理区域编码 构造表达式 匹配所有下级区域
6875:      * @param regionCode
6876:      * @return
6877:      */
6878:     private String buildRegionCodeFormat(String regionCode){
6879:         if(StrUtil.isBlank(regionCode)){
6880:             return regionCode;
6881:         }
6882:         StringBuilder builder = new StringBuilder();
6883:         Integer regionCodeNum = Integer.valueOf(regionCode);
6884: 
6885:         while (regionCodeNum > 0){
6886:             if(regionCodeNum % 100 == 0){
6887:                 builder.insert(0, "_%_%");
6888:             }else{
6889:                 builder.insert(0, StrUtil.fillBefore(String.valueOf(regionCodeNum % 100), '0', 2));
6890:             }
6891:             regionCodeNum /= 100;
6892:         }
6893: 
6894:         return builder.toString();
6895:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=setStaticFieldId(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4354-L4370 incomingBranch=L4542 if (CollUtil.isNotEmpty(searchConditions))
```java
4354:     private void setStaticFieldId(List<SearchFieldVo> conditions){
4355:         List<Long> fieldIds = conditions.stream().map(SearchFieldVo::getFieldId).collect(Collectors.toList());
4356:         Map<Long, XhyFormField> fieldMap = getFieldByIds(fieldIds);
4357:         conditions.forEach(e -> {
4358:             XhyFormField formField = fieldMap.getOrDefault(e.getFieldId(),new XhyFormField());
4359:             e.setStaticFieldId(StaticFieldPool.getIdByFieldProperty(formField.getFieldProperty()));
4360:             if(e.getCanVague()==null){//没有配置则赋予默认值
4361:                 e.setCanVague(FormFieldTypeEnum.canVague(formField.getParamType()));
4362:             }
4363:             if (FormFieldTypeEnum.REGION.getCode().equals(formField.getParamType()) && StrUtil.isNumeric(e.getKeyword())) {
4364:                 e.setKeyword(RegionCache.getDistrictsByCodeLike(Integer.parseInt(e.getKeyword())));
4365:                 e.setRegion(true);
4366:             }
4367:             e.setSelect(FormFieldTypeEnum.hasOption(formField.getParamType()));
4368:             e.setParamType(formField.getParamType());
4369:         });
4370:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=mergeUnionStat(java.lang.Integer,com.shy.db.entity.XhyFormStat,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4610-L4652 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [14] role=other depth=3 class=com.shy.common.util.RegionCache sig=getRegionInfoByFullName(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L84-L103 incomingBranch=L6952 if (regionName instanceof String)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488 incomingBranch=L4542 if (CollUtil.isNotEmpty(searchConditions))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=other depth=4 class=com.shy.common.util.RegionCache sig=getDistrictsByCodeLike(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142 incomingBranch=L4363 if (FormFieldTypeEnum.REGION.getCode().equals(formField.getParamType()) && StrUtil.isNumeric(e.getKeywor...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=buildGroupKey(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4654-L4664 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=6 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L47 if (e.getCounterEnable() && e.getOption() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
