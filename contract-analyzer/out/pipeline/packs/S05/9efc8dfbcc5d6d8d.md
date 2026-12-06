# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::9efc8dfbcc5d6d8d`
- routeId: `9efc8dfbcc5d6d8d`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/my/uploadPayTicket`
- resolvedPath: `/mina/wx/my/uploadPayTicket`
- controller: `WxMyInfoController`
- handlerSignature: `com.shy.wx.controller.WxMyInfoController#uploadPayTicket(java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java`
- handlerSummary: 
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| notifyId | queryOrForm | java.lang.Integer | True |  |  |
| payTicket | queryOrForm | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_admin_user_role, xhy_user, zp_chamber, zp_login, zp_pay_notify, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_user_message, zp_pay_notify

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByPrimaryKey(notifyId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(roleExample) | branch=L194 if (!userIds.isEmpty()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(branchExample) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218 | via=SelectByExampleMapper.selectByExample
- #5 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList) | branch=L434 if (!messageList.isEmpty()) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435 | via=dao-method-heuristic
- #6 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample
- #7 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #11 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #12 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #13 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #14 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.PayNotifyServiceImpl | method=uploadPayTicket(java.lang.Integer,java.lang.String) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1487
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#3 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=45 | reason=LLM 源码切片仅保留前 24/45 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_pay_notify ← operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459
- 表 xhy_user_message ← operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435；branch=L434 if (!messageList.isEmpty())
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 4 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMyInfoController sig=uploadPayTicket(java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L509-L513 incomingBranch=None
```java
 509:     @PostMapping("uploadPayTicket")
 510:     public Object uploadPayTicket(@RequestParam Integer notifyId, @RequestParam String payTicket) {
 511:         payNotifyService.uploadPayTicket(notifyId, payTicket);
 512:         return ResponseUtil.ok();
 513:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=uploadPayTicket(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1486-L1500 incomingBranch=None
```java
1486:     @Override
1487:     @Transactional(rollbackFor = Exception.class)
1488:     public void uploadPayTicket(Integer notifyId, String payTicket) {
1489:         TkPayNotify notify = getById(notifyId);
1490:         TkPayNotify payNotify = new TkPayNotify();
1491:         payNotify.setId(notifyId);
1492:         payNotify.setPayTicket(payTicket);
1493:         if(notify.getPayStatus() == -4){
1494:             //如果当前状态是驳回重填，则将状态重新变为待审核
1495:             payNotify.setPayStatus(0);
1496:         }
1497:         updateById(payNotify);
1498:         // 对公转账审核通知经 SPI 触发（member 域实现 OfflinePayAuditNotifySpi）
1499:         offlinePayAuditNotifySpi.notifyOfflinePayAudit(notify.getShId(), notify.getMemberId());
1500:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491 incomingBranch=None
```java
 488:     @Override
 489:     public TkPayNotify getById(Integer notifyId) {
 490:         return payNotifyMapper.selectByPrimaryKey(notifyId);
 491:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=updateById(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L456-L460 incomingBranch=None
```java
 456:     @Override
 457:     public void updateById(TkPayNotify payNotify) {
 458:         payNotify.setUpdateTime(new Date());
 459:         payNotifyMapper.updateByPrimaryKeySelective(payNotify);
 460:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.OfflinePayAuditNotifyServiceImpl sig=notifyOfflinePayAudit(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfflinePayAuditNotifyServiceImpl.java#L46-L82 incomingBranch=None
```java
  46:     @Override
  47:     public void notifyOfflinePayAudit(Integer shId, Long memberId) {
  48:         // 会员存在时按所属分会通知，否则通知总会管理员（与原逻辑一致）
  49:         Integer branchId = 0;
  50:         if (memberId != null && memberId > 0) {
  51:             XhyMember member = memberQueryService.getMemberById(memberId);
  52:             branchId = member.getBranchId();
  53:         }
  54:         List<XhyAdmin> adminUsers = adminService.findAdminByBranch(shId, Collections.singletonList(branchId));
  55:         List<Integer> receiveSmsValues = CommonUtil.getListByOffset(4, 16);
  56:         List<XhyUserMessage> inboxMessages = new ArrayList<>();
  57:         List<Long> noticeUserIds = new ArrayList<>();
  58:         Date now = new Date();
  59:         // 后台收件不受外部通知开关限制；开启者沿用推送落库，关闭者仅保存消息，避免重复收件。
  60:         for (XhyAdmin admin : adminUsers) {
  61:             if (receiveSmsValues.contains(admin.getReceiveSms())) {
  62:                 noticeUserIds.add(admin.getUserId());
  63:                 continue;
  64:             }
  65:             XhyUserMessage message = new XhyUserMessage();
  66:             message.setId(SequenceUtils.getLongSequence());
  67:             message.setShId(shId);
  68:             message.setUserId(admin.getUserId());
  69:             message.setType(SystemMessageTypeEnum.OFFLINE_PAY_AUDIT.getType());
  70:             message.setTitle(SystemMessageTypeEnum.OFFLINE_PAY_AUDIT.getSmsContent());
  71:             message.setSubStatus(0);
  72:             message.setReadStatus(0);
  73:             message.setDeleted(false);
  74:             message.setCreateTime(now);
  75:             message.setUpdateTime(now);
  76:             inboxMessages.add(message);
  77:         }
  78:         messageService.batchInsert(inboxMessages);
  79:         for (Long userId : noticeUserIds) {
  80:             subscribeTemplateService.push(shId, userId, null, SystemMessageTypeEnum.OFFLINE_PAY_AUDIT, null, null);
  81:         }
  82:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.AdminServiceImpl sig=findAdminByBranch(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L182-L226 incomingBranch=None
```java
 182:     @Override
 183:     public List<XhyAdmin> findAdminByBranch(Integer shId, List<Integer> branchIds) {
 184:         List<Integer> normalizedBranchIds = branchIds == null ? new ArrayList<>() : branchIds.stream()
 185:                 .map(e -> e == null ? 0 : e).distinct().collect(Collectors.toList());
 186:         if (normalizedBranchIds.isEmpty()) {
 187:             return new ArrayList<>();
 188:         }
 189: 
 190:         List<XhyAdminUserRole> userRoles = adminUserRoleService.getAdminUserRolesByBranches(shId, normalizedBranchIds);
 191:         List<Long> userIds = userRoles.stream().map(XhyAdminUserRole::getUserId).distinct().collect(Collectors.toList());
 192:         List<XhyAdmin> result = new ArrayList<>();
 193: 
 194:         if (!userIds.isEmpty()) {
 195:             ZPExample roleExample = new ZPExample(XhyAdmin.class);
 196:             roleExample.and().andEqualTo("shId", shId).andIn("isAdmin", Arrays.asList(1, 2))
 197:                     .andIn("userId", userIds).andEqualTo("deleted", false);
 198:             List<XhyAdmin> adminRows = adminMapper.selectByExample(roleExample);
 199:             if (!adminRows.isEmpty()) {
 200:                 setUserInfo(adminRows);
 201:                 Map<Long, XhyAdmin> adminMap = adminRows.stream().collect(Collectors.toMap(XhyAdmin::getUserId, e -> e, (a, b) -> a));
 202:                 for (XhyAdminUserRole userRole : userRoles) {
 203:                     XhyAdmin admin = adminMap.get(userRole.getUserId());
 204:                     if (admin == null) {
 205:                         continue;
 206:                     }
 207:                     XhyAdmin branchAdmin = new XhyAdmin();
 208:                     BeanUtil.copyProperties(admin, branchAdmin);
 209:                     branchAdmin.setAdminBranch(userRole.getBranchId() == null ? 0 : userRole.getBranchId());
 210:                     result.add(branchAdmin);
 211:                 }
 212:             }
 213:         }
 214: 
 215:         ZPExample branchExample = new ZPExample(XhyAdmin.class);
 216:         branchExample.and().andEqualTo("shId", shId).andIn("isAdmin", Arrays.asList(1, 2))
 217:                 .andIn("adminBranch", normalizedBranchIds).andEqualTo("deleted", false);
 218:         List<XhyAdmin> branchAdmins = adminMapper.selectByExample(branchExample);
 219:         if (!branchAdmins.isEmpty()) {
 220:             setUserInfo(branchAdmins);
 221:             result.addAll(branchAdmins);
 222:         }
 223: 
 224:         return result.stream()
 225:                 .collect(Collectors.collectingAndThen(Collectors.toMap(e -> e.getUserId() + ":" + e.getAdminBranch(), e -> e, (a, b) -> a), e -> new ArrayList<>(e.values())));
 226:     }
```

### [7] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [8] role=service depth=3 class=com.shy.db.service.impl.MessageServiceImpl sig=batchInsert(java.util.List) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L432-L437 incomingBranch=None
```java
 432:     @Override
 433:     public void batchInsert(List<XhyUserMessage> messageList) {
 434:         if (!messageList.isEmpty()) {
 435:             userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList);
 436:         }
 437:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=None
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.AdminUserRoleServiceImpl sig=getAdminUserRolesByBranches(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L77-L86 incomingBranch=None
```java
  77:     @Override
  78:     public List<XhyAdminUserRole> getAdminUserRolesByBranches(Integer shId, List<Integer> branchIds) {
  79:         if (branchIds == null || branchIds.isEmpty()) {
  80:             return new ArrayList<>();
  81:         }
  82:         List<Integer> normalizedBranchIds = branchIds.stream().map(e -> e == null ? 0 : e).distinct().collect(Collectors.toList());
  83:         ZPExample example = new ZPExample(XhyAdminUserRole.class);
  84:         example.and().andEqualTo("shId", shId).andIn("branchId", normalizedBranchIds).andEqualTo("deleted", 0);
  85:         return adminUserRoleMapper.selectByExample(example);
  86:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.AdminServiceImpl sig=setUserInfo(java.util.List) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L104-L108 incomingBranch=L199 if (!adminRows.isEmpty())
```java
 104:     private void setUserInfo(List<XhyAdmin> adminRows) {
 105:         List<Long> userIds = adminRows.stream().map(XhyAdmin::getUserId).collect(Collectors.toList());
 106:         Map<Long, XhyUser> userMap = userService.getByIds(userIds);
 107:         adminRows.forEach(e -> applyUserInfo(e, userMap.get(e.getUserId())));
 108:     }
```

### [12] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [13] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=None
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

### [15] role=service depth=5 class=com.shy.db.service.impl.UserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126 incomingBranch=L199 if (!adminRows.isEmpty())
```java
 123:     @Override
 124:     public Map<Long, XhyUser> getByIds(List<Long> userIds) {
 125:         return userQueryService.getByIds(userIds);
 126:     }
```

### [16] role=service depth=5 class=com.shy.db.service.impl.AdminServiceImpl sig=applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118 incomingBranch=L199 if (!adminRows.isEmpty())
```java
 110:     private void applyUserInfo(XhyAdmin admin, XhyUser user) {
 111:         if (user == null) {
 112:             admin.setUsername(null);
 113:             admin.setMobile(null);
 114:             return;
 115:         }
 116:         admin.setUsername(user.getUsername());
 117:         admin.setMobile(user.getMobile());
 118:     }
```

### [17] role=service depth=5 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [18] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=6 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69 incomingBranch=L199 if (!adminRows.isEmpty())
```java
  57:     @Override
  58:     public Map<Long, XhyUser> getByIds(List<Long> userIds) {
  59:         if (CollUtil.isEmpty(userIds)) {
  60:             return new HashMap<>(0);
  61:         }
  62:         // 分批查后合并（去重/批大小/告警由 BatchExecutor 内部处理），避免超长 IN 触发全表扫
  63:         return BatchExecutor.batchMap(log, userIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
  64:             ZPExample example = new ZPExample(XhyUser.class);
  65:             example.or().andIn("id", batch);
  66:             return userMapper.selectByExample(example).stream()
  67:                     .collect(Collectors.toMap(XhyUser::getId, e -> e, (a, b) -> a, LinkedHashMap::new));
  68:         });
  69:     }
```

### [20] role=service depth=6 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [21] role=service depth=6 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=None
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

### [22] role=service depth=6 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpAppIdByShId(java.lang.Integer,int) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=6 class=com.shy.db.member.spi.LoginReadSpiImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35 incomingBranch=None
```java
  32:     @Override
  33:     public LoginBo getByUserId(Long userId) {
  34:         return toBo(loginQuerySupport.getByUserId(userId));
  35:     }
```

### [24] role=service depth=6 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpOpenIdByUnionId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
