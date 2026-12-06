# `GET /admin/declaration/server/expertReview/hasSubmitted` — 专家是否已在该节点提交

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `7ec1c9a5e6ebef13` |
| 声明路径模板 | `/admin/declaration/server/expertReview/hasSubmitted` |
| 解析后路径 | `/admin/declaration/server/expertReview/hasSubmitted` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.declare.controller.ServerController#hasExpertReviewSubmitted(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Boolean` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/ServerController.java#L219-L226` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `processId` | `java.lang.Long` | 是 | - |  |
| `query` | `nodeId` | `java.lang.Long` | 是 | - |  |
| `query` | `expertUserId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": [
    "boolean",
    "null"
  ]
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开白名单内部查询接口（GET /admin/declaration/server/expertReview/hasSubmitted）：根据 shId、processId、nodeId 和 expertUserId 依次查询 xhy_expert_review_round 与 xhy_expert_review_submission 表，判断指定专家在该节点评审轮次下是否已提交（submitStatus == SUBMITTED），返回布尔值。全程为只读查询，无写操作及 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 客户端发起 GET /admin/declaration/server/expertReview/hasSubmitted 请求且参数绑定成功 | 接收 GET 请求，命中 /**/server/** 安全链白名单跳过认证，经非 String @RequestParam 空白串转 null 解析器处理后，获取 shId、processId、nodeId、expertUserId 参数并调用 expertReviewSubmissionService.hasSubmitted | com.declare.controller.ServerController#hasExpertReviewSubmitted, com.declare.service.impl.ExpertReviewSubmissionServiceImpl#hasSubmitted | 进入 ExpertReviewSubmissionServiceImpl#hasSubmitted | `xhy-declare-service/src/main/java/com/declare/controller/ServerController.java#L219-L226` |
| 2 | shId == null \|\| processId == null \|\| nodeId == null \|\| expertUserId == null | 校验入参 shId、processId、nodeId、expertUserId 是否存在 null；若任一为 null 则直接返回 false | 入参 shId/processId/nodeId/expertUserId | 快速返回 false，跳过后续数据库查询 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L106-L108` |
| 3 | 四个入参均非 null 时查询评审轮次 | 调用 expertReviewRoundService.getExpertReviewRoundByProcessIdAndNodeId(shId, processId, nodeId)，构造 shId = ? AND processId = ? AND nodeId = ? AND deleted = false 查询条件，通过 reviewRoundDao.selectLimitOne(wrapper) 读取 xhy_expert_review_round 表；若 round == null 则返回 false | xhy_expert_review_round, com.declare.service.impl.ExpertReviewRoundServiceImpl#getExpertReviewRoundByProcessIdAndNodeId | 获取有效评审轮次 XhyExpertReviewRound（未查到则返回 false） | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L109-L112`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L376-L384` |
| 4 | round 非 null 时查询专家提交记录 | 调用 findSubmission(round.getId(), expertUserId)，构造 roundId = ? AND expertUserId = ? AND deleted = false 查询条件，通过 submissionDao.selectLimitOne(wrapper) 读取 xhy_expert_review_submission 表 | xhy_expert_review_submission, com.declare.service.impl.ExpertReviewSubmissionServiceImpl#findSubmission | 获取专家提交记录 XhyExpertReviewSubmission | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L113`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L400-L406` |
| 5 | 完成提交记录查询后判定状态 | 判断 submission != null 且 submission.getSubmitStatus() == ExpertReviewSubmitStatus.SUBMITTED，以 HTTP 200 JSON 返回布尔结果 | Boolean | 返回 true 或 false（HTTP 200 JSON） | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L114-L115`, `xhy-declare-service/src/main/java/com/declare/controller/ServerController.java#L221-L225` |

### 5.3 边界条件与异常分支

- 请求缺少必填参数 shId、processId、nodeId 或 expertUserId → 触发 MissingServletRequestParameterException，由 GlobeExceptionHandler 处理并返回 HTTP 200 及业务码 443（`xhy-declare-service/src/main/java/com/declare/controller/ServerController.java#L221-L224`）
- 参数类型转换或绑定校验失败 → 触发 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 处理并返回 HTTP 200 及业务码 445（`xhy-declare-service/src/main/java/com/declare/controller/ServerController.java#L221-L224`）
- shId、processId、nodeId 或 expertUserId 任一为 null（含传入空白串被非 String @RequestParam 解析器转为 null） → 不执行数据库查询，直接返回 false（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L106-L108`）
- 未查到对应的未删除评审轮次（round == null） → 直接返回 false（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L109-L112`）
- 未查到专家提交记录（submission == null）或提交状态不等于 ExpertReviewSubmitStatus.SUBMITTED → 返回 false（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L113-L115`）

### 5.4 静态不可判定 / 待核实项

- reviewRoundDao.selectLimitOne 与 submissionDao.selectLimitOne 在存在多条符合条件记录时的具体 SQL（如 LIMIT 1 与排序规则）未在源码切片中展开。
- ExpertReviewSubmitStatus 枚举的完整枚举值列表未在源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `reviewRoundDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L378` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `reviewRoundDao.selectLimitOne(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L383` |
| `read` (SELECT) | `xhy_expert_review_submission` | 无条件 | `submissionDao.selectLimitOne(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L405` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.ServerController#hasExpertReviewSubmitted(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/ServerController.java#L219-L226`
- `[L1 service]` `com.declare.service.impl.ExpertReviewSubmissionServiceImpl#hasSubmitted(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L104-L116`
- `[L2 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getExpertReviewRoundByProcessIdAndNodeId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L376-L384`
- `[L2 service]` `com.declare.service.impl.ExpertReviewSubmissionServiceImpl#findSubmission(java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L400-L406`
