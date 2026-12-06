# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::caa9aa30bfbe690e`
- routeId: `caa9aa30bfbe690e`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/cert/searchByCondition`
- resolvedPath: `/mina/wx/cert/searchByCondition`
- controller: `WxCertController`
- handlerSignature: `com.shy.wx.controller.WxCertController#searchByCondition(java.util.List,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java`
- handlerSummary: 动态条件搜索证书
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [masking.desensitization-data] 响应数据脱敏拦截器与 Jackson 字段脱敏；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L45`、`xhy-common/src/main/java/com/shy/common/interceptor/DesensitizationContextInterceptor.java#L20-L58`、`xhy-common/src/main/java/com/shy/common/annotation/DesensitizationData.java#L16-L25`、`xhy-common/src/main/java/com/shy/common/annotation/Desensitization.java#L18-L25`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| conditions | body | java.util.List<com.shy.common.vo.SearchFieldVo> | True |  |  |
| certId | queryOrForm | java.lang.Integer | True |  |  |
| page | queryOrForm | java.lang.Integer | True |  |  |
| size | queryOrForm | java.lang.Integer | True |  |  |
| xh_id | queryOrForm | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（8 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L641`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L645`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L117`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_field_search_condition, xhy_form_answer, xhy_form_field, xhy_global_config, xhy_member, zp_cert, zp_member_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L638 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberCertMapper.getExpiredMemberCert(shId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L632 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L254-266
- #3 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L170 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_field_search_condition | operation=searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L41 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFieldSearchConditionMapper.xml#L22-38 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L41 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFieldSearchConditionMapper.xml#L22-38 | dynamicTags=if
- #6 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=xhyGlobalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByExample(certExample) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L928 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L640 if (cert == null || !shId.equals(cert.getShId())) | snippet=new ValidateException("未找到证书信息！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L641
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L644 if (!Boolean.TRUE.equals(cert.getSearchShow())) | snippet=new ValidateException("该证书暂不支持查询") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L645
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L116 if (CollUtil.isEmpty(conditions) && !canAllEmpty) | snippet=new ValidateException("请输入查询条件！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L117
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L124 if (searchCondition == null) | snippet=new ValidateException("不存在的搜索条件！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L125
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L128 if (!e.hasSearchValue()) | snippet=new ValidateException(searchCondition.getFieldName() + "为必填项！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L129
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L147 if (invalid) | snippet=new ValidateException("必须存在一项有效的搜索条件！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L148
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L622 if (globalConfig == null) | snippet=new ValidateException("未找到配置信息！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L623
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L62 if (!handlerMap.containsKey(subjectEnum)) | snippet=new BizException("不支持该列表类型") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L63
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(certs.isEmpty(),"该分类下没有证书,请先前往模板编辑中设置！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L929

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
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxCertController sig=searchByCondition(java.util.List,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L198-L205 incomingBranch=None
```java
 198:     @PostMapping("searchByCondition")
 199:     @Operation(summary="动态条件搜索证书")
 200:     @DesensitizationData
 201:     public Object searchByCondition(@RequestBody List<SearchFieldVo> conditions, @RequestParam Integer certId, @RequestParam Integer page,
 202:                                     @RequestParam Integer size, @RequestParam(name = "xh_id") Integer shId) {
 203:         Map<String, Object> result = certService.searchCertByCondition(shId, conditions, certId, page, size);
 204:         return ResponseUtil.ok(result);
 205:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=searchCertByCondition(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L817-L820 incomingBranch=None
```java
 817:     @Override
 818:     public Map<String, Object> searchCertByCondition(Integer shId, List<SearchFieldVo> conditions, Integer certId, Integer page, Integer size) {
 819:         return memberCertQueryService.searchCertByCondition(shId, conditions, certId, page, size);
 820:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=searchCertByCondition(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L635-L663 incomingBranch=None
```java
 635:     @Override
 636:     public Map<String, Object> searchCertByCondition(Integer shId, List<SearchFieldVo> conditions, Integer certId, Integer page, Integer size) {
 637:         fieldSearchService.checkKeyWord(shId, conditions, certId.longValue(), SubjectEnum.CERT.getSubjectType(), false);
 638:         ZpCert cert = certMapper.selectByPrimaryKey(certId);
 639:         // certId 来自请求：不属于当前协会时按"没有这个证书"处理，避免跨租户读模板
 640:         if (cert == null || !shId.equals(cert.getShId())) {
 641:             throw new ValidateException("未找到证书信息！");
 642:         }
 643:         // 「开启查询」关闭的模板对外不可查：入口已隐藏，这里再拦一道防止按 certId 直接调用
 644:         if (!Boolean.TRUE.equals(cert.getSearchShow())) {
 645:             throw new ValidateException("该证书暂不支持查询");
 646:         }
 647:         List<Long> hiddenMemberCert = getHiddenMemberCert(shId, certId);
 648:         List<XhyFormAnswer> certResultList = formService.getByConditions(shId, cert.getFormId(), conditions);
 649:         if (certResultList.isEmpty()) {
 650:             return new HashMap<>();
 651:         }
 652:         List<Long> mcIds = certResultList.stream().map(XhyFormAnswer::getRecordId).collect(Collectors.toList());
 653:         PageHelper.startPage(page, size);
 654:         List<ZpMemberCert> memberCerts = memberCertService.getMemberCertsByIds(shId, mcIds, hiddenMemberCert);
 655:         memberCerts.forEach(e -> {
 656:             e.setCertName(cert.getCertName());
 657:             e.setCertType(cert.getType());
 658:         });
 659:         Map<String, Object> map = new HashMap<>();
 660:         map.put("list", memberCerts);
 661:         map.put("total", ((int) PageInfo.of(memberCerts).getTotal()));
 662:         return map;
 663:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.FieldSearchServiceImpl sig=checkKeyWord(java.lang.Integer,java.util.List,java.lang.Long,int,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L114-L154 incomingBranch=None
```java
 114:     @Override
 115:     public List<SearchFieldVo> checkKeyWord(Integer shId, List<SearchFieldVo> conditions, Long subjectId, int subjectType, boolean canAllEmpty) {
 116:         if (CollUtil.isEmpty(conditions) && !canAllEmpty) {
 117:             throw new ValidateException("请输入查询条件！");
 118:         }
 119:         List<FieldSearchConditionBo> dbList = getConditions(shId, subjectId, subjectType);
 120:         Map<Long, FieldSearchConditionBo> conditionMap = dbList.stream().collect(Collectors.toMap(FieldSearchConditionBo::getFieldId, e -> e));
 121:         AtomicBoolean hasRequire = new AtomicBoolean(false);
 122:         conditions.forEach(e -> {
 123:             FieldSearchConditionBo searchCondition = conditionMap.get(e.getFieldId());
 124:             if (searchCondition == null) {
 125:                 throw new ValidateException("不存在的搜索条件！");
 126:             }
 127:             if (Boolean.TRUE.equals(searchCondition.getRequired())) {
 128:                 if (!e.hasSearchValue()) {
 129:                     throw new ValidateException(searchCondition.getFieldName() + "为必填项！");
 130:                 }
 131:                 hasRequire.set(true);
 132:             }
 133:             e.setSortOrder(searchCondition.getSortOrder());
 134:             e.setParamType(searchCondition.getParamType());
 135:             e.setCanVague(searchCondition.getSearchType() == 0);
 136:             e.setSelect(FormFieldTypeEnum.hasOption(e.getParamType()));
 137:         });
 138:         //如果所有都是非必填项，则必须有一项有效的搜索条件
 139:         if (!hasRequire.get() && !canAllEmpty) {
 140:             boolean invalid = true;
 141:             for (SearchFieldVo condition : conditions) {
 142:                 if (condition.hasSearchValue()) {
 143:                     invalid = false;
 144:                     break;
 145:                 }
 146:             }
 147:             if (invalid) {
 148:                 throw new ValidateException("必须存在一项有效的搜索条件！");
 149:             }
 150:         }
 151:         //移除没有输入的查询条件
 152:         conditions.removeIf(e -> !e.hasSearchValue());
 153:         return conditions;
 154:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=getHiddenMemberCert(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L619-L633 incomingBranch=None
```java
 619:     @Override
 620:     public List<Long> getHiddenMemberCert(Integer shId, Integer certId) {
 621:         GlobalConfigBo globalConfig = chamberConfigReadSpi.getGlobalConfig(shId);
 622:         if (globalConfig == null) {
 623:             throw new ValidateException("未找到配置信息！");
 624:         }
 625:         if (oweFeeDisplay(shId)) {
 626:             return null;
 627:         }
 628:         if (certId != null && !certId.equals(globalConfig.getDefaultCompanyCert())
 629:                 && !certId.equals(globalConfig.getDefaultPersonalCert())) {
 630:             return null;
 631:         }
 632:         return memberCertMapper.getExpiredMemberCert(shId);
 633:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getByConditions(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4334-L4337 incomingBranch=None
```java
4334:     @Override
4335:     public List<XhyFormAnswer> getByConditions(Integer shId, Long formId, List<SearchFieldVo> conditions) {
4336:         return getByConditions(shId, formId, null, conditions, null);
4337:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberCertServiceImpl sig=getMemberCertsByIds(java.lang.Integer,java.util.List,java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L154-L171 incomingBranch=None
```java
 154:     @Override
 155:     public List<ZpMemberCert> getMemberCertsByIds(Integer shId, List<Long> mcIds, List<Long> hiddenMemberCert) {
 156:         if (mcIds.isEmpty()) {
 157:             return new ArrayList<>(0);
 158:         }
 159:         ZPExample example = new ZPExample(ZpMemberCert.class);
 160:         Example.Criteria criteria = example.or().andIn("id", mcIds)
 161:                 .andEqualTo("deleted", 0)
 162:                 .andEqualTo("shId", shId)
 163:                 .andEqualTo("awardStatus", 1)
 164:                 .andEqualTo("invalid", 0)
 165:                 .andEqualTo("online", 1)
 166:                 .andEqualTo("auditStatus", 1);
 167:         if (CollUtil.isNotEmpty(hiddenMemberCert)) {
 168:             criteria.andNotIn("id", hiddenMemberCert);
 169:         }
 170:         return memberCertMapper.selectByExample(example);
 171:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.FieldSearchServiceImpl sig=getConditions(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L39-L48 incomingBranch=None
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

### [9] role=service depth=4 class=com.shy.db.chamber.spi.ChamberConfigReadSpiImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29 incomingBranch=None
```java
  17:     @Override
  18:     public GlobalConfigBo getGlobalConfig(Integer shId) {
  19:         if (shId == null) {
  20:             return null;
  21:         }
  22:         XhyGlobalConfig globalConfig = xhyGlobalConfigMapper.selectByPrimaryKey(shId);
  23:         if (globalConfig == null) {
  24:             return null;
  25:         }
  26:         GlobalConfigBo bo = new GlobalConfigBo();
  27:         BeanUtils.copyProperties(globalConfig, bo);
  28:         return bo;
  29:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=oweFeeDisplay(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L614-L617 incomingBranch=None
```java
 614:     private boolean oweFeeDisplay(Integer shId) {
 615:         GlobalConfigBo config = chamberConfigReadSpi.getGlobalConfig(shId);
 616:         return config != null && config.getCertConfig() != null && config.getCertConfig().isOweFeeDisplay();
 617:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getByConditions(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4344-L4352 incomingBranch=None
```java
4344:     @Override
4345:     public List<XhyFormAnswer> getByConditions(Integer shId, Long formId, Long userId, List<SearchFieldVo> conditions, List<String> resultProperties) {
4346:         setStaticFieldId(conditions);
4347:         String result = "*";
4348:         if(CollUtil.isNotEmpty(resultProperties)){
4349:             result = StringUtils.join(resultProperties, ",");
4350:         }
4351:         return answerMapper.getByConditions(formId, userId, conditions, result);
4352:     }
```

### [12] role=component depth=5 class=com.shy.db.context.SearchFieldGetHandlerContext sig=getConditions(java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L60-L67 incomingBranch=None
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

### [13] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=setStaticFieldId(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4354-L4370 incomingBranch=None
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

### [14] role=component depth=6 class=com.shy.db.handler.searchField.PractitionerSearchFieldGetHandler sig=getConditions(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/handler/searchField/PractitionerSearchFieldGetHandler.java#L30-L33 incomingBranch=None
```java
  30:     @Override
  31:     public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, List<FieldSearchConditionBo> conditionList) {
  32:         return conditionList;
  33:     }
```

### [15] role=component depth=6 class=com.shy.db.handler.searchField.CertClassificationSearchFieldGetHandler sig=getConditions(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/handler/searchField/CertClassificationSearchFieldGetHandler.java#L35-L48 incomingBranch=None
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

### [16] role=service depth=6 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488 incomingBranch=None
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

### [17] role=other depth=6 class=com.shy.common.util.RegionCache sig=getDistrictsByCodeLike(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142 incomingBranch=L4363 if (FormFieldTypeEnum.REGION.getCode().equals(formField.getParamType()) && StrUtil.isNumeric(e.getKeywor...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=7 class=com.shy.db.service.impl.CertServiceImpl sig=getIntersectionFieldMap(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L168-L171 incomingBranch=None
```java
 168:     @Override
 169:     public Map<String, XhyFormField> getIntersectionFieldMap(Integer shId, Integer classificationId) {
 170:         return certTemplateService.getIntersectionFieldMap(shId, classificationId);
 171:     }
```

### [19] role=service depth=8 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getIntersectionFieldMap(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L421-L436 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=9 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getClassificationFields(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L922-L932 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=10 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
