# `POST /admin/invoiceAgency/syncTaxLoginStatus` — 获取所有代开在税局的登录状态

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `cb7a660dcd85d5fa` |
| 声明路径模板 | `/admin/invoiceAgency/syncTaxLoginStatus` |
| 解析后路径 | `/admin/invoiceAgency/syncTaxLoginStatus` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminInvoiceAgencyController#syncTaxLoginStatus(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L47-L52` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：11） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

调用方无显式业务参数。

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端触发同步租户下所有劳务代开税局登录态的接口（POST /admin/invoiceAgency/syncTaxLoginStatus），要求 admin 鉴权。服务方法标注 @Async 异步执行：先 redisUtil.del 删除 Constants.TAX_LOGIN_USER+shId 缓存，再读 xhy_invoice_agency_setting、以 getFeeListByShId 读 xhy_invoice_agency（联查 xhy_user）得到 userId→手机号，逐个调用票税通 obtainLoginStatus 查询登录态，成功用户 id 拼接后写回 Redis（TTL 3600 秒）；接口立即返回 HTTP 200、业务码 0，无数据库写入。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @RequestShId Integer shId，经 admin 鉴权后调用 @Async 的 invoiceAgencyService.syncTaxLoginStatus(shId)，随后立即 ResponseUtil.ok() 返回 | AdminInvoiceAgencyController#syncTaxLoginStatus, @Async | HTTP 200、业务码 0；实际同步逻辑在异步线程执行 | `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L47-L52`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L881` |
| 2 | 无条件（前置校验通过后执行） | 异步线程内拼 key = Constants.TAX_LOGIN_USER + shId，调用 redisUtil.del(key) 删除旧登录态缓存 | Constants.TAX_LOGIN_USER, redisUtil.del | 旧缓存被删除 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L883-L884`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L90-L101` |
| 3 | 无条件（前置校验通过后执行） | 调用 getSettingByShId 以 settingMapper.selectByExampleLimitOne(example) 按 shId、deleted=false 读 xhy_invoice_agency_setting；为空则直接 return | xhy_invoice_agency_setting, settingMapper.selectByExampleLimitOne | 无开票设置时结束异步流程（不写 Redis） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L886-L889`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L477` |
| 4 | 无条件（前置校验通过后执行） | 调用 invoiceAgencyMapper.getFeeListByShId(shId,null,null) 读取 xhy_invoice_agency（XML 动态 SQL 联查 xhy_user），按 userId→mobile 合并为映射 | xhy_invoice_agency, xhy_user, invoiceAgencyMapper.getFeeListByShId | 得到租户下全部代开用户的 userId→手机号映射 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L891-L893`, `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L45-L72` |
| 5 | 无条件（前置校验通过后执行） | 遍历映射逐个调用 PstEleInvoiceUtil.obtainLoginStatus(agencySetting.taxBureauCode(), mobile) 直连税局 /login/obtainLoginStatus 查询登录态，成功者收集 userId，异常被 catch 忽略 | PstEleInvoiceUtil.obtainLoginStatus, /login/obtainLoginStatus | 成功用户在 userIds 中；失败/异常用户被跳过，不影响其余用户 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L894-L901`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L997-L1017` |
| 6 | 无条件（前置校验通过后执行） | 调用 redisUtil.set(key, String.join(",",userIds), 3600) 将成功用户 id 列表写入 Redis 缓存，TTL 3600 秒 | Redis, redisUtil.set | 缓存写入（RedisUtil 内部异常仅记录日志并返回 false） | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L902`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L184-L187` |

### 5.2 副作用汇总

- **redis** `Constants.TAX_LOGIN_USER + shId`：redisUtil.del(key) 删除旧缓存；redisUtil.set(key,String.join(",",userIds),3600) 写入成功用户 id 列表（TTL 3600s）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L884`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L902`）
- **other** `@Async 异步线程`：syncTaxLoginStatus 标注 @Async，全部查询与缓存写入在异步线程执行，对外接口立即返回（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L881`）
- **other** `税局/票税通 HTTP 直连`：PstEleInvoiceUtil.obtainLoginStatus 通过 HttpRequest 直连税局 /login/obtainLoginStatus（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L1003-L1007`）

### 5.3 边界条件与异常分支

- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 租户无开票设置（getSettingByShId 返回 null） → 异步流程直接 return，Redis 键维持删除后状态，接口仍返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L886-L889`）
- 税局返回 success=false 或 code 不等于 S000 → 抛 BizException(416)“登录过期，需重新登陆税局！”，被循环内 catch 忽略，该用户不进入缓存结果（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L1012`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L899-L900`）
- 税局 HTTP 调用超时或网络异常 → networkException 生成 BizException，被循环内 catch 忽略，不影响其余用户与最终缓存写入（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L829`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L794-L807`）

### 5.4 静态不可判定 / 待核实项

- @Async 线程池配置与异步异常传播策略（异步内部异常不影响调用方返回）未在切片中展开。
- getFeeListByShId 的 XML 动态 SQL 联表字段与去重规则依赖实际 SQL，静态未完全展开。
- 税局登录态查询为串行循环，并发/限流行为未在切片中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_invoice_agency` | 无条件 | `invoiceAgencyMapper.getFeeListByShId(shId,null,null)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L891` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L45-72` |
| `read` (SELECT) | `xhy_user` | 无条件 | `invoiceAgencyMapper.getFeeListByShId(shId,null,null)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L891` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceAgencyMapper.xml#L45-72` |
| `read` (SELECT) | `xhy_invoice_agency_setting` | 无条件 | `settingMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L477` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L1011 if (!success) | `new BizException(416,"登录过期，需重新登陆税局！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L1012` |
| `com.shy.common.exception.BizException` | `-` | L1014 if (!Objects.equals("S000",object.getStr("code"))) | `new BizException(416,"登录过期，需重新登陆税局！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L1015` |
| `com.shy.common.exception.BizException` | `-` | - | `networkException(action,e)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L829` |

- **事务/异步/数据源/缓存**：`@Async` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L881`)
- **事件 / Redis / MQ 交互**：`del` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L884`); `set` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L902`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminInvoiceAgencyController#syncTaxLoginStatus(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminInvoiceAgencyController.java#L47-L52`
- `[L1 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#syncTaxLoginStatus(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L880-L903`
- `[L2 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`
- `[L2 service]` `com.shy.db.service.impl.InvoiceAgencyServiceImpl#getSettingByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/InvoiceAgencyServiceImpl.java#L473-L478`
- `[L2 other]` `com.shy.common.util.FunctionUtils#mapMerge()` → `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L14-L16`
- `[L2 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#obtainLoginStatus(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L997-L1017`
- `[L2 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`
- `[L3 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#executeForBody(cn.hutool.http.HttpRequest,java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L821-L831`
- `[L3 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L186 else !(time > 0)`）
- `[L4 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#networkException(java.lang.String,java.lang.Exception)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L794-L807`
- `[L5 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#isTimeout(java.lang.Throwable)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L779-L792`
