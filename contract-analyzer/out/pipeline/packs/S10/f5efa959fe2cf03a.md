# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::f5efa959fe2cf03a`
- routeId: `f5efa959fe2cf03a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/training/course/update`
- resolvedPath: `/admin/training/course/update`
- controller: `AdminTrainingCourseController`
- handlerSignature: `com.shy.admin.controller.AdminTrainingCourseController#updateCourse(com.shy.db.entity.ZpTrainingCourse,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java`
- handlerSummary: 编辑培训课程
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| course | body | com.shy.db.entity.ZpTrainingCourse | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（27 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L296`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L298`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L311`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L296`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L298`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L311`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_continue_education, xhy_fee_type, xhy_point_relation, xhy_sign_up_fee, xhy_sign_up_info, zp_activity_wxacode, zp_chamber, zp_examination, zp_training_course
- tablesWritten: xhy_point_relation, xhy_sign_up_info, xhy_sign_up_user, xhy_user_attend, zp_activity_wxacode, zp_training_course

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByPrimaryKey(course.getId()) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L295 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=zp_training_course | operation=courseMapper.updateByPrimaryKeySelective(course) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L317 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=write | sqlOp=UPDATE | table=zp_training_course | operation=courseMapper.updateClassHourYearById(dbCourse.getId(),dbCourse.getShId(),course.getClassHourYear()) | branch=L320 if (course.getTrainingType() != null) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L321 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L43-45
- #4 | kind=write | sqlOp=UPDATE | table=zp_training_course | operation=courseMapper.updateCourseEndTimeById(course.getId(),course.getEndTime(),course.getExaminationId()) | branch=L328 if (course.getEndTime() == null) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L388 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L39-41
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExample(example) | branch=L336 if (course.getSignUpInfo() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L147 | via=SelectByExampleMapper.selectByExample
- #6 | kind=write | sqlOp=DML | table=xhy_sign_up_info | operation=signUpInfoMapper.updateByPrimaryKey(info) | branch=L336 if (course.getSignUpInfo() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433 | via=UpdateByPrimaryKeyMapper.updateByPrimaryKey
- #7 | kind=write | sqlOp=DML | table=xhy_point_relation | operation=pointRelationMapper.insertSelective(relation) | branch=L607 if (relation == null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=write | sqlOp=DML | table=xhy_point_relation | operation=pointRelationMapper.updateByPrimaryKeySelective(relation) | branch=L613 if (!relation.getPointRuleId().equals(pointRuleId)) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=write | sqlOp=UPDATE | table=xhy_user_attend | operation=userAttendMapper.updateTime(shId,subjectType,subjectId,startTime,endTime) | branch=L378 if (!Objects.equals(course.getPublishTime(),dbCourse.getPublishTime()) || !Objects.equals(course.getEndT...) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L55-61
- #10 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | branch=L336 if (course.getSignUpInfo() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L241 | via=dao-method-heuristic
- #11 | kind=write | sqlOp=UPDATE | table=xhy_sign_up_user | operation=signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays()) | branch=L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays())) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L60-75 | dynamicTags=choose/otherwise/when
- #12 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_sign_up_info | operation=signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays()) | branch=L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays())) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L60-75 | dynamicTags=choose/otherwise/when
- #13 | kind=write | sqlOp=DML | table=xhy_sign_up_info | operation=signUpInfoMapper.updateByPrimaryKeySelective(signUpInfo) | branch=L336 if (course.getSignUpInfo() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L309 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #14 | kind=write | sqlOp=UPDATE | table=xhy_sign_up_info | operation=signUpInfoMapper.setNullField(signUpInfo) | branch=L311 if (clearNullFields && (signUpInfo.getRegistrationLimit() == null || signUpInfo.getMultiRegisterLimit() ...) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L315 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L40-59 | dynamicTags=if
- #15 | kind=write | sqlOp=UPDATE | table=xhy_sign_up_info | operation=signUpInfoMapper.clearRegPayTime(signUpInfo.getId(),signUpInfo.getShId()) | branch=L319 if (clearRegPayTime && signUpInfo.getId() != null && signUpInfo.getShId() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L320 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L76-84
- #16 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | branch=L336 if (course.getSignUpInfo() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=write | sqlOp=UPDATE | table=xhy_point_relation | operation=pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType()) | branch=L596 if (userPointEnum != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597 | xmlEvidence=xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointRelationMapper.xml#L17-23
- #18 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L603 else !(pointRuleId == null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #19 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L265 if (certAwardCondition == 3) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=trainingCourseMapper.selectByPrimaryKey(subjectId) | branch=L37 if (Objects.equals(signUpType,SignUpTypeEnum.TRAINING.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L39 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKey(subjectId) | branch=L49 if (Objects.equals(signUpType,SignUpTypeEnum.EXAM.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L51 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #22 | kind=read | sqlOp=SELECT | table=xhy_continue_education | operation=continueEducationMapper.selectByExampleLimitOne(example) | branch=L60 if (Objects.equals(signUpType,SignUpTypeEnum.CONTINUE_EDUCATION.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L64 | via=dao-method-heuristic
- #23 | kind=read | sqlOp=SELECT | table=zp_activity_wxacode | operation=codeMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L63 | via=dao-method-heuristic
- #24 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #25 | kind=write | sqlOp=DML | table=zp_activity_wxacode | operation=codeMapper.insertSelective(wxCode) | branch=L151 if (wxCode.getId() == null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L81 | via=InsertSelectiveMapper.insertSelective
- #26 | kind=write | sqlOp=DML | table=zp_activity_wxacode | operation=codeMapper.updateByPrimaryKeySelective(wxCode) | branch=L151 else !(wxCode.getId() == null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L86 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #27 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=feeMapper.getFeeBySuIdWithTypeInfo(shId,suId) | branch=L353 if (signUpInfo.getId() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L34 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L35-43
- #28 | kind=read | sqlOp=SELECT | table=xhy_fee_type | operation=feeMapper.getFeeBySuIdWithTypeInfo(shId,suId) | branch=L353 if (signUpInfo.getId() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L34 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L35-43

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dbCourse == null,"未找到课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L296
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(dbCourse.getShId(),course.getShId()),"未找到课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L298
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(Boolean.TRUE.equals(course.getDeleted()),"删除课程请使用删除接口") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L311
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L336 if (course.getSignUpInfo() != null) | snippet=AssertUtils.error(currentSignUpInfos.size() != 1,"未找到课程报名配置") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L342
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(trainingType != null && !TrainingTypeEnum.isValid(trainingType),"培训类型不正确") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L395
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(trainingType != null && TrainingTypeEnum.CONTINUE_EDUCATION.getType().equals(trainingType) && classHourYear == null,"继续教育请选择学时年度") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L397
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!ClassHourYearUtils.isValid(classHourYear),"学时年度不正确") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L400
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L349 if (effectiveCondition != null) | snippet=AssertUtils.error(certAwardCondition == null || certAwardCondition < 0 || certAwardCondition > 2,"培训自动发证条件不正确") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L404
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L349 if (effectiveCondition != null) | snippet=AssertUtils.error(certAwardCondition == 2 && (examinationId == null || examinationId <= 0),"未关联考试时不能选择考试通过后发证") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L406
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L336 if (course.getSignUpInfo() != null) | snippet=AssertUtils.error(signUpInfo == null || signUpInfo.getId() == null,"报名信息不存在") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L234
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L336 if (course.getSignUpInfo() != null) | snippet=AssertUtils.error(original == null,shId == null ? "报名信息不存在" : "报名信息不存在或不属于当前协会") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L242
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L243 if (signUpInfo.getType() != null) | snippet=AssertUtils.error(!Objects.equals(signUpInfo.getType(),original.getType()),"报名信息不存在") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L244
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L246 if (signUpInfo.getSubjectId() != null) | snippet=AssertUtils.error(!Objects.equals(signUpInfo.getSubjectId(),original.getSubjectId()),"报名信息不存在") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L247
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L262 if (certAwardCondition != null) | snippet=AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 3,"活动自动发证条件不正确") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L263
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L265 if (certAwardCondition == 3) | snippet=AssertUtils.error(activity == null || !Integer.valueOf(1).equals(activity.getNeedSign()),"未开启签到时不能选择签到成功后自动发证") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L268
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L274 if (certAwardCondition != null) | snippet=AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 2,"培训自动发证条件不正确") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L275
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L277 if (certAwardCondition == 2) | snippet=AssertUtils.error(course == null || course.getExaminationId() == null || course.getExaminationId() <= 0,"未关联考试时不能选择考试通过后发证") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L280
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(shId == null || type == null || subjectId == null,"生成二维码参数不能为空") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L106
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(chamber == null,"未找到协会信息") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L117
- #20 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L147 if (includeCheckInCode && StringUtils.isBlank(wxCode.getCheckInCode())) | snippet=new BizException("打卡二维码生成失败，请稍后重试") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L148
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L49 if (start == null || end == null) | snippet=new ValidateException("报名时段需同时填写开始和结束时间！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L50
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L54 if (!startTime.isBefore(endTime)) | snippet=new ValidateException("报名时段的结束时间必须晚于开始时间！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L55
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L336 if (course.getSignUpInfo() != null) | snippet=AssertUtils.error(signUpInfo.getGroupPreferType() != 1 && signUpInfo.getGroupPreferType() != 2,"团购优惠类型不正确") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L340
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L336 if (course.getSignUpInfo() != null) | snippet=AssertUtils.error(signUpInfo.getGroupDiscountNum() < 2,"团购人数不能小于2") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L342
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L353 if (signUpInfo.getId() != null) | snippet=AssertUtils.error(ticketFee.getGroupFee() == null,"开启团购价格后，票种团购价不能为空") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L360
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L353 if (signUpInfo.getId() != null) | snippet=AssertUtils.error(ticketFee.getGroupFee().compareTo(BigDecimal.ZERO) < 0,"票种团购价不能小于0") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L361
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L336 if (course.getSignUpInfo() != null) | snippet=AssertUtils.error(signUpInfo.getGroupDiscount().compareTo(BigDecimal.ZERO) < 0 || signUpInfo.getGroupDiscount().compareTo(BigDecimal.TEN) > 0,"团购折扣必须在0到10之间") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L374
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L104 if (!TIME_PATTERN.matcher(value).matches()) | snippet=new ValidateException("报名时段的" + label + "时间格式不正确，应为 HH:mm！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L105

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.TrainingServiceImpl | method=updateCourse(com.shy.db.entity.ZpTrainingCourse) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L293
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SignUpInfoServiceImpl | method=updateById(com.shy.db.entity.XhySignUpInfo,java.lang.Integer) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L218
- tx#3 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.ActivityWxacodeServiceImpl | method=genCode(java.lang.Integer,java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L97
- tx#4 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.ActivityWxacodeServiceImpl | method=genCode(java.lang.Integer,java.lang.Integer,java.lang.Long,boolean) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L103

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | branch=L232 if (StringUtils.isBlank(wxCode.getActivityWxacode())) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | branch=L232 if (StringUtils.isBlank(wxCode.getActivityWxacode())) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L232 if (StringUtils.isBlank(wxCode.getActivityWxacode())) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L232 if (StringUtils.isBlank(wxCode.getActivityWxacode())) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L232 if (StringUtils.isBlank(wxCode.getActivityWxacode())) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L232 if (StringUtils.isBlank(wxCode.getActivityWxacode())) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L232 if (StringUtils.isBlank(wxCode.getActivityWxacode())) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=63 | reason=LLM 源码切片仅保留前 24/63 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_training_course ← operation=courseMapper.updateByPrimaryKeySelective(course) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L317
- 表 zp_training_course ← operation=courseMapper.updateClassHourYearById(dbCourse.getId(),dbCourse.getShId(),course.getClassHourYear()) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L321；branch=L320 if (course.getTrainingType() != null)
- 表 zp_training_course ← operation=courseMapper.updateCourseEndTimeById(course.getId(),course.getEndTime(),course.getExaminationId()) callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L388；branch=L328 if (course.getEndTime() == null)
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.updateByPrimaryKey(info) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L433；branch=L336 if (course.getSignUpInfo() != null)
- 表 xhy_point_relation ← operation=pointRelationMapper.insertSelective(relation) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612；branch=L607 if (relation == null)
- 表 xhy_point_relation ← operation=pointRelationMapper.updateByPrimaryKeySelective(relation) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615；branch=L613 if (!relation.getPointRuleId().equals(pointRuleId))
- 表 xhy_user_attend ← operation=userAttendMapper.updateTime(shId,subjectType,subjectId,startTime,endTime) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L122；branch=L378 if (!Objects.equals(course.getPublishTime(),dbCourse.getPublishTime()) || !Objects.equals(course.getEndT...)
- 表 xhy_sign_up_user ← operation=signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(),signUpInfo.getValidDays()) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L305；branch=L304 if (!Objects.equals(signUpInfo.getValidDays(),original.getValidDays()))
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.updateByPrimaryKeySelective(signUpInfo) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L309；branch=L336 if (course.getSignUpInfo() != null)
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.setNullField(signUpInfo) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L315；branch=L311 if (clearNullFields && (signUpInfo.getRegistrationLimit() == null || signUpInfo.getMultiRegisterLimit() ...)
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.clearRegPayTime(signUpInfo.getId(),signUpInfo.getShId()) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L320；branch=L319 if (clearRegPayTime && signUpInfo.getId() != null && signUpInfo.getShId() != null)
- 表 xhy_point_relation ← operation=pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType()) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597；branch=L596 if (userPointEnum != null)
- 表 zp_activity_wxacode ← operation=codeMapper.insertSelective(wxCode) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L81；branch=L151 if (wxCode.getId() == null)
- 表 zp_activity_wxacode ← operation=codeMapper.updateByPrimaryKeySelective(wxCode) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L86；branch=L151 else !(wxCode.getId() == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 24 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminTrainingCourseController sig=updateCourse(com.shy.db.entity.ZpTrainingCourse,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminTrainingCourseController.java#L185-L193 incomingBranch=None
```java
 185:     @PostMapping("course/update")
 186:     @Operation(summary="编辑培训课程", description = "publishStatus 支持：0下线 1上线 2私密")
 187:     public Object updateCourse(@Validated(Valid.Update.class) @RequestBody ZpTrainingCourse course,
 188:                                @LoginInfo XhyPrincipal principal) {
 189:         // 协会取登录主体：Service 按库校验课程归属，不接收请求体里的 shId
 190:         course.setShId(principal.getShId());
 191:         trainingService.updateCourse(course);
 192:         return ResponseUtil.ok();
 193:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.TrainingServiceImpl sig=updateCourse(com.shy.db.entity.ZpTrainingCourse) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L292-L385 incomingBranch=None
```java
 292:     @Override
 293:     @Transactional(rollbackFor = Exception.class)
 294:     public void updateCourse(ZpTrainingCourse course) {
 295:         ZpTrainingCourse dbCourse = courseMapper.selectByPrimaryKey(course.getId());
 296:         AssertUtils.error(dbCourse == null, "未找到课程！");
 297:         // 归属按库校验：course.shId 由 controller 用登录态覆盖，课程不属于登录协会时一律按「未找到」拒绝
 298:         AssertUtils.error(!Objects.equals(dbCourse.getShId(), course.getShId()), "未找到课程！");
 299:         // 租户列不允许由保存接口改（校验通过即相等，置空后 selective 更新跳过该列）
 300:         course.setShId(null);
 301: 
 302:         // 学时年度只有继续教育才有：常规培训保存时清空年度（请求未带类型时不动，兼容旧前端）
 303:         if (TrainingTypeEnum.NORMAL.getType().equals(course.getTrainingType())) {
 304:             course.setClassHourYear(null);
 305:         }
 306:         validateTrainingTypeAndYear(course.getTrainingType(), course.getClassHourYear());
 307:         // 引用关系不能由课程保存直接改：置空后 selective 更新会跳过该列，保留库里已有引用
 308:         course.setContentSourceId(null);
 309:         // 软删标记只能由删除接口写：直接拒绝而非静默忽略——编辑接口写 deleted 会整段绕过 delete() 里的
 310:         // 内容引用校验与报名、二维码、积分等清理，静默忽略又会让没升级的旧前端误以为「已删除」
 311:         AssertUtils.error(Boolean.TRUE.equals(course.getDeleted()), "删除课程请使用删除接口");
 312:         course.setDeleted(null);
 313:         if (course.getTagId() != null) {
 314:             course.setTagId(CommonUtil.normalizeCsvIds(course.getTagId()));
 315:         }
 316:         course.setUpdateTime(new Date());
 317:         courseMapper.updateByPrimaryKeySelective(course);
 318:         // 年度可清空：selective 会跳过 null，需显式 SET 才能把年度改回空（否则永远改不回通用学时）。
 319:         // 只有请求带了培训类型（新版 console 必带）才写年度：旧客户端不传类型时不应把已配年度清空
 320:         if (course.getTrainingType() != null) {
 321:             courseMapper.updateClassHourYearById(dbCourse.getId(), dbCourse.getShId(), course.getClassHourYear());
 322:         }
 323:         //打包课程无需后续配置
 324:         if (course.getIsPackage()!=null && course.getIsPackage()) {
 325:             return;
 326:         }
 327: 
 328:         if (course.getEndTime() == null) {
 329:             updateCourseEndTime(course);
 330:         }
 331: 
 332:         Long effectiveExamId = course.getExaminationId() != null
 333:                 ? course.getExaminationId() : dbCourse.getExaminationId();
 334:         boolean unbindingExam = (dbCourse.getExaminationId() != null && dbCourse.getExaminationId() > 0)
 335:                 && (effectiveExamId == null || effectiveExamId <= 0);
 336:         if (course.getSignUpInfo() != null) {
 337:             XhySignUpInfo signUpInfo = course.getSignUpInfo();
 338:             List<XhySignUpInfo> currentSignUpInfos = signUpInfoService.getListBySubjectIds(
 339:                     Collections.singletonList(course.getId()), SignUpTypeEnum.TRAINING.getType())
 340:                     .stream().filter(e -> Objects.equals(e.getShId(), dbCourse.getShId()))
 341:                     .collect(Collectors.toList());
 342:             AssertUtils.error(currentSignUpInfos.size() != 1, "未找到课程报名配置");
 343:             // 传入省略 certAwardCondition 时仍需按库中原配置（含迁移前 NULL 按原考试发证）联合校验，防止解绑考试后残留「考试通过发证(2)」。
 344:             Integer effectiveCondition = signUpInfo.getCertAwardCondition() != null
 345:                     ? signUpInfo.getCertAwardCondition() : currentSignUpInfos.get(0).getCertAwardCondition();
 346:             if (effectiveCondition == null && unbindingExam) {
 347:                 effectiveCondition = 2;
 348:             }
 349:             if (effectiveCondition != null) {
 350:                 validateCertAwardCondition(effectiveCondition, effectiveExamId);
 351:             }
 352:             // 报名主键必须取当前课程自己的配置，忽略请求中可被替换的 signUpInfo.id。
 353:             signUpInfo.setId(currentSignUpInfos.get(0).getId());
 354:             signUpInfo.setShId(dbCourse.getShId());
 355:             signUpInfo.setSubjectId(course.getId());
 356:             signUpInfo.setType(SignUpTypeEnum.TRAINING.getType());
 357:             signUpInfo.setTitle(course.getTitle());
 358:             signUpInfo.setCertId(course.getCertId());
 359:             signUpInfoService.updateById(signUpInfo, dbCourse.getShId());
 360:             signUpInfoService.updateTime(signUpInfo.getId(), signUpInfo.getStartTime(), signUpInfo.getEndTime());
 361:             //积分规则
 362:             userPointService.addPointRelation(signUpInfo.getPointRuleId(), course.getId(), UserPointEnum.ONLINE_CLASS_ROOM);
 363:         } else if (!Boolean.TRUE.equals(dbCourse.getIsPackage())
 364:                 && course.getExaminationId() != null && course.getExaminationId() <= 0) {
 365:             List<XhySignUpInfo> currentSignUpInfos = signUpInfoService.getListBySubjectIds(
 366:                     Collections.singletonList(course.getId()), SignUpTypeEnum.TRAINING.getType())
 367:                     .stream().filter(e -> Objects.equals(e.getShId(), dbCourse.getShId()))
 368:                     .collect(Collectors.toList());
 369:             if (!currentSignUpInfos.isEmpty()) {
 370:                 Integer currentCondition = currentSignUpInfos.get(0).getCertAwardCondition();
 371:                 if (Integer.valueOf(2).equals(currentCondition) || (currentCondition == null && unbindingExam)) {
 372:                     validateCertAwardCondition(2, effectiveExamId);
 373:                 }
 374:             }
 375:         }
 376: 
 377:         if(course.getPublishTime() != null || course.getEndTime() != null){
 378:             if(!Objects.equals(course.getPublishTime(), dbCourse.getPublishTime()) || !Objects.equals(course.getEndTime(), dbCourse.getEndTime())){
 379:                 userAttendWriteService.updateTime(dbCourse.getShId(), UserAttendSubjectTypeEnum.TRAINING.getType()
 380:                         , dbCourse.getId(), course.getPublishTime(), course.getEndTime());
 381:             }
 382:         }
 383:         // 与活动对齐：保存时确保报名二维码已生成（已有则 genCode 内直接返回）
 384:         wxacodeService.genCode(dbCourse.getShId(), WxCodeTypeEnum.WX_CODE_COURSE.getKey(), course.getId());
 385:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.TrainingServiceImpl sig=validateTrainingTypeAndYear(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L391-L401 incomingBranch=None
```java
 391:     /**
 392:      * 课程培训类型/学时年度校验：类型只能 1/2；继续教育必须选学时年度；年度非空需不小于 2000（不限制未来年度）。
 393:      */
 394:     private void validateTrainingTypeAndYear(Integer trainingType, Integer classHourYear) {
 395:         AssertUtils.error(trainingType != null && !TrainingTypeEnum.isValid(trainingType), "培训类型不正确");
 396:         // 继续教育必须有学时年度：年度决定学时归属和学时证书申请，未选不允许落库（页面侧已标必选，这里兜底）
 397:         AssertUtils.error(trainingType != null && TrainingTypeEnum.CONTINUE_EDUCATION.getType().equals(trainingType)
 398:                 && classHourYear == null, "继续教育请选择学时年度");
 399:         // 年度边界统一走 ClassHourYearUtils（空值=通用学时，合法），与学时/导入校验保持一致
 400:         AssertUtils.error(!ClassHourYearUtils.isValid(classHourYear), "学时年度不正确");
 401:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.TrainingServiceImpl sig=updateCourseEndTime(com.shy.db.entity.ZpTrainingCourse) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L387-L389 incomingBranch=L328 if (course.getEndTime() == null)
```java
 387:     private void updateCourseEndTime(ZpTrainingCourse course) {
 388:         courseMapper.updateCourseEndTimeById(course.getId(), course.getEndTime(), course.getExaminationId());
 389:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getListBySubjectIds(java.util.List,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L139-L148 incomingBranch=L336 if (course.getSignUpInfo() != null)
```java
 139:     @Override
 140:     public List<XhySignUpInfo> getListBySubjectIds(List<?> subjectIds, int type) {
 141:         if (subjectIds.isEmpty()) {
 142:             return new ArrayList<>(0);
 143:         }
 144:         ZPExample example = new ZPExample(XhySignUpInfo.class);
 145:         example.or().andIn("subjectId", subjectIds).andEqualTo("type", type)
 146:                 .andEqualTo("deleted", 0);
 147:         return signUpInfoMapper.selectByExample(example);
 148:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.TrainingServiceImpl sig=validateCertAwardCondition(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L403-L409 incomingBranch=L349 if (effectiveCondition != null)
```java
 403:     private void validateCertAwardCondition(Integer certAwardCondition, Long examinationId) {
 404:         AssertUtils.error(certAwardCondition == null || certAwardCondition < 0 || certAwardCondition > 2,
 405:                 "培训自动发证条件不正确");
 406:         AssertUtils.error(certAwardCondition == 2
 407:                         && (examinationId == null || examinationId <= 0),
 408:                 "未关联考试时不能选择考试通过后发证");
 409:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=updateById(com.shy.db.entity.XhySignUpInfo,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L217-L221 incomingBranch=L336 if (course.getSignUpInfo() != null)
```java
 217:     @Override
 218:     @Transactional(rollbackFor = Exception.class)
 219:     public void updateById(XhySignUpInfo signUpInfo, Integer shId) {
 220:         doUpdateById(signUpInfo, shId, true);
 221:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=updateTime(java.lang.Long,java.util.Date,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L428-L434 incomingBranch=L336 if (course.getSignUpInfo() != null)
```java
 428:     @Override
 429:     public void updateTime(Long subjectId, Date startTime, Date endTime) {
 430:         XhySignUpInfo info = getSignUpInfoById(subjectId);
 431:         info.setStartTime(startTime);
 432:         info.setEndTime(endTime);
 433:         signUpInfoMapper.updateByPrimaryKey(info);
 434:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.UserPointServiceImpl sig=addPointRelation(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L601-L618 incomingBranch=L336 if (course.getSignUpInfo() != null)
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

### [10] role=service depth=2 class=com.shy.db.service.impl.UserAttendWriteServiceImpl sig=updateTime(java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.Date,java.util.Date) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L119-L126 incomingBranch=L378 if (!Objects.equals(course.getPublishTime(),dbCourse.getPublishTime()) || !Objects.equals(course.getEndT...)
```java
 119:     @Override
 120:     public void updateTime(Integer shId, Integer subjectType, Long subjectId, Date startTime, Date endTime) {
 121:         try {
 122:             userAttendMapper.updateTime(shId, subjectType, subjectId, startTime, endTime);
 123:         } catch (Exception e) {
 124:             log.error("updateTime:", e);
 125:         }
 126:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.ActivityWxacodeServiceImpl sig=genCode(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L90-L101 incomingBranch=None
```java
  90:     /**
  91:      * 根据业务类型生成对应的二维码
  92:      * @param shId 协会id
  93:      * @param type 业务类型
  94:      * @param subjectId 业务id
  95:      * @return
  96:      */
  97:     @DataSource(DataSourceType.WRITE)
  98:     @Override
  99:     public TkActivityWxacode genCode(Integer shId, Integer type, Long subjectId) {
 100:         return genCode(shId, type, subjectId, false);
 101:     }
```

### [12] role=other depth=3 class=com.shy.common.util.ClassHourYearUtils sig=isValid(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/ClassHourYearUtils.java#L15-L21 incomingBranch=None
```java
  15:     /**
  16:      * 年度是否合法：空值合法（表示通用学时），非空须不小于 2000。
  17:      * 不限制未来年度：业务允许提前数年配置课程/学时，上界写死反而挡住正常配置。
  18:      */
  19:     public static boolean isValid(Integer classHourYear) {
  20:         return classHourYear == null || classHourYear >= MIN_CLASS_HOUR_YEAR;
  21:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=doUpdateById(com.shy.db.entity.XhySignUpInfo,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L233-L322 incomingBranch=L336 if (course.getSignUpInfo() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=L336 if (course.getSignUpInfo() != null)
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.UserPointServiceImpl sig=clearPointRelation(java.lang.Long,com.shy.common.enums.UserPointEnum) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L594-L599 incomingBranch=L603 if (pointRuleId == null)
```java
 594:     @Override
 595:     public void clearPointRelation(Long subjectId, UserPointEnum userPointEnum) {
 596:         if (userPointEnum != null) {
 597:             pointRelationMapper.clearPointRelation(subjectId, userPointEnum.getAutoType());
 598:         }
 599:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.UserPointServiceImpl sig=findBySubjectId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584 incomingBranch=L603 else !(pointRuleId == null)
```java
 578:     @Override
 579:     public XhyPointRelation findBySubjectId(Long subjectId, Integer subjectType) {
 580:         ZPExample example = new ZPExample(XhyPointRelation.class);
 581:         example.and().andEqualTo("subjectId", subjectId)
 582:                 .andEqualTo("subjectType", subjectType).andEqualTo("deleted", false);
 583:         return pointRelationMapper.selectByExampleLimitOne(example);
 584:     }
```

### [17] role=service depth=3 class=com.shy.db.service.impl.ActivityWxacodeServiceImpl sig=genCode(java.lang.Integer,java.lang.Integer,java.lang.Long,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L103-L158 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=component depth=4 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=getSignUpInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40 incomingBranch=L265 if (certAwardCondition == 3)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=4 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getNeedSign() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L71-L73 incomingBranch=L265 if (certAwardCondition == 3)
```java
  71:     public Integer getNeedSign() {
  72:         return needSign;
  73:     }
```

### [20] role=component depth=4 class=com.shy.db.service.impl.TrainingSignUpReadSpiImpl sig=getSubjectTimeRange(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L32-L68 incomingBranch=L277 if (certAwardCondition == 2)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=4 class=com.shy.db.spi.training.TrainingSignUpBo sig=getExaminationId() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/training/TrainingSignUpBo.java#L36-L38 incomingBranch=L277 if (certAwardCondition == 2)
```java
  36:     public Long getExaminationId() {
  37:         return examinationId;
  38:     }
```

### [22] role=other depth=4 class=com.shy.db.util.RegPayTimeUtils sig=assertValidConfig(com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L34-L60 incomingBranch=L336 if (course.getSignUpInfo() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=normalizeGroupDiscount(com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L324-L376 incomingBranch=L336 if (course.getSignUpInfo() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.ActivityWxacodeServiceImpl sig=selectByTypeAndSubjectId(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L56-L64 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
