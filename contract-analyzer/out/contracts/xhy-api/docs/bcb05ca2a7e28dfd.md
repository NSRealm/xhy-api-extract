# `GET /admin/cert/getCertQrCode` — getCertQrCode

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bcb05ca2a7e28dfd` |
| 声明路径模板 | `/admin/cert/getCertQrCode` |
| 解析后路径 | `/admin/cert/getCertQrCode` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminCertController#getCertQrCode(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L295-L302` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：19） |

> Javadoc: 预生成证书小程序码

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_chamber` | 无条件 | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminCertController#getCertQrCode(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L295-L302`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#getQrCode(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L458-L461`
- `[L2 service]` `com.shy.db.service.impl.MemberCertServiceImpl#createQrCode(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L2019-L2028`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.shy.db.chamber.spi.ChamberReadSpiImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35`
- `[L3 service]` `com.shy.db.service.impl.MemberCertServiceImpl#genQrCode(com.shy.common.bo.ChamberBo,long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1300-L1304`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 component]` `com.shy.common.util.WxQrCodeUtil#getWxaCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L202-L216`
- `[L5 component]` `com.shy.common.util.WxQrCodeUtil#getAccessToken(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L81`
- `[L5 component]` `com.shy.common.util.WxQrCodeUtil#getQrCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,boolean)` → `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L142-L183`
- `[L5 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121`
- `[L6 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`
- `[L6 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198`
- `[L6 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L6 component]` `com.shy.common.util.COSClientUtils#uploadFile(byte[],java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296`
- `[L7 other]` `com.shy.common.util.RedisUtil#set(java.lang.String,java.lang.Object)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L156-L174`（条件：`L186 else !(time > 0)`）
- `[L7 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
- `[L7 component]` `com.shy.common.util.COSClientUtils#genKey(java.lang.String,int)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L330-L333`
