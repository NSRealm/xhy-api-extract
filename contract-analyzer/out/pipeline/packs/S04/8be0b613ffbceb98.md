# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::8be0b613ffbceb98`
- routeId: `8be0b613ffbceb98`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/questionnaire/importAnswer`
- resolvedPath: `/mms/questionnaire/importAnswer`
- controller: `MmsQuestionnaireController`
- handlerSignature: `com.shy.mms.controller.MmsQuestionnaireController#importAnswer(org.springframework.web.multipart.MultipartFile,java.lang.Long,java.lang.Long,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsQuestionnaireController.java`
- handlerSummary: 导入答案
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| file | multipart | org.springframework.web.multipart.MultipartFile | True |  |  |
| userId | queryOrForm | java.lang.Long | True |  |  |
| memberId | queryOrForm | java.lang.Long | False | 0 |  |
| questionnaireId | queryOrForm | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（12 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L920`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L926`、`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L929`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_global_score_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_point, xhy_point_relation, xhy_point_rule_new, xhy_questionnaire_user, xhy_user, xhy_user_attend, zp_chamber_branch, zp_expert_info, zp_job, zp_login, zp_questionnaire, zp_questionnaire_commit_record
- tablesWritten: xhy_form_answer, xhy_point, xhy_user_attend, zp_questionnaire_commit_record

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByPrimaryKey(questionnaireId) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L923 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=zp_questionnaire_commit_record | operation=commitRecordMapper.batchInsertSelectiveWithoutGeneratedKeys(recordList) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L971 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=zp_questionnaire_commit_record | operation=commitRecordMapper.selectByExampleLimitOne(example) | branch=L945 if (userId != null && userId > 0) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1673 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=zp_questionnaire_commit_record | operation=commitRecordMapper.batchUpdateSelective(records) | branch=L1638 if (!records.isEmpty()) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1644 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_questionnaire_user | operation=questionnaireUserMapper.selectByExample(example) | branch=L1035 if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType()) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2276 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=zp_questionnaire_commit_record | operation=commitRecordMapper.selectByExample(example) | branch=L943 if (isCoverEnabled(questionnaire)) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1666 | via=SelectByExampleMapper.selectByExample
- #7 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(answerList) | branch=L1638 if (!records.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1476 | via=dao-method-heuristic
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1638 if (!records.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #12 | kind=write | sqlOp=DML | table=xhy_user_attend | operation=userAttendMapper.updateByPrimaryKeySelective(existing) | branch=L163 if (existing != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #13 | kind=write | sqlOp=DML | table=xhy_user_attend | operation=userAttendMapper.insertSelective(attend) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L183 | via=InsertSelectiveMapper.insertSelective
- #14 | kind=read | sqlOp=SELECT | table=xhy_point | operation=pointMapper.selectCountByExample(example) | branch=L104 if (companyMemberId != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L111 | via=SelectCountByExampleMapper.selectCountByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L1638 if (!records.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_point_rule_new | operation=pointRuleMapper.selectByPrimaryKey(id) | branch=L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L237 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.selectByExampleLimitOne(example) | branch=L161 if (mergeIfExisting) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L137 | via=dao-method-heuristic
- #18 | kind=read | sqlOp=SELECT | table=xhy_member | operation=xhyMemberMapper.selectByPrimaryKey(memberId) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L65 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #19 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L35 if (!pointEnum.isDefault()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #20 | kind=read | sqlOp=SELECT | table=xhy_global_score_config | operation=scoreConfigMapper.selectByPrimaryKey(shId) | branch=L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L347 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L49 if (member == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #22 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L51 if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #23 | kind=write | sqlOp=DML | table=xhy_point | operation=pointMapper.insertSelective(record) | branch=L104 if (score != 0) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106 | via=InsertSelectiveMapper.insertSelective
- #24 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1275 if (CommonUtil.collectionIsNotNull(answerList)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #26 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L97 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #27 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L97 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #28 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType()) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90 | via=dao-method-heuristic
- #29 | kind=read | sqlOp=SELECT | table=xhy_point_rule_new | operation=pointRuleMapper.selectByPrimaryKey(record.getRuleId()) | branch=L161 if (record.getRuleId() != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L162 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #30 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L97 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #31 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #32 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByExample(example) | branch=L296 if (companyIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281 | via=SelectByExampleMapper.selectByExample
- #33 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #34 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L988 if (typeEnum != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L919 if (!redisUtil.tryLock(lockKey,10 * 60 * 1000)) | snippet=new ValidateException("系统处理中，请勿重复提交！") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L920
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L924 if (questionnaire == null) | snippet=new ValidateException("未找到记录!") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L926
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L928 if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) | snippet=AssertUtils.error(memberId == 0,"无提交权限") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L929
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L935 if ((questionnaire.getEndTime() != null && new Date().after(questionnaire.getEndTime())) || !isAdminOpt ...) | snippet=new ValidateException("表单已过期，无法提交") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L937
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L940 if (formAnswers.isEmpty()) | snippet=new BizException("未检测到数据") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L941
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L947 if (exist != null) | snippet=AssertUtils.error(!isAllowModify(questionnaire),"该问卷不允许修改已提交记录") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L948
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L957
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1037 if (CollUtil.isNotEmpty(questionnaireUsers)) | snippet=AssertUtils.error(CollUtil.isEmpty(list),"您没有权限提交，请联系秘书处！") | ev=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1039
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #10 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L109 if (!ignoreException) | snippet=new ValidateException("添加积分失败") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L161 if (record.getRuleId() != null) | snippet=AssertUtils.error(rule == null || !Objects.equals(rule.getShId(),record.getShId()),"规则不存在") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L161 if (record.getRuleId() != null) | snippet=AssertUtils.error(ruleTypeEnum == null,"规则不存在") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L166
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L289 if (member == null) | snippet=new ValidateException("参数错误！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.QuestionnaireServiceImpl | method=importAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,org.springframework.web.multipart.MultipartFile,boolean) | evidence=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L916
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L68
- tx#3 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L74
- tx#4 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L75
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserPointServiceImpl | method=addPoint(com.shy.db.entity.XhyPoint,boolean) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L91
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserPointServiceImpl | method=addPointWithScoreConfig(com.shy.db.entity.XhyPoint,boolean,com.shy.db.entity.XhyGlobalScoreConfig) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L97

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=tryLock | snippet=redisUtil.tryLock(lockKey,10 * 60 * 1000) | evidence=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L919
- ev#2 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(lockKey) | evidence=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L976
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#10 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#11 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#12 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#13 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#14 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#15 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#16 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#17 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#18 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=87 | reason=LLM 源码切片仅保留前 24/87 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_questionnaire_commit_record ← operation=commitRecordMapper.batchInsertSelectiveWithoutGeneratedKeys(recordList) callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L971
- 表 zp_questionnaire_commit_record ← operation=commitRecordMapper.batchUpdateSelective(records) callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1644；branch=L1638 if (!records.isEmpty())
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(answerList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1476；branch=L1638 if (!records.isEmpty())
- 表 xhy_user_attend ← operation=userAttendMapper.updateByPrimaryKeySelective(existing) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L168；branch=L163 if (existing != null)
- 表 xhy_user_attend ← operation=userAttendMapper.insertSelective(attend) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L183；branch=L988 if (typeEnum != null)
- 表 xhy_point ← operation=pointMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106；branch=L104 if (score != 0)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 31 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsQuestionnaireController sig=importAnswer(org.springframework.web.multipart.MultipartFile,java.lang.Long,java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/mms/controller/MmsQuestionnaireController.java#L90-L96 incomingBranch=None
```java
  90:     @PostMapping("importAnswer")
  91:     @Operation(summary="导入答案")
  92:     public Object importAnswer(@RequestPart MultipartFile file, @RequestParam Long userId, @RequestParam(defaultValue = "0") Long memberId,
  93:                                @RequestParam Integer questionnaireId) throws IOException {
  94:         questionnaireService.importAnswer(questionnaireId, userId, memberId, file, false);
  95:         return ResponseUtil.ok();
  96:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=importAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,org.springframework.web.multipart.MultipartFile,boolean) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L915-L978 incomingBranch=None
```java
 915:     @Override
 916:     @Transactional(rollbackFor = Exception.class)
 917:     public void importAnswer(Integer questionnaireId, Long userId, Long memberId, MultipartFile file, boolean isAdminOpt) throws IOException {
 918:         String lockKey = Constants.FILE_IMPORT_LOCK + userId;
 919:         if (!redisUtil.tryLock(lockKey, 10 * 60 * 1000)) {
 920:             throw new ValidateException("系统处理中，请勿重复提交！");
 921:         }
 922:         try {
 923:             TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(questionnaireId);
 924:             if (questionnaire == null) {
 925:                 // 问卷不存在
 926:                 throw new ValidateException("未找到记录!");
 927:             }
 928:             if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) {
 929:                 AssertUtils.error(memberId == 0, "无提交权限");
 930:             }
 931: 
 932:             //校验指定人员
 933:             checkCommitUser(userId, questionnaire);
 934: 
 935:             if ((questionnaire.getEndTime() != null && new Date().after(questionnaire.getEndTime()))
 936:                     || !isAdminOpt && questionnaire.getPublishStatus() == 0) {
 937:                 throw new ValidateException("表单已过期，无法提交");
 938:             }
 939:             List<XhyFormAnswer> formAnswers = formService.importAnswerByFile(questionnaire.getShId(), questionnaire.getFormId(), file.getInputStream(), userId);
 940:             if (formAnswers.isEmpty()) {
 941:                 throw new BizException("未检测到数据");
 942:             }
 943:             if (isCoverEnabled(questionnaire)) {
 944:                 // 只允许提交一次 + 不允许修改：已提交后禁止覆盖（与普通提交一致）
 945:                 if (userId != null && userId > 0) {
 946:                     ZpQuestionnaireCommitRecord exist = getRecordByUserId(questionnaire.getShId(), userId, questionnaire.getId());
 947:                     if (exist != null) {
 948:                         AssertUtils.error(!isAllowModify(questionnaire), "该问卷不允许修改已提交记录");
 949:                     }
 950:                 }
 951:                 deleteRecordsAndAnswers(userId, questionnaire);
 952:             }
 953:             //字段唯一性校验
 954:             formAnswers.forEach(e -> {
 955:                 boolean pass = formService.checkUniqueField(questionnaire.getShId(), questionnaire.getFormId(),
 956:                         userId, e.getAnswers(), null);
 957:                 AssertUtils.error(!pass, "您已提交，请勿重复提交");
 958:             });
 959: 
 960:             List<ZpQuestionnaireCommitRecord> recordList = formAnswers.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId))
 961:                     .keySet().stream().map(e -> {
 962:                         ZpQuestionnaireCommitRecord record = new ZpQuestionnaireCommitRecord();
 963:                         record.setId(e);
 964:                         record.setShId(questionnaire.getShId());
 965:                         record.setQuestionnaireId(questionnaireId);
 966:                         record.setCreateTime(new Date());
 967:                         record.setUpdateTime(new Date());
 968:                         record.setUserId(userId);
 969:                         return record;
 970:                     }).collect(Collectors.toList());
 971:             commitRecordMapper.batchInsertSelectiveWithoutGeneratedKeys(recordList);
 972: 
 973:             addAttendAndPoint(userId, memberId, questionnaire, questionnaire.getShId(),
 974:                     isCoverEnabled(questionnaire));
 975:         }finally {
 976:             redisUtil.del(lockKey);
 977:         }
 978:     }
```

### [3] role=other depth=2 class=com.shy.common.util.RedisUtil sig=tryLock(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643 incomingBranch=None
```java
 628:     /**
 629:      * 将键值对设定一个指定的时间timeout.
 630:      *
 631:      * @param key
 632:      * @param timeout 键值对缓存的时间，单位是毫秒
 633:      * @return 设置成功返回true，否则返回false
 634:      */
 635:     public boolean tryLock(String key, long timeout) {
 636:         try {
 637:             return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, 1, timeout, TimeUnit.MILLISECONDS));
 638:         }catch (Exception e){
 639:             return false;
 640:         }finally {
 641:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 642:         }
 643:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=checkCommitUser(java.lang.Long,com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1033-L1042 incomingBranch=None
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

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=importAnswerByFile(java.lang.Integer,java.lang.Long,java.io.InputStream,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2550-L2557 incomingBranch=None
```java
2550:     @Override
2551:     public List<XhyFormAnswer> importAnswerByFile(Integer shId, Long formId, InputStream fileInputStream, Long userId) {
2552:         List<XhyFormAnswer> answers = new ArrayList<>();
2553:         EasyExcel.read(fileInputStream,
2554:                         new FormAnswerImportListener(shId, formId, this, answers)).headRowNumber(1)
2555:                 .doReadAll();
2556:         return answers;
2557:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=isCoverEnabled(com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L383-L391 incomingBranch=None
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

### [7] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1669-L1674 incomingBranch=L945 if (userId != null && userId > 0)
```java
1669:     public ZpQuestionnaireCommitRecord getRecordByUserId(Integer shId, Long userId, Integer questionnaireId) {
1670:         ZPExample example = new ZPExample(ZpQuestionnaireCommitRecord.class);
1671:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
1672:                 .andEqualTo("userId", userId).andEqualTo("questionnaireId", questionnaireId);
1673:         return commitRecordMapper.selectByExampleLimitOne(example);
1674:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=isAllowModify(com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L393-L399 incomingBranch=L947 if (exist != null)
```java
 393:     /**
 394:      * 是否允许修改/删除已提交记录。
 395:      * 与「只允许提交一次」（cover）互不排斥；空值按允许处理，兼容历史数据。
 396:      */
 397:     private boolean isAllowModify(TkQuestionnaire questionnaire) {
 398:         return !Boolean.FALSE.equals(questionnaire.getAllowModify());
 399:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=deleteRecordsAndAnswers(java.lang.Long,com.shy.db.entity.TkQuestionnaire) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1626-L1652 incomingBranch=L943 if (isCoverEnabled(questionnaire))
```java
1626:     /**
1627:      * 根据商会id，用户id 和问卷id 问卷类型删除提交记录
1628:      *
1629:      * @param userId          用户id
1630:      */
1631:     public void deleteRecordsAndAnswers(Long userId, TkQuestionnaire questionnaire) {
1632:         try {
1633:             // 不是问卷调查或者信息收集则返回
1634:             if (questionnaire.getType() != QuestionnaireTypeEnum.QUESTIONNAIRE.getType() && questionnaire.getType() != QuestionnaireTypeEnum.INFO_COLLECT.getType()) {
1635:                 return;
1636:             }
1637:             List<ZpQuestionnaireCommitRecord> records = getRecords(questionnaire.getShId(), userId, questionnaire.getId());
1638:             if (!records.isEmpty()) {
1639:                 // 有提交记录
1640:                 records.forEach(e -> {
1641:                     e.setDeleted(true);
1642:                     e.setUpdateTime(new Date());
1643:                 });
1644:                 commitRecordMapper.batchUpdateSelective(records);
1645:                 //删除表单答案.
1646:                 List<Long> recordIds = records.stream().map(ZpQuestionnaireCommitRecord::getId).collect(Collectors.toList());
1647:                 formService.deleteAnswerByRecordIds(questionnaire.getShId(), questionnaire.getFormId(), recordIds);
1648:             }
1649:         } catch (Exception e) {
1650:             logger.error("信息覆盖删除出错!{}", e.getMessage());
1651:         }
1652:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445 incomingBranch=None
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

### [11] role=service depth=2 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=addAttendAndPoint(java.lang.Long,java.lang.Long,com.shy.db.entity.TkQuestionnaire,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L980-L997 incomingBranch=None
```java
 980:     /**
 981:      * 提交问卷/导入成功后：同步「我的参与」与积分。
 982:      *
 983:      * @param mergeIfExistingParticipation true 表示覆盖再次提交或导入覆盖等场景，应在已有参与记录时更新而非再插一条（由 {@link com.shy.db.spi.attend.UserAttendWriteSpi#upsertParticipationAttend} 内判断新增/更新）
 984:      */
 985:     private void addAttendAndPoint(Long userId, Long memberId, TkQuestionnaire questionnaire, Integer shId,
 986:                                    boolean mergeIfExistingParticipation) {
 987:         QuestionnaireTypeEnum typeEnum = QuestionnaireTypeEnum.getByType(questionnaire.getType());
 988:         if (typeEnum != null) {
 989:             addAttendAfterCommit(userId, questionnaire, mergeIfExistingParticipation);
 990:         }
 991: 
 992:         if (questionnaire.getType() != QuestionnaireTypeEnum.SUBMISSION_WORKS.getType()) {
 993:             addPointQuestionnaire(shId, questionnaire, memberId, userId, questionnaire.getId(),
 994:                     questionnaire.getType() == 0 ? UserPointEnum.QUESTIONNAIRE_ACTIVE :
 995:                             (questionnaire.getType() == 4 ? UserPointEnum.COLLECT_INFO_ACTIVE : UserPointEnum.DATA_REPORT));
 996:         }
 997:     }
```

### [12] role=other depth=2 class=com.shy.common.util.RedisUtil sig=del(java.lang.String[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=3 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getQuestionnaireUsers(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2267-L2277 incomingBranch=L1035 if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=getRecords(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1654-L1667 incomingBranch=L943 if (isCoverEnabled(questionnaire))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=deleteAnswerByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1462-L1478 incomingBranch=L1638 if (!records.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getCheckUniqueFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L238-L243 incomingBranch=None
```java
 238:     public List<XhyFormField> getCheckUniqueFields(Integer shId, Long formId){
 239:         ZPExample example = new ZPExample(XhyFormField.class);
 240:         example.or().andEqualTo("formId", formId).andEqualTo("shId", shId)
 241:                 .andEqualTo("checkUnique", 1).andEqualTo("deleted", 0);
 242:         return fieldMapper.selectByExample(example);
 243:     }
```

### [17] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getByConditions(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4344-L4352 incomingBranch=L4436 if (CollUtil.isNotEmpty(conditions))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=addAttendAfterCommit(java.lang.Long,com.shy.db.entity.TkQuestionnaire,boolean) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L999-L1023 incomingBranch=L988 if (typeEnum != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.QuestionnaireServiceImpl sig=addPointQuestionnaire(java.lang.Integer,com.shy.db.entity.TkQuestionnaire,java.lang.Long,java.lang.Long,java.lang.Integer,com.shy.common.enums.UserPointEnum) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1232-L1240 incomingBranch=L992 if (questionnaire.getType() != QuestionnaireTypeEnum.SUBMISSION_WORKS.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226 incomingBranch=L1638 if (!records.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=recoverOptionCounter(java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1274-L1280 incomingBranch=L1638 if (!records.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=setStaticFieldId(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4354-L4370 incomingBranch=L4436 if (CollUtil.isNotEmpty(conditions))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.UserAttendWriteServiceImpl sig=upsertParticipationAttend(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long,java.util.Date,java.util.Date,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L144-L149 incomingBranch=L988 if (typeEnum != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.UserPointAutoGrantServiceImpl sig=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L67-L71 incomingBranch=L1237 if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
