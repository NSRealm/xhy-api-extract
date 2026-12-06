# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::8a7eab6bfd9d2d06`
- routeId: `8a7eab6bfd9d2d06`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/minaAdmin/apply_user/audit`
- resolvedPath: `/minaAdmin/apply_user/audit`
- controller: `MinaAdminMemberApplyController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaAdminMemberApplyController#audit(java.lang.Integer,com.shy.db.dto.MemberApplyAuditDto,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java`
- handlerSummary: 入会/入驻审核通过
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [aop.admin-operate-log] 管理员操作审计日志（@AdminOperateLog / @OperateLogParam）；evidence: `xhy-common/src/main/java/com/shy/common/interceptor/OperateLog/AdminOperateLogInterceptor.java#L37-L69`、`xhy-common/src/main/java/com/shy/common/annotation/AdminOperateLog.java#L18-L22`、`xhy-common/src/main/java/com/shy/common/annotation/OperateLogParam.java#L16-L19`、`xhy-common/src/main/java/com/shy/common/enums/AdminOperateEnum.java#L12-L81`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| applyDto | body | com.shy.db.dto.MemberApplyAuditDto | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（56 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L193`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L197`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L206`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L193`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L197`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L206`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_admin_user_role, xhy_company, xhy_form, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_config, xhy_global_form_config, xhy_member_apply, xhy_member_offer, xhy_member_offer_candidate, xhy_no_job_level_config, xhy_no_rule, xhy_oa_apply, xhy_process, xhy_process_log, xhy_process_node, xhy_user, zp_chamber, zp_chamber_branch, zp_job, zp_pay_notify
- tablesWritten: xhy_form_answer, xhy_member_apply, xhy_member_offer, xhy_member_offer_candidate, xhy_no_job_level_config, xhy_no_rule, xhy_process, xhy_process_log, zp_pay_notify

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKeyWithTenant(apply.getId(),shId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L196 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKey(process.getSubjectId()) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L674 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKeyWithTenant(applyId,shId) | branch=L216 switch (auditStatus) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L118 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKey(applyId) | branch=L200 if (auditStatus == 3) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L156 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKeyWithTenant(applyId,shId) | branch=L200 if (auditStatus == 3) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L157 | via=dao-method-heuristic
- #6 | kind=write | sqlOp=DML | table=xhy_member_apply | operation=memberApplyMapper.updateByPrimaryKeySelective(updateItem) | branch=L693 if (applyStatus != userApply.getApplyStatus()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L725 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #7 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByPrimaryKey(jobId) | branch=L218 if (memberApply.getApplyType() == 11) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByPrimaryKey(notifyId) | branch=L123 if (memberApply.getPayId() != null && memberApply.getPayId() > 0) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.insertSelective(payNotify) | branch=L183 if (payNotify.getId() == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184 | via=InsertSelectiveMapper.insertSelective
- #10 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) | branch=L183 else !(payNotify.getId() == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #11 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByPrimaryKey(processId) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #12 | kind=read | sqlOp=SELECT | table=xhy_member_offer_candidate | operation=candidateMapper.selectByExampleLimitOne(applyExample) | branch=L180 else !(apply.getApplyType() == 11) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L141 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByPrimaryKey(nodeId) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=write | sqlOp=DML | table=xhy_process_log | operation=processLogMapper.insertSelective(processLog) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40 | via=InsertSelectiveMapper.insertSelective
- #15 | kind=write | sqlOp=DML | table=xhy_member_offer_candidate | operation=candidateMapper.updateByPrimaryKeySelective(update) | branch=L145 if (skipElection && isPending(existApply)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L328 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #16 | kind=read | sqlOp=SELECT | table=xhy_member_offer_candidate | operation=candidateMapper.selectByExampleLimitOne(example) | branch=L180 else !(apply.getApplyType() == 11) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L393 | via=dao-method-heuristic
- #17 | kind=write | sqlOp=UPDATE | table=xhy_member_offer | operation=memberOfferMapper.updateSortByAdd(shId,branchId,offer.getSortOrder(),1) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L711 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L20-27
- #18 | kind=write | sqlOp=DML | table=xhy_member_offer | operation=memberOfferMapper.insertSelective(offer) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L720 | via=InsertSelectiveMapper.insertSelective
- #19 | kind=write | sqlOp=DML | table=xhy_member_offer_candidate | operation=candidateMapper.insertSelective(candidate) | branch=L180 else !(apply.getApplyType() == 11) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L349 | via=InsertSelectiveMapper.insertSelective
- #20 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #21 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #22 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExampleLimitOne(example) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L936 | via=dao-method-heuristic
- #26 | kind=read | sqlOp=SELECT | table=xhy_member_offer_candidate | operation=candidateMapper.selectCountByExample(example) | branch=L180 else !(apply.getApplyType() == 11) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L355 | via=SelectCountByExampleMapper.selectCountByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #28 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #29 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #30 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #31 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByPrimaryKeySelective(process) | branch=L73 if (expectedNodeId == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #32 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByExampleSelective(update,example) | branch=L64 if (result.isWait()) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #33 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #34 | kind=read | sqlOp=SELECT | table=xhy_user | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #35 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #36 | kind=read | sqlOp=SELECT | table=xhy_company | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #37 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExampleLimitOne(example) | branch=L82 if (nextNode == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418 | via=dao-method-heuristic
- #38 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #39 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L357 if (needChamberName) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #40 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #41 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #42 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #43 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #44 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | branch=L690 if (memberId != null && memberId > 0) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #45 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L690 if (memberId != null && memberId > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #46 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L828 | via=SelectByExampleMapper.selectByExample
- #47 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectCountByExample(example) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L902 | via=SelectCountByExampleMapper.selectCountByExample
- #48 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectCountByExample(example) | branch=L85 if (CommonUtil.isNotBlank(offer.getMemberNo())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L504 | via=SelectCountByExampleMapper.selectCountByExample
- #49 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=certNoMapper.selectByExample(example) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470 | via=SelectByExampleMapper.selectByExample
- #50 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(roleExample) | branch=L194 if (!userIds.isEmpty()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198 | via=SelectByExampleMapper.selectByExample
- #51 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(branchExample) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218 | via=SelectByExampleMapper.selectByExample
- #52 | kind=read | sqlOp=SELECT | table=xhy_oa_apply | operation=oaApplyMapper.selectByPrimaryKey(process.getSubjectId()) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OrgOperatorSupport.java#L85 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #53 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.selectByExample(example) | branch=L64 if ("and".equals(curNode.getAuditType()) && curNode.getOperateUserId() != null && operateUserResolverReg...) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L117 | via=SelectByExampleMapper.selectByExample
- #54 | kind=write | sqlOp=DML | table=xhy_no_rule | operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) | branch=L446 if (!noBo.getAllFragments().isEmpty()) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447 | via=dao-method-heuristic
- #55 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #56 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=xhyMemberOfferMapper.selectByExample(example) | branch=L160 if (isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224 | via=SelectByExampleMapper.selectByExample
- #57 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | branch=L209 if (memberApply.getProcessId() != null) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample
- #58 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #59 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #60 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L690 if (memberId != null && memberId > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #61 | kind=write | sqlOp=UPDATE | table=xhy_no_rule | operation=noRuleMapper.incrCurrentValue(ruleId,inc) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyCertNoMapper.xml#L29-35
- #62 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=noRuleMapper.selectByPrimaryKey(ruleId) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #63 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L79-88
- #64 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L91-100
- #65 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.lockByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L83 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L52-62
- #66 | kind=write | sqlOp=DML | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.insertSelective(config) | branch=L84 if (config == null) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97 | via=InsertSelectiveMapper.insertSelective
- #67 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L65-73
- #68 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L101 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L37-46
- #69 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoConfigServiceImpl.java#L41 | via=dao-method-heuristic
- #70 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L151 if (skipElection) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample
- #71 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample
- #72 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L690 if (memberId != null && memberId > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #73 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L147 | via=dao-method-heuristic
- #74 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L154 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.DeclareClient | method=getRecordById(java.lang.Long) | targetApp=xhy-declare | path=/admin/declaration/server/getRecordById | branch=L53 if (CollUtil.isNotEmpty(nodes)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(apply.getId() == null,"applyId不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L193
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(memberApply == null,"申请不存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L197
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L205 if (memberApply.getApplyJob() == null) | snippet=new ValidateException(!Objects.equals(memberApply.getLinkId(),0L) ? "请选择任职职务" : "请选择会员等级！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L206
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L172 if (job == null) | snippet=new ValidateException("参数错误，未找到职务信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L173
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L385 if (job == null) | snippet=new ValidateException("参数错误，未找到职务信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L386
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L119 if (memberApply == null) | snippet=new ValidateException("未找到申请信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L120
- #7 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L83 if (!Objects.equals(adminBranch,targetBranchId)) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L84
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L158 if (memberApply == null) | snippet=new ValidateException("未找到申请信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L159
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(process == null,"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(curNode == null,"未找到当前节点！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(auditDto.getUserId() == null || auditDto.getUserId() <= 0,"请输入操作人信息") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L425 if (payNotify.getPayStatus() != 1 && payNotify.getPayType() == 3) | snippet=new ValidateException("请先去处理对公转账审核！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L426
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L428 if (payNotify.getRefundStatus() == 3) | snippet=new ValidateException("用户订单已退款，无法通过审核！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L429
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L180 else !(apply.getApplyType() == 11) | snippet=AssertUtils.error(branchId == null || jobId == null || userId == null,"任职申请缺少机构或职务") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L136
- #19 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (request == null) | snippet=new BizException("系统异常，未获取到请求") | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38
- #20 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L44 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L32 if (!isAuditing(process)) | snippet=new ValidateException(message) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L451 if (curNode.getStartTime() != null && curNode.getStartTime().after(new Date())) | snippet=new ValidateException("审批还未开始！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L453
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L455 if (curNode.getEndTime() != null && curNode.getEndTime().before(new Date())) | snippet=new ValidateException("审批已结束！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L457
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(!operateUserResolverRegistry.canAudit(ctx),"没有操作权限") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(CommonUtil.isNotBlank(dto.getFormFile()) && !ordinary,"当前节点不支持上传审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L557
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(node.getFormId() == null && hasData,"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L563
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(dto.getFormId() != null && !Objects.equals(node.getFormId(),dto.getFormId()),"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L564
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(templateRequired && CommonUtil.isBlank(dto.getFormFile()),"请上传审核表") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L571
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getCurNodeId() == null,"请刷新当前节点后重新上传文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L573
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted()) || !Objects.equals(form.getShId(),process.getShId()) || !Objects.equals(form.getUseTo()... | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L574
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getFormFile().length() > 1024 || !XhyStorageUrlUtils.isTrustedStorageUrl(dto.getFormFile()),"请上传有效的审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L577
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | snippet=AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | snippet=AssertUtils.error(formBo.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045
- #34 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | snippet=AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046
- #35 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3068 if (pageMultiNum > multiLimit) | snippet=new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName())) | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069
- #36 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | snippet=new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54
- #37 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId()) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70
- #38 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(shId == null,"协会信息不能为空") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L676
- #39 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(userId == null || userId <= 0,"请选择人员") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L677
- #40 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(branchId == null || branchId < 0,"请选择任职机构") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L678
- #41 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(jobId == null || jobId <= 0,"请选择任职职务") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L679
- #42 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(user == null,"未找到人员信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L682
- #43 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(!Objects.equals(user.getShId(),shId),"人员不属于当前协会") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L683
- #44 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(job == null || !Objects.equals(job.getShId(),shId) || Objects.equals(job.getDeleted(),1),"任职职务不存在") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L686
- #45 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(!Objects.equals(job.getType(),2),"请选择任职职务") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L687
- #46 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135
- #47 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #48 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L76 if (type == null) | snippet=new ValidateException("未知的节点类型: " + nodeTypeCode) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77
- #49 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L80 if (handler == null) | snippet=new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81
- #50 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72
- #51 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L209 if (memberApply.getProcessId() != null) | snippet=AssertUtils.error(node == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L118
- #52 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L96 if (depth++ > MAX_TRANSIT_DEPTH) | snippet=new ValidateException("一次性节点跳过链过深，可能存在环形引用！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97
- #53 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(offer != null,"该人员已有任职") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L937
- #54 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L151 if (skipElection) | snippet=AssertUtils.error(offer == null || shId == null,"任职信息有误！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L80
- #55 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L151 if (skipElection) | snippet=new ValidateException(enrichErrorMessage(e.getMessage(),offer)) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L100
- #56 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L77 if (operatorUserIds.isEmpty()) | snippet=new ValidateException(operateUserResolverRegistry.countersignMissMessage(curNode.getOperateUserType())) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OperationNodeHandler.java#L79
- #57 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84
- #58 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L690 if (memberId != null && memberId > 0) | snippet=AssertUtils.error(occupied >= maxCommitteeOffer,"您的任职申请已达到上限，请联系秘书处") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L58
- #59 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L365 if (existsOfferNo(shId,memberNo,excludeOfferId)) | snippet=new ValidateException("任职编号:{}已存在！",memberNo) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L366
- #60 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L484 if (availableNo == null) | snippet=new ValidateException("连续{}个任职编号均已被占用，请检查编号规则或手动占用情况后重试！",retryMax) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L486
- #61 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #62 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L339 if (CommonUtil.collectionIsNull(change)) | snippet=new ValidateException("请先设置可递增的编号规则！") | ev=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340
- #63 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L46 if (throwException != null && throwException) | snippet=new BizException(errorMsg) | ev=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47
- #64 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #65 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #66 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #67 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #68 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #69 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserApplyAuditServiceImpl | method=audit(com.shy.db.dto.MemberApplyAuditDto,java.lang.Long,java.lang.Integer) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L190
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserApplyAuditServiceImpl | method=userGetPass(com.shy.db.entity.XhyMemberApply) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L168
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserApplyAuditServiceImpl | method=refuse(java.lang.Integer,java.lang.String,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L113
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=audit(com.shy.common.process.dto.ProcessAuditDto) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberOfferCandidateServiceImpl | method=addFromApply(com.shy.db.entity.XhyMemberApply) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L128
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswer(com.shy.common.bo.FormBo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042
- tx#7 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessPipelineEngine | method=execute(com.shy.db.process.pipeline.ProcessContext) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44
- tx#8 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberOfferServiceImpl | method=addOfferSimple(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L674
- tx#9 annotation=DataSource | src=@DataSource(DataSourceType.READ) | classFqn=com.shy.db.service.impl.MemberOfferApplyQueryServiceImpl | method=countOfferLimit(java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L45
- tx#10 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,readOnly=true) | classFqn=com.shy.db.service.impl.MemberOfferApplyQueryServiceImpl | method=countOfferLimit(java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L46
- tx#11 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocate(java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52
- tx#12 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateJobLevelNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113
- tx#13 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateTagNo(java.lang.Integer,java.lang.Integer,java.lang.Long,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130
- tx#14 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateBranchNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(new MemberApplyAuditNotifyEvent(memberApply,SmsTemplateEnum.CHAMBER_JOIN_ACCEPT.getType())) | branch=L216 switch (auditStatus) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L225
- ev#2 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(new MemberApplyAuditNotifyEvent(memberApply,SmsTemplateEnum.JOIN_REFUSE.getType(),reason)) | branch=L142 if (memberApply.getApplyType() == 11 && !StrUtil.equals(reason,AUDIT_REMARK_APPLY_USER_FINISH)) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L143
- ev#3 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(new MemberApplyApprovedEvent(shId,apply.getId())) | branch=L180 if (apply.getApplyType() == 11) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L411
- ev#4 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(approved ? ctx.toApprovedEvent(this,ctx.getRemark(),sendMessage) : ctx.toRejectedEvent(this,ctx.getRemark(),send... | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47
- ev#5 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeEnteredEvent(this,node)) | branch=L74 if (ctx.getPhase() == Phase.ENTRY && shouldNotifyOnEnter(node.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171
- ev#6 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeLeftEvent(this,node,nextNode)) | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167
- ev#7 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#8 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#9 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#13 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#14 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#15 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=242 | reason=LLM 源码切片仅保留前 24/242 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_member_apply ← operation=memberApplyMapper.updateByPrimaryKeySelective(updateItem) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L725；branch=L693 if (applyStatus != userApply.getApplyStatus())
- 表 zp_pay_notify ← operation=payNotifyMapper.insertSelective(payNotify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184；branch=L183 if (payNotify.getId() == null)
- 表 zp_pay_notify ← operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186；branch=L183 else !(payNotify.getId() == null)
- 表 xhy_process_log ← operation=processLogMapper.insertSelective(processLog) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40；branch=L209 if (memberApply.getProcessId() != null)
- 表 xhy_member_offer_candidate ← operation=candidateMapper.updateByPrimaryKeySelective(update) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L328；branch=L145 if (skipElection && isPending(existApply))
- 表 xhy_member_offer ← operation=memberOfferMapper.updateSortByAdd(shId,branchId,offer.getSortOrder(),1) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L711；branch=L151 if (skipElection)
- 表 xhy_member_offer ← operation=memberOfferMapper.insertSelective(offer) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L720；branch=L151 if (skipElection)
- 表 xhy_member_offer_candidate ← operation=candidateMapper.insertSelective(candidate) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferCandidateServiceImpl.java#L349；branch=L180 else !(apply.getApplyType() == 11)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_process ← operation=processMapper.updateByPrimaryKeySelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75；branch=L73 if (expectedNodeId == null)
- 表 xhy_process ← operation=processMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93；branch=L64 if (result.isWait())
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)
- 表 xhy_no_rule ← operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447；branch=L446 if (!noBo.getAllFragments().isEmpty())
- 表 xhy_no_rule ← operation=noRuleMapper.incrCurrentValue(ruleId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57；branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118；branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135；branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.insertSelective(config) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97；branch=L84 if (config == null)
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100；branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- DeclareClient.getRecordById path=/admin/declaration/server/getRecordById app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54 branch=L53 if (CollUtil.isNotEmpty(nodes))

### C. 条件锚点（重要）
- 本接口共 74 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaAdminMemberApplyController sig=audit(java.lang.Integer,com.shy.db.dto.MemberApplyAuditDto,java.lang.Long) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L57-L64 incomingBranch=None
```java
  57:     @PostMapping("audit")
  58:     @AdminOperateLog(AdminOperateEnum.AUDIT_CHAMBER_APPLY)
  59:     @Idempotent
  60:     @Operation(summary = "入会/入驻审核通过")
  61:     public Object audit(@RequestShId Integer shId, @OperateLogParam @RequestBody MemberApplyAuditDto applyDto, @RequestUser Long userId) throws IllegalAccessException {
  62:         userApplyService.audit(applyDto, userId, shId);
  63:         return ResponseUtil.ok();
  64:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyServiceImpl sig=audit(com.shy.db.dto.MemberApplyAuditDto,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L149-L152 incomingBranch=None
```java
 149:     @Override
 150:     public void audit(MemberApplyAuditDto applyDto, Long userId, Integer shId) {
 151:         userApplyAuditService.audit(applyDto, userId, shId);
 152:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=audit(com.shy.db.dto.MemberApplyAuditDto,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L189-L232 incomingBranch=None
```java
 189:     @Override
 190:     @Transactional(rollbackFor = Exception.class)
 191:     public void audit(MemberApplyAuditDto applyDto, Long userId, Integer shId) {
 192:         XhyMemberApply apply = applyDto.getMemberApply();
 193:         AssertUtils.error(apply.getId() == null, "applyId不能为空！");
 194:         Integer auditStatus = apply.getAuditStatus();
 195:         // 管理端必须按当前租户取申请，防止用其他协会的 applyId 审核
 196:         XhyMemberApply memberApply = memberApplyMapper.selectByPrimaryKeyWithTenant(apply.getId(), shId);
 197:         AssertUtils.error(memberApply == null, "申请不存在！");
 198:         // 审核是写操作，同样按申请的归属机构收口：分会管理员只能审本机构的申请
 199:         branchScopeGuard.assertApplyBranch(memberApply);
 200:         if (auditStatus == 3) {
 201:             ignore(apply.getId());
 202:             return;
 203:         }
 204: 
 205:         if (memberApply.getApplyJob() == null) {
 206:             throw new ValidateException(!Objects.equals(memberApply.getLinkId(), 0L) ? "请选择任职职务" : "请选择会员等级！");
 207:         }
 208:         // 入会申请审核-带流程
 209:         if (memberApply.getProcessId() != null) {
 210:             XhyProcess process = processService.findProcessById(memberApply.getProcessId());
 211:             // 如果当前申请有流程，则进入流程
 212:             doAuditProcess(userId, auditStatus == 1 ? 1 : -1, apply.getReason(), process, applyDto.getFormAnswers(), applyDto.getNodeId());
 213:             return;
 214:         }
 215:         // 代申请入会或者企业入驻
 216:         switch (auditStatus) {
 217:             case 1:
 218:                 if (memberApply.getApplyType() == 11) {
 219:                     userGetPass(memberApply);
 220:                 } else {
 221:                     settleUserGetPass(memberApply, memberApply.getApplyJob());
 222:                 }
 223:                 // 通知放事务提交后异步发送（事件由 MemberApplyAuditNotifyListener 消费），
 224:                 // 避免因通知失败回滚已通过的会员创建
 225:                 eventPublisher.publishEvent(new MemberApplyAuditNotifyEvent(memberApply,
 226:                         SmsTemplateEnum.CHAMBER_JOIN_ACCEPT.getType()));
 227:                 break;
 228:             case 2:
 229:                 refuse(memberApply.getShId(), apply.getReason(), apply.getId());
 230:                 break;
 231:         }
 232:     }
```

### [4] role=component depth=3 class=com.shy.db.util.MemberBranchScopeGuard sig=assertApplyBranch(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L97-L110 incomingBranch=None
```java
  97:     /**
  98:      * 申请的归属机构收口：任职申请优先 {@code offer_branch}（拟任职机构），为空时退回 {@code branch_id}。
  99:      *
 100:      * <p>申请类数据（入会 / 任职）两个字段都可能承载机构，统一在这里取，避免各处各写一遍口径。</p>
 101:      *
 102:      * @param apply 申请记录（为空时不校验）
 103:      */
 104:     public void assertApplyBranch(XhyMemberApply apply) {
 105:         if (apply == null) {
 106:             return;
 107:         }
 108:         Integer applyBranchId = apply.getOfferBranch() != null ? apply.getOfferBranch() : apply.getBranchId();
 109:         assertBranch(applyBranchId);
 110:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=ignore(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L148-L151 incomingBranch=L200 if (auditStatus == 3)
```java
 148:     @Override
 149:     public void ignore(Long applyId) {
 150:         ignore(applyId, null);
 151:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ProcessServiceImpl sig=findProcessById(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L71-L74 incomingBranch=L209 if (memberApply.getProcessId() != null)
```java
  71:     @Override
  72:     public XhyProcess findProcessById(Long processId) {
  73:         return processInstanceService.findProcessById(processId);
  74:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=doAuditProcess(java.lang.Long,java.lang.Integer,java.lang.String,com.shy.db.entity.XhyProcess,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L673-L700 incomingBranch=L209 if (memberApply.getProcessId() != null)
```java
 673:     private void doAuditProcess(Long userId, Integer auditStatus, String auditRemark, XhyProcess process, List<FormFieldBo> auditAnswers, Long expectedNodeId) {
 674:         XhyMemberApply userApply = memberApplyMapper.selectByPrimaryKey(process.getSubjectId());
 675:         ProcessAuditDto processAuditDto = new ProcessAuditDto(process.getId(), userId, auditStatus, auditRemark);
 676:         processAuditDto.setAnswer(auditAnswers);
 677:         // 期望节点 = 打开审核页时看到的节点：另一个页面已经审核过时，当前节点已变，
 678:         // 不声明就会把新节点当成这次审核审批掉（流程连跳），这里交给公共的节点校验拦截
 679:         if (expectedNodeId != null) {
 680:             processAuditDto.setCurNodeId(expectedNodeId);
 681:         } else {
 682:             log.warn("入会申请审核未携带期望节点，无法拦截停留页面的重复审核：applyId={}, processId={}, userId={}",
 683:                     process.getSubjectId(), process.getId(), userId);
 684:         }
 685:         ProcessAuditResultVo auditResultVo = applicationService.audit(processAuditDto);
 686: 
 687:         // 根据流程状态更新入会申请状态
 688:         if (auditResultVo != null && auditResultVo.getNextNode() != null) {
 689:             int applyStatus = userApply.getApplyStatus();
 690:             ProcessUserBo processUserBo = new ProcessUserBo();
 691:             processUserBo.setNodeType(auditResultVo.getNextNode().getType());
 692:             userApply.setProcessUserBo(processUserBo);
 693:             if (applyStatus != userApply.getApplyStatus()) {
 694:                 XhyMemberApply item = new XhyMemberApply();
 695:                 item.setId(userApply.getId());
 696:                 item.setApplyStatus(userApply.getApplyStatus());
 697:                 updateApply(item);
 698:             }
 699:         }
 700:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=userGetPass(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L167-L187 incomingBranch=L218 if (memberApply.getApplyType() == 11)
```java
 167:     @Override
 168:     @Transactional(rollbackFor = Exception.class)
 169:     public void userGetPass(XhyMemberApply apply) {
 170:         Integer shId = apply.getShId();
 171:         TKJob job = jobService.findById(apply.getApplyJob());
 172:         if (job == null) {
 173:             throw new ValidateException("参数错误，未找到职务信息！");
 174:         }
 175:         apply.setAuditStatus(1);
 176:         apply.updateApplyStatus(ApplyStatusEnum.COMPLETE.getStatus());
 177:         apply.setAuditTime(new Date());
 178: 
 179:         // 添加会员信息
 180:         if (apply.getApplyType() == 11) {
 181:             approveMemberApply(apply, shId, job);
 182:         } else {
 183:             addMemberOffer(apply, shId, job);
 184:         }
 185: 
 186:         updateApply(apply);
 187:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=settleUserGetPass(com.shy.db.entity.XhyMemberApply,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L381-L396 incomingBranch=L218 else !(memberApply.getApplyType() == 11)
```java
 381:     private void settleUserGetPass(XhyMemberApply apply, Integer jobId) {
 382:         Integer shId = apply.getShId();
 383: 
 384:         TKJob job = jobService.findById(jobId);
 385:         if (job == null) {
 386:             throw new ValidateException("参数错误，未找到职务信息！");
 387:         }
 388: 
 389:         apply.setAuditStatus(1);
 390:         apply.updateApplyStatus(ApplyStatusEnum.COMPLETE.getStatus());
 391:         apply.setAuditTime(new Date());
 392: 
 393:         approveMemberApply(apply, shId, job);
 394: 
 395:         updateApply(apply);
 396:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=refuse(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L113-L146 incomingBranch=L216 switch (auditStatus)
```java
 113:     @Transactional(rollbackFor = Exception.class)
 114:     @Override
 115:     public void refuse(Integer shId, String reason, Long applyId) {
 116:         // 审核拒绝一定发生在某个租户的流程实例内，shId 由流程回调透传；
 117:         // 这里必须先按 id + sh_id 查回申请，避免跨租户按 id 驳回。
 118:         XhyMemberApply memberApply = memberApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId);
 119:         if (memberApply == null) {
 120:             throw new ValidateException("未找到申请信息！");
 121:         }
 122:         // 如果当前申请有已支付未退款的缴费，则不允许拒绝，必须先处理退款
 123:         if (memberApply.getPayId() != null && memberApply.getPayId() > 0) {
 124:             TkPayNotify payNotify = payNotifyService.getById(memberApply.getPayId());
 125:             if (payNotify.getPayStatus() == 1) {
 126:                 payNotify.setRefundStatus(RefundStatusEnum.WAIT_REFUND.getStatus());
 127:                 payNotify.setRefundTime(new Date());
 128:                 payNotify.setUpdateTime(new Date());
 129:                 payNotifyService.saveOrUpdate(payNotify);
 130:             }
 131:         }
 132: 
 133:         memberApply.updateApplyStatus(ApplyStatusEnum.COMPLETE.getStatus());
 134:         memberApply.setAuditStatus(2);
 135:         memberApply.setAuditTime(new Date());
 136:         memberApply.setReason(reason);
 137:         updateApply(memberApply);
 138: 
 139:         // 入会申请 且不是申请人自己操作 则发送通知
 140:         // 通知改到事务提交后发送（事件由 MemberApplyAuditNotifyListener 消费）：原先直接调用会在事务内入队，
 141:         // 事务回滚也会把"审核拒绝"的通知发出去；驳回原因随事件传递
 142:         if (memberApply.getApplyType() == 11 && !StrUtil.equals(reason, AUDIT_REMARK_APPLY_USER_FINISH)) {
 143:             eventPublisher.publishEvent(new MemberApplyAuditNotifyEvent(memberApply,
 144:                     SmsTemplateEnum.JOIN_REFUSE.getType(), reason));
 145:         }
 146:     }
```

### [11] role=component depth=4 class=com.shy.db.util.MemberBranchScopeGuard sig=assertBranch(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L74-L86 incomingBranch=None
```java
  74:     /**
  75:      * 写接口的机构收口：branchId 必须是本机构；null 视为总会（0），分会管理员调用即拒绝。
  76:      */
  77:     public void assertBranch(Integer branchId) {
  78:         int adminBranch = currentAdminBranch();
  79:         if (adminBranch <= HQ_BRANCH_ID) {
  80:             return;
  81:         }
  82:         int targetBranchId = branchId == null ? HQ_BRANCH_ID : branchId;
  83:         if (!Objects.equals(adminBranch, targetBranchId)) {
  84:             throw new NoAuthorityException();
  85:         }
  86:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=ignore(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L153-L165 incomingBranch=L200 if (auditStatus == 3)
```java
 153:     @Override
 154:     public void ignore(Long applyId, Integer shId) {
 155:         XhyMemberApply memberApply = shId == null
 156:                 ? memberApplyMapper.selectByPrimaryKey(applyId)
 157:                 : memberApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId);
 158:         if (memberApply == null) {
 159:             throw new ValidateException("未找到申请信息！");
 160:         }
 161:         memberApply.updateApplyStatus(ApplyStatusEnum.WAIT_CHECK.getStatus());
 162:         memberApply.setAuditStatus(3);
 163:         memberApply.setAuditTime(new Date());
 164:         updateApply(memberApply);
 165:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.ProcessInstanceServiceImpl sig=findProcessById(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L56-L59 incomingBranch=L209 if (memberApply.getProcessId() != null)
```java
  56:     @Override
  57:     public XhyProcess findProcessById(Long processId) {
  58:         return processInstanceSupport.findProcessById(processId);
  59:     }
```

### [14] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=audit(com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128 incomingBranch=L209 if (memberApply.getProcessId() != null)
```java
 105:     /**
 106:      * Pipeline 审批入口。
 107:      *
 108:      * @param auditDto 审批请求
 109:      * @return 审批结果（含日志 ID）
 110:      */
 111:     @Transactional(rollbackFor = Exception.class)
 112:     public ProcessAuditResultVo audit(ProcessAuditDto auditDto) {
 113:         AuditPreparation prepared = prepareAudit(auditDto);
 114:         XhyProcess process = prepared.getProcess();
 115:         XhyProcessNode curNode = prepared.getCurrentNode();
 116: 
 117:         // 驳回备注更新
 118:         process.setRejectRemark(auditDto.getAuditStatus() == -1 ? auditDto.getAuditRemark() : "");
 119: 
 120:         XhyProcessLog processLog = auditWithProcessLog(process, curNode, auditDto);
 121: 
 122:         XhyProcessNode node = runAuditPipeline(process, curNode, auditDto);
 123: 
 124:         ProcessAuditResultVo vo = new ProcessAuditResultVo();
 125:         vo.setProcessLog(processLog);
 126:         vo.setNextNode(node);
 127:         return vo;
 128:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=updateApply(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L720-L726 incomingBranch=L693 if (applyStatus != userApply.getApplyStatus())
```java
 720:     /**
 721:      * 更新申请记录（与 {@link UserApplyServiceImpl#update} 逻辑一致，避免循环依赖）
 722:      */
 723:     private void updateApply(XhyMemberApply updateItem) {
 724:         updateItem.setUpdateTime(new Date());
 725:         memberApplyMapper.updateByPrimaryKeySelective(updateItem);
 726:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.JobServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L273-L276 incomingBranch=L218 if (memberApply.getApplyType() == 11)
```java
 273:     @Override
 274:     public TKJob findById(Integer jobId) {
 275:         return jobMapper.selectByPrimaryKey(jobId);
 276:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=approveMemberApply(com.shy.db.entity.XhyMemberApply,java.lang.Integer,com.shy.db.entity.TKJob) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L398-L412 incomingBranch=L180 if (apply.getApplyType() == 11)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=addMemberOffer(com.shy.db.entity.XhyMemberApply,java.lang.Integer,com.shy.db.entity.TKJob) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L362-L364 incomingBranch=L180 else !(apply.getApplyType() == 11)
```java
 362:     private void addMemberOffer(XhyMemberApply apply, Integer shId, TKJob job) {
 363:         memberOfferCandidateService.addFromApply(apply);
 364:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491 incomingBranch=L123 if (memberApply.getPayId() != null && memberApply.getPayId() > 0)
```java
 488:     @Override
 489:     public TkPayNotify getById(Integer notifyId) {
 490:         return payNotifyMapper.selectByPrimaryKey(notifyId);
 491:     }
```

### [20] role=service depth=4 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=saveOrUpdate(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L181-L188 incomingBranch=L125 if (payNotify.getPayStatus() == 1)
```java
 181:     @Override
 182:     public void saveOrUpdate(TkPayNotify payNotify) {
 183:         if (payNotify.getId() == null) {
 184:             payNotifyMapper.insertSelective(payNotify);
 185:         } else {
 186:             payNotifyMapper.updateByPrimaryKeySelective(payNotify);
 187:         }
 188:     }
```

### [21] role=component depth=5 class=com.shy.db.util.MemberBranchScopeGuard sig=currentAdminBranch() file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L34-L48 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=5 class=com.shy.db.service.support.ProcessInstanceSupport sig=findProcessById(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53 incomingBranch=L209 if (memberApply.getProcessId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService sig=prepareAudit(com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L521-L552 incomingBranch=L209 if (memberApply.getProcessId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService.AuditPreparation sig=getProcess() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L652-L654 incomingBranch=L209 if (memberApply.getProcessId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
