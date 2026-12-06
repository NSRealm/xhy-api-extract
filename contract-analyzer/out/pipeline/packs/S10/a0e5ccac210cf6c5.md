# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a0e5ccac210cf6c5`
- routeId: `a0e5ccac210cf6c5`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/signUp/cancelRequest`
- resolvedPath: `/admin/signUp/cancelRequest`
- controller: `AdminSignUpController`
- handlerSignature: `com.shy.admin.controller.AdminSignUpController#cancelRequest(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java`
- handlerSummary: 取消报名
- handlerDoc: 取消报名
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [aop.admin-operate-log] 管理员操作审计日志（@AdminOperateLog / @OperateLogParam）；evidence: `xhy-common/src/main/java/com/shy/common/interceptor/OperateLog/AdminOperateLogInterceptor.java#L37-L69`、`xhy-common/src/main/java/com/shy/common/annotation/AdminOperateLog.java#L18-L22`、`xhy-common/src/main/java/com/shy/common/annotation/OperateLogParam.java#L16-L19`、`xhy-common/src/main/java/com/shy/common/enums/AdminOperateEnum.java#L12-L81`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| requestId | queryOrForm | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（42 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L42`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4141`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4144`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L42`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4141`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4144`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_continue_education, xhy_fee_type, xhy_form_answer, xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_sign_request_fee, xhy_sign_up_code, xhy_sign_up_fee, xhy_sign_up_info, xhy_sign_up_request, xhy_sign_up_user, xhy_user, xhy_user_attend, xhy_voucher_record, zp_examination, zp_pay_mch, zp_pay_notify, zp_training_course
- tablesWritten: xhy_form_answer, xhy_pay_log, xhy_sign_up_code, xhy_sign_up_request, xhy_sign_up_user, xhy_user_attend, xhy_voucher, xhy_voucher_record, zp_invoice_record, zp_pay_notify

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=requestMapper.selectByPrimaryKeyWithTenant(requestId,shId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L412 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=signUpRequestMapper.selectByIdForUpdate(requestId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4157 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L44-51
- #3 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByPrimaryKey(notifyId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByIdForUpdate(notifyId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L518 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L359-364
- #5 | kind=write | sqlOp=DML | table=xhy_sign_up_request | operation=requestMapper.updateByPrimaryKeySelective(request) | branch=L4193 else !(!needAudit) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #6 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=requestMapper.selectByPrimaryKey(requestId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L90 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | branch=L4174 if (userId != -1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) | branch=L4182 if (payNotify.getPayStatus() == 1) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.logicDeleteById(id) | branch=L4182 else !(payNotify.getPayStatus() == 1) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L177 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=xhy_sign_up_code | operation=codeMapper.selectByPrimaryKey(codeId) | branch=L94 if (request.getCodeId() > 0 && isCompanyCode) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L122 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByExample(example) | branch=L4174 if (userId != -1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L55 | via=SelectByExampleMapper.selectByExample
- #12 | kind=write | sqlOp=DML | table=xhy_sign_up_user | operation=signUpUserMapper.updateByExampleSelective(record,example) | branch=L4193 if (!needAudit) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L228 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #13 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByExample(example) | branch=L233 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus() || registerStatus == RegistrationStatus...) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L235 | via=SelectByExampleMapper.selectByExample
- #14 | kind=write | sqlOp=DML | table=xhy_sign_up_code | operation=codeMapper.updateByPrimaryKeySelective(signUpCode) | branch=L2340 if ((request.getCode() != null || request.getCodeId() > 0) && isCompanyCode) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L942 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #15 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByExampleLimitOne(example) | branch=L4193 if (!needAudit) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2376 | via=dao-method-heuristic
- #16 | kind=read | sqlOp=SELECT | table=xhy_sign_request_fee | operation=requestFeeMapper.selectByExample(example) | branch=L4174 if (userId != -1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L57 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=feeMapper.getOnlineFeeBySuIdWithTypeInfo(shId,suId) | branch=L4174 if (userId != -1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L42 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L44-53
- #18 | kind=read | sqlOp=SELECT | table=xhy_fee_type | operation=feeMapper.getOnlineFeeBySuIdWithTypeInfo(shId,suId) | branch=L4174 if (userId != -1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpFeeQuerySupport.java#L42 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L44-53
- #19 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExample(example) | branch=L233 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus() || registerStatus == RegistrationStatus...) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L136 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=xhy_voucher_record | operation=voucherRecordMapper.selectByExample(example) | branch=L4193 if (!needAudit) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L555 | via=SelectByExampleMapper.selectByExample
- #21 | kind=write | sqlOp=UPDATE | table=xhy_voucher | operation=voucherMapper.recoverVoucherQuantity(voucherId,recoverNum) | branch=L4193 if (!needAudit) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L61-67
- #22 | kind=write | sqlOp=DML | table=xhy_voucher_record | operation=voucherRecordMapper.updateByExampleSelective(record,example) | branch=L4193 if (!needAudit) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L587 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #23 | kind=write | sqlOp=DML | table=xhy_pay_log | operation=payLogMapper.insertSelective(payLog) | branch=L382 if (payLog == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037 | via=InsertSelectiveMapper.insertSelective
- #24 | kind=write | sqlOp=DML | table=xhy_pay_log | operation=payLogMapper.updateByPrimaryKeySelective(payLog) | branch=L387 if (payLog != null && payLog.getStatus() == 0) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #25 | kind=read | sqlOp=SELECT | table=zp_pay_mch | operation=payMchMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #26 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByExample(example) | branch=L230 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L100 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4193 if (!needAudit) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #28 | kind=write | sqlOp=DML | table=xhy_user_attend | operation=userAttendMapper.updateByExampleSelective(attend,example) | branch=L257 if (subjectType != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L405 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #29 | kind=write | sqlOp=DML | table=zp_invoice_record | operation=invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord) | branch=L377 if (!isPart) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #30 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L4193 if (!needAudit) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #31 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L202 if (Objects.equals(signUpInfo.getType(),SignUpTypeEnum.ACTIVITY.getType())) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #32 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=trainingCourseMapper.selectByPrimaryKey(subjectId) | branch=L37 if (Objects.equals(signUpType,SignUpTypeEnum.TRAINING.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L39 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #33 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKey(subjectId) | branch=L49 if (Objects.equals(signUpType,SignUpTypeEnum.EXAM.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L51 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #34 | kind=read | sqlOp=SELECT | table=xhy_continue_education | operation=continueEducationMapper.selectByExampleLimitOne(example) | branch=L60 if (Objects.equals(signUpType,SignUpTypeEnum.CONTINUE_EDUCATION.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L64 | via=dao-method-heuristic
- #35 | kind=write | sqlOp=DML | table=xhy_user_attend | operation=userAttendMapper.batchInsertSelectiveWithoutGeneratedKeys(attends) | branch=L230 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381 | via=dao-method-heuristic
- #36 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=xhyGlobalConfigMapper.selectByPrimaryKey(shId) | branch=L265 if (needUpdateForm) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #37 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1275 if (CommonUtil.collectionIsNotNull(answerList)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #38 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #39 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #40 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.selectByExample(example) | branch=L230 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L126 | via=SelectByExampleMapper.selectByExample
- #41 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #42 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #43 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #44 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #45 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #46 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #47 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L3260 if (updateUserInfo) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L41 if (request == null) | snippet=new ValidateException("报名请求不存在！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L42
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4140 if (snapshot == null || Boolean.TRUE.equals(snapshot.getDeleted())) | snippet=new ValidateException("未找到报名记录！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4141
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4143 if (!snapshot.getUserId().equals(userId) && userId != -1) | snippet=new ValidateException("没有取消报名的权限！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4144
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4150 if (Objects.equals(snapshot.getCancelStatus(),0) && userId != -1) | snippet=new ValidateException("取消申请正在审核中，请勿重复提交！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4151
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4158 if (request == null || Boolean.TRUE.equals(request.getDeleted())) | snippet=new ValidateException("未找到报名记录！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4159
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4161 if (!request.getUserId().equals(userId) && userId != -1) | snippet=new ValidateException("没有取消报名的权限！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4162
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4167 if (Objects.equals(request.getCancelStatus(),0) && userId != -1) | snippet=new ValidateException("取消申请正在审核中，请勿重复提交！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4168
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4170 if (!Objects.equals(request.getPyId(),snapshot.getPyId())) | snippet=new ValidateException("报名支付状态已变化，请重试！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4172
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L4174 if (userId != -1) | snippet=AssertUtils.error(signUpInfo == null,"未找到报名配置！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4224
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L4229 if (payNotify != null && Objects.equals(payNotify.getPayType(),PayTypeEnum.OFFLINE_PAY.getPayType()) && ...) | snippet=AssertUtils.error(checked,"报名人员已签到，无法取消！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4233
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L4174 if (userId != -1) | snippet=AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanCancel()),"当前报名不支持取消！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4236
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L4174 if (userId != -1) | snippet=AssertUtils.error(refundStatus == null || refundStatus != 0,"报名当前退款状态不支持取消！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4238
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L4174 if (userId != -1) | snippet=AssertUtils.error(auditStatus == null || (auditStatus != 0 && auditStatus != 1),"报名当前审核状态不支持取消！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4240
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L4174 if (userId != -1) | snippet=AssertUtils.error(!Objects.equals(request.getCancelStatus(),-2),"报名当前取消状态不支持取消！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4242
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L4244 if (signUpInfo.getStartTime() != null && signUpInfo.getEndTime() != null) | snippet=AssertUtils.error(!now.after(signUpInfo.getStartTime()) || !now.before(signUpInfo.getEndTime()),"不在报名有效期内，无法取消！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4245
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L4174 if (userId != -1) | snippet=AssertUtils.error(checked,"报名人员已签到，无法取消！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4248
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(payHandler == null,"未找到对应订单的支付处理器！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2245
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!payHandler.supportRefund(),"当前订单暂不支持退款！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2246
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L110 if (code == null) | snippet=new ValidateException("二维码不合法!") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L111
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L585 if (payMch == null) | snippet=new ValidateException("未配置支付信息，无法退款！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L586
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L600 if (StringUtils.isBlank(payMch.getPayCert()) && payMch.getType() == 1) | snippet=new ValidateException("未上传支付证书，无法执行退款操作！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L601
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L603 if (StringUtils.isBlank(notify.getTransactionId())) | snippet=new ValidateException("未找到支付记录或非微信交易，无法退款！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L604
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException(e.getErrCodeDes()) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L645
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | snippet=new ValidateException("当前用户已经提交退款申请， 请勿重复提交") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L185 if (post.getBody() == null) | snippet=new ValidateException("华夏银行退款请求无响应，请稍后重试！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L189
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L195 else !("000000".equals(respCode)) | snippet=new ValidateException(decryptBody.getString("respMsg")) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L199
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L147 if ("F".equals(response.get("trans_stat"))) | snippet=new ValidateException(response.get("resp_desc").toString()) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HfPayUtil.java#L148
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L178 if (resJson == null) | snippet=new ValidateException("发起退款失败！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L179
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L182 if (!"000000".equals(respCode)) | snippet=new ValidateException(resJson.getString("result_msg")) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L183
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L67 if (obj == null) | snippet=new ValidateException("发起退款失败！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/YiLingPayUtil.java#L68
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L71 if ("FAIL".equals(obj.getString("result_code"))) | snippet=new ValidateException(obj.getString("result_msg")) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/YiLingPayUtil.java#L72
- #32 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L122 if (decryption == null) | snippet=new ValidateException("华夏银行响应解密失败") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L123
- #34 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L571 if (StringUtils.isBlank(filePath)) | snippet=new ValidateException("获取图片字节数组失败！") | ev=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572
- #35 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #36 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L128 if (CollUtil.isEmpty(businessInfos)) | snippet=new ValidateException("发票信息保存失败，无效的税号！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129
- #37 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L133 if (businessInfo == null) | snippet=new ValidateException("发票信息保存失败，发票抬头错误！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134
- #38 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #39 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #40 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #41 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #42 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #43 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.PayNotifyServiceImpl | method=getByIdForUpdate(java.lang.Integer) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L516
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SignUpRegistrationServiceImpl | method=signUpCancel(com.shy.db.entity.XhySignUpRequest,java.lang.Long) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2276
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.pay.handler.AbstractPayHandler | method=doRefund(com.shy.db.entity.TkPayNotify) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L360
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.pay.handler.AbstractPayHandler | method=autoRefund(com.shy.db.entity.TkPayNotify) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L554
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.VoucherServiceImpl | method=recoverVoucherRecord(java.lang.Long,java.util.List,java.lang.Long) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L518
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(Constants.SIGN_REQUEST + request.getId()) | branch=L4193 if (!needAudit) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2283
- ev#2 owner=com.shy.common.util.RedisUtil | method=setRemove | snippet=redisUtil.setRemove(Constants.ACTIVITY_DRAW + signUpUser.getSuId(),signUpUser.getDrawNo()) | branch=L2350 if (signUpUser.getDrawNo() > 0) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2351
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L4193 if (!needAudit) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L4193 if (!needAudit) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#7 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new SignUpSceneEvent(SignUpSceneOperateEnum.CANCELED,shId,null,null,users,null)) | branch=L4193 if (!needAudit) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1721
- ev#8 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForSet | snippet=redisTemplate.opsForSet() | branch=L2350 if (signUpUser.getDrawNo() > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L517
- ev#9 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L2350 if (signUpUser.getDrawNo() > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L521
- ev#10 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L2350 if (signUpUser.getDrawNo() > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L521
- ev#11 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.THIRD_REFUND_ID + refundId,notify.getOutTradeNo(),THIRD_REFUND_ID_TTL_SECONDS) | branch=L618 else !(payMch.getType() == 2) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L629
- ev#12 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(TrainingStudentChangedEvent.registrationSucceeded(signUpInfo.getShId(),userIds,signUpInfo.getType())) | branch=L233 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus() || registerStatus == RegistrationStatus...) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1707
- ev#13 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(Constants.REFUND_KEY + subjectId) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2017
- ev#14 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.REFUND_KEY + subjectId,"1",3600) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2023
- ev#15 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#16 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#17 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L618 else !(payMch.getType() == 2) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#18 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L618 else !(payMch.getType() == 2) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#19 owner=org.springframework.data.redis.core.RedisTemplate | method=hasKey | snippet=redisTemplate.hasKey(key) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76
- ev#20 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#21 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#22 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#23 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#24 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#25 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#26 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#27 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#28 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#29 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#30 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#31 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#32 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#33 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#34 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=182 | reason=LLM 源码切片仅保留前 24/182 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_up_request ← operation=requestMapper.updateByPrimaryKeySelective(request) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969；branch=L4193 else !(!needAudit)
- 表 zp_pay_notify ← operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459；branch=L4182 if (payNotify.getPayStatus() == 1)
- 表 zp_pay_notify ← operation=payNotifyMapper.logicDeleteById(id) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L177；branch=L4182 else !(payNotify.getPayStatus() == 1)
- 表 xhy_sign_up_user ← operation=signUpUserMapper.updateByExampleSelective(record,example) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L228；branch=L4193 if (!needAudit)
- 表 xhy_sign_up_code ← operation=codeMapper.updateByPrimaryKeySelective(signUpCode) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L942；branch=L2340 if ((request.getCode() != null || request.getCodeId() > 0) && isCompanyCode)
- 表 xhy_voucher ← operation=voucherMapper.recoverVoucherQuantity(voucherId,recoverNum) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594；branch=L4193 if (!needAudit)
- 表 xhy_voucher_record ← operation=voucherRecordMapper.updateByExampleSelective(record,example) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L587；branch=L4193 if (!needAudit)
- 表 xhy_pay_log ← operation=payLogMapper.insertSelective(payLog) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037；branch=L382 if (payLog == null)
- 表 xhy_pay_log ← operation=payLogMapper.updateByPrimaryKeySelective(payLog) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991；branch=L387 if (payLog != null && payLog.getStatus() == 0)
- 表 xhy_user_attend ← operation=userAttendMapper.updateByExampleSelective(attend,example) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L405；branch=L257 if (subjectType != null)
- 表 zp_invoice_record ← operation=invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269；branch=L377 if (!isPart)
- 表 xhy_user_attend ← operation=userAttendMapper.batchInsertSelectiveWithoutGeneratedKeys(attends) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381；branch=L230 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus())
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 41 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSignUpController sig=cancelRequest(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L315-L327 incomingBranch=None
```java
 315:     /**
 316:      * 取消报名
 317:      */
 318:     @PostMapping("cancelRequest")
 319:     @AdminOperateLog(AdminOperateEnum.CANCEL_SIGN_UP)
 320:     @Operation(summary = "取消报名",parameters = {
 321:             @Parameter(name = "requestId", description = "报名请求的id")
 322:     })
 323:     public Object cancelRequest(@RequestShId Integer shId, @OperateLogParam @RequestParam Long requestId) {
 324:         signUpTenantGuard.requireRequest(requestId, shId);
 325:         signUpUserService.cancelRegistrationAll(requestId, -1L);
 326:         return ResponseUtil.ok();
 327:     }
```

### [2] role=service depth=1 class=com.shy.db.service.support.SignUpTenantGuard sig=requireRequest(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L36-L44 incomingBranch=None
```java
  36:     /**
  37:      * 取当前租户的报名请求，不存在直接报业务异常。
  38:      */
  39:     public void requireRequest(Long requestId, Integer shId) {
  40:         XhySignUpRequest request = signUpRequestService.getByIdAndShId(requestId, shId);
  41:         if (request == null) {
  42:             throw new ValidateException("报名请求不存在！");
  43:         }
  44:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=cancelRegistrationAll(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L729-L732 incomingBranch=None
```java
 729:     @Override
 730:     public void cancelRegistrationAll(Long requestId, Long userId) {
 731:         signUpRegistrationService.cancelRegistrationAll(requestId, userId);
 732:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=getByIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L406-L413 incomingBranch=None
```java
 406:     @Override
 407:     public XhySignUpRequest getByIdAndShId(Long requestId, Integer shId) {
 408:         if (requestId == null || shId == null) {
 409:             return null;
 410:         }
 411:         // 按 id + sh_id 查询，避免只凭 requestId 读到其他协会报名
 412:         return requestMapper.selectByPrimaryKeyWithTenant(requestId, shId);
 413:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=cancelRegistrationAll(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4097-L4107 incomingBranch=None
```java
4097:     @Override
4098:     public void cancelRegistrationAll(Long requestId, Long userId) {
4099:         // 退款要调支付网关（外部 HTTP），按约定前置到事务外先执行：退款成功后才开事务；
4100:         // 退款失败直接抛出，与原「事务回滚」的结果一致（重试时 refund_status 已非 0 会跳过退款）。
4101:         // 注意：本方法必须在「无事务上下文」中调用，否则退款会重新落回外层事务内。
4102:         if (refundBeforeCancel(requestId, userId)) {
4103:             return;
4104:         }
4105:         // 事务内只做取消相关的写库（含订单状态写），不再包含任何外部调用
4106:         transactionTemplate.executeWithoutResult(status -> doCancelRegistrationAll(requestId, userId));
4107:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=refundBeforeCancel(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4109-L4132 incomingBranch=None
```java
4109:     /**
4110:      * 事务外：秘书处发起的「已支付的微信报名」取消，先发起退款。
4111:      * <p>
4112:      * 微信退款需要发 HTTP 到支付网关，放在事务外先执行，避免数据库事务持有行锁等待第三方；
4113:      * 退款失败直接抛出，由调用方重试（重试时 refund_status 已非 0 会自动跳过退款）。
4114:      *
4115:      * @return true 表示已发起退款 —— 复刻原「退款分支直接 return」语义：不写任何报名/订单状态
4116:      */
4117:     private boolean refundBeforeCancel(Long requestId, Long userId) {
4118:         XhySignUpRequest request = signUpRequestService.getRequestWithCode(requestId);
4119:         if (request == null || request.getPyId() == null || request.getPyId() <= 0) {
4120:             return false;
4121:         }
4122:         TkPayNotify payNotify = payNotifyService.getById(request.getPyId());
4123:         boolean isFree = payNotify == null || payNotify.getTotalFee().compareTo(BigDecimal.ZERO) == 0;
4124:         // 与改造前同一判定：有费用 + 已支付 + 微信支付 + 秘书处发起（userId = -1）
4125:         if (isFree || payNotify.getPayStatus() != 1 || payNotify.getPayType() != 1 || userId != -1) {
4126:             return false;
4127:         }
4128:         log.info("秘书处取消报名发起退款（事务外），requestId：{}，pyId：{}", requestId, request.getPyId());
4129:         // 统一走 initiateOrderRefund：幂等（3/5 直接返回）+ supportRefund 校验，避免直连 autoRefund 绕过校验
4130:         signUpPaySpi.initiateOrderRefund(request.getPyId());
4131:         return true;
4132:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=doCancelRegistrationAll(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4134-L4205 incomingBranch=None
```java
4134:     /**
4135:      * 取消报名的写库逻辑（事务内）：原 cancelRegistrationAll 方法体，退款分支已提到事务外。
4136:      */
4137:     private void doCancelRegistrationAll(Long requestId, Long userId) {
4138:         // 先读快照定位支付单，再按“支付单 → 报名请求”的既有顺序加锁，避免与确认到账流程反序死锁。
4139:         XhySignUpRequest snapshot = signUpRequestService.getRequestWithCode(requestId);
4140:         if (snapshot == null || Boolean.TRUE.equals(snapshot.getDeleted())) {
4141:             throw new ValidateException("未找到报名记录！");
4142:         }
4143:         if (!snapshot.getUserId().equals(userId) && userId != -1) {
4144:             throw new ValidateException("没有取消报名的权限！");
4145:         }
4146:         if (Objects.equals(snapshot.getCancelStatus(), 1)) {
4147:             // 重复提交/网络重试按幂等成功处理，不能再扣一次 buyNum 或恢复一次表单计数。
4148:             return;
4149:         }
4150:         if (Objects.equals(snapshot.getCancelStatus(), 0) && userId != -1) {
4151:             throw new ValidateException("取消申请正在审核中，请勿重复提交！");
4152:         }
4153:         TkPayNotify payNotify = snapshot.getPyId() != null && snapshot.getPyId() > 0
4154:                 ? payNotifyService.getByIdForUpdate(snapshot.getPyId()) : null;
4155: 
4156:         // 报名请求行锁串行化重复/并发取消；状态必须在锁内复核。
4157:         XhySignUpRequest request = signUpRequestMapper.selectByIdForUpdate(requestId);
4158:         if (request == null || Boolean.TRUE.equals(request.getDeleted())) {
4159:             throw new ValidateException("未找到报名记录！");
4160:         }
4161:         if (!request.getUserId().equals(userId) && userId != -1) {
4162:             throw new ValidateException("没有取消报名的权限！");
4163:         }
4164:         if (Objects.equals(request.getCancelStatus(), 1)) {
4165:             return;
4166:         }
4167:         if (Objects.equals(request.getCancelStatus(), 0) && userId != -1) {
4168:             throw new ValidateException("取消申请正在审核中，请勿重复提交！");
4169:         }
4170:         if (!Objects.equals(request.getPyId(), snapshot.getPyId())) {
4171:             // 加锁前支付单被其它流程改写，本次锁错对象；提示重试，避免在错误锁下继续取消。
4172:             throw new ValidateException("报名支付状态已变化，请重试！");
4173:         }
4174:         if (userId != -1) {
4175:             assertUserCancelable(request, payNotify);
4176:         }
4177:         boolean isFree = payNotify == null || payNotify.getTotalFee().compareTo(BigDecimal.ZERO) == 0;
4178:         //取消是否需要审核
4179:         boolean needAudit = false;
4180:         if (request.getPyId() > 0 && !isFree) {
4181:             //报名已支付费用，或者已确认到账
4182:             if (payNotify.getPayStatus() == 1) {
4183:                 //订单状态设置为等待退款
4184:                 signUpPaySpi.markWaitRefund(request.getPyId());
4185:                 //用户自己发起的取消，需要审核
4186:                 needAudit = true;
4187:             } else {
4188:                 //不是已支付状态，删除订单
4189:                 signUpPaySpi.deletePayNotify(request.getPyId());
4190:             }
4191:         }
4192:         //不需要审核，直接执行取消逻辑
4193:         if (!needAudit) {
4194:             //进行取消操作
4195:             signUpCancel(request, userId);
4196:         } else {
4197:             //等待秘书处审核取消操作，如果是秘书处操作的直接取消成功
4198:             request.setCancelStatus(userId == -1 ? 1 : 0);
4199:             Date now = new Date();
4200:             // 秘书处操作更新审核时间 用户则不更新审核时间
4201:             request.setAuditTime(userId == -1 ? now : null);
4202:             request.setUpdateTime(now);
4203:             signUpRequestService.updateRequest(request);
4204:         }
4205:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=getRequestWithCode(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L954-L959 incomingBranch=None
```java
 954:     @Override
 955:     public XhySignUpRequest getRequestWithCode(Long requestId) {
 956:         // 实现已下沉到 SignUpRequestQuerySupport（只依赖 mapper），此处保留对外方法做转发：
 957:         // SignUpCertServiceImpl 改为直接依赖支撑类，从而断开 SignUpCertService ⇄ SignUpRequestService 环（#4049 环2）
 958:         return signUpRequestQuerySupport.getRequestWithCode(requestId);
 959:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491 incomingBranch=None
```java
 488:     @Override
 489:     public TkPayNotify getById(Integer notifyId) {
 490:         return payNotifyMapper.selectByPrimaryKey(notifyId);
 491:     }
```

### [10] role=component depth=4 class=com.shy.db.spi.order.SignUpPaySpiImpl sig=initiateOrderRefund(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L77-L85 incomingBranch=None
```java
  77:     @Override
  78:     public void initiateOrderRefund(Integer pyId) {
  79:         TkPayNotify notify = payNotifyService.getById(pyId);
  80:         if (notify == null) {
  81:             return;
  82:         }
  83:         // 统一退款发起：幂等判断 + supportRefund 校验 + 按支付类型分流（均收口在 PayNotifyService）
  84:         payNotifyService.initiateOrderRefund(notify);
  85:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getByIdForUpdate(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L508-L519 incomingBranch=None
```java
 508:     /**
 509:      * 事务内加行锁读取支付单：取消报名与确认到账都要先锁单再判状态，
 510:      * 否则同一秒内两个事务会各自读到「未到账」旧值，出现已删单又被置为到账的交叉状态。
 511:      * <p>
 512:      * 方法名以 get 开头会被读写分离路由判成读库，而 FOR UPDATE 必须落在写库，故显式声明写库；
 513:      * 在已有写事务内调用时切面会直接放行，不会二次切库。
 514:      */
 515:     @Override
 516:     @DataSource(DataSourceType.WRITE)
 517:     public TkPayNotify getByIdForUpdate(Integer notifyId) {
 518:         return payNotifyMapper.selectByIdForUpdate(notifyId);
 519:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=assertUserCancelable(com.shy.db.entity.XhySignUpRequest,com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4207-L4249 incomingBranch=L4174 if (userId != -1)
```java
4207:     /**
4208:      * 用户自助取消必须与配置和现场状态一致；秘书处审批沿用原有管理端权限，不受报名窗口限制。
4209:      */
4210:     private void assertUserCancelable(XhySignUpRequest request, TkPayNotify payNotify) {
4211:         List<XhySignUpUser> signUpUsers = getListByRequestId(request.getId());
4212:         boolean pendingPayUser = signUpUsers.stream().anyMatch(user -> Objects.equals(user.getRegistrationStatus(),
4213:                 RegistrationStatusEnum.AFTER_TO_PAY.getStatus()));
4214:         boolean pendingPayCode = request.getCodeId() != null && request.getCodeId() > 0
4215:                 && hasPositiveRequestFee(request.getId());
4216:         Integer payStatus = payNotify == null
4217:                 ? ((pendingPayUser || pendingPayCode) ? -2 : null)
4218:                 : payNotify.getPayStatus();
4219:         // 与 RegistrationItem.getShowCancelBtn 一致：待支付、对公驳回允许直接取消。
4220:         if (Objects.equals(payStatus, -2) || Objects.equals(payStatus, -4)) {
4221:             return;
4222:         }
4223:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
4224:         AssertUtils.error(signUpInfo == null, "未找到报名配置！");
4225:         boolean checked = signUpUsers.stream()
4226:                 .filter(user -> !Objects.equals(user.getDeleted(), 1))
4227:                 .anyMatch(user -> Objects.equals(user.getCheckStatus(), 1));
4228:         // 未签到的对公待审核/未到账订单若所选票种已下线或删除，允许直接取消以便重新选票报名，不受取消开关和报名窗口限制。
4229:         if (payNotify != null
4230:                 && Objects.equals(payNotify.getPayType(), PayTypeEnum.OFFLINE_PAY.getPayType())
4231:                 && (Objects.equals(payStatus, 0) || Objects.equals(payStatus, -3))
4232:                 && hasOfflineRequestFee(request.getId(), signUpInfo)) {
4233:             AssertUtils.error(checked, "报名人员已签到，无法取消！");
4234:             return;
4235:         }
4236:         AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanCancel()), "当前报名不支持取消！");
4237:         Integer refundStatus = payNotify == null ? 0 : payNotify.getRefundStatus();
4238:         AssertUtils.error(refundStatus == null || refundStatus != 0, "报名当前退款状态不支持取消！");
4239:         Integer auditStatus = request.getAuditStatus();
4240:         AssertUtils.error(auditStatus == null || (auditStatus != 0 && auditStatus != 1),
4241:                 "报名当前审核状态不支持取消！");
4242:         AssertUtils.error(!Objects.equals(request.getCancelStatus(), -2), "报名当前取消状态不支持取消！");
4243:         Date now = new Date();
4244:         if (signUpInfo.getStartTime() != null && signUpInfo.getEndTime() != null) {
4245:             AssertUtils.error(!now.after(signUpInfo.getStartTime()) || !now.before(signUpInfo.getEndTime()),
4246:                     "不在报名有效期内，无法取消！");
4247:         }
4248:         AssertUtils.error(checked, "报名人员已签到，无法取消！");
4249:     }
```

### [13] role=component depth=4 class=com.shy.db.spi.order.SignUpPaySpiImpl sig=markWaitRefund(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L87-L97 incomingBranch=L4182 if (payNotify.getPayStatus() == 1)
```java
  87:     @Override
  88:     public void markWaitRefund(Integer pyId) {
  89:         TkPayNotify notify = payNotifyService.getById(pyId);
  90:         if (notify == null) {
  91:             return;
  92:         }
  93:         notify.setRefundStatus(RefundStatusEnum.WAIT_REFUND.getStatus());
  94:         notify.setRefundTime(new Date());
  95:         notify.setUpdateTime(new Date());
  96:         payNotifyService.updateById(notify);
  97:     }
```

### [14] role=component depth=4 class=com.shy.db.spi.order.SignUpPaySpiImpl sig=deletePayNotify(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L118-L121 incomingBranch=L4182 else !(payNotify.getPayStatus() == 1)
```java
 118:     @Override
 119:     public void deletePayNotify(Integer pyId) {
 120:         payNotifyService.delete(pyId);
 121:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=signUpCancel(com.shy.db.entity.XhySignUpRequest,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2275-L2284 incomingBranch=L4193 if (!needAudit)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=updateRequest(com.shy.db.entity.XhySignUpRequest) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L966-L970 incomingBranch=L4193 else !(!needAudit)
```java
 966:     @Override
 967:     public void updateRequest(XhySignUpRequest request) {
 968:         request.setUpdateTime(new Date());
 969:         requestMapper.updateByPrimaryKeySelective(request);
 970:     }
```

### [17] role=component depth=5 class=com.shy.db.service.support.SignUpRequestQuerySupport sig=getRequestWithCode(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L86-L99 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=5 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=initiateOrderRefund(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2228-L2256 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=5 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=getListByRequestId(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L207-L211 incomingBranch=L4174 if (userId != -1)
```java
 207:     @Override
 208:     public List<XhySignUpUser> getListByRequestId(Long requestId) {
 209:         // 查询实现下沉到 SignUpUserQuerySupport（对外签名不变）
 210:         return signUpUserQuerySupport.getListByRequestId(requestId);
 211:     }
```

### [20] role=service depth=5 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=hasPositiveRequestFee(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4267-L4277 incomingBranch=L4174 if (userId != -1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=L4174 if (userId != -1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=hasOfflineRequestFee(java.lang.Long,com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L4251-L4265 incomingBranch=L4174 if (userId != -1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=updateById(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L456-L460 incomingBranch=L4182 if (payNotify.getPayStatus() == 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=delete(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L175-L178 incomingBranch=L4182 else !(payNotify.getPayStatus() == 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
