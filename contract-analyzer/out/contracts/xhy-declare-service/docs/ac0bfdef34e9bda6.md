# `GET /admin/declaration/expert/expertSignVote/export` — 导出专家会审投票评审结果（按专家展示投票明细）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `ac0bfdef34e9bda6` |
| 声明路径模板 | `/admin/declaration/expert/expertSignVote/export` |
| 解析后路径 | `/admin/declaration/expert/expertSignVote/export` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminExpertGroupController#expertSignVoteExport(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L365-L370` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：70） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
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
| `query` | `groupId` | `java.lang.Long` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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
        "string",
        "null"
      ]
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端导出专家会审投票评审结果接口（GET /admin/declaration/expert/expertSignVote/export）。调用分页聚合逻辑拉取全部候选项目、投票组与投票人表决明细（按是否已发起投票及集合非空条件读取多张申报/评审/投票关联表并调用多个 VoteClient/VoteRosterClient/ProcessClient/FormClient/UserClient/ApiClient 远端服务），若未发起投票则抛出业务异常，否则将每名专家的投票状态（赞成/反对/弃权）及汇总结果生成 Excel 并上传至 COS 对象存储后返回下载地址。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无（管理端鉴权、签名校验、非 String 空白转 null 与 @RequestShId 注入通过后进入） | 接收 GET 请求参数 declareId、nodeId、groupId 及注入的租户 shId，调用 expertGroupService.expertSignVoteExport | AdminExpertGroupController#expertSignVoteExport, ExpertGroupServiceImpl#expertSignVoteExport | 进入专家会审投票结果导出主流程 | `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L365-L370` |
| 2 | 进入 expertSignVoteExport 方法后无条件执行 | 根据 declareId 查询 xhy_project_declaration 获取申报主题信息，并调用 expertSignVotePage(shId, declareId, nodeId, groupId, 1, Integer.MAX_VALUE) 获取全量投票分页数据与投票分组信息 | xhy_project_declaration, ExpertGroupServiceImpl#expertSignVotePage | 得到 declaration 及包含列表、投票组和投票名单的 ExpertSignVotePageVo | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1748-L1751` |
| 3 | expertSignVotePage 内判断 nodeVote == null | 在 expertSignVotePage 中查询 xhy_project_node_vote 获取节点投票配置；若 nodeVote == null，则走兜底分支调用 getDeclareRecords 查询申报记录列表（读取 xhy_project_expert_group_record、xhy_project_declare_record、xhy_project_declaration、xhy_expert_review_round、xhy_project_declaration_result_type、xhy_project_expert_group、xhy_expert_review_submission 等表），并调用 FormClient#getListColumns（GET /server/form/getListColumns）、FormClient#getFieldAnswers（POST /server/form/getFieldAnswers）以及在 auditCompanyIds 非空时调用 ApiClient#getCompanyByIds（GET /server/company/getCompanyByIds）后直接返回（此时 group 为 null） | xhy_project_node_vote, com.shy.common.client.FormClient (/server/form/getListColumns, /server/form/getFieldAnswers), com.shy.common.client.ApiClient (/server/company/getCompanyByIds) | 返回不含投票组信息的列表结果，将导致后续校验拦截并抛出未发起投票异常 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1493-L1505`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L98-L107`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupRecordMapper.xml#L128-L181`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L778`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L803`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L821` |
| 4 | expertSignVotePage 内 nodeVote != null；其中详情/评分/流程/用户补充调用仅在对应集合（recordIds、recordBoList、rounds、groupIds、submissions）非空或节点类型为 EXPERT_SIGN 时触发 | 当 nodeVote != null 时，在 expertSignVotePage 中分别调用 VoteClient#finalCommentInfoByGroupId（GET /server/vote/finalComment/infoByGroupId）、VoteClient#finalCommentVoteUsers（GET /server/vote/finalComment/voteUsers）与 VoteRosterClient#info（GET /server/voteRoster/info），同时查询 xhy_declare_vote_record_ref 与 xhy_expert_review_round 剔除已关闭记录并按 passCount 降序排序；当截断后的 recordBoList 非空时，装配流程、轮次与打分信息（读取 xhy_project_expert_group_record、xhy_expert_review_submission、xhy_project_expert_category_score_record、xhy_project_expert_score_category、xhy_project_process_form），并按条件调用 ProcessClient#getCurOperateUserInfo（POST /server/process/getCurOperateUserInfo）、ProcessClient#getNodesByTemplateId（GET /server/process/getNodesByTemplateId）、ProcessClient#getNodeByNodeId（GET /server/process/getNodeByNodeId）、FormClient#getPageList（GET /server/form/getPageList），以及在对应集合非空或会审节点分支下调用 ProcessClient#getNodeByNodeIds（GET /server/process/getNodeByNodeIds）、ProcessClient#getGroupUsersByGroupIds（POST /server/process/getGroupUsersByGroupIds）与 UserClient#getByIds（GET /server/user/getByIds） | com.shy.common.client.VoteClient (/server/vote/finalComment/infoByGroupId, /server/vote/finalComment/voteUsers), com.shy.common.client.VoteRosterClient (/server/voteRoster/info), com.shy.common.client.ProcessClient (/server/process/getCurOperateUserInfo, /server/process/getNodesByTemplateId, /server/process/getNodeByNodeIds, /server/process/getNodeByNodeId, /server/process/getGroupUsersByGroupIds), com.shy.common.client.FormClient (/server/form/getPageList), com.shy.common.client.UserClient (/server/user/getByIds), xhy_declare_vote_record_ref, xhy_expert_review_round | 组装完整的 ExpertSignVotePageVo（含投票项、投票人表决明细与名单 voters）；若节点或申报校验不通过则抛出 ValidateException（业务码 447） | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1506-L1588`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1596`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1618-L1636`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1471`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L529`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L604`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L122`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L135`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L183` |
| 5 | voteGroup == null | 校验 signVotePageVo.getGroup() 是否为空；若为空则直接抛出 BizException("未发起投票表决，无法导出") | ExpertGroupServiceImpl#expertSignVoteExport | 终止导出并返回业务异常提示 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1754-L1757` |
| 6 | voteGroup != null | 在 voteGroup != null 时，再次调用 VoteClient#finalCommentVoteUsers（GET /server/vote/finalComment/voteUsers）与 VoteClient#finalCommentInfoByGroupId（GET /server/vote/finalComment/infoByGroupId），结合 buildVoteIdToRecordIdMap（查询 xhy_declare_vote_record_ref）建立 recordId 到投票项与专家投票状态的映射 | com.shy.common.client.VoteClient (/server/vote/finalComment/voteUsers, /server/vote/finalComment/infoByGroupId), xhy_declare_vote_record_ref | 得到按表决项分组的投票人明细映射 voteUserMap 与 recordVoteMap | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1758-L1775`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1618-L1636` |
| 7 | 投票映射构建完成后顺序执行 | 按待评对象、专家得分、最终得分、评审结果（优先取修改后结果）、各投票人表决状态（1="赞成"、2="反对"、3="弃权"）及投票结果构造行数据与动态表头，调用 ExcelUtils.writeExcel 生成 Excel 字节数组，再调用 cosClientUtils.uploadFile 上传至 COS（"会审投票评审结果".xlsx）并返回文件 URL/路径 | ExcelUtils#writeExcel, COSClientUtils#uploadFile | 将结果封装为 ResponseUtil.ok(url) 返回（HTTP 200、业务码 0） | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1778-L1815`, `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`, `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L369` |

### 5.2 副作用汇总

- **external_storage_write** `COSClientUtils (CosFilePathEnum.EXCEL / FileSuffixEnum.XLSX)`：通过 COSClientUtils.uploadFile 将生成的 Excel 字节数组作为 xlsx 文件上传至对象存储并返回文件访问结果（文件前缀 "会审投票评审结果"）（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1815`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`）
- **feign_call** `com.shy.common.client.VoteClient (/server/vote/finalComment/infoByGroupId)`：在 expertSignVotePage 中当存在 nodeVote（L1494 未命中）时调用 VoteClient#finalCommentInfoByGroupId（GET /server/vote/finalComment/infoByGroupId）；在 expertSignVoteExport 中当 voteGroup != null 时再次调用该接口获取投票明细，目标服务 xhy-api（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1506`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1764`）
- **feign_call** `com.shy.common.client.VoteClient (/server/vote/finalComment/voteUsers)`：在 expertSignVotePage 中当存在 nodeVote 时调用 VoteClient#finalCommentVoteUsers（GET /server/vote/finalComment/voteUsers）；在 expertSignVoteExport 中当 voteGroup != null 时再次调用该接口拉取全部投票人明细，目标服务 xhy-api（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1513`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1758`）
- **feign_call** `com.shy.common.client.VoteRosterClient (/server/voteRoster/info)`：在 expertSignVotePage 中当存在 nodeVote 时调用 VoteRosterClient#info（GET /server/voteRoster/info，目标服务 xhy-api）获取本次 EQUAL 投票人名单（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1591-L1602`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1596`）
- **feign_call** `com.shy.common.client.FormClient (/server/form/getListColumns, /server/form/getFieldAnswers) & com.shy.common.client.ApiClient (/server/company/getCompanyByIds)`：仅当 nodeVote == null 时（在调用 getDeclareRecords 兜底查询分支内），调用 FormClient#getListColumns（GET /server/form/getListColumns）、FormClient#getFieldAnswers（POST /server/form/getFieldAnswers），以及在 CollUtil.isNotEmpty(auditCompanyIds) 时调用 ApiClient#getCompanyByIds（GET /server/company/getCompanyByIds），目标服务均为 xhy-api（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1494-L1496`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L778`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L803`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L821`）
- **feign_call** `com.shy.common.client.ProcessClient (/server/process/getCurOperateUserInfo, /server/process/getNodesByTemplateId, /server/process/getNodeByNodeIds, /server/process/getNodeByNodeId, /server/process/getGroupUsersByGroupIds), com.shy.common.client.FormClient (/server/form/getPageList), com.shy.common.client.UserClient (/server/user/getByIds)`：当存在 nodeVote 且排序分页后 recordBoList 非空（L1553 if (CollUtil.isNotEmpty(recordBoList))）时，在装配流程/轮次与打分信息的过程中调用 ProcessClient#getCurOperateUserInfo（POST /server/process/getCurOperateUserInfo）、ProcessClient#getNodesByTemplateId（GET /server/process/getNodesByTemplateId）、ProcessClient#getNodeByNodeId（GET /server/process/getNodeByNodeId）与 FormClient#getPageList（GET /server/form/getPageList）；并在后续条件分支（rounds 非空、groupIds 非空、submissions 非空、节点类型为 EXPERT_SIGN）下分别调用 ProcessClient#getNodeByNodeIds（GET /server/process/getNodeByNodeIds）、ProcessClient#getGroupUsersByGroupIds（POST /server/process/getGroupUsersByGroupIds）、UserClient#getByIds（GET /server/user/getByIds）及 ProcessClient#getNodesByTemplateId（GET /server/process/getNodesByTemplateId），目标服务均为 xhy-api（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1553-L1556`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1471`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L529`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L604`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L122`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L135`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L183`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 declareId 或 nodeId，或参数类型转换失败，或上下文 @RequestShId 注入缺失 → 分别由全局异常处理返回 HTTP 200 及业务码 443（缺参）、445（类型转换/校验失败）或 426（未授权/上下文缺失）（`xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L367-L368`）
- 当前节点与分组未查询到已发起的表决主记录（nodeVote == null），导致 signVotePageVo.getGroup() 为 null → expertSignVotePage 走未投票兜底分支返回记录列表后，expertSignVoteExport 抛出 BizException("未发起投票表决，无法导出")（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1493-L1505`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1754-L1757`）
- 查询节点信息时返回空（nodeBo == null） → 抛出 ValidateException("未找到节点信息")，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L119`）
- 项目申报不存在或租户归属不匹配（declaration == null || !Objects.equals(declaration.getShId(), shId)） → AssertUtils.error 抛出 ValidateException("项目申报不存在或无操作权限")，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L180`）
- Excel 导出参数校验失败（needHead 为 true 且 headers 与 clazz 均为空） → 抛出 ValidateException("excel表头数据不能为空！")，业务码 447（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`）
- 存在已关闭的申报记录，或分页截取后 recordIds / recordBoList 为空 → 移除已关闭记录对应的投票项；recordIds 或 recordBoList 为空时跳过对应的详情及评分/流程信息查询与组装（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1521-L1522`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1550-L1556`）
- 投票人未投票（voteStatus == null）或状态值非 1/2/3；或 declaration 为 null、voters 为 null、declareResultAfterEdit 为空白 → 投票状态 1/2/3 分别映射为 "赞成"/"反对"/"弃权"，其余或缺失映射为空串 ""；sheet 名回退为 "申报"；voters 为 null 时视为空列表；评审结果优先取 declareResultAfterEdit，否则回退取 declareResult（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1774-L1795`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1809`）

### 5.4 静态不可判定 / 待核实项

- 本接口调用链总计 77 个方法且深度受限（SLICE_TRUNCATED：源码切片仅保留前 24/77 个核心方法；DEPTH_TRUNCATED：深度 8 处跳过 1 处 CallerStackUtil#shyCallerChain 调用），且 getDeclareRecords、fillExpertScoreColumns、setProcessAndRoundInfo、buildScoreInfo、getEqualRosterVoters、getClosedRecordIds、COSClientUtils.uploadFile 及下层 ExpertReviewRoundServiceImpl / ProjectExpertScoreCategoryServiceImpl / ProjectTypeServiceImpl 等方法体未在切片中展开代码正文，其内部分支与字段转换细节无法仅凭切片完全确认。
- XhyProjectExpertGroupRecordMapper.xml#L128-L181 的 getRecordPageWithScore 包含 MyBatis 动态 <if> 标签，具体 SQL 条件拼接随入参动态变化。
- VoteClient、VoteRosterClient、ProcessClient、FormClient、UserClient、ApiClient 远端服务 xhy-api 的内部实现及 COS 对象存储外部环境配置均未在当前切片展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `declarationDao.findById(declareId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1748` |
| `read` (SELECT) | `xhy_declare_vote_record_ref` | 无条件 | `list(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L35` |
| `read` (SELECT) | `xhy_declare_vote_record_ref` | 无条件 | `list(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L46` |
| `read` (SELECT) | `xhy_project_node_vote` | 无条件 | `baseMapper.selectOne(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L43` |
| `read` (SELECT) | `xhy_project_expert_group_record` | L1494 if (nodeVote == null) | `baseMapper.getRecordPageWithScore(pageInfo,shId,declareId,groupId,projectTypeId,keyword,nodeId,sortByScore,asc,resultTypeId,excludeClosed)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L104` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupRecordMapper.xml#L128-181` |
| `read` (SELECT) | `xhy_project_declare_record` | L1494 if (nodeVote == null) | `baseMapper.getRecordPageWithScore(pageInfo,shId,declareId,groupId,projectTypeId,keyword,nodeId,sortByScore,asc,resultTypeId,excludeClosed)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L104` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupRecordMapper.xml#L128-181` |
| `read` (SELECT) | `xhy_project_declaration` | L1494 if (nodeVote == null) | `baseMapper.getRecordPageWithScore(pageInfo,shId,declareId,groupId,projectTypeId,keyword,nodeId,sortByScore,asc,resultTypeId,excludeClosed)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L104` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupRecordMapper.xml#L128-181` |
| `read` (SELECT) | `xhy_expert_review_round` | L1494 if (nodeVote == null) | `baseMapper.getRecordPageWithScore(pageInfo,shId,declareId,groupId,projectTypeId,keyword,nodeId,sortByScore,asc,resultTypeId,excludeClosed)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L104` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupRecordMapper.xml#L128-181` |
| `read` (SELECT) | `xhy_project_declaration` | L1494 if (nodeVote == null) | `declarationDao.findById(declareId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L763` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `reviewRoundDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L314` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `reviewRoundDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L317` |
| `read` (SELECT) | `xhy_project_expert_group_record` | L1550 if (CollUtil.isNotEmpty(recordIds)) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_expert_review_submission` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `submissionDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L150` |
| `read` (SELECT) | `xhy_project_declaration` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `declarationDao.findById(declareId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L528` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | L1494 if (nodeVote == null) | `projectDeclarationResultTypeDao.findByIds(resultTypeIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L211` |
| `read` (SELECT) | `xhy_project_expert_group_record` | L1494 if (nodeVote == null) | `groupRecordDao.getByRecordIds(shId,recordIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L732` |
| `read` (SELECT) | `xhy_project_expert_group` | L1494 if (nodeVote == null) | `expertGroupDao.findByIds(groupIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L737` |
| `read` (SELECT) | `xhy_expert_review_round` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `reviewRoundDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L280` |
| `read` (SELECT) | `xhy_expert_review_round` | L541 if (isSignNode) | `reviewRoundDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L707` |
| `read` (SELECT) | `xhy_expert_review_round` | L541 if (isSignNode) | `reviewRoundDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L711` |
| `read` (SELECT) | `xhy_project_declaration` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `projectDeclarationDao.getById(declareId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L179` |
| `read` (SELECT) | `xhy_project_expert_category_score_record` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_expert_score_category` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_expert_review_submission` | L1494 if (nodeVote == null) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_process_form` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `baseMapper.selectOne(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L43` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/vote/finalComment/voteUsers` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1758` |
| `xhy-api` | `GET /server/vote/finalComment/infoByGroupId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1764` |
| `xhy-api` | `GET /server/vote/finalComment/infoByGroupId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1506` |
| `xhy-api` | `GET /server/vote/finalComment/voteUsers` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1513` |
| `xhy-api` | `POST /server/process/getCurOperateUserInfo` | `MATCHED` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1471` |
| `xhy-api` | `GET /server/voteRoster/info` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1596` |
| `xhy-api` | `GET /server/company/getCompanyByIds` | `MATCHED` | L777 if (CollUtil.isNotEmpty(auditCompanyIds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L778` |
| `xhy-api` | `GET /server/form/getListColumns` | `MATCHED` | L1494 if (nodeVote == null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L803` |
| `xhy-api` | `POST /server/form/getFieldAnswers` | `MATCHED` | L1494 if (nodeVote == null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L821` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L529` |
| `xhy-api` | `POST /server/process/getGroupUsersByGroupIds` | `MATCHED` | L627 if (CollUtil.isNotEmpty(groupIds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629` |
| `xhy-api` | `GET /server/process/getNodeByNodeIds` | `MATCHED` | L602 if (CollUtil.isNotEmpty(rounds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L604` |
| `xhy-api` | `GET /server/process/getNodeByNodeId` | `MATCHED` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | L121 if (Objects.equals(nodeBo.getType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L122` |
| `xhy-api` | `GET /server/form/getPageList` | `MATCHED` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L135` |
| `xhy-api` | `GET /server/user/getByIds` | `MATCHED` | L644 if (CollUtil.isNotEmpty(submissions)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646` |
| `xhy-api` | `GET /server/process/getNodeByNodeId` | `MATCHED` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L183` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L1755 if (voteGroup == null) | `new BizException("未发起投票表决，无法导出")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1756` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L118 if (nodeBo == null) | `new ValidateException("未找到节点信息")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L119` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1553 if (CollUtil.isNotEmpty(recordBoList)) | `AssertUtils.error(declaration == null \|\| !Objects.equals(declaration.getShId(),shId),"项目申报不存在或无操作权限")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L180` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/70 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminExpertGroupController#expertSignVoteExport(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L365-L370`
- `[L1 service]` `com.declare.service.impl.ExpertGroupServiceImpl#expertSignVoteExport(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1746-L1816`
- `[L2 service]` `com.declare.service.impl.ExpertGroupServiceImpl#expertSignVotePage(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1487-L1589`
- `[L2 service]` `com.declare.service.impl.ExpertGroupServiceImpl#buildVoteIdToRecordIdMap(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1618-L1636`
- `[L2 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,java.lang.String,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`
- `[L3 service]` `com.declare.dao.impl.XhyProjectNodeVoteDaoImpl#getExistByNodeIdAndGroupId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectNodeVoteDaoImpl.java#L20-L31`
- `[L3 service]` `com.declare.service.impl.ExpertGroupServiceImpl#getDeclareRecords(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long,java.lang.String,java.lang.Long,boolean)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L473-L494`（条件：`L1494 if (nodeVote == null)`）
- `[L3 service]` `com.declare.dao.impl.XhyDeclareVoteRecordRefDaoImpl#findByGroupId(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L30-L36`
- `[L3 service]` `com.declare.service.impl.ExpertGroupServiceImpl#getClosedRecordIds(java.lang.Integer,java.lang.Long,java.util.Collection)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1604-L1616`
- `[L3 service]` `com.declare.dao.impl.XhyProjectExpertGroupRecordDaoImpl#getByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L37-L46`（条件：`L1550 if (CollUtil.isNotEmpty(recordIds))`）
- `[L3 service]` `com.declare.service.impl.ExpertGroupServiceImpl#setProcessAndRoundInfo(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1464-L1485`（条件：`L1553 if (CollUtil.isNotEmpty(recordBoList))`）
- `[L3 service]` `com.declare.service.impl.ExpertGroupServiceImpl#buildScoreInfo(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L497-L521`（条件：`L1553 if (CollUtil.isNotEmpty(recordBoList))`）
- `[L3 service]` `com.declare.service.impl.ExpertGroupServiceImpl#getEqualRosterVoters(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L1591-L1602`
- `[L3 service]` `com.declare.dao.impl.XhyDeclareVoteRecordRefDaoImpl#findByVoteIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyDeclareVoteRecordRefDaoImpl.java#L38-L47`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectLimitOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L40-L45`
- `[L4 service]` `com.declare.dao.impl.XhyProjectExpertGroupRecordDaoImpl#getRecordPageWithScore(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,boolean,boolean,java.lang.Long,boolean)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L98-L107`（条件：`L1494 if (nodeVote == null)`）
- `[L4 service]` `com.declare.service.impl.ExpertGroupServiceImpl#buildScoreInfo(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L497-L521`（条件：`L1494 if (nodeVote == null)`）
- `[L4 service]` `com.declare.service.impl.ExpertGroupServiceImpl#fillExpertScoreColumns(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L753-L832`（条件：`L1494 if (nodeVote == null)`）
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`
- `[L4 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L312-L318`
