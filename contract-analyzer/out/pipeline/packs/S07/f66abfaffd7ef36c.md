# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::f66abfaffd7ef36c`
- routeId: `f66abfaffd7ef36c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/continueEducation/createExamination`
- resolvedPath: `/admin/continueEducation/createExamination`
- controller: `AdminContinueEducationController`
- handlerSignature: `com.shy.admin.controller.AdminContinueEducationController#createExamination(com.shy.db.entity.ZpExamination)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminContinueEducationController.java`
- handlerSummary: 创建考试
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
| examination | body | com.shy.db.entity.ZpExamination | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（31 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L521`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L534`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L537`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_exercise, xhy_form, xhy_form_field, xhy_form_page, xhy_point_relation, xhy_static_form_field, zp_exam_paper, zp_examination, zp_questionnaire_questions
- tablesWritten: xhy_exercise, xhy_form, xhy_form_field, xhy_form_page, xhy_point_relation, xhy_sign_up_fee, xhy_sign_up_info, zp_examination, zp_examination_setting

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_examination | operation=examinationMapper.insertSelective(examination) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1028 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_sign_up_info | operation=signUpInfoMapper.insertSelective(signUpInfo) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1059 | via=InsertSelectiveMapper.insertSelective
- #3 | kind=write | sqlOp=DML | table=xhy_point_relation | operation=pointRelationMapper.insertSelective(relation) | branch=L607 if (relation == null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=write | sqlOp=DML | table=xhy_point_relation | operation=pointRelationMapper.updateByPrimaryKeySelective(relation) | branch=L613 if (!relation.getPointRuleId().equals(pointRuleId)) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #5 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L600 | via=dao-method-heuristic
- #6 | kind=write | sqlOp=UPDATE | table=xhy_exercise | operation=exerciseMapper.updateExerciseConfig(exerciseId,normalizedSource,questionnaireIds,joinPaperIds(paperIds),openOn) | branch=L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L73 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/XhyExerciseMapper.xml#L27-35
- #7 | kind=write | sqlOp=DML | table=xhy_exercise | operation=exerciseMapper.insertSelective(exercise) | branch=L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise()) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=write | sqlOp=DML | table=zp_examination_setting | operation=examinationSettingMapper.deleteByExample(deleteExample) | branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663 | via=DeleteByExampleMapper.deleteByExample
- #9 | kind=write | sqlOp=UPDATE | table=xhy_point_relation | operation=pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType()) | branch=L596 if (userPointEnum != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597 | xmlEvidence=xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointRelationMapper.xml#L17-23
- #10 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L603 else !(pointRuleId == null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #11 | kind=read | sqlOp=SELECT | table=zp_exam_paper | operation=examPaperMapper.selectByExample(example) | branch=L556 if (paperSource) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExamPaperServiceImpl.java#L111 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKey(examinationId) | branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L261 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=zp_questionnaire_questions | operation=questionsMapper.selectCountByExample(example) | branch=L621 if (bankMode != null && bankMode == 1) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1775 | via=SelectCountByExampleMapper.selectCountByExample
- #14 | kind=write | sqlOp=DML | table=zp_examination_setting | operation=examinationSettingMapper.batchInsertSelective(examinationSetting) | branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L703 | via=dao-method-heuristic
- #15 | kind=write | sqlOp=DML | table=xhy_form | operation=formMapper.insertSelective(form) | branch=L1053 else !(oldId != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166 | via=InsertSelectiveMapper.insertSelective
- #16 | kind=write | sqlOp=DML | table=xhy_form_field | operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) | branch=L207 if (!fieldList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208 | via=dao-method-heuristic
- #17 | kind=write | sqlOp=DML | table=xhy_sign_up_fee | operation=feeMapper.batchInsertSelectiveWithoutGeneratedKeys(feeList) | branch=L77 if (feeList != null && !feeList.isEmpty()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L86 | via=dao-method-heuristic
- #18 | kind=read | sqlOp=SELECT | table=xhy_static_form_field | operation=staticFormFieldMapper.selectByExample(example) | branch=L1053 else !(oldId != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L309 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_exercise | operation=exerciseMapper.selectByPrimaryKey(exerciseId) | branch=L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L100 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | branch=L1053 if (oldId != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L1053 if (oldId != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #22 | kind=write | sqlOp=DML | table=xhy_form_page | operation=pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) | branch=L214 if (!pageList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215 | via=dao-method-heuristic
- #23 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1053 if (oldId != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(examination.getBitSwitch() == null,"请设置开启的考试类型！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L521
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L532 if (examination.getFormalLimit() == null || examination.getFormalLimit() == 0 || examination.getFormalLi...) | snippet=new ValidateException("请设置正确的考试次数！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L534
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L531 if (((examination.getBitSwitch() >> 1) & 1) == 1) | snippet=AssertUtils.error(examination.getDeployType() == null,"请设置正确的考试结果公布！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L537
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L539 if (paperSource) | snippet=AssertUtils.error(examination.getPaperId() == null || examination.getPaperId() == 0,"请选择正式考试试卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L540
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L539 else !(paperSource) | snippet=AssertUtils.error(StringUtils.isBlank(examination.getQuestionnaireId()),"请设置正式考试题库！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L542
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L539 else !(paperSource) | snippet=AssertUtils.error(CollUtil.isEmpty(examination.getFormalSettings()),"请设置正式考试题目数量和分值！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L543
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L548 if (paperSource) | snippet=AssertUtils.error(examination.getSimulationPaperId() == null || examination.getSimulationPaperId() == 0,"请选择模拟考试试卷！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L549
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L548 else !(paperSource) | snippet=AssertUtils.error(StringUtils.isBlank(examination.getSimulationQuestionnaire()),"请设置模拟考试题库！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L551
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L548 else !(paperSource) | snippet=AssertUtils.error(CollUtil.isEmpty(examination.getSimulationSettings()),"请设置模拟考试题目数量和分值！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L552
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L561 if (examination.getEndTime() == null) | snippet=new ValidateException("请设置考试结束时间！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L562
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L564 if (examination.getStartTime() == null) | snippet=new ValidateException("请设置考试开始时间！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L565
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L567 if (examination.getStartTime().after(examination.getEndTime())) | snippet=new ValidateException("考试开始时间不得晚于结束时间！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L568
- #13 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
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
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L262 if (examination == null) | snippet=new ValidateException("未找到考试信息！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L263
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1053 if (oldId != null) | snippet=AssertUtils.error(formId == null || formId <= 0,"未找到表单信息！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L366
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1053 if (oldId != null) | snippet=AssertUtils.error(form == null,"未找到表单信息！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L368

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExaminationServiceImpl | method=createExamination(com.shy.db.entity.ZpExamination) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1013

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new WxCodeGenEvent(examination.getShId(),WxCodeTypeEnum.WX_CODE_EXAMINATION.getKey(),examination.getId())) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1041
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=68 | reason=LLM 源码切片仅保留前 24/68 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_examination ← operation=examinationMapper.insertSelective(examination) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1028
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.insertSelective(signUpInfo) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1059
- 表 xhy_point_relation ← operation=pointRelationMapper.insertSelective(relation) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612；branch=L607 if (relation == null)
- 表 xhy_point_relation ← operation=pointRelationMapper.updateByPrimaryKeySelective(relation) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615；branch=L613 if (!relation.getPointRuleId().equals(pointRuleId))
- 表 xhy_exercise ← operation=exerciseMapper.updateExerciseConfig(exerciseId,normalizedSource,questionnaireIds,joinPaperIds(paperIds),openOn) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L73；branch=L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
- 表 xhy_exercise ← operation=exerciseMapper.insertSelective(exercise) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L65；branch=L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise())
- 表 zp_examination_setting ← operation=examinationSettingMapper.deleteByExample(deleteExample) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L663；branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1)
- 表 xhy_point_relation ← operation=pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType()) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597；branch=L596 if (userPointEnum != null)
- 表 zp_examination_setting ← operation=examinationSettingMapper.batchInsertSelective(examinationSetting) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L703；branch=L1079 if (((examination.getBitSwitch() >> 1) & 1) == 1)
- 表 xhy_form ← operation=formMapper.insertSelective(form) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166；branch=L1053 else !(oldId != null)
- 表 xhy_form_field ← operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208；branch=L207 if (!fieldList.isEmpty())
- 表 xhy_sign_up_fee ← operation=feeMapper.batchInsertSelectiveWithoutGeneratedKeys(feeList) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeWriteSupport.java#L86；branch=L77 if (feeList != null && !feeList.isEmpty())
- 表 xhy_form_page ← operation=pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215；branch=L214 if (!pageList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 20 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminContinueEducationController sig=createExamination(com.shy.db.entity.ZpExamination) file=xhy-api/src/main/java/com/shy/admin/controller/AdminContinueEducationController.java#L183-L189 incomingBranch=None
```java
 183:     @PostMapping("createExamination")
 184:     @Idempotent
 185:     @Operation(summary="创建考试")
 186:     public Object createExamination(@RequestBody @Validated(Valid.Create.class) ZpExamination examination) {
 187:         continueEducationService.createExamination(examination);
 188:         return ResponseUtil.ok(examination.getId());
 189:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ContinueEducationServiceImpl sig=createExamination(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ContinueEducationServiceImpl.java#L309-L313 incomingBranch=None
```java
 309:     @Override
 310:     public void createExamination(ZpExamination examination) {
 311:         examination.setType(5);
 312:         examinationService.createExamination(examination);
 313:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExaminationServiceImpl sig=createExamination(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1012-L1043 incomingBranch=None
```java
1012:     @Override
1013:     @Transactional(rollbackFor = Exception.class)
1014:     public void createExamination(ZpExamination examination) {
1015:         valid(examination);
1016: 
1017:         examination.setCreateTime(new Date());
1018:         examination.setUpdateTime(new Date());
1019:         examination.setId(SequenceUtils.getLongSequence());
1020:         if (examination.getPreventLeave() == null) {
1021:             examination.setPreventLeave(false);
1022:         }
1023:         if (examination.getSignConfirm() == null) {
1024:             examination.setSignConfirm(false);
1025:         }
1026:         exerciseService.dealExercise(examination);
1027: 
1028:         examinationMapper.insertSelective(examination);
1029: 
1030:         //保存考试题目设置
1031:         saveExaminationSettings(examination);
1032:         //非独立的考试无需后面的配置
1033:         if (examination.getType() != 1) {
1034:             return;
1035:         }
1036:         addSignUpInfo(examination, null);
1037:         //积分规则
1038:         userPointService.addPointRelation(examination.getSignUpInfo().getPointRuleId(), examination.getId(), UserPointEnum.EXAM);
1039:         // 创建报名二维码：发布事件，由监听器在**事务提交后**异步生成
1040:         // （微信生成码 + 上传 COS 是外部调用，放在保存事务里会把事务拖住；2026-09-24 线上 DAS「事务未提交」现场）
1041:         applicationContext.publishEvent(new WxCodeGenEvent(examination.getShId(),
1042:                 WxCodeTypeEnum.WX_CODE_EXAMINATION.getKey(), examination.getId()));
1043:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.ExaminationServiceImpl sig=valid(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L515-L571 incomingBranch=None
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

### [5] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [6] role=service depth=3 class=com.shy.db.service.impl.ExerciseServiceImpl sig=dealExercise(com.shy.common.itfc.ExerciseEnable) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L103-L112 incomingBranch=None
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

### [7] role=service depth=3 class=com.shy.db.service.impl.ExaminationServiceImpl sig=saveExaminationSettings(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1073-L1086 incomingBranch=None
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

### [8] role=service depth=3 class=com.shy.db.service.impl.ExaminationServiceImpl sig=addSignUpInfo(com.shy.db.entity.ZpExamination,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1045-L1071 incomingBranch=None
```java
1045:     /**
1046:      * 考试保存/复制时创建报名配置（上提自 SignUpInfoService，避免 signup 域引用 training 实体）。
1047:      */
1048:     public void addSignUpInfo(ZpExamination examination, Long oldId) {
1049:         XhySignUpInfo signUpInfo = SignUpInfoAssembler.assemble(examination.getSignUpInfo(), examination.getShId(), examination.getId(),
1050:                 examination.getTitle(), examination.getCertId());
1051:         signUpInfo.setType(3);
1052:         Long formId;
1053:         if (oldId != null) {
1054:             formId = formService.copyForm(signUpInfo.getFormId(), examination.getTitle());
1055:         } else {
1056:             formId = formService.initForm(examination.getShId(), SubjectEnum.TRAINING_EXAM, 1);
1057:         }
1058:         signUpInfo.setFormId(formId);
1059:         signUpInfoMapper.insertSelective(signUpInfo);
1060: 
1061:         List<XhySignUpFee> feeList = examination.getFeeList();
1062:         if (feeList == null) {
1063:             feeList = new ArrayList<>();
1064:         }
1065:         XhySignUpFee resitFee = examination.getResitFee();
1066:         if (resitFee != null) {
1067:             resitFee.setFeeType(-1);
1068:             feeList.add(resitFee);
1069:         }
1070:         signUpFeeService.addFeeList(feeList, signUpInfo);
1071:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.UserPointServiceImpl sig=addPointRelation(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L601-L618 incomingBranch=None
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

### [10] role=service depth=4 class=com.shy.db.service.impl.ExaminationServiceImpl sig=checkTitleExist(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L586-L602 incomingBranch=None
```java
 586:     private void checkTitleExist(ZpExamination examination) {
 587:         // 仅独立考试（type=1）校验协会内名称唯一。培训/继续教育考试挂在课程上，
 588:         // 多门课可共用或各自建同名考试；复制课程也会原名拷贝，不能按协会全局拦重。
 589:         Integer type = examination.getType();
 590:         if (type != null && type != 1) {
 591:             return;
 592:         }
 593:         ZPExample example = new ZPExample(ZpExamination.class);
 594:         Example.Criteria criteria = example.and().andEqualTo("title", examination.getTitle()).andEqualTo("deleted", 0)
 595:                 .andEqualTo("type", examination.getType())
 596:                 .andEqualTo("shId", examination.getShId());
 597:         if (examination.getId() != null) {
 598:             criteria.andNotEqualTo("id", examination.getId());
 599:         }
 600:         ZpExamination exist = examinationMapper.selectByExampleLimitOne(example);
 601:         AssertUtils.error(exist != null, "考试名称已存在！");
 602:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.ExaminationServiceImpl sig=isExamSwitchEnabled(java.lang.Integer,int) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3972-L3977 incomingBranch=None
```java
3972:     private boolean isExamSwitchEnabled(Integer bitSwitch, int bit) {
3973:         if (bitSwitch == null) {
3974:             return true;
3975:         }
3976:         return (bitSwitch & bit) != 0;
3977:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.ExaminationServiceImpl sig=isPaperSource(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L293-L298 incomingBranch=None
```java
 293:     /**
 294:      * 是否使用固定试卷作为题目来源。
 295:      */
 296:     private boolean isPaperSource(ZpExamination examination) {
 297:         return examination != null && examination.getSourceType() != null && examination.getSourceType() == 1;
 298:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.ExaminationServiceImpl sig=normalizeSimulationPapers(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L328-L340 incomingBranch=None
```java
 328:     private void normalizeSimulationPapers(ZpExamination examination) {
 329:         if (!isPaperSource(examination) || !isExamSwitchEnabled(examination.getBitSwitch(), 1)) {
 330:             examination.setSimulationPaperIds(Collections.emptyList());
 331:             examination.setSimulationPaperId(0L);
 332:             return;
 333:         }
 334:         List<Long> paperIds = getSimulationPaperIds(examination);
 335:         AssertUtils.error(paperIds.isEmpty(), "请选择模拟考试试卷！");
 336:         AssertUtils.error(paperIds.stream().anyMatch(id -> id == null || id <= 0), "模拟试卷参数不合法！");
 337:         examination.setSimulationPaperIds(paperIds.stream().distinct().collect(Collectors.toList()));
 338:         // 保留首卷字段，让未传选卷参数的旧客户端继续使用原有单卷契约。
 339:         examination.setSimulationPaperId(examination.getSimulationPaperIds().get(0));
 340:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.ExaminationServiceImpl sig=validateResultPublicationSettings(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L573-L584 incomingBranch=L531 if (((examination.getBitSwitch() >> 1) & 1) == 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=4 class=com.shy.db.service.impl.ExaminationServiceImpl sig=applyPaperCreditFromSelectedPapers(com.shy.db.entity.ZpExamination) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L300-L318 incomingBranch=L556 if (paperSource)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=getExerciseSourceType() file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L26-L31 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=getExercisePaperIds() file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L36-L41 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=getExerciseId() file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L12-L12 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.ExerciseServiceImpl sig=updateExercise(java.lang.Long,java.lang.String,java.util.List,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L69-L74 incomingBranch=L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=getExerciseQuestionnaire() file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L18-L18 incomingBranch=L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=getOpenExercise() file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L22-L22 incomingBranch=L107 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=4 class=com.shy.common.itfc.ExerciseEnable sig=setExerciseId(java.lang.Long) file=xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L16-L16 incomingBranch=L109 if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
