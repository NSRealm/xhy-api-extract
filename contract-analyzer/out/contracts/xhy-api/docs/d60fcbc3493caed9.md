# `POST /mms/authCompanyEmployee` — 认证单位的单位员工

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d60fcbc3493caed9` |
| 声明路径模板 | `/mms/authCompanyEmployee` |
| 解析后路径 | `/mms/authCompanyEmployee` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsUserController#authCompanyEmployee(java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L272-L282` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：13） |

> Javadoc: 认证单位的单位员工 @param userId  用户id

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `userId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /mms/authCompanyEmployee 认证单位的单位员工：Bearer 令牌认证后由 AuthContext.current() 解析登录主体，requireShId() 取租户 shId（平台身份抛 NoAuthorityException，HTTP 200、业务码 426），随后按 id+shId 条件把 xhy_user.authStatus 更新为 true；接口无 Feign、无事务与事件，参数缺失/类型错误分别返回 443/445。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AuthContext.current() 先从 SecurityContext 取安全链写入的 XhyPrincipal，取不到回退 TokenUtils 从 Redis 会话读取，无请求上下文返回匿名实例。 | XhyPrincipal, AuthContext | 得到当前请求的登录主体，或匿名主体。 | `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L48-L63`, `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L81-L90` |
| 2 | 无条件（前置校验通过后执行） | AuthContext.requireShId() 用 isPlatform() 判断主体（principal 为 null 或 shId 为空/<=0 视为平台身份），否则返回 principal.getShId()。 | AuthContext, shId | 平台身份抛 NoAuthorityException，HTTP 200、业务码 426；否则得到租户 shId。 | `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L135-L145`, `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L114-L119` |
| 3 | 无条件（前置校验通过后执行） | userService.authCompanyEmployee(shId,userId) 委托 UserWriteServiceImpl，构造 ZPExample 条件 id=userId 且 shId=shId，组装仅含 authStatus=true、updateTime 的 XhyUser。 | UserWriteServiceImpl, ZPExample | 完成写库前的参数与更新条件准备，本步骤不读库。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L277-L281`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L198-L204` |
| 4 | 无条件（前置校验通过后执行） | userMapper.updateByExampleSelective(user, example) 按 id+shId 条件更新 xhy_user 的 authStatus 与 updateTime。 | xhy_user | 命中行被更新为已认证；无匹配行时也不报错，影响行数未被校验。 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L199-L205` |
| 5 | 无条件（前置校验通过后执行） | 返回 ResponseUtil.ok() 成功响应对象。 | ResponseUtil.ok | HTTP 200、业务码 0。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L281`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_user`：userMapper.updateByExampleSelective(user,example) 按 id+shId 条件更新 authStatus=true、updateTime（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L205`）

### 5.3 边界条件与异常分支

- 请求缺少必填查询参数 userId → HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- userId 传入非数字等类型转换失败 → HTTP 200、业务码 445（参数类型转换或绑定失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 登录主体为平台身份（principal 为 null 或 shId 为空/<=0） → HTTP 200、业务码 426（NoAuthorityException 上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L140-L142`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- mustExist=true 且请求未携带有效 Authorization 令牌 → 抛 AuthorityExpiredException（凭证缺失/登录过期）（`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L132-L137`）
- userId 与当前租户 shId 不匹配（id+shId 条件无命中行） → 更新 0 行但接口仍返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L200-L205`）

### 5.4 静态不可判定 / 待核实项

- updateByExampleSelective 返回的影响行数未校验，userId 与 shId 不匹配时静默成功。
- AuthorityExpiredException 的响应业务码未在 digest 的 responses 分支中给出，仅知为登录过期语义。
- AuthContext.resolve 回退读取 Redis 会话的细节依赖运行时配置，静态未完全展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByExampleSelective(user,example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L205` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.NoAuthorityException` | `426` | L141 if (isPlatform()) | `new NoAuthorityException()` | `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L142` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsUserController#authCompanyEmployee(java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsUserController.java#L272-L282`
- `[L1 service]` `com.shy.db.service.impl.UserServiceImpl#authCompanyEmployee(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L471-L474`
- `[L1 other]` `com.shy.common.auth.AuthContext#requireShId()` → `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L135-L145`
- `[L1 other]` `com.shy.common.auth.AuthContext#current()` → `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L48-L63`
- `[L2 service]` `com.shy.db.service.impl.UserWriteServiceImpl#authCompanyEmployee(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L198-L206`
- `[L2 other]` `com.shy.common.auth.AuthContext#isPlatform()` → `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L114-L119`
- `[L2 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`
- `[L2 other]` `com.shy.common.auth.AuthContext#of(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L92-L105`
- `[L2 other]` `com.shy.common.auth.AuthContext#resolve(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L81-L90`
- `[L3 component]` `com.shy.common.util.TokenUtils#getPrincipalWithOutCheck(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L64-L72`
- `[L4 component]` `com.shy.common.util.TokenUtils#getTokenKey(javax.servlet.http.HttpServletRequest,boolean)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`
- `[L4 component]` `com.shy.common.util.TokenUtils#anonymous()` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L74-L79`（条件：`L68 if (authentication == null)`）
- `[L5 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
