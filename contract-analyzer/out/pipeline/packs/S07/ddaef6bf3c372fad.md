# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ddaef6bf3c372fad`
- routeId: `ddaef6bf3c372fad`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/activity/add_v3`
- resolvedPath: `/admin/activity/add_v3`
- controller: `AdminActivityController`
- handlerSignature: `com.shy.admin.controller.AdminActivityController#addActivityWithAgendaListNew(com.shy.db.entity.XhyActivity,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityController.java`
- handlerSummary: 
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [aop.audit-record] 活动审核状态控制与审核记录切面（@AuditOperate）；evidence: `xhy-api/src/main/java/com/shy/admin/aop/AuditRecordInterceptor.java#L37-L54`、`xhy-common/src/main/java/com/shy/common/annotation/AuditOperate.java#L18-L22`、`xhy-common/src/main/java/com/shy/common/enums/AuditSubjectOperateEnum.java#L8-L65`、`xhy-api/src/main/java/com/shy/admin/aop/AuditRecordInterceptor.java#L37-L208`
  - [aop.admin-operate-log] 管理员操作审计日志（@AdminOperateLog / @OperateLogParam）；evidence: `xhy-common/src/main/java/com/shy/common/interceptor/OperateLog/AdminOperateLogInterceptor.java#L37-L69`、`xhy-common/src/main/java/com/shy/common/annotation/AdminOperateLog.java#L18-L22`、`xhy-common/src/main/java/com/shy/common/annotation/OperateLogParam.java#L16-L19`、`xhy-common/src/main/java/com/shy/common/enums/AdminOperateEnum.java#L12-L81`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| activity | body | com.shy.db.entity.XhyActivity | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（22 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1595`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1539`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1513`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1595`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1539`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1513`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_activity_info, xhy_activity_setting_template, xhy_form, xhy_form_field, xhy_form_page, xhy_home_icon, xhy_point_relation, xhy_sign_up_info, xhy_static_form_field, zp_activity_jump, zp_activity_resource, zp_cert, zp_cert_page, zp_cert_page_content, zp_pay_invoice_setting, zp_pay_mch, zp_tencent_meeting, zp_training_course
- tablesWritten: xhy_activity, xhy_activity_info, xhy_form, xhy_form_field, xhy_form_page, xhy_home_icon, xhy_point_relation, xhy_sign_up_fee, xhy_sign_up_group, xhy_sign_up_info, zp_activity_agenda, zp_activity_jump, zp_activity_live, zp_activity_organizers_config, zp_activity_resource, zp_pay_invoice_setting, zp_tencent_meeting

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_activity | operation=activityMapper.insertSelective(activity) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1205 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_activity | operation=activityMapper.updateByPrimaryKeySelective(activity) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1239 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=write | sqlOp=DML | table=xhy_sign_up_info | operation=signUpInfoMapper.insertSelective(signUpInfo) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1272 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=write | sqlOp=DML | table=zp_activity_organizers_config | operation=organizersConfigMapper.batchInsertSelective(configs) | branch=L1212 if (activity.getOrganizersConfigs() != null && !activity.getOrganizersConfigs().isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityOrganizersConfigServiceImpl.java#L38 | via=dao-method-heuristic
- #5 | kind=write | sqlOp=DML | table=xhy_activity_info | operation=activityInfoMapper.insertSelective(activityInfo) | branch=L1473 if (CommonUtil.isNotBlank(activity.getDisclaimer()) || CommonUtil.isNotBlank(activity.getRegistrationNot...) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1485 | via=InsertSelectiveMapper.insertSelective
- #6 | kind=write | sqlOp=UPDATE | table=xhy_activity_info | operation=activityInfoMapper.updateDisclaimerAndNotice(activityInfo.getId(),activity.getDisclaimer(),activity.getRegistrationNotice(),activity.getCanc... | branch=L1472 else !(activityInfo == null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1489 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityInfoMapper.xml#L18-25
- #7 | kind=write | sqlOp=DML | table=zp_activity_live | operation=activityLiveMapper.insertSelective(activityLive) | branch=L1579 if (activity.getActivityLive() != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1585 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=write | sqlOp=DML | table=xhy_sign_up_fee | operation=feeMapper.batchInsertSelectiveWithoutGeneratedKeys(activity.getFeeList()) | branch=L1613 if (activity.getFeeList() != null && !activity.getFeeList().isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1625 | via=dao-method-heuristic
- #9 | kind=write | sqlOp=DML | table=xhy_sign_up_group | operation=groupMapper.batchInsertSelectiveWithoutGeneratedKeys(groupList) | branch=L1516 if (groupList != null && !groupList.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1525 | via=dao-method-heuristic
- #10 | kind=write | sqlOp=DML | table=zp_activity_resource | operation=activityResourceMapper.batchInsertSelective(resourceList) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L582 | via=dao-method-heuristic
- #11 | kind=write | sqlOp=DML | table=xhy_point_relation | operation=pointRelationMapper.insertSelective(relation) | branch=L607 if (relation == null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612 | via=InsertSelectiveMapper.insertSelective
- #12 | kind=write | sqlOp=DML | table=xhy_point_relation | operation=pointRelationMapper.updateByPrimaryKeySelective(relation) | branch=L613 if (!relation.getPointRuleId().equals(pointRuleId)) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #13 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(oldSignUp.getId()) | branch=L1253 if (oldId != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1283 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=write | sqlOp=DML | table=xhy_sign_up_info | operation=signUpInfoMapper.insertSelective(signUpInfo) | branch=L1253 if (oldId != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1300 | via=InsertSelectiveMapper.insertSelective
- #15 | kind=write | sqlOp=DML | table=xhy_form | operation=formMapper.insertSelective(form) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166 | via=InsertSelectiveMapper.insertSelective
- #16 | kind=read | sqlOp=SELECT | table=xhy_activity_info | operation=activityInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1502 | via=dao-method-heuristic
- #17 | kind=write | sqlOp=DML | table=zp_activity_agenda | operation=activityAgendaMapper.batchInsertSelectiveWithoutGeneratedKeys(agendaList) | branch=L1600 if (agendaList != null && !agendaList.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L411 | via=dao-method-heuristic
- #18 | kind=write | sqlOp=DML | table=zp_tencent_meeting | operation=tencentMeetingMapper.insertSelective(meeting) | branch=L1571 if (tencentMeeting != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/TencentMeetingServiceImpl.java#L71 | via=InsertSelectiveMapper.insertSelective
- #19 | kind=write | sqlOp=DML | table=zp_activity_jump | operation=activityJumpMapper.insertSelective(activityJump) | branch=L1551 if (existJumpSetting == null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1554 | via=InsertSelectiveMapper.insertSelective
- #20 | kind=write | sqlOp=DML | table=zp_activity_jump | operation=activityJumpMapper.updateByPrimaryKeySelective(activityJump) | branch=L1551 else !(existJumpSetting == null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1558 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #21 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=activityResourceMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L569 | via=SelectByExampleMapper.selectByExample
- #22 | kind=write | sqlOp=UPDATE | table=xhy_point_relation | operation=pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType()) | branch=L596 if (userPointEnum != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597 | xmlEvidence=xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointRelationMapper.xml#L17-23
- #23 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L603 else !(pointRuleId == null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #24 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | branch=L1253 if (oldId != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81 | via=dao-method-heuristic
- #25 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | branch=L1285 if (signUpInfo.getFormId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #26 | kind=write | sqlOp=DML | table=xhy_home_icon | operation=homeIconMapper.batchInsertSelective(targetList) | branch=L244 if (activity.getId() != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L276 | via=dao-method-heuristic
- #27 | kind=write | sqlOp=DML | table=zp_pay_invoice_setting | operation=settingMapper.insertSelective(setting) | branch=L58 if (exist == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L60 | via=InsertSelectiveMapper.insertSelective
- #28 | kind=write | sqlOp=DML | table=zp_pay_invoice_setting | operation=settingMapper.updateByPrimaryKeySelective(setting) | branch=L58 else !(exist == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L63 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #29 | kind=write | sqlOp=UPDATE | table=zp_pay_invoice_setting | operation=settingMapper.clearCompanyDiscount(exist.getId()) | branch=L65 if (setting.getCompanyDiscount() == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L66 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/ZpPayInvoiceSettingMapper.xml#L22-27
- #30 | kind=read | sqlOp=SELECT | table=zp_tencent_meeting | operation=tencentMeetingMapper.selectByExampleLimitOne(example) | branch=L62 if (Objects.equals(2,meeting.getType())) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/TencentMeetingServiceImpl.java#L96 | via=dao-method-heuristic
- #31 | kind=read | sqlOp=SELECT | table=zp_activity_jump | operation=activityJumpMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1566 | via=dao-method-heuristic
- #32 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #33 | kind=read | sqlOp=SELECT | table=xhy_activity_setting_template | operation=templateMapper.selectByExampleLimitOne(buildOwnedExample(id,shId)) | branch=L230 if (activity.getSettingTemplateId() != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L577 | via=dao-method-heuristic
- #34 | kind=read | sqlOp=SELECT | table=xhy_home_icon | operation=homeIconMapper.selectByExample(example) | branch=L244 if (activity.getId() != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L65 | via=SelectByExampleMapper.selectByExample
- #35 | kind=write | sqlOp=DML | table=xhy_form_field | operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) | branch=L207 if (!fieldList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208 | via=dao-method-heuristic
- #36 | kind=read | sqlOp=SELECT | table=zp_pay_invoice_setting | operation=settingMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L50 | via=dao-method-heuristic
- #37 | kind=read | sqlOp=SELECT | table=xhy_static_form_field | operation=staticFormFieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L309 | via=SelectByExampleMapper.selectByExample
- #38 | kind=read | sqlOp=SELECT | table=zp_pay_mch | operation=payMchMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #39 | kind=read | sqlOp=SELECT | table=zp_pay_mch | operation=payMchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L69 | via=SelectByExampleMapper.selectByExample
- #40 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByExampleLimitOne(example) | branch=L1571 if (tencentMeeting != null) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122 | via=dao-method-heuristic
- #41 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L102 if (signUpInfo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #42 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L1287 if (form != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #43 | kind=write | sqlOp=DML | table=xhy_form_page | operation=pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) | branch=L214 if (!pageList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215 | via=dao-method-heuristic
- #44 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L259 if (cert != null && Boolean.TRUE.equals(needContent)) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #45 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1287 if (form != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #46 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1594 if (activity.getPublishStatus() != null && activity.getPublishStatus() == 1) | snippet=new ValidateException("未添加赛事项目，活动无法发布上线！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1595
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1538 if (Objects.equals(activity.getActivityType(),ActivityTypeEnum.LEVEL_EXAMINATION.getType())) | snippet=new ValidateException("请配置跳转内容！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1539
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1512 if (activity.getPublishStatus() != null && activity.getPublishStatus() == 1) | snippet=new ValidateException("未添加赛事分组，活动无法发布上线！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1513
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1253 if (oldId != null) | snippet=AssertUtils.error(signUpInfo == null,"报名信息不存在！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1284
- #5 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 3,"活动自动发证条件不正确") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1380
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L49 if (start == null || end == null) | snippet=new ValidateException("报名时段需同时填写开始和结束时间！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L50
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L54 if (!startTime.isBefore(endTime)) | snippet=new ValidateException("报名时段的结束时间必须晚于开始时间！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L55
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1305 if (oldId != null) | snippet=AssertUtils.error(signUpInfo == null,"未找到原活动报名配置！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1307
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1312 if (sourceFormId != null) | snippet=AssertUtils.error(form == null || !activity.getShId().equals(form.getShId()),"报名表单无效") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1314
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L64 if (exist != null) | snippet=new ValidateException("活动腾讯会议配置已存在，请勿重复添加！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/TencentMeetingServiceImpl.java#L65
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L82 if (signUpInfo == null) | snippet=new ValidateException("参数错误-223") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L230 if (activity.getSettingTemplateId() != null) | snippet=AssertUtils.error(!row.getBelongType().equals(belongType),"模板所属与当前身份不符") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L585
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L230 if (activity.getSettingTemplateId() != null) | snippet=AssertUtils.error(!row.getActivityType().equals(activityType),"模板活动类别与当前创建类型不符") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L586
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L225 if (toLocation == null || toSubjectId == null) | snippet=new ValidateException("目标工具栏位置或主体id不能为空！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L226
- #16 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (request == null) | snippet=new BizException("系统异常，未获取到请求") | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38
- #17 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L44 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L104 if (!TIME_PATTERN.matcher(value).matches()) | snippet=new ValidateException("报名时段的" + label + "时间格式不正确，应为 HH:mm！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L105
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | branch=L230 if (activity.getSettingTemplateId() != null) | snippet=AssertUtils.notNull(id,"id") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | branch=L230 if (activity.getSettingTemplateId() != null) | snippet=AssertUtils.notNull(shId,"shId") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L230 if (activity.getSettingTemplateId() != null) | snippet=AssertUtils.error(row == null,"模板不存在或无权查看") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578
- #22 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1287 if (form != null) | snippet=AssertUtils.error(formId == null || formId <= 0,"未找到表单信息！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L366
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1287 if (form != null) | snippet=AssertUtils.error(form == null,"未找到表单信息！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L368
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1571 if (tencentMeeting != null) | snippet=AssertUtils.error(course == null,"未找到课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1571 if (tencentMeeting != null) | snippet=AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ActivityServiceImpl | method=addActivityWithAgenda(com.shy.db.entity.XhyActivity,java.lang.Integer) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1186
- tx#2 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.ActivityResourceServiceImpl | method=initActivityResource(java.lang.Integer,java.lang.Integer) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L573
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.HomeIconServiceImpl | method=addToolbarCopy(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L221

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new WxCodeGenEvent(activity.getShId(),WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey(),(long)id)) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1243
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=120 | reason=LLM 源码切片仅保留前 24/120 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_activity ← operation=activityMapper.insertSelective(activity) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1205
- 表 xhy_activity ← operation=activityMapper.updateByPrimaryKeySelective(activity) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1239
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.insertSelective(signUpInfo) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1272
- 表 zp_activity_organizers_config ← operation=organizersConfigMapper.batchInsertSelective(configs) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityOrganizersConfigServiceImpl.java#L38；branch=L1212 if (activity.getOrganizersConfigs() != null && !activity.getOrganizersConfigs().isEmpty())
- 表 xhy_activity_info ← operation=activityInfoMapper.insertSelective(activityInfo) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1485；branch=L1473 if (CommonUtil.isNotBlank(activity.getDisclaimer()) || CommonUtil.isNotBlank(activity.getRegistrationNot...)
- 表 xhy_activity_info ← operation=activityInfoMapper.updateDisclaimerAndNotice(activityInfo.getId(),activity.getDisclaimer(),activity.getRegistrationNotice(),activity.getCanc... callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1489；branch=L1472 else !(activityInfo == null)
- 表 zp_activity_live ← operation=activityLiveMapper.insertSelective(activityLive) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1585；branch=L1579 if (activity.getActivityLive() != null)
- 表 xhy_sign_up_fee ← operation=feeMapper.batchInsertSelectiveWithoutGeneratedKeys(activity.getFeeList()) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1625；branch=L1613 if (activity.getFeeList() != null && !activity.getFeeList().isEmpty())
- 表 xhy_sign_up_group ← operation=groupMapper.batchInsertSelectiveWithoutGeneratedKeys(groupList) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1525；branch=L1516 if (groupList != null && !groupList.isEmpty())
- 表 zp_activity_resource ← operation=activityResourceMapper.batchInsertSelective(resourceList) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L582
- 表 xhy_point_relation ← operation=pointRelationMapper.insertSelective(relation) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612；branch=L607 if (relation == null)
- 表 xhy_point_relation ← operation=pointRelationMapper.updateByPrimaryKeySelective(relation) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615；branch=L613 if (!relation.getPointRuleId().equals(pointRuleId))
- 表 xhy_sign_up_info ← operation=signUpInfoMapper.insertSelective(signUpInfo) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1300；branch=L1253 if (oldId != null)
- 表 xhy_form ← operation=formMapper.insertSelective(form) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166
- 表 zp_activity_agenda ← operation=activityAgendaMapper.batchInsertSelectiveWithoutGeneratedKeys(agendaList) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L411；branch=L1600 if (agendaList != null && !agendaList.isEmpty())
- 表 zp_tencent_meeting ← operation=tencentMeetingMapper.insertSelective(meeting) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/TencentMeetingServiceImpl.java#L71；branch=L1571 if (tencentMeeting != null)
- 表 zp_activity_jump ← operation=activityJumpMapper.insertSelective(activityJump) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1554；branch=L1551 if (existJumpSetting == null)
- 表 zp_activity_jump ← operation=activityJumpMapper.updateByPrimaryKeySelective(activityJump) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1558；branch=L1551 else !(existJumpSetting == null)
- 表 xhy_point_relation ← operation=pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType()) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597；branch=L596 if (userPointEnum != null)
- 表 xhy_home_icon ← operation=homeIconMapper.batchInsertSelective(targetList) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L276；branch=L244 if (activity.getId() != null)
- 表 zp_pay_invoice_setting ← operation=settingMapper.insertSelective(setting) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L60；branch=L58 if (exist == null)
- 表 zp_pay_invoice_setting ← operation=settingMapper.updateByPrimaryKeySelective(setting) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L63；branch=L58 else !(exist == null)
- 表 zp_pay_invoice_setting ← operation=settingMapper.clearCompanyDiscount(exist.getId()) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L66；branch=L65 if (setting.getCompanyDiscount() == null)
- 表 xhy_form_field ← operation=fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208；branch=L207 if (!fieldList.isEmpty())
- 表 xhy_form_page ← operation=pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215；branch=L214 if (!pageList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 34 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityController sig=addActivityWithAgendaListNew(com.shy.db.entity.XhyActivity,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityController.java#L120-L136 incomingBranch=None
```java
 120:     @PostMapping("add_v3")
 121:     @AdminOperateLog(AdminOperateEnum.PUBLISH_ACTIVITY)
 122:     @AuditOperate(AuditSubjectOperateEnum.ACTIVITY_ADD)
 123:     public Object addActivityWithAgendaListNew(@OperateLogParam @Validated @RequestBody XhyActivity activity, @RequestShId Integer shId, @RequestUser Long userId) {
 124:         // 租户取自登录上下文，避免请求体把活动创建到其他协会
 125:         activity.setShId(shId);
 126:         // 设置创建人id
 127:         activity.setCreateUserId(userId);
 128: 
 129:         //创建活动(并增加议程)，入库逻辑。
 130:         int id = activityService.addActivityWithAgenda(activity, null);
 131: 
 132:         Map<String, Object> map = new HashMap<>();
 133:         map.put("id", id);
 134:         map.put("messageNotice", 0);
 135:         return ResponseUtil.ok(map);
 136:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityServiceImpl sig=addActivityWithAgenda(com.shy.db.entity.XhyActivity,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1186-L1247 incomingBranch=None
```java
1186:     @Transactional(rollbackFor = Exception.class)
1187:     @Override
1188:     public int addActivityWithAgenda(XhyActivity activity, Integer oldId) {
1189:         Date now = new Date();
1190:         activity.setThumbImg(StringUtils.defaultString(activity.getThumbImg()));
1191:         activity.setPointActive(activity.getPointContribution());
1192: 
1193:         if (activity.getPublishStatus() == 1 && activity.getPublishTime() == null) {
1194:             activity.setPublishTime(now);
1195:         }
1196:         if (activity.getShowRegisters() == null) {
1197:             activity.setShowRegisters(false);
1198:         }
1199:         if (activity.getShowRegistersType() == null) {
1200:             activity.setShowRegistersType(false);
1201:         }
1202: 
1203:         //将活动信息保存到数据库
1204:         activity.setClassificationId(CommonUtil.normalizeCsvIds(activity.getClassificationId()));
1205:         activityMapper.insertSelective(activity);
1206:         //保存报名信息
1207:         addSignUpInfo(activity, oldId);
1208: 
1209:         int id = activity.getId();
1210: 
1211:         //活动组织者自定义配置信息
1212:         if (activity.getOrganizersConfigs() != null && !activity.getOrganizersConfigs().isEmpty()) {
1213:             List<ZpActivityOrganizersConfig> organizersConfigs = activity.getOrganizersConfigs();
1214:             organizersConfigs.forEach(e -> e.setActivityId(id));
1215:             organizersConfigService.batchInsert(organizersConfigs);
1216:         }
1217: 
1218:         //保存或者编辑免责声明
1219:         saveOrUpdateDisclaimer(activity);
1220: 
1221:         //给活动增加议程
1222:         addAgendaIfNecessary(activity);
1223:         //给活动增加live现场
1224:         addLiveIfNecessary(activity, now);
1225:         //计算活动费用
1226:         addActivityFeeIfNecessary(activity, now, oldId != null);
1227:         //腾讯会议
1228:         addTencentMeetingIfNecessary(activity);
1229:         //活动跳转配置
1230:         addOrUpdateJumpIfNecessary(activity, oldId != null);
1231:         //活动分组
1232:         addGroupIfNecessary(activity);
1233:         //初始化活动资源分配
1234:         activityResourceService.initActivityResource(activity.getShId(), activity.getId());
1235: 
1236:         //积分规则
1237:         userPointService.addPointRelation(activity.getPointRuleId(), activity.getId().longValue(), UserPointEnum.ACTIVITY_ACTIVE);
1238: 
1239:         activityMapper.updateByPrimaryKeySelective(activity);
1240: 
1241:         // 生成活动微信二维码：发布事件，由监听器在**事务提交后**异步生成
1242:         // （微信生成码 + 上传 COS 是外部调用，放在保存事务里会把事务拖住；2026-09-24 线上 DAS「事务未提交」现场）
1243:         applicationContext.publishEvent(new WxCodeGenEvent(activity.getShId(),
1244:                 WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey(), (long) id));
1245: 
1246:         return id;
1247:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=addSignUpInfo(com.shy.db.entity.XhyActivity,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1249-L1275 incomingBranch=None
```java
1249:     /**
1250:      * 新增/复制活动时创建报名配置（上提自 SignUpInfoService，避免 signup 域引用 activity 实体）。
1251:      */
1252:     public void addSignUpInfo(XhyActivity activity, Integer oldId) {
1253:         if (oldId != null) {
1254:             addSignUpInfoWhenCopyActivity(oldId, activity);
1255:             return;
1256:         }
1257:         XhySignUpInfo signUpInfo = new XhySignUpInfo();
1258:         signUpInfo.setId(SequenceUtils.getLongSequence());
1259:         signUpInfo.setCreateTime(new Date());
1260:         // 先套模板/平台默认（按登录身份），再按添加页已填字段覆盖
1261:         activitySettingTemplateService.saveNewActivitySettings(activity, resolveAdminPrincipalQuietly());
1262:         initSignUpInfoFromAddPage(activity, signUpInfo);
1263:         // 报名缴费时段：添加页与模板预填都可能带值，落库前统一严格校验（成对 / HH:mm / 开始早于结束）。
1264:         // 不校验的话脏值会静默入库：运行时按"不限制"放行（配置看着生效实际没生效），
1265:         // 事后管理员在报名设置页保存又会被 updateById 的校验挡住，整页报名设置都改不了。
1266:         RegPayTimeUtils.assertValidConfig(signUpInfo);
1267:         Long formId = dealForm(activity, null);
1268:         signUpInfo.setFormId(formId);
1269:         Long expertForm = formService.createForm(activity.getShId(), 1, activity.getTitle());
1270:         signUpInfo.setExpertForm(expertForm);
1271: 
1272:         signUpInfoMapper.insertSelective(signUpInfo);
1273:         activity.setSuId(signUpInfo.getId());
1274:         savePayForNewActivity(activity);
1275:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivityOrganizersConfigServiceImpl sig=batchInsert(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityOrganizersConfigServiceImpl.java#L29-L39 incomingBranch=L1212 if (activity.getOrganizersConfigs() != null && !activity.getOrganizersConfigs().isEmpty())
```java
  29:     @Override
  30:     public void batchInsert(List<ZpActivityOrganizersConfig> organizersConfigs) {
  31:         Date date = new Date();
  32:         List<ZpActivityOrganizersConfig> configs = organizersConfigs.stream().filter(e -> e.getOrganizersName() != null).collect(Collectors.toList());
  33:         configs.forEach(e -> {
  34:             e.setCreateTime(date);
  35:             e.setUpdateTime(date);
  36:             e.setDeleted((short) 0);
  37:         });
  38:         organizersConfigMapper.batchInsertSelective(configs);
  39:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=saveOrUpdateDisclaimer(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1470-L1497 incomingBranch=None
```java
1470:     private void saveOrUpdateDisclaimer(XhyActivity activity) {
1471:         XhyActivityInfo activityInfo = findByActivityId(activity.getShId(), activity.getId());
1472:         if (activityInfo == null) {
1473:             if (CommonUtil.isNotBlank(activity.getDisclaimer())
1474:                     || CommonUtil.isNotBlank(activity.getRegistrationNotice())
1475:                     || CommonUtil.isNotBlank(activity.getCancelNotice())) {
1476:                 activityInfo = new XhyActivityInfo();
1477:                 activityInfo.setShId(activity.getShId());
1478:                 activityInfo.setActivityId(activity.getId());
1479:                 activityInfo.setDisclaimer(activity.getDisclaimer());
1480:                 activityInfo.setRegistrationNotice(activity.getRegistrationNotice());
1481:                 activityInfo.setCancelNotice(activity.getCancelNotice());
1482:                 activityInfo.setCreateTime(new Date());
1483:                 activityInfo.setUpdateTime(new Date());
1484:                 activityInfo.setDeleted(false);
1485:                 activityInfoMapper.insertSelective(activityInfo);
1486:             }
1487:         } else {
1488:             Date now = new Date();
1489:             activityInfoMapper.updateDisclaimerAndNotice(
1490:                     activityInfo.getId(),
1491:                     activity.getDisclaimer(),
1492:                     activity.getRegistrationNotice(),
1493:                     activity.getCancelNotice(),
1494:                     now
1495:             );
1496:         }
1497:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=addAgendaIfNecessary(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1589-L1610 incomingBranch=None
```java
1589:     private void addAgendaIfNecessary(XhyActivity activity) {
1590:         List<TkActivityAgenda> agendaList = activity.getAgendaList();
1591: 
1592:         if (Objects.equals(activity.getActivityType(), ActivityTypeEnum.MATCH.getType())) {
1593:             if (agendaList == null || agendaList.isEmpty()) {
1594:                 if (activity.getPublishStatus() != null && activity.getPublishStatus() == 1) {
1595:                     throw new ValidateException("未添加赛事项目，活动无法发布上线！");
1596:                 }
1597:             }
1598:         }
1599: 
1600:         if (agendaList != null && !agendaList.isEmpty()) {
1601:             for (TkActivityAgenda activityAgenda : agendaList) {
1602:                 activityAgenda.setShId(activity.getShId());
1603:                 activityAgenda.setDeleted(0);
1604:                 activityAgenda.setActivityId(activity.getId());
1605:                 Long id = SequenceUtils.getLongSequence();
1606:                 activityAgenda.setId(id);
1607:             }
1608:             activityAgendaService.batchInsert(agendaList);
1609:         }
1610:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=addLiveIfNecessary(com.shy.db.entity.XhyActivity,java.util.Date) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1578-L1587 incomingBranch=None
```java
1578:     private void addLiveIfNecessary(XhyActivity activity, Date now) {
1579:         if (activity.getActivityLive() != null) {
1580:             ZpActivityLive activityLive = activity.getActivityLive();
1581:             activityLive.setActivityId(activity.getId());
1582:             activityLive.setShId(activity.getShId());
1583:             activityLive.setCreateTime(now);
1584:             activityLive.setUpdateTime(now);
1585:             activityLiveMapper.insertSelective(activityLive);
1586:         }
1587:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=addActivityFeeIfNecessary(com.shy.db.entity.XhyActivity,java.util.Date,boolean) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1612-L1627 incomingBranch=None
```java
1612:     private void addActivityFeeIfNecessary(XhyActivity activity, Date now, boolean isCopy) {
1613:         if (activity.getFeeList() != null && !activity.getFeeList().isEmpty()) {
1614:             activity.getFeeList().forEach(e -> {
1615:                 e.setId(SequenceUtils.getLongSequence());
1616:                 e.setSuId(activity.getSuId());
1617:                 if (e.getOnline() == null) {
1618:                     e.setOnline(true);
1619:                 }
1620:                 if (!isCopy) {
1621:                     e.setCreateTime(now);
1622:                     e.setUpdateTime(now);
1623:                 }
1624:             });
1625:             feeMapper.batchInsertSelectiveWithoutGeneratedKeys(activity.getFeeList());
1626:         }
1627:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=addTencentMeetingIfNecessary(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1569-L1576 incomingBranch=None
```java
1569:     private void addTencentMeetingIfNecessary(XhyActivity activity) {
1570:         ZpTencentMeeting tencentMeeting = activity.getTencentMeeting();
1571:         if (tencentMeeting != null) {
1572:             tencentMeeting.setSubjectId(activity.getId().longValue());
1573:             tencentMeeting.setType(2);
1574:             tencentMeetingService.create(tencentMeeting);
1575:         }
1576:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=addOrUpdateJumpIfNecessary(com.shy.db.entity.XhyActivity,boolean) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1529-L1546 incomingBranch=None
```java
1529:     private void addOrUpdateJumpIfNecessary(XhyActivity activity, boolean isCopy) {
1530:         // 考级和棋类赛事需要处理跳转配置
1531:         if (!Arrays.asList(ActivityTypeEnum.LEVEL_EXAMINATION.getType(), ActivityTypeEnum.CHESS_MATCH.getType()).contains(activity.getActivityType()) || isCopy) {
1532:             return;
1533:         }
1534: 
1535:         ZpActivityJump activityJump = activity.getActivityJump();
1536:         if (activityJump == null) {
1537:             // 考级必须配置跳转内容，棋类赛事可选
1538:             if (Objects.equals(activity.getActivityType(), ActivityTypeEnum.LEVEL_EXAMINATION.getType())) {
1539:                 throw new ValidateException("请配置跳转内容！");
1540:             }
1541:             return;
1542:         }
1543:         activityJump.setActivityId(activity.getId());
1544:         activityJump.setShId(activity.getShId());
1545:         addOrUpdateJump(activityJump);
1546:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.ActivityServiceImpl sig=addGroupIfNecessary(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1506-L1527 incomingBranch=None
```java
1506:     private void addGroupIfNecessary(XhyActivity activity) {
1507:         if (!ActivityTypeEnum.hasGroups().contains(activity.getActivityType())) {
1508:             return;
1509:         }
1510:         List<XhySignUpGroup> groupList = activity.getGroupList();
1511:         if (groupList == null || groupList.isEmpty()) {
1512:             if (activity.getPublishStatus() != null && activity.getPublishStatus() == 1) {
1513:                 throw new ValidateException("未添加赛事分组，活动无法发布上线！");
1514:             }
1515:         }
1516:         if (groupList != null && !groupList.isEmpty()) {
1517:             Date now = new Date();
1518:             groupList.forEach(e -> {
1519:                 e.setId(SequenceUtils.getLongSequence());
1520:                 e.setShId(activity.getShId());
1521:                 e.setSuId(activity.getSuId());
1522:                 e.setCreateTime(now);
1523:                 e.setUpdateTime(now);
1524:             });
1525:             groupMapper.batchInsertSelectiveWithoutGeneratedKeys(groupList);
1526:         }
1527:     }
```

### [12] role=service depth=2 class=com.shy.db.service.impl.ActivityResourceServiceImpl sig=initActivityResource(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L572-L583 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=2 class=com.shy.db.service.impl.UserPointServiceImpl sig=addPointRelation(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L601-L618 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.ActivityServiceImpl sig=addSignUpInfoWhenCopyActivity(java.lang.Integer,com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1277-L1302 incomingBranch=L1253 if (oldId != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.service.impl.ActivitySettingTemplateServiceImpl sig=saveNewActivitySettings(com.shy.db.entity.XhyActivity,com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L225-L283 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.ActivityServiceImpl sig=resolveAdminPrincipalQuietly() file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1461-L1468 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.ActivityServiceImpl sig=initSignUpInfoFromAddPage(com.shy.db.entity.XhyActivity,com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1322-L1392 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=3 class=com.shy.db.util.RegPayTimeUtils sig=assertValidConfig(com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L34-L60 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.ActivityServiceImpl sig=dealForm(com.shy.db.entity.XhyActivity,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1304-L1320 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=createForm(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=3 class=com.shy.db.service.impl.ActivityServiceImpl sig=savePayForNewActivity(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1394-L1417 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.db.service.impl.ActivityServiceImpl sig=findByActivityId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1499-L1503 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.ActivityAgendaServiceImpl sig=batchInsert(java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L409-L412 incomingBranch=L1600 if (agendaList != null && !agendaList.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
