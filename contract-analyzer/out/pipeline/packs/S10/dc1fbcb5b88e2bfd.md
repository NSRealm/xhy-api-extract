# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::dc1fbcb5b88e2bfd`
- routeId: `dc1fbcb5b88e2bfd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/stage/instance/stage/rollback`
- resolvedPath: `/admin/stage/instance/stage/rollback`
- controller: `AdminStageInstanceController`
- handlerSignature: `com.shy.admin.controller.AdminStageInstanceController#rollback(java.lang.Long,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminStageInstanceController.java`
- handlerSummary: 
- handlerDoc: 回退阶段（回到上一阶段，任务状态不重置；回退说明必填）。
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| instanceId | queryOrForm | java.lang.Long | True |  |  |
| remark | queryOrForm | java.lang.String | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（4 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L477`、`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L41`、`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L52`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L477`、`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L41`、`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L52`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_stage_instance, xhy_stage_instance_stage_snapshot
- tablesWritten: xhy_stage_instance, xhy_stage_instance_stage_snapshot, xhy_stage_log

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_stage_instance_stage_snapshot | operation=instanceStageMapper.updateByPrimaryKeySelective(current) | callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L486 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #2 | kind=write | sqlOp=DML | table=xhy_stage_instance_stage_snapshot | operation=instanceStageMapper.updateByPrimaryKeySelective(previous) | callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L491 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=write | sqlOp=DML | table=xhy_stage_instance | operation=instanceMapper.updateByPrimaryKeySelective(instance) | callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L496 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_stage_instance | operation=instanceMapper.selectByPrimaryKey(instanceId) | callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1430 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_stage_instance_stage_snapshot | operation=instanceStageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L154 | via=SelectByExampleMapper.selectByExample
- #6 | kind=write | sqlOp=DML | table=xhy_stage_log | operation=stageLogMapper.insertSelective(log) | callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1620 | via=InsertSelectiveMapper.insertSelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(currentIndex <= 0,"已在第一个阶段，无法回退") | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L477
- #2 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L40 if (CommonUtil.isBlank(s)) | snippet=new BizException(name + "不能为空") | ev=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L41
- #3 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L51 if (principal == null || principal.getShId() == null) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L52
- #4 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L88 if (!isHq(principal)) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L92
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(instanceId,"instanceId") | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1427
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | snippet=AssertUtils.notNull(shId,"shId") | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1428
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(instance == null || Boolean.TRUE.equals(instance.getDeleted()),"阶段流实例不存在") | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1431
- #8 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L127 if (!StageInstanceStateEnum.RUNNING.getKey().equals(state)) | snippet=new BizException("活动已归档，不可再提交表单或推进阶段") | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L128
- #9 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L37 if (request == null) | snippet=new BizException("系统异常，未获取到请求") | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38
- #10 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L44 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45
- #11 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L100 if (loginShId == null || !Objects.equals(loginShId,dataShId)) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L102
- #12 | type=com.shy.common.exception.NoAuthorityException | via=throw | code=426 | status=200 | branch=L61 if (principal == null || principal.getShId() == null) | snippet=new NoAuthorityException() | ev=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L62
- #13 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.StageInstanceServiceImpl | method=rollbackStage(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String) | evidence=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L467

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_stage_instance_stage_snapshot ← operation=instanceStageMapper.updateByPrimaryKeySelective(current) callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L486
- 表 xhy_stage_instance_stage_snapshot ← operation=instanceStageMapper.updateByPrimaryKeySelective(previous) callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L491
- 表 xhy_stage_instance ← operation=instanceMapper.updateByPrimaryKeySelective(instance) callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L496
- 表 xhy_stage_log ← operation=stageLogMapper.insertSelective(log) callSite=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1620

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminStageInstanceController sig=rollback(java.lang.Long,java.lang.String,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminStageInstanceController.java#L137-L146 incomingBranch=None
```java
 137:     /**
 138:      * 回退阶段（回到上一阶段，任务状态不重置；回退说明必填）。
 139:      */
 140:     @PostMapping("/stage/rollback")
 141:     public Object rollback(@RequestParam Long instanceId, @RequestParam String remark,
 142:                            @LoginInfo XhyPrincipal principal) {
 143:         stageInstanceService.rollbackStage(principal.getShId(), instanceId, remark, principal.getUserId(),
 144:                 principal.getUsername());
 145:         return ResponseUtil.ok();
 146:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.StageInstanceServiceImpl sig=rollbackStage(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L466-L502 incomingBranch=None
```java
 466:     @Override
 467:     @Transactional(rollbackFor = Exception.class)
 468:     public void rollbackStage(Integer shId, Long instanceId, String remark, Long userId, String userName) {
 469:         AssertUtils.notBlank(remark, "回退说明");
 470:         XhyPrincipal principal = permissionChecker.currentPrincipal();
 471:         permissionChecker.assertHq(principal);
 472:         XhyStageInstance instance = getInstance(shId, instanceId, principal);
 473:         permissionChecker.assertInstanceRunning(instance.getState());
 474: 
 475:         List<XhyStageInstanceStageSnapshot> stages = stageQuery.getInstanceStageSnapshots(shId, instanceId);
 476:         int currentIndex = indexOfStage(stages, instance.getCurrentStageId());
 477:         AssertUtils.error(currentIndex <= 0, "已在第一个阶段，无法回退");
 478: 
 479:         Date now = new Date();
 480:         XhyStageInstanceStageSnapshot current = stages.get(currentIndex);
 481:         // 当前阶段回到"未开始"并清掉进入时间：必须用 updateByPrimaryKeySelective 逐条更新，
 482:         // 因为 batchUpdateSelective 会跳过 null 列（组装的 set 子句忽略空值），置空 start_time 只有这条路径能落库
 483:         current.setStatus(StageStageStatusEnum.NOT_STARTED.getKey());
 484:         current.setStartTime(null);
 485:         current.setUpdateTime(now);
 486:         instanceStageMapper.updateByPrimaryKeySelective(current);
 487:         XhyStageInstanceStageSnapshot previous = stages.get(currentIndex - 1);
 488:         previous.setStatus(StageStageStatusEnum.RUNNING.getKey());
 489:         previous.setEndTime(null);
 490:         previous.setUpdateTime(now);
 491:         instanceStageMapper.updateByPrimaryKeySelective(previous);
 492: 
 493:         instance.setCurrentStageId(previous.getId());
 494:         instance.setCurrentSort(previous.getSort());
 495:         instance.setUpdateTime(now);
 496:         instanceMapper.updateByPrimaryKeySelective(instance);
 497: 
 498:         // 任务状态不重置：已确认/待确认的记录保持原样，重新进入上一阶段后可直接继续
 499:         insertLog(instance, previous.getId(), StageActionEnum.ROLLBACK_STAGE,
 500:                 String.format("回退阶段：%s → %s", current.getStageName(), previous.getStageName()),
 501:                 remark, userId, userName, now);
 502:     }
```

### [3] role=other depth=2 class=com.shy.common.util.AssertUtils sig=notBlank(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L39-L43 incomingBranch=None
```java
  39:     public static void notBlank(String s, String name) {
  40:         if (CommonUtil.isBlank(s)) {
  41:             throw new BizException(name + "不能为空");
  42:         }
  43:     }
```

### [4] role=component depth=2 class=com.shy.db.service.StagePermissionChecker sig=currentPrincipal() file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L46-L55 incomingBranch=None
```java
  46:     /**
  47:      * 取当前登录身份（管理端接口必有登录态，取不到直接抛登录/权限异常）。
  48:      */
  49:     public XhyPrincipal currentPrincipal() {
  50:         XhyPrincipal principal = tokenUtils.getPrincipal();
  51:         if (principal == null || principal.getShId() == null) {
  52:             throw new NoAuthorityException();
  53:         }
  54:         return principal;
  55:     }
```

### [5] role=component depth=2 class=com.shy.db.service.StagePermissionChecker sig=assertHq(com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L84-L94 incomingBranch=None
```java
  84:     /**
  85:      * 仅总会可执行的动作（初始化、配置、确认/退回、推进/特批/回退、完成）。
  86:      */
  87:     public void assertHq(XhyPrincipal principal) {
  88:         if (!isHq(principal)) {
  89:             log.warn("阶段任务引擎越权操作：仅总会可执行，shId={}, adminBranch={}",
  90:                     principal == null ? null : principal.getShId(),
  91:                     principal == null ? null : principal.getAdminBranch());
  92:             throw new NoAuthorityException();
  93:         }
  94:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.StageInstanceServiceImpl sig=getInstance(java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1426-L1434 incomingBranch=None
```java
1426:     private XhyStageInstance getInstance(Integer shId, Long instanceId, XhyPrincipal principal) {
1427:         AssertUtils.notNull(instanceId, "instanceId");
1428:         AssertUtils.notNull(shId, "shId");
1429:         permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
1430:         XhyStageInstance instance = instanceMapper.selectByPrimaryKey(instanceId);
1431:         AssertUtils.error(instance == null || Boolean.TRUE.equals(instance.getDeleted()), "阶段流实例不存在");
1432:         permissionChecker.assertSameShId(shId, instance.getShId());
1433:         return instance;
1434:     }
```

### [7] role=component depth=2 class=com.shy.db.service.StagePermissionChecker sig=assertInstanceRunning(java.lang.Integer) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L123-L130 incomingBranch=None
```java
 123:     /**
 124:      * 校验实例处于"进行中"，已完成（业务侧即已归档）一律拒绝后续操作。
 125:      */
 126:     public void assertInstanceRunning(Integer state) {
 127:         if (!StageInstanceStateEnum.RUNNING.getKey().equals(state)) {
 128:             throw new BizException("活动已归档，不可再提交表单或推进阶段");
 129:         }
 130:     }
```

### [8] role=component depth=2 class=com.shy.db.service.StageQuerySupport sig=getInstanceStageSnapshots(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L146-L155 incomingBranch=None
```java
 146:     /**
 147:      * 查某实例的阶段快照，按 sort 升序。
 148:      * 用途：实例详情阶段条、推进/回退/完成取当前与相邻阶段、操作流水的阶段名回填、同步比对的快照侧。
 149:      */
 150:     public List<XhyStageInstanceStageSnapshot> getInstanceStageSnapshots(Integer shId, Long instanceId) {
 151:         ZPExample example = new ZPExample(XhyStageInstanceStageSnapshot.class);
 152:         example.and().andEqualTo("shId", shId).andEqualTo("instanceId", instanceId).andEqualTo("deleted", false);
 153:         example.setOrderByClause(" sort asc, id asc ");
 154:         return instanceStageMapper.selectByExample(example);
 155:     }
```

### [9] role=service depth=2 class=com.shy.db.service.impl.StageInstanceServiceImpl sig=indexOfStage(java.util.List,java.lang.Long) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1473-L1480 incomingBranch=None
```java
1473:     private int indexOfStage(List<XhyStageInstanceStageSnapshot> stages, Long currentStageId) {
1474:         for (int i = 0; i < stages.size(); i++) {
1475:             if (Objects.equals(stages.get(i).getId(), currentStageId)) {
1476:                 return i;
1477:             }
1478:         }
1479:         return -1;
1480:     }
```

### [10] role=service depth=2 class=com.shy.db.service.impl.StageInstanceServiceImpl sig=insertLog(com.shy.db.entity.XhyStageInstance,java.lang.Long,com.shy.db.enums.StageActionEnum,java.lang.String,java.lang.String,java.lang.Long,java.lang.String,java.util.Date) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1602-L1621 incomingBranch=None
```java
1602:     /**
1603:      * 写操作留痕（与业务写同事务，保证"做了什么/谁做的/什么时候"可追溯）。
1604:      */
1605:     private void insertLog(XhyStageInstance instance, Long instanceStageId, StageActionEnum action, String content,
1606:                            String remark, Long userId, String userName, Date now) {
1607:         XhyStageLog log = new XhyStageLog();
1608:         log.setShId(instance.getShId());
1609:         log.setInstanceId(instance.getId());
1610:         log.setInstanceStageId(instanceStageId);
1611:         log.setAction(action.getKey());
1612:         log.setContent(content);
1613:         log.setRemark(remark);
1614:         log.setOperUserId(userId);
1615:         log.setOperUserName(userName);
1616:         log.setOperTime(now);
1617:         log.setDeleted(false);
1618:         log.setCreateTime(now);
1619:         log.setUpdateTime(now);
1620:         stageLogMapper.insertSelective(log);
1621:     }
```

### [11] role=component depth=3 class=com.shy.common.util.TokenUtils sig=getPrincipal() file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48 incomingBranch=None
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

### [12] role=component depth=3 class=com.shy.db.service.StagePermissionChecker sig=isHq(com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L77-L82 incomingBranch=None
```java
  77:     /**
  78:      * 是否总会身份。
  79:      */
  80:     public boolean isHq(XhyPrincipal principal) {
  81:         return principal != null && principal.getAdminBranch() == HQ_BRANCH_ID;
  82:     }
```

### [13] role=component depth=3 class=com.shy.db.service.StagePermissionChecker sig=assertSameShId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L96-L104 incomingBranch=None
```java
  96:     /**
  97:      * 校验数据归属协会与登录协会一致（所有按 id 取到的实例/定义/记录都要过这一关，防跨租户越权）。
  98:      */
  99:     public void assertSameShId(Integer loginShId, Integer dataShId) {
 100:         if (loginShId == null || !Objects.equals(loginShId, dataShId)) {
 101:             log.warn("阶段任务引擎越权访问：数据 shId={} 与登录 shId={} 不一致", dataShId, loginShId);
 102:             throw new NoAuthorityException();
 103:         }
 104:     }
```

### [14] role=component depth=3 class=com.shy.db.service.StagePermissionChecker sig=currentShId(com.shy.common.auth.entity.XhyPrincipal) file=xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L57-L65 incomingBranch=None
```java
  57:     /**
  58:      * 取当前登录身份所属协会 id（多租户口径的唯一来源，禁止用前端传入的 shId）。
  59:      */
  60:     public Integer currentShId(XhyPrincipal principal) {
  61:         if (principal == null || principal.getShId() == null) {
  62:             throw new NoAuthorityException();
  63:         }
  64:         return principal.getShId();
  65:     }
```

### [15] role=other depth=4 class=com.shy.common.util.RequestContextUtil sig=getRequest() file=xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27 incomingBranch=None
```java
  21:     public static HttpServletRequest getRequest() {
  22:         ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
  23:         if (requestAttributes != null) {
  24:             return requestAttributes.getRequest();
  25:         }
  26:         return null;
  27:     }
```

### [16] role=component depth=4 class=com.shy.common.util.TokenUtils sig=getTokenKey(javax.servlet.http.HttpServletRequest,boolean) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138 incomingBranch=None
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

### [17] role=component depth=5 class=com.shy.common.util.TokenUtils sig=resolveBearerToken(javax.servlet.http.HttpServletRequest) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122 incomingBranch=None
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
