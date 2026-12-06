# `POST /admin/practitioner/auditRegistration` — 审核登记记录

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `0dec37db2cd2c16b` |
| 声明路径模板 | `/admin/practitioner/auditRegistration` |
| 解析后路径 | `/admin/practitioner/auditRegistration` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminPractitionerController#auditRegistration(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerController.java#L280-L288` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：65） |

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
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `queryOrForm` | `registrationId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `auditStatus` | `java.lang.Integer` | 否 | - |  |
| `queryOrForm` | `reason` | `java.lang.String` | 否 | - |  |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（11 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：审核登记记录接口：管理端 POST /admin/practitioner/auditRegistration，@Idempotent 幂等锁、Bearer 令牌与管理端主体校验，@RequestShId 注入租户。先校验审核状态并读取登记、从业记录与类型归属；审核通过时校验重复登记、生成登记编号（写 xhy_no_rule、xhy_no_job_level_config、xhy_form_answer），随后回写 xhy_practitioner_registration；拒绝时异步写 xhy_user_message。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 校验 auditStatus：if (Math.abs(auditStatus) != 1) throw new ValidateException(“审核状态不合法！”)；registrationId 为必填参数，@Idempotent 防并发重复审核 | auditStatus, registrationId | 不合法时返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L221-L222` |
| 2 | 无条件（前置校验通过后执行） | registrationMapper.selectByPrimaryKey(registrationId)（shId 非空时 selectByPrimaryKeyWithTenant）读 xhy_practitioner_registration；为空抛“未找到登记记录！”，auditStatus != 0 抛“该记录已有审核结果！” | xhy_practitioner_registration | 记录缺失或已审核时返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L224-L231` |
| 3 | 无条件（前置校验通过后执行） | practitionerMapper.selectByPrimaryKey/selectByPrimaryKeyWithTenant 读 xhy_practitioner；actorTypeRefService.getById 读 xhy_actor_type_ref 取类型归属 | xhy_practitioner, xhy_actor_type_ref | 从业信息缺失抛“未找到从业信息！”（HTTP 200、业务码 447）；否则得到 practitionerTypeId | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L233-L242`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42` |
| 4 | 仅在 L243 if (auditStatus == 1) 成立时触发 | getEffectiveRegistration 经 registrationMapper.selectByExampleLimitOne 查有效登记（status=1、audit_status=1），非空时 companyService.findById 并抛“审核失败，人员已登记于单位：{}” | xhy_practitioner_registration, xhy_company | 已存在有效登记时返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L100`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L245-L247` |
| 5 | 仅在 L249 if (StringUtils.isBlank(registration.getRegistrationNo())) 成立时触发 | incRegistrationNo→xhyNoService.getNoRuleList/genNo 读 xhy_no_rule 并按递增规则写 xhy_no_rule、xhy_no_job_level_config；practitionerTypeService.getTypeInfo 读类型配置 | xhy_no_rule, xhy_no_job_level_config, xhy_actor_type | 生成登记编号；无递增规则时抛“请先设置可递增的编号规则！”（HTTP 200、业务码 447） | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57` |
| 6 | 仅在 L249 if (StringUtils.isBlank(registration.getRegistrationNo())) 成立时触发 | formService.upsertStaticFieldAnswer→answerMapper.upsertSingleFieldAnswer 更新 xhy_form_answer 的登记编号静态字段 | xhy_form_answer | 登记号回填到登记表单答案 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4070` |
| 7 | 无条件（前置校验通过后执行） | registration.setAuditStatus/updateTime 后 registrationMapper.updateByPrimaryKeySelective(registration) 写 xhy_practitioner_registration | xhy_practitioner_registration | 事务提交并返回 ResponseUtil.ok()（HTTP 200、业务码 0） | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L258-L260` |
| 8 | 仅在 auditStatus == -1 且 actorTypeRef != null 时触发 | sendMsgAfterRefuse 构造审核拒绝模板参数并 subscribeTemplateService.push（@Async）；SubscribeTemplateServiceImpl 经 userMessageMapper.insertSelective 写 xhy_user_message | xhy_user_message | 异步发送审核拒绝通知，不影响主事务返回 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L265-L274`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |

### 5.2 副作用汇总

- **db_write** `xhy_practitioner_registration`：registrationMapper.updateByPrimaryKeySelective(registration)：回写 auditStatus、updateTime（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L260`）
- **db_write** `xhy_form_answer`：answerMapper.upsertSingleFieldAnswer(shId,formId,recordId,...) 写登记编号静态字段答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4070`）
- **db_write** `xhy_no_rule`：certNoMapper.batchUpdateSelective(noBo.getAllFragments()) 更新编号片段；noRuleMapper.incrCurrentValue 推进游标（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`）
- **db_write** `xhy_no_job_level_config`：noJobLevelConfigMapper.incrJobLevelCurrentValue/incrBranchCurrentValue/insertSelective 维护职级/分支机构计数（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97`）
- **db_write** `xhy_user_message`：userMessageMapper.insertSelective(message) 写入审核拒绝订阅消息（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164`）
- **transaction** `PractitionerRegistrationServiceImpl#auditRegistration`：@Transactional(rollbackFor=Exception.class) 主事务；编号分配使用 REQUIRES_NEW 独立短事务（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L219`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52`）
- **redis** `MINA_TOKEN:{appId}`：WxQrCodeUtil 通过 redisUtil.get/set(7000) 缓存微信 token（`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）
- **other** `SubscribeTemplateServiceImpl.push (@Async)`：审核拒绝订阅模板消息异步推送（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85-L88`）

### 5.3 边界条件与异常分支

- auditStatus 绝对值不等于 1 → 返回 HTTP 200、业务码 447（审核状态不合法！）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L221-L222`）
- registrationId 对应登记记录不存在或不属于当前租户 → 返回 HTTP 200、业务码 447（未找到登记记录！）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L224-L228`）
- 登记记录已有审核结果（auditStatus != 0） → 返回 HTTP 200、业务码 447（该记录已有审核结果！）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L230-L231`）
- 登记关联的从业信息不存在 → 返回 HTTP 200、业务码 447（未找到从业信息！）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L233-L237`）
- 审核通过但人员已有有效登记记录 → 返回 HTTP 200、业务码 447（审核失败，人员已登记于单位：{单位名}）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L243-L247`）
- 登记编号为空且没有可递增的编号规则 → 返回 HTTP 200、业务码 447（请先设置可递增的编号规则！）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L114-L115`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340`）
- 缺少必填请求参数 registrationId → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换失败（registrationId 非数字、auditStatus 非整数） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）

### 5.4 静态不可判定 / 待核实项

- @Idempotent 幂等锁的键生成与冲突返回在 IdempotentAspect 中实现，digest 未展开，重复请求返回码无法静态确定。
- auditStatus 传空时 Math.abs 拆箱抛 NullPointerException，其全局异常映射（445/447）静态不可判定。
- 编号分配与 noRule 策略（XhyNoRuleAllocator、NoRuleFactory）源码被截断，多表写库的精确顺序以 digest 静态事实为准。
- 审核拒绝异步推送的模板选择与微信 token 细节未在 digest 中展开。
- 动态 SQL（selectByExample、批量 update）具体语句未给出，表与操作以 staticFacts.dbOps 为准。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_practitioner_registration` | 无条件 | `registrationMapper.selectByPrimaryKey(registrationId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L225` |
| `read` (SELECT) | `xhy_practitioner_registration` | 无条件 | `registrationMapper.selectByPrimaryKeyWithTenant(registrationId,shId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L226` |
| `read` (SELECT) | `xhy_practitioner` | 无条件 | `practitionerMapper.selectByPrimaryKey(registration.getPractitionerId())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L234` |
| `read` (SELECT) | `xhy_practitioner` | 无条件 | `practitionerMapper.selectByPrimaryKeyWithTenant(registration.getPractitionerId(),shId)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L235` |
| `write` (DML) | `xhy_practitioner_registration` | 无条件 | `registrationMapper.updateByPrimaryKeySelective(registration)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L260` |
| `read` (SELECT) | `xhy_actor_type` | L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | `configMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L98` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `write` (UPDATE) | `xhy_form_answer` | L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | `answerMapper.upsertSingleFieldAnswer(shId,formId,recordId,staticField.getId(),JsonUtils.objectToJson(answer))` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4070` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L22-25` |
| `read` (SELECT) | `xhy_actor_type_ref` | 无条件 | `actorTypeRefMapper.selectByPrimaryKey(refId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L42` |
| `read` (SELECT) | `xhy_practitioner_registration` | L243 if (auditStatus == 1) | `registrationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L100` |
| `read` (SELECT) | `xhy_no_rule` | L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | `certNoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470` |
| `write` (DML) | `xhy_no_rule` | L446 if (!noBo.getAllFragments().isEmpty()) | `certNoMapper.batchUpdateSelective(noBo.getAllFragments())` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447` |
| `read` (SELECT) | `xhy_actor_type` | L94 if (shId != null) | `actorTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L87` |
| `write` (UPDATE) | `xhy_no_rule` | L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | `noRuleMapper.incrCurrentValue(ruleId,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyCertNoMapper.xml#L29-35` |
| `read` (SELECT) | `xhy_no_rule` | L401 if (Objects.equals(XhyNoEnum.INCREASE.getType(),rule.getType())) | `noRuleMapper.selectByPrimaryKey(ruleId)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L58` |
| `write` (UPDATE) | `xhy_no_job_level_config` | L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | `noJobLevelConfigMapper.incrJobLevelCurrentValue(shId,noId,jobLevelId,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L79-88` |
| `write` (UPDATE) | `xhy_no_job_level_config` | L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | `noJobLevelConfigMapper.incrTagCurrentValue(shId,noId,tagId,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L91-100` |
| `read` (SELECT) | `xhy_no_job_level_config` | L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | `noJobLevelConfigMapper.lockByBranchId(shId,noId,branch)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L83` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L52-62` |
| `write` (DML) | `xhy_no_job_level_config` | L84 if (config == null) | `noJobLevelConfigMapper.insertSelective(config)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97` |
| `write` (UPDATE) | `xhy_no_job_level_config` | L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | `noJobLevelConfigMapper.incrBranchCurrentValue(shId,noId,branch,inc)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L65-73` |
| `read` (SELECT) | `xhy_no_job_level_config` | L422 if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(),rule.getType())) | `noJobLevelConfigMapper.selectByBranchId(shId,noId,branch)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L101` / XML `xhy-biz/xhy-biz-no/src/main/resources/com/shy/db/dao/XhyNoJobLevelConfigMapper.xml#L37-46` |
| `read` (SELECT) | `xhy_no_job_level_config` | L249 if (StringUtils.isBlank(registration.getRegistrationNo())) | `noJobLevelConfigMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoConfigServiceImpl.java#L41` |
| `write` (DML) | `xhy_user_message` | L151 if (messageType != null) | `userMessageMapper.insertSelective(message)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L164` |
| `read` (SELECT) | `xhy_no_job_level_config` | L408 if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(),rule.getType())) | `noJobLevelConfigMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L147` |
| `read` (SELECT) | `xhy_no_job_level_config` | L415 if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(),rule.getType())) | `noJobLevelConfigMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L154` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `read` (SELECT) | `zp_wx_mp_authorize` | 无条件 | `zpWxMpAuthorizeMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L50` |
| `read` (SELECT) | `zp_wx_open_fans` | L122 if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUn...) | `zpWxOpenFansMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/thirdparty/spi/WxOpenReadSpiImpl.java#L63` |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/LoginQuerySupport.java#L42` |
| `read` (SELECT) | `zp_subscribe_template` | 无条件 | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateConfigServiceImpl.java#L30` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ShortLinkServiceImpl.java#L36` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L221 if (Math.abs(auditStatus) != 1) | `new ValidateException("审核状态不合法！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L222` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L227 if (registration == null) | `new ValidateException("未找到登记记录！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L228` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L230 if (registration.getAuditStatus() != 0) | `new ValidateException("该记录已有审核结果！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L231` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L236 if (practitioner == null) | `new ValidateException("未找到从业信息！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L237` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L245 if (effectiveRegistration != null) | `new ValidateException("审核失败，人员已登记于单位：{}",company.getCompanyName())` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L247` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L114 if (CommonUtil.collectionIsNull(change)) | `new ValidateException("请先设置可递增的编号规则！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L115` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L339 if (CommonUtil.collectionIsNull(change)) | `new ValidateException("请先设置可递增的编号规则！")` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(typeId == null,"类型 id 不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L315` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(shId == null,"协会 id 不能为空！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L316` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L94 if (shId != null) | `AssertUtils.error(dbType == null,"类型不存在！")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L319` |
| `com.shy.common.exception.BizException` | `-` | L46 if (throwException != null && throwException) | `new BizException(errorMsg)` | `xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L47` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("邮件发送失败!")` | `xhy-common/src/main/java/com/shy/common/sms/MailUtil.java#L75` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L219`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L85`), `@Async` (`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L91`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`); `set` (`xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187`); `set` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/65 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminPractitionerController#auditRegistration(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminPractitionerController.java#L280-L288`
- `[L1 service]` `com.shy.db.service.impl.PractitionerServiceImpl#auditRegistration(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L145-L148`
- `[L2 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#auditRegistration(java.lang.Long,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L218-L263`
- `[L3 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#refOf(com.shy.db.entity.XhyPractitioner)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L70-L76`
- `[L3 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#getEffectiveRegistration(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L276-L280`（条件：`L243 if (auditStatus == 1)`）
- `[L3 service]` `com.shy.db.service.impl.CompanyServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31`（条件：`L245 if (effectiveRegistration != null)`）
- `[L3 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#incRegistrationNo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L107-L123`（条件：`L249 if (StringUtils.isBlank(registration.getRegistrationNo()))`）
- `[L3 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L84-L87`（条件：`L249 if (StringUtils.isBlank(registration.getRegistrationNo()))`）
- `[L3 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99`（条件：`L249 if (StringUtils.isBlank(registration.getRegistrationNo()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#upsertStaticFieldAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.StaticFieldPool,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4068-L4071`（条件：`L249 if (StringUtils.isBlank(registration.getRegistrationNo()))`）
- `[L3 service]` `com.shy.db.service.impl.PractitionerRegistrationServiceImpl#sendMsgAfterRefuse(java.lang.Integer,java.lang.String,com.shy.db.entity.XhyPractitioner,com.shy.db.entity.XhyActorTypeRef)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerRegistrationServiceImpl.java#L265-L274`
- `[L4 service]` `com.shy.db.service.impl.ActorTypeRefServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L40-L43`
- `[L4 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getEffectiveRegistration(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L92-L101`（条件：`L243 if (auditStatus == 1)`）
- `[L4 service]` `com.shy.db.service.CompanyQueryService#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24`（条件：`L245 if (effectiveRegistration != null)`）
- `[L4 service]` `com.shy.db.service.impl.XhyNoServiceImpl#getNoRuleList(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L451-L471`（条件：`L249 if (StringUtils.isBlank(registration.getRegistrationNo()))`）
- `[L4 service]` `com.shy.db.service.impl.XhyNoServiceImpl#genNo(com.shy.db.bo.XhyNoGenerateBo)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L332-L360`（条件：`L249 if (StringUtils.isBlank(registration.getRegistrationNo()))`）
- `[L4 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#getTypeInfo(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L89-L99`（条件：`L249 if (StringUtils.isBlank(registration.getRegistrationNo()))`）
- `[L4 service]` `com.shy.db.service.impl.PractitionerTypeServiceImpl#loadActorType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerTypeServiceImpl.java#L310-L321`（条件：`L94 if (shId != null)`）
- `[L4 service]` `com.shy.db.service.impl.SubscribeTemplateServiceImpl#push(java.lang.Integer,java.lang.Long,java.lang.Long,com.shy.common.enums.SystemMessageTypeEnum,com.shy.db.notice.VarReplaceBo,com.shy.db.enums.ReceiptSendTypeEnum)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SubscribeTemplateServiceImpl.java#L84-L88`
- `[L5 service]` `com.shy.db.service.impl.XhyNoServiceImpl#allocateIncrFragments(com.shy.db.bo.XhyNoGenerateBo)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L382-L431`（条件：`L346 if (noBo.isAtomicAllocate())`）
- `[L5 component]` `com.shy.db.noRuleStrategy.impl.ConstantTagRule#genPartNo(com.shy.db.bo.XhyNoGenerateBo,com.shy.db.entity.XhyNoRule)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/noRuleStrategy/impl/ConstantTagRule.java#L29-L40`（条件：`L249 if (StringUtils.isBlank(registration.getRegistrationNo()))`）
- `[L5 component]` `com.shy.db.noRuleStrategy.NoRuleFactory#getByType(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/noRuleStrategy/NoRuleFactory.java#L36-L41`（条件：`L249 if (StringUtils.isBlank(registration.getRegistrationNo()))`）
- `[L5 service]` `com.shy.db.service.impl.XhyNoServiceImpl#updateNoRuleCurValue(com.shy.db.bo.XhyNoGenerateBo)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L433-L449`（条件：`L355 if (noBo.isUpdateIncr())`）
- `[L5 service]` `com.shy.db.service.impl.ActorTypeServiceImpl#getById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L82-L90`（条件：`L94 if (shId != null)`）
