# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d6db47ce0dade1d1`
- routeId: `d6db47ce0dade1d1`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/user/updateCompanyInfoNew`
- resolvedPath: `/mina/wx/user/updateCompanyInfoNew`
- controller: `WxUserOldApiController`
- handlerSignature: `com.shy.wx.controller.WxUserOldApiController#updateCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java`
- handlerSummary: 修改单位信息
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [aop.op-log] 用户/会员资料变更日志与联系人编辑校验（@OpLogAnnotation）；evidence: `xhy-api/src/main/java/com/shy/admin/aop/OpLogInterceptor.java#L24-L39`、`xhy-common/src/main/java/com/shy/common/annotation/OpLogAnnotation.java#L8-L30`、`xhy-api/src/main/java/com/shy/admin/aop/OpLogInterceptor.java#L24-L88`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserLogAsyncService.java#L70-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| companyFormDto | body | com.shy.common.dto.bizForm.CompanyFormDto | True |  |  |
| op | queryOrForm | java.lang.String | False | compAdmin |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（10 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L255`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L276`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type_ref, xhy_company, xhy_form_answer, xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_practitioner, xhy_practitioner_registration, xhy_practitioner_type_config, xhy_user, zp_company_content, zp_member_industry
- tablesWritten: xhy_company, xhy_form_answer, xhy_user, zp_company_content, zp_member_industry

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(companyFormDto.getCompanyId()) | branch=L262 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L263 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(company.getId()) | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=zp_company_content | operation=companyContentMapper.selectByPrimaryKey(companyContent.getId()) | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.insertSelective(companyContent) | branch=L110 if (content == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111 | via=InsertSelectiveMapper.insertSelective
- #5 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.updateByPrimaryKeySelective(companyContent) | branch=L110 else !(content == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #6 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.updateByPrimaryKeySelective(company) | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #7 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.insertSelective(company) | branch=L287 if (exist == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.insertSelective(companyContent) | branch=L287 if (exist == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L82 | via=InsertSelectiveMapper.insertSelective
- #9 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) | branch=L71 if (!adds.isEmpty()) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72 | via=dao-method-heuristic
- #10 | kind=write | sqlOp=UPDATE | table=xhy_user | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #11 | kind=write | sqlOp=UPDATE | table=xhy_form_answer | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #12 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_company | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #13 | kind=write | sqlOp=UPDATE | table=xhy_form_answer | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #14 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner_registration | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #15 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #16 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_actor_type_ref | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #17 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner_type_config | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #18 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_company | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #19 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.updateByPrimaryKeySelective(company) | branch=L83 if (StrUtil.isBlank(company.getPassword())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L116 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #20 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #21 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #22 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | branch=L117 if (company.getIndustryIds() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294 | via=SelectByExampleMapper.selectByExample
- #23 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) | branch=L117 if (company.getIndustryIds() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #24 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | branch=L83 if (StrUtil.isBlank(company.getPassword())) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #25 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #26 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #28 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #29 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #30 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #31 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #32 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #33 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #34 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L141 else !(CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #35 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L3260 if (updateUserInfo) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #36 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #37 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L254 if (StringUtils.isBlank(companyFormDto.getCompanyName())) | snippet=new ValidateException("单位名称不能为空") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L255
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L275 if (exist != null && !Objects.equals(exist.getId(),companyFormDto.getCompanyId())) | snippet=new ValidateException("该单位已存在") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L276
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L100 if (company == null || company.getId() == null) | snippet=new ValidateException("数据异常!") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101
- #4 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L252
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=update(com.shy.db.entity.XhyCompany) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=insert(com.shy.db.entity.XhyCompany) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L76
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#3 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#4 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#5 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#6 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#7 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#8 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#9 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#10 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=66 | reason=LLM 源码切片仅保留前 24/66 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_company_content ← operation=companyContentMapper.insertSelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111；branch=L110 if (content == null)
- 表 zp_company_content ← operation=companyContentMapper.updateByPrimaryKeySelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114；branch=L110 else !(content == null)
- 表 xhy_company ← operation=companyMapper.updateByPrimaryKeySelective(company) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116；branch=L274 if (companyFormDto.getCompanyId() != null)
- 表 xhy_company ← operation=companyMapper.insertSelective(company) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79；branch=L287 if (exist == null)
- 表 zp_company_content ← operation=companyContentMapper.insertSelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L82；branch=L287 if (exist == null)
- 表 zp_member_industry ← operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72；branch=L71 if (!adds.isEmpty())
- 表 xhy_user ← operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181；branch=L274 if (companyFormDto.getCompanyId() != null)
- 表 xhy_form_answer ← operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181；branch=L274 if (companyFormDto.getCompanyId() != null)
- 表 xhy_form_answer ← operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183；branch=L274 if (companyFormDto.getCompanyId() != null)
- 表 xhy_company ← operation=companyMapper.updateByPrimaryKeySelective(company) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L116；branch=L83 if (StrUtil.isBlank(company.getPassword()))
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)
- 表 zp_member_industry ← operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288；branch=L117 if (company.getIndustryIds() != null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 36 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxUserOldApiController sig=updateCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L237-L244 incomingBranch=None
```java
 237:     @PostMapping("updateCompanyInfoNew")
 238:     @Operation(summary="修改单位信息")
 239:     @OpLogAnnotation(EDIT_COMPANY_INFO)
 240:     @ApiDeprecated(version = "3.2.3")
 241:     public Object updateCompanyInfo(@RequestBody @Validated CompanyFormDto companyFormDto, @RequestParam(defaultValue = "compAdmin") String op) {
 242:         companyService.upsertCompanyInfo(companyFormDto, op);
 243:         return ResponseUtil.ok();
 244:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CompanyServiceImpl sig=upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L168-L171 incomingBranch=None
```java
 168:     @Override
 169:     public void upsertCompanyInfo(CompanyFormDto companyFormDto, String op) {
 170:         companyWriteService.upsertCompanyInfo(companyFormDto, op);
 171:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.CompanyWriteServiceImpl sig=upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L251-L302 incomingBranch=None
```java
 251:     @Override
 252:     @Transactional(rollbackFor = Exception.class)
 253:     public void upsertCompanyInfo(CompanyFormDto companyFormDto, String op) {
 254:         if (StringUtils.isBlank(companyFormDto.getCompanyName())) {
 255:             throw new ValidateException("单位名称不能为空");
 256:         }
 257:         Integer shId = companyFormDto.getShId();
 258:         Date now = new Date();
 259:         XhyCompany exist = companyQueryService.getExistByCompanyName(shId, companyFormDto.getCompanyName());
 260:         if (StringUtils.isNotBlank(companyFormDto.getPassword())) {
 261:             String storedCipher = null;
 262:             if (companyFormDto.getCompanyId() != null) {
 263:                 XhyCompany loaded = companyMapper.selectByPrimaryKey(companyFormDto.getCompanyId());
 264:                 if (loaded != null) {
 265:                     storedCipher = loaded.getPassword();
 266:                 }
 267:             } else if (exist != null) {
 268:                 storedCipher = exist.getPassword();
 269:             }
 270:             if (storedCipher == null || !storedCipher.equals(companyFormDto.getPassword())) {
 271:                 companyFormDto.setPassword(AESUtil.aesEncrypt(companyFormDto.getPassword()));
 272:             }
 273:         }
 274:         if (companyFormDto.getCompanyId() != null) {
 275:             if (exist != null && !Objects.equals(exist.getId(), companyFormDto.getCompanyId())) {
 276:                 throw new ValidateException("该单位已存在");
 277:             }
 278:             XhyCompany company = new XhyCompany();
 279:             BeanUtils.copyProperties(companyFormDto, company);
 280:             company.setId(companyFormDto.getCompanyId());
 281:             company.setShId(shId);
 282:             company.setUpdateTime(now);
 283:             update(company);
 284:         } else {
 285:             XhyCompany company = new XhyCompany();
 286:             BeanUtils.copyProperties(companyFormDto, company);
 287:             if (exist == null) {
 288:                 company.setId(SequenceUtils.getLongSequence());
 289:                 company.setCreateTime(now);
 290:                 company.setShId(shId);
 291:                 company.setUpdateTime(now);
 292:                 company.setDeleted(false);
 293:                 insert(company);
 294:             } else {
 295:                 company.setId(exist.getId());
 296:                 company.setUpdateTime(now);
 297:                 update(company);
 298:             }
 299:             companyFormDto.setCompanyId(company.getId());
 300:         }
 301:         companyPoolFormSupport.saveCompanyFormAnswer(shId, companyFormDto);
 302:     }
```

### [4] role=service depth=3 class=com.shy.db.service.CompanyQueryService sig=getExistByCompanyName(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L32-L32 incomingBranch=None
```java
  32:     XhyCompany getExistByCompanyName(Integer shId, String companyName);
```

### [5] role=other depth=3 class=com.shy.common.util.AESUtil sig=aesEncrypt(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L89-L97 incomingBranch=L270 if (storedCipher == null || !storedCipher.equals(companyFormDto.getPassword()))
```java
  89:     /**
  90:      * AES加密为base 64 code
  91:      *
  92:      * @param content 待加密的内容
  93:      * @return 加密后的base 64 code
  94:      */
  95:     public static String aesEncrypt(String content) {
  96:         return base64Encode(aesEncryptToBytes(content));
  97:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.CompanyWriteServiceImpl sig=update(com.shy.db.entity.XhyCompany) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L97-L121 incomingBranch=L274 if (companyFormDto.getCompanyId() != null)
```java
  97:     @Override
  98:     @Transactional(rollbackFor = Exception.class)
  99:     public void update(XhyCompany company) {
 100:         if (company == null || company.getId() == null) {
 101:             throw new ValidateException("数据异常!");
 102:         }
 103:         XhyCompany old = companyMapper.selectByPrimaryKey(company.getId());
 104:         applyGeo(company, true);
 105:         company.setUpdateTime(new Date());
 106:         ZpCompanyContent companyContent = new ZpCompanyContent();
 107:         BeanUtils.copyProperties(company, companyContent);
 108:         companyContent.setShId(old.getShId());
 109:         ZpCompanyContent content = companyContentMapper.selectByPrimaryKey(companyContent.getId());
 110:         if (content == null) {
 111:             companyContentMapper.insertSelective(companyContent);
 112:         } else {
 113:             companyContent.setDeleted(false);
 114:             companyContentMapper.updateByPrimaryKeySelective(companyContent);
 115:         }
 116:         companyMapper.updateByPrimaryKeySelective(company);
 117:         if (company.getIndustryIds() != null) {
 118:             userIndustryService.updateOrInsertUserIndustry(company.getShId(), company.getIndustryIds(), company.getId());
 119:         }
 120:         companyPoolFormSupport.syncOnCompanyNameChange(old, company);
 121:     }
```

### [7] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L287 if (exist == null)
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

### [8] role=service depth=3 class=com.shy.db.service.impl.CompanyWriteServiceImpl sig=insert(com.shy.db.entity.XhyCompany) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L75-L89 incomingBranch=L287 if (exist == null)
```java
  75:     @Override
  76:     @Transactional(rollbackFor = Exception.class)
  77:     public void insert(XhyCompany company) {
  78:         applyGeo(company, true);
  79:         companyMapper.insertSelective(company);
  80:         ZpCompanyContent companyContent = new ZpCompanyContent();
  81:         BeanUtils.copyProperties(company, companyContent);
  82:         companyContentMapper.insertSelective(companyContent);
  83:         if (StrUtil.isBlank(company.getPassword())) {
  84:             companyPoolFormSupport.initCompanyPassword(company.getShId(), company.getId());
  85:         }
  86:         if (company.getIndustryIds() != null) {
  87:             userIndustryService.updateOrInsertUserIndustry(company.getShId(), company.getIndustryIds(), company.getId());
  88:         }
  89:     }
```

### [9] role=component depth=3 class=com.shy.db.service.support.CompanyPoolFormSupport sig=saveCompanyFormAnswer(java.lang.Integer,com.shy.common.dto.bizForm.CompanyFormDto) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L135-L148 incomingBranch=None
```java
 135:     public void saveCompanyFormAnswer(Integer shId, CompanyFormDto companyFormDto) {
 136:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 137:         XhyFormAnswer ans = new XhyFormAnswer();
 138:         ans.setRecordId(companyFormDto.getCompanyId());
 139:         ans.setShId(shId);
 140:         ans.setFormId(formConfig.getCompanyPool());
 141:         if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) {
 142:             ans.setAnswers(companyFormDto.getFormAnswers());
 143:             formService.saveAnswers(ans, false);
 144:         } else {
 145:             ans.setAnswer(companyFormDto.assembleAnswerMap());
 146:             formService.saveUserFieldAnswer(ans);
 147:         }
 148:     }
```

### [10] role=other depth=4 class=com.shy.common.util.AESUtil sig=base64Encode(byte[]) file=xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L47-L55 incomingBranch=L270 if (storedCipher == null || !storedCipher.equals(companyFormDto.getPassword()))
```java
  47:     /**
  48:      * base 64 encode
  49:      *
  50:      * @param bytes 待编码的byte[]
  51:      * @return 编码后的base 64 code
  52:      */
  53:     private static String base64Encode(byte[] bytes) {
  54:         return Base64.getEncoder().encodeToString(bytes);
  55:     }
```

### [11] role=other depth=4 class=com.shy.common.util.AESUtil sig=aesEncryptToBytes(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L67-L87 incomingBranch=L270 if (storedCipher == null || !storedCipher.equals(companyFormDto.getPassword()))
```java
  67:     /**
  68:      * AES加密
  69:      *
  70:      * @param content 待加密的内容
  71:      * @return 加密后的byte[]
  72:      */
  73:     private static byte[] aesEncryptToBytes(String content) {
  74:         KeyGenerator keyGenerator;
  75:         try {
  76:             keyGenerator = KeyGenerator.getInstance("AES");
  77:             keyGenerator.init(128);
  78:             Cipher cipher = Cipher.getInstance(ALGORITHM);
  79:             cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY.getBytes(), "AES"));
  80: 
  81:             return cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
  82:         } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | BadPaddingException |
  83:                  IllegalBlockSizeException e) {
  84:             logger.error(e.getMessage(), e);
  85:         }
  86:         return null;
  87:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.CompanyWriteServiceImpl sig=applyGeo(com.shy.db.entity.XhyCompany,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L350-L361 incomingBranch=L274 if (companyFormDto.getCompanyId() != null)
```java
 350:     private void applyGeo(XhyCompany company, boolean ignoreEmpty) {
 351:         if (StringUtils.isNotBlank(company.getWorkPlace())) {
 352:             String[] geo = TencentGeoUtil.getGeoCodeByAddress(company.getWorkPlace());
 353:             company.setLng(geo[0]);
 354:             company.setLat(geo[1]);
 355:             company.setRegionCode(geo[2]);
 356:         } else if (!ignoreEmpty) {
 357:             company.setLng("");
 358:             company.setLat("");
 359:             company.setRegionCode("");
 360:         }
 361:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.UserIndustryServiceImpl sig=updateOrInsertUserIndustry(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L52-L78 incomingBranch=L117 if (company.getIndustryIds() != null)
```java
  52:     @Override
  53:     public void updateOrInsertUserIndustry(Integer shId, List<Integer> industryIds, Long companyId) {
  54:         List<ZpMemberIndustry> industryList = getIndustryByCompanyId(companyId);
  55:         List<Integer> oldIds = industryList.stream().map(ZpMemberIndustry::getIndustryId).collect(Collectors.toList());
  56:         List<Integer> newIds = industryIds.stream().filter(e -> e != null && e > 0)
  57:                 .filter(e -> !oldIds.contains(e))
  58:                 .collect(Collectors.toList());
  59:         Date now = new Date();
  60:         List<ZpMemberIndustry> adds = newIds.stream()
  61:                 .map(e -> {
  62:                     ZpMemberIndustry industry = new ZpMemberIndustry();
  63:                     industry.setShId(shId);
  64:                     industry.setCompanyId(companyId);
  65:                     industry.setIndustryId(e);
  66:                     industry.setCreateTime(now);
  67:                     industry.setUpdateTime(now);
  68:                     industry.setId(SequenceUtils.getLongSequence());
  69:                     return industry;
  70:                 }).collect(Collectors.toList());
  71:         if (!adds.isEmpty()) {
  72:             memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds);
  73:         }
  74:         List<Integer> deleteIds = oldIds.stream().filter(e -> e != null && e > 0)
  75:                 .filter(e -> !industryIds.contains(e))
  76:                 .collect(Collectors.toList());
  77:         deleteMemberIndustryByCompanyId(deleteIds, companyId);
  78:     }
```

### [14] role=component depth=4 class=com.shy.db.service.support.CompanyPoolFormSupport sig=syncOnCompanyNameChange(com.shy.db.entity.XhyCompany,com.shy.db.entity.XhyCompany) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L176-L186 incomingBranch=L274 if (companyFormDto.getCompanyId() != null)
```java
 176:     public void syncOnCompanyNameChange(XhyCompany old, XhyCompany updated) {
 177:         if (StringUtils.isBlank(updated.getCompanyName()) || old.getCompanyName().equals(updated.getCompanyName())) {
 178:             return;
 179:         }
 180:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(old.getShId());
 181:         companyMapper.updateStaffCompanyName(old.getShId(), updated.getId(), old.getCompanyName(), formConfig.getUserPool(),
 182:                 StaticFieldPool.COMPANY_NAME.getId());
 183:         companyMapper.updateRegistrationCompanyName(updated.getId(),
 184:                 JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getCompanyName(), updated.getId().toString()))),
 185:                 StaticFieldPool.COMPANY_ID.getId());
 186:     }
```

### [15] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L287 if (exist == null)
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [16] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=component depth=4 class=com.shy.db.service.support.CompanyPoolFormSupport sig=initCompanyPassword(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L108-L117 incomingBranch=L83 if (StrUtil.isBlank(company.getPassword()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264 incomingBranch=L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=4 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=assembleAnswerMap() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L48-L142 incomingBranch=L141 else !(CollUtil.isNotEmpty(companyFormDto.getFormAnswers()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=saveUserFieldAnswer(com.shy.db.entity.XhyFormAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751 incomingBranch=L141 else !(CollUtil.isNotEmpty(companyFormDto.getFormAnswers()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=5 class=com.shy.common.util.TencentGeoUtil sig=getGeoCodeByAddress(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/TencentGeoUtil.java#L27-L64 incomingBranch=L351 if (StringUtils.isNotBlank(company.getWorkPlace()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.UserIndustryServiceImpl sig=getIndustryByCompanyId(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L291-L295 incomingBranch=L117 if (company.getIndustryIds() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.UserIndustryServiceImpl sig=deleteMemberIndustryByCompanyId(java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L280-L289 incomingBranch=L117 if (company.getIndustryIds() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
