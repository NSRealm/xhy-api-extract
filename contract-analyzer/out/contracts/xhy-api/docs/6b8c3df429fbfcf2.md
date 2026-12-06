# `POST /admin/chamberSession/import` — 导入历届会员

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `6b8c3df429fbfcf2` |
| 声明路径模板 | `/admin/chamberSession/import` |
| 解析后路径 | `/admin/chamberSession/import` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminChamberSessionController#importSessionFile(java.lang.String,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberSessionController.java#L179-L194` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：4） |

> Javadoc: 导入历届会员 @param filePath    文件路径，作redis的key用，可以获取预检时整理出的导入数据 @param shId        shId @param sessionNum  届数 @return 导入的数据的相关信息，如导入数据的条数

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
| `queryOrForm` | `filePath` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `sessionNum` | `java.lang.Integer` | 是 | - |  |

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
      "type": "object",
      "additionalProperties": true,
      "x-observedMapKeys": [
        "importCount"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：导入历届会员：POST /admin/chamberSession/import 为管理端接口，受 Bearer/管理端主体校验、请求签名与 @RequestShId 租户注入约束。以 filePath 为 key 从 Redis 读取预检数据并反序列化为 ZpMemberSession 列表，批量写入 zp_member_session，随后删除该 Redis 缓存并返回导入条数；本接口无数据库读取。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收必填参数 filePath、sessionNum 与 @RequestShId 注入的 shId，调用 chamberSessionService.importSessionFile(filePath, shId, sessionNum) | filePath, shId | 进入 service 层导入流程 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberSessionController.java#L189-L193` |
| 2 | 无条件（前置校验通过后执行） | 按 filePath 从 Redis 读取预检数据：redisUtil.get(filePath) | Redis, filePath | 返回缓存中的预检 JSON 字符串或 null | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L535` |
| 3 | 仅在 L537 infos == null 成立时触发 | 缓存为空时 AssertUtils.error(infos == null, "导入预检数据已失效，请重新点击上传！") 抛出 ValidateException | ValidateException | 返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L537` |
| 4 | 仅在 L542 JSON.parseArray 抛出 JSONException 时触发 | JSON.parseArray(infos.toString(), ZpMemberSession.class) 反序列化预检数据；解析失败抛 ValidateException("导入预检数据已损坏，请重新上传文件后再导入！") | ZpMemberSession | 解析成功得到待导入列表，失败返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L541-L544` |
| 5 | 无条件（前置校验通过后执行） | 调用 memberSessionMapper.batchInsertSelective(memberSessions) 批量写入 zp_member_session | zp_member_session, memberSessionMapper.batchInsertSelective | 预检数据落库 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L547` |
| 6 | 无条件（前置校验通过后执行） | 调用 redisUtil.del(filePath) 删除 Redis 中的预检缓存，避免重复导入 | Redis, filePath | 缓存 key 被删除 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L549` |
| 7 | 无条件（前置校验通过后执行） | 返回 String.valueOf(memberSessions.size())，控制器组装 {importCount} 并 ResponseUtil.ok(map) | importCount, ResponseUtil.ok | 返回 HTTP 200、业务码 0，data.importCount 为导入条数 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L551`, `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberSessionController.java#L190-L193` |

### 5.2 副作用汇总

- **db_write** `zp_member_session`：memberSessionMapper.batchInsertSelective(memberSessions) 批量插入预检数据（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L547`）
- **redis** `Redis key=filePath（预检缓存）`：redisUtil.get(filePath) 读取预检数据，导入成功后 redisUtil.del(filePath) 删除该 key（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L535`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L549`）

### 5.3 边界条件与异常分支

- filePath 对应的预检缓存不存在或已过期（infos == null） → 返回 HTTP 200、业务码 447，提示“导入预检数据已失效，请重新点击上传！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L537`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 缓存内容无法反序列化（L542 捕获 JSONException） → 返回 HTTP 200、业务码 447，提示“导入预检数据已损坏，请重新上传文件后再导入！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L544`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 缺少必填 query/form 参数 filePath 或 sessionNum（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- sessionNum 参数类型转换失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 上下文注入缺失（@RequestShId 解析抛出 NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- 预检缓存由 importPreview 的 redisUtil.set(key, ..., 600) 写入，本接口 digest 未包含其 TTL 与写入方细节
- batchInsertSelective 的具体列与批量大小由 Mapper 动态 SQL 决定，未在 digest 中展开
- RedisUtil.del 内部有单 key/多 key 分支，本接口仅传入单个 filePath

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_member_session` | 无条件 | `memberSessionMapper.batchInsertSelective(memberSessions)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L547` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(infos == null,"导入预检数据已失效，请重新点击上传！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L537` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L544` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L535`); `del` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L549`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminChamberSessionController#importSessionFile(java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberSessionController.java#L179-L194`
- `[L1 service]` `com.shy.db.service.impl.ChamberSessionServiceImpl#importSessionFile(java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberSessionServiceImpl.java#L533-L552`
- `[L2 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L2 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`
