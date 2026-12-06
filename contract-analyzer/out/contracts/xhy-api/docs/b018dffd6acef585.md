# `POST /admin/stat/exportMemberShipStatusList` — 会费缴纳统计-按年导出

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b018dffd6acef585` |
| 声明路径模板 | `/admin/stat/exportMemberShipStatusList` |
| 解析后路径 | `/admin/stat/exportMemberShipStatusList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminStatController#exportMemberShipStatusList(java.lang.Integer,com.shy.common.dto.export.MemberFeeExportDto,javax.servlet.http.HttpServletRequest)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminStatController.java#L224-L242` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：20） |

> Javadoc: 会费缴纳统计-按年导出（提交导出任务，完成后到导出列表下载）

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
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `dto` | `com.shy.common.dto.export.MemberFeeExportDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.common.dto.export.MemberFeeExportDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `exportTitle` | `java.lang.String` | 否 | - |  |
| `needAttachments` | `java.lang.Boolean` | 否 | - |  |
| `needPage` | `java.lang.Boolean` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - | 登录租户，服务端覆盖 |
| `year` | `java.lang.String` | 否 | - | 按年统计：年份，如 2026 |
| `payed` | `java.lang.Boolean` | 否 | - | 按年统计：缴费状态，true 已缴 / false 待缴 / 不传表示全部 |
| `startYear` | `java.util.Date` | 否 | - | 按届统计：届起始日期 |
| `endYear` | `java.util.Date` | 否 | - | 按届统计：届结束日期 |
| `sessionNum` | `java.lang.Integer` | 否 | - | 按届统计：届数，仅用于导出文件命名 |
| `keyword` | `java.lang.String` | 否 | - | 关键字：会员姓名或单位名称 |
| `branchId` | `java.lang.Integer` | 否 | - | 分会：0 本会 / 不传全部 / 大于 0 指定分会 |
| `jobId` | `java.lang.Integer` | 否 | - | 会员等级 id |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `443` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（9 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端会费缴纳统计按年导出接口 POST /admin/stat/exportMemberShipStatusList：@RequestBody MemberFeeExportDto 必填，系统用 @RequestShId 注入的登录租户覆盖 dto.shId 并兜底 exportTitle；管理端 Bearer 令牌、请求体缓存与签名等横切规则全局生效。ExportTaskServiceImp#addTask 先从 Redis 会话取登录主体，按账号导出上限加分布式锁校验未完成任务数，通过后 insertTask 写 xhy_export_task（WAIT_DEAL），非定时任务立即 taskHandler.beginDealTask()，最终返回业务码 0；请求体为空返回 443。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AdminStatController#exportMemberShipStatusList 接收 @RequestBody MemberFeeExportDto 与 HttpServletRequest；dto 为 null 时返回 ResponseUtil.badArgument()。 | MemberFeeExportDto, ResponseUtil.badArgument | 请求体存在则继续；为 null 返回 HTTP 200、业务码 443。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminStatController.java#L229-L232`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85` |
| 2 | 无条件（前置校验通过后执行） | 用 @RequestShId 注入的登录租户覆盖 dto.setShId(shId)，exportTitle 为空白时兜底为「会费缴纳统计_{year}年」。 | MemberFeeExportDto.shId, exportTitle | 导出任务按登录租户落库，标题与导出文件名不为空。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminStatController.java#L234-L238`, `xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39` |
| 3 | 无条件（前置校验通过后执行） | exportTaskService.addTask(...) 先调用 tokenUtils.getPrincipal(request) 从 Redis 会话读取认证信息并取登录主体 userId。 | TokenUtils.getPrincipal, RedisTokenStore | 取到 userId；无 token 或会话失效抛 AuthorityExpiredException（业务码 401）。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L104-L108`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L54-L62` |
| 4 | 无条件（前置校验通过后执行） | exportTaskLimitSpi.getLimitByUserId：adminService.getByUserId 经 adminMapper.selectByExampleLimitOne 读 xhy_admin，再 userMapper.selectByPrimaryKey 读 xhy_user，取账号导出上限。 | xhy_admin, xhy_user, ExportTaskLimitSpi | admin 不存在返回 null（不校验上限）；否则 limit 为 exportTaskLimit 与 1 取大。 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/spi/export/ExportTaskLimitSpiImpl.java#L19-L27`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76` |
| 5 | 仅在 L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) 成立时触发 | 全量备份任务分支：redisUtil.getLock("ALL_DATA_BACKUP_SUBMIT:"+userId) 加锁后 taskMapper.selectCountByExample(example) 统计未完成同类型任务数。 | xhy_export_task, RedisUtil.getLock, taskMapper.selectCountByExample | 操作人为空、加锁失败或已有未完成任务均抛 447，否则进入写库。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L112-L124` |
| 6 | 仅在 L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) 成立时触发 | 会员信息表批量导出分支：redisUtil.tryLock("MEMBER_PROFILE_BATCH_SUBMIT:"+userId,5000) 后 taskMapper.selectCountByExample(example) 统计未完成任务，finally 删锁。 | xhy_export_task, RedisUtil.tryLock, RedisUtil.del | 校验不通过抛 447「会员信息表导出正在提交…」；通过则进入写库。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L135-L149` |
| 7 | 仅在 L154 else !(limit == null) 成立时触发 | limit 非空分支：加 EXPORT_TASK_SUBMIT:{userId} 锁，hasSameUnfinishedTask → taskMapper.selectCountByExample 去重，countUnfinished → taskMapper.selectCountByExample 校验个人上限。 | xhy_export_task, taskMapper.selectCountByExample | 同参任务未完成或未完成数达上限抛 447；否则继续写库。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L153-L168`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L194-L207` |
| 8 | 仅在 L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) 成立时触发 | insertTask 构造 XhyExportTask（id=SequenceUtils.getLongSequence()、taskStatus=WAIT_DEAL）并执行 taskMapper.insertSelective(task) 写 xhy_export_task。 | xhy_export_task, taskMapper.insertSelective | 任务入库；本接口 taskType=MEMBER_FEE_YEAR_EXPORT，在 L155/L165 分支复用同一 insertTask 落库。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L209-L219` |
| 9 | 无条件（前置校验通过后执行） | taskType 非定时调度类时调用 taskHandler.beginDealTask() 立即触发导出处理；控制器返回 ResponseUtil.ok()。 | TaskHandler.beginDealTask, ResponseUtil.ok | 返回 HTTP 200、业务码 0 表示提交成功，导出任务进入处理队列。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L170-L176`, `xhy-api/src/main/java/com/shy/admin/controller/AdminStatController.java#L239-L241` |

### 5.2 副作用汇总

- **db_write** `xhy_export_task`：insertTask 构造 XhyExportTask 后调用 taskMapper.insertSelective(task) 写入一条导出任务（type=MEMBER_FEE_YEAR_EXPORT、taskStatus=WAIT_DEAL、shId 为登录租户、userId 为登录用户）。（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L209-L219`）
- **redis** `Redis 锁键 ALL_DATA_BACKUP_SUBMIT:{userId} / MEMBER_PROFILE_BATCH_SUBMIT:{userId} / EXPORT_TASK_SUBMIT:{userId}`：提交前用 redisUtil.getLock/tryLock 加分布式锁串行化「统计 + 插入」，校验后 del 释放，防止并发重复提交导出任务。（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L115-L116`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L158-L159`）
- **event** `TaskHandler.beginDealTask`：非定时调度类导出任务入库后立即触发处理器开始处理；定时类任务等夜间调度领取。（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L170-L176`）

### 5.3 边界条件与异常分支

- 请求体 dto 为 null（未传或反序列化为空） → 返回 HTTP 200、业务码 443（ResponseUtil.badArgument）（`xhy-api/src/main/java/com/shy/admin/controller/AdminStatController.java#L230-L232`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 未携带 Authorization token 或 Redis 会话已失效 → 抛 AuthorityExpiredException，返回 HTTP 200、业务码 401（登录过期，客户端重登后重放）（`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L54-L62`）
- 全量备份分支（taskType=ALL_DATA_BACKUP）：操作人为空、加锁失败或已有未完成全量导出任务 → 抛 ValidateException，返回 HTTP 200、业务码 447（提示见 L113/L116/L122）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L113-L123`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 会员信息表批量导出分支（taskType=MEMBER_PROFILE_BATCH_EXPORT）：加锁失败或已有未完成任务 → 抛 ValidateException，返回 HTTP 200、业务码 447（提示见 L138/L144）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L136-L145`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- limit 非空分支：锁被占用、存在相同参数未完成任务或未完成数已达个人上限 → 抛 ValidateException，返回 HTTP 200、业务码 447（提示见 L159/L162/L164）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L157-L165`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- @RequestShId 上下文注入缺失（未携带有效管理端登录态） → 返回 HTTP 200、业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- TaskTypeEnum.isScheduled 的判定与 taskHandler.beginDealTask 的线程池/执行时机未在 digest 中展开。
- hasSameUnfinishedTask 对 req_params JSON 列的精确比较实际不生效（源码注释），真实去重依赖个人未完成上限。
- limit 来自 xhy_admin.export_task_limit，多协会账号仅按 sh_id/id 排序取第一条管理员记录，完整取数逻辑未展开。
- SequenceUtils.getLongSequence 的时钟回拨判断与序列截断源码未展开（仅保留元数据）。
- xhy_export_task 的后续消费（定时任务领取、文件生成与通知）不在本接口内。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_export_task` | L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | `taskMapper.selectCountByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L122` |
| `read` (SELECT) | `xhy_export_task` | L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | `taskMapper.selectCountByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L144` |
| `write` (DML) | `xhy_export_task` | L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | `taskMapper.insertSelective(task)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L218` |
| `read` (SELECT) | `xhy_export_task` | L154 else !(limit == null) | `taskMapper.selectCountByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L206` |
| `read` (SELECT) | `xhy_export_task` | L154 else !(limit == null) | `taskMapper.selectCountByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L191` |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L58 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L59` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | `AssertUtils.notNull(userId,"全量导出操作人")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L113` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | `AssertUtils.error(!lock.tryLock(),"全量导出任务正在提交，请稍后再试")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L116` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) | `AssertUtils.error(taskMapper.selectCountByExample(example) > 0,"您已有一条未完成的全量导出任务，请等待任务结束后再试")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L122` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | `AssertUtils.notNull(userId,"导出操作人")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L136` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | `AssertUtils.error(!redisUtil.tryLock(lockKey,5000),"会员信息表导出正在提交，请稍后再试")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L138` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) | `AssertUtils.error(taskMapper.selectCountByExample(example) > 0,"您已有一条会员信息表批量导出任务未完成，请等待处理结束后再提交")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L144` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(limit == null) | `AssertUtils.error(!redisUtil.tryLock(lockKey,5000),"您有导出任务正在处理中，请耐心等待")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L159` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(limit == null) | `AssertUtils.error(hasSameUnfinishedTask(userId,shId,taskType,reqParams),"相同导出任务正在处理中，请耐心等待")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L162` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 else !(limit == null) | `AssertUtils.error(countUnfinished(userId) >= limit,"您有导出任务正在处理中，请耐心等待")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L164` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事件 / Redis / MQ 交互**：`getLock` (`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L115`); `tryLock` (`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L138`); `del` (`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L148`); `tryLock` (`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L159`); `del` (`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L167`); `getLock` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L651`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L637`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L641`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminStatController#exportMemberShipStatusList(java.lang.Integer,com.shy.common.dto.export.MemberFeeExportDto,javax.servlet.http.HttpServletRequest)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminStatController.java#L224-L242`
- `[L1 service]` `com.shy.db.service.impl.ExportTaskServiceImp#addTask(java.lang.Integer,java.lang.String,java.lang.String,com.shy.common.export.TaskTypeEnum,javax.servlet.http.HttpServletRequest)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L104-L108`
- `[L2 component]` `com.shy.common.util.TokenUtils#getPrincipal(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L54-L62`
- `[L2 service]` `com.shy.db.service.impl.ExportTaskServiceImp#addTask(java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L110-L177`
- `[L3 component]` `com.shy.common.util.TokenUtils#getTokenKey(javax.servlet.http.HttpServletRequest,boolean)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`
- `[L3 other]` `com.shy.common.util.RedisUtil#getLock(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L645-L652`（条件：`L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType))`）
- `[L3 service]` `com.shy.db.service.impl.ExportTaskServiceImp#insertTask(java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L209-L219`（条件：`L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType))`）
- `[L3 other]` `com.shy.common.util.RedisUtil#tryLock(java.lang.String,long)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L628-L643`（条件：`L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType))`）
- `[L3 other]` `com.shy.common.util.RedisUtil#del(java.lang.String[])` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104`（条件：`L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType))`）
- `[L3 component]` `com.shy.db.spi.export.ExportTaskLimitSpiImpl#getLimitByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/spi/export/ExportTaskLimitSpiImpl.java#L19-L27`
- `[L3 service]` `com.shy.db.service.impl.ExportTaskServiceImp#hasSameUnfinishedTask(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L194-L207`（条件：`L154 else !(limit == null)`）
- `[L3 service]` `com.shy.db.service.impl.ExportTaskServiceImp#countUnfinished(java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L179-L192`（条件：`L154 else !(limit == null)`）
- `[L4 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType))`）
- `[L4 service]` `com.shy.db.service.impl.AdminServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType))`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L5 service]` `com.shy.db.service.impl.AdminServiceImpl#applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118`
- `[L5 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L6 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
