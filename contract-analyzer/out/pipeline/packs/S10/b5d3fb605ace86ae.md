# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::b5d3fb605ace86ae`
- routeId: `b5d3fb605ace86ae`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/task/create`
- resolvedPath: `/admin/task/create`
- controller: `AdminTaskController`
- handlerSignature: `com.shy.admin.controller.AdminTaskController#createTask(com.shy.db.entity.XhyTask)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminTaskController.java`
- handlerSummary: 创建任务
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [tenant.body-sh-id-rewrite] 管理端请求体 TenantShIdBody.shId 登录租户覆盖；evidence: `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L28`、`xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86`、`xhy-common/src/main/java/com/shy/common/dto/TenantShIdBody.java#L10-L18`、`xhy-common/src/main/java/com/shy/common/annotation/KeepBodyShId.java#L15-L19`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| task | body | com.shy.db.entity.XhyTask | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（10 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L95`、`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L163`、`xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L164`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_member, xhy_member_offer, xhy_process_group_user, zp_chamber_branch, zp_job, zp_organization_job
- tablesWritten: xhy_task, xhy_task_executor

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_task | operation=taskMapper.insertSelective(task) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L97 | via=InsertSelectiveMapper.insertSelective
- #2 | kind=write | sqlOp=DML | table=xhy_task_executor | operation=executionMapper.batchInsertSelectiveWithoutGeneratedKeys(executorList) | callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L261 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_process_group_user | operation=groupUserMapper.findUserByGroupId(shId,groupId) | branch=L224 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER_GROUP) || Objects.equals(task.getExecuteType(...) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1143 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessGroupUserMapper.xml#L19-21
- #4 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L233 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L62 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=zp_organization_job | operation=organizationJobMapper.selectByExample(example) | branch=L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationJobQueryServiceImpl.java#L27 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L77 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #9 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(targetId == null,"请选择需要完成任务的执行对象") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L95
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(task == null,"任务不能为空") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L163
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(Objects.equals(task.getLinkType(),SystemMessageTypeEnum.MEMBER_FEE_NOTICE.getType()) && !Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEM... | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L164
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(!Arrays.asList(EXECUTE_TYPE_MEMBER,EXECUTE_TYPE_OFFER,EXECUTE_TYPE_BRANCH,EXECUTE_TYPE_USER_GROUP,EXECUTE_TYPE_EXPERT_GROUP).contains(task.get... | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L166
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(subjects == null || subjects.isEmpty(),"创建任务失败，执行人为空") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L237
- #6 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(executorList.isEmpty(),"创建任务失败，执行人为空") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L260
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER)) | snippet=AssertUtils.error(memberList.isEmpty(),"创建任务失败，组织架构下无成员") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L195
- #8 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER)) | snippet=AssertUtils.error(offerList.isEmpty(),"创建任务失败，组织架构下无任职成员") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L204
- #9 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH)) | snippet=AssertUtils.error(offerList.isEmpty(),"创建任务失败，分支机构下无在任任职成员") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L216
- #10 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L224 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER_GROUP) || Objects.equals(task.getExecuteType(...) | snippet=AssertUtils.error(userIds == null || userIds.isEmpty(),"创建任务失败，用户组下无成员") | ev=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L227
- #11 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.TaskServiceImpl | method=createTask(com.shy.db.entity.XhyTask) | evidence=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L91

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=26 | reason=LLM 源码切片仅保留前 24/26 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_task ← operation=taskMapper.insertSelective(task) callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L97
- 表 xhy_task_executor ← operation=executionMapper.batchInsertSelectiveWithoutGeneratedKeys(executorList) callSite=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L261

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 7 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminTaskController sig=createTask(com.shy.db.entity.XhyTask) file=xhy-api/src/main/java/com/shy/admin/controller/AdminTaskController.java#L46-L51 incomingBranch=None
```java
  46:     @PostMapping("create")
  47:     @Operation(summary = "创建任务")
  48:     public Object createTask(@RequestBody @Validated XhyTask task){
  49:         taskService.createTask(task);
  50:         return ResponseUtil.ok();
  51:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.TaskServiceImpl sig=createTask(com.shy.db.entity.XhyTask) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L90-L99 incomingBranch=None
```java
  90:     @Override
  91:     @Transactional(rollbackFor = Exception.class)
  92:     public void createTask(XhyTask task) {
  93:         checkTaskCreate(task);
  94:         Long targetId = getTaskTargetId(task);
  95:         AssertUtils.error(targetId == null, "请选择需要完成任务的执行对象");
  96:         prepareTaskForInsert(task, targetId);
  97:         taskMapper.insertSelective(task);
  98:         insertExecutors(task, resolveExecutors(task));
  99:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.TaskServiceImpl sig=checkTaskCreate(com.shy.db.entity.XhyTask) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L162-L168 incomingBranch=None
```java
 162:     private void checkTaskCreate(XhyTask task) {
 163:         AssertUtils.error(task == null, "任务不能为空");
 164:         AssertUtils.error(Objects.equals(task.getLinkType(), SystemMessageTypeEnum.MEMBER_FEE_NOTICE.getType())
 165:                 && !Objects.equals(task.getExecuteType(), EXECUTE_TYPE_MEMBER), "会费缴纳任务只能选择会员大会");
 166:         AssertUtils.error(!Arrays.asList(EXECUTE_TYPE_MEMBER, EXECUTE_TYPE_OFFER, EXECUTE_TYPE_BRANCH,
 167:                 EXECUTE_TYPE_USER_GROUP, EXECUTE_TYPE_EXPERT_GROUP).contains(task.getExecuteType()), "执行对象类型不支持");
 168:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.TaskServiceImpl sig=getTaskTargetId(com.shy.db.entity.XhyTask) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L184-L189 incomingBranch=None
```java
 184:     private Long getTaskTargetId(XhyTask task) {
 185:         if (task.getTargetId() != null) {
 186:             return task.getTargetId();
 187:         }
 188:         return task.getOrgId() == null ? null : task.getOrgId().longValue();
 189:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.TaskServiceImpl sig=prepareTaskForInsert(com.shy.db.entity.XhyTask,java.lang.Long) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L170-L182 incomingBranch=None
```java
 170:     private void prepareTaskForInsert(XhyTask task, Long targetId) {
 171:         task.setCreateTime(new Date());
 172:         task.setDeleted(false);
 173:         if (task.getId() == null) {
 174:             task.setId(SequenceUtils.getLongSequence());
 175:         }
 176:         if (targetId != null) {
 177:             task.setTargetId(targetId);
 178:             if (task.getOrgId() == null && targetId <= Integer.MAX_VALUE) {
 179:                 task.setOrgId(targetId.intValue());
 180:             }
 181:         }
 182:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.TaskServiceImpl sig=insertExecutors(com.shy.db.entity.XhyTask,java.util.List) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L236-L262 incomingBranch=None
```java
 236:     private void insertExecutors(XhyTask task, List<TaskSubject> subjects) {
 237:         AssertUtils.error(subjects == null || subjects.isEmpty(), "创建任务失败，执行人为空");
 238:         Date now = new Date();
 239:         List<XhyTaskExecutor> executorList = subjects.stream()
 240:                 .filter(subject -> subject.getSubjectId() != null && subject.getSubjectType() != null)
 241:                 .collect(Collectors.collectingAndThen(Collectors.toMap(
 242:                         subject -> subject.getSubjectType() + "_" + subject.getSubjectId(),
 243:                         subject -> subject,
 244:                         (oldValue, newValue) -> oldValue,
 245:                         LinkedHashMap::new
 246:                 ), map -> new ArrayList<>(map.values())))
 247:                 .stream()
 248:                 .map(subject -> {
 249:                     XhyTaskExecutor executor = new XhyTaskExecutor();
 250:                     executor.setId(SequenceUtils.getLongSequence());
 251:                     executor.setShId(task.getShId());
 252:                     executor.setTaskId(task.getId());
 253:                     executor.setSubjectId(subject.getSubjectId());
 254:                     executor.setSubjectType(subject.getSubjectType());
 255:                     executor.setExecuteStatus(0);
 256:                     executor.setDeleted(false);
 257:                     executor.setCreateTime(now);
 258:                     return executor;
 259:                 }).collect(Collectors.toList());
 260:         AssertUtils.error(executorList.isEmpty(), "创建任务失败，执行人为空");
 261:         executionMapper.batchInsertSelectiveWithoutGeneratedKeys(executorList);
 262:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.TaskServiceImpl sig=resolveExecutors(com.shy.db.entity.XhyTask) file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L191-L234 incomingBranch=None
```java
 191:     private List<TaskSubject> resolveExecutors(XhyTask task) {
 192:         Long targetId = getTaskTargetId(task);
 193:         if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_MEMBER)) {
 194:             List<XhyMember> memberList = organizationService.getMemberList(task.getShId(), targetId.intValue());
 195:             AssertUtils.error(memberList.isEmpty(), "创建任务失败，组织架构下无成员");
 196:             return memberList.stream()
 197:                     .map(XhyMember::getId)
 198:                     .filter(Objects::nonNull)
 199:                     .map(memberId -> new TaskSubject(memberId, SUBJECT_TYPE_MEMBER))
 200:                     .collect(Collectors.toList());
 201:         }
 202:         if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_OFFER)) {
 203:             List<XhyMemberOffer> offerList = organizationService.getMemberOfferList(task.getShId(), targetId.intValue());
 204:             AssertUtils.error(offerList.isEmpty(), "创建任务失败，组织架构下无任职成员");
 205:             return offerList.stream()
 206:                     .map(XhyMemberOffer::getId)
 207:                     .filter(Objects::nonNull)
 208:                     .map(offerId -> new TaskSubject(offerId, SUBJECT_TYPE_OFFER))
 209:                     .collect(Collectors.toList());
 210:         }
 211:         if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_BRANCH)) {
 212:             List<XhyMemberOffer> offerList = memberOfferService.getByBranchId(task.getShId(), targetId.intValue());
 213:             offerList = offerList.stream()
 214:                     .filter(offer -> Objects.equals(offer.getOfferStatus(), 1))
 215:                     .collect(Collectors.toList());
 216:             AssertUtils.error(offerList.isEmpty(), "创建任务失败，分支机构下无在任任职成员");
 217:             return offerList.stream()
 218:                     .map(XhyMemberOffer::getId)
 219:                     .filter(Objects::nonNull)
 220:                     .distinct()
 221:                     .map(offerId -> new TaskSubject(offerId, SUBJECT_TYPE_OFFER))
 222:                     .collect(Collectors.toList());
 223:         }
 224:         if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_USER_GROUP)
 225:                 || Objects.equals(task.getExecuteType(), EXECUTE_TYPE_EXPERT_GROUP)) {
 226:             List<Long> userIds = processTemplateService.findUserByGroupId(task.getShId(), targetId);
 227:             AssertUtils.error(userIds == null || userIds.isEmpty(), "创建任务失败，用户组下无成员");
 228:             return userIds.stream()
 229:                     .filter(Objects::nonNull)
 230:                     .map(userId -> new TaskSubject(userId, SUBJECT_TYPE_USER))
 231:                     .collect(Collectors.toList());
 232:         }
 233:         return Collections.emptyList();
 234:     }
```

### [8] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=L173 if (task.getId() == null)
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [9] role=other depth=3 class=com.shy.db.service.impl.TaskServiceImpl.TaskSubject sig=getSubjectId() file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L1063-L1065 incomingBranch=None
```java
1063:         private Long getSubjectId() {
1064:             return subjectId;
1065:         }
```

### [10] role=other depth=3 class=com.shy.db.service.impl.TaskServiceImpl.TaskSubject sig=getSubjectType() file=xhy-biz/xhy-biz-task/src/main/java/com/shy/db/service/impl/TaskServiceImpl.java#L1067-L1069 incomingBranch=None
```java
1067:         private Integer getSubjectType() {
1068:             return subjectType;
1069:         }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.OrganizationServiceImpl sig=getMemberList(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L304-L308 incomingBranch=L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER))
```java
 304:     @Override
 305:     public List<XhyMember> getMemberList(Integer shId, Integer orgId) {
 306:         List<Integer> orgJobs = getOrgJobs(shId, orgId);
 307:         return memberQueryService.getByJobIds(shId, orgJobs);
 308:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.OrganizationServiceImpl sig=getMemberOfferList(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L310-L314 incomingBranch=L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER))
```java
 310:     @Override
 311:     public List<XhyMemberOffer> getMemberOfferList(Integer shId, Integer orgId) {
 312:         List<Integer> orgJobs = getOrgJobs(shId, orgId);
 313:         return memberOfferQueryService.getByJobIds(shId, orgJobs);
 314:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.MemberOfferServiceImpl sig=getByBranchId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L866-L869 incomingBranch=L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH))
```java
 866:     @Override
 867:     public List<XhyMemberOffer> getByBranchId(Integer shId, Integer branchId) {
 868:         return memberOfferQueryService.getByBranchId(shId, branchId);
 869:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findUserByGroupId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1141-L1144 incomingBranch=L224 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_USER_GROUP) || Objects.equals(task.getExecuteType(...)
```java
1141:     @Override
1142:     public List<Long> findUserByGroupId(Integer shId, Long groupId) {
1143:         return groupUserMapper.findUserByGroupId(shId, groupId);
1144:     }
```

### [15] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=L173 if (task.getId() == null)
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [16] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [17] role=service depth=4 class=com.shy.db.service.impl.OrganizationServiceImpl sig=getOrgJobs(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L316-L320 incomingBranch=L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER))
```java
 316:     @Override
 317:     public List<Integer> getOrgJobs(Integer shId, Integer orgId) {
 318:         // 实现已迁至 OrganizationJobQueryService，此处保留对外方法做转发（#4049 环1）
 319:         return organizationJobQueryService.getOrgJobs(shId, orgId);
 320:     }
```

### [18] role=service depth=4 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByJobIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L224-L234 incomingBranch=L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER))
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

### [19] role=service depth=4 class=com.shy.db.service.impl.MemberOfferQueryServiceImpl sig=getByJobIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L52-L55 incomingBranch=L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER))
```java
  52:     @Override
  53:     public List<XhyMemberOffer> getByJobIds(Integer shId, List<Integer> jobIds) {
  54:         return memberOfferQuerySupport.getByJobIds(shId, jobIds);
  55:     }
```

### [20] role=service depth=4 class=com.shy.db.service.impl.MemberOfferQueryServiceImpl sig=getByBranchId(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferQueryServiceImpl.java#L57-L65 incomingBranch=L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH))
```java
  57:     @Override
  58:     public List<XhyMemberOffer> getByBranchId(Integer shId, Integer branchId) {
  59:         ZPExample example = new ZPExample(XhyMemberOffer.class);
  60:         example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
  61:                 .andEqualTo("branchId", branchId);
  62:         List<XhyMemberOffer> memberOffers = memberOfferMapper.selectByExample(example);
  63:         memberOfferJobNameSupport.fillJobName(memberOffers);
  64:         return memberOffers;
  65:     }
```

### [21] role=service depth=5 class=com.shy.db.service.impl.OrganizationJobQueryServiceImpl sig=getOrgJobs(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationJobQueryServiceImpl.java#L23-L29 incomingBranch=L193 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_MEMBER))
```java
  23:     @Override
  24:     public List<Integer> getOrgJobs(Integer shId, Integer orgId) {
  25:         ZPExample example = new ZPExample(TkOrganizationJob.class);
  26:         example.or().andEqualTo("orgId", orgId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
  27:         return organizationJobMapper.selectByExample(example).stream().map(TkOrganizationJob::getJobId)
  28:                 .collect(Collectors.toList());
  29:     }
```

### [22] role=component depth=5 class=com.shy.db.service.support.MemberOfferQuerySupport sig=getByJobIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L66-L78 incomingBranch=L202 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_OFFER))
```java
  66:     /**
  67:      * 按岗位批量查任职（按 sort_order 排序）
  68:      */
  69:     public List<XhyMemberOffer> getByJobIds(Integer shId, List<Integer> jobIds) {
  70:         if (CollUtil.isEmpty(jobIds)) {
  71:             return Collections.emptyList();
  72:         }
  73:         ZPExample example = new ZPExample(XhyMemberOffer.class);
  74:         example.or().andEqualTo("shId", shId).andIn("jobId", jobIds)
  75:                 .andEqualTo("deleted", 0);
  76:         example.setOrderByClause("sort_order");
  77:         return memberOfferMapper.selectByExample(example);
  78:     }
```

### [23] role=component depth=5 class=com.shy.db.service.support.MemberOfferJobNameSupport sig=fillJobName(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46 incomingBranch=L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=6 class=com.shy.db.service.impl.ChamberBranchServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L325-L334 incomingBranch=L211 if (Objects.equals(task.getExecuteType(),EXECUTE_TYPE_BRANCH))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
