# `GET /mms/declaration/projectType/projectTypes` — 项目类型列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `8d0adb81b6c8ded6` |
| 声明路径模板 | `/mms/declaration/projectType/projectTypes` |
| 解析后路径 | `/mms/declaration/projectType/projectTypes` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsProjectTypeController#projectTypes(java.lang.Long,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.util.List<com.declare.entity.bo.XhyProjectDeclarationTypeBo>>` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectTypeController.java#L34-L41` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |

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
| `query` | `declareId` | `java.lang.Long` | 是 | - |  |
| `query` | `recordId` | `java.lang.Long` | 否 | - |  |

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
            "x-jacksonRule": "CustomLongSerializer"
          },
          "name": {
            "type": [
              "string",
              "null"
            ]
          },
          "introduction": {
            "type": [
              "string",
              "null"
            ]
          },
          "publishStatus": {
            "type": [
              "boolean",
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
          "deleted": {
            "type": [
              "boolean",
              "null"
            ]
          }
        },
        "x-javaType": "com.declare.entity.bo.XhyProjectDeclarationTypeBo"
      }
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<java.util.List<com.declare.entity.bo.XhyProjectDeclarationTypeBo>>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：项目类型列表查询接口：需 Bearer 认证，基于登录协会 shId 与 declareId 查询项目类型并过滤未下架项；若传入有效 recordId 且对应申报记录（查 xhy_project_declare_record）关联了已下架的旧项目类型，则额外保留该类型一起返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求命中 GET /mms/declaration/projectType/projectTypes 并通过认证与签名校验 | 绑定必填参数 declareId、可选参数 recordId 及 @LoginInfo 登录主体 principal | com.declare.controller.MmsProjectTypeController#projectTypes | 提取 principal.getShId() 并调用 projectTypeService.getProjectType | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectTypeController.java#L34-L38` |
| 2 | 进入 Service 方法 getProjectType(shId, declarationId, recordId) | 调用重载方法 getProjectType(shId, declarationId) -> projectDeclarationTypeDao.getByDeclarationId，按 shId、declarationId 查询并按 createTime 升序返回全部项目类型 typeBos | XhyProjectDeclarationType | 获得全量项目类型列表 typeBos | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectTypeController.java#L40`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L49-L55`, `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypeDaoImpl.java#L25-L30` |
| 3 | typeBos 为空或非空分支 | 检查 typeBos 是否为空；非空时过滤出 !Boolean.FALSE.equals(typeBo.getPublishStatus()) 的列表 publishTypes | com.declare.service.impl.ProjectTypeServiceImpl#getProjectType | 若 typeBos 为空或 recordId == null 则直接返回结果；否则进入记录兜底逻辑 | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L56-L65` |
| 4 | typeBos 非空且 recordId != null | 调用 projectDeclareRecordDao.findById(recordId) 读取表 xhy_project_declare_record 获取申报记录 recordBo | xhy_project_declare_record | 若 recordBo 为 null、declarationId 不一致或 projectTypeId 为 null，直接返回 publishTypes | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L67-L70` |
| 5 | recordBo 有效且 projectTypeId 非空 | 判断 publishTypes 是否已包含 recordBo.getProjectTypeId()；若未包含则从 typeBos 补充保留该记录关联的类型，控制器最终以 ApiResult.ok(...) 返回 | ApiResult.ok | 返回 HTTP 200、业务码 0 的项目类型列表（含历史记录已选但已下架的类型） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L72-L81`, `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectTypeController.java#L40` |

### 5.3 边界条件与异常分支

- 指定 declareId 下无任何项目类型记录（typeBos 为空） → 直接返回空列表，不触发对 xhy_project_declare_record 的查询（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L56-L58`）
- 传入了 recordId 但申报记录不存在、declarationId 不匹配或 projectTypeId 为 null → 回退返回已发布类型列表 publishTypes（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L67-L70`）
- 缺少必填参数 declareId、参数绑定异常或 @LoginInfo 上下文缺失 → 由全局异常处理器返回 HTTP 200，业务码分别为 443、445 或 426（依据静态响应契约）（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectTypeController.java#L36-L38`）

### 5.4 静态不可判定 / 待核实项

- XhyProjectDeclarationType 实体对应的物理表名及 DAO selectList 父类实现（含逻辑删除条件）未在切片中展开。
- projectDeclareRecordDao.findById(recordId) 的具体查询条件（如是否过滤 deleted）未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.findById(recordId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L67` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsProjectTypeController#projectTypes(java.lang.Long,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectTypeController.java#L34-L41`
- `[L1 service]` `com.declare.service.impl.ProjectTypeServiceImpl#getProjectType(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L53-L82`
- `[L2 service]` `com.declare.service.impl.ProjectTypeServiceImpl#getProjectType(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectTypeServiceImpl.java#L44-L51`
- `[L3 service]` `com.declare.dao.impl.XhyProjectDeclarationTypeDaoImpl#getByDeclarationId(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/dao/impl/XhyProjectDeclarationTypeDaoImpl.java#L24-L31`
