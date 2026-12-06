# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bbd9ab278bbcd4d4`
- routeId: `bbd9ab278bbcd4d4`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/mms/specialFile/read`
- resolvedPath: `/mms/specialFile/read`
- controller: `MmsSpecialFileController`
- handlerSignature: `com.shy.mms.controller.MmsSpecialFileController#read(java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsSpecialFileController.java`
- handlerSummary: 
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| id | query | java.lang.Integer | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 426 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 6 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L294`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L95`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L97`
  - responses[6].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L294`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L95`、`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L97`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company_employee_permission, xhy_member, xhy_member_offer, xhy_member_user, xhy_tag, xhy_tag_subject, xhy_user, zp_article_interactive, zp_chamber_branch, zp_expert_info, zp_job, zp_online_classroom, zp_role, zp_special_file, zp_training_course
- tablesWritten: zp_article_interactive, zp_role

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_special_file | operation=specialFileMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L290 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_online_classroom | operation=onlineClassroomMapper.selectByPrimaryKey(record.getArticleId()) | branch=L90 else !(!isLessonInteractive(record.getType())) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L96 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=write | sqlOp=DML | table=zp_article_interactive | operation=articleInteractiveMapper.updateByPrimaryKeySelective(record) | branch=L129 if (exist != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L136 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=write | sqlOp=DML | table=zp_article_interactive | operation=articleInteractiveMapper.insertSelective(record) | branch=L129 else !(exist != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L139 | via=InsertSelectiveMapper.insertSelective
- #5 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.selectByPrimaryKey(record.getId()) | branch=L311 if (userId != null && userId > 0 && file.getFileUrl() != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L142 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_tag_subject | operation=subjectMapper.selectByExample(example) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L282 | via=SelectByExampleMapper.selectByExample
- #7 | kind=write | sqlOp=DML | table=zp_role | operation=roleMapper.batchInsertSelective(list) | branch=L36 if (roleList == null || roleList.isEmpty()) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43 | via=dao-method-heuristic
- #8 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.selectByExampleLimitOne(example) | branch=L120 if (record.getUserId() != null && record.getUserId() > 0) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L168 | via=dao-method-heuristic
- #9 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.selectByExampleLimitOne(example) | branch=L124 if (StrUtil.isNotBlank(record.getOpenId())) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L84 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_tag | operation=tagMapper.selectByExample(example) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L326 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=zp_role | operation=roleMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L213 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByExampleLimitOne(example) | branch=L102 if (record.getCourseId() != null && record.getCourseId() > 0) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.countByContentSourceId(shId,courseId) | branch=L111 if (record.getCourseId() == null) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L132 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L77-83
- #15 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_company_employee_permission | operation=companyEmployeePermissionMapper.selectByExampleLimitOne(example) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L49 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L49 if (CollUtil.isNotEmpty(user.getMemberInfos())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76 | via=dao-method-heuristic
- #19 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #20 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #21 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #23 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #24 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #25 | kind=read | sqlOp=SELECT | table=zp_role | operation=memberMapper.getRoleByMemberId(shId,memberId) | branch=L106 if (hasAuthority) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778
- #26 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #28 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L292 if (file == null || !Objects.equals(shId,file.getShId()) || !Boolean.FALSE.equals(file.getDeleted()) || ...) | snippet=new ValidateException("文件不存在或已失效！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L294
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L90 else !(!isLessonInteractive(record.getType())) | snippet=AssertUtils.error(record.getArticleId() == null,"课时不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L95
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L90 else !(!isLessonInteractive(record.getType())) | snippet=AssertUtils.error(lesson == null,"课时不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L97
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L102 if (record.getCourseId() != null && record.getCourseId() > 0) | snippet=AssertUtils.error(!Objects.equals(contentCourseId,lesson.getCourseId()),"课程与课时不匹配") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L105
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L130 if (exist.getHoursAdd() && record.getHoursAdd() != null && record.getHoursAdd()) | snippet=new ValidateException("请勿重复添加学时！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L131
- #6 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L102 if (record.getCourseId() != null && record.getCourseId() > 0) | snippet=AssertUtils.error(course == null,"未找到课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L102 if (record.getCourseId() != null && record.getCourseId() > 0) | snippet=AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SpecialFileServiceImpl | method=read(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L288

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(TrainingStudentChangedEvent.studyTime(interactive.getShId(),interactive.getUserId(),studyTime)) | branch=L311 if (userId != null && userId > 0 && file.getFileUrl() != null) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L345

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=54 | reason=LLM 源码切片仅保留前 24/54 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_article_interactive ← operation=articleInteractiveMapper.updateByPrimaryKeySelective(record) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L136；branch=L129 if (exist != null)
- 表 zp_article_interactive ← operation=articleInteractiveMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L139；branch=L129 else !(exist != null)
- 表 zp_role ← operation=roleMapper.batchInsertSelective(list) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43；branch=L36 if (roleList == null || roleList.isEmpty())

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 26 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsSpecialFileController sig=read(java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsSpecialFileController.java#L40-L44 incomingBranch=None
```java
  40:     @GetMapping("specialFile/read")
  41:     public Object read(@RequestParam Integer shId, @RequestParam Integer id, @LoginInfo XhyPrincipal principal) {
  42:         ZpSpecialFile file = specialFileService.read(shId, id, principal.getMemberId(), principal.getUserId());
  43:         return file.getFileUrl() == null ? ResponseUtil.noResource() : ResponseUtil.ok(file.getFileUrl());
  44:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=read(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L287-L321 incomingBranch=None
```java
 287:     @Override
 288:     @Transactional(rollbackFor = Exception.class)
 289:     public ZpSpecialFile read(Integer shId, Integer id, Long memberId, Long userId) {
 290:         ZpSpecialFile file = specialFileMapper.selectByPrimaryKey(id);
 291: 
 292:         if (file == null || !Objects.equals(shId, file.getShId())
 293:                 || !Boolean.FALSE.equals(file.getDeleted()) || !Boolean.TRUE.equals(file.getPublishStatus())) {
 294:             throw new ValidateException("文件不存在或已失效！");
 295:         }
 296: 
 297:         boolean canRead;
 298:         if (Objects.equals(file.getPermissionType(), ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) {
 299:             canRead = getReadableMemberTagIds(shId, userId).contains(file.getPermissionTagId());
 300:         } else if (file.getPermissionType() == null || file.getPermissionType() == ZpSpecialFile.PERMISSION_BY_ROLE) {
 301:             Integer roleCode = resourcePermissionSpi.getUserRoleCode(shId, userId, EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId());
 302:             canRead = file.getRoleCode() != null && roleCode <= file.getRoleCode();
 303:         } else {
 304:             canRead = false;
 305:         }
 306:         if (!canRead) {
 307:             file.setFileUrl(null);
 308:         }
 309:         setFilePermission(shId, Collections.singletonList(file));
 310: 
 311:         if (userId != null && userId > 0 && file.getFileUrl() != null) {
 312:             ZpArticleInteractive viewRecords = new ZpArticleInteractive();
 313:             viewRecords.setArticleId(Long.valueOf(id));
 314:             viewRecords.setUserId(userId);
 315:             viewRecords.setType(8);
 316:             viewRecords.setShId(shId);
 317:             articleInteractiveService.addInteractive(viewRecords);
 318:         }
 319: 
 320:         return file;
 321:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=getReadableMemberTagIds(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L113-L134 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
```java
 113:     private List<Integer> getReadableMemberTagIds(Integer shId, Long userId) {
 114:         if (userId == null || userId <= 0) {
 115:             return Collections.emptyList();
 116:         }
 117:         UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
 118:         if (user == null || !Boolean.FALSE.equals(user.getDeleted()) || !Objects.equals(shId, user.getShId())) {
 119:             return Collections.emptyList();
 120:         }
 121:         // 按登录人的全部会员关系授权；会费到期不影响标签权限。
 122:         List<Long> memberIds = user.getMemberInfos().stream()
 123:                 .filter(e -> Objects.equals(shId, e.getShId()) && Boolean.FALSE.equals(e.getDeleted()))
 124:                 .filter(e -> isMemberReader(e, userId))
 125:                 .map(MemberBo::getId).distinct().collect(Collectors.toList());
 126:         // 普通员工不在代表人、联络人会籍中，仅在员工权限配置允许时继承所属单位的标签。
 127:         memberIds.addAll(resourcePermissionSpi.getEmployeeTagMemberIds(shId, user.getCompanyId(),
 128:                 user.getAuthStatus(), EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId()));
 129:         List<Integer> tagIds = tagService.getTagIdsBySubjectIds(shId, memberIds, 1).values().stream()
 130:                 .flatMap(Collection::stream).distinct().collect(Collectors.toList());
 131:         return tagService.getTagByIds(tagIds).stream()
 132:                 .filter(e -> Objects.equals(shId, e.getShId()))
 133:                 .map(XhyTag::getId).collect(Collectors.toList());
 134:     }
```

### [4] role=component depth=2 class=com.shy.db.member.spi.ResourcePermissionSpiImpl sig=getUserRoleCode(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L56-L59 incomingBranch=L300 if (file.getPermissionType() == null || file.getPermissionType() == ZpSpecialFile.PERMISSION_BY_ROLE)
```java
  56:     @Override
  57:     public Integer getUserRoleCode(Integer shId, Long userId, Integer resourceId) {
  58:         return userPermissionService.getRoleCodeByResourceId(shId, userId, resourceId);
  59:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=setFilePermission(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L93-L111 incomingBranch=None
```java
  93:     private void setFilePermission(Integer shId, List<ZpSpecialFile> list) {
  94:         List<ZpRole> roleList = roleService.getList(shId);
  95:         Map<Integer, String> roleNameMap = roleList.stream().filter(e -> e.getRoleCode() < 4)
  96:                 .collect(Collectors.toMap(ZpRole::getRoleCode, ZpRole::getRoleName));
  97:         List<Integer> tagIds = list.stream()
  98:                 .filter(e -> Objects.equals(e.getPermissionType(), ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
  99:                 .map(ZpSpecialFile::getPermissionTagId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
 100:         Map<Integer, String> tagNameMap = tagService.getTagByIds(tagIds).stream()
 101:                 .filter(e -> Objects.equals(shId, e.getShId()))
 102:                 .collect(Collectors.toMap(XhyTag::getId, XhyTag::getTagName));
 103:         list.forEach(e -> {
 104:             // permission 是各端共用的展示名称，等级与标签都只返回名称本身，避免各端再裁剪前缀
 105:             if (Objects.equals(e.getPermissionType(), ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) {
 106:                 e.setPermission(tagNameMap.getOrDefault(e.getPermissionTagId(), "已删除"));
 107:             } else {
 108:                 e.setPermission(roleNameMap.getOrDefault(e.getRoleCode(), RoleLevelEnum.VISITOR.getDesc()));
 109:             }
 110:         });
 111:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=addInteractive(com.shy.db.entity.ZpArticleInteractive) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L87-L143 incomingBranch=L311 if (userId != null && userId > 0 && file.getFileUrl() != null)
```java
  87:     @Override
  88:     public void addInteractive(ZpArticleInteractive record) {
  89:         // 口径统一：只有课时观看（type=7）允许写课程维度，其它互动一律 course_id = NULL，避免判重时串到课时记录
  90:         if (!isLessonInteractive(record.getType())) {
  91:             record.setCourseId(null);
  92:         } else {
  93:             // 跨租户防护：课时观看记录的 shId 一律以课时所属协会为准，忽略请求体传入的 shId，
  94:             // 否则可以伪造 shId 把进度写到别的协会（/wx、/mms 两个入口最终都走这里）
  95:             AssertUtils.error(record.getArticleId() == null, "课时不存在");
  96:             ZpOnlineClassroom lesson = onlineClassroomMapper.selectByPrimaryKey(record.getArticleId());
  97:             AssertUtils.error(lesson == null, "课时不存在");
  98:             record.setShId(lesson.getShId());
  99:             // 客户端带的课程必须真的包含该课时：否则可以伪造「某课程已学」，也会把进度记到别的课程下。
 100:             // 只做内容归属校验（不校验报名），试看/未报名用户的播放进度仍要能记；报名与发学时由各自服务端校验。
 101:             // courseId = 0 表示独立视频/在线课堂课时，没有课程可校验，跳过
 102:             if (record.getCourseId() != null && record.getCourseId() > 0) {
 103:                 Long contentCourseId = courseContentSourceSpi.resolveContentCourseId(lesson.getShId(),
 104:                         record.getCourseId());
 105:                 AssertUtils.error(!Objects.equals(contentCourseId, lesson.getCourseId()), "课程与课时不匹配");
 106:             }
 107:             // 旧版小程序（发布到强制更新之间）上报进度不带 courseId：
 108:             // · 独立视频（课时 course_id = 0）：写 0，与回填口径一致；
 109:             // · 内容课程没有被任何课程引用：课时所属课程就是学员报名课程，可直接兜底，进度立刻可读；
 110:             // · 内容课程已被引用：无法判断学员在看源课程还是某门引用课程，宁可不写也不串进度（读侧按报名课程严格匹配）
 111:             if (record.getCourseId() == null) {
 112:                 Long lessonCourseId = lesson.getCourseId() == null ? 0L : lesson.getCourseId();
 113:                 if (lessonCourseId == 0L
 114:                         || courseContentSourceSpi.countReferences(lesson.getShId(), lessonCourseId) == 0) {
 115:                     record.setCourseId(lessonCourseId);
 116:                 }
 117:             }
 118:         }
 119:         ZpArticleInteractive exist;
 120:         if (record.getUserId() != null && record.getUserId() > 0) {
 121:             // 模型 2：课时观看按「课程 + 课时」判重，同一课时在引用课程里各能加一次学时
 122:             exist = getInteractiveByUserId(record.getShId(), record.getArticleId(), record.getUserId(),
 123:                     record.getType(), record.getCourseId());
 124:         } else if (StrUtil.isNotBlank(record.getOpenId())) {
 125:             exist = getInteractiveByOpenId(record.getShId(), record.getArticleId(), record.getOpenId(), record.getType());
 126:         } else {
 127:             exist = getInteractiveByUserId(record.getShId(), record.getArticleId(), 0L, record.getType(), record.getCourseId());
 128:         }
 129:         if (exist != null) {
 130:             if (exist.getHoursAdd() && record.getHoursAdd() != null && record.getHoursAdd()) {
 131:                 throw new ValidateException("请勿重复添加学时！");
 132:             }
 133:             record.setId(exist.getId());
 134:             record.setViews(exist.getViews() + 1);
 135:             record.setUpdateTime(new Date());
 136:             articleInteractiveMapper.updateByPrimaryKeySelective(record);
 137:         } else {
 138:             record.setId(SequenceUtils.getLongSequence());
 139:             articleInteractiveMapper.insertSelective(record);
 140:         }
 141:         // 事件只认库里的最终行：调用方入参可能缺 type，按主键回读后再发，避免把非观看互动误记为学习。
 142:         publishStudyTimeChanged(articleInteractiveMapper.selectByPrimaryKey(record.getId()));
 143:     }
```

### [7] role=service depth=3 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
```java
  66:     @Override
  67:     public UserBo getByIdWithMemberInfo(Long userId) {
  68:         if (userId == null) {
  69:             return null;
  70:         }
  71:         XhyUser user = memberUserQueryService.getByIdWithMemberInfo(userId);
  72:         if (user == null) {
  73:             return null;
  74:         }
  75:         UserBo bo = new UserBo();
  76:         BeanUtils.copyProperties(user, bo, "memberInfos");
  77:         List<XhyMember> memberInfos = user.getMemberInfos();
  78:         if (memberInfos != null && !memberInfos.isEmpty()) {
  79:             bo.setMemberInfos(memberInfos.stream().map(XhyMember::toBo).collect(Collectors.toList()));
  80:         } else {
  81:             bo.setMemberInfos(new ArrayList<>(0));
  82:         }
  83:         return bo;
  84:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.SpecialFileServiceImpl sig=isMemberReader(com.shy.common.bo.MemberBo,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L136-L145 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
```java
 136:     private boolean isMemberReader(MemberBo member, Long userId) {
 137:         if (Objects.equals(member.getMemberType(), MemberTypeEnum.PERSONAL.getMemberType())) {
 138:             return Objects.equals(member.getUserId(), userId);
 139:         }
 140:         if (Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())
 141:                 || Objects.equals(member.getMemberType(), MemberTypeEnum.TEAM.getMemberType())) {
 142:             return Objects.equals(member.getUserId(), userId) || Objects.equals(member.getUserType(), 3);
 143:         }
 144:         return false;
 145:     }
```

### [9] role=component depth=3 class=com.shy.db.member.spi.ResourcePermissionSpiImpl sig=getEmployeeTagMemberIds(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L61-L75 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
```java
  61:     @Override
  62:     public List<Long> getEmployeeTagMemberIds(Integer shId, Long companyId, Boolean authStatus, Integer resourceId) {
  63:         if (shId == null || shId <= 0 || companyId == null || companyId <= 0 || resourceId == null) {
  64:             return Collections.emptyList();
  65:         }
  66:         if (!Boolean.TRUE.equals(companyEmployeePermissionService.hasEmployeeResourceAuth(
  67:                 shId, Boolean.TRUE.equals(authStatus), resourceId))) {
  68:             return Collections.emptyList();
  69:         }
  70:         // 标签权限独立于等级及会费有效期，不能复用会将过期会员降为访客的等级判断。
  71:         return memberQueryService.getByCompanyId(shId, companyId).stream()
  72:                 .filter(e -> Objects.equals(e.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())
  73:                         || Objects.equals(e.getMemberType(), MemberTypeEnum.TEAM.getMemberType()))
  74:                 .map(XhyMember::getId).distinct().collect(Collectors.toList());
  75:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.TagServiceImpl sig=getTagIdsBySubjectIds(java.lang.Integer,java.util.List,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L273-L284 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=service depth=3 class=com.shy.db.service.impl.TagServiceImpl sig=getTagByIds(java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L311-L314 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
```java
 311:     @Override
 312:     public List<XhyTag> getTagByIds(List<Integer> tagIds) {
 313:         return getTagByIds(tagIds, null);
 314:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.UserPermissionServiceImpl sig=getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L35-L82 incomingBranch=L300 if (file.getPermissionType() == null || file.getPermissionType() == ZpSpecialFile.PERMISSION_BY_ROLE)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=3 class=com.shy.db.service.impl.RoleServiceImpl sig=getList(java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L33-L47 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=isLessonInteractive(java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L171-L176 incomingBranch=L311 if (userId != null && userId > 0 && file.getFileUrl() != null)
```java
 171:     /**
 172:      * 是否为课时观看记录（type=7），只有这类记录参与课程维度隔离。
 173:      */
 174:     private boolean isLessonInteractive(Integer type) {
 175:         return Objects.equals(7, type);
 176:     }
```

### [15] role=service depth=3 class=com.shy.db.training.spi.CourseContentSourceSpiImpl sig=resolveContentCourseId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30 incomingBranch=L102 if (record.getCourseId() != null && record.getCourseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.training.spi.CourseContentSourceSpiImpl sig=countReferences(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L32-L35 incomingBranch=L111 if (record.getCourseId() == null)
```java
  32:     @Override
  33:     public Integer countReferences(Integer shId, Long courseId) {
  34:         return courseContentResolver.countReferences(shId, courseId);
  35:     }
```

### [17] role=service depth=3 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getInteractiveByUserId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L153-L169 incomingBranch=L120 if (record.getUserId() != null && record.getUserId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getInteractiveByOpenId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L80-L85 incomingBranch=L124 if (StrUtil.isNotBlank(record.getOpenId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L129 else !(exist != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=publishStudyTimeChanged(com.shy.db.entity.ZpArticleInteractive) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L338-L347 incomingBranch=L311 if (userId != null && userId > 0 && file.getFileUrl() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl sig=hasEmployeeResourceAuth(java.lang.Integer,java.lang.Boolean,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L147-L151 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByCompanyId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L60-L65 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.TagServiceImpl sig=getTagByIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L316-L327 incomingBranch=L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
