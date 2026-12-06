# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::79a6665cbfda4ace`
- routeId: `79a6665cbfda4ace`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/minaAdmin/activity/user/update`
- resolvedPath: `/minaAdmin/activity/user/update`
- controller: `MinaActivityUserController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaActivityUserController#update(com.shy.db.entity.XhySignUpUser)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java`
- handlerSummary: 编辑活动
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| recode | modelAttribute | com.shy.db.entity.XhySignUpUser | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 443 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（14 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L846`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L850`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1617`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_form_answer, xhy_form_field, xhy_member, xhy_sign_up_info, xhy_sign_up_user, xhy_sign_user_tag, xhy_user, xhy_user_attend, zp_activity_tag
- tablesWritten: xhy_form_answer, xhy_sign_up_user, xhy_sign_user_tag, xhy_user_attend

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) | branch=L4079 if (fieldAnswer.getAnswerId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(answer) | branch=L867 if (value != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=write | sqlOp=DML | table=xhy_sign_user_tag | operation=userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) | branch=L287 if (!addList.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288 | via=dao-method-heuristic
- #5 | kind=write | sqlOp=DML | table=xhy_sign_user_tag | operation=userTagMapper.updateByExampleSelective(tag,example) | branch=L293 if (!deleteIds.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L299 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L4079 else !(fieldAnswer.getAnswerId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) | branch=L867 if (value != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773 | via=dao-method-heuristic
- #8 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(answer) | branch=L867 if (value != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L267 if (Objects.equals(info.getType(),SignUpTypeEnum.ACTIVITY.getType())) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=write | sqlOp=DML | table=xhy_sign_user_tag | operation=userTagMapper.updateByExampleSelective(tag,example) | branch=L270 if (tagIds == null || tagIds.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #11 | kind=read | sqlOp=SELECT | table=xhy_sign_user_tag | operation=userTagMapper.selectByExample(example) | branch=L270 else !(tagIds == null || tagIds.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L342 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=zp_activity_tag | operation=tagMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L331 | via=SelectByExampleMapper.selectByExample
- #13 | kind=write | sqlOp=DML | table=xhy_user_attend | operation=userAttendMapper.batchUpdateSelective(updates) | branch=L91 if (!updates.isEmpty()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L92 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #15 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.selectByExampleLimitOne(example) | branch=L856 if (signUpUser.getMobile() != null) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3794 | via=dao-method-heuristic
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByPrimaryKey(fieldId) | branch=L4091 if (answerList.isEmpty()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #18 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L877 if (companyChanged) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76 | via=SelectByExampleMapper.selectByExample
- #19 | kind=write | sqlOp=DML | table=xhy_sign_up_user | operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #20 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | branch=L889 if (companyChanged) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.selectByExample(example) | branch=L889 if (companyChanged) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L126 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L856 if (signUpUser.getMobile() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #23 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L867 if (value != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L867 if (value != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L867 if (value != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L845 if (old == null || Objects.equals(old.getDeleted(),1)) | snippet=new ValidateException("未找到报名信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L846
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L849 if (info == null || !Objects.equals(info.getType(),SignUpTypeEnum.ACTIVITY.getType())) | snippet=new ValidateException("未找到活动报名信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L850
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1616 if (signUpUser == null) | snippet=new ValidateException("未找到报名人员信息！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1617
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4082 if (answer == null) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4095 if (answerList.isEmpty()) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4104 if (pageAnswers.size() != 1) | snippet=new ValidateException("修改失败！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4109 if (answer == null) | snippet=new ValidateException("参数错误，未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4110
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L867 if (value != null) | snippet=new ValidateException("保存失败，计算得分异常！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4124
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L267 if (Objects.equals(info.getType(),SignUpTypeEnum.ACTIVITY.getType())) | snippet=AssertUtils.error(activity == null,"活动不存在！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L269
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2577 if (exist.getRegistrationStatus() >= 1) | snippet=new ValidateException("该手机号已报名此活动！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2578
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2580 if (exist.getRegistrationStatus() == -1) | snippet=new ValidateException("该手机号已报名活动，处于待审核状态，请前往-活动审核/对公转账页面处理！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2581
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2584 if (exist.getRegistrationStatus() == RegistrationStatusEnum.WAIT_PAY_AUDIT.getStatus()) | snippet=new ValidateException("该手机号已报名活动，对公转账待审核，请前往-对公转账页面处理！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2585
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4774 if (answer == null) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4775
- #15 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #16 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #17 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #18 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L867 if (value != null) | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #19 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #20 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #21 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ActivityUserServiceImpl | method=update(com.shy.db.entity.XhySignUpUser) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L842
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build()) | branch=L867 if (value != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#3 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1294 if (diff < 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1294 if (diff < 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1294 if (diff < 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#10 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=106 | reason=LLM 源码切片仅保留前 24/106 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134；branch=L867 if (value != null)
- 表 xhy_sign_user_tag ← operation=userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288；branch=L287 if (!addList.isEmpty())
- 表 xhy_sign_user_tag ← operation=userTagMapper.updateByExampleSelective(tag,example) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L299；branch=L293 if (!deleteIds.isEmpty())
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785；branch=L867 if (value != null)
- 表 xhy_sign_user_tag ← operation=userTagMapper.updateByExampleSelective(tag,example) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351；branch=L270 if (tagIds == null || tagIds.isEmpty())
- 表 xhy_user_attend ← operation=userAttendMapper.batchUpdateSelective(updates) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L92；branch=L91 if (!updates.isEmpty())
- 表 xhy_sign_up_user ← operation=signUpUserMapper.updateByPrimaryKeySelective(signUpUser) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 20 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaActivityUserController sig=update(com.shy.db.entity.XhySignUpUser) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L134-L144 incomingBranch=None
```java
 134:     @PostMapping("/update")
 135:     @Operation(summary="编辑活动")
 136:     public Object update(XhySignUpUser recode) {
 137:         if (recode.getId() == null) {
 138:             return ResponseUtil.badArgument();
 139:         }
 140: 
 141:         activityUserService.update(recode);
 142: 
 143:         return ResponseUtil.ok();
 144:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=update(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L841-L893 incomingBranch=None
```java
 841:     @Override
 842:     @Transactional(rollbackFor = Exception.class)
 843:     public Integer update(XhySignUpUser signUpUser) {
 844:         XhySignUpUser old = getById(signUpUser.getId());
 845:         if (old == null || Objects.equals(old.getDeleted(), 1)) {
 846:             throw new ValidateException("未找到报名信息！");
 847:         }
 848:         XhySignUpInfo info = signUpInfoService.getSignUpInfoById(old.getSuId());
 849:         if (info == null || !Objects.equals(info.getType(), SignUpTypeEnum.ACTIVITY.getType())) {
 850:             throw new ValidateException("未找到活动报名信息！");
 851:         }
 852:         signUpUser.setShId(old.getShId());
 853:         signUpUser.setSuId(old.getSuId());
 854:         signUpUser.setUserId(old.getUserId());
 855:         signUpUser.setMemberId(old.getMemberId());
 856:         if (signUpUser.getMobile() != null) {
 857:             signUpUserService.validUserMobile(signUpUser, 1);
 858:         }
 859:         Map<String, String> values = new HashMap<>();
 860:         values.put(StaticFieldPool.USERNAME.getFieldProperty(), signUpUser.getUsername());
 861:         values.put(StaticFieldPool.MOBILE.getFieldProperty(), signUpUser.getMobile());
 862:         values.put(StaticFieldPool.COMPANY_NAME.getFieldProperty(), signUpUser.getCompanyName());
 863:         values.put(StaticFieldPool.COMPANY_JOB.getFieldProperty(), signUpUser.getCompanyJob());
 864:         // 旧端只传核心属性，也必须同步本场答案，不能再写回用户档案。
 865:         for (XhyFormField field : formService.getFields(old.getShId(), info.getFormId(), false)) {
 866:             String value = values.get(field.getFieldProperty());
 867:             if (value != null) {
 868:                 SingleFieldAnswer answer = new SingleFieldAnswer();
 869:                 answer.setRecordId(old.getId());
 870:                 answer.setFieldId(field.getId());
 871:                 answer.setAnswers(Collections.singletonList(new FormAnswerItem(value)));
 872:                 formService.upsertSingleFieldAnswer(field, answer);
 873:             }
 874:         }
 875:         boolean companyChanged = signUpUser.getCompanyName() != null
 876:                 && !Objects.equals(StrUtil.trimToEmpty(old.getCompanyName()), StrUtil.trimToEmpty(signUpUser.getCompanyName()));
 877:         if (companyChanged) {
 878:             old.setCompanyName(signUpUser.getCompanyName());
 879:             signUpUserBasicService.fillRegistrationProfileSnapshot(info, Collections.singletonList(old));
 880:             signUpUser.setCompanyName(old.getCompanyName());
 881:         }
 882:         signUpUser.setCompanyId(old.getCompanyId());
 883:         signUpUser.setCompanyMemberId(old.getCompanyMemberId());
 884:         if (signUpUser.getUsername() != null) {
 885:             signUpUser.setFirstLetter(StrUtil.isBlank(signUpUser.getUsername()) ? "" : PinyinUtil.getFirstLetter(signUpUser.getUsername(), ""));
 886:         }
 887:         activityTagService.updateUserTag(signUpUser);
 888:         Integer updated = signUpUserService.updateById(signUpUser);
 889:         if (companyChanged) {
 890:             userAttendWriteService.updateRegistrationCompany(Collections.singletonList(signUpUser));
 891:         }
 892:         return updated;
 893:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityUserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1613-L1622 incomingBranch=None
```java
1613:     @Override
1614:     public XhySignUpUser getById(Long id) {
1615:         XhySignUpUser signUpUser = signUpUserService.getById(id);
1616:         if (signUpUser == null) {
1617:             throw new ValidateException("未找到报名人员信息！");
1618:         }
1619:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
1620:         signUpUser.setActivityId(signUpInfo.getSubjectId().intValue());
1621:         return signUpUser;
1622:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=validUserMobile(com.shy.db.entity.XhySignUpUser,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L664-L667 incomingBranch=L856 if (signUpUser.getMobile() != null)
```java
 664:     @Override
 665:     public void validUserMobile(XhySignUpUser signUpUser, int type) {
 666:         signUpRegistrationService.validUserMobile(signUpUser, type);
 667:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4073-L4137 incomingBranch=L867 if (value != null)
```java
4073:     @Override
4074:     @Transactional(rollbackFor = Exception.class)
4075:     public void upsertSingleFieldAnswer(XhyFormField field,SingleFieldAnswer fieldAnswer) {
4076:         // 客户端可能把展示文案「至今」原样写回（如开放接口读到展示值后提交），先按字段日期粒度还原成约定值
4077:         FormAnswerUtils.normalizePresentAnswers(fieldAnswer.getAnswers(), field.getParamType(), field.getFormParamLimit());
4078:         XhyFormAnswer answer;
4079:         if (fieldAnswer.getAnswerId() != null) {
4080:             // 按答案 id + 字段所属租户取回，禁止用客户端 answerId 改写其他协会答案
4081:             answer = answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(), field.getShId());
4082:             if (answer == null) {
4083:                 throw new ValidateException("未找到表单答案！");
4084:             }
4085:         } else {
4086:             Long formId = field.getFormId();
4087:             Long pageId = field.getPageId();
4088:             //如果是引用的字段，formId需要替换成引用字段的formId
4089:             //如果根据字段本身的formId没找到答案
4090:             List<XhyFormAnswer> answerList = getAnsByRecordId(formId, fieldAnswer.getRecordId());
4091:             if (answerList.isEmpty()) {
4092:                 //通过引用字段的formId再查一下
4093:                 XhyFormField rootField = getRootField(fieldAnswer.getFieldId());
4094:                 answerList = getAnsByRecordId(rootField.getFormId(), fieldAnswer.getRecordId());
4095:                 if (answerList.isEmpty()) {
4096:                     throw new ValidateException("未找到表单答案！");
4097:                 }
4098:                 pageId = rootField.getPageId();
4099:             }
4100:             //筛选出字段所在页的答案
4101:             Long finalPageId = pageId;
4102:             List<XhyFormAnswer> pageAnswers = answerList.stream().filter(e -> e.getPageId().equals(finalPageId))
4103:                     .collect(Collectors.toList());
4104:             if (pageAnswers.size() != 1) {
4105:                 throw new ValidateException("修改失败！");
4106:             }
4107:             answer = pageAnswers.get(0);
4108:         }
4109:         if (answer == null) {
4110:             throw new ValidateException("参数错误，未找到表单答案！");
4111:         }
4112:         fieldAnswer.setRecordId(answer.getRecordId());
4113: 
4114:         List<FormAnswerItem> oldAnswers = answer.getAnswer().get(field.getAnswerMapKey());
4115:         if (oldAnswers == null) {
4116:             oldAnswers = answer.getAnswer().getOrDefault(field.getId().toString(), new ArrayList<>());
4117:         }
4118:         //处理选项计数
4119:         dealOptionCounter(field, oldAnswers, fieldAnswer.getAnswers());
4120:         //处理得分
4121:         try {
4122:             dealAnswerScore(answer, oldAnswers, fieldAnswer.getAnswers(), field);
4123:         } catch (Exception e) {
4124:             throw new ValidateException("保存失败，计算得分异常！");
4125:         }
4126:         //处理统计字段
4127:         updateStatAns(field, fieldAnswer);
4128:         //处理跳题
4129:         dealJump(field, fieldAnswer.getAnswers(), answer, oldAnswers);
4130: 
4131:         //更新答案
4132:         answer.getAnswer().put(field.getAnswerMapKey(), fieldAnswer.getAnswers());
4133:         answer.setUpdateTime(new Date());
4134:         answerMapper.updateByPrimaryKeySelective(answer);
4135: 
4136:         SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build());
4137:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=fillRegistrationProfileSnapshot(com.shy.db.entity.XhySignUpInfo,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L232-L290 incomingBranch=L877 if (companyChanged)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [9] role=service depth=2 class=com.shy.db.service.impl.ActivityTagServiceImpl sig=updateUserTag(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L267-L305 incomingBranch=None
```java
 267:     @Override
 268:     public void updateUserTag(XhySignUpUser signUpUser) {
 269:         List<Long> tagIds = signUpUser.getTagIds();
 270:         if (tagIds == null || tagIds.isEmpty()) {
 271:             deleteUserTagBySignUserId(signUpUser.getId());
 272:         } else {
 273:             Date now = new Date();
 274:             List<XhySignUserTag> exist = getSignUserTagBySignUserId(signUpUser.getId());
 275:             Set<Long> existTagIds = exist.stream().map(XhySignUserTag::getTagId).collect(Collectors.toSet());
 276:             //需要新增的标签
 277:             List<XhySignUserTag> addList = tagIds.stream().filter(e -> e != null && !existTagIds.contains(e)).map(e -> {
 278:                 XhySignUserTag tag = new XhySignUserTag();
 279:                 tag.setTagId(e);
 280:                 tag.setShId(signUpUser.getShId());
 281:                 tag.setId(SequenceUtils.getLongSequence());
 282:                 tag.setSignUserId(signUpUser.getId());
 283:                 tag.setCreateTime(now);
 284:                 tag.setUpdateTime(now);
 285:                 return tag;
 286:             }).collect(Collectors.toList());
 287:             if (!addList.isEmpty()) {
 288:                 userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
 289:             }
 290:             //需要删除的标签
 291:             List<Long> deleteIds = exist.stream().filter(e -> !tagIds.contains(e.getTagId()))
 292:                     .map(XhySignUserTag::getId).collect(Collectors.toList());
 293:             if (!deleteIds.isEmpty()) {
 294:                 ZPExample example = new ZPExample(XhySignUserTag.class);
 295:                 example.and().andIn("id", deleteIds);
 296:                 XhySignUserTag tag = new XhySignUserTag();
 297:                 tag.setDeleted(true);
 298:                 tag.setUpdateTime(now);
 299:                 userTagMapper.updateByExampleSelective(tag, example);
 300:             }
 301:         }
 302:         //冗余排序最靠前的tag
 303:         Long minTagId = getMinTagId(tagIds);
 304:         signUpUser.setTagId(minTagId);
 305:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=updateById(com.shy.db.entity.XhySignUpUser) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L124-L127 incomingBranch=None
```java
 124:     @Override
 125:     public Integer updateById(XhySignUpUser signUpUser) {
 126:         return signUpUserBasicService.updateById(signUpUser);
 127:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.UserAttendWriteServiceImpl sig=updateRegistrationCompany(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L95-L99 incomingBranch=L889 if (companyChanged)
```java
  95:     @Override
  96:     public void updateRegistrationCompany(List<XhySignUpUser> signUpUsers) {
  97:         // 写实现下沉到 UserAttendRegistrationWriteSupport（#4049 断环：SignUpFormServiceImpl 直调该支撑）
  98:         userAttendRegistrationWriteSupport.updateRegistrationCompany(signUpUsers);
  99:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L144-L147 incomingBranch=None
```java
 144:     @Override
 145:     public XhySignUpUser getById(Long id) {
 146:         return signUpUserBasicService.getById(id);
 147:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.SignUpRegistrationServiceImpl sig=validUserMobile(com.shy.db.entity.XhySignUpUser,int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2573-L2592 incomingBranch=L856 if (signUpUser.getMobile() != null)
```java
2573:     @Override
2574:     public void validUserMobile(XhySignUpUser signUpUser, int type) {
2575:         XhySignUpUser exist = getActUserByMobile(signUpUser.getShId(), signUpUser.getSuId(), signUpUser.getMobile());
2576:         if (exist != null && !exist.getId().equals(signUpUser.getId())) {
2577:             if (exist.getRegistrationStatus() >= 1) {
2578:                 throw new ValidateException("该手机号已报名此活动！");
2579:             }
2580:             if (exist.getRegistrationStatus() == -1) {
2581:                 throw new ValidateException("该手机号已报名活动，处于待审核状态，请前往-活动审核/对公转账页面处理！");
2582:             }
2583:             // 对公待复核(4)不能走下面的软删逻辑：会顶掉用户正在等财务确认到账的报名单
2584:             if (exist.getRegistrationStatus() == RegistrationStatusEnum.WAIT_PAY_AUDIT.getStatus()) {
2585:                 throw new ValidateException("该手机号已报名活动，对公转账待审核，请前往-对公转账页面处理！");
2586:             }
2587:             //其余状态直接删除
2588:             exist.setDeleted(1);
2589:             exist.setUpdateTime(new Date());
2590:             signUpUserBasicService.updateById(exist);
2591:         }
2592:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=other depth=3 class=com.shy.common.util.FormAnswerUtils sig=normalizePresentAnswers(java.util.List,java.lang.String,com.shy.common.entity.FormParamLimit) file=xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L75-L88 incomingBranch=L867 if (value != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272 incomingBranch=L4079 else !(fieldAnswer.getAnswerId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getRootField(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-L2669 incomingBranch=L4091 if (answerList.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309 incomingBranch=L867 if (value != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealAnswerScore(com.shy.db.entity.XhyFormAnswer,java.util.List,java.util.List,com.shy.db.entity.XhyFormField) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4279-L4305 incomingBranch=L867 if (value != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=updateStatAns(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4757-L4786 incomingBranch=L867 if (value != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealJump(com.shy.db.entity.XhyFormField,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4139-L4157 incomingBranch=L867 if (value != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=3 class=com.shy.db.service.impl.CompanyServiceImpl sig=getIdMapByCompanyNames(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L103-L106 incomingBranch=L877 if (companyChanged)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.db.service.impl.MemberServiceImpl sig=getByCompanyIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L459-L462 incomingBranch=L877 if (companyChanged)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=component depth=3 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=getSignUpInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40 incomingBranch=L267 if (Objects.equals(info.getType(),SignUpTypeEnum.ACTIVITY.getType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
