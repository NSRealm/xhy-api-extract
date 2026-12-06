# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e1e8c5fbac4dae7d`
- routeId: `e1e8c5fbac4dae7d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/minaAdmin/apply_user/updateMemberApplyFieldAnswer`
- resolvedPath: `/minaAdmin/apply_user/updateMemberApplyFieldAnswer`
- controller: `MinaAdminMemberApplyController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaAdminMemberApplyController#updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java`
- handlerSummary: 编辑入会申请业务字段答案
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| fieldAnswer | body | com.shy.common.dto.SingleFieldAnswer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（28 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1036`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1041`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_actor_type_ref, xhy_company, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_config, xhy_global_form_config, xhy_member, xhy_member_apply, xhy_member_apply_type, xhy_member_offer, xhy_member_user, xhy_practitioner, xhy_practitioner_registration, xhy_practitioner_type_config, xhy_user, zp_cert, zp_chamber, zp_chamber_branch, zp_company_content, zp_job, zp_member_committee, zp_member_industry
- tablesWritten: <unknown>, xhy_company, xhy_form_answer, xhy_member, xhy_member_apply, xhy_member_offer, xhy_user, zp_company_content, zp_member_committee, zp_member_committee_log, zp_member_industry

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByPrimaryKey(fieldId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKey(applyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1217 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKeyWithTenant(applyId,shId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1225 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) | branch=L4079 if (fieldAnswer.getAnswerId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081 | via=dao-method-heuristic
- #6 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(answer) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByPrimaryKey(pageId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2806 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=write | sqlOp=DML | table=xhy_member_apply | operation=memberApplyMapper.updateByPrimaryKeySelective(updateItem) | branch=L1055 if (formField.getFieldProperty().equals(APPLY_JOB.getFieldProperty())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L690 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L4079 else !(fieldAnswer.getAnswerId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773 | via=dao-method-heuristic
- #11 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(answer) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #12 | kind=read | sqlOp=SELECT | table=xhy_member_apply_type | operation=memberApplyTypeMapper.selectByExampleLimitOne(example) | branch=L712 else !(apply.getApplyType() == 13) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #14 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #15 | kind=read | sqlOp=SELECT | table=zp_cert | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKey(answerId) | branch=L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5242 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L746 if (apply.getMemberType() == 1) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #18 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L709 if (apply.getApplyType() == 12) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #19 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #21 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #24 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.insertSelective(user) | branch=L1126 if (user == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252 | via=InsertSelectiveMapper.insertSelective
- #25 | kind=write | sqlOp=UPDATE | table=<unknown> | operation=answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer) | branch=L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36
- #26 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample
- #27 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L1126 if (user == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #28 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByPrimaryKey(offerId) | branch=L63 if (member == null || member.getDeleted()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L54 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #29 | kind=write | sqlOp=DML | table=xhy_member_offer | operation=memberOfferMapper.updateByPrimaryKeySelective(offer) | branch=L63 if (member == null || member.getDeleted()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L58 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #30 | kind=write | sqlOp=DML | table=xhy_member | operation=memberMapper.updateByPrimaryKeySelective(member) | branch=L68 if (!CollUtil.isEqualList(jobIds,oldJobIds)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #31 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) | branch=L71 if (!adds.isEmpty()) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72 | via=dao-method-heuristic
- #32 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.updateByPrimaryKeySelective(company) | branch=L75 if (formField.getFieldProperty().equals(WORK_PLACE.getFieldProperty())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L62 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #33 | kind=write | sqlOp=UPDATE | table=xhy_member_offer | operation=memberOfferMapper.updateMemberNo(shId,offerId,StringUtils.isBlank(memberNo) ? null : memberNo) | branch=L90 if (member == null || Boolean.TRUE.equals(member.getDeleted())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L67 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L39-46
- #34 | kind=write | sqlOp=DML | table=xhy_member | operation=memberMapper.updateByPrimaryKeySelective(member) | branch=L87 if (formField.getFieldProperty().equals(MEMBER_NO.getFieldProperty())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L61 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #35 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L165 if (user != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #36 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L165 if (user != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #37 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L165 if (user != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #38 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L1126 if (user == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #39 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getJobMaxSortOrder(member.getShId(),member.getBranchId(),member.getJobId()) | branch=L48 if (oldJob == null || !oldJob.equals(member.getJobId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1830-1832
- #40 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | branch=L72 if (formField.getFieldProperty().equals(INDUSTRY_IDS.getFieldProperty())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294 | via=SelectByExampleMapper.selectByExample
- #41 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) | branch=L72 if (formField.getFieldProperty().equals(INDUSTRY_IDS.getFieldProperty())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #42 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectCountByExample(example) | branch=L90 if (member == null || Boolean.TRUE.equals(member.getDeleted())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L504 | via=SelectCountByExampleMapper.selectCountByExample
- #43 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L105 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166 | via=dao-method-heuristic
- #44 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(company.getId()) | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #45 | kind=read | sqlOp=SELECT | table=zp_company_content | operation=companyContentMapper.selectByPrimaryKey(companyContent.getId()) | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #46 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.insertSelective(companyContent) | branch=L110 if (content == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111 | via=InsertSelectiveMapper.insertSelective
- #47 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.updateByPrimaryKeySelective(companyContent) | branch=L110 else !(content == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #48 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.updateByPrimaryKeySelective(company) | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #49 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L165 if (user != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #50 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L165 if (user != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #51 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | branch=L1126 if (user == null) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #52 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByPrimaryKey(jobId) | branch=L63 if (member == null || member.getDeleted()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #53 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L63 if (member == null || member.getDeleted()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L828 | via=SelectByExampleMapper.selectByExample
- #54 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectCountByExample(example) | branch=L63 if (member == null || member.getDeleted()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L83 | via=SelectCountByExampleMapper.selectCountByExample
- #55 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L87 if (formField.getFieldProperty().equals(MEMBER_NO.getFieldProperty())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberNoOccupancyChecker.java#L52 | via=dao-method-heuristic
- #56 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L113 if (subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #57 | kind=write | sqlOp=UPDATE | table=xhy_user | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #58 | kind=write | sqlOp=UPDATE | table=xhy_form_answer | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #59 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_company | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #60 | kind=write | sqlOp=UPDATE | table=xhy_form_answer | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #61 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner_registration | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #62 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #63 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_actor_type_ref | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #64 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner_type_config | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #65 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_company | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #66 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L165 if (user != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #67 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L357 if (needChamberName) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #68 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L68 if (!CollUtil.isEqualList(jobIds,oldJobIds)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874 | via=SelectByExampleMapper.selectByExample
- #69 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByPrimaryKey(member.getId()) | branch=L120 if (member.getId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L121 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #70 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByPrimaryKey(memberId) | branch=L80 else !(committeeMember == null || Boolean.TRUE.equals(committeeMember.getDeleted())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L116 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #71 | kind=read | sqlOp=SELECT | table=zp_member_committee | operation=memberCommitteeMapper.selectByExample(example) | branch=L80 else !(committeeMember == null || Boolean.TRUE.equals(committeeMember.getDeleted())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L302 | via=SelectByExampleMapper.selectByExample
- #72 | kind=write | sqlOp=DML | table=zp_member_committee | operation=memberCommitteeMapper.updateByExampleSelective(remove,removeExample) | branch=L109 if (!toRemove.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #73 | kind=write | sqlOp=DML | table=zp_member_committee | operation=memberCommitteeMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) | branch=L118 if (!toAdd.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L130 | via=dao-method-heuristic
- #74 | kind=write | sqlOp=DML | table=zp_member_committee_log | operation=memberCommitteeLogMapper.batchInsertSelectiveWithoutGeneratedKeys(logs) | branch=L80 else !(committeeMember == null || Boolean.TRUE.equals(committeeMember.getDeleted())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332 | via=dao-method-heuristic
- #75 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L113 if (subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801 | via=dao-method-heuristic
- #76 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L68 if (!CollUtil.isEqualList(jobIds,oldJobIds)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formField == null,"字段不存在") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1036
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(memberApply == null,"未找到申请信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1041
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4082 if (answer == null) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4095 if (answerList.isEmpty()) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4104 if (pageAnswers.size() != 1) | snippet=new ValidateException("修改失败！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4109 if (answer == null) | snippet=new ValidateException("参数错误，未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4110
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("保存失败，计算得分异常！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4124
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4774 if (answer == null) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4775
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | snippet=AssertUtils.error(fieldAnswer.getAnswerId() == null,"联络人答案ID不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1119
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | snippet=AssertUtils.error(contactAnswer == null,"未找到联络人表单答案！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1121
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | snippet=AssertUtils.error(CommonUtil.isBlank(mobile),"联络人手机号不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1123
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L712 else !(apply.getApplyType() == 13) | snippet=AssertUtils.error(applyType == null || applyType.getFormId() == 0,"未找到对应会员类型的申请表单！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formField == null,"字段不存在") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L148
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L105 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) | snippet=AssertUtils.error(!PhoneUtil.isPhone(mobile),"手机号码格式错误，仅支持大陆及港澳台！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L107
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | snippet=AssertUtils.error(StringUtils.isBlank(companyName),"单位名称不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L116
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L118 if (exist != null && !exist.getId().equals(fieldAnswer.getRecordId())) | snippet=new ValidateException("单位名称已存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L119
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(field == null,"字段不存在") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4718 if (outerModify && (bizFields().contains(field.getFieldProperty()) || checkFields().contains(field.getFi...) | snippet=new ValidateException("调用错误！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4720
- #20 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L4722 if (isUserEdit && !field.getEditable()) | snippet=new BizException("该字段无法修改！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4723
- #21 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L4725 if (isUserEdit && StaticFieldPool.userEditForbidden(field.getFieldProperty())) | snippet=new BizException("信息无法修改！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4726
- #22 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L365 if (existsOfferNo(shId,memberNo,excludeOfferId)) | snippet=new ValidateException("任职编号:{}已存在！",memberNo) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L366
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L72 if (existsMemberNo(shId,branchId,memberNo,memberId)) | snippet=new ValidateException("会员编号:{}已存在！",memberNo) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L73
- #25 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L57 if (jobIds.isEmpty()) | snippet=new ValidateException("未设置会员等级！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L58
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L167 if (user != null) | snippet=new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}",user.getUsername(),user.getCompanyName()) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L100 if (company == null || company.getId() == null) | snippet=new ValidateException("数据异常!") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L96 if (!jobList.isEmpty()) | snippet=AssertUtils.error(branchIds.size() != 1,"职务信息有误！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L98
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L80 else !(committeeMember == null || Boolean.TRUE.equals(committeeMember.getDeleted())) | snippet=AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()) || !Objects.equals(member.getShId(),shId),"会员信息不存在") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L482
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L80 else !(committeeMember == null || Boolean.TRUE.equals(committeeMember.getDeleted())) | snippet=AssertUtils.error(true,message) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L182
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L68 if (!CollUtil.isEqualList(jobIds,oldJobIds)) | snippet=AssertUtils.error(!matched,"会员等级与会员类型不匹配，请重新选择") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L146
- #33 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #34 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #35 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #36 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #37 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347
- #38 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (request == null) | snippet=new BizException("系统异常，未获取到请求") | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38
- #39 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L44 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45
- #40 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserApplyServiceImpl | method=updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1025
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserApplyServiceImpl | method=updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer,java.lang.Integer) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1031
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberFormServiceImpl | method=updateBizFieldAnswer(com.shy.common.dto.SingleFieldAnswer,boolean) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L139
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=createUserByAuthMobile(java.lang.Integer,java.lang.String) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L243
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=updateWorkPlace(java.lang.Long,java.lang.String) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L55
- tx#7 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberCommitteeServiceImpl | method=updateMemberCommitteesWithLimit(java.lang.Integer,java.lang.Long,java.util.List) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L145
- tx#8 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=update(com.shy.db.entity.XhyCompany) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98
- tx#9 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberCommitteeServiceImpl | method=updateMemberCommittees(java.lang.Integer,java.lang.Long,java.util.List) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L83
- tx#10 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberCommitteeServiceImpl | method=updateMemberCommittees(java.lang.Integer,java.lang.Long,java.util.List,java.lang.String) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L93

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build()) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#3 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1294 if (diff < 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1294 if (diff < 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1294 if (diff < 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#10 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49

### diagnostics
- kind=SQL_WRITE_TARGET_UNRESOLVED | severity=warning | reason=SET 的目标列无法全部绑定到具体表。 | samples=[{'callSite': 'xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744'}, {'callSite': 'xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36'}]
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=178 | reason=LLM 源码切片仅保留前 24/178 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134
- 表 xhy_member_apply ← operation=memberApplyMapper.updateByPrimaryKeySelective(updateItem) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L690；branch=L1055 if (formField.getFieldProperty().equals(APPLY_JOB.getFieldProperty()))
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785
- 表 xhy_user ← operation=userMapper.insertSelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252；branch=L1126 if (user == null)
- 表 <unknown> ← operation=answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744；branch=L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty()))
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348；branch=L1126 if (user == null)
- 表 xhy_member_offer ← operation=memberOfferMapper.updateByPrimaryKeySelective(offer) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L58；branch=L63 if (member == null || member.getDeleted())
- 表 xhy_member ← operation=memberMapper.updateByPrimaryKeySelective(member) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52；branch=L68 if (!CollUtil.isEqualList(jobIds,oldJobIds))
- 表 zp_member_industry ← operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72；branch=L71 if (!adds.isEmpty())
- 表 xhy_company ← operation=companyMapper.updateByPrimaryKeySelective(company) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L62；branch=L75 if (formField.getFieldProperty().equals(WORK_PLACE.getFieldProperty()))
- 表 xhy_member_offer ← operation=memberOfferMapper.updateMemberNo(shId,offerId,StringUtils.isBlank(memberNo) ? null : memberNo) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L67；branch=L90 if (member == null || Boolean.TRUE.equals(member.getDeleted()))
- 表 xhy_member ← operation=memberMapper.updateByPrimaryKeySelective(member) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L61；branch=L87 if (formField.getFieldProperty().equals(MEMBER_NO.getFieldProperty()))
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L1126 if (user == null)
- 表 zp_member_industry ← operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288；branch=L72 if (formField.getFieldProperty().equals(INDUSTRY_IDS.getFieldProperty()))
- 表 zp_company_content ← operation=companyContentMapper.insertSelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111；branch=L110 if (content == null)
- 表 zp_company_content ← operation=companyContentMapper.updateByPrimaryKeySelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114；branch=L110 else !(content == null)
- 表 xhy_company ← operation=companyMapper.updateByPrimaryKeySelective(company) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116；branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577；branch=L113 if (subjectEnum == SubjectEnum.PERSON_FIELD_FORM)
- 表 xhy_user ← operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181；branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM)
- 表 xhy_form_answer ← operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181；branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM)
- 表 xhy_form_answer ← operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183；branch=L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM)
- 表 zp_member_committee ← operation=memberCommitteeMapper.updateByExampleSelective(remove,removeExample) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116；branch=L109 if (!toRemove.isEmpty())
- 表 zp_member_committee ← operation=memberCommitteeMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L130；branch=L118 if (!toAdd.isEmpty())
- 表 zp_member_committee_log ← operation=memberCommitteeLogMapper.batchInsertSelectiveWithoutGeneratedKeys(logs) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332；branch=L80 else !(committeeMember == null || Boolean.TRUE.equals(committeeMember.getDeleted()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 64 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaAdminMemberApplyController sig=updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L49-L55 incomingBranch=None
```java
  49:     @PostMapping("updateMemberApplyFieldAnswer")
  50:     @Operation(summary="编辑入会申请业务字段答案")
  51:     @Idempotent
  52:     public Object updateMemberApplyFieldAnswer(@RequestBody @Validated SingleFieldAnswer fieldAnswer) {
  53:         userApplyService.updateMemberApplyFieldAnswer(fieldAnswer);
  54:         return ResponseUtil.ok();
  55:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyServiceImpl sig=updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1024-L1028 incomingBranch=None
```java
1024:     @Override
1025:     @Transactional(rollbackFor = Exception.class)
1026:     public void updateMemberApplyFieldAnswer(SingleFieldAnswer fieldAnswer) {
1027:         updateMemberApplyFieldAnswer(fieldAnswer, null);
1028:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserApplyServiceImpl sig=updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1030-L1070 incomingBranch=None
```java
1030:     @Override
1031:     @Transactional(rollbackFor = Exception.class)
1032:     public void updateMemberApplyFieldAnswer(SingleFieldAnswer fieldAnswer, Integer shId) {
1033:         XhyFormField formField = shId == null
1034:                 ? formService.getFieldById(fieldAnswer.getFieldId())
1035:                 : formService.getFieldById(fieldAnswer.getFieldId(), shId);
1036:         AssertUtils.error(formField == null, "字段不存在");
1037: 
1038:         XhyMemberApply memberApply = shId == null
1039:                 ? getById(fieldAnswer.getRecordId())
1040:                 : getByIdAndShId(fieldAnswer.getRecordId(), shId);
1041:         AssertUtils.error(memberApply == null, "未找到申请信息！");
1042: 
1043:         // 更新memberApply 对应的formAnswer的数据
1044:         formService.upsertSingleFieldAnswer(formField, fieldAnswer);
1045: 
1046:         // 子表单内字段挂在虚拟页上（表单没有 xhy_form_page 行时读取端约定用 pageId = 0，见 FormServiceImpl.NO_PAGE_ID），
1047:         // 这种页取不到页对象，必须按 null 处理，否则下面取 flag 会空指针
1048:         XhyFormPage formPage = formField.getPageId() != null && formField.getPageId() > 0
1049:                 ? formService.getPageById(formField.getPageId())
1050:                 : null;
1051:         // 如果修改的是会员字段，更新memberApply表数据
1052:         if (formPage != null
1053:                 && CommonUtil.isNotBlank(formField.getFieldProperty())
1054:                 && formPage.getFlag() == SubjectEnum.MEMBER_FIELD_FORM.getSubjectType()) {
1055:             if (formField.getFieldProperty().equals(APPLY_JOB.getFieldProperty())) {
1056:                 memberApply.setApplyJob(Integer.parseInt(fieldAnswer.getAnswers().get(0).getBizValue()));
1057:                 update(memberApply);
1058:             } else if (formField.getFieldProperty().equals(OFFER_JOB.getFieldProperty())) {
1059:                 memberApply.setOfferJob(Integer.parseInt(fieldAnswer.getAnswers().get(0).getBizValue()));
1060:                 update(memberApply);
1061:             } else if (formField.getFieldProperty().equals(COMMITTEES.getFieldProperty())) {
1062:                 String committees = fieldAnswer.getAnswers().stream().map(FormAnswerItem::getBizValue).collect(Collectors.joining(","));
1063:                 memberApply.setCommittees(committees);
1064:                 update(memberApply);
1065:             }
1066:         }
1067: 
1068:         // 同步更新字段池中的引用字段（个人/单位）
1069:         syncApplyFieldToPool(formField, formPage, memberApply, fieldAnswer);
1070:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldById(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3468-L3471 incomingBranch=None
```java
3468:     @Override
3469:     public XhyFormField getFieldById(Long fieldId) {
3470:         return fieldMapper.selectByPrimaryKey(fieldId);
3471:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481 incomingBranch=None
```java
3473:     @Override
3474:     public XhyFormField getFieldById(Long fieldId, Integer shId) {
3475:         if (fieldId == null || shId == null) {
3476:             return null;
3477:         }
3478:         ZPExample example = new ZPExample(XhyFormField.class);
3479:         example.or().andEqualTo("id", fieldId).andEqualTo("shId", shId);
3480:         return fieldMapper.selectByExampleLimitOne(example);
3481:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1215-L1218 incomingBranch=None
```java
1215:     @Override
1216:     public XhyMemberApply getById(Long applyId) {
1217:         return fillApplyDetail(memberApplyMapper.selectByPrimaryKey(applyId));
1218:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getByIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1220-L1226 incomingBranch=None
```java
1220:     @Override
1221:     public XhyMemberApply getByIdAndShId(Long applyId, Integer shId) {
1222:         if (applyId == null || shId == null) {
1223:             return null;
1224:         }
1225:         return fillApplyDetail(memberApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId));
1226:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4073-L4137 incomingBranch=None
```java
4073:     @Override
4074:     @Transactional(rollbackFor = Exception.class)
4075:     public void upsertSingleFieldAnswer(XhyFormField field,SingleFieldAnswer fieldAnswer) {
4076:         // 客户端可能把展示文案「至今」原样写回（如开放接口读到展示值后提交），先按字段日期粒度还原成约定值
4077:         FormAnswerUtils.normalizePresentAnswers(fieldAnswer.getAnswers(), field.getParamType(), field.getFormParamLimit());
4078:         XhyFormAnswer answer;
4079:         if (fieldAnswer.getAnswerId() != null) {
4080:             // 按答案 id + 字段所属租户取回，禁止用客户端 answerId 改写其他协会答案
4081:             answer = answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(), field.getShId());
4082:             if (answer == null) {
4083:                 throw new ValidateException("未找到表单答案！");
4084:             }
4085:         } else {
4086:             Long formId = field.getFormId();
4087:             Long pageId = field.getPageId();
4088:             //如果是引用的字段，formId需要替换成引用字段的formId
4089:             //如果根据字段本身的formId没找到答案
4090:             List<XhyFormAnswer> answerList = getAnsByRecordId(formId, fieldAnswer.getRecordId());
4091:             if (answerList.isEmpty()) {
4092:                 //通过引用字段的formId再查一下
4093:                 XhyFormField rootField = getRootField(fieldAnswer.getFieldId());
4094:                 answerList = getAnsByRecordId(rootField.getFormId(), fieldAnswer.getRecordId());
4095:                 if (answerList.isEmpty()) {
4096:                     throw new ValidateException("未找到表单答案！");
4097:                 }
4098:                 pageId = rootField.getPageId();
4099:             }
4100:             //筛选出字段所在页的答案
4101:             Long finalPageId = pageId;
4102:             List<XhyFormAnswer> pageAnswers = answerList.stream().filter(e -> e.getPageId().equals(finalPageId))
4103:                     .collect(Collectors.toList());
4104:             if (pageAnswers.size() != 1) {
4105:                 throw new ValidateException("修改失败！");
4106:             }
4107:             answer = pageAnswers.get(0);
4108:         }
4109:         if (answer == null) {
4110:             throw new ValidateException("参数错误，未找到表单答案！");
4111:         }
4112:         fieldAnswer.setRecordId(answer.getRecordId());
4113: 
4114:         List<FormAnswerItem> oldAnswers = answer.getAnswer().get(field.getAnswerMapKey());
4115:         if (oldAnswers == null) {
4116:             oldAnswers = answer.getAnswer().getOrDefault(field.getId().toString(), new ArrayList<>());
4117:         }
4118:         //处理选项计数
4119:         dealOptionCounter(field, oldAnswers, fieldAnswer.getAnswers());
4120:         //处理得分
4121:         try {
4122:             dealAnswerScore(answer, oldAnswers, fieldAnswer.getAnswers(), field);
4123:         } catch (Exception e) {
4124:             throw new ValidateException("保存失败，计算得分异常！");
4125:         }
4126:         //处理统计字段
4127:         updateStatAns(field, fieldAnswer);
4128:         //处理跳题
4129:         dealJump(field, fieldAnswer.getAnswers(), answer, oldAnswers);
4130: 
4131:         //更新答案
4132:         answer.getAnswer().put(field.getAnswerMapKey(), fieldAnswer.getAnswers());
4133:         answer.setUpdateTime(new Date());
4134:         answerMapper.updateByPrimaryKeySelective(answer);
4135: 
4136:         SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build());
4137:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPageById(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2804-L2807 incomingBranch=None
```java
2804:     @Override
2805:     public XhyFormPage getPageById(Long pageId) {
2806:         return pageMapper.selectByPrimaryKey(pageId);
2807:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=update(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L687-L691 incomingBranch=L1055 if (formField.getFieldProperty().equals(APPLY_JOB.getFieldProperty()))
```java
 687:     @Override
 688:     public void update(XhyMemberApply updateItem) {
 689:         updateItem.setUpdateTime(new Date());
 690:         memberApplyMapper.updateByPrimaryKeySelective(updateItem);
 691:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=syncApplyFieldToPool(com.shy.db.entity.XhyFormField,com.shy.db.entity.XhyFormPage,com.shy.db.entity.XhyMemberApply,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1072-L1097 incomingBranch=None
```java
1072:     /**
1073:      * 将申请表单字段答案同步到字段池（个人池/单位池/联络人个人池）。
1074:      * 须新建 SingleFieldAnswer，且不可复用申请表 answerId，否则会再次写申请表答案。
1075:      */
1076:     private void syncApplyFieldToPool(XhyFormField formField, XhyFormPage formPage,
1077:                                       XhyMemberApply memberApply, SingleFieldAnswer fieldAnswer) {
1078:         // 子表单等虚拟页（pageId = 0）取不到页对象，无法判断字段池归属，直接跳过同步
1079:         if (formPage == null) {
1080:             return;
1081:         }
1082:         if (formPage.getFlag() != SubjectEnum.PERSON_FIELD_FORM.getSubjectType()
1083:                 && formPage.getFlag() != SubjectEnum.COMPANY_FIELD_FORM.getSubjectType()
1084:                 && formPage.getFlag() != SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) {
1085:             return;
1086:         }
1087:         // 需同步字段池时必为引用字段
1088:         if (formField.getRefId() == null || formField.getRefId() <= 0) {
1089:             return;
1090:         }
1091:         SingleFieldAnswer poolFieldAnswer = new SingleFieldAnswer();
1092:         poolFieldAnswer.setFieldId(formField.getRefId());
1093:         poolFieldAnswer.setAnswers(fieldAnswer.getAnswers());
1094:         poolFieldAnswer.setRecordId(resolveBizRecordId(formPage, memberApply, fieldAnswer));
1095:         // 审核端修改，按非用户自助编辑处理，避免字段池 editable 拦截
1096:         memberService.updateBizFieldAnswer(poolFieldAnswer, false);
1097:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.UserApplyServiceImpl sig=fillApplyDetail(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1228-L1240 incomingBranch=None
```java
1228:     private XhyMemberApply fillApplyDetail(XhyMemberApply apply) {
1229:         if (apply == null) {
1230:             return null;
1231:         }
1232:         userApplyAuditService.setApplySubject(apply);
1233:         apply.setFormId(userApplyAuditService.getApplyFormId(apply));
1234: 
1235:         if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) {
1236:             ActorTypeVo typeInfo = practitionerService.getTypeInfo(apply.getPractitionerType());
1237:             apply.setPractitionerFormId(typeInfo == null ? null : typeInfo.getFormId());
1238:         }
1239:         return apply;
1240:     }
```

### [13] role=other depth=4 class=com.shy.common.util.FormAnswerUtils sig=normalizePresentAnswers(java.util.List,java.lang.String,com.shy.common.entity.FormParamLimit) file=xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L75-L88 incomingBranch=None
```java
  75:     /**
  76:      * 回写归一：把客户端回传的展示文案「至今」还原成日期约定值（同一份答案里逐项处理）。
  77:      * 只处理日期字段，其它类型不动；判空后逐项替换，避免把「至今」当成日期文本落库。
  78:      */
  79:     public static void normalizePresentAnswers(List<FormAnswerItem> answerItems, String paramType, FormParamLimit limit) {
  80:         if (CollUtil.isEmpty(answerItems) || !FormFieldTypeEnum.DATE.getCode().equals(paramType)) {
  81:             return;
  82:         }
  83:         for (FormAnswerItem item : answerItems) {
  84:             if (item != null) {
  85:                 item.setAnswer(FormDateUtils.normalizePresentAnswer(item.getAnswer(), paramType, limit));
  86:             }
  87:         }
  88:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272 incomingBranch=L4079 else !(fieldAnswer.getAnswerId() != null)
```java
1267:     private List<XhyFormAnswer> getAnsByRecordId(Long formId, Long recordId) {
1268:         ZPExample example = new ZPExample(XhyFormAnswer.class);
1269:         example.or().andEqualTo("formId", formId).andEqualTo("recordId", recordId)
1270:                 .andEqualTo("deleted", 0);
1271:         return answerMapper.selectByExample(example);
1272:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getRootField(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-L2669 incomingBranch=L4091 if (answerList.isEmpty())
```java
2659:     @Override
2660:     public XhyFormField getRootField(Long fieldId) {
2661:         XhyFormField field = getFieldById(fieldId);
2662:         if (field.getRefId() > 0) {
2663:             XhyFormField refField = getFieldById(field.getRefId());
2664:             if (refField != null) {
2665:                 field = refField;
2666:             }
2667:         }
2668:         return field;
2669:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=dealAnswerScore(com.shy.db.entity.XhyFormAnswer,java.util.List,java.util.List,com.shy.db.entity.XhyFormField) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4279-L4305 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=updateStatAns(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4757-L4786 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=dealJump(com.shy.db.entity.XhyFormField,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4139-L4157 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.UserApplyServiceImpl sig=resolveBizRecordId(com.shy.db.entity.XhyFormPage,com.shy.db.entity.XhyMemberApply,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1099-L1113 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.MemberServiceImpl sig=updateBizFieldAnswer(com.shy.common.dto.SingleFieldAnswer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L322-L325 incomingBranch=None
```java
 322:     @Override
 323:     public void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit) {
 324:         memberFormService.updateBizFieldAnswer(fieldAnswer, isUserEdit);
 325:     }
```

### [22] role=service depth=5 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=setApplySubject(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L737-L754 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=getApplyFormId(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L704-L718 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.PractitionerServiceImpl sig=getTypeInfo(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L87-L91 incomingBranch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0)
```java
  87:     @Override
  88:     public ActorTypeVo getTypeInfo(Long practitionerType) {
  89:         // 类型读取走只读服务：评价侧（PractitionerEvaluationService）也要用，避免其反向依赖本类形成环（#4049）
  90:         return practitionerQueryService.getTypeInfo(practitionerType);
  91:     }
```
