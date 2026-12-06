# `POST /admin/stage/instance/stage/rollback` — rollback

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `dc1fbcb5b88e2bfd` |
| 声明路径模板 | `/admin/stage/instance/stage/rollback` |
| 解析后路径 | `/admin/stage/instance/stage/rollback` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminStageInstanceController#rollback(java.lang.Long,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminStageInstanceController.java#L137-L146` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：17） |

> Javadoc: 回退阶段（回到上一阶段，任务状态不重置；回退说明必填）。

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
| `queryOrForm` | `remark` | `java.lang.String` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端总会身份把阶段流实例回退到上一阶段：POST /admin/stage/instance/stage/rollback，回退说明必填且任务状态不重置。服务端校验总会身份、实例存在与租户归属、实例进行中以及当前阶段不是第一个阶段后，在同一事务内逐条更新当前阶段（回未开始并清空进入时间）、上一阶段（回进行中并清空结束时间）、实例当前阶段指针，并写入回退操作流水。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AssertUtils.notBlank(remark,"回退说明") 校验回退说明非空，为空抛 BizException | remark | 回退说明为空白时返回 HTTP 200、业务码 447 | `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L39-L43` |
| 2 | 无条件（前置校验通过后执行） | permissionChecker.currentPrincipal() 取登录主体，assertHq(principal) 校验仅总会身份可执行回退 | XhyPrincipal, adminBranch | 主体缺失或非总会身份抛 NoAuthorityException，返回 HTTP 200、业务码 426 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L46-L55`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L84-L94` |
| 3 | 无条件（前置校验通过后执行） | getInstance 内校验 instanceId/shId 非空，经 instanceMapper.selectByPrimaryKey(instanceId) 查实例，校验未删除且数据 shId 与登录 shId 一致 | xhy_stage_instance | instanceId 为空或实例不存在/已删除抛 ValidateException（HTTP 200、业务码 447）；跨租户抛 NoAuthorityException（426） | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1430`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1426-L1434` |
| 4 | 无条件（前置校验通过后执行） | permissionChecker.assertInstanceRunning(instance.getState()) 校验实例处于进行中状态 | xhy_stage_instance.state | 实例非进行中（已归档）抛 BizException，返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L123-L130` |
| 5 | 无条件（前置校验通过后执行） | stageQuery.getInstanceStageSnapshots(shId,instanceId) 按 sort asc 查阶段快照列表，indexOfStage 定位当前阶段索引 | xhy_stage_instance_stage_snapshot | 得到当前阶段在快照列表中的下标与相邻上一阶段 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L154`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1473-L1480` |
| 6 | 无条件（前置校验通过后执行） | AssertUtils.error(currentIndex <= 0,"已在第一个阶段，无法回退") 校验当前阶段不是第一个阶段 | currentIndex | 已在第一个阶段时抛 ValidateException，返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L477` |
| 7 | 无条件（前置校验通过后执行） | 把当前阶段快照状态置为未开始并清空 startTime，执行 instanceStageMapper.updateByPrimaryKeySelective(current) | xhy_stage_instance_stage_snapshot | 当前阶段快照行被更新（start_time 置空依赖 selective 更新落库） | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L486` |
| 8 | 无条件（前置校验通过后执行） | 把上一阶段快照状态置为进行中并清空 endTime，执行 instanceStageMapper.updateByPrimaryKeySelective(previous) | xhy_stage_instance_stage_snapshot | 上一阶段快照行被更新为进行中 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L491` |
| 9 | 无条件（前置校验通过后执行） | instanceMapper.updateByPrimaryKeySelective(instance)：更新实例 currentStageId、currentSort 与 updateTime | xhy_stage_instance | 实例当前阶段指针回退到上一阶段 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L496` |
| 10 | 无条件（前置校验通过后执行） | insertLog 内 stageLogMapper.insertSelective(log) 写回退流水（action=ROLLBACK_STAGE，内容含当前阶段→上一阶段与回退说明），任务状态不重置 | xhy_stage_log | 写入流水后返回 HTTP 200、业务码 0（ResponseUtil.ok()） | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1620` |

### 5.2 副作用汇总

- **db_write** `xhy_stage_instance_stage_snapshot`：instanceStageMapper.updateByPrimaryKeySelective(current) 与 updateByPrimaryKeySelective(previous) 分别把当前阶段置未开始并清 startTime、上一阶段置进行中并清 endTime（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L486`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L491`）
- **db_write** `xhy_stage_instance`：instanceMapper.updateByPrimaryKeySelective(instance) 更新实例 current_stage_id、current_sort、update_time（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L496`）
- **db_write** `xhy_stage_log`：stageLogMapper.insertSelective(log) 写入回退操作流水（ROLLBACK_STAGE，含回退说明、操作人、操作时间）（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1620`）
- **transaction** `StageInstanceServiceImpl#rollbackStage`：@Transactional(rollbackFor=Exception.class)：阶段快照、实例、流水写入同一事务，任一失败整体回滚（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L467`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 instanceId/remark → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- 参数类型转换失败（如 instanceId 非数字） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- @LoginInfo 登录主体缺失或非总会身份（adminBranch 非 HQ） → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L46-L55`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L84-L94`）
- remark 为空白串 → 返回 HTTP 200、BizException「回退说明不能为空」（业务码 447）（`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L39-L43`）
- 实例不存在、已逻辑删除，或登录 shId 与数据 shId 不一致 → 不存在/已删除返回 HTTP 200、业务码 447「阶段流实例不存在」；跨租户返回 HTTP 200、业务码 426（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1431`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L96-L104`）
- 实例状态不是进行中（活动已归档） → 返回 HTTP 200、BizException「活动已归档，不可再提交表单或推进阶段」（业务码 447）（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L123-L130`）
- 当前阶段已是第一个阶段（currentIndex <= 0） → 返回 HTTP 200、业务码 447「已在第一个阶段，无法回退」（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L477`）

### 5.4 静态不可判定 / 待核实项

- 逐条 updateByPrimaryKeySelective 置空 start_time/end_time 依赖 selective 更新跳过 null 的语义，具体 Mapper SQL 未在切片中展开。
- ResponseUtil.ok() 成功响应的 data 结构未在切片中体现，按通用响应封装推断为业务码 0。
- Bearer 令牌的 Redis 会话有效期与签名/防重放校验细节未在 digest 中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_stage_instance_stage_snapshot` | 无条件 | `instanceStageMapper.updateByPrimaryKeySelective(current)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L486` |
| `write` (DML) | `xhy_stage_instance_stage_snapshot` | 无条件 | `instanceStageMapper.updateByPrimaryKeySelective(previous)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L491` |
| `write` (DML) | `xhy_stage_instance` | 无条件 | `instanceMapper.updateByPrimaryKeySelective(instance)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L496` |
| `read` (SELECT) | `xhy_stage_instance` | 无条件 | `instanceMapper.selectByPrimaryKey(instanceId)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1430` |
| `read` (SELECT) | `xhy_stage_instance_stage_snapshot` | 无条件 | `instanceStageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L154` |
| `write` (DML) | `xhy_stage_log` | 无条件 | `stageLogMapper.insertSelective(log)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L1620` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(currentIndex <= 0,"已在第一个阶段，无法回退")` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L477` |
| `com.shy.common.exception.BizException` | `-` | L40 if (CommonUtil.isBlank(s)) | `new BizException(name + "不能为空")` | `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L41` |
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

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L467`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminStageInstanceController#rollback(java.lang.Long,java.lang.String,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminStageInstanceController.java#L137-L146`
- `[L1 service]` `com.shy.db.service.impl.StageInstanceServiceImpl#rollbackStage(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageInstanceServiceImpl.java#L466-L502`
- `[L2 other]` `com.shy.common.util.AssertUtils#notBlank(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L39-L43`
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
