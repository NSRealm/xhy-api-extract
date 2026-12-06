# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2826a4eaf60cbcfa`
- routeId: `2826a4eaf60cbcfa`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/form_new/savePageAnswer`
- resolvedPath: `/mina/wx/form_new/savePageAnswer`
- controller: `WxFormV2Controller`
- handlerSignature: `com.shy.wx.controller.WxFormV2Controller#saveAnswers(java.util.List,java.lang.Long,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java`
- handlerSummary: 保存答案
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
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| pageAnswers | body | java.util.List<com.shy.common.bo.FormPageBo> | True |  |  |
| formId | queryOrForm | java.lang.Long | True |  |  |
| recordId | queryOrForm | java.lang.Long | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（5 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_form, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_form_config
- tablesWritten: xhy_form_answer

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_form | operation=formMapper.selectByPrimaryKey(formId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #5 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #6 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #7 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3094 if (exist.containsKey(pageBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formBo.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3068 if (pageMultiNum > multiLimit) | snippet=new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName())) | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #6 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #7 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L178 if (parser.pos != s.length()) | snippet=new BizException("统计计算公式解析异常：存在多余字符") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L309 if (pos >= s.length() || s.charAt(pos) != ')') | snippet=new BizException("统计计算公式：括号未闭合") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310
- #9 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L3145 if (existMap.containsKey(pageFieldBo.getId())) | snippet=new BizException("统计计算公式：无法解析的因子") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318
- #10 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L325 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326
- #11 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L332 if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333
- #12 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) | snippet=new BizException("统计计算公式：数字格式错误") | ev=xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswer(com.shy.common.bo.FormBo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#3 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#4 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#5 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=65 | reason=LLM 源码切片仅保留前 24/65 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3094 if (exist.containsKey(pageBo.getId()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3094 if (exist.containsKey(pageBo.getId()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 6 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxFormV2Controller sig=saveAnswers(java.util.List,java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L212-L218 incomingBranch=None
```java
 212:     @Operation(summary = "保存答案")
 213:     @PostMapping("savePageAnswer")
 214:     @Idempotent
 215:     public Object saveAnswers(@RequestBody List<FormPageBo> pageAnswers, @RequestParam Long formId, @RequestParam Long recordId, @RequestUser Long userId) {
 216:         formService.saveAnswer(new FormBo(pageAnswers, formId, recordId, userId));
 217:         return ResponseUtil.ok();
 218:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.FormServiceImpl sig=saveAnswer(com.shy.common.bo.FormBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3041-L3100 incomingBranch=None
```java
3041:     @Override
3042:     @Transactional(rollbackFor = Exception.class)
3043:     public void saveAnswer(FormBo formBo) {
3044:         AssertUtils.error(formBo.getRecordId() == null, "recordId不能为空！");
3045:         AssertUtils.error(formBo.getFormId() == null, "formId不能为空！");
3046:         AssertUtils.error(formBo.getPageAnswers() == null, "表单答案不能为空！");
3047:         XhyForm form = getForm(formBo.getFormId());
3048:         
3049:         List<XhyFormField> fields = getFields(form.getShId(), form.getId(), false);
3050:         List<XhyFormPage> pageList = getPageList(form.getShId(), form.getId());
3051:         Map<Long, XhyFormField> fieldMap = fields.stream().collect(Collectors.toMap(XhyFormField::getId, Function.identity()));
3052:         Map<Long, XhyFormPage> pageMap = pageList.stream().collect(Collectors.toMap(XhyFormPage::getId, Function.identity()));
3053: 
3054:         formBo.setScore(0D);
3055: 
3056:         //填充页/字段数据
3057:         formBo.getPageAnswers().forEach(e -> {
3058:             XhyFormPage formPage = pageMap.get(e.getId());
3059:             if (formPage != null) {
3060:                 e.setFlag(formPage.getFlag());
3061:                 e.setScoreLimit(formPage.getScoreLimit());
3062:                 e.setScoreMin(formPage.getScoreMin());
3063:                 e.setScoreCategory(formPage.getScoreCategory());
3064:                 //校验是否符合提交多份的限制
3065:                 int pageMultiNum = e.getPageFieldAnswers() == null ? 0 : e.getPageFieldAnswers().size();
3066:                 int multiLimit = !formPage.getMultiAble() ? 1 :
3067:                         formPage.getMultiLimit() == null || formPage.getMultiLimit() == 0 ? Integer.MAX_VALUE : formPage.getMultiLimit();
3068:                 if(pageMultiNum > multiLimit){
3069:                     throw new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据", formPage.getPageName()));
3070:                 }
3071:             }
3072:         });
3073:         List<FormFieldBo> answerFields = formBo.getPageAnswers().stream()
3074:                 .flatMap(e -> e.getPageFieldAnswers().stream())
3075:                 .flatMap(e -> e.getFields().stream())
3076:                 .collect(Collectors.toList());
3077:         answerFields.forEach(e -> {
3078:             if (fieldMap.containsKey(e.getId())) {
3079:                 XhyFormField field = fieldMap.get(e.getId());
3080:                 BeanUtils.copyProperties(field, e, "answerItems");
3081:             }
3082:         });
3083:         //删除表单没有的字段，有可能用户提交的时候，表单里有字段被删了
3084:         answerFields.removeIf(e -> !fieldMap.containsKey(e.getId()));
3085: 
3086:         Map<Long, List<XhyFormAnswer>> exist = getAnsByRecordId(form.getShId(), formBo.getFormId(), formBo.getRecordId());
3087:         //处理子表单答案
3088:         List<FormFieldBo> subFormAnswers = answerFields.stream()
3089:                 .filter(e -> e.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode()))
3090:                 .collect(Collectors.toList());
3091:         dealSubFormAnswer(subFormAnswers, formBo.getRecordId(), formBo.getUserId());
3092:         //按页处理数据
3093:         for (FormPageBo pageBo : formBo.getPageAnswers()) {
3094:             if (exist.containsKey(pageBo.getId())) {
3095:                 doUpdatePageAns(form.getShId(), pageBo, fieldMap, exist.get(pageBo.getId()), formBo);
3096:             } else {
3097:                 doAddPageAns(form.getShId(), pageBo, fieldMap, formBo);
3098:             }
3099:         }
3100:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getForm(java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L324-L327 incomingBranch=None
```java
 324:     @Override
 325:     public XhyForm getForm(Long formId) {
 326:         return formMapper.selectByPrimaryKey(formId);
 327:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getPageList(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996 incomingBranch=None
```java
 989:     @Override
 990:     public List<XhyFormPage> getPageList(Integer shId, Long formId) {
 991:         ZPExample example = new ZPExample(XhyFormPage.class);
 992:         example.and().andEqualTo("shId", shId).andEqualTo("formId", formId)
 993:                 .andEqualTo("deleted", 0);
 994:         example.setOrderByClause("sort_order");
 995:         return pageMapper.selectByExample(example);
 996:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231 incomingBranch=None
```java
1213:     @Override
1214:     public Map<Long, List<XhyFormAnswer>> getAnsByRecordId(Integer shId, Long formId, Long recordId) {
1215:         if (recordId == null) {
1216:             return new HashMap<>(0);
1217:         }
1218:         //看当前表单是否引用自字段池，如果是的话，表单答案的formId为poolForm
1219:         XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
1220:         Long poolForm = formConfig.subjectPoolForm(formId);
1221: 
1222:         ZPExample example = new ZPExample(XhyFormAnswer.class);
1223:         example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andEqualTo("recordId", recordId)
1224:                 .andEqualTo("deleted", 0);
1225:         //页内多份答案用于界面按顺序展示，历史数据存在序号为空、为0或重复的行，用行标识兜底保证顺序确定
1226:         example.setOrderByClause("idx asc, id asc");
1227:         List<XhyFormAnswer> formAnswers = answerMapper.selectByExample(example);
1228:         List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(shId, formId);
1229:         formAnswers.forEach(e -> e.trans2Answers(fields));
1230:         return formAnswers.stream().collect(Collectors.groupingBy(XhyFormAnswer::getPageId));
1231:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=dealSubFormAnswer(java.util.List,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3217-L3227 incomingBranch=None
```java
3217:     private void dealSubFormAnswer(List<FormFieldBo> subFormAnswers, Long recordId, Long userId) {
3218:         if (CollUtil.isEmpty(subFormAnswers)) {
3219:             return;
3220:         }
3221:         subFormAnswers.forEach(e -> {
3222:             FormPageBo subFormAnswer = new FormPageBo();
3223:             subFormAnswer.setId(0L);
3224:             subFormAnswer.setPageFieldAnswers(e.getSubFieldAnswers());
3225:             saveAnswer(new FormBo(Collections.singletonList(subFormAnswer), e.getRefForm(), recordId, userId));
3226:         });
3227:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=doUpdatePageAns(java.lang.Integer,com.shy.common.bo.FormPageBo,java.util.Map,java.util.List,com.shy.common.bo.FormBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3125-L3177 incomingBranch=L3094 if (exist.containsKey(pageBo.getId()))
```java
3125:     private void doUpdatePageAns(Integer shId, FormPageBo pageBo, Map<Long, XhyFormField> fieldMap, List<XhyFormAnswer> existList,FormBo formBo) {
3126:         // 更新选项计数器，处理新增和更新的答案
3127:         List<FormFieldBo> allFieldAnswers = pageBo.getPageFieldAnswers().stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
3128:         dealOptionCounter(fieldMap, existList, allFieldAnswers);
3129:         // 根据索引对答案进行分组，以便后续处理
3130:         // 将已存在的答案按索引进行映射，方便后续的查找和更新操作
3131:         Map<Long, XhyFormAnswer> existMap = existList.stream().collect(Collectors.toMap(XhyFormAnswer::getId, e -> e));
3132: 
3133:         // 初始化待更新、待新增和待删除的答案列表
3134:         List<XhyFormAnswer> updateList = new ArrayList<>(10);
3135:         List<XhyFormAnswer> addList = new ArrayList<>(10);
3136:         List<Long> removeList = new ArrayList<>(10);
3137: 
3138:         // 遍历新的答案分组，对比已存在的答案，进行更新或新增操作
3139:         for (PageFieldBo pageFieldBo : pageBo.getPageFieldAnswers()) {
3140:             pageFieldBo.setShId(shId);
3141:             pageFieldBo.setFormId(formBo.getFormId());
3142:             pageFieldBo.setRecordId(formBo.getRecordId());
3143:             pageFieldBo.setUserId(formBo.getUserId());
3144:             pageFieldBo.setPageId(pageBo.getId());
3145:             if (existMap.containsKey(pageFieldBo.getId())) {
3146:                 XhyFormAnswer exist = existMap.get(pageFieldBo.getId());
3147:                 // 对已存在的答案进行更新操作
3148:                 XhyFormAnswer answer = dealAns(pageFieldBo, exist, fieldMap, formBo);
3149:                 answer.setCreateTime(null);
3150:                 updateList.add(answer);
3151:             } else {
3152:                 // 对不存在的答案进行新增操作
3153:                 XhyFormAnswer answer = dealAns(pageFieldBo, null, fieldMap, formBo);
3154:                 addList.add(answer);
3155:             }
3156:         }
3157: 
3158:         // 遍历已存在的答案，找出已删除的答案，加入待删除列表
3159:         List<Long> ids = pageBo.getPageFieldAnswers().stream().map(PageFieldBo::getId).collect(Collectors.toList());
3160:         for (Map.Entry<Long, XhyFormAnswer> entry : existMap.entrySet()) {
3161:             if (!ids.contains(entry.getKey())) {
3162:                 removeList.add(entry.getKey());
3163:             }
3164:         }
3165: 
3166:         // 批量处理新增、更新和删除操作
3167:         batchInsertAnswer(addList);
3168:         batchUpdateAnswer(updateList);
3169:         batchDeleteAnswer(removeList);
3170: 
3171:         addList.addAll(updateList);
3172:         Double rawScore = addList.stream().map(XhyFormAnswer::getScore).filter(Objects::nonNull)
3173:                 .reduce(Double::sum).orElse(0D);
3174:         Double score = pageBo.clampPageScore(rawScore);
3175:         pageBo.setScore(score);
3176:         formBo.setScore(formBo.getScore() + score);
3177:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=doAddPageAns(java.lang.Integer,com.shy.common.bo.FormPageBo,java.util.Map,com.shy.common.bo.FormBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3103-L3123 incomingBranch=L3094 else !(exist.containsKey(pageBo.getId()))
```java
3103:     private void doAddPageAns(Integer shId, FormPageBo pageBo, Map<Long, XhyFormField> fieldMap, FormBo formBo) {
3104:         List<XhyFormAnswer> answers = pageBo.getPageFieldAnswers().stream().map(e ->{
3105:             e.setFormId(formBo.getFormId());
3106:             e.setRecordId(formBo.getRecordId());
3107:             e.setShId(shId);
3108:             e.setUserId(formBo.getUserId());
3109:             e.setPageId(pageBo.getId());
3110:             return dealAns(e, null, fieldMap, formBo);
3111:         }).collect(Collectors.toList());
3112:         Double rawScore = answers.stream().map(XhyFormAnswer::getScore).filter(Objects::nonNull)
3113:                 .reduce(Double::sum).orElse(0D);
3114:         Double score = pageBo.clampPageScore(rawScore);
3115:         pageBo.setScore(score);
3116:         formBo.setScore(formBo.getScore() + score);
3117: 
3118:         //处理字段选项计数
3119:         List<FormFieldBo> ans = pageBo.getPageFieldAnswers().stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
3120:         dealOptionCounter(fieldMap, Collections.emptyList(), ans);
3121: 
3122:         batchInsertAnswer(answers);
3123:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [12] role=component depth=3 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=None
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

### [13] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(java.util.Map,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4307-L4321 incomingBranch=L3094 if (exist.containsKey(pageBo.getId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealAns(com.shy.common.bo.PageFieldBo,com.shy.db.entity.XhyFormAnswer,java.util.Map,com.shy.common.bo.FormBo) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3179-L3215 incomingBranch=L3145 if (existMap.containsKey(pageFieldBo.getId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=batchInsertAnswer(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3451-L3457 incomingBranch=L3094 if (exist.containsKey(pageBo.getId()))
```java
3451:     @Override
3452:     public void batchInsertAnswer(List<XhyFormAnswer> xhyFormAnswers) {
3453:         if (xhyFormAnswers.isEmpty()) {
3454:             return;
3455:         }
3456:         answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers);
3457:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=batchUpdateAnswer(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3573 incomingBranch=L3094 if (exist.containsKey(pageBo.getId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=batchDeleteAnswer(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3555-L3565 incomingBranch=L3094 if (exist.containsKey(pageBo.getId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=4 class=com.shy.db.service.support.FormFieldReadSupport sig=fillOptionCounter(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309 incomingBranch=L3094 if (exist.containsKey(pageBo.getId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L3145 if (existMap.containsKey(pageFieldBo.getId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=recalcStatisticsFields(java.util.List,java.util.List,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4808-L4821 incomingBranch=L3145 if (existMap.containsKey(pageFieldBo.getId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=resetAnswerMapKey(com.shy.db.entity.XhyFormAnswer,com.shy.db.entity.XhyFormAnswer,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3753-L3755 incomingBranch=L3145 if (existMap.containsKey(pageFieldBo.getId()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
