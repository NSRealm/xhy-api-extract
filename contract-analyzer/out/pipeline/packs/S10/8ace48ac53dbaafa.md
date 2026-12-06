# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::8ace48ac53dbaafa`
- routeId: `8ace48ac53dbaafa`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/signUp/requestList`
- resolvedPath: `/admin/signUp/requestList`
- controller: `AdminSignUpController`
- handlerSignature: `com.shy.admin.controller.AdminSignUpController#requestList(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java`
- handlerSummary: 报名审核列表
- handlerDoc: 报名审核列表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| suId | query | java.lang.Long | False |  |  |
| keyType | query | java.lang.Integer | False | 1 |  |
| keyword | query | java.lang.String | False |  |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| auditStatus | query | java.lang.Integer | False |  |  |
| type | query | java.lang.Integer | False |  |  |
| feeId | query | java.lang.Long | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_member_offer, xhy_member_user, xhy_sign_request_fee, xhy_sign_up_code, xhy_sign_up_fee, xhy_sign_up_info, xhy_sign_up_request, xhy_sign_up_user, xhy_user, zp_chamber_branch, zp_expert_info, zp_job, zp_pay_notify
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_sign_request_fee | operation=requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152 | dynamicTags=foreach/if/trim
- #2 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152 | dynamicTags=foreach/if/trim
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152 | dynamicTags=foreach/if/trim
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152 | dynamicTags=foreach/if/trim
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152 | dynamicTags=foreach/if/trim
- #6 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=requestMapper.getActivityAuditing(shId,suId,userIds,auditStatus,type,requestIds,feeId) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L185 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpRequestMapper.xml#L53-152 | dynamicTags=foreach/if/trim
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getRequestIdByCondition(keyword,shId,suId) | branch=L177 if (keyType == 1) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L87 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L1111-1120 | dynamicTags=if
- #8 | kind=read | sqlOp=SELECT | table=xhy_sign_up_code | operation=codeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L979 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_sign_request_fee | operation=requestFeeMapper.getFeeListByRequestIds(requestIds) | branch=L311 if (!requestIds.isEmpty()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L328 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignRequestFeeMapper.xml#L42-58 | dynamicTags=foreach
- #10 | kind=read | sqlOp=SELECT | table=xhy_sign_up_fee | operation=requestFeeMapper.getFeeListByRequestIds(requestIds) | branch=L311 if (!requestIds.isEmpty()) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L328 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignRequestFeeMapper.xml#L42-58 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getUserIdsByAdminId(shId,adminId) | branch=L445 if (adminId != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1158 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L192-213
- #12 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getUserIdsByAdminId(shId,adminId) | branch=L445 if (adminId != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1158 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L192-213
- #13 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=zp_expert_info | operation=expertInfoMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L32 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L438 if (StringUtils.isNotBlank(keyword)) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L184 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L445 if (adminId != null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L147 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #18 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #19 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #21 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #22 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=47 | reason=LLM 源码切片仅保留前 24/47 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 13 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminSignUpController sig=requestList(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminSignUpController.java#L201-L218 incomingBranch=None
```java
 201:     /**
 202:      * 报名审核列表
 203:      */
 204:     @GetMapping("requestList")
 205:     @Operation(summary = "报名审核列表",parameters = {
 206:             @Parameter(name = "suId", description = "搜索报名事项后选择的id"),
 207:             @Parameter(name = "keyword", description = "搜索单位名称或姓名的关键字"),
 208:             @Parameter(name = "type", description = "事项类型 1活动 2培训 3考试"),
 209:             @Parameter(name = "keyType", description = "搜索类型 1被报名对象 2提交人"),
 210:             @Parameter(name = "auditStatus", description = "审核状态 0 待审核 1 已通过 2 忽略 -1 已驳回 -2 已取消 -3 等待支付"),
 211:             @Parameter(name = "feeId", description = "票种id")
 212:     })
 213:     public Object requestList(Long suId, @RequestParam(defaultValue = "1") Integer keyType, String keyword,
 214:                               @RequestShId Integer shId, Integer auditStatus, Integer type, Long feeId,
 215:                               @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
 216:         Map<String, Object> map = signUpRequestService.requestList(suId, keyword, shId, page, size, auditStatus, type, keyType, feeId);
 217:         return ResponseUtil.ok(map);
 218:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=requestList(java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L166-L199 incomingBranch=None
```java
 166:     @Override
 167:     public Map<String, Object> requestList(Long suId, String keyword, Integer shId, Integer page, Integer size,
 168:                                            Integer auditStatus, Integer type, Integer keyType, Long feeId) {
 169:         List<Long> userIds = null;
 170:         List<Long> requestIds = null;
 171:         if(CommonUtil.isNotBlank(keyword)){
 172:             if(keyType == 2){
 173:                 userIds = payNotifyService.getUserIdsByCondition(keyword, shId, null);
 174:                 if (CollUtil.isEmpty(userIds)) {
 175:                     return new HashMap<>(0);
 176:                 }
 177:             }else if(keyType == 1){
 178:                 requestIds = signUpUserQuerySupport.getRequestIdByCondition(keyword, shId, suId);
 179:                 if (CollUtil.isEmpty(requestIds)) {
 180:                     return new HashMap<>(0);
 181:                 }
 182:             }
 183:         }
 184:         PageHelper.startPage(page, size);
 185:         List<ActivityFeeAuditingExportBo> list = requestMapper.getActivityAuditing(shId, suId, userIds, auditStatus, type, requestIds, feeId);
 186: 
 187:         setSignUpUsername(list);
 188:         fillAuditUserNames(list);
 189: 
 190:         MemberUserService.disposeJobName(shId, list);
 191:         // 给列表的码 增加分销码标识
 192:         setSignUpCodePro(list);
 193:         setFeeName(list);
 194: 
 195:         HashMap<String, Object> map = new HashMap<>(2);
 196:         map.put("list", list);
 197:         map.put("total", ((int) PageInfo.of(list).getTotal()));
 198:         return map;
 199:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getUserIdsByCondition(java.lang.String,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L435-L454 incomingBranch=L172 if (keyType == 2)
```java
 435:     @Override
 436:     public List<Long> getUserIdsByCondition(String keyword, Integer shId, Long adminId) {
 437:         List<Long> userIds = null;
 438:         if (StringUtils.isNotBlank(keyword)) {
 439:             // 关键词用户搜索经 UserPoolSpi（actor 域实现），管理员范围经 MemberUserSpi（member 域实现）
 440:             userIds = userPoolSpi.getIdsByUsernameOrCompanyName(shId, keyword);
 441:             if (userIds != null && userIds.isEmpty()) {
 442:                 return userIds;
 443:             }
 444:         }
 445:         if (adminId != null) {
 446:             List<Long> ids = memberUserSpi.getUserIdsByAdminId(shId, adminId);
 447:             if (CollUtil.isNotEmpty(userIds)) {
 448:                 userIds = new ArrayList<>(CollUtil.intersection(ids, userIds));
 449:             } else {
 450:                 userIds = ids;
 451:             }
 452:         }
 453:         return userIds;
 454:     }
```

### [4] role=component depth=2 class=com.shy.db.service.support.SignUpUserQuerySupport sig=getRequestIdByCondition(java.lang.String,java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L82-L88 incomingBranch=L177 if (keyType == 1)
```java
  82:     /**
  83:      * 按关键字（报名人姓名/手机等）反查报名申请 id
  84:      * （搬自 SignUpRegistrationServiceImpl#getRequestIdByCondition）
  85:      */
  86:     public List<Long> getRequestIdByCondition(String keyword, Integer shId, Long suId) {
  87:         return signUpUserMapper.getRequestIdByCondition(keyword, shId, suId);
  88:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=setSignUpUsername(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L201-L211 incomingBranch=None
```java
 201:     private void setSignUpUsername(List<ActivityFeeAuditingExportBo> list){
 202:         if(CollUtil.isNotEmpty(list)){
 203:             List<Long> requestIds = list.stream().map(ActivityFeeAuditingExportBo::getRequestId).collect(Collectors.toList());
 204:             Map<Long, List<XhySignUpUser>> map = signUpUserQuerySupport.getByRequestIds(requestIds);
 205:             list.forEach(e -> {
 206:                 if(map.containsKey(e.getRequestId())){
 207:                     e.setSignUpUsername(map.get(e.getRequestId()).stream().map(XhySignUpUser::getUsername).collect(Collectors.joining(",")));
 208:                 }
 209:             });
 210:         }
 211:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=fillAuditUserNames(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L213-L246 incomingBranch=None
```java
 213:     /**
 214:      * 根据 audit_user_id 批量解析审核人展示名（协会后台管理员对应 xhy_user）
 215:      */
 216:     private void fillAuditUserNames(List<ActivityFeeAuditingExportBo> list) {
 217:         if (CollUtil.isEmpty(list)) {
 218:             return;
 219:         }
 220:         List<Long> auditIds = list.stream()
 221:                 .map(ActivityFeeAuditingExportBo::getAuditUserId)
 222:                 .filter(id -> id != null && id > 0)
 223:                 .distinct()
 224:                 .collect(Collectors.toList());
 225:         if (auditIds.isEmpty()) {
 226:             return;
 227:         }
 228:         Map<Long, XhyUser> userMap = MemberUserService.getByIds(auditIds);
 229:         list.forEach(item -> {
 230:             Long aid = item.getAuditUserId();
 231:             if (aid == null || aid <= 0) {
 232:                 return;
 233:             }
 234:             XhyUser u = userMap.get(aid);
 235:             if (u == null) {
 236:                 item.setAuditUserName("-");
 237:                 return;
 238:             }
 239:             String name = StringUtils.defaultString(u.getUsername());
 240:             if (StringUtils.isNotBlank(u.getMobile())) {
 241:                 item.setAuditUserName(name + "(" + u.getMobile() + ")");
 242:             } else {
 243:                 item.setAuditUserName(StringUtils.isNotBlank(name) ? name : "-");
 244:             }
 245:         });
 246:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=disposeJobName(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1444-L1447 incomingBranch=None
```java
1444:     @Override
1445:     public void disposeJobName(Integer shId, List<? extends DisposeJobName> list) {
1446:         disposeJobName(shId, list, false);
1447:     }
```

### [8] role=service depth=2 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=setSignUpCodePro(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L248-L281 incomingBranch=None
```java
 248:     /**
 249:      * 给列表的码 增加分销码标识
 250:      */
 251:     private void setSignUpCodePro(List<ActivityFeeAuditingExportBo> activityAuditing) {
 252:         // 过滤出用码报名的codeId
 253:         List<Long> codeIds = activityAuditing.stream().map(ActivityFeeAuditingExportBo::getCodeId)
 254:                 .filter(e -> e != null && e != 0L).collect(Collectors.toList());
 255:         List<Long> shareUserIds = activityAuditing.stream().map(ActivityFeeAuditingExportBo::getShareUser)
 256:                 .filter(e -> e != null && e != 0L).collect(Collectors.toList());
 257: 
 258:         // 查询这些码
 259:         List<XhySignUpCode> signUpCodes = getCodeByIds(codeIds);
 260:         Map<Long, XhyUser> userMap = MemberUserService.getByIds(shareUserIds);
 261:         // 构建码Id 映射 是否是分销码的映射
 262:         Map<Long, XhySignUpCode> codeMap = signUpCodes.stream().collect(Collectors.toMap(XhySignUpCode::getId, e -> e));
 263: 
 264:         // 设置报名属性 是否是分销码
 265:         for (ActivityFeeAuditingExportBo item : activityAuditing) {
 266:             XhySignUpCode code = codeMap.get(item.getCodeId());
 267:             Optional.ofNullable(code).ifPresent(e -> {
 268:                 item.setSignByDisCode(StringUtils.isNotBlank(e.getDisCompanyName()));
 269:                 item.setChannelSource(e.getDisCompanyName());
 270:             });
 271:             if (StringUtils.isNotBlank(item.getChannelSource())) {
 272:                 continue;
 273:             }
 274:             XhyUser user = userMap.get(item.getShareUser());
 275:             Optional.ofNullable(user).ifPresent(e -> {
 276:                 if (StringUtils.isNotBlank(e.getUsername())) {
 277:                     item.setChannelSource(e.getUsername() + "(" + e.getMobile() + ")");
 278:                 }
 279:             });
 280:         }
 281:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=setFeeName(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L309-L325 incomingBranch=None
```java
 309:     private void setFeeName(List<ActivityFeeAuditingExportBo> activityAuditing) {
 310:         List<Long> requestIds = activityAuditing.stream().map(ActivityFeeAuditingExportBo::getRequestId).filter(e -> e > 0).distinct().collect(Collectors.toList());
 311:         if (!requestIds.isEmpty()) {
 312:             Map<Long, List<MultiFeeDto>> map = getRequestFeeByRequestIds(requestIds);
 313: 
 314:             activityAuditing.forEach(e -> {
 315:                 List<MultiFeeDto> dtoList = map.getOrDefault(e.getRequestId(), new ArrayList<>(0));
 316:                 String feeName = dtoList.stream().map(MultiFeeDto::feeNameWithNum)
 317:                         .collect(Collectors.joining(","));
 318:                 e.setFeeName(feeName);
 319:                 if (e.getTotalFee() == null) {
 320:                     BigDecimal fee = dtoList.stream().map(MultiFeeDto::getTotalFee).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
 321:                     e.setTotalFee(fee);
 322:                 }
 323:             });
 324:         }
 325:     }
```

### [10] role=service depth=3 class=com.shy.db.member.spi.UserPoolSpiImpl sig=getIdsByUsernameOrCompanyName(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/UserPoolSpiImpl.java#L30-L34 incomingBranch=L438 if (StringUtils.isNotBlank(keyword))
```java
  30:     @Override
  31:     public List<Long> getIdsByUsernameOrCompanyName(Integer shId, String keyword) {
  32:         // 委托 actor 域用户搜索（原装配层 userService.getIdsByUsernameOrCompanyName 直调改经 SPI）
  33:         return userService.getIdsByUsernameOrCompanyName(shId, keyword);
  34:     }
```

### [11] role=service depth=3 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getUserIdsByAdminId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L44-L48 incomingBranch=L445 if (adminId != null)
```java
  44:     @Override
  45:     public List<Long> getUserIdsByAdminId(Integer shId, Long adminId) {
  46:         // 委托会员域管理员范围查询（原装配层 memberUserService.getUserIdsByAdminId 直调改经 SPI）
  47:         return memberUserService.getUserIdsByAdminId(shId, adminId);
  48:     }
```

### [12] role=component depth=3 class=com.shy.db.service.support.SignUpUserQuerySupport sig=getByRequestIds(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpUserQuerySupport.java#L58-L79 incomingBranch=L202 if (CollUtil.isNotEmpty(list))
```java
  58:     /**
  59:      * 按报名申请 id 集合取报名人（未删除），按 requestId 分组
  60:      * （搬自 SignUpRegistrationServiceImpl#getByRequestIds）
  61:      */
  62:     public Map<Long, List<XhySignUpUser>> getByRequestIds(List<Long> requestIds) {
  63:         if (CollUtil.isEmpty(requestIds)) {
  64:             return new HashMap<>(0);
  65:         }
  66:         // 入参可能夹带 null/0（Map 反查 keySet、历史脏数据）：空 IN 会拼出非法 SQL，0 只会白查一次，先剔除
  67:         List<Long> validRequestIds = requestIds.stream()
  68:                 .filter(id -> id != null && id > 0)
  69:                 .collect(Collectors.toList());
  70:         if (validRequestIds.isEmpty()) {
  71:             return new HashMap<>(0);
  72:         }
  73:         List<XhySignUpUser> signUpUsers = BatchExecutor.batch(log, validRequestIds, REQUEST_ID_BATCH_SIZE, batch -> {
  74:             ZPExample example = new ZPExample(XhySignUpUser.class);
  75:             example.or().andIn("requestId", batch).andEqualTo("deleted", 0);
  76:             return signUpUserMapper.selectByExample(example);
  77:         });
  78:         return signUpUsers.stream().collect(Collectors.groupingBy(XhySignUpUser::getRequestId));
  79:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147 incomingBranch=None
```java
 144:     @Override
 145:     public Map<Long, XhyUser> getByIds(List<Long> userIds) {
 146:         return userQueryService.getByIds(userIds);
 147:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=disposeJobName(java.lang.Integer,java.util.List,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1449-L1512 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=3 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=getCodeByIds(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L972-L980 incomingBranch=None
```java
 972:     @Override
 973:     public List<XhySignUpCode> getCodeByIds(List<Long> codeIds) {
 974:         if (codeIds.isEmpty()) {
 975:             return new ArrayList<>();
 976:         }
 977:         ZPExample example = new ZPExample(XhySignUpCode.class);
 978:         example.or().andIn("id", codeIds);
 979:         return codeMapper.selectByExample(example);
 980:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.SignUpRequestServiceImpl sig=getRequestFeeByRequestIds(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L327-L330 incomingBranch=L311 if (!requestIds.isEmpty())
```java
 327:     private Map<Long, List<MultiFeeDto>> getRequestFeeByRequestIds(List<Long> requestIds) {
 328:         List<MultiFeeDto> feeDtoList = requestFeeMapper.getFeeListByRequestIds(requestIds);
 329:         return feeDtoList.stream().collect(Collectors.groupingBy(MultiFeeDto::getRequestId));
 330:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getIdsByUsernameOrCompanyName(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L172-L175 incomingBranch=L438 if (StringUtils.isNotBlank(keyword))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getUserIdsByAdminId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1156-L1163 incomingBranch=L445 if (adminId != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIdsWithMemberInfo(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L138-L142 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByCompanyIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L67-L78 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.CompanyQueryService sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L28-L28 incomingBranch=None
```java
  28:     Map<Long, XhyCompany> getByIds(List<Long> companyIds);
```

### [23] role=service depth=4 class=com.shy.db.service.impl.ExpertQueryServiceImpl sig=getExpertMapByUserIds(java.util.List) file=xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L25-L34 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=other depth=4 class=com.shy.common.itfc.DisposeJobName sig=getUserId() file=xhy-common/src/main/java/com/shy/common/itfc/DisposeJobName.java#L8-L8 incomingBranch=None
```java
   8:     Long getUserId();
```
