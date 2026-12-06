# `GET /resource/cos/downloadToCos` — downloadToCos

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-resource-service` (`xhy-resource`, 端口 `8095`) |
| 路由 ID | `7fe5c20aae8c5c6b` |
| 声明路径模板 | `/resource/cos/downloadToCos` |
| 解析后路径 | `/resource/cos/downloadToCos` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.resource.controller.CosController#downloadToCos(java.lang.String,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L372-L378` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `path` | `java.lang.String` | 否 | - |  |
| `query` | `picUrl` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `456` | `application/json` | `json` |  |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 456
    },
    "errmsg": {
      "const": "接口已下线"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：已下线的远程图片转存 COS 接口（SSRF 防护整改）：跳过安全链认证，不读取 path/picUrl 执行拉取或上传，仅记录含客户端 IP 的告警日志并固定返回业务码 456（"接口已下线"）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求命中 /resource/cos/downloadToCos（在安全链白名单 /resource/cos/** 内跳过认证） | 接收 GET 请求及可选 query 参数 path、picUrl，调用 IpUtil.getClientIp()（通过 RequestContextUtil.getRequest() 读取 X-Real-IP 或 remoteAddr）并输出 warn 日志 | HttpServletRequest, CosController#log | 记录下线接口告警日志及客户端 IP | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L372-L376`, `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L34`, `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27` |
| 2 | 记录告警日志后无条件执行 | 直接调用 ResponseUtil.fail(456, "接口已下线") 返回失败响应 | ResponseUtil | 返回 HTTP 200 JSON，业务码 456，提示 "接口已下线" | `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L377-L378` |

### 5.2 副作用汇总

- **log** `CosController#log`：使用 SLF4J 输出 warn 级别告警日志，包含通过 IpUtil.getClientIp() 获取的客户端 IP（优先 X-Real-IP，回退 remoteAddr）（`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L376`, `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L27-L33`）

### 5.3 边界条件与异常分支

- 接口已下线（防止 SSRF 风险） → 忽略参数 path 与 picUrl，不发起外部 HTTP 拉取，仅记录告警日志并固定返回业务码 456（"接口已下线"）（`xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L373-L377`）
- RequestContextHolder.getRequestAttributes() 为 null → RequestContextUtil.getRequest() 返回 null，IpUtil.getClientIp() 返回 null，告警日志中 ip 输出为 null（`xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L22-L26`, `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L23-L26`）

### 5.4 静态不可判定 / 待核实项

- ResponseUtil.fail 的内部实现与 auth.ignore-path 过滤器源码未在切片中展开。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.resource.controller.CosController#downloadToCos(java.lang.String,java.lang.String)` → `xhy-resource-service/src/main/java/com/shy/resource/controller/CosController.java#L372-L378`
- `[L1 other]` `com.shy.common.util.IpUtil#getClientIp()` → `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L18-L34`
- `[L2 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`
