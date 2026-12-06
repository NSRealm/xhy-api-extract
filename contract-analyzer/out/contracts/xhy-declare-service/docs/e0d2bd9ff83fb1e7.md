# `POST /admin/declaration/recordList` — 申报记录

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `e0d2bd9ff83fb1e7` |
| 声明路径模板 | `/admin/declaration/recordList` |
| 解析后路径 | `/admin/declaration/recordList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminProjectDeclarationController#recordList(java.lang.Integer,com.declare.entity.dto.RecordSearchDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L173-L179` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：27） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `body` | `recordSearchDto` | `com.declare.entity.dto.RecordSearchDto` | 是 | - |  |

#### 请求对象展开：`recordSearchDto` (`com.declare.entity.dto.RecordSearchDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `exportTitle` | `java.lang.String` | 否 | - |  |
| `needAttachments` | `java.lang.Boolean` | 否 | - |  |
| `needPage` | `java.lang.Boolean` | 否 | - |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `sortField` | `java.lang.String` | 否 | - | 列表排序字段以及排序方式 |
| `sortType` | `java.lang.String` | 否 | - |  |
| `keyword` | `java.lang.String` | 否 | - | 通用搜的关键字 |
| `page` | `java.lang.Integer` | 是 | NotNull, Min | 分页。page/size 只在分页查询的校验组 {@link Valid.Page} 下必填，导出、详情等不分页入参不受影响。 |
| `size` | `java.lang.Integer` | 是 | NotNull, Min |  |
| `searchCondition` | `java.util.List<com.shy.common.vo.SearchFieldVo>` | 否 | - |  |
| `searchCondition[].staticFieldId` | `java.lang.Long` | 否 | - | 默认字段的常量id |
| `searchCondition[].fieldId` | `java.lang.Long` | 否 | - |  |
| `searchCondition[].fieldName` | `java.lang.String` | 否 | - |  |
| `searchCondition[].fieldProperty` | `java.lang.String` | 否 | - |  |
| `searchCondition[].canVague` | `java.lang.Boolean` | 否 | - | 是否支持模糊查询 |
| `searchCondition[].select` | `boolean` | 否 | - | 是否是下拉选择 |
| `searchCondition[].region` | `boolean` | 否 | - | 是否是区域选择 |
| `searchCondition[].isBiz` | `boolean` | 否 | - | 是否是业务字段 |
| `searchCondition[].keyword` | `java.lang.String` | 否 | - | 输入的关键字 |
| `searchCondition[].optionId` | `java.lang.String` | 否 | - | 选项id |
| `searchCondition[].optionIds` | `java.util.List<java.lang.String>` | 否 | - | 多选条件的选项id列表；同一字段内按任一选项命中 |
| `searchCondition[].paramType` | `java.lang.String` | 否 | - | 字段类型 |
| `searchCondition[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `searchCondition[].idxName` | `java.lang.String` | 否 | - |  |
| `searchCondition[].startTime` | `java.lang.String` | 否 | - | 日期类型的字段选择的时区间 |
| `searchCondition[].endTime` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - |  |
| `searchCondition[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `searchCondition[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `searchCondition[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `searchCondition[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `searchCondition[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `searchCondition[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `searchCondition[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `searchCondition[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `searchCondition[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `searchCondition[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `searchCondition[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `searchCondition[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `searchCondition[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `searchCondition[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `searchCondition[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `searchCondition[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `searchCondition[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `searchCondition[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `searchCondition[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `searchCondition[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |
| `searchCondition[].formParamLimit.tableShow` | `java.lang.Boolean` | 否 | - | 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入 |
| `searchCondition[].formParamLimit.selectWithNum` | `java.lang.Boolean` | 否 | - | 选项是否可以选中后输入数量 |
| `searchCondition[].formParamLimit.dateStartTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `searchCondition[].formParamLimit.dateEndTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `searchCondition[].formParamLimit.regionLimit` | `java.lang.String` | 否 | - | 省市区限制 |
| `searchCondition[].formParamLimit.regionSize` | `java.lang.String` | 否 | - | 省市区级层 |
| `searchCondition[].formParamLimit.dateSize` | `java.lang.String` | 否 | - | 日期级层 day month year |
| `searchCondition[].formParamLimit.statMethod` | `java.lang.String` | 否 | - | 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先） |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端按多维条件分页查询项目申报记录，串联本地多表查询与 xhy-api 的流程、表单、单位、用户等远程服务，回填审核单位、评审轮次、表单字段答案、完成单位/人员、合并辅申报明细、当前流程操作人及工作组名称（纯读无写库）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求通过管理端认证、签名校验及 @RequestShId 注入后进入 recordList 接口 | 使用上下文注入的租户 ID 强制覆盖请求体中的 recordSearchDto.shId，并委托 ProjectDeclarationServiceImpl#getRecordPage 执行查询 | RecordSearchDto | 防止越权传入他家 shId，进入服务层构造查询条件 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L173-L178` |
| 2 | 进入 getRecordPage 方法，其中：searchNodeId != null 时调用 Feign com.shy.common.client.ProcessClient (/server/process/getProcessIdsByNodeId)；expertGroupId != null 时查询 xhy_project_expert_group_record；searchCondition 非空时调用 Feign com.shy.common.client.FormClient (/server/form/searchRecord) | 调用 buildSearchCondition 校验排序字段，按节点、单位/完成人关键词、专家工作组及表单条件依次过滤，若任一条件无匹配或交集为空则提前返回 false | RecordSearchDto, xhy_project_declaration, xhy_project_expert_group_record, com.shy.common.client.ProcessClient (/server/process/getProcessIdsByNodeId), com.shy.common.client.FormClient (/server/form/searchRecord) | 若 buildSearchCondition 返回 false，getRecordPage 直接返回 XhyPage.empty()；否则写入过滤后的 processIds 与 recordIds 并继续 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1370-L1373`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1491-L1582`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| 3 | buildSearchCondition 返回 true | 根据 declarationId 查询申报配置，并调用 selectRecordPage 分页查询申报记录主列表 | xhy_project_declaration, xhy_project_declare_record, xhy_project_declaration_result_log, xhy_project_declaration_result_type, xhy_project_declare_record_company, xhy_expert_review_round | 获取 projectDeclaration 与分页结果 recordPage（包含主记录及关联结果日志、结果类型、申报单位、评审轮次字段） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1375-L1377`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L81-L86` |
| 4 | recordPage.getRecords() 非空（L1379）且 auditCompanyIds 非空（L1384） | 当 auditCompanyIds 非空时，调用 Feign com.shy.common.client.ApiClient (/server/company/getCompanyByIds) 批量获取审核单位名称并回填 auditCompanyShow | com.shy.common.client.ApiClient (/server/company/getCompanyByIds) | 列表记录回填 auditCompanyShow | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1379-L1388` |
| 5 | recordPage.getRecords() 非空（L1379）；UserClient 仅在 L644 CollUtil.isNotEmpty(submissions) 时触发，ProcessClient 仅在 L627 CollUtil.isNotEmpty(groupIds) 时触发 | 调用 getByRecordIdsWithDetail 查询评审轮次并填充提交详情与工作组用户；其中有提交记录时调用 Feign com.shy.common.client.UserClient (/server/user/getByIds)，有工作组 ID 时调用 Feign com.shy.common.client.ProcessClient (/server/process/getGroupUsersByGroupIds)；随后调用 Feign com.shy.common.client.FormClient (/server/form/getFieldAnswers) 批量拉取表单答案並回填 fieldAnswers、processTemplateId、roundInfos、isTrimMean | xhy_expert_review_round, com.shy.common.client.UserClient (/server/user/getByIds), com.shy.common.client.ProcessClient (/server/process/getGroupUsersByGroupIds), com.shy.common.client.FormClient (/server/form/getFieldAnswers) | 每条记录完成评审轮次明细与表单字段答案回填 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1389-L1401`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L314`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L317`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L617-L623`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L627`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L644`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646` |
| 6 | recordPage.getRecords() 非空且 DeclarationSubjectEnum.PROJECT.getType().equals(projectDeclaration.getDeclarationSubject())（L1404）；enableMerge 为 true（L1414）时执行合并明细回填与悬空引用清理 | 当申报主体为项目类型时，分别按 recordIds 查询完成人员（answerType=1）与完成单位名称映射回填 finishUsers、finishCompany；若开启申报合并（enableMerge=true），额外回填精简辅申报明细 refSubRecords 并在内存中将悬空 refId 清零为 0L | xhy_project_declare_record_company, xhy_project_declare_record | 完成单位、完成人、合并辅申报及规范化 refId 均在响应对象中回填完毕 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1404-L1419`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1432-L1484`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordUserDaoImpl.java#L48-L57`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L51-L61` |
| 7 | setProcessUser 仅在 processIds 非空且 processTemplateId != null（L1421）且非空 processIds 集合非空（L1604）时触发；fillGroupName 在 records 非空时执行 | 当存在流程实例且配置了流程模板时，调用 Feign com.shy.common.client.ProcessClient (/server/process/getCurOperateUserInfo) 回填当前操作人 processUserBo；随后查询工作组关联与工作组表填充 groupName，最终返回 ResponseUtil.ok(recordPage) | com.shy.common.client.ProcessClient (/server/process/getCurOperateUserInfo), xhy_project_expert_group_record, xhy_project_expert_group | 返回 HTTP 200、businessCode 0 的分页列表 JSON 响应 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1421-L1429`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1585-L1613`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L85`, `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L178` |

### 5.2 副作用汇总

- **outbound_feign** `com.shy.common.client.ProcessClient GET /server/process/getProcessIdsByNodeId`：触发条件：recordSearchDto.getSearchNodeId() != null；动作：GET 调用 xhy-api 获取节点匹配的流程实例 ID 列表用于过滤查询（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1496-L1498`）
- **outbound_feign** `com.shy.common.client.FormClient POST /server/form/searchRecord`：触发条件：CollUtil.isNotEmpty(recordSearchDto.getSearchCondition())；动作：POST 调用 xhy-api 按表单动态搜索条件检索匹配的 recordId 集合（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1548-L1554`）
- **outbound_feign** `com.shy.common.client.ApiClient GET /server/company/getCompanyByIds`：触发条件：分页结果 records 非空且 auditCompanyIds 非空（L1384）；动作：GET 调用 xhy-api 批量查询审核单位名称并回填 auditCompanyShow（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1384-L1387`）
- **outbound_feign** `com.shy.common.client.UserClient GET /server/user/getByIds`：触发条件：分页结果 records 非空（L1379）且专家评审轮次下存在提交记录（L644 CollUtil.isNotEmpty(submissions)）；动作：GET 调用 xhy-api 查询专家用户详情（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L618-L620`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L644`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646`）
- **outbound_feign** `com.shy.common.client.ProcessClient POST /server/process/getGroupUsersByGroupIds`：触发条件：分页结果 records 非空（L1379）且评审轮次关联工作组 ID 集合非空（L627 CollUtil.isNotEmpty(groupIds)）；动作：POST 调用 xhy-api 获取工作组用户列表（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L618-L621`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L627`, `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629`）
- **outbound_feign** `com.shy.common.client.FormClient POST /server/form/getFieldAnswers`：触发条件：分页结果 records 非空（L1379）；动作：POST 调用 xhy-api 批量获取申报记录的表单字段答案并回填 fieldAnswers（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1379`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1393-L1396`）
- **outbound_feign** `com.shy.common.client.ProcessClient POST /server/process/getCurOperateUserInfo`：触发条件：分页结果 records 非空、processIds 非空且 projectDeclaration.getProcessTemplateId() != null（L1421），且 setProcessUser 内 processIds 非空（L1604）；动作：POST 调用 xhy-api 查询当前流程操作人并回填 processUserBo（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1421-L1423`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1602-L1611`）

### 5.3 边界条件与异常分支

- 上下文缺失或未通过管理端鉴权/签名校验（@RequestShId required=true 注入失败抛出 NoAuthorityException） → 由 GlobeExceptionHandler 拦截并返回 HTTP 200、businessCode 426 的 JSON 响应（`xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L175`）
- searchNodeId、finishCompany、finishUsers、expertGroupId、searchCondition 任一筛选条件未命中，或各条件与已有 recordIds 取交集为空，或调用 FormClient#searchRecord 抛出 Exception → buildSearchCondition 返回 false，getRecordPage 直接提前返回 XhyPage.empty()（HTTP 200、businessCode 0）（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1496-L1578`）
- 分页查询 recordPage.getRecords() 为空 → 跳过所有 Feign 远程回填与附属信息查询，直接返回空分页对象 recordPage（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1379-L1429`）
- 开启申报合并时存在指向已删除主申报的悬空 refId（!isNoneRefId 且主申报在数据库中不存在） → clearDanglingRefId 仅在返回列表对象的内存中将 refId 重置为 0L（不写库），避免列表按已合并展示（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1463-L1484`）

### 5.4 静态不可判定 / 待核实项

- XhyProjectDeclareRecordMapper.selectRecordPage 与 XhyProjectExpertGroupRecordMapper.getByRecordIds 使用了 <if>、<choose>、<when>、<otherwise>、<where>、<foreach> 等动态 SQL，具体关联条件、筛选逻辑与排序字段未在源码切片中展开。
- buildSearchCondition 中的 findRecordIdsByCompanyKeyword、findRecordIdsByUserKeyword、getRecordByGroupIds，fillRefSubRecords 中的 getByRefIds，clearDanglingRefId 中的 isNoneRefId/findByRecordIds，fillGroupName 中的 getGroupNameByRecordIds，以及 ExpertReviewRoundServiceImpl 中的 getByRecordIds、fillSubmissions、fillGroupUsers 具体实现未展开。
- recordSearchDto.checkSortField() 的排序字段校验逻辑与异常行为未展开；下游 xhy-api 各 Feign 接口内部逻辑未展开。
- getRecordPage L1375 查询 projectDeclaration 后未对 null 显式判空即在 L1393 调用 projectDeclaration.getFormId()，该路径下若传入不存在的 declarationId 的运行时表现受限于未展开的查询细节无法完全确定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(recordSearchDto.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1375` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(recordSearchDto.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1505` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declaration_result_log` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declare_record_company` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declare_record_company` | L1414 if (Boolean.TRUE.equals(projectDeclaration.getEnableMerge())) | `projectDeclareRecordCompanyDao.getNameMapByRecordIds(shId,subRecordIds)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1447` |
| `read` (SELECT) | `xhy_expert_review_round` | L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) | `reviewRoundDao.getLambdaQueryWrapper()` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L314` |
| `read` (SELECT) | `xhy_expert_review_round` | L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) | `reviewRoundDao.selectList(wrapper)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L317` |
| `read` (SELECT) | `xhy_project_expert_group_record` | L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) | `baseMapper.getByRecordIds(shId,recordIds)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L85` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupRecordMapper.xml#L65-75` |
| `read` (SELECT) | `xhy_project_expert_group` | L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) | `baseMapper.getByRecordIds(shId,recordIds)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L85` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectExpertGroupRecordMapper.xml#L65-75` |
| `read` (SELECT) | `xhy_project_expert_group_record` | L1533 if (recordSearchDto.getExpertGroupId() != null) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_project_declare_record` | L1414 if (Boolean.TRUE.equals(projectDeclaration.getEnableMerge())) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |
| `read` (SELECT) | `xhy_expert_review_submission` | L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/company/getCompanyByIds` | `MATCHED` | L1384 if (CollUtil.isNotEmpty(auditCompanyIds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1385` |
| `xhy-api` | `POST /server/form/getFieldAnswers` | `MATCHED` | L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1393` |
| `xhy-api` | `GET /server/process/getProcessIdsByNodeId` | `MATCHED` | L1496 if (recordSearchDto.getSearchNodeId() != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1498` |
| `xhy-api` | `POST /server/form/searchRecord` | `MATCHED` | L1548 if (CollUtil.isNotEmpty(recordSearchDto.getSearchCondition())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1554` |
| `xhy-api` | `POST /server/process/getCurOperateUserInfo` | `MATCHED` | L1604 if (CommonUtil.collectionIsNotNull(processIds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1605` |
| `xhy-api` | `GET /server/user/getByIds` | `MATCHED` | L644 if (CollUtil.isNotEmpty(submissions)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L646` |
| `xhy-api` | `POST /server/process/getGroupUsersByGroupIds` | `MATCHED` | L627 if (CollUtil.isNotEmpty(groupIds)) | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L629` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/27 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminProjectDeclarationController#recordList(java.lang.Integer,com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L173-L179`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getRecordPage(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1366-L1430`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#buildSearchCondition(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1486-L1583`
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getRecordPage(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L81-L86`
- `[L2 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getByRecordIdsWithDetail(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L617-L623`（条件：`L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordUserDaoImpl#getNameMapByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordUserDaoImpl.java#L48-L57`（条件：`L1404 if (DeclarationSubjectEnum.PROJECT.getType().equals(projectDeclaration.getDeclarationSubject()))`）
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordCompanyDaoImpl#getNameMapByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L51-L61`（条件：`L1404 if (DeclarationSubjectEnum.PROJECT.getType().equals(projectDeclaration.getDeclarationSubject()))`）
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillRefSubRecords(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1432-L1457`（条件：`L1414 if (Boolean.TRUE.equals(projectDeclaration.getEnableMerge()))`）
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#clearDanglingRefId(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1459-L1484`（条件：`L1414 if (Boolean.TRUE.equals(projectDeclaration.getEnableMerge()))`）
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#setProcessUser(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1602-L1613`（条件：`L1421 if (CommonUtil.collectionIsNotNull(processIds) && projectDeclaration.getProcessTemplateId() != null)`）
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillGroupName(java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1585-L1599`（条件：`L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordCompanyDaoImpl#findRecordIdsByCompanyKeyword(java.lang.Integer,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L86-L97`（条件：`L1508 if (StringUtils.isNotBlank(recordSearchDto.getFinishCompany()))`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordUserDaoImpl#findRecordIdsByUserKeyword(java.lang.Integer,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordUserDaoImpl.java#L80-L91`（条件：`L1517 if (StringUtils.isNotBlank(recordSearchDto.getFinishUsers()))`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectExpertGroupRecordDaoImpl#getRecordByGroupIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L27-L35`（条件：`L1533 if (recordSearchDto.getExpertGroupId() != null)`）
- `[L3 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#getByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L312-L318`（条件：`L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L3 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#fillSubmissions(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L638-L656`（条件：`L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L3 service]` `com.declare.service.impl.ExpertReviewRoundServiceImpl#fillGroupUsers(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertReviewRoundServiceImpl.java#L625-L636`（条件：`L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getByRefIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L400-L412`（条件：`L1414 if (Boolean.TRUE.equals(projectDeclaration.getEnableMerge()))`）
- `[L3 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#isNoneRefId(java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L4413-L4418`（条件：`L1414 if (Boolean.TRUE.equals(projectDeclaration.getEnableMerge()))`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#findByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L131-L142`（条件：`L1414 if (Boolean.TRUE.equals(projectDeclaration.getEnableMerge()))`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectExpertGroupRecordDaoImpl#getGroupNameByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L80-L87`（条件：`L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`（条件：`L1533 if (recordSearchDto.getExpertGroupId() != null)`）
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`（条件：`L1533 if (recordSearchDto.getExpertGroupId() != null)`）
- `[L4 service]` `com.declare.dao.impl.XhyExpertReviewSubmissionDaoImpl#getActiveSubmissionsByRoundIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyExpertReviewSubmissionDaoImpl.java#L33-L40`（条件：`L1379 if (CommonUtil.collectionIsNotNull(recordPage.getRecords()))`）
