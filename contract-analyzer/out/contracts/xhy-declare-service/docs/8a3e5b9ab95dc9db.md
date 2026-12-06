# `GET /mms/declaration/recordList` — mms查看用户的某个项目申报的申报记录

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `8a3e5b9ab95dc9db` |
| 声明路径模板 | `/mms/declaration/recordList` |
| 解析后路径 | `/mms/declaration/recordList` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsProjectDecController#getUserCommitList(com.declare.entity.dto.MmsDeclareRecordSearchDto,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L96-L103` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：26） |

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
| `modelAttribute` | `searchDto` | `com.declare.entity.dto.MmsDeclareRecordSearchDto` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |

#### 请求对象展开：`searchDto` (`com.declare.entity.dto.MmsDeclareRecordSearchDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `declarationId` | `java.lang.Long` | 否 | - |  |
| `declareId` | `java.lang.Long` | 否 | - | 旧查询参数 declareId，declarationId 为空时回落使用。 |
| `keyword` | `java.lang.String` | 否 | - |  |
| `recordCategory` | `com.declare.enums.MmsDeclareRecordCategoryEnum` | 否 | - |  |
| `projectTypeId` | `java.lang.Long` | 否 | - |  |
| `year` | `java.lang.Integer` | 否 | - | 年份筛选由服务层转换为左闭右开的申报时间范围。 |
| `startTime` | `java.util.Date` | 否 | - |  |
| `endTime` | `java.util.Date` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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
      "type": "object",
      "properties": {
        "countId": {
          "type": [
            "string",
            "null"
          ]
        },
        "current": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "maxLimit": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "optimizeCountSql": {
          "type": "boolean"
        },
        "orders": {
          "type": "array",
          "items": {
            "x-javaType": "com.baomidou.mybatisplus.core.metadata.OrderItem"
          }
        },
        "searchCount": {
          "type": "boolean"
        },
        "size": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "total": {
          "type": "integer",
          "x-javaType": "J"
        },
        "pages": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "haveBranch": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "协会是否启用分支。小程序和 MMS 申报列表据此决定是否展示所属。"
        },
        "allNum": {
          "type": [
            "integer",
            "null"
          ]
        },
        "doneNum": {
          "type": [
            "integer",
            "null"
          ]
        },
        "submittedNum": {
          "type": [
            "integer",
            "null"
          ],
          "description": "已正式提交记录数量，草稿不计入。"
        },
        "draftNum": {
          "type": [
            "integer",
            "null"
          ],
          "description": "草稿记录数量。"
        },
        "todoNum": {
          "type": [
            "integer",
            "null"
          ]
        },
        "list": {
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
              "declarationId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "项目申报id"
              },
              "userId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "提交人userId"
              },
              "memberId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "提交人memberId"
              },
              "companyId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "提交人companyId"
              },
              "recordNo": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "评审编号"
              },
              "projectType": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "项目类型"
              },
              "projectTypeId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "项目类型ID"
              },
              "resultTypeId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "全局评审结果"
              },
              "applyDoc": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "申请表格"
              },
              "reviewNo": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "评审编号"
              },
              "declarationSubject": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "申报主体类型  1 单位 2 个人"
              },
              "projectName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "项目名称"
              },
              "declarer": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "申报主体"
              },
              "declarerMobile": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "申报人联系方式"
              },
              "contactName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "申报联系人"
             
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/declaration/recordList 用于分页查询当前登录会员（若为单位管理员则包含同单位成员）的项目申报记录列表，无数据库写入。接口兼容旧参数 declareId、规范化草稿/年份/时间区间筛选，并读取多张本地业务表及调用多个 xhy-api Feign 接口对流程操作人、完成信息、动态表单答案、专家分组、审核单位、评审轮次详情、申报标题及申报结果进行聚合富化后返回分页结果。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入 GET /mms/declaration/recordList 控制器方法 | 接收查询参数 searchDto、分页参数 page（默认 1）与 size（默认 10）及 @LoginInfo 登录主体 principal，调用 getMmsUserCommitList；在 normalizeMmsSearch 中将空 declarationId 回落为 declareId，将空 recordCategory 设为 ALL | MmsProjectDecController#getUserCommitList, MmsDeclareRecordSearchDto | 完成筛选参数兼容与默认分类初始化 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L96-L103`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3059-L3060`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3101-L3109` |
| 2 | 参数规范化完成，进入项目归属与时间条件校验 | 若 declarationId 非空则调用 projectDeclarationDao.findById 读取 xhy_project_declaration 校验存在性及 shId 归属；随后执行时间条件规范化：DRAFT 清空年与起止时间；非草稿时若 year 与 startTime/endTime 同时存在则拒绝，否则将 year 展开为当年区间或将 endTime 向后偏移一天 | xhy_project_declaration | 项目不存在/无权限或年份与申报时间同时筛选时抛出 ValidateException（HTTP 200，业务码 447） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3061-L3062`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3111-L3142` |
| 3 | 项目与时间校验通过，进入可见用户范围展开 | 调用 getMmsUserIds 将当前 userId 加入列表，并通过 Feign 调用 UserClient#checkIsCompanyAdmin（GET /server/user/checkIsCompanyAdmin）；若返回 companyBo != null，则再通过 Feign 调用 UserClient#getByCompanyId（GET /server/user/getByCompanyId）并入该单位成员 ID 去重 | com.shy.common.client.UserClient -> GET /server/user/checkIsCompanyAdmin, com.shy.common.client.UserClient -> GET /server/user/getByCompanyId | 得到当前用户及（若为单位管理员时）同单位成员的去重 userIds 列表 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3063`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3079-L3089` |
| 4 | 用户 ID 列表准备完成 | 构造按 shId、deleted=0、userIds、recordCategory 状态（DRAFT 为 status=-99，SUBMITTED 为 status!=-99）、projectTypeId、declareTime 区间及关键词条件并按 createTime 降序分页查询；若 declarationId 非空则再次查询 xhy_project_declaration 获取 formId | XhyProjectDeclareRecordDaoImpl#getMmsUserCommitList, xhy_project_declaration | 获得分页申报记录 recordPage 及可选的 formId | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3064-L3066`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L214-L220`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L237-L261` |
| 5 | recordPage.getRecords() 非空时进入数据富化（L3147） | 当 recordPage.getRecords() 非空（L3147）时，若 processIds 非空（L3150、L1604）通过 Feign 调用 ProcessClient#getCurOperateUserInfo（POST /server/process/getCurOperateUserInfo）填充当前流程操作人；调用 setFinishInfo 批量查询并填充完成单位和人员；若 formId != null && !recordIds.isEmpty()（L3157）通过 Feign 调用 FormClient#getFieldAnswers（POST /server/form/getFieldAnswers）填充动态表单字段答案 | com.shy.common.client.ProcessClient -> POST /server/process/getCurOperateUserInfo, com.shy.common.client.FormClient -> POST /server/form/getFieldAnswers | 完成分页记录的当前操作人、完成信息与动态表单答案回填 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3147-L3162`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1602-L1613`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3198-L3210` |
| 6 | recordPage.getRecords() 非空（L3147）且存在记录 ID（L3166）时 | 在 recordPage.getRecords() 非空分支内，调用 fillGroupName（经 XML 动态 foreach 查询 xhy_project_expert_group_record 与 xhy_project_expert_group）与 fillAuditCompanyShow（通过 Feign 调用 ApiClient#getCompanyByIds，GET /server/company/getCompanyByIds）；若 !recordIds.isEmpty()（L3166），查询 xhy_expert_review_round 表并在 groupIds 非空（L627）时通过 Feign 调用 ProcessClient#getGroupUsersByGroupIds（POST /server/process/getGroupUsersByGroupIds）、在 submissions 非空（L644）时通过 Feign 调用 UserClient#getByIds（GET /server/user/getByIds），按 processId 回填 roundInfos | xhy_project_expert_group_record, xhy_project_expert_group, com.shy.common.client.ApiClient -> GET /server/company/getCompanyByIds, xhy_expert_review_round, com.shy.common.client.ProcessClient -> POST /server/process/getGroupUsersByGroupIds, com.shy.common.client.UserClient -> GET /server/user/getByIds | 完成专家分组名称、审核单位名称及评审轮次详情回填 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3164-L3171`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L85`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3192`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L314`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L317`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646` |
| 7 | 列表记录后处理完成（不依赖 records 非空外层分支） | 调用 setDecTitle 查询 xhy_project_declaration 并通过 Feign 调用 ProcessClient#getTemplateShowProcessByIds（GET /server/process/getTemplateShowProcessByIds）补齐申报标题与展示流程；调用 setDeclareResult 查询 xhy_project_declaration_result_type 补齐申报结果；最终由 ResponseUtil.ok 包装返回 | xhy_project_declaration, com.shy.common.client.ProcessClient -> GET /server/process/getTemplateShowProcessByIds, xhy_project_declaration_result_type | 返回 HTTP 200（业务码 0）及富化后的 XhyPage<XhyProjectDeclareRecordBo> 分页数据 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3173-L3174`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2211`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2220`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L211`, `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L102` |

### 5.2 副作用汇总

- **db-read** `xhy_project_declaration, xhy_project_expert_group_record, xhy_project_expert_group, xhy_expert_review_round, xhy_project_declaration_result_type`：无数据库写入操作（staticFacts.tablesWritten 为空）；存在对 xhy_project_declaration、xhy_project_expert_group_record、xhy_project_expert_group、xhy_expert_review_round、xhy_project_declaration_result_type 及分页申报记录与完成人员/单位信息的只读查询（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3066`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3115`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2211`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L85`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L314`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L317`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L211`）
- **feign-call** `com.shy.common.client.UserClient -> GET /server/user/checkIsCompanyAdmin (xhy-api)`：触发条件：每次调用接口在 getMmsUserIds 中无条件触发。调用 com.shy.common.client.UserClient#checkIsCompanyAdmin（GET /server/user/checkIsCompanyAdmin）判断当前用户是否为单位管理员（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3083`）
- **feign-call** `com.shy.common.client.UserClient -> GET /server/user/getByCompanyId (xhy-api)`：触发条件：checkIsCompanyAdmin 返回 companyBo != null（即当前用户为单位管理员）时触发。调用 com.shy.common.client.UserClient#getByCompanyId（GET /server/user/getByCompanyId）查询该单位下的全部成员用户 ID（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3084-L3086`）
- **feign-call** `com.shy.common.client.ProcessClient -> POST /server/process/getCurOperateUserInfo (xhy-api)`：触发条件：recordPage.getRecords() 非空（L3147）且存在非空 processIds（L3150、L1604）时触发。调用 com.shy.common.client.ProcessClient#getCurOperateUserInfo（POST /server/process/getCurOperateUserInfo）批量获取当前流程操作人信息（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3147-L3152`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1604-L1606`）
- **feign-call** `com.shy.common.client.FormClient -> POST /server/form/getFieldAnswers (xhy-api)`：触发条件：recordPage.getRecords() 非空（L3147）且 formId != null && !recordIds.isEmpty()（L3157）时触发。调用 com.shy.common.client.FormClient#getFieldAnswers（POST /server/form/getFieldAnswers）批量获取动态表单字段答案（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3147`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3157-L3159`）
- **feign-call** `com.shy.common.client.ApiClient -> GET /server/company/getCompanyByIds (xhy-api)`：触发条件：recordPage.getRecords() 非空（L3147）时进入 fillAuditCompanyShow 触发。调用 com.shy.common.client.ApiClient#getCompanyByIds（GET /server/company/getCompanyByIds）批量获取审核单位信息（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3147`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3165`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3192`）
- **feign-call** `com.shy.common.client.ProcessClient -> POST /server/process/getGroupUsersByGroupIds (xhy-api)`：触发条件：recordPage.getRecords() 非空（L3147）、!recordIds.isEmpty()（L3166）且专家轮次详情中 CollUtil.isNotEmpty(groupIds)（L627）时触发。调用 com.shy.common.client.ProcessClient#getGroupUsersByGroupIds（POST /server/process/getGroupUsersByGroupIds）批量获取专家组成员信息（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3166-L3167`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629`）
- **feign-call** `com.shy.common.client.UserClient -> GET /server/user/getByIds (xhy-api)`：触发条件：recordPage.getRecords() 非空（L3147）、!recordIds.isEmpty()（L3166）且专家轮次提交记录中 CollUtil.isNotEmpty(submissions)（L644）时触发。调用 com.shy.common.client.UserClient#getByIds（GET /server/user/getByIds）批量获取用户信息（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3166-L3167`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646`）
- **feign-call** `com.shy.common.client.ProcessClient -> GET /server/process/getTemplateShowProcessByIds (xhy-api)`：触发条件：enrichMmsRecordPage 中调用 setDecTitle 触发（staticFacts 中 branch 为 null）。调用 com.shy.common.client.ProcessClient#getTemplateShowProcessByIds（GET /server/process/getTemplateShowProcessByIds）获取流程模板展示信息（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3173`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2220`）

### 5.3 边界条件与异常分支

- 请求参数类型转换或绑定失败 → 由框架与 GlobeExceptionHandler 拦截返回 HTTP 200，业务码 445（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L98-L99`）
- @LoginInfo 注入登录主体 XhyPrincipal 缺失（抛出 NoAuthorityException） → 由 GlobeExceptionHandler 拦截返回 HTTP 200，业务码 426（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L100`）
- searchDto.getDeclarationId() != null 时，查询 xhy_project_declaration 不存在或 declaration.getShId() 与登录 shId 不一致 → 抛出 ValidateException("项目申报不存在或无权限")，返回 HTTP 200，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3111-L3117`）
- recordCategory != DRAFT 且同时传入了 year 与 startTime/endTime → 抛出 ValidateException("年份与申报时间不能同时筛选")，返回 HTTP 200，业务码 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3127-L3129`）
- recordCategory == DRAFT 时传入了 year、startTime 或 endTime → 服务端自动将 year、startTime、endTime 置为 null 并忽略日期筛选条件（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3120-L3126`）
- 未指定 declarationId（包括 declareId 回落仍为 null）时 → formId 传 null，不查询单条 xhy_project_declaration，且跳过 FormClient#getFieldAnswers 调用（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3065-L3067`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3157`）
- recordPage.getRecords() 为空或 null 时 → 跳过 setProcessUser、setFinishInfo、FormClient#getFieldAnswers、fillGroupName、fillAuditCompanyShow 及评审轮次详情查询，仍会执行 setDecTitle 与 setDeclareResult（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3147-L3174`, `xhy-common/src/main/java/com/shy/common/util/CommonUtil.java#L709-L711`）

### 5.4 静态不可判定 / 待核实项

- 未展开下层方法 fillGroupName、fillAuditCompanyShow、ExpertReviewRoundServiceImpl#getByRecordIdsWithDetail、setDecTitle、setDeclareResult、buildTitleSearchWrapper、projectDeclareRecordUserDao#getNameMapByRecordIds 与 projectDeclareRecordCompanyDao#getNameMapByRecordIds 的完整源码实现（例如 setDecTitle 与 fillAuditCompanyShow 内部是否对空集合做短路判空无法从当前切片直接确认）。
- XhyProjectExpertGroupRecordDaoImpl#getByRecordIds 对应的 XhyProjectExpertGroupRecordMapper.xml#L65-75 包含 <foreach> 动态 SQL 标签，具体 SQL 文本未包含在 sourceSlices 中；XhyProjectDeclareRecordDaoImpl#getMmsUserCommitList、projectDeclareRecordUserDao 与 projectDeclareRecordCompanyDao 实际访问的表名未在 staticFacts.tablesRead 中单独列出。
- 未展开下游 xhy-api 服务中 8 个 Feign 目标接口（UserServer、FormServer、ProcessServer、CompanyServer）的内部逻辑与异常行为。
- 横切切面（tenant.dev-inner-access-auth、auth.bearer-token、sign.request-signature、mybatis.slow-sql-log）的具体实现未包含在当前源码切片中。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(searchDto.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3066` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(declarationId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3115` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findByIds(decIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2211` |
| `read` (SELECT) | `xhy_project_expert_group_record` | L3147 if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) | `baseMapper.getByRecordIds(shId,recordIds)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L85` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupRecordMapper.xml#L65-75` |
| `read` (SELECT) | `xhy_project_expert_group` | L3147 if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) | `baseMapper.getByRecordIds(shId,recordIds)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L85` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupRecordMapper.xml#L65-75` |
| `read` (SELECT) | `xhy_expert_review_round` | L3166 if (!recordIds.isEmpty()) | `reviewRoundDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L314` |
| `read` (SELECT) | `xhy_expert_review_round` | L3166 if (!recordIds.isEmpty()) | `reviewRoundDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L317` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | 无条件 | `projectDeclarationResultTypeDao.findByIds(resultTypeIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L211` |
| `read` (SELECT) | `xhy_expert_review_submission` | L3166 if (!recordIds.isEmpty()) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/user/checkIsCompanyAdmin` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3083` |
| `xhy-api` | `GET /server/user/getByCompanyId` | `MATCHED` | L3084 if (companyBo != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3085` |
| `xhy-api` | `POST /server/form/getFieldAnswers` | `MATCHED` | L3157 if (formId != null && !recordIds.isEmpty()) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3159` |
| `xhy-api` | `POST /server/process/getCurOperateUserInfo` | `MATCHED` | L1604 if (CommonUtil.collectionIsNotNull(processIds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1605` |
| `xhy-api` | `GET /server/company/getCompanyByIds` | `MATCHED` | L3147 if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3192` |
| `xhy-api` | `GET /server/process/getTemplateShowProcessByIds` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2220` |
| `xhy-api` | `GET /server/user/getByIds` | `MATCHED` | L644 if (CollUtil.isNotEmpty(submissions)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646` |
| `xhy-api` | `POST /server/process/getGroupUsersByGroupIds` | `MATCHED` | L627 if (CollUtil.isNotEmpty(groupIds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declaration == null \|\| !Objects.equals(shId,declaration.getShId()),"项目申报不存在或无权限")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3116` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3127 if (searchDto.getYear() != null) | `AssertUtils.error(searchDto.getStartTime() != null \|\| searchDto.getEndTime() != null,"年份与申报时间不能同时筛选")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3129` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/26 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsProjectDecController#getUserCommitList(com.declare.entity.dto.MmsDeclareRecordSearchDto,java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L96-L103`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getMmsUserCommitList(java.lang.Integer,java.lang.Long,com.declare.entity.dto.MmsDeclareRecordSearchDto,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3058-L3069`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#normalizeMmsSearch(com.declare.entity.dto.MmsDeclareRecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3101-L3109`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#validateMmsDeclaration(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3111-L3117`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#normalizeMmsSearchTime(com.declare.entity.dto.MmsDeclareRecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3119-L3142`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getMmsUserIds(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3079-L3089`
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getMmsUserCommitList(java.lang.Integer,java.util.List,com.declare.entity.dto.MmsDeclareRecordSearchDto,java.lang.Integer,java.lang.Integer)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L214-L220`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#enrichMmsRecordPage(java.lang.Integer,com.declare.entity.common.XhyPage,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3144-L3176`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#buildMmsUserCommitWrapper(java.lang.Integer,java.util.List,com.declare.entity.dto.MmsDeclareRecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L237-L261`
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#setProcessUser(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1602-L1613`（条件：`L3150 if (CommonUtil.collectionIsNotNull(processIds))`）
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#setFinishInfo(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3198-L3210`（条件：`L3147 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillGroupName(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1585-L1599`（条件：`L3147 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillAuditCompanyShow(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3185-L3196`（条件：`L3147 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L3 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getByRecordIdsWithDetail(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L617-L623`（条件：`L3166 if (!recordIds.isEmpty())`）
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#setDecTitle(com.declare.entity.common.XhyPage)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2206-L2226`
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#setDeclareResult(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L3178-L3183`
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#buildTitleSearchWrapper(java.lang.String,java.lang.Long,com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L378-L386`
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclareRecordUserDaoImpl#getNameMapByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordUserDaoImpl.java#L48-L57`（条件：`L3147 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectDeclareRecordCompanyDaoImpl#getNameMapByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L51-L61`（条件：`L3147 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L4 service]` `com.declare.dao.impl.XhyProjectExpertGroupRecordDaoImpl#getGroupNameByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L80-L87`（条件：`L3147 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L4 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L312-L318`（条件：`L3166 if (!recordIds.isEmpty())`）
- `[L4 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#fillSubmissions(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L638-L656`（条件：`L3166 if (!recordIds.isEmpty())`）
- `[L4 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#fillGroupUsers(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L625-L636`（条件：`L3166 if (!recordIds.isEmpty())`）
- `[L4 service]` `com.declare.service.impl.ProjectResultTypeServiceImpl#getByIds(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectResultTypeServiceImpl.java#L206-L213`
