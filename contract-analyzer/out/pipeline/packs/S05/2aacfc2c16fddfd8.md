# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2aacfc2c16fddfd8`
- routeId: `2aacfc2c16fddfd8`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/cert/updateMemberCert`
- resolvedPath: `/mina/wx/cert/updateMemberCert`
- controller: `WxCertController`
- handlerSignature: `com.shy.wx.controller.WxCertController#updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java`
- handlerSummary: 修改会员证书
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| memberCert | body | com.shy.db.dto.MemberCertDto | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（53 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L266`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L271`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L279`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L266`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L271`、`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L279`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_admin_user_role, xhy_cert_audit, xhy_cert_change_result, xhy_company, xhy_form, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_member_cert_change, xhy_member_offer, xhy_no_job_level_config, xhy_no_rule, xhy_oa_apply, xhy_process, xhy_process_log, xhy_process_node, xhy_user, zp_cert, zp_member_cert, zp_member_cert_attach
- tablesWritten: xhy_cert_change_result, xhy_form_answer, xhy_member_cert_change, xhy_no_job_level_config, xhy_no_rule, xhy_process, xhy_process_log, zp_member_cert, zp_member_cert_attach

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByPrimaryKeyWithTenant(certDto.getMemberCertId(),certDto.getShId()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L268 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_cert_change | operation=memberCertChangeMapper.selectByPrimaryKeyWithTenant(certDto.getChangeId(),certDto.getShId()) | branch=L275 if (certDto.getChangeId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L276 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=zp_member_cert | operation=memberCertMapper.updateByPrimaryKeySelective(memberCert) | branch=L295 if (!operateByAdmin) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L298 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=write | sqlOp=DML | table=zp_member_cert | operation=memberCertMapper.updateByPrimaryKey(memberCert) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L346 | via=UpdateByPrimaryKeyMapper.updateByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKeyWithTenant(certId,shId) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L800 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=xhy_cert_audit | operation=certAuditMapper.selectByExampleLimitOne(example) | branch=L275 if (certDto.getChangeId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L77 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_member_cert_change | operation=memberCertChangeMapper.selectByPrimaryKey(changeId) | branch=L461 if (certAudit != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L476 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=write | sqlOp=DML | table=xhy_member_cert_change | operation=memberCertChangeMapper.updateByPrimaryKeySelective(change) | branch=L477 if (change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L484 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByExampleLimitOne(example) | branch=L324 if (StringUtils.isNotBlank(memberCert.getCertNo())) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L787 | via=dao-method-heuristic
- #10 | kind=write | sqlOp=DML | table=xhy_cert_change_result | operation=certChangeResultMapper.insertSelective(certChangeResult) | branch=L463 if (changeId == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76 | via=InsertSelectiveMapper.insertSelective
- #11 | kind=write | sqlOp=DML | table=xhy_cert_change_result | operation=certChangeResultMapper.insertSelective(certChangeResult) | branch=L78 if (operateType == 2) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L87 | via=InsertSelectiveMapper.insertSelective
- #12 | kind=write | sqlOp=DML | table=xhy_member_cert_change | operation=memberCertChangeMapper.insertSelective(change) | branch=L463 if (changeId == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90 | via=InsertSelectiveMapper.insertSelective
- #13 | kind=read | sqlOp=SELECT | table=xhy_member_cert_change | operation=memberCertChangeMapper.selectByPrimaryKey(changeId) | branch=L463 else !(changeId == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L96 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=write | sqlOp=DML | table=xhy_cert_change_result | operation=certChangeResultMapper.updateByPrimaryKeySelective(certChangeResult) | branch=L463 else !(changeId == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L109 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #15 | kind=write | sqlOp=DML | table=xhy_member_cert_change | operation=memberCertChangeMapper.updateByPrimaryKeySelective(change) | branch=L463 else !(changeId == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L112 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #16 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByExampleLimitOne(example) | branch=L699 if (cert.getType() == 1) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L761 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByExampleLimitOne(example) | branch=L699 else !(cert.getType() == 1) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L750 | via=dao-method-heuristic
- #18 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.selectByPrimaryKey(mcId) | branch=L78 if (operateType == 2) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L136 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #19 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(memberCert.getCertId()) | branch=L78 if (operateType == 2) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L138 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=xhy_cert_change_result | operation=certChangeResultMapper.selectByExampleLimitOne(example) | branch=L463 else !(changeId == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L121 | via=dao-method-heuristic
- #21 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #22 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.insertSelective(process) | branch=L477 if (change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45 | via=InsertSelectiveMapper.insertSelective
- #23 | kind=read | sqlOp=SELECT | table=zp_member_cert_attach | operation=memberCertAttachMapper.selectByPrimaryKey(memberCert.getId()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L672 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #24 | kind=write | sqlOp=DML | table=zp_member_cert_attach | operation=memberCertAttachMapper.updateByPrimaryKeySelective(exist) | branch=L674 if (exist != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #25 | kind=write | sqlOp=DML | table=zp_member_cert_attach | operation=memberCertAttachMapper.insertSelective(exist) | branch=L674 else !(exist != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690 | via=InsertSelectiveMapper.insertSelective
- #26 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(memberCert.getCertId()) | branch=L642 if (memberCert.getExpireTime() == null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L651 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #27 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | branch=L382 if (certNoField == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106 | via=dao-method-heuristic
- #28 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #29 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #30 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #31 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #32 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #33 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #34 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #35 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExampleLimitOne(example) | branch=L477 if (change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418 | via=dao-method-heuristic
- #36 | kind=write | sqlOp=DML | table=xhy_process_log | operation=processLogMapper.insertSelective(processLog) | branch=L477 if (change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40 | via=InsertSelectiveMapper.insertSelective
- #37 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByPrimaryKey(processId) | branch=L477 else !(change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #38 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByPrimaryKey(nodeId) | branch=L477 else !(change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #39 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #40 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=certNoMapper.selectByExample(example) | branch=L373 if (StringUtils.isBlank(memberCert.getCertNo())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470 | via=SelectByExampleMapper.selectByExample
- #41 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L78 if (operateType == 2) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #42 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #43 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L3260 if (updateUserInfo) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #44 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByPrimaryKeySelective(process) | branch=L73 if (expectedNodeId == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #45 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByExampleSelective(update,example) | branch=L64 if (result.isWait()) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #46 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L477 if (change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #47 | kind=read | sqlOp=SELECT | table=xhy_user | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L477 if (change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #48 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L477 if (change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #49 | kind=read | sqlOp=SELECT | table=xhy_company | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L477 if (change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #50 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | branch=L477 else !(change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #51 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | branch=L477 else !(change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #52 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #53 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | branch=L477 else !(change.getProcessId() == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374 | via=SelectByExampleMapper.selectByExample
- #54 | kind=write | sqlOp=DML | table=xhy_no_rule | operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) | branch=L446 if (!noBo.getAllFragments().isEmpty()) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447 | via=dao-method-heuristic
- #55 | kind=write | sqlOp=UPDATE | table=xhy_no_rule | operation=noRuleMapper.incrCurrentValue(ruleId,inc) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyCertNoMapper.xml#L29-35
- #56 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=noRuleMapper.selectByPrimaryKey(ruleId) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #57 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L79-88
- #58 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L91-100
- #59 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.lockByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L83 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L52-62
- #60 | kind=write | sqlOp=DML | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.insertSelective(config) | branch=L84 if (config == null) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97 | via=InsertSelectiveMapper.insertSelective
- #61 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L65-73
- #62 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L101 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L37-46
- #63 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L373 if (StringUtils.isBlank(memberCert.getCertNo())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoConfigServiceImpl.java#L41 | via=dao-method-heuristic
- #64 | kind=read | sqlOp=SELECT | table=xhy_oa_apply | operation=oaApplyMapper.selectByPrimaryKey(process.getSubjectId()) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OrgOperatorSupport.java#L85 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #65 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(roleExample) | branch=L194 if (!userIds.isEmpty()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198 | via=SelectByExampleMapper.selectByExample
- #66 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(branchExample) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218 | via=SelectByExampleMapper.selectByExample
- #67 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.selectByExample(example) | branch=L64 if ("and".equals(curNode.getAuditType()) && curNode.getOperateUserId() != null && operateUserResolverReg...) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L117 | via=SelectByExampleMapper.selectByExample
- #68 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #69 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L147 | via=dao-method-heuristic
- #70 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L154 | via=dao-method-heuristic
- #71 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=xhyMemberOfferMapper.selectByExample(example) | branch=L160 if (isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224 | via=SelectByExampleMapper.selectByExample
- #72 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample
- #73 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #74 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #75 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.DeclareClient | method=getRecordById(java.lang.Long) | targetApp=xhy-declare | path=/admin/declaration/server/getRecordById | branch=L53 if (CollUtil.isNotEmpty(nodes)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L265 if (cert == null) | snippet=new ValidateException("未找到证书信息！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L266
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L269 if (memberCert == null || Boolean.TRUE.equals(memberCert.getDeleted()) || !memberCert.getCertId().equals...) | snippet=new ValidateException("未找到可修改的证书记录！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L271
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L277 if (certChange == null || Boolean.TRUE.equals(certChange.getDeleted()) || !memberCert.getId().equals(cer...) | snippet=new ValidateException("未找到可修改的申请记录！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L279
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L287 if (!operateByAdmin && certAudit == null) | snippet=new ValidateException("证书暂不支持修改！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L288
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L329 if (!cert.getIsOnlyOne()) | snippet=new ValidateException("保存失败，证书编号已存在！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L330
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L366 if (results.isEmpty()) | snippet=new ValidateException("证书字段信息不能为空！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L367
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L701 if (StringUtils.isBlank(companyName)) | snippet=new ValidateException("单位名称必填！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L702
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L705 if (exist != null) | snippet=new ValidateException("证书单位名称已存在！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L707
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L711 if (StringUtils.isBlank(idCard)) | snippet=new ValidateException("身份证号码必填！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L712
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L715 if (exist != null) | snippet=new ValidateException("证书身份证号码已存在！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L717
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L463 else !(changeId == null) | snippet=AssertUtils.error(change == null || Boolean.TRUE.equals(change.getDeleted()),"未找到审核记录") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L97
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L463 else !(changeId == null) | snippet=AssertUtils.error(change.getAuditResultId() == null,"未找到待审核快照") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L98
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L463 else !(changeId == null) | snippet=AssertUtils.error(certChangeResult == null,"未找到待审核快照") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L104
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #19 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L78 if (operateType == 2) | snippet=AssertUtils.error(memberCert == null,"未找到证书信息！") | ev=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L137
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 if (change.getProcessId() == null) | snippet=AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | snippet=new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 if (change.getProcessId() == null) | snippet=AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId()) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(process == null,"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(curNode == null,"未找到当前节点！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(auditDto.getUserId() == null || auditDto.getUserId() <= 0,"请输入操作人信息") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L76 if (type == null) | snippet=new ValidateException("未知的节点类型: " + nodeTypeCode) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77
- #32 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L80 if (handler == null) | snippet=new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72
- #34 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 if (change.getProcessId() == null) | snippet=AssertUtils.error(node == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L118
- #35 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L96 if (depth++ > MAX_TRANSIT_DEPTH) | snippet=new ValidateException("一次性节点跳过链过深，可能存在环形引用！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97
- #36 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L32 if (!isAuditing(process)) | snippet=new ValidateException(message) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33
- #37 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L451 if (curNode.getStartTime() != null && curNode.getStartTime().after(new Date())) | snippet=new ValidateException("审批还未开始！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L453
- #38 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L455 if (curNode.getEndTime() != null && curNode.getEndTime().before(new Date())) | snippet=new ValidateException("审批已结束！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L457
- #39 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(!operateUserResolverRegistry.canAudit(ctx),"没有操作权限") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491
- #40 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(CommonUtil.isNotBlank(dto.getFormFile()) && !ordinary,"当前节点不支持上传审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L557
- #41 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(node.getFormId() == null && hasData,"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L563
- #42 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(dto.getFormId() != null && !Objects.equals(node.getFormId(),dto.getFormId()),"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L564
- #43 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L477 else !(change.getProcessId() == null) | snippet=AssertUtils.error(templateRequired && CommonUtil.isBlank(dto.getFormFile()),"请上传审核表") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L571
- #44 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getCurNodeId() == null,"请刷新当前节点后重新上传文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L573
- #45 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted()) || !Objects.equals(form.getShId(),process.getShId()) || !Objects.equals(form.getUseTo()... | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L574
- #46 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getFormFile().length() > 1024 || !XhyStorageUrlUtils.isTrustedStorageUrl(dto.getFormFile()),"请上传有效的审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L577
- #47 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | snippet=AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044
- #48 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | snippet=AssertUtils.error(formBo.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045
- #49 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | snippet=AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046
- #50 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3068 if (pageMultiNum > multiLimit) | snippet=new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName())) | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069
- #51 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L339 if (CommonUtil.collectionIsNull(change)) | snippet=new ValidateException("请先设置可递增的编号规则！") | ev=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340
- #52 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #53 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #54 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L77 if (operatorUserIds.isEmpty()) | snippet=new ValidateException(operateUserResolverRegistry.countersignMissMessage(curNode.getOperateUserType())) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OperationNodeHandler.java#L79
- #55 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84
- #56 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L46 if (throwException != null && throwException) | snippet=new BizException(errorMsg) | ev=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47
- #57 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #58 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #59 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #60 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #61 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #62 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CertServiceImpl | method=updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Boolean,java.lang.Long) | evidence=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L361
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberCertServiceImpl | method=updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Boolean,java.lang.Long) | evidence=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1474
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberCertLifecycleSupport | method=updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Boolean,java.lang.Long) | evidence=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L262
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.support.MemberCertChangeWriteSupport | method=addMemberCertChangeRecord(java.lang.Integer,java.lang.Integer,com.shy.db.dto.MemberCertDto) | evidence=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L55
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.support.MemberCertChangeWriteSupport | method=updateMemberCertChangeAuditResult(java.lang.Long,com.shy.db.dto.MemberCertDto) | evidence=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L94
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230
- tx#7 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=start(com.shy.common.process.dto.StartProcessRequest) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386
- tx#8 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=audit(com.shy.common.process.dto.ProcessAuditDto) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111
- tx#9 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessPipelineEngine | method=execute(com.shy.db.process.pipeline.ProcessContext) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44
- tx#10 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswer(com.shy.common.bo.FormBo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042
- tx#11 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocate(java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52
- tx#12 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateJobLevelNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113
- tx#13 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateTagNo(java.lang.Integer,java.lang.Integer,java.lang.Long,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130
- tx#14 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateBranchNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new MemberCertWxNotifyEvent(certDto.getShId(),memberCert.getUserId(),memberCert.getId(),SystemMessageTypeEnu... | branch=L350 if (memberCert.getUserId() != null && memberCert.getUserId() != 0 && certDto.isNoticeReceiver()) | evidence=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L352
- ev#2 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=applicationContext.publishEvent(new MemberCertOfferBindEvent(certDto.getShId(),certDto.getOfferId(),mcId)) | branch=L511 if (certDto.getOfferId() != null && certDto.getOfferId() > 0) | evidence=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L512
- ev#3 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221
- ev#4 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(approved ? ctx.toApprovedEvent(this,ctx.getRemark(),sendMessage) : ctx.toRejectedEvent(this,ctx.getRemark(),send... | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47
- ev#5 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#6 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#7 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#8 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeEnteredEvent(this,node)) | branch=L74 if (ctx.getPhase() == Phase.ENTRY && shouldNotifyOnEnter(node.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171
- ev#9 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeLeftEvent(this,node,nextNode)) | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#13 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#14 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#15 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=227 | reason=LLM 源码切片仅保留前 24/227 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_member_cert ← operation=memberCertMapper.updateByPrimaryKeySelective(memberCert) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L298；branch=L295 if (!operateByAdmin)
- 表 zp_member_cert ← operation=memberCertMapper.updateByPrimaryKey(memberCert) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L346
- 表 xhy_member_cert_change ← operation=memberCertChangeMapper.updateByPrimaryKeySelective(change) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L484；branch=L477 if (change.getProcessId() == null)
- 表 xhy_cert_change_result ← operation=certChangeResultMapper.insertSelective(certChangeResult) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76；branch=L463 if (changeId == null)
- 表 xhy_cert_change_result ← operation=certChangeResultMapper.insertSelective(certChangeResult) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L87；branch=L78 if (operateType == 2)
- 表 xhy_member_cert_change ← operation=memberCertChangeMapper.insertSelective(change) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90；branch=L463 if (changeId == null)
- 表 xhy_cert_change_result ← operation=certChangeResultMapper.updateByPrimaryKeySelective(certChangeResult) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L109；branch=L463 else !(changeId == null)
- 表 xhy_member_cert_change ← operation=memberCertChangeMapper.updateByPrimaryKeySelective(change) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L112；branch=L463 else !(changeId == null)
- 表 xhy_process ← operation=processMapper.insertSelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45；branch=L477 if (change.getProcessId() == null)
- 表 zp_member_cert_attach ← operation=memberCertAttachMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679；branch=L674 if (exist != null)
- 表 zp_member_cert_attach ← operation=memberCertAttachMapper.insertSelective(exist) callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690；branch=L674 else !(exist != null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_process_log ← operation=processLogMapper.insertSelective(processLog) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40；branch=L477 if (change.getProcessId() == null)
- 表 xhy_process ← operation=processMapper.updateByPrimaryKeySelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75；branch=L73 if (expectedNodeId == null)
- 表 xhy_process ← operation=processMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93；branch=L64 if (result.isWait())
- 表 xhy_no_rule ← operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447；branch=L446 if (!noBo.getAllFragments().isEmpty())
- 表 xhy_no_rule ← operation=noRuleMapper.incrCurrentValue(ruleId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57；branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118；branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135；branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.insertSelective(config) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97；branch=L84 if (config == null)
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100；branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- DeclareClient.getRecordById path=/admin/declaration/server/getRecordById app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54 branch=L53 if (CollUtil.isNotEmpty(nodes))

### C. 条件锚点（重要）
- 本接口共 71 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxCertController sig=updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L133-L139 incomingBranch=None
```java
 133:     @PostMapping("updateMemberCert")
 134:     @Operation(summary = "修改会员证书")
 135:     @Idempotent
 136:     public Object updateMemberCert(@RequestBody @Validated(Valid.Update.class) MemberCertDto memberCert, @RequestUser Long userId) {
 137:         Long mcId = certService.updateMemberCert(memberCert, false, userId);
 138:         return ResponseUtil.ok(mcId);
 139:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Boolean,java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L355-L364 incomingBranch=None
```java
 355:     /**
 356:      * @param certDto
 357:      * @param operateByAdmin 小程序端(用户操作)不能修改mobile,同时变更需要审核
 358:      * @param userId
 359:      */
 360:     @Override
 361:     @Transactional(rollbackFor = Exception.class)
 362:     public Long updateMemberCert(MemberCertDto certDto, Boolean operateByAdmin, Long userId) {
 363:         return memberCertService.updateMemberCert(certDto, operateByAdmin, userId);
 364:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberCertServiceImpl sig=updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Boolean,java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1473-L1477 incomingBranch=None
```java
1473:     @Override
1474:     @Transactional(rollbackFor = Exception.class)
1475:     public Long updateMemberCert(MemberCertDto certDto, Boolean operateByAdmin, Long userId) {
1476:         return memberCertLifecycleSupport.updateMemberCert(certDto, operateByAdmin, userId);
1477:     }
```

### [4] role=component depth=3 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Boolean,java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L262-L358 incomingBranch=None
```java
 262:     @Transactional(rollbackFor = Exception.class)
 263:     public Long updateMemberCert(MemberCertDto certDto, Boolean operateByAdmin, Long userId) {
 264:         ZpCert cert = getCertByIdAndShId(certDto.getCertId(), certDto.getShId());
 265:         if (cert == null) {
 266:             throw new ValidateException("未找到证书信息！");
 267:         }
 268:         ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKeyWithTenant(certDto.getMemberCertId(), certDto.getShId());
 269:         if (memberCert == null || Boolean.TRUE.equals(memberCert.getDeleted())
 270:                 || !memberCert.getCertId().equals(certDto.getCertId())) {
 271:             throw new ValidateException("未找到可修改的证书记录！");
 272:         }
 273: 
 274:         XhyCertAudit certAudit;
 275:         if (certDto.getChangeId() != null) {
 276:             XhyMemberCertChange certChange = memberCertChangeMapper.selectByPrimaryKeyWithTenant(certDto.getChangeId(), certDto.getShId());
 277:             if (certChange == null || Boolean.TRUE.equals(certChange.getDeleted())
 278:                     || !memberCert.getId().equals(certChange.getMcId())) {
 279:                 throw new ValidateException("未找到可修改的申请记录！");
 280:             }
 281:             certAudit = certAuditService.getByCertId(certDto.getShId(), certDto.getCertId(),
 282:                     certChange.getOperateType());
 283:         } else {
 284:             certAudit = certAuditService.getByCertId(certDto.getShId(), certDto.getCertId(), 2);
 285:         }
 286:         //小程序（mms）端上传的证书需要审核
 287:         if (!operateByAdmin && certAudit == null) {
 288:             throw new ValidateException("证书暂不支持修改！");
 289:         }
 290:         //微信小程序未传userId，导致接收人丢失，后端填充
 291:         if (certDto.getUserId() == null) {
 292:             certDto.setUserId(memberCert.getUserId());
 293:         }
 294: 
 295:         if (!operateByAdmin) {
 296:             //证书设置为待审核
 297:             memberCert.setAuditStatus(0);
 298:             memberCertMapper.updateByPrimaryKeySelective(memberCert);
 299: 
 300:             //已颁发的编辑，启动流程
 301:             if (memberCert.getAwardStatus() == 1) {
 302:                 certDto.setUploadUser(userId);
 303:                 startProcess(certDto, certAudit);
 304:             }
 305: 
 306:             return memberCert.getId();
 307:         }
 308:         Date now = new Date();
 309:         //字段映射
 310:         List<FormFieldBo> formFieldBos = resolveFormFields(certDto);
 311:         applyMemberCertFormFields(formFieldBos, memberCert, now);
 312:         //校验证书唯一性
 313:         checkMemberCertOnlyOne(memberCert, cert);
 314: 
 315:         memberCert.setUpdateTime(now);
 316:         memberCert.setUserId(certDto.getUserId());
 317:         memberCert.setCompanyId(certDto.getCompanyId());
 318:         if (certDto.getAwardStatus() != null) {
 319:             memberCert.setAwardStatus(certDto.getAwardStatus());
 320:         }
 321:         memberCert.setMultPageIds(certDto.getMultPageIds());
 322: 
 323:         //如果修改后的数据证书编号已存在,进行逻辑删除
 324:         if (StringUtils.isNotBlank(memberCert.getCertNo())) {
 325:             ZpMemberCert exist = getMemberCertByCertNo(certDto.getShId(), memberCert.getCertNo(), memberCert.getId(), cert.getId());
 326:             //排除数据库中查到的数据是自身的问题
 327:             if (exist != null) {
 328:                 //没开唯一性判断，证书编号唯一
 329:                 if (!cert.getIsOnlyOne()) {
 330:                     throw new ValidateException("保存失败，证书编号已存在！");
 331:                 }
 332:             }
 333:         }
 334: 
 335:         try {
 336:             // 处理certImg要设置为空的情况
 337:             formFieldBos.stream().filter(e -> CERT_IMG.getFieldProperty().equals(e.getFieldProperty())).findFirst()
 338:                     .ifPresent(imgCert -> {
 339:                         memberCert.setCertImg(imgCert.getAnswer());
 340:                         memberCert.setCertPdf("");
 341:                     });
 342:         } catch (Exception e) {
 343:             log.error(e.getMessage(), e);
 344:         }
 345: 
 346:         memberCertMapper.updateByPrimaryKey(memberCert);
 347: 
 348:         publishOfferBindIfPresent(certDto, memberCert.getId());
 349: 
 350:         if (memberCert.getUserId() != null && memberCert.getUserId() != 0
 351:                 && certDto.isNoticeReceiver()) {
 352:             applicationContext.publishEvent(new MemberCertWxNotifyEvent(
 353:                     certDto.getShId(), memberCert.getUserId(), memberCert.getId(),
 354:                     SystemMessageTypeEnum.MEMBER_CERT_NOTICE, null));
 355:         }
 356: 
 357:         return memberCert.getId();
 358:     }
```

### [5] role=component depth=4 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=getCertByIdAndShId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L796-L801 incomingBranch=None
```java
 796:     private ZpCert getCertByIdAndShId(Integer certId, Integer shId) {
 797:         if (certId == null || shId == null) {
 798:             return null;
 799:         }
 800:         return certMapper.selectByPrimaryKeyWithTenant(certId, shId);
 801:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.CertAuditServiceImpl sig=getByCertId(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L73-L78 incomingBranch=L275 if (certDto.getChangeId() != null)
```java
  73:     @Override
  74:     public XhyCertAudit getByCertId(Integer shId, Integer certId, Integer type) {
  75:         ZPExample example = new ZPExample(XhyCertAudit.class);
  76:         example.and().andEqualTo("certId", certId).andEqualTo("type", type).andEqualTo("deleted", false);
  77:         return certAuditMapper.selectByExampleLimitOne(example);
  78:     }
```

### [7] role=component depth=4 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=startProcess(com.shy.db.dto.MemberCertDto,com.shy.db.entity.XhyCertAudit) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L460-L489 incomingBranch=L301 if (memberCert.getAwardStatus() == 1)
```java
 460:     private void startProcess(MemberCertDto certDto, XhyCertAudit certAudit) {
 461:         if (certAudit != null) {
 462:             Long changeId = certDto.getChangeId();
 463:             if (changeId == null) {
 464:                 //启动流程
 465:                 changeId = memberCertChangeWriteSupport.addMemberCertChangeRecord(certAudit.getShId(), certAudit.getType(), certDto);
 466:                 certDto.setChangeId(changeId);
 467:             } else {
 468:                 // 驳回重提：同步覆盖待审核快照，否则 auditDetail 仍读首次提交内容
 469:                 memberCertChangeWriteSupport.updateMemberCertChangeAuditResult(changeId, certDto);
 470:             }
 471:             if (CollUtil.isNotEmpty(certDto.getFormAnswers())) {
 472:                 XhyFormAnswer formAnswers = getFormAnswers(certDto, certAudit);
 473:                 formService.saveAnswers(formAnswers, false);
 474:             }
 475: 
 476:             XhyMemberCertChange change = memberCertChangeMapper.selectByPrimaryKey(changeId);
 477:             if (change.getProcessId() == null) {
 478:                 XhyProcess process = processApplicationService.start(StartProcessRequest.builder()
 479:                         .shId(certDto.getShId()).subjectId(changeId)
 480:                         .processType(ProcessTypeEnum.CERT_AUDIT.getType())
 481:                         .processTemplateId(certAudit.getProcessTemplateId())
 482:                         .applyUserId(certDto.getUploadUser()).build());
 483:                 change.setProcessId(process.getId());
 484:                 memberCertChangeMapper.updateByPrimaryKeySelective(change);
 485:             } else {
 486:                 processApplicationService.audit(new ProcessAuditDto(change.getProcessId(), certDto.getUploadUser(), 1, "内容修改，重新提交"));
 487:             }
 488:         }
 489:     }
```

### [8] role=component depth=4 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=resolveFormFields(com.shy.db.dto.MemberCertDto) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L360-L363 incomingBranch=None
```java
 360:     public List<FormFieldBo> resolveFormFields(MemberCertDto certDto) {
 361:         // 实现在 MemberCertFormFieldSupport（#4049 环1），此处保留签名转发
 362:         return memberCertFormFieldSupport.resolveFormFields(certDto);
 363:     }
```

### [9] role=component depth=4 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=applyMemberCertFormFields(java.util.List,com.shy.db.entity.ZpMemberCert,java.util.Date) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L365-L423 incomingBranch=None
```java
 365:     public void applyMemberCertFormFields(List<FormFieldBo> results, ZpMemberCert memberCert, Date now) {
 366:         if (results.isEmpty()) {
 367:             throw new ValidateException("证书字段信息不能为空！");
 368:         }
 369:         fieldMapping(memberCert, results);
 370: 
 371:         FormFieldBo fieldBo = results.get(0);
 372:         //如果没有证书编号，则根据规则生成一个
 373:         if (StringUtils.isBlank(memberCert.getCertNo())) {
 374:             String no = certNoGenerateSpi.genCertNo(memberCert.getShId(), results, memberCert.getCertId());
 375:             memberCert.setCertNo(no);
 376:         }
 377: 
 378:         //填充表单答案的证书编号
 379:         if (StringUtils.isNotBlank(memberCert.getCertNo())) {
 380:             FormFieldBo certNoField = results.stream().filter(e -> CERT_NO.getFieldProperty().equals(e.getFieldProperty())).findAny().orElse(null);
 381:             //如果没有证书编号字段，需要去数据库查
 382:             if (certNoField == null) {
 383:                 XhyFormField formField = formService.getFieldByProperty(memberCert.getShId(), fieldBo.getFormId(), CERT_NO.getFieldProperty());
 384:                 if (formField != null) {
 385:                     certNoField = formField.trans2Bo();
 386:                     certNoField.setAnswerItems(Collections.singletonList(new FormAnswerItem(memberCert.getCertNo())));
 387:                     results.add(certNoField);
 388:                 }
 389:             } else {
 390:                 certNoField.setAnswerItems(Collections.singletonList(new FormAnswerItem(memberCert.getCertNo())));
 391:             }
 392:         }
 393: 
 394:         XhyFormAnswer formAnswer = new XhyFormAnswer();
 395:         formAnswer.setAnswers(results);
 396:         formAnswer.setShId(memberCert.getShId());
 397:         formAnswer.setRecordId(memberCert.getId());
 398:         formAnswer.setCreateTime(now);
 399:         formAnswer.setUpdateTime(now);
 400:         formAnswer.setFormId(fieldBo.getFormId());
 401:         formAnswer.setId(SequenceUtils.getLongSequence());
 402:         formService.saveAnswers(formAnswer, false);
 403: 
 404:         //证书接收人实际为mc表的userId，因为通知需要发给userId对应的那个人，而且接收人需要登录到小程序能在我的证书看见那个证书
 405:         // 优化证书所属逻辑： 现在前端证书所属 为下拉选择框 从下拉可选项中选择的 参数certDto 会携带 userId 携带了 userId 则可设置证书所属
 406:         Long uploadUser = memberCert.getUploadUser();
 407:         Long userId = memberCert.getUserId();
 408:         // console 的 uploadUser 是 0L , mms 和微信小程序 有 uploadUser 可理解为操作人
 409:         if (uploadUser != null && uploadUser != 0L) {
 410:             // 有uploadUser 则是mms和小程序用户自己操作 处理 mms 上传和会员自己上传的情况 操作人就是证书所属
 411:             memberCert.setUserId(uploadUser);
 412:             memberCert.setCompanyId(memberCert.getCompanyId());
 413:         } else if (userId != null && userId != 0L) {
 414:             // 不然就看有没有携带userId 携带了userId 就设置证书所属
 415:             memberCert.setUserId(userId);
 416:             memberCert.setCompanyId(memberCert.getCompanyId());
 417:         } else {
 418:             // 既不是 mms 和小程序用户自己操作， 也没带userId 的情况
 419:             // 就是 console 证书所属为空
 420:             memberCert.setUserId(0L);
 421:             memberCert.setCompanyId(memberCert.getCompanyId());
 422:         }
 423:     }
```

### [10] role=component depth=4 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=checkMemberCertOnlyOne(com.shy.db.entity.ZpMemberCert,com.shy.db.entity.ZpCert) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L694-L720 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=component depth=4 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=getMemberCertByCertNo(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L778-L788 incomingBranch=L324 if (StringUtils.isNotBlank(memberCert.getCertNo()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=component depth=4 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=publishOfferBindIfPresent(com.shy.db.dto.MemberCertDto,java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L510-L514 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=component depth=5 class=com.shy.db.service.support.MemberCertChangeWriteSupport sig=addMemberCertChangeRecord(java.lang.Integer,java.lang.Integer,com.shy.db.dto.MemberCertDto) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L55-L92 incomingBranch=L463 if (changeId == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=component depth=5 class=com.shy.db.service.support.MemberCertChangeWriteSupport sig=updateMemberCertChangeAuditResult(java.lang.Long,com.shy.db.dto.MemberCertDto) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L94-L113 incomingBranch=L463 else !(changeId == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=component depth=5 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=getFormAnswers(com.shy.db.dto.MemberCertDto,com.shy.db.entity.XhyCertAudit) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L491-L502 incomingBranch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264 incomingBranch=L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService sig=start(com.shy.common.process.dto.StartProcessRequest) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L383-L417 incomingBranch=L477 if (change.getProcessId() == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService sig=audit(com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128 incomingBranch=L477 else !(change.getProcessId() == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=component depth=5 class=com.shy.db.service.support.MemberCertFormFieldSupport sig=resolveFormFields(com.shy.db.dto.MemberCertDto) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertFormFieldSupport.java#L34-L39 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=5 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=fieldMapping(com.shy.db.entity.ZpMemberCert,java.util.List) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L622-L648 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.cert.spi.CertNoGenerateSpiImpl sig=genCertNo(java.lang.Integer,java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/cert/spi/CertNoGenerateSpiImpl.java#L28-L31 incomingBranch=L373 if (StringUtils.isBlank(memberCert.getCertNo()))
```java
  28:     @Override
  29:     public String genCertNo(Integer shId, List<FormFieldBo> results, Integer certId) {
  30:         return xhyNoService.genCertNo(shId, results, certId.longValue());
  31:     }
```

### [22] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByProperty(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1586-L1590 incomingBranch=L382 if (certNoField == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=component depth=5 class=com.shy.db.service.impl.MemberCertLifecycleSupport sig=getMemberCertByCompanyName(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L753-L762 incomingBranch=L699 if (cert.getType() == 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
