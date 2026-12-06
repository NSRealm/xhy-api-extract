# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::6c8aeabcea4988e4`
- routeId: `6c8aeabcea4988e4`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/minaAdmin/process/getMyTodoNew`
- resolvedPath: `/minaAdmin/process/getMyTodoNew`
- controller: `MinaAdminProcessController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaAdminProcessController#getMyTodo(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java`
- handlerSummary: 我的待办列表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| page | query | java.lang.Integer | False | 1 |  |
| limit | query | java.lang.Integer | False | 10 |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |
| processType | query | java.lang.Integer | False |  |  |
| applyUserCompany | query | java.lang.String | False |  |  |
| applySubject | query | java.lang.String | False |  |  |
| remark | query | java.lang.String | False |  |  |
| applyUserName | query | java.lang.String | False |  |  |
| applyUserMobile | query | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（5 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L220`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L225`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L220`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L225`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_member, xhy_member_offer, xhy_member_user, xhy_oa_apply, xhy_oa_template, xhy_point_apply, xhy_process, xhy_process_group, xhy_process_group_user, xhy_process_log, xhy_process_node, xhy_secretariat_dept, xhy_secretariat_dept_member, xhy_user, zp_chamber_branch, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.findMemberTodoCandidates(shId,operateUsers,adminBranch,userId,offerBranchJobPairs) | branch=L139 else !(processType != null || isConsole) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L145 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L255-269 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processMapper.findMemberTodoCandidates(shId,operateUsers,adminBranch,userId,offerBranchJobPairs) | branch=L139 else !(processType != null || isConsole) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L145 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L255-269 | dynamicTags=foreach/if
- #3 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.findByOperateUser(shId,operateUsers,adminBranch,processType,isConsole,userId,applyUserCompany,remark,applyUserName,applyUserMo... | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L153 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L55-88 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processMapper.findByOperateUser(shId,operateUsers,adminBranch,processType,isConsole,userId,applyUserCompany,remark,applyUserName,applyUserMo... | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L153 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L55-88 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=processMapper.findByOperateUser(shId,operateUsers,adminBranch,processType,isConsole,userId,applyUserCompany,remark,applyUserName,applyUserMo... | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L153 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L55-88 | dynamicTags=foreach/if
- #6 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processMapper.findByOperateUser(shId,operateUsers,adminBranch,processType,isConsole,userId,applyUserCompany,remark,applyUserName,applyUserMo... | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L153 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L55-88 | dynamicTags=foreach/if
- #7 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #8 | kind=read | sqlOp=SELECT | table=xhy_process_group_user | operation=groupUserMapper.findGroupByUserId(shId,userId) | branch=L1332 else !(admin != null && admin.getIsAdmin() >= 3) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1342 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessGroupUserMapper.xml#L16-18
- #9 | kind=read | sqlOp=SELECT | table=xhy_process_group | operation=groupMapper.selectByExample(example) | branch=L1332 if (admin != null && admin.getIsAdmin() >= 3) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1354 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #12 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #13 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.selectByExample(example) | branch=L331 if (CollUtil.isNotEmpty(processList)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L522 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=xhy_secretariat_dept | operation=secretariatDeptMapper.selectByExample(example) | branch=L1332 if (admin != null && admin.getIsAdmin() >= 3) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/SecretariatDeptServiceImpl.java#L244 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_secretariat_dept_member | operation=secretariatDeptMemberMapper.selectByExample(example) | branch=L1332 else !(admin != null && admin.getIsAdmin() >= 3) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/SecretariatDeptServiceImpl.java#L297 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=xhyMemberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_point_apply | operation=pointApplyMapper.searchProcessIdsByApplySubject(shId,applySubject) | branch=L222 if (provider != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L787 | xmlEvidence=xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointApplyMapper.xml#L20-27
- #19 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429 | via=SelectByExampleMapper.selectByExample
- #21 | kind=read | sqlOp=SELECT | table=xhy_oa_apply | operation=applyMapper.selectByExample(example) | branch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L436 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=xhy_oa_template | operation=templateMapper.selectByExample(example) | branch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L518 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_point_apply | operation=pointApplyMapper.selectByExample(example) | branch=L360 if (provider != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L777 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L129 if (!isConsole) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #25 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L129 if (!isConsole) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #26 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L129 if (!isConsole) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #28 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #29 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #30 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #31 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #32 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.DeclareClient | method=searchApplySubject(java.lang.Integer,java.lang.String) | targetApp=xhy-declare | path=/admin/declaration/server/searchApplySubject | branch=L222 if (provider != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57
- #2 | client=com.shy.common.client.DeclareClient | method=getApplySubject(java.lang.Integer,java.util.List) | targetApp=xhy-declare | path=/admin/declaration/server/getApplySubject | branch=L360 if (provider != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L219 if (CommonUtil.isNotBlank(applySubject)) | snippet=AssertUtils.error(processType == null,"请选择申请类型！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L220
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L219 if (CommonUtil.isNotBlank(applySubject)) | snippet=AssertUtils.error(processIds == null || processIds.isEmpty(),"未找到匹配的申请事项！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L225
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L402 if (candidates.size() > MAX_VISIBLE_CANDIDATES) | snippet=new ValidateException(MSG_VISIBLE_TOO_LARGE) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L139 else !(processType != null || isConsole) | snippet=new ValidateException(MSG_SEARCH_UNAVAILABLE) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L419
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L429 if (hits.size() > MAX_TITLE_HITS) | snippet=new ValidateException(MSG_HITS_TOO_MANY) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L430

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=62 | reason=LLM 源码切片仅保留前 24/62 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- DeclareClient.searchApplySubject path=/admin/declaration/server/searchApplySubject app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57 branch=L222 if (provider != null)
- DeclareClient.getApplySubject path=/admin/declaration/server/getApplySubject app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38 branch=L360 if (provider != null)

### C. 条件锚点（重要）
- 本接口共 22 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaAdminProcessController sig=getMyTodo(java.lang.Integer,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L56-L80 incomingBranch=None
```java
  56:     @GetMapping("/getMyTodoNew")
  57:     @Operation(summary = "我的待办列表", parameters = {
  58:             @Parameter(name = "page", description = "页码"),
  59:             @Parameter(name = "limit", description = "每页数量"),
  60:             @Parameter(name = "shId", description = "商会ID"),
  61:             @Parameter(name = "processType", description = "流程类型"),
  62:             @Parameter(name = "applyUserCompany", description = "单位名称"),
  63:             @Parameter(name = "applySubject", description = "申请事项"),
  64:             @Parameter(name = "remark", description = "审批意见"),
  65:             @Parameter(name = "applyUserName", description = "申请人"),
  66:             @Parameter(name = "applyUserMobile", description = "申请人手机号")
  67:     })
  68:     public Object getMyTodo(@RequestParam(defaultValue = "1") Integer page,
  69:                             @RequestParam(defaultValue = "10") Integer limit,
  70:                             @RequestShId Integer shId,
  71:                             @LoginInfo XhyPrincipal principal,
  72:                             Integer processType,
  73:                             String applyUserCompany,
  74:                             String applySubject,
  75:                             String remark,
  76:                             String applyUserName,
  77:                             String applyUserMobile) {
  78:         return ResponseUtil.ok(processService.getMyTodo(shId, principal.getUserId(), page, limit, processType,
  79:                 true, principal.getAdminBranch(), applyUserCompany, applySubject, remark, applyUserName, applyUserMobile));
  80:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProcessServiceImpl sig=getMyTodo(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,boolean,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L272-L277 incomingBranch=None
```java
 272:     @Override
 273:     public Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page, Integer limit, Integer processType, boolean isConsole,
 274:                                          Integer adminBranch, String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile) {
 275:         return processTodoService.getMyTodo(shId, userId, page, limit, processType, isConsole, adminBranch,
 276:                 applyUserCompany, applySubject, remark, applyUserName, applyUserMobile);
 277:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=getMyTodo(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,boolean,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L94-L107 incomingBranch=None
```java
  94:     @Override
  95:     public Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page, Integer limit, Integer processType, boolean isConsole,
  96:                                          Integer currentAdminBranch, String applyUserCompany, String applySubject,
  97:                                          String remark, String applyUserName, String applyUserMobile) {
  98:         if (userId == 0) {
  99:             return Maps.newHashMap();
 100:         }
 101:         List<ProcessToDoVo> processList = queryMyTodo(shId, userId, page, limit, processType, isConsole, currentAdminBranch,
 102:                 applyUserCompany, applySubject, remark, applyUserName, applyUserMobile, null);
 103:         Map<String, Object> map = Maps.newHashMap();
 104:         map.put("list", processList);
 105:         map.put("count", ((int) PageInfo.of(processList).getTotal()));
 106:         return map;
 107:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=queryMyTodo(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,boolean,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L117-L158 incomingBranch=None
```java
 117:     private List<ProcessToDoVo> queryMyTodo(Integer shId, Long userId, Integer page, Integer limit,
 118:                                            Integer processType, boolean isConsole, Integer currentAdminBranch,
 119:                                            String applyUserCompany, String applySubject, String remark,
 120:                                            String applyUserName, String applyUserMobile, Long messageProcessId) {
 121:         XhyAdmin admin = adminService.getByUserId(userId);
 122: 
 123:         List<Long> operateUsers = processTemplateService.getOperateUsers(shId, userId);
 124:         Integer adminBranch = null;
 125:         if (admin != null) {
 126:             adminBranch = currentAdminBranch == null ? admin.getAdminBranch() : currentAdminBranch;
 127:         }
 128: 
 129:         if (!isConsole) {
 130:             assembleCompanyOpUsers(shId, userId, operateUsers);
 131:         }
 132:         // 任职查询必须先完成，避免消费待办主查询的分页上下文。
 133:         List<OfferBranchJobBo> offerBranchJobPairs = resolveOfferBranchJobPairs(shId, userId);
 134:         List<Long> processIds = null;
 135:         if (messageProcessId != null) {
 136:             processIds = Collections.singletonList(messageProcessId);
 137:         } else {
 138:             if (CommonUtil.isNotBlank(applySubject)) {
 139:                 if (processType != null || isConsole) {
 140:                     // 控制台 / 管理端：仍需先选类型，走原单类型搜索（未选类型时保持原有断言）
 141:                     processIds = searchApplySubject(shId, processType, applySubject);
 142:                 } else {
 143:                     // 会员端跨类型搜索：先取当前用户待办可见候选，再按列表显示标题过滤
 144:                     processIds = filterMemberCandidates(shId, applySubject,
 145:                             processMapper.findMemberTodoCandidates(shId, operateUsers, adminBranch, userId, offerBranchJobPairs));
 146:                     if (processIds.isEmpty()) {
 147:                         return new ArrayList<>();
 148:                     }
 149:                 }
 150:             }
 151:             PageHelper.startPage(page, limit);
 152:         }
 153:         List<ProcessToDoVo> processList = processMapper.findByOperateUser(shId, operateUsers, adminBranch, processType, isConsole, userId,
 154:                 applyUserCompany, remark, applyUserName, applyUserMobile, processIds,
 155:                 offerBranchJobPairs);
 156:         setInfo(shId, processList);
 157:         return processList;
 158:     }
```

### [5] role=service depth=4 class=com.shy.db.service.impl.AdminServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76 incomingBranch=None
```java
  64:     @Override
  65:     public XhyAdmin getByUserId(Long userId) {
  66:         ZPExample example = new ZPExample(XhyAdmin.class);
  67:         example.and().andEqualTo("userId", userId)
  68:                 .andEqualTo("deleted", false);
  69:         example.setOrderByClause("sh_id asc, id asc");
  70:         XhyAdmin admin = adminMapper.selectByExampleLimitOne(example);
  71:         if (admin == null) {
  72:             return null;
  73:         }
  74:         applyUserInfo(admin, userService.getById(admin.getUserId()));
  75:         return admin;
  76:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getOperateUsers(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1323-L1349 incomingBranch=None
```java
1323:     /**
1324:      * 查找我所在的流程组
1325:      */
1326:     @Override
1327:     public List<Long> getOperateUsers(Integer shId, Long userId){
1328:         List<Long> operateUsers = new ArrayList<>();
1329:         operateUsers.add(userId);
1330:         XhyAdmin admin = adminService.getByUserId(userId);
1331:         //超管和技术支持能看到所有待办
1332:         if (admin != null && admin.getIsAdmin() >= 3) {
1333:             List<XhyProcessGroup> groupList = getGroupsByShId(shId);
1334:             List<Long> groupIds = groupList.stream().map(XhyProcessGroup::getId).collect(Collectors.toList());
1335:             operateUsers.addAll(groupIds);
1336:             // 禅道 #4063：部门节点的 operate_user 存的是部门id，超管视图也要带上，否则超管看不到部门节点的待办
1337:             List<SecretariatDeptDto> deptList = secretariatDeptReadSpi.listDepts(shId);
1338:             if (CommonUtil.collectionIsNotNull(deptList)) {
1339:                 operateUsers.addAll(deptList.stream().map(SecretariatDeptDto::getId).collect(Collectors.toList()));
1340:             }
1341:         } else {
1342:             List<Long> groupIds = groupUserMapper.findGroupByUserId(shId, userId);
1343:             operateUsers.addAll(groupIds);
1344:             // 禅道 #4063：加上「用户所在部门id」——部门id 与用户组id 同源雪花，混进同一个 operate_user IN 列表不会碰撞
1345:             operateUsers.addAll(secretariatDeptReadSpi.listDeptIdsByUserId(shId, userId));
1346:         }
1347: 
1348:         return operateUsers;
1349:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=assembleCompanyOpUsers(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L314-L323 incomingBranch=L129 if (!isConsole)
```java
 314:     private void assembleCompanyOpUsers(Integer shId, Long userId, List<Long> operateUsers) {
 315:         List<Long> companyIds = memberUserSpi.getCompanyIdsByUserMemberInfo(userId, 2);
 316:         if (CollUtil.isNotEmpty(companyIds)) {
 317:             operateUsers.addAll(companyIds);
 318:         }
 319:         List<Long> cIds = companyService.getCompanyIdsByAdminIds(shId, Collections.singletonList(userId));
 320:         if (CollUtil.isNotEmpty(cIds)) {
 321:             operateUsers.addAll(cIds);
 322:         }
 323:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=resolveOfferBranchJobPairs(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L175-L182 incomingBranch=None
```java
 175:     /**
 176:      * 「我在任任职的(机构, 职务)」列表：待办按它匹配任职类节点（分支机构任职 / 理事会任职）。
 177:      * 取不到（无在任任职）返回 null，XML 里用 {@code != null} 判断，不会渲染空 in 语法。
 178:      */
 179:     private List<OfferBranchJobBo> resolveOfferBranchJobPairs(Integer shId, Long userId) {
 180:         List<OfferBranchJobBo> pairs = memberOfferReadSpi.listActiveOfferBranchJobsByUserId(shId, userId);
 181:         return CollUtil.isEmpty(pairs) ? null : pairs;
 182:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=searchApplySubject(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L217-L229 incomingBranch=L139 if (processType != null || isConsole)
```java
 217:     private List<Long> searchApplySubject(Integer shId, Integer processType, String applySubject) {
 218:         List<Long> processIds = null;
 219:         if (CommonUtil.isNotBlank(applySubject)) {
 220:             AssertUtils.error(processType == null, "请选择申请类型！");
 221:             ProcessMetadataProvider provider = metadataRegistry.get(processType);
 222:             if (provider != null) {
 223:                 processIds = provider.searchApplySubject(shId, applySubject);
 224:             }
 225:             AssertUtils.error(processIds == null || processIds.isEmpty(), "未找到匹配的申请事项！");
 226:         }
 227: 
 228:         return processIds;
 229:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=filterMemberCandidates(java.lang.Integer,java.lang.String,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L389-L435 incomingBranch=L139 else !(processType != null || isConsole)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=setInfo(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L325-L385 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=service depth=5 class=com.shy.db.service.impl.AdminServiceImpl sig=applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118 incomingBranch=None
```java
 110:     private void applyUserInfo(XhyAdmin admin, XhyUser user) {
 111:         if (user == null) {
 112:             admin.setUsername(null);
 113:             admin.setMobile(null);
 114:             return;
 115:         }
 116:         admin.setUsername(user.getUsername());
 117:         admin.setMobile(user.getMobile());
 118:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [14] role=service depth=5 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getGroupsByShId(java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1351-L1355 incomingBranch=L1332 if (admin != null && admin.getIsAdmin() >= 3)
```java
1351:     private List<XhyProcessGroup> getGroupsByShId(Integer shId) {
1352:         ZPExample example = new ZPExample(XhyProcessGroup.class);
1353:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
1354:         return groupMapper.selectByExample(example);
1355:     }
```

### [15] role=component depth=5 class=com.shy.db.spi.dept.SecretariatDeptReadSpiImpl sig=listDepts(java.lang.Integer) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/spi/dept/SecretariatDeptReadSpiImpl.java#L24-L27 incomingBranch=L1332 if (admin != null && admin.getIsAdmin() >= 3)
```java
  24:     @Override
  25:     public List<SecretariatDeptDto> listDepts(Integer shId) {
  26:         return secretariatDeptService.getDeptList(shId);
  27:     }
```

### [16] role=component depth=5 class=com.shy.db.spi.dept.SecretariatDeptReadSpiImpl sig=listDeptIdsByUserId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/spi/dept/SecretariatDeptReadSpiImpl.java#L44-L47 incomingBranch=L1332 else !(admin != null && admin.getIsAdmin() >= 3)
```java
  44:     @Override
  45:     public List<Long> listDeptIdsByUserId(Integer shId, Long userId) {
  46:         return secretariatDeptService.getDeptIdsByUserId(shId, userId);
  47:     }
```

### [17] role=service depth=5 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getCompanyIdsByUserMemberInfo(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L96-L109 incomingBranch=L129 if (!isConsole)
```java
  96:     @Override
  97:     public List<Long> getCompanyIdsByUserMemberInfo(Long userId, Integer memberType) {
  98:         if (userId == null) {
  99:             return Collections.emptyList();
 100:         }
 101:         List<XhyMember> members = memberUserService.getMemberInfoByUserId(userId, memberType);
 102:         if (members == null || members.isEmpty()) {
 103:             return Collections.emptyList();
 104:         }
 105:         return members.stream()
 106:                 .map(XhyMember::getCompanyId)
 107:                 .filter(Objects::nonNull)
 108:                 .collect(Collectors.toList());
 109:     }
```

### [18] role=service depth=5 class=com.shy.db.service.impl.CompanyServiceImpl sig=getCompanyIdsByAdminIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L123-L126 incomingBranch=L129 if (!isConsole)
```java
 123:     @Override
 124:     public List<Long> getCompanyIdsByAdminIds(Integer shId, List<Long> adminUserIds) {
 125:         return companyQueryService.getCompanyIdsByAdminIds(shId, adminUserIds);
 126:     }
```

### [19] role=service depth=5 class=com.shy.db.member.spi.MemberOfferReadSpiImpl sig=listActiveOfferBranchJobsByUserId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L176-L203 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=5 class=com.shy.db.process.pipeline.meta.ProcessMetadataRegistry sig=get(int) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/meta/ProcessMetadataRegistry.java#L50-L52 incomingBranch=L219 if (CommonUtil.isNotBlank(applySubject))
```java
  50:     public ProcessMetadataProvider get(int processType) {
  51:         return map.get(processType);
  52:     }
```

### [21] role=component depth=5 class=com.shy.db.process.metadata.PointApplyMetadataProvider sig=searchApplySubject(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L56-L59 incomingBranch=L222 if (provider != null)
```java
  56:     @Override
  57:     public List<Long> searchApplySubject(Integer shId, String applySubject) {
  58:         return userPointService.searchApplySubject(shId, applySubject);
  59:     }
```

### [22] role=component depth=5 class=com.shy.db.process.metadata.ProjectDeclareMetadataProvider sig=searchApplySubject(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L55-L58 incomingBranch=L222 if (provider != null)
```java
  55:     @Override
  56:     public List<Long> searchApplySubject(Integer shId, String applySubject) {
  57:         return declareClient.searchApplySubject(shId, applySubject);
  58:     }
```

### [23] role=service depth=5 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=normalizeKeyword(java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L463-L473 incomingBranch=L139 else !(processType != null || isConsole)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=loadDisplaySubjectMap(java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L437-L461 incomingBranch=L139 else !(processType != null || isConsole)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
