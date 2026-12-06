# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ffd617feb679f7cd`
- routeId: `ffd617feb679f7cd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/process/audit`
- resolvedPath: `/admin/process/audit`
- controller: `AdminProcessController`
- handlerSignature: `com.shy.admin.controller.AdminProcessController#audit(com.shy.common.process.dto.ProcessAuditDto,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java`
- handlerSummary: 流程审批
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| processAuditDto | body | com.shy.common.process.dto.ProcessAuditDto | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（31 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_admin_user_role, xhy_company, xhy_form, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_member_offer, xhy_oa_apply, xhy_process, xhy_process_log, xhy_process_node, xhy_user
- tablesWritten: xhy_form_answer, xhy_process, xhy_process_log

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByPrimaryKey(processId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByPrimaryKey(nodeId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=write | sqlOp=DML | table=xhy_process_log | operation=processLogMapper.insertSelective(processLog) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #10 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #11 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #12 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #13 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByPrimaryKeySelective(process) | branch=L73 if (expectedNodeId == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #14 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByExampleSelective(update,example) | branch=L64 if (result.isWait()) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #15 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #16 | kind=read | sqlOp=SELECT | table=xhy_user | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #17 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #18 | kind=read | sqlOp=SELECT | table=xhy_company | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #19 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExampleLimitOne(example) | branch=L82 if (nextNode == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418 | via=dao-method-heuristic
- #20 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #23 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(roleExample) | branch=L194 if (!userIds.isEmpty()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(branchExample) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=xhy_oa_apply | operation=oaApplyMapper.selectByPrimaryKey(process.getSubjectId()) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OrgOperatorSupport.java#L85 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #26 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.selectByExample(example) | branch=L64 if ("and".equals(curNode.getAuditType()) && curNode.getOperateUserId() != null && operateUserResolverReg...) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L117 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=xhyMemberOfferMapper.selectByExample(example) | branch=L160 if (isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224 | via=SelectByExampleMapper.selectByExample
- #28 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample
- #29 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #30 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #31 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.DeclareClient | method=getRecordById(java.lang.Long) | targetApp=xhy-declare | path=/admin/declaration/server/getRecordById | branch=L53 if (CollUtil.isNotEmpty(nodes)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(process == null,"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(curNode == null,"未找到当前节点！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(auditDto.getUserId() == null || auditDto.getUserId() <= 0,"请输入操作人信息") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L32 if (!isAuditing(process)) | snippet=new ValidateException(message) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L451 if (curNode.getStartTime() != null && curNode.getStartTime().after(new Date())) | snippet=new ValidateException("审批还未开始！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L453
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L455 if (curNode.getEndTime() != null && curNode.getEndTime().before(new Date())) | snippet=new ValidateException("审批已结束！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L457
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!operateUserResolverRegistry.canAudit(ctx),"没有操作权限") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CommonUtil.isNotBlank(dto.getFormFile()) && !ordinary,"当前节点不支持上传审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L557
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(node.getFormId() == null && hasData,"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L563
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto.getFormId() != null && !Objects.equals(node.getFormId(),dto.getFormId()),"节点表单配置已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L564
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(templateRequired && CommonUtil.isBlank(dto.getFormFile()),"请上传审核表") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L571
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getCurNodeId() == null,"请刷新当前节点后重新上传文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L573
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted()) || !Objects.equals(form.getShId(),process.getShId()) || !Objects.equals(form.getUseTo()... | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L574
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L572 if (CommonUtil.isNotBlank(dto.getFormFile())) | snippet=AssertUtils.error(dto.getFormFile().length() > 1024 || !XhyStorageUrlUtils.isTrustedStorageUrl(dto.getFormFile()),"请上传有效的审核表单文件") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L577
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | snippet=AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | snippet=AssertUtils.error(formBo.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers())) | snippet=AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3068 if (pageMultiNum > multiLimit) | snippet=new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName())) | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | snippet=new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54
- #24 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId()) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70
- #25 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #26 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L76 if (type == null) | snippet=new ValidateException("未知的节点类型: " + nodeTypeCode) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77
- #27 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L80 if (handler == null) | snippet=new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81
- #28 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72
- #29 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(node == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L118
- #30 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L96 if (depth++ > MAX_TRANSIT_DEPTH) | snippet=new ValidateException("一次性节点跳过链过深，可能存在环形引用！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97
- #31 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L77 if (operatorUserIds.isEmpty()) | snippet=new ValidateException(operateUserResolverRegistry.countersignMissMessage(curNode.getOperateUserType())) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OperationNodeHandler.java#L79
- #32 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84
- #33 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #34 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #35 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #36 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #37 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #38 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #39 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ProcessAuditServiceImpl | method=audit(com.shy.common.process.dto.ProcessAuditDto) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L46
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=audit(com.shy.common.process.dto.ProcessAuditDto) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswer(com.shy.common.bo.FormBo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessPipelineEngine | method=execute(com.shy.db.process.pipeline.ProcessContext) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44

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
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=156 | reason=LLM 源码切片仅保留前 24/156 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_process_log ← operation=processLogMapper.insertSelective(processLog) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_process ← operation=processMapper.updateByPrimaryKeySelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75；branch=L73 if (expectedNodeId == null)
- 表 xhy_process ← operation=processMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93；branch=L64 if (result.isWait())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- DeclareClient.getRecordById path=/admin/declaration/server/getRecordById app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54 branch=L53 if (CollUtil.isNotEmpty(nodes))

### C. 条件锚点（重要）
- 本接口共 19 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminProcessController sig=audit(com.shy.common.process.dto.ProcessAuditDto,com.shy.common.auth.entity.XhyPrincipal,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L258-L269 incomingBranch=None
```java
 258:     @PostMapping("/audit")
 259:     @Operation(summary = "流程审批")
 260:     @Idempotent
 261:     public Object audit(@RequestBody @Validated ProcessAuditDto processAuditDto,
 262:                         @LoginInfo XhyPrincipal principal,
 263:                         @RequestShId Integer shId) {
 264:         // 协会与操作人一律取登录身份，不信任请求体中的 shId/userId。
 265:         processAuditDto.setShId(shId);
 266:         processAuditDto.setUserId(principal.getUserId());
 267:         processService.audit(processAuditDto);
 268:         return ResponseUtil.ok();
 269:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProcessServiceImpl sig=audit(com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L350-L353 incomingBranch=None
```java
 350:     @Override
 351:     public ProcessAuditResultVo audit(ProcessAuditDto auditDto) {
 352:         return processAuditService.audit(auditDto);
 353:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessAuditServiceImpl sig=audit(com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L46-L51 incomingBranch=None
```java
  46:     @Transactional(rollbackFor = Exception.class)
  47:     @Override
  48:     public ProcessAuditResultVo audit(ProcessAuditDto auditDto) {
  49:         logger.info("===============流程审批：{}", JsonUtils.objectToJson(auditDto));
  50:         return applicationService.audit(auditDto);
  51:     }
```

### [4] role=service depth=3 class=com.shy.db.process.pipeline.ProcessApplicationService sig=audit(com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128 incomingBranch=None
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

### [5] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=prepareAudit(com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L521-L552 incomingBranch=None
```java
 521:     private AuditPreparation prepareAudit(ProcessAuditDto auditDto) {
 522:         XhyProcess process = processInstanceSupport.findProcessById(auditDto.getProcessId());
 523:         AssertUtils.error(process == null, "流程不存在！");
 524:         AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(), process.getShId()), "流程不存在！");
 525:         // 只有「审核中」的流程可以审批：通过/驳回/已终止的流程不能再被推进（显式拦截，不依赖操作人类型偶然拒绝）
 526:         ProcessStatusGuard.requireAuditing(process, "流程已结束，不能再审批！");
 527: 
 528:         auditDto.setShId(process.getShId());
 529: 
 530:         XhyProcessNode curNode = processTemplateService.getNodeById(process.getNodeId());
 531:         AssertUtils.error(curNode == null, "未找到当前节点！");
 532:         // 停在结束节点的流程同样视为已结束，避免用 END 节点的权限判定给出误导性的「没有操作权限」
 533:         AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),
 534:                 "流程已结束，不能再审批！");
 535:         // 操作人必须是真实用户：不再把 -1 当"系统审批"免检开关（该值可被外部请求构造，等于后门）。
 536:         // 历史上 -1 表示"系统自动操作"，现网已改为 pipeline 内的自动跳过（NodeResult.skip），不需要走审批入口；
 537:         // 这里打 warn，便于在回归中发现仍按老口径传 -1 的调用方。
 538:         if (Objects.equals(auditDto.getUserId(), -1L)) {
 539:             log.warn("审批请求使用系统操作人 -1（已不再支持，按无操作人拒绝）：processId={}, nodeId={}",
 540:                     process.getId(), process.getNodeId());
 541:         }
 542:         AssertUtils.error(auditDto.getUserId() == null || auditDto.getUserId() <= 0, "请输入操作人信息");
 543:         AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),
 544:                 "与流程所处节点不匹配，请检查是否重复提交！");
 545:         AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType())
 546:                         && !auditDto.getNodeType().equals(curNode.getType()),
 547:                 "节点类型错误");
 548: 
 549:         checkAudit(process, auditDto.getUserId(), curNode);
 550:         validateNodeFormSubmission(process, curNode, auditDto);
 551:         return new AuditPreparation(process, curNode);
 552:     }
```

### [6] role=other depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService.AuditPreparation sig=getProcess() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L652-L654 incomingBranch=None
```java
 652:         private XhyProcess getProcess() {
 653:             return process;
 654:         }
```

### [7] role=other depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService.AuditPreparation sig=getCurrentNode() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L656-L658 incomingBranch=None
```java
 656:         private XhyProcessNode getCurrentNode() {
 657:             return currentNode;
 658:         }
```

### [8] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=auditWithProcessLog(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L304-L319 incomingBranch=None
```java
 304:     private XhyProcessLog auditWithProcessLog(XhyProcess process, XhyProcessNode curNode, ProcessAuditDto dto) {
 305:         XhyProcessLog processLog = genProcessLog(process, curNode, dto);
 306:         if (CollUtil.isNotEmpty(dto.getPageAnswers())) {
 307:             FormBo formBo = new FormBo(dto.getPageAnswers(),
 308:                     processLog.getFormId(), processLog.getId(), dto.getUserId());
 309:             formService.saveAnswer(formBo);
 310:             processLog.setScore(formBo.getScore());
 311:             processLog.setRemark(formBo.getRemark());
 312:             processLog.setSignUrl(formBo.getSignUrl());
 313:             if (processLog.getAuditResultType() == null) {
 314:                 processLog.setAuditResultType(formBo.getAuditResultType());
 315:             }
 316:         }
 317:         processLogSupport.addAuditLog(processLog);
 318:         return processLog;
 319:     }
```

### [9] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=runAuditPipeline(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L130-L148 incomingBranch=None
```java
 130:     /**
 131:      * 审批前置补充（各业务类型可回填 auditDto，如 getBizInfo → auditCompany）+ 构建上下文 + 执行 Pipeline。
 132:      */
 133:     private XhyProcessNode runAuditPipeline(XhyProcess process, XhyProcessNode curNode,
 134:                                             ProcessAuditDto auditDto) {
 135:         callbackRegistry.get(process.getProcessType())
 136:                 .prepareAuditDto(auditDto, process.getSubjectId(), process.getProcessTemplateId());
 137: 
 138:         ProcessContext ctx = ProcessContext.builder()
 139:                 .process(process)
 140:                 .currentNode(curNode)
 141:                 .auditDto(auditDto)
 142:                 .phase(Phase.AUDIT)
 143:                 // 并发保护：落库时要求流程仍停在本节点，防止两人同时审批连跳两级
 144:                 .expectedNodeId(curNode.getId())
 145:                 .build();
 146: 
 147:         return pipelineEngine.execute(ctx);
 148:     }
```

### [10] role=component depth=5 class=com.shy.db.service.support.ProcessInstanceSupport sig=findProcessById(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53 incomingBranch=None
```java
  48:     /**
  49:      * 按 id 查流程
  50:      */
  51:     public XhyProcess findProcessById(Long processId) {
  52:         return processMapper.selectByPrimaryKey(processId);
  53:     }
```

### [11] role=other depth=5 class=com.shy.db.process.pipeline.ProcessStatusGuard sig=requireAuditing(com.shy.db.entity.XhyProcess,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L30-L35 incomingBranch=None
```java
  30:     /** 断言仍处于「审核中」，否则抛业务异常（具体提示由调用方按场景给） */
  31:     public static void requireAuditing(XhyProcess process, String message) {
  32:         if (!isAuditing(process)) {
  33:             throw new ValidateException(message);
  34:         }
  35:     }
```

### [12] role=service depth=5 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getNodeById(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L832-L835 incomingBranch=None
```java
 832:     @Override
 833:     public XhyProcessNode getNodeById(Long nodeId) {
 834:         return processNodeMapper.selectByPrimaryKey(nodeId);
 835:     }
```

### [13] role=service depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService sig=checkAudit(com.shy.db.entity.XhyProcess,java.lang.Long,com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L449-L492 incomingBranch=None
```java
 449:     private void checkAudit(XhyProcess process, Long userId, XhyProcessNode curNode) {
 450:         // 时效
 451:         if (curNode.getStartTime() != null
 452:                 && curNode.getStartTime().after(new Date())) {
 453:             throw new ValidateException("审批还未开始！");
 454:         }
 455:         if (curNode.getEndTime() != null
 456:                 && curNode.getEndTime().before(new Date())) {
 457:             throw new ValidateException("审批已结束！");
 458:         }
 459:         //专家评审/会审节点的权限在业务侧校验
 460:         if (ProcessNodeTypeEnum.isExpertNode(curNode.getType()) || ProcessNodeTypeEnum.FINAL_COMMENT.getCode().equals(curNode.getType())) {
 461:             return;
 462:         }
 463: 
 464:         // 超管免校验
 465:         int isAdmin = 0;
 466:         XhyAdmin admin = adminService.getByUserId(userId);
 467:         if (admin != null) {
 468:             isAdmin = admin.getIsAdmin();
 469:         }
 470:         if (isAdmin >= 3) {
 471:             return;
 472:         }
 473: 
 474:         Long operateUser = process.getOperateUser();
 475:         String operateUserType = process.getOperateUserType();
 476: 
 477:         // 审批权限统一走操作人解析：解析出候选人列表后判断当前登录人是否在列表内。
 478:         // 用户组/部门也走同一口径（单次窄索引查询 + 列表比较），不再各类型一套写法。
 479:         OperateUserContext ctx = OperateUserContext.builder()
 480:                 .shId(process.getShId())
 481:                 .processId(process.getId())
 482:                 .nodeId(curNode.getId())
 483:                 .applyUserId(process.getApplyUser())
 484:                 .operateUser(operateUser)
 485:                 .operateUserType(operateUserType)
 486:                 .process(process)
 487:                 .node(curNode)
 488:                 .auditUserId(userId)
 489:                 .build();
 490:         // 未识别的类型：解析器记 warn 并返回无候选人，这里按「没有操作权限」拒绝（不再静默放行）
 491:         AssertUtils.error(!operateUserResolverRegistry.canAudit(ctx), "没有操作权限");
 492:     }
```

### [14] role=service depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService sig=validateNodeFormSubmission(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L554-L580 incomingBranch=None
```java
 554:     /** 只约束申报普通节点，保留专家评分和其他业务原有表单规则。 */
 555:     private void validateNodeFormSubmission(XhyProcess process, XhyProcessNode node, ProcessAuditDto dto) {
 556:         boolean ordinary = isOrdinaryNodeForm(process, node);
 557:         AssertUtils.error(CommonUtil.isNotBlank(dto.getFormFile()) && !ordinary, "当前节点不支持上传审核表单文件");
 558:         if (!ordinary) {
 559:             return;
 560:         }
 561:         boolean hasData = dto.getFormId() != null || CollUtil.isNotEmpty(dto.getPageAnswers())
 562:                 || CommonUtil.isNotBlank(dto.getFormFile());
 563:         AssertUtils.error(node.getFormId() == null && hasData, "节点表单配置已变更，请刷新后重试");
 564:         AssertUtils.error(dto.getFormId() != null && !Objects.equals(node.getFormId(), dto.getFormId()),
 565:                 "节点表单配置已变更，请刷新后重试");
 566:         // 不接受旧人员记录或客户端补回已取消的表单，日志按当前引用保存。
 567:         dto.setFormId(node.getFormId());
 568:         XhyForm form = node.getFormId() == null ? null : formService.getForm(node.getFormId());
 569:         // 配了审核表模板就必须随本次审核提交，避免只靠某一端拦截。
 570:         boolean templateRequired = isAuditSheetTemplate(form, process.getShId());
 571:         AssertUtils.error(templateRequired && CommonUtil.isBlank(dto.getFormFile()), "请上传审核表");
 572:         if (CommonUtil.isNotBlank(dto.getFormFile())) {
 573:             AssertUtils.error(dto.getCurNodeId() == null, "请刷新当前节点后重新上传文件");
 574:             AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted())
 575:                     || !Objects.equals(form.getShId(), process.getShId()) || !Objects.equals(form.getUseTo(), 1),
 576:                     "当前表单不支持上传审核文件");
 577:             AssertUtils.error(dto.getFormFile().length() > 1024
 578:                     || !XhyStorageUrlUtils.isTrustedStorageUrl(dto.getFormFile()), "请上传有效的审核表单文件");
 579:         }
 580:     }
```

### [15] role=service depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService sig=genProcessLog(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,com.shy.common.process.dto.ProcessAuditDto) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L321-L344 incomingBranch=None
```java
 321:     private XhyProcessLog genProcessLog(XhyProcess process, XhyProcessNode curNode, ProcessAuditDto dto) {
 322:         Long auditCompany = ProcessNodeTypeEnum.COMPANY_AUDIT.getCode().equals(curNode.getType())
 323:                 ? process.getOperateUser() : null;
 324: 
 325:         XhyProcessLog log = new XhyProcessLog();
 326:         log.setId(SequenceUtils.getLongSequence());
 327:         log.setShId(process.getShId());
 328:         log.setProcessId(dto.getProcessId());
 329:         log.setNodeId(curNode.getId());
 330:         log.setAuditResultType(dto.getAuditResultType());
 331:         log.setOpreateCompany(auditCompany);
 332:         log.setNodeName(curNode.getName());
 333:         log.setFormId(dto.getFormId() != null ? dto.getFormId() : curNode.getFormId());
 334:         // 文件仅在审核日志成功保存后对后续节点可见，不写表单定义。
 335:         log.setFormFile(dto.getFormFile());
 336:         log.setOperateUser(dto.getUserId());
 337:         log.setIsChecker(dto.getIsChecker());
 338:         log.setOperateStatus(dto.getAuditStatus());
 339:         log.setRemark(dto.getAuditRemark());
 340:         log.setCreateTime(new Date());
 341:         log.setUpdateTime(new Date());
 342:         log.setDeleted(false);
 343:         return log;
 344:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=saveAnswer(com.shy.common.bo.FormBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3041-L3100 incomingBranch=L306 if (CollUtil.isNotEmpty(dto.getPageAnswers()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=component depth=5 class=com.shy.db.service.support.ProcessLogSupport sig=addAuditLog(com.shy.db.entity.XhyProcessLog) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L36-L41 incomingBranch=None
```java
  36:     /**
  37:      * 新增一条审核日志
  38:      */
  39:     public void addAuditLog(XhyProcessLog processLog) {
  40:         processLogMapper.insertSelective(processLog);
  41:     }
```

### [18] role=component depth=5 class=com.shy.db.process.callback.ProjectDeclareProcessCallback sig=prepareAuditDto(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L40-L59 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=component depth=5 class=com.shy.db.process.pipeline.ProcessCallbackRegistry sig=get(int) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessCallbackRegistry.java#L55-L57 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=5 class=com.shy.db.process.pipeline.ProcessPipelineEngine sig=execute(com.shy.db.process.pipeline.ProcessContext) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44-L95 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=6 class=com.shy.db.process.pipeline.ProcessStatusGuard sig=isAuditing(com.shy.db.entity.XhyProcess) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L24-L28 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=6 class=com.shy.db.service.impl.AdminServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=6 class=com.shy.db.process.operator.OperateUserResolverRegistry sig=canAudit(com.shy.db.process.operator.OperateUserContext) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L65-L76 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.process.pipeline.ProcessApplicationService sig=isOrdinaryNodeForm(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L582-L588 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
