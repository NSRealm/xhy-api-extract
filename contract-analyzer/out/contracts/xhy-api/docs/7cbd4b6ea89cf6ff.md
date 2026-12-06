# `POST /admin/product/onTop` — 产品置顶

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `7cbd4b6ea89cf6ff` |
| 声明路径模板 | `/admin/product/onTop` |
| 解析后路径 | `/admin/product/onTop` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminProductController#onTop(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java#L75-L80` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：3） |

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
| `queryOrForm` | `id` | `java.lang.Long` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端产品置顶切换接口：POST /admin/product/onTop 需管理端 Bearer 令牌与管理端主体校验（开发环境内网直连免登并按 shId 注入租户），由 @RequestParam 必填 id 与 @RequestShId 注入的 shId 定位产品。服务层按 shId 是否为空选择 productMapper.selectByPrimaryKey(id) 或按 id+sh_id 的 requireProduct 校验归属，校验通过后翻转 on_top 标记并通过 updateByPrimaryKeySelective 更新 xhy_product。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入接口后执行） | 管理端鉴权过滤器校验 Bearer 令牌与 admin 主体；AdminProductController.onTop 通过 @RequestShId 注入 shId、@RequestParam Long id 绑定必填产品 ID。 | shId, id | 参数与上下文就绪；缺参返回 443、类型错误 445、上下文缺失 426。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java#L75-L80`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92` |
| 2 | 无条件（参数绑定完成后执行） | shId 为空时执行 productMapper.selectByPrimaryKey(id)，否则 requireProduct 执行 productMapper.selectByPrimaryKeyWithTenant(id,shId) 读取 xhy_product。 | xhy_product | 读不到、已软删或不属于当前协会时抛 ValidateException("产品不存在！")。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L418-L421`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L429-L433` |
| 3 | 无条件（产品读取校验通过后执行） | 在内存对象上翻转置顶标记：product.setOnTop(!Boolean.TRUE.equals(product.getOnTop()))，切换 on_top 状态。 | xhy_product.on_top | 产品置顶状态被翻转，尚未落库。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L422` |
| 4 | 无条件（置顶标记翻转后执行） | 调用 productMapper.updateByPrimaryKeySelective(product) 按主键选择性更新 xhy_product 的 on_top 字段。 | xhy_product | 置顶状态写入数据库，接口随后返回成功。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L423` |
| 5 | 无条件（写库完成后执行） | 控制器 return ResponseUtil.ok() 返回统一成功响应。 | 响应体 | 返回 HTTP 200、业务码 0 的 JSON。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java#L79`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_product`：productMapper.updateByPrimaryKeySelective(product) 选择性更新 xhy_product，写入翻转后的 on_top 及非空字段。（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L423`）

### 5.3 边界条件与异常分支

- 缺少必填 id 请求参数 → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 全局映射）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- id 参数类型转换失败（非数字） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 全局映射）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- @RequestShId 上下文注入缺失（无登录租户） → 返回 HTTP 200、业务码 426。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- 按 id（或 id+sh_id）查不到产品、产品已软删或不属于当前协会 → 返回 HTTP 200、业务码 447，业务信息“产品不存在！”。（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L420`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L432`）

### 5.4 静态不可判定 / 待核实项

- shId 为空的分支保留会员端旧行为，按主键读取而不校验租户归属，实际调用来源无法静态确定。
- 控制器未使用 @Validated，仅依赖 @RequestParam 必填，产品其它字段的合法性未在此接口校验。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_product` | 无条件 | `productMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L418` |
| `write` (DML) | `xhy_product` | 无条件 | `productMapper.updateByPrimaryKeySelective(product)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L423` |
| `read` (SELECT) | `xhy_product` | 无条件 | `productMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L430` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L419 if (product == null \|\| Boolean.TRUE.equals(product.getDeleted())) | `new ValidateException("产品不存在！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L420` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L431 if (product == null \|\| Boolean.TRUE.equals(product.getDeleted())) | `new ValidateException("产品不存在！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L432` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminProductController#onTop(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminProductController.java#L75-L80`
- `[L1 service]` `com.shy.db.service.impl.ProductServiceImpl#onTop(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L416-L424`
- `[L2 service]` `com.shy.db.service.impl.ProductServiceImpl#requireProduct(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ProductServiceImpl.java#L426-L435`
