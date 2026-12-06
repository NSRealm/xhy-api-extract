# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ff5db3cab3a4e88c`
- routeId: `ff5db3cab3a4e88c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/server/process/declareProcessLogs`
- resolvedPath: `/server/process/declareProcessLogs`
- controller: `ProcessServer`
- handlerSignature: `com.shy.server.ProcessServer#declareProcessLogs(com.shy.common.process.dto.ProcessIdsQueryDto,java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/server/ProcessServer.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| queryDto | body | com.shy.common.process.dto.ProcessIdsQueryDto | True |  |  |
| page | queryOrForm | java.lang.Integer | True |  |  |
| size | queryOrForm | java.lang.Integer | True |  |  |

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
- tablesRead: xhy_company, xhy_process_log, xhy_process_node, xhy_user
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_process_log | operation=processLogMapper.findByProcessIds(shId,processIds,null,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L86-109 | dynamicTags=foreach/if
- #2 | kind=read | sqlOp=SELECT | table=xhy_user | operation=processLogMapper.findByProcessIds(shId,processIds,null,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L86-109 | dynamicTags=foreach/if
- #3 | kind=read | sqlOp=SELECT | table=xhy_process_node | operation=processLogMapper.findByProcessIds(shId,processIds,null,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L86-109 | dynamicTags=foreach/if
- #4 | kind=read | sqlOp=SELECT | table=xhy_company | operation=processLogMapper.findByProcessIds(shId,processIds,null,null) | callSite=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L171 | xmlEvidence=xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L86-109 | dynamicTags=foreach/if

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

### [1] role=controller depth=0 class=com.shy.server.ProcessServer sig=declareProcessLogs(com.shy.common.process.dto.ProcessIdsQueryDto,java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/server/ProcessServer.java#L294-L297 incomingBranch=None
```java
 294:     @PostMapping("declareProcessLogs")
 295:     public PageResult<ProcessLogVo> declareProcessLogs(@RequestBody ProcessIdsQueryDto queryDto, @RequestParam Integer page, @RequestParam Integer size){
 296:         return processService.getLogsByProcessIds(queryDto.getShId(), queryDto.getProcessIds(), page, size);
 297:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ProcessServiceImpl sig=getLogsByProcessIds(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L198-L201 incomingBranch=None
```java
 198:     @Override
 199:     public PageResult<ProcessLogVo> getLogsByProcessIds(Integer shId, List<Long> processIds, Integer page, Integer size) {
 200:         return processLogService.getLogsByProcessIds(shId, processIds, page, size);
 201:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.ProcessLogServiceImpl sig=getLogsByProcessIds(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessLogServiceImpl.java#L168-L181 incomingBranch=None
```java
 168:     @Override
 169:     public PageResult<ProcessLogVo> getLogsByProcessIds(Integer shId, List<Long> processIds, Integer page, Integer size) {
 170:         PageHelper.startPage(page, size);
 171:         List<XhyProcessLog> logList = processLogMapper.findByProcessIds(shId, processIds, null, null);
 172:         List<ProcessLogVo> logVoList = logList.stream().map(e -> {
 173:             ProcessLogVo vo = new ProcessLogVo();
 174:             BeanUtils.copyProperties(e, vo);
 175:             return vo;
 176:         }).collect(Collectors.toList());
 177:         PageResult<ProcessLogVo> pageResult = new PageResult<>();
 178:         pageResult.setTotal(((int) PageInfo.of(logList).getTotal()));
 179:         pageResult.setList(logVoList);
 180:         return pageResult;
 181:     }
```
