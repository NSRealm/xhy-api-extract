# `POST /admin/process/form/bindProcessTemplate` — 绑定流程模板

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fad29c0ec6d16de3` |
| 声明路径模板 | `/admin/process/form/bindProcessTemplate` |
| 解析后路径 | `/admin/process/form/bindProcessTemplate` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminOaController#bindProcessTemplate(java.lang.Long,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminOaController.java#L98-L106` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：5） |

> Javadoc: 绑定流程模板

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
| `queryOrForm` | `templateId` | `java.lang.Integer` | 是 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端「绑定流程模板」接口：POST /admin/process/form/bindProcessTemplate，接收 id、templateId 与 @RequestShId 注入的登录租户 shId。属 admin 主体认证接口，Bearer 令牌、请求签名与内网免登等横切规则生效。服务层先按 id+shId 读取 xhy_oa_template 校验表单归属、再校验流程模板存在，最后 templateMapper.updateByPrimaryKeySelective 把 processTemplateId 更新到 xhy_oa_template；无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器并完成参数绑定后执行） | AdminOaController 接收 @RequestParam id、templateId 与 @RequestShId shId，调用 oaApplyService.bindProcessTemplate(id, templateId, shId) | POST /admin/process/form/bindProcessTemplate | 进入服务层；缺少必填参数或类型不符在参数绑定阶段即失败 | `xhy-api/src/main/java/com/shy/admin/controller/AdminOaController.java#L98-L106`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92` |
| 2 | 无条件（绑定流程模板入口处执行） | requireTemplate 调用 templateMapper.selectByPrimaryKeyWithTenant(id, shId) 读取 xhy_oa_template，校验表单属于当前租户且未删除 | xhy_oa_template | 校验通过返回表单记录；记录为空或 deleted=true 时抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L93-L100`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L97` |
| 3 | 无条件（表单归属校验通过后执行） | processTemplateService.getById(templateId, shId) 读取流程模板：shId 非空走 processTemplateMapper.selectByPrimaryKeyWithTenant，否则走 selectByPrimaryKey，目标表 xhy_process_template | xhy_process_template | 返回流程模板对象或 null | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L748-L758`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L753` |
| 4 | 无条件（流程模板读取完成后执行） | 断言模板存在：AssertUtils.error(processTemplateService.getById(templateId, shId) == null, "流程模板不存在！") | xhy_process_template | 模板不存在时抛 ValidateException，业务码 447；存在则继续绑定 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L164` |
| 5 | 无条件（前置校验通过后执行） | 构造仅含 id 与 processTemplateId 的 XhyOaTemplate，调用 templateMapper.updateByPrimaryKeySelective(oaTemplate) 更新 xhy_oa_template | xhy_oa_template | xhy_oa_template 对应记录的 process_template_id 更新为 templateId | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L152-L158`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L157` |
| 6 | 无条件（绑定写库完成后执行） | 控制器 return ResponseUtil.ok() 包装空 data 返回 | 响应体 | 返回 HTTP 200、业务码 0，data 为空 | `xhy-api/src/main/java/com/shy/admin/controller/AdminOaController.java#L105`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_oa_template`：templateMapper.updateByPrimaryKeySelective(oaTemplate)（L157）按主键选择性更新表单记录，写入 process_template_id 完成流程模板绑定（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L157`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 id 或 templateId → 返回 HTTP 200、业务码 443（缺少必填请求参数，GlobeExceptionHandler 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- id/templateId 传入非数字等类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- id 对应表单不存在、已逻辑删除或不属于当前租户（requireTemplate 断言失败） → 返回 HTTP 200、业务码 447，提示“表单不存在！”（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L98`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- shId 非空且 templateId 对应流程模板不存在（getById 内 L754 分支） → 返回 HTTP 200、业务码 447，提示“流程模板不存在！”（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L755`）
- getById 返回 null 时被控制器服务层的 AssertUtils.error 拦截 → 返回 HTTP 200、业务码 447，提示“流程模板不存在！”（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L164`）
- @RequestShId 注入失败（上下文缺失，NoAuthorityException） → 返回 HTTP 200、业务码 426（上下文注入缺失映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- updateByPrimaryKeySelective 的 XML/SQL 未在切片中，无法确认是否额外拼接 shId 条件。
- shId 为空时 getById 走 selectByPrimaryKey 不限租户，该分支是否可达取决于 @RequestShId 注入策略。
- 绑定写库与流程模板读取之间无事务；并发或写库失败后的补偿行为未静态判定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_oa_template` | 无条件 | `templateMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L97` |
| `read` (SELECT) | `xhy_process_template` | 无条件 | `processTemplateMapper.selectByPrimaryKey(templateId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L752` |
| `read` (SELECT) | `xhy_process_template` | 无条件 | `processTemplateMapper.selectByPrimaryKeyWithTenant(templateId,shId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L753` |
| `write` (DML) | `xhy_oa_template` | 无条件 | `templateMapper.updateByPrimaryKeySelective(oaTemplate)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L157` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(processTemplateService.getById(templateId,shId) == null,"流程模板不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L164` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(template == null \|\| Boolean.TRUE.equals(template.getDeleted()),"表单不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L98` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L754 if (shId != null && template == null) | `new ValidateException("流程模板不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L755` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminOaController#bindProcessTemplate(java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminOaController.java#L98-L106`
- `[L1 service]` `com.shy.db.service.impl.OaApplyServiceImpl#bindProcessTemplate(java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L160-L166`
- `[L2 service]` `com.shy.db.service.impl.OaApplyServiceImpl#requireTemplate(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L93-L100`
- `[L2 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getById(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L748-L758`
- `[L2 service]` `com.shy.db.service.impl.OaApplyServiceImpl#bindProcessTemplate(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/OaApplyServiceImpl.java#L152-L158`
