# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2d894c1fe6fbc6ec`
- routeId: `2d894c1fe6fbc6ec`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/process/getMyCc`
- resolvedPath: `/admin/process/getMyCc`
- controller: `AdminProcessController`
- handlerSignature: `com.shy.admin.controller.AdminProcessController#getMyCc(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java`
- handlerSummary: 抄送给我的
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
| page | query | java.lang.Integer | False | 1 |  |
| limit | query | java.lang.Integer | False | 10 |  |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| userId | context | java.lang.Long | False |  | auth.user |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L419`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L430`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L419`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L430`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_member_offer, xhy_member_user, xhy_oa_apply, xhy_oa_template, xhy_point_apply, xhy_process, xhy_process_cc, xhy_process_log, xhy_process_node, zp_chamber_branch, zp_job
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.findMemberCcCandidates(shId,userId) | branch=L266 if (CommonUtil.isNotBlank(applySubject)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L269 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L305-315
- #2 | kind=read | sqlOp=SELECT | table=xhy_process_cc | operation=processMapper.findMemberCcCandidates(shId,userId) | branch=L266 if (CommonUtil.isNotBlank(applySubject)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L269 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L305-315
- #3 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.getMyCc(shId,userId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L275 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessMapper.xml#L229-245 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #5 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #6 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findNodeLogs(shId,processIds) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #7 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.selectByExample(example) | branch=L331 if (CollUtil.isNotEmpty(processList)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L522 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_oa_apply | operation=applyMapper.selectByExample(example) | branch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L436 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_oa_template | operation=templateMapper.selectByExample(example) | branch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType())) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L518 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_point_apply | operation=pointApplyMapper.selectByExample(example) | branch=L360 if (provider != null) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L777 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #14 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #15 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #16 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #17 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
- #1 | client=com.shy.common.client.DeclareClient | method=getApplySubject(java.lang.Integer,java.util.List) | targetApp=xhy-declare | path=/admin/declaration/server/getApplySubject | branch=L360 if (provider != null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L402 if (candidates.size() > MAX_VISIBLE_CANDIDATES) | snippet=new ValidateException(MSG_VISIBLE_TOO_LARGE) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L404
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L266 if (CommonUtil.isNotBlank(applySubject)) | snippet=new ValidateException(MSG_SEARCH_UNAVAILABLE) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L419
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L429 if (hits.size() > MAX_TITLE_HITS) | snippet=new ValidateException(MSG_HITS_TOO_MANY) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L430

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=39 | reason=LLM 源码切片仅保留前 24/39 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- DeclareClient.getApplySubject path=/admin/declaration/server/getApplySubject app=xhy-declare callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L38 branch=L360 if (provider != null)

### C. 条件锚点（重要）
- 本接口共 13 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminProcessController sig=getMyCc(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/admin/controller/AdminProcessController.java#L99-L106 incomingBranch=None
```java
  99:     @GetMapping("/getMyCc")
 100:     @Operation(summary = "抄送给我的")
 101:     public Object getMyCc(@RequestParam(defaultValue = "1") Integer page,
 102:                           @RequestParam(defaultValue = "10") Integer limit,
 103:                           @RequestShId Integer shId,
 104:                           @RequestUser Long userId) {
 105:         return ResponseUtil.ok(processService.getMyCc(shId, userId, page, limit));
 106:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProcessServiceImpl sig=getMyCc(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L330-L333 incomingBranch=None
```java
 330:     @Override
 331:     public Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit) {
 332:         return processTodoService.getMyCc(shId, userId, page, limit);
 333:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=getMyCc(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L258-L261 incomingBranch=None
```java
 258:     @Override
 259:     public Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit) {
 260:         return getMyCc(shId, userId, page, limit, null);
 261:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=getMyCc(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L263-L282 incomingBranch=None
```java
 263:     @Override
 264:     public Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit, String applySubject) {
 265:         List<Long> processIds = null;
 266:         if (CommonUtil.isNotBlank(applySubject)) {
 267:             // 会员端跨类型搜索：先取抄送可见候选，再按显示标题过滤
 268:             processIds = filterMemberCandidates(shId, applySubject,
 269:                     processMapper.findMemberCcCandidates(shId, userId));
 270:             if (processIds.isEmpty()) {
 271:                 return emptyListResult();
 272:             }
 273:         }
 274:         PageHelper.startPage(page, limit);
 275:         List<ProcessToDoVo> processList = processMapper.getMyCc(shId, userId, processIds);
 276:         setInfo(shId, processList);
 277: 
 278:         Map<String, Object> map = Maps.newHashMap();
 279:         map.put("list", processList);
 280:         map.put("count", ((int) PageInfo.of(processList).getTotal()));
 281:         return map;
 282:     }
```

### [5] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=filterMemberCandidates(java.lang.Integer,java.lang.String,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L389-L435 incomingBranch=L266 if (CommonUtil.isNotBlank(applySubject))
```java
 389:     /**
 390:      * 会员端搜索：把「当前 Tab 可见候选」按列表显示标题过滤成 processId 集合。
 391:      *
 392:      * <p>标题与列表同源：OA 走 {@code getTodoListMeta}（取 apply_reason），其他类型走
 393:      * {@link ProcessMetadataProvider#getApplySubject}，不另写一套组成字段 SQL。
 394:      * 命中为空返回空集合（调用方直接回空列表，不进列表 Mapper、不起 PageHelper）；</p>
 395:      */
 396:     private List<Long> filterMemberCandidates(Integer shId, String applySubject, List<ProcessToDoVo> candidates) {
 397:         long start = System.currentTimeMillis();
 398:         String keyword = normalizeKeyword(applySubject);
 399:         if (StringUtils.isEmpty(keyword) || CollUtil.isEmpty(candidates)) {
 400:             return Collections.emptyList();
 401:         }
 402:         if (candidates.size() > MAX_VISIBLE_CANDIDATES) {
 403:             // 不能用前 2000 条继续搜：截断后的结果会被误当成完整结果
 404:             throw new ValidateException(MSG_VISIBLE_TOO_LARGE);
 405:         }
 406:         Map<Integer, List<Long>> subjectIdsByType = candidates.stream()
 407:                 .filter(item -> item.getProcessType() != null && item.getSubjectId() != null)
 408:                 .collect(Collectors.groupingBy(ProcessToDoVo::getProcessType,
 409:                         Collectors.mapping(ProcessToDoVo::getSubjectId, Collectors.toList())));
 410:         Map<Long, String> titleMap = new HashMap<>();
 411:         for (Map.Entry<Integer, List<Long>> entry : subjectIdsByType.entrySet()) {
 412:             List<Long> subjectIds = entry.getValue().stream().distinct().collect(Collectors.toList());
 413:             try {
 414:                 titleMap.putAll(loadDisplaySubjectMap(shId, entry.getKey(), subjectIds));
 415:             } catch (Exception e) {
 416:                 // 某一类型取不到标题就整次失败，禁止返回残缺结果
 417:                 logger.error("会员端搜索取显示标题失败，shId={}, processType={}, size={}",
 418:                         shId, entry.getKey(), subjectIds.size(), e);
 419:                 throw new ValidateException(MSG_SEARCH_UNAVAILABLE);
 420:             }
 421:         }
 422:         Set<Long> hits = new LinkedHashSet<>();
 423:         for (ProcessToDoVo candidate : candidates) {
 424:             String title = titleMap.get(candidate.getSubjectId());
 425:             if (StringUtils.isNotBlank(title) && title.contains(keyword)) {
 426:                 hits.add(candidate.getId());
 427:             }
 428:         }
 429:         if (hits.size() > MAX_TITLE_HITS) {
 430:             throw new ValidateException(MSG_HITS_TOO_MANY);
 431:         }
 432:         logger.info("会员端列表搜索（显示标题过滤）：shId={}, 候选={}, 类型数={}, 命中={}, 耗时={}ms",
 433:                 shId, candidates.size(), subjectIdsByType.size(), hits.size(), System.currentTimeMillis() - start);
 434:         return new ArrayList<>(hits);
 435:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=emptyListResult() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L475-L480 incomingBranch=L270 if (processIds.isEmpty())
```java
 475:     private Map<String, Object> emptyListResult() {
 476:         Map<String, Object> map = Maps.newHashMap();
 477:         map.put("list", new ArrayList<>());
 478:         map.put("count", 0);
 479:         return map;
 480:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=setInfo(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L325-L385 incomingBranch=None
```java
 325:     private void setInfo(Integer shId, List<ProcessToDoVo> processList) {
 326:         List<Long> processIds = processList.stream().map(ProcessToDoVo::getId).collect(Collectors.toList());
 327:         final Map<Long, ProcessUserBo> processUserBoMap = CollUtil.isNotEmpty(processIds)
 328:                 ? processOperateUserService.getCurOperateUserInfo(shId, processIds)
 329:                 : new HashMap<>();
 330:         Map<Long, XhyProcessLog> processLogMap = new HashMap<>();
 331:         if (CollUtil.isNotEmpty(processList)) {
 332:             List<XhyProcessLog> processLogs = processLogService.listLatestLogsByProcessIds(shId, processIds);
 333:             processLogMap = processLogs.stream().collect(Collectors.toMap(XhyProcessLog::getProcessId, e -> e, (a, b) -> a));
 334:         }
 335: 
 336:         List<Long> userIds = processList.stream().map(ProcessToDoVo::getApplyUser).filter(Objects::nonNull).collect(Collectors.toList());
 337:         Map<Long, UserBo> userMap = CommonUtil.collectionIsNotNull(userIds)
 338:                 ? memberUserSpi.getByIds(userIds) : new HashMap<>();
 339:         Map<Long, String> subjectTitleMap = new HashMap<>();
 340:         Map<Long, String> oaTemplateTitleMap = new HashMap<>();
 341:         Map<Integer, List<ProcessToDoVo>> typeMap = processList.stream()
 342:                 .filter(item -> item.getProcessType() != null)
 343:                 .collect(Collectors.groupingBy(ProcessToDoVo::getProcessType));
 344:         for (Integer processType : typeMap.keySet()) {
 345:             List<Long> subjectIds = typeMap.get(processType).stream()
 346:                     .map(ProcessToDoVo::getSubjectId)
 347:                     .filter(Objects::nonNull)
 348:                     .distinct()
 349:                     .collect(Collectors.toList());
 350:             if (subjectIds.isEmpty()) {
 351:                 continue;
 352:             }
 353:             if (Objects.equals(processType, ProcessTypeEnum.OA_APPLY.getType())) {
 354:                 OaTodoListMeta oaMeta = oaApplyService.getTodoListMeta(shId, subjectIds);
 355:                 subjectTitleMap.putAll(oaMeta.getApplySubjectMap());
 356:                 oaTemplateTitleMap.putAll(oaMeta.getTemplateTitleMap());
 357:                 continue;
 358:             }
 359:             ProcessMetadataProvider provider = metadataRegistry.get(processType);
 360:             if (provider != null) {
 361:                 Map<Long, String> subjectMap = provider.getApplySubject(shId, subjectIds);
 362:                 if (subjectMap != null && !subjectMap.isEmpty()) {
 363:                     subjectTitleMap.putAll(subjectMap);
 364:                 }
 365:             }
 366:         }
 367: 
 368:         for (ProcessToDoVo process : processList) {
 369:             UserBo user = userMap.getOrDefault(process.getApplyUser(), new UserBo());
 370:             process.setApplyUserName(user.getUsername());
 371:             process.setApplyUserCompany(user.getCompanyName());
 372:             process.setApplyUserMobile(user.getMobile());
 373:             process.setApplyUserJobName(user.getJobName());
 374:             process.setApplySubject(subjectTitleMap.getOrDefault(process.getSubjectId(), ""));
 375:             if (Objects.equals(process.getProcessType(), ProcessTypeEnum.OA_APPLY.getType())) {
 376:                 process.setProcessTemplateName(oaTemplateTitleMap.get(process.getSubjectId()));
 377:             }
 378:             XhyProcessLog processLog = processLogMap.get(process.getId());
 379:             if (processLog != null && (processLog.getOperateStatus() == -1 || processLog.getOperateStatus() == -2)) {
 380:                 process.setRejectRemark(processLog.getRemark());
 381:             }
 382:         }
 383: 
 384:         processList.forEach(process -> process.setProcessUserBo(processUserBoMap.get(process.getId())));
 385:     }
```

### [8] role=service depth=5 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=normalizeKeyword(java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L463-L473 incomingBranch=L266 if (CommonUtil.isNotBlank(applySubject))
```java
 463:     /** 关键词归一：去首尾空白，超长截断（小程序 maxlength 已是 50，后端兜底）。 */
 464:     private String normalizeKeyword(String applySubject) {
 465:         if (applySubject == null) {
 466:             return null;
 467:         }
 468:         String keyword = applySubject.trim();
 469:         if (keyword.length() > MAX_KEYWORD_LENGTH) {
 470:             keyword = keyword.substring(0, MAX_KEYWORD_LENGTH);
 471:         }
 472:         return keyword;
 473:     }
```

### [9] role=service depth=5 class=com.shy.db.service.impl.ProcessTodoServiceImpl sig=loadDisplaySubjectMap(java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTodoServiceImpl.java#L437-L461 incomingBranch=L266 if (CommonUtil.isNotBlank(applySubject))
```java
 437:     /**
 438:      * 按流程类型批量取列表显示标题（与 setInfo 同一来源），跨服务类型用小批大小避免 URL 过长。
 439:      */
 440:     private Map<Long, String> loadDisplaySubjectMap(Integer shId, Integer processType, List<Long> subjectIds) {
 441:         if (CollUtil.isEmpty(subjectIds)) {
 442:             return Collections.emptyMap();
 443:         }
 444:         if (Objects.equals(processType, ProcessTypeEnum.OA_APPLY.getType())) {
 445:             OaTodoListMeta meta = oaApplyService.getTodoListMeta(shId, subjectIds);
 446:             if (meta == null || meta.getApplySubjectMap() == null) {
 447:                 return Collections.emptyMap();
 448:             }
 449:             return meta.getApplySubjectMap();
 450:         }
 451:         ProcessMetadataProvider provider = metadataRegistry.get(processType);
 452:         if (provider == null) {
 453:             return Collections.emptyMap();
 454:         }
 455:         if (Objects.equals(processType, ProcessTypeEnum.ARTICLE_AUDIT.getType())
 456:                 || Objects.equals(processType, ProcessTypeEnum.PROJECT_APPLY.getType())) {
 457:             return BatchExecutor.batchMap(logger, subjectIds, CROSS_SERVICE_BATCH_SIZE,
 458:                     ids -> provider.getApplySubject(shId, ids));
 459:         }
 460:         return BatchExecutor.batchMap(subjectIds, ids -> provider.getApplySubject(shId, ids));
 461:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.ProcessOperateUserServiceImpl sig=getCurOperateUserInfo(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L104-L193 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=service depth=5 class=com.shy.db.service.impl.ProcessLogServiceImpl sig=listLatestLogsByProcessIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L516-L523 incomingBranch=L331 if (CollUtil.isNotEmpty(processList))
```java
 516:     @Override
 517:     public List<XhyProcessLog> listLatestLogsByProcessIds(Integer shId, List<Long> processIds) {
 518:         ZPExample example = new ZPExample(XhyProcessLog.class);
 519:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
 520:                 .andIn("processId", processIds);
 521:         example.orderBy("createTime").desc();
 522:         return processLogMapper.selectByExample(example);
 523:     }
```

### [12] role=service depth=5 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64 incomingBranch=None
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

### [13] role=service depth=5 class=com.shy.db.service.impl.OaApplyServiceImpl sig=getTodoListMeta(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L382-L419 incomingBranch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=component depth=5 class=com.shy.db.process.pipeline.meta.ProcessMetadataRegistry sig=get(int) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/meta/ProcessMetadataRegistry.java#L50-L52 incomingBranch=None
```java
  50:     public ProcessMetadataProvider get(int processType) {
  51:         return map.get(processType);
  52:     }
```

### [15] role=component depth=5 class=com.shy.db.process.metadata.PointApplyMetadataProvider sig=getApplySubject(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L34-L37 incomingBranch=L360 if (provider != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=component depth=5 class=com.shy.db.process.metadata.ProjectDeclareMetadataProvider sig=getApplySubject(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L36-L39 incomingBranch=L360 if (provider != null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=component depth=6 class=com.shy.db.service.support.ProcessInstanceSupport sig=findByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L96-L104 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=6 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findNodesByTemplateIdsAndNodeType(java.lang.Integer,java.util.List,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1421-L1430 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=6 class=com.shy.db.service.impl.ProcessOperateUserServiceImpl sig=buildOperateUserContext(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L208-L223 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=6 class=com.shy.db.process.operator.OperateUserResolverRegistry sig=resolveBatch(java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L78-L111 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=6 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=transNode(com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1411 incomingBranch=L153 if (curNode.getPassId() != null && curNode.getPassId() > 0 && curNodeMap.containsKey(curNode.getPassId()...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=6 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdsWithMemberInfo(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L52-L59 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=6 class=com.shy.db.service.impl.OaApplyServiceImpl sig=getByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L429-L437 incomingBranch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.OaApplyServiceImpl sig=getTemplateByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L509-L519 incomingBranch=L353 if (Objects.equals(processType,ProcessTypeEnum.OA_APPLY.getType()))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
