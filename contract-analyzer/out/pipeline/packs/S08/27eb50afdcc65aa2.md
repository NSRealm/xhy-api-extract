# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::27eb50afdcc65aa2`
- routeId: `27eb50afdcc65aa2`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/expertApply/{id}/audit`
- resolvedPath: `/admin/expertApply/{id}/audit`
- controller: `AdminExpertApplyController`
- handlerSignature: `com.shy.admin.controller.AdminExpertApplyController#audit(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyController.java`
- handlerSummary: 专家入会审核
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
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | path | java.lang.Integer | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| applyStatus | queryOrForm | java.lang.Integer | True |  |  |
| rejectRemark | queryOrForm | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（34 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L821`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L822`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L823`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L821`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L822`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L823`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_actor_type_ref, xhy_apply_field, xhy_company, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_config, xhy_global_form_config, xhy_no_job_level_config, xhy_no_rule, xhy_user, zp_cert, zp_cert_page, zp_cert_page_content, zp_chamber, zp_expert_apply, zp_expert_info, zp_expert_tag, zp_login, zp_member_cert, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_actor_type_ref, xhy_cert_auto_gen_record, xhy_form_answer, xhy_no_job_level_config, xhy_no_rule, xhy_user, xhy_user_message, zp_expert_apply, zp_expert_info, zp_expert_tag, zp_member_cert

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_expert_apply | operation=expertApplyMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L819 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=zp_expert_apply | operation=expertApplyMapper.updateByPrimaryKeySelective(expertApply) | branch=L828 if (applyStatus == 2) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L829 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=write | sqlOp=DML | table=zp_expert_apply | operation=expertApplyMapper.updateByPrimaryKeySelective(expertApply) | branch=L840 if (applyStatus == 3) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L841 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=write | sqlOp=DML | table=zp_expert_apply | operation=expertApplyMapper.updateByPrimaryKeySelective(expertApply) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L874 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #5 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=certNoMapper.selectByExample(example) | branch=L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470 | via=SelectByExampleMapper.selectByExample
- #7 | kind=write | sqlOp=DML | table=zp_expert_info | operation=expertInfoMapper.insertSelective(expertInfo) | branch=L237 if (expertFormInfo.getExpertId() == null) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L244 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=write | sqlOp=DML | table=zp_expert_info | operation=expertInfoMapper.updateByPrimaryKeySelective(expertInfo) | branch=L237 else !(expertFormInfo.getExpertId() == null) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L251 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList) | branch=L6722 if (!answerList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6723 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByPrimaryKey(expertId) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L73 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=write | sqlOp=DML | table=zp_expert_info | operation=expertInfoMapper.updateByPrimaryKeySelective(expertInfo) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L81 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #12 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #13 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=actorTypeMapper.selectByPrimaryKey(typeId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #16 | kind=write | sqlOp=DML | table=xhy_no_rule | operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) | branch=L446 if (!noBo.getAllFragments().isEmpty()) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.getMaxSort(shId) | branch=L237 if (expertFormInfo.getExpertId() == null) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L210 | xmlEvidence=xhy-biz/xhy-biz-expert/src/main/resources/com/shy/db/dao/ZpExpertInfoMapper.xml#L159-161
- #18 | kind=write | sqlOp=DML | table=zp_expert_tag | operation=expertTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) | branch=L55 if (!adds.isEmpty()) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L56 | via=dao-method-heuristic
- #19 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectByUniqueKey(shId,subjectType,subjectId,typeId) | branch=L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L135 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyActorTypeRefMapper.xml#L10-25
- #20 | kind=write | sqlOp=DML | table=xhy_actor_type_ref | operation=actorTypeRefMapper.updateById(exist.getId(),"deleted",false) | branch=L138 if (Boolean.TRUE.equals(exist.getDeleted())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L139 | via=dao-method-heuristic
- #21 | kind=write | sqlOp=DML | table=xhy_actor_type_ref | operation=actorTypeRefMapper.insertSelective(buildRef(refId,shId,subjectType,subjectId,typeId,new Date())) | branch=L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L145 | via=InsertSelectiveMapper.insertSelective
- #22 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample
- #24 | kind=write | sqlOp=DML | table=zp_member_cert | operation=memberCertMapper.insertSelective(memberCert) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1324 | via=InsertSelectiveMapper.insertSelective
- #25 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #26 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | branch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #27 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | branch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #28 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #29 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #30 | kind=read | sqlOp=SELECT | table=xhy_apply_field | operation=applyFieldMapper.selectByExample(example) | branch=L1654 if (isApply) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236 | via=SelectByExampleMapper.selectByExample
- #31 | kind=write | sqlOp=UPDATE | table=xhy_no_rule | operation=noRuleMapper.incrCurrentValue(ruleId,inc) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyCertNoMapper.xml#L29-35
- #32 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=noRuleMapper.selectByPrimaryKey(ruleId) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #33 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L79-88
- #34 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L91-100
- #35 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.lockByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L83 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L52-62
- #36 | kind=write | sqlOp=DML | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.insertSelective(config) | branch=L84 if (config == null) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97 | via=InsertSelectiveMapper.insertSelective
- #37 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L65-73
- #38 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L101 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L37-46
- #39 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoConfigServiceImpl.java#L41 | via=dao-method-heuristic
- #40 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76 | via=dao-method-heuristic
- #41 | kind=read | sqlOp=SELECT | table=zp_expert_tag | operation=expertTagMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L162 | via=SelectByExampleMapper.selectByExample
- #42 | kind=write | sqlOp=DML | table=zp_expert_tag | operation=expertTagMapper.updateByExampleSelective(zpExpertTag,example) | branch=L59 if (!deleteIds.isEmpty()) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L170 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #43 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #44 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L305 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #45 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L306 | via=dao-method-heuristic
- #46 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | branch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #47 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | branch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #48 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #49 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L168 if (userPool != null && userId != null && userId > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69 | via=SelectByExampleMapper.selectByExample
- #50 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #51 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #52 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L147 | via=dao-method-heuristic
- #53 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L154 | via=dao-method-heuristic
- #54 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.insertSelective(user) | branch=L297 if (exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80 | via=InsertSelectiveMapper.insertSelective
- #55 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L297 else !(exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #56 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #57 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #58 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #59 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #60 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #61 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #62 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #63 | kind=write | sqlOp=DML | table=xhy_cert_auto_gen_record | operation=autoGenRecordMapper.insertSelective(record) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAutoGenServiceImpl.java#L59 | via=InsertSelectiveMapper.insertSelective
- #64 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L589 if (StrUtil.isNotBlank(userFormDto.getMobile())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L108 | via=dao-method-heuristic
- #65 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L595 if (StrUtil.isNotBlank(userFormDto.getIdCard())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L160 | via=SelectByExampleMapper.selectByExample
- #66 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L647 if (StringUtils.isNotBlank(user.getMobile())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #67 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L81 if (StringUtils.isBlank(user.getPassword())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #68 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L611 | via=dao-method-heuristic
- #69 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #70 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #71 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | branch=L1343 if (certNoField == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106 | via=dao-method-heuristic
- #72 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L656 if (StringUtils.isNotBlank(user.getIdCard())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150 | via=dao-method-heuristic
- #73 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 else !(requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801 | via=dao-method-heuristic
- #74 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #75 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L831 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #76 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByPrimaryKey(memberCertId) | branch=L832 if (memberCertId != null && cert.getMultiTemplate() && Integer.valueOf(1).equals(cert.getMultiType())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L833 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #77 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L255 | via=dao-method-heuristic
- #78 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L848 | via=dao-method-heuristic
- #79 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L524 if (defaultPageId == null || defaultPageId == 0) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #80 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #81 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(expertApply,"申请不存在") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L821
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(Boolean.TRUE.equals(expertApply.getDeleted()),"申请记录已删除") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L822
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Arrays.asList(0,3).contains(expertApply.getApplyStatus()),"当前申请已审核") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L823
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | snippet=AssertUtils.error(composite.getFormId() == null,"表单id不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L339 if (CommonUtil.collectionIsNull(change)) | snippet=new ValidateException("请先设置可递增的编号规则！") | ev=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(userPage == null,"未找到个人信息页！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L208
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(userPage.getPageFieldAnswers()),"未找到个人信息字段！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L209
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(expertPage == null,"未找到专业信息页！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L212
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(expertPage.getPageFieldAnswers()),"未找到专业信息字段！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L213
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(expertInfo == null,"未找到专家信息！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L74
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L229 if (!duplicated.isEmpty()) | snippet=new ValidateException("该专家类型的资料字段存在重复的属性：" + String.join("、",duplicated) + "，请先在人员类型的字段管理里处理后再申请") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L230
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L610 if (expertInfo != null && (excludeExpertId == null || !excludeExpertId.equals(expertInfo.getId()))) | snippet=new ValidateException("专家已存在!") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L612
- #13 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) | snippet=AssertUtils.error(shId == null || subjectType == null || subjectId == null || typeId == null,"协会、主体类型、主体与类型都不能为空！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L132
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(user == null,"未找到专家个人信息！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L86
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(chamber == null,"协会数据错误！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1319
- #22 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L46 if (throwException != null && throwException) | snippet=new BizException(errorMsg) | ev=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | snippet=new ValidateException("手机号/身份证不能为空") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L297 else !(exist == null) | snippet=AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(cert == null,"证书模板不存在") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1332 if (CollUtil.isEmpty(results)) | snippet=new ValidateException("证书字段信息不能为空！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1333
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L637 if (exist == null || exist.getId() == null) | snippet=new ValidateException("参数错误，未找到用户信息！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | snippet=new ValidateException("保存失败，用户手机号已存在") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | snippet=new ValidateException("请输入手机号码！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | snippet=AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591
- #34 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #35 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH)) | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75
- #36 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | snippet=AssertUtils.error(cert == null,"未找到证书模板！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExpertApplyServiceImpl | method=audit(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) | evidence=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L816
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoServiceImpl | method=genExpertNo(java.lang.Integer,java.util.List) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L286
- tx#4 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExpertFormServiceImpl | method=saveExpertInfo(com.shy.common.dto.ExpertFormInfo) | evidence=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L203
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=copyFormAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6708
- tx#7 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExpertCertServiceImpl | method=genExpertCert(java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L67
- tx#8 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507
- tx#9 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230
- tx#10 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ActorTypeRefServiceImpl | method=upsert(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L128
- tx#11 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocate(java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52
- tx#12 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateJobLevelNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113
- tx#13 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateTagNo(java.lang.Integer,java.lang.Integer,java.lang.Long,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130
- tx#14 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateBranchNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75
- tx#15 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283
- tx#16 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=insertUser(com.shy.db.entity.XhyUser) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#7 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#8 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#9 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#13 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#14 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#15 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#16 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#17 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#18 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#19 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=197 | reason=LLM 源码切片仅保留前 24/197 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_expert_apply ← operation=expertApplyMapper.updateByPrimaryKeySelective(expertApply) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L829；branch=L828 if (applyStatus == 2)
- 表 zp_expert_apply ← operation=expertApplyMapper.updateByPrimaryKeySelective(expertApply) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L841；branch=L840 if (applyStatus == 3)
- 表 zp_expert_apply ← operation=expertApplyMapper.updateByPrimaryKeySelective(expertApply) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L874
- 表 zp_expert_info ← operation=expertInfoMapper.insertSelective(expertInfo) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L244；branch=L237 if (expertFormInfo.getExpertId() == null)
- 表 zp_expert_info ← operation=expertInfoMapper.updateByPrimaryKeySelective(expertInfo) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L251；branch=L237 else !(expertFormInfo.getExpertId() == null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6723；branch=L6722 if (!answerList.isEmpty())
- 表 zp_expert_info ← operation=expertInfoMapper.updateByPrimaryKeySelective(expertInfo) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L81
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)
- 表 xhy_no_rule ← operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447；branch=L446 if (!noBo.getAllFragments().isEmpty())
- 表 zp_expert_tag ← operation=expertTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L56；branch=L55 if (!adds.isEmpty())
- 表 xhy_actor_type_ref ← operation=actorTypeRefMapper.updateById(exist.getId(),"deleted",false) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L139；branch=L138 if (Boolean.TRUE.equals(exist.getDeleted()))
- 表 xhy_actor_type_ref ← operation=actorTypeRefMapper.insertSelective(buildRef(refId,shId,subjectType,subjectId,typeId,new Date())) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L145；branch=L281 if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId))
- 表 zp_member_cert ← operation=memberCertMapper.insertSelective(memberCert) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1324
- 表 xhy_no_rule ← operation=noRuleMapper.incrCurrentValue(ruleId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57；branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118；branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135；branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.insertSelective(config) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97；branch=L84 if (config == null)
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100；branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType()))
- 表 zp_expert_tag ← operation=expertTagMapper.updateByExampleSelective(zpExpertTag,example) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L170；branch=L59 if (!deleteIds.isEmpty())
- 表 xhy_user ← operation=userMapper.insertSelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80；branch=L297 if (exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71；branch=L297 else !(exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_cert_auto_gen_record ← operation=autoGenRecordMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAutoGenServiceImpl.java#L59
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348；branch=L81 if (StringUtils.isBlank(user.getPassword()))
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 64 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminExpertApplyController sig=audit(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyController.java#L74-L79 incomingBranch=None
```java
  74:     @Operation(summary="专家入会审核")
  75:     @PostMapping("/{id}/audit")
  76:     public Object audit(@PathVariable(value = "id") Integer id, @RequestShId Integer shId, @RequestParam Integer applyStatus, String rejectRemark) {
  77:         expertApplyService.audit(id, shId, applyStatus, rejectRemark);
  78:         return ResponseUtil.ok();
  79:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=audit(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L807-L878 incomingBranch=None
```java
 807:     /**
 808:      * 入会审核重构 审核通过时 存储用户申请时 填写的字段信息
 809:      *
 810:      * @param id           mysql expertApply 的id
 811:      * @param shId         商会id
 812:      * @param applyStatus  审核状态
 813:      * @param rejectRemark 拒绝备注
 814:      */
 815:     @Override
 816:     @Transactional(rollbackFor = Exception.class)
 817:     public void audit(Integer id, Integer shId, Integer applyStatus, String rejectRemark) {
 818:         // 审核必须按登录租户查回，避免用自家 shId 去审核别家的申请
 819:         ZpExpertApply expertApply = expertApplyMapper.selectByPrimaryKeyWithTenant(id, shId);
 820: 
 821:         AssertUtils.notNull(expertApply, "申请不存在");
 822:         AssertUtils.error(Boolean.TRUE.equals(expertApply.getDeleted()), "申请记录已删除");
 823:         AssertUtils.error(!Arrays.asList(0, 3).contains(expertApply.getApplyStatus()), "当前申请已审核");
 824: 
 825:         expertApply.setApplyStatus(applyStatus);
 826:         expertApply.setRejectRemark(rejectRemark);
 827:         // 审核拒绝
 828:         if (applyStatus == 2) {
 829:             expertApplyMapper.updateByPrimaryKeySelective(expertApply);
 830:             //审核拒绝 且不是申请人自己操作 则发送通知
 831:             if (!StrUtil.equals(rejectRemark, AUDIT_REMARK_APPLY_USER_FINISH)) {
 832:                 VarReplaceBo varReplaceBo = VarReplaceBo.builder()
 833:                         .reason(StrUtil.blankToDefault(rejectRemark, "（审核方未填写原因）"))
 834:                         .build();
 835:                 subscribeTemplateService.push(shId, expertApply.getApplyUser(), null, SystemMessageTypeEnum.EXPERT_APPLY_FAIL, varReplaceBo, null);
 836:             }
 837:             return;
 838:         }
 839:         //忽略状态
 840:         if (applyStatus == 3) {
 841:             expertApplyMapper.updateByPrimaryKeySelective(expertApply);
 842:             return;
 843:         }
 844: 
 845:         // 入库申请通过 新增专家信息 从 入库申请文档中查询入库答案
 846:         XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(expertApply.getShId());
 847:         // 个人信息页按申请的专家类型出资料：页上若是主表单的字段，类型专属字段的答案会因为 key 对不上而读不出来
 848:         List<FormPageBo> pageBoList = replacePersonPage(shId, globalFormConfig.getExpertForm(), expertApply.getId().longValue(),
 849:                 expertApply.getActorTypeId(),
 850:                 formService.getPagesWithAnswer(shId, globalFormConfig.getExpertForm(), id.longValue(), false));
 851:         ExpertFormInfo expertFormInfo = new ExpertFormInfo();
 852:         expertFormInfo.setShId(shId);
 853:         expertFormInfo.setFormPages(pageBoList);
 854:         List<FormFieldBo> fields = pageBoList.stream().map(FormPageBo::getPageFieldAnswers).flatMap(Collection::stream)
 855:                 .flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
 856:         FormFieldBo expertNoField = fields.stream()
 857:                 .filter(e -> EXPERT_NO.getFieldProperty().equals(e.getFieldProperty()))
 858:                 .findAny().orElse(null);
 859:         if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer())) {
 860:             //生成专家编号
 861:             String expertNo = xhyNoService.genExpertNo(shId, fields);
 862:             expertFormInfo.setExpertNo(expertNo);
 863:             expertNoField.setAnswerItems(Collections.singletonList(new FormAnswerItem(expertNo)));
 864:         }
 865:         // 带上下本次申请选择的专家类型：保存专家时按它建「主体↔类型」归属
 866:         // （专家的类型一律以归属为准，可多个）；默认专家类型、以及老数据没记类型的情况都不建归属
 867:         expertFormInfo.setActorTypeId(expertApply.getActorTypeId() == null
 868:                 ? ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID : expertApply.getActorTypeId());
 869:         expertService.saveExpertInfo(expertFormInfo);
 870:         copySubFormAnswersToExpert(shId, pageBoList, id.longValue(), expertFormInfo.getExpertId());
 871: 
 872:         expertApply.setExpertId(expertFormInfo.getExpertId());
 873:         expertApply.setUpdateTime(new Date());
 874:         expertApplyMapper.updateByPrimaryKeySelective(expertApply);
 875: 
 876:         //生成专家证书
 877:         expertService.genExpertCert(expertFormInfo.getShId(), expertFormInfo.getExpertId());
 878:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH))
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=replacePersonPage(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L219-L233 incomingBranch=None
```java
 219:     /**
 220:      * 申请的个人信息按专家类型出字段；手机号可填写，不沿用正式档案的只读配置。
 221:      */
 222:     private List<FormPageBo> replacePersonPage(Integer shId, Long expertFormId, Long applyId, Long actorTypeId,
 223:                                               List<FormPageBo> pages) {
 224:         Long typeFormId = expertApplyTypeService.getTypeFormId(shId, actorTypeId);
 225:         // applyUser 是经办人，缺失答案不能从其个人资料池补入被推荐专家的资料。
 226:         pages = expertApplyTypeSupport.replacePersonPage(shId, expertFormId, applyId, null, typeFormId, pages);
 227:         pages.stream().filter(page -> Objects.equals(page.getFlag(), SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
 228:                 .flatMap(page -> page.getPageFieldAnswers().stream())
 229:                 .flatMap(answer -> answer.getFields().stream())
 230:                 .filter(field -> MOBILE.getFieldProperty().equals(field.getFieldProperty()))
 231:                 .forEach(field -> field.setEditable(true));
 232:         return pages;
 233:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1603-L1617 incomingBranch=None
```java
1603:     @Override
1604:     public List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, Long recordId, boolean onlyShow) {
1605:         //兼容小程序5.0以下，联络人表单
1606:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
1607:         if (Objects.equals(formConfig.getContactForm(), formId)) {
1608:             BizFormRecordIdComposite composite = BizFormRecordIdComposite.builder()
1609:                     .shId(shId)
1610:                     .formId(formConfig.getCompanyMemberForm())
1611:                     .contactIds(Collections.singletonList(recordId))
1612:                     .pageFlag(SubjectEnum.CONTACT_FIELD_FORM)
1613:                     .build();
1614:             return getBizFormAnswers(composite);
1615:         }
1616:         return getPagesWithAnswer(shId, formId, recordId, onlyShow, false);
1617:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.XhyNoServiceImpl sig=genExpertNo(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L285-L304 incomingBranch=L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer()))
```java
 285:     @Override
 286:     @Transactional(rollbackFor = Exception.class)
 287:     public String genExpertNo(Integer shId, List<FormFieldBo> formAnswers) {
 288:         // 查询对应类型的会员编号规则
 289:         List<XhyNoRule> sortedNoRuleList = getNoRuleList(shId, NoTypeEnum.EXPERT_NO.getType(), null);
 290:         if (CommonUtil.collectionIsNull(sortedNoRuleList)) {
 291:             return null;
 292:         }
 293: 
 294:         //组装数据
 295:         XhyNoGenerateBo noBo = new XhyNoGenerateBo();
 296:         noBo.setShId(shId);
 297:         noBo.setThrowException(true);
 298:         noBo.setAllFragments(sortedNoRuleList);
 299:         noBo.setUpdateIncr(true);
 300:         noBo.setFormAnswers(formAnswers);
 301: 
 302:         // 开始根据编号规则构造会员编号
 303:         return genNo(noBo);
 304:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ExpertServiceImpl sig=saveExpertInfo(com.shy.common.dto.ExpertFormInfo) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L336-L339 incomingBranch=None
```java
 336:     @Override
 337:     public void saveExpertInfo(ExpertFormInfo expertFormInfo) {
 338:         expertFormService.saveExpertInfo(expertFormInfo);
 339:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=copySubFormAnswersToExpert(java.lang.Integer,java.util.List,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L880-L895 incomingBranch=None
```java
 880:     /**
 881:      * 审核通过后将申请记录下的子表单答案复制到专家 recordId
 882:      */
 883:     private void copySubFormAnswersToExpert(Integer shId, List<FormPageBo> pageBoList, Long applyId, Long expertId) {
 884:         List<Long> refFormIds = pageBoList.stream()
 885:                 .flatMap(e -> e.getPageFieldAnswers().stream())
 886:                 .flatMap(e -> e.getFields().stream())
 887:                 .filter(f -> FormFieldTypeEnum.SUB_FORM.getCode().equalsIgnoreCase(f.getParamType()))
 888:                 .map(FormFieldBo::getRefForm)
 889:                 .filter(refForm -> refForm != null && refForm > 0)
 890:                 .distinct()
 891:                 .collect(Collectors.toList());
 892:         for (Long refFormId : refFormIds) {
 893:             formService.copyFormAnswer(shId, refFormId, applyId, expertId);
 894:         }
 895:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.ExpertServiceImpl sig=genExpertCert(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L266-L269 incomingBranch=None
```java
 266:     @Override
 267:     public void genExpertCert(Integer shId, Long expertId) {
 268:         expertCertService.genExpertCert(shId, expertId);
 269:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH))
```java
  90:     @Override
  91:     @Async
  92:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType,
  93:                                                 VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType, SmsSendSourceEnum source) {
  94:         NoticeResult result = new NoticeResult();
  95:         XhyUser user = userService.getById(userId);
  96:         if (user == null) {
  97:             log.info("=====秘信发送失败，userId：{}", userId);
  98:             result.setSuccess(false);
  99:             return CompletableFuture.completedFuture(result);
 100:         }
 101:         return push(shId, user, linkId, messageType, varReplaceBo, sendType, source);
 102:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=getTypeFormId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L185-L197 incomingBranch=None
```java
 185:     @Override
 186:     public Long getTypeFormId(Integer shId, Long actorTypeId) {
 187:         if (actorTypeId == null || DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
 188:             // 默认专家类型：没有额外资料，页面原样用全局专家表单
 189:             return null;
 190:         }
 191:         XhyActorType actorType = actorTypeService.getById(actorTypeId);
 192:         if (actorType == null || !Objects.equals(shId, actorType.getShId())) {
 193:             log.warn("专家类型关联的人员类型不存在或不属于该协会，按默认类型处理。shId={}, actorTypeId={}", shId, actorTypeId);
 194:             return null;
 195:         }
 196:         return actorType.getFormId();
 197:     }
```

### [14] role=component depth=3 class=com.shy.db.service.support.ExpertApplyTypeSupport sig=replacePersonPage(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L51-L114 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getBizFormAnswers(com.shy.common.bo.BizFormRecordIdComposite) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5224-L5238 incomingBranch=L1607 if (Objects.equals(formConfig.getContactForm(),formId))
```java
5224:     @Override
5225:     public List<FormPageBo> getBizFormAnswers(BizFormRecordIdComposite composite) {
5226:         Integer shId = composite.getShId();
5227:         AssertUtils.error(composite.getFormId() == null, "表单id不能为空！");
5228:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
5229:         List<XhyFormPage> pageList = getPageList(shId, composite.getFormId());
5230:         List<XhyFormField> fieldList = getFields(shId, composite.getFormId(), composite.isOnlyShow());
5231:         Map<Long, List<XhyFormField>> fieldMap = fieldList.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
5232:         Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, composite.getFormId(), composite.getRecordId());
5233:         return pageList.stream()
5234:                 // 如果请求中指定了页面类型（pageFlag），则只返回对应类型的页面
5235:                 .filter(e -> composite.getPageFlag() == null || Objects.equals(e.getFlag(), composite.getPageFlag().getSubjectType()))
5236:                 .map(e -> buildPageFieldAnswer(shId, composite, e, ansMap, fieldMap.getOrDefault(e.getId(), new ArrayList<>(0)), formConfig))
5237:                 .collect(Collectors.toList());
5238:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1619-L1633 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.XhyNoServiceImpl sig=getNoRuleList(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L451-L471 incomingBranch=L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.XhyNoServiceImpl sig=genNo(com.shy.db.bo.XhyNoGenerateBo) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L332-L360 incomingBranch=L859 if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.ExpertFormServiceImpl sig=saveExpertInfo(com.shy.common.dto.ExpertFormInfo) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L202-L285 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=copyFormAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6707-L6725 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.ExpertCertServiceImpl sig=genExpertCert(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCertServiceImpl.java#L66-L82 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH))
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [23] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171 incomingBranch=L831 if (!StrUtil.equals(rejectRemark,AUDIT_REMARK_APPLY_USER_FINISH))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.ActorTypeServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L72-L80 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
