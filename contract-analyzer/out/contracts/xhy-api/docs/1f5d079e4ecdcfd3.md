# `GET /admin/activity_checkImg/getcollectcode` — getCollectCode

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `1f5d079e4ecdcfd3` |
| 声明路径模板 | `/admin/activity_checkImg/getcollectcode` |
| 解析后路径 | `/admin/activity_checkImg/getcollectcode` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminCheckUtilController#getCollectCode(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCheckUtilController.java#L47-L54` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |

> Javadoc: 获取活动现场收款码（只读，不生成）：管理员打开活动设置页时调用，没生成过返回 null

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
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
| `query` | `activityId` | `java.lang.Integer` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端只读获取活动现场收款码（GET /admin/activity_checkImg/getcollectcode）：按注入租户 shId 与 activityId 查询 zp_activity_wxacode 中已生成的收款码，从未生成过则返回 null，本接口不触发生成。受 Bearer 令牌认证、/admin 主体校验、请求签名与 @RequestShId 注入约束；无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | 管理端鉴权通过后由 @RequestShId 注入 shId；activityId 为必填 @RequestParam，缺失或类型错误在进入方法前被全局异常处理器拦截 | AdminCheckUtilController#getCollectCode, tenant.shId | 鉴权或参数解析失败返回 HTTP 200、业务码 426/443/445，否则进入业务方法 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCheckUtilController.java#L50-L54`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（进入 service 后执行） | getCollectCode 先做空参短路：shId 或 activityId 为 null 时直接返回 null，不查库 | ActivityWxacodeServiceImpl.getCollectCode | 返回 null，最终 collectCode 为 null | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L170-L177` |
| 3 | 无条件（空参短路未命中后执行） | 调用 selectByActivityId→selectByTypeAndSubjectId，执行 codeMapper.selectByExampleLimitOne(example) 查询 zp_activity_wxacode（shId、type=WX_CODE_ACTIVITY、subjectId=activityId、deleted=0） | zp_activity_wxacode, WxCodeTypeEnum.WX_CODE_ACTIVITY | 返回对应活码记录 TkActivityWxacode，无记录时为 null | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L56-L64` |
| 4 | 无条件（查询完成后执行） | 取 wxCode==null ? null : wxCode.getCollectCode()，控制器用 Collections.singletonMap("collectCode", ...) 经 ResponseUtil.ok 返回 | ResponseUtil | 返回 HTTP 200、业务码 0，body 为 {collectCode}；未生成过时 collectCode 为 null | `xhy-api/src/main/java/com/shy/admin/controller/AdminCheckUtilController.java#L52-L53`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L175-L176` |

### 5.3 边界条件与异常分支

- 缺少必填参数 activityId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- activityId 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入失败（未登录或无租户上下文） → 返回 HTTP 200、业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 活动从未生成过收款码 → 返回 HTTP 200、业务码 0，collectCode 为 null（接口只读，不触发生成）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L175-L177`）

### 5.4 静态不可判定 / 待核实项

- 未校验 activityId 对应活动是否存在，直接按码表条件查询
- WxCodeTypeEnum.WX_CODE_ACTIVITY 的具体 type 枚举值未在切片中展示

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_activity_wxacode` | 无条件 | `codeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L63` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminCheckUtilController#getCollectCode(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminCheckUtilController.java#L47-L54`
- `[L1 service]` `com.shy.db.service.impl.ActivityWxacodeServiceImpl#getCollectCode(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L170-L177`
- `[L2 service]` `com.shy.db.service.impl.ActivityWxacodeServiceImpl#selectByActivityId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L51-L54`
- `[L3 service]` `com.shy.db.service.impl.ActivityWxacodeServiceImpl#selectByTypeAndSubjectId(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/ActivityWxacodeServiceImpl.java#L56-L64`
