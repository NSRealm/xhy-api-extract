# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::f1fc3b98ad5f24db`
- routeId: `f1fc3b98ad5f24db`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/update_member_card`
- resolvedPath: `/mina/wx/update_member_card`
- controller: `WxacodeController`
- handlerSignature: `com.shy.wx.controller.WxacodeController#updateMemberCard(java.lang.Integer,com.shy.common.dto.BizCardInfo,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java`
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
| shId | queryOrForm | java.lang.Integer | True |  |  |
| bizCardInfo | modelAttribute | com.shy.common.dto.BizCardInfo | False |  |  |
| userId | queryOrForm | java.lang.Long | True |  |  |
| companyId | queryOrForm | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 401 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L79-L81`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java#L131`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101`、`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type_ref, xhy_company, xhy_form_answer, xhy_form_field, xhy_global_form_config, xhy_practitioner, xhy_practitioner_registration, xhy_practitioner_type_config, xhy_user, zp_company_content, zp_login, zp_member_industry
- tablesWritten: xhy_company, xhy_form_answer, xhy_member, xhy_user, zp_company_content, zp_member_industry

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.insertSelective(formAnswer) | branch=L3738 if (exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742 | via=InsertSelectiveMapper.insertSelective
- #3 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByPrimaryKeySelective(exist) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.selectByPrimaryKey(company.getId()) | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=zp_company_content | operation=companyContentMapper.selectByPrimaryKey(companyContent.getId()) | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.insertSelective(companyContent) | branch=L110 if (content == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=write | sqlOp=DML | table=zp_company_content | operation=companyContentMapper.updateByPrimaryKeySelective(companyContent) | branch=L110 else !(content == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=write | sqlOp=DML | table=xhy_company | operation=companyMapper.updateByPrimaryKeySelective(company) | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #10 | kind=write | sqlOp=DML | table=xhy_member | operation=memberMapper.updateByPrimaryKeySelective(member) | branch=L248 if (memberFormDto.getMemberId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L112 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #11 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166 | via=dao-method-heuristic
- #12 | kind=write | sqlOp=DML | table=xhy_user | operation=userMapper.updateByPrimaryKeySelective(user) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #13 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) | branch=L71 if (!adds.isEmpty()) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72 | via=dao-method-heuristic
- #14 | kind=write | sqlOp=UPDATE | table=xhy_user | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #15 | kind=write | sqlOp=UPDATE | table=xhy_form_answer | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #16 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_company | operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48
- #17 | kind=write | sqlOp=UPDATE | table=xhy_form_answer | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #18 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner_registration | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #19 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #20 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_actor_type_ref | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #21 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_practitioner_type_config | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #22 | kind=read | sqlOp=UPDATE_JOIN_READ | table=xhy_company | operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60
- #23 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExampleLimitOne(example) | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51 | via=dao-method-heuristic
- #24 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | branch=L117 if (company.getIndustryIds() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294 | via=SelectByExampleMapper.selectByExample
- #25 | kind=write | sqlOp=DML | table=zp_member_industry | operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) | branch=L117 if (company.getIndustryIds() != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #26 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L231 if (company.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3738 else !(exist == null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.NeedLoginException | via=throw | status=200 | branch=L130 if (login.getUserId() == 0) | snippet=new NeedLoginException() | ev=xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java#L131
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L100 if (company == null || company.getId() == null) | snippet=new ValidateException("数据异常!") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101
- #3 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L167 if (user != null) | snippet=new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}",user.getUsername(),user.getCompanyName()) | ev=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.WxUserInfoServiceImpl | method=updateMemberCard(com.shy.common.dto.bizForm.UserFormDto,com.shy.common.dto.bizForm.CompanyFormDto,com.shy.common.dto.bizForm.MemberFormDto,java.lang.Integer) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/WxUserInfoServiceImpl.java#L228
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.CompanyWriteServiceImpl | method=update(com.shy.db.entity.XhyCompany) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberFormServiceImpl | method=updateWithFields(java.lang.Integer,com.shy.common.dto.bizForm.MemberFormDto) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L106

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#2 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#3 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#4 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=41 | reason=LLM 源码切片仅保留前 24/41 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_form_answer ← operation=answerMapper.insertSelective(formAnswer) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742；branch=L3738 if (exist == null)
- 表 xhy_form_answer ← operation=answerMapper.updateByPrimaryKeySelective(exist) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749；branch=L3738 else !(exist == null)
- 表 zp_company_content ← operation=companyContentMapper.insertSelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111；branch=L110 if (content == null)
- 表 zp_company_content ← operation=companyContentMapper.updateByPrimaryKeySelective(companyContent) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114；branch=L110 else !(content == null)
- 表 xhy_company ← operation=companyMapper.updateByPrimaryKeySelective(company) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116；branch=L231 if (company.getCompanyId() > 0)
- 表 xhy_member ← operation=memberMapper.updateByPrimaryKeySelective(member) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L112；branch=L248 if (memberFormDto.getMemberId() > 0)
- 表 xhy_user ← operation=userMapper.updateByPrimaryKeySelective(user) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71
- 表 zp_member_industry ← operation=memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72；branch=L71 if (!adds.isEmpty())
- 表 xhy_user ← operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181；branch=L231 if (company.getCompanyId() > 0)
- 表 xhy_form_answer ← operation=companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181；branch=L231 if (company.getCompanyId() > 0)
- 表 xhy_form_answer ← operation=companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC... callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183；branch=L231 if (company.getCompanyId() > 0)
- 表 zp_member_industry ← operation=memberIndustryMapper.updateByExampleSelective(memberIndustry,example) callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288；branch=L117 if (company.getIndustryIds() != null)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 23 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 401, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxacodeController sig=updateMemberCard(java.lang.Integer,com.shy.common.dto.BizCardInfo,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxacodeController.java#L122-L146 incomingBranch=None
```java
 122:     @PostMapping("/update_member_card")
 123:     @ApiDeprecated(version = "4.2")
 124:     public Object updateMemberCard(@RequestParam Integer shId, BizCardInfo bizCardInfo,
 125:                                    @RequestParam Long userId, @RequestParam Long companyId) {
 126:         ZpLogin login = loginService.getByUserId(userId);
 127:         if (login == null) {
 128:             return ResponseUtil.unauthorized();
 129:         }
 130:         if (login.getUserId() == 0) {
 131:             throw new NeedLoginException();
 132:         }
 133:         CompanyFormDto company = new CompanyFormDto();
 134:         BeanUtils.copyProperties(bizCardInfo, company);
 135:         MemberFormDto memberFormDto = new MemberFormDto();
 136:         BeanUtils.copyProperties(bizCardInfo, memberFormDto);
 137:         UserFormDto user = new UserFormDto();
 138:         BeanUtils.copyProperties(bizCardInfo, user);
 139: 
 140:         memberFormDto.setMemberId(login.getMemberId());
 141:         user.setUserId(userId);
 142:         company.setCompanyId(companyId);
 143: 
 144:         int result = wxUserInfoService.updateMemberCard(user, company, memberFormDto, shId);
 145:         return ResponseUtil.ok(result);
 146:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.LoginServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L344-L347 incomingBranch=None
```java
 344:     @Override
 345:     public ZpLogin getByUserId(Long userId) {
 346:         return loginQuerySupport.getByUserId(userId);
 347:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.WxUserInfoServiceImpl sig=updateMemberCard(com.shy.common.dto.bizForm.UserFormDto,com.shy.common.dto.bizForm.CompanyFormDto,com.shy.common.dto.bizForm.MemberFormDto,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/WxUserInfoServiceImpl.java#L227-L265 incomingBranch=None
```java
 227:     @Override
 228:     @Transactional(rollbackFor = Exception.class)
 229:     public int updateMemberCard(UserFormDto user, CompanyFormDto company, MemberFormDto memberFormDto, Integer shId) {
 230:         XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 231:         if (company.getCompanyId() > 0) {
 232:             XhyCompany exist = companyService.findById(company.getCompanyId(), false);
 233:             company.setCompanyName(exist.getCompanyName());
 234:             company.setWorkPlace(null);
 235: 
 236:             XhyCompany xhyCompany = new XhyCompany();
 237:             BeanUtils.copyProperties(company, xhyCompany);
 238:             xhyCompany.setId(company.getCompanyId());
 239:             companyService.update(xhyCompany);
 240: 
 241:             XhyFormAnswer formAnswer = new XhyFormAnswer();
 242:             formAnswer.setShId(shId);
 243:             formAnswer.setRecordId(xhyCompany.getId());
 244:             formAnswer.setFormId(formConfig.getCompanyPool());
 245:             formAnswer.setAnswer(company.assembleAnswerMap());
 246:             formService.saveUserFieldAnswer(formAnswer);
 247:         }
 248:         if (memberFormDto.getMemberId() > 0) {
 249:             memberService.updateWithFields(shId, memberFormDto);
 250:         }
 251:         user.setNativeCode(null);
 252:         XhyUser xhyUser =  new XhyUser();
 253:         BeanUtils.copyProperties(user, xhyUser);
 254:         xhyUser.setId(user.getUserId());
 255:         userService.checkMobileWithId(shId, user.getMobile(), user.getUserId());
 256:         userService.updateById(xhyUser);
 257: 
 258:         XhyFormAnswer formAnswer = new XhyFormAnswer();
 259:         formAnswer.setShId(shId);
 260:         formAnswer.setRecordId(user.getUserId());
 261:         formAnswer.setFormId(formConfig.getUserPool());
 262:         formAnswer.setAnswer(user.assembleAnswerMap());
 263:         formService.saveUserFieldAnswer(formAnswer);
 264:         return 1;
 265:     }
```

### [4] role=component depth=2 class=com.shy.db.service.support.LoginQuerySupport sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L33-L43 incomingBranch=None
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

### [5] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=None
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.CompanyServiceImpl sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31 incomingBranch=L231 if (company.getCompanyId() > 0)
```java
  28:     @Override
  29:     public XhyCompany findById(Long companyId, boolean withContent) {
  30:         return companyQueryService.findById(companyId, withContent);
  31:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.CompanyServiceImpl sig=update(com.shy.db.entity.XhyCompany) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L43-L46 incomingBranch=L231 if (company.getCompanyId() > 0)
```java
  43:     @Override
  44:     public void update(XhyCompany company) {
  45:         companyWriteService.update(company);
  46:     }
```

### [8] role=other depth=2 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=assembleAnswerMap() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L48-L142 incomingBranch=L231 if (company.getCompanyId() > 0)
```java
  48:     /**
  49:      * 根据是否为会员相关表单，组装并返回表单答案的映射集合
  50:      * 此方法主要用于处理表单数据，通过反射机制获取当前对象的字段信息，并结合表单答案数据，
  51:      * 生成一个映射集合，其中键为表单字段ID，值为该字段的答案列表
  52:      *
  53:      * @return 返回一个Map，其中包含表单字段ID与答案列表的映射
  54:      */
  55:     default Map<String, List<FormAnswerItem>> assembleAnswerMap(){
  56:         // 通过反射获取当前类的所有字段
  57:         Class<? extends BizFormDtoToFieldAnswer> clazz = this.getClass();
  58:         Field[] fields = ReflectUtil.getFields(clazz);
  59: 
  60:         // 获取表单答案列表
  61:         List<FormFieldBo> formAnswers = getFormAnswers();
  62:         // 创建一个映射集合，用于存放表单字段ID与答案列表的对应关系
  63:         Map<String, List<FormAnswerItem>> answerMap = new HashMap<>();
  64:         if (formAnswers != null) {
  65:             formAnswers.forEach(e -> {
  66:                 if (CollUtil.isNotEmpty(e.getAnswerItems()) && FormFieldTypeEnum.DATE.getCode().equals(e.getParamType())) {
  67:                     e.getAnswerItems().forEach(a -> a.setAnswer(a.getAnswer().replace('/', '-')));
  68:                 }
  69:             });
  70:             // 根据是否为会员相关表单，将表单答案流转换为字段ID与答案列表的映射，并合并到answerMap中
  71:             Map<String, List<FormAnswerItem>> fieldAnswerMap = formAnswers.stream().collect(Collectors
  72:                     .toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a));
  73:             answerMap.putAll(fieldAnswerMap);
  74:         }
  75:         //如果不需要合并实体类中的属性值，直接返回answerMap
  76:         if (!needAssemblePropertyAnswerMap()) {
  77:             return answerMap;
  78:         }
  79: 
  80:         // 获取实体对象中的所有属性，并转换为表单字段和答案的集合
  81:         Map<String, List<FormAnswerItem>> propertyValueMap = Arrays.stream(fields)
  82:                 // 过滤掉带有Ignore注解的字段或带有BizField注解的字段
  83:                 .filter(e -> !e.isAnnotationPresent(Ignore.class) && !e.isAnnotationPresent(BizField.class))
  84:                 .map(e -> {
  85:                     // 设置字段可访问
  86:                     e.setAccessible(true);
  87:                     try {
  88:                         Object val = e.get(this); // 获取字段值
  89:                         // 如果字段值为空，则跳过当前字段
  90:                         if (val == null) {
  91:                             return null;
  92:                         }
  93:                         // 如果属性ID映射中不存在当前字段名，则记录错误并跳过
  94:                         if (PROPERTY_ID_MAP.get(e.getName()) == null) {
  95:                             return null;
  96:                         }
  97:                         FormFieldBo formFieldBo = new FormFieldBo();
  98:                         formFieldBo.setFieldProperty(e.getName()); // 设置字段名称
  99:                         formFieldBo.setId(PROPERTY_ID_MAP.get(e.getName())); // 设置字段ID
 100:                         //如果表单答案中存在当前字段ID的答案项，则跳过
 101:                         if (answerMap.containsKey(formFieldBo.getId().toString())) {
 102:                             return null;
 103:                         }
 104:                         List<FormAnswerItem> answerItems = new ArrayList<>(); // 答案项列表
 105:                         // 根据字段类型处理字段值
 106:                         if (e.getType().equals(Date.class)) {
 107:                             // 处理日期类型字段
 108:                             String ans = DateUtils.formatDate(((Date) val), "yyyy-MM-dd");
 109:                             FormAnswerItem item = new FormAnswerItem();
 110:                             item.setAnswer(ans);
 111:                             answerItems.add(item);
 112:                         } else if (e.getType().equals(LocalDate.class)) {
 113:                             // 处理LocalDate类型字段
 114:                             String ans = LocalDateTimeUtil.format(((LocalDate) val), "yyyy-MM-dd");
 115:                             FormAnswerItem item = new FormAnswerItem();
 116:                             item.setAnswer(ans);
 117:                             answerItems.add(item);
 118:                         } else {
 119:                             // 处理其他基本类型字段
 120:                             FormAnswerItem item = new FormAnswerItem();
 121:                             // 对特定字段名进行特殊值转换
 122:                             if (StaticFieldPool.GENDER.getFieldProperty().equals(e.getName())) {
 123:                                 item.setAnswer(GenderEnum.getByGender(val.toString()));
 124:                                 item.setBizValue(val.toString());
 125:                             } else {
 126:                                 item.setAnswer(val.toString());
 127:                             }
 128:                             answerItems.add(item);
 129:                         }
 130:                         formFieldBo.setAnswerItems(answerItems); // 设置答案项列表
 131:                         return formFieldBo;
 132:                     } catch (IllegalAccessException ex) {
 133:                         logger.error(ex.getMessage());
 134:                     }
 135:                     return null;
 136:                 })
 137:                 .filter(Objects::nonNull)
 138:                 .collect(Collectors.toMap(e -> e.getId().toString(), FormFieldBo::getAnswerItems, (a, b) -> a));
 139:         // 将实体对象的属性值映射合并到答案映射中
 140:         answerMap.putAll(propertyValueMap);
 141:         return answerMap;
 142:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.FormServiceImpl sig=saveUserFieldAnswer(com.shy.db.entity.XhyFormAnswer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751 incomingBranch=L231 if (company.getCompanyId() > 0)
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

### [10] role=service depth=2 class=com.shy.db.service.impl.MemberServiceImpl sig=updateWithFields(java.lang.Integer,com.shy.common.dto.bizForm.MemberFormDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L600-L603 incomingBranch=L248 if (memberFormDto.getMemberId() > 0)
```java
 600:     @Override
 601:     public void updateWithFields(Integer shId, MemberFormDto memberForm) {
 602:         memberFormService.updateWithFields(shId, memberForm);
 603:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L247-L250 incomingBranch=None
```java
 247:     @Override
 248:     public void checkMobileWithId(Integer shId, String mobile, Long id) {
 249:         userWriteService.checkMobileWithId(shId, mobile, id);
 250:     }
```

### [12] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=updateById(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L78-L81 incomingBranch=None
```java
  78:     @Override
  79:     public void updateById(XhyUser user) {
  80:         userWriteService.updateById(user);
  81:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=None
```java
  35:     @Override
  36:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
  37:         // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
  38:         return formConfigMapper.selectByPrimaryKey(shId);
  39:     }
```

### [14] role=service depth=3 class=com.shy.db.service.CompanyQueryService sig=findById(java.lang.Long,boolean) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24 incomingBranch=L231 if (company.getCompanyId() > 0)
```java
  24:     XhyCompany findById(Long companyId, boolean withContent);
```

### [15] role=service depth=3 class=com.shy.db.service.impl.CompanyWriteServiceImpl sig=update(com.shy.db.entity.XhyCompany) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L97-L121 incomingBranch=L231 if (company.getCompanyId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=other depth=3 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=getFormAnswers() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L34-L38 incomingBranch=L231 if (company.getCompanyId() > 0)
```java
  34:     /**
  35:      * 获取当前对象的表单答案列表。
  36:      * @return 表单答案列表
  37:      */
  38:     List<FormFieldBo> getFormAnswers();
```

### [17] role=other depth=3 class=com.shy.common.itfc.BizFormDtoToFieldAnswer sig=needAssemblePropertyAnswerMap() file=xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L40-L46 incomingBranch=L231 if (company.getCompanyId() > 0)
```java
  40:     /**
  41:      * 获取当前对象是否需要在答案中合并属性值。
  42:      * @return 获取当前对象是否需要在答案中合并属性值
  43:      */
  44:     default Boolean needAssemblePropertyAnswerMap(){
  45:         return false;
  46:     }
```

### [18] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434 incomingBranch=L231 if (company.getCompanyId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L3738 if (exist == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230 incomingBranch=L3738 else !(exist == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.FormServiceImpl sig=resetAnswerMapKey(com.shy.db.entity.XhyFormAnswer,com.shy.db.entity.XhyFormAnswer,java.util.Map) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3753-L3755 incomingBranch=L3738 else !(exist == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=3 class=com.shy.db.service.impl.MemberFormServiceImpl sig=updateWithFields(java.lang.Integer,com.shy.common.dto.bizForm.MemberFormDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L105-L121 incomingBranch=L248 if (memberFormDto.getMemberId() > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.db.service.impl.UserWriteServiceImpl sig=checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L158-L170 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.UserWriteServiceImpl sig=updateById(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L63-L72 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
