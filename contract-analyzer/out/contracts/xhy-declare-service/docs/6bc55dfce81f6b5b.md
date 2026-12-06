# `GET /admin/declaration/getDeclareId` — 根据recordId查询declareId

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `6bc55dfce81f6b5b` |
| 声明路径模板 | `/admin/declaration/getDeclareId` |
| 解析后路径 | `/admin/declaration/getDeclareId` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.declare.controller.AdminProjectDeclarationController#getDeclareId(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L333-L337` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：2） |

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
| `query` | `recordId` | `java.lang.Long` | 是 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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
      ],
      "x-javaType": "java.lang.Long",
      "x-jacksonRule": "CustomLongSerializer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端根据申报记录 ID（recordId）查询对应的项目申报活动 ID（declarationId）：从 xhy_project_declare_record 表查询记录并校验其所属租户 shId 与当前登录租户一致，校验不通过抛出业务异常（businessCode 447），通过则返回 declarationId。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求到达控制器且通过前置认证、签名与参数绑定 | 接收 GET /admin/declaration/getDeclareId 请求，通过横切认证、签名校验、@RequestShId 注入 shId 及 @RequestParam 绑定 recordId 后，调用 projectDeclarationService.getDeclareId(shId, recordId) | AdminProjectDeclarationController#getDeclareId, ProjectDeclarationServiceImpl#getDeclareId | 进入业务层 getDeclareId 方法执行 | `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L333-L337` |
| 2 | 进入 getDeclareId 方法后无条件执行 | 调用 projectDeclareRecordDao.findById(recordId) 从表 xhy_project_declare_record 查询申报记录详情 declareRecordBo | projectDeclareRecordDao#findById, xhy_project_declare_record | 得到 XhyProjectDeclareRecordBo（不存在时为 null） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2530` |
| 3 | 当 declareRecordBo == null 或 !Objects.equals(declareRecordBo.getShId(), shId) 时触发异常分支；否则校验通过 | 通过 AssertUtils.error 校验 declareRecordBo 是否非空且 declareRecordBo.getShId() 与当前登录租户 shId 相等 | AssertUtils#error | 校验失败抛出 ValidateException("申报记录不存在或无操作权限")（HTTP 200、businessCode 447）；校验通过则继续返回关联申报 ID | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2531-L2532` |
| 4 | 记录存在且属于当前租户 shId | 返回 declareRecordBo.getDeclarationId()，由控制器通过 ResponseUtil.ok(...) 包装输出 | ResponseUtil#ok | 返回 HTTP 200、businessCode 0 的 JSON 响应（内容为 Long 型 declareId） | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2533`, `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L336` |

### 5.2 副作用汇总

- **db_read** `xhy_project_declare_record`：按主键 recordId 读取表 xhy_project_declare_record 获取申报记录实体 XhyProjectDeclareRecordBo（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2530`）

### 5.3 边界条件与异常分支

- 未传入必填查询参数 recordId 时触发 MissingServletRequestParameterException → 由 GlobeExceptionHandler 处理，返回 HTTP 200、businessCode 443（`xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L335`）
- recordId 参数类型转换或绑定校验失败时触发 MethodArgumentTypeMismatchException → 由 GlobeExceptionHandler 处理，返回 HTTP 200、businessCode 445（`xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L335`）
- @RequestShId 租户上下文注入缺失时抛出 NoAuthorityException → 由 GlobeExceptionHandler 处理，返回 HTTP 200、businessCode 426（`xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L335`）
- 根据 recordId 未查到申报记录（declareRecordBo == null），或查到记录的 shId 与当前登录租户 shId 不一致（!Objects.equals(declareRecordBo.getShId(), shId)） → 通过 AssertUtils.error 抛出 ValidateException("申报记录不存在或无操作权限")，返回 HTTP 200、businessCode 447（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2530-L2532`）

### 5.4 静态不可判定 / 待核实项

- projectDeclareRecordDao.findById(recordId) 的底层 DAO/Mapper 实现（例如是否自动过滤 deleted 逻辑删除字段）未在源码切片中展开。
- 横切规则（开发环境内网免登、Bearer 令牌认证、管理端主体校验、请求签名校验、非 String 空白串转 null 解析器、@RequestShId 注入、慢 SQL 监控及 GlobeExceptionHandler 异常映射）未包含具体实现代码，仅来自静态元数据。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.findById(recordId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2530` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(declareRecordBo == null \|\| !Objects.equals(declareRecordBo.getShId(),shId),"申报记录不存在或无操作权限")` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2531` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.AdminProjectDeclarationController#getDeclareId(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/AdminProjectDeclarationController.java#L333-L337`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getDeclareId(java.lang.Integer,java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2527-L2534`
