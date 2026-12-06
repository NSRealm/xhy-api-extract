# `POST /admin/organization/deleteBranchProgress` — 删除历程

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ae6ad6e2e7adeb6e` |
| 声明路径模板 | `/admin/organization/deleteBranchProgress` |
| 解析后路径 | `/admin/organization/deleteBranchProgress` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminOrganizationController#deleteBranchProgress(java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminOrganizationController.java#L116-L121` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：9） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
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
| `queryOrForm` | `progressId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端删除分支机构历程接口（POST /admin/organization/deleteBranchProgress），admin_required（Bearer 令牌/开发内网直连）并按 @RequestShId 注入租户 shId，另受请求签名校验约束。流程先按 progressId+shId 读取 xhy_branch_progress 校验历程归属，再做分会数据权限收口，最后逻辑删除该历程；删除位于 @Transactional 事务内，无跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（鉴权与签名校验通过后执行） | branchProgressMapper.selectByPrimaryKeyWithTenant(progressId, shId) 按 id+租户读取 xhy_branch_progress，exist 为 null 时 AssertUtils.error 抛业务异常“历程不存在！” | xhy_branch_progress, branchProgressMapper.selectByPrimaryKeyWithTenant | 得到历程记录；不存在返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L722-L730`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L727` |
| 2 | 当登录主体为分会管理员（currentAdminBranch() 大于 0）时校验，总会管理员直接放行 | branchScopeGuard.assertBranch(exist.getBranchId()) 比对登录分会与历程所属分会，不一致抛 NoAuthorityException | MemberBranchScopeGuard.assertBranch | 校验通过继续；越权返回 HTTP 200、业务码 426 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L74-L86`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L728` |
| 3 | 无条件（归属与权限校验通过后执行） | 调用 deleteBranchProgress(progressId)，由 branchProgressMapper.logicDeleteById(progressId) 对 xhy_branch_progress 执行逻辑删除 | xhy_branch_progress, branchProgressMapper.logicDeleteById | 历程被逻辑删除，接口返回 ResponseUtil.ok()（HTTP 200、业务码 0） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L716-L720`, `xhy-api/src/main/java/com/shy/admin/controller/AdminOrganizationController.java#L116-L121` |

### 5.2 副作用汇总

- **db_write** `xhy_branch_progress`：branchProgressMapper.logicDeleteById(progressId) 对 xhy_branch_progress 做逻辑删除（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L719`）
- **transaction** `OrganizationServiceImpl.deleteBranchProgress`：@Transactional(rollbackFor=Exception.class) 包裹归属查询、权限校验与逻辑删除，异常整体回滚（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L723`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L717`）

### 5.3 边界条件与异常分支

- 历程不存在或不属于当前租户（selectByPrimaryKeyWithTenant 返回 null） → HTTP 200、业务码 447，提示“历程不存在！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L727`）
- 分会管理员删除非本分会历程（adminBranch 与历程 branchId 不一致） → HTTP 200、业务码 426（NoAuthorityException）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L84`）
- 缺少必填查询参数 progressId → HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- progressId 无法转换为 Long（MethodArgumentTypeMismatchException） → HTTP 200、业务码 445（参数类型/绑定失败映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（无登录态/租户身份解析失败） → HTTP 200、业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- logicDeleteById 为 mapper 方法，切片未展示其 SQL，仅能确认按 id 做逻辑删除的语义。
- 删除历程是否联动清理其它关联历程数据无静态证据。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_branch_progress` | 无条件 | `branchProgressMapper.selectByPrimaryKeyWithTenant(progressId,shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L726` |
| `write` (DML) | `xhy_branch_progress` | 无条件 | `branchProgressMapper.logicDeleteById(progressId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L719` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exist == null,"历程不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L727` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L83 if (!Objects.equals(adminBranch,targetBranchId)) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L84` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L723`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L717`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminOrganizationController#deleteBranchProgress(java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminOrganizationController.java#L116-L121`
- `[L1 service]` `com.shy.db.service.impl.OrganizationServiceImpl#deleteBranchProgress(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L722-L730`
- `[L2 component]` `com.shy.db.util.MemberBranchScopeGuard#assertBranch(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L74-L86`
- `[L2 service]` `com.shy.db.service.impl.OrganizationServiceImpl#deleteBranchProgress(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OrganizationServiceImpl.java#L716-L720`
- `[L3 component]` `com.shy.db.util.MemberBranchScopeGuard#currentAdminBranch()` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberBranchScopeGuard.java#L34-L48`
- `[L4 component]` `com.shy.common.util.TokenUtils#getPrincipal()` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48`
- `[L5 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`
- `[L5 component]` `com.shy.common.util.TokenUtils#getTokenKey(javax.servlet.http.HttpServletRequest,boolean)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`
- `[L6 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
