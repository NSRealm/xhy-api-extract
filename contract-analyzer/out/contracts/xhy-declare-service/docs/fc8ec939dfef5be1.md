# `GET /admin/declaration/finalVote/finishFinalComment` — 管理员批量通过特殊节点

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `fc8ec939dfef5be1` |
| 声明路径模板 | `/admin/declaration/finalVote/finishFinalComment` |
| 解析后路径 | `/admin/declaration/finalVote/finishFinalComment` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminFinalCommentVoteController#finishFinalComment(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String,java.lang.String)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.lang.Boolean>` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminFinalCommentVoteController.java#L57-L72` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：18） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `declareId` | `java.lang.Long` | 是 | - |  |
| `query` | `nodeId` | `java.lang.Long` | 是 | - |  |
| `query` | `projectTypeId` | `java.lang.Long` | 否 | - |  |
| `query` | `resultTypeId` | `java.lang.Long` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `eventName` | `java.lang.String` | 否 | - |  |
| `query` | `fileUrl` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `optUserId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理员批量通过终评特殊节点接口：校验目标流程节点存在且为终评类型（FINAL_COMMENT）后，按筛选条件查询待流转的申报记录与流程 ID；当存在流程记录时，生成评审历史及其申报记录关联、将当前节点未归档的表决与评选记录标记为历史并归档激活中的评选活动，最后批量调用流程服务完成节点审核流转。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | GET /admin/declaration/finalVote/finishFinalComment 请求通过管理端身份与签名校验且必填参数 declareId、nodeId 与上下文 shId、optUserId 有效 | 完成管理端鉴权、签名校验及租户/用户上下文注入后，接收 declareId、nodeId 等参数并调用终评节点批量通过服务 finishFinalComment（@Transactional(rollbackFor=Exception.class)） | AdminFinalCommentVoteController#finishFinalComment, FinalCommentVoteServiceImpl#finishFinalComment | 进入终评节点批量通过事务流程 | `xhy-declare-service/src/main/java/com/declare/controller/AdminFinalCommentVoteController.java#L57-L72`, `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L308-L310` |
| 2 | 无条件执行 | 调用 ProcessClient#getNodeByNodeId（GET /server/process/getNodeByNodeId）查询节点信息并校验节点存在且类型为终评节点（FINAL_COMMENT） | com.shy.common.client.ProcessClient (/server/process/getNodeByNodeId) | 若 node == null 或节点类型非 FINAL_COMMENT，抛出 ValidateException（业务码 447）；校验通过则继续 | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L312-L314` |
| 3 | 节点校验通过后执行；searchNodeId != null 时调用 getProcessIdsByNodeId；searchCondition 非空时调用 FormClient#searchRecord（本接口未设置 searchCondition） | 构造 RecordSearchDto（设置 shId、declarationId、projectTypeId、resultTypeId、searchNodeId=nodeId、keyword）并调用 getRecordList -> buildSearchCondition 构造过滤条件：先校验排序字段，因 searchNodeId != null 调用 ProcessClient#getProcessIdsByNodeId（GET /server/process/getProcessIdsByNodeId），再查询申报主表并按可选条件过滤（包含当 searchCondition 非空时调用 FormClient#searchRecord（POST /server/form/searchRecord）） | com.shy.common.client.ProcessClient (/server/process/getProcessIdsByNodeId), com.shy.common.client.FormClient (/server/form/searchRecord), xhy_project_declaration, xhy_project_declare_record_company, xhy_project_expert_group_record | 若任意过滤环节返回空或失败，buildSearchCondition 返回 false 并使 getRecordList 返回空列表；否则获得筛选条件继续查库 | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L316-L323`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1331-L1337`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1491-L1583` |
| 4 | buildSearchCondition 返回 true 时执行 | 执行 projectDeclareRecordDao.getRecordList（以 page=1, size=Integer.MAX_VALUE 分页查询多张申报记录关联表）并对项目类申报回填完成单位名，随后提取 processIds | xhy_project_declare_record, xhy_project_declaration_result_log, xhy_project_declaration_result_type, xhy_project_declare_record_company, xhy_expert_review_round, FinalCommentVoteServiceImpl#finishFinalComment | 得到待流转的申报记录列表 recordList 及流程 ID 列表 processIds；若 CollUtil.isEmpty(processIds) 则直接返回 true（HTTP 200 / 业务码 0） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1339-L1364`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L93-L99`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-L246` |
| 5 | processIds 非空时执行；其中写入 xhy_comment_record_relation 需满足 CollUtil.isNotEmpty(bo.getRecordIds()) | 组装评审历史对象并调用 commentHistoryService.save，向 xhy_comment_history 写入评审历史主记录；在 recordIds 非空时向 xhy_comment_record_relation 批量写入历史与申报记录关联关系 | xhy_comment_history, xhy_comment_record_relation | 生成评审历史记录并取得 commentHistoryBo.getId()，同时建立历史与申报记录的关联 | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L331-L340`, `xhy-declare-service/src/main/java/com/declare/service/impl/CommentHistoryServiceImpl.java#L58-L75` |
| 6 | processIds 非空时执行；其中 ProjectElectionClient#archive 仅在 Boolean.TRUE.equals(electionVote.getActive()) 时触发 | 查询 xhy_project_node_vote 中 historyId=0L、voteType=1 的节点表决记录，将 active 置为 false、historyId 设为新建历史 ID 后调用 nodeVoteDao.batchUpdate 写入 xhy_project_node_vote；再查询 historyId=0L、voteType=2 的评选记录，若记录 active 为 true 则调用 ProjectElectionClient#archive（POST /server/election/project/archive）归档评选，随后同样置 active=false 与 historyId 后再次批量更新 xhy_project_node_vote | xhy_project_node_vote, com.shy.common.client.ProjectElectionClient (/server/election/project/archive) | 将当前节点未归档的终评表决与评选记录挂接到新建评审历史并置为非激活，激活中的评选完成远程归档 | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L343-L357`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectNodeVoteDaoImpl.java#L33-L43`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectNodeVoteDaoImpl.java#L88-L100`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66` |
| 7 | processIds 非空且评审历史与表决归档完成后执行 | 调用 ProcessClient#batchAudit（POST /server/process/batchAudit）传入 shId、processIds、nodeId、optUserId 及状态 1 批量流转流程，并将结果封装为 ApiResult.ok 返回 | com.shy.common.client.ProcessClient (/server/process/batchAudit) | 将该批申报流程推进到下一个通过节点并返回 Boolean 结果（HTTP 200 / 业务码 0） | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L359`, `xhy-declare-service/src/main/java/com/declare/controller/AdminFinalCommentVoteController.java#L70-L71` |

### 5.2 副作用汇总

- **feign_call** `com.shy.common.client.ProcessClient (/server/process/getNodeByNodeId)`：无条件调用 ProcessClient#getNodeByNodeId（GET /server/process/getNodeByNodeId）获取 nodeId 对应流程节点详情（`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L312`）
- **feign_call** `com.shy.common.client.ProcessClient (/server/process/getProcessIdsByNodeId)`：当 recordSearchDto.getSearchNodeId() != null 时（本接口由 nodeId 赋值且为必填参数），调用 ProcessClient#getProcessIdsByNodeId（GET /server/process/getProcessIdsByNodeId）查询节点关联流程 ID 列表（`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L321`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1496-L1498`）
- **feign_call** `com.shy.common.client.FormClient (/server/form/searchRecord)`：当 CollUtil.isNotEmpty(recordSearchDto.getSearchCondition()) 时，调用 FormClient#searchRecord（POST /server/form/searchRecord）按表单条件检索记录 ID（本接口未设置 searchCondition）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1548-L1554`）
- **db_write** `xhy_comment_history`：当 processIds 非空时，调用 commentHistoryDao.save 插入终评评审历史主记录（`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L327-L340`, `xhy-declare-service/src/main/java/com/declare/service/impl/CommentHistoryServiceImpl.java#L62-L63`）
- **db_write** `xhy_comment_record_relation`：当 processIds 非空且 CollUtil.isNotEmpty(bo.getRecordIds()) 时，批量插入评审历史与申报记录关联关系（`xhy-declare-service/src/main/java/com/declare/service/impl/CommentHistoryServiceImpl.java#L65-L73`）
- **db_write** `xhy_project_node_vote`：当 processIds 非空时，分别将 voteType=1（节点表决）与 voteType=2（项目评选）且 historyId=0L 的记录置为 active=false、historyId=新建历史 ID 并执行两次 batchUpdate（`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L343-L357`）
- **feign_call** `com.shy.common.client.ProjectElectionClient (/server/election/project/archive)`：当 processIds 非空且遍历 voteType=2 的评选记录满足 Boolean.TRUE.equals(electionVote.getActive()) 时，调用 ProjectElectionClient#archive（POST /server/election/project/archive）归档对应评选（`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L350-L353`）
- **feign_call** `com.shy.common.client.ProcessClient (/server/process/batchAudit)`：当 processIds 非空且前述保存与表决归档完成后，调用 ProcessClient#batchAudit（POST /server/process/batchAudit）批量将流程流转至下一节点（`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L359`）

### 5.3 边界条件与异常分支

- 必填请求参数 declareId 或 nodeId 缺失、空白串被转 null 或类型转换失败 → 由请求参数校验与 GlobeExceptionHandler 捕获，返回 HTTP 200，业务码 443（缺失参数）或 445（类型转换/校验失败）（`xhy-declare-service/src/main/java/com/declare/controller/AdminFinalCommentVoteController.java#L67-L69`）
- @RequestShId 或 @RequestUser 上下文注入缺失 → 抛出 NoAuthorityException，由 GlobeExceptionHandler 返回 HTTP 200，业务码 426（`xhy-declare-service/src/main/java/com/declare/controller/AdminFinalCommentVoteController.java#L67-L69`）
- ProcessClient#getNodeByNodeId 返回的 node == null → 通过 AssertUtils.error 抛出 ValidateException（"当前节点不存在！"），返回 HTTP 200，业务码 447，并触发事务回滚（`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L312-L313`）
- 节点类型不等于 ProcessNodeTypeEnum.FINAL_COMMENT.getCode() → 通过 AssertUtils.error 抛出 ValidateException（"节点类型错误！"），返回 HTTP 200，业务码 447，并触发事务回滚（`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L314`）
- buildSearchCondition 返回 false 或查询得到的申报记录 processIds 为空 → 短路返回 true（HTTP 200，业务码 0），不生成评审历史、不更新表决状态且不调用归档与批量审核（`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L323-L329`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1334-L1337`）
- 当 recordSearchDto.getSearchCondition() 非空且调用 FormClient#searchRecord 抛出异常或返回空列表时 → 异常被捕获并返回 false，使 getRecordList 返回空列表（注：本接口构造 searchDto 时未设置 searchCondition）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1548-L1569`）

### 5.4 静态不可判定 / 待核实项

- XhyProjectDeclareRecordMapper.xml#L238-L246 的 selectRecordPage 包含动态 SQL 标签（choose/foreach/if/otherwise/when/where），具体筛选 SQL 与多表连接细节未在源码切片中展开
- nodeVoteDao.batchUpdate、commentHistoryDao.save、commentRecordRelationDao.batchInsert、projectDeclarationDao.findById、projectDeclareRecordCompanyDao.getNameMapByRecordIds 及 projectDeclareRecordUserDao/groupRecordDao 相关查询的底层 DAO/Mapper 实现未展开
- 下游 Feign 接口（ProcessClient#getNodeByNodeId、ProcessClient#getProcessIdsByNodeId、FormClient#searchRecord、ProjectElectionClient#archive、ProcessClient#batchAudit）的服务端实现、幂等性及失败语义未在当前服务源码中展开
- @Transactional(rollbackFor=Exception.class) 仅保证本地数据库事务回滚，在调用 ProjectElectionClient#archive 后若后续步骤或 ProcessClient#batchAudit 失败时的跨服务补偿行为无法从当前切片静态判定

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_project_node_vote` | 无条件 | `nodeVoteDao.batchUpdate(nodeVotes)` | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L348` |
| `write` (DML) | `xhy_project_node_vote` | 无条件 | `nodeVoteDao.batchUpdate(electionVotes)` | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L357` |
| `write` (DML) | `xhy_comment_history` | 无条件 | `commentHistoryDao.save(bo)` | `xhy-declare-service/src/main/java/com/declare/service/impl/CommentHistoryServiceImpl.java#L63` |
| `write` (DML) | `xhy_comment_record_relation` | L65 if (CollUtil.isNotEmpty(bo.getRecordIds())) | `commentRecordRelationDao.batchInsert(relationBoList)` | `xhy-declare-service/src/main/java/com/declare/service/impl/CommentHistoryServiceImpl.java#L73` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(recordSearchDto.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1505` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(recordSearchDto.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1353` |
| `read` (SELECT) | `xhy_project_node_vote` | 无条件 | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declaration_result_log` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declare_record_company` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_expert_group_record` | L1533 if (recordSearchDto.getExpertGroupId() != null) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/process/getNodeByNodeId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L312` |
| `xhy-api` | `POST /server/election/project/archive` | `MATCHED` | L351 if (Boolean.TRUE.equals(electionVote.getActive())) | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L352` |
| `xhy-api` | `POST /server/process/batchAudit` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L359` |
| `xhy-api` | `GET /server/process/getProcessIdsByNodeId` | `MATCHED` | L1496 if (recordSearchDto.getSearchNodeId() != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1498` |
| `xhy-api` | `POST /server/form/searchRecord` | `MATCHED` | L1548 if (CollUtil.isNotEmpty(recordSearchDto.getSearchCondition())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1554` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(node == null,"当前节点不存在！")` | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L313` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!ProcessNodeTypeEnum.FINAL_COMMENT.getCode().equals(node.getType()),"节点类型错误！")` | `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L314` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L309`), `@Transactional` (`xhy-declare-service/src/main/java/com/declare/service/impl/CommentHistoryServiceImpl.java#L59`)

**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminFinalCommentVoteController#finishFinalComment(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminFinalCommentVoteController.java#L57-L72`
- `[L1 service]` `com.declare.service.impl.FinalCommentVoteServiceImpl#finishFinalComment(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/service/impl/FinalCommentVoteServiceImpl.java#L308-L360`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getRecordList(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1331-L1343`
- `[L2 service]` `com.declare.service.impl.CommentHistoryServiceImpl#save(com.declare.entity.bo.XhyCommentHistoryBo)` → `xhy-declare-service/src/main/java/com/declare/service/impl/CommentHistoryServiceImpl.java#L58-L75`
- `[L2 service]` `com.declare.dao.impl.XhyProjectNodeVoteDaoImpl#getLatestByDeclareIdAndNodeId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectNodeVoteDaoImpl.java#L33-L43`
- `[L2 service]` `com.declare.dao.impl.XhyProjectNodeVoteDaoImpl#listProjectElections(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectNodeVoteDaoImpl.java#L88-L100`
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#buildSearchCondition(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1486-L1583`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getRecordList(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L93-L99`
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillProjectFinishCompany(com.declare.entity.dto.RecordSearchDto,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1345-L1364`
- `[L3 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`
- `[L3 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclareRecordCompanyDaoImpl#findRecordIdsByCompanyKeyword(java.lang.Integer,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L86-L97`（条件：`L1508 if (StringUtils.isNotBlank(recordSearchDto.getFinishCompany()))`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclareRecordUserDaoImpl#findRecordIdsByUserKeyword(java.lang.Integer,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordUserDaoImpl.java#L80-L91`（条件：`L1517 if (StringUtils.isNotBlank(recordSearchDto.getFinishUsers()))`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectExpertGroupRecordDaoImpl#getRecordByGroupIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L27-L35`（条件：`L1533 if (recordSearchDto.getExpertGroupId() != null)`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getRecordPage(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L81-L86`
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclareRecordCompanyDaoImpl#getNameMapByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L51-L61`
- `[L5 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`（条件：`L1533 if (recordSearchDto.getExpertGroupId() != null)`）
- `[L5 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`（条件：`L1533 if (recordSearchDto.getExpertGroupId() != null)`）
