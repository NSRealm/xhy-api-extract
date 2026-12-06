# `POST /admin/activity_user/updateCheckTime` — 修改签到时间

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fffddc8fd66fecd3` |
| 声明路径模板 | `/admin/activity_user/updateCheckTime` |
| 解析后路径 | `/admin/activity_user/updateCheckTime` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityUserController#updateCheckTime(java.lang.Integer,java.lang.Long,java.util.Date,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L183-L188` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：10） |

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
| `queryOrForm` | `id` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `checkTime` | `java.util.Date` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端 POST /admin/activity_user/updateCheckTime 修改活动报名人员的签到时间：需 Bearer 管理员会话，shId 与 userId 由 @RequestShId/@RequestUser 注入，并受签名防重放、请求体缓存与非 String 参数空白转 null 等横切规则约束。服务层先按 id+shId 校验报名归属，再查出最近一条签到记录 xhy_check_record 并改写其 createTime 为传入时间，最后选择性更新 xhy_sign_up_user 的 checkTime，方法带 @Transactional。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入服务层后执行） | shId 非空时按 id+shId 查询 signUpUserMapper.selectByPrimaryKeyWithTenant(id,shId) 校验报名归属，为空抛 447 | xhy_sign_up_user | 归属校验通过继续；否则抛 ValidateException 返回业务码 447「报名信息不存在！」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L598-L601`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L93` |
| 2 | 无条件（前置校验通过后执行） | updateLastCheckTime 内 getLastCheckRecord 查询最近签到记录：checkRecordMapper.selectByExampleLimitOne 按 signUserId、deleted=0、type=SIGN 并以 create_time desc 取一条 xhy_check_record | xhy_check_record | 得到最近一条签到记录或 null，供后续改写 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L89-L90`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L161-L167` |
| 3 | 仅在 L91 if (lastCheckRecord != null) 时触发 | 将最近签到记录 createTime 置为传入 checkTime、updateTime 置为当前时间后 checkRecordMapper.updateByPrimaryKeySelective(lastCheckRecord) 写 xhy_check_record | xhy_check_record | 签到记录时间被改写；无记录时跳过该写库 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L91-L94` |
| 4 | 无条件（前置校验通过后执行） | 构造仅含 id 与 checkTime 的 XhySignUpUser 后 updateById，signUpUserMapper.updateByPrimaryKeySelective(signUpUser) 选择性更新 xhy_sign_up_user 并补 updateTime | xhy_sign_up_user | 主表 checkTime 被更新，返回受影响行数 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L603-L606`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38` |
| 5 | 无条件（服务执行完成后） | 控制器返回 ResponseUtil.ok()，响应体为成功包装对象且无业务数据 | HTTP 响应 | 返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L186-L187`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_check_record`：checkRecordMapper.updateByPrimaryKeySelective(lastCheckRecord) 改写最近签到记录 createTime（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L94`）
- **db_write** `xhy_sign_up_user`：signUpUserMapper.updateByPrimaryKeySelective(signUpUser) 更新报名人员 checkTime（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38`）
- **transaction** `ActivityUserServiceImpl#updateCheckTime @Transactional(rollbackFor=Exception.class)`：签到记录时间与报名主表 checkTime 更新同事务，异常回滚（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L597`）

### 5.3 边界条件与异常分支

- shId 非空且 id+shId 查不到报名人员 → 返回 HTTP 200、业务码 447（报名信息不存在！）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L600`）
- 缺少必填请求参数 id 或 checkTime → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- checkTime 参数类型转换失败 → 返回 HTTP 200、业务码 445（参数绑定失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId/@RequestUser 上下文注入缺失 → 返回 HTTP 200、业务码 426（上下文/权限缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 报名人员无历史签到记录（lastCheckRecord 为 null） → 跳过 xhy_check_record 更新，仅更新 xhy_sign_up_user，返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L90-L95`）

### 5.4 静态不可判定 / 待核实项

- 无历史签到记录时直接跳过改写而不报错，业务上是否应视为失败无法静态判定
- checkTime 的日期反序列化格式由框架与参数解析器决定，切片中未体现
- shId 为空时跳过归属校验直接按 id 更新，跨租户风险仅由上层注入保证

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L93` |
| `write` (DML) | `xhy_check_record` | L91 if (lastCheckRecord != null) | `checkRecordMapper.updateByPrimaryKeySelective(lastCheckRecord)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_check_record` | 无条件 | `checkRecordMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L166` |
| `write` (DML) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.updateByPrimaryKeySelective(signUpUser)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L599 if (shId != null && signUpUserService.getByIdAndShId(id,shId) == null) | `new ValidateException("报名信息不存在！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L600` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L597`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityUserController#updateCheckTime(java.lang.Integer,java.lang.Long,java.util.Date,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L183-L188`
- `[L1 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#updateCheckTime(java.lang.Long,java.util.Date,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L596-L607`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getByIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L149-L152`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#updateLastCheckTime(java.lang.Long,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L92-L95`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#updateById(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L124-L127`
- `[L3 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getByIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L87-L94`
- `[L3 service]` `com.shy.db.service.impl.SignUpCheckServiceImpl#updateLastCheckTime(java.lang.Long,java.util.Date)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L88-L96`
- `[L3 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#updateById(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L174-L178`
- `[L4 service]` `com.shy.db.service.impl.SignUpCheckServiceImpl#getLastCheckRecord(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpCheckServiceImpl.java#L161-L167`
- `[L4 component]` `com.shy.db.service.impl.SignUpUserWriteSupport#updateById(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L32-L39`
