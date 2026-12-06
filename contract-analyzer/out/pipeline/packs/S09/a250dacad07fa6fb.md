# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a250dacad07fa6fb`
- routeId: `a250dacad07fa6fb`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/process/getMyDeal`
- resolvedPath: `/admin/process/getMyDeal`
- controller: `AdminProcessController`
- handlerSignature: `com.shy.admin.controller.AdminProcessController#getMyDeal(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java`
- handlerSummary: 我处理过的
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| page | query | java.lang.Integer | False | 1 |  |
| limit | query | java.lang.Integer | False | 10 |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| userId | context | java.lang.Long | False |  | auth.user |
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
- #1 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processMapper.findMemberDealCandidates(shId,userId,isAdmin) | branch=L197 else !(processType != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L202 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L272-289 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.findMemberDealCandidates(shId,userId,isAdmin) | branch=L197 else !(processType != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L202 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L272-289 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processMapper.findMemberDealCandidates(shId,userId,isAdmin) | branch=L197 else !(processType != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L202 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L272-289 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processMapper.getMyDeal(shId,userId,null,processType,applyUserCompany,remark,applyUserName,applyUserMobile,processIds,isAdmin) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L209 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L142-197 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.getMyDeal(shId,userId,null,processType,applyUserCompany,remark,applyUserName,applyUserMobile,processIds,isAdmin) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L209 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L142-197 | dynamicTags=foreach/if
- #6 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processMapper.getMyDeal(shId,userId,null,processType,applyUserCompany,remark,applyUserName,applyUserMobile,processIds,isAdmin) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L209 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L142-197 | dynamicTags=foreach/if
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=processMapper.getMyDeal(shId,userId,null,processType,applyUserCompany,remark,applyUserName,applyUserMobile,processIds,isAdmin) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L209 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L142-197 | dynamicTags=foreach/if
- #8 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #9 | kind=read | sqlOp=SELECT | table=xhy_process_group_user | operation=groupUserMapper.findGroupByUserId(shId,userId) | branch=L1332 else !(admin != null && admin.getIsAdmin() >= 3) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1342 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessGroupUserMapper.xml#L16-18
- #10 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #12 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #13 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.selectByExample(example) | branch=L331 if (CollUtil.isNotEmpty(processList)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L522 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=xhy_process_group | operation=groupMapper.selectByExample(example) | branch=L1332 if (admin != null && admin.getIsAdmin() >= 3) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1354 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_point_apply | operation=pointApplyMapper.searchProcessIdsByApplySubject(shId,applySubject) | branch=L222 if (provider != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L787 | xmlEvidence=xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointApplyMapper.xml#L20-27
- #17 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_oa_apply | operation=applyMapper.selectByExample(example) | branch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L436 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=xhy_oa_template | operation=templateMapper.selectByExample(example) | branch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L518 | via=SelectByExampleMapper.selectByExample
- #21 | kind=read | sqlOp=SELECT | table=xhy_point_apply | operation=pointApplyMapper.selectByExample(example) | branch=L360 if (provider != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L777 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=xhy_secretariat_dept | operation=secretariatDeptMapper.selectByExample(example) | branch=L1332 if (admin != null && admin.getIsAdmin() >= 3) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/SecretariatDeptServiceImpl.java#L244 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_secretariat_dept_member | operation=secretariatDeptMemberMapper.selectByExample(example) | branch=L1332 else !(admin != null && admin.getIsAdmin() >= 3) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/SecretariatDeptServiceImpl.java#L297 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #25 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #26 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #28 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #29 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.DeclareClient | method=searchApplySubject(java.lang.Integer,java.lang.String) | targetApp=xhy-declare | path=/admin/declaration/server/searchApplySubject | branch=L222 if (provider != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57
- #2 | client=com.shy.common.client.DeclareClient | method=getApplySubject(java.lang.Integer,java.util.List) | targetApp=xhy-declare | path=/admin/declaration/server/getApplySubject | branch=L360 if (provider != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L219 if (CommonUtil.isNotBlank(applySubject)) | snippet=AssertUtils.error(processType == null,"请选择申请类型！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L220
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L219 if (CommonUtil.isNotBlank(applySubject)) | snippet=AssertUtils.error(processIds == null || processIds.isEmpty(),"未找到匹配的申请事项！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L225
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L402 if (candidates.size() > MAX_VISIBLE_CANDIDATES) | snippet=new ValidateException(MSG_VISIBLE_TOO_LARGE) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L197 else !(processType != null) | snippet=new ValidateException(MSG_SEARCH_UNAVAILABLE) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L419
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L429 if (hits.size() > MAX_TITLE_HITS) | snippet=new ValidateException(MSG_HITS_TOO_MANY) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L430

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=53 | reason=LLM 源码切片仅保留前 24/53 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- DeclareClient.searchApplySubject path=/admin/declaration/server/searchApplySubject app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L57 branch=L222 if (provider != null)
- DeclareClient.getApplySubject path=/admin/declaration/server/getApplySubject app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38 branch=L360 if (provider != null)

### C. 条件锚点（重要）
- 本接口共 20 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminProcessController sig=getMyDeal(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L83-L97 incomingBranch=None
```java
  83:     @GetMapping("/getMyDeal")
  84:     @Operation(summary = "我处理过的")
  85:     public Object getMyDeal(@RequestParam(defaultValue = "1") Integer page,
  86:                             @RequestParam(defaultValue = "10") Integer limit,
  87:                             @RequestShId Integer shId,
  88:                             @RequestUser Long userId,
  89:                             Integer processType,
  90:                             String applyUserCompany,
  91:                             String applySubject,
  92:                             String remark,
  93:                             String applyUserName,
  94:                             String applyUserMobile) {
  95:         return ResponseUtil.ok(processService.getMyDeal(shId, userId, page, limit, processType,
  96:                 applyUserCompany, applySubject, remark, applyUserName, applyUserMobile));
  97:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProcessServiceImpl sig=getMyDeal(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L289-L294 incomingBranch=None
```java
 289:     @Override
 290:     public Map<String, Object> getMyDeal(Integer shId, Long userId, Integer page, Integer limit, Integer processType,
 291:                                          String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile) {
 292:         return processTodoService.getMyDeal(shId, userId, page, limit, processType,
 293:                 applyUserCompany, applySubject, remark, applyUserName, applyUserMobile);
 294:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=getMyDeal(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L184-L215 incomingBranch=None
```java
 184:     @Override
 185:     public Map<String, Object> getMyDeal(Integer shId, Long userId, Integer page, Integer limit, Integer processType,
 186:                                          String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile) {
 187:         if (userId == 0) {
 188:             return Maps.newHashMap();
 189:         }
 190:         XhyAdmin admin = adminService.getByUserId(userId);
 191:         boolean isAdmin = admin != null;
 192:         List<Long> groupIds = resolveUserGroupIds(shId, userId);
 193:         Map<String, Object> map = Maps.newHashMap();
 194: 
 195:         List<Long> processIds = null;
 196:         if (CommonUtil.isNotBlank(applySubject)) {
 197:             if (processType != null) {
 198:                 processIds = searchApplySubject(shId, processType, applySubject);
 199:             } else {
 200:                 // 会员端跨类型搜索：先取已办可见候选（与 getMyDeal 同口径，groupIds 传 null），再按显示标题过滤
 201:                 processIds = filterMemberCandidates(shId, applySubject,
 202:                         processMapper.findMemberDealCandidates(shId, userId, isAdmin));
 203:                 if (processIds.isEmpty()) {
 204:                     return emptyListResult();
 205:                 }
 206:             }
 207:         }
 208:         PageHelper.startPage(page, limit);
 209:         List<ProcessToDoVo> processList = processMapper.getMyDeal(shId, userId, null, processType,
 210:                 applyUserCompany, remark, applyUserName, applyUserMobile, processIds, isAdmin);
 211:         setInfo(shId, processList);
 212:         map.put("list", processList);
 213:         map.put("count", ((int) PageInfo.of(processList).getTotal()));
 214:         return map;
 215:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.AdminServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76 incomingBranch=None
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

### [5] role=service depth=3 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=resolveUserGroupIds(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L307-L312 incomingBranch=None
```java
 307:     private List<Long> resolveUserGroupIds(Integer shId, Long userId) {
 308:         List<Long> operateUsers = processTemplateService.getOperateUsers(shId, userId);
 309:         return operateUsers.stream()
 310:                 .filter(id -> !Objects.equals(id, userId))
 311:                 .collect(Collectors.toList());
 312:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=searchApplySubject(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L217-L229 incomingBranch=L197 if (processType != null)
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

### [7] role=service depth=3 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=filterMemberCandidates(java.lang.Integer,java.lang.String,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L389-L435 incomingBranch=L197 else !(processType != null)
```java
 389:     /**
 390:      * 会员端搜索：把「当前 Tab 可见候选」按列表显示标题过滤成 processId 集合。
 391:      *
 392:      * <p>标题与列表同源：OA 走 {@code getTodoListMeta}（取 apply_reason），其他类型走
 393:      * {@link ProcessMetadataProvider#getApplySubject}，不另写一套组成字段 SQL。
 394:      * 命中为空返回空集合（调用方直接回空列表，不进列表 Mapper、不起 PageHelper）；</p>
 395:      */
 396:     private List<Long> filterMemberCandidates(Integer shId, String applySubject, List<ProcessToDoVo> candidates) {
 397:         long start = System.currentTimeMillis();
 398:         String keyword = normalizeKeyword(applySubject);
 399:         if (StringUtils.isEmpty(keyword) || CollUtil.isEmpty(candidates)) {
 400:             return Collections.emptyList();
 401:         }
 402:         if (candidates.size() > MAX_VISIBLE_CANDIDATES) {
 403:             // 不能用前 2000 条继续搜：截断后的结果会被误当成完整结果
 404:             throw new ValidateException(MSG_VISIBLE_TOO_LARGE);
 405:         }
 406:         Map<Integer, List<Long>> subjectIdsByType = candidates.stream()
 407:                 .filter(item -> item.getProcessType() != null && item.getSubjectId() != null)
 408:                 .collect(Collectors.groupingBy(ProcessToDoVo::getProcessType,
 409:                         Collectors.mapping(ProcessToDoVo::getSubjectId, Collectors.toList())));
 410:         Map<Long, String> titleMap = new HashMap<>();
 411:         for (Map.Entry<Integer, List<Long>> entry : subjectIdsByType.entrySet()) {
 412:             List<Long> subjectIds = entry.getValue().stream().distinct().collect(Collectors.toList());
 413:             try {
 414:                 titleMap.putAll(loadDisplaySubjectMap(shId, entry.getKey(), subjectIds));
 415:             } catch (Exception e) {
 416:                 // 某一类型取不到标题就整次失败，禁止返回残缺结果
 417:                 logger.error("会员端搜索取显示标题失败，shId={}, processType={}, size={}",
 418:                         shId, entry.getKey(), subjectIds.size(), e);
 419:                 throw new ValidateException(MSG_SEARCH_UNAVAILABLE);
 420:             }
 421:         }
 422:         Set<Long> hits = new LinkedHashSet<>();
 423:         for (ProcessToDoVo candidate : candidates) {
 424:             String title = titleMap.get(candidate.getSubjectId());
 425:             if (StringUtils.isNotBlank(title) && title.contains(keyword)) {
 426:                 hits.add(candidate.getId());
 427:             }
 428:         }
 429:         if (hits.size() > MAX_TITLE_HITS) {
 430:             throw new ValidateException(MSG_HITS_TOO_MANY);
 431:         }
 432:         logger.info("会员端列表搜索（显示标题过滤）：shId={}, 候选={}, 类型数={}, 命中={}, 耗时={}ms",
 433:                 shId, candidates.size(), subjectIdsByType.size(), hits.size(), System.currentTimeMillis() - start);
 434:         return new ArrayList<>(hits);
 435:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=emptyListResult() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L475-L480 incomingBranch=L203 if (processIds.isEmpty())
```java
 475:     private Map<String, Object> emptyListResult() {
 476:         Map<String, Object> map = Maps.newHashMap();
 477:         map.put("list", new ArrayList<>());
 478:         map.put("count", 0);
 479:         return map;
 480:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=setInfo(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L325-L385 incomingBranch=None
```java
 325:     private void setInfo(Integer shId, List<ProcessToDoVo> processList) {
 326:         List<Long> processIds = processList.stream().map(ProcessToDoVo::getId).collect(Collectors.toList());
 327:         final Map<Long, ProcessUserBo> processUserBoMap = CollUtil.isNotEmpty(processIds)
 328:                 ? processOperateUserService.getCurOperateUserInfo(shId, processIds)
 329:                 : new HashMap<>();
 330:         Map<Long, XhyProcessLog> processLogMap = new HashMap<>();
 331:         if (CollUtil.isNotEmpty(processList)) {
 332:             List<XhyProcessLog> processLogs = processLogService.listLatestLogsByProcessIds(shId, processIds);
 333:             processLogMap = processLogs.stream().collect(Collectors.toMap(XhyProcessLog::getProcessId, e -> e, (a, b) -> a));
 334:         }
 335: 
 336:         List<Long> userIds = processList.stream().map(ProcessToDoVo::getApplyUser).filter(Objects::nonNull).collect(Collectors.toList());
 337:         Map<Long, UserBo> userMap = CommonUtil.collectionIsNotNull(userIds)
 338:                 ? memberUserSpi.getByIds(userIds) : new HashMap<>();
 339:         Map<Long, String> subjectTitleMap = new HashMap<>();
 340:         Map<Long, String> oaTemplateTitleMap = new HashMap<>();
 341:         Map<Integer, List<ProcessToDoVo>> typeMap = processList.stream()
 342:                 .filter(item -> item.getProcessType() != null)
 343:                 .collect(Collectors.groupingBy(ProcessToDoVo::getProcessType));
 344:         for (Integer processType : typeMap.keySet()) {
 345:             List<Long> subjectIds = typeMap.get(processType).stream()
 346:                     .map(ProcessToDoVo::getSubjectId)
 347:                     .filter(Objects::nonNull)
 348:                     .distinct()
 349:                     .collect(Collectors.toList());
 350:             if (subjectIds.isEmpty()) {
 351:                 continue;
 352:             }
 353:             if (Objects.equals(processType, ProcessTypeEnum.OA_APPLY.getType())) {
 354:                 OaTodoListMeta oaMeta = oaApplyService.getTodoListMeta(shId, subjectIds);
 355:                 subjectTitleMap.putAll(oaMeta.getApplySubjectMap());
 356:                 oaTemplateTitleMap.putAll(oaMeta.getTemplateTitleMap());
 357:                 continue;
 358:             }
 359:             ProcessMetadataProvider provider = metadataRegistry.get(processType);
 360:             if (provider != null) {
 361:                 Map<Long, String> subjectMap = provider.getApplySubject(shId, subjectIds);
 362:                 if (subjectMap != null && !subjectMap.isEmpty()) {
 363:                     subjectTitleMap.putAll(subjectMap);
 364:                 }
 365:             }
 366:         }
 367: 
 368:         for (ProcessToDoVo process : processList) {
 369:             UserBo user = userMap.getOrDefault(process.getApplyUser(), new UserBo());
 370:             process.setApplyUserName(user.getUsername());
 371:             process.setApplyUserCompany(user.getCompanyName());
 372:             process.setApplyUserMobile(user.getMobile());
 373:             process.setApplyUserJobName(user.getJobName());
 374:             process.setApplySubject(subjectTitleMap.getOrDefault(process.getSubjectId(), ""));
 375:             if (Objects.equals(process.getProcessType(), ProcessTypeEnum.OA_APPLY.getType())) {
 376:                 process.setProcessTemplateName(oaTemplateTitleMap.get(process.getSubjectId()));
 377:             }
 378:             XhyProcessLog processLog = processLogMap.get(process.getId());
 379:             if (processLog != null && (processLog.getOperateStatus() == -1 || processLog.getOperateStatus() == -2)) {
 380:                 process.setRejectRemark(processLog.getRemark());
 381:             }
 382:         }
 383: 
 384:         processList.forEach(process -> process.setProcessUserBo(processUserBoMap.get(process.getId())));
 385:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.AdminServiceImpl sig=applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getOperateUsers(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1323-L1349 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=component depth=4 class=com.shy.db.process.pipeline.meta.ProcessMetadataRegistry sig=get(int) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/meta/ProcessMetadataRegistry.java#L50-L52 incomingBranch=L219 if (CommonUtil.isNotBlank(applySubject))
```java
  50:     public ProcessMetadataProvider get(int processType) {
  51:         return map.get(processType);
  52:     }
```

### [14] role=component depth=4 class=com.shy.db.process.metadata.PointApplyMetadataProvider sig=searchApplySubject(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L56-L59 incomingBranch=L222 if (provider != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=component depth=4 class=com.shy.db.process.metadata.ProjectDeclareMetadataProvider sig=searchApplySubject(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L55-L58 incomingBranch=L222 if (provider != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=normalizeKeyword(java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L463-L473 incomingBranch=L197 else !(processType != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=loadDisplaySubjectMap(java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L437-L461 incomingBranch=L197 else !(processType != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.ProcessOperateUserServiceImpl sig=getCurOperateUserInfo(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L104-L193 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.ProcessLogServiceImpl sig=listLatestLogsByProcessIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L516-L523 incomingBranch=L331 if (CollUtil.isNotEmpty(processList))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.OaApplyServiceImpl sig=getTodoListMeta(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L382-L419 incomingBranch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=4 class=com.shy.db.process.metadata.PointApplyMetadataProvider sig=getApplySubject(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L34-L37 incomingBranch=L360 if (provider != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=4 class=com.shy.db.process.metadata.ProjectDeclareMetadataProvider sig=getApplySubject(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L36-L39 incomingBranch=L360 if (provider != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
