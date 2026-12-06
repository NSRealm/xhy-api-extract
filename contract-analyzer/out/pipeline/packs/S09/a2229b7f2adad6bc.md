# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a2229b7f2adad6bc`
- routeId: `a2229b7f2adad6bc`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/user/memberJobCount`
- resolvedPath: `/admin/user/memberJobCount`
- controller: `AdminMemberController`
- handlerSignature: `com.shy.admin.controller.AdminMemberController#memberJobCount(com.shy.db.bo.MemberSearchBo,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java`
- handlerSummary: 会员等级人数统计
- handlerDoc: 会员列表左侧等级栏的数据：各等级人数。<p>入参与列表一致，但忽略 {@code jobId}（保证切换等级时各等级人数不跳变）与分页参数；只返回有会员的等级，0 人等级由前端补 0。</p>
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| memberSearchBo | body | com.shy.db.bo.MemberSearchBo | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L303`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2529`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L303`、`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2529`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_actor_type, xhy_actor_type_ref, xhy_admin, xhy_company, xhy_form_answer, xhy_form_field, xhy_global_config, xhy_global_form_config, xhy_member, xhy_practitioner, xhy_tag_subject, xhy_user, zp_cert, zp_cert_page, zp_cert_page_content, zp_chamber_branch, zp_job, zp_member_cert, zp_member_industry
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI... | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=zp_job | operation=memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI... | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308 | dynamicTags=foreach/if
- #3 | kind=read | sqlOp=SELECT | table=xhy_company | operation=memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI... | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI... | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308 | dynamicTags=foreach/if
- #5 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI... | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308 | dynamicTags=foreach/if
- #6 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_global_config | operation=globalConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L398 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=zp_member_industry | operation=memberIndustryMapper.selectByExample(example) | branch=L212 if (CollUtil.isNotEmpty(memberSearchBo.getIndustryIds())) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L270 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_tag_subject | operation=subjectMapper.selectByExample(example) | branch=L220 if (CollUtil.isNotEmpty(memberSearchBo.getTagIds())) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L308 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_form_field | operation=fieldMapper.selectByExample(example) | branch=L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_practitioner | operation=practitionerMapper.getApprovedSubjectIds(shId,typeId,subjectType) | branch=L272 if (memberSearchBo.getPractitionerTypeId() != null) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L79 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L254-264
- #13 | kind=read | sqlOp=SELECT | table=xhy_actor_type_ref | operation=practitionerMapper.getApprovedSubjectIds(shId,typeId,subjectType) | branch=L272 if (memberSearchBo.getPractitionerTypeId() != null) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L79 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L254-264
- #14 | kind=read | sqlOp=SELECT | table=xhy_actor_type | operation=practitionerMapper.getApprovedSubjectIds(shId,typeId,subjectType) | branch=L272 if (memberSearchBo.getPractitionerTypeId() != null) | callSite=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L79 | xmlEvidence=xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L254-264
- #15 | kind=read | sqlOp=SELECT | table=xhy_global_form_config | operation=formConfigMapper.selectByPrimaryKey(shId) | branch=L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #17 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByPrimaryKey(branchId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L657 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #18 | kind=read | sqlOp=SELECT | table=xhy_form_answer | operation=answerMapper.getByConditions(formId,userId,conditions,result) | branch=L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) | callSite=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351 | xmlEvidence=xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48 | dynamicTags=foreach/if/trim
- #19 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L282 if (defaultPersonalCert != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #20 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L259 if (cert != null && Boolean.TRUE.equals(needContent)) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #21 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L302 if (certId == null) | snippet=new ValidateException("请先前往证书管理模块设置会员证书模板！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L303
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L2528 if (throwException && formAnswers.isEmpty()) | snippet=new ValidateException("暂无数据！") | ev=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2529

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=30 | reason=LLM 源码切片仅保留前 24/30 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 11 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberController sig=memberJobCount(com.shy.db.bo.MemberSearchBo,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L115-L127 incomingBranch=None
```java
 115:     /**
 116:      * 会员列表左侧等级栏的数据：各等级人数。
 117:      *
 118:      * <p>入参与列表一致，但忽略 {@code jobId}（保证切换等级时各等级人数不跳变）与分页参数；
 119:      * 只返回有会员的等级，0 人等级由前端补 0。</p>
 120:      */
 121:     @PostMapping("/memberJobCount")
 122:     @Operation(summary = "会员等级人数统计")
 123:     public Object memberJobCount(@RequestBody @Validated MemberSearchBo memberSearchBo, @LoginInfo XhyPrincipal principal) {
 124:         List<MemberJobCountVo> list = memberService.countMembersByJob(memberSearchBo, principal.getUserId(),
 125:                 principal.getAdminBranch(), principal.getIsAdmin());
 126:         return ResponseUtil.ok(list);
 127:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberServiceImpl sig=countMembersByJob(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L519-L522 incomingBranch=None
```java
 519:     @Override
 520:     public List<MemberJobCountVo> countMembersByJob(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch, Integer adminLevel) {
 521:         return memberSearchService.countMembersByJob(memberSearchBo, userId, adminBranch, adminLevel);
 522:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberSearchServiceImpl sig=countMembersByJob(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L157-L166 incomingBranch=None
```java
 157:     @Override
 158:     public List<MemberJobCountVo> countMembersByJob(MemberSearchBo memberSearchBo, Long userId, Integer currentAdminBranch, Integer currentAdminLevel) {
 159:         MemberSearchFilter filter = buildSearchFilter(memberSearchBo, userId, currentAdminBranch, currentAdminLevel);
 160:         if (filter.empty) {
 161:             return new ArrayList<>(0);
 162:         }
 163:         // 人数统计刻意不带 jobId：点了左侧某个等级后，各等级人数不应跟着变（否则其它等级会变成 0）
 164:         return memberMapper.countMembersByJob(memberSearchBo, filter.companyIds, filter.memberRegions,
 165:                 filter.currentAdmin, filter.nativeRegions, filter.memberIds, filter.userIds, filter.certId);
 166:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.MemberSearchServiceImpl sig=buildSearchFilter(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L168-L312 incomingBranch=None
```java
 168:     /**
 169:      * 组装"会员列表"与"等级人数统计"共用的查询条件。
 170:      *
 171:      * <p>两条查询必须走同一套预查询（分会归属、管理员可见范围、管理区域、行业/标签/表单池、从业类型、证书），
 172:      * 否则列表与左侧人数徽标会出现口径漂移。任一步预查询命中为空时置 {@code empty}，调用方直接返回空结果，
 173:      * 避免把"必然查不到"的条件带进大表扫描。</p>
 174:      */
 175:     private MemberSearchFilter buildSearchFilter(MemberSearchBo memberSearchBo, Long userId, Integer currentAdminBranch, Integer currentAdminLevel) {
 176:         MemberSearchFilter filter = new MemberSearchFilter();
 177:         Integer shId = memberSearchBo.getShId();
 178:         //获取当前登录信息,判断当前登录人员是否是分会管理员
 179:         XhyAdmin admin = adminService.getByUserId(userId);
 180:         int adminBranch = currentAdminBranch == null ? admin.getAdminBranch() : currentAdminBranch;
 181:         int adminLevel = currentAdminLevel == null ? admin.getIsAdmin() : currentAdminLevel;
 182:         //如果是分支机构的管理员，查询必须带着对应的branchId
 183:         if (adminBranch > 0) {
 184:             memberSearchBo.setBranchId(adminBranch);
 185:         }
 186:         /** 管理员只看自己的会员 */
 187:         XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
 188:         if (globalConfig.getJustLookFollow() && adminLevel == 1) {
 189:             filter.currentAdmin = admin.getId();
 190:         }
 191:         // 独立运营开关与上面的管理员判据用同一次配置查询取：必须在 startPage 之前完成，
 192:         // 否则这条查询会消费掉 PageHelper 的 ThreadLocal，列表分页会退化成全量。
 193:         // 配置缺失按开启处理，避免误把正常协会降级成代管口径；未开启时等级只有总会一套、没有组内序号可维护。
 194:         filter.independentBranch = globalConfig == null || !Boolean.FALSE.equals(globalConfig.getIndependentBranch());
 195: 
 196:         String memberRegions = RegionCache.getDistrictsByCodeLike(memberSearchBo.getMemberRegionCode());
 197:         //如果管理员限定了区域，按限定的管理区域来
 198:         String adminRegion = adminService.getAdminRegion(shId, userId, adminBranch);
 199:         if (adminRegion != null) {
 200:             memberRegions = adminRegion;
 201:         }
 202:         filter.memberRegions = memberRegions;
 203: 
 204:         //判断当前所选的分支机构是不是专委会，如果是需要带出专委会任职关联的会员等级
 205:         filter.isCommittee = chamberBranchService.getIsCommittee(memberSearchBo.getBranchId());
 206: 
 207:         memberSearchBo.checkSortField();
 208: 
 209:         filter.nativeRegions = RegionCache.getDistrictsByCodeLike(memberSearchBo.getNativeCode());
 210: 
 211:         List<Long> companyIds = null;
 212:         if (CollUtil.isNotEmpty(memberSearchBo.getIndustryIds())) {
 213:             companyIds = userIndustryService.getCompanyIdsByIndustryIds(shId, memberSearchBo.getIndustryIds());
 214:             if (companyIds.isEmpty()) {
 215:                 filter.empty = true;
 216:                 return filter;
 217:             }
 218:         }
 219:         List<Long> memberIds = null;
 220:         if (CollUtil.isNotEmpty(memberSearchBo.getTagIds())) {
 221:             memberIds = tagService.getSubjectIdsByTagIds(shId, memberSearchBo.getTagIds(), 1);
 222:             if (memberIds.isEmpty()) {
 223:                 filter.empty = true;
 224:                 return filter;
 225:             }
 226:         }
 227:         List<Long> userIds = null;
 228:         if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) {
 229:             XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
 230:             List<Long> fieldIds = memberSearchBo.getSearchCondition().stream().map(SearchFieldVo::getFieldId).collect(Collectors.toList());
 231:             Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
 232:             memberSearchBo.getSearchCondition().forEach(e -> {
 233:                 XhyFormField formField = fieldMap.getOrDefault(e.getFieldId(),new XhyFormField());
 234:                 e.setFormId(formField.getFormId());
 235:             });
 236:             Map<Long, List<SearchFieldVo>> groupConditions = memberSearchBo.getSearchCondition().stream()
 237:                     .collect(Collectors.groupingBy(SearchFieldVo::getFormId));
 238:             for (Map.Entry<Long, List<SearchFieldVo>> entry : groupConditions.entrySet()) {
 239:                 Long formId = entry.getKey();
 240:                 List<Long> recordIds;
 241:                 try {
 242:                     recordIds = formService.searchRecord(shId, formId, entry.getValue(), true);
 243:                 } catch (Exception e) {
 244:                     filter.empty = true;
 245:                     return filter;
 246:                 }
 247:                 if (formId.equals(formConfig.getMemberPool())) {
 248:                     memberIds = memberIds == null ? recordIds : new ArrayList<>(CollUtil.intersection(memberIds, recordIds));
 249:                     if (memberIds.isEmpty() ) {
 250:                         filter.empty = true;
 251:                         return filter;
 252:                     }
 253:                 }
 254:                 if (formId.equals(formConfig.getCompanyPool())) {
 255:                     companyIds = companyIds == null ? recordIds : new ArrayList<>(CollUtil.intersection(companyIds, recordIds));
 256:                     if (companyIds.isEmpty() ) {
 257:                         filter.empty = true;
 258:                         return filter;
 259:                     }
 260:                 }
 261:                 if (formId.equals(formConfig.getUserPool())) {
 262:                     userIds = recordIds;
 263:                 }
 264:             }
 265:         }
 266:         //如果有选定会员，则只搜索选定会员
 267:         if (CollUtil.isNotEmpty(memberSearchBo.getSelectedMemberIds())) {
 268:             memberIds = memberSearchBo.getSelectedMemberIds();
 269:         }
 270: 
 271:         // 从业类型筛选：预查已审核从业主体id（个人=userId、单位=companyId），与已有表单池/行业条件求交集
 272:         if (memberSearchBo.getPractitionerTypeId() != null) {
 273:             List<Long> practitionerUserIds = practitionerQueryService.getApprovedSubjectIds(shId, memberSearchBo.getPractitionerTypeId(), 1);
 274:             if (practitionerUserIds.isEmpty()) {
 275:                 filter.empty = true;
 276:                 return filter;
 277:             }
 278:             userIds = userIds == null ? practitionerUserIds : new ArrayList<>(CollUtil.intersection(userIds, practitionerUserIds));
 279:             if (userIds.isEmpty()) {
 280:                 filter.empty = true;
 281:                 return filter;
 282:             }
 283:         }
 284:         if (memberSearchBo.getPractitionerCompanyTypeId() != null) {
 285:             List<Long> practitionerCompanyIds = practitionerQueryService.getApprovedSubjectIds(shId, memberSearchBo.getPractitionerCompanyTypeId(), 2);
 286:             if (practitionerCompanyIds.isEmpty()) {
 287:                 filter.empty = true;
... (已截断，原范围 L168-L312)
```

### [5] role=service depth=4 class=com.shy.db.service.impl.AdminServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76 incomingBranch=None
```java
  64:     @Override
  65:     public XhyAdmin getByUserId(Long userId) {
  66:         ZPExample example = new ZPExample(XhyAdmin.class);
  67:         example.and().andEqualTo("userId", userId)
  68:                 .andEqualTo("deleted", false);
  69:         example.setOrderByClause("sh_id asc, id asc");
  70:         XhyAdmin admin = adminMapper.selectByExampleLimitOne(example);
  71:         if (admin == null) {
  72:             return null;
  73:         }
  74:         applyUserInfo(admin, userService.getById(admin.getUserId()));
  75:         return admin;
  76:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=getGlobalConfig(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59 incomingBranch=None
```java
  56:     @Override
  57:     public XhyGlobalConfig getGlobalConfig(Integer shId) {
  58:         return globalConfigMapper.selectByPrimaryKey(shId);
  59:     }
```

### [7] role=other depth=4 class=com.shy.common.util.RegionCache sig=getDistrictsByCodeLike(java.lang.Integer) file=xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142 incomingBranch=None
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

### [8] role=service depth=4 class=com.shy.db.service.impl.AdminServiceImpl sig=getAdminRegion(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L242-L251 incomingBranch=None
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

### [9] role=service depth=4 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getIsCommittee(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L393-L400 incomingBranch=None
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

### [10] role=service depth=4 class=com.shy.db.service.impl.UserIndustryServiceImpl sig=getCompanyIdsByIndustryIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L265-L271 incomingBranch=L212 if (CollUtil.isNotEmpty(memberSearchBo.getIndustryIds()))
```java
 265:     @Override
 266:     public List<Long> getCompanyIdsByIndustryIds(Integer shId, List<Integer> industryIds) {
 267:         ZPExample example = new ZPExample(ZpMemberIndustry.class);
 268:         example.or().andIn("industryId", industryIds).andEqualTo("shId", shId)
 269:                 .andEqualTo("deleted", 0);
 270:         return memberIndustryMapper.selectByExample(example).stream().map(ZpMemberIndustry::getCompanyId).collect(Collectors.toList());
 271:     }
```

### [11] role=service depth=4 class=com.shy.db.service.impl.TagServiceImpl sig=getSubjectIdsByTagIds(java.lang.Integer,java.util.List,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L302-L309 incomingBranch=L220 if (CollUtil.isNotEmpty(memberSearchBo.getTagIds()))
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

### [12] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584 incomingBranch=L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))
```java
1580:     @Override
1581:     public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
1582:         // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
1583:         return formQueryService.getGlobalFormConfig(shId);
1584:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=getFieldByIds(java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488 incomingBranch=L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=service depth=4 class=com.shy.db.service.impl.FormServiceImpl sig=searchRecord(java.lang.Integer,java.lang.Long,java.util.List,java.lang.Boolean) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2525-L2532 incomingBranch=L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=4 class=com.shy.db.service.impl.PractitionerQueryServiceImpl sig=getApprovedSubjectIds(java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L77-L80 incomingBranch=L272 if (memberSearchBo.getPractitionerTypeId() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.MemberCertServiceImpl sig=getDefaultCert(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L267-L315 incomingBranch=L299 if (memberSearchBo.getHasCert() != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=5 class=com.shy.db.service.impl.AdminServiceImpl sig=applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=5 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=5 class=com.shy.db.member.spi.ChamberBranchReadSpiImpl sig=getServiceRegionCodeIfServiceCentre(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ChamberBranchReadSpiImpl.java#L33-L36 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.service.impl.FormQueryServiceImpl sig=getGlobalFormConfig(java.lang.Integer) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39 incomingBranch=L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.service.impl.FormServiceImpl sig=getByConditions(java.lang.Integer,java.lang.Long,java.util.List,java.util.List) file=xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4339-L4342 incomingBranch=L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245 incomingBranch=L282 if (defaultPersonalCert != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=6 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getServiceRegionCodeIfServiceCentre(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L647-L662 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
