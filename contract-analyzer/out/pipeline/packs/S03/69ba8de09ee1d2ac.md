# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::69ba8de09ee1d2ac`
- routeId: `69ba8de09ee1d2ac`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/minaAdmin/process/getMemberApplyNodes`
- resolvedPath: `/minaAdmin/process/getMemberApplyNodes`
- controller: `MinaAdminProcessController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaAdminProcessController#getNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java`
- handlerSummary: 入会申请流程节点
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
| memberType | query | java.lang.Integer | False | 1 |  |
| applyType | query | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_global_process_config, xhy_process_node
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_global_process_config | operation=processConfigMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processNodeMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374 | via=SelectByExampleMapper.selectByExample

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
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaAdminProcessController sig=getNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminProcessController.java#L125-L130 incomingBranch=None
```java
 125:     @GetMapping("/getMemberApplyNodes")
 126:     @Operation(summary = "入会申请流程节点")
 127:     public Object getNodesByTemplateId(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer memberType, @RequestParam Integer applyType) {
 128:         List<ProcessNodeBo> list = processTemplateService.getMemberApplyNodes(shId, memberType, applyType);
 129:         return ResponseUtil.ok(list);
 130:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getMemberApplyNodes(java.lang.Integer,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L713-L717 incomingBranch=None
```java
 713:     @Override
 714:     public List<ProcessNodeBo> getMemberApplyNodes(Integer shId, Integer memberType, Integer applyType) {
 715:         XhyGlobalProcessConfig processConfig = getProcessConfig(shId);
 716:         return getNodesByTemplateId(shId, processConfig.applyTemplate(applyType, memberType), null);
 717:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getProcessConfig(java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042 incomingBranch=None
```java
1039:     @Override
1040:     public XhyGlobalProcessConfig getProcessConfig(Integer shId) {
1041:         return processConfigMapper.selectByPrimaryKey(shId);
1042:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1432-L1440 incomingBranch=None
```java
1432:     @Override
1433:     public List<ProcessNodeBo> getNodesByTemplateId(Integer shId, Integer templateId, List<String> nodeTypes) {
1434:         List<XhyProcessNode> processNodes = findNodesByTemplateId(shId, templateId, true, nodeTypes);
1435:         List<ProcessNodeBo> processNodeBos = new ArrayList<>();
1436:         if(CommonUtil.collectionIsNotNull(processNodes)){
1437:             processNodeBos = transNode(processNodes);
1438:         }
1439:         return processNodeBos;
1440:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1362-L1375 incomingBranch=None
```java
1362:     @Override
1363:     public List<XhyProcessNode> findNodesByTemplateId(Integer shId, Integer processTemplateId, Boolean onShow, List<String> nodeTypes) {
1364:         ZPExample example = new ZPExample(XhyProcessNode.class);
1365:         Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
1366:                 .andEqualTo("templateId", processTemplateId);
1367:         if(onShow != null){
1368:             criteria.andEqualTo("onShow", onShow);
1369:         }
1370:         if(CollUtil.isNotEmpty(nodeTypes)){
1371:             criteria.andIn("type", nodeTypes);
1372:         }
1373:         example.setOrderByClause(" sort_order ");
1374:         return processNodeMapper.selectByExample(example);
1375:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=transNode(java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1377-L1384 incomingBranch=L1436 if (CommonUtil.collectionIsNotNull(processNodes))
```java
1377:     @Override
1378:     public List<ProcessNodeBo> transNode(List<XhyProcessNode> nodeList) {
1379:         List<ProcessNodeBo> result = new ArrayList<>();
1380:         for(XhyProcessNode item : nodeList){
1381:             result.add(transNode(item));
1382:         }
1383:         return result;
1384:     }
```

### [7] role=service depth=4 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=transNode(com.shy.db.entity.XhyProcessNode) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1411 incomingBranch=L1436 if (CommonUtil.collectionIsNotNull(processNodes))
```java
1386:     @Override
1387:     public ProcessNodeBo transNode(XhyProcessNode node) {
1388:         ProcessNodeBo nodeBo = new ProcessNodeBo();
1389:         BeanUtils.copyProperties(node, nodeBo);
1390:         nodeBo.setId(node.getId());
1391:         if(node.getRejectId() != null){
1392:             nodeBo.setRejectId(node.getRejectId());
1393:         }
1394:         if(node.getPassId() != null){
1395:             nodeBo.setPassId(node.getPassId());
1396:         }
1397: 
1398:         if(node.getOperateUserId() != null){
1399:             ProcessUserBo processUserBo = new ProcessUserBo();
1400:             processUserBo.setId(node.getOperateUserId());
1401:             processUserBo.setType(node.getOperateUserType());
1402:             processUserBo.setName(node.getOperateUserName());
1403:             nodeBo.setApprovers(Lists.newArrayList(processUserBo));
1404:         }
1405: 
1406:         if(CommonUtil.isNotBlank(node.getOperateUserSelect())){
1407:             nodeBo.setOperatorId(Lists.newArrayList(node.getOperateUserSelect().split(",")));
1408:         }
1409: 
1410:         return nodeBo;
1411:     }
```
