# `POST /admin/activitySettingTemplate/{id}/delete` — 删除活动设置模板

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a15b0ee8cba89c0c` |
| 声明路径模板 | `/admin/activitySettingTemplate/{id}/delete` |
| 解析后路径 | `/admin/activitySettingTemplate/{id}/delete` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivitySettingTemplateController#delete(java.lang.Integer,java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivitySettingTemplateController.java#L93-L99` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `path` | `id` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端删除活动设置模板（软删）。请求需通过 admin Bearer 令牌认证与请求签名校验，且仅总会可操作；路径取 id，上下文取 shId、userId、principal。流程先按 id+shId+deleted=false 读取模板，再校验删除权限，随后在事务内把模板 deleted 置 true 并更新审计字段，最后同步软删 xhy_home_icon 中该模板的工具栏行。无跨服务调用，两处 @Transactional 保证失败整体回滚。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器通过 @PathVariable 取 id，@RequestShId/@RequestUser/@LoginInfo 注入 shId、userId、principal 后调用 service.delete。 | 请求上下文注入 | 得到删除所需上下文；参数绑定失败返回 443/445，上下文注入缺失返回 426 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivitySettingTemplateController.java#L93-L99` |
| 2 | 无条件（前置校验通过后执行） | getOwned 中执行 AssertUtils.notNull(id,"id")、AssertUtils.notNull(shId,"shId") 校验必填入参。 | 必填入参 | id 或 shId 为空时抛 ValidateException（447） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576` |
| 3 | 无条件（前置校验通过后执行） | 构建 id+shId+deleted=false 条件并执行 templateMapper.selectByExampleLimitOne(buildOwnedExample(id,shId))，结果为 null 抛 447“模板不存在或无权查看”。 | xhy_activity_setting_template | 取得归属当前租户且未删除的模板行，否则报错返回并回滚 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L577`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578` |
| 4 | 无条件（前置校验通过后执行） | assertHqCanConfig(principal) 校验删除权限：分支管理员（adminBranch 非空且非 0）抛 447“仅总会可配置活动模板”。 | 模板删除权限 | 仅总会通过校验；分支管理员请求被拒绝并回滚事务 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L603-L606` |
| 5 | 无条件（前置校验通过后执行） | 置 deleted=true、updateUserId=userId、updateTime=now 后执行 templateMapper.updateByPrimaryKeySelective(row) 软删 xhy_activity_setting_template 行。 | xhy_activity_setting_template | 模板主记录被软删并记录修改人与修改时间 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L219` |
| 6 | 无条件（前置校验通过后执行） | 调用 homeIconService.deleteToolbarBySubject，按 shId+location=ACTIVITY_TEMPLATE_TOOLBAR+subjectId=模板id+deleted=0 组条件，执行 homeIconMapper.updateByExampleSelective(update,example) 软删 xhy_home_icon 行。 | xhy_home_icon | 模板对应工具栏项被软删，避免 xhy_home_icon 留下无主数据 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L279-L292`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L291` |

### 5.2 副作用汇总

- **db_write** `xhy_activity_setting_template`：软删模板主记录 templateMapper.updateByPrimaryKeySelective(row)，deleted 置 true 并更新审计字段（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L219`）
- **db_write** `xhy_home_icon`：软删模板工具栏行 homeIconMapper.updateByExampleSelective(update,example)（location=ACTIVITY_TEMPLATE_TOOLBAR）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L291`）
- **transaction** `ActivitySettingTemplateServiceImpl.delete / HomeIconServiceImpl.deleteToolbarBySubject`：两处 @Transactional(rollbackFor=Exception.class)，模板软删与工具栏清理失败整体回滚（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L211`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L280`）

### 5.3 边界条件与异常分支

- 请求缺少路径参数 id（路径不匹配） → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException/参数缺失映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 路径参数 id 非整数导致类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId / @LoginInfo 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- id 为空 → 返回 HTTP 200、业务码 447，提示 id 不能为空（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575`）
- shId 为空 → 返回 HTTP 200、业务码 447，提示 shId 不能为空（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576`）
- 模板不存在、已删除或不属于当前租户 → 返回 HTTP 200、业务码 447，提示“模板不存在或无权查看”（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578`）
- 当前用户为分支管理员（adminBranch 非空且非 0） → 返回 HTTP 200、业务码 447，提示“仅总会可配置活动模板”，事务回滚（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L605`）

### 5.4 静态不可判定 / 待核实项

- homeIconMapper.updateByExampleSelective 软删的命中行数未静态返回，实际影响范围取决于存量工具栏数据。
- 两处 @Transactional 均在单服务内，跨服务、异步或缓存清理逻辑未见静态证据。
- 工具栏 location/subjectId 取值依赖 HomeIconLocationEnum 常量，枚举定义未包含在切片中。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_activity_setting_template` | 无条件 | `templateMapper.updateByPrimaryKeySelective(row)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L219` |
| `read` (SELECT) | `xhy_activity_setting_template` | 无条件 | `templateMapper.selectByExampleLimitOne(buildOwnedExample(id,shId))` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L577` |
| `write` (DML) | `xhy_home_icon` | 无条件 | `homeIconMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L291` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(id,"id")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(shId,"shId")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(row == null,"模板不存在或无权查看")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(isBranchAdmin(principal),"仅总会可配置活动模板")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L605` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L211`), `@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L280`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivitySettingTemplateController#delete(java.lang.Integer,java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivitySettingTemplateController.java#L93-L99`
- `[L1 service]` `com.shy.db.service.impl.ActivitySettingTemplateServiceImpl#delete(java.lang.Integer,java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L210-L223`
- `[L2 service]` `com.shy.db.service.impl.ActivitySettingTemplateServiceImpl#getOwned(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L574-L580`
- `[L2 service]` `com.shy.db.service.impl.ActivitySettingTemplateServiceImpl#assertHqCanConfig(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L603-L606`
- `[L2 service]` `com.shy.db.service.impl.HomeIconServiceImpl#deleteToolbarBySubject(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L279-L292`
- `[L3 service]` `com.shy.db.service.impl.ActivitySettingTemplateServiceImpl#buildOwnedExample(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L590-L594`
- `[L3 service]` `com.shy.db.service.impl.ActivitySettingTemplateServiceImpl#isBranchAdmin(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L624-L627`
