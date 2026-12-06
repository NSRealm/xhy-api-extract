# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::3ab3bebbf2095bc7`
- routeId: `3ab3bebbf2095bc7`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/pay/create`
- resolvedPath: `/admin/pay/create`
- controller: `AdminPayController`
- handlerSignature: `com.shy.admin.controller.AdminPayController#createOrder(com.shy.common.dto.ChamberOrderDto,java.lang.Long,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminPayController.java`
- handlerSummary: 创建订单
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| orderDto | body | com.shy.common.dto.ChamberOrderDto | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| shId | context | java.lang.Integer | False |  | tenant.shId |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（10 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1206`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1206`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_chamber_order, xhy_chamber_order_item, xhy_form_answer, xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_user, zp_chamber, zp_invoice_record
- tablesWritten: xhy_chamber_order, xhy_chamber_order_item, xhy_form_answer, zp_invoice_record

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_chamber_order | operation=orderMapper.insertSelective(order) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1228 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_chamber_order_item | operation=orderItemMapper.insertSelective(item) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L60 | via=InsertSelectiveMapper.insertSelective
- #3 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_chamber_order_item | operation=orderItemMapper.selectByExample(example) | branch=L589 if (order.getId() != null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L34 | via=SelectByExampleMapper.selectByExample
- #5 | kind=write | sqlOp=DML | table=zp_invoice_record | operation=invoiceRecordMapper.insertSelective(record) | branch=L1224 if (orderDto.isNeedInvoice()) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89 | via=InsertSelectiveMapper.insertSelective
- #6 | kind=read | sqlOp=SELECT | table=xhy_chamber_order | operation=orderMapper.getLastInvoiceInfo(shId) | branch=L1224 if (orderDto.isNeedInvoice()) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L543 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyChamberOrderMapper.xml#L182-188
- #7 | kind=read | sqlOp=SELECT | table=zp_invoice_record | operation=orderMapper.getLastInvoiceInfo(shId) | branch=L1224 if (orderDto.isNeedInvoice()) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L543 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyChamberOrderMapper.xml#L182-188
- #8 | kind=write | sqlOp=DML | table=xhy_chamber_order | operation=orderMapper.updateByPrimaryKeySelective(order) | branch=L624 if (order.getId() != null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L35 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=xhyGlobalConfigMapper.selectByPrimaryKey(shId) | branch=L1224 if (orderDto.isNeedInvoice()) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L1224 if (orderDto.isNeedInvoice()) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #15 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #17 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #18 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #19 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #20 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L3260 if (updateUserInfo) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1204 if (StringUtils.isBlank(orderDto.getInvoiceHeader()) || StringUtils.isBlank(orderDto.getMailAddress()) |...) | snippet=new ValidateException("发票必填项不能为空！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1206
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
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.OrderServiceImpl | method=insertOrder(com.shy.common.dto.ChamberOrderDto,java.lang.Long) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1201
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.InvoiceServiceImpl | method=addRecord(com.shy.db.entity.ZpInvoiceRecord) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L86
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230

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
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=63 | reason=LLM 源码切片仅保留前 24/63 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_chamber_order ← operation=orderMapper.insertSelective(order) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1228
- 表 xhy_chamber_order_item ← operation=orderItemMapper.insertSelective(item) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L60
- 表 zp_invoice_record ← operation=invoiceRecordMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89；branch=L1224 if (orderDto.isNeedInvoice())
- 表 xhy_chamber_order ← operation=orderMapper.updateByPrimaryKeySelective(order) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L35；branch=L624 if (order.getId() != null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 17 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminPayController sig=createOrder(com.shy.common.dto.ChamberOrderDto,java.lang.Long,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPayController.java#L65-L76 incomingBranch=None
```java
  65:     @PostMapping("create")
  66:     @Operation(summary = "创建订单")
  67:     public Object createOrder(@RequestBody ChamberOrderDto orderDto, @RequestUser Long userId,
  68:                               @RequestShId Integer shId) {
  69:         // 租户只取登录态，忽略请求体里的协会 ID，防止给其他协会建单
  70:         orderDto.setShId(shId);
  71:         //处理购买类型为新购还是续费
  72:         dealPurchaseType(orderDto);
  73:         //保存订单
  74:         XhyChamberOrder order = orderService.insertOrder(orderDto, userId);
  75:         return ResponseUtil.ok(order);
  76:     }
```

### [2] role=controller depth=1 class=com.shy.admin.controller.AdminPayController sig=dealPurchaseType(com.shy.common.dto.ChamberOrderDto) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPayController.java#L78-L89 incomingBranch=None
```java
  78:     /**
  79:      * 处理购买类型为新购还是续费：依据协会首次合同开始时间推断；未配置则留空，落库时默认续费。
  80:      */
  81:     private void dealPurchaseType(ChamberOrderDto orderDto) {
  82:         if (orderDto == null || orderDto.getPurchaseType() != null) {
  83:             return;
  84:         }
  85:         Integer purchaseType = chamberProductChargeService.resolvePurchaseTypeByFirstContractStart(orderDto.getShId());
  86:         if (purchaseType != null) {
  87:             orderDto.setPurchaseType(purchaseType);
  88:         }
  89:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.OrderServiceImpl sig=insertOrder(com.shy.common.dto.ChamberOrderDto,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L1200-L1243 incomingBranch=None
```java
1200:     @Override
1201:     @Transactional(rollbackFor = Exception.class)
1202:     public XhyChamberOrder insertOrder(ChamberOrderDto orderDto, Long userId) {
1203:         if (orderDto.isNeedInvoice()) {
1204:             if (StringUtils.isBlank(orderDto.getInvoiceHeader()) || StringUtils.isBlank(orderDto.getMailAddress())
1205:                     || StringUtils.isBlank(orderDto.getTaxNumber())) {
1206:                 throw new ValidateException("发票必填项不能为空！");
1207:             }
1208:         }
1209:         Integer firstGoodsId = orderDto.getGoodsId().get(0);
1210:         GoodsEnum.GoodsInfo goodsEnum = GoodsEnum.getByGoodsId(String.valueOf(firstGoodsId));
1211: 
1212:         XhyChamberOrder order = new XhyChamberOrder();
1213:         order.setShId(orderDto.getShId());
1214:         order.setOrderSn(String.valueOf(SequenceUtils.getLongSequence()));
1215:         order.setOrderType(goodsEnum.getType());
1216:         order.setAdminId(userId);
1217:         order.setTotalFee(goodsEnum.getGoodsPrice());
1218:         order.setSubjectId(orderDto.getActivityId());
1219:         order.setPayStatus(0);
1220:         order.setNote(orderDto.getNote());
1221:         order.setPayType(2);
1222:         order.setPurchaseType(orderDto.getPurchaseType() != null ? orderDto.getPurchaseType() : 2);
1223:         //添加开票信息
1224:         if (orderDto.isNeedInvoice()) {
1225:             initInvoiceRecord(order, orderDto, XhyCompanyEnum.WUHAN);
1226:         }
1227: 
1228:         orderMapper.insertSelective(order);
1229: 
1230:         //创建订单明细
1231:         XhyChamberOrderItem item = new XhyChamberOrderItem();
1232:         item.setOrderId(order.getId());
1233:         item.setGoodsId(firstGoodsId);
1234:         item.setGoodsName(goodsEnum.getGoodsName());
1235:         item.setBuyNum(BigDecimal.ONE);
1236:         item.setTotalFee(goodsEnum.getGoodsPrice());
1237:         item.setGoodsPrice(goodsEnum.getGoodsPrice());
1238:         item.setCreateTime(new Date());
1239:         item.setUpdateTime(new Date());
1240:         orderItemService.insertBatch(Collections.singletonList(item));
1241: 
1242:         return order;
1243:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ChamberProductChargeServiceImpl sig=resolvePurchaseTypeByFirstContractStart(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberProductChargeServiceImpl.java#L65-L77 incomingBranch=None
```java
  65:     @Override
  66:     public Integer resolvePurchaseTypeByFirstContractStart(Integer shId) {
  67:         if (shId == null) {
  68:             return null;
  69:         }
  70:         TkChamber chamber = chamberService.findById(shId);
  71:         if (chamber == null || chamber.getFirstContractStartTime() == null) {
  72:             return null;
  73:         }
  74:         Date start = DateUtil.beginOfDay(chamber.getFirstContractStartTime());
  75:         Date deadline = DateUtil.endOfDay(DateUtil.offset(start, DateField.YEAR, 1));
  76:         return new Date().compareTo(deadline) <= 0 ? 1 : 2;
  77:     }
```

### [5] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [6] role=service depth=2 class=com.shy.db.service.impl.OrderServiceImpl sig=initInvoiceRecord(com.shy.db.entity.XhyChamberOrder,com.shy.common.dto.ChamberOrderDto,com.shy.db.enums.XhyCompanyEnum) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L577-L629 incomingBranch=L1224 if (orderDto.isNeedInvoice())
```java
 577:     /**
 578:      * 根据订单信息初始化发票信息
 579:      *
 580:      * @param order
 581:      * @param orderDto
 582:      * @param companyEnum
 583:      * @return
 584:      */
 585:     private ZpInvoiceRecord initInvoiceRecord(XhyChamberOrder order, ChamberOrderDto orderDto, XhyCompanyEnum companyEnum){
 586:         ZpInvoiceRecord record = new ZpInvoiceRecord();
 587: 
 588:         Integer goodsIdForName = null;
 589:         if (order.getId() != null) {
 590:             List<XhyChamberOrderItem> items = orderItemService.listByOrderId(order.getId());
 591:             if (CollUtil.isNotEmpty(items)) {
 592:                 goodsIdForName = items.get(0).getGoodsId();
 593:             }
 594:         } else if (orderDto != null && CollUtil.isNotEmpty(orderDto.getGoodsId())) {
 595:             goodsIdForName = orderDto.getGoodsId().get(0);
 596:         }
 597:         if (goodsIdForName != null) {
 598:             GoodsEnum goodsEnum = GoodsEnum.getGoodsInfoWithNoException(goodsIdForName);
 599:             if (goodsEnum != null) {
 600:                 record.setGoodsName(goodsEnum.getTaxGoodName());
 601:             }
 602:         }
 603:         record.setId(SequenceUtils.getLongSequence());
 604:         record.setShId(companyEnum.getId());
 605:         record.setType((byte)2);
 606:         record.setInvoiceValue(order.getTotalFee().setScale(2, RoundingMode.HALF_EVEN));
 607:         record.setStatus(InvoiceStatusEnum.TODO.getInvoiceStatus());
 608:         //设置开票对象
 609:         record.setInvoicingTo(InvoiceToEnum.ASSOCIATION.getKey());
 610:         //取上一次提交发票记录 填充税号、发票抬头、注册地址、邮箱、手机号、开户行、银行账号
 611:         buildInvoiceByLast(order.getShId(), record);
 612:         //以前端传入为准
 613:         if (orderDto != null) {
 614:             record.setInvoiceHeader(orderDto.getInvoiceHeader());
 615:             record.setTaxNumber(orderDto.getTaxNumber());
 616:             record.setInvoiceRemark(orderDto.getInvoiceRemark());
 617:             record.setMailAddress(orderDto.getMailAddress());
 618:         }
 619:         //保存发票记录对象
 620:         invoiceService.addRecord(record);
 621: 
 622:         //更新订单信息
 623:         order.setInvoiceRecordId(record.getId());
 624:         if (order.getId() != null) {
 625:             updateOrder(order, false);
 626:         }
 627: 
 628:         return record;
 629:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.OrderItemServiceImpl sig=insertBatch(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L51-L62 incomingBranch=None
```java
  51:     @Override
  52:     public void insertBatch(List<XhyChamberOrderItem> items) {
  53:         if (items == null || items.isEmpty()) {
  54:             return;
  55:         }
  56:         Date now = new Date();
  57:         for (XhyChamberOrderItem item : items) {
  58:             item.setCreateTime(now);
  59:             item.setUpdateTime(now);
  60:             orderItemMapper.insertSelective(item);
  61:         }
  62:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ChamberServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113 incomingBranch=None
```java
 110:     @Override
 111:     public TkChamber findById(Integer shId) {
 112:         return chamberMapper.selectByPrimaryKey(shId);
 113:     }
```

### [9] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [10] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.OrderItemServiceImpl sig=listByOrderId(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderItemServiceImpl.java#L26-L35 incomingBranch=L589 if (order.getId() != null)
```java
  26:     @Override
  27:     public List<XhyChamberOrderItem> listByOrderId(Integer orderId) {
  28:         if (orderId == null) {
  29:             return Collections.emptyList();
  30:         }
  31:         ZPExample example = new ZPExample(XhyChamberOrderItem.class);
  32:         example.or().andEqualTo("orderId", orderId);
  33:         example.setOrderByClause("id ASC");
  34:         return orderItemMapper.selectByExample(example);
  35:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.OrderServiceImpl sig=buildInvoiceByLast(java.lang.Integer,com.shy.db.entity.ZpInvoiceRecord) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L631-L652 incomingBranch=L1224 if (orderDto.isNeedInvoice())
```java
 631:     /**
 632:      * 取上一次提交发票记录 填充税号、发票抬头、注册地址、邮箱、手机号、开户行、银行账号
 633:      * @param orderShId
 634:      * @param record
 635:      * @return
 636:      */
 637:     @Override
 638:     public void buildInvoiceByLast(Integer orderShId, ZpInvoiceRecord record){
 639:         ZpInvoiceRecord lastInvoiceInfo = getLastInvoiceInfo(orderShId);
 640:         if(lastInvoiceInfo != null){
 641:             record.setTaxNumber(lastInvoiceInfo.getTaxNumber());
 642:             record.setInvoiceHeader(lastInvoiceInfo.getInvoiceHeader());
 643:             record.setRegisterPlace(lastInvoiceInfo.getRegisterPlace());
 644:             record.setMailAddress(lastInvoiceInfo.getMailAddress());
 645:             record.setEmail(lastInvoiceInfo.getEmail());
 646:             record.setBank(lastInvoiceInfo.getBank());
 647:             record.setBankAccount(lastInvoiceInfo.getBankAccount());
 648:             record.setContactMobile(lastInvoiceInfo.getContactMobile());
 649:             record.setContactUser(lastInvoiceInfo.getContactUser());
 650:             record.setCompanyPhone(lastInvoiceInfo.getCompanyPhone());
 651:         }
 652:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.InvoiceServiceImpl sig=addRecord(com.shy.db.entity.ZpInvoiceRecord) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L85-L90 incomingBranch=L1224 if (orderDto.isNeedInvoice())
```java
  85:     @Override
  86:     @Transactional(rollbackFor = Exception.class)
  87:     public void addRecord(ZpInvoiceRecord record) {
  88:         dealFormAnswer(record);
  89:         invoiceRecordMapper.insertSelective(record);
  90:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.OrderServiceImpl sig=updateOrder(com.shy.db.entity.XhyChamberOrder,boolean) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L125-L130 incomingBranch=L624 if (order.getId() != null)
```java
 125:     @Override
 126:     public void updateOrder(XhyChamberOrder order, boolean isPaid) {
 127:         // 实现已下沉到 OrderWriteSupport（只依赖 orderMapper），此处保留对外方法做转发：
 128:         // InvoiceServiceImpl 改为直接依赖支撑类，从而断开 OrderService ⇄ InvoiceService 循环依赖（#4049 环4）
 129:         orderWriteSupport.updateOrder(order, isPaid);
 130:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.OrderServiceImpl sig=getLastInvoiceInfo(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/OrderServiceImpl.java#L536-L544 incomingBranch=L1224 if (orderDto.isNeedInvoice())
```java
 536:     /**
 537:      * 获取最后一条开票信息
 538:      * @param shId 开票的协会id
 539:      * @return
 540:      */
 541:     @Override
 542:     public ZpInvoiceRecord getLastInvoiceInfo(Integer shId){
 543:         return orderMapper.getLastInvoiceInfo(shId);
 544:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.InvoiceServiceImpl sig=dealFormAnswer(com.shy.db.entity.ZpInvoiceRecord) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L103-L137 incomingBranch=L1224 if (orderDto.isNeedInvoice())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=component depth=4 class=com.shy.db.service.support.OrderWriteSupport sig=updateOrder(com.shy.db.entity.XhyChamberOrder,boolean) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/support/OrderWriteSupport.java#L26-L36 incomingBranch=L624 if (order.getId() != null)
```java
  26:     /**
  27:      * 更新订单：已支付时补支付状态与支付时间，并刷新更新时间（与原 OrderServiceImpl#updateOrder 等价）
  28:      */
  29:     public void updateOrder(XhyChamberOrder order, boolean isPaid) {
  30:         if (isPaid) {
  31:             order.setPayStatus(1);
  32:             order.setPayTime(new Date());
  33:         }
  34:         order.setUpdateTime(new Date());
  35:         orderMapper.updateByPrimaryKeySelective(order);
  36:     }
```

### [18] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=L1224 if (orderDto.isNeedInvoice())
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [19] role=service depth=5 class=com.shy.db.service.impl.InvoiceServiceImpl sig=getFormId(com.shy.db.entity.ZpInvoiceRecord,com.shy.db.entity.XhyGlobalFormConfig) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L229-L232 incomingBranch=L106 if (record.getInvoiceHeaderAnswer() != null)
```java
 229:     public Long getFormId(ZpInvoiceRecord record, XhyGlobalFormConfig formConfig) {
 230:         return record.getInvoicingTo() == 1 ? formConfig.getInvoicePersonNormalForm() :
 231:                 (record.getSpecialTicket() ? formConfig.getInvoiceCompanySpecialForm() : formConfig.getInvoiceCompanyNormalForm());
 232:     }
```

### [20] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264 incomingBranch=L106 if (record.getInvoiceHeaderAnswer() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldPropertyAnswer(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1436-L1442 incomingBranch=L106 if (record.getInvoiceHeaderAnswer() != null)
```java
1436:     @Override
1437:     public Map<String, String> getFieldPropertyAnswer(List<FormFieldBo> answers) {
1438:         List<Long> fieldIds = answers.stream().map(FormFieldBo::getId).collect(Collectors.toList());
1439:         Map<Long, XhyFormField> fieldMap = getFieldByIds(fieldIds);
1440: 
1441:         return getFieldPropertyAnswer(answers, fieldMap);
1442:     }
```

### [22] role=other depth=5 class=com.shy.common.util.ReflectUtils sig=setProps(java.util.Map,java.lang.Object[]) file=xhy-common/src/main/java/com/shy/common/util/ReflectUtils.java#L33-L72 incomingBranch=L106 if (record.getInvoiceHeaderAnswer() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.chamber.spi.ChamberConfigReadSpiImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29 incomingBranch=L1224 if (orderDto.isNeedInvoice())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=5 class=com.shy.common.util.CompanyInfoQuery sig=searchByCompanyName(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/CompanyInfoQuery.java#L33-L64 incomingBranch=L126 if (globalConfig != null && globalConfig.getInvoiceHeaderCheck() && record.getInvoicingTo() == 2 && Stri...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
