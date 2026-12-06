# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::1b8ffba12fbc92d7`
- routeId: `1b8ffba12fbc92d7`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/practitioner/searchCompanyPractitioner`
- resolvedPath: `/mina/practitioner/searchCompanyPractitioner`
- controller: `WxPractitionerController`
- handlerSignature: `com.shy.wx.controller.WxPractitionerController#searchCompanyPractitioner(java.lang.String,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java`
- handlerSummary: 从业机构查询
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| companyName | query | java.lang.String | True |  |  |
| shId | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L158`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L162`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L120`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_actor_type_ref, xhy_dynamic_field_show, xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_practitioner, xhy_practitioner_type_config, zp_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L956 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.selectByPrimaryKey(practitionerId) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L119 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=practitionerTypeConfigMapper.getTypeInfo(typeId) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #4 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=practitionerTypeConfigMapper.getTypeInfo(typeId) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #5 | kind=read | sqlOp=SELECT | table=zp_cert | operation=practitionerTypeConfigMapper.getTypeInfo(typeId) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L124 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #6 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L93 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=configMapper.getTypeList(shId,subjectType,manageBranchId,Boolean.TRUE.equals(onlyRegistration)) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L73 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L35-67 | dynamicTags=if
- #9 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=configMapper.getTypeList(shId,subjectType,manageBranchId,Boolean.TRUE.equals(onlyRegistration)) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L73 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L35-67 | dynamicTags=if
- #10 | kind=read | sqlOp=SELECT | table=zp_cert | operation=configMapper.getTypeList(shId,subjectType,manageBranchId,Boolean.TRUE.equals(onlyRegistration)) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L73 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L35-67 | dynamicTags=if
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #12 | kind=read | sqlOp=SELECT | table=xhy_dynamic_field_show | operation=dynamicFieldShowMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L74 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectByPrimaryKey(refId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(company == null,"暂无单位信息！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L158
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(practitioners),"暂无执业机构信息！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L162
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(practitioner == null,"该从业人员不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L120
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(practitionerType == null,"从业类型不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L125

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=31 | reason=LLM 源码切片仅保留前 24/31 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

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
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxPractitionerController sig=searchCompanyPractitioner(java.lang.String,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxPractitionerController.java#L294-L299 incomingBranch=None
```java
 294:     @GetMapping("searchCompanyPractitioner")
 295:     @Operation(summary = "从业机构查询")
 296:     public Object searchCompanyPractitioner(@RequestParam String companyName,@RequestParam Integer shId){
 297:         List<PractitionerInfo> practitionerInfos = practitionerService.searchCompanyPractitioner(shId, companyName);
 298:         return ResponseUtil.ok(practitionerInfos);
 299:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PractitionerServiceImpl sig=searchCompanyPractitioner(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L175-L178 incomingBranch=None
```java
 175:     @Override
 176:     public List<PractitionerInfo> searchCompanyPractitioner(Integer shId, String companyName) {
 177:         return practitionerFormService.searchCompanyPractitioner(shId, companyName);
 178:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PractitionerFormServiceImpl sig=searchCompanyPractitioner(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L155-L189 incomingBranch=None
```java
 155:     @Override
 156:     public List<PractitionerInfo> searchCompanyPractitioner(Integer shId, String companyName) {
 157:         XhyCompany company = companyService.getExistByCompanyName(shId, companyName);
 158:         AssertUtils.error(company == null, "暂无单位信息！");
 159: 
 160:         //获取已审核的记录
 161:         List<XhyPractitioner> practitioners = getPractitionerInfos(shId, company.getId(), 1);
 162:         AssertUtils.error(CollUtil.isEmpty(practitioners), "暂无执业机构信息！");
 163: 
 164:         List<ActorTypeResp> typeList = practitionerTypeService.getTypeList(shId, 2);
 165:         Map<Long, ActorTypeResp> typeMap = typeList.stream().collect(Collectors.toMap(ActorTypeResp::getId, e -> e));
 166:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 167: 
 168:         // 从业记录不再自带 type —— 批量取关联行后按类型过滤（原实现直接读 e.getTypeId()）
 169:         Map<Long, XhyActorTypeRef> refMap = practitionerQueryService.getActorTypeRefMap(
 170:                 practitioners.stream().map(XhyPractitioner::getId).collect(Collectors.toList()));
 171: 
 172:         return practitioners.stream().filter(e -> refMap.containsKey(e.getId())
 173:                 && typeMap.containsKey(refMap.get(e.getId()).getTypeId())).map(e -> {
 174:             ActorTypeResp type = typeMap.get(refMap.get(e.getId()).getTypeId());
 175:             // 复用只读服务的从业详情（原私有 getPractitionerFormAnswers 已下沉，同一口径不再两处维护）
 176:             List<FormFieldBo> formAnswers = practitionerQueryService.practitionerDetail(shId, e.getId(), false).getFormAnswers();
 177:             List<Long> showFieldIds = dynamicFieldShowService.getShowFieldIds(shId, type.getFormId(), 1);
 178:             Map<String, Pair<String, String>> map = formAnswers.stream()
 179:                     .filter(f -> showFieldIds.contains(f.getId()))
 180:                     .collect(Collectors.toMap(FormFieldBo::getFieldName, x -> new Pair<>(x.getParamType(), x.getAnswer())));
 181: 
 182:             PractitionerInfo practitionerInfo = new PractitionerInfo();
 183:             practitionerInfo.setId(e.getId());
 184:             practitionerInfo.setFieldValueMap(map);
 185:             practitionerInfo.setTypeName(type.getTypeName());
 186: 
 187:             return practitionerInfo;
 188:         }).collect(Collectors.toList());
 189:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.CompanyServiceImpl sig=getExistByCompanyName(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L73-L76 incomingBranch=None
```java
  73:     @Override
  74:     public XhyCompany getExistByCompanyName(Integer shId, String companyName) {
  75:         return companyQueryService.getExistByCompanyName(shId, companyName);
  76:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.PractitionerFormServiceImpl sig=getPractitionerInfos(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L942-L957 incomingBranch=None
```java
 942:     private List<XhyPractitioner> getPractitionerInfos(Integer shId, Long subjectId, Integer auditStatus) {
 943:         // 原来直接按 xhy_practitioner.subject_id 过滤，现在主体 id 在关联表上，改两步查
 944:         List<Long> refIds = actorTypeRefService.listActiveBySubject(shId, subjectId).stream()
 945:                 .map(XhyActorTypeRef::getId).collect(Collectors.toList());
 946:         if (refIds.isEmpty()) {
 947:             return new ArrayList<>(0);
 948:         }
 949:         ZPExample example = new ZPExample(XhyPractitioner.class);
 950:         Example.Criteria criteria = example.or().andIn("id", refIds)
 951:                 .andEqualTo("shId", shId)
 952:                 .andEqualTo("deleted", 0);
 953:         if(auditStatus != null){
 954:             criteria.andEqualTo("auditStatus", auditStatus);
 955:         }
 956:         return practitionerMapper.selectByExample(example);
 957:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeList(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L56-L59 incomingBranch=None
```java
  56:     @Override
  57:     public List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType) {
  58:         return getTypeList(shId, subjectType, null);
  59:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getActorTypeRefMap(java.util.Collection) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L229-L233 incomingBranch=None
```java
 229:     @Override
 230:     public Map<Long, XhyActorTypeRef> getActorTypeRefMap(Collection<Long> practitionerIds) {
 231:         // 去重、过滤空值、分批都由 ActorTypeRefService 负责（集合可能超过 1000）
 232:         return actorTypeRefService.mapByIds(practitionerIds);
 233:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=practitionerDetail(java.lang.Integer,java.lang.Long,boolean) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L116-L149 incomingBranch=None
```java
 116:     @Override
 117:     public PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId, boolean includePendingAnswers) {
 118:         // 与 PractitionerFormServiceImpl#practitionerDetail 逐字一致，仅把 formService 的只读调用换成 FormQueryService
 119:         XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
 120:         AssertUtils.error(practitioner == null, "该从业人员不存在！");
 121:         // 从业记录不再自带 type / subject_id，归属统一从关联表取（关联行与从业记录共享 id）
 122:         XhyActorTypeRef actorTypeRef = refOf(practitioner);
 123:         Long typeId = actorTypeRef == null ? null : actorTypeRef.getTypeId();
 124:         ActorTypeVo practitionerType = practitionerTypeConfigMapper.getTypeInfo(typeId);
 125:         AssertUtils.error(practitionerType == null, "从业类型不存在！");
 126:         PractitionerFormDto practitionerFormDto = new PractitionerFormDto();
 127:         BeanUtils.copyProperties(practitioner, practitionerFormDto);
 128:         // 实体已删列 → copyProperties 拷不到这两个字段，显式从关联行回填，保证对外字段口径不变
 129:         practitionerFormDto.setTypeId(typeId);
 130:         practitionerFormDto.setSubjectId(actorTypeRef == null ? null : actorTypeRef.getSubjectId());
 131:         XhyGlobalFormConfig formConfig = formQueryService.getGlobalFormConfig(shId);
 132: 
 133:         List<FormFieldBo> formAnswers = getPractitionerFormAnswers(formConfig, practitionerType, actorTypeRef);
 134:         boolean pendingFormAnswers = false;
 135:         if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(), 2)
 136:                 && Objects.equals(practitioner.getAuditStatus(), 0)) {
 137:             List<FormFieldBo> pendingAnswers = loadPendingPractitionerAnswers(practitioner.getShId(),
 138:                     practitionerType.getFormId(), practitioner.getId());
 139:             if (CollUtil.isNotEmpty(pendingAnswers)) {
 140:                 formAnswers = pendingAnswers;
 141:                 pendingFormAnswers = true;
 142:             }
 143:         }
 144:         practitionerFormDto.setFormAnswers(formAnswers);
 145:         practitionerFormDto.setPendingFormAnswers(pendingFormAnswers);
 146:         practitionerFormDto.setCertId(practitionerType.getCertId());
 147:         practitionerFormDto.setTypeName(practitionerType.getTypeName());
 148:         return practitionerFormDto;
 149:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getShowFieldIds(java.lang.Integer,java.lang.Long,int) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L470-L474 incomingBranch=None
```java
 470:     @Override
 471:     public List<Long> getShowFieldIds(Integer shId, Long formId, int location) {
 472:         List<XhyDynamicFieldShow> fieldShowList = getByFormIdAndLocation(shId, formId, location);
 473:         return fieldShowList.stream().map(XhyDynamicFieldShow::getFieldId).collect(Collectors.toList());
 474:     }
```

### [11] role=service depth=4 class=com.shy.db.service.CompanyQueryService sig=getExistByCompanyName(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L32-L32 incomingBranch=None
```java
  32:     XhyCompany getExistByCompanyName(Integer shId, String companyName);
```

### [12] role=service depth=4 class=com.shy.db.service.impl.ActorTypeRefServiceImpl sig=listActiveBySubject(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L84-L94 incomingBranch=None
```java
  84:     @Override
  85:     public List<XhyActorTypeRef> listActiveBySubject(Integer shId, Long subjectId) {
  86:         if (shId == null || subjectId == null) {
  87:             return Collections.emptyList();
  88:         }
  89:         ZPExample example = new ZPExample(XhyActorTypeRef.class);
  90:         example.or().andEqualTo("shId", shId)
  91:                 .andEqualTo("subjectId", subjectId)
  92:                 .andEqualTo("deleted", 0);
  93:         return actorTypeRefMapper.selectByExample(example);
  94:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeList(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L61-L65 incomingBranch=None
```java
  61:     @Override
  62:     public List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType, Integer manageBranchId) {
  63:         // 从业域的类型列表一律是「当前要登记」的子集：全量类型走 ActorTypeService（类型维护页用那一份）
  64:         return getTypeList(shId, subjectType, manageBranchId, true);
  65:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.ActorTypeRefServiceImpl sig=mapByIds(java.util.Collection) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L45-L58 incomingBranch=None
```java
  45:     @Override
  46:     public Map<Long, XhyActorTypeRef> mapByIds(Collection<Long> refIds) {
  47:         if (CollUtil.isEmpty(refIds)) {
  48:             return Collections.emptyMap();
  49:         }
  50:         // 去重 + 过滤空值：调用方常直接传 stream 收集出来的列表
  51:         List<Long> ids = refIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
  52:         if (ids.isEmpty()) {
  53:             return Collections.emptyMap();
  54:         }
  55:         // 集合可能超过 1000，用 BatchExecutor 分批（避免超长 IN 退化为全表扫）
  56:         List<XhyActorTypeRef> refs = BatchExecutor.batch(ids, actorTypeRefMapper::selectByIds);
  57:         return refs.stream().collect(Collectors.toMap(XhyActorTypeRef::getId, Function.identity(), (a, b) -> a));
  58:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=refOf(com.shy.db.entity.XhyPractitioner) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L224-L227 incomingBranch=None
```java
 224:     /** 取从业记录对应的归属行（关联行与从业记录共享 id）；单条场景用，列表场景走 {@link #getActorTypeRefMap} 批量取 */
 225:     private XhyActorTypeRef refOf(XhyPractitioner practitioner) {
 226:         return practitioner == null ? null : getActorTypeRef(practitioner.getId());
 227:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getPractitionerFormAnswers(com.shy.db.entity.XhyGlobalFormConfig,com.shy.db.vo.ActorTypeVo,com.shy.db.entity.XhyActorTypeRef) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L151-L164 incomingBranch=None
```java
 151:     /** 引用字段答案 + 表单全部字段答案（原 PractitionerFormServiceImpl 同名私有方法，formService 调用换 FormQueryService） */
 152:     private List<FormFieldBo> getPractitionerFormAnswers(XhyGlobalFormConfig formConfig, ActorTypeVo practitionerType, XhyActorTypeRef actorTypeRef) {
 153:         XhyFormAnswer subjectAnswer = formQueryService.getAnsByRecordIdLimitOne(formConfig.getId(), practitionerType.getSubjectType() == 1 ?
 154:                 formConfig.getUserPool() : formConfig.getCompanyPool(), actorTypeRef == null ? null : actorTypeRef.getSubjectId());
 155:         Map<String, List<FormAnswerItem>> answerMap = subjectAnswer.answerKeyItemMap();
 156:         List<XhyFormField> fieldList = formQueryService.getFields(formConfig.getId(), practitionerType.getFormId(), false);
 157:         return fieldList.stream().map(e -> {
 158:             FormFieldBo fieldBo = new FormFieldBo();
 159:             BeanUtils.copyProperties(e, fieldBo);
 160:             fieldBo.setAnswerId(subjectAnswer.getId());
 161:             fieldBo.setAnswerItems(answerMap.get(e.getAnswerMapKey()));
 162:             return fieldBo;
 163:         }).collect(Collectors.toList());
 164:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=loadPendingPractitionerAnswers(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L166-L170 incomingBranch=L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...)
```java
 166:     private List<FormFieldBo> loadPendingPractitionerAnswers(Integer shId, Long formId, Long practitionerId) {
 167:         return loadPendingPractitionerAnswerRecords(shId, formId, practitionerId).stream()
 168:                 .flatMap(answer -> answer.getAnswers().stream())
 169:                 .collect(Collectors.toList());
 170:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.DynamicFieldShowServiceImpl sig=getByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L62-L65 incomingBranch=None
```java
  62:     @Override
  63:     public List<XhyDynamicFieldShow> getByFormIdAndLocation(Integer shId, Long formId, Integer location){
  64:         return queryByFormIdAndLocation(shId, formId, location);
  65:     }
```

### [20] role=service depth=5 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L67-L74 incomingBranch=None
```java
  67:     @Override
  68:     public List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType, Integer manageBranchId,
  69:                                            Boolean onlyRegistration) {
  70:         // 类型列表从新表取 —— 基础类型（xhy_actor_type）左连从业配置（xhy_practitioner_type_config）
  71:         // 并 join zp_cert 取证书名。行数由**基础类型**决定，"不用从业"的类型也会返回原始行。
  72:         // onlyRegistration = true（从业域的默认口径）时由 SQL 过滤成"当前要登记"的子集。
  73:         return configMapper.getTypeList(shId, subjectType, manageBranchId, Boolean.TRUE.equals(onlyRegistration));
  74:     }
```

### [21] role=service depth=5 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getActorTypeRef(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L218-L222 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=loadPendingPractitionerAnswerRecords(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L172-L177 incomingBranch=L135 if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(),2) && Objects.equals(pract...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
