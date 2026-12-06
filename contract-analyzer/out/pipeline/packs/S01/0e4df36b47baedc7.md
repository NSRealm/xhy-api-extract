# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::0e4df36b47baedc7`
- routeId: `0e4df36b47baedc7`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: POST
- declaredPath: `/server/process/getGroupUsersByGroupIds`
- resolvedPath: `/server/process/getGroupUsersByGroupIds`
- controller: `ProcessServer`
- handlerSignature: `com.shy.server.ProcessServer#getGroupUsersByGroupIds(com.shy.common.process.dto.ProcessIdsQueryDto)`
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
| queryDto | body | com.shy.common.process.dto.ProcessIdsQueryDto | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 |  | json | application/json |  |

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_process_group, xhy_process_group_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_process_group_user | operation=groupUserMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1066 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_process_group | operation=groupMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L336 | via=SelectByExampleMapper.selectByExample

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
- （无）

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.server.ProcessServer sig=getGroupUsersByGroupIds(com.shy.common.process.dto.ProcessIdsQueryDto) file=xhy-api/src/main/java/com/shy/server/ProcessServer.java#L153-L156 incomingBranch=None
```java
 153:     @PostMapping("/getGroupUsersByGroupIds")
 154:     List<ProcessGroupUserDto> getGroupUsersByGroupIds(@RequestBody ProcessIdsQueryDto queryDto){
 155:         return processTemplateService.getGroupUsersByGroupIds(queryDto.getShId(), queryDto.getGroupIds());
 156:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getGroupUsersByGroupIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1055-L1085 incomingBranch=None
```java
1055:     @Override
1056:     public List<ProcessGroupUserDto> getGroupUsersByGroupIds(Integer shId, List<Long> groupIds) {
1057:         if (CollUtil.isEmpty(groupIds)) {
1058:             return Collections.emptyList();
1059:         }
1060:         List<XhyProcessGroup> groupList = getGroupByIds(groupIds);
1061:         Map<Long, XhyProcessGroup> groupMap = groupList.stream().collect(Collectors.toMap(XhyProcessGroup::getId, e -> e));
1062: 
1063:         ZPExample example = new ZPExample(XhyProcessGroupUser.class);
1064:         example.or().andEqualTo("shId", shId).andIn("groupId", groupIds)
1065:                 .andEqualTo("deleted", 0);
1066:         List<XhyProcessGroupUser> groupUsers = groupUserMapper.selectByExample(example);
1067:         List<Long> userIds = groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).distinct().collect(Collectors.toList());
1068:         Map<Long, XhyUser> userMap = userService.getByIds(userIds);
1069: 
1070:         return groupUsers.stream().map(e -> {
1071:             XhyProcessGroup group = groupMap.getOrDefault(e.getGroupId(), new XhyProcessGroup());
1072:             ProcessGroupUserDto groupUser = new ProcessGroupUserDto();
1073:             XhyUser user = userMap.getOrDefault(e.getSubjectId(), new XhyUser());
1074:             groupUser.setIsChecker(e.getIsChecker());
1075:             groupUser.setIsLeader(e.getIsLeader());
1076:             groupUser.setUserId(e.getSubjectId());
1077:             groupUser.setUsername(user.getUsername());
1078:             groupUser.setCompanyName(user.getCompanyName());
1079:             groupUser.setMobile(user.getMobile());
1080:             groupUser.setGroupId(e.getGroupId());
1081:             groupUser.setGroupName(group.getGroupName());
1082:             groupUser.setTemporary(group.getTemporary());
1083:             return groupUser;
1084:         }).collect(Collectors.toList());
1085:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessTemplateServiceImpl sig=getGroupByIds(java.util.List) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L332-L337 incomingBranch=None
```java
 332:     @Override
 333:     public List<XhyProcessGroup> getGroupByIds(List<Long> groupIds){
 334:         ZPExample example = new ZPExample(XhyProcessGroup.class);
 335:         example.and().andIn("id", groupIds).andEqualTo("deleted", false);
 336:         return groupMapper.selectByExample(example);
 337:     }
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
