# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::3d53e75a4abcdf0d`
- routeId: `3d53e75a4abcdf0d`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/server/process/existExpertTeams`
- resolvedPath: `/server/process/existExpertTeams`
- controller: `ProcessServer`
- handlerSignature: `com.shy.server.ProcessServer#existExpertTeams(java.lang.Integer,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/ProcessServer.java`
- handlerSummary: 获取工作组内的评审小组
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | query | java.lang.Integer | True |  |  |
| expertGroupId | query | java.lang.Long | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
证据：
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_process_group, xhy_process_group_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_process_group | operation=groupMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L993 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_process_group_user | operation=groupUserMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L329 | via=SelectByExampleMapper.selectByExample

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
- 443, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.ProcessServer sig=existExpertTeams(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/server/ProcessServer.java#L115-L119 incomingBranch=None
```java
 115:     @GetMapping("/existExpertTeams")
 116:     @Operation(summary = "获取工作组内的评审小组")
 117:     public List<ProcessGroupDto> existExpertTeams(@RequestParam Integer shId, @RequestParam Long expertGroupId){
 118:         return processTemplateService.existExpertGroups(shId,expertGroupId);
 119:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=existExpertGroups(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L988-L1022 incomingBranch=None
```java
 988:     @Override
 989:     public List<ProcessGroupDto> existExpertGroups(Integer shId, Long expertGroupId) {
 990:         ZPExample example = new ZPExample(XhyProcessGroup.class);
 991:         example.and().andEqualTo("shId", shId).andEqualTo("expertGroupId", expertGroupId)
 992:                 .andEqualTo("temporary", false).andEqualTo("deleted", 0);
 993:         List<XhyProcessGroup> groups = groupMapper.selectByExample(example);
 994:         if (CollUtil.isEmpty(groups)) {
 995:             return null;
 996:         }
 997:         List<Long> groupIds = groups.stream().map(XhyProcessGroup::getId).collect(Collectors.toList());
 998:         List<XhyProcessGroupUser> groupUsers = findByGroupIds(shId, groupIds);
 999:         List<Long> userIds = groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).distinct().collect(Collectors.toList());
1000:         Map<Long, XhyUser> userMap = userService.getByIds(userIds);
1001:         Map<Long, List<XhyProcessGroupUser>> groupUserMap = groupUsers.stream().collect(Collectors.groupingBy(XhyProcessGroupUser::getGroupId));
1002:         return groups.stream().map(e -> {
1003:             ProcessGroupDto processGroupDto = new ProcessGroupDto();
1004:             processGroupDto.setGroupId(e.getId());
1005:             processGroupDto.setShId(e.getShId());
1006:             processGroupDto.setGroupName(e.getGroupName());
1007:             List<XhyProcessGroupUser> groupUserList = groupUserMap.getOrDefault(e.getId(), new ArrayList<>());
1008:             List<ProcessGroupUserDto> userList = groupUserList.stream().map(g -> {
1009:                 ProcessGroupUserDto groupUser = new ProcessGroupUserDto();
1010:                 groupUser.setUserId(g.getSubjectId());
1011:                 groupUser.setIsChecker(g.getIsChecker());
1012:                 groupUser.setIsLeader(g.getIsLeader());
1013:                 XhyUser user = userMap.getOrDefault(g.getSubjectId(), new XhyUser());
1014:                 groupUser.setUsername(user.getUsername());
1015:                 groupUser.setCompanyName(user.getCompanyName());
1016:                 groupUser.setMobile(user.getMobile());
1017:                 return groupUser;
1018:             }).collect(Collectors.toList());
1019:             processGroupDto.setUsers(userList);
1020:             return processGroupDto;
1021:         }).collect(Collectors.toList());
1022:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=findByGroupIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L324-L330 incomingBranch=None
```java
 324:     @Override
 325:     public List<XhyProcessGroupUser> findByGroupIds(Integer shId, List<Long> groupIds){
 326:         ZPExample example = new ZPExample(XhyProcessGroupUser.class);
 327:         example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
 328:                 .andIn("groupId", groupIds);
 329:         return groupUserMapper.selectByExample(example);
 330:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.UserServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126 incomingBranch=None
```java
 123:     @Override
 124:     public Map<Long, XhyUser> getByIds(List<Long> userIds) {
 125:         return userQueryService.getByIds(userIds);
 126:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69 incomingBranch=None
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
