# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::b9f5cde6da1a7a3b`
- routeId: `b9f5cde6da1a7a3b`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/minaAdmin/cert/auditList`
- resolvedPath: `/minaAdmin/cert/auditList`
- controller: `MinaCertController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaCertController#auditList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCertController.java`
- handlerSummary: 证书审核列表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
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
| certType | query | java.lang.Integer | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |
| auditStatus | query | java.lang.Integer | False |  |  |
| searchText | query | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company, xhy_member_cert_change, xhy_process, xhy_process_log, xhy_process_node, xhy_user, zp_cert, zp_member_cert
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_member_cert_change | operation=memberCertMapper.getAuditList(shId,certType,auditStatus,searchText) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114 | dynamicTags=if
- #2 | kind=read | sqlOp=SELECT | table=xhy_process | operation=memberCertMapper.getAuditList(shId,certType,auditStatus,searchText) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114 | dynamicTags=if
- #3 | kind=read | sqlOp=SELECT | table=zp_member_cert | operation=memberCertMapper.getAuditList(shId,certType,auditStatus,searchText) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114 | dynamicTags=if
- #4 | kind=read | sqlOp=SELECT | table=zp_cert | operation=memberCertMapper.getAuditList(shId,certType,auditStatus,searchText) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114 | dynamicTags=if
- #5 | kind=read | sqlOp=SELECT | table=xhy_user | operation=memberCertMapper.getAuditList(shId,certType,auditStatus,searchText) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114 | dynamicTags=if
- #6 | kind=read | sqlOp=SELECT | table=xhy_company | operation=memberCertMapper.getAuditList(shId,certType,auditStatus,searchText) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L384 | xmlEvidence=xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L80-114 | dynamicTags=if
- #7 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findNodeLogs(shId,processIds) | branch=L388 if (CollUtil.isNotEmpty(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #8 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processLogMapper.findNodeLogs(shId,processIds) | branch=L388 if (CollUtil.isNotEmpty(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #9 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findNodeLogs(shId,processIds) | branch=L388 if (CollUtil.isNotEmpty(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L120 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65 | dynamicTags=foreach
- #10 | kind=read | sqlOp=SELECT | table=xhy_process | operation=processMapper.selectByExample(example) | branch=L388 if (CollUtil.isNotEmpty(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L103 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | branch=L388 if (CollUtil.isNotEmpty(processIds)) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1429 | via=SelectByExampleMapper.selectByExample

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
- 本接口共 5 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaCertController sig=auditList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaCertController.java#L35-L41 incomingBranch=None
```java
  35:     @GetMapping("auditList")
  36:     @Operation(summary = "证书审核列表")
  37:     public Object auditList(@RequestShId Integer shId, Integer certType, @RequestParam(defaultValue = "1") Integer page,
  38:                             @RequestParam(defaultValue = "10") Integer size, Integer auditStatus, String searchText) {
  39:         Map<String, Object> map = certService.getAuditList(shId, certType, page, size, auditStatus, searchText);
  40:         return ResponseUtil.ok(map);
  41:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=getAuditList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L571-L574 incomingBranch=None
```java
 571:     @Override
 572:     public Map<String, Object> getAuditList(Integer shId, Integer certType, Integer page, Integer size, Integer auditStatus, String searchText) {
 573:         return memberCertQueryService.getAuditList(shId, certType, page, size, auditStatus, searchText);
 574:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MemberCertQueryServiceImpl sig=getAuditList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L381-L407 incomingBranch=None
```java
 381:     @Override
 382:     public Map<String, Object> getAuditList(Integer shId, Integer certType, Integer page, Integer size, Integer auditStatus, String searchText) {
 383:         PageHelper.startPage(page, size);
 384:         List<AuditVo> auditList = memberCertMapper.getAuditList(shId, certType, auditStatus, searchText);
 385: 
 386:         List<Long> processIds = auditList.stream().map(AuditVo::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
 387:         Map<Long, ProcessUserBo> processUserBoMap = new HashMap<>();
 388:         if (CollUtil.isNotEmpty(processIds)) {
 389:             processUserBoMap = processApplicationService.getCurOperateUserInfoBatch(shId, processIds);
 390:         }
 391: 
 392:         Map<Long, ProcessUserBo> finalProcessUserBoMap = processUserBoMap;
 393:         auditList.forEach(e -> {
 394:             if (e.getAuditUser() == null || e.getAuditUser() == 0) {
 395:                 e.setAuditTime(null);
 396:             }
 397:             if (e.getProcessId() != null) {
 398:                 e.setProcessUserBo(finalProcessUserBoMap.get(e.getProcessId()));
 399:             }
 400:         });
 401: 
 402:         Map<String, Object> map = new HashMap<>();
 403:         map.put("total", ((int) PageInfo.of(auditList).getTotal()));
 404:         map.put("list", auditList);
 405: 
 406:         return map;
 407:     }
```

### [4] role=service depth=3 class=com.shy.db.process.pipeline.ProcessApplicationService sig=getCurOperateUserInfoBatch(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L494-L496 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
```java
 494:     public Map<Long, ProcessUserBo> getCurOperateUserInfoBatch(Integer shId, List<Long> processIds) {
 495:         return processOperateUserService.getCurOperateUserInfo(shId, processIds);
 496:     }
```

### [5] role=service depth=4 class=com.shy.db.service.impl.ProcessOperateUserServiceImpl sig=getCurOperateUserInfo(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L104-L193 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
```java
 104:     @Override
 105:     public Map<Long, ProcessUserBo> getCurOperateUserInfo(Integer shId, List<Long> processIds) {
 106:         if (CollUtil.isEmpty(processIds)) {
 107:             return new HashMap<>(0);
 108:         }
 109: 
 110:         List<XhyProcess> processList = processInstanceSupport.findByIds(shId, processIds);
 111:         if (CollUtil.isEmpty(processList)) {
 112:             return new HashMap<>(0);
 113:         }
 114:         Map<Long, ProcessUserBo> operateUserInfoMap = new HashMap<>();
 115: 
 116:         List<Integer> templateIds = processList.stream().map(XhyProcess::getProcessTemplateId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
 117:         List<XhyProcessNode> nodeList = processTemplateService.findNodesByTemplateIdsAndNodeType(shId, templateIds, null);
 118:         Map<Long, XhyProcessNode> curNodeMap = nodeList.stream().collect(Collectors.toMap(XhyProcessNode::getId, e -> e, (a, b) -> a));
 119: 
 120:         List<XhyProcessLog> logs = processLogMapper.findNodeLogs(shId, processIds);
 121:         Map<Long, List<XhyProcessLog>> logMap = logs.stream().collect(Collectors.groupingBy(XhyProcessLog::getProcessId));
 122: 
 123:         // 按类型批量解析「候选人 + 展示名」：容器型（用户组/部门/单位/机构管理员）由解析器内部一次预取，
 124:         // 循环里只读结果 —— 既不逐行查库，也不再像改造前那样把租户全部用户组一次性拉出来
 125:         List<OperateUserContext> operateUserContexts = new ArrayList<>();
 126:         for (XhyProcess process : processList) {
 127:             if (process.getOperateUser() == null || process.getProcessStatus() == 1) {
 128:                 continue;
 129:             }
 130:             operateUserContexts.add(buildOperateUserContext(process, curNodeMap.get(process.getNodeId())));
 131:         }
 132:         Map<Long, OperateUserResolved> resolvedMap = operateUserResolverRegistry.resolveBatch(operateUserContexts);
 133: 
 134:         for (XhyProcess process : processList) {
 135:             ProcessUserBo userBo = process.buildUserBo();
 136:             XhyProcessNode curNode = curNodeMap.get(process.getNodeId());
 137:             if (logMap.containsKey(process.getId())) {
 138:                 List<XhyProcessLog> logList = logMap.get(process.getId()).stream()
 139:                         .sorted(Comparator.comparing(XhyProcessLog::getCreateTime).reversed()).collect(Collectors.toList());
 140:                 XhyProcessLog lastLog = logList.get(0);
 141:                 userBo.setLogOperateUserIds(logList.stream().filter(e -> Objects.equals(e.getNodeId(), process.getNodeId()))
 142:                         .map(XhyProcessLog::getOperateUser).distinct().collect(Collectors.toList()));
 143:                 userBo.setAuditResultType(lastLog.getAuditResultType());
 144:                 long commitCount = logList.stream().filter(e -> Objects.equals(ProcessNodeTypeEnum.START.getCode(), e.getNodeType()))
 145:                         .count();
 146:                 userBo.setReSubmit(commitCount >= 2);
 147:                 //判断当前用户是否可撤回
 148:                 userBo.setCanRevoke(Objects.equals(lastLog.getOperateUser(), process.getApplyUser())
 149:                         && Objects.equals(lastLog.getNodeType(), ProcessNodeTypeEnum.START.getCode()));
 150:             }
 151: 
 152:             if (curNode != null) {
 153:                 if (curNode.getPassId() != null && curNode.getPassId() > 0 && curNodeMap.containsKey(curNode.getPassId())) {
 154:                     userBo.setPassNode(processTemplateService.transNode(curNodeMap.get(curNode.getPassId())));
 155:                 }
 156:                 if (curNode.getRejectId() != null && curNode.getRejectId() > 0 && curNodeMap.containsKey(curNode.getRejectId())) {
 157:                     userBo.setRejectNode(processTemplateService.transNode(curNodeMap.get(curNode.getRejectId())));
 158:                 }
 159:                 userBo.setNodeType(curNode.getType());
 160:                 userBo.setNodeName(curNode.getName());
 161:                 // 批量与单条同口径：当前节点的时间窗一并回传
 162:                 userBo.setStartTime(curNode.getStartTime());
 163:                 userBo.setEndTime(curNode.getEndTime());
 164:                 userBo.setFormId(curNode.getFormId());
 165:                 userBo.setCanAudit((curNode.getStartTime() == null || curNode.getStartTime().before(new Date()))
 166:                         && (curNode.getEndTime() == null || curNode.getEndTime().after(new Date())));
 167:                 userBo.setFeeAmount(curNode.getFeeAmount());
 168:             }
 169: 
 170:             if (process.getOperateUser() != null && process.getProcessStatus() != 1) {
 171:                 // 本轮批量解析的结果：候选人、展示名、组内成员明细都从同一份结果取，保证单条与批量同口径
 172:                 OperateUserResolved resolved = resolvedMap.get(process.getId());
 173:                 if (resolved != null) {
 174:                     if (CollUtil.isNotEmpty(resolved.getUserIds())) {
 175:                         userBo.setUserIds(resolved.getUserIds());
 176:                     }
 177:                     if (CommonUtil.isNotBlank(resolved.getDisplayName())) {
 178:                         userBo.setName(resolved.getDisplayName());
 179:                     }
 180:                     if (CollUtil.isNotEmpty(resolved.getGroupUsers())) {
 181:                         userBo.setGroupUsers(resolved.getGroupUsers());
 182:                     }
 183:                     // 已处理人只保留仍在当前候选人内的人（成员被移出用户组/部门后不再显示）
 184:                     if (CollUtil.isNotEmpty(userBo.getLogOperateUserIds()) && CollUtil.isNotEmpty(userBo.getUserIds())) {
 185:                         userBo.getLogOperateUserIds().removeIf(e -> !userBo.getUserIds().contains(e));
 186:                     }
 187:                 }
 188:             }
 189: 
 190:             operateUserInfoMap.put(process.getId(), userBo);
 191:         }
 192:         return operateUserInfoMap;
 193:     }
```

### [6] role=component depth=5 class=com.shy.db.service.support.ProcessInstanceSupport sig=findByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L96-L104 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
```java
  96:     /**
  97:      * 按 id 集合查流程（限定协会与未删除）
  98:      */
  99:     public List<XhyProcess> findByIds(Integer shId, List<Long> processIds) {
 100:         ZPExample example = new ZPExample(XhyProcess.class);
 101:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
 102:                 .andIn("id", processIds);
 103:         return processMapper.selectByExample(example);
 104:     }
```

### [7] role=service depth=5 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findNodesByTemplateIdsAndNodeType(java.lang.Integer,java.util.List,java.lang.String) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1421-L1430 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
```java
1421:     @Override
1422:     public List<XhyProcessNode> findNodesByTemplateIdsAndNodeType(Integer shId, List<Integer> processTemplateIds, String nodeType) {
1423:         ZPExample example = new ZPExample(XhyProcessNode.class);
1424:         Example.Criteria criteria = example.and().andEqualTo("shId", shId).andIn("templateId", processTemplateIds)
1425:                 .andEqualTo("deleted", false);
1426:         if(CommonUtil.isNotBlank(nodeType)){
1427:             criteria.andEqualTo("type", nodeType);
1428:         }
1429:         return processNodeMapper.selectByExample(example);
1430:     }
```

### [8] role=service depth=5 class=com.shy.db.service.impl.ProcessOperateUserServiceImpl sig=buildOperateUserContext(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L208-L223 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
```java
 208:     /**
 209:      * 构造操作人解析上下文：展示路径手上有流程实例与当前节点，直接带上；
 210:      * 节点为空（历史数据找不到节点）时只带 nodeId，由解析器按需处理。
 211:      */
 212:     private OperateUserContext buildOperateUserContext(XhyProcess process, XhyProcessNode node) {
 213:         return OperateUserContext.builder()
 214:                 .shId(process.getShId())
 215:                 .processId(process.getId())
 216:                 .nodeId(node == null ? process.getNodeId() : node.getId())
 217:                 .applyUserId(process.getApplyUser())
 218:                 .operateUser(process.getOperateUser())
 219:                 .operateUserType(process.getOperateUserType())
 220:                 .process(process)
 221:                 .node(node)
 222:                 .build();
 223:     }
```

### [9] role=component depth=5 class=com.shy.db.process.operator.OperateUserResolverRegistry sig=resolveBatch(java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L78-L111 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
```java
  78:     /**
  79:      * 批量解析：按类型分组后交给对应实现预取，避免列表页逐行查库。
  80:      * 未知类型按「无人」处理，只按类型打一次 warn（不逐行刷日志）。
  81:      */
  82:     public Map<Long, OperateUserResolved> resolveBatch(List<OperateUserContext> ctxList) {
  83:         Map<Long, OperateUserResolved> result = new HashMap<>(16);
  84:         if (CollUtil.isEmpty(ctxList)) {
  85:             return result;
  86:         }
  87:         // 保持顺序分组，日志与结果稳定；空类型统一归到空串键上，便于只 warn 一次
  88:         Map<String, List<OperateUserContext>> grouped = new LinkedHashMap<>();
  89:         for (OperateUserContext ctx : ctxList) {
  90:             if (ctx == null || ctx.getProcessId() == null) {
  91:                 continue;
  92:             }
  93:             String type = ctx.getOperateUserType() == null ? "" : ctx.getOperateUserType();
  94:             grouped.computeIfAbsent(type, key -> new ArrayList<>()).add(ctx);
  95:         }
  96:         for (Map.Entry<String, List<OperateUserContext>> entry : grouped.entrySet()) {
  97:             OperateUserResolver resolver = resolverMap.get(entry.getKey());
  98:             if (resolver == null) {
  99:                 warnUnknownType(entry.getValue().get(0));
 100:                 for (OperateUserContext ctx : entry.getValue()) {
 101:                     result.put(ctx.getProcessId(), OperateUserResolved.empty());
 102:                 }
 103:                 continue;
 104:             }
 105:             Map<Long, OperateUserResolved> resolvedMap = resolver.resolveBatch(entry.getValue());
 106:             if (resolvedMap != null) {
 107:                 result.putAll(resolvedMap);
 108:             }
 109:         }
 110:         return result;
 111:     }
```

### [10] role=service depth=5 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=transNode(com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1411 incomingBranch=L153 if (curNode.getPassId() != null && curNode.getPassId() > 0 && curNodeMap.containsKey(curNode.getPassId()...)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [11] role=component depth=6 class=com.shy.db.process.operator.OperateUserResolverRegistry sig=warnUnknownType(com.shy.db.process.operator.OperateUserContext) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L146-L149 incomingBranch=L98 if (resolver == null)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [12] role=other depth=6 class=com.shy.db.process.operator.OperateUserResolved sig=empty() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolved.java#L27-L30 incomingBranch=L98 if (resolver == null)
```java
  27:     /** 无人可解析：通知不发、展示不显示、权限拒绝 */
  28:     public static OperateUserResolved empty() {
  29:         return new OperateUserResolved();
  30:     }
```

### [13] role=component depth=6 class=com.shy.db.process.operator.resolver.ApplyUserResolver sig=resolveBatch(java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/resolver/ApplyUserResolver.java#L53-L77 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [14] role=other depth=7 class=com.shy.db.process.operator.OperateUserContext sig=resolveApplyUserId() file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserContext.java#L46-L54 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [15] role=service depth=7 class=com.shy.db.service.impl.UserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [16] role=service depth=8 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69 incomingBranch=L388 if (CollUtil.isNotEmpty(processIds))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
