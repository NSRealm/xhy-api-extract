# `POST /resource/cos/snapshot` — snapshot

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-resource-service` (`xhy-resource`, 端口 `8095`) |
| 路由 ID | `8dcebd724e71bea1` |
| 声明路径模板 | `/resource/cos/snapshot` |
| 解析后路径 | `/resource/cos/snapshot` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.resource.controller.CosController#snapshot(java.lang.String,java.lang.Float,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L317-L347` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `videoUrl` | `java.lang.String` | 否 | - |  |
| `queryOrForm` | `seconds` | `java.lang.Float` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `558` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 456
    },
    "errmsg": {
      "const": "操作过于频繁，请稍后再试"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：视频截图接口（POST /resource/cos/snapshot，白名单放行但注入当前用户 ID）：先基于 Redis 对 userId 进行每分钟 10 次频控，再对 videoUrl 做 UTF-8 解码与可信域名白名单校验（防 SSRF），随后调用腾讯云 COS 截图接口生成 .jpg 截图并返回拼接后的 CDN 访问地址。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | POST /resource/cos/snapshot 请求到达（匹配白名单 /resource/cos/**，由 @RequestUser 注入 userId）进入 try 块 | 构造限流键 "snapshot_rate:" + userId 并调用 redisUtil.incr(rateKey, 1) 自增计数（底层通过 redisTemplate.opsForValue().increment 执行并在 finally 解绑连接） | RedisUtil.incr, snapshot_rate:{userId} | 获得当前用户 60 秒窗口内的请求次数 count | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L317-L322`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L207-L212` |
| 2 | count != null 且 count == 1 或 count > 10 | 当 count == 1 时调用 redisUtil.expire(rateKey, 60) 设置 60 秒过期时间；当 count > 10 时直接终止并返回 ResponseUtil.fail(456, "操作过于频繁，请稍后再试") | RedisUtil.expire, ResponseUtil.fail | 首次请求设置限流 TTL；超过每分钟 10 次时返回 HTTP 200、业务码 456 | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L323-L327`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L40-L50` |
| 3 | 频控校验通过 | 对 videoUrl 执行 UTF-8 URL 解码，并调用 isTrustedVideoUrl(videoUrl) 校验域名是否属于 cos.shanghuiyidisk.com 或 .xiehuiyi.com、.shanghuiyi.com、.shanghuiyidisk.com、.qcloud.com、.myqcloud.com 白名单 | URLDecoder.decode, CosController.isTrustedVideoUrl | 若不合法则记录 warn 日志并返回 HTTP 200、业务码 456（“非法的视频地址”）；合法则进入后续处理 | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L329-L334`, `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L352-L370` |
| 4 | videoUrl 域名校验通过 | 若 videoUrl 包含 "/shy/" 则截断为 "shy/" + videoUrl.split("/shy/")[1]，取最后一个 "/" 之前的前缀拼接 UUIDGen.getUUID() + ".jpg" 生成目标对象键 snapshotKey | UUIDGen.getUUID | 确定源视频 COS 对象键与输出截图 COS 对象键 snapshotKey | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L335-L339`, `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18` |
| 5 | 已生成 snapshotKey | 调用 cosClientUtils.snapshot(videoUrl, snapshotKey, seconds) 组装 SnapshotRequest 并调用 client.generateSnapshot(request) | COSClientUtils.snapshot, COSClient.generateSnapshot | 向腾讯云 COS 发起视频截图请求，未抛异常时固定返回 true | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L341`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L179-L190` |
| 6 | COS 截图完成或发生未捕获异常 | 依据返回值调用 ResponseUtil.ok(cosConfig.getCdnAddress() + snapshotKey) 或 ResponseUtil.fail(-1, "视频截图失败！")；若 try 块内发生任意 Exception，在 catch 块记录 error 日志并调用 ResponseUtil.fail(558, "网络有点忙") | ResponseUtil.ok, ResponseUtil.fail | 正常返回 HTTP 200、业务码 0 及拼接后的 CDN 截图地址（若返回 false 则对应业务码 -1）；异常时返回业务码 558 | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L342-L346` |

### 5.2 副作用汇总

- **redis** `snapshot_rate:{userId}`：对 Redis 键 snapshot_rate:{userId} 执行增量计数 incr(rateKey, 1)，且在首次计数 count == 1 时设置 60 秒过期时间。（`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L321-L324`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L207-L212`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L40-L50`）
- **object_storage** `腾讯云 COS 存储桶 (config.getCosBucket())`：调用 COSClient.generateSnapshot(SnapshotRequest) 在配置桶 config.getCosBucket() 中根据源视频对象键 videoUrl 及时间点 seconds 生成 .jpg 截图文件，输出至目标对象键 prefix + UUID + ".jpg"。（`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L339-L341`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L179-L190`）

### 5.3 边界条件与异常分支

- 同一 userId 在 60 秒窗口内累计请求次数 count > 10 → 触发频控限制，直接返回业务码 456“操作过于频繁，请稍后再试”。（`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L325-L327`）
- URLDecoder.decode 后的 videoUrl 为空白串、URI 解析异常、host 为 null，或 host 不在可信域名白名单内 → 记录 warn 日志，返回业务码 456“非法的视频地址”。（`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L331-L334`, `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L352-L370`）
- 执行过程中抛出任意 Exception（例如 videoUrl 或 seconds 为 null 引发空指针、URL 解码失败、split("/shy/")[1] 数组越界、videoUrl 不含 "/" 或 COSClient.generateSnapshot 抛出异常） → 被外层 catch (Exception e) 捕获，记录 error 日志，返回业务码 558“网络有点忙”。（`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L329-L346`, `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L187-L188`）
- 请求参数类型转换/校验失败，或 @RequestUser 上下文注入缺失抛出 NoAuthorityException → 依据静态响应契约，参数校验/类型绑定失败由全局异常处理器返回业务码 445，上下文注入缺失返回业务码 426。（`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L318`）

### 5.4 静态不可判定 / 待核实项

- cosConfig.getCdnAddress()、config.getCosBucket() 与 config.getCosRegion() 的配置值来源于外部配置，静态切片无法确定具体值。
- COSClientUtils.snapshot 在未抛异常时固定返回 true，ResponseUtil.fail(-1, "视频截图失败！") 分支在当前实现下不可达；COSClient.generateSnapshot 的远程网络行为及可能抛出的 SDK 异常类型未在切片中展开。
- @RequestUser 参数解析及全局异常处理器（GlobeExceptionHandler 对业务码 445/426 的映射）源码未包含在当前切片中，仅来自静态契约事实。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。
- **事件 / Redis / MQ 交互**：`incr` (`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L322`); `expire` (`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L324`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `expire` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L43`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L49`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L49`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.resource.controller.CosController#snapshot(java.lang.String,java.lang.Float,java.lang.Long)` → `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L317-L347`
- `[L1 other]` `com.shy.common.util.RedisUtil#incr(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L200-L213`
- `[L1 other]` `com.shy.common.util.RedisUtil#expire(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L33-L51`（条件：`L323 if (count != null && count == 1)`）
- `[L1 controller]` `com.shy.resource.controller.CosController#isTrustedVideoUrl(java.lang.String)` → `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L349-L370`
- `[L1 other]` `com.shy.common.util.UUIDGen#getUUID()` → `xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18`
- `[L1 component]` `com.shy.common.util.COSClientUtils#snapshot(java.lang.String,java.lang.String,java.lang.Float)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L176-L190`
- `[L2 component]` `com.shy.common.util.COSClientUtils#getCosClient()` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L142-L144`
