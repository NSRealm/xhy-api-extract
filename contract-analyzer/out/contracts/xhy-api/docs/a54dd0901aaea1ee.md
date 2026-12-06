# `POST /mina/wx/getMinaSchema` — 短链换取小程序scheme码

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a54dd0901aaea1ee` |
| 声明路径模板 | `/${minaCp.name}/wx/getMinaSchema` |
| 解析后路径 | `/mina/wx/getMinaSchema` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxSmsController#getMinaSchema(java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L162-L196` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：13） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `id` | `java.lang.String` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 456
    },
    "errmsg": {
      "const": "请求过于频繁！"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端短链换取小程序 scheme 码接口（POST /mina/wx/getMinaSchema），受 /mina 匿名准入+Bearer 令牌、开发环境内网免登与请求签名防重放约束。先按 id 查 xhy_short_link，生产环境按客户端 IP 做 Redis 限流（60 秒窗口超过 100 次返回 456），再查 zp_chamber 取 appid/secret，调用微信 generatescheme 接口（access_token 走 Redis 缓存）后返回 scheme 与商会名。无写库、Feign 与事务副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定必填 query 参数 id 后调用 shortLinkService.getById(id)，经 shortLinkMapper.selectByPrimaryKey 读取 xhy_short_link | WxSmsController.getMinaSchema, xhy_short_link | 短链不存在时抛 ValidateException，返回 HTTP 200、业务码 447「未找到短链信息！」 | `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L162-L166`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89` |
| 2 | 仅在 L170 if ("prod".equals(profile)) 成立时触发 | IpUtil.getClientIp 取客户端 IP，读 Redis 键 Constants.SMS_LINK_SCHEMA_LIMIT+ip；计数 >100 返回 456，否则为空时 set(key,1,60)、非空时 incr 并刷新原 TTL | Redis Constants.SMS_LINK_SCHEMA_LIMIT, ResponseUtil.fail(456) | 超限时直接返回 HTTP 200、业务码 456「请求过于频繁！」，不再查商会与换码 | `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L170-L184`, `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L34` |
| 3 | 无条件（短链校验与限流通过后执行） | chamberService.findById(link.getShId()) 经 chamberMapper.selectByPrimaryKey 读取 zp_chamber | zp_chamber | chamber 为空时返回 HTTP 200、业务码 456「请求数据不存在！」 | `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L186-L189`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113` |
| 4 | 无条件（短链与商会校验通过后执行） | wxQrCodeUtil.genScheme(appid, secret, pagePath, query)：getAccessToken 先读 Redis Constants.MINA_TOKEN+appId，未命中则请求 stable_token 并回写 7000 秒，再 RestTemplate 调微信 generatescheme（expire_type=1、expire_interval=15） | 微信 generatescheme, Redis Constants.MINA_TOKEN | 解析响应中的 openlink 作为 scheme；微信返回异常时 scheme 可能为空 | `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L88-L103`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L80` |
| 5 | 无条件（scheme 生成后执行） | 组装 scheme 与 chamberName 两个字段并 ResponseUtil.ok(map) | ResponseUtil.ok | 返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L190-L195`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **redis** `Constants.SMS_LINK_SCHEMA_LIMIT + clientIp；Constants.MINA_TOKEN + appId`：生产环境按 IP 的 60 秒 scheme 请求计数（get/set/incr/expire）与微信 access_token 缓存（7000 秒）（`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L173-L181`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52-L78`）
- **other** `https://api.weixin.qq.com/wxa/generatescheme`：RestTemplate 外部调用微信开放平台生成 scheme；令牌获取另调 /cgi-bin/stable_token（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L98`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L65`）

### 5.3 边界条件与异常分支

- 短链 id 不存在 → 返回 HTTP 200、业务码 447「未找到短链信息！」（`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L166`）
- 缺少必填 query 参数 id → 返回 HTTP 200、业务码 443「参数不对」（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 生产环境同一 IP 在计数窗口内请求超过 100 次 → 返回 HTTP 200、业务码 456「请求过于频繁！」（`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L174-L175`）
- 短链关联的商会不存在（chamber == null） → 返回 HTTP 200、业务码 456「请求数据不存在！」（`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L187-L188`）
- 微信 access_token 获取失败（响应体为空或 token 为空） → 记录 error 日志并返回空 token，后续 generatescheme 可能得到空 openlink（digest 未给出对应业务码）（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L66-L76`）

### 5.4 静态不可判定 / 待核实项

- applicationContext.getActiveProfiles()[0] 在无激活 profile 时可能数组越界，运行环境配置未在 digest 中给出。
- 微信接口返回体仅解析 openlink，未做空值校验，外部失败时的实际表现无法静态确定。
- sign.request-signature 的签名算法与放行规则未在 digest 中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_short_link` | 无条件 | `shortLinkMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L31` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L112` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(link == null,"未找到短链信息！")` | `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L166` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L173`); `set` (`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L178`); `incr` (`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L180`); `expire` (`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L181`); `getExpire` (`xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L181`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxSmsController#getMinaSchema(java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/controller/WxSmsController.java#L162-L196`
- `[L1 service]` `com.shy.db.service.impl.ShortLinkServiceImpl#getById(java.lang.String)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L29-L32`
- `[L1 other]` `com.shy.common.util.IpUtil#getClientIp()` → `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L18-L34`（条件：`L170 if ("prod".equals(profile))`）
- `[L1 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L170 if ("prod".equals(profile))`）
- `[L1 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`（条件：`L177 if (lc == null)`）
- `[L1 other]` `com.shy.common.util.RedisUtil#incr(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213`（条件：`L177 else !(lc == null)`）
- `[L1 other]` `com.shy.common.util.RedisUtil#expire(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L33-L51`（条件：`L177 else !(lc == null)`）
- `[L1 other]` `com.shy.common.util.RedisUtil#getExpire(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L53-L66`（条件：`L177 else !(lc == null)`）
- `[L1 service]` `com.shy.db.service.impl.ChamberServiceImpl#findById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L110-L113`
- `[L1 component]` `com.shy.common.util.WxQrCodeUtil#genScheme(java.lang.String,java.lang.String,java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L83-L104`
- `[L2 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`（条件：`L170 if ("prod".equals(profile))`）
- `[L2 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L186 else !(time > 0)`）
- `[L2 component]` `com.shy.common.util.WxQrCodeUtil#getAccessToken(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L81`
