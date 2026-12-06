# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ea81fa887fded5ee`
- routeId: `ea81fa887fded5ee`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/signUp/submitActivityExpertForm`
- resolvedPath: `/mina/wx/signUp/submitActivityExpertForm`
- controller: `WxSignUpController`
- handlerSignature: `com.shy.wx.controller.WxSignUpController#submitActivityExpertForm(com.shy.db.dto.ActivityExpertFormSubmitDto,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java`
- handlerSummary: 活动专家提交表单
- handlerDoc: 活动专家：提交与控制台「专家设置 - 专家提交表单」配置一致的表单，并标记专家记录为已确认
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
| dto | body | com.shy.db.dto.ActivityExpertFormSubmitDto | True |  |  |
| xh_id | queryOrForm | java.lang.Integer | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（18 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L102`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L104`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L106`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L102`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L104`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L106`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_form_answer, xhy_form_field, xhy_form_page, xhy_global_config, xhy_global_form_config, xhy_sign_up_expert, xhy_sign_up_info, xhy_user, zp_expert_info
- tablesWritten: xhy_form_answer, xhy_sign_up_expert, xhy_user, zp_expert_info

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_up_expert | operation=signUpExpertMapper.selectByPrimaryKey(dto.getId()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L103 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=xhy_sign_up_expert | operation=signUpExpertMapper.updateByPrimaryKeySelective(signUpExpert) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L120 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #6 | kind=write | sqlOp=DML | table=zp_expert_info | operation=expertInfoMapper.updateByPrimaryKeySelective(expert) | branch=L422 if (Objects.equals(flag,SubjectEnum.EXPERT_FIELD_FORM.getSubjectType())) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L429 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #7 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #9 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #11 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #12 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #13 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #14 | kind=read | sqlOp=SELECT | table=xhy_form_page | operation=pageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L3260 if (updateUserInfo) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #19 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.insertSelective(user) | branch=L297 if (exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80 | via=InsertSelectiveMapper.insertSelective
- #20 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L297 else !(exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #21 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L413 if (Objects.equals(flag,SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #22 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L647 if (StringUtils.isNotBlank(user.getMobile())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #23 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L81 if (StringUtils.isBlank(user.getPassword())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #24 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L611 | via=dao-method-heuristic
- #25 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #26 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #27 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L656 if (StringUtils.isNotBlank(user.getIdCard())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150 | via=dao-method-heuristic
- #28 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 else !(requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801 | via=dao-method-heuristic
- #29 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | branch=L81 if (StringUtils.isBlank(user.getPassword())) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #30 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L93 else !(CollUtil.isNotEmpty(user.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(answers),"表单答案不能为空") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L102
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signUpExpert == null,"未找到专家记录") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L104
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(expert == null || !Objects.equals(expert.getUserId(),userId),"专家信息有误！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L106
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #10 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | snippet=new ValidateException("手机号/身份证不能为空") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L297 else !(exist == null) | snippet=AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L637 if (exist == null || exist.getId() == null) | snippet=new ValidateException("参数错误，未找到用户信息！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | snippet=new ValidateException("保存失败，用户手机号已存在") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | snippet=new ValidateException("请输入手机号码！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | snippet=AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.SignUpExpertServiceImpl | method=submitActivityExpertForm(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertFormSubmitDto) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L99
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=insertUser(com.shy.db.entity.XhyUser) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221
- ev#2 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#3 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#4 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#5 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#6 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#7 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#8 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#9 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#10 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=78 | reason=LLM 源码切片仅保留前 24/78 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_sign_up_expert ← operation=signUpExpertMapper.updateByPrimaryKeySelective(signUpExpert) callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L120
- 表 zp_expert_info ← operation=expertInfoMapper.updateByPrimaryKeySelective(expert) callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L429；branch=L422 if (Objects.equals(flag,SubjectEnum.EXPERT_FIELD_FORM.getSubjectType()))
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_user ← operation=userMapper.insertSelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80；branch=L297 if (exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71；branch=L297 else !(exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599；branch=L413 if (Objects.equals(flag,SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348；branch=L81 if (StringUtils.isBlank(user.getPassword()))
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 20 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxSignUpController sig=submitActivityExpertForm(com.shy.db.dto.ActivityExpertFormSubmitDto,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L155-L164 incomingBranch=None
```java
 155:     /**
 156:      * 活动专家：提交与控制台「专家设置 - 专家提交表单」配置一致的表单，并标记专家记录为已确认
 157:      */
 158:     @PostMapping("submitActivityExpertForm")
 159:     @Operation(summary = "活动专家提交表单")
 160:     @Idempotent
 161:     public Object submitActivityExpertForm(@RequestBody @Validated ActivityExpertFormSubmitDto dto, @RequestParam(name = "xh_id") Integer shId, @RequestUser Long userId) {
 162:         signUpExpertService.submitActivityExpertForm(shId, userId, dto);
 163:         return ResponseUtil.ok();
 164:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SignUpExpertServiceImpl sig=submitActivityExpertForm(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertFormSubmitDto) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L98-L123 incomingBranch=None
```java
  98:     @Override
  99:     @Transactional(rollbackFor = Exception.class)
 100:     public void submitActivityExpertForm(Integer shId, Long userId, ActivityExpertFormSubmitDto dto) {
 101:         List<FormFieldBo> answers = dto.getAnswers();
 102:         AssertUtils.error(CollUtil.isEmpty(answers), "表单答案不能为空");
 103:         XhySignUpExpert signUpExpert = signUpExpertMapper.selectByPrimaryKey(dto.getId());
 104:         AssertUtils.error(signUpExpert == null, "未找到专家记录");
 105:         ZpExpertInfo expert = expertService.getExpertById(signUpExpert.getExpertId());
 106:         AssertUtils.error(expert == null || !Objects.equals(expert.getUserId(),userId), "专家信息有误！");
 107:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpExpert.getSuId());
 108: 
 109:         XhyFormAnswer formAnswer = new XhyFormAnswer();
 110:         formAnswer.setShId(shId);
 111:         formAnswer.setFormId(signUpInfo.getExpertForm());
 112:         formAnswer.setRecordId(dto.getId());
 113:         formAnswer.setUserId(userId);
 114:         formAnswer.setAnswers(answers);
 115:         formService.saveAnswers(formAnswer, false);
 116: 
 117:         signUpExpert = new XhySignUpExpert();
 118:         signUpExpert.setId(dto.getId());
 119:         signUpExpert.setSignStatus(true);
 120:         signUpExpertMapper.updateByPrimaryKeySelective(signUpExpert);
 121: 
 122:         expertService.updateExpertInfoByForm(expert, answers);
 123:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ExpertServiceImpl sig=getExpertById(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L291-L294 incomingBranch=None
```java
 291:     @Override
 292:     public ZpExpertInfo getExpertById(Long id) {
 293:         return expertCoreService.getExpertById(id);
 294:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62 incomingBranch=None
```java
  59:     @Override
  60:     public XhySignUpInfo getSignUpInfoById(Long id) {
  61:         return signUpInfoMapper.selectByPrimaryKey(id);
  62:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264 incomingBranch=None
```java
3229:     @Override
3230:     @Transactional(rollbackFor = Exception.class)
3231:     public void saveAnswers(XhyFormAnswer formAnswers, boolean updateUserInfo) {
3232:         AssertUtils.error(formAnswers.getRecordId() == null, "recordId不能为空！");
3233:         AssertUtils.error(formAnswers.getShId() == null, "shId不能为空！");
3234:         AssertUtils.error(formAnswers.getFormId() == null, "formId不能为空！");
3235:         AssertUtils.error(formAnswers.getAnswers() == null, "表单答案不能为空！");
3236: 
3237:         //字段唯一性校验
3238:         if(formAnswers.getUserId() != null && formAnswers.getUserId() > 0){
3239:             boolean pass = checkUniqueField(formAnswers.getShId(), formAnswers.getFormId(), formAnswers.getUserId(), formAnswers.getAnswers(), formAnswers.getRecordId());
3240:             AssertUtils.error(!pass, "您已提交，请勿重复提交");
3241:         }
3242: 
3243:         Map<Long, List<XhyFormAnswer>> exist = getAnsByRecordId(formAnswers.getShId(), formAnswers.getFormId(), formAnswers.getRecordId());
3244:         //填充字段数据
3245:         Map<Long, XhyFormField> fieldMap = fillAnswerFields(formAnswers.getShId(), formAnswers.getAnswers());
3246:         //处理子表单答案
3247:         List<FormFieldBo> subFormAnswers = formAnswers.getAnswers().stream().filter(e -> e.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode()))
3248:                 .collect(Collectors.toList());
3249:         dealSubFormAnswer(subFormAnswers, formAnswers.getShId(),formAnswers.getRecordId());
3250:         //按页处理数据
3251:         Map<Long, List<FormFieldBo>> pageAnswerMap =  formAnswers.getAnswers().stream()
3252:                 .collect(Collectors.groupingBy(FormFieldBo::getPageId));
3253:         for (Map.Entry<Long, List<FormFieldBo>> entry : pageAnswerMap.entrySet()) {
3254:             if (exist.containsKey(entry.getKey())) {
3255:                 doUpdatePageAns(entry.getValue(), exist.get(entry.getKey()), formAnswers, entry.getKey(),fieldMap);
3256:             } else {
3257:                 doAddPageAns(entry.getValue(), formAnswers, entry.getKey(),fieldMap);
3258:             }
3259:         }
3260:         if (updateUserInfo) {
3261:             //是否需要同步更新用户字段答案
3262:             updateUserInfoByAnswers(formAnswers);
3263:         }
3264:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ExpertServiceImpl sig=updateExpertInfoByForm(com.shy.db.entity.ZpExpertInfo,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L426-L429 incomingBranch=None
```java
 426:     @Override
 427:     public void updateExpertInfoByForm(ZpExpertInfo expert, List<FormFieldBo> answers) {
 428:         expertFormService.updateExpertInfoByForm(expert, answers);
 429:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ExpertCoreServiceImpl sig=getExpertById(java.lang.Long) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112 incomingBranch=None
```java
 109:     @Override
 110:     public ZpExpertInfo getExpertById(Long id) {
 111:         return expertInfoMapper.selectByPrimaryKey(id);
 112:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445 incomingBranch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)
```java
4411:     @Override
4412:     public Boolean checkUniqueField(Integer shId, Long formId, Long userId, List<FormFieldBo> answers, Long recordId) {
4413:         boolean pass = true;
4414:         List<XhyFormField> fields = getCheckUniqueFields(shId, formId);
4415:         if(CollUtil.isEmpty(fields)){
4416:             return true;
4417:         }
4418:         Map<Long, XhyFormField> fieldIdMap = fields.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
4419:         List<SearchFieldVo> conditions = answers.stream().filter(e -> fieldIdMap.containsKey(e.getId())).map(e -> {
4420:             SearchFieldVo fieldVo = new SearchFieldVo();
4421:             XhyFormField field = fieldIdMap.get(e.getId());
4422:             fieldVo.setSelect(FormFieldTypeEnum.hasOption(field.getParamType()));
4423:             fieldVo.setFieldName(field.getFieldName());
4424:             fieldVo.setFieldId(e.getId());
4425:             if(CollUtil.isNotEmpty(e.getAnswerItems())){
4426:                 if(e.getAnswerItems().get(0).getBizValue() != null){
4427:                     fieldVo.setOptionId(e.getAnswerItems().get(0).getBizValue());
4428:                 }
4429:                 if(e.getAnswerItems().get(0).getAnswer() != null){
4430:                     fieldVo.setKeyword(e.getAnswerItems().get(0).getAnswer());
4431:                 }
4432:             }
4433:             fieldVo.setCanVague(false);
4434:             return fieldVo;
4435:         }).collect(Collectors.toList());
4436:         if(CollUtil.isNotEmpty(conditions)){
4437:             List<XhyFormAnswer> formAnswers = getByConditions(shId, formId, userId, conditions, Lists.newArrayList("id, record_id"));
4438:             if(recordId != null){
4439:                 //如果是编辑表单，则需要将当前记录过滤掉在做比较
4440:                 formAnswers = formAnswers.stream().filter(e -> !Objects.equals(e.getRecordId(), recordId)).collect(Collectors.toList());
4441:             }
4442:             pass = CollUtil.isEmpty(formAnswers);
4443:         }
4444:         return pass;
4445:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231 incomingBranch=None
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

### [10] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=fillAnswerFields(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3266-L3285 incomingBranch=None
```java
3266:     private Map<Long, XhyFormField> fillAnswerFields(Integer shId, List<FormFieldBo> answers) {
3267:         List<Long> fieldIds = answers.stream().map(FormFieldBo::getId).distinct().collect(Collectors.toList());
3268:         Map<Long, XhyFormField> fieldMap = getFieldByIds(shId, fieldIds);
3269:         //如果通过字段id没有查到数据，那么id应该是常量池id，即通过表单对象反射生成的
3270:         answers.forEach(e -> {
3271:             Integer idx = e.getIdx();
3272:             List<FormAnswerItem> answerItems = e.getAnswerItems();
3273:             XhyFormField formField = fieldMap.get(e.getId());
3274:             if (formField == null) {
3275:                 log.info("=====填充表单答案字段未找到原字段映射：{}", JsonUtils.objectToJson(e));
3276:             } else {
3277:                 BeanUtils.copyProperties(formField, e);
3278:             }
3279:             e.setAnswerItems(answerItems);
3280:             e.setIdx(idx);
3281:         });
3282:         //移除未找到的字段
3283:         answers.removeIf(e -> !fieldMap.containsKey(e.getId()));
3284:         return fieldMap;
3285:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=dealSubFormAnswer(java.util.List,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3287-L3299 incomingBranch=None
```java
3287:     private void dealSubFormAnswer(List<FormFieldBo> subFormAnswers, Integer shId, Long recordId) {
3288:         if (CollUtil.isEmpty(subFormAnswers)) {
3289:             return;
3290:         }
3291:         subFormAnswers.stream().map(e -> {
3292:             XhyFormAnswer subFormAnswer = new XhyFormAnswer();
3293:             subFormAnswer.setShId(shId);
3294:             subFormAnswer.setAnswers(e.getSubFormAnswers());
3295:             subFormAnswer.setFormId(e.getRefForm());
3296:             subFormAnswer.setRecordId(recordId);
3297:             return subFormAnswer;
3298:         }).forEach(e -> saveAnswers(e, false));
3299:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=doUpdatePageAns(java.util.List,java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3498-L3552 incomingBranch=L3254 if (exist.containsKey(entry.getKey()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=doAddPageAns(java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3301-L3310 incomingBranch=L3254 else !(exist.containsKey(entry.getKey()))
```java
3301:     private void doAddPageAns(List<FormFieldBo> answerList, XhyFormAnswer formAnswer, Long pageId, Map<Long, XhyFormField> fieldMap) {
3302:         Map<Integer, List<FormFieldBo>> idxMap = answerList.stream().collect(Collectors.groupingBy(FormFieldBo::getIdx));
3303:         List<XhyFormAnswer> formAnswers = idxMap.entrySet().stream().map(e ->
3304:                 dealAns(formAnswer, pageId, e.getKey(), e.getValue(), null, fieldMap)).collect(Collectors.toList());
3305: 
3306:         //处理字段选项计数
3307:         dealOptionCounter(fieldMap, Collections.emptyList(), answerList);
3308: 
3309:         batchInsertAnswer(formAnswers);
3310:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=updateUserInfoByAnswers(com.shy.db.entity.XhyFormAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5186-L5222 incomingBranch=L3260 if (updateUserInfo)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.ExpertFormServiceImpl sig=updateExpertInfoByForm(com.shy.db.entity.ZpExpertInfo,java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L391-L439 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getCheckUniqueFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L238-L243 incomingBranch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)
```java
 238:     public List<XhyFormField> getCheckUniqueFields(Integer shId, Long formId){
 239:         ZPExample example = new ZPExample(XhyFormField.class);
 240:         example.or().andEqualTo("formId", formId).andEqualTo("shId", shId)
 241:                 .andEqualTo("checkUnique", 1).andEqualTo("deleted", 0);
 242:         return fieldMapper.selectByExample(example);
 243:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getByConditions(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4344-L4352 incomingBranch=L4436 if (CollUtil.isNotEmpty(conditions))
```java
4344:     @Override
4345:     public List<XhyFormAnswer> getByConditions(Integer shId, Long formId, Long userId, List<SearchFieldVo> conditions, List<String> resultProperties) {
4346:         setStaticFieldId(conditions);
4347:         String result = "*";
4348:         if(CollUtil.isNotEmpty(resultProperties)){
4349:             result = StringUtils.join(resultProperties, ",");
4350:         }
4351:         return answerMapper.getByConditions(formId, userId, conditions, result);
4352:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [19] role=component depth=4 class=com.shy.db.service.support.FormFieldReadSupport sig=getFormAllFields(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1490-L1498 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=dealOptionCounter(java.util.Map,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4307-L4321 incomingBranch=L3254 if (exist.containsKey(entry.getKey()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=dealAns(com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.lang.Integer,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3312-L3352 incomingBranch=L3526 if (existIdx.containsKey(entry.getKey()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=batchInsertAnswer(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3451-L3457 incomingBranch=L3254 if (exist.containsKey(entry.getKey()))
```java
3451:     @Override
3452:     public void batchInsertAnswer(List<XhyFormAnswer> xhyFormAnswers) {
3453:         if (xhyFormAnswers.isEmpty()) {
3454:             return;
3455:         }
3456:         answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers);
3457:     }
```

### [24] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=batchUpdateAnswer(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3573 incomingBranch=L3254 if (exist.containsKey(entry.getKey()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
