# `GET /mina/wx/message/unReadCount` — unReadCount

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `dbeb2f64bb1e2ce1` |
| 声明路径模板 | `/${minaCp.name}/wx/message/unReadCount` |
| 解析后路径 | `/mina/wx/message/unReadCount` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMessageController#unReadCount(java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java#L78-L87` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `query` | `shId` | `java.lang.Integer` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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
      "type": "integer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mina/wx/message/unReadCount 统计当前用户小程序未读消息数：userId 为 0 时直接返回 0，否则按 shId、userId、deleted=0、readStatus=0 且排除管理端类型统计 xhy_user_message。接口属 /mina/** 匿名准入并受 Bearer/内网直连认证与请求签名横切；只读，无写库与 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器即执行） | 接收 GET /mina/wx/message/unReadCount，@RequestUser(false) 解析 userId（允许匿名），shId 为可选 query 参数；/mina/** 匿名准入，叠加 Bearer/内网直连认证与请求签名校验。 | WxMessageController#unReadCount, userId/shId | 得到 userId 与 shId 后进入未读统计逻辑；shId 类型错误由全局异常处理器转 445。 | `xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java#L78-L87`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85` |
| 2 | 仅在 L80 if (userId == 0) 成立时触发 | 直接 return ResponseUtil.ok(0)，不查询数据库。 | HTTP 响应体 | HTTP 200、业务码 0、data 为 0。 | `xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java#L78-L87` |
| 3 | 仅在 L80 if (userId == 0) 不成立时触发 | 调用 messageService.getUnReadMessageCountForWx(shId,userId)，执行 userMessageMapper.selectCountByExample(example)，按 shId、userId、deleted=0、readStatus=0 并排除管理端类型统计 xhy_user_message；userId 为 null/0 时直接返回 0。 | xhy_user_message | 得到未读消息计数。 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L320-L331`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L330` |
| 4 | 无条件（统计完成后执行） | return ResponseUtil.ok(unReadMessageCount) 返回未读数量。 | HTTP 响应体 | HTTP 200、业务码 0、data 为未读计数。 | `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- userId 为 0（未登录）或服务层收到 null/0 的 userId → 控制器 L80 提前返回 0；服务层 L322 也直接返回 0，接口 HTTP 200、业务码 0。（`xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java#L78-L87`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L320-L331`）
- shId 参数类型转换失败 → 返回 HTTP 200、业务码 445（参数类型/绑定校验失败）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 上下文注入缺失（@RequestUser 解析抛 NoAuthorityException） → 返回 HTTP 200、业务码 426。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 消息类型属 CONSOLE_ONLY_TYPES 或最终评论投票消息（WX_EXCLUDE_FINAL_COMMENT_VOTE_MSG） → 这些消息被排除在统计条件外，不计入未读数，接口仍返回业务码 0。（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L320-L331`）

### 5.4 静态不可判定 / 待核实项

- @RequestUser(false) 未登录时的注入值（0 或 null）未在 digest 展开；若为 null，控制器 userId == 0 拆箱存在 NPE 风险。
- WX_EXCLUDE_FINAL_COMMENT_VOTE_MSG 与 CONSOLE_ONLY_TYPES 常量内容未展开，排除的具体消息类型无法确定。
- shId 由前端显式传入，源码未见与 token 内租户比对，跨租户统计风险取决于上层调用方。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_user_message` | 无条件 | `userMessageMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L330` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMessageController#unReadCount(java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java#L78-L87`
- `[L1 service]` `com.shy.db.service.impl.MessageServiceImpl#getUnReadMessageCountForWx(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L320-L331`
