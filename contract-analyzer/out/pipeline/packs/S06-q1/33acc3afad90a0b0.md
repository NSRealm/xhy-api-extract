# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::33acc3afad90a0b0`
- routeId: `33acc3afad90a0b0`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/user/addContact`
- resolvedPath: `/mina/wx/user/addContact`
- controller: `WxUserController`
- handlerSignature: `com.shy.wx.controller.WxUserController#addContact(com.shy.common.dto.bizForm.UserFormDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java`
- handlerSummary: 添加联络人
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| contact | body | com.shy.common.dto.bizForm.UserFormDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（21 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L382`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L385`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L386`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_form_answer, xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_member, xhy_member_user, xhy_user, zp_company_content, zp_honesty_wx_evaluate, zp_member_industry
- tablesWritten: xhy_form_answer, xhy_member_user, xhy_user, zp_login

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L380 if (contact.getMemberId() == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsers(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsers(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #4 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUser(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUser(memberId) | branch=L795 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUser(memberId) | branch=L802 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUser(memberId) | branch=L802 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356
- #8 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsers(memberId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #9 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsers(memberId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362
- #10 | kind=write | sqlOp=DML | table=xhy_member_user | operation=memberUserMapper.insertSelective(memberUser) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1135 | via=InsertSelectiveMapper.insertSelective
- #11 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | branch=L377 if (needCheck) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #12 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(companyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L76 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #13 | kind=read | sqlOp=SELECT | table=zp_company_content | operation=companyContentMapper.selectByPrimaryKey(companyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L80 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #14 | kind=read | sqlOp=SELECT | table=zp_honesty_wx_evaluate | operation=companyMapper.getAverage(companyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L84 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L61-63
- #15 | kind=write | sqlOp=DML | table=zp_login | operation=loginMapper.updateByExampleSelective(login,example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L70 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #16 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L225 if (fieldBo == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExampleLimitOne(example) | branch=L225 if (fieldBo == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106 | via=dao-method-heuristic
- #18 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L129 | via=SelectByExampleMapper.selectByExample
- #19 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.insertSelective(user) | branch=L297 if (exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80 | via=InsertSelectiveMapper.insertSelective
- #20 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L297 else !(exist == null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #21 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #22 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L635 if (id != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #23 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L647 if (StringUtils.isNotBlank(user.getMobile())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118 | via=dao-method-heuristic
- #24 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | branch=L81 if (StringUtils.isBlank(user.getPassword())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #25 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L611 | via=dao-method-heuristic
- #26 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #27 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #28 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L656 if (StringUtils.isNotBlank(user.getIdCard())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150 | via=dao-method-heuristic
- #29 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyPoolMapper.selectByExampleLimitOne(example) | branch=L589 else !(requestCompanyId != null && requestCompanyId > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801 | via=dao-method-heuristic
- #30 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #31 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #32 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #33 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #34 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #35 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #36 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #37 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #38 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L93 else !(CollUtil.isNotEmpty(user.getFormAnswers())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #39 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #40 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L380 if (contact.getMemberId() == null) | snippet=AssertUtils.error(member == null,"未找到单位会员信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L382
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(contact.getMemberId() == null,"会员id不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L385
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(contact.getFormAnswers()),"表单信息不能为空！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L386
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("该手机号已是代表人或联络人！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L392
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException("该手机号已是联络人！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L396
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L377 if (needCheck) | snippet=AssertUtils.error(!globalConfig.getContactEditable(),"不允许修改联系人信息") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L479
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #8 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | snippet=new ValidateException("手机号/身份证不能为空") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L297 else !(exist == null) | snippet=AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L637 if (exist == null || exist.getId() == null) | snippet=new ValidateException("参数错误，未找到用户信息！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | snippet=new ValidateException("保存失败，用户手机号已存在") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | snippet=new ValidateException("请输入手机号码！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | snippet=new ValidateException(msg) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L589 if (requestCompanyId != null && requestCompanyId > 0) | snippet=AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！") | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #21 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #22 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberWriteServiceImpl | method=addContact(com.shy.common.dto.bizForm.UserFormDto,boolean) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L374
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283
- tx#4 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.UserWriteServiceImpl | method=insertUser(com.shy.db.entity.XhyUser) | evidence=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75
- tx#5 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(MemberModifyEvent.builder().memberId(memberId).build()) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L194
- ev#2 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221
- ev#3 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#4 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#5 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#7 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#8 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#9 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#10 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#11 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=88 | reason=LLM 源码切片仅保留前 24/88 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_member_user ← operation=memberUserMapper.insertSelective(memberUser) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1135
- 表 zp_login ← operation=loginMapper.updateByExampleSelective(login,example) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L70
- 表 xhy_user ← operation=userMapper.insertSelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80；branch=L297 if (exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71；branch=L297 else !(exist == null)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348；branch=L81 if (StringUtils.isBlank(user.getPassword()))
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 31 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxUserController sig=addContact(com.shy.common.dto.bizForm.UserFormDto) file=xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java#L321-L327 incomingBranch=None
```java
 321:     @PostMapping("addContact")
 322:     @Operation(summary="添加联络人")
 323:     @Idempotent
 324:     public Object addContact(@RequestBody UserFormDto contact) {
 325:         Long userId = memberService.addContact(contact, true);
 326:         return ResponseUtil.ok(userId);
 327:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberServiceImpl sig=addContact(com.shy.common.dto.bizForm.UserFormDto,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L256-L259 incomingBranch=None
```java
 256:     @Override
 257:     public Long addContact(UserFormDto contact, boolean needCheck) {
 258:         return memberWriteService.addContact(contact, needCheck);
 259:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberWriteServiceImpl sig=addContact(com.shy.common.dto.bizForm.UserFormDto,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L373-L414 incomingBranch=None
```java
 373:     @Override
 374:     @Transactional(rollbackFor = Exception.class)
 375:     @OpLogAnnotation(ADD_CONTACT)
 376:     public Long addContact(UserFormDto contact, boolean needCheck) {
 377:         if (needCheck) {
 378:             checkContactEditable(contact.getShId());
 379:         }
 380:         if (contact.getMemberId() == null) {
 381:             XhyMember member = memberQueryService.getByCompanyId(contact.getCompanyId());
 382:             AssertUtils.error(member == null, "未找到单位会员信息！");
 383:             contact.setMemberId(member.getId());
 384:         }
 385:         AssertUtils.error(contact.getMemberId() == null, "会员id不能为空！");
 386:         AssertUtils.error(CollUtil.isEmpty(contact.getFormAnswers()), "表单信息不能为空！");
 387:         contact.fillPropertyValues();
 388: 
 389:         List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(contact.getMemberId(), null);
 390:         userList.stream().filter(e -> needCheck && contact.getMobile().equals(e.getMobile())).findAny()
 391:                 .ifPresent(e -> {
 392:                     throw new ValidateException("该手机号已是代表人或联络人！");
 393:                 });
 394:         userList.stream().filter(e -> e.getUserType() == 3 && contact.getMobile().equals(e.getMobile())).findAny()
 395:                 .ifPresent(e -> {
 396:                     throw new ValidateException("该手机号已是联络人！");
 397:                 });
 398: 
 399:         contact.getFormAnswers().forEach(f -> f.setId(f.getRefId()));
 400: 
 401:         XhyCompany company = companyQueryService.findById(contact.getCompanyId());
 402:         if (company != null) {
 403:             contact.setCompanyName(company.getCompanyName());
 404:         }
 405:         contact.setAuthStatus(true);
 406:         orchestrationHandler.ensureContactCompanyNameFormField(contact);
 407: 
 408:         String opCode = needCheck ? OpEnum.COMPANY_ADMIN.getCode() : OpEnum.SYSTEM_ADMIN.getCode();
 409:         orchestrationHandler.updatePersonInfo(contact, opCode, true, true);
 410:         memberUserService.add(contact);
 411:         orchestrationHandler.bindingMemberByUserId(contact.getUserId(), contact.getMemberId());
 412:         orchestrationHandler.publishMemberModify(contact.getMemberId());
 413:         return contact.getUserId();
 414:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.MemberWriteServiceImpl sig=checkContactEditable(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L477-L480 incomingBranch=L377 if (needCheck)
```java
 477:     private void checkContactEditable(Integer shId) {
 478:         XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
 479:         AssertUtils.error(!globalConfig.getContactEditable(), "不允许修改联系人信息");
 480:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByCompanyId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L150-L155 incomingBranch=L380 if (contact.getMemberId() == null)
```java
 150:     @Override
 151:     public XhyMember getByCompanyId(Long companyId) {
 152:         ZPExample example = new ZPExample(XhyMember.class);
 153:         example.or().andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
 154:         return memberMapper.selectByExampleLimitOne(example);
 155:     }
```

### [6] role=other depth=3 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=fillPropertyValues() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L230-L312 incomingBranch=None
```java
 230:     /**
 231:      * 根据表单答案填充实体类的属性值。
 232:      * 该方法通过反射获取当前类的所有字段，并根据表单答案的属性和值来设置字段的值。
 233:      * 支持的字段类型包括Date、List、LocalDate以及基本数据类型和其包装类。
 234:      * 对于标注了Ignore注解的字段，不会进行填充。
 235:      */
 236:     default void fillPropertyValues(){
 237:         // 获取当前类的所有字段
 238:         Field[] fields = ReflectUtil.getFields(this.getClass());
 239:         // 获取表单答案
 240:         List<FormFieldBo> formAnswers = getFormAnswers();
 241:         // 如果表单答案为空，则直接返回
 242:         if (CollUtil.isEmpty(formAnswers)) {
 243:             return;
 244:         }
 245:         // 过滤并映射表单答案，按字段属性分组
 246:         Map<String, List<FormAnswerItem>> propertyMap = formAnswers.stream().filter(e -> StringUtils.isNotBlank(e.getFieldProperty()))
 247:                 .collect(Collectors.toMap(FormFieldBo::getFieldProperty, FormFieldBo::getAnswerItems, FunctionUtils.mapMergeThrow("字段重复")));
 248:         // 遍历所有字段，对非忽略注解的字段进行值设置
 249:         Arrays.stream(fields).filter(e -> !e.isAnnotationPresent(Ignore.class)).forEach(e -> {
 250:             // 设置字段可访问
 251:             e.setAccessible(true);
 252:             // 根据字段名获取对应的表单答案项
 253:             List<FormAnswerItem> items = propertyMap.get(e.getName());
 254:             try {
 255:                 // 如果有答案项，则根据字段类型设置字段值
 256:                 if (CollUtil.isNotEmpty(items)) {
 257:                     if (e.getType().equals(Date.class)) {
 258:                         // 对于Date类型，解析答案并设置
 259:                         String answer = items.get(0).getAnswer();
 260:                         Date ans = DateUtils.parseDate(answer);
 261:                         e.set(this, ans);
 262:                     } else if (e.getType().equals(List.class)) {
 263:                         // 对于List类型，解析答案项并转换为Integer列表设置
 264:                         List<Integer> ans = items.stream().map(FormAnswerItem::getBizValue).filter(StringUtils::isNotBlank).map(Integer::parseInt)
 265:                                 .collect(Collectors.toList());
 266:                         e.set(this, ans);
 267:                     } else if (e.getType().equals(LocalDate.class)) {
 268:                         // 对于LocalDate类型，解析答案设置
 269:                         String answer = items.get(0).getAnswer();
 270:                         LocalDate localDate;
 271:                         try {
 272:                             localDate = LocalDateTimeUtil.parseDate(answer, "yyyy-MM-dd");
 273:                         }catch (Exception ignore){
 274:                             localDate = LocalDateTimeUtil.parseDate(answer, "yyyy/MM/dd");
 275:                         }
 276:                         e.set(this, localDate);
 277:                     } else {
 278:                         // 对于其他类型，根据字段名和答案进行特殊处理或直接设置答案
 279:                         String answer = items.get(0).getAnswer();
 280:                         String bizValue = items.get(0).getBizValue();
 281:                         if (StaticFieldPool.GENDER.getFieldProperty().equals(e.getName())) {
 282:                             // 对于gender字段，通过答案获取对应的枚举值设置
 283:                             e.set(this, GenderEnum.getByDesc(answer));
 284:                         } else if (!e.isAnnotationPresent(BizField.class)) {
 285:                             // 如果字段没有标注BizField注解，直接设置答案
 286:                             e.set(this, answer);
 287:                         } else {
 288:                             // 如果字段标注了BizField注解，根据类型转换bizValue后设置
 289:                             bizValue = bizValue == null ? answer : bizValue;
 290:                             if (StringUtils.isBlank(bizValue)) {
 291:                                 return;
 292:                             }
 293:                             if (bizValue.matches("^\\d+$")) {
 294:                                 if (e.getType().equals(Integer.class)) {
 295:                                     e.set(this, Integer.parseInt(bizValue));
 296:                                 } else if (e.getType().equals(Long.class)) {
 297:                                     e.set(this, Long.parseLong(bizValue));
 298:                                 } else if (e.getType().equals(String.class)) {
 299:                                     e.set(this, bizValue);
 300:                                 }
 301:                             } else {
 302:                                 e.set(this, bizValue);
 303:                             }
 304:                         }
 305:                     }
 306:                 }
 307:             } catch (Exception ex) {
 308:                 // 记录字段访问异常
 309:                 logger.error("{}字段映射失败：{},错误信息：{}", this.getClass().getName(), items, ex.getMessage());
 310:             }
 311:         });
 312:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIdAndUserType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L793-L807 incomingBranch=None
```java
 793:     @Override
 794:     public List<XhyUser> getByMemberIdAndUserType(Long memberId, Integer userType) {
 795:         if (userType == null) {
 796:             List<XhyUser> contactUsers = memberUserMapper.getContactUsers(memberId);
 797:             XhyUser delegateUser = memberUserMapper.getDelegateUser(memberId);
 798:             contactUsers.add(delegateUser);
 799:             return contactUsers.stream().filter(Objects::nonNull)
 800:                     .sorted(Comparator.comparingInt(XhyUser::getUserType)).collect(Collectors.toList());
 801:         }
 802:         if (userType == 1) {
 803:             XhyUser delegateUser = memberUserMapper.getDelegateUser(memberId);
 804:             return Collections.singletonList(delegateUser);
 805:         }
 806:         return memberUserMapper.getContactUsers(memberId);
 807:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=findById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L57-L60 incomingBranch=None
```java
  57:     @Override
  58:     public XhyCompany findById(Long companyId) {
  59:         return findById(companyId, false);
  60:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=ensureContactCompanyNameFormField(com.shy.common.dto.bizForm.UserFormDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L220-L237 incomingBranch=None
```java
 220:     @Override
 221:     public void ensureContactCompanyNameFormField(UserFormDto contact) {
 222:         FormFieldBo fieldBo = contact.getFormAnswers().stream()
 223:                 .filter(e -> COMPANY_NAME.getFieldProperty().equals(e.getFieldProperty()))
 224:                 .findAny().orElse(null);
 225:         if (fieldBo == null) {
 226:             XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(contact.getShId());
 227:             XhyFormField field = formService.getFieldByProperty(contact.getShId(), formConfig.getUserPool(),
 228:                     COMPANY_NAME.getFieldProperty());
 229:             if (field != null) {
 230:                 fieldBo = field.trans2Bo();
 231:                 fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(contact.getCompanyName())));
 232:                 contact.getFormAnswers().add(fieldBo);
 233:             }
 234:         } else {
 235:             fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(contact.getCompanyName())));
 236:         }
 237:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L66-L69 incomingBranch=None
```java
  66:     @Override
  67:     public void updatePersonInfo(UserFormDto user, String opName, boolean syncForm, boolean fromAdmin) {
  68:         userService.updatePersonInfo(user, opName, syncForm, fromAdmin);
  69:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=add(com.shy.common.dto.bizForm.UserFormDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1125-L1136 incomingBranch=None
```java
1125:     @Override
1126:     public void add(UserFormDto contact) {
1127:         XhyMemberUser memberUser = new XhyMemberUser();
1128:         memberUser.setShId(contact.getShId());
1129:         memberUser.setUserId(contact.getUserId());
1130:         memberUser.setMemberId(contact.getMemberId());
1131:         memberUser.setTagId(contact.getContactTagId());
1132:         memberUser.setId(SequenceUtils.getLongSequence());
1133:         memberUser.setCreateTime(new Date());
1134:         memberUser.setUpdateTime(new Date());
1135:         memberUserMapper.insertSelective(memberUser);
1136:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=bindingMemberByUserId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L81-L84 incomingBranch=None
```java
  81:     @Override
  82:     public void bindingMemberByUserId(Long userId, Long memberId) {
  83:         loginWriteService.bindingMemberByUserId(userId, memberId);
  84:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.MemberWriteOrchestrationSupport sig=publishMemberModify(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L192-L195 incomingBranch=None
```java
 192:     @Override
 193:     public void publishMemberModify(Long memberId) {
 194:         SpringUtil.publishEvent(MemberModifyEvent.builder().memberId(memberId).build());
 195:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59 incomingBranch=L377 if (needCheck)
```java
  56:     @Override
  57:     public XhyGlobalConfig getGlobalConfig(Integer shId) {
  58:         return globalConfigMapper.selectByPrimaryKey(shId);
  59:     }
```

### [15] role=other depth=4 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=getFormAnswers() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L34-L38 incomingBranch=None
```java
  34:     /**
  35:      * 获取当前对象的表单答案列表。
  36:      * @return 表单答案列表
  37:      */
  38:     List<FormFieldBo> getFormAnswers();
```

### [16] role=other depth=4 class=com.shy.common.util.FunctionUtils sig=mapMergeThrow(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L18-L22 incomingBranch=None
```java
  18:     public static <T> BinaryOperator<T> mapMergeThrow(String message) {
  19:         return (a,b) -> {
  20:             throw new ValidateException(message);
  21:         };
  22:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.CompanyQueryServiceImpl sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L71-L88 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=L225 if (fieldBo == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByProperty(java.lang.Integer,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1586-L1590 incomingBranch=L225 if (fieldBo == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L506-L510 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.LoginWriteServiceImpl sig=bindingMemberByUserId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L63-L71 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=component depth=5 class=com.shy.db.service.support.CompanyPoolFormSupport sig=enrichCompanyDetail(com.shy.db.entity.XhyCompany) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L57-L67 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=L225 if (fieldBo == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
