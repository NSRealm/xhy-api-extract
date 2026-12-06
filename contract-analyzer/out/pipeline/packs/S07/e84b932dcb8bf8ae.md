# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e84b932dcb8bf8ae`
- routeId: `e84b932dcb8bf8ae`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/chamber_audit/updateUser`
- resolvedPath: `/admin/chamber_audit/updateUser`
- controller: `AdminChamberAuditController`
- handlerSignature: `com.shy.admin.controller.AdminChamberAuditController#updateAndBranch(com.shy.common.dto.MemberFullInfoDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java`
- handlerSummary: 修改入驻企业
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| memberDetail | body | com.shy.common.dto.MemberFullInfoDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（32 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L113`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L445`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L450`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type_ref, xhy_company, xhy_form_answer, xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_member, xhy_practitioner, xhy_practitioner_registration, xhy_practitioner_type_config, xhy_user, zp_chamber, zp_chamber_branch, zp_company_content, zp_honesty_wx_evaluate, zp_job, zp_member_committee, zp_member_industry
- tablesWritten: xhy_company, xhy_form_answer, xhy_member, xhy_user, zp_company_content, zp_member_committee, zp_member_committee_log, zp_member_industry

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=UPDATE | table=xhy_member | operation=memberMapper.clearTime(memberInfo.getMemberId(),memberInfo.getJoinTime(),memberInfo.getExpireTime()) | branch=L120 if (memberInfo.getJoinTime() == null || memberInfo.getExpireTime() == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L121 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L47-59 | dynamicTags=if
- #2 | kind=write | sqlOp=DML | table=xhy_member | operation=memberMapper.updateByPrimaryKeySelective(member) | branch=L131 else !(!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L135 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=write | sqlOp=UPDATE | table=xhy_member | operation=memberMapper.clearTime(memberInfo.getMemberId(),memberInfo.getJoinTime(),memberInfo.getExpireTime()) | branch=L137 if (memberInfo.getJoinTime() == null || memberInfo.getExpireTime() == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L138 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L47-59 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByPrimaryKeyWithTenant(memberInfo.getMemberId(),shId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L449 | via=dao-method-heuristic
- #5 | kind=write | sqlOp=DML | table=xhy_member | operation=memberMapper.updateByPrimaryKeySelective(member) | branch=L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #6 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByExampleLimitOne(example) | branch=L466 if (!oldCompany.getCompanyName().equals(company.getCompanyName())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L151 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getJobMaxSortOrder(member.getShId(),member.getBranchId(),member.getJobId()) | branch=L48 if (oldJob == null || !oldJob.equals(member.getJobId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1830-1832
- #8 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(companyId) | branch=L461 if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L76 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=zp_company_content | operation=companyContentMapper.selectByPrimaryKey(companyId) | branch=L461 if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L80 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=zp_honesty_wx_evaluate | operation=companyMapper.getAverage(companyId) | branch=L461 if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L84 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L61-63
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #12 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L100 if (StringUtils.isNotBlank(userDto.getMobile())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(companyFormDto.getCompanyId()) | branch=L262 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L263 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(company.getId()) | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=read | sqlOp=SELECT | table=zp_company_content | operation=companyContentMapper.selectByPrimaryKey(companyContent.getId()) | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #18 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.insertSelective(companyContent) | branch=L110 if (content == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111 | via=InsertSelectiveMapper.insertSelective
- #19 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.updateByPrimaryKeySelective(companyContent) | branch=L110 else !(content == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #20 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.updateByPrimaryKeySelective(company) | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #21 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.insertSelective(company) | branch=L287 if (exist == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79 | via=InsertSelectiveMapper.insertSelective
- #22 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.insertSelective(companyContent) | branch=L287 if (exist == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L82 | via=InsertSelectiveMapper.insertSelective
- #23 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.insertSelective(user) | branch=L297 if (exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80 | via=InsertSelectiveMapper.insertSelective
- #24 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L297 else !(exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #25 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #26 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberNoOccupancyChecker.java#L52 | via=dao-method-heuristic
- #27 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L357 if (needChamberName) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #28 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874 | via=SelectByExampleMapper.selectByExample
- #29 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByPrimaryKey(member.getId()) | branch=L120 if (member.getId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L121 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #30 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByPrimaryKey(jobId) | branch=L48 if (oldJob == null || !oldJob.equals(member.getJobId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #31 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByPrimaryKey(memberId) | branch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L116 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #32 | kind=read | sqlOp=SELECT | table=zp_member_committee | operation=memberCommitteeMapper.selectByExample(example) | branch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L302 | via=SelectByExampleMapper.selectByExample
- #33 | kind=write | sqlOp=DML | table=zp_member_committee | operation=memberCommitteeMapper.updateByExampleSelective(remove,removeExample) | branch=L109 if (!toRemove.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #34 | kind=write | sqlOp=DML | table=zp_member_committee | operation=memberCommitteeMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) | branch=L118 if (!toAdd.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L130 | via=dao-method-heuristic
- #35 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #36 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #37 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #38 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #39 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #40 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #41 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #42 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | branch=L461 if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L129 | via=SelectByExampleMapper.selectByExample
- #43 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) | branch=L71 if (!adds.isEmpty()) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72 | via=dao-method-heuristic
- #44 | kind=write | sqlOp=UPDATE | table=xhy_user | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #45 | kind=write | sqlOp=UPDATE | table=xhy_form_answer | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #46 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_company | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #47 | kind=write | sqlOp=UPDATE | table=xhy_form_answer | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #48 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner_registration | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #49 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #50 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_actor_type_ref | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #51 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner_type_config | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #52 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_company | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L274 if (companyFormDto.getCompanyId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #53 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.updateByPrimaryKeySelective(company) | branch=L83 if (StrUtil.isBlank(company.getPassword())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L116 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #54 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #55 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #56 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L647 if (StringUtils.isNotBlank(user.getMobile())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #57 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L81 if (StringUtils.isBlank(user.getPassword())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #58 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L611 | via=dao-method-heuristic
- #59 | kind=write | sqlOp=DML | table=zp_member_committee_log | operation=memberCommitteeLogMapper.batchInsertSelectiveWithoutGeneratedKeys(logs) | branch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332 | via=dao-method-heuristic
- #60 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | branch=L117 if (company.getIndustryIds() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294 | via=SelectByExampleMapper.selectByExample
- #61 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) | branch=L117 if (company.getIndustryIds() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #62 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | branch=L83 if (StrUtil.isBlank(company.getPassword())) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #63 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L656 if (StringUtils.isNotBlank(user.getIdCard())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150 | via=dao-method-heuristic
- #64 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 else !(requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801 | via=dao-method-heuristic
- #65 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #66 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L141 else !(CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #67 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample
- #68 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | snippet=AssertUtils.error(CollUtil.isEmpty(memberInfo.getJobId()),"请选择会员等级！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L113
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L444 if (memberInfo.getMemberId() == null) | snippet=new ValidateException("会员id不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L445
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(oldMember == null,"未找到会员信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L450
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L451 if (memberInfo.getMemberType() != null && !oldMember.getMemberType().equals(memberInfo.getMemberType())) | snippet=new ValidateException("会员类型无法修改！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L452
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L456 if (StringUtils.isBlank(user.getMobile())) | snippet=new ValidateException("请填写负责人手机号！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L457
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L462 if (company == null || StringUtils.isBlank(company.getCompanyName())) | snippet=new ValidateException("单位信息不完整！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L463
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L469 if (exist != null) | snippet=new ValidateException("单位名称已存在，如果需要更换会员的单位信息，请删除此条信息后重新添加！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L470
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L72 if (existsMemberNo(shId,branchId,memberNo,memberId)) | snippet=new ValidateException("会员编号:{}已存在！",memberNo) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L73
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L57 if (jobIds.isEmpty()) | snippet=new ValidateException("未设置会员等级！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L58
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L167 if (user != null) | snippet=new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}",user.getUsername(),user.getCompanyName()) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L254 if (StringUtils.isBlank(companyFormDto.getCompanyName())) | snippet=new ValidateException("单位名称不能为空") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L255
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L275 if (exist != null && !Objects.equals(exist.getId(),companyFormDto.getCompanyId())) | snippet=new ValidateException("该单位已存在") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L276
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | snippet=new ValidateException("手机号/身份证不能为空") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L297 else !(exist == null) | snippet=AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L96 if (!jobList.isEmpty()) | snippet=AssertUtils.error(branchIds.size() != 1,"职务信息有误！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L98
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | snippet=AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()) || !Objects.equals(member.getShId(),shId),"会员信息不存在") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L482
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | snippet=AssertUtils.error(true,message) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L182
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L100 if (company == null || company.getId() == null) | snippet=new ValidateException("数据异常!") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101
- #24 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L637 if (exist == null || exist.getId() == null) | snippet=new ValidateException("参数错误，未找到用户信息！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | snippet=new ValidateException("保存失败，用户手机号已存在") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | snippet=new ValidateException("请输入手机号码！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | snippet=AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) | snippet=AssertUtils.error(!matched,"会员等级与会员类型不匹配，请重新选择") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L146
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #34 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (request == null) | snippet=new BizException("系统异常，未获取到请求") | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38
- #35 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L44 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45
- #36 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberWriteServiceImpl | method=updateMemberInfo(com.shy.common.dto.MemberFullInfoDto,java.lang.String) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L88
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberCommitteeServiceImpl | method=updateMemberCommitteesWithLimit(java.lang.Integer,java.lang.Long,java.util.List) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L145
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L252
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283
- tx#7 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberCommitteeServiceImpl | method=updateMemberCommittees(java.lang.Integer,java.lang.Long,java.util.List) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L83
- tx#8 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=update(com.shy.db.entity.XhyCompany) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98
- tx#9 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=insert(com.shy.db.entity.XhyCompany) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L76
- tx#10 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=insertUser(com.shy.db.entity.XhyUser) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75
- tx#11 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberCommitteeServiceImpl | method=updateMemberCommittees(java.lang.Integer,java.lang.Long,java.util.List,java.lang.String) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L93

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new MemberAddOrUpdateEvent(memberId,userId,shId,isNew,oldJobName,joinTime)) | branch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L169
- ev#2 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221
- ev#3 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#4 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#5 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#7 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#8 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#9 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#10 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#11 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=139 | reason=LLM 源码切片仅保留前 24/139 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_member ← operation=memberMapper.clearTime(memberInfo.getMemberId(),memberInfo.getJoinTime(),memberInfo.getExpireTime()) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L121；branch=L120 if (memberInfo.getJoinTime() == null || memberInfo.getExpireTime() == null)
- 表 xhy_member ← operation=memberMapper.updateByPrimaryKeySelective(member) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L135；branch=L131 else !(!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...)
- 表 xhy_member ← operation=memberMapper.clearTime(memberInfo.getMemberId(),memberInfo.getJoinTime(),memberInfo.getExpireTime()) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L138；branch=L137 if (memberInfo.getJoinTime() == null || memberInfo.getExpireTime() == null)
- 表 xhy_member ← operation=memberMapper.updateByPrimaryKeySelective(member) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52；branch=L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...)
- 表 zp_company_content ← operation=companyContentMapper.insertSelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111；branch=L110 if (content == null)
- 表 zp_company_content ← operation=companyContentMapper.updateByPrimaryKeySelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114；branch=L110 else !(content == null)
- 表 xhy_company ← operation=companyMapper.updateByPrimaryKeySelective(company) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116；branch=L274 if (companyFormDto.getCompanyId() != null)
- 表 xhy_company ← operation=companyMapper.insertSelective(company) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79；branch=L287 if (exist == null)
- 表 zp_company_content ← operation=companyContentMapper.insertSelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L82；branch=L287 if (exist == null)
- 表 xhy_user ← operation=userMapper.insertSelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80；branch=L297 if (exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71；branch=L297 else !(exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599
- 表 zp_member_committee ← operation=memberCommitteeMapper.updateByExampleSelective(remove,removeExample) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116；branch=L109 if (!toRemove.isEmpty())
- 表 zp_member_committee ← operation=memberCommitteeMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L130；branch=L118 if (!toAdd.isEmpty())
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 zp_member_industry ← operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72；branch=L71 if (!adds.isEmpty())
- 表 xhy_user ← operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181；branch=L274 if (companyFormDto.getCompanyId() != null)
- 表 xhy_form_answer ← operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181；branch=L274 if (companyFormDto.getCompanyId() != null)
- 表 xhy_form_answer ← operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183；branch=L274 if (companyFormDto.getCompanyId() != null)
- 表 xhy_company ← operation=companyMapper.updateByPrimaryKeySelective(company) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L116；branch=L83 if (StrUtil.isBlank(company.getPassword()))
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348；branch=L81 if (StringUtils.isBlank(user.getPassword()))
- 表 zp_member_committee_log ← operation=memberCommitteeLogMapper.batchInsertSelectiveWithoutGeneratedKeys(logs) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332；branch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))
- 表 zp_member_industry ← operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288；branch=L117 if (company.getIndustryIds() != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 61 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminChamberAuditController sig=updateAndBranch(com.shy.common.dto.MemberFullInfoDto) file=xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L112-L119 incomingBranch=None
```java
 112:     @PostMapping("/updateUser")
 113:     @Operation(summary="修改入驻企业")
 114:     @Idempotent
 115:     public Object updateAndBranch(@OperateLogParam @RequestBody @Validated MemberFullInfoDto memberDetail) {
 116:         memberDetail.setIsSettle(true);
 117:         memberService.updateMemberInfo(memberDetail, OpEnum.SYSTEM_ADMIN.getCode());
 118:         return ResponseUtil.ok();
 119:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberServiceImpl sig=updateMemberInfo(com.shy.common.dto.MemberFullInfoDto,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L590-L593 incomingBranch=None
```java
 590:     @Override
 591:     public void updateMemberInfo(MemberFullInfoDto memberFullInfoDto, String opName) {
 592:         memberWriteService.updateMemberInfo(memberFullInfoDto, opName);
 593:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberWriteServiceImpl sig=updateMemberInfo(com.shy.common.dto.MemberFullInfoDto,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L87-L148 incomingBranch=None
```java
  87:     @Override
  88:     @Transactional(rollbackFor = Exception.class)
  89:     public void updateMemberInfo(MemberFullInfoDto memberFullInfoDto, String opName) {
  90:         UserFormDto userDto = memberFullInfoDto.getUser();
  91:         CompanyFormDto company = memberFullInfoDto.getCompany();
  92:         MemberFormDto memberInfo = memberFullInfoDto.getMember();
  93:         Integer shId = memberFullInfoDto.getShId();
  94: 
  95:         XhyMember exist = validUpdate(shId, userDto, company, memberInfo);
  96:         XhyUser primary = orchestrationHandler.getUserById(exist.getUserId());
  97: 
  98:         userDto.setShId(shId);
  99:         userDto.setUserId(primary.getId());
 100:         if (StringUtils.isNotBlank(userDto.getMobile())) {
 101:             orchestrationHandler.checkMobileWithId(shId, userDto.getMobile(), userDto.getUserId());
 102:         }
 103: 
 104:         if (exist.getMemberType() == 2) {
 105:             company.setShId(shId);
 106:             company.setCompanyId(exist.getCompanyId());
 107:             orchestrationHandler.upsertCompanyInfo(company, OpEnum.COMPANY_ADMIN.getCode());
 108:         }
 109: 
 110:         orchestrationHandler.updatePersonInfo(userDto, opName, false, true);
 111: 
 112:         if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) {
 113:             AssertUtils.error(CollUtil.isEmpty(memberInfo.getJobId()), "请选择会员等级！");
 114:             List<Integer> jobIds = memberInfo.getJobId().stream()
 115:                     .filter(e -> e != null && e > 0).sorted(Integer::compareTo).collect(Collectors.toList());
 116: 
 117:             List<Integer> oldJobIds = Stream.of(exist.getJob2(), exist.getJob3(), exist.getJobId())
 118:                     .filter(e -> e != null && e > 0).sorted(Integer::compareTo).collect(Collectors.toList());
 119: 
 120:             if (memberInfo.getJoinTime() == null || memberInfo.getExpireTime() == null) {
 121:                 memberMapper.clearTime(memberInfo.getMemberId(), memberInfo.getJoinTime(), memberInfo.getExpireTime());
 122:             }
 123:             judgeMemberNoWithMemberId(shId, memberInfo.getMemberNo(), memberInfo.getMemberId(), memberInfo.getBranchId());
 124: 
 125:             XhyMember member = new XhyMember();
 126:             BeanUtils.copyProperties(memberInfo, member);
 127:             member.setId(memberInfo.getMemberId());
 128:             member.setCustomFee(memberFullInfoDto.getFee());
 129:             member.setShId(shId);
 130:             // 等级或会员类型变化都要重算：类型变化时原等级可能已不适用，需要重新校验
 131:             if (!CollUtil.isEqualList(jobIds, oldJobIds)
 132:                     || !Objects.equals(memberInfo.getMemberType(), exist.getMemberType())) {
 133:                 memberSortService.setMemberSort(member, jobIds, exist.getJobId());
 134:             } else {
 135:                 memberMapper.updateByPrimaryKeySelective(member);
 136:             }
 137:             if (memberInfo.getJoinTime() == null || memberInfo.getExpireTime() == null) {
 138:                 memberMapper.clearTime(memberInfo.getMemberId(), memberInfo.getJoinTime(), memberInfo.getExpireTime());
 139:             }
 140:             // 会员资料编辑：按会员等级上限校验新增（bug 8295）；入会创建/异步补齐仍走不带校验的重载
 141:             orchestrationHandler.updateOrInsertMemberCommitteesWithLimit(shId, member.getId(), memberInfo.getCommittees());
 142: 
 143:             orchestrationHandler.publishMemberAddOrUpdate(member.getId(), userDto.getUserId(), shId, false,
 144:                     exist.getJobName(), memberInfo.getJoinTime());
 145:         }
 146: 
 147:         memberFormService.saveFromAnswer(shId, memberInfo);
 148:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.MemberWriteServiceImpl sig=validUpdate(java.lang.Integer,com.shy.common.dto.bizForm.UserFormDto,com.shy.common.dto.bizForm.CompanyFormDto,com.shy.common.dto.bizForm.MemberFormDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L443-L475 incomingBranch=None
```java
 443:     private XhyMember validUpdate(Integer shId, UserFormDto user, CompanyFormDto company, MemberFormDto memberInfo) {
 444:         if (memberInfo.getMemberId() == null) {
 445:             throw new ValidateException("会员id不能为空！");
 446:         }
 447: 
 448:         // 编辑会员必须按 id + 登录租户校验归属，禁止用别家 memberId 改写本租户数据
 449:         XhyMember oldMember = memberMapper.selectByPrimaryKeyWithTenant(memberInfo.getMemberId(), shId);
 450:         AssertUtils.error(oldMember == null, "未找到会员信息");
 451:         if (memberInfo.getMemberType() != null && !oldMember.getMemberType().equals(memberInfo.getMemberType())) {
 452:             throw new ValidateException("会员类型无法修改！");
 453:         }
 454: 
 455:         if (oldMember.getMemberType() == MemberTypeEnum.PERSONAL.getMemberType()) {
 456:             if (StringUtils.isBlank(user.getMobile())) {
 457:                 throw new ValidateException("请填写负责人手机号！");
 458:             }
 459:         }
 460: 
 461:         if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) {
 462:             if (company == null || StringUtils.isBlank(company.getCompanyName())) {
 463:                 throw new ValidateException("单位信息不完整！");
 464:             }
 465:             XhyCompany oldCompany = companyQueryService.findById(oldMember.getCompanyId());
 466:             if (!oldCompany.getCompanyName().equals(company.getCompanyName())) {
 467:                 XhyCompany exist = companyQueryService.getExistByCompanyNameWithId(shId, company.getCompanyName(),
 468:                         oldCompany.getId());
 469:                 if (exist != null) {
 470:                     throw new ValidateException("单位名称已存在，如果需要更换会员的单位信息，请删除此条信息后重新添加！");
 471:                 }
 472:             }
 473:         }
 474:         return oldMember;
 475:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=getUserById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L76-L79 incomingBranch=None
```java
  76:     @Override
  77:     public XhyUser getUserById(Long userId) {
  78:         return userService.getById(userId);
  79:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L71-L74 incomingBranch=L100 if (StringUtils.isNotBlank(userDto.getMobile()))
```java
  71:     @Override
  72:     public void checkMobileWithId(Integer shId, String mobile, Long userId) {
  73:         userService.checkMobileWithId(shId, mobile, userId);
  74:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L61-L64 incomingBranch=L104 if (exist.getMemberType() == 2)
```java
  61:     @Override
  62:     public void upsertCompanyInfo(CompanyFormDto company, String opCode) {
  63:         companyService.upsertCompanyInfo(company, opCode);
  64:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L66-L69 incomingBranch=None
```java
  66:     @Override
  67:     public void updatePersonInfo(UserFormDto user, String opName, boolean syncForm, boolean fromAdmin) {
  68:         userService.updatePersonInfo(user, opName, syncForm, fromAdmin);
  69:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.MemberWriteServiceImpl sig=judgeMemberNoWithMemberId(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L421-L425 incomingBranch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))
```java
 421:     @Override
 422:     public void judgeMemberNoWithMemberId(Integer shId, String memberNo, Long memberId, Integer branchId) {
 423:         // 校验实现下沉到 MemberRowWriteSupport（与占用查重同一实现，避免两边各写一份）
 424:         memberRowWriteSupport.judgeMemberNoWithMemberId(shId, memberNo, memberId, branchId);
 425:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.MemberSortServiceImpl sig=setMemberSort(com.shy.db.entity.XhyMember,java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L44-L53 incomingBranch=L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...)
```java
  44:     @Override
  45:     public void setMemberSort(XhyMember member, List<Integer> jobIds, Integer oldJob) {
  46:         fillMemberJobFields(member, jobIds);
  47: 
  48:         if (oldJob == null || !oldJob.equals(member.getJobId())) {
  49:             member.setSortOrder(calcSortOrder(member));
  50:         }
  51:         member.setUpdateTime(new Date());
  52:         memberMapper.updateByPrimaryKeySelective(member);
  53:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=updateOrInsertMemberCommitteesWithLimit(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L98-L102 incomingBranch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))
```java
  98:     @Override
  99:     public void updateOrInsertMemberCommitteesWithLimit(Integer shId, Long memberId, List<Integer> committees) {
 100:         // bug 8295：会员资料编辑入口按等级上限校验「新增」；0 表示不允许关注，存量只减不拦。
 101:         memberCommitteeService.updateMemberCommitteesWithLimit(shId, memberId, committees);
 102:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=publishMemberAddOrUpdate(java.lang.Long,java.lang.Long,java.lang.Integer,boolean,java.lang.String,java.util.Date) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L166-L170 incomingBranch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))
```java
 166:     @Override
 167:     public void publishMemberAddOrUpdate(Long memberId, Long userId, Integer shId, boolean isNew,
 168:                                          String oldJobName, Date joinTime) {
 169:         applicationContext.publishEvent(new MemberAddOrUpdateEvent(memberId, userId, shId, isNew, oldJobName, joinTime));
 170:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.MemberFormServiceImpl sig=saveFromAnswer(java.lang.Integer,com.shy.common.dto.bizForm.MemberFormDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L123-L136 incomingBranch=None
```java
 123:     @Override
 124:     public void saveFromAnswer(Integer shId, MemberFormDto memberFormDto) {
 125:         if (memberFormDto == null || memberFormDto.getFormAnswers() == null) {
 126:             return;
 127:         }
 128:         memberFormDto.getFormAnswers().forEach(FormFieldBo::resetId);
 129:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 130:         XhyFormAnswer answer = new XhyFormAnswer();
 131:         answer.setShId(shId);
 132:         answer.setRecordId(memberFormDto.getMemberId());
 133:         answer.setAnswers(memberFormDto.getFormAnswers());
 134:         answer.setFormId(formConfig.getMemberPool());
 135:         formService.saveAnswers(answer, false);
 136:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=findById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L57-L60 incomingBranch=L461 if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType())
```java
  57:     @Override
  58:     public XhyCompany findById(Long companyId) {
  59:         return findById(companyId, false);
  60:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=getExistByCompanyNameWithId(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L140-L152 incomingBranch=L466 if (!oldCompany.getCompanyName().equals(company.getCompanyName()))
```java
 140:     @Override
 141:     public XhyCompany getExistByCompanyNameWithId(Integer shId, String companyName, Long excludeCompanyId) {
 142:         if (shId == null || companyName == null) {
 143:             return null;
 144:         }
 145:         ZPExample example = new ZPExample(XhyCompany.class);
 146:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("companyName", companyName)
 147:                 .andEqualTo("deleted", 0);
 148:         if (excludeCompanyId != null) {
 149:             criteria.andNotEqualTo("id", excludeCompanyId);
 150:         }
 151:         return companyMapper.selectByExampleLimitOne(example);
 152:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L247-L250 incomingBranch=L100 if (StringUtils.isNotBlank(userDto.getMobile()))
```java
 247:     @Override
 248:     public void checkMobileWithId(Integer shId, String mobile, Long id) {
 249:         userWriteService.checkMobileWithId(shId, mobile, id);
 250:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L168-L171 incomingBranch=L104 if (exist.getMemberType() == 2)
```java
 168:     @Override
 169:     public void upsertCompanyInfo(CompanyFormDto companyFormDto, String op) {
 170:         companyWriteService.upsertCompanyInfo(companyFormDto, op);
 171:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L506-L510 incomingBranch=None
```java
 506:     @Override
 507:     @Transactional(rollbackFor = Exception.class)
 508:     public XhyUser updatePersonInfo(UserFormDto user, String op, boolean checkName, boolean authStatus) {
 509:         return userWriteService.updatePersonInfo(user, op, checkName, authStatus);
 510:     }
```

### [20] role=component depth=4 class=com.shy.db.service.impl.MemberRowWriteSupport sig=judgeMemberNoWithMemberId(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L64-L75 incomingBranch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))
```java
  64:     /**
  65:      * 会员编号占用校验：编号为空直接放过，已被占用则抛业务异常
  66:      * （搬自 MemberWriteServiceImpl#judgeMemberNoWithMemberId）
  67:      */
  68:     public void judgeMemberNoWithMemberId(Integer shId, String memberNo, Long memberId, Integer branchId) {
  69:         if (StringUtils.isBlank(memberNo)) {
  70:             return;
  71:         }
  72:         if (existsMemberNo(shId, branchId, memberNo, memberId)) {
  73:             throw new ValidateException("会员编号:{}已存在！", memberNo);
  74:         }
  75:     }
```

### [21] role=service depth=4 class=com.shy.db.service.impl.MemberSortServiceImpl sig=fillMemberJobFields(com.shy.db.entity.XhyMember,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L55-L63 incomingBranch=L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...)
```java
  55:     @Override
  56:     public void fillMemberJobFields(XhyMember member, List<Integer> jobIds) {
  57:         if (jobIds.isEmpty()) {
  58:             throw new ValidateException("未设置会员等级！");
  59:         }
  60:         Map<Integer, String> branchMap = memberBranchQueryService.getBranchMap(member.getShId(), false);
  61:         List<TKJob> jobList = memberJobQueryService.findByIds(jobIds);
  62:         setMemberJob(member, jobList, branchMap);
  63:     }
```

### [22] role=service depth=4 class=com.shy.db.service.impl.MemberSortServiceImpl sig=calcSortOrder(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L80-L91 incomingBranch=L48 if (oldJob == null || !oldJob.equals(member.getJobId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.MemberCommitteeServiceImpl sig=updateMemberCommitteesWithLimit(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L139-L153 incomingBranch=L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```
