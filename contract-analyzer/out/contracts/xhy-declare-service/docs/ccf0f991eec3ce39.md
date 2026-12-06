# `GET /mina/wx/projectElection/byExecutor` — byExecutor

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `ccf0f991eec3ce39` |
| 声明路径模板 | `/${minaCp.name}/wx/projectElection/byExecutor` |
| 解析后路径 | `/mina/wx/projectElection/byExecutor` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.declare.controller.WxProjectElectionController#byExecutor(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/WxProjectElectionController.java#L24-L28` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：13） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `executorId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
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
      "type": "object",
      "properties": {
        "electionId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "sourceBizType": {
          "type": [
            "string",
            "null"
          ]
        },
        "title": {
          "type": [
            "string",
            "null"
          ]
        },
        "startTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "endTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "handSigned": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "submitted": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "executeStatus": {
          "type": [
            "integer",
            "null"
          ]
        },
        "canSubmit": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "options": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "id": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "name": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "electionNum": {
                "type": [
                  "integer",
                  "null"
                ]
              },
              "sortOrder": {
                "type": [
                  "integer",
                  "null"
                ]
              }
            },
            "x-javaType": "com.shy.common.dto.ProjectElectionOptionDto"
          }
        },
        "answers": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "subjectId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "optionId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "subjectName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "待评对象名称（选票明细展示用，取 xhy_election_subject.subject_name）"
              },
              "optionName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "选票分类名称（选票明细展示用，取 xhy_election_options.name）"
              }
            },
            "x-javaType": "com.shy.common.dto.ProjectElectionAnswerDto"
          }
        },
        "candidates": {
          "type": "array",
          "items": {
            "type": "object",
            "properties": {
              "subjectId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "recordId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "declareNo": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "projectName": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "declarer": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "projectTypeId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "resultTypeId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "resultTypeName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "发起差额选举时的评审结果快照，亦作为排序依据"
              },
              "resultTypeNameSnapshot": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "resultTypeNameAfterEdit": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "发生过评审结果修改时的当前结果"
              },
              "optionCounts": {
                "type": "object",
                "additionalProperties": true
              },
              "totalVoteCount": {
                "type": [
                  "integer",
                  "null"
                ]
              },
              "sortOrder": {
                "type": [
                  "integer",
                  "n
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：根据执行人 ID 获取小程序端差额选举详情，先远程查询执行人选举信息并校验本地差额选举节点关联，再组装候选申报标的、评审轮次得分及结果类型信息返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 每次请求进入 WxProjectElectionController#byExecutor | 接收 GET 请求，经签名校验、认证/匿名准入后绑定必填参数 shId、executorId 及 @RequestUser 注入的 userId | shId, executorId, @RequestUser userId | 调用 projectElectionVoteService.detailByExecutor(shId, executorId, userId) | `xhy-declare-service/src/main/java/com/declare/controller/WxProjectElectionController.java#L24-L28` |
| 2 | 进入 ProjectElectionVoteServiceImpl#detailByExecutor | 无条件通过 Feign 接口 ProjectElectionClient#detailByExecutor (/server/election/project/detailByExecutor) 向 xhy-api 查询差额选举执行详情 detail | com.shy.common.client.ProjectElectionClient#detailByExecutor (/server/election/project/detailByExecutor) | 获取选举基础信息、签署/提交状态、选项与作答内容 detail | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L326-L328` |
| 3 | 获取 detail 后执行节点关联校验 | 调用 nodeVoteDao.getByElectionId(shId, detail.getElectionId())，限定 voteType=2 且 limit 1 查询 xhy_project_node_vote 表，校验节点关联是否存在 | xhy_project_node_vote | 若 nodeVote == null \|\| nodeVote.getNodeId() == null，抛出 ValidateException(\"差额选举节点关联不存在\")（HTTP 200 / businessCode 447） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L329-L330`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectNodeVoteDaoImpl.java#L102-L109`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L40-L45` |
| 4 | 节点关联校验通过后调用 loadElectionCandidates | 调用 loadElectionCandidates 读取候选标的数据：查询 xhy_declare_election_subject_ref（按 shId、electionId、deleted=false 过滤并按 sortOrder 升序）及 xhy_project_declare_record；当 refs 非空时查询 xhy_expert_review_round 并按 nodeId 过滤；再结合 xhy_project_declaration_result_log 与 xhy_project_declaration_result_type 查询结果类型名称，组装候选列表 candidates | xhy_declare_election_subject_ref, xhy_project_declare_record, xhy_expert_review_round, xhy_project_declaration_result_log, xhy_project_declaration_result_type | 生成包含项目信息、快照/编辑后结果名称、流程状态及专家评审得分的 candidates 列表 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L331-L332`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L580-L648`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L131-L142`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L312-L318`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L135-L174`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L206-L213` |
| 5 | 候选列表加载完成后组装返回视图 | 将 detail 属性（固定设置 sourceBizType=\"projectDifferenceElection\"）与 candidates 组装为 ProjectElectionMmsDetailVo，经 ResponseUtil.ok 返回 | ProjectElectionMmsDetailVo | 返回 HTTP 200 / businessCode 0 JSON 响应 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L333-L347`, `xhy-declare-service/src/main/java/com/declare/controller/WxProjectElectionController.java#L27` |

### 5.2 副作用汇总

- **feign_call** `com.shy.common.client.ProjectElectionClient#detailByExecutor (/server/election/project/detailByExecutor)`：无条件触发（每次进入 ProjectElectionVoteServiceImpl#detailByExecutor 均先调用），从 xhy-api 获取差额选举执行人详情（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L327-L328`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId/executorId 或参数类型转换失败 → 经 GlobeExceptionHandler 返回 HTTP 200 / businessCode 443（缺失）或 445（类型转换失败）（`xhy-declare-service/src/main/java/com/declare/controller/WxProjectElectionController.java#L25-L26`）
- @RequestUser 上下文缺失用户身份 → 抛出 NoAuthorityException，经 GlobeExceptionHandler 返回 HTTP 200 / businessCode 426（`xhy-declare-service/src/main/java/com/declare/controller/WxProjectElectionController.java#L26`）
- nodeVote == null || nodeVote.getNodeId() == null（未找到 voteType=2 的差额选举节点关联） → AssertUtils.error 抛出 ValidateException(\"差额选举节点关联不存在\")，返回 HTTP 200 / businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L329-L330`）
- refs 中某条记录对应的 recordId 在 xhy_project_declare_record 中不存在（record == null） → 直接跳过该候选标的，不加入返回列表 candidates（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L617-L620`）

### 5.4 静态不可判定 / 待核实项

- XhyProjectDeclarationResultLogDaoImpl#getResultLogs(recordIds, nodeId) 方法体代码未在切片中展开（仅知其查询 xhy_project_declaration_result_log 表）。
- detail 为 null 时的空指针防护及 xhy-api 端 ProjectElectionServer#detailByExecutor 的内部逻辑未在当前服务切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_declare_election_subject_ref` | 无条件 | `subjectRefMapper.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L586` |
| `read` (SELECT) | `xhy_project_node_vote` | 无条件 | `baseMapper.selectOne(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L43` |
| `read` (SELECT) | `xhy_expert_review_round` | L591 if (!refs.isEmpty()) | `reviewRoundDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L314` |
| `read` (SELECT) | `xhy_expert_review_round` | L591 if (!refs.isEmpty()) | `reviewRoundDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L317` |
| `read` (SELECT) | `xhy_project_declare_record` | L140 if (nodeId == null) | `recordDao.findByIds(recordIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L141` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | L140 if (nodeId == null) | `projectDeclarationResultTypeDao.findByIds(typeIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L143` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | 无条件 | `projectDeclarationResultTypeDao.findByIds(resultTypeIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L160` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | 无条件 | `projectDeclarationResultTypeDao.findByIds(resultTypeIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L211` |
| `read` (SELECT) | `xhy_project_declaration_result_log` | 无条件 | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | 无条件 | `resultTypeDao.findByIds(resultTypeIds)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L57` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/election/project/detailByExecutor` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L328` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(nodeVote == null \|\| nodeVote.getNodeId() == null,"差额选举节点关联不存在")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L330` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.WxProjectElectionController#byExecutor(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/WxProjectElectionController.java#L24-L28`
- `[L1 service]` `com.declare.service.impl.ProjectElectionVoteServiceImpl#detailByExecutor(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L326-L347`
- `[L2 service]` `com.declare.dao.impl.XhyProjectNodeVoteDaoImpl#getByElectionId(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectNodeVoteDaoImpl.java#L102-L109`
- `[L2 service]` `com.declare.service.impl.ProjectElectionVoteServiceImpl#loadElectionCandidates(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectElectionVoteServiceImpl.java#L580-L648`
- `[L3 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`
- `[L3 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectLimitOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L40-L45`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#findByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L131-L142`
- `[L3 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L312-L318`（条件：`L591 if (!refs.isEmpty())`）
- `[L3 service]` `com.declare.service.impl.ProjectResultTypeServiceImpl#getRelResultType(java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L130-L174`
- `[L3 service]` `com.declare.service.impl.ProjectResultTypeServiceImpl#getByIds(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L206-L213`
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclarationResultLogDaoImpl#getResultLogs(java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L31-L47`
- `[L5 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`
- `[L5 service]` `com.declare.dao.impl.XhyProjectDeclarationResultLogDaoImpl#fillResultTypeName(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationResultLogDaoImpl.java#L49-L62`
