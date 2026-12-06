# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a9de2f293ec2ece8`
- routeId: `a9de2f293ec2ece8`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/honesty/assessResults`
- resolvedPath: `/admin/honesty/assessResults`
- controller: `AdminHonestyController`
- handlerSignature: `com.shy.admin.controller.AdminHonestyController#assessResults(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminHonestyController.java`
- handlerSummary: 评审结果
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
| recordId | query | java.lang.Integer | True |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-honesty/src/main/java/com/shy/db/service/impl/HonestyAssessServiceImpl.java#L504`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-honesty/src/main/java/com/shy/db/service/impl/HonestyAssessServiceImpl.java#L504`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_member, xhy_user, zp_honesty_assess_record, zp_honesty_assess_result
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_honesty_assess_record | operation=assessRecordMapper.selectByPrimaryKeyWithTenant(recordId,shId) | callSite=xhy-biz/xhy-biz-honesty/src/main/java/com/shy/db/service/impl/HonestyAssessServiceImpl.java#L502 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=zp_honesty_assess_result | operation=resultMapper.select(result) | callSite=xhy-biz/xhy-biz-honesty/src/main/java/com/shy/db/service/impl/HonestyAssessServiceImpl.java#L136 | via=SelectMapper.select
- #3 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.getByMemberIds(memberIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L241 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1266-1274 | dynamicTags=foreach
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberMapper.getByMemberIds(memberIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L241 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1266-1274 | dynamicTags=foreach
- #5 | kind=read | sqlOp=SELECT | table=xhy_company | operation=memberMapper.getByMemberIds(memberIds) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L241 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1266-1274 | dynamicTags=foreach

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L503 if (record == null) | snippet=new ValidateException("评审记录不存在！") | ev=xhy-biz/xhy-biz-honesty/src/main/java/com/shy/db/service/impl/HonestyAssessServiceImpl.java#L504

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
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminHonestyController sig=assessResults(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminHonestyController.java#L50-L55 incomingBranch=None
```java
  50:     @GetMapping("assessResults")
  51:     @Operation(summary="评审结果")
  52:     public Object assessResults(@RequestParam Integer recordId, @RequestParam(defaultValue = "1") Integer page,
  53:                                 @RequestParam(defaultValue = "10") Integer size, @RequestShId Integer shId) {
  54:         return ResponseUtil.ok(honestyAssessService.getAssessResults(recordId, page, size, shId));
  55:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.HonestyAssessServiceImpl sig=getAssessResults(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-honesty/src/main/java/com/shy/db/service/impl/HonestyAssessServiceImpl.java#L92-L129 incomingBranch=None
```java
  92:     @Override
  93:     public Map<String, Object> getAssessResults(Integer recordId, Integer page, Integer size, Integer shId) {
  94:         ZpHonestyAssessRecord record = requireRecord(recordId, shId);
  95:         HashMap<String, Object> map = Maps.newHashMap();
  96:         map.put("assess", record);
  97: 
  98:         PageHelper.startPage(page, size);
  99:         List<ZpHonestyAssessResult> resultList = getResultsByRecordId(recordId, record.getShId());
 100: 
 101:         if (resultList == null || resultList.isEmpty()) {
 102:             return map;
 103:         }
 104: 
 105:         List<ZpHonestyAssessResultVo> voList = resultList.stream().map(e -> {
 106:             ZpHonestyAssessResultVo resultVo = new ZpHonestyAssessResultVo();
 107:             BeanUtils.copyProperties(e, resultVo);
 108:             resultVo.setScore(e.getScore() == null ? BigDecimal.ZERO : e.getScore().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN));
 109:             return resultVo;
 110:         }).collect(Collectors.toList());
 111: 
 112:         List<Long> memberIds = voList.stream().map(ZpHonestyAssessResultVo::getUserId).collect(Collectors.toList());
 113:         List<XhyMember> memberList = memberService.getByMemberIds(memberIds);
 114:         Map<Long, XhyMember> memberMap = memberList.stream().collect(Collectors.toMap(XhyMember::getId, e ->e));
 115:         List<Long> userIds = memberList.stream().map(XhyMember::getUserId).collect(Collectors.toList());
 116:         Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);
 117: 
 118:         for (ZpHonestyAssessResultVo assessResultVo : voList) {
 119:             XhyMember member = memberMap.get(assessResultVo.getUserId());
 120:             XhyUser user = userMap.getOrDefault(member.getUserId(),new XhyUser());
 121:             assessResultVo.setCompany(user.getCompanyName());
 122:             assessResultVo.setUsername(user.getUsername());
 123:             assessResultVo.setJobName(member.getJobName());
 124:         }
 125:         map.put("total", ((int) PageInfo.of(resultList).getTotal()));
 126:         map.put("list", voList);
 127: 
 128:         return map;
 129:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.HonestyAssessServiceImpl sig=requireRecord(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-honesty/src/main/java/com/shy/db/service/impl/HonestyAssessServiceImpl.java#L497-L507 incomingBranch=None
```java
 497:     /**
 498:      * 按 id + sh_id 取评审记录，统一拒绝跨租户访问。
 499:      */
 500:     private ZpHonestyAssessRecord requireRecord(Integer recordId, Integer shId) {
 501:         ZpHonestyAssessRecord record = recordId == null ? null
 502:                 : assessRecordMapper.selectByPrimaryKeyWithTenant(recordId, shId);
 503:         if (record == null) {
 504:             throw new ValidateException("评审记录不存在！");
 505:         }
 506:         return record;
 507:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.HonestyAssessServiceImpl sig=getResultsByRecordId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-honesty/src/main/java/com/shy/db/service/impl/HonestyAssessServiceImpl.java#L131-L137 incomingBranch=None
```java
 131:     private List<ZpHonestyAssessResult> getResultsByRecordId(Integer recordId, Integer shId) {
 132:         ZpHonestyAssessResult result = new ZpHonestyAssessResult();
 133:         result.setShId(shId);
 134:         result.setDeleted(false);
 135:         result.setRecordId(recordId);
 136:         return resultMapper.select(result);
 137:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.MemberServiceImpl sig=getByMemberIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L534-L537 incomingBranch=None
```java
 534:     @Override
 535:     public List<XhyMember> getByMemberIds(List<Long> memberIds) {
 536:         return memberQueryService.getByMemberIds(memberIds);
 537:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L144-L147 incomingBranch=None
```java
 144:     @Override
 145:     public Map<Long, XhyUser> getByIds(List<Long> userIds) {
 146:         return userQueryService.getByIds(userIds);
 147:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByMemberIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L236-L242 incomingBranch=None
```java
 236:     @Override
 237:     public List<XhyMember> getByMemberIds(List<Long> memberIds) {
 238:         if (memberIds == null || memberIds.isEmpty()) {
 239:             return new ArrayList<>();
 240:         }
 241:         return memberMapper.getByMemberIds(memberIds);
 242:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69 incomingBranch=None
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
