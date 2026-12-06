# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a3a43ebba8bb33cf`
- routeId: `a3a43ebba8bb33cf`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/${minaCp.name}/wx/signUp/getBatchUserFee`
- resolvedPath: `/mina/wx/signUp/getBatchUserFee`
- controller: `WxSignUpController`
- handlerSignature: `com.shy.wx.controller.WxSignUpController#getBatchUserFee(com.shy.db.dto.BatchUserSignFeeDto,java.lang.String,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java`
- handlerSummary: 批量获取多人报名费用
- handlerDoc: 会员端多人报名批量预览费用，沿用单人算价接口按协会和 openId 解析当前登录会员。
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
| batchUserSignFeeDto | body | com.shy.db.dto.BatchUserSignFeeDto | True |  |  |
| wx_user_openid | queryOrForm | java.lang.String | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 401 | json | application/json |  |
| 2 | return | 200 | 0 | json | application/json |  |
| 3 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（20 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L79-L81`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L357`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L377`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L378`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L357`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L377`、`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L378`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_company_employee_permission, xhy_fee_type, xhy_global_config, xhy_member, xhy_member_offer, xhy_member_user, xhy_sign_up_fee, xhy_sign_up_info, xhy_user, xhy_voucher, zp_chamber_branch, zp_chamber_discount, zp_expert_info, zp_job, zp_login, zp_pay_invoice_setting
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L96 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=feeMapper.getFeeByIdsWithTypeInfo(batch) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L219 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L25-34 | dynamicTags=foreach
- #3 | kind=read | sqlOp=SELECT | table=xhy_fee_type | operation=feeMapper.getFeeByIdsWithTypeInfo(batch) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L219 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L25-34 | dynamicTags=foreach
- #4 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByPrimaryKey(id) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L726 if (!companyIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getByMemberIds(memberIds) | branch=L786 if (!additionalMemberIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L241 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1266-1274 | dynamicTags=foreach
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberMapper.getByMemberIds(memberIds) | branch=L786 if (!additionalMemberIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L241 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1266-1274 | dynamicTags=foreach
- #9 | kind=read | sqlOp=SELECT | table=xhy_company | operation=memberMapper.getByMemberIds(memberIds) | branch=L786 if (!additionalMemberIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L241 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1266-1274 | dynamicTags=foreach
- #10 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #11 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExample(example) | branch=L836 if (!context.companyMemberLogin || multiAttendeePricing || activityUnitAttendeePricing) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L32 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L635 if (!idCardOnly.isEmpty()) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L160 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExampleLimitOne(example) | branch=L641 if (!matchedKeys.contains(idCard) && matchedKeys.stream().anyMatch(key -> idCard.equalsIgnoreCase(String...) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=xhy_company | operation=companyMapper.getExistCompanyMemberByCompanyNames(shId,companyNames) | branch=L698 if (!companyNames.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L188 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L198-208 | dynamicTags=foreach
- #15 | kind=read | sqlOp=SELECT | table=xhy_member | operation=companyMapper.getExistCompanyMemberByCompanyNames(shId,companyNames) | branch=L698 if (!companyNames.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L188 | xmlEvidence=xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L198-208 | dynamicTags=foreach
- #16 | kind=read | sqlOp=SELECT | table=xhy_company_employee_permission | operation=companyEmployeePermissionMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L58 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=zp_chamber_discount | operation=chamberDiscountMapper.selectByExampleLimitOne(example) | branch=L822 if (context.globalConfig != null && Boolean.TRUE.equals(context.globalConfig.getOpenDiscount())) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L421 | via=dao-method-heuristic
- #18 | kind=read | sqlOp=SELECT | table=xhy_voucher | operation=voucherMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L77 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L635 if (!idCardOnly.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #20 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L635 if (!idCardOnly.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #21 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L635 if (!idCardOnly.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L635 if (!idCardOnly.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L635 if (!idCardOnly.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=zp_pay_invoice_setting | operation=settingMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L50 | via=dao-method-heuristic
- #25 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L635 if (!idCardOnly.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.NeedLoginException | via=throw | status=200 | branch=L356 if (login.getUserId() == 0) | snippet=new NeedLoginException() | ev=xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L357
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto == null,"批量费用预览参数不能为空！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L377
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto.getShId() == null || dto.getShId() <= 0,"shId不能为空！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L378
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto.getSuId() == null || dto.getSuId() <= 0,"suId不能为空！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L379
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(userId == null || userId <= 0,"未找到当前登录用户！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L380
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(CollUtil.isEmpty(userFeeList),"请传入报名人员信息！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L383
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto.getSignUpCount() == null || dto.getSignUpCount() < 1,"报名人数参数错误！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L384
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto.getSignUpCount() > MAX_BATCH_USER_FEE_COUNT,"一次最多预览{}名报名人员！",MAX_BATCH_USER_FEE_COUNT) | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L385
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(userFeeList.size() > dto.getSignUpCount(),"报名人数参数错误！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L388
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Boolean.TRUE.equals(dto.getMultiRegister()),"批量费用预览必须处于多人报名流程！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L389
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(loginUser == null || !Objects.equals(loginUser.getShId(),dto.getShId()),"当前登录用户不属于该协会！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L393
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(signUpInfo == null || Boolean.TRUE.equals(signUpInfo.getDeleted()) || !Objects.equals(signUpInfo.getShId(),dto.getShId()),"未找到当前协会的报名配置！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L397
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (!allDirectCompanyRegister) | snippet=AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanMultiRegister()),"当前报名事项未开启多人报名！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L409
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L407 if (!allDirectCompanyRegister) | snippet=AssertUtils.error(multiRegisterLimit != null && multiRegisterLimit > 0 && dto.getSignUpCount() > multiRegisterLimit,"报名人数超过多人报名上限！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L412
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(fee.getShId(),shId) || !Objects.equals(fee.getSuId(),suId),"所选票种不属于当前报名事项！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L487
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L441 if (!Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister())) | snippet=new ValidateException("未开启单位报名！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L442
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L444 if (!Boolean.FALSE.equals(signUpInfo.getCompanyAuditRequired())) | snippet=new ValidateException("单位报名审核开启，请走单位预报名！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L445
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L404 if (hasDirectCompanyRegister) | snippet=AssertUtils.error(companyId == null || companyId <= 0,"请选择代表单位！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L460
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L463 if (!Objects.equals(directCompanyId,companyId)) | snippet=new ValidateException("同一批单位报名必须选择同一个代表单位！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L464
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L404 if (hasDirectCompanyRegister) | snippet=AssertUtils.error(company == null || !Objects.equals(company.getShId(),signUpInfo.getShId()),"代表单位不属于当前协会！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L468
- #21 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L1262 if (fee == null || Boolean.TRUE.equals(fee.getDeleted())) | snippet=new BizException("所选票种已删除，请重新选择！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1263
- #22 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L1265 if (Boolean.FALSE.equals(fee.getOnline())) | snippet=new BizException("所选票种已下线，请重新选择！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1266
- #23 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L629 if (requireMobile) | snippet=AssertUtils.error(StringUtils.isBlank(userInfo.getMobile()),"用户手机号不能为空！") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L630
- #24 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L1549 if (signUpFee == null) | snippet=new BizException("票种/费用不存在或已失效，请重新选择") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1550

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.SignUpFeeServiceImpl | method=getBatchUserFee(com.shy.db.dto.BatchUserSignFeeDto,java.lang.Long,java.lang.Long) | evidence=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L357

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=101 | reason=LLM 源码切片仅保留前 24/101 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 16 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 401, 426, 443, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxSignUpController sig=getBatchUserFee(com.shy.db.dto.BatchUserSignFeeDto,java.lang.String,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L345-L361 incomingBranch=None
```java
 345:     /**
 346:      * 会员端多人报名批量预览费用，沿用单人算价接口按协会和 openId 解析当前登录会员。
 347:      */
 348:     @PostMapping("getBatchUserFee")
 349:     @Operation(summary = "批量获取多人报名费用")
 350:     public Object getBatchUserFee(@RequestBody @Validated BatchUserSignFeeDto batchUserSignFeeDto,
 351:                                   @RequestParam(name = "wx_user_openid") String openId, @RequestUser(false) Long userId) {
 352:         ZpLogin login = loginService.getByOpenId(batchUserSignFeeDto.getShId(), openId);
 353:         if (login == null || (userId != null && userId > 0 && !Objects.equals(userId, login.getUserId()))) {
 354:             return ResponseUtil.unauthorized();
 355:         }
 356:         if (login.getUserId() == 0) {
 357:             throw new NeedLoginException();
 358:         }
 359:         return ResponseUtil.ok(signUpFeeService.getBatchUserFee(batchUserSignFeeDto,
 360:                 login.getUserId(), login.getMemberId()));
 361:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.LoginServiceImpl sig=getByOpenId(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L89-L97 incomingBranch=None
```java
  89:     @Override
  90:     public ZpLogin getByOpenId(Integer shId, String openid) {
  91:         ZPExample example = new ZPExample(ZpLogin.class);
  92:         Example.Criteria criteria = example.or().andEqualTo("wxOpenId", openid).andEqualTo("deleted", 0);
  93:         if (shId != null) {
  94:             criteria.andEqualTo("shId", shId);
  95:         }
  96:         return loginMapper.selectByExampleLimitOne(example);
  97:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=getBatchUserFee(com.shy.db.dto.BatchUserSignFeeDto,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L354-L371 incomingBranch=None
```java
 354:     /**
 355:      * 会员端多人报名批量费用预览：只做费用计算，不写报名记录或用户资料。
 356:      */
 357:     @DataSource(DataSourceType.WRITE)
 358:     @Override
 359:     public List<SingleUserSignFeeVo> getBatchUserFee(BatchUserSignFeeDto batchUserSignFeeDto,
 360:                                                       Long userId, Long memberId) {
 361:         BatchUserFeeContext context = validateBatchUserFeeRequest(batchUserSignFeeDto, userId);
 362:         List<Long> feeIds = collectBatchFeeIds(batchUserSignFeeDto.getUserFeeList());
 363:         Map<Long, XhySignUpFee> feeMap = getFeeByIds(feeIds);
 364:         validateBatchFeeOwnership(batchUserSignFeeDto.getShId(), batchUserSignFeeDto.getSuId(), feeIds, feeMap);
 365:         if (feeIds.isEmpty()) {
 366:             return buildEmptyBatchFeeResult(batchUserSignFeeDto.getUserFeeList().size());
 367:         }
 368:         // 先建立本次请求的只读快照，确保后续人员循环只做内存判断和金额计算。
 369:         prepareBatchUserFeeContext(batchUserSignFeeDto, context, memberId);
 370:         return calculateBatchUserFee(batchUserSignFeeDto, feeMap, context);
 371:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=validateBatchUserFeeRequest(com.shy.db.dto.BatchUserSignFeeDto,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L373-L419 incomingBranch=None
```java
 373:     /**
 374:      * 校验批量预览的登录人、报名配置和人员数量，所有失败都在计算前抛出，避免返回部分结果。
 375:      */
 376:     private BatchUserFeeContext validateBatchUserFeeRequest(BatchUserSignFeeDto dto, Long userId) {
 377:         AssertUtils.error(dto == null, "批量费用预览参数不能为空！");
 378:         AssertUtils.error(dto.getShId() == null || dto.getShId() <= 0, "shId不能为空！");
 379:         AssertUtils.error(dto.getSuId() == null || dto.getSuId() <= 0, "suId不能为空！");
 380:         AssertUtils.error(userId == null || userId <= 0, "未找到当前登录用户！");
 381: 
 382:         List<BatchUserSignFeeItemDto> userFeeList = dto.getUserFeeList();
 383:         AssertUtils.error(CollUtil.isEmpty(userFeeList), "请传入报名人员信息！");
 384:         AssertUtils.error(dto.getSignUpCount() == null || dto.getSignUpCount() < 1, "报名人数参数错误！");
 385:         AssertUtils.error(dto.getSignUpCount() > MAX_BATCH_USER_FEE_COUNT,
 386:                 "一次最多预览{}名报名人员！", MAX_BATCH_USER_FEE_COUNT);
 387:         // userFeeList 可能省略无票种人员，但不能比客户端声明的当前列表总人数更多。
 388:         AssertUtils.error(userFeeList.size() > dto.getSignUpCount(), "报名人数参数错误！");
 389:         AssertUtils.error(!Boolean.TRUE.equals(dto.getMultiRegister()),
 390:                 "批量费用预览必须处于多人报名流程！");
 391: 
 392:         XhyUser loginUser = userService.getById(userId);
 393:         AssertUtils.error(loginUser == null || !Objects.equals(loginUser.getShId(), dto.getShId()),
 394:                 "当前登录用户不属于该协会！");
 395: 
 396:         XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(dto.getSuId());
 397:         AssertUtils.error(signUpInfo == null || Boolean.TRUE.equals(signUpInfo.getDeleted())
 398:                 || !Objects.equals(signUpInfo.getShId(), dto.getShId()), "未找到当前协会的报名配置！");
 399:         boolean hasDirectCompanyRegister = userFeeList.stream()
 400:                 .anyMatch(item -> Boolean.TRUE.equals(item.getDirectCompanyRegister()));
 401:         boolean allDirectCompanyRegister = userFeeList.stream()
 402:                 .allMatch(item -> Boolean.TRUE.equals(item.getDirectCompanyRegister()));
 403:         assertDirectCompanyPreviewAllowed(signUpInfo, hasDirectCompanyRegister);
 404:         if (hasDirectCompanyRegister) {
 405:             assertDirectCompanyRepresentative(signUpInfo, userFeeList);
 406:         }
 407:         if (!allDirectCompanyRegister) {
 408:             // 历史配置可能为空，按平台默认开启处理；混有普通人员的批量预览仍受多人报名开关限制。
 409:             AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanMultiRegister()), "当前报名事项未开启多人报名！");
 410:             // 限报人数属于「多人报名」配置项，整批单位报名不受它约束（活动总人数上限在提交时校验）。
 411:             Integer multiRegisterLimit = signUpInfo.getMultiRegisterLimit();
 412:             AssertUtils.error(multiRegisterLimit != null && multiRegisterLimit > 0
 413:                     && dto.getSignUpCount() > multiRegisterLimit, "报名人数超过多人报名上限！");
 414:         }
 415: 
 416:         // 先完整校验所有人员和费用参数，再开始查询票种，保证异常时整批失败。
 417:         userFeeList.forEach(this::validateBatchUserFeeItem);
 418:         return new BatchUserFeeContext(signUpInfo, loginUser);
 419:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=collectBatchFeeIds(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L472-L479 incomingBranch=None
```java
 472:     /**
 473:      * 收集去重后的票种 id，保持第一次出现的顺序，便于稳定复用一次票种查询结果。
 474:      */
 475:     private List<Long> collectBatchFeeIds(List<BatchUserSignFeeItemDto> userFeeList) {
 476:         LinkedHashSet<Long> feeIds = new LinkedHashSet<>();
 477:         userFeeList.forEach(item -> item.getMultiFees().forEach(fee -> feeIds.add(fee.getFeeId())));
 478:         return new ArrayList<>(feeIds);
 479:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=getFeeByIds(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L213-L221 incomingBranch=None
```java
 213:     @Override
 214:     public Map<Long, XhySignUpFee> getFeeByIds(List<Long> feeIds) {
 215:         if (feeIds.isEmpty()) {
 216:             return new HashMap<>(0);
 217:         }
 218:         // 费用票种数量可能随多人和附加费增长，统一分批查询避免超长 IN 退化为全表扫描。
 219:         return BatchExecutor.batch(feeIds, batch -> feeMapper.getFeeByIdsWithTypeInfo(batch))
 220:                 .stream().collect(Collectors.toMap(XhySignUpFee::getId, e -> e));
 221:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=validateBatchFeeOwnership(java.lang.Integer,java.lang.Long,java.util.List,java.util.Map) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L481-L490 incomingBranch=None
```java
 481:     private void validateBatchFeeOwnership(Integer shId, Long suId, List<Long> feeIds,
 482:                                            Map<Long, XhySignUpFee> feeMap) {
 483:         validateOnlineFees(feeIds, feeMap);
 484:         for (Long feeId : feeIds) {
 485:             XhySignUpFee fee = feeMap.get(feeId);
 486:             // 票种 id 不能跨协会或跨报名事项复用，避免只校验 suId 存在导致租户串数据。
 487:             AssertUtils.error(!Objects.equals(fee.getShId(), shId) || !Objects.equals(fee.getSuId(), suId),
 488:                     "所选票种不属于当前报名事项！");
 489:         }
 490:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=buildEmptyBatchFeeResult(int) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L512-L518 incomingBranch=L365 if (feeIds.isEmpty())
```java
 512:     private List<SingleUserSignFeeVo> buildEmptyBatchFeeResult(int size) {
 513:         List<SingleUserSignFeeVo> result = new ArrayList<>(size);
 514:         for (int index = 0; index < size; index++) {
 515:             result.add(new SingleUserSignFeeVo());
 516:         }
 517:         return result;
 518:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=prepareBatchUserFeeContext(com.shy.db.dto.BatchUserSignFeeDto,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L534-L552 incomingBranch=None
```java
 534:     /**
 535:      * 预取批量算价所需的全部只读数据；人员循环不能再向数据库、远程服务或缓存发起调用。
 536:      */
 537:     private void prepareBatchUserFeeContext(BatchUserSignFeeDto batchDto,
 538:                                              BatchUserFeeContext context, Long memberId) {
 539:         context.loginMember = memberId == null ? null : memberService.getMemberById(memberId);
 540:         context.companyMemberLogin = isActiveCompanyMember(context.loginMember);
 541:         context.signUpCount = getSignUpCount(batchDto.getSignUpCount());
 542:         context.multiRegister = Boolean.TRUE.equals(batchDto.getMultiRegister())
 543:                 || context.signUpCount > 1;
 544: 
 545:         List<UserFormDto> userInfos = copyBatchUserInfos(batchDto);
 546:         preloadBatchUsers(batchDto.getShId(), userInfos, context, true);
 547:         preloadBatchCompanyData(batchDto.getShId(), userInfos, context);
 548:         preloadBatchMemberData(context);
 549:         preloadBatchDiscountData(batchDto.getShId(), userInfos, context);
 550:         context.voucherMap = loadBatchVouchers(batchDto);
 551:         context.personContexts = buildBatchPersonContexts(userInfos, context);
 552:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=calculateBatchUserFee(com.shy.db.dto.BatchUserSignFeeDto,java.util.Map,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L492-L510 incomingBranch=None
```java
 492:     private List<SingleUserSignFeeVo> calculateBatchUserFee(BatchUserSignFeeDto batchDto,
 493:                                                              Map<Long, XhySignUpFee> feeMap,
 494:                                                              BatchUserFeeContext context) {
 495:         List<SingleUserSignFeeVo> result = new ArrayList<>(batchDto.getUserFeeList().size());
 496:         for (int index = 0; index < batchDto.getUserFeeList().size(); index++) {
 497:             BatchUserSignFeeItemDto item = batchDto.getUserFeeList().get(index);
 498:             if (item.getMultiFees().isEmpty()) {
 499:                 // 无票种时沿用单人接口的零费用响应，但仍保留人员下标对应关系。
 500:                 result.add(new SingleUserSignFeeVo());
 501:                 continue;
 502:             }
 503:             BatchUserFeePersonContext personContext = context.personContexts.get(index);
 504:             SingleUserSignFeeVo feeVo = calPersonFees(item.getMultiFees(), feeMap, context, personContext);
 505:             // 券金额只从快照读取且每人重新计算，保持原有“每人独立抵扣”口径。
 506:             dealVoucher(item.getVoucherId(), feeVo, context.voucherMap);
 507:             result.add(feeVo);
 508:         }
 509:         return result;
 510:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [12] role=component depth=3 class=com.shy.db.service.support.SignUpInfoQuerySupport sig=getSignUpInfoById(java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L24-L29 incomingBranch=None
```java
  24:     /**
  25:      * 按 id 取报名活动信息（与原 SignUpInfoService.getSignUpInfoById 等价）
  26:      */
  27:     public XhySignUpInfo getSignUpInfoById(Long id) {
  28:         return signUpInfoMapper.selectByPrimaryKey(id);
  29:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=assertDirectCompanyPreviewAllowed(com.shy.db.entity.XhySignUpInfo,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L434-L447 incomingBranch=None
```java
 434:     /**
 435:      * 费用预览也必须和正式提交一样校验直接单位报名开关，避免审核开启时预览出代表单位价、提交却被拒绝。
 436:      */
 437:     private void assertDirectCompanyPreviewAllowed(XhySignUpInfo signUpInfo, boolean directCompanyRegister) {
 438:         if (!directCompanyRegister) {
 439:             return;
 440:         }
 441:         if (!Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister())) {
 442:             throw new ValidateException("未开启单位报名！");
 443:         }
 444:         if (!Boolean.FALSE.equals(signUpInfo.getCompanyAuditRequired())) {
 445:             throw new ValidateException("单位报名审核开启，请走单位预报名！");
 446:         }
 447:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=assertDirectCompanyRepresentative(com.shy.db.entity.XhySignUpInfo,java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L449-L470 incomingBranch=L404 if (hasDirectCompanyRegister)
```java
 449:     /**
 450:      * 直接单位报名预览仍按正式提交口径校验代表单位，避免关闭多人报名后只移除开关校验而放过缺失/混用单位。
 451:      */
 452:     private void assertDirectCompanyRepresentative(XhySignUpInfo signUpInfo, List<BatchUserSignFeeItemDto> userFeeList) {
 453:         Long directCompanyId = null;
 454:         for (BatchUserSignFeeItemDto item : userFeeList) {
 455:             if (!Boolean.TRUE.equals(item.getDirectCompanyRegister())) {
 456:                 continue;
 457:             }
 458:             Long companyId = item.getCompanyId() != null && item.getCompanyId() > 0
 459:                     ? item.getCompanyId() : item.getDelegateCompany();
 460:             AssertUtils.error(companyId == null || companyId <= 0, "请选择代表单位！");
 461:             if (directCompanyId == null) {
 462:                 directCompanyId = companyId;
 463:             } else if (!Objects.equals(directCompanyId, companyId)) {
 464:                 throw new ValidateException("同一批单位报名必须选择同一个代表单位！");
 465:             }
 466:         }
 467:         XhyCompany company = companyService.findById(directCompanyId, false);
 468:         AssertUtils.error(company == null || !Objects.equals(company.getShId(), signUpInfo.getShId()),
 469:                 "代表单位不属于当前协会！");
 470:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=validateOnlineFees(java.util.List,java.util.Map) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1255-L1269 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=3 class=com.shy.db.service.impl.MemberServiceImpl sig=getMemberById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L914-L917 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=isActiveCompanyMember(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1091-L1095 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=getSignUpCount(java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1772-L1774 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=copyBatchUserInfos(com.shy.db.dto.BatchUserSignFeeDto) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L554-L563 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=preloadBatchUsers(java.lang.Integer,java.util.List,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext,boolean) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L615-L662 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=preloadBatchCompanyData(java.lang.Integer,java.util.List,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L686-L731 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=preloadBatchMemberData(com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L771-L816 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=preloadBatchDiscountData(java.lang.Integer,java.util.List,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L818-L844 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=3 class=com.shy.db.service.impl.SignUpFeeServiceImpl sig=loadBatchVouchers(com.shy.db.dto.BatchUserSignFeeDto) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L867-L877 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
