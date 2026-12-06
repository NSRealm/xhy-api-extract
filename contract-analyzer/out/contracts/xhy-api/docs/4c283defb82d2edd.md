# `GET /mina/wx/user/getStaticFieldsByType` — 获取特定类型的默认字段及答案

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `4c283defb82d2edd` |
| 声明路径模板 | `/${minaCp.name}/wx/user/getStaticFieldsByType` |
| 解析后路径 | `/mina/wx/user/getStaticFieldsByType` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxUserOldApiController#getStaticFieldsByType(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L163-L175` |
| 行为复杂度 | `TRIVIAL`（调用闭包方法数：1） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 获取特定类型的默认字段及答案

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
| 160 | `other` | `meta.api-deprecated` | 仅作弃用版本元数据声明（@Retention(RUNTIME)），当前仓库中没有任何运行时组件消费该注解，不会拒绝调用、不会修改响应头或业务码。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `xh_id` | `java.lang.Integer` | 是 | - |  |
| `query` | `memberId` | `java.lang.Long` | 否 | - |  |
| `query` | `companyId` | `java.lang.Long` | 否 | - |  |
| `query` | `myUserId` | `java.lang.Long` | 否 | - |  |
| `query` | `fieldType` | `java.lang.Integer` | 否 | `3` |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "type": "integer"
    },
    "errmsg": {
      "type": "string"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端旧版接口 GET /mina/wx/user/getStaticFieldsByType，按 xh_id（商会 id）与 fieldType（默认 3）获取特定类型的默认字段及答案（已标注废弃）。路由属于 /mina/** 匿名准入并受请求签名校验，兼容开发环境内网免登与 Bearer 令牌认证。控制器方法体仅返回 ResponseUtil.levelUp()，无数据库读写、无跨服务调用、无事务与事件副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定 GET 查询参数：xh_id 为必填 Integer，memberId/companyId/myUserId 可选 Long，fieldType 可选 Integer 且默认值 3，进入 WxUserOldApiController#getStaticFieldsByType | /mina/wx/user/getStaticFieldsByType | 参数绑定成功则进入方法体；缺 xh_id 返回业务码 443，类型不符返回 445 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L166-L173` |
| 2 | 无条件（前置校验通过后执行） | 调用 ResponseUtil.levelUp() 构造统一包装响应，未调用任何 mapper、Feign 客户端或缓存 | ResponseUtil.levelUp() | 得到统一响应包装对象，不产生任何持久化或远端副作用 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L174` |
| 3 | 无条件（前置校验通过后执行） | 将 ResponseUtil.levelUp() 的返回值直接作为 application/json 响应返回 | application/json | 返回 HTTP 200 JSON 响应 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L169-L175` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 xh_id → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- xh_id/memberId/companyId/myUserId/fieldType 参数类型转换失败 → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 非 String 类型的查询参数传空白串 → 空白串按 null 解析后再参与绑定；xh_id 因此为空时返回 HTTP 200、业务码 443；fieldType 为空时取默认值 3（`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`）

### 5.4 静态不可判定 / 待核实项

- ResponseUtil.levelUp() 的具体响应体字段与业务码未在 digest 中给出，无法静态确认。
- fieldType 默认值 3 对应的字段类型枚举含义未在 digest 中给出。
- memberId、companyId、myUserId 入参在方法体内未被使用，其业务用途无法从源码判定。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxUserOldApiController#getStaticFieldsByType(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L163-L175`
