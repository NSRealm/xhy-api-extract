# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e2efba90c604f2ba`
- routeId: `e2efba90c604f2ba`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/chamber_audit/import`
- resolvedPath: `/admin/chamber_audit/import`
- controller: `AdminChamberAuditController`
- handlerSignature: `com.shy.admin.controller.AdminChamberAuditController#importUser(java.lang.Integer,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java`
- handlerSummary: 导入入驻企业
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| branchId | queryOrForm | java.lang.Integer | True |  |  |
| filePath | queryOrForm | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（10 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L248`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L251`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L254`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L248`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L251`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L254`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_member, xhy_member_offer, xhy_tag_subject, zp_chamber, zp_chamber_branch, zp_job, zp_login, zp_member_committee, zp_member_industry
- tablesWritten: xhy_company, xhy_form_answer, xhy_member, zp_company_content, zp_login, zp_member_industry, zp_statistics_report_temporary

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L357 if (needChamberName) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L278 if (globalConfig != null && globalConfig.getIndependentBranch() != null && !globalConfig.getIndependentB...) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L450 if (!offers.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L450 if (!offers.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #6 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L504 if (!addOffers.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #7 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L528 if (!updateOffers.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #8 | kind=write | sqlOp=DML | table=xhy_member | operation=memberMapper.batchInsertSelectiveWithoutGeneratedKeys(addMembers) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L492 | via=dao-method-heuristic
- #9 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.batchUpdateSelective(companyList) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L146 | via=dao-method-heuristic
- #10 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.batchUpdateSelective(contentList) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L153 | via=dao-method-heuristic
- #11 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.batchInsertSelectiveWithoutGeneratedKeys(companyList) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L181 | via=dao-method-heuristic
- #12 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.batchInsertSelectiveWithoutGeneratedKeys(contentList) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L182 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L117 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_tag_subject | operation=subjectMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L282 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=zp_member_committee | operation=memberCommitteeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L244 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getJobMaxSortOrder(shId,branchId,jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L253 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1830-1832
- #17 | kind=write | sqlOp=DML | table=xhy_member | operation=memberMapper.batchUpdateSelective(toUpdate.subList(from,to)) | branch=L266 if (!toUpdate.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L270 | via=dao-method-heuristic
- #18 | kind=write | sqlOp=DML | table=zp_login | operation=loginMapper.batchUpdateSelective(loginList) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L288 | via=dao-method-heuristic
- #19 | kind=write | sqlOp=UPDATE | table=zp_statistics_report_temporary | operation=statisticsReportTemporaryMapper.updateCountByShIdAndCount(shId,type,count,day) | branch=L483 if (newMemberCount > 0) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L52 | xmlEvidence=xhy-biz/xhy-biz-chamber/src/main/resources/com/shy/db/dao/ZpStatisticsReportTemporaryMapper.xml#L19-22
- #20 | kind=write | sqlOp=DML | table=zp_statistics_report_temporary | operation=statisticsReportTemporaryMapper.insertSelective(record) | branch=L483 if (newMemberCount > 0) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L64 | via=InsertSelectiveMapper.insertSelective
- #21 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L450 if (!offers.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #22 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L528 if (!updateOffers.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L58 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(id) | branch=L252 if (branchType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #25 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample
- #26 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByPrimaryKey(member.getId()) | branch=L120 if (member.getId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L121 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #27 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L450 if (!offers.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #28 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) | branch=L71 if (!adds.isEmpty()) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72 | via=dao-method-heuristic
- #29 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294 | via=SelectByExampleMapper.selectByExample
- #30 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #31 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L243 if (cache != null) | snippet=new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L248
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L243 else !(cache != null) | snippet=new ValidateException("请重新上传excel文件！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L251
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L253 if (importData.isEmpty()) | snippet=new ValidateException("未识别到有效数据") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L254
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L257 if (importData.size() > MAX_IMPORT_ROWS) | snippet=new ValidateException("单次最多导入 {} 条会员数据，当前 {} 条，请拆分文件后导入",MAX_IMPORT_ROWS,importData.size()) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L258
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L378 if (priId == null) | snippet=new ValidateException("导入失败，第{}行为已有会员数据但未找到负责人信息",data.getRowIndex()) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L379
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("导入失败，新增会员未设置会员等级！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L447
- #7 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L815 if (data.getMember().getMemberId() == null && data.getMember().getJobId() == null) | snippet=new ValidateException("第{}行，会员主体不存在系统，请填写会员等级后导入！",data.getRowIndex()) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L816
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L245 if (job == null) | snippet=new ValidateException("职务信息有误！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L246
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L96 if (!jobList.isEmpty()) | snippet=AssertUtils.error(branchIds.size() != 1,"职务信息有误！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L98
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!matched,"会员等级与会员类型不匹配，请重新选择") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L146
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberDataImportServiceImpl | method=fileImport(java.lang.String,java.lang.Integer,java.lang.Integer) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L239
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.StatisticsReportTemporaryServiceImpl | method=addStatisticsReportTemporaryByShIdAndCount(java.lang.Integer,java.lang.Integer,java.lang.Integer) | evidence=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryServiceImpl.java#L42
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=batchUpdate(java.lang.Integer,java.util.List) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L131
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=batchInsert(java.lang.Integer,java.util.List) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L158
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=batchUpsertAnswer(java.util.List,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3582

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(filePath) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L241
- ev#2 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(filePath) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L486
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#10 owner=com.shy.common.util.RedisUtil | method=hIncr | snippet=redisUtil.hIncr(Constants.STATISTICS_REPORT + shId,String.valueOf(type),count) | branch=L47 if (DateUtil.isSameDay(date,new Date())) | evidence=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L48
- ev#11 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForHash | snippet=redisTemplate.opsForHash() | branch=L47 if (DateUtil.isSameDay(date,new Date())) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L372
- ev#12 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (DateUtil.isSameDay(date,new Date())) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L374
- ev#13 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (DateUtil.isSameDay(date,new Date())) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L374
- ev#14 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#15 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(Constants.MEMBER_COUNT + shId) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L174
- ev#16 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#17 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#18 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#19 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#20 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=96 | reason=LLM 源码切片仅保留前 24/96 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L504 if (!addOffers.isEmpty())
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L528 if (!updateOffers.isEmpty())
- 表 xhy_member ← operation=memberMapper.batchInsertSelectiveWithoutGeneratedKeys(addMembers) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L492
- 表 xhy_company ← operation=companyMapper.batchUpdateSelective(companyList) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L146
- 表 zp_company_content ← operation=companyContentMapper.batchUpdateSelective(contentList) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L153
- 表 xhy_company ← operation=companyMapper.batchInsertSelectiveWithoutGeneratedKeys(companyList) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L181
- 表 zp_company_content ← operation=companyContentMapper.batchInsertSelectiveWithoutGeneratedKeys(contentList) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L182
- 表 xhy_member ← operation=memberMapper.batchUpdateSelective(toUpdate.subList(from,to)) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L270；branch=L266 if (!toUpdate.isEmpty())
- 表 zp_login ← operation=loginMapper.batchUpdateSelective(loginList) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L288
- 表 zp_statistics_report_temporary ← operation=statisticsReportTemporaryMapper.updateCountByShIdAndCount(shId,type,count,day) callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L52；branch=L483 if (newMemberCount > 0)
- 表 zp_statistics_report_temporary ← operation=statisticsReportTemporaryMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/StatisticsReportTemporaryWriter.java#L64；branch=L483 if (newMemberCount > 0)
- 表 zp_member_industry ← operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72；branch=L71 if (!adds.isEmpty())
- 表 zp_member_industry ← operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 15 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminChamberAuditController sig=importUser(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L86-L92 incomingBranch=None
```java
  86:     @PostMapping("/import")
  87:     @Operation(summary="导入入驻企业")
  88:     public Object importUser(@RequestShId Integer shId, @RequestParam Integer branchId,
  89:                              @RequestParam String filePath) {
  90:         Map<String, Object> map = memberDataImportService.fileImport(filePath, shId, branchId);
  91:         return ResponseUtil.ok(map);
  92:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=fileImport(java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L238-L489 incomingBranch=None
```java
 238:     @Override
 239:     @Transactional(rollbackFor = Exception.class)
 240:     public Map<String, Object> fileImport(String filePath, Integer shId, Integer branchId) {
 241:         Object cache = redisUtil.get(filePath);
 242:         List<MemberFullInfoDto> importData;
 243:         if (cache != null) {
 244:             try {
 245:                 importData = JSON.parseArray(cache.toString(), MemberFullInfoDto.class);
 246:             } catch (JSONException e) {
 247:                 // 旧版缓存里可能残留 $ref 引用标记，读不回来时提示重新上传，而不是把底层解析异常抛给前端
 248:                 throw new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！");
 249:             }
 250:         } else {
 251:             throw new ValidateException("请重新上传excel文件！");
 252:         }
 253:         if (importData.isEmpty()) {
 254:             throw new ValidateException("未识别到有效数据");
 255:         }
 256:         // 防御性校验：绕过预览直接调导入接口（或旧缓存）时也要挡住超量数据，避免一次性拖垮写库
 257:         if (importData.size() > MAX_IMPORT_ROWS) {
 258:             throw new ValidateException("单次最多导入 {} 条会员数据，当前 {} 条，请拆分文件后导入", MAX_IMPORT_ROWS, importData.size());
 259:         }
 260:         Integer memberType = importData.get(0).getMember().getMemberType();
 261:         int newMemberCount = 0;
 262:         List<Integer> noJobRows = Lists.newArrayList();
 263: 
 264:         //批量处理对象集合
 265:         List<XhyMember> addMembers = Lists.newArrayList();
 266:         List<XhyMemberOffer> offers = Lists.newArrayList();
 267:         List<XhyMember> updateMembers = Lists.newArrayList();
 268:         List<XhyMemberUser> memberUsers = Lists.newArrayList();
 269:         List<CompanyFormDto> addCompany = Lists.newArrayList();
 270:         List<CompanyFormDto> updateCompany = Lists.newArrayList();
 271: 
 272:         //独立运营模式取分会自己的职务 非独立运营模式取总会的职务
 273:         List<TKJob> jobs;
 274:         XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
 275:         // bug 7912：代管模式（非独立运营）下会员主体唯一，识别只看 memberTag、不区分分支机构
 276:         // （代管商会按主体唯一管理，分支变更不应导致识别失败/重复新增）
 277:         boolean delegateMode = globalConfig != null && Boolean.FALSE.equals(globalConfig.getIndependentBranch());
 278:         if(globalConfig != null && globalConfig.getIndependentBranch() != null && !globalConfig.getIndependentBranch()){
 279:             jobs = jobsService.findByShId(shId, 0, 1);
 280:         }else{
 281:             jobs = jobsService.findByShId(shId, branchId, 1);
 282:         }
 283:         Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
 284:         //所有导入的用户
 285:         List<UserFormDto> allUsers = importData.stream().flatMap(e -> e.allUsers().stream()).collect(Collectors.toList());
 286:         //去重之后的手机号
 287:         List<String> mobiles = allUsers.stream().map(UserFormDto::getMobile).distinct()
 288:                 .filter(StringUtils::isNotBlank).collect(Collectors.toList());
 289:         //查找已有的手机号
 290:         Map<String, XhyUser> existMobileMap = userService.getByMobiles(shId, mobiles);
 291:         //手机号-> userId的映射，如果db没有这条手机号预设一个新的id
 292:         Map<String, Long> mobileIdMap = mobiles.stream().collect(Collectors.toMap(e -> e, e ->
 293:                 existMobileMap.containsKey(e) ? existMobileMap.get(e).getId() : SequenceUtils.getLongSequence()));
 294:         //设置userId
 295:         for (UserFormDto user : allUsers) {
 296:             if (StringUtils.isBlank(user.getMobile())) {
 297:                 user.setUserId(SequenceUtils.getLongSequence());
 298:             } else {
 299:                 user.setUserId(mobileIdMap.get(user.getMobile()));
 300:             }
 301:         }
 302:         List<String> companyName = importData.stream().map(e -> e.getCompany().getCompanyName()).collect(Collectors.toList());
 303:         // 单位名称去空去重：既是单位表反查的入参，也是单位会员的会员匹配键
 304:         List<String> companyNames = companyName.stream().filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
 305:         // 非单位会员导入时没有单位信息，不必查 xhy_company
 306:         Map<String, Long> existCompanyMap = memberType == MemberTypeEnum.COMPANY.getMemberType()
 307:                 ? companyService.getIdMapByCompanyNames(shId, companyName)
 308:                 : new HashMap<>(0);
 309: 
 310:         // 已有会员识别改为「键驱动」：只按本次文件里出现的唯一标识反查，不再按分支机构加载整个租户的会员
 311:         // （存量 30 万时原逻辑要 join 出 30 万行，导入 2000 行也会把系统拖死）。
 312:         // 文件是单一类型，所以只需一条语句：单位会员给单位名称、其它类型给手机号，与 memberTag 的定义一致；
 313:         // 查询不带 branch_id 过滤，结果只是超集——匹配键里含分支，多出来的行不会命中。
 314:         List<String> importTags = memberType == MemberTypeEnum.COMPANY.getMemberType() ? companyNames : mobiles;
 315:         List<SimpleMemberInfoDto> allMembers = memberService.getImportCandidates(shId, memberType, importTags).stream()
 316:                 .sorted(Comparator.comparing(SimpleMemberInfoDto::getMemberId))
 317:                 .collect(Collectors.toList());
 318: 
 319:         //已有的会员与负责人的映射
 320:         Map<Long, Long> existPmuMap = allMembers.stream()
 321:                 .collect(Collectors.toMap(SimpleMemberInfoDto::getMemberId, SimpleMemberInfoDto::getUserId, (a, b) -> a));
 322: 
 323:         // 已有会员的负责人集合：dealUser 用它判断用户是「已存在要更新」还是「新增」。
 324:         // 必须取本次被反查命中的会员负责人，不能再用租户全量会员的负责人——否则换负责人的会员会被当成新用户插入而撞主键。
 325:         Set<Long> existMemberUserIds = allMembers.stream().map(SimpleMemberInfoDto::getUserId)
 326:                 .filter(Objects::nonNull).collect(Collectors.toSet());
 327: 
 328:         //获取已有的会员与联络人的映射
 329:         List<Long> existMemberIds = allMembers.stream().map(SimpleMemberInfoDto::getMemberId).collect(Collectors.toList());
 330:         List<UserVo> concatUsers = new ArrayList<>();
 331:         if(CollUtil.isNotEmpty(existMemberIds)){
 332:             concatUsers = memberUserService.getConcatUsers(shId, existMemberIds);
 333:         }
 334: 
 335:         // 已有会员的唯一标识 branchId_tag -> memberId；代管模式下主体在总会唯一，键降级为 tag。
 336:         // 导入是文件级单一类型（预览处已把整份文件的 memberType 统一），所以只需一张表，不再按会员类型分层；
 337:         // tag 为空的会员不进表，避免空键把新会员误配成已有会员
 338:         Map<String, Long> existMemberTagMap = allMembers.stream()
 339:                 .filter(e -> StringUtils.isNotBlank(e.getMemberTag()))
 340:                 .collect(Collectors.toMap(
 341:                         e -> memberUniqueKey(delegateMode ? null : e.getBranchId(), e.getMemberTag()),
 342:                         SimpleMemberInfoDto::getMemberId, (a, b) -> a));
 343: 
 344:         //获取默认展现类型
 345:         XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
 346: 
 347:         for (MemberFullInfoDto data : importData) {
 348:             MemberFormDto memberFormDto = data.getMember();
 349:             data.setShId(shId);
 350: 
 351:             if (DateUtils.isToday(memberFormDto.getJoinTime())) {
 352:                 newMemberCount++;
 353:             }
 354: 
 355:             XhyMember member = new XhyMember();
 356:             CompanyFormDto company = data.getCompany();
 357:             UserFormDto user = data.getUser();
... (已截断，原范围 L238-L489)
```

### [3] role=other depth=2 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=None
```java
 134:     /**
 135:      * 普通缓存获取
 136:      *
 137:      * @param key 键
 138:      * @return 值
 139:      */
 140:     public Object get(String key) {
 141:         try {
 142:             return key == null ? null : redisTemplate.opsForValue().get(key);
 143:         } finally {
 144:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 145:         }
 146:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59 incomingBranch=None
```java
  56:     @Override
  57:     public XhyGlobalConfig getGlobalConfig(Integer shId) {
  58:         return globalConfigMapper.selectByPrimaryKey(shId);
  59:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=findByShId(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L268-L271 incomingBranch=L278 if (globalConfig != null && globalConfig.getIndependentBranch() != null && !globalConfig.getIndependentB...)
```java
 268:     @Override
 269:     public List<TKJob> findByShId(Integer shId, @Nullable Integer branchId, Integer type) {
 270:         return getByShId(shId, branchId, type, null, null);
 271:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getBranchMap(java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L351-L366 incomingBranch=None
```java
 351:     @Override
 352:     public Map<Integer, String> getBranchMap(Integer shId, boolean needChamberName) {
 353:         List<TkChamberBranch> chamberBranches = getChamberBranches(shId, null, null);
 354:         Map<Integer, String> map = chamberBranches
 355:                 .stream()
 356:                 .collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchName));
 357:         if (needChamberName) {
 358:             TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
 359:             String chamberName = StringUtils.isNotBlank(chamber.getShortName())
 360:                     ? chamber.getShortName() : chamber.getName();
 361:             map.put(0, chamberName);
 362:         } else {
 363:             map.put(0, "");
 364:         }
 365:         return map;
 366:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getByMobiles(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L133-L136 incomingBranch=None
```java
 133:     @Override
 134:     public Map<String, XhyUser> getByMobiles(Integer shId, List<String> mobiles) {
 135:         return userQueryService.getByMobiles(shId, mobiles);
 136:     }
```

### [8] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [9] role=service depth=2 class=com.shy.db.service.impl.CompanyServiceImpl sig=getIdMapByCompanyNames(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L103-L106 incomingBranch=None
```java
 103:     @Override
 104:     public Map<String, Long> getIdMapByCompanyNames(Integer shId, List<String> companyNameKeys) {
 105:         return companyQueryService.getIdMapByCompanyNames(shId, companyNameKeys);
 106:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.MemberServiceImpl sig=getImportCandidates(java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L277-L280 incomingBranch=None
```java
 277:     @Override
 278:     public List<SimpleMemberInfoDto> getImportCandidates(Integer shId, Integer memberType, List<String> tags) {
 279:         return memberQueryService.getImportCandidates(shId, memberType, tags);
 280:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getConcatUsers(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1097-L1105 incomingBranch=L331 if (CollUtil.isNotEmpty(existMemberIds))
```java
1097:     @Override
1098:     public List<UserVo> getConcatUsers(Integer shId, List<Long> memberIds) {
1099:         if (CollUtil.isEmpty(memberIds)) {
1100:             return new ArrayList<>(0);
1101:         }
1102:         // 会员 id 可能多达成千上万（导入/ES 同步），按批查询避免超长 IN 触发全表扫
1103:         return BatchExecutor.batch(log, memberIds, CallerStackUtil.DEFAULT_BATCH_SIZE,
1104:                 batch -> memberUserMapper.getConcatUsers(shId, batch));
1105:     }
```

### [12] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=memberUniqueKey(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L782-L790 incomingBranch=None
```java
 782:     /**
 783:      * 分支机构 + 唯一标识（手机号/单位名称）组成会员匹配键，避免跨分支机构误匹配
 784:      */
 785:     private String memberUniqueKey(Integer branchId, String memberTag) {
 786:         if (StringUtils.isBlank(memberTag)) {
 787:             return memberTag;
 788:         }
 789:         return (branchId != null ? branchId : 0) + "_" + memberTag;
 790:     }
```

### [13] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=dealMemberJob(com.shy.common.dto.bizForm.MemberFormDto,com.shy.db.entity.XhyMember,java.util.List,java.util.Map) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L601-L612 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=dealMemberIdForUserOrCompany(com.shy.common.dto.MemberFullInfoDto,java.util.Map,java.util.Map,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L792-L818 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=addMemberUser(java.util.List,java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L632-L642 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=dealOffers(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L491-L541 incomingBranch=L450 if (!offers.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=doInWriteBatches(java.util.List,java.util.function.Consumer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L769-L780 incomingBranch=None
```java
 769:     /**
 770:      * 分批执行导入写库动作：切分只为控制单条多语句 SQL 的体积，任何一批失败都直接抛出，
 771:      * 由外层 {@code @Transactional} 整份回滚——不改变导入「全有或全无」的语义。
 772:      */
 773:     private <T> void doInWriteBatches(List<T> list, Consumer<List<T>> action) {
 774:         if (CollUtil.isEmpty(list)) {
 775:             return;
 776:         }
 777:         for (List<T> part : Lists.partition(new ArrayList<>(list), IMPORT_WRITE_BATCH_SIZE)) {
 778:             action.accept(part);
 779:         }
 780:     }
```

### [18] role=service depth=2 class=com.shy.db.service.impl.MemberServiceImpl sig=batchInsert(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L282-L285 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=2 class=com.shy.db.service.impl.CompanyServiceImpl sig=batchUpdate(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L58-L61 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=2 class=com.shy.db.service.impl.CompanyServiceImpl sig=batchInsert(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L63-L66 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=dealUser(java.lang.Integer,java.util.Map,java.util.List,java.util.Collection) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L543-L571 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=dealMemberIndustry(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L735-L767 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=dealMemberTag(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L573-L598 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=2 class=com.shy.db.service.impl.MemberDataImportServiceImpl sig=dealMemberCommittees(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberDataImportServiceImpl.java#L644-L684 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
