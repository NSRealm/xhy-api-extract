# `GET /admin/eleInvoice/getProductCodeTree` — 获取商品编码

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a37ffbf4357e2ffc` |
| 声明路径模板 | `/admin/eleInvoice/getProductCodeTree` |
| 解析后路径 | `/admin/eleInvoice/getProductCodeTree` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminEleInvoiceController#getProductCodeTree(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminEleInvoiceController.java#L124-L129` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：32） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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
    "data": {}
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /admin/eleInvoice/getProductCodeTree 供管理端获取电子发票商品编码树，需管理端鉴权与请求签名，shId 由 @RequestShId 注入。票税通实现先读 xhy_ele_invoice_info 并获取有效 token（过期时 Redisson 单飞锁刷新、有效期变化则 updateByPrimaryKeySelective 回写），再查 Redis 键 INVOICE_PRODUCT_TREE：命中直接返回，未命中则远程请求 /cube-ar/arGoods/spbmTree 拉取并写回 Redis（永久）；诺诺实现仅读同一 Redis 键。结果经 ResponseUtil.ok 返回，无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入后执行） | 调用 invoiceHandlerContext.getHandler(shId)，执行 eleInvoiceMapper.selectByExampleLimitOne(example) 读取 xhy_ele_invoice_info（openOn=1、deleted=0） | xhy_ele_invoice_info | 无配置时抛 ValidateException，返回 HTTP 200、业务码 447“请先开通自动开票功能！” | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L57`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/context/EleInvoiceHandlerContext.java#L43-L49` |
| 2 | 无条件（分派到票税通处理器后执行） | getEffectiveToken 读取并校验 xhy_ele_invoice_info：openOn 为空或 0 抛 447，tenantId/eiUsername/eiPassword/taxNo 任一为空抛 447；token 未过期直接复用 | xhy_ele_invoice_info | 返回有效配置；校验失败返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L302-L313`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L84-L90` |
| 3 | 仅在 L106 if (expireIn == null \|\| !expireIn.equals(eleInvoice.getExpireIn())) 成立时触发 | token 过期时用 redisUtil.getLock(INVOICE_TOKEN_REFRESH_LOCK + shId) 取 Redisson 锁并重读配置，调用 PstEleInvoiceUtil.getTokenInfo 刷新后执行 eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice) 回写 xhy_ele_invoice_info | xhy_ele_invoice_info, INVOICE_TOKEN_REFRESH_LOCK:{shId} | 新 token 与有效期写回数据库；刷新/加锁异常仅记录日志不阻断 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L92-L114`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L60-L63` |
| 4 | 无条件（token 校验完成后执行） | 调用 redisUtil.hasKey 与 redisUtil.get(Constants.INVOICE_PRODUCT_TREE) 查询 Redis 商品编码树缓存 | Redis 缓存键 INVOICE_PRODUCT_TREE | 命中则直接返回缓存对象；未命中继续远程拉取 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L170-L179`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82` |
| 5 | 无条件（Redis 缓存未命中时执行） | 调用 PstEleInvoiceUtil.getProductCodeTree 远程请求票税通 /cube-ar/arGoods/spbmTree，把响应 data 解析为 List<ItemNoTree> | 票税通 /cube-ar/arGoods/spbmTree | 返回商品编码树列表；data 为 null 时的解析行为未静态确认 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L549-L561` |
| 6 | 无条件（远程拉取成功后执行） | 调用 redisUtil.set(Constants.INVOICE_PRODUCT_TREE, productCodeTree, -1) 把商品编码树写入 Redis | Redis 缓存键 INVOICE_PRODUCT_TREE | time=-1 走普通 set 永久保存，返回码树对象 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L176-L178`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198` |
| 7 | 无条件（分派到诺诺处理器时执行） | 诺诺实现 getProductCodeTree 直接返回 redisUtil.get(Constants.INVOICE_PRODUCT_TREE)，不请求第三方 | Redis 缓存键 INVOICE_PRODUCT_TREE | 返回缓存对象，可能为 null | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/NuoNuoEleInvoiceHandler.java#L69-L72`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L140-L146` |
| 8 | 无条件（前置校验通过后执行） | 返回 ResponseUtil.ok(productCodeTree) | HTTP 响应 | 返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminEleInvoiceController.java#L124-L129`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_ele_invoice_info`：token 刷新且 expireIn 变化时调用 eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice) 回写 xhy_ele_invoice_info 的 accessToken/refreshToken/expireIn（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L62`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L106-L108`）
- **redis** `INVOICE_TOKEN_REFRESH_LOCK:{shId}`：redisUtil.getLock(INVOICE_TOKEN_REFRESH_LOCK + shId) 获取 Redisson 锁，tryLock 5 秒后 finally 释放，保证 token 刷新单飞（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L92-L114`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L650-L651`）
- **cache** `INVOICE_PRODUCT_TREE`：redisUtil.hasKey/get/set 读写商品编码树缓存，命中直接返回，未命中远程拉取后 set(key, value, -1) 永久写入（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L173-L177`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`）
- **other** `票税通 /cube-ar/arGoods/spbmTree`：PstEleInvoiceUtil.getProductCodeTree 发起第三方 HTTP GET（非 Feign）拉取商品编码树（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L549-L561`）

### 5.3 边界条件与异常分支

- xhy_ele_invoice_info 无 openOn=1、deleted=0 记录 → 返回 HTTP 200、业务码 447“请先开通自动开票功能！”（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/context/EleInvoiceHandlerContext.java#L44-L47`）
- 配置 openOn 为空或 0 → 返回 HTTP 200、业务码 447“抱歉，您还没有开启自动开票功能，请联系协会易进行开通”（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L304-L307`）
- tenantId/eiUsername/eiPassword/taxNo 任一为空 → 返回 HTTP 200、业务码 447“请先完善自动开票信息！”（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L308-L311`）
- token 刷新失败且响应非空 → 返回 HTTP 200、业务码 447（错误信息取响应 error_description）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L153-L159`）
- 票税通登录请求网络异常 → 抛出 BizException（HTTP 200，通用业务错误码，具体码未在 digest 给出）（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L847-L852`）
- @RequestShId 上下文注入缺失 → 返回 HTTP 200、业务码 426（上下文注入缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- 票税通 /cube-ar/arGoods/spbmTree 返回 data 为 null 时 PstEleInvoiceUtil.getProductCodeTree 直接 toList 的行为未静态确认。
- INVOICE_PRODUCT_TREE 为全局缓存键，多租户/多 thirdType 共用同一缓存的影响未静态确认。
- PstEleInvoiceUtil.get(...)（HTTP 底层，已按预算截断）的超时与异常映射未完全展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_ele_invoice_info` | 无条件 | `eleInvoiceMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L57` |
| `write` (DML) | `xhy_ele_invoice_info` | L106 if (expireIn == null \|\| !expireIn.equals(eleInvoice.getExpireIn())) | `eleInvoiceMapper.updateByPrimaryKeySelective(eleInvoice)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L62` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L45 if (eleInvoiceInfo == null) | `new ValidateException("请先开通自动开票功能！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/context/EleInvoiceHandlerContext.java#L46` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L305 if (eleInvoice == null \|\| eleInvoice.getOpenOn() == null \|\| eleInvoice.getOpenOn() == 0) | `new ValidateException("抱歉，您还没有开启自动开票功能，请联系协会易进行开通")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L306` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L308 if (StringUtils.isBlank(eleInvoice.getTenantId()) \|\| StringUtils.isBlank(eleInvoice.getEiUsername()) \|\| ...) | `new ValidateException("请先完善自动开票信息！")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L310` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L155 if (response != null) | `new ValidateException(responseJson.getStr("error_description"))` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L158` |
| `com.shy.common.exception.BizException` | `-` | - | `networkException("登录票税通",e)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L851` |
| `com.shy.common.exception.BizException` | `-` | L657 if (formData == null) | `networkException(action,e)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L817` |
| `com.shy.common.exception.BizException` | `-` | L739 if (response == null) | `new BizException("票税通接口返回为空:" + maskSensitive(url))` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L741` |
| `com.shy.common.exception.BizException` | `-` | L747 else !(contentType != null && (contentType.contains("png") \|\| contentType.contains("jpg"))) | `new BizException("解析票税通返回响应异常")` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L758` |
| `com.shy.db.eleInvoice.exception.EleInvoiceApiException` | `-` | L768 if (response.getStatus() != HttpStatus.HTTP_OK \|\| !codeOk \|\| !successFlag) | `new EleInvoiceApiException(buildTip("票税通接口调用失败，请稍后重试或联系客服",msg),method + " " + maskSensitive(url),status,msg)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L774` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/NuoNuoEleInvoiceHandler.java#L71`); `hasKey` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L173`); `get` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L174`); `set` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L177`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getLock` (`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L92`); `hasKey` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L76`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L80`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/32 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminEleInvoiceController#getProductCodeTree(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminEleInvoiceController.java#L124-L129`
- `[L1 component]` `com.shy.db.eleInvoice.handler.impl.NuoNuoEleInvoiceHandler#getProductCodeTree(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/NuoNuoEleInvoiceHandler.java#L69-L72`
- `[L1 component]` `com.shy.db.eleInvoice.handler.impl.PstEleInvoiceHandler#getProductCodeTree(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L170-L179`
- `[L1 component]` `com.shy.db.eleInvoice.context.EleInvoiceHandlerContext#getHandler(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/context/EleInvoiceHandlerContext.java#L43-L49`
- `[L2 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L2 component]` `com.shy.db.eleInvoice.handler.impl.PstEleInvoiceHandler#getEffectiveToken(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L84-L118`
- `[L2 other]` `com.shy.common.util.RedisUtil#hasKey(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L68-L82`
- `[L2 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#getProductCodeTree(com.shy.db.entity.XhyEleInvoiceInfo)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L549-L561`
- `[L2 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`
- `[L2 service]` `com.shy.db.service.impl.EleInvoiceServiceImpl#getByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L51-L58`
- `[L3 component]` `com.shy.db.eleInvoice.handler.impl.PstEleInvoiceHandler#getInvoiceData(java.lang.Integer)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/handler/impl/PstEleInvoiceHandler.java#L302-L313`
- `[L3 other]` `com.shy.common.util.RedisUtil#getLock(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L645-L652`
- `[L3 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#getTokenInfo(com.shy.db.entity.XhyEleInvoiceInfo)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L128-L161`
- `[L3 service]` `com.shy.db.service.impl.EleInvoiceServiceImpl#updateById(com.shy.db.entity.XhyEleInvoiceInfo)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/EleInvoiceServiceImpl.java#L60-L63`（条件：`L106 if (expireIn == null || !expireIn.equals(eleInvoice.getExpireIn()))`）
- `[L3 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#get(com.shy.db.entity.XhyEleInvoiceInfo,java.lang.String,java.util.Map)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L638-L643`
- `[L3 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L186 else !(time > 0)`）
- `[L4 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#getRefreshTokenUrl(java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L121-L126`
- `[L4 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#sendRequest(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L833-L854`
- `[L4 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#saveToken(cn.hutool.http.HttpResponse,com.shy.db.entity.XhyEleInvoiceInfo)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L163-L172`（条件：`L139 if (response != null && response.getStatus() == HttpStatus.HTTP_OK)`）
- `[L4 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#getTokenUrl(com.shy.db.entity.XhyEleInvoiceInfo)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L112-L119`
- `[L4 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#get(com.shy.db.entity.XhyEleInvoiceInfo,java.lang.String,java.util.Map,int)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L645-L665`
- `[L5 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#logRequest(java.lang.String,java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L623-L626`
- `[L5 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#logResponse(java.lang.String,java.lang.String,cn.hutool.http.HttpResponse)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L628-L636`
- `[L5 other]` `com.shy.db.eleInvoice.util.PstEleInvoiceUtil#maskSensitive(java.lang.String)` → `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/eleInvoice/util/PstEleInvoiceUtil.java#L604-L613`
