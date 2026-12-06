# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a46d1daf3ca4ad12`
- routeId: `a46d1daf3ca4ad12`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/examination/update`
- resolvedPath: `/admin/examination/update`
- controller: `AdminExaminationController`
- handlerSignature: `com.shy.admin.controller.AdminExaminationController#updateExamination(java.lang.Integer,com.shy.db.entity.ZpExamination)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExaminationController.java`
- handlerSummary: 更新考试
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| examination | body | com.shy.db.entity.ZpExamination | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（46 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3266`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L521`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L534`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3266`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L521`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L534`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_continue_education, xhy_exercise, xhy_fee_type, xhy_point_relation, xhy_sign_up_fee, xhy_sign_up_info, zp_exam_paper, zp_examination, zp_examination_setting, zp_questionnaire_questions, zp_training_course
- tablesWritten: xhy_exercise, xhy_point_relation, xhy_sign_up_info, xhy_sign_up_user, xhy_user_attend, zp_examination, zp_examination_result, zp_examination_setting

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3265 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKey(examination.getId()) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L462 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=write | sqlOp=DML | table=zp_examination | operation=examinationMapper.updateByPrimaryKey(examination) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L473 | via=UpdateByPrimaryKeyMapper.updateByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=zp_examination_setting | operation=examinationSettingMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L274 | via=SelectByExampleMapper.selectByExample
- #5 | kind=write | sqlOp=DML | table=zp_examination_result | operation=examinationResultMapper.updateByExampleSelective(result,example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L429 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #6 | kind=write | sqlOp=DML | table=xhy_sign_up_info | operation=signUpInfoMapper.updateByPrimaryKey(info) | branch=L481 if (examination.getSignUpInfo() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433 | via=UpdateByPrimaryKeyMapper.updateByPrimaryKey
- #7 | kind=write | sqlOp=DML | table=xhy_point_relation | operation=pointRelationMapper.insertSelective(relation) | branch=L607 if (relation == null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=write | sqlOp=DML | table=xhy_point_relation | operation=pointRelationMapper.updateByPrimaryKeySelective(relation) | branch=L613 if (!relation.getPointRuleId().equals(pointRuleId)) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=write | sqlOp=UPDATE | table=xhy_user_attend | operation=userAttendMapper.updateTime(shId,subjectType,subjectId,startTime,endTime) | branch=L493 if (!Objects.equals(examination.getStartTime(),dbExam.getStartTime()) || !Objects.equals(examination.get...) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L55-61
- #10 | kind=read | sqlOp=SELECT | table=xhy_exercise | operation=exerciseMapper.selectByPrimaryKey(exerciseId) | branch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L100 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L600 | via=dao-method-heuristic
- #12 | kind=write | sqlOp=UPDATE | table=xhy_exercise | operation=exerciseMapper.updateExerciseConfig(exerciseId,normalizedSource,questionnaireIds,joinPaperIds(paperIds),openOn) | branch=L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L73 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/XhyExerciseMapper.xml#L27-35
- #13 | kind=write | sqlOp=DML | table=xhy_exercise | operation=exerciseMapper.insertSelective(exercise) | branch=L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise()) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65 | via=InsertSelectiveMapper.insertSelective
- #14 | kind=write | sqlOp=DML | table=zp_examination_setting | operation=examinationSettingMapper.deleteByExample(deleteExample) | branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663 | via=DeleteByExampleMapper.deleteByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | branch=L481 if (examination.getSignUpInfo() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=write | sqlOp=UPDATE | table=xhy_point_relation | operation=pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType()) | branch=L596 if (userPointEnum != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597 | xmlEvidence=xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointRelationMapper.xml#L17-23
- #17 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L603 else !(pointRuleId == null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #18 | kind=read | sqlOp=SELECT | table=zp_exam_paper | operation=examPaperMapper.selectByExample(example) | branch=L556 if (paperSource) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L111 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKey(examinationId) | branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L261 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=zp_questionnaire_questions | operation=questionsMapper.selectCountByExample(example) | branch=L621 if (bankMode != null && bankMode == 1) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1775 | via=SelectCountByExampleMapper.selectCountByExample
- #21 | kind=write | sqlOp=DML | table=zp_examination_setting | operation=examinationSettingMapper.batchInsertSelective(examinationSetting) | branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L703 | via=dao-method-heuristic
- #22 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | branch=L481 if (examination.getSignUpInfo() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L241 | via=dao-method-heuristic
- #23 | kind=write | sqlOp=UPDATE | table=xhy_sign_up_user | operation=signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays()) | branch=L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays())) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L60-75 | dynamicTags=choose/otherwise/when
- #24 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_sign_up_info | operation=signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays()) | branch=L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays())) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L60-75 | dynamicTags=choose/otherwise/when
- #25 | kind=write | sqlOp=DML | table=xhy_sign_up_info | operation=signUpInfoMapper.updateByPrimaryKeySelective(signUpInfo) | branch=L481 if (examination.getSignUpInfo() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L309 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #26 | kind=write | sqlOp=UPDATE | table=xhy_sign_up_info | operation=signUpInfoMapper.setNullField(signUpInfo) | branch=L311 if (clearNullFields && (signUpInfo.getRegistrationLimit() == null || signUpInfo.getMultiRegisterLimit() ...) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L315 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L40-59 | dynamicTags=if
- #27 | kind=write | sqlOp=UPDATE | table=xhy_sign_up_info | operation=signUpInfoMapper.clearRegPayTime(signUpInfo.getId(),signUpInfo.getShId()) | branch=L319 if (clearRegPayTime && signUpInfo.getId() != null && signUpInfo.getShId() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L320 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L76-84
- #28 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L265 if (certAwardCondition == 3) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #29 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=trainingCourseMapper.selectByPrimaryKey(subjectId) | branch=L37 if (Objects.equals(signUpType,SignUpTypeEnum.TRAINING.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L39 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #30 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKey(subjectId) | branch=L49 if (Objects.equals(signUpType,SignUpTypeEnum.EXAM.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L51 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #31 | kind=read | sqlOp=SELECT | table=xhy_continue_education | operation=continueEducationMapper.selectByExampleLimitOne(example) | branch=L60 if (Objects.equals(signUpType,SignUpTypeEnum.CONTINUE_EDUCATION.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L64 | via=dao-method-heuristic
- #32 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=feeMapper.getFeeBySuIdWithTypeInfo(shId,suId) | branch=L353 if (signUpInfo.getId() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L34 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L35-43
- #33 | kind=read | sqlOp=SELECT | table=xhy_fee_type | operation=feeMapper.getFeeBySuIdWithTypeInfo(shId,suId) | branch=L353 if (signUpInfo.getId() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L34 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L35-43

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(examination == null,"考试不存在！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3266
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(examination.getBitSwitch() == null,"请设置开启的考试类型！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L521
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L532 if (examination.getFormalLimit() == null || examination.getFormalLimit() == 0 || examination.getFormalLi...) | snippet=new ValidateException("请设置正确的考试次数！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L534
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L531 if (((examination.getBitSwitch() >> 1) & 1) == 1) | snippet=AssertUtils.error(examination.getDeployType() == null,"请设置正确的考试结果公布！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L537
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L539 if (paperSource) | snippet=AssertUtils.error(examination.getPaperId() == null || examination.getPaperId() == 0,"请选择正式考试试卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L540
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L539 else !(paperSource) | snippet=AssertUtils.error(StringUtils.isBlank(examination.getQuestionnaireId()),"请设置正式考试题库！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L542
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L539 else !(paperSource) | snippet=AssertUtils.error(CollUtil.isEmpty(examination.getFormalSettings()),"请设置正式考试题目数量和分值！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L543
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L548 if (paperSource) | snippet=AssertUtils.error(examination.getSimulationPaperId() == null || examination.getSimulationPaperId() == 0,"请选择模拟考试试卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L549
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L548 else !(paperSource) | snippet=AssertUtils.error(StringUtils.isBlank(examination.getSimulationQuestionnaire()),"请设置模拟考试题库！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L551
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L548 else !(paperSource) | snippet=AssertUtils.error(CollUtil.isEmpty(examination.getSimulationSettings()),"请设置模拟考试题目数量和分值！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L552
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L561 if (examination.getEndTime() == null) | snippet=new ValidateException("请设置考试结束时间！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L562
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L564 if (examination.getStartTime() == null) | snippet=new ValidateException("请设置考试开始时间！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L565
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L567 if (examination.getStartTime().after(examination.getEndTime())) | snippet=new ValidateException("考试开始时间不得晚于结束时间！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L568
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(exist != null,"考试名称已存在！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L601
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(paperIds.isEmpty(),"请选择模拟考试试卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L335
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(paperIds.stream().anyMatch(id -> id == null || id <= 0),"模拟试卷参数不合法！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L336
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L574 if (Objects.equals(examination.getDeployType(),-1)) | snippet=AssertUtils.error(Objects.equals(examination.getDeployAnswer(),1),"不公布考试结果时不能公布考试答案！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L575
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L574 if (Objects.equals(examination.getDeployType(),-1)) | snippet=AssertUtils.error(Boolean.TRUE.equals(examination.getSignConfirm()),"不公布考试结果时不能开启签名确认！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L577
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L531 if (((examination.getBitSwitch() >> 1) & 1) == 1) | snippet=AssertUtils.error(Boolean.TRUE.equals(examination.getSignConfirm()) && !Objects.equals(examination.getDeployType(),0),"仅考完立即公布考试结果时才能开启签名确认！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L581
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L556 if (paperSource) | snippet=AssertUtils.error(papers.size() != distinctIds.size(),"部分所选试卷不存在、已删除或不属于当前商会，请重新选择！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L313
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L556 if (paperSource) | snippet=AssertUtils.error(creditPaper == null,"未找到所选考试试卷，请重新选择！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L315
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L609 if (examination.getFullCredit() == null || examination.getFullCredit() == 0) | snippet=new ValidateException("考试总分不合法,请先配置总分！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L610
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | snippet=new ValidateException("题目类型值不合法：{}",e.getQuestionType()) | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L614
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L625 if (setting.getQuestionnaireId() == null || setting.getQuestionnaireId() <= 0 || !qIdSet.contains(settin...) | snippet=new ValidateException("分开抽题配置缺少合法的题库id，保存失败！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L627
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L631 if (setting.getNum() != null && setting.getNum() > questionCount) | snippet=new ValidateException("设置的" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "数量大于题库中题型数量，保存失败！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L632
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L641 if (setting.getNum() != null && setting.getNum() > questionCount) | snippet=new ValidateException("设置的" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "数量大于题库中题型数量，保存失败！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L642
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L655 if (totalScore != examination.getFullCredit()) | snippet=new ValidateException("当前配置的总分" + totalScore + "分，与考试设置总分"+ examination.getFullCredit()+ "分不相等，保存失败！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L656
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L357 if (sourceType != null && sourceType == 1) | snippet=AssertUtils.error(CollUtil.isEmpty(paperIds),"请先配置练习试卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L358
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | snippet=AssertUtils.error(StringUtils.isBlank(questionnaireIds),"请先配置练习题库！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L361
- #30 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L262 if (examination == null) | snippet=new ValidateException("未找到考试信息！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L263
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L481 if (examination.getSignUpInfo() != null) | snippet=AssertUtils.error(signUpInfo == null || signUpInfo.getId() == null,"报名信息不存在") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L234
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L481 if (examination.getSignUpInfo() != null) | snippet=AssertUtils.error(original == null,shId == null ? "报名信息不存在" : "报名信息不存在或不属于当前协会") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L242
- #34 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L243 if (signUpInfo.getType() != null) | snippet=AssertUtils.error(!Objects.equals(signUpInfo.getType(),original.getType()),"报名信息不存在") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L244
- #35 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L246 if (signUpInfo.getSubjectId() != null) | snippet=AssertUtils.error(!Objects.equals(signUpInfo.getSubjectId(),original.getSubjectId()),"报名信息不存在") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L247
- #36 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L262 if (certAwardCondition != null) | snippet=AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 3,"活动自动发证条件不正确") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L263
- #37 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L265 if (certAwardCondition == 3) | snippet=AssertUtils.error(activity == null || !Integer.valueOf(1).equals(activity.getNeedSign()),"未开启签到时不能选择签到成功后自动发证") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L268
- #38 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L274 if (certAwardCondition != null) | snippet=AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 2,"培训自动发证条件不正确") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L275
- #39 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L277 if (certAwardCondition == 2) | snippet=AssertUtils.error(course == null || course.getExaminationId() == null || course.getExaminationId() <= 0,"未关联考试时不能选择考试通过后发证") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L280
- #40 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L49 if (start == null || end == null) | snippet=new ValidateException("报名时段需同时填写开始和结束时间！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L50
- #41 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L54 if (!startTime.isBefore(endTime)) | snippet=new ValidateException("报名时段的结束时间必须晚于开始时间！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L55
- #42 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L481 if (examination.getSignUpInfo() != null) | snippet=AssertUtils.error(signUpInfo.getGroupPreferType() != 1 && signUpInfo.getGroupPreferType() != 2,"团购优惠类型不正确") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L340
- #43 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L481 if (examination.getSignUpInfo() != null) | snippet=AssertUtils.error(signUpInfo.getGroupDiscountNum() < 2,"团购人数不能小于2") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L342
- #44 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L353 if (signUpInfo.getId() != null) | snippet=AssertUtils.error(ticketFee.getGroupFee() == null,"开启团购价格后，票种团购价不能为空") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L360
- #45 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L353 if (signUpInfo.getId() != null) | snippet=AssertUtils.error(ticketFee.getGroupFee().compareTo(BigDecimal.ZERO) < 0,"票种团购价不能小于0") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L361
- #46 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L481 if (examination.getSignUpInfo() != null) | snippet=AssertUtils.error(signUpInfo.getGroupDiscount().compareTo(BigDecimal.ZERO) < 0 || signUpInfo.getGroupDiscount().compareTo(BigDecimal.TEN) > 0,"团购折扣必须在0到10之间") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L374
- #47 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L104 if (!TIME_PATTERN.matcher(value).matches()) | snippet=new ValidateException("报名时段的" + label + "时间格式不正确，应为 HH:mm！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L105

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExaminationServiceImpl | method=updateExamination(com.shy.db.entity.ZpExamination) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L458
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SignUpInfoServiceImpl | method=updateById(com.shy.db.entity.XhySignUpInfo) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L212

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=76 | reason=LLM 源码切片仅保留前 24/76 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_examination ← operation=examinationMapper.updateByPrimaryKey(examination) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L473
- 表 zp_examination_result ← operation=examinationResultMapper.updateByExampleSelective(result,example) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L429
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.updateByPrimaryKey(info) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433；branch=L481 if (examination.getSignUpInfo() != null)
- 表 xhy_point_relation ← operation=pointRelationMapper.insertSelective(relation) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612；branch=L607 if (relation == null)
- 表 xhy_point_relation ← operation=pointRelationMapper.updateByPrimaryKeySelective(relation) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615；branch=L613 if (!relation.getPointRuleId().equals(pointRuleId))
- 表 xhy_user_attend ← operation=userAttendMapper.updateTime(shId,subjectType,subjectId,startTime,endTime) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122；branch=L493 if (!Objects.equals(examination.getStartTime(),dbExam.getStartTime()) || !Objects.equals(examination.get...)
- 表 xhy_exercise ← operation=exerciseMapper.updateExerciseConfig(exerciseId,normalizedSource,questionnaireIds,joinPaperIds(paperIds),openOn) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L73；branch=L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
- 表 xhy_exercise ← operation=exerciseMapper.insertSelective(exercise) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65；branch=L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise())
- 表 zp_examination_setting ← operation=examinationSettingMapper.deleteByExample(deleteExample) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663；branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1)
- 表 xhy_point_relation ← operation=pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType()) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597；branch=L596 if (userPointEnum != null)
- 表 zp_examination_setting ← operation=examinationSettingMapper.batchInsertSelective(examinationSetting) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L703；branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1)
- 表 xhy_sign_up_user ← operation=signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays()) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305；branch=L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays()))
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.updateByPrimaryKeySelective(signUpInfo) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L309；branch=L481 if (examination.getSignUpInfo() != null)
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.setNullField(signUpInfo) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L315；branch=L311 if (clearNullFields && (signUpInfo.getRegistrationLimit() == null || signUpInfo.getMultiRegisterLimit() ...)
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.clearRegPayTime(signUpInfo.getId(),signUpInfo.getShId()) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L320；branch=L319 if (clearRegPayTime && signUpInfo.getId() != null && signUpInfo.getShId() != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 27 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExaminationController sig=updateExamination(java.lang.Integer,com.shy.db.entity.ZpExamination) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExaminationController.java#L93-L102 incomingBranch=None
```java
  93:     @PostMapping("update")
  94:     @Idempotent
  95:     @Operation(summary="更新考试")
  96:     public Object updateExamination(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) ZpExamination examination) {
  97:         // 先按当前租户校验考试归属，避免按 id 修改其它协会的考试。
  98:         examinationService.getDetail(examination.getId(), shId);
  99:         examination.setShId(shId);
 100:         examinationService.updateExamination(examination);
 101:         return ResponseUtil.ok();
 102:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getDetail(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3262-L3275 incomingBranch=None
```java
3262:     @Override
3263:     public ZpExamination getDetail(Long id, Integer shId) {
3264:         // 管理端必须按 id + sh_id 取考试，防止按 id 横向读取其它协会的考试配置。
3265:         ZpExamination examination = examinationMapper.selectByPrimaryKeyWithTenant(id, shId);
3266:         AssertUtils.error(examination == null, "考试不存在！");
3267:         // 练习配置（是否开启、来源、题库/试卷）存在 xhy_exercise 里，必须回填，否则 console 练习 tab 开关与选择项全部丢失
3268:         exerciseService.setExerciseInfo(examination);
3269:         List<ZpExaminationSetting> formalSetting = getExaminationSetting(id, 1);
3270:         examination.setFormalSettings(formalSetting);
3271:         List<ZpExaminationSetting> simulationSettings = getExaminationSetting(id, 0);
3272:         examination.setSimulationSettings(simulationSettings);
3273: 
3274:         return examination;
3275:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.ExaminationServiceImpl sig=updateExamination(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L457-L498 incomingBranch=None
```java
 457:     @Override
 458:     @Transactional(rollbackFor = Exception.class)
 459:     public void updateExamination(ZpExamination examination) {
 460:         valid(examination);
 461: 
 462:         ZpExamination dbExam = examinationMapper.selectByPrimaryKey(examination.getId());
 463:         preserveLegacyResultPapers(dbExam, examination);
 464: 
 465:         examination.setUpdateTime(new Date());
 466:         if (examination.getPreventLeave() == null) {
 467:             examination.setPreventLeave(false);
 468:         }
 469:         if (examination.getSignConfirm() == null) {
 470:             examination.setSignConfirm(false);
 471:         }
 472:         exerciseService.dealExercise(examination);
 473:         examinationMapper.updateByPrimaryKey(examination);
 474:         //保存考试题目设置
 475:         saveExaminationSettings(examination);
 476:         //非正常考试无需后面的配置
 477:         if (dbExam.getType() != 1) {
 478:             return;
 479:         }
 480: 
 481:         if (examination.getSignUpInfo() != null) {
 482:             XhySignUpInfo signUpInfo = examination.getSignUpInfo();
 483:             signUpInfo.setTitle(examination.getTitle());
 484:             signUpInfo.setCertId(examination.getCertId());
 485:             signUpInfoService.updateById(signUpInfo);
 486:             signUpInfoService.updateTime(signUpInfo.getId(), signUpInfo.getStartTime(), signUpInfo.getEndTime());
 487: 
 488:             //积分规则
 489:             userPointService.addPointRelation(signUpInfo.getPointRuleId(), examination.getId(), UserPointEnum.EXAM);
 490:         }
 491: 
 492:         if(examination.getStartTime() != null || examination.getEndTime() != null){
 493:             if(!Objects.equals(examination.getStartTime(), dbExam.getStartTime()) || !Objects.equals(examination.getEndTime(), dbExam.getEndTime())){
 494:                 userAttendWriteService.updateTime(dbExam.getShId(), UserAttendSubjectTypeEnum.EXAM.getType()
 495:                         , dbExam.getId(), examination.getStartTime(), examination.getEndTime());
 496:             }
 497:         }
 498:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ExerciseServiceImpl sig=setExerciseInfo(com.shy.common.itfc.ExerciseEnable) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L114-L123 incomingBranch=None
```java
 114:     @Override
 115:     public void setExerciseInfo(ExerciseEnable exerciseEnable) {
 116:         if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) {
 117:             XhyExercise exercise = getExercise(exerciseEnable.getExerciseId());
 118:             exerciseEnable.setOpenExercise(exercise.getOpenOn());
 119:             exerciseEnable.setExerciseQuestionnaire(exercise.getQuestionnaireIds());
 120:             exerciseEnable.setExerciseSourceType(exercise.getSourceType() == null ? 0 : exercise.getSourceType());
 121:             exerciseEnable.setExercisePaperIds(parsePaperIds(exercise.getPaperIds()));
 122:         }
 123:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=getExaminationSetting(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L270-L275 incomingBranch=None
```java
 270:     public List<ZpExaminationSetting> getExaminationSetting(Long examinationId, Integer examinationType) {
 271:         ZPExample example = new ZPExample(ZpExaminationSetting.class);
 272:         example.or().andEqualTo("examinationId", examinationId).andEqualTo("examinationType", examinationType);
 273:         example.setOrderByClause("sort_order,id");
 274:         return examinationSettingMapper.selectByExample(example);
 275:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=valid(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L515-L571 incomingBranch=None
```java
 515:     private void valid(ZpExamination examination) {
 516:         checkTitleExist(examination);
 517:         //知识竞赛和每日答题考试无需校验
 518:         if (examination.getType() == 2 || examination.getType() == 3) {
 519:             return;
 520:         }
 521:         AssertUtils.error(examination.getBitSwitch() == null,"请设置开启的考试类型！");
 522:         if (!isExamSwitchEnabled(examination.getBitSwitch(), 2)) {
 523:             examination.setSignConfirm(false);
 524:         }
 525: 
 526:         //题目来源：true 固定试卷 false 题库随机抽题
 527:         boolean paperSource = isPaperSource(examination);
 528:         normalizeSimulationPapers(examination);
 529: 
 530:         //开启了正式考试
 531:         if (((examination.getBitSwitch() >> 1) & 1) == 1) {
 532:             if (examination.getFormalLimit() == null || examination.getFormalLimit() == 0
 533:                     || examination.getFormalLimit() > 1000 || examination.getFormalLimit() < -1) {
 534:                 throw new ValidateException("请设置正确的考试次数！");
 535:             }
 536:             // 正式考试但是没有设置正确的考试结果公布时间
 537:             AssertUtils.error(examination.getDeployType() == null, "请设置正确的考试结果公布！");
 538:             validateResultPublicationSettings(examination);
 539:             if (paperSource) {
 540:                 AssertUtils.error(examination.getPaperId() == null || examination.getPaperId() == 0, "请选择正式考试试卷！");
 541:             } else {
 542:                 AssertUtils.error(StringUtils.isBlank(examination.getQuestionnaireId()), "请设置正式考试题库！");
 543:                 AssertUtils.error(CollUtil.isEmpty(examination.getFormalSettings()), "请设置正式考试题目数量和分值！");
 544:             }
 545:         }
 546:         //开启了模拟考试
 547:         if ((examination.getBitSwitch() & 1) == 1) {
 548:             if (paperSource) {
 549:                 AssertUtils.error(examination.getSimulationPaperId() == null || examination.getSimulationPaperId() == 0, "请选择模拟考试试卷！");
 550:             } else {
 551:                 AssertUtils.error(StringUtils.isBlank(examination.getSimulationQuestionnaire()), "请设置模拟考试题库！");
 552:                 AssertUtils.error(CollUtil.isEmpty(examination.getSimulationSettings()), "请设置模拟考试题目数量和分值！");
 553:             }
 554:         }
 555: 
 556:         if (paperSource) {
 557:             applyPaperCreditFromSelectedPapers(examination);
 558:         }
 559: 
 560:         if (examination.getStartTime() != null || examination.getEndTime() != null) {
 561:             if (examination.getEndTime() == null) {
 562:                 throw new ValidateException("请设置考试结束时间！");
 563:             }
 564:             if (examination.getStartTime() == null) {
 565:                 throw new ValidateException("请设置考试开始时间！");
 566:             }
 567:             if (examination.getStartTime().after(examination.getEndTime())) {
 568:                 throw new ValidateException("考试开始时间不得晚于结束时间！");
 569:             }
 570:         }
 571:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=preserveLegacyResultPapers(com.shy.db.entity.ZpExamination,com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L408-L431 incomingBranch=None
```java
 408:     private void preserveLegacyResultPapers(ZpExamination previous, ZpExamination updated) {
 409:         if (!isPaperSource(previous) || (isPaperSource(updated)
 410:                 && Objects.equals(previous.getPaperId(), updated.getPaperId())
 411:                 && Objects.equals(previous.getSimulationPaperId(), updated.getSimulationPaperId()))) {
 412:             return;
 413:         }
 414:         // 旧答卷没有试卷ID；换卷前在同一事务中固定旧单卷规则，避免按新配置批改。
 415:         // 这里只保留修改前的既有解释，不能还原过去已发生的试卷内容变更。
 416:         for (int examinationType = 0; examinationType <= 1; examinationType++) {
 417:             Long paperId = examinationType == 0 ? previous.getSimulationPaperId() : previous.getPaperId();
 418:             if ((paperId == null || paperId <= 0) && examinationType == 0) {
 419:                 paperId = previous.getPaperId();
 420:             }
 421:             if (paperId == null || paperId <= 0) {
 422:                 continue;
 423:             }
 424:             ZPExample example = new ZPExample(ZpExaminationResult.class);
 425:             example.and().andEqualTo("shId", previous.getShId()).andEqualTo("examinationId", previous.getId())
 426:                     .andEqualTo("examinationType", examinationType).andEqualTo("deleted", 0).andIsNull("paperId");
 427:             ZpExaminationResult result = new ZpExaminationResult();
 428:             result.setPaperId(paperId);
 429:             examinationResultMapper.updateByExampleSelective(result, example);
 430:         }
 431:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ExerciseServiceImpl sig=dealExercise(com.shy.common.itfc.ExerciseEnable) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L103-L112 incomingBranch=None
```java
 103:     @Override
 104:     public void dealExercise(ExerciseEnable exerciseEnable) {
 105:         Integer sourceType = exerciseEnable.getExerciseSourceType();
 106:         List<Long> paperIds = exerciseEnable.getExercisePaperIds();
 107:         if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) {
 108:             updateExercise(exerciseEnable.getExerciseId(), exerciseEnable.getExerciseQuestionnaire(), paperIds, sourceType, exerciseEnable.getOpenExercise());
 109:         } else if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise()) {
 110:             exerciseEnable.setExerciseId(createExercise(exerciseEnable.getShId(), exerciseEnable.getExerciseQuestionnaire(), paperIds, sourceType, exerciseEnable.getOpenExercise()));
 111:         }
 112:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=saveExaminationSettings(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1073-L1086 incomingBranch=None
```java
1073:     private void saveExaminationSettings(ZpExamination examination) {
1074:         //固定试卷题目来源：题目固定在试卷中，无需保存按题型抽题设置
1075:         if (isPaperSource(examination)) {
1076:             return;
1077:         }
1078:         //开启了正式考试
1079:         if (((examination.getBitSwitch() >> 1) & 1) == 1) {
1080:             updateExaminationSetting(examination.getFormalSettings(), examination.getId(), 1);
1081:         }
1082:         //开启了模拟考试
1083:         if ((examination.getBitSwitch() & 1) == 1) {
1084:             updateExaminationSetting(examination.getSimulationSettings(), examination.getId(), 0);
1085:         }
1086:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=updateById(com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L211-L215 incomingBranch=L481 if (examination.getSignUpInfo() != null)
```java
 211:     @Override
 212:     @Transactional(rollbackFor = Exception.class)
 213:     public void updateById(XhySignUpInfo signUpInfo) {
 214:         doUpdateById(signUpInfo, null);
 215:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=updateTime(java.lang.Long,java.util.Date,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L428-L434 incomingBranch=L481 if (examination.getSignUpInfo() != null)
```java
 428:     @Override
 429:     public void updateTime(Long subjectId, Date startTime, Date endTime) {
 430:         XhySignUpInfo info = getSignUpInfoById(subjectId);
 431:         info.setStartTime(startTime);
 432:         info.setEndTime(endTime);
 433:         signUpInfoMapper.updateByPrimaryKey(info);
 434:     }
```

### [12] role=service depth=2 class=com.shy.db.service.impl.UserPointServiceImpl sig=addPointRelation(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L601-L618 incomingBranch=L481 if (examination.getSignUpInfo() != null)
```java
 601:     @Override
 602:     public void addPointRelation(Integer pointRuleId, Long subjectId, UserPointEnum userPointEnum) {
 603:         if (pointRuleId == null) {
 604:             clearPointRelation(subjectId, userPointEnum);
 605:         } else {
 606:             XhyPointRelation relation = findBySubjectId(subjectId, userPointEnum.getAutoType());
 607:             if (relation == null) {
 608:                 relation = new XhyPointRelation();
 609:                 relation.setPointRuleId(pointRuleId);
 610:                 relation.setSubjectId(subjectId);
 611:                 relation.setSubjectType(userPointEnum.getAutoType());
 612:                 pointRelationMapper.insertSelective(relation);
 613:             } else if (!relation.getPointRuleId().equals(pointRuleId)) {
 614:                 relation.setPointRuleId(pointRuleId);
 615:                 pointRelationMapper.updateByPrimaryKeySelective(relation);
 616:             }
 617:         }
 618:     }
```

### [13] role=service depth=2 class=com.shy.db.service.impl.UserAttendWriteServiceImpl sig=updateTime(java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.Date,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L119-L126 incomingBranch=L493 if (!Objects.equals(examination.getStartTime(),dbExam.getStartTime()) || !Objects.equals(examination.get...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=getExerciseId() file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L12-L12 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=getExercise(java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L98-L101 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=setOpenExercise(java.lang.Boolean) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L24-L24 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=setExerciseQuestionnaire(java.lang.String) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L20-L20 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=setExerciseSourceType(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L33-L34 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=3 class=com.shy.common.itfc.ExerciseEnable sig=setExercisePaperIds(java.util.List) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L43-L44 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=parsePaperIds(java.lang.String) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L321-L326 incomingBranch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.ExaminationServiceImpl sig=checkTitleExist(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L586-L602 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=3 class=com.shy.db.service.impl.ExaminationServiceImpl sig=isExamSwitchEnabled(java.lang.Integer,int) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3972-L3977 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.db.service.impl.ExaminationServiceImpl sig=isPaperSource(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L293-L298 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.ExaminationServiceImpl sig=normalizeSimulationPapers(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L328-L340 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
