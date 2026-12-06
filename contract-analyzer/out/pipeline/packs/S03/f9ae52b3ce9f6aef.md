# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::f9ae52b3ce9f6aef`
- routeId: `f9ae52b3ce9f6aef`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/minaAdmin/apply_user/payByAdmin`
- resolvedPath: `/minaAdmin/apply_user/payByAdmin`
- controller: `MinaAdminMemberApplyController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaAdminMemberApplyController#payByAdmin(java.lang.Long,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java`
- handlerSummary: 秘书处代支付
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [aop.idempotent] 并发防重幂等锁（@Idempotent）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64`、`xhy-common/src/main/java/com/shy/common/annotation/Idempotent.java#L28-L48`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L137`、`xhy-common/src/main/java/com/shy/common/util/IdempotentKeyUtil.java#L35-L246`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| applyId | queryOrForm | java.lang.Long | True |  |  |
| payTicket | queryOrForm | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（19 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L61`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L62`、`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L432`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_admin, xhy_admin_user_role, xhy_form_answer, xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_member_apply, xhy_member_apply_type, xhy_pay_log, xhy_practitioner_type_config, xhy_user, zp_cert, zp_chamber, zp_login, zp_pay_invoice_setting, zp_pay_notify, zp_subscribe_template, zp_wx_mp_authorize, zp_wx_open_fans
- tablesWritten: xhy_form_answer, xhy_pay_log, xhy_user_message, zp_invoice_record, zp_pay_notify

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByPrimaryKey(applyId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1217 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByPrimaryKey(notifyId) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L490 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_pay_log | operation=payLogMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1472 | via=dao-method-heuristic
- #5 | kind=write | sqlOp=DML | table=xhy_pay_log | operation=payLogMapper.insertSelective(payLog) | branch=L87 if (payLog == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037 | via=InsertSelectiveMapper.insertSelective
- #6 | kind=read | sqlOp=SELECT | table=zp_pay_invoice_setting | operation=settingMapper.selectByExampleLimitOne(example) | branch=L66 if (payId == null || payId == 0) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L50 | via=dao-method-heuristic
- #7 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.insertSelective(payNotify) | branch=L183 if (payNotify.getId() == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184 | via=InsertSelectiveMapper.insertSelective
- #8 | kind=write | sqlOp=DML | table=zp_pay_notify | operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) | branch=L183 else !(payNotify.getId() == null) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #9 | kind=read | sqlOp=SELECT | table=xhy_member_apply_type | operation=memberApplyTypeMapper.selectByExampleLimitOne(example) | branch=L712 else !(apply.getApplyType() == 13) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306 | via=dao-method-heuristic
- #10 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #11 | kind=read | sqlOp=SELECT | table=xhy_practitioner_type_config | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #12 | kind=read | sqlOp=SELECT | table=zp_cert | operation=practitionerTypeConfigMapper.getTypeInfo(practitionerType) | branch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102
- #13 | kind=write | sqlOp=DML | table=zp_invoice_record | operation=invoiceRecordMapper.insertSelective(record) | branch=L66 if (payId == null || payId == 0) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89 | via=InsertSelectiveMapper.insertSelective
- #14 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(roleExample) | branch=L194 if (!userIds.isEmpty()) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExample(branchExample) | branch=L465 if (StringUtils.isNotBlank(payTicket)) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218 | via=SelectByExampleMapper.selectByExample
- #16 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList) | branch=L434 if (!messageList.isEmpty()) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | branch=L746 if (apply.getMemberType() == 1) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #18 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L709 if (apply.getApplyType() == 12) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #19 | kind=read | sqlOp=SELECT | table=xhy_admin_user_role | operation=adminUserRoleMapper.selectByExample(example) | branch=L465 if (StringUtils.isNotBlank(payTicket)) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=xhyGlobalConfigMapper.selectByPrimaryKey(shId) | branch=L66 if (payId == null || payId == 0) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #21 | kind=write | sqlOp=DML | table=xhy_user_message | operation=userMessageMapper.insertSelective(message) | branch=L151 if (messageType != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164 | via=InsertSelectiveMapper.insertSelective
- #22 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #24 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | branch=L465 if (StringUtils.isNotBlank(payTicket)) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #25 | kind=read | sqlOp=SELECT | table=zp_wx_mp_authorize | operation=zpWxMpAuthorizeMapper.selectOneByExample(example) | branch=L465 if (StringUtils.isNotBlank(payTicket)) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50 | via=SelectOneByExampleMapper.selectOneByExample
- #26 | kind=read | sqlOp=SELECT | table=zp_wx_open_fans | operation=zpWxOpenFansMapper.selectOneByExample(example) | branch=L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | callSite=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63 | via=SelectOneByExampleMapper.selectOneByExample
- #27 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242 | via=SelectByExampleMapper.selectByExample
- #28 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L4436 if (CollUtil.isNotEmpty(conditions)) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #29 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36 | via=SelectByExampleMapper.selectByExample
- #30 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497 | via=SelectByExampleMapper.selectByExample
- #31 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456 | via=dao-method-heuristic
- #32 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.batchUpdateSelective(updateList) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572 | via=dao-method-heuristic
- #33 | kind=write | sqlOp=DML | table=xhy_form_answer | operation=answerMapper.updateByExampleSelective(answer,example) | branch=L3254 if (exist.containsKey(entry.getKey())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #34 | kind=read | sqlOp=SELECT | table=zp_login | operation=loginMapper.selectByExampleLimitOne(example) | branch=L465 if (StringUtils.isNotBlank(payTicket)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42 | via=dao-method-heuristic
- #35 | kind=read | sqlOp=SELECT | table=zp_subscribe_template | operation=templateMapper.selectOneByExample(example) | branch=L465 if (StringUtils.isNotBlank(payTicket)) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30 | via=SelectOneByExampleMapper.selectOneByExample
- #36 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L465 if (StringUtils.isNotBlank(payTicket)) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(memberApply == null,"未找到申请记录") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L61
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(memberApply.getProcessId() == null,"未找到申请流程") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L62
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L431 if (checkInvoice && payInvoiceSetting != null && payInvoiceSetting.getTicketMust() != null && payInvoice...) | snippet=AssertUtils.error(!order.getInvoice() || CollUtil.isEmpty(order.getInvoiceHeaderAnswer().getAnswers()),"发票信息必填！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L432
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L434 if (order.isLivePay() && payInvoiceSetting != null && !payInvoiceSetting.getLivePay()) | snippet=new ValidateException("暂不支持现场支付！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L435
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L448 if (notify.getPayStatus() != null && notify.getPayStatus() == 1) | snippet=new ValidateException("订单已支付，请刷新页面查看！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L449
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2017 if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) | snippet=new ValidateException("当前用户已经提交退款申请， 请勿重复提交") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2018
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L66 if (payId == null || payId == 0) | snippet=AssertUtils.error(CollUtil.isEmpty(order.getInvoiceHeaderAnswer().getAnswers()),"发票信息必填！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L221
- #8 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L712 else !(apply.getApplyType() == 13) | snippet=AssertUtils.error(applyType == null || applyType.getFormId() == 0,"未找到对应会员类型的申请表单！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L92 if (names.size() > 1 && StringUtils.isNotBlank(selected)) | snippet=AssertUtils.error(!names.contains(selected),"开票项目名称不正确") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/util/InvoiceNameUtils.java#L93
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L128 if (CollUtil.isEmpty(businessInfos)) | snippet=new ValidateException("发票信息保存失败，无效的税号！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L129
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L133 if (businessInfo == null) | snippet=new ValidateException("发票信息保存失败，发票抬头错误！") | ev=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L134
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232
- #14 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233
- #15 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234
- #16 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L106 if (record.getInvoiceHeaderAnswer() != null) | snippet=AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235
- #17 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | snippet=AssertUtils.error(!pass,"您已提交，请勿重复提交") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240
- #18 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L1294 if (diff < 0) | snippet=AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296
- #19 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L3260 if (updateUserInfo) | snippet=new ValidateException(message) | ev=xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20
- #20 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L465 if (StringUtils.isNotBlank(payTicket)) | snippet=new ValidateException("邮件发送失败!") | ev=xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberApplyPayServiceImpl | method=payMemberApplyByAdmin(com.shy.db.entity.XhyMemberApply,java.lang.String) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L59
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.pay.handler.AbstractPayHandler | method=handlerAfterNotify(com.shy.db.entity.TkPayNotify) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L102
- tx#3 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.InvoiceServiceImpl | method=addRecord(com.shy.db.entity.ZpInvoiceRecord) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L86
- tx#4 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85
- tx#5 annotation=Async | src=@Async | classFqn=com.shy.db.service.impl.SubscribeTemplateServiceImpl | method=push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum,com.shy.common.enums.SmsSendSourceEnum) | evidence=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91
- tx#6 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.FormServiceImpl | method=saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=hasKey | snippet=redisUtil.hasKey(Constants.REFUND_KEY + subjectId) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2017
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.REFUND_KEY + subjectId,"1",3600) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2023
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=hasKey | snippet=redisTemplate.hasKey(key) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#13 owner=cn.hutool.extra.spring.SpringUtil | method=publishEvent | snippet=SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto,OpEnum.PERSON.getCode(),true,false)) | branch=L3260 if (updateUserInfo) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221
- ev#14 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":"+ a.getId()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49
- ev#15 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(key) | branch=L1294 if (diff < 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295
- ev#16 owner=com.shy.common.util.RedisUtil | method=incr | snippet=redisUtil.incr(key,diff) | branch=L1304 if (diff != 0) | evidence=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305
- ev#17 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#18 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#19 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L47 if (e.getCounterEnable() && e.getOption() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#20 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209
- ev#21 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#22 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L1304 if (diff != 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211
- ev#23 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | branch=L465 if (StringUtils.isNotBlank(payTicket)) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#24 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | branch=L465 if (StringUtils.isNotBlank(payTicket)) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=117 | reason=LLM 源码切片仅保留前 24/117 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_pay_notify ← operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L459
- 表 xhy_pay_log ← operation=payLogMapper.insertSelective(payLog) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2037；branch=L87 if (payLog == null)
- 表 zp_pay_notify ← operation=payNotifyMapper.insertSelective(payNotify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L184；branch=L183 if (payNotify.getId() == null)
- 表 zp_pay_notify ← operation=payNotifyMapper.updateByPrimaryKeySelective(payNotify) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L186；branch=L183 else !(payNotify.getId() == null)
- 表 zp_invoice_record ← operation=invoiceRecordMapper.insertSelective(record) callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L89；branch=L66 if (payId == null || payId == 0)
- 表 xhy_user_message ← operation=userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L435；branch=L434 if (!messageList.isEmpty())
- 表 xhy_user_message ← operation=userMessageMapper.insertSelective(message) callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164；branch=L151 if (messageType != null)
- 表 xhy_form_answer ← operation=answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.batchUpdateSelective(updateList) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572；branch=L3254 if (exist.containsKey(entry.getKey()))
- 表 xhy_form_answer ← operation=answerMapper.updateByExampleSelective(answer,example) callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564；branch=L3254 if (exist.containsKey(entry.getKey()))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 32 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaAdminMemberApplyController sig=payByAdmin(java.lang.Long,java.lang.String) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L90-L97 incomingBranch=None
```java
  90:     @PostMapping("payByAdmin")
  91:     @Operation(summary = "秘书处代支付")
  92:     @Idempotent
  93:     public Object payByAdmin(@RequestParam Long applyId, String payTicket){
  94:         XhyMemberApply memberApply = userApplyService.getById(applyId);
  95:         memberApplyPayService.payMemberApplyByAdmin(memberApply, payTicket);
  96:         return ResponseUtil.ok();
  97:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1215-L1218 incomingBranch=None
```java
1215:     @Override
1216:     public XhyMemberApply getById(Long applyId) {
1217:         return fillApplyDetail(memberApplyMapper.selectByPrimaryKey(applyId));
1218:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.MemberApplyPayServiceImpl sig=payMemberApplyByAdmin(com.shy.db.entity.XhyMemberApply,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberApplyPayServiceImpl.java#L58-L90 incomingBranch=None
```java
  58:     @Override
  59:     @Transactional(rollbackFor = Exception.class)
  60:     public void payMemberApplyByAdmin(XhyMemberApply memberApply, String payTicket) {
  61:         AssertUtils.error(memberApply == null, "未找到申请记录");
  62:         AssertUtils.error(memberApply.getProcessId() == null, "未找到申请流程");
  63:         AbstractPayHandler payHandler = payHandlerContext.getPayHandler(OrderTypeEnum.MEMBER_APPLY.getOrderType());
  64:         Integer payId = memberApply.getPayId();
  65:         // 如果没有订单信息，需要先创建订单
  66:         if (payId == null || payId == 0) {
  67:             MinaPreOrderDto orderDto = MinaPreOrderDto.builder()
  68:                     .shId(memberApply.getShId())
  69:                     .orderType(OrderTypeEnum.MEMBER_APPLY.getOrderType())
  70:                     .invoice(false)
  71:                     .payYear(1)
  72:                     .applyIds(Collections.singletonList(memberApply.getId()))
  73:                     .payTicket(payTicket)
  74:                     .userId(memberApply.getOpUser()).build();
  75:             ZpLogin login = new ZpLogin();
  76:             login.setUserId(memberApply.getOpUser());
  77:             login.setMemberId(0L);
  78:             payId = payHandler.offlinePay(orderDto, login, false);
  79:         }
  80:         TkPayNotify notify = payNotifyService.getById(payId);
  81:         notify.setPayStatus(1);
  82:         notify.setPayTime(new Date());
  83:         payNotifyService.updateById(notify);
  84:         payHandler.handlerAfterNotify(notify);
  85:         // 添加支付流水
  86:         XhyPayLog payLog = payNotifyService.getPayLogByPayId(notify.getShId(), notify.getId());
  87:         if (payLog == null) {
  88:             payNotifyService.createPayLog(notify.getShId(), notify.getId(), notify.getTotalFee(), null, 1, 1);
  89:         }
  90:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.UserApplyServiceImpl sig=fillApplyDetail(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1228-L1240 incomingBranch=None
```java
1228:     private XhyMemberApply fillApplyDetail(XhyMemberApply apply) {
1229:         if (apply == null) {
1230:             return null;
1231:         }
1232:         userApplyAuditService.setApplySubject(apply);
1233:         apply.setFormId(userApplyAuditService.getApplyFormId(apply));
1234: 
1235:         if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) {
1236:             ActorTypeVo typeInfo = practitionerService.getTypeInfo(apply.getPractitionerType());
1237:             apply.setPractitionerFormId(typeInfo == null ? null : typeInfo.getFormId());
1238:         }
1239:         return apply;
1240:     }
```

### [5] role=component depth=2 class=com.shy.db.pay.context.PayHandlerContext sig=getPayHandler(int) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/context/PayHandlerContext.java#L46-L49 incomingBranch=None
```java
  46:     public AbstractPayHandler getPayHandler(int orderType) {
  47:         //报名相关的处理器统一使用signUpPayHandler处理
  48:         return map.get(signMap.getOrDefault(orderType, orderType));
  49:     }
```

### [6] role=other depth=2 class=com.shy.db.pay.handler.AbstractPayHandler sig=offlinePay(com.shy.db.dto.MinaPreOrderDto,com.shy.db.entity.ZpLogin,boolean) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L420-L471 incomingBranch=L66 if (payId == null || payId == 0)
```java
 420:     public Integer offlinePay(MinaPreOrderDto order, ZpLogin login, boolean checkInvoice) {
 421:         // ===== 事务外段：只读准备 + 校验 =====
 422:         order.setOffline(true);
 423:         SignUpTypeEnum signUpTypeEnum = SignUpTypeEnum.getByType(order.getSignType());
 424:         if (signUpTypeEnum != null) {
 425:             order.setOrderType(signUpTypeEnum.getOrderType());
 426:         }
 427:         valid(order, login);
 428: 
 429:         Long subjectId = getPaySettingSubjectId(order.getOrderSn());
 430:         ZpPayInvoiceSetting payInvoiceSetting = payInvoiceSettingService.getPayInvoiceSetting(order.getShId(), subjectId, order.getOrderType());
 431:         if (checkInvoice && payInvoiceSetting != null && payInvoiceSetting.getTicketMust() != null && payInvoiceSetting.getTicketMust()) {
 432:             AssertUtils.error(!order.getInvoice() || CollUtil.isEmpty(order.getInvoiceHeaderAnswer().getAnswers()), "发票信息必填！");
 433:         }
 434:         if (order.isLivePay() && payInvoiceSetting!= null && !payInvoiceSetting.getLivePay()) {
 435:             throw new ValidateException("暂不支持现场支付！");
 436:         }
 437:         //支付类型
 438:         Integer payType = order.isLivePay() ? PayTypeEnum.LIVE_PAY.getPayType() : PayTypeEnum.OFFLINE_PAY.getPayType();
 439:         order.setPayType(payType);
 440: 
 441:         // ===== 事务段：只包写（发票 / 各自业务数据 / 支付单），不含任何外部调用 =====
 442:         Integer payNotifyId = transactionTemplate.execute(status -> {
 443:             //校验是否有待审核的线下转账订单
 444: //        payNotifyService.checkExistNeedAuditOfflinePay(order.getShId(), login.getUserId(), order.getOrderType(), order.getOrderSn());
 445:             Long invoiceId = setInvoiceInfo(order, invoiceService, order.getFee(), payInvoiceSetting);
 446: 
 447:             TkPayNotify notify = doSelf(order, login);
 448:             if (notify.getPayStatus() != null && notify.getPayStatus() == 1) {
 449:                 throw new ValidateException("订单已支付，请刷新页面查看！");
 450:             }
 451: 
 452:             notify.setPayStatus(0);
 453:             notify.setPayType(payType);
 454:             notify.setPayTicket(order.getPayTicket());
 455:             notify.setInvoiceId(invoiceId);
 456:             notify.setDeleted(0);
 457:             notify.setPayTime(order.isLivePay() ? null : new Date());
 458: 
 459:             payNotifyService.saveOrUpdate(notify);
 460:             return notify.getId();
 461:         });
 462: 
 463:         // ===== 事务外后置：对公转账审核通知（会员/管理员查询 + 模板推送移出本方法事务，避免事务内做外部调用）=====
 464:         String payTicket = order.getPayTicket();
 465:         if (StringUtils.isNotBlank(payTicket)) {
 466:             // 对公转账审核通知逻辑上提至 member 域，支付核心经 SPI 触发
 467:             offlinePayAuditNotifySpi.notifyOfflinePayAudit(order.getShId(), login.getMemberId());
 468:         }
 469: 
 470:         return payNotifyId;
 471:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L488-L491 incomingBranch=None
```java
 488:     @Override
 489:     public TkPayNotify getById(Integer notifyId) {
 490:         return payNotifyMapper.selectByPrimaryKey(notifyId);
 491:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=updateById(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L456-L460 incomingBranch=None
```java
 456:     @Override
 457:     public void updateById(TkPayNotify payNotify) {
 458:         payNotify.setUpdateTime(new Date());
 459:         payNotifyMapper.updateByPrimaryKeySelective(payNotify);
 460:     }
```

### [9] role=other depth=2 class=com.shy.db.pay.handler.AbstractPayHandler sig=handlerAfterNotify(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L99-L103 incomingBranch=None
```java
  99:     /**
 100:      * 处理支付成功后的逻辑
 101:      */
 102:     @Transactional(rollbackFor = Exception.class)
 103:     public abstract void handlerAfterNotify(TkPayNotify payNotify);
```

### [10] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getPayLogByPayId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L1467-L1473 incomingBranch=None
```java
1467:     @Override
1468:     public XhyPayLog getPayLogByPayId(Integer shId, Integer payNotifyId) {
1469:         ZPExample example = new ZPExample(XhyPayLog.class);
1470:         example.and().andEqualTo("payNotifyId", payNotifyId).andEqualTo("shId", shId).andEqualTo("deleted", false);
1471:         example.setOrderByClause(" create_time desc");
1472:         return payLogMapper.selectByExampleLimitOne(example);
1473:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=createPayLog(java.lang.Integer,java.lang.Integer,java.math.BigDecimal,java.util.List,int,int) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L2012-L2039 incomingBranch=L87 if (payLog == null)
```java
2012:     @Override
2013:     public XhyPayLog createPayLog(Integer shId, Integer pyId, BigDecimal totalFee, List<Long> subjectIds, int status, int type) {
2014:         //校验用户是否已经提交退款申请
2015:         if(status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)){
2016:             for(Long subjectId : subjectIds){
2017:                 if(redisUtil.hasKey(Constants.REFUND_KEY + subjectId)){
2018:                     throw new ValidateException("当前用户已经提交退款申请， 请勿重复提交");
2019:                 }
2020:             }
2021:             //加锁
2022:             for(Long subjectId : subjectIds){
2023:                 redisUtil.set(Constants.REFUND_KEY + subjectId, "1", 3600);
2024:             }
2025:         }
2026: 
2027:         XhyPayLog payLog = new XhyPayLog();
2028:         payLog.setId(SequenceUtils.getLongSequence());
2029:         payLog.setPayNotifyId(pyId);
2030:         payLog.setShId(shId);
2031:         payLog.setTotalFee(totalFee);
2032:         if (CollUtil.isNotEmpty(subjectIds)) {
2033:             payLog.setPartSubjectIds(StringUtils.join(subjectIds, ","));
2034:         }
2035:         payLog.setStatus(status);
2036:         payLog.setType(type);
2037:         payLogMapper.insertSelective(payLog);
2038:         return payLog;
2039:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=setApplySubject(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L737-L754 incomingBranch=None
```java
 737:     /**
 738:      * 设置申请主体名称
 739:      */
 740:     @Override
 741:     public void setApplySubject(XhyMemberApply apply) {
 742:         if (apply == null) {
 743:             return;
 744:         }
 745:         if (apply.getSubjectId() != null) {
 746:             if (apply.getMemberType() == 1) {
 747:                 XhyUser user = userService.getById(apply.getSubjectId());
 748:                 apply.setApplySubject(user.getUsername());
 749:             } else {
 750:                 XhyCompany company = companyService.findById(apply.getSubjectId(), false);
 751:                 apply.setApplySubject(company.getCompanyName());
 752:             }
 753:         }
 754:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.UserApplyAuditServiceImpl sig=getApplyFormId(com.shy.db.entity.XhyMemberApply) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L704-L718 incomingBranch=None
```java
 704:     /**
 705:      * 获取申请对应的表单ID
 706:      */
 707:     @Override
 708:     public Long getApplyFormId(XhyMemberApply apply) {
 709:         if (apply.getApplyType() == 12) {
 710:             XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(apply.getShId());
 711:             return formConfig.getSettleApplyForm();
 712:         } else if (apply.getApplyType() == 13) {
 713:             XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(apply.getShId());
 714:             return formConfig.getOfferForm();
 715:         } else {
 716:             return userApplyConfigService.getMemberApplyFormId(apply.getShId(), apply.getMemberType(), apply.getPractitionerType());
 717:         }
 718:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.PractitionerServiceImpl sig=getTypeInfo(java.lang.Long) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L87-L91 incomingBranch=L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0)
```java
  87:     @Override
  88:     public ActorTypeVo getTypeInfo(Long practitionerType) {
  89:         // 类型读取走只读服务：评价侧（PractitionerEvaluationService）也要用，避免其反向依赖本类形成环（#4049）
  90:         return practitionerQueryService.getTypeInfo(practitionerType);
  91:     }
```

### [15] role=other depth=3 class=com.shy.db.pay.handler.AbstractPayHandler sig=valid(com.shy.db.dto.MinaPreOrderDto,com.shy.db.entity.ZpLogin) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L91-L97 incomingBranch=L66 if (payId == null || payId == 0)
```java
  91:     /**
  92:      * 支付前的校验逻辑
  93:      *
  94:      * @param order 前端请求参数
  95:      * @param login 用户登录记录
  96:      */
  97:     protected abstract void valid(MinaPreOrderDto order, ZpLogin login);
```

### [16] role=other depth=3 class=com.shy.db.pay.handler.AbstractPayHandler sig=getPaySettingSubjectId(java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L418-L418 incomingBranch=L66 if (payId == null || payId == 0)
```java
 418:     public abstract Long getPaySettingSubjectId(Long orderSn);
```

### [17] role=service depth=3 class=com.shy.db.service.impl.PayInvoiceSettingServiceImpl sig=getPayInvoiceSetting(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L44-L51 incomingBranch=L66 if (payId == null || payId == 0)
```java
  44:     @Override
  45:     public ZpPayInvoiceSetting getPayInvoiceSetting(Integer shId, Long subjectId, Integer type) {
  46:         Integer queryType = getQueryType(type);
  47:         ZPExample example = new ZPExample(ZpPayInvoiceSetting.class);
  48:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
  49:                 .andEqualTo("subjectId", subjectId).andEqualTo("type", queryType);
  50:         return settingMapper.selectByExampleLimitOne(example);
  51:     }
```

### [18] role=other depth=3 class=com.shy.db.pay.handler.AbstractPayHandler sig=setInvoiceInfo(com.shy.db.dto.MinaPreOrderDto,com.shy.db.service.InvoiceService,java.math.BigDecimal,com.shy.db.entity.ZpPayInvoiceSetting) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L217-L236 incomingBranch=L66 if (payId == null || payId == 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=3 class=com.shy.db.pay.handler.AbstractPayHandler sig=doSelf(com.shy.db.dto.MinaPreOrderDto,com.shy.db.entity.ZpLogin) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/pay/handler/AbstractPayHandler.java#L83-L89 incomingBranch=L66 if (payId == null || payId == 0)
```java
  83:     /**
  84:      * 不同实现的处理器实现缴费各自添加订单后的逻辑
  85:      *
  86:      * @param order 前端请求参数
  87:      * @param login
  88:      */
  89:     public abstract TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login);
```

### [20] role=service depth=3 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=saveOrUpdate(com.shy.db.entity.TkPayNotify) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L181-L188 incomingBranch=L66 if (payId == null || payId == 0)
```java
 181:     @Override
 182:     public void saveOrUpdate(TkPayNotify payNotify) {
 183:         if (payNotify.getId() == null) {
 184:             payNotifyMapper.insertSelective(payNotify);
 185:         } else {
 186:             payNotifyMapper.updateByPrimaryKeySelective(payNotify);
 187:         }
 188:     }
```

### [21] role=service depth=3 class=com.shy.db.service.impl.OfflinePayAuditNotifyServiceImpl sig=notifyOfflinePayAudit(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfflinePayAuditNotifyServiceImpl.java#L46-L82 incomingBranch=L465 if (StringUtils.isNotBlank(payTicket))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=3 class=com.shy.common.util.RedisUtil sig=hasKey(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82 incomingBranch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))
```java
  68:     /**
  69:      * 判断key是否存在
  70:      *
  71:      * @param key 键
  72:      * @return true 存在 false不存在
  73:      */
  74:     public boolean hasKey(String key) {
  75:         try {
  76:             return redisTemplate.hasKey(key);
  77:         } catch (Exception e) {
  78:             return false;
  79:         } finally {
  80:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
  81:         }
  82:     }
```

### [23] role=other depth=3 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=L2015 if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L87 if (payLog == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
