# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::972bfb6a6b2aaf1d`
- routeId: `972bfb6a6b2aaf1d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/pay_notify/batchAuditOfflinePay`
- resolvedPath: `/admin/pay_notify/batchAuditOfflinePay`
- controller: `AdminPayNotifyController`
- handlerSignature: `com.shy.admin.controller.AdminPayNotifyController#batchAuditOfflinePay(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java`
- handlerSummary: 对公转账批量审核（最多100笔，保留原金额、凭证和备注）
- handlerDoc: 单条快捷操作也使用此入口；每笔独立审核，返回成功数量和逐笔失败原因。
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`、`xhy-api/src/main/java/com/shy/admin/aop/AdminPermAspect.java#L36-L50`、`xhy-api/src/main/java/com/shy/admin/aop/AdminPerm.java#L14-L21`、`xhy-api/src/main/java/com/shy/admin/aop/AdminPermAspect.java#L36-L107`、`xhy-common/src/main/java/com/shy/common/enums/AdminTypeEnum.java#L11-L26`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [aop.admin-perm] 管理端按钮/路由权限与租户 shId 绑定（@AdminPerm）；evidence: `xhy-api/src/main/java/com/shy/admin/aop/AdminPermAspect.java#L36-L50`、`xhy-api/src/main/java/com/shy/admin/aop/AdminPerm.java#L14-L21`、`xhy-api/src/main/java/com/shy/admin/aop/AdminPermAspect.java#L36-L107`、`xhy-common/src/main/java/com/shy/common/enums/AdminTypeEnum.java#L11-L26`
  - [aop.admin-operate-log] 管理员操作审计日志（@AdminOperateLog / @OperateLogParam）；evidence: `xhy-common/src/main/java/com/shy/common/interceptor/OperateLog/AdminOperateLogInterceptor.java#L37-L69`、`xhy-common/src/main/java/com/shy/common/annotation/AdminOperateLog.java#L18-L22`、`xhy-common/src/main/java/com/shy/common/annotation/OperateLogParam.java#L16-L19`、`xhy-common/src/main/java/com/shy/common/enums/AdminOperateEnum.java#L12-L81`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| notifyIds | queryOrForm | java.util.List<java.lang.Integer> | True |  |  |
| payStatus | queryOrForm | java.lang.Integer | True |  |  |
| tips | queryOrForm | java.lang.String | False |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（14 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2328`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2329`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2330`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2328`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2329`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2330`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_global_config, xhy_user, zp_chamber, zp_login, zp_pay_notify, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_pay_log, xhy_user_message, zp_pay_notify

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByIdForUpdate(notifyId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2340 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/TkPayNotifyMapper.xml#L359-364
- #2 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.updateByPrimaryKeySelective(notify) | branch=L2356 if (Objects.equals(payStatus,-4)) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2363 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.updateByPrimaryKeySelective(notify) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2313 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=xhyGlobalConfigMapper.selectByPrimaryKey(shId) | branch=L2288 if (Integer.valueOf(1).equals(payStatus)) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=write | sqlOp=DML | table=xhy_pay_log | operation=payLogMapper.insertSelective(payLog) | branch=L2315 if (Integer.valueOf(1).equals(payStatus)) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037 | via=InsertSelectiveMapper.insertSelective
- #6 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L2372 if (rejected != null && rejected.getUserId() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | branch=L2372 if (rejected != null && rejected.getUserId() != null) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | branch=L2372 if (rejected != null && rejected.getUserId() != null) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #10 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #11 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | branch=L2372 if (rejected != null && rejected.getUserId() != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #12 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | branch=L2372 if (rejected != null && rejected.getUserId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #13 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L2372 if (rejected != null && rejected.getUserId() != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(shId == null || shId <= 0,"请选择协会！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2328
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(notifyIds) || notifyIds.size() > 100,"请选择 1 至 100 笔订单！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2329
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(notifyIds.stream().anyMatch(id -> id == null || id <= 0),"订单 ID 有误！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2330
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Arrays.asList(1,-3,-4).contains(payStatus),"不支持的审核状态！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2331
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(tips != null && tips.length() > 100,"驳回提示不能超过 100 字！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2332
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(notify == null || !Objects.equals(notify.getShId(),shId),"订单不存在或不属于当前协会！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2341
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(notify.getDeleted(),0),"订单已删除，不能审核！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2342
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(notify.getPayType(),3) && !Objects.equals(notify.getPayType(),7),"仅支持对公转账或现场支付订单！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2343
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(notify.getPayStatus(),0) && !Objects.equals(notify.getPayStatus(),-3) && !Objects.equals(notify.getPayStatus(),-4),"订单状态已变化，请刷... | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2352
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2275 if (!Objects.equals(payStatus,1)) | snippet=new ValidateException("订单已到账，不能修改支付状态！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2276
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(Integer.valueOf(1).equals(payStatus) && (Objects.equals(notify.getPayStatus(),-2) || Objects.equals(notify.getDeleted(),1)),"用户已取消报名，无法确认到账！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2282
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L2288 if (Integer.valueOf(1).equals(payStatus)) | snippet=AssertUtils.error(StringUtils.isBlank(payTicket) && notify.getTotalFee() != null && notify.getTotalFee().compareTo(BigDecimal.ZERO) > 0 && payTicketConfig != nu... | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2291
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | snippet=new ValidateException("当前用户已经提交退款申请， 请勿重复提交") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018
- #14 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2372 if (rejected != null && rejected.getUserId() != null) | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.pay.handler.AbstractPayHandler | method=doAfterOfflinePayRec(com.shy.db.entity.TkPayNotify) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L411
- tx#3 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91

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
- ev#13 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | branch=L2372 if (rejected != null && rejected.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#14 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | branch=L2372 if (rejected != null && rejected.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#15 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L2372 if (rejected != null && rejected.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#16 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L2372 if (rejected != null && rejected.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#17 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L2372 if (rejected != null && rejected.getUserId() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=41 | reason=LLM 源码切片仅保留前 24/41 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_pay_notify ← operation=payNotifyMapper.updateByPrimaryKeySelective(notify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2363；branch=L2356 if (Objects.equals(payStatus,-4))
- 表 zp_pay_notify ← operation=payNotifyMapper.updateByPrimaryKeySelective(notify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2313
- 表 xhy_pay_log ← operation=payLogMapper.insertSelective(payLog) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037；branch=L2315 if (Integer.valueOf(1).equals(payStatus))
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 11 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminPayNotifyController sig=batchAuditOfflinePay(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminPayNotifyController.java#L684-L696 incomingBranch=None
```java
 684:     /** 单条快捷操作也使用此入口；每笔独立审核，返回成功数量和逐笔失败原因。 */
 685:     @PostMapping("batchAuditOfflinePay")
 686:     @AdminPerm("tranBuss.audit")
 687:     @AdminOperateLog(AdminOperateEnum.OFFLINE_PAY_AUDIT)
 688:     @Idempotent(ttlSeconds = 120)
 689:     @Operation(summary = "对公转账批量审核（最多100笔，保留原金额、凭证和备注）")
 690:     public Object batchAuditOfflinePay(@RequestShId Integer shId,
 691:                                       @OperateLogParam @RequestParam List<Integer> notifyIds,
 692:                                       @RequestParam Integer payStatus,
 693:                                       @RequestParam(required = false) String tips,
 694:                                       @RequestUser Long userId) {
 695:         return ResponseUtil.ok(payNotifyService.batchAuditOfflinePay(shId, notifyIds, payStatus, tips, userId));
 696:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=batchAuditOfflinePay(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2325-L2392 incomingBranch=None
```java
2325:     @Override
2326:     public OfflinePayAuditResultVo batchAuditOfflinePay(Integer shId, List<Integer> notifyIds, Integer payStatus,
2327:                                                        String tips, Long auditUserId) {
2328:         AssertUtils.error(shId == null || shId <= 0, "请选择协会！");
2329:         AssertUtils.error(CollUtil.isEmpty(notifyIds) || notifyIds.size() > 100, "请选择 1 至 100 笔订单！");
2330:         AssertUtils.error(notifyIds.stream().anyMatch(id -> id == null || id <= 0), "订单 ID 有误！");
2331:         AssertUtils.error(!Arrays.asList(1, -3, -4).contains(payStatus), "不支持的审核状态！");
2332:         AssertUtils.error(tips != null && tips.length() > 100, "驳回提示不能超过 100 字！");
2333: 
2334:         int successCount = 0;
2335:         List<String> failMessages = new ArrayList<>();
2336:         // 此入口不持整批事务；每笔先锁定、校验，再复用单笔审核，避免一笔失败回滚其它订单。
2337:         for (Integer notifyId : new LinkedHashSet<>(notifyIds)) {
2338:             try {
2339:                 TkPayNotify rejected = transactionTemplate.execute(status -> {
2340:                     TkPayNotify notify = payNotifyMapper.selectByIdForUpdate(notifyId);
2341:                     AssertUtils.error(notify == null || !Objects.equals(notify.getShId(), shId), "订单不存在或不属于当前协会！");
2342:                     AssertUtils.error(!Objects.equals(notify.getDeleted(), 0), "订单已删除，不能审核！");
2343:                     AssertUtils.error(!Objects.equals(notify.getPayType(), 3) && !Objects.equals(notify.getPayType(), 7),
2344:                             "仅支持对公转账或现场支付订单！");
2345:                     // 重复请求不重写审核人、不重复履约，也不重复发送驳回通知。
2346:                     if (Objects.equals(notify.getPayStatus(), payStatus)) {
2347:                         return null;
2348:                     }
2349:                     // 可复核的原状态：待复核(0)、未到账(-3)、驳回重填(-4)。
2350:                     // 驳回重填允许秘书处直接「确认到账」或「终止」，避免用户不重传凭证时流程卡死；
2351:                     // 已到账(1)、已取消(-2)、已退款(-1) 等仍拦截，防止覆盖已完结状态。
2352:                     AssertUtils.error(!Objects.equals(notify.getPayStatus(), 0)
2353:                                     && !Objects.equals(notify.getPayStatus(), -3)
2354:                                     && !Objects.equals(notify.getPayStatus(), -4),
2355:                             "订单状态已变化，请刷新后重新审核！");
2356:                     if (Objects.equals(payStatus, -4)) {
2357:                         notify.setPayStatus(-4);
2358:                         notify.setAuditUserId(auditUserId);
2359:                         notify.setUpdateTime(new Date());
2360:                         if (StringUtils.isNotBlank(tips)) {
2361:                             notify.setTips(tips);
2362:                         }
2363:                         payNotifyMapper.updateByPrimaryKeySelective(notify);
2364:                         return notify;
2365:                     }
2366:                     doOfflinePayAudit(notify, payStatus, notify.getPayTicket(), notify.getNote(), notify.getTips(),
2367:                             null, auditUserId);
2368:                     return null;
2369:                 });
2370:                 successCount++;
2371:                 // 驳回结果提交后再通知；通知失败不把已提交的审核报告为失败，避免用户重试重复处理。
2372:                 if (rejected != null && rejected.getUserId() != null) {
2373:                     try {
2374:                         subscribeTemplateService.push(shId, rejected.getUserId(), notifyId.longValue(),
2375:                                 SystemMessageTypeEnum.PAY_NOTIFY_REJECT, null, null);
2376:                     } catch (Exception e) {
2377:                         logger.error("对公审核驳回通知失败，shId={}, notifyId={}", shId, notifyId, e);
2378:                     }
2379:                 }
2380:             } catch (ValidateException e) {
2381:                 failMessages.add("订单 " + notifyId + "：" + e.getMessage());
2382:             } catch (Exception e) {
2383:                 logger.error("对公批量审核失败，shId={}, notifyId={}", shId, notifyId, e);
2384:                 failMessages.add("订单 " + notifyId + "：审核失败，请刷新核实后重试");
2385:             }
2386:         }
2387:         OfflinePayAuditResultVo result = new OfflinePayAuditResultVo();
2388:         result.setSuccessCount(successCount);
2389:         result.setFailCount(failMessages.size());
2390:         result.setFailMessages(failMessages);
2391:         return result;
2392:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=doOfflinePayAudit(com.shy.db.entity.TkPayNotify,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.math.BigDecimal,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2269-L2323 incomingBranch=None
```java
2269:     /** 调用方须在事务内锁定订单；单笔资料编辑与批量快捷审核共用到账履约和流水处理。 */
2270:     private void doOfflinePayAudit(TkPayNotify notify, Integer payStatus, String payTicket, String note, String tips,
2271:                                   BigDecimal totalFee, Long auditUserId) {
2272: 
2273:         // 已到账订单不允许再改支付状态：重复确认按幂等返回，改成其它状态直接拒绝
2274:         if (Objects.equals(notify.getPayStatus(), 1)) {
2275:             if (!Objects.equals(payStatus, 1)) {
2276:                 throw new ValidateException("订单已到账，不能修改支付状态！");
2277:             }
2278:             return;
2279:         }
2280:         // 已取消的报名不允许确认到账：微信待支付单取消后停在 -2，对公单取消后仍停在 0，
2281:         // 所以除了支付状态还要看逻辑删除标记，否则对公单会从被删状态被确认成已到账
2282:         AssertUtils.error(Integer.valueOf(1).equals(payStatus)
2283:                         && (Objects.equals(notify.getPayStatus(), -2) || Objects.equals(notify.getDeleted(), 1)),
2284:                 "用户已取消报名，无法确认到账！");
2285: 
2286:         // 协会级开关（超管「客户详情-其他设置」）：确认到账必须有支付凭证，避免财务漏凭证核销。
2287:         // 只校验「确认到账」，终止/驳回（payStatus≠1）不做要求；已到账的重复确认在上面已幂等返回。
2288:         if (Integer.valueOf(1).equals(payStatus)) {
2289:             // 0 元订单（免费单）本来没有转账动作，不要求凭证，与代报名侧口径一致
2290:             GlobalConfigBo payTicketConfig = chamberConfigReadSpi.getGlobalConfig(notify.getShId());
2291:             AssertUtils.error(StringUtils.isBlank(payTicket)
2292:                             && notify.getTotalFee() != null && notify.getTotalFee().compareTo(BigDecimal.ZERO) > 0
2293:                             && payTicketConfig != null
2294:                             && Boolean.TRUE.equals(payTicketConfig.getAdminPayTicketMust()),
2295:                     "请先上传支付凭证");
2296:         }
2297: 
2298:         notify.setPayStatus(payStatus);
2299:         notify.setPayTicket(payTicket);
2300:         notify.setTips(tips);
2301:         notify.setNote(note);
2302:         // 审核金额是可选参数（小程序管理端只回传凭证与状态，不回传金额）：为 null 时必须保留订单原金额。
2303:         // 若直接覆盖，行锁读出的内存对象金额会被清空（selective 更新虽跳过 null 不落库），
2304:         // 但随后的会费套餐快照校验与支付流水都取该对象，会误判「金额不一致」并把流水金额写成空
2305:         if (totalFee != null) {
2306:             notify.setTotalFee(totalFee);
2307:         }
2308:         notify.setUpdateTime(new Date());
2309:         if (notify.getPayTime() == null) {
2310:             notify.setPayTime(new Date());
2311:         }
2312:         notify.setAuditUserId(auditUserId);
2313:         payNotifyMapper.updateByPrimaryKeySelective(notify);
2314: 
2315:         if (Integer.valueOf(1).equals(payStatus)) {
2316:             //自动处理到账后的逻辑，避免两次审核
2317:             AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
2318:             payHandler.doAfterOfflinePayRec(notify);
2319: 
2320:             //添加支付流水
2321:             createPayLog(notify.getShId(), notify.getId(), notify.getTotalFee(), null, 1, 1);
2322:         }
2323:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=L2372 if (rejected != null && rejected.getUserId() != null)
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [5] role=service depth=3 class=com.shy.db.chamber.spi.ChamberConfigReadSpiImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29 incomingBranch=L2288 if (Integer.valueOf(1).equals(payStatus))
```java
  17:     @Override
  18:     public GlobalConfigBo getGlobalConfig(Integer shId) {
  19:         if (shId == null) {
  20:             return null;
  21:         }
  22:         XhyGlobalConfig globalConfig = xhyGlobalConfigMapper.selectByPrimaryKey(shId);
  23:         if (globalConfig == null) {
  24:             return null;
  25:         }
  26:         GlobalConfigBo bo = new GlobalConfigBo();
  27:         BeanUtils.copyProperties(globalConfig, bo);
  28:         return bo;
  29:     }
```

### [6] role=component depth=3 class=com.shy.db.pay.context.PayHandlerContext sig=getPayHandler(int) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/context/PayHandlerContext.java#L46-L49 incomingBranch=L2315 if (Integer.valueOf(1).equals(payStatus))
```java
  46:     public AbstractPayHandler getPayHandler(int orderType) {
  47:         //报名相关的处理器统一使用signUpPayHandler处理
  48:         return map.get(signMap.getOrDefault(orderType, orderType));
  49:     }
```

### [7] role=other depth=3 class=com.shy.db.pay.handler.AbstractPayHandler sig=doAfterOfflinePayRec(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L408-L412 incomingBranch=L2315 if (Integer.valueOf(1).equals(payStatus))
```java
 408:     /**
 409:      * 处理对公转账到账后的逻辑
 410:      */
 411:     @Transactional(rollbackFor = Exception.class)
 412:     public abstract void doAfterOfflinePayRec(TkPayNotify notify) ;
```

### [8] role=service depth=3 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=createPayLog(java.lang.Integer,java.lang.Integer,java.math.BigDecimal,java.util.List,int,int) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2012-L2039 incomingBranch=L2315 if (Integer.valueOf(1).equals(payStatus))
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

### [9] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=L2372 if (rejected != null && rejected.getUserId() != null)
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

### [10] role=other depth=4 class=com.shy.common.util.RedisUtil sig=hasKey(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82 incomingBranch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))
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

### [11] role=other depth=4 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L2315 if (Integer.valueOf(1).equals(payStatus))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L2372 if (rejected != null && rejected.getUserId() != null)
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171 incomingBranch=L2372 if (rejected != null && rejected.getUserId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=other depth=5 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174 incomingBranch=L186 else !(time > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L2315 if (Integer.valueOf(1).equals(payStatus))
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [17] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L2372 if (rejected != null && rejected.getUserId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=5 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=L2372 if (rejected != null && rejected.getUserId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpAppIdByShId(java.lang.Integer,int) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52 incomingBranch=L2372 if (rejected != null && rejected.getUserId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.member.spi.LoginReadSpiImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35 incomingBranch=L2372 if (rejected != null && rejected.getUserId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpOpenIdByUnionId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpTemplateId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176 incomingBranch=L2372 if (rejected != null && rejected.getUserId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
