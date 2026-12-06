# `POST /admin/stage/instance/finish` — finish

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `baa66bcccadb8007` |
| 声明路径模板 | `/admin/stage/instance/finish` |
| 解析后路径 | `/admin/stage/instance/finish` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminStageInstanceController#finish(java.lang.Long,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminStageInstanceController.java#L148-L157` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：16） |

> Javadoc: 完成归档（仅当前阶段为最后一个阶段时可调用，实例 state=2；完成说明选填）。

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
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `queryOrForm` | `instanceId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `remark` | `java.lang.String` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：实例完成归档接口（POST /admin/stage/instance/finish），需管理端登录态且仅总会（HQ）身份可调用。服务读取实例并校验租户归属与 RUNNING 状态，再读阶段快照确认当前阶段为最后一个阶段，随后在同一 @Transactional 内把当前阶段与实例置为已完成并写入操作流水 xhy_stage_log；校验失败返回 426/447。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入接口后执行） | AdminStageInstanceController.finish 接收 @RequestParam Long instanceId、String remark 与 @LoginInfo XhyPrincipal，调用 finishInstance(shId,instanceId,remark,userId,username)。 | /admin/stage/instance/finish, finishInstance | 进入服务层完成归档流程，控制器以 ResponseUtil.ok() 返回。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminStageInstanceController.java#L151-L155` |
| 2 | 无条件（前置校验通过后执行） | 权限校验：permissionChecker.currentPrincipal() 取登录主体，随后 assertHq(principal) 要求 adminBranch 为 HQ_BRANCH_ID，非总会直接拒绝。 | currentPrincipal, assertHq | 主体缺失或非总会抛 NoAuthorityException（业务码 426）。 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L507-L508`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L87-L92` |
| 3 | 无条件（前置校验通过后执行） | getInstance 校验实例：AssertUtils.notNull(instanceId,"instanceId")、AssertUtils.notNull(shId,"shId")、assertSameShId，随后 instanceMapper.selectByPrimaryKey(instanceId) 读取 xhy_stage_instance。 | xhy_stage_instance, getInstance | 参数/越权校验失败抛 447 或 426；实例不存在或已删除抛 447。 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L509`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1427-L1432` |
| 4 | 无条件（前置校验通过后执行） | permissionChecker.assertInstanceRunning(instance.getState())：state 非 RUNNING 时抛 BizException（活动已归档，不可再提交表单或推进阶段）。 | assertInstanceRunning, StageInstanceStateEnum | 已归档实例的重复完成请求被拒绝，返回 HTTP 200 业务异常。 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L510`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L126-L129` |
| 5 | 无条件（前置校验通过后执行） | stageQuery.getInstanceStageSnapshots → instanceStageMapper.selectByExample 读取 xhy_stage_instance_stage_snapshot，indexOfStage 定位当前阶段；下标 <0 或不是最后一个阶段均抛 447。 | xhy_stage_instance_stage_snapshot, indexOfStage | 确认当前阶段为最后阶段后才继续归档；否则返回业务码 447。 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L512-L516`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L150-L154` |
| 6 | 无条件（前置校验通过后执行） | instanceStageMapper.updateByPrimaryKeySelective(last) 将当前阶段快照 status 置为 FINISHED、写入 endTime/updateTime，更新表 xhy_stage_instance_stage_snapshot。 | xhy_stage_instance_stage_snapshot, updateByPrimaryKeySelective | 当前阶段快照更新为已完成。 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L519-L523` |
| 7 | 无条件（前置校验通过后执行） | instanceMapper.updateByPrimaryKeySelective(instance) 将实例 state 置为 FINISHED（state=2）、写入 endTime/updateTime，更新表 xhy_stage_instance。 | xhy_stage_instance, updateByPrimaryKeySelective | 实例归档为已完成；后续提交/推进按业务侧「已归档」拒绝。 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L526-L529` |
| 8 | 无条件（前置校验通过后执行） | insertLog 构造 XhyStageLog（action=FINISH、content="完成归档：<阶段名>"、remark、操作人、时间）并 stageLogMapper.insertSelective(log) 写入 xhy_stage_log。 | xhy_stage_log, stageLogMapper.insertSelective | 操作留痕与业务写同事务落库，完成接口返回 200、业务码 0。 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L531-L532`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1620` |

### 5.2 副作用汇总

- **db_write** `xhy_stage_instance_stage_snapshot`：instanceStageMapper.updateByPrimaryKeySelective(last)：当前阶段快照置为 FINISHED 并写 endTime/updateTime（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L523`）
- **db_write** `xhy_stage_instance`：instanceMapper.updateByPrimaryKeySelective(instance)：实例 state 置为 FINISHED、写 endTime/updateTime（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L529`）
- **db_write** `xhy_stage_log`：stageLogMapper.insertSelective(log)：写入 FINISH 操作流水（操作人、备注、时间）（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1620`）
- **transaction** `StageInstanceServiceImpl.finishInstance`：@Transactional(rollbackFor = Exception.class) 包裹阶段/实例更新与日志插入（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L505`）

### 5.3 边界条件与异常分支

- 缺少必填参数 instanceId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 登录态缺失或登录主体 shId 为空 → 返回 HTTP 200、业务码 426（NoAuthorityException）。（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L51-L52`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- 登录身份非总会（adminBranch != HQ_BRANCH_ID） → 返回 HTTP 200、业务码 426（NoAuthorityException），记录越权告警。（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L87-L92`）
- instanceId 传入空值或 shId 为空 → 返回 HTTP 200、业务码 447（AssertUtils.notNull 抛出）。（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1427-L1428`）
- 实例不存在或已被逻辑删除 → 返回 HTTP 200、业务码 447，提示「阶段流实例不存在」。（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1431`）
- 实例已归档（state != RUNNING）时再次调用完成 → 返回 HTTP 200 业务异常（BizException「活动已归档，不可再提交表单或推进阶段」）。（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L126-L129`）
- 当前阶段 id 在阶段快照中找不到（currentIndex < 0） → 返回 HTTP 200、业务码 447，提示「当前阶段异常，请刷新后重试」。（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L514`）
- 当前阶段不是最后一个阶段 → 返回 HTTP 200、业务码 447，提示「当前不是最后一个阶段，不能完成归档」。（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L516`）

### 5.4 静态不可判定 / 待核实项

- BizException「活动已归档…」的业务码未在 digest 显式标注，仅知其对应 HTTP 200 业务异常。
- 实例 state=2 对应的 StageInstanceStateEnum.FINISHED 枚举定义未在切片中展示。
- 请求签名/防重放、请求体缓存等横切规则由全局拦截器处理，本接口无独立实现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_stage_instance_stage_snapshot` | 无条件 | `instanceStageMapper.updateByPrimaryKeySelective(last)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L523` |
| `write` (DML) | `xhy_stage_instance` | 无条件 | `instanceMapper.updateByPrimaryKeySelective(instance)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L529` |
| `read` (SELECT) | `xhy_stage_instance` | 无条件 | `instanceMapper.selectByPrimaryKey(instanceId)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1430` |
| `read` (SELECT) | `xhy_stage_instance_stage_snapshot` | 无条件 | `instanceStageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L154` |
| `write` (DML) | `xhy_stage_log` | 无条件 | `stageLogMapper.insertSelective(log)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1620` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(currentIndex < 0,"当前阶段异常，请刷新后重试")` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L514` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(currentIndex != stages.size() - 1,"当前不是最后一个阶段，不能完成归档")` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L516` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L51 if (principal == null \|\| principal.getShId() == null) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L52` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L88 if (!isHq(principal)) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L92` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(instanceId,"instanceId")` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1427` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(shId,"shId")` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1428` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(instance == null \|\| Boolean.TRUE.equals(instance.getDeleted()),"阶段流实例不存在")` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1431` |
| `com.shy.common.exception.BizException` | `-` | L127 if (!StageInstanceStateEnum.RUNNING.getKey().equals(state)) | `new BizException("活动已归档，不可再提交表单或推进阶段")` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L128` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L100 if (loginShId == null \|\| !Objects.equals(loginShId,dataShId)) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L102` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L61 if (principal == null \|\| principal.getShId() == null) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L62` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L505`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminStageInstanceController#finish(java.lang.Long,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminStageInstanceController.java#L148-L157`
- `[L1 service]` `com.shy.db.service.impl.StageInstanceServiceImpl#finishInstance(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L504-L533`
- `[L2 component]` `com.shy.db.service.StagePermissionChecker#currentPrincipal()` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L46-L55`
- `[L2 component]` `com.shy.db.service.StagePermissionChecker#assertHq(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L84-L94`
- `[L2 service]` `com.shy.db.service.impl.StageInstanceServiceImpl#getInstance(java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1426-L1434`
- `[L2 component]` `com.shy.db.service.StagePermissionChecker#assertInstanceRunning(java.lang.Integer)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L123-L130`
- `[L2 component]` `com.shy.db.service.StageQuerySupport#getInstanceStageSnapshots(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L146-L155`
- `[L2 service]` `com.shy.db.service.impl.StageInstanceServiceImpl#indexOfStage(java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1473-L1480`
- `[L2 service]` `com.shy.db.service.impl.StageInstanceServiceImpl#insertLog(com.shy.db.entity.XhyStageInstance,java.lang.Long,com.shy.db.enums.StageActionEnum,java.lang.String,java.lang.String,java.lang.Long,java.lang.String,java.util.Date)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1602-L1621`
- `[L3 component]` `com.shy.common.util.TokenUtils#getPrincipal()` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48`
- `[L3 component]` `com.shy.db.service.StagePermissionChecker#isHq(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L77-L82`
- `[L3 component]` `com.shy.db.service.StagePermissionChecker#assertSameShId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L96-L104`
- `[L3 component]` `com.shy.db.service.StagePermissionChecker#currentShId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L57-L65`
- `[L4 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`
- `[L4 component]` `com.shy.common.util.TokenUtils#getTokenKey(javax.servlet.http.HttpServletRequest,boolean)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`
- `[L5 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
