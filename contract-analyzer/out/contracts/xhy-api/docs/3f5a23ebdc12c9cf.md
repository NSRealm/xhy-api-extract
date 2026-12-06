# `POST /minaAdmin/exception/log/save` — 记录异常日志

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `3f5a23ebdc12c9cf` |
| 声明路径模板 | `/minaAdmin/exception/log/save` |
| 解析后路径 | `/minaAdmin/exception/log/save` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminExceptionLogController#saveExceptionLog(com.shy.db.entity.XhyExceptionLog)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.lang.Long>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminExceptionLogController.java#L33-L46` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：10） |

> Javadoc: 记录异常日志 @param exceptionLog  异常日志信息 @return 是否记录成功

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `exceptionLog` | `com.shy.db.entity.XhyExceptionLog` | 是 | - |  |

#### 请求对象展开：`exceptionLog` (`com.shy.db.entity.XhyExceptionLog`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - | 主键ID |
| `logLevel` | `java.lang.String` | 是 | NotNull | 日志级别 |
| `exceptionType` | `java.lang.String` | 是 | NotNull | 异常类型 |
| `refId` | `java.lang.Long` | 否 | - | 业务关联id |
| `message` | `java.lang.String` | 是 | NotNull | 异常信息 |
| `requestUrl` | `java.lang.String` | 否 | - | 请求URL |
| `requestParams` | `java.lang.String` | 否 | - | 请求参数 |
| `clientParams` | `java.lang.String` | 否 | - | 客户端参数 |
| `shId` | `java.lang.Integer` | 否 | - | 协会ID |
| `userId` | `java.lang.Long` | 否 | - | 用户ID |
| `companyId` | `java.lang.Long` | 否 | - | 单位ID |
| `memberId` | `java.lang.Long` | 否 | - | 会员ID |
| `ipAddress` | `java.lang.String` | 否 | - | IP地址 |
| `createTime` | `java.util.Date` | 否 | - | 创建时间 |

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
  "x-javaType": "com.shy.common.entity.ApiResult<java.lang.Long>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端上报前端异常日志，需 admin 主体 Bearer 令牌，并受请求签名、全局 IP+URI 频控等横切约束；请求体 IP 为空时自动取 X-Real-IP 或 remoteAddr 回填。服务端以雪花 ID 作 traceId，先在进程内最近 N 条异常缓存按类型、消息前 5 行哈希、请求地址去重，未命中才向 xhy_exception_log 插入记录，命中则复用旧 traceId；最终返回 traceId。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 仅在 L42 if (exceptionLog != null && StringUtils.isBlank(exceptionLog.getIpAddress())) 成立时触发 | IpUtil.getClientIp() 优先取 X-Real-IP 请求头，否则取 remoteAddr，回填 exceptionLog.ipAddress | X-Real-IP, ipAddress | 异常日志的客户端 IP 被补全 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminExceptionLogController.java#L42-L44`, `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L27-L33` |
| 2 | 仅在 exceptionLog.getId() == null 时触发 | SequenceUtils.getLongSequence() 生成雪花 ID 作为 traceId；时钟回拨时抛 RuntimeException("Clock moved backwards. Refusing to generate id") | traceId | 得到新 traceId，或抛出运行时异常 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L72-L75`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103` |
| 3 | 无条件（前置校验通过后执行） | checkAndUpdateExceptionCache 在 exceptionCacheLock 同步块内比对最近 N 条异常的 exceptionType、message 前 5 行哈希与 requestUrl，命中返回旧 traceId | exceptionCacheList | 命中则复用旧 traceId；未命中则把新异常加入缓存并返回新 traceId | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L107-L132` |
| 4 | 仅在 L79 if (traceId.equals(newTraceId)) 成立时触发 | exceptionLogMapper.insertSelective(exceptionLog) 写入 xhy_exception_log；写入失败仅记录 error 日志、不向外抛出 | xhy_exception_log | 异常日志落库；失败时仍按 traceId 返回 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L79-L85` |
| 5 | 无条件（前置校验通过后执行） | 返回 ApiResult.ok(traceId)，HTTP 200、业务码 0 | traceId | 响应体携带 traceId | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminExceptionLogController.java#L45`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_exception_log`：exceptionLogMapper.insertSelective(exceptionLog) 记录异常日志；仅当 traceId.equals(newTraceId)（未命中最近 N 条异常缓存）时执行；branch=L79 if (traceId.equals(newTraceId))（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L82`）
- **cache** `exceptionCacheList（进程内异常去重缓存）`：synchronized(exceptionCacheLock) 更新最近 MAX_CACHE_SIZE 条 ExceptionCache，超出时移除最旧；命中相同异常则不写库（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L112-L128`）

### 5.3 边界条件与异常分支

- 与最近 N 条异常相同（exceptionType、message 前 5 行哈希、requestUrl 均一致） → 复用旧 traceId，跳过 xhy_exception_log 写入，HTTP 200、业务码 0（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L86-L90`）
- xhy_exception_log 插入抛异常 → 异常被 catch，仅记录 error 日志，仍返回 traceId，HTTP 200、业务码 0（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L83-L85`）
- 系统时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException("Clock moved backwards. Refusing to generate id")；HTTP 状态与业务码未在 digest 中给出（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）
- 无 Web 请求上下文导致 IpUtil.getClientIp() 返回 null → ipAddress 保持为空，后续仍按流程去重与落库（`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L23-L26`）

### 5.4 静态不可判定 / 待核实项

- MAX_CACHE_SIZE 与 exceptionCacheList 的初始化值未在切片中展示。
- Clock moved backwards 及通用 RuntimeException 对应的全局 HTTP 状态/业务码未在 digest 中给出。
- 请求体不满足 Valid.Create 校验时由 @Validated 触发参数校验失败，具体错误码未在 digest 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_exception_log` | L79 if (traceId.equals(newTraceId)) | `exceptionLogMapper.insertSelective(exceptionLog)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L82` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminExceptionLogController#saveExceptionLog(com.shy.db.entity.XhyExceptionLog)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminExceptionLogController.java#L33-L46`
- `[L1 other]` `com.shy.common.util.IpUtil#getClientIp()` → `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L18-L34`（条件：`L42 if (exceptionLog != null && StringUtils.isBlank(exceptionLog.getIpAddress()))`）
- `[L1 service]` `com.shy.db.service.impl.XhyExceptionLogServiceImpl#saveExceptionLog(com.shy.db.entity.XhyExceptionLog)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L70-L92`
- `[L2 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`（条件：`L42 if (exceptionLog != null && StringUtils.isBlank(exceptionLog.getIpAddress()))`）
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L72 if (exceptionLog.getId() == null)`）
- `[L2 service]` `com.shy.db.service.impl.XhyExceptionLogServiceImpl#checkAndUpdateExceptionCache(com.shy.db.entity.XhyExceptionLog,java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L100-L133`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L72 if (exceptionLog.getId() == null)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L3 service]` `com.shy.db.service.impl.XhyExceptionLogServiceImpl#buildExceptionCache(com.shy.db.entity.XhyExceptionLog,java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L135-L159`
- `[L3 other]` `com.shy.db.service.impl.XhyExceptionLogServiceImpl.ExceptionCache#equals(com.shy.db.service.impl.XhyExceptionLogServiceImpl.ExceptionCache)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/XhyExceptionLogServiceImpl.java#L59-L66`
