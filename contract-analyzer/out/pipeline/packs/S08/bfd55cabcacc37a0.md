# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bfd55cabcacc37a0`
- routeId: `bfd55cabcacc37a0`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/election/detail`
- resolvedPath: `/admin/election/detail`
- controller: `AdminElectionController`
- handlerSignature: `com.shy.admin.controller.AdminElectionController#detail(java.lang.Integer,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminElectionController.java`
- handlerSummary: 详情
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
| shId | context | java.lang.Integer | False |  | tenant.shId |
| id | query | java.lang.Long | True |  |  |
| recordId | query | java.lang.Long | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L293`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L298`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L293`、`xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L298`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_election, xhy_election_answer, xhy_election_options, xhy_election_subject, xhy_election_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_election | operation=electionMapper.selectByPrimaryKeyWithTenant(electionId,shId) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L183 | via=dao-method-heuristic
- #2 | kind=read | sqlOp=SELECT | table=xhy_election_options | operation=electionOptionsMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L216 | via=SelectByExampleMapper.selectByExample
- #3 | kind=read | sqlOp=SELECT | table=xhy_election_subject | operation=electionSubjectMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L228 | via=SelectByExampleMapper.selectByExample
- #4 | kind=read | sqlOp=SELECT | table=xhy_election_user | operation=electionUserMapper.findUsers(shId,electionId) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L232 | xmlEvidence=xhy-biz/xhy-biz-election/src/main/resources/com/shy/db/dao/XhyElectionUserMapper.xml#L23-30
- #5 | kind=read | sqlOp=SELECT | table=xhy_election_answer | operation=electionAnswerMapper.selectByExample(example) | branch=L304 if (recordId != null) | callSite=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L642 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(election == null,"选举不存在！") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L293
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(election == null,"选举不存在！") | ev=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L298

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
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminElectionController sig=detail(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminElectionController.java#L32-L36 incomingBranch=None
```java
  32:     @GetMapping("/detail")
  33:     @Operation(summary="详情")
  34:     public Object detail(@RequestShId Integer shId, @RequestParam Long id, Long recordId) {
  35:         return ResponseUtil.ok(electionService.getDetail(id, recordId, shId));
  36:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ElectionServiceImpl sig=getDetail(java.lang.Long,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L290-L295 incomingBranch=None
```java
 290:     @Override
 291:     public ElectionVo getDetail(Long electionId, Long recordId, Integer shId) {
 292:         XhyElection election = getElectionByIdAndShId(electionId, shId);
 293:         AssertUtils.error(election == null, "选举不存在！");
 294:         return buildDetail(election, recordId);
 295:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=getElectionByIdAndShId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L178-L189 incomingBranch=None
```java
 178:     @Override
 179:     public XhyElection getElectionByIdAndShId(Long electionId, Integer shId) {
 180:         if (electionId == null || shId == null) {
 181:             return null;
 182:         }
 183:         XhyElection election = electionMapper.selectByPrimaryKeyWithTenant(electionId, shId);
 184:         // 已逻辑删除的选举不再允许详情/复制/删除/审核等操作
 185:         if (election == null || Boolean.TRUE.equals(election.getDeleted())) {
 186:             return null;
 187:         }
 188:         return election;
 189:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ElectionServiceImpl sig=buildDetail(com.shy.db.entity.XhyElection,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L297-L319 incomingBranch=None
```java
 297:     private ElectionVo buildDetail(XhyElection election, Long recordId) {
 298:         AssertUtils.error(election == null, "选举不存在！");
 299:         Long electionId = election.getId();
 300:         List<XhyElectionOptions> options =  findOptions(election.getShId(), electionId);
 301:         List<XhyElectionSubject> subjects = findSubjects(election.getShId(), electionId);
 302:         List<XhyElectionUser> users = findUsers(election.getShId(), electionId);
 303: 
 304:         if(recordId != null){
 305:             //查询提交答案
 306:             List<XhyElectionAnswer> answers = findByRecordId(election.getShId(), electionId, recordId);
 307:             Map<Long, Long> answerMap = answers.stream().collect(Collectors.toMap(XhyElectionAnswer::getSubjectId, XhyElectionAnswer::getOptionId, (a,b) -> a));
 308:             if(CollUtil.isNotEmpty(answers)){
 309:                 subjects.forEach(e -> e.setAnswerId(answerMap.get(e.getId())));
 310:             }
 311:         }
 312: 
 313:         ElectionVo vo = new ElectionVo();
 314:         vo.setElection(election);
 315:         vo.setElectionOptions(options);
 316:         vo.setElectionSubjects(subjects);
 317:         vo.setUserIds(users.stream().map(XhyElectionUser::getUserId).collect(Collectors.toList()));
 318:         return vo;
 319:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ElectionServiceImpl sig=findOptions(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L212-L217 incomingBranch=None
```java
 212:     public List<XhyElectionOptions> findOptions(Integer shId, Long electionId){
 213:         ZPExample example = new ZPExample(XhyElectionOptions.class);
 214:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
 215:         example.setOrderByClause(" sort_order asc ");
 216:         return electionOptionsMapper.selectByExample(example);
 217:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ElectionServiceImpl sig=findSubjects(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L225-L229 incomingBranch=None
```java
 225:     public List<XhyElectionSubject> findSubjects(Integer shId, Long electionId){
 226:         ZPExample example = new ZPExample(XhyElectionSubject.class);
 227:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
 228:         return electionSubjectMapper.selectByExample(example);
 229:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.ElectionServiceImpl sig=findUsers(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L231-L233 incomingBranch=None
```java
 231:     public List<XhyElectionUser> findUsers(Integer shId, Long electionId){
 232:         return electionUserMapper.findUsers(shId, electionId);
 233:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ElectionServiceImpl sig=findByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-election/src/main/java/com/shy/db/service/impl/ElectionServiceImpl.java#L638-L643 incomingBranch=L304 if (recordId != null)
```java
 638:     public List<XhyElectionAnswer> findByRecordId(Integer shId, Long electionId, Long recordId){
 639:         ZPExample example = new ZPExample(XhyElectionAnswer.class);
 640:         example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
 641:                 .andEqualTo("recordId", recordId).andEqualTo("deleted", false);
 642:         return electionAnswerMapper.selectByExample(example);
 643:     }
```
