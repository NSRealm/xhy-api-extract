# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a8c2ce61cfc8f35a`
- routeId: `a8c2ce61cfc8f35a`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/pay_notify/reject`
- resolvedPath: `/admin/pay_notify/reject`
- controller: `AdminPayNotifyController`
- handlerSignature: `com.shy.admin.controller.AdminPayNotifyController#reject(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java`
- handlerSummary: 驳回修改
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [aop.admin-operate-log] 管理员操作审计日志（@AdminOperateLog / @OperateLogParam）；evidence: `xhy-common/src/main/java/com/shy/common/interceptor/OperateLog/AdminOperateLogInterceptor.java#L37-L69`、`xhy-common/src/main/java/com/shy/common/annotation/AdminOperateLog.java#L18-L22`、`xhy-common/src/main/java/com/shy/common/annotation/OperateLogParam.java#L16-L19`、`xhy-common/src/main/java/com/shy/common/enums/AdminOperateEnum.java#L12-L81`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| notifyId | queryOrForm | java.lang.Integer | True |  |  |
| tips | queryOrForm | java.lang.String | False |  |  |
| note | queryOrForm | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1423`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1426`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1423`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1426`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_user, zp_chamber, zp_login, zp_pay_notify, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_user_message, zp_pay_notify

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=UPDATE | table=zp_pay_notify | operation=payNotifyMapper.rejectIfNotPaid(notifyId,tips,note) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1428 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L367-378 | dynamicTags=if/set
- #2 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByPrimaryKeyWithTenant(notifyId,shId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L498 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByPrimaryKey(notifyId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L1431 if (notify.getUserId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | branch=L1431 if (notify.getUserId() != null) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | branch=L1431 if (notify.getUserId() != null) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #8 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | branch=L1431 if (notify.getUserId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | branch=L1431 if (notify.getUserId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #11 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L1431 if (notify.getUserId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L503 if (getByIdAndShId(notifyId,shId) == null) | snippet=new BizException(456,"未找到支付订单！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L504
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1422 if (notify == null) | snippet=new ValidateException("支付信息有误！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1423
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(Objects.equals(notify.getDeleted(),1),"订单已删除，不能驳回！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1426
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(rows == 0,"订单已到账，不能驳回！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1429
- #5 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L1431 if (notify.getUserId() != null) | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | branch=L1431 if (notify.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | branch=L1431 if (notify.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1431 if (notify.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1431 if (notify.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1431 if (notify.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1431 if (notify.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1431 if (notify.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=38 | reason=LLM 源码切片仅保留前 24/38 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_pay_notify ← operation=payNotifyMapper.rejectIfNotPaid(notifyId,tips,note) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1428
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 8 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminPayNotifyController sig=reject(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L668-L682 incomingBranch=None
```java
 668:     @PostMapping("reject")
 669:     @AdminOperateLog(AdminOperateEnum.OFFLINE_PAY_AUDIT)
 670:     @Operation(summary = "驳回修改", parameters = {
 671:             @Parameter(name = "notifyId", description = "支付记录id"),
 672:             @Parameter(name = "tips", description = "驳回理由"),
 673:             @Parameter(name = "note", description = "备注")
 674:     })
 675:     public Object reject(@RequestShId Integer shId,
 676:                          @OperateLogParam @RequestParam Integer notifyId,
 677:                          @RequestParam(required = false) String tips,
 678:                          @RequestParam(required = false) String note) {
 679:         payNotifyService.validatePayNotify(notifyId, shId);
 680:         payNotifyService.reject(notifyId, tips, note);
 681:         return ResponseUtil.ok();
 682:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=validatePayNotify(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L501-L506 incomingBranch=None
```java
 501:     @Override
 502:     public void validatePayNotify(Integer notifyId, Integer shId) {
 503:         if (getByIdAndShId(notifyId, shId) == null) {
 504:             throw new BizException(456, "未找到支付订单！");
 505:         }
 506:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=reject(java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1413-L1434 incomingBranch=None
```java
1413:     /**
1414:      * 驳回修改
1415:      * @param notifyId 支付记录id
1416:      * @param tips 驳回理由
1417:      * @param note 备注
1418:      */
1419:     @Override
1420:     public void reject(Integer notifyId, String tips, String note) {
1421:         TkPayNotify notify = getById(notifyId);
1422:         if(notify == null){
1423:             throw new ValidateException("支付信息有误！");
1424:         }
1425:         // 已删除的订单已不在待审核范围，直接拦住，避免驳回后又被报名侧逻辑引用
1426:         AssertUtils.error(Objects.equals(notify.getDeleted(), 1), "订单已删除，不能驳回！");
1427:         // 已到账的订单不允许改支付状态：条件更新保证并发下也不会被驳回成「对公转账驳回」
1428:         int rows = payNotifyMapper.rejectIfNotPaid(notifyId, tips, note);
1429:         AssertUtils.error(rows == 0, "订单已到账，不能驳回！");
1430:         //给用户发通知
1431:         if (notify.getUserId() != null) {
1432:             subscribeTemplateService.push(notify.getShId(), notify.getUserId(), notifyId.longValue(), SystemMessageTypeEnum.PAY_NOTIFY_REJECT, null, null);
1433:         }
1434:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getByIdAndShId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L493-L499 incomingBranch=None
```java
 493:     @Override
 494:     public TkPayNotify getByIdAndShId(Integer notifyId, Integer shId) {
 495:         if (notifyId == null || shId == null) {
 496:             return null;
 497:         }
 498:         return payNotifyMapper.selectByPrimaryKeyWithTenant(notifyId, shId);
 499:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491 incomingBranch=None
```java
 488:     @Override
 489:     public TkPayNotify getById(Integer notifyId) {
 490:         return payNotifyMapper.selectByPrimaryKey(notifyId);
 491:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=L1431 if (notify.getUserId() != null)
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=L1431 if (notify.getUserId() != null)
```java
  90:     @Override
  91:     @Async
  92:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType,
  93:                                                 VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType, SmsSendSourceEnum source) {
  94:         NoticeResult result = new NoticeResult();
  95:         XhyUser user = userService.getById(userId);
  96:         if (user == null) {
  97:             log.info("=====秘信发送失败，userId：{}", userId);
  98:             result.setSuccess(false);
  99:             return CompletableFuture.completedFuture(result);
 100:         }
 101:         return push(shId, user, linkId, messageType, varReplaceBo, sendType, source);
 102:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L1431 if (notify.getUserId() != null)
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171 incomingBranch=L1431 if (notify.getUserId() != null)
```java
 108:     public CompletableFuture<NoticeResult> push(Integer shId, XhyUser user, Long linkId, SystemMessageTypeEnum messageType,
 109:                                                 VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType, SmsSendSourceEnum source) {
 110:         NoticeResult result = new NoticeResult();
 111: 
 112:         ChamberBo chamber = chamberReadSpi.getById(shId);
 113: 
 114:         // 获取服务号信息
 115:         String mpAppId = wxOpenReadSpi.getMpAppIdByShId(shId, 2);
 116: 
 117:         String mpOpenId = null;
 118:         String mpTemplateId = null;
 119:         LoginBo login = loginReadSpi.getByUserId(user.getId());
 120:         String openId = login != null ? login.getWxOpenId() : null;
 121: 
 122:         if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUnionId())) {
 123:             mpOpenId = wxOpenReadSpi.getMpOpenIdByUnionId(login.getUnionId(), mpAppId);
 124:             mpTemplateId = wxOpenReadSpi.getMpTemplateId(mpAppId, WxMpTemplateShortIdEnum.MSG_SEND_NOTICE.getTitle());
 125:         }
 126:         TkSubscribeTemplate template = getTemplateIdByScenarioId(shId, 3);
 127:         Integer sendTypeId = sendType != null ? sendType.getId() : ReceiptSendTypeEnum.ALL.getId();
 128:         String defaultLink = resolveNoticeLink(shId, sendTypeId);
 129:         if (varReplaceBo == null) {
 130:             varReplaceBo = VarReplaceBo.builder()
 131:                     .chamberName(chamber.getName())
 132:                     .link(defaultLink).build();
 133:         }
 134:         varReplaceBo.setLink(defaultLink);
 135:         NoticeParam param = NoticeParam.builder().chamber(chamber)
 136:                 .user(user)
 137:                 .messageType(messageType)
 138:                 .id(linkId)
 139:                 .mpOpenId(mpOpenId)
 140:                 .mpAppId(mpAppId)
 141:                 .mpTemplateId(mpTemplateId)
 142:                 .sendType(sendType != null ? sendType.getId() : ReceiptSendTypeEnum.ALL.getId())
 143:                 .smsSendSource(source != null ? source : SmsSendSourceEnum.AUTO)
 144:                 .subscribeTemplate(template)
 145:                 .varReplaceBo(varReplaceBo)
 146:                 .openId(openId).build();
 147: 
 148:         Integer status = compositeNoticeHandler.notice(param);
 149: 
 150:         Long messageId = null;
 151:         if (messageType != null) {
 152:             messageId = SequenceUtils.getLongSequence();
 153:             XhyUserMessage message = new XhyUserMessage();
 154:             message.setId(messageId);
 155:             message.setUserId(user.getId());
 156:             message.setShId(shId);
 157:             message.setType(messageType.getType());
 158:             message.setSubStatus(status);
 159:             message.setTitle(StrUtil.isNotBlank(messageType.getTitle()) ? varReplaceBo.formatContent(messageType.getTitle()) : varReplaceBo.formatContent());
 160:             message.setLinkId(linkId);
 161:             if(varReplaceBo.getParams() != null) {
 162:                 message.setParams(varReplaceBo.getParams());
 163:             }
 164:             userMessageMapper.insertSelective(message);
 165:         }
 166: 
 167:         result.setMessageId(messageId);
 168:         result.setSuccess(status > 0);
 169: 
 170:         return CompletableFuture.completedFuture(result);
 171:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L1431 if (notify.getUserId() != null)
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [11] role=service depth=5 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=L1431 if (notify.getUserId() != null)
```java
  23:     @Override
  24:     public ChamberBo getById(Integer shId) {
  25:         if (shId == null) {
  26:             return null;
  27:         }
  28:         TkChamber chamber = tkChamberMapper.selectByPrimaryKey(shId);
  29:         if (chamber == null) {
  30:             return null;
  31:         }
  32:         ChamberBo bo = new ChamberBo();
  33:         BeanUtils.copyProperties(chamber, bo);
  34:         return bo;
  35:     }
```

### [12] role=service depth=5 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpAppIdByShId(java.lang.Integer,int) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52 incomingBranch=L1431 if (notify.getUserId() != null)
```java
  39:     @Override
  40:     public String getMpAppIdByShId(Integer shId, int type) {
  41:         if (shId == null) {
  42:             return null;
  43:         }
  44:         Example example = new Example(ZpWxMpAuthorize.class);
  45:         example.createCriteria()
  46:                 .andEqualTo("shId", shId)
  47:                 .andEqualTo("type", type)
  48:                 .andEqualTo("authorized", true);
  49:         example.orderBy("updateTime").desc();
  50:         ZpWxMpAuthorize auth = zpWxMpAuthorizeMapper.selectOneByExample(example);
  51:         return auth == null ? null : auth.getAppId();
  52:     }
```

### [13] role=service depth=5 class=com.shy.db.member.spi.LoginReadSpiImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35 incomingBranch=L1431 if (notify.getUserId() != null)
```java
  32:     @Override
  33:     public LoginBo getByUserId(Long userId) {
  34:         return toBo(loginQuerySupport.getByUserId(userId));
  35:     }
```

### [14] role=service depth=5 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpOpenIdByUnionId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
```java
  54:     @Override
  55:     public String getMpOpenIdByUnionId(String unionId, String appId) {
  56:         if (unionId == null || unionId.isEmpty() || appId == null || appId.isEmpty()) {
  57:             return null;
  58:         }
  59:         Example example = new Example(ZpWxOpenFans.class);
  60:         example.createCriteria()
  61:                 .andEqualTo("unionId", unionId)
  62:                 .andEqualTo("appId", appId);
  63:         ZpWxOpenFans fans = zpWxOpenFansMapper.selectOneByExample(example);
  64:         return fans == null ? null : fans.getOpenId();
  65:     }
```

### [15] role=service depth=5 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpTemplateId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
```java
  82:     @Override
  83:     public String getMpTemplateId(String appId, String templateTitle) {
  84:         if (appId == null || appId.isEmpty() || templateTitle == null || templateTitle.isEmpty()) {
  85:             return null;
  86:         }
  87:         WxMpTemplateMsgService templateMsgService = xhyWxOpenService.getWxOpenComponentService()
  88:                 .getWxMpServiceByAppid(appId).getTemplateMsgService();
  89:         try {
  90:             List<WxMpTemplate> templateList = templateMsgService.getAllPrivateTemplate();
  91:             Optional<WxMpTemplate> template = templateList.stream()
  92:                     .filter(e -> templateTitle.equals(e.getTitle()))
  93:                     .findFirst();
  94:             return template.map(WxMpTemplate::getTemplateId).orElse(null);
  95:         } catch (WxErrorException e) {
  96:             log.error("获取模板消息模版失败，appId:{},title:{},msg:{}", appId, templateTitle, e.getMessage());
  97:         } catch (Exception e) {
  98:             log.error("获取模板消息模版异常，appId:{},title:{}", appId, templateTitle, e);
  99:         }
 100:         return null;
 101:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176 incomingBranch=L1431 if (notify.getUserId() != null)
```java
 173:     @Override
 174:     public TkSubscribeTemplate getTemplateIdByScenarioId(Integer shId, Integer scenarioId) {
 175:         return subscribeTemplateConfigService.getTemplateIdByScenarioId(shId, scenarioId);
 176:     }
```

### [17] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=resolveNoticeLink(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298 incomingBranch=L1431 if (notify.getUserId() != null)
```java
 292:     /** 纯短信不生成微信 URL Link，避免短信正文被运营商拦截。 */
 293:     private String resolveNoticeLink(Integer shId, Integer sendType) {
 294:         if (ReceiptSendTypeEnum.SMS.getId().equals(sendType)) {
 295:             return "";
 296:         }
 297:         return shortLinkService.getDefaultLink(shId);
 298:     }
```

### [18] role=component depth=5 class=com.shy.db.notice.handler.CompositeNoticeHandler sig=notice(com.shy.db.notice.NoticeParam) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68 incomingBranch=L1431 if (notify.getUserId() != null)
```java
  52:     @Override
  53:     public Integer notice(NoticeParam param) {
  54:         List<NoticeHandler> noticeHandlers = listMap.get(param.getChamber().getNoticeOrder());
  55:         for (NoticeHandler handler : noticeHandlers) {
  56:             Integer res;
  57:             try {
  58:                 res = handler.notice(param);
  59:             } catch (Exception e) {
  60:                 log.error(e.getMessage());
  61:                 res = -1;
  62:             }
  63:             if (res > 0) {
  64:                 return res;
  65:             }
  66:         }
  67:         return -1;
  68:     }
```

### [19] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L151 if (messageType != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=5 class=com.shy.db.notice.VarReplaceBo sig=formatContent(java.lang.String) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L62-L65 incomingBranch=L151 if (messageType != null)
```java
  62:     public String formatContent(String content) {
  63:         Map<String, String> fieldValueMap = ReflectUtils.getFieldValueMap(this);
  64:         return replaceVariables(content, fieldValueMap);
  65:     }
```

### [21] role=other depth=5 class=com.shy.db.notice.VarReplaceBo sig=formatContent() file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L57-L60 incomingBranch=L151 if (messageType != null)
```java
  57:     public String formatContent() {
  58:         Map<String, String> fieldValueMap = ReflectUtils.getFieldValueMap(this);
  59:         return replaceVariables(content, fieldValueMap);
  60:     }
```

### [22] role=service depth=6 class=com.shy.db.member.spi.LoginReadSpiImpl sig=toBo(com.shy.db.entity.ZpLogin) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L47-L54 incomingBranch=L1431 if (notify.getUserId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=6 class=com.shy.db.service.support.LoginQuerySupport sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43 incomingBranch=L1431 if (notify.getUserId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.common.wechat.XhyWxOpenService sig=getWxOpenComponentService() file=xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
