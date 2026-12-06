# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::64ddce6bafbf77f0`
- routeId: `64ddce6bafbf77f0`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/pay_notify/refund/notify`
- resolvedPath: `/admin/pay_notify/refund/notify`
- controller: `AdminPayNotifyController`
- handlerSignature: `com.shy.admin.controller.AdminPayNotifyController#refundNotify(javax.servlet.http.HttpServletRequest)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java`
- handlerSummary: 退款回调
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| request | framework | javax.servlet.http.HttpServletRequest | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（10 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_user, zp_pay_mch, zp_pay_notify
- tablesWritten: xhy_form_answer, xhy_pay_log, zp_invoice_record, zp_pay_notify

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1740 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_pay_mch | operation=payMchMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L76 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=xhy_pay_log | operation=payLogMapper.insertSelective(payLog) | branch=L382 if (payLog == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=write | sqlOp=DML | table=xhy_pay_log | operation=payLogMapper.updateByPrimaryKeySelective(payLog) | branch=L387 if (payLog != null && payLog.getStatus() == 0) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #5 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) | branch=L484 if (requestBo.getRefundSuccess()) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #6 | kind=write | sqlOp=DML | table=zp_invoice_record | operation=invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord) | branch=L377 if (!isPart) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #7 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=xhyGlobalConfigMapper.selectByPrimaryKey(shId) | branch=L265 if (needUpdateForm) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L265 if (needUpdateForm) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #13 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #15 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #16 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #17 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #18 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L3260 if (updateUserInfo) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | snippet=new ValidateException("当前用户已经提交退款申请， 请勿重复提交") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018
- #2 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L128 if (CollUtil.isEmpty(businessInfos)) | snippet=new ValidateException("发票信息保存失败，无效的税号！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L133 if (businessInfo == null) | snippet=new ValidateException("发票信息保存失败，发票抬头错误！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.pay.handler.AbstractPayHandler | method=doRefund(com.shy.db.entity.TkPayNotify) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L360
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(Constants.REFUND_KEY + subjectId) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2017
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.REFUND_KEY + subjectId,"1",3600) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2023
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=hasKey | snippet=redisTemplate.hasKey(key) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#13 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221
- ev#14 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#15 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#16 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#17 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#18 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#19 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#20 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#21 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#22 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=72 | reason=LLM 源码切片仅保留前 24/72 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_pay_log ← operation=payLogMapper.insertSelective(payLog) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037；branch=L382 if (payLog == null)
- 表 xhy_pay_log ← operation=payLogMapper.updateByPrimaryKeySelective(payLog) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1991；branch=L387 if (payLog != null && payLog.getStatus() == 0)
- 表 zp_pay_notify ← operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459；branch=L484 if (requestBo.getRefundSuccess())
- 表 zp_invoice_record ← operation=invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L269；branch=L377 if (!isPart)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 16 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminPayNotifyController sig=refundNotify(javax.servlet.http.HttpServletRequest) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L462-L494 incomingBranch=None
```java
 462:     @PostMapping("refund/notify")
 463:     @Operation(summary = "退款回调")
 464:     public Object refundNotify(HttpServletRequest request) throws IOException {
 465:         PayNotifyRequestBo requestBo = payNotifyRequestParserChain.parseRefund(request, wxPayProperties.getMchKey());
 466:         if (requestBo == null) {
 467:             logger.error("退款回调未解析到参数");
 468:             return null;
 469:         }
 470:         String outTradeNo = requestBo.getOutTradeNo();
 471:         logger.info("退款订单号：{}", outTradeNo);
 472:         TkPayNotify notify = payNotifyService.getByTradeNo(outTradeNo);
 473:         if (notify == null) {
 474:             logger.error("退款订单号未查询到数据：{}", outTradeNo);
 475: 
 476:             return requestBo.getFailMsg();
 477:         }
 478:         if (Objects.equals(notify.getRefundStatus(), RefundStatusEnum.REFUND_SUCCESS.getStatus())) {
 479:             // 幂等：退款已成功（refund_status=3）直接回执成功，避免渠道重试重复执行业务落地。
 480:             // 原判据是 pay_status=-1（只有全额退款成功才会顺带置 -1），改为按退款状态判定，语义归位。
 481:             return requestBo.getSuccessMsg();
 482:         }
 483: 
 484:         if (requestBo.getRefundSuccess()) {
 485:             AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
 486:             payHandler.doRefund(notify);
 487: 
 488:             logger.info("退款回调成功，订单号：{}", outTradeNo);
 489:             return requestBo.getSuccessMsg();
 490:         }
 491: 
 492:         logger.info("退款回调失败，订单号：{},退款状态：{}", outTradeNo, requestBo.getResultCode());
 493:         return requestBo.getFailMsg();
 494:     }
```

### [2] role=component depth=1 class=com.shy.db.pay.context.PayNotifyRequestParserChain sig=parseRefund(javax.servlet.http.HttpServletRequest,java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/context/PayNotifyRequestParserChain.java#L66-L81 incomingBranch=None
```java
  66:     public PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) throws IOException {
  67:         Map<String, String> requestParams = this.parsers.get(0).getRequestData(request);
  68:         log.info("======退款回调参数：{}", requestParams);
  69:         for (PayNotifyRequestParser parser : this.parsers) {
  70:             PayNotifyRequestBo requestBo = null;
  71:             try {
  72:                 requestBo = parser.parseRefund(request, mchKey);
  73:             } catch (Exception e) {
  74:                 log.info("退款尝试解析回调参数失败：{}", parser.getClass().getSimpleName(), e);
  75:             }
  76:             if (requestBo != null) {
  77:                 return requestBo;
  78:             }
  79:         }
  80:         return null;
  81:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getByTradeNo(java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1736-L1741 incomingBranch=None
```java
1736:     @Override
1737:     public TkPayNotify getByTradeNo(String tradeNo) {
1738:         ZPExample example = new ZPExample(TkPayNotify.class);
1739:         example.or().andEqualTo("outTradeNo", tradeNo).andEqualTo("deleted", 0);
1740:         return payNotifyMapper.selectByExampleLimitOne(example);
1741:     }
```

### [4] role=component depth=1 class=com.shy.db.pay.context.PayHandlerContext sig=getPayHandler(int) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/context/PayHandlerContext.java#L46-L49 incomingBranch=L484 if (requestBo.getRefundSuccess())
```java
  46:     public AbstractPayHandler getPayHandler(int orderType) {
  47:         //报名相关的处理器统一使用signUpPayHandler处理
  48:         return map.get(signMap.getOrDefault(orderType, orderType));
  49:     }
```

### [5] role=other depth=1 class=com.shy.db.pay.handler.AbstractPayHandler sig=doRefund(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L360-L364 incomingBranch=L484 if (requestBo.getRefundSuccess())
```java
 360:     @Transactional(rollbackFor = Exception.class)
 361:     public void doRefund(TkPayNotify notify) {
 362:         refund(notify);
 363:         updateRefundStatus(notify, payNotifyService, false, null);
 364:     }
```

### [6] role=component depth=2 class=com.shy.db.pay.parser.impl.FuiouPayNotifyRequestParser sig=parseRefund(javax.servlet.http.HttpServletRequest,java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/parser/impl/FuiouPayNotifyRequestParser.java#L95-L135 incomingBranch=None
```java
  95:     @Override
  96:     public PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) throws IOException {
  97:         log.info("=====开始尝试----微信支付(富友2.6)退款回调请求解析");
  98: 
  99:         Map<String, String> params = readJsonParams(request);
 100:         if (params == null || params.isEmpty()) {
 101:             return null;
 102:         }
 103:         if (!params.containsKey("refund_result")) {
 104:             return null;
 105:         }
 106: 
 107:         // 退款回调验签
 108:         String mchntCd = params.get("mchnt_cd");
 109:         if (StringUtils.isBlank(mchntCd)) {
 110:             log.error("富友退款回调缺少mchnt_cd");
 111:             return null;
 112:         }
 113:         TkPayMch payMch = payMchService.getByMchId(mchntCd);
 114:         if (payMch == null) {
 115:             log.error("富友退款回调未找到商户信息，mchntCd:{}", mchntCd);
 116:             return null;
 117:         }
 118: 
 119:         String sign = params.get("sign");
 120:         if (!verifySign(params, sign, payMch.getMchKey(), FuiouPayUtil.REFUND_NOTIFY_SIGN_ORDER)) {
 121:             log.error("富友退款回调验签失败，请求签名：{}", sign);
 122:             return null;
 123:         }
 124: 
 125:         String outTradeNo = params.get("order_no");
 126:         String refundResult = params.get("refund_result");
 127:         // refund_result: 1-退款成功, 2-退款失败, 0-未处理
 128:         String resultCode = "1".equals(refundResult) ? "SUCCESS" : "FAIL";
 129: 
 130:         return PayNotifyRequestBo.builder()
 131:                 .type(1)
 132:                 .resultCode(resultCode)
 133:                 .outTradeNo(outTradeNo)
 134:                 .build();
 135:     }
```

### [7] role=component depth=2 class=com.shy.db.pay.parser.impl.HuaXiaPayNotifyRequestParser sig=parseRefund(javax.servlet.http.HttpServletRequest,java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/parser/impl/HuaXiaPayNotifyRequestParser.java#L46-L49 incomingBranch=None
```java
  46:     @Override
  47:     public PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) throws IOException {
  48:         return null;
  49:     }
```

### [8] role=other depth=2 class=com.shy.db.pay.handler.AbstractPayHandler sig=refund(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L358-L358 incomingBranch=L484 if (requestBo.getRefundSuccess())
```java
 358:     public abstract void refund(TkPayNotify notify);
```

### [9] role=other depth=2 class=com.shy.db.pay.handler.AbstractPayHandler sig=updateRefundStatus(com.shy.db.entity.TkPayNotify,com.shy.db.service.PayNotifyService,boolean,com.shy.db.entity.XhyPayLog) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L368-L396 incomingBranch=L484 if (requestBo.getRefundSuccess())
```java
 368:     /**
 369:      * 退款成功后更新订单退款状态与流水。
 370:      *
 371:      * @param isPart 报名单是否还有报名人员，false 表示整单退完，按全额退款口径收尾
 372:      * @param payLog 本次退款已落库的流水（部分退款必传，渠道退款单号就是 payLog.id）；
 373:      *               全额退款入口没有预建流水，传 null
 374:      */
 375:     protected void updateRefundStatus(TkPayNotify notify, PayNotifyService payNotifyService, boolean isPart, XhyPayLog payLog) {
 376:         notify.setRefundStatus(isPart ? RefundStatusEnum.PART_REFUND.getStatus() : RefundStatusEnum.REFUND_SUCCESS.getStatus());
 377:         if (!isPart) {
 378:             //全额退款：金额、支付状态、发票按整单口径收尾
 379:             notify.setRefundFee(notify.getTotalFee());
 380:             notify.setPayStatus(-1);
 381:             payNotifyService.updateInvoiceStatus(notify);
 382:             if (payLog == null) {
 383:                 //全额退款入口（refund → doRefund）没有预建流水，退款成功后补一条
 384:                 payNotifyService.createPayLog(notify.getShId(), notify.getId(), notify.getTotalFee(), null, 1, 2);
 385:             }
 386:         }
 387:         if (payLog != null && payLog.getStatus() == 0) {
 388:             //部分退款入口已为本次退款建过流水（0=处理中），这里只置成功；
 389:             //不能再按整单金额补一条，否则退到最后一人时同一笔钱会记两次
 390:             payLog.setStatus(1);
 391:             payNotifyService.updatePayLog(payLog);
 392:         }
 393:         notify.setRefundTime(new Date());
 394:         notify.setUpdateTime(new Date());
 395:         payNotifyService.updateById(notify);
 396:     }
```

### [10] role=component depth=3 class=com.shy.db.pay.parser.impl.FuiouPayNotifyRequestParser sig=readJsonParams(javax.servlet.http.HttpServletRequest) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/parser/impl/FuiouPayNotifyRequestParser.java#L158-L176 incomingBranch=None
```java
 158:     /**
 159:      * 从request body读取JSON参数
 160:      */
 161:     private Map<String, String> readJsonParams(HttpServletRequest request) {
 162:         Map<String, String[]> parameterMap = request.getParameterMap();
 163:         if (CollUtil.isEmpty(parameterMap)) {
 164:             return null;
 165:         }
 166: 
 167:         Map<String, String> params = new LinkedHashMap<>();
 168:         for (String key : parameterMap.keySet()) {
 169:             String[] value = parameterMap.get(key);
 170:             params.put(key, value != null && value.length > 0 ? value[0] : "");
 171:         }
 172: 
 173:         log.info("富友回调原始JSON报文：{}", params);
 174: 
 175:         return params;
 176:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.PayMchServiceImpl sig=getByMchId(java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L72-L77 incomingBranch=None
```java
  72:     @Override
  73:     public TkPayMch getByMchId(String mchId) {
  74:         ZPExample example = new ZPExample(TkPayMch.class);
  75:         example.or().andEqualTo("mchId", mchId).andEqualTo("deleted", 0);
  76:         return payMchMapper.selectByExampleLimitOne(example);
  77:     }
```

### [12] role=component depth=3 class=com.shy.db.pay.parser.impl.FuiouPayNotifyRequestParser sig=verifySign(java.util.Map,java.lang.String,java.lang.String,java.lang.String[]) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/parser/impl/FuiouPayNotifyRequestParser.java#L137-L156 incomingBranch=None
```java
 137:     /**
 138:      * MD5验签：按指定字段顺序重新计算签名，与回调sign比对
 139:      */
 140:     private boolean verifySign(Map<String, String> params, String receivedSign,
 141:                                String mchntKey, String[] signOrder) {
 142:         if (StringUtils.isBlank(receivedSign) || StringUtils.isBlank(mchntKey)) {
 143:             return false;
 144:         }
 145:         // 用signOrder中的字段重新计算签名
 146:         Map<String, String> signParams = new LinkedHashMap<>();
 147:         for (String key : signOrder) {
 148:             signParams.put(key, params.getOrDefault(key, ""));
 149:         }
 150:         String computedSign = FuiouPayUtil.md5Sign(signParams, mchntKey, signOrder);
 151:         boolean match = computedSign.equalsIgnoreCase(receivedSign);
 152:         if (!match) {
 153:             log.warn("富友验签不匹配，计算值：{}，收到值：{}", computedSign, receivedSign);
 154:         }
 155:         return match;
 156:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=updateInvoiceStatus(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1475-L1484 incomingBranch=L377 if (!isPart)
```java
1475:     @Override
1476:     public void updateInvoiceStatus(TkPayNotify notify) {
1477:         if (notify.getInvoiceId() == null || notify.getInvoiceId() <= 0) {
1478:             return;
1479:         }
1480:         ZpInvoiceRecord invoiceRecord = new ZpInvoiceRecord();
1481:         invoiceRecord.setId(notify.getInvoiceId());
1482:         invoiceRecord.setStatus(-1);
1483:         invoiceService.updateById(invoiceRecord,false);
1484:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=createPayLog(java.lang.Integer,java.lang.Integer,java.math.BigDecimal,java.util.List,int,int) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2012-L2039 incomingBranch=L382 if (payLog == null)
```java
2012:     @Override
2013:     public XhyPayLog createPayLog(Integer shId, Integer pyId, BigDecimal totalFee, List<Long> subjectIds, int status, int type) {
2014:         //校验用户是否已经提交退款申请
2015:         if(status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)){
2016:             for(Long subjectId : subjectIds){
2017:                 if(redisUtil.hasKey(Constants.REFUND_KEY + subjectId)){
2018:                     throw new ValidateException("当前用户已经提交退款申请， 请勿重复提交");
2019:                 }
2020:             }
2021:             //加锁
2022:             for(Long subjectId : subjectIds){
2023:                 redisUtil.set(Constants.REFUND_KEY + subjectId, "1", 3600);
2024:             }
2025:         }
2026: 
2027:         XhyPayLog payLog = new XhyPayLog();
2028:         payLog.setId(SequenceUtils.getLongSequence());
2029:         payLog.setPayNotifyId(pyId);
2030:         payLog.setShId(shId);
2031:         payLog.setTotalFee(totalFee);
2032:         if (CollUtil.isNotEmpty(subjectIds)) {
2033:             payLog.setPartSubjectIds(StringUtils.join(subjectIds, ","));
2034:         }
2035:         payLog.setStatus(status);
2036:         payLog.setType(type);
2037:         payLogMapper.insertSelective(payLog);
2038:         return payLog;
2039:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=updatePayLog(com.shy.db.entity.XhyPayLog) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1989-L1992 incomingBranch=L387 if (payLog != null && payLog.getStatus() == 0)
```java
1989:     @Override
1990:     public void updatePayLog(XhyPayLog payLog) {
1991:         payLogMapper.updateByPrimaryKeySelective(payLog);
1992:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=updateById(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L456-L460 incomingBranch=L484 if (requestBo.getRefundSuccess())
```java
 456:     @Override
 457:     public void updateById(TkPayNotify payNotify) {
 458:         payNotify.setUpdateTime(new Date());
 459:         payNotifyMapper.updateByPrimaryKeySelective(payNotify);
 460:     }
```

### [17] role=other depth=4 class=com.shy.db.pay.util.FuiouPayUtil sig=md5Sign(java.util.Map,java.lang.String,java.lang.String[]) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/FuiouPayUtil.java#L82-L98 incomingBranch=None
```java
  82:     /**
  83:      * MD5竖线拼接签名（UTF-8）
  84:      * @param params   参数字典
  85:      * @param mchntKey 商户密钥
  86:      * @param keyOrder 字段拼接顺序
  87:      * @return 32位小写MD5
  88:      */
  89:     public static String md5Sign(Map<String, String> params, String mchntKey, String[] keyOrder) {
  90:         StringBuilder raw = new StringBuilder();
  91:         for (String key : keyOrder) {
  92:             raw.append(params.getOrDefault(key, ""));
  93:             raw.append("|");
  94:         }
  95:         raw.append(mchntKey);
  96:         log.debug("富友签名原文：{}", raw);
  97:         return Md5Util.encoder32ByMd5(raw.toString());
  98:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.InvoiceServiceImpl sig=updateById(com.shy.db.entity.ZpInvoiceRecord,boolean) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L263-L270 incomingBranch=L377 if (!isPart)
```java
 263:     @Override
 264:     public void updateById(ZpInvoiceRecord invoiceRecord, boolean needUpdateForm) {
 265:         if(needUpdateForm){
 266:             dealFormAnswer(invoiceRecord);
 267:         }
 268:         invoiceRecord.setUpdateTime(new Date());
 269:         invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord);
 270:     }
```

### [19] role=other depth=4 class=com.shy.common.util.RedisUtil sig=hasKey(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82 incomingBranch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))
```java
  68:     /**
  69:      * 判断key是否存在
  70:      *
  71:      * @param key 键
  72:      * @return true 存在 false不存在
  73:      */
  74:     public boolean hasKey(String key) {
  75:         try {
  76:             return redisTemplate.hasKey(key);
  77:         } catch (Exception e) {
  78:             return false;
  79:         } finally {
  80:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
  81:         }
  82:     }
```

### [20] role=other depth=4 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L382 if (payLog == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=5 class=com.shy.common.util.Md5Util sig=encoder32ByMd5(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/Md5Util.java#L32-L54 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.InvoiceServiceImpl sig=dealFormAnswer(com.shy.db.entity.ZpInvoiceRecord) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L103-L137 incomingBranch=L265 if (needUpdateForm)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=5 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174 incomingBranch=L186 else !(time > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
