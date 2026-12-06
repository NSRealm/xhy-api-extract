# `POST /admin/committeeActivityTopic/publish` — publish

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `c16faec34cb9d4ef` |
| 声明路径模板 | `/admin/committeeActivityTopic/publish` |
| 解析后路径 | `/admin/committeeActivityTopic/publish` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminCommitteeActivityTopicController#publish(java.lang.Long,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCommitteeActivityTopicController.java#L59-L67` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：21） |

> Javadoc: 上下线（仅总会）：publishStatus 1 上线 / 0 下线；上线前校验阶段配置与申请表单字段已配好。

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
| `queryOrForm` | `topicId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `publishStatus` | `java.lang.Integer` | 是 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（8 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：专委会活动主题上下线接口（POST /admin/committeeActivityTopic/publish），仅总会身份可操作，需管理端登录身份并校验登录租户。流程为取登录主体、按 topicId 读取 xhy_committee_activity_topic 校验存在与归属、校验 publishStatus 只能是上线或下线；上线时读取 xhy_stage、xhy_stage_task、xhy_form_field 校验阶段与申请表单配置齐全，最后在事务内更新主题上下线状态（上线刷新发布时间）并返回成功。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端 Bearer 令牌鉴权后经 @LoginInfo 注入 XhyPrincipal，控制器把 principal.getShId()、principal.getUserId() 与必填的 topicId、publishStatus 传入 publish。 | /admin/committeeActivityTopic/publish, XhyPrincipal | 参数缺失由绑定异常拦截（业务码 443），类型错误映射 445；参数齐备进入服务层。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCommitteeActivityTopicController.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | 调用 permissionChecker.currentPrincipal()、currentShId() 取登录身份，并以 permissionChecker.assertSameShId 校验请求携带的 shId 与登录租户一致。 | StagePermissionChecker | 主体缺失或跨租户抛 NoAuthorityException（HTTP 200、业务码 426）。 | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L185-L186`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L46-L55` |
| 3 | 无条件（前置校验通过后执行） | getTopic 校验 topicId 非空后执行 topicMapper.selectByPrimaryKey(topicId) 读取 xhy_committee_activity_topic，校验主题存在、未删除且归属登录租户。 | xhy_committee_activity_topic | 主题为空/已删除抛 447，归属不一致抛 426。 | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L250-L259` |
| 4 | 无条件（前置校验通过后执行） | 调用 permissionChecker.assertHq(principal) 限制仅总会操作，并用 AssertUtils.error 校验 publishStatus 只能是 1（上线）或 0（下线）。 | StagePermissionChecker, publishStatus | 非总会抛 NoAuthorityException（426）；非法状态抛 ValidateException（447，上下线状态不合法）。 | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L187-L190`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L84-L93` |
| 5 | 仅在 L193 if (STATUS_ONLINE.equals(publishStatus)) 成立时触发 | assertConfigReady 调用 getTemplateList，执行 stageMapper.selectByExample(example) 读取 xhy_stage，校验该主题的阶段配置已初始化。 | xhy_stage | 阶段未初始化抛 447（请先完成阶段任务与申请表单配置）。 | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L298-L299`, `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L83-L90` |
| 6 | 仅在 L193 if (STATUS_ONLINE.equals(publishStatus)) 成立时触发 | 继续执行 stageTaskMapper.selectByExample(example) 读取 xhy_stage_task，取第一个阶段的第一张任务作为申请表单任务。 | xhy_stage_task, firstApplyTask | 无申请表单任务时抛 447（请先完成阶段任务与申请表单配置）。 | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L108-L118`, `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L300-L301` |
| 7 | 仅在 L193 if (STATUS_ONLINE.equals(publishStatus)) 成立时触发 | 执行 fieldMapper.selectByExample(example) 读取 xhy_form_field，判断申请表单字段是否已配置。 | xhy_form_field, fieldConfigured | 字段未配置抛 447（请先为申请表单配置字段）。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936`, `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L302-L303` |
| 8 | 无条件（前置校验通过后执行） | 组装 XhyCommitteeActivityTopic（id、publishStatus、updateUserId、updateTime，上线时 publishTime 为当前时间），执行 topicMapper.updateByPrimaryKeySelective(update) 更新 xhy_committee_activity_topic。 | xhy_committee_activity_topic | 在 @Transactional(rollbackFor=Exception.class) 内落库，下线保留上次发布时间；成功返回空结果。 | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L196-L205`, `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L182-L184` |
| 9 | 无条件（请求处理完成后） | controller 调用 ResponseUtil.ok() 返回成功响应体，data 为空。 | /admin/committeeActivityTopic/publish | HTTP 200、业务码 0。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminCommitteeActivityTopicController.java#L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_committee_activity_topic`：publish 更新主题上下线状态，上线时刷新 publish_time：topicMapper.updateByPrimaryKeySelective(update)（`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L196-L205`）
- **transaction** `xhy_committee_activity_topic`：@Transactional(rollbackFor=Exception.class) 包裹 publish 的校验与状态更新，异常整体回滚（`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L182-L184`）

### 5.3 边界条件与异常分支

- publishStatus 为 null 或不是 1（上线）/0（下线） → 返回 HTTP 200、业务码 447（上下线状态不合法）。（`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L188-L190`）
- topicId 为 null → 返回 HTTP 200、业务码 447（topicId 校验失败）。（`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L254`）
- 主题不存在或已被逻辑删除 → 返回 HTTP 200、业务码 447（主题不存在或已被删除）。（`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L257`）
- 当前账号非总会身份（adminBranch 非总会值） → 返回 HTTP 200、业务码 426（NoAuthorityException）。（`xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L87-L93`）
- 上线时该主题阶段配置未初始化 → 返回 HTTP 200、业务码 447（请先完成阶段任务与申请表单配置）。（`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L298-L299`）
- 上线时第一个阶段没有申请表单任务 → 返回 HTTP 200、业务码 447（请先完成阶段任务与申请表单配置）。（`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L300-L301`）
- 上线时申请表单任务未配置字段（fieldConfigured 非 true） → 返回 HTTP 200、业务码 447（请先为申请表单配置字段）。（`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L302-L303`）
- 缺少必填参数 topicId 或 publishStatus → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）

### 5.4 静态不可判定 / 待核实项

- assertConfigReady 使用的 BIZ_TYPE 常量取值与 StageBizTypeEnum 的映射未在 digest 中展示，具体业务类型无法确认。
- assertConfigReady 内部 findConfiguredFormIds、toTaskVos 源码被截断，字段已配置的判定细节未知。
- 除更新 xhy_committee_activity_topic 外是否还有审计或缓存类副作用未在 digest 的事件/基础设施事实中出现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_committee_activity_topic` | 无条件 | `topicMapper.updateByPrimaryKeySelective(update)` | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L205` |
| `read` (SELECT) | `xhy_committee_activity_topic` | 无条件 | `topicMapper.selectByPrimaryKey(topicId)` | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L256` |
| `read` (SELECT) | `xhy_stage` | L193 if (STATUS_ONLINE.equals(publishStatus)) | `stageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L90` |
| `read` (SELECT) | `xhy_stage_task` | L193 if (STATUS_ONLINE.equals(publishStatus)) | `stageTaskMapper.selectByExample(example)` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L116` |
| `read` (SELECT) | `xhy_form_field` | L193 if (STATUS_ONLINE.equals(publishStatus)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(publishStatus == null \|\| (!STATUS_ONLINE.equals(publishStatus) && !STATUS_OFFLINE.equals(publishStatus)),"上下线状态不合法")` | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L188` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L51 if (principal == null \|\| principal.getShId() == null) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L52` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.notNull(topicId,"topicId")` | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L254` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(topic == null \|\| Boolean.TRUE.equals(topic.getDeleted()),"主题不存在或已被删除")` | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L257` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L88 if (!isHq(principal)) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L92` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L193 if (STATUS_ONLINE.equals(publishStatus)) | `AssertUtils.error(!template.isInitialized(),"请先完成阶段任务与申请表单配置")` | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L299` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L193 if (STATUS_ONLINE.equals(publishStatus)) | `AssertUtils.error(applyTask == null,"请先完成阶段任务与申请表单配置")` | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L301` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L193 if (STATUS_ONLINE.equals(publishStatus)) | `AssertUtils.error(!Boolean.TRUE.equals(applyTask.getFieldConfigured()),"请先为申请表单配置字段")` | `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L302` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L100 if (loginShId == null \|\| !Objects.equals(loginShId,dataShId)) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L102` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L61 if (principal == null \|\| principal.getShId() == null) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L62` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L193 if (STATUS_ONLINE.equals(publishStatus)) | `AssertUtils.notNull(shId,"shId")` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L331` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L193 if (STATUS_ONLINE.equals(publishStatus)) | `AssertUtils.error(StageBizTypeEnum.getByKey(bizType) == null,"业务类型不合法")` | `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L333` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L183`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminCommitteeActivityTopicController#publish(java.lang.Long,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminCommitteeActivityTopicController.java#L59-L67`
- `[L1 service]` `com.shy.db.service.impl.CommitteeActivityTopicServiceImpl#publish(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L182-L207`
- `[L2 component]` `com.shy.db.service.StagePermissionChecker#currentPrincipal()` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L46-L55`
- `[L2 service]` `com.shy.db.service.impl.CommitteeActivityTopicServiceImpl#getTopic(java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L250-L260`
- `[L2 component]` `com.shy.db.service.StagePermissionChecker#assertHq(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L84-L94`
- `[L2 service]` `com.shy.db.service.impl.CommitteeActivityTopicServiceImpl#assertConfigReady(java.lang.Integer,com.shy.db.entity.XhyCommitteeActivityTopic)` → `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L293-L304`（条件：`L193 if (STATUS_ONLINE.equals(publishStatus))`）
- `[L3 component]` `com.shy.common.util.TokenUtils#getPrincipal()` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L35-L48`
- `[L3 component]` `com.shy.db.service.StagePermissionChecker#assertSameShId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L96-L104`
- `[L3 component]` `com.shy.db.service.StagePermissionChecker#currentShId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L57-L65`
- `[L3 component]` `com.shy.db.service.StagePermissionChecker#isHq(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StagePermissionChecker.java#L77-L82`
- `[L3 service]` `com.shy.db.service.impl.StageTemplateServiceImpl#getTemplateList(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L65-L99`（条件：`L193 if (STATUS_ONLINE.equals(publishStatus))`）
- `[L3 service]` `com.shy.db.service.impl.CommitteeActivityTopicServiceImpl#firstApplyTask(com.shy.db.vo.StageTemplateListVo)` → `xhy-biz/xhy-biz-committee/src/main/java/com/shy/db/service/impl/CommitteeActivityTopicServiceImpl.java#L306-L318`（条件：`L193 if (STATUS_ONLINE.equals(publishStatus))`）
- `[L4 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`
- `[L4 component]` `com.shy.common.util.TokenUtils#getTokenKey(javax.servlet.http.HttpServletRequest,boolean)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L124-L138`
- `[L4 service]` `com.shy.db.service.impl.StageTemplateServiceImpl#assertShIdAndBizType(java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L327-L334`（条件：`L193 if (STATUS_ONLINE.equals(publishStatus))`）
- `[L4 component]` `com.shy.db.service.StageQuerySupport#getStagesByBizType(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L76-L91`（条件：`L193 if (STATUS_ONLINE.equals(publishStatus))`）
- `[L4 component]` `com.shy.db.service.StageQuerySupport#getTasksByStageIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/StageQuerySupport.java#L104-L118`（条件：`L193 if (STATUS_ONLINE.equals(publishStatus))`）
- `[L4 service]` `com.shy.db.service.impl.StageTemplateServiceImpl#findConfiguredFormIds(java.lang.Integer,java.util.Map)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L372-L383`（条件：`L193 if (STATUS_ONLINE.equals(publishStatus))`）
- `[L4 service]` `com.shy.db.service.impl.StageTemplateServiceImpl#toTaskVos(java.lang.Long,java.util.List,java.util.Set,boolean)` → `xhy-biz/xhy-biz-stage/src/main/java/com/shy/db/service/impl/StageTemplateServiceImpl.java#L385-L408`（条件：`L193 if (STATUS_ONLINE.equals(publishStatus))`）
- `[L5 component]` `com.shy.common.util.TokenUtils#resolveBearerToken(javax.servlet.http.HttpServletRequest)` → `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L108-L122`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937`（条件：`L193 if (STATUS_ONLINE.equals(publishStatus))`）
