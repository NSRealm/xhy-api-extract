# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::50c1fd3c0d0b1bff`
- routeId: `50c1fd3c0d0b1bff`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/memberShip/exportRecordList`
- resolvedPath: `/admin/memberShip/exportRecordList`
- controller: `AdminMemberShipController`
- handlerSignature: `com.shy.admin.controller.AdminMemberShipController#exportRecordList(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.lang.Integer,java.util.Date,java.lang.String,java.util.List)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberShipController.java`
- handlerSummary: 导出会员缴费信息
- handlerDoc: 导出会员缴费信息
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| branchId | query | java.lang.Integer | False |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| dateType | query | java.lang.Integer | False | 1 |  |
| memberType | query | java.lang.Integer | False |  |  |
| startYear | query | java.lang.Integer | False |  |  |
| endYear | query | java.lang.Integer | False |  |  |
| startTime | query | java.util.Date | False |  |  |
| jobId | query | java.lang.Integer | False |  |  |
| endTime | query | java.util.Date | False |  |  |
| sort | query | java.lang.String | True |  |  |
| tagIds | query | java.util.List<java.lang.Integer> | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L369`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L400`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L215`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L369`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L400`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L215`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_company, xhy_member, xhy_member_offer, xhy_membership_payment, xhy_tag_subject, xhy_user, zp_chamber, zp_chamber_branch, zp_invoice_record, zp_job, zp_pay_notify, zp_role
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_tag_subject | operation=subjectMapper.selectByExample(example) | branch=L343 if (CollUtil.isNotEmpty(tagIds)) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L308 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(branchId) | branch=L353 if (branchId != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L398 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_membership_payment | operation=membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem... | branch=L361 if (dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_member | operation=membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem... | branch=L361 if (dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem... | branch=L361 if (dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164 | dynamicTags=foreach/if
- #6 | kind=read | sqlOp=SELECT | table=zp_job | operation=membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem... | branch=L361 if (dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164 | dynamicTags=foreach/if
- #7 | kind=read | sqlOp=SELECT | table=xhy_company | operation=membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem... | branch=L361 if (dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164 | dynamicTags=foreach/if
- #8 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem... | branch=L361 if (dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164 | dynamicTags=foreach/if
- #9 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=membershipPaymentMapper.getMemberShipPaymentByShId(shId,username,branchId,startTime,endTime,sort,memberType,jobId,regionCode,isCommittee,mem... | branch=L361 if (dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L240 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L81-164 | dynamicTags=foreach/if
- #10 | kind=read | sqlOp=SELECT | table=xhy_membership_payment | operation=membershipPaymentMapper.getMemberShipPaymentSumByShId(shId,startTime,endTime,branchId,memberType,jobId,regionCode,isCommittee,memberIds) | branch=L245 if (needSumFee) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L246 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L286-322 | dynamicTags=foreach/if
- #11 | kind=read | sqlOp=SELECT | table=xhy_member | operation=membershipPaymentMapper.getMemberShipPaymentSumByShId(shId,startTime,endTime,branchId,memberType,jobId,regionCode,isCommittee,memberIds) | branch=L245 if (needSumFee) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L246 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L286-322 | dynamicTags=foreach/if
- #12 | kind=read | sqlOp=SELECT | table=xhy_membership_payment | operation=membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi... | branch=L361 else !(dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243 | dynamicTags=choose/foreach/if/otherwise/when
- #13 | kind=read | sqlOp=SELECT | table=xhy_member | operation=membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi... | branch=L361 else !(dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243 | dynamicTags=choose/foreach/if/otherwise/when
- #14 | kind=read | sqlOp=SELECT | table=xhy_user | operation=membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi... | branch=L361 else !(dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243 | dynamicTags=choose/foreach/if/otherwise/when
- #15 | kind=read | sqlOp=SELECT | table=zp_job | operation=membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi... | branch=L361 else !(dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243 | dynamicTags=choose/foreach/if/otherwise/when
- #16 | kind=read | sqlOp=SELECT | table=xhy_company | operation=membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi... | branch=L361 else !(dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243 | dynamicTags=choose/foreach/if/otherwise/when
- #17 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi... | branch=L361 else !(dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243 | dynamicTags=choose/foreach/if/otherwise/when
- #18 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=membershipPaymentMapper.getMemberShipPayListByPayYear(shId,username,branchId,startYearParam,endYearParam,memberType,jobId,regionCode,isCommi... | branch=L361 else !(dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L224 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L166-243 | dynamicTags=choose/foreach/if/otherwise/when
- #19 | kind=read | sqlOp=SELECT | table=xhy_membership_payment | operation=membershipPaymentMapper.getMemFeeSumByPayYear(shId,startYearParam,endYearParam,branchId,memberType,jobId,regionCode,isCommittee,memberIds) | branch=L361 else !(dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L226 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L245-280 | dynamicTags=choose/foreach/if/otherwise/when
- #20 | kind=read | sqlOp=SELECT | table=xhy_member | operation=membershipPaymentMapper.getMemFeeSumByPayYear(shId,startYearParam,endYearParam,branchId,memberType,jobId,regionCode,isCommittee,memberIds) | branch=L361 else !(dateType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L226 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMembershipPaymentMapper.xml#L245-280 | dynamicTags=choose/foreach/if/otherwise/when
- #21 | kind=read | sqlOp=SELECT | table=zp_role | operation=roleMapper.selectByExample(example) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L197 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=chamberMapper.selectByPrimaryKey(shId) | branch=L357 if (needChamberName) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #23 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #24 | kind=read | sqlOp=SELECT | table=zp_invoice_record | operation=invoiceRecordMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceServiceImpl.java#L100 | via=SelectByExampleMapper.selectByExample
- #25 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L657 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #26 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberMapper.getMemberOffersByMemberIds(shId,memberIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614 | dynamicTags=foreach
- #27 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberMapper.getMemberOffersByMemberIds(shId,memberIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614 | dynamicTags=foreach
- #28 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.getMemberOffersByMemberIds(shId,memberIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L304 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1596-1614 | dynamicTags=foreach
- #29 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56 | via=SelectByExampleMapper.selectByExample
- #30 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #31 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L368 if (list == null || list.isEmpty()) | snippet=new ValidateException("暂无数据！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L369
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L399 if (exportList.isEmpty()) | snippet=new ValidateException("暂无数据！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L400
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L214 if (startYear == null || endYear == null || startYear > endYear || startYear < 1900 || endYear > 2100) | snippet=new ValidateException("年份不正确") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L215
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L113 if (needHead && headers == null && clazz == null) | snippet=new ValidateException("excel表头数据不能为空！") | ev=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=53 | reason=LLM 源码切片仅保留前 24/53 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 21 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberShipController sig=exportRecordList(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.lang.Integer,java.util.Date,java.lang.String,java.util.List) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberShipController.java#L65-L79 incomingBranch=None
```java
  65:     /**
  66:      * 导出会员缴费信息
  67:      */
  68:     @GetMapping("/exportRecordList")
  69:     @Operation(summary = "导出会员缴费信息")
  70:     public Object exportRecordList(@RequestShId Integer shId, Integer branchId, @RequestUser Long userId,
  71:                                    @RequestParam(defaultValue = "1")Integer dateType, Integer memberType,
  72:                                    @RequestParam(required = false) Integer startYear,
  73:                                    @RequestParam(required = false) Integer endYear,
  74:                                    @RequestParam(required = false) Date startTime,Integer jobId,
  75:                                    @RequestParam(required = false) Date endTime, @RequestParam String sort,
  76:                                    @RequestParam(required = false) List<Integer> tagIds) {
  77:         String path = membershipPaymentService.exportRecordList(shId, branchId, startYear, endYear, startTime, endTime, sort, dateType, memberType, jobId, userId, tagIds);
  78:         return ResponseUtil.ok(path);
  79:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MembershipPaymentServiceImpl sig=exportRecordList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.util.Date,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L332-L406 incomingBranch=None
```java
 332:     /**
 333:      * 导出会员缴费信息
 334:      * @return
 335:      */
 336:     @Override
 337:     public String exportRecordList(Integer shId, Integer branchId, Integer startYear, Integer endYear, Date startTime, Date endTime, String sort,
 338:                                    Integer dateType, Integer memberType, Integer jobId, Long userId, List<Integer> tagIds) {
 339:         String regionCode = adminService.getAdminRegion(shId, userId);
 340: 
 341:         //根据标签查询 获取关联的会员id
 342:         List<Long> memberIds = null;
 343:         if (CollUtil.isNotEmpty(tagIds)) {
 344:             memberIds = tagService.getSubjectIdsByTagIds(shId, tagIds, 1);
 345:             if (memberIds.isEmpty()) {
 346:                 return null;
 347:             }
 348:         }
 349:         //如果没有独立运营的分会，查总会时显示所有分支机构的缴费记录
 350:         branchId = chamberConfigService.getBranchIdNeed2Null(shId,branchId);
 351:         //branchId为空表示查询全部 包括了专委会的任职
 352:         boolean isCommittee = false;
 353:         if(branchId != null){
 354:             isCommittee = chamberBranchService.getIsCommittee(branchId);
 355:         }
 356: 
 357:         if (dateType != 1) {
 358:             checkMemberFeeYearRange(startYear, endYear);
 359:         }
 360:         MemberShipPayRecordBo payRecordBo;
 361:         if (dateType == 1) {
 362:             payRecordBo = getMemberShipPayList(shId, null, branchId, startTime, endTime, sort, false, memberType, jobId, regionCode, memberIds, isCommittee);
 363:         } else {
 364:             payRecordBo = getMemberShipPayListByPayYear(shId, null, branchId, startYear, endYear, memberType, jobId, regionCode, memberIds, isCommittee);
 365:         }
 366: 
 367:         List<ZpMemShipNotifyList> list = payRecordBo.getList();
 368:         if (list == null || list.isEmpty()) {
 369:             throw new ValidateException("暂无数据！");
 370:         }
 371: 
 372:         //设置缴费模式
 373:         setMemberModel(shId, list);
 374: 
 375:         //设置会员所属专委会、所属分支机构名称
 376:         setCommitteeInfo(shId, list);
 377: 
 378:         List<ZpMemShipNotifyListForExport> exportList = list.stream().map(e -> {
 379:             ZpMemShipNotifyListForExport export = new ZpMemShipNotifyListForExport();
 380:             BeanUtils.copyProperties(e, export);
 381: 
 382:             // 日期去掉时分秒
 383:             export.setPayTime(DateUtil.format(export.getCreateTime(), "yyyy-MM-dd"));
 384: 
 385:             if (Objects.equals(DateUtils.formatDate(e.getEndTime(), "yyyy"), "9999")) {
 386:                 // 终身的显示
 387:                 export.setEndDay("终身");
 388:             } else if (e.getFeeType() != null && e.getFeeType() == 1 && e.getMemberModel() == 3 && Objects.equals(e.getStartYear(), e.getEndYear())
 389:                     && Objects.equals(DateUtils.formatDate(e.getEndTime(), "MM-dd"), "12-31")) {
 390:                 // 自然模式的已缴费至显示
 391:                 export.setEndDay(e.getEndYear() + "年度");
 392:             } else {
 393:                 export.setEndDay(DateUtil.format(export.getEndTime(), "yyyy-MM-dd"));
 394:             }
 395: 
 396:             return export;
 397:         }).collect(Collectors.toList());
 398: 
 399:         if (exportList.isEmpty()) {
 400:             throw new ValidateException("暂无数据！");
 401:         }
 402:         setInvoiceInfo(shId, exportList, list);
 403: 
 404:         byte[] bytes = ExcelUtils.writeExcel(exportList, "会员缴费信息", null, ZpMemShipNotifyListForExport.class);
 405:         return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
 406:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.AdminServiceImpl sig=getAdminRegion(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L237-L240 incomingBranch=None
```java
 237:     @Override
 238:     public String getAdminRegion(Integer shId, Long userId) {
 239:         return getAdminRegion(shId, userId, null);
 240:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.TagServiceImpl sig=getSubjectIdsByTagIds(java.lang.Integer,java.util.List,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L302-L309 incomingBranch=L343 if (CollUtil.isNotEmpty(tagIds))
```java
 302:     @Override
 303:     public List<Long> getSubjectIdsByTagIds(Integer shId, List<Integer> tagIds, Integer subjectType) {
 304:         ZPExample example = new ZPExample(XhyTagSubject.class);
 305:         example.or().andIn("tagId", tagIds).andEqualTo("shId", shId)
 306:                 .andEqualTo("subjectType", subjectType)
 307:                 .andEqualTo("deleted", 0);
 308:         return subjectMapper.selectByExample(example).stream().map(XhyTagSubject::getSubjectId).collect(Collectors.toList());
 309:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getBranchIdNeed2Null(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L305-L323 incomingBranch=None
```java
 305:     /**
 306:      * 判断branchId是否需要置空
 307:      * 如果关闭了独立运营的分会，查总会的时候不要带branchId，即为null
 308:      * @param shId
 309:      * @param branchId
 310:      * @return
 311:      */
 312:     @Override
 313:     public Integer getBranchIdNeed2Null(Integer shId, Integer branchId) {
 314: //        if (branchId == null) {
 315: //            return null;
 316: //        }
 317: //        if (branchId > 0) {
 318: //            return branchId;
 319: //        }
 320: //        XhyGlobalConfig globalConfig = getGlobalConfig(shId);
 321: //        return globalConfig.getIndependentBranch() ? branchId : null;
 322:         return branchId;
 323:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getIsCommittee(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L393-L400 incomingBranch=L353 if (branchId != null)
```java
 393:     @Override
 394:     public boolean getIsCommittee(Integer branchId) {
 395:         if (branchId == null || branchId == 0) {
 396:             return false;
 397:         }
 398:         TkChamberBranch chamberBranch = chamberBranchMapper.selectByPrimaryKey(branchId);
 399:         return chamberBranch != null && Integer.valueOf(2).equals(chamberBranch.getBranchType());
 400:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.MembershipPaymentServiceImpl sig=checkMemberFeeYearRange(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L210-L217 incomingBranch=L357 if (dateType != 1)
```java
 210:     private void checkMemberFeeYearRange(Integer startYear, Integer endYear) {
 211:         if (startYear == null && endYear == null) {
 212:             return;
 213:         }
 214:         if (startYear == null || endYear == null || startYear > endYear || startYear < 1900 || endYear > 2100) {
 215:             throw new ValidateException("年份不正确");
 216:         }
 217:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.MembershipPaymentServiceImpl sig=getMemberShipPayList(java.lang.Integer,java.lang.String,java.lang.Integer,java.util.Date,java.util.Date,java.lang.String,boolean,java.lang.Integer,java.lang.Integer,java.lang.String,java.util.List,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L232-L250 incomingBranch=L361 if (dateType == 1)
```java
 232:     private MemberShipPayRecordBo getMemberShipPayList(Integer shId, String username, Integer branchId, Date startTime,
 233:                                                        Date endTime, String sort, boolean needSumFee, Integer memberType,
 234:                                                        Integer jobId, String regionCode, List<Long> memberIds, boolean isCommittee) {
 235:         if (startTime != null) {
 236:             startTime = DateUtil.beginOfDay(startTime);
 237:             endTime = DateUtil.endOfDay(endTime);
 238:         }
 239: 
 240:         List<ZpMemShipNotifyList> lists = membershipPaymentMapper.getMemberShipPaymentByShId(shId, username, branchId,
 241:                 startTime, endTime, sort, memberType, jobId, regionCode, isCommittee, memberIds);
 242: 
 243:         // 已缴总金额
 244:         BigDecimal memFeeSum = null;
 245:         if (needSumFee) {
 246:             memFeeSum = membershipPaymentMapper.getMemberShipPaymentSumByShId(shId, startTime, endTime, branchId, memberType, jobId, regionCode, isCommittee, memberIds);
 247:         }
 248: 
 249:         return MemberShipPayRecordBo.builder().list(lists).memFeeSum(memFeeSum).build();
 250:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.MembershipPaymentServiceImpl sig=getMemberShipPayListByPayYear(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.util.List,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L219-L230 incomingBranch=L361 else !(dateType == 1)
```java
 219:     private MemberShipPayRecordBo getMemberShipPayListByPayYear(Integer shId, String username, Integer branchId,
 220:                                                                 Integer startYear, Integer endYear, Integer memberType, Integer jobId,
 221:                                                                 String regionCode, List<Long> memberIds, boolean isCommittee) {
 222:         String startYearParam = startYear == null ? null : startYear.toString();
 223:         String endYearParam = endYear == null ? null : endYear.toString();
 224:         List<ZpMemShipNotifyList> list = membershipPaymentMapper.getMemberShipPayListByPayYear(shId, username, branchId,
 225:                 startYearParam, endYearParam, memberType, jobId, regionCode, isCommittee, memberIds);
 226:         BigDecimal sum = membershipPaymentMapper.getMemFeeSumByPayYear(shId, startYearParam, endYearParam, branchId, memberType, jobId, regionCode, isCommittee, memberIds);
 227: 
 228:         return MemberShipPayRecordBo.builder().list(list)
 229:                 .memFeeSum(sum).build();
 230:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.MembershipPaymentServiceImpl sig=setMemberModel(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L252-L288 incomingBranch=None
```java
 252:     /**
 253:      * 给列表设置memberModel
 254:      *
 255:      * @param shId 商会id
 256:      * @param list 缴费记录
 257:      */
 258:     private void setMemberModel(Integer shId, List<ZpMemShipNotifyList> list) {
 259:         if (list == null || list.isEmpty()) {
 260:             return;
 261:         }
 262: 
 263:         // 过滤出角色码
 264:         List<Integer> roleCodes = list.stream()
 265:                 .map(ZpMemShipNotifyList::getRoleCode)
 266:                 .filter(e -> !Objects.isNull(e))
 267:                 .collect(Collectors.toList());
 268:         if (roleCodes.isEmpty()) {
 269:             return;
 270:         }
 271: 
 272:         // 查询角色
 273:         List<ZpRole> roleList = roleService.getByRoleCodes(shId, roleCodes);
 274:         if (roleList.isEmpty()) {
 275:             return;
 276:         }
 277: 
 278:         // 根据角色码设置缴费模式
 279:         Map<Integer, Integer> roleCodeMapMemberModel = roleList.stream()
 280:                 .collect(Collectors.toMap(ZpRole::getRoleCode, ZpRole::getMemberModel));
 281:         for (ZpMemShipNotifyList eachOne : list) {
 282:             Integer roleCode = eachOne.getRoleCode();
 283:             Integer memberModel = roleCodeMapMemberModel.getOrDefault(roleCode, null);
 284:             if (memberModel != null) {
 285:                 eachOne.setMemberModel(memberModel);
 286:             }
 287:         }
 288:     }
```

### [11] role=service depth=2 class=com.shy.db.service.impl.MembershipPaymentServiceImpl sig=setCommitteeInfo(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L290-L330 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=service depth=2 class=com.shy.db.service.impl.MembershipPaymentServiceImpl sig=setInvoiceInfo(java.lang.Integer,java.util.List,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L408-L434 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=other depth=2 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98 incomingBranch=None
```java
  96:     public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, WriteHandler... handlers) {
  97:         return writeExcel(data, sheetName, headers, clazz, true, handlers);
  98:     }
```

### [14] role=component depth=2 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121 incomingBranch=None
```java
1112:     /**
1113:      * 上传文件，后缀为枚举
1114:      * @param bytes 字节数组
1115:      * @param filePath 文件夹路径
1116:      * @return cos地址
1117:      */
1118:     public String uploadFile(byte[] bytes, Integer shId, CosFilePathEnum filePath, FileSuffixEnum suffix) {
1119:         String fileName = "shy/" + shId + filePath.getPath() + UUIDGen.getUUID() + "." + suffix.getSuffix();
1120:         return uploadFile(bytes, fileName);
1121:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.AdminServiceImpl sig=getAdminRegion(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L242-L251 incomingBranch=None
```java
 242:     @Override
 243:     public String getAdminRegion(Integer shId, Long userId, Integer currentAdminBranch) {
 244:         XhyAdmin admin = getByUserId(userId);
 245:         int adminRegion = admin != null && admin.getAdminRegion() != null ? admin.getAdminRegion() : 0;
 246:         int adminBranch = currentAdminBranch == null ? admin != null && admin.getAdminBranch() != null ? admin.getAdminBranch() : 0 : currentAdminBranch;
 247:         if (adminRegion > 0) {
 248:             return RegionCache.getDistrictsByCodeLike(adminRegion);
 249:         }
 250:         return chamberBranchReadSpi.getServiceRegionCodeIfServiceCentre(adminBranch);
 251:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.RoleServiceImpl sig=getByRoleCodes(java.lang.Integer,java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L187-L198 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.MemberServiceImpl sig=getOfferByLinkIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L1124-L1127 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getBranchMap(java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L351-L366 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.MemberServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L904-L907 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.MembershipPaymentServiceImpl sig=getOrdersByPayIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MembershipPaymentServiceImpl.java#L436-L441 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.InvoiceReadSpiImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceReadSpiImpl.java#L22-L32 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=other depth=3 class=com.shy.common.export.excel.ExcelUtils sig=writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[]) file=xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=3 class=com.shy.common.util.UUIDGen sig=getUUID() file=xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=component depth=3 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
