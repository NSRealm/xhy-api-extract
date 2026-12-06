# `GET /mms/sign/qr/status` — 轮询签名状态

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `8079e3b1fcc8fcee` |
| 声明路径模板 | `/mms/sign/qr/status` |
| 解析后路径 | `/mms/sign/qr/status` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSignQrController#status(java.lang.Integer,java.lang.String,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignQrController.java#L33-L37` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：13） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `ticket` | `java.lang.String` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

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
      "type": "object",
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/sign/qr/status 轮询签名二维码票据状态：需 Bearer 令牌认证，@RequestUser 注入 userId，ticket 须匹配固定正则（开发环境内网直连可按 shId 免登注入租户）。服务层先校验 Redis 票据存在性与归属，再读 Hash 的 status/signUrl 与 TTL，返回 status、signUrl、expireSeconds；全程只读 Redis，无写库与跨服务调用，票据不存在返回 EXPIRED，非法或归属不符抛 BizException。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（Bearer 令牌认证通过后执行） | 接收 GET /mms/sign/qr/status，绑定 @RequestParam shId、ticket 与 @RequestUser userId，调用 signQrService.status(ticket, shId, userId) 并用 ResponseUtil.ok 包装 | MmsSignQrController#status, signQrService.status | 进入二维码状态查询服务 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignQrController.java#L33-L37` |
| 2 | 无条件（参数绑定完成后先做票据格式校验） | requireTicketKey(ticket)：ticket 为空白或不匹配 TICKET_PATTERN 时抛 BizException（二维码已过期，请重新生成），否则由 ticketKey 拼出 Redis Hash 键 | requireTicketKey(ticket), ticketKey(ticket) | 得到票据 Redis key；非法票据中断请求 | `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L215-L220`, `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L222-L224` |
| 3 | 无条件（票据键拼接完成后查询 Redis） | redisUtil.hasKey(key) 判断票据键是否存在；不存在时经 statusResult 返回 STATUS_EXPIRED、signUrl=null、expireSeconds=0 | redisUtil.hasKey(key), statusResult | 票据不存在时直接返回 code 0 与 EXPIRED 状态 | `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L106-L108`, `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L260-L266` |
| 4 | 无条件（票据键存在后校验归属） | assertTicketOwner：用 hget 读取票据 Hash 的 shId、userId，与入参 shId、登录 userId 比对，任一为空或不一致抛 BizException（该二维码不属于当前账号） | assertTicketOwner, hget(key,field) | 归属校验通过继续读取状态，否则业务异常 | `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L226-L233`, `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L268-L271` |
| 5 | 无条件（归属校验通过后执行） | hgetString 读取 status、signUrl，redisUtil.getExpire 取剩余 TTL；status 为空默认 STATUS_WAIT，expire 取 Math.max(getExpire,0) 后组装 statusResult 返回 | hgetString(key,status), redisUtil.getExpire(key), statusResult | HTTP 200、业务码 0，返回 status、signUrl、expireSeconds | `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L110-L114`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L60-L65` |

### 5.2 副作用汇总

- **redis** `签名二维码票据 Hash（SignQrConstants.TICKET_KEY_PREFIX + ticket）`：仅通过 RedisUtil.hasKey/getExpire/hget 只读查询票据 Hash 的状态与 TTL，不写入、不修改、不删除键（`xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L107`, `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L113`, `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L269`）

### 5.3 边界条件与异常分支

- ticket 为空白或不符合 TICKET_PATTERN → HTTP 200，业务异常提示“二维码已过期，请重新生成”（BizException 经全局异常处理返回）（`xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L216-L218`）
- Redis 中票据 key 不存在（hasKey 返回 false） → HTTP 200、业务码 0，data.status=EXPIRED、signUrl=null、expireSeconds=0（`xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L107-L108`）
- 票据记录的 shId 或 userId 与入参/当前登录用户不一致 → HTTP 200，业务异常提示“该二维码不属于当前账号”（BizException）（`xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L229-L232`）
- 缺少必填 query 参数 shId 或 ticket → HTTP 200、业务码 443（MissingServletRequestParameterException 全局映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 传入非整数导致类型转换失败 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException 全局映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestUser 登录用户上下文缺失（NoAuthorityException） → HTTP 200、业务码 426（上下文注入缺失全局映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- Redis 访问异常（RedisUtil.hasKey 捕获异常） → hasKey 吞异常返回 false，按票据不存在处理并返回 EXPIRED（`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L74-L82`）

### 5.4 静态不可判定 / 待核实项

- BizException 的具体业务码与响应体结构取决于 GlobeExceptionHandler 对 BizException 的处理，digest 未给出该映射。
- TICKET_PATTERN 正则以及 SignQrConstants 的 TICKET_KEY_PREFIX/STATUS_WAIT/STATUS_EXPIRED 常量值未在切片中给出。
- 开发环境内网直连免登（InnerAccessAuthFilter/IpUtil）的启用环境与 IP 白名单配置未在 digest 中展开。
- 签名二维码票据的写入接口与 TTL 设置未在 digest 中体现，本接口仅做只读轮询。
- redisUtil.getExpire 返回 -1（永久）/ -2（不存在）时被 Math.max 归零，前端如何解释该 0 值未在 digest 说明。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。
**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L216 if (StringUtils.isBlank(ticket) \|\| !TICKET_PATTERN.matcher(ticket).matches()) | `new BizException("二维码已过期，请重新生成")` | `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L217` |
| `com.shy.common.exception.BizException` | `-` | L229 if (shId == null \|\| userId == null \|\| !Objects.equals(ticketShId,shId) \|\| !Objects.equals(ownerId,userId...) | `new BizException("该二维码不属于当前账号")` | `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L231` |

- **事件 / Redis / MQ 交互**：`hasKey` (`xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L107`); `getExpire` (`xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L113`); `hasKey` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`); `hget` (`xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L269`); `getExpire` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L62`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64`); `opsForHash` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L227`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSignQrController#status(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignQrController.java#L33-L37`
- `[L1 service]` `com.shy.signqr.service.impl.SignQrServiceImpl#status(java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L104-L115`
- `[L2 service]` `com.shy.signqr.service.impl.SignQrServiceImpl#requireTicketKey(java.lang.String)` → `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L215-L220`
- `[L2 other]` `com.shy.common.util.RedisUtil#hasKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82`
- `[L2 service]` `com.shy.signqr.service.impl.SignQrServiceImpl#statusResult(java.lang.String,java.lang.String,long)` → `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L260-L266`（条件：`L107 if (!redisUtil.hasKey(key))`）
- `[L2 service]` `com.shy.signqr.service.impl.SignQrServiceImpl#assertTicketOwner(java.lang.String,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L226-L233`
- `[L2 service]` `com.shy.signqr.service.impl.SignQrServiceImpl#hgetString(java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L268-L271`
- `[L2 other]` `com.shy.common.util.RedisUtil#getExpire(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L53-L66`
- `[L2 service]` `com.shy.signqr.service.impl.SignQrServiceImpl#statusResult(java.lang.String,java.lang.String,long)` → `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L260-L266`
- `[L3 service]` `com.shy.signqr.service.impl.SignQrServiceImpl#ticketKey(java.lang.String)` → `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L222-L224`
- `[L3 service]` `com.shy.signqr.service.impl.SignQrServiceImpl#hgetInt(java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L278-L281`
- `[L3 service]` `com.shy.signqr.service.impl.SignQrServiceImpl#hgetLong(java.lang.String,java.lang.String)` → `xhy-api/src/main/java/com/shy/signqr/service/impl/SignQrServiceImpl.java#L273-L276`
- `[L3 other]` `com.shy.common.util.RedisUtil#hget(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L218-L231`
