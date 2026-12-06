# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::e828dce94afc25bf`
- routeId: `e828dce94afc25bf`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/server/process/stop`
- resolvedPath: `/server/process/stop`
- controller: `ProcessServer`
- handlerSignature: `com.shy.server.ProcessServer#stop(com.shy.common.process.dto.ProcessAuditDto)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/ProcessServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| processAuditDto | body | com.shy.common.process.dto.ProcessAuditDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（6 处） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L195`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L198`、`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L199`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_process, xhy_process_node
- tablesWritten: xhy_process, xhy_process_log

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByPrimaryKey(processId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418 | via=dao-method-heuristic
- #3 | kind=write | sqlOp=DML | table=xhy_process_log | operation=processLogMapper.insertSelective(processLog) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40 | via=InsertSelectiveMapper.insertSelective
- #4 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByPrimaryKeySelective(process) | branch=L73 if (expectedNodeId == null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #5 | kind=write | sqlOp=DML | table=xhy_process | operation=processMapper.updateByExampleSelective(update,example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto.getProcessId() == null,"流程ID不能为空") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L195
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(process == null,"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L198
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(dto.getShId() != null && !Objects.equals(dto.getShId(),process.getShId()),"流程不存在！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L199
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error(operator == null,"请输入操作人信息") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L205
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L32 if (!isAuditing(process)) | snippet=new ValidateException(message) | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L33
- #6 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103
- #7 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L83 if (!processInstanceSupport.transitProcess(process,expectedNodeId)) | snippet=new ValidateException("流程已被他人处理，请刷新后重试！") | ev=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L84

### transactions（事务边界）
- tx#1 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.service.impl.ProcessAuditServiceImpl | method=adminTerminate(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L55
- tx#2 annotation=Transactional | src=@Transactional(rollbackFor=Exception.class) | classFqn=com.shy.db.process.pipeline.ProcessApplicationService | method=adminTerminate(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L193

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=org.springframework.context.ApplicationEventPublisher | method=publishEvent | snippet=eventPublisher.publishEvent(approved ? ctx.toApprovedEvent(this,remark,sendMessage) : ctx.toRejectedEvent(this,remark,sendMessage)) | evidence=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L68

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_process_log ← operation=processLogMapper.insertSelective(processLog) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40
- 表 xhy_process ← operation=processMapper.updateByPrimaryKeySelective(process) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75；branch=L73 if (expectedNodeId == null)
- 表 xhy_process ← operation=processMapper.updateByExampleSelective(update,example) callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 1 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.ProcessServer sig=stop(com.shy.common.process.dto.ProcessAuditDto) file=xhy-api/src/main/java/com/shy/server/ProcessServer.java#L196-L200 incomingBranch=None
```java
 196:     @PostMapping("/stop")
 197:     public Integer stop(@RequestBody @Validated ProcessAuditDto processAuditDto) {
 198:         processService.adminTerminate(processAuditDto, processAuditDto.getUserId());
 199:         return 1;
 200:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProcessServiceImpl sig=adminTerminate(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L355-L358 incomingBranch=None
```java
 355:     @Override
 356:     public void adminTerminate(ProcessAuditDto dto, Long operatorUserId) {
 357:         processAuditService.adminTerminate(dto, operatorUserId);
 358:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessAuditServiceImpl sig=adminTerminate(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessAuditServiceImpl.java#L55-L61 incomingBranch=None
```java
  55:     @Transactional(rollbackFor = Exception.class)
  56:     @Override
  57:     public void adminTerminate(ProcessAuditDto dto, Long operatorUserId) {
  58:         logger.info("===============管理员终止流程：operator={} dto={}",
  59:                 operatorUserId, JsonUtils.objectToJson(dto));
  60:         applicationService.adminTerminate(dto, operatorUserId);
  61:     }
```

### [4] role=service depth=3 class=com.shy.db.process.pipeline.ProcessApplicationService sig=adminTerminate(com.shy.common.process.dto.ProcessAuditDto,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L185-L219 incomingBranch=None
```java
 185:     /**
 186:      * 管理员手动终止流程（统一入口：原 stop / finish）。
 187:      * <p>
 188:      * 写 END 节点日志、更新终态、发布 Approve/Reject 事件（→ 业务回调 + 通知 + 抄送）。
 189:      *
 190:      * @param dto             审批参数（processId、shId、auditStatus、auditRemark 等）
 191:      * @param operatorUserId  操作人；为 null 时使用 {@code dto.userId}
 192:      */
 193:     @Transactional(rollbackFor = Exception.class)
 194:     public void adminTerminate(ProcessAuditDto dto, Long operatorUserId) {
 195:         AssertUtils.error(dto.getProcessId() == null, "流程ID不能为空");
 196: 
 197:         XhyProcess process = processInstanceSupport.findProcessById(dto.getProcessId());
 198:         AssertUtils.error(process == null, "流程不存在！");
 199:         AssertUtils.error(dto.getShId() != null && !Objects.equals(dto.getShId(), process.getShId()), "流程不存在！");
 200:         // 已结束（通过/驳回/取消）的流程不允许再次终止，避免业务回调（会员开通、证书发放等）重复执行
 201:         ProcessStatusGuard.requireAuditing(process, "流程已结束，不能重复终止！");
 202:         dto.setShId(process.getShId());
 203: 
 204:         Long operator = operatorUserId != null ? operatorUserId : dto.getUserId();
 205:         AssertUtils.error(operator == null, "请输入操作人信息");
 206: 
 207:         dealSpecialStop(process, operator, dto.getAuditStatus());
 208: 
 209:         XhyProcessNode endNode = processTemplateService.findNodesByTemplateIdAndNodeType(
 210:                 process.getShId(), process.getProcessTemplateId(), ProcessNodeTypeEnum.END.getCode());
 211: 
 212:         genProcessLog(process, dto.getProcessId(), operator,
 213:                 dto.getAuditStatus() != null && dto.getAuditStatus() == 1 ? 1 : -2,
 214:                 dto.getAuditRemark(), endNode, dto.getAuditResultType());
 215: 
 216:         // 传入读取时的节点做并发保护：两人同时终止时只有第一笔生效，第二笔抛「已被处理」
 217:         terminationService.finishManually(process, endNode, dto.getAuditStatus(), dto.getAuditRemark(),
 218:                 process.getNodeId());
 219:     }
```

### [5] role=component depth=4 class=com.shy.db.service.support.ProcessInstanceSupport sig=findProcessById(java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53 incomingBranch=None
```java
  48:     /**
  49:      * 按 id 查流程
  50:      */
  51:     public XhyProcess findProcessById(Long processId) {
  52:         return processMapper.selectByPrimaryKey(processId);
  53:     }
```

### [6] role=other depth=4 class=com.shy.db.process.pipeline.ProcessStatusGuard sig=requireAuditing(com.shy.db.entity.XhyProcess,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L30-L35 incomingBranch=None
```java
  30:     /** 断言仍处于「审核中」，否则抛业务异常（具体提示由调用方按场景给） */
  31:     public static void requireAuditing(XhyProcess process, String message) {
  32:         if (!isAuditing(process)) {
  33:             throw new ValidateException(message);
  34:         }
  35:     }
```

### [7] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=dealSpecialStop(com.shy.db.entity.XhyProcess,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L221-L241 incomingBranch=None
```java
 221:     /**
 222:      * dealSpecialStop 等价逻辑：入会审批手动通过时，如果有任职分会，补充任职审核日志。
 223:      */
 224:     private void dealSpecialStop(XhyProcess process, Long userId, Integer auditStatus) {
 225:         if (auditStatus == null || auditStatus != 1) {
 226:             return;
 227:         }
 228:         if (ProcessTypeEnum.MEMBER_APPLY.getType() != process.getProcessType()
 229:                 && ProcessTypeEnum.OFFER_APPLY.getType() != process.getProcessType()) {
 230:             return;
 231:         }
 232:         XhyProcessNode offerNode = processTemplateService.findNodesByTemplateIdAndNodeType(
 233:                 process.getShId(), process.getProcessTemplateId(),
 234:                 ProcessNodeTypeEnum.OFFER_AUDIT.getCode());
 235:         if (offerNode == null) {
 236:             return;
 237:         }
 238: 
 239:         XhyProcessLog log = getProcessLog(process, userId, offerNode);
 240:         processLogSupport.addAuditLog(log);
 241:     }
```

### [8] role=service depth=4 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findNodesByTemplateIdAndNodeType(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1413-L1419 incomingBranch=None
```java
1413:     @Override
1414:     public XhyProcessNode findNodesByTemplateIdAndNodeType(Integer shId, Integer processTemplateId, String nodeType) {
1415:         ZPExample example = new ZPExample(XhyProcessNode.class);
1416:         example.and().andEqualTo("shId", shId).andEqualTo("templateId", processTemplateId)
1417:                 .andEqualTo("type", nodeType).andEqualTo("deleted", false);
1418:         return processNodeMapper.selectByExampleLimitOne(example);
1419:     }
```

### [9] role=service depth=4 class=com.shy.db.process.pipeline.ProcessApplicationService sig=genProcessLog(com.shy.db.entity.XhyProcess,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String,com.shy.db.entity.XhyProcessNode,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L346-L363 incomingBranch=None
```java
 346:     private void genProcessLog(XhyProcess process, Long processId, Long userId,
 347:                                 Integer auditStatus, String remark,
 348:                                 XhyProcessNode curNode, String resultType) {
 349:         XhyProcessLog log = new XhyProcessLog();
 350:         log.setId(SequenceUtils.getLongSequence());
 351:         log.setShId(process.getShId());
 352:         log.setProcessId(processId);
 353:         log.setNodeId(curNode.getId());
 354:         log.setNodeName(curNode.getName());
 355:         log.setOperateUser(userId);
 356:         log.setOperateStatus(auditStatus);
 357:         log.setRemark(remark);
 358:         log.setCreateTime(new Date());
 359:         log.setUpdateTime(new Date());
 360:         log.setDeleted(false);
 361:         log.setAuditResultType(resultType);
 362:         processLogSupport.addAuditLog(log);
 363:     }
```

### [10] role=service depth=4 class=com.shy.db.process.pipeline.ProcessTerminationService sig=finishManually(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,java.lang.Integer,java.lang.String,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L52-L71 incomingBranch=None
```java
  52:     /**
  53:      * 管理员手动终止流程（原 stop / finish 统一入口）。
  54:      * 驳回时 processStatus = CANCEL，并修正最后一条审批日志为 REJECT。
  55:      *
  56:      * @param expectedNodeId 调用方读取流程时的节点 id；用于并发保护（两人同时终止只有一笔生效）
  57:      */
  58:     public void finishManually(XhyProcess process, XhyProcessNode endNode,
  59:                                Integer auditStatus, String remark, Long expectedNodeId) {
  60:         boolean approved = auditStatus != null && auditStatus == 1;
  61: 
  62:         applyState(process, endNode,
  63:                 approved ? ProcessStatusEnum.APPROVE.getType() : ProcessStatusEnum.CANCEL.getType(),
  64:                 expectedNodeId);
  65: 
  66:         ProcessContext ctx = ProcessContext.builder().process(process).build();
  67:         Boolean sendMessage = endNode != null ? endNode.getSendMessage() : null;
  68:         eventPublisher.publishEvent(approved
  69:                 ? ctx.toApprovedEvent(this, remark, sendMessage)
  70:                 : ctx.toRejectedEvent(this, remark, sendMessage));
  71:     }
```

### [11] role=other depth=5 class=com.shy.db.process.pipeline.ProcessStatusGuard sig=isAuditing(com.shy.db.entity.XhyProcess) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessStatusGuard.java#L24-L28 incomingBranch=None
```java
  24:     /** 是否仍处于「审核中」——只有这种状态允许审批/终止/取消/回退 */
  25:     public static boolean isAuditing(XhyProcess process) {
  26:         return process != null
  27:                 && Objects.equals(process.getProcessStatus(), ProcessStatusEnum.AUDITING.getType());
  28:     }
```

### [12] role=service depth=5 class=com.shy.db.process.pipeline.ProcessApplicationService sig=getProcessLog(com.shy.db.entity.XhyProcess,java.lang.Long,com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L243-L257 incomingBranch=None
```java
 243:     private XhyProcessLog getProcessLog(XhyProcess process, Long userId, XhyProcessNode offerNode) {
 244:         XhyProcessLog log = new XhyProcessLog();
 245:         log.setId(SequenceUtils.getLongSequence());
 246:         log.setShId(process.getShId());
 247:         log.setProcessId(process.getId());
 248:         log.setNodeId(offerNode.getId());
 249:         log.setNodeName(offerNode.getName());
 250:         log.setOperateUser(userId);
 251:         log.setOperateStatus(1);
 252:         log.setCreateTime(new Date());
 253:         log.setUpdateTime(new Date());
 254:         log.setRemark("手动结束流程，自动通过");
 255:         log.setDeleted(false);
 256:         return log;
 257:     }
```

### [13] role=component depth=5 class=com.shy.db.service.support.ProcessLogSupport sig=addAuditLog(com.shy.db.entity.XhyProcessLog) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L36-L41 incomingBranch=None
```java
  36:     /**
  37:      * 新增一条审核日志
  38:      */
  39:     public void addAuditLog(XhyProcessLog processLog) {
  40:         processLogMapper.insertSelective(processLog);
  41:     }
```

### [14] role=other depth=5 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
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

### [15] role=service depth=5 class=com.shy.db.process.pipeline.ProcessTerminationService sig=applyState(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode,int,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L73-L86 incomingBranch=None
```java
  73:     private void applyState(XhyProcess process, XhyProcessNode endNode, int processStatus, Long expectedNodeId) {
  74:         process.setProcessStatus(processStatus);
  75:         if (endNode != null) {
  76:             process.setNodeId(endNode.getId());
  77:         }
  78:         // 流程结束，没有待办人
  79:         process.setOperateUser(0L);
  80:         process.setOperateUserType("");
  81:         process.setUpdateTime(new Date());
  82:         // 条件更新失败 = 流程已被他人推进/结束，异常回滚整笔事务（含结束日志与业务回调）
  83:         if (!processInstanceSupport.transitProcess(process, expectedNodeId)) {
  84:             throw new ValidateException("流程已被他人处理，请刷新后重试！");
  85:         }
  86:     }
```

### [16] role=other depth=5 class=com.shy.db.process.pipeline.ProcessContext sig=toApprovedEvent(java.lang.Object,java.lang.String,java.lang.Boolean) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessContext.java#L174-L185 incomingBranch=None
```java
 174:     /** 流程通过事件（sendMessage 取自结束节点配置）。 */
 175:     public ProcessApprovedEvent toApprovedEvent(Object source, String remark, Boolean sendMessage) {
 176:         return new ProcessApprovedEvent(
 177:                 source,
 178:                 process.getId(),
 179:                 process.getSubjectId(),
 180:                 process.getShId(),
 181:                 process.getProcessType(),
 182:                 remark != null ? remark : "",
 183:                 process.getApplyUser(),
 184:                 sendMessage);
 185:     }
```

### [17] role=other depth=5 class=com.shy.db.process.pipeline.ProcessContext sig=toRejectedEvent(java.lang.Object,java.lang.String,java.lang.Boolean) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessContext.java#L187-L198 incomingBranch=None
```java
 187:     /** 流程驳回事件（sendMessage 取自结束节点配置）。 */
 188:     public ProcessRejectedEvent toRejectedEvent(Object source, String remark, Boolean sendMessage) {
 189:         return new ProcessRejectedEvent(
 190:                 source,
 191:                 process.getId(),
 192:                 process.getSubjectId(),
 193:                 process.getShId(),
 194:                 process.getProcessType(),
 195:                 remark != null ? remark : "",
 196:                 process.getApplyUser(),
 197:                 sendMessage);
 198:     }
```

### [18] role=other depth=6 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [19] role=other depth=6 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```

### [20] role=component depth=6 class=com.shy.db.service.support.ProcessInstanceSupport sig=transitProcess(com.shy.db.entity.XhyProcess,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L62-L94 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
