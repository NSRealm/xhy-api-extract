# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::0dec37db2cd2c16b`
- routeId: `0dec37db2cd2c16b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/practitioner/auditRegistration`
- resolvedPath: `/admin/practitioner/auditRegistration`
- controller: `AdminPractitionerController`
- handlerSignature: `com.shy.admin.controller.AdminPractitionerController#auditRegistration(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerController.java`
- handlerSummary: 审核登记记录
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
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| registrationId | queryOrForm | java.lang.Long | True |  |  |
| auditStatus | queryOrForm | java.lang.Integer | False |  |  |
| reason | queryOrForm | java.lang.String | False |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（11 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L222`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L228`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L231`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L222`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L228`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L231`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_actor_type_ref, xhy_no_job_level_config, xhy_no_rule, xhy_practitioner, xhy_practitioner_registration, xhy_practitioner_type_config, xhy_user, zp_cert, zp_chamber, zp_login, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_form_answer, xhy_no_job_level_config, xhy_no_rule, xhy_practitioner_registration, xhy_user_message

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_practitioner_registration | operation=registrationMapper.selectByPrimaryKey(registrationId) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L225 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_practitioner_registration | operation=registrationMapper.selectByPrimaryKeyWithTenant(registrationId,shId) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L226 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.selectByPrimaryKey(registration.getPractitionerId()) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L234 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.selectByPrimaryKeyWithTenant(registration.getPractitionerId(),shId) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L235 | via=dao-method-heuristic
- #5 | kind=write | sqlOp=DML | table=xhy_practitioner_registration | operation=registrationMapper.updateByPrimaryKeySelective(registration) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L260 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #6 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=configMapper.getTypeInfo(practitionerType) | branch=L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #7 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=configMapper.getTypeInfo(practitionerType) | branch=L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #8 | kind=read | sqlOp=SELECT | table=zp_cert | operation=configMapper.getTypeInfo(practitionerType) | branch=L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #9 | kind=write | sqlOp=UPDATE | table=xhy_form_answer | operation=answerMapper.upsertSingleFieldAnswer(shId,formId,recordId,staticField.getId(),JsonUtils.objectToJson(answer)) | branch=L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4070 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L22-25
- #10 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectByPrimaryKey(refId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_practitioner_registration | operation=registrationMapper.selectByExampleLimitOne(example) | branch=L243 if (auditStatus == 1) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L100 | via=dao-method-heuristic
- #12 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=certNoMapper.selectByExample(example) | branch=L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470 | via=SelectByExampleMapper.selectByExample
- #13 | kind=write | sqlOp=DML | table=xhy_no_rule | operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) | branch=L446 if (!noBo.getAllFragments().isEmpty()) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=actorTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId) | branch=L94 if (shId != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L87 | via=dao-method-heuristic
- #15 | kind=write | sqlOp=UPDATE | table=xhy_no_rule | operation=noRuleMapper.incrCurrentValue(ruleId,inc) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyCertNoMapper.xml#L29-35
- #16 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=noRuleMapper.selectByPrimaryKey(ruleId) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L79-88
- #18 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L91-100
- #19 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.lockByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L83 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L52-62
- #20 | kind=write | sqlOp=DML | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.insertSelective(config) | branch=L84 if (config == null) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97 | via=InsertSelectiveMapper.insertSelective
- #21 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L65-73
- #22 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L101 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L37-46
- #23 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoConfigServiceImpl.java#L41 | via=dao-method-heuristic
- #24 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #25 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L147 | via=dao-method-heuristic
- #26 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L154 | via=dao-method-heuristic
- #27 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #28 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #29 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #30 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #31 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #32 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #33 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L221 if (Math.abs(auditStatus) != 1) | snippet=new ValidateException("审核状态不合法！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L222
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L227 if (registration == null) | snippet=new ValidateException("未找到登记记录！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L228
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L230 if (registration.getAuditStatus() != 0) | snippet=new ValidateException("该记录已有审核结果！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L231
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L236 if (practitioner == null) | snippet=new ValidateException("未找到从业信息！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L237
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L245 if (effectiveRegistration != null) | snippet=new ValidateException("审核失败，人员已登记于单位：{}",company.getCompanyName()) | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L247
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L114 if (CommonUtil.collectionIsNull(change)) | snippet=new ValidateException("请先设置可递增的编号规则！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L115
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L339 if (CommonUtil.collectionIsNull(change)) | snippet=new ValidateException("请先设置可递增的编号规则！") | ev=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(typeId == null,"类型 id 不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(shId == null,"协会 id 不能为空！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L94 if (shId != null) | snippet=AssertUtils.error(dbType == null,"类型不存在！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319
- #11 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L46 if (throwException != null && throwException) | snippet=new BizException(errorMsg) | ev=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47
- #12 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.PractitionerRegistrationServiceImpl | method=auditRegistration(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer) | evidence=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L219
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#3 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91
- tx#4 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocate(java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52
- tx#5 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateJobLevelNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113
- tx#6 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateTagNo(java.lang.Integer,java.lang.Integer,java.lang.Long,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130
- tx#7 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateBranchNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=64 | reason=LLM 源码切片仅保留前 24/64 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_practitioner_registration ← operation=registrationMapper.updateByPrimaryKeySelective(registration) callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L260
- 表 xhy_form_answer ← operation=answerMapper.upsertSingleFieldAnswer(shId,formId,recordId,staticField.getId(),JsonUtils.objectToJson(answer)) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4070；branch=L249 if (StringUtils.isBlank(registration.getRegistrationNo()))
- 表 xhy_no_rule ← operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447；branch=L446 if (!noBo.getAllFragments().isEmpty())
- 表 xhy_no_rule ← operation=noRuleMapper.incrCurrentValue(ruleId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57；branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118；branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135；branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.insertSelective(config) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97；branch=L84 if (config == null)
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100；branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType()))
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 21 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminPractitionerController sig=auditRegistration(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerController.java#L280-L288 incomingBranch=None
```java
 280:     @PostMapping("auditRegistration")
 281:     @Operation(summary = "审核登记记录",parameters = {
 282:             @Parameter(name = "auditStatus", description = "1 审核通过 -1 审核拒绝")
 283:     })
 284:     @Idempotent
 285:     public Object auditRegistration(@RequestParam Long registrationId, Integer auditStatus, String reason, @RequestShId Integer shId) {
 286:         practitionerService.auditRegistration(registrationId, auditStatus, reason, shId);
 287:         return ResponseUtil.ok();
 288:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PractitionerServiceImpl sig=auditRegistration(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L145-L148 incomingBranch=None
```java
 145:     @Override
 146:     public void auditRegistration(Long registrationId, Integer auditStatus, String reason, Integer shId) {
 147:         practitionerRegistrationService.auditRegistration(registrationId, auditStatus, reason, shId);
 148:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PractitionerRegistrationServiceImpl sig=auditRegistration(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L218-L263 incomingBranch=None
```java
 218:     @Override
 219:     @Transactional(rollbackFor = Exception.class)
 220:     public void auditRegistration(Long registrationId, Integer auditStatus, String reason, Integer shId) {
 221:         if (Math.abs(auditStatus) != 1) {
 222:             throw new ValidateException("审核状态不合法！");
 223:         }
 224:         XhyPractitionerRegistration registration = shId == null
 225:                 ? registrationMapper.selectByPrimaryKey(registrationId)
 226:                 : registrationMapper.selectByPrimaryKeyWithTenant(registrationId, shId);
 227:         if (registration == null) {
 228:             throw new ValidateException("未找到登记记录！");
 229:         }
 230:         if (registration.getAuditStatus() != 0) {
 231:             throw new ValidateException("该记录已有审核结果！");
 232:         }
 233:         XhyPractitioner practitioner = shId == null
 234:                 ? practitionerMapper.selectByPrimaryKey(registration.getPractitionerId())
 235:                 : practitionerMapper.selectByPrimaryKeyWithTenant(registration.getPractitionerId(), shId);
 236:         if (practitioner == null) {
 237:             throw new ValidateException("未找到从业信息！");
 238:         }
 239: 
 240:         // 类型归属改从关联表取，一次取出供本方法内多处复用（编号规则按类型取也是这个 id）
 241:         XhyActorTypeRef actorTypeRef = refOf(practitioner);
 242:         Long practitionerTypeId = actorTypeRef == null ? null : actorTypeRef.getTypeId();
 243:         if (auditStatus == 1) {
 244:             XhyPractitionerRegistration effectiveRegistration = getEffectiveRegistration(registration.getPractitionerId());
 245:             if (effectiveRegistration != null) {
 246:                 XhyCompany company = companyService.findById(effectiveRegistration.getCompanyId(), false);
 247:                 throw new ValidateException("审核失败，人员已登记于单位：{}", company.getCompanyName());
 248:             }
 249:             if (StringUtils.isBlank(registration.getRegistrationNo())) {
 250:                 registration.setRegistrationNo(incRegistrationNo(registration.getShId(), practitionerTypeId));
 251:                 ActorTypeVo practitionerType = shId == null
 252:                         ? practitionerTypeService.getTypeInfo(practitionerTypeId)
 253:                         : practitionerTypeService.getTypeInfo(practitionerTypeId, shId);
 254:                 formService.upsertStaticFieldAnswer(registration.getShId(), practitionerType.getRegistrationFormId(),
 255:                         registrationId, REGISTRATION_NO, Collections.singletonList(new FormAnswerItem(registration.getRegistrationNo())));
 256:             }
 257:         }
 258:         registration.setAuditStatus(auditStatus);
 259:         registration.setUpdateTime(new Date());
 260:         registrationMapper.updateByPrimaryKeySelective(registration);
 261: 
 262:         sendMsgAfterRefuse(auditStatus, reason, practitioner, actorTypeRef);
 263:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.PractitionerRegistrationServiceImpl sig=refOf(com.shy.db.entity.XhyPractitioner) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L70-L76 incomingBranch=None
```java
  70:     /**
  71:      * 取从业记录对应的归属行（关联行与从业记录共享 id）。
  72:      * 单条场景用；列表/循环场景必须用 {@code practitionerQueryService.getActorTypeRefMap(ids)} 批量取，避免在循环里查库。
  73:      */
  74:     private XhyActorTypeRef refOf(XhyPractitioner practitioner) {
  75:         return practitioner == null ? null : actorTypeRefService.getById(practitioner.getId());
  76:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.PractitionerRegistrationServiceImpl sig=getEffectiveRegistration(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L276-L280 incomingBranch=L243 if (auditStatus == 1)
```java
 276:     @Override
 277:     public XhyPractitionerRegistration getEffectiveRegistration(Long practitionerId) {
 278:         // 实现已下沉到 PractitionerQueryService（mapper-only），此处保留对外方法做转发（#4049 环5）
 279:         return practitionerQueryService.getEffectiveRegistration(practitionerId);
 280:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.CompanyServiceImpl sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31 incomingBranch=L245 if (effectiveRegistration != null)
```java
  28:     @Override
  29:     public XhyCompany findById(Long companyId, boolean withContent) {
  30:         return companyQueryService.findById(companyId, withContent);
  31:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.PractitionerRegistrationServiceImpl sig=incRegistrationNo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L107-L123 incomingBranch=L249 if (StringUtils.isBlank(registration.getRegistrationNo()))
```java
 107:     @Override
 108:     public String incRegistrationNo(Integer shId, Long practitionerType) {
 109:         List<XhyNoRule> noRuleList = xhyNoService.getNoRuleList(shId, NoTypeEnum.PRACTITIONER_REGISTRATION.getType(), practitionerType);
 110:         if (noRuleList.isEmpty()) {
 111:             return null;
 112:         }
 113:         List<XhyNoRule> change = noRuleList.stream().filter(e -> XhyNoEnum.incrTypes.contains(e.getType())).collect(Collectors.toList());
 114:         if (CommonUtil.collectionIsNull(change)) {
 115:             throw new ValidateException("请先设置可递增的编号规则！");
 116:         }
 117:         XhyNoGenerateBo xhyNoGenerateBo = new XhyNoGenerateBo();
 118:         xhyNoGenerateBo.setShId(shId);
 119:         xhyNoGenerateBo.setAllFragments(noRuleList);
 120:         xhyNoGenerateBo.setUpdateIncr(true);
 121:         xhyNoGenerateBo.setThrowException(true);
 122:         return xhyNoService.genNo(xhyNoGenerateBo);
 123:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeInfo(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L84-L87 incomingBranch=L249 if (StringUtils.isBlank(registration.getRegistrationNo()))
```java
  84:     @Override
  85:     public ActorTypeVo getTypeInfo(Long practitionerType) {
  86:         return getTypeInfo(practitionerType, null);
  87:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=getTypeInfo(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99 incomingBranch=L249 if (StringUtils.isBlank(registration.getRegistrationNo()))
```java
  89:     @Override
  90:     public ActorTypeVo getTypeInfo(Long practitionerType, Integer shId) {
  91:         if (practitionerType == null) {
  92:             return null;
  93:         }
  94:         if (shId != null) {
  95:             // 先按租户确认类型归属；类型不存在/不属于当前租户时不返回配置
  96:             loadActorType(practitionerType, shId);
  97:         }
  98:         return configMapper.getTypeInfo(practitionerType);
  99:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=upsertStaticFieldAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.StaticFieldPool,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4068-L4071 incomingBranch=L249 if (StringUtils.isBlank(registration.getRegistrationNo()))
```java
4068:     @Override
4069:     public void upsertStaticFieldAnswer(Integer shId, Long formId, Long recordId, StaticFieldPool staticField, List<FormAnswerItem> answer) {
4070:         answerMapper.upsertSingleFieldAnswer(shId, formId, recordId, staticField.getId(), JsonUtils.objectToJson(answer));
4071:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.PractitionerRegistrationServiceImpl sig=sendMsgAfterRefuse(java.lang.Integer,java.lang.String,com.shy.db.entity.XhyPractitioner,com.shy.db.entity.XhyActorTypeRef) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L265-L274 incomingBranch=None
```java
 265:     private void sendMsgAfterRefuse(Integer auditStatus, String reason, XhyPractitioner practitioner, XhyActorTypeRef actorTypeRef) {
 266:         // 归属行缺失时取不到"哪个类型/哪个主体"，与原实现（这两列 NOT NULL）相比只会发生在脏数据上，直接不发
 267:         if (auditStatus != -1 || actorTypeRef == null) {
 268:             return;
 269:         }
 270:         VarReplaceBo varReplaceBo = VarReplaceBo.builder()
 271:                 .reason(reason).build();
 272:         subscribeTemplateService.push(practitioner.getShId(), actorTypeRef.getSubjectId(),
 273:                 actorTypeRef.getTypeId(), SystemMessageTypeEnum.PRACTITIONER_AUDIT_REJECT, varReplaceBo, null);
 274:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.ActorTypeRefServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L40-L43 incomingBranch=None
```java
  40:     @Override
  41:     public XhyActorTypeRef getById(Long refId) {
  42:         return refId == null ? null : actorTypeRefMapper.selectByPrimaryKey(refId);
  43:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getEffectiveRegistration(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L92-L101 incomingBranch=L243 if (auditStatus == 1)
```java
  92:     @Override
  93:     public XhyPractitionerRegistration getEffectiveRegistration(Long practitionerId) {
  94:         // 与 PractitionerRegistrationServiceImpl#getEffectiveRegistration 逐字一致
  95:         ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
  96:         example.or().andEqualTo("practitionerId", practitionerId)
  97:                 .andEqualTo("status", 1).andEqualTo("auditStatus", 1)
  98:                 .andEqualTo("deleted", 0);
  99:         example.setOrderByClause("create_time desc");
 100:         return registrationMapper.selectByExampleLimitOne(example);
 101:     }
```

### [14] role=service depth=4 class=com.shy.db.service.CompanyQueryService sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24 incomingBranch=L245 if (effectiveRegistration != null)
```java
  24:     XhyCompany findById(Long companyId, boolean withContent);
```

### [15] role=service depth=4 class=com.shy.db.service.impl.XhyNoServiceImpl sig=getNoRuleList(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L451-L471 incomingBranch=L249 if (StringUtils.isBlank(registration.getRegistrationNo()))
```java
 451:     /**
 452:      * 根据商会id 编号规则类型 和证书id 查询编号规则列表
 453:      *
 454:      * @param shId       商会id
 455:      * @param noRuleType 编号规则类型
 456:      * @param subjectId  证书id
 457:      * @return 编号规则列表
 458:      */
 459:     @Override
 460:     public List<XhyNoRule> getNoRuleList(Integer shId, Integer noRuleType, Long subjectId) {
 461:         ZPExample example = new ZPExample(XhyNoRule.class);
 462:         example.or()
 463:                 .andEqualTo("shId", shId)
 464:                 .andEqualTo("deleted", 0)
 465:                 .andEqualTo("noRuleType", noRuleType);
 466:         if (subjectId != null) {
 467:             example.and().andEqualTo("subjectId", subjectId);
 468:         }
 469:         example.setOrderByClause("sort_order");
 470:         return certNoMapper.selectByExample(example);
 471:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.XhyNoServiceImpl sig=genNo(com.shy.db.bo.XhyNoGenerateBo) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L332-L360 incomingBranch=L249 if (StringUtils.isBlank(registration.getRegistrationNo()))
```java
 332:     @Override
 333:     public String genNo(XhyNoGenerateBo noBo) {
 334:         List<XhyNoRule> ruleList = noBo.getAllFragments();
 335:         if (CommonUtil.collectionIsNull(ruleList)) {
 336:             return null;
 337:         }
 338:         List<XhyNoRule> change = ruleList.stream().filter(e -> XhyNoEnum.incrTypes.contains(e.getType())).collect(Collectors.toList());
 339:         if (CommonUtil.collectionIsNull(change)) {
 340:             throw new ValidateException("请先设置可递增的编号规则！");
 341:         }
 342:         //一但开始生成编号，则需要抛出异常
 343:         noBo.setThrowException(true);
 344:         // 并发安全取号：对「通用递增」片段先做数据库原子分配（独立短事务），策略只按分配到的值拼号；
 345:         // 未开启该开关的调用方（证书批号、申报号等）保持旧行为：拼号用「读到的当前值 + inc」，游标由调用方推进
 346:         if (noBo.isAtomicAllocate()) {
 347:             allocateIncrFragments(noBo);
 348:         }
 349:         String no = ruleList.stream().map(e -> noRuleFactory.getByType(e.getType(), e.getNoRuleType()).genPartNo(noBo, e))
 350:                 .collect(Collectors.joining());
 351: 
 352:         // 计算递增的次数：**只有非原子分配的老路径**会进来（证书批量号/专家号/申报号/从业者登记号等
 353:         // "内存按 inc 累加拼 N 个号、末尾一次性推进游标"的批量语义）；会员编号/任职编号走原子分配，
 354:         // updateIncr 恒为 false，游标由分配动作本身推进，不会走到这里
 355:         if (noBo.isUpdateIncr()) {
 356:             // 更新当前值
 357:             updateNoRuleCurValue(noBo);
 358:         }
 359:         return no;
 360:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.PractitionerTypeServiceImpl sig=loadActorType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L310-L321 incomingBranch=L94 if (shId != null)
```java
 310:     /**
 311:      * 读类型自身（{@code xhy_actor_type}）：配置行的 shId 与"登记表单主体枚举"都要用它。
 312:      * 类型不存在或不属于该协会时直接抛，避免跨租户写配置。
 313:      */
 314:     private XhyActorType loadActorType(Long typeId, Integer shId) {
 315:         AssertUtils.error(typeId == null, "类型 id 不能为空！");
 316:         AssertUtils.error(shId == null, "协会 id 不能为空！");
 317:         // 租户条件下推 SQL，不再先按主键取回后在内存比对 shId
 318:         XhyActorType dbType = actorTypeService.getById(typeId, shId);
 319:         AssertUtils.error(dbType == null, "类型不存在！");
 320:         return dbType;
 321:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=None
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [19] role=service depth=5 class=com.shy.db.service.impl.XhyNoServiceImpl sig=allocateIncrFragments(com.shy.db.bo.XhyNoGenerateBo) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L382-L431 incomingBranch=L346 if (noBo.isAtomicAllocate())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=5 class=com.shy.db.noRuleStrategy.impl.ConstantTagRule sig=genPartNo(com.shy.db.bo.XhyNoGenerateBo,com.shy.db.entity.XhyNoRule) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/noRuleStrategy/impl/ConstantTagRule.java#L29-L40 incomingBranch=L249 if (StringUtils.isBlank(registration.getRegistrationNo()))
```java
  29:     @Override
  30:     public String genPartNo(XhyNoGenerateBo noBo, XhyNoRule noRule) {
  31:         if (noBo.getTagId() == null) {
  32:             return AssertUtils.throwMsg(noBo.getThrowException(), "未设置编号标签");
  33:         }
  34:         // 递增-会员职级
  35:         XhyNoJobLevelConfig theNoJobLevelConfig = xhyNoConfigService.findByTagId(noRule.getShId(), noRule.getId(), noBo.getTagId());
  36:         if (theNoJobLevelConfig == null || CommonUtil.isBlank(theNoJobLevelConfig.getDefaultValue())) {
  37:             return AssertUtils.throwMsg(noBo.getThrowException(), "请检查当前编号生成规则中的<" + noRule.getFragName() + ">，没有设置对应职级的规则或默认值为空！");
  38:         }
  39:         return theNoJobLevelConfig.getDefaultValue();
  40:     }
```

### [21] role=component depth=5 class=com.shy.db.noRuleStrategy.NoRuleFactory sig=getByType(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/noRuleStrategy/NoRuleFactory.java#L36-L41 incomingBranch=L249 if (StringUtils.isBlank(registration.getRegistrationNo()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.XhyNoServiceImpl sig=updateNoRuleCurValue(com.shy.db.bo.XhyNoGenerateBo) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L433-L449 incomingBranch=L355 if (noBo.isUpdateIncr())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.ActorTypeServiceImpl sig=getById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L82-L90 incomingBranch=L94 if (shId != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
