# `POST /admin/form/canExport` — 是否可导出（申报等场景）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fa718b6c8bea1df2` |
| 声明路径模板 | `/admin/form/canExport` |
| 解析后路径 | `/admin/form/canExport` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminFormController#canExport(java.lang.Integer,java.lang.Long,java.lang.Boolean)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L269-L279` |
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
| `queryOrForm` | `canExport` | `java.lang.Boolean` | 否 | `true` |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端设置表单字段是否可导出（申报等场景）：POST /admin/form/canExport，需管理端 Bearer 令牌、管理端主体类型校验与请求签名防重放，@RequestShId 注入登录租户 shId。先按 id+sh_id 校验字段归属，再按主键选择性更新 xhy_form_field 的 can_export 与 update_time，最后返回通用成功响应。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | formService.assertFieldTenant(id, shId) 调用 fieldMapper.selectByPrimaryKeyWithTenant(fieldId,shId) 按 id+sh_id 查 xhy_form_field | xhy_form_field | 字段存在则继续；id 为空或跨租户查不到时抛 ValidateException（HTTP 200、业务码 447“未找到字段信息！”） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L335-L338`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337` |
| 2 | 无条件（前置校验通过后执行） | 控制器 new XhyFormField() 并设置 shId、id、canExport（请求未传 canExport 时取默认值 true） | XhyFormField | 得到仅含定位与目标值的更新实体 | `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L269-L279`, `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L273-L276` |
| 3 | 无条件（前置校验通过后执行） | formService.updateField(formField)：先 setUpdateTime(new Date())，再 fieldMapper.updateByPrimaryKeySelective(formField) 按主键选择性更新 xhy_form_field，写入 can_export 与 update_time | xhy_form_field | 字段的导出开关落库 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3575-L3579`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3578` |
| 4 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok() 通用成功响应 | ResponseUtil | HTTP 200、业务码 0、data 为空的 JSON | `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L278`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_form_field`：fieldMapper.updateByPrimaryKeySelective(formField) 按主键更新 xhy_form_field 的 can_export 与 update_time（选择性字段更新）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3578`）

### 5.3 边界条件与异常分支

- 缺少必填参数 id → HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- id 非数字，或 canExport 无法转换为 Boolean → HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 按 id+sh_id 查不到字段（含跨协会字段） → HTTP 200、业务码 447，提示“未找到字段信息！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337`）
- @RequestShId 上下文注入缺失（如未登录或无租户身份） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 请求未传 canExport 参数 → 按 @RequestParam(defaultValue = "true") 取 true，字段被置为可导出，返回 HTTP 200、业务码 0（`xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L271`）

### 5.4 静态不可判定 / 待核实项

- updateByPrimaryKeySelective 按主键 id 选择性更新，shId 是否参与 WHERE 条件未在 digest 的 XML 证据中给出。
- 显式传空 canExport 时可能被非 String @RequestParam 空白串转 null 解析器置 null，选择性更新将跳过 can_export 列。
- XhyFormField 中 can_export 的列名与默认值未在 digest 中直接给出，仅由实体字段名推定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByPrimaryKeyWithTenant(fieldId,shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337` |
| `write` (DML) | `xhy_form_field` | 无条件 | `fieldMapper.updateByPrimaryKeySelective(formField)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3578` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(fieldId == null \|\| fieldMapper.selectByPrimaryKeyWithTenant(fieldId,shId) == null,"未找到字段信息！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L337` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminFormController#canExport(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L269-L279`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#assertFieldTenant(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L335-L338`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#updateField(com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3575-L3579`
