# `POST /mms/declaration/setDeclareResult` — 设置评审结果

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `fabbb9116caad02c` |
| 声明路径模板 | `/mms/declaration/setDeclareResult` |
| 解析后路径 | `/mms/declaration/setDeclareResult` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsProjectDecController#setDeclareResult(java.util.List,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.lang.Boolean>` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L288-L297` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：18） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `recordIds` | `java.util.List<java.lang.Long>` | 是 | - |  |
| `queryOrForm` | `typeId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `nodeId` | `java.lang.Long` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 0
    },
    "errmsg": {
      "const": "成功"
    },
    "data": {
      "type": [
        "boolean",
        "null"
      ]
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<java.lang.Boolean>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /mms/declaration/setDeclareResult 用于批量设置申报记录的全局评审结果（nodeId 为空时更新 xhy_project_declare_record）或节点评审结果（nodeId 非空时校验结果类型并批量新增/更新 xhy_project_declaration_result_log）；更新成功且存在有效 shId 时，同步将关联投票记录（xhy_declare_vote_record_ref）和差额选举候选记录（xhy_declare_election_subject_ref）标记为结果已变更并补充原结果快照。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 经过 Bearer 认证、请求体缓存/签名校验及空白串转 null 参数解析后进入控制器 | 接收 POST /mms/declaration/setDeclareResult 请求，绑定 recordIds、typeId、nodeId 并委托 projectDeclarationService.setDeclareResult 执行，最终包装为 ApiResult.ok(...) 返回 | MmsProjectDecController#setDeclareResult, ProjectDeclarationServiceImpl#setDeclareResult | 进入业务方法并返回 HTTP 200（businessCode 0）布尔结果 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L288-L297` |
| 2 | CollUtil.isEmpty(recordIds) \|\| typeId == null | 校验 recordIds 是否为空或 typeId 是否为 null | recordIds, typeId | 立即返回 false，结束执行 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3976-L3978` |
| 3 | recordIds 非空且 typeId != null | 调用 projectDeclareRecordDao.findByIds(recordIds) 查询申报记录并提取首个非空租户标识 shId | xhy_project_declare_record | 得到 shId（可能为 null） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3979-L3980` |
| 4 | recordIds 非空且 typeId != null | 调用 loadCurrentVoteResults(recordIds, nodeId) 加载修改前评审结果映射：若 nodeId != null 先查节点日志表及结果类型表写入 currentResults，再查询全局申报记录表及结果类型表并用 putIfAbsent 补全 | xhy_project_declaration_result_log, xhy_project_declare_record, xhy_project_declaration_result_type | 获得 recordId -> XhyProjectDeclarationResultTypeBo 的 currentResults 快照映射 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3981`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3994-L4002`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L135-L174` |
| 5 | nodeId == null（设置全局评审结果） | 调用 projectDeclareRecordDao.updateResultType(recordIds, typeId)，按 id IN recordIds AND deleted = 0 更新 xhy_project_declare_record 的 resultTypeId | xhy_project_declare_record | 更新 xhy_project_declare_record，返回布尔值 updated | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3983-L3984`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L478-L487` |
| 6 | nodeId != null（设置节点评审结果） | 调用 declarationResultLogDao.setDeclareResult(recordIds, typeId, nodeId)：先查 xhy_project_declaration_result_type 校验 typeId 是否存在（不存在则抛出 ValidateException）；再查询 xhy_project_declaration_result_log 已有日志，按 recordId 区分新增与更新并分别调用 batchInsert（saveBatch）与 batchUpdate（updateBatchById）持久化到 xhy_project_declaration_result_log | xhy_project_declaration_result_type, xhy_project_declaration_result_log | 若 typeBo == null 抛出 ValidateException（HTTP 200，businessCode 447）；否则完成 xhy_project_declaration_result_log 新增/更新并置 updated = true | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3985-L3987`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L64-L100`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L31-L47`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L68-L74`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L76-L82` |
| 7 | updated == true && shId != null | 调用 markVoteResultsModified：当 nodeId != null 时先查 xhy_project_node_vote 提取 voteGroupIds（voteType=1）与 electionIds（voteType=2）；随后调用 declareVoteRecordRefDao.markResultModified 查询 xhy_declare_vote_record_ref，为结果未记录快照的条目补填 currentResults 快照并置 resultModified = true，然后调用 batchUpdate 更新 xhy_declare_vote_record_ref | xhy_project_node_vote, xhy_declare_vote_record_ref | 若 voteGroupIds 非空（或 nodeId == null）且命中投票记录，则更新 xhy_declare_vote_record_ref 的快照与 resultModified 标记 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3988-L3990`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4004-L4018`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4035-L4041`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L104-L140` |
| 8 | updated == true && shId != null 且 !(CollUtil.isEmpty(recordIds) \|\| (nodeId != null && CollUtil.isEmpty(electionIds))) | 构造 LambdaUpdateWrapper（sh_id = shId、record_id IN recordIds、deleted = false，且 nodeId != null 时附加 election_id IN electionIds），调用 electionSubjectRefMapper.update 将 xhy_declare_election_subject_ref 的 resultModified 置为 true，随后返回 updated | xhy_declare_election_subject_ref | 更新 xhy_declare_election_subject_ref 的 result_modified 字段并向调用方返回 updated | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4020-L4033`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3991` |

### 5.2 副作用汇总

- **db_write** `xhy_project_declare_record`：当 nodeId == null 且 recordIds 非空、typeId != null 时，按 id IN recordIds AND deleted = 0 更新 xhy_project_declare_record 表的 result_type_id 字段为 typeId。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3983-L3984`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L478-L487`）
- **db_write** `xhy_project_declaration_result_log`：当 nodeId != null 且 recordIds 非空、typeId 对应的评审结果类型存在时，对 xhy_project_declaration_result_log 执行分批（每批 1000）批量插入新增记录（saveBatch）或按主键批量更新已有记录的 result_type_id（updateBatchById）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3985-L3987`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L92-L97`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L68-L74`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L76-L82`）
- **db_write** `xhy_declare_vote_record_ref`：当 updated == true && shId != null 且命中记录存在（且若指定 nodeId 时对应 voteType=1 的 voteGroupIds 非空）时，将 xhy_declare_vote_record_ref 中对应记录的 resultModified 置为 true，并在 resultTypeIdSnapshot 为空时补填修改前结果类型快照，随后调用 batchUpdate 批量更新。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3988-L3990`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L104-L140`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L76-L82`）
- **db_write** `xhy_declare_election_subject_ref`：当 updated == true && shId != null 且未触发 (nodeId != null && electionIds 为空) 时，通过 electionSubjectRefMapper.update 将 xhy_declare_election_subject_ref 中匹配记录的 result_modified 更新为 true。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3988-L3990`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4020-L4032`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 recordIds 或 typeId → Spring MVC 参数绑定抛出 MissingServletRequestParameterException，由 GlobeExceptionHandler 转换为 HTTP 200、businessCode 443。（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L294-L295`）
- 请求参数类型转换或校验失败（如 recordIds/typeId/nodeId 类型不匹配） → 抛出 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 转换为 HTTP 200、businessCode 445。（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L294-L295`）
- recordIds 为空集合（或 null）或 typeId == null（含非 String @RequestParam 传入空白串被转 null 的情况） → 不执行任何数据库操作，直接返回 ApiResult.ok(false)（HTTP 200、businessCode 0）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3976-L3978`）
- nodeId != null 且 resultTypeDao.findById(typeId) 返回 null（评审结果类型不存在） → AssertUtils.error 抛出 cn.hutool.core.exceptions.ValidateException（提示“评审结果类型不存在！请检查提交内容”），返回 HTTP 200、businessCode 447。（`xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L66-L67`）
- nodeId != null 且同 (recordId, nodeId) 在 xhy_project_declaration_result_log 中存在多条记录 → Collectors.toMap 使用 (a, b) -> a 合并策略，仅取第一条记录进行更新，其余历史记录不会被更新。（`xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L69-L70`）
- 未查到有效 shId（shId == null）或 updated == false → 跳过 markVoteResultsModified，不修改 xhy_declare_vote_record_ref 与 xhy_declare_election_subject_ref。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3979-L3990`）
- markVoteResultsModified 中 nodeId != null 且按 nodeId 查询不到有效投票组（voteGroupIds 为空）或选举（electionIds 为空） → 对应分支提前 return，跳过 xhy_declare_vote_record_ref 或 xhy_declare_election_subject_ref 的更新。（`xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L119-L124`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4020-L4022`）

### 5.4 静态不可判定 / 待核实项

- 未见显式事务注解或事务配置（staticFacts.transactions 为空），多表写操作（xhy_project_declare_record / xhy_project_declaration_result_log、xhy_declare_vote_record_ref、xhy_declare_election_subject_ref）在部分失败时的事务原子性与回滚行为无法从当前切片确认。
- 下层方法 projectDeclareRecordDao.findByIds、resultTypeDao.findById、projectDeclarationResultTypeDao.findByIds、XhyProjectDeclarationResultLogDaoImpl#fillResultTypeName 及 XhyProjectDeclarationResultLogBo#create/update 的具体实现（如逻辑删除条件、审计字段填充、排序规则）未在源码切片中展开。
- 请求切面规则（tenant.dev-inner-access-auth、auth.bearer-token、body.request-body-cache、sign.request-signature、param.blank-non-string-null、mybatis.slow-sql-log）的具体开关、白名单及阈值依赖外部配置与公共模块实现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.findByIds(recordIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3979` |
| `write` (DML) | `xhy_project_declare_record` | L3983 if (nodeId == null) | `update(record,wrapper)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L486` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | L3983 else !(nodeId == null) | `resultTypeDao.findById(typeId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L66` |
| `write` (DML) | `xhy_declare_election_subject_ref` | L3988 if (updated && shId != null) | `electionSubjectRefMapper.update(update,wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4032` |
| `read` (SELECT) | `xhy_project_declare_record` | L140 if (nodeId == null) | `recordDao.findByIds(recordIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L141` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | L140 if (nodeId == null) | `projectDeclarationResultTypeDao.findByIds(typeIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L143` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | L3996 if (nodeId != null) | `projectDeclarationResultTypeDao.findByIds(resultTypeIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L160` |
| `write` (DML) | `xhy_project_declaration_result_log` | L70 if (CommonUtil.collectionIsNotNull(list)) | `saveBatch(poList,1000)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L72` |
| `write` (DML) | `xhy_project_declaration_result_log` | L78 if (CommonUtil.collectionIsNotNull(list)) | `updateBatchById(poList,1000)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L80` |
| `read` (SELECT) | `xhy_project_node_vote` | L4009 if (nodeId != null) | `nodeVoteDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4036` |
| `read` (SELECT) | `xhy_project_node_vote` | L4009 if (nodeId != null) | `nodeVoteDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4040` |
| `read` (SELECT) | `xhy_declare_vote_record_ref` | L3988 if (updated && shId != null) | `list(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L127` |
| `read` (SELECT) | `xhy_project_declaration_result_log` | L3983 else !(nodeId == null) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | L3983 else !(nodeId == null) | `resultTypeDao.findByIds(resultTypeIds)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L57` |
| `write` (DML) | `xhy_declare_vote_record_ref` | L78 if (CommonUtil.collectionIsNotNull(list)) | `updateBatchById(poList,1000)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L80` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3983 else !(nodeId == null) | `AssertUtils.error(typeBo == null,"评审结果类型不存在！请检查提交内容")` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L67` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsProjectDecController#setDeclareResult(java.util.List,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L288-L297`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#setDeclareResult(java.util.List,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3974-L3992`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#loadCurrentVoteResults(java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3994-L4002`
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#updateResultType(java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L478-L487`（条件：`L3983 if (nodeId == null)`）
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclarationResultLogDaoImpl#setDeclareResult(java.util.List,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L64-L100`（条件：`L3983 else !(nodeId == null)`）
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#markVoteResultsModified(java.lang.Integer,java.util.List,java.util.Map,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4004-L4033`（条件：`L3988 if (updated && shId != null)`）
- `[L3 service]` `com.declare.service.impl.ProjectResultTypeServiceImpl#getRelResultType(java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L130-L174`（条件：`L3996 if (nodeId != null)`）
- `[L3 service]` `com.declare.service.impl.ProjectResultTypeServiceImpl#getRelResultType(java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L130-L174`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclarationResultLogDaoImpl#getResultLogs(java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L31-L47`（条件：`L3983 else !(nodeId == null)`）
- `[L3 dao]` `com.declare.entity.common.XhyBaseDaoImpl#batchInsert(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L68-L74`（条件：`L92 if (CollUtil.isNotEmpty(adds))`）
- `[L3 dao]` `com.declare.entity.common.XhyBaseDaoImpl#batchUpdate(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L76-L82`（条件：`L95 if (CollUtil.isNotEmpty(updates))`）
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getNodeVotes(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4035-L4041`（条件：`L4009 if (nodeId != null)`）
- `[L3 service]` `com.declare.dao.impl.XhyDeclareVoteRecordRefDaoImpl#markResultModified(java.lang.Integer,java.util.List,java.util.Map,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L104-L140`（条件：`L3988 if (updated && shId != null)`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclarationResultLogDaoImpl#getResultLogs(java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L31-L47`（条件：`L3996 if (nodeId != null)`）
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`（条件：`L3983 else !(nodeId == null)`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclarationResultLogDaoImpl#fillResultTypeName(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L49-L62`（条件：`L3983 else !(nodeId == null)`）
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`（条件：`L3988 if (updated && shId != null)`）
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#batchUpdate(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L76-L82`（条件：`L3988 if (updated && shId != null)`）
