# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e89c6c8eafd491af`
- routeId: `e89c6c8eafd491af`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/changeApply/changeCompanyName`
- resolvedPath: `/mina/wx/changeApply/changeCompanyName`
- controller: `WxChangeApplyController`
- handlerSignature: `com.shy.wx.controller.WxChangeApplyController#changeCompanyName(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.String,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxChangeApplyController.java`
- handlerSummary: 单位名称变更申请
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| memberId | queryOrForm | java.lang.Long | True |  |  |
| newCompanyName | queryOrForm | java.lang.String | True |  |  |
| attachUrl | queryOrForm | java.lang.String | False |  |  |
| applyUserId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（15 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L428`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L242`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L248`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L428`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L242`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L248`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_admin_user_role, xhy_change_apply, xhy_company, xhy_global_process_config, xhy_member_offer, xhy_member_user, xhy_oa_apply, xhy_process_log, xhy_process_node, xhy_user, zp_company_content, zp_honesty_wx_evaluate, zp_member_industry
- tablesWritten: xhy_change_apply, xhy_process, xhy_process_log

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_change_apply | operation=changeApplyMapper.insertSelective(changeApply) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L835 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.selectByExampleLimitOne(example) | branch=L250 if (!Objects.equals(member.getUserId(),applyUserId)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L608 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_change_apply | operation=changeApplyMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L302 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=xhy_change_apply | operation=changeApplyMapper.updateByPrimaryKeySelective(updateApply) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L294 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #5 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(companyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L76 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=zp_company_content | operation=companyContentMapper.selectByPrimaryKey(companyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L80 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=zp_honesty_wx_evaluate | operation=companyMapper.getAverage(companyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L84 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L61-63
- #8 | kind=read | sqlOp=SELECT | table=xhy_global_process_config | operation=processConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.insertSelective(process) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45 | via=InsertSelectiveMapper.insertSelective
- #10 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L129 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418 | via=dao-method-heuristic
- #12 | kind=write | sqlOp=DML | table=xhy_process_log | operation=processLogMapper.insertSelective(processLog) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40 | via=InsertSelectiveMapper.insertSelective
- #13 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByPrimaryKeySelective(process) | branch=L73 if (expectedNodeId == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #14 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByExampleSelective(update,example) | branch=L64 if (result.isWait()) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #15 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByPrimaryKey(nodeId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #17 | kind=read | sqlOp=SELECT | table=xhy_user | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #18 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #19 | kind=read | sqlOp=SELECT | table=xhy_company | operation=processLogMapper.findByProcessId(shId,processId,userId,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L75 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L67-84 | dynamicTags=if
- #20 | kind=read | sqlOp=SELECT | table=xhy_oa_apply | operation=oaApplyMapper.selectByPrimaryKey(process.getSubjectId()) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OrgOperatorSupport.java#L85 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(roleExample) | branch=L194 if (!userIds.isEmpty()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(branchExample) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.selectByExample(example) | branch=L64 if ("and".equals(curNode.getAuditType()) && curNode.getOperateUserId() != null && operateUserResolverReg...) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L117 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=xhyMemberOfferMapper.selectByExample(example) | branch=L160 if (isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | branch=L50 if (orgOperatorSupport.isOrgOperateType(ctx.getCurrentNode().getOperateUserType())) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L427 if (company == null) | snippet=new ValidateException("单位会员不存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L428
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L241 if (memberId == 0) | snippet=new ValidateException("请先加入会员") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L242
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L247 if (member == null) | snippet=new ValidateException("未找到会员信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L248
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L252 if (contactUser == null) | snippet=new ValidateException("只有该单位的负责人或者联系人才能申请！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L253
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L259 if (changeApply != null) | snippet=new ValidateException("已存在变更申请,请不要重复提交") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L260
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(templateId == null || templateId == 0,errMsg) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L284
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | snippet=new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId()) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70
- #10 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L76 if (type == null) | snippet=new ValidateException("未知的节点类型: " + nodeTypeCode) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L77
- #12 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L80 if (handler == null) | snippet=new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L71 if (!processInstanceSupport.transitProcess(process,ctx.getExpectedNodeId())) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(node == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L118
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L96 if (depth++ > MAX_TRANSIT_DEPTH) | snippet=new ValidateException("一次性节点跳过链过深，可能存在环形引用！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L97
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L77 if (operatorUserIds.isEmpty()) | snippet=new ValidateException(operateUserResolverRegistry.countersignMissMessage(curNode.getOperateUserType())) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/OperationNodeHandler.java#L79
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ChangeApplyServiceImpl | method=applyChangeCompanyName(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L421
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=start(com.shy.common.process.dto.StartProcessRequest) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessPipelineEngine | method=execute(com.shy.db.process.pipeline.ProcessContext) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(approved ? ctx.toApprovedEvent(this,ctx.getRemark(),sendMessage) : ctx.toRejectedEvent(this,ctx.getRemark(),send... | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47
- ev#2 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeEnteredEvent(this,node)) | branch=L74 if (ctx.getPhase() == Phase.ENTRY && shouldNotifyOnEnter(node.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171
- ev#3 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(ctx.toNodeLeftEvent(this,node,nextNode)) | branch=L74 if (endCode.equalsIgnoreCase(nextNode.getType())) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=90 | reason=LLM 源码切片仅保留前 24/90 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_change_apply ← operation=changeApplyMapper.insertSelective(changeApply) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L835
- 表 xhy_change_apply ← operation=changeApplyMapper.updateByPrimaryKeySelective(updateApply) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L294
- 表 xhy_process ← operation=processMapper.insertSelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45
- 表 xhy_process_log ← operation=processLogMapper.insertSelective(processLog) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40
- 表 xhy_process ← operation=processMapper.updateByPrimaryKeySelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75；branch=L73 if (expectedNodeId == null)
- 表 xhy_process ← operation=processMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93；branch=L64 if (result.isWait())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 9 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxChangeApplyController sig=changeCompanyName(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.String,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxChangeApplyController.java#L44-L55 incomingBranch=None
```java
  44:     @PostMapping("/changeCompanyName")
  45:     @Operation(summary = "单位名称变更申请", parameters = {
  46:             @Parameter(name = "newCompanyName", description = "要变更的单位名称"),
  47:             @Parameter(name = "memberId", description = "会员id"),
  48:             @Parameter(name = "attachUrl", description = "申请证明材料")
  49:     })
  50:     @Idempotent
  51:     public Object changeCompanyName(@RequestParam Integer shId, @RequestParam Long memberId, @RequestParam String newCompanyName,
  52:                             String attachUrl, @RequestUser Long applyUserId) {
  53:         changeApplyService.applyChangeCompanyName(shId, memberId, newCompanyName, applyUserId, attachUrl);
  54:         return ResponseUtil.ok();
  55:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ChangeApplyServiceImpl sig=applyChangeCompanyName(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L420-L439 incomingBranch=None
```java
 420:     @Override
 421:     @Transactional(rollbackFor = Exception.class)
 422:     public void applyChangeCompanyName(Integer shId, Long memberId, String newCompanyName, Long applyUserId, String attachUrl) {
 423:         //校验单位会员是否具备申请条件
 424:         checkCompanyMemberApply(shId, memberId, applyUserId);
 425: 
 426:         XhyCompany company = MemberCompanyService.getCompanyByMemberId(memberId);
 427:         if(company == null){
 428:             throw new ValidateException("单位会员不存在！");
 429:         }
 430: 
 431:         Map<String, String> afterInfo = new HashMap<>();
 432:         afterInfo.put(CHANGE_COMPANY_NAME, newCompanyName);
 433: 
 434:         //创建申请记录
 435:         XhyChangeApply changeApply = addChangeApply(shId, applyUserId, COMPANY_NAME.getType(), null, JSONUtil.toJsonStr(afterInfo), memberId, attachUrl);
 436: 
 437:         //发起流程
 438:         pushProcess(shId, changeApply.getId(), applyUserId);
 439:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ChangeApplyServiceImpl sig=checkCompanyMemberApply(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L237-L262 incomingBranch=None
```java
 237:     /**
 238:      * 校验单位会员是否具备申请条件
 239:      */
 240:     private void checkCompanyMemberApply(Integer shId, Long memberId, Long applyUserId) {
 241:         if(memberId == 0){
 242:             throw new ValidateException("请先加入会员");
 243:         }
 244: 
 245:         //判断申请人是否是当前单位会员的负责人或者联系人
 246:         XhyMember member = memberService.getMemberById(memberId);
 247:         if(member == null){
 248:             throw new ValidateException("未找到会员信息");
 249:         }
 250:         if (!Objects.equals(member.getUserId(), applyUserId)) {
 251:             XhyMemberUser contactUser = memberUserService.getMemberUserByUserIdAndMemberId(memberId, applyUserId);
 252:             if (contactUser == null) {
 253:                 throw new ValidateException("只有该单位的负责人或者联系人才能申请！");
 254:             }
 255:         }
 256: 
 257:         //校验当前会员是否已经申请
 258:         XhyChangeApply changeApply = findByMemberId(shId, memberId, 0, DELEGATE_PERSON.getType());
 259:         if(changeApply != null){
 260:             throw new ValidateException("已存在变更申请,请不要重复提交");
 261:         }
 262:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.MemberCompanyServiceImpl sig=getCompanyByMemberId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L158-L161 incomingBranch=None
```java
 158:     @Override
 159:     public XhyCompany getCompanyByMemberId(Long memberId) {
 160:         return memberCompanyQueryService.getCompanyByMemberId(memberId);
 161:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ChangeApplyServiceImpl sig=addChangeApply(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L821-L837 incomingBranch=None
```java
 821:     /**
 822:      * 创建变更记录
 823:      */
 824:     public XhyChangeApply addChangeApply(Integer shId, Long applyUserId, Integer changeType, String beforeInfo, String afterInfo, Long memberId, String attachUrl){
 825:         XhyChangeApply changeApply = new XhyChangeApply();
 826:         changeApply.setShId(shId);
 827:         changeApply.setMemberId(memberId);
 828:         changeApply.setAttachUrl(attachUrl);
 829:         changeApply.setApplyUserId(applyUserId);
 830:         changeApply.setChangeType(changeType);
 831:         changeApply.setAfterInfo(afterInfo);
 832:         changeApply.setBeforeInfo(beforeInfo);
 833:         changeApply.setCreateTime(new Date());
 834:         changeApply.setUpdateTime(new Date());
 835:         changeApplyMapper.insertSelective(changeApply);
 836:         return changeApply;
 837:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ChangeApplyServiceImpl sig=pushProcess(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L264-L269 incomingBranch=None
```java
 264:     /**
 265:      * 发起会员变更申请流程（使用 memberChangeApply 流程模板）
 266:      */
 267:     private void pushProcess(Integer shId, Integer applyId, Long applyUserId){
 268:         pushProcess(shId, applyId, applyUserId, false);
 269:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberServiceImpl sig=getMemberById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L914-L917 incomingBranch=None
```java
 914:     @Override
 915:     public XhyMember getMemberById(Long memberId) {
 916:         return memberQueryService.getMemberById(memberId);
 917:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getMemberUserByUserIdAndMemberId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L601-L609 incomingBranch=L250 if (!Objects.equals(member.getUserId(),applyUserId))
```java
 601:     @Override
 602:     public XhyMemberUser getMemberUserByUserIdAndMemberId(Long memberId, Long userId) {
 603:         ZPExample example = new ZPExample(XhyMemberUser.class);
 604:         example.or()
 605:                 .andEqualTo("memberId", memberId)
 606:                 .andEqualTo("userId", userId)
 607:                 .andEqualTo("deleted", false);
 608:         return memberUserMapper.selectByExampleLimitOne(example);
 609:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.ChangeApplyServiceImpl sig=findByMemberId(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L297-L303 incomingBranch=None
```java
 297:     public XhyChangeApply findByMemberId(Integer shId, Long memberId, Integer auditStatus, Integer changeType){
 298:         ZPExample example = new ZPExample(XhyChangeApply.class);
 299:         example.and().andEqualTo("shId", shId).andEqualTo("memberId", memberId)
 300:                 .andEqualTo("changeType", changeType).andEqualTo("auditStatus", auditStatus)
 301:         .andEqualTo("deleted", false);
 302:         return changeApplyMapper.selectByExampleLimitOne(example);
 303:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=getCompanyByMemberId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L473-L480 incomingBranch=None
```java
 473:     @Override
 474:     public XhyCompany getCompanyByMemberId(Long memberId) {
 475:         List<XhyMember> members = memberQueryService.getByIds(Collections.singletonList(memberId));
 476:         if (CollUtil.isEmpty(members) || members.get(0).getCompanyId() == null) {
 477:             return null;
 478:         }
 479:         return findById(members.get(0).getCompanyId(), false);
 480:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.ChangeApplyServiceImpl sig=pushProcess(java.lang.Integer,java.lang.Integer,java.lang.Long,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChangeApplyServiceImpl.java#L271-L295 incomingBranch=None
```java
 271:     /**
 272:      * 发起会员变更申请流程
 273:      * @param isJobChange true=会员等级变更，使用 memberJobChangeApply；false=其他变更类型，使用 memberChangeApply
 274:      */
 275:     private void pushProcess(Integer shId, Integer applyId, Long applyUserId, boolean isJobChange){
 276:         //获取会员变更相关流程模板配置
 277:         XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(shId);
 278:         Integer templateId = null;
 279:         if (processConfig != null) {
 280:             templateId = isJobChange ? processConfig.getMemberJobChangeApply() : processConfig.getMemberChangeApply();
 281:         }
 282:         String errMsg = isJobChange ? "秘书处未设置会员等级变更申请审核流程，无法进行提交！"
 283:                 : "秘书处未设置会员变更申请流程，无法进行提交！";
 284:         AssertUtils.error(templateId == null || templateId == 0, errMsg);
 285:         //启动流程
 286:         XhyProcess process = applicationService.start(StartProcessRequest.builder()
 287:                 .shId(shId).subjectId(Long.valueOf(applyId))
 288:                 .processType(ProcessTypeEnum.MEMBER_CHANGE_APPLY.getType())
 289:                 .processTemplateId(templateId).applyUserId(applyUserId).build());
 290:         //更新流程id到申请表
 291:         XhyChangeApply updateApply = new XhyChangeApply();
 292:         updateApply.setId(applyId);
 293:         updateApply.setProcessId(process.getId());
 294:         changeApplyMapper.updateByPrimaryKeySelective(updateApply);
 295:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58 incomingBranch=None
```java
  49:     @Override
  50:     public List<XhyMember> getByIds(List<Long> memberIds) {
  51:         // 超大 IN 列表会超出 range_optimizer_max_mem_size 退化成全表扫，用 BatchExecutor 分批查后合并；
  52:         // 内部自动去重、超阈值(WARN)告警定位传入超大列表的调用方；实测 2000/批 走主键 range 依旧很快，故局部放宽（不动全局 DEFAULT_BATCH_SIZE）
  53:         return BatchExecutor.batch(log, memberIds, 2000, batch -> {
  54:             ZPExample example = new ZPExample(XhyMember.class);
  55:             example.or().andIn("id", batch).andEqualTo("deleted", 0);
  56:             return memberMapper.selectByExample(example);
  57:         });
  58:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L71-L88 incomingBranch=None
```java
  71:     @Override
  72:     public XhyCompany findById(Long companyId, boolean withContent) {
  73:         if (companyId == null || companyId == 0) {
  74:             return null;
  75:         }
  76:         XhyCompany company = companyMapper.selectByPrimaryKey(companyId);
  77:         if (company == null || !withContent) {
  78:             return company;
  79:         }
  80:         ZpCompanyContent companyContent = companyContentMapper.selectByPrimaryKey(companyId);
  81:         if (companyContent != null) {
  82:             BeanUtils.copyProperties(companyContent, company);
  83:         }
  84:         Float avg = companyMapper.getAverage(companyId);
  85:         company.setAverage(Math.round(avg * 10) / 10f);
  86:         companyPoolFormSupport.enrichCompanyDetail(company);
  87:         return company;
  88:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getProcessConfig(java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042 incomingBranch=None
```java
1039:     @Override
1040:     public XhyGlobalProcessConfig getProcessConfig(Integer shId) {
1041:         return processConfigMapper.selectByPrimaryKey(shId);
1042:     }
```

### [15] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=start(com.shy.common.process.dto.StartProcessRequest) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L383-L417 incomingBranch=None
```java
 383:     /**
 384:      * Pipeline 流程启动。
 385:      */
 386:     @Transactional(rollbackFor = Exception.class)
 387:     public XhyProcess start(StartProcessRequest request) {
 388:         StartPreparation prepared = prepareStart(request);
 389:         XhyProcess process = prepared.getProcess();
 390:         XhyProcessNode startNode = prepared.getStartNode();
 391:         Long applyUserId = request.getApplyUserId();
 392:         Long auditCompany = request.getAuditCompany();
 393: 
 394:         processInstanceSupport.addProcess(process);
 395: 
 396:         // 启动日志
 397:         genProcessLog(process, process.getId(), applyUserId, 1, "",
 398:                 startNode, null);
 399: 
 400:         ProcessAuditDto auditDto = ProcessAuditDto.builder()
 401:                 .auditStatus(1)
 402:                 .auditRemark("")
 403:                 .userId(applyUserId)
 404:                 .auditCompany(auditCompany)
 405:                 .build();
 406: 
 407:         ProcessContext ctx = ProcessContext.builder()
 408:                 .process(process)
 409:                 .currentNode(startNode)
 410:                 .phase(Phase.AUDIT)
 411:                 .auditDto(auditDto)
 412:                 .build();
 413: 
 414:         pipelineEngine.execute(ctx);
 415: 
 416:         return process;
 417:     }
```

### [16] role=component depth=5 class=com.shy.db.service.support.CompanyPoolFormSupport sig=enrichCompanyDetail(com.shy.db.entity.XhyCompany) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L57-L67 incomingBranch=None
```java
  57:     public void enrichCompanyDetail(XhyCompany company) {
  58:         if (company == null) {
  59:             return;
  60:         }
  61:         List<ZpMemberIndustry> industryList = userIndustryService.getMapByShIdAndCompany(company.getShId(), company.getId());
  62:         if (industryList != null && !industryList.isEmpty()) {
  63:             List<Integer> industryIds = industryList.stream().map(ZpMemberIndustry::getIndustryId)
  64:                     .filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
  65:             company.setIndustryIds(industryIds);
  66:         }
  67:     }
```

### [17] role=service depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService sig=prepareStart(com.shy.common.process.dto.StartProcessRequest) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L614-L632 incomingBranch=None
```java
 614:     private StartPreparation prepareStart(StartProcessRequest request) {
 615:         ProcessTypeEnum processTypeEnum = ProcessTypeEnum.getByType(request.getProcessType());
 616: 
 617:         Integer shId = request.getShId();
 618:         Integer processTemplateId = request.getProcessTemplateId();
 619:         XhyProcessNode startNode = processTemplateService.findNodesByTemplateIdAndNodeType(
 620:                 shId, processTemplateId, ProcessNodeTypeEnum.START.getCode());
 621:         AssertUtils.error(startNode == null, "没有找到开始节点，请联系秘书处检查流程配置！");
 622: 
 623:         XhyProcess process = new XhyProcess();
 624:         process.setShId(shId);
 625:         process.setSubjectId(request.getSubjectId());
 626:         process.setParentSubjectId(request.getParentSubjectId());
 627:         process.setProcessType(processTypeEnum.getType());
 628:         process.setProcessTemplateId(processTemplateId);
 629:         process.setApplyUser(request.getApplyUserId());
 630:         process.setNodeId(startNode.getId());
 631:         return new StartPreparation(process, startNode);
 632:     }
```

### [18] role=other depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService.StartPreparation sig=getProcess() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L670-L672 incomingBranch=None
```java
 670:         private XhyProcess getProcess() {
 671:             return process;
 672:         }
```

### [19] role=other depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService.StartPreparation sig=getStartNode() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L674-L676 incomingBranch=None
```java
 674:         private XhyProcessNode getStartNode() {
 675:             return startNode;
 676:         }
```

### [20] role=component depth=5 class=com.shy.db.service.support.ProcessInstanceSupport sig=addProcess(com.shy.db.entity.XhyProcess) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L36-L46 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService sig=genProcessLog(com.shy.db.entity.XhyProcess,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String,com.shy.db.entity.XhyProcessNode,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L346-L363 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=5 class=com.shy.db.process.pipeline.ProcessPipelineEngine sig=execute(com.shy.db.process.pipeline.ProcessContext) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44-L95 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=6 class=com.shy.db.service.impl.UserIndustryServiceImpl sig=getMapByShIdAndCompany(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L125-L130 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findNodesByTemplateIdAndNodeType(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1413-L1419 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
