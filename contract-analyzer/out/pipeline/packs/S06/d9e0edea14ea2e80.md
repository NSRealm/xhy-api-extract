# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d9e0edea14ea2e80`
- routeId: `d9e0edea14ea2e80`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/signUp/companyPre/reject`
- resolvedPath: `/mina/wx/signUp/companyPre/reject`
- controller: `WxSignUpController`
- handlerSignature: `com.shy.wx.controller.WxSignUpController#rejectCompanyPre(com.shy.db.dto.CompanyPreRejectDto,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java`
- handlerSummary: 单位管理员拒绝预报名
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| dto | body | com.shy.db.dto.CompanyPreRejectDto | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（7 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L423`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L427`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L431`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L423`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L427`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L431`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_member, xhy_sign_up_info, xhy_sign_up_request_pre, xhy_user, xhy_voucher_record, zp_chamber, zp_login, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_sign_up_request_pre, xhy_sign_up_user, xhy_user_message, xhy_voucher, xhy_voucher_record

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request_pre | operation=requestPreMapper.selectByIdForUpdate(dto.getPreId()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L421 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestPreMapper.xml#L60-66
- #2 | kind=write | sqlOp=UPDATE | table=xhy_sign_up_request_pre | operation=requestPreMapper.updateStatusByIdAndStatus(pre.getId(),RequestPreStatusEnum.PENDING.getStatus(),RequestPreStatusEnum.REJECTED.getStatus(),nu... | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L434 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestPreMapper.xml#L80-101 | dynamicTags=if/set
- #3 | kind=write | sqlOp=DML | table=xhy_sign_up_user | operation=signUpUserMapper.updateByPrimaryKeySelective(updateUser) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L445 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getUsersByCompanyId(shId,companyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L459 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L262-278
- #6 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(companyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L460 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_voucher_record | operation=voucherRecordMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L451 | via=SelectByExampleMapper.selectByExample
- #8 | kind=write | sqlOp=DML | table=xhy_voucher_record | operation=voucherRecordMapper.updateByExampleSelective(update,cas) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L466 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #9 | kind=write | sqlOp=UPDATE | table=xhy_voucher | operation=voucherMapper.recoverVoucherQuantity(voucherId,recoverNum) | branch=L470 if (recoverNum > 0 && record.getVoucherId() != null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyVoucherMapper.xml#L61-67
- #10 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #12 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #14 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #15 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #16 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #17 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L422 if (pre == null || Boolean.TRUE.equals(pre.getDeleted())) | snippet=new ValidateException("预报名记录不存在！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L423
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L426 if (signUpInfo == null) | snippet=new ValidateException("报名信息不存在！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L427
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L430 if (!Objects.equals(pre.getStatus(),RequestPreStatusEnum.PENDING.getStatus())) | snippet=new ValidateException("当前状态不可拒绝！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L431
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L437 if (updated != 1) | snippet=new ValidateException("预报名状态已变化，请刷新后重试！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L438
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L593 if (!adminIds.contains(adminUserId)) | snippet=new ValidateException("无操作权限！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L594
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L597 if (adminCompany == null || !Objects.equals(adminCompany.getShId(),shId)) | snippet=new ValidateException("单位不存在！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L598
- #7 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SignUpRequestPreServiceImpl | method=rejectCompanyPre(com.shy.db.dto.CompanyPreRejectDto,java.lang.Long) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L419
- tx#2 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.VoucherServiceImpl | method=releaseVoucherBySignUsers(java.util.List,java.lang.Long) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L441
- tx#4 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L449 if (pre.getSource() != null && pre.getSource() == 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=43 | reason=LLM 源码切片仅保留前 24/43 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_up_request_pre ← operation=requestPreMapper.updateStatusByIdAndStatus(pre.getId(),RequestPreStatusEnum.PENDING.getStatus(),RequestPreStatusEnum.REJECTED.getStatus(),nu... callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L434
- 表 xhy_sign_up_user ← operation=signUpUserMapper.updateByPrimaryKeySelective(updateUser) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L445
- 表 xhy_voucher_record ← operation=voucherRecordMapper.updateByExampleSelective(update,cas) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L466
- 表 xhy_voucher ← operation=voucherMapper.recoverVoucherQuantity(voucherId,recoverNum) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L594；branch=L470 if (recoverNum > 0 && record.getVoucherId() != null)
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 9 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxSignUpController sig=rejectCompanyPre(com.shy.db.dto.CompanyPreRejectDto,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L296-L301 incomingBranch=None
```java
 296:     @PostMapping("companyPre/reject")
 297:     @Operation(summary = "单位管理员拒绝预报名")
 298:     public Object rejectCompanyPre(@RequestBody @Validated CompanyPreRejectDto dto, @RequestUser Long userId) {
 299:         signUpRequestPreService.rejectCompanyPre(dto, userId);
 300:         return ResponseUtil.ok();
 301:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SignUpRequestPreServiceImpl sig=rejectCompanyPre(com.shy.db.dto.CompanyPreRejectDto,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L418-L457 incomingBranch=None
```java
 418:     @Override
 419:     @Transactional(rollbackFor = Exception.class)
 420:     public void rejectCompanyPre(CompanyPreRejectDto dto, Long adminUserId) {
 421:         XhySignUpRequestPre pre = requestPreMapper.selectByIdForUpdate(dto.getPreId());
 422:         if (pre == null || Boolean.TRUE.equals(pre.getDeleted())) {
 423:             throw new ValidateException("预报名记录不存在！");
 424:         }
 425:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(pre.getSuId());
 426:         if(signUpInfo == null){
 427:             throw new ValidateException("报名信息不存在！");
 428:         }
 429:         assertCompanyAdmin(pre.getShId(), pre.getCompanyId(), adminUserId);
 430:         if (!Objects.equals(pre.getStatus(), RequestPreStatusEnum.PENDING.getStatus())) {
 431:             throw new ValidateException("当前状态不可拒绝！");
 432:         }
 433:         Date now = new Date();
 434:         int updated = requestPreMapper.updateStatusByIdAndStatus(pre.getId(),
 435:                 RequestPreStatusEnum.PENDING.getStatus(), RequestPreStatusEnum.REJECTED.getStatus(),
 436:                 null, dto.getRejectReason(), adminUserId, now, now);
 437:         if (updated != 1) {
 438:             throw new ValidateException("预报名状态已变化，请刷新后重试！");
 439:         }
 440: 
 441:         XhySignUpUser updateUser = new XhySignUpUser();
 442:         updateUser.setId(pre.getSignUserId());
 443:         updateUser.setRegistrationStatus(RegistrationStatusEnum.CANCEL.getStatus());
 444:         updateUser.setUpdateTime(now);
 445:         signUpUserMapper.updateByPrimaryKeySelective(updateUser);
 446:         voucherSpi.releaseVoucherBySignUsers(Collections.singletonList(pre.getSignUserId()), adminUserId);
 447: 
 448:         //如果是用户自己提交的预报名则发送通知
 449:         if(pre.getSource() != null && pre.getSource() == 0){
 450:             VarReplaceBo replaceBo = VarReplaceBo.builder()
 451:                     .activityName(signUpInfo.getTitle())
 452:                     .auditResult("未通过")
 453:                     .build();
 454:             //通知报名人员查看审核结果
 455:             subscribeTemplateService.push(pre.getShId(), pre.getUserId(), signUpInfo.getSubjectId(), SystemMessageTypeEnum.ACTIVITY_AUDIT_FAIL, replaceBo, null);
 456:         }
 457:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpRequestPreServiceImpl sig=assertCompanyAdmin(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestPreServiceImpl.java#L591-L601 incomingBranch=None
```java
 591:     private XhyCompany assertCompanyAdmin(Integer shId, Long companyId, Long adminUserId) {
 592:         List<Long> adminIds = memberCompanyQueryService.getAdminIds(shId, companyId);
 593:         if(!adminIds.contains(adminUserId)){
 594:             throw new ValidateException("无操作权限！");
 595:         }
 596:         XhyCompany adminCompany = companyService.findById(companyId, false);
 597:         if (adminCompany == null || !Objects.equals(adminCompany.getShId(), shId)) {
 598:             throw new ValidateException("单位不存在！");
 599:         }
 600:         return adminCompany;
 601:     }
```

### [5] role=component depth=2 class=com.shy.db.spi.order.VoucherSpiImpl sig=releaseVoucherBySignUsers(java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/spi/order/VoucherSpiImpl.java#L55-L58 incomingBranch=None
```java
  55:     @Override
  56:     public void releaseVoucherBySignUsers(List<Long> signUpUserIds, @Nullable Long optUserId) {
  57:         voucherService.releaseVoucherBySignUsers(signUpUserIds, optUserId);
  58:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
```java
  84:     @Override
  85:     @Async
  86:     public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
  87:         return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
  88:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=getAdminIds(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L457-L465 incomingBranch=None
```java
 457:     @Override
 458:     public List<Long> getAdminIds(Integer shId, Long companyId) {
 459:         List<Long> userIds = memberUserMapper.getUsersByCompanyId(shId, companyId);
 460:         XhyCompany company = companyMapper.selectByPrimaryKey(companyId);
 461:         if (company.getAdminId() != null && company.getAdminId() > 0 && !userIds.contains(company.getAdminId())) {
 462:             userIds.add(company.getAdminId());
 463:         }
 464:         return userIds;
 465:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.CompanyServiceImpl sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31 incomingBranch=None
```java
  28:     @Override
  29:     public XhyCompany findById(Long companyId, boolean withContent) {
  30:         return companyQueryService.findById(companyId, withContent);
  31:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.VoucherServiceImpl sig=releaseVoucherBySignUsers(java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L437-L474 incomingBranch=None
```java
 437:     /**
 438:      * 预报名占用的券在取消、拒绝或改券时退回。只退仍处于已核销的记录。
 439:      */
 440:     @Override
 441:     @Transactional(rollbackFor = Exception.class)
 442:     public void releaseVoucherBySignUsers(List<Long> signUpUserIds, @Nullable Long optUserId) {
 443:         if (CollUtil.isEmpty(signUpUserIds)) {
 444:             return;
 445:         }
 446:         Example example = new Example(XhyVoucherRecord.class);
 447:         example.createCriteria()
 448:                 .andIn("signUpUserId", signUpUserIds)
 449:                 .andEqualTo("deleted", 0)
 450:                 .andEqualTo("useStatus", VoucherUseStatusEnum.USED.getKey());
 451:         List<XhyVoucherRecord> records = voucherRecordMapper.selectByExample(example);
 452:         if (CollUtil.isEmpty(records)) {
 453:             return;
 454:         }
 455:         XhyVoucherRecord update = new XhyVoucherRecord();
 456:         update.setUseStatus(VoucherUseStatusEnum.CANCELLED.getKey());
 457:         update.setCancelTime(new Date());
 458:         update.setUpdateUserId(optUserId);
 459:         for (XhyVoucherRecord record : records) {
 460:             Example cas = new Example(XhyVoucherRecord.class);
 461:             cas.createCriteria()
 462:                     .andEqualTo("id", record.getId())
 463:                     .andEqualTo("deleted", 0)
 464:                     .andEqualTo("useStatus", VoucherUseStatusEnum.USED.getKey());
 465:             // 只有把占用记录从 USED 条件更新为取消成功的请求才退数量，避免并发取消重复恢复。
 466:             if (voucherRecordMapper.updateByExampleSelective(update, cas) != 1) {
 467:                 continue;
 468:             }
 469:             Integer recoverNum = record.getUseQuantity() == null ? 0 : record.getUseQuantity();
 470:             if (recoverNum > 0 && record.getVoucherId() != null) {
 471:                 recoverVoucherQuantity(record.getVoucherId(), recoverNum);
 472:             }
 473:         }
 474:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L90-L102 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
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

### [11] role=service depth=4 class=com.shy.db.service.CompanyQueryService sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24 incomingBranch=None
```java
  24:     XhyCompany findById(Long companyId, boolean withContent);
```

### [12] role=service depth=4 class=com.shy.db.service.impl.VoucherServiceImpl sig=recoverVoucherQuantity(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L590-L595 incomingBranch=L470 if (recoverNum > 0 && record.getVoucherId() != null)
```java
 590:     /**
 591:      * 恢复代金券使用次数
 592:      */
 593:     private void recoverVoucherQuantity(Long voucherId, Integer recoverNum) {
 594:         voucherMapper.recoverVoucherQuantity(voucherId, recoverNum);
 595:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=push(java.lang.Integer,com.shy.db.entity.XhyUser,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L108-L171 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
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

### [15] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [16] role=service depth=5 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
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

### [17] role=service depth=5 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpAppIdByShId(java.lang.Integer,int) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L39-L52 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=5 class=com.shy.db.member.spi.LoginReadSpiImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/LoginReadSpiImpl.java#L32-L35 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
```java
  32:     @Override
  33:     public LoginBo getByUserId(Long userId) {
  34:         return toBo(loginQuerySupport.getByUserId(userId));
  35:     }
```

### [19] role=service depth=5 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpOpenIdByUnionId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L54-L65 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.thirdparty.spi.WxOpenReadSpiImpl sig=getMpTemplateId(java.lang.String,java.lang.String) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L82-L101 incomingBranch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=getTemplateIdByScenarioId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L173-L176 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.SubscribeTemplateServiceImpl sig=resolveNoticeLink(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L292-L298 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=5 class=com.shy.db.notice.handler.CompositeNoticeHandler sig=notice(com.shy.db.notice.NoticeParam) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/notice/handler/CompositeNoticeHandler.java#L52-L68 incomingBranch=L449 if (pre.getSource() != null && pre.getSource() == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L151 if (messageType != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
