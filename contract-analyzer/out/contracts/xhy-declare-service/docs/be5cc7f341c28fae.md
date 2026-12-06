# `POST /mms/declaration/expertGroup/finishExpertSign` — 结束专家会审

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-declare-service` (`xhy-declare`, 端口 `8093`) |
| 路由 ID | `be5cc7f341c28fae` |
| 声明路径模板 | `/mms/declaration/expertGroup/finishExpertSign` |
| 解析后路径 | `/mms/declaration/expertGroup/finishExpertSign` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.declare.controller.MmsExpertGroupController#finishExpertSign(com.shy.common.process.dto.FinishExpertSignDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L118-L123` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `dto` | `com.shy.common.process.dto.FinishExpertSignDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.common.process.dto.FinishExpertSignDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `processId` | `java.lang.Long` | 是 | NotNull |  |
| `nodeId` | `java.lang.Long` | 是 | NotNull |  |
| `userId` | `java.lang.Long` | 是 | NotNull |  |
| `recordId` | `java.lang.Long` | 否 | - | 申报记录 id（流程 subjectId） |
| `auditStatus` | `java.lang.Integer` | 是 | NotNull |  |
| `auditRemark` | `java.lang.String` | 否 | - |  |
| `resultTypeId` | `java.lang.Long` | 否 | - | 项目申报-结果类型 id（通过时可选） |
| `auditResultType` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |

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
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：结束专家会审接口：接收并校验 FinishExpertSignDto 请求体后，直接委托 Feign 客户端 com.shy.common.client.ProcessClient 调用 xhy-api 的 POST /server/process/finishExpertSign 执行结束会审操作并返回成功响应。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | Bearer 认证（或开发环境内网免登）、请求签名校验及请求体校验通过后进入接口 | 接收并校验 JSON 请求体 FinishExpertSignDto（@RequestBody @Validated），调用 expertGroupService.finishExpertSign(dto) | MmsExpertGroupController#finishExpertSign, ExpertGroupServiceImpl#finishExpertSign | 进入结束专家会审服务方法 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L118-L123` |
| 2 | 进入 ExpertGroupServiceImpl#finishExpertSign 后无条件触发 | 无条件通过 Feign 客户端 com.shy.common.client.ProcessClient 调用 POST /server/process/finishExpertSign（目标服务 xhy-api 的 ProcessServer#finishExpertSign），透传参数 dto | com.shy.common.client.ProcessClient, /server/process/finishExpertSign | 由远程服务 xhy-api 处理结束专家会审逻辑 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L393-L396` |
| 3 | Feign 调用正常返回时 | 远程调用完成后返回 ResponseUtil.ok() | MmsExpertGroupController#finishExpertSign | 返回 HTTP 200，businessCode=0 | `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L122` |

### 5.2 副作用汇总

- **outbound_feign** `com.shy.common.client.ProcessClient (POST /server/process/finishExpertSign)`：请求体校验通过并进入 ExpertGroupServiceImpl#finishExpertSign 后，无条件发起 Feign POST 请求至 xhy-api 服务的 ProcessServer#finishExpertSign 并透传 dto（`xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L393-L396`）

### 5.3 边界条件与异常分支

- 请求体反序列化失败或 FinishExpertSignDto 未通过 @Validated 参数校验 → 将在进入业务方法前由 Spring 参数绑定/校验机制拦截并交由全局异常处理（具体响应码未在当前 responses 事实中列出）（`xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L120`）

### 5.4 静态不可判定 / 待核实项

- FinishExpertSignDto 的字段结构与具体校验注解未在 sourceSlices 中提供，参数校验失败时的全局异常返回码亦未在 staticFacts/responses 中列出。
- 下游 xhy-api 服务 ProcessServer#finishExpertSign（POST /server/process/finishExpertSign）的内部逻辑、数据库读写副作用及 Feign 调用异常时的处理行为未在当前源码切片中展开，无法静态判定。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。
**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-api` | `POST /server/process/finishExpertSign` | `MATCHED` | 无条件 | `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L395` |


**调用链源码切片索引**：

- `[L0 controller]` `com.declare.controller.MmsExpertGroupController#finishExpertSign(com.shy.common.process.dto.FinishExpertSignDto)` → `xhy-declare-service/src/main/java/com/declare/controller/MmsExpertGroupController.java#L118-L123`
- `[L1 service]` `com.declare.service.impl.ExpertGroupServiceImpl#finishExpertSign(com.shy.common.process.dto.FinishExpertSignDto)` → `xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L393-L396`
