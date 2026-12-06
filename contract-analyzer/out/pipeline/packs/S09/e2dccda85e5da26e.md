# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e2dccda85e5da26e`
- routeId: `e2dccda85e5da26e`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/memberOffer/applyList`
- resolvedPath: `/admin/memberOffer/applyList`
- controller: `AdminMemberOfferController`
- handlerSignature: `com.shy.admin.controller.AdminMemberOfferController#applyList(java.lang.Integer,com.shy.common.dto.ApplyUserDto,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java`
- handlerSummary: 申请列表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| applyUserDto | modelAttribute | com.shy.common.dto.ApplyUserDto | False |  |  |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L202`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L69`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L250`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L202`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L69`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L250`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_member_apply, xhy_process, xhy_process_log, xhy_process_node, xhy_user, zp_job, zp_pay_notify
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectCountByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L196 | via=SelectCountByExampleMapper.selectCountByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_member_apply | operation=memberApplyMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L269 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | branch=L247 if (applyUserDto.getNodeId() != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L113 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1004 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L383 if (queryUsers) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=zp_pay_notify | operation=payNotifyMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyQueryServiceImpl.java#L56 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #10 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #11 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #12 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(admin == null,"未找到管理员信息！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L202
- #2 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L68 if (!Objects.equals(adminBranch,branchId)) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L69
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L249 if (CollUtil.isEmpty(processIds)) | snippet=new ValidateException("暂无记录") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L250
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L259 if (subjectIds.isEmpty()) | snippet=new ValidateException("暂无记录") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L260
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (request == null) | snippet=new BizException("系统异常，未获取到请求") | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38
- #6 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L44 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45
- #7 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=45 | reason=LLM 源码切片仅保留前 24/45 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberOfferController sig=applyList(java.lang.Integer,com.shy.common.dto.ApplyUserDto,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L221-L228 incomingBranch=None
```java
 221:     @GetMapping("/applyList")
 222:     @Operation(summary = "申请列表")
 223:     public Object applyList(@RequestShId Integer shId, ApplyUserDto applyUserDto, @RequestUser Long userId) {
 224:         applyUserDto.setShId(shId);
 225:         applyUserDto.setApplyType(13);
 226:         Map<String, Object> map = userApplyService.getList(applyUserDto, userId);
 227:         return ResponseUtil.ok(map);
 228:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getList(com.shy.common.dto.ApplyUserDto,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L199-L219 incomingBranch=None
```java
 199:     @Override
 200:     public Map<String, Object> getList(ApplyUserDto applyUserDto, Long userId) {
 201:         XhyAdmin admin = adminService.getByUserId(userId);
 202:         AssertUtils.error(admin == null, "未找到管理员信息！");
 203:         // 分会管理员只能看本机构的申请：未传机构按本机构，传了别的机构直接无访问权限
 204:         Integer branchId = branchScopeGuard.scopeBranch(applyUserDto.getBranchId());
 205:         applyUserDto.setBranchId(branchId);
 206: 
 207:         Integer shId = applyUserDto.getShId();
 208:         int notAuditCount = getNotAuditCount(shId, applyUserDto.getApplyType(), branchId);
 209:         List<XhyMemberApply> list = getMemberApplies(applyUserDto);
 210: 
 211:         Map<String, Object> map = new HashMap<>();
 212:         map.put("list", list);
 213:         if (applyUserDto.getNeedPage()) {
 214:             map.put("count", ((int) PageInfo.of(list).getTotal()));
 215:         }
 216:         map.put("notAuditCount", notAuditCount);
 217: 
 218:         return map;
 219:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.AdminServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76 incomingBranch=None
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

### [4] role=component depth=2 class=com.shy.db.util.MemberBranchScopeGuard sig=scopeBranch(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L57-L72 incomingBranch=None
```java
  57:     /**
  58:      * 读接口的机构收口：总会身份原样返回；分会管理员未传 branchId 按本机构，传了别的机构直接拒绝。
  59:      */
  60:     public Integer scopeBranch(Integer branchId) {
  61:         int adminBranch = currentAdminBranch();
  62:         if (adminBranch <= HQ_BRANCH_ID) {
  63:             return branchId;
  64:         }
  65:         if (branchId == null) {
  66:             return adminBranch;
  67:         }
  68:         if (!Objects.equals(adminBranch, branchId)) {
  69:             throw new NoAuthorityException();
  70:         }
  71:         return branchId;
  72:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getNotAuditCount(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L182-L197 incomingBranch=None
```java
 182:     @Override
 183:     public Integer getNotAuditCount(Integer shId, Integer applyType, Integer branchId) {
 184:         ZPExample example = new ZPExample(XhyMemberApply.class);
 185:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
 186:                 .andEqualTo("auditStatus", 0)
 187:                 .andEqualTo("applyType", applyType);
 188:         if (branchId != null) {
 189:             criteria.andEqualTo("branchId", branchId);
 190:         }
 191:         if (branchId == null || branchId == 0) {
 192:             criteria.andIn("applyStatus", Lists.newArrayList(ApplyStatusEnum.WAIT_CONFIRM_PAY.getStatus(),
 193:                     ApplyStatusEnum.WAIT_CHECK.getStatus(), ApplyStatusEnum.WAIT_VOTE.getStatus(),
 194:                     ApplyStatusEnum.PASS_CONFIRM_PAY.getStatus()));
 195:         }
 196:         return memberApplyMapper.selectCountByExample(example);
 197:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getMemberApplies(com.shy.common.dto.ApplyUserDto) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L221-L273 incomingBranch=None
```java
 221:     @Override
 222:     public List<XhyMemberApply> getMemberApplies(ApplyUserDto applyUserDto) {
 223:         ZPExample example = new ZPExample(XhyMemberApply.class);
 224:         Example.Criteria criteria = example.or().andEqualTo("shId", applyUserDto.getShId())
 225:                 .andEqualTo("deleted", 0)
 226:                 .andEqualTo("applyType", applyUserDto.getApplyType());
 227: 
 228:         if (applyUserDto.getBranchId() != null) {
 229:             example.and().orEqualTo("branchId", applyUserDto.getBranchId()).orEqualTo("offerBranch", applyUserDto.getBranchId());
 230:         }
 231:         if (applyUserDto.getMemberType() != null) {
 232:             criteria.andEqualTo("memberType", applyUserDto.getMemberType())
 233:                     .andEqualTo("practitionerType", applyUserDto.getPractitionerType());
 234:         }
 235:         if (applyUserDto.getStartTime() != null) {
 236:             criteria.andBetween("auditTime", applyUserDto.getStartTime(), applyUserDto.getEndTime());
 237:         }
 238: 
 239:         if (applyUserDto.getAuditStatus() != null) {
 240:             if (applyUserDto.getAuditStatus() == 0 && (applyUserDto.getBranchId() == null || applyUserDto.getBranchId() == 0)) {
 241:                 criteria.andIn("applyStatus", Lists.newArrayList(ApplyStatusEnum.WAIT_CONFIRM_PAY.getStatus(),
 242:                         ApplyStatusEnum.WAIT_CHECK.getStatus(), ApplyStatusEnum.WAIT_VOTE.getStatus(),
 243:                         ApplyStatusEnum.PASS_CONFIRM_PAY.getStatus()));
 244:             }
 245:             criteria.andEqualTo("auditStatus", applyUserDto.getAuditStatus());
 246:         }
 247:         if (applyUserDto.getNodeId() != null) {
 248:             List<Long> processIds = processService.getProcessIdByNodeId(applyUserDto.getShId(), applyUserDto.getNodeId());
 249:             if (CollUtil.isEmpty(processIds)) {
 250:                 throw new ValidateException("暂无记录");
 251:             }
 252:             criteria.andIn("processId", processIds);
 253:         }
 254:         // 携带了关键字
 255:         if (StringUtils.isNotBlank(applyUserDto.getKeyword())) {
 256:             // 根据查询类型和关键字 查询主体id
 257:             List<Long> subjectIds = getSearchSubjectIds(applyUserDto.getShId(), applyUserDto.getMemberType(), applyUserDto.getKeyword());
 258:             // 如果subjectIds为空 直接返回
 259:             if (subjectIds.isEmpty()) {
 260:                 throw new ValidateException("暂无记录");
 261:             }
 262:             criteria.andIn("subjectId", subjectIds);
 263:         }
 264:         example.setOrderByClause("create_time desc");
 265: 
 266:         if (applyUserDto.getNeedPage()) {
 267:             PageHelper.startPage(applyUserDto.getPage(), applyUserDto.getLimit());
 268:         }
 269:         List<XhyMemberApply> list = memberApplyMapper.selectByExample(example);
 270: 
 271:         setOtherInfo(applyUserDto.getShId(), list, applyUserDto.getApplyType());
 272:         return list;
 273:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.AdminServiceImpl sig=applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118 incomingBranch=None
```java
 110:     private void applyUserInfo(XhyAdmin admin, XhyUser user) {
 111:         if (user == null) {
 112:             admin.setUsername(null);
 113:             admin.setMobile(null);
 114:             return;
 115:         }
 116:         admin.setUsername(user.getUsername());
 117:         admin.setMobile(user.getMobile());
 118:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
```java
 113:     @Override
 114:     public XhyUser getById(Long userId) {
 115:         return userQueryService.getById(userId);
 116:     }
```

### [9] role=component depth=3 class=com.shy.db.util.MemberBranchScopeGuard sig=currentAdminBranch() file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L34-L48 incomingBranch=None
```java
  34:     /**
  35:      * 当前登录身份的分会 id：0 = 总会/不限；取不到登录态也按 0（不限制）。
  36:      */
  37:     public int currentAdminBranch() {
  38:         try {
  39:             XhyPrincipal principal = tokenUtils.getPrincipal();
  40:             if (principal == null) {
  41:                 return HQ_BRANCH_ID;
  42:             }
  43:             return Math.max(principal.getAdminBranch(), HQ_BRANCH_ID);
  44:         } catch (Exception e) {
  45:             // 无请求上下文（异步/定时）时 ThreadLocal 取不到主体，按总会放行
  46:             return HQ_BRANCH_ID;
  47:         }
  48:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.ProcessServiceImpl sig=getProcessIdByNodeId(int,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L96-L99 incomingBranch=L247 if (applyUserDto.getNodeId() != null)
```java
  96:     @Override
  97:     public List<Long> getProcessIdByNodeId(int shId, Long nodeId) {
  98:         return processInstanceService.getProcessIdByNodeId(shId, nodeId);
  99:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=getSearchSubjectIds(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L368-L400 incomingBranch=L255 if (StringUtils.isNotBlank(applyUserDto.getKeyword()))
```java
 368:     /**
 369:      * 根据会员类型和关键字搜索对应主体
 370:      *
 371:      * @param shId       商会id
 372:      * @param memberType 会员类型
 373:      * @param keyword    关键字
 374:      * @return 主体id
 375:      */
 376:     private List<Long> getSearchSubjectIds(Integer shId, Integer memberType, String keyword) {
 377:         // 是否查询对应主体
 378:         boolean queryUsers = Objects.equals(memberType, 1) || memberType == null;
 379:         boolean queryCompanies = Objects.equals(memberType, 2) || memberType == null;
 380:         List<Long> subjectIds = new ArrayList<>();
 381: 
 382:         // 查询用户
 383:         if (queryUsers) {
 384:             // 有查询个人用户的 就用姓名和单位名称模糊匹配
 385:             subjectIds.addAll(userService.getIdsByUsername(shId, keyword));
 386:         }
 387:         // 查询单位
 388:         if (queryCompanies) {
 389:             // 查询单位是 先是单位名称匹配上的
 390:             subjectIds.addAll(companyService.getByCompanyName(shId, keyword)
 391:                     .stream()
 392:                     .map(XhyCompany::getId)
 393:                     .collect(Collectors.toList()));
 394:             // 然后查询满足姓名的单位管理员
 395:             List<Long> adminUserIds = userService.getIdsByUsername(shId, keyword);
 396:             subjectIds.addAll(companyService.getCompanyIdsByAdminIds(shId, adminUserIds));
 397:         }
 398: 
 399:         return subjectIds;
 400:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.UserApplyServiceImpl sig=setOtherInfo(int,java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L288-L366 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [13] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [14] role=component depth=4 class=com.shy.common.util.TokenUtils sig=getPrincipal() file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48 incomingBranch=None
```java
  35:     public XhyPrincipal getPrincipal() {
  36:         HttpServletRequest request = RequestContextUtil.getRequest();
  37:         if (request == null) {
  38:             throw new BizException("系统异常，未获取到请求");
  39:         }
  40: 
  41:         String tokenKey = getTokenKey(request, true);
  42:         //redis获取认证信息
  43:         Authentication authentication = redisTokenStore.readAuthentication(tokenKey);
  44:         if (authentication == null) {
  45:             throw new AuthorityExpiredException();
  46:         }
  47:         return ((XhyPrincipal) authentication.getPrincipal());
  48:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.ProcessInstanceServiceImpl sig=getProcessIdByNodeId(int,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L109-L115 incomingBranch=L247 if (applyUserDto.getNodeId() != null)
```java
 109:     @Override
 110:     public List<Long> getProcessIdByNodeId(int shId, Long nodeId) {
 111:         ZPExample example = new ZPExample(XhyProcess.class);
 112:         example.and().andEqualTo("shId", shId).andEqualTo("nodeId", nodeId).andEqualTo("deleted", false);
 113:         List<XhyProcess> processList = processMapper.selectByExample(example);
 114:         return processList.stream().map(XhyProcess::getId).collect(Collectors.toList());
 115:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getIdsByUsername(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L177-L180 incomingBranch=L383 if (queryUsers)
```java
 177:     @Override
 178:     public List<Long> getIdsByUsername(Integer shId, String keyword) {
 179:         return userQueryService.getIdsByUsername(shId, keyword);
 180:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=getByCompanyName(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L78-L81 incomingBranch=L388 if (queryCompanies)
```java
  78:     @Override
  79:     public List<XhyCompany> getByCompanyName(Integer shId, String companyName) {
  80:         return companyQueryService.getByCompanyName(shId, companyName);
  81:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=getCompanyIdsByAdminIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L123-L126 incomingBranch=L388 if (queryCompanies)
```java
 123:     @Override
 124:     public List<Long> getCompanyIdsByAdminIds(Integer shId, List<Long> adminUserIds) {
 125:         return companyQueryService.getCompanyIdsByAdminIds(shId, adminUserIds);
 126:     }
```

### [19] role=service depth=4 class=com.shy.db.service.impl.PayNotifyServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayNotifyServiceImpl.java#L744-L748 incomingBranch=None
```java
 744:     @Override
 745:     public Map<Integer, TkPayNotify> getByIds(List<Integer> notifyIds) {
 746:         // 只读查询转发到 PayNotifyQueryService（#4049 环3）：对外签名、方法名（决定读库路由）均不变
 747:         return payNotifyQueryService.getByIds(notifyIds).stream().collect(Collectors.toMap(TkPayNotify::getId, e -> e));
 748:     }
```

### [20] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=getCurOperateUserInfoBatch(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496 incomingBranch=None
```java
 494:     public Map<Long, ProcessUserBo> getCurOperateUserInfoBatch(Integer shId, List<Long> processIds) {
 495:         return processOperateUserService.getCurOperateUserInfo(shId, processIds);
 496:     }
```

### [21] role=service depth=4 class=com.shy.db.service.impl.MemberServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L904-L907 incomingBranch=None
```java
 904:     @Override
 905:     public List<XhyMember> getByIds(List<Long> memberIds) {
 906:         return memberQueryService.getByIds(memberIds);
 907:     }
```

### [22] role=service depth=4 class=com.shy.db.service.impl.CompanyServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101 incomingBranch=L302 if (applyType == 13)
```java
  98:     @Override
  99:     public Map<Long, XhyCompany> getByIds(List<Long> companyIds) {
 100:         return companyQueryService.getByIds(companyIds);
 101:     }
```

### [23] role=service depth=4 class=com.shy.db.service.impl.JobServiceImpl sig=getTitleMapByIds(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L997-L1005 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
