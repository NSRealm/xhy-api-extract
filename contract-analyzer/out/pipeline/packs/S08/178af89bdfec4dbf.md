# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::178af89bdfec4dbf`
- routeId: `178af89bdfec4dbf`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/form/updateSingleFieldAns`
- resolvedPath: `/admin/form/updateSingleFieldAns`
- controller: `AdminFormController`
- handlerSignature: `com.shy.admin.controller.AdminFormController#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java`
- handlerSummary: 修改单个表单字段答案
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [aop.op-log] 用户/会员资料变更日志与联系人编辑校验（@OpLogAnnotation）；evidence: `xhy-api/src/main/java/com/shy/admin/aop/OpLogInterceptor.java#L24-L39`、`xhy-common/src/main/java/com/shy/common/annotation/OpLogAnnotation.java#L8-L30`、`xhy-api/src/main/java/com/shy/admin/aop/OpLogInterceptor.java#L24-L88`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserLogAsyncService.java#L70-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| fieldAnswer | body | com.shy.common.dto.SingleFieldAnswer | True |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（10 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4720`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4720`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field
- tablesWritten: <unknown>, xhy_form_answer

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByPrimaryKeyWithTenant(fieldId,shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=UPDATE | table=<unknown> | operation=answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer) | branch=L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByPrimaryKey(fieldId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480 | via=dao-method-heuristic
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) | branch=L4079 if (fieldAnswer.getAnswerId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081 | via=dao-method-heuristic
- #6 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(answer) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L4079 else !(fieldAnswer.getAnswerId() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773 | via=dao-method-heuristic
- #9 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(answer) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(fieldId == null || fieldMapper.selectByPrimaryKeyWithTenant(fieldId,shId) == null,"未找到字段信息！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(field == null,"字段不存在") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4718 if (outerModify && (bizFields().contains(field.getFieldProperty()) || checkFields().contains(field.getFi...) | snippet=new ValidateException("调用错误！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4720
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L4722 if (isUserEdit && !field.getEditable()) | snippet=new BizException("该字段无法修改！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4723
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L4725 if (isUserEdit && StaticFieldPool.userEditForbidden(field.getFieldProperty())) | snippet=new BizException("信息无法修改！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4726
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4082 if (answer == null) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4095 if (answerList.isEmpty()) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4104 if (pageAnswers.size() != 1) | snippet=new ValidateException("修改失败！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4109 if (answer == null) | snippet=new ValidateException("参数错误，未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4110
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("保存失败，计算得分异常！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4124
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L4774 if (answer == null) | snippet=new ValidateException("未找到表单答案！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4775
- #13 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #14 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #15 | type=com.shy.common.exception.BizException | via=throw | status=200 | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #16 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #17 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #18 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074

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
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=60 | reason=LLM 源码切片仅保留前 24/60 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 <unknown> ← operation=answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744；branch=L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty()))
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(answer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminFormController sig=updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L353-L362 incomingBranch=None
```java
 353:     @PostMapping("updateSingleFieldAns")
 354:     @Operation(summary="修改单个表单字段答案")
 355:     @Idempotent
 356:     @OpLogAnnotation(UPDATE_MEMBER_FIELD)
 357:     public Object updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer, @RequestShId Integer shId) {
 358:         formService.assertFieldTenant(fieldAnswer.getFieldId(), shId);
 359:         // 4 参重载会把登录租户传进答案更新，避免按客户端 answerId 改写其他协会答案
 360:         formService.updateSingleFieldAns(fieldAnswer, false, true, shId);
 361:         return ResponseUtil.ok();
 362:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=assertFieldTenant(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L335-L338 incomingBranch=None
```java
 335:     @Override
 336:     public void assertFieldTenant(Long fieldId, Integer shId) {
 337:         AssertUtils.error(fieldId == null || fieldMapper.selectByPrimaryKeyWithTenant(fieldId, shId) == null, "未找到字段信息！");
 338:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,boolean,boolean,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4714-L4746 incomingBranch=None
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

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldById(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3468-L3471 incomingBranch=None
```java
3468:     @Override
3469:     public XhyFormField getFieldById(Long fieldId) {
3470:         return fieldMapper.selectByPrimaryKey(fieldId);
3471:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldById(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481 incomingBranch=None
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

### [6] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4073-L4137 incomingBranch=None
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

### [7] role=other depth=3 class=com.shy.common.util.FormAnswerUtils sig=normalizePresentAnswers(java.util.List,java.lang.String,com.shy.common.entity.FormParamLimit) file=xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L75-L88 incomingBranch=None
```java
  75:     /**
  76:      * 回写归一：把客户端回传的展示文案「至今」还原成日期约定值（同一份答案里逐项处理）。
  77:      * 只处理日期字段，其它类型不动；判空后逐项替换，避免把「至今」当成日期文本落库。
  78:      */
  79:     public static void normalizePresentAnswers(List<FormAnswerItem> answerItems, String paramType, FormParamLimit limit) {
  80:         if (CollUtil.isEmpty(answerItems) || !FormFieldTypeEnum.DATE.getCode().equals(paramType)) {
  81:             return;
  82:         }
  83:         for (FormAnswerItem item : answerItems) {
  84:             if (item != null) {
  85:                 item.setAnswer(FormDateUtils.normalizePresentAnswer(item.getAnswer(), paramType, limit));
  86:             }
  87:         }
  88:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272 incomingBranch=L4079 else !(fieldAnswer.getAnswerId() != null)
```java
1267:     private List<XhyFormAnswer> getAnsByRecordId(Long formId, Long recordId) {
1268:         ZPExample example = new ZPExample(XhyFormAnswer.class);
1269:         example.or().andEqualTo("formId", formId).andEqualTo("recordId", recordId)
1270:                 .andEqualTo("deleted", 0);
1271:         return answerMapper.selectByExample(example);
1272:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getRootField(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-L2669 incomingBranch=L4091 if (answerList.isEmpty())
```java
2659:     @Override
2660:     public XhyFormField getRootField(Long fieldId) {
2661:         XhyFormField field = getFieldById(fieldId);
2662:         if (field.getRefId() > 0) {
2663:             XhyFormField refField = getFieldById(field.getRefId());
2664:             if (refField != null) {
2665:                 field = refField;
2666:             }
2667:         }
2668:         return field;
2669:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309 incomingBranch=None
```java
1282:     private void dealOptionCounter(XhyFormField field, List<FormAnswerItem> oldAnswers, List<FormAnswerItem> newAnswers) {
1283:         if (!field.getCounterEnable() || CollUtil.isEmpty(field.getOption())) {
1284:             return;
1285:         }
1286:         Map<String, Long> existMap = oldAnswers.stream().collect(Collectors.groupingBy(FormAnswerItem::getBizValue, Collectors.counting()));
1287:         Map<String, Long> newMap = newAnswers.stream().collect(Collectors.groupingBy(FormAnswerItem::getBizValue, Collectors.counting()));
1288:         //先校验数量再更新redis
1289:         for (FormOption formOption : field.getOption()) {
1290:             String key = Constants.FIELD_OPTION_COUNT + field.getId() + ":" + formOption.getId();
1291:             Long inc = existMap.getOrDefault(formOption.getId().toString(),0L);
1292:             Long dec = newMap.getOrDefault(formOption.getId().toString(), 0L) * -1;
1293:             long diff = inc + dec;
1294:             if (diff < 0) {
1295:                 Object count = redisUtil.get(key);
1296:                 AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0, "选项：" + formOption.getT() + "，数量已满！");
1297:             }
1298:         }
1299:         field.getOption().forEach(e -> {
1300:             String key = Constants.FIELD_OPTION_COUNT + field.getId() + ":" + e.getId();
1301:             Long inc = existMap.getOrDefault(e.getId().toString(),0L);
1302:             Long dec = newMap.getOrDefault(e.getId().toString(), 0L) * -1;
1303:             long diff = inc + dec;
1304:             if (diff != 0) {
1305:                 Long cur = redisUtil.incr(key, diff);
1306:                 log.info("=========选项：{},计数：{}", e.getT(), cur);
1307:             }
1308:         });
1309:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealAnswerScore(com.shy.db.entity.XhyFormAnswer,java.util.List,java.util.List,com.shy.db.entity.XhyFormField) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4279-L4305 incomingBranch=None
```java
4279:     private void dealAnswerScore(XhyFormAnswer answer, List<FormAnswerItem> oldAnswers, List<FormAnswerItem> newAnswers, XhyFormField field) {
4280:         if (Objects.equals(field.getBzType(), FormFieldBzTypeEnum.SCORE.getCode())) {
4281:             if (FormFieldTypeEnum.hasOption(field.getParamType())) {
4282:                 // 确保字段的选项列表不为空
4283:                 if (field.getOption() == null) {
4284:                     field.setOption(new ArrayList<>(0));
4285:                 }
4286:                 // 将字段的选项列表转换为T-V映射，用于快速查找得分值
4287:                 Map<String, Double> tvMap = field.getOption().stream().filter(o -> o.getV() != null)
4288:                         .collect(Collectors.toMap(e -> e.getId().toString(), FormOption::getV));
4289:                 // 对答案项的得分进行映射并累加
4290:                 Double oldScore = oldAnswers.stream().filter(item -> item != null && CommonUtil.isNotBlank(item.getAnswer()))
4291:                         .map(item -> tvMap.getOrDefault(item.getBizValue(), 0D))
4292:                         .reduce(Double::sum).orElse(0D);
4293:                 Double newScore = newAnswers.stream().filter(item -> item != null && CommonUtil.isNotBlank(item.getAnswer()))
4294:                         .map(item -> tvMap.getOrDefault(item.getBizValue(), 0D))
4295:                         .reduce(Double::sum).orElse(0D);
4296:                 answer.setScore(answer.getScore() - oldScore + newScore);
4297:             } else {
4298:                 Double oldScore = oldAnswers.stream().filter(Objects::nonNull).map(item -> Double.parseDouble(item.getAnswer()))
4299:                         .reduce(Double::sum).orElse(0D);
4300:                 Double newScore = newAnswers.stream().filter(Objects::nonNull).map(item -> Double.parseDouble(item.getAnswer()))
4301:                         .reduce(Double::sum).orElse(0D);
4302:                 answer.setScore(answer.getScore() - oldScore + newScore);
4303:             }
4304:         }
4305:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=updateStatAns(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4757-L4786 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealJump(com.shy.db.entity.XhyFormField,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4139-L4157 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=other depth=4 class=com.shy.common.util.FormDateUtils sig=normalizePresentAnswer(java.lang.String,java.lang.String,com.shy.common.entity.FormParamLimit) file=xhy-common/src/main/java/com/shy/common/util/FormDateUtils.java#L62-L71 incomingBranch=L84 if (item != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=other depth=4 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L1294 if (diff < 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=other depth=4 class=com.shy.common.util.RedisUtil sig=incr(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213 incomingBranch=L1304 if (diff != 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=recalcStatisticsFields(java.util.List,java.util.List,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4808-L4821 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=4 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=assembleAnswerMap() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L48-L142 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getSelectedOptionIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4159-L4171 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=clearJumpAnswers(com.shy.db.entity.XhyFormField,java.util.Set,com.shy.db.entity.XhyFormAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4173-L4212 incomingBranch=L4153 if (!removedOptions.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=5 class=com.shy.common.util.FormDateUtils sig=presentValue(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/FormDateUtils.java#L34-L45 incomingBranch=L84 if (item != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=mergeFieldDefsIntoAnswers(java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4788-L4806 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
