# `GET /qr/checkCode` — checkCode

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `1f34d4bddbf8b5b9` |
| 声明路径模板 | `/qr/checkCode` |
| 解析后路径 | `/qr/checkCode` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.qr.controller.WxQrController#checkCode(java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/qr/controller/WxQrController.java#L22-L28` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：3） |

> Javadoc: 校验二维码并返回 actionId（旧小程序扫普通二维码时调用）。

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `code` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |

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
        "integer",
        "null"
      ]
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：旧小程序扫普通二维码时的校验接口（GET /qr/checkCode），属于 public_ignore_path 白名单，跳过认证与主体校验。必填 query 参数 code 必须以配置 qrDomain 开头，否则抛业务码 456“二维码不合法！”；随后截取 ticket 从 Redis Hash 读取 actionId，缺失则抛业务码 456“二维码已过期！”，存在则以业务码 0 的 JSON 返回 Integer 类型的 actionId。仅有 1 次 Redis 只读访问，无数据库写入与 Feign 副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（白名单放行后直接进入控制器） | 控制器接收必填 query 参数 code，调用 qrLoginService.checkCode(code)，结果经 ResponseUtil.ok 包装为业务码 0 的 JSON。 | code, actionId | 返回 HTTP 200、application/json，data 为 Integer 类型的 actionId。 | `xhy-api/src/main/java/com/shy/qr/controller/WxQrController.java#L25-L27`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |
| 2 | 无条件（前置校验通过后执行） | 校验 code 是否以配置 qrDomain 开头；不满足时抛 BizException(456, "二维码不合法！")。 | code, qrDomain | 前缀合法继续处理；否则返回 HTTP 200、业务码 456。 | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L173-L176` |
| 3 | 无条件（前置校验通过后执行） | 调用 code.replace(qrDomain, "") 得到 ticket，再调用 redisUtil.hget(ticket, "actionId") 读取二维码记录的 actionId。 | ticket, actionId | 返回 Redis Hash 中 actionId 对应的 Object，可能为 null。 | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L177-L178`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L225-L227` |
| 4 | 无条件（前置校验通过后执行） | 判断 actionId 是否为 null：为 null 时抛 BizException(456, "二维码已过期！")；非空则 Integer.valueOf(actionId.toString()) 作为返回值。 | actionId | 非空返回 Integer actionId；为 null 返回 HTTP 200、业务码 456。 | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L179-L182` |

### 5.2 副作用汇总

- **redis** `Redis Hash ticket（code 去掉 qrDomain 前缀）`：只读调用 redisUtil.hget(ticket, "actionId") 查询二维码 actionId，读取后解绑 Redis 连接，不写库。（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L178`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L225-L229`）

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 code（MissingServletRequestParameterException） → 由全局异常处理器返回 HTTP 200、业务码 443，提示缺少必填请求参数。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- code 不以配置 qrDomain 开头（L174 if (!code.startsWith(qrDomain))） → 抛出 BizException(456, "二维码不合法！")，返回 HTTP 200、业务码 456。（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L175`）
- Redis 中该 ticket 不存在 actionId（L179 if (actionId == null)） → 抛出 BizException(456, "二维码已过期！")，返回 HTTP 200、业务码 456。（`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L180`）

### 5.4 静态不可判定 / 待核实项

- qrDomain 的取值来源（配置或常量）未在 digest 中给出，无法确定具体二维码域名。
- ticket 与 actionId 由二维码生成侧写入 Redis，写入结构和过期策略不在本接口上下文。
- Redis 访问异常时 hget 无本地 catch，最终响应映射依赖全局异常处理器，静态无法确定。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。
**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L174 if (!code.startsWith(qrDomain)) | `new BizException(456,"二维码不合法！")` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L175` |
| `com.shy.common.exception.BizException` | `-` | L179 if (actionId == null) | `new BizException(456,"二维码已过期！")` | `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L180` |

- **事件 / Redis / MQ 交互**：`hget` (`xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L178`); `opsForHash` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L227`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L229`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.qr.controller.WxQrController#checkCode(java.lang.String)` → `xhy-api/src/main/java/com/shy/qr/controller/WxQrController.java#L22-L28`
- `[L1 service]` `com.shy.qr.service.QrLoginService#checkCode(java.lang.String)` → `xhy-api/src/main/java/com/shy/qr/service/QrLoginService.java#L170-L183`
- `[L2 other]` `com.shy.common.util.RedisUtil#hget(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L218-L231`
