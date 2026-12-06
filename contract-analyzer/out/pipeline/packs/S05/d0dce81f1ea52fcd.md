# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d0dce81f1ea52fcd`
- routeId: `d0dce81f1ea52fcd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/signUp/createActivityExpertInvoiceAgency`
- resolvedPath: `/mina/wx/signUp/createActivityExpertInvoiceAgency`
- controller: `WxActivityExpertInvoiceController`
- handlerSignature: `com.shy.wx.controller.WxActivityExpertInvoiceController#createActivityExpertInvoiceAgency(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertInvoiceController.java`
- handlerSummary: 幂等创建活动专家劳务代开记录
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| xh_id | queryOrForm | java.lang.Integer | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| createDto | body | com.shy.db.dto.ActivityExpertInvoiceCreateDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L73`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L77`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L82`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L73`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L77`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L82`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_invoice_agency, xhy_sign_up_expert, xhy_sign_up_info, xhy_user, zp_expert_info
- tablesWritten: xhy_invoice_agency, xhy_sign_up_expert

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_invoice_agency | operation=invoiceAgencyMapper.insertSelective(agency) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L104 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_expert | operation=signUpExpertMapper.selectByIdForUpdate(signUpExpertId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L114 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L54-78
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_expert | operation=signUpExpertMapper.selectByPrimaryKey(signUpExpertId) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L115 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_invoice_agency | operation=invoiceAgencyMapper.selectByPrimaryKey(signUpExpert.getInvoiceAgencyId()) | branch=L141 if (signUpExpert.getInvoiceAgencyId() != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L142 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_invoice_agency | operation=invoiceAgencyMapper.selectBySignUpExpertId(signUpExpert.getId()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L148 | xmlEvidence=xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L31-36
- #6 | kind=write | sqlOp=UPDATE | table=xhy_sign_up_expert | operation=signUpExpertMapper.updateInvoiceAgencyId(update) | branch=L64 if (existing != null) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L171 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpExpertMapper.xml#L94-101
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L72 if (feeName == null) | snippet=new BizException("劳务费用事项不能为空，请联系秘书处完善") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L73
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L76 if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) | snippet=new BizException("发放劳务费必须大于0，请联系秘书处完善") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L77
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L81 if (businessContract == null) | snippet=new BizException("请先完成劳务合同签署") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L82
- #4 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L110 if (shId == null || userId == null || signUpExpertId == null) | snippet=new BizException("参数错误") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L111
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L116 if (signUpExpert == null || Boolean.TRUE.equals(signUpExpert.getDeleted())) | snippet=new BizException("未找到活动专家记录") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L117
- #6 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L119 if (!Objects.equals(signUpExpert.getShId(),shId)) | snippet=new BizException("无权限访问该活动专家记录") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L120
- #7 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L123 if (expertInfo == null || !Objects.equals(expertInfo.getUserId(),userId)) | snippet=new BizException("无权限访问该活动专家记录") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L124
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L127 if (signUpInfo == null || !Objects.equals(signUpInfo.getShId(),shId)) | snippet=new BizException("未找到活动报名配置") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L128
- #9 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L130 if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) | snippet=new BizException("请先提交专家表单") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L131
- #10 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L134 if (user == null || !Objects.equals(user.getShId(),shId)) | snippet=new BizException("未找到专家用户信息") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L135
- #11 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L143 if (linked == null) | snippet=new BizException("劳务代开记录关联异常，请联系秘书处") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L144
- #12 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L152 if (Boolean.TRUE.equals(agency.getDeleted())) | snippet=new BizException("劳务代开记录已删除，请联系秘书处处理") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L153
- #13 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L155 if (!Objects.equals(agency.getShId(),access.signUpExpert.getShId()) || !Objects.equals(agency.getUserId(...) | snippet=new BizException("劳务代开记录关联异常，请联系秘书处") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L159
- #14 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L171 if (signUpExpertMapper.updateInvoiceAgencyId(update) != 1) | snippet=new BizException("劳务代开记录关联状态已变更，请重新进入") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L172
- #15 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (!Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled())) | snippet=new BizException("当前活动无需申请劳务发票代开") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L179
- #16 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(user == null,"未找到用户信息！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L863
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(shId != null && !shId.equals(user.getShId()),"未找到用户信息！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L864

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl | method=create(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto) | evidence=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L60

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=29 | reason=LLM 源码切片仅保留前 24/29 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_invoice_agency ← operation=invoiceAgencyMapper.insertSelective(agency) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L104
- 表 xhy_sign_up_expert ← operation=signUpExpertMapper.updateInvoiceAgencyId(update) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L171；branch=L64 if (existing != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxActivityExpertInvoiceController sig=createActivityExpertInvoiceAgency(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto) file=xhy-api/src/main/java/com/shy/wx/controller/WxActivityExpertInvoiceController.java#L33-L39 incomingBranch=None
```java
  33:     @PostMapping("createActivityExpertInvoiceAgency")
  34:     @Operation(summary = "幂等创建活动专家劳务代开记录")
  35:     public Object createActivityExpertInvoiceAgency(@RequestParam(name = "xh_id") Integer shId,
  36:                                                     @RequestUser Long userId,
  37:                                                     @RequestBody @Validated ActivityExpertInvoiceCreateDto createDto) {
  38:         return ResponseUtil.ok(activityExpertInvoiceService.create(shId, userId, createDto));
  39:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=create(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertInvoiceCreateDto) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L59-L107 incomingBranch=None
```java
  59:     @Override
  60:     @Transactional(rollbackFor = Exception.class)
  61:     public ActivityExpertInvoiceContextVo create(Integer shId, Long userId, ActivityExpertInvoiceCreateDto createDto) {
  62:         InvoiceAccess access = loadAndAssertAccess(shId, userId, createDto.getId(), true);
  63:         XhyInvoiceAgency existing = findExistingAgency(access.signUpExpert);
  64:         if (existing != null) {
  65:             assertExistingAgencyUsable(existing, access);
  66:             bindAgency(access.signUpExpert, existing.getId());
  67:             return buildContext(access, existing);
  68:         }
  69: 
  70:         assertInvoiceRequired(access.signUpInfo);
  71:         String feeName = StringUtils.trimToNull(access.signUpExpert.getLaborFeeItem());
  72:         if (feeName == null) {
  73:             throw new BizException("劳务费用事项不能为空，请联系秘书处完善");
  74:         }
  75:         BigDecimal amount = access.signUpExpert.getLaborAmount();
  76:         if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
  77:             throw new BizException("发放劳务费必须大于0，请联系秘书处完善");
  78:         }
  79:         String businessContract = StringUtils.trimToNull(access.signUpExpert.getSignedContractUrl());
  80:         if (Boolean.TRUE.equals(access.signUpInfo.getExpertContractEnabled())) {
  81:             if (businessContract == null) {
  82:                 throw new BizException("请先完成劳务合同签署");
  83:             }
  84:         }
  85: 
  86:         XhyInvoiceAgency personalInfo = invoiceAgencyService.getAgencyInfoByUserId(userId);
  87:         XhyInvoiceAgency agency = new XhyInvoiceAgency();
  88:         agency.setId(SequenceUtils.getLongSequence());
  89:         agency.setShId(shId);
  90:         agency.setMatterName(StringUtils.trimToNull(access.signUpInfo.getTitle()));
  91:         agency.setSourceType(SOURCE_TYPE_ACTIVITY_EXPERT);
  92:         agency.setSourceId(access.signUpInfo.getSubjectId());
  93:         agency.setSignUpExpertId(access.signUpExpert.getId());
  94:         agency.setFeeName(feeName);
  95:         agency.setUserId(userId);
  96:         agency.setBank(personalInfo.getBank());
  97:         agency.setBankNo(personalInfo.getBankNo());
  98:         agency.setBusinessContract(businessContract);
  99:         agency.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
 100:         agency.setInvoiceStatus(0);
 101:         agency.setCreateTime(new Date());
 102:         agency.setUpdateTime(new Date());
 103:         agency.setDeleted(false);
 104:         invoiceAgencyMapper.insertSelective(agency);
 105:         bindAgency(access.signUpExpert, agency.getId());
 106:         return buildContext(access, agency);
 107:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=loadAndAssertAccess(java.lang.Integer,java.lang.Long,java.lang.Long,boolean) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L109-L138 incomingBranch=None
```java
 109:     private InvoiceAccess loadAndAssertAccess(Integer shId, Long userId, Long signUpExpertId, boolean forUpdate) {
 110:         if (shId == null || userId == null || signUpExpertId == null) {
 111:             throw new BizException("参数错误");
 112:         }
 113:         XhySignUpExpert signUpExpert = forUpdate
 114:                 ? signUpExpertMapper.selectByIdForUpdate(signUpExpertId)
 115:                 : signUpExpertMapper.selectByPrimaryKey(signUpExpertId);
 116:         if (signUpExpert == null || Boolean.TRUE.equals(signUpExpert.getDeleted())) {
 117:             throw new BizException("未找到活动专家记录");
 118:         }
 119:         if (!Objects.equals(signUpExpert.getShId(), shId)) {
 120:             throw new BizException("无权限访问该活动专家记录");
 121:         }
 122:         ZpExpertInfo expertInfo = expertService.getExpertById(signUpExpert.getExpertId());
 123:         if (expertInfo == null || !Objects.equals(expertInfo.getUserId(), userId)) {
 124:             throw new BizException("无权限访问该活动专家记录");
 125:         }
 126:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpExpert.getSuId());
 127:         if (signUpInfo == null || !Objects.equals(signUpInfo.getShId(), shId)) {
 128:             throw new BizException("未找到活动报名配置");
 129:         }
 130:         if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) {
 131:             throw new BizException("请先提交专家表单");
 132:         }
 133:         XhyUser user = userService.getById(userId);
 134:         if (user == null || !Objects.equals(user.getShId(), shId)) {
 135:             throw new BizException("未找到专家用户信息");
 136:         }
 137:         return new InvoiceAccess(signUpExpert, signUpInfo, userId);
 138:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=findExistingAgency(com.shy.db.entity.XhySignUpExpert) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L140-L149 incomingBranch=None
```java
 140:     private XhyInvoiceAgency findExistingAgency(XhySignUpExpert signUpExpert) {
 141:         if (signUpExpert.getInvoiceAgencyId() != null) {
 142:             XhyInvoiceAgency linked = invoiceAgencyMapper.selectByPrimaryKey(signUpExpert.getInvoiceAgencyId());
 143:             if (linked == null) {
 144:                 throw new BizException("劳务代开记录关联异常，请联系秘书处");
 145:             }
 146:             return linked;
 147:         }
 148:         return invoiceAgencyMapper.selectBySignUpExpertId(signUpExpert.getId());
 149:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=assertExistingAgencyUsable(com.shy.db.entity.XhyInvoiceAgency,com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl.InvoiceAccess) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L151-L161 incomingBranch=L64 if (existing != null)
```java
 151:     private void assertExistingAgencyUsable(XhyInvoiceAgency agency, InvoiceAccess access) {
 152:         if (Boolean.TRUE.equals(agency.getDeleted())) {
 153:             throw new BizException("劳务代开记录已删除，请联系秘书处处理");
 154:         }
 155:         if (!Objects.equals(agency.getShId(), access.signUpExpert.getShId())
 156:                 || !Objects.equals(agency.getUserId(), access.userId)
 157:                 || (agency.getSignUpExpertId() != null
 158:                 && !Objects.equals(agency.getSignUpExpertId(), access.signUpExpert.getId()))) {
 159:             throw new BizException("劳务代开记录关联异常，请联系秘书处");
 160:         }
 161:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=bindAgency(com.shy.db.entity.XhySignUpExpert,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L163-L175 incomingBranch=L64 if (existing != null)
```java
 163:     private void bindAgency(XhySignUpExpert signUpExpert, Long invoiceAgencyId) {
 164:         if (signUpExpert.getInvoiceAgencyId() != null) {
 165:             return;
 166:         }
 167:         XhySignUpExpert update = new XhySignUpExpert();
 168:         update.setId(signUpExpert.getId());
 169:         update.setInvoiceAgencyId(invoiceAgencyId);
 170:         update.setUpdateTime(new Date());
 171:         if (signUpExpertMapper.updateInvoiceAgencyId(update) != 1) {
 172:             throw new BizException("劳务代开记录关联状态已变更，请重新进入");
 173:         }
 174:         signUpExpert.setInvoiceAgencyId(invoiceAgencyId);
 175:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=buildContext(com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl.InvoiceAccess,com.shy.db.entity.XhyInvoiceAgency) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L183-L192 incomingBranch=L64 if (existing != null)
```java
 183:     private ActivityExpertInvoiceContextVo buildContext(InvoiceAccess access, XhyInvoiceAgency agency) {
 184:         ActivityExpertInvoiceContextVo context = new ActivityExpertInvoiceContextVo();
 185:         context.setId(access.signUpExpert.getId());
 186:         context.setActivityName(access.signUpInfo.getTitle());
 187:         context.setProjectItem(access.signUpExpert.getLaborFeeItem());
 188:         context.setAmount(access.signUpExpert.getLaborAmount());
 189:         context.setInvoiceAgencyId(agency == null ? null : agency.getId());
 190:         context.setCreated(agency != null);
 191:         return context;
 192:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.ActivityExpertInvoiceServiceImpl sig=assertInvoiceRequired(com.shy.db.entity.XhySignUpInfo) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityExpertInvoiceServiceImpl.java#L177-L181 incomingBranch=None
```java
 177:     private void assertInvoiceRequired(XhySignUpInfo signUpInfo) {
 178:         if (!Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled())) {
 179:             throw new BizException("当前活动无需申请劳务发票代开");
 180:         }
 181:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.InvoiceAgencyServiceImpl sig=getAgencyInfoByUserId(java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L855-L858 incomingBranch=None
```java
 855:     @Override
 856:     public XhyInvoiceAgency getAgencyInfoByUserId(Long userId) {
 857:         return getAgencyInfoByUserId(userId, null);
 858:     }
```

### [10] role=other depth=2 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [11] role=service depth=3 class=com.shy.db.service.impl.ExpertServiceImpl sig=getExpertById(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L291-L294 incomingBranch=None
```java
 291:     @Override
 292:     public ZpExpertInfo getExpertById(Long id) {
 293:         return expertCoreService.getExpertById(id);
 294:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.InvoiceAgencyServiceImpl sig=getAgencyInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L860-L878 incomingBranch=None
```java
 860:     @Override
 861:     public XhyInvoiceAgency getAgencyInfoByUserId(Long userId, Integer shId) {
 862:         XhyUser user = toXhyUser(userPoolSpi.getById(userId));
 863:         AssertUtils.error(user == null, "未找到用户信息！");
 864:         AssertUtils.error(shId != null && !shId.equals(user.getShId()), "未找到用户信息！");
 865:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(user.getShId());
 866:         XhyInvoiceAgency agency = new XhyInvoiceAgency();
 867:         if (formConfig == null || formConfig.getUserPool() == null) {
 868:             return agency;
 869:         }
 870:         XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(user.getShId(), formConfig.getUserPool(), userId);
 871:         if (answer == null || CollUtil.isEmpty(answer.getAnswers())) {
 872:             return agency;
 873:         }
 874:         Map<String, String> propMap = answer.getAnswers().stream().filter(e -> StringUtils.isNotBlank(e.getFieldProperty()))
 875:                 .collect(Collectors.toMap(FormFieldBo::getFieldProperty, FormFieldBo::getAnswer));
 876:         ReflectUtils.setProps(propMap, agency);
 877:         return agency;
 878:     }
```

### [15] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [16] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.ExpertCoreServiceImpl sig=getExpertById(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112 incomingBranch=None
```java
 109:     @Override
 110:     public ZpExpertInfo getExpertById(Long id) {
 111:         return expertInfoMapper.selectByPrimaryKey(id);
 112:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.InvoiceAgencyServiceImpl sig=toXhyUser(com.shy.common.bo.UserBo) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L906-L916 incomingBranch=None
```java
 906:     /**
 907:      * UserBo → XhyUser（kernel 实体）转换：票税通工具签名仍用 XhyUser，用户读取已改经 UserPoolSpi。
 908:      */
 909:     private XhyUser toXhyUser(UserBo bo) {
 910:         if (bo == null) {
 911:             return null;
 912:         }
 913:         XhyUser user = new XhyUser();
 914:         BeanUtils.copyProperties(bo, user);
 915:         return user;
 916:     }
```

### [20] role=service depth=4 class=com.shy.db.member.spi.UserPoolSpiImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/UserPoolSpiImpl.java#L20-L23 incomingBranch=None
```java
  20:     @Override
  21:     public UserBo getById(Long userId) {
  22:         return toBo(userService.getById(userId));
  23:     }
```

### [21] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [22] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=4 class=com.shy.common.util.ReflectUtils sig=setProps(java.util.Map,java.lang.Object[]) file=xhy-common/src/main/java/com/shy/common/util/ReflectUtils.java#L33-L72 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.member.spi.UserPoolSpiImpl sig=toBo(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/UserPoolSpiImpl.java#L47-L54 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
