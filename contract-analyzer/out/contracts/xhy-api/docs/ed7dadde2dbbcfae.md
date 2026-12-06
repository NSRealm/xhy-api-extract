# `POST /admin/modifyLog/updateLog` — 修改日志记录

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ed7dadde2dbbcfae` |
| 声明路径模板 | `/admin/modifyLog/updateLog` |
| 解析后路径 | `/admin/modifyLog/updateLog` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminUserUpdateLogController#updateLog(com.shy.db.entity.ZpUserModifyLog,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminUserUpdateLogController.java#L72-L83` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `modelAttribute` | `log` | `com.shy.db.entity.ZpUserModifyLog` | 否 | - |  |

#### 请求对象展开：`log` (`com.shy.db.entity.ZpUserModifyLog`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - | 主键id |
| `shId` | `java.lang.Integer` | 否 | - | 商会id |
| `subjectId` | `java.lang.Long` | 否 | - |  |
| `content` | `java.lang.String` | 否 | - | 内容描述 |
| `note` | `java.lang.String` | 否 | - | 备注，修改的原因 |
| `type` | `java.lang.Integer` | 否 | - | 1-会员 2-单位 3-个人 4-从业 5-报名 |
| `hasDetail` | `java.lang.Integer` | 否 | - | 1-有详情，0-没有详情 |
| `readStatus` | `java.lang.Integer` | 否 | - |  |
| `deleted` | `java.lang.Integer` | 否 | - | 1-删除 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `createUser` | `java.lang.String` | 否 | - | 修改人 |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `updateUser` | `java.lang.String` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - |  |
| `username` | `java.lang.String` | 否 | - |  |
| `companyName` | `java.lang.String` | 否 | - |  |
| `fieldName` | `java.lang.String` | 否 | - |  |
| `oldValue` | `java.lang.String` | 否 | - |  |
| `newValue` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `443` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 443
    },
    "errmsg": {
      "const": "参数不对"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端修改日志记录接口（POST /admin/modifyLog/updateLog）：需管理员 Bearer 令牌且主体为管理端，@RequestShId 注入租户 shId 并显式覆盖表单实体 shId。主键为空返回 443；随后按 id+shId 查询 zp_user_modify_log 校验归属，不存在或已删除抛 447；最后 updateByPrimaryKeySelective 更新并返回影响行数。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 表单绑定 ZpUserModifyLog log 并用 @RequestShId 注入的 shId 覆盖 log.setShId(shId)（表单绑定不经过 RequestBodyAdvice） | log, shId | 得到归属当前租户的待更新实体 | `xhy-api/src/main/java/com/shy/admin/controller/AdminUserUpdateLogController.java#L72-L76` |
| 2 | 仅在 L77 if (log.getId() == null) 成立时触发 | 返回 ResponseUtil.badArgument()，不再调用更新服务 | log.id | HTTP 200，业务码 443 | `xhy-api/src/main/java/com/shy/admin/controller/AdminUserUpdateLogController.java#L77-L79`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85` |
| 3 | 无条件（前置校验通过后执行） | 按主键与租户读取日志：userModifyLogMapper.selectByPrimaryKeyWithTenant(record.getId(),record.getShId()) 查询 zp_user_modify_log | zp_user_modify_log | 得到日志记录 exist（可能为 null） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserUpdateLogServiceImpl.java#L122` |
| 4 | 仅在 L123 if (exist == null \|\| Integer.valueOf(1).equals(exist.getDeleted())) 成立时触发 | 抛出 ValidateException("日志不存在！") 终止更新流程 | exist | HTTP 200，业务码 447，消息“日志不存在！” | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserUpdateLogServiceImpl.java#L123-L124` |
| 5 | 无条件（前置校验通过后执行） | 执行 userModifyLogMapper.updateByPrimaryKeySelective(record) 按主键选择性更新 zp_user_modify_log | zp_user_modify_log | 返回更新影响行数 int result | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserUpdateLogServiceImpl.java#L126` |
| 6 | 无条件（前置校验通过后执行） | 返回 ResponseUtil.ok(result)，data 为更新影响行数 | HTTP 响应 | HTTP 200，业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminUserUpdateLogController.java#L81-L82`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `zp_user_modify_log`：userModifyLogMapper.updateByPrimaryKeySelective(record) 按主键选择性更新 zp_user_modify_log 中的日志记录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserUpdateLogServiceImpl.java#L126`）

### 5.3 边界条件与异常分支

- log.id 为空（log.getId() == null） → HTTP 200，业务码 443，参数错误（`xhy-api/src/main/java/com/shy/admin/controller/AdminUserUpdateLogController.java#L77-L79`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 日志不存在或已删除（exist == null 或 deleted == 1） → HTTP 200，业务码 447，提示“日志不存在！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserUpdateLogServiceImpl.java#L123-L124`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- @RequestShId 上下文注入失败（NoAuthorityException） → HTTP 200，业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- updateByPrimaryKeySelective 的 null 跳过语义决定实际可更新字段范围，未在切片中展开。
- 表单绑定下请求体过滤器（RequestBodyFilter）对参数的合并行为未静态给出。
- 未携带有效 Bearer 令牌时的拦截状态码未在 responses 静态证据中列出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_user_modify_log` | 无条件 | `userModifyLogMapper.selectByPrimaryKeyWithTenant(record.getId(),record.getShId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserUpdateLogServiceImpl.java#L122` |
| `write` (DML) | `zp_user_modify_log` | 无条件 | `userModifyLogMapper.updateByPrimaryKeySelective(record)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserUpdateLogServiceImpl.java#L126` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L123 if (exist == null \|\| Integer.valueOf(1).equals(exist.getDeleted())) | `new ValidateException("日志不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserUpdateLogServiceImpl.java#L124` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminUserUpdateLogController#updateLog(com.shy.db.entity.ZpUserModifyLog,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminUserUpdateLogController.java#L72-L83`
- `[L1 service]` `com.shy.db.service.impl.UserUpdateLogServiceImpl#updateLog(com.shy.db.entity.ZpUserModifyLog)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserUpdateLogServiceImpl.java#L119-L127`
