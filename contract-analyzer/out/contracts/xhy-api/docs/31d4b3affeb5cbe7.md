# `GET /server/aiAgent/verifySuperAdmin` — verifySuperAdmin

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `31d4b3affeb5cbe7` |
| 声明路径模板 | `/server/aiAgent/verifySuperAdmin` |
| 解析后路径 | `/server/aiAgent/verifySuperAdmin` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.AiAgentServer#verifySuperAdmin(javax.servlet.http.HttpServletRequest)` |
| 声明返回类型 | `java.util.Map<java.lang.String,java.lang.Object>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/AiAgentServer.java#L43-L64` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |

> Javadoc: 校验调用方是否为平台超管。 @param request  取 Authorization 头（Bearer token 由超管后端原样转发而来） @return {@code} {valid: true/false, adminType: 管理员类型或 null}}；永远 200（判定结果在 body 里）

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

调用方无显式业务参数。

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "additionalProperties": true,
  "x-observedMapKeys": [
    "valid",
    "adminType"
  ]
}
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.AiAgentServer#verifySuperAdmin(javax.servlet.http.HttpServletRequest)` → `xhy-api/src/main/java/com/shy/server/AiAgentServer.java#L43-L64`
- `[L1 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
- `[L1 controller]` `com.shy.server.AiAgentServer#resolveAdminType(com.shy.common.auth.entity.AccessToken)` → `xhy-api/src/main/java/com/shy/server/AiAgentServer.java#L109-L116`
- `[L2 controller]` `com.shy.server.AiAgentServer#resolvePrincipal(com.shy.common.auth.entity.AccessToken)` → `xhy-api/src/main/java/com/shy/server/AiAgentServer.java#L95-L107`
