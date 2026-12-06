# `POST /mms/declaration/expert/expertReview/updateRoundResult` — 更新专家会审轮次评审结果（不关闭轮次）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `de2e9000ce7dffa3` |
| 声明路径模板 | `/mms/declaration/expert/expertReview/updateRoundResult` |
| 解析后路径 | `/mms/declaration/expert/expertReview/updateRoundResult` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsExpertReviewController#updateRoundResult(java.lang.Integer,java.util.List,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L145-L152` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |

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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `roundIds` | `java.util.List<java.lang.Long>` | 是 | - |  |
| `queryOrForm` | `resultTypeId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：更新指定专家会审轮次的评审结果类型（不关闭轮次），并同步将关联节点下受影响申报记录对应的投票记录关联（含首次快照补充）与选举对象关联的结果变更标记置为 true。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求通过 Bearer 令牌认证（或开发环境内网免登）、请求体缓存合并及请求签名防重放校验，且必填参数校验通过 | 接收 POST 请求参数 shId、roundIds、resultTypeId，调用 reviewRoundService.updateRoundResultType(shId, roundIds, resultTypeId) | MmsExpertReviewController#updateRoundResult, ExpertReviewRoundServiceImpl#updateRoundResultType | 进入专家会审轮次评审结果更新服务逻辑 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L145-L150` |
| 2 | 无条件执行 | 调用 reviewRoundDao.findByIds(roundIds) 查询当前轮次列表，提取非空去重后的原 resultTypeId 列表并调用 projectResultTypeService.findByIds 查询原评审结果类型并按 ID 映射为 Map | xhy_expert_review_round, xhy_project_declaration_result_type | 读取 xhy_expert_review_round 和 xhy_project_declaration_result_type，得到 currentRounds 与原结果映射 resultTypes | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L479-L483`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L108-L111` |
| 3 | roundIds 非空（batchUpdate 内部判断 CommonUtil.collectionIsNotNull(list)） | 基于 roundIds 构建仅包含 id 与新 resultTypeId 的 XhyExpertReviewRoundBo 列表，调用 reviewRoundDao.batchUpdate(roundList)（非空时通过 updateBatchById 分批更新） | xhy_expert_review_round | 更新表 xhy_expert_review_round 中指定轮次的 resultTypeId（未修改轮次状态） | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L484-L490`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L76-L82`, `xhy-common/src/main/java/com/shy/common/util/CommonUtil.java#L709-L711` |
| 4 | currentRounds 非空且分组后的 nodeId != null 且 recordIds 非空 | 按 nodeId 对 currentRounds 分组，针对每个节点提取 recordIds 与 recordId->原结果类型的映射 currentResults，调用 markVoteResultsModified 并在 nodeId 与 recordIds 均非空时查询未删除的节点投票配置，分离 voteType==1 的 voteGroupIds 与 voteType==2 的 electionIds | xhy_project_node_vote | 读取 xhy_project_node_vote，获得关联的投票组 ID 列表 voteGroupIds 与选举 ID 列表 electionIds | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L491-L524` |
| 5 | nodeId != null 且 recordIds 非空；且在 filteredRecordIds 非空、（若 voteGroupIds 非 null 时）filteredVoteGroupIds 非空且查询结果 refs 非空时执行写入 | 调用 declareVoteRecordRefDao.markResultModified 查询匹配的 xhy_declare_vote_record_ref 记录；若记录非空，则为快照字段 resultTypeIdSnapshot 为空的记录补充原结果类型快照，并将所有匹配记录的 resultModified 设为 true 后调用 batchUpdate 批量更新 | xhy_declare_vote_record_ref | 读取并更新表 xhy_declare_vote_record_ref 的 resultModified 及结果快照字段 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L525`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L104-L140`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L76-L82` |
| 6 | nodeId != null、recordIds 非空且 electionIds 非空 | 构建 resultModified=true 的更新实体，按 shId、recordId in recordIds、electionId in electionIds 及 deleted=false 条件调用 electionSubjectRefMapper.update(update, wrapper) | xhy_declare_election_subject_ref | 更新表 xhy_declare_election_subject_ref 对应选举对象记录的 resultModified=true | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L526-L536` |
| 7 | 上述更新流程正常完成 | Controller 返回 ResponseUtil.ok() | MmsExpertReviewController#updateRoundResult | 返回 HTTP 200、businessCode 0 的成功 JSON 响应 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L150-L151` |

### 5.2 副作用汇总

- **db_write** `xhy_expert_review_round`：按 roundIds 批量更新 xhy_expert_review_round 表记录的 resultTypeId（不关闭轮次），每次最多 1000 条（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L484-L490`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L77-L81`）
- **db_write** `xhy_declare_vote_record_ref`：当 nodeId 非空、recordIds 非空、投票分组过滤条件有效且存在匹配记录时，将 xhy_declare_vote_record_ref 对应记录的 resultModified 置为 true，并在快照字段为空时补充更新前的 resultTypeIdSnapshot 与 resultTypeNameSnapshot（`xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L108-L140`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L77-L81`）
- **db_write** `xhy_declare_election_subject_ref`：当 nodeId 非空、recordIds 非空且对应节点存在 voteType == 2 的选举配置（electionIds 非空）时，更新 xhy_declare_election_subject_ref 中未删除匹配记录的 resultModified 为 true（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L511-L536`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId、roundIds 或 resultTypeId（或非 String 类型 @RequestParam 传入空白串被转为 null 导致缺失） → 触发参数绑定异常处理，返回 HTTP 200、businessCode 443（`xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L147-L149`）
- 请求参数类型转换或校验失败 → 触发参数绑定异常处理，返回 HTTP 200、businessCode 445（`xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L147-L149`）
- 待更新的 roundList 为空集合 → batchUpdate 跳过 updateBatchById 调用，不执行数据库写入（`xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L77-L81`, `xhy-common/src/main/java/com/shy/common/util/CommonUtil.java#L709-L711`）
- 分组后的 nodeId 为 null 或 recordIds 为空，或过滤后的 filteredRecordIds 为空 → 跳过节点投票查询及投票/选举记录结果变更标记（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L511-L513`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L108-L115`）
- voteGroupIds 非 null 但过滤非空去重后的 filteredVoteGroupIds 为空，或查询到的 xhy_declare_vote_record_ref 记录为空 → 直接返回，不更新 xhy_declare_vote_record_ref（`xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L119-L130`）
- nodeVotes 中不存在 voteType == 2 的选举关联（electionIds 为空） → 跳过对 xhy_declare_election_subject_ref 的 resultModified 更新（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L522-L528`）

### 5.4 静态不可判定 / 待核实项

- reviewRoundDao.findByIds 和 projectDeclarationResultTypeDao.findByIds 的内部实现未在源码切片中展开，具体 SQL 过滤条件（如是否包含 deleted 或租户条件）静态无法判定。
- updateRoundResultType 方法及调用链未标注 @Transactional 声明，多表写入（xhy_expert_review_round、xhy_declare_vote_record_ref、xhy_declare_election_subject_ref）在异常时的事务回滚边界静态无法确定。
- 若传入的 roundIds 为空集合或部分 ID 在库中不存在，reviewRoundDao.findByIds 对空入参的处理及新旧数据不一致时的行为未在切片中完全体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `reviewRoundDao.findByIds(roundIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L479` |
| `write` (DML) | `xhy_expert_review_round` | 无条件 | `reviewRoundDao.batchUpdate(roundList)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L490` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | 无条件 | `projectDeclarationResultTypeDao.findByIds(ids)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L110` |
| `read` (SELECT) | `xhy_project_node_vote` | 无条件 | `nodeVoteDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L514` |
| `read` (SELECT) | `xhy_project_node_vote` | 无条件 | `nodeVoteDao.selectList(nodeVoteWrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L518` |
| `write` (DML) | `xhy_declare_election_subject_ref` | 无条件 | `electionSubjectRefMapper.update(update,wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L536` |
| `read` (SELECT) | `xhy_declare_vote_record_ref` | 无条件 | `list(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L127` |
| `write` (DML) | `xhy_declare_vote_record_ref` | L78 if (CommonUtil.collectionIsNotNull(list)) | `updateBatchById(poList,1000)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L80` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsExpertReviewController#updateRoundResult(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L145-L152`
- `[L1 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#updateRoundResultType(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L477-L506`
- `[L2 service]` `com.declare.service.impl.ProjectResultTypeServiceImpl#findByIds(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L108-L111`
- `[L2 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#markVoteResultsModified(java.lang.Integer,java.util.List,java.util.Map,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L508-L537`
- `[L3 service]` `com.declare.dao.impl.XhyDeclareVoteRecordRefDaoImpl#markResultModified(java.lang.Integer,java.util.List,java.util.Map,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L104-L140`
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#batchUpdate(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L76-L82`
