# `GET /mms/declaration/expert/exportRecords` — 导出专家评审列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `1466b3ca97fffcba` |
| 声明路径模板 | `/mms/declaration/expert/exportRecords` |
| 解析后路径 | `/mms/declaration/expert/exportRecords` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsExpertReviewController#exportExpertRecords(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L62-L77` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：50） |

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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `userId` | `java.lang.Long` | 是 | - |  |
| `query` | `declarationId` | `java.lang.Long` | 否 | - |  |
| `query` | `reviewStatus` | `java.lang.Integer` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `auditResult` | `java.lang.String` | 否 | - |  |
| `query` | `groupId` | `java.lang.Long` | 否 | - |  |
| `query` | `history` | `java.lang.Integer` | 否 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/declaration/expert/exportRecords 校验申报主题非空后，复用专家评审列表查询逻辑（固定第 1 页、每页 10000 条、reviewStatus=1 已评审状态、publishStatus=1 上线主题）并经由多个 Process/Form/Api/User Feign 接口补全视图信息，基于首条记录获取节点与表单关联的评分模块表头及模块打分明细，最终生成“评审列表.xlsx”上传至对象存储 COS 并返回下载 URL（无数据库写操作）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 通过 Bearer Token 认证、请求签名校验与参数绑定后进入控制器 | 接收 GET 查询参数（shId、userId 必填，其余选填；非 String 必填参数空白串转 null），将 history 归一化为 1（历史记录）或 0（当前节点已评审），固定传入 publishStatus=1 调用 projectDeclarationService.exportExpertRecords | MmsExpertReviewController#exportExpertRecords, ProjectDeclarationServiceImpl#exportExpertRecords | 进入导出服务方法；缺参或类型错误分别返回 businessCode 443/445 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L62-L77` |
| 2 | 进入 exportExpertRecords 方法入口 | 校验 declarationId 非空；若为 null 则直接抛出 BizException("请选择申报主题") | ProjectDeclarationServiceImpl#exportExpertRecords | 确保申报主题 ID 存在，否则中断导出 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2936-L2938` |
| 3 | declarationId != null | 固定传 pageNum=1、pageSize=10000、reviewStatus=1 调用 getExpertRecords：内部通过 Feign ProcessClient#getGroupByUserIds（GET /server/process/getGroupByUserIds）及条件分支（workGroupId 与 declarationId 均非空）调用 Feign ProcessClient#listGroupIdsByExpertGroupId（GET /server/process/listGroupIdsByExpertGroupId）确定工作组范围，再执行 XhyExpertReviewRoundMapper.xml 动态 SQL 查询评审轮次与总数 | ProcessClient#getGroupByUserIds (/server/process/getGroupByUserIds), ProcessClient#listGroupIdsByExpertGroupId (/server/process/listGroupIdsByExpertGroupId), xhy_expert_review_round, xhy_project_declare_record, xhy_project_declaration, xhy_expert_review_submission | 获取最多 10000 条已评审轮次分页数据；若为空则将在导出方法 L2943-L2945 抛出 ValidateException("暂无可导出数据") | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2941-L2942`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2040-L2044`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L326`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L334`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L102-L165`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L167-L191` |
| 4 | CollUtil.isNotEmpty(reviewRounds.getRecords()) 且 reviewStatus == 1 | 当轮次记录非空时，补全提交记录（xhy_expert_review_submission）、申报主题（xhy_project_declaration）、申报记录（xhy_project_declare_record），并调用 Feign ProcessClient#getNodeByNodeIds（GET /server/process/getNodeByNodeIds）、ProcessClient#getCurOperateUserInfo（POST /server/process/getCurOperateUserInfo）及当 processTemplateIds 非空时调用 ProcessClient#getTemplateShowProcessByIds（GET /server/process/getTemplateShowProcessByIds） | xhy_expert_review_submission, xhy_project_declaration, xhy_project_declare_record, ProcessClient#getNodeByNodeIds (/server/process/getNodeByNodeIds), ProcessClient#getCurOperateUserInfo (/server/process/getCurOperateUserInfo), ProcessClient#getTemplateShowProcessByIds (/server/process/getTemplateShowProcessByIds) | 填充每条轮次的专家本人提交、节点名称、申报基础信息与流程操作人信息 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2046-L2094`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L163` |
| 5 | 轮次记录非空且 L2095 if (declarationId != null) | 当 declarationId != null 时调用 fillExpertViewColumns：调用 Feign FormClient#getListColumns（GET /server/form/getListColumns）、FormClient#getFields（GET /server/form/getFields）、FormClient#getFieldAnswers（POST /server/form/getFieldAnswers），并在 fillRecordStaticColumns 中按配置读取结果类型、专家组与轮次提交表并按条件调用 Feign ApiClient#getCompanyByIds（GET /server/company/getCompanyByIds，当 shownProps 含 auditCompanyShow）、ProcessClient#getGroupUsersByGroupIds（POST /server/process/getGroupUsersByGroupIds，当 groupIds 非空）及 UserClient#getByIds（GET /server/user/getByIds，当 submissions 非空） | FormClient#getListColumns (/server/form/getListColumns), FormClient#getFields (/server/form/getFields), FormClient#getFieldAnswers (/server/form/getFieldAnswers), ApiClient#getCompanyByIds (/server/company/getCompanyByIds), ProcessClient#getGroupUsersByGroupIds (/server/process/getGroupUsersByGroupIds), UserClient#getByIds (/server/user/getByIds), xhy_project_declaration_result_type, xhy_project_expert_group, xhy_project_expert_group_record | 补全专家视图动态列与静态关联列数据 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2095-L2097`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2110`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2114`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2137`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2146`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3192`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L314`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L317`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L737`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L211` |
| 6 | recordPages.getRecords() 非空；L114/L121/L132 决定是否查节点、回溯会审节点与查表单页 | 取首条评审记录查询 xhy_project_declare_record 获取 projectTypeId，并调用 projectExpertScoreCategoryService.list 构建动态评分模块表头：若 nodeId 有效则调用 Feign ProcessClient#getNodeByNodeId（GET /server/process/getNodeByNodeId），为 EXPERT_SIGN 节点时调用 ProcessClient#getNodesByTemplateId（GET /server/process/getNodesByTemplateId）回溯上一评审节点，查询 xhy_project_process_form 与表单后通过 Feign FormClient#getPageList（GET /server/form/getPageList）提取评分模块 ID 并查询 xhy_project_expert_score_category | xhy_project_declare_record, ProcessClient#getNodeByNodeId (/server/process/getNodeByNodeId), ProcessClient#getNodesByTemplateId (/server/process/getNodesByTemplateId), xhy_project_process_form, FormClient#getPageList (/server/form/getPageList), xhy_project_expert_score_category | 生成包含固定列与评分模块列的表头 heads；若记录为空或节点/申报校验失败抛出 ValidateException | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2943-L2961`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L113-L141`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L179-L183` |
| 7 | 已构建好导出表头 heads | 按 submissionIds 查询 xhy_project_expert_category_score_record 表获取各提交的模块分，遍历 reviewRoundBos 组装二维导出数据（缺失模块分按 0 填充，项目名称为空时降级取申报人），调用 ExcelUtils.writeExcel 生成 .xlsx 字节数组，再调用 COSClientUtils.uploadFile 上传至 COS 并返回文件 URL | xhy_project_expert_category_score_record, ExcelUtils#writeExcel, COSClientUtils#uploadFile | 上传 Excel 至 COS 并通过 ResponseUtil.ok 返回文件 URL（HTTP 200，businessCode 0） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2962-L2985`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L252-L255`, `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`, `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L75-L76` |

### 5.2 副作用汇总

- **object_storage_upload** `COSClientUtils#uploadFile (评审列表.xlsx)`：无数据库写操作（仅只读查询），通过 COSClientUtils.uploadFile 将生成的“评审列表.xlsx”字节流上传至对象存储 COS 并返回文件 URL（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2984-L2985`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`）
- **feign_call** `ProcessClient#getGroupByUserIds (/server/process/getGroupByUserIds)`：触发条件：查询专家评审列表时必调，调用 ProcessClient#getGroupByUserIds（GET /server/process/getGroupByUserIds，目标 xhy-api）获取用户所属工作组（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L326`）
- **feign_call** `ProcessClient#listGroupIdsByExpertGroupId (/server/process/listGroupIdsByExpertGroupId)`：触发条件：当 workGroupId != null && declarationId != null 时，调用 ProcessClient#listGroupIdsByExpertGroupId（GET /server/process/listGroupIdsByExpertGroupId，目标 xhy-api）过滤专家组关联流程组 ID（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L334`）
- **feign_call** `ProcessClient#getNodeByNodeIds (/server/process/getNodeByNodeIds)`：触发条件：当评审轮次分页查询结果非空时，调用 ProcessClient#getNodeByNodeIds（GET /server/process/getNodeByNodeIds，目标 xhy-api）批量获取节点名称（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2061`）
- **feign_call** `ProcessClient#getCurOperateUserInfo (/server/process/getCurOperateUserInfo)`：触发条件：当评审轮次分页查询结果非空时，调用 ProcessClient#getCurOperateUserInfo（POST /server/process/getCurOperateUserInfo，目标 xhy-api）获取流程当前操作人信息（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2074`）
- **feign_call** `ProcessClient#getTemplateShowProcessByIds (/server/process/getTemplateShowProcessByIds)`：触发条件：当评审轮次结果非空且存在非空 processTemplateIds 时，调用 ProcessClient#getTemplateShowProcessByIds（GET /server/process/getTemplateShowProcessByIds，目标 xhy-api）获取流程展示配置（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2082-L2084`）
- **feign_call** `FormClient#getListColumns (/server/form/getListColumns), FormClient#getFields (/server/form/getFields), FormClient#getFieldAnswers (/server/form/getFieldAnswers)`：触发条件：当评审轮次结果非空且 declarationId != null（L2095）进入 fillExpertViewColumns 时，调用 FormClient#getListColumns（GET /server/form/getListColumns，目标 xhy-api）、FormClient#getFields（GET /server/form/getFields，目标 xhy-api）及 FormClient#getFieldAnswers（POST /server/form/getFieldAnswers，目标 xhy-api）补全动态展示列（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2095-L2097`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2114`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2137`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2146`）
- **feign_call** `ApiClient#getCompanyByIds (/server/company/getCompanyByIds)`：触发条件：在 fillRecordStaticColumns 中当 shownProps 包含 "auditCompanyShow"（L2183）时，调用 ApiClient#getCompanyByIds（GET /server/company/getCompanyByIds，目标 xhy-api）查询审核单位信息（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3192`）
- **feign_call** `ProcessClient#getGroupUsersByGroupIds (/server/process/getGroupUsersByGroupIds), UserClient#getByIds (/server/user/getByIds)`：触发条件：在 fillExpertViewColumns 中当 groupIds 非空（L627）时调用 ProcessClient#getGroupUsersByGroupIds（POST /server/process/getGroupUsersByGroupIds，目标 xhy-api）；当 submissions 非空（L644）时调用 UserClient#getByIds（GET /server/user/getByIds，目标 xhy-api）（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646`）
- **feign_call** `ProcessClient#getNodeByNodeId (/server/process/getNodeByNodeId)`：触发条件：当导出数据非空且 nodeId != null && nodeId != 0 时，调用 ProcessClient#getNodeByNodeId（GET /server/process/getNodeByNodeId，目标 xhy-api）获取节点详情（ProjectExpertScoreCategoryServiceImpl#list 及 ProjectTypeServiceImpl#getFormId 均调用）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L183`）
- **feign_call** `ProcessClient#getNodesByTemplateId (/server/process/getNodesByTemplateId)`：触发条件：当 nodeBo 类型为 EXPERT_SIGN（会审节点，L121）时，调用 ProcessClient#getNodesByTemplateId（GET /server/process/getNodesByTemplateId，目标 xhy-api）追溯上一个评审节点（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L121-L122`）
- **feign_call** `FormClient#getPageList (/server/form/getPageList)`：触发条件：当节点对应的表单 formId 非空时，调用 FormClient#getPageList（GET /server/form/getPageList，目标 xhy-api）获取表单分页及关联的评分模块 ID（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L131-L135`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId 或 userId，或参数类型转换/绑定失败 → 由全局异常处理器返回 HTTP 200 及 businessCode 443（缺失参数）或 445（类型转换/校验失败）（`xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L69-L72`）
- declarationId 参数为 null → 抛出 BizException("请选择申报主题")（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2936-L2938`）
- 查询专家已评审记录列表（getExpertRecords）返回空集 → 抛出 ValidateException("暂无可导出数据")（businessCode 447）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2943-L2945`）
- 获取评分模块列表时 ProcessClient#getNodeByNodeId 返回 null，或查询项目申报不存在/租户不匹配 → 抛出 ValidateException("未找到节点信息") 或 ValidateException("项目申报不存在或无操作权限")（businessCode 447）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117-L120`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L180`）
- 会审节点（EXPERT_SIGN）未找到上一个评审节点，或表单页面未配置任何评分模块 ID → 评分模块列表返回空列表，导出表格仅保留固定列（项目类型、申报名称、申报日期、评审分数、评审结果、评审意见）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L121-L140`）
- Excel 表头异常（needHead 且 headers/clazz 均为 null） → 抛出 ValidateException("excel表头数据不能为空！")（businessCode 447）（`xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114`）
- 某条评审记录缺少某评分模块打分或申报项目名称为空白 → 项目名称为空白时降级取 declarer；缺失的模块分数默认填充 BigDecimal.ZERO（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2971`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2977`）

### 5.4 静态不可判定 / 待核实项

- 源码切片发生截断（保留 24/57 个核心方法，调用深度上限 8 跳过 1 处调用），getExpertUserReviewRound、fillExpertViewColumns、fillRecordStaticColumns、getCategoryScoreRecordBySubmissionIds 与 ExcelUtils#writeExcel 等方法正文未完全展开，部分条件分支与字段映射仅依据静态事实确认。
- XhyExpertReviewRoundMapper.xml 中 getExpertUserReviewRound 与 getExpertUserReviewRoundCount 的动态 SQL 标签（choose/foreach/if/otherwise/when）具体拼接条件未展示。
- 导出限制上限硬编码为 10000 条（L2941），若符合条件的已评审记录超过 10000 条是否截断或报错由下层分页实现决定，静态无法完整验证。
- 下游 xhy-api 各 Feign 服务端实现及 COS 存储桶/域名配置未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.findById(reviewRoundBo.getRecordId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2947` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findByIds(declareIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2066` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.findByIds(recordIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2070` |
| `read` (SELECT) | `xhy_project_expert_category_score_record` | 无条件 | `scoreRecordDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L252` |
| `read` (SELECT) | `xhy_project_expert_category_score_record` | 无条件 | `scoreRecordDao.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L255` |
| `read` (SELECT) | `xhy_expert_review_submission` | L2047 if (fillSubmission) | `submissionDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L163` |
| `read` (SELECT) | `xhy_project_declaration` | L2095 if (declarationId != null) | `projectDeclarationDao.findById(declarationId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2110` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.getById(declareId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L179` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `getBaseMapper().getExpertUserReviewRound(page,shId,groupIds,declarationId,auditResult,reviewStatus,userId,title,sortField,sortOrder,history,...` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L30` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L102-165` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `getBaseMapper().getExpertUserReviewRound(page,shId,groupIds,declarationId,auditResult,reviewStatus,userId,title,sortField,sortOrder,history,...` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L30` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L102-165` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `getBaseMapper().getExpertUserReviewRound(page,shId,groupIds,declarationId,auditResult,reviewStatus,userId,title,sortField,sortOrder,history,...` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L30` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L102-165` |
| `read` (SELECT) | `xhy_expert_review_submission` | 无条件 | `getBaseMapper().getExpertUserReviewRound(page,shId,groupIds,declarationId,auditResult,reviewStatus,userId,title,sortField,sortOrder,history,...` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L30` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L102-165` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `getBaseMapper()` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L30` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `getBaseMapper().getExpertUserReviewRoundCount(shId,groupIds,declarationId,auditResult,reviewStatus,userId,title,history,publishStatus)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L35` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L167-191` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `getBaseMapper().getExpertUserReviewRoundCount(shId,groupIds,declarationId,auditResult,reviewStatus,userId,title,history,publishStatus)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L35` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L167-191` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `getBaseMapper().getExpertUserReviewRoundCount(shId,groupIds,declarationId,auditResult,reviewStatus,userId,title,history,publishStatus)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L35` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L167-191` |
| `read` (SELECT) | `xhy_expert_review_submission` | 无条件 | `getBaseMapper().getExpertUserReviewRoundCount(shId,groupIds,declarationId,auditResult,reviewStatus,userId,title,history,publishStatus)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L35` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyExpertReviewRoundMapper.xml#L167-191` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `getBaseMapper()` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L35` |
| `read` (SELECT) | `xhy_project_expert_score_category` | 无条件 | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_expert_group` | L2189 if (shownProps.contains("groupName")) | `expertGroupDao.findByIds(groupIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L737` |
| `read` (SELECT) | `xhy_project_process_form` | 无条件 | `baseMapper.selectOne(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L43` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | L2186 if (shownProps.contains("declareResult")) | `projectDeclarationResultTypeDao.findByIds(resultTypeIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L211` |
| `read` (SELECT) | `xhy_expert_review_round` | L2198 if (shownProps.contains("expertScore")) | `reviewRoundDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L314` |
| `read` (SELECT) | `xhy_expert_review_round` | L2198 if (shownProps.contains("expertScore")) | `reviewRoundDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L317` |
| `read` (SELECT) | `xhy_project_expert_group_record` | L2189 if (shownProps.contains("groupName")) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_expert_review_submission` | L2198 if (shownProps.contains("expertScore")) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/process/getNodeByNodeIds` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2061` |
| `xhy-api` | `POST /server/process/getCurOperateUserInfo` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2074` |
| `xhy-api` | `GET /server/process/getTemplateShowProcessByIds` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2084` |
| `xhy-api` | `GET /server/process/getNodeByNodeId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L117` |
| `xhy-api` | `GET /server/process/getNodesByTemplateId` | `MATCHED` | L121 if (Objects.equals(nodeBo.getType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L122` |
| `xhy-api` | `GET /server/form/getPageList` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L135` |
| `xhy-api` | `GET /server/process/getGroupByUserIds` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L326` |
| `xhy-api` | `GET /server/process/listGroupIdsByExpertGroupId` | `MATCHED` | L333 if (workGroupId != null && declarationId != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L334` |
| `xhy-api` | `GET /server/form/getListColumns` | `MATCHED` | L2095 if (declarationId != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2114` |
| `xhy-api` | `GET /server/form/getFields` | `MATCHED` | L2095 if (declarationId != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2137` |
| `xhy-api` | `POST /server/form/getFieldAnswers` | `MATCHED` | L2095 if (declarationId != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2146` |
| `xhy-api` | `GET /server/process/getNodeByNodeId` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L183` |
| `xhy-api` | `GET /server/company/getCompanyByIds` | `MATCHED` | L2183 if (shownProps.contains("auditCompanyShow")) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3192` |
| `xhy-api` | `GET /server/user/getByIds` | `MATCHED` | L644 if (CollUtil.isNotEmpty(submissions)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646` |
| `xhy-api` | `POST /server/process/getGroupUsersByGroupIds` | `MATCHED` | L627 if (CollUtil.isNotEmpty(groupIds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L2936 if (declarationId == null) | `new BizException("请选择申报主题")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2937` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2943 if (CollUtil.isEmpty(recordPages.getRecords())) | `new ValidateException("暂无可导出数据")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2944` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L118 if (nodeBo == null) | `new ValidateException("未找到节点信息")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L119` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declaration == null \|\| !Objects.equals(declaration.getShId(),shId),"项目申报不存在或无操作权限")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L180` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 if (needHead && headers == null && clazz == null) | `new ValidateException("excel表头数据不能为空！")` | `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L114` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/50 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsExpertReviewController#exportExpertRecords(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertReviewController.java#L62-L77`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#exportExpertRecords(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2932-L2986`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getExpertRecords(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Long,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2035-L2099`
- `[L2 service]` `com.declare.service.impl.ProjectExpertScoreCategoryServiceImpl#list(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L112-L142`
- `[L2 service]` `com.declare.service.impl.ProjectExpertScoreCategoryServiceImpl#getCategoryScoreRecordBySubmissionIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectExpertScoreCategoryServiceImpl.java#L247-L256`
- `[L2 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L96-L98`
- `[L2 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,java.lang.String,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1145-L1156`
- `[L3 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getExpertUserReviewRound(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Long,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L320-L355`
- `[L3 service]` `com.declare.service.impl.ExpertReviewSubmissionServiceImpl#getUserSubmissionByRoundIds(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewSubmissionServiceImpl.java#L153-L164`（条件：`L2047 if (fillSubmission)`）
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillExpertViewColumns(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2101-L2157`（条件：`L2095 if (declarationId != null)`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectExpertScoreCategoryDaoImpl#getByDeclarationId(java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertScoreCategoryDaoImpl.java#L20-L27`（条件：`L114 if (nodeId == null || nodeId == 0)`）
- `[L3 other]` `com.shy.common.util.ProcessNodeUtils#getLastCommentNode(java.util.List,java.lang.Long)` → `xhy-common/src/main/java/com/shy/common/util/ProcessNodeUtils.java#L22-L64`（条件：`L121 if (Objects.equals(nodeBo.getType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode()))`）
- `[L3 service]` `com.declare.service.impl.ProjectTypeServiceImpl#getFormId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,boolean)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L176-L186`
- `[L3 service]` `com.declare.dao.impl.XhyProjectExpertScoreCategoryDaoImpl#findByIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertScoreCategoryDaoImpl.java#L29-L38`
- `[L3 other]` `com.shy.common.export.excel.ExcelUtils#writeExcel(java.util.List,java.lang.String,java.util.List,java.lang.Class,boolean,com.alibaba.excel.write.handler.WriteHandler[])` → `xhy-common/src/main/java/com/shy/common/export/excel/ExcelUtils.java#L100-L102`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L4 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#whitelistSortField(java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L357-L363`
- `[L4 service]` `com.declare.dao.impl.XhyExpertReviewRoundDaoImpl#getExpertUserReviewRound(com.declare.entity.common.XhyPage,java.lang.Integer,java.util.List,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Long,java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L26-L31`
- `[L4 service]` `com.declare.dao.impl.XhyExpertReviewRoundDaoImpl#getExpertUserReviewRoundCount(java.lang.Integer,java.util.List,java.lang.Long,java.lang.String,int,java.lang.Long,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewRoundDaoImpl.java#L33-L36`
- `[L4 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillRecordStaticColumns(java.lang.Integer,java.util.List,com.declare.entity.po.XhyProjectDeclaration,java.util.Set)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2159-L2204`（条件：`L2095 if (declarationId != null)`）
- `[L4 other]` `com.shy.common.util.ProcessNodeUtils#walkBackToComment(java.lang.Long,java.util.Map,java.util.Set)` → `xhy-common/src/main/java/com/shy/common/util/ProcessNodeUtils.java#L66-L97`（条件：`L121 if (Objects.equals(nodeBo.getType(),ProcessNodeTypeEnum.EXPERT_SIGN.getCode()))`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectProcessFormDaoImpl#getExist(java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectProcessFormDaoImpl.java#L22-L29`
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`
