# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::7542cc2ef26bcaac`
- routeId: `7542cc2ef26bcaac`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/questionnaire/questionnaireCommit`
- resolvedPath: `/mina/wx/questionnaire/questionnaireCommit`
- controller: `WxQuestionnaireController`
- handlerSignature: `com.shy.wx.controller.WxQuestionnaireController#questionnaireCommit(com.shy.db.entity.ZpQuestionnaireCommitRecord,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxQuestionnaireController.java`
- handlerSummary: 提交问卷
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| record | body | com.shy.db.entity.ZpQuestionnaireCommitRecord | True |  |  |
| wx_user_openid | queryOrForm | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 401 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（21 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L79-L81`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2285`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2289`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2296`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_global_score_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_point, xhy_point_relation, xhy_point_rule_new, xhy_questionnaire_user, xhy_user, xhy_user_attend, zp_chamber_branch, zp_expert_info, zp_job, zp_login, zp_questionnaire, zp_questionnaire_commit_record
- tablesWritten: xhy_form_answer, xhy_point, xhy_user_attend, zp_questionnaire_commit_record

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L96 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByPrimaryKey(record.getQuestionnaireId()) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2282 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=zp_questionnaire_commit_record | operation=commitRecordMapper.selectByPrimaryKeyWithTenant(record.getId(),questionnaire.getShId()) | branch=L2307 if (record.getId() != null) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2309 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=zp_questionnaire_commit_record | operation=commitRecordMapper.insertSelective(record) | branch=L2341 if (record.getId() == null) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2347 | via=InsertSelectiveMapper.insertSelective
- #5 | kind=write | sqlOp=DML | table=zp_questionnaire_commit_record | operation=commitRecordMapper.updateByPrimaryKeySelective(record) | branch=L2341 else !(record.getId() == null) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2352 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #6 | kind=read | sqlOp=SELECT | table=zp_questionnaire_commit_record | operation=commitRecordMapper.selectByExampleLimitOne(example) | branch=L2322 if (isCoverEnabled(questionnaire) && userId != null && userId > 0) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1673 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L2292 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L2292 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #9 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=xhy_questionnaire_user | operation=questionnaireUserMapper.selectByExample(example) | branch=L1035 if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType()) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2276 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L2316 if (userId != null && userId > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #13 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L2292 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #17 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #18 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #19 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #20 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #21 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #22 | kind=write | sqlOp=DML | table=xhy_user_attend | operation=userAttendMapper.updateByPrimaryKeySelective(existing) | branch=L163 if (existing != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #23 | kind=write | sqlOp=DML | table=xhy_user_attend | operation=userAttendMapper.insertSelective(attend) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L183 | via=InsertSelectiveMapper.insertSelective
- #24 | kind=read | sqlOp=SELECT | table=xhy_point | operation=pointMapper.selectCountByExample(example) | branch=L104 if (companyMemberId != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L111 | via=SelectCountByExampleMapper.selectCountByExample
- #25 | kind=read | sqlOp=SELECT | table=xhy_point_rule_new | operation=pointRuleMapper.selectByPrimaryKey(id) | branch=L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L237 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #26 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.selectByExampleLimitOne(example) | branch=L161 if (mergeIfExisting) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L137 | via=dao-method-heuristic
- #27 | kind=read | sqlOp=SELECT | table=xhy_member | operation=xhyMemberMapper.selectByPrimaryKey(memberId) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L65 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #28 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L35 if (!pointEnum.isDefault()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #29 | kind=read | sqlOp=SELECT | table=xhy_global_score_config | operation=scoreConfigMapper.selectByPrimaryKey(shId) | branch=L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L347 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #30 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L51 if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #31 | kind=write | sqlOp=DML | table=xhy_point | operation=pointMapper.insertSelective(record) | branch=L104 if (score != 0) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106 | via=InsertSelectiveMapper.insertSelective
- #32 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #33 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType()) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90 | via=dao-method-heuristic
- #34 | kind=read | sqlOp=SELECT | table=xhy_point_rule_new | operation=pointRuleMapper.selectByPrimaryKey(record.getRuleId()) | branch=L161 if (record.getRuleId() != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L162 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #35 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #36 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByExample(example) | branch=L296 if (companyIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281 | via=SelectByExampleMapper.selectByExample
- #37 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #38 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2283 if (questionnaire == null) | snippet=new ValidateException("问卷不存在!") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2285
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2287 if ((questionnaire.getEndTime() != null && new Date().after(questionnaire.getEndTime())) || questionnair...) | snippet=new ValidateException("该问卷已过期") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2289
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2291 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) | snippet=AssertUtils.error(memberId == 0,"无提交权限") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2296
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3) | snippet=AssertUtils.error(userId == 0,"请先登录！") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2299
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3) | snippet=AssertUtils.error(user == null || StringUtils.isBlank(user.getUsername()),"请先完善基本信息！") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2301
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2307 if (record.getId() != null) | snippet=AssertUtils.error(existRecord == null || !Objects.equals(existRecord.getQuestionnaireId(),questionnaire.getId()),"未找到提交记录！") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2310
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2307 if (record.getId() != null) | snippet=AssertUtils.error(!isAllowModify(questionnaire),"该问卷不允许修改已提交记录") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2312
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2316 if (userId != null && userId > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2318
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2325 if (exist != null) | snippet=AssertUtils.error(!isAllowModify(questionnaire),"该问卷不允许修改已提交记录") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2327
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1037 if (CollUtil.isNotEmpty(questionnaireUsers)) | snippet=AssertUtils.error(CollUtil.isEmpty(list),"您没有权限提交，请联系秘书处！") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1039
- #11 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L109 if (!ignoreException) | snippet=new ValidateException("添加积分失败") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L161 if (record.getRuleId() != null) | snippet=AssertUtils.error(rule == null || !Objects.equals(rule.getShId(),record.getShId()),"规则不存在") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L161 if (record.getRuleId() != null) | snippet=AssertUtils.error(ruleTypeEnum == null,"规则不存在") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L166
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L289 if (member == null) | snippet=new ValidateException("参数错误！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L68
- tx#3 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L74
- tx#4 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L75
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserPointServiceImpl | method=addPoint(com.shy.db.entity.XhyPoint,boolean) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L91
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserPointServiceImpl | method=addPointWithScoreConfig(com.shy.db.entity.XhyPoint,boolean,com.shy.db.entity.XhyGlobalScoreConfig) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L97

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
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=101 | reason=LLM 源码切片仅保留前 24/101 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_questionnaire_commit_record ← operation=commitRecordMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2347；branch=L2341 if (record.getId() == null)
- 表 zp_questionnaire_commit_record ← operation=commitRecordMapper.updateByPrimaryKeySelective(record) callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2352；branch=L2341 else !(record.getId() == null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_user_attend ← operation=userAttendMapper.updateByPrimaryKeySelective(existing) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168；branch=L163 if (existing != null)
- 表 xhy_user_attend ← operation=userAttendMapper.insertSelective(attend) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L183；branch=L988 if (typeEnum != null)
- 表 xhy_point ← operation=pointMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106；branch=L104 if (score != 0)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 32 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 401, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxQuestionnaireController sig=questionnaireCommit(com.shy.db.entity.ZpQuestionnaireCommitRecord,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/controller/WxQuestionnaireController.java#L114-L124 incomingBranch=None
```java
 114:     @PostMapping("questionnaireCommit")
 115:     @Operation(summary = "提交问卷")
 116:     @Idempotent(uniqSufIdx = {1})
 117:     public Object questionnaireCommit(@RequestBody @Validated ZpQuestionnaireCommitRecord record, @RequestParam("wx_user_openid") String openId) {
 118:         ZpLogin login = loginService.getByOpenId(record.getShId(), openId);
 119:         if (login == null) {
 120:             return ResponseUtil.unauthorized();
 121:         }
 122:         questionnaireService.questionnaireCommit(record, login.getUserId(), login.getWxOpenId(), login.getMemberId());
 123:         return ResponseUtil.ok();
 124:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.LoginServiceImpl sig=getByOpenId(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L89-L97 incomingBranch=None
```java
  89:     @Override
  90:     public ZpLogin getByOpenId(Integer shId, String openid) {
  91:         ZPExample example = new ZPExample(ZpLogin.class);
  92:         Example.Criteria criteria = example.or().andEqualTo("wxOpenId", openid).andEqualTo("deleted", 0);
  93:         if (shId != null) {
  94:             criteria.andEqualTo("shId", shId);
  95:         }
  96:         return loginMapper.selectByExampleLimitOne(example);
  97:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=questionnaireCommit(com.shy.db.entity.ZpQuestionnaireCommitRecord,java.lang.Long,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2279-L2366 incomingBranch=None
```java
2279:     @Override
2280:     @TaskExecute(taskType = SystemMessageTypeEnum.QUESTIONNAIRE)
2281:     public void questionnaireCommit(ZpQuestionnaireCommitRecord record, Long userId, String wxOpenId, Long memberId) {
2282:         TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(record.getQuestionnaireId());
2283:         if (questionnaire == null) {
2284:             // 问卷不存在
2285:             throw new ValidateException("问卷不存在!");
2286:         }
2287:         if ((questionnaire.getEndTime() != null && new Date().after(questionnaire.getEndTime()))
2288:                 || questionnaire.getPublishStatus() == 0) {
2289:             throw new ValidateException("该问卷已过期");
2290:         }
2291:         if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) {
2292:             if (memberId == 0) {
2293:                 List<XhyMember> memberList = memberUserService.getMemberInfoByUserId(userId, null);
2294:                 memberId = memberList.isEmpty() ? 0 : memberList.get(0).getId();
2295:             }
2296:             AssertUtils.error(memberId == 0, "无提交权限");
2297:         }
2298:         if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3) {
2299:             AssertUtils.error(userId == 0, "请先登录！");
2300:             XhyUser user = userService.getById(userId);
2301:             AssertUtils.error(user == null || StringUtils.isBlank(user.getUsername()), "请先完善基本信息！");
2302:         }
2303: 
2304:         //校验指定人员
2305:         checkCommitUser(userId, questionnaire);
2306: 
2307:         if (record.getId() != null) {
2308:             // 编辑提交记录时按 id + shId 校验归属，避免把本租户问卷答案写到其他租户记录上
2309:             ZpQuestionnaireCommitRecord existRecord = commitRecordMapper.selectByPrimaryKeyWithTenant(record.getId(), questionnaire.getShId());
2310:             AssertUtils.error(existRecord == null || !Objects.equals(existRecord.getQuestionnaireId(), questionnaire.getId()),
2311:                     "未找到提交记录！");
2312:             AssertUtils.error(!isAllowModify(questionnaire), "该问卷不允许修改已提交记录");
2313:         }
2314: 
2315:         //字段唯一性校验
2316:         if(userId != null && userId > 0){
2317:             boolean pass = formService.checkUniqueField(questionnaire.getShId(), questionnaire.getFormId(), record.getUserId(), record.getAnswers(), null);
2318:             AssertUtils.error(!pass, "您已提交，请勿重复提交");
2319:         }
2320: 
2321:         boolean coverResubmit = false;
2322:         if (isCoverEnabled(questionnaire) && userId != null && userId > 0) {
2323:             // 提交前 覆盖之前的问卷或信息收集的提交记录
2324:             ZpQuestionnaireCommitRecord exist = getRecordByUserId(record.getShId(), userId, record.getQuestionnaireId());
2325:             if (exist != null) {
2326:                 // 只允许提交一次 + 不允许修改：已提交后禁止覆盖
2327:                 AssertUtils.error(!isAllowModify(questionnaire), "该问卷不允许修改已提交记录");
2328:                 record.setId(exist.getId());
2329:                 coverResubmit = true;
2330:             }
2331:         }
2332: 
2333: 
2334:         record.setUserId(userId);
2335:         // 提交体里的 timeUsed 来自前端本次打开的计时，后续可能被覆盖/置空，先取出再处理
2336:         Integer frontendTimeUsed = record.getTimeUsed();
2337:         boolean trackFillTime = shouldTrackFillTime(questionnaire);
2338:         // 每次提交（首次/再次/cover 覆盖）都写本次用时；未传或非法时 sanitize 为 null，selective 不会抹掉旧值
2339:         Integer thisTimeUsed = trackFillTime ? sanitizeTimeUsed(frontendTimeUsed) : null;
2340:         transactionTemplate.execute(t -> {
2341:             if (record.getId() == null) {
2342:                 record.setId(SequenceUtils.getLongSequence());
2343:                 record.setCreateTime(new Date());
2344:                 record.setUpdateTime(new Date());
2345:                 record.setOpenId(wxOpenId);
2346:                 record.setTimeUsed(thisTimeUsed);
2347:                 commitRecordMapper.insertSelective(record);
2348:             } else {
2349:                 record.setCreateTime(new Date());
2350:                 record.setUpdateTime(new Date());
2351:                 record.setTimeUsed(thisTimeUsed);
2352:                 commitRecordMapper.updateByPrimaryKeySelective(record);
2353:             }
2354: 
2355:             XhyFormAnswer answer = new XhyFormAnswer();
2356:             answer.setRecordId(record.getId());
2357:             answer.setUserId(record.getUserId());
2358:             answer.setShId(record.getShId());
2359:             answer.setFormId(questionnaire.getFormId());
2360:             answer.setAnswers(record.getAnswers());
2361:             formService.saveAnswers(answer, false);
2362:             return null;
2363:         });
2364: 
2365:         addAttendAndPoint(userId, memberId, questionnaire, record.getShId(), coverResubmit);
2366:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1007-L1011 incomingBranch=L2292 if (memberId == 0)
```java
1007:     @Override
1008:     public List<XhyMember> getMemberInfoByUserId(Long userId, Integer memberType) {
1009:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
1010:         return memberUserQueryService.getMemberInfoByUserId(userId, memberType);
1011:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3)
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=checkCommitUser(java.lang.Long,com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1033-L1042 incomingBranch=None
```java
1033:     private void checkCommitUser(Long userId, TkQuestionnaire questionnaire) {
1034:         //数据上报校验
1035:         if(questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType()){
1036:             List<XhyQuestionnaireUser> questionnaireUsers = getQuestionnaireUsers(questionnaire.getShId(), questionnaire.getId(), null);
1037:             if(CollUtil.isNotEmpty(questionnaireUsers)) {
1038:                 List<XhyQuestionnaireUser> list = questionnaireUsers.stream().filter(e -> Objects.equals(e.getUserId(), userId)).collect(Collectors.toList());
1039:                 AssertUtils.error(CollUtil.isEmpty(list), "您没有权限提交，请联系秘书处！");
1040:             }
1041:         }
1042:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=isAllowModify(com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L393-L399 incomingBranch=L2307 if (record.getId() != null)
```java
 393:     /**
 394:      * 是否允许修改/删除已提交记录。
 395:      * 与「只允许提交一次」（cover）互不排斥；空值按允许处理，兼容历史数据。
 396:      */
 397:     private boolean isAllowModify(TkQuestionnaire questionnaire) {
 398:         return !Boolean.FALSE.equals(questionnaire.getAllowModify());
 399:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445 incomingBranch=L2316 if (userId != null && userId > 0)
```java
4411:     @Override
4412:     public Boolean checkUniqueField(Integer shId, Long formId, Long userId, List<FormFieldBo> answers, Long recordId) {
4413:         boolean pass = true;
4414:         List<XhyFormField> fields = getCheckUniqueFields(shId, formId);
4415:         if(CollUtil.isEmpty(fields)){
4416:             return true;
4417:         }
4418:         Map<Long, XhyFormField> fieldIdMap = fields.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
4419:         List<SearchFieldVo> conditions = answers.stream().filter(e -> fieldIdMap.containsKey(e.getId())).map(e -> {
4420:             SearchFieldVo fieldVo = new SearchFieldVo();
4421:             XhyFormField field = fieldIdMap.get(e.getId());
4422:             fieldVo.setSelect(FormFieldTypeEnum.hasOption(field.getParamType()));
4423:             fieldVo.setFieldName(field.getFieldName());
4424:             fieldVo.setFieldId(e.getId());
4425:             if(CollUtil.isNotEmpty(e.getAnswerItems())){
4426:                 if(e.getAnswerItems().get(0).getBizValue() != null){
4427:                     fieldVo.setOptionId(e.getAnswerItems().get(0).getBizValue());
4428:                 }
4429:                 if(e.getAnswerItems().get(0).getAnswer() != null){
4430:                     fieldVo.setKeyword(e.getAnswerItems().get(0).getAnswer());
4431:                 }
4432:             }
4433:             fieldVo.setCanVague(false);
4434:             return fieldVo;
4435:         }).collect(Collectors.toList());
4436:         if(CollUtil.isNotEmpty(conditions)){
4437:             List<XhyFormAnswer> formAnswers = getByConditions(shId, formId, userId, conditions, Lists.newArrayList("id, record_id"));
4438:             if(recordId != null){
4439:                 //如果是编辑表单，则需要将当前记录过滤掉在做比较
4440:                 formAnswers = formAnswers.stream().filter(e -> !Objects.equals(e.getRecordId(), recordId)).collect(Collectors.toList());
4441:             }
4442:             pass = CollUtil.isEmpty(formAnswers);
4443:         }
4444:         return pass;
4445:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=isCoverEnabled(com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L383-L391 incomingBranch=None
```java
 383:     /**
 384:      * 是否启用只允许提交一次（cover），提交/导入时兜底校验，兼容历史脏数据。
 385:      */
 386:     private boolean isCoverEnabled(TkQuestionnaire questionnaire) {
 387:         if (!Boolean.TRUE.equals(questionnaire.getCover())) {
 388:             return false;
 389:         }
 390:         return questionnaire.getPartakeRole() == null || questionnaire.getPartakeRole() != 0;
 391:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1669-L1674 incomingBranch=L2322 if (isCoverEnabled(questionnaire) && userId != null && userId > 0)
```java
1669:     public ZpQuestionnaireCommitRecord getRecordByUserId(Integer shId, Long userId, Integer questionnaireId) {
1670:         ZPExample example = new ZPExample(ZpQuestionnaireCommitRecord.class);
1671:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
1672:                 .andEqualTo("userId", userId).andEqualTo("questionnaireId", questionnaireId);
1673:         return commitRecordMapper.selectByExampleLimitOne(example);
1674:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=shouldTrackFillTime(com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L808-L810 incomingBranch=None
```java
 808:     private boolean shouldTrackFillTime(TkQuestionnaire questionnaire) {
 809:         return Objects.equals(questionnaire.getType(), QuestionnaireTypeEnum.QUESTIONNAIRE.getType());
 810:     }
```

### [12] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=sanitizeTimeUsed(java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L798-L806 incomingBranch=None
```java
 798:     /**
 799:      * 校验前端传入的答题用时：负数或超过 30 天视为无效
 800:      */
 801:     private Integer sanitizeTimeUsed(Integer timeUsed) {
 802:         if (timeUsed == null || timeUsed < 0 || timeUsed > 30 * 24 * 3600) {
 803:             return null;
 804:         }
 805:         return timeUsed;
 806:     }
```

### [13] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L2341 if (record.getId() == null)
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

### [14] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=addAttendAndPoint(java.lang.Long,java.lang.Long,com.shy.db.entity.TkQuestionnaire,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L980-L997 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132 incomingBranch=L2292 if (memberId == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L2298 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3)
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [18] role=service depth=3 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getQuestionnaireUsers(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2267-L2277 incomingBranch=L1035 if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getCheckUniqueFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L238-L243 incomingBranch=L2316 if (userId != null && userId > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getByConditions(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4344-L4352 incomingBranch=L4436 if (CollUtil.isNotEmpty(conditions))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L2341 if (record.getId() == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=fillAnswerFields(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3266-L3285 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
