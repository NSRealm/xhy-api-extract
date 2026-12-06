# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::17fe5baeb2af58ca`
- routeId: `17fe5baeb2af58ca`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/memberOffer/commit`
- resolvedPath: `/mina/wx/memberOffer/commit`
- controller: `WxMemberOfferController`
- handlerSignature: `com.shy.wx.controller.WxMemberOfferController#commit(com.shy.db.dto.MemberOfferApplyDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxMemberOfferController.java`
- handlerSummary: 提交任职申请
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| dto | body | com.shy.db.dto.MemberOfferApplyDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（55 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L227`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L58`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L219`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_admin_user_role, xhy_company, xhy_form, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_config, xhy_global_form_config, xhy_global_process_config, xhy_member_apply, xhy_member_offer, xhy_oa_apply, xhy_process, xhy_process_log, xhy_process_node, xhy_user, zp_chamber_branch, zp_job
- tablesWritten: xhy_form_answer, xhy_member_apply, xhy_process, xhy_process_log, xhy_user

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_member_apply | operation=memberApplyMapper.insertSelective(memberApply) | branch=L135 if (isNewCommit) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L144 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_member_apply | operation=memberApplyMapper.updateByPrimaryKeySelective(memberApply) | branch=L135 else !(isNewCommit) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L147 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=write | sqlOp=DML | table=xhy_member_apply | operation=memberApplyMapper.updateByPrimaryKeySelective(memberApply) | branch=L172 if (processUserBo != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L175 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKey(memberApply.getId()) | branch=L208 if ((linkId == null || linkId <= 0) && memberApply.getId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L209 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_global_process_config | operation=processConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKey(applyId) | branch=L154 if (isNewCommit) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L31 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L276 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByExampleLimitOne(example) | branch=L45 if (memberApply.getId() == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L54 | via=dao-method-heuristic
- #11 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #12 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #15 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.insertSelective(process) | branch=L154 if (isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45 | via=InsertSelectiveMapper.insertSelective
- #16 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findNodeLogs(shId,Collections.singletonList(processId)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #17 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processLogMapper.findNodeLogs(shId,Collections.singletonList(processId)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #18 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findNodeLogs(shId,Collections.singletonList(processId)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #19 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByPrimaryKey(jobId) | branch=L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1062 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #21 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #22 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #23 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #24 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExampleLimitOne(example) | branch=L154 if (isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418 | via=dao-method-heuristic
- #25 | kind=write | sqlOp=DML | table=xhy_process_log | operation=processLogMapper.insertSelective(processLog) | branch=L154 if (isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40 | via=InsertSelectiveMapper.insertSelective
- #26 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByPrimaryKey(processId) | branch=L154 else !(isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #27 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByPrimaryKey(nodeId) | branch=L154 else !(isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #28 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L576 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #29 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #30 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265 | via=SelectByExampleMapper.selectByExample
- #31 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L1064 else !(job == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #32 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.insertSelective(user) | branch=L297 if (exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80 | via=InsertSelectiveMapper.insertSelective
- #33 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L297 else !(exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #34 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #35 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #36 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByPrimaryKeySelective(process) | branch=L73 if (expectedNodeId == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #37 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByExampleSelective(update,example) | branch=L64 if (result.isWait()) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #38 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L154 if (isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #39 | kind=read | sqlOp=SELECT | table=xhy_user | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L154 if (isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #40 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L154 if (isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #41 | kind=read | sqlOp=SELECT | table=xhy_company | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | branch=L154 if (isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #42 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | branch=L154 else !(isNewCommit) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #43 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | branch=L154 else !(isNewCommit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374 | via=SelectByExampleMapper.selectByExample
- #44 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L635 if (id != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #45 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L647 if (StringUtils.isNotBlank(user.getMobile())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #46 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L81 if (StringUtils.isBlank(user.getPassword())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #47 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L611 | via=dao-method-heuristic
- #48 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #49 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #50 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(id) | branch=L252 if (branchType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #51 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L656 if (StringUtils.isNotBlank(user.getIdCard())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150 | via=dao-method-heuristic
- #52 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 else !(requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801 | via=dao-method-heuristic
- #53 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #54 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #55 | kind=read | sqlOp=SELECT | table=xhy_oa_apply | operation=oaApplyMapper.selectByPrimaryKey(process.getSubjectId()) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OrgOperatorSupport.java#L85 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #56 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(roleExample) | branch=L194 if (!userIds.isEmpty()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198 | via=SelectByExampleMapper.selectByExample
- #57 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(branchExample) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218 | via=SelectByExampleMapper.selectByExample
- #58 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.selectByExample(example) | branch=L64 if ("and".equals(curNode.getAuditType()) && curNode.getOperateUserId() != null && operateUserResolverReg...) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L117 | via=SelectByExampleMapper.selectByExample
- #59 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #60 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #61 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #62 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L93 else !(CollUtil.isNotEmpty(user.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #63 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample
- #64 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=xhyMemberOfferMapper.selectByExample(example) | branch=L160 if (isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224 | via=SelectByExampleMapper.selectByExample
- #65 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample
- #66 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.DeclareClient | method=getRecordById(java.lang.Long) | targetApp=xhy-declare | path=/admin/declaration/server/getRecordById | branch=L53 if (CollUtil.isNotEmpty(nodes)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!allowed,"所选任职机构不可申请！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L227
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(occupied >= maxCommitteeOffer,"您的任职申请已达到上限，请联系秘书处") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L58
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId())) | snippet=AssertUtils.error(job == null,"当前职务无法申请！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L219
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId())) | snippet=AssertUtils.error(member == null,"申请任职需先成为会员，请先申请入会") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L74
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId())) | snippet=AssertUtils.error(payedTo == null,String.format("您的会籍尚未缴费，需缴费至 %s 后才能申请任职",limitText)) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L76
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId())) | snippet=AssertUtils.error(DateUtil.beginOfDay(payedTo).before(limitDay),String.format("您的会籍已缴费至 %s，需缴费至 %s 后才能申请任职",DateUtil.formatDate(DateUtil.beginOfDay(payedTo)),li... | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L78
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L135 if (isNewCommit) | snippet=AssertUtils.error(!allowNonMemberOffer(shId),"未找到会员信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L190
- #8 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formBo.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3068 if (pageMultiNum > multiLimit) | snippet=new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName())) | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(offer != null,"该人员已有任职") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L277
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L55 if (exist != null) | snippet=new ValidateException("当前主体正在申请中！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L56
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 if (isNewCommit) | snippet=AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | snippet=new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 if (isNewCommit) | snippet=AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId()) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(process == null,"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(curNode == null,"未找到当前节点！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(auditDto.getUserId() == null || auditDto.getUserId() <= 0,"请输入操作人信息") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | snippet=new ValidateException("手机号/身份证不能为空") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L297 else !(exist == null) | snippet=AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L76 if (type == null) | snippet=new ValidateException("未知的节点类型: " + nodeTypeCode) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77
- #29 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L80 if (handler == null) | snippet=new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 if (isNewCommit) | snippet=AssertUtils.error(node == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L118
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L96 if (depth++ > MAX_TRANSIT_DEPTH) | snippet=new ValidateException("一次性节点跳过链过深，可能存在环形引用！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L32 if (!isAuditing(process)) | snippet=new ValidateException(message) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33
- #34 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L451 if (curNode.getStartTime() != null && curNode.getStartTime().after(new Date())) | snippet=new ValidateException("审批还未开始！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L453
- #35 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L455 if (curNode.getEndTime() != null && curNode.getEndTime().before(new Date())) | snippet=new ValidateException("审批已结束！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L457
- #36 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(!operateUserResolverRegistry.canAudit(ctx),"没有操作权限") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491
- #37 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(CommonUtil.isNotBlank(dto.getFormFile()) && !ordinary,"当前节点不支持上传审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L557
- #38 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(node.getFormId() == null && hasData,"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L563
- #39 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(dto.getFormId() != null && !Objects.equals(node.getFormId(),dto.getFormId()),"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L564
- #40 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(isNewCommit) | snippet=AssertUtils.error(templateRequired && CommonUtil.isBlank(dto.getFormFile()),"请上传审核表") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L571
- #41 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getCurNodeId() == null,"请刷新当前节点后重新上传文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L573
- #42 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted()) || !Objects.equals(form.getShId(),process.getShId()) || !Objects.equals(form.getUseTo()... | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L574
- #43 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getFormFile().length() > 1024 || !XhyStorageUrlUtils.isTrustedStorageUrl(dto.getFormFile()),"请上传有效的审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L577
- #44 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L637 if (exist == null || exist.getId() == null) | snippet=new ValidateException("参数错误，未找到用户信息！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638
- #45 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | snippet=new ValidateException("保存失败，用户手机号已存在") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650
- #46 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | snippet=new ValidateException("请输入手机号码！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662
- #47 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676
- #48 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682
- #49 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | snippet=AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591
- #50 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #51 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L77 if (operatorUserIds.isEmpty()) | snippet=new ValidateException(operateUserResolverRegistry.countersignMissMessage(curNode.getOperateUserType())) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OperationNodeHandler.java#L79
- #52 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84
- #53 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #54 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #55 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #56 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #57 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #58 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #59 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #60 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #61 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #62 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #63 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.member.spi.MemberOfferApplySpiImpl | method=commitApply(com.shy.db.dto.MemberOfferApplyDto) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L115
- tx#2 annotation=DataSource | src=@DataSource(DataSourceType.READ) | classFqn=com.shy.db.service.impl.MemberOfferApplyQueryServiceImpl | method=countOfferLimit(java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L45
- tx#3 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,readOnly=true) | classFqn=com.shy.db.service.impl.MemberOfferApplyQueryServiceImpl | method=countOfferLimit(java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L46
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswer(com.shy.common.bo.FormBo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=start(com.shy.common.process.dto.StartProcessRequest) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=audit(com.shy.common.process.dto.ProcessAuditDto) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111
- tx#7 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507
- tx#8 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessPipelineEngine | method=execute(com.shy.db.process.pipeline.ProcessContext) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44
- tx#9 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283
- tx#10 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=insertUser(com.shy.db.entity.XhyUser) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75
- tx#11 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(approved ? ctx.toApprovedEvent(this,ctx.getRemark(),sendMessage) : ctx.toRejectedEvent(this,ctx.getRemark(),send... | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#3 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#4 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#5 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeEnteredEvent(this,node)) | branch=L74 if (ctx.getPhase() == Phase.ENTRY && shouldNotifyOnEnter(node.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171
- ev#6 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeLeftEvent(this,node,nextNode)) | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#13 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=250 | reason=LLM 源码切片仅保留前 24/250 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_member_apply ← operation=memberApplyMapper.insertSelective(memberApply) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L144；branch=L135 if (isNewCommit)
- 表 xhy_member_apply ← operation=memberApplyMapper.updateByPrimaryKeySelective(memberApply) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L147；branch=L135 else !(isNewCommit)
- 表 xhy_member_apply ← operation=memberApplyMapper.updateByPrimaryKeySelective(memberApply) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L175；branch=L172 if (processUserBo != null)
- 表 xhy_process ← operation=processMapper.insertSelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45；branch=L154 if (isNewCommit)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_process_log ← operation=processLogMapper.insertSelective(processLog) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40；branch=L154 if (isNewCommit)
- 表 xhy_user ← operation=userMapper.insertSelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80；branch=L297 if (exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71；branch=L297 else !(exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599
- 表 xhy_process ← operation=processMapper.updateByPrimaryKeySelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75；branch=L73 if (expectedNodeId == null)
- 表 xhy_process ← operation=processMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93；branch=L64 if (result.isWait())
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348；branch=L81 if (StringUtils.isBlank(user.getPassword()))
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- DeclareClient.getRecordById path=/admin/declaration/server/getRecordById app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54 branch=L53 if (CollUtil.isNotEmpty(nodes))

### C. 条件锚点（重要）
- 本接口共 51 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMemberOfferController sig=commit(com.shy.db.dto.MemberOfferApplyDto) file=xhy-api/src/main/java/com/shy/wx/controller/WxMemberOfferController.java#L80-L86 incomingBranch=None
```java
  80:     @PostMapping("commit")
  81:     @Operation(summary = "提交任职申请")
  82:     @Idempotent
  83:     public Object commit(@RequestBody @Validated MemberOfferApplyDto dto) throws IllegalAccessException {
  84:         Map<String, Object> data = memberOfferService.commitApply(dto);
  85:         return ResponseUtil.ok(data);
  86:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberOfferServiceImpl sig=commitApply(com.shy.db.dto.MemberOfferApplyDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L134-L137 incomingBranch=None
```java
 134:     @Override
 135:     public Map<String, Object> commitApply(MemberOfferApplyDto dto) {
 136:         return memberOfferApplyCommitSpi.commitApply(dto);
 137:     }
```

### [3] role=service depth=2 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=commitApply(com.shy.db.dto.MemberOfferApplyDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L114-L180 incomingBranch=None
```java
 114:     @Override
 115:     @Transactional(rollbackFor = Exception.class)
 116:     public Map<String, Object> commitApply(MemberOfferApplyDto dto) {
 117:         XhyMemberApply memberApply = dto.getMemberApply();
 118: 
 119:         Long userId = dto.getUserId();
 120:         Date date = new Date();
 121:         int offerMemberType = resolveOfferMemberType(dto.getMemberId());
 122:         validOfferApplyBranch(memberApply.getShId(), memberApply.getBranchId(), offerMemberType);
 123:         memberOfferApplyQueryService.countOfferLimit(memberApply.getShId(), dto.getMemberId());
 124:         // 职务可申请、申请缴费限制：有会籍始终校验。没有会籍时，仅开关打开才跳过
 125:         Long applyMemberId = resolveApplyMemberId(dto, memberApply);
 126:         if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId())) {
 127:             validJob(memberApply.getShId(), memberApply.getBranchId(), memberApply.getApplyJob(), applyMemberId);
 128:             memberOfferApplyQueryService.checkOfferApplyPayedTo(memberApply.getShId(), applyMemberId);
 129:         }
 130: 
 131:         Map<String, Object> data = new HashMap<>();
 132:         upsertApplySubject(dto.getFormPages(), memberApply);
 133: 
 134:         boolean isNewCommit = memberApply.getId() == null;
 135:         if (isNewCommit) {
 136:             Long memberId = resolveNewApplyLinkId(memberApply.getShId(), dto.getMemberId());
 137: 
 138:             memberApply.setId(SequenceUtils.getLongSequence());
 139:             memberApply.setCreateTime(date);
 140:             memberApply.setOpUser(userId);
 141:             memberApply.setLinkId(memberId);
 142:             memberApply.setApplyType(13);
 143:             memberApply.updateApplyStatus(ApplyStatusEnum.WAIT_CHECK.getStatus());
 144:             memberApplyMapper.insertSelective(memberApply);
 145:         } else {
 146:             memberApply.setUpdateTime(new Date());
 147:             memberApplyMapper.updateByPrimaryKeySelective(memberApply);
 148:         }
 149:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(memberApply.getShId());
 150:         formService.saveAnswer(new FormBo(dto.getFormPages(), formConfig.getOfferForm(), memberApply.getId(), userId));
 151: 
 152:         XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(memberApply.getShId());
 153:         Integer processTemplateId = processConfig.getMemberOfferApply();
 154:         if (isNewCommit) {
 155:             XhyProcess process = processApplicationService.start(StartProcessRequest.builder()
 156:                     .shId(memberApply.getShId()).subjectId(memberApply.getId())
 157:                     .processType(ProcessTypeEnum.OFFER_APPLY.getType())
 158:                     .processTemplateId(processTemplateId).applyUserId(userId).build());
 159: 
 160:             memberApply = userApplyQueryService.getById(memberApply.getId());
 161:             memberApply.setProcessId(process.getId());
 162:         } else {
 163:             if (memberApply.getProcessId() == null || memberApply.getOpUser() == null) {
 164:                 memberApply = userApplyQueryService.getById(memberApply.getId());
 165:             }
 166:             processApplicationService.audit(new ProcessAuditDto(memberApply.getProcessId(), memberApply.getOpUser(), 1, "补充材料，重新提交"));
 167:             memberApply = userApplyQueryService.getById(memberApply.getId());
 168:         }
 169: 
 170:         ProcessUserBo processUserBo = processApplicationService
 171:                 .getCurOperateUserInfo(memberApply.getShId(), memberApply.getProcessId());
 172:         if (processUserBo != null) {
 173:             data.put("processUserBo", processUserBo);
 174:             changeApplyStatus(memberApply, processUserBo);
 175:             memberApplyMapper.updateByPrimaryKeySelective(memberApply);
 176:         }
 177:         data.put("errno", 0);
 178:         data.put("applyId", memberApply.getId());
 179:         return data;
 180:     }
```

### [4] role=service depth=3 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=resolveOfferMemberType(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L230-L239 incomingBranch=None
```java
 230:     private int resolveOfferMemberType(Long memberId) {
 231:         if (memberId == null || memberId <= 0) {
 232:             return 1;
 233:         }
 234:         XhyMember member = memberQueryService.getMemberById(memberId);
 235:         if (member != null && Objects.equals(member.getMemberType(), 2)) {
 236:             return 2;
 237:         }
 238:         return 1;
 239:     }
```

### [5] role=service depth=3 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=validOfferApplyBranch(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L222-L228 incomingBranch=None
```java
 222:     private void validOfferApplyBranch(Integer shId, Integer branchId, Integer memberType) {
 223:         if (branchId == null) {
 224:             return;
 225:         }
 226:         boolean allowed = chamberBranchService.isOfferApplyBranchAllowed(shId, branchId, memberType);
 227:         AssertUtils.error(!allowed, "所选任职机构不可申请！");
 228:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberOfferApplyQueryServiceImpl sig=countOfferLimit(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L44-L60 incomingBranch=None
```java
  44:     @Override
  45:     @DataSource(DataSourceType.READ)
  46:     @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
  47:     public void countOfferLimit(Integer shId, Long memberId) {
  48:         if (shId == null || memberId == null || memberId <= 0) {
  49:             return;
  50:         }
  51:         XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
  52:         Integer maxCommitteeOffer = globalConfig == null ? null : globalConfig.getMaxCommitteeOffer();
  53:         if (maxCommitteeOffer == null || maxCommitteeOffer <= 0) {
  54:             return;
  55:         }
  56:         List<XhyMemberOffer> activeOffers = memberOfferQueryService.getByMemberId(shId, memberId);
  57:         int occupied = activeOffers == null ? 0 : activeOffers.size();
  58:         AssertUtils.error(occupied >= maxCommitteeOffer,
  59:                 "您的任职申请已达到上限，请联系秘书处");
  60:     }
```

### [7] role=service depth=3 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=resolveApplyMemberId(com.shy.db.dto.MemberOfferApplyDto,com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L199-L213 incomingBranch=None
```java
 199:     /**
 200:      * 申请缴费限制校验用的会籍 id：优先取提交上来的本人会籍，重新提交时回退到已有申请的 linkId。
 201:      */
 202:     private Long resolveApplyMemberId(MemberOfferApplyDto dto, XhyMemberApply memberApply) {
 203:         if (dto.getMemberId() != null && dto.getMemberId() > 0) {
 204:             return dto.getMemberId();
 205:         }
 206:         Long linkId = memberApply.getLinkId();
 207:         // 重新提交时页面可能没带 linkId，回库取一次原申请的会籍，避免误判成「非会员」
 208:         if ((linkId == null || linkId <= 0) && memberApply.getId() != null) {
 209:             XhyMemberApply exist = memberApplyMapper.selectByPrimaryKey(memberApply.getId());
 210:             linkId = exist == null ? null : exist.getLinkId();
 211:         }
 212:         return linkId != null && linkId > 0 ? linkId : null;
 213:     }
```

### [8] role=service depth=3 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=allowNonMemberOffer(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L194-L197 incomingBranch=None
```java
 194:     private boolean allowNonMemberOffer(Integer shId) {
 195:         XhyGlobalConfig config = chamberConfigService.getGlobalConfig(shId);
 196:         return config != null && Objects.equals(config.getAllowNonMemberOffer(), (byte) 1);
 197:     }
```

### [9] role=service depth=3 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=validJob(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L215-L220 incomingBranch=L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId()))
```java
 215:     private void validJob(Integer shId, Integer branchId, Integer applyJob, Long memberId) {
 216:         List<TKJob> applyJobList = memberOfferApplyQueryService.getApplyJobList(shId, memberId, null, branchId);
 217:         TKJob job = applyJobList.stream().filter(e -> Objects.equals(e.getId(), applyJob))
 218:                 .findAny().orElse(null);
 219:         AssertUtils.error(job == null, "当前职务无法申请！");
 220:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.MemberOfferApplyQueryServiceImpl sig=checkOfferApplyPayedTo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferApplyQueryServiceImpl.java#L62-L81 incomingBranch=L126 if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId()))
```java
  62:     @Override
  63:     public void checkOfferApplyPayedTo(Integer shId, Long memberId) {
  64:         XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
  65:         Date limit = globalConfig == null ? null : globalConfig.getOfferApplyPayedTo();
  66:         if (limit == null) {
  67:             // 未配置限制：与改造前一致，直接放行
  68:             return;
  69:         }
  70:         // 按日期比较（忽略时分秒）：已缴费至 >= 配置日期即达标，等于当天算达标
  71:         Date limitDay = DateUtil.beginOfDay(limit);
  72:         String limitText = DateUtil.formatDate(limitDay);
  73:         XhyMember member = memberId == null || memberId <= 0 ? null : memberQueryService.getMemberById(memberId);
  74:         AssertUtils.error(member == null, "申请任职需先成为会员，请先申请入会");
  75:         Date payedTo = member.getPayedTo();
  76:         AssertUtils.error(payedTo == null,
  77:                 String.format("您的会籍尚未缴费，需缴费至 %s 后才能申请任职", limitText));
  78:         AssertUtils.error(DateUtil.beginOfDay(payedTo).before(limitDay),
  79:                 String.format("您的会籍已缴费至 %s，需缴费至 %s 后才能申请任职",
  80:                         DateUtil.formatDate(DateUtil.beginOfDay(payedTo)), limitText));
  81:     }
```

### [11] role=service depth=3 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=upsertApplySubject(java.util.List,com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L241-L268 incomingBranch=None
```java
 241:     private void upsertApplySubject(List<FormPageBo> formPages, XhyMemberApply memberApply) {
 242:         UserFormDto user = new UserFormDto();
 243:         List<FormFieldBo> subjectFieldAns = new ArrayList<>();
 244:         for (FormPageBo pageBo : formPages) {
 245:             if (!Objects.equals(pageBo.getFlag(), SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) {
 246:                 continue;
 247:             }
 248:             List<FormFieldBo> fieldBoList = pageBo.getPageFieldAnswers().stream().flatMap(e -> e.getFields().stream())
 249:                     .map(e -> {
 250:                         FormFieldBo formFieldBo = new FormFieldBo();
 251:                         BeanUtils.copyProperties(e, formFieldBo);
 252:                         formFieldBo.setId(e.getRefId());
 253:                         return formFieldBo;
 254:                     }).collect(Collectors.toList());
 255:             subjectFieldAns.addAll(fieldBoList);
 256:         }
 257: 
 258:         user.setShId(memberApply.getShId());
 259:         user.setFormAnswers(subjectFieldAns);
 260:         user.fillPropertyValues();
 261:         user.setGender(GenderEnum.getByDesc(user.getGender()));
 262:         userService.updatePersonInfo(user, OpEnum.PERSON.getCode(), true, false);
 263: 
 264:         memberApply.setSubjectId(user.getUserId());
 265: 
 266:         checkExistMemberOffer(memberApply.getShId(), memberApply.getSubjectId(), memberApply.getBranchId());
 267:         userApplyQueryService.checkApplyExist(memberApply, memberApply.getBranchId());
 268:     }
```

### [12] role=service depth=3 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=resolveNewApplyLinkId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L182-L192 incomingBranch=L135 if (isNewCommit)
```java
 182:     /**
 183:      * 新申请关联的会籍。查不到会籍时，仅在「允许非会员申请任职」打开时放行，且不写 linkId。
 184:      */
 185:     private Long resolveNewApplyLinkId(Integer shId, Long memberId) {
 186:         XhyMember member = memberId != null && memberId > 0 ? memberQueryService.getMemberById(memberId) : null;
 187:         if (member != null) {
 188:             return memberId;
 189:         }
 190:         AssertUtils.error(!allowNonMemberOffer(shId), "未找到会员信息");
 191:         return null;
 192:     }
```

### [13] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L135 if (isNewCommit)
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

### [14] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=saveAnswer(com.shy.common.bo.FormBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3041-L3100 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getProcessConfig(java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.process.pipeline.ProcessApplicationService sig=start(com.shy.common.process.dto.StartProcessRequest) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L383-L417 incomingBranch=L154 if (isNewCommit)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.UserApplyQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyQueryServiceImpl.java#L21-L32 incomingBranch=L154 if (isNewCommit)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.process.pipeline.ProcessApplicationService sig=audit(com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128 incomingBranch=L154 else !(isNewCommit)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.process.pipeline.ProcessApplicationService sig=getCurOperateUserInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L498-L500 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.member.spi.MemberOfferApplySpiImpl sig=changeApplyStatus(com.shy.db.entity.XhyMemberApply,com.shy.common.process.ProcessUserBo) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferApplySpiImpl.java#L280-L286 incomingBranch=L172 if (processUserBo != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=isOfferApplyBranchAllowed(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L690-L693 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.MemberOfferQueryServiceImpl sig=getByMemberId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L87-L97 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
