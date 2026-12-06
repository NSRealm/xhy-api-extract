# `GET /mms/declaration/expert/detail` — 专家评审详情（含申报记录、轮次状态、评审表单）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `fc3304aa3bfa2efa` |
| 声明路径模板 | `/mms/declaration/expert/detail` |
| 解析后路径 | `/mms/declaration/expert/detail` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsExpertReviewController#expertCommentDetail(java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L81-L87` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：16） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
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
| `query` | `recordId` | `java.lang.Long` | 是 | - |  |
| `query` | `userId` | `java.lang.Long` | 是 | - |  |
| `query` | `roundId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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
        "formId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "评审表单 id"
        },
        "processLogId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "提交记录 id（已评审时有值）"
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
                "description": "逻辑删除"
              },
              "recordId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "docTemplate": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "required": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "此页是否必须提交"
              },
              "scoreLimit": {
                "type": [
                  "number",
                  "null"
                ]
              },
              "scoreMin": {
                "type": [
                  "number",
                  "null"
                ],
                "description": "页得分下限（打分表单）"
              },
              "nodeId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "showType": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个（i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致）"
              },
              "pageFieldAnswers": {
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
                      "description": "answerId"
                    },
                    "pageId": {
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
                    "userId": {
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
                      "x-jacksonRule": "CustomLongSeriali
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/declaration/expert/detail 用于查询专家评审详情。接口经鉴权、签名与参数绑定校验后，先读取申报记录、申报主题及申报材料表单（含按类型分页重组、流程当前操作人、节点可见表单页过滤、拒绝理由及子申报记录），再校验评审轮次并查询当前专家的提交状态与评审表单（待评审时回填自动计算字段，已评审时按提交记录 ID 加载答案）；若当前轮次为会审节点则回溯上一轮专家评审节点汇总得分；最后在开启盲评时过滤申报记录中对专家不可见的字段，组装返回 ExpertCommentDetailDto（全流程仅读库与调用表单/流程 Feign 服务，无写库操作）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 客户端请求 GET /mms/declaration/expert/detail | 接收 GET 请求，经横切认证（开发环境内网直连免登按 shId 注入租户或 Bearer Redis 会话认证）与全路径请求签名及防重放校验后，绑定必填查询参数 recordId、userId、roundId（非 String 空白串转为 null），并调用 projectDeclarationService.expertCommentDetailWithRound(recordId, roundId, userId)。 | MmsExpertReviewController#expertCommentDetail, ProjectDeclarationServiceImpl#expertCommentDetailWithRound | 参数缺失抛出 MissingServletRequestParameterException（业务码 443），类型/绑定失败返回业务码 445；校验通过则进入服务层。 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L81-L87` |
| 2 | 进入 expertCommentDetailWithRound | 调用 getRecordDetail(recordId)，依次查询申报记录与申报主题信息。 | xhy_project_declare_record, xhy_project_declaration | 任一记录为 null 时，AssertUtils.error 分别抛出 ValidateException("未找到申报记录！") 或 ValidateException("未找到申报主题信息！")（业务码 447）。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3546`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1643-L1650` |
| 3 | 申报记录与申报主题均存在 | 调用 declarationFormService.pageWithAnswer 获取申报材料表单结构及答案，通过 Feign FormClient GET /server/form/findByRecordId 拉取表单页与答案，并查询类型分页配置进行多级结构重组。 | com.shy.common.client.FormClient (/server/form/findByRecordId), xhy_project_declaration_type_page, xhy_project_declaration_type | 若返回的 pageAnswersBos 为空，抛出 ValidateException("未找到申报材料！")（业务码 447）；否则写入 declareRecord.formPages。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1653-L1659`, `xhy-declare-service/src/main/java/com/declare/service/impl/DeclarationFormServiceImpl.java#L130-L183`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypePageDaoImpl.java#L26`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclarationTypePageMapper.xml#L20-L33` |
| 4 | 条件分支：1) processTemplateId 非空且 processId 非空时调 ProcessClient；2) processUserBo 及 nodeId 非空时调 ProcessClient；3) status == -2 时调 ProcessClient；4) 子申报记录无条件查询。 | 在 getRecordDetail 中按条件补充流程操作人、过滤节点表单页、获取拒绝理由，并查询关联子申报记录（getRefSubRecordList）。 | com.shy.common.client.ProcessClient (/server/process/getCurOperateUserInfo), com.shy.common.client.ProcessClient (/server/process/getNodesByTemplateId), com.shy.common.client.ProcessClient (/server/process/getRefuseReasonByProcessId), xhy_project_declare_record | 分别调用 ProcessClient POST /server/process/getCurOperateUserInfo、GET /server/process/getNodesByTemplateId、GET /server/process/getRefuseReasonByProcessId 填充流程信息与过滤表单页，并从 xhy_project_declare_record 查询未删除子申报记录列表。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1661-L1685`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1602-L1613`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L392-L398`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| 5 | getRecordDetail 返回非空 recordBo | 在 expertCommentDetailWithRound 中再次查询申报主题信息 declarationBo，并调用 expertReviewRoundService.getById(shId, roundId) 查询与校验评审轮次，初始化 ExpertCommentDetailDto 基础属性。 | xhy_project_declaration, xhy_expert_review_round | 若 roundBo.shId 与 shId 不等抛出 BizException("轮次信息错误")；若 round == null 或 recordId 不匹配抛出 BizException("评审轮次不存在")；通过则填充申报记录、主题与轮次信息。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3547-L3566`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L248-L253` |
| 6 | 轮次校验通过后；若 round.getFormId() != null，按 submission 是否为 null 分别拉取空表单或已填表单。 | 调用 submissionService.getUserSubmissionByRoundId 查询当前专家在该轮次的提交记录，并按是否已提交加载评审表单。 | xhy_expert_review_submission, com.shy.common.client.FormClient (/server/form/findByRecordId), xhy_project_declaration, com.shy.common.client.FormClient (/server/form/fillAutoCalFieldAns) | 设置 submitStatus（无提交记录时为 0）；均通过 FormClient GET /server/form/findByRecordId 获取评审表单；未提交且存在 AUTO_CALC 字段时再查 xhy_project_declaration 并调 FormClient POST /server/form/fillAutoCalFieldAns 回填自动计算字段答案。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3568-L3594`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3626-L3638`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L167-L173` |
| 7 | Objects.equals(round.getNodeType(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode())（当前轮次为会审节点） | 获取上一轮专家评审得分：调用 expertReviewRoundService.getLastCommentRound，通过 Feign ProcessClient 查询流程节点并由 ProcessNodeUtils.getLastCommentNode 反向查找最近 EXPERT_COMMENT 节点，再按 recordId 与节点 ID 查询轮次汇总分。 | com.shy.common.client.ProcessClient (/server/process/getNodesByTemplateId), xhy_expert_review_round | 调用 ProcessClient GET /server/process/getNodesByTemplateId 及查询 xhy_expert_review_round，将 lastCommentScore 设为上一轮 summaryScore（未找到则为 BigDecimal.ZERO）。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3597-L3600`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L366-L374`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L561-L568`, `xhy-common/src/main/java/com/shy/common/util/ProcessNodeUtils.java#L33-L64` |
| 8 | 设置 blindReviewEnabled；若开启盲评且申报记录 formPages 非空，执行字段与空页过滤。 | 处理盲评字段过滤，并通过 ResponseUtil.ok 返回最终 DTO。 | ExpertCommentDetailDto, ResponseUtil#ok | 从申报记录 formPages 中移除 expertShow 为 false 的字段及由此产生的空答题组/空页（不影响评审表单），最终返回 HTTP 200、业务码 0 的 JSON 响应。 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3602-L3624`, `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L85-L86` |

### 5.2 副作用汇总

- **outbound_feign** `com.shy.common.client.FormClient -> GET /server/form/findByRecordId`：调用 FormClient GET /server/form/findByRecordId（3处触发条件）：1) getRecordDetail -> pageWithAnswer 时必调（fillAutoCal=false）获取申报材料表单及答案；2) expertCommentDetailWithRound 中 submission == null 且 round.getFormId() != null 时调用（recordId=null, fillAutoCal=true）获取待评审表单结构；3) submission != null 且 round.getFormId() != null 时调用（recordId=submission.getId(), fillAutoCal=true）获取已评审表单及答案。（`xhy-declare-service/src/main/java/com/declare/service/impl/DeclarationFormServiceImpl.java#L132`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3574-L3580`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3589-L3593`）
- **outbound_feign** `com.shy.common.client.FormClient -> POST /server/form/fillAutoCalFieldAns`：调用 FormClient POST /server/form/fillAutoCalFieldAns：当 submission == null 且 round.getFormId() != null，且表单中存在 paramType 为 AUTO_CALC 的字段时触发，用于回填自动计算字段答案。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3574-L3581`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3626-L3638`）
- **outbound_feign** `com.shy.common.client.ProcessClient -> POST /server/process/getCurOperateUserInfo`：调用 ProcessClient POST /server/process/getCurOperateUserInfo：当 declaration.getProcessTemplateId() != null 且申报记录的 processId 非空时触发，批量查询当前流程操作人信息。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1661-L1663`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1602-L1612`）
- **outbound_feign** `com.shy.common.client.ProcessClient -> GET /server/process/getNodesByTemplateId`：调用 ProcessClient GET /server/process/getNodesByTemplateId（2处触发条件）：1) getRecordDetail 中 declareRecord.getProcessUserBo() != null 且 nodeId != null 时调用，用于过滤当前节点顺序之后的绑定表单页；2) expertCommentDetailWithRound 中当前轮次 nodeType 为 ProcessNodeTypeEnum.EXPERT_SIGN 时调用，用于回溯上一轮专家评审节点。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1665-L1675`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L365-L370`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3597-L3598`）
- **outbound_feign** `com.shy.common.client.ProcessClient -> GET /server/process/getRefuseReasonByProcessId`：调用 ProcessClient GET /server/process/getRefuseReasonByProcessId：当 declareRecord.getStatus() == -2（拒绝申报）时触发，获取流程拒绝理由。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1678-L1680`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 recordId、userId 或 roundId（或传入空白字符串被非 String @RequestParam 解析器转为 null） → 触发 MissingServletRequestParameterException，由 GlobeExceptionHandler 捕获并返回 HTTP 200、业务码 443。（`xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L83-L84`）
- 查询参数 recordId、userId 或 roundId 类型转换或绑定失败（无法解析为 Long） → 触发 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 捕获并返回 HTTP 200、业务码 445。（`xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L83-L84`）
- 根据 recordId 未查询到申报记录（declareRecord == null） → getRecordDetail 内 AssertUtils.error 抛出 ValidateException("未找到申报记录！")，返回 HTTP 200、业务码 447（因此 expertCommentDetailWithRound L3547 的 recordBo == null 分支正常情况下不会触发）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1645-L1647`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3546-L3548`）
- 根据 declareRecord.getDeclarationId() 未查询到申报主题（declaration == null） → getRecordDetail 内 AssertUtils.error 抛出 ValidateException("未找到申报主题信息！")，返回 HTTP 200、业务码 447。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1649-L1650`）
- 申报材料表单页查询结果 pageAnswersBos 为空 → 抛出 ValidateException("未找到申报材料！")，返回 HTTP 200、业务码 447。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1653-L1657`）
- reviewRoundDao.findById(roundId) 返回 null，或轮次的 shId 与申报记录 shId 不一致，或 round.getRecordId() 与传入 recordId 不一致 → 若 findById(roundId) 返回 null，L250 调用 roundBo.getShId() 未判空会直接触发 NullPointerException；若 shId 不匹配，L251 抛出 BizException("轮次信息错误")；若 recordId 不匹配，L3556 抛出 BizException("评审轮次不存在")（staticFacts 中两条 BizException 的 businessCode 均未确定）。（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L248-L253`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3554-L3557`）
- 未指定 projectTypeId 时，若按类型分页的子页 ID 在 pageIdMap 中不存在 → L170 获取 declareFormPageBo 为 null，L171 调用 setProjectType 会触发 NullPointerException。（`xhy-declare-service/src/main/java/com/declare/service/impl/DeclarationFormServiceImpl.java#L167-L176`）

### 5.4 静态不可判定 / 待核实项

- XhyProjectDeclarationTypePageMapper.xml#L20-L33 包含动态 <if> 标签，具体 SQL 拼接逻辑与参数判空条件未在源码切片中展开。
- ProcessNodeUtils.getLastCommentNode 调用的私有辅助方法 walkBackToComment（L63）未在源码切片中提供，沿 passId 反向链多跳回溯及循环终止细节无法完全确认。
- BizException("轮次信息错误") 与 BizException("评审轮次不存在") 在 staticFacts.businessThrows 中的 businessCode 为 null，且全局异常处理器 GlobeExceptionHandler 与 ResponseUtil 源码未提供，无法确认 BizException 映射的具体业务码。
- 前置鉴权/签名/租户注入过滤器、MyBatis 慢 SQL 监控拦截器及下游 xhy-api（FormServer、ProcessServer）的内部实现与外部配置未在切片中展开。
- DAO 基础方法（findById、getById、selectLimitOne）及 AssertUtils.error 的具体实现未展开，但其对应读取表与异常类型已由 staticFacts 证实。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(recordBo.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3550` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.findById(recordId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1645` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.getById(declareRecord.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1649` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `reviewRoundDao.findById(roundId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L249` |
| `read` (SELECT) | `xhy_expert_review_submission` | 无条件 | `submissionDao.selectLimitOne(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L172` |
| `read` (SELECT) | `xhy_project_declaration` | L3576 if (formId != null) | `projectDeclarationDao.findById(recordBo.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3634` |
| `read` (SELECT) | `xhy_expert_review_round` | L3597 if (Objects.equals(round.getNodeType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) | `reviewRoundDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L562` |
| `read` (SELECT) | `xhy_expert_review_round` | L3597 if (Objects.equals(round.getNodeType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) | `reviewRoundDao.selectLimitOne(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L567` |
| `read` (SELECT) | `xhy_project_declaration_type_page` | 无条件 | `baseMapper.getTypePageBos(declareId,typeId,originPageId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypePageDaoImpl.java#L26` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclarationTypePageMapper.xml#L20-33` |
| `read` (SELECT) | `xhy_project_declaration_type` | 无条件 | `baseMapper.getTypePageBos(declareId,typeId,originPageId)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypePageDaoImpl.java#L26` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclarationTypePageMapper.xml#L20-33` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/form/findByRecordId` | `MATCHED` | L3576 if (formId != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3578` |
| `xhy-api` | `GET /server/form/findByRecordId` | `MATCHED` | L3589 if (round.getFormId() != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3590` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | L1665 if (declareRecord.getProcessUserBo() != null && declareRecord.getProcessUserBo().getNodeId() != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1666` |
| `xhy-api` | `GET /server/process/getRefuseReasonByProcessId` | `MATCHED` | L1678 if (declareRecord.getStatus() == -2) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1679` |
| `xhy-api` | `POST /server/form/fillAutoCalFieldAns` | `MATCHED` | L3576 if (formId != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3635` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | L3597 if (Objects.equals(round.getNodeType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L368` |
| `xhy-api` | `GET /server/form/findByRecordId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/DeclarationFormServiceImpl.java#L132` |
| `xhy-api` | `POST /server/process/getCurOperateUserInfo` | `MATCHED` | L1604 if (CommonUtil.collectionIsNotNull(processIds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1605` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3547 if (recordBo == null) | `new ValidateException("申报记录不存在")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3548` |
| `com.shy.common.exception.BizException` | `-` | L3555 if (round == null \|\| !Objects.equals(recordId,round.getRecordId())) | `new BizException("评审轮次不存在")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3556` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declareRecord == null,"未找到申报记录！")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1647` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declaration == null,"未找到申报主题信息！")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1650` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1655 if (CollUtil.isEmpty(pageAnswersBos)) | `new ValidateException("未找到申报材料！")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1656` |
| `com.shy.common.exception.BizException` | `-` | L250 if (!Objects.equals(roundBo.getShId(),shId)) | `new BizException("轮次信息错误")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L251` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsExpertReviewController#expertCommentDetail(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L81-L87`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#expertCommentDetailWithRound(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3543-L3624`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getRecordDetail(java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1643-L1686`
- `[L2 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getById(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L247-L254`
- `[L2 service]` `com.declare.service.impl.ExpertReviewSubmissionServiceImpl#getUserSubmissionByRoundId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L166-L173`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillAutoCalFieldAns(com.declare.entity.bo.XhyProjectDeclareRecordBo,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3626-L3638`（条件：`L3576 if (formId != null)`）
- `[L2 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getLastCommentRound(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L365-L374`（条件：`L3597 if (Objects.equals(round.getNodeType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode()))`）
- `[L3 service]` `com.declare.service.impl.DeclarationFormServiceImpl#pageWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/DeclarationFormServiceImpl.java#L120-L184`
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#setProcessUser(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1602-L1613`（条件：`L1661 if (declaration.getProcessTemplateId() != null)`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getRefSubRecordList(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L388-L398`
- `[L3 other]` `com.shy.common.util.ProcessNodeUtils#getLastCommentNode(java.util.List,java.lang.Long)` → `xhy-common/src/main/java/com/shy/common/util/ProcessNodeUtils.java#L22-L64`（条件：`L3597 if (Objects.equals(round.getNodeType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode()))`）
- `[L3 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getByRecordIdAndNodeId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L560-L568`（条件：`L3597 if (Objects.equals(round.getNodeType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode()))`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclarationTypePageDaoImpl#getTypePageBos(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypePageDaoImpl.java#L23-L27`
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`
- `[L4 other]` `com.shy.common.util.ProcessNodeUtils#walkBackToComment(java.lang.Long,java.util.Map,java.util.Set)` → `xhy-common/src/main/java/com/shy/common/util/ProcessNodeUtils.java#L66-L97`（条件：`L3597 if (Objects.equals(round.getNodeType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode()))`）
