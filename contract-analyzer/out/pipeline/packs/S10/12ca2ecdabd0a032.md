# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::12ca2ecdabd0a032`
- routeId: `12ca2ecdabd0a032`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/signUp/auditRequest`
- resolvedPath: `/admin/signUp/auditRequest`
- controller: `AdminSignUpController`
- handlerSignature: `com.shy.admin.controller.AdminSignUpController#auditRequest(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java`
- handlerSummary: 报名请求审核
- handlerDoc: 报名请求审核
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
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| requestId | queryOrForm | java.lang.Long | True |  |  |
| auditStatus | queryOrForm | java.lang.Integer | False | 1 |  |
| note | queryOrForm | java.lang.String | False |  |  |
| optUserId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（40 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L42`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1016`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1082`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L42`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1016`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1082`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_company_business, xhy_continue_education, xhy_ele_invoice_info, xhy_form_answer, xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_sign_request_fee, xhy_sign_up_code, xhy_sign_up_fee, xhy_sign_up_info, xhy_sign_up_request, xhy_sign_up_user, xhy_sign_user_fee, xhy_user, xhy_user_attend, zp_chamber_branch, zp_examination, zp_invoice_record, zp_pay_mch, zp_pay_notify, zp_training_course
- tablesWritten: fail_type, xhy_ele_invoice_info, xhy_form_answer, xhy_invoice_retry, xhy_pay_log, xhy_sign_up_request, xhy_sign_up_user, xhy_user_attend, zp_invoice_operate_log, zp_invoice_record, zp_pay_notify

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=requestMapper.selectByPrimaryKeyWithTenant(requestId,shId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L412 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByPrimaryKey(notifyId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=write | sqlOp=DML | table=xhy_sign_up_request | operation=requestMapper.updateByPrimaryKeySelective(request) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=write | sqlOp=DML | table=xhy_sign_up_user | operation=signUpUserMapper.batchUpdateSelective(needUpdates) | branch=L1129 if (request.getCodeId() == 0 || !isCompanyCode) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L171 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=requestMapper.selectByPrimaryKey(requestId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L48 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) | branch=L1088 if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType())) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #8 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByExample(example) | branch=L1129 if (request.getCodeId() == 0 || !isCompanyCode) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L55 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_sign_request_fee | operation=requestFeeMapper.selectByExample(example) | branch=L1129 if (request.getCodeId() == 0 || !isCompanyCode) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L57 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_sign_up_code | operation=codeMapper.selectByPrimaryKey(codeId) | branch=L1125 if (auditStatus == 1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L122 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L202 if (Objects.equals(signUpInfo.getType(),SignUpTypeEnum.ACTIVITY.getType())) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #12 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=trainingCourseMapper.selectByPrimaryKey(subjectId) | branch=L37 if (Objects.equals(signUpType,SignUpTypeEnum.TRAINING.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L39 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByPrimaryKey(subjectId) | branch=L49 if (Objects.equals(signUpType,SignUpTypeEnum.EXAM.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L51 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=xhy_continue_education | operation=continueEducationMapper.selectByExampleLimitOne(example) | branch=L60 if (Objects.equals(signUpType,SignUpTypeEnum.CONTINUE_EDUCATION.getType())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUpReadSpiImpl.java#L64 | via=dao-method-heuristic
- #15 | kind=write | sqlOp=DML | table=xhy_user_attend | operation=userAttendMapper.batchInsertSelectiveWithoutGeneratedKeys(attends) | branch=L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381 | via=dao-method-heuristic
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1178 if (request.getCodeId() == 0 || !isCompanyCode) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_company_business | operation=companyBusinessMapper.selectByExampleLimitOne(example) | branch=L1835 if (invoiceRecord.getInvoicingTo() != 1) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L45 | via=dao-method-heuristic
- #18 | kind=write | sqlOp=DML | table=zp_invoice_operate_log | operation=zpInvoiceOperateLogMapper.insertSelective(row) | branch=L1125 if (auditStatus == 1) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L390 | via=InsertSelectiveMapper.insertSelective
- #19 | kind=write | sqlOp=DML | table=zp_invoice_record | operation=invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord) | branch=L1125 if (auditStatus == 1) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #20 | kind=write | sqlOp=DELETE | table=xhy_invoice_retry | operation=invoiceRetryMapper.deleteByInvoiceRecordId(invoiceRecordId) | branch=L60 if (task == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L62 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceRetryMapper.xml#L68-71
- #21 | kind=write | sqlOp=INSERT | table=xhy_invoice_retry | operation=invoiceRetryMapper.upsertBatch(Collections.singletonList(task)) | branch=L1862 if (failReason != null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L65 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceRetryMapper.xml#L28-44 | dynamicTags=foreach
- #22 | kind=write | sqlOp=INSERT | table=fail_type | operation=invoiceRetryMapper.upsertBatch(Collections.singletonList(task)) | branch=L1862 if (failReason != null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L65 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceRetryMapper.xml#L28-44 | dynamicTags=foreach
- #23 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L1178 if (request.getCodeId() == 0 || !isCompanyCode) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #24 | kind=write | sqlOp=DML | table=xhy_pay_log | operation=payLogMapper.insertSelective(payLog) | branch=L382 if (payLog == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037 | via=InsertSelectiveMapper.insertSelective
- #25 | kind=write | sqlOp=DML | table=xhy_pay_log | operation=payLogMapper.updateByPrimaryKeySelective(payLog) | branch=L387 if (payLog != null && payLog.getStatus() == 0) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #26 | kind=read | sqlOp=SELECT | table=zp_pay_mch | operation=payMchMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #27 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.selectByExample(example) | branch=L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L126 | via=SelectByExampleMapper.selectByExample
- #28 | kind=read | sqlOp=SELECT | table=xhy_ele_invoice_info | operation=eleInvoiceMapper.selectByExampleLimitOne(example) | branch=L1125 if (auditStatus == 1) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L57 | via=dao-method-heuristic
- #29 | kind=read | sqlOp=SELECT | table=zp_invoice_record | operation=invoiceRecordMapper.selectByPrimaryKey(invoiceId) | branch=L1125 if (auditStatus == 1) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L193 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #30 | kind=read | sqlOp=SELECT | table=zp_invoice_record | operation=invoiceRecordMapper.selectByPrimaryKeyWithTenant(invoiceId,shId) | branch=L1125 if (auditStatus == 1) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L194 | via=dao-method-heuristic
- #31 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | branch=L1835 if (invoiceRecord.getInvoicingTo() != 1) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #32 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=xhyActivityMapper.selectByPrimaryKey(activityId) | branch=L2492 if (activityResourceReadSpi != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L94 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #33 | kind=write | sqlOp=DML | table=xhy_ele_invoice_info | operation=eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice) | branch=L106 if (expireIn == null || !expireIn.equals(eleInvoice.getExpireIn())) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L62 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #34 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=xhyGlobalConfigMapper.selectByPrimaryKey(shId) | branch=L265 if (needUpdateForm) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #35 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1275 if (CommonUtil.collectionIsNotNull(answerList)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #36 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L195 if (record != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #37 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=signUpUserMapper.getPaySubjectInfoByPayIds(ids,shId) | branch=L2501 if (noteFields.contains("participantName")) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpPaySubjectResolverImpl.java#L72 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1481-1496 | dynamicTags=foreach
- #38 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getPaySubjectInfoByPayIds(ids,shId) | branch=L2501 if (noteFields.contains("participantName")) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpPaySubjectResolverImpl.java#L72 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1481-1496 | dynamicTags=foreach
- #39 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(id) | branch=L2516 if (noteFields.contains("branchId")) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #40 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #41 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #42 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=signUserFeeMapper.getSignUserFees(shId,notifyId,goodsName) | branch=L2059 if (OrderTypeEnum.signUpOrderTypes().contains(notify.getOrderType())) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpPayQuerySupport.java#L130 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L83-101 | dynamicTags=if
- #43 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUserFeeMapper.getSignUserFees(shId,notifyId,goodsName) | branch=L2059 if (OrderTypeEnum.signUpOrderTypes().contains(notify.getOrderType())) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpPayQuerySupport.java#L130 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L83-101 | dynamicTags=if
- #44 | kind=read | sqlOp=SELECT | table=xhy_sign_user_fee | operation=signUserFeeMapper.getSignUserFees(shId,notifyId,goodsName) | branch=L2059 if (OrderTypeEnum.signUpOrderTypes().contains(notify.getOrderType())) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpPayQuerySupport.java#L130 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L83-101 | dynamicTags=if
- #45 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=signUserFeeMapper.getSignUserFees(shId,notifyId,goodsName) | branch=L2059 if (OrderTypeEnum.signUpOrderTypes().contains(notify.getOrderType())) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpPayQuerySupport.java#L130 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L83-101 | dynamicTags=if
- #46 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #47 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #48 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #49 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #50 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #51 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #52 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L3260 if (updateUserInfo) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L41 if (request == null) | snippet=new ValidateException("报名请求不存在！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpTenantGuard.java#L42
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1015 if (auditStatus == 0) | snippet=new ValidateException("审核状态值不合法！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1016
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1080 if (!signUpInfo.getPayAfterAudit() && auditStatus == 1 && notify.getPayStatus() != 1 && !notify.getPayTy...) | snippet=new ValidateException("报名所需支付金额尚未到账！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1082
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1202 if (notify.getPayStatus() != 1) | snippet=new ValidateException("请先处理对公转账审核！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1203
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1129 if (request.getCodeId() == 0 || !isCompanyCode) | snippet=AssertUtils.error(signUpRequest == null,"未找到报名记录！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2247
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(payHandler == null,"未找到对应订单的支付处理器！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2245
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!payHandler.supportRefund(),"当前订单暂不支持退款！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2246
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L110 if (code == null) | snippet=new ValidateException("二维码不合法!") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L111
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L585 if (payMch == null) | snippet=new ValidateException("未配置支付信息，无法退款！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L586
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L600 if (StringUtils.isBlank(payMch.getPayCert()) && payMch.getType() == 1) | snippet=new ValidateException("未上传支付证书，无法执行退款操作！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L601
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L603 if (StringUtils.isBlank(notify.getTransactionId())) | snippet=new ValidateException("未找到支付记录或非微信交易，无法退款！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L604
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException(e.getErrCodeDes()) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L645
- #13 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L46 if (companyBusiness != null) | snippet=AssertUtils.error(!Objects.equals(buyerName,companyBusiness.getCompanyName()),"发票抬头税号不一致！请核对，抬头：{}，税号：{}",companyBusiness.getCompanyName(),companyBusiness.getCr... | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L47
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L46 else !(companyBusiness != null) | snippet=AssertUtils.error(CollUtil.isEmpty(businessInfos),"税号不合法！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L50
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L46 else !(companyBusiness != null) | snippet=AssertUtils.error(!Objects.equals(buyerName,companyBusinessInfo.getCompanyName()),"发票抬头税号不一致！请核对，抬头：{}，税号：{}",companyBusinessInfo.getCompanyName(),companyBusine... | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/CompanyBusinessQueryServiceImpl.java#L52
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | snippet=new ValidateException("当前用户已经提交退款申请， 请勿重复提交") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L185 if (post.getBody() == null) | snippet=new ValidateException("华夏银行退款请求无响应，请稍后重试！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L189
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L195 else !("000000".equals(respCode)) | snippet=new ValidateException(decryptBody.getString("respMsg")) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L199
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L147 if ("F".equals(response.get("trans_stat"))) | snippet=new ValidateException(response.get("resp_desc").toString()) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HfPayUtil.java#L148
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L178 if (resJson == null) | snippet=new ValidateException("发起退款失败！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L179
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L182 if (!"000000".equals(respCode)) | snippet=new ValidateException(resJson.getString("result_msg")) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L183
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L67 if (obj == null) | snippet=new ValidateException("发起退款失败！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/YiLingPayUtil.java#L68
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L71 if ("FAIL".equals(obj.getString("result_code"))) | snippet=new ValidateException(obj.getString("result_msg")) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/YiLingPayUtil.java#L72
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1835 if (invoiceRecord.getInvoicingTo() != 1) | snippet=AssertUtils.error(globalConfig == null,"参数错误！") | ev=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/PayChamberConfigProviderImpl.java#L37
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L61 if (!"E0000".equals(data.getString("code"))) | snippet=new ValidateException(data.getString("describe")) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/NuoNuoEleInvoiceUtil.java#L62
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1125 if (auditStatus == 1) | snippet=new ValidateException(e.getMessage()) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L209
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L128 if (CollUtil.isEmpty(businessInfos)) | snippet=new ValidateException("发票信息保存失败，无效的税号！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L133 if (businessInfo == null) | snippet=new ValidateException("发票信息保存失败，发票抬头错误！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L122 if (decryption == null) | snippet=new ValidateException("华夏银行响应解密失败") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/HuaXiaPayUtil.java#L123
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L571 if (StringUtils.isBlank(filePath)) | snippet=new ValidateException("获取图片字节数组失败！") | ev=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L305 if (eleInvoice == null || eleInvoice.getOpenOn() == null || eleInvoice.getOpenOn() == 0) | snippet=new ValidateException("抱歉，您还没有开启自动开票功能，请联系协会易进行开通") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L306
- #34 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L308 if (StringUtils.isBlank(eleInvoice.getTenantId()) || StringUtils.isBlank(eleInvoice.getEiUsername()) || ...) | snippet=new ValidateException("请先完善自动开票信息！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L310
- #35 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L155 if (response != null) | snippet=new ValidateException(responseJson.getStr("error_description")) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L158
- #36 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #37 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #38 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #39 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #40 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #41 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L1125 if (auditStatus == 1) | snippet=networkException("登录票税通",e) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L851
- #42 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L1125 if (auditStatus == 1) | snippet=networkException("连接票税通",e) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L732
- #43 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L739 if (response == null) | snippet=new BizException("票税通接口返回为空:" + maskSensitive(url)) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L741
- #44 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L747 else !(contentType != null && (contentType.contains("png") || contentType.contains("jpg"))) | snippet=new BizException("解析票税通返回响应异常") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L758
- #45 | type=com.shy.db.eleInvoice.exception.EleInvoiceApiException | via=throw | status=200 | branch=L768 if (response.getStatus() != HttpStatus.HTTP_OK || !codeOk || !successFlag) | snippet=new EleInvoiceApiException(buildTip("票税通接口调用失败，请稍后重试或联系客服",msg),method + " " + maskSensitive(url),status,msg) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L774
- #46 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #47 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L657 if (formData == null) | snippet=networkException(action,e) | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L817

### transactions（事务边界）
- tx#1 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.PayNotifyServiceImpl | method=autoInvoice(com.shy.db.entity.TkPayNotify) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1790
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.pay.handler.AbstractPayHandler | method=doRefund(com.shy.db.entity.TkPayNotify) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L360
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.pay.handler.AbstractPayHandler | method=autoRefund(com.shy.db.entity.TkPayNotify) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L554
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new SignUpAgentSmsEvent(signUpUser.getId(),signUpMessage)) | branch=L1154 if (!signUpUser.getUserId().equals(request.getUserId())) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1155
- ev#2 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new SignUpOfflinePayConfirmedEvent(request.getShId(),request.getId(),notify == null ? null : notify.getId(),... | branch=L1163 if (Boolean.TRUE.equals(request.getIsLive())) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1164
- ev#3 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new SignUpQrCodeEvent(request.getCodeId(),signUpInfo.getSubjectId(),signUpInfo.getType())) | branch=L1129 else !(request.getCodeId() == 0 || !isCompanyCode) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1171
- ev#4 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new SignUpAuditResultEvent(request.getShId(),request.getUserId(),signUpInfo.getSubjectId(),auditMessage,sign... | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1195
- ev#5 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(TrainingStudentChangedEvent.registrationSucceeded(signUpInfo.getShId(),userIds,signUpInfo.getType())) | branch=L1129 if (request.getCodeId() == 0 || !isCompanyCode) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1707
- ev#6 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new ActivityUserScanCodeBatchEvent(batchIds)) | branch=L1129 if (request.getCodeId() == 0 || !isCompanyCode) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1754
- ev#7 owner=com.shy.common.util.RedisUtil | method=sSet | snippet=redisUtil.sSet(Constants.SIGN_CERT_AWARD,signUpUserId) | branch=L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCertServiceImpl.java#L247
- ev#8 owner=com.shy.common.util.RedisUtil | method=sSet | snippet=redisUtil.sSet(Constants.AUTO_INVOICE_ID,notify.getId()) | branch=L1125 if (auditStatus == 1) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1845
- ev#9 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.THIRD_REFUND_ID + refundId,notify.getOutTradeNo(),THIRD_REFUND_ID_TTL_SECONDS) | branch=L618 else !(payMch.getType() == 2) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L629
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForSet | snippet=redisTemplate.opsForSet() | branch=L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L437
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L441
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L441
- ev#13 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#14 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#15 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#16 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(Constants.REFUND_KEY + subjectId) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2017
- ev#17 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.REFUND_KEY + subjectId,"1",3600) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2023
- ev#18 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#19 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#20 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L618 else !(payMch.getType() == 2) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#21 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L618 else !(payMch.getType() == 2) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#22 owner=com.shy.common.util.RedisUtil | method=getLock | snippet=redisUtil.getLock(INVOICE_TOKEN_REFRESH_LOCK + shId) | branch=L1125 if (auditStatus == 1) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L92
- ev#23 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#24 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#25 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#26 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#27 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#28 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#29 owner=org.springframework.data.redis.core.RedisTemplate | method=hasKey | snippet=redisTemplate.hasKey(key) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76
- ev#30 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#31 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#32 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#33 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#34 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#35 owner=org.redisson.api.RedissonClient | method=getLock | snippet=redissonClient.getLock(key) | branch=L1125 if (auditStatus == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L651
- ev#36 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=230 | reason=LLM 源码切片仅保留前 24/230 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_up_request ← operation=requestMapper.updateByPrimaryKeySelective(request) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L969
- 表 xhy_sign_up_user ← operation=signUpUserMapper.batchUpdateSelective(needUpdates) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L171；branch=L1129 if (request.getCodeId() == 0 || !isCompanyCode)
- 表 zp_pay_notify ← operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459；branch=L1088 if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType()))
- 表 xhy_user_attend ← operation=userAttendMapper.batchInsertSelectiveWithoutGeneratedKeys(attends) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L381；branch=L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus())
- 表 zp_invoice_operate_log ← operation=zpInvoiceOperateLogMapper.insertSelective(row) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L390；branch=L1125 if (auditStatus == 1)
- 表 zp_invoice_record ← operation=invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269；branch=L1125 if (auditStatus == 1)
- 表 xhy_invoice_retry ← operation=invoiceRetryMapper.deleteByInvoiceRecordId(invoiceRecordId) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L62；branch=L60 if (task == null)
- 表 xhy_invoice_retry ← operation=invoiceRetryMapper.upsertBatch(Collections.singletonList(task)) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L65；branch=L1862 if (failReason != null)
- 表 fail_type ← operation=invoiceRetryMapper.upsertBatch(Collections.singletonList(task)) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceRetryServiceImpl.java#L65；branch=L1862 if (failReason != null)
- 表 xhy_pay_log ← operation=payLogMapper.insertSelective(payLog) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037；branch=L382 if (payLog == null)
- 表 xhy_pay_log ← operation=payLogMapper.updateByPrimaryKeySelective(payLog) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991；branch=L387 if (payLog != null && payLog.getStatus() == 0)
- 表 xhy_ele_invoice_info ← operation=eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L62；branch=L106 if (expireIn == null || !expireIn.equals(eleInvoice.getExpireIn()))
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 46 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSignUpController sig=auditRequest(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L284-L297 incomingBranch=None
```java
 284:     /**
 285:      * 报名请求审核
 286:      */
 287:     @PostMapping("auditRequest")
 288:     @Operation(summary = "报名请求审核",parameters = {
 289:             @Parameter(name = "requestId", description = "报名请求的id"),
 290:             @Parameter(name = "auditStatus", description = "审核状态")
 291:     })
 292:     public Object auditRequest(@RequestShId Integer shId, @RequestParam Long requestId, @RequestParam(defaultValue = "1") Integer auditStatus, String note,
 293:                                @RequestUser Long optUserId) {
 294:         signUpTenantGuard.requireRequest(requestId, shId);
 295:         signUpUserService.auditRequest(requestId, auditStatus, note, optUserId);
 296:         return ResponseUtil.ok();
 297:     }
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

### [3] role=service depth=1 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=auditRequest(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L593-L596 incomingBranch=None
```java
 593:     @Override
 594:     public void auditRequest(Long requestId, Integer auditStatus, String note, Long optUserId) {
 595:         signUpRegistrationService.auditRequest(requestId, auditStatus, note, optUserId);
 596:     }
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

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=auditRequest(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1013-L1025 incomingBranch=None
```java
1013:     @Override
1014:     public void auditRequest(Long requestId, Integer auditStatus, String note, Long optUserId) {
1015:         if (auditStatus == 0) {
1016:             throw new ValidateException("审核状态值不合法！");
1017:         }
1018:         // 退款要调支付网关（外部 HTTP），按约定前置到事务外先执行：
1019:         // 退款成功后才开事务写审核结果；退款失败直接抛异常中止，审核结果不落库（与改造前"事务回滚"的结果一致）。
1020:         // 注意：本方法必须在「无事务上下文」中调用，否则退款会重新落回外层事务内；已核实 3 个入口均无 @Transactional。
1021:         boolean wechatRefunded = refundBeforeAudit(requestId, auditStatus);
1022:         // 事务内只做审核写库（含本地状态写），不再包含任何外部调用
1023:         transactionTemplate.executeWithoutResult(status ->
1024:                 doAuditRequest(requestId, auditStatus, note, optUserId, wechatRefunded));
1025:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=refundBeforeAudit(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1027-L1057 incomingBranch=None
```java
1027:     /**
1028:      * 事务外：审核拒绝时的退款前置处理。
1029:      * <p>
1030:      * 微信支付退款需要发 HTTP 到支付网关，放在事务外先执行，避免数据库事务持有行锁等待第三方；
1031:      * 退款失败直接抛出，由调用方重试（重试时 refund_status 已非 0，会自动跳过退款、直接完成审核写库）。
1032:      *
1033:      * @return true 表示已在事务外完成微信退款（事务段内需复刻原「退款分支直接 return」的语义）
1034:      */
1035:     private boolean refundBeforeAudit(Long requestId, Integer auditStatus) {
1036:         // 只有审核拒绝才可能触发退款
1037:         if (!Integer.valueOf(-1).equals(auditStatus)) {
1038:             return false;
1039:         }
1040:         XhySignUpRequest request = signUpRequestService.getRequestById(requestId);
1041:         if (request == null || request.getPyId() == null || request.getPyId() <= 0) {
1042:             return false;
1043:         }
1044:         TkPayNotify notify = payNotifyService.getById(request.getPyId());
1045:         // 与改造前同一判定条件：未进入退款流程 且 订单已支付
1046:         if (notify == null || notify.getRefundStatus() != 0 || notify.getPayStatus() != 1) {
1047:             return false;
1048:         }
1049:         // 非微信支付只在事务内标记「待退款」（本地写），这里不处理
1050:         if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType())) {
1051:             return false;
1052:         }
1053:         log.info("审核拒绝发起退款（事务外），requestId：{}，pyId：{}", requestId, request.getPyId());
1054:         // 统一走 initiateOrderRefund：幂等（3/5 直接返回）+ supportRefund 校验，避免直连 autoRefund 绕过校验
1055:         signUpPaySpi.initiateOrderRefund(request.getPyId());
1056:         return true;
1057:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=doAuditRequest(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1059-L1198 incomingBranch=None
```java
1059:     /**
1060:      * 审核写库（事务内）：原 auditRequest 方法体，入口校验与退款外部调用已提到事务外。
1061:      *
1062:      * @param wechatRefunded 事务外是否已完成微信退款
1063:      */
1064:     private void doAuditRequest(Long requestId, Integer auditStatus, String note, Long optUserId, boolean wechatRefunded) {
1065:         XhySignUpRequest request = signUpRequestService.getRequestById(requestId);
1066:         request.setAuditStatus(auditStatus);
1067:         request.setNote(note);
1068:         Date now = new Date();
1069:         request.setAuditTime(now);
1070:         request.setUpdateTime(now);
1071:         // 记录本次审核操作人
1072:         request.setAuditUserId(optUserId);
1073:         signUpRequestService.updateRequest(request);
1074: 
1075:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(request.getSuId());
1076:         //判断报名是否有订单
1077:         if (request.getPyId() > 0) {
1078:             TkPayNotify notify = payNotifyService.getById(request.getPyId());
1079:             //不是审核后缴费，并且不是现场支付，如果审核要通过，此时订单必须是已支付的状态
1080:             if (!signUpInfo.getPayAfterAudit() && auditStatus == 1 && notify.getPayStatus() != 1
1081:                     && !notify.getPayType().equals(PayTypeEnum.LIVE_PAY.getPayType())) {
1082:                 throw new ValidateException("报名所需支付金额尚未到账！");
1083:             }
1084:             // 退款分支：微信支付的退款已在事务外完成（wechatRefunded=true），非微信支付在这里标记「待退款」。
1085:             // 两种情况都复刻改造前「退款分支直接 return」的语义：只写审核字段，不改报名人状态、不恢复表单计数。
1086:             if (auditStatus == -1 && notify.getPayStatus() == 1
1087:                     && (wechatRefunded || notify.getRefundStatus() == 0)) {
1088:                 if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType())) {
1089:                     signUpPaySpi.markWaitRefund(request.getPyId());
1090:                 }
1091:                 return;
1092:             }
1093:         }
1094: 
1095:         //处理忽略状态
1096:         if (auditStatus == SignUpAuditStatusEnum.IGNORE.getType()) {
1097:             request.setAuditStatus(SignUpAuditStatusEnum.IGNORE.getType());
1098:             signUpRequestService.updateRequest(request);
1099:             return;
1100:         }
1101: 
1102:         TkPayNotify notify = null;
1103:         if (request.getPyId() > 0 && auditStatus == SignUpAuditStatusEnum.APPROVE.getType()) {
1104:             notify = payNotifyService.getById(request.getPyId());
1105:             checkPayStatus(notify);
1106:         }
1107: 
1108:         //消息通知类型
1109:         SystemMessageTypeEnum auditMessage;
1110:         SystemMessageTypeEnum signUpMessage;
1111:         if (signUpInfo.getType() == SignUpTypeEnum.ACTIVITY.getType()) {
1112:             auditMessage = auditStatus == 1 ? ACTIVITY_AUDIT : ACTIVITY_AUDIT_FAIL;
1113:             signUpMessage = ACTIVITY_OTHER_REGISTRATION;
1114:         } else if (signUpInfo.getType() == SignUpTypeEnum.TRAINING.getType()) {
1115:             auditMessage = auditStatus == 1 ? TRAINING_AUDIT : TRAINING_AUDIT_FAIL;
1116:             signUpMessage = TRAINING_OTHER_REGISTRATION;
1117:         } else if (signUpInfo.getType() == SignUpTypeEnum.EXHIBITION.getType()) {
1118:             auditMessage = auditStatus == 1 ? EXHIBITION_AUDIT : EXHIBITION_AUDIT_FAIL;
1119:             signUpMessage = TRAINING_OTHER_REGISTRATION;
1120:         } else {
1121:             auditMessage = auditStatus == 1 ? EXAMINATION_AUDIT : EXAMINATION_AUDIT_FAIL;
1122:             signUpMessage = EXAMINATION_OTHER_REGISTRATION;
1123:         }
1124:         //审核通过
1125:         if (auditStatus == 1) {
1126:             //直接报名，修改报名状态，并且生成入场码
1127:             boolean isCompanyCode = signUpRequestService.checkIsCompanyCode(request.getCodeId());
1128:             // 分销码也需要走进这个分支
1129:             if (request.getCodeId() == 0 || !isCompanyCode) {
1130:                 List<XhySignUpUser> userList = getListByRequestId(requestId);
1131:                 //判断是否需要缴费
1132:                 boolean needPay = (notify != null && notify.getPayStatus() != 1) || (notify == null && signUpFeeService.getSignUpFee(requestId).doubleValue() > 0);
1133:                 boolean livePay = notify != null && notify.getPayType() == 7;
1134:                 int registerStatus = livePay
1135:                         ? RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus() : needPay ?
1136:                         RegistrationStatusEnum.AFTER_TO_PAY.getStatus() : RegistrationStatusEnum.SUCCESS.getStatus();
1137:                 userList.forEach(e -> {
1138:                     e.setRegistrationStatus(registerStatus);
1139:                     e.setExpireTime(signUpInfo.getValidDays() == -1 ? null : DateUtil.offsetDay(new Date(), signUpInfo.getValidDays()));
1140:                     //报名审核备注 自动带入到报名人员的管理员备注字段
1141:                     if (StrUtil.isBlank(e.getAdminNote()) && StrUtil.isNotBlank(note)) {
1142:                         e.setAdminNote(note);
1143:                     }
1144:                 });
1145:                 signUpUserBasicService.batchUpdate(userList);
1146:                 publishTrainingStudentEvent(signUpInfo, userList);
1147:                 if (Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXHIBITION.getType())) {
1148:                     userList.forEach(this::ensureExhibitionCompany);
1149:                 }
1150:                 publishScanCodeEvents(userList);
1151: 
1152:                 //通知被代报名人员
1153:                 for (XhySignUpUser signUpUser : userList) {
1154:                     if (!signUpUser.getUserId().equals(request.getUserId())) {
1155:                         applicationContext.publishEvent(new SignUpAgentSmsEvent(signUpUser.getId(), signUpMessage));
1156:                     }
1157:                 }
1158:                 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus()) {
1159:                     userAttendWriteService.syncRegistrationAttends(userList);
1160:                     userList.forEach(e -> addToCertAward(signUpInfo, e));
1161:                     // 现场单审核通过且已经是已报名：提交后按整单补签（含提交人本人；本人报名单也签，
1162:                     // 审核通过时人可能已离场）。待支付、现场缴费不在这里签。
1163:                     if (Boolean.TRUE.equals(request.getIsLive())) {
1164:                         applicationContext.publishEvent(new SignUpOfflinePayConfirmedEvent(
1165:                                 request.getShId(), request.getId(), notify == null ? null : notify.getId(), optUserId,
1166:                                 SignUpOfflinePayConfirmedEvent.SCENE_AUDIT));
1167:                     }
1168:                 }
1169:             } else {
1170:                 //购买企业码，此时需要生成小程序码
1171:                 applicationContext.publishEvent(new SignUpQrCodeEvent(request.getCodeId(), signUpInfo.getSubjectId(), signUpInfo.getType()));
1172:             }
1173:             signUpPaySpi.autoInvoice(notify == null ? null : notify.getId());
1174:         } else {
1175:             //审核拒绝/取消，直接报名的将报名人员报名状态置为取消
1176:             boolean isCompanyCode = signUpRequestService.checkIsCompanyCode(request.getCodeId());
1177:             // 分销码也需要走进这个分支
1178:             if (request.getCodeId() == 0 || !isCompanyCode) {
... (已截断，原范围 L1059-L1198)
```

### [8] role=service depth=4 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=getRequestById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545 incomingBranch=None
```java
 541:     @Override
 542:     public XhySignUpRequest getRequestById(Long requestId) {
 543:         // 查询实现下沉到 SignUpRequestQuerySupport（对外签名不变）
 544:         return signUpRequestQuerySupport.getRequestById(requestId);
 545:     }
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

### [11] role=service depth=4 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=updateRequest(com.shy.db.entity.XhySignUpRequest) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L966-L970 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=service depth=4 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [13] role=component depth=4 class=com.shy.db.spi.order.SignUpPaySpiImpl sig=markWaitRefund(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L87-L97 incomingBranch=L1088 if (!notify.getPayType().equals(PayTypeEnum.MINA_PAY.getPayType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=4 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=checkPayStatus(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1200-L1206 incomingBranch=L1103 if (request.getPyId() > 0 && auditStatus == SignUpAuditStatusEnum.APPROVE.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=4 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=checkIsCompanyCode(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L343-L353 incomingBranch=L1125 if (auditStatus == 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=getListByRequestId(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L207-L211 incomingBranch=L1129 if (request.getCodeId() == 0 || !isCompanyCode)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=getSignUpFee(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2244-L2256 incomingBranch=L1129 if (request.getCodeId() == 0 || !isCompanyCode)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=batchUpdate(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L166-L172 incomingBranch=L1129 if (request.getCodeId() == 0 || !isCompanyCode)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=publishTrainingStudentEvent(com.shy.db.entity.XhySignUpInfo,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1687-L1709 incomingBranch=L1129 if (request.getCodeId() == 0 || !isCompanyCode)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=publishScanCodeEvents(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1738-L1756 incomingBranch=L1129 if (request.getCodeId() == 0 || !isCompanyCode)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.UserAttendWriteServiceImpl sig=syncRegistrationAttends(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L73-L80 incomingBranch=L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=addToCertAward(com.shy.db.entity.XhySignUpInfo,com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3517-L3519 incomingBranch=L1158 if (registerStatus == RegistrationStatusEnum.SUCCESS.getStatus())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=4 class=com.shy.db.spi.order.SignUpPaySpiImpl sig=autoInvoice(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/SignUpPaySpiImpl.java#L99-L106 incomingBranch=L1125 if (auditStatus == 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=recoverOptionCounter(java.lang.Integer,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6498-L6502 incomingBranch=L1178 if (request.getCodeId() == 0 || !isCompanyCode)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
