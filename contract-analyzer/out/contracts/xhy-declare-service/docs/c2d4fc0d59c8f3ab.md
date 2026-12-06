# `GET /mms/declaration/getUploadApplyProcess` — 获取流程中的申报表数据

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `c2d4fc0d59c8f3ab` |
| 声明路径模板 | `/mms/declaration/getUploadApplyProcess` |
| 解析后路径 | `/mms/declaration/getUploadApplyProcess` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsProjectDecController#getUploadApplyProcess(java.lang.Long,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.util.List<com.shy.common.process.ProcessLogBo>>` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L267-L278` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |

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
| `query` | `roundId` | `java.lang.Long` | 否 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（10 处） |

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
          "id": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "processId": {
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
          "nodeName": {
            "type": [
              "string",
              "null"
            ]
          },
          "nodeType": {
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
          "formId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "formFile": {
            "type": [
              "string",
              "null"
            ]
          },
          "nodeStatus": {
            "type": [
              "integer",
              "null"
            ]
          },
          "isChecker": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "operateUser": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "opreateCompany": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "operateStatus": {
            "type": [
              "integer",
              "null"
            ]
          },
          "signUrl": {
            "type": [
              "string",
              "null"
            ]
          },
          "remark": {
            "type": [
              "string",
              "null"
            ]
          },
          "score": {
            "type": [
              "number",
              "null"
            ]
          },
          "auditResultType": {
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
          "updateTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss"
          },
          "formPages": {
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
                  "x-jacksonRule": "CustomLongSerializer",
                  "description": "入参时为pageId出参时为answerId"
                },
                "shId": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "商会id"
                },
                "formId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer",
                  "description": "关联主体的id"
                },
                "flag": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "项目申报用 tab类型，对应SubjectEnum枚举"
                },
                "pageName": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "该页的tab名称"
                },
                "multiAble": {
                  "type": [
                    "boolean",
                    "null"
                  ],
                  "description": "此表单 tab页 是否能提交多份"
                },
                "sortOrder": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "排序号"
                },
                "createTime": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "format": "date-time",
                  "x-pattern": "yyyy-MM-dd HH:mm:ss",
                  "description": "创建时间"
                },
                "updateTime": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "format": "date-time",
                  "x-pattern": "yyyy-MM-dd HH:mm:ss",
                  "description": "更新时间"
                },
                "deleted": {
                  "type": [
                    "boolean",
                    "null"
                  ],
                  "descript
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/declaration/getUploadApplyProcess 为已登录用户提供流程中的申报表数据查询，无数据库写入。当不传 roundId 时直接读取申报记录并调用 ProcessClient 拉取 UPLOAD_DECLARE_APPLY_DOC 节点最新表单流程日志；当传入 roundId 时按专家评审轮次执行身份、记录、轮次状态及专家组成员校验，并结合轮次是否已关闭（CLOSED）调用 ProcessClient 校验或划定日志范围后返回该轮次内可见的申报表流程日志。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入 GET /mms/declaration/getUploadApplyProcess 控制器方法 | 接收必填查询参数 recordId、可选参数 roundId 与 @LoginInfo 注入的 XhyPrincipal，按 roundId 是否为空分流：roundId != null 时转入专家轮次文档查询，否则走普通申报表流程日志查询 | MmsProjectDecController#getUploadApplyProcess | 分别调用 DeclarationNodeDocumentService#getExpertApplyForms 或 ProjectDeclarationServiceImpl#getUploadApplyProcess | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L267-L278` |
| 2 | roundId == null 分支 | 调用 projectDeclareRecordDao.findById(recordId) 查询 xhy_project_declare_record，并校验 recordBo 非空 | xhy_project_declare_record | 若 recordBo == null 则抛出 ValidateException("申报记录不存在！")（HTTP 200，业务码 447） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4249-L4251` |
| 3 | roundId == null 且申报记录校验通过 | 通过 Feign 调用 ProcessClient#getProcessLogWithFormByProcessId（GET /server/process/getProcessLogWithFormByProcessId），传入 shId、processId 及节点类型 UPLOAD_DECLARE_APPLY_DOC，按 nodeId 去重保留 createTime 最新的一条流程日志 | com.shy.common.client.ProcessClient -> GET /server/process/getProcessLogWithFormByProcessId | 由 ApiResult.ok 包装并返回最新各节点的申报表流程日志列表（HTTP 200，业务码 0） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4252-L4255`, `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L277` |
| 4 | roundId != null 分支 | 校验 userId > 0；调用 recordDao.findById(recordId) 读取 xhy_project_declare_record 并校验未删除且 shId 一致；调用 reviewRoundDao.findById(roundId) 读取 xhy_expert_review_round 校验 shId 一致及轮次有效性与状态（已开启且非 0/3） | xhy_project_declare_record, xhy_expert_review_round | 若 shId 不匹配于 getById 内抛出 BizException("轮次信息错误")；其余校验不通过抛出对应 ValidateException（HTTP 200，业务码 447） | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L110-L119`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L160-L162`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L248-L253` |
| 5 | roundId != null 且轮次基础校验通过 | 校验 round.getGroupId() 非空，并通过 Feign 调用 ProcessClient#getGroupUsersByGroupId（GET /server/process/getGroupUsersByGroupId）检查返回成员列表中是否存在当前 userId | com.shy.common.client.ProcessClient -> GET /server/process/getGroupUsersByGroupId | 若 groupId 为空或当前用户不在专家组中，抛出 ValidateException("没有查看该轮次的权限")（HTTP 200，业务码 447） | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L120-L123` |
| 6 | roundId != null 且专家组成员权限校验通过 | 检查 record.getProcessId()，非空时通过 Feign 调用 ProcessClient#getProcessDocumentLogs（GET /server/process/getProcessDocumentLogs）获取流程文档日志 | com.shy.common.client.ProcessClient -> GET /server/process/getProcessDocumentLogs | 若 processId 为空返回空列表，否则返回流程文档日志列表供轮次范围过滤 | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L125`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L166-L171` |
| 7 | roundId != null 且已取得流程文档日志 | 按轮次状态过滤本轮可见日志：若状态为 ExpertReviewRoundStatus.CLOSED 则校验 closedAt 非空并取唯一离开本专家节点的日志 ID 为上界；否则通过 Feign 调用 ProcessClient#getProcessWithCurNode（GET /server/process/getProcessWithCurNode）校验流程当前节点仍为 round.getNodeId()；随后剔除专家节点自身日志并保留 createTime 秒级不晚于 openedAt 且 id < upperId 的日志，再按 nodeType == UPLOAD_DECLARE_APPLY_DOC 过滤 | com.shy.common.client.ProcessClient -> GET /server/process/getProcessWithCurNode | 校验失败抛出 ValidateException（业务码 447）；通过后由 ApiResult.ok 包装过滤后的申报表流程日志列表返回（HTTP 200，业务码 0） | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L103-L107`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L129-L157`, `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L274-L275` |

### 5.2 副作用汇总

- **db-read** `xhy_project_declare_record, xhy_expert_review_round`：无数据库写入操作（staticFacts.tablesWritten 为空）；存在对 xhy_project_declare_record、xhy_expert_review_round 的只读查询（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4250`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L160`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L249`）
- **feign-call** `com.shy.common.client.ProcessClient -> GET /server/process/getProcessLogWithFormByProcessId (xhy-api)`：触发条件：roundId == null 且申报记录存在（recordBo != null）时触发。调用 com.shy.common.client.ProcessClient#getProcessLogWithFormByProcessId（GET /server/process/getProcessLogWithFormByProcessId）获取申报表上传节点流程日志及表单数据（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L273-L277`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4253`）
- **feign-call** `com.shy.common.client.ProcessClient -> GET /server/process/getGroupUsersByGroupId (xhy-api)`：触发条件：roundId != null 且通过 userId、申报记录、轮次基础与状态校验且 round.getGroupId() != null 时触发。调用 com.shy.common.client.ProcessClient#getGroupUsersByGroupId（GET /server/process/getGroupUsersByGroupId）校验当前用户是否属于评审专家组（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L273-L275`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L120-L122`）
- **feign-call** `com.shy.common.client.ProcessClient -> GET /server/process/getProcessDocumentLogs (xhy-api)`：触发条件：roundId != null 且前述权限及轮次校验全部通过，且 record.getProcessId() != null 时触发。调用 com.shy.common.client.ProcessClient#getProcessDocumentLogs（GET /server/process/getProcessDocumentLogs）获取流程文档日志（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L125`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L167-L170`）
- **feign-call** `com.shy.common.client.ProcessClient -> GET /server/process/getProcessWithCurNode (xhy-api)`：触发条件：roundId != null 且前述校验与日志获取完成后，round.getStatus() 不等于 ExpertReviewRoundStatus.CLOSED 时触发。调用 com.shy.common.client.ProcessClient#getProcessWithCurNode（GET /server/process/getProcessWithCurNode）校验流程当前节点未变更（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L132`, `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L144-L148`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 recordId，或请求参数类型转换/绑定失败 → 由框架与 GlobeExceptionHandler 拦截返回 HTTP 200，业务码 443（缺参）或 445（类型转换/校验失败）（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L271-L272`）
- @LoginInfo 注入登录主体 XhyPrincipal 缺失（抛出 NoAuthorityException） → 由 GlobeExceptionHandler 拦截返回 HTTP 200，业务码 426（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L272`）
- roundId == null 时，根据 recordId 未查到申报记录（recordBo == null） → 抛出 ValidateException("申报记录不存在！")，返回 HTTP 200，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4250-L4251`）
- roundId != null 时，userId == null || userId <= 0 → 抛出 ValidateException("没有查看流程文档的权限")，返回 HTTP 200，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L110`）
- roundId != null 时，申报记录不存在、已逻辑删除或与当前 shId 不一致 → 抛出 ValidateException("申报记录不存在或无查看权限")，返回 HTTP 200，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L160-L162`）
- roundId != null 时，ExpertReviewRoundServiceImpl#getById 查询到的 roundBo 其 shId 与当前 shId 不一致 → 抛出 BizException("轮次信息错误")（HTTP 200，staticFacts 中 businessCode 为 null）（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L249-L251`）
- roundId != null 时，轮次为空/已删除/recordId 或 processId 或 shId 不匹配、轮次未开启或状态为 0/3、无 groupId 或当前用户不在专家组成员中 → 抛出对应提示的 ValidateException，返回 HTTP 200，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L114-L123`）
- roundId != null 且 record.getProcessId() == null → 不调用 ProcessClient#getProcessDocumentLogs，getLogs 直接返回空列表（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L166-L169`）
- roundId != null 且轮次状态为 ExpertReviewRoundStatus.CLOSED 时，round.getClosedAt() == null 或同轮次离开专家节点的边界日志数量不等于 1 → 分别抛出 ValidateException("无法确定本轮文档范围，请联系秘书处") 或 ValidateException("无法唯一确定本轮文档范围，请联系秘书处")，返回 HTTP 200，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L132-L143`）
- roundId != null 且轮次状态非 ExpertReviewRoundStatus.CLOSED 时，流程不存在、无当前节点或当前节点 ID 与 round.getNodeId() 不一致 → 抛出 ValidateException("评审节点已变更，请刷新后重试")，返回 HTTP 200，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L144-L149`）

### 5.4 静态不可判定 / 待核实项

- 未展开 projectDeclareRecordDao.findById、recordDao.findById、reviewRoundDao.findById 的底层 DAO/MyBatis 实现。
- ExpertReviewRoundServiceImpl#getById 中 reviewRoundDao.findById(roundId) 返回 null 时，第 250 行直接调用 roundBo.getShId() 未做空值判断；且 BizException("轮次信息错误") 对应的具体业务码在 staticFacts 中为 null，未在切片内展开全局异常处理映射。
- 未展开下游 xhy-api 服务中 ProcessServer 的 4 个接口（/server/process/getProcessLogWithFormByProcessId、/server/process/getGroupUsersByGroupId、/server/process/getProcessDocumentLogs、/server/process/getProcessWithCurNode）内部实现。
- 横切安全与监控切面（tenant.dev-inner-access-auth、auth.bearer-token、sign.request-signature、mybatis.slow-sql-log）以及枚举常量（ExpertReviewRoundStatus.CLOSED、ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC）的具体定义未包含在当前源码切片中。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.findById(recordId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4250` |
| `read` (SELECT) | `xhy_project_declare_record` | L273 if (roundId != null) | `recordDao.findById(recordId)` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L160` |
| `read` (SELECT) | `xhy_expert_review_round` | L273 if (roundId != null) | `reviewRoundDao.findById(roundId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L249` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/process/getProcessLogWithFormByProcessId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4253` |
| `xhy-api` | `GET /server/process/getGroupUsersByGroupId` | `MATCHED` | L273 if (roundId != null) | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L121` |
| `xhy-api` | `GET /server/process/getProcessDocumentLogs` | `MATCHED` | L273 if (roundId != null) | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L170` |
| `xhy-api` | `GET /server/process/getProcessWithCurNode` | `MATCHED` | L132 else !(Objects.equals(round.getStatus(),ExpertReviewRoundStatus.CLOSED)) | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L145` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(recordBo == null,"申报记录不存在！")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4251` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L273 if (roundId != null) | `AssertUtils.error(userId == null \|\| userId <= 0,"没有查看流程文档的权限")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L273 if (roundId != null) | `AssertUtils.error(roundId == null,"请重新从专家评审列表进入")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L112` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L273 if (roundId != null) | `AssertUtils.error(round == null \|\| Boolean.TRUE.equals(round.getDeleted()) \|\| !Objects.equals(recordId,round.getRecordId()) \|\| !Objects.equals(record.getProcess...` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L114` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L273 if (roundId != null) | `AssertUtils.error(round.getOpenedAt() == null \|\| round.getStatus() == null \|\| round.getStatus() == 0 \|\| round.getStatus() == 3,"当前轮次不可查看流程文档")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L118` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L273 if (roundId != null) | `AssertUtils.error(round.getGroupId() == null \|\| processClient.getGroupUsersByGroupId(shId,round.getGroupId()).stream().noneMatch(member -> Objects.equals(userId...` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L120` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L273 if (roundId != null) | `AssertUtils.error(record == null \|\| Boolean.TRUE.equals(record.getDeleted()) \|\| !Objects.equals(shId,record.getShId()),"申报记录不存在或无查看权限")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L161` |
| `com.shy.common.exception.BizException` | `-` | L250 if (!Objects.equals(roundBo.getShId(),shId)) | `new BizException("轮次信息错误")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L251` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L132 if (Objects.equals(round.getStatus(),ExpertReviewRoundStatus.CLOSED)) | `AssertUtils.error(round.getClosedAt() == null,"无法确定本轮文档范围，请联系秘书处")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L133` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L132 if (Objects.equals(round.getStatus(),ExpertReviewRoundStatus.CLOSED)) | `AssertUtils.error(boundaries.size() != 1,"无法唯一确定本轮文档范围，请联系秘书处")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L142` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L132 else !(Objects.equals(round.getStatus(),ExpertReviewRoundStatus.CLOSED)) | `AssertUtils.error(process == null \|\| process.getCurrentNode() == null \|\| !Objects.equals(process.getCurrentNode().getId(),round.getNodeId()),"评审节点已变更，请刷新后重试")` | `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L146` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsProjectDecController#getUploadApplyProcess(java.lang.Long,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L267-L278`
- `[L1 service]` `com.declare.service.DeclarationNodeDocumentService#getExpertApplyForms(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L102-L107`（条件：`L273 if (roundId != null)`）
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getUploadApplyProcess(java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4248-L4256`
- `[L2 service]` `com.declare.service.DeclarationNodeDocumentService#getExpertLogs(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L109-L127`（条件：`L273 if (roundId != null)`）
- `[L3 service]` `com.declare.service.DeclarationNodeDocumentService#requireRecord(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L159-L164`（条件：`L273 if (roundId != null)`）
- `[L3 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getById(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L247-L254`（条件：`L273 if (roundId != null)`）
- `[L3 service]` `com.declare.service.DeclarationNodeDocumentService#getLogs(com.declare.entity.bo.XhyProjectDeclareRecordBo)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L166-L171`（条件：`L273 if (roundId != null)`）
- `[L3 service]` `com.declare.service.DeclarationNodeDocumentService#filterBeforeRound(java.util.List,com.declare.entity.po.XhyExpertReviewRound)` → `xhy-declare-service/src/main/java/com/declare/service/DeclarationNodeDocumentService.java#L129-L157`（条件：`L273 if (roundId != null)`）
