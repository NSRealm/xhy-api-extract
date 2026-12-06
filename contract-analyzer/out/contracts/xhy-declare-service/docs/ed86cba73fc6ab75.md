# `GET /mms/declaration/form/processDocuments` — 查看已上传的流程文档

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `ed86cba73fc6ab75` |
| 声明路径模板 | `/mms/declaration/form/processDocuments` |
| 解析后路径 | `/mms/declaration/form/processDocuments` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsDeclarationFormController#processDocuments(java.lang.Long,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.util.List<com.declare.entity.vo.ProcessDocumentVo>>` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsDeclarationFormController.java#L52-L57` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：10） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `recordId` | `java.lang.Long` | 是 | - |  |
| `query` | `roundId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（9 处） |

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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "sourceType": {
            "type": [
              "string",
              "null"
            ]
          },
          "logId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "nodeId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "formId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "nodeName": {
            "type": [
              "string",
              "null"
            ]
          },
          "operateUserName": {
            "type": [
              "string",
              "null"
            ]
          },
          "operateCompanyName": {
            "type": [
              "string",
              "null"
            ]
          },
          "createTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss"
          },
          "fileUrl": {
            "type": [
              "string",
              "null"
            ]
          }
        },
        "x-javaType": "com.declare.entity.vo.ProcessDocumentVo"
      }
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<java.util.List<com.declare.entity.vo.ProcessDocumentVo>>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：专家查看申报流程中已上传的节点文档与申请书文档（仅读接口，无数据库写操作）。接口先校验登录用户、申报记录归属及评审轮次状态，并通过 ProcessClient 远程校验专家小组成员身份、拉取流程文档日志及校验未关闭轮次的当前流程节点，最终过滤并组装本轮开启前（及关闭前边界内）的去重文档列表返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入 MmsDeclarationFormController#processDocuments | 接收 GET 请求参数 recordId、roundId 与登录上下文 @LoginInfo principal，校验认证/签名后调用 nodeDocumentService.getExpertDocuments(principal.getShId(), principal.getUserId(), recordId, roundId) | MmsDeclarationFormController#processDocuments, DeclarationNodeDocumentService#getExpertDocuments | 进入流程文档查询逻辑（缺参/类型错误/上下文缺失分别由全局异常拦截返回 businessCode 443/445/426） | `xhy-declare-service/src/main/java/com/declare/controller/MmsDeclarationFormController.java#L52-L56` |
| 2 | 进入 DeclarationNodeDocumentService#getExpertLogs | 校验 userId != null && userId > 0 | userId | 不满足则抛出 ValidateException("没有查看流程文档的权限")（businessCode 447） | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L109-L110` |
| 3 | userId 校验通过 | 调用 recordDao.findById(recordId) 查询申报记录并校验非空、未逻辑删除且 shId 一致 | xhy_project_declare_record, recordDao.findById | 返回 XhyProjectDeclareRecordBo；校验失败抛出 ValidateException("申报记录不存在或无查看权限")（businessCode 447） | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L111`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L159-L164` |
| 4 | 申报记录校验通过 | 校验 roundId 非空，调用 reviewRoundDao.findById(roundId) 查询评审轮次并比对 shId，随后校验轮次存在、未删除、recordId/processId/shId 均匹配，且 openedAt 非空、status 非 null 且不为 0 或 3 | xhy_expert_review_round, reviewRoundDao.findById | roundBo 为 null 时 getShId() 会触发 NPE，shId 不匹配抛 BizException("轮次信息错误")；其余不满足抛出 ValidateException（businessCode 447） | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L112-L119`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L248-L253` |
| 5 | 轮次状态与归属校验通过且 round.getGroupId() != null（若为 null 则直接报错，不发起 Feign） | 检查 round.getGroupId() 非空并调用 Feign 客户端 com.shy.common.client.ProcessClient（GET /server/process/getGroupUsersByGroupId）获取评审组成员，校验当前 userId 在成员列表中 | com.shy.common.client.ProcessClient, /server/process/getGroupUsersByGroupId | groupId 为 null 或当前用户不在组成员中时抛出 ValidateException("没有查看该轮次的权限")（businessCode 447） | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L120-L123` |
| 6 | 权限校验通过且 record.getProcessId() != null（若 processId 为 null 则跳过 Feign 直接返回空列表） | 调用 Feign 客户端 com.shy.common.client.ProcessClient（GET /server/process/getProcessDocumentLogs）获取该流程的文档日志列表 | com.shy.common.client.ProcessClient, /server/process/getProcessDocumentLogs | 返回 List<ProcessLogBo> 流程日志集合 | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L125`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L166-L171` |
| 7 | 已获取流程日志 logs；分支条件为 Objects.equals(round.getStatus(), ExpertReviewRoundStatus.CLOSED) 与其 else 分支 | 进入 filterBeforeRound 确定日志上界：若轮次状态为 ExpertReviewRoundStatus.CLOSED，校验 closedAt 非空并从日志中筛选当前评审节点在 [openedSecond, closedSecond] 秒内的唯一边界日志 ID 作为 upperId；否则调用 Feign 客户端 com.shy.common.client.ProcessClient（GET /server/process/getProcessWithCurNode）校验流程当前节点仍为 round.getNodeId() | com.shy.common.client.ProcessClient, /server/process/getProcessWithCurNode | CLOSED 分支若 closedAt 为 null 或边界日志数 != 1 则抛 ValidateException（447）；非 CLOSED 分支若流程或当前节点不匹配则抛 ValidateException("评审节点已变更，请刷新后重试")（447） | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L129-L150` |
| 8 | 边界校验通过 | 按非当前评审节点、createTime 秒数 <= openedSecond 且（若存在 upperId 则 id < upperId）过滤日志，随后在 assembleDocuments(logs, true) 中提取每条日志的 formFile（sourceType="nodeForm"）及 UPLOAD_DECLARE_APPLY_DOC 节点表单字段 property="applyDoc" 的答案（sourceType="applyDoc"），按单条日志内 sourceType+":"+url 去重后按 createTime（nullsLast）和 logId 升序排列返回 | ProcessDocumentVo 列表 | 包装为 ApiResult.ok(result) 返回（HTTP 200，businessCode 0） | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L151-L157`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L173-L202`, `xhy-declare-service/src/main/java/com/declare/controller/MmsDeclarationFormController.java#L56` |

### 5.2 副作用汇总

- **db_read** `xhy_project_declare_record`：查询数据库表 xhy_project_declare_record 获取申报记录详情（只读，无表写入）（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L160`）
- **db_read** `xhy_expert_review_round`：查询数据库表 xhy_expert_review_round 获取评审轮次信息（只读，无表写入）（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L249`）
- **outbound_feign** `com.shy.common.client.ProcessClient (/server/process/getGroupUsersByGroupId)`：触发条件：userId、申报记录及轮次基础/状态校验通过且 round.getGroupId() != null 时，调用 xhy-api 获取评审组成员列表校验当前专家权限（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L120-L122`）
- **outbound_feign** `com.shy.common.client.ProcessClient (/server/process/getProcessDocumentLogs)`：触发条件：通过专家权限与轮次校验后且 record.getProcessId() != null 时，调用 xhy-api 获取申报流程的全部流程文档日志（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L166-L170`）
- **outbound_feign** `com.shy.common.client.ProcessClient (/server/process/getProcessWithCurNode)`：触发条件：在 filterBeforeRound 中当 !Objects.equals(round.getStatus(), ExpertReviewRoundStatus.CLOSED) 时，调用 xhy-api 获取流程当前节点以校验节点未变更（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L132`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L144-L148`）

### 5.3 边界条件与异常分支

- 当前登录用户 userId 为 null 或 userId <= 0 → 通过 AssertUtils.error 抛出 ValidateException("没有查看流程文档的权限")，HTTP 200，businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L110`）
- 申报记录不存在、已删除或记录的 shId 与当前登录租户 shId 不一致 → 抛出 ValidateException("申报记录不存在或无查看权限")，HTTP 200，businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L160-L162`）
- 请求参数 roundId 为 null（如空白串被解析为 null） → 抛出 ValidateException("请重新从专家评审列表进入")，HTTP 200，businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L112`）
- reviewRoundDao.findById(roundId) 返回 null 或轮次 shId 与当前 shId 不一致 → 当 roundBo 为 null 时执行 roundBo.getShId() 会触发 NullPointerException；当 roundBo 非空但 shId 不匹配时抛出 BizException("轮次信息错误")（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L249-L252`）
- 评审轮次为 null、已逻辑删除、recordId 不匹配、processId 不匹配或 shId 不一致 → 抛出 ValidateException("评审轮次不存在")，HTTP 200，businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L114-L117`）
- 轮次未开启（openedAt == null）或状态无效（status == null || status == 0 || status == 3） → 抛出 ValidateException("当前轮次不可查看流程文档")，HTTP 200，businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L118-L119`）
- 轮次未关联评审组（groupId == null）或当前用户不在评审组成员列表中 → 抛出 ValidateException("没有查看该轮次的权限")，HTTP 200，businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L120-L123`）
- 申报记录未关联流程实例（record.getProcessId() == null） → getLogs 直接返回空列表，跳过对 /server/process/getProcessDocumentLogs 的 Feign 调用（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L166-L169`）
- 轮次状态为 CLOSED 但 closedAt == null，或轮次节点在 [openedSecond, closedSecond] 秒级区间内的日志条数不等于 1 → 分别抛出 ValidateException("无法确定本轮文档范围，请联系秘书处") 或 ValidateException("无法唯一确定本轮文档范围，请联系秘书处")，HTTP 200，businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L132-L143`）
- 轮次状态非 CLOSED 且远程查询的流程或当前节点为 null，或当前节点 ID 与轮次 nodeId 不一致 → 抛出 ValidateException("评审节点已变更，请刷新后重试")，HTTP 200，businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L144-L148`）
- 缺少必填参数 recordId/roundId、参数类型转换失败或 @LoginInfo 上下文注入失败 → 由全局异常处理器返回 HTTP 200，对应 businessCode 443（缺参）、445（类型转换/校验失败）或 426（NoAuthorityException）（`xhy-declare-service/src/main/java/com/declare/controller/MmsDeclarationFormController.java#L54-L55`）

### 5.4 静态不可判定 / 待核实项

- ExpertReviewRoundStatus.CLOSED 与 ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC 的具体常量值未在源码切片中展开。
- recordDao.findById、reviewRoundDao.findById 的具体 MyBatis SQL 与逻辑删除拦截规则未在切片中展开。
- ExpertReviewRoundServiceImpl#getById 中抛出的 BizException 在全局异常处理器对应的具体 businessCode 未在静态事实中确定（staticFacts 标注为 null）。
- 下游 xhy-api 服务 /server/process/getGroupUsersByGroupId、/server/process/getProcessDocumentLogs、/server/process/getProcessWithCurNode 的内部实现与异常语义不在本接口源码切片范围内。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `recordDao.findById(recordId)` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L160` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `reviewRoundDao.findById(roundId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L249` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/process/getGroupUsersByGroupId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L121` |
| `xhy-api` | `GET /server/process/getProcessDocumentLogs` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L170` |
| `xhy-api` | `GET /server/process/getProcessWithCurNode` | `MATCHED` | L132 else !(Objects.equals(round.getStatus(),ExpertReviewRoundStatus.CLOSED)) | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L145` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(userId == null \|\| userId <= 0,"没有查看流程文档的权限")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(roundId == null,"请重新从专家评审列表进入")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L112` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(round == null \|\| Boolean.TRUE.equals(round.getDeleted()) \|\| !Objects.equals(recordId,round.getRecordId()) \|\| !Objects.equals(record.getProcess...` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L114` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(round.getOpenedAt() == null \|\| round.getStatus() == null \|\| round.getStatus() == 0 \|\| round.getStatus() == 3,"当前轮次不可查看流程文档")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L118` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(round.getGroupId() == null \|\| processClient.getGroupUsersByGroupId(shId,round.getGroupId()).stream().noneMatch(member -> Objects.equals(userId...` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L120` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(record == null \|\| Boolean.TRUE.equals(record.getDeleted()) \|\| !Objects.equals(shId,record.getShId()),"申报记录不存在或无查看权限")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L161` |
| `com.shy.common.exception.BizException` | `-` | L250 if (!Objects.equals(roundBo.getShId(),shId)) | `new BizException("轮次信息错误")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L251` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L132 if (Objects.equals(round.getStatus(),ExpertReviewRoundStatus.CLOSED)) | `AssertUtils.error(round.getClosedAt() == null,"无法确定本轮文档范围，请联系秘书处")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L133` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L132 if (Objects.equals(round.getStatus(),ExpertReviewRoundStatus.CLOSED)) | `AssertUtils.error(boundaries.size() != 1,"无法唯一确定本轮文档范围，请联系秘书处")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L142` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L132 else !(Objects.equals(round.getStatus(),ExpertReviewRoundStatus.CLOSED)) | `AssertUtils.error(process == null \|\| process.getCurrentNode() == null \|\| !Objects.equals(process.getCurrentNode().getId(),round.getNodeId()),"评审节点已变更，请刷新后重试")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L146` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsDeclarationFormController#processDocuments(java.lang.Long,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsDeclarationFormController.java#L52-L57`
- `[L1 service]` `com.declare.service.DeclarationNodeDocumentService#getExpertDocuments(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L98-L100`
- `[L2 service]` `com.declare.service.DeclarationNodeDocumentService#assembleDocuments(java.util.List,boolean)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L173-L190`
- `[L2 service]` `com.declare.service.DeclarationNodeDocumentService#getExpertLogs(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L109-L127`
- `[L3 service]` `com.declare.service.DeclarationNodeDocumentService#addDocument(java.util.List,java.util.Set,com.shy.common.process.ProcessLogBo,java.lang.String,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L192-L202`
- `[L3 service]` `com.declare.service.DeclarationNodeDocumentService#safe(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L204-L206`（条件：`L178 if (includeApply && ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode().equals(log.getNodeType()))`）
- `[L3 service]` `com.declare.service.DeclarationNodeDocumentService#requireRecord(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L159-L164`
- `[L3 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getById(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L247-L254`
- `[L3 service]` `com.declare.service.DeclarationNodeDocumentService#getLogs(com.declare.entity.bo.XhyProjectDeclareRecordBo)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L166-L171`
- `[L3 service]` `com.declare.service.DeclarationNodeDocumentService#filterBeforeRound(java.util.List,com.declare.entity.po.XhyExpertReviewRound)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L129-L157`
