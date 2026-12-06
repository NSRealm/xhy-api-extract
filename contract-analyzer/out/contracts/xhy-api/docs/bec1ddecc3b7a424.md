# `POST /admin/user/exportAttendsBySearch` — 按会员列表筛选条件导出会员动态（跨页，异步任务）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bec1ddecc3b7a424` |
| 声明路径模板 | `/admin/user/exportAttendsBySearch` |
| 解析后路径 | `/admin/user/exportAttendsBySearch` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberController#exportAttendsBySearch(com.shy.db.bo.UserAttendExportSearchBo,com.shy.common.auth.entity.XhyPrincipal,javax.servlet.http.HttpServletRequest)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L202-L215` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：21） |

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
| `body` | `params` | `com.shy.db.bo.UserAttendExportSearchBo` | 是 | - |  |

#### 请求对象展开：`params` (`com.shy.db.bo.UserAttendExportSearchBo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `exportTitle` | `java.lang.String` | 否 | - |  |
| `needAttachments` | `java.lang.Boolean` | 否 | - |  |
| `needPage` | `java.lang.Boolean` | 否 | - |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `sortField` | `java.lang.String` | 否 | - | 列表排序字段以及排序方式 |
| `sortType` | `java.lang.String` | 否 | - |  |
| `keyword` | `java.lang.String` | 否 | - |  |
| `page` | `java.lang.Integer` | 是 | NotNull, Min | 分页。page/size 只在分页查询的校验组 {@link Valid.Page} 下必填，导出、详情等不分页入参不受影响。 |
| `size` | `java.lang.Integer` | 是 | NotNull, Min |  |
| `searchCondition` | `java.util.List<com.shy.common.vo.SearchFieldVo>` | 否 | - |  |
| `searchCondition[].staticFieldId` | `java.lang.Long` | 否 | - | 默认字段的常量id |
| `searchCondition[].fieldId` | `java.lang.Long` | 否 | - |  |
| `searchCondition[].fieldName` | `java.lang.String` | 否 | - |  |
| `searchCondition[].fieldProperty` | `java.lang.String` | 否 | - |  |
| `searchCondition[].canVague` | `java.lang.Boolean` | 否 | - | 是否支持模糊查询 |
| `searchCondition[].select` | `boolean` | 否 | - | 是否是下拉选择 |
| `searchCondition[].region` | `boolean` | 否 | - | 是否是区域选择 |
| `searchCondition[].isBiz` | `boolean` | 否 | - | 是否是业务字段 |
| `searchCondition[].keyword` | `java.lang.String` | 否 | - | 输入的关键字 |
| `searchCondition[].optionId` | `java.lang.String` | 否 | - | 选项id |
| `searchCondition[].optionIds` | `java.util.List<java.lang.String>` | 否 | - | 多选条件的选项id列表；同一字段内按任一选项命中 |
| `searchCondition[].paramType` | `java.lang.String` | 否 | - | 字段类型 |
| `searchCondition[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `searchCondition[].idxName` | `java.lang.String` | 否 | - |  |
| `searchCondition[].startTime` | `java.lang.String` | 否 | - | 日期类型的字段选择的时区间 |
| `searchCondition[].endTime` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - |  |
| `searchCondition[].options` | `java.util.List<com.shy.common.entity.FormOption>` | 否 | - |  |
| `searchCondition[].bzType` | `java.lang.String` | 否 | - |  |
| `branchId` | `java.lang.Integer` | 否 | - |  |
| `currentAdminBranch` | `java.lang.Integer` | 否 | - |  |
| `currentAdminLevel` | `java.lang.Integer` | 否 | - |  |
| `orgId` | `java.lang.Integer` | 否 | - |  |
| `jobId` | `java.lang.Integer` | 否 | - |  |
| `offerStatus` | `java.lang.Integer` | 否 | - |  |
| `expired` | `java.lang.Integer` | 否 | - | 任职来源 1 过期 2 欠费 |
| `offerSource` | `java.lang.Integer` | 否 | - | 任职来源 1 个人 2 单位 |
| `joinTime` | `com.shy.common.dto.DateDuration` | 否 | - |  |
| `joinTime.startTime` | `java.util.Date` | 否 | - |  |
| `joinTime.endTime` | `java.util.Date` | 否 | - |  |
| `adminId` | `java.lang.Long` | 否 | - |  |
| `exportType` | `java.lang.String` | 否 | - |  |
| `selectedMemberIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `fieldIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `userIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `companyIds` | `java.util.List<java.lang.Long>` | 否 | - |  |
| `onlineBranchOnly` | `java.lang.Boolean` | 否 | - |  |
| `startTime` | `java.util.Date` | 否 | - | 时间范围 会员创建时间 |
| `endTime` | `java.util.Date` | 否 | - |  |
| `memberType` | `java.lang.Integer` | 否 | - |  |
| `industryIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `searchJob` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `hasCert` | `java.lang.Boolean` | 否 | - |  |
| `needPay` | `java.lang.Boolean` | 否 | - |  |
| `offerList` | `boolean` | 否 | - |  |
| `memberRegionCode` | `java.lang.Integer` | 否 | - |  |
| `nativeCode` | `java.lang.Integer` | 否 | - |  |
| `memberNo` | `java.lang.String` | 否 | - |  |
| `tagIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `practitionerTypeId` | `java.lang.Long` | 否 | - | 从业人员类型id（个人会员筛选，对应 xhy_practitioner_type.subject_type=1） |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（12 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：按会员列表筛选条件导出会员动态的异步任务提交接口（POST /admin/user/exportAttendsBySearch）：管理端 Bearer 认证与管理员主体校验后，@LoginInfo 注入操作人并按登录租户覆盖请求体 shId；先校验动态起止时间、默认标题，再读导出配额，经 addTask 分支链查重后写 xhy_export_task 并触发即时处理返回成功；无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 鉴权与请求体横切通过后进入 exportAttendsBySearch：@Validated 绑定 UserAttendExportSearchBo，@LoginInfo 注入 XhyPrincipal，并按登录租户覆盖请求体 shId | AdminMemberController, UserAttendExportSearchBo | 进入控制器并合并请求体；主体注入缺失返回 426 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L202-L215` |
| 2 | 无条件（前置校验通过后执行） | 写入 currentAdminBranch/currentAdminLevel，validateAttendExportTime 校验起止时间非空、结束不早于开始且跨度≤一年；exportTitle 为空时默认“会员动态” | attendStartTime, attendEndTime, exportTitle | 校验失败返回 HTTP 200、业务码 447 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L626-L634` |
| 3 | 无条件（前置校验通过后执行） | addTask 先 tokenUtils.getPrincipal(request) 取 Redis 会话 userId，再进入 5 参 addTask(shId,reqParams,exportTitle,taskType,userId) | TokenUtils, ExportTaskServiceImp | 得到操作人 userId；凭证缺失抛 AuthorityExpiredException | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L104-L108` |
| 4 | 仅在 L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) 成立时触发 | 全量备份分支：notNull(userId) 加锁后 selectCountByExample 查重，insertTask 内 taskMapper.insertSelective(task) 写 xhy_export_task | xhy_export_task | 已有未完成全量任务返回 447；否则新增 WAIT_DEAL 任务后 return | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L122`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L218` |
| 5 | 仅在 L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) 成立时触发 | 批量导出分支：tryLock(MEMBER_PROFILE_BATCH_SUBMIT:{userId}) 后 selectCountByExample 查重，通过后 insertTask 写库，finally del 释放 | xhy_export_task, Redis | 已有未完成批量导出任务返回 447；否则入库后 return | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L144` |
| 6 | 无条件（前置校验通过后执行） | exportTaskLimitSpi.getLimitByUserId 经 adminService 以 adminMapper.selectByExampleLimitOne 读 xhy_admin 导出上限（下级另读 xhy_user） | xhy_admin, xhy_user | limit 为空表示不限，非空则按个人配额校验未完成任务数 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| 7 | 仅在 L154 else !(limit == null) 成立时触发 | 配额非空：tryLock(EXPORT_TASK_SUBMIT) 后 hasSameUnfinishedTask/countUnfinished 经 selectCountByExample 统计 xhy_export_task | xhy_export_task, Redis | 存在相同参数或超配额的未完成任务时返回 447 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L206`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L191` |
| 8 | 无条件（前置校验通过后执行） | 按 TaskTypeEnum.getByType(taskType) 判断非定时调度类则 taskHandler.beginDealTask() 触发即时处理；控制器返回 ResponseUtil.ok() | taskHandler, ResponseUtil | 返回 HTTP 200、业务码 0（data 为空） | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L173-L176` |

### 5.2 副作用汇总

- **db_write** `xhy_export_task`：taskMapper.insertSelective(task) 新增 WAIT_DEAL 导出任务（reqParams/type/exportTitle/shId/userId）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L218`）
- **redis** `EXPORT_TASK_SUBMIT:{userId}`：redisUtil.tryLock 加锁、finally del 释放，使统计未完成数与插入串行（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L159`）
- **other** `taskHandler.beginDealTask()`：非定时调度类导出任务插入后触发即时导出处理（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L173-L176`）

### 5.3 边界条件与异常分支

- attendStartTime/attendEndTime 为空 → HTTP 200、业务码 447，提示“请选择开始时间和结束时间”（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L628`）
- 结束时间早于开始时间 → HTTP 200、业务码 447，提示“结束时间不能早于开始时间”（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L631`）
- 动态时间跨度超过一年 → HTTP 200、业务码 447，提示“时间间隔不能超过一年”（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L633`）
- 命中 L112 分支且已有未完成全量导出任务 → HTTP 200、业务码 447，提示“您已有一条未完成的全量导出任务，请等待任务结束后再试”（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L122`）
- 命中 L135 分支且已有未完成会员信息表批量导出任务 → HTTP 200、业务码 447，提示“您已有一条会员信息表批量导出任务未完成，请等待处理结束后再提交”（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L144`）
- 配额非空且存在相同参数未完成任务，或未完成数已达个人配额 → HTTP 200、业务码 447，提示“相同导出任务正在处理中”或“您有导出任务正在处理中，请耐心等待”（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L162-L164`）
- 请求未携带 token 或 Redis 会话认证信息失效 → 抛 AuthorityExpiredException，按注释记为 errno 401 登录过期（`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L134-L135`）
- @LoginInfo 主体注入失败（无权限上下文） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- taskHandler.beginDealTask 的异步导出执行与文件生成细节未在 digest 展开。
- 静态闭包把 insertSelective 归属 L112 分支，本接口实际由 L154 配额路径插入，属分支归属简化。
- UserAttendExportSearchBo 字段与校验注解被截断，仅确认 shId 与起止时间、exportTitle。
- 个人导出配额默认值及 exportTaskLimitSpi 的配置来源未在 digest 给出。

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
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(startTime == null \|\| endTime == null,"请选择开始时间和结束时间")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L628` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(endDay.before(startDay),"结束时间不能早于开始时间")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L631` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(endDay.after(limit),"时间间隔不能超过一年")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L633` |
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

- `[L0 controller]` `com.shy.admin.controller.AdminMemberController#exportAttendsBySearch(com.shy.db.bo.UserAttendExportSearchBo,com.shy.common.auth.entity.XhyPrincipal,javax.servlet.http.HttpServletRequest)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L202-L215`
- `[L1 service]` `com.shy.db.service.impl.UserAttendServiceImpl#validateAttendExportTime(java.util.Date,java.util.Date)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L626-L634`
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
