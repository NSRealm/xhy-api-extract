# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::cf3bcbe5f8c7634b`
- routeId: `cf3bcbe5f8c7634b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/my/userAttendList`
- resolvedPath: `/mina/wx/my/userAttendList`
- controller: `WxMyInfoController`
- handlerSignature: `com.shy.wx.controller.WxMyInfoController#userAttendList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java`
- handlerSummary: 会员动态列表，year 为空查全部，有值按自然年
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| myMemberId | query | java.lang.Long | False |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| subjectType | query | java.lang.Integer | False |  |  |
| year | query | java.lang.Integer | False |  |  |
| keyword | query | java.lang.String | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L234`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L235`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L239`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L234`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L235`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L239`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_continue_education, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, xhy_user_attend, zp_chamber_branch, zp_examination, zp_job, zp_login, zp_questionnaire, zp_training_course
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.getCompanyAttendList(shId,companyId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds) | branch=L200 if (Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L207 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L89-103 | dynamicTags=choose/foreach/if/when
- #2 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.getUserAttendList(shId,member.getUserId(),subjectType,startTime,endTime,nameUserIds,titleSubjectIds) | branch=L200 else !(Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L214 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L63-72 | dynamicTags=choose/foreach/if/when
- #3 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.getUserAttendList(shId,userId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds) | branch=L194 else !(memberId != null && memberId > 0) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L219 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L63-72 | dynamicTags=choose/foreach/if/when
- #4 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=xhyMemberMapper.selectByPrimaryKey(memberId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L57 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsers(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsers(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUser(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #9 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUser(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #10 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUser(memberId) | branch=L802 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUser(memberId) | branch=L802 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #12 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsers(memberId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #13 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsers(memberId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #14 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=trainingCourseMapper.selectByExample(example) | branch=L71 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L75 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByExample(example) | branch=L71 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L82 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_continue_education | operation=continueEducationMapper.selectByExample(example) | branch=L71 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L89 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByExample(example) | branch=L332 if (titleService.getSupportedCodes().contains(code)) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L46 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.selectByExample(example) | branch=L411 if (companyId != null && companyId > 0) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L452 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByPrimaryKey(memberId) | branch=L823 if (Objects.equals(userType,UserTypeEnum.STAFF.getUserType())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L116 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L823 if (Objects.equals(userType,UserTypeEnum.STAFF.getUserType())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L234 | via=SelectByExampleMapper.selectByExample
- #21 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L181 if (keywordSearch) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=trainingCourseMapper.selectByExample(example) | branch=L39 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L45 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByExample(example) | branch=L39 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L51 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=xhy_continue_education | operation=continueEducationMapper.selectByExample(example) | branch=L39 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L57 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByExample(example) | branch=L158 if (titleService.getSupportedCodes().contains(code)) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L33 | via=SelectByExampleMapper.selectByExample
- #26 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #27 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #28 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #29 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #30 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #31 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(shId,"shId") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L234
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(userId,"userId") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L235
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(memberId == null || memberId <= 0,"请先登录会员") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L239
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(member == null || !Objects.equals(member.getShId(),shId),"会员信息不存在") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L242
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!belongs,"无权查看该会员动态") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L250
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L317 if (year != null) | snippet=AssertUtils.error(year == null || year < 2000 || year > 2100,"年份不正确") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L399
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error((memberId == null || memberId == 0) && (userId == null || userId == 0),"参数错误") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L176

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=49 | reason=LLM 源码切片仅保留前 24/49 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 27 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMyInfoController sig=userAttendList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L564-L581 incomingBranch=None
```java
 564:     @Operation(summary = "会员动态列表，year 为空查全部，有值按自然年", parameters = {
 565:             @Parameter(name = "subjectType", description = "参与对象类型：1现场活动、6在线培训、7在线考试、8问卷调查、9信息收集、10投票评选、11会员投稿、12供求、14项目合作、15数据上报"),
 566:             @Parameter(name = "year", description = "自然年，不传则不限年份"),
 567:             @Parameter(name = "keyword", description = "搜索词。未选类型按参与者姓名；已选类型按事项标题或参与者姓名")
 568:     })
 569:     @GetMapping("userAttendList")
 570:     public Object userAttendList(@RequestParam Integer shId,
 571:                                  @RequestParam(name = "myMemberId", required = false) Long myMemberId,
 572:                                  @RequestUser Long userId,
 573:                                  @RequestParam(required = false) Integer subjectType,
 574:                                  @RequestParam(required = false) Integer year,
 575:                                  @RequestParam(required = false) String keyword,
 576:                                  @RequestParam(defaultValue = "1") Integer page,
 577:                                  @RequestParam(defaultValue = "10") Integer size) {
 578:         Long memberId = userAttendService.getSelfMemberId(shId, userId, myMemberId);
 579:         List<UserAttendListVo> attendList = userAttendService.getAttendListByYear(shId, memberId, year, subjectType, page, size, keyword);
 580:         return ResponseUtil.ok(PageRespVo.page(attendList));
 581:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserAttendServiceImpl sig=getSelfMemberId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L232-L252 incomingBranch=None
```java
 232:     @Override
 233:     public Long getSelfMemberId(Integer shId, Long userId, Long myMemberId) {
 234:         AssertUtils.notNull(shId, "shId");
 235:         AssertUtils.notNull(userId, "userId");
 236:         LoginBo login = loginReadSpi.getByUserId(userId);
 237:         Long loginMemberId = login != null ? login.getMemberId() : null;
 238:         Long memberId = (myMemberId != null && myMemberId > 0) ? myMemberId : loginMemberId;
 239:         AssertUtils.error(memberId == null || memberId <= 0, "请先登录会员");
 240: 
 241:         MemberBo member = getMemberById(memberId);
 242:         AssertUtils.error(member == null || !Objects.equals(member.getShId(), shId), "会员信息不存在");
 243:         if (Objects.equals(loginMemberId, memberId) || Objects.equals(member.getUserId(), userId)) {
 244:             return memberId;
 245:         }
 246: 
 247:         List<UserBo> users = memberUserSpi.getByMemberIdWithCompanyEmployee(shId, memberId);
 248:         boolean belongs = CollUtil.isNotEmpty(users) && users.stream()
 249:                 .anyMatch(user -> user != null && Objects.equals(user.getId(), userId));
 250:         AssertUtils.error(!belongs, "无权查看该会员动态");
 251:         return memberId;
 252:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.UserAttendServiceImpl sig=getAttendListByYear(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L312-L323 incomingBranch=None
```java
 312:     @Override
 313:     public List<UserAttendListVo> getAttendListByYear(Integer shId, Long memberId, Integer year, Integer subjectType,
 314:                                                       Integer page, Integer size, String keyword) {
 315:         Date startTime = null;
 316:         Date endTime = null;
 317:         if (year != null) {
 318:             Date[] yearRange = buildYearRange(year);
 319:             startTime = yearRange[0];
 320:             endTime = yearRange[1];
 321:         }
 322:         return queryAttendList(shId, memberId, null, page, size, subjectType, startTime, endTime, keyword);
 323:     }
```

### [4] role=service depth=2 class=com.shy.db.member.spi.LoginReadSpiImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35 incomingBranch=None
```java
  32:     @Override
  33:     public LoginBo getByUserId(Long userId) {
  34:         return toBo(loginQuerySupport.getByUserId(userId));
  35:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserAttendServiceImpl sig=getMemberById(java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L726-L731 incomingBranch=None
```java
 726:     /**
 727:      * 按 id 查单个会员：经 SPI 主键直查（不过滤 deleted，与原装配层 getMemberById 语义一致）。
 728:      */
 729:     private MemberBo getMemberById(Long memberId) {
 730:         return memberReadSpi.getById(memberId);
 731:     }
```

### [6] role=service depth=2 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByMemberIdWithCompanyEmployee(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L183-L194 incomingBranch=None
```java
 183:     @Override
 184:     public List<UserBo> getByMemberIdWithCompanyEmployee(Integer shId, Long memberId) {
 185:         if (shId == null || memberId == null || memberId <= 0) {
 186:             return Collections.emptyList();
 187:         }
 188:         // userType 传 null 表示不限定人员类型（含单位员工），与迁移前装配层调用语义一致
 189:         List<XhyUser> users = memberUserService.getByMemberIdWithCompanyEmployee(shId, memberId, null);
 190:         if (users == null || users.isEmpty()) {
 191:             return Collections.emptyList();
 192:         }
 193:         return users.stream().map(this::toBo).collect(Collectors.toList());
 194:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.UserAttendServiceImpl sig=buildYearRange(java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L398-L402 incomingBranch=L317 if (year != null)
```java
 398:     private Date[] buildYearRange(Integer year) {
 399:         AssertUtils.error(year == null || year < 2000 || year > 2100, "年份不正确");
 400:         Date yearDate = DateUtil.parse(year + "-01-01");
 401:         return new Date[]{DateUtil.beginOfYear(yearDate), DateUtil.endOfYear(yearDate)};
 402:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.UserAttendServiceImpl sig=queryAttendList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.util.Date,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L171-L230 incomingBranch=None
```java
 171:     /**
 172:      * 获取动态列表：传 memberId 时按会员类型查（单位会员按 companyId，个人会员按 userId），或直接传 userId 查询。
 173:      */
 174:     private List<UserAttendListVo> queryAttendList(Integer shId, Long memberId, Long userId, Integer page, Integer size,
 175:                                                    Integer subjectType, Date startTime, Date endTime, String keyword) {
 176:         AssertUtils.error((memberId == null || memberId == 0) && (userId == null || userId == 0), "参数错误");
 177: 
 178:         List<Long> nameUserIds = null;
 179:         List<Long> titleSubjectIds = null;
 180:         boolean keywordSearch = StrUtil.isNotBlank(keyword);
 181:         if (keywordSearch) {
 182:             String searchText = toLikeKeyword(keyword.trim());
 183:             nameUserIds = limitKeywordIds(() -> memberUserSpi.getIdsByUsername(shId, searchText));
 184:             if (subjectType != null) {
 185:                 titleSubjectIds = limitKeywordIds(() -> listSubjectIdsByTitle(shId, subjectType, searchText));
 186:             }
 187:             if (nameUserIds == null && titleSubjectIds == null) {
 188:                 return emptyAttendPage(page, size);
 189:             }
 190:         }
 191: 
 192:         List<XhyUserAttend> list;
 193:         Long companyId = null;
 194:         if (memberId != null && memberId > 0) {
 195:             // 先查会员信息，再 startPage，避免 PageHelper 被会员查询消耗导致不分页
 196:             MemberBo member = getMemberById(memberId);
 197:             if (member == null) {
 198:                 return emptyAttendPage(page, size);
 199:             }
 200:             if (Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())) {
 201:                 if (member.getCompanyId() == null || member.getCompanyId() <= 0) {
 202:                     return emptyAttendPage(page, size);
 203:                 }
 204:                 companyId = member.getCompanyId();
 205:                 PageHelper.startPage(page, size);
 206:                 // 单位会员：同一参与主体(subjectType+subjectId)只展示最新一条
 207:                 list = userAttendMapper.getCompanyAttendList(shId, companyId, subjectType, startTime, endTime,
 208:                         nameUserIds, titleSubjectIds);
 209:             } else {
 210:                 if (member.getUserId() == null || member.getUserId() <= 0) {
 211:                     return emptyAttendPage(page, size);
 212:                 }
 213:                 PageHelper.startPage(page, size);
 214:                 list = userAttendMapper.getUserAttendList(shId, member.getUserId(), subjectType, startTime, endTime,
 215:                         nameUserIds, titleSubjectIds);
 216:             }
 217:         } else {
 218:             PageHelper.startPage(page, size);
 219:             list = userAttendMapper.getUserAttendList(shId, userId, subjectType, startTime, endTime,
 220:                     nameUserIds, titleSubjectIds);
 221:         }
 222:         if (CollUtil.isEmpty(list)) {
 223:             return toAttendListVos(list);
 224:         }
 225: 
 226:         Map<String, List<XhyUserAttend>> codeMap = list.stream().collect(Collectors.groupingBy(XhyUserAttend::getSubjectTypeCode));
 227:         setTitle(codeMap);
 228:         fillParticipantNames(shId, companyId, list);
 229:         return toAttendListVos(list);
 230:     }
```

### [9] role=service depth=3 class=com.shy.db.member.spi.LoginReadSpiImpl sig=toBo(com.shy.db.entity.ZpLogin) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L47-L54 incomingBranch=None
```java
  47:     private LoginBo toBo(ZpLogin login) {
  48:         if (login == null) {
  49:             return null;
  50:         }
  51:         LoginBo bo = new LoginBo();
  52:         BeanUtils.copyProperties(login, bo);
  53:         return bo;
  54:     }
```

### [10] role=component depth=3 class=com.shy.db.service.support.LoginQuerySupport sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43 incomingBranch=None
```java
  33:     /**
  34:      * 按用户 id 取登录记录（未删除），与原 LoginService#getByUserId 等价
  35:      */
  36:     public ZpLogin getByUserId(Long userId) {
  37:         if (userId == null || userId == 0) {
  38:             return null;
  39:         }
  40:         ZPExample example = new ZPExample(ZpLogin.class);
  41:         example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0);
  42:         return loginMapper.selectByExampleLimitOne(example);
  43:     }
```

### [11] role=service depth=3 class=com.shy.db.member.spi.MemberReadSpiImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L51-L58 incomingBranch=None
```java
  51:     @Override
  52:     public MemberBo getById(Long memberId) {
  53:         if (memberId == null || memberId <= 0) {
  54:             return null;
  55:         }
  56:         // 主键直查不过滤 deleted：已退会会员的存量动态仍可查看/删除（与原装配层 getMemberById 语义一致）
  57:         return toBo(xhyMemberMapper.selectByPrimaryKey(memberId));
  58:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIdWithCompanyEmployee(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L821-L844 incomingBranch=None
```java
 821:     @Override
 822:     public List<XhyUser> getByMemberIdWithCompanyEmployee(Integer shId, Long memberId, Integer userType) {
 823:         if (Objects.equals(userType, UserTypeEnum.STAFF.getUserType())) {
 824:             return getAuthCompanyEmployees(shId, memberId);
 825:         }
 826: 
 827:         List<XhyUser> userList = getByMemberIdAndUserType(memberId, userType);
 828:         if (userList == null) {
 829:             userList = new ArrayList<>();
 830:         }
 831:         // 仅全量列表追加单位员工，指定代表人/联络人时保持原过滤
 832:         if (userType != null) {
 833:             return userList;
 834:         }
 835: 
 836:         List<XhyUser> companyEmployeeList = getAuthCompanyEmployees(shId, memberId);
 837:         if (CollUtil.isEmpty(companyEmployeeList)) {
 838:             return userList;
 839:         }
 840:         Set<Long> existIds = userList.stream().map(XhyUser::getId).filter(Objects::nonNull).collect(Collectors.toSet());
 841:         companyEmployeeList.removeIf(e -> existIds.contains(e.getId()));
 842:         userList.addAll(companyEmployeeList);
 843:         return userList;
 844:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=toLikeKeyword(java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L353-L356 incomingBranch=L181 if (keywordSearch)
```java
 353:     /** LIKE 通配符转义，避免用户输入 %/_ 匹配全部。 */
 354:     private String toLikeKeyword(String keyword) {
 355:         return keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
 356:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=limitKeywordIds(java.util.function.Supplier) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L344-L351 incomingBranch=L181 if (keywordSearch)
```java
 344:     private List<Long> limitKeywordIds(Supplier<List<Long>> query) {
 345:         PageHelper.startPage(1, KEYWORD_ID_LIMIT, false);
 346:         try {
 347:             return emptyToNull(query.get());
 348:         } finally {
 349:             PageHelper.clearPage();
 350:         }
 351:     }
```

### [15] role=service depth=3 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getIdsByUsername(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L169-L176 incomingBranch=L181 if (keywordSearch)
```java
 169:     @Override
 170:     public List<Long> getIdsByUsername(Integer shId, String keyword) {
 171:         if (shId == null || keyword == null || keyword.trim().isEmpty()) {
 172:             return Collections.emptyList();
 173:         }
 174:         List<Long> userIds = userService.getIdsByUsername(shId, keyword.trim());
 175:         return userIds == null ? Collections.emptyList() : userIds;
 176:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=listSubjectIdsByTitle(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L325-L338 incomingBranch=L184 if (subjectType != null)
```java
 325:     private List<Long> listSubjectIdsByTitle(Integer shId, Integer subjectType, String titleKeyword) {
 326:         UserAttendSubjectTypeEnum typeEnum = UserAttendSubjectTypeEnum.getByType(subjectType);
 327:         if (typeEnum == null || StrUtil.isBlank(typeEnum.getCode())) {
 328:             return Collections.emptyList();
 329:         }
 330:         String code = typeEnum.getCode();
 331:         for (UserAttendTitleSpi titleService : attendTitleServices) {
 332:             if (titleService.getSupportedCodes().contains(code)) {
 333:                 List<Long> subjectIds = titleService.getSubjectIdsByTitle(code, shId, titleKeyword);
 334:                 return subjectIds == null ? Collections.emptyList() : subjectIds;
 335:             }
 336:         }
 337:         return Collections.emptyList();
 338:     }
```

### [17] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=emptyAttendPage(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L358-L364 incomingBranch=L187 if (nameUserIds == null && titleSubjectIds == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=toAttendListVos(java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L366-L382 incomingBranch=L222 if (CollUtil.isEmpty(list))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=setTitle(java.util.Map) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L139-L150 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=fillParticipantNames(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L404-L430 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.member.spi.MemberReadSpiImpl sig=toBo(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L121-L125 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getAuthCompanyEmployees(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L846-L861 incomingBranch=L823 if (Objects.equals(userType,UserTypeEnum.STAFF.getUserType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIdAndUserType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L793-L807 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.UserAttendServiceImpl sig=emptyToNull(java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L340-L342 incomingBranch=L181 if (keywordSearch)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
