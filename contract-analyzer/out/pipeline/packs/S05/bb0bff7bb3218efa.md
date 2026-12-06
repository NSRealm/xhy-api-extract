# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bb0bff7bb3218efa`
- routeId: `bb0bff7bb3218efa`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/memberSupplement/pageFields`
- resolvedPath: `/mina/wx/memberSupplement/pageFields`
- controller: `WxMemberSupplementController`
- handlerSignature: `com.shy.wx.controller.WxMemberSupplementController#pageFields(java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxMemberSupplementController.java`
- handlerSummary: 单位会员信息补录表单（单位/代表人/联络人，空表）
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L145`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L149`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L153`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_apply_field, xhy_form, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_member_apply_type
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_apply_type | operation=memberApplyTypeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L205 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_apply_field | operation=applyFieldMapper.selectByExample(example) | branch=L1654 if (isApply) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(shId == null || shId <= 0,"shId不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L145
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(applyType == null,"未找到入会申请表单配置！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L149
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(pages),"单位入会申请表单未配置任何页面！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L153
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | snippet=AssertUtils.error(composite.getFormId() == null,"表单id不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=27 | reason=LLM 源码切片仅保留前 24/27 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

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
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMemberSupplementController sig=pageFields(java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxMemberSupplementController.java#L21-L25 incomingBranch=None
```java
  21:     @GetMapping("/pageFields")
  22:     @Operation(summary = "单位会员信息补录表单（单位/代表人/联络人，空表）")
  23:     public Object pageFields(@RequestParam Integer shId) {
  24:         return ResponseUtil.ok(memberSupplementService.getCompanySupplementApplyPageFields(shId));
  25:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberSupplementServiceImpl sig=getCompanySupplementApplyPageFields(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L143-L165 incomingBranch=None
```java
 143:     @Override
 144:     public CompanySupplementApplyFieldsDto getCompanySupplementApplyPageFields(Integer shId) {
 145:         AssertUtils.error(shId == null || shId <= 0, "shId不能为空！");
 146:         //获取默认的单位入会申请表单
 147:         List<XhyMemberApplyType> applyTypes = userApplyConfigService.getApplyTypes(shId, true);
 148:         XhyMemberApplyType applyType = applyTypes.stream().filter(e -> e.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()).findAny().orElse(null);
 149:         AssertUtils.error(applyType == null, "未找到入会申请表单配置！");
 150:         Long formId = applyType.getFormId();
 151: 
 152:         List<FormPageBo> pages = formService.getPagesWithAnswer(shId, formId, null, true);
 153:         AssertUtils.error(CollUtil.isEmpty(pages), "单位入会申请表单未配置任何页面！");
 154:         pages.sort(Comparator.comparing(FormPageBo::getSortOrder, Comparator.nullsLast(Integer::compareTo)));
 155:         int memberInfoPageFlag = SubjectEnum.MEMBER_FIELD_FORM.getSubjectType();
 156:         pages = pages.stream()
 157:                 .filter(p -> !Objects.equals(p.getFlag(), memberInfoPageFlag))
 158:                 .collect(Collectors.toList());
 159: 
 160:         CompanySupplementApplyFieldsDto dto = new CompanySupplementApplyFieldsDto();
 161:         dto.setMemberApplyTypeId(0L);
 162:         dto.setFormId(formId);
 163:         dto.setPages(pages);
 164:         return dto;
 165:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserApplyConfigServiceImpl sig=getApplyTypes(java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L196-L211 incomingBranch=None
```java
 196:     @Override
 197:     public List<XhyMemberApplyType> getApplyTypes(Integer shId, Boolean enable) {
 198:         ZPExample example = new ZPExample(XhyMemberApplyType.class);
 199:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 200:         if (enable != null) {
 201:             criteria.andEqualTo("enable", enable);
 202:         }
 203:         // 按排序号升序排列，保证同一商会下有稳定的显示顺序
 204:         example.setOrderByClause("sort_order asc, id asc");
 205:         List<XhyMemberApplyType> applyTypes = memberApplyTypeMapper.selectByExample(example);
 206:         applyTypes.forEach(e -> {
 207:             XhyForm form = formService.getForm(e.getFormId());
 208:             e.setDocTemplate(form.getDocTemplate());
 209:         });
 210:         return applyTypes;
 211:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1603-L1617 incomingBranch=None
```java
1603:     @Override
1604:     public List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, Long recordId, boolean onlyShow) {
1605:         //兼容小程序5.0以下，联络人表单
1606:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
1607:         if (Objects.equals(formConfig.getContactForm(), formId)) {
1608:             BizFormRecordIdComposite composite = BizFormRecordIdComposite.builder()
1609:                     .shId(shId)
1610:                     .formId(formConfig.getCompanyMemberForm())
1611:                     .contactIds(Collections.singletonList(recordId))
1612:                     .pageFlag(SubjectEnum.CONTACT_FIELD_FORM)
1613:                     .build();
1614:             return getBizFormAnswers(composite);
1615:         }
1616:         return getPagesWithAnswer(shId, formId, recordId, onlyShow, false);
1617:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getForm(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L324-L327 incomingBranch=None
```java
 324:     @Override
 325:     public XhyForm getForm(Long formId) {
 326:         return formMapper.selectByPrimaryKey(formId);
 327:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getBizFormAnswers(com.shy.common.bo.BizFormRecordIdComposite) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5224-L5238 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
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

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1619-L1633 incomingBranch=None
```java
1619:     @Override
1620:     public List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, Long recordId, boolean onlyShow, boolean isApply) {
1621:         List<XhyFormPage> pageList = getPageListWithDefault(shId, formId);
1622: 
1623:         Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, formId, recordId);
1624: 
1625:         Map<Long, List<XhyFormField>> pageFieldMap = dealPageFieldMap(shId, formId, onlyShow, isApply);
1626: 
1627:         return pageList.stream().map(e -> {
1628:             FormPageBo pageBo = new FormPageBo();
1629:             BeanUtils.copyProperties(e, pageBo);
1630:             setPageField(pageBo, ansMap, pageFieldMap);
1631:             return pageBo;
1632:         }).collect(Collectors.toList());
1633:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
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

### [11] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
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

### [13] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=buildPageFieldAnswer(java.lang.Integer,com.shy.common.bo.BizFormRecordIdComposite,com.shy.db.entity.XhyFormPage,java.util.Map,java.util.List,com.shy.db.entity.XhyGlobalFormConfig) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5251-L5320 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getPageListWithDefault(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1668-L1682 incomingBranch=None
```java
1668:     private List<XhyFormPage> getPageListWithDefault(Integer shId, Long formId) {
1669:         List<XhyFormPage> pageList = getPageList(shId, formId);
1670:         if (pageList.isEmpty()) {
1671:             XhyFormPage defaultPage = new XhyFormPage();
1672:             defaultPage.setId(0L);
1673:             defaultPage.setFlag(-1);
1674:             defaultPage.setMultiAble(false);
1675:             defaultPage.setPageName("表单信息");
1676:             defaultPage.setSortOrder(1);
1677:             defaultPage.setFormId(formId);
1678:             defaultPage.setShId(shId);
1679:             pageList.add(defaultPage);
1680:         }
1681:         return pageList;
1682:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=dealPageFieldMap(java.lang.Integer,java.lang.Long,boolean,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1652-L1665 incomingBranch=None
```java
1652:     private Map<Long, List<XhyFormField>> dealPageFieldMap(Integer shId, Long formId, boolean onlyShow, boolean isApply) {
1653:         List<XhyFormField> fields = getFields(shId, formId, onlyShow);
1654:         if(isApply){
1655:             //如果是申请表单
1656:             List<XhyApplyField> applyFields = getApplyFields(formId);
1657:             List<Long> applyFieldIds = applyFields.stream().map(XhyApplyField::getId).collect(Collectors.toList());
1658:             fields.removeIf(e -> !applyFieldIds.contains(e.getId()));
1659:             Map<Long, XhyApplyField> applyFieldMap = applyFields.stream().collect(Collectors.toMap(XhyApplyField::getId, e -> e));
1660:             fields.forEach(e -> {
1661:                 BeanUtils.copyProperties(applyFieldMap.get(e.getId()), e);
1662:             });
1663:         }
1664:         return fields.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
1665:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=setPageField(com.shy.common.bo.FormPageBo,java.util.Map,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2740-L2750 incomingBranch=None
```java
2740:     private void setPageField(FormPageBo pageBo, Map<Long, List<XhyFormAnswer>> ansMap, Map<Long, List<XhyFormField>> pageFieldMap) {
2741:         List<XhyFormAnswer> formAnswers = ansMap.get(pageBo.getId());
2742:         if (formAnswers != null) {
2743:             List<PageFieldBo> fieldList = formAnswers.stream().map(XhyFormAnswer::toPageFieldAnswerBo).collect(Collectors.toList());
2744:             pageBo.setPageFieldAnswers(fieldList);
2745:         } else {
2746:             List<XhyFormField> fieldList = pageFieldMap.getOrDefault(pageBo.getId(),new ArrayList<>(0));
2747:             PageFieldBo pageFieldBo = getPageFields(fieldList);
2748:             pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
2749:         }
2750:     }
```

### [17] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [18] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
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

### [19] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434 incomingBranch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
```java
1430:     @Override
1431:     public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
1432:         // 实现已下沉到 FormQueryService（mapper-only + 字段只读支撑），此处保留对外方法做转发（#4049）
1433:         return formQueryService.getAnsByRecordIdLimitOne(shId, formId, recordId);
1434:     }
```

### [20] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=buildPageFields(com.shy.db.entity.XhyFormAnswer,java.util.List,int,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5322-L5349 incomingBranch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226 incomingBranch=L5297 if (page.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getPageFields(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5351-L5358 incomingBranch=L5307 if (fieldAnswerBos.isEmpty())
```java
5351:     private PageFieldBo getPageFields(List<XhyFormField> fieldMap) {
5352:         List<FormFieldBo> fieldBoList = fieldMap.stream().map(XhyFormField::trans2Bo).collect(Collectors.toList());
5353:         PageFieldBo pageFieldBo = new PageFieldBo();
5354:         pageFieldBo.setFields(fieldBoList);
5355: 
5356:         pageFieldBo.setIdx(1);
5357:         return pageFieldBo;
5358:     }
```

### [23] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getApplyFields(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2232-L2237 incomingBranch=L1654 if (isApply)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
