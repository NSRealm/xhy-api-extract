# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::27ce3a5b025edadc`
- routeId: `27ce3a5b025edadc`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/mms/practitioner/updateSingleFieldAns`
- resolvedPath: `/mms/practitioner/updateSingleFieldAns`
- controller: `MmsPractitionerController`
- handlerSignature: `com.shy.mms.controller.MmsPractitionerController#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java`
- handlerSummary: 编辑单个字段答案
- authLevel: `bearer_token_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| singleFieldAnswer | body | com.shy.common.dto.SingleFieldAnswer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（13 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L898`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L900`、`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L902`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type_ref, xhy_company, xhy_form_answer, xhy_form_field, xhy_practitioner, xhy_practitioner_registration, xhy_user
- tablesWritten: <unknown>, xhy_form_answer, xhy_user

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_practitioner_registration | operation=registrationMapper.selectByPrimaryKey(singleFieldAnswer.getRecordId()) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L897 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.selectByPrimaryKey(registration.getPractitionerId()) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L899 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByPrimaryKey(fieldId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=actorTypeRefMapper.selectByPrimaryKey(refId) | branch=L903 if (formField.getRefId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L907 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166 | via=dao-method-heuristic
- #6 | kind=write | sqlOp=UPDATE | table=<unknown> | operation=answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer) | branch=L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) | branch=L4079 if (fieldAnswer.getAnswerId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081 | via=dao-method-heuristic
- #11 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(answer) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L4079 else !(fieldAnswer.getAnswerId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773 | via=dao-method-heuristic
- #14 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(answer) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #15 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801 | via=dao-method-heuristic
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(registration == null,"未找到登记记录！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L898
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(practitioner == null,"未找到从业信息！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L900
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formField == null,"未找到字段信息！") | ev=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L902
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L167 if (user != null) | snippet=new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}",user.getUsername(),user.getCompanyName()) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(field == null,"字段不存在") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4718 if (outerModify && (bizFields().contains(field.getFieldProperty()) || checkFields().contains(field.getFi...) | snippet=new ValidateException("调用错误！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4720
- #7 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L4722 if (isUserEdit && !field.getEditable()) | snippet=new BizException("该字段无法修改！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4723
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L4725 if (isUserEdit && StaticFieldPool.userEditForbidden(field.getFieldProperty())) | snippet=new BizException("信息无法修改！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4726
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4082 if (answer == null) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4095 if (answerList.isEmpty()) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4104 if (pageAnswers.size() != 1) | snippet=new ValidateException("修改失败！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4109 if (answer == null) | snippet=new ValidateException("参数错误，未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4110
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("保存失败，计算得分异常！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4124
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4774 if (answer == null) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4775
- #16 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #17 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #18 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #19 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #20 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #21 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.PractitionerFormServiceImpl | method=updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer) | evidence=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L895
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,boolean,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4709
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build()) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136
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
- kind=SQL_WRITE_TARGET_UNRESOLVED | severity=warning | reason=SET 的目标列无法全部绑定到具体表。 | samples=[{'callSite': 'xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744'}, {'callSite': 'xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36'}]
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=72 | reason=LLM 源码切片仅保留前 24/72 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 <unknown> ← operation=answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744；branch=L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty()))
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577；branch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 8 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsPractitionerController sig=updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer) file=xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java#L103-L108 incomingBranch=None
```java
 103:     @PostMapping("updateSingleFieldAns")
 104:     @Operation(summary = "编辑单个字段答案")
 105:     public Object updateSingleFieldAns(@RequestBody SingleFieldAnswer singleFieldAnswer){
 106:         practitionerService.updateSingleFieldAns(singleFieldAnswer);
 107:         return ResponseUtil.ok();
 108:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PractitionerServiceImpl sig=updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L291-L294 incomingBranch=None
```java
 291:     @Override
 292:     public void updateSingleFieldAns(SingleFieldAnswer singleFieldAnswer) {
 293:         practitionerFormService.updateSingleFieldAns(singleFieldAnswer);
 294:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PractitionerFormServiceImpl sig=updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerFormServiceImpl.java#L893-L915 incomingBranch=None
```java
 893:     @Override
 894:     @OpLogAnnotation(UPDATE_PRACTITIONER_FIELD)
 895:     @Transactional(rollbackFor = Exception.class)
 896:     public void updateSingleFieldAns(SingleFieldAnswer singleFieldAnswer) {
 897:         XhyPractitionerRegistration registration = registrationMapper.selectByPrimaryKey(singleFieldAnswer.getRecordId());
 898:         AssertUtils.error(registration == null, "未找到登记记录！");
 899:         XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(registration.getPractitionerId());
 900:         AssertUtils.error(practitioner == null, "未找到从业信息！");
 901:         XhyFormField formField = formService.getFieldById(singleFieldAnswer.getFieldId());
 902:         AssertUtils.error(formField == null, "未找到字段信息！");
 903:         if (formField.getRefId() > 0) {
 904:             // 主体 id 归属在关联表（关联行与从业记录共享 id）
 905:             XhyActorTypeRef actorTypeRef = actorTypeRefService.getById(practitioner.getId());
 906:             singleFieldAnswer.setRecordId(actorTypeRef == null ? null : actorTypeRef.getSubjectId());
 907:             if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) {
 908:                 userService.checkMobileWithId(formField.getShId(),singleFieldAnswer.getAnswers().get(0).getAnswer(), singleFieldAnswer.getRecordId());
 909:             }
 910:             if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) {
 911:                 userService.bindingCompany(formField.getShId(), singleFieldAnswer.getRecordId(), singleFieldAnswer.getAnswers().get(0).getAnswer(), false);
 912:             }
 913:         }
 914:         formService.updateSingleFieldAns(singleFieldAnswer, true, false);
 915:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldById(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3468-L3471 incomingBranch=None
```java
3468:     @Override
3469:     public XhyFormField getFieldById(Long fieldId) {
3470:         return fieldMapper.selectByPrimaryKey(fieldId);
3471:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ActorTypeRefServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L40-L43 incomingBranch=L903 if (formField.getRefId() > 0)
```java
  40:     @Override
  41:     public XhyActorTypeRef getById(Long refId) {
  42:         return refId == null ? null : actorTypeRefMapper.selectByPrimaryKey(refId);
  43:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L247-L250 incomingBranch=L907 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty()))
```java
 247:     @Override
 248:     public void checkMobileWithId(Integer shId, String mobile, Long id) {
 249:         userWriteService.checkMobileWithId(shId, mobile, id);
 250:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=bindingCompany(java.lang.Integer,java.lang.Long,java.lang.String,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L221-L224 incomingBranch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))
```java
 221:     @Override
 222:     public void bindingCompany(Integer shId, Long userId, String companyName, boolean authStatus) {
 223:         userWriteService.bindingCompany(shId, userId, companyName, authStatus);
 224:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,boolean,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4708-L4712 incomingBranch=None
```java
4708:     @Override
4709:     @Transactional(rollbackFor = Exception.class)
4710:     public void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, boolean outerModify) {
4711:         updateSingleFieldAns(fieldAnswer, isUserEdit, outerModify, null);
4712:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.UserWriteServiceImpl sig=checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L158-L170 incomingBranch=L907 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty()))
```java
 158:     @Override
 159:     public void checkMobileWithId(Integer shId, String mobile, Long excludeUserId) {
 160:         ZPExample example = new ZPExample(XhyUser.class);
 161:         Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("mobile", mobile)
 162:                 .andEqualTo("deleted", 0);
 163:         if (excludeUserId != null) {
 164:             criteria.andNotEqualTo("id", excludeUserId);
 165:         }
 166:         XhyUser user = userMapper.selectByExampleLimitOne(example);
 167:         if (user != null) {
 168:             throw new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}", user.getUsername(), user.getCompanyName());
 169:         }
 170:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.UserWriteServiceImpl sig=bindingCompany(java.lang.Integer,java.lang.Long,java.lang.String,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L259-L270 incomingBranch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))
```java
 259:     @Override
 260:     public void bindingCompany(Integer shId, Long userId, String companyName, boolean authStatus) {
 261:         XhyUser update = new XhyUser();
 262:         update.setId(userId);
 263:         update.setShId(shId);
 264:         update.setCompanyName(companyName);
 265:         XhyUser old = userQueryService.getById(userId);
 266:         if (old != null) {
 267:             update.setCompanyId(old.getCompanyId());
 268:         }
 269:         bindUserCompany(update, authStatus);
 270:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,boolean,boolean,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4714-L4746 incomingBranch=None
```java
4714:     @Override
4715:     public void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, boolean outerModify, Integer shId) {
4716:         XhyFormField field = shId == null ? getFieldById(fieldAnswer.getFieldId()) : getFieldById(fieldAnswer.getFieldId(), shId);
4717:         AssertUtils.error(field == null, "字段不存在");
4718:         if (outerModify && (bizFields().contains(field.getFieldProperty()) ||
4719:                 checkFields().contains(field.getFieldProperty()))) {
4720:             throw new ValidateException("调用错误！");
4721:         }
4722:         if (isUserEdit && !field.getEditable()) {
4723:             throw new BizException("该字段无法修改！");
4724:         }
4725:         if (isUserEdit && StaticFieldPool.userEditForbidden(field.getFieldProperty())) {
4726:             throw new BizException("信息无法修改！");
4727:         }
4728:         //修改表单答案
4729:         upsertSingleFieldAnswer(field, fieldAnswer);
4730:         //修改实体表数据
4731:         StaticFieldPool staticField = PROPERTY_MAP.get(field.getFieldProperty());
4732:         //如果字段没有属性值说明是自定义字段
4733:         if (staticField == null || StaticFieldPool.ignoreTableField().contains(field.getFieldProperty())) {
4734:             return;
4735:         }
4736:         //修改实体表数据
4737:         String answer = null;
4738:         if (!fieldAnswer.getAnswers().isEmpty()) {
4739:             FormAnswerItem answerItem = fieldAnswer.getAnswers().get(0);
4740:             answer = StringUtils.isNotBlank(answerItem.getBizValue()) && StaticFieldPool.updateBizValue().contains(staticField.getFieldProperty())
4741:                     ? answerItem.getBizValue() : answerItem.getAnswer();
4742:         }
4743:         if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) {
4744:             answerMapper.updateSingleColumnById(field.getShId(), staticField, fieldAnswer.getRecordId(), answer);
4745:         }
4746:     }
```

### [12] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [13] role=service depth=5 class=com.shy.db.service.impl.UserWriteServiceImpl sig=bindUserCompany(com.shy.db.entity.XhyUser,java.lang.Boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L575-L578 incomingBranch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))
```java
 575:     private void bindUserCompany(XhyUser user, Boolean authStatus) {
 576:         applyCompanyId(user, resolveCompanyId(user.getShId(), user.getCompanyName()), authStatus);
 577:         userMapper.updateByPrimaryKeySelective(user);
 578:     }
```

### [14] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481 incomingBranch=None
```java
3473:     @Override
3474:     public XhyFormField getFieldById(Long fieldId, Integer shId) {
3475:         if (fieldId == null || shId == null) {
3476:             return null;
3477:         }
3478:         ZPExample example = new ZPExample(XhyFormField.class);
3479:         example.or().andEqualTo("id", fieldId).andEqualTo("shId", shId);
3480:         return fieldMapper.selectByExampleLimitOne(example);
3481:     }
```

### [15] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4073-L4137 incomingBranch=None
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

### [16] role=service depth=6 class=com.shy.db.service.impl.UserWriteServiceImpl sig=applyCompanyId(com.shy.db.entity.XhyUser,java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L622-L630 incomingBranch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))
```java
 622:     private void applyCompanyId(XhyUser user, Long companyId, boolean authStatus) {
 623:         if (companyId == null) {
 624:             user.setCompanyId(0L);
 625:             user.setAuthStatus(false);
 626:         } else if (!Objects.equals(user.getCompanyId(), companyId)) {
 627:             user.setCompanyId(companyId);
 628:             user.setAuthStatus(authStatus);
 629:         }
 630:     }
```

### [17] role=service depth=6 class=com.shy.db.service.impl.UserWriteServiceImpl sig=resolveCompanyId(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L614-L620 incomingBranch=L910 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty()))
```java
 614:     private Long resolveCompanyId(Integer shId, String companyName) {
 615:         if (StringUtils.isBlank(companyName)) {
 616:             return null;
 617:         }
 618:         XhyCompany company = getExistByCompanyName(shId, companyName);
 619:         return company == null ? null : company.getId();
 620:     }
```

### [18] role=other depth=6 class=com.shy.common.util.FormAnswerUtils sig=normalizePresentAnswers(java.util.List,java.lang.String,com.shy.common.entity.FormParamLimit) file=xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L75-L88 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=6 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272 incomingBranch=L4079 else !(fieldAnswer.getAnswerId() != null)
```java
1267:     private List<XhyFormAnswer> getAnsByRecordId(Long formId, Long recordId) {
1268:         ZPExample example = new ZPExample(XhyFormAnswer.class);
1269:         example.or().andEqualTo("formId", formId).andEqualTo("recordId", recordId)
1270:                 .andEqualTo("deleted", 0);
1271:         return answerMapper.selectByExample(example);
1272:     }
```

### [20] role=service depth=6 class=com.shy.db.service.impl.FormServiceImpl sig=getRootField(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-L2669 incomingBranch=L4091 if (answerList.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=6 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=6 class=com.shy.db.service.impl.FormServiceImpl sig=dealAnswerScore(com.shy.db.entity.XhyFormAnswer,java.util.List,java.util.List,com.shy.db.entity.XhyFormField) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4279-L4305 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=6 class=com.shy.db.service.impl.FormServiceImpl sig=updateStatAns(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4757-L4786 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.FormServiceImpl sig=dealJump(com.shy.db.entity.XhyFormField,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4139-L4157 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
