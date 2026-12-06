# `GET /mina/wx/h5cache/getUrl` — 获取H5缓存URL

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b74f3bafbc3e5eaf` |
| 声明路径模板 | `/${minaCp.name}/wx/h5cache/getUrl` |
| 解析后路径 | `/mina/wx/h5cache/getUrl` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxH5CacheController#getUrl(java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxH5CacheController.java#L40-L50` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `query` | `key` | `java.lang.String` | 否 | - | 缓存key，不传默认console_h5_url |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": -1
    },
    "errmsg": {
      "const": "URL不存在"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：获取 H5 缓存 URL（GET /mina/wx/h5cache/getUrl），可选 query 参数 key 经 H5CacheKeyUtil.resolve 白名单解析后回落默认 key，再从 Redis 读取 URL 并包装返回。接口处于会员端匿名准入、Bearer/开发内网免登与请求签名横切之下；无数据库访问，唯一基础设施副作用是读取 Redis。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入 handler 前由过滤器/拦截器执行） | 接收 GET /mina/wx/h5cache/getUrl，解析可选参数 key（@RequestParam required=false）；会员端 /mina/** 匿名准入，Bearer 令牌/开发环境内网免登与请求签名校验生效。 | key | 获得可能为 null 的 key，进入控制器逻辑。 | `xhy-api/src/main/java/com/shy/wx/controller/WxH5CacheController.java#L40-L42`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85` |
| 2 | 无条件（取参完成后执行） | 调用 H5CacheKeyUtil.resolve(key) 解析缓存 key：key 非空白且命中 ALLOWED_KEYS 白名单时取其 trim 后值，否则返回默认 key（DEFAULT_KEY）。 | H5CacheKeyUtil.resolve | 得到最终用于访问 Redis 的缓存 key。 | `xhy-common/src/main/java/com/shy/common/util/H5CacheKeyUtil.java#L24-L33` |
| 3 | 无条件（key 解析完成后执行） | 执行 redisTemplate.opsForValue().get(H5CacheKeyUtil.resolve(key)) 从 Redis 读取 H5 缓存 URL。 | Redis | 得到 url 或 null。 | `xhy-api/src/main/java/com/shy/wx/controller/WxH5CacheController.java#L43` |
| 4 | 仅在 url == null 时触发 | 返回 ResponseUtil.fail(-1, "URL不存在")。 | ResponseUtil.fail | 返回 HTTP 200、业务码 -1，message 为“URL不存在”。 | `xhy-api/src/main/java/com/shy/wx/controller/WxH5CacheController.java#L45-L46` |
| 5 | 仅在 url != null 时触发 | 返回 ResponseUtil.ok(url)，HTTP 200、业务码 0，data 为 URL 字符串。 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 和 H5 缓存 URL。 | `xhy-api/src/main/java/com/shy/wx/controller/WxH5CacheController.java#L49`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **redis** `Redis H5 缓存 key（经 H5CacheKeyUtil.resolve 解析）`：通过 redisTemplate.opsForValue().get(...) 读取 Redis 中的 H5 缓存 URL，本接口只读不写。（`xhy-api/src/main/java/com/shy/wx/controller/WxH5CacheController.java#L43`）

### 5.3 边界条件与异常分支

- Redis 中对应 key 无值（url == null） → 返回 HTTP 200、业务码 -1，message 为“URL不存在”。（`xhy-api/src/main/java/com/shy/wx/controller/WxH5CacheController.java#L45-L46`）
- key 为空、空白或不在白名单 → 回落默认 key（DEFAULT_KEY）后继续查询，不因 key 非法报错。（`xhy-common/src/main/java/com/shy/common/util/H5CacheKeyUtil.java#L28-L32`）

### 5.4 静态不可判定 / 待核实项

- ALLOWED_KEYS 白名单与 DEFAULT_KEY 的具体常量值未在摘要中给出。
- Redis 中 H5 URL 的写入方、过期策略与多租户隔离未在摘要中给出。
- 请求签名校验的版本/密钥判定细节未展开。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。
- **事件 / Redis / MQ 交互**：`opsForValue` (`xhy-api/src/main/java/com/shy/wx/controller/WxH5CacheController.java#L43`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxH5CacheController#getUrl(java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/controller/WxH5CacheController.java#L40-L50`
- `[L1 other]` `com.shy.common.util.H5CacheKeyUtil#resolve(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/H5CacheKeyUtil.java#L24-L33`
