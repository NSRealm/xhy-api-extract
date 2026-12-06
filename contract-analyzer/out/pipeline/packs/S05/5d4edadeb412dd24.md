# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::5d4edadeb412dd24`
- routeId: `5d4edadeb412dd24`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/my/updateBasicInfo`
- resolvedPath: `/mina/wx/my/updateBasicInfo`
- controller: `WxMyInfoController`
- handlerSignature: `com.shy.wx.controller.WxMyInfoController#updateBasicInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.Integer)`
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
| dto | body | com.shy.common.dto.bizForm.UserFormDto | True |  |  |
| xh_id | queryOrForm | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L745`、`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L746`、`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L752`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_user
- tablesWritten: xhy_form_answer, xhy_user

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L749 if (userFormDto.getMobile() != null && !Objects.equals(userFormDto.getMobile(),user.getMobile())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L108 | via=dao-method-heuristic
- #5 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #6 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(userFormDto.getUserId() == null,"userId不能为空！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L745
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(userFormDto.getFormAnswers()),"表单信息不能为空！") | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L746
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L751 if (mobileOwner != null) | snippet=new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}，请联系秘书处！",mobileOwner.getUsername(),mobileOwner.getCompanyName()) | ev=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L752
- #4 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.wx.service.WxMyInfoService | method=updateBasicInfo(java.lang.Integer,com.shy.common.dto.bizForm.UserFormDto) | evidence=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L743

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=33 | reason=LLM 源码切片仅保留前 24/33 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMyInfoController sig=updateBasicInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.Integer) file=xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L251-L255 incomingBranch=None
```java
 251:     @PostMapping("updateBasicInfo")
 252:     public Object updateBasicInfo(@RequestBody UserFormDto dto, @RequestParam("xh_id") Integer shId) {
 253:         wxMyInfoService.updateBasicInfo(shId, dto);
 254:         return ResponseUtil.ok();
 255:     }
```

### [2] role=service depth=1 class=com.shy.wx.service.WxMyInfoService sig=updateBasicInfo(java.lang.Integer,com.shy.common.dto.bizForm.UserFormDto) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L743-L776 incomingBranch=None
```java
 743:     @Transactional(rollbackFor = Exception.class)
 744:     public void updateBasicInfo(Integer shId, UserFormDto userFormDto) {
 745:         AssertUtils.error(userFormDto.getUserId() == null, "userId不能为空！");
 746:         AssertUtils.error(CollUtil.isEmpty(userFormDto.getFormAnswers()), "表单信息不能为空！");
 747: 
 748:         XhyUser user = userService.getById(userFormDto.getUserId());
 749:         if (userFormDto.getMobile() != null && !Objects.equals(userFormDto.getMobile(), user.getMobile())) {
 750:             XhyUser mobileOwner = userService.getExistMobile(shId, userFormDto.getMobile(), userFormDto.getUserId());
 751:             if (mobileOwner != null) {
 752:                 throw new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}，请联系秘书处！",
 753:                         mobileOwner.getUsername(), mobileOwner.getCompanyName());
 754:             }
 755:         }
 756:         BeanUtils.copyProperties(userFormDto, user);
 757:         user.setId(userFormDto.getUserId());
 758:         user.setShId(shId);
 759:         user.setUpdateTime(new Date());
 760:         userService.updateById(user);
 761:         userService.bindingCompany(user.getShId(), user.getId(), user.getCompanyName(), false);
 762: 
 763:         Map<Long, List<FormAnswerItem>> ansMap = userFormDto.getFormAnswers().stream().collect(Collectors
 764:                 .toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems));
 765: 
 766:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 767:         List<XhyFormField> fields = formService.getFields(shId, formConfig.getUserBasicInfoForm(), true);
 768:         Map<String, List<FormAnswerItem>> ans = fields.stream().collect(Collectors.toMap(XhyFormField::getAnswerMapKey,
 769:                 e -> ansMap.get(e.getId())));
 770:         XhyFormAnswer formAnswer = new XhyFormAnswer();
 771:         formAnswer.setShId(shId);
 772:         formAnswer.setRecordId(userFormDto.getUserId());
 773:         formAnswer.setFormId(formConfig.getUserPool());
 774:         formAnswer.setAnswer(ans);
 775:         formService.saveUserFieldAnswer(formAnswer);
 776:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getExistMobile(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L83-L86 incomingBranch=L749 if (userFormDto.getMobile() != null && !Objects.equals(userFormDto.getMobile(),user.getMobile()))
```java
  83:     @Override
  84:     public XhyUser getExistMobile(Integer shId, String mobile, Long userId) {
  85:         return userQueryService.getExistMobile(shId, mobile, userId);
  86:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=updateById(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L78-L81 incomingBranch=None
```java
  78:     @Override
  79:     public void updateById(XhyUser user) {
  80:         userWriteService.updateById(user);
  81:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=bindingCompany(java.lang.Integer,java.lang.Long,java.lang.String,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L221-L224 incomingBranch=None
```java
 221:     @Override
 222:     public void bindingCompany(Integer shId, Long userId, String companyName, boolean authStatus) {
 223:         userWriteService.bindingCompany(shId, userId, companyName, authStatus);
 224:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=None
```java
 226:     @Override
 227:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
 228:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
 229:         return formQueryService.getFields(shId, formId, onlyShow);
 230:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=saveUserFieldAnswer(com.shy.db.entity.XhyFormAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751 incomingBranch=None
```java
3735:     @Override
3736:     public void saveUserFieldAnswer(XhyFormAnswer formAnswer) {
3737:         XhyFormAnswer exist = getAnsByRecordIdLimitOne(formAnswer.getShId(), formAnswer.getFormId(), formAnswer.getRecordId());
3738:         if (exist == null) {
3739:             formAnswer.setId(SequenceUtils.getLongSequence());
3740:             formAnswer.setCreateTime(new Date());
3741:             formAnswer.setUpdateTime(new Date());
3742:             answerMapper.insertSelective(formAnswer);
3743:         } else {
3744:             List<XhyFormField> fieldList = getFields(exist.getShId(), exist.getFormId(), false);
3745:             Map<Long, XhyFormField> fieldMap = fieldList.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
3746:             Map<String, List<FormAnswerItem>> answerMap = resetAnswerMapKey(formAnswer, exist, fieldMap);
3747:             exist.setAnswer(answerMap);
3748:             exist.setUpdateTime(new Date());
3749:             answerMapper.updateByPrimaryKeySelective(exist);
3750:         }
3751:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getExistMobile(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L97-L109 incomingBranch=L749 if (userFormDto.getMobile() != null && !Objects.equals(userFormDto.getMobile(),user.getMobile()))
```java
  97:     @Override
  98:     public XhyUser getExistMobile(Integer shId, String mobile, Long excludeUserId) {
  99:         if (StringUtils.isBlank(mobile)) {
 100:             return null;
 101:         }
 102:         ZPExample example = new ZPExample(XhyUser.class);
 103:         Example.Criteria criteria = example.or().andEqualTo("shId", shId)
 104:                 .andEqualTo("deleted", 0).andEqualTo("mobile", mobile);
 105:         if (excludeUserId != null) {
 106:             criteria.andNotEqualTo("id", excludeUserId);
 107:         }
 108:         return userMapper.selectByExampleLimitOne(example);
 109:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.UserWriteServiceImpl sig=updateById(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L63-L72 incomingBranch=None
```java
  63:     @Override
  64:     public void updateById(XhyUser user) {
  65:         String gender = user.getGender();
  66:         if (CommonUtil.isNotBlank(gender) && !NumberUtil.isNumber(gender)) {
  67:             gender = GenderEnum.getByDesc(gender);
  68:         }
  69:         user.setGender(CommonUtil.isBlank(gender) ? null : gender);
  70:         user.setUpdateTime(new Date());
  71:         userMapper.updateByPrimaryKeySelective(user);
  72:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.UserWriteServiceImpl sig=bindingCompany(java.lang.Integer,java.lang.Long,java.lang.String,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L259-L270 incomingBranch=None
```java
 259:     @Override
 260:     public void bindingCompany(Integer shId, Long userId, String companyName, boolean authStatus) {
 261:         XhyUser update = new XhyUser();
 262:         update.setId(userId);
 263:         update.setShId(shId);
 264:         update.setCompanyName(companyName);
 265:         XhyUser old = userQueryService.getById(userId);
 266:         if (old != null) {
 267:             update.setCompanyId(old.getCompanyId());
 268:         }
 269:         bindUserCompany(update, authStatus);
 270:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79 incomingBranch=None
```java
  75:     @Override
  76:     public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
  77:         // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
  78:         return getFields(shId, formId, onlyShow, null);
  79:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434 incomingBranch=None
```java
1430:     @Override
1431:     public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
1432:         // 实现已下沉到 FormQueryService（mapper-only + 字段只读支撑），此处保留对外方法做转发（#4049）
1433:         return formQueryService.getAnsByRecordIdLimitOne(shId, formId, recordId);
1434:     }
```

### [17] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L3738 if (exist == null)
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

### [18] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=resetAnswerMapKey(com.shy.db.entity.XhyFormAnswer,com.shy.db.entity.XhyFormAnswer,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3753-L3755 incomingBranch=L3738 else !(exist == null)
```java
3753:     private Map<String, List<FormAnswerItem>> resetAnswerMapKey(XhyFormAnswer formAnswer, XhyFormAnswer exist, Map<Long, XhyFormField> fieldMap) {
3754:         return resetAnswerMapKey(formAnswer, exist, fieldMap, false);
3755:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.UserWriteServiceImpl sig=bindUserCompany(com.shy.db.entity.XhyUser,java.lang.Boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L575-L578 incomingBranch=None
```java
 575:     private void bindUserCompany(XhyUser user, Boolean authStatus) {
 576:         applyCompanyId(user, resolveCompanyId(user.getShId(), user.getCompanyName()), authStatus);
 577:         userMapper.updateByPrimaryKeySelective(user);
 578:     }
```

### [20] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98 incomingBranch=None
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

### [21] role=service depth=4 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57 incomingBranch=None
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

### [22] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L3738 if (exist == null)
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [23] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [24] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=resetAnswerMapKey(com.shy.db.entity.XhyFormAnswer,com.shy.db.entity.XhyFormAnswer,java.util.Map,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3757-L3788 incomingBranch=L3738 else !(exist == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
