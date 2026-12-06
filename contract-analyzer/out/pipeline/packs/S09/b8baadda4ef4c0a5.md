# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::b8baadda4ef4c0a5`
- routeId: `b8baadda4ef4c0a5`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/user/sortByName`
- resolvedPath: `/admin/user/sortByName`
- controller: `AdminMemberController`
- handlerSignature: `com.shy.admin.controller.AdminMemberController#sortByName(java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java`
- handlerSummary: 根据会员姓名调整排序号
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
| jobId | queryOrForm | java.lang.Integer | True |  |  |
| branchId | queryOrForm | java.lang.Integer | False | 0 |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L154`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L154`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_user, zp_job
- tablesWritten: xhy_member

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L164 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L164 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387 | dynamicTags=foreach/if
- #3 | kind=write | sqlOp=DML | table=xhy_member | operation=memberMapper.batchUpdateSelective(sortUsers) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L173 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L233 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByPrimaryKey(jobId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectCountByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L311 | via=SelectCountByExampleMapper.selectCountByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L828 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L153 if (job.getRoleCode().equals(ROLE_CODE_MEMBER)) | snippet=new ValidateException("该职务不支持排序！") | ev=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L154

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_member ← operation=memberMapper.batchUpdateSelective(sortUsers) callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L173

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberController sig=sortByName(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L592-L598 incomingBranch=None
```java
 592:     @PostMapping("sortByName")
 593:     @Operation(summary = "根据会员姓名调整排序号")
 594:     public Object sortByName(@RequestShId Integer shId, @RequestParam Integer jobId,
 595:                              @RequestParam(defaultValue = "0") Integer branchId) {
 596:         memberService.sortByName(shId, jobId, branchId);
 597:         return ResponseUtil.ok();
 598:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.MemberServiceImpl sig=sortByName(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L202-L205 incomingBranch=None
```java
 202:     @Override
 203:     public void sortByName(Integer shId, Integer jobId, Integer branchId) {
 204:         memberSortService.sortByName(shId, jobId, branchId);
 205:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberSortServiceImpl sig=sortByName(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L150-L174 incomingBranch=None
```java
 150:     @Override
 151:     public void sortByName(Integer shId, Integer jobId, Integer branchId) {
 152:         TKJob job = memberJobQueryService.findById(jobId);
 153:         if (job.getRoleCode().equals(ROLE_CODE_MEMBER)) {
 154:             throw new ValidateException("该职务不支持排序！");
 155:         }
 156: 
 157:         List<XhyMember> members = memberQueryService.getByJobIds(shId, Collections.singletonList(jobId));
 158:         if (members.isEmpty()) {
 159:             return;
 160:         }
 161:         int forwardCount = getForwardCountByJobId(shId, jobId, branchId, false);
 162: 
 163:         List<Long> memberIds = members.stream().map(XhyMember::getId).collect(Collectors.toList());
 164:         Map<Long, String> usernameMap = memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null).stream()
 165:                 .collect(Collectors.toMap(XhyUser::getMemberId, XhyUser::getUsername, (a, b) -> a));
 166: 
 167:         List<XhyMember> sortUsers = members.stream()
 168:                 .sorted((a, b) -> compareByUsername(a, b, usernameMap))
 169:                 .collect(Collectors.toList());
 170:         for (int i = 0; i < sortUsers.size(); i++) {
 171:             sortUsers.get(i).setSortOrder(forwardCount + i + 1);
 172:         }
 173:         memberMapper.batchUpdateSelective(sortUsers);
 174:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.MemberJobQueryServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L19-L22 incomingBranch=None
```java
  19:     @Override
  20:     public TKJob findById(Integer jobId) {
  21:         return jobService.findById(jobId);
  22:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByJobIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L224-L234 incomingBranch=None
```java
 224:     @Override
 225:     public List<XhyMember> getByJobIds(Integer shId, List<Integer> jobIds) {
 226:         if (CollUtil.isEmpty(jobIds)) {
 227:             return Collections.emptyList();
 228:         }
 229:         ZPExample example = new ZPExample(XhyMember.class);
 230:         example.or().andEqualTo("shId", shId).andIn("jobId", jobIds)
 231:                 .andEqualTo("deleted", 0);
 232:         example.setOrderByClause("sort_order");
 233:         return memberMapper.selectByExample(example);
 234:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.MemberSortServiceImpl sig=getForwardCountByJobId(java.lang.Integer,java.lang.Integer,java.lang.Integer,boolean) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L296-L303 incomingBranch=None
```java
 296:     private int getForwardCountByJobId(Integer shId, Integer jobId, Integer branchId, boolean containSelf) {
 297:         TKJob job = memberJobQueryService.findById(jobId);
 298:         List<Integer> lessList = memberJobQueryService.getJobIdsByLessOrEqSort(shId, branchId, job.getSortOrder(), job.getType(), job.getBranchType());
 299:         if (!containSelf) {
 300:             lessList.removeIf(e -> e.equals(jobId));
 301:         }
 302:         return countByJobIds(shId, lessList);
 303:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberSortServiceImpl sig=compareByUsername(com.shy.db.entity.XhyMember,com.shy.db.entity.XhyMember,java.util.Map) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L275-L294 incomingBranch=None
```java
 275:     private int compareByUsername(XhyMember m1, XhyMember m2, Map<Long, String> usernameMap) {
 276:         if (m1 == null && m2 == null) {
 277:             return 0;
 278:         }
 279:         if (m1 == null) {
 280:             return -1;
 281:         }
 282:         if (m2 == null) {
 283:             return 1;
 284:         }
 285:         String name1 = usernameMap.get(m1.getId());
 286:         String name2 = usernameMap.get(m2.getId());
 287:         if (name1 == null) {
 288:             return -1;
 289:         }
 290:         if (name2 == null) {
 291:             return 1;
 292:         }
 293:         return Collator.getInstance(Locale.CHINA).compare(name1, name2);
 294:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.JobServiceImpl sig=findById(java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L273-L276 incomingBranch=None
```java
 273:     @Override
 274:     public TKJob findById(Integer jobId) {
 275:         return jobMapper.selectByPrimaryKey(jobId);
 276:     }
```

### [9] role=service depth=4 class=com.shy.db.service.impl.MemberJobQueryServiceImpl sig=getJobIdsByLessOrEqSort(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L40-L43 incomingBranch=None
```java
  40:     @Override
  41:     public List<Integer> getJobIdsByLessOrEqSort(Integer shId, Integer branchId, Integer sortOrder, Integer type, Integer branchType) {
  42:         return jobService.getJobIdsByLessOrEqSort(shId, branchId, sortOrder, type, branchType);
  43:     }
```

### [10] role=service depth=4 class=com.shy.db.service.impl.MemberSortServiceImpl sig=countByJobIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L305-L312 incomingBranch=None
```java
 305:     private int countByJobIds(Integer shId, List<Integer> jobIds) {
 306:         if (CollUtil.isEmpty(jobIds)) {
 307:             return 0;
 308:         }
 309:         ZPExample example = new ZPExample(XhyMember.class);
 310:         example.or().andEqualTo("shId", shId).andIn("jobId", jobIds).andEqualTo("deleted", 0);
 311:         return memberMapper.selectCountByExample(example);
 312:     }
```

### [11] role=service depth=5 class=com.shy.db.service.impl.JobServiceImpl sig=getJobIdsByLessOrEqSort(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L820-L829 incomingBranch=None
```java
 820:     @Override
 821:     public List<Integer> getJobIdsByLessOrEqSort(Integer shId, Integer branchId, Integer sortOrder, Integer type, Integer branchType) {
 822:         ZPExample example = new ZPExample(TKJob.class);
 823:         example.or().andEqualTo("shId", shId)
 824:                 .andEqualTo("branchId", branchId)
 825:                 .andEqualTo("branchType", branchType)
 826:                 .andEqualTo("deleted", 0).andEqualTo("forbidden", 0)
 827:                 .andEqualTo("type", type).andLessThanOrEqualTo("sortOrder", sortOrder);
 828:         return jobMapper.selectByExample(example).stream().map(TKJob::getId).collect(Collectors.toList());
 829:     }
```
