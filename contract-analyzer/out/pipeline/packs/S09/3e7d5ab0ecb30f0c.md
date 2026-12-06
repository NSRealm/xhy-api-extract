# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::3e7d5ab0ecb30f0c`
- routeId: `3e7d5ab0ecb30f0c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/memberOffer/vote/delete`
- resolvedPath: `/admin/memberOffer/vote/delete`
- controller: `AdminMemberOfferController`
- handlerSignature: `com.shy.admin.controller.AdminMemberOfferController#deleteVote(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java`
- handlerSummary: 删除任职投票组
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| voteId | queryOrForm | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L215`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L216`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L84`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L215`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L216`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L84`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member_offer_vote, xhy_vote_group
- tablesWritten: xhy_member_offer_vote, xhy_vote_group

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_offer_vote | operation=voteMapper.selectByPrimaryKey(voteId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L214 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=xhy_member_offer_vote | operation=voteMapper.updateByPrimaryKeySelective(update) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L223 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=read | sqlOp=SELECT | table=xhy_vote_group | operation=groupMapper.selectByPrimaryKey(groupId) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L128 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #4 | kind=write | sqlOp=DML | table=xhy_vote_group | operation=groupMapper.updateByPrimaryKeySelective(update) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L139 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(record == null || Boolean.TRUE.equals(record.getDeleted()),"投票记录不存在") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L215
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(record.getShId(),shId),"投票记录不存在") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L216
- #3 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L83 if (!Objects.equals(adminBranch,targetBranchId)) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L84
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Objects.equals(group.getShId(),shId),"表决分组不存在") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L133
- #5 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (request == null) | snippet=new BizException("系统异常，未获取到请求") | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38
- #6 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L44 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45
- #7 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.MemberOfferVoteServiceImpl | method=delete(java.lang.Integer,java.lang.Long) | evidence=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L212

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_member_offer_vote ← operation=voteMapper.updateByPrimaryKeySelective(update) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L223
- 表 xhy_vote_group ← operation=groupMapper.updateByPrimaryKeySelective(update) callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L139

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberOfferController sig=deleteVote(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberOfferController.java#L440-L445 incomingBranch=None
```java
 440:     @PostMapping("/vote/delete")
 441:     @Operation(summary = "删除任职投票组")
 442:     public Object deleteVote(@RequestShId Integer shId, @RequestParam Long voteId) {
 443:         memberOfferVoteService.delete(shId, voteId);
 444:         return ResponseUtil.ok();
 445:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberOfferVoteServiceImpl sig=delete(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferVoteServiceImpl.java#L211-L225 incomingBranch=None
```java
 211:     @Override
 212:     @Transactional(rollbackFor = Exception.class)
 213:     public void delete(Integer shId, Long voteId) {
 214:         XhyMemberOfferVote record = voteId == null ? null : voteMapper.selectByPrimaryKey(voteId);
 215:         AssertUtils.error(record == null || Boolean.TRUE.equals(record.getDeleted()), "投票记录不存在");
 216:         AssertUtils.error(!Objects.equals(record.getShId(), shId), "投票记录不存在");
 217:         branchScopeGuard.assertBranch(record.getBranchId());
 218:         // 关联记录逻辑删除：列表不再展示；分组同时结束，避免已删除的二维码还能继续投票
 219:         XhyMemberOfferVote update = new XhyMemberOfferVote();
 220:         update.setId(record.getId());
 221:         update.setDeleted(true);
 222:         update.setUpdateTime(new Date());
 223:         voteMapper.updateByPrimaryKeySelective(update);
 224:         offerVoteSpi.endVoteGroup(shId, record.getGroupId());
 225:     }
```

### [3] role=component depth=2 class=com.shy.db.util.MemberBranchScopeGuard sig=assertBranch(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L74-L86 incomingBranch=None
```java
  74:     /**
  75:      * 写接口的机构收口：branchId 必须是本机构；null 视为总会（0），分会管理员调用即拒绝。
  76:      */
  77:     public void assertBranch(Integer branchId) {
  78:         int adminBranch = currentAdminBranch();
  79:         if (adminBranch <= HQ_BRANCH_ID) {
  80:             return;
  81:         }
  82:         int targetBranchId = branchId == null ? HQ_BRANCH_ID : branchId;
  83:         if (!Objects.equals(adminBranch, targetBranchId)) {
  84:             throw new NoAuthorityException();
  85:         }
  86:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.OfferVoteSpiImpl sig=endVoteGroup(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/OfferVoteSpiImpl.java#L126-L140 incomingBranch=None
```java
 126:     @Override
 127:     public void endVoteGroup(Integer shId, Long groupId) {
 128:         XhyVoteGroup group = groupId == null ? null : groupMapper.selectByPrimaryKey(groupId);
 129:         // 分组已被清理时不做任何事：调用方（删除投票组）仍应能清掉关联记录
 130:         if (group == null || Boolean.TRUE.equals(group.getDeleted())) {
 131:             return;
 132:         }
 133:         AssertUtils.error(!Objects.equals(group.getShId(), shId), "表决分组不存在");
 134:         // 只改结束时间，仍采用分组时间校验拦截后续投票；不清表决事项、不删已投记录
 135:         XhyVoteGroup update = new XhyVoteGroup();
 136:         update.setId(groupId);
 137:         update.setEndTime(new Date());
 138:         update.setUpdateTime(new Date());
 139:         groupMapper.updateByPrimaryKeySelective(update);
 140:     }
```

### [5] role=component depth=3 class=com.shy.db.util.MemberBranchScopeGuard sig=currentAdminBranch() file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L34-L48 incomingBranch=None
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

### [6] role=component depth=4 class=com.shy.common.util.TokenUtils sig=getPrincipal() file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48 incomingBranch=None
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

### [7] role=other depth=5 class=com.shy.common.util.RequestContextUtil sig=getRequest() file=xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27 incomingBranch=None
```java
  21:     public static HttpServletRequest getRequest() {
  22:         ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
  23:         if (requestAttributes != null) {
  24:             return requestAttributes.getRequest();
  25:         }
  26:         return null;
  27:     }
```

### [8] role=component depth=5 class=com.shy.common.util.TokenUtils sig=getTokenKey(javax.servlet.http.HttpServletRequest,boolean) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138 incomingBranch=None
```java
 124:     /**
 125:      * 取 token（mustExist=true 时无 token 视为"凭证缺失"）：
 126:      * 抛 {@link AuthorityExpiredException} → errno 401「登录过期！」，由客户端静默重登 + 重放自愈。
 127:      * <p>
 128:      * 历史说明：早期设计曾计划在此抛 NeedWxLoginException（errno 448），但该分支最终收敛为 401
 129:      * （未携带 token 与 token 失效用同一个码，客户端动作一致：重登 + 重放），448 目前没有任何抛出点，
 130:      * 客户端也不应再对 448 做特殊处理。码表见 mina/utils/errno.js。
 131:      */
 132:     private String getTokenKey(HttpServletRequest request, boolean mustExist) {
 133:         String token = resolveBearerToken(request);
 134:         if (mustExist && StringUtils.isBlank(token)) {
 135:             throw new AuthorityExpiredException();
 136:         }
 137:         return token;
 138:     }
```

### [9] role=component depth=6 class=com.shy.common.util.TokenUtils sig=resolveBearerToken(javax.servlet.http.HttpServletRequest) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122 incomingBranch=None
```java
 108:     /**
 109:      * 从请求头解析 Bearer token（统一入口，各处取签名密钥/token 复用）：
 110:      * 无请求上下文、未携带 Authorization、格式异常均返回 null
 111:      */
 112:     public static String resolveBearerToken(HttpServletRequest request) {
 113:         if (request == null) {
 114:             return null;
 115:         }
 116:         String authorization = request.getHeader("Authorization");
 117:         if (StringUtils.isBlank(authorization)) {
 118:             return null;
 119:         }
 120:         String[] arr = authorization.split(" ");
 121:         return arr.length > 1 ? arr[1] : null;
 122:     }
```
