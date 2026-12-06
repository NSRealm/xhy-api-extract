# `POST /admin/activity/agenda_delete` — delete

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `cba5f135950daedb` |
| 声明路径模板 | `/admin/activity/agenda_delete` |
| 解析后路径 | `/admin/activity/agenda_delete` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityAgendaController#delete(java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityAgendaController.java#L61-L65` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：3） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端删除活动议程接口，需管理端登录（Bearer 会话 + /admin 主体校验）并受请求签名与 @RequestShId 租户注入约束。流程为按 id+租户读取议程并校验未删除，逻辑删除后校验影响行数，再在 sortShId 非空时回收同活动后续议程排序；整体在同一事务内，只写 zp_activity_agenda。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 @RequestParam Long id 与 @RequestShId Integer shId，调用 activityAgendaService.delete(id,shId) | tenant.shId, activityAgendaService.delete | 进入删除服务；id 缺失时在参数绑定阶段即失败 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityAgendaController.java#L61-L64` |
| 2 | 无条件（前置校验通过后执行） | 调用 getDetail(id,shId) 读取 zp_activity_agenda；记录为空或 deleted=1 时抛 ValidateException("删除失败，数据不存在！") | zp_activity_agenda | 记录存在时取出 sortOrder 供后续排序回收；否则返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L101-L104` |
| 3 | 仅在 L120 if (shId == null) 成立时触发 | getDetail 内 shId 为空时执行 activityAgendaMapper.selectByPrimaryKey(id) 直查，否则由 selectByPrimaryKeyWithTenant(id,shId) 按租户查询 | zp_activity_agenda | 返回待删除议程实体或 null（null 由上层转为业务码 447） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L120-L123` |
| 4 | 无条件（记录校验通过后执行） | 调用 activityAgendaMapper.logicDeleteById(id) 逻辑删除议程 | zp_activity_agenda | 返回删除影响行数 result | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L106` |
| 5 | 无条件（逻辑删除后执行） | 判断 result<1 时抛 ValidateException("删除失败，数据不存在！") | result | 删除未命中时返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L107-L108` |
| 6 | 仅在 L112 if (sortShId != null) 成立时触发 | sortShId 取 shId，为空时回退 record.getShId()；调用 activityAgendaMapper.updateSort(sortShId,record.getActivityId(),sort,-1) 回收后续议程排序 | zp_activity_agenda | 同活动后续议程 sort_order 前移一位 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L111-L113`, `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityAgendaMapper.xml#L37-44` |
| 7 | 无条件（前置校验通过后执行） | 返回 ResponseUtil.ok(result) | ResponseUtil.ok | 返回 HTTP 200、业务码 0，body 为删除影响行数 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityAgendaController.java#L63-L64`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L115` |

### 5.2 副作用汇总

- **db_write** `zp_activity_agenda`：activityAgendaMapper.logicDeleteById(id) 逻辑删除，并在 sortShId 非空时 activityAgendaMapper.updateSort(sortShId,record.getActivityId(),sort,-1) 回收同活动排序（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L106`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L113`）
- **transaction** `ActivityAgendaServiceImpl.delete`：@Transactional(rollbackFor=Exception.class)，读取、逻辑删除与排序回收在同一事务内提交或回滚（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L98`）

### 5.3 边界条件与异常分支

- 记录不存在或已逻辑删除（record 为 null 或 deleted=1） → 返回 HTTP 200、业务码 447，提示“删除失败，数据不存在！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L102-L103`）
- logicDeleteById 影响行数小于 1 → 返回 HTTP 200、业务码 447，提示“删除失败，数据不存在！”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L107-L108`）
- 缺少必填参数 id → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换失败（id 非 Long） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 租户上下文注入缺失 → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 事务内 logicDeleteById 或 updateSort 抛异常 → 删除与排序回收一起回滚（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L98-L116`）

### 5.4 静态不可判定 / 待核实项

- logicDeleteById 是否为仅置 deleted 标志、是否更新时间字段，未在切片中展开，只能按方法名判定为逻辑删除。
- TkActivityAgendaMapper.xml#L37-44 的 updateSort 具体 SQL 未在切片展开，sort=-1 的排序偏移语义无法完全确认。
- sortShId 为空时会跳过排序回收，属静态分支，其实际触发依赖 shId 注入与记录 shId 的取值。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_activity_agenda` | 无条件 | `activityAgendaMapper.logicDeleteById(id)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L106` |
| `write` (UPDATE) | `zp_activity_agenda` | L112 if (sortShId != null) | `activityAgendaMapper.updateSort(sortShId,record.getActivityId(),sort,-1)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L113` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/TkActivityAgendaMapper.xml#L37-44` |
| `read` (SELECT) | `zp_activity_agenda` | L120 if (shId == null) | `activityAgendaMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L121` |
| `read` (SELECT) | `zp_activity_agenda` | 无条件 | `activityAgendaMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L123` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L102 if (record == null \|\| Integer.valueOf(1).equals(record.getDeleted())) | `new ValidateException("删除失败，数据不存在！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L107 if (result < 1) | `new ValidateException("删除失败，数据不存在！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L108` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L98`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityAgendaController#delete(java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityAgendaController.java#L61-L65`
- `[L1 service]` `com.shy.db.service.impl.ActivityAgendaServiceImpl#delete(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L98-L116`
- `[L2 service]` `com.shy.db.service.impl.ActivityAgendaServiceImpl#getDetail(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L118-L124`
