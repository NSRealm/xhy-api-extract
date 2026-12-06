# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::c895f5fd0faceb00`
- routeId: `c895f5fd0faceb00`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/memberFollow/createByMember`
- resolvedPath: `/admin/memberFollow/createByMember`
- controller: `AdminMemberFollowController`
- handlerSignature: `com.shy.admin.controller.AdminMemberFollowController#create(com.shy.db.vo.MemberFollowReqVo,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberFollowController.java`
- handlerSummary: 根据会员创建跟进记录
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| req | body | com.shy.db.vo.MemberFollowReqVo | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（11 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L396`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L653`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L654`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L396`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L653`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L654`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_member, xhy_member_follow_type, xhy_member_user, xhy_user
- tablesWritten: xhy_form_answer, zp_member_follow_up

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=zp_member_follow_up | operation=memberFollowUpMapper.batchInsertSelectiveWithoutGeneratedKeys(followUpList) | branch=L427 if (!CollectionUtils.isEmpty(followUpList)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L428 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_follow_type | operation=memberFollowTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L655 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #9 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #10 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L408 if (!CollectionUtils.isEmpty(personalMemberIds)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L408 if (!CollectionUtils.isEmpty(personalMemberIds)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L449 if (CommonUtil.collectionIsNotNull(answerList)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #15 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L449 if (CommonUtil.collectionIsNotNull(answerList)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L449 if (CommonUtil.collectionIsNotNull(answerList)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #17 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #18 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #19 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #20 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L449 if (CommonUtil.collectionIsNotNull(answerList)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L3260 if (updateUserInfo) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(req.getShId() == null,"协会ID不能为空") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L396
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(shId == null,"协会ID不能为空") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L653
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(typeId == null,"跟进类型不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L654
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(followType == null || Boolean.TRUE.equals(followType.getDeleted()),"跟进类型不存在！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L656
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L449 if (CommonUtil.collectionIsNotNull(answerList)) | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L449 if (CommonUtil.collectionIsNotNull(answerList)) | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L449 if (CommonUtil.collectionIsNotNull(answerList)) | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L449 if (CommonUtil.collectionIsNotNull(answerList)) | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #10 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberFollowServiceImpl | method=createByMember(com.shy.db.vo.MemberFollowReqVo,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L393
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#3 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#4 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#5 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#6 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#7 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#8 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#9 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#10 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=52 | reason=LLM 源码切片仅保留前 24/52 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_member_follow_up ← operation=memberFollowUpMapper.batchInsertSelectiveWithoutGeneratedKeys(followUpList) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L428；branch=L427 if (!CollectionUtils.isEmpty(followUpList))
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 19 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberFollowController sig=create(com.shy.db.vo.MemberFollowReqVo,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberFollowController.java#L79-L84 incomingBranch=None
```java
  79:     @PostMapping("/createByMember")
  80:     @Operation(summary = "根据会员创建跟进记录")
  81:     public ApiResult<Object> create(@RequestBody @Validated(Valid.Create.class) MemberFollowReqVo req, @RequestUser Long userId) {
  82:         memberFollowService.createByMember(req, userId);
  83:         return ApiResult.ok();
  84:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberFollowServiceImpl sig=createByMember(com.shy.db.vo.MemberFollowReqVo,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L387-L455 incomingBranch=None
```java
 387:     /**
 388:      * 创建跟进记录
 389:      * @param req
 390:      * @param adminId 提交人userId
 391:      */
 392:     @Override
 393:     @Transactional(rollbackFor = Exception.class)
 394:     public void createByMember(MemberFollowReqVo req, Long adminId){
 395:         List<ZpMemberFollowUp> followUpList = new ArrayList<>();
 396:         AssertUtils.error(req.getShId() == null, "协会ID不能为空");
 397:         // 跟进类型必须属于当前租户
 398:         XhyMemberFollowType followType = requireType(req.getTypeId(), req.getShId());
 399:         //获取表单答案映射Map <映射字段,表单答案内容>
 400:         Map<String, String> propertyAnswerMap = formService.getFieldPropertyAnswer(req.getAnswers().getAnswers());
 401:         //获取所有会员对象，并过滤掉其他租户的会员 id
 402:         List<Long> memberIds = req.getMemberIds();
 403:         List<XhyMember> memberList = memberQueryService.getByIds(memberIds).stream()
 404:                 .filter(e -> Objects.equals(req.getShId(), e.getShId()))
 405:                 .collect(Collectors.toList());
 406:         //组装所有个人会员的member
 407:         List<Long> personalMemberIds = memberList.stream().filter(e -> MemberTypeEnum.PERSONAL.getMemberType() == e.getMemberType()).map(XhyMember::getId).collect(Collectors.toList());
 408:         if(!CollectionUtils.isEmpty(personalMemberIds)){
 409:             //查用户对象
 410:             List<XhyUser> userList = memberUserService.getByMemberIds(personalMemberIds);
 411:             //构造跟进对象
 412:             for (XhyUser user : userList) {
 413:                 ZpMemberFollowUp followUp = buildFollowByReq(req, MemberFollowTypeEnum.PERSONAL, user.getId(),
 414:                         adminId, propertyAnswerMap.getOrDefault("followUpNote", null));
 415:                 followUpList.add(followUp);
 416:             }
 417:         }
 418:         //组装所有单位会员的member
 419:         List<Long> companyIds = memberList.stream().filter(e -> MemberTypeEnum.COMPANY.getMemberType() == e.getMemberType())
 420:                 .map(XhyMember::getCompanyId).distinct().collect(Collectors.toList());
 421:         for (Long companyId : companyIds) {
 422:             ZpMemberFollowUp followUp = buildFollowByReq(req, MemberFollowTypeEnum.COMPANY, companyId, adminId,
 423:                     propertyAnswerMap.getOrDefault("followUpNote", null));
 424:             followUpList.add(followUp);
 425:         }
 426:         //保存所有跟进对象
 427:         if(!CollectionUtils.isEmpty(followUpList)){
 428:             memberFollowUpMapper.batchInsertSelectiveWithoutGeneratedKeys(followUpList);
 429:         }
 430: 
 431:         //构造动态表单对象
 432:         List<XhyFormAnswer> answerList = new ArrayList<>();
 433:         Date now = new Date();
 434:         for (ZpMemberFollowUp followUp : followUpList) {
 435:             //构造动态表单对象
 436:             XhyFormAnswer answers = new XhyFormAnswer();
 437:             BeanUtils.copyProperties(req.getAnswers(), answers);
 438:             if (CollUtil.isNotEmpty(answers.getAnswers())) {
 439:                 answers.setUserId(adminId);
 440:                 answers.setRecordId(followUp.getId());
 441:                 answers.setFormId(followType.getFormId());
 442:                 answers.setCreateTime(now);
 443:                 answers.setUpdateTime(now);
 444:                 answers.setDeleted(false);
 445:                 answerList.add(answers);
 446:             }
 447:         }
 448:         //保存动态表单
 449:         if (CommonUtil.collectionIsNotNull(answerList)) {
 450:             for (XhyFormAnswer answer : answerList) {
 451:                 formService.saveAnswers(answer, false);
 452:             }
 453:         }
 454: 
 455:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberFollowServiceImpl sig=requireType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L649-L658 incomingBranch=None
```java
 649:     /**
 650:      * 校验跟进类型归属，返回当前租户下的类型。
 651:      */
 652:     private XhyMemberFollowType requireType(Long typeId, Integer shId) {
 653:         AssertUtils.error(shId == null, "协会ID不能为空");
 654:         AssertUtils.error(typeId == null, "跟进类型不能为空！");
 655:         XhyMemberFollowType followType = memberFollowTypeMapper.selectByPrimaryKeyWithTenant(typeId, shId);
 656:         AssertUtils.error(followType == null || Boolean.TRUE.equals(followType.getDeleted()), "跟进类型不存在！");
 657:         return followType;
 658:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldPropertyAnswer(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1436-L1442 incomingBranch=None
```java
1436:     @Override
1437:     public Map<String, String> getFieldPropertyAnswer(List<FormFieldBo> answers) {
1438:         List<Long> fieldIds = answers.stream().map(FormFieldBo::getId).collect(Collectors.toList());
1439:         Map<Long, XhyFormField> fieldMap = getFieldByIds(fieldIds);
1440: 
1441:         return getFieldPropertyAnswer(answers, fieldMap);
1442:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58 incomingBranch=None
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

### [6] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L881-L884 incomingBranch=L408 if (!CollectionUtils.isEmpty(personalMemberIds))
```java
 881:     @Override
 882:     public List<XhyUser> getByMemberIds(List<Long> memberIds) {
 883:         return getByMemberIds(memberIds, null);
 884:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.MemberFollowServiceImpl sig=buildFollowByReq(com.shy.db.vo.MemberFollowReqVo,com.shy.common.enums.MemberFollowTypeEnum,java.lang.Long,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L457-L478 incomingBranch=L408 if (!CollectionUtils.isEmpty(personalMemberIds))
```java
 457:     /**
 458:      * 根据req对象构造follow对象
 459:      * @param req
 460:      * @return
 461:      */
 462:     private ZpMemberFollowUp buildFollowByReq(MemberFollowReqVo req, MemberFollowTypeEnum type,
 463:                                               Long subjectId, Long adminId, String note){
 464:         ZpMemberFollowUp followUp = new ZpMemberFollowUp();
 465:         followUp.setId(SequenceUtils.getLongSequence());
 466:         followUp.setShId(req.getShId());
 467:         followUp.setSubjectId(subjectId);
 468:         followUp.setType(type.getType());
 469:         followUp.setAdminId(adminId);
 470:         followUp.setNote(note);
 471:         followUp.setTypeId(req.getTypeId());
 472:         followUp.setPublishTime(req.getPublishTime());
 473:         Date now = new Date();
 474:         followUp.setCreateTime(now);
 475:         followUp.setUpdateTime(now);
 476:         followUp.setDeleted(false);
 477:         return followUp;
 478:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264 incomingBranch=L449 if (CommonUtil.collectionIsNotNull(answerList))
```java
3229:     @Override
3230:     @Transactional(rollbackFor = Exception.class)
3231:     public void saveAnswers(XhyFormAnswer formAnswers, boolean updateUserInfo) {
3232:         AssertUtils.error(formAnswers.getRecordId() == null, "recordId不能为空！");
3233:         AssertUtils.error(formAnswers.getShId() == null, "shId不能为空！");
3234:         AssertUtils.error(formAnswers.getFormId() == null, "formId不能为空！");
3235:         AssertUtils.error(formAnswers.getAnswers() == null, "表单答案不能为空！");
3236: 
3237:         //字段唯一性校验
3238:         if(formAnswers.getUserId() != null && formAnswers.getUserId() > 0){
3239:             boolean pass = checkUniqueField(formAnswers.getShId(), formAnswers.getFormId(), formAnswers.getUserId(), formAnswers.getAnswers(), formAnswers.getRecordId());
3240:             AssertUtils.error(!pass, "您已提交，请勿重复提交");
3241:         }
3242: 
3243:         Map<Long, List<XhyFormAnswer>> exist = getAnsByRecordId(formAnswers.getShId(), formAnswers.getFormId(), formAnswers.getRecordId());
3244:         //填充字段数据
3245:         Map<Long, XhyFormField> fieldMap = fillAnswerFields(formAnswers.getShId(), formAnswers.getAnswers());
3246:         //处理子表单答案
3247:         List<FormFieldBo> subFormAnswers = formAnswers.getAnswers().stream().filter(e -> e.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode()))
3248:                 .collect(Collectors.toList());
3249:         dealSubFormAnswer(subFormAnswers, formAnswers.getShId(),formAnswers.getRecordId());
3250:         //按页处理数据
3251:         Map<Long, List<FormFieldBo>> pageAnswerMap =  formAnswers.getAnswers().stream()
3252:                 .collect(Collectors.groupingBy(FormFieldBo::getPageId));
3253:         for (Map.Entry<Long, List<FormFieldBo>> entry : pageAnswerMap.entrySet()) {
3254:             if (exist.containsKey(entry.getKey())) {
3255:                 doUpdatePageAns(entry.getValue(), exist.get(entry.getKey()), formAnswers, entry.getKey(),fieldMap);
3256:             } else {
3257:                 doAddPageAns(entry.getValue(), formAnswers, entry.getKey(),fieldMap);
3258:             }
3259:         }
3260:         if (updateUserInfo) {
3261:             //是否需要同步更新用户字段答案
3262:             updateUserInfoByAnswers(formAnswers);
3263:         }
3264:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488 incomingBranch=None
```java
1480:     @Override
1481:     public Map<Long, XhyFormField> getFieldByIds(List<Long> fieldIds) {
1482:         if (fieldIds.isEmpty()) {
1483:             return new HashMap<>(0);
1484:         }
1485:         ZPExample example = new ZPExample(XhyFormField.class);
1486:         example.or().andIn("id", fieldIds).andEqualTo("deleted", 0);
1487:         return fieldMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
1488:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldPropertyAnswer(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1444-L1447 incomingBranch=None
```java
1444:     @Override
1445:     public Map<String, String> getFieldPropertyAnswer(List<FormFieldBo> answers, Map<Long, XhyFormField> fieldMap) {
1446:         return answers.stream().collect(Collectors.toMap(e -> propertyKey(fieldMap, e), e -> propertyValue(fieldMap, e), (a, b) -> a));
1447:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879 incomingBranch=L408 if (!CollectionUtils.isEmpty(personalMemberIds))
```java
 863:     @Override
 864:     public List<XhyUser> getByMemberIds(List<Long> memberIds, Integer userType) {
 865:         if (memberIds.isEmpty()) {
 866:             return new ArrayList<>();
 867:         }
 868: 
 869:         if (userType == null) {
 870:             List<XhyUser> contactUsers = memberUserMapper.getContactUsersByMemberIds(memberIds, null, null, null, null);
 871:             List<XhyUser> delegateUser = memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null);
 872:             contactUsers.addAll(delegateUser);
 873:             return contactUsers.stream().sorted(Comparator.comparingInt(XhyUser::getUserType)).collect(Collectors.toList());
 874:         }
 875:         if (userType == 1) {
 876:             return memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null);
 877:         }
 878:         return memberUserMapper.getContactUsersByMemberIds(memberIds, null, null, null, null);
 879:     }
```

### [12] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L408 if (!CollectionUtils.isEmpty(personalMemberIds))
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

### [13] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445 incomingBranch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231 incomingBranch=L449 if (CommonUtil.collectionIsNotNull(answerList))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=fillAnswerFields(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3266-L3285 incomingBranch=L449 if (CommonUtil.collectionIsNotNull(answerList))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealSubFormAnswer(java.util.List,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3287-L3299 incomingBranch=L449 if (CommonUtil.collectionIsNotNull(answerList))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=doUpdatePageAns(java.util.List,java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3498-L3552 incomingBranch=L3254 if (exist.containsKey(entry.getKey()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=doAddPageAns(java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3301-L3310 incomingBranch=L3254 else !(exist.containsKey(entry.getKey()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=updateUserInfoByAnswers(com.shy.db.entity.XhyFormAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5186-L5222 incomingBranch=L3260 if (updateUserInfo)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=propertyKey(java.util.Map,com.shy.common.bo.FormFieldBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1457-L1460 incomingBranch=None
```java
1457:     private String propertyKey(Map<Long, XhyFormField> fieldMap, FormFieldBo answer) {
1458:         XhyFormField field = fieldMap.get(answer.getId());
1459:         return field == null ? "" : StringUtils.isBlank(field.getFieldProperty()) ? field.getFieldName() : field.getFieldProperty();
1460:     }
```

### [21] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=propertyValue(java.util.Map,com.shy.common.bo.FormFieldBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1449-L1455 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L408 if (!CollectionUtils.isEmpty(personalMemberIds))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getCheckUniqueFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L238-L243 incomingBranch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
