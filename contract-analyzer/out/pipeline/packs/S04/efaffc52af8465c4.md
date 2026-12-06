# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::efaffc52af8465c4`
- routeId: `efaffc52af8465c4`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/mms/pay/invoiceInfo`
- resolvedPath: `/mms/pay/invoiceInfo`
- controller: `MmsPayController`
- handlerSignature: `com.shy.mms.controller.MmsPayController#invoiceInfo(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java`
- handlerSummary: 查询支付单发票信息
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
| pyId | query | java.lang.Integer | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 6 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L320`、`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L360`、`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L366`
  - responses[6].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L320`、`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L360`、`xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L366`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_global_form_config, zp_invoice_record, zp_pay_notify
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByPrimaryKey(notifyId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_invoice_record | operation=invoiceRecordMapper.selectByPrimaryKey(invoiceId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L193 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=zp_invoice_record | operation=invoiceRecordMapper.selectByPrimaryKeyWithTenant(invoiceId,shId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L194 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L195 if (record != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L195 if (record != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L195 if (record != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(notify == null || Objects.equals(notify.getDeleted(),1) || !Objects.equals(notify.getShId(),shId) || !Objects.equals(notify.getUserId(),userId... | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L320
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(principal == null || principal.getShId() == null,"未找到当前登录协会！") | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L360
- #3 | type=com.shy.common.exception.NeedLoginException | via=throw | status=200 | branch=L365 if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) | snippet=new NeedLoginException() | ev=xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L366

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 4 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.mms.controller.MmsPayController sig=invoiceInfo(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L230-L239 incomingBranch=None
```java
 230:     @GetMapping("invoiceInfo")
 231:     @Operation(summary = "查询支付单发票信息")
 232:     public Object invoiceInfo(@RequestParam Integer pyId, @LoginInfo XhyPrincipal principal) {
 233:         // 只读查询不强求已支付到账，允许对公待审核随单查看开票信息，与微信端一致。
 234:         TkPayNotify notify = requireUserPayNotify(pyId, principal);
 235:         if (notify.getInvoiceId() == null || notify.getInvoiceId() == 0) {
 236:             return ResponseUtil.ok();
 237:         }
 238:         return ResponseUtil.ok(invoiceService.getByIdWithForm(notify.getInvoiceId()));
 239:     }
```

### [2] role=controller depth=1 class=com.shy.mms.controller.MmsPayController sig=requireUserPayNotify(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L316-L325 incomingBranch=None
```java
 316:     private TkPayNotify requireUserPayNotify(Integer payId, XhyPrincipal principal) {
 317:         Integer shId = requirePrincipalShId(principal);
 318:         Long userId = requirePrincipalUserId(principal);
 319:         TkPayNotify notify = payNotifyService.getById(payId);
 320:         AssertUtils.error(notify == null || Objects.equals(notify.getDeleted(), 1)
 321:                         || !Objects.equals(notify.getShId(), shId)
 322:                         || !Objects.equals(notify.getUserId(), userId),
 323:                 "未找到当前用户的支付单！");
 324:         return notify;
 325:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.InvoiceServiceImpl sig=getByIdWithForm(java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L185-L188 incomingBranch=None
```java
 185:     @Override
 186:     public ZpInvoiceRecord getByIdWithForm(Long invoiceId) {
 187:         return getByIdWithForm(invoiceId, null);
 188:     }
```

### [4] role=controller depth=2 class=com.shy.mms.controller.MmsPayController sig=requirePrincipalShId(com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L359-L362 incomingBranch=None
```java
 359:     private Integer requirePrincipalShId(XhyPrincipal principal) {
 360:         AssertUtils.error(principal == null || principal.getShId() == null, "未找到当前登录协会！");
 361:         return principal.getShId();
 362:     }
```

### [5] role=controller depth=2 class=com.shy.mms.controller.MmsPayController sig=requirePrincipalUserId(com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/mms/controller/MmsPayController.java#L364-L369 incomingBranch=None
```java
 364:     private Long requirePrincipalUserId(XhyPrincipal principal) {
 365:         if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) {
 366:             throw new NeedLoginException();
 367:         }
 368:         return principal.getUserId();
 369:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491 incomingBranch=None
```java
 488:     @Override
 489:     public TkPayNotify getById(Integer notifyId) {
 490:         return payNotifyMapper.selectByPrimaryKey(notifyId);
 491:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.InvoiceServiceImpl sig=getByIdWithForm(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L190-L206 incomingBranch=None
```java
 190:     @Override
 191:     public ZpInvoiceRecord getByIdWithForm(Long invoiceId, Integer shId) {
 192:         ZpInvoiceRecord record = shId == null
 193:                 ? invoiceRecordMapper.selectByPrimaryKey(invoiceId)
 194:                 : invoiceRecordMapper.selectByPrimaryKeyWithTenant(invoiceId, shId);
 195:         if(record != null){
 196:             XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(record.getShId());
 197:             XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(record.getShId(), getFormId(record, formConfig), record.getId());
 198:             record.setInvoiceHeaderAnswer(answer);
 199:             record.setInvoiceReceiverAnswer(formService.getAnsByRecordIdLimitOne(record.getShId(), formConfig.getInvoiceReceiverForm(), record.getId()));
 200:             //兼容老数据
 201:             if(record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null){
 202:                 genInvoiceFormAnswer(record);
 203:             }
 204:         }
 205:         return record;
 206:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=L195 if (record != null)
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434 incomingBranch=L195 if (record != null)
```java
1430:     @Override
1431:     public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
1432:         // 实现已下沉到 FormQueryService（mapper-only + 字段只读支撑），此处保留对外方法做转发（#4049）
1433:         return formQueryService.getAnsByRecordIdLimitOne(shId, formId, recordId);
1434:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.InvoiceServiceImpl sig=getFormId(com.shy.db.entity.ZpInvoiceRecord,com.shy.db.entity.XhyGlobalFormConfig) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L229-L232 incomingBranch=L195 if (record != null)
```java
 229:     public Long getFormId(ZpInvoiceRecord record, XhyGlobalFormConfig formConfig) {
 230:         return record.getInvoicingTo() == 1 ? formConfig.getInvoicePersonNormalForm() :
 231:                 (record.getSpecialTicket() ? formConfig.getInvoiceCompanySpecialForm() : formConfig.getInvoiceCompanyNormalForm());
 232:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.InvoiceServiceImpl sig=genInvoiceFormAnswer(com.shy.db.entity.ZpInvoiceRecord) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L208-L227 incomingBranch=L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)
```java
 208:     /**
 209:      * 为了兼容没有动态表单的老数据
 210:      */
 211:     private void genInvoiceFormAnswer(ZpInvoiceRecord record){
 212: 
 213:         //处理抬头
 214:         Integer shId = record.getShId();
 215:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 216:         Long formId = getFormId(record, formConfig);
 217:         XhyFormAnswer headAnswers = genInvoiceBySubjectType(record, shId, formId);
 218:         if(headAnswers != null){
 219:             record.setInvoiceHeaderAnswer(headAnswers);
 220:         }
 221: 
 222:         //处理接收人信息
 223:         XhyFormAnswer receiverAnswers = genInvoiceBySubjectType(record, shId, formConfig.getInvoiceReceiverForm());
 224:         if(receiverAnswers != null){
 225:             record.setInvoiceReceiverAnswer(receiverAnswers);
 226:         }
 227:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=L195 if (record != null)
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57 incomingBranch=L195 if (record != null)
```java
  41:     @Override
  42:     public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
  43:         // 与 FormServiceImpl#getAnsByRecordIdLimitOne 逐字一致（字段池表单取 poolForm，按创建时间倒序取一条）
  44:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
  45:         Long poolForm = formConfig.subjectPoolForm(formId);
  46: 
  47:         ZPExample example = new ZPExample(XhyFormAnswer.class);
  48:         example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andEqualTo("recordId", recordId)
  49:                 .andEqualTo("deleted", 0);
  50:         example.setOrderByClause("create_time desc");
  51:         XhyFormAnswer answer = answerMapper.selectByExampleLimitOne(example);
  52:         if (answer == null) {
  53:             return null;
  54:         }
  55:         answer.trans2Answers(formFieldReadSupport.getFormAllFields(shId, formId));
  56:         return answer;
  57:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.InvoiceServiceImpl sig=genInvoiceBySubjectType(com.shy.db.entity.ZpInvoiceRecord,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L234-L261 incomingBranch=L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)
```java
 234:     private XhyFormAnswer genInvoiceBySubjectType(ZpInvoiceRecord record, Integer shId, Long formId){
 235:         List<XhyFormField> questions = formService.getFields(shId, formId, false);
 236:         if(CommonUtil.collectionIsNotNull(questions)){
 237:             List<FormFieldBo> answers = new ArrayList<>();
 238:             for(XhyFormField question : questions){
 239:                 if(CommonUtil.isNotBlank(question.getFieldProperty())){
 240:                     FormFieldBo formAnswer = new FormFieldBo();
 241:                     formAnswer.setSortOrder(0);
 242:                     formAnswer.setId(question.getId());
 243:                     FormAnswerItem answerItem = new FormAnswerItem();
 244:                     if(ReflectUtil.hasField(ZpInvoiceRecord.class, question.getFieldProperty())){
 245:                         Object fieldValue = ReflectUtil.getFieldValue(record, question.getFieldProperty());
 246:                         answerItem.setAnswer(fieldValue == null ? "" : fieldValue.toString());
 247:                     }
 248:                     formAnswer.setAnswerItems(Collections.singletonList(answerItem));
 249:                     answers.add(formAnswer);
 250:                 }
 251:             }
 252:             XhyFormAnswer formAnswers = new XhyFormAnswer();
 253:             formAnswers.setAnswers(answers);
 254:             formAnswers.setShId(shId);
 255:             //todo
 256: //            formAnswers.setSubjectId(subjectId);
 257: //            formAnswers.setSubjectType(subjectType);
 258:             return formAnswers;
 259:         }
 260:         return null;
 261:     }
```

### [15] role=component depth=5 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=L195 if (record != null)
```java
  30:     /**
  31:      * 取表单的全部字段（含协会级 shId=0 的系统字段）；与原 FormServiceImpl#getFormAllFields 逐字一致
  32:      */
  33:     public List<XhyFormField> getFormAllFields(Integer shId, Long formId) {
  34:         ZPExample example = new ZPExample(XhyFormField.class);
  35:         example.or().andIn("shId", Arrays.asList(shId, 0)).andEqualTo("formId", formId);
  36:         List<XhyFormField> formFields = fieldMapper.selectByExample(example);
  37:         fillOptionCounter(formFields);
  38:         return formFields;
  39:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [17] role=component depth=6 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=L195 if (record != null)
```java
  41:     /**
  42:      * 回填选项计数（存 redis）；与原 FormServiceImpl#fillOptionCounter 逐字一致（异常静默吞掉）
  43:      */
  44:     public void fillOptionCounter(List<XhyFormField> formFields) {
  45:         try {
  46:             formFields.forEach(e -> {
  47:                 if (e.getCounterEnable() && e.getOption() != null) {
  48:                     e.getOption().forEach(a -> {
  49:                         Object count = redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":" + a.getId());
  50:                         a.setC(count != null ? Integer.parseInt(count.toString()) : null);
  51:                     });
  52:                 }
  53:             });
  54:         }catch (Exception ignored){
  55:         }
  56:     }
```

### [18] role=service depth=6 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [19] role=other depth=7 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=L47 if (e.getCounterEnable() && e.getOption() != null)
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

### [20] role=service depth=7 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=L201 if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null)
```java
  81:     @Override
  82:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow, Boolean hiddenSign) {
  83:         // 与 FormServiceImpl#getFields(4 参) 逐字一致
  84:         ZPExample example = new ZPExample(XhyFormField.class);
  85:         Example.Criteria criteria = example.or().andEqualTo("formId", formId).andEqualTo("shId", shId)
  86:                 .andEqualTo("deleted", 0);
  87:         if (onlyShow) {
  88:             criteria.andEqualTo("onShow", 1);
  89:         }
  90:         if(hiddenSign != null && hiddenSign){
  91:             criteria.andNotEqualTo("paramType", FormFieldTypeEnum.HAND_SIGN.getCode());
  92:         }
  93:         example.setOrderByClause("page_id,sort_order");
  94:         List<XhyFormField> formFields = fieldMapper.selectByExample(example);
  95:         formFieldReadSupport.fillOptionCounter(formFields);
  96: 
  97:         return formFields;
  98:     }
```
