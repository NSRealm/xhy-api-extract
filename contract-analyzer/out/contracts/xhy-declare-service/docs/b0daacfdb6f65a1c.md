# `GET /mms/declaration/getDeclareId` — 根据recordId查询declareId

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `b0daacfdb6f65a1c` |
| 声明路径模板 | `/mms/declaration/getDeclareId` |
| 解析后路径 | `/mms/declaration/getDeclareId` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsProjectDecController#getDeclareId(java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L192-L196` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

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

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/declaration/getDeclareId 是一个简单只读查询接口，经认证、签名校验与参数解析后，根据 recordId 查询 xhy_project_declare_record 表并返回其对应的 declarationId（记录不存在时返回 null）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求到达 GET /mms/declaration/getDeclareId 时无条件触发 | 执行 Bearer 令牌认证（或开发环境内网直连免登）、请求签名校验及非 String 类型 @RequestParam 空白串转 null 解析 | MmsProjectDecController#getDeclareId | 校验通过后进入控制器；缺参或类型转换失败由 GlobeExceptionHandler 返回 HTTP 200、业务码 443/445 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L192-L194` |
| 2 | 参数校验与绑定成功后触发 | 控制器调用 projectDeclarationService.getDeclareId(recordId)，通过 projectDeclareRecordDao.findById(recordId) 查询 xhy_project_declare_record 表，取出 declarationId（记录为 null 时返回 null）并经 ResponseUtil.ok 包装返回 | xhy_project_declare_record | 返回 Long 类型的 declarationId（或 null），HTTP 200、业务码 0 | `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L194-L195`, `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2537-L2540` |

### 5.3 边界条件与异常分支

- 缺少必填参数 recordId 或参数类型转换/绑定校验失败（MissingServletRequestParameterException / MethodArgumentTypeMismatchException） → 由 GlobeExceptionHandler 返回 HTTP 200，业务码 443 或 445（`xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L194`）
- projectDeclareRecordDao.findById(recordId) 返回 null（对应申报记录不存在） → 不抛出异常，三元表达式直接返回 null，经 ResponseUtil.ok(null) 包装为 HTTP 200、业务码 0 响应（`xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2538-L2539`）

### 5.4 静态不可判定 / 待核实项

- projectDeclareRecordDao.findById(recordId) 的底层实现细节及是否受 MyBatis 租户或逻辑删除拦截器约束未在当前源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_project_declare_record` | 无条件 | `projectDeclareRecordDao.findById(recordId)` | `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2538` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsProjectDecController#getDeclareId(java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsProjectDecController.java#L192-L196`
- `[L1 service]` `com.declare.service.impl.ProjectDeclarationServiceImpl#getDeclareId(java.lang.Long)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ProjectDeclarationServiceImpl.java#L2536-L2540`
