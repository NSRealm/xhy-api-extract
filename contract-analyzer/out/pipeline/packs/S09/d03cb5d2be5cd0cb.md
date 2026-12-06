# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::d03cb5d2be5cd0cb`
- routeId: `d03cb5d2be5cd0cb`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/memberOffer/getCurrentOfferNo`
- resolvedPath: `/admin/memberOffer/getCurrentOfferNo`
- controller: `AdminMemberOfferController`
- handlerSignature: `com.shy.admin.controller.AdminMemberOfferController#getCurrentOfferNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java`
- handlerSummary: 获取自动生成的任职编号
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| branchId | queryOrForm | java.lang.Integer | False |  |  |
| jobId | queryOrForm | java.lang.Integer | False |  |  |
| offerId | queryOrForm | java.lang.Long | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L486`、`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340`、`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L486`、`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340`、`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config, xhy_member_offer, xhy_no_job_level_config, xhy_no_rule
- tablesWritten: xhy_no_job_level_config, xhy_no_rule

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=certNoMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectCountByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L504 | via=SelectCountByExampleMapper.selectCountByExample
- #3 | kind=write | sqlOp=DML | table=xhy_no_rule | operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) | branch=L446 if (!noBo.getAllFragments().isEmpty()) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | branch=L2870 if (memberType == null || memberType == 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #7 | kind=write | sqlOp=UPDATE | table=xhy_no_rule | operation=noRuleMapper.incrCurrentValue(ruleId,inc) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyCertNoMapper.xml#L29-35
- #8 | kind=read | sqlOp=SELECT | table=xhy_no_rule | operation=noRuleMapper.selectByPrimaryKey(ruleId) | branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L79-88
- #10 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L91-100
- #11 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.lockByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L83 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L52-62
- #12 | kind=write | sqlOp=DML | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.insertSelective(config) | branch=L84 if (config == null) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97 | via=InsertSelectiveMapper.insertSelective
- #13 | kind=write | sqlOp=UPDATE | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L65-73
- #14 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByBranchId(shId,noId,branch) | branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L101 | xmlEvidence=xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L37-46
- #15 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoConfigServiceImpl.java#L41 | via=dao-method-heuristic
- #16 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L147 | via=dao-method-heuristic
- #18 | kind=read | sqlOp=SELECT | table=xhy_no_job_level_config | operation=noJobLevelConfigMapper.selectByExampleLimitOne(example) | branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L154 | via=dao-method-heuristic
- #19 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L2870 if (memberType == null || memberType == 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L484 if (availableNo == null) | snippet=new ValidateException("连续{}个任职编号均已被占用，请检查编号规则或手动占用情况后重试！",retryMax) | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L486
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L339 if (CommonUtil.collectionIsNull(change)) | snippet=new ValidateException("请先设置可递增的编号规则！") | ev=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340
- #3 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L46 if (throwException != null && throwException) | snippet=new BizException(errorMsg) | ev=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocate(java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52
- tx#2 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateJobLevelNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113
- tx#3 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateTagNo(java.lang.Integer,java.lang.Integer,java.lang.Long,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130
- tx#4 annotation=Transactional | src=@Transactional(propagation=Propagation.REQUIRES_NEW,rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.XhyNoRuleAllocator | method=allocateBranchNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,int) | evidence=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=42 | reason=LLM 源码切片仅保留前 24/42 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_no_rule ← operation=certNoMapper.batchUpdateSelective(noBo.getAllFragments()) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447；branch=L446 if (!noBo.getAllFragments().isEmpty())
- 表 xhy_no_rule ← operation=noRuleMapper.incrCurrentValue(ruleId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57；branch=L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118；branch=L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135；branch=L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType()))
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.insertSelective(config) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97；branch=L84 if (config == null)
- 表 xhy_no_job_level_config ← operation=noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc) callSite=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100；branch=L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 13 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberOfferController sig=getCurrentOfferNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L110-L117 incomingBranch=None
```java
 110:     @PostMapping("getCurrentOfferNo")
 111:     @Operation(summary = "获取自动生成的任职编号")
 112:     public Object getCurrentOfferNo(@RequestShId Integer shId,
 113:                                     @RequestParam(required = false) Integer branchId,
 114:                                     @RequestParam(required = false) Integer jobId,
 115:                                     @RequestParam(required = false) Long offerId) {
 116:         return ResponseUtil.ok(offerNoGenerateService.getCurrentOfferNo(shId, branchId, jobId, offerId));
 117:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=getCurrentOfferNo(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L345-L358 incomingBranch=None
```java
 345:     @Override
 346:     public String getCurrentOfferNo(Integer shId, Integer branchId, Integer jobId, Long excludeOfferId) {
 347:         XhyMemberOffer offer = new XhyMemberOffer();
 348:         offer.setShId(shId);
 349:         offer.setBranchId(branchId);
 350:         offer.setJobId(jobId);
 351:         offer.setId(excludeOfferId);
 352:         List<XhyNoRule> rules = getOfferNoRules(shId);
 353:         if (CommonUtil.collectionIsNull(rules)) {
 354:             return null;
 355:         }
 356:         XhyNoGenerateBo noBo = buildNoBo(shId, rules, offer, null);
 357:         return genSkipOccupied(noBo, excludeOfferId, null);
 358:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=getOfferNoRules(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L428-L433 incomingBranch=None
```java
 428:     /**
 429:      * 取该协会的任职编号规则；无规则返回空列表
 430:      */
 431:     private List<XhyNoRule> getOfferNoRules(Integer shId) {
 432:         return xhyNoService.getNoRuleList(shId, NoTypeEnum.OFFER_NO.getType(), null);
 433:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=buildNoBo(java.lang.Integer,java.util.List,com.shy.db.entity.XhyMemberOffer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L507-L511 incomingBranch=None
```java
 507:     private XhyNoGenerateBo buildNoBo(Integer shId, List<XhyNoRule> rules, XhyMemberOffer offer,
 508:                                       List<FormFieldBo> providedAnswers) {
 509:         return buildNoBo(shId, rules, offer, providedAnswers, loadOfferFormFields(shId),
 510:                 loadOfferAnswerMap(shId, offer.getId()));
 511:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=genSkipOccupied(com.shy.db.bo.XhyNoGenerateBo,java.lang.Long,java.util.Set) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L450-L489 incomingBranch=None
```java
 450:     /**
 451:      * 生成一个可用编号：走数据库原子分配（并发安全），撞号则再分配下一个（= 跳号）。
 452:      * 与会员编号 {@code MemberNoGenerateServiceImpl#genMemberNoSkipOccupied} 口径一致。
 453:      */
 454:     private String genSkipOccupied(XhyNoGenerateBo noBo, Long excludeOfferId, Set<String> reservedNos) {
 455:         int retryMax = offerNoProperties.getEffectiveCollisionRetryMax();
 456:         // 开启原子分配：genNo 拼号前会对「递增」片段执行 UPDATE current_value = current_value + inc 并读回
 457:         noBo.setAtomicAllocate(true);
 458: 
 459:         String availableNo = null;
 460:         for (int attempt = 1; attempt <= retryMax; attempt++) {
 461:             // 每次尝试固定 inc=1，清掉上一次的分配结果：
 462:             // inc 是"这次把游标往前推几个"，原子分配（通用递增/按分支机构）每尝试一次就已真实推进一格并读回新值，
 463:             // 必然拿到与上次不同的候选号，所以不需要、也不能按 attempt 累加（那样第 k 次会 +k，累计 1+2+…+k 白白跳号）。
 464:             noBo.setInc(1);
 465:             noBo.getAllocatedValues().clear();
 466:             String candidate = xhyNoService.genNo(noBo);
 467:             if (CommonUtil.isBlank(candidate)) {
 468:                 break;
 469:             }
 470:             boolean occupied = (reservedNos != null && reservedNos.contains(candidate))
 471:                     || existsOfferNo(noBo.getShId(), candidate, excludeOfferId);
 472:             if (!occupied) {
 473:                 availableNo = candidate;
 474:                 if (attempt > 1) {
 475:                     log.info("任职编号撞号跳号成功, shId={}, offerId={}, attempts={}, memberNo={}",
 476:                             noBo.getShId(), excludeOfferId, attempt, availableNo);
 477:                 }
 478:                 break;
 479:             }
 480:             log.info("任职编号已占用，尝试跳号, shId={}, offerId={}, attempt={}/{}, candidate={}",
 481:                     noBo.getShId(), excludeOfferId, attempt, retryMax, candidate);
 482:         }
 483: 
 484:         if (availableNo == null) {
 485:             log.warn("任职编号连续{}个均已被占用, shId={}, offerId={}", retryMax, noBo.getShId(), excludeOfferId);
 486:             throw new ValidateException("连续{}个任职编号均已被占用，请检查编号规则或手动占用情况后重试！", retryMax);
 487:         }
 488:         return availableNo;
 489:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.XhyNoServiceImpl sig=getNoRuleList(java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L451-L471 incomingBranch=None
```java
 451:     /**
 452:      * 根据商会id 编号规则类型 和证书id 查询编号规则列表
 453:      *
 454:      * @param shId       商会id
 455:      * @param noRuleType 编号规则类型
 456:      * @param subjectId  证书id
 457:      * @return 编号规则列表
 458:      */
 459:     @Override
 460:     public List<XhyNoRule> getNoRuleList(Integer shId, Integer noRuleType, Long subjectId) {
 461:         ZPExample example = new ZPExample(XhyNoRule.class);
 462:         example.or()
 463:                 .andEqualTo("shId", shId)
 464:                 .andEqualTo("deleted", 0)
 465:                 .andEqualTo("noRuleType", noRuleType);
 466:         if (subjectId != null) {
 467:             example.and().andEqualTo("subjectId", subjectId);
 468:         }
 469:         example.setOrderByClause("sort_order");
 470:         return certNoMapper.selectByExample(example);
 471:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=buildNoBo(java.lang.Integer,java.util.List,com.shy.db.entity.XhyMemberOffer,java.util.List,java.util.List,java.util.Map) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L513-L526 incomingBranch=None
```java
 513:     private XhyNoGenerateBo buildNoBo(Integer shId, List<XhyNoRule> rules, XhyMemberOffer offer,
 514:                                       List<FormFieldBo> providedAnswers, List<FormFieldBo> formFields,
 515:                                       Map<String, List<FormAnswerItem>> answerMap) {
 516:         List<FormFieldBo> formAnswers = assembleFormAnswers(formFields, providedAnswers, answerMap, offer);
 517:         XhyNoGenerateBo noBo = new XhyNoGenerateBo();
 518:         noBo.setShId(shId);
 519:         // 分支机构：任职机构为空按总会（0）算，「递增-按分支机构」分段据此取各自的计数行
 520:         noBo.setBranchId(branchIdOf(offer));
 521:         noBo.setAllFragments(rules);
 522:         noBo.setUpdateIncr(false);
 523:         noBo.setThrowException(true);
 524:         noBo.setFormAnswers(formAnswers);
 525:         return noBo;
 526:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=loadOfferFormFields(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L589-L597 incomingBranch=None
```java
 589:     /**
 590:      * 任职表单字段（offer_form 的页面字段），字段 id 即规则里 variable 存的值
 591:      */
 592:     private List<FormFieldBo> loadOfferFormFields(Integer shId) {
 593:         List<FormFieldBo> fields = new ArrayList<>();
 594:         formService.getMemberPageFields(shId, MEMBER_TYPE_OFFER)
 595:                 .forEach(page -> fields.addAll(page.getFields()));
 596:         return fields;
 597:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=loadOfferAnswerMap(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L599-L609 incomingBranch=None
```java
 599:     private Map<String, List<FormAnswerItem>> loadOfferAnswerMap(Integer shId, Long offerId) {
 600:         if (offerId == null) {
 601:             return new HashMap<>(0);
 602:         }
 603:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 604:         if (formConfig == null || formConfig.getMemberPool() == null) {
 605:             return new HashMap<>(0);
 606:         }
 607:         XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getMemberPool(), offerId);
 608:         return answer == null ? new HashMap<>(0) : answer.answerKeyItemMap();
 609:     }
```

### [10] role=component depth=3 class=com.shy.common.prop.OfferNoProperties sig=getEffectiveCollisionRetryMax() file=xhy-common/src/main/java/com/shy/common/prop/OfferNoProperties.java#L26-L31 incomingBranch=None
```java
  26:     /**
  27:      * 有效重试上限；误配为 &lt;=0 时回退默认值
  28:      */
  29:     public int getEffectiveCollisionRetryMax() {
  30:         return collisionRetryMax <= 0 ? DEFAULT_COLLISION_RETRY_MAX : collisionRetryMax;
  31:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.XhyNoServiceImpl sig=genNo(com.shy.db.bo.XhyNoGenerateBo) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L332-L360 incomingBranch=None
```java
 332:     @Override
 333:     public String genNo(XhyNoGenerateBo noBo) {
 334:         List<XhyNoRule> ruleList = noBo.getAllFragments();
 335:         if (CommonUtil.collectionIsNull(ruleList)) {
 336:             return null;
 337:         }
 338:         List<XhyNoRule> change = ruleList.stream().filter(e -> XhyNoEnum.incrTypes.contains(e.getType())).collect(Collectors.toList());
 339:         if (CommonUtil.collectionIsNull(change)) {
 340:             throw new ValidateException("请先设置可递增的编号规则！");
 341:         }
 342:         //一但开始生成编号，则需要抛出异常
 343:         noBo.setThrowException(true);
 344:         // 并发安全取号：对「通用递增」片段先做数据库原子分配（独立短事务），策略只按分配到的值拼号；
 345:         // 未开启该开关的调用方（证书批号、申报号等）保持旧行为：拼号用「读到的当前值 + inc」，游标由调用方推进
 346:         if (noBo.isAtomicAllocate()) {
 347:             allocateIncrFragments(noBo);
 348:         }
 349:         String no = ruleList.stream().map(e -> noRuleFactory.getByType(e.getType(), e.getNoRuleType()).genPartNo(noBo, e))
 350:                 .collect(Collectors.joining());
 351: 
 352:         // 计算递增的次数：**只有非原子分配的老路径**会进来（证书批量号/专家号/申报号/从业者登记号等
 353:         // "内存按 inc 累加拼 N 个号、末尾一次性推进游标"的批量语义）；会员编号/任职编号走原子分配，
 354:         // updateIncr 恒为 false，游标由分配动作本身推进，不会走到这里
 355:         if (noBo.isUpdateIncr()) {
 356:             // 更新当前值
 357:             updateNoRuleCurValue(noBo);
 358:         }
 359:         return no;
 360:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=existsOfferNo(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L491-L505 incomingBranch=None
```java
 491:     /**
 492:      * 同协会内该编号是否已被占用
 493:      */
 494:     private boolean existsOfferNo(Integer shId, String memberNo, Long excludeOfferId) {
 495:         if (CommonUtil.isBlank(memberNo)) {
 496:             return false;
 497:         }
 498:         ZPExample example = new ZPExample(XhyMemberOffer.class);
 499:         Example.Criteria criteria = example.and().andEqualTo("shId", shId)
 500:                 .andEqualTo("deleted", false).andEqualTo("memberNo", memberNo);
 501:         if (excludeOfferId != null) {
 502:             criteria.andNotEqualTo("id", excludeOfferId);
 503:         }
 504:         return memberOfferMapper.selectCountByExample(example) > 0;
 505:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=assembleFormAnswers(java.util.List,java.util.List,java.util.Map,com.shy.db.entity.XhyMemberOffer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L535-L562 incomingBranch=None
```java
 535:     /**
 536:      * 组装编号上下文里的表单答案：
 537:      * 以任职表单字段为骨架（字段 id 与规则里的 variable 对应），依次用"提交上来的答案 → 库里的答案"填充，
 538:      * 最后用任职记录本身的机构/职务覆盖（任职记录才是权威值）。
 539:      */
 540:     private List<FormFieldBo> assembleFormAnswers(List<FormFieldBo> formFields,
 541:                                                   List<FormFieldBo> providedAnswers,
 542:                                                   Map<String, List<FormAnswerItem>> answerMap,
 543:                                                   XhyMemberOffer offer) {
 544:         Map<String, List<FormAnswerItem>> providedMap = new HashMap<>(0);
 545:         if (CommonUtil.collectionIsNotNull(providedAnswers)) {
 546:             providedAnswers.stream().filter(e -> e.getId() != null && CommonUtil.collectionIsNotNull(e.getAnswerItems()))
 547:                     .forEach(e -> providedMap.put(e.getId().toString(), e.getAnswerItems()));
 548:         }
 549:         List<FormFieldBo> result = new ArrayList<>();
 550:         for (FormFieldBo field : formFields) {
 551:             FormFieldBo copy = new FormFieldBo();
 552:             BeanUtils.copyProperties(field, copy);
 553:             List<FormAnswerItem> items = providedMap.get(field.getId() == null ? "" : field.getId().toString());
 554:             if (CommonUtil.collectionIsNull(items)) {
 555:                 items = answerMap.get(field.getAnswerMapKey());
 556:             }
 557:             copy.setAnswerItems(items);
 558:             result.add(copy);
 559:         }
 560:         overwriteBranchAndJob(result, offer);
 561:         return result;
 562:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=branchIdOf(com.shy.db.entity.XhyMemberOffer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L528-L533 incomingBranch=None
```java
 528:     /**
 529:      * 分支机构为空按总会（0）处理：总会也是一条独立的计数序列
 530:      */
 531:     private Integer branchIdOf(XhyMemberOffer offer) {
 532:         return offer == null || offer.getBranchId() == null ? 0 : offer.getBranchId();
 533:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getMemberPageFields(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2861-L2900 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434 incomingBranch=None
```java
1430:     @Override
1431:     public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
1432:         // 实现已下沉到 FormQueryService（mapper-only + 字段只读支撑），此处保留对外方法做转发（#4049）
1433:         return formQueryService.getAnsByRecordIdLimitOne(shId, formId, recordId);
1434:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.XhyNoServiceImpl sig=allocateIncrFragments(com.shy.db.bo.XhyNoGenerateBo) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L382-L431 incomingBranch=L346 if (noBo.isAtomicAllocate())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=component depth=4 class=com.shy.db.noRuleStrategy.impl.ConstantTagRule sig=genPartNo(com.shy.db.bo.XhyNoGenerateBo,com.shy.db.entity.XhyNoRule) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/noRuleStrategy/impl/ConstantTagRule.java#L29-L40 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=4 class=com.shy.db.noRuleStrategy.NoRuleFactory sig=getByType(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/noRuleStrategy/NoRuleFactory.java#L36-L41 incomingBranch=None
```java
  36:     public NoRuleStrategy getByType(Integer noEnum, Integer noTypeEnum){
  37:         if(map.containsKey(String.valueOf(noEnum))){
  38:             return map.get(String.valueOf(noEnum));
  39:         }
  40:         return map.get(noEnum + "_" + noTypeEnum);
  41:     }
```

### [21] role=service depth=4 class=com.shy.db.service.impl.XhyNoServiceImpl sig=updateNoRuleCurValue(com.shy.db.bo.XhyNoGenerateBo) file=xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L433-L449 incomingBranch=L355 if (noBo.isUpdateIncr())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.OfferNoGenerateServiceImpl sig=overwriteBranchAndJob(java.util.List,com.shy.db.entity.XhyMemberOffer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L564-L570 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L2870 if (memberType == null || memberType == 0)
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [24] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=L2870 if (memberType == null || memberType == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
