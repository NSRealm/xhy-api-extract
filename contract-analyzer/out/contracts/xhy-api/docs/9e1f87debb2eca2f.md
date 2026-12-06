# `GET /mms/signUp/getSignPayTimer` — 获取当前报名支付倒计时

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `9e1f87debb2eca2f` |
| 声明路径模板 | `/mms/signUp/getSignPayTimer` |
| 解析后路径 | `/mms/signUp/getSignPayTimer` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSignUpController#getSignPayTimer(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L199-L204` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `query` | `requestId` | `java.lang.Long` | 是 | - |  |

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
      "type": "string",
      "x-javaType": "J",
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：获取当前报名支付倒计时的只读接口：GET /mms/signUp/getSignPayTimer 由 MmsSignUpController 提供，需 Bearer 令牌（开发环境内网直连可免登）并经 @LoginInfo 注入 XhyPrincipal，同时受请求签名校验与慢 SQL 监控横切。流程为校验登录协会/用户标识，按 requestId 读取 xhy_sign_up_request 并校验记录未删除、属于当前协会且属于当前用户，最后返回 Redis key SIGN_REQUEST+requestId 的剩余过期秒数；不写库、不调用 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入控制器后首先执行） | requirePrincipalShId/requirePrincipalUserId 校验 @LoginInfo 注入的 XhyPrincipal，取出当前协会 shId 与登录用户 userId | XhyPrincipal | 通过则得到 shId、userId；shId 缺失抛 ValidateException（447），userId 无效抛 NeedLoginException | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L201-L204`, `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L444-L454` |
| 2 | 无条件（登录主体校验通过后执行） | requireOwnedRequest 经 signUpRequestService.getRequestById → requestMapper.selectByPrimaryKey(requestId) 读取 xhy_sign_up_request，校验未删除且 shId/userId 均归属当前登录主体 | xhy_sign_up_request | 校验不通过抛 ValidateException（447，“未找到当前用户的报名记录！”） | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L495-L504`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L44-L49` |
| 3 | 无条件（报名记录归属校验通过后执行） | redisUtil.getExpire(Constants.SIGN_REQUEST + requestId) 经 redisTemplate.getExpire(key) 查询倒计时剩余过期秒数，finally 中解绑连接 | Redis key SIGN_REQUEST+requestId | 返回剩余秒数；-1 表示永久有效，-2 表示已过期或不存在 | `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L53-L66`, `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L203` |
| 4 | 无条件（倒计时查询完成后执行） | ResponseUtil.ok(剩余秒数) 包装为统一响应体 | RestController 响应体 | 返回 HTTP 200、业务码 0，data 为 Redis key 剩余过期时间（long） | `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **redis** `SIGN_REQUEST{requestId}`：只读查询该 key 的剩余过期时间（秒），本接口不写入、不删除、不续期缓存（`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L203`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L60-L65`）

### 5.3 边界条件与异常分支

- principal 为 null 或 principal.getShId() 为 null → 返回 HTTP 200、业务码 447，提示“未找到当前登录协会！”（`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445`）
- principal 为 null、userId 为 null 或 userId <= 0 → 返回 HTTP 200、业务码 426（NeedLoginException 登录态缺失映射）（`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L450-L452`）
- 缺少必填查询参数 requestId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- requestId 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 报名申请不存在、已删除、不属于当前协会或不属于当前用户 → 返回 HTTP 200、业务码 447，提示“未找到当前用户的报名记录！”（`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L499-L502`）

### 5.4 静态不可判定 / 待核实项

- Redis key SIGN_REQUEST+requestId 的写入与倒计时起点在其它报名/支付流程中完成，本接口闭包内不可见。
- getExpire 返回 -1/-2 时前端如何展示倒计时不由后端决定。
- 请求签名校验的生效范围与慢 SQL 阈值依赖运行时配置。
- 447/426 异常响应体的具体字段与文案由全局异常处理器统一生成。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByPrimaryKey(requestId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L48` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(request == null \|\| Boolean.TRUE.equals(request.getDeleted()) \|\| !Objects.equals(request.getShId(),shId) \|\| !Objects.equals(request.getUserId()...` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L499` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(principal == null \|\| principal.getShId() == null,"未找到当前登录协会！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L445` |
| `com.shy.common.exception.NeedLoginException` | `-` | L450 if (principal == null \|\| principal.getUserId() == null \|\| principal.getUserId() <= 0) | `new NeedLoginException()` | `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L451` |

- **事件 / Redis / MQ 交互**：`getExpire` (`xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L203`); `getExpire` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L62`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L64`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSignUpController#getSignPayTimer(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L199-L204`
- `[L1 controller]` `com.shy.mms.controller.MmsSignUpController#requireOwnedRequest(java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L495-L504`
- `[L1 other]` `com.shy.common.util.RedisUtil#getExpire(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L53-L66`
- `[L2 controller]` `com.shy.mms.controller.MmsSignUpController#requirePrincipalShId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L444-L447`
- `[L2 controller]` `com.shy.mms.controller.MmsSignUpController#requirePrincipalUserId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSignUpController.java#L449-L454`
- `[L2 service]` `com.shy.db.service.impl.SignUpRequestServiceImpl#getRequestById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRequestServiceImpl.java#L541-L545`
- `[L3 component]` `com.shy.db.service.support.SignUpRequestQuerySupport#getRequestById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L44-L49`
