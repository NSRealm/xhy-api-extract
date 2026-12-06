# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::5b6eeb691afa11ed`
- routeId: `5b6eeb691afa11ed`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/expertApply/commit`
- resolvedPath: `/mina/wx/expertApply/commit`
- controller: `WxExpertApplyController`
- handlerSignature: `com.shy.wx.controller.WxExpertApplyController#commit(com.shy.db.entity.ZpExpertApply,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java`
- handlerSummary: 专家申请入库 提交申请
- handlerDoc: 重构后的专家申请入库 提交申请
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
| answers | body | com.shy.db.entity.ZpExpertApply | True |  |  |
| myUserId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（51 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L314`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L323`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L331`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L314`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L323`、`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L331`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_admin, xhy_admin_user_role, xhy_apply_field, xhy_company, xhy_expert_apply_type, xhy_form, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_global_process_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_oa_apply, xhy_process, xhy_process_log, xhy_process_node, xhy_user, zp_chamber_branch, zp_expert_apply, zp_expert_apply_describe, zp_expert_info, zp_job
- tablesWritten: xhy_form_answer, xhy_process, xhy_process_log, zp_expert_apply

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_expert_apply | operation=expertApplyMapper.selectByPrimaryKeyWithTenant(apply.getId(),apply.getShId()) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L320 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=zp_expert_apply | operation=expertApplyMapper.insertSelective(apply) | branch=L397 if (exist == null) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L400 | via=InsertSelectiveMapper.insertSelective
- #3 | kind=write | sqlOp=DML | table=zp_expert_apply | operation=expertApplyMapper.updateByPrimaryKeySelective(apply) | branch=L397 else !(exist == null) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L403 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=zp_expert_apply_describe | operation=expertApplyDescribeMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L113 | via=SelectOneByExampleMapper.selectOneByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_expert_apply | operation=expertApplyMapper.selectByExampleLimitOne(example) | branch=L378 if (!isDraft) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L480 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=xhy_global_process_config | operation=processConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=write | sqlOp=DML | table=zp_expert_apply | operation=expertApplyMapper.updateByPrimaryKeySelective(apply) | branch=L427 if (processTemplateId == null || processTemplateId <= 0) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L430 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #8 | kind=write | sqlOp=DML | table=zp_expert_apply | operation=expertApplyMapper.updateByPrimaryKeySelective(updateItem) | branch=L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L440 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #11 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L373 if (user != null) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76 | via=dao-method-heuristic
- #12 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByPrimaryKey(processId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByPrimaryKeySelective(process) | branch=L408 if (!processAuditing) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L59 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #14 | kind=read | sqlOp=SELECT | table=xhy_expert_apply_type | operation=expertApplyTypeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_apply_field | operation=applyFieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByPrimaryKey(nodeId) | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=write | sqlOp=DML | table=xhy_process_log | operation=processLogMapper.insertSelective(processLog) | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40 | via=InsertSelectiveMapper.insertSelective
- #21 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.insertSelective(process) | branch=L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45 | via=InsertSelectiveMapper.insertSelective
- #22 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #23 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=actorTypeMapper.selectByPrimaryKey(typeId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #25 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L656 if (StringUtils.isNotBlank(user.getIdCard())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150 | via=dao-method-heuristic
- #26 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | branch=L408 if (!processAuditing) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #28 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExampleLimitOne(example) | branch=L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418 | via=dao-method-heuristic
- #29 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #30 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #31 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #32 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #33 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #34 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #35 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #36 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByPrimaryKeySelective(process) | branch=L73 if (expectedNodeId == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #37 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByExampleSelective(update,example) | branch=L64 if (result.isWait()) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #38 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #39 | kind=read | sqlOp=SELECT | table=xhy_user | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #40 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #41 | kind=read | sqlOp=SELECT | table=xhy_company | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #42 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #43 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #44 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #45 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L168 if (userPool != null && userId != null && userId > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69 | via=SelectByExampleMapper.selectByExample
- #46 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #47 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(roleExample) | branch=L194 if (!userIds.isEmpty()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198 | via=SelectByExampleMapper.selectByExample
- #48 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(branchExample) | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218 | via=SelectByExampleMapper.selectByExample
- #49 | kind=read | sqlOp=SELECT | table=xhy_oa_apply | operation=oaApplyMapper.selectByPrimaryKey(process.getSubjectId()) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OrgOperatorSupport.java#L85 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #50 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.selectByExample(example) | branch=L64 if ("and".equals(curNode.getAuditType()) && curNode.getOperateUserId() != null && operateUserResolverReg...) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L117 | via=SelectByExampleMapper.selectByExample
- #51 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #52 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #53 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=xhyMemberOfferMapper.selectByExample(example) | branch=L160 if (isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224 | via=SelectByExampleMapper.selectByExample
- #54 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample
- #55 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.DeclareClient | method=getRecordById(java.lang.Long) | targetApp=xhy-declare | path=/admin/declaration/server/getRecordById | branch=L53 if (CollUtil.isNotEmpty(nodes)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(apply.getFormPages()),"请升级小程序！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L314
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L321 if (apply.getId() != null) | snippet=AssertUtils.error(Objects.equals(exist.getApplyStatus(),1),"记录暂不支持修改！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L323
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L330 if (applyDescribe == null || Boolean.TRUE.equals(applyDescribe.getApplyClose())) | snippet=new ValidateException("专家申请已关闭！请联系秘书处处理") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L331
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(userPageDefinition,"未找到个人信息页，请联系秘书处处理！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L343
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | branch=L347 if (!userPages.isEmpty()) | snippet=AssertUtils.notNull(fields,"请提交完整的个人信息字段！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L351
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L378 if (!isDraft) | snippet=AssertUtils.error(existByMobile != null,"当前手机号已提交过申请，请勿重复操作！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L380
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(isDraft && processAuditing,"申请正在审核中，不能保存为草稿；如需修改请先撤回申请") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L394
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L10 if (!expression) | snippet=new BizException(message) | ev=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L321 if (apply.getId() != null) | snippet=AssertUtils.error(apply == null || Boolean.TRUE.equals(apply.getDeleted()),"专家申请记录不存在！") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L212
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L408 if (!processAuditing) | snippet=AssertUtils.error(processId == null,"流程ID不能为空") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L167
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L408 if (!processAuditing) | snippet=AssertUtils.error(process == null,"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L169
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L408 if (!processAuditing) | snippet=AssertUtils.error(Objects.equals(process.getProcessStatus(),ProcessStatusEnum.APPROVE.getType()),"流程已通过，不能重新提交") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L170
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L408 if (!processAuditing) | snippet=AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L174
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L347 if (!userPages.isEmpty()) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L637 if (exist == null || exist.getId() == null) | snippet=new ValidateException("参数错误，未找到用户信息！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | snippet=new ValidateException("保存失败，用户手机号已存在") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | snippet=new ValidateException("请输入手机号码！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(process == null,"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(curNode == null,"未找到当前节点！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(auditDto.getUserId() == null || auditDto.getUserId() <= 0,"请输入操作人信息") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formBo.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3068 if (pageMultiNum > multiLimit) | snippet=new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName())) | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L32 if (!isAuditing(process)) | snippet=new ValidateException(message) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L451 if (curNode.getStartTime() != null && curNode.getStartTime().after(new Date())) | snippet=new ValidateException("审批还未开始！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L453
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L455 if (curNode.getEndTime() != null && curNode.getEndTime().before(new Date())) | snippet=new ValidateException("审批已结束！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L457
- #34 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(!operateUserResolverRegistry.canAudit(ctx),"没有操作权限") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491
- #35 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(CommonUtil.isNotBlank(dto.getFormFile()) && !ordinary,"当前节点不支持上传审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L557
- #36 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(node.getFormId() == null && hasData,"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L563
- #37 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(dto.getFormId() != null && !Objects.equals(node.getFormId(),dto.getFormId()),"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L564
- #38 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(templateRequired && CommonUtil.isBlank(dto.getFormFile()),"请上传审核表") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L571
- #39 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getCurNodeId() == null,"请刷新当前节点后重新上传文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L573
- #40 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted()) || !Objects.equals(form.getShId(),process.getShId()) || !Objects.equals(form.getUseTo()... | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L574
- #41 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getFormFile().length() > 1024 || !XhyStorageUrlUtils.isTrustedStorageUrl(dto.getFormFile()),"请上传有效的审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L577
- #42 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | snippet=new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54
- #43 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId()) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70
- #44 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621
- #45 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L229 if (!duplicated.isEmpty()) | snippet=new ValidateException("该专家类型的资料字段存在重复的属性：" + String.join("、",duplicated) + "，请先在人员类型的字段管理里处理后再申请") | ev=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L230
- #46 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #47 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L76 if (type == null) | snippet=new ValidateException("未知的节点类型: " + nodeTypeCode) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77
- #48 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L80 if (handler == null) | snippet=new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81
- #49 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72
- #50 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null) | snippet=AssertUtils.error(node == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L118
- #51 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L96 if (depth++ > MAX_TRANSIT_DEPTH) | snippet=new ValidateException("一次性节点跳过链过深，可能存在环形引用！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97
- #52 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L77 if (operatorUserIds.isEmpty()) | snippet=new ValidateException(operateUserResolverRegistry.countersignMissMessage(curNode.getOperateUserType())) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OperationNodeHandler.java#L79
- #53 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84
- #54 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #55 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #56 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #57 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #58 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #59 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #60 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ExpertApplyServiceImpl | method=commitApply(com.shy.db.entity.ZpExpertApply,java.lang.Long,java.lang.Boolean) | evidence=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L312
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=audit(com.shy.common.process.dto.ProcessAuditDto) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=start(com.shy.common.process.dto.StartProcessRequest) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswer(com.shy.common.bo.FormBo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessPipelineEngine | method=execute(com.shy.db.process.pipeline.ProcessContext) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(approved ? ctx.toApprovedEvent(this,ctx.getRemark(),sendMessage) : ctx.toRejectedEvent(this,ctx.getRemark(),send... | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47
- ev#2 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeEnteredEvent(this,node)) | branch=L74 if (ctx.getPhase() == Phase.ENTRY && shouldNotifyOnEnter(node.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171
- ev#3 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeLeftEvent(this,node,nextNode)) | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167
- ev#4 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#5 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#6 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=217 | reason=LLM 源码切片仅保留前 24/217 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_expert_apply ← operation=expertApplyMapper.insertSelective(apply) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L400；branch=L397 if (exist == null)
- 表 zp_expert_apply ← operation=expertApplyMapper.updateByPrimaryKeySelective(apply) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L403；branch=L397 else !(exist == null)
- 表 zp_expert_apply ← operation=expertApplyMapper.updateByPrimaryKeySelective(apply) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L430；branch=L427 if (processTemplateId == null || processTemplateId <= 0)
- 表 zp_expert_apply ← operation=expertApplyMapper.updateByPrimaryKeySelective(updateItem) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L440；branch=L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null)
- 表 xhy_process ← operation=processMapper.updateByPrimaryKeySelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L59；branch=L408 if (!processAuditing)
- 表 xhy_process_log ← operation=processLogMapper.insertSelective(processLog) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40；branch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null)
- 表 xhy_process ← operation=processMapper.insertSelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45；branch=L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_process ← operation=processMapper.updateByPrimaryKeySelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75；branch=L73 if (expectedNodeId == null)
- 表 xhy_process ← operation=processMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93；branch=L64 if (result.isWait())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- DeclareClient.getRecordById path=/admin/declaration/server/getRecordById app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54 branch=L53 if (CollUtil.isNotEmpty(nodes))

### C. 条件锚点（重要）
- 本接口共 34 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxExpertApplyController sig=commit(com.shy.db.entity.ZpExpertApply,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java#L131-L140 incomingBranch=None
```java
 131:     /**
 132:      * 重构后的专家申请入库 提交申请
 133:      */
 134:     @PostMapping("/commit")
 135:     @Operation(summary="专家申请入库 提交申请")
 136:     @Idempotent
 137:     public Object commit(@Validated @RequestBody ZpExpertApply answers,@RequestUser Long myUserId) {
 138:         expertApplyService.commitApply(answers, myUserId, false);
 139:         return ResponseUtil.ok();
 140:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=commitApply(com.shy.db.entity.ZpExpertApply,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L311-L420 incomingBranch=None
```java
 311:     @Override
 312:     @Transactional(rollbackFor = Exception.class)
 313:     public void commitApply(ZpExpertApply apply, Long myUserId, Boolean isDraft) {
 314:         AssertUtils.error(CollUtil.isEmpty(apply.getFormPages()), "请升级小程序！");
 315: 
 316:         XhyUser operator = userService.getById(myUserId);
 317:         AssertUtils.check(operator != null && !Boolean.TRUE.equals(operator.getDeleted())
 318:                 && Objects.equals(apply.getShId(), operator.getShId()), "登录用户与申请协会不一致！");
 319:         ZpExpertApply exist = apply.getId() == null ? null
 320:                 : expertApplyMapper.selectByPrimaryKeyWithTenant(apply.getId(), apply.getShId());
 321:         if (apply.getId() != null) {
 322:             checkApplyAccess(exist, apply.getShId(), myUserId);
 323:             AssertUtils.error(Objects.equals(exist.getApplyStatus(), 1), "记录暂不支持修改！");
 324:         }
 325:         // 流程 id 只能由服务端维护，避免请求参数绕过重复申请校验。
 326:         apply.setProcessId(exist == null ? null : exist.getProcessId());
 327: 
 328:         //校验专家申请是否关闭
 329:         ZpExpertApplyDescribe applyDescribe = getApplyDescribeByShId(apply.getShId());
 330:         if(applyDescribe == null || Boolean.TRUE.equals(applyDescribe.getApplyClose())){
 331:             throw new ValidateException("专家申请已关闭！请联系秘书处处理");
 332:         }
 333:         AssertUtils.check(!Boolean.TRUE.equals(applyDescribe.getOnlyCompanyMember())
 334:                 || isCompanyMember(apply.getShId(), myUserId), "仅限会员单位推荐专家，请联系秘书处。");
 335: 
 336:         // 记录本次申请选择的专家类型：草稿/驳回重填沿用原记录类型，新申请才校验启用状态
 337:         apply.setActorTypeId(resolveActorTypeId(apply.getShId(), apply.getActorTypeId(), exist));
 338: 
 339:         // 用服务端页 id 和字段定义识别人，避免请求伪造 flag / 存储 key，或省略旧个人页绕过查重。
 340:         FormPageBo userPageDefinition = getApplyPageFields(apply.getShId(), true, apply.getActorTypeId()).stream()
 341:                 .filter(page -> Objects.equals(page.getFlag(), SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
 342:                 .findFirst().orElse(null);
 343:         AssertUtils.notNull(userPageDefinition, "未找到个人信息页，请联系秘书处处理！");
 344:         List<FormPageBo> userPages = apply.getFormPages().stream()
 345:                 .filter(page -> Objects.equals(page.getId(), userPageDefinition.getId())).collect(Collectors.toList());
 346:         AssertUtils.check(userPages.size() <= 1 && (isDraft || !userPages.isEmpty()), "请提交完整的个人信息页！");
 347:         if (!userPages.isEmpty()) {
 348:             List<PageFieldBo> userAnswers = userPages.get(0).getPageFieldAnswers();
 349:             AssertUtils.check(userAnswers != null && userAnswers.size() == 1, "个人信息页仅允许填写一份，请刷新后重试！");
 350:             List<FormFieldBo> fields = userAnswers.get(0).getFields();
 351:             AssertUtils.notNull(fields, "请提交完整的个人信息字段！");
 352:             Map<Long, FormFieldBo> fieldDefinitions = userPageDefinition.getPageFieldAnswers().get(0).getFields().stream()
 353:                     .collect(Collectors.toMap(FormFieldBo::getId, field -> field));
 354:             Set<Long> submittedFieldIds = new HashSet<>();
 355:             for (FormFieldBo field : fields) {
 356:                 FormFieldBo definition = fieldDefinitions.get(field.getId());
 357:                 AssertUtils.check(definition != null && submittedFieldIds.add(field.getId()), "申请字段已变更，请刷新后重新填写！");
 358:                 field.setFieldProperty(definition.getFieldProperty());
 359:                 field.setRefId(definition.getRefId());
 360:                 field.setParamType(definition.getParamType());
 361:             }
 362:             UserFormDto userFormDto = new UserFormDto();
 363:             userFormDto.setShId(apply.getShId());
 364:             userFormDto.setFormAnswers(fields);
 365:             userFormDto.fillPropertyValues();
 366:             AssertUtils.check(StringUtils.equals(StringUtils.defaultString(apply.getMobile()),
 367:                     StringUtils.defaultString(userFormDto.getMobile())), "申请手机号与个人信息中的手机号不一致，请重新填写！");
 368:             userService.checkByUniqueFlag(apply.getShId(), userFormDto, null);
 369:         }
 370: 
 371:         //校验当前手机号是否已经是专家
 372:         XhyUser user = userService.getOneByMobileWithoutMemberInfo(apply.getShId(), apply.getMobile());
 373:         if (user != null) {
 374:             ZpExpertInfo expertInfo = expertService.getByUserId(user.getId());
 375:             AssertUtils.check(expertInfo == null, "当前手机号已经是专家，请不要重复申请！");
 376:         }
 377: 
 378:         if(!isDraft){
 379:             ZpExpertApply existByMobile = getExistByMobile(apply.getMobile(), apply.getShId(), apply.getId());
 380:             AssertUtils.error(existByMobile != null, "当前手机号已提交过申请，请勿重复操作！");
 381:         }
 382: 
 383:         // 保存专家申请记录
 384:         apply.setApplyUser(myUserId);
 385:         apply.setApplyStatus(isDraft ? -1 : 0);
 386: 
 387:         XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(apply.getShId());
 388:         Integer processTemplateId = processConfig.getExpertApply();
 389: 
 390:         Integer existProcessStatus = exist == null ? null
 391:                 : processApplicationService.getProcessStatus(exist.getProcessId());
 392:         // 已有在途流程时不能存草稿：否则会出现 apply_status=-1（草稿）而 process_status=0（审核中）的脏状态
 393:         boolean processAuditing = Objects.equals(existProcessStatus, ProcessStatusEnum.AUDITING.getType());
 394:         AssertUtils.error(isDraft && processAuditing,
 395:                 "申请正在审核中，不能保存为草稿；如需修改请先撤回申请");
 396: 
 397:         if (exist == null) {
 398:             apply.setCreateTime(new Date());
 399:             apply.setUpdateTime(new Date());
 400:             expertApplyMapper.insertSelective(apply);
 401:         } else {
 402:             apply.setUpdateTime(new Date());
 403:             expertApplyMapper.updateByPrimaryKeySelective(apply);
 404:         }
 405:         // 草稿首次提交才新起流程；已有流程（审核中/驳回/撤回）都回到原流程重提，保留历次审批日志
 406:         if (!isDraft) {
 407:             if (exist != null && exist.getProcessId() != null && existProcessStatus != null) {
 408:                 if (!processAuditing) {
 409:                     processApplicationService.reopenForResubmit(exist.getProcessId(), myUserId);
 410:                 }
 411:                 processApplicationService.audit(new ProcessAuditDto(
 412:                         exist.getProcessId(), myUserId, 1, "修改内容，重新提交"));
 413:             } else {
 414:                 startExpertApplyProcess(apply, processTemplateId);
 415:             }
 416:         }
 417:         // 保存申请答案
 418:         saveApplyRecord(apply);
 419: 
 420:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [4] role=other depth=2 class=com.shy.common.util.AssertUtils sig=check(boolean,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L9-L13 incomingBranch=None
```java
   9:     public static void check(boolean expression, String message) {
  10:         if (!expression) {
  11:             throw new BizException(message);
  12:         }
  13:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=checkApplyAccess(com.shy.db.entity.ZpExpertApply,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L211-L217 incomingBranch=L321 if (apply.getId() != null)
```java
 211:     private void checkApplyAccess(ZpExpertApply apply, Integer shId, Long userId) {
 212:         AssertUtils.error(apply == null || Boolean.TRUE.equals(apply.getDeleted()), "专家申请记录不存在！");
 213:         AssertUtils.check(Objects.equals(shId, apply.getShId()), "无权操作其他协会的专家申请！");
 214:         if (userId != null) {
 215:             AssertUtils.check(Objects.equals(userId, apply.getApplyUser()), "无权操作他人的专家申请！");
 216:         }
 217:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=getApplyDescribeByShId(java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L109-L114 incomingBranch=None
```java
 109:     @Override
 110:     public ZpExpertApplyDescribe getApplyDescribeByShId(Integer shId) {
 111:         ZPExample example = new ZPExample(ZpExpertApplyDescribe.class);
 112:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 113:         return expertApplyDescribeMapper.selectOneByExample(example);
 114:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=isCompanyMember(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L125-L135 incomingBranch=None
```java
 125:     private boolean isCompanyMember(Integer shId, Long userId) {
 126:         if (userId == null || userId <= 0) {
 127:             return false;
 128:         }
 129:         // 复用代表人、联络人会籍关系，不把普通工作单位关联视为推荐资格。
 130:         UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
 131:         return user != null && !Boolean.TRUE.equals(user.getDeleted()) && Objects.equals(shId, user.getShId())
 132:                 && user.getMemberInfos().stream().anyMatch(member -> Objects.equals(shId, member.getShId())
 133:                 && !Boolean.TRUE.equals(member.getDeleted())
 134:                 && Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType()));
 135:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=resolveActorTypeId(java.lang.Integer,java.lang.Long,com.shy.db.entity.ZpExpertApply) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L235-L256 incomingBranch=None
```java
 235:     /**
 236:      * 归一申请时选择的专家类型：没传（老版本小程序）、或该类型不存在/已停用时按默认专家类型处理，
 237:      * 避免把不可选的类型写进申请记录。
 238:      */
 239:     private Long resolveActorTypeId(Integer shId, Long actorTypeId, ZpExpertApply exist) {
 240:         // 已存在的草稿/驳回重填：沿用记录上的类型，即使该类型已停用也不能回退成默认类型，
 241:         // 否则重填会把资料字段换成默认表单、审核通过后类型也丢掉
 242:         if (exist != null && exist.getActorTypeId() != null
 243:                 && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) {
 244:             return exist.getActorTypeId();
 245:         }
 246:         if (actorTypeId == null || ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
 247:             return ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID;
 248:         }
 249:         boolean selectable = expertApplyTypeService.getEnabledList(shId).stream()
 250:                 .anyMatch(e -> actorTypeId.equals(e.getActorTypeId()));
 251:         if (!selectable) {
 252:             log.warn("申请的专家类型不存在或已停用，按默认专家类型处理。shId={}, actorTypeId={}", shId, actorTypeId);
 253:             return ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID;
 254:         }
 255:         return actorTypeId;
 256:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=getApplyPageFields(java.lang.Integer,boolean,java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L702-L708 incomingBranch=None
```java
 702:     @Override
 703:     public List<FormPageBo> getApplyPageFields(Integer shId, boolean showAllPage, Long actorTypeId) {
 704:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 705:         List<FormPageBo> pages = formService.getApplyPageFields(shId, formConfig.getExpertForm(), showAllPage);
 706:         // 新申请及秘书处字段配置页都不带历史答案。
 707:         return replacePersonPage(shId, formConfig.getExpertForm(), null, actorTypeId, pages);
 708:     }
```

### [10] role=other depth=2 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=fillPropertyValues() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L230-L312 incomingBranch=L347 if (!userPages.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=checkByUniqueFlag(java.lang.Integer,com.shy.common.dto.bizForm.UserFormDto,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L599-L605 incomingBranch=L347 if (!userPages.isEmpty())
```java
 599:     /**
 600:      * 校验用户填写的身份证、手机号是否和已存在信息冲突
 601:      */
 602:     @Override
 603:     public void checkByUniqueFlag(Integer shId, UserFormDto user, Long id){
 604:         userWriteService.getByUniqueFlag(shId, user, id, null);
 605:     }
```

### [12] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getOneByMobileWithoutMemberInfo(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L491-L494 incomingBranch=None
```java
 491:     @Override
 492:     public XhyUser getOneByMobileWithoutMemberInfo(Integer shId, String mobile) {
 493:         return userQueryService.getOneByMobileWithoutMemberInfo(shId, mobile);
 494:     }
```

### [13] role=service depth=2 class=com.shy.db.service.impl.ExpertServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L211-L214 incomingBranch=L373 if (user != null)
```java
 211:     @Override
 212:     public ZpExpertInfo getByUserId(Long userId) {
 213:         return expertCoreService.getByUserId(userId);
 214:     }
```

### [14] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=getExistByMobile(java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L470-L481 incomingBranch=L378 if (!isDraft)
```java
 470:     private ZpExpertApply getExistByMobile(String mobile, Integer shId, Integer id) {
 471:         if (StringUtils.isBlank(mobile)) {
 472:             return null;
 473:         }
 474:         ZPExample example = new ZPExample(ZpExpertApply.class);
 475:         Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("mobile", mobile)
 476:                 .andEqualTo("deleted", 0).andIn("applyStatus", Arrays.asList(0, 3));
 477:         if (id != null) {
 478:             criteria.andNotEqualTo("id", id);
 479:         }
 480:         return expertApplyMapper.selectByExampleLimitOne(example);
 481:     }
```

### [15] role=service depth=2 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getProcessConfig(java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042 incomingBranch=None
```java
1039:     @Override
1040:     public XhyGlobalProcessConfig getProcessConfig(Integer shId) {
1041:         return processConfigMapper.selectByPrimaryKey(shId);
1042:     }
```

### [16] role=service depth=2 class=com.shy.db.process.pipeline.ProcessApplicationService sig=getProcessStatus(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L150-L160 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=2 class=com.shy.db.process.pipeline.ProcessApplicationService sig=reopenForResubmit(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L162-L183 incomingBranch=L408 if (!processAuditing)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=2 class=com.shy.db.process.pipeline.ProcessApplicationService sig=audit(com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128 incomingBranch=L407 if (exist != null && exist.getProcessId() != null && existProcessStatus != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=startExpertApplyProcess(com.shy.db.entity.ZpExpertApply,java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L422-L442 incomingBranch=L407 else !(exist != null && exist.getProcessId() != null && existProcessStatus != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=2 class=com.shy.db.service.impl.ExpertApplyServiceImpl sig=saveApplyRecord(com.shy.db.entity.ZpExpertApply) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyServiceImpl.java#L710-L713 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=3 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.db.service.impl.ExpertApplyTypeServiceImpl sig=getEnabledList(java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L73-L76 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
