# `GET /admin/chamber/createNewWxacode` — createNewWxAcode

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bae9e05c77af16dc` |
| 声明路径模板 | `/admin/chamber/createNewWxacode` |
| 解析后路径 | `/admin/chamber/createNewWxacode` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminChamberController#createNewWxAcode(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L139-L147` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：14） |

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
| `tokenShId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": -1
    },
    "errmsg": {
      "const": "获取失败"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端为指定协会重新生成首页与报名页两张微信小程序码（GET /admin/chamber/createNewWxacode）。需管理端 Bearer 令牌、admin 主体与请求签名，@RequestShId 注入 shId；服务层查 zp_chamber 取 appid/secret，调用微信 getwxacodeunlimit 生成图片并上传 COS，随后 updateByPrimaryKeySelective 写回 zp_chamber 的 wxacode/applyCode，并清理 PC 导航 Redis 缓存；生成结果为空时返回业务码 -1。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端 Bearer 令牌、admin 主体类型与请求签名校验通过后，以 @RequestShId 注入当前租户 shId，调用 chamberService.createNewWxacode(tokenShId) | AdminChamberController#createNewWxAcode, @RequestShId tokenShId | 进入服务层生成小程序码 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L139-L141`, `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25` |
| 2 | 无条件（前置校验通过后执行） | 调用 chamberMapper.selectByPrimaryKey(id) 读取 zp_chamber 取协会 appid/secret；chamber 为 null 时直接返回 null | zp_chamber | 得到含 appid、secret 的 TkChamber 记录，或直接返回 null | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L175`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L176-L178` |
| 3 | 仅在 chamber != null（L176 if (chamber == null) 不成立）时触发 | 调用 wxQrCodeUtil.getWxaCodeUnLimit 两次生成小程序码：pages/start/start 得 result、package-member/pages/preface/preface 得 applyCode，内部取微信 access_token 并上传 COS | 微信 getwxacodeunlimit, COS 对象存储 | 得到两个图片地址字符串，生成失败时为「」 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L181`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L185-L186` |
| 4 | 无条件（前置校验通过后执行） | chamber.setWxacode(result)、chamber.setApplyCode(applyCode) 后，调用 chamberMapper.updateByPrimaryKeySelective(chamber) 更新 zp_chamber | zp_chamber | 协会记录的 wxacode 与 applyCode 被覆盖为新地址 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L188-L190` |
| 5 | 无条件（前置校验通过后执行） | 调用 redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + id + 「:」) 按前缀扫描并批量删除该协会 PC 导航缓存 | Redis Constants.PC_WEB_NAVIGATION 前缀 | 匹配前缀的 PC 导航缓存键被删除（无匹配键时仅扫描） | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L192`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L109-L130` |
| 6 | 仅在返回的 wxacode 为空（StringUtils.isEmpty(wxacode)）时触发 | ResponseUtil.fail(-1, 「获取失败」) 返回失败 | ResponseUtil.fail | HTTP 200、业务码 -1，提示获取失败 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L142-L144` |
| 7 | 仅在 wxacode 非空时触发 | ResponseUtil.ok(wxacode) 返回首页小程序码地址 | ResponseUtil.ok | HTTP 200、业务码 0，data 为小程序码地址 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L146` |

### 5.2 副作用汇总

- **db_write** `zp_chamber`：chamberMapper.updateByPrimaryKeySelective(chamber) 把新生成的 wxacode、applyCode 更新到 zp_chamber（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L190`）
- **redis** `Constants.PC_WEB_NAVIGATION + id + 「:」 前缀`：redisUtil.batchDel 扫描匹配前缀的键并批量删除 PC 导航缓存（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L192`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112-L126`）
- **redis** `Constants.MINA_TOKEN + appId`：getAccessToken 先 get 复用缓存，微信接口取到 token 后 set 缓存 7000 秒（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）
- **file** `COS 对象存储`：cosClientUtils.uploadFile 把微信返回的小程序码字节上传 COS，返回 CDN 地址（两次）（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L288`）
- **other** `微信 OpenAPI：stable_token / getwxacodeunlimit`：restTemplate.postForEntity 出站调用获取 access_token 与小程序码图片（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L65`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L182`）

### 5.3 边界条件与异常分支

- 协会不存在（chamberMapper.selectByPrimaryKey 返回 null） → 服务返回 null，控制器返回 HTTP 200、业务码 -1「获取失败」，不写库（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L175-L178`, `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L142-L144`）
- 微信 access_token 获取失败（appid 为空、响应体为空或 token 为空） → getAccessToken 返回空串，getWxaCodeUnLimit 返回「」，最终走业务码 -1 分支（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L48-L50`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L210-L212`）
- 上下文注入缺失（@RequestShId 解析抛 NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 未携带有效管理端 Bearer 令牌、主体非 admin 或请求签名校验失败 → 由安全链与签名拦截器拒绝，不进入控制器（`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`）

### 5.4 静态不可判定 / 待核实项

- 微信 OpenAPI 与 COS 上传抛异常时的终态错误码在 digest 的 responses 中无对应分支，无法静态确认。
- RedisUtil.batchDel 依赖运行期 Redis 键分布，实际删除的键集合无法静态确定。
- updateByPrimaryKeySelective 只更新非空字段，chamber 其它字段是否被连带更新未在切片中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L175` |
| `write` (DML) | `zp_chamber` | 无条件 | `chamberMapper.updateByPrimaryKeySelective(chamber)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L190` |

- **事件 / Redis / MQ 交互**：`batchDel` (`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L192`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminChamberController#createNewWxAcode(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberController.java#L139-L147`
- `[L1 service]` `com.shy.db.service.impl.ChamberServiceImpl#createNewWxacode(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L173-L195`
- `[L2 component]` `com.shy.common.util.WxQrCodeUtil#getWxaCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L202-L216`
- `[L2 other]` `com.shy.common.util.RedisUtil#batchDel(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130`
- `[L3 component]` `com.shy.common.util.WxQrCodeUtil#getAccessToken(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L81`
- `[L3 component]` `com.shy.common.util.WxQrCodeUtil#getQrCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L142-L183`
- `[L3 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`
- `[L4 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L4 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`
- `[L4 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L4 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L5 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L186 else !(time > 0)`）
- `[L5 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
- `[L5 component]` `com.shy.common.util.COSClientUtils#genKey(java.lang.String,int)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333`
