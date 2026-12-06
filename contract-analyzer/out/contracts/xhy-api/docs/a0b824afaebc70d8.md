# `POST /admin/user/getUserListForExport` — 导出会员列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a0b824afaebc70d8` |
| 声明路径模板 | `/admin/user/getUserListForExport` |
| 解析后路径 | `/admin/user/getUserListForExport` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberController#exportMemberInfo(com.shy.db.bo.MemberSearchBo,com.shy.common.auth.entity.XhyPrincipal,javax.servlet.http.HttpServletRequest)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L531-L540` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：20） |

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
| 112 | `audit` | `aop.admin-operate-log` | 在业务执行前提取操作摘要并在 finally 中异步记录管理员操作日志（操作人、内容、shId、类型、客户端 IP）；全程异常吞掉并记日志，不会阻断请求也不会修改返回值。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `params` | `com.shy.db.bo.MemberSearchBo` | 是 | - |  |

#### 请求对象展开：`params` (`com.shy.db.bo.MemberSearchBo`)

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
| `searchCondition[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `searchCondition[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `searchCondition[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `searchCondition[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `searchCondition[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `searchCondition[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `searchCondition[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `searchCondition[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `searchCondition[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `searchCondition[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `searchCondition[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `searchCondition[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `searchCondition[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `searchCondition[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `searchCondition[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `searchCondition[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `searchCondition[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `searchCondition[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `searchCondition[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `searchCondition[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |
| `searchCondition[].formParamLimit.tableShow` | `java.lang.Boolean` | 否 | - | 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入 |
| `searchCondition[].formParamLimit.selectWithNum` | `java.lang.Boolean` | 否 | - | 选项是否可以选中后输入数量 |
| `searchCondition[].formParamLimit.dateStartTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `searchCondition[].formParamLimit.dateEndTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `searchCondition[].formParamLimit.regionLimit` | `java.lang.String` | 否 | - | 省市区限制 |
| `searchCondition[].formParamLimit.regionSize` | `java.lang.String` | 否 | - | 省市区级层 |
| `searchCondition[].formParamLimit.dateSize` | `java.lang.String` | 否 | - | 日期级层 day month year |
| `searchCondition[].formParamLimit.statMethod` | `java.lang.String` | 否 | - | 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先） |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（9 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /admin/user/getUserListForExport 导出会员列表：管理端 Bearer 鉴权+管理员主体校验+请求签名与操作审计；解析登录主体后以 MEMBER_EXPORT 提交导出任务，按导出上限加锁校验未完成任务并写入 xhy_export_task，非定时任务触发 taskHandler.beginDealTask，最终返回成功响应。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | controller 绑定 @Validated 请求体 MemberSearchBo 与 @LoginInfo XhyPrincipal，写入 currentAdminBranch/currentAdminLevel，并触发 @AdminOperateLog(EXPORT_USER_LIST) 审计。 | MemberSearchBo, XhyPrincipal, AdminOperateEnum.EXPORT_USER_LIST | 完成参数绑定与管理端主体/审计横切，进入导出任务提交逻辑。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L531-L537`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | exportTaskService.addTask(...,request) 调 tokenUtils.getPrincipal 从 Redis 解析 Bearer 主体；authentication 为空抛 AuthorityExpiredException，随后以 principal.userId 重载 addTask。 | TokenUtils.getPrincipal, XhyPrincipal | 会话有效时取得 userId；无认证信息时抛出登录过期异常。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L104-L108`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L54-L62` |
| 3 | 仅在 L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) 成立时触发 | 全量备份分支：AssertUtils 校验 userId，Redis 锁 ALL_DATA_BACKUP_SUBMIT:{userId} tryLock，查 xhy_export_task 未完成任务，失败均抛 447。 | xhy_export_task, Redis 锁 ALL_DATA_BACKUP_SUBMIT:{userId} | 校验通过后进入 insertTask；userId 空、锁占用或已有未完成任务返回业务码 447。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L112-L127` |
| 4 | 仅在 L135 if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) 成立时触发 | 会员信息表批量导出分支：校验 userId，tryLock MEMBER_PROFILE_BATCH_SUBMIT:{userId}，查 xhy_export_task 未完成任务，finally 删锁。 | xhy_export_task, Redis 锁 MEMBER_PROFILE_BATCH_SUBMIT:{userId} | 校验通过后进入 insertTask；锁失败或已有未完成任务返回业务码 447。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L135-L150` |
| 5 | 无条件（前置校验通过后执行） | exportTaskLimitSpi.getLimitByUserId(userId)：selectByExampleLimitOne 读 xhy_admin 取 exportTaskLimit（null/<1 按 1），无管理员记录返回 null，同时回填用户信息。 | xhy_admin, xhy_user | 得到个人导出上限；无管理员记录时 limit 为 null。 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/spi/export/ExportTaskLimitSpiImpl.java#L19-L27`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76` |
| 6 | 仅在 L154 else !(limit == null) 成立时触发 | tryLock EXPORT_TASK_SUBMIT:{userId}；hasSameUnfinishedTask 与 countUnfinished 查 xhy_export_task，重复或超上限抛 447，finally 删锁。 | xhy_export_task, Redis 锁 EXPORT_TASK_SUBMIT:{userId} | 通过并发与上限校验后进入 insertTask；否则返回业务码 447。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L154-L168` |
| 7 | 仅在 L112 if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) 成立时触发（insertTask 由各分支共用，其余分支校验通过后同样调用） | insertTask 生成 SequenceUtils 序列 ID 后 taskMapper.insertSelective(task) 写入 xhy_export_task，任务状态置 WAIT_DEAL。 | xhy_export_task, XhyExportTask | 新增一条导出任务记录（taskType=MEMBER_EXPORT）。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L209-L219`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L112` |
| 8 | 无条件（前置校验通过并已完成插入后执行） | TaskTypeEnum.getByType(taskType) 判断非定时调度类后调 taskHandler.beginDealTask() 触发异步导出处理，controller 返回 ResponseUtil.ok()。 | taskHandler.beginDealTask, ResponseUtil.ok | HTTP 200、业务码 0，data 为空。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L171-L176` |

### 5.2 副作用汇总

- **db_write** `xhy_export_task`：insertTask -> taskMapper.insertSelective(task) 向 xhy_export_task 插入一条导出任务（status=WAIT_DEAL，type=MEMBER_EXPORT）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L218`）
- **redis** `Redis 锁 ALL_DATA_BACKUP_SUBMIT:{userId} / MEMBER_PROFILE_BATCH_SUBMIT:{userId} / EXPORT_TASK_SUBMIT:{userId}`：提交前 tryLock/getLock 防并发重复提交，finally unlock 或 del 释放锁键（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L115-L116`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L159-L167`）

### 5.3 边界条件与异常分支

- Bearer token 缺失或 Redis 会话认证信息不存在（getPrincipal 中 authentication == null） → 抛出 AuthorityExpiredException，HTTP 200，业务码 401（登录过期，客户端重登后重放）（`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L58-L60`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L137`）
- 全量备份分支（L112）操作人 userId 为空 → HTTP 200、业务码 447（全量导出操作人）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L113`）
- 全量备份分支提交锁已被占用 → HTTP 200、业务码 447（全量导出任务正在提交，请稍后再试）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L115-L116`）
- 全量备份分支已存在未完成的全量导出任务 → HTTP 200、业务码 447（您已有一条未完成的全量导出任务，请等待任务结束后再试）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L118-L123`）
- 会员信息表批量导出分支（L135）操作人缺失、提交锁占用或已有未完成任务 → HTTP 200、业务码 447（对应提示语：导出操作人/正在提交/已有一条未完成任务）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L136-L145`）
- limit != null 且提交锁占用、相同任务未完成或未完成数达到上限（L154） → HTTP 200、业务码 447（您有导出任务正在处理中，请耐心等待）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ExportTaskServiceImp.java#L159-L164`）
- @LoginInfo/@RequestShId 等上下文注入缺失（NoAuthorityException） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）

### 5.4 静态不可判定 / 待核实项

- 本路由固定传 TaskTypeEnum.MEMBER_EXPORT，L112/L135 分支按静态事实列出，运行时不会进入。
- taskHandler.beginDealTask 的异步导出执行、文件生成与下载链路未在 digest 中展开。
- exportTaskLimitSpi 额度来自 xhy_admin.export_task_limit，缺省与配置细节依赖后台数据。
- SequenceUtils 序列 ID 生成细节被截断，未验证并发唯一性。
- 全量备份/会员信息表批量导出的定时任务领取与处理逻辑未在 digest 中展开。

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

- `[L0 controller]` `com.shy.admin.controller.AdminMemberController#exportMemberInfo(com.shy.db.bo.MemberSearchBo,com.shy.common.auth.entity.XhyPrincipal,javax.servlet.http.HttpServletRequest)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L531-L540`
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
