# `POST /admin/declaration/simpleRecordList` — 获取简易的申报记录 不包含表单流程等

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `acbb6debff02d262` |
| 声明路径模板 | `/admin/declaration/simpleRecordList` |
| 解析后路径 | `/admin/declaration/simpleRecordList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminProjectDeclarationController#simpleRecordList(java.lang.Integer,com.declare.entity.dto.RecordSearchDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L181-L187` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：12） |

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
          },
          "contactMobile": {
            "type": [
              "string",
              "null"
            ],
            "description": "申报联系方式"
          },
          "submitUsername": {
            "type": [
              "string",
              "null"
            ],
            "description": "提交人"
          },
          "submitMobile": {
            "type": [
              "string",
              "null"
            ],
            "description": "提交人联系方式"
          },
          "jobName": {
            "type": [
              "string",
              "null"
            ],
            "description": "申报人职务"
          },
          "status": {
            "type": [
              "integer",
              "null"
            ],
            "description": "申报状态。终态直接存 DB，中间态由流程引擎实时推导（见 {@link DeclareRecordStageStatusEnum}）。<h3>终态（DB 中实际存储的值）</h3><ul><li>{@code  2} 已通过 — 流程到达 END 节点时 {@code ProjectDeclareProcessCallback#onApproved()} 写入</li><li>{@code -3} 评审未通过 — 流程到达 END 节点时 {@code ProjectDeclareProcessCallback#onRejected()} 写入</li><li>{@code -2} 拒绝申报 — 材料审核阶段管理员点\"拒绝申报\"，{@code processClient.stop()} 后写入</li><li>{@code -5} 评审终止 — 秘书处 {@code finish()} 或子申报关联主申报时写入</li><li>{@code -4} 用户撤回 — {@code revoke()} → {@code processClient.processRollback()} 后写入</li></ul><h3>中间态（不在 DB 存储，运行时从流程信息推导）</h3><ul><li>{@code -99} 草稿 — {@code processId IS NULL}</li><li>{@code -1} 驳回重填 — 流程在 START 节点且非撤回状态</li><li>{@code  0} 待审核 — 流程 AUDITING 且未通过材料审核</li><li>{@code  1} 审核中 — 流程 AUDITING 且已通过材料审核</li></ul>"
          },
          "auditCompany": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "审核单位"
          },
          "rejectReason": {
            "type": [
              "string",
              "null"
            ],
            "description": "驳回原因"
          },
          "rejectFieldMarks": {
            "type": [
              "string",
              "null"
            ],
            "description": "材料审核有问题字段标记（JSON 数组）"
          },
          "reviewOpinion": {
            "type": [
              "string",
              "null"
            ],
            "description": "评审意见"
          },
          "payStatus": {
            "type": [
              "integer",
              "null"
            ],
            "description": "支付状态： 0 未支付  1已支付"
          },
          "payId": {
            "type": [
             
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端只读列表查询接口（POST /admin/declaration/simpleRecordList），在租户上下文注入及管理端鉴权签名校验后，排除 status=-4 的记录，按流程节点（按需调用 Feign ProcessClient）、完成单位、完成人、专家工作组、表单条件（按需调用 Feign FormClient）与已有 recordIds 逐层求交集筛选，随后以 page=1、size=Integer.MAX_VALUE 执行全量分页查询获取申报记录列表，并在属于项目类申报时批量回填按 sort_order 拼接的完成单位名称，最终以业务码 0 返回（无任何写库操作）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | POST 请求进入 /admin/declaration/simpleRecordList | 经过横切鉴权与请求校验（Bearer 令牌、管理端主体校验、请求体缓存合并、全路径请求签名校验与防重放）及 @RequestShId 租户上下文注入后，将注入的 shId 与状态排除列表 [-4] 写入入参 recordSearchDto，并调用 projectDeclarationService.getRecordList(recordSearchDto) | AdminProjectDeclarationController#simpleRecordList, RecordSearchDto | 进入 Service 层执行简易申报记录查询；若缺少租户上下文则抛出 NoAuthorityException（返回业务码 426） | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L181-L187` |
| 2 | 进入 buildSearchCondition；远程查询仅在 recordSearchDto.getSearchNodeId() != null 时触发 | 调用 recordSearchDto.checkSortField() 校验并转换排序字段；若 recordSearchDto.getSearchNodeId() != null，通过 Feign 客户端 com.shy.common.client.ProcessClient#getProcessIdsByNodeId（GET /server/process/getProcessIdsByNodeId）按 (shId, searchNodeId, declarationId) 查询流程 ID 列表並写入 recordSearchDto.processIds | com.shy.common.client.ProcessClient (/server/process/getProcessIdsByNodeId), RecordSearchDto | 若返回流程 ID 集合为空则 buildSearchCondition 返回 false 并使上层返回空列表；否则继续构造条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1491-L1503` |
| 3 | 前置流程节点筛选未提前终止 | 调用 projectDeclarationDao.findById(recordSearchDto.getDeclarationId()) 查询申报主表信息 | xhy_project_declaration | 获取 XhyProjectDeclaration 对象（供后续获取 formId） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1505` |
| 4 | 各筛选字段非空时分别触发对应 DAO 查询 | 依次执行多维业务条件筛选并逐步对 recordIds 求交集：1) finishCompany 非空时查完成单位关键词（shId、companyName LIKE、answerType=1）；2) finishUsers 非空时查完成人关键词（shId、username LIKE、answerType=1）；3) expertGroupId 非空时查专家工作组关联记录（groupId IN、shId、deleted=0） | xhy_project_declare_record_company, XhyProjectDeclareRecordUser, xhy_project_expert_group_record | 任一条件未查到记录或与已有 recordIds 交集为空时，buildSearchCondition 返回 false 并终止查询 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1508-L1546`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L86-L97`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordUserDaoImpl.java#L80-L91`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L27-L35`, `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66` |
| 5 | CollUtil.isNotEmpty(recordSearchDto.getSearchCondition()) 时触发 FormClient 远程调用；末尾对入参 recordIds 做合并处理 | 在 try-catch 中构造 FormSearchBo（shId、projectDeclaration.getFormId()、searchCondition），调用 Feign 客户端 com.shy.common.client.FormClient#searchRecord（POST /server/form/searchRecord）查询匹配的记录 ID，并与既有 recordIds 取交集；随后再与入参原有 recordSearchDto.getRecordIds() 合并或取交集 | com.shy.common.client.FormClient (/server/form/searchRecord), RecordSearchDto | 若表单检索无结果、交集为空或捕获到异常则返回 false 终止查询；否则将最终 recordIds 写入 recordSearchDto 并返回 true | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1548-L1582` |
| 6 | buildSearchCondition 返回 true | 调用 projectDeclareRecordDao.getRecordList(recordSearchDto)，将 page 固定设为 1、size 固定设为 Integer.MAX_VALUE 后调用 getRecordPage -> projectDeclareRecordMapper.selectRecordPage 执行全量分页查询 | xhy_project_declare_record, xhy_project_declaration_result_log, xhy_project_declaration_result_type, xhy_project_declare_record_company, xhy_expert_review_round | 从申报记录及相关联的结果日志、结果类型、完成单位、专家评审轮次表中读取匹配记录列表 records | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1339`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L93-L99`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L81-L86`, `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-L246` |
| 7 | records 非空且 recordSearchDto.getDeclarationId() != null，且查询到的申报主体为 PROJECT | 调用 fillProjectFinishCompany 校验 records 与 declarationId 非空后查询项目申报主表，若申报主体为 DeclarationSubjectEnum.PROJECT，则按 recordIds 批量查询完成单位并按 sort_order 升序以逗号拼接写入每条记录的 finishCompany 字段（默认 ""） | xhy_project_declaration, xhy_project_declare_record_company | 补齐项目类申报记录的完整完成单位名称串 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1340-L1341`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1349-L1364`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L51-L61` |
| 8 | Service 方法正常返回 | 将 records（或前置条件不满足时的空列表）通过 ResponseUtil.ok(...) 包装并返回给调用方 | ResponseUtil | 返回 HTTP 200、业务码 0 的 JSON 响应 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L186`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1335-L1342` |

### 5.2 副作用汇总

- **outbound_feign** `com.shy.common.client.ProcessClient (/server/process/getProcessIdsByNodeId)`：触发条件：recordSearchDto.getSearchNodeId() != null。通过 Feign 客户端 com.shy.common.client.ProcessClient 调用目标服务 xhy-api 的 GET /server/process/getProcessIdsByNodeId 接口（方法 getProcessIdsByNodeId），传入 (shId, searchNodeId, declarationId) 获取流程 ID 列表用于筛选。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1496-L1502`）
- **outbound_feign** `com.shy.common.client.FormClient (/server/form/searchRecord)`：触发条件：CollUtil.isNotEmpty(recordSearchDto.getSearchCondition())。通过 Feign 客户端 com.shy.common.client.FormClient 调用目标服务 xhy-api 的 POST /server/form/searchRecord 接口（方法 searchRecord），传入 FormSearchBo(shId, formId, searchCondition) 检索匹配的申报记录 ID 列表。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1548-L1554`）

### 5.3 边界条件与异常分支

- 请求缺少有效的 @RequestShId 租户上下文注入（触发横切异常） → 抛出 NoAuthorityException，由 GlobeExceptionHandler 处理并返回 HTTP 200、业务码 426（依据 staticFacts/responses 与 keyCrosscutting 静态事实）。（`xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L183`）
- buildSearchCondition 中任一前置筛选结果为空，或各条件得到的 recordIds 交集为空（searchNodeId 无流程、finishCompany 无匹配、finishUsers 无匹配、expertGroupId 无匹配、searchCondition 表单查询无匹配，或与入参 recordIds 交集为空） → buildSearchCondition 返回 false，getRecordList 提前短路并返回 Collections.emptyList()，接口正常返回 HTTP 200、业务码 0。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1334-L1337`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1499-L1501`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1510-L1546`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1555-L1578`）
- recordSearchDto.getSearchCondition() 非空时，projectDeclaration 为 null（导致 getFormId() 触发 NullPointerException）或 Feign 调用 FormClient#searchRecord (/server/form/searchRecord) 抛出异常 → try-catch 捕获 Exception 后直接返回 false，上层 getRecordList 返回空列表，不向外抛出异常。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1548-L1570`）
- recordSearchDto.getSearchNodeId() != null 时 Feign 调用 ProcessClient#getProcessIdsByNodeId (/server/process/getProcessIdsByNodeId) 发生远程异常 → 该调用未包含在 try-catch 中，异常会沿调用栈向上抛出。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1496-L1502`）
- fillProjectFinishCompany 中 records 为空、declarationId 为 null、项目申报主记录不存在、申报主体非 DeclarationSubjectEnum.PROJECT 或记录 ID 集合为空 → 直接 return，不对 records 的 finishCompany 字段做批量回填。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1349-L1360`）
- 项目类申报回填时某条记录在 companyNameMap 中无对应单位数据 → 使用默认值空字符串 "" 写入该记录的 finishCompany 字段。（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1362-L1363`）

### 5.4 静态不可判定 / 待核实项

- XhyProjectDeclareRecordMapper.xml#L238-L246 中 selectRecordPage 的完整动态 SQL 逻辑（包含 choose/foreach/if/otherwise/when/where 标签）未在 sourceSlices 中展开，无法确认具体连接方式、全部筛选字段及排序明细。
- recordSearchDto.checkSortField()（ProjectDeclarationServiceImpl.java#L1493）的具体允许排序字段白名单及非法排序时的异常处理未在 sourceSlices 中展开。
- projectDeclarationDao.findById(...)、XhyBaseDaoImpl#entityTransPlus.listTrans(...)、BatchExecutor.batch(...) 以及 XhyProjectDeclareRecordUserDaoImpl 对应的底层物理表名未在 sourceSlices 或 staticFacts 中完整展开。
- 下游 Feign 服务 xhy-api 中 /server/process/getProcessIdsByNodeId 与 /server/form/searchRecord 的内部执行逻辑未在当前接口切片中展开。
- 横切鉴权、请求签名校验、请求体合并、慢 SQL 监控及 GlobeExceptionHandler 的具体实现细节仅来自静态横切事实，未包含源码切片。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(recordSearchDto.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1505` |
| `read` (SELECT) | `xhy_project_declaration` | 无条件 | `projectDeclarationDao.findById(recordSearchDto.getDeclarationId())` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1353` |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declaration_result_log` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declaration_result_type` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_declare_record_company` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_expert_review_round` | 无条件 | `projectDeclareRecordMapper.selectRecordPage(new XhyPage<>(recordSearchDto.getPage(),recordSearchDto.getSize()),recordSearchDto)` | `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L83` / XML `xhy-declare-service/src/main/java/com/declare/mapper/xml/XhyProjectDeclareRecordMapper.xml#L238-246` |
| `read` (SELECT) | `xhy_project_expert_group_record` | L1533 if (recordSearchDto.getExpertGroupId() != null) | `baseMapper.selectList(queryWrapper)` | `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L64` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `GET /server/process/getProcessIdsByNodeId` | `MATCHED` | L1496 if (recordSearchDto.getSearchNodeId() != null) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1498` |
| `xhy-api` | `POST /server/form/searchRecord` | `MATCHED` | L1548 if (CollUtil.isNotEmpty(recordSearchDto.getSearchCondition())) | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1554` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminProjectDeclarationController#simpleRecordList(java.lang.Integer,com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L181-L187`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getRecordList(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1331-L1343`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#buildSearchCondition(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1486-L1583`
- `[L2 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getRecordList(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L93-L99`
- `[L2 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#fillProjectFinishCompany(com.declare.entity.dto.RecordSearchDto,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L1345-L1364`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordCompanyDaoImpl#findRecordIdsByCompanyKeyword(java.lang.Integer,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L86-L97`（条件：`L1508 if (StringUtils.isNotBlank(recordSearchDto.getFinishCompany()))`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordUserDaoImpl#findRecordIdsByUserKeyword(java.lang.Integer,java.lang.String)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordUserDaoImpl.java#L80-L91`（条件：`L1517 if (StringUtils.isNotBlank(recordSearchDto.getFinishUsers()))`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectExpertGroupRecordDaoImpl#getRecordByGroupIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectExpertGroupRecordDaoImpl.java#L27-L35`（条件：`L1533 if (recordSearchDto.getExpertGroupId() != null)`）
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordDaoImpl#getRecordPage(com.declare.entity.dto.RecordSearchDto)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordDaoImpl.java#L81-L86`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclareRecordCompanyDaoImpl#getNameMapByRecordIds(java.lang.Integer,java.util.List)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclareRecordCompanyDaoImpl.java#L51-L61`
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#getLambdaQueryWrapper()` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L29-L32`（条件：`L1533 if (recordSearchDto.getExpertGroupId() != null)`）
- `[L4 dao]` `com.declare.entity.common.XhyBaseDaoImpl#selectList(com.baomidou.mybatisplus.core.conditions.Wrapper)` → `xhy-declare-service/src/main/java/com/declare/entity/common/XhyBaseDaoImpl.java#L62-L66`（条件：`L1533 if (recordSearchDto.getExpertGroupId() != null)`）
