# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a2cbc9d2a74fb93b`
- routeId: `a2cbc9d2a74fb93b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/my/coverPhoneList`
- resolvedPath: `/mina/wx/my/coverPhoneList`
- controller: `WxMyInfoController`
- handlerSignature: `com.shy.wx.controller.WxMyInfoController#coverPhoneList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java`
- handlerSummary: 通讯录接口 --数据脱敏
- handlerDoc: 通讯录接口---数据加密
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`、`xhy-api/src/main/java/com/shy/wx/aop/AuthorityInterceptor.java#L31-L59`、`xhy-common/src/main/java/com/shy/common/annotation/RoleLimit.java#L16-L29`、`xhy-common/src/main/java/com/shy/common/enums/ResourceEnum.java#L9-L48`、`xhy-common/src/main/java/com/shy/common/enums/ResourceOperationEnum.java#L9-L23`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [masking.desensitization-data] 响应数据脱敏拦截器与 Jackson 字段脱敏；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L45`、`xhy-common/src/main/java/com/shy/common/interceptor/DesensitizationContextInterceptor.java#L20-L58`、`xhy-common/src/main/java/com/shy/common/annotation/DesensitizationData.java#L16-L25`、`xhy-common/src/main/java/com/shy/common/annotation/Desensitization.java#L18-L25`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [aop.role-limit] 小程序角色资源权限校验（@RoleLimit）；evidence: `xhy-api/src/main/java/com/shy/wx/aop/AuthorityInterceptor.java#L31-L59`、`xhy-common/src/main/java/com/shy/common/annotation/RoleLimit.java#L16-L29`、`xhy-common/src/main/java/com/shy/common/enums/ResourceEnum.java#L9-L48`、`xhy-common/src/main/java/com/shy/common/enums/ResourceOperationEnum.java#L9-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| branchId | query | java.lang.Integer | False | 0 |  |
| page | query | java.lang.Integer | False | 1 |  |
| sort | query | java.lang.Integer | False | 0 |  |
| size | query | java.lang.Integer | False | 10 |  |
| username | query | java.lang.String | False |  |  |
| jobId | query | java.lang.Integer | False |  |  |
| orgId | query | java.lang.Integer | False |  |  |
| regionCode | query | java.lang.Integer | False |  |  |
| nativeCode | query | java.lang.Integer | False |  |  |
| industryTagId | query | java.lang.Integer | False |  |  |
| companyRegion | query | java.lang.Integer | False |  |  |
| isOffer | query | java.lang.Boolean | False | false |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, xhy_company, xhy_member, xhy_member_offer, xhy_member_user, xhy_phone_list_config, xhy_tag, xhy_tag_subject, xhy_user, zp_chamber_branch, zp_job, zp_member_industry, zp_organization_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | branch=L200 if (industryTagId != null) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L94 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.getPhoneList(shId,branchId,username,jobId) | branch=L208 else !(!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L837 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberOfferMapper.getPhoneList(shId,branchId,username,jobId) | branch=L208 else !(!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L837 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberOfferMapper.getPhoneList(shId,branchId,username,jobId) | branch=L208 else !(!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L837 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=memberOfferMapper.getPhoneList(shId,branchId,username,jobId) | branch=L208 else !(!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L837 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204 | dynamicTags=if
- #6 | kind=read | sqlOp=SELECT | table=xhy_phone_list_config | operation=phoneListConfigMapper.selectByPrimaryKey(shId) | branch=L196 if (nativeCode != null && nativeCode == 0) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L128 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #7 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan... | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654 | dynamicTags=foreach/if
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan... | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654 | dynamicTags=foreach/if
- #9 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan... | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654 | dynamicTags=foreach/if
- #10 | kind=read | sqlOp=SELECT | table=zp_organization_job | operation=memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan... | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654 | dynamicTags=foreach/if
- #11 | kind=read | sqlOp=SELECT | table=xhy_company | operation=memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan... | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654 | dynamicTags=foreach/if
- #12 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan... | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654 | dynamicTags=foreach/if
- #13 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #14 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #15 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #16 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L869 if (userType == null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #17 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #18 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | branch=L875 if (userType == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #19 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L131 if (!memberIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #20 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null) | branch=L131 if (!memberIds.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375 | dynamicTags=foreach/if
- #21 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L177 | via=SelectByExampleMapper.selectByExample
- #23 | kind=read | sqlOp=SELECT | table=xhy_tag_subject | operation=subjectMapper.getBySubjectIds(shId,subjectIds,subjectType) | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L291 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyTagSubjectMapper.xml#L18-29 | dynamicTags=foreach
- #24 | kind=read | sqlOp=SELECT | table=xhy_tag | operation=subjectMapper.getBySubjectIds(shId,subjectIds,subjectType) | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L291 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyTagSubjectMapper.xml#L18-29 | dynamicTags=foreach
- #25 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L753 if (isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L61 | via=SelectByExampleMapper.selectByExample
- #26 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L753 else !(isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L254 | via=SelectByExampleMapper.selectByExample
- #27 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874 | via=SelectByExampleMapper.selectByExample
- #28 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | branch=L131 if (!memberIds.isEmpty()) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L324 | via=SelectByExampleMapper.selectByExample
- #29 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | branch=L208 if (!isOffer) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=35 | reason=LLM 源码切片仅保留前 24/35 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 29 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMyInfoController sig=coverPhoneList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L429-L445 incomingBranch=None
```java
 429:     /**
 430:      * 通讯录接口---数据加密
 431:      */
 432:     @GetMapping("coverPhoneList")
 433:     @RoleLimit(resourceType = ResourceEnum.CALL_BOOK, operation = ResourceOperationEnum.ACCESS)
 434:     @DesensitizationData
 435:     @Operation(summary = "通讯录接口 --数据脱敏")
 436:     public Object coverPhoneList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId,
 437:                                  @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "0") Integer sort,
 438:                                  @RequestParam(defaultValue = "10") Integer size, String username, Integer jobId,
 439:                                  Integer orgId, Integer regionCode, Integer nativeCode, Integer industryTagId,
 440:                                  Integer companyRegion,@RequestParam(defaultValue = "false") Boolean isOffer) {
 441:         List<ZpPhoneList> phoneList = wxMyInfoService.getPhoneList(shId, branchId, page, sort, size, username, jobId, orgId,
 442:                 regionCode, nativeCode, industryTagId, companyRegion, isOffer);
 443: 
 444:         return ResponseUtil.ok(phoneList);
 445:     }
```

### [2] role=service depth=1 class=com.shy.wx.service.WxMyInfoService sig=getPhoneList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L182-L230 incomingBranch=None
```java
 182:     public List<ZpPhoneList> getPhoneList(Integer shId, Integer branchId, Integer page, Integer sort, Integer size,
 183:                                           String username, Integer jobId, Integer orgId, Integer regionCode,
 184:                                           Integer nativeCode, Integer industryTagId,
 185:                                           Integer companyRegion, Boolean isOffer) {
 186:         if (StringUtils.isNotBlank(username)) {
 187:             username = "%" + username + "%";
 188:         }
 189:         String userNatives = RegionCache.getDistrictsByCodeLike(nativeCode);
 190:         String memberRegions = RegionCache.getDistrictsByCodeLike(regionCode);
 191:         if (memberRegions != null && memberRegions.isEmpty()) {
 192:             return new ArrayList<>(0);
 193:         }
 194: 
 195:         String nativeRegionCode = null;
 196:         if (nativeCode != null && nativeCode == 0) {
 197:             nativeRegionCode = chamberService.getNativeRegionCode(shId);
 198:         }
 199:         List<Long> companyIds = null;
 200:         if (industryTagId != null) {
 201:             companyIds = userIndustryService.getCompanyIdsByIndustryId(industryTagId);
 202:             if (companyIds.isEmpty()) {
 203:                 return new ArrayList<>(0);
 204:             }
 205:         }
 206: 
 207:         List<ZpPhoneList> list;
 208:         if (!isOffer) {
 209:             //通过jobName过滤出不展示的职务的jobId
 210:             List<Integer> notShownJobIds = jobService.filterNotDisplayMember(shId, branchId);
 211:             branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
 212: 
 213:             PageHelper.startPage(page, size);
 214:             list = memberService.getPhoneListByOrg(shId, branchId, username, jobId, notShownJobIds, orgId,
 215:                     memberRegions, userNatives, nativeRegionCode, sort, companyIds, companyRegion);
 216: 
 217:             setCompanyAndMemberUsers(shId, list);
 218:             //通讯录对外展示：已设对外显示名称的会员等级，用其对外名称替换 jobName（再走原"单位"后缀逻辑）
 219:             jobService.dealExternalJobName(list);
 220:             dealJobName(list);
 221:             dealIndustryTag(shId, list);
 222:             //处理自定义会员标签
 223:             dealCustomMemberTag(shId, list);
 224:         } else {
 225:             PageHelper.startPage(page, size);
 226:             list = memberOfferService.getPhoneListByOrg(shId, branchId, username, jobId);
 227:         }
 228: 
 229:         return list;
 230:     }
```

### [3] role=other depth=2 class=com.shy.common.util.RegionCache sig=getDistrictsByCodeLike(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142 incomingBranch=None
```java
 129:     public static String getDistrictsByCodeLike(Integer code) {
 130:         if (code == null || code == 0) {
 131:             return null;
 132:         }
 133:         String regionCode;
 134:         if (code % 10000 == 0) {
 135:             regionCode = code / 10000 + "%";
 136:         } else if (code % 100 == 0) {
 137:             regionCode = code / 100 + "%";
 138:         } else {
 139:             regionCode = code.toString();
 140:         }
 141:         return regionCode;
 142:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ChamberServiceImpl sig=getNativeRegionCode(int) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L278-L286 incomingBranch=L196 if (nativeCode != null && nativeCode == 0)
```java
 278:     @Override
 279:     public String getNativeRegionCode(int shId) {
 280:         XhyPhoneListConfig config = chamberConfigService.getPhotoListConfig(shId);
 281:         if (config == null || StringUtils.isBlank(config.getNativeCode())
 282:                 || config.getNativeLevel() == null || config.getNativeLevel() == 3) {
 283:             return "%%";
 284:         }
 285:         return config.getNativeCode().substring(0, config.getNativeLevel() == 1 ? 2 : 4) + "%";
 286:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserIndustryServiceImpl sig=getCompanyIdsByIndustryId(java.lang.Integer) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L90-L95 incomingBranch=L200 if (industryTagId != null)
```java
  90:     @Override
  91:     public List<Long> getCompanyIdsByIndustryId(Integer industryId) {
  92:         ZPExample example = new ZPExample(ZpMemberIndustry.class);
  93:         example.or().andEqualTo("industryId", industryId).andEqualTo("deleted", 0);
  94:         return memberIndustryMapper.selectByExample(example).stream().map(ZpMemberIndustry::getCompanyId).collect(Collectors.toList());
  95:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=filterNotDisplayMember(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L831-L838 incomingBranch=L208 if (!isOffer)
```java
 831:     @Override
 832:     public List<Integer> filterNotDisplayMember(Integer shId, Integer branchId) {
 833:         List<TKJob> jobList = getJobsWithUsed(shId, branchId, false);
 834:         List<Integer> notShownJobIds = jobList.stream().filter(e -> e.getJobName() != null)
 835:                 .filter(e -> !e.getAddressBookDisplay())
 836:                 .map(TKJob::getId).distinct().collect(Collectors.toList());
 837:         return notShownJobIds.isEmpty() ? null : notShownJobIds;
 838:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getBranchIdNeed2Null(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L305-L323 incomingBranch=L208 if (!isOffer)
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

### [8] role=service depth=2 class=com.shy.db.service.impl.MemberServiceImpl sig=getPhoneListByOrg(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L944-L950 incomingBranch=L208 if (!isOffer)
```java
 944:     @Override
 945:     public List<ZpPhoneList> getPhoneListByOrg(Integer shId, Integer branchId, String username, Integer jobId, List<Integer> notShownJobId,
 946:                                                Integer orgId, String memberRegions, String nativeCodes, String nativeRegionCode, Integer sort,
 947:                                                List<Long> companyIds, Integer companyRegion) {
 948:         return memberQueryService.getPhoneListByOrg(shId, branchId, username, jobId, notShownJobId, orgId, memberRegions, nativeCodes,
 949:                 nativeRegionCode, sort, companyIds, companyRegion);
 950:     }
```

### [9] role=service depth=2 class=com.shy.wx.service.WxMyInfoService sig=setCompanyAndMemberUsers(java.lang.Integer,java.util.List) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L128-L147 incomingBranch=L208 if (!isOffer)
```java
 128:     private void setCompanyAndMemberUsers(Integer shId, List<ZpPhoneList> list) {
 129:         List<Long> memberIds = list.stream().map(ZpPhoneList::getMemberId).collect(Collectors.toList());
 130:         List<Long> companyIds = list.stream().map(ZpPhoneList::getCompanyId).collect(Collectors.toList());
 131:         if (!memberIds.isEmpty()) {
 132:             Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
 133:             List<XhyUser> userList = memberUserService.getByMemberIds(memberIds, 3);
 134:             memberUserService.setContactTagName(shId, userList);
 135:             Map<Long, List<XhyUser>> map = userList.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
 136:             list.forEach(e -> {
 137:                 XhyCompany company = companyMap.getOrDefault(e.getCompanyId(), new XhyCompany());
 138:                 List<XhyUser> users = map.getOrDefault(e.getMemberId(), new ArrayList<>());
 139:                 e.setMemberUsers(users);
 140:                 e.setCompanyLogo(company.getLogoPic());
 141:                 e.setCompanyId(company.getId());
 142:                 if (e.getMemberType() == 2) {
 143:                     e.setCompanyName(company.getCompanyName());
 144:                 }
 145:             });
 146:         }
 147:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.JobServiceImpl sig=dealExternalJobName(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1078-L1111 incomingBranch=L208 if (!isOffer)
```java
1078:     /**
1079:      * 处理职务对外展示名称 需要实现JobNameExternalDisplay接口
1080:      * @param list
1081:      */
1082:     @Override
1083:     public void dealExternalJobName(List<? extends JobNameExternalDisplay> list){
1084:         if(CollUtil.isEmpty(list)){
1085:             return;
1086:         }
1087:         //获取会员信息
1088:         List<Long> memberIds = list.stream().map(JobNameExternalDisplay::getMemberId)
1089:                 .filter(Objects::nonNull).collect(Collectors.toList());
1090:         Map<Long, XhyMember> memberMap = memberQueryService.getByIds(memberIds).stream()
1091:                 .collect(Collectors.toMap(XhyMember::getId, e->e, (a,b)->a));
1092:         //获取职务信息
1093:         List<Integer> jobIds = memberMap.values().stream().map(XhyMember::getJobId).collect(Collectors.toList());
1094:         Map<Integer, TKJob> jobMap = getByIds(jobIds);
1095:         //遍历待处理对象
1096:         for (JobNameExternalDisplay dto : list) {
1097:             Long memberId = dto.getMemberId();
1098:             if(memberId == null){
1099:                 continue;
1100:             }
1101:             XhyMember member = memberMap.get(memberId);
1102:             if(member == null){
1103:                 continue;
1104:             }
1105:             TKJob job = jobMap.get(member.getJobId());
1106:             if(job == null){
1107:                 continue;
1108:             }
1109:             dto.setJobName(StrUtil.isNotBlank(job.getExternalDisplayName()) ? job.getExternalDisplayName() : job.getJobName());
1110:         }
1111:     }
```

### [11] role=service depth=2 class=com.shy.wx.service.WxMyInfoService sig=dealJobName(java.util.List) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L281-L289 incomingBranch=L208 if (!isOffer)
```java
 281:     private void dealJobName(List<ZpPhoneList> list) {
 282:         //处理职务异常---个人会员的后面不带单位,单位会员的后面带单位
 283:         list.forEach(e -> {
 284:             String jobName = JobNameFormatUtil.reviseJobName(e.getJobName(), e.getShowType());
 285:             e.setJobName(jobName);
 286:             e.setRegionPlace(RegionCache.getFullRegionName(e.getRegionCode()));
 287:             e.setNativePlace(RegionCache.getFullRegionName(e.getNativeCode()));
 288:         });
 289:     }
```

### [12] role=service depth=2 class=com.shy.wx.service.WxMyInfoService sig=dealIndustryTag(java.lang.Integer,java.util.List) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L261-L278 incomingBranch=L208 if (!isOffer)
```java
 261:     private void dealIndustryTag(Integer shId, List<ZpPhoneList> list) {
 262:         List<Long> companyIds = list.stream().map(ZpPhoneList::getCompanyId).collect(Collectors.toList());
 263:         if (companyIds.isEmpty()) {
 264:             return;
 265:         }
 266:         List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.INDUSTRY.getType(), null);
 267:         if (tagList.isEmpty()) {
 268:             return;
 269:         }
 270:         Map<Integer, String> indMap = tagList.stream().collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
 271: 
 272:         Map<Long, List<ZpMemberIndustry>> miMap = userIndustryService.getByCompanyIds(companyIds);
 273:         list.forEach(e -> {
 274:             List<ZpMemberIndustry> industryList = miMap.getOrDefault(e.getCompanyId(), new ArrayList<>());
 275:             String industryTags = industryList.stream().map(i -> indMap.getOrDefault(i.getIndustryId(), "")).collect(Collectors.joining(","));
 276:             e.setIndustryTag(industryTags);
 277:         });
 278:     }
```

### [13] role=service depth=2 class=com.shy.wx.service.WxMyInfoService sig=dealCustomMemberTag(java.lang.Integer,java.util.List) file=xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L232-L259 incomingBranch=L208 if (!isOffer)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=2 class=com.shy.db.service.impl.MemberOfferServiceImpl sig=getPhoneListByOrg(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L835-L838 incomingBranch=L208 else !(!isOffer)
```java
 835:     @Override
 836:     public List<ZpPhoneList> getPhoneListByOrg(Integer shId, Integer branchId, String username, Integer jobId) {
 837:         return memberOfferMapper.getPhoneList(shId, branchId, username, jobId);
 838:     }
```

### [15] role=service depth=3 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getPhotoListConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L126-L129 incomingBranch=L196 if (nativeCode != null && nativeCode == 0)
```java
 126:     @Override
 127:     public XhyPhoneListConfig getPhotoListConfig(Integer shId) {
 128:         return phoneListConfigMapper.selectByPrimaryKey(shId);
 129:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.JobServiceImpl sig=getJobsWithUsed(java.lang.Integer,java.lang.Integer,java.lang.Boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L750-L759 incomingBranch=L208 if (!isOffer)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getPhoneListByOrg(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L390-L397 incomingBranch=L208 if (!isOffer)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.CompanyServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101 incomingBranch=L131 if (!memberIds.isEmpty())
```java
  98:     @Override
  99:     public Map<Long, XhyCompany> getByIds(List<Long> companyIds) {
 100:         return companyQueryService.getByIds(companyIds);
 101:     }
```

### [19] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByMemberIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879 incomingBranch=L131 if (!memberIds.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=setContactTagName(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1013-L1031 incomingBranch=L131 if (!memberIds.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58 incomingBranch=L208 if (!isOffer)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=3 class=com.shy.db.service.impl.JobServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849 incomingBranch=L208 if (!isOffer)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=3 class=com.shy.common.itfc.JobNameExternalDisplay sig=getMemberId() file=xhy-common/src/main/java/com/shy/common/itfc/JobNameExternalDisplay.java#L12-L16 incomingBranch=L208 if (!isOffer)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=3 class=com.shy.common.itfc.JobNameExternalDisplay sig=setJobName(java.lang.String) file=xhy-common/src/main/java/com/shy/common/itfc/JobNameExternalDisplay.java#L18-L22 incomingBranch=L208 if (!isOffer)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
