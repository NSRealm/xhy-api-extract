# `POST /open/ai/declare/bindingExpertCommonForm` — 绑定专家评审表单（指定项目申报的指定评审节点）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-open-api` (`xhy-open-api`, 端口 `8092`) |
| 路由 ID | `8cb59ebadf1a050d` |
| 声明路径模板 | `/open/ai/declare/bindingExpertCommonForm` |
| 解析后路径 | `/open/ai/declare/bindingExpertCommonForm` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.open.ai.admin.AiProjectDeclareController#bindingForm(java.lang.String,java.lang.String,java.lang.String,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProjectDeclareController.java#L40-L45` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `queryOrForm` | `appKey` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `decTitle` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `nodeName` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `formId` | `java.lang.Long` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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
      "type": [
        "string",
        "null"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：免登录开放接口（/open/** 白名单），接收 appKey、decTitle、nodeName、formId，先查询 `xhy_admin` 校验 appKey 获取商会 ID（shId），校验通过后直接通过 Feign 客户端 com.shy.common.client.DeclareClient 调用 xhy-declare 服务的 POST /admin/declaration/server/bindingExpertCommonForm 完成指定评审节点的专家评审表单绑定并包装返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求通过 /open/** 白名单、全局 IP+URI 频控、请求体缓存与 JSON 参数合并过滤器，且必填参数 appKey、decTitle、nodeName、formId 绑定成功 | 通过请求参数 appKey 查询未删除的管理员记录（`xhy_admin`，deleted=0） | `xhy_admin` | 若 admin == null 或 admin.getShId() == 0，抛出 BizException("无效凭证！")；否则获取包含 shId 的 XhyAdmin 主体 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProjectDeclareController.java#L42-L43`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L340-L347` |
| 2 | adminService.getByAppKey(appKey) 校验通过（未抛出异常）后无条件执行 | 调用 com.shy.common.client.DeclareClient#bindingExpertCommonForm(admin.getShId(), decTitle, nodeName, formId)，向 xhy-declare 服务发起 POST /admin/declaration/server/bindingExpertCommonForm 远程调用 | com.shy.common.client.DeclareClient (/admin/declaration/server/bindingExpertCommonForm) | 将管理员所属商会 ID（admin.getShId()）、申报标题 decTitle、评审节点名称 nodeName 与表单 ID formId 透传给 xhy-declare 服务并获得返回结果 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProjectDeclareController.java#L44` |
| 3 | Feign 调用正常返回后 | 使用 ResponseUtil.ok 包装远程调用返回值并响应 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 的 JSON 响应 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProjectDeclareController.java#L44` |

### 5.2 副作用汇总

- **feign** `com.shy.common.client.DeclareClient -> POST /admin/declaration/server/bindingExpertCommonForm (xhy-declare)`：在 adminService.getByAppKey(appKey) 校验通过（未抛出 BizException）后无条件触发：调用 com.shy.common.client.DeclareClient#bindingExpertCommonForm(admin.getShId(), decTitle, nodeName, formId)，向 xhy-declare 服务发起 POST /admin/declaration/server/bindingExpertCommonForm 请求执行指定评审节点的专家评审表单绑定（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProjectDeclareController.java#L43-L44`）
- **db_read** ``xhy_admin``：本服务内仅只读查询 `xhy_admin`，无本地数据库写操作（tablesWritten 为空）（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L344`）

### 5.3 边界条件与异常分支

- 缺少必填参数 appKey、decTitle、nodeName 或 formId → 参数绑定失败，由 GlobeExceptionHandler 返回 HTTP 200、业务码 443（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProjectDeclareController.java#L42`）
- 参数类型转换或校验失败（例如 formId 无法转为 Long，或空白串经非 String 参数解析器转为 null） → 参数绑定/类型转换失败，由 GlobeExceptionHandler 返回 HTTP 200、业务码 445（若为 null 触发校验异常）（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProjectDeclareController.java#L42`）
- 根据 appKey 查询 `xhy_admin`（deleted=0）返回 null 或 admin.getShId() == 0 → 抛出 BizException("无效凭证！")（HTTP 200），终止流程且不发起下游 Feign 调用（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L345-L347`）

### 5.4 静态不可判定 / 待核实项

- 提供方 xhy-declare（ServerController#bindingExpertCommonForm）内部对数据库表的读写、节点/表单匹配逻辑及业务异常未在当前接口切片中展开，无法静态确认下游实际落库行为。
- BizException("无效凭证！") 对应的具体业务码在 staticFacts 中为 null，且 DeclareClient 调用异常/超时的处理机制未在切片中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L344` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `POST /admin/declaration/server/bindingExpertCommonForm` | `MATCHED` | 无条件 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProjectDeclareController.java#L44` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L345 if (admin == null \|\| admin.getShId() == 0) | `new BizException("无效凭证！")` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L346` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.open.ai.admin.AiProjectDeclareController#bindingForm(java.lang.String,java.lang.String,java.lang.String,java.lang.Long)` → `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProjectDeclareController.java#L40-L45`
- `[L1 service]` `com.shy.db.service.impl.AdminServiceImpl#getByAppKey(java.lang.String)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L339-L349`
