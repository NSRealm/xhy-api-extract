# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::772ef628dfd9bebc`
- routeId: `772ef628dfd9bebc`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/minaAdmin/comment/commentDetail`
- resolvedPath: `/minaAdmin/comment/commentDetail`
- controller: `MinaCommentController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaCommentController#commentDetail(java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java`
- handlerSummary: 
- handlerDoc: 根据评论id 查询评论详情 @param id  评论id
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | query | java.lang.Long | True |  |  |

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
- tablesRead: xhy_member, xhy_member_offer, xhy_member_user, zp_chamber_branch, zp_comment, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_comment | operation=commentMapper.selectByPrimaryKey(commentId) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #3 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #4 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 6 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaCommentController sig=commentDetail(java.lang.Long) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCommentController.java#L58-L67 incomingBranch=None
```java
  58:     /**
  59:      * 根据评论id 查询评论详情
  60:      *
  61:      * @param id 评论id
  62:      */
  63:     @GetMapping("commentDetail")
  64:     public Object commentDetail( @RequestParam Long id) {
  65:         ZpComment comment = commentService.getCommentDetail(id);
  66:         return ResponseUtil.ok(comment);
  67:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CommentServiceImpl sig=getCommentDetail(java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L263-L277 incomingBranch=None
```java
 263:     @Override
 264:     public ZpComment getCommentDetail(Long id) {
 265:         ZpComment comment = getById(id);
 266:         if (comment == null || comment.getDeleted()) {
 267:             return null;
 268:         }
 269: 
 270:         // 收集userId
 271:         List<Long> userIds = Collections.singletonList(comment.getUserId());
 272:         Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
 273:         // 设置用户信息
 274:         setUserInfo(comment, userMap);
 275: 
 276:         return comment;
 277:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.CommentServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L247-L250 incomingBranch=None
```java
 247:     @Override
 248:     public ZpComment getById(Long commentId) {
 249:         return commentMapper.selectByPrimaryKey(commentId);
 250:     }
```

### [4] role=service depth=2 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64 incomingBranch=None
```java
  50:     @Override
  51:     public Map<Long, UserBo> getByIds(List<Long> userIds) {
  52:         if (userIds == null || userIds.isEmpty()) {
  53:             return Collections.emptyMap();
  54:         }
  55:         Map<Long, XhyUser> users = memberUserQueryService.getByIdsWithMemberInfo(userIds);
  56:         if (users.isEmpty()) {
  57:             return Collections.emptyMap();
  58:         }
  59:         return users.values().stream()
  60:                 .filter(Objects::nonNull)
  61:                 .map(this::toBo)
  62:                 .filter(Objects::nonNull)
  63:                 .collect(Collectors.toMap(UserBo::getId, dto -> dto, (a, b) -> a, LinkedHashMap::new));
  64:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.CommentServiceImpl sig=setUserInfo(com.shy.db.entity.ZpComment,java.util.Map) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/CommentServiceImpl.java#L279-L286 incomingBranch=None
```java
 279:     private void setUserInfo(ZpComment comment, Map<Long, UserBo> userMap) {
 280:         UserBo user = userMap.getOrDefault(comment.getUserId(), new UserBo());
 281:         comment.setUsername(StringUtils.isBlank(user.getUsername()) ? "匿名" : user.getUsername());
 282:         comment.setJobName(user.getJobName());
 283:         comment.setOwnAvatar(user.getOwnAvatar());
 284:         comment.setCompanyJob(user.getCompanyJob());
 285:         comment.setCompanyName(user.getCompanyName());
 286:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdsWithMemberInfo(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L52-L59 incomingBranch=None
```java
  52:     @Override
  53:     public Map<Long, XhyUser> getByIdsWithMemberInfo(List<Long> userIds) {
  54:         Map<Long, XhyUser> users = userQueryService.getByIds(userIds);
  55:         if (!users.isEmpty()) {
  56:             setMemberInfos(new ArrayList<>(users.values()));
  57:         }
  58:         return users;
  59:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69 incomingBranch=None
```java
  57:     @Override
  58:     public Map<Long, XhyUser> getByIds(List<Long> userIds) {
  59:         if (CollUtil.isEmpty(userIds)) {
  60:             return new HashMap<>(0);
  61:         }
  62:         // 分批查后合并（去重/批大小/告警由 BatchExecutor 内部处理），避免超长 IN 触发全表扫
  63:         return BatchExecutor.batchMap(log, userIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
  64:             ZPExample example = new ZPExample(XhyUser.class);
  65:             example.or().andIn("id", batch);
  66:             return userMapper.selectByExample(example).stream()
  67:                     .collect(Collectors.toMap(XhyUser::getId, e -> e, (a, b) -> a, LinkedHashMap::new));
  68:         });
  69:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=setMemberInfos(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L93-L123 incomingBranch=L55 if (!users.isEmpty())
```java
  93:     @Override
  94:     public void setMemberInfos(List<XhyUser> users) {
  95:         if (users.isEmpty()) {
  96:             return;
  97:         }
  98:         List<Long> userIds = users.stream().map(XhyUser::getId).collect(Collectors.toList());
  99:         Map<Long, List<XhyMember>> userMemberMap = getMemberInfoByUserIds(userIds);
 100:         List<XhyMemberOffer> memberOffers = memberOfferQuerySupport.getByUserIds(userIds);
 101:         // 同上：批量取任职也要补 jobName
 102:         memberOfferJobNameSupport.fillJobName(memberOffers);
 103:         Map<Long, List<XhyMemberOffer>> offerMap = memberOffers.stream()
 104:                 .collect(Collectors.groupingBy(XhyMemberOffer::getUserId));
 105:         users.forEach(e -> {
 106:             List<XhyMember> members = userMemberMap.getOrDefault(e.getId(), new ArrayList<>(0));
 107:             e.setMemberInfos(members);
 108:             List<XhyMemberOffer> offerList = offerMap.getOrDefault(e.getId(), new ArrayList<>());
 109:             e.setOffers(offerList);
 110:             if (!CollUtil.isEmpty(members)) {
 111:                 XhyMember member = members.get(0);
 112:                 e.setUserType(member.getUserType());
 113:                 e.setMemberId(member.getId());
 114:                 e.setJobName(member.getJobName());
 115:                 e.setMemberType(member.getMemberType());
 116:                 e.setMemberNo(member.getMemberNo());
 117:             } else {
 118:                 e.setMemberId(0L);
 119:                 e.setJobName(UserTypeEnum.GUEST_OTHER.getDesc());
 120:                 e.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
 121:             }
 122:         });
 123:     }
```

### [9] role=service depth=5 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L134-L141 incomingBranch=L55 if (!users.isEmpty())
```java
 134:     @Override
 135:     public Map<Long, List<XhyMember>> getMemberInfoByUserIds(List<Long> userIds) {
 136:         List<XhyMember> memberInfos = memberUserMapper.getMemberInfoByUserIds(userIds);
 137:         List<XhyMember> memberList = memberQueryService.getByUserIds(userIds);
 138:         memberList.forEach(e -> e.setUserType(1));
 139:         memberInfos.addAll(memberList);
 140:         return memberInfos.stream().collect(Collectors.groupingBy(XhyMember::getUserId));
 141:     }
```

### [10] role=component depth=5 class=com.shy.db.service.support.MemberOfferQuerySupport sig=getByUserIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L40-L52 incomingBranch=L55 if (!users.isEmpty())
```java
  40:     /**
  41:      * 按用户批量查有效任职（offerStatus=1）：批量装配会员信息时一次查完，不在循环里逐个查
  42:      */
  43:     public List<XhyMemberOffer> getByUserIds(List<Long> userIds) {
  44:         if (userIds == null || userIds.isEmpty()) {
  45:             return Collections.emptyList();
  46:         }
  47:         ZPExample example = new ZPExample(XhyMemberOffer.class);
  48:         example.or().andIn("userId", userIds)
  49:                 .andEqualTo("offerStatus", 1)
  50:                 .andEqualTo("deleted", 0);
  51:         return memberOfferMapper.selectByExample(example);
  52:     }
```

### [11] role=component depth=5 class=com.shy.db.service.support.MemberOfferJobNameSupport sig=fillJobName(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46 incomingBranch=L55 if (!users.isEmpty())
```java
  32:     /**
  33:      * 批量补全任职的 jobName：总会取职务，分支取「分支名 + 职务」（与原 MemberOfferQueryService.fillJobName 口径一致）
  34:      */
  35:     public void fillJobName(List<XhyMemberOffer> memberOffers) {
  36:         if (memberOffers == null || memberOffers.isEmpty()) {
  37:             return;
  38:         }
  39:         List<Integer> jobIds = memberOffers.stream().map(XhyMemberOffer::getJobId).distinct().collect(Collectors.toList());
  40:         List<Integer> branchIds = memberOffers.stream().map(XhyMemberOffer::getBranchId).distinct().collect(Collectors.toList());
  41:         Map<Integer, String> branchMap = chamberBranchService.getByIds(branchIds);
  42:         Map<Integer, TKJob> jobMap = memberJobQueryService.getByIds(jobIds);
  43:         memberOffers.forEach(e ->
  44:                 e.setJobName(branchMap.getOrDefault(e.getBranchId(), "")
  45:                         + jobMap.getOrDefault(e.getJobId(), new TKJob()).getJobName()));
  46:     }
```

### [12] role=service depth=6 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByUserIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L134-L139 incomingBranch=L55 if (!users.isEmpty())
```java
 134:     @Override
 135:     public List<XhyMember> getByUserIds(List<Long> userIds) {
 136:         ZPExample example = new ZPExample(XhyMember.class);
 137:         example.and().andIn("userId", userIds).andEqualTo("deleted", 0);
 138:         return memberMapper.selectByExample(example);
 139:     }
```

### [13] role=service depth=6 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334 incomingBranch=L55 if (!users.isEmpty())
```java
 325:     @Override
 326:     public Map<Integer, String> getByIds(List<Integer> branchIds) {
 327:         if (branchIds == null || branchIds.isEmpty()) {
 328:             return new HashMap<>(0);
 329:         }
 330:         ZPExample example = new ZPExample(TkChamberBranch.class);
 331:         example.or().andIn("id", branchIds);
 332:         return chamberBranchMapper.selectByExample(example).stream()
 333:                 .collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchName));
 334:     }
```

### [14] role=service depth=6 class=com.shy.db.service.impl.MemberJobQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L24-L30 incomingBranch=L55 if (!users.isEmpty())
```java
  24:     @Override
  25:     public Map<Integer, TKJob> getByIds(List<Integer> jobIds) {
  26:         if (jobIds == null || jobIds.isEmpty()) {
  27:             return Collections.emptyMap();
  28:         }
  29:         return jobService.getByIds(jobIds);
  30:     }
```

### [15] role=service depth=7 class=com.shy.db.service.impl.JobServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849 incomingBranch=L55 if (!users.isEmpty())
```java
 840:     @Override
 841:     public Map<Integer, TKJob> getByIds(List<Integer> jobIds) {
 842:         if (jobIds.isEmpty()) {
 843:             return new HashMap<>(0);
 844:         }
 845: 
 846:         ZPExample example = new ZPExample(TKJob.class);
 847:         example.or().andIn("id", jobIds).andEqualTo("deleted", 0);
 848:         return jobMapper.selectByExample(example).stream().collect(Collectors.toMap(TKJob::getId, e -> e));
 849:     }
```
