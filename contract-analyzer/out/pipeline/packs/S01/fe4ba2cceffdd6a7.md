# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::fe4ba2cceffdd6a7`
- routeId: `fe4ba2cceffdd6a7`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/server/message/pushSubscribeTemplateBatch`
- resolvedPath: `/server/message/pushSubscribeTemplateBatch`
- controller: `MessageServer`
- handlerSignature: `com.shy.server.MessageServer#pushSubscribeTemplateBatch(java.lang.Integer,java.util.List,java.lang.Long,int,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/MessageServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | queryOrForm | java.lang.Integer | True |  |  |
| userIds | queryOrForm | java.util.List<java.lang.Long> | True |  |  |
| id | queryOrForm | java.lang.Long | False |  |  |
| messageType | queryOrForm | int | True |  |  |
| formatContent | queryOrForm | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | empty |  |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`、`xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_user, zp_chamber, zp_login, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_user_message

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #6 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #8 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91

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
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=34 | reason=LLM 源码切片仅保留前 24/34 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.MessageServer sig=pushSubscribeTemplateBatch(java.lang.Integer,java.util.List,java.lang.Long,int,java.lang.String) file=xhy-api/src/main/java/com/shy/server/MessageServer.java#L27-L33 incomingBranch=None
```java
  27:     @PostMapping("/pushSubscribeTemplateBatch")
  28:     public void pushSubscribeTemplateBatch(@RequestParam Integer shId, @RequestParam List<Long> userIds, Long id, @RequestParam int messageType, String formatContent) {
  29:         VarReplaceBo varReplaceBo = VarReplaceBo.builder().content(formatContent).build();
  30:         for (Long userId : userIds) {
  31:             subscribeTemplateService.push(shId, userId, id, SystemMessageTypeEnum.getByType(messageType), varReplaceBo, null);
  32:         }
  33:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=None
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=None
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

### [4] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171 incomingBranch=None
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

### [6] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [7] role=service depth=4 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=None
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

### [8] role=service depth=4 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpAppIdByShId(java.lang.Integer,int) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52 incomingBranch=None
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

### [9] role=service depth=4 class=com.shy.db.member.spi.LoginReadSpiImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35 incomingBranch=None
```java
  32:     @Override
  33:     public LoginBo getByUserId(Long userId) {
  34:         return toBo(loginQuerySupport.getByUserId(userId));
  35:     }
```

### [10] role=service depth=4 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpOpenIdByUnionId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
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

### [11] role=service depth=4 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpTemplateId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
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

### [12] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176 incomingBranch=None
```java
 173:     @Override
 174:     public TkSubscribeTemplate getTemplateIdByScenarioId(Integer shId, Integer scenarioId) {
 175:         return subscribeTemplateConfigService.getTemplateIdByScenarioId(shId, scenarioId);
 176:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=resolveNoticeLink(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298 incomingBranch=None
```java
 292:     /** 纯短信不生成微信 URL Link，避免短信正文被运营商拦截。 */
 293:     private String resolveNoticeLink(Integer shId, Integer sendType) {
 294:         if (ReceiptSendTypeEnum.SMS.getId().equals(sendType)) {
 295:             return "";
 296:         }
 297:         return shortLinkService.getDefaultLink(shId);
 298:     }
```

### [14] role=component depth=4 class=com.shy.db.notice.handler.CompositeNoticeHandler sig=notice(com.shy.db.notice.NoticeParam) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68 incomingBranch=None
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

### [15] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L151 if (messageType != null)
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

### [16] role=other depth=4 class=com.shy.db.notice.VarReplaceBo sig=formatContent(java.lang.String) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L62-L65 incomingBranch=L151 if (messageType != null)
```java
  62:     public String formatContent(String content) {
  63:         Map<String, String> fieldValueMap = ReflectUtils.getFieldValueMap(this);
  64:         return replaceVariables(content, fieldValueMap);
  65:     }
```

### [17] role=other depth=4 class=com.shy.db.notice.VarReplaceBo sig=formatContent() file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/VarReplaceBo.java#L57-L60 incomingBranch=L151 if (messageType != null)
```java
  57:     public String formatContent() {
  58:         Map<String, String> fieldValueMap = ReflectUtils.getFieldValueMap(this);
  59:         return replaceVariables(content, fieldValueMap);
  60:     }
```

### [18] role=service depth=5 class=com.shy.db.member.spi.LoginReadSpiImpl sig=toBo(com.shy.db.entity.ZpLogin) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L47-L54 incomingBranch=None
```java
  47:     private LoginBo toBo(ZpLogin login) {
  48:         if (login == null) {
  49:             return null;
  50:         }
  51:         LoginBo bo = new LoginBo();
  52:         BeanUtils.copyProperties(login, bo);
  53:         return bo;
  54:     }
```

### [19] role=component depth=5 class=com.shy.db.service.support.LoginQuerySupport sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43 incomingBranch=None
```java
  33:     /**
  34:      * 按用户 id 取登录记录（未删除），与原 LoginService#getByUserId 等价
  35:      */
  36:     public ZpLogin getByUserId(Long userId) {
  37:         if (userId == null || userId == 0) {
  38:             return null;
  39:         }
  40:         ZPExample example = new ZPExample(ZpLogin.class);
  41:         example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0);
  42:         return loginMapper.selectByExampleLimitOne(example);
  43:     }
```

### [20] role=service depth=5 class=com.shy.common.wechat.XhyWxOpenService sig=getWxOpenComponentService() file=xhy-common/src/main/java/com/shy/common/wechat/XhyWxOpenService.java#L35-L38 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
```java
  35:     @Override
  36:     public WxOpenComponentService getWxOpenComponentService() {
  37:         return new XhyWechatOpenComponentService(this);
  38:     }
```

### [21] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateConfigServiceImpl sig=getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L23-L31 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.ShortLinkServiceImpl sig=getDefaultLink(java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L34-L38 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=5 class=com.shy.db.notice.handler.MailNoticeHandler sig=notice(com.shy.db.notice.NoticeParam) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/MailNoticeHandler.java#L27-L41 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L151 if (messageType != null)
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```
