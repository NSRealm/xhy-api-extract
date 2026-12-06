# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::bec1ddecc3b7a424`
- routeId: `bec1ddecc3b7a424`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/user/exportAttendsBySearch`
- resolvedPath: `/admin/user/exportAttendsBySearch`
- controller: `AdminMemberController`
- handlerSignature: `com.shy.admin.controller.AdminMemberController#exportAttendsBySearch(com.shy.db.bo.UserAttendExportSearchBo,com.shy.common.auth.entity.XhyPrincipal,javax.servlet.http.HttpServletRequest)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java`
- handlerSummary: 按会员列表筛选条件导出会员动态（跨页，异步任务）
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
| params | body | com.shy.db.bo.UserAttendExportSearchBo | True |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |
| request | framework | javax.servlet.http.HttpServletRequest | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（12 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L628`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L631`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L633`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L628`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L631`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L633`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_admin, xhy_export_task, xhy_user
- tablesWritten: xhy_export_task

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_export_task | operation=taskMapper.selectCountByExample(example) | branch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L122 | via=SelectCountByExampleMapper.selectCountByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_export_task | operation=taskMapper.selectCountByExample(example) | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L144 | via=SelectCountByExampleMapper.selectCountByExample
- #3 | kind=write | sqlOp=DML | table=xhy_export_task | operation=taskMapper.insertSelective(task) | branch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L218 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_export_task | operation=taskMapper.selectCountByExample(example) | branch=L154 else !(limit == null) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L206 | via=SelectCountByExampleMapper.selectCountByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_export_task | operation=taskMapper.selectCountByExample(example) | branch=L154 else !(limit == null) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L191 | via=SelectCountByExampleMapper.selectCountByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_admin | operation=adminMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(startTime == null || endTime == null,"请选择开始时间和结束时间") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L628
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(endDay.before(startDay),"结束时间不能早于开始时间") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L631
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(endDay.after(limit),"时间间隔不能超过一年") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L633
- #4 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L58 if (authentication == null) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L59
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | branch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | snippet=AssertUtils.notNull(userId,"全量导出操作人") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L113
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | snippet=AssertUtils.error(!lock.tryLock(),"全量导出任务正在提交，请稍后再试") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L116
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | snippet=AssertUtils.error(taskMapper.selectCountByExample(example) > 0,"您已有一条未完成的全量导出任务，请等待任务结束后再试") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L122
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.notNull | code=447 | status=200 | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | snippet=AssertUtils.notNull(userId,"导出操作人") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L136
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | snippet=AssertUtils.error(!redisUtil.tryLock(lockKey,5000),"会员信息表导出正在提交，请稍后再试") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L138
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | snippet=AssertUtils.error(taskMapper.selectCountByExample(example) > 0,"您已有一条会员信息表批量导出任务未完成，请等待处理结束后再提交") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L144
- #11 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(limit == null) | snippet=AssertUtils.error(!redisUtil.tryLock(lockKey,5000),"您有导出任务正在处理中，请耐心等待") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L159
- #12 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(limit == null) | snippet=AssertUtils.error(hasSameUnfinishedTask(userId,shId,taskType,reqParams),"相同导出任务正在处理中，请耐心等待") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L162
- #13 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L154 else !(limit == null) | snippet=AssertUtils.error(countUnfinished(userId) >= limit,"您有导出任务正在处理中，请耐心等待") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L164
- #14 | type=com.shy.common.exception.AuthorityExpiredException | via=throw | status=200 | branch=L134 if (mustExist && StringUtils.isBlank(token)) | snippet=new AuthorityExpiredException() | ev=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135
- #15 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=getLock | snippet=redisUtil.getLock("ALL_DATA_BACKUP_SUBMIT:" + userId) | branch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | evidence=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L115
- ev#2 owner=com.shy.common.util.RedisUtil | method=tryLock | snippet=redisUtil.tryLock(lockKey,5000) | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | evidence=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L138
- ev#3 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(lockKey) | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | evidence=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L148
- ev#4 owner=com.shy.common.util.RedisUtil | method=tryLock | snippet=redisUtil.tryLock(lockKey,5000) | branch=L154 else !(limit == null) | evidence=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L159
- ev#5 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(lockKey) | branch=L154 else !(limit == null) | evidence=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L167
- ev#6 owner=org.redisson.api.RedissonClient | method=getLock | snippet=redissonClient.getLock(key) | branch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L651
- ev#7 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#11 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#12 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#13 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_export_task ← operation=taskMapper.insertSelective(task) callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L218；branch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType))

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 5 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberController sig=exportAttendsBySearch(com.shy.db.bo.UserAttendExportSearchBo,com.shy.common.auth.entity.XhyPrincipal,javax.servlet.http.HttpServletRequest) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L202-L215 incomingBranch=None
```java
 202:     @PostMapping("exportAttendsBySearch")
 203:     @Operation(summary = "按会员列表筛选条件导出会员动态（跨页，异步任务）")
 204:     public Object exportAttendsBySearch(@RequestBody @Validated UserAttendExportSearchBo params,
 205:                                         @LoginInfo XhyPrincipal principal, HttpServletRequest request) {
 206:         params.setCurrentAdminBranch(principal.getAdminBranch());
 207:         params.setCurrentAdminLevel(principal.getIsAdmin());
 208:         userAttendService.validateAttendExportTime(params.getAttendStartTime(), params.getAttendEndTime());
 209:         if (StringUtils.isBlank(params.getExportTitle())) {
 210:             params.setExportTitle("会员动态");
 211:         }
 212:         exportTaskService.addTask(params.getShId(), JsonUtils.objectToJson(params), params.getExportTitle(),
 213:                 TaskTypeEnum.MEMBER_ATTEND_EXPORT, request);
 214:         return ResponseUtil.ok();
 215:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserAttendServiceImpl sig=validateAttendExportTime(java.util.Date,java.util.Date) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L626-L634 incomingBranch=None
```java
 626:     @Override
 627:     public void validateAttendExportTime(Date startTime, Date endTime) {
 628:         AssertUtils.error(startTime == null || endTime == null, "请选择开始时间和结束时间");
 629:         Date startDay = DateUtil.beginOfDay(startTime);
 630:         Date endDay = DateUtil.beginOfDay(endTime);
 631:         AssertUtils.error(endDay.before(startDay), "结束时间不能早于开始时间");
 632:         Date limit = DateUtil.offset(startDay, DateField.YEAR, 1);
 633:         AssertUtils.error(endDay.after(limit), "时间间隔不能超过一年");
 634:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.ExportTaskServiceImp sig=addTask(java.lang.Integer,java.lang.String,java.lang.String,com.shy.common.export.TaskTypeEnum,javax.servlet.http.HttpServletRequest) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L104-L108 incomingBranch=None
```java
 104:     @Override
 105:     public void addTask(Integer shId, String reqParams, String exportTitle, TaskTypeEnum taskTypeEnum, HttpServletRequest request) {
 106:         XhyPrincipal principal = tokenUtils.getPrincipal(request);
 107:         addTask(shId, reqParams, exportTitle, taskTypeEnum.getType(), principal.getUserId());
 108:     }
```

### [4] role=component depth=2 class=com.shy.common.util.TokenUtils sig=getPrincipal(javax.servlet.http.HttpServletRequest) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L54-L62 incomingBranch=None
```java
  54:     public XhyPrincipal getPrincipal(HttpServletRequest request) {
  55:         String tokenKey = getTokenKey(request, true);
  56:         //redis获取认证信息
  57:         Authentication authentication = redisTokenStore.readAuthentication(tokenKey);
  58:         if (authentication == null) {
  59:             throw new AuthorityExpiredException();
  60:         }
  61:         return ((XhyPrincipal) authentication.getPrincipal());
  62:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.ExportTaskServiceImp sig=addTask(java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L110-L177 incomingBranch=None
```java
 110:     @Override
 111:     public void addTask(Integer shId, String reqParams, String exportTitle, String taskType, Long userId) {
 112:         if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) {
 113:             AssertUtils.notNull(userId, "全量导出操作人");
 114:             // 全量导出按账号共用一个名额，不随协会或筛选条件变化。
 115:             RLock lock = redisUtil.getLock("ALL_DATA_BACKUP_SUBMIT:" + userId);
 116:             AssertUtils.error(!lock.tryLock(), "全量导出任务正在提交，请稍后再试");
 117:             try {
 118:                 ZPExample example = new ZPExample(XhyExportTask.class);
 119:                 example.and().andEqualTo("userId", userId).andEqualTo("type", taskType).andEqualTo("deleted", false)
 120:                         .andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.WAIT_DEAL.getStatus(),
 121:                                 ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus(), ExportTaskStatusEnum.DEALING.getStatus()));
 122:                 AssertUtils.error(taskMapper.selectCountByExample(example) > 0,
 123:                         "您已有一条未完成的全量导出任务，请等待任务结束后再试");
 124:                 insertTask(shId, reqParams, exportTitle, taskType, userId);
 125:             } finally {
 126:                 lock.unlock();
 127:             }
 128:             // 全量导出由定时任务领取，入库即完成提交。
 129:             return;
 130:         }
 131: 
 132:         // 会员信息表批量导出：定时调度类任务不占白天的账号名额（见 countUnfinished），
 133:         // 但必须自己限一条未完成——夜间任务一次只跑一条，排十条要跑好几天，用户会以为丢了。
 134:         // 「统计 + 插入」要串行：否则连点并发会各自通过校验，夜里跑两遍同样的 2000 人任务。
 135:         if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) {
 136:             AssertUtils.notNull(userId, "导出操作人");
 137:             String lockKey = "MEMBER_PROFILE_BATCH_SUBMIT:" + userId;
 138:             AssertUtils.error(!redisUtil.tryLock(lockKey, 5000), "会员信息表导出正在提交，请稍后再试");
 139:             try {
 140:                 ZPExample example = new ZPExample(XhyExportTask.class);
 141:                 example.and().andEqualTo("userId", userId).andEqualTo("type", taskType).andEqualTo("deleted", false)
 142:                         .andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.WAIT_DEAL.getStatus(),
 143:                                 ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus(), ExportTaskStatusEnum.DEALING.getStatus()));
 144:                 AssertUtils.error(taskMapper.selectCountByExample(example) > 0,
 145:                         "您已有一条会员信息表批量导出任务未完成，请等待处理结束后再提交");
 146:                 insertTask(shId, reqParams, exportTitle, taskType, userId);
 147:             } finally {
 148:                 redisUtil.del(lockKey);
 149:             }
 150:             // 定时任务领取，入库即完成提交
 151:             return;
 152:         }
 153:         Integer limit = userId == null ? null : exportTaskLimitSpi.getLimitByUserId(userId);
 154:         if (limit == null) {
 155:             insertTask(shId, reqParams, exportTitle, taskType, userId);
 156:         } else {
 157:             // 加锁让「统计未完成数 + 插入」串行，避免连点并发时都通过校验
 158:             String lockKey = "EXPORT_TASK_SUBMIT:" + userId;
 159:             AssertUtils.error(!redisUtil.tryLock(lockKey, 5000), "您有导出任务正在处理中，请耐心等待");
 160:             try {
 161:                 // 相同业务、类型和筛选参数的附件只保留一条未完成任务；不同参数仍按个人总上限处理
 162:                 AssertUtils.error(hasSameUnfinishedTask(userId, shId, taskType, reqParams),
 163:                         "相同导出任务正在处理中，请耐心等待");
 164:                 AssertUtils.error(countUnfinished(userId) >= limit, "您有导出任务正在处理中，请耐心等待");
 165:                 insertTask(shId, reqParams, exportTitle, taskType, userId);
 166:             } finally {
 167:                 redisUtil.del(lockKey);
 168:             }
 169:         }
 170: 
 171:         // 定时调度类任务（全量备份、会员信息表批量导出）入库即结束，等夜间定时任务来领取；
 172:         // 只有即时类任务才触发处理器，否则白天会和大批量任务抢只有 2 个核的导出线程
 173:         TaskTypeEnum scheduledType = TaskTypeEnum.getByType(taskType);
 174:         if (scheduledType == null || !TaskTypeEnum.isScheduled(scheduledType)) {
 175:             taskHandler.beginDealTask();
 176:         }
 177:     }
```

### [6] role=component depth=3 class=com.shy.common.util.TokenUtils sig=getTokenKey(javax.servlet.http.HttpServletRequest,boolean) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138 incomingBranch=None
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

### [7] role=other depth=3 class=com.shy.common.util.RedisUtil sig=getLock(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L645-L652 incomingBranch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType))
```java
 645:     /**
 646:      * 获取redis分布式锁
 647:      * @param key
 648:      * @return RLock
 649:      */
 650:     public RLock getLock(String key) {
 651:         return redissonClient.getLock(key);
 652:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.ExportTaskServiceImp sig=insertTask(java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L209-L219 incomingBranch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType))
```java
 209:     private void insertTask(Integer shId, String reqParams, String exportTitle, String taskType, Long userId) {
 210:         XhyExportTask task = new XhyExportTask();
 211:         task.setId(SequenceUtils.getLongSequence());
 212:         task.setReqParams(reqParams);
 213:         task.setType(taskType);
 214:         task.setExportTitle(exportTitle);
 215:         task.setShId(shId);
 216:         task.setTaskStatus(ExportTaskStatusEnum.WAIT_DEAL.getStatus());
 217:         task.setUserId(userId);
 218:         taskMapper.insertSelective(task);
 219:     }
```

### [9] role=other depth=3 class=com.shy.common.util.RedisUtil sig=tryLock(java.lang.String,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643 incomingBranch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType))
```java
 628:     /**
 629:      * 将键值对设定一个指定的时间timeout.
 630:      *
 631:      * @param key
 632:      * @param timeout 键值对缓存的时间，单位是毫秒
 633:      * @return 设置成功返回true，否则返回false
 634:      */
 635:     public boolean tryLock(String key, long timeout) {
 636:         try {
 637:             return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, 1, timeout, TimeUnit.MILLISECONDS));
 638:         }catch (Exception e){
 639:             return false;
 640:         }finally {
 641:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 642:         }
 643:     }
```

### [10] role=other depth=3 class=com.shy.common.util.RedisUtil sig=del(java.lang.String[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104 incomingBranch=L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType))
```java
  84:     /**
  85:      * 删除缓存
  86:      *
  87:      * @param key 可以传一个值 或多个
  88:      */
  89:     @SuppressWarnings("unchecked")
  90:     public void del(String... key) {
  91:         try {
  92:             if (key != null && key.length > 0) {
  93:                 if (key.length == 1) {
  94:                     log.info("删除redis--key:{}", key[0]);
  95:                     redisTemplate.delete(key[0]);
  96:                 } else {
  97:                     redisTemplate.delete((Collection<String>) CollectionUtils.arrayToList(key));
  98:                 }
  99:             }
 100:         } finally {
 101:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 102:         }
 103: 
 104:     }
```

### [11] role=component depth=3 class=com.shy.db.spi.export.ExportTaskLimitSpiImpl sig=getLimitByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/spi/export/ExportTaskLimitSpiImpl.java#L19-L27 incomingBranch=None
```java
  19:     @Override
  20:     public Integer getLimitByUserId(Long userId) {
  21:         XhyAdmin admin = adminService.getByUserId(userId);
  22:         if (admin == null) {
  23:             return null;
  24:         }
  25:         Integer limit = admin.getExportTaskLimit();
  26:         return limit == null || limit < 1 ? 1 : limit;
  27:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.ExportTaskServiceImp sig=hasSameUnfinishedTask(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L194-L207 incomingBranch=L154 else !(limit == null)
```java
 194:     private boolean hasSameUnfinishedTask(Long userId, Integer shId, String taskType, String reqParams) {
 195:         ZPExample example = new ZPExample(XhyExportTask.class);
 196:         example.and().andEqualTo("userId", userId).andEqualTo("shId", shId)
 197:                 .andEqualTo("type", taskType).andEqualTo("reqParams", reqParams)
 198:                 .andEqualTo("deleted", false)
 199:                 // 定时任务领取后是 SCHEDULE_DEALING，漏了它会让同参任务被重复提交、夜里再跑一遍
 200:                 .andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.WAIT_DEAL.getStatus(),
 201:                         ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus(),
 202:                         ExportTaskStatusEnum.DEALING.getStatus()));
 203:         // 已知局限：req_params 是 json 列，MySQL 里 JSON 与字符串比较不按内容相等，
 204:         // 这条精确去重对 json 列实际不生效（历史存量问题）。真正的护栏是个人未完成上限，
 205:         // 以及 addTask 里给定时调度类任务单独加的「同类只许一条未完成」。
 206:         return taskMapper.selectCountByExample(example) > 0;
 207:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.ExportTaskServiceImp sig=countUnfinished(java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L179-L192 incomingBranch=L154 else !(limit == null)
```java
 179:     private int countUnfinished(Long userId) {
 180:         ZPExample example = new ZPExample(XhyExportTask.class);
 181:         Example.Criteria criteria = example.and().andEqualTo("userId", userId).andEqualTo("deleted", false)
 182:                 .andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.WAIT_DEAL.getStatus(),
 183:                         ExportTaskStatusEnum.DEALING.getStatus()));
 184:         // 排队等夜间定时任务跑的导出（全量备份、会员信息表批量）不占白天的账号名额：
 185:         // 否则用户白天提交一次批量，整段时间里所有即时导出都会被「您有导出任务正在处理中」拦掉
 186:         for (TaskTypeEnum type : TaskTypeEnum.values()) {
 187:             if (TaskTypeEnum.isScheduled(type)) {
 188:                 criteria.andNotEqualTo("type", type.getType());
 189:             }
 190:         }
 191:         return taskMapper.selectCountByExample(example);
 192:     }
```

### [14] role=component depth=4 class=com.shy.common.util.TokenUtils sig=resolveBearerToken(javax.servlet.http.HttpServletRequest) file=xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122 incomingBranch=None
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

### [15] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=4 class=com.shy.db.service.impl.AdminServiceImpl sig=getByUserId(java.lang.Long) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=5 class=com.shy.db.service.impl.AdminServiceImpl sig=applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.service.impl.UserServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=6 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
