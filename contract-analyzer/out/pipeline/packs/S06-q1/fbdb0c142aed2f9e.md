# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fbdb0c142aed2f9e`
- routeId: `fbdb0c142aed2f9e`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/onlineClassroom/addClassHours`
- resolvedPath: `/mina/onlineClassroom/addClassHours`
- controller: `WxOnlineClassroomController`
- handlerSignature: `com.shy.wx.controller.WxOnlineClassroomController#addClassHours(java.lang.Long,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxOnlineClassroomController.java`
- handlerSummary: 
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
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
| id | queryOrForm | java.lang.Long | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| tuId | queryOrForm | java.lang.Long | True |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L742`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L747`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L751`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L742`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L747`、`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L751`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_global_score_config, xhy_member, xhy_member_class_hour, xhy_member_user, xhy_point, xhy_point_relation, xhy_point_rule_new, xhy_sign_up_info, xhy_sign_up_user, xhy_user, zp_article_interactive, zp_expert_info, zp_login, zp_online_classroom, zp_training_course
- tablesWritten: xhy_member_class_hour, xhy_point, zp_article_interactive

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByPrimaryKey(courseId) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L774 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_class_hour | operation=courseMapper.getPartakeHours(signUpInfo.getShId(),signUpInfo.getSubjectId(),Collections.singletonList(trainingUser.getUserId())) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L812 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L62-75 | dynamicTags=foreach
- #3 | kind=read | sqlOp=SELECT | table=zp_online_classroom | operation=onlineClassroomMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L303 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=zp_online_classroom | operation=onlineClassroomMapper.selectByPrimaryKeyWithTenant(id,shId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L304 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=zp_online_classroom | operation=onlineClassroomMapper.selectByPrimaryKey(record.getArticleId()) | branch=L90 else !(!isLessonInteractive(record.getType())) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L96 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=write | sqlOp=DML | table=zp_article_interactive | operation=articleInteractiveMapper.updateByPrimaryKeySelective(record) | branch=L129 if (exist != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L136 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #8 | kind=write | sqlOp=DML | table=zp_article_interactive | operation=articleInteractiveMapper.insertSelective(record) | branch=L129 else !(exist != null) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L139 | via=InsertSelectiveMapper.insertSelective
- #9 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.selectByPrimaryKey(record.getId()) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L142 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=write | sqlOp=UPDATE | table=xhy_member_class_hour | operation=classHourMapper.attachLegacyOnlineClassHours(shId,userId,courseId,sourceIds) | branch=L796 if (courseId != null && courseId > 0 && Objects.equals(courseId,onlineClassroom.getCourseId())) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L503 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L272-288 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=xhy_member_class_hour | operation=classHourMapper.countBySource(shId,userId,SOURCE_TYPE_ONLINE,videoId,courseId) | branch=L793 if (videoHours != null && videoHours > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L444 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L258-270 | dynamicTags=if
- #12 | kind=write | sqlOp=DML | table=xhy_member_class_hour | operation=classHourMapper.insertSelective(record) | branch=L793 if (videoHours != null && videoHours > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L476 | via=InsertSelectiveMapper.insertSelective
- #13 | kind=read | sqlOp=SELECT | table=zp_online_classroom | operation=onlineClassroomMapper.getTotalHoursByCourseId(shId,contentCourseId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L338 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpOnlineClassroomMapper.xml#L27-30
- #14 | kind=read | sqlOp=SELECT | table=xhy_point | operation=pointMapper.selectCountByExample(example) | branch=L104 if (companyMemberId != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L111 | via=SelectCountByExampleMapper.selectCountByExample
- #15 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.getArticleInteractiveData(shId,articleId,type) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L258 | xmlEvidence=xhy-biz/xhy-biz-content/src/main/resources/com/shy/db/dao/ZpArticleInteractiveMapper.xml#L37-50
- #16 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.selectByExampleLimitOne(example) | branch=L317 if (userId != null && userId > 0) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L168 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #18 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #19 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.selectByExampleLimitOne(example) | branch=L775 if (trainingSignUp && course != null) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122 | via=dao-method-heuristic
- #20 | kind=read | sqlOp=SELECT | table=zp_article_interactive | operation=articleInteractiveMapper.selectByExampleLimitOne(example) | branch=L124 if (StrUtil.isNotBlank(record.getOpenId())) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L84 | via=dao-method-heuristic
- #21 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L448 if (resolvedMemberId == null || resolvedMemberId <= 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L962 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #22 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L448 if (resolvedMemberId == null || resolvedMemberId <= 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L962 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #23 | kind=read | sqlOp=SELECT | table=xhy_point_rule_new | operation=pointRuleMapper.selectByPrimaryKey(id) | branch=L817 if (classHours >= totalHours) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L237 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #24 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=courseMapper.countByContentSourceId(shId,courseId) | branch=L111 if (record.getCourseId() == null) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L132 | xmlEvidence=xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L77-83
- #25 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L448 if (resolvedMemberId == null || resolvedMemberId <= 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #26 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L35 if (!pointEnum.isDefault()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #27 | kind=read | sqlOp=SELECT | table=xhy_global_score_config | operation=scoreConfigMapper.selectByPrimaryKey(shId) | branch=L817 if (classHours >= totalHours) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L347 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #28 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L49 if (member == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #29 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L51 if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #30 | kind=write | sqlOp=DML | table=xhy_point | operation=pointMapper.insertSelective(record) | branch=L104 if (score != 0) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106 | via=InsertSelectiveMapper.insertSelective
- #31 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L97 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #32 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L97 if (memberId == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #33 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExampleLimitOne(example) | branch=L115 if (pointType == PointTypeEnum.EXPERT_POINT.getType()) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L90 | via=dao-method-heuristic
- #34 | kind=read | sqlOp=SELECT | table=xhy_point_rule_new | operation=pointRuleMapper.selectByPrimaryKey(record.getRuleId()) | branch=L161 if (record.getRuleId() != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L162 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.InfoClient | method=getByCategorySns(java.lang.Integer,java.util.List,java.lang.Integer,int) | targetApp=xhy-info-service | path=/info/server/category/getByCategorySns | branch=L309 if (onlineClassroom.getCategorySn() != null && onlineClassroom.getCourseId() == 0) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L310

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L741 if (trainingUser == null || Objects.equals(trainingUser.getDeleted(),1)) | snippet=new ValidateException("未找到学员培训信息！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L742
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L746 if (!Objects.equals(trainingUser.getUserId(),operatorUserId)) | snippet=new ValidateException("无权为其他学员上报学时！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L747
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L749 if (!Objects.equals(trainingUser.getRegistrationStatus(),RegistrationStatusEnum.SUCCESS.getStatus()) && ...) | snippet=new ValidateException("当前报名状态不可累计学时！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L751
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L754 if (onlineClassroom == null || Boolean.TRUE.equals(onlineClassroom.getDeleted()) || !Objects.equals(onli...) | snippet=new ValidateException("未找到有效课时信息！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L756
- #5 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L759 if (term == 1 && login == null) | snippet=new AuthorityExpiredException() | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L760
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L777 if (onlineClassroom.getCourseId() != null && onlineClassroom.getCourseId() > 0 && !Objects.equals(online...) | snippet=new ValidateException("课时不属于当前课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L779
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L305 if (onlineClassroom == null) | snippet=new ValidateException("未找到视频信息！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L306
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L775 if (trainingSignUp && course != null) | snippet=AssertUtils.error(course == null,"未找到课程！") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L775 if (trainingSignUp && course != null) | snippet=AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程") | ev=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L90 else !(!isLessonInteractive(record.getType())) | snippet=AssertUtils.error(record.getArticleId() == null,"课时不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L95
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L90 else !(!isLessonInteractive(record.getType())) | snippet=AssertUtils.error(lesson == null,"课时不存在") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L97
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L102 if (record.getCourseId() != null && record.getCourseId() > 0) | snippet=AssertUtils.error(!Objects.equals(contentCourseId,lesson.getCourseId()),"课程与课时不匹配") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L105
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L130 if (exist.getHoursAdd() && record.getHoursAdd() != null && record.getHoursAdd()) | snippet=new ValidateException("请勿重复添加学时！") | ev=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L131
- #14 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L109 if (!ignoreException) | snippet=new ValidateException("添加积分失败") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L110
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L161 if (record.getRuleId() != null) | snippet=AssertUtils.error(rule == null || !Objects.equals(rule.getShId(),record.getShId()),"规则不存在") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L164
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L161 if (record.getRuleId() != null) | snippet=AssertUtils.error(ruleTypeEnum == null,"规则不存在") | ev=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L166

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.TrainingServiceImpl | method=addClassHours(java.lang.Long,com.shy.db.entity.ZpOnlineClassroom,java.lang.Integer) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L731
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.TrainingServiceImpl | method=addClassHours(java.lang.Long,java.lang.Long,com.shy.db.entity.ZpOnlineClassroom,java.lang.Integer) | evidence=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L738
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberClassHourServiceImpl | method=grantFromVideo(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.String,java.math.BigDecimal,java.lang.Integer,java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L430
- tx#4 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L74
- tx#5 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.UserPointAutoGrantServiceImpl | method=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L75
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserPointServiceImpl | method=addPoint(com.shy.db.entity.XhyPoint,boolean) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L91
- tx#7 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserPointServiceImpl | method=addPointWithScoreConfig(com.shy.db.entity.XhyPoint,boolean,com.shy.db.entity.XhyGlobalScoreConfig) | evidence=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L97

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=tryLock | snippet=redisUtil.tryLock(lockKey,GRANT_FROM_VIDEO_LOCK_MS) | branch=L793 if (videoHours != null && videoHours > 0) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L439
- ev#2 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(TrainingStudentChangedEvent.classHour(shId,Collections.singletonList(userId))) | branch=L793 if (videoHours != null && videoHours > 0) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L478
- ev#3 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(lockKey) | branch=L793 if (videoHours != null && videoHours > 0) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L485
- ev#4 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(lockKey) | branch=L490 if (releaseLockInFinally) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L491
- ev#5 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(TrainingStudentChangedEvent.studyTime(interactive.getShId(),interactive.getUserId(),studyTime)) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L345
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L793 if (videoHours != null && videoHours > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637
- ev#7 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L793 if (videoHours != null && videoHours > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#8 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L793 if (videoHours != null && videoHours > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#9 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L793 if (videoHours != null && videoHours > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L793 if (videoHours != null && videoHours > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=55 | reason=LLM 源码切片仅保留前 24/55 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_article_interactive ← operation=articleInteractiveMapper.updateByPrimaryKeySelective(record) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L136；branch=L129 if (exist != null)
- 表 zp_article_interactive ← operation=articleInteractiveMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L139；branch=L129 else !(exist != null)
- 表 xhy_member_class_hour ← operation=classHourMapper.attachLegacyOnlineClassHours(shId,userId,courseId,sourceIds) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L503；branch=L796 if (courseId != null && courseId > 0 && Objects.equals(courseId,onlineClassroom.getCourseId()))
- 表 xhy_member_class_hour ← operation=classHourMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L476；branch=L793 if (videoHours != null && videoHours > 0)
- 表 xhy_point ← operation=pointMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L106；branch=L104 if (score != 0)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- InfoClient.getByCategorySns path=/info/server/category/getByCategorySns app=xhy-info-service callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L310 branch=L309 if (onlineClassroom.getCategorySn() != null && onlineClassroom.getCourseId() == 0)

### C. 条件锚点（重要）
- 本接口共 25 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxOnlineClassroomController sig=addClassHours(java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxOnlineClassroomController.java#L49-L55 incomingBranch=None
```java
  49:     @PostMapping("addClassHours")
  50:     @Idempotent
  51:     public Object addClassHours(@RequestParam Long id,@RequestUser(false) Long userId, @RequestParam Long tuId) {
  52:         ZpOnlineClassroom detail = onlineClassroomService.getDetail(id, userId);
  53:         trainingService.addClassHours(tuId, detail, 1);
  54:         return ResponseUtil.ok();
  55:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.OnlineClassroomServiceImpl sig=getDetail(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L285-L288 incomingBranch=None
```java
 285:     @Override
 286:     public ZpOnlineClassroom getDetail(Long id, Long userId) {
 287:         return getDetail(id, userId, null);
 288:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.TrainingServiceImpl sig=addClassHours(java.lang.Long,com.shy.db.entity.ZpOnlineClassroom,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L730-L735 incomingBranch=None
```java
 730:     @Override
 731:     @Transactional(rollbackFor = Exception.class)
 732:     public void addClassHours(Long tuId, ZpOnlineClassroom onlineClassroom, Integer term) {
 733:         // 旧 Mina/内部入口没有会话主体，保持既有行为；MMS 自助入口使用带 operatorUserId 的重载
 734:         addClassHours(tuId, null, onlineClassroom, term);
 735:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.OnlineClassroomServiceImpl sig=getDetail(java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L295-L298 incomingBranch=None
```java
 295:     @Override
 296:     public ZpOnlineClassroom getDetail(Long id, Long userId, Long courseId) {
 297:         return getDetail(id, userId, courseId, null);
 298:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.TrainingServiceImpl sig=addClassHours(java.lang.Long,java.lang.Long,com.shy.db.entity.ZpOnlineClassroom,java.lang.Integer) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingServiceImpl.java#L737-L822 incomingBranch=None
```java
 737:     @Override
 738:     @Transactional(rollbackFor = Exception.class)
 739:     public void addClassHours(Long tuId, Long operatorUserId, ZpOnlineClassroom onlineClassroom, Integer term) {
 740:         XhySignUpUser trainingUser = signUpUserService.getById(tuId);
 741:         if (trainingUser == null || Objects.equals(trainingUser.getDeleted(), 1)) {
 742:             throw new ValidateException("未找到学员培训信息！");
 743:         }
 744:         // 学时/互动记录按报名学员落账，必须与当前登录人一致且处于正式报名或现场支付成功状态（1/6），防止未报名/已退费/他人 tuId 刷学时
 745:         if (operatorUserId != null) {
 746:             if (!Objects.equals(trainingUser.getUserId(), operatorUserId)) {
 747:                 throw new ValidateException("无权为其他学员上报学时！");
 748:             }
 749:             if (!Objects.equals(trainingUser.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS.getStatus())
 750:                     && !Objects.equals(trainingUser.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus())) {
 751:                 throw new ValidateException("当前报名状态不可累计学时！");
 752:             }
 753:         }
 754:         if (onlineClassroom == null || Boolean.TRUE.equals(onlineClassroom.getDeleted())
 755:                 || !Objects.equals(onlineClassroom.getShId(), trainingUser.getShId())) {
 756:             throw new ValidateException("未找到有效课时信息！");
 757:         }
 758:         ZpLogin login = loginService.getByUserId(trainingUser.getUserId());
 759:         if (term == 1 && login == null) {
 760:             throw new AuthorityExpiredException();
 761:         }
 762:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(trainingUser.getSuId());
 763:         // 只有培训报名（type=2）的 subjectId 才是「报名课程 id」；继续教育(5)等非培训报名的事项 id 是业务主体 id，
 764:         // 拿来当课程用会被课时归属校验判成「课程与课时不匹配」，整笔回滚导致学时发不出去（r42185 回归），
 765:         // 这里对非培训报名退回改前口径：按课时自身所属课程归属，且不取课程的类型/年度。
 766:         boolean trainingSignUp = signUpInfo != null
 767:                 && Objects.equals(SignUpTypeEnum.TRAINING.getType(), signUpInfo.getType());
 768:         // 模型 2：进度与学时都按「学员报名课程」归属，同一课时在引用课程里要各记一次
 769:         Long courseId = trainingSignUp ? signUpInfo.getSubjectId()
 770:                 : (onlineClassroom.getCourseId() != null && onlineClassroom.getCourseId() > 0
 771:                     ? onlineClassroom.getCourseId() : null);
 772:         // 学时类型/年度只取「报名课程」的配置快照，不取内容源课程；非培训报名保持常规培训/通用，不发继续教育学时
 773:         ZpTrainingCourse course = trainingSignUp && courseId != null
 774:                 ? courseMapper.selectByPrimaryKey(courseId) : null;
 775:         if (trainingSignUp && course != null) {
 776:             Long contentCourseId = courseContentResolver.resolve(course);
 777:             if (onlineClassroom.getCourseId() != null && onlineClassroom.getCourseId() > 0
 778:                     && !Objects.equals(onlineClassroom.getCourseId(), contentCourseId)) {
 779:                 throw new ValidateException("课时不属于当前课程！");
 780:             }
 781:         }
 782: 
 783:         ZpArticleInteractive articleInteractive = new ZpArticleInteractive();
 784:         articleInteractive.setUserId(trainingUser.getUserId());
 785:         articleInteractive.setShId(trainingUser.getShId());
 786:         articleInteractive.setArticleId(onlineClassroom.getId());
 787:         articleInteractive.setType(7);
 788:         articleInteractive.setCourseId(courseId);
 789:         articleInteractive.setHoursAdd(true);
 790:         articleInteractiveService.addInteractive(articleInteractive);
 791: 
 792:         Float videoHours = onlineClassroom.getClassHours();
 793:         if (videoHours != null && videoHours > 0) {
 794:             // 存量学时（course_id 为空）先归位到课时所属课程：只有「报名课程 == 课时所属课程」时才能归位，
 795:             // 引用课程下这些空白行属于内容源课程，归位过去会把源课程学时错算到本课程
 796:             if (courseId != null && courseId > 0 && Objects.equals(courseId, onlineClassroom.getCourseId())) {
 797:                 memberClassHourService.attachLegacyOnlineClassHours(trainingUser.getShId(), trainingUser.getUserId(),
 798:                         courseId, Collections.singletonList(onlineClassroom.getId()));
 799:             }
 800:             memberClassHourService.grantFromVideo(trainingUser.getShId(), trainingUser.getUserId(),
 801:                     trainingUser.getMemberId(), onlineClassroom.getId(), onlineClassroom.getTitle(),
 802:                     BigDecimal.valueOf(videoHours.doubleValue()),
 803:                     course == null ? null : course.getTrainingType(),
 804:                     course == null ? null : course.getClassHourYear(), courseId);
 805:         }
 806: 
 807:         if (signUpInfo.getType() != 2) {
 808:             return;
 809:         }
 810: 
 811:         // 已获学时按报名课程汇总（引用课程只算自己课程下的流水）
 812:         List<TrainingUserVo> partakeHours = courseMapper.getPartakeHours(signUpInfo.getShId(),
 813:                 signUpInfo.getSubjectId(), Collections.singletonList(trainingUser.getUserId()));
 814:         Float classHours = partakeHours.stream().map(TrainingUserVo::getClassHours)
 815:                 .filter(Objects::nonNull).reduce(Float::sum).orElse(0f);
 816:         Float totalHours = onlineClassroomService.getTotalHoursByCourseId(signUpInfo.getShId(), signUpInfo.getSubjectId());
 817:         if (classHours >= totalHours) {
 818:             userPointAutoGrantService.addUserPoint(trainingUser.getShId(), trainingUser.getMemberId(), trainingUser.getUserId(),
 819:                     signUpInfo.getSubjectId(), UserPointEnum.ONLINE_CLASS_ROOM, trainingUser.getCompanyMemberId());
 820:         }
 821: 
 822:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.OnlineClassroomServiceImpl sig=getDetail(java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L300-L331 incomingBranch=None
```java
 300:     @Override
 301:     public ZpOnlineClassroom getDetail(Long id, Long userId, Long courseId, Integer shId) {
 302:         ZpOnlineClassroom onlineClassroom = shId == null
 303:                 ? onlineClassroomMapper.selectByPrimaryKey(id)
 304:                 : onlineClassroomMapper.selectByPrimaryKeyWithTenant(id, shId);
 305:         if (onlineClassroom == null) {
 306:             throw new ValidateException("未找到视频信息！");
 307:         }
 308: 
 309:         if (onlineClassroom.getCategorySn() != null && onlineClassroom.getCourseId() == 0) {
 310:             Map<Integer, CategoryBo> categoryBoMap = infoClient.getByCategorySns(onlineClassroom.getShId(), Collections.singletonList(onlineClassroom.getCategorySn()), 0, 2);
 311:             onlineClassroom.setCategoryName(categoryBoMap.containsKey(onlineClassroom.getCategorySn()) ? categoryBoMap.get(onlineClassroom.getCategorySn()).getCategoryName() : null);
 312:         }
 313:         //浏览量
 314:         ArticleInteractiveData articleInteractiveData = articleInteractiveService.getArticleInteractiveData(onlineClassroom.getShId(), id, 7);
 315:         onlineClassroom.setViewCount(articleInteractiveData.getViews());
 316: 
 317:         if (userId != null && userId > 0) {
 318:             // 模型 2：观看进度按「学员报名课程」查；未传课程时按课时自身课程兜底（兼容旧客户端）
 319:             Long progressCourseId = courseId;
 320:             if (progressCourseId == null) {
 321:                 progressCourseId = onlineClassroom.getCourseId();
 322:             }
 323:             ZpArticleInteractive articleInteractive = articleInteractiveService.getInteractiveByUserId(
 324:                     onlineClassroom.getShId(), id, userId, 7, progressCourseId);
 325:             if (articleInteractive != null) {
 326:                 onlineClassroom.setDuration(articleInteractive.getDuration());
 327:                 onlineClassroom.setHoursAdd(articleInteractive.getHoursAdd());
 328:             }
 329:         }
 330:         return onlineClassroom;
 331:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L144-L147 incomingBranch=None
```java
 144:     @Override
 145:     public XhySignUpUser getById(Long id) {
 146:         return signUpUserBasicService.getById(id);
 147:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.LoginServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L344-L347 incomingBranch=None
```java
 344:     @Override
 345:     public ZpLogin getByUserId(Long userId) {
 346:         return loginQuerySupport.getByUserId(userId);
 347:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [10] role=component depth=3 class=com.shy.db.service.support.CourseContentResolver sig=resolve(com.shy.db.entity.ZpTrainingCourse) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L40-L64 incomingBranch=L775 if (trainingSignUp && course != null)
```java
  40:     /**
  41:      * 已有课程对象时直接解析，省一次查询（内容源课程仍需回查校验同协会/未删除/一级引用）。
  42:      * 内容源课程已删时按自有内容返回自身 id，不抛异常：引用失效不能把读接口整页打挂。
  43:      */
  44:     public Long resolve(ZpTrainingCourse course) {
  45:         AssertUtils.error(course == null, "未找到课程！");
  46:         Long sourceCourseId = course.getContentSourceId();
  47:         if (sourceCourseId == null || sourceCourseId <= 0) {
  48:             // 自有内容：课时/章节直接挂在自身课程下
  49:             return course.getId();
  50:         }
  51:         ZpTrainingCourse source = getCourse(course.getShId(), sourceCourseId);
  52:         if (source == null) {
  53:             // 内容源课程已被删除（历史脏数据，或从编辑类接口直接写 deleted 绕过删除校验）：
  54:             // 读链路不再抛错，按「自有内容（当前为空）」返回，否则章节、课时、会议、学时等所有
  55:             // 依赖内容归属的接口都会整页打不开。脏的 content_source_id 由管理端取消引用或存量脚本清理
  56:             log.warn("课程内容引用失效，按自有内容返回：shId={}, courseId={}, contentSourceId={}",
  57:                     course.getShId(), course.getId(), sourceCourseId);
  58:             return course.getId();
  59:         }
  60:         // 只允许一级引用：源课程自己不能再引用别人，否则同一份内容会被二次归属
  61:         AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,
  62:                 "被引用的课程不能再引用其他课程");
  63:         return source.getId();
  64:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=addInteractive(com.shy.db.entity.ZpArticleInteractive) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L87-L143 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=service depth=3 class=com.shy.db.service.impl.MemberClassHourServiceImpl sig=attachLegacyOnlineClassHours(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L496-L504 incomingBranch=L796 if (courseId != null && courseId > 0 && Objects.equals(courseId,onlineClassroom.getCourseId()))
```java
 496:     @Override
 497:     public void attachLegacyOnlineClassHours(Integer shId, Long userId, Long courseId, List<Long> sourceIds) {
 498:         if (shId == null || userId == null || userId <= 0 || courseId == null || courseId <= 0
 499:                 || CollUtil.isEmpty(sourceIds)) {
 500:             return;
 501:         }
 502:         // 只补 course_id，不改学时类型/年度：历史学时按存量口径（常规培训/空）保留，避免回刷改变已发记录
 503:         classHourMapper.attachLegacyOnlineClassHours(shId, userId, courseId, sourceIds);
 504:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.MemberClassHourServiceImpl sig=grantFromVideo(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.String,java.math.BigDecimal,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L429-L494 incomingBranch=L793 if (videoHours != null && videoHours > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.OnlineClassroomServiceImpl sig=getTotalHoursByCourseId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/OnlineClassroomServiceImpl.java#L333-L339 incomingBranch=None
```java
 333:     @Override
 334:     public Float getTotalHoursByCourseId(Integer shId, Long courseId) {
 335:         // 引用课程的总学时取内容源课程；入参仍是原课程 id
 336:         Long contentCourseId = courseId == null || courseId <= 0
 337:                 ? courseId : courseContentSourceSpi.resolveContentCourseId(shId, courseId);
 338:         return onlineClassroomMapper.getTotalHoursByCourseId(shId, contentCourseId);
 339:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.UserPointAutoGrantServiceImpl sig=addUserPoint(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,com.shy.common.enums.UserPointEnum,java.lang.Long) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointAutoGrantServiceImpl.java#L73-L133 incomingBranch=L817 if (classHours >= totalHours)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getArticleInteractiveData(java.lang.Integer,java.lang.Long,int) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L256-L259 incomingBranch=None
```java
 256:     @Override
 257:     public ArticleInteractiveData getArticleInteractiveData(Integer shId, Long articleId, int type) {
 258:         return articleInteractiveMapper.getArticleInteractiveData(shId, articleId, type);
 259:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getInteractiveByUserId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L153-L169 incomingBranch=L317 if (userId != null && userId > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85 incomingBranch=None
```java
  82:     @Override
  83:     public XhySignUpUser getById(Long id) {
  84:         return signUpUserMapper.selectByPrimaryKey(id);
  85:     }
```

### [19] role=component depth=4 class=com.shy.db.service.support.LoginQuerySupport sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=4 class=com.shy.db.service.support.CourseContentResolver sig=getCourse(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L113-L123 incomingBranch=L775 if (trainingSignUp && course != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=isLessonInteractive(java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L171-L176 incomingBranch=None
```java
 171:     /**
 172:      * 是否为课时观看记录（type=7），只有这类记录参与课程维度隔离。
 173:      */
 174:     private boolean isLessonInteractive(Integer type) {
 175:         return Objects.equals(7, type);
 176:     }
```

### [22] role=service depth=4 class=com.shy.db.training.spi.CourseContentSourceSpiImpl sig=resolveContentCourseId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30 incomingBranch=L102 if (record.getCourseId() != null && record.getCourseId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.training.spi.CourseContentSourceSpiImpl sig=countReferences(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L32-L35 incomingBranch=L111 if (record.getCourseId() == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.ArticleInteractiveServiceImpl sig=getInteractiveByOpenId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L80-L85 incomingBranch=L124 if (StrUtil.isNotBlank(record.getOpenId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
