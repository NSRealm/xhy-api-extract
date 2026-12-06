# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::7fe4fddf22648abb`
- routeId: `7fe4fddf22648abb`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/server/voteRoster/adjust`
- resolvedPath: `/server/voteRoster/adjust`
- controller: `VoteRosterServer`
- handlerSignature: `com.shy.server.VoteRosterServer#adjust(com.shy.common.dto.VoteRosterAdjustReq)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/VoteRosterServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| req | body | com.shy.common.dto.VoteRosterAdjustReq | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（39 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L226`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L229`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L232`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_company, xhy_election, xhy_election_answer, xhy_election_commit_record, xhy_election_options, xhy_election_subject, xhy_election_user, xhy_meeting_seat, xhy_meeting_seat_layout, xhy_member, xhy_member_offer, xhy_member_user, xhy_org_session_member, xhy_process_group_user, xhy_sign_up_user, xhy_task, xhy_task_executor, xhy_user, xhy_vote_group, zp_activity_resource, zp_chamber, zp_chamber_branch, zp_expert_info, zp_job, zp_login, zp_organization, zp_organization_job, zp_subscribe_template, zp_vote, zp_vote_user, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_election_user, xhy_task_executor, xhy_user_message, xhy_vote_group

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_vote_group | operation=groupMapper.updateByPrimaryKeySelective(update) | branch=L282 if (voteLimit != null && voteLimit > 0) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L288 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_election_commit_record | operation=electionCommitRecordMapper.selectByExample(recordExample) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L841 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_election_user | operation=electionUserMapper.findUsers(shId,electionId) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L232 | xmlEvidence=xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/XhyElectionUserMapper.xml#L23-30
- #4 | kind=read | sqlOp=SELECT | table=xhy_election_commit_record | operation=electionCommitRecordMapper.selectByExampleLimitOne(example) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L175 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L313 if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=xhy_election_user | operation=electionUserMapper.selectByPrimaryKeyWithTenant(id,shId) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L269 | via=dao-method-heuristic
- #7 | kind=write | sqlOp=DML | table=xhy_election_user | operation=electionUserMapper.logicDeleteById(id) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L270 | via=dao-method-heuristic
- #8 | kind=write | sqlOp=DML | table=xhy_task_executor | operation=executionMapper.updateByExampleSelective(update,example) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L159 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #9 | kind=write | sqlOp=DML | table=xhy_election_user | operation=electionUserMapper.insertSelective(electionUser) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L201 | via=InsertSelectiveMapper.insertSelective
- #10 | kind=read | sqlOp=SELECT | table=xhy_task | operation=taskMapper.selectByPrimaryKey(taskId) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L127 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=write | sqlOp=DML | table=xhy_task_executor | operation=executionMapper.insertSelective(executor) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L143 | via=InsertSelectiveMapper.insertSelective
- #12 | kind=read | sqlOp=SELECT | table=xhy_task | operation=taskMapper.selectByPrimaryKey(id) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L731 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=zp_vote | operation=voteMapper.selectByExample(example) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1614 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=zp_vote_user | operation=voteUserMapper.selectByExample(example) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L2139 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_task_executor | operation=executionMapper.getExecutorList(shId,taskId,null,null) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264 | dynamicTags=if
- #16 | kind=read | sqlOp=SELECT | table=xhy_task | operation=executionMapper.getExecutorList(shId,taskId,null,null) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264 | dynamicTags=if
- #17 | kind=read | sqlOp=SELECT | table=xhy_member | operation=executionMapper.getExecutorList(shId,taskId,null,null) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264 | dynamicTags=if
- #18 | kind=read | sqlOp=SELECT | table=xhy_user | operation=executionMapper.getExecutorList(shId,taskId,null,null) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264 | dynamicTags=if
- #19 | kind=read | sqlOp=SELECT | table=xhy_company | operation=executionMapper.getExecutorList(shId,taskId,null,null) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264 | dynamicTags=if
- #20 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=executionMapper.getExecutorList(shId,taskId,null,null) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264 | dynamicTags=if
- #21 | kind=read | sqlOp=SELECT | table=zp_job | operation=executionMapper.getExecutorList(shId,taskId,null,null) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264 | dynamicTags=if
- #22 | kind=read | sqlOp=SELECT | table=xhy_org_session_member | operation=executionMapper.getExecutorList(shId,taskId,null,null) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-task/src/main/resources/com/shy/db/dao/XhyTaskExecutorMapper.xml#L150-264 | dynamicTags=if
- #23 | kind=read | sqlOp=SELECT | table=xhy_election | operation=electionMapper.selectByPrimaryKey(electionId) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1002 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #24 | kind=read | sqlOp=SELECT | table=xhy_election_subject | operation=electionSubjectMapper.selectByExample(example) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L228 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=xhy_election_options | operation=electionOptionsMapper.selectByExample(example) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L216 | via=SelectByExampleMapper.selectByExample
- #26 | kind=read | sqlOp=SELECT | table=xhy_election_answer | operation=electionAnswerMapper.selectByExample(example) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L222 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_task | operation=taskMapper.selectByExampleLimitOne(example) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L888 | via=dao-method-heuristic
- #28 | kind=read | sqlOp=SELECT | table=xhy_election_user | operation=electionUserMapper.selectByExampleLimitOne(example) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L161 | via=dao-method-heuristic
- #29 | kind=read | sqlOp=SELECT | table=xhy_task | operation=taskMapper.selectByPrimaryKey(taskId) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L522 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #30 | kind=read | sqlOp=SELECT | table=xhy_task_executor | operation=executionMapper.selectByExample(example) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L538 | via=SelectByExampleMapper.selectByExample
- #31 | kind=read | sqlOp=SELECT | table=xhy_vote_group | operation=groupMapper.selectByExample(example) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1647 | via=SelectByExampleMapper.selectByExample
- #32 | kind=read | sqlOp=SELECT | table=zp_vote_user | operation=voteUserMapper.statVotes(shId,voteIds) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1638 | xmlEvidence=xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/ZpVoteUserMapper.xml#L33-49 | dynamicTags=foreach
- #33 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #34 | kind=read | sqlOp=SELECT | table=xhy_election | operation=electionMapper.selectByPrimaryKeyWithTenant(electionId,shId) | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L183 | via=dao-method-heuristic
- #35 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList) | branch=L434 if (!messageList.isEmpty()) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435 | via=dao-method-heuristic
- #36 | kind=read | sqlOp=SELECT | table=xhy_process_group_user | operation=groupUserMapper.selectByExample(example) | branch=L1965 if (group.getOrgId() != null && group.getOrgId() > 0) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L321 | via=SelectByExampleMapper.selectByExample
- #37 | kind=read | sqlOp=SELECT | table=zp_organization | operation=organizationMapper.selectOneByExample(example) | branch=L1981 if (group != null && group.getOrgId() != null && group.getOrgId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L98 | via=SelectOneByExampleMapper.selectOneByExample
- #38 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L1991 if (organization.getJobType() == 2) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L949 | via=SelectByExampleMapper.selectByExample
- #39 | kind=read | sqlOp=SELECT | table=zp_vote | operation=voteMapper.selectByExample(example) | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1654 | via=SelectByExampleMapper.selectByExample
- #40 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #41 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #42 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #43 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #44 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #45 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #46 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L621 if (!memberIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #47 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L621 if (!memberIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #48 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchUpdateSelective(messages) | branch=L282 if (messages.get(0).getId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L283 | via=dao-method-heuristic
- #49 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages) | branch=L282 else !(messages.get(0).getId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L286 | via=dao-method-heuristic
- #50 | kind=read | sqlOp=SELECT | table=zp_organization_job | operation=organizationJobMapper.selectByExample(example) | branch=L1981 if (group != null && group.getOrgId() != null && group.getOrgId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationJobQueryServiceImpl.java#L27 | via=SelectByExampleMapper.selectByExample
- #51 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L1988 if (organization.getJobType() == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L233 | via=SelectByExampleMapper.selectByExample
- #52 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L602 if (!offerExecutorList.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L74 | via=SelectByExampleMapper.selectByExample
- #53 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | branch=L561 if (!messageList.isEmpty()) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #54 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | branch=L561 if (!messageList.isEmpty()) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #55 | kind=read | sqlOp=SELECT | table=zp_login | operation=zpWxOpenFansMapper.getMpOpenIdByUserIds(shId,userIds,appId) | branch=L217 if (CommonUtil.isNotBlank(mpAppId)) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L72 | xmlEvidence=xhy-biz/xhy-biz-thirdparty/src/main/resources/com/shy/db/dao/ZpWxOpenFansMapper.xml#L63-70 | dynamicTags=foreach
- #56 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.getMpOpenIdByUserIds(shId,userIds,appId) | branch=L217 if (CommonUtil.isNotBlank(mpAppId)) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L72 | xmlEvidence=xhy-biz/xhy-biz-thirdparty/src/main/resources/com/shy/db/dao/ZpWxOpenFansMapper.xml#L63-70 | dynamicTags=foreach
- #57 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | branch=L561 if (!messageList.isEmpty()) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #58 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExample(example) | branch=L561 if (!messageList.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L58 | via=SelectByExampleMapper.selectByExample
- #59 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L561 if (!messageList.isEmpty()) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #60 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L602 if (!offerExecutorList.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #61 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L602 if (!offerExecutorList.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #62 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=zpActivityResourceMapper.selectByPrimaryKey(resourceId) | branch=L128 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L82 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #63 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=xhyActivityMapper.selectByPrimaryKey(activityId) | branch=L131 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L94 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #64 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=zpActivityResourceUserMapper.getMsgVarInfo(shId,resourceId) | branch=L142 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L44 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L151-170
- #65 | kind=read | sqlOp=SELECT | table=xhy_meeting_seat | operation=xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221
- #66 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221
- #67 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #68 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #69 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #70 | kind=read | sqlOp=SELECT | table=xhy_meeting_seat_layout | operation=xhyMeetingSeatLayoutMapper.selectByActivity(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L74 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatLayoutMapper.xml#L20-28
- #71 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(req == null || req.getShId() == null || req.getVoteId() == null,"参数不完整") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L226
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(addUserIds.isEmpty() && removeUserIds.isEmpty(),"请选择要调整的投票人") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L229
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!overlap.isEmpty(),"同一人不能同时移出和补充") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L232
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(result == null,"选举不存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L297
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(result.getEndTime() != null && result.getEndTime().before(new Date()),"投票已截止") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L298
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()),"选举任务不存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L300
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(!userMap.containsKey(userId),"该投票人不在本次名单") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L304
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(electionService.findRecordByUserId(shId,voteId,userId) != null,"该投票人已投票，不能移出") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L305
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(userMap.containsKey(userId),"该用户已在本次投票名单") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L309
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(electionService.findRecordByUserId(shId,voteId,userId) != null,"该用户已投过票，不能重复加入") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L310
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L313 if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) | snippet=AssertUtils.error(expertCoreService.getByUserIdAndShId(userId,shId) == null,"会审补充人员必须是协会专家") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L314
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(newCount <= 0,"至少保留 1 名投票人") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L319
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(group == null || Boolean.TRUE.equals(group.getDeleted()),"表决分组不存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L245
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(group.getTaskId() == null,"投票任务不存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L246
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()),"投票任务不存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L248
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(!activeExecutorMap.containsKey(userId),"该投票人不在本次名单") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L261
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(votedIds.contains(userId),"该投票人已投票，不能移出") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L262
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(activeExecutorMap.containsKey(userId),"该用户已在本次投票名单") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L265
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(votedIds.contains(userId),"该用户已投过票，不能重复加入") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L266
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L268 if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) | snippet=AssertUtils.error(expertCoreService.getByUserIdAndShId(userId,shId) == null,"会审补充人员必须是协会专家") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L269
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(newCount <= 0,"至少保留 1 名投票人") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L274
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L282 if (voteLimit != null && voteLimit > 0) | snippet=AssertUtils.error(newLimit < 1,"至少保留 1 名投票人") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L284
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(user == null || Boolean.TRUE.equals(user.getDeleted()),"该用户不存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L348
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(user.getShId() != null && !Objects.equals(user.getShId(),shId),"该用户不属于当前协会") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L349
- #25 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(electionUserMapper.selectByPrimaryKeyWithTenant(id,shId) == null,"选举用户不存在！") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L269
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(taskId == null || userId == null || executeStatus == null,"任务、用户或状态不能为空") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L149
- #27 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(user != null,"用户已存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L199
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(taskId == null || userId == null,"任务或用户不能为空") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L126
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()),"任务不存在") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L128
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(!Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER),"仅用户任务支持追加投票人") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L129
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(activeExists,"该用户已在任务名单") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L133
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(endTime != null && endTime.before(new Date()),"投票已截止") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L340
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(CollUtil.isEmpty(votes),"投票事项不存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L341
- #34 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(votes.stream().anyMatch(vote -> !Objects.equals(vote.getStatus(),VOTE_STATUS_PROCESSING)),"投票已结束") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L342
- #35 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(election == null || !Objects.equals(election.getShId(),shId) || Boolean.TRUE.equals(election.getDeleted()) || !Objects.equals(election.getSour... | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1003
- #36 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(getElectionByIdAndShId(electionId,shId) == null,"选举不存在！") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L192
- #37 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #38 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) | snippet=AssertUtils.error(task == null || !Objects.equals(task.getShId(),shId) || Boolean.TRUE.equals(task.getDeleted()),"任务不存在") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L523
- #39 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1981 if (group != null && group.getOrgId() != null && group.getOrgId() > 0) | snippet=AssertUtils.error(organization == null || (group.getShId() != null && !Objects.equals(organization.getShId(),group.getShId())),"组织架构不存在！请检查提交数据") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1984
- #40 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L561 if (!messageList.isEmpty()) | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.VoteRosterServiceImpl | method=updateVoteRoster(com.shy.common.dto.VoteRosterAdjustReq) | evidence=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L224
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.TaskServiceImpl | method=updateUserTaskExecutorStatus(java.lang.Long,java.lang.Long,java.lang.Integer) | evidence=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L147
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.TaskServiceImpl | method=addUserTaskExecutor(java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L124
- tx#4 annotation=Async | src=@Async("noticeTaskExecutor") | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L179
- tx#5 annotation=Async | src=@Async("noticeTaskExecutor") | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=batchPush(java.lang.Integer,java.lang.Integer,java.util.List,java.lang.Integer,java.util.Map,com.shy.db.entity.ZpReceiptMessage,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L198

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | branch=L561 if (!messageList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | branch=L561 if (!messageList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L561 if (!messageList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L561 if (!messageList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L561 if (!messageList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L561 if (!messageList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L561 if (!messageList.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=110 | reason=LLM 源码切片仅保留前 24/110 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_vote_group ← operation=groupMapper.updateByPrimaryKeySelective(update) callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L288；branch=L282 if (voteLimit != null && voteLimit > 0)
- 表 xhy_election_user ← operation=electionUserMapper.logicDeleteById(id) callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L270；branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
- 表 xhy_task_executor ← operation=executionMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L159；branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
- 表 xhy_election_user ← operation=electionUserMapper.insertSelective(electionUser) callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L201；branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
- 表 xhy_task_executor ← operation=executionMapper.insertSelective(executor) callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L143；branch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
- 表 xhy_user_message ← operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435；branch=L434 if (!messageList.isEmpty())
- 表 xhy_user_message ← operation=userMessageMapper.batchUpdateSelective(messages) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L283；branch=L282 if (messages.get(0).getId() != null)
- 表 xhy_user_message ← operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L286；branch=L282 else !(messages.get(0).getId() != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 71 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.VoteRosterServer sig=adjust(com.shy.common.dto.VoteRosterAdjustReq) file=xhy-api/src/main/java/com/shy/server/VoteRosterServer.java#L32-L36 incomingBranch=None
```java
  32:     @PostMapping("/adjust")
  33:     public Object adjust(@RequestBody VoteRosterAdjustReq req) {
  34:         voteRosterService.updateVoteRoster(req);
  35:         return ResponseUtil.ok();
  36:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.VoteRosterServiceImpl sig=updateVoteRoster(com.shy.common.dto.VoteRosterAdjustReq) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L223-L240 incomingBranch=None
```java
 223:     @Override
 224:     @Transactional(rollbackFor = Exception.class)
 225:     public void updateVoteRoster(VoteRosterAdjustReq req) {
 226:         AssertUtils.error(req == null || req.getShId() == null || req.getVoteId() == null, "参数不完整");
 227:         List<Long> addUserIds = distinct(req.getAddUserIds());
 228:         List<Long> removeUserIds = distinct(req.getRemoveUserIds());
 229:         AssertUtils.error(addUserIds.isEmpty() && removeUserIds.isEmpty(), "请选择要调整的投票人");
 230:         Set<Long> overlap = new HashSet<>(addUserIds);
 231:         overlap.retainAll(removeUserIds);
 232:         AssertUtils.error(!overlap.isEmpty(), "同一人不能同时移出和补充");
 233:         if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) {
 234:             updateDifferenceRoster(req.getShId(), req.getVoteId(), addUserIds, removeUserIds, req.getScene());
 235:         } else {
 236:             updateEqualRoster(req.getShId(), req.getVoteId(), addUserIds, removeUserIds, req.getScene());
 237:         }
 238:         log.info("调整本次投票名单 shId={}, voteType={}, voteId={}, scene={}, addUserIds={}, removeUserIds={}",
 239:                 req.getShId(), req.getVoteType(), req.getVoteId(), req.getScene(), addUserIds, removeUserIds);
 240:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.VoteRosterServiceImpl sig=distinct(java.util.List) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L357-L362 incomingBranch=None
```java
 357:     private List<Long> distinct(List<Long> ids) {
 358:         if (CollUtil.isEmpty(ids)) {
 359:             return new ArrayList<>();
 360:         }
 361:         return ids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
 362:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.VoteRosterServiceImpl sig=updateDifferenceRoster(java.lang.Integer,java.lang.Long,java.util.List,java.util.List,java.lang.String) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L294-L337 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
```java
 294:     private void updateDifferenceRoster(Integer shId, Long voteId, List<Long> addUserIds, List<Long> removeUserIds,
 295:                                         String scene) {
 296:         ProjectElectionResultDto result = electionService.getProjectElectionResult(shId, voteId);
 297:         AssertUtils.error(result == null, "选举不存在");
 298:         AssertUtils.error(result.getEndTime() != null && result.getEndTime().before(new Date()), "投票已截止");
 299:         XhyTask task = findElectionTask(shId, voteId);
 300:         AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()), "选举任务不存在");
 301:         Map<Long, XhyElectionUser> userMap = electionService.findUsers(shId, voteId).stream()
 302:                 .collect(Collectors.toMap(XhyElectionUser::getUserId, item -> item, (left, right) -> left));
 303:         for (Long userId : removeUserIds) {
 304:             AssertUtils.error(!userMap.containsKey(userId), "该投票人不在本次名单");
 305:             AssertUtils.error(electionService.findRecordByUserId(shId, voteId, userId) != null,
 306:                     "该投票人已投票，不能移出");
 307:         }
 308:         for (Long userId : addUserIds) {
 309:             AssertUtils.error(userMap.containsKey(userId), "该用户已在本次投票名单");
 310:             AssertUtils.error(electionService.findRecordByUserId(shId, voteId, userId) != null,
 311:                     "该用户已投过票，不能重复加入");
 312:             validateAssociationUser(shId, userId);
 313:             if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) {
 314:                 AssertUtils.error(expertCoreService.getByUserIdAndShId(userId, shId) == null,
 315:                         "会审补充人员必须是协会专家");
 316:             }
 317:         }
 318:         int newCount = userMap.size() - removeUserIds.size() + addUserIds.size();
 319:         AssertUtils.error(newCount <= 0, "至少保留 1 名投票人");
 320:         for (Long userId : removeUserIds) {
 321:             XhyElectionUser user = userMap.get(userId);
 322:             electionService.deleteElectionUser(user.getId(), shId);
 323:             taskService.updateUserTaskExecutorStatus(task.getId(), userId, -1);
 324:         }
 325:         for (Long userId : addUserIds) {
 326:             XhyElectionUser user = new XhyElectionUser();
 327:             user.setShId(shId);
 328:             user.setElectionId(voteId);
 329:             user.setUserId(userId);
 330:             user.setDeleted(false);
 331:             user.setCreateTime(new Date());
 332:             electionService.saveElectionUser(user);
 333:             taskService.addUserTaskExecutor(task.getId(), userId);
 334:         }
 335:         // 项目申报差额补人：事务提交后只通知本次新增的人（站内+微信，不发短信）
 336:         voteNoticeSupport.notifyAfterCommit(shId, task.getId(), addUserIds);
 337:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.VoteRosterServiceImpl sig=updateEqualRoster(java.lang.Integer,java.lang.Long,java.util.List,java.util.List,java.lang.String) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L242-L292 incomingBranch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
```java
 242:     private void updateEqualRoster(Integer shId, Long voteId, List<Long> addUserIds, List<Long> removeUserIds,
 243:                                    String scene) {
 244:         XhyVoteGroup group = voteService.getFinalCommentGroupForRead(shId, voteId);
 245:         AssertUtils.error(group == null || Boolean.TRUE.equals(group.getDeleted()), "表决分组不存在");
 246:         AssertUtils.error(group.getTaskId() == null, "投票任务不存在");
 247:         XhyTask task = taskService.taskDetail(group.getTaskId());
 248:         AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()), "投票任务不存在");
 249:         List<ZpVote> votes = voteService.getVoteListByGroupId(shId, voteId);
 250:         assertEqualAdjustable(group.getEndTime(), votes);
 251:         Set<Long> votedIds = voteService.getFinalCommentVoteUsers(shId, voteId).stream()
 252:                 .map(FinalCommentVoteUserDto::getUserId)
 253:                 .filter(Objects::nonNull)
 254:                 .collect(Collectors.toSet());
 255:         Map<Long, TaskExecutorVo> activeExecutorMap = taskService.getTaskExecutorList(shId, task.getId()).stream()
 256:                 .filter(executor -> Objects.equals(executor.getSubjectType(), SUBJECT_TYPE_USER)
 257:                         && executor.getSubjectId() != null
 258:                         && !Integer.valueOf(-1).equals(executor.getExecuteStatusCode()))
 259:                 .collect(Collectors.toMap(TaskExecutorVo::getSubjectId, item -> item, (left, right) -> left));
 260:         for (Long userId : removeUserIds) {
 261:             AssertUtils.error(!activeExecutorMap.containsKey(userId), "该投票人不在本次名单");
 262:             AssertUtils.error(votedIds.contains(userId), "该投票人已投票，不能移出");
 263:         }
 264:         for (Long userId : addUserIds) {
 265:             AssertUtils.error(activeExecutorMap.containsKey(userId), "该用户已在本次投票名单");
 266:             AssertUtils.error(votedIds.contains(userId), "该用户已投过票，不能重复加入");
 267:             validateAssociationUser(shId, userId);
 268:             if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) {
 269:                 AssertUtils.error(expertCoreService.getByUserIdAndShId(userId, shId) == null,
 270:                         "会审补充人员必须是协会专家");
 271:             }
 272:         }
 273:         int newCount = activeExecutorMap.size() - removeUserIds.size() + addUserIds.size();
 274:         AssertUtils.error(newCount <= 0, "至少保留 1 名投票人");
 275:         for (Long userId : removeUserIds) {
 276:             taskService.updateUserTaskExecutorStatus(task.getId(), userId, -1);
 277:         }
 278:         for (Long userId : addUserIds) {
 279:             taskService.addUserTaskExecutor(task.getId(), userId);
 280:         }
 281:         Integer voteLimit = group.getVoteLimit();
 282:         if (voteLimit != null && voteLimit > 0) {
 283:             int newLimit = voteLimit + addUserIds.size() - removeUserIds.size();
 284:             AssertUtils.error(newLimit < 1, "至少保留 1 名投票人");
 285:             XhyVoteGroup update = new XhyVoteGroup();
 286:             update.setId(voteId);
 287:             update.setVoteLimit(newLimit);
 288:             groupMapper.updateByPrimaryKeySelective(update);
 289:         }
 290:         // 项目申报等额补人：事务提交后只通知本次新增的人（站内+微信，不发短信）
 291:         voteNoticeSupport.notifyAfterCommit(shId, task.getId(), addUserIds);
 292:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ElectionServiceImpl sig=getProjectElectionResult(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L834-L887 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
```java
 834:     @Override
 835:     public ProjectElectionResultDto getProjectElectionResult(Integer shId, Long electionId) {
 836:         XhyElection election = getProjectElection(shId, electionId);
 837:         List<XhyElectionSubject> subjects = findSubjects(shId, electionId);
 838:         List<XhyElectionOptions> options = findOptions(shId, electionId);
 839:         ZPExample recordExample = new ZPExample(XhyElectionCommitRecord.class);
 840:         recordExample.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
 841:         List<XhyElectionCommitRecord> validRecords = electionCommitRecordMapper.selectByExample(recordExample);
 842:         Set<Long> validRecordIds = validRecords.stream().map(XhyElectionCommitRecord::getId).collect(Collectors.toSet());
 843:         Set<Long> validOptionIds = options.stream().map(XhyElectionOptions::getId).collect(Collectors.toSet());
 844:         Map<Long, Map<Long, Set<Long>>> optionRecordsBySubjectId = new LinkedHashMap<>();
 845:         Map<Long, Set<Long>> totalRecordsBySubjectId = new LinkedHashMap<>();
 846:         Map<Long, Map<Long, Long>> optionIdByUserAndSubjectId = new LinkedHashMap<>();
 847:         for (XhyElectionSubject subject : subjects) {
 848:             Map<Long, Set<Long>> recordsByOptionId = new LinkedHashMap<>();
 849:             for (XhyElectionOptions option : options) {
 850:                 recordsByOptionId.put(option.getId(), new HashSet<>());
 851:             }
 852:             optionRecordsBySubjectId.put(subject.getId(), recordsByOptionId);
 853:             totalRecordsBySubjectId.put(subject.getId(), new HashSet<>());
 854:         }
 855:         for (XhyElectionAnswer answer : findAnswers(shId, electionId)) {
 856:             if (validRecordIds.contains(answer.getRecordId()) && validOptionIds.contains(answer.getOptionId())
 857:                     && optionRecordsBySubjectId.containsKey(answer.getSubjectId())) {
 858:                 optionRecordsBySubjectId.get(answer.getSubjectId()).get(answer.getOptionId()).add(answer.getRecordId());
 859:                 totalRecordsBySubjectId.get(answer.getSubjectId()).add(answer.getRecordId());
 860:                 optionIdByUserAndSubjectId.computeIfAbsent(answer.getUserId(), key -> new LinkedHashMap<>())
 861:                         .put(answer.getSubjectId(), answer.getOptionId());
 862:             }
 863:         }
 864:         Map<Long, Map<Long, Integer>> optionCounts = new LinkedHashMap<>();
 865:         for (Map.Entry<Long, Map<Long, Set<Long>>> subjectEntry : optionRecordsBySubjectId.entrySet()) {
 866:             Map<Long, Integer> subjectOptionCounts = new LinkedHashMap<>();
 867:             for (Map.Entry<Long, Set<Long>> optionEntry : subjectEntry.getValue().entrySet()) {
 868:                 subjectOptionCounts.put(optionEntry.getKey(), optionEntry.getValue().size());
 869:             }
 870:             optionCounts.put(subjectEntry.getKey(), subjectOptionCounts);
 871:         }
 872:         Map<Long, Integer> totalCounts = new LinkedHashMap<>();
 873:         totalRecordsBySubjectId.forEach((subjectId, recordIds) -> totalCounts.put(subjectId, recordIds.size()));
 874:         ProjectElectionResultDto dto = new ProjectElectionResultDto();
 875:         dto.setElectionId(electionId);
 876:         dto.setTitle(election.getTitle());
 877:         dto.setStartTime(election.getStartTime());
 878:         dto.setEndTime(election.getEndTime());
 879:         dto.setHandSigned(Boolean.TRUE.equals(election.getHandSigned()));
 880:         dto.setOptions(options.stream().map(this::toProjectElectionOptionDto).collect(Collectors.toList()));
 881:         dto.setSubmittedCount(validRecords.size());
 882:         dto.setTotalVoterCount(findUsers(shId, electionId).size());
 883:         dto.setOptionCountBySubjectId(optionCounts);
 884:         dto.setTotalVoteCountBySubjectId(totalCounts);
 885:         dto.setOptionIdByUserAndSubjectId(optionIdByUserAndSubjectId);
 886:         return dto;
 887:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.VoteRosterServiceImpl sig=findElectionTask(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L352-L355 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [8] role=service depth=3 class=com.shy.db.service.impl.ElectionServiceImpl sig=findUsers(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L231-L233 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [9] role=service depth=3 class=com.shy.db.service.impl.ElectionServiceImpl sig=findRecordByUserId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L171-L176 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [10] role=service depth=3 class=com.shy.db.service.impl.VoteRosterServiceImpl sig=validateAssociationUser(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L346-L350 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=service depth=3 class=com.shy.db.service.impl.ExpertCoreServiceImpl sig=getByUserIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L79-L91 incomingBranch=L313 if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=service depth=3 class=com.shy.db.service.impl.ElectionServiceImpl sig=deleteElectionUser(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L267-L271 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=3 class=com.shy.db.service.impl.TaskServiceImpl sig=updateUserTaskExecutorStatus(java.lang.Long,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L146-L160 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.ElectionServiceImpl sig=saveElectionUser(com.shy.db.entity.XhyElectionUser) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L195-L203 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.TaskServiceImpl sig=addUserTaskExecutor(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L123-L144 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=component depth=3 class=com.shy.db.service.support.VoteNoticeSupport sig=notifyAfterCommit(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/support/VoteNoticeSupport.java#L39-L77 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.VoteServiceImpl sig=getFinalCommentGroupForRead(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1617-L1629 incomingBranch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.TaskServiceImpl sig=taskDetail(java.lang.Long) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L729-L732 incomingBranch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.VoteServiceImpl sig=getVoteListByGroupId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L1605-L1615 incomingBranch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.VoteRosterServiceImpl sig=assertEqualAdjustable(java.util.Date,java.util.List) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteRosterServiceImpl.java#L339-L344 incomingBranch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.VoteServiceImpl sig=getFinalCommentVoteUsers(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/VoteServiceImpl.java#L2129-L2157 incomingBranch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=3 class=com.shy.db.service.impl.TaskServiceImpl sig=getTaskExecutorList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L115-L121 incomingBranch=L233 else !(VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.ElectionServiceImpl sig=getProjectElection(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L1001-L1008 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.ElectionServiceImpl sig=findSubjects(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L225-L229 incomingBranch=L233 if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
