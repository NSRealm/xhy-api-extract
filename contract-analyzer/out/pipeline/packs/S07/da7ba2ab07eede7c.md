# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::da7ba2ab07eede7c`
- routeId: `da7ba2ab07eede7c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/document/save`
- resolvedPath: `/admin/document/save`
- controller: `AdminDocumentController`
- handlerSignature: `com.shy.admin.controller.AdminDocumentController#save(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.dto.DocumentSaveDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminDocumentController.java`
- handlerSummary: 保存发文（草稿/驳回重填暂存）
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |
| dto | body | com.shy.db.dto.DocumentSaveDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（21 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L158`、`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L159`、`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L160`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L158`、`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L159`、`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L160`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_admin_user_role, xhy_member_offer, xhy_official_document, xhy_official_document_template, xhy_process, xhy_process_log, xhy_process_node, xhy_user, zp_chamber_branch
- tablesWritten: xhy_official_document

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_official_document | operation=documentMapper.insertSelective(record) | branch=L175 if (dto.getId() == null || dto.getId() <= 0) | callSite=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L629 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_official_document | operation=documentMapper.updateByExampleSelective(update,example) | callSite=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L674 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_official_document_template | operation=templateMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L553 | via=SelectOneByExampleMapper.selectOneByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_official_document | operation=documentMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L528 | via=SelectOneByExampleMapper.selectOneByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findNodeLogs(shId,Collections.singletonList(processId)) | branch=L646 if (resubmit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #6 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processLogMapper.findNodeLogs(shId,Collections.singletonList(processId)) | branch=L646 if (resubmit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #7 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findNodeLogs(shId,Collections.singletonList(processId)) | branch=L646 if (resubmit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #8 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByPrimaryKey(processId) | branch=L646 if (resubmit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByPrimaryKey(nodeId) | branch=L646 if (resubmit) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(roleExample) | branch=L194 if (!userIds.isEmpty()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(branchExample) | branch=L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=xhyMemberOfferMapper.selectByExample(example) | branch=L160 if (isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | branch=L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(id) | branch=L209 else !(isCouncilOffer(operateUserType)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto == null,"参数错误") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L158
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.isBlank(dto.getTitle()),"标题不能为空") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L159
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.length(dto.getTitle()) > MAX_TITLE_LENGTH,"公文标题不能超过200字") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L160
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.length(StringUtils.defaultString(dto.getSignOrg())) > MAX_SIGN_ORG_LENGTH,"落款机关不能超过100字") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L161
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(docNo.length() > MAX_DOC_NO_LENGTH,"发文字号过长") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L166
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(docNo.contains(DEL_TOMBSTONE_FLAG),"发文字号不能包含 #del") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L167
- #7 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("该发文字号已存在，请修改") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L183
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(StringUtils.isBlank(contentUrl),"正文不能为空") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L41
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!path.contains(expected) || !path.toLowerCase(Locale.ROOT).endsWith(".txt"),"正文地址非法") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L44
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(split.length > MAX_ATTACHMENT_COUNT,"附件不能超过 " + MAX_ATTACHMENT_COUNT + " 个") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L59
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!path.contains(expected),"附件地址非法") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L67
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(urls.size() > MAX_ATTACHMENT_COUNT,"附件不能超过 " + MAX_ATTACHMENT_COUNT + " 个") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L70
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(joined.length() > MAX_ATTACHMENT_URL_LENGTH,"附件过多，请减少后再保存") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L73
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(loadTemplate(shId,templateId) == null,"模板不存在") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L840
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(document.getApplyUser(),userId),"只能编辑自己拟的公文") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L642
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!draft && !resubmit,"公文状态已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L645
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L646 if (resubmit) | snippet=AssertUtils.error(processUserBo == null || !"start".equals(processUserBo.getNodeType()),"当前流程不在开始节点，暂不能修改") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L649
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L646 if (resubmit) | snippet=AssertUtils.error(!Objects.equals(document.getDocNo(),docNo),"发文字号提交后不可修改") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L651
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(rows == 0,"公文状态已变更，请刷新后重试") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L675
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(url),errorMessage) | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L99
- #21 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException(errorMessage) | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L104
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(id == null,"公文不存在") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L523
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(document == null || draftOfOthers,"公文不存在") | ev=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L533

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.DocumentServiceImpl | method=saveDocument(java.lang.Integer,java.lang.Long,com.shy.db.dto.DocumentSaveDto) | evidence=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L156

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=50 | reason=LLM 源码切片仅保留前 24/50 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_official_document ← operation=documentMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L629；branch=L175 if (dto.getId() == null || dto.getId() <= 0)
- 表 xhy_official_document ← operation=documentMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L674

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 12 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminDocumentController sig=save(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.dto.DocumentSaveDto) file=xhy-api/src/main/java/com/shy/admin/controller/AdminDocumentController.java#L72-L81 incomingBranch=None
```java
  72:     @PostMapping("/save")
  73:     @Operation(summary = "保存发文（草稿/驳回重填暂存）")
  74:     public Object save(@LoginInfo XhyPrincipal principal, @RequestBody DocumentSaveDto dto) {
  75:         Long id = documentService.saveDocument(principal.getShId(), principal.getUserId(), dto);
  76:         // 回传落库后的文号：前端要用归一化后的值刷新输入框（全角转半角会让原值对不上）
  77:         Map<String, Object> result = new HashMap<>(2);
  78:         result.put("id", id);
  79:         result.put("docNo", dto.getDocNo());
  80:         return ResponseUtil.ok(result);
  81:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.DocumentServiceImpl sig=saveDocument(java.lang.Integer,java.lang.Long,com.shy.db.dto.DocumentSaveDto) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L155-L185 incomingBranch=None
```java
 155:     @Override
 156:     @Transactional(rollbackFor = Exception.class)
 157:     public Long saveDocument(Integer shId, Long userId, DocumentSaveDto dto) {
 158:         AssertUtils.error(dto == null, "参数错误");
 159:         AssertUtils.error(StringUtils.isBlank(dto.getTitle()), "标题不能为空");
 160:         AssertUtils.error(StringUtils.length(dto.getTitle()) > MAX_TITLE_LENGTH, "公文标题不能超过200字");
 161:         AssertUtils.error(StringUtils.length(StringUtils.defaultString(dto.getSignOrg())) > MAX_SIGN_ORG_LENGTH,
 162:                 "落款机关不能超过100字");
 163:         // 正文连草稿都要求有：没有正文的公文没有意义，也不该占用文号
 164:         documentAttachmentSupport.assertContentUrl(shId, userId, dto.getContentUrl());
 165:         String docNo = normalizeDocNo(dto.getDocNo());
 166:         AssertUtils.error(docNo.length() > MAX_DOC_NO_LENGTH, "发文字号过长");
 167:         AssertUtils.error(docNo.contains(DEL_TOMBSTONE_FLAG), "发文字号不能包含 #del");
 168:         String attachmentUrls = documentAttachmentSupport.joinAttachmentUrls(shId, userId, dto.getAttachmentUrls());
 169:         Long templateId = resolveTemplateIdForSave(shId, dto.getTemplateId());
 170:         // 回填归一化后的文号：Controller 拿它回给前端刷新输入框，保证页面显示与库里一致
 171:         // （用户可能输入全角字母/全角空格，入库值已被归一化，回原串会让页面对不上库）
 172:         dto.setDocNo(docNo);
 173: 
 174:         try {
 175:             if (dto.getId() == null || dto.getId() <= 0) {
 176:                 return insertDocument(shId, userId, dto, docNo, attachmentUrls, templateId);
 177:             }
 178:             updateEditableDocument(shId, userId, dto, docNo, attachmentUrls, templateId);
 179:             return dto.getId();
 180:         } catch (DataIntegrityViolationException e) {
 181:             // 唯一键是文号的最后一道闸（没有计数器，不重号完全靠它），撞了让用户自己改号
 182:             log.warn("公文文号重复 shId={} docNo={}", shId, docNo);
 183:             throw new BizException("该发文字号已存在，请修改");
 184:         }
 185:     }
```

### [3] role=component depth=2 class=com.shy.db.service.support.DocumentAttachmentSupport sig=assertContentUrl(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L36-L46 incomingBranch=None
```java
  36:     /**
  37:      * 校验正文地址：可信域名 + 本协会本用户 fullInput 目录 + .txt 结尾。
  38:      * 正文存的是富文本原文（含 {{变量}}），所以只能是 .txt。
  39:      */
  40:     public void assertContentUrl(Integer shId, Long userId, String contentUrl) {
  41:         AssertUtils.error(StringUtils.isBlank(contentUrl), "正文不能为空");
  42:         String path = trustedPath(contentUrl, "正文地址非法");
  43:         String expected = "/shy/" + shId + "/" + CONTENT_TYPE_NAME + "/" + userId + "/";
  44:         AssertUtils.error(!path.contains(expected) || !path.toLowerCase(Locale.ROOT).endsWith(".txt"),
  45:                 "正文地址非法");
  46:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.DocumentServiceImpl sig=normalizeDocNo(java.lang.String) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L816-L833 incomingBranch=None
```java
 816:     /** 文号归一化：trim（含全角空格）+ 全角字母数字转半角，否则唯一键拦不住"看起来一样"的号 */
 817:     private String normalizeDocNo(String docNo) {
 818:         String value = StringUtils.defaultString(docNo);
 819:         StringBuilder sb = new StringBuilder(value.length());
 820:         for (int i = 0; i < value.length(); i++) {
 821:             char c = value.charAt(i);
 822:             if (c == SPACE_FULL_WIDTH) {
 823:                 continue;
 824:             }
 825:             // 全角 ! ~ 区间整体左移 0xFEE0 即对应半角字符
 826:             if (c >= FULL_WIDTH_START && c <= FULL_WIDTH_END) {
 827:                 sb.append((char) (c - 0xFEE0));
 828:             } else {
 829:                 sb.append(c);
 830:             }
 831:         }
 832:         return sb.toString().trim();
 833:     }
```

### [5] role=component depth=2 class=com.shy.db.service.support.DocumentAttachmentSupport sig=joinAttachmentUrls(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L48-L75 incomingBranch=None
```java
  48:     /**
  49:      * 校验附件地址并返回可入库的「逗号拼接」整串。
  50:      * <p>
  51:      * 入参与主表同形状（前端 join(',') 后直接传），省掉前后端两套形状；
  52:      * 长度与个数都先校验，避免最后一条 SQL 才因列宽报错（那样的提示用户看不懂）。
  53:      */
  54:     public String joinAttachmentUrls(Integer shId, Long userId, String attachmentUrls) {
  55:         if (StringUtils.isBlank(attachmentUrls)) {
  56:             return "";
  57:         }
  58:         String[] split = attachmentUrls.split(",");
  59:         AssertUtils.error(split.length > MAX_ATTACHMENT_COUNT, "附件不能超过 " + MAX_ATTACHMENT_COUNT + " 个");
  60:         List<String> urls = new ArrayList<>(split.length);
  61:         for (String attachmentUrl : split) {
  62:             if (StringUtils.isBlank(attachmentUrl)) {
  63:                 continue;
  64:             }
  65:             String path = trustedPath(attachmentUrl, "附件地址非法");
  66:             String expected = "/shy/" + shId + "/" + ATTACHMENT_TYPE_NAME + "/" + userId + "/";
  67:             AssertUtils.error(!path.contains(expected), "附件地址非法");
  68:             urls.add(attachmentUrl.trim());
  69:         }
  70:         AssertUtils.error(urls.size() > MAX_ATTACHMENT_COUNT,
  71:                 "附件不能超过 " + MAX_ATTACHMENT_COUNT + " 个");
  72:         String joined = String.join(",", urls);
  73:         AssertUtils.error(joined.length() > MAX_ATTACHMENT_URL_LENGTH, "附件过多，请减少后再保存");
  74:         return joined;
  75:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.DocumentServiceImpl sig=resolveTemplateIdForSave(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L835-L842 incomingBranch=None
```java
 835:     /** 保存时的模板校验：选填，传了必须属本协会且未删 */
 836:     private Long resolveTemplateIdForSave(Integer shId, Long templateId) {
 837:         if (templateId == null || templateId <= 0) {
 838:             return null;
 839:         }
 840:         AssertUtils.error(loadTemplate(shId, templateId) == null, "模板不存在");
 841:         return templateId;
 842:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.DocumentServiceImpl sig=insertDocument(java.lang.Integer,java.lang.Long,com.shy.db.dto.DocumentSaveDto,java.lang.String,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L608-L631 incomingBranch=L175 if (dto.getId() == null || dto.getId() <= 0)
```java
 608:     private Long insertDocument(Integer shId, Long userId, DocumentSaveDto dto, String docNo,
 609:                                String attachmentUrls, Long templateId) {
 610:         XhyOfficialDocument record = new XhyOfficialDocument();
 611:         record.setShId(shId);
 612:         record.setApplyUser(userId);
 613:         record.setStatus(XhyOfficialDocument.STATUS_DRAFT);
 614:         record.setProcessId(0L);
 615:         record.setDocNo(docNo);
 616:         record.setTitle(dto.getTitle().trim());
 617:         record.setContentUrl(dto.getContentUrl().trim());
 618:         record.setSignOrg(StringUtils.trimToEmpty(dto.getSignOrg()));
 619:         record.setSignDate(dto.getSignDate());
 620:         record.setTemplateId(templateId == null ? 0L : templateId);
 621:         record.setAttachmentUrls(attachmentUrls == null ? "" : attachmentUrls);
 622:         record.setPdfUrl("");
 623:         record.setSealPdfUrl("");
 624:         record.setAsignContractNo("");
 625:         record.setSealFailReason("");
 626:         record.setCreateTime(new Date());
 627:         record.setUpdateTime(new Date());
 628:         record.setDeleted(false);
 629:         documentMapper.insertSelective(record);
 630:         return record.getId();
 631:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.DocumentServiceImpl sig=updateEditableDocument(java.lang.Integer,java.lang.Long,com.shy.db.dto.DocumentSaveDto,java.lang.String,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L633-L676 incomingBranch=None
```java
 633:     /**
 634:      * 编辑发文（草稿改稿 / 驳回重填改稿共用）。
 635:      * <p>
 636:      * 两支的差别只有一处：**草稿可以改发文字号**（口径 3：草稿阶段整条可人工编辑、提交后锁定），
 637:      * 驳回重填时文号已随流程提交锁定，改了会与已发号段冲突，所以必须拦。
 638:      */
 639:     private void updateEditableDocument(Integer shId, Long userId, DocumentSaveDto dto, String docNo,
 640:                                         String attachmentUrls, Long templateId) {
 641:         XhyOfficialDocument document = loadDocumentRow(shId, userId, dto.getId());
 642:         AssertUtils.error(!Objects.equals(document.getApplyUser(), userId), "只能编辑自己拟的公文");
 643:         boolean draft = Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_DRAFT);
 644:         boolean resubmit = Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_ISSUING);
 645:         AssertUtils.error(!draft && !resubmit, "公文状态已变更，请刷新后重试");
 646:         if (resubmit) {
 647:             ProcessUserBo processUserBo = getProcessUser(shId, document.getProcessId());
 648:             // 与「重新提交」同一判据：当前节点是 start 才轮到拟稿人改稿
 649:             AssertUtils.error(processUserBo == null || !"start".equals(processUserBo.getNodeType()),
 650:                     "当前流程不在开始节点，暂不能修改");
 651:             AssertUtils.error(!Objects.equals(document.getDocNo(), docNo), "发文字号提交后不可修改");
 652:         }
 653: 
 654:         XhyOfficialDocument update = new XhyOfficialDocument();
 655:         update.setTitle(dto.getTitle().trim());
 656:         update.setContentUrl(dto.getContentUrl().trim());
 657:         update.setSignOrg(StringUtils.trimToEmpty(dto.getSignOrg()));
 658:         update.setSignDate(dto.getSignDate());
 659:         update.setAttachmentUrls(attachmentUrls == null ? "" : attachmentUrls);
 660:         if (draft) {
 661:             // 只有草稿才写文号；驳回重填已在上面拦掉不一致的情况，这里不再改
 662:             update.setDocNo(docNo);
 663:         }
 664:         if (templateId != null) {
 665:             update.setTemplateId(templateId);
 666:         }
 667:         update.setUpdateTime(new Date());
 668:         // 守卫带上读到的 status：并发提交把状态改了这里就 0 行，不会覆盖别人的提交
 669:         ZPExample example = new ZPExample(XhyOfficialDocument.class);
 670:         example.and().andEqualTo("id", document.getId())
 671:                 .andEqualTo("shId", shId)
 672:                 .andEqualTo("deleted", false)
 673:                 .andEqualTo("status", document.getStatus());
 674:         int rows = documentMapper.updateByExampleSelective(update, example);
 675:         AssertUtils.error(rows == 0, "公文状态已变更，请刷新后重试");
 676:     }
```

### [9] role=component depth=3 class=com.shy.db.service.support.DocumentAttachmentSupport sig=trustedPath(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L97-L106 incomingBranch=None
```java
  97:     /** 可信地址校验 + 取 path；两步失败都给同一句可读文案 */
  98:     private String trustedPath(String url, String errorMessage) {
  99:         AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(url), errorMessage);
 100:         try {
 101:             return StringUtils.defaultString(URI.create(url.trim()).getPath());
 102:         } catch (Exception e) {
 103:             // URL 非法与"不可信"对用户是同一件事，不区分
 104:             throw new BizException(errorMessage);
 105:         }
 106:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.DocumentServiceImpl sig=loadTemplate(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L545-L554 incomingBranch=None
```java
 545:     private XhyOfficialDocumentTemplate loadTemplate(Integer shId, Long templateId) {
 546:         if (templateId == null || templateId <= 0) {
 547:             return null;
 548:         }
 549:         ZPExample example = new ZPExample(XhyOfficialDocumentTemplate.class);
 550:         example.and().andEqualTo("id", templateId)
 551:                 .andEqualTo("shId", shId)
 552:                 .andEqualTo("deleted", false);
 553:         return templateMapper.selectOneByExample(example);
 554:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.DocumentServiceImpl sig=loadDocumentRow(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L521-L535 incomingBranch=None
```java
 521:     /** 取公文行（草稿守卫 + 租户 + 软删），供写操作做前置校验 */
 522:     private XhyOfficialDocument loadDocumentRow(Integer shId, Long userId, Long id) {
 523:         AssertUtils.error(id == null, "公文不存在");
 524:         ZPExample example = new ZPExample(XhyOfficialDocument.class);
 525:         example.and().andEqualTo("id", id)
 526:                 .andEqualTo("shId", shId)
 527:                 .andEqualTo("deleted", false);
 528:         XhyOfficialDocument document = documentMapper.selectOneByExample(example);
 529:         // 别人的草稿对任何人（含管理员）都当作不存在
 530:         boolean draftOfOthers = document != null
 531:                 && Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_DRAFT)
 532:                 && !Objects.equals(document.getApplyUser(), userId);
 533:         AssertUtils.error(document == null || draftOfOthers, "公文不存在");
 534:         return document;
 535:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.DocumentServiceImpl sig=getProcessUser(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L537-L543 incomingBranch=L646 if (resubmit)
```java
 537:     /** 取当前环节（processId=0 的草稿/已撤回返回 null，调用方必须空判） */
 538:     private ProcessUserBo getProcessUser(Integer shId, Long processId) {
 539:         if (processId == null || processId <= 0) {
 540:             return null;
 541:         }
 542:         return processApplicationService.getCurOperateUserInfo(shId, processId);
 543:     }
```

### [13] role=other depth=4 class=com.shy.common.util.XhyStorageUrlUtils sig=isTrustedStorageUrl(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/XhyStorageUrlUtils.java#L34-L50 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=getCurOperateUserInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L498-L500 incomingBranch=L646 if (resubmit)
```java
 498:     public ProcessUserBo getCurOperateUserInfo(Integer shId, Long processId) {
 499:         return processOperateUserService.getCurOperateUserInfo(shId, processId);
 500:     }
```

### [15] role=service depth=5 class=com.shy.db.service.impl.ProcessOperateUserServiceImpl sig=getCurOperateUserInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L42-L102 incomingBranch=L646 if (resubmit)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=component depth=6 class=com.shy.db.service.support.ProcessInstanceSupport sig=findProcessById(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53 incomingBranch=L646 if (resubmit)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=6 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getNodeById(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L832-L835 incomingBranch=L646 if (resubmit)
```java
 832:     @Override
 833:     public XhyProcessNode getNodeById(Long nodeId) {
 834:         return processNodeMapper.selectByPrimaryKey(nodeId);
 835:     }
```

### [18] role=service depth=6 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=transNode(com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1411 incomingBranch=L69 if (curNode.getPassId() != null && curNode.getPassId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=component depth=6 class=com.shy.db.process.operator.OperateUserResolverRegistry sig=resolve(com.shy.db.process.operator.OperateUserContext) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L43-L54 incomingBranch=L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=6 class=com.shy.db.service.impl.ProcessOperateUserServiceImpl sig=buildOperateUserContext(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L208-L223 incomingBranch=L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=component depth=7 class=com.shy.db.process.operator.OperateUserResolverRegistry sig=findResolver(com.shy.db.process.operator.OperateUserContext) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L134-L144 incomingBranch=L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=7 class=com.shy.db.process.operator.OperateUserResolved sig=empty() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolved.java#L27-L30 incomingBranch=L46 if (resolver == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=7 class=com.shy.db.process.operator.OperateUserResolverRegistry sig=safeUserIds(java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L156-L169 incomingBranch=L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=component depth=7 class=com.shy.db.process.operator.resolver.ApplyUserResolver sig=resolveUserIds(com.shy.db.process.operator.OperateUserContext) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/resolver/ApplyUserResolver.java#L33-L41 incomingBranch=L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
