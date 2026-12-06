# `POST /minaAdmin/chamberResource/closeDemand` — 关闭求助

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `40a49b02bcdbbbb2` |
| 声明路径模板 | `/minaAdmin/chamberResource/closeDemand` |
| 解析后路径 | `/minaAdmin/chamberResource/closeDemand` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaChamberResourceController#closeDemand(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaChamberResourceController.java#L77-L82` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `queryOrForm` | `id` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端关闭求助接口，POST /minaAdmin/chamberResource/closeDemand 校验求助归属后把 zp_chamber_resource_demand 置为已关闭。要求管理端登录态（Bearer 令牌、/minaAdmin 主体类型校验，开发环境内网免登）并受全局 IP+URI 频控、请求体缓存与签名校验。流程先按 id 查询 zp_chamber_resource_demand，校验记录存在且 shId 与请求一致（否则抛 ValidateException），再将 closed=true、updateTime 更新回该表；无 Feign 调用、无显式事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @RequestParam Integer id、Integer shId，完成必填与类型绑定后调用 chamberResourceService.closeDemand(id, shId) | MinaChamberResourceController#closeDemand | 参数缺失或类型错误进入 443/445 错误分支，否则进入业务逻辑 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaChamberResourceController.java#L77-L82` |
| 2 | 无条件（前置校验通过后执行） | 调用 demandMapper.selectByPrimaryKey(id) 查询 zp_chamber_resource_demand，得到待关闭的求助记录 | zp_chamber_resource_demand, ZpChamberResourceDemand | 返回求助实体，可能为 null | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberResourceServiceImpl.java#L103` |
| 3 | 仅在 L104 if (demand == null \|\| !demand.getShId().equals(shId)) 成立时触发 | 抛出 new ValidateException("这不是您发布的求助，无法关闭！")，终止关闭流程 | ChamberResourceServiceImpl#closeDemand | 返回 HTTP 200、业务码 447，不执行更新 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberResourceServiceImpl.java#L104-L105` |
| 4 | 无条件（前置校验通过后执行） | 执行 demand.setClosed(true) 与 demand.setUpdateTime(new Date())，随后调用 demandMapper.updateByPrimaryKeySelective(demand) 更新 zp_chamber_resource_demand | zp_chamber_resource_demand | 该求助记录被标记关闭并刷新更新时间，控制器返回 ResponseUtil.ok() 业务码 0 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberResourceServiceImpl.java#L107-L109`, `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaChamberResourceController.java#L80-L81` |

### 5.2 副作用汇总

- **db_write** `zp_chamber_resource_demand`：demandMapper.updateByPrimaryKeySelective(demand) 将 closed 置 true 并写入 updateTime（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberResourceServiceImpl.java#L109`）

### 5.3 边界条件与异常分支

- 求助不存在，或 demand.getShId() 与请求 shId 不一致（非本人发布） → 返回 HTTP 200、业务码 447（ValidateException：这不是您发布的求助，无法关闭！）（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberResourceServiceImpl.java#L105`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- 缺少必填参数 id/shId（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- id/shId 传入非整数（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）

### 5.4 静态不可判定 / 待核实项

- demand.getShId() 为 Integer，若库中 shId 为 null，L104 的 equals 调用可能抛 NullPointerException，静态无法判定。
- 重复关闭同一求助未做幂等判断，仍会再次更新并返回成功，业务上是否允许需确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_chamber_resource_demand` | 无条件 | `demandMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberResourceServiceImpl.java#L103` |
| `write` (DML) | `zp_chamber_resource_demand` | 无条件 | `demandMapper.updateByPrimaryKeySelective(demand)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberResourceServiceImpl.java#L109` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L104 if (demand == null \|\| !demand.getShId().equals(shId)) | `new ValidateException("这不是您发布的求助，无法关闭！")` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberResourceServiceImpl.java#L105` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaChamberResourceController#closeDemand(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaChamberResourceController.java#L77-L82`
- `[L1 service]` `com.shy.db.service.impl.ChamberResourceServiceImpl#closeDemand(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberResourceServiceImpl.java#L101-L110`
